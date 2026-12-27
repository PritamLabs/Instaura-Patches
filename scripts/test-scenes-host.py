"""Compare draw inputs and count framework calls. This is not a GPU benchmark."""
import re,subprocess,sys,tempfile
from pathlib import Path
root=Path(sys.argv[1]) if len(sys.argv)>1 else Path(__file__).resolve().parents[1]
d=next((root/'extensions').rglob('CharacterSceneGpu.java')).parent
source=re.sub(r'^(?:package |import android|@RequiresApi).*$', '', (d/'CharacterSceneGpu.java').read_text(), flags=re.M)
preview=(d/'PlacePreviewView.java').read_text()
delay='private int nextFrameDelay(long now) {return place==RING&&speed==0?0:42;}'
if 'private int nextFrameDelay' in preview:
    a=preview.index('private int nextFrameDelay')
    delay=preview[a:preview.index('\n    }',a)+6]
stub=r"""
class Check {
    static int RING=1,CHAT=2,LIKE=3,VOICE=7;
    int place,style,key,speed=100;
    long born,nextLike;
    Object burst;
    DELAY
    public static void main(String[] args){
        Canvas c=new Canvas();
        Check v=new Check();
        v.place=VOICE; v.style=1; if(v.nextFrameDelay(100)!=33)throw new AssertionError(); v.style=0;
        for(int place=1;place<=3;place++){
            v.place=place; int requests=0;
            for(long t=0;t<2600;){
                int wait=v.nextFrameDelay(t);
                if(wait<=0)break;
                t+=wait;requests++;
            }
            System.out.println("preview "+place+" requests in simulated 2600 ms="+requests);
        }
        for(int id:new int[]{4,8,1002,6}){
            boolean ring=id==4||id==8;
            int count=RuntimeShader.calls;
            for(int frame=-1;frame<120;frame++){
                float time=frame/30f;
                for(int copy=0;copy<(ring?4:1);copy++){
                    boolean ok=ring ? CharacterSceneGpu.ring(c,id,32,33,24,2,time,false)
                            : CharacterSceneGpu.chat(c,id,0,0,360,640,time,true);
                    if(frame>=0&&!ok)throw new AssertionError();
                }
                if(frame==-1)count=RuntimeShader.calls;
            }
            System.out.println("key "+id+" uniform calls="+(RuntimeShader.calls-count));
            for(int i=0;i<80;i++){
                boolean dark=i%3==0;
                boolean ok=ring ? CharacterSceneGpu.ring(c,id,i,33,24+i%3,2+i%4,i*.5f,dark)
                        : CharacterSceneGpu.chat(c,id,0,0,360+i%2,640+i%4,i*.5f,dark);
                if(!ok)throw new AssertionError();
            }
        }
        c.hw=false;
        if(CharacterSceneGpu.chat(c,1002,0,0,360,640,1,true))throw new AssertionError();
        for(int i=1010;i<1040;i++){
            c.hw=true;
            CharacterSceneGpu.chat(c,i,0,0,360,640,1,true);
            CharacterSceneGpu.chat(c,i,0,0,360,640,1,true);
        }
        if(CharacterSceneGpu.chat(c,1002,0,0,360,640,1,true))throw new AssertionError();
        if(!CharacterSceneGpu.chat(c,1002,0,0,360,640,1,true))throw new AssertionError();
        if(c.depth!=0)throw new AssertionError();
        System.out.println("draws="+c.draws+" input fingerprint="+c.hash);
    }
}
class SeekBarGpu {static void background(Runnable job){job.run();}}
class EmbeddedPackShaders{static String source(int k){return k==4||k>=1000?"pack":null;}}
class SceneShaders{
 static final long CHAT_LOOP=11300,RING_LOOP=8400;
 static String chat(int s){return "chat";}static String ring(int s){return "ring";}
 static String ringSmall(int s){return "small";}
}
class RuntimeShader{
 static int calls;
 java.util.TreeMap<String,String> uniforms=new java.util.TreeMap<>();
 RuntimeShader(String s){}
 void setFloatUniform(String name,float... values){calls++;uniforms.put(name,java.util.Arrays.toString(values));}
}
class Paint{ RuntimeShader s;void setShader(RuntimeShader shader){s=shader;} }
class Canvas {
 int depth,draws;boolean hw=true;long hash=0;
 boolean isHardwareAccelerated(){return hw;}
 int save(){return ++depth;}void restoreToCount(int n){depth=n-1;}
 void translate(float x,float y){hash=hash*31+java.util.Arrays.hashCode(new float[]{x,y});}
 void drawRect(float a,float b,float x,float y,Paint p){
    draws++;hash=hash*31+p.s.uniforms.toString().hashCode();
    hash=hash*31+java.util.Arrays.hashCode(new float[]{a,b,x,y});
 }
}
"""
with tempfile.TemporaryDirectory() as t:
    f=Path(t)/'Check.java'
    f.write_text(source.replace('final class CharacterSceneGpu',stub.replace('DELAY',delay)+'\nfinal class CharacterSceneGpu'))
    output=subprocess.check_output(['java',str(f)],text=True)
    print(output,end='')
    if 'draws=1557 input fingerprint=3683897400405594185' not in output:
        raise AssertionError('Unexpected scene input sequence')
    if len(sys.argv)==1:
        calls=[int(x) for x in re.findall(r'uniform calls=(\d+)',output)]
        waits=[int(x) for x in re.findall(r'2600 ms=(\d+)',output)]
        if calls!=[120,120,122,122] or waits!=[0,0,25]:
            raise AssertionError((calls,waits))

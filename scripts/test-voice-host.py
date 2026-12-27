from pathlib import Path
import re, subprocess
p=next((Path(__file__).resolve().parents[1] / 'extensions').rglob('VoiceCharacters.java'))
src=re.sub('^(package|import) .*;','',p.read_text(),flags=re.M).replace('android.graphics.','').replace('android.view.','').replace('android.os.','').replace('android.util.Log','Log').replace('public final class VoiceCharacters','final class VoiceCharacters')
stub="""
class WaveTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] a){
  Canvas c=new Canvas(); Paint p=new Paint(1);View v=new View();
  for(CharacterStyle mode:CharacterStyle.values()){
    Settings.COSMETIC_VOICE.value=mode;
    c.lines=0;c.circles=0;
    VoiceCharacters.begin(v,c);
    for(int i=0;i<8;i++)VoiceCharacters.line(c,10*i,1,10*i,16,p);
    VoiceCharacters.finish(); VoiceCharacters.finish();
    check(c.lines==(mode==CharacterStyle.OFF?8:24));check(c.circles==(mode==CharacterStyle.OFF?0:2));
    check(c.depth==0);check(p.changes==0);
    System.out.println(mode+" lines="+c.lines+" circles="+c.circles);
  }
  VoiceCharacters.begin(v,c); c.lines=0;
  VoiceCharacters.rect(c,10,2,13,17,p);
  VoiceCharacters.rounded(c,20,2,23,17,1,1,p);
  VoiceCharacters.rect(c,new RectF(),p);
  VoiceCharacters.rounded(c,new RectF(),1,1,p);
  VoiceCharacters.rect(c,0,0,200,40,p);
  VoiceCharacters.finish();
  VoiceCharacters.rect(c,10,2,13,17,p);
  check(c.lines==12 && c.nativeBars==2 && p.changes==0 && c.depth==0);
  System.out.println("PASS four rectangle routes, native background, inactive fallback");
  float[] batch=new float[384];
  for(int i=0;i<96;i++){batch[i*4]=batch[i*4+2]=i*4;batch[i*4+1]=2;batch[i*4+3]=17;}
  c.clips=0;c.lines=0;
  VoiceCharacters.begin(v,c);
  for(int i=0;i<100;i++) VoiceCharacters.lines(c,batch,p);
  VoiceCharacters.finish();
  System.out.println("96 bars x 100 batches clips="+c.clips+" lines="+c.lines);
  check(c.lines==28800 && c.clips==100);
  float[] pts={1,0,1,5,2,0,2,6,3,0,3,7,4,0,4,8};
  VoiceCharacters.begin(v,c);c.lines=0;
  VoiceCharacters.lines(c,pts,p);check(c.lines==12);
  VoiceCharacters.lines(c,pts,4,8,p);check(c.lines==18);
  VoiceCharacters.lines(c,new float[2048],p);check(c.lines==530);
  VoiceCharacters.finish();
  System.out.println("PASS batched, offset and large native fallback");
  SystemClock.now=2000;
  VoiceCharacters.begin(v,c);VoiceCharacters.lines(c,pts,p);VoiceCharacters.finish();
  int base=CosmeticMotion.requests;
  for(int i=1;i<=30;i++){
    SystemClock.now+=33;VoiceCharacters.begin(v,c);VoiceCharacters.lines(c,pts,p);VoiceCharacters.finish();
  }
  check(CosmeticMotion.requests-base==13);
  int idle=CosmeticMotion.requests;
  c.right=111;VoiceCharacters.begin(v,c);VoiceCharacters.lines(c,pts,p);VoiceCharacters.finish();
  check(CosmeticMotion.requests==idle+1);
  CosmeticMotion.enabled=false;
  VoiceCharacters.begin(v,c);VoiceCharacters.lines(c,pts,p);VoiceCharacters.finish();
  check(CosmeticMotion.requests==idle+1 && VoiceCharacters.status().contains("paused"));
  CosmeticMotion.enabled=true;c.right=500;
  System.out.println("PASS movement restart, 450ms idle cutoff, reduced motion");
  int n=RadialGradient.count; for(int i=0;i<500;i++)VoiceCharacters.sample(c,new Paint(1),new int[]{0xff283250,0xffdc2430},1,2,3,new float[]{1,2,3},3,2,2,i);check(RadialGradient.count<=n+1); System.out.println("500 preview frames, additional gradients="+(RadialGradient.count-n));
  VoiceCharacters.begin(v,c);int before=c.lines;
  VoiceCharacters.line(c,0,0,8,8,p);VoiceCharacters.finish();
  check(c.lines==before+1);check(c.depth==0);check(c.layers==0);
  View recorder=new VoiceVisualizer();
  Settings.COSMETIC_VOICE.value=CharacterStyle.OFF;
  VoiceCharacters.begin(recorder,c);VoiceCharacters.finish();check(c.layers==0);
  Settings.COSMETIC_VOICE.value=CharacterStyle.NINJA;
  VoiceCharacters.begin(recorder,c);VoiceCharacters.finish();VoiceCharacters.finish();
  check(c.layers==1 && c.tints==1 && c.depth==0 && VoiceCharacters.status().contains("tint"));
  float x=Matrix.translation;
  SystemClock.now+=100;
  VoiceCharacters.begin(recorder,c);VoiceCharacters.finish();
  check(c.tints==2 && c.depth==0 && Matrix.translation!=x);
  c.fail=true; VoiceCharacters.begin(recorder,c);VoiceCharacters.finish();
  check(c.depth==0 && c.tints==2 && VoiceCharacters.status().contains("unavailable"));c.fail=false;
  for(int i=0;i<2;i++){
    VoiceCharacters.begin(recorder,c);VoiceCharacters.lines(c,pts,p);VoiceCharacters.finish();
  }
  check(c.layers==4 && c.tints==2 && c.depth==0);
  float[] dots={-1,-2,12,20,18,20,24,20,30,20};
  VoiceCharacters.begin(v,c);
  VoiceCharacters.points(c,dots,2,8,p);
  VoiceCharacters.finish();
  check(c.tintedDots==1 && c.pointCalls==1 && p.changes==0);
  float prior=Matrix.translation;
  SystemClock.now+=90;
  c.right=23;
  VoiceCharacters.begin(v,c);
  VoiceCharacters.points(c,new float[]{12,20,18,20,24,20,30,20},p);
  VoiceCharacters.points(c,dots,p);
  VoiceCharacters.finish();
  check(c.tintedDots==2 && c.pointCalls==3 && Matrix.translation!=prior);
  VoiceCharacters.points(c,dots,2,8,p);
  check(c.tintedDots==2 && c.pointCalls==4 && c.depth==0);
  System.out.println("PASS point rows, playback clip, native fallback and single draw");
  System.out.println("PASS recorder tint, moving gradient, isolation, failure cleanup and direct path");
  System.out.println("PASS diagonal fallback, original paint isolation, balanced save/restore, repeated finish");
 }
}
class Looper{static Looper myLooper(){return null;}static Looper getMainLooper(){return null;}}
class SystemClock{static long now=1200;static long uptimeMillis(){return now;}}
class VoiceVisualizer extends View{}
class View{int getWidth(){return 500;}int getHeight(){return 80;}float density=2;View getResources(){return this;}View getDisplayMetrics(){return this;}}
class Utils{static boolean settingsReady(){return true;}}
enum CharacterStyle{OFF,NINJA;int sourceId=28;}
class Settings{
 static class Flag{boolean get(){return false;}}
 static Flag COSMETIC_SYNC=new Flag();static Settings COSMETIC_REELS=new Settings(),COSMETIC_VOICE=new Settings();
 CharacterStyle value; CharacterStyle get(){return value;}
}
class StoryBarArt{static int[] palette(int s){return new int[]{0xff283250,0xffdc2430};}}
class CosmeticMotion{static int requests;static boolean enabled=true;static boolean moving(View v){return enabled;}static void request(View v,int ms){if(ms!=33)throw new AssertionError();requests++;}}
class CountryArt{static boolean is(int n){return false;}static void icon(Object...x){}}
class PorterDuff{enum Mode{SRC_ATOP}}
class PorterDuffXfermode{PorterDuffXfermode(PorterDuff.Mode m){}}
class Shader{enum TileMode{CLAMP,MIRROR}}
class LinearGradient extends Shader{LinearGradient(Object...a){}void setLocalMatrix(Matrix m){}}
class RadialGradient extends Shader{static int count;RadialGradient(Object...a){count++;}void setLocalMatrix(Matrix m){}}
class Matrix{static float translation;float getScale;void setScale(float a,float b){getScale=a;}void postTranslate(float a,float b){if(getScale==100)translation=a;}}
class RectF{float left=30,top=2,right=33,bottom=17;} class Rect{int top=0,bottom=80,left=0,right=500;}
class Color{static int WHITE=-1;static int rgb(int r,int g,int b){return r<<16|g<<8|b;}static int red(int c){return c>>16&255;}static int green(int c){return c>>8&255;}static int blue(int c){return c&255;}}
class Paint{ void setXfermode(Object m){}
 void set(Paint p){} Style getStyle(){return Style.FILL;} Object getShader(){return null;} Object getXfermode(){return null;} Object getColorFilter(){return null;}
 int changes;Paint(int a){}static int ANTI_ALIAS_FLAG=1;enum Cap{ROUND}enum Style{STROKE,FILL}
 float getStrokeWidth(){return 3;}int getColor(){return -1;}int getAlpha(){return 255;}
 Object getMaskFilter(){return null;}Object getPathEffect(){return null;}
 void reset(){changes++;}void setAlpha(int a){changes++;}Object shader;void setShader(Object o){shader=o;changes++;}
 void setColor(int c){changes++;}void setStrokeCap(Cap c){changes++;}void setStrokeWidth(float w){changes++;}
 void setAntiAlias(boolean a){changes++;}void setStyle(Style s){changes++;}
}
class Log{static void w(String tag,String text){}}
class Canvas{
 int tintedDots,pointCalls;
 void drawPoints(float[] a,Paint p){drawPoints(a,0,a.length,p);}
 void drawPoints(float[] a,int start,int count,Paint p){pointCalls++;if(p.shader!=null)tintedDots++;}
 int layers,tints;boolean fail;
 int saveLayer(float l,float t,float r,float b,Paint p){layers++;return save();}
 void drawPaint(Paint p){if(depth!=1)throw new AssertionError();if(fail)throw new RuntimeException();tints++;}

 int nativeBars;void drawRect(Object...p){nativeBars++;}void drawRoundRect(Object...p){nativeBars++;}
 void drawLines(float[] pts,Paint p){lines+=pts.length/4;}
 void drawLines(float[] pts,int offset,int count,Paint p){lines+=count/4;}
 int clips;int right=500,lines,circles,depth;boolean getClipBounds(Rect r){clips++;r.right=right;return true;}
 int save(){return ++depth;}void restore(){depth--;}void restoreToCount(int s){depth=s-1;}
 void scale(Object...o){}void drawLine(Object...o){lines++;}void drawCircle(Object...o){circles++;}void drawOval(Object...o){}
}
"""
import tempfile
with tempfile.TemporaryDirectory() as tmp:
    code=Path(tmp)/'WaveTest.java'
    code.write_text(stub+src.replace("com.facebook.xapp.messaging.feature.audiomessage.waveforms.VoiceVisualizer","VoiceVisualizer"))
    subprocess.run(['java',str(code)],check=True)

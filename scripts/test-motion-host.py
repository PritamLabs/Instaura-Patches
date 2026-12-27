from pathlib import Path
import re,subprocess
d=next((Path(__file__).resolve().parents[1]/'extensions').rglob('CosmeticMotion.java')).parent
motion=re.sub('^(package|import).*;','',(d/'CosmeticMotion.java').read_text(),flags=re.M).replace('public final class','final class')
color=(d/'ReelColor.java').read_text().split('    static float[] main(int[] px) {')[1]
src="""class PerfTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
 for(int status=0;status<=6;status++){
 for(int delay:new int[]{16,33,50,66,100,250,500}){
  int expected=Math.max(delay,status>=4?250:status==3?100:status==2?50:0);
  check(CosmeticMotion.adaptiveDelay(delay,status)==expected);
 }}
 System.out.println("49 thermal delay combinations passed");
 View a=new View(),b=new View();
 for(int i=0;i<10000;i++) CosmeticMotion.request(a,66);
 check(a.calls==1 && a.queue.size()==1 && a.delay==66);
 System.out.println("10000 requests before dispatch, "+a.queue.size()+" queued on one view");
 CosmeticMotion.request(a,33);check(a.calls==2 && a.queue.size()==1 && a.delay==33);
 CosmeticMotion.request(b,100);check(b.queue.size()==1);
 a.dispatch();check(a.invalid==1);CosmeticMotion.request(a,42);check(a.queue.size()==1);
 a.shown=false;a.dispatch();check(a.invalid==1);a.shown=true;
 for(int i=0;i<1000;i++){
   a.attached=true;CosmeticMotion.request(a,42);
   check(a.queue.size()==1);a.attached=false;a.l.onViewDetachedFromWindow(a);
   check(a.queue.size()==0 && a.l==null);
   CosmeticMotion.request(a,42);check(a.queue.size()==0);
 }
 b.dispatch();check(b.invalid==1);
 CosmeticMotion.request(b,20);CosmeticMotion.cancel(b);check(b.queue.isEmpty());CosmeticMotion.request(b,20);check(b.queue.size()==1);
 b.alpha=0;b.dispatch();check(b.invalid==1);b.alpha=1;
 CosmeticMotion.request(b,33);b.shown=false;CosmeticMotion.request(b,33);
 check(b.queue.isEmpty());b.shown=true;
 System.out.println("PASS hidden view cancels pending callbacks");
 for(int i=0;i<1000;i++)check(CosmeticMotion.moving(b));
 check(PowerManager.reads==1);SystemClock.t+=501;PowerManager.save=true;
 check(!CosmeticMotion.moving(b));PowerManager.save=false;SystemClock.t+=501;
 check(CosmeticMotion.moving(b));ValueAnimator.enabled=false;check(!CosmeticMotion.moving(b));
 System.out.println("PASS earliest deadline, view isolation, invisible/alpha, 1000 detach cycles, cancellation, power and reduced motion");
 int[] red=new int[240],blue=new int[240];java.util.Arrays.fill(red,0xffff0000);java.util.Arrays.fill(blue,0xff0000ff);
 float[] weights=new float[12],hsv=new float[3];float[][] sums=new float[12][3];
 float[] r=dominant(red,weights,hsv,sums);
 float[] bl=dominant(blue,weights,hsv,sums);
 check(r[0]==1 && r[2]<.3 && bl[2]==1 && bl[0]<.3);
 check(dominant(new int[240],weights,hsv,sums)==null && dominant(new int[0],weights,hsv,sums)==null);
 check(r[0]==1 && bl[2]==1);
 System.out.println("PASS colour buffer isolation, red to blue, black and empty samples");
 }
 static class Color {
 static int red(int c){return c>>16&255;}static int green(int c){return c>>8&255;}static int blue(int c){return c&255;}
 static void colorToHSV(int c,float[] h){float[] x=java.awt.Color.RGBtoHSB(red(c),green(c),blue(c),h);x[0]*=360;}
 }
 static float[] sample(int[] px){
 """+color+motion+"""
class Context{
 static final String POWER_SERVICE="power";
 Object getSystemService(String name){return new PowerManager();}
}
class Configuration{int uiMode;static final int UI_MODE_NIGHT_MASK=48,UI_MODE_NIGHT_YES=32;}
class SystemClock{static long t=100;static long uptimeMillis(){return t;}}
class Rect{}
class android{static class os{static class Build{static class VERSION{static int SDK_INT=34;}}}}
class PowerManager{int getCurrentThermalStatus(){return 0;}static int reads;static boolean save;boolean isPowerSaveMode(){reads++;return save;}}
class ValueAnimator{static boolean enabled=true;static boolean areAnimatorsEnabled(){return enabled;}}
class View{
 interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
 int invalid,calls,delay;boolean attached=true,shown=true,reject=false;float alpha=1;static int VISIBLE=0;
 OnAttachStateChangeListener l; java.util.List<Runnable> queue=new java.util.ArrayList<>();
 void invalidate(){invalid++;}void dispatch(){queue.remove(0).run();}
 void addOnAttachStateChangeListener(OnAttachStateChangeListener x){if(l!=null)throw new AssertionError();l=x;}
 void removeOnAttachStateChangeListener(OnAttachStateChangeListener x){l=null;}
 void postOnAnimationDelayed(Runnable r,long t){calls++;queue.add(r);delay=(int)t;}
 void removeCallbacks(Runnable r){queue.remove(r);}
 boolean isAttachedToWindow(){return attached;}boolean isShown(){return shown;}int getWindowVisibility(){return 0;}
 float getAlpha(){return alpha;}boolean getGlobalVisibleRect(Rect r){return true;}
 Context getContext(){return new Context();} View getResources(){return this;} Configuration getConfiguration(){return new Configuration();}
}
"""
import tempfile
with tempfile.TemporaryDirectory() as folder:
    test=Path(folder)/'PerfTest.java'
    test.write_text(src)
    subprocess.run(['java',str(test)],check=True)

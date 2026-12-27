"""Simulate Android dialog events with production confirmation methods on a desktop JVM."""
from pathlib import Path
import re, subprocess, tempfile
root=Path(__file__).resolve().parents[1]/'extensions'
def read(name):
    return next(root.rglob(name+'.java')).read_text()
def body(name):
    text=re.sub('^(package|import).*;','',read(name),flags=re.M)
    return text.replace('@Nullable','').replace('public final class','final class')
link=read('LinkCleaner')
predicate=link[link.index('    private static boolean plainAuthority'):link.index('    private static boolean isWebScheme')]
src="""import java.lang.ref.WeakReference;
import java.util.function.*;
class Shield {
 static int calls;
 static void check(boolean result){if(!result)throw new AssertionError();}
 static boolean hold(boolean enabled){return CallConfirm.hold(new Object(),null,null,null,false,()->enabled);}
 static Activity screen;
 public static void main(String[] args){
  CallConfirm.access=new CallConfirm.Starter(){
   public Object context(Object o){return screen;}
   public void start(Object a,Object b,Object c,Object d,boolean e){calls++;check(!hold(true));}
  };
  check(!hold(false));check(hold(true));check(calls==0);
  screen=new Activity();
  AlertDialog.fail=true;check(hold(true));check(calls==0);
  AlertDialog.fail=false;check(hold(true));
  AlertDialog old=AlertDialog.latest;
  check(old.button.filtered && hold(true) && old==AlertDialog.latest);
  old.dismiss();old.yes.accept(old,1);check(calls==0);
  check(hold(true));old=AlertDialog.latest;screen.dead=true;
  old.yes.accept(old,1);check(calls==0);
  screen=new Activity();check(hold(true));old=AlertDialog.latest;
  old.yes.accept(old,1);old.yes.accept(old,1);check(calls==1);
  System.out.println("PASS disabled, missing screen, show failure, obscured touch flag, duplicate, cancel, destroyed screen, replay");
  for(String s:new String[]{"example.org","example.org:443","[::1]"})check(plainAuthority(new Uri(s)));
  for(String s:new String[]{"a@b","a/b","a%40b","a b","a#b","a?b","a"+(char)92+"b","a"+(char)8238+"b"})check(!plainAuthority(new Uri(s)));
  System.out.println("PASS 11 decoded authority cases");
 }
"""+predicate+"""
}
class Uri{String a;Uri(String a){this.a=a;}String getAuthority(){return a;}}
class Context{}
class ContextWrapper extends Context{Context getBaseContext(){return null;}}
class Activity extends ContextWrapper{boolean dead;boolean isDestroyed(){return dead;}boolean isFinishing(){return false;}}
class Dialog{
 Activity a;boolean up;boolean isShowing(){return up;}Context getContext(){return a;}
 Consumer<AlertDialog> gone;
 void dismiss(){up=false;if(gone!=null)gone.accept((AlertDialog)this);}
}
class Button{boolean filtered;void setFilterTouchesWhenObscured(boolean x){filtered=x;}}
class AlertDialog extends Dialog{
 static boolean fail;static int BUTTON_POSITIVE=1;
 static AlertDialog latest;Button button=new Button();
 BiConsumer<AlertDialog,Integer> yes;
 Button getButton(int i){return button;}
 void show(){if(fail)throw new IllegalStateException();up=true;latest=this;}
 void setOnDismissListener(Consumer<AlertDialog> f){gone=f;}
 static class Builder{
  AlertDialog d=new AlertDialog();Builder(Activity a){d.a=a;}
  Builder setTitle(String s){return this;}
  Builder setPositiveButton(String s,BiConsumer<AlertDialog,Integer> x){d.yes=x;return this;}
  Builder setNegativeButton(String s,Object x){return this;}
  Builder setOnDismissListener(Consumer<AlertDialog> x){d.gone=x;return this;}
  AlertDialog create(){return d;}
 }
}
class HookStatus{static void invoked(Object...a){}static void counted(Object...a){}static void threw(Object...a){}}
class FamilyNames{static int ASK_BEFORE_CALL;}
class L10n{static String t(String s){return s;}}
class ScreenColors{static void dialog(Dialog d){}}
class Settings{static Settings ASK_BEFORE_CALL=new Settings();boolean get(){return true;}}
class Utils{static Activity getActivity(){return null;}static boolean settingsReady(){return true;}}
"""+body('CallConfirm')+body('ConfirmDialog')
with tempfile.TemporaryDirectory() as tmp:
    path=Path(tmp)/'Shield.java'
    path.write_text(src)
    subprocess.run(['java',str(path)],check=True)

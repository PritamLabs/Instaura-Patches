"""Execute the production gate and marker decision code with deterministic framework substitutes."""
from pathlib import Path
import tempfile, subprocess
src=Path(__file__).resolve().parents[1]/"extensions/shared/library/src/main/java/app/hushgram/extension/shared"
u=(src/"Utils.java").read_text()
p=(src/"settings/HushgramPause.java").read_text()
def block(text,a,b):
    return text[text.index(a):text.index(b,text.index(a))].replace("@Nullable ","")
gate=block(u,"public static boolean skipExtensionProcess()", "public static void setContext(")
assert u.index('if (appContext == null || skipExtensionProcess())') < u.index('Logger.printInfo(() -> "Set context:')
assert 'if (skipExtensionProcess()) return false;' in u
start=block(p,'public static void onProcessStart(', 'public static Reason reason()')
marker=block(p,'public static File markerFile(', '/**\n     * Reads the record')
test="""import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
class Startup {
 static String name, fallback;
 static boolean isolated;
 static class Process {static boolean isIsolated(){return isolated;}}
 static class Application {static String getProcessName(){return name;}}
 static class Build {static class VERSION {static int SDK_INT=34;}}
 static class Utils {
    static String currentProcessName(){return fallback;}
    static boolean isMainProcess(){return true;}
    """+gate.replace("android.os.Build","Build")+"""
 }
 static class Handler {
   static ArrayDeque<Runnable> queue=new ArrayDeque<>();
   static List<Long> delays=new ArrayList<>();
   Handler(Looper main){}
   void postDelayed(Runnable r,long d){queue.add(r);delays.add(d);}
 }
 static class Looper {static Looper getMainLooper(){return new Looper();}}
 static class SystemClock {static long elapsedRealtime(){return 1;}}
 static class Context {
   static final String STORAGE_SERVICE="storage";
   int mode, calls, dirs;
   File folder;
   Context getApplicationContext(){return this;}
   File getFilesDir(){dirs++;return folder;}
   Object getSystemService(String key){return mode==1?null:this;}
   File getExternalFilesDir(String type){
     calls++;
     if(mode==2)throw new NullPointerException("IStorageManager.getVolumeList");
     if(mode==3)throw new SecurityException();
     if(mode==4)return null;
     return folder;
   }
 }
 static class Flag {boolean value;boolean savedValue(){return value;}}
 static class BaseSettings {static Flag SAFE_MODE=new Flag(),PAUSED=new Flag();}
 static class Setting {static boolean paused;static void setPausedForProcess(boolean b){paused=b;}}
 static class Logger {
    static void printInfo(java.util.function.Supplier<String> s){}
    static void printException(java.util.function.Supplier<String> s,Throwable t){}
 }
 enum Reason {NONE, SWITCH, CRASH_LOOP, MARKER_FILE}
 static final String MARKER_FILE_NAME="hushgram-safe-mode";
 static AtomicBoolean STARTED=new AtomicBoolean();
 static Context appContext;static File filesDir;static long startElapsed;
 static int starts;static Runnable whileDecidingForTests;static Reason reason=Reason.NONE;
 static void countLastStart(Context c){starts++;}
 """+start+marker+"""
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
    name=args[0];fallback=args[1];isolated=Boolean.parseBoolean(args[2]);
    Context c=new Context();c.folder=new File(args[3]);
    c.mode=Integer.parseInt(args[4]);String scenario=args[5];
    BaseSettings.SAFE_MODE.value=scenario.equals("safe");
    BaseSettings.PAUSED.value=scenario.equals("pause");
    File file=new File(c.folder,MARKER_FILE_NAME);
    if(scenario.equals("marker"))file.createNewFile();
    onProcessStart(c);onProcessStart(c);
    if(scenario.equals("skip")){
       check(!STARTED.get() && markerFile(c)==null && c.calls==0 && c.dirs==0 && starts==0 && Handler.queue.isEmpty());
       return;
    }
    check(starts==1 && c.dirs==1);
    if(scenario.equals("late")){
       check(!Setting.paused && Handler.queue.size()==1);
       file.createNewFile();c.mode=0;
    }
    while(!Handler.queue.isEmpty()){check(Handler.delays.size()<=3); Handler.queue.remove().run();}
    if(scenario.equals("missing"))check(Handler.delays.equals(List.of(500L,2000L,8000L)) && !Setting.paused && c.calls==(c.mode==1?0:4));
    if(scenario.equals("marker")||scenario.equals("late"))check(reason==Reason.MARKER_FILE && Setting.paused && clearMarker(file));
    if(scenario.equals("safe"))check(reason==Reason.CRASH_LOOP && Setting.paused);
    if(scenario.equals("pause"))check(reason==Reason.SWITCH && Setting.paused);
    if(scenario.equals("ok"))check(reason==Reason.NONE && !Setting.paused && c.calls==1);
    if(!scenario.equals("missing")&&!scenario.equals("late"))check(Handler.delays.isEmpty());
    check(starts==1);
 }
}
"""
pkg="com.instagram.android"
warmer=pkg+":zygote_warmer:com.facebook.browser.helium.preload.AppZygoteWarmerService"
cases=[(warmer,"",False,2,"skip"),("",warmer,False,2,"skip"),(pkg+":sandboxed_process0","",False,2,"skip"),
       (pkg+":com.facebook.browser.helium.SandboxedService","",False,2,"skip"),(pkg,"",True,2,"skip"),
       (pkg,"",False,0,"ok"),(pkg+":push","",False,0,"ok"),(pkg,"",False,0,"marker"),
       (pkg,"",False,2,"pause"),(pkg,"",False,1,"safe")]
cases.extend((pkg,"",False,m,s) for m in range(1,5) for s in ("missing","late"))
with tempfile.TemporaryDirectory() as tmp:
    f=Path(tmp)/'Startup.java'
    f.write_text(test)
    subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main',str(f)],check=True)
    for name,fallback,isolated,mode,scenario in cases:
        subprocess.run(['java','-cp',tmp,'Startup',name,fallback,str(isolated),tmp,str(mode),scenario],check=True)
    print(len(cases),"host scenarios passed. Framework, filesystem service and crash counter simulated.")

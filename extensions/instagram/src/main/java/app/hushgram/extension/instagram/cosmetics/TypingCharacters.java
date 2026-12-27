/* Adapted from InstaEclipse TypingDotsHook, GPL-3.0-only. */
package app.hushgram.extension.instagram.cosmetics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.Utils;

public final class TypingCharacters {
    private static Method androidView;
    private static Class<?> modifierType;
    private static Object factory,companion;
    private static boolean broken;
    private static CharacterStyle style(){
        return !Utils.settingsReady()?CharacterStyle.OFF:Settings.COSMETIC_SYNC.get()
                ?Settings.COSMETIC_REELS.get():Settings.COSMETIC_TYPING.get();
    }
    /** Class and method are discovered at patch time, never taken from another version's DexKit cache. */
    public static boolean draw(Object composer,Object modifier,int changed,int defaults,String owner,String method){
        if(broken||style()==CharacterStyle.OFF||composer==null||Settings.COSMETIC_TYPING_LOOK.get()==CosmeticLook.ORIGINAL)return false;
        try{
            if(androidView==null){
                ClassLoader cl=composer.getClass().getClassLoader();
                Class<?> cls=Class.forName(owner,false,cl), fn=Class.forName("kotlin.jvm.functions.Function1",false,cl);
                Method found=null;
                for(Method m:cls.getDeclaredMethods()){
                    Class<?>[] p=m.getParameterTypes();
                    if(!m.getName().equals(method)||!Modifier.isStatic(m.getModifiers())||m.getReturnType()!=void.class
                        ||p.length!=6||!p[0].isInstance(composer)||!p[1].isInterface()||p[2]!=fn||p[3]!=fn
                        ||p[4]!=int.class||p[5]!=int.class)continue;
                    if(found!=null)return false;
                    found=m;
                }
                if(found==null){broken=true;return false;}
                Class<?> mt=found.getParameterTypes()[1];
                for(Field f:mt.getDeclaredFields()){
                    if(!Modifier.isStatic(f.getModifiers())||!mt.isAssignableFrom(f.getType()))continue;
                    f.setAccessible(true);Object v=f.get(null);
                    if(mt.isInstance(v)){companion=v;break;}
                }
                factory=Proxy.newProxyInstance(cl,new Class<?>[]{fn},(proxy,m,a)->{
                    switch(m.getName()){
                        case "invoke":return new DotsView((Context)a[0]);
                        case "equals":return proxy==a[0];
                        case "hashCode":return System.identityHashCode(proxy);
                        case "toString":return "HushGramTypingDots";
                        default:return null;
                    }
                });
                found.setAccessible(true);modifierType=mt;androidView=found;
            }
            Object mod=(defaults&1)!=0||modifier==null?companion:modifier;
            if(mod==null||!modifierType.isInstance(mod))return false;
            androidView.invoke(null,composer,mod,factory,null,0,4);
            return true;
        }catch(Exception|LinkageError failure){broken=true;return false;}
    }
    private static final class DotsView extends View {
        private final float dp;
        private final Paint plain=new Paint(Paint.ANTI_ALIAS_FLAG);
        private TypingArt art;
        DotsView(Context c){super(c);dp=getResources().getDisplayMetrics().density;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        @Override protected void onMeasure(int w,int h){
            setMeasuredDimension(resolveSize(Math.round(TypingArt.WIDTH_DP*dp),w),resolveSize(Math.round(TypingArt.HEIGHT_DP*dp),h));
        }
        @Override protected void onDraw(Canvas c){
            CharacterStyle s=style();
            CosmeticLook look=s==CharacterStyle.OFF ? CosmeticLook.ORIGINAL : Settings.COSMETIC_TYPING_LOOK.get();
            if(look!=CosmeticLook.ORIGINAL){
                boolean moving=CosmeticMotion.moving(this);
                int save=c.save();
                try {
                    if(art==null||art.style()!=s.sourceId)art=new TypingArt(s.sourceId);
                    art.look(look.id);
                    art.draw(c,getWidth(),getHeight(),dp,moving?SystemClock.uptimeMillis():0);
                    if(moving)CosmeticMotion.request(this,33);
                    return;
                }catch(RuntimeException|LinkageError ignored){art=null;}
                finally{c.restoreToCount(save);}
            }
            // A composed AndroidView can outlive a settings switch; show still native-like dots until recomposed.
            plain.setColor(CosmeticMotion.dark(this)?0xffbbbbbb:0xff777777);
            for(int i=-1;i<=1;i++)c.drawCircle(getWidth()/2f+i*10*dp,getHeight()/2f,3*dp,plain);
        }
        @Override protected void onWindowVisibilityChanged(int visibility){super.onWindowVisibilityChanged(visibility);if(visibility==VISIBLE)invalidate();else CosmeticMotion.cancel(this);}
    }
}

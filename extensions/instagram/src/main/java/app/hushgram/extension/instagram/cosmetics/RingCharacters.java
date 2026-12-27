package app.hushgram.extension.instagram.cosmetics;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.RectF;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.instagram.stories.StoryRing;
import app.hushgram.extension.shared.Utils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.WeakHashMap;

/** Called from the already verified HushGram GradientSpinner hook. Native states win. */
public final class RingCharacters {
    private static final WeakHashMap<View,RingArt> ARTS = new WeakHashMap<>();
    private static Class<?> inspected;
    // Use a single last-class hit, never a map retaining every observed subclass.
    private static Class<?> resolvedView;
    private static Field state,mode,box,gradient;
    private static Field[] colors;
    private static Method width;
    private static boolean verified;
    private static final float[] HSV = new float[3];
    private static boolean has(Class<?> t,String n) {
        for (Object e:t.getEnumConstants()) if (((Enum<?>)e).name().equals(n)) return true;
        return false;
    }
    private static boolean named(Object o,String name){return o instanceof Enum<?> && ((Enum<?>)o).name().equals(name);}
    private static boolean fields(Class<?> type) {
        if (type != null && type == resolvedView) return verified;
        Class<?> actual = type;
        while(type!=null&&!type.getName().equals("com.instagram.ui.widget.gradientspinner.GradientSpinner"))type=type.getSuperclass();
        if(type==null)return false;
        resolvedView = actual;
        if (type == inspected) return verified;
        inspected=type; verified=false; state=mode=box=gradient=null; width=null;
        ArrayList<Field> cs=new ArrayList<>();
        try {
            // Named class rather than an assumed obfuscated field ID. Reject ambiguity.
            for (Field f:type.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> t=f.getType();
                if(t==RectF.class){if(box!=null)return false;box=f;}
                else if(t==LinearGradient.class){if(gradient!=null)return false;gradient=f;}
                else if(t==int[].class)cs.add(f);
                else if(t.isEnum()){
                    if(has(t,"ACTIVE")&&has(t,"INACTIVE")){if(state!=null)return false;state=f;}
                    if(has(t,"SOLID")&&has(t,"SPINNING")){if(mode!=null)return false;mode=f;}
                }
            }
            if(state==null||mode==null||box==null||gradient==null||cs.isEmpty())return false;
            width=type.getDeclaredMethod("getActiveStrokeWidth");
            if(width.getReturnType()!=float.class)return false;
            width.setAccessible(true);
            colors=cs.toArray(new Field[0]);
            for(Field f:new Field[]{state,mode,box,gradient})f.setAccessible(true);
            for(Field f:colors)f.setAccessible(true);
            return verified=true;
        } catch (Exception | LinkageError e) {return false;}
    }
    public static boolean draw(View v, Canvas c) {
        try {
            if(!Utils.settingsReady() || StoryRing.picksColor() || (Settings.ACCENT_COLOR.get() && Settings.ACCENT_RINGS.get()))return false;
            CharacterStyle s=Settings.COSMETIC_SYNC.get()?Settings.COSMETIC_REELS.get():Settings.COSMETIC_RING.get();
            if(s==CharacterStyle.OFF||!CosmeticMotion.visible(v)||!fields(v.getClass()))return false;
            if(!named(state.get(v),"ACTIVE")||!named(mode.get(v),"SOLID")||gradient.get(v)==null)return false;
            boolean anyColor=false;
            for(Field f:colors){
                int[] a=(int[])f.get(v);
                if(a==null||a.length==0)continue;
                anyColor=true;
                for(int color:a){
                    Color.colorToHSV(color,HSV);
                    if(HSV[0]>=80 && HSV[0]<=170 && HSV[1]>.3f)return false;
                }
            }
            if(!anyColor)return false;
            RectF rect=(RectF)box.get(v);
            float w=(Float)width.invoke(v);
            if(rect==null||w<=0||!Float.isFinite(w)||rect.width()<=w*2||rect.height()<=w*2)return false;
            int percent=Settings.COSMETIC_RING_SPEED.get().percent;
            boolean moving=percent>0 && CosmeticMotion.motionAllowed(v);
            RingArt.SPEED=ignored->Settings.COSMETIC_RING_SPEED.get().percent;
            float r=Math.min(rect.width(),rect.height())/2f;
            if(Build.VERSION.SDK_INT>=33 && c.isHardwareAccelerated()){
                int key=s.sourceId*4+(r+w/2<24*v.getResources().getDisplayMetrics().density?1:0);
                if(CharacterSceneGpu.ring(c,key,rect.centerX(),rect.centerY(),r,w,moving?CosmeticMotion.seconds()*percent/100f:0f,CosmeticMotion.dark(v))){
                    if(moving)CosmeticMotion.request(v,50);
                    return true;
                }
                if(!moving && !CharacterSceneGpu.failed(key))CosmeticMotion.request(v,250);
            }
            RingArt art=ARTS.get(v);
            if(art==null||art.style()!=s.sourceId){art=new RingArt(s.sourceId,System.identityHashCode(v));ARTS.put(v,art);}
            int save=c.save();
            try{art.draw(c,rect,w,moving?SystemClock.uptimeMillis():0,moving);}
            finally{c.restoreToCount(save);}
            if(moving)CosmeticMotion.request(v,50);
            return true;
        } catch (Exception | LinkageError e) {return false;}
    }
}

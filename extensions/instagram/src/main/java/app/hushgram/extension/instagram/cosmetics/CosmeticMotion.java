package app.hushgram.extension.instagram.cosmetics;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.os.PowerManager;
import android.os.SystemClock;
import android.graphics.Rect;
import android.view.View;

public final class CosmeticMotion {
    private CosmeticMotion() {}
    // All cosmetic draw hooks run on the main thread. Only one pending wakeup per view.
    private static final java.util.WeakHashMap<View,Frame> frames=new java.util.WeakHashMap<>();
    private static final class Frame extends java.lang.ref.WeakReference<View>
            implements Runnable, View.OnAttachStateChangeListener {
        long due;
        Frame(View v){super(v);}
        @Override public void run(){
            due=0;
            View v=get();
            if(v!=null && visible(v)) v.invalidate();
        }
        @Override public void onViewAttachedToWindow(View v){}
        @Override public void onViewDetachedFromWindow(View v){
            if(due!=0)v.removeCallbacks(this);
            v.removeOnAttachStateChangeListener(this);
            frames.remove(v);
            due=0;
            clear();
        }
    }
    public static void request(View v,int delay){
        if(!shown(v)){
            cancel(v);
            return;
        }
        // Slow decorative redraws only. Instagram still drives playback and touch events.
        delay = adaptiveDelay(delay, thermal);
        Frame f=frames.get(v);
        if(f==null){
            f=new Frame(v);
            frames.put(v,f);
            v.addOnAttachStateChangeListener(f);
        }
        long due=SystemClock.uptimeMillis()+delay;
        if(f.due!=0){
            if(f.due<=due)return;
            v.removeCallbacks(f);
        }
        f.due=due;
        // Queue at the animation phase, leaving the actual refresh rate to the display.
        v.postOnAnimationDelayed(f,delay);
    }
    static void cancel(View v) {
        Frame f=frames.get(v);
        if(f!=null && f.due!=0){
            v.removeCallbacks(f);
            f.due=0;
        }
    }
    private static long powerUntil;
    private static boolean lowPower;
    private static int thermal;
    static int adaptiveDelay(int requested, int status) {
        if (status >= 4) return Math.max(requested, 250);
        if (status >= 3) return Math.max(requested, 100);
        if (status >= 2) return Math.max(requested, 50);
        return requested;
    }
    static boolean warmDevice(){return thermal >= 2;}
    public static boolean motionAllowed(View v){
        if(!ValueAnimator.areAnimatorsEnabled())return false;
        long now=SystemClock.uptimeMillis();
        if(now>=powerUntil){
            PowerManager pm=(PowerManager)v.getContext().getSystemService(Context.POWER_SERVICE);
            lowPower=pm!=null && pm.isPowerSaveMode();
            powerUntil=now+500;
            if (android.os.Build.VERSION.SDK_INT>=29 && pm!=null) {
                try { thermal=pm.getCurrentThermalStatus(); }
                catch(RuntimeException | LinkageError unavailable){thermal=0;}
            }
        }
        return !lowPower;
    }
    private static final Rect VISIBLE = new Rect();
    static boolean shown(View v) {
        return v.isAttachedToWindow() && v.isShown() && v.getWindowVisibility() == View.VISIBLE
                && v.getAlpha() > 0;
    }
    static boolean visible(View v) {
        return shown(v) && v.getGlobalVisibleRect(VISIBLE);
    }
    static boolean moving(View v) {
        return visible(v) && motionAllowed(v);
    }
    static boolean dark(View v) {
        return (v.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }
    static float time(View v) {
        return moving(v) ? seconds() : 0f;
    }
    static float seconds(){return (SystemClock.uptimeMillis() % 3600000L) / 1000f;
    }
}

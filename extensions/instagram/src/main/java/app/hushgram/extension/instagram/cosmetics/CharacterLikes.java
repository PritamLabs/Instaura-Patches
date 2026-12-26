package app.hushgram.extension.instagram.cosmetics;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import java.lang.ref.WeakReference;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.Utils;

public final class CharacterLikes {
    private static WeakReference<Object> current=new WeakReference<>(null);
    private static LikeBurst burst;
    private static WeakReference<Canvas> covered=new WeakReference<>(null);
    private static int saved;
    private static long started;

    private static boolean on() {
        return Utils.settingsReady() && Settings.COSMETIC_LIKE_FOLLOWS.get()
                && !Settings.CHANGE_LIKE_ANIMATION.get() && ValueAnimator.areAnimatorsEnabled()
                && !powerSave();
    }

    private static boolean powerSave(){
        android.content.Context c=Utils.getContext();
        android.os.PowerManager pm=c==null?null:(android.os.PowerManager)c.getSystemService(android.content.Context.POWER_SERVICE);
        return pm!=null && pm.isPowerSaveMode();
    }

    public static void played(Object heart) {
        if (!on()) return;
        CharacterStyle style=Settings.COSMETIC_SYNC.get()||Settings.COSMETIC_LIKE_USE_REELS.get()?Settings.COSMETIC_REELS.get():Settings.COSMETIC_LIKE.get();
        if (!style.available()) return;
        started=SystemClock.uptimeMillis();
        current=new WeakReference<>(heart);
        burst=LikeBurst.of(style.sourceId,started);
    }

    /** Draw cosmetic in the actual heart bounds, never intercept a like event. */
    public static void begin(Object heart, Canvas c) {
        if (c==null || heart!=current.get() || burst==null || !(heart instanceof Drawable) || !on()) return;
        Drawable d=(Drawable)heart;
        Rect b=d.getBounds();
        if(b.isEmpty()) return;
        long now=SystemClock.uptimeMillis();
        if(now-started >= LikeBurst.DURATION_MS) { burst=null; current.clear(); return; }
        int n=c.save();
        try {
            boolean drew=burst.draw(c,b.exactCenterX(),b.exactCenterY(),Math.min(b.width(),b.height()),now);
            if(drew) {
                c.clipRect(0,0,0,0);
                covered=new WeakReference<>(c);saved=n;
                d.invalidateSelf();
                return;
            }
        } catch(RuntimeException | LinkageError failure) { burst=null; }
        c.restoreToCount(n);
    }

    public static void end() {
        Canvas c=covered.get();covered.clear();
        if(c!=null) { try { c.restoreToCount(saved); } catch(RuntimeException ignored) {} }
    }
}

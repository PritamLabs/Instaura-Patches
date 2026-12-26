package app.hushgram.extension.instagram.cosmetics;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.Utils;

/** Per-frame story segments from HushGram's existing bytecode hook. */
public final class StoryCharacters {
    private static final int MAX = 128;
    private static final class Part {
        final RectF box = new RectF();
        final Paint paint = new Paint();
        float rx, ry;
        void set(RectF r, Paint p, float x, float y) { box.set(r); paint.set(p); rx=x; ry=y; }
        void replay(Canvas c) { c.drawRoundRect(box,rx,ry,paint); }
    }
    private static final Part[] parts = new Part[MAX];
    private static final ArrayList<RectF> filled = new ArrayList<>(MAX);
    private static final WeakHashMap<View, StoryBarArt> arts = new WeakHashMap<>();
    private static WeakReference<View> owner = new WeakReference<>(null);
    private static CharacterStyle selected = CharacterStyle.OFF;
    private static int count;
    private static boolean enabled, seenEnd, nativeShader;

    public static boolean begin(View view) {
        if(count!=0)clear();
        nativeShader=false;
        if(owner.get()!=view) owner = new WeakReference<>(view);
        selected = Utils.settingsReady() ? (Settings.COSMETIC_SYNC.get() ? Settings.COSMETIC_REELS.get()
                : Settings.COSMETIC_STORY.get()) : CharacterStyle.OFF;
        enabled = seenEnd && selected.available() && Settings.COSMETIC_STORY_LOOK.get() != CosmeticLook.ORIGINAL;
        return enabled;
    }

    public static boolean segment(Canvas c, RectF r, float rx, float ry, Paint p) {
        if (!enabled) return false;
        if (count >= MAX) {
            replay(c); enabled=false; return false;
        }
        if (parts[count] == null) parts[count] = new Part();
        parts[count++].set(r,p,rx,ry);
        if (p.getShader() != null) nativeShader=true;
        return true;
    }

    private static void clear() { for(int i=0;i<count;i++) parts[i].paint.reset(); count=0; filled.clear(); }
    private static void replay(Canvas c) { for(int i=0;i<count;i++) parts[i].replay(c); clear(); }

    public static void end(Canvas canvas) {
        seenEnd=true;
        if (!enabled) return;
        enabled=false;
        View v=owner.get();
        if (v == null || nativeShader || count == 0) { replay(canvas); return; }
        float l=Float.MAX_VALUE, r=-Float.MAX_VALUE, radius=0, hx=Float.NaN, hy=0;
        int dir=1; Part track=null;
        try {
            for (int i=0;i<count;i++) {
                Part part=parts[i]; RectF b=part.box;
                l=Math.min(l,b.left); r=Math.max(r,b.right);
                if(part.paint.getAlpha()<250) { track=part; continue; }
                filled.add(b); radius=part.rx;
                if(track!=null && Math.abs(track.box.top-b.top)<.5f && b.width()<track.box.width()-.5f) {
                    dir=b.left>track.box.left+.5f && Math.abs(b.right-track.box.right)<.5f ? -1:1;
                    hx=dir>0?b.right:b.left; hy=b.centerY();
                }
                track=null;
            }
            if(filled.isEmpty() || r<=l) { replay(canvas); return; }
            for(int i=0;i<count;i++) if(parts[i].paint.getAlpha()<250) parts[i].replay(canvas);
            StoryBarArt art=arts.get(v);
            if(art==null || art.style()!=selected.sourceId) { art=new StoryBarArt(selected.sourceId); arts.put(v,art); }
            boolean moving=CosmeticMotion.moving(v);
            int save=canvas.save();
            try {
                float t=moving ? (SystemClock.uptimeMillis()%2100000L)/1000f : 0f;
                art.look(Settings.COSMETIC_STORY_LOOK.get().id);
                art.draw(canvas,filled,radius,l,r,hx,hy,dir,v.getResources().getDisplayMetrics().density,t);
            } finally { canvas.restoreToCount(save); }
            if(moving) CosmeticMotion.request(v,33);
        } catch (RuntimeException | LinkageError failure) { replay(canvas); }
        finally { clear(); }
    }
}

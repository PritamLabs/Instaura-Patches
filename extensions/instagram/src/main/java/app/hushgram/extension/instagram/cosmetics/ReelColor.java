/* Derived from InstaEclipse v1.0.0, GPL-3.0-only. Copyright ReSo7200 and contributors. */
package app.hushgram.extension.instagram.cosmetics;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;



/**
 * The main colour of the reel on screen, for the seek bar to wear: a thumbnail of the playing video
 * (a few hundred pixels, never kept) is looked at every second or so. Main thread only.
 */
public final class ReelColor {

    private static final int W = 12, H = 20;
    private static final long EVERY_MS = 1200;

    private float[] color;
    private long nextAt;
    private java.lang.ref.WeakReference<View> lastVideo;
    private int failures;
    private void miss(){
        color=null;
        failures=Math.min(4,failures+1);
        nextAt=SystemClock.uptimeMillis()+Math.min(10000L,EVERY_MS << failures);
    }
    private boolean busy, logged;
    private Bitmap thumb;
    private final Rect visible = new Rect();
    private final View[] bestView = new View[1];
    private final int[] area = new int[1];
    private int[] pixels;
    private final float[] weights=new float[12], hsvBuffer=new float[3];
    private final float[][] sums=new float[12][3];
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private java.lang.ref.WeakReference<View> pendingBar;
    private java.lang.ref.WeakReference<View> pendingSource;
    private final PixelCopy.OnPixelCopyFinishedListener copied = result -> {
        busy=false;
        View source=pendingSource==null?null:pendingSource.get();
        View bar=pendingBar==null?null:pendingBar.get();
        pendingBar=null;
        pendingSource=null;
        color=null;
        if(source==null || bar==null)return;
        if(result!=PixelCopy.SUCCESS){miss();return;}
        try{
            if(source.getRootView()==bar.getRootView() && CosmeticMotion.visible(source)
                    && CosmeticMotion.visible(bar)){
                read();
                if(color!=null)bar.postInvalidateOnAnimation();
            }
        }catch(RuntimeException ignored){nextAt=SystemClock.uptimeMillis()+10000;}
    };

    public ReelColor() {}

    /** Red, green and blue, 0..1; null while the reel is black and white or has not been seen yet. */
    public float[] of(View bar) {
        long now = SystemClock.uptimeMillis();
        if (busy || now < nextAt) return color;
        nextAt = now + (CosmeticMotion.warmDevice()?EVERY_MS*2:EVERY_MS);
        try {
            area[0]=0;
            View video;
            try { video=find(bar.getRootView(),visible,bestView,area); }
            finally { bestView[0]=null; }
            if (video == null) { color = null; return null; }
            if(lastVideo==null || lastVideo.get()!=video){
                color=null;
                failures=0;
                lastVideo=new java.lang.ref.WeakReference<>(video);
            }
            if (thumb == null) thumb = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
            if (video instanceof TextureView) {
                TextureView t = (TextureView) video;
                if (t.isAvailable() && t.getBitmap(thumb) != null) read(); else color=null;
            } else if (video instanceof SurfaceView && ((SurfaceView) video).getHolder().getSurface().isValid()) {
                SurfaceView s = (SurfaceView) video;
                busy = true;
                pendingSource=new java.lang.ref.WeakReference<>(s);
                pendingBar=new java.lang.ref.WeakReference<>(bar);
                PixelCopy.request(s, thumb, copied, MAIN);
            } else color=null;
        } catch (RuntimeException | LinkageError t) {
            busy = false;
            pendingSource=null;
            pendingBar=null;
            color=null;
            nextAt = now + 10_000;
            if (!logged) android.util.Log.w("HushGram Cosmetics", "(InstaEclipse | ReelSeekBar): reel colour not readable: " + t);
            logged = true;
        }
        return color;
    }

    /** The video view with the most of itself on screen: the reels before and after are laid out too. */
    private static View find(View v, Rect r, View[] best, int[] area) {
        if (v.getVisibility() != View.VISIBLE || v.getAlpha() <= 0f) return best[0];
        if (v instanceof TextureView || v instanceof SurfaceView) {
            int a = v.getGlobalVisibleRect(r) ? r.width() * r.height() : 0;
            if (a > area[0]) {
                area[0] = a;
                best[0] = v;
            }
        } else if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup)v;
            for (int i = 0; i < g.getChildCount(); i++) find(g.getChildAt(i), r, best, area);
        }
        return best[0];
    }

    private void read() {
        failures=0;
        if(pixels==null)pixels=new int[W*H];
        thumb.getPixels(pixels, 0, W, 0, 0, W, H);
        color = dominant(pixels,weights,hsvBuffer,sums);
    }

    /** The strongest hue, not the average: averages of a picture are always mud. */
    static float[] main(int[] px) {
        return dominant(px,new float[12],new float[3],new float[12][3]);
    }
    private static float[] dominant(int[] px,float[] weight,float[] hsv,float[][] sum) {
        if(px.length==0)return null;
        java.util.Arrays.fill(weight,0f);
        for(float[] bin:sum)java.util.Arrays.fill(bin,0f);
        for (int c : px) {
            Color.colorToHSV(c, hsv);
            float w = hsv[1] * hsv[1] * hsv[2];
            if (hsv[1] < 0.18f || hsv[2] < 0.15f) continue;
            int b = (int) (hsv[0] / 30f) % 12;
            weight[b] += w;
            sum[b][0] += w * Color.red(c) / 255f;
            sum[b][1] += w * Color.green(c) / 255f;
            sum[b][2] += w * Color.blue(c) / 255f;
        }
        int best = 0;
        for (int i = 1; i < 12; i++) if (weight[i] > weight[best]) best = i;
        if (weight[best] < px.length * 0.008f) return null;
        float[] c = sum[best];
        float max = Math.max(c[0], Math.max(c[1], c[2])), min = Math.min(c[0], Math.min(c[1], c[2]));
        // Clean it up a little: full brightness, and never a washed out grey.
        float sat = max <= 0f ? 0f : (max - min) / max, want = Math.max(0.55f, Math.min(0.85f, sat * 1.25f)), k = sat <= 0f ? 0f : want / sat;
        for (int i = 0; i < 3; i++) c[i] = 1f - (1f - c[i] / max) * k;
        return c.clone();
    }
}

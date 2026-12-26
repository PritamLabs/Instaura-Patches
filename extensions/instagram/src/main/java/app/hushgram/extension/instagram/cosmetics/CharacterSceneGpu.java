package app.hushgram.extension.instagram.cosmetics;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RuntimeShader;
import androidx.annotation.RequiresApi;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Asset-local shader programs: no download, bounded cache, asynchronous compilation. */
@RequiresApi(33)
final class CharacterSceneGpu {
    private static final Map<Integer, Program> CACHE = new LinkedHashMap<>(12, .75f, true);
    private static final Set<Integer> PENDING = new HashSet<>(), FAILED = new HashSet<>();
    private static final Paint PAINT = new Paint();
    private static final class Program {
        final RuntimeShader shader;
        final boolean pack;
        Program(String source, boolean pack) { shader = new RuntimeShader(source); this.pack = pack; }
    }
    private static synchronized Program get(int key) {
        Program ready = CACHE.get(key);
        if (ready != null || FAILED.contains(key) || PENDING.contains(key)) return ready;
        // Bound outstanding work as well as resident native programs.
        if (PENDING.size() >= 8) return null;
        PENDING.add(key);
        SeekBarGpu.background(() -> {
            try {
                String source = EmbeddedPackShaders.source(key);
                boolean pack = source != null;
                if (!pack && key < 1000) {
                    int style = key / 4, kind = key % 4;
                    source = kind == 2 ? SceneShaders.chat(style) : kind == 1 ? SceneShaders.ringSmall(style) : SceneShaders.ring(style);
                    if (source == null && kind == 1) source = SceneShaders.ring(style);
                }
                if (source == null) { fail(key); return; }
                Program p = new Program(source, pack);
                synchronized (CharacterSceneGpu.class) {
                    CACHE.put(key, p);
                    while (CACHE.size() > 12) CACHE.remove(CACHE.keySet().iterator().next());
                }
            } catch (RuntimeException | LinkageError e) { fail(key); }
            finally { synchronized (CharacterSceneGpu.class) { PENDING.remove(key); } }
        });
        return null;
    }
    private static synchronized void fail(int key) { CACHE.remove(key); FAILED.add(key); }
    static synchronized boolean failed(int key) { return FAILED.contains(key); }

    static boolean ring(Canvas c,int key,float cx,float cy,float r,float w,float time,boolean dark) {
        if (!c.isHardwareAccelerated()) return false;
        Program p = get(key);
        if (p == null) return false;
        float outer = r + w / 2f, inner = Math.max(0f, outer - w * 2.25f), m = r + w * 1.7f;
        int save = c.save();
        try {
            c.translate(cx-m,cy-m);
            if (p.pack) {
                p.shader.setFloatUniform("iResolution",2*m,2*m);
                p.shader.setFloatUniform("iTime",time);
                p.shader.setFloatUniform("iDark",dark ? 1f : 0f);
                p.shader.setFloatUniform("iInner",inner);
                p.shader.setFloatUniform("iOuter",outer);
            } else {
                p.shader.setFloatUniform("uC",m,m);
                p.shader.setFloatUniform("uR",r);
                p.shader.setFloatUniform("uW",w);
                p.shader.setFloatUniform("uA",inner);
                p.shader.setFloatUniform("uT",time % (SceneShaders.RING_LOOP / 1000f));
                p.shader.setFloatUniform("uDark",dark ? 1f : 0f);
            }
            PAINT.setShader(p.shader);
            c.drawRect(0,0,2*m,2*m,PAINT);
            return true;
        } catch (RuntimeException | LinkageError e) { fail(key); return false; }
        finally { PAINT.setShader(null); c.restoreToCount(save); }
    }
    static boolean chat(Canvas c,int key,float left,float top,float width,float height,float time,boolean dark) {
        if (!c.isHardwareAccelerated() || width <= 0 || height <= 0) return false;
        Program p = get(key);
        if (p == null) return false;
        int save = c.save();
        try {
            c.translate(left,top);
            p.shader.setFloatUniform(p.pack ? "iResolution" : "uRes",width,height);
            p.shader.setFloatUniform(p.pack ? "iTime" : "uT",p.pack ? time : time % (SceneShaders.CHAT_LOOP / 1000f));
            p.shader.setFloatUniform(p.pack ? "iDark" : "uDark",dark ? 1f : 0f);
            PAINT.setShader(p.shader);
            c.drawRect(0,0,width,height,PAINT);
            return true;
        } catch (RuntimeException | LinkageError e) { fail(key); return false; }
        finally { PAINT.setShader(null); c.restoreToCount(save); }
    }
}

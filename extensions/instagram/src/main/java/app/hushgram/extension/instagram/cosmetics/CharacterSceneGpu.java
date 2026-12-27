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
    private static final class Program {
        final RuntimeShader shader;
        final boolean pack;
        // Set only while drawing under this program's lock. The LRU bounds these objects too.
        final Paint paint = new Paint();
        private float a, b, clock;
        private boolean night, initialized, ring;
        void uniforms(boolean isRing, float x, float y, float time, boolean dark) {
            boolean fresh = !initialized || ring != isRing;
            if (fresh || x != a || y != b) {
                if (isRing) {
                    float outer = x + y / 2f, inner = Math.max(0f, outer - y * 2.25f), m = x + y * 1.7f;
                    if (pack) {
                        shader.setFloatUniform("iResolution", 2*m, 2*m);
                        shader.setFloatUniform("iInner", inner);
                        shader.setFloatUniform("iOuter", outer);
                    } else {
                        shader.setFloatUniform("uC", m, m);
                        shader.setFloatUniform("uR", x);
                        shader.setFloatUniform("uW", y);
                        shader.setFloatUniform("uA", inner);
                    }
                } else shader.setFloatUniform(pack ? "iResolution" : "uRes", x, y);
            }
            if (fresh || night != dark) shader.setFloatUniform(pack ? "iDark" : "uDark", dark ? 1f : 0f);
            if (fresh || time != clock) {
                float period = (isRing ? SceneShaders.RING_LOOP : SceneShaders.CHAT_LOOP) / 1000f;
                shader.setFloatUniform(pack ? "iTime" : "uT", pack ? time : time % period);
            }
            a=x; b=y; clock=time; ring=isRing; night=dark; initialized=true;
        }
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
        float m = r + w * 1.7f;
        return draw(c,key,p,cx-m,cy-m,2*m,2*m,true,r,w,time,dark);
    }
    static boolean chat(Canvas c,int key,float left,float top,float width,float height,float time,boolean dark) {
        if (!c.isHardwareAccelerated() || width <= 0 || height <= 0) return false;
        Program p = get(key);
        return p != null && draw(c,key,p,left,top,width,height,false,width,height,time,dark);
    }
    private static boolean draw(Canvas c,int key,Program p,float left,float top,float width,float height,
                                boolean ring,float x,float y,float time,boolean dark) {
        int save=c.save();
        try {
            c.translate(left,top);
            synchronized (p) {
                p.uniforms(ring,x,y,time,dark);
                p.paint.setShader(p.shader);
                try { c.drawRect(0,0,width,height,p.paint); }
                finally { p.paint.setShader(null); }
            }
            return true;
        } catch (RuntimeException | LinkageError e) { fail(key); return false; }
        finally { c.restoreToCount(save); }
    }
}

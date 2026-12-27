/* Adapted from InstaEclipse v1.0.0 PlacePreviewView, ReSo7200 and contributors, GPL-3.0-only. */
package app.hushgram.extension.instagram.cosmetics;
import app.hushgram.extension.instagram.settings.Settings;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

public final class PlacePreviewView extends View {

    public static final int REELS = 0, FEED = 1, REFRESH = 2, LIKE = 3, STORY = 4, CHAT = 5, RING = 6, VOICE = 7, TYPING = 8;

    private static final float[][] AVATARS = {{0.93f, 0.55f, 0.45f}, {0.45f, 0.62f, 0.93f}, {0.55f, 0.80f, 0.55f}, {0.85f, 0.62f, 0.90f}};

    private final int place;
    private int style;
    private final float dp;
    private final boolean dark;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private long born;
    private SeekBarArt bar;
    private StoryBarArt story;
    private RingArt[] rings;
    private TypingArt typing;
    private LikeBurst burst;
    private float burstX, burstY;
    private long nextLike;
    private final List<RectF> filled = new ArrayList<>();
    private final RectF[] played = {new RectF(), new RectF(), new RectF()};
    /** The story bar's or typing dots' look (StoryBarArt.LOOK_*); Instagram's own draws like no design. */
    private int look;
    private float[] wave;
    private int waveCount;
    private int waveSeed = 7;
    private int key, speed;
    private int[] palette;
    private boolean failed,staticLike;
    private long waitingSince;
    private android.graphics.LinearGradient backdrop;
    private android.graphics.Path heart;
    private android.graphics.Matrix ringTransform;
    private static final float[][] BUBBLES={{0f,.55f},{1f,.45f},{0f,.35f},{1f,.6f}};
    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);
        backdrop=null;
        waitingSince=0;
    }
    private boolean waiting;
    private static CharacterStyle synced(CharacterStyle local) {
        return Settings.COSMETIC_SYNC.get()?Settings.COSMETIC_REELS.get():local;
    }
    public PlacePreviewView(Context ctx, String name, Enum<?> option) {
        super(ctx);
        dark=true;
        dp=ctx.getResources().getDisplayMetrics().density;
        if(name.equals(Settings.COSMETIC_FEED.key)) place=FEED;
        else if(name.equals(Settings.COSMETIC_REELS.key)) place=REELS;
        else if(name.equals(Settings.COSMETIC_REFRESH.key)) place=REFRESH;
        else if(name.equals(Settings.COSMETIC_LIKE.key)) place=LIKE;
        else if(name.equals(Settings.COSMETIC_STORY.key)||name.equals(Settings.COSMETIC_STORY_LOOK.key)) place=STORY;
        else if(name.equals(Settings.COSMETIC_CHAT.key)||name.equals(Settings.COSMETIC_WALLPAPER.key)) place=CHAT;
        else if(name.equals(Settings.COSMETIC_RING.key)||name.equals(Settings.COSMETIC_RING_SPEED.key)) place=RING;
        else if(name.equals(Settings.COSMETIC_VOICE.key)) place=VOICE;
        else place=TYPING;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setClickable(false);
        bindChoice(option);
    }

    // A dialog only recycles within one surface, so its size and background stay valid.
    public void bindChoice(Enum<?> option) {
        CosmeticMotion.cancel(this);
        bar=null;story=null;rings=null;typing=null;burst=null;palette=null;
        failed=waiting=staticLike=false;
        waitingSince=0;
        waveCount=0;waveSeed=7;
        born=SystemClock.uptimeMillis()-650;
        nextLike=born;
        fill.reset();fill.setAntiAlias(true);
        int id=option instanceof CharacterStyle?((CharacterStyle)option).sourceId:0;
        if(option instanceof CosmeticLook || option instanceof RingSpeed){
            CharacterStyle active=synced(place==STORY?Settings.COSMETIC_STORY.get():
                    place==RING?Settings.COSMETIC_RING.get():Settings.COSMETIC_TYPING.get());
            id=active==CharacterStyle.OFF?CharacterStyle.CAT.sourceId:active.sourceId;
        }
        style=id;
        key=option instanceof WallpaperStyle?((WallpaperStyle)option).key:style==0?0:style*4+2;
        speed=place!=RING?100:option instanceof RingSpeed?((RingSpeed)option).percent:Settings.COSMETIC_RING_SPEED.get().percent;
        look=place!=STORY && place!=TYPING?0:option instanceof CosmeticLook?((CosmeticLook)option).id:
                (place==STORY?Settings.COSMETIC_STORY_LOOK.get():Settings.COSMETIC_TYPING_LOOK.get()).id;
        if(option instanceof CharacterStyle && look==StoryBarArt.LOOK_PLAIN)look=0;
        if(place==VOICE && style>0)palette=StoryBarArt.palette(style);
        invalidate();
    }

    // ListView may bind many rows for measurement without drawing any of them.
    private void prepareArt(){
        if(style<=0)return;
        if((place==FEED || place==REFRESH || place==REELS) && bar==null)
            bar=new SeekBarArt(style);
        if(place==STORY && story==null && look!=StoryBarArt.LOOK_PLAIN){
            story=new StoryBarArt(style);story.look(look);
        }
        if(place==TYPING && typing==null && look!=StoryBarArt.LOOK_PLAIN){
            typing=new TypingArt(style);typing.look(look);
        }
    }
    @Override public void onStartTemporaryDetach(){
        CosmeticMotion.cancel(this);
        super.onStartTemporaryDetach();
    }
    @Override public void onFinishTemporaryDetach(){
        super.onFinishTemporaryDetach();
        invalidate();
    }
    public int heightPx(){return Math.round(dp*(place==CHAT?168:place==FEED||place==REFRESH||place==LIKE?128:place==STORY?78:100));}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();born=SystemClock.uptimeMillis()-650;nextLike=born;waitingSince=0;waveCount=0;invalidate();}
    @Override protected void onDetachedFromWindow(){burst=null;staticLike=false;super.onDetachedFromWindow();}
    @Override protected void onWindowVisibilityChanged(int v){super.onWindowVisibilityChanged(v);if(v==VISIBLE)invalidate();else CosmeticMotion.cancel(this);}
    @Override protected void onDraw(Canvas c){
        int w=getWidth(),h=getHeight();
        if(w<80*dp||h==0||!CosmeticMotion.shown(this)){
            CosmeticMotion.cancel(this);
            return;
        }
        // The preview adapter already paints the opaque rounded background.
        if(getBackground()==null)c.drawColor(0xff20232d);
        boolean focused=hasWindowFocus();
        if(!focused)waitingSince=0;
        boolean animate=focused&&CosmeticMotion.moving(this);
        long now=animate?SystemClock.uptimeMillis():born+650;
        int save=c.save();
        waiting=false;
        try{
        if(!failed)prepareArt();
        // Use a sample frame during reduced motion, even after a burst has finished.
        if(!animate && place==LIKE && style>0 && !staticLike){
            burst=LikeBurst.of(style,now-320,getContext());
            burstX=w*.5f;burstY=h*.5f;staticLike=true;
        }else if(animate && staticLike){staticLike=false;burst=null;nextLike=now;}
            if(!failed)switch(place){
                case FEED:drawFeed(c,w,h,now);break;
                case REELS:drawReels(c,w,h,now);break;
                case REFRESH:drawRefresh(c,w,h,now);break;
                case LIKE:drawLike(c,w,h,now);break;
                case STORY:drawStory(c,w,h,now);break;
                case CHAT:drawChat(c,w,h,now);break;
                case RING:drawRings(c,w,h,now);break;
                case VOICE:drawVoice(c,w,h,now);break;
                case TYPING:drawTyping(c,w,h,now);break;
            }
        }catch(RuntimeException|LinkageError e){failed=true;}
        finally{c.restoreToCount(save);}
        // Scrolling can draw a row many times per frame. Timeout by elapsed time, not draws.
        long clock=SystemClock.uptimeMillis();
        if(!waiting || !focused)waitingSince=0;
        else if(waitingSince==0)waitingSince=clock;
        if(waiting && bar!=null && (!SeekBarArt.available(style) || !bar.canAnimate(c))){
            failed=true;
        }
        if(failed || waiting && focused && clock-waitingSince>=4000){
            fill.reset();fill.setAntiAlias(true);fill.setTextSize(13*dp);fill.setColor(0xffeeeeff);
            c.drawText("Preview unavailable",12*dp,h*.55f,fill);return;
        }
        if(waiting && focused && (animate || CosmeticMotion.visible(this)))CosmeticMotion.request(this,clock-waitingSince<800?100:250);
        else if(animate) {
            int delay=nextFrameDelay(now);
            if(delay>0)CosmeticMotion.request(this,delay);
        }
    }
    private int nextFrameDelay(long now) {
        if ((place==RING && (style==0 || speed==0)) || (place==CHAT && key==0)) return 0;
        if (place==LIKE) {
            if (style==0) {
                long phase=(now-born)%2600L;
                if (phase>=1000) return (int)(2600-phase);
            } else if (burst==null && now<nextLike) return (int)(nextLike-now);
        }
        // Sample the active waveform at the same cadence as the recorder.
        return place==VOICE && style!=0 ? 33 : 42;
    }
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus){waitingSince=0;invalidate();}else CosmeticMotion.cancel(this);}
    private void stockBar(Canvas c, float l, float r, float cy, float prog, boolean grabbed) {
        float th = (grabbed ? 4f : 2f) * dp;
        line(c, l, cy - th / 2f, r, th, 0x4DFFFFFF);
        float x = l + (r - l) * prog;
        line(c, l, cy - th / 2f, x, th, 0xFFFFFFFF);
        fill.setColor(0xFFFFFFFF);
        c.drawCircle(x, cy, (grabbed ? 7f : 5f) * dp, fill);
    }

    /** A reel with Instagram's bar: no design, as Instagram draws it. */
    private void drawReels(Canvas c, int w, int h, long now) {
        float ph = (now - born) % 9000L / 9000f;
        if(style>0){
            float unit=Math.min(dp*1.3f,h/(45f+bar.below()));
            waiting=!bar.draw(c,18*dp,w-18*dp,h*.60f,.1f+.80f*ph,false,unit,now);
            return;
        }
        stockBar(c, 18f * dp, w - 18f * dp, h * 0.70f, 0.08f + 0.92f * ph, ph > 0.33f && ph < 0.55f);
    }

    /** Instagram's heart: pops up, settles and fades. */
    private void stockHeart(Canvas c, float cx, float cy, float size, float k) {
        float s = k < 0.18f ? k / 0.18f * 1.2f : k < 0.3f ? 1.2f - (k - 0.18f) / 0.12f * 0.2f : 1f;
        int alpha = k < 0.7f ? 255 : (int) (255 * Math.max(0f, 1f - (k - 0.7f) / 0.3f));
        if(heart==null)heart=new android.graphics.Path();else heart.rewind();
        float r = size * s / 2f;
        heart.moveTo(cx, cy + r * 0.9f);
        heart.cubicTo(cx - r * 1.6f, cy - r * 0.1f, cx - r * 0.7f, cy - r * 1.3f, cx, cy - r * 0.45f);
        heart.cubicTo(cx + r * 0.7f, cy - r * 1.3f, cx + r * 1.6f, cy - r * 0.1f, cx, cy + r * 0.9f);
        fill.setShader(null);
        fill.setColor(0xFFFFFFFF);
        fill.setAlpha(alpha);
        c.drawPath(heart, fill);
        fill.setAlpha(255);
    }

    private int ink(int alpha) {
        return (dark ? 0x00FFFFFF : 0x00000000) | (alpha << 24);
    }

    private void line(Canvas c, float l, float t, float r, float hgt, int color) {
        fill.setShader(null);
        fill.setColor(color);
        rect.set(l, t, r, t + hgt);
        c.drawRoundRect(rect, hgt / 2f, hgt / 2f, fill);
    }

    /** A video post: the design on our feed seek bar at the bottom of the video, as on the feed. */
    private void drawFeed(Canvas c, int w, int h, long now) {
        float pad = 12f * dp;
        fill.setColor(0x33FFFFFF);
        c.drawCircle(pad + 12f * dp, pad + 12f * dp, 12f * dp, fill);
        line(c, pad + 32f * dp, pad + 8f * dp, pad + 120f * dp, 8f * dp, 0x55FFFFFF);
        float top = pad * 2f + 24f * dp;
        rect.set(0f, top, w, h);
        if(backdrop==null)backdrop=new android.graphics.LinearGradient(0f, top, w, h, 0xFF3A4D63, 0xFF6B4A5E, android.graphics.Shader.TileMode.CLAMP);
        fill.setShader(backdrop);
        c.drawRect(rect, fill);
        fill.setShader(null);
        // The same numbers as the feed bar: smaller characters, the track 14dp above the bar's bottom.
        float prog = (now - born) % 12000L / 12000f;
        if (style == 0) {
            stockBar(c, pad + 4f * dp, w - pad - 4f * dp, h - 14f * dp, prog, false);
            return;
        }
        float u = dp * 1.4f * (bar.below() >= 8f ? 0.5f : 0.6f);
        float cy = Math.min(h - 14f * dp, h - bar.below() * u);
        bar.tint(null);
        waiting=!bar.draw(c, pad + 4f * dp, w - pad - 4f * dp, cy, prog, false, u, now);
    }

    /** A list pulled down and let go, with the character drawn the way the refresh hook does. */
    private void drawRefresh(Canvas c, int w, int h, long now) {
        long t = (now - born) % 4200L;
        float distance = 64f * dp, pull;
        boolean refreshing = false;
        if (t < 1100) {
            float k = t / 1100f;
            pull = 1.2f * (1f - (1f - k) * (1f - k));
        } else if (t < 1300) {
            pull = 1.2f - 0.2f * (t - 1100) / 200f;
        } else if (t < 3100) {
            pull = 1f;
            refreshing = true;
        } else if (t < 3500) {
            float k = (t - 3100) / 400f;
            pull = 1f - k * k;
        } else {
            pull = 0f;
        }
        float open = pull * distance;
        if (pull > 0f && style == 0) {                      // Instagram's spinner
            float r = 11f * dp, cx = w / 2f, cy = open / 2f;
            fill.setShader(null);
            fill.setStyle(Paint.Style.STROKE);
            fill.setStrokeWidth(2.5f * dp);
            fill.setStrokeCap(Paint.Cap.ROUND);
            fill.setColor(ink(0xB0));
            rect.set(cx - r, cy - r, cx + r, cy + r);
            float start = refreshing ? (now % 900L) / 900f * 360f : -90f;
            c.drawArc(rect, start, refreshing ? 270f : 300f * Math.min(pull, 1f), false, fill);
            fill.setStyle(Paint.Style.FILL);
        } else if (pull > 0f) {
            float u = Math.min(dp * 1.15f, distance / 44f);
            float below = bar.below() * u, above = 30f * u;
            float grow = Math.min(pull, 1f);
            float half = w * (0.18f + 0.24f * grow);
            float mid = w / 2f;
            float sy = Math.max(0.55f, Math.min(1.45f, open / distance));
            float cy = Math.min((open + above - below) / 2f, open - below * sy);
            float prog = refreshing ? ((t - 1300) % 1400L) / 1400f : grow;
            int n = c.save();
            c.clipRect(0f, 0f, w, open + 1f);
            c.scale(1f, sy, mid, cy);
            bar.tint(null);
            waiting=!bar.draw(c, mid - half, mid + half, cy, prog, refreshing, u, now);
            c.restoreToCount(n);
        }
        // The list itself, a few placeholder rows.
        c.save();
        c.translate(0f, open);
        float pad = 16f * dp;
        for (int i = 0; i < 4; i++) {
            float y = pad + i * 52f * dp;
            fill.setShader(null);
            fill.setColor(ink(28));
            c.drawCircle(pad + 18f * dp, y + 18f * dp, 18f * dp, fill);
            line(c, pad + 48f * dp, y + 8f * dp, w * (0.55f + 0.1f * (i % 2)), 9f * dp, ink(40));
            line(c, pad + 48f * dp, y + 24f * dp, w * (0.75f - 0.1f * (i % 3)), 8f * dp, ink(22));
        }
        c.restore();
    }

    /** A post that gets double-tapped every few seconds; a double-tap of yours likes it too. */
    private void drawLike(Canvas c, int w, int h, long now) {
        if(backdrop==null)backdrop=new android.graphics.LinearGradient(0f, 0f, w, h, 0xFF2E5A57, 0xFF5B4B72, android.graphics.Shader.TileMode.CLAMP);
        fill.setShader(backdrop);
        c.drawRect(0f, 0f, w, h, fill);
        fill.setShader(null);
        if (style == 0) {
            long t = (now - born) % 2600L;
            if (t < 1000L) stockHeart(c, w / 2f, h / 2f, Math.min(h * 0.45f, 90f * dp), t / 1000f);
            return;
        }
        if (burst == null && now >= nextLike) {
            burst = LikeBurst.of(style, now, getContext());
            burstX = w / 2f;
            burstY = h / 2f;
        }
        if (burst != null && !burst.draw(c, burstX, burstY, Math.min(h * 0.5f, 96f * dp), now)) {
            burst = null;
            nextLike = now + 1600;
        }
    }

    /** Three story segments filling one after another, the design on the played parts. */
    private void drawStory(Canvas c, int w, int h, long now) {
        float pad = 8f * dp, gap = 4f * dp, top = 12f * dp, th = 2.5f * dp;
        int parts = 3;
        float seg = (w - 2 * pad - gap * (parts - 1)) / parts;
        float p = (now - born) % 15000L / 5000f;               // 0..3 across the three segments
        filled.clear();
        float headX = Float.NaN, headY = top + th / 2f;
        fill.setShader(null);
        for (int i = 0; i < parts; i++) {
            float l = pad + i * (seg + gap);
            fill.setColor(0x59FFFFFF);
            rect.set(l, top, l + seg, top + th);
            c.drawRoundRect(rect, th / 2f, th / 2f, fill);
            float k = Math.max(0f, Math.min(1f, p - i));
            if (k > 0f) {
                played[i].set(l, top, l + seg * k, top + th);
                filled.add(played[i]);
            }
            if (k > 0f && k < 1f) headX = l + seg * k;
        }
        float t = android.animation.ValueAnimator.areAnimatorsEnabled() ? now / 1000f : 0f;
        if (style == 0 || look == StoryBarArt.LOOK_PLAIN) for (int i=0;i<filled.size();i++) {
            RectF f=filled.get(i);
            fill.setColor(0xFFFFFFFF);
            c.drawRoundRect(f, th / 2f, th / 2f, fill);
        }
        else story.draw(c, filled, th / 2f, pad, w - pad, headX, headY, 1, dp, t);
        // The poster's name under the bar.
        fill.setColor(0x40FFFFFF);
        c.drawCircle(pad + 14f * dp, top + 28f * dp, 14f * dp, fill);
        line(c, pad + 36f * dp, top + 23f * dp, pad + 120f * dp, 9f * dp, 0x66FFFFFF);
    }

    /** A row of unseen story rings, each with its own moving ring. */
    private void drawRings(Canvas c, int w, int h, long now) {
        int n = 4;
        float cell = w / (float) n, r = Math.min(30f * dp, cell * 0.4f), stroke = 2.5f * dp, cy = (h - 18f * dp) / 2f;
        boolean moving = android.animation.ValueAnimator.areAnimatorsEnabled();
        for (int i = 0; i < n; i++) {
            float cx = cell * (i + 0.5f);
            float[] a = AVATARS[i];
            fill.setShader(null);
            fill.setColor(android.graphics.Color.rgb((int) (a[0] * 200), (int) (a[1] * 200), (int) (a[2] * 200)));
            c.drawCircle(cx, cy, r - 2.5f * stroke, fill);
            rect.set(cx - r + stroke / 2f, cy - r + stroke / 2f, cx + r - stroke / 2f, cy + r - stroke / 2f);
            if (style == 0) stockRing(c, rect, stroke);
            else if(android.os.Build.VERSION.SDK_INT<33 ||
                    !CharacterSceneGpu.ring(c,style*4,cx,cy,r-stroke/2,stroke,now*.001f*speed/100f,dark))
            {
                if(rings==null)rings=new RingArt[4];
                if(rings[i]==null){
                    rings[i]=new RingArt(style,9173*(i+1));
                    rings[i].previewSpeed(speed);
                }
                rings[i].draw(c,rect,stroke,now,moving);
            }
            line(c, cx - r * 0.7f, cy + r + 10f * dp, cx + r * 0.7f, 8f * dp, ink(40));
        }
    }

    private android.graphics.SweepGradient igRing;

    /** Instagram's unseen ring: its yellow to purple gradient. */
    private void stockRing(Canvas c, RectF r, float stroke) {
        if (igRing == null) igRing = new android.graphics.SweepGradient(0f, 0f,
                new int[]{0xFFFEDA75, 0xFFFA7E1E, 0xFFD62976, 0xFF962FBF, 0xFF4F5BD5, 0xFFFEDA75}, null);
        if(ringTransform==null)ringTransform=new android.graphics.Matrix();
        android.graphics.Matrix m=ringTransform;
        m.setRotate(135f);
        m.postTranslate(r.centerX(), r.centerY());
        igRing.setLocalMatrix(m);
        fill.setShader(igRing);
        fill.setStyle(Paint.Style.STROKE);
        fill.setStrokeWidth(stroke);
        c.drawOval(r, fill);
        fill.setStyle(Paint.Style.FILL);
        fill.setShader(null);
    }

    /** The recording bar: the wave grows as you speak and the pearl rides the newest bar. */
    /** A chat: one message from them, then their typing bubble with the dots drawn as the hook draws them. */
    private void drawTyping(Canvas c, int w, int h, long now) {
        float pad = 14f * dp, av = 28f * dp;
        int bubble = dark ? 0xFF2B2930 : 0xFFE9E6EA;
        fill.setShader(null);
        // Their earlier message.
        float top = pad;
        fill.setColor(ink(0x33));
        c.drawCircle(pad + av / 2f, top + 18f * dp, av / 2f, fill);
        fill.setColor(bubble);
        rect.set(pad + av + 8f * dp, top, Math.min(pad + av + 8f * dp + 150f * dp, w - pad), top + 36f * dp);
        c.drawRoundRect(rect, 18f * dp, 18f * dp, fill);
        line(c, rect.left + 14f * dp, rect.centerY() - 3f * dp, rect.right - 22f * dp, 6f * dp, ink(0x44));
        // The typing bubble.
        float bw = (TypingArt.WIDTH_DP + 20f) * dp, bh = (TypingArt.HEIGHT_DP + 6f) * dp, bt = h - pad - bh;
        fill.setColor(ink(0x33));
        c.drawCircle(pad + av / 2f, bt + bh - av / 2f, av / 2f, fill);
        fill.setColor(bubble);
        rect.set(pad + av + 8f * dp, bt, pad + av + 8f * dp + bw, bt + bh);
        c.drawRoundRect(rect, bh / 2f, bh / 2f, fill);
        int n = c.save();
        c.translate(rect.left + 10f * dp, bt + 3f * dp);
        if (style == 0 || look == StoryBarArt.LOOK_PLAIN) {  // Instagram's grey dots, brightening one after another
            for (int i = 0; i < 3; i++) {
                float k = ((now + 1200L - i * 200L) % 1200L) / 1200f;
                fill.setColor(ink(k < 0.5f ? (int) (0x55 + 0x70 * Math.sin(k * 2f * Math.PI)) : 0x55));
                c.drawCircle(TypingArt.WIDTH_DP * dp / 2f + (i - 1) * 10f * dp, TypingArt.HEIGHT_DP * dp - 9f * dp, 3.8f * dp, fill);
            }
        } else typing.draw(c, TypingArt.WIDTH_DP * dp, TypingArt.HEIGHT_DP * dp, dp, android.animation.ValueAnimator.areAnimatorsEnabled() ? now : 0L);
        c.restoreToCount(n);
    }

    private void drawVoice(Canvas c, int w, int h, long now) {
        float pad = 12f * dp, pillH = 48f * dp, top = (h - pillH) / 2f;
        fill.setShader(null);
        fill.setColor(dark ? 0xFF2B2930 : 0xFFFFFFFF);
        rect.set(pad, top, w - pad, top + pillH);
        c.drawRoundRect(rect, pillH / 2f, pillH / 2f, fill);
        long phase = Math.max(0L,now-born)%9000L;
        boolean playback = phase>=4500;
        float iconX=pad+24*dp, iconY=top+pillH/2;
        if(playback){
            fill.setColor(dark ? 0xFFFFFFFF : 0xFF222222);
            for(int i=-1;i<=1;i+=2){
                float x=iconX+i*3*dp;
                c.drawRoundRect(x-1.5f*dp,iconY-6*dp,x+1.5f*dp,iconY+6*dp,dp,dp,fill);
            }
        }else{
            fill.setColor(0xFFE5484D);
            c.drawCircle(iconX,iconY,5*dp,fill);
        }
        float left = pad + 44f * dp, right = w - pad - 24f * dp, stride = 5f * dp;
        int max = (int)((right-left)/stride);
        if(max<4)return;
        int count = playback ? max : 4+(int)((max-4)*phase/4500L);
        float cursor = playback ? (max-1)*(phase-4500)/4500f : count-1;
        if (wave == null || wave.length != max || count < waveCount) {
            if (wave==null || wave.length!=max) wave=new float[max];
            waveSeed++;
            for(int i=0;i<max;i++){
                int seed = (i*7919+waveSeed*104729)&0xFFFF;
                wave[i] = (.25f+.75f*Math.abs((float)Math.sin(seed*.37f+i*.9f)))*14f*dp;
            }
        }
        waveCount=count;
        if (style == 0) {                                   // Instagram's plain bars
            fill.setStyle(Paint.Style.STROKE);
            fill.setStrokeCap(Paint.Cap.ROUND);
            fill.setStrokeWidth(2.6f * dp);
            fill.setColor(dark ? 0x99FFFFFF : 0x99000000);
            float cy = top + pillH / 2f;
            for (int i = 0; i < count; i++) c.drawLine(left + i * stride, cy - wave[i], left + i * stride, cy + wave[i], fill);
            fill.setStyle(Paint.Style.FILL);
            return;
        }
        VoiceCharacters.sample(c,fill,palette,left,stride,top+pillH/2,wave,count,cursor,dp,(now%3600000L)*.001f);
    }
    private void drawChat(Canvas c,int w,int h,long now){
        if(key!=0){
            if(android.os.Build.VERSION.SDK_INT<33||!c.isHardwareAccelerated()){failed=true;return;}
            if(!CharacterSceneGpu.chat(c,key,0,0,w,h,now*.001f,true)){
                failed=CharacterSceneGpu.failed(key);
                waiting=!failed;
                return;
            }
        }
        float pad = 12f * dp;
        float[][] msgs=BUBBLES;
        float y = pad;
        for (float[] m : msgs) {
            float bw = w * m[1], bh = 30f * dp;
            boolean mine = m[0] > 0f;
            fill.setShader(null);
            fill.setColor(mine ? 0xFF7B4DFF : (dark ? 0xFF2B2930 : 0xFFFFFFFF));
            float l = mine ? w - pad - bw : pad;
            rect.set(l, y, l + bw, y + bh);
            c.drawRoundRect(rect, bh / 2f, bh / 2f, fill);
            y += bh + 8f * dp;
        }
    }
}

/* Adapted capsule shading from InstaEclipse VoiceWaveHook, GPL-3.0-only.
 * Native line coordinates, clipping, other draw operations and recording timing are retained. */
package app.hushgram.extension.instagram.cosmetics;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Shader;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.Utils;

public final class VoiceCharacters {
    private static final Paint BODY=new Paint(Paint.ANTI_ALIAS_FLAG), GLINT=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Matrix MATRIX=new Matrix();
    private static final LinearGradient SHADE=new LinearGradient(0,0,1,0,
            new int[]{0x70000000,0x50ffffff,0x00ffffff,0x60000000},new float[]{0,.24f,.58f,1},Shader.TileMode.CLAMP);
    private static int previous=-1; private static int[] palette;
    // Only active during a UI draw. Never retain the view or canvas strongly.
    private static java.lang.ref.WeakReference<Canvas> frame;
    private static final android.graphics.Rect clip = new android.graphics.Rect();
    private static int shadeA,shadeB;
    private static android.graphics.RadialGradient core;
    private static final android.graphics.RadialGradient RIM=new android.graphics.RadialGradient(.45f,.5f,.8f,
            new int[]{0x66FFFFFF,0x00FFFFFF},null,Shader.TileMode.CLAMP);
    private static final Matrix PEARL_MATRIX=new Matrix();
    private static final Paint PEARL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static float dp,t,head,mid,width,play;
    private static int bars,opacity,signature;
    private static final java.util.WeakHashMap<android.view.View,Motion> STATES=new java.util.WeakHashMap<>();
    private static Motion active;
    private static float played, phaseHead, boundary, priorX;
    private static int firstColor, secondColor;
    private static boolean ordered;
    private static final class Motion extends java.lang.ref.WeakReference<android.view.View> {
        int signature;
        boolean direct;
        java.lang.ref.WeakReference<Canvas> canvas;
        int layer=-1;
        long until;
        float lastHead=Float.NaN;
        Motion(android.view.View v){super(v);}
    }
    // Process-local diagnostics only. No message content, samples or persistent identifiers.
    private static volatile int lastDraw;
    private static boolean loggedFailure;
    private static void report(Throwable failure) {
        lastDraw=4;
        if (!loggedFailure) { loggedFailure=true; android.util.Log.w("HushGramCosmetics", "Voice renderer fallback: " + failure.getClass().getSimpleName()); }
    }
    public static String status(){
        switch(lastDraw){
            case 1:return "Voice view reached. No matching bars yet.";
            case 2:return "Native waveform styled. No movement detected yet.";
            case 5:return "Recorder waveform tint applied through native layer.";
            case 8:return "Recorder accent only. Native layer unavailable.";
            case 6:return "Waveform styled. Animation active.";
            case 7:return "Voice view reached. Motion paused by system or visibility.";
            case 3:return "Voice character is off.";
            case 4:return "Voice renderer fell back to Instagram.";
            default:return "No native voice draw detected since app start.";
        }
    }
    private static final Paint TINT=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Matrix FLOW=new Matrix();
    private static int tintA,tintB;
    private static LinearGradient gradient;
    private static boolean recorder(android.view.View v){
        return v.getClass().getName().equals("com.facebook.xapp.messaging.feature.audiomessage.waveforms.VoiceVisualizer");
    }

    private static void updateGradient(){
        if(gradient==null || tintA!=palette[0] || tintB!=palette[1]){
            gradient=new LinearGradient(0,0,1,0,new int[]{palette[0],palette[1]},null,Shader.TileMode.MIRROR);
            tintA=palette[0];tintB=palette[1];
            TINT.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_ATOP));
            TINT.setAlpha(224);
        }
        float span=50*dp;
        FLOW.setScale(span,1);
        FLOW.postTranslate((t%2f)*span,0);
        gradient.setLocalMatrix(FLOW);
    }

    // Only composite inside our isolated recorder layer. SRC_ATOP keeps the
    // native alpha mask, including gaps and the played/unplayed contrast.
    private static boolean closeLayer(Canvas c,Motion state,boolean tint){
        int save=state.layer;
        if(save<0)return false;
        state.layer=-1;
        try {
            if(!tint)return false;
            updateGradient();
            TINT.setShader(gradient);
            c.drawPaint(TINT);
            return true;
        } catch(RuntimeException|LinkageError failure){
            report(failure);
            return false;
        } finally { c.restoreToCount(save); }
    }
    public static void begin(android.view.View v, Canvas c) {
        if (android.os.Looper.myLooper()!=android.os.Looper.getMainLooper()) return;
        frame=null; active=null; lastDraw=1;
        try {
            if(!Utils.settingsReady()) return;
            CharacterStyle style=Settings.COSMETIC_SYNC.get()?Settings.COSMETIC_REELS.get():Settings.COSMETIC_VOICE.get();
            if(style==CharacterStyle.OFF){lastDraw=3;return;}
            if(previous!=style.sourceId){palette=StoryBarArt.palette(style.sourceId);previous=style.sourceId;}
            dp=v.getResources().getDisplayMetrics().density;
            active=STATES.computeIfAbsent(v,Motion::new);
            long now=android.os.SystemClock.uptimeMillis();
            t=CosmeticMotion.moving(v)?(now%3600000L+1)/1000f:0;
            play=t==0?0:Math.min(1f,Math.max(0f,(active.until-now)/450f));
            phaseHead=active.lastHead;
            signature=17; opacity=0;
            bars=0; head=played=Float.NEGATIVE_INFINITY;
            if(active.canvas==null || active.canvas.get()!=c)
                active.canvas=new java.lang.ref.WeakReference<>(c);
            frame=active.canvas;
            active.layer=-1;
            if(!active.direct && recorder(v) && v.getWidth()>=16*dp && v.getHeight()>=4*dp
                    && v.getHeight()<=128*dp && v.getWidth()<=1024*dp){
                try { active.layer=c.saveLayer(0,0,v.getWidth(),v.getHeight(),null); }
                catch(RuntimeException|LinkageError failure){ report(failure); }
            }
        } catch(RuntimeException|LinkageError ignored) { frame=null; report(ignored); }
    }

    // Only treat narrow filled bars in the current waveform draw as samples.
    // Keep backgrounds, outlines, gradients and other canvases on the native path.
    private static boolean bar(Canvas c,float l,float top,float r,float bottom,Paint p) {
        if(android.os.Looper.myLooper()!=android.os.Looper.getMainLooper() || frame==null || frame.get()!=c) return false;
        float w=r-l, h=bottom-top;
        if(!(w>=.5f*dp && w<=5*dp && h>=w && h<=64*dp) ||
                p.getStyle()!=Paint.Style.FILL || p.getShader()!=null || p.getMaskFilter()!=null ||
                p.getColorFilter()!=null || p.getXfermode()!=null || p.getAlpha()==0) return false;
        float x=l+w*.5f;
        BAR.reset();
        BAR.setColor(p.getColor());
        BAR.setAlpha(p.getAlpha());
        BAR.setStrokeWidth(w);
        line(c,x,top+w*.5f,x,bottom-w*.5f,BAR);
        return true;
    }
    private static final Paint BAR=new Paint(Paint.ANTI_ALIAS_FLAG);
    public static void rect(Canvas c,float l,float t,float r,float b,Paint p) {
        if(!bar(c,l,t,r,b,p)) c.drawRect(l,t,r,b,p);
    }
    public static void rect(Canvas c,android.graphics.RectF a,Paint p) {
        rect(c,a.left,a.top,a.right,a.bottom,p);
    }
    public static void rounded(Canvas c,float l,float t,float r,float b,float rx,float ry,Paint p) {
        if(!bar(c,l,t,r,b,p)) c.drawRoundRect(l,t,r,b,rx,ry,p);
    }
    public static void rounded(Canvas c,android.graphics.RectF a,float rx,float ry,Paint p) {
        rounded(c,a.left,a.top,a.right,a.bottom,rx,ry,p);
    }

    public static void line(Canvas c,float x0,float y0,float x1,float y1,Paint original){
        drawBar(c,x0,y0,x1,y1,original,false);
    }

    private static void drawBar(Canvas c,float x0,float y0,float x1,float y1,Paint original,boolean batch){
        try{
            if(batch || (android.os.Looper.myLooper()==android.os.Looper.getMainLooper() && frame!=null && frame.get()==c)){
                float w=original.getStrokeWidth();
                if(w>=0 && w<=12*dp && Math.abs(x0-x1)<=.5f && Float.isFinite(y0)&&Float.isFinite(y1)
                        && (batch || (original.getMaskFilter()==null && original.getAlpha()>0 && c.getClipBounds(clip)))){
                    w=Math.max(1.6f*dp,w);
                    int alpha=original.getAlpha();
                    if(x0>=clip.left && x0<=clip.right){
                        bars++;
                        signature=31*signature+Math.round((y1-y0)*4f);
                        signature=31*signature+Math.round(x0*4f);
                        // Some playback views advance by changing bar tint instead of clipping.
                        int color=original.getColor();
                        signature=31*signature+color;
                        if (bars==1) { firstColor=color; boundary=Float.NaN; ordered=true; }
                        else if (x0<=priorX) ordered=false;
                        else if (Float.isFinite(boundary)) {
                            if (color!=secondColor) ordered=false;
                        } else if (color!=firstColor) {
                            secondColor=color;
                            boundary=(priorX+x0)*.5f;
                        }
                        priorX=x0;
                        android.view.View host=active.get();
                        if(host!=null && clip.left<=1 && clip.right>0 && clip.right<host.getWidth()-1)
                            played=clip.right;
                        if(x0>=head){head=x0;mid=(y0+y1)*.5f;width=w;opacity=alpha;}
                    }
                    if(play>0 && Float.isFinite(phaseHead)){
                        float d=(x0-phaseHead)/(15f*dp);
                        if(Math.abs(d)<3){
                            float stretch=1+.55f*play*(float)Math.exp(-d*d)*(.55f+.45f*(float)Math.sin(t*13-bars*.8f));
                            float cy=(y0+y1)*.5f;
                            float half=Math.abs(y1-y0)*.5f;
                            float room=Math.min(cy-clip.top,clip.bottom-cy)-w*.5f;
                            half=Math.max(half,Math.min(half*stretch,room));
                            y0=cy-half; y1=cy+half;
                            w/=(float)Math.sqrt(stretch);
                        }
                    }
                    float f=(float)(.5+.5*Math.sin(x0/(16*dp)-t*4));
                    int tint=blend(palette[0],palette[1],f);
                    BODY.reset(); BODY.setAntiAlias(true); BODY.setStyle(Paint.Style.STROKE);
                    BODY.setStrokeCap(Paint.Cap.ROUND); BODY.setStrokeWidth(w);
                    BODY.setColor(blend(original.getColor(),tint,.88f)); BODY.setAlpha(alpha);
                    c.drawLine(x0,y0,x1,y1,BODY);
                    MATRIX.setScale(w,1);MATRIX.postTranslate(x0-w/2,0);SHADE.setLocalMatrix(MATRIX);
                    BODY.setShader(SHADE);c.drawLine(x0,y0,x1,y1,BODY);BODY.setShader(null);
                    float top=Math.min(y0,y1),height=Math.abs(y1-y0);
                    if(height>w){
                        GLINT.setStrokeCap(Paint.Cap.ROUND);GLINT.setStrokeWidth(Math.max(.5f,w*.22f));
                        GLINT.setColor(Color.WHITE);GLINT.setAlpha(alpha/2);
                        c.drawLine(x0-w*.2f,top+w*.1f,x0-w*.2f,top+Math.min(height*.38f,w),GLINT);
                    }
                    if(lastDraw!=2)lastDraw=2;
                    return;
                }
            }
        }catch(RuntimeException|LinkageError ignored){BODY.setShader(null); report(ignored); }
        c.drawLine(x0,y0,x1,y1,original);
    }
    // Preserve native dot geometry and stroke caps. One GPU draw per row,
    // including clipped playback passes. Never recolour arbitrary point clouds.
    private static final Paint DOTS=new Paint(Paint.ANTI_ALIAS_FLAG);
    public static void points(Canvas c,float[] pts,Paint p){
        if(pts==null || !dotRow(c,pts,0,pts.length,p)) c.drawPoints(pts,p);
    }
    public static void points(Canvas c,float[] pts,int start,int count,Paint p){
        if(!dotRow(c,pts,start,count,p)) c.drawPoints(pts,start,count,p);
    }
    private static boolean dotRow(Canvas c,float[] pts,int start,int count,Paint p){
        if(android.os.Looper.myLooper()!=android.os.Looper.getMainLooper() || frame==null || frame.get()!=c
                || pts==null || start<0 || count<6 || count>1024 || (count&1)!=0 || start>pts.length-count)return false;
        try {
            float y=pts[start+1], last=Float.NEGATIVE_INFINITY;
            if(!Float.isFinite(y) || p.getAlpha()==0 || p.getStrokeWidth()>6*dp ||
                    p.getShader()!=null || p.getColorFilter()!=null || p.getMaskFilter()!=null ||
                    p.getXfermode()!=null || !c.getClipBounds(clip))return false;
            int visible=0;
            for(int i=start;i<start+count;i+=2){
                float x=pts[i];
                if(!Float.isFinite(x) || x<=last || !(Math.abs(pts[i+1]-y)<=.5f*dp))return false;
                last=x;
                if(x>=clip.left && x<clip.right)visible++;
            }
            if(visible==0 || y<clip.top || y>=clip.bottom)return false;
            updateGradient();
            DOTS.set(p);
            DOTS.setShader(gradient);
            c.drawPoints(pts,start,count,DOTS);
            bars+=visible;
            signature=31*signature+visible;
            signature=31*signature+Math.round(last*4);
            ordered=false;
            if(last>=head){
                head=last;mid=y;width=Math.max(dp,p.getStrokeWidth());opacity=p.getAlpha();
            }
            android.view.View host=active.get();
            if(host!=null && clip.left<=1 && clip.right>0 && clip.right<host.getWidth()-1)played=clip.right;
            lastDraw=2;
            return true;
        } catch(RuntimeException|LinkageError failure){ report(failure);return false; }
        finally { DOTS.reset(); }
    }

    // Preserve the original bulk operation unless the active recording canvas matches.
    public static void lines(Canvas c,float[] points,Paint original) {
        if (points == null || android.os.Looper.myLooper()!=android.os.Looper.getMainLooper() || frame==null || frame.get()!=c || points.length%4!=0) { c.drawLines(points,original); return; }
        lines(c,points,0,points.length,original);
    }
    public static void lines(Canvas c,float[] points,int offset,int count,Paint original) {
        if (android.os.Looper.myLooper()!=android.os.Looper.getMainLooper() || frame==null || frame.get()!=c
                || points==null || offset<0 || count<0 || offset>points.length-count || count%4!=0) {
            c.drawLines(points,offset,count,original); return;
        }
        // Avoid expanding large or non-waveform batches into hundreds of draws.
        if (count > 1024 || original.getMaskFilter()!=null || original.getAlpha()==0) {
            c.drawLines(points,offset,count,original);
            return;
        }
        // No clip or paint mutation occurs inside a native line batch. Re-read for the next batch.
        if (count==0) return;
        boolean visible;
        try { visible=c.getClipBounds(clip); }
        catch(RuntimeException | LinkageError failure) { report(failure); visible=false; }
        if (!visible) { c.drawLines(points,offset,count,original); return; }
        for (int i=offset;i<offset+count;i+=4)
            drawBar(c,points[i],points[i+1],points[i+2],points[i+3],original,true);
    }

    public static void finish(){
        if(android.os.Looper.myLooper()!=android.os.Looper.getMainLooper() || frame==null) return;
        Canvas c=frame.get(); frame=null;
        Motion state=active;active=null;
        android.view.View v=state==null?null:state.get();
        if(c==null || state==null)return;
        state.direct=bars>=3;
        boolean tinted=closeLayer(c,state,!state.direct);
        if(v==null || v.getWidth()<16*dp || v.getHeight()<4*dp) return;
        int save=c.save();
        try {
            long now=android.os.SystemClock.uptimeMillis();
            boolean fallback=bars<3 || opacity<32;
            if(fallback){
                // No measured progress. Decorate a fixed edge only on the known recorder.
                if(!recorder(v))return;
                head=v.getWidth()-7*dp;mid=v.getHeight()/2f;width=2*dp;
            }else if(Float.isFinite(played))head=played;
            else if(ordered && Float.isFinite(boundary))head=boundary;
            head=Math.max(6*dp,Math.min(head,v.getWidth()-6*dp));
            signature=31*signature+Math.round(head*4);
            if(!Float.isFinite(state.lastHead) || state.signature!=signature)state.until=now+450;
            state.signature=signature;
            state.lastHead=head;
            if(t!=0 && now<state.until){
                play=(state.until-now)/450f;
                CosmeticMotion.request(v,33);
            }
            lastDraw=fallback && !tinted && !state.direct?8:t==0?7:tinted?5:play>0?6:2;
            if(CountryArt.is(previous)) CountryArt.icon(c,previous,head,mid,15*dp,t);
            else drawPearl(c,head,mid,width,dp,palette,play,t);
        } catch(RuntimeException|LinkageError ignored) {
            report(ignored); // The bars have already been drawn.
        } finally { c.restoreToCount(save); PEARL.setShader(null); }
    }

    // Independent preview. Never set the active recording frame, status or selection.
    static void sample(Canvas c, Paint p, int[] colors, float x, float step, float y, float[] wave, int count, float cursor, float density, float time) {
        float w=2.6f*density;
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(w);
        for(int i=0;i<count;i++){
            float cx=x+i*step;
            p.setColor(blend(colors[0],colors[1],.5f+.5f*(float)Math.sin(cx/(16*density)-time*4)));
            if(i>cursor)p.setAlpha(100);
            c.drawLine(cx,y-wave[i],cx,y+wave[i],p);
            MATRIX.setScale(w,1); MATRIX.postTranslate(cx-w/2,0); SHADE.setLocalMatrix(MATRIX);
            p.setShader(SHADE); c.drawLine(cx,y-wave[i],cx,y+wave[i],p); p.setShader(null);
        }
        p.setStyle(Paint.Style.FILL);
        p.setAlpha(255);
        drawPearl(c,x+cursor*step,y,w,density,colors,1,time);
    }

    private static int blend(int a,int b,float f){
        return Color.rgb((int)(Color.red(a)*(1-f)+Color.red(b)*f),(int)(Color.green(a)*(1-f)+Color.green(b)*f),(int)(Color.blue(a)*(1-f)+Color.blue(b)*f));
    }
    private static void drawPearl(Canvas c, float x, float y, float barW, float dp, int[] pal, float play, float t) {
        float r = Math.max(barW * 1.5f, 5.2f * dp);
        float wob = play * (float) Math.sin(t * 16f);
        float sx = 1f + 0.10f * wob, sy = 1f - 0.10f * wob;
        float lift = play * 1.2f * dp * (0.5f + 0.5f * (float) Math.sin(t * 8f));
        float cy = y - lift;
        c.save();
        // Contact shadow, flatter and lighter when the pearl lifts.
        PEARL.setShader(null);
        PEARL.setStyle(Paint.Style.FILL);
        PEARL.setColor(0xFF000000);
        PEARL.setAlpha((int) (70 - 30 * play));
        c.drawOval(x - r * 1.0f, y + r * 0.55f, x + r * 1.0f, y + r * 1.15f, PEARL);
        c.scale(sx, sy, x, cy + r);
        // Reuse unit gradients, moving and scaling them with the pearl.
        if(core==null || shadeA!=pal[0] || shadeB!=pal[1]){
            int deep=blend(pal[1],0xFF000000,.35f), lit=blend(pal[0],0xFFFFFFFF,.45f);
            core=new android.graphics.RadialGradient(-.35f,-.4f,1.5f,
                    new int[]{lit,pal[0],pal[1],deep},new float[]{0,.35f,.75f,1},Shader.TileMode.CLAMP);
            shadeA=pal[0];shadeB=pal[1];
        }
        PEARL_MATRIX.setScale(r,r);PEARL_MATRIX.postTranslate(x,cy);
        core.setLocalMatrix(PEARL_MATRIX);
        RIM.setLocalMatrix(PEARL_MATRIX);
        PEARL.setColor(0xFFFFFFFF);
        PEARL.setShader(core);
        c.drawCircle(x,cy,r,PEARL);
        PEARL.setShader(RIM);
        c.drawCircle(x,cy,r,PEARL);
        PEARL.setShader(null);
        PEARL.setColor(0xFFFFFFFF);
        PEARL.setAlpha(225);
        c.drawOval(x - r * 0.58f, cy - r * 0.68f, x - r * 0.08f, cy - r * 0.32f, PEARL);
        c.restore();
    }

}

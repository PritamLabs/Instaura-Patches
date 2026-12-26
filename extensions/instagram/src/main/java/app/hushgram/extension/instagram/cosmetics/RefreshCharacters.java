/* Adapted from InstaEclipse RefreshCharacterHook, GPL-3.0-only. */
package app.hushgram.extension.instagram.cosmetics;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;
import java.util.WeakHashMap;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.Utils;

public final class RefreshCharacters {
    private static final class State { SeekBarArt art; boolean refreshing; long since; }
    private static final WeakHashMap<Object,State> STATES=new WeakHashMap<>();
    private static final Paint MOTIF=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static State get(Object o){return STATES.computeIfAbsent(o, k->new State());}
    public static void state(Object o,boolean on){
        try{
            if(!Utils.settingsReady())return;
            State s=get(o);
            if(on&&!s.refreshing)s.since=SystemClock.uptimeMillis();
            s.refreshing=on;
        }catch(RuntimeException|LinkageError ignored){}
    }
    public static boolean draw(Object renderer,Canvas c,Object list,Object parent,float pull,int distance,boolean flag) {
        try {
            if(!Utils.settingsReady()||!(list instanceof View)||!(parent instanceof View)||!Float.isFinite(pull)||pull<=0||distance<=0)return false;
            CharacterStyle style=Settings.COSMETIC_SYNC.get()?Settings.COSMETIC_REELS.get():Settings.COSMETIC_REFRESH.get();
            if(!style.available())return false;
            View v=(View)parent, l=(View)list;
            if(!CosmeticMotion.moving(v))return false;
            State s=get(renderer);
            if(s.art==null||s.art.style()!=style.sourceId)s.art=new SeekBarArt(style.sourceId);
            SeekBarArt a=s.art;
            float dp=v.getResources().getDisplayMetrics().density, open=Math.min(pull*distance,v.getHeight());
            float w=v.getWidth()-v.getPaddingLeft()-v.getPaddingRight();
            if(w<=0||open<=0)return false;
            float u=Math.min(dp*1.15f,distance/44f), below=a.below()*u, above=30*u;
            float grow=Math.min(pull,1f), half=w*(.18f+.24f*grow), mid=v.getPaddingLeft()+w/2;
            float sy=Math.max(.55f,Math.min(1.45f,open/distance)),cy=Math.min((open+above-below)/2,open-below*sy);
            long now=SystemClock.uptimeMillis();
            float prog=s.refreshing?((now-s.since)%1400)/1400f:grow;
            int save=c.save();boolean drawn;
            try {
                c.translate(0,l.getTop()+l.getPaddingTop());
                c.clipRect(0,0,v.getWidth(),open+1);
                c.scale(1,sy,mid,cy);a.tint(null);
                drawn=a.draw(c,mid-half,mid+half,cy,prog,s.refreshing,u,now);
                if(drawn&&Motifs.has(style.sourceId)){
                    float ph=s.refreshing?((now-s.since)%4400)/700f:grow*2.2f;
                    for(int i=0;i<4;i++){
                        double ang=ph+i*Math.PI/2;
                        float depth=.5f+.5f*(float)Math.sin(ang);
                        Motifs.draw(c,MOTIF,style.sourceId,i,mid+(float)Math.cos(ang)*half*.9f,
                            cy-16*u+(float)Math.sin(ang)*6*u,(3.2f+1.8f*depth)*u*Math.min(1,grow*1.4f),
                            (float)Math.toDegrees(ang)*.25f,.5f+.5f*depth,false);
                    }
                }
            } finally {c.restoreToCount(save);}
            if(drawn)CosmeticMotion.request(v,33);
            else if(a.canAnimate(c))CosmeticMotion.request(v,100);
            return drawn;
        } catch(RuntimeException|LinkageError e){return false;}
    }
}

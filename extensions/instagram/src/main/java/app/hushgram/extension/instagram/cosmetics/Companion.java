/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.cosmetics;

import android.graphics.*;
import android.content.Context;
import android.view.View;
import android.os.SystemClock;
import app.hushgram.extension.instagram.settings.V2;
import app.hushgram.extension.shared.Utils;

/** Three original, transient heart reactions. No bitmaps, shaders, handlers or frame allocations. */
public final class Companion {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path ear=new Path(),heart=new Path(),wing=new Path(),crescent=new Path();
    final int mode,base,trim,ink=0xff301d48;
    int alpha=255;
    public Companion(int index){
        mode=index;
        base=mode==1?0xffffaf68:mode==2?0xffbea4fb:0xff99f0ef;
        trim=mode==1?0xffff667c:mode==2?0xff8276df:0xff5184fa;
        ear.moveTo(-27,-8);ear.quadTo(-32,-45,-24,-42);ear.quadTo(-19,-40,-7,-20);ear.close();
        heart.moveTo(0,11);heart.cubicTo(-23,-1,-8,-17,0,-8);heart.cubicTo(8,-17,23,-1,0,11);heart.close();
        wing.moveTo(1,0);wing.cubicTo(-23,-7,-43,-22,-42,-11);
        wing.quadTo(-42,-2,-30,0);wing.quadTo(-39,5,-21,9);wing.quadTo(-16,16,2,8);wing.close();
        crescent.moveTo(7,-7);crescent.cubicTo(-11,-14,-14,12,6,7);crescent.cubicTo(-4,4,-2,-4,7,-7);crescent.close();
        p.setStrokeCap(Paint.Cap.ROUND);
    }
    public static Companion choice(int style){
        if((style!=8 && style!=44 && style!=12) || !V2.active())return null;
        int mode;
        try{mode=V2.prefs(Utils.getContext()).getInt("companion",0);}
        catch(RuntimeException badPref){return null;}
        return (mode==1&&style==8 || mode==2&&style==44 || mode==3&&style==12)?new Companion(mode):null;
    }
    Paint color(int argb){p.setColor(argb);p.setAlpha(alpha);p.setStyle(Paint.Style.FILL);return p;}
    void paint(Canvas c,float centerX,float centerY,float size,float t){
        t=Math.min(1,Math.max(0,t));
        float u=Math.min(1,t*4.4f),ease=1-(1-u)*(1-u)*(1-u);
        float phase=(float)Math.sin(t*Math.PI*6);
        float scale=size/120f*(.3f+.7f*ease+.12f*(float)Math.sin(u*Math.PI));
        alpha=Math.round(255*Math.min(1,Math.min(t*16,(1-t)*5)));
        int start=c.save();
        c.translate(centerX,centerY+size*((1-ease)*.22f-.09f*t+.021f*phase));c.scale(scale,scale);
        c.rotate(phase*(mode==1?7:3));
        for(int i=0;i<7;i++){
            int star=c.save();c.rotate(i*360f/7+t*66);c.translate(0,-30-22*t);
            float r=(1-t)*3f+.6f;color(i%2==0?0xffffffff:base);p.setStrokeWidth(1.6f);
            c.drawLine(0,-r,0,r,p);c.drawLine(-r,0,r,0,p);c.restoreToCount(star);
        }
        if(mode==3){
            color(trim);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);
            c.drawOval(-45,-21,45,16,p);
            double r=t*Math.PI*4;c.drawCircle((float)Math.cos(r)*45,(float)Math.sin(r)*18,5,color(0xffffdf82));
        }
        for(int side=-1;side<=1;side+=2){
            int mark=c.save();c.scale(side,1);
            if(mode==1){c.translate(-14,11);c.rotate(phase*24);c.drawPath(wing,color(0xfffff5da));}
            else if(mode==2){
                c.scale(.8f+.2f*phase,1);c.rotate(16);
                c.drawOval(-49,-32,-5,7,color(trim));c.drawOval(-44,-28,-13,-4,color(base));
                c.drawOval(-43,2,-13,26,color(trim));c.drawCircle(-31,-16,6,color(0xfff8f2ff));
            }
            c.restoreToCount(mark);
        }
        c.drawOval(-19,-4,19,37,color(base));c.drawOval(-13,1,13,32,color(0xfffff8fe));
        for(int side=-1;side<=1;side+=2){
            int mark=c.save();c.scale(side,1);
            if(mode==3){
                c.rotate(13+phase*5,-12,-15);c.drawRoundRect(-20,-48,-7,-9,9,9,color(base));
                c.drawRoundRect(-17,-44,-10,-16,6,6,color(0xffffadd4));
            }else if(mode==1){c.drawPath(ear,color(base));}
            else{color(ink);p.setStrokeWidth(2.5f);c.drawLine(-6,-23,-14,-36,p);c.drawCircle(-14,-36,4,color(base));}
            c.restoreToCount(mark);
        }
        c.drawRoundRect(-26,-28,26,12,19,19,color(base));
        c.drawOval(-23,-18,23,10,color(0xfffff7ee));
        for(int side=-1;side<=1;side+=2){
            float x=side*10;
            c.drawOval(x-3,-11,x+3,-2,color(ink));c.drawCircle(x-1,-9,1.15f,color(Color.WHITE));
            c.drawOval(x*1.6f-3,-3,x*1.6f+3,.5f,color(0xffff9cab));
            c.drawCircle(side*12,19+phase*1.4f,5,color(base));
        }
        color(ink);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawArc(-4,-6,4,1,15,150,false,p);
        if(mode==2){int mark=c.save();c.translate(0,-22);c.scale(.6f,.6f);c.drawPath(crescent,color(0xffffed9d));c.restoreToCount(mark);}
        c.translate(0,18+phase);c.scale(.87f,.87f);c.drawPath(heart,color(0xffff3975));
        c.restoreToCount(start);
    }
    /** One short preview on demand, never an idle ticker on the settings page. */
    public static final class Sample extends View {
        final Companion art;
        long start=-1;
        public Sample(Context c,int mode){super(c);art=new Companion(mode);}
        public void play(){start=SystemClock.uptimeMillis();invalidate();}
        @Override protected void onDraw(Canvas c){
            long duration=SystemClock.uptimeMillis()-start;
            boolean playing=start>=0 && duration<LikeBurst.DURATION_MS && CosmeticMotion.motionAllowed(this);
            art.paint(c,getWidth()*.5f,getHeight()*.53f,Math.min(getWidth(),getHeight()),playing?duration/(float)LikeBurst.DURATION_MS:.44f);
            if(playing)postInvalidateOnAnimation();else start=-1;
        }
        @Override protected void onDetachedFromWindow(){start=-1;super.onDetachedFromWindow();}
    }
}

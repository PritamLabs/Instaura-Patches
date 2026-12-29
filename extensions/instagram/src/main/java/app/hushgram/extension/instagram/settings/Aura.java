package app.hushgram.extension.instagram.settings;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.StateListAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;

/** One short transition per interaction. No recurring work or bitmap cache. */
final class Aura {
    private Aura() {}

    static void enter(View v, boolean back) {
        if (v == null || !v.isAttachedToWindow() || !ValueAnimator.areAnimatorsEnabled()) return;
        float dy = v.getResources().getDisplayMetrics().density * (back ? -6 : 10);
        v.animate().cancel();
        v.setTranslationY(dy);
        v.setAlpha(.74f);
        v.animate().alpha(1f).translationY(0).setDuration(195)
                .setInterpolator(new DecelerateInterpolator(1.6f)).start();
    }

    private static ObjectAnimator scale(View view, float factor, boolean rest) {
        ObjectAnimator anim = ObjectAnimator.ofPropertyValuesHolder(view,
                PropertyValuesHolder.ofFloat(View.SCALE_X, factor),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, factor));
        anim.setDuration(rest ? 190 : 90);
        if (rest) anim.setInterpolator(new OvershootInterpolator(1.1f));
        else anim.setInterpolator(new DecelerateInterpolator());
        return anim;
    }

    static void feedback(View v, int state, float amount) {
        if (v.getStateListAnimator() != null || !ValueAnimator.areAnimatorsEnabled()) return;
        StateListAnimator states = new StateListAnimator();
        states.addState(new int[]{android.R.attr.state_enabled, state}, scale(v, amount, false));
        states.addState(new int[0], scale(v, 1f, true));
        v.setStateListAnimator(states);
        states.jumpToCurrentState();
    }

    /** A tinted horizon. The middle stays quiet behind the title and glyph. */
    static final class Banner extends LinearLayout {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path ridge = new Path();
        private final Path clip = new Path();
        private final RectF box = new RectF();
        private final float dp;
        private int hue, base, ink, scene;
        private boolean flat;
        private Shader sky;

        Banner(Context context) {
            super(context);
            dp = getResources().getDisplayMetrics().density;
            setWillNotDraw(false);
        }

        void theme(ScreenColors c, int tint, String icon) {
            int next = SettingsIcons.ABOUT.equals(icon) ? 2 :
                    SettingsIcons.COSMETICS.equals(icon) ? 1 : 0;
            if (base == c.background && hue == tint && scene == next && flat == c.flat) return;
            base = c.background;
            ink = c.title;
            flat = c.flat;
            hue = tint;
            scene = next;
            sky = null;
            invalidate();
        }

        @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            super.onSizeChanged(w,h,oldW,oldH);
            sky = null;
        }

        private void build(float w, float h) {
            float side = Math.min(12*dp,w*.05f);
            box.set(side,dp,w-side,h-dp);
            clip.rewind();
            clip.addRoundRect(box,18*dp,18*dp,Path.Direction.CW);
            sky = new LinearGradient(0,0,w,h,new int[]{
                    CategoryTiles.mix(base,hue,43),CategoryTiles.mix(base,hue,11),
                    CategoryTiles.mix(base,ink,5),CategoryTiles.mix(base,hue,35)},
                    new float[]{0,.30f,.62f,1}, Shader.TileMode.CLAMP);
            ridge.rewind();
            ridge.moveTo(0,h);
            ridge.lineTo(0,h*.76f);
            for (int i=0; i<12; i++) {
                float x=i*w/12f;
                float y=h*(.65f+.28f*(1-Math.abs(i-6)/6f));
                if (scene==1) ridge.quadTo(x+w/24f,y-h*.16f,x+w/12f,y);
                else ridge.lineTo(x,y-(i%2)*.13f*h);
            }
            ridge.lineTo(w,h*.55f);
            ridge.lineTo(w,h);
            ridge.close();
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            if(flat || w<100*dp || h<10*dp) return;
            if(sky==null) build(w,h);
            int save=c.save();
            if(getLayoutDirection()==LAYOUT_DIRECTION_RTL) c.scale(-1,1,w/2,h/2);
            c.clipPath(clip);
            p.setStyle(Paint.Style.FILL);
            p.setShader(sky);
            c.drawRect(box,p);
            p.setShader(null);
            float x=w*.883f, y=h*.37f, r=Math.min(h*.16f,w*.033f);
            p.setColor(hue);
            p.setAlpha(50);
            c.drawCircle(x,y,r*1.6f,p);
            p.setColor(CategoryTiles.mix(hue,ink,58));
            p.setAlpha(155);
            c.drawCircle(x,y,r,p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp);
            if(scene==2) {
                int orbit=c.save();
                c.rotate(-22,x,y);
                c.drawOval(x-r*1.9f,y-r*.35f,x+r*1.9f,y+r*.35f,p);
                c.restoreToCount(orbit);
            }
            p.setColor(ink);
            p.setAlpha(125);
            for(int i=0;i<16;i++) {
                float sx=w*((i%2==0?.066f:.81f)+(i*17%13)*.009f);
                float sy=h*(.12f+(i*11%17)*.036f);
                float d=dp*(i%5==0?2.7f:.8f);
                c.drawLine(sx-d,sy,sx+d,sy,p);
                c.drawLine(sx,sy-d,sx,sy+d,p);
            }
            p.setStyle(Paint.Style.FILL);
            p.setColor(hue);
            p.setAlpha(52);
            c.drawPath(ridge,p);
            p.setColor(base);
            p.setAlpha(139);
            c.translate(0,h*.09f);
            c.drawPath(ridge,p);
            c.restoreToCount(save);
            p.setAlpha(255);
            p.setColor(CategoryTiles.mix(base,hue,45));
            p.setStrokeWidth(dp*.8f);
            p.setStyle(Paint.Style.STROKE);
            c.drawRoundRect(box,18*dp,18*dp,p);
        }
    }
}

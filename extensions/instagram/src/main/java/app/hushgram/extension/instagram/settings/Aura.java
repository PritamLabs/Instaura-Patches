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

    /** The whole preference row can change a switch, including through the keyboard.
     * Native checked state drives the pulse without replacing the preference listener. */
    static void switchMotion(android.widget.Switch toggle) {
        if (toggle.getStateListAnimator() != null || !ValueAnimator.areAnimatorsEnabled()) return;
        StateListAnimator motion = new StateListAnimator();
        int enabled = android.R.attr.state_enabled;
        int checked = android.R.attr.state_checked;
        motion.addState(new int[]{-enabled}, scale(toggle, 1f, true));
        motion.addState(new int[]{enabled, android.R.attr.state_pressed}, scale(toggle, .94f, false));
        motion.addState(new int[]{enabled, checked}, settle(toggle, 1.055f, .94f));
        motion.addState(new int[]{enabled, -checked}, settle(toggle, .956f, 1.035f));
        toggle.setStateListAnimator(motion);
        motion.jumpToCurrentState();
    }

    private static ObjectAnimator settle(View view, float x, float y) {
        ObjectAnimator motion = ObjectAnimator.ofPropertyValuesHolder(view,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, x, 1f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, y, 1f));
        motion.setDuration(205L);
        motion.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        return motion;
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
        private ValueAnimator orbit;
        private float arrival = 1f;
        private boolean played;
        private int glow, horizon, edge;
        private static final int WAVES = 1, PLANET = 2, SIGNAL = 3, STARS = 4;

        private void stopOrbit() {
            if (orbit != null) {
                orbit.cancel();
                orbit.removeAllUpdateListeners();
                orbit = null;
            }
            arrival = 1f;
        }

        private void playOrbit() {
            if (played || scene != PLANET || flat || !isAttachedToWindow() || !isShown()
                    || !ValueAnimator.areAnimatorsEnabled()) return;
            played = true;
            arrival = 0f;
            orbit = ValueAnimator.ofFloat(0f, 1f);
            orbit.setInterpolator(new DecelerateInterpolator(1.5f));
            orbit.setDuration(840L);
            orbit.addUpdateListener(a -> {
                arrival = a.getAnimatedFraction();
                invalidate();
            });
            orbit.start();
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            playOrbit();
        }

        @Override protected void onDetachedFromWindow() {
            stopOrbit();
            super.onDetachedFromWindow();
        }

        @Override protected void onVisibilityChanged(View changedView, int visibility) {
            super.onVisibilityChanged(changedView, visibility);
            if (visibility == VISIBLE) playOrbit();
            else stopOrbit();
        }

        Banner(Context context) {
            super(context);
            dp = getResources().getDisplayMetrics().density;
            setWillNotDraw(false);
        }

        void theme(ScreenColors c, int tint, String icon) {
            int next = SettingsIcons.ABOUT.equals(icon) ? PLANET :
                    SettingsIcons.COSMETICS.equals(icon) ? WAVES :
                    SettingsIcons.PAUSE.equals(icon) ? SIGNAL :
                    SettingsIcons.PRIVACY.equals(icon) ? STARS : 0;
            if (base == c.background && ink == c.title && hue == tint && scene == next && flat == c.flat) return;
            stopOrbit();
            played = false;
            base = c.background;
            ink = c.title;
            flat = c.flat;
            hue = tint;
            scene = next;
            glow = CategoryTiles.mix(hue,ink,58);
            horizon = CategoryTiles.mix(hue,ink,27);
            edge = CategoryTiles.mix(base,hue,48);
            sky = null;
            playOrbit();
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
                if (scene==WAVES) ridge.quadTo(x+w/24f,y-h*.16f,x+w/12f,y);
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
            // Long or translated titles can reach the edges. Dim the ornaments under text.
            float used = getChildCount() < 2 ? 0 : getChildAt(0).getWidth()+getChildAt(1).getWidth();
            boolean tight = used > w*.68f;
            if (scene == PLANET) {
                x += (1f-arrival)*r*1.55f;
                y += (1f-arrival)*r*.8f;
                r *= .65f+arrival*.35f;
            }
            p.setColor(hue);
            p.setAlpha(tight ? 16 : 50);
            c.drawCircle(x,y,r*1.6f,p);
            p.setColor(glow);
            p.setAlpha(tight ? 27 : 175);
            c.drawCircle(x,y,r,p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp);
            if(scene==PLANET) {
                int orbit=c.save();
                c.rotate(-22-48*(1f-arrival),x,y);
                c.drawOval(x-r*1.9f,y-r*.35f,x+r*1.9f,y+r*.35f,p);
                float angle = (arrival*1.6f+.12f)*3.1415927f;
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x+r*1.9f*(float)Math.cos(angle), y+r*.35f*(float)Math.sin(angle), dp*1.65f, p);
                c.restoreToCount(orbit);
            }
            p.setColor(ink);
            p.setAlpha(tight ? 35 : 125);
            if (scene == STARS) {
                float a = .082f*w, b = .129f*w, d = .185f*w;
                c.drawLine(a,.46f*h,b,.22f*h,p);
                c.drawLine(b,.22f*h,d,.38f*h,p);
                c.drawCircle(a,.46f*h,dp*1.6f,p);
                c.drawCircle(b,.22f*h,dp*2.2f,p);
                c.drawCircle(d,.38f*h,dp*1.6f,p);
            }
            if (scene == SIGNAL) {
                p.setStrokeWidth(dp*1.8f);
                for (int i=0;i<8;i++) {
                    float amp = (i==3? .19f : i==2 || i==5 ? .115f : .05f)*h;
                    float px = w*.075f+i*dp*4f;
                    c.drawLine(px,.5f*h-amp,px,.5f*h+amp,p);
                }
                p.setStrokeWidth(dp);
            }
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
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp*.85f);
            p.setColor(horizon);
            p.setAlpha(tight ? 47 : 112);
            c.drawPath(ridge,p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(base);
            p.setAlpha(139);
            c.translate(0,h*.09f);
            c.drawPath(ridge,p);
            c.restoreToCount(save);
            p.setAlpha(255);
            p.setColor(edge);
            p.setStrokeWidth(dp*.8f);
            p.setStyle(Paint.Style.STROKE);
            c.drawRoundRect(box,18*dp,18*dp,p);
        }
    }
}

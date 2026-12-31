/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.settings;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.widget.*;
import android.graphics.*;
import android.widget.Switch;
import android.graphics.drawable.GradientDrawable;
import android.app.Dialog;
import android.view.Window;
import android.view.WindowManager;
import android.graphics.drawable.ColorDrawable;
import android.animation.ValueAnimator;

import app.hushgram.extension.instagram.direct.MessagesLock;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.L10n;
import app.hushgram.extension.shared.settings.HushgramPause;

/** UI and device-local choices. Account state and media never enter preference exports. */
public final class V2 {
    private V2() {}
    public static void inset(View page) { SettingsDialog.keepOffTheBars(page); }
    public static final int WHITE = 0xfffafafa, MUTED = 0xffacacb0, BLUE = 0xff0989ff;
    public static final int FULL = -1, WRAP = -2;
    public static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences("instaura_ui_v2", Context.MODE_PRIVATE);
    }
    public static boolean active() {
        try { return Utils.settingsReady() && !HushgramPause.isPaused(); }
        catch (Throwable unavailable) { return false; }
    }
    public static boolean option(String key, boolean fallback) {
        try { return active() && prefs(Utils.getContext()).getBoolean(key, fallback); }
        catch (Throwable unavailable) { return false; }
    }
    public static boolean alive(Activity a) {
        return a != null && !a.isFinishing() && !a.isDestroyed() && active() && !MessagesLock.locked();
    }
    public static boolean editable(Activity a) {
        return alive(a) && !SettingsLock.locked();
    }
    public static int dp(Context c, float size) { return Math.round(c.getResources().getDisplayMetrics().density * size); }
    public static void pad(View v,int x,int y) { int h=dp(v.getContext(),x), k=dp(v.getContext(),y); v.setPadding(h,k,h,k); }
    public static GradientDrawable shape(Context c,int color,int radius,int line) {
        GradientDrawable b=new GradientDrawable();
        b.setColor(color); b.setCornerRadius(dp(c,radius));
        if(line!=0)b.setStroke(Math.max(1,dp(c,.6f)),line);
        return b;
    }
    public static LinearLayout stack(Context c,boolean vertical) {
        LinearLayout v=new LinearLayout(c);
        v.setOrientation(vertical?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
        if(!vertical)v.setGravity(Gravity.CENTER_VERTICAL);
        return v;
    }
    public static LinearLayout.LayoutParams size(int w,int h,float weight) {
        return new LinearLayout.LayoutParams(w,h,weight);
    }
    public static TextView label(Context c,String title,float sp,int color,boolean heavy) {
        TextView v=new TextView(c);
        v.setText(L10n.t(c,title)); v.setTextColor(color); v.setTextSize(sp);
        v.setGravity(Gravity.CENTER_VERTICAL); v.setIncludeFontPadding(false);
        if(heavy)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return v;
    }
    public static void note(String text) { Utils.showToastShort(L10n.t(text)); }
    public static void gap(LinearLayout p,int height) { p.addView(new Space(p.getContext()),FULL,dp(p.getContext(),height)); }
    public static void line(LinearLayout p,int left) {
        View v=new View(p.getContext()); v.setBackgroundColor(0x1affffff);
        LinearLayout.LayoutParams s=size(FULL,1,0); s.setMarginStart(dp(p.getContext(),left)); p.addView(v,s);
    }
    public static void tap(View v, Runnable task) {
        v.setFocusable(true);
        v.setOnClickListener(b->{
            try { task.run(); }
            catch (RuntimeException unavailable) {note("Couldn't start that. Try again.");}
        });
    }
    public static ImageView glyph(Context c,String data,int color) {
        ImageView v=new ImageView(c);
        v.setImageDrawable(data.startsWith("line/") ? new LineArt(data.substring(5),color) : SettingsIcons.icon(c,data,color));
        return v;
    }
    public static Switch control(Context c, boolean checked) {
        Switch s=new Switch(c){
            final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas){
                float mid=getHeight()*.5f, radius=dp(c,14),left=(getWidth()-dp(c,52))*.5f;
                float right=getWidth()-left;
                pen.setColor(isChecked()?BLUE:0xff3a3a3f);
                canvas.drawRoundRect(left,mid-radius,right,mid+radius,radius,radius,pen);
                float x=isChecked()!=(getLayoutDirection()==View.LAYOUT_DIRECTION_RTL)?right-radius:left+radius;
                pen.setColor(WHITE);canvas.drawCircle(x,mid,radius-dp(c,1.5f),pen);
            }
        };
        s.setShowText(false);s.setMinimumHeight(dp(c,34));s.setSwitchMinWidth(dp(c,52));s.setChecked(checked);
        return s;
    }
    public static void languages(Activity a){
        if(!alive(a))return;
        if(Build.VERSION.SDK_INT>=33){
            try{
                a.startActivity(new android.content.Intent(android.provider.Settings.ACTION_APP_LOCALE_SETTINGS,
                        android.net.Uri.fromParts("package",a.getPackageName(),null)));
                return;
            }catch(RuntimeException noAppPage){ /* use the language settings available on this device */ }
        }
        try{a.startActivity(new android.content.Intent(android.provider.Settings.ACTION_LOCALE_SETTINGS));}
        catch(RuntimeException unavailable){note("Language settings unavailable");}
    }
    public static void animate(View v,int distance) {
        if (Build.VERSION.SDK_INT>=26 && !ValueAnimator.areAnimatorsEnabled()) return;
        v.setAlpha(.04f); v.setTranslationY(dp(v.getContext(),distance));
        v.animate().alpha(1f).translationY(0).setDuration(205).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
    }
    public static Dialog panel(Activity a,View body,int gravity,int width,int y,boolean blur) {
        Dialog d=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window w=d.getWindow();
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        w.setGravity(gravity);
        w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        w.setDimAmount(blur?.48f:.3f);
        if(blur && Build.VERSION.SDK_INT>=31 && a.getWindowManager().isCrossWindowBlurEnabled()){
            w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            WindowManager.LayoutParams p=w.getAttributes();p.setBlurBehindRadius(dp(a,18));w.setAttributes(p);
        }
        if((a.getWindow().getAttributes().flags&WindowManager.LayoutParams.FLAG_SECURE)!=0)
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        d.setContentView(body);d.setCanceledOnTouchOutside(true);
        WindowManager.LayoutParams p=w.getAttributes(); p.y=dp(a,y); p.width=width;p.height=WRAP;
        w.setAttributes(p);
        return d;
    }
}

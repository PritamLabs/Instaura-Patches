/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.settings;

import static app.hushgram.extension.instagram.settings.V2.*;
import android.app.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import java.lang.ref.WeakReference;
import app.hushgram.extension.shared.L10n;

/** A Home long press opens exactly one dismissible sheet. Ordinary tab presses remain native. */
final class QuickSheet {
    private static WeakReference<Dialog> current=new WeakReference<>(null);
    static boolean home(Object tab) {
        if (!NavigationTarget.FEED.matches(tab) || !SettingsEntry.installed() || !option("home_sheet",true)) return false;
        // An explicit Home shortcut owns its fallback and its haptic behavior even if unavailable.
        if (Settings.NAVIGATION_SETTINGS_TARGET.get().matches(tab)) return true;
        return !(Settings.GHOST_TAB_TARGET.get().matches(tab) || Settings.QUALITY_TAB_TARGET.get().matches(tab)
                || Settings.SAVED_PROFILES_TAB_TARGET.get().matches(tab) || Settings.FAVORITES_TAB_TARGET.get().matches(tab)
                || Settings.SAVED_TAB_TARGET.get().matches(tab) || Settings.SHORTCUT_CHAT_TAB_TARGET.get().matches(tab));
    }
    static boolean show(Activity a, View anchor, View.OnLongClickListener host) {
        if(!alive(a))return false;
        Dialog old=current.get();
        if(old!=null && old.isShowing()){
            if(old.getContext() == a || old.getOwnerActivity()==a)return true;
            old.dismiss();
        }
        try {
            QuickSheet q=new QuickSheet(a,anchor,host);
            q.dialog.setOwnerActivity(a);q.dialog.show();current=new WeakReference<>(q.dialog);
            animate(q.scroll,48);return true;
        }catch(RuntimeException unavailable){return false;}
    }
    final ScrollView scroll;
    final LinearLayout body;
    final Activity a;
    final Dialog dialog;
    QuickSheet(Activity a, View anchor, View.OnLongClickListener original) {
        this.a=a;
        int width=Math.min(dp(a,520),a.getResources().getDisplayMetrics().widthPixels-dp(a,20));
        scroll=new ScrollView(a);scroll.setVerticalScrollBarEnabled(false);
        body=stack(a,true); scroll.addView(body,FULL,WRAP);
        dialog=panel(a,scroll,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,width,0,true);
        int inset=dp(a,10);
        GradientDrawable surface=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xee262626,0xf2101011,0xf30b0b0d});
        float r=dp(a,27);surface.setCornerRadii(new float[]{r,r,r,r,0,0,0,0});
        scroll.setBackground(surface);scroll.setClipToOutline(true);
        body.setPadding(inset,dp(a,8),inset,dp(a,30));
        View grip=new View(a);grip.setBackground(shape(a,0x88e1dedd,3,0));
        LinearLayout.LayoutParams bar=size(dp(a,31),dp(a,4),0);bar.gravity=Gravity.CENTER_HORIZONTAL;
        body.addView(grip,bar);
        TextView title=label(a,"Quick Access",19,WHITE,true);title.setGravity(Gravity.CENTER);
        body.addView(title,FULL,dp(a,58));
        title.setOnTouchListener(new View.OnTouchListener(){
            float y;
            @Override public boolean onTouch(View v,MotionEvent e){
                switch(e.getActionMasked()){
                    case MotionEvent.ACTION_DOWN: y=e.getRawY(); v.getParent().requestDisallowInterceptTouchEvent(true);break;
                    case MotionEvent.ACTION_MOVE:scroll.setTranslationY(Math.max(0,e.getRawY()-y));break;
                    case MotionEvent.ACTION_UP: if(scroll.getTranslationY()>dp(a,54)){dialog.dismiss();break;}v.performClick();
                    case MotionEvent.ACTION_CANCEL:scroll.animate().translationY(0).setDuration(140).start();break;
                    default:break;
                }
                return true;
            }
        });
        section("SETTINGS");
        LinearLayout top=group();
        row(top,SettingsIcons.SETTINGS,"Instaura Settings",()->SettingsEntry.requestOpen(a));
        row(top,SettingsIcons.TOOLS,"Developer Options",()->{
            if(original!=null && anchor.isAttachedToWindow() && anchor.isShown() && original.onLongClick(anchor))return;
            route("tools");
        });
        row(top,SettingsIcons.UPDATES,"Restart App",()->new AlertDialog.Builder(a)
                .setTitle(L10n.t(a,"Restart Instagram to apply these choices.")).setNegativeButton(android.R.string.cancel,null)
                .setPositiveButton(android.R.string.ok,(d,i)->{
                    if(alive(a) && RestartNow.restart(a)!=RestartNow.Outcome.RESTARTING)
                        note(L10n.t(a,"Couldn't start that. Try again."));
                }).show());
        gap(body,8);section("FEATURES");
        LinearLayout features=group();
        row(features,SettingsIcons.DOWNLOADS,"Download History",()->route("downloads"));
        row(features,SettingsIcons.COSMETICS,"Change Themes",()->route("themes"));
        row(features,SettingsIcons.UPDATES,"Activity History",()->route("history"));
    }
    void route(String action){SettingsEntry.openOn(a,"instaura/v2/"+action);}
    void section(String s){
        TextView t=label(a,s,11,MUTED,true);t.setLetterSpacing(.08f);pad(t,17,0);
        body.addView(t,FULL,dp(a,31));
    }
    LinearLayout group(){
        LinearLayout g=stack(a,true);g.setBackground(shape(a,0x1fffffff,16,0x17ffffff));
        body.addView(g,FULL,WRAP);return g;
    }
    void row(LinearLayout p,String icon,String name,Runnable action){
        if(p.getChildCount()>0)line(p,47);
        LinearLayout row=stack(a,false);pad(row,14,10);row.setMinimumHeight(dp(a,49));
        row.addView(glyph(a,icon,WHITE),dp(a,19),dp(a,19));
        TextView text=label(a,name,15,WHITE,false);pad(text,14,0);
        row.addView(text,size(0,WRAP,1));row.addView(label(a,"›",21,0x88ffffff,false));
        tap(row,()->{
            dialog.dismiss();
            anchorPost(action);
        });
        p.addView(row,FULL,WRAP);
    }
    private void anchorPost(Runnable action) {
        a.getWindow().getDecorView().post(()->{
            if(!alive(a))return;
            try{ action.run(); }catch(RuntimeException failure){note(L10n.t(a,"Couldn't start that. Try again."));}
        });
    }
    static void handle(HushgramPreferenceFragment page,String route) {
        Activity a=page.getActivity();
        if(!page.isResumed() || !alive(a))return;
        if(!editable(a)){note("These settings are locked. Ask to unlock first.");return;}
        switch(route){
            case "downloads": page.openLibrary();break;
            case "history":
                android.preference.Preference row=page.findPreference(HushgramPreferenceFragment.VIEWING_HISTORY_ROW);
                if(row==null)page.searchSettings("Viewing history");
                else ViewingHistoryPage.open(a,row);
                break;
            case "tools":page.searchSettings("diagnostic");break;
            case "themes":Studio.open(a,page);break;
            default:break;
        }
    }
}

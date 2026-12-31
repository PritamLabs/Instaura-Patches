/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.reels;

import android.app.Activity;
import android.os.*;
import android.view.*;
import android.view.inspector.WindowInspector;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import java.lang.ref.WeakReference;
import java.util.*;
import app.hushgram.extension.instagram.direct.ChatAccounts;
import app.hushgram.extension.instagram.settings.V2;
import app.hushgram.extension.shared.Utils;
import static app.hushgram.extension.instagram.settings.V2.*;

/** Only inspect the sort popup for a bounded interval after the profile sort gate was read. */
public final class ReelMenu {
    private static volatile WeakReference<Object> tab=new WeakReference<>(null);
    private static WeakReference<PopupWindow> open=new WeakReference<>(null);
    private static int generation;
    private static WeakReference<View> watching=new WeakReference<>(null);
    private static final ViewTreeObserver.OnWindowFocusChangeListener focus=focused->{
        if(!focused && tab.get()!=null && ReelsJump.showing(tab.get()))probe();
    };
    private ReelMenu(){}
    static boolean current(Object candidate){return candidate!=null && candidate==tab.get() && option("sort",true);}
    public static void resumed(Object value){
        if(value==null || !option("sort",true))return;
        tab=new WeakReference<>(value);
        // No polling on page entry. The patched sort eligibility read arms the inspection.
        // A focusable popup in another window can also be announced long after the initial bind.
        if(Build.VERSION.SDK_INT<29)return;
        try{
            Activity host=(Activity)value.getClass().getMethod("getActivity").invoke(value);
            if(!alive(host))return;
            View decor=host.getWindow().getDecorView();
            ViewTreeObserver observer=decor.getViewTreeObserver();
            if(!observer.isAlive())return;
            View prior=watching.get();
            if(prior==decor)return;
            if(prior!=null && prior.getViewTreeObserver().isAlive())
                prior.getViewTreeObserver().removeOnWindowFocusChangeListener(focus);
            observer.addOnWindowFocusChangeListener(focus);
            watching=new WeakReference<>(decor);
        }catch(ReflectiveOperationException | RuntimeException ignored){ /* sort eligibility hook remains */ }
    }
    public static void probe(){
        try{
            if(Build.VERSION.SDK_INT<29 || !option("sort",true) || tab.get()==null)return;
            Utils.runOnMainThread(()->{
                int run=++generation;
                new Handler(Looper.getMainLooper()).postDelayed(()->scan(run,0),35);
            });
        }catch(RuntimeException unavailable){/* calendar fallback */}
    }
    private static void scan(int run,int n){
        if(run!=generation||Build.VERSION.SDK_INT<29)return;
        Object candidate=tab.get();PopupWindow previous=open.get();
        if(!current(candidate) || (previous!=null && previous.isShowing()))return;
        try{
            Activity a=(Activity)candidate.getClass().getMethod("getActivity").invoke(candidate);
            if(!alive(a))return;
            if(ReelsJump.showing(candidate)){
                List<View> roots=WindowInspector.getGlobalWindowViews();
                for(int i=roots.size()-1;i>=0;i--){
                    View root=roots.get(i);
                    if(root==null || !root.isShown() || root.getWindowToken()==null ||
                           root.getApplicationWindowToken()!=a.getWindow().getDecorView().getApplicationWindowToken())continue;
                    Pair pair=new Pair();
                    collect(root,pair,0,new int[]{900});
                    if(pair.valid(a) && inject(a,candidate,pair,root))return;
                }
            }
            if(n<4)new Handler(Looper.getMainLooper()).postDelayed(()->scan(run,n+1),n<2?64:145);
        }catch(ReflectiveOperationException | RuntimeException ignored){/* no compatible host popup */}
    }
    static String normalize(CharSequence value){
        return value==null?"":value.toString().replace("✓","").replace("✔","").trim().toLowerCase(Locale.ROOT);
    }
    static int kind(CharSequence value){
        switch(normalize(value)){
            case "latest":case "newest":case "most recent":case "नवीनतम":case "सबसे नए":case "সাম্প্রতিক":case "সর্বশেষ":return 1;
            case "most viewed":case "most views":case "सबसे ज़्यादा देखे गए":case "সবচেয়ে বেশি দেখা হয়েছে":return 2;
            case "oldest":return 3;
            default:return 0;
        }
    }
    static final class Pair{
        View latest,views;int matches;boolean third;int selected=-1;
        boolean valid(Activity a){
            if(latest==null||views==null||latest==views||third||matches!=2)return false;
            int[] x=new int[2],y=new int[2];latest.getLocationOnScreen(x);views.getLocationOnScreen(y);
            int space=y[1]-x[1];
            return Math.abs(x[0]-y[0])<=dp(a,18) && space>=dp(a,24) && space<=dp(a,82)
                    && latest.getWidth()<=dp(a,350) && views.getWidth()<=dp(a,350)
                    && latest.getRootView()==views.getRootView() && common(latest,views)!=null;
        }
    }
    static View common(View v,View other){
        View a=v;
        for(int i=0;i<5 && a!=null;i++){
            View b=other;
            for(int j=0;j<5 && b!=null;j++){
                if(a==b)return a;
                b=b.getParent() instanceof View?(View)b.getParent():null;
            }
            a=a.getParent() instanceof View?(View)a.getParent():null;
        }
        return null;
    }
    static void collect(View v,Pair pair,int depth,int[] work){
        if(depth>42 || --work[0]<0 || v.getVisibility()!=View.VISIBLE)return;
        if(v instanceof TextView){
            CharSequence label=((TextView)v).getText();
            if(label==null || label.length()>48)return;
            int type=kind(label);if(type==0)return;
            if(type==3){pair.third=true;return;}
            View row=v;
            for(int i=0;i<4 && !row.isClickable() && row.getParent() instanceof View;i++)row=(View)row.getParent();
            if(!row.isClickable() || !row.isEnabled())return;
            if(type==1)pair.latest=row;else pair.views=row;
            if(row.isSelected()||row.isActivated()||v.isSelected()||v.isActivated()
                    ||label.toString().contains("✓")||label.toString().contains("✔")
                    ||(v instanceof Checkable && ((Checkable)v).isChecked()))pair.selected=type==1?0:2;
            pair.matches++;
        }else if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount() && work[0]>0;i++)collect(g.getChildAt(i),pair,depth+1,work);
        }
    }
    static LinearLayout menu(Activity a,int selected,int rowHeight,java.util.function.IntConsumer choice){
        LinearLayout box=stack(a,true);box.setBackground(shape(a,0xff060607,16,0x24ffffff));pad(box,3,4);
        String[] names={"Latest","Oldest","Most viewed"};
        for(int i=0;i<names.length;i++){
            final int index=i;
            LinearLayout row=stack(a,false);pad(row,17,0);
            TextView title=label(a,names[i],14,WHITE,false);
            row.addView(title,size(0,WRAP,1));
            if(i==selected){row.setSelected(true);row.addView(label(a,"✓",16,WHITE,false));}
            tap(row,()->choice.accept(index));box.addView(row,FULL,rowHeight);
        }
        return box;
    }
    static boolean inject(Activity a,Object candidate,Pair pair,View root){
        View container=common(pair.latest,pair.views);
        if(container==null)return false;
        int[] loc=new int[2];pair.latest.getLocationOnScreen(loc);int[] loc2=new int[2];pair.views.getLocationOnScreen(loc2);
        int rowHeight=Math.max(dp(a,43),loc2[1]-loc[1]);
        int width=Math.max(dp(a,150),Math.max(pair.latest.getWidth(),container.getWidth()));
        if(width>dp(a,345))return false;
        PopupWindow popup=new PopupWindow(a);
        popup.setWidth(width);popup.setHeight(3*rowHeight+dp(a,8));popup.setFocusable(false);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));popup.setElevation(dp(a,9));
        popup.setOutsideTouchable(true);popup.setTouchable(true);
        View.OnAttachStateChangeListener gone=new View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(View v){}
            public void onViewDetachedFromWindow(View v){popup.dismiss();}
        };
        popup.setOnDismissListener(()->pair.latest.removeOnAttachStateChangeListener(gone));
        Runnable closeOriginal=()->{
            if(root!=a.getWindow().getDecorView() && root.isAttachedToWindow()){
                root.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_BACK));
                root.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,KeyEvent.KEYCODE_BACK));
            }
        };
        String account=ChatAccounts.active();
        popup.setContentView(menu(a,pair.selected,rowHeight,index->{
                popup.dismiss();
                if(!current(candidate)||!alive(a)||!Objects.equals(account,ChatAccounts.active())||!ReelsJump.showing(candidate))return;
                if(index!=1){
                    View original=index==0?pair.latest:pair.views;
                    if(original.isAttachedToWindow()&&original.isEnabled())original.performClick();
                }else{
                    closeOriginal.run();
                    a.getWindow().getDecorView().postDelayed(()->start(candidate,a,account),120);
                }
            }));
        popup.showAtLocation(a.getWindow().getDecorView(),Gravity.TOP|Gravity.LEFT,Math.max(0,loc[0]),Math.max(0,loc[1]-dp(a,4)));
        open=new WeakReference<>(popup);pair.latest.addOnAttachStateChangeListener(gone);
        return true;
    }
    public static boolean start(Object expected,Activity screen,String owner){
        if(!current(expected)||!alive(screen)||!Objects.equals(owner,ChatAccounts.active())||!ReelsJump.showing(expected))return false;
        WeakReference<Object> weak=new WeakReference<>(expected);
        WeakReference<Activity> host=new WeakReference<>(screen);
        ReelsJump.sorted(expected,screen,()->current(weak.get()) && Objects.equals(owner,ChatAccounts.active()) && alive(host.get()));
        return true;
    }
}

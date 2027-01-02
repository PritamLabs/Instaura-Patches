/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.reels;

import android.app.Activity;
import android.app.Dialog;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.ViewAnimator;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.BooleanSupplier;
import app.hushgram.extension.instagram.direct.ChatAccounts;
import app.hushgram.extension.instagram.direct.ChatHistory;
import app.hushgram.extension.instagram.download.InstagramMedia;
import app.hushgram.extension.instagram.download.ViewingHistory;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.L10n;
import static app.hushgram.extension.instagram.settings.V2.*;

/**
 * Sort the loaded model, leaving Instagram's positions, layout manager and cursor alone.
 * Use the foreground profile's own pagination control when available, and show
 * the known rows immediately while more data arrives.
 */
final class ProfileRows {
    private static WeakReference<Dialog> active=new WeakReference<>(null);
    final Activity activity;
    final ViewGroup source;
    final BooleanSupplier current;
    final String account;
    final ProfilePage460 host;
    int waitingForReady;
    long started;
    android.widget.ProgressBar progress;
    final Handler ui=new Handler(Looper.getMainLooper());
    final OldestGrid snapshot=new OldestGrid();
    Dialog sheet;
    GridView grid;
    TextView counter;
    boolean reading,closed;
    int requestedAt=-1,requests;
    final Runnable refresh=this::read;
    int awaiting;
    final View.OnLayoutChangeListener layout=(v,l,t,r,b,ol,ot,or,ob)->later(170);
    final View.OnAttachStateChangeListener attach=new View.OnAttachStateChangeListener(){
        public void onViewAttachedToWindow(View v){}
        public void onViewDetachedFromWindow(View v){sheet.dismiss();}
    };
    ProfileRows(Activity a,ViewGroup source,BooleanSupplier current,ProfilePage460 host){
        this.host=host;
        this.activity=a;this.source=source;this.current=current;account=ChatAccounts.active();
    }
    boolean valid(){
        return !closed && (host==null || host.bound()) && current.getAsBoolean() && source.isShown() && source.isAttachedToWindow()
                && Objects.equals(account,ChatAccounts.active()) && sheet!=null && sheet.isShowing();
    }
    void start(){
        Dialog old=active.get();if(old!=null&&old.isShowing())old.dismiss();
        if(!current.getAsBoolean())return;
        started=android.os.SystemClock.elapsedRealtime();
        sheet=OldestGrid.present(activity,this,source);
        active=new WeakReference<>(sheet);
        source.addOnLayoutChangeListener(layout);
        source.addOnAttachStateChangeListener(attach);
        read();
    }
    void stop(){
        closed=true;
        ui.removeCallbacksAndMessages(null);
        source.removeOnLayoutChangeListener(layout);
        source.removeOnAttachStateChangeListener(attach);
        grid.setOnItemClickListener(null);grid.setAdapter(null);
        if(sheet==active.get())active.clear();
    }
    void later(long delay){
        if(closed)return;
        ui.removeCallbacks(refresh);ui.postDelayed(refresh,delay);
    }
    static List<List<?>> rows(ViewGroup list){
        try{
            Object adapter=list.getClass().getMethod("getAdapter").invoke(list);
            if(adapter==null)return Collections.emptyList();
            int count=(Integer)adapter.getClass().getMethod("getItemCount").invoke(adapter);
            if(count<=0 || count>OldestGrid.MAX_ROWS)return Collections.emptyList();
            List<List<?>> result=new ArrayList<>();
            int budget=OldestGrid.MAX_ROWS*2;
            for(List<?> group:ChatHistory.rowLists(adapter,count)){
                if(budget<group.size()||result.size()>=4)break;
                result.add(new ArrayList<>(group));budget-=group.size();
            }
            return result;
        }catch(ReflectiveOperationException|RuntimeException unsupported){return Collections.emptyList();}
    }
    static final class Item{
        final String id,cover;
        Item(String id,String cover){this.id=id;this.cover=cover;}
    }
    // Only actual media models, or a list of exact transition IDs. A candidate row set must
    // overlap the active grid before an off-screen item can be shown.
    static List<Item> extract(List<List<?>> groups,Set<Long> anchors){
        List<Item> best=Collections.emptyList();int overlap=0;
        for(List<?> group:groups){
            Set<Long> matched=new HashSet<>();
            List<Item> found=new ArrayList<>();
            int[] budget={45000};
            for(Object row:group){
                if(row==null)continue;
                if(budget[0]<=0||found.size()>=OldestGrid.MAX_ROWS)break;
                if(row instanceof String){
                    String id=(String)row;
                    if(id.matches("[0-9]{1,19}_[0-9]{1,20}"))found.add(new Item(id,null));
                }else{
                    // Look at each model row independently, never the session, screen or other tabs.
                    for(Object media:ChatHistory.mediaInRow(row,budget)){
                        try{
                            String id=InstagramMedia.mediaId(media);
                            if(OldestGrid.number(id)>0)found.add(new Item(id,ViewingHistory.picture(media)));
                        }catch(RuntimeException stale){/* rebound row */}
                    }
                }
            }
            for(Item item:found){
                long n=OldestGrid.number(item.id);
                if(anchors.contains(n))matched.add(n);
            }
            if(matched.size()>overlap){best=found;overlap=matched.size();}
        }
        return best;
    }
    void read(){
        if(!valid()){sheet.dismiss();return;}
        if(reading){later(250);return;}
        try{
            Set<Long> anchors=new HashSet<>();
            for(ReelsJump.Tile tile:ReelsJump.tiles(source)){
                if(!snapshot.include(tile.name,tile.made,tile.view))break;
                anchors.add(OldestGrid.number(tile.name));
            }
            List<?> direct=host==null?Collections.emptyList():host.rows();
            List<List<?>> groups=direct.isEmpty()?rows(source):Collections.emptyList();
            if(grid.getAdapter()==null && snapshot.count()>0)showRows();
            if(direct.isEmpty()&&(groups.isEmpty()||anchors.isEmpty())){finish(Collections.emptyList());return;}
            reading=true;
            if(!Utils.runOnBackgroundThread(()->{
                List<Item> extra;
                try{
                    extra=direct.isEmpty()?extract(groups,anchors):host.extract(direct);
                    if(!direct.isEmpty() && !anchors.isEmpty()
                            && extra.stream().noneMatch(item->anchors.contains(OldestGrid.number(item.id))))
                        extra=Collections.emptyList();
                }catch(RuntimeException ignored){extra=Collections.emptyList();}
                List<Item> ready=extra;
                ui.post(()->finish(ready));
            }))finish(Collections.emptyList());
        }catch(RuntimeException incompatible){reading=false;showRows();}
    }
    void showRows(){
        if(grid.getAdapter()==null||grid.getAdapter().getCount()!=snapshot.count())
            grid.setAdapter(new OldestGrid.Rows(activity,snapshot.ordered()));
        counter.setText(L10n.f(activity,"%1$d reels",snapshot.count()));
    }
    void finish(List<Item> items){
        reading=false;
        if(!valid()){if(!closed)sheet.dismiss();return;}
        for(Item item:items)snapshot.includeId(item.id,item.cover);
        showRows();
        int count=snapshot.count();
        if(count==0)counter.setText(L10n.t(activity,"No reels on this profile"));
        progress.setVisibility(View.GONE);
        if(requests>=20||count>=OldestGrid.MAX_ROWS||android.os.SystemClock.elapsedRealtime()-started>90000)return;
        if(count<=requestedAt || count==0){
            if(awaiting++<8){progress.setVisibility(View.VISIBLE);later(350+awaiting*200);}
            return;
        }
        if(host!=null){
            if(!sheet.getWindow().getDecorView().hasWindowFocus()){
                if(waitingForReady++<5)later(350);
                return;
            }
            ProfilePage460.Next next=host.next();
            if(next==ProfilePage460.Next.REQUESTED){
                requestedAt=count;requests++;awaiting=0;waitingForReady=0;
                progress.setVisibility(View.VISIBLE);later(650);return;
            }
            if(next==ProfilePage460.Next.WAITING){
                if(waitingForReady++<8){progress.setVisibility(View.VISIBLE);later(550);}
                return;
            }
            if(next==ProfilePage460.Next.END)return;
        }
        View more=more(source,7);
        if(more!=null){
            requestedAt=count;requests++;awaiting=0;
            try{if(more.performClick()){progress.setVisibility(View.VISIBLE);later(600);}}catch(RuntimeException ignored){/* keep this page */}
        }
    }
    static View more(View view,int depth){
        if(depth<=0||view.getVisibility()!=View.VISIBLE)return null;
        if(view instanceof ViewAnimator && view.getClass().getName().equals("com.instagram.ui.widget.loadmore.LoadMoreButton")){
            ViewAnimator footer=(ViewAnimator)view;
            View action=footer.getCurrentView();
            if(footer.getDisplayedChild()==2 && action!=null && action.isEnabled() && action.hasOnClickListeners())
                return action;
            return null;
        }
        if(view instanceof ViewGroup){
            ViewGroup g=(ViewGroup)view;
            for(int i=0;i<g.getChildCount();i++){
                View action=more(g.getChildAt(i),depth-1);
                if(action!=null)return action;
            }
        }
        return null;
    }
}

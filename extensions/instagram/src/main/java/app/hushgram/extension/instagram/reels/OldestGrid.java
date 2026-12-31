/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.reels;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;
import app.hushgram.extension.instagram.direct.ChatAccounts;
import app.hushgram.extension.instagram.settings.V2;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.L10n;
import static app.hushgram.extension.instagram.settings.V2.*;

/**
 * Adapter-independent, per-scan snapshot of the profile grid. Never mutate Instagram's RecyclerView
 * data, its paging cursor, its Popular ranking or its click handlers. Tiles and Bitmaps stay in RAM.
 */
final class OldestGrid {
    static final int MAX_ROWS=12000;
    static final int MAX_BITMAPS=12*1024*1024;
    static final class Entry {
        final String id;
        final long made,number;
        Bitmap picture;
        Entry(String id,long made,long number){this.id=id;this.made=made;this.number=number;}
    }
    private final Map<Long,Entry> items=new LinkedHashMap<>();
    private int bytes;
    private boolean exhausted;
    static long number(String id){
        if(id==null || ReelsJump.madeAt(id)<0)return -1;
        int at=id.indexOf('_');
        try{return Long.parseLong(at<0?id:id.substring(0,at));}catch(NumberFormatException e){return -1;}
    }
    boolean include(String id,long made,View tile){
        long key=number(id);
        if(key<=0)return true;
        Entry entry=items.get(key);
        if(entry==null){
            if(items.size()>=MAX_ROWS)return false;
            entry=new Entry(id,made,key);items.put(key,entry);
        }
        if(tile!=null && entry.picture==null && !exhausted && tile.getWidth()>0 && tile.getHeight()>0){
            int w=72,h=96;
            if(bytes+2*w*h>MAX_BITMAPS){exhausted=true;return true;}
            try{
                Bitmap picture=Bitmap.createBitmap(w,h,Bitmap.Config.RGB_565);
                Canvas canvas=new Canvas(picture);
                float scale=Math.max(w/(float)tile.getWidth(),h/(float)tile.getHeight());
                canvas.translate((w-tile.getWidth()*scale)/2,(h-tile.getHeight()*scale)/2);canvas.scale(scale,scale);
                tile.draw(canvas);
                entry.picture=picture;
                bytes+=picture.getAllocationByteCount();
            }catch(RuntimeException | OutOfMemoryError unavailable){exhausted=true;}
        }
        return true;
    }
    List<Entry> ordered(){
        List<Entry> rows=new ArrayList<>(items.values());
        Collections.sort(rows,Comparator.comparingLong((Entry e)->e.made).thenComparingLong(e->e.number));
        return Collections.unmodifiableList(rows);
    }
    void display(Activity a, Object tab,ViewGroup original){
        if(!V2.alive(a) || !ReelsJump.showing(tab) || items.isEmpty())return;
        final String owner=ChatAccounts.active();
        WeakReference<Object> weak=new WeakReference<>(tab);
        WeakReference<ViewGroup> source=new WeakReference<>(original);
        Utils.runOnBackgroundThread(()->{
            List<Entry> snapshot=ordered();
            Utils.runOnMainThread(()->{
                if(!V2.alive(a) || !Objects.equals(owner,ChatAccounts.active()) ||
                        !ReelMenu.current(weak.get()) || !ReelsJump.showing(weak.get()))return;
                try{present(a,snapshot,source,owner);}catch(RuntimeException failed){note("Couldn't show the Reel grid");}
            });
        });
    }
    static void present(Activity a,List<Entry> rows,WeakReference<ViewGroup> source,String owner){
        Dialog dialog=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
        dialog.setOwnerActivity(a);
        LinearLayout page=stack(a,true);page.setBackgroundColor(Color.BLACK);
        app.hushgram.extension.instagram.settings.V2.inset(page);
        LinearLayout header=stack(a,false);pad(header,10,6);
        TextView back=label(a,"‹",34,WHITE,false);back.setGravity(Gravity.CENTER);
        back.setContentDescription(L10n.t(a,"Back"));tap(back,dialog::dismiss);
        header.addView(back,dp(a,46),dp(a,46));
        header.addView(label(a,"Oldest",19,WHITE,true),size(0,WRAP,1));
        header.addView(label(a,rows.size()+" loaded",13,MUTED,false));
        page.addView(header,FULL,WRAP);
        GridView grid=new GridView(a);grid.setNumColumns(3);grid.setHorizontalSpacing(dp(a,2));grid.setVerticalSpacing(dp(a,2));
        grid.setAdapter(new Rows(a,rows));page.addView(grid,size(FULL,0,1));
        grid.setOnItemClickListener((p,v,i,id)->{
            if(!alive(a)||!Objects.equals(owner,ChatAccounts.active())||source.get()==null){dialog.dismiss();return;}
            ProfileLibrary.open(a,rows.get(i).id);
        });
        dialog.setContentView(page);
        Window w=dialog.getWindow();
        if((a.getWindow().getAttributes().flags&WindowManager.LayoutParams.FLAG_SECURE)!=0)
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        w.setLayout(FULL,FULL);
        page.getViewTreeObserver().addOnWindowFocusChangeListener(focused->{
            if(focused && (!alive(a) || !Objects.equals(owner,ChatAccounts.active()) || source.get()==null
                    || !source.get().isAttachedToWindow()))dialog.dismiss();
        });
        dialog.setOnDismissListener(d->{grid.setAdapter(null);grid.setOnItemClickListener(null);});
        originalTop(source.get());dialog.show();
    }
    static void originalTop(ViewGroup v){
        if(v==null)return;
        try{v.getClass().getMethod("scrollToPosition",int.class).invoke(v,0);}
        catch(ReflectiveOperationException | RuntimeException ignored){/* safe to leave at the prior scroll position */}
    }
    static final class Rows extends BaseAdapter{
        final Context context; final List<Entry> rows;
        Rows(Context c,List<Entry> rows){this.context=c;this.rows=rows;}
        @Override public int getCount(){return rows.size();}
        @Override public Entry getItem(int i){return rows.get(i);}
        @Override public long getItemId(int i){return rows.get(i).number;}
        @Override public boolean hasStableIds(){return true;}
        @Override public View getView(int pos,View convert,ViewGroup container){
            Entry e=rows.get(pos);
            FrameLayout tile=(FrameLayout)convert;
            if(tile==null){
                tile=new FrameLayout(context);tile.setBackgroundColor(0xff1a1921);
                ImageView image=new ImageView(context);image.setScaleType(ImageView.ScaleType.CENTER_CROP);tile.addView(image,FULL,FULL);
                TextView date=label(context,"",11,WHITE,true);pad(date,5,5);
                date.setBackgroundColor(0x99000000);tile.addView(date,new FrameLayout.LayoutParams(FULL,WRAP,Gravity.BOTTOM));
                TextView fallback=label(context,"▶",24,0xffe5b5ff,false);fallback.setGravity(Gravity.CENTER);tile.addView(fallback,FULL,FULL);
            }
            tile.setLayoutParams(new AbsListView.LayoutParams(FULL,Math.max(dp(context,110),container.getWidth()*4/9)));
            ((ImageView)tile.getChildAt(0)).setImageBitmap(e.picture);
            String day=ReelsJump.day(context,e.made);
            ((TextView)tile.getChildAt(1)).setText(day);tile.setContentDescription(day);
            tile.getChildAt(2).setVisibility(e.picture==null?View.VISIBLE:View.GONE);
            return tile;
        }
    }
}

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
 * Read-only snapshot of the profile grid. Never mutate Instagram's RecyclerView
 * data, its paging cursor, its Popular ranking or its click handlers. Tiles and Bitmaps stay in RAM.
 */
final class OldestGrid {
    static final int MAX_ROWS=12000;
    static final int MAX_BITMAPS=12*1024*1024;
    static final class Entry {
        final String id;
        final long made,number;
        Bitmap picture;String cover;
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
    int count(){return items.size();}
    void includeId(String id,String cover){
        if(!include(id,ReelsJump.madeAt(id),null))return;
        Entry e=items.get(number(id));
        if(e!=null && cover!=null && cover.length()<4096)e.cover=cover;
    }
    static Dialog present(Activity a,ProfileRows run,ViewGroup source){
        Dialog dialog=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
        dialog.setOwnerActivity(a);
        LinearLayout page=stack(a,true);page.setBackgroundColor(Color.BLACK);
        LinearLayout header=stack(a,false);pad(header,9,0);
        TextView back=label(a,"‹",30,WHITE,false);back.setGravity(Gravity.CENTER);
        back.setContentDescription(L10n.t(a,"Back"));tap(back,dialog::dismiss);
        header.addView(back,dp(a,44),dp(a,44));
        header.addView(label(a,"Oldest",15,WHITE,true),size(0,WRAP,1));
        run.progress=new ProgressBar(a,null,android.R.attr.progressBarStyleSmall);
        run.progress.setVisibility(View.GONE);header.addView(run.progress,dp(a,18),dp(a,18));
        TextView scope=label(a,"Loaded",12,MUTED,false);pad(scope,6,0);header.addView(scope);
        run.counter=label(a,"…",12,MUTED,false);header.addView(run.counter);
        page.addView(header,FULL,WRAP);
        GridView grid=new GridView(a);run.grid=grid;grid.setTag("instaura.oldest.grid");
        grid.setNumColumns(3);grid.setHorizontalSpacing(dp(a,2));grid.setVerticalSpacing(dp(a,2));
        page.addView(grid,size(FULL,0,1));
        grid.setOnItemClickListener((p,v,i,id)->{
            if(!run.valid()){dialog.dismiss();return;}
            Object entry=p.getItemAtPosition(i);
            if(entry instanceof Entry)ProfileLibrary.open(a,((Entry)entry).id);
        });
        dialog.setContentView(page);
        Window w=dialog.getWindow();
        if((a.getWindow().getAttributes().flags&WindowManager.LayoutParams.FLAG_SECURE)!=0)
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.BLACK));
        Rect area=new Rect();
        if(source.getGlobalVisibleRect(area) && area.height()>=dp(a,180)){
            // Leave the profile header visible. Back or a tap outside returns to the same offset.
            w.setGravity(Gravity.TOP|Gravity.LEFT);
            WindowManager.LayoutParams lp=w.getAttributes();
            Rect display=new Rect();source.getWindowVisibleDisplayFrame(display);
            lp.x=Math.max(0,area.left-display.left);lp.y=Math.max(0,area.top-display.top);
            w.setAttributes(lp);w.setLayout(area.width(),area.height());dialog.setCanceledOnTouchOutside(true);
        }else {inset(page);w.setLayout(FULL,FULL);}
        page.getViewTreeObserver().addOnWindowFocusChangeListener(focused->{
            if(focused&&run.sheet!=null&&!run.valid())dialog.dismiss();
        });
        dialog.setOnDismissListener(d->run.stop());dialog.show();
        return dialog;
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
            ImageView picture=(ImageView)tile.getChildAt(0);
            picture.setImageBitmap(e.picture);picture.setTag(e);
            if(e.picture==null && e.cover!=null && e.cover.startsWith("https://")){
                View fallback=tile.getChildAt(2);
                String owner=ChatAccounts.active();
                Utils.runOnBackgroundThread(()->{
                    Bitmap thumb=app.hushgram.extension.instagram.download.PictureFetch.fetch(context,e.cover,240);
                    Utils.runOnMainThread(()->{
                        if(thumb!=null && picture.getTag()==e && picture.isAttachedToWindow()
                                && Objects.equals(owner,ChatAccounts.active())){
                            picture.setImageBitmap(thumb);fallback.setVisibility(View.GONE);
                        }
                    });
                });
            }
            String day=ReelsJump.day(context,e.made);
            ((TextView)tile.getChildAt(1)).setText(day);tile.setContentDescription(day);
            tile.getChildAt(2).setVisibility(e.picture==null?View.VISIBLE:View.GONE);
            return tile;
        }
    }
}

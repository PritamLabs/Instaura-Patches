/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.settings;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.text.format.DateUtils;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
import app.hushgram.extension.instagram.download.OnlineVideos;
import app.hushgram.extension.instagram.download.OnlineVideos.Item;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.L10n;
import static app.hushgram.extension.instagram.settings.V2.*;

/** One grid for online downloads and session playback, with a route to the existing tools. */
final class VideoShelf {
    final Activity a;
    final boolean recent;
    final String account;
    final Dialog dialog;
    final LinearLayout body;
    final GridView grid;
    final TextView empty;
    final List<Item> items=new ArrayList<>();
    final Cards cards=new Cards();
    Dialog player;
    int generation;

    VideoShelf(Activity owner,boolean recent,String account,Runnable other){
        a=owner;this.recent=recent;this.account=account;
        dialog=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
        dialog.setOwnerActivity(a);
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        body=stack(a,true);body.setBackgroundColor(Color.BLACK);inset(body);
        LinearLayout bar=stack(a,false);pad(bar,8,6);
        ImageView back=glyph(a,"line/back",WHITE);pad(back,10,10);
        back.setContentDescription(L10n.t(a,"Back"));tap(back,dialog::dismiss);
        bar.addView(back,dp(a,44),dp(a,44));
        bar.addView(label(a,recent?"Recent Watch":"Download History",19,WHITE,true),size(0,WRAP,1));
        ImageView trash=glyph(a,"line/trash",0xffe04e96);pad(trash,10,10);
        trash.setContentDescription(L10n.t(a,"Clear"));tap(trash,this::clear);
        bar.addView(trash,dp(a,44),dp(a,44));body.addView(bar,FULL,WRAP);
        LinearLayout panel=stack(a,true);pad(panel,16,11);panel.setBackground(shape(a,0xff1a191e,18,0x22ffffff));
        LinearLayout.LayoutParams place=size(FULL,WRAP,0);
        place.setMargins(dp(a,12),dp(a,6),dp(a,12),dp(a,14));body.addView(panel,place);
        LinearLayout top=stack(a,false);panel.addView(top,FULL,WRAP);
        String choice=recent?"Remember this session":"Online only";
        top.addView(label(a,choice,16,WHITE,true),size(0,WRAP,1));
        android.widget.Switch sw=control(a,OnlineVideos.enabled(a,recent,account));
        sw.setContentDescription(L10n.t(a,choice));top.addView(sw);
        String detail=recent?"Keep new Reel and video shortcuts in memory. Turning this off or switching accounts clears this list."
                :"Save only a link for new Reels and feed videos. No video is added to your gallery.";
        TextView help=label(a,detail,13,MUTED,false);pad(help,0,6);panel.addView(help,FULL,WRAP);
        sw.setOnClickListener(v->{
            if(!valid()){dialog.dismiss();return;}
            OnlineVideos.enable(a,recent,account,sw.isChecked());
            sw.setChecked(OnlineVideos.enabled(a,recent,account));read();
        });
        tap(top,sw::performClick);
        LinearLayout options=stack(a,false);pad(options,15,2);
        options.addView(label(a,"Videos",15,WHITE,true),size(0,WRAP,1));
        TextView more=label(a,recent?"All activity   ›":"All downloads   ›",14,0xffe5b5ff,true);
        pad(more,6,11);tap(more,()->{if(valid()){dialog.dismiss();other.run();}});
        options.addView(more);body.addView(options,FULL,WRAP);
        FrameLayout content=new FrameLayout(a);
        grid=new GridView(a);grid.setNumColumns(3);grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setHorizontalSpacing(dp(a,3));grid.setVerticalSpacing(dp(a,3));grid.setAdapter(cards);
        grid.setOnItemClickListener((parent,v,index,id)->{if(valid() && index<items.size())play(items.get(index));});
        grid.setOnItemLongClickListener((parent,v,index,id)->{
            if(valid()&&index<items.size())original(items.get(index));return true;
        });
        empty=label(a,"Loading…",15,MUTED,false);empty.setGravity(Gravity.CENTER);pad(empty,24,20);
        content.addView(grid,FULL,FULL);content.addView(empty,FULL,FULL);grid.setEmptyView(empty);
        body.addView(content,size(FULL,0,1));
        dialog.setContentView(body);
        dialog.getWindow().setLayout(FULL,FULL);
        dialog.setOnDismissListener(d->{
            generation++;stopPlayer();grid.setAdapter(null);items.clear();
        });
        body.getViewTreeObserver().addOnWindowFocusChangeListener(focused->{
            if(focused && dialog.isShowing() && !valid())dialog.dismiss();
        });
    }
    boolean valid(){return dialog.isShowing() && editable(a) && OnlineVideos.matches(account);}
    void read(){
        int version=++generation;
        Context context=a.getApplicationContext();
        if(!Utils.runOnBackgroundThread(()->{
            List<Item> fetched=OnlineVideos.items(context,account,recent);
            Utils.runOnMainThread(()->{
                if(version!=generation||!valid())return;
                items.clear();items.addAll(fetched);cards.notifyDataSetChanged();
                boolean on=OnlineVideos.enabled(a,recent,account);
                String message=recent
                        ? (on?"Watch a Reel or a feed video to see it here.":"Turn on session history before watching. Older entries are in All activity.")
                        : (on?"Tap Download on a Reel or video post to add it here.":"Turn on Online only and tap Download on a Reel or a video post.");
                empty.setText(L10n.t(a,message));
            });
        }))empty.setText(L10n.t(a,"Couldn't start that. Try again."));
    }
    void clear(){
        if(!valid())return;
        String title=recent?"Clear watched videos from this session?":"Clear this account’s online links? Existing downloads will stay.";
        new AlertDialog.Builder(a).setMessage(L10n.t(a,title)).setNegativeButton(android.R.string.cancel,null)
                .setPositiveButton(android.R.string.ok,(d,which)->{
                    if(valid()){OnlineVideos.clear(a,account,recent);read();}
                }).show();
    }
    void original(Item row){
        if(!valid()|| !account.equals(row.account) || row.original()==null)return;
        try{
            a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(row.original())).setPackage(a.getPackageName()));
            dialog.dismiss();SettingsEntry.closeForLink(a);
        }catch(ActivityNotFoundException|SecurityException unavailable){note("Couldn't open that one.");}
    }
    void stopPlayer(){if(player!=null){player.dismiss();player=null;}}
    void play(Item row){
        String stream=OnlineVideos.stream(row);
        if(stream==null){original(row);return;}
        stopPlayer();
        Dialog d=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
        d.setOwnerActivity(a);
        d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        LinearLayout layout=stack(a,true);layout.setBackgroundColor(Color.BLACK);inset(layout);
        LinearLayout bar=stack(a,false);pad(bar,14,5);
        TextView close=label(a,"‹   Back",16,WHITE,true);pad(close,5,13);tap(close,d::dismiss);
        bar.addView(close,size(0,WRAP,1));
        TextView launch=label(a,"Open in Instagram",14,0xffe5b5ff,true);pad(launch,5,13);
        tap(launch,()->original(row));bar.addView(launch);layout.addView(bar,FULL,WRAP);
        FrameLayout stage=new FrameLayout(a);
        VideoView video=new VideoView(a);
        stage.addView(video,new FrameLayout.LayoutParams(FULL,FULL,Gravity.CENTER));
        ProgressBar loading=new ProgressBar(a);
        stage.addView(loading,new FrameLayout.LayoutParams(dp(a,50),dp(a,50),Gravity.CENTER));
        layout.addView(stage,size(FULL,0,1));
        MediaController controls=new MediaController(a);
        controls.setAnchorView(video);video.setMediaController(controls);
        d.setContentView(layout);d.getWindow().setLayout(FULL,FULL);
        Runnable fallback=()->{if(player==d && d.isShowing()&&valid()){d.dismiss();original(row);}};
        d.setOnDismissListener(v->{
            video.removeCallbacks(fallback);controls.hide();video.setOnErrorListener(null);
            video.setOnPreparedListener(null);video.stopPlayback();if(player==d)player=null;
        });
        video.setOnErrorListener((mp,what,extra)->{video.post(fallback);return true;});
        video.setOnPreparedListener(mp->{
            video.removeCallbacks(fallback);
            if(player!=d||!valid()||!d.isShowing()){d.dismiss();return;}
            loading.setVisibility(View.GONE);video.start();
        });
        player=d;d.show();video.postDelayed(fallback,12000);
        try{video.setVideoURI(Uri.parse(stream));}catch(RuntimeException unsupported){fallback.run();}
    }
    final class Cards extends BaseAdapter {
        public int getCount(){return items.size();}
        public Item getItem(int i){return items.get(i);}
        public long getItemId(int i){return Long.parseLong(items.get(i).id);}
        @Override public View getView(int i,View convert,ViewGroup parent){
            FrameLayout tile=convert instanceof FrameLayout?(FrameLayout)convert:new FrameLayout(a);
            if(tile.getChildCount()==0){
                ImageView image=new ImageView(a);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                tile.addView(image,FULL,FULL);
                TextView play=label(a,"▶",19,WHITE,true);play.setGravity(Gravity.CENTER);
                play.setBackground(shape(a,0x80000000,28,0x66ffffff));
                tile.addView(play,new FrameLayout.LayoutParams(dp(a,42),dp(a,42),Gravity.CENTER));
                TextView time=label(a,"",12,WHITE,true);pad(time,7,7);time.setBackgroundColor(0x88000000);
                tile.addView(time,new FrameLayout.LayoutParams(FULL,WRAP,Gravity.BOTTOM));
            }
            int width=Math.max(dp(a,86),parent.getWidth()/3);
            tile.setLayoutParams(new AbsListView.LayoutParams(FULL,width*4/3));
            Item row=items.get(i);
            tile.setBackground(shape(a,new int[]{0xff352641,0xff1a3540,0xff302642}[i%3],6,0));
            CharSequence when=DateUtils.getRelativeTimeSpanString(row.when,System.currentTimeMillis(),DateUtils.MINUTE_IN_MILLIS);
            ((TextView)tile.getChildAt(2)).setText(when);
            tile.setContentDescription(L10n.t(a,"Play")+" · "+when);
            ImageView picture=(ImageView)tile.getChildAt(0);picture.setImageDrawable(null);picture.setTag(row);
            Context context=a.getApplicationContext();
            Utils.runOnBackgroundThread(()->{
                Bitmap thumb=OnlineVideos.cover(context,row);
                if(thumb!=null)Utils.runOnMainThread(()->{
                    if(valid()&&picture.getTag()==row)picture.setImageBitmap(thumb);
                });
            });
            return tile;
        }
    }
}

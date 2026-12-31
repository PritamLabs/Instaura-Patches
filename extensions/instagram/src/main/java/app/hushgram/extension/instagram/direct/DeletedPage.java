/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.direct;

import android.app.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.lang.ref.WeakReference;
import java.util.*;
import static app.hushgram.extension.instagram.settings.V2.*;
import app.hushgram.extension.shared.L10n;


/** Deliberately local and off by default. No polling, writing DMs to disk, or inferring deletion from missing rows. */
final class DeletedPage {
    static final String[] TYPES={"All","Text","Image","Video","Audio"};
    static final class Message{
        final String text;final int type;final long when;
        Message(String text,int type,long when){this.text=text;this.type=type;this.when=when;}
    }
    static final class Ledger {
        final LinkedHashMap<String,Message> loaded=new LinkedHashMap<>(),deleted=new LinkedHashMap<>();
        void clear(){loaded.clear();deleted.clear();}
        void observe(List<ChatHistory.Entry> items){
            if(items==null)return;
            for(ChatHistory.Entry item:items){
                if(item==null||item.kind==null||item.id==null||item.id.isEmpty()||item.id.length()>160)continue;
                String type=item.kind.toUpperCase(Locale.ROOT);
                if(type.equals("UNSENT")||type.equals("DELETED")||type.equals("MESSAGE_UNSENT")||type.equals("RECALLED")){
                    Message saved=loaded.remove(item.id);
                    if(saved!=null)keep(deleted,item.id,saved);
                    continue;
                }
                // No ephemeral content, media bytes, URLs or placeholder-only rows.
                int index;
                switch(type){
                    case "TEXT":index=1;break;
                    case "IMAGE":case "PHOTO":index=2;break;
                    case "VIDEO":index=3;break;
                    case "AUDIO":case "VOICE_MEDIA":index=4;break;
                    default:continue;
                }
                String value=index==1?item.text:TYPES[index];
                if(value==null || value.trim().isEmpty() || deleted.containsKey(item.id))continue;
                keep(loaded,item.id,new Message(value.substring(0,Math.min(value.length(),2048)),index,item.millis));
            }
        }
        static void keep(LinkedHashMap<String,Message> map,String key,Message m){
            map.put(key,m);
            if(map.size()>120)map.remove(map.keySet().iterator().next());
        }
    }
    private static final Ledger data=new Ledger();
    private static WeakReference<Dialog> visible=new WeakReference<>(null);
    private static String owner,chat;
    private static boolean enabled;
    static void close(){
        Dialog d=visible.get();visible.clear();
        enabled=false;owner=null;chat=null;data.clear();
        try{ if(d!=null && d.isShowing())d.dismiss(); }
        catch(RuntimeException detached){ /* host closed */ }
    }
    static void open(Activity a,ChatToolkit.Scope s){
        if(!s.valid(a))return;
        if(!s.thread.equals(chat)||!s.account.equals(owner)){close();owner=s.account;chat=s.thread;}
        DeletedPage page=new DeletedPage(a,s);
        visible=new WeakReference<>(page.dialog);page.dialog.show();page.update();
    }
    final Dialog dialog;final Activity a;final ChatToolkit.Scope scope;
    final LinearLayout filters,body;
    final EditText search;
    final FrameLayout results;
    int filter;
    DeletedPage(Activity a,ChatToolkit.Scope scope){
        this.a=a;this.scope=scope;
        dialog=new Dialog(a,android.R.style.Theme_Material_NoActionBar);dialog.setOwnerActivity(a);
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        body=stack(a,true);body.setBackgroundColor(Color.BLACK);inset(body);
        LinearLayout bar=stack(a,false);pad(bar,7,8);
        action(bar,"back","Back",dialog::dismiss);
        bar.addView(label(a,"Deleted Messages",16,WHITE,true),size(0,WRAP,1));
        search=new EditText(a);search.setVisibility(View.GONE);search.setSingleLine();search.setHint(L10n.t(a,"Search"));
        search.setTextColor(WHITE);search.setHintTextColor(MUTED);pad(search,16,9);
        search.addTextChangedListener(new TextWatcher(){
            public void onTextChanged(CharSequence s,int i,int b,int c){}
            public void beforeTextChanged(CharSequence s,int i,int b,int c){}
            public void afterTextChanged(Editable e){render();}
        });
        action(bar,"search","Search",()->{search.setVisibility(search.isShown()?View.GONE:View.VISIBLE);search.setText("");if(search.isShown())search.requestFocus();});
        action(bar,"gear","Settings",this::settings);
        action(bar,"trash","Clear",()->{
            String prompt="Clear this chat's local session history?";
            new AlertDialog.Builder(a).setMessage(L10n.t(a,prompt)).setNegativeButton(android.R.string.cancel,null)
                    .setPositiveButton(android.R.string.ok,(d,n)->{if(scope.valid(a)){data.clear();render();}}).show();
        });
        if(a.getResources().getDisplayMetrics().widthPixels>=dp(a,360))action(bar,"world","Language",()->languages(a));
        body.addView(bar,FULL,WRAP);body.addView(search,FULL,WRAP);
        filters=stack(a,false);pad(filters,10,5);
        results=new FrameLayout(a);
        for(int i=0;i<TYPES.length;i++){
            final int type=i;TextView chip=label(a,TYPES[i],12,WHITE,true);chip.setGravity(Gravity.CENTER);
            tap(chip,()->{filter=type;render();});
            LinearLayout.LayoutParams l=size(0,dp(a,34),1);l.setMargins(dp(a,3),0,dp(a,3),0);filters.addView(chip,l);
        }
        body.addView(filters,FULL,WRAP);body.addView(results,size(FULL,0,1));dialog.setContentView(body);
        dialog.getWindow().setLayout(FULL,FULL);
        dialog.setOnDismissListener(d->results.removeAllViews());
        render();
    }
    void action(LinearLayout bar,String symbol,String title,Runnable task){
        ImageView icon=glyph(a,"line/"+symbol,title.equals("Clear")?0xffdd4989:WHITE);
        pad(icon,7,9);icon.setContentDescription(L10n.t(a,title));tap(icon,task);bar.addView(icon,dp(a,36),dp(a,44));
    }
    void settings(){
        if(!scope.valid(a))return;
        String title="Deleted Messages",info="When enabled, opening this page compares loaded messages in this chat with earlier snapshots. Only explicit deletion markers count. Text and media types stay in memory until you leave the chat. No media files are copied.";
        String action=enabled?"Turn off and clear":"Enable for this chat session";
        new AlertDialog.Builder(a).setTitle(L10n.t(a,title)).setMessage(L10n.t(a,info)).setNegativeButton(android.R.string.cancel,null)
                .setPositiveButton(L10n.t(a,action),(d,i)->{
                    if(!scope.valid(a))return;
                    enabled=!enabled;data.clear();update();
                }).show();
    }
    void update(){
        if(!scope.valid(a)){dialog.dismiss();return;}
        if(enabled){
            View root=MarkReadButton.activeRoot();View list=root==null?null:ChatPager.ListSource.find(root);
            if(list!=null)data.observe(new ChatPager.ListSource(list).entries());
            else note("No loaded message list available");
        }
        render();
    }
    void render(){
        for(int i=0;i<filters.getChildCount();i++){
            View v=filters.getChildAt(i);v.setSelected(filter==i);
            GradientDrawable b=shape(a,0xff171719,18,0xff35353b);
            if(i==filter){b.setColors(new int[]{0xffbf337c,0xff743abb});b.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);}
            v.setBackground(b);
        }
        results.removeAllViews();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
        LinearLayout items=stack(a,true);
        if(scope!=null && scope.valid(a))for(Message m:data.deleted.values()){
            if(filter!=0 && filter!=m.type || !m.text.toLowerCase(Locale.ROOT).contains(q))continue;
            TextView row=label(a,"",15,WHITE,false);row.setText(m.text);row.setBackground(shape(a,0xff202025,16,0));pad(row,14,12);
            items.addView(row,0,size(FULL,WRAP,0));items.addView(new Space(a),0,size(FULL,dp(a,8),0));
        }
        if(items.getChildCount()>0){ScrollView list=new ScrollView(a);pad(list,12,4);list.addView(items,FULL,WRAP);results.addView(list,FULL,FULL);return;}
        LinearLayout empty=stack(a,true);empty.setGravity(Gravity.CENTER);pad(empty,20,14);
        ImageView mark=glyph(a,"line/bubble",0xffc33e85);pad(mark,20,20);
        mark.setBackground(shape(a,0xff1f1f23,26,0xff414146));
        empty.addView(mark,dp(a,74),dp(a,74));gap(empty,20);
        TextView heading=label(a,q.isEmpty()?"No Deleted Messages":"No results",16,WHITE,true);
        heading.setGravity(Gravity.CENTER);empty.addView(heading,FULL,WRAP);gap(empty,7);
        TextView msg=label(a,enabled?"Only confirmed deletions from this session appear here.":"Session history is off. Tap settings to enable it.",13,MUTED,false);
        msg.setGravity(Gravity.CENTER);empty.addView(msg);
        results.addView(empty,FULL,FULL);
    }
}

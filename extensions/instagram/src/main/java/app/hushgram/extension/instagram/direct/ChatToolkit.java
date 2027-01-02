/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.direct;

import android.app.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.lang.ref.WeakReference;
import app.hushgram.extension.instagram.settings.V2;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.instagram.download.TextGrab;
import app.hushgram.extension.shared.L10n;
import static app.hushgram.extension.instagram.settings.V2.*;

/** Long press on the per-thread eye. The normal tap remains the three Seen choices. */
final class ChatToolkit {
    private static WeakReference<Dialog> panel=new WeakReference<>(null);
    private ChatToolkit(){}
    static boolean enabled(){return V2.option("chat_tools",true);}
    static boolean hold(View v){
        if(!enabled())return false;
        if(!open(v))note("Open a supported chat again to use its tools");
        return true;
    }
    static void fallback(View root){
        if(root==null||!enabled()||ChatLocks.currentAccount()==null||ChatLocks.current()==null)return;
        View target=ChatPager.pressTarget(root);
        // In 460 the composer can use a fixed-size row. Give the chat a visible history
        // button even without Jump or Export, using the existing fit/overflow handling.
        if(root.isShown() && root.findViewWithTag(STAR)==null && !ThreadSeen.choosesPerChat()
                && !MessagesLock.chatLocked() && !MessagesLock.messagesLocked())ChatPager.placeButton(root);
        if(target!=null&&(target.isClickable()||target==ChatPager.nearest(root,ChatPager.NAME_AREA))&&!ChatPager.hasLongPress(target))target.setOnLongClickListener(ChatToolkit::hold);
    }
    static final String STAR="instaura.chat.toolkit";
    /** Share a flexible, horizontal composer only. Never cover the text field, camera or Send. */
    static void offer(View gallery,View sticker,View voice){
        if(!enabled())return;
        View anchor=sticker!=null?sticker:gallery!=null?gallery:voice;
        if(anchor==null)return;
        anchor.post(()->{
            try{
                if(!anchor.isAttachedToWindow()||!enabled())return;
                View child=anchor;
                for(int depth=0;depth<3 && child.getParent() instanceof ViewGroup;depth++){
                    ViewGroup parent=(ViewGroup)child.getParent();
                    if(parent instanceof LinearLayout && ((LinearLayout)parent).getOrientation()==LinearLayout.HORIZONTAL
                            && parent.getWidth()>=dp(parent.getContext(),250)){
                        if(insert((LinearLayout)parent,child)||parent.findViewWithTag(STAR)!=null)return;
                    }
                    child=parent;
                }
            }catch(RuntimeException unsupported){/* Long press on the eye still works. */}
        });
    }
    static boolean insert(LinearLayout row,View before){
        if(row.findViewWithTag(STAR)!=null || row.indexOfChild(before)<0)return false;
        int side=dp(row.getContext(),38);boolean flexible=false;
        for(int i=0;i<row.getChildCount();i++){
            View sibling=row.getChildAt(i);
            if(sibling.getLayoutParams() instanceof LinearLayout.LayoutParams
                    && ((LinearLayout.LayoutParams)sibling.getLayoutParams()).weight>0 && sibling.getWidth()>=side*4)flexible=true;
        }
        if(!flexible)return false;
        Activity a=TextGrab.ownerOf(before,null);
        if(a==null)return false;
        Symbol star=new Symbol(a,6);star.setTag(STAR);
        String title="Chat Toolkit";star.setContentDescription(L10n.t(a,title));
        star.setTooltipText(L10n.t(a,title));star.setFocusable(true);star.setClickable(true);
        star.setOnClickListener(ChatToolkit::hold);
        star.setOnLongClickListener(v->{
            Scope s=new Scope(v);
            if(!s.valid(a))return false;
            DeletedPage.open(a,s);return true;
        });
        LinearLayout.LayoutParams space=size(side,side,0);space.gravity=Gravity.CENTER_VERTICAL;
        row.addView(star,row.indexOfChild(before),space);
        return true;
    }

    static void close(){
        Dialog d=panel.get();panel.clear();
        try{ if(d!=null&&d.isShowing())d.dismiss(); }
        catch(RuntimeException detached){ /* host already removed the view */ }
        finally{ DeletedPage.close(); }
    }
    static final class Scope {
        final String account,thread;
        final WeakReference<View> anchor;
        Scope(View button){
            account=ChatLocks.currentAccount();thread=ChatLocks.current();
            View root=MarkReadButton.activeRoot();
            if(root==null)root=ChatPager.currentRoot();
            anchor=new WeakReference<>(root!=null && root.isShown() && root.getRootView()==button.getRootView()?root:button);
        }
        boolean valid(Activity a){
            View button=anchor.get();
            return V2.alive(a) && button!=null && button.isShown() && button.isAttachedToWindow()
                    && account!=null && !account.isEmpty() && thread!=null && !thread.isEmpty()
                    && account.equals(ChatLocks.currentAccount()) && thread.equals(ChatLocks.current())
                    && (ChatAccounts.active()==null || account.equals(ChatAccounts.active()))
                    && !MessagesLock.chatLocked() && !MessagesLock.messagesLocked() && enabled();
        }
    }
    static boolean open(View v){
        try {
            Activity a=TextGrab.ownerOf(v,null);Scope scope=new Scope(v);
            if(!scope.valid(a))return false;
            Dialog prior=panel.get();if(prior!=null && prior.isShowing())return true;
            Dialog d=make(a,scope);d.show();panel=new WeakReference<>(d);
            animate(d.getWindow().getDecorView(),12);return true;
        }catch(RuntimeException failed){return false;}
    }
    static Dialog make(Activity a,Scope s){
        LinearLayout list=stack(a,true);pad(list,14,10);
        list.setBackground(shape(a,0xf718181a,22,0x37ffffff));
        ScrollView scroll=new ScrollView(a);scroll.addView(list,FULL,WRAP);
        int width=Math.min(dp(a,210),a.getResources().getDisplayMetrics().widthPixels-dp(a,24));
        Dialog d=V2.panel(a,scroll,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,width,48,true);
        d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        TextView title=label(a,"Chat Toolkit",12,MUTED,true);
        list.addView(title,FULL,dp(a,26));line(list,0);
        String[] titles={"Mark as Read","Deleted Messages","Send Audio","Video to Audio",
                s!=null && HiddenChats.listed(s.account,s.thread)?"Unhide this chat":"Hide this chat","Always Mark as Read"};
        for(int i=0;i<titles.length;i++){
            final int id=i;
            if(i==4)line(list,0);
            LinearLayout row=stack(a,false);row.setMinimumHeight(dp(a,48));pad(row,1,6);
            row.addView(new Symbol(a,i),dp(a,22),dp(a,22));
            TextView words=label(a,titles[i],15,WHITE,false);pad(words,9,0);row.addView(words,size(0,WRAP,1));
            boolean sends=s!=null && ThreadSeen.choiceOf(s.account,s.thread)==SeenChoices.Choice.SEND;
            if(i==5){
                Switch control=control(a,sends);control.setClickable(false);control.setFocusable(false);
                control.setScaleX(.8f);control.setScaleY(.8f);row.addView(control);
            }
            tap(row,()->{
                if(s==null || !s.valid(a)){d.dismiss();return;}
                d.dismiss();
                if(id==0){
                    if(MarkReadButton.heldHere())MarkReadButton.markOnce();
                    else note("No pending read receipt in this chat");
                }else if(id==1) DeletedPage.open(a,s);
                else if(id==2||id==3) AudioPicker.pick(a,id==3);
                else if(id==4 && editable(a)){
                    if(!Settings.DOUBLE_TAP_HIDDEN_CHATS.get()){
                        String info="Enable double tap on Messages to reopen hidden chats before hiding this one.";
                        new AlertDialog.Builder(a).setMessage(L10n.t(a,info)).setNegativeButton(android.R.string.cancel,null)
                                .setPositiveButton(android.R.string.ok,(box,b)->{
                                    if(s.valid(a)&&editable(a)&&Settings.DOUBLE_TAP_HIDDEN_CHATS.save(true))hide(a,s);
                                }).show();
                    }else hide(a,s);
                }else if(id==5 && editable(a)){
                    if(!ThreadSeen.choosesPerChat()){
                        note("Turn on Choose Seen in each chat first");return;
                    }
                    SeenChoiceButton.pick(s.account,s.thread,sends?SeenChoices.Choice.SWITCH:SeenChoices.Choice.SEND);
                }
            });list.addView(row,FULL,WRAP);
        }
        return d;
    }
    static void hide(Activity a,Scope s){
        if(!s.valid(a))return;
        String title=ChatPager.nameIn(s.anchor.get());
        if(title==null || title.isEmpty()){note("Open this chat again");return;}
        HiddenChatsMenu.toggleHidden(s.account,s.thread,title);
    }
    static final class Symbol extends View{
        final int kind;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Symbol(Activity a,int k){super(a);kind=k;p.setColor(WHITE);p.setStrokeWidth(1.65f);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);}
        @Override protected void onDraw(Canvas c){
            c.scale(getWidth()/24f,getHeight()/24f);
            switch(kind){
                case 0:case 5:
                    Path eye=new Path();eye.moveTo(2,12);eye.cubicTo(7,3,17,3,22,12);eye.cubicTo(17,21,7,21,2,12);
                    c.drawPath(eye,p);c.drawCircle(12,12,3,p);break;
                case 1:c.drawRoundRect(5,6,19,21,3,3,p);c.drawLine(3,6,21,6,p);c.drawRoundRect(9,3,15,6,1,1,p);break;
                case 2:c.drawRoundRect(9,2,15,14,3,3,p);c.drawArc(5,5,19,18,0,180,false,p);c.drawLine(12,18,12,22,p);c.drawLine(9,22,15,22,p);break;
                case 3:for(int i=0;i<4;i++){int h=i==2?9:i==1?6:3;c.drawLine(5+i*5,12-h,5+i*5,12+h,p);}break;
                case 4:c.drawRoundRect(5,10,19,21,2,2,p);c.drawArc(8,3,16,16,180,180,false,p);break;
                case 6:
                    p.setStrokeWidth(1.3f);
                    Path star=new Path();
                    for(int i=0;i<10;i++){
                        double theta=-Math.PI/2+i*Math.PI/5;float radius=i%2==0?6.4f:3.3f;
                        float x=14+(float)Math.cos(theta)*radius, y=10+(float)Math.sin(theta)*radius;
                        if(i==0)star.moveTo(x,y);else star.lineTo(x,y);
                    }
                    star.close();c.drawPath(star,p);
                    for(int i=0;i<3;i++)c.drawLine(4+i*2,13+i*3,6+i*2,12+i*3,p);
                    break;
                default:break;
            }
        }
    }
}

/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.settings;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.view.*;
import app.hushgram.extension.instagram.misc.GlassTabBar;
import app.hushgram.extension.shared.Utils;
import java.io.OutputStream;
import java.util.concurrent.atomic.AtomicBoolean;

/** Only samples a visible Reel playback surface after a deliberate gesture. No whole-window screenshots. */
public final class ReelAction {
    private static final AtomicBoolean saving=new AtomicBoolean();
    private ReelAction(){}
    public static boolean consume(){
        try{
            if(!V2.active())return false;
            int mode=V2.prefs(Utils.getContext()).getInt("double",0);
            if(mode==0)return false;
            if(mode==1)return true;
            Utils.runOnMainThread(()->{
                Activity a=GlassTabBar.activityInFront();
                if(a==null)a=Utils.getActivity();
                if(!V2.alive(a)||!a.hasWindowFocus())return;
                if(mode==3){if(!QualityPicker.show(a))V2.note("Playback quality unavailable");return;}
                if(mode!=2 || !saving.compareAndSet(false,true))return;
                try{capture(a);}catch(RuntimeException | OutOfMemoryError failed){finish(false);}
            });
            return true;
        }catch(RuntimeException unavailable){return false;}
    }
    private static void capture(Activity a){
        if(Build.VERSION.SDK_INT<29 || (a.getWindow().getAttributes().flags&WindowManager.LayoutParams.FLAG_SECURE)!=0){
            finish(false);return;
        }
        View root=a.getWindow().getDecorView();
        Rect window=new Rect();root.getGlobalVisibleRect(window);
        View video=surface(root,window,0,new int[]{1400});
        if(video==null){finish(false);return;}
        float ratio=Math.min(1f,Math.min(1920f/video.getHeight(),1080f/video.getWidth()));
        int width=Math.max(1,Math.round(video.getWidth()*ratio)),height=Math.max(1,Math.round(video.getHeight()*ratio));
        if(video instanceof TextureView)write(a.getApplicationContext(),((TextureView)video).getBitmap(width,height));
        else {
            Bitmap frame=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
            Context app=a.getApplicationContext();
            PixelCopy.request((SurfaceView)video,frame,result->{
                if(result==PixelCopy.SUCCESS)write(app,frame);
                else{frame.recycle();finish(false);}
            },new Handler(Looper.getMainLooper()));
        }
    }
    static View surface(View v,Rect window,int depth,int[] budget){
        if(depth>50 || --budget[0]<0 || !v.isShown() || v.getAlpha()<.5f)return null;
        if((v instanceof TextureView && ((TextureView)v).isAvailable()) || v instanceof SurfaceView){
            Rect r=new Rect();
            if(v.getGlobalVisibleRect(r) && r.contains(window.centerX(),window.centerY()) &&
                    r.width()>=window.width()*.5f && r.height()>=window.height()*.33f)return v;
        }
        if(v instanceof ViewGroup){
            ViewGroup group=(ViewGroup)v;
            for(int i=group.getChildCount()-1;i>=0 && budget[0]>0;i--){
                View child=surface(group.getChildAt(i),window,depth+1,budget);
                if(child!=null)return child;
            }
        }
        return null;
    }
    private static void write(Context app, Bitmap frame){
        if(frame==null){finish(false);return;}
        if(!Utils.runOnBackgroundThread(()->{
            ContentResolver r=app.getContentResolver();Uri uri=null;boolean saved=false;
            try{
                ContentValues v=new ContentValues();v.put(MediaStore.Images.Media.DISPLAY_NAME,"Instaura-"+System.currentTimeMillis()+".png");
                v.put(MediaStore.Images.Media.MIME_TYPE,"image/png");v.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/Instaura");
                v.put(MediaStore.Images.Media.IS_PENDING,1);
                uri=r.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);
                if(uri==null)return;
                try(OutputStream out=r.openOutputStream(uri)){if(out==null||!frame.compress(Bitmap.CompressFormat.PNG,100,out))return;}
                v.clear();v.put(MediaStore.Images.Media.IS_PENDING,0);saved=r.update(uri,v,null,null)==1;
            }catch(Exception unsupported){/* owner-only pending entry removed below */}
            finally{
                if(!saved && uri!=null)try{r.delete(uri,null,null);}catch(Exception ignored){}
                frame.recycle();finish(saved);
            }
        })){frame.recycle();finish(false);}
    }
    private static void finish(boolean saved){
        saving.set(false);Utils.runOnMainThread(()->V2.note(saved?"Frame saved to Pictures/Instaura":"Frame unavailable on this video"));
    }
}

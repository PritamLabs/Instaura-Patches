/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.direct;

import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.instagram.settings.V2;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

/** Uses Android's document grant. The user reviews the recipient in the native share composer. */
@SuppressWarnings("deprecation")
public final class AudioPicker extends Fragment {
    private static final String TAG="instaura.audio.picker";
    private static final AtomicBoolean busy=new AtomicBoolean();
    public AudioPicker(){}
    static void pick(Activity a,boolean video){
        if(!V2.alive(a) || a.getFragmentManager().isStateSaved() || a.getFragmentManager().findFragmentByTag(TAG)!=null)return;
        if(video&&Build.VERSION.SDK_INT<29){V2.note("Video to Audio requires Android 10 or newer");return;}
        AudioPicker picker=new AudioPicker();Bundle args=new Bundle();args.putBoolean("video",video);picker.setArguments(args);
        a.getFragmentManager().beginTransaction().add(picker,TAG).commitNow();
    }
    @Override public void onActivityCreated(Bundle state){
        super.onActivityCreated(state);if(state!=null)return;
        boolean video=getArguments().getBoolean("video");
        try{
            Intent choose=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE);
            choose.setType(video?"video/*":"audio/*");startActivityForResult(choose,46);
        }catch(RuntimeException unavailable){removeSelf();V2.note("File picker unavailable");}
    }
    void removeSelf(){if(isAdded())getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();}
    @Override public void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        Activity a=getActivity();boolean video=getArguments().getBoolean("video");removeSelf();
        if(code!=46||result!=Activity.RESULT_OK||data==null || !V2.alive(a))return;
        Uri uri=data.getData();if(uri==null || !"content".equals(uri.getScheme()))return;
        try{
            String type=a.getContentResolver().getType(uri);
            if(type==null || !type.startsWith(video?"video/":"audio/")){V2.note("Choose a supported file");return;}
            if(!video){share(a,uri,type);return;}
            if(!busy.compareAndSet(false,true)){V2.note("Audio export already running");return;}
            Context app=a.getApplicationContext();
            if(!Utils.runOnBackgroundThread(()->{
                boolean done=false;
                try{done=extract(app,uri);}catch(Exception unavailable){/* remove pending item below */}
                finally{busy.set(false);}
                String status=done?"Saved to Music/Instaura":"No compatible audio track found";
                Utils.runOnMainThread(()->V2.note(status));
            })){busy.set(false);V2.note("Couldn't start that. Try again.");}
            else V2.note("Saving audio to Music/Instaura");
        }catch(RuntimeException failed){V2.note("Couldn't start that. Try again.");}
    }
    static void share(Activity a,Uri uri,String type){
        Intent send=new Intent(Intent.ACTION_SEND).setPackage(a.getPackageName()).setType(type)
                .putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        send.setClipData(ClipData.newUri(a.getContentResolver(),"Audio",uri));
        if(send.resolveActivity(a.getPackageManager())==null){V2.note("Instagram cannot share this audio format");return;}
        a.startActivity(send);
    }
    static boolean extract(Context app,Uri uri) throws Exception{
        MediaExtractor extractor=new MediaExtractor();Uri output=null;
        ContentResolver r=app.getContentResolver();boolean success=false;
        try{
            extractor.setDataSource(app,uri,null);int track=-1;MediaFormat format=null;
            for(int i=0;i<extractor.getTrackCount();i++){
                MediaFormat f=extractor.getTrackFormat(i);
                if(MediaFormat.MIMETYPE_AUDIO_AAC.equals(f.getString(MediaFormat.KEY_MIME))){track=i;format=f;break;}
            }
            if(track<0)return false;
            extractor.selectTrack(track);
            ContentValues v=new ContentValues();v.put(MediaStore.Audio.Media.DISPLAY_NAME,"Instaura-"+System.currentTimeMillis()+".m4a");
            v.put(MediaStore.Audio.Media.MIME_TYPE,"audio/mp4");v.put(MediaStore.Audio.Media.RELATIVE_PATH,"Music/Instaura");v.put(MediaStore.Audio.Media.IS_PENDING,1);
            output=r.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,v);if(output==null)return false;
            try(ParcelFileDescriptor file=r.openFileDescriptor(output,"rw")){
                if(file==null)return false;
                MediaMuxer mux=new MediaMuxer(file.getFileDescriptor(),MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                try{
                    int dest=mux.addTrack(format);mux.start();
                    ByteBuffer buf=ByteBuffer.allocateDirect(512*1024);MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
                    long first=extractor.getSampleTime(),prev=-1,bytes=0;
                    while(extractor.getSampleTrackIndex()>=0){
                        if(Thread.currentThread().isInterrupted()||extractor.getSampleSize()>buf.capacity()
                                ||(extractor.getSampleFlags()&MediaExtractor.SAMPLE_FLAG_ENCRYPTED)!=0)return false;
                        buf.clear();int size=extractor.readSampleData(buf,0);if(size<=0)return false;
                        long at=extractor.getSampleTime()-first;bytes+=size;
                        if(at<=prev||bytes>512L*1024*1024)return false;
                        info.set(0,size,at,MediaCodec.BUFFER_FLAG_KEY_FRAME);
                        mux.writeSampleData(dest,buf,info);prev=at;
                        if(!extractor.advance())break;
                    }
                    if(prev<0)return false;
                    mux.stop();
                }finally{mux.release();}
            }
            v.clear();v.put(MediaStore.Audio.Media.IS_PENDING,0);success=r.update(output,v,null,null)==1;
            return success;
        }finally{
            try{extractor.release();}finally{if(!success&&output!=null)r.delete(output,null,null);}
        }
    }
}

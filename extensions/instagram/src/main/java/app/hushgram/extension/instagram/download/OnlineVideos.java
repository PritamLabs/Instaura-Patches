/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.download;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.SystemClock;
import app.hushgram.extension.instagram.settings.V2;
import java.util.*;

/**
 * A bookmark is not a MediaStore save. Only the numeric post ID, time and type survive
 * process death. Signed sources never go into a preference, file, log or external intent.
 * Recent video sessions are memory-only and never share the older, device-wide watch log.
 */
public final class OnlineVideos {
    private OnlineVideos(){}
    private static final String FILE="instaura_video_links";
    private static final int LIMIT=250;
    private static final long FRESH=10*60*1000L;
    private static final Map<String,Item> watched=new LinkedHashMap<>();
    private static final Map<String,Source> sources=new LinkedHashMap<>();
    private static String current;
    private static volatile Boolean anyRecent;

    /** Leave unconfigured feed binders on a cheap fast path. Always recheck the active account. */
    static boolean recording(){
        if(Boolean.FALSE.equals(anyRecent) || !V2.active())return false;
        try{
            Context c=app.hushgram.extension.shared.Utils.getContext();
            if(c==null)return false;
            if(anyRecent==null)synchronized(OnlineVideos.class){
                if(anyRecent==null){
                    boolean configured=false;
                    for(Map.Entry<String,?> entry:store(c).getAll().entrySet())
                        if(entry.getKey().startsWith("recent:")&&Boolean.TRUE.equals(entry.getValue())){configured=true;break;}
                    anyRecent=configured;
                }
            }
            return Boolean.TRUE.equals(anyRecent)&&enabled(c,true,account());
        }catch(RuntimeException unavailable){return false;}
    }

    public static final class Item {
        public final String id;
        public final boolean reel;
        public final long when;
        public final String account;
        public final DownloadHistory.LibraryItem local;
        Item(String account,String id,boolean reel,long when,DownloadHistory.LibraryItem local){
            this.account=account;this.id=id;this.reel=reel;this.when=when;this.local=local;
        }
        public String original(){
            return ExternalDownload.linkOfId(id,reel);
        }
    }
    private static final class Source{
        final String cover,stream;
        final long created=SystemClock.elapsedRealtime();
        Source(String image,String address){
            cover=allowed(image);stream=allowed(address);
        }
    }
    static String allowed(String url){
        return url!=null && url.length()<=8192 && MediaUrlPolicy.shapeRefusal(url)==null ? url:null;
    }
    static String numeric(String id){
        if(id==null||id.length()>42||!id.matches("[0-9]{1,19}(_[0-9]{1,20})?"))return null;
        long pk=ExternalDownload.pk(id);
        return pk>0?Long.toString(pk):null;
    }
    public static String account(){
        String name=DownloadHistory.owner();
        return DownloadHistory.UNKNOWN_ACCOUNT.equals(name)?null:name;
    }
    public static boolean matches(String owner){
        return owner!=null&&owner.equals(account());
    }
    private static SharedPreferences store(Context c){
        return c.getApplicationContext().getSharedPreferences(FILE,Context.MODE_PRIVATE);
    }
    private static String key(boolean recent,String account){return (recent?"recent:":"save:")+account;}
    public static boolean enabled(Context c,boolean recent,String account){
        return account!=null && store(c).getBoolean(key(recent,account),false);
    }
    public static synchronized void enable(Context c,boolean recent,String account,boolean on){
        if(!matches(account))return;
        store(c).edit().putBoolean(key(recent,account),on).apply();
        if(recent)anyRecent=on?Boolean.TRUE:null;
        if(recent&&!on){watched.clear();sources.clear();}
    }
    private static void scope(String account){
        if(!Objects.equals(account,current)){
            sources.clear();watched.clear();current=account;
        }
    }
    public static synchronized void switched(){
        current=null;anyRecent=null;sources.clear();watched.clear();
    }
    private static <T> void keep(Map<String,T> map,String id,T value){
        map.remove(id);map.put(id,value);
        if(map.size()>LIMIT)map.remove(map.keySet().iterator().next());
    }
    // Called before the normal download dispatcher can create a job or hand off to a downloader.
    static boolean intercept(Context c,Object post,Object shown,boolean reel){
        if(!V2.active()||post==null)return false;
        String account=account();
        if(!enabled(c,false,account))return false;
        try{
            String id=numeric(InstagramMedia.mediaId(post));
            if(id==null || !matches(account)){V2.note("No original video link available");return true;}
            if(remember(c,account,id,reel,false,ViewingHistory.picture(shown),ExternalPlayer.address(shown))){
                V2.note("Saved a link to Download History");
            }else V2.note("Couldn't save the video link");
        }catch(RuntimeException unavailable){V2.note("Couldn't save the video link");}
        return true;
    }
    // True means this video is handled in RAM. Do not also feed it to the older disk history.
    static boolean recent(Context c,Object media,boolean reel){
        if(c==null || media==null || !recording())return false;
        String account=account();
        if(!enabled(c,true,account))return false;
        try{
            if(!reel && !Integer.valueOf(2).equals(InstagramMedia.mediaType(media)))return false;
            String id=numeric(InstagramMedia.mediaId(media));
            if(id!=null){
                synchronized(OnlineVideos.class){
                    Item previous=watched.get(id);
                    if(previous!=null && account.equals(previous.account) && System.currentTimeMillis()-previous.when<30000L)return true;
                }
                remember(c,account,id,reel,true,ViewingHistory.picture(media),ExternalPlayer.address(media));
            }
        }catch(RuntimeException unsupported){/* don't fall through to a file */}
        return true;
    }
    static synchronized boolean remember(Context c,String owner,String raw,boolean reel,boolean recent,String cover,String stream){
        String id=numeric(raw);
        if(id==null||!matches(owner)||!enabled(c,recent,owner))return false;
        scope(owner);
        long time=System.currentTimeMillis();
        Item row=new Item(owner,id,reel,time,null);
        if(recent)keep(watched,id,row);
        else {
            SharedPreferences p=store(c);String prefix=owner+"/";
            SharedPreferences.Editor edit=p.edit();
            int count=0;long oldest=Long.MAX_VALUE;String remove=null;
            for(Map.Entry<String,?> pair:p.getAll().entrySet()){
                if(!pair.getKey().startsWith(prefix)||!(pair.getValue() instanceof Long))continue;
                count++;long stamp=Math.abs((Long)pair.getValue());
                if(stamp<oldest){oldest=stamp;remove=pair.getKey();}
            }
            if(count>=LIMIT&&remove!=null&&!p.contains(prefix+id))edit.remove(remove);
            edit.putLong(prefix+id,reel?time:-time).apply();
        }
        keep(sources,id,new Source(cover,stream));
        return true;
    }
    public static List<Item> items(Context c,String owner,boolean recent){
        if(!matches(owner))return Collections.emptyList();
        Map<String,Item> unique=new LinkedHashMap<>();
        synchronized(OnlineVideos.class){
            scope(owner);
            if(recent)unique.putAll(watched);
            else{
                String prefix=owner+"/";
                for(Map.Entry<String,?> pair:store(c).getAll().entrySet()){
                    if(!pair.getKey().startsWith(prefix)||!(pair.getValue() instanceof Long))continue;
                    String id=numeric(pair.getKey().substring(prefix.length()));
                    long value=(Long)pair.getValue();
                    if(id!=null && value!=0)unique.put(id,new Item(owner,id,value>0,Math.abs(value),null));
                }
            }
        }
        if(!recent && owner.equals(DownloadHistory.libraryOwner())){
            for(DownloadHistory.LibraryItem old:DownloadHistory.library(c,owner,2)){
                String id=numeric(old.mediaId());
                if(id!=null && !unique.containsKey(id))unique.put(id,new Item(owner,id,false,old.savedAt,old));
            }
        }
        List<Item> result=new ArrayList<>(unique.values());
        result.sort((a,b)->Long.compare(b.when,a.when));
        return matches(owner)?result:Collections.emptyList();
    }
    public static synchronized void clear(Context c,String owner,boolean recent){
        if(!matches(owner))return;
        scope(owner);sources.clear();
        if(recent){watched.clear();return;}
        SharedPreferences p=store(c);SharedPreferences.Editor edit=p.edit();
        for(String name:p.getAll().keySet())if(name.startsWith(owner+"/"))edit.remove(name);
        edit.apply();
    }
    static synchronized void clearAllLinks(Context c){
        SharedPreferences p=store(c);SharedPreferences.Editor edit=p.edit();
        for(String name:p.getAll().keySet())if(name.contains("/"))edit.remove(name);
        edit.apply();sources.clear();
    }
    static synchronized void clearRecent(){watched.clear();sources.clear();}
    private static synchronized Source fresh(Item item){
        if(!matches(item.account)||!item.account.equals(current))return null;
        Source s=sources.get(item.id);
        if(s==null||SystemClock.elapsedRealtime()-s.created>FRESH)return null;
        return s;
    }
    public static String stream(Item item){
        Source s=fresh(item);return s==null?null:s.stream;
    }
    public static Bitmap cover(Context c,Item row){
        Source s=fresh(row);
        if(s!=null && s.cover!=null){
            Bitmap thumb=PictureFetch.fetch(c,s.cover,320);
            if(thumb!=null && matches(row.account))return thumb;
        }
        return row.local==null?null:DownloadHistory.thumbnail(c,row.account,row.local);
    }
}

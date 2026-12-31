/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.reels;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.widget.EditText;
import java.util.*;
import app.hushgram.extension.instagram.direct.ChatAccounts;
import app.hushgram.extension.instagram.download.ExternalDownload;
import app.hushgram.extension.instagram.download.InstagramMedia;
import app.hushgram.extension.instagram.settings.V2;
import app.hushgram.extension.shared.L10n;
import app.hushgram.extension.shared.Utils;

/** Explicitly enabled, account-local shortcuts to the most recently viewed Reel by creator. */
public final class ProfileLibrary {
    static final int MAX=80;
    private static final String FILE="instaura_creator_choices";
    private static SharedPreferences store(Context c){return c.getSharedPreferences(FILE,Context.MODE_PRIVATE);}
    static String user(String input){
        if(input==null)return null;
        String name=input.trim().toLowerCase(Locale.ROOT);
        if(name.startsWith("@"))name=name.substring(1);
        if(name.isEmpty()||name.length()>30)return null;
        for(int i=0;i<name.length();i++){
            char ch=name.charAt(i);
            if(!(ch=='.'||ch=='_'||(ch>='0'&&ch<='9')||(ch>='a'&&ch<='z')))return null;
        }
        return name;
    }
    static String scope(){
        String account=ChatAccounts.active();
        return account==null || account.isEmpty()?null:account+"/";
    }
    public static synchronized void seen(Object media){
        try{
            if(media==null||!V2.option("continue",false))return;
            String s=scope(); if(s==null)return;
            String name=user(InstagramMedia.username(InstagramMedia.owner(media)));
            String id=InstagramMedia.mediaId(media);
            if(name==null || id==null || id.length()>64 || ExternalDownload.linkOfId(id,true)==null)return;
            SharedPreferences p=store(Utils.getContext());String base=s+"last/",key=base+name;
            if(p.getBoolean(s+"omit/"+name,false))return;
            String last=p.getString(key,"");
            if(last.endsWith("|"+id))return;
            SharedPreferences.Editor edit=p.edit();
            if(last.isEmpty()){
                String oldest=null;int count=0;long when=Long.MAX_VALUE;
                for(Map.Entry<String,?> entry:p.getAll().entrySet())if(entry.getKey().startsWith(base)){
                    count++;long stamp=time(entry.getValue());
                    if(stamp<when){oldest=entry.getKey();when=stamp;}
                }
                if(count>=MAX && oldest!=null)edit.remove(oldest);
            }
            edit.putString(key,System.currentTimeMillis()+"|"+id).apply();
        }catch(RuntimeException ignored){/* Missing optional media bridge. */}
    }
    static long time(Object entry){
        try{String v=String.valueOf(entry);return Long.parseLong(v.substring(0,v.indexOf('|')));}
        catch(RuntimeException bad){return 0;}
    }
    public static synchronized void clear(Context c){
        SharedPreferences p=store(c);SharedPreferences.Editor e=p.edit();
        for(String k:p.getAll().keySet())if(k.contains("/last/"))e.remove(k);
        e.apply();
    }
    /** Return one rule snapshot per feed page. Never read another signed-in account's rules. */
    static Map<String,List<String>> rules(){
        if(!V2.option("creator_filter",false))return Collections.emptyMap();
        String s=scope();if(s==null)return Collections.emptyMap();
        SharedPreferences p=store(Utils.getContext());
        Map<String,List<String>> out=new HashMap<>();
        for(String name:p.getStringSet(s+"rules",Collections.emptySet()))
            out.put(name,CaptionWordReels.words(p.getString(s+"words/"+name,"")));
        return out;
    }
    static boolean matches(Map<String,List<String>> rules,String author,String caption){
        if(rules.isEmpty()||caption==null)return false;
        List<String> words=rules.get(user(author)); if(words==null)return false;
        String lower=caption.toLowerCase(Locale.ROOT);
        for(String word:words)if(lower.contains(word))return true;
        return false;
    }
    static boolean valid(Activity a,String s){return V2.editable(a)&&s!=null&&s.equals(scope());}
    public static void manage(Activity a){
        String s=scope();
        if(!valid(a,s)){V2.note("Open a signed-in profile first");return;}
        SharedPreferences p=store(a);Map<String,?> all=p.getAll();
        Set<String> unique=new LinkedHashSet<>(p.getStringSet(s+"rules",Collections.emptySet()));
        String base=s+"last/";
        for(String k:all.keySet()){
            if(k.startsWith(base))unique.add(k.substring(base.length()));
            if(k.startsWith(s+"omit/"))unique.add(k.substring((s+"omit/").length()));
        }
        List<String> names=new ArrayList<>(unique);
        Collections.sort(names,(x,y)->Long.compare(time(all.get(base+y)),time(all.get(base+x))));
        List<String> labels=new ArrayList<>();labels.add("+  "+L10n.t(a,"Add a username"));labels.add(L10n.t(a,"Clear remembered positions"));
        for(String name:names)labels.add("@"+name+(all.containsKey(base+name)?"    ▶":""));
        String title="Profile preferences";
        new AlertDialog.Builder(a).setTitle(L10n.t(a,title)).setItems(labels.toArray(new String[0]),(d,i)->select(a,s,names,i)).show();
    }
    static void select(Activity a,String s,List<String> names,int i){
        SharedPreferences p=store(a);String base=s+"last/";
        if(!valid(a,s))return;
        if(i==0){ask(a,L10n.t(a,"Username"),"",text->{
            String name=user(text);if(name!=null&&valid(a,s))editor(a,s,name);else V2.note("Invalid username");});
        }else if(i==1){
            String question="Clear saved Reel shortcuts?";
            new AlertDialog.Builder(a).setMessage(L10n.t(a,question)).setNegativeButton(android.R.string.cancel,null)
                .setPositiveButton(android.R.string.ok,(dialog,b)->{
                    if(!valid(a,s))return;
                    SharedPreferences.Editor edit=p.edit();
                    for(String key:p.getAll().keySet())if(key.startsWith(base))edit.remove(key);
                    edit.apply();
                }).show();
        }else editor(a,s,names.get(i-2));
    }
    static void ask(Activity a,String title,String value,java.util.function.Consumer<String> save){
        EditText field=new EditText(a);field.setText(value);
        new AlertDialog.Builder(a).setView(field).setTitle(L10n.t(a,title)).setNegativeButton(android.R.string.cancel,null)
                .setPositiveButton(android.R.string.ok,(d,i)->save.accept(field.getText().toString().trim())).show();
    }
    static void editor(Activity a,String s,String name){
        SharedPreferences p=store(a);String key=s+"last/"+name,skip=s+"omit/"+name,words=s+"words/"+name;
        boolean omit=p.getBoolean(skip,false);
        List<String> list=new ArrayList<>();String filter="Filter words for this profile";
        String resume=omit?"Allow resume":"Never remember this profile";
        list.add(L10n.t(a,filter));list.add(L10n.t(a,resume));
        String play="Continue Watching";
        if(p.contains(key))list.add(L10n.t(a,play));
        new AlertDialog.Builder(a).setTitle("@"+name).setItems(list.toArray(new String[0]),(d,i)->edit(a,s,name,i)).show();
    }
    static void edit(Activity a,String s,String name,int i){
        SharedPreferences p=store(a);String key=s+"last/"+name,skip=s+"omit/"+name,words=s+"words/"+name;
        boolean omit=p.getBoolean(skip,false);
        if(!valid(a,s))return;
        if(i==0)ask(a,"One phrase per line · empty to reset",p.getString(words,""),input->{
            if(!valid(a,s)||input.length()>2048)return;
            Set<String> set=new HashSet<>(p.getStringSet(s+"rules",Collections.emptySet()));
            if(input.isEmpty())set.remove(name);else set.add(name);
            if(set.size()>MAX){V2.note("Profile limit reached");return;}
            p.edit().putStringSet(s+"rules",set).putString(words,input).apply();
            V2.prefs(a).edit().putBoolean("creator_filter",true).apply();
        });
        if(i==1){
            if(omit)p.edit().remove(skip).apply();else p.edit().putBoolean(skip,true).remove(key).apply();
        }
        if(i==2){
            String value=p.getString(key,"");open(a,value.substring(value.indexOf('|')+1));
        }
    }
    static void open(Activity a,String id){
        String url=ExternalDownload.linkOfId(id,true);
        if(url!=null&&V2.alive(a))try{
            a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)).setPackage(a.getPackageName()));return;
        }catch(RuntimeException unsupported){/* no arbitrary browser fallback */}
        V2.note("Couldn't open this Reel");
    }
}

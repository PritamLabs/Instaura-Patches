/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.reels;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import app.hushgram.extension.instagram.download.InstagramMedia;
import app.hushgram.extension.instagram.download.ViewingHistory;

/**
 * The Reels tab in 460.0.0.45.74 / 386614099. Read the same grid models as its adapter,
 * and use only the next-page runnable already registered on this exact RecyclerView.
 * The host owns cursors, availability, data access and throttling. No scroll, request
 * construction, cursor mutation or registration of a synthetic listener.
 */
final class ProfilePage460 {
    private final Object tab,grid,adapter,fetcher;
    private final Function<Object,String> type;
    private String name(Object obj){return obj==null?"":type.apply(obj);}

    private static Object field(Object instance,String name) throws ReflectiveOperationException {
        if(instance==null)throw new NoSuchFieldException();
        for(Class<?> c=instance.getClass();c!=null&&c!=Object.class;c=c.getSuperclass()){
            Field f;
            try{f=c.getDeclaredField(name);}catch(NoSuchFieldException absent){continue;}
            if(Modifier.isStatic(f.getModifiers()))throw new NoSuchFieldException();
            f.setAccessible(true);
            return f.get(instance);
        }
        throw new NoSuchFieldException();
    }
    private static boolean ready(Object state,String name) throws ReflectiveOperationException {
        Method getter=state.getClass().getDeclaredMethod(name);
        if(getter.getReturnType()!=boolean.class||Modifier.isStatic(getter.getModifiers()))return false;
        getter.setAccessible(true);
        return Boolean.TRUE.equals(getter.invoke(state));
    }
    static ProfilePage460 attach(Activity a,Object tab,ViewGroup view){
        try{
            if(tab==null||!"X.091H".equals(tab.getClass().getName()))return null;
            PackageInfo info=a.getPackageManager().getPackageInfo(a.getPackageName(),0);
            if(Build.VERSION.SDK_INT<28||info.getLongVersionCode()!=386614099L||!"460.0.0.45.74".equals(info.versionName))return null;
            ProfilePage460 page=new ProfilePage460(tab,view,o->o.getClass().getName());
            return page.bound()?page:null;
        }catch(ReflectiveOperationException|android.content.pm.PackageManager.NameNotFoundException|RuntimeException unavailable){
            return null;
        }
    }
    ProfilePage460(Object tab,Object grid,Function<Object,String> type) throws ReflectiveOperationException {
        this.tab=tab;this.grid=grid;this.type=type;
        adapter=field(tab,"A08");fetcher=field(tab,"A09");
    }
    boolean bound(){
        try{
            return "X.091H".equals(name(tab)) && field(tab,"A01")==grid
                && "X.09DC".equals(name(adapter)) && field(tab,"A08")==adapter
                && "X.099t".equals(name(fetcher)) && field(tab,"A09")==fetcher
                && field(adapter,"A0H")!=null && field(grid,"A0G")==field(adapter,"A0H");
        }catch(ReflectiveOperationException|RuntimeException changed){return false;}
    }
    /** Snapshot the list on the UI thread. Read covers off the UI thread. */
    List<?> rows(){
        if(!bound())return Collections.emptyList();
        try{
            Object rows=field(adapter,"A0U");
            if(rows instanceof List && ((List<?>)rows).size()<=OldestGrid.MAX_ROWS)
                return new ArrayList<>((List<?>)rows);
        }catch(ReflectiveOperationException|RuntimeException changed){/* fallback to visible tiles */}
        return Collections.emptyList();
    }
    List<ProfileRows.Item> extract(List<?> rows){
        List<ProfileRows.Item> result=new ArrayList<>();
        for(Object row:rows){
            if(!"X.09M6".equals(name(row)))continue;
            try{
                Object clip=field(row,"A03");
                if(!"X.05e1".equals(name(clip)))continue;
                Object cached=field(row,"A05");
                String id=cached instanceof String?(String)cached:null;
                String cover=null;
                try{
                    Object media=field(clip,"A0h");
                    if("X.06xt".equals(name(media))){
                        String actual=InstagramMedia.mediaId(media);
                        if(OldestGrid.number(actual)>0){id=actual;cover=ViewingHistory.picture(media);}
                    }
                }catch(ReflectiveOperationException|RuntimeException unsupported){/* use the row's own ID */}
                if(OldestGrid.number(id)>0)result.add(new ProfileRows.Item(id,cover));
            }catch(ReflectiveOperationException|RuntimeException unsupported){/* skip unknown row */}
        }
        return result;
    }
    enum Next { REQUESTED, WAITING, END, UNAVAILABLE }
    Next next(){
        if(!bound())return Next.UNAVAILABLE;
        try{
            Object state=field(fetcher,"A07");
            if(!"X.0AVL".equals(name(state)))return Next.UNAVAILABLE;
            if(!ready(state,"A09"))return ready(state,"A08")?Next.WAITING:Next.END;
            Object installed=field(grid,"A0R");
            if(!(installed instanceof List))return Next.UNAVAILABLE;
            Runnable action=null;
            for(Object listener:(List<?>)installed){
                if(!"X.0ASd".equals(name(listener)))continue;
                Object target=field(listener,"A08");
                if(!"X.0CUd".equals(name(target)) || !Integer.valueOf(1).equals(field(target,"$t"))
                        || field(target,"A00")!=tab)continue;
                Object task=field(listener,"A0C");
                if(action!=null||!(task instanceof Runnable)||!"X.0ASe".equals(name(task))
                        ||field(task,"A00")!=listener)return Next.UNAVAILABLE;
                action=(Runnable)task;
            }
            if(action==null||!bound())return Next.UNAVAILABLE;
            // The same callback the grid posts near its end. Called on the main thread only.
            action.run();
            return Next.REQUESTED;
        }catch(ReflectiveOperationException|RuntimeException unavailable){return Next.UNAVAILABLE;}
    }
}

/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.direct;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;

import app.hushgram.extension.instagram.download.InstagramMedia;

/**
 * Reader used only by the unlocked, opted-in chat while it stays open. In build 386614099
 * tombstone_reason is separate from item_type. A placeholder alone says nothing about why
 * the content changed. Never retain hidden, disappearing, expiring or unrecognised rows.
 */
final class SessionReader460 implements ChatHistory.Reader {
    private final Class<?> root;
    private final Field hidden,disappearing,expires,lifetime,duration,reason;
    private final Field attachment;

    SessionReader460(Class<?> owner,Class<?> item) throws ReflectiveOperationException {
        root=owner;
        hidden=field(owner,"A1P",boolean.class);
        disappearing=field(owner,"A1R",boolean.class);
        expires=field(owner,"A0d",Long.class);
        lifetime=field(owner,"A0c",Long.class);
        duration=field(owner,"A0b",Long.class);
        reason=field(owner,"A1A",String.class);
        Field media=null;
        if(item!=null && owner.isAssignableFrom(item)){
            Field value=item.getDeclaredField("A0V");
            if("X.06xt".equals(value.getType().getName())&&!Modifier.isStatic(value.getModifiers())){
                value.setAccessible(true);media=value;
            }
        }
        attachment=media;
    }
    private static Field field(Class<?> owner,String name,Class<?> type)throws ReflectiveOperationException{
        Field value=owner.getDeclaredField(name);
        if(value.getType()!=type || Modifier.isStatic(value.getModifiers()))throw new NoSuchFieldException();
        value.setAccessible(true);
        return value;
    }
    static SessionReader460 create(ClassLoader loader){
        try{
            Class<?> base=Class.forName("X.08Wf",false,loader);
            Class<?> item=Class.forName("X.02Gy",false,loader);
            if(!base.isAssignableFrom(item) || base.getDeclaredField("A0t").getType()!=String.class
                    || !"X.02He".equals(base.getDeclaredField("A0W").getType().getName()))return null;
            return new SessionReader460(base,item);
        }catch(ReflectiveOperationException|LinkageError|RuntimeException unsupported){return null;}
    }
    static boolean explicit(String value){
        if(value==null)return false;
        switch(value.trim().toUpperCase(Locale.ROOT)){
            case "UNSENT":case "UNSEND":case "DELETED":case "RECALLED":
            case "MESSAGE_UNSENT":case "MESSAGE_DELETED":case "MESSAGE_RECALLED":return true;
            default:return false;
        }
    }
    private static boolean timed(Object value){return value!=null && ((Long)value)>0;}
    String classify(Object item,String kind){
        try{
            if(!root.isInstance(item) || disappearing.getBoolean(item)
                    || timed(expires.get(item))||timed(lifetime.get(item))||timed(duration.get(item)))return null;
            String why=(String)reason.get(item);
            // A deletion marker only promotes text already observed in this session for this exact ID.
            if(explicit(why))return "DELETED";
            if(hidden.getBoolean(item) || (why!=null && !why.trim().isEmpty()))return null;
            if("MEDIA".equals(kind) && attachment!=null && attachment.getDeclaringClass().isInstance(item)){
                Object model=attachment.get(item);
                if(model==null)return null;
                Integer type=InstagramMedia.mediaType(model);
                if(Integer.valueOf(1).equals(type))return "IMAGE";
                if(Integer.valueOf(2).equals(type))return "VIDEO";
                return null;
            }
            return kind;
        }catch(ReflectiveOperationException|RuntimeException unsupported){return null;}
    }
    @Override public boolean isMessage(Object candidate){return root.isInstance(candidate)&&ChatMessages.isMessage(candidate);}
    @Override public String id(Object message){return ChatMessages.id(message);}
    @Override public String sender(Object message){return null;}
    @Override public String text(Object message){
        return "TEXT".equals(kind(message))?ChatMessages.text(message):null;
    }
    @Override public String time(Object message){return ChatMessages.time(message);}
    @Override public String kind(Object message){return classify(message,ChatMessages.kind(message));}
    @Override public boolean sentByViewer(Object message){return false;}
}

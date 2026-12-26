package app.hushgram.extension.instagram.cosmetics;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import java.lang.ref.WeakReference;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.instagram.settings.SettingsStatus;
import app.hushgram.extension.shared.Utils;

/** Draws only in the identified messages list, without replacing its original background permanently. */
public final class CharacterChatBackground extends Drawable {
    public final Drawable under;
    private final WeakReference<View> owner;
    private final int key;
    public CharacterChatBackground(View view,Drawable under,int key){this.under=under;this.key=key;owner=new WeakReference<>(view);}
    public static int selected(){
        if(Build.VERSION.SDK_INT<33||!Utils.settingsReady()||!SettingsStatus.glassChat())return 0;
        int wall=Settings.COSMETIC_WALLPAPER.get().key;
        if(wall!=0)return wall;
        CharacterStyle s=Settings.COSMETIC_SYNC.get()?Settings.COSMETIC_REELS.get():Settings.COSMETIC_CHAT.get();
        return s==CharacterStyle.OFF?0:s.sourceId*4+2;
    }
    public boolean matches(int wanted){return key==wanted;}
    @Override public void draw(Canvas c){
        Rect b=getBounds();
        if(under!=null){under.setBounds(b);under.draw(c);}
        View v=owner.get();
        if(v==null||!CosmeticMotion.visible(v)||selected()!=key||Build.VERSION.SDK_INT<33||!c.isHardwareAccelerated())return;
        boolean moving=CosmeticMotion.motionAllowed(v);
        boolean ok=CharacterSceneGpu.chat(c,key,b.left,b.top,b.width(),b.height(),moving?CosmeticMotion.seconds():0f,CosmeticMotion.dark(v));
        if(ok){if(moving)CosmeticMotion.request(v,66);}
        else if(!CharacterSceneGpu.failed(key))CosmeticMotion.request(v,250);
    }
    @Override public boolean getPadding(Rect padding){return under!=null&&under.getPadding(padding);}
    @Override public int getMinimumWidth(){return under==null?0:under.getMinimumWidth();}
    @Override public int getMinimumHeight(){return under==null?0:under.getMinimumHeight();}
    @Override public boolean isStateful(){return under!=null&&under.isStateful();}
    @Override protected boolean onStateChange(int[] state){return under!=null&&under.setState(state);}
    @Override protected boolean onLevelChange(int level){return under!=null&&under.setLevel(level);}
    @Override public void setAlpha(int alpha){if(under!=null)under.setAlpha(alpha);}
    @Override public void setColorFilter(ColorFilter filter){if(under!=null)under.setColorFilter(filter);}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}

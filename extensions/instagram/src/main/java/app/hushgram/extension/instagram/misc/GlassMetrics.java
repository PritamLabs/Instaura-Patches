/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.misc;

import android.content.Context;
import android.content.SharedPreferences;
import app.hushgram.extension.instagram.settings.V2;

/** Width is relative to the available window. Keep the native minimum slot width and padding. */
public final class GlassMetrics {
    private GlassMetrics(){}
    private static volatile int chosen=-1;
    private static int owner;

    public static int margin(int width,float density,int percent) {
        int base=GlassTabBar.outerPx(width,density);
        return Math.max(0,Math.min(300,Math.round(width*(100-percent)/(2f*Math.max(base,1)))));
    }
    private static void load(Context c){
        if(chosen!=-1)return;
        SharedPreferences local=V2.prefs(c);
        owner=local.getInt("width_owner",-1);
        chosen=local.getInt("preview_width",0);
    }
    public static void select(Context c,int margin,int value){
        V2.prefs(c).edit().putInt("preview_width",value).putInt("width_owner",margin).apply();
        owner=margin;chosen=value;
    }
    static int outer(Context c,int width,float density,int margin){
        try{
            load(c);
            if(chosen>=55 && chosen<=100 && owner==margin)
                return Math.round(width*(100-chosen)/200f);
        }catch(RuntimeException unavailable){ /* use the regular side margin */ }
        return GlassTabBar.outerPx(width,density,margin);
    }
    public static int percent(Context c,int margin){
        android.util.DisplayMetrics metrics=c.getResources().getDisplayMetrics();
        int w=Math.max(1,metrics.widthPixels);
        int side=outer(c,w,metrics.density,margin);
        return Math.min(100,Math.max(55,Math.round(100f*(w-2*side)/w)));
    }
}

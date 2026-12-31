/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.misc;
/** Maps the visual width editor to the same margin scale as the native tab bar. */
public final class GlassMetrics {
    private GlassMetrics(){}
    public static int margin(int width,float density,int percent) {
        int base=GlassTabBar.outerPx(width,density);
        return Math.max(0,Math.min(300,Math.round(width*(100-percent)/(2f*Math.max(base,1)))));
    }
}

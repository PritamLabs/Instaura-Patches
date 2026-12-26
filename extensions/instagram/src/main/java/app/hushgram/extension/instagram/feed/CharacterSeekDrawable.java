package app.hushgram.extension.instagram.feed;

import app.hushgram.extension.instagram.cosmetics.CosmeticMotion;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;
import android.widget.SeekBar;
import androidx.annotation.NonNull;
import java.lang.ref.WeakReference;
import app.hushgram.extension.instagram.cosmetics.CharacterStyle;
import app.hushgram.extension.instagram.cosmetics.SeekBarArt;
import app.hushgram.extension.instagram.cosmetics.ReelColor;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.Utils;

/** Uses the actual InstaEclipse renderer with the existing SeekBar's level and pressed state. */
final class CharacterSeekDrawable extends SeekShapeDrawable {
    final CharacterStyle character;
    private final WeakReference<SeekBar> owner;
    private final SeekBarArt art;
    private final float density;
    private final boolean reel;
    private final ReelColor colours;
    private boolean failed;
    private final Rect visible = new Rect();

    CharacterSeekDrawable(SeekBar bar, CharacterStyle character, SeekShape fallback, boolean flush,
                          float density, int played, int rest, boolean reel) {
        super(fallback, flush, density, played, rest);
        this.character = character;
        this.owner = new WeakReference<>(bar);
        this.art = new SeekBarArt(character.sourceId);
        this.density = density;
        this.reel = reel;
        this.colours = reel ? new ReelColor() : null;
    }

    private float unit(Rect bounds) { return Math.min(density * .75f, bounds.width() / 80f); }
    private float middle(Rect bounds, float unit) { return flush ? bounds.bottom - Math.min(bounds.height()/2f, 6f * unit) : bounds.exactCenterY(); }
    @Override int[] spill() {
        Rect bounds = getBounds();
        float u = unit(bounds), y = middle(bounds, u);
        return new int[] {(int)Math.ceil(Math.max(0, bounds.top - y + 36f*u)),
                (int)Math.ceil(Math.max(0, y + 17f*u - bounds.bottom))};
    }
    @Override public void draw(@NonNull Canvas canvas) {
        SeekBar bar = owner.get();
        Rect bounds = getBounds();
        if (failed || bar == null || !Utils.settingsReady() || !bar.isShown() || bar.getAlpha()<=0 || bar.getWindowVisibility()!=View.VISIBLE || !bar.getGlobalVisibleRect(visible) || bounds.isEmpty()) {
            super.draw(canvas); return;
        }
        boolean motion=CosmeticMotion.motionAllowed(bar);
        long now = SystemClock.uptimeMillis();
        int save = canvas.save();
        boolean rendered = false;
        try {
            float u = unit(bounds);
            if (u > 0 && bar.getWidth() > 0 && bar.getMax() > 0) {
                if (colours != null) art.tint(motion && Settings.COSMETIC_MATCH_REEL_COLOURS.get() ? colours.of(bar) : null);
                rendered = art.draw(canvas, bounds.left, bounds.right, middle(bounds,u),
                        Math.max(0f, Math.min(1f, getLevel()/10000f)), bar.isPressed(), u, now);
            }
        } catch (RuntimeException | LinkageError error) { failed = true; }
        finally { canvas.restoreToCount(save); }
        if (!rendered) super.draw(canvas);
        // No runnable or animator retains the view. Request only a visible frame from Android.
        if (!failed && motion && art.canAnimate(canvas) && bar.getMax()>0 && bar.getWidth()>0)
            CosmeticMotion.request(bar,rendered?33:100);
    }
}

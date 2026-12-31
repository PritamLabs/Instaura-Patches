/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.settings;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.preference.Preference;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.InputStream;

import app.hushgram.extension.instagram.misc.AppIcon;
import app.hushgram.extension.instagram.misc.AppIconChoice;
import app.hushgram.extension.instagram.misc.HeaderPicture;
import app.hushgram.extension.instagram.misc.HeaderText;
import app.hushgram.extension.shared.L10n;
import app.hushgram.extension.shared.Logger;
import app.hushgram.extension.shared.Utils;

/**
 * The top of the home page (#455, in every look since #970): HushGram's icon at the start, and
 * beside it its name in plain bold over the version line, over the risk notice and Search. Nothing
 * on it can be tapped.
 *
 * <p>The icon and the name can be your own (#872): Instagram's icon or a picture you pick in place
 * of HushGram's, and a name you type in place of HushGram, which the bar over the page shows too.
 * The version line stays. A picture that's gone or won't decode shows HushGram's icon, and a blank
 * name shows HushGram.
 */
final class SettingsHeader extends Preference {
    /** Vector twilight panorama. Geometry is cached per header size, with no timer or network assets. */
    static final class Panorama extends Drawable {
        final boolean light;
        private final float dp;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF panel = new RectF();
        private final Path frame = new Path(), far = new Path(), near = new Path(), trees = new Path();
        private Shader sky, glow, moon, shade;
        private float x, y, r;
        private int opacity = 255;
        private static final float[] STARS = {
                .59f,.22f, .68f,.45f, .72f,.18f, .78f,.32f, .81f,.12f, .91f,.21f,
                .94f,.41f, .96f,.19f, .63f,.56f, .52f,.12f, .74f,.55f, .66f,.24f
        };

        Panorama(float dp, boolean light) {
            this.dp = dp;
            this.light = light;
        }

        @Override protected void onBoundsChange(Rect bounds) {
            float w = bounds.width(), h = bounds.height();
            if (w <= 0 || h <= 0) return;
            panel.set(12 * dp, 3 * dp, w - 12 * dp, h - dp);
            frame.reset();
            frame.addRoundRect(panel, 18 * dp, 18 * dp, Path.Direction.CW);
            x = w * .84f;
            y = h * .43f;
            r = Math.min(h * .22f, w * .051f);
            sky = new LinearGradient(0, 0, 0, h, light
                    ? new int[]{0xffc5c4ff,0xffedc9ff,0xffffddc9}
                    : new int[]{0xff26205a,0xff8057bd,0xffffa7bc}, null, Shader.TileMode.CLAMP);
            if(V2.option("header_sky",false)){
                android.content.SharedPreferences local=V2.prefs(Utils.getContext());
                sky=new LinearGradient(0,0,0,h,local.getInt("sky1",0xffffb763),local.getInt("sky2",0xffa03490),Shader.TileMode.CLAMP);
            }
            glow = new RadialGradient(x, y, r * 2.6f, 0xbffff3d3, 0x00ffacc6, Shader.TileMode.CLAMP);
            moon = new LinearGradient(x,y-r,x,y+r,0xfffffff8,0xffffc7bb,Shader.TileMode.CLAMP);
            int base = light ? 0xfff2ebff : 0xff201834;
            shade = new LinearGradient(0, 0, w, 0, new int[]{base, base, base & 0x00ffffff},
                    new float[]{0,.43f,.81f}, Shader.TileMode.CLAMP);
            ridge(far, w, h, new float[]{.38f,.9f,.56f,.59f,.61f,.65f,.695f,.37f,.72f,.46f,
                    .75f,.43f,.825f,.71f,.92f,.39f,1,.64f});
            ridge(near, w, h, new float[]{.35f,.94f,.56f,.69f,.62f,.74f,.69f,.61f,
                    .79f,.88f,.85f,.78f,.93f,.59f,1,.71f});
            trees.reset();
            for (int i = 0; i < 38; i++) {
                float t = .59f + i * .0102f;
                float foot = h * (.96f - Math.max(0,t-.81f)*1.32f);
                float size = h * (.06f + (i * 17 % 13) * .009f + (i == 33 ? .18f : 0));
                float cx = w*t;
                for (int j = 0; j < 3; j++) {
                    float top = foot - size + j * size * .22f;
                    float width = size * (.11f + j * .042f);
                    trees.moveTo(cx,top);
                    trees.lineTo(cx-width,top + size*.53f);
                    trees.lineTo(cx+width,top + size*.53f);
                    trees.close();
                }
                trees.addRect(cx-size*.03f,foot-size*.2f,cx+size*.03f,h,Path.Direction.CW);
            }
        }

        private static void ridge(Path path, float w, float h, float[] points) {
            path.reset();
            path.moveTo(0,h);
            for (int i=0;i<points.length;i+=2) path.lineTo(w*points[i],h*points[i+1]);
            path.lineTo(w,h);
            path.close();
        }

        @Override public void draw(Canvas canvas) {
            if (sky == null || panel.isEmpty()) return;
            int saved = canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            float w = getBounds().width(), h = getBounds().height();
            if (getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) canvas.scale(-1,1,w/2,h/2);
            canvas.clipPath(frame);
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(sky);
            paint.setAlpha(opacity);
            canvas.drawRect(panel,paint);
            paint.setShader(glow);
            canvas.drawCircle(x,y,r*2.6f,paint);
            paint.setShader(moon);
            canvas.drawCircle(x,y,r,paint);
            paint.setShader(null);
            paint.setColor(Color.WHITE);
            paint.setAlpha(opacity);
            for (int i=0;i<STARS.length;i+=2) {
                float sx = w*STARS[i], sy = h*STARS[i+1];
                canvas.drawCircle(sx,sy,dp*(i%3==0 ? 1 : .55f),paint);
                if (i == 4 || i == 10) {
                    paint.setStrokeWidth(.65f*dp);
                    canvas.drawLine(sx-2*dp,sy,sx+2*dp,sy,paint);
                    canvas.drawLine(sx,sy-3*dp,sx,sy+3*dp,paint);
                }
            }
            paint.setColor(light ? 0xffb69adc : 0xff614591);
            paint.setAlpha(opacity);
            canvas.drawPath(far,paint);
            paint.setColor(light ? 0xff9878bc : 0xff372564);
            paint.setAlpha(opacity);
            canvas.drawPath(near,paint);
            paint.setColor(light ? 0xff785baa : 0xff201633);
            paint.setAlpha(opacity);
            canvas.drawPath(trees,paint);
            paint.setShader(shade);
            canvas.drawRect(panel,paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.6f*dp);
            paint.setColor(light ? 0x443f235c : 0x55e5b5ff);
            canvas.drawPath(frame,paint);
            canvas.restoreToCount(saved);
        }

        @Override public void setAlpha(int alpha) { opacity = alpha; invalidateSelf(); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    static void decorate(View view, ScreenColors colors) {
        Drawable prior = view.getBackground();
        if (!(prior instanceof Panorama) || ((Panorama) prior).light != colors.light) {
            view.setBackground(new Panorama(view.getResources().getDisplayMetrics().density, colors.light));
        }
    }

    static final String KEY = "hushgram_settings_header";
    /** Tags of its parts, for the tests. */
    static final String ICON = "hushgram-header-icon";
    static final String NAME = "hushgram-header-name";
    static final String VERSION = "hushgram-header-version";

    /** What the header shows when no name of your own is saved. */
    static final String DEFAULT_NAME = "Instaura";

    /** The most characters a name of your own takes. The header ends a longer one in an ellipsis. */
    static final int MAX_NAME = 24;

    /** The picture's copy, in Instagram's files folder, and the most pixels it keeps each way. */
    static final String PICTURE_FILE = "hushgram-settings-logo.png";
    static final int PICTURE_SIZE = 256;

    /** What sits beside the name. */
    public enum Logo {
        /** HushGram's own icon, as it has always been. */
        HUSHGRAM,
        /** Instagram's own launcher icon. */
        INSTAGRAM,
        /** A picture picked in settings, kept as {@link #PICTURE_FILE}. */
        PICTURE
    }

    /** The picture last read, with the file's time and size when it was read. */
    private static final class Read {
        final long modified;
        final long length;
        final Bitmap picture;

        Read(long modified, long length, Bitmap picture) {
            this.modified = modified;
            this.length = length;
            this.picture = picture;
        }
    }

    @Nullable
    private static volatile Read last;

    SettingsHeader(Context context) {
        super(context);
        setKey(KEY);
        // What it shows, for anything that reads rows by their titles.
        setTitle(L10n.t("Instaura"));
        setPersistent(false);
        setSelectable(false);
    }

    /** The logo's size, and the room between it and the name. */
    static final int LOGO_DP = 44;
    static final int LOGO_GAP_DP = 12;

    /**
     * How far the row keeps from either side: the cards' text edge below it, or Instagram's 16 in
     * its look, where the rows reach the screen's edges.
     */
    static int sideDp(ScreenColors colors) {
        return colors.flat ? ScreenColors.FLAT_SIDE_DP : ScreenColors.CARD_SIDE_DP + 14;
    }

    /**
     * One compact row (#970): the logo at the start, centred on the name and the version line beside
     * it. The column it replaced, the logo centred over the name, took about 183 dp over the notice.
     */
    @Override
    protected View onCreateView(ViewGroup parent) {
        Context context = getContext();
        float density = context.getResources().getDisplayMetrics().density;
        ScreenColors colors = ScreenColors.current();
        LinearLayout row = new LinearLayout(context);
        decorate(row, colors);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int side = Math.round(sideDp(colors) * density);
        row.setPaddingRelative(side, Math.round(12 * density), side, Math.round(8 * density));

        ImageView icon = new ImageView(context);
        icon.setTag(ICON);
        icon.setImageDrawable(logo(context, colors));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        // The name beside it says the same.
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int size = Math.round(LOGO_DP * density);
        LinearLayout.LayoutParams iconSpace = new LinearLayout.LayoutParams(size, size);
        iconSpace.setMarginEnd(Math.round(LOGO_GAP_DP * density));
        row.addView(icon, iconSpace);

        LinearLayout text = new LinearLayout(context);
        text.setOrientation(LinearLayout.VERTICAL);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView name = new TextView(context);
        name.setTag(NAME);
        name.setText(name());
        // Plain bold in the title colour, as the redesign has it (#970), on one line: a long name of
        // your own ends in an ellipsis rather than pushing the page down.
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        name.setTextColor(colors.title);
        name.setMaxLines(1);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        name.setAccessibilityHeading(true);
        text.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView version = new TextView(context);
        version.setTag(VERSION);
        version.setText(L10n.f("Version %1$s for Instagram %2$s",
                L10n.isolate(Utils.getPatchesReleaseVersion()), L10n.isolate(Utils.getAppVersionName())));
        // Two lines at most at the usual sizes, and never cut short: larger text wraps it further.
        version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        version.setTextColor(colors.light ? 0xff443456 : 0xffe4d5fb);
        version.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        text.addView(version, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    /**
     * Sets the logo and the name again each time the list draws this row. After a change the list
     * draws it into the view it drew before, without onCreateView, so a name or logo set only there
     * stayed as it was until the page opened again.
     */
    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        Context context = getContext();
        View icon = view.findViewWithTag(ICON);
        if (icon instanceof ImageView) ((ImageView) icon).setImageDrawable(logo(context, ScreenColors.current()));
        ScreenColors colors = ScreenColors.current();
        decorate(view, colors);
        View name = view.findViewWithTag(NAME);
        if (name instanceof TextView) {
            ((TextView) name).setText(name());
            ((TextView) name).setTextColor(colors.title);
        }
        // A look flipped since: the list draws this row into the view it drew before.
        View version = view.findViewWithTag(VERSION);
        if (version instanceof TextView) ((TextView) version).setTextColor(colors.light ? 0xff443456 : 0xffe4d5fb);
        int side = Math.round(sideDp(colors) * context.getResources().getDisplayMetrics().density);
        view.setPaddingRelative(side, view.getPaddingTop(), side, view.getPaddingBottom());
    }

    /** Draws the header again with the name and logo saved now. */
    void refresh() {
        notifyChanged();
    }

    /**
     * HushGram's own launcher icon when this build has the app icon patch, or the patched mark the
     * status card wears.
     */
    static Drawable icon(Context context, ScreenColors colors) {
        Drawable own = AppIcon.preview(context, AppIconChoice.HUSHGRAM);
        return own != null ? own : SettingsIcons.icon(context, SettingsIcons.PATCHED, colors.heading);
    }

    /** The name the header and the bar show: the one saved, cleaned, or HushGram when that's blank. */
    static String name() {
        String own = cleanName(Settings.SETTINGS_HEADER_NAME.savedValue());
        return own.isEmpty() || "HushGram".equalsIgnoreCase(own) ? DEFAULT_NAME : own;
    }

    /**
     * [typed] as the header shows it: one line, spaces run together and trimmed, invisible
     * characters dropped, at most {@link #MAX_NAME} characters. Blank stays blank.
     */
    static String cleanName(@Nullable String typed) {
        String line = HeaderText.clean(typed);
        if (line.codePointCount(0, line.length()) <= MAX_NAME) return line;
        return line.substring(0, line.offsetByCodePoints(0, MAX_NAME)).trim();
    }

    /** The logo the header draws, after the fallbacks: a picture that won't load shows HushGram's. */
    static Logo shownLogo(Context context) {
        Logo chosen = Settings.SETTINGS_HEADER_LOGO.savedValue();
        if (chosen == Logo.INSTAGRAM && instagramIcon(context) == null) return Logo.HUSHGRAM;
        if (chosen == Logo.PICTURE && picture(context) == null) return Logo.HUSHGRAM;
        return chosen;
    }

    /** The drawable for {@link #shownLogo}. */
    static Drawable logo(Context context, ScreenColors colors) {
        switch (shownLogo(context)) {
            case INSTAGRAM: {
                Drawable instagram = instagramIcon(context);
                if (instagram != null) return instagram;
                break;
            }
            case PICTURE: {
                Bitmap picture = picture(context);
                if (picture != null) return new BitmapDrawable(context.getResources(), picture);
                break;
            }
            default:
                break;
        }
        return icon(context, colors);
    }

    /** Instagram's own launcher icon, else the app's icon, else null. */
    @Nullable
    static Drawable instagramIcon(Context context) {
        Drawable launcher = AppIcon.preview(context, AppIconChoice.INSTAGRAM);
        if (launcher != null) return launcher;
        try {
            return context.getApplicationInfo().loadIcon(context.getPackageManager());
        } catch (RuntimeException failure) {
            return null;
        }
    }

    /** The picked picture's copy. */
    static File pictureFile(Context context) {
        return new File(context.getFilesDir(), PICTURE_FILE);
    }

    /**
     * The picked picture, or null when its copy is missing or won't decode. The bitmap read last is
     * handed back while the file hasn't changed, so a scroll doesn't read it again. Never throws.
     */
    @Nullable
    static Bitmap picture(Context context) {
        try {
            File copy = pictureFile(context);
            if (!copy.isFile()) return null;
            long modified = copy.lastModified();
            long length = copy.length();
            Read held = last;
            if (held != null && held.modified == modified && held.length == length) return held.picture;
            Bitmap picture = BitmapFactory.decodeFile(copy.getPath());
            if (picture == null || picture.getWidth() <= 0 || picture.getHeight() <= 0) {
                Logger.printInfo(() -> "Settings logo: the saved picture won't decode, so HushGram's shows");
                return null;
            }
            last = new Read(modified, length, picture);
            return picture;
        } catch (Throwable failure) {
            Logger.printException(() -> "Settings logo: could not read the saved picture", failure);
            return null;
        }
    }

    /** The picture changed or went, so the next {@link #picture} reads the file again. */
    static void forgetPicture() {
        last = null;
    }

    /**
     * Keeps the picture in [input] as the logo: shrunk to at most {@link #PICTURE_SIZE} each way,
     * written to Instagram's files, and the choice saved as {@link Logo#PICTURE} before it moves in.
     * A file turned down leaves the choice and the copy before it as they were. Off the main thread.
     */
    static void keepPicture(Context context, @Nullable InputStream input) throws HeaderPicture.Refused {
        Logo before = Settings.SETTINGS_HEADER_LOGO.savedValue();
        HeaderPicture.copyWithin(input, pictureFile(context), PICTURE_SIZE, PICTURE_SIZE, new HeaderPicture.Choice() {
            @Override
            public boolean save() {
                return Settings.SETTINGS_HEADER_LOGO.save(Logo.PICTURE);
            }

            @Override
            public void undo() {
                Settings.SETTINGS_HEADER_LOGO.save(before);
            }
        });
        forgetPicture();
    }

    /**
     * Puts HushGram's icon and name back and takes the picture's copy away. Answers whether both
     * choices saved. Off the main thread.
     */
    static boolean reset(Context context) {
        boolean saved = Settings.SETTINGS_HEADER_NAME.save("") & Settings.SETTINGS_HEADER_LOGO.save(Logo.HUSHGRAM);
        File copy = pictureFile(context);
        if (copy.exists() && !copy.delete()) Logger.printInfo(() -> "The settings logo's copy couldn't be removed");
        forgetPicture();
        return saved;
    }
}

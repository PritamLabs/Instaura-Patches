/*
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Modified for HushGram (Instagram), 2026.
 */
package app.hushgram.extension.instagram.settings;

import android.content.res.ColorStateList;
import android.database.DataSetObserver;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.SparseBooleanArray;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckedTextView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

/** Styles the framework's real list rows without replacing selection or checkbox behavior. */
final class DialogChoices extends BaseAdapter {
    private final ListAdapter source;
    private String[] artwork;

    static void illustrate(android.app.AlertDialog dialog, String... icons) {
        if (dialog == null) return;
        ListView list = dialog.getListView();
        if (list == null || !(list.getAdapter() instanceof DialogChoices)) return;
        DialogChoices choices = (DialogChoices) list.getAdapter();
        if (icons.length != choices.getCount()) return;
        choices.artwork = icons.clone();
        list.invalidateViews();
    }

    private void decorate(TextView choice, int position, float density) {
        String glyph = artwork[position];
        int size = Math.round(34 * density);
        int inset = Math.round(7 * density);
        int[] palette = {0xff397f68, 0xff70688a, 0xff7058c3, 0xff326fae, 0xffa04487,
                0xffb85b38, 0xff4d65be, 0xff8652b2, 0xffb45071, 0xff297f89};
        int hue = palette[position % palette.length];
        android.graphics.drawable.LayerDrawable icon = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{
                        CategoryTiles.gradientTile(choice.getContext(), hue, 11),
                        SettingsIcons.icon(choice.getContext(), glyph, android.graphics.Color.WHITE)});
        icon.setLayerInset(1,inset,inset,inset,inset);
        icon.setBounds(0,0,size,size);
        choice.setCompoundDrawablesRelative(icon,null,null,null);
        choice.setCompoundDrawablePadding(Math.round(13 * density));
        choice.setMinHeight(Math.round(62 * density));
        choice.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
        GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{CategoryTiles.mix(colors.rows, hue, colors.light ? 6 : 18),colors.rows});
        base.setStroke(Math.max(1,Math.round(.8f*density)),colors.interactionOutline(
                CategoryTiles.mix(colors.outline,hue,20)));
        base.setCornerRadius(16*density);
        int side = Math.round(14*density), gap = Math.round(3*density);
        choice.setBackground(new RippleDrawable(ripple,new InsetDrawable(base,side,gap,side,gap),null).mutate());
        choice.setPaddingRelative(Math.round(28*density),Math.round(11*density),
                Math.round(26*density),Math.round(11*density));
    }

    private final ScreenColors colors;

    private final ColorStateList indicator, titleColors, ripple;

    DialogChoices(ListAdapter source, ScreenColors colors) {
        this.source = source;
        this.colors = colors;
        titleColors = ScreenColors.dimmedWhenDisabled(colors.title);
        ripple = ScreenColors.interactionRipple(colors.heading);
        indicator = new ColorStateList(new int[][]{
                {-android.R.attr.state_enabled, android.R.attr.state_checked},
                {-android.R.attr.state_enabled}, {android.R.attr.state_checked}, {}},
                new int[]{ScreenColors.half(colors.heading), ScreenColors.half(colors.summary),
                        colors.heading, colors.summary});
    }

    /** Puts [adapter] on [list] with the same rows checked: a new adapter clears ListView's checks. */
    static void swap(ListView list, ListAdapter adapter) {
        SparseBooleanArray checked = list.getCheckedItemPositions();
        checked = checked == null ? null : checked.clone();
        list.setAdapter(adapter);
        if (checked == null) return;
        for (int index = 0; index < checked.size(); index++) {
            if (checked.valueAt(index)) list.setItemChecked(checked.keyAt(index), true);
        }
    }

    @Override public int getCount() { return source.getCount(); }
    @Override public Object getItem(int position) { return source.getItem(position); }
    @Override public long getItemId(int position) { return source.getItemId(position); }
    @Override public boolean hasStableIds() { return source.hasStableIds(); }
    @Override public boolean isEnabled(int position) { return source.isEnabled(position); }
    @Override public boolean areAllItemsEnabled() { return source.areAllItemsEnabled(); }
    @Override public int getItemViewType(int position) { return source.getItemViewType(position); }
    @Override public int getViewTypeCount() { return source.getViewTypeCount(); }
    @Override public void registerDataSetObserver(DataSetObserver observer) { source.registerDataSetObserver(observer); }
    @Override public void unregisterDataSetObserver(DataSetObserver observer) { source.unregisterDataSetObserver(observer); }

    @Override public View getView(int position, View recycled, ViewGroup parent) {
        View row = source.getView(position, recycled, parent);
        if (row instanceof TextView) {
            TextView choice = (TextView) row;
            float density = row.getResources().getDisplayMetrics().density;
            choice.setTextColor(titleColors);
            choice.setTextSize(16);

            Aura.feedback(choice, android.R.attr.state_pressed, .982f);
            choice.setSingleLine(false);
            choice.setMaxLines(Integer.MAX_VALUE);
            if (choice instanceof CheckedTextView) {
                choice.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                choice.setMinHeight(Math.round(48 * density));
                choice.setMinimumHeight(Math.round(48 * density));
                ((CheckedTextView) choice).setCheckMarkTintList(indicator);
                // Material's framework layout uses a start drawable for its radio indicator.
                for (android.graphics.drawable.Drawable drawable : choice.getCompoundDrawablesRelative()) {
                    if (drawable != null) drawable.mutate().setTintList(indicator);
                }
                GradientDrawable background = new GradientDrawable();
                background.setColor(colors.choiceFill(android.graphics.Color.TRANSPARENT));
                background.setStroke(Math.round(density), colors.interactionOutline(android.graphics.Color.TRANSPARENT));
                background.setCornerRadius(Math.round(8 * density));
                // The picked row's tint sits inside the panel's rounded corners instead of running
                // into its edges, and the radio keeps its place. The press shows in the same shape:
                // masked by the clear background of a row that isn't picked, it didn't show at all.
                int inset = Math.round(12 * density);
                GradientDrawable press = new GradientDrawable();
                press.setColor(android.graphics.Color.WHITE);
                press.setCornerRadius(Math.round(8 * density));
                choice.setBackground(new RippleDrawable(ripple,
                        new InsetDrawable(background, inset, 0, inset, 0),
                        new InsetDrawable(press, inset, 0, inset, 0)).mutate());
                // A native choice is a compact full-width row, with room to grow when text wraps.
                int verticalPadding = (int) (8 * density);
                choice.setPaddingRelative(Math.round(24 * density), verticalPadding,
                        Math.round(24 * density), verticalPadding);
                return row;
            }
            choice.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            if (artwork != null && position < artwork.length) {
                decorate(choice, position, density);
                return row;
            }
            int gap = Math.round(4 * density);
            int side = Math.round(18 * density);
            choice.setMinHeight(Math.round(48 * density) + 2 * gap);
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(colors.choiceFill(colors.card));
            surface.setStroke(Math.round(density), colors.interactionOutline(colors.outline));
            surface.setCornerRadius(Math.round(12 * density));
            choice.setBackground(new RippleDrawable(ripple,
                    new InsetDrawable(surface, side, gap, side, gap), null).mutate());
            // Rounding both sides up at densities such as 450dpi exceeds the measured 48dp row.
            int verticalPadding = (int) (12 * density) + gap;
            choice.setPaddingRelative(side + Math.round(16 * density), verticalPadding,
                    side + Math.round(16 * density), verticalPadding);
        }
        return row;
    }
}

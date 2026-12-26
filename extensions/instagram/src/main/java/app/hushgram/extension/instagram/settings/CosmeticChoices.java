package app.hushgram.extension.instagram.settings;

import android.app.AlertDialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import app.hushgram.extension.instagram.cosmetics.PlacePreviewView;

/** Keep Android's original single-choice listener and HushGram's styled labels. */
final class CosmeticChoices extends BaseAdapter {
    private final ListAdapter labels;
    private final Enum<?>[] values;
    private final String key;
    private CosmeticChoices(ListAdapter labels, String key, Enum<?>[] values){
        this.labels=labels;this.key=key;this.values=values;
    }
    static void attach(AlertDialog dialog, String key, Enum<?>[] values, int chosen){
        if(key==null || !key.startsWith("hushgram_cosmetic_"))return;
        ListView list=dialog.getListView();
        if(list==null || list.getAdapter()==null || list.getCount()!=values.length)return;
        ListAdapter labels=list.getAdapter();
        if(labels instanceof CosmeticChoices)return;
        try {
            DialogChoices.swap(list,new CosmeticChoices(labels,key,values));
        } catch (RuntimeException|LinkageError failure) {
            android.util.Log.w("HushGramCosmetics", "Choice adapter unavailable: " + key + " / " + failure.getClass().getSimpleName());
            DialogChoices.swap(list,labels);
        }
        if(chosen>=0 && chosen<values.length){list.setItemChecked(chosen,true);list.setSelection(chosen);}
    }
    @Override public int getCount(){return values.length;}
    @Override public Object getItem(int i){return labels.getItem(i);}
    @Override public long getItemId(int i){return labels.getItemId(i);}
    @Override public boolean isEnabled(int i){return labels.isEnabled(i);}
    @Override public View getView(int i, View old, ViewGroup parent){
        Row row=old instanceof Row?(Row)old:new Row(parent);
        View label=labels.getView(i,row.label,parent);
        // The native adapter supplies AbsListView.LayoutParams, not LinearLayout params.
        // Always normalize before nesting, including recycled labels.
        if(label==row.label && !(label.getLayoutParams() instanceof LinearLayout.LayoutParams))
            label.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
        if(label!=row.label){
            if(row.label!=null)row.removeView(row.label);
            row.addView(label,0,new LinearLayout.LayoutParams(-1,-2));
            row.label=label;
        }
        if(row.index!=i){
            if(row.getChildCount()>1)row.removeViewAt(1);
            row.index=i;
            try {
                PlacePreviewView v=new PlacePreviewView(parent.getContext(),key,values[i]);
                LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,v.heightPx());
                int pad=Math.round(14*parent.getResources().getDisplayMetrics().density);
                params.setMargins(pad,0,pad,pad);
                android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
                bg.setColor(0xff20232d);bg.setCornerRadius(pad*.8f);
                v.setBackground(bg);v.setClipToOutline(true);
                row.addView(v,params);
            } catch(RuntimeException|LinkageError unavailable){
                android.util.Log.w("HushGramCosmetics", "Preview unavailable: " + key + " / " + unavailable.getClass().getSimpleName());
            }
        }
        row.setChecked(parent instanceof ListView && ((ListView)parent).isItemChecked(i));
        return row;
    }
    private static final class Row extends LinearLayout implements Checkable {
        View label;
        int index=-1;
        boolean checked;
        Row(ViewGroup parent){
            super(parent.getContext());setOrientation(VERTICAL);
            setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
            setLayoutParams(new AbsListView.LayoutParams(-1,-2));
        }
        public boolean isChecked(){return checked;}
        public void toggle(){setChecked(!checked);}
        public void setChecked(boolean value){
            checked=value;
            if(label instanceof Checkable)((Checkable)label).setChecked(value);
            if(label!=null)label.setActivated(value);
        }
    }
}

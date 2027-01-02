/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.settings;

import android.content.Context;
import android.preference.Preference;
import android.view.*;
import android.widget.LinearLayout;
import android.widget.AbsListView;

/** The glass category owns the same editor as Themes. Only its outer list scrolls. */
@SuppressWarnings("deprecation")
final class GlassEditorRow extends Preference {
    final HushgramPreferenceFragment owner;
    GlassEditorRow(HushgramPreferenceFragment owner, Context context) {
        super(context);
        this.owner=owner;
        setPersistent(false);
        setSelectable(false);
        setLayoutResource(android.R.layout.simple_expandable_list_item_2);
    }
    @Override public View getView(View reused, ViewGroup parent) {
        if(reused!=null && reused.getTag()==this)return reused;
        if(owner.getActivity()==null)return new View(getContext());
        Studio studio=new Studio(owner.getActivity(),owner,true);
        LinearLayout body=studio.body;
        studio.scroll.removeView(body);
        body.setTag(this);
        body.setLayoutParams(new AbsListView.LayoutParams(-1,-2));
        body.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        V2.pad(body,10,6);
        return body;
    }
}

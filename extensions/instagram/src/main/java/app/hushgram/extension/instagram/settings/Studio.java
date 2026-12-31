/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.settings;

import static app.hushgram.extension.instagram.settings.V2.*;
import static app.hushgram.extension.instagram.settings.Settings.*;
import android.app.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.widget.Switch;
import android.graphics.drawable.*;
import android.os.Build;
import android.content.*;
import java.util.*;
import java.util.function.*;
import app.hushgram.extension.instagram.misc.*;
import app.hushgram.extension.instagram.cosmetics.*;
import app.hushgram.extension.instagram.reels.TabOrder;
import app.hushgram.extension.shared.L10n;
import app.hushgram.extension.shared.settings.Setting;

/** Live glass editor. Persist on tap or release, never while a finger is moving. */
final class Studio {
    final Activity a;
    final HushgramPreferenceFragment page;
    final SharedPreferences local;
    final Dialog dialog;
    final LinearLayout body,shell;
    final ScrollView scroll;
    final Landscape landscape;
    final List<String> tabs=new ArrayList<>();
    int selectedPage;
    LinearLayout details;
    static void open(Activity a,HushgramPreferenceFragment page){
        if(editable(a))new Studio(a,page).display();
    }
    Studio(Activity host,HushgramPreferenceFragment page){
        this.a=host;this.page=page;local=prefs(a);
        dialog=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
        dialog.setOwnerActivity(a);
        shell=stack(a,true);shell.setBackgroundColor(Color.BLACK);
        LinearLayout header=stack(a,false);pad(header,16,12);
        TextView title=label(a,"Themes & UI",20,WHITE,true);header.addView(title,size(0,WRAP,1));
        ImageView close=glyph(a,"line/world",WHITE);pad(close,12,12);
        String language="Language";close.setContentDescription(L10n.t(a,language));tap(close,()->languages(a));
        header.addView(close,dp(a,44),dp(a,44));shell.addView(header,FULL,WRAP);
        scroll=new ScrollView(a);body=stack(a,true);pad(body,18,4);scroll.addView(body,FULL,WRAP);
        shell.addView(scroll,size(FULL,0,1));
        dialog.setContentView(shell);
        dialog.getWindow().setLayout(FULL,FULL);
        SettingsDialog.keepOffTheBars(shell);
        LinearLayout fonts=card();
        action(fonts,"line/smile","Change App Emoji","Choose your emoji style",()->find("Emoji"));
        landscape=new Landscape(a);
        LinearLayout nav=card();
        action(nav,"line/move","REORDER NAVIGATION BAR","Drag icons to reorder",()->find("Tab order"));
        line(nav,0);gap(nav,8);
        LinearLayout strip=stack(a,false);strip.setBackground(shape(a,0xff282828,12,0));
        nav.addView(strip,FULL,dp(a,41));loadTabs();drawTabs(strip);
        TextView help=label(a,"Long Press and Drag to Reorder",11,MUTED,false);help.setGravity(Gravity.CENTER);
        nav.addView(help,FULL,dp(a,31));
        TextView reset=label(a,"↺   Reset Navigation Order",14,MUTED,false);
        reset.setBackground(shape(a,0xff292929,12,0));pad(reset,12,12);
        tap(reset,()->{if(apply(TAB_ORDER,"")){loadTabs();drawTabs(strip);note("Restart to apply");}});
        nav.addView(reset,FULL,WRAP);
        LinearLayout glass=card();
        optionRow(glass,"Liquid Glass","Navigation bar · Live preview",GLASS_TAB_BAR.get(),enabled->{
            if(enabled)apply(GLASS_TAB_BAR,true,GLASS_TAB_BAR_FLOAT,true,GLASS_TAB_BAR_KEEP_SIZE,true,GLASS_TAB_BAR_BLUR,true);
            else apply(GLASS_TAB_BAR,false);
            landscape.invalidate();
        });
        glass.addView(landscape,FULL,dp(a,142));
        caption(glass,"ENGINE");
        choices(glass,new String[]{"Lens\nAndroid 13+","Classic\nAndroid 8+"},GLASS_TAB_BAR_REFRACT.get()?0:1,i->{
            if(i==0 && Build.VERSION.SDK_INT<33){note("Lens requires Android 13 or newer");return false;}
            return apply(GLASS_TAB_BAR_LIQUID,i==0,GLASS_TAB_BAR_REFRACT,i==0,GLASS_TAB_BAR_SLIDE,true,GLASS_TAB_BAR_BLUR,true);
        });
        caption(glass,"PRESETS");
        choices(glass,new String[]{"Original","Soft","Crystal","Frosted"},local.getInt("glass",0),this::preset);
        gap(glass,12);
        LinearLayout options=stack(a,true);details=options;
        choices(glass,new String[]{"Shape","Material","Lens","Pill"},0,i->{controls(options,i);return true;});
        glass.addView(options,FULL,WRAP);controls(options,0);
        LinearLayout art=card();caption(art,"COSMETICS");
        action(art,SettingsIcons.WRITING,"Custom fonts","Instagram, system or a font file",()->find("Font"));
        action(art,SettingsIcons.COSMETICS,"Animated backgrounds",COSMETIC_WALLPAPER.get().label,this::wallpapers);
        action(art,SettingsIcons.LIKE,"Character collections","Choose a look or tap a character to preview",this::characters);
        LinearLayout samples=stack(a,false);art.addView(samples,FULL,WRAP);
        for(int i=1;i<=3;i++){
            final int set=i;
            Companion.Sample sample=new Companion.Sample(a,i);
            String name=new String[]{"Sky fox","Moon moth","Orbit bunny"}[i-1];
            sample.setContentDescription(L10n.t(a,name));
            tap(sample,sample::play);
            sample.setOnLongClickListener(v->{if(editable(a))collection(set-1);return true;});
            samples.addView(sample,size(0,dp(a,76),1));
        }
        action(art,SettingsIcons.APPEARANCE,"Gradient colours","Set two colours for the settings header and live scene",this::colors);
        LinearLayout reels=card();caption(reels,"REELS & PLAYBACK");
        optionRow(reels,"Profile sort menu","Latest · Oldest · Most viewed",local.getBoolean("sort",true),
                b->saveFlag("sort",b));
        optionRow(reels,"Show the sort arrow","Offer sorting on other profiles",PROFILE_REEL_SORT.get(),
                b->apply(PROFILE_REEL_SORT,b));
        optionRow(reels,"Calendar shortcut","Hold the profile calendar on Reels for Oldest",PROFILE_GRID_JUMP.get(),
                b->apply(PROFILE_GRID_JUMP,b));
        optionRow(reels,"Continue Watching","Remember a Reel per profile on this device",local.getBoolean("continue",false),b->{
            saveFlag("continue",b);
            if(!b)app.hushgram.extension.instagram.reels.ProfileLibrary.clear(a);
        });
        action(reels,SettingsIcons.REELS,"Profile preferences","Continue watching and personal filters",
                ()->app.hushgram.extension.instagram.reels.ProfileLibrary.manage(a));
        action(reels,SettingsIcons.BLOCK,"Smart Reels Filter","Hide captions containing words or phrases",this::words);
        action(reels,SettingsIcons.LIKE,"Custom double tap","Reels only · native like, no action or frame",this::gesture);
        optionRow(reels,"Smart Media Quality","Adapt to metered connections and buffering",local.getBoolean("smart",false),
                b->{saveFlag("smart",b);if(b)apply(DEFAULT_PLAYBACK_QUALITY,true,PLAYBACK_QUALITY_STEPS_DOWN,true);});
        LinearLayout more=card();caption(more,"QUICK ACCESS");
        optionRow(more,"Notification island","Instaura alerts at the top of the screen",local.getBoolean("island",false),
                b->saveFlag("island",b));
        optionRow(more,"Chat Toolkit","Tap the composer star or hold the header eye",SEEN_PER_CHAT.get(),
                b->apply(SEEN_PER_CHAT,b));
        optionRow(more,"Home long press","Show the Quick Access sheet",local.getBoolean("home_sheet",true),
                b->{saveFlag("home_sheet",b);NavigationSettings.applyChoice();});
        action(more,SettingsIcons.EXPORT,"Smart backup","Back up supported Instaura preferences",()->find("Smart backup"));
        gap(body,24);
    }
    void display(){dialog.show();animate(body,12);}
    void find(String text){dialog.dismiss();if(page!=null && page.isResumed())page.searchSettings(text);}
    void saveFlag(String k,boolean value){if(editable(a))local.edit().putBoolean(k,value).apply();}
    boolean apply(Object... pairs){
        if(!editable(a) || (page!=null && !page.isResumed()))return false;
        Map<Setting<?>,Object> changes=new LinkedHashMap<>();
        for(int i=0;i<pairs.length;i+=2)changes.put((Setting<?>)pairs[i],pairs[i+1]);
        try{Setting.saveAll(changes);landscape.invalidate();return true;}
        catch(Exception failure){note("Couldn't save changes");return false;}
    }
    LinearLayout card(){
        LinearLayout p=stack(a,true);p.setBackground(shape(a,0xff1b1b1c,17,0));pad(p,14,9);body.addView(p,FULL,WRAP);gap(body,15);return p;
    }
    void caption(LinearLayout p,String s){
        TextView t=label(a,s,11,MUTED,true);t.setLetterSpacing(.08f);t.setPadding(0,dp(a,13),0,dp(a,8));p.addView(t,FULL,WRAP);
    }
    LinearLayout info(LinearLayout p,String name,String subtitle,boolean large){
        LinearLayout row=stack(a,false);pad(row,0,9);
        LinearLayout titles=stack(a,true);titles.addView(label(a,name,large?17:14,WHITE,large),FULL,WRAP);
        gap(titles,4);titles.addView(label(a,subtitle,12,MUTED,false),FULL,WRAP);row.addView(titles,size(0,WRAP,1));
        p.addView(row,FULL,WRAP);return row;
    }
    void action(LinearLayout p,String icon,String title,String subtitle,Runnable task){
        LinearLayout row=info(p,title,subtitle,false);
        if(title.startsWith("REORDER"))((TextView)((LinearLayout)row.getChildAt(0)).getChildAt(0)).setTypeface(Typeface.DEFAULT_BOLD);
        ImageView image=glyph(a,icon,WHITE);LinearLayout.LayoutParams l=size(dp(a,21),dp(a,21),0);
        l.setMarginEnd(dp(a,9));row.addView(image,0,l);tap(row,()->{if(editable(a))task.run();});
    }
    void optionRow(LinearLayout p,String title,String subtitle,boolean value,Consumer<Boolean> onChange){
        boolean glass=title.equals("Liquid Glass");LinearLayout row=info(p,title,subtitle,glass);
        if(glass){
            ImageView badge=glyph(a,SettingsIcons.LIQUID_GLASS,0xddffffff);
            GradientDrawable b=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff63c8ff,0xff9777ff,0xffff91d2});
            b.setCornerRadius(dp(a,10));badge.setBackground(b);pad(badge,6,6);
            LinearLayout.LayoutParams l=size(dp(a,34),dp(a,34),0);l.setMarginEnd(dp(a,10));row.addView(badge,0,l);
        }
        Switch sw=control(a,value);sw.setContentDescription(L10n.t(a,title));
        sw.setOnClickListener(v->{ if(!editable(a))sw.setChecked(!sw.isChecked());else onChange.accept(sw.isChecked()); });
        row.addView(sw);tap(row,sw::performClick);
    }
    void choices(LinearLayout p,String[] names,int selected,IntPredicate change){
        boolean presets="Original".equals(names[0]);
        LinearLayout bar=stack(a,false);bar.setTag(presets);
        if(!presets){bar.setBackground(shape(a,0xff29292b,14,0));pad(bar,3,3);}
        p.addView(bar,FULL,WRAP);
        for(int i=0;i<names.length;i++){
            final int n=i;TextView t=label(a,names[i],12,WHITE,true);t.setGravity(Gravity.CENTER);
            t.setMinimumHeight(dp(a,presets?32:36));pad(t,1,6);
            LinearLayout.LayoutParams item=size(0,WRAP,1);
            if(presets && i>0)item.setMarginStart(dp(a,5));
            bar.addView(t,item);
            tap(t,()->{if(editable(a)&&change.test(n)){highlight(bar,n);landscape.invalidate();}});
        }
        highlight(bar,selected);
    }
    void highlight(LinearLayout bar,int n){
        for(int i=0;i<bar.getChildCount();i++){
            TextView t=(TextView)bar.getChildAt(i);
            boolean presets=Boolean.TRUE.equals(bar.getTag());
            t.setSelected(i==n);t.setTextColor(i==n || presets?WHITE:MUTED);
            if(presets)t.setBackground(shape(a,i==n?BLUE:0xff2b2b2d,22,0));
            else t.setBackground(i==n?shape(a,0xff646467,11,0x3cffffff):null);
        }
    }
    void loadTabs(){
        tabs.clear();
        for(String name:TabPicker.rows(TAB_ORDER.savedValue()))if(TabPicker.shown(name))tabs.add(name);
        if(TabOrder.lastBuilt()==null && TAB_ORDER.savedValue().isEmpty()){
            List<String> order=Arrays.asList("FEED","CLIPS","DIRECT","SEARCH","PROFILE");
            tabs.retainAll(order);tabs.sort(Comparator.comparingInt(order::indexOf));
        }
        if(tabs.isEmpty())tabs.addAll(TabOrder.choices(TAB_ORDER.savedValue()));
    }
    static String symbol(String tab){
        switch(tab){
            case "FEED":return "line/house";case "DIRECT":return "line/send";
            case "CLIPS":return "line/play";case "SEARCH":return "line/search";
            case "NEWS":return SettingsIcons.NOTIFICATIONS;case "PROFILE":return "line/person";
            default:return SettingsIcons.GRID;
        }
    }
    void drawTabs(LinearLayout strip){
        strip.removeAllViews();
        for(String id:tabs){
            ImageView icon=glyph(a,symbol(id),WHITE);icon.setContentDescription(TabPicker.TABS.label(id));
            pad(icon,5,9);strip.addView(icon,size(0,FULL,1));
            icon.setOnLongClickListener(v->editable(a)&&v.startDragAndDrop(ClipData.newPlainText("tab",id),new View.DragShadowBuilder(v),v,0));
            tap(icon,()->find("Tab order"));
            icon.setOnDragListener((v,e)->{
                if(!(e.getLocalState() instanceof View)||((View)e.getLocalState()).getParent()!=strip)return false;
                if(e.getAction()==DragEvent.ACTION_DRAG_ENTERED)v.setAlpha(.4f);
                if(e.getAction()==DragEvent.ACTION_DRAG_EXITED || e.getAction()==DragEvent.ACTION_DRAG_ENDED)v.setAlpha(1);
                if(e.getAction()==DragEvent.ACTION_DROP && editable(a)){
                    int from=strip.indexOfChild((View)e.getLocalState()),to=strip.indexOfChild(v);
                    if(from>=0 && to>=0 && from!=to){
                        List<String> changed=new ArrayList<>(tabs);changed.add(to,changed.remove(from));
                        if(apply(TAB_ORDER,TabOrder.join(changed))){tabs.clear();tabs.addAll(changed);strip.post(()->drawTabs(strip));note("Restart to apply");}
                    }
                }
                return true;
            });
        }
        landscape.invalidate();
    }
    boolean preset(int i) {
        int[] opacity={100,78,47,116},blur={18,24,9,38},power={100,55,150,40};
        boolean done=apply(GLASS_TAB_BAR_OPACITY,opacity[i],GLASS_TAB_BAR_BLUR,true,GLASS_TAB_BAR_BLUR_RADIUS,blur[i],
                GLASS_TAB_BAR_REFRACT_STRENGTH,power[i],GLASS_TAB_BAR_SATURATION,new int[]{100,85,145,62}[i]);
        if(done){local.edit().putInt("glass",i).apply();landscape.opacity=opacity[i];landscape.blur=blur[i];landscape.strength=power[i];controls(details,selectedPage);}
        return done;
    }
    void controls(LinearLayout p,int index){
        selectedPage=index;p.removeAllViews();gap(p,8);
        switch(index){
            case 0:
                slider(p,"Bar Width",55,100,landscape.widthPercent,v->landscape.widthPercent=v,v->{
                    int w=a.getResources().getDisplayMetrics().widthPixels;
                    float den=a.getResources().getDisplayMetrics().density;
                    int margin=GlassMetrics.margin(w,den,v);
                    if(apply(GLASS_TAB_BAR_SIDE_MARGIN,margin))GlassMetrics.select(a,margin,v);
                });break;
            case 1:
                slider(p,"Opacity",0,150,GLASS_TAB_BAR_OPACITY.get(),v->landscape.opacity=v,v->apply(GLASS_TAB_BAR_OPACITY,v));
                slider(p,"Blur radius",2,48,GLASS_TAB_BAR_BLUR_RADIUS.get(),v->landscape.blur=v,v->apply(GLASS_TAB_BAR_BLUR_RADIUS,v));break;
            case 2:
                slider(p,"Refraction",0,200,GLASS_TAB_BAR_REFRACT_STRENGTH.get(),v->landscape.strength=v,v->apply(GLASS_TAB_BAR_REFRACT_STRENGTH,v));
                optionRow(p,"Stretch between tabs","While dragging",GLASS_TAB_BAR_STRETCH.get(),b->apply(GLASS_TAB_BAR_STRETCH,b));break;
            default:
                choices(p,new String[]{"Standard","Rounder","Round"},GLASS_TAB_BAR_CORNERS.get().ordinal(),
                        i->apply(GLASS_TAB_BAR_CORNERS,GlassCorners.values()[i]));
                optionRow(p,"Keep full size","Prevent shrinking while scrolling",GLASS_TAB_BAR_KEEP_SIZE.get(),b->apply(GLASS_TAB_BAR_KEEP_SIZE,b));
        }
    }
    void slider(LinearLayout p,String name,int lo,int hi,int initial,IntConsumer move,IntConsumer save){
        LinearLayout card=stack(a,true);card.setBackground(shape(a,0xff2a2a2d,14,0));pad(card,12,7);
        p.addView(card,FULL,WRAP);gap(p,5);
        LinearLayout title=stack(a,false);pad(title,1,7);card.addView(title,FULL,WRAP);
        title.addView(label(a,name,13,WHITE,true),size(0,WRAP,1));
        TextView t=label(a,"",13,MUTED,true);title.addView(t);
        SeekBar b=new SeekBar(a);b.setMax(hi-lo);b.setProgress(initial-lo);
        b.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff6974db));
        b.setThumbTintList(android.content.res.ColorStateList.valueOf(0xffe8e9ff));
        b.setContentDescription(L10n.t(a,name));card.addView(b,FULL,dp(a,40));
        b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            boolean touch;
            public void onProgressChanged(SeekBar view,int i,boolean user){
                int v=i+lo;String value=v+(hi==48?" dp":"%");
                t.setText(value);move.accept(v);landscape.invalidate();if(user&&!touch)save.accept(v);
            }
            public void onStartTrackingTouch(SeekBar view){touch=true;}
            public void onStopTrackingTouch(SeekBar view){touch=false;save.accept(view.getProgress()+lo);}
        });
        String value=initial+(hi==48?" dp":"%");t.setText(value);
    }
    void choose(String title,String[] names,IntConsumer pick){
        new AlertDialog.Builder(a).setTitle(L10n.t(a,title)).setItems(names,(d,i)->{if(editable(a))pick.accept(i);}).show();
    }
    void wallpapers(){
        WallpaperStyle[] values=WallpaperStyle.values();String[] names=new String[values.length];
        for(int i=0;i<values.length;i++)names[i]=values[i].label;
        choose("Animated backgrounds",names,i->apply(COSMETIC_WALLPAPER,values[i]));
    }
    void characters(){
        choose("Character collections",new String[]{"Sky fox","Moon moth","Orbit bunny","Instagram default"},this::collection);
    }
    void collection(int i){
            CharacterStyle[] main={CharacterStyle.PAPER_PLANE,CharacterStyle.CAT,CharacterStyle.ORBIT,CharacterStyle.OFF};
            CharacterStyle[] accent={CharacterStyle.ROCKET,CharacterStyle.BLACK_ROSE,CharacterStyle.COMET,CharacterStyle.OFF};
            WallpaperStyle[] bg={WallpaperStyle.HORIZON,WallpaperStyle.STARFIELD,WallpaperStyle.NEBULA,WallpaperStyle.OFF};
            if(apply(COSMETIC_FEED,main[i],COSMETIC_REELS,main[i],COSMETIC_STORY,accent[i],COSMETIC_LIKE_USE_REELS,false,
                    COSMETIC_LIKE,accent[i],COSMETIC_WALLPAPER,bg[i],COSMETIC_LIKE_FOLLOWS,i!=3,COSMETIC_SYNC,false))
                local.edit().putInt("companion",i==3?0:i+1).apply();
    }
    void gesture(){
        choose("Custom double tap",new String[]{"Instagram default","No action","Save current frame","Playback quality"},
                i->{
                    if(i==3 && !apply(DEFAULT_PLAYBACK_QUALITY,true))return;
                    local.edit().putInt("double",i).apply();
                });
    }
    void words(){
        EditText input=new EditText(a);input.setText(REELS_BLOCKED_WORDS.savedValue());input.setMinLines(3);
        String title="One word or phrase per line";
        String tooLong="Use a shorter list";
        new AlertDialog.Builder(a).setTitle(L10n.t(a,title)).setView(input).setNegativeButton(android.R.string.cancel,null)
                .setPositiveButton(android.R.string.ok,(d,i)->{
                    String v=input.getText().toString().trim();
                    if(v.length()>4096){note(tooLong);return;}
                    apply(REELS_BLOCKED_WORDS,v,HIDE_CAPTION_WORD_REELS,!v.isEmpty());
                }).show();
    }
    void colors(){
        choose("Gradient colours",new String[]{"Sunset","Nebula","Lagoon","Choose two colours"},i->{
            if(i<3){landscape.palette(i);return;}
            LinearLayout column=stack(a,true);pad(column,18,6);EditText top=new EditText(a),bottom=new EditText(a);
            String format="Use six hex digits after #";
            top.setText(String.format(Locale.ROOT,"#%06X",landscape.first&0xffffff));
            bottom.setText(String.format(Locale.ROOT,"#%06X",landscape.last&0xffffff));column.addView(top);column.addView(bottom);
            new AlertDialog.Builder(a).setView(column).setNegativeButton(android.R.string.cancel,null)
                    .setPositiveButton(android.R.string.ok,(d,n)->{
                        if(!editable(a))return;
                        String x=top.getText().toString().trim(),y=bottom.getText().toString().trim();
                        if(!x.matches("#[a-fA-F0-9]{6}")||!y.matches("#[a-fA-F0-9]{6}")){note(format);return;}
                        landscape.colors(Color.parseColor(x),Color.parseColor(y),3);
                    }).show();
        });
    }
    final class Landscape extends View {
        final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF box=new RectF();
        final Path hill=new Path();
        final String[] scenes={"Sunset","Nebula","Lagoon","Custom"};
        final Map<String,Drawable> glyphs=new HashMap<>();
        int first=local.getInt("sky1",0xffffb763),last=local.getInt("sky2",0xffa03490),scene=local.getInt("scene",0);
        int widthPercent=GlassMetrics.percent(a,GLASS_TAB_BAR_SIDE_MARGIN.get()), opacity=GLASS_TAB_BAR_OPACITY.get(),blur=GLASS_TAB_BAR_BLUR_RADIUS.get(),strength=GLASS_TAB_BAR_REFRACT_STRENGTH.get();
        float focus=.84f;
        Shader sky,sun,shine;
        Landscape(Context c){
            super(c);setClickable(true);
            setContentDescription(L10n.t(a,"Liquid glass"));
            for(String name:TabOrder.TABS)glyphs.put(name,glyph(a,symbol(name),WHITE).getDrawable());
        }
        void colors(int x,int y,int pick){
            first=x;last=y;scene=pick;sky=null;
            local.edit().putBoolean("header_sky",true).putInt("sky1",x).putInt("sky2",y).putInt("scene",pick).apply();invalidate();
        }
        void palette(int i){colors(new int[]{0xffffb763,0xff8759ea,0xff05cdc0}[i],new int[]{0xffa03490,0xff131842,0xff162d69}[i],i);}
        @Override public boolean performClick(){super.performClick();if(editable(a))palette((scene+1)%3);return true;}
        @Override public boolean onTouchEvent(MotionEvent e){
            int what=e.getActionMasked();
            if(what==MotionEvent.ACTION_DOWN)getParent().requestDisallowInterceptTouchEvent(true);
            if(what==MotionEvent.ACTION_UP || what==MotionEvent.ACTION_CANCEL)getParent().requestDisallowInterceptTouchEvent(false);
            if(e.getY()<getHeight()*.45f){if(what==MotionEvent.ACTION_UP)performClick();return true;}
            focus=Math.max(0,Math.min(1,e.getX()/Math.max(1,getWidth())));invalidate();return true;
        }
        @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){sky=null;}
        @Override protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();if(w==0 || h==0)return;
            pen.setAlpha(255);
            if(sky==null){
                sky=new LinearGradient(0,0,w*.05f,h*.65f,new int[]{first,scene==0?0xffee728e:last,last},null,Shader.TileMode.CLAMP);
                sun=new RadialGradient(.73f*w,.34f*h,w*.32f,0xeeffdeac,0x00ffe8bc,Shader.TileMode.CLAMP);
                float y=h*.77f;
                shine=new LinearGradient(0,y-dp(a,24),0,y+dp(a,24),
                    new int[]{0xbddfdcd1,0x2aa8a7b2,0x080e0812,0x7e08080a,0x21a8a4de,0x8cdbd2ff},
                    new float[]{0f,.09f,.36f,.7f,.91f,1f},Shader.TileMode.CLAMP);
            }
            float r=dp(a,14);pen.setStyle(Paint.Style.FILL);pen.setShader(sky);c.drawRoundRect(0,0,w,h,r,r,pen);pen.setShader(null);
            c.save();hill.reset();box.set(0,0,w,h);hill.addRoundRect(box,r,r,Path.Direction.CW);c.clipPath(hill);
            pen.setShader(sun);c.drawRect(0,0,w,h,pen);pen.setShader(null);
            hill.reset();hill.moveTo(0,h*.54f);hill.cubicTo(.17f*w,.68f*h,.24f*w,.22f*h,.43f*w,.48f*h);
            hill.cubicTo(.70f*w,.8f*h,.8f*w,.15f*h,w,h*.54f);hill.lineTo(w,h);hill.lineTo(0,h);hill.close();
            pen.setColor(0xff292447);c.drawPath(hill,pen);pen.setColor(0xff111119);c.drawRect(0,h*.73f,w,h,pen);c.restore();
            pen.setTextAlign(Paint.Align.CENTER);pen.setColor(WHITE);pen.setTypeface(Typeface.DEFAULT_BOLD);
            pen.setTextSize(dp(a,17));c.drawText("Instaura",w/2,h*.36f,pen);pen.setTextSize(dp(a,10));
            c.drawText("Drag the bar",w*.18f,h*.16f,pen);
            pen.setColor(0x38ffffff);c.drawRoundRect(w*.69f,h*.055f,w*.967f,h*.236f,r,r,pen);
            pen.setColor(WHITE);c.drawText(scenes[Math.min(3,Math.max(0,scene))],w*.83f,h*.17f,pen);
            float extent=w*widthPercent/100f,left=(w-extent)/2,mid=h*.77f,half=dp(a,24);
            float radius=GLASS_TAB_BAR_LIQUID.get()?half:Math.min(half,GLASS_TAB_BAR_CORNERS.get().dp*getResources().getDisplayMetrics().density);
            {
                pen.setColor(Color.argb(Math.min(246,55+opacity),23+blur,22+blur,34+blur));
                c.drawRoundRect(left,mid-half,w-left,mid+half,radius,radius,pen);
                pen.setShader(shine);pen.setAlpha(255);
                c.drawRoundRect(left,mid-half,w-left,mid+half,radius,radius,pen);pen.setShader(null);
                pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(dp(a,.8f));pen.setColor(0x6cffffff);
                c.drawRoundRect(left,mid-half,w-left,mid+half,radius,radius,pen);pen.setStyle(Paint.Style.FILL);
                float lens=half*(.75f+.001f*strength),x=Math.max(left+lens,Math.min(w-left-lens,focus*w));
                pen.setColor(GLASS_TAB_BAR_REFRACT.get()?0x55c5bcf0:0x38ffffff);c.drawCircle(x,mid,lens,pen);
                pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(Math.max(1,dp(a,.7f)));pen.setColor(0x88ffffff);
                c.drawArc(x-lens,mid-lens,x+lens,mid+lens,182,98,false,pen);
                pen.setColor(0x667d6eba);c.drawArc(x-lens,mid-lens,x+lens,mid+lens,20,117,false,pen);pen.setStyle(Paint.Style.FILL);
            }
            int s=dp(a,7);
            for(int i=0;i<tabs.size();i++){
                int x=Math.round(left+(i+.5f)*extent/tabs.size());Drawable d=glyphs.get(tabs.get(i));
                if(d!=null){d.setBounds(x-s,(int)mid-s,x+s,(int)mid+s);d.draw(c);}
            }
        }
    }
}

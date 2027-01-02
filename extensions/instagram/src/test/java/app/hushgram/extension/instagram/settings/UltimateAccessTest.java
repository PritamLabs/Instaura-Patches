/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.settings;

import android.app.Activity;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import app.hushgram.extension.instagram.direct.ChatAccounts;
import app.hushgram.extension.instagram.download.OnlineVideos;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.settings.BaseSettings;
import app.hushgram.extension.shared.settings.PauseForTests;
import java.util.EnumSet;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowLooper;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=34,qualifiers="en-rUS-w390dp-h850dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@SuppressWarnings("deprecation")
public class UltimateAccessTest {
    @Rule public final SettingsContextRule settings=new SettingsContextRule();
    static TextView find(View root,String title){
        if(root instanceof TextView && title.contentEquals(((TextView)root).getText()))return (TextView)root;
        if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++){
            TextView row=find(((ViewGroup)root).getChildAt(i),title);
            if(row!=null)return row;
        }
        return null;
    }
    @Before public void init(){
        BaseSettings.PAUSED.save(false);
        PauseForTests.resume();
        BaseSettings.SAFE_MODE.save(false);
        Settings.CATEGORY_PAGES.save(true);Settings.CATEGORY_OWN_PAGE.save(true);
        Settings.CATEGORY_GRID.save(false);
        HushgramPreferenceFragment.riskNoticeOffForTests=true;
        PatchFamily.inBuildForTests=EnumSet.of(PatchFamily.GLASS_TAB_BAR,PatchFamily.GLASS_CHAT,
                PatchFamily.HOME_TOP_BAR,PatchFamily.REEL_BLUR_BARS);
    }
    @After public void reset()throws Exception{
        Utils.awaitBackgroundTasksForTests();
        HushgramPreferenceFragment.riskNoticeOffForTests=false;
        Settings.CATEGORY_PAGES.resetToDefault();Settings.CATEGORY_OWN_PAGE.resetToDefault();
        Settings.CATEGORY_GRID.resetToDefault();
        OnlineVideos.switched();
        var reset=ChatAccounts.class.getDeclaredMethod("resetForTests");
        reset.setAccessible(true);reset.invoke(null);
        PatchFamily.inBuildForTests=null;SettingsEntry.onClosedByUser();
    }
    @Test public void originalCategoryOpensOneInteractiveEditorWithoutLegacySwitches()throws Exception{
        Settings.GLASS_TAB_BAR.save(false);
        try(var owner=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=owner.get();
            HushgramPreferenceFragment page=new HushgramPreferenceFragment();
            a.getFragmentManager().beginTransaction().add(android.R.id.content,page).commitNow();
            Utils.awaitBackgroundTasksForTests();ShadowLooper.idleMainLooper();
            PreferenceScreen screen=page.getPreferenceScreen();
            PreferenceCategory glass=(PreferenceCategory)screen.findPreference(
                    HushgramPreferenceFragment.CATEGORY_ROW_KEY+SettingsIcons.LIQUID_GLASS);
            assertNotNull(glass);
            assertTrue(glass.getOnPreferenceClickListener().onPreferenceClick(glass));
            ShadowLooper.idleMainLooper();
            assertEquals(1,glass.getPreferenceCount());
            assertTrue(glass.getPreference(0) instanceof GlassEditorRow);
            assertNull(screen.findPreference(Settings.GLASS_TAB_BAR.key));
            var list=screen.getRootAdapter();
            View content=null;
            for(int i=0;i<list.getCount();i++)if(list.getItem(i)==glass.getPreference(0))
                content=list.getView(i,null,new ListView(a));
            assertNotNull(content);
            assertNotNull(find(content,"Soft fade under glass top bars"));
            assertTrue(find(content,"Soft").performClick());
            assertTrue(Settings.GLASS_TAB_BAR.savedValue());
            assertTrue(find(content,"Soft").isSelected());
            assertTrue(find(content,"Material").performClick());
            assertNotNull(find(content,"30 dp"));
            assertTrue(find(content,"Pill").performClick());
            assertNotNull(find(content,"Hide the pill's outline"));
            assertTrue(find(content,"Lens").performClick());
            assertNotNull(find(content,"Refraction"));
            assertTrue(find(content,"Shape").performClick());
            UltimatePanelTest.render(a,content,"Liquid-Glass-Category",365);
            UltimatePanelTest.render(a,content,"Liquid-Glass-Compact",288);
        }
    }
    @Test public void expiredSourcesOpenTheCorrectOriginalOnlyInsideInstagram()throws Exception{
        try(var owner=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=owner.get();
            var account=ChatAccounts.class.getDeclaredMethod("signInForTests",String.class);
            account.setAccessible(true);account.invoke(null,"123");
            String key=OnlineVideos.account();assertNotNull(key);
            var remember=OnlineVideos.class.getDeclaredMethod("remember",android.content.Context.class,
                    String.class,String.class,boolean.class,boolean.class,String.class,String.class);
            remember.setAccessible(true);
            for(boolean recent:new boolean[]{false,true}){
                OnlineVideos.enable(a,recent,key,true);
                assertEquals(Boolean.TRUE,remember.invoke(null,a,key,"123456789012345678_17",true,recent,null,null));
                VideoShelf shelf=new VideoShelf(a,recent,key,()->{});
                shelf.dialog.show();shelf.read();
                Utils.awaitBackgroundTasksForTests();ShadowLooper.idleMainLooper();
                assertEquals(1,shelf.items.size());assertEquals(1,shelf.grid.getCount());
                var item=shelf.items.get(0);
                assertNull(OnlineVideos.stream(item));
                View tile=shelf.cards.getView(0,null,shelf.grid);
                assertTrue(tile.getContentDescription().toString().contains("Play"));
                assertTrue(shelf.grid.performItemClick(tile,0,shelf.cards.getItemId(0)));
                android.content.Intent next=Shadows.shadowOf(a).getNextStartedActivity();
                assertNotNull(next);assertEquals(a.getPackageName(),next.getPackage());
                assertEquals(android.content.Intent.ACTION_VIEW,next.getAction());
                assertEquals(item.original(),next.getDataString());
                assertFalse(shelf.dialog.isShowing());
                ShadowLooper.idleMainLooper();
            }
            a.getSharedPreferences("instaura_video_links",0).edit().clear().commit();
        }
    }
    @Test public void videoPagesAcceptSessionAndOnlineChoicesSeparately()throws Exception{
        try(var owner=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=owner.get();
            var account=ChatAccounts.class.getDeclaredMethod("signInForTests",String.class);
            account.setAccessible(true);account.invoke(null,"123");
            String key=OnlineVideos.account();assertNotNull(key);
            for(boolean recent:new boolean[]{false,true}){
                VideoShelf shelf=new VideoShelf(a,recent,key,()->{});
                shelf.dialog.show();
                assertTrue(shelf.valid());
                assertFalse(OnlineVideos.enabled(a,recent,key));
                TextView toggle=find(shelf.body,recent?"Remember this session":"Online only");
                assertNotNull(toggle);assertTrue(((View)toggle.getParent()).performClick());
                Utils.awaitBackgroundTasksForTests();ShadowLooper.idleMainLooper();
                assertTrue(OnlineVideos.enabled(a,recent,key));
                assertTrue(shelf.items.isEmpty());
                UltimatePanelTest.renderScreen(a,shelf.body,recent?"Recent-Watch":"Online-History",365,770);
                shelf.dialog.dismiss();ShadowLooper.idleMainLooper();
            }
            a.getSharedPreferences("instaura_video_links",0).edit().clear().commit();
        }
    }
}

/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.reels;

import android.app.Activity;
import android.app.Dialog;
import android.os.*;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import app.hushgram.extension.instagram.direct.ChatAccounts;
import app.hushgram.extension.instagram.settings.V2;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.settings.PauseForTests;
import java.time.Duration;
import java.util.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

/** Walk a changing, paged grid through the actual jump, worker, dialog and grid adapter. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34,qualifiers="en-rUS-w540dp-h960dp-xhdpi")
public class UltimateFlowTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    public static final class Profile {
        public final RecyclerView grid;
        private final Activity activity;
        public Profile(Activity a,RecyclerView list){activity=a;grid=list;}
        public boolean isResumed(){return true;}
        public Activity getActivity(){return activity;}
    }
    static GridView find(View v){
        if(v instanceof GridView)return (GridView)v;
        if(v instanceof ViewGroup){
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++){
                GridView result=find(group.getChildAt(i));
                if(result!=null)return result;
            }
        }
        return null;
    }
    @Test public void pinnedAndPopularReelsAcrossDelayedPagesOpenInTimeOrder()throws Exception{
        PauseForTests.resume();
        try(var controller=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=controller.get();
            RecyclerView grid=new RecyclerView(a);
            Profile profile=new Profile(a,grid);
            List<String> ids=new ArrayList<>();
            long first=1540000000000000000L,step=86400000L<<23;
            for(int i=35;i>=0;i--)ids.add((first+i*step)+"_7");
            Collections.swap(ids,0,35);
            Collections.swap(ids,8,18);
            grid.tiles=id->new View(a);
            grid.reels.addAll(ids.subList(0,12));
            grid.atEnd=()->new Handler(Looper.getMainLooper()).postDelayed(()->{
                int from=grid.reels.size();if(from>=ids.size())return;
                grid.reels.addAll(ids.subList(from,Math.min(from+12,ids.size())));
                grid.bind();
            },300);
            FrameLayout screen=new FrameLayout(a);
            screen.addView(grid,1080,RecyclerView.ROW*RecyclerView.SHOWN_ROWS);
            a.setContentView(screen);grid.bind();
            var clock=Shadows.shadowOf(Looper.getMainLooper());clock.idle();
            View decor=a.getWindow().getDecorView();
            decor.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(1920,View.MeasureSpec.EXACTLY));
            decor.layout(0,0,1080,1920);
            ReelMenu.resumed(profile);
            assertTrue(ReelMenu.start(profile,a,ChatAccounts.active()));
            clock.idleFor(Duration.ofSeconds(45));
            Utils.awaitBackgroundTasksForTests();clock.idle();
            assertEquals(36,grid.reels.size());
            Dialog d=ShadowDialog.getLatestDialog();assertNotNull(d);assertTrue(d.isShowing());
            GridView result=find(d.getWindow().getDecorView());assertNotNull(result);
            assertEquals(36,result.getAdapter().getCount());
            for(int i=0;i<36;i++)assertEquals(first+step*i,result.getAdapter().getItemId(i));
            assertEquals("the native order stays intact",ids,grid.reels);
            d.dismiss();clock.idle();
            assertNull(result.getAdapter());
            V2.prefs(a).edit().putBoolean("sort",false).commit();
            assertFalse(ReelMenu.start(profile,a,ChatAccounts.active()));
            V2.prefs(a).edit().remove("sort").commit();
        }finally{ReelsJump.stop();}
    }
}

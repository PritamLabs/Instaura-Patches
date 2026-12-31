package app.hushgram.extension.instagram.settings;

import android.app.Activity;
import android.view.View;
import android.graphics.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import java.io.*;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=34,qualifiers="en-rUS-w390dp-h850dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UltimatePanelTest {
    @Rule public final SettingsContextRule settings=new SettingsContextRule();
    @Test public void renderLiveViewsAndExerciseControls() throws Exception{
        PauseForTests.resume();
        try(var owner=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=owner.get();
            QuickSheet q=new QuickSheet(a,new View(a),null);
            assertEquals(7,q.body.getChildCount());
            render(a,q.scroll,"Quick-Access",358);
            Studio studio=new Studio(a,null);
            assertTrue(studio.tabs.size()>0);
            studio.landscape.performClick();
            assertEquals(1,studio.landscape.scene);
            studio.landscape.palette(0);
            render(a,studio.body,"Themes",365);
            render(a,studio.body,"Themes-compact",288);
            assertTrue(studio.apply(Settings.GLASS_TAB_BAR,true,Settings.GLASS_TAB_BAR_LIQUID,true));
            for(int i=0;i<4;i++)assertTrue(studio.preset(i));
            assertEquals(38,(int)Settings.GLASS_TAB_BAR_BLUR_RADIUS.savedValue());
            assertFalse(studio.apply(Settings.GLASS_TAB_BAR,"invalid"));
            assertTrue(Settings.GLASS_TAB_BAR.savedValue());
            studio.collection(0);
            assertEquals(1,V2.prefs(a).getInt("companion",0));
            assertNotNull(app.hushgram.extension.instagram.cosmetics.Companion.choice(8));
            assertNull(app.hushgram.extension.instagram.cosmetics.Companion.choice(12));
            studio.collection(1);assertNotNull(app.hushgram.extension.instagram.cosmetics.Companion.choice(44));
            studio.collection(2);assertNotNull(app.hushgram.extension.instagram.cosmetics.Companion.choice(12));
            studio.collection(3);assertNull(app.hushgram.extension.instagram.cosmetics.Companion.choice(12));
            V2.prefs(a).edit().clear().commit();
        }
    }
    static void render(Activity a,View v,String filename,int width) throws IOException{
        int w=V2.dp(a,width);v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        int h=v.getMeasuredHeight();
        assertTrue(h>450);assertTrue(h<12000);v.layout(0,0,w,h);
        Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bitmap);c.drawColor(Color.BLACK);v.draw(c);
        String dir=System.getenv("INSTAURA_UI_RENDER");
        if(dir!=null){
            java.nio.file.Files.createDirectories(new File(dir).toPath());
            try(OutputStream stream=new FileOutputStream(new File(dir,filename+".png"))){
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,stream));
            }
        }
        bitmap.recycle();
    }
}

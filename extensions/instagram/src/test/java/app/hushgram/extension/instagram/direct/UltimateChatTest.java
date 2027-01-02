package app.hushgram.extension.instagram.direct;

import static org.junit.Assert.*;
import org.junit.*;
import java.util.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.app.*;
import android.view.*;
import android.graphics.*;
import java.io.*;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=34,qualifiers="en-rUS-w390dp-h850dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UltimateChatTest {
    @Rule public final SettingsContextRule settings=new SettingsContextRule();
    ChatHistory.Entry entry(String id,String type){
        return new ChatHistory.Entry(1,id,"","Sample",type,20,false);
    }
    @Test public void onlyMatchingTombstonesCountAndNothingEphemeralIsBuffered(){
        DeletedPage.Ledger ledger=new DeletedPage.Ledger();
        ledger.observe(Arrays.asList(entry("1","TEXT"),entry("2","RAVEN_MEDIA"),entry("3","EXPIRING_MEDIA")));
        assertEquals(1,ledger.loaded.size());assertTrue(ledger.deleted.isEmpty());
        ledger.observe(Collections.emptyList());assertTrue(ledger.deleted.isEmpty());
        ledger.observe(Arrays.asList(entry("2","UNSENT"),entry("3","DELETED")));assertTrue(ledger.deleted.isEmpty());
        ledger.observe(Collections.singletonList(entry("1","UNSENT")));
        assertEquals(1,ledger.deleted.size());assertEquals("Sample",ledger.deleted.get("1").text);
        ledger.clear();assertTrue(ledger.loaded.isEmpty());assertTrue(ledger.deleted.isEmpty());
        for(int i=0;i<130;i++)ledger.observe(Collections.singletonList(entry("key"+i,"AUDIO")));
        assertEquals(120,ledger.loaded.size());assertFalse(ledger.loaded.containsKey("key0"));
    }
    @Test public void deletingRequiresAnExplicitMatchingMarkerAndStaysInOneSession(){
        DeletedPage.Ledger ledger=new DeletedPage.Ledger();
        ledger.observe(Arrays.asList(entry("one","TEXT"),entry("two","TEXT"),entry("three","VIDEO")));
        ledger.observe(Arrays.asList(entry("one","message_deleted"),entry("unrelated","unsend")));
        assertEquals(1,ledger.deleted.size());
        assertTrue(ledger.loaded.containsKey("two"));
        ledger.clear();
        ledger.observe(Arrays.asList(entry("two","message_recalled"),entry("three","UNSENT")));
        assertTrue(ledger.deleted.isEmpty());
    }
    static class SimulatedRow {
        boolean A1P,A1R;
        Long A0b,A0c,A0d;
        String A1A;
    }
    @Test public void sessionReaderDistinguishesDeletionReasonsFromExpiredOrModeratedRows() throws Exception{
        SessionReader460 reader=new SessionReader460(SimulatedRow.class,null);
        SimulatedRow row=new SimulatedRow();
        assertEquals("TEXT",reader.classify(row,"TEXT"));
        assertFalse(SessionReader460.explicit(reader.classify(row,"PLACEHOLDER")));
        row.A1A="message_unsent";
        assertEquals("DELETED",reader.classify(row,"PLACEHOLDER"));
        row.A1A="expired";assertNull(reader.classify(row,"PLACEHOLDER"));
        row.A1A="unsupported";assertNull(reader.classify(row,"TEXT"));
        row.A1A=null;row.A1P=true;assertNull(reader.classify(row,"TEXT"));
        row.A1P=false;row.A1R=true;assertNull(reader.classify(row,"TEXT"));
        row.A1R=false;row.A0c=1000L;assertNull(reader.classify(row,"TEXT"));
        row.A0c=null;row.A0b=3L;assertNull(reader.classify(row,"TEXT"));
        row.A0b=null;row.A0d=2000L;assertNull(reader.classify(row,"TEXT"));
        row.A1A="unsent";assertNull(reader.classify(row,"PLACEHOLDER"));
        assertNull(reader.classify(new Object(),"TEXT"));
    }
    @Test public void composerButtonRespectsFixedRowsAndCannotDuplicate(){
        try(var controller=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=controller.get();
            android.widget.LinearLayout bar=new android.widget.LinearLayout(a);
            View input=new View(a),send=new View(a);
            bar.addView(input,520,86);bar.addView(send,80,86);a.setContentView(bar);
            bar.layout(0,0,680,86);input.layout(0,0,520,86);
            assertFalse(ChatToolkit.insert(bar,send));
            input.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0,86,1));
            assertTrue(ChatToolkit.insert(bar,send));assertEquals(3,bar.getChildCount());
            assertSame(send,bar.getChildAt(2));
            assertFalse(ChatToolkit.insert(bar,send));assertEquals(3,bar.getChildCount());
        }
    }
    @Test public void emptyAndToolkitRenderWithoutRealChats()throws Exception{
        PauseForTests.resume();
        try(var controller=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=controller.get();
            Dialog dialog=ChatToolkit.make(a,null);
            assertTrue((dialog.getWindow().getAttributes().flags&WindowManager.LayoutParams.FLAG_SECURE)!=0);
            render(((ViewGroup)dialog.findViewById(android.R.id.content)).getChildAt(0),420,0,"Toolkit");
            DeletedPage page=new DeletedPage(a,null);assertEquals(5,page.filters.getChildCount());
            render(page.body,730,1510,"Deleted");
            page.filters.getChildAt(2).performClick();assertEquals(2,page.filter);
        }
    }
    static void render(View v,int width,int height,String name)throws Exception{
        v.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height,height>0?View.MeasureSpec.EXACTLY:View.MeasureSpec.UNSPECIFIED));
        int h=v.getMeasuredHeight();assertTrue(h>400);
        v.layout(0,0,width,h);Bitmap bitmap=Bitmap.createBitmap(width,h,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bitmap);c.drawColor(Color.BLACK);v.draw(c);
        String dir=System.getenv("INSTAURA_UI_RENDER");
        if(dir!=null){
            java.nio.file.Files.createDirectories(new File(dir).toPath());
            try(FileOutputStream stream=new FileOutputStream(new File(dir,name+".png"))){
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,stream));
            }
        }
        bitmap.recycle();
    }
}

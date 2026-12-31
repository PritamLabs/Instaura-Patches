package app.hushgram.extension.instagram.reels;
import org.junit.*;
import static org.junit.Assert.*;
import java.util.*;
import android.app.Activity;
import android.widget.*;
import android.view.View;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Robolectric;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class) @Config(sdk=34)
public class UltimateGridTest {
    @Test public void reordersPinnedOverlappingPagesAndBindsClicksById(){
        OldestGrid grid=new OldestGrid();
        for(String value:new String[]{"900_7","10_7","400_7","10_8","abcdef","70_7","400_7","82_7"})
            assertTrue(grid.include(value,ReelsJump.madeAt(value),null));
        List<OldestGrid.Entry> rows=grid.ordered();
        assertEquals(5,rows.size());assertEquals("10_7",rows.get(0).id);
        OldestGrid.Rows adapter=new OldestGrid.Rows(null,rows);
        assertEquals(70,adapter.getItemId(1));assertEquals(82,adapter.getItemId(2));assertEquals(900,adapter.getItemId(4));
        assertEquals("400_7",adapter.getItem(3).id);
        assertThrows(UnsupportedOperationException.class,rows::clear);
    }
    @Test public void timestampWinsOverPopularityAndTieBreaksAreStable(){
        OldestGrid grid=new OldestGrid();
        for(int i=1;i<=OldestGrid.MAX_ROWS;i++)assertTrue(grid.include(i+"_8",OldestGrid.MAX_ROWS-i,null));
        assertFalse(grid.include("13000_8",2,null));assertTrue(grid.include("1_8",5,null));
        List<OldestGrid.Entry> rows=grid.ordered();
        assertEquals(OldestGrid.MAX_ROWS,rows.get(0).number);assertEquals(1,rows.get(rows.size()-1).number);
    }
    @Test public void onlyNativePairWithDistinctEnabledActions(){
        try(var owner=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=owner.get();LinearLayout list=new LinearLayout(a);list.setOrientation(LinearLayout.VERTICAL);
            for(String name:new String[]{"Latest ✓","Most viewed"}){
                TextView v=new TextView(a);v.setText(name);v.setOnClickListener(b->{});list.addView(v,220,48);
            }
            a.setContentView(list);list.measure(View.MeasureSpec.makeMeasureSpec(220,View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(96,View.MeasureSpec.EXACTLY));list.layout(0,0,220,96);
            ReelMenu.Pair pair=new ReelMenu.Pair();ReelMenu.collect(list,pair,0,new int[]{30});
            assertTrue(pair.valid(a));assertEquals(0,pair.selected);assertSame(list.getChildAt(0),pair.latest);assertSame(list.getChildAt(1),pair.views);
            pair.third=true;assertFalse(pair.valid(a));
            assertEquals(0,ReelMenu.kind("Open Latest post"));assertEquals(1,ReelMenu.kind("Latest"));
        }
    }
    @Test @Config(sdk=34,qualifiers="en-rUS-w390dp-h850dp-xhdpi")
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void nativeChoicesStayOnEitherSideOfOldest()throws Exception{
        try(var owner=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=owner.get();List<Integer> choices=new ArrayList<>();
            LinearLayout menu=ReelMenu.menu(a,0,90,choices::add);
            assertEquals(3,menu.getChildCount());
            int w=334,h=286;
            menu.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
            menu.layout(0,0,w,h);
            for(int i=0;i<3;i++){
                LinearLayout row=(LinearLayout)menu.getChildAt(i);
                assertEquals(new String[]{"Latest","Oldest","Most viewed"}[i],((TextView)row.getChildAt(0)).getText().toString());
                assertTrue(row.performClick());
            }
            assertEquals(Arrays.asList(0,1,2),choices);
            String dir=System.getenv("INSTAURA_UI_RENDER");
            if(dir!=null){
                java.nio.file.Files.createDirectories(new java.io.File(dir).toPath());
                android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(w,h,android.graphics.Bitmap.Config.ARGB_8888);
                android.graphics.Canvas c=new android.graphics.Canvas(b);c.drawColor(0xff191a1c);menu.draw(c);
                try(var out=new java.io.FileOutputStream(new java.io.File(dir,"Reels-Menu.png"))){
                    assertTrue(b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out));
                }
                b.recycle();
            }
        }
    }
    @Test public void strictCreatorRules(){
        assertEquals("abc.1",ProfileLibrary.user("@ABC.1"));assertNull(ProfileLibrary.user("../others"));
        Map<String,List<String>> rules=Collections.singletonMap("a",Arrays.asList("trip","car"));
        assertTrue(ProfileLibrary.matches(rules,"A","Road TRIP"));
        assertFalse(ProfileLibrary.matches(rules,"b","Road trip"));assertFalse(ProfileLibrary.matches(rules,null,"car"));
    }
}

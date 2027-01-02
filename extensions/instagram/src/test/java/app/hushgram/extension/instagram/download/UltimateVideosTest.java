/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.download;

import android.content.Context;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.settings.PauseForTests;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=34)
public class UltimateVideosTest {
    @Rule public final SettingsContextRule settings=new SettingsContextRule();
    private final String sample="123456789012345678_17";
    private final String address="https://scontent.cdninstagram.com/example.mp4?expires=123";
    String account;
    Context app;
    java.util.function.Supplier<String> previous;
    @Before public void start(){
        PauseForTests.resume();
        previous=DownloadHistory.accounts;
        app=RuntimeEnvironment.getApplication();DownloadHistory.accounts=()->"123";
        OnlineVideos.switched();account=OnlineVideos.account();
        Settings.DOWNLOAD_SKIP_SAVED.save(false);
    }
    @After public void stop(){
        OnlineVideos.switched();DownloadHistory.accounts=previous;
        app.getSharedPreferences("instaura_video_links",0).edit().clear().commit();
        Settings.DOWNLOAD_SKIP_SAVED.resetToDefault();
    }
    @Test public void recentWatchArmsReelsWhenBothLegacyOptionsAreOff(){
        try{
            Settings.VIEWING_HISTORY.save(false);Settings.REEL_DOWNLOAD_BUTTON.save(false);
            assertFalse(OnlineVideos.recording());
            OnlineVideos.enable(app,true,account,true);
            assertTrue(OnlineVideos.recording());assertTrue(ReelDownloadButton.on());
            assertFalse(ReelDownloadButton.iconOn());
            DownloadHistory.accounts=()->"456";
            assertFalse(OnlineVideos.recording());
        }finally{
            Settings.VIEWING_HISTORY.resetToDefault();Settings.REEL_DOWNLOAD_BUTTON.resetToDefault();
        }
    }
    @Test public void onlineModeKeepsOnlyTheIdTypeAndTimeAfterRestart(){
        assertFalse(OnlineVideos.enabled(app,false,account));
        OnlineVideos.enable(app,false,account,true);
        assertTrue(OnlineVideos.remember(app,account,sample,true,false,"",address));
        assertTrue(OnlineVideos.remember(app,account,sample,true,false,"",address));
        var rows=OnlineVideos.items(app,account,false);
        assertEquals(1,rows.size());assertEquals(address,OnlineVideos.stream(rows.get(0)));
        assertEquals(ExternalDownload.linkOfId(sample,true),rows.get(0).original());
        assertFalse(DownloadHistory.file(app).exists());
        for(var entry:app.getSharedPreferences("instaura_video_links",0).getAll().entrySet()){
            assertFalse(entry.getKey().contains("https"));
            assertTrue(entry.getValue() instanceof Long || entry.getValue() instanceof Boolean);
        }
        OnlineVideos.switched();
        rows=OnlineVideos.items(app,account,false);assertEquals(1,rows.size());
        assertNull(OnlineVideos.stream(rows.get(0)));assertNotNull(rows.get(0).original());
        OnlineVideos.clear(app,account,false);assertTrue(OnlineVideos.items(app,account,false).isEmpty());
    }
    @Test public void noAccountOrOtherAccountNeverSeesTheOriginal(){
        OnlineVideos.enable(app,false,account,true);
        assertTrue(OnlineVideos.remember(app,account,sample,false,false,"",address));
        var row=OnlineVideos.items(app,account,false).get(0);
        assertEquals(ExternalDownload.linkOfId(sample,false),row.original());
        DownloadHistory.accounts=()->"789";
        assertTrue(OnlineVideos.items(app,account,false).isEmpty());
        assertNull(OnlineVideos.stream(row));
        assertFalse(OnlineVideos.remember(app,account,sample,true,false,"",address));
        DownloadHistory.accounts=()->null;
        assertNull(OnlineVideos.account());assertTrue(OnlineVideos.items(app,null,true).isEmpty());
    }
    @Test public void watchedIsTransientAndUntrustedAddressesAreDiscarded(){
        OnlineVideos.enable(app,true,account,true);
        assertTrue(OnlineVideos.remember(app,account,sample,true,true,"","https://example.org/sample.mp4"));
        var rows=OnlineVideos.items(app,account,true);assertEquals(1,rows.size());
        assertNull(OnlineVideos.stream(rows.get(0)));
        assertNull(OnlineVideos.allowed("file:///sdcard/video.mp4"));
        assertNull(OnlineVideos.allowed("https://cdninstagram.com.example.org/bad"));
        assertNull(OnlineVideos.numeric("../123"));
        assertNull(OnlineVideos.numeric("0_17"));
        assertEquals(1,app.getSharedPreferences("instaura_video_links",0).getAll().size());
        OnlineVideos.enable(app,true,account,false);assertTrue(OnlineVideos.items(app,account,true).isEmpty());
        OnlineVideos.enable(app,true,account,true);
        for(int i=1;i<=255;i++)assertTrue(OnlineVideos.remember(app,account,String.valueOf(i),true,true,"",null));
        assertEquals(250,OnlineVideos.items(app,account,true).size());
        OnlineVideos.switched();assertTrue(OnlineVideos.items(app,account,true).isEmpty());
    }
}

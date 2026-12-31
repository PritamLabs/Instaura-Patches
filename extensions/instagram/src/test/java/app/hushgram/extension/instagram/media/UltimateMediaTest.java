package app.hushgram.extension.instagram.media;
import org.junit.Test;
import static org.junit.Assert.*;
public class UltimateMediaTest {
    @Test public void meteredAndUnknownLinksStayWithinBudget(){
        assertEquals(PlaybackQuality.P480,QualityChoice.smart(true,60000));
        assertEquals(PlaybackQuality.P720,QualityChoice.smart(false,0));
        assertEquals(PlaybackQuality.DATA_SAVER,QualityChoice.smart(true,420));
        assertEquals(PlaybackQuality.HIGHEST,QualityChoice.smart(false,60000));
    }
}

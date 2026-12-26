/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.feed;

import org.junit.Test;
import static org.junit.Assert.*;

public class FeedDoubleTapSkipTest {
    @Test public void retiredGestureCannotSeek() {
        assertFalse(FeedDoubleTapSkip.doubleTap(null, null));
        assertNull(FeedDoubleTapSkip.flashForTests());
    }
}

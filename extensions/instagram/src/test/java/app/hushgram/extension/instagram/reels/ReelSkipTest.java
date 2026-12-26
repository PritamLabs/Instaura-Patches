/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.reels;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReelSkipTest {
    @Test public void retiredGestureCannotSeek() {
        for (int value : new int[]{0,1,-1,2}) assertFalse(ReelSkip.skip(value));
    }
}

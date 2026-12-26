/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.feed;

import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

/** Retired extension ABI. No event interception, player references or overlays. */
public final class FeedDoubleTapSkip {
    private FeedDoubleTapSkip() {}
    public static boolean doubleTap(View frame, MotionEvent event) { return false; }
    public static Flash flash(FrameLayout video, int side, int seconds) { return null; }
    public static Flash flashForTests() { return null; }
    public static void resetForTests() {}
    public static final class Flash extends View {
        private Flash(android.content.Context context) { super(context); }
    }
}

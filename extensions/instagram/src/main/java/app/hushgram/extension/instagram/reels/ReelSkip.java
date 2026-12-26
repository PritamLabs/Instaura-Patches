/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.reels;

/** Disable the native gesture. Legacy entry points remain inert for binary compatibility. */
public final class ReelSkip {
    private ReelSkip() {}
    public static boolean skip(int answer) { return false; }
    public static void skipped(Object direction) {}
    public static float seconds(float answer) { return answer; }
    public static double secondsDouble(double answer) { return answer; }
    public static float edge(float answer) { return answer; }
    public static double edgeDouble(double answer) { return answer; }
    public static int longer(int answer) { return answer; }
}

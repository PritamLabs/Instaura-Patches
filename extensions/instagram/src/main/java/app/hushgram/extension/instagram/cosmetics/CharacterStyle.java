package app.hushgram.extension.instagram.cosmetics;

/** Stable InstaEclipse built-in design IDs. Removed styles and custom images are not exposed. */
public enum CharacterStyle {
    OFF(0, "Instagram default"),
    DUCK(1, "Duck"),
    CAT(2, "Cat"),
    ANIME(3, "Anime"),
    SNAIL(4, "Snail"),
    CUTE(5, "Cute"),
    GLASS(6, "Liquid glass"),
    GAMING(7, "Arcade"),
    ROCKET(8, "Rocket"),
    FISH(9, "Fish"),
    AURORA(10, "Aurora"),
    HEARTBEAT(11, "Heartbeat"),
    COMET(12, "Comet"),
    THREAD(13, "Needle and thread"),
    WEB(14, "Web"),
    OOZE(15, "Black ooze"),
    KATANA(16, "Katana"),
    CHASE(17, "Reaper"),
    STRETCH(18, "Stretchy label"),
    CHARGE(19, "Charge"),
    JORDAN(21, "Jordan"),
    PALESTINE(22, "Palestine"),
    FRANCE(23, "France"),
    UK(24, "United Kingdom"),
    ENGLAND(25, "England"),
    RUSSIA(26, "Russia"),
    INDIA(27, "India"),
    NINJA(28, "Ninja"),
    SEA(29, "Sea friend"),
    MIC_DROP(38, "Mic Drop"),
    STORM_KEYS(39, "Storm Keys"),
    ORBIT(40, "Orbit"),
    PAPER_PLANE(41, "Paper Plane"),
    LOWRIDER(42, "Lowrider"),
    CAIRO_ROCK(43, "Cairo Rock"),
    BLACK_ROSE(44, "Black Rose"),
    PHOENIX(45, "Phoenix");

    public final int sourceId;
    public final String label;
    CharacterStyle(int id, String label) { this.sourceId = id; this.label = label; }
    public boolean available() { return this != OFF && SeekBarArt.available(sourceId); }
}

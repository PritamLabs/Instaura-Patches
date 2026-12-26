package app.hushgram.extension.instagram.cosmetics;
public enum WallpaperStyle {
    OFF(0,"Original HushGram"),
    BOKEH(1000,"Bokeh"),
    BUBBLES(1001,"Bubbles"),
    CAUSTICS(1002,"Caustics"),
    CODERAIN(1003,"Coderain"),
    DUNES(1004,"Dunes"),
    EMBERS(1005,"Embers"),
    FIREFLIES(1007,"Fireflies"),
    GEODRIFT(1008,"Geodrift"),
    HORIZON(1009,"Horizon"),
    INK(1010,"Ink"),
    LAVA(1011,"Lava"),
    LIQUID(1012,"Liquid"),
    METEORS(1013,"Meteors"),
    NEBULA(1014,"Nebula"),
    NORTHERN(1015,"Northern"),
    RAIN(1016,"Rain"),
    SAKURA(1017,"Sakura"),
    SILK(1018,"Silk"),
    SNOW(1019,"Snow"),
    STARFIELD(1020,"Starfield"),
    SUNSET(1021,"Sunset"),
    TOPO(1022,"Topo"),
    WAVES(1023,"Waves");
    public final int key; public final String label;
    WallpaperStyle(int key,String label){this.key=key;this.label=label;}
}

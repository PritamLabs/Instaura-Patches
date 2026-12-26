package app.hushgram.extension.instagram.cosmetics;

/** Original InstaEclipse story/typing look modes. */
public enum CosmeticLook {
    LIT(0,"Lit 3D"), FLAT(1,"Flat colours"), ORIGINAL(2,"Original HushGram");
    public final int id;
    public final String label;
    CosmeticLook(int id,String label){this.id=id;this.label=label;}
}

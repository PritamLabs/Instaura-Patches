/* Derived from InstaEclipse v1.0.0, GPL-3.0-only; see cosmetics-upstream licenses. */
package app.hushgram.extension.instagram.cosmetics;

import androidx.annotation.Nullable;

/**
 * Small-size rings (feed avatars, under about 48 dp): the same character as the full ring in
 * {@code ScenesA..D}, drawn as one bold sticker hero with a thick dark outline on a plain two
 * colour band. Fine details (patterns, faces, small props) are left out so the silhouette reads.
 */
final class ScenesSmall {

    private ScenesSmall() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 21: return JordanScene.SMALL;
            default:
                String r = ScenesSmallA.ring(style);
                if (r == null) r = ScenesSmallB.ring(style);
                return r;
        }
    }

    /** Helpers for the small rings, on top of {@code RING_LIB}. Units: strokes. */
    static final String LIB = "const float3 INK = float3(0.06, 0.05, 0.07);\n" +
"// Plain band: alternating a/b cells (n of them round the ring, or 1 for one colour),\n" +
"// with a dark rim so it holds on any photo and page.\n" +
"float4 sBand(float2 p, float3 a, float3 b, float n) {\n" +
"    float id;\n" +
"    float2 g = cells(p, n, 0.0, id);\n" +
"    float4 c = over(float4(0.0), INK, fill(abs(rv(p)) - 0.72) * 0.9);\n" +
"    return over(c, mod(id, 2.0) < 0.5 ? a : b, band(p));\n" +
"}\n" +
"// The frame of the hero riding the ring at turn a: x forward, y up towards the photo,\n" +
"// in units of k strokes; y = 0 is the band's centre line.\n" +
"float2 sAt(float2 p, float a, float k) {\n" +
"    float2 q = at(p, a);\n" +
"    return float2(q.x, -q.y) / k;\n" +
"}\n" +
"// A sticker part: thick outline then the flat colour. d is in hero units, k = hero scale.\n" +
"float4 sInk(float4 c, float d, float k) { return over(c, INK, fill(d * k - 0.38)); }\n" +
"float4 sCol(float4 c, float d, float k, float3 col) { return over(c, col, fill(d * k)); }\n" +
"// Outline and colour in one go, for a single-colour shape.\n" +
"float4 sPart(float4 c, float d, float k, float3 col) { return sCol(sInk(c, d, k), d, k, col); }\n";

}

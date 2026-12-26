/* Derived from InstaEclipse v1.0.0, GPL-3.0-only; see cosmetics-upstream licenses. */
package app.hushgram.extension.instagram.cosmetics;

import androidx.annotation.Nullable;

/** Small-size rings for characters 1-14, see {@link ScenesSmall}. */
final class ScenesSmallA {

    private ScenesSmallA() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 1: return DUCK;
            case 2: return CAT;
            case 9: return FISH;
            default: return null;
        }
    }

    // Duck: one yellow duckling bobbing round on pond water.
    static final String DUCK = "// Duck: a duckling sticker paddling on the bottom arc, always upright; the water band runs past it.\n" +
"float3 duckSh(float3 lo, float3 hi, float2 e) {\n" +
"    float3 n = normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.1));\n" +
"    float l = clamp(dot(n, normalize(float3(-0.55, 0.6, 0.6))), 0.0, 1.0);\n" +
"    return mix(lo, hi, l);\n" +
"}\n" +
"float4 ring(float2 p) {\n" +
"    // Water band: two teal tones running round, a bevel highlight on its upper edge.\n" +
"    float id;\n" +
"    float v = rv(p);\n" +
"    cells(p, fit(3.0), uT / 12.0, id);\n" +
"    float4 c = over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9);\n" +
"    float3 w = mod(id, 2.0) < 0.5 ? float3(0.16, 0.5, 0.6) : float3(0.3, 0.68, 0.78);\n" +
"    w = mix(w, float3(0.08, 0.32, 0.42), smoothstep(0.1, 0.5, v) * 0.6);\n" +
"    c = over(c, w, band(p));\n" +
"    c = over(c, float3(0.85, 0.97, 1.0), fill(abs(v + 0.28) - 0.09) * band(p) * 0.6);\n" +
"    float k = 4.0;\n" +
"    float g = (0.5 + 0.05 * sin(uT * TAU / 12.0)) * TAU;\n" +
"    float2 ctr = float2(sin(g), -cos(g)) * (uR - 0.55 * uW);\n" +
"    float2 q = (p - ctr) / (k * uW);\n" +
"    q.y = -q.y;\n" +
"    q.y -= 0.03 * sin(uT * TAU / 1.5);\n" +
"    q = rot(q, 0.06 * sin(uT * TAU / 3.0));\n" +
"    float2 bc = float2(-0.08, 0.22), br = float2(0.5, 0.3), hc = float2(0.26, 0.62);\n" +
"    float body = sdEllipse(q - bc, br);\n" +
"    float tail = sdEllipse(rot(q - float2(-0.52, 0.34), -0.7), float2(0.15, 0.07));\n" +
"    float head = sdCircle(q - hc, 0.26);\n" +
"    float d = smin(smin(body, head, 0.1), tail, 0.06);\n" +
"    float bk = sdEllipse(q - float2(0.56, 0.56), float2(0.18, 0.08));\n" +
"    c = sInk(c, min(d, bk), k);\n" +
"    float3 lo = float3(0.93, 0.56, 0.06), hi = float3(1.0, 0.92, 0.42);\n" +
"    c = sCol(c, d, k, duckSh(lo, hi, clamp(head < body ? (q - hc) / 0.26 : (q - bc) / br, -1.0, 1.0)));\n" +
"    c = sCol(c, max(sdEllipse(rot(q - float2(-0.16, 0.26), 0.2), float2(0.28, 0.13)), d), k, duckSh(lo * 0.92, hi * 0.95, (q - float2(-0.16, 0.3)) / float2(0.28, 0.13)));\n" +
"    c = sCol(c, bk, k, duckSh(float3(0.85, 0.32, 0.04), float3(1.0, 0.62, 0.3), (q - float2(0.56, 0.58)) / float2(0.18, 0.08)));\n" +
"    c = sCol(c, sdCircle(q - float2(0.33, 0.68), 0.055), k, INK);\n" +
"    c = over(c, float3(1.0), fill((length((q - float2(0.17, 0.75)) / float2(1.3, 1.0)) - 0.07) * k) * 0.85);\n" +
"    // The water line: the band laps over the bottom of the body, with a little wake behind.\n" +
"    float wl = fill((q.y - 0.02 - 0.02 * sin(q.x * 18.0 - uT * TAU / 1.5)) * k) * fill(d * k - 0.4);\n" +
"    c = over(c, w * 0.95, wl * 0.85);\n" +
"    c = over(c, float3(0.9, 0.98, 1.0), fill((abs(q.y - 0.05 + 0.25 * (q.x + 0.6)) - 0.025) * k) * step(q.x, -0.62) * step(-1.1, q.x) * 0.8);\n" +
"    return c;\n" +
"}\n";

    // Cat: the seek bar's black cat (ScenesA.CAT_WALK), a little bigger against the stroke so it reads at feed size.
    static final String CAT_BODY = "float4 ring(float2 p) {\n" +
"    // At feed size it stays upright: it walks to and fro along the bottom arc and turns round\n" +
"    // at each end, a whole number of steps each way so the loop has no seam.\n" +
"    const float K = 4.6;\n" +
"    float leg = uT / 6.0, ph = fract(leg), dir = mod(floor(leg), 2.0) < 0.5 ? 1.0 : -1.0;\n" +
"    float hd = 0.5 + 0.09 * dir * (2.0 * ph - 1.0);\n" +
"    float steps = max(2.0, floor(0.18 * ringLen() * K / 10.5 + 0.5));\n" +
"    float4 c = catBand(p, hd, 7.2 / K, K);\n" +
"    float2 a = at(p, hd);\n" +
"    float2 q = float2(a.x * dir, -(a.y + 0.3)) * K;\n" +
"    return catDraw(c, q, leg * steps, K / uW);\n" +
"}\n";

    static final String CAT = ScenesA.CAT_WALK + CAT_BODY;

    // Fish: one kohaku koi (white with a red patch) swimming round a teal pond band, tail swaying.
    static final String FISH = "float4 ring(float2 p) {\n" +
"    // Teal pond band, bevel-lit from the top left, a sun glint running round.\n" +
"    float v = rv(p);\n" +
"    float2 nr = p / max(length(p), 1.0);\n" +
"    float lf = dot(nr, normalize(float2(-0.55, -0.83)));\n" +
"    float id;\n" +
"    float2 g = cells(p, fit(3.0), 0.0, id);\n" +
"    float3 bc = mod(id, 2.0) < 0.5 ? float3(0.08, 0.3, 0.3) : float3(0.16, 0.44, 0.4);\n" +
"    bc *= 0.85 + 0.25 * lf * clamp(v * 2.0, -1.0, 1.0);\n" +
"    bc += float3(0.8, 1.0, 0.9) * fill(abs(v - 0.3 * lf) - 0.07) * 0.22;\n" +
"    float4 c = over(over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9), bc, band(p));\n" +
"    // One kohaku koi, one lap in 12 s, lit from the top left of the screen.\n" +
"    float k = 3.2;\n" +
"    float pos = uT / 12.0;\n" +
"    float2 q = sAt(p, pos, k) - float2(0.0, 0.22);\n" +
"    if (abs(q.x) > 1.4 || abs(q.y) > 0.8) return c;\n" +
"    float ga = pos * TAU;\n" +
"    float2 Ls = normalize(float2(-0.55, -0.83));\n" +
"    float2 Lq = float2(dot(Ls, float2(cos(ga), sin(ga))), -dot(Ls, float2(sin(ga), -cos(ga))));\n" +
"    float w = 0.5 * sin(uT * TAU);\n" +
"    q.y -= w * (0.25 - q.x) * (0.25 - q.x) * 0.35;\n" +
"    float b = smin(sdEllipse(q - float2(0.22, 0.0), float2(0.38, 0.21)), sdEllipse(q - float2(-0.22, 0.0), float2(0.46, 0.15)), 0.15);\n" +
"    float tail = sdEllipse(q - float2(-0.74, 0.04 * w), float2(0.16, 0.22));\n" +
"    float fins = sdEllipse(rot(float2(q.x - 0.1, abs(q.y) - 0.22), -0.5), float2(0.15, 0.08));\n" +
"    float d = min(b, min(tail, fins));\n" +
"    // its shadow on the pond floor, away from the light\n" +
"    c = over(c, float3(0.0, 0.06, 0.07), fill(sdEllipse(q + Lq * 0.16, float2(0.62, 0.2)) * k) * 0.35);\n" +
"    c = sInk(c, d, k);\n" +
"    float sh = clamp(0.5 - dot(q / float2(0.6, 0.21), Lq) * 0.4, 0.0, 1.0);\n" +
"    c = sCol(c, min(tail, fins), k, mix(float3(1.0, 0.98, 0.94), float3(0.72, 0.74, 0.76), sh) * 0.95);\n" +
"    c = sCol(c, b, k, mix(float3(1.0, 0.99, 0.95), float3(0.7, 0.72, 0.74), sh));\n" +
"    c = sCol(c, max(b + 0.03, min(sdEllipse(q - float2(0.3, 0.03), float2(0.15, 0.3)), sdEllipse(q - float2(-0.2, -0.04), float2(0.12, 0.3)))), k, mix(float3(1.0, 0.36, 0.16), float3(0.66, 0.14, 0.06), sh));\n" +
"    // one wet highlight along the spine on the lit side\n" +
"    float2 hp = q - float2(0.12, 0.07 * sign(Lq.y + 0.001));\n" +
"    c = sCol(c, max(sdEllipse(hp, float2(0.3, 0.045)), b + 0.04), k, float3(1.0));\n" +
"    return c;\n" +
"}\n";

}

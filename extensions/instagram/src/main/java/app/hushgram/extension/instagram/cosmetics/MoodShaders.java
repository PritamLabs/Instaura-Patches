/* Derived from InstaEclipse v1.0.0, Copyright 2024-2026 ReSo7200 and InstaEclipse contributors. GPL-3.0-only. Adapted for HushGram Cosmetics Edition. */
package app.hushgram.extension.instagram.cosmetics;

/**
 * The eight music moods the {@link VibeShaders} characters live in: each mood's ribbon, backdrop and
 * like scene ({@code uScene} = 1, {@code uHold} = 0..1 through the like), with a {@code //@scene}
 * mark where the vibe puts its character. {@link #MLIB} is the shared chibi body the vibes are built on.
 */
final class MoodShaders {

    private MoodShaders() {}

    /** A chibi body standing on y = 0, facing +x (the near side is +z), and its face. */
    static final String MLIB = 
            "float3 C = float3(0.2, 11.6, 0.0);                    // the head's centre\n" +
            "float swing() { return sin(uScene > 0.5 ? uHold * 18.0 : uStep * 0.9) * uPlay; }\n" +
            "float legs(float3 p, float sw) {\n" +
            "    float s = sw * (p.z > 0.0 ? 1.0 : -1.0);\n" +
            "    float3 q = float3(p.x, p.y, abs(p.z));\n" +
            "    float3 ft = float3(1.2 * s, 0.75 + max(0.0, s) * 0.9, 1.0);\n" +
            "    float b = cap(q, float3(0.0, 4.2, 0.95), ft, 0.95, 0.78);\n" +
            "    return min(b, ell(q - ft - float3(0.5, -0.2, 0.0), float3(1.25, 0.6, 0.78)));\n" +
            "}\n" +
            "float torso(float3 p) { return ell(p - float3(0.0, 6.4, 0.0), float3(2.3, 2.9, 2.25)); }\n" +
            "float arm(float3 p, float3 sh, float3 hd) { return min(cap(p, sh, hd, 0.74, 0.6), length(p - hd) - 0.7); }\n" +
            "float head(float3 p) { return ell(p - C, float3(3.1, 3.25, 3.05)); }\n" +
            "float person(float3 p, float sw, float3 hn, float3 hf) {\n" +
            "    float b = smin(legs(p, sw), torso(p), 0.6);\n" +
            "    b = smin(b, min(arm(p, float3(0.0, 8.0, 1.9), hn), arm(p, float3(0.0, 8.0, -1.9), hf)), 0.35);\n" +
            "    b = smin(b, cap(p, float3(0.0, 8.6, 0.0), float3(0.1, 9.4, 0.0), 0.9, 0.9), 0.4);   // the neck\n" +
            "    return min(b, head(p));\n" +
            "}\n" +
            "// Which part a surface point is on: 0 head, 1 legs, 2 shoes, 3 body or arms, 4 hands.\n" +
            "float part(float3 p, float sw, float3 hn, float3 hf) {\n" +
            "    if (head(p) < 0.12 || p.y > 9.0 && length(p.xz) < 1.1) return 0.0;\n" +
            "    if (min(length(p - hn), length(p - hf)) < 0.8) return 4.0;\n" +
            "    if (p.y < 1.6 && legs(p, sw) < 0.12) return 2.0;\n" +
            "    if (p.y < 4.2 && legs(p, sw) < 0.14) return 1.0;\n" +
            "    return 3.0;\n" +
            "}\n" +
            "// The face on the head: big eyes, brows, a mouth. smile 0..1, browc the brow colour.\n" +
            "float3 face(float3 p, float3 skin, float smile, float3 browc) {\n" +
            "    float3 e = p - C;\n" +
            "    if (e.x < 1.4) return skin;\n" +
            "    float2 f = float2(e.y, abs(e.z));\n" +
            "    float bl = mix(1.0, 0.12, uBlink);\n" +
            "    float2 eo = (f - float2(0.2, 1.15)) / float2(0.7 * bl, 0.5);\n" +
            "    if (dot(eo, eo) < 1.0) {\n" +
            "        float2 hl = (f - float2(0.42, 1.02)) / float2(0.2, 0.16);\n" +
            "        return dot(hl, hl) < 1.0 && bl > 0.5 ? float3(1.0) : float3(0.07, 0.06, 0.07);\n" +
            "    }\n" +
            "    if (abs(f.y - 1.15) < 0.55 && abs(e.y - 1.15 + 0.12 * (f.y - 1.15)) < 0.13) return browc;\n" +
            "    float my = -1.25 - smile * 0.35 * (1.0 - sq(e.z / 0.75));\n" +
            "    if (abs(e.z) < 0.75 && abs(e.y - my) < 0.1 + 0.1 * smile * (1.0 - abs(e.z) / 0.75)) return float3(0.36, 0.12, 0.12);\n" +
            "    if (abs(e.z) < 0.28 && abs(e.y + 0.45) < 0.28 && e.x > 2.85) return skin * 0.9;          // the nose\n" +
            "    float2 ch = (f - float2(-0.6, 1.7)) / float2(0.5, 0.45);\n" +
            "    return dot(ch, ch) < 1.0 ? mix(skin, float3(0.95, 0.55, 0.5), 0.25) : skin;\n" +
            "}\n" +
            "float4 hoodie(float3 p, float3 c) {                  // a soft cotton look with a pocket seam\n" +
            "    float3 q = c * (0.92 + 0.08 * noise(p.xy * 3.0 + p.z));\n" +
            "    if (p.x > 1.6 && abs(p.y - 5.2) < 0.08 && abs(p.z) < 1.4) q *= 0.7;\n" +
            "    return float4(q, 0.12);\n" +
            "}\n" +
            "float4 limbs(float k, float3 skin, float3 pants, float3 shoe) {   // hands, legs and shoes; a < 0 for the body\n" +
            "    if (k > 3.5) return float4(skin, 0.25);\n" +
            "    if (k > 1.5 && k < 2.5) return float4(shoe, 0.4);\n" +
            "    if (k > 0.5 && k < 1.5) return float4(pants, 0.15);\n" +
            "    return float4(-1.0);\n" +
            "}\n" +
            "float3 shade(float3 c, float3 p, float n) { return c * (1.0 - n + n * noise(p.xy * 7.0 + p.z * 3.0)); }\n" +
            "float4 page(float2 p, float2 c, float a, float s) {   // a little notebook page, ruled, turned by a\n" +
            "    float2 q = rot(p - c, a) / s;\n" +
            "    float d = box2(q, float2(1.0, 1.3), 0.08) * s;\n" +
            "    float3 pc = float3(0.98, 0.97, 0.92);\n" +
            "    if (abs(fract(q.y * 1.6) - 0.5) < 0.08 && abs(q.x) < 0.9) pc = float3(0.55, 0.68, 0.92);\n" +
            "    if (abs(q.x + 0.62) < 0.05) pc = float3(0.90, 0.35, 0.35);\n" +
            "    return ink(pc * (0.85 + 0.15 * q.y), cov(d));\n" +
            "}\n";

    // ---- 1. Mic: a ruled notebook ribbon; the like drops a mic and pages fly up -----------------

    private static final String MIC = 
            "float3 ribbon(float x, float v) {                     // a ruled notebook page\n" +
            "    float3 c = float3(0.98, 0.97, 0.93);\n" +
            "    if (abs(fract(v * 3.0) - 0.5) < 0.06) c = float3(0.50, 0.65, 0.92);\n" +
            "    if (abs(fract(x / 24.0) - 0.1) < 0.012) c = float3(0.92, 0.32, 0.34);\n" +
            "    return c;\n" +
            "}\n" +
            "//@scene\n" +
            "float4 front(float2 p, float k) {\n" +
            "    float4 col = float4(0.0);\n" +
            "    if (uScene < 0.5) return col;\n" +
            "    float f = span(k, 0.34, 0.52);                                            // the mic falls\n" +
            "    if (k > 0.33 && k < 0.56) {\n" +
            "        float2 m = float2(4.4, mix(10.5, 0.9, f * f));\n" +
            "        float2 q = rot(p - m, -0.4 - 2.6 * f);\n" +
            "        float d = min(seg2(q, float2(0.0, -1.4), float2(0.0, 0.4), 0.38), length(q - float2(0.0, 0.9)) - 0.7);\n" +
            "        col = over(ink(length(q - float2(0.0, 0.9)) < 0.75 ? float3(0.72, 0.74, 0.77) : float3(0.12, 0.12, 0.13), cov(d)), col);\n" +
            "    }\n" +
            "    float w = span(k, 0.5, 0.85);                                             // the shockwave on the ground\n" +
            "    if (w > 0.0 && w < 1.0) {\n" +
            "        float2 g = (p - float2(4.4, 0.4)) / float2(1.0, 0.28);\n" +
            "        float r = abs(length(g) - 2.0 - 16.0 * w) - 0.5 - 1.2 * w;\n" +
            "        col = over(ink(float3(1.0, 0.95, 0.85), cov(r * 0.5) * (1.0 - w) * 0.9), col);\n" +
            "        float r2 = abs(length(g) - 1.0 - 9.0 * w) - 0.3;\n" +
            "        col = over(ink(float3(1.0), cov(r2 * 0.5) * (1.0 - w) * 0.6), col);\n" +
            "    }\n" +
            "    for (int i = 0; i < 5; i++) {                                              // notebook pages fly up\n" +
            "        float fi = float(i), t = span(k, 0.5 + fi * 0.03, 1.0);\n" +
            "        if (t <= 0.0) continue;\n" +
            "        float side = mod(fi, 2.0) * 2.0 - 1.0;\n" +
            "        float2 c = float2(4.4 + side * (3.0 + 2.2 * fi) * easeOut(t), 1.0 + (6.0 + 3.0 * fi) * easeOut(t) - 6.0 * t * t);\n" +
            "        float4 pg = page(p, c, side * (1.0 + fi) * t * 4.0, 1.1 + 0.15 * fi);\n" +
            "        col = over(pg * (1.0 - span(t, 0.75, 1.0)), col);\n" +
            "    }\n" +
            "    return col;\n" +
            "}\n" +
            "float4 back(float2 p, float k) { return float4(0.0); }\n";

    // ---- 2. Keys: piano keys and a rain cloud ---------------------------------------------------

    private static final String KEYS = 
            "float3 ribbon(float x, float v) {                     // piano keys\n" +
            "    float w = fract(x / 2.2), o = mod(floor(x / 2.2), 7.0);\n" +
            "    float3 c = float3(0.95, 0.94, 0.91) * (0.9 + 0.1 * v);\n" +
            "    if (w < 0.05) c = float3(0.35);\n" +
            "    if (v < 0.6 && (w > 0.7 && o != 2.0 && o != 6.0 || w < 0.3 && o != 0.0 && o != 3.0)) c = float3(0.07) + 0.12 * (1.0 - v / 0.6);\n" +
            "    return c;\n" +
            "}\n" +
            "//@scene\n" +
            "float cloud(float2 p) {\n" +
            "    float d = length((p - float2(0.0, 0.0)) / float2(1.0, 0.8)) - 3.0;\n" +
            "    d = smin(d, length(p - float2(-3.6, -0.8)) - 2.2, 1.0);\n" +
            "    d = smin(d, length(p - float2(3.8, -0.6)) - 2.5, 1.0);\n" +
            "    d = smin(d, length(p - float2(1.6, 1.6)) - 2.2, 1.0);\n" +
            "    return min(d, box2(p - float2(0.0, -1.8), float2(6.0, 1.0), 1.0));\n" +
            "}\n" +
            "float4 back(float2 p, float k) {\n" +
            "    float a = smoothstep(0.0, 0.25, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float4 col = float4(0.0);\n" +
            "    float2 kp = p - float2(0.0, 0.0);                               // a keyboard rising behind, keys pressed in turn\n" +
            "    float rise = easeOut(span(k, 0.0, 0.35));\n" +
            "    if (abs(kp.x) < 15.0 && kp.y < 5.0 * rise && kp.y > 0.0) {\n" +
            "        float w = fract((kp.x + 15.0) / 2.0), n = floor((kp.x + 15.0) / 2.0), o = mod(n, 7.0);\n" +
            "        float press = exp(-sq((k * 22.0 - n) * 0.8)) * step(0.3, k);\n" +
            "        float3 c = float3(0.94) * (1.0 - 0.25 * press);\n" +
            "        if (w < 0.07) c = float3(0.30);\n" +
            "        if (kp.y > 2.0 * rise && (w > 0.7 && o != 2.0 && o != 6.0 || w < 0.3 && o != 0.0 && o != 3.0)) c = float3(0.06);\n" +
            "        col = ink(c, a);\n" +
            "    }\n" +
            "    float2 cp = p - float2(mix(-4.0, 2.0, k), mix(28.0, 24.0, easeOut(span(k, 0.0, 0.4))));\n" +
            "    float cd = cloud(cp);\n" +
            "    float3 cc = mix(float3(0.42, 0.44, 0.48), float3(0.22, 0.23, 0.26), sat(0.5 - cp.y / 6.0));\n" +
            "    col = over(ink(cc * (0.92 + 0.08 * fbm(cp * 0.6)), cov(cd) * a), col);\n" +
            "    if (p.y < 22.0 && p.y > 1.0 && abs(p.x - cp.x) < 7.0) {     // rain from the cloud\n" +
            "        float rx = fract((p.x + p.y * 0.18) * 0.7), ry = fract(p.y * 0.12 + uT * 2.2 + h1(floor((p.x + p.y * 0.18) * 0.7)));\n" +
            "        float dr = step(abs(rx - 0.5), 0.05) * step(ry, 0.25);\n" +
            "        col = over(ink(float3(0.75, 0.82, 0.95), dr * a * span(k, 0.15, 0.3) * 0.7), col);\n" +
            "    }\n" +
            "    return col;\n" +
            "}\n" +
            "float4 front(float2 p, float k) { return float4(0.0); }\n";

    // ---- 3. Space: a rocket and planets ---------------------------------------------------------

    private static final String SPACE = 
            "float3 ribbon(float x, float v) {                     // a starfield, deep blue into violet\n" +
            "    float3 c = mix(float3(0.05, 0.07, 0.22), float3(0.28, 0.10, 0.42), sat(0.5 + 0.5 * sin(x * 0.08)));\n" +
            "    float2 g = floor(float2(x * 1.4, v * 5.0)), f = fract(float2(x * 1.4, v * 5.0)) - 0.5;\n" +
            "    float h = h2(g);\n" +
            "    if (h > 0.82) c += float3(1.0, 0.95, 0.85) * smoothstep(0.22, 0.0, length(f * float2(1.0, 1.4))) * (0.6 + 0.4 * sin(uT * 3.0 + h * 40.0));\n" +
            "    return c;\n" +
            "}\n" +
            "//@scene\n" +
            "float4 planet(float2 p, float2 c, float r, float3 a, float3 b, float ring) {\n" +
            "    float2 q = p - c;\n" +
            "    float4 col = float4(0.0);\n" +
            "    float2 rq = rot(q, 0.35) / float2(1.0, 0.28);\n" +
            "    float rd = abs(length(rq) - r * 1.65) - r * 0.25;\n" +
            "    if (ring > 0.5 && rq.y > 0.0) col = over(ink(float3(0.95, 0.82, 0.60), cov(rd * 0.28) * 0.9), col);\n" +
            "    float d = length(q) - r;\n" +
            "    float3 pc = mix(a, b, 0.5 + 0.5 * sin(rot(q, 0.35).y * 2.2 + fbm(q * 0.5) * 2.0));\n" +
            "    pc *= 0.55 + 0.6 * sat(dot(normalize(float3(q / r, sqrt(sat(1.0 - dot(q, q) / (r * r))))), normalize(float3(-0.6, 0.6, 0.5))));\n" +
            "    col = over(col, ink(pc, cov(d)));\n" +
            "    if (ring > 0.5 && rq.y <= 0.0) col = over(ink(float3(0.95, 0.82, 0.60), cov(rd * 0.28) * 0.9), col);\n" +
            "    return col;\n" +
            "}\n" +
            "float4 back(float2 p, float k) {\n" +
            "    float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float4 col = float4(0.0);\n" +
            "    float2 g = floor(p * 0.8), f = fract(p * 0.8) - 0.5;                    // stars\n" +
            "    float h = h2(g + 7.0);\n" +
            "    if (h > 0.93 && p.y > 4.0 && abs(p.x) < 15.0 && p.y < 28.0) col = light(float3(1.0, 0.95, 0.8) * smoothstep(0.25, 0.0, length(f)) * a * (0.5 + 0.5 * sin(uT * 4.0 + h * 50.0)));\n" +
            "    float r1 = easeOut(span(k, 0.05, 0.4));\n" +
            "    col = over(planet(p, float2(-9.5, 6.0 + 13.0 * r1), 3.6, float3(0.92, 0.62, 0.35), float3(0.70, 0.36, 0.22), 1.0) * a, col);\n" +
            "    float r2 = easeOut(span(k, 0.15, 0.5));\n" +
            "    col = over(planet(p, float2(10.0, 8.0 + 15.0 * r2), 2.0, float3(0.45, 0.70, 0.95), float3(0.25, 0.40, 0.80), 0.0) * a, col);\n" +
            "    return col;\n" +
            "}\n" +
            "float4 front(float2 p, float k) {                     // a little rocket takes off past the character\n" +
            "    if (uScene < 0.5) return float4(0.0);\n" +
            "    float t = span(k, 0.3, 0.95);\n" +
            "    if (t <= 0.0 || t >= 1.0) return float4(0.0);\n" +
            "    float2 c = float2(6.5 + 4.0 * t, -2.0 + 34.0 * t * t);\n" +
            "    float2 q = rot(p - c, 0.15);\n" +
            "    float4 col = float4(0.0);\n" +
            "    float fl = length((q - float2(0.0, -3.4)) / float2(0.7, 2.0 + 0.4 * sin(uT * 40.0))) - 1.0;\n" +
            "    col = over(light(float3(1.6, 0.8, 0.25) * smoothstep(0.6, -0.4, fl)), col);\n" +
            "    float body = max(length(q / float2(1.0, 2.6)) - 1.0, -q.y - 1.6) * 1.0;\n" +
            "    float fin = max(tri2(float2(abs(q.x) - 0.9, q.y + 1.6), 0.7, 1.3), -abs(q.x) + 0.6);\n" +
            "    float3 bc = float3(0.93, 0.93, 0.95) * (0.75 + 0.35 * sat(0.6 - q.x));\n" +
            "    if (q.y > 1.4) bc = float3(0.90, 0.20, 0.25);\n" +
            "    col = over(ink(float3(0.85, 0.20, 0.25), cov(fin)), col);\n" +
            "    col = over(ink(bc, cov(body)), col);\n" +
            "    col = over(ink(float3(0.35, 0.65, 0.95), cov(length(q - float2(0.0, 0.6)) - 0.45)), col);\n" +
            "    return col;\n" +
            "}\n";

    // ---- 4. Sun: sunshine and a paper plane -----------------------------------------------------

    private static final String SUN = 
            "float3 ribbon(float x, float v) {                     // sunshine, with slow rays\n" +
            "    float3 c = mix(float3(1.0, 0.82, 0.30), float3(0.98, 0.55, 0.20), v);\n" +
            "    float r = sat(sin((x - v * 4.0) * 0.5 - uT * 1.5) * 2.0);\n" +
            "    return mix(c, float3(1.0, 0.95, 0.70), 0.35 * r);\n" +
            "}\n" +
            "//@scene\n" +
            "float4 back(float2 p, float k) {                       // the sun comes up behind the character\n" +
            "    float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float2 c = float2(-7.0, mix(2.0, 16.0, easeOut(span(k, 0.0, 0.45))));\n" +
            "    float2 q = p - c;\n" +
            "    float r = length(q), an = atan(q.y, q.x) + uT * 0.4;\n" +
            "    float4 col = ink(float3(1.0, 0.80, 0.35), a * 0.55 * smoothstep(17.0, 7.0, r) * smoothstep(0.55, 0.85, abs(sin(an * 6.0))));\n" +
            "    col = over(ink(mix(float3(1.0, 0.93, 0.55), float3(1.0, 0.70, 0.25), sat(r / 6.0)), cov(r - 6.0) * a), col);\n" +
            "    return col;\n" +
            "}\n" +
            "float4 front(float2 p, float k) {                      // a paper plane loops round the character\n" +
            "    if (uScene < 0.5) return float4(0.0);\n" +
            "    float t = span(k, 0.15, 1.0);\n" +
            "    if (t <= 0.0 || t >= 1.0) return float4(0.0);\n" +
            "    float th = -1.2 + t * 7.0;\n" +
            "    float2 c = float2(11.0 * cos(th), 11.0 + 6.0 * sin(th));\n" +
            "    float2 v = float2(-11.0 * sin(th), 6.0 * cos(th));\n" +
            "    float2 q = rot(p - c, -atan(v.y, v.x)) / 1.7;\n" +
            "    float4 col = float4(0.0);\n" +
            "    for (int i = 1; i < 5; i++) {                                           // a dotted trail\n" +
            "        float th2 = th - float(i) * 0.22;\n" +
            "        float2 tc = float2(11.0 * cos(th2), 11.0 + 6.0 * sin(th2));\n" +
            "        col = over(ink(float3(1.0), cov(length(p - tc) - 0.22) * 0.6 * (1.0 - float(i) / 5.0)), col);\n" +
            "    }\n" +
            "    float d = max(max(dot(q, normalize(float2(-0.35, 1.0))), dot(q, normalize(float2(-0.35, -1.0)))), -q.x - 2.6);\n" +
            "    d = max(d, q.x - 1.8) * 1.7;\n" +
            "    float3 pc = q.y > 0.0 ? float3(0.98, 0.98, 0.96) : float3(0.80, 0.84, 0.90);\n" +
            "    if (abs(q.y) < 0.08) pc = float3(0.65, 0.70, 0.78);\n" +
            "    col = over(ink(pc, cov(d)), col);\n" +
            "    return col;\n" +
            "}\n";

    // ---- 5. Sunset: a lowrider, palm trees, a sunset --------------------------------------------

    private static final String SUNSET = 
            "float3 ribbon(float x, float v) {                     // a sunset sky in soft bands\n" +
            "    float3 c = mix(float3(0.98, 0.78, 0.35), float3(0.95, 0.42, 0.38), sat(v * 1.6));\n" +
            "    c = mix(c, float3(0.50, 0.25, 0.55), sat(v * 2.0 - 1.0));\n" +
            "    return c * (0.94 + 0.06 * step(0.5, fract(v * 6.0)));\n" +
            "}\n" +
            "//@scene\n" +
            "float palm(float2 p, float bend) {\n" +
            "    float d = seg2(p, float2(0.0, 0.0), float2(bend, 11.0), 0.45);\n" +
            "    float2 t = p - float2(bend, 11.0);\n" +
            "    for (int i = 0; i < 5; i++) {\n" +
            "        float a = -0.4 + float(i) * 0.95 + 0.1 * sin(uT * 2.0 + float(i));\n" +
            "        float2 dir = float2(cos(a), sin(a) * 0.7 + 0.1);\n" +
            "        float2 q = t - dir * 3.0;\n" +
            "        d = min(d, length(q / float2(3.2, 0.6)) * 0.6 - 0.35);\n" +
            "        d = min(d, seg2(t, float2(0.0), dir * 5.2 - float2(0.0, 1.2), 0.32));\n" +
            "    }\n" +
            "    return d;\n" +
            "}\n" +
            "float car(float2 p, float tilt) {\n" +
            "    p = rot(p, tilt);\n" +
            "    float d = box2(p - float2(0.0, 1.9), float2(7.5, 1.0), 0.6);\n" +
            "    d = min(d, box2(p - float2(-0.8, 3.4), float2(3.6, 1.1), 0.9));\n" +
            "    return d;\n" +
            "}\n" +
            "float4 back(float2 p, float k) {\n" +
            "    float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float4 col = float4(0.0);\n" +
            "    float2 s = p - float2(0.0, 9.0);                                        // the sun going down\n" +
            "    float sd = length(s) - 9.0;\n" +
            "    if (sd < 0.0 && fract(s.y * 0.45) < 0.22 + 0.2 * sat(-s.y / 9.0) && s.y < 2.0) sd = 1.0;\n" +
            "    col = over(ink(mix(float3(1.0, 0.85, 0.35), float3(0.98, 0.35, 0.45), sat(0.5 - s.y / 14.0)), cov(sd) * a * 0.9), col);\n" +
            "    float3 pc = float3(0.20, 0.10, 0.22);\n" +
            "    float pa = easeOut(span(k, 0.0, 0.35));\n" +
            "    col = over(ink(pc, cov(palm(p - float2(-12.0 - 4.0 * (1.0 - pa), 0.0), 1.5)) * a), col);\n" +
            "    col = over(ink(pc, cov(palm((p - float2(12.0 + 4.0 * (1.0 - pa), 0.0)) * float2(-1.0, 1.0) / 0.8, 1.0) * 0.8) * a), col);\n" +
            "    float cx = mix(26.0, -26.0, span(k, 0.15, 0.95));                       // the lowrider rolls past, bouncing\n" +
            "    float hop = max(sin(uT * 9.0), 0.0) * 1.4;\n" +
            "    float2 cp = p - float2(cx, 0.4 + hop * 0.5);\n" +
            "    float tilt = -0.12 * hop;\n" +
            "    float cd = car(cp, tilt);\n" +
            "    float3 cc = mix(float3(0.55, 0.22, 0.70), float3(0.32, 0.10, 0.45), sat(rot(cp, tilt).y / 4.0));\n" +
            "    if (abs(rot(cp, tilt).y - 3.4) < 0.7 && abs(rot(cp, tilt).x + 0.8) < 3.0) cc = float3(0.75, 0.88, 0.98);     // windows\n" +
            "    col = over(ink(cc, cov(cd) * a), col);\n" +
            "    for (int i = 0; i < 2; i++) {\n" +
            "        float2 w = p - float2(cx + (float(i) * 10.0 - 5.0), 0.9);\n" +
            "        float wd = length(w) - 1.4;\n" +
            "        float3 wc = length(w) < 0.8 ? float3(0.92, 0.90, 0.85) : float3(0.08);\n" +
            "        col = over(ink(wc, cov(wd) * a), col);\n" +
            "    }\n" +
            "    return col;\n" +
            "}\n" +
            "float4 front(float2 p, float k) { return float4(0.0); }\n";

    // ---- 6. Nile: Cairo and the Nile at dusk ----------------------------------------------------

    private static final String NILE = 
            "float3 ribbon(float x, float v) {                     // the Nile at dusk, gold on the water\n" +
            "    float3 c = mix(float3(0.18, 0.28, 0.52), float3(0.08, 0.12, 0.30), v);\n" +
            "    float s = noise(float2(x * 0.9 - uT * 1.2, v * 9.0));\n" +
            "    return c + float3(1.0, 0.70, 0.30) * smoothstep(0.62, 0.8, s) * (1.0 - v) * 0.9;\n" +
            "}\n" +
            "//@scene\n" +
            "float skyline(float2 p) {\n" +
            "    float d = tri2(p - float2(-13.0, 0.0), 5.0, 5.0);                       // the pyramids far off\n" +
            "    d = min(d, tri2(p - float2(-7.5, 0.0), 3.2, 3.2));\n" +
            "    float2 t = p - float2(8.5, 0.0);                                        // the tower, a lattice up to a lotus top\n" +
            "    d = min(d, max(box2(t - float2(0.0, 7.0), float2(0.55 + 0.04 * (14.0 - t.y) * 0.3, 7.0), 0.0), 0.0));\n" +
            "    d = min(d, box2(t - float2(0.0, 14.6), float2(1.2, 0.8), 0.5));\n" +
            "    d = min(d, tri2(t - float2(0.0, 15.3), 0.9, 2.5));\n" +
            "    float2 m = p - float2(14.0, 0.0);                                       // a minaret and a dome\n" +
            "    d = min(d, box2(m - float2(0.0, 5.0), float2(0.35, 5.0), 0.0));\n" +
            "    d = min(d, tri2(m - float2(0.0, 10.0), 0.4, 1.5));\n" +
            "    d = min(d, max(length(p - float2(11.5, 2.5)) - 2.4, -p.y + 2.5));\n" +
            "    d = min(d, box2(p - float2(11.5, 1.2), float2(2.4, 1.3), 0.0));\n" +
            "    return d;\n" +
            "}\n" +
            "float mate(float2 p, float kind) {                     // a band player in silhouette: one on bass, one at the drums\n" +
            "    float d = length(p - float2(0.0, 7.6)) - 1.2;\n" +
            "    d = min(d, box2(p - float2(0.0, 4.4), float2(1.2, 2.0), 0.8));\n" +
            "    d = min(d, seg2(p, float2(-0.5, 2.0), float2(-0.6, 0.0), 0.45));\n" +
            "    d = min(d, seg2(p, float2(0.5, 2.0), float2(0.6, 0.0), 0.45));\n" +
            "    if (kind > 0.5) {\n" +
            "        d = min(d, length((p - float2(0.0, 2.2)) / float2(1.0, 0.8)) - 2.0);   // the drum in front\n" +
            "        d = min(d, seg2(p, float2(1.2, 5.6), float2(2.8, 4.0 + 0.8 * abs(sin(uT * 10.0))), 0.18));\n" +
            "    } else {\n" +
            "        d = min(d, seg2(p, float2(-1.4, 3.6), float2(2.8, 7.4), 0.3));\n" +
            "        d = min(d, length((p - float2(-0.6, 3.8)) / float2(1.4, 1.0)) - 1.0);\n" +
            "    }\n" +
            "    return d;\n" +
            "}\n" +
            "float4 back(float2 p, float k) {\n" +
            "    float a = smoothstep(0.0, 0.25, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float4 col = float4(0.0);\n" +
            "    float rise = easeOut(span(k, 0.0, 0.4));\n" +
            "    float2 s = p - float2(-2.0, 3.5 + 3.0 * rise);                          // the sun low over the river\n" +
            "    col = over(ink(float3(1.0, 0.62, 0.30), cov(length(s) - 4.0) * a * 0.9), col);\n" +
            "    col = over(ink(float3(1.0, 0.55, 0.35), a * 0.35 * exp(-dot(s, s) / 60.0)), col);\n" +
            "    float sk = skyline(float2(p.x, p.y - 1.0 + 6.0 * (1.0 - rise)));\n" +
            "    col = over(ink(float3(0.28, 0.16, 0.30), cov(sk) * a), col);\n" +
            "    float ma = span(k, 0.25, 0.45);\n" +
            "    col = over(ink(float3(0.16, 0.10, 0.20), cov(mate(p - float2(-6.0, 0.4), 0.0)) * a * ma), col);\n" +
            "    col = over(ink(float3(0.16, 0.10, 0.20), cov(mate(p - float2(6.0, 0.4), 1.0)) * a * ma), col);\n" +
            "    if (p.y < 1.2 && abs(p.x) < 16.0) {                                    // the Nile with the sun on it\n" +
            "        float3 w = mix(float3(0.20, 0.25, 0.48), float3(0.12, 0.14, 0.32), sat(-p.y / 2.0));\n" +
            "        float g = smoothstep(0.55, 0.8, noise(float2(p.x * 0.8 - uT, p.y * 4.0))) * exp(-sq((p.x + 2.0) / 5.0));\n" +
            "        col = over(ink(w + float3(1.0, 0.65, 0.3) * g, a * smoothstep(-2.5, -1.0, p.y) * smoothstep(16.0, 12.0, abs(p.x))), col);\n" +
            "    }\n" +
            "    return col;\n" +
            "}\n" +
            "float4 front(float2 p, float k) { return float4(0.0); }\n";

    // ---- 7. Rose: a black rose and the moon -----------------------------------------------------

    private static final String ROSE = 
            "float3 ribbon(float x, float v) {                     // black, a thorned vine and dark roses\n" +
            "    float3 c = float3(0.07, 0.06, 0.07) + 0.05 * (1.0 - v);\n" +
            "    float y = 0.5 + 0.28 * sin(x * 0.45);\n" +
            "    if (abs(v - y) < 0.05) c = float3(0.12, 0.20, 0.12);\n" +
            "    float2 r = float2(fract(x / 7.0) - 0.5, (v - 0.5) / 0.55);\n" +
            "    if (length(r * float2(7.0, 1.6)) < 0.9) c = mix(float3(0.45, 0.04, 0.10), float3(0.22, 0.02, 0.05), step(0.5, fract(atan(r.y, r.x) * 1.6)));\n" +
            "    return c;\n" +
            "}\n" +
            "//@scene\n" +
            "float4 back(float2 p, float k) {                       // the full moon rises behind, clouds drifting over\n" +
            "    float a = smoothstep(0.0, 0.25, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float2 m = p - float2(-3.0, mix(6.0, 17.0, easeOut(span(k, 0.0, 0.5))));\n" +
            "    float r = length(m);\n" +
            "    float4 col = ink(float3(0.85, 0.88, 1.0), a * 0.3 * exp(-sq(max(r - 7.0, 0.0) / 4.0)));\n" +
            "    float3 mc = float3(0.93, 0.93, 0.88) * (0.85 + 0.15 * fbm(m * 0.45 + 3.0)) - 0.10 * smoothstep(0.4, 0.85, noise(m * 0.5));\n" +
            "    col = over(ink(mc, cov(r - 7.0) * a), col);\n" +
            "    float cl = fbm(float2(p.x * 0.18 - uT * 0.3, p.y * 0.5)) - 0.55 + 0.4 * exp(-sq((p.y - 14.0) / 2.5));\n" +
            "    col = over(ink(float3(0.25, 0.25, 0.32), sat(cl * 2.0) * a * 0.45 * smoothstep(18.0, 10.0, abs(p.x))), col);\n" +
            "    return col;\n" +
            "}\n" +
            "float4 front(float2 p, float k) {                      // dark petals fall\n" +
            "    if (uScene < 0.5) return float4(0.0);\n" +
            "    float4 col = float4(0.0);\n" +
            "    for (int i = 0; i < 5; i++) {\n" +
            "        float fi = float(i), t = span(k, 0.25 + 0.08 * fi, 0.95);\n" +
            "        if (t <= 0.0 || t >= 1.0) continue;\n" +
            "        float2 c = float2(-10.0 + 5.0 * fi + 2.0 * sin(t * 6.0 + fi), 24.0 - 24.0 * t);\n" +
            "        float2 q = rot(p - c, t * 5.0 + fi);\n" +
            "        float d = (length(q / float2(0.9, 0.55)) - 1.0) * 0.55;\n" +
            "        col = over(ink(mix(float3(0.40, 0.03, 0.09), float3(0.15, 0.01, 0.04), sat(q.x + 0.5)), cov(d) * (1.0 - span(t, 0.8, 1.0))), col);\n" +
            "    }\n" +
            "    return col;\n" +
            "}\n";

    // ---- 8. Fire: a phoenix and a heartbeat line ------------------------------------------------

    private static final String FIRE = 
            "float ecg(float x) {                                   // one heartbeat every 12 units\n" +
            "    float f = mod(x, 12.0) - 6.0;\n" +
            "    return 1.6 * exp(-sq(f / 0.35)) - 0.9 * exp(-sq((f - 0.6) / 0.3)) + 0.4 * exp(-sq((f + 2.5) / 0.8));\n" +
            "}\n" +
            "float3 ribbon(float x, float v) {                     // dark, with a glowing heartbeat running through\n" +
            "    float3 c = mix(float3(0.16, 0.06, 0.06), float3(0.07, 0.04, 0.05), v);\n" +
            "    float y = 0.5 - ecg(x - uT * 4.0) * 0.18;\n" +
            "    return c + float3(1.0, 0.40, 0.15) * (smoothstep(0.08, 0.0, abs(v - y)) + 0.3 * exp(-abs(v - y) * 8.0));\n" +
            "}\n" +
            "//@scene\n" +
            "float4 back(float2 p, float k) {                       // a phoenix opens its wings of fire behind the character\n" +
            "    float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float open = easeOut(span(k, 0.1, 0.5));\n" +
            "    float4 col = float4(0.0);\n" +
            "    float2 q = float2(abs(p.x), p.y - 10.0);\n" +
            "    for (int i = 0; i < 4; i++) {                                           // long feathers fanning out\n" +
            "        float an = mix(0.15, 0.25 + 0.30 * float(i), open), len = 13.0 - 1.8 * float(i);\n" +
            "        float2 dir = float2(cos(an), sin(an));\n" +
            "        float2 f = q - float2(1.5, 0.0);\n" +
            "        float along = dot(f, dir), side = dot(f, float2(-dir.y, dir.x));\n" +
            "        float d = length(float2(max(abs(along - len * 0.5) - len * 0.5, 0.0), side)) - 1.3 * (1.0 - sat(along / len) * 0.7);\n" +
            "        float fl = noise(float2(along * 0.6 - uT * 5.0, side * 1.5 + float(i)));\n" +
            "        float3 fc = mix(float3(1.0, 0.85, 0.30), float3(0.95, 0.25, 0.08), sat(along / len + 0.3 * fl));\n" +
            "        col = over(ink(fc, cov(d - 0.6 * fl) * a * open), col);\n" +
            "    }\n" +
            "    return col;\n" +
            "}\n" +
            "float4 front(float2 p, float k) {                      // a heartbeat line runs across in front\n" +
            "    if (uScene < 0.5) return float4(0.0);\n" +
            "    float t = span(k, 0.0, 0.7);\n" +
            "    float x0 = mix(-18.0, 18.0, t);\n" +
            "    if (p.x > x0 || p.x < -18.0) return float4(0.0);\n" +
            "    float y = 2.0 + ecg(p.x + 6.0) * 2.4;\n" +
            "    float d = abs(p.y - y) - 0.22;\n" +
            "    float fade = exp(-(x0 - p.x) * 0.12) * (1.0 - span(k, 0.85, 1.0));\n" +
            "    return over(ink(float3(1.0, 0.95, 0.85), cov(d) * fade), light(float3(1.6, 0.5, 0.2) * exp(-max(d, 0.0) * 1.5) * fade * 0.8));\n" +
            "}\n";

    private static final String[] ALL = {MIC, KEYS, SPACE, SUN, SUNSET, NILE, ROSE, FIRE};

    /** Mood {@code i}: the ribbon, the backdrop and the like scene, the character goes at //@scene. */
    static String scene(int i) {
        return ALL[i];
    }
}

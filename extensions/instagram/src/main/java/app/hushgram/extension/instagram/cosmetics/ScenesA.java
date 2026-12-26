/* Derived from InstaEclipse v1.0.0, GPL-3.0-only; see cosmetics-upstream licenses. */
package app.hushgram.extension.instagram.cosmetics;

import androidx.annotation.Nullable;

/** Character rings and chat scenes, see {@link SceneShaders}. */
final class ScenesA {

    private ScenesA() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 1: return DUCK_RING;
            case 2: return CAT_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 1: return DUCK_CHAT;
            case 2: return CAT_CHAT;
            default: return null;
        }
    }

    // Duck: the ring is a strip of pond water with ripples running along it; three ducklings
    // paddle round it in a line, bobbing, each pushing a little V of a wake.
    static final String DUCK_RING = "// Lit ball: normal of an ellipsoid blob at q (centre c, radii r), z towards the viewer.\n" +
"float3 duckN(float2 q, float2 c, float2 r) {\n" +
"    float2 e = (q - c) / r;\n" +
"    return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));\n" +
"}\n" +
"float3 duckLit(float3 alb, float3 n, float3 L, float sp) {\n" +
"    float dif = max(dot(n, L), 0.0);\n" +
"    float3 h = normalize(L + float3(0.0, 0.0, 1.0));\n" +
"    float s = pow(max(dot(n, h), 0.0), 28.0) * sp;\n" +
"    float rim = pow(1.0 - n.z, 3.0);\n" +
"    return alb * (0.52 + 0.62 * dif) + float3(1.0, 0.98, 0.9) * s + float3(1.0, 0.85, 0.5) * rim * 0.3;\n" +
"}\n" +
"float4 duckling(float4 c, float2 q, float3 L) {\n" +
"    // q: x forward, y up (towards the avatar), strokes. L: key light in this frame.\n" +
"    float body = sdEllipse(q - float2(-0.05, 0.22), float2(0.78, 0.46));\n" +
"    float head = sdCircle(q - float2(0.42, 0.88), 0.38);\n" +
"    float tail = sdEllipse(rot(q - float2(-0.78, 0.42), -0.6), float2(0.2, 0.1));\n" +
"    float d = smin(smin(body, head, 0.18), tail, 0.1);\n" +
"    float beak = sdEllipse(q - float2(0.86, 0.8), float2(0.26, 0.11));\n" +
"    float edge = min(d, beak) - 0.12;\n" +
"    c = over(c, float3(0.24, 0.14, 0.04), fill(edge) * 0.85);\n" +
"    float hb = clamp((head - body) * 3.0 + 0.5, 0.0, 1.0);\n" +
"    float3 n = normalize(mix(duckN(q, float2(0.42, 0.88), float2(0.38)), duckN(q, float2(-0.05, 0.22), float2(0.78, 0.46)), hb));\n" +
"    float3 yel = mix(float3(1.0, 0.74, 0.12), float3(1.0, 0.9, 0.38), clamp(q.y * 0.6 + 0.3, 0.0, 1.0));\n" +
"    c = over(c, clamp(duckLit(yel, n, L, 0.55), 0.0, 1.0), fill(d));\n" +
"    // the wing: a raised feather patch with its own soft shadow\n" +
"    float wing = sdEllipse(rot(q - float2(-0.2, 0.32), 0.15), float2(0.44, 0.2));\n" +
"    c = over(c, float3(0.7, 0.42, 0.05), fill(wing - 0.04) * 0.2);\n" +
"    float3 wn = duckN(q, float2(-0.24, 0.36), float2(0.44, 0.2));\n" +
"    c = over(c, clamp(duckLit(float3(1.0, 0.74, 0.18), wn, L, 0.3), 0.0, 1.0), fill(wing) * 0.9);\n" +
"    float3 bn = duckN(q, float2(0.86, 0.8), float2(0.26, 0.11));\n" +
"    c = over(c, clamp(duckLit(float3(1.0, 0.42, 0.06), bn, L, 0.8), 0.0, 1.0), fill(beak));\n" +
"    c = over(c, float3(0.06, 0.04, 0.03), fill(sdCircle(q - float2(0.55, 0.98), 0.09)));\n" +
"    c = over(c, float3(1.0), fill(sdCircle(q - float2(0.58, 1.02), 0.035)));\n" +
"    return c;\n" +
"}\n" +
"float4 ring(float2 p) {\n" +
"    float v = rv(p), a = turns(p);\n" +
"    float4 c = float4(0.0);\n" +
"    // Pond water: deep at the inner edge, light at the outer, ripples running round and\n" +
"    // sun glints that twinkle on the crests.\n" +
"    float k = fit(2.2);\n" +
"    float rip = sin((a * k - uT / 3.0) * TAU + v * 2.0);\n" +
"    float rip2 = sin((a * k * 1.7 + uT / 4.0) * TAU - v * 3.0);\n" +
"    float3 water = mix(float3(0.08, 0.36, 0.48), float3(0.4, 0.78, 0.86), clamp(v + 0.5, 0.0, 1.0));\n" +
"    water += smoothstep(0.55, 1.0, rip) * 0.18 + smoothstep(0.7, 1.0, rip * rip2) * 0.12;\n" +
"    float gl = vnoise(float2(a * ringLen() * 1.3 - uT * 0.8, v * 4.0 + uT * 0.6));\n" +
"    water += float3(1.0, 0.98, 0.9) * smoothstep(0.78, 0.92, gl) * smoothstep(0.1, -0.4, v) * 0.7;\n" +
"    c = over(c, water, band(p));\n" +
"    c = over(c, float3(1.0), fill(abs(v - 0.12 * rip) - 0.06) * band(p) * 0.3);\n" +
"    // Three ducklings in a line, one lap every 12 s, lit from the top left of the screen.\n" +
"    float sp = 3.2 / ringLen();\n" +
"    for (int i = 0; i < 3; i++) {\n" +
"        float fi = float(i);\n" +
"        float pos = uT / 12.0 - fi * sp;\n" +
"        float2 q = at(p, pos);\n" +
"        if (abs(q.x) > 3.0 || q.y > 1.2 || q.y < -2.6) continue;\n" +
"        q.y = -q.y;\n" +
"        float g = pos * TAU;\n" +
"        float2 tg = float2(cos(g), sin(g)), nr = float2(sin(g), -cos(g)), Ls = normalize(float2(-0.55, -0.83));\n" +
"        float3 L = normalize(float3(dot(Ls, tg), -dot(Ls, nr), 0.75));\n" +
"        float bob = 0.07 * sin(uT * TAU / 1.5 + fi * 2.0);\n" +
"        float sc = fi == 0.0 ? 1.3 : 1.05;\n" +
"        q = (q - float2(0.0, bob)) / sc;\n" +
"        // Wake: a soft V behind each one, and its shadow on the water.\n" +
"        float wk = abs(abs(q.y + 0.05) - (-q.x - 0.6) * 0.35);\n" +
"        float wm = step(q.x, -0.7) * smoothstep(-2.6, -0.8, q.x);\n" +
"        c = over(c, float3(1.0), fill(wk - 0.06) * wm * band(p) * 0.6);\n" +
"        c = over(c, float3(0.0, 0.08, 0.12), fill(sdEllipse(q - float2(-L.x * 0.25, -0.1 - L.y * 0.1), float2(0.85, 0.16)) - 0.1) * band(p) * 0.35);\n" +
"        c = duckling(c, q, L);\n" +
"    }\n" +
"    return c;\n" +
"}\n";

    // Duck: a pond seen from above. Lily pads drift on slow currents, one carries a lotus, sunlight
    // ripples on the water and a mother duck leads two ducklings across now and then.
    static final String DUCK_CHAT = "// Sun from the top left, z towards the viewer (we look straight down on the pond).\n" +
"float3 duckLitC(float3 alb, float3 n, float sp) {\n" +
"    float3 L = normalize(float3(-0.5, -0.6, 0.62));\n" +
"    float dif = clamp(dot(n, L) * 0.8 + 0.2, 0.0, 1.0);\n" +
"    float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * sp;\n" +
"    float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);\n" +
"    return alb * (0.32 + 0.85 * dif) + float3(1.0, 0.97, 0.9) * s + float3(0.5, 0.75, 0.8) * rim * 0.25;\n" +
"}\n" +
"float3 duckDome(float2 e) { return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.05)); }\n" +
"// A duck from above, heading +x, size s: shadow on the water, round body, head, bill, wing folds.\n" +
"float3 duckTop(float3 c, float2 q, float s, float3 yel) {\n" +
"    q /= s;\n" +
"    if (abs(q.x) > 0.1 || abs(q.y) > 0.07) return c;\n" +
"    float body = sdEllipse(q, float2(0.034, 0.022));\n" +
"    float head = sdCircle(q - float2(0.03, 0.0), 0.013);\n" +
"    float d = smin(body, head, 0.006);\n" +
"    c *= 1.0 - 0.45 * clamp(0.5 - (smin(sdEllipse(q - float2(0.008, 0.01), float2(0.036, 0.024)), sdCircle(q - float2(0.038, 0.01), 0.013), 0.006)) * s * uRes.x / 5.0, 0.0, 1.0);\n" +
"    // a V of ripples behind it\n" +
"    float wk = abs(abs(q.y) - (-q.x - 0.03) * 0.45) - 0.0016;\n" +
"    c = mix(c, float3(0.75, 0.9, 0.9), fillp(wk * s, 1.2) * step(q.x, -0.03) * smoothstep(-0.1, -0.035, q.x) * 0.5);\n" +
"    float3 n = duckDome(clamp(head < body ? (q - float2(0.03, 0.0)) / 0.013 : q / float2(0.034, 0.022), -1.0, 1.0));\n" +
"    c = mix(c, float3(0.2, 0.12, 0.04), fillp(d * s - 0.0012, 1.2));\n" +
"    c = mix(c, duckLitC(yel, n, 0.45), fillp(d * s, 1.2));\n" +
"    float wing = sdEllipse(float2(q.x + 0.006, abs(q.y) - 0.011), float2(0.02, 0.007));\n" +
"    c = mix(c, duckLitC(yel * 0.85, duckDome(clamp(float2(q.x + 0.006, abs(q.y) - 0.011) / float2(0.02, 0.007), -1.0, 1.0)), 0.3), fillp(wing * s, 1.0) * 0.8);\n" +
"    float bk = sdEllipse(q - float2(0.045, 0.0), float2(0.008, 0.005));\n" +
"    c = mix(c, duckLitC(float3(1.0, 0.45, 0.08), duckDome(clamp((q - float2(0.045, 0.0)) / float2(0.008, 0.005), -1.0, 1.0)), 0.6), fillp(bk * s, 1.0));\n" +
"    c = mix(c, float3(0.05), fillp(sdCircle(float2(q.x - 0.034, abs(q.y) - 0.006), 0.0022) * s, 1.0));\n" +
"    return c;\n" +
"}\n" +
"float3 scene(float2 uv) {\n" +
"    float H = uH(), t = uT;\n" +
"    float a = t * TAU / 120.0;\n" +
"    float2 lo = float2(cos(a), sin(a));\n" +
"    // Water: deep teal, a soft sky sheen from the top left and moving sun ripples.\n" +
"    float3 c = mix(float3(0.2, 0.46, 0.48), float3(0.07, 0.25, 0.3), clamp(uv.y / H * 0.8 + uv.x * 0.2, 0.0, 1.0));\n" +
"    float n = fbm(uv * 5.0 + lo * 0.6);\n" +
"    float n2 = vnoise(uv * 13.0 - lo * 1.2);\n" +
"    c += smoothstep(0.5, 0.85, n) * float3(0.08, 0.12, 0.11);\n" +
"    c += float3(0.9, 0.95, 0.85) * smoothstep(0.72, 0.86, n2 * n * 1.6) * 0.12;\n" +
"    // Ripples opening at a few spots, each every 10 s.\n" +
"    for (int i = 0; i < 3; i++) {\n" +
"        float fi = float(i);\n" +
"        float2 o = float2(0.2 + 0.6 * hash(fi * 3.1), H * (0.2 + 0.6 * hash(fi * 7.3)));\n" +
"        float k = fract(t / 10.0 + fi * 0.37);\n" +
"        float r = length(uv - o) - k * 0.25;\n" +
"        c += (fillp(abs(r) - 0.0015, 2.0) - 0.6 * fillp(abs(r + 0.004) - 0.0015, 2.0)) * (1.0 - k) * 0.16;\n" +
"    }\n" +
"    // Lily pads at the sides and the bottom: cupped leaves with a notch and veins, lifting off the\n" +
"    // water on their shadows; one carries a lotus.\n" +
"    for (int i = 0; i < 7; i++) {\n" +
"        float fi = float(i);\n" +
"        float side = mod(fi, 2.0) * 2.0 - 1.0;\n" +
"        float2 o = fi < 5.0 ? float2(0.5 + side * (0.44 + 0.06 * hash(fi * 1.3)), H * (0.12 + 0.17 * fi + 0.05 * hash(fi))) : float2(0.25 + 0.45 * (fi - 5.0), H - 0.08);\n" +
"        o += 0.012 * float2(sin(a + fi), cos(a * 2.0 + fi));\n" +
"        float rr = 0.075 + 0.04 * hash(fi * 2.3);\n" +
"        float2 q = rot(uv - o, fi * 1.7 + sin(a + fi) * 0.25);\n" +
"        if (length(q) > rr * 1.5) continue;\n" +
"        c *= 1.0 - 0.4 * fillp(sdCircle(q - rot(float2(0.012, 0.014), fi * 1.7), rr), 12.0);\n" +
"        float an = atan(q.y, q.x);\n" +
"        float pad = max(sdCircle(q, rr), (0.32 - abs(an)) * length(q));\n" +
"        float e = clamp(length(q) / rr, 0.0, 1.0);\n" +
"        float3 nn = normalize(float3(q / rr * (0.15 + 0.7 * e * e * e), 1.0));\n" +
"        float3 g = mix(float3(0.2, 0.44, 0.18), float3(0.36, 0.6, 0.26), hash(fi));\n" +
"        g *= 0.94 + 0.06 * cos(an * 16.0) * smoothstep(0.15, 0.6, e);\n" +
"        c = mix(c, float3(0.08, 0.2, 0.08), fillp(pad - 0.002, 1.5));\n" +
"        c = mix(c, duckLitC(g, nn, 0.35), fillp(pad, 1.5));\n" +
"        if (i == 1) {\n" +
"            float pet = length(q) - rr * 0.5 * (0.6 + 0.4 * abs(cos(an * 3.0 + 0.5)));\n" +
"            float pet2 = length(q) - rr * 0.33 * (0.6 + 0.4 * abs(cos(an * 3.0 + 1.55)));\n" +
"            float3 pn = normalize(float3(q / rr * 1.4, 1.0));\n" +
"            c *= 1.0 - 0.35 * fillp(length(q - float2(0.01, 0.012)) - rr * 0.5, 8.0);\n" +
"            c = mix(c, float3(0.5, 0.2, 0.3), fillp(pet - 0.002, 1.2));\n" +
"            c = mix(c, duckLitC(float3(0.98, 0.68, 0.78), pn, 0.5), fillp(pet, 1.2));\n" +
"            c = mix(c, duckLitC(float3(1.0, 0.8, 0.86), pn, 0.6), fillp(pet2, 1.2));\n" +
"            c = mix(c, duckLitC(float3(1.0, 0.85, 0.3), duckDome(q / (rr * 0.1)), 0.6), fillp(length(q) - rr * 0.1, 1.2));\n" +
"        }\n" +
"    }\n" +
"    // Once a minute a mother duck leads two ducklings across the lower part of the pond.\n" +
"    float k = fract(t / 60.0);\n" +
"    float2 path = float2(-0.25 + k * 1.6, H * 0.8 + sin(k * TAU) * 0.04);\n" +
"    for (int i = 0; i < 3; i++) {\n" +
"        float fi = float(i);\n" +
"        float2 q = uv - path + float2(fi * 0.12, sin(t * TAU / 2.0 + fi) * 0.003 + (fi == 1.0 ? 0.03 : (fi == 2.0 ? -0.028 : 0.0)));\n" +
"        c = duckTop(c, q, fi == 0.0 ? 2.2 : 1.25, fi == 0.0 ? float3(0.86, 0.72, 0.42) : float3(1.0, 0.8, 0.2));\n" +
"    }\n" +
"    return c;\n" +
"}\n";

    // ART-BEGIN
    // Cat: the same black cat as the reels seek bar (SeekBarShaders.CAT: same model, same walk cycle,
    // same paper cut-out edge), walking round the inside of the ring with its paws on the band.
    // It stays a rigid model in its own frame on the ring, never bent along the path. The band is the
    // seek bar's paper line, with paw prints pressed into it that fade behind the cat.
    // Shared by the full ring and the small one (ScenesSmallA.CAT). Units: K per stroke, y up from the band.
    static final String CAT_WALK = "const float3 FUR = float3(0.085, 0.08, 0.10);\n" +
"const float3 PAPER = float3(1.0, 0.94, 0.85);\n" +
"float sat1(float x) { return clamp(x, 0.0, 1.0); }\n" +
"float c2(float2 p, float2 a, float2 b, float ra, float rb) { float2 pa = p - a, ba = b - a; float h = sat1(dot(pa, ba) / dot(ba, ba)); return length(pa - ba * h) - mix(ra, rb, h); }\n" +
"// One leg, as on the seek bar at a walk: planted while it carries weight, lifted and folded while it swings.\n" +
"float catLeg(float2 p, float2 hip, float ph, float fr) {\n" +
"    float sw = sat1((ph - 0.62) / 0.38), e = sw * sw * (3.0 - 2.0 * sw);\n" +
"    float x = ph < 0.62 ? mix(2.9, -2.9, ph / 0.62) : mix(-2.9, 2.9, e), up = sin(sw * 3.1416) * 1.9;\n" +
"    float2 f = float2(hip.x + fr * 0.5 + x, 1.0 + up);\n" +
"    float2 k = mix(hip, f, 0.52) + float2((1.0 - 2.0 * fr) * -0.5 + (fr * 1.6 - 0.3) * sin(sw * 3.1416), 0.2);\n" +
"    float d = smin(c2(p, hip, k, 2.3, 1.65), c2(p, k, f, 1.6, 1.05), 0.5);\n" +
"    return smin(d, c2(p, f - float2(0.1, 0.05), f + float2(0.75, -0.1), 0.95, 0.85), 0.4);\n" +
"}\n" +
"// The tail: a chain of links that swings from the root out (8 swings a loop).\n" +
"float catTail(float2 p) {\n" +
"    float w = sin(uT * TAU / 3.0);\n" +
"    float2 a = float2(-6.6, 10.4);\n" +
"    float r = 1e3; float ang = 2.45 + 0.12 * w;\n" +
"    for (int i = 0; i < 7; i++) {\n" +
"        float f = float(i);\n" +
"        float2 b = a + 1.95 * float2(cos(ang), sin(ang));\n" +
"        r = min(r, c2(p, a, b, 1.12 - 0.03 * f, 1.09 - 0.03 * f));\n" +
"        a = b;\n" +
"        ang += (f < 2.5 ? -0.36 : 0.30) + 0.17 * sin(uT * TAU / 3.0 - 0.8 * f - 0.6);\n" +
"    }\n" +
"    return r;\n" +
"}\n" +
"// The cat at q (seek bar units: y up, paws on y = 0, facing +x), cyc = steps walked.\n" +
"// pu = units per pixel, so the paper edge and the eye stay readable at ring size.\n" +
"float4 catDraw(float4 col, float2 q, float cyc, float pu) {\n" +
"    q.x += 1.2;\n" +
"    if (q.x < -26.0 || q.x > 17.0 || q.y < -4.0 || q.y > 22.0) return col;\n" +
"    float bob = 0.32 * sin(cyc * 12.566);\n" +
"    float2 b = q - float2(0.0, bob);\n" +
"    float nh = catLeg(q, float2(-4.6, 7.4), fract(cyc), 0.0), nf = catLeg(q, float2(4.4, 7.4), fract(cyc + 0.25), 1.0);\n" +
"    float fh = catLeg(q, float2(-3.9, 7.4), fract(cyc + 0.5), 0.0), ff = catLeg(q, float2(5.1, 7.4), fract(cyc + 0.75), 1.0);\n" +
"    float body = c2(b, float2(-4.4, 8.5), float2(4.6, 8.7), 3.75, 3.55);\n" +
"    body = max(body, b.y - 12.0 - 0.02 * (b.x + 0.5) * (b.x + 0.5));\n" +
"    float2 hp = rot(b - float2(7.6, 14.0 + 0.25 * sin(cyc * 12.566 + 1.2)), -0.10);\n" +
"    body = smin(body, c2(b, float2(4.6, 9.2), float2(7.2, 13.0), 3.3, 2.5), 1.6);\n" +
"    float head = smin(length(hp * float2(0.95, 1.0)) - 3.25, c2(hp, float2(1.0, -0.5), float2(3.6, -0.75), 2.0, 0.85), 1.1);\n" +
"    float e1 = c2(hp, float2(0.75, 2.0), float2(0.7, 5.4), 1.65, 0.12), e2 = c2(hp, float2(-1.7, 1.9), float2(-2.3, 5.1), 1.6, 0.12);\n" +
"    head = smin(head, min(e1, e2), 0.25);\n" +
"    body = smin(body, head, 0.7);\n" +
"    body = smin(body, catTail(b), 1.1);\n" +
"    float far = min(fh, ff), near = min(nh, nf);\n" +
"    float al = min(min(body, far), near);\n" +
"    float aa = 1.0 / pu;\n" +
"    float2 g = float2(q.x, q.y + 0.6) * float2(0.10, 0.9);\n" +
"    col = over(col, float3(0.0), clamp(0.35 * exp(-dot(g, g)), 0.0, 1.0));\n" +
"    col = over(col, PAPER, clamp(0.5 - (al - max(0.45, 1.1 * pu)) * aa, 0.0, 1.0));   // cut-out paper edge\n" +
"    float3 fur = FUR + float3(0.05, 0.045, 0.06) * smoothstep(7.0, 16.0, q.y);\n" +
"    col = over(col, fur, clamp(0.5 - al * aa, 0.0, 1.0));\n" +
"    float lw = max(0.24, 0.8 * pu), below = smoothstep(8.2, 6.4, q.y);\n" +
"    float ln = max(smoothstep(lw, lw * 0.4, abs(near - 0.12)) * step(min(body, far), 0.0) * below,\n" +
"                   smoothstep(lw, lw * 0.4, abs(body - 0.05)) * step(far, 0.0) * step(0.15, near));\n" +
"    col = over(col, PAPER, ln * 0.85);\n" +
"    float bl = smoothstep(0.93, 0.95, fract(uT / 4.0 + 0.3)) * smoothstep(0.99, 0.97, fract(uT / 4.0 + 0.3));\n" +
"    float es = max(1.0, 1.1 * pu / 0.5);                                              // the eye never shrinks under a pixel and a half\n" +
"    float ey = length((hp - float2(1.75, 0.45)) / (float2(0.50, mix(0.52, 0.10, bl)) * es)) - 1.0;\n" +
"    col = over(col, PAPER, clamp(0.5 - ey * 0.5 * es * aa, 0.0, 1.0));\n" +
"    col = over(col, FUR, clamp(0.5 - (length(hp - float2(1.9, 0.42)) - 0.20 * es) * aa, 0.0, 1.0) * step(ey, 0.0));\n" +
"    float ns = length((hp - float2(4.35, -0.45)) / float2(0.42, 0.34)) - 1.0;\n" +
"    col = over(col, float3(0.93, 0.62, 0.55), clamp(0.5 - ns * 0.4 * aa, 0.0, 1.0));\n" +
"    return col;\n" +
"}\n" +
"// The paper band, with paw prints the cat at turn hd pressed into it (fading over a third of a lap).\n" +
"float4 catBand(float2 p, float hd, float gapS, float k) {\n" +
"    float v = rv(p);\n" +
"    float4 c = over(float4(0.0), float3(0.0), clamp(0.30 * exp(-max(abs(v) - 0.5, 0.0) * 3.0), 0.0, 1.0) * step(0.5, abs(v)));\n" +
"    float rough = 0.06 * (vnoise(float2(turns(p) * ringLen() * 1.6, 3.0)) - 0.5);\n" +
"    c = over(c, uDark > 0.5 ? PAPER * 0.55 : float3(0.36, 0.3, 0.27), fill(abs(v + rough) - 0.62) * 0.9);   // a thin rim so the paper holds on white pages\n" +
"    c = over(c, PAPER * mix(0.86, 1.0, clamp(0.5 - v, 0.0, 1.0)), fill(abs(v + rough) - 0.46));\n" +
"    float id;\n" +
"    float n = fit(gapS);\n" +
"    float2 g = cells(p, n, 0.0, id);\n" +
"    float age = fract(hd - (id + 0.5) / n);                                          // turns since the cat passed\n" +
"    float a = (1.0 - smoothstep(0.02, 0.33, age)) * step(0.012, age);\n" +
"    float2 q = float2(g.x, g.y + 0.12 + 0.13 * (mod(id, 2.0) * 2.0 - 1.0)) * k;      // left and right paws, on the inner half where it walks\n" +
"    float pd = length((q + float2(0.3, 0.0)) * float2(1.05, 0.9)) - 0.72;\n" +
"    float2 qa = float2(q.x, abs(q.y));\n" +
"    pd = min(pd, length(qa - float2(0.85, 0.36)) - 0.33);\n" +
"    pd = min(pd, length(qa - float2(0.38, 0.98)) - 0.31);\n" +
"    return over(c, float3(0.32, 0.27, 0.24), fill(pd / k) * a * 0.6);\n" +
"}\n";

    static final String CAT_RING_BODY = "float4 ring(float2 p) {\n" +
"    // One lap a loop, and a whole number of steps a lap so the paws land the same way each time.\n" +
"    float hd = fract(uT / 24.0 + 0.5);                                              // starts (and rests) upright at the bottom\n" +
"    const float K = 5.6;\n" +
"    float steps = max(4.0, floor(ringLen() * K / 10.5 + 0.5));\n" +
"    float4 c = catBand(p, hd, 7.2 / K, K);\n" +
"    float2 a = at(p, hd);\n" +
"    float2 q = float2(a.x, -(a.y + 0.3)) * K;                                       // inside the ring, paws on the band\n" +
"    return catDraw(c, q, hd * steps, K / uW);\n" +
"}\n";

    static final String CAT_RING = CAT_WALK + CAT_RING_BODY;

    // Cat: a cosy window at night. Moonlight and a few stars over the rooftops, a black cat sits on the
    // sill looking out and swishes its tail now and then, a red yarn ball rolls to and fro beside it.
    static final String CAT_CHAT = "float catEar(float2 p, float2 q) {\n" +
"    p.x = abs(p.x);\n" +
"    float2 a = p - q * clamp(dot(p, q) / dot(q, q), 0.0, 1.0);\n" +
"    float2 b = p - q * float2(clamp(p.x / q.x, 0.0, 1.0), 1.0);\n" +
"    float s = -sign(q.y);\n" +
"    float2 d = min(float2(dot(a, a), s * (p.x * q.y - p.y * q.x)), float2(dot(b, b), s * (p.y - q.y)));\n" +
"    return -sqrt(d.x) * sign(d.y);\n" +
"}\n" +
"// Two lights: cool moonlight from the window behind (top right, away from us) and a warm lamp\n" +
"// bounce from the room in front. n: x right, y down, z towards us.\n" +
"float3 catSh(float3 alb, float3 n, float gl) {\n" +
"    float3 Lm = normalize(float3(0.35, -0.55, -0.75));\n" +
"    float3 Lr = normalize(float3(-0.3, 0.2, 0.93));\n" +
"    float m = clamp(dot(n, Lm) + 0.35, 0.0, 1.0);\n" +
"    float r = clamp(dot(n, Lr), 0.0, 1.0);\n" +
"    float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 2.0) * clamp(dot(n.xy, normalize(Lm.xy)) + 0.4, 0.0, 1.0);\n" +
"    float3 c = alb * (float3(0.16, 0.16, 0.22) + float3(0.55, 0.62, 0.85) * m * 0.7 + float3(1.0, 0.7, 0.42) * r * 0.55);\n" +
"    c += float3(0.7, 0.8, 1.0) * rim * 0.55 * gl;\n" +
"    c += float3(1.0, 0.86, 0.66) * pow(clamp(dot(n, normalize(Lr + float3(0.0, 0.0, 1.0))), 0.0, 1.0), 24.0) * 0.1 * gl;\n" +
"    return c;\n" +
"}\n" +
"float3 catBall(float2 e) { return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.03)); }\n" +
"float3 scene(float2 uv) {\n" +
"    float H = uH(), t = uT;\n" +
"    float y = uv.y / H;\n" +
"    // Room wall, warm from a lamp below left.\n" +
"    float3 c = float3(0.3, 0.22, 0.17) * (0.75 + 0.3 * y) + float3(0.35, 0.2, 0.08) * exp(-length(uv - float2(0.0, H)) * 2.2);\n" +
"    float2 wc = float2(0.5, H * 0.42);\n" +
"    float win = sdBox(uv - wc, float2(0.38, H * 0.36));\n" +
"    if (win < 0.03) {\n" +
"        float3 sky = mix(float3(0.05, 0.08, 0.2), float3(0.2, 0.26, 0.4), y);\n" +
"        // The moon: a lit ball with soft maria and a halo.\n" +
"        float2 mo = float2(0.7, H * 0.18);\n" +
"        float2 me = (uv - mo) / 0.06;\n" +
"        float md = length(me);\n" +
"        sky += float3(0.32, 0.32, 0.28) * exp(-md * 0.5) * 0.5;\n" +
"        float3 mn = catBall(clamp(me, -1.0, 1.0));\n" +
"        float ml = clamp(dot(mn, normalize(float3(-0.5, -0.3, 0.8))), 0.0, 1.0);\n" +
"        float3 mc = mix(float3(0.96, 0.92, 0.8), float3(0.78, 0.74, 0.64), smoothstep(0.45, 0.65, vnoise(me * 1.6 + 3.0)));\n" +
"        sky = mix(sky, mc * (0.35 + 0.75 * ml), fillp((md - 1.0) * 0.06, 1.5));\n" +
"        float2 g = uv * 18.0;\n" +
"        float2 gi = floor(g);\n" +
"        float hs = hash2(gi);\n" +
"        float tw = 0.6 + 0.4 * sin(t * TAU / 12.0 + hs * 40.0);\n" +
"        float2 so = float2(hash2(gi + 3.1), hash2(gi + 7.7)) - 0.5;\n" +
"        sky += step(0.9, hs) * fillp(length(fract(g) - 0.5 - so * 0.6) / 18.0 - 0.002, 1.5) * tw * 0.6 * step(y, 0.5) * step(1.2, md);\n" +
"        // Rooftops in two layers; the far one sinks into the moonlit haze.\n" +
"        float fx = floor(uv.x * 5.0 + 0.5);\n" +
"        float ft = H * (0.58 + 0.05 * hash(fx + 9.0));\n" +
"        sky = mix(sky, mix(float3(0.13, 0.16, 0.28), float3(0.24, 0.29, 0.42), 0.5), step(ft, uv.y));\n" +
"        float bx = floor(uv.x * 7.0);\n" +
"        float rt = H * (0.64 + 0.06 * hash(bx + 1.3));\n" +
"        float ch = step(0.6, hash(bx * 3.7)) * step(abs(fract(uv.x * 7.0) - 0.3), 0.08) * 0.025;\n" +
"        float roof = step(rt - ch, uv.y);\n" +
"        float2 lw = float2(uv.x * 40.0, uv.y * 30.0);\n" +
"        float lit = step(0.82, hash2(floor(lw))) * step(abs(fract(lw.x) - 0.5), 0.25) * step(abs(fract(lw.y) - 0.5), 0.2) * step(rt + 0.03, uv.y);\n" +
"        float3 rf = mix(float3(0.07, 0.08, 0.14), float3(0.16, 0.18, 0.28), smoothstep(rt + 0.02, rt - 0.005, uv.y));\n" +
"        sky = mix(sky, mix(rf, float3(0.95, 0.75, 0.4), lit * 0.6), roof);\n" +
"        sky = mix(sky, float3(0.3, 0.34, 0.48), 0.25 * exp(-abs(uv.y - rt) * 30.0));\n" +
"        c = mix(c, sky, fillp(win, 1.5));\n" +
"        // Window frame and cross bars, bevelled: moonlit inner edge, warm outer face.\n" +
"        float fr = min(abs(win) - 0.012, max(min(abs(uv.x - 0.5), abs(uv.y - H * 0.4)) - 0.008, win));\n" +
"        float fe = clamp(-fr / 0.008, 0.0, 1.0);\n" +
"        float3 wood = float3(0.78, 0.72, 0.62) * (0.7 + 0.3 * fe) + float3(0.25, 0.27, 0.35) * (1.0 - fe) * step(win, 0.0);\n" +
"        c = mix(c, float3(0.12, 0.09, 0.08), fillp(fr - 0.002, 1.5) * 0.7);\n" +
"        c = mix(c, wood, fillp(fr, 1.5) * 0.9);\n" +
"    }\n" +
"    // Curtains: deep folds, each a lit cylinder, swaying a little.\n" +
"    float sway = sin(t * TAU / 30.0 + uv.y * 4.0) * 0.008;\n" +
"    float cl = uv.x - (0.16 - 0.05 * y + sway);\n" +
"    float cr = (0.84 + 0.05 * y + sway) - uv.x;\n" +
"    float cu = min(cl, cr);\n" +
"    float fx2 = uv.x * 11.0 + sin(uv.y * 5.0) * 0.4;\n" +
"    float fn = sin(fx2 * TAU);\n" +
"    float3 cn = normalize(float3(fn * 0.8, 0.0, 0.6 + 0.4 * abs(cos(fx2 * TAU))));\n" +
"    float3 cc = catSh(float3(0.78, 0.22, 0.2), cn, 0.4) + float3(0.25, 0.3, 0.45) * exp(-abs(cu) * 60.0) * 0.4;\n" +
"    c = mix(c, cc, fillp(cu, 3.0) * step(uv.y, H * 0.8));\n" +
"    // Sill: moonlit top face, warm front edge.\n" +
"    float sy = H * 0.8;\n" +
"    float sill = sdBox(uv - float2(0.5, sy + 0.02), float2(0.46, 0.02));\n" +
"    c = mix(c, c * 0.55, fillp(sill - 0.012, 14.0) * step(sy, uv.y));\n" +
"    float3 top = float3(0.62, 0.48, 0.36) * float3(0.85, 0.9, 1.05) * (0.85 + 0.15 * vnoise(float2(uv.x * 60.0, 2.0)));\n" +
"    float3 front = float3(0.5, 0.33, 0.2) * (0.9 + 0.2 * smoothstep(sy + 0.04, sy + 0.01, uv.y));\n" +
"    c = mix(c, mix(top, front, smoothstep(sy + 0.008, sy + 0.012, uv.y)), fillp(sill, 1.5));\n" +
"    // A radiator under the sill: round fins in the lamp light.\n" +
"    float rd = sdBox(uv - float2(0.5, sy + 0.17), float2(0.26, 0.09));\n" +
"    if (rd < 0.01) {\n" +
"        float fx = fract(uv.x * 40.0) - 0.5;\n" +
"        float3 rn = normalize(float3(fx * 1.6, (uv.y - sy - 0.17) * 4.0, 1.0));\n" +
"        float3 rc = catSh(float3(0.82, 0.78, 0.72), rn, 0.6) * (0.75 + 0.25 * smoothstep(0.5, 0.3, abs(fx)));\n" +
"        c = mix(c, c * 0.6, fillp(rd - 0.01, 10.0));\n" +
"        c = mix(c, rc, fillp(rd, 1.5));\n" +
"    }\n" +
"    // Moon shadows on the sill, cast towards us.\n" +
"    float yx = 0.64 + 0.1 * sin(t * TAU / 40.0);\n" +
"    float2 k = uv - float2(0.27, sy);\n" +
"    float shd = min(sdEllipse(k - float2(-0.02, 0.012), float2(0.08, 0.012)), sdEllipse(uv - float2(yx - 0.01, sy + 0.01), float2(0.05, 0.008)));\n" +
"    c *= 1.0 - 0.4 * fillp(shd, 8.0) * step(sy, uv.y) * step(uv.y, sy + 0.01);\n" +
"    // Yarn ball rolling to and fro: a lit ball wound with strands.\n" +
"    float2 yp = uv - float2(yx, sy - 0.045);\n" +
"    float yb = sdCircle(yp, 0.045);\n" +
"    if (yb < 0.01) {\n" +
"        float2 ye = yp / 0.045;\n" +
"        float3 yn = catBall(clamp(ye, -1.0, 1.0));\n" +
"        float2 yq = rot(ye, (yx - 0.64) / 0.045);\n" +
"        float wr = abs(sin(yq.x * 5.0 + yq.y * 1.4 + yn.z * 3.0)) * abs(sin(yq.y * 4.0 - yq.x * 1.0 - yn.z * 2.0));\n" +
"        float3 yc = catSh(float3(0.78, 0.2, 0.22) * (0.75 + 0.3 * wr), yn, 1.0);\n" +
"        c = mix(c, float3(0.1, 0.03, 0.04), fillp(yb - 0.002, 1.5));\n" +
"        c = mix(c, yc, fillp(yb, 1.5));\n" +
"    }\n" +
"    c = mix(c, float3(0.72, 0.18, 0.2) * 0.8, fillp(abs(uv.y - sy + 0.002 + 0.004 * sin(uv.x * 60.0)) - 0.0015, 1.0) * step(yx, uv.x) * step(uv.x, 0.9));\n" +
"    // Black cat sitting with its back to us, moon rim on its outline, lamp warmth low on its back.\n" +
"    float body = sdEllipse(k - float2(0.0, -0.075), float2(0.07, 0.085));\n" +
"    float head = sdCircle(k - float2(0.0, -0.19), 0.05);\n" +
"    float cat = smin(body, head, 0.02);\n" +
"    float e1 = catEar(float2(k.x + 0.03, k.y + 0.27), float2(0.022, 0.07));\n" +
"    float e2 = catEar(float2(k.x - 0.03, k.y + 0.27), float2(0.022, 0.07));\n" +
"    cat = min(cat, min(e1, e2));\n" +
"    float sw = smoothstep(0.0, 0.1, fract(t / 20.0)) * smoothstep(0.35, 0.15, fract(t / 20.0));\n" +
"    float ta = 0.25 + 0.6 * sw * sin(fract(t / 20.0) * TAU * 3.0);\n" +
"    float2 t1 = float2(0.06, -0.01);\n" +
"    float2 t2 = t1 + float2(sin(ta) * 0.06, 0.06);\n" +
"    float2 t3 = t2 + float2(sin(ta * 1.8) * 0.07, 0.05);\n" +
"    float tail = min(sdSeg(k, t1, t2), sdSeg(k, t2, t3)) - 0.011;\n" +
"    cat = min(cat, tail);\n" +
"    if (cat < 0.01) {\n" +
"        float2 ce = head < body ? (k - float2(0.0, -0.19)) / 0.05 : (k - float2(0.0, -0.075)) / float2(0.07, 0.085);\n" +
"        float3 n = catBall(clamp(ce, -1.0, 1.0));\n" +
"        float fur = 0.9 + 0.1 * vnoise(k * float2(300.0, 60.0));\n" +
"        float3 kc = catSh(float3(0.09, 0.08, 0.1) * fur, n, 1.0);\n" +
"        kc += float3(0.55, 0.65, 0.9) * (1.0 - fillp(cat + 0.0035, 2.0)) * (0.25 + 0.5 * clamp(k.x * 8.0 - k.y * 3.0, 0.0, 1.0));\n" +
"        c = mix(c, kc, fillp(cat, 1.5));\n" +
"    }\n" +
"    return c;\n" +
"}\n";

    // ART-END
}

/* Derived from InstaEclipse v1.0.0, Copyright 2024-2026 ReSo7200 and InstaEclipse contributors. GPL-3.0-only. Adapted for HushGram Cosmetics Edition. */
package app.hushgram.extension.instagram.cosmetics;

/**
 * The music vibes pack: eight original characters of our own, each
 * in one of the music moods. A vibe borrows the ribbon, the backdrop and the like scene of a mood
 * from {@link MoodShaders#scene} and brings its own character, sometimes with a little extra in the
 * scene (a spotlight, balloons, chains, embers): an extra {@code back} or {@code front} gets the
 * mood's own one as {@code back0} / {@code front0}.
 *
 * One program per vibe: {@link SeekBarShaders#LIB} + {@link CountryShaders#LIB} + {@link MoodShaders#MLIB}
 * + {@link #VLIB} + the mood with the character + {@link CountryShaders#MAIN}. Keep ONE model() call
 * per program: Android 13 refuses larger programs.
 */
final class VibeShaders {

    private VibeShaders() {}

    /** Animal bits for the chibi body: ears, a muzzle with a nose and a smile, a tail. */
    static final String VLIB = 
            "float ears(float3 p, float3 a, float3 b, float r, float tip) {   // a pair of ears, mirrored\n" +
            "    float3 q = float3(p.x, p.y, abs(p.z));\n" +
            "    return cap(q, C + a, C + b, r, tip);\n" +
            "}\n" +
            "float3 gM = float3(2.4, -1.15, 0.0), gMR = float3(1.2, 0.95, 1.3);   // the muzzle, from the head's centre\n" +
            "float muzzle(float3 p) { return ell(p - C - gM, gMR); }\n" +
            "float4 muzzleMat(float3 p, float3 col, float3 nose) {   // a nose on the tip, a little smile under it\n" +
            "    float3 e = (p - C - gM) / gMR;\n" +
            "    if (e.x > 0.3 && length(float2(e.y - 0.42, e.z) / float2(0.32, 0.4)) < 1.0) return float4(nose, 0.9);\n" +
            "    if (e.x > 0.4 && (abs(e.z) < 0.05 && e.y > -0.3 && e.y < 0.2 || abs(e.y + 0.3 - 0.8 * sq(abs(e.z) - 0.28)) < 0.07 && abs(e.z) < 0.62)) return float4(nose * 0.8 + 0.1, 0.3);\n" +
            "    return float4(col, 0.2);\n" +
            "}\n" +
            "float tailD(float3 p, float3 tip, float r0, float r1) { return cap(p, float3(-1.9, 4.4, 0.0), tip, r0, r1); }\n" +
            "float3 wag(float3 b, float f) { return b + float3(0.0, 0.4 * sin(uT * f), 0.6 * sin(uT * f * 0.7)); }\n";

    // ---- 1. Mic Drop: a fox in a red hoodie with a mic; spotlight, mic drop shockwave, notebook pages

    static final String MIC_DROP = 
            "float3 gN = float3(0.0), gF = float3(0.0);\n" +
            "float gSw = 0.0;\n" +
            "float mic(float3 p) {\n" +
            "    float3 b = gN + float3(0.7, 1.7, -0.7);\n" +
            "    return min(cap(p, gN, b, 0.32, 0.38), length(p - b - float3(0.15, 0.45, -0.1)) - 0.62);\n" +
            "}\n" +
            "bool hasMic() { return uScene < 0.5 || uHold < 0.34; }\n" +
            "float earD(float3 p) { return ears(p, float3(-0.5, 2.0, 1.5), float3(-0.8, 4.9, 2.2), 1.15, 0.1); }\n" +
            "float3 tip() { return wag(float3(-4.2, 7.6, 0.0), 3.0); }\n" +
            "float brush(float3 p) { float3 m = float3(-3.9, 4.9, 0.0); return smin(cap(p, float3(-1.9, 4.4, 0.0), m, 0.7, 1.35), cap(p, m, tip(), 1.35, 0.45), 0.6); }\n" +
            "float hood(float3 p) { return ell(p - float3(-1.5, 9.0, 0.0), float3(1.5, 1.4, 2.3)); }\n" +
            "float map(float3 p, float id) {\n" +
            "    float b = smin(person(p, gSw, gN, gF), hood(p), 0.5);\n" +
            "    b = min(b, smin(head(p), muzzle(p), 0.5));\n" +
            "    b = min(min(b, earD(p)), brush(p));\n" +
            "    return hasMic() ? min(b, mic(p)) : b;\n" +
            "}\n" +
            "float4 mat(float3 p, float id) {\n" +
            "    if (hasMic() && mic(p) < 0.12) {\n" +
            "        float3 b = gN + float3(0.7, 1.7, -0.7);\n" +
            "        if (length(p - b - float3(0.15, 0.45, -0.1)) < 0.75) {\n" +
            "            float g = step(0.5, fract((p.x + p.y) * 4.0)) * step(0.5, fract((p.x - p.y) * 4.0));\n" +
            "            return float4(mix(float3(0.55, 0.57, 0.60), float3(0.80, 0.82, 0.85), g), 1.0);\n" +
            "        }\n" +
            "        return float4(0.10, 0.10, 0.11, 0.9);\n" +
            "    }\n" +
            "    float3 fur = float3(0.96, 0.52, 0.16), cream = float3(0.99, 0.96, 0.91), e = p - C;\n" +
            "    if (brush(p) < 0.1) return float4(shade(length(p - tip()) < 1.6 ? cream : fur, p, 0.25), 0.12);\n" +
            "    if (earD(p) < 0.1 && head(p) > 0.05) return float4(e.y > 4.0 ? float3(0.22, 0.12, 0.08) : e.x > -0.3 ? float3(0.98, 0.80, 0.74) : fur, 0.2);\n" +
            "    if (muzzle(p) < 0.32 && head(p) > 0.02) return muzzleMat(p, cream, float3(0.10, 0.07, 0.07));\n" +
            "    float k = part(p, gSw, gN, gF);\n" +
            "    if (k < 0.5) {\n" +
            "        if (e.x > 1.2 && e.y < -0.35 - 0.15 * abs(e.z)) return float4(cream, 0.2);              // white cheeks\n" +
            "        return float4(face(p, fur, 0.3, float3(0.45, 0.22, 0.08)), 0.2);\n" +
            "    }\n" +
            "    float4 l = limbs(k, float3(0.25, 0.14, 0.09), float3(0.13, 0.13, 0.15), float3(0.96, 0.96, 0.95));\n" +
            "    if (l.a >= 0.0) return l;\n" +
            "    float3 q = float3(p.xy, abs(p.z));\n" +
            "    if (p.x > 1.7 && q.z > 0.35 && q.z < 0.55 && p.y > 6.6 && p.y < 8.6) return float4(0.96, 0.96, 0.96, 0.2);\n" +
            "    return hoodie(p, float3(0.86, 0.17, 0.22));\n" +
            "}\n" +
            "//@studio\n" +
            "float4 hero(float2 p, float k) {\n" +
            "    gSw = swing();\n" +
            "    float rap = uTouch * sin(uT * 9.0);\n" +
            "    gN = float3(2.4, 7.6 + 0.3 * rap, 1.5);\n" +
            "    gF = float3(1.2 + 0.8 * uTouch, 5.6 + 2.2 * uTouch + 0.8 * rap, -2.4);\n" +
            "    if (uScene > 0.5) {\n" +
            "        float ou = span(k, 0.18, 0.32);\n" +
            "        gN = mix(gN, float3(3.6, 8.2, 2.2), ou);\n" +
            "        gF = mix(gF, float3(0.5, 5.4, -2.3), ou);\n" +
            "    }\n" +
            "    float2 q = p / uPop - float2(0.0, 0.1);\n" +
            "    float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12, uLean * 0.5);\n" +
            "    return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.55, 0.38, 0.30)), ground(p, 0.0, 4.0));\n" +
            "}\n";

    static final String MIC_DROP_X = 
            "float4 back(float2 p, float k) {                       // a spotlight falls on the stage\n" +
            "    float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float2 s = p - float2(-1.0, 32.0);\n" +
            "    float w = abs(s.x + 0.08 * s.y * sin(uT * 0.8)) / max(-s.y, 0.01);\n" +
            "    float cone = smoothstep(0.38, 0.26, w) * step(s.y, 0.0) * (0.45 + 0.55 * sat(-s.y / 32.0));\n" +
            "    float4 col = ink(float3(1.0, 0.95, 0.78), cone * a * 0.32);\n" +
            "    col = over(ink(float3(1.0, 0.96, 0.82), a * 0.55 * exp(-sq((p.x + 1.0) / 7.0) - sq((p.y - 0.4) / 1.1))), col);\n" +
            "    return over(back0(p, k), col);\n" +
            "}\n";

    // ---- 2. Storm Keys: a panda in a long charcoal coat, all black and white; piano keys and rain

    static final String STORM_KEYS = 
            "float3 gN = float3(0.0), gF = float3(0.0);\n" +
            "float gSw = 0.0;\n" +
            "float earD(float3 p) { float3 q = float3(p.x, p.y, abs(p.z)); return length(q - C - float3(-0.7, 2.6, 2.1)) - 1.05; }\n" +
            "float coat(float3 p) { return max(ell(p - float3(-0.1, 5.0, 0.0), float3(2.55, 3.6, 2.5)), 2.2 - p.y); }\n" +
            "float scarf(float3 p) { return ell(p - float3(0.1, 8.75, 0.0), float3(1.65, 0.6, 1.65)); }\n" +
            "float map(float3 p, float id) {\n" +
            "    float b = smin(person(p, gSw, gN, gF), coat(p), 0.3);\n" +
            "    b = min(b, smin(head(p), muzzle(p), 0.5));\n" +
            "    return min(min(b, earD(p)), scarf(p));\n" +
            "}\n" +
            "float4 mat(float3 p, float id) {\n" +
            "    float3 white = float3(0.96, 0.96, 0.95), black = float3(0.09, 0.09, 0.10), e = p - C;\n" +
            "    if (earD(p) < 0.1) return float4(black, 0.15);\n" +
            "    if (muzzle(p) < 0.32 && head(p) > 0.02) return muzzleMat(p, white, black);\n" +
            "    if (scarf(p) < 0.1 && head(p) > 0.05) return float4(shade(step(0.5, fract(p.z * 1.2 + p.x * 0.4)) > 0.5 ? float3(0.70) : float3(0.45), p, 0.2), 0.1);\n" +
            "    float k = part(p, gSw, gN, gF);\n" +
            "    if (k < 0.5) {\n" +
            "        if (e.x > 1.2) {                                                                   // the patches round the eyes\n" +
            "            float2 f = rot(float2(e.y - 0.05, abs(e.z) - 1.2), -0.5);\n" +
            "            if (length(f / float2(0.95, 0.72)) < 1.0) {\n" +
            "                float2 o = float2(e.y - 0.2, abs(e.z) - 1.15);\n" +
            "                if (length(o / float2(0.36 * mix(1.0, 0.15, uBlink), 0.3)) < 1.0) return float4(uBlink > 0.5 ? black : float3(0.95), 0.6);\n" +
            "                return float4(black, 0.2);\n" +
            "            }\n" +
            "        }\n" +
            "        return float4(face(p, white, 0.1, black), 0.2);\n" +
            "    }\n" +
            "    if (k > 3.5) return float4(black, 0.2);\n" +
            "    float4 l = limbs(k, black, float3(0.12, 0.12, 0.13), float3(0.94, 0.94, 0.93));\n" +
            "    if (l.a >= 0.0) return l;\n" +
            "    float3 q = float3(p.xy, abs(p.z));\n" +
            "    if (p.x > 2.0 && q.z < 0.12 && p.y > 3.0 && p.y < 7.5 && fract(p.y * 0.7) < 0.2) return float4(0.75, 0.75, 0.78, 0.8);   // buttons\n" +
            "    return float4(shade(float3(0.22, 0.22, 0.24), p, 0.12), 0.15);\n" +
            "}\n" +
            "//@studio\n" +
            "float4 hero(float2 p, float k) {\n" +
            "    gSw = swing() * 0.8;\n" +
            "    gN = mix(float3(1.9, 5.6, 1.6), float3(2.8, 8.0, 0.6), uTouch);\n" +
            "    gF = float3(1.9, 5.6, -1.6);\n" +
            "    float2 q = p / uPop - float2(0.0, 0.1);\n" +
            "    float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12 + 0.12 * uTouch, uLean * 0.5);\n" +
            "    return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.34, 0.35, 0.38)), ground(p, 0.0, 4.0));\n" +
            "}\n";

    // ---- 3. Orbit: an astronaut in a white suit and a gold chain; a galaxy, planets and a rocket ---

    static final String ORBIT = 
            "float3 gN = float3(0.0), gF = float3(0.0);\n" +
            "float gSw = 0.0;\n" +
            "float helmet(float3 p) {\n" +
            "    float3 e = p - C;\n" +
            "    float h = length(e - float3(0.1, 0.1, 0.0)) - 3.75;\n" +
            "    h = min(h, cap(e, float3(-0.6, 3.3, 1.2), float3(-0.9, 5.0, 1.5), 0.12, 0.1));          // the antenna\n" +
            "    return min(h, length(e - float3(-0.9, 5.1, 1.5)) - 0.35);\n" +
            "}\n" +
            "float pack(float3 p) { return box3(p - float3(-2.5, 6.5, 0.0), float3(0.8, 2.0, 1.7), 0.5); }\n" +
            "float map(float3 p, float id) {\n" +
            "    float b = min(person(p, gSw, gN, gF), pack(p));\n" +
            "    return min(b, helmet(p));\n" +
            "}\n" +
            "float4 mat(float3 p, float id) {\n" +
            "    float3 e = p - C, suit = float3(0.95, 0.95, 0.96);\n" +
            "    if (helmet(p) < 0.1) {\n" +
            "        if (e.y > 3.6 && length(e - float3(-0.9, 5.1, 1.5)) < 0.5) return float4(1.0, 0.45, 0.25, 0.8);    // the antenna light\n" +
            "        float3 v = normalize(e);\n" +
            "        if (v.x > 0.35 && v.y > -0.55 && v.y < 0.7) {                                             // the visor: deep space reflections\n" +
            "            float3 c = mix(float3(0.10, 0.08, 0.30), float3(0.85, 0.55, 0.95), sat(0.6 + v.y * 0.6));\n" +
            "            c = mix(c, float3(0.98, 0.80, 0.40), smoothstep(0.1, -0.3, v.y) * 0.6);\n" +
            "            float s = step(0.985, h2(floor(float2(v.y, v.z) * 18.0)));\n" +
            "            return float4(c + s, 1.0);\n" +
            "        }\n" +
            "        if (v.x > 0.25 && v.y > -0.65 && v.y < 0.8) return float4(0.98, 0.70, 0.20, 0.8);     // the visor rim\n" +
            "        return float4(suit, 0.6);\n" +
            "    }\n" +
            "    if (pack(p) < 0.1) return float4(p.y > 7.6 && abs(p.z) < 0.6 ? float3(0.95, 0.45, 0.25) : float3(0.82, 0.83, 0.86), 0.3);\n" +
            "    float k = part(p, gSw, gN, gF);\n" +
            "    if (k > 3.5) return float4(0.96, 0.96, 0.97, 0.3);\n" +
            "    if (k > 1.5 && k < 2.5) return float4(0.55, 0.56, 0.60, 0.4);\n" +
            "    float3 q = float3(p.xy, abs(p.z));\n" +
            "    if (p.x > 1.0 && abs(length((p.yz - float2(7.9, 0.0)) / float2(1.9, 1.6)) - 1.0) < 0.07 && p.y < 8.2) return float4(1.0, 0.78, 0.25, 1.0);   // a gold chain\n" +
            "    if (p.x > 1.8 && length(p.yz - float2(6.0, 0.0)) < 0.5) return float4(1.0, 0.82, 0.30, 1.0);              // its star\n" +
            "    if (p.x > 1.5 && q.z > 0.8 && q.z < 1.5 && abs(p.y - 7.2) < 0.4) return float4(0.95, 0.45, 0.25, 0.3);    // a patch\n" +
            "    if (k > 0.5 && k < 1.5 && abs(p.y - 2.2) < 0.25) return float4(0.95, 0.45, 0.25, 0.3);                   // knee bands\n" +
            "    return float4(shade(suit, p, 0.1), 0.25);\n" +
            "}\n" +
            "//@studio\n" +
            "float4 hero(float2 p, float k) {\n" +
            "    gSw = swing();\n" +
            "    float up = max(uTouch, uScene * span(k, 0.1, 0.3));\n" +
            "    gN = mix(float3(1.2, 5.4, 2.4), float3(2.6, 14.4, 1.6), up);\n" +
            "    gF = float3(1.0, 5.4, -2.4);\n" +
            "    float2 q = p / uPop - float2(0.0, 0.1);\n" +
            "    float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12, uLean * 0.5);\n" +
            "    return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.5, 0.0, float3(0.40, 0.35, 0.65)), ground(p, 0.0, 4.0));\n" +
            "}\n";

    static final String ORBIT_X = 
            "float4 back(float2 p, float k) {                       // a spiral galaxy turns far behind\n" +
            "    float a = smoothstep(0.0, 0.25, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float2 q = rot(p - float2(2.0, 19.0), 0.35) * float2(1.0, 2.2);\n" +
            "    float r = length(q) + 0.001, an = atan(q.y, q.x);\n" +
            "    float arm = pow(0.5 + 0.5 * cos(2.0 * (an - log(r) * 2.4 + uT * 0.25)), 3.0);\n" +
            "    float g = (arm * 0.8 + 0.2) * exp(-r / 5.0) + 1.4 * exp(-r * r / 1.5);\n" +
            "    float3 gc = mix(float3(0.55, 0.35, 0.95), float3(1.0, 0.55, 0.80), arm) + float3(1.0, 0.95, 0.85) * exp(-r * r / 1.0);\n" +
            "    float4 col = ink(gc, sat(g) * a * 0.85 * easeOut(span(k, 0.0, 0.35)));\n" +
            "    return over(back0(p, k), col);\n" +
            "}\n";

    // ---- 4. Paper Plane: a bunny in a yellow hoodie; sunshine, a looping paper plane, balloons ---

    static final String PAPER_PLANE = 
            "float3 gN = float3(0.0), gF = float3(0.0);\n" +
            "float gSw = 0.0;\n" +
            "float earD(float3 p) {\n" +
            "    float fl = 0.35 * sin(uT * 2.2);\n" +
            "    return ears(p, float3(-0.6, 2.4, 1.0), float3(-1.3 + fl, 7.0, 1.7), 0.8, 0.62);\n" +
            "}\n" +
            "float map(float3 p, float id) {\n" +
            "    float b = person(p, gSw, gN, gF);\n" +
            "    b = min(b, smin(head(p), muzzle(p), 0.6));\n" +
            "    b = min(b, length(p - float3(-2.5, 4.4, 0.0)) - 1.0);                                   // a cotton tail\n" +
            "    return min(b, earD(p));\n" +
            "}\n" +
            "float4 mat(float3 p, float id) {\n" +
            "    float3 fur = float3(0.98, 0.95, 0.90), e = p - C;\n" +
            "    if (length(p - float3(-2.5, 4.4, 0.0)) < 1.1) return float4(shade(float3(1.0), p, 0.2), 0.1);\n" +
            "    if (earD(p) < 0.1 && head(p) > 0.05) {\n" +
            "        float3 q = float3(e.x, e.y, abs(e.z));\n" +
            "        return float4(q.x > -0.6 && e.y > 3.2 ? float3(1.0, 0.70, 0.75) : fur, 0.2);          // pink inside\n" +
            "    }\n" +
            "    if (muzzle(p) < 0.32 && head(p) > 0.02) return muzzleMat(p, fur, float3(0.98, 0.50, 0.58));\n" +
            "    float k = part(p, gSw, gN, gF);\n" +
            "    if (k < 0.5) return float4(face(p, fur, 0.6, float3(0.55, 0.45, 0.40)), 0.2);\n" +
            "    float4 l = limbs(k, fur, float3(0.45, 0.62, 0.88), float3(0.98, 0.98, 0.96));\n" +
            "    if (l.a >= 0.0) return l;\n" +
            "    return hoodie(p, float3(1.0, 0.82, 0.22));\n" +
            "}\n" +
            "//@studio\n" +
            "float4 hero(float2 p, float k) {\n" +
            "    gM = float3(2.6, -1.2, 0.0); gMR = float3(0.8, 0.7, 1.0);\n" +
            "    gSw = swing();\n" +
            "    float wave = max(uTouch, uScene * span(k, 0.05, 0.2) * (1.0 - span(k, 0.8, 1.0)));\n" +
            "    gN = mix(float3(0.8, 5.3, 2.4), float3(1.4, 13.0, 3.4) + float3(0.0, 0.0, 0.9 * sin(uT * 10.0)), wave);\n" +
            "    gF = float3(0.8, 5.3, -2.4);\n" +
            "    float2 q = p / uPop - float2(0.0, 0.1);\n" +
            "    float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12, uLean * 0.5);\n" +
            "    return over(model(q - float2(0.0, 9.5), R, float3(0.0, 9.5, 0.0), 12.0, 0.0, float3(0.75, 0.60, 0.40)), ground(p, 0.0, 4.0));\n" +
            "}\n";

    static final String PAPER_PLANE_X = 
            "float4 balloon(float2 p, float2 c, float3 bc, float t) {\n" +
            "    float2 q = p - c;\n" +
            "    float4 col = float4(0.0);\n" +
            "    float sx = 0.35 * sin(q.y * 0.6 + uT * 2.0 + t);                                // the string, waving\n" +
            "    if (q.y < -3.0 && q.y > -10.0) col = ink(float3(0.95), cov((abs(q.x - sx) - 0.08) * 1.0) * 0.8);\n" +
            "    float d = length(q / float2(2.2, 2.6)) - 1.0;\n" +
            "    float3 cc = bc * (0.7 + 0.45 * sat(0.6 - q.x * 0.25 + q.y * 0.2));\n" +
            "    col = over(ink(cc, cov(d * 2.2)), col);\n" +
            "    col = over(ink(float3(1.0), cov(length((q - float2(-0.8, 1.0)) / float2(0.35, 0.6)) - 1.0) * 0.7), col);\n" +
            "    return over(ink(bc * 0.8, cov(tri2(float2(q.x, -q.y - 2.5), 0.4, 0.5))), col);\n" +
            "}\n" +
            "float4 back(float2 p, float k) {                       // balloons drift up through the sunshine\n" +
            "    float a = 1.0 - span(k, 0.88, 1.0);\n" +
            "    float4 col = back0(p, k);\n" +
            "    for (int i = 0; i < 3; i++) {\n" +
            "        float fi = float(i), t = span(k, 0.08 + 0.1 * fi, 1.0);\n" +
            "        if (t <= 0.0) continue;\n" +
            "        float2 c = float2(-11.0 + 9.5 * fi + 1.2 * sin(uT * 1.3 + fi * 2.0), -6.0 + 34.0 * t + 3.0 * fi);\n" +
            "        float3 bc = fi < 0.5 ? float3(1.0, 0.36, 0.42) : fi < 1.5 ? float3(0.30, 0.70, 1.0) : float3(0.45, 0.88, 0.50);\n" +
            "        col = over(balloon(p, c, bc, fi) * a, col);\n" +
            "    }\n" +
            "    return col;\n" +
            "}\n";

    // ---- 5. Lowrider: a cartoon dog in shades and a bucket hat; a bouncing lowrider, palms, sunset

    static final String LOWRIDER = 
            "float3 gN = float3(0.0), gF = float3(0.0);\n" +
            "float gSw = 0.0;\n" +
            "float earD(float3 p) {                                   // long floppy ears\n" +
            "    float3 q = float3(p.x, p.y, abs(p.z)) - C;\n" +
            "    float s = 0.15 * sin(uT * 4.0);\n" +
            "    return ell(q - float3(-0.6, -0.5 + s, 3.0), float3(1.1, 2.4, 0.55));\n" +
            "}\n" +
            "float hat(float3 p) {\n" +
            "    float3 e = p - C;\n" +
            "    float h = max(ell(e - float3(-0.15, 1.1, 0.0), float3(3.35, 2.75, 3.3)), 1.7 - e.y);\n" +
            "    return min(h, max(ell(e - float3(0.0, 1.85, 0.0), float3(4.4, 0.9, 4.3)), abs(e.y - 1.75) - 0.12));\n" +
            "}\n" +
            "float map(float3 p, float id) {\n" +
            "    float b = person(p, gSw, gN, gF);\n" +
            "    b = min(b, smin(head(p), muzzle(p), 0.5));\n" +
            "    b = min(min(b, earD(p)), hat(p));\n" +
            "    return min(b, tailD(p, wag(float3(-3.8, 6.4, 0.0), 9.0), 0.6, 0.42));\n" +
            "}\n" +
            "float4 mat(float3 p, float id) {\n" +
            "    float3 fur = float3(0.86, 0.62, 0.34), e = p - C;\n" +
            "    if (hat(p) < 0.1 && head(p) > 0.03) return float4(shade(abs(e.y - 2.0) < 0.3 && e.y > 1.8 ? float3(0.20, 0.20, 0.22) : float3(0.40, 0.78, 0.72), p, 0.15), 0.1);\n" +
            "    if (earD(p) < 0.1) return float4(shade(float3(0.48, 0.30, 0.16), p, 0.2), 0.15);\n" +
            "    if (muzzle(p) < 0.32 && head(p) > 0.02) return muzzleMat(p, float3(0.98, 0.90, 0.76), float3(0.08, 0.06, 0.06));\n" +
            "    if (tailD(p, wag(float3(-3.8, 6.4, 0.0), 9.0), 0.6, 0.42) < 0.1) return float4(fur, 0.15);\n" +
            "    float k = part(p, gSw, gN, gF);\n" +
            "    if (k < 0.5) {\n" +
            "        if (e.x > 1.5 && abs(e.z) > 0.2 && abs(e.z) < 2.1 && abs(e.y - 0.3) < 0.62 - 0.1 * abs(e.z)) {   // square shades\n" +
            "            float g = smoothstep(0.12, 0.0, abs(e.y - 0.55 + 0.5 * (abs(e.z) - 1.0)));\n" +
            "            return float4(mix(float3(0.05, 0.05, 0.07), float3(0.85, 0.55, 0.85), g * 0.7), 1.0);\n" +
            "        }\n" +
            "        if (e.x > 1.5 && abs(e.z) < 0.25 && abs(e.y - 0.55) < 0.1) return float4(0.05, 0.05, 0.07, 1.0);\n" +
            "        return float4(face(p, fur, 0.4, float3(0.40, 0.25, 0.12)), 0.2);\n" +
            "    }\n" +
            "    float4 l = limbs(k, fur, float3(0.92, 0.90, 0.85), float3(0.15, 0.15, 0.18));\n" +
            "    if (l.a >= 0.0) return l;\n" +
            "    float dots = step(0.72, noise(p.xy * 2.2 + p.z));\n" +
            "    return hoodie(p, mix(float3(0.98, 0.48, 0.40), float3(1.0, 0.92, 0.60), dots));          // a loud summer shirt\n" +
            "}\n" +
            "//@studio\n" +
            "float4 hero(float2 p, float k) {\n" +
            "    gM = float3(2.6, -1.1, 0.0); gMR = float3(1.5, 1.05, 1.35);\n" +
            "    gSw = swing() * 0.7;\n" +
            "    float sway = sin(uT * 1.6);\n" +
            "    gN = float3(1.0, 5.6 + 0.4 * sway + 1.5 * uTouch, 2.4);\n" +
            "    gF = float3(1.0 + 1.6 * uTouch, 5.6 - 0.4 * sway + 3.5 * uTouch, -2.4);\n" +
            "    float2 q = p / uPop - float2(0.0, 0.1);\n" +
            "    float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.10, uLean * 0.5 + 0.06 * sway - 0.06 - 0.08 * uTouch);\n" +
            "    return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.75, 0.45, 0.40)), ground(p, 0.0, 4.0));\n" +
            "}\n";

    // ---- 6. Cairo Rock: a sand cat in a black jacket with a red electric guitar; Cairo and the Nile

    static final String CAIRO_ROCK = 
            "float3 gN = float3(0.0), gF = float3(0.0);\n" +
            "float gSw = 0.0;\n" +
            "float earD(float3 p) { return ears(p, float3(-0.2, 2.2, 1.6), float3(-0.3, 4.4, 2.15), 1.05, 0.1); }\n" +
            "float guitar(float3 p) {                                 // a red double-cut electric, the neck to the far side\n" +
            "    float3 b = p - float3(2.25, 5.5, 0.7);\n" +
            "    float2 s = b.yz;\n" +
            "    float body = length(s / float2(1.5, 1.4)) - 1.0;\n" +
            "    body = smin(body, length((s - float2(1.2, -0.9)) / float2(1.0, 0.9)) - 1.0, 0.4);\n" +
            "    body = max(body, -(length(s - float2(1.9, 0.2)) - 0.7));                                // the cutaway\n" +
            "    body = max(body * 0.9, abs(b.x) - 0.3);\n" +
            "    return min(body, cap(p, float3(2.3, 6.4, -0.4), float3(2.4, 9.2, -4.0), 0.25, 0.22));\n" +
            "}\n" +
            "float map(float3 p, float id) {\n" +
            "    float b = person(p, gSw, gN, gF);\n" +
            "    b = min(b, smin(head(p), muzzle(p), 0.6));\n" +
            "    b = min(min(b, earD(p)), guitar(p));\n" +
            "    return min(b, tailD(p, wag(float3(-4.6, 4.0, 0.0), 2.5), 0.35, 0.35));\n" +
            "}\n" +
            "float4 mat(float3 p, float id) {\n" +
            "    float3 fur = float3(0.88, 0.72, 0.48), e = p - C;\n" +
            "    if (guitar(p) < 0.1) {\n" +
            "        float3 b = p - float3(2.25, 5.5, 0.7);\n" +
            "        if (p.y > 6.8) return float4(p.y > 8.7 ? float3(0.1) : float3(0.30, 0.18, 0.10), 0.4);\n" +
            "        if (b.x > 0.2 && abs(b.y + 0.1) < 0.18 && abs(b.z + 0.1) < 0.7) return float4(0.85, 0.85, 0.88, 1.0);    // the pickups\n" +
            "        if (b.x > 0.2 && length((b.yz - float2(-0.3, 0.5)) / float2(0.9, 0.7)) < 1.0) return float4(0.96, 0.95, 0.92, 0.6);  // pickguard\n" +
            "        return float4(float3(0.85, 0.08, 0.12) * (0.85 + 0.15 * sat(b.y)), 1.0);\n" +
            "    }\n" +
            "    if (tailD(p, wag(float3(-4.6, 4.0, 0.0), 2.5), 0.35, 0.35) < 0.1) return float4(step(0.5, fract(length(p - float3(-1.9, 4.4, 0.0)) * 0.9)) > 0.5 ? fur : fur * 0.45, 0.15);\n" +
            "    if (earD(p) < 0.1 && head(p) > 0.05) return float4(e.x > -0.1 && e.y < 3.6 ? float3(0.98, 0.78, 0.72) : fur * 0.85, 0.2);\n" +
            "    if (muzzle(p) < 0.32 && head(p) > 0.02) {\n" +
            "        float3 m = (p - C - gM) / gMR;\n" +
            "        if (m.x > 0.2 && abs(m.z) > 0.55 && abs(m.y + 0.1 - (abs(m.z) - 0.55) * 0.3) < 0.05) return float4(0.3, 0.25, 0.2, 0.5);   // whiskers\n" +
            "        return muzzleMat(p, float3(0.99, 0.95, 0.88), float3(0.92, 0.50, 0.50));\n" +
            "    }\n" +
            "    float k = part(p, gSw, gN, gF);\n" +
            "    if (k < 0.5) {\n" +
            "        if (e.y > 1.4 && e.x > 0.0 && abs(e.z) < 0.9 && fract(e.z * 1.4 + 0.5) < 0.3) return float4(fur * 0.5, 0.2);  // the forehead stripes\n" +
            "        if (noise(e.yz * 2.5 + e.x) > 0.74 && e.x < 1.0) return float4(fur * 0.55, 0.2);                           // spots\n" +
            "        return float4(face(p, fur, 0.35, fur * 0.4), 0.2);\n" +
            "    }\n" +
            "    if (p.y > 8.6 && p.y < 9.3) return float4(1.0, 0.80, 0.30, 1.0);                                                // a gold collar\n" +
            "    float4 l = limbs(k, fur, float3(0.22, 0.24, 0.35), float3(0.95, 0.93, 0.88));\n" +
            "    if (l.a >= 0.0) return l;\n" +
            "    float3 q = float3(p.xy, abs(p.z));\n" +
            "    if (p.x > 1.4 && q.z < 0.8 && p.y > 4.0) return float4(0.95, 0.94, 0.90, 0.1);                                  // a white tee\n" +
            "    return float4(shade(float3(0.10, 0.10, 0.11), p, 0.1), 0.55);                                                    // a black jacket\n" +
            "}\n" +
            "//@studio\n" +
            "float4 hero(float2 p, float k) {\n" +
            "    gM = float3(2.7, -1.2, 0.0); gMR = float3(0.85, 0.75, 1.15);\n" +
            "    gSw = swing() * 0.7;\n" +
            "    float strum = sin(uT * (uTouch > 0.5 || uScene > 0.5 ? 16.0 : 6.0));\n" +
            "    gN = float3(2.8, 5.8 + 0.5 * strum, 1.4);\n" +
            "    gF = float3(2.6, 8.4, -3.2);\n" +
            "    float2 q = p / uPop - float2(0.0, 0.1);\n" +
            "    float3x3 R = pose(-0.95 - (1.0 - uYaw) * 0.6, 0.12, uLean * 0.5 + 0.04 * strum * uTouch);\n" +
            "    return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.75, 0.45, 0.35)), ground(p, 0.0, 4.0));\n" +
            "}\n";

    // ---- 7. Black Rose: a black wolf in a hoodie with a silver chain, a black rose; moon and chains

    static final String BLACK_ROSE = 
            "float3 gN = float3(0.0), gF = float3(0.0);\n" +
            "float gSw = 0.0;\n" +
            "float earD(float3 p) { return ears(p, float3(-0.6, 2.0, 1.5), float3(-1.0, 5.0, 2.0), 1.05, 0.1); }\n" +
            "float rose(float3 p) {\n" +
            "    float3 top = gN + float3(0.5, 2.4, -0.2);\n" +
            "    return min(cap(p, gN, top, 0.12, 0.12), length(p - top - float3(0.0, 0.5, 0.0)) - 0.75 - 0.12 * sin(atan(p.z - top.z, p.x - top.x) * 5.0 + (p.y - top.y) * 6.0));\n" +
            "}\n" +
            "float map(float3 p, float id) {\n" +
            "    float b = person(p, gSw, gN, gF);\n" +
            "    b = min(b, smin(head(p), muzzle(p), 0.6));\n" +
            "    b = min(min(b, earD(p)), rose(p));\n" +
            "    return min(b, tailD(p, wag(float3(-4.6, 3.6, 0.0), 1.5), 0.9, 1.15));\n" +
            "}\n" +
            "float4 mat(float3 p, float id) {\n" +
            "    float3 fur = float3(0.16, 0.16, 0.19), pale = float3(0.72, 0.72, 0.76), e = p - C;\n" +
            "    if (rose(p) < 0.1) {\n" +
            "        if (p.y > gN.y + 2.5) return float4(mix(float3(0.10, 0.01, 0.03), float3(0.38, 0.03, 0.09), noise(p.xy * 6.0)), 0.8);\n" +
            "        return float4(0.10, 0.18, 0.10, 0.3);\n" +
            "    }\n" +
            "    if (tailD(p, wag(float3(-4.6, 3.6, 0.0), 1.5), 0.9, 1.15) < 0.1) return float4(shade(fur, p, 0.3), 0.15);\n" +
            "    if (earD(p) < 0.1 && head(p) > 0.05) return float4(e.x > -0.4 && e.y < 3.8 ? float3(0.45, 0.30, 0.40) : fur, 0.2);\n" +
            "    if (muzzle(p) < 0.32 && head(p) > 0.02) return muzzleMat(p, pale, float3(0.05, 0.05, 0.06));\n" +
            "    float k = part(p, gSw, gN, gF);\n" +
            "    if (k < 0.5) {\n" +
            "        if (e.x > 1.5) {                                                                   // pale eyes with violet irises\n" +
            "            float2 f = float2(e.y - 0.2, abs(e.z) - 1.15);\n" +
            "            float bl = mix(1.0, 0.12, uBlink);\n" +
            "            if (length(f / float2(0.62 * bl, 0.48)) < 1.0) {\n" +
            "                if (bl < 0.5) return float4(0.05, 0.05, 0.06, 0.3);\n" +
            "                if (length((f - float2(0.18, -0.12)) / 0.13) < 1.0) return float4(1.0, 1.0, 1.0, 1.0);\n" +
            "                return float4(length(f) < 0.3 ? float3(0.05) : float3(0.62, 0.40, 0.95), 1.0);\n" +
            "            }\n" +
            "            if (e.y < -0.4) return float4(pale, 0.2);\n" +
            "        }\n" +
            "        return float4(face(p, fur, 0.0, pale), 0.2);\n" +
            "    }\n" +
            "    float4 l = limbs(k, fur, float3(0.09, 0.09, 0.10), float3(0.07, 0.07, 0.08));\n" +
            "    if (l.a >= 0.0) return l;\n" +
            "    if (p.x > 1.0) {                                                                       // a silver chain across the chest\n" +
            "        float2 c = float2(p.y - 7.2 + 0.18 * sq(p.z), p.z);\n" +
            "        float ln = fract(p.z * 2.4);\n" +
            "        if (abs(c.x) < 0.16 + 0.08 * step(0.5, ln) && abs(p.z) < 1.9) return float4(float3(0.78, 0.80, 0.85) * (0.75 + 0.25 * step(0.5, ln)), 1.0);\n" +
            "    }\n" +
            "    return hoodie(p, float3(0.09, 0.09, 0.10));\n" +
            "}\n" +
            "//@studio\n" +
            "float4 hero(float2 p, float k) {\n" +
            "    gM = float3(2.5, -1.2, 0.0); gMR = float3(1.45, 0.9, 1.15);\n" +
            "    gSw = swing() * 0.7;\n" +
            "    float lift = max(uTouch, uScene * span(k, 0.1, 0.3));\n" +
            "    gN = mix(float3(1.4, 5.6, 2.2), float3(3.0, 6.6, 1.8), lift);\n" +
            "    gF = float3(0.9, 5.4, -2.4);\n" +
            "    float2 q = p / uPop - float2(0.0, 0.1);\n" +
            "    float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.14 + 0.1 * lift, uLean * 0.5);\n" +
            "    return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.35, 0.30, 0.45)), ground(p, 0.0, 4.0));\n" +
            "}\n";

    static final String BLACK_ROSE_X = 
            "float4 chain(float2 p, float x0, float len, float t) {  // a hanging chain, swaying a little\n" +
            "    float sw = 0.06 * sin(uT * 1.4 + t);\n" +
            "    float2 q = rot(p - float2(x0, 30.0), sw) / 1.8;                 // links 1.8 units each\n" +
            "    if (q.y > 0.0 || q.y < -len / 1.8) return float4(0.0);\n" +
            "    float i = floor(-q.y / 1.1), f = fract(-q.y / 1.1) - 0.5;\n" +
            "    float d = mod(i, 2.0) < 0.5 ? abs(length(float2(q.x / 0.6, f)) - 0.42) - 0.1 : abs(q.x) - 0.16 + step(0.3, abs(f)) * 9.0;\n" +
            "    return ink(float3(0.62, 0.64, 0.70) * (0.7 + 0.4 * sat(0.5 - q.x)), cov(d * 1.8));\n" +
            "}\n" +
            "float4 back(float2 p, float k) {                       // chains come down from the dark\n" +
            "    float a = smoothstep(0.0, 0.25, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float4 col = back0(p, k);\n" +
            "    float dn = easeOut(span(k, 0.05, 0.45));\n" +
            "    col = over(chain(p + float2(0.0, 14.0 * (1.0 - dn)), -11.5, 16.0, 0.0) * a, col);\n" +
            "    col = over(chain(p + float2(0.0, 14.0 * (1.0 - dn)), 11.0, 12.0, 2.0) * a, col);\n" +
            "    return col;\n" +
            "}\n";

    // ---- 8. Phoenix: a little firebird with a flame crest; rising from embers, a heartbeat line ----

    static final String PHOENIX = 
            "float3 gN = float3(0.0), gF = float3(0.0);\n" +
            "float gSw = 0.0;\n" +
            "float beak(float3 p) { return cap(p, C + float3(2.6, -0.5, 0.0), C + float3(4.3, -0.9, 0.0), 0.75, 0.08); }\n" +
            "float crest(float3 p) {\n" +
            "    float3 e = p - C;\n" +
            "    float d = 1e3;\n" +
            "    for (int i = 0; i < 3; i++) {\n" +
            "        float fi = float(i) - 1.0, f = 0.25 * sin(uT * 7.0 + fi * 2.0);\n" +
            "        d = min(d, cap(e, float3(-0.2 - 0.6 * fi * fi, 2.6, fi * 0.9), float3(-1.4 - 0.9 * fi * fi + f, 5.6 - 0.8 * fi * fi, fi * 1.6), 0.75, 0.12));\n" +
            "    }\n" +
            "    return d;\n" +
            "}\n" +
            "float map(float3 p, float id) {\n" +
            "    float b = min(person(p, gSw, gN, gF), beak(p));\n" +
            "    return smin(b, crest(p), 0.3);\n" +
            "}\n" +
            "float4 mat(float3 p, float id) {\n" +
            "    float3 e = p - C;\n" +
            "    if (beak(p) < 0.1) return float4(1.0, 0.78, 0.22, 0.8);\n" +
            "    float fire = sat(e.y / 5.5 + 0.2 * noise(float2(e.x * 2.0, e.y * 2.0 - uT * 4.0)));\n" +
            "    if (crest(p) < 0.1 && head(p) > 0.03) return float4(mix(float3(1.0, 0.35, 0.08), float3(1.0, 0.90, 0.35), fire), 0.4);\n" +
            "    float k = part(p, gSw, gN, gF);\n" +
            "    float3 red = float3(0.95, 0.30, 0.10);\n" +
            "    if (k < 0.5) {\n" +
            "        if (e.x > 1.0 && length(float2((e.y + 0.25) / 1.35, abs(e.z) / 2.2)) < 1.0 - 0.25 * sat(e.y)) return float4(face(p, float3(1.0, 0.78, 0.35), 0.0, red * 0.6), 0.2);  // a golden face\n" +
            "        return float4(shade(red, p, 0.25), 0.2);\n" +
            "    }\n" +
            "    if (k > 3.5) return float4(1.0, 0.75, 0.25, 0.3);                                       // feather tips\n" +
            "    float4 l = limbs(k, red, float3(0.35, 0.08, 0.06), float3(1.0, 0.70, 0.20));\n" +
            "    if (l.a >= 0.0) return l;\n" +
            "    float sc = smoothstep(0.2, 0.0, abs(fract(p.y * 1.3 + 0.35 * abs(sin(p.z * 2.2))) - 0.5) - 0.3);   // soft feather rows\n" +
            "    float3 c = mix(float3(0.95, 0.30, 0.08), float3(1.0, 0.62, 0.18), sat((8.6 - p.y) / 5.0));\n" +
            "    return float4(shade(c * (0.9 + 0.1 * sc), p, 0.15), 0.25);\n" +
            "}\n" +
            "//@studio\n" +
            "float4 hero(float2 p, float k) {\n" +
            "    gSw = swing();\n" +
            "    float h = max(uTouch, uScene * span(k, 0.05, 0.2));\n" +
            "    gN = mix(float3(1.0, 5.4, 2.4), float3(2.5, 7.8, 0.9), h);\n" +
            "    gF = mix(float3(1.0, 5.4, -2.4), float3(1.4, 11.5, -3.6), uScene * span(k, 0.35, 0.5));\n" +
            "    float2 q = p / uPop - float2(0.0, 0.1);\n" +
            "    float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12, uLean * 0.5);\n" +
            "    return over(model(q - float2(0.0, 9.0), R, float3(0.0, 9.0, 0.0), 11.5, 0.0, float3(0.90, 0.40, 0.20)), ground(p, 0.0, 4.0));\n" +
            "}\n";

    static final String PHOENIX_X = 
            "float4 back(float2 p, float k) {                       // embers glow on the ground and rise\n" +
            "    float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));\n" +
            "    float4 col = back0(p, k);\n" +
            "    col = over(ink(float3(1.0, 0.45, 0.12), a * 0.6 * exp(-sq(p.x / 6.0) - sq((p.y - 0.3) / 1.0)) * (0.8 + 0.2 * sin(uT * 13.0))), col);\n" +
            "    for (int i = 0; i < 10; i++) {\n" +
            "        float fi = float(i), r = h1(fi * 7.3), t = fract(uT * (0.25 + 0.2 * r) + r);\n" +
            "        float2 c = float2((r - 0.5) * 16.0 + 1.5 * sin(t * 6.0 + fi), 0.5 + t * 22.0);\n" +
            "        float g = exp(-dot(p - c, p - c) / 0.18) * (1.0 - t) * a;\n" +
            "        col = over(light(mix(float3(1.8, 0.9, 0.3), float3(1.6, 0.3, 0.1), t) * g), col);\n" +
            "    }\n" +
            "    return col;\n" +
            "}\n";

    private static final String[] CHARS = {MIC_DROP, STORM_KEYS, ORBIT, PAPER_PLANE, LOWRIDER, CAIRO_ROCK, BLACK_ROSE, PHOENIX};
    private static final String[] EXTRAS = {MIC_DROP_X, "", ORBIT_X, PAPER_PLANE_X, "", "", BLACK_ROSE_X, PHOENIX_X};

    /** The bar program for vibe {@code i} (0 = the first in the pack), set in mood {@code i} (see {@link MoodShaders}). */
    static String source(int i) {
        String scene = MoodShaders.scene(i), extra = EXTRAS[i];
        if (extra.contains("float4 back(")) scene = scene.replace("float4 back(", "float4 back0(");
        if (extra.contains("float4 front(")) scene = scene.replace("float4 front(", "float4 front0(");
        int at = scene.indexOf("//@scene");
        return SeekBarShaders.LIB + CountryShaders.LIB + MoodShaders.MLIB + VLIB
                + scene.substring(0, at) + CHARS[i].replace("//@studio", SeekBarShaders.STUDIO) + scene.substring(at)
                + extra + CountryShaders.MAIN;
    }
}

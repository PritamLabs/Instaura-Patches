/* Derived from InstaEclipse v1.0.0, GPL-3.0-only; see cosmetics-upstream licenses. */
package app.hushgram.extension.instagram.cosmetics;

/**
 * Palestine: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/palestine.md
 */
final class PalestineScene {

    private PalestineScene() {}

    // Palestine: the Dome of the Rock stands at 6 o'clock on its stone platform, raymarched and
    // lit: marble lower walls, blue and white tiles with arched windows, the tiled drum, the gold dome
    // with its crescent finial. It turns a quarter turn every 24 s (the plan repeats every quarter)
    // while a light sweeps the gold. The band is a run of glazed Ottoman tiles with marble rims.
    static final String RING = "float palSat(float x) { return clamp(x, 0.0, 1.0); }\n" +
"float palOct(float2 p, float r) {\n" +
"    const float2 k = float2(-0.9238795, 0.3826834);\n" +
"    p = abs(p);\n" +
"    p -= 2.0 * min(dot(k, p), 0.0) * k;\n" +
"    p -= 2.0 * min(dot(float2(-k.x, k.y), p), 0.0) * float2(-k.x, k.y);\n" +
"    p -= float2(clamp(p.x, -0.4142136 * r, 0.4142136 * r), r);\n" +
"    return length(p) * sign(p.y);\n" +
"}\n" +
"float palPrism(float3 p, float r, float y0, float y1) {\n" +
"    float2 w = float2(palOct(p.xz, r), abs(p.y - 0.5 * (y0 + y1)) - 0.5 * (y1 - y0));\n" +
"    return min(max(w.x, w.y), 0.0) + length(max(w, 0.0));\n" +
"}\n" +
"float palCyl(float3 p, float r, float y0, float y1) {\n" +
"    float2 d = float2(length(p.xz) - r, abs(p.y - 0.5 * (y0 + y1)) - 0.5 * (y1 - y0));\n" +
"    return min(max(d.x, d.y), 0.0) + length(max(d, 0.0));\n" +
"}\n" +
"// The building in metres, y up from the platform top. Finial drawn 1.6x so it reads small.\n" +
"float palMap(float3 p) {\n" +
"    float d = palPrism(p, 25.5, -2.6, 0.0);                       // the raised platform\n" +
"    d = min(d, palPrism(p, 24.0, 0.0, 11.0));                     // the octagon, sides 19.9 m\n" +
"    d = min(d, palPrism(p, 24.35, 11.0, 12.0));                   // parapet\n" +
"    float2 s = abs(p.xz); s = s.x > s.y ? s.yx : s;\n" +
"    d = min(d, max(sdBox(s - float2(0.0, 25.0), float2(4.2, 1.6)), abs(p.y - 3.6) - 3.6));   // four porches\n" +
"    d = min(d, palCyl(p, 11.5, 11.0, 20.2));                      // the drum\n" +
"    float r = length(p.xz);\n" +
"    float k = length((p - float3(0.0, 20.0, 0.0)) / float3(10.7, 12.6, 10.7));\n" +
"    float dome = (k - 1.0) * 10.7;\n" +
"    float cone = (r - (35.0 - p.y) * 0.62) * 0.85;\n" +
"    dome = max(smin(dome, max(cone, 20.0 - p.y), 2.2), 20.0 - p.y);\n" +
"    d = min(d, dome);\n" +
"    d = min(d, max(r - 0.55, abs(p.y - 36.5) - 3.0));               // finial rod\n" +
"    d = min(d, length(p - float3(0.0, 36.2, 0.0)) - 1.05);\n" +
"    // the crescent, crossed so it looks the same after each quarter turn\n" +
"    float2 c = p.xy - float2(0.0, 40.6), c2 = p.zy - float2(0.0, 40.6);\n" +
"    float cr = max(max(length(c) - 1.8, 1.45 - length(c - float2(0.0, 0.75))), abs(p.z) - 0.4);\n" +
"    cr = min(cr, max(max(length(c2) - 1.8, 1.45 - length(c2 - float2(0.0, 0.75))), abs(p.x) - 0.4));\n" +
"    return min(d, cr);\n" +
"}\n" +
"// Albedo (rgb) and gloss (a). pm = metres per pixel, used to soften patterns too fine to draw.\n" +
"float4 palMat(float3 p, float pm, float4 sweep) {\n" +
"    float r = length(p.xz), e = pm * 0.7;\n" +
"    if (p.y > 20.1 && r < 11.0 || p.y > 33.0) {\n" +
"        float3 g = float3(0.95, 0.68, 0.24);\n" +
"        float sw = (dot(p - float3(0.0, 27.0, 0.0), sweep.xyz) - sweep.w) / 3.5;\n" +
"        g = mix(g, float3(1.0, 0.93, 0.66), 0.8 * exp(-sw * sw));\n" +
"        return float4(g, 1.0);\n" +
"    }\n" +
"    if (p.y < -0.05) {\n" +
"        float l = smoothstep(e, -e, abs(fract(p.y / 1.07) - 0.5) * 1.07 - 0.45) * 0.12;\n" +
"        return float4(float3(0.78, 0.7, 0.57) * (1.0 - l), 0.15);\n" +
"    }\n" +
"    float a = atan(p.z, p.x);\n" +
"    if (p.y > 12.05 && r < 11.7) {                                  // the drum\n" +
"        float3 c = float3(0.13, 0.32, 0.68);\n" +
"        float u = abs(fract(a * 16.0 / TAU) - 0.5) * TAU * 11.5 / 16.0;\n" +
"        float w = smoothstep(e, -e, u - 0.95) * smoothstep(e, -e, max(13.6 - p.y, p.y - 16.6 - sqrt(max(0.9 - u * u, 0.0)) * 0.9));\n" +
"        c = mix(c, float3(0.03, 0.06, 0.16), w);\n" +
"        float band = smoothstep(e, -e, abs(p.y - 18.6) - 0.9);\n" +
"        float gl = mix(step(0.55, vnoise(float2(fract(a * 16.0 / TAU) * 6.0, p.y * 3.0))), 0.35, palSat(pm - 0.5));\n" +
"        c = mix(c, mix(float3(0.06, 0.14, 0.42), float3(0.93, 0.94, 0.96), gl), band);\n" +
"        c = mix(c, float3(0.35, 0.68, 0.8), smoothstep(e, -e, abs(p.y - 12.6) - 0.35));\n" +
"        return float4(c, 0.55);\n" +
"    }\n" +
"    if (p.y > 11.6 && r < 23.5) return float4(0.36, 0.39, 0.44, 0.5);  // the lead roof\n" +
"    if (p.y > 10.95) return float4(0.3, 0.6, 0.74, 0.5);             // parapet\n" +
"    const float sec = 0.7853982;\n" +
"    float n = floor(a / sec + 0.5);\n" +
"    float2 f = rot(p.xz, -n * sec);                                   // f.x out, f.y along the face\n" +
"    if (f.x < 23.8) return float4(0.9, 0.87, 0.8, 0.3);               // the porches\n" +
"    if (p.y < 4.6) {                                                  // marble with panels\n" +
"        float pu = abs(fract(f.y / 2.84 + 0.5) - 0.5) * 2.84;\n" +
"        float pan = smoothstep(e, -e, pu - 1.1) * smoothstep(e, -e, abs(p.y - 2.5) - 1.5);\n" +
"        return float4(mix(float3(0.93, 0.91, 0.87), float3(0.8, 0.8, 0.82), pan * 0.6), 0.45);\n" +
"    }\n" +
"    float3 c = float3(0.12, 0.31, 0.66);\n" +
"    float u = abs(fract(f.y / 2.84 + 0.5) - 0.5) * 2.84;\n" +
"    float fr = smoothstep(e, -e, u - 1.0) * smoothstep(e, -e, max(5.5 - p.y, p.y - 8.6 - sqrt(max(1.0 - u * u, 0.0))));\n" +
"    c = mix(c, float3(0.3, 0.64, 0.8), fr);\n" +
"    float w = smoothstep(e, -e, u - 0.72) * smoothstep(e, -e, max(5.9 - p.y, p.y - 8.4 - sqrt(max(0.52 - u * u, 0.0))));\n" +
"    c = mix(c, float3(0.03, 0.06, 0.16), w);\n" +
"    float band = smoothstep(e, -e, abs(p.y - 10.25) - 0.6);\n" +
"    float gl = mix(step(0.55, vnoise(float2(f.y * 2.0, p.y * 3.0))), 0.35, palSat(pm - 0.5));\n" +
"    c = mix(c, mix(float3(0.06, 0.14, 0.42), float3(0.93, 0.94, 0.96), gl), band);\n" +
"    c = mix(c, float3(0.86, 0.9, 0.92), smoothstep(-e, e, abs(f.y) - 9.45));       // the corners\n" +
"    return float4(c, 0.55);\n" +
"}\n" +
"// Camera: pitch looks down a little, yaw turns the building.\n" +
"float3 palW(float3 v, float cy, float sy, float cp, float sp) {\n" +
"    v = float3(v.x, cp * v.y - sp * v.z, sp * v.y + cp * v.z);\n" +
"    return float3(cy * v.x + sy * v.z, v.y, -sy * v.x + cy * v.z);\n" +
"}\n" +
"float3 palV(float3 v, float cy, float sy, float cp, float sp) {\n" +
"    v = float3(cy * v.x - sy * v.z, v.y, sy * v.x + cy * v.z);\n" +
"    return float3(v.x, cp * v.y + sp * v.z, -sp * v.y + cp * v.z);\n" +
"}\n" +
"// The hero, h in strokes from the band's bottom centre (y up). Premultiplied.\n" +
"float4 palDome(float2 h) {\n" +
"    const float S = 9.5, PIV = 17.0;\n" +
"    float pm = S / uW;\n" +
"    float2 m = (h - float2(0.0, -0.33)) * S;\n" +
"    float yaw = 0.3 + uT / 24.0 * 1.5707963, pit = -0.1;\n" +
"    float cy = cos(yaw), sy = sin(yaw), cp = cos(pit), sp = sin(pit);\n" +
"    float3 ro = palW(float3(m.x, m.y - PIV, 60.0), cy, sy, cp, sp) + float3(0.0, PIV, 0.0);\n" +
"    float3 rd = palW(float3(0.0, 0.0, -1.0), cy, sy, cp, sp);\n" +
"    float t = 20.0, md = 1e3, mt = 20.0;\n" +
"    for (int i = 0; i < 28; i++) {\n" +
"        float d = palMap(ro + rd * t);\n" +
"        if (d < md) { md = d; mt = t; }\n" +
"        if (d < 0.02 || t > 100.0) break;\n" +
"        t += d * 0.95;\n" +
"    }\n" +
"    float a = smoothstep(pm * 0.9, 0.0, md - 0.02);\n" +
"    float ol = smoothstep(pm * 2.2, pm * 0.6, md);\n" +
"    float4 c = float4(0.0);\n" +
"    c = over(c, float3(0.05, 0.04, 0.06), ol * 0.85);\n" +
"    if (a <= 0.0) return c;\n" +
"    float3 p = ro + rd * mt;\n" +
"    float2 k = float2(0.05, -0.05);\n" +
"    float3 n = normalize(k.xyy * palMap(p + k.xyy) + k.yyx * palMap(p + k.yyx) + k.yxy * palMap(p + k.yxy) + k.xxx * palMap(p + k.xxx));\n" +
"    float3 w = palV(n, cy, sy, cp, sp);\n" +
"    float3 key = normalize(float3(-0.5, 0.7, 0.5)), kl = palW(key, cy, sy, cp, sp);\n" +
"    float sh = 1.0, st = 1.0;\n" +
"    for (int i = 0; i < 5; i++) { float d = palMap(p + n * 0.2 + kl * st); sh = min(sh, 4.0 * d / st); st += clamp(d, 1.0, 6.0); }\n" +
"    sh = smoothstep(0.0, 1.0, palSat(sh));\n" +
"    float ao = palSat(0.45 + 0.55 * palMap(p + n * 2.5) / 2.5);\n" +
"    float4 mt4 = palMat(p, pm, float4(palW(float3(0.8, 0.6, 0.3), cy, sy, cp, sp), -24.0 + 48.0 * fract(uT / 6.0)));\n" +
"    float3 alb = mt4.rgb * mt4.rgb;\n" +
"    float nl = dot(w, key), dif = palSat(nl) * sh;\n" +
"    float gold = step(0.9, mt4.a);\n" +
"    float3 col = alb * (float3(2.4, 2.2, 1.95) * dif + float3(0.45, 0.52, 0.7) * (0.5 + 0.5 * w.y) * ao + float3(0.5, 0.42, 0.3) * palSat(-w.y) * 0.6) * (1.0 - 0.7 * gold);\n" +
"    float3 hv = normalize(key + float3(0.0, 0.0, 1.0));\n" +
"    float3 sc = mt4.a > 0.9 ? float3(1.0, 0.8, 0.45) : float3(1.0);\n" +
"    col += sc * mt4.a * pow(palSat(dot(w, hv)), 40.0) * 2.2 * sh;\n" +
"    float fr = pow(1.0 - palSat(w.z), 3.0);\n" +
"    float3 rf = reflect(float3(0.0, 0.0, -1.0), w);\n" +
"    col += gold * alb * (0.12 + 1.5 * smoothstep(-0.1, 0.75, rf.y) * (0.5 + 0.5 * sh) + 0.8 * smoothstep(0.3, -0.6, rf.x) * smoothstep(-0.3, 0.3, rf.y)) * ao;\n" +
"    col += float3(0.75, 0.85, 1.0) * fr * palSat(0.3 + 0.8 * w.y - 0.4 * w.x) * 0.35 * ao;\n" +
"    col = col * (2.2 * col + 0.05) / (col * (2.1 * col + 0.62) + 0.14);\n" +
"    return over(c, sqrt(clamp(col, 0.0, 1.0)), a);\n" +
"}\n" +
"// An olive sprig lying along the band: q in strokes, x along the stem (0..2.6), y across.\n" +
"float4 palSprig(float4 c, float2 q, float sw) {\n" +
"    q = rot(q, sw);\n" +
"    float st = sdSeg(q, float2(0.0, 0.0), float2(2.5, 0.0)) - 0.05;\n" +
"    float lf = 1e3, ol = 1e3;\n" +
"    for (int i = 0; i < 5; i++) {\n" +
"        float fi = float(i), sd = mod(fi, 2.0) * 2.0 - 1.0;\n" +
"        float2 b = float2(0.35 + fi * 0.5, 0.0);\n" +
"        float2 l = rot(q - b, -sd * 0.75) - float2(0.34, 0.0);\n" +
"        lf = min(lf, sdEllipse(l, float2(0.36, 0.1)));\n" +
"    }\n" +
"    ol = min(sdEllipse(q - float2(1.15, 0.22), float2(0.13, 0.16)), sdEllipse(q - float2(1.95, -0.22), float2(0.12, 0.15)));\n" +
"    float d = min(min(st, lf), ol);\n" +
"    c = over(c, float3(0.04, 0.05, 0.03), fill(d - 0.09) * 0.9);\n" +
"    float3 lc = mix(float3(0.33, 0.42, 0.24), float3(0.62, 0.7, 0.55), palSat(0.5 + q.y * 2.0));\n" +
"    c = over(c, float3(0.36, 0.3, 0.2), fill(st));\n" +
"    c = over(c, lc, fill(lf));\n" +
"    c = over(c, float3(0.24, 0.2, 0.26), fill(ol));\n" +
"    c = over(c, float3(0.75, 0.7, 0.8), fill(length(q - float2(1.1, 0.27)) - 0.035) + fill(length(q - float2(1.9, -0.17)) - 0.035));\n" +
"    return c;\n" +
"}\n" +
"// A watermelon slice standing on the band, rind down: q in strokes, x forward, y up.\n" +
"float4 palMelon(float4 c, float2 q) {\n" +
"    float2 m = q - float2(0.0, 1.2);\n" +
"    float disc = sdCircle(m, 0.95);\n" +
"    float hs = max(disc, m.y);\n" +
"    c = over(c, float3(0.05, 0.04, 0.04), fill(hs - 0.12) * 0.9);\n" +
"    float lit = palSat(0.55 - 0.45 * (m.x * 0.7 + m.y * 0.7) / 0.95);\n" +
"    c = over(c, mix(float3(0.06, 0.3, 0.12), float3(0.22, 0.62, 0.28), lit), fill(hs));\n" +
"    c = over(c, float3(0.95, 0.96, 0.86), fill(max(disc + 0.17, m.y)));\n" +
"    float3 fl = mix(float3(0.7, 0.08, 0.12), float3(1.0, 0.3, 0.32), palSat(0.4 - m.x * 0.5 - m.y * 0.8));\n" +
"    c = over(c, fl, fill(max(disc + 0.27, m.y)));\n" +
"    float2 s = float2(fract(m.x / 0.38 + 0.5) - 0.5, m.y + 0.36) * float2(0.38, 1.0);\n" +
"    c = over(c, float3(0.07, 0.04, 0.04), fill(sdEllipse(s, float2(0.05, 0.09))) * step(abs(m.x), 0.5));\n" +
"    c = over(c, float3(1.0), 0.55 * fill(sdEllipse(m - float2(-0.38, -0.2), float2(0.18, 0.05))) * step(m.y, 0.0));\n" +
"    return c;\n" +
"}\n" +
"// Keffiyeh cloth: white cotton, the black fishnet woven over and under in the middle, bold\n" +
"// edge lines, the olive-leaf zigzag inside and thin green and red lines outside. The cloth\n" +
"// ripples round the ring and a sheen of light runs along it.\n" +
"float4 ring(float2 p) {\n" +
"    float v = rv(p);\n" +
"    float4 c = float4(0.0);\n" +
"    float id;\n" +
"    float n = fit(1.15);\n" +
"    float2 g = cells(p, n, 0.0, id);\n" +
"    float cl = ringLen() / n;\n" +
"    float tu = turns(p);\n" +
"    float fw = sin(tu * TAU * 7.0 - uT * TAU / 3.0), fw2 = cos(tu * TAU * 7.0 - uT * TAU / 3.0);\n" +
"    float s = clamp(v / 0.5 + 0.08 * fw, -1.0, 1.0);\n" +
"    float2 rd = normalize(p);\n" +
"    float lam = 0.86 + 0.16 * (dot(rd, normalize(float2(-0.55, -0.83))) * s * 0.85 + sqrt(1.0 - s * s) * 0.5);\n" +
"    lam *= 0.93 + 0.09 * fw2;\n" +
"    lam *= 1.0 - 0.18 * pow(abs(s), 6.0);\n" +
"    float u = g.x / cl;\n" +
"    float a1 = u + v / cl, a2 = u - v / cl;\n" +
"    float d1 = abs(fract(a1 + 0.5) - 0.5) * cl, d2 = abs(fract(a2 + 0.5) - 0.5) * cl;\n" +
"    float top = mod(floor(a1 + 0.5) + floor(a2 + 0.5), 2.0);\n" +
"    float dt = top > 0.5 ? d1 : d2, db = top > 0.5 ? d2 : d1;\n" +
"    float inNet = fill(abs(v) - 0.29);\n" +
"    float3 t = float3(0.97, 0.96, 0.92) * (1.0 - 0.07 * vnoise(float2(g.x * 7.0 + id * 3.1, v * 9.0)));\n" +
"    t *= 1.0 - 0.3 * fill(dt - 0.1) * (1.0 - fill(dt - 0.045)) * inNet;              // shadow of the top thread\n" +
"    t = mix(t, float3(0.08), fill(db - 0.045) * inNet * (1.0 - 0.85 * fill(dt - 0.085)));\n" +
"    t = mix(t, float3(0.05) + 0.28 * palSat(1.0 - dt / 0.05), fill(dt - 0.045) * inNet);\n" +
"    t = mix(t, float3(0.05), fill(abs(abs(v) - 0.35) - 0.035));                    // bold edge lines\n" +
"    float zz = abs(fract(g.x / 0.34 + 0.5) - 0.5) * 0.34;\n" +
"    t = mix(t, float3(0.06), fill(abs(-v - 0.445 + (zz - 0.085) * 0.55) - 0.02));    // olive-leaf zigzag\n" +
"    t = mix(t, float3(0.0, 0.52, 0.26), fill(abs(v - 0.42) - 0.028));\n" +
"    t = mix(t, float3(0.86, 0.08, 0.16), fill(abs(v - 0.475) - 0.025));\n" +
"    float3 col = t * lam;\n" +
"    float gp = fract(tu - uT / 6.0 + 0.5) - 0.5, gp2 = fract(tu + uT / 8.0) - 0.5;\n" +
"    float rim = pow(palSat(1.0 - abs(s + 0.4) * 1.5), 2.0);\n" +
"    col += float3(1.0, 0.95, 0.85) * rim * (0.05 + 0.3 * exp(-gp * gp * 60.0) + 0.12 * exp(-gp2 * gp2 * 150.0));\n" +
"    c = over(c, float3(0.03, 0.03, 0.04), fill(abs(v) - 0.6) * 0.9);\n" +
"    c = over(c, clamp(col, 0.0, 1.0), band(p));\n" +
"    // A watermelon slice walks round the cloth, rocking.\n" +
"    float pos = uT / 24.0 + 0.25;\n" +
"    float2 q = at(p, pos);\n" +
"    if (abs(q.x) < 2.0 && q.y < 1.0 && q.y > -3.6) {\n" +
"        q.y = -q.y;\n" +
"        float rk = 0.14 * sin(uT * TAU / 1.5);\n" +
"        q = rot(q - float2(0.0, 0.5), rk) + float2(0.0, 0.5);\n" +
"        c = palMelon(c, (q - float2(0.0, 0.5)) / 1.3 + float2(0.0, 0.5));\n" +
"    }\n" +
"    // Olive sprigs on the band each side of the hero, swaying a little.\n" +
"    float2 h = float2(p.x, uR - p.y) / uW;\n" +
"    if (abs(h.x) > 2.6 && abs(h.x) < 7.2 && p.y > 0.0) {\n" +
"        float sd = sign(h.x);\n" +
"        float2 o = at(p, 0.5 - sd * 3.0 / ringLen());\n" +
"        c = palSprig(c, float2(-o.x * sd, o.y), 0.08 * sin(uT * TAU / 4.0 + sd));\n" +
"    }\n" +
"    // The Dome of the Rock, small, at 6 o'clock with a soft shadow on the cloth.\n" +
"    if (abs(h.x) < 3.4 && h.y > -1.3 && h.y < 4.6) {\n" +
"        c = over(c, float3(0.0), 0.35 * exp(-h.x * h.x * 0.2 - (h.y - 0.05) * (h.y - 0.05) * 18.0) * band(p));\n" +
"        float4 d = palDome(h);\n" +
"        c = d + c * (1.0 - d.a);\n" +
"    }\n" +
"    return c;\n" +
"}\n";

    // Palestine: Jerusalem's old city seen from the Mount of Olives. The Dome of the Rock stands on
    // its platform behind the crenellated eastern wall and the Golden Gate, the old city's stone houses
    // and small roof domes beyond it, olive trees in front swaying slowly. Light mode is a clear
    // morning with the sun on the gold; dark mode is dusk with floodlights and warm windows. Once a
    // minute a soft light sweeps across the dome.
    static final String CHAT = "float palSat(float x) { return clamp(x, 0.0, 1.0); }\n" +
"float palOct(float2 p, float r) {\n" +
"    const float2 k = float2(-0.9238795, 0.3826834);\n" +
"    p = abs(p);\n" +
"    p -= 2.0 * min(dot(k, p), 0.0) * k;\n" +
"    p -= 2.0 * min(dot(float2(-k.x, k.y), p), 0.0) * float2(-k.x, k.y);\n" +
"    p -= float2(clamp(p.x, -0.4142136 * r, 0.4142136 * r), r);\n" +
"    return length(p) * sign(p.y);\n" +
"}\n" +
"float palPrism(float3 p, float r, float y0, float y1) {\n" +
"    float2 w = float2(palOct(p.xz, r), abs(p.y - 0.5 * (y0 + y1)) - 0.5 * (y1 - y0));\n" +
"    return min(max(w.x, w.y), 0.0) + length(max(w, 0.0));\n" +
"}\n" +
"float palCyl(float3 p, float r, float y0, float y1) {\n" +
"    float2 d = float2(length(p.xz) - r, abs(p.y - 0.5 * (y0 + y1)) - 0.5 * (y1 - y0));\n" +
"    return min(max(d.x, d.y), 0.0) + length(max(d, 0.0));\n" +
"}\n" +
"// The building in metres, y up from the plinth top.\n" +
"float palMap(float3 p) {\n" +
"    float d = palPrism(p, 27.0, -1.6, 0.0);                       // the plinth\n" +
"    d = min(d, palPrism(p, 24.0, 0.0, 11.0));                     // the octagon, sides 19.9 m\n" +
"    d = min(d, palPrism(p, 24.35, 11.0, 12.0));                   // parapet\n" +
"    float2 s = abs(p.xz); s = s.x > s.y ? s.yx : s;\n" +
"    d = min(d, max(sdBox(s - float2(0.0, 25.0), float2(4.2, 1.6)), abs(p.y - 3.6) - 3.6));   // four porches\n" +
"    d = min(d, palCyl(p, 11.5, 11.0, 20.2));                      // the drum\n" +
"    float r = length(p.xz);\n" +
"    float k = length((p - float3(0.0, 20.0, 0.0)) / float3(10.7, 12.6, 10.7));\n" +
"    float dome = (k - 1.0) * 10.7;\n" +
"    float cone = (r - (35.0 - p.y) * 0.62) * 0.85;\n" +
"    dome = max(smin(dome, max(cone, 20.0 - p.y), 2.2), 20.0 - p.y);\n" +
"    d = min(d, dome);\n" +
"    d = min(d, max(r - 0.35, abs(p.y - 35.5) - 2.0));               // finial rod\n" +
"    d = min(d, length(p - float3(0.0, 35.6, 0.0)) - 0.7);\n" +
"    float2 c = p.xy - float2(0.0, 38.2);\n" +
"    float cr = max(length(c) - 1.1, 0.9 - length(c - float2(0.0, 0.45)));\n" +
"    return min(d, max(cr, abs(p.z) - 0.25));\n" +
"}\n" +
"// Albedo (rgb) and gloss (a). pm = metres per pixel, used to soften patterns too fine to draw.\n" +
"float4 palMat(float3 p, float pm, float4 sweep) {\n" +
"    float r = length(p.xz), e = pm * 0.7;\n" +
"    if (p.y > 20.1 && r < 11.0 || p.y > 33.0) {\n" +
"        float3 g = float3(0.95, 0.68, 0.24);\n" +
"        float sw = (dot(p - float3(0.0, 27.0, 0.0), sweep.xyz) - sweep.w) / 3.5;\n" +
"        g = mix(g, float3(1.0, 0.93, 0.66), 0.8 * exp(-sw * sw));\n" +
"        return float4(g, 1.0);\n" +
"    }\n" +
"    if (p.y < -0.05) {\n" +
"        float l = smoothstep(e, -e, abs(fract(p.y / 1.07) - 0.5) * 1.07 - 0.45) * 0.12;\n" +
"        return float4(float3(0.78, 0.7, 0.57) * (1.0 - l), 0.15);\n" +
"    }\n" +
"    float a = atan(p.z, p.x);\n" +
"    if (p.y > 12.05 && r < 11.7) {                                  // the drum\n" +
"        float3 c = float3(0.13, 0.32, 0.68);\n" +
"        float u = abs(fract(a * 16.0 / TAU) - 0.5) * TAU * 11.5 / 16.0;\n" +
"        float w = smoothstep(e, -e, u - 0.95) * smoothstep(e, -e, max(13.6 - p.y, p.y - 16.6 - sqrt(max(0.9 - u * u, 0.0)) * 0.9));\n" +
"        c = mix(c, float3(0.03, 0.06, 0.16), w);\n" +
"        float band = smoothstep(e, -e, abs(p.y - 18.6) - 0.9);\n" +
"        float gl = mix(step(0.55, vnoise(float2(fract(a * 16.0 / TAU) * 6.0, p.y * 3.0))), 0.35, palSat(pm - 0.5));\n" +
"        c = mix(c, mix(float3(0.06, 0.14, 0.42), float3(0.93, 0.94, 0.96), gl), band);\n" +
"        c = mix(c, float3(0.35, 0.68, 0.8), smoothstep(e, -e, abs(p.y - 12.6) - 0.35));\n" +
"        return float4(c, 0.55);\n" +
"    }\n" +
"    if (p.y > 11.6 && r < 23.5) return float4(0.36, 0.39, 0.44, 0.5);  // the lead roof\n" +
"    if (p.y > 10.95) return float4(0.3, 0.6, 0.74, 0.5);             // parapet\n" +
"    const float sec = 0.7853982;\n" +
"    float n = floor(a / sec + 0.5);\n" +
"    float2 f = rot(p.xz, -n * sec);                                   // f.x out, f.y along the face\n" +
"    if (f.x < 23.8) return float4(0.9, 0.87, 0.8, 0.3);               // the porches\n" +
"    if (p.y < 4.6) {                                                  // marble with panels\n" +
"        float pu = abs(fract(f.y / 2.84 + 0.5) - 0.5) * 2.84;\n" +
"        float pan = smoothstep(e, -e, pu - 1.1) * smoothstep(e, -e, abs(p.y - 2.5) - 1.5);\n" +
"        return float4(mix(float3(0.93, 0.91, 0.87), float3(0.8, 0.8, 0.82), pan * 0.6), 0.45);\n" +
"    }\n" +
"    float3 c = float3(0.12, 0.31, 0.66);\n" +
"    float u = abs(fract(f.y / 2.84 + 0.5) - 0.5) * 2.84;\n" +
"    float fr = smoothstep(e, -e, u - 1.0) * smoothstep(e, -e, max(5.5 - p.y, p.y - 8.6 - sqrt(max(1.0 - u * u, 0.0))));\n" +
"    c = mix(c, float3(0.3, 0.64, 0.8), fr);\n" +
"    float w = smoothstep(e, -e, u - 0.72) * smoothstep(e, -e, max(5.9 - p.y, p.y - 8.4 - sqrt(max(0.52 - u * u, 0.0))));\n" +
"    c = mix(c, float3(0.03, 0.06, 0.16), w);\n" +
"    float band = smoothstep(e, -e, abs(p.y - 10.25) - 0.6);\n" +
"    float gl = mix(step(0.55, vnoise(float2(f.y * 2.0, p.y * 3.0))), 0.35, palSat(pm - 0.5));\n" +
"    c = mix(c, mix(float3(0.06, 0.14, 0.42), float3(0.93, 0.94, 0.96), gl), band);\n" +
"    c = mix(c, float3(0.86, 0.9, 0.92), smoothstep(-e, e, abs(f.y) - 9.45));       // the corners\n" +
"    return float4(c, 0.55);\n" +
"}\n" +
"// Camera: pitch looks down a little, yaw turns the building.\n" +
"float3 palW(float3 v, float cy, float sy, float cp, float sp) {\n" +
"    v = float3(v.x, cp * v.y - sp * v.z, sp * v.y + cp * v.z);\n" +
"    return float3(cy * v.x + sy * v.z, v.y, -sy * v.x + cy * v.z);\n" +
"}\n" +
"float3 palV(float3 v, float cy, float sy, float cp, float sp) {\n" +
"    v = float3(cy * v.x - sy * v.z, v.y, sy * v.x + cy * v.z);\n" +
"    return float3(v.x, cp * v.y + sp * v.z, -sp * v.y + cp * v.z);\n" +
"}\n" +
"float3 palTree(float3 c, float2 q, float s, float t, float D) {\n" +
"    // q: trunk foot, y up, width units. Gnarled trunk, a wide silvery crown.\n" +
"    if (abs(q.x) > 0.16 * s || q.y < -0.01 || q.y > 0.26 * s) return c;\n" +
"    float tr = sdSeg(q, float2(0.0, 0.0), float2(0.018 * s, 0.08 * s)) - 0.011 * s;\n" +
"    tr = min(tr, sdSeg(q, float2(0.016 * s, 0.06 * s), float2(-0.035 * s, 0.11 * s)) - 0.006 * s);\n" +
"    tr = min(tr, sdSeg(q, float2(0.017 * s, 0.07 * s), float2(0.05 * s, 0.115 * s)) - 0.005 * s);\n" +
"    float3 bark = mix(float3(0.36, 0.3, 0.24), float3(0.12, 0.1, 0.1), D);\n" +
"    c = mix(c, bark * (0.8 + 0.4 * smoothstep(0.01 * s, -0.01 * s, q.x)), fillp(tr, 1.5));\n" +
"    float sw = sin(t * TAU / 20.0 + q.x * 4.0) * 0.004 * s;\n" +
"    float2 k = q - float2(sw, 0.15 * s);\n" +
"    float n = vnoise(k * 70.0 / s + 3.0);\n" +
"    float can = sdEllipse(k, float2(0.14, 0.075) * s) - (n - 0.5) * 0.035 * s;\n" +
"    float lit = smoothstep(-0.05, 0.07, k.y / s - k.x / s * 0.4) * (0.6 + 0.4 * n);\n" +
"    float3 lf = mix(float3(0.24, 0.32, 0.2), float3(0.6, 0.68, 0.48), lit);\n" +
"    lf = mix(lf, float3(0.12, 0.14, 0.15) + lit * float3(0.2, 0.16, 0.14), D);\n" +
"    c = mix(c, c * 0.6, fillp(can + 0.012 * s, 6.0) * 0.5);\n" +
"    return mix(c, lf, fillp(can, 1.5));\n" +
"}\n" +
"float3 scene(float2 uv) {\n" +
"    float H = uH(), t = uT, x = uv.x, D = uDark;\n" +
"    float y = uv.y / H;\n" +
"    // Sky: clear morning or dusk with the glow behind the city.\n" +
"    float3 top = mix(float3(0.3, 0.55, 0.85), float3(0.08, 0.1, 0.24), D);\n" +
"    float3 hor = mix(float3(0.96, 0.86, 0.7), float3(0.98, 0.6, 0.42), D);\n" +
"    float3 c = mix(top, hor, smoothstep(0.05, 0.72, y));\n" +
"    float cl = vnoise(float2(x * 3.0 + 0.04 * sin(t * TAU / 120.0), y * 14.0)) * smoothstep(0.15, 0.4, y) * smoothstep(0.66, 0.45, y);\n" +
"    c = mix(c, mix(float3(1.0, 0.98, 0.95), float3(0.95, 0.55, 0.5), D), smoothstep(0.55, 0.85, cl) * 0.35);\n" +
"    float2 mp = uv - float2(0.8, H * 0.14);\n" +
"    float moon = max(sdCircle(mp, 0.03), -sdCircle(mp - float2(0.013, -0.007), 0.027));\n" +
"    c = mix(c, float3(1.0, 0.95, 0.82), fillp(moon, 1.5) * 0.9 * D);\n" +
"    // Far western hills in haze.\n" +
"    float h0 = H * 0.66 + 0.012 * sin(x * 5.0 + 1.0) + 0.006 * sin(x * 13.0);\n" +
"    c = mix(c, mix(float3(0.7, 0.74, 0.8), float3(0.36, 0.28, 0.38), D), fillp(h0 - uv.y, 2.0) * 0.8);\n" +
"    // The old city: stone houses with small white roof domes, a few towers, lit windows at dusk.\n" +
"    float base = H * 0.785;\n" +
"    float cw = 0.038, ci = floor(x / cw), fx = fract(x / cw) - 0.5;\n" +
"    float hh = 0.018 + 0.03 * hash(ci * 3.7) + 0.02 * smoothstep(0.35, 0.0, abs(x - 0.5));\n" +
"    float top2 = H * 0.71 - hh + 0.02 * sin(x * 3.0);\n" +
"    float house = top2 - uv.y;\n" +
"    float rd = hash(ci + 7.0) > 0.55 ? sdCircle(float2(fx * cw, uv.y - top2), 0.0085) : 1.0;\n" +
"    float tw = max(abs(x - 0.13) - 0.006, H * 0.6 - uv.y);\n" +
"    tw = min(tw, max(abs(x - 0.86) - 0.007, H * 0.62 - uv.y));\n" +
"    float3 stone = mix(float3(0.82, 0.7, 0.52), float3(0.42, 0.34, 0.36), D) * (0.84 + 0.16 * hash(ci));\n" +
"    stone *= 1.0 - 0.1 * smoothstep(0.3, 0.5, fx) - 0.12 * smoothstep(top2, top2 + 0.05, uv.y);\n" +
"    c = mix(c, stone * 0.92, fillp(tw, 1.5));\n" +
"    c = mix(c, stone, fillp(min(house, rd), 1.5));\n" +
"    float2 wv = float2(fract(x / 0.011) - 0.5, fract(uv.y / 0.013) - 0.5);\n" +
"    float lit = step(hash(floor(x / 0.011) * 7.1 + floor(uv.y / 0.013) * 3.3), 0.28) * step(abs(wv.x), 0.2) * step(abs(wv.y), 0.22);\n" +
"    c = mix(c, float3(1.0, 0.78, 0.42), lit * fillp(house + 0.006, 1.0) * D * 0.9);\n" +
"    // The temple platform: a broad pale terrace with a low arcade on its steps.\n" +
"    float plat = uv.y - (base - 0.004);\n" +
"    c = mix(c, mix(float3(0.84, 0.78, 0.66), float3(0.38, 0.3, 0.3), D), fillp(-plat, 1.5) * step(uv.y, base + 0.05));\n" +
"    // The Dome of the Rock, raymarched in its own box.\n" +
"    const float SC = 0.011, PIV = 17.0;\n" +
"    if (abs(x - 0.5) < 0.34 && uv.y > base - 0.45 && uv.y < base + 0.04) {\n" +
"        float pm = 1.0 / (SC * uRes.x);\n" +
"        float2 m = float2(x - 0.5, base - uv.y) / SC;\n" +
"        float yaw = 0.38, pit = -0.16;\n" +
"        float cy = cos(yaw), sy = sin(yaw), cp = cos(pit), sp = sin(pit);\n" +
"        float3 ro = palW(float3(m.x, m.y - PIV, 80.0), cy, sy, cp, sp) + float3(0.0, PIV, 0.0);\n" +
"        float3 rd = palW(float3(0.0, 0.0, -1.0), cy, sy, cp, sp);\n" +
"        float tt = 40.0, md = 1e3, mt = 40.0;\n" +
"        for (int i = 0; i < 40; i++) {\n" +
"            float d = palMap(ro + rd * tt);\n" +
"            if (d < md) { md = d; mt = tt; }\n" +
"            if (d < 0.02 || tt > 125.0) break;\n" +
"            tt += d * 0.95;\n" +
"        }\n" +
"        float a = smoothstep(pm * 0.9, 0.0, md - 0.02);\n" +
"        // ground shadow on the terrace\n" +
"        c = mix(c, c * 0.7, (1.0 - a) * exp(-m.x * m.x / 900.0 - (m.y + 1.0) * (m.y + 1.0) / 6.25) * step(m.y, 0.0));\n" +
"        if (a > 0.0) {\n" +
"            float3 p = ro + rd * mt;\n" +
"            float2 k = float2(0.05, -0.05);\n" +
"            float3 n = normalize(k.xyy * palMap(p + k.xyy) + k.yyx * palMap(p + k.yyx) + k.yxy * palMap(p + k.yxy) + k.xxx * palMap(p + k.xxx));\n" +
"            float3 w = palV(n, cy, sy, cp, sp);\n" +
"            float3 key = normalize(mix(float3(-0.55, 0.6, 0.6), float3(0.25, -0.15, 1.0), D));\n" +
"            float3 kc = mix(float3(1.95, 1.8, 1.55), float3(1.6, 1.1, 0.7), D);\n" +
"            float ao = palSat(0.45 + 0.55 * palMap(p + n * 2.5) / 2.5);\n" +
"            float4 mt4 = palMat(p, pm, float4(palW(float3(0.8, 0.6, 0.3), cy, sy, cp, sp), -30.0 + 96.0 * smoothstep(0.0, 1.0, fract(t / 60.0))));\n" +
"            float gold = step(0.9, mt4.a);\n" +
"            float3 alb = mt4.rgb * mt4.rgb;\n" +
"            float dif = palSat(dot(w, key));\n" +
"            float3 amb = mix(float3(0.45, 0.52, 0.7), float3(0.22, 0.2, 0.34), D);\n" +
"            float3 col = alb * (kc * dif + amb * (0.5 + 0.5 * w.y) * ao) * (1.0 - 0.7 * gold);\n" +
"            float3 hv = normalize(key + float3(0.0, 0.0, 1.0));\n" +
"            col += (gold > 0.5 ? float3(1.0, 0.8, 0.45) : float3(1.0)) * mt4.a * pow(palSat(dot(w, hv)), 40.0) * 2.0 * (1.0 - 0.75 * D);\n" +
"            float3 rf = reflect(float3(0.0, 0.0, -1.0), w);\n" +
"            float3 env = mix(float3(1.5, 1.45, 1.35), float3(1.1, 0.6, 0.45), D);\n" +
"            col += gold * alb * (0.15 + env * smoothstep(-0.1, 0.75, rf.y) + 0.8 * smoothstep(0.3, -0.6, rf.x) * smoothstep(-0.3, 0.3, rf.y)) * ao;\n" +
"            col += mix(float3(0.7, 0.8, 1.0), float3(1.0, 0.55, 0.4), D) * pow(1.0 - palSat(w.z), 3.0) * 0.4 * ao;\n" +
"            col = col * (2.2 * col + 0.05) / (col * (2.1 * col + 0.62) + 0.14);\n" +
"            c = mix(c, sqrt(clamp(col, 0.0, 1.0)), a);\n" +
"        }\n" +
"    }\n" +
"    // The eastern city wall with its battlements, and the Golden Gate's double arch.\n" +
"    float wt = H * 0.812 + 0.004 * sin(x * 7.0);\n" +
"    float mer = step(fract(x / 0.018), 0.5) * 0.008;\n" +
"    float gate = max(abs(x - 0.31) - 0.055, wt - 0.035 - uv.y);\n" +
"    float gd = sdCircle(float2(abs(x - 0.31) - 0.026, uv.y - (wt - 0.035)), 0.019);\n" +
"    float wall = min(min(wt - mer - uv.y, gate), gd);\n" +
"    float3 ws = mix(float3(0.74, 0.6, 0.42), float3(0.3, 0.23, 0.26), D);\n" +
"    ws *= 0.92 + 0.08 * step(0.5, fract(uv.y / 0.008 + step(0.5, fract(x / 0.02)) * 0.5));\n" +
"    c = mix(c, ws, fillp(wall, 1.5));\n" +
"    float2 gq = float2(abs(abs(x - 0.31) - 0.026) , uv.y - (wt + 0.006));\n" +
"    float ga = min(max(abs(gq.x) - 0.014, abs(gq.y - 0.012) - 0.012), sdCircle(gq, 0.014));\n" +
"    c = mix(c, ws * 0.55, fillp(ga, 1.2));\n" +
"    c = mix(c, ws * 0.8, fillp(abs(uv.y - wt - 0.002) - 0.0015, 1.0) * fillp(wall, 1.0));\n" +
"    // Slope with olive trees in front.\n" +
"    float g = H * 0.9 + 0.025 * sin(x * 4.0 + 1.0);\n" +
"    float3 soil = mix(float3(0.66, 0.58, 0.44), float3(0.17, 0.14, 0.16), D);\n" +
"    c = mix(c, soil * (0.9 + 0.1 * smoothstep(H * 0.9, H, uv.y)), fillp(g - uv.y, 2.0));\n" +
"    c = palTree(c, float2(x - 0.1, g - uv.y + 0.02), 1.25, t, D);\n" +
"    c = palTree(c, float2(x - 0.62, g - uv.y + 0.05), 0.8, t + 6.0, D);\n" +
"    c = palTree(c, float2(x - 0.92, g - uv.y + 0.0), 1.35, t + 12.0, D);\n" +
"    return c;\n" +
"}\n";

    // Palestine: a cobalt and white tile band, the Dome of the Rock as a bold sticker at 6 o'clock:
    // stone platform, blue octagon on a marble base, tiled drum, gold dome with a glint that slides
    // across it, finial. Lit from the top left.
    static final String SMALL = "float palSat01(float x) { return clamp(x, 0.0, 1.0); }\n" +
"float4 palShade(float4 c, float d, float k, float3 col, float2 q, float2 cen, float w) {\n" +
"    float g = clamp((q.x - cen.x) / w * 0.5 - (q.y - cen.y) / w * 0.3, -1.0, 1.0);\n" +
"    return sCol(c, d, k, col * (1.0 - 0.32 * g));\n" +
"}\n" +
"float4 ring(float2 p) {\n" +
"    // Keffiyeh band: white cloth, a bold black net, a sheen running round.\n" +
"    float id, v = rv(p), n = fit(1.3);\n" +
"    float2 g = cells(p, n, 0.0, id);\n" +
"    float cl = ringLen() / n, u = g.x / cl;\n" +
"    float d1 = abs(fract(u + v / cl + 0.5) - 0.5) * cl, d2 = abs(fract(u - v / cl + 0.5) - 0.5) * cl;\n" +
"    float3 kc = mix(float3(0.97, 0.96, 0.92), INK, fill(min(d1, d2) - 0.1) * fill(abs(v) - 0.3));\n" +
"    kc = mix(kc, INK, fill(abs(abs(v) - 0.4) - 0.06));\n" +
"    float gp = fract(turns(p) - uT / 6.0 + 0.5) - 0.5;\n" +
"    kc = kc * (0.88 + 0.12 * cos(turns(p) * TAU * 7.0 - uT * TAU / 3.0)) + 0.3 * exp(-gp * gp * 60.0) * palSat01(0.5 - v);\n" +
"    float4 c = over(over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9), clamp(kc, 0.0, 1.0), band(p));\n" +
"    float2 h = float2(p.x, uR - p.y) / uW;\n" +
"    if (abs(h.x) > 4.2 || h.y < -1.4 || h.y > 5.4) return c;\n" +
"    float k = 2.0;\n" +
"    float2 q = (h - float2(0.0, 0.98)) / k;\n" +
"    // Silhouette parts.\n" +
"    float plat = sdBox(q - float2(0.0, -0.62), float2(1.75, 0.1));\n" +
"    float2 o = q - float2(0.0, -0.05);\n" +
"    float oct = max(sdBox(o, float2(1.55, 0.45)), dot(float2(abs(o.x), o.y), float2(0.97, 0.26)) - 1.56);\n" +
"    float drum = sdBox(q - float2(0.0, 0.56), float2(0.74, 0.16));\n" +
"    float2 dq = q - float2(0.0, 0.72);\n" +
"    float dome = max(min(sdEllipse(dq, float2(0.74, 0.86)), max(abs(dq.x) * 1.4 + dq.y - 1.02, -dq.y)), -dq.y);\n" +
"    float fin = sdSeg(q, float2(0.0, 1.62), float2(0.0, 1.88)) - 0.07;\n" +
"    float all = min(min(min(plat, oct), min(drum, dome)), fin);\n" +
"    c = sInk(c, all, k);\n" +
"    c = palShade(c, plat, k, float3(0.82, 0.74, 0.6), q, float2(0.0, -0.62), 1.9);\n" +
"    c = palShade(c, oct, k, float3(0.16, 0.38, 0.78), q, float2(0.0, -0.05), 1.5);\n" +
"    // marble base, the window band, and the side faces turned away from the light\n" +
"    c = palShade(c, max(oct, q.y + 0.2), k, float3(0.95, 0.93, 0.88), q, float2(0.0, -0.3), 1.5);\n" +
"    c = over(c, float3(0.04, 0.08, 0.24), fill(max(oct, max(abs(o.y - 0.08) - 0.13, abs(fract(o.x / 0.42 + 0.5) - 0.5) * 0.42 - 0.08))) * 0.85);\n" +
"    c = over(c, float3(0.0), fill(max(oct, 1.04 - abs(o.x))) * (o.x > 0.0 ? 0.24 : 0.08));\n" +
"    c = palShade(c, drum, k, float3(0.13, 0.32, 0.68), q, float2(0.0, 0.56), 0.7);\n" +
"    c = over(c, float3(0.93, 0.95, 0.97), fill(max(drum, abs(q.y - 0.62) - 0.04)) * 0.8);\n" +
"    c = palShade(c, dome, k, float3(0.98, 0.72, 0.22), q, float2(-0.1, 0.95), 0.7);\n" +
"    c = over(c, float3(0.55, 0.32, 0.05), fill(max(dome, 0.55 - length(dq - float2(-0.3, 0.4)))) * 0.45);\n" +
"    float gx = -0.3 + 0.14 * sin(uT * TAU / 6.0);\n" +
"    c = over(c, float3(1.0, 0.97, 0.85), fill(sdEllipse(dq - float2(gx, 0.5), float2(0.13, 0.2))) * 0.95);\n" +
"    c = sCol(c, fin, k, float3(0.98, 0.78, 0.3));\n" +
"    return c;\n" +
"}\n";
}

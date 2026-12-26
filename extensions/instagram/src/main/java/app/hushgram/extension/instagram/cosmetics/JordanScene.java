/* Derived from InstaEclipse v1.0.0, GPL-3.0-only; see cosmetics-upstream licenses. */
package app.hushgram.extension.instagram.cosmetics;

/**
 * Jordan: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/jordan.md
 */
final class JordanScene {

    private JordanScene() {}

    // Jordan: Al-Khazneh, Petra's Treasury, carved into a cliff where the rose sandstone band swells at
    // 6 o'clock and rises over the photo's edge (raymarched, real shadows); the band a rounded
    // moulding with swirling strata and a glint of sun running round it.
    static final String RING = "float jorBox(float3 p, float3 b) { float3 q = abs(p) - b; return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0); }\n" +
"float jorTri(float2 p, float hw, float h) { float2 q = float2(abs(p.x), p.y); return max(dot(q - float2(0.0, h), normalize(float2(h, hw))), -q.y); }\n" +
"// The facade, 10 units tall, base at y = 0, cliff face at z = 0, recess back wall at z = -1.4.\n" +
"float jorMap(float3 p) {\n" +
"    float ax = abs(p.x);\n" +
"    float rock = max(p.z, -max(sdBox(p.xy - float2(0.0, 5.3), float2(3.45, 5.6)), -p.z - 1.4));\n" +
"    float d = jorBox(p - float3(0.0, 0.18, -1.0), float3(3.35, 0.18, 0.45));\n" +
"    // Lower storey: six columns with blocked capitals, entablature, the central pediment.\n" +
"    float cx = 0.55 + 1.1 * clamp(floor(ax / 1.1), 0.0, 2.0);\n" +
"    float3 c = float3(ax - cx, p.y, p.z + 0.62);\n" +
"    d = min(d, max(length(c.xz) - 0.21, abs(p.y - 2.0) - 1.65));\n" +
"    d = min(d, jorBox(c - float3(0.0, 3.72, 0.0), float3(0.28, 0.14, 0.28)));\n" +
"    d = min(d, jorBox(p - float3(0.0, 4.12, -0.9), float3(3.35, 0.26, 0.55)));\n" +
"    d = min(d, max(jorTri(p.xy - float2(0.0, 4.38), 2.25, 0.95), abs(p.z + 0.95) - 0.5));\n" +
"    d = min(d, jorBox(p - float3(0.0, 5.1, -1.15), float3(3.35, 0.3, 0.27)));\n" +
"    // Upper storey: tholos with cone and urn, side pavilions with half pediments.\n" +
"    float r = length(float2(p.x, p.z + 0.8));\n" +
"    d = min(d, max(r - 0.78, abs(p.y - 6.65) - 1.25));\n" +
"    d = min(d, max(r - 0.92, abs(p.y - 8.0) - 0.13));\n" +
"    d = min(d, max(r - 0.92 * clamp((9.05 - p.y) / 0.92, 0.0, 1.0), abs(p.y - 8.6) - 0.46) * 0.7);\n" +
"    d = min(d, sdEllipse(float2(r, p.y - 9.48), float2(0.3, 0.38)));\n" +
"    float px = ax < 2.4 ? 1.78 : 3.02;\n" +
"    d = min(d, max(length(float2(ax - px, p.z + 0.85)) - 0.16, abs(p.y - 6.65) - 1.25));\n" +
"    d = min(d, jorBox(p - float3(0.0, 8.05, -0.95), float3(3.35, 0.16, 0.42)) + step(ax, 1.45) * 9.0);\n" +
"    d = min(d, max(max(jorTri(p.xy - float2(0.0, 8.2), 3.4, 1.45), abs(p.z + 1.0) - 0.42), 1.5 - ax));\n" +
"    return min(rock, d);\n" +
"}\n" +
"float4 jorHero(float2 q) {\n" +
"    // q: strokes, x right, y up on screen; the hero stands at 6 o'clock with its base on\n" +
"    // the band's outer edge and rises over the photo: a cliff block with the facade in it.\n" +
"    float top = 5.3 - 0.22 * q.x * q.x + 0.3 * (vnoise(float2(q.x * 2.0, 2.0)) - 0.5);\n" +
"    float blk = max(sdBox(float2(q.x * (1.0 + 0.07 * (q.y - 1.0)), q.y - 2.1), float2(2.3, 3.2)) - 0.25 + 0.15 * vnoise(q * 2.5), q.y - top);\n" +
"    float R = uR / uW;\n" +
"    float bd = abs(length(q - float2(0.0, R)) - R) - 0.5;\n" +
"    float sm = smin(blk, bd, 0.45);\n" +
"    if (sm > 0.4 || abs(q.x) > 3.4) return float4(0.0);\n" +
"    float keep = 1.0 - smoothstep(-0.05, 0.2, blk) * fill(bd);\n" +
"    float4 c = over(float4(0.0), float3(0.09, 0.03, 0.03), fill(sm - 0.12) * 0.92 * keep);\n" +
"    float a = fill(sm) * keep;\n" +
"    if (a <= 0.0) return c;\n" +
"    float S = 0.5;\n" +
"    float2 u = (q - float2(0.0, -0.75)) / S;\n" +
"    float yaw = 0.32;\n" +
"    float3 ro = float3(u, 4.0), rd = float3(0.0, 0.0, -1.0);\n" +
"    ro.xz = rot(ro.xz, yaw); rd.xz = rot(rd.xz, yaw);\n" +
"    float t = 0.0;\n" +
"    for (int i = 0; i < 32; i++) {\n" +
"        float d = jorMap(ro + rd * t);\n" +
"        if (d < 0.01 || t > 8.0) break;\n" +
"        t += d;\n" +
"    }\n" +
"    float3 pp = ro + rd * t;\n" +
"    float2 e = float2(0.03, -0.03);\n" +
"    float3 n = normalize(e.xyy * jorMap(pp + e.xyy) + e.yyx * jorMap(pp + e.yyx) + e.yxy * jorMap(pp + e.yxy) + e.xxx * jorMap(pp + e.xxx));\n" +
"    float sw = sin(uT * TAU / 24.0);\n" +
"    float3 L = normalize(float3(-0.55 + 0.3 * sw, 0.7, 0.55));\n" +
"    L.xz = rot(L.xz, yaw);\n" +
"    float sh = 1.0, st = 0.08;\n" +
"    for (int i = 0; i < 7; i++) { float h = jorMap(pp + n * 0.02 + L * st); sh = min(sh, 6.0 * h / st); st += clamp(h, 0.15, 0.8); }\n" +
"    sh = clamp(sh, 0.0, 1.0);\n" +
"    float ao = clamp(0.45 + 0.55 * jorMap(pp + n * 0.5) / 0.5, 0.0, 1.0);\n" +
"    ao *= smoothstep(-1.5, -0.3, pp.z) * 0.7 + 0.3;\n" +
"    // Rose sandstone with its strata; the facade itself a smoother, paler cut.\n" +
"    float sb = sin(pp.y * 2.3 + 1.6 * vnoise(pp.xy * 0.7 + 3.0));\n" +
"    float3 alb = mix(float3(0.7, 0.34, 0.29), float3(0.84, 0.52, 0.42), 0.5 + 0.5 * sb);\n" +
"    alb = mix(alb, float3(0.48, 0.22, 0.24), smoothstep(0.75, 1.0, -sb) * 0.6);\n" +
"    if (pp.z < -0.05) alb = float3(0.93, 0.63, 0.52);\n" +
"    if (abs(pp.x) < 0.5 && pp.y < 3.1 && pp.z < -1.3) alb *= 0.35;\n" +
"    float dif = max(dot(n, L), 0.0) * sh;\n" +
"    float3 h = normalize(L - rd);\n" +
"    float3 col = alb * alb * (float3(2.6, 2.1, 1.65) * dif + float3(0.42, 0.33, 0.4) * (0.5 + 0.5 * n.y) * ao)\n" +
"            + float3(1.0, 0.85, 0.7) * pow(max(dot(n, h), 0.0), 30.0) * 0.35 * sh;\n" +
"    col += alb * float3(0.35, 0.12, 0.08) * pow(1.0 - max(-dot(n, rd), 0.0), 3.0) * ao;\n" +
"    col = col * (2.2 * col + 0.05) / (col * (2.1 * col + 0.62) + 0.14);\n" +
"    return over(c, sqrt(clamp(col, 0.0, 1.0)), a);\n" +
"}\n" +
"float4 ring(float2 p) {\n" +
"    float v = rv(p);\n" +
"    float tu = turns(p);\n" +
"    if (v > 1.2 || v < (abs(tu - 0.5) < 0.07 ? -5.8 : -2.3)) return float4(0.0);\n" +
"    float4 c = float4(0.0);\n" +
"    // The band: a rounded sandstone moulding, lit from the top left.\n" +
"    float2 rh = p / max(length(p), 1.0);\n" +
"    float s = clamp(v * 2.0, -1.0, 1.0) * 0.9;\n" +
"    float3 n = float3(rh * s, sqrt(1.0 - s * s));\n" +
"    float3 L = normalize(float3(-0.5, -0.65, 0.6));\n" +
"    float dif = max(dot(n, L), 0.0);\n" +
"    float2 w = p / uW;\n" +
"    float sb = sin(v * 3.2 + 2.4 * vnoise(w * 0.45) + 1.2 * vnoise(w * 1.3 + 4.0));\n" +
"    float3 alb = mix(float3(0.75, 0.38, 0.31), float3(0.9, 0.62, 0.48), 0.5 + 0.5 * sb);\n" +
"    alb = mix(alb, float3(0.93, 0.8, 0.62), smoothstep(0.8, 1.0, sb) * 0.7);\n" +
"    alb = mix(alb, float3(0.45, 0.2, 0.23), smoothstep(0.7, 1.0, -sb) * 0.7);\n" +
"    float3 col = alb * (0.38 + 0.8 * dif) + float3(1.0, 0.88, 0.75) * pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 24.0) * 0.3;\n" +
"    c = over(c, float3(0.12, 0.04, 0.04), fill(abs(v) - 0.66) * 0.9);\n" +
"    c = over(c, col, band(p));\n" +
"    // A warm glint of sun runs round the moulding once in 24 s.\n" +
"    float gl = fract(tu - uT / 24.0 + 0.5) - 0.5;\n" +
"    c = over(c, float3(1.0, 0.9, 0.72), exp(-gl * gl * ringLen() * ringLen() * 0.05) * fill(abs(v + 0.18) - 0.2) * 0.8);\n" +
"    float4 hero = jorHero(-at(p, 0.5));\n" +
"    return hero + c * (1.0 - hero.a);\n" +
"}\n";

    // Jordan: the Siq. Dark curving canyon walls down both edges, a sliver of sky above, and where the
    // gorge opens at the bottom the Treasury stands in sunlight (raymarched). The sunlit patch on it
    // slides slowly and dust drifts through the light.
    static final String CHAT = "float jorBox(float3 p, float3 b) { float3 q = abs(p) - b; return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0); }\n" +
"float jorTri(float2 p, float hw, float h) { float2 q = float2(abs(p.x), p.y); return max(dot(q - float2(0.0, h), normalize(float2(h, hw))), -q.y); }\n" +
"// The facade, 10 units tall, base at y = 0, cliff face at z = 0, recess back wall at z = -1.4.\n" +
"float jorMap(float3 p) {\n" +
"    float ax = abs(p.x);\n" +
"    float rock = max(p.z, -max(sdBox(p.xy - float2(0.0, 5.3), float2(3.45, 5.6)), -p.z - 1.4));\n" +
"    float d = jorBox(p - float3(0.0, 0.18, -1.0), float3(3.35, 0.18, 0.45));\n" +
"    float cx = 0.55 + 1.1 * clamp(floor(ax / 1.1), 0.0, 2.0);\n" +
"    float3 c = float3(ax - cx, p.y, p.z + 0.62);\n" +
"    d = min(d, max(length(c.xz) - 0.21, abs(p.y - 2.0) - 1.65));\n" +
"    d = min(d, jorBox(c - float3(0.0, 3.72, 0.0), float3(0.28, 0.14, 0.28)));\n" +
"    d = min(d, jorBox(p - float3(0.0, 4.12, -0.9), float3(3.35, 0.26, 0.55)));\n" +
"    d = min(d, max(jorTri(p.xy - float2(0.0, 4.38), 2.25, 0.95), abs(p.z + 0.95) - 0.5));\n" +
"    d = min(d, jorBox(p - float3(0.0, 5.1, -1.15), float3(3.35, 0.3, 0.27)));\n" +
"    float r = length(float2(p.x, p.z + 0.8));\n" +
"    d = min(d, max(r - 0.78, abs(p.y - 6.65) - 1.25));\n" +
"    d = min(d, max(r - 0.92, abs(p.y - 8.0) - 0.13));\n" +
"    d = min(d, max(r - 0.92 * clamp((9.05 - p.y) / 0.92, 0.0, 1.0), abs(p.y - 8.6) - 0.46) * 0.7);\n" +
"    d = min(d, sdEllipse(float2(r, p.y - 9.48), float2(0.3, 0.38)));\n" +
"    float px = ax < 2.4 ? 1.78 : 3.02;\n" +
"    d = min(d, max(length(float2(ax - px, p.z + 0.85)) - 0.16, abs(p.y - 6.65) - 1.25));\n" +
"    d = min(d, jorBox(p - float3(0.0, 8.05, -0.95), float3(3.35, 0.16, 0.42)) + step(ax, 1.45) * 9.0);\n" +
"    d = min(d, max(max(jorTri(p.xy - float2(0.0, 8.2), 3.4, 1.45), abs(p.z + 1.0) - 0.42), 1.5 - ax));\n" +
"    return min(rock, d);\n" +
"}\n" +
"// Rose sandstone with its strata, by height and a wobble.\n" +
"float3 jorStone(float2 w, float n) {\n" +
"    float sb = sin(w.y * 2.2 + 1.8 * n);\n" +
"    float3 a = mix(float3(0.72, 0.36, 0.3), float3(0.88, 0.58, 0.45), 0.5 + 0.5 * sb);\n" +
"    a = mix(a, float3(0.93, 0.78, 0.6), smoothstep(0.8, 1.0, sb) * 0.6);\n" +
"    return mix(a, float3(0.46, 0.21, 0.24), smoothstep(0.75, 1.0, -sb) * 0.6);\n" +
"}\n" +
"// The light: the sun's patch slides across the cliff and the facade in 120 s.\n" +
"float jorSun(float2 uv) {\n" +
"    float e = 0.3 + 0.14 * sin(uT * TAU / 120.0);\n" +
"    return smoothstep(-0.02, 0.02, (uv.x - e) * 0.85 + (uv.y - uH() * 0.75) * 0.5);\n" +
"}\n" +
"float3 scene(float2 uv) {\n" +
"    float H = uH(), x = uv.x, y = uv.y;\n" +
"    // Far cliff in the gorge, lit warm where the sun reaches.\n" +
"    float n0 = vnoise(uv * float2(6.0, 3.0));\n" +
"    float sun = jorSun(uv);\n" +
"    float3 far = mix(float3(0.8, 0.47, 0.4), jorStone(uv * float2(1.0, 5.0), n0), 0.45);\n" +
"    float deep = smoothstep(H * 0.25, H * 0.9, y);\n" +
"    float3 c = far * (float3(0.26, 0.2, 0.22) + float3(0.2, 0.16, 0.15) * deep + float3(0.62, 0.5, 0.38) * sun * deep);\n" +
"    // A sliver of evening sky at the top.\n" +
"    c = mix(c, mix(float3(0.98, 0.83, 0.62), float3(0.55, 0.68, 0.86), smoothstep(0.2, 0.0, y)), smoothstep(0.32, 0.18, y + 0.1 * n0));\n" +
"    // The Treasury, marched only inside its box.\n" +
"    float2 bc = float2(0.5, H * 0.95);\n" +
"    float S = 0.057;\n" +
"    float2 u = float2(x - bc.x, bc.y - y) / S;\n" +
"    if (abs(u.x) < 4.6 && u.y > -0.5 && u.y < 11.4) {\n" +
"        float yaw = -0.2;\n" +
"        float3 ro = float3(u, 4.0), rd = float3(0.0, 0.0, -1.0);\n" +
"        ro.xz = rot(ro.xz, yaw); rd.xz = rot(rd.xz, yaw);\n" +
"        float t = 0.0;\n" +
"        for (int i = 0; i < 40; i++) {\n" +
"            float d = jorMap(ro + rd * t);\n" +
"            if (d < 0.008 || t > 8.0) break;\n" +
"            t += d;\n" +
"        }\n" +
"        float3 pp = ro + rd * t;\n" +
"        float2 e = float2(0.03, -0.03);\n" +
"        float3 nn = normalize(e.xyy * jorMap(pp + e.xyy) + e.yyx * jorMap(pp + e.yyx) + e.yxy * jorMap(pp + e.yxy) + e.xxx * jorMap(pp + e.xxx));\n" +
"        float3 L = normalize(float3(-0.5, 0.6, 0.6));\n" +
"        L.xz = rot(L.xz, yaw);\n" +
"        float sh = 1.0, st = 0.08;\n" +
"        for (int i = 0; i < 8; i++) { float h = jorMap(pp + nn * 0.02 + L * st); sh = min(sh, 6.0 * h / st); st += clamp(h, 0.15, 0.8); }\n" +
"        sh = (0.25 + 0.75 * clamp(sh, 0.0, 1.0)) * sun;\n" +
"        float ao = clamp(0.45 + 0.55 * jorMap(pp + nn * 0.5) / 0.5, 0.0, 1.0) * (smoothstep(-1.5, -0.3, pp.z) * 0.6 + 0.4);\n" +
"        float3 alb = pp.z < -0.05 ? float3(0.86, 0.52, 0.43) : jorStone(float2(pp.x * S, pp.y * S * 14.0), n0);\n" +
"        if (abs(pp.x) < 0.5 && pp.y < 3.1 && pp.z < -1.3) alb *= 0.3;\n" +
"        float dif = max(dot(nn, L), 0.0) * sh;\n" +
"        float3 col = alb * alb * (float3(2.3, 1.8, 1.3) * dif + float3(0.85, 0.62, 0.6) * (0.6 + 0.4 * nn.y) * ao)\n" +
"                + float3(1.0, 0.85, 0.7) * pow(max(dot(nn, normalize(L - rd)), 0.0), 30.0) * 0.3 * sh;\n" +
"        // Only the carved recess replaces the far cliff, so no box edge shows.\n" +
"        float m = smoothstep(-0.0, -0.06, pp.z);\n" +
"        col = col * (2.2 * col + 0.05) / (col * (2.1 * col + 0.62) + 0.14);\n" +
"        c = mix(c, c * 0.55, smoothstep(0.18, 0.0, abs(sdBox(u - float2(0.0, 5.3), float2(3.45, 5.6)))) * (1.0 - m));\n" +
"        c = mix(c, col, m);\n" +
"    }\n" +
"    // Sand floor of the gorge, and the Treasury's shadow on it.\n" +
"    float fl = H * 0.95 + 0.004 * sin(x * 9.0);\n" +
"    float3 sand = mix(float3(0.86, 0.6, 0.44), float3(0.6, 0.36, 0.3), smoothstep(0.0, 0.12, y - fl));\n" +
"    c = mix(c, sand * (0.6 + 0.5 * sun), fillp(fl - y, 2.0));\n" +
"    // The Siq walls in front: dark, curving, a warm bounce on their lips.\n" +
"    float n1 = vnoise(float2(y * 3.0, 1.7)), n2 = vnoise(float2(y * 3.0, 8.3));\n" +
"    float open = smoothstep(H * 0.35, H * 0.72, y);\n" +
"    float xl = 0.37 - 0.33 * open + 0.1 * sin(y * 2.6) * (1.0 - open) + 0.05 * (n1 - 0.5);\n" +
"    float xr = 0.63 + 0.33 * open + 0.09 * sin(y * 2.2 + 1.3) * (1.0 - open) + 0.05 * (n2 - 0.5);\n" +
"    float wd = max(xl - x, x - xr);\n" +
"    float lip = max(wd, 0.0);\n" +
"    float3 wall = jorStone(float2(lip * 3.0, y * 7.0 + 2.0 * fbm(float2(lip * 4.0, y * 1.5))), n1);\n" +
"    float lit = 0.4 + 0.6 * smoothstep(0.2, H, y);\n" +
"    float3 wc = wall * (0.14 + 0.1 * vnoise(float2(lip * 30.0, y * 4.0)) + 0.6 * exp(-lip * 12.0) * lit) * float3(1.0, 0.8, 0.78);\n" +
"    wc *= 0.55 + 0.45 * smoothstep(0.0, 0.006, lip);\n" +
"    c = mix(c, wc, fillp(-wd, 2.0));\n" +
"    // Dust drifting through the light.\n" +
"    float ph = uT * TAU / 120.0;\n" +
"    float2 dq = float2(x * 40.0 + 4.0 * sin(ph) + 1.5 * sin(ph * 3.0), y * 40.0 - 3.0 * cos(ph));\n" +
"    float dust = smoothstep(0.92, 1.0, hash2(floor(dq))) * smoothstep(0.35, 0.05, length(fract(dq) - 0.5));\n" +
"    c += float3(1.0, 0.85, 0.6) * dust * sun * smoothstep(H * 0.5, H * 0.8, y) * 0.35 * step(wd, 0.0);\n" +
"    return c;\n" +
"}\n";

    // Jordan, small: the Treasury as a bold sticker standing on the two-tone rose band at 6 o'clock
    // (so it stands upright over the photo's edge); a warm glint slides across it in 24 s.
    static final String SMALL = "float jorSTri(float2 p, float hw, float h) { float2 q = float2(abs(p.x), p.y); return max(dot(q - float2(0.0, h), normalize(float2(h, hw))), -q.y); }\n" +
"float4 jorSLit(float4 c, float d, float k, float2 q, float3 col, float g) {\n" +
"    // Flat part lit by a key from the top left, and a warm glint sliding across.\n" +
"    float l = clamp(0.45 - 0.09 * q.x + 0.05 * (q.y - 5.0), 0.0, 1.0);\n" +
"    float3 lc = col * (0.66 + 0.5 * l) + float3(0.4, 0.26, 0.16) * exp(-(q.x - g) * (q.x - g) * 0.5) * 0.55;\n" +
"    return sCol(c, d, k, lc);\n" +
"}\n" +
"float4 ring(float2 p) {\n" +
"    float4 c = sBand(p, float3(0.86, 0.5, 0.4), float3(0.7, 0.34, 0.29), fit(3.0));\n" +
"    float k = 0.4;\n" +
"    float2 q = sAt(p, 0.5, k) + float2(0.0, 1.5);\n" +
"    if (abs(q.x) > 5.0 || q.y < -1.5 || q.y > 11.5) return c;\n" +
"    float g = mix(-6.0, 6.0, smoothstep(0.0, 1.0, fract(uT / 24.0) * 3.0 - 1.0));\n" +
"    float ax = abs(q.x);\n" +
"    // Lower storey with its pediment; the upper storey's pavilions with half pediments\n" +
"    // rising to the tholos; the tholos with its cone and urn.\n" +
"    float low = sdBox(q - float2(0.0, 2.1), float2(3.3, 2.1));\n" +
"    low = min(low, jorSTri(q - float2(0.0, 4.15), 2.35, 1.0));\n" +
"    float pav = sdBox(float2(ax - 2.45, q.y - 6.75), float2(0.85, 1.25));\n" +
"    pav = min(pav, max(jorSTri(q - float2(0.0, 8.0), 3.4, 1.55), 1.6 - ax));\n" +
"    float tho = sdBox(q - float2(0.0, 6.75), float2(0.85, 1.3));\n" +
"    tho = min(tho, jorSTri(q - float2(0.0, 8.05), 1.0, 1.0));\n" +
"    tho = min(tho, sdEllipse(q - float2(0.0, 9.45), float2(0.42, 0.5)));\n" +
"    float3 st = float3(0.96, 0.66, 0.54);\n" +
"    c = sInk(c, low, k);\n" +
"    c = jorSLit(c, low, k, q, st, g);\n" +
"    c = sInk(c, min(pav, tho), k);\n" +
"    c = jorSLit(c, pav, k, q, st * 0.88, g);\n" +
"    c = jorSLit(c, tho, k, q, st, g);\n" +
"    // The doorway and the columns' shadow lines, the only details kept.\n" +
"    float col = abs(fract(q.x / 1.1) - 0.5) * 1.1;\n" +
"    c = over(c, float3(0.55, 0.24, 0.21), fill((max(col - 0.13, abs(q.y - 2.0) - 1.65)) * k) * 0.85);\n" +
"    c = over(c, float3(0.3, 0.09, 0.08), fill(sdBox(q - float2(0.0, 1.3), float2(0.45, 1.3)) * k));\n" +
"    // One specular highlight on the urn.\n" +
"    c = over(c, float3(1.0, 0.95, 0.85), fill((length(q - float2(-0.14, 9.6)) - 0.14) * k) * 0.9);\n" +
"    return c;\n" +
"}\n";
}

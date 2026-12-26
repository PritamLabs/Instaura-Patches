/* Derived from InstaEclipse v1.0.0, GPL-3.0-only; see cosmetics-upstream licenses. */
package app.hushgram.extension.instagram.cosmetics;

/**
 * France: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/france.md
 */
final class FranceScene {

    private FranceScene() {}

    // France: the band is a ring of Paris zinc mansard roofs (standing seams, dormers, clay
    // chimney pots, a cream stone cornice). The Eiffel Tower, modelled in 3D with real proportions
    // (base 0.42 of the height, floors at 0.19 and 0.38, top at 0.92), stands on the roofs at the
    // bottom and turns a quarter turn every 24 s; a glint climbs it every 6 s, the tip blinks.
    static final String RING = "float frW(float s) { return 0.014 + 0.2 * pow(max(1.0 - s, 0.0), 2.6); }\n" +
"float frBox(float3 p, float3 b) { float3 q = abs(p) - b; return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0); }\n" +
"// The tower in units of its height (300 m), y up, the foot at y = 0.\n" +
"float frMap(float3 p) {\n" +
"    float s = clamp(p.y, 0.0, 1.0), w = frW(s);\n" +
"    float2 a = abs(p.xz);\n" +
"    float th = mix(0.055, 0.016, sqrt(s));\n" +
"    float leg = max(max(abs(a.x - w), abs(a.y - w)) - th, max(-p.y, p.y - 0.92)) * 0.7;\n" +
"    float d = leg;\n" +
"    float w1 = frW(0.19), w2 = frW(0.38);\n" +
"    d = min(d, frBox(p - float3(0.0, 0.19, 0.0), float3(w1 + 0.025, 0.02, w1 + 0.025)));\n" +
"    d = min(d, frBox(p - float3(0.0, 0.38, 0.0), float3(w2 + 0.02, 0.016, w2 + 0.02)));\n" +
"    d = min(d, frBox(p - float3(0.0, 0.915, 0.0), float3(0.03, 0.025, 0.03)));\n" +
"    float az = max(a.x, a.y), ax = min(a.x, a.y);\n" +
"    float wa = frW(0.04);\n" +
"    float ya = 0.05 + 0.11 * sqrt(clamp(1.0 - ax * ax / (wa * wa), 0.0, 1.0));\n" +
"    d = min(d, max(length(float2(p.y - ya, az - frW(p.y))) - 0.016, p.y - 0.18));\n" +
"    float2 ty = float2(length(p.xz) - mix(0.012, 0.005, clamp((p.y - 0.94) / 0.16, 0.0, 1.0)), abs(p.y - 1.02) - 0.08);\n" +
"    return min(d, min(max(ty.x, ty.y), 0.0) + length(max(ty, 0.0)));\n" +
"}\n" +
"float4 frTower(float2 q, float px) {\n" +
"    // q: H units, x right, y up from the foot. Quick reject outside the tower's box.\n" +
"    if (abs(q.x) > 0.34 || q.y < -0.06 || q.y > 1.14) return float4(0.0);\n" +
"    float yaw = 0.38 + 0.14 * sin(uT * TAU / 12.0), pit = -0.08;\n" +
"    float3 ro = float3(q.x, q.y - 0.5, 1.2), rd = float3(0.0, 0.0, -1.0), L = normalize(float3(-0.5, 0.55, 0.68));\n" +
"    ro.yz = rot(ro.yz, pit); rd.yz = rot(rd.yz, pit); L.yz = rot(L.yz, pit);\n" +
"    ro.xz = rot(ro.xz, yaw); rd.xz = rot(rd.xz, yaw); L.xz = rot(L.xz, yaw);\n" +
"    ro.y += 0.5;\n" +
"    float t = 0.0, md = 1e3, mt = 0.0;\n" +
"    for (int i = 0; i < 32; i++) {\n" +
"        float d = frMap(ro + rd * t);\n" +
"        if (d < md) { md = d; mt = t; }\n" +
"        if (d < 0.002 || t > 2.4) break;\n" +
"        t += max(d * 0.9, 0.004);\n" +
"    }\n" +
"    float ol = clamp(0.5 - (md - 0.002 - 1.1 * px) / px, 0.0, 1.0);\n" +
"    if (ol <= 0.0) return float4(0.0);\n" +
"    float a = clamp(0.5 - (md - 0.002) / px, 0.0, 1.0);\n" +
"    float3 p = ro + rd * mt;\n" +
"    float2 e = float2(0.004, -0.004);\n" +
"    float3 n = normalize(e.xyy * frMap(p + e.xyy) + e.yyx * frMap(p + e.yyx) + e.yxy * frMap(p + e.yxy) + e.xxx * frMap(p + e.xxx));\n" +
"    float sh = 1.0, st = 0.02;\n" +
"    for (int i = 0; i < 6; i++) { float d = frMap(p + n * 0.006 + L * st); sh = min(sh, 6.0 * d / st); st += max(d, 0.03); }\n" +
"    sh = clamp(sh, 0.0, 1.0);\n" +
"    float ao = clamp(0.4 + 0.6 * frMap(p + n * 0.04) / 0.04, 0.0, 1.0);\n" +
"    // Eiffel Tower brown: darker at the foot, lighter towards the top.\n" +
"    float3 alb = mix(float3(0.33, 0.22, 0.14), float3(0.58, 0.42, 0.28), clamp(p.y * 1.3, 0.0, 1.0));\n" +
"    float s2 = max(abs(p.x), abs(p.z)) > min(abs(p.x), abs(p.z)) ? p.z + p.x : p.x - p.z;\n" +
"    float lat = min(abs(fract((p.y + s2) * 11.0) - 0.5), abs(fract((p.y - s2) * 11.0) - 0.5));\n" +
"    alb *= 0.86 + 0.22 * smoothstep(0.16, 0.04, lat);\n" +
"    if (abs(p.y - 0.19) < 0.022 || abs(p.y - 0.38) < 0.018) alb = float3(0.62, 0.47, 0.32);\n" +
"    float3 V = -rd;\n" +
"    float dif = clamp(dot(n, L), 0.0, 1.0) * sh, wrap = clamp(dot(n, L) * 0.5 + 0.5, 0.0, 1.0);\n" +
"    float3 col = alb * (float3(1.7, 1.5, 1.25) * dif + float3(0.3, 0.34, 0.44) * (0.55 + 0.45 * n.y) * ao + float3(0.2, 0.12, 0.07) * wrap);\n" +
"    col += 0.35 * pow(clamp(dot(n, normalize(L + V)), 0.0, 1.0), 24.0) * sh;\n" +
"    col += float3(0.5, 0.6, 0.75) * pow(1.0 - clamp(dot(n, V), 0.0, 1.0), 3.0) * 0.35 * ao;\n" +
"    float g = fract(uT / 6.0) * 1.3 - 0.1;\n" +
"    col += float3(1.0, 0.78, 0.4) * smoothstep(0.05, 0.0, abs(p.y - g)) * 0.7;\n" +
"    col = col / (col + 0.75) * 1.6;\n" +
"    float4 c = float4(float3(0.08, 0.05, 0.03) * ol, ol);\n" +
"    return over(c, col, a);\n" +
"}\n" +
"float4 ring(float2 p) {\n" +
"    float v = rv(p);\n" +
"    if (v > 1.3) return float4(0.0);\n" +
"    // The tower's own sector at the bottom: it may reach over the photo to rv -5.5.\n" +
"    float S = 5.7;\n" +
"    float2 tq = float2(p.x / uW, (uR + 0.85 * uW - p.y) / uW);\n" +
"    float bl = smoothstep(0.85, 1.0, sin(uT * TAU / 2.0));\n" +
"    float tipd = length(tq - float2(0.0, 1.1 * S));\n" +
"    if (v < -2.4) {\n" +
"        if (p.y < 0.0) return float4(0.0);\n" +
"        float4 t0 = frTower(tq / S, 1.0 / (uW * S));\n" +
"        return over(t0, float3(1.0, 0.85, 0.55), bl * clamp(1.0 - tipd / 0.45, 0.0, 1.0) * 0.9);\n" +
"    }\n" +
"    float4 c = float4(0.0);\n" +
"    float sm = clamp((uW - 8.0) / 6.0, 0.0, 1.0);\n" +
"    float2 r = p / max(length(p), 1e-3);\n" +
"    // Dark rim and the cream stone cornice on the outer edge.\n" +
"    c = over(c, float3(0.07, 0.07, 0.09), fill(abs(v) - 0.72) * 0.9);\n" +
"    c = over(c, float3(0.86, 0.8, 0.69) * (0.85 + 0.2 * clamp(-r.x - r.y, -1.0, 1.0)), fill(abs(v - 0.56) - 0.1));\n" +
"    // Zinc mansard: steep sides, a flatter top, seen from above and lit from the top left.\n" +
"    float slope = v < -0.22 ? -2.2 : (v > 0.22 ? 2.6 : 0.35 * v / 0.22);\n" +
"    float id, id2;\n" +
"    float2 g = cells(p, fit(mix(1.4, 0.62, sm)), 0.0, id);\n" +
"    float sw = mix(1.8, 1.0, sm);\n" +
"    float seam = smoothstep(0.07 * sw, 0.0, abs(g.x));\n" +
"    float side = smoothstep(0.12 * sw, 0.02, abs(g.x - 0.07 * sw)) - smoothstep(0.12 * sw, 0.02, abs(g.x + 0.07 * sw));\n" +
"    float2 tg = float2(-r.y, r.x);\n" +
"    float3 n = normalize(float3(r * slope * 0.55 + tg * side * 0.35, 1.0));\n" +
"    float3 L = normalize(float3(-0.45, -0.6, 0.65));\n" +
"    float dif = clamp(dot(n, L), 0.0, 1.0);\n" +
"    float3 zinc = float3(0.36, 0.41, 0.48) * (0.88 + 0.12 * hash(id * 3.1));\n" +
"    float3 zc = zinc * (0.42 + 0.85 * dif) + float3(0.9, 0.95, 1.0) * pow(clamp(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0, 1.0), 30.0) * 0.3;\n" +
"    zc += float3(0.08) * seam * dif;\n" +
"    c = over(c, zc, band(p));\n" +
"    // Dormers on the outer slope and clay chimney pots on the inner side.\n" +
"    float2 h = cells(p, fit(mix(9.0, 4.0, sm)), 0.0, id2);\n" +
"    float ds = mix(1.45, 1.0, sm);\n" +
"    h.x /= ds;\n" +
"    float2 dq = float2(h.x, v - 0.28);\n" +
"    float dor = sdBox(dq, float2(0.15, 0.13));\n" +
"    c = over(c, float3(0.1, 0.1, 0.12), fill(dor - 0.07) * 0.8);\n" +
"    float lit = step(0.55, hash(id2 * 1.7 + 0.3));\n" +
"    c = over(c, float3(0.9, 0.86, 0.77), fill(dor));\n" +
"    c = over(c, mix(float3(0.16, 0.2, 0.27), float3(1.0, 0.8, 0.45), lit), fill(sdBox(dq + float2(0.0, -0.02), float2(0.08, 0.08))));\n" +
"    c = over(c, zinc * 1.25, fill(sdBox(dq + float2(0.0, 0.17), float2(0.25, 0.05))));\n" +
"    float2 cq = float2(h.x - 1.0, v + 0.3);\n" +
"    float pots = sdBox(cq, float2(0.24, 0.1));\n" +
"    c = over(c, float3(0.1, 0.08, 0.08), fill(pots - 0.06) * 0.8 * step(0.4, hash(id2 * 5.3)));\n" +
"    float3 clay = float3(0.72, 0.42, 0.3) * (0.85 + 0.3 * clamp(-cq.y * 4.0, -1.0, 1.0));\n" +
"    c = over(c, clay, fill(pots) * step(0.4, hash(id2 * 5.3)));\n" +
"    // The tower stands on the roofs at the bottom, with a soft contact shadow.\n" +
"    c = over(c, float3(0.0), 0.5 * exp(-tq.x * tq.x * 0.5 - (tq.y - 0.35) * (tq.y - 0.35) * 2.5) * band(p));\n" +
"    float4 tw = frTower(tq / S, 1.0 / (uW * S));\n" +
"    c = tw + c * (1.0 - tw.a);\n" +
"    // Tip light: a warm blink every 2 s.\n" +
"    c = over(c, float3(1.0, 0.85, 0.55), bl * clamp(1.0 - tipd / 0.45, 0.0, 1.0) * 0.9);\n" +
"    return c;\n" +
"}\n";

    // France: Paris at dusk from the Seine. A violet-to-amber sky, the Eiffel Tower in 3D on the
    // right lit gold from inside and by the last light, Haussmann blocks (cream stone, zinc
    // mansards, lit windows) along the quay and the river below with lamp reflections. Once a
    // minute the tower sparkles for a few seconds.
    static final String CHAT = "float frW(float s) { return 0.014 + 0.2 * pow(max(1.0 - s, 0.0), 2.6); }\n" +
"float frBox(float3 p, float3 b) { float3 q = abs(p) - b; return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0); }\n" +
"// The tower in units of its height (300 m), y up, the foot at y = 0.\n" +
"float frMap(float3 p) {\n" +
"    float s = clamp(p.y, 0.0, 1.0), w = frW(s);\n" +
"    float2 a = abs(p.xz);\n" +
"    float th = mix(0.045, 0.012, sqrt(s));\n" +
"    float d = max(max(abs(a.x - w), abs(a.y - w)) - th, max(-p.y, p.y - 0.92)) * 0.7;\n" +
"    float w1 = frW(0.19), w2 = frW(0.38);\n" +
"    d = min(d, frBox(p - float3(0.0, 0.19, 0.0), float3(w1 + 0.02, 0.016, w1 + 0.02)));\n" +
"    d = min(d, frBox(p - float3(0.0, 0.38, 0.0), float3(w2 + 0.015, 0.012, w2 + 0.015)));\n" +
"    d = min(d, frBox(p - float3(0.0, 0.915, 0.0), float3(0.026, 0.022, 0.026)));\n" +
"    float az = max(a.x, a.y), ax = min(a.x, a.y);\n" +
"    float wa = frW(0.04);\n" +
"    float ya = 0.05 + 0.11 * sqrt(clamp(1.0 - ax * ax / (wa * wa), 0.0, 1.0));\n" +
"    d = min(d, max(length(float2(p.y - ya, az - frW(p.y))) - 0.012, p.y - 0.18));\n" +
"    float2 ty = float2(length(p.xz) - mix(0.01, 0.004, clamp((p.y - 0.94) / 0.16, 0.0, 1.0)), abs(p.y - 1.02) - 0.08);\n" +
"    return min(d, min(max(ty.x, ty.y), 0.0) + length(max(ty, 0.0)));\n" +
"}\n" +
"// The tower lit by the last light from the left and gold from inside. q in H units.\n" +
"float4 frTower(float2 q, float px, float spark) {\n" +
"    if (abs(q.x) > 0.3 || q.y < 0.0 || q.y > 1.12) return float4(0.0);\n" +
"    float yaw = 0.42, pit = -0.06;\n" +
"    float3 ro = float3(q.x, q.y - 0.5, 1.2), rd = float3(0.0, 0.0, -1.0), L = normalize(float3(-0.75, 0.3, 0.55));\n" +
"    ro.yz = rot(ro.yz, pit); rd.yz = rot(rd.yz, pit); L.yz = rot(L.yz, pit);\n" +
"    ro.xz = rot(ro.xz, yaw); rd.xz = rot(rd.xz, yaw); L.xz = rot(L.xz, yaw);\n" +
"    ro.y += 0.5;\n" +
"    float t = 0.0, md = 1e3, mt = 0.0;\n" +
"    for (int i = 0; i < 40; i++) {\n" +
"        float d = frMap(ro + rd * t);\n" +
"        if (d < md) { md = d; mt = t; }\n" +
"        if (d < 0.0015 || t > 2.4) break;\n" +
"        t += max(d * 0.9, 0.003);\n" +
"    }\n" +
"    float a = clamp(0.5 - (md - 0.0015) / px, 0.0, 1.0);\n" +
"    if (a <= 0.0) return float4(0.0);\n" +
"    float3 p = ro + rd * mt;\n" +
"    float2 e = float2(0.003, -0.003);\n" +
"    float3 n = normalize(e.xyy * frMap(p + e.xyy) + e.yyx * frMap(p + e.yyx) + e.yxy * frMap(p + e.yxy) + e.xxx * frMap(p + e.xxx));\n" +
"    float sh = 1.0, st = 0.02;\n" +
"    for (int i = 0; i < 6; i++) { float d = frMap(p + n * 0.005 + L * st); sh = min(sh, 6.0 * d / st); st += max(d, 0.03); }\n" +
"    sh = clamp(sh, 0.0, 1.0);\n" +
"    float ao = clamp(0.35 + 0.65 * frMap(p + n * 0.03) / 0.03, 0.0, 1.0);\n" +
"    float3 alb = mix(float3(0.33, 0.22, 0.14), float3(0.58, 0.42, 0.28), clamp(p.y * 1.3, 0.0, 1.0));\n" +
"    float s2 = max(abs(p.x), abs(p.z)) > min(abs(p.x), abs(p.z)) ? p.z + p.x : p.x - p.z;\n" +
"    float lat = min(abs(fract((p.y + s2) * 20.0) - 0.5), abs(fract((p.y - s2) * 20.0) - 0.5));\n" +
"    float3 V = -rd;\n" +
"    float web = smoothstep(0.2, 0.04, lat) * smoothstep(0.15, 0.45, abs(dot(n, V)));\n" +
"    float dif = clamp(dot(n, L), 0.0, 1.0) * sh;\n" +
"    float3 col = alb * (float3(1.3, 0.85, 0.6) * dif + float3(0.28, 0.25, 0.42) * (0.5 + 0.5 * n.y) * ao);\n" +
"    col += alb * float3(1.0, 0.55, 0.18) * (0.3 + 0.75 * web) * (0.45 + 0.55 * ao);\n" +
"    col += 0.3 * pow(clamp(dot(n, normalize(L + V)), 0.0, 1.0), 20.0) * sh * float3(1.0, 0.8, 0.6);\n" +
"    col += float3(0.5, 0.45, 0.7) * pow(1.0 - clamp(dot(n, V), 0.0, 1.0), 3.0) * 0.25;\n" +
"    float2 sc = floor(q * 140.0);\n" +
"    float tw = step(0.9, hash2(sc + floor(uT * 5.0) * 3.1)) * spark;\n" +
"    col += float3(1.0, 0.97, 0.88) * tw * 1.5;\n" +
"    return float4(col / (col + 0.55) * 1.25, a);\n" +
"}\n" +
"float3 scene(float2 uv) {\n" +
"    float H = uH(), t = uT, x = uv.x, y = uv.y;\n" +
"    float yq = H - 0.24;\n" +
"    // Dusk sky: indigo above, violet, rose and amber at the horizon.\n" +
"    float k = clamp(y / (yq - 0.1), 0.0, 1.0);\n" +
"    float3 c = mix(float3(0.1, 0.1, 0.22), float3(0.3, 0.24, 0.42), smoothstep(0.0, 0.55, k));\n" +
"    c = mix(c, float3(0.72, 0.42, 0.42), smoothstep(0.55, 0.85, k));\n" +
"    c = mix(c, float3(0.96, 0.66, 0.4), smoothstep(0.82, 1.0, k));\n" +
"    c += float3(0.25, 0.14, 0.05) * exp(-length((uv - float2(0.08, yq - 0.18)) * float2(1.2, 3.0)) * 3.0);\n" +
"    float cl = fbm(float2(x * 3.0 + 1.3, y * 9.0));\n" +
"    c = mix(c, mix(float3(0.42, 0.3, 0.45), float3(0.95, 0.62, 0.5), k * k), smoothstep(0.55, 0.8, cl) * 0.35 * smoothstep(0.35, 0.7, k));\n" +
"    float st = step(0.996, hash2(floor(uv * 260.0))) * (1.0 - smoothstep(0.1, 0.4, k));\n" +
"    c += float3(0.5) * st * (0.6 + 0.4 * sin(t * TAU / 10.0 + hash2(floor(uv * 260.0)) * 30.0));\n" +
"    // The tower, a little behind the quay, with its sparkle once a minute.\n" +
"    float S = 0.7, tx = 0.72, ty = yq - 0.08;\n" +
"    float2 tq = float2(x - tx, ty - y) / S;\n" +
"    float spark = smoothstep(0.0, 0.01, fract(t / 60.0)) * smoothstep(0.09, 0.07, fract(t / 60.0));\n" +
"    c += float3(0.35, 0.2, 0.06) * exp(-length(tq - float2(0.0, 0.25)) * 5.0) * 0.5;\n" +
"    // Beacon: a soft beam sweeping round from the top every 24 s.\n" +
"    float ba = t * TAU / 24.0;\n" +
"    float2 bq = float2(x - tx, y - (ty - 1.0 * S));\n" +
"    float bl = cos(ba) * 0.9;\n" +
"    float beam = exp(-abs(bq.y + bq.x * 0.03) * 160.0) * step(0.0, bq.x * bl) * clamp(1.0 - abs(bq.x) / max(abs(bl), 0.01), 0.0, 1.0);\n" +
"    c += float3(1.0, 0.9, 0.7) * beam * 0.35;\n" +
"    float3 sky = c;\n" +
"    float4 tw = frTower(tq, 1.0 / (uRes.x * S), spark);\n" +
"    c = mix(c, tw.rgb / max(tw.a, 0.001), tw.a);\n" +
"    // Haussmann blocks: a hazy far row, then the near row along the quay.\n" +
"    for (int r = 0; r < 2; r++) {\n" +
"        float fr = float(r);\n" +
"        float cw = 0.2 - 0.06 * fr;\n" +
"        float bx = x + 0.37 * fr;\n" +
"        float ci = floor(bx / cw), lx = fract(bx / cw) * cw;\n" +
"        float top = yq - 0.2 + 0.08 * fr - 0.035 * hash(ci * 2.3 + fr * 9.0);\n" +
"        float rh = 0.05 - 0.015 * fr;\n" +
"        float sl = clamp((y - top) / rh, 0.0, 1.0);\n" +
"        float roof = max(abs(lx - cw * 0.5) - cw * 0.5 + (1.0 - sl) * rh * 0.7, max(top - y, y - top - rh));\n" +
"        float wall = max(abs(lx - cw * 0.5) - cw * 0.5, top + rh - y);\n" +
"        float haze = fr == 0.0 ? 0.55 : 0.0;\n" +
"        float3 stone = mix(float3(0.78, 0.66, 0.55), float3(0.5, 0.4, 0.42), clamp((y - top) / 0.25, 0.0, 1.0));\n" +
"        stone *= 0.85 + 0.15 * smoothstep(0.0, cw, lx);\n" +
"        float2 wq = float2(fract(lx / (cw / 5.0)) - 0.5, fract((y - top - rh) / 0.032) - 0.5);\n" +
"        float win = step(abs(wq.x), 0.2) * step(abs(wq.y), 0.28) * step(top + rh + 0.01, y) * step(0.04, abs(lx - cw * 0.5) - cw * 0.0);\n" +
"        float wid = hash(floor(bx / (cw / 5.0)) * 1.3 + floor((y - top - rh) / 0.032) * 7.0 + fr);\n" +
"        float lit = step(fract(wid + t / 120.0), 0.3);\n" +
"        stone = mix(stone, mix(float3(0.25, 0.22, 0.3), float3(1.0, 0.75, 0.42), lit), win * (1.0 - fr * 0.5));\n" +
"        float bal = step(abs(y - top - rh - 0.069), 0.004) + step(abs(y - top - rh - 0.165), 0.004);\n" +
"        stone = mix(stone, float3(0.15, 0.13, 0.16), bal * 0.7);\n" +
"        float3 zinc = mix(float3(0.42, 0.45, 0.55), float3(0.28, 0.3, 0.38), sl);\n" +
"        float dx = abs(fract(lx / 0.04) - 0.5) * 0.04;\n" +
"        float dorm = max(max(dx - 0.006, top + rh * 0.35 - y), y - top - rh * 0.85);\n" +
"        zinc = mix(zinc, mix(float3(0.2, 0.2, 0.26), float3(1.0, 0.8, 0.5), step(0.6, hash(floor(bx / 0.04) + fr * 5.0))), fillp(dorm, 1.0));\n" +
"        float2 ch = float2(lx - cw * (0.2 + 0.6 * hash(ci * 5.1 + fr)), y - top);\n" +
"        float stack = sdBox(ch + float2(0.0, 0.012), float2(0.014 - 0.004 * fr, 0.014));\n" +
"        // Haze from the sky, not from what is behind, so the tower never shows through the roofs.\n" +
"        float3 fog = mix(sky, float3(0.6, 0.45, 0.5), 0.4);\n" +
"        float3 bcol = mix(stone, fog, haze);\n" +
"        c = mix(c, mix(zinc, fog, haze), fillp(roof, 1.0));\n" +
"        c = mix(c, mix(float3(0.55, 0.36, 0.3), fog, haze), fillp(stack, 1.0));\n" +
"        c = mix(c, bcol, fillp(wall, 1.0));\n" +
"    }\n" +
"    // Quay wall with lamps, then the Seine mirroring the sky and the lights.\n" +
"    float qw = step(yq, y) * step(y, yq + 0.035);\n" +
"    c = mix(c, float3(0.42, 0.34, 0.33) * (0.8 + 0.2 * step(0.5, fract(x * 30.0))), qw);\n" +
"    float lx2 = abs(fract(x / 0.11) - 0.5) * 0.11;\n" +
"    float lamp = length(float2(lx2, y - (yq - 0.012)));\n" +
"    c += float3(1.0, 0.75, 0.4) * exp(-lamp * 260.0) * 0.9;\n" +
"    if (y > yq + 0.035) {\n" +
"        float wy = y - yq - 0.035;\n" +
"        float rip = vnoise(float2(x * 40.0, wy * 140.0 + sin(t * TAU / 20.0) * 1.5));\n" +
"        float3 w = mix(float3(0.62, 0.4, 0.38), float3(0.12, 0.12, 0.22), clamp(wy / 0.2, 0.0, 1.0));\n" +
"        w += float3(1.0, 0.72, 0.38) * exp(-lx2 * 140.0) * smoothstep(0.45, 0.75, rip) * 0.7;\n" +
"        w += float3(1.0, 0.7, 0.3) * exp(-abs(x - tx) * 40.0) * smoothstep(0.4, 0.8, rip) * 0.6 * (1.0 + spark);\n" +
"        float lin = smoothstep(0.0, 0.5, abs(fract(wy * 90.0 + t / 12.0) - 0.5) - 0.3);\n" +
"        c = w * (0.9 + 0.15 * lin);\n" +
"    }\n" +
"    return c;\n" +
"}\n";


    // France: two-tone zinc band, the Eiffel Tower as a bold sticker standing on it at the bottom,
    // lit from the left with one gold highlight; a glint climbs it every 4 s.
    static final String SMALL = "float frSW(float y) { return 0.05 + 0.42 * pow(clamp(1.0 - (y + 0.2) / 1.2, 0.0, 1.0), 2.4); }\n" +
"float4 ring(float2 p) {\n" +
"    float4 c = sBand(p, float3(0.44, 0.5, 0.58), float3(0.32, 0.36, 0.43), fit(2.4));\n" +
"    float k = 2.9;\n" +
"    float2 q = sAt(p, 0.5, k) + float2(0.0, 0.05);\n" +
"    q.x = -q.x;\n" +
"    // The A: legs curving in to the needle, the arch cut under the first floor.\n" +
"    float y = q.y;\n" +
"    float d = max(abs(q.x) - frSW(y), max(-0.2 - y, y - 1.0));\n" +
"    d = max(d, -sdEllipse(q - float2(0.0, -0.2), float2(frSW(-0.2) - 0.16, 0.24)));\n" +
"    d = min(d, sdBox(q - float2(0.0, 0.1), float2(frSW(0.1) + 0.06, 0.045)));\n" +
"    d = min(d, sdBox(q - float2(0.0, 0.36), float2(frSW(0.36) + 0.05, 0.035)));\n" +
"    d = min(d, sdBox(q - float2(0.0, 1.07), float2(0.025, 0.12)));\n" +
"    c = sInk(c, d, k);\n" +
"    float3 br = mix(float3(0.42, 0.28, 0.17), float3(0.7, 0.52, 0.34), clamp(y + 0.3, 0.0, 1.0));\n" +
"    br *= 0.72 + 0.5 * clamp(0.5 - q.x / (frSW(y) * 2.0 + 0.01), 0.0, 1.0);\n" +
"    float hl = smoothstep(0.06, 0.0, abs(q.x + frSW(y) * 0.45)) * 0.5;\n" +
"    float gl = smoothstep(0.08, 0.0, abs(y - (fract(uT / 4.0) * 1.5 - 0.25)));\n" +
"    br = mix(br, float3(1.0, 0.86, 0.55), max(hl * 0.6, gl * 0.8));\n" +
"    c = sCol(c, d, k, br);\n" +
"    return c;\n" +
"}\n";
}

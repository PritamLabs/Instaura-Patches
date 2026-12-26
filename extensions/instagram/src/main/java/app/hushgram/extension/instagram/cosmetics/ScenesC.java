/* Derived from InstaEclipse v1.0.0, GPL-3.0-only; see cosmetics-upstream licenses. */
package app.hushgram.extension.instagram.cosmetics;

import androidx.annotation.Nullable;

/** Character rings and chat scenes, see {@link SceneShaders}. */
final class ScenesC {

    private ScenesC() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 17: return CHASE_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 17: return CHASE_CHAT;
            default: return null;
        }
    }

    // Reaper: a strip of moonlit mist. A small hooded reaper in a dark cloak floats round it with
    // his little scythe, chasing a golden hourglass whose sand runs out with the loop (it flips at
    // the end); the gap between them opens and closes.
    static final String CHASE_RING = "// The key light (top left of the screen) in the frame of something riding the ring at turn a:\n" +
"// x forward, y towards the photo.\n" +
"float2 rpL(float a) {\n" +
"    float g = a * TAU;\n" +
"    float2 Ls = normalize(float2(-0.55, -0.83));\n" +
"    return float2(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))));\n" +
"}\n" +
"float3 rpLit(float3 alb, float3 n, float3 L, float sp, float3 rimC) {\n" +
"    float dif = max(dot(n, L), 0.0) * 0.8 + 0.2 * (dot(n, L) * 0.5 + 0.5);\n" +
"    float nh = max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0);\n" +
"    return alb * (0.4 + 0.85 * dif) + float3(1.0, 0.97, 0.9) * pow(nh, 40.0) * sp + rimC * pow(clamp(1.0 - n.z, 0.0, 1.0), 2.5);\n" +
"}\n" +
"float4 rpGlass(float4 c, float2 q, float f, float3 L) {\n" +
"    // q: x along the ring, y towards the photo, strokes. Sand in the upper bulb f, 0..1.\n" +
"    float ay = abs(q.y - 0.75);\n" +
"    float hw = 0.08 + 0.5 * smoothstep(0.0, 0.55, ay);\n" +
"    float gl = max(abs(q.x) - hw, ay - 0.62);\n" +
"    float caps = min(sdBox(q - float2(0.0, 0.08), float2(0.58, 0.09)), sdBox(q - float2(0.0, 1.42), float2(0.58, 0.09))) - 0.03;\n" +
"    float posts = sdBox(float2(abs(q.x) - 0.5, q.y - 0.75), float2(0.05, 0.62));\n" +
"    float fr = min(caps, posts);\n" +
"    c = over(c, float3(0.1, 0.06, 0.02), fill(min(gl, fr) - 0.12) * 0.9);\n" +
"    // Glass: clear in the middle, bright at the curved edges (Fresnel), one window highlight.\n" +
"    float xn = clamp(q.x / max(hw, 0.05), -1.0, 1.0);\n" +
"    float3 gn = normalize(float3(xn, 0.0, sqrt(max(1.0 - xn * xn, 0.0)) + 0.05));\n" +
"    float fres = pow(clamp(1.0 - gn.z, 0.0, 1.0), 2.0);\n" +
"    c = over(c, float3(0.86, 0.92, 0.98), fill(gl) * (0.25 + 0.6 * fres));\n" +
"    float top = max(gl, max(q.y - 0.72, (0.72 - 0.55 * f) - q.y));\n" +
"    float bot = max(gl, max((1.37 - 0.55 * (1.0 - f)) - q.y, q.y - 1.37));\n" +
"    float stream = max(abs(q.x) - 0.04, abs(q.y - 1.0) - 0.3) + step(f, 0.01) * 9.0;\n" +
"    float3 sand = float3(0.98, 0.78, 0.3) * (0.7 + 0.45 * clamp(0.5 + 0.5 * dot(float2(xn, 0.3), L.xy), 0.0, 1.0));\n" +
"    c = over(c, sand, fill(min(min(top, bot), stream)));\n" +
"    c = over(c, float3(1.0), fill(abs(q.x + hw * 0.45) - 0.04) * fill(gl + 0.06) * 0.55);\n" +
"    // Wooden caps and posts, rounded.\n" +
"    float px = clamp((abs(q.x) - 0.5) / 0.06, -1.0, 1.0) * sign(q.x);\n" +
"    float cy = clamp((abs(q.y - 0.75) - 0.67) / 0.12, -1.0, 1.0) * sign(q.y - 0.75);\n" +
"    float3 wn = normalize(float3(posts < caps ? px : 0.0, posts < caps ? 0.0 : cy, 0.8));\n" +
"    c = over(c, rpLit(float3(0.62, 0.42, 0.22), wn, L, 0.5, float3(0.2, 0.15, 0.1)), fill(fr));\n" +
"    return c;\n" +
"}\n" +
"float4 rpReaper(float4 c, float2 q, float t, float3 L) {\n" +
"    // q: x forward, y towards the photo, strokes. He flies head first, cloak trailing.\n" +
"    float wave = 0.1 * sin(q.x * 5.0 - t * TAU * 2.0) * clamp(-q.x, 0.0, 1.5);\n" +
"    float hood = sdCircle(q - float2(0.5, 0.0), 0.52);\n" +
"    float2 tq = q - float2(0.0, wave);\n" +
"    float hwid = 0.48 + 0.12 * tq.x;\n" +
"    float tail = max(abs(tq.y) - hwid, max(tq.x - 0.5, -tq.x - 1.35));\n" +
"    float notch = tq.x < -0.95 ? 0.3 * smoothstep(-0.95, -1.4, tq.x) - abs(tq.y + 0.05) : -9.0;\n" +
"    tail = max(tail, notch);\n" +
"    hood = smin(hood, sdSeg(q, float2(0.35, 0.0), float2(-0.05, -0.62)) - 0.12, 0.25);\n" +
"    float body = smin(hood, tail, 0.2);\n" +
"    float stick = sdSeg(q, float2(-0.5, 0.55), float2(0.75, -0.75)) - 0.07;\n" +
"    float2 bq = q - float2(0.75, -0.75);\n" +
"    float blade = max(sdCircle(bq - float2(-0.35, 0.0), 0.62), -sdCircle(bq - float2(-0.42, 0.22), 0.6));\n" +
"    blade = max(blade, bq.y - 0.05);\n" +
"    float tool = min(stick, blade);\n" +
"    c = over(c, float3(0.03, 0.03, 0.05), fill(min(body, tool) - 0.12) * 0.9);\n" +
"    float3 mr = float3(0.55, 0.62, 0.8);\n" +
"    c = over(c, rpLit(float3(0.6, 0.42, 0.24), normalize(float3(0.0, 0.6, 0.8)), L, 0.4, mr * 0.2), fill(stick));\n" +
"    float3 bn = normalize(float3(-bq.x * 0.4, -0.3 - bq.y * 0.6, 0.8));\n" +
"    c = over(c, rpLit(float3(0.78, 0.82, 0.9), bn, L, 1.2, mr * 0.4), fill(blade));\n" +
"    // Cloak: the hood a soft ball, the trailing cloth rolled across its width and rippling along it.\n" +
"    float2 he = (q - float2(0.5, 0.0)) / 0.56;\n" +
"    float3 hn = normalize(float3(he, sqrt(max(1.0 - dot(he, he), 0.0)) + 0.1));\n" +
"    float yn = clamp(tq.y / max(hwid, 0.1), -1.0, 1.0);\n" +
"    float slope = 0.5 * cos(q.x * 5.0 - t * TAU * 2.0) * clamp(-q.x, 0.0, 1.5);\n" +
"    float3 tn = normalize(float3(-slope * 0.6, yn * 0.8, sqrt(max(1.0 - yn * yn, 0.0)) + 0.3));\n" +
"    float3 n = normalize(mix(tn, hn, clamp((tail - hood) * 3.0 + 0.5, 0.0, 1.0)));\n" +
"    float3 cl = mix(float3(0.14, 0.13, 0.2), float3(0.3, 0.28, 0.4), clamp(q.x * 0.4 + 0.6, 0.0, 1.0));\n" +
"    c = over(c, clamp(rpLit(cl, n, L, 0.25, mr * 0.55), 0.0, 1.0), fill(body));\n" +
"    // Face: a dark opening at the front of the hood with two round white eyes.\n" +
"    c = over(c, float3(0.02, 0.02, 0.03), fill(sdEllipse(q - float2(0.72, 0.04), float2(0.24, 0.28))));\n" +
"    float blink = step(0.05, abs(fract(t / 3.0) - 0.4));\n" +
"    c = over(c, float3(0.86, 0.89, 0.94), fill(sdEllipse(q - float2(0.8, -0.07), float2(0.08 * blink + 0.01, 0.08))));\n" +
"    c = over(c, float3(0.86, 0.89, 0.94), fill(sdEllipse(q - float2(0.8, 0.15), float2(0.08 * blink + 0.01, 0.08))));\n" +
"    float2 hq = (q - float2(0.12, -0.12)) / 0.15;\n" +
"    float3 hhn = normalize(float3(hq, sqrt(max(1.0 - dot(hq, hq), 0.0)) + 0.1));\n" +
"    c = over(c, rpLit(float3(0.26, 0.24, 0.34), hhn, L, 0.3, mr * 0.3), fill(sdCircle(q - float2(0.12, -0.12), 0.15)));\n" +
"    return c;\n" +
"}\n" +
"float4 ring(float2 p) {\n" +
"    float v = rv(p), a = turns(p), L = ringLen();\n" +
"    if (v < -2.6 || v > 1.4) return float4(0.0);\n" +
"    float4 c = float4(0.0);\n" +
"    // Moonlit mist as a soft tube: brighter on the side facing the key light, fog drifting in it.\n" +
"    float m = sin((a * fit(6.0) - uT / 12.0) * TAU + v * 1.2) * 0.5 + sin((a * fit(3.5) + uT / 8.0) * TAU) * 0.5;\n" +
"    float s = clamp(v / 0.5, -1.0, 1.0);\n" +
"    float2 rd = p / max(length(p), 1.0);\n" +
"    float3 bn = float3(rd * s * 0.8, sqrt(max(1.0 - s * s * 0.64, 0.0)));\n" +
"    float3 Lk = normalize(float3(-0.5, -0.7, 0.75));\n" +
"    float3 mist = mix(float3(0.16, 0.19, 0.27), float3(0.34, 0.39, 0.5), clamp(dot(bn, Lk), 0.0, 1.0));\n" +
"    mist = mix(mist, float3(0.62, 0.67, 0.75), smoothstep(-0.2, 1.0, m) * 0.5 * (1.0 - 0.5 * abs(s)));\n" +
"    mist += float3(0.7, 0.75, 0.85) * pow(max(dot(bn, normalize(Lk + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * 0.25;\n" +
"    c = over(c, float3(0.06, 0.07, 0.1), fill(abs(v) - 0.62) * 0.9);\n" +
"    c = over(c, mist, band(p));\n" +
"    // A trail of golden grains the hourglass leaves along the middle.\n" +
"    float k = fit(0.9);\n" +
"    float gx = (fract(a * k) - 0.5) * L / k;\n" +
"    c = over(c, float3(0.98, 0.82, 0.4), fill(length(float2(gx, v + 0.05)) - 0.08) * 0.7);\n" +
"    // One lap every 6 s; the reaper closes in and drops back every 3 s.\n" +
"    float pos = uT / 6.0;\n" +
"    float gap = (3.6 + 1.1 * sin(uT * TAU / 3.0)) / L;\n" +
"    float2 qg = at(p, pos);\n" +
"    qg.y = -qg.y;\n" +
"    float2 qr = at(p, pos - gap);\n" +
"    qr.y = -qr.y;\n" +
"    if (abs(qg.x) > 2.0 && abs(qr.x) > 2.6) return c;\n" +
"    // Soft shadows of both on the mist, down from the light.\n" +
"    float2 lg = rpL(pos), lr = rpL(pos - gap);\n" +
"    float sg = sdEllipse(qg + lg * 0.35 - float2(0.0, 0.85), float2(0.7, 0.85));\n" +
"    float sr = sdEllipse(qr + lr * 0.35 - float2(-0.3, 0.3), float2(1.6, 0.7));\n" +
"    c = over(c, float3(0.02, 0.02, 0.05), clamp(0.5 - min(sg, sr) * 2.0, 0.0, 1.0) * band(p) * 0.35);\n" +
"    float k24 = uT / 24.0;\n" +
"    float flip = smoothstep(0.92, 1.0, k24);\n" +
"    float f = 1.0 - smoothstep(0.0, 0.9, k24);\n" +
"    float2 gq = qg / 1.15 - float2(0.0, 0.75 - 0.05 * sin(uT * TAU / 1.5));\n" +
"    gq = rot(gq, flip * 3.14159265);\n" +
"    gq.y = gq.y + 0.75;\n" +
"    c = rpGlass(c, gq, f, normalize(float3(lg, 0.75)));\n" +
"    c = rpReaper(c, qr / 1.25 - float2(0.0, 0.25 + 0.1 * sin(uT * TAU / 1.5)), uT, normalize(float3(lr, 0.75)));\n" +
"    return c;\n" +
"}\n";

    // Reaper: a calm moonlit field at twilight. Mist lies over dark rolling hills, a big soft
    // hourglass stands in the grass with its sand trickling down over two minutes (it turns over at
    // the end), and once a loop the little reaper floats across under the moon.
    static final String CHASE_CHAT = "float3 scene(float2 uv) {\n" +
"    float H = uH(), t = uT;\n" +
"    float y = uv.y / H;\n" +
"    float3 c = mix(float3(0.11, 0.15, 0.24), float3(0.3, 0.33, 0.42), smoothstep(0.0, 0.75, y));\n" +
"    // Moon and its halo, top right; it is the key light for everything below.\n" +
"    float2 mo = float2(0.76, 0.24);\n" +
"    float md = length(uv - mo);\n" +
"    c += float3(0.1, 0.11, 0.12) * exp(-md * 7.0);\n" +
"    float2 mq = (uv - mo) / 0.06;\n" +
"    float ml = 0.8 + 0.2 * max(dot(float3(mq, sqrt(max(1.0 - dot(mq, mq), 0.0))), normalize(float3(-0.3, -0.3, 0.9))), 0.0);\n" +
"    c = mix(c, float3(0.93, 0.92, 0.84) * ml, fillp(md - 0.06, 1.5));\n" +
"    // Hills: two dark layers, their crests rimmed by the moon, a mist band drifting between them.\n" +
"    float h1 = H * 0.72 + 0.04 * sin(uv.x * 4.0 + 1.0) + 0.02 * sin(uv.x * 9.0);\n" +
"    float h2 = H * 0.8 + 0.03 * sin(uv.x * 3.0 + 3.5) + 0.015 * sin(uv.x * 11.0 + 1.0);\n" +
"    float3 hill1 = mix(float3(0.2, 0.23, 0.3), float3(0.14, 0.17, 0.22), smoothstep(0.0, 0.08, uv.y - h1));\n" +
"    c = mix(c, hill1, fillp(h1 - uv.y, 2.0));\n" +
"    float fog = fbm(float2(uv.x * 3.0 + t / 60.0, uv.y * 6.0));\n" +
"    c = mix(c, float3(0.42, 0.45, 0.52), smoothstep(0.1, 0.0, abs(uv.y - H * 0.76)) * (0.3 + 0.4 * fog));\n" +
"    float3 hill2 = mix(float3(0.2, 0.23, 0.29), float3(0.08, 0.1, 0.14), smoothstep(0.0, 0.05, uv.y - h2));\n" +
"    c = mix(c, hill2, fillp(h2 - uv.y, 2.0));\n" +
"    // Grass tufts along the near hill's crest.\n" +
"    float gr = abs(fract(uv.x * 90.0) - 0.5) * 0.011 + (uv.y - h2);\n" +
"    c = mix(c, float3(0.1, 0.13, 0.17), fillp(-gr - 0.006 * vnoise(float2(uv.x * 40.0, 1.0)), 1.0) * 0.8 * step(uv.y, h2 + 0.01));\n" +
"    // The hourglass on the near hill: wood frame, glass and sand, lit from the moon (up right),\n" +
"    // its shadow stretching left on the grass.\n" +
"    float2 hc = float2(0.2, H * 0.8 + 0.03 * sin(4.1) + 0.015 * sin(3.2) - 0.12);\n" +
"    float2 sq = (uv - hc - float2(-0.07, 0.125)) / float2(0.12, 0.016);\n" +
"    c *= 1.0 - 0.45 * clamp(1.0 - length(sq), 0.0, 1.0) * step(h2 - 0.003, uv.y);\n" +
"    float k = fract(t / 120.0);\n" +
"    float flip = smoothstep(0.95, 1.0, k);\n" +
"    float f = 1.0 - smoothstep(0.0, 0.93, k);\n" +
"    float2 q = rot(uv - hc, flip * 3.14159265);\n" +
"    float ay = abs(q.y);\n" +
"    float hw = 0.008 + 0.06 * smoothstep(0.0, 0.085, ay);\n" +
"    float gl = max(abs(q.x) - hw, ay - 0.1);\n" +
"    float caps = sdBox(float2(q.x, ay - 0.112), float2(0.085, 0.012)) - 0.004;\n" +
"    float posts = sdBox(float2(abs(q.x) - 0.074, q.y), float2(0.006, 0.11));\n" +
"    float xn = clamp(q.x / max(hw, 0.01), -1.0, 1.0);\n" +
"    float3 gn = float3(xn, 0.0, sqrt(max(1.0 - xn * xn, 0.0)));\n" +
"    float3 Lm = normalize(float3(0.55, -0.5, 0.65));\n" +
"    // Glass: the hills seen through it, darker, with bright Fresnel edges and the moon's streak.\n" +
"    c = mix(c, c * 0.75 + float3(0.04, 0.05, 0.07), fillp(gl, 1.5));\n" +
"    c += float3(0.6, 0.65, 0.75) * pow(clamp(1.0 - gn.z, 0.0, 1.0), 2.0) * 0.35 * fillp(gl, 1.5);\n" +
"    c += float3(0.9, 0.9, 0.85) * fillp(abs(xn - 0.5) * hw - 0.0025, 1.0) * fillp(gl + 0.006, 1.0) * 0.5;\n" +
"    float top = max(gl, max(q.y, -q.y - 0.09 * f));\n" +
"    float bot = max(gl, (0.1 - 0.09 * (1.0 - f)) - q.y);\n" +
"    float stream = max(abs(q.x) - 0.002, q.y > 0.0 ? q.y - 0.1 : -q.y) + step(f, 0.01) * 9.0;\n" +
"    float3 sand = float3(0.93, 0.76, 0.42) * (0.65 + 0.45 * max(dot(gn, Lm), 0.0));\n" +
"    c = mix(c, sand, fillp(min(min(top, bot), stream), 2.0) * 0.9);\n" +
"    // Wood: posts as round rods, caps as rounded slabs with a lit top edge.\n" +
"    float px = clamp((abs(q.x) - 0.074) / 0.007, -1.0, 1.0);\n" +
"    float cy = clamp((ay - 0.112) / 0.016, -1.0, 1.0) * sign(q.y);\n" +
"    float3 wn = posts < caps ? normalize(float3(px * sign(q.x), 0.0, 0.8)) : normalize(float3(0.0, cy, 0.8));\n" +
"    float3 wood = float3(0.55, 0.38, 0.2) * (0.45 + 0.8 * max(dot(wn, Lm), 0.0));\n" +
"    wood += float3(0.9, 0.85, 0.7) * pow(max(dot(wn, normalize(Lm + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * 0.4;\n" +
"    c = mix(c, float3(0.04, 0.04, 0.06), fillp(min(caps, posts) - 0.002, 1.5) * 0.8);\n" +
"    c = mix(c, wood, fillp(min(caps, posts), 1.5));\n" +
"    // Low mist in front, drifting, so the bottom stays soft.\n" +
"    c = mix(c, float3(0.36, 0.4, 0.48), smoothstep(H * 0.85, H, uv.y) * fbm(float2(uv.x * 4.0 - t / 40.0, uv.y * 8.0)) * 0.5);\n" +
"    // The little reaper floats across once a loop, high under the moon, rimmed by its light.\n" +
"    float s = fract(t / 120.0 + 0.35);\n" +
"    float2 ro = float2(-0.15 + s * 4.0, 0.36 + 0.015 * sin(t * TAU / 4.0));\n" +
"    float2 r = uv - ro;\n" +
"    if (abs(r.x) > 0.1 || abs(r.y) > 0.08) return c;\n" +
"    float hood = sdCircle(r - float2(0.012, 0.0), 0.022);\n" +
"    float wv = 0.006 * sin(r.x * 120.0 - t * TAU) * clamp(-r.x * 30.0, 0.0, 1.0);\n" +
"    float tail = max(abs(r.y - wv) - (0.02 + 0.3 * r.x), max(r.x - 0.012, -r.x - 0.06));\n" +
"    float rp = smin(hood, tail, 0.008);\n" +
"    float sc = sdSeg(r, float2(-0.02, 0.02), float2(0.03, -0.035)) - 0.002;\n" +
"    float bl = max(max(sdCircle(r - float2(0.015, -0.035), 0.025), -sdCircle(r - float2(0.012, -0.027), 0.024)), r.y + 0.03);\n" +
"    float2 hn = (r - float2(0.012, 0.0)) / 0.024;\n" +
"    float lit = clamp(0.5 + 0.5 * dot(hn, normalize(mo - ro)), 0.0, 1.0);\n" +
"    c = mix(c, mix(float3(0.06, 0.06, 0.09), float3(0.2, 0.2, 0.28), lit), fillp(min(rp, sc), 1.2));\n" +
"    c = mix(c, float3(0.55, 0.6, 0.72), fillp(abs(rp + 0.002) - 0.0015, 1.0) * lit * 0.7);\n" +
"    c = mix(c, float3(0.75, 0.78, 0.84), fillp(bl, 1.2));\n" +
"    c = mix(c, float3(0.9), fillp(min(sdCircle(r - float2(0.024, -0.006), 0.0035), sdCircle(r - float2(0.024, 0.006), 0.0035)), 1.0));\n" +
"    return c;\n" +
"}\n";

}

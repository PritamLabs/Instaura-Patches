/* Derived from InstaEclipse v1.0.0, GPL-3.0-only; see cosmetics-upstream licenses. */
package app.hushgram.extension.instagram.cosmetics;

import androidx.annotation.Nullable;

/** Character rings and chat scenes, see {@link SceneShaders}. */
final class ScenesB {

    private ScenesB() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 9: return FISH_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 9: return FISH_CHAT;
            default: return null;
        }
    }

    // Fish: the ring is a strip of green-teal koi pond seen from above, sunlight dancing in it; three
    // koi glide round in a loose line, tails swaying: a kohaku (white with red patches), a tancho
    // (white with a red crown) and a black-and-gold one.
    static final String FISH_RING = "float4 koiOne(float4 c, float2 q, float w, float kind) {\n" +
"    // q: x forward, y across (top view), strokes. w: body sway.\n" +
"    q.y -= w * (0.35 - q.x) * (0.35 - q.x) * 0.35;\n" +
"    float head = sdEllipse(q - float2(0.32, 0.0), float2(0.5, 0.29));\n" +
"    float body = sdEllipse(q - float2(-0.3, 0.0), float2(0.66, 0.21));\n" +
"    float b = smin(head, body, 0.2);\n" +
"    float2 tq = q - float2(-0.95, 0.0);\n" +
"    tq.y -= w * 0.15;\n" +
"    float tail = sdEllipse(tq - float2(-0.06, 0.0), float2(0.2, 0.3));\n" +
"    float2 fq = float2(q.x - 0.18, abs(q.y) - 0.3);\n" +
"    float fins = sdEllipse(rot(fq, -0.5), float2(0.2, 0.09));\n" +
"    float d = min(min(b, tail), fins);\n" +
"    c = over(c, float3(0.0, 0.05, 0.06), fill(sdEllipse(q - float2(-0.15, -0.22), float2(0.95, 0.3)) - 0.12) * 0.32);   // shadow on the pond floor\n" +
"    c = over(c, float3(0.04, 0.1, 0.1), fill(d - 0.12) * 0.85);\n" +
"    c = over(c, float3(0.97, 0.96, 0.92), fill(min(tail, fins)) * 0.85);\n" +
"    float3 base = kind > 1.5 ? float3(0.98, 0.74, 0.22) : float3(0.98, 0.97, 0.93);\n" +
"    c = over(c, base, fill(b));\n" +
"    // Patches.\n" +
"    float pat = sin(q.x * 5.5 + 1.0 + kind) + 0.6 * sin(q.y * 6.0 + q.x * 2.0) - 0.15;\n" +
"    float3 pc = kind > 1.5 ? float3(0.08, 0.07, 0.07) : float3(0.9, 0.26, 0.12);\n" +
"    float pm = kind > 0.5 && kind < 1.5 ? fill(sdCircle(q - float2(0.38, 0.0), 0.2)) : smoothstep(0.0, 0.25, pat) * fill(b + 0.06);\n" +
"    c = over(c, pc, pm);\n" +
"    // Eyes on the sides of the head.\n" +
"    c = over(c, float3(0.06), fill(sdCircle(float2(q.x - 0.6, abs(q.y) - 0.17), 0.06)));\n" +
"    // 3D: the body is lit as a rounded back with a wet highlight along the spine.\n" +
"    float2 e = (q - float2(0.0, 0.0)) / float2(1.0, 0.3);\n" +
"    float nz = sqrt(max(1.0 - dot(e, e), 0.0));\n" +
"    float dl = max(dot(normalize(float3(e.x * 0.6, e.y, nz)), normalize(float3(0.35, 0.45, 0.82))), 0.0);\n" +
"    float m = fill(b);\n" +
"    c.rgb = mix(c.rgb, c.rgb * (0.55 + 0.6 * dl), m);\n" +
"    c.rgb += float3(1.0) * pow(dl, 18.0) * 0.55 * m;\n" +
"    return c;\n" +
"}\n" +
"float4 ring(float2 p) {\n" +
"    float v = rv(p), a = turns(p);\n" +
"    float4 c = float4(0.0);\n" +
"    float b = band(p);\n" +
"    c = over(c, float3(0.03, 0.12, 0.12), fill(abs(v) - 0.62) * 0.9);\n" +
"    float3 water = mix(float3(0.07, 0.27, 0.28), float3(0.16, 0.44, 0.4), clamp(0.5 - v, 0.0, 1.0));\n" +
"    float k1 = fit(1.6), k2 = fit(2.6);\n" +
"    float cs = sin((a * k1 + uT / 6.0) * TAU + v * 2.5) * sin((a * k2 - uT / 4.0) * TAU - v * 1.5);\n" +
"    water += smoothstep(0.35, 0.9, cs) * float3(0.14, 0.18, 0.12);\n" +
"    c = over(c, water, b);\n" +
"    // Three koi, one lap every 12 s.\n" +
"    float sp = 3.1 / ringLen();\n" +
"    for (int i = 0; i < 3; i++) {\n" +
"        float fi = float(i);\n" +
"        float pos = uT / 12.0 - fi * sp;\n" +
"        float2 q = at(p, pos);\n" +
"        q.y = -q.y;\n" +
"        float sc = fi == 0.0 ? 1.4 : 1.25;\n" +
"        q = (q - float2(0.0, 0.1 * sin(uT * TAU / 3.0 + fi * 2.0))) / sc;\n" +
"        float w = 0.5 * sin(uT * TAU + fi * 1.7);\n" +
"        c = koiOne(c, q, w, fi);\n" +
"    }\n" +
"    return c;\n" +
"}\n";

    // Fish: a calm koi pond from above. Dappled light moves slowly over green water, lily pads float
    // in two corners and three koi glide slowly round the edges, their shadows on the pond floor.
    static final String FISH_CHAT = "float3 koiTop(float3 c, float2 q, float w, float kind, float2 Lq) {\n" +
"    // q: x forward, y across, about 2 units long. Lq: the key light in this frame.\n" +
"    q.y -= w * (0.35 - q.x) * (0.35 - q.x) * 0.3;\n" +
"    float b = smin(sdEllipse(q - float2(0.32, 0.0), float2(0.5, 0.29)), sdEllipse(q - float2(-0.3, 0.0), float2(0.66, 0.21)), 0.2);\n" +
"    float tail = sdEllipse(q - float2(-1.07, w * 0.2), float2(0.22, 0.3));\n" +
"    float fins = sdEllipse(rot(float2(q.x - 0.18, abs(q.y) - 0.3), -0.5), float2(0.2, 0.09));\n" +
"    float s = 0.06;\n" +
"    c = mix(c, c * 0.55, fillp((min(b, min(tail, fins)) - 0.05) * s, 1.5) * 0.7);\n" +
"    c = mix(c, float3(0.92, 0.93, 0.88), fillp(min(tail, fins) * s, 1.5) * 0.55);\n" +
"    float3 base = kind > 1.5 ? float3(0.95, 0.72, 0.25) : float3(0.97, 0.96, 0.92);\n" +
"    float pat = sin(q.x * 4.2 + 1.0 + kind) + 0.6 * sin(q.y * 6.0 + q.x * 2.0) - 0.15;\n" +
"    float3 pc = kind > 1.5 ? float3(0.1, 0.09, 0.08) : float3(0.9, 0.27, 0.12);\n" +
"    float pm = kind > 0.5 && kind < 1.5 ? fillp(sdCircle(q - float2(0.38, 0.0), 0.2) * s, 1.5) : smoothstep(0.0, 0.25, pat) * fillp((b + 0.06) * s, 1.5);\n" +
"    base = mix(base, pc, pm);\n" +
"    // the body lit as a rounded back: key light, a wet highlight along the spine, rim light\n" +
"    float2 e = q / float2(1.0, 0.3);\n" +
"    float3 n = normalize(float3(e.x * 0.5, e.y, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.1));\n" +
"    float3 L = normalize(float3(Lq, 0.8));\n" +
"    float dif = max(dot(n, L), 0.0);\n" +
"    float3 col = base * (0.45 + 0.7 * dif);\n" +
"    col += float3(1.0) * pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 24.0) * 0.5;\n" +
"    col += float3(0.7, 0.95, 0.9) * pow(1.0 - n.z, 2.0) * 0.2;\n" +
"    c = mix(c, col, fillp(b * s, 1.5));\n" +
"    c = mix(c, float3(0.06), fillp(sdCircle(float2(q.x - 0.62, abs(q.y) - 0.16), 0.05) * s, 1.2));\n" +
"    return c;\n" +
"}\n" +
"float3 scene(float2 uv) {\n" +
"    float H = uH(), t = uT;\n" +
"    float2 Ls = normalize(float2(-0.55, -0.83));\n" +
"    float3 c = mix(float3(0.12, 0.3, 0.3), float3(0.07, 0.2, 0.22), uv.y / H);\n" +
"    // Depth: the pond floor darkens towards the middle; dappled light drifts slowly over it.\n" +
"    c *= 0.85 + 0.15 * smoothstep(0.1, 0.45, abs(uv.x - 0.5) + abs(uv.y / H - 0.5) * 0.4);\n" +
"    float n = fbm(uv * 4.0 + float2(sin(t * TAU / 120.0), cos(t * TAU / 120.0)) * 0.8);\n" +
"    c += smoothstep(0.5, 0.8, n) * float3(0.05, 0.07, 0.05);\n" +
"    float cs = vnoise(uv * 24.0 + float2(sin(t * TAU / 60.0), cos(t * TAU / 60.0)) * 1.5);\n" +
"    c += smoothstep(0.6, 0.7, cs) * smoothstep(0.8, 0.7, cs) * float3(0.035, 0.05, 0.04) * smoothstep(0.15, 0.4, abs(uv.x - 0.5));\n" +
"    // Koi gliding round the edges, each on its own slow loop, shadow first.\n" +
"    for (int i = 0; i < 3; i++) {\n" +
"        float fi = float(i);\n" +
"        float per = fi == 0.0 ? 60.0 : (fi == 1.0 ? 40.0 : 120.0);\n" +
"        float dirn = fi == 1.0 ? -1.0 : 1.0;\n" +
"        float th = dirn * t * TAU / per + fi * 2.1;\n" +
"        float2 R = float2(0.34 + 0.04 * fi, H * (0.4 - 0.03 * fi));\n" +
"        float2 o = float2(0.5, H * 0.5) + R * float2(cos(th), sin(th));\n" +
"        float2 dir = normalize(dirn * R * float2(-sin(th), cos(th)));\n" +
"        float2 r = uv - o;\n" +
"        float2 q = float2(dot(r, dir), dot(r, float2(-dir.y, dir.x))) / 0.06;\n" +
"        if (abs(q.x) > 2.6 || abs(q.y) > 2.0) continue;\n" +
"        float2 Lq = float2(dot(Ls, dir), dot(Ls, float2(-dir.y, dir.x)));\n" +
"        float w = 0.6 * sin(t * TAU / 3.0 + fi);\n" +
"        float sh = sdEllipse(q + Lq * 0.6 - float2(-0.3, 0.0), float2(1.25, 0.38)) * 0.06;\n" +
"        c = mix(c, c * 0.6, fillp(sh, 8.0) * 0.7);\n" +
"        c = koiTop(c, q, w, fi, Lq);\n" +
"    }\n" +
"    // Lily pads in two corners, turning very slowly: lifted on the water with a shadow, lit\n" +
"    // across their surface, veins, a bright rim on the lit side.\n" +
"    for (int i = 0; i < 3; i++) {\n" +
"        float fi = float(i);\n" +
"        float2 pc = fi < 1.5 ? float2(0.08 + fi * 0.1, 0.12 + fi * 0.09) : float2(0.9, H - 0.16);\n" +
"        float pr = fi == 1.0 ? 0.055 : 0.08;\n" +
"        float ang = t * TAU / 120.0 * (fi == 1.0 ? -1.0 : 1.0) + fi * 2.0;\n" +
"        float2 r = rot(uv - pc, ang);\n" +
"        float pad = max(sdCircle(r, pr), -max(abs(r.y) - 0.15 * r.x, -r.x));\n" +
"        c = mix(c, c * 0.55, fillp(sdCircle(uv - pc - float2(0.012, 0.016), pr), 7.0) * 0.65);\n" +
"        float2 sl = rot(uv - pc, 0.0) / pr;\n" +
"        float lit = clamp(0.55 + dot(sl, -Ls) * -0.35, 0.0, 1.0);\n" +
"        float3 pcol = mix(float3(0.16, 0.36, 0.16), float3(0.42, 0.66, 0.3), lit);\n" +
"        float vein = abs(fract(atan(r.y, r.x) / TAU * 14.0) - 0.5);\n" +
"        pcol *= 0.92 + 0.08 * smoothstep(0.0, 0.12, vein);\n" +
"        pcol += float3(0.6, 0.8, 0.5) * smoothstep(0.75, 1.0, length(sl)) * clamp(dot(normalize(sl + 0.0001), Ls), 0.0, 1.0) * 0.35;\n" +
"        c = mix(c, float3(0.06, 0.14, 0.08), fillp(pad - 0.002, 1.5));\n" +
"        c = mix(c, pcol, fillp(pad, 1.5));\n" +
"    }\n" +
"    // A pink lotus bud on the corner pad, lit from the top left.\n" +
"    float2 lo = float2(0.17, 0.2);\n" +
"    float2 lq = (uv - lo) / 0.026;\n" +
"    float ld = length(lq) - 1.0;\n" +
"    float3 lcol = mix(float3(1.0, 0.82, 0.88), float3(0.8, 0.38, 0.52), clamp(0.5 - dot(lq, Ls) * 0.5, 0.0, 1.0));\n" +
"    float pet = abs(fract(atan(lq.y, lq.x) / TAU * 6.0) - 0.5);\n" +
"    lcol *= 0.85 + 0.15 * smoothstep(0.05, 0.3, pet);\n" +
"    c = mix(c, c * 0.6, fillp((length(uv - lo - float2(0.008, 0.01)) - 0.026), 6.0) * 0.6);\n" +
"    c = mix(c, lcol, fillp(ld * 0.026, 1.5));\n" +
"    c = mix(c, float3(1.0, 0.92, 0.6), fillp((length(lq) - 0.25) * 0.026, 1.5));\n" +
"    return c;\n" +
"}\n";

}

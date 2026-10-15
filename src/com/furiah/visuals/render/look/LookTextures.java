/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.render.look;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.render.PlayerModel;
import com.furiah.visuals.render.SkinSampler;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.look.BodyLook;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.ResourceLocation;

public final class LookTextures {
    private static int S = 8;
    private static final int MAX_KEPT = 24;
    public static final int SKIN_WIDE = 0;
    public static final int SKIN_SLIM = 1;
    public static final int ARMOR_1 = 2;
    public static final int ARMOR_2 = 3;
    public static final int CAPE = 4;
    public static final int P_KIND = 0;
    public static final int P_INK_LEVELS = 1;
    public static final int P_GRAIN = 2;
    public static final int P_PALETTE = 3;
    public static final int P_CELL = 4;
    public static final int P_GLASS1 = 5;
    public static final int P_GLASS2 = 6;
    public static final int P_GLASS3 = 7;
    public static final int P_LEAD = 8;
    public static final int P_OPACITY = 9;
    public static final int P_EMBERS = 10;
    public static final int P_COUNT = 11;
    public static final int FROM_SKIN = 0;
    public static final int CATHEDRAL = 1;
    public static final int TINTED = 2;
    public static final int[] CATHEDRAL_SET = new int[]{-4184513, -13935399, -14705042, -868018};
    private static final Map<Key, Entry> CACHE = new LinkedHashMap<Key, Entry>(32, 0.75f, true);
    private static final List<Integer> TO_DELETE = new ArrayList<Integer>();
    private static final int[] PROBE = new int[11];
    private static ExecutorService worker;
    private static boolean uploadedThisFrame;
    private static int hatchTexture;
    private static long frameSeen;
    private static final int INK_R = 28;
    private static final int INK_G = 28;
    private static final int INK_B = 31;
    private static final int PAPER_R = 236;
    private static final int PAPER_G = 229;
    private static final int PAPER_B = 212;

    static int scaleFor(int w, int h) {
        return Math.max(2, Math.min(8, 512 / Math.max(w, h)));
    }

    private LookTextures() {
    }

    public static int get(ResourceLocation source, BodyLook look, int[] params) {
        if (source == null || !look.derived()) {
            return -1;
        }
        long frame = FxFrame.currentFrame();
        if (frame != frameSeen) {
            frameSeen = frame;
            LookTextures.frame();
        }
        System.arraycopy(params, 0, PROBE, 0, 11);
        Key probe = new Key(source, look, PROBE);
        Entry e = CACHE.get(probe);
        if (e == null && (e = LookTextures.start(new Key(source, look, (int[])PROBE.clone()))) == null) {
            return -1;
        }
        if (e.texture < 0 && e.levels != null && !uploadedThisFrame) {
            uploadedThisFrame = true;
            e.texture = Textures.uploadChain(e.levels, e.width, e.height, false);
            e.levels = null;
        }
        return e.texture;
    }

    public static int hatch() {
        if (hatchTexture == 0) {
            int size = 128;
            int[] px = new int[size * size];
            for (int y = 0; y < size; ++y) {
                for (int x = 0; x < size; ++x) {
                    float d = (float)(x + y) % 16.0f;
                    float dist = Math.min(d, 16.0f - d);
                    float line = LookTextures.clamp01(1.6f - dist) * (0.75f + 0.25f * LookTextures.hash(x, y, 79));
                    px[y * size + x] = Math.round(255.0f * line) << 24 | 0xFFFFFF;
                }
            }
            hatchTexture = Textures.uploadImage(px, size, size, true, true);
        }
        return hatchTexture;
    }

    public static void frame() {
        uploadedThisFrame = false;
        for (int id : TO_DELETE) {
            TextureUtil.func_147942_a((int)id);
        }
        TO_DELETE.clear();
    }

    private static Entry start(final Key key) {
        SkinSampler.Image img = SkinSampler.image(key.source);
        final Entry e = new Entry();
        CACHE.put(key, e);
        LookTextures.trim();
        if (img == null) {
            e.failed = true;
            return null;
        }
        final int w = img.width;
        final int h = img.height;
        final int scale = LookTextures.scaleFor(w, h);
        e.width = w * scale;
        e.height = h * scale;
        final int[] src = img.pixels();
        LookTextures.worker().execute(new Runnable(){

            @Override
            public void run() {
                try {
                    int[] out = LookTextures.paint(key.look, key.params, src, w, h);
                    e.levels = Textures.mipChain(out, w * scale, h * scale);
                }
                catch (OutOfMemoryError | RuntimeException ex) {
                    e.failed = true;
                    FuriahsVisuals.LOG.warn("A body look's texture could not be made ({})", new Object[]{key.look, ex});
                }
            }
        });
        return e;
    }

    private static void trim() {
        Iterator<Map.Entry<Key, Entry>> it = CACHE.entrySet().iterator();
        while (CACHE.size() > 24 && it.hasNext()) {
            Entry old = it.next().getValue();
            if (old.texture >= 0) {
                TO_DELETE.add(old.texture);
            }
            it.remove();
        }
    }

    private static ExecutorService worker() {
        if (worker == null) {
            worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "Furiah's Visuals body looks");
                    t.setDaemon(true);
                    t.setPriority(2);
                    return t;
                }
            });
        }
        return worker;
    }

    public static int[] paintForTest(ResourceLocation source, BodyLook look, int[] params, int[] size) {
        SkinSampler.Image img = SkinSampler.image(source);
        if (img == null) {
            return null;
        }
        int[] out = LookTextures.paint(look, params, img.pixels(), img.width, img.height);
        size[0] = img.width * LookTextures.scaleFor(img.width, img.height);
        size[1] = img.height * LookTextures.scaleFor(img.width, img.height);
        return out;
    }

    public static String stateForTest() {
        int made = 0;
        int waiting = 0;
        int failed = 0;
        for (Entry e : CACHE.values()) {
            if (e.failed) {
                ++failed;
                continue;
            }
            if (e.texture >= 0) {
                ++made;
                continue;
            }
            ++waiting;
        }
        return made + " made, " + waiting + " being made, " + failed + " failed";
    }

    static int[] paint(BodyLook look, int[] p, int[] src, int w, int h) {
        S = LookTextures.scaleFor(w, h);
        Faces faces = new Faces(p[0], w, h);
        switch (look) {
            case INK: {
                return LookTextures.ink(src, w, h, faces, Math.max(2, Math.min(5, p[1])), p[2] != 0);
            }
            case SKETCH: {
                return LookTextures.sketch(src, w, h, faces);
            }
            case GLASS: {
                return LookTextures.glass(src, w, h, faces, p);
            }
            case PAPER: {
                return LookTextures.paper(src, w, h, (p[2] & 1) != 0, (p[2] & 2) != 0);
            }
            case SHADOW: {
                return p[10] != 0 ? LookTextures.embers(src, w, h, faces) : LookTextures.shadow(src, w, h);
            }
            case TOON: {
                return LookTextures.toon(src, w, h);
            }
        }
        return LookTextures.upscale(src, w, h);
    }

    private static int[] upscale(int[] src, int w, int h) {
        int ow = w * S;
        int oh = h * S;
        int[] out = new int[ow * oh];
        for (int y = 0; y < oh; ++y) {
            for (int x = 0; x < ow; ++x) {
                out[y * ow + x] = src[y / S * w + x / S];
            }
        }
        return out;
    }

    private static int[] ink(int[] src, int w, int h, Faces faces, int levels, boolean grain) {
        int ow = w * S;
        int oh = h * S;
        int[] out = new int[ow * oh];
        int[] level = new int[w * h];
        for (int i = 0; i < w * h; ++i) {
            float l = LookTextures.clamp01((LookTextures.luma(src[i]) - 0.07f) / 0.86f);
            level[i] = Math.min(levels - 1, (int)(l * (float)levels));
        }
        for (int y = 0; y < oh; ++y) {
            int sy = y / S;
            for (int x = 0; x < ow; ++x) {
                int sx = x / S;
                int c = src[sy * w + sx];
                int a = c >>> 24;
                if (a < 26) continue;
                int lv = level[sy * w + sx];
                float t = (float)Math.pow((float)lv / (float)(levels - 1), 0.9);
                float pool = (LookTextures.noise((float)x * 0.045f, (float)y * 0.045f, 11) - 0.5f) * 0.07f;
                float k = LookTextures.clamp01(t + pool * (1.0f - t) * 2.0f);
                float r = LookTextures.lerp(28.0f, 236.0f, k);
                float g = LookTextures.lerp(28.0f, 229.0f, k);
                float b = LookTextures.lerp(31.0f, 212.0f, k);
                float edge = LookTextures.edgeToDarker(level, w, h, faces, sx, sy, x, y, lv);
                if (edge > 0.0f) {
                    float d = edge * (0.55f + 0.25f * LookTextures.noise((float)x * 0.3f, (float)y * 0.3f, 5));
                    r = LookTextures.lerp(r, 28.0f, d);
                    g = LookTextures.lerp(g, 28.0f, d);
                    b = LookTextures.lerp(b, 31.0f, d);
                }
                if (grain) {
                    float n = (LookTextures.hash(x, y, 3) - 0.5f) * 10.0f + (LookTextures.noise((float)x * 0.5f, (float)y * 0.12f, 9) - 0.5f) * 9.0f;
                    r += n;
                    g += n;
                    b += n * 0.9f;
                }
                out[y * ow + x] = LookTextures.argb(a, r, g, b);
            }
        }
        return out;
    }

    private static float edgeToDarker(int[] level, int w, int h, Faces faces, int sx, int sy, int x, int y, int lv) {
        float fx = ((float)(x % S) + 0.5f) / (float)S;
        float fy = ((float)(y % S) + 0.5f) / (float)S;
        float best = 0.0f;
        float width = 1.7f / (float)S;
        if (sx > 0 && faces.same(sx, sy, sx - 1, sy) && level[sy * w + sx - 1] < lv) {
            best = Math.max(best, 1.0f - fx / width);
        }
        if (sx + 1 < w && faces.same(sx, sy, sx + 1, sy) && level[sy * w + sx + 1] < lv) {
            best = Math.max(best, 1.0f - (1.0f - fx) / width);
        }
        if (sy > 0 && faces.same(sx, sy, sx, sy - 1) && level[(sy - 1) * w + sx] < lv) {
            best = Math.max(best, 1.0f - fy / width);
        }
        if (sy + 1 < h && faces.same(sx, sy, sx, sy + 1) && level[(sy + 1) * w + sx] < lv) {
            best = Math.max(best, 1.0f - (1.0f - fy) / width);
        }
        return LookTextures.clamp01(best);
    }

    private static int[] sketch(int[] src, int w, int h, Faces faces) {
        int ow = w * S;
        int oh = h * S;
        int[] out = new int[ow * oh];
        float[] l = new float[w * h];
        for (int i = 0; i < w * h; ++i) {
            l[i] = LookTextures.luma(src[i]);
        }
        for (int y = 0; y < oh; ++y) {
            int sy = y / S;
            for (int x = 0; x < ow; ++x) {
                float d;
                int sx = x / S;
                int c = src[sy * w + sx];
                int a = c >>> 24;
                if (a < 26) continue;
                float dark = LookTextures.clamp01((0.78f - l[sy * w + sx]) / 0.7f);
                float lines = 0.0f;
                float jitter = (LookTextures.noise((float)x * 0.08f, (float)y * 0.08f, 21) - 0.5f) * 1.6f;
                if (dark > 0.12f) {
                    d = LookTextures.mod((float)(x + y) + jitter, 5.5f);
                    lines = Math.max(lines, LookTextures.smoothLine(d, 0.55f + 0.9f * dark));
                }
                if (dark > 0.55f) {
                    d = LookTextures.mod((float)(x - y) + jitter + 300.0f, 5.5f);
                    lines = Math.max(lines, LookTextures.smoothLine(d, 0.4f + 0.8f * (dark - 0.55f) * 2.0f));
                }
                float contour = LookTextures.contour(l, w, h, faces, sx, sy, x, y);
                lines = Math.max(lines, contour);
                float tooth = (LookTextures.hash(x, y, 7) - 0.5f) * 0.25f;
                float k = LookTextures.clamp01(lines * (0.82f + tooth));
                float r = LookTextures.lerp(244.0f, 66.0f, k);
                float g = LookTextures.lerp(241.0f, 66.0f, k);
                float b = LookTextures.lerp(234.0f, 72.0f, k);
                out[y * ow + x] = LookTextures.argb(a, r, g, b);
            }
        }
        return out;
    }

    private static float contour(float[] l, int w, int h, Faces faces, int sx, int sy, int x, int y) {
        float fx = ((float)(x % S) + 0.5f) / (float)S;
        float fy = ((float)(y % S) + 0.5f) / (float)S;
        float width = 1.3f / (float)S;
        float best = 0.0f;
        float own = l[sy * w + sx];
        if (sx > 0 && faces.same(sx, sy, sx - 1, sy) && Math.abs(l[sy * w + sx - 1] - own) > 0.22f) {
            best = Math.max(best, 1.0f - fx / width);
        }
        if (sy > 0 && faces.same(sx, sy, sx, sy - 1) && Math.abs(l[(sy - 1) * w + sx] - own) > 0.22f) {
            best = Math.max(best, 1.0f - fy / width);
        }
        return LookTextures.clamp01(best) * 0.85f;
    }

    private static int[] glass(int[] src, int w, int h, Faces faces, int[] p) {
        int ow = w * S;
        int oh = h * S;
        int[] out = new int[ow * oh];
        float cell = 3.4f * Math.max(0.5f, Math.min(1.5f, (float)p[4] / 100.0f));
        int palette = p[3];
        int lead = p[8] != 0 ? p[8] : -15066594;
        int glassAlpha = Math.round(255.0f * LookTextures.clamp01(p[9] <= 0 ? 0.75f : (float)p[9] / 100.0f));
        float[] nearest = new float[4];
        for (int y = 0; y < oh; ++y) {
            int sy = y / S;
            for (int x = 0; x < ow; ++x) {
                float lum;
                int sx = x / S;
                int c = src[sy * w + sx];
                if (c >>> 24 < 26) continue;
                float px = ((float)x + 0.5f) / (float)S;
                float py = ((float)y + 0.5f) / (float)S;
                LookTextures.voronoi(px / cell, py / cell, 31, nearest);
                float border = (nearest[1] - nearest[0]) * cell;
                float faceEdge = faces.edgeDistance(px, py);
                float leadW = 0.36f;
                if (border < leadW || faceEdge < leadW * 0.8f) {
                    float rough = (LookTextures.hash(x, y, 13) - 0.5f) * 12.0f;
                    out[y * ow + x] = LookTextures.argb(255, (float)(lead >> 16 & 0xFF) + rough, (float)(lead >> 8 & 0xFF) + rough, (float)(lead & 0xFF) + rough);
                    continue;
                }
                float cx = nearest[2] * cell;
                float cy = nearest[3] * cell;
                int seedColor = faces.sampleInFace(src, w, h, sx, sy, cx, cy);
                int col = palette == 1 ? LookTextures.nearestHue(seedColor, CATHEDRAL_SET) : (palette == 2 ? ((lum = LookTextures.luma(seedColor)) < 0.33f ? p[5] : (lum < 0.62f ? p[6] : p[7])) : LookTextures.glassy(seedColor));
                float mid = LookTextures.clamp01(1.0f - nearest[0] * 1.4f);
                float streak = (LookTextures.noise(px * 2.2f + py * 0.7f, py * 0.4f, 17) - 0.5f) * 0.12f;
                float k = 0.82f + 0.24f * mid + streak;
                out[y * ow + x] = LookTextures.argb(glassAlpha, (float)(col >> 16 & 0xFF) * k, (float)(col >> 8 & 0xFF) * k, (float)(col & 0xFF) * k);
            }
        }
        return out;
    }

    private static int glassy(int c) {
        float[] hsv = LookTextures.hsv(c);
        hsv[1] = Math.min(1.0f, hsv[1] * 1.25f + 0.12f);
        hsv[2] = 0.5f + 0.5f * hsv[2];
        return LookTextures.rgb(hsv[0], hsv[1], hsv[2]);
    }

    private static int nearestHue(int c, int[] set) {
        float[] hsv = LookTextures.hsv(c);
        if (hsv[1] < 0.18f) {
            return hsv[2] < 0.35f ? set[1] : (hsv[2] < 0.6f ? set[2] : set[3]);
        }
        int best = set[0];
        float bestD = 9.0f;
        for (int s : set) {
            float d = Math.abs(hsv[0] - LookTextures.hsv(s)[0]);
            if (!((d = Math.min(d, 1.0f - d)) < bestD)) continue;
            bestD = d;
            best = s;
        }
        return best;
    }

    private static int[] paper(int[] src, int w, int h, boolean fibers, boolean plain) {
        int ow = w * S;
        int oh = h * S;
        int[] out = new int[ow * oh];
        for (int y = 0; y < oh; ++y) {
            for (int x = 0; x < ow; ++x) {
                int c = src[y / S * w + x / S];
                int a = c >>> 24;
                if (a < 26) continue;
                float r = c >> 16 & 0xFF;
                float g = c >> 8 & 0xFF;
                float b = c & 0xFF;
                float l = 0.299f * r + 0.587f * g + 0.114f * b;
                if (plain) {
                    g = b = 128.0f + 127.0f * (float)Math.pow(l / 255.0f, 0.8);
                    r = b;
                } else {
                    r = LookTextures.lerp(LookTextures.lerp(r, l, 0.25f), 238.0f, 0.16f);
                    g = LookTextures.lerp(LookTextures.lerp(g, l, 0.25f), 233.0f, 0.16f);
                    b = LookTextures.lerp(LookTextures.lerp(b, l, 0.25f), 222.0f, 0.16f);
                }
                if (fibers) {
                    float n = (LookTextures.noise((float)x * 0.9f, (float)y * 0.11f, 41) - 0.5f) * 10.0f + (LookTextures.noise((float)x * 0.13f, (float)y * 0.85f, 43) - 0.5f) * 8.0f + (LookTextures.hash(x, y, 47) - 0.5f) * 6.0f;
                    r += n;
                    g += n;
                    b += n;
                }
                out[y * ow + x] = LookTextures.argb(a, r, g, b);
            }
        }
        return out;
    }

    private static int[] shadow(int[] src, int w, int h) {
        int ow = w * S;
        int oh = h * S;
        int[] out = new int[ow * oh];
        for (int y = 0; y < oh; ++y) {
            for (int x = 0; x < ow; ++x) {
                int c = src[y / S * w + x / S];
                int a = c >>> 24;
                if (a < 26) continue;
                float l = LookTextures.luma(c) * 0.75f + (LookTextures.noise((float)x * 0.07f, (float)y * 0.07f, 51) - 0.5f) * 0.18f;
                float k = LookTextures.clamp01(l);
                out[y * ow + x] = LookTextures.argb(a, LookTextures.lerp(16.0f, 54.0f, k), LookTextures.lerp(12.0f, 40.0f, k), LookTextures.lerp(17.0f, 44.0f, k));
            }
        }
        return out;
    }

    private static int[] embers(int[] src, int w, int h, Faces faces) {
        int ow = w * S;
        int oh = h * S;
        int[] out = new int[ow * oh];
        float[] nearest = new float[4];
        float cell = 4.2f;
        for (int y = 0; y < oh; ++y) {
            for (int x = 0; x < ow; ++x) {
                int c = src[y / S * w + x / S];
                if (c >>> 24 < 26) continue;
                float px = ((float)x + 0.5f) / (float)S;
                float py = ((float)y + 0.5f) / (float)S;
                LookTextures.voronoi(px / cell, py / cell, 61, nearest);
                float border = (nearest[1] - nearest[0]) * cell;
                float keep = LookTextures.noise(px * 0.45f, py * 0.45f, 67);
                if (keep < 0.42f || border > 0.3f) continue;
                float k = (1.0f - border / 0.3f) * LookTextures.clamp01((keep - 0.42f) * 4.0f);
                float hot = 0.6f + 0.4f * LookTextures.noise(px * 1.7f, py * 1.7f, 71);
                int a = Math.round(255.0f * LookTextures.clamp01(k * hot));
                out[y * ow + x] = LookTextures.argb(a, 255.0f, 77.0f + 80.0f * k * hot, 46.0f + 40.0f * k);
            }
        }
        return out;
    }

    private static int[] toon(int[] src, int w, int h) {
        int[] flat = new int[w * h];
        for (int i = 0; i < w * h; ++i) {
            int c = src[i];
            float[] hsv = LookTextures.hsv(c);
            float v = hsv[2] < 0.3f ? 0.38f : (hsv[2] < 0.62f ? 0.68f : 0.95f);
            hsv[1] = Math.min(1.0f, hsv[1] * 1.18f);
            flat[i] = c & 0xFF000000 | LookTextures.rgb(hsv[0], hsv[1], v) & 0xFFFFFF;
        }
        return LookTextures.upscale(flat, w, h);
    }

    private static void voronoi(float x, float y, int seed, float[] out) {
        int ix = (int)Math.floor(x);
        int iy = (int)Math.floor(y);
        float d1 = 9.0f;
        float d2 = 9.0f;
        float sx = 0.0f;
        float sy = 0.0f;
        for (int j = -1; j <= 1; ++j) {
            for (int i = -1; i <= 1; ++i) {
                float fy;
                float dy;
                int cx = ix + i;
                int cy = iy + j;
                float fx = (float)cx + 0.15f + 0.7f * LookTextures.hash(cx, cy, seed);
                float dx = fx - x;
                float d = (float)Math.sqrt(dx * dx + (dy = (fy = (float)cy + 0.15f + 0.7f * LookTextures.hash(cx, cy, seed + 1)) - y) * dy);
                if (d < d1) {
                    d2 = d1;
                    d1 = d;
                    sx = fx;
                    sy = fy;
                    continue;
                }
                if (!(d < d2)) continue;
                d2 = d;
            }
        }
        out[0] = d1;
        out[1] = d2;
        out[2] = sx;
        out[3] = sy;
    }

    private static float smoothLine(float d, float width) {
        float dist = Math.min(d, 5.5f - d);
        return LookTextures.clamp01(width * 0.5f + 0.5f - dist);
    }

    private static float mod(float a, float m) {
        float r = a % m;
        return r < 0.0f ? r + m : r;
    }

    static float hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1442695041;
        h = (h ^ h >>> 13) * 1274126177;
        h ^= h >>> 16;
        return (float)(h & 0xFFFFFF) / 1.6777216E7f;
    }

    static float noise(float x, float y, int seed) {
        int ix = (int)Math.floor(x);
        int iy = (int)Math.floor(y);
        float fx = x - (float)ix;
        float fy = y - (float)iy;
        fx = fx * fx * (3.0f - 2.0f * fx);
        fy = fy * fy * (3.0f - 2.0f * fy);
        float a = LookTextures.hash(ix, iy, seed);
        float b = LookTextures.hash(ix + 1, iy, seed);
        float c = LookTextures.hash(ix, iy + 1, seed);
        float d = LookTextures.hash(ix + 1, iy + 1, seed);
        return LookTextures.lerp(LookTextures.lerp(a, b, fx), LookTextures.lerp(c, d, fx), fy);
    }

    static float luma(int c) {
        return (0.299f * (float)(c >> 16 & 0xFF) + 0.587f * (float)(c >> 8 & 0xFF) + 0.114f * (float)(c & 0xFF)) / 255.0f;
    }

    private static float[] hsv(int c) {
        float r = (float)(c >> 16 & 0xFF) / 255.0f;
        float g = (float)(c >> 8 & 0xFF) / 255.0f;
        float b = (float)(c & 0xFF) / 255.0f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float d = max - min;
        float hue = 0.0f;
        if (d > 1.0E-5f && (hue = max == r ? (g - b) / d / 6.0f : (max == g ? ((b - r) / d + 2.0f) / 6.0f : ((r - g) / d + 4.0f) / 6.0f)) < 0.0f) {
            hue += 1.0f;
        }
        return new float[]{hue, max <= 1.0E-5f ? 0.0f : d / max, max};
    }

    private static int rgb(float hue, float s, float v) {
        float b;
        float g;
        float r;
        int i = (int)Math.floor(hue * 6.0f);
        float f = hue * 6.0f - (float)i;
        float p = v * (1.0f - s);
        float q = v * (1.0f - f * s);
        float t = v * (1.0f - (1.0f - f) * s);
        switch ((i % 6 + 6) % 6) {
            case 0: {
                r = v;
                g = t;
                b = p;
                break;
            }
            case 1: {
                r = q;
                g = v;
                b = p;
                break;
            }
            case 2: {
                r = p;
                g = v;
                b = t;
                break;
            }
            case 3: {
                r = p;
                g = q;
                b = v;
                break;
            }
            case 4: {
                r = t;
                g = p;
                b = v;
                break;
            }
            default: {
                r = v;
                g = p;
                b = q;
            }
        }
        return 0xFF000000 | Math.round(r * 255.0f) << 16 | Math.round(g * 255.0f) << 8 | Math.round(b * 255.0f);
    }

    private static int argb(int a, float r, float g, float b) {
        return Math.max(0, Math.min(255, a)) << 24 | LookTextures.clamp255(r) << 16 | LookTextures.clamp255(g) << 8 | LookTextures.clamp255(b);
    }

    private static int clamp255(float v) {
        return v <= 0.0f ? 0 : (v >= 255.0f ? 255 : Math.round(v));
    }

    private static float clamp01(float v) {
        return v < 0.0f ? 0.0f : (v > 1.0f ? 1.0f : v);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    static {
        frameSeen = -1L;
    }

    static final class Faces {
        final int[] owner;
        final List<float[]> rects = new ArrayList<float[]>();
        final int w;
        final int h;

        Faces(int kind, int w, int h) {
            int part;
            this.w = w;
            this.h = h;
            this.owner = new int[w * h];
            Arrays.fill(this.owner, -1);
            float sx = (float)w / 64.0f;
            float sy = (float)h / (kind == 2 || kind == 3 || kind == 4 || h == 32 ? 32.0f : 64.0f);
            float[] uv = new float[4];
            ArrayList<PlayerModel.Box> boxes = new ArrayList<PlayerModel.Box>();
            if (kind == 4) {
                boxes.add(PlayerModel.CAPE);
            } else if (kind == 2 || kind == 3) {
                for (part = 0; part < 6; ++part) {
                    boxes.add(PlayerModel.armor(part, kind == 3));
                }
                boxes.add(PlayerModel.HELMET_OVERLAY);
            } else {
                for (part = 0; part < 6; ++part) {
                    boxes.add(PlayerModel.base(part, kind == 1));
                    boxes.add(PlayerModel.wear(part, kind == 1));
                }
            }
            for (PlayerModel.Box b : boxes) {
                for (int f = 0; f < 6; ++f) {
                    PlayerModel.faceUV(b, f, uv);
                    float u1 = Math.min(uv[0], uv[2]) * sx;
                    float u2 = Math.max(uv[0], uv[2]) * sx;
                    float v1 = Math.min(uv[1], uv[3]) * sy;
                    float v2 = Math.max(uv[1], uv[3]) * sy;
                    if (u2 - u1 < 0.5f || v2 - v1 < 0.5f) continue;
                    int id = this.rects.size();
                    this.rects.add(new float[]{u1, v1, u2, v2});
                    for (int y = (int)Math.floor(v1); (double)y < Math.ceil(v2) && y < h; ++y) {
                        for (int x = (int)Math.floor(u1); (double)x < Math.ceil(u2) && x < w; ++x) {
                            if (x < 0 || y < 0 || this.owner[y * w + x] >= 0) continue;
                            this.owner[y * w + x] = id;
                        }
                    }
                }
            }
        }

        boolean same(int ax, int ay, int bx, int by) {
            return this.owner[ay * this.w + ax] == this.owner[by * this.w + bx];
        }

        float edgeDistance(float px, float py) {
            int x = Math.min(this.w - 1, Math.max(0, (int)px));
            int y = Math.min(this.h - 1, Math.max(0, (int)py));
            int id = this.owner[y * this.w + x];
            if (id < 0) {
                return 99.0f;
            }
            float[] r = this.rects.get(id);
            return Math.min(Math.min(px - r[0], r[2] - px), Math.min(py - r[1], r[3] - py));
        }

        int sampleInFace(int[] src, int w, int h, int sx, int sy, float cx, float cy) {
            int id = this.owner[sy * w + sx];
            int x = (int)cx;
            int y = (int)cy;
            if (id >= 0) {
                float[] r = this.rects.get(id);
                x = (int)Math.max(r[0], Math.min(r[2] - 0.01f, cx));
                y = (int)Math.max(r[1], Math.min(r[3] - 0.01f, cy));
            }
            x = Math.max(0, Math.min(w - 1, x));
            int c = src[(y = Math.max(0, Math.min(h - 1, y))) * w + x];
            return c >>> 24 < 128 ? src[sy * w + sx] : c;
        }
    }

    private static final class Entry {
        volatile int[][] levels;
        volatile boolean failed;
        int width;
        int height;
        int texture = -1;

        private Entry() {
        }
    }

    private static final class Key {
        final ResourceLocation source;
        final BodyLook look;
        final int[] params;
        final int hash;

        Key(ResourceLocation source, BodyLook look, int[] params) {
            this.source = source;
            this.look = look;
            this.params = params;
            this.hash = (source.hashCode() * 31 + look.ordinal()) * 31 + Arrays.hashCode(params);
        }

        public boolean equals(Object o) {
            if (!(o instanceof Key)) {
                return false;
            }
            Key k = (Key)o;
            return k.hash == this.hash && k.look == this.look && k.source.equals((Object)this.source) && Arrays.equals(k.params, this.params);
        }

        public int hashCode() {
            return this.hash;
        }
    }
}


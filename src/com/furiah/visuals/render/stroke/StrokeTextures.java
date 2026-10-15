/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.render.stroke;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.kit.KitTextures;
import com.furiah.visuals.render.Textures;
import java.util.Random;

public final class StrokeTextures {
    public static int BRUSH;
    public static int BRUSH_SOFT;
    public static int PENCIL;
    public static int MARKER;
    public static int CHALK;
    public static int SOFT;
    private static boolean loaded;
    private static final KitTextures.Painted PAINTED;

    private StrokeTextures() {
    }

    public static void warmUp() {
        PAINTED.warm();
    }

    public static void ensureLoaded() {
        Textures.ensureLoaded();
        if (loaded) {
            return;
        }
        loaded = true;
        BRUSH = PAINTED.texture(0);
        BRUSH_SOFT = PAINTED.texture(1);
        PENCIL = PAINTED.texture(2);
        MARKER = PAINTED.texture(3);
        CHALK = PAINTED.texture(4);
        SOFT = PAINTED.texture(5);
    }

    private static KitTextures.Image[] paint() {
        long start = System.nanoTime();
        float[] brush = StrokeTextures.brush(1024, 128);
        float[] soft = StrokeTextures.blur(StrokeTextures.downsample(brush, 1024, 128), 512, 64, 5);
        KitTextures.Image[] images = new KitTextures.Image[]{KitTextures.Image.argb(StrokeTextures.white(brush), 1024, 128, true, false), KitTextures.Image.argb(StrokeTextures.white(soft), 512, 64, true, false), KitTextures.Image.argb(StrokeTextures.white(StrokeTextures.pencil(256, 64)), 256, 64, true, true), KitTextures.Image.argb(StrokeTextures.white(StrokeTextures.marker(256, 64)), 256, 64, true, true), KitTextures.Image.argb(StrokeTextures.white(StrokeTextures.chalk(256, 64)), 256, 64, true, true), KitTextures.Image.argb(StrokeTextures.white(StrokeTextures.soft(64, 64)), 64, 64, true, false)};
        FuriahsVisuals.LOG.info("Generated stroke textures in {} ms", new Object[]{(System.nanoTime() - start) / 1000000L});
        return images;
    }

    private static float[] brush(int w, int h) {
        int i;
        float[] a = new float[w * h];
        int bristles = 110;
        Random r = new Random(6221235L);
        float[] pos = new float[bristles];
        float[] dry = new float[bristles];
        float[] freq = new float[bristles];
        float[] phase = new float[bristles];
        float[] strength = new float[bristles];
        for (i = 0; i < bristles; ++i) {
            pos[i] = 0.06f + 0.88f * ((float)i + r.nextFloat()) / (float)bristles;
            dry[i] = 0.68f + 0.4f * (float)Math.sqrt(r.nextFloat()) - 0.3f * Math.abs(pos[i] - 0.5f);
            freq[i] = 9.0f + 26.0f * r.nextFloat();
            phase[i] = r.nextFloat() * 100.0f;
            strength[i] = 0.55f + 0.45f * r.nextFloat();
        }
        for (int y = 0; y < h; ++y) {
            float v = ((float)y + 0.5f) / (float)h;
            float side = Math.abs(v - 0.5f) * 2.0f;
            float body = (1.0f - StrokeTextures.smooth(0.82f, 0.97f, side)) * (0.82f + 0.18f * StrokeTextures.smooth(0.55f, 0.85f, side));
            for (int x = 0; x < w; ++x) {
                float u = ((float)x + 0.5f) / (float)w;
                a[y * w + x] = (1.0f - StrokeTextures.smooth(0.35f, 0.85f, u)) * body * 0.92f;
            }
        }
        for (i = 0; i < bristles; ++i) {
            int y0 = Math.max(0, (int)Math.floor(pos[i] * (float)h - 3.0f));
            int y1 = Math.min(h - 1, (int)Math.ceil(pos[i] * (float)h + 3.0f));
            for (int y = y0; y <= y1; ++y) {
                float d = (((float)y + 0.5f) / (float)h - pos[i]) * (float)h;
                float line = (float)Math.exp(-d * d / 1.1f) * strength[i];
                if (line < 0.01f) continue;
                for (int x = 0; x < w; ++x) {
                    float u = ((float)x + 0.5f) / (float)w;
                    float left = (dry[i] - u) / 0.18f;
                    float ink = StrokeTextures.smooth(-0.15f, 0.2f, left);
                    if (ink <= 0.0f) continue;
                    float keep = 1.0f;
                    if (left < 1.0f) {
                        float dash = StrokeTextures.valueNoise1(u * freq[i] + phase[i]);
                        float l = Math.max(0.0f, left);
                        keep = StrokeTextures.smooth(0.62f - 0.5f * l, 0.8f - 0.4f * l, dash);
                    }
                    int n = y * w + x;
                    a[n] = a[n] + line * ink * keep;
                }
            }
        }
        for (i = 0; i < a.length; ++i) {
            a[i] = StrokeTextures.clamp01(a[i]);
        }
        return a;
    }

    private static float[] pencil(int w, int h) {
        float[] a = new float[w * h];
        for (int y = 0; y < h; ++y) {
            float v = ((float)y + 0.5f) / (float)h;
            float side = Math.abs(v - 0.5f) * 2.0f;
            float band = 1.0f - StrokeTextures.smooth(0.55f, 1.0f, side);
            for (int x = 0; x < w; ++x) {
                float u = ((float)x + 0.5f) / (float)w;
                float grain = StrokeTextures.tiled(u * 32.0f, v * 10.0f, 32, 10, 3) * 0.6f + StrokeTextures.tiled(u * 96.0f, v * 26.0f, 96, 26, 5) * 0.4f;
                float tooth = StrokeTextures.smooth(0.18f, 0.42f, StrokeTextures.tiled(u * 64.0f, v * 18.0f, 64, 18, 9));
                a[y * w + x] = StrokeTextures.clamp01(band * (0.35f + 0.65f * grain) * (0.45f + 0.55f * tooth) * 1.15f);
            }
        }
        return a;
    }

    private static float[] marker(int w, int h) {
        float[] a = new float[w * h];
        for (int y = 0; y < h; ++y) {
            float v = ((float)y + 0.5f) / (float)h;
            float side = Math.abs(v - 0.5f) * 2.0f;
            float band = 1.0f - StrokeTextures.smooth(0.86f, 0.99f, side);
            float pooled = 0.58f + 0.2f * StrokeTextures.smooth(0.6f, 0.9f, side);
            for (int x = 0; x < w; ++x) {
                float u = ((float)x + 0.5f) / (float)w;
                float streak = StrokeTextures.tiled(u * 2.0f, v * 40.0f, 2, 40, 13);
                a[y * w + x] = StrokeTextures.clamp01(band * (pooled + 0.06f * (streak - 0.5f)));
            }
        }
        return a;
    }

    private static float[] chalk(int w, int h) {
        float[] a = new float[w * h];
        for (int y = 0; y < h; ++y) {
            float v = ((float)y + 0.5f) / (float)h;
            float side = Math.abs(v - 0.5f) * 2.0f;
            for (int x = 0; x < w; ++x) {
                float u = ((float)x + 0.5f) / (float)w;
                float edge = 0.62f + 0.22f * StrokeTextures.tiled(u * 12.0f, v > 0.5f ? 3.7f : 1.3f, 12, 8, 17);
                float body = 1.0f - StrokeTextures.smooth(edge - 0.08f, edge + 0.05f, side);
                float grit = StrokeTextures.tiled(u * 80.0f, v * 22.0f, 80, 22, 21);
                float holes = StrokeTextures.smooth(0.2f, 0.36f, grit);
                float dust = side > edge ? StrokeTextures.smooth(0.86f, 0.93f, StrokeTextures.tiled(u * 120.0f, v * 30.0f, 120, 30, 23)) * 0.5f * (1.0f - side) : 0.0f;
                a[y * w + x] = StrokeTextures.clamp01(body * (0.55f + 0.45f * grit) * holes + dust);
            }
        }
        return a;
    }

    private static float[] soft(int w, int h) {
        float[] a = new float[w * h];
        for (int y = 0; y < h; ++y) {
            float v = Math.abs(((float)y + 0.5f) / (float)h - 0.5f) * 2.0f;
            float s = 1.0f - StrokeTextures.smooth(0.0f, 1.0f, v);
            for (int x = 0; x < w; ++x) {
                a[y * w + x] = s * s;
            }
        }
        return a;
    }

    private static int[] white(float[] alpha) {
        int[] px = new int[alpha.length];
        for (int i = 0; i < alpha.length; ++i) {
            px[i] = Math.round(StrokeTextures.clamp01(alpha[i]) * 255.0f) << 24 | 0xFFFFFF;
        }
        return px;
    }

    private static float[] downsample(float[] a, int w, int h) {
        int nw = w / 2;
        int nh = h / 2;
        float[] o = new float[nw * nh];
        for (int y = 0; y < nh; ++y) {
            for (int x = 0; x < nw; ++x) {
                o[y * nw + x] = (a[2 * y * w + 2 * x] + a[2 * y * w + 2 * x + 1] + a[(2 * y + 1) * w + 2 * x] + a[(2 * y + 1) * w + 2 * x + 1]) * 0.25f;
            }
        }
        return o;
    }

    private static float[] blur(float[] a, int w, int h, int radius) {
        float[] tmp = new float[w * h];
        for (int pass = 0; pass < 3; ++pass) {
            StrokeTextures.box(a, tmp, w, h, radius, true);
            StrokeTextures.box(tmp, a, w, h, radius, false);
        }
        return a;
    }

    private static void box(float[] in, float[] out, int w, int h, int r, boolean horizontal) {
        int lines = horizontal ? h : w;
        int len = horizontal ? w : h;
        float norm = 1.0f / (float)(2 * r + 1);
        for (int line = 0; line < lines; ++line) {
            int i;
            float sum = 0.0f;
            for (i = -r; i <= r; ++i) {
                sum += StrokeTextures.at(in, w, horizontal, line, i, len);
            }
            for (i = 0; i < len; ++i) {
                out[horizontal ? line * w + i : i * w + line] = sum * norm;
                sum += StrokeTextures.at(in, w, horizontal, line, i + r + 1, len) - StrokeTextures.at(in, w, horizontal, line, i - r, len);
            }
        }
    }

    private static float at(float[] a, int w, boolean horizontal, int line, int i, int len) {
        if (i < 0 || i >= len) {
            return 0.0f;
        }
        return horizontal ? a[line * w + i] : a[i * w + line];
    }

    private static float valueNoise1(float x) {
        int i = (int)Math.floor(x);
        float f = x - (float)i;
        f = f * f * (3.0f - 2.0f * f);
        return StrokeTextures.lerp(StrokeTextures.hash(i, 0, 1), StrokeTextures.hash(i + 1, 0, 1), f);
    }

    private static float tiled(float x, float y, int px, int py, int seed) {
        int ix = (int)Math.floor(x);
        int iy = (int)Math.floor(y);
        float fx = x - (float)ix;
        float fy = y - (float)iy;
        fx = fx * fx * (3.0f - 2.0f * fx);
        fy = fy * fy * (3.0f - 2.0f * fy);
        int x0 = Math.floorMod(ix, px);
        int x1 = Math.floorMod(ix + 1, px);
        int y0 = Math.floorMod(iy, py);
        int y1 = Math.floorMod(iy + 1, py);
        return StrokeTextures.lerp(StrokeTextures.lerp(StrokeTextures.hash(x0, y0, seed), StrokeTextures.hash(x1, y0, seed), fx), StrokeTextures.lerp(StrokeTextures.hash(x0, y1, seed), StrokeTextures.hash(x1, y1, seed), fx), fy);
    }

    private static float hash(int x, int y, int seed) {
        int h = x * 668265261 ^ y * 374761393 ^ seed * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        h *= -1028477387;
        h ^= h >>> 16;
        return (float)(h >>> 8) / 1.6777216E7f;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float smooth(float e0, float e1, float x) {
        float t = StrokeTextures.clamp01((x - e0) / (e1 - e0));
        return t * t * (3.0f - 2.0f * t);
    }

    private static float clamp01(float v) {
        return v < 0.0f ? 0.0f : (v > 1.0f ? 1.0f : v);
    }

    static {
        PAINTED = new KitTextures.Painted("stroke textures", StrokeTextures::paint);
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;

public final class Neon {
    public static final float BLOOM_WIDTH = 2.6f;
    public static final float BLOOM_ALPHA = 0.32f;
    public static final float BODY_ALPHA = 0.85f;
    public static final float CORE_WIDTH = 0.3f;
    public static final float CORE_ALPHA = 0.95f;
    private static final int MAX_RIBBONS = 96;
    private static final int[] OFFSET = new int[96];
    private static final int[] COUNT = new int[96];
    private static final boolean[] CLOSED = new boolean[96];
    private static final boolean[] FLAT = new boolean[96];
    private static final float[] W = new float[1024];
    private static final int[] C = new int[1024];
    private static int ribbons;
    private static final double[] GX;
    private static final double[] GZ;

    private Neon() {
    }

    public static int tint(int color) {
        return ColorUtil.lerp(color, color | 0xFFFFFF, 0.5f);
    }

    public static void add(int offset, int n, boolean closed) {
        Neon.add(offset, n, closed, false);
    }

    public static void addFlat(int offset, int n) {
        Neon.add(offset, n, false, true);
    }

    private static void add(int offset, int n, boolean closed, boolean flat) {
        if (n < 2 || ribbons >= 96) {
            return;
        }
        Neon.OFFSET[Neon.ribbons] = offset;
        Neon.COUNT[Neon.ribbons] = n;
        Neon.CLOSED[Neon.ribbons] = closed;
        Neon.FLAT[Neon.ribbons] = flat;
        ++ribbons;
    }

    public static void flush() {
        Neon.flush(1.0f, 1.0f, 1.0f);
    }

    public static void flush(float bloom, float body, float core) {
        int i;
        int r;
        if (ribbons == 0) {
            return;
        }
        for (r = 0; r < ribbons; ++r) {
            for (i = OFFSET[r]; i < OFFSET[r] + COUNT[r]; ++i) {
                Neon.W[i] = Vfx.W[i];
                Neon.C[i] = Vfx.C[i];
            }
        }
        if (bloom > 0.0f) {
            RenderState.additive();
            Neon.layer(2.6f, 0.32f * bloom, false, Textures.LINE_GLOW);
        }
        RenderState.translucent(false);
        if (body > 0.0f) {
            Neon.layer(1.0f, 0.85f * body, false, Textures.LINE_GLOW);
        }
        if (core > 0.0f) {
            Neon.layer(0.3f, 0.95f * core, true, Textures.LINE_CORE);
        }
        RenderState.additive();
        for (r = 0; r < ribbons; ++r) {
            for (i = OFFSET[r]; i < OFFSET[r] + COUNT[r]; ++i) {
                Vfx.W[i] = W[i];
                Vfx.C[i] = C[i];
            }
        }
        ribbons = 0;
    }

    private static void layer(float width, float alpha, boolean tint, int tex) {
        for (int r = 0; r < ribbons; ++r) {
            for (int i = OFFSET[r]; i < OFFSET[r] + COUNT[r]; ++i) {
                Vfx.W[i] = W[i] * width;
                int c = tint ? Neon.tint(C[i]) : C[i];
                Vfx.C[i] = ColorUtil.mulAlpha(c, Math.min(1.0f, alpha));
            }
            if (FLAT[r]) {
                Vfx.flatRibbon(tex, OFFSET[r], COUNT[r]);
                continue;
            }
            Vfx.ribbon(tex, OFFSET[r], COUNT[r], CLOSED[r]);
        }
    }

    public static void line(double x1, double y1, double z1, double x2, double y2, double z2, double width, int c1, int c2) {
        RenderState.additive();
        Vfx.line(Textures.LINE_GLOW, x1, y1, z1, x2, y2, z2, width * (double)2.6f, ColorUtil.mulAlpha(c1, 0.32f), ColorUtil.mulAlpha(c2, 0.32f));
        RenderState.translucent(false);
        Vfx.line(Textures.LINE_GLOW, x1, y1, z1, x2, y2, z2, width, ColorUtil.mulAlpha(c1, 0.85f), ColorUtil.mulAlpha(c2, 0.85f));
        Vfx.line(Textures.LINE_CORE, x1, y1, z1, x2, y2, z2, width * (double)0.3f, ColorUtil.mulAlpha(Neon.tint(c1), 0.95f), ColorUtil.mulAlpha(Neon.tint(c2), 0.95f));
        RenderState.additive();
    }

    public static void ring(FxFrame f, Terrain.HeightField hf, double cx, double cz, double radius, double width, int segments, ColorSetting color, int staticColor, float alpha, float tShift) {
        if (alpha <= 0.003f) {
            return;
        }
        RenderState.additive();
        Ground.ring(f, hf, Textures.LINE_GLOW, cx, cz, radius, width * (double)2.6f, segments, color, staticColor, alpha * 0.32f, tShift);
        RenderState.translucent(false);
        Ground.ring(f, hf, Textures.LINE_GLOW, cx, cz, radius, width, segments, color, staticColor, alpha * 0.85f, tShift);
        Ground.lift = 0.5f;
        Ground.ring(f, hf, Textures.LINE_CORE, cx, cz, radius, width * (double)0.3f, segments, color, staticColor, alpha * 0.95f, tShift);
        Ground.lift = 0.0f;
        RenderState.additive();
    }

    public static void arc(FxFrame f, Terrain.HeightField hf, double cx, double cz, double radius, double width, double a0, double span, int segments, int color, float alpha) {
        if (alpha <= 0.003f) {
            return;
        }
        double w = width * (double)2.6f * 0.5;
        RenderState.additive();
        Ground.band(f, hf, Textures.LINE_GLOW, cx, cz, Math.max(0.0, radius - w), radius + w, a0, span, segments, null, color, alpha * 0.32f, 0.0f);
        RenderState.translucent(false);
        Ground.band(f, hf, Textures.LINE_GLOW, cx, cz, Math.max(0.0, radius - width * 0.5), radius + width * 0.5, a0, span, segments, null, color, alpha * 0.85f, 0.0f);
        double c = width * (double)0.3f * 0.5;
        Ground.band(f, hf, Textures.LINE_CORE, cx, cz, Math.max(0.0, radius - c), radius + c, a0, span, segments, null, Neon.tint(color), alpha * 0.95f, 0.0f);
        RenderState.additive();
    }

    public static void groundLine(FxFrame f, Terrain.HeightField hf, double x1, double z1, double x2, double z2, double width, int c1, int c2, int parts) {
        RenderState.additive();
        Ground.line(f, hf, Textures.LINE_GLOW, x1, z1, x2, z2, width * (double)2.6f, ColorUtil.mulAlpha(c1, 0.32f), ColorUtil.mulAlpha(c2, 0.32f), parts);
        RenderState.translucent(false);
        Ground.line(f, hf, Textures.LINE_GLOW, x1, z1, x2, z2, width, ColorUtil.mulAlpha(c1, 0.85f), ColorUtil.mulAlpha(c2, 0.85f), parts);
        Ground.line(f, hf, Textures.LINE_CORE, x1, z1, x2, z2, width * (double)0.3f, ColorUtil.mulAlpha(Neon.tint(c1), 0.95f), ColorUtil.mulAlpha(Neon.tint(c2), 0.95f), parts);
        RenderState.additive();
    }

    public static void groundRibbon(FxFrame f, Terrain.HeightField hf, int offset, int n) {
        if (n < 2) {
            return;
        }
        for (int i = offset; i < offset + n; ++i) {
            Neon.GX[i] = Vfx.X[i];
            Neon.GZ[i] = Vfx.Z[i];
            Neon.W[i] = Vfx.W[i];
            Neon.C[i] = Vfx.C[i];
        }
        for (int pass = 0; pass < 3; ++pass) {
            for (int i = offset; i < offset + n; ++i) {
                Vfx.X[i] = GX[i];
                Vfx.Z[i] = GZ[i];
                if (pass == 0) {
                    Vfx.W[i] = W[i] * 2.6f;
                    Vfx.C[i] = ColorUtil.mulAlpha(C[i], 0.32f);
                    continue;
                }
                if (pass == 1) {
                    Vfx.W[i] = W[i];
                    Vfx.C[i] = ColorUtil.mulAlpha(C[i], 0.85f);
                    continue;
                }
                Vfx.W[i] = W[i] * 0.3f;
                Vfx.C[i] = ColorUtil.mulAlpha(Neon.tint(C[i]), 0.95f);
            }
            if (pass == 0) {
                RenderState.additive();
            } else {
                RenderState.translucent(false);
            }
            Ground.ribbon(f, hf, pass == 2 ? Textures.LINE_CORE : Textures.LINE_GLOW, offset, n);
        }
        RenderState.additive();
    }

    static {
        GX = new double[1024];
        GZ = new double[1024];
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;

public final class Ground {
    public static final double LIFT = 0.012;
    private static final double[] IX = new double[1024];
    private static final double[] IY = new double[1024];
    private static final double[] IZ = new double[1024];
    private static final double[] OX = new double[1024];
    private static final double[] OY = new double[1024];
    private static final double[] OZ = new double[1024];
    private static final float[] IA = new float[1024];
    private static final float[] OA = new float[1024];
    private static boolean lastValid;
    public static float lift;
    private static final int GRID = 576;
    private static final double[] GX;
    private static final double[] GY;
    private static final double[] GZ;
    private static final float[] GU;
    private static final float[] GV;
    private static final int[] GA;

    private Ground() {
    }

    private static double height(Terrain.HeightField hf, double x, double z) {
        double h = hf.at(x, z);
        if (Double.isNaN(h)) {
            lastValid = false;
            return hf.baseY() + 0.012;
        }
        lastValid = true;
        return h + 0.012;
    }

    public static float loop(float p) {
        p -= (float)Math.floor(p);
        return 1.0f - Math.abs(2.0f * p - 1.0f);
    }

    private static int colorAt(ColorSetting color, int fallback, float t) {
        int c = color != null ? color.getColor(t) : fallback;
        return lift > 0.0f ? ColorUtil.lerp(c, c | 0xFFFFFF, lift) : c;
    }

    public static void band(FxFrame f, Terrain.HeightField hf, int tex, double cx, double cz, double rIn, double rOut, double a0, double span, int segments, ColorSetting color, int staticColor, float alpha, float tShift) {
        int i;
        if (alpha <= 0.003f || rOut <= 0.0) {
            return;
        }
        segments = Math.max(1, Math.min(segments, 1023));
        boolean full = span >= 6.283184307179586;
        for (i = 0; i <= segments; ++i) {
            double a = a0 + span * (double)i / (double)segments;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            double ix = cx + cos * rIn;
            double iz = cz + sin * rIn;
            double ox = cx + cos * rOut;
            double oz = cz + sin * rOut;
            Ground.IX[i] = ix - f.viewX;
            Ground.IZ[i] = iz - f.viewZ;
            Ground.IY[i] = Ground.height(hf, ix, iz) - f.viewY;
            Ground.IA[i] = lastValid ? 1.0f : 0.0f;
            Ground.OX[i] = ox - f.viewX;
            Ground.OZ[i] = oz - f.viewZ;
            Ground.OY[i] = Ground.height(hf, ox, oz) - f.viewY;
            Ground.OA[i] = lastValid ? 1.0f : 0.0f;
        }
        for (i = 0; i < segments; ++i) {
            float t0 = (float)i / (float)segments;
            float t1 = (float)(i + 1) / (float)segments;
            float p0 = full ? Ground.loop(t0 + tShift) : t0;
            float p1 = full ? Ground.loop(t1 + tShift) : t1;
            int c0 = ColorUtil.mulAlpha(Ground.colorAt(color, staticColor, p0), alpha);
            int c1 = ColorUtil.mulAlpha(Ground.colorAt(color, staticColor, p1), alpha);
            Vfx.quadUV(tex, IX[i], IY[i], IZ[i], t0, 0.0, ColorUtil.mulAlpha(c0, IA[i]), OX[i], OY[i], OZ[i], t0, 1.0, ColorUtil.mulAlpha(c0, OA[i]), OX[i + 1], OY[i + 1], OZ[i + 1], t1, 1.0, ColorUtil.mulAlpha(c1, OA[i + 1]), IX[i + 1], IY[i + 1], IZ[i + 1], t1, 0.0, ColorUtil.mulAlpha(c1, IA[i + 1]));
        }
    }

    public static void ring(FxFrame f, Terrain.HeightField hf, int tex, double cx, double cz, double radius, double width, int segments, ColorSetting color, int staticColor, float alpha, float tShift) {
        Ground.band(f, hf, tex, cx, cz, Math.max(0.0, radius - width * 0.5), radius + width * 0.5, 0.0, Math.PI * 2, segments, color, staticColor, alpha, tShift);
    }

    public static void disc(FxFrame f, Terrain.HeightField hf, int tex, double cx, double cz, double half, double rotation, int color, int rings, int segments) {
        int r;
        if (color >>> 24 == 0 || half <= 0.0) {
            return;
        }
        if (hf.isFlat()) {
            double c = Math.cos(rotation) * half;
            double s = Math.sin(rotation) * half;
            Vfx.flatQuad(tex, cx - f.viewX, hf.baseY() + 0.012 - f.viewY, cz - f.viewZ, c, s, -s, c, 0.0f, 0.0f, 1.0f, 1.0f, color);
            return;
        }
        rings = Math.min(rings, 8);
        segments = Math.min(segments, 64);
        double reach = half * 1.4142;
        double rc = Math.cos(rotation);
        double rs = Math.sin(rotation);
        for (r = 0; r <= rings; ++r) {
            double rad = reach * (double)r / (double)rings;
            for (int s = 0; s < segments; ++s) {
                double a = Math.PI * 2 * (double)s / (double)segments;
                double lx = Math.cos(a) * rad;
                double lz = Math.sin(a) * rad;
                double wx = cx + lx * rc - lz * rs;
                double wz = cz + lx * rs + lz * rc;
                int k = r * segments + s;
                Ground.GX[k] = wx - f.viewX;
                Ground.GZ[k] = wz - f.viewZ;
                Ground.GY[k] = Ground.height(hf, wx, wz) - f.viewY;
                Ground.GA[k] = lastValid ? color : color & 0xFFFFFF;
                Ground.GU[k] = (float)(0.5 + lx / (2.0 * half));
                Ground.GV[k] = (float)(0.5 + lz / (2.0 * half));
            }
        }
        for (r = 0; r < rings; ++r) {
            for (int s = 0; s < segments; ++s) {
                int s1 = (s + 1) % segments;
                int a = r * segments + s;
                int b = (r + 1) * segments + s;
                int c = (r + 1) * segments + s1;
                int d = r * segments + s1;
                Vfx.quadUV(tex, GX[a], GY[a], GZ[a], GU[a], GV[a], GA[a], GX[b], GY[b], GZ[b], GU[b], GV[b], GA[b], GX[c], GY[c], GZ[c], GU[c], GV[c], GA[c], GX[d], GY[d], GZ[d], GU[d], GV[d], GA[d]);
            }
        }
    }

    public static void decal(FxFrame f, Terrain.HeightField hf, int tex, float u0, float v0, float u1, float v1, double cx, double cz, double half, double rotation, int color, int cells) {
        int i;
        int j;
        if (color >>> 24 == 0 || half <= 0.0) {
            return;
        }
        double rc = Math.cos(rotation);
        double rs = Math.sin(rotation);
        if (hf.isFlat()) {
            double c = rc * half;
            double s = rs * half;
            Vfx.flatQuad(tex, cx - f.viewX, hf.baseY() + 0.012 - f.viewY, cz - f.viewZ, c, s, -s, c, u0, v0, u1, v1, color);
            return;
        }
        cells = Math.max(1, Math.min(cells, 16));
        int n = cells + 1;
        for (j = 0; j < n; ++j) {
            for (i = 0; i < n; ++i) {
                double lx = ((double)i / (double)cells * 2.0 - 1.0) * half;
                double lz = ((double)j / (double)cells * 2.0 - 1.0) * half;
                double wx = cx + lx * rc - lz * rs;
                double wz = cz + lx * rs + lz * rc;
                int k = j * n + i;
                Ground.GX[k] = wx - f.viewX;
                Ground.GZ[k] = wz - f.viewZ;
                Ground.GY[k] = Ground.height(hf, wx, wz) - f.viewY;
                Ground.GA[k] = lastValid ? color : color & 0xFFFFFF;
                Ground.GU[k] = u0 + (u1 - u0) * (float)i / (float)cells;
                Ground.GV[k] = v0 + (v1 - v0) * (float)j / (float)cells;
            }
        }
        for (j = 0; j < cells; ++j) {
            for (i = 0; i < cells; ++i) {
                int a = j * n + i;
                int b = a + 1;
                int c = a + n + 1;
                int d = a + n;
                Vfx.quadUV(tex, GX[a], GY[a], GZ[a], GU[a], GV[a], GA[a], GX[b], GY[b], GZ[b], GU[b], GV[b], GA[b], GX[c], GY[c], GZ[c], GU[c], GV[c], GA[c], GX[d], GY[d], GZ[d], GU[d], GV[d], GA[d]);
            }
        }
    }

    public static void line(FxFrame f, Terrain.HeightField hf, int tex, double x1, double z1, double x2, double z2, double width, int c1, int c2, int parts) {
        if ((c1 | c2) >>> 24 == 0) {
            return;
        }
        parts = Math.max(1, Math.min(parts, 1023));
        for (int i = 0; i <= parts; ++i) {
            float t = (float)i / (float)parts;
            double x = x1 + (x2 - x1) * (double)t;
            double z = z1 + (z2 - z1) * (double)t;
            Vfx.X[i] = x - f.viewX;
            Vfx.Z[i] = z - f.viewZ;
            Vfx.Y[i] = Ground.height(hf, x, z) - f.viewY;
            Vfx.W[i] = (float)width;
            Vfx.C[i] = ColorUtil.mulAlpha(ColorUtil.lerp(c1, c2, t), lastValid ? 1.0f : 0.0f);
        }
        Vfx.flatRibbon(tex, 0, parts + 1);
    }

    public static void ribbon(FxFrame f, Terrain.HeightField hf, int tex, int offset, int n) {
        for (int i = offset; i < offset + n; ++i) {
            double x = Vfx.X[i];
            double z = Vfx.Z[i];
            Vfx.Y[i] = Ground.height(hf, x, z) - f.viewY;
            if (!lastValid) {
                int n2 = i;
                Vfx.C[n2] = Vfx.C[n2] & 0xFFFFFF;
            }
            Vfx.X[i] = x - f.viewX;
            Vfx.Z[i] = z - f.viewZ;
        }
        Vfx.flatRibbon(tex, offset, n);
    }

    public static void toRender(FxFrame f, Terrain.HeightField hf, int offset, int n) {
        for (int i = offset; i < offset + n; ++i) {
            double x = Vfx.X[i];
            double z = Vfx.Z[i];
            Vfx.Y[i] = Ground.height(hf, x, z) - f.viewY;
            if (!lastValid) {
                int n2 = i;
                Vfx.C[n2] = Vfx.C[n2] & 0xFFFFFF;
            }
            Vfx.X[i] = x - f.viewX;
            Vfx.Z[i] = z - f.viewZ;
        }
    }

    public static int ringPoints(FxFrame f, Terrain.HeightField hf, int offset, double cx, double cz, double radius, double width, int segments, ColorSetting color, int staticColor, float alpha, float tShift) {
        segments = Math.max(3, Math.min(segments, 1024 - offset - 2));
        for (int i = 0; i <= segments; ++i) {
            double a = Math.PI * 2 * (double)i / (double)segments;
            int k = offset + i;
            Vfx.X[k] = cx + Math.cos(a) * radius;
            Vfx.Z[k] = cz + Math.sin(a) * radius;
            Vfx.W[k] = (float)width;
            Vfx.C[k] = ColorUtil.mulAlpha(Ground.colorAt(color, staticColor, Ground.loop((float)i / (float)segments + tShift)), alpha);
        }
        Ground.toRender(f, hf, offset, segments + 1);
        return segments + 1;
    }

    public static int linePoints(FxFrame f, Terrain.HeightField hf, int offset, double x1, double z1, double x2, double z2, double width, int c1, int c2, int parts) {
        parts = Math.max(1, Math.min(parts, 1024 - offset - 2));
        for (int i = 0; i <= parts; ++i) {
            float t = (float)i / (float)parts;
            int k = offset + i;
            Vfx.X[k] = x1 + (x2 - x1) * (double)t;
            Vfx.Z[k] = z1 + (z2 - z1) * (double)t;
            Vfx.W[k] = (float)width;
            Vfx.C[k] = ColorUtil.lerp(c1, c2, t);
        }
        Ground.toRender(f, hf, offset, parts + 1);
        return parts + 1;
    }

    public static double y(Terrain.HeightField hf, double x, double z) {
        return Ground.height(hf, x, z);
    }

    public static boolean lastValid() {
        return lastValid;
    }

    static {
        GX = new double[576];
        GY = new double[576];
        GZ = new double[576];
        GU = new float[576];
        GV = new float[576];
        GA = new int[576];
    }
}


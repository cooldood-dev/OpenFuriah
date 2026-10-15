/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails;

import com.furiah.visuals.fx.trail.GroundCache;
import com.furiah.visuals.fx.trail.TrailShape;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Vfx;

public final class GroundLayout {
    public static final int MAX = 400;
    public static final int MAX_PIECES = 48;
    public static final double[] X = new double[400];
    public static final double[] Y = new double[400];
    public static final double[] Z = new double[400];
    public static final double[] GROUND = new double[400];
    public static final double[] DIST = new double[400];
    public static final double[] SIDE_X = new double[400];
    public static final double[] SIDE_Z = new double[400];
    public static final float[] WIDTH = new float[400];
    public static final float[] ALPHA = new float[400];
    public static final float[] SHARE = new float[400];
    public static final float[] AGE = new float[400];
    public static final int[] COLOR = new int[400];
    public static final int[] PIECE = new int[400];
    public static final int[] PIECE_FROM = new int[48];
    public static final int[] PIECE_TO = new int[48];
    public static int n;
    public static int pieces;
    public static double step;
    private static final GroundCache GROUND_CACHE;

    private GroundLayout() {
    }

    public static int lay(TrailStyleBase style, PlayerTrail p, TrailFrame f, int k, double head, float baseWidth, double atStep) {
        int m;
        double st;
        n = 0;
        pieces = 0;
        int filled = style.fill(p, f, k, baseWidth, -1.0f, 0.0f);
        if (filled < 2) {
            return 0;
        }
        TrailShape s = p.shape;
        int from = s.runStart[k];
        double a1 = head - (double)s.along[from + filled - 1];
        double a0 = head - (double)s.along[from];
        if (a1 - a0 < 0.05) {
            return 0;
        }
        step = st = Math.max(atStep, (a1 - a0) / 397.0);
        float total = Math.max(0.001f, s.length);
        int j = 0;
        double a = a0;
        double next = (Math.floor(a0 / st) + 1.0) * st;
        for (m = 0; m < 400; ++m) {
            while (j < filled - 2 && head - (double)s.along[from + j + 1] < a) {
                ++j;
            }
            double ak = head - (double)s.along[from + j + 1];
            double aj = head - (double)s.along[from + j];
            float t = ak - aj > 1.0E-9 ? Easing.clamp01((a - aj) / (ak - aj)) : 0.0f;
            int i0 = j;
            int i1 = j + 1;
            GroundLayout.X[m] = Vfx.X[i0] + (Vfx.X[i1] - Vfx.X[i0]) * (double)t;
            GroundLayout.Y[m] = Vfx.Y[i0] + (Vfx.Y[i1] - Vfx.Y[i0]) * (double)t;
            GroundLayout.Z[m] = Vfx.Z[i0] + (Vfx.Z[i1] - Vfx.Z[i0]) * (double)t;
            GroundLayout.WIDTH[m] = Vfx.W[i0] + (Vfx.W[i1] - Vfx.W[i0]) * t;
            GroundLayout.ALPHA[m] = TrailStyleBase.POINT_ALPHA[i0] + (TrailStyleBase.POINT_ALPHA[i1] - TrailStyleBase.POINT_ALPHA[i0]) * t;
            GroundLayout.COLOR[m] = ColorUtil.lerp(Vfx.C[i0] | 0xFF000000, Vfx.C[i1] | 0xFF000000, t);
            GroundLayout.AGE[m] = s.age[from + i0] + (s.age[from + i1] - s.age[from + i0]) * t;
            GroundLayout.DIST[m] = a;
            GroundLayout.SHARE[m] = Math.min(1.0f, (float)((head - a) / (double)total));
            if (a >= a1) break;
            if (next < a1 - st * 0.25) {
                a = next;
                next += st;
                continue;
            }
            a = a1;
        }
        n = m;
        for (int q = 0; q < m; ++q) {
            double tz;
            double wx = X[q] + f.viewX;
            double feet = Y[q] + f.viewY - 0.06;
            double wz = Z[q] + f.viewZ;
            double g = GROUND_CACHE.surface(f.world, wx, feet, wz, 0.6, 3.0);
            GroundLayout.GROUND[q] = Double.isNaN(g) ? Double.NaN : g - f.viewY;
            int qa = Math.max(0, q - 1);
            int qb = Math.min(m - 1, q + 1);
            double tx = X[qb] - X[qa];
            double tl = Math.sqrt(tx * tx + (tz = Z[qb] - Z[qa]) * tz);
            if (tl > 1.0E-6) {
                GroundLayout.SIDE_X[q] = -tz / tl;
                GroundLayout.SIDE_Z[q] = tx / tl;
            } else {
                GroundLayout.SIDE_X[q] = q > 0 ? SIDE_X[q - 1] : 1.0;
                GroundLayout.SIDE_Z[q] = q > 0 ? SIDE_Z[q - 1] : 0.0;
            }
            GroundLayout.PIECE[q] = -1;
        }
        int b0 = 0;
        while (b0 < m && pieces < 48) {
            int b1;
            while (b0 < m && Double.isNaN(GROUND[b0])) {
                ++b0;
            }
            for (b1 = b0 + 1; b1 < m && !Double.isNaN(GROUND[b1]) && Math.abs(GROUND[b1] - GROUND[b1 - 1]) <= 1.05; ++b1) {
            }
            if (b1 - b0 >= 2 && b1 <= m) {
                for (int q = b0; q < b1; ++q) {
                    GroundLayout.PIECE[q] = pieces;
                }
                GroundLayout.PIECE_FROM[GroundLayout.pieces] = b0;
                GroundLayout.PIECE_TO[GroundLayout.pieces] = b1;
                ++pieces;
            }
            b0 = b1;
        }
        return m;
    }

    public static int indexAt(double d) {
        if (n < 2 || d <= DIST[0]) {
            return 0;
        }
        if (d >= DIST[n - 1]) {
            return n - 2;
        }
        int i = d < DIST[1] ? 0 : 1 + (int)((d - DIST[1]) / step);
        for (i = Math.max(0, Math.min(n - 2, i)); i > 0 && DIST[i] > d; --i) {
        }
        while (i < n - 2 && DIST[i + 1] <= d) {
            ++i;
        }
        return i;
    }

    static {
        GROUND_CACHE = new GroundCache();
    }
}


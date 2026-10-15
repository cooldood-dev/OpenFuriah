/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx.trail;

import com.furiah.visuals.render.Vfx;

public final class TrailStrip {
    public static final int FACING = 0;
    public static final int FLAT = 1;
    public static final int UPRIGHT = 2;
    private static final double[] SX = new double[1024];
    private static final double[] SY = new double[1024];
    private static final double[] SZ = new double[1024];
    private static final double[] TX = new double[1024];
    private static final double[] TY = new double[1024];
    private static final double[] TZ = new double[1024];

    private TrailStrip() {
    }

    public static void sides(int from, int to, int mode, double cx, double cy, double cz, float twist, float[] along, int alongFrom) {
        if (to - from < 2) {
            return;
        }
        double lastX = 0.0;
        double lastY = 1.0;
        double lastZ = 0.0;
        boolean have = false;
        for (int i = from; i < to; ++i) {
            double sz;
            double sy;
            double sx;
            double tz;
            double ty;
            int ip = Math.max(from, i - 1);
            int in = Math.min(to - 1, i + 1);
            double tx = Vfx.X[in] - Vfx.X[ip];
            double tl = Math.sqrt(tx * tx + (ty = Vfx.Y[in] - Vfx.Y[ip]) * ty + (tz = Vfx.Z[in] - Vfx.Z[ip]) * tz);
            if (tl > 1.0E-9) {
                tx /= tl;
                ty /= tl;
                tz /= tl;
            } else {
                tx = 0.0;
                ty = 0.0;
                tz = 1.0;
            }
            TrailStrip.TX[i] = tx;
            TrailStrip.TY[i] = ty;
            TrailStrip.TZ[i] = tz;
            if (mode == 2) {
                sx = 0.0;
                sy = 1.0;
                sz = 0.0;
            } else if (mode == 1) {
                sx = -tz;
                sy = 0.0;
                sz = tx;
            } else {
                double vx = cx - Vfx.X[i];
                double vy = cy - Vfx.Y[i];
                double vz = cz - Vfx.Z[i];
                sx = ty * vz - tz * vy;
                sy = tz * vx - tx * vz;
                sz = tx * vy - ty * vx;
            }
            double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (sl < 1.0E-6) {
                if (have) {
                    sx = lastX;
                    sy = lastY;
                    sz = lastZ;
                } else {
                    sx = 1.0;
                    sy = 0.0;
                    sz = 0.0;
                }
            } else {
                sx /= sl;
                sy /= sl;
                sz /= sl;
                if (have && sx * lastX + sy * lastY + sz * lastZ < 0.0) {
                    sx = -sx;
                    sy = -sy;
                    sz = -sz;
                }
            }
            if (mode != 0 && twist != 0.0f && along != null) {
                double a = (double)(along[alongFrom + (i - from)] * twist) * Math.PI * 2.0;
                double cos = Math.cos(a);
                double sin = Math.sin(a);
                double kx = ty * sz - tz * sy;
                double ky = tz * sx - tx * sz;
                double kz = tx * sy - ty * sx;
                sx = sx * cos + kx * sin;
                sy = sy * cos + ky * sin;
                sz = sz * cos + kz * sin;
            }
            TrailStrip.SX[i] = sx;
            TrailStrip.SY[i] = sy;
            TrailStrip.SZ[i] = sz;
            lastX = sx;
            lastY = sy;
            lastZ = sz;
            have = true;
        }
        if (mode == 0) {
            double px = SX[from];
            double py = SY[from];
            double pz = SZ[from];
            for (int i = from + 1; i < to - 1; ++i) {
                double nx = (px + SX[i] * 2.0 + SX[i + 1]) * 0.25;
                double ny = (py + SY[i] * 2.0 + SY[i + 1]) * 0.25;
                double nz = (pz + SZ[i] * 2.0 + SZ[i + 1]) * 0.25;
                px = SX[i];
                py = SY[i];
                pz = SZ[i];
                double l = Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (!(l > 1.0E-6)) continue;
                TrailStrip.SX[i] = nx / l;
                TrailStrip.SY[i] = ny / l;
                TrailStrip.SZ[i] = nz / l;
            }
        }
    }

    public static void draw(int texture, int from, int to, float widthScale, double offset, float alpha) {
        if (to - from < 2 || alpha <= 0.0f) {
            return;
        }
        double pLx = 0.0;
        double pLy = 0.0;
        double pLz = 0.0;
        double pRx = 0.0;
        double pRy = 0.0;
        double pRz = 0.0;
        int pC = 0;
        for (int i = from; i < to; ++i) {
            int c;
            double hw = (double)(Vfx.W[i] * widthScale) * 0.5;
            double o = (double)Vfx.W[i] * offset;
            double cx = Vfx.X[i] + SX[i] * o;
            double cy = Vfx.Y[i] + SY[i] * o;
            double cz = Vfx.Z[i] + SZ[i] * o;
            double lx = cx - SX[i] * hw;
            double ly = cy - SY[i] * hw;
            double lz = cz - SZ[i] * hw;
            double rx = cx + SX[i] * hw;
            double ry = cy + SY[i] * hw;
            double rz = cz + SZ[i] * hw;
            int n = c = alpha >= 0.999f ? Vfx.C[i] : TrailStrip.scaleAlpha(Vfx.C[i], alpha);
            if (i > from && (pC | c) >>> 24 != 0) {
                double u0 = (double)(i - 1 - from) / (double)(to - from);
                double u1 = (double)(i - from) / (double)(to - from);
                Vfx.quadUV(texture, pLx, pLy, pLz, u0, 0.0, pC, pRx, pRy, pRz, u0, 1.0, pC, rx, ry, rz, u1, 1.0, c, lx, ly, lz, u1, 0.0, c);
            }
            pLx = lx;
            pLy = ly;
            pLz = lz;
            pRx = rx;
            pRy = ry;
            pRz = rz;
            pC = c;
        }
    }

    public static void drawAlong(int texture, int from, int to, float widthScale, double offset, float alpha, float[] u) {
        if (to - from < 2 || alpha <= 0.0f) {
            return;
        }
        double pLx = 0.0;
        double pLy = 0.0;
        double pLz = 0.0;
        double pRx = 0.0;
        double pRy = 0.0;
        double pRz = 0.0;
        int pC = 0;
        float pU = 0.0f;
        for (int i = from; i < to; ++i) {
            double hw = (double)(Vfx.W[i] * widthScale) * 0.5;
            double o = (double)Vfx.W[i] * offset;
            double cx = Vfx.X[i] + SX[i] * o;
            double cy = Vfx.Y[i] + SY[i] * o;
            double cz = Vfx.Z[i] + SZ[i] * o;
            double lx = cx - SX[i] * hw;
            double ly = cy - SY[i] * hw;
            double lz = cz - SZ[i] * hw;
            double rx = cx + SX[i] * hw;
            double ry = cy + SY[i] * hw;
            double rz = cz + SZ[i] * hw;
            int c = alpha >= 0.999f ? Vfx.C[i] : TrailStrip.scaleAlpha(Vfx.C[i], alpha);
            float uu = u[i - from];
            if (i > from && (pC | c) >>> 24 != 0) {
                Vfx.quadUV(texture, pLx, pLy, pLz, pU, 0.0, pC, pRx, pRy, pRz, pU, 1.0, pC, rx, ry, rz, uu, 1.0, c, lx, ly, lz, uu, 0.0, c);
            }
            pLx = lx;
            pLy = ly;
            pLz = lz;
            pRx = rx;
            pRy = ry;
            pRz = rz;
            pC = c;
            pU = uu;
        }
    }

    private static int scaleAlpha(int c, float a) {
        int al = Math.round((float)(c >>> 24) * Math.max(0.0f, Math.min(1.0f, a)));
        return al << 24 | c & 0xFFFFFF;
    }
}


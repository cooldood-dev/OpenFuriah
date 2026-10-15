/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx.kit;

import com.furiah.visuals.fx.kit.Surface;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.material.MeshBatch;
import java.util.Arrays;

public final class Vines {
    private static final double TWO_PI = Math.PI * 2;
    public static final int SIDES = 8;
    private static final double[] SIDE_COS;
    private static final double[] SIDE_SIN;
    private static final double[] MID_COS;
    private static final double[] MID_SIN;
    private static final double FAR_SIDE = -0.37;
    public static final int COARSE_SIDES = 5;
    private static final double[] COARSE_COS;
    private static final double[] COARSE_SIN;
    private static final double[] COARSE_MID_COS;
    private static final double[] COARSE_MID_SIN;
    private static final double MID_LENGTH = 1.85;
    private static final double COARSE_MID_LENGTH;
    private static final double[] THORN_COS;
    private static final double[] THORN_SIN;
    private static final int[] LAYER_PETALS;
    private static final float[] LAYER_CLOSED;
    private static final float[] LAYER_OPEN;
    private static final float[] LAYER_LENGTH;
    private static final float[] LAYER_WIDTH;
    private static final float[] LAYER_RING;
    private static final float[] LAYER_LIFT;
    private static final double[] ROW_AT;
    private static final double[] ROW_HALF;
    private static final double[] ROW_CUP;
    private static final double[][] PETAL_COS;
    private static final double[][] PETAL_SIN;
    public static final int WITHERED = -15856630;
    public final double[] px;
    public final double[] py;
    public final double[] pz;
    public final double[] tx;
    public final double[] ty;
    public final double[] tz;
    public final double[] nx;
    public final double[] ny;
    public final double[] nz;
    public final double[] bx;
    public final double[] by;
    public final double[] bz;
    public final double[] rad;
    public final int[] col;
    public final float[] keep;
    private final double[] rowCos = new double[3];
    private final double[] rowSin = new double[3];

    public Vines(int capacity) {
        this.px = new double[capacity];
        this.py = new double[capacity];
        this.pz = new double[capacity];
        this.tx = new double[capacity];
        this.ty = new double[capacity];
        this.tz = new double[capacity];
        this.nx = new double[capacity];
        this.ny = new double[capacity];
        this.nz = new double[capacity];
        this.bx = new double[capacity];
        this.by = new double[capacity];
        this.bz = new double[capacity];
        this.rad = new double[capacity];
        this.col = new int[capacity];
        this.keep = new float[capacity];
        Arrays.fill(this.keep, 1.0f);
    }

    public void frames(int at, int n, boolean closed, double refX, double refZ) {
        for (int j = 0; j < n; ++j) {
            double ez;
            double ey;
            double d;
            double ex;
            double el;
            int a = at + (j > 0 ? j - 1 : (closed ? n - 1 : 0));
            int b = at + (j < n - 1 ? j + 1 : (closed ? 0 : n - 1));
            int p = at + j;
            double dx = this.px[b] - this.px[a];
            double dy = this.py[b] - this.py[a];
            double dz = this.pz[b] - this.pz[a];
            double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (l < 1.0E-9) {
                dx = 0.0;
                dy = 1.0;
                dz = 0.0;
                l = 1.0;
            }
            dx /= l;
            dy /= l;
            dz /= l;
            double ox = this.px[p] - refX;
            double oz = this.pz[p] - refZ;
            double ol = Math.sqrt(ox * ox + oz * oz);
            if (ol < 1.0E-6) {
                ox = 1.0;
                oz = 0.0;
                ol = 1.0;
            }
            if ((el = Math.sqrt((ex = (ox /= ol) - dx * (d = ox * dx + (oz /= ol) * dz)) * ex + (ey = -dy * d) * ey + (ez = oz - dz * d) * ez)) < 1.0E-6) {
                ex = 0.0;
                ey = 1.0;
                ez = 0.0;
                el = 1.0;
            }
            ex /= el;
            ey /= el;
            ez /= el;
            this.tx[p] = dx;
            this.ty[p] = dy;
            this.tz[p] = dz;
            this.nx[p] = ex;
            this.ny[p] = ey;
            this.nz[p] = ez;
            this.bx[p] = dy * ez - dz * ey;
            this.by[p] = dz * ex - dx * ez;
            this.bz[p] = dx * ey - dy * ex;
        }
    }

    public void groundFrames(int at, int n) {
        for (int j = 0; j < n; ++j) {
            double ez;
            double ey;
            double ex;
            double el;
            int a = at + (j > 0 ? j - 1 : 0);
            int b = at + (j < n - 1 ? j + 1 : n - 1);
            int p = at + j;
            double dx = this.px[b] - this.px[a];
            double dy = this.py[b] - this.py[a];
            double dz = this.pz[b] - this.pz[a];
            double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (l < 1.0E-9) {
                dx = 1.0;
                dy = 0.0;
                dz = 0.0;
                l = 1.0;
            }
            if ((el = Math.sqrt((ex = -(dx /= l) * (dy /= l)) * ex + (ey = 1.0 - dy * dy) * ey + (ez = -(dz /= l) * dy) * ez)) < 1.0E-6) {
                ex = 1.0;
                ey = 0.0;
                ez = 0.0;
                el = 1.0;
            }
            ex /= el;
            ey /= el;
            ez /= el;
            this.tx[p] = dx;
            this.ty[p] = dy;
            this.tz[p] = dz;
            this.nx[p] = ex;
            this.ny[p] = ey;
            this.nz[p] = ez;
            this.bx[p] = dy * ez - dz * ey;
            this.by[p] = dz * ex - dx * ez;
            this.bz[p] = dx * ey - dy * ex;
        }
    }

    public int followGround(int at, int n, Surface ground, double ox, double oy, double oz, double lift) {
        for (int j = 0; j < n; ++j) {
            int i = at + j;
            double gy = ground.at(this.px[i] + ox, this.py[i] + oy, this.pz[i] + oz);
            if (Double.isNaN(gy)) {
                return j;
            }
            this.py[i] = gy - oy + this.rad[i] + lift;
        }
        return n;
    }

    public void tube(int at, int n, boolean closed, Camera cam, float alpha) {
        this.tube(at, n, closed, cam, alpha, false);
    }

    public void tube(int at, int n, boolean closed, Camera cam, float alpha, boolean coarse) {
        int sides = coarse ? 5 : 8;
        double[] cs = coarse ? COARSE_COS : SIDE_COS;
        double[] sn = coarse ? COARSE_SIN : SIDE_SIN;
        double[] mc = coarse ? COARSE_MID_COS : MID_COS;
        double[] ms = coarse ? COARSE_MID_SIN : MID_SIN;
        double midLength = coarse ? COARSE_MID_LENGTH : 1.85;
        int base = MeshBatch.stage(n * sides);
        for (int j = 0; j < n; ++j) {
            int p = at + j;
            double r = this.rad[p];
            int cc = this.col[p];
            float a = alpha * ((float)(cc >>> 24) / 255.0f) * this.keep[p];
            int vc = Math.round(255.0f * Easing.clamp01(a)) << 24 | cc & 0xFFFFFF;
            int o = base + j * sides;
            for (int k = 0; k < sides; ++k) {
                double dx = this.nx[p] * cs[k] + this.bx[p] * sn[k];
                double dy = this.ny[p] * cs[k] + this.by[p] * sn[k];
                double dz = this.nz[p] * cs[k] + this.bz[p] * sn[k];
                MeshBatch.vertex(o + k, this.px[p] + dx * r, this.py[p] + dy * r, this.pz[p] + dz * r, dx, dy, dz, vc, 0.0f);
            }
        }
        int sections = closed ? n : n - 1;
        for (int j = 0; j < sections; ++j) {
            int p = at + j;
            int j2 = j + 1 < n ? j + 1 : 0;
            double vx = cam.posX - this.px[p];
            double vy = cam.posY - this.py[p];
            double vz = cam.posZ - this.pz[p];
            double far = -0.37 * midLength * Math.sqrt(vx * vx + vy * vy + vz * vz);
            double vn = vx * this.nx[p] + vy * this.ny[p] + vz * this.nz[p];
            double vb = vx * this.bx[p] + vy * this.by[p] + vz * this.bz[p];
            int o = base + j * sides;
            int o2 = base + j2 * sides;
            for (int k = 0; k < sides; ++k) {
                if (vn * mc[k] + vb * ms[k] < far) continue;
                int k2 = (k + 1) % sides;
                MeshBatch.quad(o + k, o + k2, o2 + k2, o2 + k);
            }
        }
    }

    public void thorn(int at, int n, double f, double around, double len, int tipColor, double wither, float alpha) {
        double w;
        int q;
        int j = Math.max(0, Math.min(n - 2, (int)f));
        int p = at + j;
        double r = this.rad[p] + (this.rad[q = at + j + 1] - this.rad[p]) * (w = f - (double)j);
        if (r <= 1.0E-4) {
            return;
        }
        double ox = this.px[p] + (this.px[q] - this.px[p]) * w;
        double oy = this.py[p] + (this.py[q] - this.py[p]) * w;
        double oz = this.pz[p] + (this.pz[q] - this.pz[p]) * w;
        double ca = Math.cos(around);
        double sa = Math.sin(around);
        double dx = this.nx[p] * ca + this.bx[p] * sa;
        double dy = this.ny[p] * ca + this.by[p] * sa;
        double dz = this.nz[p] * ca + this.bz[p] * sa;
        double ax = dx * 0.85 - this.tx[p] * 0.5;
        double ay = dy * 0.85 - this.ty[p] * 0.5;
        double az = dz * 0.85 - this.tz[p] * 0.5;
        double al = Math.sqrt(ax * ax + ay * ay + az * az);
        ax /= al;
        ay /= al;
        az /= al;
        double br = r * 0.62;
        double ux = ay * this.tz[p] - az * this.ty[p];
        double uy = az * this.tx[p] - ax * this.tz[p];
        double uz = ax * this.ty[p] - ay * this.tx[p];
        double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (ul < 1.0E-6) {
            return;
        }
        double vx = ay * (uz /= ul) - az * (uy /= ul);
        double vy = az * (ux /= ul) - ax * uz;
        double vz = ax * uy - ay * ux;
        double bxp = ox + dx * r * 0.7;
        double byp = oy + dy * r * 0.7;
        double bzp = oz + dz * r * 0.7;
        float a = alpha * (this.keep[p] + (this.keep[q] - this.keep[p]) * (float)w);
        int barkColor = this.col[p];
        int baseC = Math.round(255.0f * Easing.clamp01(a * ((float)(barkColor >>> 24) / 255.0f))) << 24 | barkColor & 0xFFFFFF;
        int tipC = baseC & 0xFF000000 | ColorUtil.lerp(tipColor, -15856630, (float)(0.5 * wither)) & 0xFFFFFF;
        int base = MeshBatch.stage(4);
        for (int e = 0; e < 3; ++e) {
            double cx = ux * THORN_COS[e] + vx * THORN_SIN[e];
            double cy = uy * THORN_COS[e] + vy * THORN_SIN[e];
            double cz = uz * THORN_COS[e] + vz * THORN_SIN[e];
            MeshBatch.vertex(base + e, bxp + cx * br, byp + cy * br, bzp + cz * br, cx * 0.9 + ax * 0.44, cy * 0.9 + ay * 0.44, cz * 0.9 + az * 0.44, baseC, 0.0f);
        }
        MeshBatch.vertex(base + 3, bxp + ax * len, byp + ay * len, bzp + az * len, ax, ay, az, tipC, 0.0f);
        MeshBatch.tri(base, base + 1, base + 3);
        MeshBatch.tri(base + 1, base + 2, base + 3);
        MeshBatch.tri(base + 2, base, base + 3);
    }

    public void rose(int r, double ox, double oy, double oz, double ax, double ay, double az, double size, double open, int roseColor, float alpha) {
        double e1x = -az;
        double e1y = 0.0;
        double e1z = ax;
        double l1 = Math.sqrt(e1x * e1x + e1y * e1y + e1z * e1z);
        if (l1 < 1.0E-6) {
            e1x = 1.0;
            e1y = 0.0;
            e1z = 0.0;
            l1 = 1.0;
        }
        double e2x = ay * (e1z /= l1) - az * (e1y /= l1);
        double e2y = az * (e1x /= l1) - ax * e1z;
        double e2z = ax * e1y - ay * e1x;
        int deep = ColorUtil.lerp(-16777216, roseColor | 0xFF000000, 0.62f);
        for (int layer = 0; layer < 3; ++layer) {
            int petalsHere = LAYER_PETALS[layer];
            this.petalShape((double)LAYER_CLOSED[layer] + (double)(LAYER_OPEN[layer] - LAYER_CLOSED[layer]) * open, layer == 2 ? 0.35 * open : (layer == 1 ? 0.15 * open : 0.0));
            double len = size * (double)LAYER_LENGTH[layer];
            int inner = ColorUtil.lerp(deep, roseColor | 0xFF000000, 0.35f + 0.3f * (float)layer);
            double phi = (double)layer * 0.6 + (double)r * 0.9;
            double cf = Math.cos(phi);
            double sf = Math.sin(phi);
            double ring = size * (double)LAYER_RING[layer];
            double lift = size * (double)LAYER_LIFT[layer];
            for (int i = 0; i < petalsHere; ++i) {
                double cp = cf * PETAL_COS[layer][i] - sf * PETAL_SIN[layer][i];
                double sp = sf * PETAL_COS[layer][i] + cf * PETAL_SIN[layer][i];
                double ex = e1x * cp + e2x * sp;
                double ey = e1y * cp + e2y * sp;
                double ez = e1z * cp + e2z * sp;
                this.petal(ox + ex * ring + ax * lift, oy + ey * ring + ay * lift, oz + ez * ring + az * lift, ax, ay, az, ex, ey, ez, len, LAYER_WIDTH[layer], inner, roseColor | 0xFF000000, alpha);
            }
        }
    }

    public void petalShape(double beta, double curl) {
        for (int k = 0; k < 3; ++k) {
            double b = beta + (k == 2 ? curl : (k == 1 ? curl * 0.3 : 0.0));
            this.rowCos[k] = Math.cos(b);
            this.rowSin[k] = Math.sin(b);
        }
    }

    public void petal(double bx0, double by0, double bz0, double ax, double ay, double az, double ex, double ey, double ez, double len, double width, int baseColor, int tipColor, float alpha) {
        int k;
        double wx = ay * ez - az * ey;
        double wy = az * ex - ax * ez;
        double wz = ax * ey - ay * ex;
        int base = MeshBatch.stage(9);
        double qx = bx0;
        double qy = by0;
        double qz = bz0;
        int a8 = Math.round(255.0f * Easing.clamp01(alpha)) << 24;
        for (k = 0; k < 3; ++k) {
            double cb = this.rowCos[k];
            double sb = this.rowSin[k];
            double dx = ax * cb + ex * sb;
            double dy = ay * cb + ey * sb;
            double dz = az * cb + ez * sb;
            double inx = ax * sb - ex * cb;
            double iny = ay * sb - ey * cb;
            double inz = az * sb - ez * cb;
            if (k > 0) {
                double step = len * (ROW_AT[k] - ROW_AT[k - 1]);
                qx += dx * step;
                qy += dy * step;
                qz += dz * step;
            }
            double hw = len * width * ROW_HALF[k];
            double cup = len * ROW_CUP[k];
            int cc = a8 | ColorUtil.lerp(baseColor, tipColor, (float)ROW_AT[k]) & 0xFFFFFF;
            int o = base + k * 3;
            Vines.vertexN(o, qx - wx * hw + inx * cup, qy - wy * hw + iny * cup, qz - wz * hw + inz * cup, inx + wx * 0.6, iny + wy * 0.6, inz + wz * 0.6, cc);
            Vines.vertexN(o + 1, qx, qy, qz, inx, iny, inz, cc);
            Vines.vertexN(o + 2, qx + wx * hw + inx * cup, qy + wy * hw + iny * cup, qz + wz * hw + inz * cup, inx - wx * 0.6, iny - wy * 0.6, inz - wz * 0.6, cc);
        }
        for (k = 0; k < 2; ++k) {
            int o = base + k * 3;
            int o2 = o + 3;
            MeshBatch.quad(o, o + 1, o2 + 1, o2);
            MeshBatch.quad(o + 1, o + 2, o2 + 2, o2 + 1);
        }
    }

    public void tumblingPetal(double x, double y, double z, double spin, double tumble, double size, int color, float alpha) {
        if (alpha <= 0.01f) {
            return;
        }
        double ex = Math.cos(spin);
        double ez = Math.sin(spin);
        int deep = ColorUtil.lerp(-16777216, color, 0.7f);
        double ct = Math.cos(tumble);
        double st = Math.sin(tumble);
        double ax = -ez * st;
        double ay = ct;
        double az = ex * st;
        this.petalShape(1.2, 0.25);
        this.petal(x, y, z, ax, ay, az, ex, 0.0, ez, size, 0.9, deep, color, alpha);
    }

    private static void vertexN(int i, double x, double y, double z, double nx, double ny, double nz, int color) {
        double l = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < 1.0E-9) {
            l = 1.0;
        }
        MeshBatch.vertex(i, x, y, z, nx / l, ny / l, nz / l, color, 0.0f);
    }

    static {
        int k;
        SIDE_COS = new double[8];
        SIDE_SIN = new double[8];
        MID_COS = new double[8];
        MID_SIN = new double[8];
        COARSE_COS = new double[5];
        COARSE_SIN = new double[5];
        COARSE_MID_COS = new double[5];
        COARSE_MID_SIN = new double[5];
        COARSE_MID_LENGTH = 2.0 * Math.cos(0.6283185307179586);
        THORN_COS = new double[]{1.0, -0.5, -0.5};
        THORN_SIN = new double[]{0.0, Math.sqrt(0.75), -Math.sqrt(0.75)};
        LAYER_PETALS = new int[]{3, 5, 5};
        LAYER_CLOSED = new float[]{0.1f, 0.25f, 0.42f};
        LAYER_OPEN = new float[]{0.5f, 0.98f, 1.38f};
        LAYER_LENGTH = new float[]{0.72f, 0.92f, 1.05f};
        LAYER_WIDTH = new float[]{0.7f, 0.82f, 0.95f};
        LAYER_RING = new float[]{0.06f, 0.2f, 0.34f};
        LAYER_LIFT = new float[]{0.26f, 0.13f, 0.0f};
        ROW_AT = new double[]{0.0, 0.55, 1.0};
        ROW_HALF = new double[]{0.16, 0.5, 0.34};
        ROW_CUP = new double[]{0.0, 0.14, 0.09};
        PETAL_COS = new double[3][];
        PETAL_SIN = new double[3][];
        for (k = 0; k < 8; ++k) {
            Vines.SIDE_COS[k] = Math.cos((double)k * (Math.PI * 2) / 8.0);
            Vines.SIDE_SIN[k] = Math.sin((double)k * (Math.PI * 2) / 8.0);
        }
        for (k = 0; k < 8; ++k) {
            Vines.MID_COS[k] = SIDE_COS[k] + SIDE_COS[(k + 1) % 8];
            Vines.MID_SIN[k] = SIDE_SIN[k] + SIDE_SIN[(k + 1) % 8];
        }
        for (k = 0; k < 5; ++k) {
            Vines.COARSE_COS[k] = Math.cos((double)k * (Math.PI * 2) / 5.0);
            Vines.COARSE_SIN[k] = Math.sin((double)k * (Math.PI * 2) / 5.0);
        }
        for (k = 0; k < 5; ++k) {
            Vines.COARSE_MID_COS[k] = COARSE_COS[k] + COARSE_COS[(k + 1) % 5];
            Vines.COARSE_MID_SIN[k] = COARSE_SIN[k] + COARSE_SIN[(k + 1) % 5];
        }
        for (int layer = 0; layer < 3; ++layer) {
            int n = LAYER_PETALS[layer];
            Vines.PETAL_COS[layer] = new double[n];
            Vines.PETAL_SIN[layer] = new double[n];
            for (int i = 0; i < n; ++i) {
                Vines.PETAL_COS[layer][i] = Math.cos(Math.PI * 2 * (double)i / (double)n);
                Vines.PETAL_SIN[layer][i] = Math.sin(Math.PI * 2 * (double)i / (double)n);
            }
        }
    }
}


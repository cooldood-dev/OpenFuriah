/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx;

import com.furiah.visuals.fx.Rng;

public final class Noise3 {
    private static final float[] GRAD = new float[]{1.0f, 1.0f, 0.0f, -1.0f, 1.0f, 0.0f, 1.0f, -1.0f, 0.0f, -1.0f, -1.0f, 0.0f, 1.0f, 0.0f, 1.0f, -1.0f, 0.0f, 1.0f, 1.0f, 0.0f, -1.0f, -1.0f, 0.0f, -1.0f, 0.0f, 1.0f, 1.0f, 0.0f, -1.0f, 1.0f, 0.0f, 1.0f, -1.0f, 0.0f, -1.0f, -1.0f};
    private static final float[] D = new float[9];

    private Noise3() {
    }

    private static int grad(int x, int y, int z, int seed) {
        int h = Rng.mix(x * 668265261 ^ y * 374761393 ^ z * -1640531535 ^ seed * -2048144789);
        return (h >>> 8) % 12 * 3;
    }

    public static float noise(float x, float y, float z, int seed, float[] d, int o) {
        int ix = Noise3.floor(x);
        int iy = Noise3.floor(y);
        int iz = Noise3.floor(z);
        float fx = x - (float)ix;
        float fy = y - (float)iy;
        float fz = z - (float)iz;
        float ux = fx * fx * fx * (fx * (fx * 6.0f - 15.0f) + 10.0f);
        float uy = fy * fy * fy * (fy * (fy * 6.0f - 15.0f) + 10.0f);
        float uz = fz * fz * fz * (fz * (fz * 6.0f - 15.0f) + 10.0f);
        float dux = 30.0f * fx * fx * (fx * (fx - 2.0f) + 1.0f);
        float duy = 30.0f * fy * fy * (fy * (fy - 2.0f) + 1.0f);
        float duz = 30.0f * fz * fz * (fz * (fz - 2.0f) + 1.0f);
        int a = Noise3.grad(ix, iy, iz, seed);
        int b = Noise3.grad(ix + 1, iy, iz, seed);
        int c = Noise3.grad(ix, iy + 1, iz, seed);
        int dd = Noise3.grad(ix + 1, iy + 1, iz, seed);
        int e = Noise3.grad(ix, iy, iz + 1, seed);
        int f = Noise3.grad(ix + 1, iy, iz + 1, seed);
        int g = Noise3.grad(ix, iy + 1, iz + 1, seed);
        int h = Noise3.grad(ix + 1, iy + 1, iz + 1, seed);
        float va = GRAD[a] * fx + GRAD[a + 1] * fy + GRAD[a + 2] * fz;
        float vb = GRAD[b] * (fx - 1.0f) + GRAD[b + 1] * fy + GRAD[b + 2] * fz;
        float vc = GRAD[c] * fx + GRAD[c + 1] * (fy - 1.0f) + GRAD[c + 2] * fz;
        float vd = GRAD[dd] * (fx - 1.0f) + GRAD[dd + 1] * (fy - 1.0f) + GRAD[dd + 2] * fz;
        float ve = GRAD[e] * fx + GRAD[e + 1] * fy + GRAD[e + 2] * (fz - 1.0f);
        float vf = GRAD[f] * (fx - 1.0f) + GRAD[f + 1] * fy + GRAD[f + 2] * (fz - 1.0f);
        float vg = GRAD[g] * fx + GRAD[g + 1] * (fy - 1.0f) + GRAD[g + 2] * (fz - 1.0f);
        float vh = GRAD[h] * (fx - 1.0f) + GRAD[h + 1] * (fy - 1.0f) + GRAD[h + 2] * (fz - 1.0f);
        float k1 = vb - va;
        float k2 = vc - va;
        float k3 = ve - va;
        float k4 = va - vb - vc + vd;
        float k5 = va - vc - ve + vg;
        float k6 = va - vb - ve + vf;
        float k7 = -va + vb + vc - vd + ve - vf - vg + vh;
        float value = va + ux * k1 + uy * k2 + uz * k3 + ux * uy * k4 + uy * uz * k5 + uz * ux * k6 + ux * uy * uz * k7;
        if (d != null) {
            for (int axis = 0; axis < 3; ++axis) {
                float ga = GRAD[a + axis];
                float gb = GRAD[b + axis];
                float gc = GRAD[c + axis];
                float gd = GRAD[dd + axis];
                float ge = GRAD[e + axis];
                float gf = GRAD[f + axis];
                float gg = GRAD[g + axis];
                float gh = GRAD[h + axis];
                d[o + axis] = ga + ux * (gb - ga) + uy * (gc - ga) + uz * (ge - ga) + ux * uy * (ga - gb - gc + gd) + uy * uz * (ga - gc - ge + gg) + uz * ux * (ga - gb - ge + gf) + ux * uy * uz * (-ga + gb + gc - gd + ge - gf - gg + gh);
            }
            int n = o;
            d[n] = d[n] + dux * (k1 + uy * k4 + uz * k6 + uy * uz * k7);
            int n2 = o + 1;
            d[n2] = d[n2] + duy * (k2 + uz * k5 + ux * k4 + uz * ux * k7);
            int n3 = o + 2;
            d[n3] = d[n3] + duz * (k3 + ux * k6 + uy * k5 + ux * uy * k7);
        }
        return value;
    }

    public static void curl(float x, float y, float z, int seed, float[] out) {
        Noise3.noise(x, y, z, seed, D, 0);
        Noise3.noise(x + 31.7f, y - 12.9f, z + 7.3f, seed + 101, D, 3);
        Noise3.noise(x - 19.1f, y + 45.2f, z - 23.8f, seed + 211, D, 6);
        out[0] = D[7] - D[5];
        out[1] = D[2] - D[6];
        out[2] = D[3] - D[1];
    }

    private static int floor(float v) {
        int i = (int)v;
        return v < (float)i ? i - 1 : i;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.render.material;

import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;

final class MatcapPainter {
    static final int SIZE = 512;
    private static final float KX;
    private static final float KY;
    private static final float KZ;
    private static final float FX;
    private static final float FY;
    private static final float FZ;
    private static final float TOON_SHADOW = 0.42f;
    private static final float TOON_MID = 0.74f;
    private static final float TOON_LIT = 0.97f;
    private static final float TOON_EDGE1 = 0.05f;
    private static final float TOON_EDGE2 = 0.55f;
    private static final ThreadLocal<float[]> ENV;

    private MatcapPainter() {
    }

    static Look look(Material m) {
        Look k = new Look();
        switch (m) {
            case GOLD: {
                return k.base(1.0f, 0.78f, 0.32f).metal(0.22f, 0.9f).rim(0.22f, 1.0f, 0.92f, 0.7f);
            }
            case ROSE_GOLD: {
                return k.base(0.98f, 0.7f, 0.6f).metal(0.24f, 0.9f).rim(0.22f, 1.0f, 0.88f, 0.84f);
            }
            case SILVER: {
                return k.base(0.95f, 0.95f, 0.94f).metal(0.16f, 1.0f).rim(0.2f, 1.0f, 1.0f, 1.0f);
            }
            case CHROME: {
                return k.base(0.93f, 0.95f, 0.97f).metal(0.012f, 1.25f).rim(0.18f, 0.95f, 0.98f, 1.0f);
            }
            case BRASS: {
                return k.base(0.88f, 0.7f, 0.36f).metal(0.42f, 0.7f).rim(0.2f, 1.0f, 0.92f, 0.7f);
            }
            case BRONZE: {
                return k.base(0.8f, 0.5f, 0.3f).metal(0.36f, 0.75f).rim(0.2f, 1.0f, 0.86f, 0.7f);
            }
            case IRON: {
                return k.base(0.66f, 0.67f, 0.69f).metal(0.62f, 0.5f).rim(0.22f, 0.92f, 0.95f, 1.0f);
            }
            case OBSIDIAN: {
                k.base(0.13f, 0.12f, 0.15f).dielectric(0.04f, 1.15f, 1.25f).rim(0.32f, 0.8f, 0.82f, 0.93f).sheen(0.22f, 0.64f, 0.5f, 0.8f);
                k.ambient = 0.05f;
                return k;
            }
            case PEARL: {
                k.base(0.96f, 0.95f, 0.93f).dielectric(0.45f, 0.35f, 0.55f).rim(0.18f, 1.0f, 1.0f, 1.0f);
                k.iridescence = 0.55f;
                return k;
            }
            case JADE: {
                k.base(0.38f, 0.72f, 0.54f).dielectric(0.32f, 0.6f, 0.55f).rim(0.16f, 0.86f, 1.0f, 0.9f);
                k.subsurface = 0.75f;
                return k;
            }
        }
        return MatcapPainter.look(Finish.SATIN);
    }

    static Look look(Finish f) {
        Look k = new Look();
        switch (f) {
            case METALLIC: {
                k.metal(0.38f, 0.95f).rim(0.3f, 1.0f, 1.0f, 1.0f);
                k.whiteSpec = true;
                return k;
            }
            case MATTE: {
                k.dielectric(1.0f, 0.0f, 0.04f).rim(0.08f, 1.0f, 1.0f, 1.0f);
                k.ambient = 0.2f;
                return k;
            }
            case GLASS: {
                k.dielectric(0.03f, 1.1f, 1.35f).rim(0.5f, 1.0f, 1.0f, 1.0f);
                k.ambient = 0.08f;
                return k;
            }
            case PEARLESCENT: {
                k.dielectric(0.4f, 0.45f, 0.5f).rim(0.2f, 1.0f, 1.0f, 1.0f);
                k.iridescence = 0.6f;
                return k;
            }
            case TOON: {
                k.toon = true;
                k.rim = 0.0f;
                return k;
            }
        }
        return k.dielectric(0.5f, 0.35f, 0.35f).rim(0.18f, 1.0f, 1.0f, 1.0f);
    }

    static int[] paint(Look k, int size, boolean tintable) {
        int[] px = new int[size * size];
        float[] out = new float[6];
        for (int y = 0; y < size; ++y) {
            float ny = ((float)y + 0.5f) / (float)size * 2.0f - 1.0f;
            for (int x = 0; x < size; ++x) {
                float nx = ((float)x + 0.5f) / (float)size * 2.0f - 1.0f;
                float sx = nx;
                float sy = ny;
                float d2 = sx * sx + sy * sy;
                if (d2 > 0.996f) {
                    float s = (float)(0.998 / Math.sqrt(d2));
                    d2 = (sx *= s) * sx + (sy *= s) * sy;
                }
                float nz = (float)Math.sqrt(Math.max(0.0f, 1.0f - d2));
                if (k.toon) {
                    MatcapPainter.toon(sx, sy, nz, 2.0f / (float)size, out);
                } else {
                    MatcapPainter.shade(k, sx, sy, nz, out);
                }
                float r = out[0] + out[3];
                float g = out[1] + out[4];
                float b = out[2] + out[5];
                int a = 255;
                if (tintable) {
                    float tinted = MatcapPainter.lum(out[0], out[1], out[2]);
                    float white = MatcapPainter.lum(out[3], out[4], out[5]);
                    a = Math.round(255.0f * MatcapPainter.clamp01(tinted / Math.max(1.0E-4f, tinted + white)));
                }
                px[y * size + x] = a << 24 | MatcapPainter.encode(r) << 16 | MatcapPainter.encode(g) << 8 | MatcapPainter.encode(b);
            }
        }
        return px;
    }

    private static void shade(Look k, float nx, float ny, float nz, float[] out) {
        float wr;
        float wg;
        float wb;
        float tb;
        float tg;
        float tr;
        float rx = 2.0f * nz * nx;
        float ry = 2.0f * nz * ny;
        float rz = 2.0f * nz * nz - 1.0f;
        float graze = 1.0f - nz;
        float g2 = graze * graze;
        float g5 = g2 * g2 * graze;
        float f0 = 0.04f + 0.96f * k.metal;
        float fresnel = f0 + (1.0f - f0) * g5;
        float[] e = ENV.get();
        MatcapPainter.env(rx, ry, rz, k.rough, e);
        float er = e[0];
        float eg = e[1];
        float eb = e[2];
        float wrap = k.subsurface * 0.6f;
        float key = Math.max(0.0f, (nx * KX + ny * KY + nz * KZ + wrap) / (1.0f + wrap));
        float fill = Math.max(0.0f, (nx * FX + ny * FY + nz * FZ + wrap) / (1.0f + wrap));
        float diffuse = k.ambient + 0.84f * key + 0.2f * fill;
        float rdl = Math.max(0.0f, rx * KX + ry * KY + rz * KZ);
        float shininess = 8.0f + 700.0f * MatcapPainter.cube(1.0f - k.rough);
        float spec = (float)Math.pow(rdl, shininess) * k.spec * (1.0f + 1.6f * (1.0f - k.rough) * (1.0f - k.rough));
        if (k.metal >= 0.5f) {
            float refl = k.env * (0.12f + 0.88f * fresnel);
            tr = k.br * (er * refl + 0.04f * diffuse);
            tg = k.bg * (eg * refl + 0.04f * diffuse);
            tb = k.bb * (eb * refl + 0.04f * diffuse);
            if (k.whiteSpec) {
                wg = wb = spec;
                wr = wb;
            } else {
                tr += k.br * spec;
                tg += k.bg * spec;
                tb += k.bb * spec;
                wg = wb = spec * 0.22f;
                wr = wb;
            }
        } else {
            float keep = 1.0f - fresnel * Math.min(1.0f, k.env) * 0.6f;
            tr = k.br * diffuse * keep;
            tg = k.bg * diffuse * keep;
            tb = k.bb * diffuse * keep;
            float refl = fresnel * k.env;
            wr = er * refl + spec;
            wg = eg * refl + spec;
            wb = eb * refl + spec;
            if (k.subsurface > 0.0f) {
                float core = k.subsurface * 0.32f * nz * nz;
                tr += k.br * core * 1.6f;
                tg += k.bg * core * 1.6f;
                tb += k.bb * core * 1.6f;
            }
        }
        float rim = k.rim * g2 * graze;
        wr += k.rimR * rim;
        wg += k.rimG * rim;
        wb += k.rimB * rim;
        if (k.iridescence > 0.0f) {
            float hue = 0.58f + graze * 1.05f + ny * 0.12f;
            float a = k.iridescence * (float)Math.pow(graze, 1.6) * 0.75f;
            wr += a * MatcapPainter.rainbow(hue);
            wg += a * MatcapPainter.rainbow(hue - 0.33333334f);
            wb += a * MatcapPainter.rainbow(hue - 0.6666667f);
        }
        if (k.sheen > 0.0f) {
            float a = k.sheen * g2;
            wr += k.sheenR * a;
            wg += k.sheenG * a;
            wb += k.sheenB * a;
        }
        out[0] = tr;
        out[1] = tg;
        out[2] = tb;
        out[3] = wr;
        out[4] = wg;
        out[5] = wb;
    }

    private static void toon(float nx, float ny, float nz, float pixel, float[] out) {
        float key = nx * KX + ny * KY + nz * KZ;
        float aa = pixel * 1.5f;
        float b1 = MatcapPainter.smooth(0.05f - aa, 0.05f + aa, key);
        float b2 = MatcapPainter.smooth(0.55f - aa, 0.55f + aa, key);
        float tone = 0.42f + 0.32000002f * b1 + 0.23000002f * b2;
        float rx = 2.0f * nz * nx;
        float ry = 2.0f * nz * ny;
        float rz = 2.0f * nz * nz - 1.0f;
        float rdl = rx * KX + ry * KY + rz * KZ;
        float hi = MatcapPainter.smooth(0.965f - aa * 2.0f, 0.965f + aa * 2.0f, rdl);
        float lit = MatcapPainter.decode(tone) * (1.0f - hi);
        float white = MatcapPainter.decode(0.985f) * hi;
        out[1] = out[2] = lit;
        out[0] = out[2];
        out[4] = out[5] = white;
        out[3] = out[5];
    }

    private static float decode(float screen) {
        double t = Math.pow(Math.min(0.995, Math.max(0.0, (double)screen)), 2.2);
        return (float)(-Math.log(1.0 - t) / 1.3);
    }

    private static void env(float rx, float ry, float rz, float rough, float[] o) {
        float up = MatcapPainter.smooth(0.0f, 0.8f, ry);
        float skyR = MatcapPainter.lerp(1.0f, 0.36f, up);
        float skyG = MatcapPainter.lerp(1.04f, 0.52f, up);
        float skyB = MatcapPainter.lerp(1.1f, 0.92f, up);
        float down = MatcapPainter.smooth(0.0f, -0.7f, ry);
        float gR = MatcapPainter.lerp(0.34f, 0.05f, down);
        float gG = MatcapPainter.lerp(0.3f, 0.045f, down);
        float gB = MatcapPainter.lerp(0.26f, 0.042f, down);
        float w = 0.012f + 0.75f * rough;
        float t = MatcapPainter.smooth(-w, w, ry);
        float r = MatcapPainter.lerp(gR, skyR, t);
        float g = MatcapPainter.lerp(gG, skyG, t);
        float b = MatcapPainter.lerp(gB, skyB, t);
        float bw = 0.03f + 0.4f * rough;
        float band = (float)Math.exp(-(ry / bw) * (ry / bw)) * 0.45f / (1.0f + 8.0f * rough);
        float sx = rx + 0.45f;
        float sy = ry - 0.52f;
        float spread = 1.0f + 9.0f * rough;
        float window = (float)Math.exp(-(sx * sx / (0.022f * spread) + sy * sy / (0.04f * spread))) * 1.15f / (1.0f + 2.5f * rough);
        float behind = 0.88f + 0.12f * (1.0f - Math.max(0.0f, rz));
        o[0] = (r + band + window) * behind;
        o[1] = (g + band + window) * behind;
        o[2] = (b + band * 1.05f + window) * behind;
    }

    private static float rainbow(float h) {
        h -= (float)Math.floor(h);
        return 0.5f + 0.5f * (float)Math.cos((double)h * Math.PI * 2.0);
    }

    private static int encode(float c) {
        float t = 1.0f - (float)Math.exp(-1.3f * Math.max(0.0f, c));
        return Math.round(255.0f * (float)Math.pow(t, 0.45454545454545453));
    }

    private static float lum(float r, float g, float b) {
        return 0.2126f * r + 0.7152f * g + 0.0722f * b;
    }

    private static float cube(float v) {
        return v * v * v;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float smooth(float e0, float e1, float x) {
        float t = MatcapPainter.clamp01((x - e0) / (e1 - e0));
        return t * t * (3.0f - 2.0f * t);
    }

    private static float clamp01(float v) {
        return v < 0.0f ? 0.0f : (v > 1.0f ? 1.0f : v);
    }

    private static float[] unit(float x, float y, float z) {
        float l = (float)Math.sqrt(x * x + y * y + z * z);
        return new float[]{x / l, y / l, z / l};
    }

    static {
        float[] k = MatcapPainter.unit(0.38f, 0.78f, 0.5f);
        KX = k[0];
        KY = k[1];
        KZ = k[2];
        float[] f = MatcapPainter.unit(-0.75f, 0.08f, 0.66f);
        FX = f[0];
        FY = f[1];
        FZ = f[2];
        ENV = new ThreadLocal<float[]>(){

            @Override
            protected float[] initialValue() {
                return new float[3];
            }
        };
    }

    static final class Look {
        float br = 1.0f;
        float bg = 1.0f;
        float bb = 1.0f;
        float metal;
        float rough = 0.3f;
        float spec = 0.6f;
        float env = 1.0f;
        float rim = 0.25f;
        float rimR = 1.0f;
        float rimG = 1.0f;
        float rimB = 1.0f;
        float ambient = 0.16f;
        float iridescence;
        float subsurface;
        float sheen;
        float sheenR;
        float sheenG;
        float sheenB;
        boolean whiteSpec;
        boolean toon;

        Look() {
        }

        Look base(float r, float g, float b) {
            this.br = Look.linear(r);
            this.bg = Look.linear(g);
            this.bb = Look.linear(b);
            return this;
        }

        Look metal(float rough, float spec) {
            this.metal = 1.0f;
            this.rough = rough;
            this.spec = spec;
            return this;
        }

        Look dielectric(float rough, float spec, float env) {
            this.metal = 0.0f;
            this.rough = rough;
            this.spec = spec;
            this.env = env;
            return this;
        }

        Look rim(float amount, float r, float g, float b) {
            this.rim = amount;
            this.rimR = Look.linear(r);
            this.rimG = Look.linear(g);
            this.rimB = Look.linear(b);
            return this;
        }

        Look sheen(float amount, float r, float g, float b) {
            this.sheen = amount;
            this.sheenR = Look.linear(r);
            this.sheenG = Look.linear(g);
            this.sheenB = Look.linear(b);
            return this;
        }

        private static float linear(float srgb) {
            return (float)Math.pow(Math.max(0.0f, srgb), 2.2);
        }
    }
}


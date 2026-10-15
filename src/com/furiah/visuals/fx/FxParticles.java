/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx;

import com.furiah.visuals.fx.Anchor;
import com.furiah.visuals.fx.Breeze;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.MiniMesh;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;

public final class FxParticles {
    public static final int GLOW = 0;
    public static final int SPARK = 1;
    public static final int STREAK = 2;
    public static final int MOTE = 3;
    public static final int ICON = 4;
    public static final int SPARKLE = 5;
    public static final int DROPLET = 6;
    public static final int EMBER = 7;
    public static final int DUST = 8;
    public static final int FLUTTER = 9;
    public static final int CUBE = 10;
    public static final int SHARD = 11;
    public static final int SPECK = 12;
    public static final int POP = 1;
    public static final int TWINKLE = 2;
    public static final int SETTLE = 4;
    public static final int SOLID = 8;
    private static final int SETTLED = 65536;
    private static final int SHAPE_FLOATS = 12;
    private final int capacity;
    private int count;
    private int recycle;
    private int cur;
    private final double[] x;
    private final double[] y;
    private final double[] z;
    private final double[] ground;
    private final float[] vx;
    private final float[] vy;
    private final float[] vz;
    private final float[] age;
    private final float[] life;
    private final float[] size;
    private final float[] endSize;
    private final float[] gravity;
    private final float[] drag;
    private final float[] rot;
    private final float[] spin;
    private final float[] ax;
    private final float[] ay;
    private final float[] az;
    private final float[] restitution;
    private final float[] follow;
    private final float[] colorT;
    private final float[] colorTo;
    private final float[] alpha;
    private final float[] fadeIn;
    private final float[] fadeOut;
    private final float[] swayAmp;
    private final float[] swayPhase;
    private final float[] hot;
    private final float[] wind;
    public boolean preview;
    private final float[] windNow = new float[3];
    private final int[] kind;
    private final int[] color;
    private final int[] flags;
    private final int[] bounces;
    private final int[] texture;
    private final ColorSetting[] source;
    private final Anchor[] anchor;
    private final float[] shape;
    private double colorTime;
    private static final int[] TEXTURES = new int[8];
    private int textureCount;
    private static final double[] CORNER = new double[12];

    public FxParticles(int capacity, boolean preview) {
        this(capacity);
        this.preview = preview;
    }

    public FxParticles(int capacity) {
        this.capacity = capacity;
        this.x = new double[capacity];
        this.y = new double[capacity];
        this.z = new double[capacity];
        this.ground = new double[capacity];
        this.vx = new float[capacity];
        this.vy = new float[capacity];
        this.vz = new float[capacity];
        this.age = new float[capacity];
        this.life = new float[capacity];
        this.size = new float[capacity];
        this.endSize = new float[capacity];
        this.gravity = new float[capacity];
        this.drag = new float[capacity];
        this.rot = new float[capacity];
        this.spin = new float[capacity];
        this.ax = new float[capacity];
        this.ay = new float[capacity];
        this.az = new float[capacity];
        this.restitution = new float[capacity];
        this.follow = new float[capacity];
        this.colorT = new float[capacity];
        this.colorTo = new float[capacity];
        this.alpha = new float[capacity];
        this.fadeIn = new float[capacity];
        this.fadeOut = new float[capacity];
        this.swayAmp = new float[capacity];
        this.swayPhase = new float[capacity];
        this.hot = new float[capacity];
        this.wind = new float[capacity];
        this.kind = new int[capacity];
        this.color = new int[capacity];
        this.flags = new int[capacity];
        this.bounces = new int[capacity];
        this.texture = new int[capacity];
        this.source = new ColorSetting[capacity];
        this.anchor = new Anchor[capacity];
        this.shape = new float[capacity * 12];
    }

    public FxParticles spawn(int kind, double px, double py, double pz, float velX, float velY, float velZ, float life, float size) {
        int i;
        if (this.count < this.capacity) {
            i = this.count++;
        } else {
            i = this.recycle;
            this.recycle = (this.recycle + 1) % this.capacity;
        }
        this.cur = i;
        this.kind[i] = kind;
        this.x[i] = px;
        this.y[i] = py;
        this.z[i] = pz;
        this.vx[i] = velX;
        this.vy[i] = velY;
        this.vz[i] = velZ;
        this.age[i] = 0.0f;
        this.life[i] = Math.max(0.03f, life);
        this.size[i] = size;
        this.endSize[i] = size;
        this.gravity[i] = 0.0f;
        this.drag[i] = 0.0f;
        this.rot[i] = 0.0f;
        this.spin[i] = 0.0f;
        this.ax[i] = 0.0f;
        this.ay[i] = 1.0f;
        this.az[i] = 0.0f;
        this.ground[i] = Double.NaN;
        this.bounces[i] = 0;
        this.restitution[i] = 0.4f;
        this.anchor[i] = null;
        this.follow[i] = 0.0f;
        this.source[i] = null;
        this.colorT[i] = 0.0f;
        this.colorTo[i] = Float.NaN;
        this.color[i] = -1;
        this.alpha[i] = 1.0f;
        this.fadeIn[i] = 0.06f;
        this.fadeOut[i] = 0.55f;
        this.swayAmp[i] = 0.0f;
        this.swayPhase[i] = 0.0f;
        this.hot[i] = 0.0f;
        this.wind[i] = 0.0f;
        this.flags[i] = 0;
        this.texture[i] = 0;
        return this;
    }

    public FxParticles wind(float weight) {
        this.wind[this.cur] = weight;
        return this;
    }

    public FxParticles end(float endSize) {
        this.endSize[this.cur] = endSize;
        return this;
    }

    public FxParticles gravity(float g) {
        this.gravity[this.cur] = g;
        return this;
    }

    public FxParticles drag(float d) {
        this.drag[this.cur] = d;
        return this;
    }

    public FxParticles color(ColorSetting setting, float t) {
        this.source[this.cur] = setting;
        this.colorT[this.cur] = t;
        return this;
    }

    public FxParticles color(int argb) {
        this.source[this.cur] = null;
        this.color[this.cur] = argb;
        return this;
    }

    public FxParticles colorAge(float t) {
        this.colorTo[this.cur] = t;
        return this;
    }

    public FxParticles alpha(float a) {
        this.alpha[this.cur] = a;
        return this;
    }

    public FxParticles hot(float h) {
        this.hot[this.cur] = h;
        return this;
    }

    public FxParticles fade(float in, float outStart) {
        this.fadeIn[this.cur] = in;
        this.fadeOut[this.cur] = outStart;
        return this;
    }

    public FxParticles follow(Anchor a, float weight) {
        this.anchor[this.cur] = a;
        this.follow[this.cur] = weight;
        return this;
    }

    public FxParticles ground(double groundY, int bounces, float restitution) {
        this.ground[this.cur] = groundY;
        this.bounces[this.cur] = bounces;
        this.restitution[this.cur] = restitution;
        return this;
    }

    public FxParticles spin(float rotation, float spin) {
        this.rot[this.cur] = rotation;
        this.spin[this.cur] = spin;
        return this;
    }

    public FxParticles axis(float x, float y, float z) {
        this.ax[this.cur] = x;
        this.ay[this.cur] = y;
        this.az[this.cur] = z;
        return this;
    }

    public FxParticles texture(int tex) {
        this.texture[this.cur] = tex;
        return this;
    }

    public FxParticles delay(float seconds) {
        this.age[this.cur] = -seconds;
        return this;
    }

    public FxParticles flags(int f) {
        int n = this.cur;
        this.flags[n] = this.flags[n] | f;
        return this;
    }

    public FxParticles sway(float amplitude, float phase) {
        this.swayAmp[this.cur] = amplitude;
        this.swayPhase[this.cur] = phase;
        return this;
    }

    public FxParticles shard(float x0, float y0, float x1, float y1, float x2, float y2, double rX, double rY, double rZ, double uX, double uY, double uZ) {
        int o = this.cur * 12;
        this.shape[o] = x0;
        this.shape[o + 1] = y0;
        this.shape[o + 2] = x1;
        this.shape[o + 3] = y1;
        this.shape[o + 4] = x2;
        this.shape[o + 5] = y2;
        this.shape[o + 6] = (float)rX;
        this.shape[o + 7] = (float)rY;
        this.shape[o + 8] = (float)rZ;
        this.shape[o + 9] = (float)uX;
        this.shape[o + 10] = (float)uY;
        this.shape[o + 11] = (float)uZ;
        return this;
    }

    public void update(float dt) {
        if (dt <= 0.0f) {
            return;
        }
        long frame = FxFrame.currentFrame();
        boolean windAsked = false;
        int i = 0;
        while (i < this.count) {
            Anchor a = this.anchor[i];
            if (a != null && this.follow[i] != 0.0f && a.frame == frame) {
                int n = i;
                this.x[n] = this.x[n] + a.dx * (double)this.follow[i];
                int n2 = i;
                this.y[n2] = this.y[n2] + a.dy * (double)this.follow[i];
                int n3 = i;
                this.z[n3] = this.z[n3] + a.dz * (double)this.follow[i];
            }
            if (this.age[i] < 0.0f) {
                int n = i++;
                this.age[n] = this.age[n] + dt;
                continue;
            }
            int n = i;
            this.age[n] = this.age[n] + dt;
            if (this.age[i] >= this.life[i]) {
                this.removeAt(i);
                continue;
            }
            if ((this.flags[i] & 0x10000) != 0) {
                ++i;
                continue;
            }
            int n4 = i;
            this.vy[n4] = this.vy[n4] - this.gravity[i] * dt;
            if (this.drag[i] > 0.0f) {
                float damp = (float)Math.exp(-this.drag[i] * dt);
                int n5 = i;
                this.vx[n5] = this.vx[n5] * damp;
                int n6 = i;
                this.vy[n6] = this.vy[n6] * damp;
                int n7 = i;
                this.vz[n7] = this.vz[n7] * damp;
            }
            if (this.swayAmp[i] != 0.0f) {
                float w = 3.1f + this.swayPhase[i] % 1.0f;
                float s = this.swayAmp[i] * w * (float)Math.cos(this.age[i] * w + this.swayPhase[i]) * dt;
                int n8 = i;
                this.vx[n8] = this.vx[n8] + s * (float)Math.cos(this.swayPhase[i] * 7.3f);
                int n9 = i;
                this.vz[n9] = this.vz[n9] + s * (float)Math.sin(this.swayPhase[i] * 7.3f);
            }
            if (this.wind[i] != 0.0f) {
                if (!windAsked) {
                    Breeze.at(this.x[i], this.y[i], this.z[i], this.preview, this.windNow);
                    windAsked = true;
                }
                int n10 = i;
                this.x[n10] = this.x[n10] + (double)(this.windNow[0] * this.wind[i] * dt);
                int n11 = i;
                this.y[n11] = this.y[n11] + (double)(this.windNow[1] * this.wind[i] * dt);
                int n12 = i;
                this.z[n12] = this.z[n12] + (double)(this.windNow[2] * this.wind[i] * dt);
            }
            int n13 = i;
            this.x[n13] = this.x[n13] + (double)(this.vx[i] * dt);
            int n14 = i;
            this.y[n14] = this.y[n14] + (double)(this.vy[i] * dt);
            int n15 = i;
            this.z[n15] = this.z[n15] + (double)(this.vz[i] * dt);
            int n16 = i;
            this.rot[n16] = this.rot[n16] + this.spin[i] * dt;
            if (!Double.isNaN(this.ground[i]) && this.y[i] < this.ground[i] && this.vy[i] <= 0.0f) {
                if ((this.flags[i] & 4) != 0) {
                    this.y[i] = this.ground[i];
                    this.vz[i] = 0.0f;
                    this.vy[i] = 0.0f;
                    this.vx[i] = 0.0f;
                    int n17 = i;
                    this.flags[n17] = this.flags[n17] | 0x10000;
                } else if (this.bounces[i] > 0) {
                    this.y[i] = this.ground[i] + (this.ground[i] - this.y[i]) * (double)this.restitution[i];
                    this.vy[i] = -this.vy[i] * this.restitution[i];
                    int n18 = i;
                    this.vx[n18] = this.vx[n18] * 0.72f;
                    int n19 = i;
                    this.vz[n19] = this.vz[n19] * 0.72f;
                    int n20 = i;
                    this.spin[n20] = this.spin[n20] * 0.6f;
                    int n21 = i;
                    this.bounces[n21] = this.bounces[n21] - 1;
                } else {
                    this.y[i] = this.ground[i];
                    int n22 = i;
                    this.vx[n22] = this.vx[n22] * 0.2f;
                    int n23 = i;
                    this.vz[n23] = this.vz[n23] * 0.2f;
                    this.vy[i] = 0.0f;
                    this.gravity[i] = 0.0f;
                    this.life[i] = Math.min(this.life[i], this.age[i] + 0.12f);
                }
            }
            ++i;
        }
    }

    private void removeAt(int i) {
        int last;
        if (i == (last = --this.count)) {
            this.anchor[i] = null;
            this.source[i] = null;
            return;
        }
        this.x[i] = this.x[last];
        this.y[i] = this.y[last];
        this.z[i] = this.z[last];
        this.ground[i] = this.ground[last];
        this.vx[i] = this.vx[last];
        this.vy[i] = this.vy[last];
        this.vz[i] = this.vz[last];
        this.age[i] = this.age[last];
        this.life[i] = this.life[last];
        this.size[i] = this.size[last];
        this.endSize[i] = this.endSize[last];
        this.gravity[i] = this.gravity[last];
        this.drag[i] = this.drag[last];
        this.rot[i] = this.rot[last];
        this.spin[i] = this.spin[last];
        this.ax[i] = this.ax[last];
        this.ay[i] = this.ay[last];
        this.az[i] = this.az[last];
        this.restitution[i] = this.restitution[last];
        this.follow[i] = this.follow[last];
        this.colorT[i] = this.colorT[last];
        this.colorTo[i] = this.colorTo[last];
        this.alpha[i] = this.alpha[last];
        this.fadeIn[i] = this.fadeIn[last];
        this.fadeOut[i] = this.fadeOut[last];
        this.swayAmp[i] = this.swayAmp[last];
        this.swayPhase[i] = this.swayPhase[last];
        this.hot[i] = this.hot[last];
        this.wind[i] = this.wind[last];
        this.kind[i] = this.kind[last];
        this.color[i] = this.color[last];
        this.flags[i] = this.flags[last];
        this.bounces[i] = this.bounces[last];
        this.texture[i] = this.texture[last];
        this.source[i] = this.source[last];
        this.anchor[i] = this.anchor[last];
        System.arraycopy(this.shape, last * 12, this.shape, i * 12, 12);
        this.anchor[last] = null;
        this.source[last] = null;
    }

    private int baseColor(int i) {
        ColorSetting s = this.source[i];
        if (s == null) {
            return this.color[i];
        }
        float to = this.colorTo[i];
        return s.getColor(to != to ? this.colorT[i] : this.colorT[i] + (to - this.colorT[i]) * this.lifeT(i), this.colorTime);
    }

    private float lifeT(int i) {
        return Easing.clamp01(this.age[i] / this.life[i]);
    }

    private float fadeAlpha(int i, float t) {
        float in = this.fadeIn[i] <= 0.0f ? 1.0f : Easing.smoothstep(0.0f, this.fadeIn[i], t);
        float out = 1.0f - Easing.smoothstep(this.fadeOut[i], 1.0f, t);
        float a = in * out * this.alpha[i];
        if ((this.flags[i] & 2) != 0) {
            a *= 0.55f + 0.45f * (float)Math.sin(this.age[i] * (17.0f + this.swayPhase[i] * 11.0f) + this.swayPhase[i] * 40.0f);
        }
        return a;
    }

    private float sizeAt(int i, float t) {
        float s = this.size[i] + (this.endSize[i] - this.size[i]) * t;
        if ((this.flags[i] & 1) != 0) {
            s *= Math.max(0.0f, Easing.outBack(Easing.clamp01(t / 0.2f), 2.2f));
        }
        return s;
    }

    private int emberColor(int c, float t) {
        if (t < 0.18f) {
            return ColorUtil.lerp(ColorUtil.core(c), c, t / 0.18f);
        }
        return ColorUtil.shade(c, 1.0f - 0.6f * Easing.smoothstep(0.4f, 1.0f, t));
    }

    public void render(double offX, double offY, double offZ) {
        int k;
        int i;
        int tx;
        int i2;
        if (this.count == 0) {
            return;
        }
        this.colorTime = ColorSetting.clock();
        this.collectTextures();
        RenderState.translucent(false);
        for (i2 = 0; i2 < this.count; ++i2) {
            if (this.kind[i2] != 8 || !this.visible(i2)) continue;
            Vfx.sprite(Textures.SMOKE, this.x[i2] - offX, this.y[i2] - offY, this.z[i2] - offZ, this.size(i2), this.rot[i2], ColorUtil.mulAlpha(this.baseColor(i2), this.alphaOf(i2)));
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            if (this.kind[i2] != 12 || !this.visible(i2)) continue;
            Vfx.sprite(Textures.WHITE, this.x[i2] - offX, this.y[i2] - offY, this.z[i2] - offZ, this.size(i2), this.rot[i2], ColorUtil.mulAlpha(this.baseColor(i2), this.alphaOf(i2)));
        }
        for (tx = 0; tx < this.textureCount; ++tx) {
            for (i = 0; i < this.count; ++i) {
                if (this.kind[i] != 9 || this.texture[i] != TEXTURES[tx] || !this.visible(i)) continue;
                this.drawFlutter(i, this.x[i] - offX, this.y[i] - offY, this.z[i] - offZ, this.size(i), ColorUtil.mulAlpha(this.baseColor(i), this.alphaOf(i)));
            }
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            k = this.kind[i2];
            if (k != 10 && k != 11 || !this.visible(i2)) continue;
            double px = this.x[i2] - offX;
            double py = this.y[i2] - offY;
            double pz = this.z[i2] - offZ;
            MiniMesh.rotation(this.ax[i2], this.ay[i2], this.az[i2], this.rot[i2]);
            if (k == 10) {
                MiniMesh.cubeFaces(px, py, pz, (double)this.size(i2) * 0.5, this.baseColor(i2), this.alphaOf(i2) * 0.9f);
                continue;
            }
            this.placeShard(i2, px, py, pz, this.size(i2));
            MiniMesh.shardFace(this.baseColor(i2), this.alphaOf(i2) * 0.45f);
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            if (this.kind[i2] != 2 || !this.visible(i2)) continue;
            this.streak(i2, offX, offY, offZ, Textures.LINE_GLOW, 1.7f, ColorUtil.mulAlpha(this.baseColor(i2), this.alphaOf(i2) * 0.8f));
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            k = this.kind[i2];
            if (k != 1 && k != 3 && k != 7 || !this.visible(i2)) continue;
            int c = k == 7 ? this.emberColor(this.baseColor(i2), this.lifeT(i2)) : this.baseColor(i2);
            Vfx.sprite(Textures.SPARK, this.x[i2] - offX, this.y[i2] - offY, this.z[i2] - offZ, this.size(i2) * 1.5f, 0.0f, ColorUtil.mulAlpha(c, this.alphaOf(i2) * 0.75f));
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            if (this.kind[i2] != 5 || !this.visible(i2)) continue;
            Vfx.sprite(Textures.SPARKLE, this.x[i2] - offX, this.y[i2] - offY, this.z[i2] - offZ, this.size(i2) * this.twinkle(i2), this.rot[i2], ColorUtil.mulAlpha(this.baseColor(i2), this.alphaOf(i2) * 0.9f));
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            if (this.kind[i2] != 6 || !this.visible(i2)) continue;
            Vfx.sprite(Textures.BUBBLE, this.x[i2] - offX, this.y[i2] - offY, this.z[i2] - offZ, this.size(i2), 0.0f, ColorUtil.mulAlpha(this.baseColor(i2), this.alphaOf(i2) * 0.8f));
        }
        for (tx = 0; tx < this.textureCount; ++tx) {
            for (i = 0; i < this.count; ++i) {
                if (this.kind[i] != 4 || this.texture[i] != TEXTURES[tx] || !this.visible(i)) continue;
                Vfx.sprite(this.texture[i], this.x[i] - offX, this.y[i] - offY, this.z[i] - offZ, this.size(i), this.rot[i], ColorUtil.mulAlpha(this.baseColor(i), this.alphaOf(i)));
            }
        }
        RenderState.additive();
        for (i2 = 0; i2 < this.count; ++i2) {
            float haloA;
            float halo;
            k = this.kind[i2];
            if (k == 8 || k == 9 || k == 11 || k == 2 || k == 12 || !this.visible(i2)) continue;
            float s = this.size(i2);
            float a = this.alphaOf(i2);
            int c = this.baseColor(i2);
            switch (k) {
                case 0: {
                    halo = 1.0f;
                    haloA = 0.9f;
                    break;
                }
                case 1: {
                    halo = 3.2f;
                    haloA = 0.35f;
                    break;
                }
                case 3: {
                    halo = 2.6f;
                    haloA = 0.4f;
                    break;
                }
                case 7: {
                    halo = 3.4f;
                    haloA = 0.35f;
                    c = this.emberColor(c, this.lifeT(i2));
                    break;
                }
                case 10: {
                    halo = 2.8f;
                    haloA = (this.flags[i2] & 8) != 0 ? 0.07f : 0.25f;
                    break;
                }
                case 6: {
                    halo = 2.4f;
                    haloA = 0.25f;
                    break;
                }
                default: {
                    halo = 1.8f;
                    haloA = 0.25f;
                }
            }
            Vfx.sprite(Textures.GLOW, this.x[i2] - offX, this.y[i2] - offY, this.z[i2] - offZ, s * halo, 0.0f, ColorUtil.mulAlpha(c, a * haloA));
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            k = this.kind[i2];
            if (k != 1 && k != 3 && k != 7 && k != 6 || !this.visible(i2)) continue;
            int c = k == 7 ? this.emberColor(this.baseColor(i2), this.lifeT(i2)) : this.baseColor(i2);
            int core = ColorUtil.lerp(Neon.tint(c), -1, this.hot[i2]);
            float s = this.size(i2) * (k == 3 ? 0.7f : (k == 6 ? 0.3f : 0.9f));
            double oy = k == 6 ? (double)this.size(i2) * 0.18 : 0.0;
            Vfx.sprite(Textures.SPARK, this.x[i2] - offX, this.y[i2] - offY + oy, this.z[i2] - offZ, s, 0.0f, ColorUtil.mulAlpha(core, this.alphaOf(i2)));
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            if (this.kind[i2] != 2 || !this.visible(i2)) continue;
            this.streak(i2, offX, offY, offZ, Textures.LINE_GLOW, 3.4f, ColorUtil.mulAlpha(this.baseColor(i2), this.alphaOf(i2) * 0.3f));
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            if (this.kind[i2] != 2 || !this.visible(i2)) continue;
            int core = ColorUtil.lerp(Neon.tint(this.baseColor(i2)), -1, this.hot[i2]);
            this.streak(i2, offX, offY, offZ, Textures.LINE_CORE, 0.55f, ColorUtil.mulAlpha(core, this.alphaOf(i2)));
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            k = this.kind[i2];
            if (k != 10 && k != 11 || !this.visible(i2)) continue;
            double px = this.x[i2] - offX;
            double py = this.y[i2] - offY;
            double pz = this.z[i2] - offZ;
            int c = this.baseColor(i2);
            float s = this.size(i2);
            float a = this.alphaOf(i2);
            MiniMesh.rotation(this.ax[i2], this.ay[i2], this.az[i2], this.rot[i2]);
            if (k == 10) {
                boolean solid = (this.flags[i2] & 8) != 0;
                MiniMesh.cubeEdges(px, py, pz, (double)s * 0.5, solid ? c : Neon.tint(c), a * (solid ? 0.35f : 0.9f), Math.max(0.006, (double)s * 0.08));
                continue;
            }
            this.placeShard(i2, px, py, pz, s);
            float glint = MiniMesh.shardGlint();
            MiniMesh.shardEdges(ColorUtil.lerp(Neon.tint(c), -1, glint), a * (0.6f + 0.4f * glint), 0.012 + 0.01 * (double)glint);
            if (!(glint > 0.05f)) continue;
            Vfx.sprite(Textures.FLARE, MiniMesh.shardCenterX(), MiniMesh.shardCenterY(), MiniMesh.shardCenterZ(), s * 0.9f * glint, this.rot[i2], ColorUtil.mulAlpha(-1, a * glint));
        }
        for (i2 = 0; i2 < this.count; ++i2) {
            if (this.kind[i2] != 5 || !this.visible(i2)) continue;
            Vfx.sprite(Textures.SPARKLE, this.x[i2] - offX, this.y[i2] - offY, this.z[i2] - offZ, this.size(i2) * this.twinkle(i2) * 0.55f, this.rot[i2], ColorUtil.mulAlpha(Neon.tint(this.baseColor(i2)), this.alphaOf(i2)));
        }
        for (tx = 0; tx < this.textureCount; ++tx) {
            for (i = 0; i < this.count; ++i) {
                if (this.kind[i] != 4 || this.texture[i] != TEXTURES[tx] || !this.visible(i)) continue;
                Vfx.sprite(this.texture[i], this.x[i] - offX, this.y[i] - offY, this.z[i] - offZ, this.size(i) * 0.55f, this.rot[i], ColorUtil.mulAlpha(Neon.tint(this.baseColor(i)), this.alphaOf(i) * 0.45f));
            }
        }
    }

    private boolean visible(int i) {
        return this.age[i] >= 0.0f && this.alphaOf(i) > 0.003f;
    }

    private float alphaOf(int i) {
        return this.fadeAlpha(i, this.lifeT(i));
    }

    private float size(int i) {
        return this.sizeAt(i, this.lifeT(i));
    }

    private float twinkle(int i) {
        return 0.75f + 0.25f * (float)Math.sin(this.age[i] * 23.0f + this.swayPhase[i] * 31.0f);
    }

    private void streak(int i, double offX, double offY, double offZ, int tex, float width, int c) {
        double px = this.x[i] - offX;
        double py = this.y[i] - offY;
        double pz = this.z[i] - offZ;
        float speed = (float)Math.sqrt(this.vx[i] * this.vx[i] + this.vy[i] * this.vy[i] + this.vz[i] * this.vz[i]);
        float s = this.size(i);
        float len = Math.min(0.7f, Math.max(s * 1.5f, speed * 0.045f));
        double k = speed > 1.0E-4f ? (double)(len / speed) : 0.0;
        Vfx.line(tex, px, py, pz, px - (double)this.vx[i] * k, py - (double)this.vy[i] * k, pz - (double)this.vz[i] * k, s * width, c, c & 0xFFFFFF);
    }

    private void collectTextures() {
        this.textureCount = 0;
        for (int i = 0; i < this.count; ++i) {
            if (this.kind[i] != 4 && this.kind[i] != 9) continue;
            int t = this.texture[i];
            boolean known = false;
            for (int j = 0; j < this.textureCount; ++j) {
                if (TEXTURES[j] != t) continue;
                known = true;
                break;
            }
            if (known || this.textureCount >= TEXTURES.length) continue;
            FxParticles.TEXTURES[this.textureCount++] = t;
        }
    }

    private void placeShard(int i, double px, double py, double pz, float s) {
        int o = i * 12;
        MiniMesh.placeShard(px, py, pz, this.shape, o, this.shape[o + 6], this.shape[o + 7], this.shape[o + 8], this.shape[o + 9], this.shape[o + 10], this.shape[o + 11], s);
    }

    private void drawFlutter(int i, double px, double py, double pz, float s, int c) {
        int tex = this.texture[i];
        double half = (double)s * 0.5;
        if ((this.flags[i] & 0x10000) != 0) {
            Vfx.flatSprite(tex, px, py + 0.012, pz, half, this.rot[i], c);
            return;
        }
        double yawA = this.rot[i];
        double rock = 0.55 * Math.sin((double)this.age[i] * 5.3 + (double)this.swayPhase[i] * 6.0);
        MiniMesh.rotation(this.ax[i], this.ay[i], this.az[i], rock + 0.6);
        double c1 = Math.cos(yawA);
        double s1 = Math.sin(yawA);
        double ux = c1 * half;
        double uz = s1 * half;
        double vxl = -s1 * half;
        double vzl = c1 * half;
        double[] corner = CORNER;
        FxParticles.corner(ux, 0.0, uz, vxl, 0.0, vzl, -1, -1, 0);
        FxParticles.corner(ux, 0.0, uz, vxl, 0.0, vzl, 1, -1, 3);
        FxParticles.corner(ux, 0.0, uz, vxl, 0.0, vzl, 1, 1, 6);
        FxParticles.corner(ux, 0.0, uz, vxl, 0.0, vzl, -1, 1, 9);
        Vfx.quadUV(tex, px + corner[0], py + corner[1], pz + corner[2], 0.0, 1.0, c, px + corner[3], py + corner[4], pz + corner[5], 1.0, 1.0, c, px + corner[6], py + corner[7], pz + corner[8], 1.0, 0.0, c, px + corner[9], py + corner[10], pz + corner[11], 0.0, 0.0, c);
    }

    private static void corner(double ux, double uy, double uz, double vx, double vy, double vz, int a, int b, int o) {
        double lx = ux * (double)a + vx * (double)b;
        double ly = uy * (double)a + vy * (double)b;
        double lz = uz * (double)a + vz * (double)b;
        FxParticles.CORNER[o] = MiniMesh.rx(lx, ly, lz);
        FxParticles.CORNER[o + 1] = MiniMesh.ry(lx, ly, lz);
        FxParticles.CORNER[o + 2] = MiniMesh.rz(lx, ly, lz);
    }

    public void clear() {
        for (int i = 0; i < this.count; ++i) {
            this.anchor[i] = null;
            this.source[i] = null;
        }
        this.count = 0;
        this.recycle = 0;
    }

    public boolean isEmpty() {
        return this.count == 0;
    }

    public int size() {
        return this.count;
    }
}


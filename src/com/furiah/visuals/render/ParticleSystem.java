/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.render;

import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;

public final class ParticleSystem {
    public static final int GLOW = 0;
    public static final int SPARK = 1;
    public static final int HEART = 2;
    public static final int STAR = 3;
    private final int capacity;
    private int count;
    private int recycle;
    private final double[] x;
    private final double[] y;
    private final double[] z;
    private final float[] vx;
    private final float[] vy;
    private final float[] vz;
    private final float[] age;
    private final float[] life;
    private final float[] size;
    private final float[] endSize;
    private final float[] drag;
    private final float[] gravity;
    private final float[] rot;
    private final float[] spin;
    private final float[] sway;
    private final float[] swayFreq;
    private final float[] phase;
    private final int[] color;
    private final int[] kind;

    public ParticleSystem(int capacity) {
        this.capacity = capacity;
        this.x = new double[capacity];
        this.y = new double[capacity];
        this.z = new double[capacity];
        this.vx = new float[capacity];
        this.vy = new float[capacity];
        this.vz = new float[capacity];
        this.age = new float[capacity];
        this.life = new float[capacity];
        this.size = new float[capacity];
        this.endSize = new float[capacity];
        this.drag = new float[capacity];
        this.gravity = new float[capacity];
        this.rot = new float[capacity];
        this.spin = new float[capacity];
        this.sway = new float[capacity];
        this.swayFreq = new float[capacity];
        this.phase = new float[capacity];
        this.color = new int[capacity];
        this.kind = new int[capacity];
    }

    public void spawn(int kind, double px, double py, double pz, float velX, float velY, float velZ, float life, float size, float endSize, int color, float gravity, float drag, float swayAmp, float seed) {
        int i;
        if (this.count < this.capacity) {
            i = this.count++;
        } else {
            i = this.recycle;
            this.recycle = (this.recycle + 1) % this.capacity;
        }
        this.kind[i] = kind;
        this.x[i] = px;
        this.y[i] = py;
        this.z[i] = pz;
        this.vx[i] = velX;
        this.vy[i] = velY;
        this.vz[i] = velZ;
        this.age[i] = 0.0f;
        this.life[i] = Math.max(0.05f, life);
        this.size[i] = size;
        this.endSize[i] = endSize;
        this.color[i] = color;
        this.gravity[i] = gravity;
        this.drag[i] = drag;
        this.sway[i] = swayAmp;
        this.swayFreq[i] = 1.6f + seed * 7.31f % 1.0f * 1.4f;
        this.phase[i] = seed * ((float)Math.PI * 2);
        this.rot[i] = (seed * 3.17f % 1.0f - 0.5f) * 0.6f;
        this.spin[i] = (seed * 5.71f % 1.0f - 0.5f) * 1.2f;
    }

    public void update(float dt) {
        if (dt <= 0.0f) {
            return;
        }
        int i = 0;
        while (i < this.count) {
            int n = i;
            this.age[n] = this.age[n] + dt;
            if (this.age[i] >= this.life[i]) {
                this.removeAt(i);
                continue;
            }
            int n2 = i;
            this.vy[n2] = this.vy[n2] + this.gravity[i] * dt;
            if (this.drag[i] > 0.0f) {
                float damp = (float)Math.exp(-this.drag[i] * dt);
                int n3 = i;
                this.vx[n3] = this.vx[n3] * damp;
                int n4 = i;
                this.vy[n4] = this.vy[n4] * damp;
                int n5 = i;
                this.vz[n5] = this.vz[n5] * damp;
            }
            int n6 = i;
            this.x[n6] = this.x[n6] + (double)(this.vx[i] * dt);
            int n7 = i;
            this.y[n7] = this.y[n7] + (double)(this.vy[i] * dt);
            int n8 = i;
            this.z[n8] = this.z[n8] + (double)(this.vz[i] * dt);
            int n9 = i;
            this.rot[n9] = this.rot[n9] + this.spin[i] * dt;
            ++i;
        }
    }

    private void removeAt(int i) {
        int last;
        if (i == (last = --this.count)) {
            return;
        }
        this.kind[i] = this.kind[last];
        this.x[i] = this.x[last];
        this.y[i] = this.y[last];
        this.z[i] = this.z[last];
        this.vx[i] = this.vx[last];
        this.vy[i] = this.vy[last];
        this.vz[i] = this.vz[last];
        this.age[i] = this.age[last];
        this.life[i] = this.life[last];
        this.size[i] = this.size[last];
        this.endSize[i] = this.endSize[last];
        this.color[i] = this.color[last];
        this.gravity[i] = this.gravity[last];
        this.drag[i] = this.drag[last];
        this.sway[i] = this.sway[last];
        this.swayFreq[i] = this.swayFreq[last];
        this.phase[i] = this.phase[last];
        this.rot[i] = this.rot[last];
        this.spin[i] = this.spin[last];
    }

    public void render(double offX, double offY, double offZ) {
        if (this.count == 0) {
            return;
        }
        RenderState.additive();
        for (int pass = 0; pass < 5; ++pass) {
            block7: for (int i = 0; i < this.count; ++i) {
                int k = this.kind[i];
                float t = this.age[i] / this.life[i];
                float a = Easing.smoothstep(0.0f, 0.12f, t) * (1.0f - Easing.smoothstep(0.45f, 1.0f, t));
                if (a <= 0.003f) continue;
                float s = this.size[i] + (this.endSize[i] - this.size[i]) * t;
                float wob = this.sway[i] == 0.0f ? 0.0f : this.sway[i] * (float)Math.sin(this.age[i] * this.swayFreq[i] + this.phase[i]);
                double px = this.x[i] - offX + (double)wob * Math.cos(this.phase[i]);
                double py = this.y[i] - offY;
                double pz = this.z[i] - offZ + (double)wob * Math.sin(this.phase[i]);
                int c = this.color[i];
                switch (pass) {
                    case 0: {
                        Vfx.sprite(Textures.GLOW, px, py, pz, s * (k == 1 ? 3.2f : (k == 0 ? 1.0f : 2.3f)), 0.0f, ColorUtil.mulAlpha(c, a * (k == 0 ? 0.9f : 0.33f)));
                        continue block7;
                    }
                    case 1: {
                        if (k != 1) continue block7;
                        Vfx.sprite(Textures.SPARK, px, py, pz, s, 0.0f, ColorUtil.mulAlpha(ColorUtil.core(c), a));
                        continue block7;
                    }
                    case 2: {
                        if (k != 2) continue block7;
                        Vfx.sprite(Textures.HEART, px, py, pz, s, this.rot[i], ColorUtil.mulAlpha(c, a));
                        continue block7;
                    }
                    case 3: {
                        if (k != 3) continue block7;
                        Vfx.sprite(Textures.STAR, px, py, pz, s, this.rot[i], ColorUtil.mulAlpha(c, a));
                        continue block7;
                    }
                    default: {
                        if (k == 2) {
                            Vfx.sprite(Textures.HEART, px, py, pz, s * 0.5f, this.rot[i], ColorUtil.mulAlpha(ColorUtil.core(c), a * 0.55f));
                            continue block7;
                        }
                        if (k != 3) continue block7;
                        Vfx.sprite(Textures.STAR, px, py, pz, s * 0.5f, this.rot[i], ColorUtil.mulAlpha(ColorUtil.core(c), a * 0.55f));
                    }
                }
            }
        }
    }

    public void clear() {
        this.count = 0;
    }

    public boolean isEmpty() {
        return this.count == 0;
    }

    public int size() {
        return this.count;
    }
}


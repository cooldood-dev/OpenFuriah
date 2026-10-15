/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Vec3
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import net.minecraft.util.Vec3;

final class Atmosphere {
    static final int FOG = 0;
    static final int CLOUDS = 1;
    static final int SKY = 2;
    private final float[] r = new float[3];
    private final float[] g = new float[3];
    private final float[] b = new float[3];
    private float strength;
    private float fog = 1.0f;
    private boolean started;
    private final float[] tmp = new float[3];

    Atmosphere() {
    }

    void update(float dt, int fogColor, int cloudColor, int skyColor, float amount, float fogFactor) {
        float k = 1.0f - (float)Math.exp(-dt * 3.2f);
        boolean snap = !this.started || this.strength < 0.002f && amount > 0.0f;
        this.started = true;
        this.glide(0, fogColor, k, snap);
        this.glide(1, cloudColor, k, snap);
        this.glide(2, skyColor, k, snap);
        this.strength += (amount - this.strength) * k;
        this.fog += (fogFactor - this.fog) * k;
        if (Math.abs(this.strength - amount) < 1.0E-4f) {
            this.strength = amount;
        }
        if (Math.abs(this.fog - fogFactor) < 1.0E-4f) {
            this.fog = fogFactor;
        }
    }

    private void glide(int slot, int color, float k, boolean snap) {
        float tr = (float)ColorUtil.red(color) / 255.0f;
        float tg = (float)ColorUtil.green(color) / 255.0f;
        float tb = (float)ColorUtil.blue(color) / 255.0f;
        if (snap) {
            this.r[slot] = tr;
            this.g[slot] = tg;
            this.b[slot] = tb;
        } else {
            int n = slot;
            this.r[n] = this.r[n] + (tr - this.r[slot]) * k;
            int n2 = slot;
            this.g[n2] = this.g[n2] + (tg - this.g[slot]) * k;
            int n3 = slot;
            this.b[n3] = this.b[n3] + (tb - this.b[slot]) * k;
        }
    }

    boolean active() {
        return this.strength > 0.002f;
    }

    float fogFactor() {
        return this.fog;
    }

    boolean fogChanged() {
        return Math.abs(this.fog - 1.0f) > 0.002f;
    }

    void reset() {
        this.strength = 0.0f;
        this.fog = 1.0f;
    }

    void tint(int slot, float cr, float cg, float cb, float[] out, float amount) {
        float lum = 0.2126f * cr + 0.7152f * cg + 0.0722f * cb;
        float tl = Math.max(0.05f, 0.2126f * this.r[slot] + 0.7152f * this.g[slot] + 0.0722f * this.b[slot]);
        float k = lum / tl;
        float tr = Math.min(1.0f, this.r[slot] * k);
        float tg = Math.min(1.0f, this.g[slot] * k);
        float tb = Math.min(1.0f, this.b[slot] * k);
        float s = Easing.clamp01(this.strength * amount);
        out[0] = cr + (tr - cr) * s;
        out[1] = cg + (tg - cg) * s;
        out[2] = cb + (tb - cb) * s;
    }

    Vec3 tint(int slot, Vec3 v, float amount) {
        if (v == null || !this.active()) {
            return v;
        }
        this.tint(slot, (float)v.field_72450_a, (float)v.field_72448_b, (float)v.field_72449_c, this.tmp, amount);
        return new Vec3((double)this.tmp[0], (double)this.tmp[1], (double)this.tmp[2]);
    }
}


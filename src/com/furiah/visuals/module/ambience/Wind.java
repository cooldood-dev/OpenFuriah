/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.fx.Noise3;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.render.Procedural;

final class Wind {
    static final float MAX_SPEED = 9.0f;
    float dirX = 1.0f;
    float dirZ = 0.0f;
    float speed;
    float gust = 1.0f;
    boolean gustStarted;
    double time;
    private float angle;
    private float gustT = -1.0f;
    private float gustLength;
    private float gustPeak;
    private float gustWanted;
    private float turbulence;
    private final Rng rng = new Rng();
    private final float[] curl = new float[3];

    Wind() {
        this.rng.seed(24301);
    }

    void tick(float dt, float fixedDegrees, float strength, float gustFrequency, float gustStrength, float turb) {
        this.time += (double)dt;
        if (Float.isNaN(fixedDegrees)) {
            this.angle = (float)(this.time * 0.012 + 1.6 * (double)Procedural.fbm((float)(this.time * 0.004), 911));
        } else {
            float target = (float)Math.toRadians((double)fixedDegrees - 90.0);
            float diff = (float)Math.atan2(Math.sin(target - this.angle), Math.cos(target - this.angle));
            this.angle += diff * Math.min(1.0f, dt * 1.5f);
        }
        this.dirX = (float)Math.cos(this.angle);
        this.dirZ = (float)Math.sin(this.angle);
        this.gustStarted = false;
        if (this.gustWanted > 0.0f) {
            this.gustT = 0.0f;
            this.gustLength = this.rng.range(2.5f, 5.0f);
            this.gustPeak = this.gustWanted * this.rng.range(0.9f, 1.1f);
            this.gustStarted = true;
            this.gustWanted = 0.0f;
        } else if (this.gustT < 0.0f && gustFrequency > 0.0f && gustStrength > 0.0f) {
            float perSecond = gustFrequency * 0.12f;
            if (this.rng.next() < perSecond * dt) {
                this.gustT = 0.0f;
                this.gustLength = this.rng.range(2.5f, 5.0f);
                this.gustPeak = gustStrength * this.rng.range(0.8f, 1.2f);
                this.gustStarted = true;
            }
        }
        float g = 0.0f;
        if (this.gustT >= 0.0f) {
            this.gustT += dt;
            float up = Math.min(1.0f, this.gustT / 0.9f);
            float down = Math.min(1.0f, Math.max(0.0f, (this.gustLength - this.gustT) / 1.4f));
            g = up * up * (3.0f - 2.0f * up) * down;
            if (this.gustT >= this.gustLength) {
                this.gustT = -1.0f;
            }
        }
        this.gust = 1.0f + 1.6f * this.gustPeak * g;
        this.speed = strength * 9.0f * this.gust;
        this.turbulence = turb;
    }

    void gustNow(float strength) {
        this.gustWanted = Math.max(0.5f, strength);
    }

    float gustAmount() {
        return this.gust <= 1.0f ? 0.0f : Math.min(1.0f, (this.gust - 1.0f) / 1.6f);
    }

    void velocity(double x, double y, double z, float follow, float[] out) {
        float tx = 0.0f;
        float ty = 0.0f;
        float tz = 0.0f;
        if (this.turbulence > 0.0f) {
            Noise3.curl((float)(x * 0.075), (float)(y * 0.11), (float)(z * 0.075 + this.time * 0.09), 4242, this.curl);
            float amp = this.turbulence * (0.8f + 0.25f * this.speed);
            tx = this.curl[0] * amp;
            ty = this.curl[1] * amp * 0.45f;
            tz = this.curl[2] * amp;
        }
        out[0] = (this.dirX * this.speed + tx) * follow;
        out[1] = ty * follow;
        out[2] = (this.dirZ * this.speed + tz) * follow;
    }

    void swirl(double x, double y, double z, float[] out) {
        if (this.turbulence <= 0.0f) {
            out[2] = 0.0f;
            out[1] = 0.0f;
            out[0] = 0.0f;
            return;
        }
        Noise3.curl((float)(x * 0.075), (float)(y * 0.11), (float)(z * 0.075 + this.time * 0.09), 4242, this.curl);
        float amp = this.turbulence * (0.8f + 0.25f * this.speed);
        out[0] = this.curl[0] * amp;
        out[1] = this.curl[1] * amp * 0.45f;
        out[2] = this.curl[2] * amp;
    }

    float compassDegrees() {
        float deg = (float)Math.toDegrees(Math.atan2(this.dirZ, this.dirX)) + 90.0f;
        return (deg % 360.0f + 360.0f) % 360.0f;
    }
}


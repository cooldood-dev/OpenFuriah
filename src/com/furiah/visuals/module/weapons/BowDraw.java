/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

final class BowDraw {
    static final float NOCK = 0.12f;
    static final float SNAP = 0.15f;
    static final float LET_DOWN = 0.2f;
    static final float TREMBLE_AFTER = 1.0f;
    static final int MAX_USE = 72000;
    boolean drawing;
    float drawT;
    float fullT;
    float releaseT = -1.0f;
    float releasedPull;
    boolean fired;
    int lastCount;
    float charge;
    float pluckT = -1.0f;

    BowDraw() {
    }

    static float charge(float useTicks) {
        float f = Math.max(0.0f, useTicks) / 20.0f;
        f = (f * f + f * 2.0f) / 3.0f;
        return Math.min(1.0f, f);
    }

    static boolean fires(int useTicks) {
        return BowDraw.charge(useTicks) >= 0.1f;
    }

    void update(boolean using, int count, float pt, float dt) {
        if (using) {
            if (!this.drawing) {
                this.drawing = true;
                this.drawT = 0.0f;
                this.fullT = 0.0f;
                this.releaseT = -1.0f;
            } else {
                this.drawT += dt;
            }
            this.lastCount = count;
            this.charge = BowDraw.charge(72000.0f - ((float)count - pt + 1.0f));
            this.fullT = this.charge >= 1.0f ? this.fullT + dt : 0.0f;
            return;
        }
        if (this.drawing) {
            this.drawing = false;
            this.releasedPull = this.charge;
            this.fired = BowDraw.fires(72000 - this.lastCount);
            this.releaseT = 0.0f;
        } else if (this.releaseT >= 0.0f) {
            this.releaseT += dt;
            if (this.releaseT > Math.max(0.15f, 0.2f) + 0.4f) {
                this.releaseT = -1.0f;
            }
        }
        this.charge = 0.0f;
    }

    void reset() {
        this.drawing = false;
        this.releaseT = -1.0f;
        this.pluckT = -1.0f;
        this.charge = 0.0f;
        this.drawT = 0.0f;
        this.fullT = 0.0f;
    }

    void pluck() {
        this.pluckT = 0.0f;
    }

    void stepPluck(float dt) {
        if (this.pluckT >= 0.0f) {
            this.pluckT += dt;
            if (this.pluckT > 0.4f) {
                this.pluckT = -1.0f;
            }
        }
    }

    float pluckShake() {
        if (this.pluckT < 0.0f) {
            return 0.0f;
        }
        return 0.035f * (float)Math.exp(-this.pluckT / 0.09f) * (float)Math.sin((double)this.pluckT * 2.0 * Math.PI / (double)0.028f);
    }

    float pull() {
        if (this.drawing) {
            return this.charge;
        }
        if (this.releaseT < 0.0f) {
            return 0.0f;
        }
        if (this.fired) {
            float t = this.releaseT;
            return t >= 0.15f ? 0.0f : -0.05f * (float)Math.exp(-t / 0.045f) * (float)Math.sin((double)t * 2.0 * Math.PI / (double)0.032f);
        }
        return this.releasedPull * (1.0f - BowDraw.smooth(this.releaseT / 0.2f));
    }

    float bend() {
        if (this.drawing) {
            return this.charge;
        }
        if (this.releaseT < 0.0f) {
            return 0.0f;
        }
        if (this.fired) {
            float t = this.releaseT;
            if (t >= 0.15f) {
                return 0.0f;
            }
            float b = this.releasedPull * (float)Math.exp(-t / 0.018f) * (float)Math.cos((double)t * 2.0 * Math.PI / (double)0.06f);
            return Math.max(-0.06f, b);
        }
        return this.pull();
    }

    boolean nocked() {
        if (this.drawing) {
            return this.drawT >= 0.06f;
        }
        return !this.fired && this.releaseT >= 0.0f && this.releaseT < 0.120000005f;
    }

    float handOn() {
        if (this.drawing) {
            return BowDraw.smooth(this.drawT / 0.12f);
        }
        if (this.releaseT < 0.0f) {
            return 0.0f;
        }
        return 1.0f - BowDraw.smooth(this.releaseT / (this.fired ? 0.25f : 0.2f));
    }

    float dip() {
        return this.drawing && this.drawT < 0.12f ? (float)Math.sin(Math.PI * (double)this.drawT / (double)0.12f) : 0.0f;
    }

    float aim() {
        if (this.drawing) {
            return BowDraw.smooth(Math.min(1.0f, this.charge * 1.25f));
        }
        if (this.releaseT < 0.0f) {
            return 0.0f;
        }
        float from = BowDraw.smooth(Math.min(1.0f, this.releasedPull * 1.25f));
        float hold = this.fired ? 0.12f : 0.0f;
        return from * (1.0f - BowDraw.smooth((this.releaseT - hold) / 0.3f));
    }

    float tremble() {
        return this.drawing ? Math.min(1.0f, Math.max(0.0f, (this.fullT - 1.0f) / 1.5f)) : 0.0f;
    }

    private static float smooth(float u) {
        u = Math.max(0.0f, Math.min(1.0f, u));
        return u * u * (3.0f - 2.0f * u);
    }
}


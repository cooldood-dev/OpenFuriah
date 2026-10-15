/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import java.util.Random;

final class Engine {
    private static final float HOLD = 0.25f;
    private static final float FALL = 0.35f;
    static final float CRAWL = 0.12f;
    static final float RACE = 4.6f;
    boolean running = true;
    float throttle;
    float phase;
    private float sinceRev = 10.0f;
    private float sinceStart = 10.0f;
    final float[] shake = new float[3];
    private final Random random = new Random();
    boolean started;
    boolean cut;

    Engine() {
    }

    void rev() {
        if (this.running) {
            this.sinceRev = 0.0f;
        }
    }

    void draw() {
        this.reset();
        this.started = true;
        this.sinceStart = 0.0f;
    }

    void start() {
        if (!this.running) {
            this.running = true;
            this.started = true;
            this.sinceStart = 0.0f;
        }
    }

    void caught() {
        if (!this.running) {
            this.running = true;
            this.sinceStart = -0.3f;
        }
    }

    void stop() {
        if (this.running) {
            this.running = false;
            this.cut = true;
            this.throttle = 0.0f;
        }
    }

    float idleShare() {
        float t = Math.max(0.0f, Math.min(1.0f, (this.sinceStart - 0.35f) / 0.4f));
        return t * t * (3.0f - 2.0f * t);
    }

    void update(float dt, boolean vibration) {
        float amp;
        this.sinceRev += dt;
        this.sinceStart = Math.min(10.0f, this.sinceStart + dt);
        float target = !this.running ? 0.0f : (this.sinceRev < 0.25f ? 1.0f : Math.max(0.0f, 1.0f - (this.sinceRev - 0.25f) / 0.35f));
        this.throttle = target > this.throttle ? Math.min(target, this.throttle + dt / 0.06f) : target;
        float speed = this.running ? 0.12f + 4.48f * this.throttle : 0.0f;
        this.phase = (this.phase + speed * dt) % 1000.0f;
        float f = amp = !this.running || !vibration ? 0.0f : 9.0E-4f + 0.0048f * this.throttle;
        if (dt > 0.0f || amp == 0.0f) {
            this.shake[0] = (this.random.nextFloat() - 0.5f) * 2.0f * amp;
            this.shake[1] = (this.random.nextFloat() - 0.5f) * 2.0f * amp;
            this.shake[2] = (this.random.nextFloat() - 0.5f) * amp;
        }
    }

    void reset() {
        this.running = true;
        this.throttle = 0.0f;
        this.sinceRev = 10.0f;
        this.sinceStart = 10.0f;
        this.started = false;
        this.cut = false;
        this.shake[2] = 0.0f;
        this.shake[1] = 0.0f;
        this.shake[0] = 0.0f;
    }
}


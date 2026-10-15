/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.render;

public final class Easing {
    public static boolean instant;

    private Easing() {
    }

    public static float clamp01(float t) {
        return t < 0.0f ? 0.0f : (t > 1.0f ? 1.0f : t);
    }

    public static float clamp01(double t) {
        return t < 0.0 ? 0.0f : (t > 1.0 ? 1.0f : (float)t);
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static float progress(double t, double start, double end) {
        return Easing.clamp01((t - start) / (end - start));
    }

    public static float inQuad(float t) {
        return t * t;
    }

    public static float outQuad(float t) {
        return 1.0f - (1.0f - t) * (1.0f - t);
    }

    public static float inCubic(float t) {
        return t * t * t;
    }

    public static float outCubic(float t) {
        float u = 1.0f - t;
        return 1.0f - u * u * u;
    }

    public static float inOutCubic(float t) {
        if (t < 0.5f) {
            return 4.0f * t * t * t;
        }
        float u = -2.0f * t + 2.0f;
        return 1.0f - u * u * u / 2.0f;
    }

    public static float outQuart(float t) {
        float u = 1.0f - t;
        return 1.0f - u * u * u * u;
    }

    public static float outQuint(float t) {
        float u = 1.0f - t;
        return 1.0f - u * u * u * u * u;
    }

    public static float outExpo(float t) {
        return t >= 1.0f ? 1.0f : 1.0f - (float)Math.pow(2.0, -10.0f * t);
    }

    public static float inOutSine(float t) {
        return (float)(-(Math.cos(Math.PI * (double)t) - 1.0) / 2.0);
    }

    public static float outBack(float t) {
        return Easing.outBack(t, 1.70158f);
    }

    public static float outBack(float t, float overshoot) {
        float u = t - 1.0f;
        return 1.0f + (overshoot + 1.0f) * u * u * u + overshoot * u * u;
    }

    public static float smoothstep(float edge0, float edge1, float x) {
        float t = Easing.clamp01((x - edge0) / (edge1 - edge0));
        return t * t * (3.0f - 2.0f * t);
    }

    public static float approach(float current, float target, float rate, float dt) {
        if (instant) {
            return target;
        }
        return current + (target - current) * (1.0f - (float)Math.exp(-rate * dt));
    }
}


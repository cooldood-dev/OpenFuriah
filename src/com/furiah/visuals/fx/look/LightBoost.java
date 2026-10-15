/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx.look;

public final class LightBoost {
    private static volatile float amount;

    private LightBoost() {
    }

    public static void set(float a) {
        amount = Math.max(0.0f, Math.min(1.0f, a));
    }

    public static float amount() {
        return amount;
    }

    public static float lift(float light) {
        float a = amount;
        return a <= 0.0f ? light : light + (1.0f - light) * a;
    }
}


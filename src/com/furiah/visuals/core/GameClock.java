/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.core;

import net.minecraft.client.Minecraft;

public final class GameClock {
    private static long ticks;
    private static double now;
    private static float dt;
    private static boolean paused;
    private static long frame;
    private static float partialTicks;

    private GameClock() {
    }

    static void tick(Minecraft mc) {
        if (mc.field_71441_e != null && !mc.func_147113_T()) {
            ++ticks;
        }
    }

    static void frame(Minecraft mc, float partialTicks) {
        ++frame;
        GameClock.partialTicks = partialTicks;
        boolean bl = paused = mc.field_71441_e == null || mc.func_147113_T();
        if (paused) {
            dt = 0.0f;
            return;
        }
        double t = (double)((float)ticks + Math.max(0.0f, Math.min(1.0f, partialTicks))) / 20.0;
        if (Double.isNaN(now)) {
            now = t;
            dt = 0.0f;
            return;
        }
        double d = t - now;
        if (d > 0.0) {
            dt = (float)Math.min(0.5, d);
            now = t;
        } else {
            dt = 0.0f;
        }
    }

    public static double seconds() {
        return Double.isNaN(now) ? 0.0 : now;
    }

    public static long nanos() {
        return Double.isNaN(now) ? 0L : Math.round(now * 1.0E9);
    }

    public static long millis() {
        return Double.isNaN(now) ? 0L : Math.round(now * 1000.0);
    }

    public static float dt() {
        return dt;
    }

    public static boolean paused() {
        return paused;
    }

    public static long frame() {
        return frame;
    }

    public static float partialTicks() {
        return partialTicks;
    }

    static {
        now = Double.NaN;
        paused = true;
    }
}


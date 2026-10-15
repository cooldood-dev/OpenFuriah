/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.Timer
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.mixin.AccessorMinecraft;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;

public final class ClientClock {
    private static final long TICK_NANOS = 50000000L;
    private static long ticks;
    private static long nanos;
    private static boolean timerChecked;
    private static boolean timerReadable;

    private ClientClock() {
    }

    static void tick() {
        ++ticks;
    }

    static void frame(Minecraft mc, float partialTicks) {
        long t;
        float partial = partialTicks;
        Timer timer = ClientClock.timer(mc);
        if (timer != null) {
            partial = timer.field_74279_e;
        }
        if ((t = ticks * 50000000L + (long)(Math.max(0.0f, Math.min(1.0f, partial)) * 5.0E7f)) > nanos) {
            nanos = t;
        }
    }

    private static Timer timer(Minecraft mc) {
        if (!timerChecked) {
            timerChecked = true;
            timerReadable = mc instanceof AccessorMinecraft;
            if (!timerReadable) {
                FuriahsVisuals.LOG.warn("Minecraft's timer is out of reach: while the game is paused, the menus' animations move once a tick");
            }
        }
        return timerReadable ? ((AccessorMinecraft)mc).getFvTimer() : null;
    }

    public static long nanos() {
        return nanos;
    }

    public static long millis() {
        return nanos / 1000000L;
    }

    public static double seconds() {
        return (double)nanos / 1.0E9;
    }
}


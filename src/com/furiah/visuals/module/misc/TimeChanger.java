/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.misc;

import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.ui.UiHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.World;

final class TimeChanger {
    private static final double DAY = 24000.0;
    private static final long GLIDE_NANOS = 1000000000L;
    private final MiscModule misc;
    private Boolean hooked;
    private double shown = Double.NaN;
    private double offset;
    private long glideFrom;
    private boolean wasOn;
    private int wasMinute = -1;
    private World wasWorld;

    TimeChanger(MiscModule misc) {
        this.misc = misc;
    }

    boolean hooked() {
        if (this.hooked == null) {
            this.hooked = UiHooks.installed("celestialAngle", World.class);
        }
        return this.hooked;
    }

    static double ticksOf(int minute) {
        return (double)((minute - 360 + 1440) % 1440) * 1000.0 / 60.0;
    }

    static int minuteOf(double ticks) {
        int m = (int)Math.round(TimeChanger.wrap(ticks) * 60.0 / 1000.0) + 360;
        return (m % 1440 + 1440) % 1440;
    }

    private static double wrap(double t) {
        double r = t % 24000.0;
        return r < 0.0 ? r + 24000.0 : r;
    }

    private static double delta(double a, double b) {
        double d = TimeChanger.wrap(b - a);
        return d > 12000.0 ? d - 24000.0 : d;
    }

    void frame(Minecraft mc, float partialTicks) {
        double target;
        WorldClient w = mc.field_71441_e;
        boolean on = this.misc.timeActive();
        if (w == null || w.field_73011_w == null || w.field_73011_w.func_177502_q() != 0) {
            this.shown = Double.NaN;
            this.wasWorld = w;
            this.wasOn = on;
            return;
        }
        double real = TimeChanger.wrap((double)w.func_72820_D() + (double)partialTicks);
        int minute = this.misc.timeMinute();
        double d = target = on ? TimeChanger.ticksOf(minute) : real;
        if (Double.isNaN(this.shown)) {
            if (!on) {
                this.wasOn = false;
                this.wasWorld = w;
                return;
            }
            this.shown = w == this.wasWorld ? real : target;
            this.wasOn = false;
        }
        long now = GameClock.nanos();
        if (on != this.wasOn || on && minute != this.wasMinute || w != this.wasWorld) {
            this.offset = w == this.wasWorld && this.misc.timeSmooth() ? TimeChanger.delta(target, this.shown) : 0.0;
            this.glideFrom = now;
            this.wasOn = on;
            this.wasMinute = minute;
            this.wasWorld = w;
        }
        double k = this.misc.timeSmooth() ? Math.min(1.0, (double)(now - this.glideFrom) / 1.0E9) : 1.0;
        double ease = k * k * (3.0 - 2.0 * k);
        this.shown = TimeChanger.wrap(target + this.offset * (1.0 - ease));
        if (!on && k >= 1.0) {
            this.shown = Double.NaN;
        }
    }

    float angle(World w) {
        double s = this.shown;
        if (Double.isNaN(s) || w != Minecraft.func_71410_x().field_71441_e) {
            return Float.NaN;
        }
        long t = (long)Math.floor(s);
        return w.field_73011_w.func_76563_a(t, (float)(s - (double)t));
    }

    double shownForTest() {
        return this.shown;
    }
}


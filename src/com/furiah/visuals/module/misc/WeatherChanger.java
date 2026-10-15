/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.client.renderer.EntityRenderer
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.BiomeGenBase
 */
package com.furiah.visuals.module.misc;

import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.ui.UiHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

final class WeatherChanger {
    private static final float FADE_SECONDS = 2.0f;
    private final MiscModule misc;
    private Boolean hooked;
    private Boolean snowHooked;
    private boolean overriding;
    private float rain;
    private float thunder;
    private boolean snow;

    WeatherChanger(MiscModule misc) {
        this.misc = misc;
    }

    boolean hooked() {
        if (this.hooked == null) {
            this.hooked = UiHooks.installed("rainStrength", World.class) && UiHooks.installed("thunderStrength", World.class);
        }
        return this.hooked;
    }

    boolean snowHooked() {
        if (this.snowHooked == null) {
            this.snowHooked = UiHooks.installed("snowFall", EntityRenderer.class);
        }
        return this.snowHooked;
    }

    void frame(Minecraft mc, float partialTicks, float dt) {
        WorldClient w = mc.field_71441_e;
        boolean on = this.misc.weatherActive();
        if (w == null || w.field_73011_w == null || w.field_73011_w.func_177502_q() != 0) {
            this.overriding = false;
            this.snow = false;
            return;
        }
        float realRain = w.func_72867_j(partialTicks);
        float realThunder = w.func_72819_i(partialTicks);
        float targetRain = realRain;
        float targetThunder = realThunder;
        boolean targetSnow = false;
        if (on) {
            float s = this.misc.weatherStrength();
            MiscModule.Weather kind = this.misc.weatherKind();
            targetRain = kind == MiscModule.Weather.CLEAR ? 0.0f : s;
            targetThunder = kind == MiscModule.Weather.THUNDERSTORM ? s : 0.0f;
            boolean bl = targetSnow = kind == MiscModule.Weather.SNOW && this.snowHooked();
        }
        if (!this.overriding) {
            if (!on) {
                return;
            }
            this.overriding = true;
            this.rain = realRain;
            this.thunder = realThunder;
            this.snow = false;
        }
        if (!this.misc.weatherSmooth()) {
            this.rain = targetRain;
            this.thunder = targetThunder;
            this.snow = targetSnow;
        } else if (dt > 0.0f) {
            float step = dt / 2.0f;
            if (this.snow != targetSnow && this.rain > 0.0f) {
                this.rain = Math.max(0.0f, this.rain - step);
            } else {
                this.snow = targetSnow;
                this.rain = WeatherChanger.toward(this.rain, targetRain, step);
            }
            this.thunder = WeatherChanger.toward(this.thunder, targetThunder, step);
        }
        if (!on && !this.snow && Math.abs(this.rain - realRain) < 0.002f && Math.abs(this.thunder - realThunder) < 0.002f) {
            this.overriding = false;
        }
    }

    private static float toward(float v, float target, float step) {
        return v < target ? Math.min(target, v + step) : Math.max(target, v - step);
    }

    float rain(World w) {
        return !this.overriding || w != Minecraft.func_71410_x().field_71441_e ? Float.NaN : this.rain;
    }

    float thunder(World w) {
        return !this.overriding || w != Minecraft.func_71410_x().field_71441_e ? Float.NaN : Math.min(this.thunder, this.rain);
    }

    float temperature(BiomeGenBase biome, BlockPos pos) {
        return this.overriding && this.snow ? 0.0f : biome.func_180626_a(pos);
    }

    float[] stateForTest() {
        return new float[]{this.overriding ? 1.0f : 0.0f, this.rain, this.thunder, this.snow ? 1.0f : 0.0f};
    }
}


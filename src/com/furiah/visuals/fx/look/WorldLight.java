/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 */
package com.furiah.visuals.fx.look;

import com.furiah.visuals.fx.look.NightVisibility;
import com.furiah.visuals.fx.trail.LightCache;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.function.BooleanSupplier;
import net.minecraft.world.World;

public final class WorldLight {
    public final BooleanSetting match;
    public final SliderSetting minimum;
    public final ModeSetting<NightVisibility> night;
    private final LightCache cache = new LightCache();

    public WorldLight(String what, String darkStyles) {
        this(what + " take the light where the effect is (block light and daylight), so gold doesn't glow in a dark cave. Glowing parts stay as bright as ever.", darkStyles, true);
    }

    public WorldLight(String matchDescription, String darkStyles, boolean wholeDescription) {
        final BooleanSetting m = this.match = (BooleanSetting)((BooleanSetting)new BooleanSetting("matchLighting", "Match World Lighting", matchDescription, true).group("Advanced")).keywords("light", "lighting", "dark", "cave", "night", "brightness", "lit");
        this.minimum = (SliderSetting)((SliderSetting)new SliderSetting("minBrightness", "Minimum Brightness", "How dark materials, paper and strokes may get in the dark, so they always stay visible.", 0.0, 100.0, 25.0, 5.0).unit("%").group("Advanced")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return m.get();
            }
        });
        this.night = (ModeSetting)((ModeSetting)new ModeSetting<NightVisibility>("nightVisibility", "Night Visibility for Dark Styles", "Dark styles (" + darkStyles + ") get a faint light rim so they read in the dark. Auto: only where it's dark.", NightVisibility.class, NightVisibility.AUTO).group("Advanced")).keywords("night", "dark", "halo", "rim", "visible", "visibility");
    }

    public void frame(World world, float partialTicks) {
        this.cache.frame(world, partialTicks);
    }

    public float level(World world, double x, double y, double z) {
        return world == null ? 1.0f : WorldLight.levelOf(this.cache.at(world, x, y, z));
    }

    public float light(float level) {
        return WorldLight.light(level, this.match.get(), this.minimum.getFloat() / 100.0f);
    }

    public float night(float level) {
        return WorldLight.night(level, this.night.get());
    }

    public float previewNight() {
        return this.night.get() == NightVisibility.ON ? 1.0f : 0.0f;
    }

    public static float levelOf(float cacheLight) {
        return Easing.clamp01((cacheLight - 0.164f) / 0.836f);
    }

    public static float light(float level, boolean match, float minimum) {
        return match ? minimum + (1.0f - minimum) * level : 1.0f;
    }

    public static float night(float level, NightVisibility mode) {
        switch (mode) {
            case ON: {
                return 1.0f;
            }
            case OFF: {
                return 0.0f;
            }
        }
        return 1.0f - Easing.smoothstep(0.15f, 0.42f, level);
    }
}


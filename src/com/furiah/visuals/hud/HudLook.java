/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.hud;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import net.minecraft.client.Minecraft;

public final class HudLook {
    public final IslandStyle colors = new IslandStyle();
    public boolean background = true;
    public boolean outline;
    public boolean shadow;
    public boolean glass;
    public boolean glint;
    public float radius;
    public int global;
    private static final float ISLAND_RADIUS_PX = 13.0f;

    public void update(Mode mode, boolean customBackground, float customOpacity, float radiusUnits, boolean border, WaterMarkModule.GlassMode glassMode, Glint glintMode, float px, float dt) {
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        double time = ColorSetting.clock();
        boolean same = mode == Mode.SAME;
        this.background = same || customBackground;
        float opacity = same ? wm.lookOpacity() : customOpacity;
        this.colors.colors(FuriahsVisuals.instance.getTheme().get(), wm.lookAccent(time), opacity, dt);
        this.outline = same ? wm.lookOutline() : border;
        this.shadow = wm.lookShadow() && this.background;
        WaterMarkModule.GlassMode g = same ? wm.lookGlass() : glassMode;
        this.glass = this.background && (g == WaterMarkModule.GlassMode.ON || g == WaterMarkModule.GlassMode.AUTO && this.colors.glass);
        this.glint = glintMode == Glint.SAME && wm.glintOn();
        this.radius = same ? 13.0f * (float)Minecraft.func_71410_x().field_71440_d / 1080.0f / px : radiusUnits;
        ColorSetting gc = ColorSetting.getGlobal();
        this.global = gc == null ? this.colors.accent : IslandStyle.readable(gc.getColor(0.0f, time), this.colors.light, this.colors.glass);
    }

    public int bg(float alpha) {
        return ColorUtil.mulAlpha(this.colors.bg, alpha);
    }

    public static enum Glint implements Displayable
    {
        SAME("Same as WaterMark", "The island's glint, in time with it"),
        OFF("Off", "No glint");

        private final String displayName;
        private final String description;

        private Glint(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum Mode implements Displayable
    {
        SAME("Same as WaterMark", "The island's own background, opacity, outline, glass and shadow"),
        CUSTOM("Custom", "Its own background, opacity, corner radius, border and glass");

        private final String displayName;
        private final String description;

        private Mode(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}


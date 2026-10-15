/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.hud;

import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudGlint;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.module.watermark.IslandGlass;
import com.furiah.visuals.render.ColorUtil;
import net.minecraft.client.Minecraft;

public final class HudPanel {
    private static final HudGlint.Shine SHINE = new HudGlint.Shine();

    private HudPanel() {
    }

    private static float units1080(float pixels1080) {
        return pixels1080 * (float)Minecraft.func_71410_x().field_71440_d / 1080.0f / Ui.px;
    }

    public static void background(float x, float y, float w, float h, float r, HudLook look, float alpha) {
        boolean glassDrawn;
        if (alpha <= 0.002f || w <= 0.0f || h <= 0.0f || !look.background) {
            return;
        }
        r = Math.min(r, Math.min(w, h) / 2.0f);
        if (look.shadow) {
            Ui.shadow(x, y + HudPanel.units1080(2.5f), w, h, r, HudPanel.units1080(9.0f), ColorUtil.mulAlpha(look.colors.shadow, (look.colors.light ? 0.35f : 0.6f) * alpha));
        }
        boolean bl = glassDrawn = look.glass && IslandGlass.hasScreen() && IslandGlass.draw(x, y, w, h, r, look.colors.glassTint, look.colors.glassRim, alpha);
        if (!glassDrawn) {
            Ui.roundRect(x, y, w, h, r, look.bg(alpha));
        }
    }

    public static void foreground(float x, float y, float w, float h, float r, HudLook look, float alpha) {
        if (alpha <= 0.002f || w <= 0.0f || h <= 0.0f) {
            return;
        }
        r = Math.min(r, Math.min(w, h) / 2.0f);
        if (look.outline) {
            Ui.outline(x, y, w, h, r, 1.0f / Ui.px, ColorUtil.mulAlpha(look.colors.outline, alpha));
        }
        if (look.glint && look.background) {
            HudPanel.glint(x, y, w, h, r, look.colors.accent, look.global, look.colors.light, alpha);
        }
    }

    public static void glint(float x, float y, float w, float h, float r, int accent, int global, boolean light, float alpha) {
        HudPanel.glint(x, y, w, h, r, accent, global, light, alpha, 1.0f);
    }

    public static void glint(float x, float y, float w, float h, float r, int accent, int global, boolean light, float alpha, float widthScale) {
        float px = Ui.px;
        float cx = (x + w / 2.0f) * px;
        float cy = (y + h / 2.0f + Ui.offsetY) * px;
        if (!HudGlint.shine(cx, cy, w * px, h * px, accent, global, light, widthScale, SHINE)) {
            return;
        }
        int color = ColorUtil.mulAlpha(HudPanel.SHINE.color, alpha);
        Ui.glint(x, y, w, h, r, color, HudPanel.SHINE.band / px, HudPanel.SHINE.halfWidth / px, HudPanel.SHINE.angle, HudPanel.SHINE.trail);
    }
}


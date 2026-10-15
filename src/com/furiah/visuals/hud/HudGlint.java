/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.hud;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.Easing;
import net.minecraft.client.Minecraft;

public final class HudGlint {
    public static Sync sync = Sync.TOGETHER;
    private static final float WAVE_SLOWER = 2.2f;
    public static float progressOverride = Float.NaN;

    private HudGlint() {
    }

    public static boolean shine(float cx, float cy, float w, float h, int accent, int global, boolean light, Shine out) {
        return HudGlint.shine(cx, cy, w, h, accent, global, light, 1.0f, out);
    }

    public static boolean shine(float cx, float cy, float w, float h, int accent, int global, boolean light, float widthScale, Shine out) {
        int color;
        float band;
        WaterMarkModule wm;
        WaterMarkModule waterMarkModule = wm = FuriahsVisuals.instance == null ? null : FuriahsVisuals.instance.getWaterMark();
        if (wm == null || !wm.glintOn()) {
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        float k = (float)mc.field_71440_d / 1080.0f;
        boolean wave = sync == Sync.WAVE;
        float sweep = wm.glintSweep() * (wave ? 2.2f : 1.0f);
        float period = Math.max(wm.glintEvery(), sweep + 0.25f);
        double now = ClientClock.seconds();
        long cycle = (long)Math.floor(now / (double)period);
        float t = (float)(now - (double)cycle * (double)period) / sweep;
        if (!Float.isNaN(progressOverride)) {
            t = progressOverride;
            cycle = 0L;
        }
        if (t <= 0.0f || t >= 1.0f) {
            return false;
        }
        WaterMarkModule.GlintDirection dir = wm.glintDirection();
        boolean reverse = dir == WaterMarkModule.GlintDirection.RIGHT_TO_LEFT || dir == WaterMarkModule.GlintDirection.BACK_AND_FORTH && (cycle & 1L) == 1L;
        float progress = Easing.inOutSine(t);
        if (reverse) {
            progress = 1.0f - progress;
        }
        float angle = (float)Math.toRadians(wm.glintTilt());
        float cos = (float)Math.cos(angle);
        float sin = (float)Math.sin(angle);
        float half = wm.glintWidth() / 2.0f * k * widthScale;
        if (wave) {
            float reach;
            float a1;
            float sw = mc.field_71443_c;
            float sh = mc.field_71440_d;
            float a0 = Math.min(Math.min(0.0f, sw * cos), Math.min(sh * sin, sw * cos + sh * sin));
            float pos = a0 - half * 3.2f + ((a1 = Math.max(Math.max(0.0f, sw * cos), Math.max(sh * sin, sw * cos + sh * sin))) - a0 + half * 6.4f) * progress;
            band = pos - (cx * cos + cy * sin);
            if (band < -(reach = w / 2.0f * Math.abs(cos) + h / 2.0f * Math.abs(sin) + half * 3.2f) || band > reach) {
                return false;
            }
        } else {
            float reach = w / 2.0f * Math.abs(cos) + h / 2.0f * Math.abs(sin) + half * 3.2f;
            band = -reach + 2.0f * reach * progress;
        }
        switch (wm.glintColor()) {
            case WHITE: {
                color = -1;
                break;
            }
            case ACCENT: {
                color = accent;
                break;
            }
            case GLOBAL: {
                color = global;
                break;
            }
            default: {
                color = light ? accent : -1;
            }
        }
        float strength = wm.glintStrength();
        if (FuriahsVisuals.instance.isReduceFlashing()) {
            strength *= 0.5f;
        }
        out.band = band;
        out.halfWidth = half;
        out.angle = angle;
        out.trail = reverse ? -1.0f : 1.0f;
        out.color = Math.round(Math.max(0.0f, Math.min(1.0f, strength)) * 255.0f) << 24 | color & 0xFFFFFF;
        return true;
    }

    public static final class Shine {
        public float band;
        public float halfWidth;
        public float angle;
        public float trail;
        public int color;
    }

    public static enum Sync {
        TOGETHER,
        WAVE;

    }
}


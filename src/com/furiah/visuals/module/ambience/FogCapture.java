/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraftforge.client.event.EntityViewRenderEvent$FogColors
 *  net.minecraftforge.client.event.EntityViewRenderEvent$RenderFogEvent
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.module.ambience.AmbientEnv;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.EntityViewRenderEvent;

public final class FogCapture {
    private static float red = 0.75f;
    private static float green = 0.85f;
    private static float blue = 1.0f;
    private static float start = -1.0f;
    private static float end = -1.0f;
    private static boolean linear;
    private static final float[] SE;

    private FogCapture() {
    }

    public static void color(float[] out) {
        out[0] = red;
        out[1] = green;
        out[2] = blue;
    }

    public static void colors(EntityViewRenderEvent.FogColors event) {
        red = event.red;
        green = event.green;
        blue = event.blue;
        linear = false;
    }

    public static void fog(EntityViewRenderEvent.RenderFogEvent event, float factor) {
        if (event.fogMode != 0) {
            return;
        }
        float[] se = FogCapture.vanilla(event);
        start = se[0] * factor;
        end = se[1] * factor;
        linear = true;
    }

    private static float[] vanilla(EntityViewRenderEvent.RenderFogEvent event) {
        float f = event.farPlaneDistance;
        if (event.fogMode == -1) {
            FogCapture.SE[0] = 0.0f;
            FogCapture.SE[1] = f;
            return SE;
        }
        FogCapture.SE[0] = f * 0.75f;
        FogCapture.SE[1] = f;
        if (event.entity != null && event.entity.field_70170_p != null && event.entity.field_70170_p.field_73011_w.func_76568_b((int)event.entity.field_70165_t, (int)event.entity.field_70161_v)) {
            FogCapture.SE[0] = f * 0.05f;
            FogCapture.SE[1] = Math.min(f, 192.0f) * 0.5f;
        }
        return SE;
    }

    public static float fade(double distance) {
        if (!linear || end <= 0.0f) {
            return 1.0f;
        }
        float e = Math.max(start + 1.0f, end);
        return (float)Math.max(0.0, Math.min(1.0, ((double)e - distance) / (double)(e - start)));
    }

    static void scaleFog(EntityViewRenderEvent.RenderFogEvent event, float factor) {
        float[] se = FogCapture.vanilla(event);
        GlStateManager.func_179102_b((float)(se[0] * factor));
        GlStateManager.func_179153_c((float)(se[1] * factor));
    }

    static void apply(AmbientEnv env, float fallbackEnd) {
        env.fogColor = 0xFF000000 | FogCapture.clamp(red) << 16 | FogCapture.clamp(green) << 8 | FogCapture.clamp(blue);
        if (linear && end > 0.0f) {
            env.fogStart = start;
            env.fogEnd = Math.max(start + 1.0f, end);
        } else {
            env.fogStart = fallbackEnd * 0.75f;
            env.fogEnd = fallbackEnd;
        }
    }

    private static int clamp(float c) {
        return Math.max(0, Math.min(255, Math.round(c * 255.0f)));
    }

    static {
        SE = new float[2];
    }
}


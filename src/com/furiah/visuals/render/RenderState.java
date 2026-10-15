/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 */
package com.furiah.visuals.render;

import com.furiah.visuals.render.Vfx;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;

public final class RenderState {
    private static int depth;

    private RenderState() {
    }

    public static void begin() {
        if (depth++ > 0) {
            return;
        }
        RenderState.apply();
    }

    public static void suspend() {
        if (depth > 0) {
            Vfx.flush();
            RenderState.restore();
        }
    }

    public static void resume() {
        if (depth > 0) {
            RenderState.apply();
        }
    }

    private static void apply() {
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179140_f();
        GlStateManager.func_179106_n();
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179098_w();
        GlStateManager.func_179126_j();
        GlStateManager.func_179143_c((int)515);
        GlStateManager.func_179129_p();
        GlStateManager.func_179103_j((int)7425);
        RenderState.additive();
        Vfx.resetTextureBinding();
    }

    public static void end() {
        if (depth == 0 || --depth > 0) {
            return;
        }
        Vfx.flush();
        RenderState.restore();
    }

    private static void restore() {
        GlStateManager.func_179113_r();
        GlStateManager.func_179136_a((float)0.0f, (float)0.0f);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179143_c((int)515);
        GlStateManager.func_179126_j();
        GlStateManager.func_179089_o();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        GlStateManager.func_179084_k();
        GlStateManager.func_179141_d();
        GlStateManager.func_179092_a((int)516, (float)0.1f);
        GlStateManager.func_179103_j((int)7424);
        GlStateManager.func_179098_w();
        GlStateManager.func_179117_G();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    public static void additive() {
        Vfx.flush();
        GlStateManager.func_179120_a((int)770, (int)1, (int)1, (int)771);
        GlStateManager.func_179132_a((boolean)false);
    }

    public static void translucent(boolean writeDepth) {
        Vfx.flush();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        GlStateManager.func_179132_a((boolean)writeDepth);
    }

    public static void decal(boolean on) {
        Vfx.flush();
        if (on) {
            GlStateManager.func_179088_q();
            GlStateManager.func_179136_a((float)-2.0f, (float)-8.0f);
        } else {
            GlStateManager.func_179113_r();
            GlStateManager.func_179136_a((float)0.0f, (float)0.0f);
        }
    }
}


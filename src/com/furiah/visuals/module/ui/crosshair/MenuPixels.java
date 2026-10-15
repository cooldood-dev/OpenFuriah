/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.gui.Ui;
import net.minecraft.client.renderer.GlStateManager;

final class MenuPixels {
    private static float savedPx;
    private static int depth;

    private MenuPixels() {
    }

    static void begin(float x, float y) {
        if (depth++ > 0) {
            throw new IllegalStateException("MenuPixels.begin twice");
        }
        savedPx = Ui.px;
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)x, (float)y, (float)0.0f);
        GlStateManager.func_179152_a((float)(1.0f / savedPx), (float)(1.0f / savedPx), (float)1.0f);
        Ui.px = 1.0f;
    }

    static float menuPx() {
        return depth > 0 ? savedPx : Ui.px;
    }

    static void end() {
        depth = 0;
        Ui.px = savedPx;
        GlStateManager.func_179121_F();
        Ui.premultiplied(false);
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        GlStateManager.func_179098_w();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }
}


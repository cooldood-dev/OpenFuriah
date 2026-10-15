/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.shader.Framebuffer
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.web;

import com.furiah.visuals.gui.Ui;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

final class IconExport {
    private IconExport() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static BufferedImage render(int size, Painter painter) {
        if (!OpenGlHelper.func_148822_b()) {
            return null;
        }
        Minecraft mc = Minecraft.func_71410_x();
        Framebuffer fb = new Framebuffer(size, size, false);
        float oldPx = Ui.px;
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        try {
            fb.func_147604_a(0.0f, 0.0f, 0.0f, 0.0f);
            fb.func_147614_f();
            fb.func_147610_a(true);
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179096_D();
            GlStateManager.func_179130_a((double)0.0, (double)size, (double)size, (double)0.0, (double)1000.0, (double)3000.0);
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179096_D();
            GlStateManager.func_179109_b((float)0.0f, (float)0.0f, (float)-2000.0f);
            GlStateManager.func_179097_i();
            GlStateManager.func_179118_c();
            GlStateManager.func_179140_f();
            GlStateManager.func_179090_x();
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            Ui.px = 1.0f;
            Ui.beginFrame();
            try {
                painter.paint(size);
            }
            finally {
                Ui.endFrame();
            }
            ByteBuffer pixels = BufferUtils.createByteBuffer((int)(size * size * 4));
            GL11.glPixelStorei((int)3333, (int)1);
            GL11.glReadPixels((int)0, (int)0, (int)size, (int)size, (int)6408, (int)5121, (ByteBuffer)pixels);
            BufferedImage img = new BufferedImage(size, size, 2);
            for (int y = 0; y < size; ++y) {
                for (int x = 0; x < size; ++x) {
                    int cover = pixels.get((y * size + x) * 4) & 0xFF;
                    img.setRGB(x, size - 1 - y, cover << 24 | 0xFFFFFF);
                }
            }
            BufferedImage bufferedImage = img;
            return bufferedImage;
        }
        finally {
            Ui.px = oldPx;
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
            GlStateManager.func_179098_w();
            GlStateManager.func_179141_d();
            GlStateManager.func_179126_j();
            fb.func_147609_e();
            fb.func_147608_a();
            mc.func_147110_a().func_147610_a(true);
        }
    }

    static interface Painter {
        public void paint(float var1);
    }
}


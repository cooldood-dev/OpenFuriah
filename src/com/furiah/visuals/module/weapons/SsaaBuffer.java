/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.WeaponShader;
import com.furiah.visuals.render.GlTarget;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

final class SsaaBuffer {
    private static final long MAX_PIXELS = 16000000L;
    private static final long SHRINK_NANOS = 5000000000L;
    private GlTarget target;
    private int maxSize = -1;
    private long smallSince;
    int factor;
    int rx;
    int ry;
    int rw;
    int rh;
    int bw;
    int bh;

    SsaaBuffer() {
    }

    boolean begin(int x, int y, int w, int h, int wantFactor) {
        int f;
        if (this.maxSize < 0) {
            this.maxSize = Math.max(1024, GL11.glGetInteger((int)3379));
        }
        for (f = wantFactor; f > 1 && ((long)w * (long)f * (long)h * (long)f > 16000000L || w * f > this.maxSize || h * f > this.maxSize); f /= 2) {
        }
        if (f < 2) {
            return false;
        }
        int needW = w * f;
        int needH = h * f;
        long now = System.nanoTime();
        if (this.target != null && (this.target.width < needW || this.target.height < needH)) {
            GlTarget.delete(this.target);
            this.target = null;
        }
        if (this.target != null && needW < this.target.width / 2 && needH < this.target.height / 2) {
            if (this.smallSince == 0L) {
                this.smallSince = now;
            } else if (now - this.smallSince > 5000000000L) {
                GlTarget.delete(this.target);
                this.target = null;
            }
        } else {
            this.smallSince = 0L;
        }
        if (this.target == null) {
            int tw = Math.min(this.maxSize, (int)Math.ceil((double)needW * 1.2) + 8);
            int th = Math.min(this.maxSize, (int)Math.ceil((double)needH * 1.2) + 8);
            this.target = GlTarget.create(tw, th, 32856, 6408, true, true);
            if (this.target == null) {
                return false;
            }
            this.smallSince = 0L;
        }
        this.factor = f;
        this.rx = x;
        this.ry = y;
        this.rw = w;
        this.rh = h;
        this.bw = needW;
        this.bh = needH;
        this.target.bind();
        GlStateManager.func_179083_b((int)0, (int)0, (int)this.bw, (int)this.bh);
        GlStateManager.func_179082_a((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179086_m((int)16640);
        return true;
    }

    void composite(WeaponShader.Program p, int screenW, int screenH, int bloomTexture, float bloom) {
        this.composite(p, screenW, screenH, bloomTexture, bloom, 0.0f);
    }

    void composite(WeaponShader.Program p, int screenW, int screenH, int bloomTexture, float bloom, float block) {
        p.use();
        p.set2f("uTexel", 1.0f / (float)this.target.width, 1.0f / (float)this.target.height);
        p.set1f("uTaps", this.factor >= 4 ? 2.0f : 1.0f);
        p.set1f("uMosaic", block > 1.0f ? block * (float)this.factor : 0.0f);
        p.set2f("uUsed", (float)this.bw / (float)this.target.width, (float)this.bh / (float)this.target.height);
        p.set1f("uBloom", bloomTexture >= 0 ? bloom : 0.0f);
        p.set1f("uOutline", 0.0f);
        p.set4f("uBloomRect", 0.0f, 0.0f, 1.0f, 1.0f);
        if (bloomTexture >= 0) {
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
            GlStateManager.func_179144_i((int)bloomTexture);
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        }
        GlStateManager.func_179144_i((int)this.target.texture);
        GlStateManager.func_179097_i();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179129_p();
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        float x0 = (float)this.rx / (float)screenW * 2.0f - 1.0f;
        float x1 = (float)(this.rx + this.rw) / (float)screenW * 2.0f - 1.0f;
        float y0 = (float)this.ry / (float)screenH * 2.0f - 1.0f;
        float y1 = (float)(this.ry + this.rh) / (float)screenH * 2.0f - 1.0f;
        float u1 = (float)this.bw / (float)this.target.width;
        float v1 = (float)this.bh / (float)this.target.height;
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b((double)x0, (double)y0, 0.0).func_181673_a(0.0, 0.0).func_181675_d();
        wr.func_181662_b((double)x1, (double)y0, 0.0).func_181673_a((double)u1, 0.0).func_181675_d();
        wr.func_181662_b((double)x1, (double)y1, 0.0).func_181673_a((double)u1, (double)v1).func_181675_d();
        wr.func_181662_b((double)x0, (double)y1, 0.0).func_181673_a(0.0, (double)v1).func_181675_d();
        t.func_78381_a();
    }

    int texture() {
        return this.target == null ? -1 : this.target.texture;
    }

    void delete() {
        GlTarget.delete(this.target);
        this.target = null;
    }
}


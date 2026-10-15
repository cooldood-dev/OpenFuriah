/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.client.shader.Framebuffer
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 *  org.lwjgl.opengl.GL30
 *  org.lwjgl.opengl.GLContext
 *  org.lwjgl.util.glu.Project
 */
package com.furiah.visuals.module.sky;

import com.furiah.visuals.module.sky.SkyShaders;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.render.ColorUtil;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

final class SkyRenderer {
    private static final ResourceLocation SUN = new ResourceLocation("textures/environment/sun.png");
    private static final ResourceLocation MOON = new ResourceLocation("textures/environment/moon_phases.png");
    private static final float BOX = 10.0f;
    private static final float[] NO_OPTIONS = new float[8];
    private final SkyShaders shaders = new SkyShaders();
    private final IntBuffer ints = BufferUtils.createIntBuffer((int)16);
    private final FloatBuffer floats = BufferUtils.createFloatBuffer((int)16);
    private Framebuffer lowRes;
    private int savedProgram;
    private boolean savedCull;
    private static final int THUMB_COLS = 8;
    private Framebuffer thumbs;
    private int thumbW;
    private int thumbH;
    private int thumbRows;

    SkyRenderer() {
    }

    SkyShaders shaders() {
        return this.shaders;
    }

    void begin(boolean blend) {
        this.savedProgram = GL11.glGetInteger((int)35725);
        this.savedCull = GL11.glIsEnabled((int)2884);
        GlStateManager.func_179129_p();
        GlStateManager.func_179118_c();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        SkyRenderer.blend(blend);
    }

    void end() {
        GL20.glUseProgram((int)this.savedProgram);
        if (this.savedCull) {
            GlStateManager.func_179089_o();
        } else {
            GlStateManager.func_179129_p();
        }
        GlStateManager.func_179141_d();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179084_k();
        GlStateManager.func_179098_w();
        GlStateManager.func_179127_m();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    void restoreProgram() {
        GL20.glUseProgram((int)this.savedProgram);
    }

    static void blend(boolean on) {
        if (on) {
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        } else {
            GlStateManager.func_179084_k();
        }
    }

    boolean draw(SkyStyle style, Frame f, float alpha) {
        SkyShaders.Program p = this.shaders.get(style);
        if (p == null) {
            return false;
        }
        if (f.prepare != null) {
            f.prepare.apply(style, f);
        }
        int texture = style == SkyStyle.CUSTOM_IMAGE && f.image >= 0 ? f.image : this.shaders.noiseTexture();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179144_i((int)texture);
        GL20.glUseProgram((int)p.id);
        GL20.glUniform1i((int)p.noise, (int)0);
        GL20.glUniform1i((int)p.image, (int)0);
        GL20.glUniform1f((int)p.time, (float)f.time);
        GL20.glUniform1f((int)p.detail, (float)f.detail);
        GL20.glUniform1f((int)p.scale, (float)f.scale);
        SkyRenderer.color3(p.colA, f.useStyleColors ? style.colorA : f.colA);
        SkyRenderer.color3(p.colB, f.useStyleColors ? style.colorB : f.colB);
        GL20.glUniform3f((int)p.parallax, (float)f.parallaxX, (float)f.parallaxY, (float)f.parallaxZ);
        GL20.glUniform1f((int)p.clouds, (float)f.clouds);
        GL20.glUniform1f((int)p.sunOwn, (float)f.sunOwn);
        GL20.glUniform1f((int)p.rain, (float)f.rain);
        GL20.glUniform1f((int)p.flash, (float)f.flash);
        GL20.glUniform3f((int)p.flashDir, (float)f.flashX, (float)f.flashY, (float)f.flashZ);
        GL20.glUniform1f((int)p.stars, (float)f.stars);
        GL20.glUniform1f((int)p.twinkle, (float)f.twinkle);
        SkyRenderer.color3(p.starCol, f.starColor);
        if (f.meteorHeads != null) {
            float[] h = f.meteorHeads;
            float[] t = f.meteorTails;
            for (int i = 0; i < 4; ++i) {
                GL20.glUniform4f((int)p.meteorA[i], (float)h[i * 4], (float)h[i * 4 + 1], (float)h[i * 4 + 2], (float)h[i * 4 + 3]);
                GL20.glUniform4f((int)p.meteorB[i], (float)t[i * 4], (float)t[i * 4 + 1], (float)t[i * 4 + 2], (float)t[i * 4 + 3]);
            }
        }
        GL20.glUniform1f((int)p.bright, (float)f.brightness);
        GL20.glUniform1f((int)p.sat, (float)f.saturation);
        GL20.glUniform1f((int)p.alpha, (float)alpha);
        GL20.glUniform2f((int)p.spin, (float)((float)Math.cos(f.spin)), (float)((float)Math.sin(f.spin)));
        GL20.glUniform1f((int)p.custom, (float)f.custom);
        GL20.glUniform1f((int)p.hasImage, (float)(f.image >= 0 ? 1.0f : 0.0f));
        float[] o = f.options != null ? f.options.of(style) : NO_OPTIONS;
        GL20.glUniform4f((int)p.optA, (float)o[0], (float)o[1], (float)o[2], (float)o[3]);
        GL20.glUniform4f((int)p.optB, (float)o[4], (float)o[5], (float)o[6], (float)o[7]);
        GL20.glUniform1f((int)p.beat, (float)f.beat);
        GL20.glUniform3f((int)p.look, (float)f.lookX, (float)f.lookY, (float)f.lookZ);
        GL20.glUniform1f((int)p.contrast, (float)f.contrast);
        SkyRenderer.drawBox();
        return true;
    }

    private static void color3(int location, int argb) {
        GL20.glUniform3f((int)location, (float)((float)ColorUtil.red(argb) / 255.0f), (float)((float)ColorUtil.green(argb) / 255.0f), (float)((float)ColorUtil.blue(argb) / 255.0f));
    }

    private static void drawBox() {
        float b = 10.0f;
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181705_e);
        wr.func_181662_b((double)b, (double)(-b), (double)(-b)).func_181675_d();
        wr.func_181662_b((double)b, (double)b, (double)(-b)).func_181675_d();
        wr.func_181662_b((double)b, (double)b, (double)b).func_181675_d();
        wr.func_181662_b((double)b, (double)(-b), (double)b).func_181675_d();
        wr.func_181662_b((double)(-b), (double)(-b), (double)b).func_181675_d();
        wr.func_181662_b((double)(-b), (double)b, (double)b).func_181675_d();
        wr.func_181662_b((double)(-b), (double)b, (double)(-b)).func_181675_d();
        wr.func_181662_b((double)(-b), (double)(-b), (double)(-b)).func_181675_d();
        wr.func_181662_b((double)(-b), (double)b, (double)(-b)).func_181675_d();
        wr.func_181662_b((double)(-b), (double)b, (double)b).func_181675_d();
        wr.func_181662_b((double)b, (double)b, (double)b).func_181675_d();
        wr.func_181662_b((double)b, (double)b, (double)(-b)).func_181675_d();
        wr.func_181662_b((double)(-b), (double)(-b), (double)b).func_181675_d();
        wr.func_181662_b((double)(-b), (double)(-b), (double)(-b)).func_181675_d();
        wr.func_181662_b((double)b, (double)(-b), (double)(-b)).func_181675_d();
        wr.func_181662_b((double)b, (double)(-b), (double)b).func_181675_d();
        wr.func_181662_b((double)b, (double)(-b), (double)b).func_181675_d();
        wr.func_181662_b((double)b, (double)b, (double)b).func_181675_d();
        wr.func_181662_b((double)(-b), (double)b, (double)b).func_181675_d();
        wr.func_181662_b((double)(-b), (double)(-b), (double)b).func_181675_d();
        wr.func_181662_b((double)(-b), (double)(-b), (double)(-b)).func_181675_d();
        wr.func_181662_b((double)(-b), (double)b, (double)(-b)).func_181675_d();
        wr.func_181662_b((double)b, (double)b, (double)(-b)).func_181675_d();
        wr.func_181662_b((double)b, (double)(-b), (double)(-b)).func_181675_d();
        tess.func_78381_a();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean drawLowRes(SkyStyle from, SkyStyle to, float mix, Frame f, float alpha, float scale) {
        boolean drawn;
        if (!OpenGlHelper.func_148822_b() || this.shaders.composite() == 0) {
            return false;
        }
        this.ints.clear();
        GL11.glGetInteger((int)2978, (IntBuffer)this.ints);
        int vx = this.ints.get(0);
        int vy = this.ints.get(1);
        int vw = this.ints.get(2);
        int vh = this.ints.get(3);
        if (vw < 16 || vh < 16) {
            return false;
        }
        int w = Math.max(16, Math.round((float)vw * scale));
        int h = Math.max(16, Math.round((float)vh * scale));
        boolean gl30 = GLContext.getCapabilities().OpenGL30;
        int drawFb = GL11.glGetInteger((int)36006);
        int readFb = gl30 ? GL11.glGetInteger((int)36010) : drawFb;
        try {
            this.ensureLowRes(w, h);
            this.lowRes.func_147610_a(true);
            SkyRenderer.blend(false);
            drawn = this.draw(from != null ? from : to, f, 1.0f);
            if (drawn && from != null && mix > 0.0f) {
                SkyRenderer.blend(true);
                this.draw(to, f, mix);
            }
        }
        finally {
            SkyRenderer.bindFramebuffers(drawFb, readFb, gl30);
            GlStateManager.func_179083_b((int)vx, (int)vy, (int)vw, (int)vh);
        }
        if (!drawn) {
            return false;
        }
        SkyRenderer.blend(alpha < 1.0f);
        GL20.glUseProgram((int)this.shaders.composite());
        GL20.glUniform1i((int)this.shaders.compositeTexLocation(), (int)0);
        GL20.glUniform1f((int)this.shaders.compositeAlphaLocation(), (float)alpha);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179144_i((int)this.lowRes.field_147617_g);
        float u = (float)this.lowRes.field_147621_c / (float)this.lowRes.field_147622_a;
        float v = (float)this.lowRes.field_147618_d / (float)this.lowRes.field_147620_b;
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b(-1.0, -1.0, 0.0).func_181673_a(0.0, 0.0).func_181675_d();
        wr.func_181662_b(1.0, -1.0, 0.0).func_181673_a((double)u, 0.0).func_181675_d();
        wr.func_181662_b(1.0, 1.0, 0.0).func_181673_a((double)u, (double)v).func_181675_d();
        wr.func_181662_b(-1.0, 1.0, 0.0).func_181673_a(0.0, (double)v).func_181675_d();
        tess.func_78381_a();
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void ensureLowRes(int w, int h) {
        if (this.lowRes != null && this.lowRes.field_147621_c == w && this.lowRes.field_147618_d == h) {
            return;
        }
        this.floats.clear();
        GL11.glGetFloat((int)3106, (FloatBuffer)this.floats);
        boolean depth = GL11.glIsEnabled((int)2929);
        try {
            if (this.lowRes == null) {
                this.lowRes = new Framebuffer(w, h, false);
            } else {
                this.lowRes.func_147613_a(w, h);
            }
            this.lowRes.func_147607_a(9729);
        }
        finally {
            GlStateManager.func_179082_a((float)this.floats.get(0), (float)this.floats.get(1), (float)this.floats.get(2), (float)this.floats.get(3));
            if (depth) {
                GlStateManager.func_179126_j();
            } else {
                GlStateManager.func_179097_i();
            }
        }
    }

    private static void bindFramebuffers(int drawFb, int readFb, boolean gl30) {
        if (gl30 && readFb != drawFb) {
            GL30.glBindFramebuffer((int)36008, (int)readFb);
            GL30.glBindFramebuffer((int)36009, (int)drawFb);
        } else {
            OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)drawFb);
        }
    }

    void drawVanillaSunMoon(Minecraft mc, WorldClient world, float partialTicks) {
        GlStateManager.func_179098_w();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)1, (int)1, (int)0);
        GlStateManager.func_179094_E();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)(1.0f - world.func_72867_j(partialTicks)));
        GlStateManager.func_179114_b((float)-90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.func_179114_b((float)(world.func_72826_c(partialTicks) * 360.0f), (float)1.0f, (float)0.0f, (float)0.0f);
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        float size = 30.0f;
        mc.func_110434_K().func_110577_a(SUN);
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b((double)(-size), 100.0, (double)(-size)).func_181673_a(0.0, 0.0).func_181675_d();
        wr.func_181662_b((double)size, 100.0, (double)(-size)).func_181673_a(1.0, 0.0).func_181675_d();
        wr.func_181662_b((double)size, 100.0, (double)size).func_181673_a(1.0, 1.0).func_181675_d();
        wr.func_181662_b((double)(-size), 100.0, (double)size).func_181673_a(0.0, 1.0).func_181675_d();
        tess.func_78381_a();
        size = 20.0f;
        mc.func_110434_K().func_110577_a(MOON);
        int phase = world.func_72853_d();
        int col = phase % 4;
        int row = phase / 4 % 2;
        double u0 = (double)col / 4.0;
        double v0 = (double)row / 2.0;
        double u1 = (double)(col + 1) / 4.0;
        double v1 = (double)(row + 1) / 2.0;
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b((double)(-size), -100.0, (double)size).func_181673_a(u1, v1).func_181675_d();
        wr.func_181662_b((double)size, -100.0, (double)size).func_181673_a(u0, v1).func_181675_d();
        wr.func_181662_b((double)size, -100.0, (double)(-size)).func_181673_a(u0, v0).func_181675_d();
        wr.func_181662_b((double)(-size), -100.0, (double)(-size)).func_181673_a(u1, v0).func_181675_d();
        tess.func_78381_a();
        GlStateManager.func_179121_F();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean drawPreview(SkyStyle style, Frame f, float yaw, float pitch) {
        boolean drawn;
        this.ints.clear();
        GL11.glGetInteger((int)2978, (IntBuffer)this.ints);
        float aspect = (float)this.ints.get(2) / (float)Math.max(1, this.ints.get(3));
        int program = GL11.glGetInteger((int)35725);
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179096_D();
        Project.gluPerspective((float)75.0f, (float)aspect, (float)0.05f, (float)100.0f);
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        GlStateManager.func_179096_D();
        GlStateManager.func_179114_b((float)(pitch - 22.0f), (float)1.0f, (float)0.0f, (float)0.0f);
        GlStateManager.func_179114_b((float)yaw, (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.func_179132_a((boolean)false);
        try {
            drawn = this.draw(style, f, 1.0f);
        }
        finally {
            GL20.glUseProgram((int)program);
            GlStateManager.func_179132_a((boolean)true);
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
        }
        return drawn;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean drawThumbnails(SkyStyle[] styles, float[] views, int w, int h, Frame f) {
        if (!OpenGlHelper.func_148822_b() || w < 4 || h < 4) {
            return false;
        }
        int rows = (styles.length + 8 - 1) / 8;
        this.ints.clear();
        GL11.glGetInteger((int)2978, (IntBuffer)this.ints);
        int vx = this.ints.get(0);
        int vy = this.ints.get(1);
        int vw = this.ints.get(2);
        int vh = this.ints.get(3);
        boolean gl30 = GLContext.getCapabilities().OpenGL30;
        int drawFb = GL11.glGetInteger((int)36006);
        int readFb = gl30 ? GL11.glGetInteger((int)36010) : drawFb;
        int program = GL11.glGetInteger((int)35725);
        boolean scissor = GL11.glIsEnabled((int)3089);
        boolean depth = GL11.glIsEnabled((int)2929);
        boolean cull = GL11.glIsEnabled((int)2884);
        boolean alphaTest = GL11.glIsEnabled((int)3008);
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        try {
            if (scissor) {
                GL11.glDisable((int)3089);
            }
            this.ensureThumbs(w, h, rows);
            this.thumbs.func_147610_a(false);
            GlStateManager.func_179084_k();
            GlStateManager.func_179129_p();
            GlStateManager.func_179118_c();
            GlStateManager.func_179097_i();
            GlStateManager.func_179132_a((boolean)false);
            for (int i = 0; i < styles.length; ++i) {
                GlStateManager.func_179083_b((int)(i % 8 * w), (int)(i / 8 * h), (int)w, (int)h);
                GlStateManager.func_179128_n((int)5889);
                GlStateManager.func_179096_D();
                Project.gluPerspective((float)78.0f, (float)((float)w / (float)h), (float)0.05f, (float)100.0f);
                GlStateManager.func_179128_n((int)5888);
                GlStateManager.func_179096_D();
                GlStateManager.func_179114_b((float)(-views[i * 2 + 1]), (float)1.0f, (float)0.0f, (float)0.0f);
                GlStateManager.func_179114_b((float)views[i * 2], (float)0.0f, (float)1.0f, (float)0.0f);
                float yaw = (float)Math.toRadians(views[i * 2]);
                float pitch = (float)Math.toRadians(views[i * 2 + 1]);
                f.lookX = (float)(Math.sin(yaw) * Math.cos(pitch));
                f.lookY = (float)Math.sin(pitch);
                f.lookZ = (float)(-Math.cos(yaw) * Math.cos(pitch));
                if (this.draw(styles[i], f, 1.0f)) continue;
                GL20.glUseProgram((int)program);
            }
        }
        finally {
            GL20.glUseProgram((int)program);
            SkyRenderer.bindFramebuffers(drawFb, readFb, gl30);
            GlStateManager.func_179083_b((int)vx, (int)vy, (int)vw, (int)vh);
            if (scissor) {
                GL11.glEnable((int)3089);
            }
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
            if (depth) {
                GlStateManager.func_179126_j();
            } else {
                GlStateManager.func_179097_i();
            }
            if (cull) {
                GlStateManager.func_179089_o();
            } else {
                GlStateManager.func_179129_p();
            }
            if (alphaTest) {
                GlStateManager.func_179141_d();
            } else {
                GlStateManager.func_179118_c();
            }
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            GlStateManager.func_179132_a((boolean)true);
            GlStateManager.func_179098_w();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void ensureThumbs(int w, int h, int rows) {
        if (this.thumbs != null && this.thumbW == w && this.thumbH == h && this.thumbRows == rows) {
            return;
        }
        this.floats.clear();
        GL11.glGetFloat((int)3106, (FloatBuffer)this.floats);
        boolean depth = GL11.glIsEnabled((int)2929);
        try {
            if (this.thumbs == null) {
                this.thumbs = new Framebuffer(w * 8, h * rows, false);
            } else {
                this.thumbs.func_147613_a(w * 8, h * rows);
            }
            this.thumbs.func_147607_a(9729);
            this.thumbW = w;
            this.thumbH = h;
            this.thumbRows = rows;
        }
        finally {
            GlStateManager.func_179082_a((float)this.floats.get(0), (float)this.floats.get(1), (float)this.floats.get(2), (float)this.floats.get(3));
            if (depth) {
                GlStateManager.func_179126_j();
            } else {
                GlStateManager.func_179097_i();
            }
        }
    }

    int thumbTexture() {
        return this.thumbs == null ? -1 : this.thumbs.field_147617_g;
    }

    float[] thumbUv(int i) {
        float tw = this.thumbs.field_147622_a;
        float th = this.thumbs.field_147620_b;
        float u0 = (float)(i % 8 * this.thumbW) / tw;
        float vBottom = (float)(i / 8 * this.thumbH) / th;
        return new float[]{u0, vBottom + (float)this.thumbH / th, u0 + (float)this.thumbW / tw, vBottom};
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void releaseLowRes() {
        if (this.lowRes == null) {
            return;
        }
        boolean gl30 = GLContext.getCapabilities().OpenGL30;
        int drawFb = GL11.glGetInteger((int)36006);
        int readFb = gl30 ? GL11.glGetInteger((int)36010) : drawFb;
        try {
            this.lowRes.func_147608_a();
            this.lowRes = null;
        }
        finally {
            SkyRenderer.bindFramebuffers(drawFb, readFb, gl30);
        }
    }

    static interface Prepare {
        public void apply(SkyStyle var1, Frame var2);
    }

    static interface Options {
        public float[] of(SkyStyle var1);
    }

    static final class Frame {
        float time;
        float detail = 5.0f;
        float scale = 1.0f;
        int colA = -1;
        int colB = -1;
        float parallaxX;
        float parallaxY;
        float parallaxZ;
        float clouds = 1.0f;
        float sunOwn = 1.0f;
        float rain;
        float flash;
        float flashX;
        float flashY = 1.0f;
        float flashZ;
        float stars;
        float twinkle;
        int starColor = -1;
        float[] meteorHeads;
        float[] meteorTails;
        float brightness = 1.0f;
        float saturation = 1.0f;
        float spin;
        float custom;
        int image = -1;
        boolean useStyleColors;
        float beat;
        float contrast = 1.0f;
        float lookX;
        float lookY;
        float lookZ = -1.0f;
        Options options;
        Prepare prepare;

        Frame() {
        }
    }
}


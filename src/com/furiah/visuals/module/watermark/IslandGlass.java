/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.client.shader.Framebuffer
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.ContextCapabilities
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 *  org.lwjgl.opengl.GL30
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.render.ColorUtil;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

public final class IslandGlass {
    private static final String PASS_VERT = "gui/island_pass.vsh";
    private static final String DOWN_FRAG = "gui/island_down.fsh";
    private static final String BLUR_FRAG = "gui/island_blur.fsh";
    private static final String SHAPE_VERT = "gui/island_shape.vsh";
    private static final String GLASS_FRAG = "gui/island_glass.fsh";
    private static final int MARGIN = 16;
    private static final IntBuffer INTS = BufferUtils.createIntBuffer((int)16);
    private static final FloatBuffer FLOATS = BufferUtils.createFloatBuffer((int)16);
    private static boolean compiled;
    private static boolean disabled;
    private static boolean ready;
    private static int checkFrames;
    private static int filesGeneration;
    private static boolean missingFiles;
    private static int downProgram;
    private static int blurProgram;
    private static int glassProgram;
    private static int uDownTexel;
    private static int uDownMax;
    private static int uBlurDir;
    private static int uBlurMax;
    private static int uViewport;
    private static int uUvScale;
    private static int uUvMax;
    private static int uHalf;
    private static int uRadius;
    private static int uTint;
    private static int uRim;
    private static int uAlpha;
    private static int uBevel;
    private static int uRefract;
    private static int uHair;
    private static Framebuffer copy;
    private static Framebuffer half;
    private static Framebuffer pong;
    private static int capW;
    private static int capH;
    private static int regionX;
    private static int regionY;
    private static int regionW;
    private static int regionH;
    private static int halfW;
    private static int halfH;
    private static int lastLeft;
    private static int lastTop;
    private static long capturedNanos;
    private static long screenFrame;

    private IslandGlass() {
    }

    public static boolean captureScreen() {
        Minecraft mc = Minecraft.func_71410_x();
        boolean ok = IslandGlass.captureRegion(0, 0, mc.field_71443_c, mc.field_71440_d, (float)mc.field_71440_d / 1080.0f);
        screenFrame = ok ? FxFrame.currentFrame() : -1L;
        return ok;
    }

    public static boolean hasScreen() {
        return ready && screenFrame == FxFrame.currentFrame();
    }

    public static boolean blurSource(float[] out) {
        if (!IslandGlass.hasScreen() || disabled || half == null) {
            return false;
        }
        out[0] = IslandGlass.half.field_147617_g;
        out[1] = regionX;
        out[2] = regionY;
        out[3] = regionW;
        out[4] = regionH;
        out[5] = (float)halfW / (float)IslandGlass.half.field_147622_a;
        out[6] = (float)halfH / (float)IslandGlass.half.field_147620_b;
        out[7] = ((float)halfW - 0.5f) / (float)IslandGlass.half.field_147622_a;
        out[8] = ((float)halfH - 0.5f) / (float)IslandGlass.half.field_147620_b;
        return true;
    }

    static boolean capture(float x, float y, float w, float h) {
        if (IslandGlass.hasScreen() && Minecraft.func_71410_x().field_71462_r == null) {
            return true;
        }
        screenFrame = -1L;
        float px = Ui.px;
        int left = (int)Math.floor(x * px) - 16;
        int right = (int)Math.ceil((x + w) * px) + 16;
        int top = (int)Math.floor((y + Ui.offsetY) * px) - 16;
        int bottom = (int)Math.ceil((y + h + Ui.offsetY) * px) + 16;
        return IslandGlass.captureRegion(left, top, right, bottom, px);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean captureRegion(int left, int top, int right, int bottom, float px) {
        boolean check;
        if (disabled || !OpenGlHelper.func_148822_b()) {
            ready = false;
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        left = Math.max(0, left);
        top = Math.max(0, top);
        right = Math.min(mc.field_71443_c, right);
        bottom = Math.min(mc.field_71440_d, bottom);
        int rw = right - left;
        int rh = bottom - top;
        if (rw < 8 || rh < 8) {
            ready = false;
            return false;
        }
        long now = System.nanoTime();
        if (ready && left == lastLeft && top == lastTop && rw == regionW && rh == regionH && now - capturedNanos < 16000000L) {
            return true;
        }
        ready = false;
        ContextCapabilities caps = GLContext.getCapabilities();
        if (!caps.OpenGL20) {
            return false;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            IslandGlass.compile();
            if (disabled) {
                return false;
            }
        }
        if (missingFiles) {
            return false;
        }
        INTS.clear();
        GL11.glGetInteger((int)2978, (IntBuffer)INTS);
        int viewX = INTS.get(0);
        int viewY = INTS.get(1);
        int viewW = INTS.get(2);
        int viewH = INTS.get(3);
        boolean gl30 = caps.OpenGL30;
        int drawFb = GL11.glGetInteger((int)36006);
        int readFb = gl30 ? GL11.glGetInteger((int)36010) : drawFb;
        int program = GL11.glGetInteger((int)35725);
        int activeUnit = GL11.glGetInteger((int)34016);
        boolean scissor = GL11.glIsEnabled((int)3089);
        boolean bl = check = checkFrames > 0 || copy == null || rw > capW || rh > capH;
        if (check) {
            for (int i = 0; i < 16 && GL11.glGetError() != 0; ++i) {
            }
        }
        boolean ok = false;
        try {
            if (scissor) {
                GL11.glDisable((int)3089);
            }
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
            GlStateManager.func_179084_k();
            IslandGlass.ensureTargets(rw, rh);
            int glY = viewY + viewH - bottom;
            int glX = viewX + left;
            if (gl30) {
                GL30.glBindFramebuffer((int)36008, (int)readFb);
                GL30.glBindFramebuffer((int)36009, (int)IslandGlass.copy.field_147616_f);
                GL30.glBlitFramebuffer((int)glX, (int)glY, (int)(glX + rw), (int)(glY + rh), (int)0, (int)0, (int)rw, (int)rh, (int)16384, (int)9728);
            } else {
                OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)drawFb);
                GlStateManager.func_179144_i((int)IslandGlass.copy.field_147617_g);
                GL11.glCopyTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)glX, (int)glY, (int)rw, (int)rh);
            }
            halfW = Math.max(1, rw / 2);
            halfH = Math.max(1, rh / 2);
            GL20.glUseProgram((int)downProgram);
            GL20.glUniform2f((int)uDownTexel, (float)(1.0f / (float)IslandGlass.copy.field_147622_a), (float)(1.0f / (float)IslandGlass.copy.field_147620_b));
            GL20.glUniform2f((int)uDownMax, (float)(((float)rw - 0.5f) / (float)IslandGlass.copy.field_147622_a), (float)(((float)rh - 0.5f) / (float)IslandGlass.copy.field_147620_b));
            IslandGlass.pass(half, halfW, halfH, copy, rw, rh);
            GL20.glUseProgram((int)blurProgram);
            GL20.glUniform2f((int)uBlurMax, (float)(((float)halfW - 0.5f) / (float)IslandGlass.half.field_147622_a), (float)(((float)halfH - 0.5f) / (float)IslandGlass.half.field_147620_b));
            float spread = Math.max(0.8f, px * 0.9f);
            IslandGlass.blur(spread);
            IslandGlass.blur(spread * 2.0f);
            ok = true;
        }
        catch (LinkageError | RuntimeException e) {
            IslandGlass.disable("capture failed", e);
        }
        finally {
            IslandGlass.bindFramebuffers(drawFb, readFb, gl30);
            GlStateManager.func_179083_b((int)viewX, (int)viewY, (int)viewW, (int)viewH);
            GL20.glUseProgram((int)program);
            GlStateManager.func_179138_g((int)activeUnit);
            if (scissor) {
                GL11.glEnable((int)3089);
            }
            GlStateManager.func_179147_l();
            GlStateManager.func_179097_i();
        }
        if (!ok) {
            return false;
        }
        if (check) {
            int error = GL11.glGetError();
            if (error != 0) {
                IslandGlass.disable("OpenGL error " + error + " while capturing", null);
                return false;
            }
            --checkFrames;
        }
        regionX = viewX + left;
        regionY = viewY + viewH - bottom;
        regionW = rw;
        regionH = rh;
        lastLeft = left;
        lastTop = top;
        capturedNanos = now;
        ready = true;
        return true;
    }

    private static void blur(float spread) {
        GL20.glUniform2f((int)uBlurDir, (float)(spread / (float)IslandGlass.half.field_147622_a), (float)0.0f);
        IslandGlass.pass(pong, halfW, halfH, half, halfW, halfH);
        GL20.glUniform2f((int)uBlurDir, (float)0.0f, (float)(spread / (float)IslandGlass.pong.field_147620_b));
        IslandGlass.pass(half, halfW, halfH, pong, halfW, halfH);
    }

    private static void pass(Framebuffer target, int tw, int th, Framebuffer source, int sw, int sh) {
        target.func_147610_a(false);
        GlStateManager.func_179083_b((int)0, (int)0, (int)tw, (int)th);
        GlStateManager.func_179144_i((int)source.field_147617_g);
        float u = (float)sw / (float)source.field_147622_a;
        float v = (float)sh / (float)source.field_147620_b;
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b(0.0, 0.0, 0.0).func_181673_a(0.0, 0.0).func_181675_d();
        wr.func_181662_b(1.0, 0.0, 0.0).func_181673_a((double)u, 0.0).func_181675_d();
        wr.func_181662_b(1.0, 1.0, 0.0).func_181673_a((double)u, (double)v).func_181675_d();
        wr.func_181662_b(0.0, 1.0, 0.0).func_181673_a(0.0, (double)v).func_181675_d();
        tess.func_78381_a();
    }

    public static boolean draw(float x, float y, float w, float h, float radius, int tint, int rim, float alpha) {
        if (!ready || disabled || w <= 0.0f || h <= 0.0f || alpha <= 0.0f) {
            return false;
        }
        float px = Ui.px;
        float r = Math.max(0.5f, Math.min(radius, Math.min(w, h) / 2.0f));
        int activeUnit = GL11.glGetInteger((int)34016);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GL20.glUseProgram((int)glassProgram);
        GlStateManager.func_179144_i((int)IslandGlass.half.field_147617_g);
        GL20.glUniform4f((int)uViewport, (float)regionX, (float)regionY, (float)regionW, (float)regionH);
        GL20.glUniform2f((int)uUvScale, (float)((float)halfW / (float)IslandGlass.half.field_147622_a), (float)((float)halfH / (float)IslandGlass.half.field_147620_b));
        GL20.glUniform2f((int)uUvMax, (float)(((float)halfW - 0.5f) / (float)IslandGlass.half.field_147622_a), (float)(((float)halfH - 0.5f) / (float)IslandGlass.half.field_147620_b));
        GL20.glUniform2f((int)uHalf, (float)(w * px / 2.0f), (float)(h * px / 2.0f));
        GL20.glUniform1f((int)uRadius, (float)(r * px));
        GL20.glUniform4f((int)uTint, (float)((float)ColorUtil.red(tint) / 255.0f), (float)((float)ColorUtil.green(tint) / 255.0f), (float)((float)ColorUtil.blue(tint) / 255.0f), (float)((float)ColorUtil.alpha(tint) / 255.0f));
        GL20.glUniform4f((int)uRim, (float)((float)ColorUtil.red(rim) / 255.0f), (float)((float)ColorUtil.green(rim) / 255.0f), (float)((float)ColorUtil.blue(rim) / 255.0f), (float)((float)ColorUtil.alpha(rim) / 255.0f));
        GL20.glUniform1f((int)uAlpha, (float)(alpha * Ui.alpha()));
        GL20.glUniform1f((int)uBevel, (float)Math.max(1.0f, r * px * 0.8f));
        GL20.glUniform1f((int)uRefract, (float)Math.max(1.0f, r * px * 0.35f));
        GL20.glUniform1f((int)uHair, (float)Math.max(1.0f, 0.85f * px));
        float m = 1.5f / px;
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f;
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b((double)(x - m), (double)(y + h + m), 0.0).func_181673_a((double)((x - m - cx) * px), (double)((y + h + m - cy) * px)).func_181675_d();
        wr.func_181662_b((double)(x + w + m), (double)(y + h + m), 0.0).func_181673_a((double)((x + w + m - cx) * px), (double)((y + h + m - cy) * px)).func_181675_d();
        wr.func_181662_b((double)(x + w + m), (double)(y - m), 0.0).func_181673_a((double)((x + w + m - cx) * px), (double)((y - m - cy) * px)).func_181675_d();
        wr.func_181662_b((double)(x - m), (double)(y - m), 0.0).func_181673_a((double)((x - m - cx) * px), (double)((y - m - cy) * px)).func_181675_d();
        tess.func_78381_a();
        GL20.glUseProgram((int)Ui.outerProgram());
        GlStateManager.func_179138_g((int)activeUnit);
        return true;
    }

    private static void bindFramebuffers(int drawFb, int readFb, boolean gl30) {
        if (gl30 && readFb != drawFb) {
            GL30.glBindFramebuffer((int)36008, (int)readFb);
            GL30.glBindFramebuffer((int)36009, (int)drawFb);
        } else {
            OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)drawFb);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void ensureTargets(int w, int h) {
        if (copy != null && w <= capW && h <= capH) {
            return;
        }
        int nw = Math.max(capW, (w + 127) / 128 * 128);
        int nh = Math.max(capH, (h + 31) / 32 * 32);
        IslandGlass.deleteTargets();
        FLOATS.clear();
        GL11.glGetFloat((int)3106, (FloatBuffer)FLOATS);
        try {
            copy = IslandGlass.target(nw, nh);
            half = IslandGlass.target(Math.max(1, nw / 2), Math.max(1, nh / 2));
            pong = IslandGlass.target(Math.max(1, nw / 2), Math.max(1, nh / 2));
            capW = nw;
            capH = nh;
        }
        finally {
            GlStateManager.func_179082_a((float)FLOATS.get(0), (float)FLOATS.get(1), (float)FLOATS.get(2), (float)FLOATS.get(3));
            GlStateManager.func_179097_i();
        }
        checkFrames = 3;
    }

    private static Framebuffer target(int w, int h) {
        Framebuffer fb = new Framebuffer(w, h, false);
        fb.func_147607_a(9729);
        GlStateManager.func_179144_i((int)fb.field_147617_g);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        return fb;
    }

    private static void deleteTargets() {
        for (Framebuffer fb : new Framebuffer[]{copy, half, pong}) {
            if (fb == null) continue;
            fb.func_147608_a();
        }
        pong = null;
        half = null;
        copy = null;
        capH = 0;
        capW = 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void compile() {
        if (compiled) {
            for (int p : new int[]{downProgram, blurProgram, glassProgram}) {
                if (p <= 0) continue;
                GL20.glDeleteProgram((int)p);
            }
            glassProgram = 0;
            blurProgram = 0;
            downProgram = 0;
            disabled = false;
        }
        compiled = true;
        filesGeneration = AssetSource.generation();
        boolean bl = missingFiles = ShaderFiles.text(PASS_VERT) == null || ShaderFiles.text(GLASS_FRAG) == null;
        if (missingFiles) {
            return;
        }
        int previous = GL11.glGetInteger((int)35725);
        try {
            downProgram = IslandGlass.link(PASS_VERT, DOWN_FRAG);
            blurProgram = IslandGlass.link(PASS_VERT, BLUR_FRAG);
            glassProgram = IslandGlass.link(SHAPE_VERT, GLASS_FRAG);
            if (downProgram == 0 || blurProgram == 0 || glassProgram == 0) {
                IslandGlass.disable("shaders did not compile", null);
                return;
            }
            uDownTexel = GL20.glGetUniformLocation((int)downProgram, (CharSequence)"uTexel");
            uDownMax = GL20.glGetUniformLocation((int)downProgram, (CharSequence)"uMax");
            uBlurDir = GL20.glGetUniformLocation((int)blurProgram, (CharSequence)"uDir");
            uBlurMax = GL20.glGetUniformLocation((int)blurProgram, (CharSequence)"uMax");
            uViewport = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uViewport");
            uUvScale = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uUvScale");
            uUvMax = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uUvMax");
            uHalf = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uHalf");
            uRadius = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uRadius");
            uTint = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uTint");
            uRim = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uRim");
            uAlpha = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uAlpha");
            uBevel = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uBevel");
            uRefract = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uRefract");
            uHair = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uHair");
            GL20.glUseProgram((int)downProgram);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)downProgram, (CharSequence)"uTex"), (int)0);
            GL20.glUseProgram((int)blurProgram);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)blurProgram, (CharSequence)"uTex"), (int)0);
            GL20.glUseProgram((int)glassProgram);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uBg"), (int)0);
        }
        catch (LinkageError | RuntimeException e) {
            IslandGlass.disable("shaders failed", e);
        }
        finally {
            GL20.glUseProgram((int)previous);
        }
    }

    private static int link(String vertex, String fragment) {
        int vs = IslandGlass.shader(35633, vertex);
        int fs = IslandGlass.shader(35632, fragment);
        if (vs == 0 || fs == 0) {
            return 0;
        }
        int p = GL20.glCreateProgram();
        GL20.glAttachShader((int)p, (int)vs);
        GL20.glAttachShader((int)p, (int)fs);
        GL20.glLinkProgram((int)p);
        if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
            FuriahsVisuals.LOG.warn("Island glass shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
            return 0;
        }
        return p;
    }

    private static int shader(int type, String file) {
        String source = ShaderFiles.text(file);
        if (source == null) {
            return 0;
        }
        int s = GL20.glCreateShader((int)type);
        GL20.glShaderSource((int)s, (CharSequence)source);
        GL20.glCompileShader((int)s);
        if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
            FuriahsVisuals.LOG.warn("Island glass shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    private static void disable(String reason, Throwable error) {
        if (!disabled) {
            disabled = true;
            if (error != null) {
                FuriahsVisuals.LOG.warn("WaterMark glass disabled ({}); the island is drawn solid", new Object[]{reason, error});
            } else {
                FuriahsVisuals.LOG.warn("WaterMark glass disabled ({}); the island is drawn solid", new Object[]{reason});
            }
        }
        ready = false;
    }

    static boolean isAvailable() {
        return !disabled;
    }

    static {
        filesGeneration = -1;
        lastLeft = -1;
        lastTop = -1;
        screenFrame = -1L;
    }
}


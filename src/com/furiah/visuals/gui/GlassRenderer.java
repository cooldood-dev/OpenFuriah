/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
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
package com.furiah.visuals.gui;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.render.ColorUtil;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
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

final class GlassRenderer {
    private static final String PASS_VERT = "gui/glass_pass.vsh";
    private static final String DOWN_FRAG = "gui/glass_down.fsh";
    private static final String BLUR_FRAG = "gui/glass_blur.fsh";
    private static final String SHAPE_VERT = "gui/glass_shape.vsh";
    private static final String WINDOW_FRAG = "gui/glass_window.fsh";
    private static final String GLASS_FRAG = "gui/glass_glass.fsh";
    private static final int CHECKED_FRAMES = 3;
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
    private static int downTexel;
    private static int blurDir;
    private static ShapeProgram window;
    private static ShapeProgram glass;
    private static int uSharpScale;
    private static int uBevel;
    private static int uRefract;
    private static int uHair;
    private static int uTint;
    private static int uRim;
    private static int uLight;
    private static Framebuffer copy;
    private static Framebuffer half;
    private static Framebuffer pong;
    private static int viewX;
    private static int viewY;
    private static int viewW;
    private static int viewH;
    private static float lightX;
    private static float lightY;

    private GlassRenderer() {
    }

    static boolean isReady() {
        return ready;
    }

    static void skip() {
        ready = false;
    }

    static void setLight(float x, float y) {
        float len = (float)Math.sqrt(x * x + y * y);
        if (len > 1.0E-4f) {
            lightX = x / len;
            lightY = y / len;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void capture(float px) {
        boolean check;
        ready = false;
        if (disabled || !OpenGlHelper.func_148822_b()) {
            return;
        }
        ContextCapabilities caps = GLContext.getCapabilities();
        if (!caps.OpenGL20) {
            return;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            GlassRenderer.compile();
            if (disabled) {
                return;
            }
        }
        if (missingFiles) {
            return;
        }
        INTS.clear();
        GL11.glGetInteger((int)2978, (IntBuffer)INTS);
        viewX = INTS.get(0);
        viewY = INTS.get(1);
        viewW = INTS.get(2);
        viewH = INTS.get(3);
        if (viewW < 16 || viewH < 16) {
            return;
        }
        boolean gl30 = caps.OpenGL30;
        int drawFb = GL11.glGetInteger((int)36006);
        int readFb = gl30 ? GL11.glGetInteger((int)36010) : drawFb;
        int program = GL11.glGetInteger((int)35725);
        int activeUnit = GL11.glGetInteger((int)34016);
        boolean scissor = GL11.glIsEnabled((int)3089);
        boolean bl = check = checkFrames > 0 || copy == null || GlassRenderer.copy.field_147621_c != viewW || GlassRenderer.copy.field_147618_d != viewH;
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
            GlassRenderer.ensureTargets(viewW, viewH);
            if (gl30) {
                GL30.glBindFramebuffer((int)36008, (int)readFb);
                GL30.glBindFramebuffer((int)36009, (int)GlassRenderer.copy.field_147616_f);
                GL30.glBlitFramebuffer((int)viewX, (int)viewY, (int)(viewX + viewW), (int)(viewY + viewH), (int)0, (int)0, (int)viewW, (int)viewH, (int)16384, (int)9728);
            } else {
                OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)drawFb);
                GlStateManager.func_179144_i((int)GlassRenderer.copy.field_147617_g);
                GL11.glCopyTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)viewX, (int)viewY, (int)viewW, (int)viewH);
            }
            float spread = Math.max(0.6f, px / 1.9f);
            GL20.glUseProgram((int)downProgram);
            GL20.glUniform2f((int)downTexel, (float)(1.0f / (float)GlassRenderer.copy.field_147622_a), (float)(1.0f / (float)GlassRenderer.copy.field_147620_b));
            GlassRenderer.pass(half, copy);
            GL20.glUseProgram((int)blurProgram);
            GlassRenderer.blur(spread);
            GlassRenderer.blur(spread * 2.0f);
            ok = true;
        }
        catch (RuntimeException e) {
            GlassRenderer.disable("glass setup failed", e);
        }
        finally {
            GlassRenderer.bindFramebuffers(drawFb, readFb, gl30);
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
            return;
        }
        if (check) {
            int error = GL11.glGetError();
            if (error != 0) {
                GlassRenderer.disable("OpenGL error " + error + " while capturing the screen", null);
                return;
            }
            --checkFrames;
        }
        ready = true;
    }

    private static void blur(float spread) {
        GL20.glUniform2f((int)blurDir, (float)(spread / (float)GlassRenderer.half.field_147622_a), (float)0.0f);
        GlassRenderer.pass(pong, half);
        GL20.glUniform2f((int)blurDir, (float)0.0f, (float)(spread / (float)GlassRenderer.pong.field_147620_b));
        GlassRenderer.pass(half, pong);
    }

    static boolean drawGlass(float x, float y, float w, float h, float radius, int tint, int rim, float bevel, float refract, float alpha) {
        if (!ready || w <= 0.0f || h <= 0.0f || alpha <= 0.0f) {
            return false;
        }
        float px = Ui.px;
        float r = Math.max(0.5f, Math.min(radius, Math.min(w, h) / 2.0f));
        int activeUnit = GL11.glGetInteger((int)34016);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        int unit1 = GL11.glGetInteger((int)32873);
        GlStateManager.func_179144_i((int)GlassRenderer.copy.field_147617_g);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        glass.use(half, x, y, w, h, r, alpha);
        GL20.glUniform2f((int)uSharpScale, (float)GlassRenderer.uScale(copy), (float)GlassRenderer.vScale(copy));
        GL20.glUniform1f((int)uBevel, (float)Math.max(1.0f, Math.min(bevel, r) * px));
        GL20.glUniform1f((int)uRefract, (float)(refract * px));
        GL20.glUniform1f((int)uHair, (float)Math.max(1.0f, 0.85f * px));
        GL20.glUniform4f((int)uTint, (float)((float)ColorUtil.red(tint) / 255.0f), (float)((float)ColorUtil.green(tint) / 255.0f), (float)((float)ColorUtil.blue(tint) / 255.0f), (float)((float)ColorUtil.alpha(tint) / 255.0f));
        GL20.glUniform4f((int)uRim, (float)((float)ColorUtil.red(rim) / 255.0f), (float)((float)ColorUtil.green(rim) / 255.0f), (float)((float)ColorUtil.blue(rim) / 255.0f), (float)((float)ColorUtil.alpha(rim) / 255.0f));
        GL20.glUniform2f((int)uLight, (float)lightX, (float)lightY);
        GlassRenderer.quad(x, y, w, h, px);
        GL20.glUseProgram((int)Ui.outerProgram());
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179144_i((int)unit1);
        GlStateManager.func_179138_g((int)activeUnit);
        return true;
    }

    static boolean drawWindow(float x, float y, float w, float h, float radius, float alpha) {
        if (!ready || w <= 0.0f || h <= 0.0f || alpha <= 0.0f) {
            return false;
        }
        int activeUnit = GL11.glGetInteger((int)34016);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        window.use(copy, x, y, w, h, Math.min(radius, Math.min(w, h) / 2.0f), alpha);
        GlassRenderer.quad(x, y, w, h, Ui.px);
        GL20.glUseProgram((int)Ui.outerProgram());
        GlStateManager.func_179138_g((int)activeUnit);
        return true;
    }

    private static void quad(float x, float y, float w, float h, float px) {
        float m = 1.5f / px;
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f;
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        GlassRenderer.vertex(wr, x - m, y + h + m, cx, cy, px);
        GlassRenderer.vertex(wr, x + w + m, y + h + m, cx, cy, px);
        GlassRenderer.vertex(wr, x + w + m, y - m, cx, cy, px);
        GlassRenderer.vertex(wr, x - m, y - m, cx, cy, px);
        tess.func_78381_a();
    }

    private static void vertex(WorldRenderer wr, float x, float y, float cx, float cy, float px) {
        wr.func_181662_b((double)x, (double)y, 0.0).func_181673_a((double)((x - cx) * px), (double)((y - cy) * px)).func_181675_d();
    }

    private static void pass(Framebuffer target, Framebuffer source) {
        target.func_147610_a(true);
        GlStateManager.func_179144_i((int)source.field_147617_g);
        float u = GlassRenderer.uScale(source);
        float v = GlassRenderer.vScale(source);
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b(0.0, 0.0, 0.0).func_181673_a(0.0, 0.0).func_181675_d();
        wr.func_181662_b(1.0, 0.0, 0.0).func_181673_a((double)u, 0.0).func_181675_d();
        wr.func_181662_b(1.0, 1.0, 0.0).func_181673_a((double)u, (double)v).func_181675_d();
        wr.func_181662_b(0.0, 1.0, 0.0).func_181673_a(0.0, (double)v).func_181675_d();
        tess.func_78381_a();
    }

    private static float uScale(Framebuffer fb) {
        return (float)fb.field_147621_c / (float)fb.field_147622_a;
    }

    private static float vScale(Framebuffer fb) {
        return (float)fb.field_147618_d / (float)fb.field_147620_b;
    }

    private static void bindFramebuffers(int drawFb, int readFb, boolean gl30) {
        if (gl30 && readFb != drawFb) {
            GL30.glBindFramebuffer((int)36008, (int)readFb);
            GL30.glBindFramebuffer((int)36009, (int)drawFb);
        } else {
            OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)drawFb);
        }
    }

    private static void ensureTargets(int w, int h) {
        if (copy != null && GlassRenderer.copy.field_147621_c == w && GlassRenderer.copy.field_147618_d == h) {
            return;
        }
        GlassRenderer.deleteTargets();
        FLOATS.clear();
        GL11.glGetFloat((int)3106, (FloatBuffer)FLOATS);
        try {
            copy = GlassRenderer.target(w, h);
            half = GlassRenderer.target(Math.max(1, w / 2), Math.max(1, h / 2));
            pong = GlassRenderer.target(Math.max(1, w / 2), Math.max(1, h / 2));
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
    }

    static void release() {
        ready = false;
        if (copy == null && half == null && pong == null) {
            return;
        }
        boolean gl30 = GLContext.getCapabilities().OpenGL30;
        int drawFb = GL11.glGetInteger((int)36006);
        int readFb = gl30 ? GL11.glGetInteger((int)36010) : drawFb;
        try {
            GlassRenderer.deleteTargets();
        }
        finally {
            GlassRenderer.bindFramebuffers(drawFb, readFb, gl30);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void compile() {
        if (compiled) {
            for (int p : new int[]{downProgram, blurProgram, window == null ? 0 : GlassRenderer.window.id, glass == null ? 0 : GlassRenderer.glass.id}) {
                if (p <= 0) continue;
                GL20.glDeleteProgram((int)p);
            }
            blurProgram = 0;
            downProgram = 0;
            glass = null;
            window = null;
            disabled = false;
        }
        compiled = true;
        filesGeneration = AssetSource.generation();
        boolean bl = missingFiles = ShaderFiles.text(PASS_VERT) == null || ShaderFiles.text(GLASS_FRAG) == null;
        if (missingFiles) {
            return;
        }
        int previousProgram = GL11.glGetInteger((int)35725);
        try {
            downProgram = GlassRenderer.link(PASS_VERT, DOWN_FRAG);
            blurProgram = GlassRenderer.link(PASS_VERT, BLUR_FRAG);
            int windowProgram = GlassRenderer.link(SHAPE_VERT, WINDOW_FRAG);
            int glassProgram = GlassRenderer.link(SHAPE_VERT, GLASS_FRAG);
            if (downProgram == 0 || blurProgram == 0 || windowProgram == 0 || glassProgram == 0) {
                GlassRenderer.disable("glass shaders did not compile", null);
                return;
            }
            downTexel = GL20.glGetUniformLocation((int)downProgram, (CharSequence)"uTexel");
            blurDir = GL20.glGetUniformLocation((int)blurProgram, (CharSequence)"uDir");
            window = new ShapeProgram(windowProgram);
            glass = new ShapeProgram(glassProgram);
            uSharpScale = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uSharpScale");
            uBevel = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uBevel");
            uRefract = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uRefract");
            uHair = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uHair");
            uTint = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uTint");
            uRim = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uRim");
            uLight = GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uLight");
            GL20.glUseProgram((int)downProgram);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)downProgram, (CharSequence)"uTex"), (int)0);
            GL20.glUseProgram((int)blurProgram);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)blurProgram, (CharSequence)"uTex"), (int)0);
            GL20.glUseProgram((int)windowProgram);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)windowProgram, (CharSequence)"uBg"), (int)0);
            GL20.glUseProgram((int)glassProgram);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uBg"), (int)0);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)glassProgram, (CharSequence)"uSharp"), (int)1);
        }
        catch (RuntimeException e) {
            GlassRenderer.disable("glass shaders failed", e);
        }
        finally {
            GL20.glUseProgram((int)previousProgram);
        }
    }

    private static int link(String vertex, String fragment) {
        int vs = GlassRenderer.shader(35633, vertex);
        int fs = GlassRenderer.shader(35632, fragment);
        if (vs == 0 || fs == 0) {
            return 0;
        }
        int p = GL20.glCreateProgram();
        GL20.glAttachShader((int)p, (int)vs);
        GL20.glAttachShader((int)p, (int)fs);
        GL20.glLinkProgram((int)p);
        if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
            FuriahsVisuals.LOG.warn("Glass shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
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
            FuriahsVisuals.LOG.warn("Glass shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    private static void disable(String reason, Throwable error) {
        if (!disabled) {
            disabled = true;
            if (error != null) {
                FuriahsVisuals.LOG.warn("Liquid glass disabled ({}); glass themes use plain translucent panels", new Object[]{reason, error});
            } else {
                FuriahsVisuals.LOG.warn("Liquid glass disabled ({}); glass themes use plain translucent panels", new Object[]{reason});
            }
        }
        ready = false;
    }

    static {
        filesGeneration = -1;
        lightX = -0.55f;
        lightY = -0.83f;
    }

    private static final class ShapeProgram {
        final int id;
        final int viewport;
        final int uvScale;
        final int alpha;
        final int halfSize;
        final int radius;

        ShapeProgram(int id) {
            this.id = id;
            this.viewport = GL20.glGetUniformLocation((int)id, (CharSequence)"uViewport");
            this.uvScale = GL20.glGetUniformLocation((int)id, (CharSequence)"uUvScale");
            this.alpha = GL20.glGetUniformLocation((int)id, (CharSequence)"uAlpha");
            this.halfSize = GL20.glGetUniformLocation((int)id, (CharSequence)"uHalf");
            this.radius = GL20.glGetUniformLocation((int)id, (CharSequence)"uRadius");
        }

        void use(Framebuffer source, float x, float y, float w, float h, float r, float a) {
            float px = Ui.px;
            GL20.glUseProgram((int)this.id);
            GL20.glUniform4f((int)this.viewport, (float)viewX, (float)viewY, (float)viewW, (float)viewH);
            GL20.glUniform2f((int)this.uvScale, (float)GlassRenderer.uScale(source), (float)GlassRenderer.vScale(source));
            GL20.glUniform1f((int)this.alpha, (float)a);
            GL20.glUniform2f((int)this.halfSize, (float)(w * px / 2.0f), (float)(h * px / 2.0f));
            GL20.glUniform1f((int)this.radius, (float)(r * px));
            GlStateManager.func_179144_i((int)source.field_147617_g);
        }
    }
}


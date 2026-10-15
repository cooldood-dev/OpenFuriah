/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.client.shader.Framebuffer
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.render;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Vfx;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public final class Distortion {
    private static final String VERT = "fx/distortion.vsh";
    private static final String FRAG = "fx/distortion.fsh";
    private static final int MAX_VERTICES = 4096;
    private static final double[] PX = new double[4096];
    private static final double[] PY = new double[4096];
    private static final double[] PZ = new double[4096];
    private static final float[] NX = new float[4096];
    private static final float[] NY = new float[4096];
    private static final float[] NZ = new float[4096];
    private static final float[] A = new float[4096];
    private static final IntBuffer VIEWPORT = BufferUtils.createIntBuffer((int)16);
    private static boolean compiled;
    private static boolean broken;
    private static boolean missing;
    private static int filesGeneration;
    private static int program;
    private static int uScreen;
    private static int uView;
    private static int texture;
    private static int texW;
    private static int texH;
    private static long copiedFrame;
    private static boolean firstCopyChecked;
    private static int count;
    private static float strength;
    private static float alpha;
    private static float rimStrength;
    private static int tint;
    private static boolean refract;

    private Distortion() {
    }

    public static boolean refracts() {
        return !broken && (!missing || filesGeneration != AssetSource.generation()) && OpenGlHelper.field_148824_g && !OptiFineCompat.shadersActive();
    }

    public static void begin(long frameId, float strength, int tint, float rimStrength, float opacity, boolean allowRefract) {
        count = 0;
        Distortion.strength = strength;
        Distortion.tint = tint;
        Distortion.rimStrength = rimStrength;
        alpha = opacity;
        refract = allowRefract && Distortion.refracts() && Distortion.prepare(frameId);
    }

    public static void vertex(double x, double y, double z, double nx, double ny, double nz) {
        Distortion.vertex(x, y, z, nx, ny, nz, 1.0f);
    }

    public static void vertex(double x, double y, double z, double nx, double ny, double nz, float strength) {
        if (count >= 4096) {
            return;
        }
        Distortion.PX[Distortion.count] = x;
        Distortion.PY[Distortion.count] = y;
        Distortion.PZ[Distortion.count] = z;
        Distortion.NX[Distortion.count] = (float)nx;
        Distortion.NY[Distortion.count] = (float)ny;
        Distortion.NZ[Distortion.count] = (float)nz;
        Distortion.A[Distortion.count] = strength;
        ++count;
    }

    public static int room() {
        return 4096 - count;
    }

    public static void end() {
        int quads = count / 4;
        if (quads == 0 || alpha <= 0.003f) {
            return;
        }
        Vfx.flush();
        if (refract) {
            try {
                Distortion.drawRefracting(quads);
                return;
            }
            catch (LinkageError | RuntimeException e) {
                Distortion.fail("drawing failed", e);
            }
        }
        Distortion.drawFallback(quads);
    }

    private static boolean facesCamera(int q, Camera cam) {
        int i = q * 4;
        double nx = NX[i] + NX[i + 2];
        double cx = (PX[i] + PX[i + 2]) * 0.5 - cam.posX;
        double ny = NY[i] + NY[i + 2];
        double cy = (PY[i] + PY[i + 2]) * 0.5 - cam.posY;
        double nz = NZ[i] + NZ[i + 2];
        double cz = (PZ[i] + PZ[i + 2]) * 0.5 - cam.posZ;
        return nx * cx + ny * cy + nz * cz < 0.0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void drawRefracting(int quads) {
        Camera cam = Vfx.camera();
        int previous = GL11.glGetInteger((int)35725);
        VIEWPORT.clear();
        GL11.glGetInteger((int)2978, (IntBuffer)VIEWPORT);
        int viewW = VIEWPORT.get(2);
        int viewH = VIEWPORT.get(3);
        RenderState.translucent(false);
        GlStateManager.func_179144_i((int)texture);
        GL20.glUseProgram((int)program);
        GL20.glUniform2f((int)uScreen, (float)texW, (float)texH);
        GL20.glUniform2f((int)uView, (float)viewW, (float)viewH);
        try {
            int r = ColorUtil.red(tint);
            int g = ColorUtil.green(tint);
            int b = ColorUtil.blue(tint);
            float shell = Math.max(0.0f, Math.min(1.0f, alpha));
            Tessellator tess = Tessellator.func_178181_a();
            WorldRenderer wr = tess.func_178180_c();
            wr.func_181668_a(7, DefaultVertexFormats.field_181712_l);
            for (int q = 0; q < quads; ++q) {
                if (!Distortion.facesCamera(q, cam)) continue;
                for (int k = 0; k < 4; ++k) {
                    int i = q * 4 + k;
                    int a = Math.round(shell * Math.max(0.0f, Math.min(1.0f, A[i])) * 255.0f);
                    wr.func_181662_b(PX[i], PY[i], PZ[i]).func_181673_a((double)(strength * A[i]), (double)rimStrength).func_181669_b(r, g, b, a).func_181663_c(NX[i], NY[i], NZ[i]).func_181675_d();
                }
            }
            tess.func_78381_a();
        }
        finally {
            GL20.glUseProgram((int)previous);
            Vfx.resetTextureBinding();
        }
    }

    private static void drawFallback(int quads) {
        Camera cam = Vfx.camera();
        RenderState.additive();
        for (int q = 0; q < quads; ++q) {
            if (!Distortion.facesCamera(q, cam)) continue;
            int i = q * 4;
            Vfx.quad(PX[i], PY[i], PZ[i], PX[i + 1], PY[i + 1], PZ[i + 1], PX[i + 2], PY[i + 2], PZ[i + 2], PX[i + 3], PY[i + 3], PZ[i + 3], Distortion.fresnelColor(i, cam), Distortion.fresnelColor(i + 1, cam), Distortion.fresnelColor(i + 2, cam), Distortion.fresnelColor(i + 3, cam));
        }
        Vfx.flush();
    }

    private static int fresnelColor(int i, Camera cam) {
        double vx = cam.posX - PX[i];
        double vy = cam.posY - PY[i];
        double vz = cam.posZ - PZ[i];
        double len = Math.sqrt(vx * vx + vy * vy + vz * vz);
        float f = len < 1.0E-9 ? 0.0f : 1.0f - (float)Math.abs((vx * (double)NX[i] + vy * (double)NY[i] + vz * (double)NZ[i]) / len);
        f = (float)Math.pow(f, 2.5) * rimStrength;
        int c = ColorUtil.lerp(tint | 0xFF000000, -1, 0.35f * f);
        return ColorUtil.withAlpha(c, Math.min(1.0f, (0.06f + 0.9f * f) * alpha * A[i]));
    }

    private static boolean prepare(long frameId) {
        if (!compiled || filesGeneration != AssetSource.generation()) {
            Distortion.compile();
        }
        if (broken || missing) {
            return false;
        }
        if (copiedFrame == frameId) {
            return true;
        }
        try {
            Distortion.copyScreen();
            copiedFrame = frameId;
            return !broken;
        }
        catch (LinkageError | RuntimeException e) {
            Distortion.fail("screen copy failed", e);
            return false;
        }
    }

    private static void copyScreen() {
        int h;
        int w;
        Minecraft mc = Minecraft.func_71410_x();
        Framebuffer fb = mc.func_147110_a();
        if (OpenGlHelper.func_148822_b() && fb != null) {
            w = fb.field_147621_c;
            h = fb.field_147618_d;
        } else {
            w = mc.field_71443_c;
            h = mc.field_71440_d;
        }
        if (w <= 0 || h <= 0) {
            return;
        }
        Vfx.flush();
        if (texture < 0) {
            texture = TextureUtil.func_110996_a();
        }
        if (w != texW || h != texH) {
            TextureUtil.func_110991_a((int)texture, (int)w, (int)h);
            GlStateManager.func_179144_i((int)texture);
            GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
            GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
            GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
            GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
            texW = w;
            texH = h;
            firstCopyChecked = false;
        }
        if (!firstCopyChecked) {
            for (int i = 0; i < 16 && GL11.glGetError() != 0; ++i) {
            }
        }
        GlStateManager.func_179144_i((int)texture);
        GL11.glCopyTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)0, (int)0, (int)w, (int)h);
        Vfx.resetTextureBinding();
        if (!firstCopyChecked) {
            firstCopyChecked = true;
            int error = GL11.glGetError();
            if (error != 0) {
                Distortion.fail("OpenGL error " + error + " while copying the screen", null);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void compile() {
        compiled = true;
        filesGeneration = AssetSource.generation();
        if (program != 0) {
            GL20.glDeleteProgram((int)program);
            program = 0;
        }
        broken = false;
        String vertex = ShaderFiles.text(VERT);
        String fragment = ShaderFiles.text(FRAG);
        boolean bl = missing = vertex == null || fragment == null;
        if (missing) {
            return;
        }
        int previous = GL11.glGetInteger((int)35725);
        try {
            int vs = Distortion.shader(35633, vertex);
            int fs = Distortion.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                Distortion.fail("the shader did not compile", null);
                return;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Distortion shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                Distortion.fail("the shader did not link", null);
                return;
            }
            program = p;
            uScreen = GL20.glGetUniformLocation((int)p, (CharSequence)"uScreen");
            uView = GL20.glGetUniformLocation((int)p, (CharSequence)"uView");
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uScene"), (int)0);
        }
        catch (LinkageError | RuntimeException e) {
            Distortion.fail("shader setup failed", e);
        }
        finally {
            GL20.glUseProgram((int)previous);
        }
    }

    private static int shader(int type, String source) {
        int s = GL20.glCreateShader((int)type);
        GL20.glShaderSource((int)s, (CharSequence)source);
        GL20.glCompileShader((int)s);
        if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
            FuriahsVisuals.LOG.warn("Distortion shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    private static void fail(String reason, Throwable e) {
        if (!broken) {
            broken = true;
            if (e != null) {
                FuriahsVisuals.LOG.warn("Distortion switched off ({}); shells are drawn without refraction", new Object[]{reason, e});
            } else {
                FuriahsVisuals.LOG.warn("Distortion switched off ({}); shells are drawn without refraction", new Object[]{reason});
            }
        }
    }

    static {
        filesGeneration = -1;
        texture = -1;
        copiedFrame = -1L;
    }
}


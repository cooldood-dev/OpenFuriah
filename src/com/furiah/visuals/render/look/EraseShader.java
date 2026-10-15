/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.OpenGlHelper
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.render.look;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.OptiFineCompat;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL20;

public final class EraseShader {
    public static final int STROKES = 3;
    private static final String VERT = "look/erase.vsh";
    private static final String FRAG = "look/erase.fsh";
    private static boolean compiled;
    private static boolean broken;
    private static int filesGeneration;
    private static int program;
    private static int uOrigin;
    private static int uRight;
    private static int uUp;
    private static final int[] uSeg;
    private static final int[] uRadius;
    private static final int[] uDone;
    private static int previous;
    private static boolean forceFallback;

    private EraseShader() {
    }

    public static void forceFallbackForTest(boolean on) {
        forceFallback = on;
    }

    public static boolean available() {
        if (forceFallback || OptiFineCompat.shadersActive()) {
            return false;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            EraseShader.compile();
        }
        return program != 0 && !broken;
    }

    public static void begin(double ox, double oy, double oz, double rx, double ry, double rz, double ux, double uy, double uz, float[] seg, float[] radius, float[] done) {
        previous = GlSave.boundProgram();
        GL20.glUseProgram((int)program);
        GL20.glUniform3f((int)uOrigin, (float)((float)ox), (float)((float)oy), (float)((float)oz));
        GL20.glUniform3f((int)uRight, (float)((float)rx), (float)((float)ry), (float)((float)rz));
        GL20.glUniform3f((int)uUp, (float)((float)ux), (float)((float)uy), (float)((float)uz));
        for (int i = 0; i < 3; ++i) {
            GL20.glUniform4f((int)uSeg[i], (float)seg[i * 4], (float)seg[i * 4 + 1], (float)seg[i * 4 + 2], (float)seg[i * 4 + 3]);
            GL20.glUniform1f((int)uRadius[i], (float)radius[i]);
            GL20.glUniform1f((int)uDone[i], (float)done[i]);
        }
    }

    public static void end() {
        GL20.glUseProgram((int)previous);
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
        if (!OpenGlHelper.field_148824_g) {
            broken = true;
            return;
        }
        String vertex = ShaderFiles.text(VERT);
        String fragment = ShaderFiles.text(FRAG);
        if (vertex == null || fragment == null) {
            return;
        }
        int before = GlSave.boundProgram();
        try {
            int vs = EraseShader.shader(35633, vertex);
            int fs = EraseShader.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                EraseShader.fail("the shader did not compile");
                return;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Erase shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                EraseShader.fail("the shader did not link");
                return;
            }
            program = p;
            uOrigin = GL20.glGetUniformLocation((int)p, (CharSequence)"uOrigin");
            uRight = GL20.glGetUniformLocation((int)p, (CharSequence)"uRight");
            uUp = GL20.glGetUniformLocation((int)p, (CharSequence)"uUp");
            for (int i = 0; i < 3; ++i) {
                EraseShader.uSeg[i] = GL20.glGetUniformLocation((int)p, (CharSequence)("uSeg[" + i + "]"));
                EraseShader.uRadius[i] = GL20.glGetUniformLocation((int)p, (CharSequence)("uRadius[" + i + "]"));
                EraseShader.uDone[i] = GL20.glGetUniformLocation((int)p, (CharSequence)("uDone[" + i + "]"));
            }
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Erase shader setup failed", e);
            EraseShader.fail("shader setup failed");
        }
        finally {
            GL20.glUseProgram((int)before);
        }
    }

    private static int shader(int type, String source) {
        int s = GL20.glCreateShader((int)type);
        GL20.glShaderSource((int)s, (CharSequence)source);
        GL20.glCompileShader((int)s);
        if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
            FuriahsVisuals.LOG.warn("Erase shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    private static void fail(String reason) {
        if (!broken) {
            broken = true;
            program = 0;
            FuriahsVisuals.LOG.warn("Erase shader switched off ({}); erased bodies fade out instead", new Object[]{reason});
        }
    }

    static {
        filesGeneration = -1;
        uSeg = new int[3];
        uRadius = new int[3];
        uDone = new int[3];
    }
}


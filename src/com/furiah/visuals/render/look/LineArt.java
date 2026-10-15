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

public final class LineArt {
    private static final String VERT = "look/lineart.vsh";
    private static final String FRAG = "look/lineart.fsh";
    private static boolean compiled;
    private static boolean broken;
    private static boolean forceFallback;
    private static int filesGeneration;
    private static int program;
    private static int uTexel;
    private static int uLevels;
    private static int uFill;
    private static int uInner;
    private static int previous;

    private LineArt() {
    }

    public static boolean usable() {
        if (forceFallback || OptiFineCompat.shadersActive()) {
            return false;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            LineArt.compile();
        }
        return program != 0 && !broken;
    }

    public static void begin(int levels, float fill, float inner) {
        previous = GlSave.boundProgram();
        GL20.glUseProgram((int)program);
        GL20.glUniform2f((int)uTexel, (float)0.001953125f, (float)0.0013020834f);
        GL20.glUniform1f((int)uLevels, (float)Math.max(1, levels));
        GL20.glUniform1f((int)uFill, (float)Math.max(0.0f, Math.min(1.0f, fill)));
        GL20.glUniform1f((int)uInner, (float)Math.max(0.05f, inner));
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
            int vs = LineArt.shader(35633, vertex);
            int fs = LineArt.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                LineArt.fail("the shader did not compile");
                return;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Line art shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                LineArt.fail("the shader did not link");
                return;
            }
            program = p;
            uTexel = GL20.glGetUniformLocation((int)p, (CharSequence)"uTexel");
            uLevels = GL20.glGetUniformLocation((int)p, (CharSequence)"uLevels");
            uFill = GL20.glGetUniformLocation((int)p, (CharSequence)"uFill");
            uInner = GL20.glGetUniformLocation((int)p, (CharSequence)"uInner");
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Line art shader setup failed", e);
            LineArt.fail("shader setup failed");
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
            FuriahsVisuals.LOG.warn("Line art shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    private static void fail(String reason) {
        if (!broken) {
            broken = true;
            program = 0;
            FuriahsVisuals.LOG.warn("Line art shader switched off ({}); portraits show in full color instead", new Object[]{reason});
        }
    }

    public static String stateForTest() {
        if (forceFallback) {
            return "fallback (asked)";
        }
        if (OptiFineCompat.shadersActive()) {
            return "fallback (shader pack)";
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            LineArt.compile();
        }
        return program != 0 && !broken ? "shader" : "fallback (no shader)";
    }

    public static void forceFallbackForTest(boolean on) {
        forceFallback = on;
    }

    static {
        filesGeneration = -1;
    }
}


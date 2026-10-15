/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.OpenGlHelper
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.fx.kit;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.OptiFineCompat;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL20;

public final class Halftone {
    private static final String VERT = "kit/halftone.vsh";
    private static final String FRAG = "kit/halftone.fsh";
    private static boolean compiled;
    private static boolean broken;
    private static boolean forceFallback;
    private static int filesGeneration;
    private static int program;
    private static int uPeriod;
    private static int uDot;
    private static int uAmount;
    private static int previous;

    private Halftone() {
    }

    public static boolean usable() {
        if (forceFallback || OptiFineCompat.shadersActive()) {
            return false;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            Halftone.compile();
        }
        return program != 0 && !broken;
    }

    public static void begin(float periodPx, int dotColor, float amount) {
        previous = GlSave.boundProgram();
        GL20.glUseProgram((int)program);
        GL20.glUniform1f((int)uPeriod, (float)Math.max(2.0f, periodPx));
        GL20.glUniform4f((int)uDot, (float)((float)(dotColor >> 16 & 0xFF) / 255.0f), (float)((float)(dotColor >> 8 & 0xFF) / 255.0f), (float)((float)(dotColor & 0xFF) / 255.0f), (float)((float)(dotColor >>> 24) / 255.0f));
        GL20.glUniform1f((int)uAmount, (float)Math.max(0.0f, Math.min(1.0f, amount)));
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
            int vs = Halftone.shader(35633, vertex);
            int fs = Halftone.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                Halftone.fail("the shader did not compile");
                return;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Halftone shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                Halftone.fail("the shader did not link");
                return;
            }
            program = p;
            uPeriod = GL20.glGetUniformLocation((int)p, (CharSequence)"uPeriod");
            uDot = GL20.glGetUniformLocation((int)p, (CharSequence)"uDot");
            uAmount = GL20.glGetUniformLocation((int)p, (CharSequence)"uAmount");
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Halftone shader setup failed", e);
            Halftone.fail("shader setup failed");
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
            FuriahsVisuals.LOG.warn("Halftone shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    private static void fail(String reason) {
        if (!broken) {
            broken = true;
            program = 0;
            FuriahsVisuals.LOG.warn("Halftone shader switched off ({}); comic fills use their printed dots instead", new Object[]{reason});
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
            Halftone.compile();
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


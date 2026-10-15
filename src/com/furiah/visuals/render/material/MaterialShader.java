/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.OpenGlHelper
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.render.material;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.OptiFineCompat;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class MaterialShader {
    private static final String VERT = "material/material.vsh";
    private static final String FRAG = "material/material.fsh";
    private static boolean compiled;
    private static boolean broken;
    private static int filesGeneration;
    private static int program;
    private static int uTintable;
    private static int uLight;
    private static int uRim;
    private static int uGlass;
    private static int previous;
    private static boolean checked;
    private static boolean askDriver;
    private static Boolean forceFallback;

    private MaterialShader() {
    }

    static void forceFallbackForTest(Boolean on) {
        forceFallback = on;
    }

    static boolean usable() {
        if (forceFallback != null && forceFallback.booleanValue()) {
            return false;
        }
        if (OptiFineCompat.shadersActive()) {
            return false;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            MaterialShader.compile();
        }
        return program != 0 && !broken;
    }

    static void begin(boolean tintable, float light, int rimColor, float rim, boolean glass) {
        previous = MaterialShader.boundProgram();
        GL20.glUseProgram((int)program);
        GL20.glUniform1f((int)uTintable, (float)(tintable ? 1.0f : 0.0f));
        GL20.glUniform1f((int)uLight, (float)light);
        GL20.glUniform4f((int)uRim, (float)((float)(rimColor >> 16 & 0xFF) / 255.0f), (float)((float)(rimColor >> 8 & 0xFF) / 255.0f), (float)((float)(rimColor & 0xFF) / 255.0f), (float)rim);
        GL20.glUniform1f((int)uGlass, (float)(glass ? 1.0f : 0.0f));
    }

    static void end() {
        GL20.glUseProgram((int)previous);
    }

    private static int boundProgram() {
        int tracked = GlSave.trackedProgram();
        if (tracked >= 0) {
            return tracked;
        }
        if (!checked || askDriver) {
            int p = GL11.glGetInteger((int)35725);
            if (!checked) {
                checked = true;
                askDriver = p != 0;
            }
            return p;
        }
        return 0;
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
            FuriahsVisuals.LOG.info("Materials: no shader support here; the fallback shades them");
            return;
        }
        String vertex = ShaderFiles.text(VERT);
        String fragment = ShaderFiles.text(FRAG);
        if (vertex == null || fragment == null) {
            return;
        }
        int before = MaterialShader.boundProgram();
        try {
            int vs = MaterialShader.shader(35633, vertex);
            int fs = MaterialShader.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                MaterialShader.fail("it did not compile");
                return;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            GL20.glDeleteShader((int)vs);
            GL20.glDeleteShader((int)fs);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Material shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                GL20.glDeleteProgram((int)p);
                MaterialShader.fail("it did not link");
                return;
            }
            program = p;
            uTintable = GL20.glGetUniformLocation((int)p, (CharSequence)"uTintable");
            uLight = GL20.glGetUniformLocation((int)p, (CharSequence)"uLight");
            uRim = GL20.glGetUniformLocation((int)p, (CharSequence)"uRim");
            uGlass = GL20.glGetUniformLocation((int)p, (CharSequence)"uGlass");
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uMatcap"), (int)0);
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Material shader setup failed", e);
            MaterialShader.fail("its setup failed");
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
            FuriahsVisuals.LOG.warn("Material shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            GL20.glDeleteShader((int)s);
            return 0;
        }
        return s;
    }

    private static void fail(String why) {
        broken = true;
        program = 0;
        FuriahsVisuals.LOG.warn("Material shader switched off ({}); the fallback shades materials", new Object[]{why});
    }

    static String stateForTest() {
        MaterialShader.usable();
        if (forceFallback != null && forceFallback.booleanValue()) {
            return "fallback (asked)";
        }
        if (OptiFineCompat.shadersActive()) {
            return "fallback (shader pack)";
        }
        return program != 0 && !broken ? "shader" : "fallback (no shader)";
    }

    static {
        filesGeneration = -1;
    }
}


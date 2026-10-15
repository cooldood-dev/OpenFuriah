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
import com.furiah.visuals.render.look.BodyLook;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL20;

public final class ItemLookShader {
    private static final String VERT = "look/item.vsh";
    private static final String FRAG = "look/item.fsh";
    private static boolean compiled;
    private static boolean broken;
    private static int filesGeneration;
    private static int program;
    private static int uLook;
    private static int uTint;
    private static int uLevels;
    private static int previous;

    private ItemLookShader() {
    }

    public static boolean usable() {
        if (OptiFineCompat.shadersActive()) {
            return false;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            ItemLookShader.compile();
        }
        return program != 0 && !broken;
    }

    public static void begin(BodyLook look, int tint, int levels) {
        previous = GlSave.boundProgram();
        GL20.glUseProgram((int)program);
        GL20.glUniform1i((int)uLook, (int)look.ordinal());
        GL20.glUniform4f((int)uTint, (float)((float)(tint >> 16 & 0xFF) / 255.0f), (float)((float)(tint >> 8 & 0xFF) / 255.0f), (float)((float)(tint & 0xFF) / 255.0f), (float)1.0f);
        GL20.glUniform1f((int)uLevels, (float)Math.max(2, levels));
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
            int vs = ItemLookShader.shader(35633, vertex);
            int fs = ItemLookShader.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                broken = true;
                return;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Item look shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                broken = true;
                return;
            }
            program = p;
            uLook = GL20.glGetUniformLocation((int)p, (CharSequence)"uLook");
            uTint = GL20.glGetUniformLocation((int)p, (CharSequence)"uTint");
            uLevels = GL20.glGetUniformLocation((int)p, (CharSequence)"uLevels");
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uLightmap"), (int)1);
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Item look shader setup failed; held items keep their colors in the body looks", e);
            broken = true;
            program = 0;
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
            FuriahsVisuals.LOG.warn("Item look shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    static {
        filesGeneration = -1;
    }
}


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
import com.furiah.visuals.render.Textures;
import java.util.Random;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL20;

public final class GlassCells {
    private static final String VERT = "look/glasscells.vsh";
    private static final String FRAG = "look/glasscells.fsh";
    private static boolean compiled;
    private static boolean broken;
    private static boolean forceFallback;
    private static int filesGeneration;
    private static int program;
    private static int uSpan;
    private static int uOff;
    private static int uCell;
    private static int uLeadW;
    private static int uLead;
    private static int uPalette;
    private static int uPortrait;
    private static int uLight;
    private static int uLightColor;
    private static int uGone;
    private static int uRange;
    private static int uGlow;
    private static int uDim;
    private static int uOpacity;
    private static final int[] uSet;
    private static final int[] uBack;
    private static int previous;
    private static int leadTexture;

    private GlassCells() {
    }

    public static boolean available() {
        if (forceFallback || OptiFineCompat.shadersActive()) {
            return false;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            GlassCells.compile();
        }
        return program != 0 && !broken;
    }

    public static void begin(float spanU, float spanV, float offU, float offV, float cell, float leadW, int lead, int[] set, int[] back, int palette, boolean portrait, float light, int lightColor, float gone, float bottom, float height, float glow, float dim, float opacity) {
        previous = GlSave.boundProgram();
        GL20.glUseProgram((int)program);
        GL20.glUniform2f((int)uSpan, (float)spanU, (float)spanV);
        GL20.glUniform2f((int)uOff, (float)offU, (float)offV);
        GL20.glUniform1f((int)uCell, (float)Math.max(0.01f, cell));
        GL20.glUniform1f((int)uLeadW, (float)leadW);
        GlassCells.rgb(uLead, lead);
        for (int i = 0; i < 4; ++i) {
            GlassCells.rgb(uSet[i], set[i]);
            GlassCells.rgb(uBack[i], back[i]);
        }
        GL20.glUniform1f((int)uPalette, (float)palette);
        GL20.glUniform1f((int)uPortrait, (float)(portrait ? 1.0f : 0.0f));
        GL20.glUniform1f((int)uLight, (float)light);
        GlassCells.rgb(uLightColor, lightColor);
        GL20.glUniform1f((int)uGone, (float)gone);
        GL20.glUniform2f((int)uRange, (float)bottom, (float)height);
        GL20.glUniform1f((int)uGlow, (float)glow);
        GL20.glUniform1f((int)uDim, (float)dim);
        GL20.glUniform1f((int)uOpacity, (float)opacity);
    }

    private static void rgb(int location, int color) {
        GL20.glUniform3f((int)location, (float)((float)(color >> 16 & 0xFF) / 255.0f), (float)((float)(color >> 8 & 0xFF) / 255.0f), (float)((float)(color & 0xFF) / 255.0f));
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
            int vs = GlassCells.shader(35633, vertex);
            int fs = GlassCells.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                GlassCells.fail("the shader did not compile");
                return;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Glass cells shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                GlassCells.fail("the shader did not link");
                return;
            }
            program = p;
            uSpan = GL20.glGetUniformLocation((int)p, (CharSequence)"uSpan");
            uOff = GL20.glGetUniformLocation((int)p, (CharSequence)"uOff");
            uCell = GL20.glGetUniformLocation((int)p, (CharSequence)"uCell");
            uLeadW = GL20.glGetUniformLocation((int)p, (CharSequence)"uLeadW");
            uLead = GL20.glGetUniformLocation((int)p, (CharSequence)"uLead");
            for (int i = 0; i < 4; ++i) {
                GlassCells.uSet[i] = GL20.glGetUniformLocation((int)p, (CharSequence)("uSet" + i));
                GlassCells.uBack[i] = GL20.glGetUniformLocation((int)p, (CharSequence)("uBack" + i));
            }
            uPalette = GL20.glGetUniformLocation((int)p, (CharSequence)"uPalette");
            uPortrait = GL20.glGetUniformLocation((int)p, (CharSequence)"uPortrait");
            uLight = GL20.glGetUniformLocation((int)p, (CharSequence)"uLight");
            uLightColor = GL20.glGetUniformLocation((int)p, (CharSequence)"uLightColor");
            uGone = GL20.glGetUniformLocation((int)p, (CharSequence)"uGone");
            uRange = GL20.glGetUniformLocation((int)p, (CharSequence)"uRange");
            uGlow = GL20.glGetUniformLocation((int)p, (CharSequence)"uGlow");
            uDim = GL20.glGetUniformLocation((int)p, (CharSequence)"uDim");
            uOpacity = GL20.glGetUniformLocation((int)p, (CharSequence)"uOpacity");
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Glass cells shader setup failed", e);
            GlassCells.fail("shader setup failed");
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
            FuriahsVisuals.LOG.warn("Glass cells shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    private static void fail(String reason) {
        if (!broken) {
            broken = true;
            program = 0;
            FuriahsVisuals.LOG.warn("Glass cells shader switched off ({}); windows show their figure under a lead pattern instead", new Object[]{reason});
        }
    }

    public static int leadTexture() {
        if (leadTexture == 0) {
            int size = 128;
            int cells = 4;
            float cell = (float)size / (float)cells;
            Random r = new Random(370631L);
            float[] jx = new float[cells * cells];
            float[] jy = new float[cells * cells];
            for (int k = 0; k < jx.length; ++k) {
                jx[k] = 0.15f + 0.7f * r.nextFloat();
                jy[k] = 0.15f + 0.7f * r.nextFloat();
            }
            int[] px = new int[size * size];
            for (int y = 0; y < size; ++y) {
                int cj = (int)((float)y / cell);
                for (int x = 0; x < size; ++x) {
                    int ci = (int)((float)x / cell);
                    float d1 = Float.MAX_VALUE;
                    float d2 = Float.MAX_VALUE;
                    for (int dj = -1; dj <= 1; ++dj) {
                        for (int di = -1; di <= 1; ++di) {
                            int k = (cj + dj + cells) % cells * cells + (ci + di + cells) % cells;
                            float dx = (float)x + 0.5f - ((float)(ci + di) + jx[k]) * cell;
                            float dy = (float)y + 0.5f - ((float)(cj + dj) + jy[k]) * cell;
                            float d = (float)Math.sqrt(dx * dx + dy * dy);
                            if (d < d1) {
                                d2 = d1;
                                d1 = d;
                                continue;
                            }
                            if (!(d < d2)) continue;
                            d2 = d;
                        }
                    }
                    float edge = (d2 - d1) * 0.5f;
                    float a = Math.max(0.0f, Math.min(1.0f, (2.6f - edge) / 1.2f));
                    px[y * size + x] = Math.round(a * 255.0f) << 24 | 0xFFFFFF;
                }
            }
            leadTexture = Textures.uploadImage(px, size, size, true, true);
        }
        return leadTexture;
    }

    public static String stateForTest() {
        if (forceFallback) {
            return "fallback (asked)";
        }
        if (OptiFineCompat.shadersActive()) {
            return "fallback (shader pack)";
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            GlassCells.compile();
        }
        return program != 0 && !broken ? "shader" : "fallback (no shader)";
    }

    public static void forceFallbackForTest(boolean on) {
        forceFallback = on;
    }

    static {
        filesGeneration = -1;
        uSet = new int[4];
        uBack = new int[4];
    }
}


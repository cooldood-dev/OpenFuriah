/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.OpenGlHelper
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.render;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.OptiFineCompat;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL20;

public final class DissolveShader {
    private static final String VERT = "fx/dissolve.vsh";
    private static final String FRAG = "fx/dissolve.fsh";
    private static boolean compiled;
    private static boolean broken;
    private static int filesGeneration;
    private static int program;
    private static int uOrigin;
    private static int uProgress;
    private static int uNoise;
    private static int uEdge;
    private static int uEdgeColor;
    private static int uAlpha;
    private static int uLit;
    private static int previous;

    private DissolveShader() {
    }

    public static float noiseAt(double x, double y, double z) {
        return DissolveShader.valueNoise((float)x * 7.0f, (float)y * 7.0f, (float)z * 7.0f) * 0.62f + DissolveShader.valueNoise((float)x * 19.0f, (float)y * 19.0f, (float)z * 19.0f) * 0.38f;
    }

    public static float thresholdAt(float sweep, float noise, float noiseShare, float edge) {
        float v = sweep + (noise - sweep) * noiseShare;
        return (v + edge) / (1.0f + edge);
    }

    private static float fract(float v) {
        return v - (float)Math.floor(v);
    }

    private static float hash(float x, float y, float z) {
        x = DissolveShader.fract(x * 0.3183099f + 0.1f) * 17.0f;
        y = DissolveShader.fract(y * 0.3183099f + 0.2f) * 17.0f;
        z = DissolveShader.fract(z * 0.3183099f + 0.3f) * 17.0f;
        return DissolveShader.fract(x * y * z * (x + y + z));
    }

    private static float valueNoise(float x, float y, float z) {
        float ix = (float)Math.floor(x);
        float iy = (float)Math.floor(y);
        float iz = (float)Math.floor(z);
        float fx = x - ix;
        float fy = y - iy;
        float fz = z - iz;
        fx = fx * fx * (3.0f - 2.0f * fx);
        fy = fy * fy * (3.0f - 2.0f * fy);
        fz = fz * fz * (3.0f - 2.0f * fz);
        float a = DissolveShader.mix(DissolveShader.hash(ix, iy, iz), DissolveShader.hash(ix + 1.0f, iy, iz), fx);
        float b = DissolveShader.mix(DissolveShader.hash(ix, iy + 1.0f, iz), DissolveShader.hash(ix + 1.0f, iy + 1.0f, iz), fx);
        float c = DissolveShader.mix(DissolveShader.hash(ix, iy, iz + 1.0f), DissolveShader.hash(ix + 1.0f, iy, iz + 1.0f), fx);
        float d = DissolveShader.mix(DissolveShader.hash(ix, iy + 1.0f, iz + 1.0f), DissolveShader.hash(ix + 1.0f, iy + 1.0f, iz + 1.0f), fx);
        return DissolveShader.mix(DissolveShader.mix(a, b, fy), DissolveShader.mix(c, d, fy), fz);
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static boolean available() {
        if (OptiFineCompat.shadersActive()) {
            return false;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            DissolveShader.compile();
        }
        return program != 0 && !broken;
    }

    static void begin(BodyProxy.Look look, double ox, double oy, double oz) {
        DissolveShader.begin(look, ox, oy, oz, look.lit && look.lightmap);
    }

    static void begin(BodyProxy.Look look, double ox, double oy, double oz, boolean lightmap) {
        previous = GlSave.boundProgram();
        GL20.glUseProgram((int)program);
        GL20.glUniform3f((int)uOrigin, (float)((float)ox), (float)((float)oy), (float)((float)oz));
        GL20.glUniform1f((int)uProgress, (float)Math.max(0.0f, Math.min(1.0f, look.dissolve)));
        GL20.glUniform1f((int)uNoise, (float)Math.max(0.0f, Math.min(1.0f, look.dissolveNoise)));
        GL20.glUniform1f((int)uEdge, (float)Math.max(0.005f, look.edgeWidth));
        int c = look.edgeColor;
        GL20.glUniform4f((int)uEdgeColor, (float)((float)(c >> 16 & 0xFF) / 255.0f), (float)((float)(c >> 8 & 0xFF) / 255.0f), (float)((float)(c & 0xFF) / 255.0f), (float)1.0f);
        GL20.glUniform1f((int)uAlpha, (float)look.alpha);
        GL20.glUniform1f((int)uLit, (float)(lightmap ? 1.0f : 0.0f));
    }

    static void end() {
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
            int vs = DissolveShader.shader(35633, vertex);
            int fs = DissolveShader.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                DissolveShader.fail("the shader did not compile", null);
                return;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Dissolve shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                DissolveShader.fail("the shader did not link", null);
                return;
            }
            program = p;
            uOrigin = GL20.glGetUniformLocation((int)p, (CharSequence)"uOrigin");
            uProgress = GL20.glGetUniformLocation((int)p, (CharSequence)"uProgress");
            uNoise = GL20.glGetUniformLocation((int)p, (CharSequence)"uNoise");
            uEdge = GL20.glGetUniformLocation((int)p, (CharSequence)"uEdge");
            uEdgeColor = GL20.glGetUniformLocation((int)p, (CharSequence)"uEdgeColor");
            uAlpha = GL20.glGetUniformLocation((int)p, (CharSequence)"uAlpha");
            uLit = GL20.glGetUniformLocation((int)p, (CharSequence)"uLit");
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uLightmap"), (int)1);
        }
        catch (LinkageError | RuntimeException e) {
            DissolveShader.fail("shader setup failed", e);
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
            FuriahsVisuals.LOG.warn("Dissolve shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    private static void fail(String reason, Throwable e) {
        if (!broken) {
            broken = true;
            program = 0;
            if (e != null) {
                FuriahsVisuals.LOG.warn("Dissolve shader switched off ({}); bodies fade with sparkles instead", new Object[]{reason, e});
            } else {
                FuriahsVisuals.LOG.warn("Dissolve shader switched off ({}); bodies fade with sparkles instead", new Object[]{reason});
            }
        }
    }

    static {
        filesGeneration = -1;
    }
}


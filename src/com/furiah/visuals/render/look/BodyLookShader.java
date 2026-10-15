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
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.OptiFineCompat;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL20;

public final class BodyLookShader {
    public static final int FEET_UP = 0;
    public static final int HEAD_DOWN = 1;
    public static final int FROM_POINT = 2;
    private static final String VERT = "look/body.vsh";
    private static final String FRAG = "look/body.fsh";
    private static boolean compiled;
    private static boolean broken;
    private static int filesGeneration;
    private static int program;
    private static int uRight;
    private static int uUp;
    private static int uBack;
    private static int uEye;
    private static int uLit;
    private static int uMode;
    private static int uOrigin;
    private static int uSpan;
    private static int uProgress;
    private static int uNoise;
    private static int uEdge;
    private static int uEdgeColor;
    private static int uSide;
    private static int uAlphaCut;
    private static int previous;
    private static boolean forceFallback;

    private BodyLookShader() {
    }

    public static boolean usable() {
        if (forceFallback || OptiFineCompat.shadersActive()) {
            return false;
        }
        if (!compiled || filesGeneration != AssetSource.generation()) {
            BodyLookShader.compile();
        }
        return program != 0 && !broken;
    }

    public static void begin(Camera cam, int mode, double ox, double oy, double oz, float span, float progress, float noise, float edge, int edgeColor, int side, boolean lit, float alphaCut) {
        previous = GlSave.boundProgram();
        GL20.glUseProgram((int)program);
        GL20.glUniform3f((int)uRight, (float)((float)cam.rightX), (float)((float)cam.rightY), (float)((float)cam.rightZ));
        GL20.glUniform3f((int)uUp, (float)((float)cam.upX), (float)((float)cam.upY), (float)((float)cam.upZ));
        GL20.glUniform3f((int)uBack, (float)((float)(-cam.forwardX)), (float)((float)(-cam.forwardY)), (float)((float)(-cam.forwardZ)));
        GL20.glUniform3f((int)uEye, (float)((float)cam.posX), (float)((float)cam.posY), (float)((float)cam.posZ));
        GL20.glUniform1i((int)uMode, (int)mode);
        GL20.glUniform3f((int)uOrigin, (float)((float)ox), (float)((float)oy), (float)((float)oz));
        GL20.glUniform1f((int)uSpan, (float)Math.max(0.05f, span));
        GL20.glUniform1f((int)uProgress, (float)Math.max(0.0f, Math.min(1.0f, progress)));
        GL20.glUniform1f((int)uNoise, (float)Math.max(0.0f, Math.min(1.0f, noise)));
        GL20.glUniform1f((int)uEdge, (float)Math.max(0.005f, edge));
        GL20.glUniform4f((int)uEdgeColor, (float)((float)(edgeColor >> 16 & 0xFF) / 255.0f), (float)((float)(edgeColor >> 8 & 0xFF) / 255.0f), (float)((float)(edgeColor & 0xFF) / 255.0f), (float)((float)(edgeColor >>> 24) / 255.0f));
        GL20.glUniform1f((int)uSide, (float)side);
        GL20.glUniform1f((int)uLit, (float)(lit ? 1.0f : 0.0f));
        GL20.glUniform1f((int)uAlphaCut, (float)alphaCut);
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
            int vs = BodyLookShader.shader(35633, vertex);
            int fs = BodyLookShader.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                BodyLookShader.fail("the shader did not compile");
                return;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Body look shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                BodyLookShader.fail("the shader did not link");
                return;
            }
            program = p;
            uRight = GL20.glGetUniformLocation((int)p, (CharSequence)"uRight");
            uUp = GL20.glGetUniformLocation((int)p, (CharSequence)"uUp");
            uBack = GL20.glGetUniformLocation((int)p, (CharSequence)"uBack");
            uEye = GL20.glGetUniformLocation((int)p, (CharSequence)"uEye");
            uLit = GL20.glGetUniformLocation((int)p, (CharSequence)"uLit");
            uMode = GL20.glGetUniformLocation((int)p, (CharSequence)"uMode");
            uOrigin = GL20.glGetUniformLocation((int)p, (CharSequence)"uOrigin");
            uSpan = GL20.glGetUniformLocation((int)p, (CharSequence)"uSpan");
            uProgress = GL20.glGetUniformLocation((int)p, (CharSequence)"uProgress");
            uNoise = GL20.glGetUniformLocation((int)p, (CharSequence)"uNoise");
            uEdge = GL20.glGetUniformLocation((int)p, (CharSequence)"uEdge");
            uEdgeColor = GL20.glGetUniformLocation((int)p, (CharSequence)"uEdgeColor");
            uSide = GL20.glGetUniformLocation((int)p, (CharSequence)"uSide");
            uAlphaCut = GL20.glGetUniformLocation((int)p, (CharSequence)"uAlphaCut");
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uLightmap"), (int)1);
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Body look shader setup failed", e);
            BodyLookShader.fail("shader setup failed");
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
            FuriahsVisuals.LOG.warn("Body look shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    private static void fail(String reason) {
        if (!broken) {
            broken = true;
            program = 0;
            FuriahsVisuals.LOG.warn("Body look shader switched off ({}); looks change with a crossfade instead", new Object[]{reason});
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
            BodyLookShader.compile();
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


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.module.watermark.IslandGlass;
import com.furiah.visuals.render.ColorUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

final class WheelShapes {
    static final int FILL = 0;
    static final int BORDER = 1;
    static final int GLOW = 2;
    static final int GLASS = 3;
    static final int GLINT = 4;
    static final int FILL_BORDER = 5;
    private static final String VERTEX = "weapons/wheel.vsh";
    private static final String FRAGMENT = "weapons/wheel.fsh";
    private static int program = -1;
    private static int filesGeneration = -1;
    private static int uRing;
    private static int uDir;
    private static int uSinCos;
    private static int uLift;
    private static int uRound;
    private static int uMode;
    private static int uGlint;
    private static int uTrail;
    private static int uBg;
    private static int uViewport;
    private static int uUvScale;
    private static int uUvMax;
    private static int uTint;
    private static int uBorderColor;
    private static final float[] BLUR;

    private WheelShapes() {
    }

    static boolean ready() {
        if (program < 0 || filesGeneration != AssetSource.generation()) {
            if (program > 0) {
                GL20.glDeleteProgram((int)program);
            }
            filesGeneration = AssetSource.generation();
            program = WheelShapes.compile();
        }
        return program > 0;
    }

    static void draw(float cx, float cy, float r0, float r1, double mid, double half, float gap, float round, float liftX, float liftY, int mode, float extra, int color) {
        float y1;
        float x1;
        float y0;
        float x0;
        int c;
        int n = c = Ui.alpha() >= 1.0f ? color : ColorUtil.mulAlpha(color, Ui.alpha());
        if (c >>> 24 == 0 || r1 <= 0.0f || !WheelShapes.ready()) {
            return;
        }
        float px = Ui.px;
        boolean whole = half <= 0.0 || half >= 3.141492653589793;
        GL20.glUseProgram((int)program);
        GL20.glUniform4f((int)uRing, (float)(Math.max(0.0f, r0) * px), (float)(r1 * px), (float)(whole ? 0.0f : (float)half), (float)(gap / 2.0f * px));
        float dx = (float)Math.sin(mid);
        float dy = (float)(-Math.cos(mid));
        GL20.glUniform2f((int)uDir, (float)dx, (float)dy);
        GL20.glUniform2f((int)uSinCos, (float)((float)Math.sin(half)), (float)((float)Math.cos(half)));
        GL20.glUniform2f((int)uLift, (float)(liftX * px), (float)(liftY * px));
        float maxRound = whole ? (r1 - Math.max(0.0f, r0)) / 2.0f : Math.min((r1 - Math.max(0.0f, r0)) / 2.0f, r1 * (float)Math.sin(half));
        GL20.glUniform1f((int)uRound, (float)(Math.max(0.0f, Math.min(round, maxRound - 0.5f)) * px));
        GL20.glUniform4f((int)uMode, (float)mode, (float)(Math.max(0.5f, extra) * px), (float)0.0f, (float)0.0f);
        float m = (mode == 2 ? extra : 0.0f) + 2.0f / px;
        if (whole) {
            x0 = -r1;
            y0 = -r1;
            x1 = r1;
            y1 = r1;
        } else {
            x0 = Float.MAX_VALUE;
            y0 = Float.MAX_VALUE;
            x1 = -3.4028235E38f;
            y1 = -3.4028235E38f;
            for (int k = 0; k <= 8; ++k) {
                double a = mid - half + 2.0 * half * (double)k / 8.0;
                float sx = (float)Math.sin(a);
                float sy = (float)(-Math.cos(a));
                for (float r : new float[]{Math.max(0.0f, r0), r1}) {
                    x0 = Math.min(x0, sx * r);
                    x1 = Math.max(x1, sx * r);
                    y0 = Math.min(y0, sy * r);
                    y1 = Math.max(y1, sy * r);
                }
            }
            float bulge = r1 * (1.0f - (float)Math.cos(half / 8.0)) + 1.0f;
            x0 -= bulge;
            y0 -= bulge;
            x1 += bulge;
            y1 += bulge;
        }
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        WheelShapes.vertex(wr, cx, cy, x0 += liftX - m, y1 += liftY + m, px, c);
        WheelShapes.vertex(wr, cx, cy, x1 += liftX + m, y1, px, c);
        WheelShapes.vertex(wr, cx, cy, x1, y0 += liftY - m, px, c);
        WheelShapes.vertex(wr, cx, cy, x0, y0, px, c);
        Tessellator.func_178181_a().func_78381_a();
        GL20.glUseProgram((int)Ui.outerProgram());
    }

    private static void vertex(WorldRenderer wr, float cx, float cy, float lx, float ly, float px, int c) {
        wr.func_181662_b((double)(cx + lx), (double)(cy + ly), 0.0).func_181673_a((double)(lx * px), (double)(ly * px)).func_181669_b(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, c >>> 24).func_181675_d();
    }

    static void fillBorder(float cx, float cy, float r0, float r1, double mid, double half, float gap, float round, float liftX, float liftY, int fill, float width, int border) {
        int b;
        if (!WheelShapes.ready()) {
            return;
        }
        int n = b = Ui.alpha() >= 1.0f ? border : ColorUtil.mulAlpha(border, Ui.alpha());
        if (b >>> 24 == 0) {
            WheelShapes.draw(cx, cy, r0, r1, mid, half, gap, round, liftX, liftY, 0, 0.0f, fill);
            return;
        }
        GL20.glUseProgram((int)program);
        GL20.glUniform4f((int)uBorderColor, (float)((float)ColorUtil.red(b) / 255.0f), (float)((float)ColorUtil.green(b) / 255.0f), (float)((float)ColorUtil.blue(b) / 255.0f), (float)((float)ColorUtil.alpha(b) / 255.0f));
        int f = fill >>> 24 == 0 ? fill & 0xFFFFFF | 0x1000000 : fill;
        WheelShapes.draw(cx, cy, r0, r1, mid, half, gap, round, liftX, liftY, 5, width, f);
    }

    static void glint(float cx, float cy, float r0, float r1, double mid, double half, float gap, float round, float band, float halfWidth, float angle, float trail, int color) {
        if (!WheelShapes.ready() || halfWidth <= 0.0f) {
            return;
        }
        GL20.glUseProgram((int)program);
        GL20.glUniform4f((int)uGlint, (float)((float)Math.cos(angle)), (float)((float)Math.sin(angle)), (float)band, (float)halfWidth);
        GL20.glUniform1f((int)uTrail, (float)trail);
        WheelShapes.draw(cx, cy, r0, r1, mid, half, gap, round, 0.0f, 0.0f, 4, 0.0f, color);
    }

    static boolean glass(float cx, float cy, float r0, float r1, double mid, double half, float gap, float round, float liftX, float liftY, int tint, float alpha) {
        if (!WheelShapes.ready() || !IslandGlass.blurSource(BLUR)) {
            return false;
        }
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179098_w();
        GL20.glUseProgram((int)program);
        GlStateManager.func_179144_i((int)((int)BLUR[0]));
        GL20.glUniform4f((int)uViewport, (float)BLUR[1], (float)BLUR[2], (float)BLUR[3], (float)BLUR[4]);
        GL20.glUniform2f((int)uUvScale, (float)BLUR[5], (float)BLUR[6]);
        GL20.glUniform2f((int)uUvMax, (float)BLUR[7], (float)BLUR[8]);
        GL20.glUniform4f((int)uTint, (float)((float)ColorUtil.red(tint) / 255.0f), (float)((float)ColorUtil.green(tint) / 255.0f), (float)((float)ColorUtil.blue(tint) / 255.0f), (float)((float)ColorUtil.alpha(tint) / 255.0f));
        WheelShapes.draw(cx, cy, r0, r1, mid, half, gap, round, liftX, liftY, 3, 0.0f, ColorUtil.withAlpha(-1, Math.max(0.0f, Math.min(1.0f, alpha))));
        return true;
    }

    private static int compile() {
        try {
            if (!GLContext.getCapabilities().OpenGL20) {
                return 0;
            }
            String vertex = ShaderFiles.text(VERTEX);
            String fragment = ShaderFiles.text(FRAGMENT);
            if (vertex == null || fragment == null) {
                return 0;
            }
            int vs = WheelShapes.shader(35633, vertex);
            int fs = WheelShapes.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                return 0;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Weapon wheel shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                return 0;
            }
            uRing = GL20.glGetUniformLocation((int)p, (CharSequence)"uRing");
            uDir = GL20.glGetUniformLocation((int)p, (CharSequence)"uDir");
            uSinCos = GL20.glGetUniformLocation((int)p, (CharSequence)"uSinCos");
            uLift = GL20.glGetUniformLocation((int)p, (CharSequence)"uLift");
            uRound = GL20.glGetUniformLocation((int)p, (CharSequence)"uRound");
            uMode = GL20.glGetUniformLocation((int)p, (CharSequence)"uMode");
            uGlint = GL20.glGetUniformLocation((int)p, (CharSequence)"uGlint");
            uTrail = GL20.glGetUniformLocation((int)p, (CharSequence)"uTrail");
            uBg = GL20.glGetUniformLocation((int)p, (CharSequence)"uBg");
            uViewport = GL20.glGetUniformLocation((int)p, (CharSequence)"uViewport");
            uUvScale = GL20.glGetUniformLocation((int)p, (CharSequence)"uUvScale");
            uUvMax = GL20.glGetUniformLocation((int)p, (CharSequence)"uUvMax");
            uTint = GL20.glGetUniformLocation((int)p, (CharSequence)"uTint");
            uBorderColor = GL20.glGetUniformLocation((int)p, (CharSequence)"uBorderColor");
            int previous = GL11.glGetInteger((int)35725);
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)uBg, (int)0);
            GL20.glUseProgram((int)previous);
            return p;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Weapon wheel shader unavailable", (Throwable)e);
            return 0;
        }
    }

    private static int shader(int type, String source) {
        int s = GL20.glCreateShader((int)type);
        GL20.glShaderSource((int)s, (CharSequence)source);
        GL20.glCompileShader((int)s);
        if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
            FuriahsVisuals.LOG.warn("Weapon wheel shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    static {
        BLUR = new float[9];
    }
}


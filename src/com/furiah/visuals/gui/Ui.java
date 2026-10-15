/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.item.ItemStack
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.SmoothFont;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.UiProbe;
import com.furiah.visuals.hud.HudGl;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Textures;
import java.nio.IntBuffer;
import java.util.HashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

public final class Ui {
    public static float px = 2.0f;
    public static float offsetY;
    public static SmoothFont font;
    public static SmoothFont bold;
    public static SmoothFont heavy;
    private static float alpha;
    private static final float[] ALPHA_STACK;
    private static int alphaDepth;
    private static final float[] SCISSOR;
    private static int scissorDepth;
    private static int program;
    private static int uHalf;
    private static int uRadius;
    private static int uBorder;
    private static int uSoft;
    private static int uChecker;
    private static int uFade;
    private static int imageProgram;
    private static int uImageHalf;
    private static int uImageRadius;
    private static int uImageCenter;
    private static int uImagePx;
    private static int uImageFade;
    private static int glintProgram;
    private static int uGlintHalf;
    private static int uGlintRadius;
    private static int uGlintAxis;
    private static int uGlintBand;
    private static int uGlintFade;
    private static int texProgram;
    private static int uTexFade;
    private static int fadeXProgram;
    private static int uFadeX;
    private static int fadeXOuter;
    private static boolean fadeXOn;
    private static final float[] FADE_OFF;
    private static final float[] FADE;
    private static boolean fadeOn;
    private static int fadeVersion;
    private static int shapeFadeSent;
    private static int imageFadeSent;
    private static int glintFadeSent;
    private static int texFadeSent;
    private static Boolean shadersAvailable;
    private static int outerProgram;
    private static boolean outerScissor;
    private static final IntBuffer OUTER_SCISSOR_BOX;
    private static final String VERTEX = "gui/ui.vsh";
    private static final String FRAGMENT = "gui/ui_shape.fsh";
    private static final String IMAGE_VERTEX = "gui/ui_image.vsh";
    private static final String IMAGE_FRAGMENT = "gui/ui_image.fsh";
    private static final String TEX_FRAGMENT = "gui/ui_tex.fsh";
    private static final String FADE_X_FRAGMENT = "gui/ui_fade_x.fsh";
    private static final String GLINT_FRAGMENT = "gui/ui_glint.fsh";
    private static final String ARC_FRAGMENT = "gui/ui_arc.fsh";
    private static int arcProgram;
    private static int uArcArc;
    private static int uArcAngles;
    private static int uArcRound;
    private static int uArcFade;
    private static int uArcPremul;
    private static int arcFadeSent;
    private static int uPremul;
    private static boolean premul;
    private static float menuPx;
    private static float menuTextPx;
    private static final float[][] seenSizes;
    private static final int[] seenCount;
    private static int filesGeneration;
    private static final int[] SHADE_STACK;
    private static int shadeDepth;
    private static boolean quickFrame;
    private static boolean imageHeld;
    private static boolean imageBound;

    public static void premultiplied(boolean on) {
        premul = on;
    }

    private Ui() {
    }

    public static void arc(float cx, float cy, float radius, float thickness, float startDeg, float sweepDeg, boolean roundEnds, int color) {
        int c = Ui.fade(color);
        if (c >>> 24 == 0 || thickness <= 0.0f || radius <= 0.0f || sweepDeg <= 0.0f) {
            return;
        }
        if (arcProgram < 0 && (arcProgram = Ui.compileWith(ARC_FRAGMENT, "Arc")) > 0) {
            uArcArc = GL20.glGetUniformLocation((int)arcProgram, (CharSequence)"uArc");
            uArcAngles = GL20.glGetUniformLocation((int)arcProgram, (CharSequence)"uAngles");
            uArcRound = GL20.glGetUniformLocation((int)arcProgram, (CharSequence)"uRound");
            uArcFade = GL20.glGetUniformLocation((int)arcProgram, (CharSequence)"uFade");
            uArcPremul = GL20.glGetUniformLocation((int)arcProgram, (CharSequence)"uPremul");
            arcFadeSent = -1;
        }
        if (arcProgram <= 0) {
            return;
        }
        GL20.glUseProgram((int)arcProgram);
        arcFadeSent = Ui.sendFade(uArcFade, arcFadeSent);
        GL20.glUniform1f((int)uArcPremul, (float)(premul ? 1.0f : 0.0f));
        GL20.glUniform2f((int)uArcArc, (float)(radius * px), (float)(thickness * px / 2.0f));
        float start = (float)Math.toRadians((startDeg % 360.0f + 360.0f) % 360.0f);
        GL20.glUniform2f((int)uArcAngles, (float)start, (float)((float)Math.toRadians(Math.min(sweepDeg, 360.0f))));
        GL20.glUniform1f((int)uArcRound, (float)(roundEnds ? 1.0f : 0.0f));
        float m = radius + thickness / 2.0f + 1.5f / px;
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        Ui.quad(wr, cx, cy, cx - m, cy - m, cx + m, cy + m, c, c, c, c);
        Tessellator.func_178181_a().func_78381_a();
        GL20.glUseProgram((int)outerProgram);
    }

    public static void line(float x0, float y0, float x1, float y1, float thickness, boolean roundEnds, int color) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float len = (float)Math.sqrt(dx * dx + dy * dy);
        if (len <= 0.0f || thickness <= 0.0f) {
            return;
        }
        float cx = (x0 + x1) / 2.0f;
        float cy = (y0 + y1) / 2.0f;
        float w = roundEnds ? len + thickness : len;
        float deg = (float)Math.toDegrees(Math.atan2(dy, dx));
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)cx, (float)cy, (float)0.0f);
        if (deg != 0.0f) {
            GlStateManager.func_179114_b((float)deg, (float)0.0f, (float)0.0f, (float)1.0f);
        }
        Ui.roundRect(-w / 2.0f, -thickness / 2.0f, w, thickness, roundEnds ? thickness / 2.0f : 0.0f, color);
        GlStateManager.func_179121_F();
    }

    private static int compileWith(String fragment, String what) {
        try {
            if (!GLContext.getCapabilities().OpenGL20) {
                return 0;
            }
            int vs = Ui.shader(35633, VERTEX);
            int fs = Ui.shader(35632, fragment);
            if (vs == 0 || fs == 0) {
                return 0;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("{} shader failed to link: {}", new Object[]{what, GL20.glGetProgramInfoLog((int)p, (int)2048)});
                return 0;
            }
            return p;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("{} shader unavailable", new Object[]{what, e});
            return 0;
        }
    }

    public static void ensureFonts() {
        if (font == null) {
            SmoothFont[] fonts = SmoothFont.createDefaults();
            font = fonts[0];
            bold = fonts[1];
            heavy = fonts[2];
        }
    }

    static void setScale(float pixelsPerUnit, float textPixelsPerUnit) {
        px = pixelsPerUnit;
        menuPx = pixelsPerUnit;
        if (menuTextPx < 0.0f || font == null) {
            menuTextPx = textPixelsPerUnit;
            return;
        }
        if (Math.abs(textPixelsPerUnit - menuTextPx) <= 0.001f) {
            return;
        }
        SmoothFont[] fonts = new SmoothFont[]{font, bold, heavy};
        boolean built = false;
        boolean ready = true;
        for (int f = 0; f < 3; ++f) {
            for (int i = 0; i < seenCount[f]; ++i) {
                int p = SmoothFont.pixelSize(seenSizes[f][i], textPixelsPerUnit);
                if (fonts[f].has(p)) continue;
                if (!built) {
                    fonts[f].warm(p);
                    built = true;
                    continue;
                }
                ready = false;
            }
        }
        if (ready) {
            float old = menuTextPx;
            menuTextPx = textPixelsPerUnit;
            for (int f = 0; f < 3; ++f) {
                HashSet<Integer> keep = new HashSet<Integer>();
                for (int i = 0; i < seenCount[f]; ++i) {
                    keep.add(SmoothFont.pixelSize(seenSizes[f][i], textPixelsPerUnit));
                    keep.add(SmoothFont.pixelSize(seenSizes[f][i], old));
                }
                fonts[f].retain(keep);
            }
        }
    }

    static void endMenuScale() {
        menuPx = -1.0f;
        menuTextPx = -1.0f;
        Ui.seenCount[2] = 0;
        Ui.seenCount[1] = 0;
        Ui.seenCount[0] = 0;
    }

    private static float textPx() {
        return px == menuPx ? menuTextPx : px;
    }

    private static void noteSize(SmoothFont f, float size) {
        if (px != menuPx) {
            return;
        }
        int fi = f == font ? 0 : (f == bold ? 1 : 2);
        float[] arr = seenSizes[fi];
        int n = seenCount[fi];
        for (int i = 0; i < n; ++i) {
            if (arr[i] != size) continue;
            return;
        }
        if (n < arr.length) {
            arr[n] = size;
            Ui.seenCount[fi] = n + 1;
        }
    }

    public static void pushAlpha(float a) {
        Ui.ALPHA_STACK[Ui.alphaDepth++] = alpha;
        alpha *= Math.max(0.0f, Math.min(1.0f, a));
    }

    public static void popAlpha() {
        alpha = ALPHA_STACK[--alphaDepth];
    }

    public static void pushAlphaAbsolute(float a) {
        Ui.ALPHA_STACK[Ui.alphaDepth++] = alpha;
        alpha = Math.max(0.0f, Math.min(1.0f, a));
    }

    public static float alpha() {
        return alpha;
    }

    static void resetStacks() {
        alpha = 1.0f;
        alphaDepth = 0;
        scissorDepth = 0;
        if (fadeOn) {
            Ui.popFadeV();
        }
    }

    public static void pushFadeV(float top, float fadeTop, float bottom, float fadeBottom) {
        float b;
        int displayHeight = Minecraft.func_71410_x().field_71440_d;
        float t = (float)displayHeight - (top + offsetY) * px;
        Ui.FADE[0] = b = (float)displayHeight - (bottom + offsetY) * px;
        Ui.FADE[1] = Math.max(b + 0.01f, b + Math.max(0.0f, fadeBottom) * px);
        Ui.FADE[3] = t;
        Ui.FADE[2] = Math.min(t - 0.01f, t - Math.max(0.0f, fadeTop) * px);
        fadeOn = true;
        ++fadeVersion;
    }

    public static void popFadeV() {
        System.arraycopy(FADE_OFF, 0, FADE, 0, 4);
        fadeOn = false;
        ++fadeVersion;
    }

    private static int sendFade(int location, int sent) {
        if (sent != fadeVersion) {
            GL20.glUniform4f((int)location, (float)FADE[0], (float)FADE[1], (float)FADE[2], (float)FADE[3]);
        }
        return fadeVersion;
    }

    private static boolean beginTextured() {
        if (!fadeOn) {
            return false;
        }
        if (texProgram < 0) {
            texProgram = Ui.compileTextured();
        }
        if (texProgram == 0) {
            return false;
        }
        GL20.glUseProgram((int)texProgram);
        texFadeSent = Ui.sendFade(uTexFade, texFadeSent);
        return true;
    }

    private static void endTextured(boolean used) {
        if (used) {
            GL20.glUseProgram((int)outerProgram);
        }
    }

    private static void checkFiles() {
        int g = AssetSource.generation();
        if (g == filesGeneration) {
            return;
        }
        filesGeneration = g;
        for (int p : new int[]{program, imageProgram, glintProgram, texProgram, fadeXProgram, arcProgram}) {
            if (p <= 0) continue;
            GL20.glDeleteProgram((int)p);
        }
        arcProgram = -1;
        fadeXProgram = -1;
        texProgram = -1;
        glintProgram = -1;
        imageProgram = -1;
        program = -1;
        arcFadeSent = -1;
        texFadeSent = -1;
        glintFadeSent = -1;
        imageFadeSent = -1;
        shapeFadeSent = -1;
    }

    public static void beginFrame() {
        Ui.resetStacks();
        Ui.checkFiles();
        if (shadersAvailable == null) {
            shadersAvailable = GLContext.getCapabilities().OpenGL20;
        }
        outerProgram = shadersAvailable != false ? GL11.glGetInteger((int)35725) : 0;
        outerScissor = GL11.glIsEnabled((int)3089);
        OUTER_SCISSOR_BOX.clear();
        GL11.glGetInteger((int)3088, (IntBuffer)OUTER_SCISSOR_BOX);
        quickFrame = false;
        Ui.smoothShading();
    }

    private static void smoothShading() {
        int outer = HudGl.recordedShadeModel();
        if (shadeDepth < SHADE_STACK.length) {
            Ui.SHADE_STACK[Ui.shadeDepth] = outer;
        }
        ++shadeDepth;
        if (outer != 7425) {
            GlStateManager.func_179103_j((int)7425);
        }
    }

    private static void restoreShading() {
        int outer;
        if (shadeDepth <= 0) {
            return;
        }
        int n = outer = --shadeDepth < SHADE_STACK.length ? SHADE_STACK[shadeDepth] : 7425;
        if (outer != 7425) {
            GlStateManager.func_179103_j((int)outer);
        }
    }

    public static void beginFrameQuick(int programInUse) {
        Ui.resetStacks();
        Ui.checkFiles();
        if (shadersAvailable == null) {
            shadersAvailable = GLContext.getCapabilities().OpenGL20;
        }
        outerProgram = shadersAvailable != false ? programInUse : 0;
        quickFrame = true;
        Ui.smoothShading();
    }

    public static void endFrame() {
        Ui.resetStacks();
        if (!quickFrame) {
            Ui.restoreOuterScissor();
        }
        quickFrame = false;
        if (shadersAvailable != null && shadersAvailable.booleanValue()) {
            GL20.glUseProgram((int)outerProgram);
        }
        Ui.restoreShading();
    }

    public static int outerProgram() {
        return outerProgram;
    }

    public static boolean shadersWork() {
        if (program < 0) {
            program = Ui.compile();
        }
        return program != 0;
    }

    private static void restoreOuterScissor() {
        if (outerScissor) {
            GL11.glEnable((int)3089);
            GL11.glScissor((int)OUTER_SCISSOR_BOX.get(0), (int)OUTER_SCISSOR_BOX.get(1), (int)OUTER_SCISSOR_BOX.get(2), (int)OUTER_SCISSOR_BOX.get(3));
        } else {
            GL11.glDisable((int)3089);
        }
    }

    private static int fade(int color) {
        return alpha >= 1.0f ? color : ColorUtil.mulAlpha(color, alpha);
    }

    public static void rect(float x, float y, float w, float h, int color) {
        Ui.shape(x, y, w, h, 0.0f, 0.0f, 0.0f, 0.0f, color, color, color, color);
    }

    public static void roundRect(float x, float y, float w, float h, float radius, int color) {
        Ui.shape(x, y, w, h, radius, 0.0f, 0.0f, 0.0f, color, color, color, color);
    }

    public static void gradientV(float x, float y, float w, float h, float radius, int top, int bottom) {
        Ui.shape(x, y, w, h, radius, 0.0f, 0.0f, 0.0f, top, top, bottom, bottom);
    }

    public static void gradientH(float x, float y, float w, float h, float radius, int left, int right) {
        Ui.shape(x, y, w, h, radius, 0.0f, 0.0f, 0.0f, left, right, right, left);
    }

    public static void outline(float x, float y, float w, float h, float radius, float thickness, int color) {
        Ui.shape(x, y, w, h, radius, thickness, 0.0f, 0.0f, color, color, color, color);
    }

    public static void accentOutline(float x, float y, float w, float h, float radius, float thickness, int color) {
        float x0 = (float)Math.round(x * px) / px;
        float x1 = (float)Math.round((x + w) * px) / px;
        float y0 = (float)Math.round((y + offsetY) * px) / px - offsetY;
        float y1 = (float)Math.round((y + h + offsetY) * px) / px - offsetY;
        float t = Math.max(2.0f, (float)Math.round(thickness * px)) / px;
        Ui.outline(x0, y0, x1 - x0, y1 - y0, radius, t, color | 0xFF000000);
    }

    public static void outlineV(float x, float y, float w, float h, float radius, float thickness, int top, int bottom) {
        Ui.shape(x, y, w, h, radius, thickness, 0.0f, 0.0f, top, top, bottom, bottom);
    }

    public static void surface(float x, float y, float w, float h, float radius, int fill) {
        Ui.roundRect(x, y, w, h, radius, fill);
        if (Theme.GLASS) {
            Ui.outlineV(x, y, w, h, radius, 0.8f, ColorUtil.withAlpha(Theme.GLASS_RIM, 0.26f), ColorUtil.withAlpha(Theme.GLASS_RIM, 0.05f));
        }
    }

    public static void shadow(float x, float y, float w, float h, float radius, float blur, int color) {
        Ui.shape(x, y, w, h, radius, 0.0f, blur, 0.0f, color, color, color, color);
    }

    public static void circle(float cx, float cy, float radius, int color) {
        Ui.roundRect(cx - radius, cy - radius, radius * 2.0f, radius * 2.0f, radius, color);
    }

    public static void checker(float x, float y, float w, float h, float radius, float cell) {
        Ui.shape(x, y, w, h, radius, 0.0f, 0.0f, cell, -1, -1, -1, -1);
    }

    public static void hueStrip(float x, float y, float w, float h, float radius, boolean vertical) {
        if (!Ui.beginShape(x, y, w, h, radius, 0.0f, 0.0f, 0.0f)) {
            return;
        }
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f;
        for (int i = 0; i < 6; ++i) {
            int c0 = Ui.fade(ColorUtil.hsv((float)i / 6.0f, 1.0f, 1.0f));
            int c1 = Ui.fade(ColorUtil.hsv((float)(i + 1) / 6.0f, 1.0f, 1.0f));
            if (vertical) {
                float y0 = y + h * (float)i / 6.0f;
                float y1 = y + h * (float)(i + 1) / 6.0f;
                Ui.quad(wr, cx, cy, x, y0, x + w, y1, c0, c0, c1, c1);
                continue;
            }
            float x0 = x + w * (float)i / 6.0f;
            float x1 = x + w * (float)(i + 1) / 6.0f;
            Ui.quad(wr, cx, cy, x0, y, x1, y + h, c0, c1, c1, c0);
        }
        Tessellator.func_178181_a().func_78381_a();
        Ui.endShape();
    }

    public static void svSquare(float x, float y, float w, float h, float radius, float hue) {
        int pure = ColorUtil.hsv(hue, 1.0f, 1.0f);
        Ui.gradientH(x, y, w, h, radius, -1, pure);
        Ui.gradientV(x, y, w, h, radius, 0, -16777216);
    }

    public static void glow(float cx, float cy, float size, int color) {
        if (Ui.fade(color) >>> 24 == 0) {
            return;
        }
        int c = Ui.fade(color);
        GlStateManager.func_179112_b((int)770, (int)1);
        GlStateManager.func_179144_i((int)Textures.GLOW);
        boolean masked = Ui.beginTextured();
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        float h = size / 2.0f;
        int a = c >>> 24;
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int b = c & 0xFF;
        wr.func_181662_b((double)(cx - h), (double)(cy + h), 0.0).func_181673_a(0.0, 1.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)(cx + h), (double)(cy + h), 0.0).func_181673_a(1.0, 1.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)(cx + h), (double)(cy - h), 0.0).func_181673_a(1.0, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)(cx - h), (double)(cy - h), 0.0).func_181673_a(0.0, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        Tessellator.func_178181_a().func_78381_a();
        Ui.endTextured(masked);
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
    }

    public static void image(int texture, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int color) {
        int c = Ui.fade(color);
        if (c >>> 24 == 0 || texture <= 0) {
            return;
        }
        GlStateManager.func_179098_w();
        GlStateManager.func_179144_i((int)texture);
        boolean masked = Ui.beginTextured();
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        int a = c >>> 24;
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int b = c & 0xFF;
        wr.func_181662_b((double)x, (double)(y + h), 0.0).func_181673_a((double)u0, (double)v1).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)(x + w), (double)(y + h), 0.0).func_181673_a((double)u1, (double)v1).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)(x + w), (double)y, 0.0).func_181673_a((double)u1, (double)v0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)x, (double)y, 0.0).func_181673_a((double)u0, (double)v0).func_181669_b(r, g, b, a).func_181675_d();
        Tessellator.func_178181_a().func_78381_a();
        Ui.endTextured(masked);
    }

    public static void roundedImage(int texture, float x, float y, float w, float h, float radius, float u0, float v0, float u1, float v1, int color) {
        Ui.roundedImagePair(texture, x, y, w, h, radius, u0, v0, u1, v1, false, 0.0f, 0.0f, 0.0f, 0.0f, color);
    }

    public static void beginImageBatch() {
        imageHeld = true;
        imageBound = false;
    }

    public static void endImageBatch() {
        if (imageBound) {
            GL20.glUseProgram((int)outerProgram);
        }
        imageHeld = false;
        imageBound = false;
    }

    public static void roundedImagePair(int texture, float x, float y, float w, float h, float radius, float u0, float v0, float u1, float v1, boolean second, float su0, float sv0, float su1, float sv1, int color) {
        int c = Ui.fade(color);
        if (c >>> 24 == 0 || texture <= 0 || w <= 0.0f || h <= 0.0f) {
            return;
        }
        if (imageProgram < 0) {
            imageProgram = Ui.compileImage();
        }
        if (imageProgram == 0) {
            Ui.image(texture, x, y, w, h, u0, v0, u1, v1, color);
            if (second) {
                Ui.image(texture, x, y, w, h, su0, sv0, su1, sv1, color);
            }
            return;
        }
        if (!imageHeld || !imageBound) {
            GL20.glUseProgram((int)imageProgram);
            imageBound = imageHeld;
        }
        imageFadeSent = Ui.sendFade(uImageFade, imageFadeSent);
        GL20.glUniform2f((int)uImageCenter, (float)(x + w / 2.0f), (float)(y + h / 2.0f));
        GL20.glUniform1f((int)uImagePx, (float)px);
        GL20.glUniform2f((int)uImageHalf, (float)(w * px / 2.0f), (float)(h * px / 2.0f));
        GL20.glUniform1f((int)uImageRadius, (float)Math.min(radius * px, Math.min(w, h) * px / 2.0f));
        GlStateManager.func_179098_w();
        GlStateManager.func_179144_i((int)texture);
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        int a = c >>> 24;
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int b = c & 0xFF;
        wr.func_181662_b((double)x, (double)(y + h), 0.0).func_181673_a((double)u0, (double)v1).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)(x + w), (double)(y + h), 0.0).func_181673_a((double)u1, (double)v1).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)(x + w), (double)y, 0.0).func_181673_a((double)u1, (double)v0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)x, (double)y, 0.0).func_181673_a((double)u0, (double)v0).func_181669_b(r, g, b, a).func_181675_d();
        if (second) {
            wr.func_181662_b((double)x, (double)(y + h), 0.0).func_181673_a((double)su0, (double)sv1).func_181669_b(r, g, b, a).func_181675_d();
            wr.func_181662_b((double)(x + w), (double)(y + h), 0.0).func_181673_a((double)su1, (double)sv1).func_181669_b(r, g, b, a).func_181675_d();
            wr.func_181662_b((double)(x + w), (double)y, 0.0).func_181673_a((double)su1, (double)sv0).func_181669_b(r, g, b, a).func_181675_d();
            wr.func_181662_b((double)x, (double)y, 0.0).func_181673_a((double)su0, (double)sv0).func_181669_b(r, g, b, a).func_181675_d();
        }
        Tessellator.func_178181_a().func_78381_a();
        if (!imageHeld) {
            GL20.glUseProgram((int)outerProgram);
        }
    }

    public static void glint(float x, float y, float w, float h, float radius, int color, float band, float halfWidth, float angle, float trail) {
        int c = Ui.fade(color);
        if (c >>> 24 == 0 || w <= 0.0f || h <= 0.0f || halfWidth <= 0.0f) {
            return;
        }
        if (glintProgram < 0) {
            glintProgram = Ui.compileGlint();
        }
        if (glintProgram == 0) {
            return;
        }
        GL20.glUseProgram((int)glintProgram);
        glintFadeSent = Ui.sendFade(uGlintFade, glintFadeSent);
        GL20.glUniform2f((int)uGlintHalf, (float)(w * px / 2.0f), (float)(h * px / 2.0f));
        GL20.glUniform1f((int)uGlintRadius, (float)Math.min(radius * px, Math.min(w, h) * px / 2.0f));
        GL20.glUniform2f((int)uGlintAxis, (float)((float)Math.cos(angle)), (float)((float)Math.sin(angle)));
        GL20.glUniform3f((int)uGlintBand, (float)(band * px), (float)(halfWidth * px), (float)trail);
        float m = 1.5f / px;
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        Ui.quad(wr, x + w / 2.0f, y + h / 2.0f, x - m, y - m, x + w + m, y + h + m, c, c, c, c);
        Tessellator.func_178181_a().func_78381_a();
        GL20.glUseProgram((int)outerProgram);
    }

    private static int compileGlint() {
        try {
            if (!GLContext.getCapabilities().OpenGL20) {
                return 0;
            }
            int vs = Ui.shader(35633, VERTEX);
            int fs = Ui.shader(35632, GLINT_FRAGMENT);
            if (vs == 0 || fs == 0) {
                return 0;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Glint shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                return 0;
            }
            uGlintHalf = GL20.glGetUniformLocation((int)p, (CharSequence)"uHalf");
            uGlintRadius = GL20.glGetUniformLocation((int)p, (CharSequence)"uRadius");
            uGlintAxis = GL20.glGetUniformLocation((int)p, (CharSequence)"uAxis");
            uGlintBand = GL20.glGetUniformLocation((int)p, (CharSequence)"uBand");
            uGlintFade = GL20.glGetUniformLocation((int)p, (CharSequence)"uFade");
            glintFadeSent = -1;
            return p;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Glint shader unavailable, no glint", (Throwable)e);
            return 0;
        }
    }

    private static int compileImage() {
        try {
            if (!GLContext.getCapabilities().OpenGL20) {
                return 0;
            }
            int vs = Ui.shader(35633, IMAGE_VERTEX);
            int fs = Ui.shader(35632, IMAGE_FRAGMENT);
            if (vs == 0 || fs == 0) {
                return 0;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Image shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                return 0;
            }
            uImageCenter = GL20.glGetUniformLocation((int)p, (CharSequence)"uCenter");
            uImagePx = GL20.glGetUniformLocation((int)p, (CharSequence)"uPx");
            uImageHalf = GL20.glGetUniformLocation((int)p, (CharSequence)"uHalf");
            uImageRadius = GL20.glGetUniformLocation((int)p, (CharSequence)"uRadius");
            uImageFade = GL20.glGetUniformLocation((int)p, (CharSequence)"uFade");
            imageFadeSent = -1;
            int previous = GL11.glGetInteger((int)35725);
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
            GL20.glUseProgram((int)previous);
            return p;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Image shader unavailable, using square corners", (Throwable)e);
            return 0;
        }
    }

    public static boolean beginFadeX(float left, float fadeLeft, float right, float fadeRight) {
        if (fadeXProgram < 0) {
            fadeXProgram = Ui.compileFadeX();
        }
        if (fadeXProgram == 0) {
            return false;
        }
        fadeXOuter = GL11.glGetInteger((int)35725);
        GL20.glUseProgram((int)fadeXProgram);
        float a = fadeLeft > 0.0f ? left : -2000000.0f;
        float b = fadeLeft > 0.0f ? left + fadeLeft : -1000000.0f;
        float c = fadeRight > 0.0f ? right - fadeRight : 1000000.0f;
        float d = fadeRight > 0.0f ? right : 2000000.0f;
        GL20.glUniform4f((int)uFadeX, (float)a, (float)b, (float)c, (float)d);
        fadeXOn = true;
        return true;
    }

    public static void endFadeX() {
        if (fadeXOn) {
            GL20.glUseProgram((int)fadeXOuter);
            fadeXOn = false;
        }
    }

    private static int compileFadeX() {
        try {
            if (!GLContext.getCapabilities().OpenGL20) {
                return 0;
            }
            int vs = Ui.shader(35633, VERTEX);
            int fs = Ui.shader(35632, FADE_X_FRAGMENT);
            if (vs == 0 || fs == 0) {
                return 0;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Side fade shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                return 0;
            }
            uFadeX = GL20.glGetUniformLocation((int)p, (CharSequence)"uFadeX");
            int previous = GL11.glGetInteger((int)35725);
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
            GL20.glUseProgram((int)previous);
            return p;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Side fade shader unavailable, long text in the chat's typing bar is cut without fading", (Throwable)e);
            return 0;
        }
    }

    private static int compileTextured() {
        try {
            if (!GLContext.getCapabilities().OpenGL20) {
                return 0;
            }
            int vs = Ui.shader(35633, VERTEX);
            int fs = Ui.shader(35632, TEX_FRAGMENT);
            if (vs == 0 || fs == 0) {
                return 0;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Fade shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                return 0;
            }
            uTexFade = GL20.glGetUniformLocation((int)p, (CharSequence)"uFade");
            texFadeSent = -1;
            int previous = GL11.glGetInteger((int)35725);
            GL20.glUseProgram((int)p);
            GL20.glUniform1i((int)GL20.glGetUniformLocation((int)p, (CharSequence)"uTex"), (int)0);
            GL20.glUseProgram((int)previous);
            return p;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Fade shader unavailable, lists' text is cut without fading", (Throwable)e);
            return 0;
        }
    }

    private static void shape(float x, float y, float w, float h, float radius, float border, float soft, float checker, int c00, int c10, int c11, int c01) {
        if (w <= 0.0f || h <= 0.0f) {
            return;
        }
        if (!Ui.beginShape(x, y, w, h, radius, border, soft, checker)) {
            Ui.fallback(x, y, w, h, border, soft, c00, c10, c11, c01);
            return;
        }
        float m = soft * 2.0f + 1.5f / px;
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        Ui.quad(wr, x + w / 2.0f, y + h / 2.0f, x - m, y - m, x + w + m, y + h + m, Ui.fade(c00), Ui.fade(c10), Ui.fade(c11), Ui.fade(c01));
        Tessellator.func_178181_a().func_78381_a();
        Ui.endShape();
    }

    private static void quad(WorldRenderer wr, float cx, float cy, float x0, float y0, float x1, float y1, int c00, int c10, int c11, int c01) {
        Ui.vertex(wr, x0, y1, (x0 - cx) * px, (y1 - cy) * px, c01);
        Ui.vertex(wr, x1, y1, (x1 - cx) * px, (y1 - cy) * px, c11);
        Ui.vertex(wr, x1, y0, (x1 - cx) * px, (y0 - cy) * px, c10);
        Ui.vertex(wr, x0, y0, (x0 - cx) * px, (y0 - cy) * px, c00);
    }

    private static void vertex(WorldRenderer wr, float x, float y, float u, float v, int c) {
        wr.func_181662_b((double)x, (double)y, 0.0).func_181673_a((double)u, (double)v).func_181669_b(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, c >>> 24).func_181675_d();
    }

    private static boolean beginShape(float x, float y, float w, float h, float radius, float border, float soft, float checker) {
        if (program < 0) {
            program = Ui.compile();
        }
        if (program == 0) {
            return false;
        }
        GL20.glUseProgram((int)program);
        shapeFadeSent = Ui.sendFade(uFade, shapeFadeSent);
        GL20.glUniform1f((int)uPremul, (float)(premul ? 1.0f : 0.0f));
        GL20.glUniform2f((int)uHalf, (float)(w * px / 2.0f), (float)(h * px / 2.0f));
        GL20.glUniform1f((int)uRadius, (float)Math.min(radius * px, Math.min(w, h) * px / 2.0f));
        GL20.glUniform1f((int)uBorder, (float)(border * px));
        GL20.glUniform1f((int)uSoft, (float)(soft * px));
        GL20.glUniform1f((int)uChecker, (float)(checker * px));
        return true;
    }

    private static void endShape() {
        GL20.glUseProgram((int)outerProgram);
    }

    private static void fallback(float x, float y, float w, float h, float border, float soft, int c00, int c10, int c11, int c01) {
        if (soft > 0.0f) {
            return;
        }
        GlStateManager.func_179090_x();
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        if (border > 0.0f) {
            int c = Ui.fade(c00);
            Ui.plain(wr, x, y, w, border, c);
            Ui.plain(wr, x, y + h - border, w, border, c);
            Ui.plain(wr, x, y, border, h, c);
            Ui.plain(wr, x + w - border, y, border, h, c);
        } else {
            wr.func_181662_b((double)x, (double)(y + h), 0.0).func_181669_b(Ui.fade(c01) >> 16 & 0xFF, Ui.fade(c01) >> 8 & 0xFF, Ui.fade(c01) & 0xFF, Ui.fade(c01) >>> 24).func_181675_d();
            wr.func_181662_b((double)(x + w), (double)(y + h), 0.0).func_181669_b(Ui.fade(c11) >> 16 & 0xFF, Ui.fade(c11) >> 8 & 0xFF, Ui.fade(c11) & 0xFF, Ui.fade(c11) >>> 24).func_181675_d();
            wr.func_181662_b((double)(x + w), (double)y, 0.0).func_181669_b(Ui.fade(c10) >> 16 & 0xFF, Ui.fade(c10) >> 8 & 0xFF, Ui.fade(c10) & 0xFF, Ui.fade(c10) >>> 24).func_181675_d();
            wr.func_181662_b((double)x, (double)y, 0.0).func_181669_b(Ui.fade(c00) >> 16 & 0xFF, Ui.fade(c00) >> 8 & 0xFF, Ui.fade(c00) & 0xFF, Ui.fade(c00) >>> 24).func_181675_d();
        }
        Tessellator.func_178181_a().func_78381_a();
        GlStateManager.func_179098_w();
    }

    private static void plain(WorldRenderer wr, float x, float y, float w, float h, int c) {
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int b = c & 0xFF;
        int a = c >>> 24;
        wr.func_181662_b((double)x, (double)(y + h), 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)(x + w), (double)(y + h), 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)(x + w), (double)y, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)x, (double)y, 0.0).func_181669_b(r, g, b, a).func_181675_d();
    }

    private static int compile() {
        try {
            if (!GLContext.getCapabilities().OpenGL20) {
                FuriahsVisuals.LOG.warn("OpenGL 2.0 not available, GUI uses square corners");
                return 0;
            }
            int vs = Ui.shader(35633, VERTEX);
            int fs = Ui.shader(35632, FRAGMENT);
            if (vs == 0 || fs == 0) {
                return 0;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("GUI shader failed to link: {}", new Object[]{GL20.glGetProgramInfoLog((int)p, (int)2048)});
                return 0;
            }
            uHalf = GL20.glGetUniformLocation((int)p, (CharSequence)"uHalf");
            uRadius = GL20.glGetUniformLocation((int)p, (CharSequence)"uRadius");
            uBorder = GL20.glGetUniformLocation((int)p, (CharSequence)"uBorder");
            uSoft = GL20.glGetUniformLocation((int)p, (CharSequence)"uSoft");
            uChecker = GL20.glGetUniformLocation((int)p, (CharSequence)"uChecker");
            uFade = GL20.glGetUniformLocation((int)p, (CharSequence)"uFade");
            uPremul = GL20.glGetUniformLocation((int)p, (CharSequence)"uPremul");
            shapeFadeSent = -1;
            return p;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("GUI shader unavailable, using square corners", (Throwable)e);
            return 0;
        }
    }

    private static int shader(int type, String file) {
        String source = ShaderFiles.text(file);
        if (source == null) {
            return 0;
        }
        int s = GL20.glCreateShader((int)type);
        GL20.glShaderSource((int)s, (CharSequence)source);
        GL20.glCompileShader((int)s);
        if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
            FuriahsVisuals.LOG.warn("GUI shader failed to compile: {}", new Object[]{GL20.glGetShaderInfoLog((int)s, (int)2048)});
            return 0;
        }
        return s;
    }

    public static void item(ItemStack stack, float x, float y, float size) {
        if (stack == null || alpha < 0.6f) {
            return;
        }
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)x, (float)y, (float)0.0f);
        GlStateManager.func_179152_a((float)(size / 16.0f), (float)(size / 16.0f), (float)1.0f);
        GlStateManager.func_179126_j();
        GlStateManager.func_179091_B();
        RenderHelper.func_74520_c();
        Minecraft.func_71410_x().func_175599_af().func_180450_b(stack, 0, 0);
        RenderHelper.func_74518_a();
        GlStateManager.func_179101_C();
        GlStateManager.func_179097_i();
        GlStateManager.func_179121_F();
        GlStateManager.func_179140_f();
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        GlStateManager.func_179098_w();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    public static void text(String s, float x, float y, float size, int color) {
        Ui.draw(font, s, x, y, size, color);
    }

    public static void textBold(String s, float x, float y, float size, int color) {
        Ui.draw(bold, s, x, y, size, color);
    }

    private static void draw(SmoothFont f, String s, float x, float y, float size, int color) {
        Ui.noteSize(f, size);
        if (UiProbe.recording() && !s.trim().isEmpty()) {
            float lh = f.lineHeight(size, Ui.textPx());
            UiProbe.add(x, y + lh * 0.15f, f.width(s.replaceAll("\\s+$", ""), size, Ui.textPx()), lh * 0.7f, s, true);
        }
        boolean masked = Ui.beginTextured();
        f.draw(s, x, y, size, Ui.textPx(), Ui.fade(color));
        Ui.endTextured(masked);
    }

    public static void registerControl(float x, float y, float w, float h, String label) {
        if (UiProbe.recording()) {
            UiProbe.add(x, y, w, h, label, false);
        }
    }

    public static void registerText(float x, float y, float w, float h, String label) {
        if (UiProbe.recording()) {
            UiProbe.add(x, y, w, h, label, true);
        }
    }

    static float[] currentClip() {
        if (scissorDepth == 0) {
            return null;
        }
        int i = (scissorDepth - 1) * 4;
        return new float[]{SCISSOR[i], SCISSOR[i + 1], SCISSOR[i + 2], SCISSOR[i + 3]};
    }

    public static float width(String s, float size) {
        Ui.noteSize(font, size);
        return font.width(s, size, Ui.textPx());
    }

    public static float widthBold(String s, float size) {
        Ui.noteSize(bold, size);
        return bold.width(s, size, Ui.textPx());
    }

    public static float widthHeavy(String s, float size) {
        SmoothFont f = heavy != null ? heavy : bold;
        Ui.noteSize(f, size);
        return f.width(s, size, Ui.textPx());
    }

    public static float lineHeight(float size) {
        Ui.noteSize(font, size);
        return font.lineHeight(size, Ui.textPx());
    }

    public static void textMiddle(String s, float x, float cy, float size, int color, boolean isBold) {
        SmoothFont f = isBold ? bold : font;
        Ui.draw(f, s, x, cy - f.lineHeight(size, Ui.textPx()) / 2.0f, size, color);
    }

    public static void textMiddleHeavy(String s, float x, float cy, float size, int color) {
        SmoothFont f = heavy != null ? heavy : bold;
        Ui.draw(f, s, x, cy - f.lineHeight(size, Ui.textPx()) / 2.0f, size, color);
    }

    public static void textHeavy(String s, float x, float y, float size, int color) {
        Ui.draw(heavy != null ? heavy : bold, s, x, y, size, color);
    }

    public static String ellipsizeHeavy(String s, float size, float maxWidth) {
        SmoothFont f = heavy != null ? heavy : bold;
        Ui.noteSize(f, size);
        float tp = Ui.textPx();
        if (f.width(s, size, tp) <= maxWidth) {
            return s;
        }
        for (int n = s.length() - 1; n > 0; --n) {
            String t = s.substring(0, n).trim() + "\u2026";
            if (!(f.width(t, size, tp) <= maxWidth)) continue;
            return t;
        }
        return "\u2026";
    }

    public static String ellipsize(String s, float size, float maxWidth, boolean isBold) {
        SmoothFont f = isBold ? bold : font;
        Ui.noteSize(f, size);
        float tp = Ui.textPx();
        if (f.width(s, size, tp) <= maxWidth) {
            return s;
        }
        String dots = "\u2026";
        for (int n = s.length() - 1; n > 0; --n) {
            String t = s.substring(0, n).trim() + dots;
            if (!(f.width(t, size, tp) <= maxWidth)) continue;
            return t;
        }
        return dots;
    }

    public static void pushScissor(float x, float y, float w, float h) {
        if (scissorDepth > 0) {
            int p = (scissorDepth - 1) * 4;
            float x1 = Math.max(x, SCISSOR[p]);
            float y1 = Math.max(y, SCISSOR[p + 1]);
            float x2 = Math.min(x + w, SCISSOR[p] + SCISSOR[p + 2]);
            float y2 = Math.min(y + h, SCISSOR[p + 1] + SCISSOR[p + 3]);
            x = x1;
            y = y1;
            w = Math.max(0.0f, x2 - x1);
            h = Math.max(0.0f, y2 - y1);
        }
        int i = scissorDepth * 4;
        Ui.SCISSOR[i] = x;
        Ui.SCISSOR[i + 1] = y;
        Ui.SCISSOR[i + 2] = w;
        Ui.SCISSOR[i + 3] = h;
        ++scissorDepth;
        Ui.applyScissor();
    }

    public static void popScissor() {
        if (scissorDepth > 0) {
            --scissorDepth;
        }
        Ui.applyScissor();
    }

    private static void applyScissor() {
        if (scissorDepth == 0) {
            Ui.restoreOuterScissor();
            return;
        }
        int i = (scissorDepth - 1) * 4;
        int displayHeight = Minecraft.func_71410_x().field_71440_d;
        int x0 = (int)Math.floor(SCISSOR[i] * px);
        int y1 = (int)Math.ceil((SCISSOR[i + 1] + SCISSOR[i + 3] + offsetY) * px);
        int x1 = (int)Math.ceil((SCISSOR[i] + SCISSOR[i + 2]) * px);
        int y0 = (int)Math.floor((SCISSOR[i + 1] + offsetY) * px);
        GL11.glEnable((int)3089);
        GL11.glScissor((int)x0, (int)(displayHeight - y1), (int)Math.max(0, x1 - x0), (int)Math.max(0, y1 - y0));
    }

    public static boolean clippedOut(float x, float y, float w, float h) {
        if (scissorDepth == 0) {
            return false;
        }
        int i = (scissorDepth - 1) * 4;
        return x + w <= SCISSOR[i] || x >= SCISSOR[i] + SCISSOR[i + 2] || y + h <= SCISSOR[i + 1] || y >= SCISSOR[i + 1] + SCISSOR[i + 3];
    }

    static int[] currentScissorPixels() {
        if (scissorDepth == 0) {
            return null;
        }
        int i = (scissorDepth - 1) * 4;
        int displayHeight = Minecraft.func_71410_x().field_71440_d;
        int x0 = (int)Math.floor(SCISSOR[i] * px);
        int y1 = (int)Math.ceil((SCISSOR[i + 1] + SCISSOR[i + 3] + offsetY) * px);
        int x1 = (int)Math.ceil((SCISSOR[i] + SCISSOR[i + 2]) * px);
        int y0 = (int)Math.floor((SCISSOR[i + 1] + offsetY) * px);
        return new int[]{x0, displayHeight - y1, Math.max(0, x1 - x0), Math.max(0, y1 - y0)};
    }

    static {
        alpha = 1.0f;
        ALPHA_STACK = new float[32];
        SCISSOR = new float[64];
        program = -1;
        imageProgram = -1;
        glintProgram = -1;
        texProgram = -1;
        fadeXProgram = -1;
        FADE_OFF = new float[]{-2000000.0f, -1000000.0f, 1000000.0f, 2000000.0f};
        FADE = (float[])FADE_OFF.clone();
        shapeFadeSent = -1;
        imageFadeSent = -1;
        glintFadeSent = -1;
        texFadeSent = -1;
        OUTER_SCISSOR_BOX = BufferUtils.createIntBuffer((int)16);
        arcProgram = -1;
        arcFadeSent = -1;
        menuPx = -1.0f;
        menuTextPx = -1.0f;
        seenSizes = new float[3][64];
        seenCount = new int[3];
        filesGeneration = AssetSource.generation();
        SHADE_STACK = new int[8];
    }
}


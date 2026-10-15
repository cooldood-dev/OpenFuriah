/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.ContextCapabilities
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 *  org.lwjgl.opengl.GL30
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.module.glow;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.glow.GlowParams;
import com.furiah.visuals.module.glow.ViewModel;
import com.furiah.visuals.module.weapons.WeaponHooks;
import com.furiah.visuals.render.GlTarget;
import com.furiah.visuals.render.GpuTimer;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

final class GlowRenderer {
    private static final String ROOT = "glow/";
    private static final int LEVELS = 7;
    private static final float MAX_SIGMA = 8.0f;
    private static final long MAX_MASK_PIXELS = 0x1000000L;
    private static final IntBuffer INTS = BufferUtils.createIntBuffer((int)16);
    private static final FloatBuffer FLOATS = BufferUtils.createFloatBuffer((int)16);
    private static final ByteBuffer LUT_BYTES = BufferUtils.createByteBuffer((int)512);
    private static final int SHAPE_LEVEL = 5;
    private static final int SHAPE_W = 16;
    private static final int SHAPE_H = 8;
    private boolean compiled;
    private int filesGeneration = -1;
    private boolean broken;
    private String brokenReason;
    private Program maskP;
    private Program downP;
    private Program blurP;
    private Program rowsP;
    private Program colsP;
    private Program trailP;
    private Program compositeP;
    private Program tintP;
    private Program momentsP;
    private Program totalP;
    private boolean rg;
    private int fmtR;
    private int pixR;
    private int fmtRG;
    private int pixRG;
    private int maxTexture;
    private int screenW;
    private int screenH;
    private int maskScale = 1;
    private GlTarget mask;
    private GlTarget rows;
    private GlTarget dist;
    private final GlTarget[] levels = new GlTarget[7];
    private GlTarget haloA;
    private GlTarget haloB;
    private int haloLevel = -1;
    private GlTarget trailA;
    private GlTarget trailB;
    private int trailLevel = -1;
    private boolean trailOnA;
    private boolean trailClean = true;
    private GlTarget shapeA;
    private GlTarget shapeB;
    private GlTarget shapeTotal;
    private boolean shapeFailed;
    private int lutTexture = -1;
    private int noiseTexture = -1;
    private boolean maskDrawn;
    private boolean maskFilled;
    private boolean hasShape;
    private float centerX;
    private float centerY;
    private float motionX;
    private float motionY;
    private boolean hadCenter;
    private final float[] modelView = new float[16];
    private final float[] projection = new float[16];
    private float smokeClock;
    private final GpuTimer maskTimer = new GpuTimer();
    private final GpuTimer glowTimer = new GpuTimer();
    private boolean measuring;
    private float cpuMillis;
    private static final String[] PARTS = new String[]{"mask", "levels", "rim", "halo", "trail", "shape", "composite"};
    private final GpuTimer[] partTimers = new GpuTimer[PARTS.length];
    private boolean profiling;
    private final State passState = new State();
    private final State utilState = new State();

    GlowRenderer() {
    }

    String unavailableReason() {
        if (!OpenGlHelper.field_148823_f) {
            return "Your graphics driver has no framebuffer support, which the glow needs.";
        }
        if (!OpenGlHelper.field_148824_g || !GlowRenderer.openGl20()) {
            return "Your graphics driver has no shader support (OpenGL 2.0), which the glow needs.";
        }
        if (this.broken) {
            return "The glow could not start on this graphics driver (" + this.brokenReason + "; see the log).";
        }
        return null;
    }

    private static boolean openGl20() {
        try {
            return GLContext.getCapabilities().OpenGL20;
        }
        catch (LinkageError | RuntimeException e) {
            return false;
        }
    }

    boolean isBroken() {
        return this.broken;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void renderMask(Minecraft mc, float partialTicks, boolean fill, float cutoff, int quality) {
        this.maskDrawn = false;
        if (this.broken || !this.prepare(mc.field_71443_c, mc.field_71440_d, quality)) {
            return;
        }
        long start = System.nanoTime();
        if (this.measuring) {
            this.maskTimer.begin();
        }
        this.partBegin(0);
        State saved = this.passState.save(false);
        try {
            FLOATS.clear();
            GL11.glGetFloat((int)3106, (FloatBuffer)FLOATS);
            float cr = FLOATS.get(0);
            float cg = FLOATS.get(1);
            float cb = FLOATS.get(2);
            float ca = FLOATS.get(3);
            this.mask.bind();
            GlStateManager.func_179082_a((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
            GlStateManager.func_179132_a((boolean)true);
            GlStateManager.func_179086_m((int)16640);
            GlStateManager.func_179082_a((float)cr, (float)cg, (float)cb, (float)ca);
            boolean drawn = false;
            if (fill && ViewModel.pushHandCamera(mc, partialTicks)) {
                try {
                    this.maskP.use();
                    this.maskP.set1f("uCutoff", cutoff);
                    WeaponHooks.maskPass(true);
                    try {
                        mc.func_175597_ag().func_78440_a(partialTicks);
                    }
                    finally {
                        WeaponHooks.maskPass(false);
                    }
                    float lastX = this.centerX;
                    float lastY = this.centerY;
                    this.findCenter(mc, partialTicks);
                    float limit = 0.15f * (float)this.screenH;
                    this.motionX = this.hadCenter && Math.abs(lastX - this.centerX) < limit ? lastX - this.centerX : 0.0f;
                    this.motionY = this.hadCenter && Math.abs(lastY - this.centerY) < limit ? lastY - this.centerY : 0.0f;
                    this.hadCenter = true;
                    drawn = true;
                }
                finally {
                    ViewModel.popHandCamera();
                }
            }
            if (!drawn) {
                this.hadCenter = false;
                this.motionY = 0.0f;
                this.motionX = 0.0f;
            }
            this.maskDrawn = true;
            this.maskFilled = drawn;
        }
        catch (LinkageError | RuntimeException e) {
            this.fail("the mask pass failed", e);
        }
        finally {
            saved.restore();
            this.partEnd(0);
            if (this.measuring) {
                this.maskTimer.end();
            }
        }
        this.cpuMillis = (float)(System.nanoTime() - start) / 1000000.0f;
    }

    private void findCenter(Minecraft mc, float partialTicks) {
        FLOATS.clear();
        GL11.glGetFloat((int)2982, (FloatBuffer)FLOATS);
        FLOATS.get(this.modelView);
        FLOATS.clear();
        GL11.glGetFloat((int)2983, (FloatBuffer)FLOATS);
        FLOATS.get(this.projection);
        double[] p = ViewModel.center(mc, partialTicks);
        float[] m = this.modelView;
        double ex = (double)m[0] * p[0] + (double)m[4] * p[1] + (double)m[8] * p[2] + (double)m[12];
        double ey = (double)m[1] * p[0] + (double)m[5] * p[1] + (double)m[9] * p[2] + (double)m[13];
        double ez = (double)m[2] * p[0] + (double)m[6] * p[1] + (double)m[10] * p[2] + (double)m[14];
        double ew = (double)m[3] * p[0] + (double)m[7] * p[1] + (double)m[11] * p[2] + (double)m[15];
        float[] q = this.projection;
        double cx = (double)q[0] * ex + (double)q[4] * ey + (double)q[8] * ez + (double)q[12] * ew;
        double cy = (double)q[1] * ex + (double)q[5] * ey + (double)q[9] * ez + (double)q[13] * ew;
        double cw = (double)q[3] * ex + (double)q[7] * ey + (double)q[11] * ez + (double)q[15] * ew;
        if (cw > 1.0E-4) {
            this.centerX = (float)((cx / cw * 0.5 + 0.5) * (double)this.screenW);
            this.centerY = (float)((cy / cw * 0.5 + 0.5) * (double)this.screenH);
        }
    }

    boolean takeMask() {
        boolean drawn = this.maskDrawn;
        this.maskDrawn = false;
        return drawn;
    }

    boolean maskFilled() {
        return this.maskFilled;
    }

    float centerX() {
        return this.centerX;
    }

    float centerY() {
        return this.centerY;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void renderGlow(GlowParams p, float dt, int quality) {
        boolean trailOn;
        if (this.broken || this.mask == null) {
            return;
        }
        long start = System.nanoTime();
        boolean filled = this.maskFilled;
        boolean bl = trailOn = p.trailSeconds > 0.0f && (filled || !this.trailClean);
        if (!filled && !trailOn) {
            return;
        }
        if (this.measuring) {
            this.glowTimer.begin();
        }
        State saved = this.passState.save(true);
        try {
            int halo;
            GlStateManager.func_179084_k();
            GlStateManager.func_179097_i();
            GlStateManager.func_179132_a((boolean)false);
            GlStateManager.func_179129_p();
            GlStateManager.func_179118_c();
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
            int base = quality == 0 ? 2 : (quality == 1 ? 1 : 0);
            float sigma = p.haloRadius * 0.5f;
            for (halo = base; halo < 6 && sigma / (float)(1 << halo) > 8.0f; ++halo) {
            }
            float rimReach = p.rimWidth * (1.0f + 1.2f * p.rimSoftness) + 2.0f;
            int flag = Math.max(2, Math.min(6, 32 - Integer.numberOfLeadingZeros((int)Math.ceil(rimReach))));
            boolean shape = this.rg && !this.shapeFailed && (p.direction != 0 || p.flowAmount > 0.0f && p.flowDirection == 1 || p.shimmerStrength > 0.0f);
            int haloTexture = -1;
            this.hasShape = false;
            if (filled) {
                int deepest = Math.max(halo, p.rimWidth > 0.0f ? flag : 0);
                if (trailOn) {
                    deepest = Math.max(deepest, base);
                }
                if (shape) {
                    deepest = Math.max(deepest, 5);
                }
                this.partBegin(1);
                this.buildLevels(deepest);
                this.partEnd(1);
                if (p.rimWidth > 0.0f) {
                    this.partBegin(2);
                    this.distanceField(flag, rimReach);
                    this.partEnd(2);
                }
                this.partBegin(3);
                haloTexture = sigma > 0.05f ? this.blurHalo(halo, sigma) : this.coverage(halo);
                this.partEnd(3);
                if (shape) {
                    this.partBegin(5);
                    this.measureShape();
                    this.partEnd(5);
                }
            }
            if (trailOn) {
                this.partBegin(4);
                this.updateTrail(p, dt, base, filled ? haloTexture : -1);
                this.partEnd(4);
            }
            this.partBegin(6);
            this.uploadLut(p);
            saved.bindTarget();
            if (filled && p.itemTint > 0.001f) {
                this.tint(p);
            }
            this.composite(p, filled, haloTexture, trailOn);
            this.partEnd(6);
        }
        catch (LinkageError | RuntimeException e) {
            this.fail("the glow pass failed", e);
        }
        finally {
            saved.restore();
            if (this.measuring) {
                this.glowTimer.end();
            }
        }
        this.cpuMillis += (float)(System.nanoTime() - start) / 1000000.0f;
    }

    private void buildLevels(int deepest) {
        int k;
        this.downP.use();
        int n = k = this.maskScale == 2 ? 0 : 1;
        while (k <= deepest) {
            int sw;
            int source;
            GlTarget target = this.level(k);
            int n2 = source = k == 0 ? this.mask.texture : this.coverage(k - 1);
            int n3 = k == 0 ? this.mask.width : (sw = k == 1 && this.maskScale == 1 ? this.mask.width : this.levels[k - 1].width);
            int sh = k == 0 ? this.mask.height : (k == 1 && this.maskScale == 1 ? this.mask.height : this.levels[k - 1].height);
            boolean fromMask = k == 0 || k == 1 && this.maskScale == 1;
            this.downP.set2f("uTexel", 1.0f / (float)sw, 1.0f / (float)sh);
            this.downP.set1f("uFromMask", fromMask ? 1.0f : 0.0f);
            target.bind();
            GlowRenderer.bindTexture(0, source);
            GlowRenderer.quad();
            ++k;
        }
    }

    private int coverage(int k) {
        if (k == 0 && this.maskScale == 1) {
            return this.mask.texture;
        }
        return this.levels[k].texture;
    }

    private GlTarget level(int k) {
        if (this.levels[k] == null) {
            this.levels[k] = this.target(Math.max(1, this.screenW + (1 << k) - 1 >> k), Math.max(1, this.screenH + (1 << k) - 1 >> k), true);
        }
        return this.levels[k];
    }

    private void measureShape() {
        if (this.shapeTotal == null) {
            this.shapeA = GlTarget.create(16, 8, 34836, 6408, false, false);
            this.shapeB = GlTarget.create(16, 8, 34836, 6408, false, false);
            this.shapeTotal = GlTarget.create(2, 1, 34836, 6408, false, false);
            if (this.shapeA == null || this.shapeB == null || this.shapeTotal == null) {
                GlTarget.delete(this.shapeA);
                GlTarget.delete(this.shapeB);
                GlTarget.delete(this.shapeTotal);
                this.shapeTotal = null;
                this.shapeB = null;
                this.shapeA = null;
                this.shapeFailed = true;
                return;
            }
        }
        GlTarget source = this.levels[5];
        float bw = (float)Math.ceil((float)source.width / 16.0f);
        float bh = (float)Math.ceil((float)source.height / 8.0f);
        this.momentsP.use();
        this.momentsP.set2f("uLevelSize", source.width, source.height);
        this.momentsP.set2f("uBlock", Math.min(16.0f, bw), Math.min(16.0f, bh));
        GlowRenderer.bindTexture(0, source.texture);
        this.momentsP.set1f("uSecond", 0.0f);
        this.shapeA.bind();
        GlowRenderer.quad();
        this.momentsP.set1f("uSecond", 1.0f);
        this.shapeB.bind();
        GlowRenderer.quad();
        this.totalP.use();
        this.totalP.set2f("uSize", 16.0f, 8.0f);
        this.shapeTotal.bind();
        GlowRenderer.bindTexture(0, this.shapeA.texture);
        GlowRenderer.bindTexture(1, this.shapeB.texture);
        GlowRenderer.quad();
        this.hasShape = true;
    }

    private void distanceField(int flag, float reachPx) {
        float radius = Math.min(32.0f, (float)Math.ceil(reachPx * (float)this.maskScale));
        int near = this.levels[flag] != null ? this.levels[flag].texture : this.coverage(flag);
        this.rowsP.use();
        this.rowsP.set2f("uTexel", 1.0f / (float)this.mask.width, 1.0f / (float)this.mask.height);
        this.rowsP.set1f("uRadius", radius);
        this.rows.bind();
        GlowRenderer.bindTexture(0, this.mask.texture);
        GlowRenderer.bindTexture(1, near);
        GlowRenderer.quad();
        this.colsP.use();
        this.colsP.set2f("uTexel", 1.0f / (float)this.mask.width, 1.0f / (float)this.mask.height);
        this.colsP.set1f("uRadius", radius);
        this.dist.bind();
        GlowRenderer.bindTexture(0, this.rows.texture);
        GlowRenderer.bindTexture(1, near);
        GlowRenderer.quad();
    }

    private int blurHalo(int k, float sigmaPx) {
        int h;
        int w = k == 0 && this.maskScale == 1 ? this.screenW : this.level((int)k).width;
        int n = h = k == 0 && this.maskScale == 1 ? this.screenH : this.level((int)k).height;
        if (this.haloLevel != k || this.haloA == null || this.haloA.width != w || this.haloA.height != h) {
            GlTarget.delete(this.haloA);
            GlTarget.delete(this.haloB);
            this.haloA = this.target(w, h, false);
            this.haloB = this.target(w, h, false);
            this.haloLevel = k;
        }
        float sigma = Math.max(0.3f, sigmaPx / (float)(1 << k));
        int pairs = Math.min(16, (int)Math.ceil(sigma * 1.25f));
        this.blurP.use();
        this.blurP.set1f("uSigma", sigma);
        this.blurP.set1i("uPairs", pairs);
        this.blurP.set2f("uStep", 1.0f / (float)w, 0.0f);
        this.haloA.bind();
        GlowRenderer.bindTexture(0, this.coverage(k));
        GlowRenderer.quad();
        this.blurP.set2f("uStep", 0.0f, 1.0f / (float)h);
        this.haloB.bind();
        GlowRenderer.bindTexture(0, this.haloA.texture);
        GlowRenderer.quad();
        return this.haloB.texture;
    }

    private void updateTrail(GlowParams p, float dt, int k, int haloTexture) {
        int h;
        int w = k == 0 && this.maskScale == 1 ? this.screenW : this.level((int)k).width;
        int n = h = k == 0 && this.maskScale == 1 ? this.screenH : this.level((int)k).height;
        if (this.trailLevel != k || this.trailA == null || this.trailA.width != w || this.trailA.height != h) {
            GlTarget.delete(this.trailA);
            GlTarget.delete(this.trailB);
            this.trailA = this.target(w, h, true);
            this.trailB = this.target(w, h, true);
            this.trailLevel = k;
            this.clearTrailTargets();
        }
        boolean capture = p.trailCapture && haloTexture >= 0;
        GlTarget from = this.trailOnA ? this.trailA : this.trailB;
        GlTarget to = this.trailOnA ? this.trailB : this.trailA;
        float tau = Math.max(0.01f, p.trailSeconds / 3.0f);
        float spread = 0.0f;
        float grow = 0.0f;
        if (!p.trailEcho && p.trailSpread > 0.0f) {
            this.smokeClock += dt;
            int steps = Math.min(3, (int)(this.smokeClock * 60.0f));
            this.smokeClock = Math.min(0.016666668f, this.smokeClock - (float)steps / 60.0f);
            if (steps > 0) {
                float stepPx = 5.0f * p.trailSpread * ((float)this.screenH / 1080.0f);
                spread = stepPx / (float)(1 << k) * (float)Math.sqrt(steps);
                grow = Math.min(1.0f, 0.45f * p.trailSpread * (float)steps);
            }
        }
        this.trailP.use();
        this.trailP.set2f("uTexel", 1.0f / (float)w, 1.0f / (float)h);
        this.trailP.set1f("uFade", (float)Math.exp(-dt / tau));
        this.trailP.set1f("uCapture", capture ? 1.0f : 0.0f);
        this.trailP.set1f("uSpread", spread);
        this.trailP.set1f("uGrow", grow);
        this.trailP.set1f("uEcho", p.trailEcho ? 1.0f : 0.0f);
        this.trailP.set2f("uMotion", p.trailEcho ? 0.0f : this.motionX / (float)this.screenW, p.trailEcho ? 0.0f : this.motionY / (float)this.screenH);
        to.bind();
        GlowRenderer.bindTexture(0, from.texture);
        GlowRenderer.bindTexture(1, capture ? this.coverage(k) : from.texture);
        GlowRenderer.bindTexture(2, capture ? haloTexture : from.texture);
        GlowRenderer.quad();
        this.trailOnA = !this.trailOnA;
        this.trailClean = false;
    }

    void clearTrail() {
        if (this.trailClean || this.trailA == null) {
            this.trailClean = true;
            return;
        }
        State saved = this.utilState.save(false);
        try {
            this.clearTrailTargets();
        }
        catch (LinkageError | RuntimeException e) {
            this.fail("clearing the trail failed", e);
        }
        finally {
            saved.restore();
        }
    }

    private void clearTrailTargets() {
        FLOATS.clear();
        GL11.glGetFloat((int)3106, (FloatBuffer)FLOATS);
        float r = FLOATS.get(0);
        float g = FLOATS.get(1);
        float b = FLOATS.get(2);
        float a = FLOATS.get(3);
        GlStateManager.func_179082_a((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
        this.trailA.bind();
        GlStateManager.func_179086_m((int)16384);
        this.trailB.bind();
        GlStateManager.func_179086_m((int)16384);
        GlStateManager.func_179082_a((float)r, (float)g, (float)b, (float)a);
        this.trailClean = true;
        this.smokeClock = 0.0f;
    }

    boolean isTrailClean() {
        return this.trailClean;
    }

    private void tint(GlowParams p) {
        this.tintP.use();
        this.common(this.tintP, p);
        this.tintP.set1f("uTint", p.itemTint);
        this.tintP.set1f("uOpacity", p.opacity);
        GlowRenderer.bindTexture(0, this.mask.texture);
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)774, (int)771, (int)0, (int)1);
        GlowRenderer.quad();
        GlStateManager.func_179084_k();
    }

    private void composite(GlowParams p, boolean filled, int haloTexture, boolean trailOn) {
        Program c = this.compositeP;
        c.use();
        this.common(c, p);
        c.set1f("uHasMask", filled ? 1.0f : 0.0f);
        c.set1f("uMaskScale", this.maskScale);
        c.set1f("uPx", (float)this.screenH / 1080.0f);
        c.set4f("uRim", p.rimWidth, p.rimSoftness, p.rimIntensity, p.hotCore);
        c.set3f("uHaloP", p.haloIntensity, p.haloFalloff, Math.max(0.05f, p.haloCurve));
        c.set2f("uHaloSize", p.haloRadius, p.haloRadius * 0.5f);
        c.set1f("uHaloShape", p.haloRadius > 0.1f ? 1.0f : 0.0f);
        float rimReach = p.rimWidth * (1.0f + 1.2f * p.rimSoftness) + 2.0f;
        c.set1f("uHaloCovers", filled && p.haloRadius > 0.1f && p.haloRadius >= rimReach ? 1.0f : 0.0f);
        c.set1f("uReach", Math.max(1.0f, p.gradientReach));
        c.set2f("uInside", p.innerGlow, p.itemTint);
        c.set3f("uTrailP", p.trailIntensity, trailOn ? 1.0f : 0.0f, p.trailColorByAge ? 1.0f : 0.0f);
        c.set1f("uEcho", p.trailEcho ? 1.0f : 0.0f);
        c.set4f("uFlow", p.flowAmount, Math.max(1.0f, p.flowCell), p.flowTravel, p.flowDirection);
        c.set4f("uShimmer", p.shimmerPos, Math.max(0.01f, p.shimmerWidth), p.shimmerStrength, 0.0f);
        c.set3f("uLook", p.gain, p.flash, p.opacity);
        c.set1i("uBlend", p.blend);
        GlTarget trail = this.trailOnA ? this.trailA : this.trailB;
        GlowRenderer.bindTexture(0, this.mask.texture);
        GlowRenderer.bindTexture(1, filled && p.rimWidth > 0.0f ? this.dist.texture : this.noise());
        GlowRenderer.bindTexture(2, filled ? haloTexture : this.mask.texture);
        GlowRenderer.bindTexture(3, trailOn && trail != null ? trail.texture : this.noise());
        GlowRenderer.bindTexture(5, this.noise());
        if (filled && p.rimWidth <= 0.0f) {
            c.set4f("uRim", 0.0f, p.rimSoftness, 0.0f, 0.0f);
        }
        if (!trailOn) {
            c.set3f("uTrailP", 0.0f, 0.0f, 0.0f);
        }
        GlStateManager.func_179147_l();
        if (p.blend == 1) {
            GlStateManager.func_179120_a((int)1, (int)769, (int)0, (int)1);
        } else {
            GlStateManager.func_179120_a((int)1, (int)771, (int)0, (int)1);
        }
        GlowRenderer.quad();
        GlStateManager.func_179084_k();
    }

    private void common(Program prog, GlowParams p) {
        prog.set2f("uScreen", this.screenW, this.screenH);
        prog.set2f("uCenter", this.centerX, this.centerY);
        prog.set1f("uHasShape", this.hasShape ? 1.0f : 0.0f);
        prog.set1i("uDirection", p.direction);
        prog.set1f("uMirror", p.mirror ? 1.0f : 0.0f);
        GlowRenderer.bindTexture(4, this.lutTexture);
        GlowRenderer.bindTexture(6, this.hasShape ? this.shapeTotal.texture : this.lutTexture);
    }

    private void uploadLut(GlowParams p) {
        if (this.lutTexture < 0) {
            this.lutTexture = TextureUtil.func_110996_a();
            GlStateManager.func_179144_i((int)this.lutTexture);
            GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
            GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
            GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
            GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
            GL11.glTexImage2D((int)3553, (int)0, (int)32856, (int)64, (int)2, (int)0, (int)6408, (int)5121, (ByteBuffer)null);
        }
        LUT_BYTES.clear();
        GlowRenderer.put(p.glowColors);
        GlowRenderer.put(p.rimColors);
        LUT_BYTES.flip();
        GlStateManager.func_179144_i((int)this.lutTexture);
        GL11.glTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)64, (int)2, (int)6408, (int)5121, (ByteBuffer)LUT_BYTES);
    }

    private static void put(int[] colors) {
        for (int c : colors) {
            LUT_BYTES.put((byte)(c >> 16)).put((byte)(c >> 8)).put((byte)c).put((byte)(c >>> 24));
        }
    }

    private int noise() {
        if (this.noiseTexture >= 0) {
            return this.noiseTexture;
        }
        int n = 128;
        ByteBuffer data = BufferUtils.createByteBuffer((int)65536);
        int x = 625341585;
        for (int i = 0; i < 16384; ++i) {
            x ^= x << 13;
            x ^= x >>> 17;
            x ^= x << 5;
            data.put((byte)x).put((byte)(x >>> 8)).put((byte)0).put((byte)-1);
        }
        data.flip();
        this.noiseTexture = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)this.noiseTexture);
        GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)10497);
        GL11.glTexParameteri((int)3553, (int)10243, (int)10497);
        GL11.glTexImage2D((int)3553, (int)0, (int)32856, (int)128, (int)128, (int)0, (int)6408, (int)5121, (ByteBuffer)data);
        return this.noiseTexture;
    }

    private static void bindTexture(int unit, int texture) {
        GlStateManager.func_179138_g((int)(OpenGlHelper.field_77478_a + unit));
        GlStateManager.func_179144_i((int)texture);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
    }

    private static void quad() {
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b(0.0, 0.0, 0.0).func_181673_a(0.0, 0.0).func_181675_d();
        wr.func_181662_b(1.0, 0.0, 0.0).func_181673_a(1.0, 0.0).func_181675_d();
        wr.func_181662_b(1.0, 1.0, 0.0).func_181673_a(1.0, 1.0).func_181675_d();
        wr.func_181662_b(0.0, 1.0, 0.0).func_181673_a(0.0, 1.0).func_181675_d();
        tess.func_78381_a();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean prepare(int w, int h, int quality) {
        int scale;
        if (w < 16 || h < 16) {
            return false;
        }
        if (!this.compiled || this.filesGeneration != AssetSource.generation()) {
            if (this.compiled) {
                this.deletePrograms();
                this.broken = false;
                this.brokenReason = null;
            }
            this.compile();
        }
        if (this.broken) {
            return false;
        }
        int n = scale = quality == 2 && (long)w * (long)h * 4L <= 0x1000000L && 2 * Math.max(w, h) <= this.maxTexture ? 2 : 1;
        if (this.mask != null && w == this.screenW && h == this.screenH && scale == this.maskScale) {
            return true;
        }
        State saved = this.utilState.save(false);
        try {
            this.deleteTargets();
            this.screenW = w;
            this.screenH = h;
            this.maskScale = scale;
            int mw = w * scale;
            int mh = h * scale;
            this.mask = GlTarget.create(mw, mh, this.fmtR, this.pixR, true, true);
            this.rows = this.target(mw, mh, true);
            this.dist = this.target(mw, mh, true);
            if (this.mask == null) {
                this.fail("the mask framebuffer is incomplete", null);
                boolean bl = false;
                return bl;
            }
            boolean bl = true;
            return bl;
        }
        catch (LinkageError | RuntimeException e) {
            this.fail("making the framebuffers failed", e);
            boolean bl = false;
            return bl;
        }
        finally {
            saved.restore();
        }
    }

    private GlTarget target(int w, int h, boolean twoChannels) {
        GlTarget t = GlTarget.create(w, h, twoChannels ? this.fmtRG : this.fmtR, twoChannels ? this.pixRG : this.pixR, true, false);
        if (t == null) {
            throw new IllegalStateException("framebuffer " + w + "x" + h + " is incomplete");
        }
        return t;
    }

    private void deletePrograms() {
        for (Program p : new Program[]{this.maskP, this.downP, this.blurP, this.rowsP, this.colsP, this.trailP, this.compositeP, this.tintP, this.momentsP, this.totalP}) {
            if (p == null) continue;
            GL20.glDeleteProgram((int)p.id);
        }
        this.totalP = null;
        this.momentsP = null;
        this.tintP = null;
        this.compositeP = null;
        this.trailP = null;
        this.colsP = null;
        this.rowsP = null;
        this.blurP = null;
        this.downP = null;
        this.maskP = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void compile() {
        this.compiled = true;
        this.filesGeneration = AssetSource.generation();
        if (!AssetSource.ready()) {
            this.broken = true;
            this.brokenReason = "its files aren't here yet (the visuals' pack)";
            return;
        }
        int previous = GL11.glGetInteger((int)35725);
        try {
            ContextCapabilities caps = GLContext.getCapabilities();
            this.rg = caps.OpenGL30;
            this.fmtR = this.rg ? 33321 : 32856;
            this.pixR = this.rg ? 6403 : 6408;
            this.fmtRG = this.rg ? 33323 : 32856;
            this.pixRG = this.rg ? 33319 : 6408;
            this.maxTexture = GL11.glGetInteger((int)3379);
            String common = GlowRenderer.read("common.glsl");
            String pass = GlowRenderer.read("pass.vsh");
            this.maskP = Program.link("mask", GlowRenderer.read("mask.vsh"), GlowRenderer.read("mask.fsh"), "uTex");
            this.downP = Program.link("down", pass, GlowRenderer.read("down.fsh"), "uTex");
            this.blurP = Program.link("blur", pass, GlowRenderer.read("blur.fsh"), "uTex");
            this.rowsP = Program.link("edt_h", pass, GlowRenderer.read("edt_h.fsh"), "uMask", "uNear");
            this.colsP = Program.link("edt_v", pass, GlowRenderer.read("edt_v.fsh"), "uRows", "uNear");
            this.trailP = Program.link("trail", pass, GlowRenderer.read("trail.fsh"), "uPrev", "uCover", "uHalo");
            this.compositeP = Program.link("composite", pass, common + GlowRenderer.read("composite.fsh"), "sMask", "sDist", "sHalo", "sTrail", "sLut", "sNoise", "sShape");
            this.tintP = Program.link("tint", pass, common + GlowRenderer.read("tint.fsh"), "sMask", null, null, null, "sLut", null, "sShape");
            if (this.rg) {
                this.momentsP = Program.link("moments", pass, GlowRenderer.read("moments.fsh"), "uTex");
                this.totalP = Program.link("total", pass, GlowRenderer.read("total.fsh"), "uA", "uB");
            } else {
                this.shapeFailed = true;
            }
        }
        catch (LinkageError | RuntimeException e) {
            this.fail(e.getMessage() == null ? "the shaders did not compile" : e.getMessage(), e);
        }
        finally {
            GL20.glUseProgram((int)previous);
        }
    }

    private static String read(String name) {
        return ShaderFiles.require(ROOT + name);
    }

    private void deleteTargets() {
        GlTarget.delete(this.mask);
        GlTarget.delete(this.rows);
        GlTarget.delete(this.dist);
        for (int k = 0; k < 7; ++k) {
            GlTarget.delete(this.levels[k]);
            this.levels[k] = null;
        }
        GlTarget.delete(this.haloA);
        GlTarget.delete(this.haloB);
        GlTarget.delete(this.trailA);
        GlTarget.delete(this.trailB);
        GlTarget.delete(this.shapeA);
        GlTarget.delete(this.shapeB);
        GlTarget.delete(this.shapeTotal);
        this.shapeTotal = null;
        this.shapeB = null;
        this.shapeA = null;
        this.trailB = null;
        this.trailA = null;
        this.haloB = null;
        this.haloA = null;
        this.dist = null;
        this.rows = null;
        this.mask = null;
        this.hasShape = false;
        this.trailLevel = -1;
        this.haloLevel = -1;
        this.trailClean = true;
        this.maskDrawn = false;
    }

    void release() {
        if (this.mask == null && this.lutTexture < 0 && this.noiseTexture < 0) {
            return;
        }
        State saved = this.utilState.save(false);
        try {
            this.deleteTargets();
            if (this.lutTexture >= 0) {
                TextureUtil.func_147942_a((int)this.lutTexture);
                this.lutTexture = -1;
            }
            if (this.noiseTexture >= 0) {
                TextureUtil.func_147942_a((int)this.noiseTexture);
                this.noiseTexture = -1;
            }
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Freeing the glow's framebuffers failed", e);
        }
        finally {
            saved.restore();
        }
    }

    private void fail(String reason, Throwable e) {
        if (!this.broken) {
            this.broken = true;
            this.brokenReason = reason;
            if (e != null) {
                FuriahsVisuals.LOG.warn("Glow switched off ({})", new Object[]{reason, e});
            } else {
                FuriahsVisuals.LOG.warn("Glow switched off ({})", new Object[]{reason});
            }
        }
        this.maskDrawn = false;
    }

    void setMeasuring(boolean on) {
        if (on && !this.measuring) {
            this.maskTimer.reset();
            this.glowTimer.reset();
        }
        this.measuring = on && !this.profiling;
    }

    void setProfiling(boolean on) {
        this.profiling = on;
        if (on) {
            this.measuring = false;
            for (int i = 0; i < PARTS.length; ++i) {
                if (this.partTimers[i] == null) {
                    this.partTimers[i] = new GpuTimer();
                }
                this.partTimers[i].reset();
            }
        }
    }

    String partReport() {
        StringBuilder sb = new StringBuilder();
        float total = 0.0f;
        for (int i = 0; i < PARTS.length; ++i) {
            float ms = this.partTimers[i] == null ? 0.0f : this.partTimers[i].millis();
            total += ms;
            sb.append(PARTS[i]).append(String.format(Locale.ROOT, " %.3f  ", Float.valueOf(ms)));
        }
        return sb.append(String.format(Locale.ROOT, "= %.3f ms GPU", Float.valueOf(total))).toString();
    }

    private void partBegin(int i) {
        if (this.profiling) {
            this.partTimers[i].begin();
        }
    }

    private void partEnd(int i) {
        if (this.profiling) {
            this.partTimers[i].end();
        }
    }

    float gpuMillis() {
        return this.maskTimer.millis() + this.glowTimer.millis();
    }

    float cpuMillis() {
        return this.cpuMillis;
    }

    int maskScale() {
        return this.maskScale;
    }

    String dump(File dir) {
        StringBuilder sb = new StringBuilder();
        GlTarget trail = this.trailOnA ? this.trailA : this.trailB;
        GlTarget[] targets = new GlTarget[]{this.mask, this.dist, this.haloB, this.levels[1], this.levels[3], trail};
        String[] names = new String[]{"mask", "dist", "halo", "level1", "level3", "trail"};
        int bound = GL11.glGetInteger((int)32873);
        for (int i = 0; i < targets.length; ++i) {
            GlTarget t = targets[i];
            if (t == null) {
                sb.append(names[i]).append(": none  ");
                continue;
            }
            ByteBuffer buf = BufferUtils.createByteBuffer((int)(t.width * t.height * 4));
            GlStateManager.func_179144_i((int)t.texture);
            GL11.glGetTexImage((int)3553, (int)0, (int)6408, (int)5121, (ByteBuffer)buf);
            BufferedImage img = new BufferedImage(t.width, t.height, 1);
            int nonZero = 0;
            int maxR = 0;
            for (int y = 0; y < t.height; ++y) {
                for (int x = 0; x < t.width; ++x) {
                    int o = (y * t.width + x) * 4;
                    int r = buf.get(o) & 0xFF;
                    int g = buf.get(o + 1) & 0xFF;
                    int b = buf.get(o + 2) & 0xFF;
                    if (r > 0) {
                        ++nonZero;
                    }
                    maxR = Math.max(maxR, r);
                    img.setRGB(x, t.height - 1 - y, r << 16 | g << 8 | b);
                }
            }
            try {
                ImageIO.write((RenderedImage)img, "png", new File(dir, "glowdump_" + names[i] + ".png"));
            }
            catch (IOException e) {
                FuriahsVisuals.LOG.warn("dump failed", (Throwable)e);
            }
            sb.append(names[i]).append(' ').append(t.width).append('x').append(t.height).append(": ").append(nonZero).append(" px with r>0, max r ").append(maxR).append("  ");
        }
        sb.append("projected center ").append((int)this.centerX).append(',').append((int)this.centerY).append(" filled ").append(this.maskFilled);
        if (this.hasShape && this.shapeTotal != null) {
            FloatBuffer f = BufferUtils.createFloatBuffer((int)8);
            GlStateManager.func_179144_i((int)this.shapeTotal.texture);
            GL11.glGetTexImage((int)3553, (int)0, (int)6408, (int)5126, (FloatBuffer)f);
            float m = f.get(0);
            sb.append(String.format(Locale.ROOT, ", measured center %.0f,%.0f (coverage %.1f)", Float.valueOf(f.get(1) / m * (float)this.screenW), Float.valueOf(f.get(2) / m * (float)this.screenH), Float.valueOf(m)));
        }
        GlStateManager.func_179144_i((int)bound);
        return sb.toString();
    }

    int screenWidth() {
        return this.screenW;
    }

    int screenHeight() {
        return this.screenH;
    }

    private static final class Program {
        final int id;
        private final Map<String, Integer> uniforms = new HashMap<String, Integer>();

        private Program(int id) {
            this.id = id;
        }

        static Program link(String name, String vertex, String fragment, String ... samplers) {
            int vs = Program.compile(name, 35633, vertex);
            int fs = Program.compile(name, 35632, fragment);
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            GL20.glDeleteShader((int)vs);
            GL20.glDeleteShader((int)fs);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Glow shader '{}' failed to link: {}", new Object[]{name, GL20.glGetProgramInfoLog((int)p, (int)4096)});
                GL20.glDeleteProgram((int)p);
                throw new IllegalStateException("shader " + name + " did not link");
            }
            Program program = new Program(p);
            GL20.glUseProgram((int)p);
            for (int i = 0; i < samplers.length; ++i) {
                if (samplers[i] == null) continue;
                GL20.glUniform1i((int)program.u(samplers[i]), (int)i);
            }
            return program;
        }

        private static int compile(String name, int type, String source) {
            int s = GL20.glCreateShader((int)type);
            GL20.glShaderSource((int)s, (CharSequence)source);
            GL20.glCompileShader((int)s);
            if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
                FuriahsVisuals.LOG.warn("Glow shader '{}' failed to compile: {}", new Object[]{name, GL20.glGetShaderInfoLog((int)s, (int)4096)});
                GL20.glDeleteShader((int)s);
                throw new IllegalStateException("shader " + name + " did not compile");
            }
            return s;
        }

        int u(String name) {
            Integer loc = this.uniforms.get(name);
            if (loc == null) {
                loc = GL20.glGetUniformLocation((int)this.id, (CharSequence)name);
                this.uniforms.put(name, loc);
            }
            return loc;
        }

        void use() {
            GL20.glUseProgram((int)this.id);
        }

        void set1i(String name, int v) {
            GL20.glUniform1i((int)this.u(name), (int)v);
        }

        void set1f(String name, float v) {
            GL20.glUniform1f((int)this.u(name), (float)v);
        }

        void set2f(String name, float a, float b) {
            GL20.glUniform2f((int)this.u(name), (float)a, (float)b);
        }

        void set3f(String name, float a, float b, float c) {
            GL20.glUniform3f((int)this.u(name), (float)a, (float)b, (float)c);
        }

        void set4f(String name, float a, float b, float c, float d) {
            GL20.glUniform4f((int)this.u(name), (float)a, (float)b, (float)c, (float)d);
        }
    }

    private static final class State {
        private static final int UNITS = 7;
        private boolean gl30;
        private int drawFb;
        private int readFb;
        private int program;
        private int activeUnit;
        private boolean scissor;
        private final int[] viewport = new int[4];
        private final int[] bindings = new int[7];
        private boolean withTextures;

        private State() {
        }

        State save(boolean textures) {
            int i;
            State s = this;
            s.gl30 = GLContext.getCapabilities().OpenGL30;
            s.drawFb = GL11.glGetInteger((int)36006);
            s.readFb = s.gl30 ? GL11.glGetInteger((int)36010) : s.drawFb;
            s.program = GL11.glGetInteger((int)35725);
            s.activeUnit = GL11.glGetInteger((int)34016);
            s.scissor = GL11.glIsEnabled((int)3089);
            INTS.clear();
            GL11.glGetInteger((int)2978, (IntBuffer)INTS);
            for (i = 0; i < 4; ++i) {
                s.viewport[i] = INTS.get(i);
            }
            s.withTextures = textures;
            if (textures) {
                for (i = 0; i < 7; ++i) {
                    GlStateManager.func_179138_g((int)(OpenGlHelper.field_77478_a + i));
                    s.bindings[i] = GL11.glGetInteger((int)32873);
                }
                GlStateManager.func_179138_g((int)s.activeUnit);
            }
            if (s.scissor) {
                GL11.glDisable((int)3089);
            }
            return s;
        }

        void bindTarget() {
            this.bindFramebuffers();
            GlStateManager.func_179083_b((int)this.viewport[0], (int)this.viewport[1], (int)this.viewport[2], (int)this.viewport[3]);
        }

        void restore() {
            this.bindFramebuffers();
            GlStateManager.func_179083_b((int)this.viewport[0], (int)this.viewport[1], (int)this.viewport[2], (int)this.viewport[3]);
            GL20.glUseProgram((int)this.program);
            if (this.withTextures) {
                for (int i = 6; i >= 0; --i) {
                    GlStateManager.func_179138_g((int)(OpenGlHelper.field_77478_a + i));
                    GlStateManager.func_179144_i((int)this.bindings[i]);
                }
                GlStateManager.func_179126_j();
                GlStateManager.func_179132_a((boolean)true);
                GlStateManager.func_179089_o();
                GlStateManager.func_179141_d();
                GlStateManager.func_179084_k();
                GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
            }
            GlStateManager.func_179138_g((int)this.activeUnit);
            if (this.scissor) {
                GL11.glEnable((int)3089);
            }
        }

        private void bindFramebuffers() {
            if (this.gl30 && this.readFb != this.drawFb) {
                GL30.glBindFramebuffer((int)36008, (int)this.readFb);
                GL30.glBindFramebuffer((int)36009, (int)this.drawFb);
            } else {
                OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)this.drawFb);
            }
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.entity.player.EnumPlayerModelParts
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.weapons.ArmRenderer;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.SsaaBuffer;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponFx;
import com.furiah.visuals.module.weapons.WeaponLight;
import com.furiah.visuals.module.weapons.WeaponMesh;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponRenderer;
import com.furiah.visuals.module.weapons.WeaponShader;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.GlTarget;
import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class FirstPersonRenderer {
    static final float REFERENCE_ASPECT = 1.7777778f;
    private static final float NEAR = 0.02f;
    private static final float FAR = 8.0f;
    private final WeaponRenderer renderer;
    private final ArmRenderer arms = new ArmRenderer();
    private final SsaaBuffer ssaa = new SsaaBuffer();
    final WeaponLight light = new WeaponLight();
    final WeaponFx fx = new WeaponFx();
    private final GlSave save = new GlSave();
    private final Mat4 projection = new Mat4();
    private final Mat4 projRight = new Mat4();
    private final Mat4 projLeft = new Mat4();
    private final Mat4 drawProj = new Mat4();
    private final Item[] items = new Item[12];
    private int count;
    private final float[] corner = new float[4];
    private long lastNanos;
    private boolean failed;
    private String failure;
    float mosaic;
    boolean pixelDrawn;
    private GlTarget pixelFx;
    private int pixelPx = 8;
    private int fxW;
    private int fxH;
    private long pixelFxSmallSince;
    private final Mat4 camera = new Mat4();
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer((int)16);
    private static final Mat4 RECT = new Mat4();
    private static final Mat4 TMP = new Mat4();

    FirstPersonRenderer(WeaponRenderer renderer) {
        this.renderer = renderer;
        for (int i = 0; i < this.items.length; ++i) {
            this.items[i] = new Item();
        }
    }

    void clear() {
        this.count = 0;
        this.mosaic = 0.0f;
        this.pixelDrawn = false;
        this.fx.drawSide = 0;
    }

    void studioStyle(boolean pixel) {
        for (int i = 0; i < this.count; ++i) {
            if (this.items[i].arm) continue;
            this.items[i].look.pixel = pixel || this.items[i].assets != null && this.items[i].assets.pixelImport();
        }
        this.fx.drawSide = pixel ? 2 : 1;
    }

    Item addWeapon(WeaponAssets a, boolean leftAnchored, boolean mirrored) {
        Item it = this.next();
        if (it == null) {
            return null;
        }
        it.arm = false;
        it.ghost = false;
        it.assets = a;
        it.left = leftAnchored;
        it.mirrored = mirrored;
        float[] b = a.def.bounds;
        WeaponMesh m = a.mesh(0);
        if (m != null) {
            System.arraycopy(m.min, 0, it.bounds, 0, 3);
            System.arraycopy(m.max, 0, it.bounds, 3, 3);
        } else {
            System.arraycopy(b, 0, it.bounds, 0, 6);
        }
        return it;
    }

    Item addArm(boolean slim, boolean right, boolean sleeve, boolean leftAnchored, boolean mirrored) {
        float x0;
        Item it = this.next();
        if (it == null) {
            return null;
        }
        it.arm = true;
        it.ghost = false;
        it.assets = null;
        it.slim = slim;
        it.rightArm = right;
        it.sleeve = sleeve;
        it.left = leftAnchored;
        it.mirrored = mirrored;
        float f = right ? (slim ? -2.0f : -3.0f) : (x0 = -1.0f);
        float x1 = right ? 1.0f : (slim ? 2.0f : 3.0f);
        it.bounds[0] = x0 - 0.3f;
        it.bounds[1] = -30.3f;
        it.bounds[2] = -2.3f;
        it.bounds[3] = x1 + 0.3f;
        it.bounds[4] = 10.3f;
        it.bounds[5] = 2.3f;
        return it;
    }

    private Item next() {
        return this.count < this.items.length ? this.items[this.count++] : null;
    }

    String failure() {
        return this.failure;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void draw(Minecraft mc, float pt, float fov, WeaponOptions.AntiAliasing aa, boolean mask, float time, long now) {
        float dt;
        float f = dt = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastNanos) / 1.0E9f);
        if (!mask) {
            this.lastNanos = now;
        }
        this.renderer.setTime(time);
        WeaponAssets.pump();
        int w = mc.field_71443_c;
        int h = mc.field_71440_d;
        float aspect = (float)w / (float)Math.max(1, h);
        this.projection.perspective(fov, aspect, 0.02f, 8.0f);
        float shift = 1.0f - 1.7777778f / aspect;
        this.projRight.set(this.projection).screenAdjust(shift, 0.0f, 1.0f, 1.0f);
        this.projLeft.set(this.projection).screenAdjust(-shift, 0.0f, 1.0f, 1.0f);
        if (!mask) {
            this.light.updateFirstPerson(mc, pt, dt);
            this.fx.update(dt);
        }
        boolean simple = this.failed || WeaponsModule.simpleShading() || !this.renderer.shaders().supported() || this.renderer.shaders().weapon() == null;
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        this.save.save();
        try {
            if (mask) {
                this.drawMask(mc);
            } else if (simple) {
                this.drawSimple(mc);
            } else {
                this.drawShaded(mc, w, h, aa, time);
            }
        }
        catch (LinkageError | RuntimeException e) {
            if (!this.failed) {
                this.failed = true;
                this.failure = "The weapons' shader failed on this graphics driver (" + e + "); they are drawn the simple way.";
                FuriahsVisuals.LOG.error("The first-person weapon renderer failed; switching to the simple path", e);
            }
        }
        finally {
            this.save.restore();
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
        }
    }

    private void load(Item it, Mat4 rect, Mat4 camera) {
        this.drawProj.set(it.left ? this.projLeft : this.projRight);
        if (rect != null) {
            this.drawProj.premul(rect);
        }
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)this.drawProj.buffer());
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)camera.buffer());
        GlStateManager.func_179110_a((FloatBuffer)it.matrix.buffer());
    }

    private void captureCamera() {
        MATRIX.clear();
        GL11.glGetFloat((int)2982, (FloatBuffer)MATRIX);
        MATRIX.get(this.camera.m);
    }

    private void drawShaded(Minecraft mc, int w, int h, WeaponOptions.AntiAliasing aa, float time) {
        boolean pixelFx;
        this.captureCamera();
        int[] r = this.screenRect(w, h, 3);
        boolean buffered = false;
        Mat4 rect = null;
        boolean useBuffer = aa != WeaponOptions.AntiAliasing.OFF || this.mosaic > 0.0f;
        int factor = aa == WeaponOptions.AntiAliasing.OFF ? 2 : aa.factor();
        boolean bl = pixelFx = this.pixelDrawn && this.fx.hasAnything() && this.renderer.module != null && this.renderer.module.pixelEffects.get() && this.renderer.shaders().pixelFx() != null;
        if (r != null && useBuffer && this.ssaa.begin(r[0], r[1], r[2], r[3], factor)) {
            buffered = true;
            float x0 = (float)r[0] / (float)w * 2.0f - 1.0f;
            float x1 = (float)(r[0] + r[2]) / (float)w * 2.0f - 1.0f;
            float y0 = (float)r[1] / (float)h * 2.0f - 1.0f;
            float y1 = (float)(r[1] + r[3]) / (float)h * 2.0f - 1.0f;
            rect = RECT.identity().screenAdjust(-(x0 + x1) / 2.0f, -(y0 + y1) / 2.0f, 2.0f / (x1 - x0), 2.0f / (y1 - y0));
        } else if (r == null) {
            return;
        }
        if (!buffered) {
            this.drawShimmer();
        }
        GlStateManager.func_179126_j();
        GlStateManager.func_179143_c((int)515);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179129_p();
        GlStateManager.func_179118_c();
        GlStateManager.func_179140_f();
        GlStateManager.func_179103_j((int)7425);
        if (buffered) {
            GlStateManager.func_179084_k();
        } else {
            GlStateManager.func_179086_m((int)256);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        }
        if (!this.renderer.beginShaded(this.light, false, time)) {
            throw new IllegalStateException("no weapon shader");
        }
        this.renderer.setBaseBlend(!buffered);
        this.renderer.setClearStrings(true);
        WeaponShader.Program p = this.renderer.program();
        EntityPlayerSP player = mc.field_71439_g;
        for (int i = 0; i < this.count; ++i) {
            Item it = this.items[i];
            this.load(it, rect, this.camera);
            if (it.arm) {
                p.set1f("uMat", 30.0f);
                p.set1f("uAlpha", 1.0f);
                mc.func_110434_K().func_110577_a(player.func_110306_p());
                if (it.mirrored) {
                    GL11.glFrontFace((int)2304);
                }
                this.arms.draw(it.slim, it.rightArm, it.sleeve);
                if (!it.mirrored) continue;
                GL11.glFrontFace((int)2305);
                continue;
            }
            if (it.ghost) {
                GlStateManager.func_179147_l();
                GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
                GlStateManager.func_179132_a((boolean)false);
                this.renderer.draw(it.assets, 1, it.look, WeaponRenderer.Mode.SHADED, it.mirrored);
                GlStateManager.func_179132_a((boolean)true);
                if (!buffered) continue;
                GlStateManager.func_179084_k();
                continue;
            }
            this.renderer.draw(it.assets, 0, it.look, WeaponRenderer.Mode.SHADED, it.mirrored);
        }
        this.renderer.setClearStrings(false);
        this.renderer.endShaded();
        if (!pixelFx) {
            this.drawFx(rect);
        }
        if (buffered) {
            this.save.bindTarget();
            this.drawShimmer();
            WeaponShader.Program c = this.renderer.shaders().composite();
            if (c != null) {
                GlStateManager.func_179128_n((int)5889);
                GlStateManager.func_179096_D();
                GlStateManager.func_179128_n((int)5888);
                GlStateManager.func_179096_D();
                int[] vp = this.save.viewport();
                float block = this.mosaic > 0.0f ? 1.0f + this.mosaic * Math.max((float)this.pixelPx * 1.6f, (float)h / 40.0f) : 0.0f;
                this.ssaa.composite(c, vp[2], vp[3], -1, 0.0f, block);
            }
        }
        if (pixelFx) {
            this.drawPixelFx(mc, w, h);
        }
    }

    private void drawPixelFx(Minecraft mc, int w, int h) {
        int k = this.pixelPx = this.weaponPixelOnScreen(w, h);
        int[] r = this.screenRect(w, h, 3);
        if (r == null) {
            return;
        }
        int lw = Math.max(1, (r[2] + k - 1) / k);
        int lh = Math.max(1, (r[3] + k - 1) / k);
        long now = System.nanoTime();
        if (this.pixelFx != null && (this.pixelFx.width < lw || this.pixelFx.height < lh)) {
            GlTarget.delete(this.pixelFx);
            this.pixelFx = null;
        }
        if (this.pixelFx != null && lw * 2 < this.pixelFx.width && lh * 2 < this.pixelFx.height) {
            if (this.pixelFxSmallSince == 0L) {
                this.pixelFxSmallSince = now;
            } else if (now - this.pixelFxSmallSince > 5000000000L) {
                GlTarget.delete(this.pixelFx);
                this.pixelFx = null;
            }
        } else {
            this.pixelFxSmallSince = 0L;
        }
        if (this.pixelFx == null) {
            this.pixelFx = GlTarget.create(lw + 8, lh + 8, 32856, 6408, false, true);
            this.pixelFxSmallSince = 0L;
            if (this.pixelFx == null) {
                return;
            }
        }
        this.fxW = lw;
        this.fxH = lh;
        int rw = lw * k;
        int rh = lh * k;
        float x0 = (float)r[0] / (float)w * 2.0f - 1.0f;
        float x1 = (float)(r[0] + rw) / (float)w * 2.0f - 1.0f;
        float y0 = (float)r[1] / (float)h * 2.0f - 1.0f;
        float y1 = (float)(r[1] + rh) / (float)h * 2.0f - 1.0f;
        Mat4 rect = RECT.identity().screenAdjust(-(x0 + x1) / 2.0f, -(y0 + y1) / 2.0f, 2.0f / (x1 - x0), 2.0f / (y1 - y0));
        this.pixelFx.bind();
        GlStateManager.func_179083_b((int)0, (int)0, (int)lw, (int)lh);
        GlStateManager.func_179082_a((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179086_m((int)16640);
        GL20.glUseProgram((int)0);
        GlStateManager.func_179126_j();
        GlStateManager.func_179143_c((int)515);
        GlStateManager.func_179135_a((boolean)false, (boolean)false, (boolean)false, (boolean)false);
        for (int i = 0; i < this.count; ++i) {
            Item it = this.items[i];
            if (it.ghost) continue;
            this.load(it, rect, this.camera);
            if (it.arm) {
                this.arms.draw(it.slim, it.rightArm, false);
                continue;
            }
            this.renderer.draw(it.assets, 0, it.look, WeaponRenderer.Mode.MASK, it.mirrored);
        }
        GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        this.drawFx(rect);
        this.save.bindTarget();
        int[] vp = this.save.viewport();
        GlStateManager.func_179083_b((int)vp[0], (int)vp[1], (int)vp[2], (int)vp[3]);
        WeaponShader.Program c = this.renderer.shaders().pixelFx();
        if (c == null) {
            return;
        }
        c.use();
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179098_w();
        GlStateManager.func_179144_i((int)this.pixelFx.texture);
        GlStateManager.func_179097_i();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179129_p();
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        float u1 = (float)lw / (float)this.pixelFx.width;
        float v1 = (float)lh / (float)this.pixelFx.height;
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b((double)x0, (double)y0, 0.0).func_181673_a(0.0, 0.0).func_181675_d();
        wr.func_181662_b((double)x1, (double)y0, 0.0).func_181673_a((double)u1, 0.0).func_181675_d();
        wr.func_181662_b((double)x1, (double)y1, 0.0).func_181673_a((double)u1, (double)v1).func_181675_d();
        wr.func_181662_b((double)x0, (double)y1, 0.0).func_181673_a(0.0, (double)v1).func_181675_d();
        t.func_78381_a();
        GL20.glUseProgram((int)0);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179126_j();
    }

    private int weaponPixelOnScreen(int w, int h) {
        for (int i = 0; i < this.count; ++i) {
            Item it = this.items[i];
            if (it.arm || it.ghost) continue;
            Mat4 full = TMP.set(it.left ? this.projLeft : this.projRight).mul(this.camera).mul(it.matrix);
            full.transform(0.0f, 0.0f, 0.0f, this.corner);
            if (this.corner[3] < 0.01f) continue;
            float ax = this.corner[0] / this.corner[3] * 0.5f * (float)w;
            float ay = this.corner[1] / this.corner[3] * 0.5f * (float)h;
            full.transform(0.0f, 0.03125f, 0.0f, this.corner);
            if (this.corner[3] < 0.01f) continue;
            float bx = this.corner[0] / this.corner[3] * 0.5f * (float)w;
            float by = this.corner[1] / this.corner[3] * 0.5f * (float)h;
            float d = (float)Math.sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay));
            return Math.max(2, Math.min(64, Math.round(d)));
        }
        return this.pixelPx;
    }

    private void drawFx(Mat4 rect) {
        if (!this.fx.hasAnything()) {
            return;
        }
        GL20.glUseProgram((int)0);
        this.drawProj.set(this.projRight);
        if (rect != null) {
            this.drawProj.premul(rect);
        }
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)this.drawProj.buffer());
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)this.camera.buffer());
        this.fx.draw(this.light.light);
    }

    private void drawShimmer() {
        if (!this.fx.hasShimmer()) {
            return;
        }
        GL20.glUseProgram((int)0);
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)this.projRight.buffer());
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)this.camera.buffer());
        GlStateManager.func_179097_i();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179129_p();
        GlStateManager.func_179118_c();
        GlStateManager.func_179106_n();
        GlStateManager.func_179140_f();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179098_w();
        GlStateManager.func_179147_l();
        this.fx.drawShimmer();
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)true);
    }

    private int[] screenRect(int w, int h, int pad) {
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -3.4028235E38f;
        float maxY = -3.4028235E38f;
        if (this.fx.hasAnything()) {
            float[] box = new float[]{minX, minY, maxX, maxY};
            this.fx.bounds(TMP.set(this.projRight).mul(this.camera), box);
            minX = box[0];
            minY = box[1];
            maxX = box[2];
            maxY = box[3];
        }
        Mat4 full = TMP;
        for (int i = 0; i < this.count; ++i) {
            Item it = this.items[i];
            full.set(it.left ? this.projLeft : this.projRight).mul(this.camera).mul(it.matrix);
            float[] b = it.bounds;
            for (int k = 0; k < 8; ++k) {
                float x = (k & 1) == 0 ? b[0] : b[3];
                float y = (k & 2) == 0 ? b[1] : b[4];
                float z = (k & 4) == 0 ? b[2] : b[5];
                full.transform(x, y, z, this.corner);
                float cw = this.corner[3];
                if (cw < 0.01f) {
                    minX = -1.0f;
                    minY = -1.0f;
                    maxX = 1.0f;
                    maxY = 1.0f;
                    continue;
                }
                float nx = this.corner[0] / cw;
                float ny = this.corner[1] / cw;
                minX = Math.min(minX, nx);
                minY = Math.min(minY, ny);
                maxX = Math.max(maxX, nx);
                maxY = Math.max(maxY, ny);
            }
        }
        if (minX > maxX) {
            return null;
        }
        int x0 = (int)Math.floor((minX * 0.5f + 0.5f) * (float)w) - pad;
        int x1 = (int)Math.ceil((maxX * 0.5f + 0.5f) * (float)w) + pad;
        int y0 = (int)Math.floor((minY * 0.5f + 0.5f) * (float)h) - pad;
        int y1 = (int)Math.ceil((maxY * 0.5f + 0.5f) * (float)h) + pad;
        x0 = Math.max(0, x0);
        y0 = Math.max(0, y0);
        x1 = Math.min(w, x1);
        y1 = Math.min(h, y1);
        if (x1 - x0 < 2 || y1 - y0 < 2) {
            return null;
        }
        return new int[]{x0, y0, x1 - x0, y1 - y0};
    }

    private void drawMask(Minecraft mc) {
        this.captureCamera();
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179143_c((int)515);
        GlStateManager.func_179129_p();
        for (int pass = 0; pass < 2; ++pass) {
            for (int i = 0; i < this.count; ++i) {
                Item it = this.items[i];
                if (it.arm != (pass == 0) || it.ghost) continue;
                this.load(it, null, this.camera);
                if (it.arm) {
                    GlStateManager.func_179135_a((boolean)false, (boolean)false, (boolean)false, (boolean)false);
                    this.arms.draw(it.slim, it.rightArm, false);
                    GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)true);
                    continue;
                }
                this.renderer.draw(it.assets, 0, it.look, WeaponRenderer.Mode.MASK, it.mirrored);
            }
        }
    }

    private void drawSimple(Minecraft mc) {
        this.captureCamera();
        GlStateManager.func_179086_m((int)256);
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179084_k();
        GlStateManager.func_179141_d();
        GlStateManager.func_179129_p();
        GlStateManager.func_179091_B();
        Minecraft m = mc;
        int combined = m.field_71441_e.func_175626_b(new BlockPos(m.field_71439_g.field_70165_t, m.field_71439_g.field_70163_u + (double)m.field_71439_g.func_70047_e(), m.field_71439_g.field_70161_v), 0);
        OpenGlHelper.func_77475_a((int)OpenGlHelper.field_77476_b, (float)(combined & 0xFFFF), (float)(combined >> 16));
        EntityPlayerSP player = mc.field_71439_g;
        for (int i = 0; i < this.count; ++i) {
            Item it = this.items[i];
            if (it.ghost) continue;
            this.load(it, null, this.camera);
            if (it.arm) {
                mc.func_110434_K().func_110577_a(player.func_110306_p());
                RenderHelper.func_74519_b();
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                this.arms.draw(it.slim, it.rightArm, it.sleeve);
                RenderHelper.func_74518_a();
                continue;
            }
            this.renderer.draw(it.assets, 1, it.look, WeaponRenderer.Mode.SIMPLE, it.mirrored);
        }
        this.drawFx(null);
    }

    void drawStudio(Minecraft mc, ResourceLocation skin, float fov, int w, int h, float time) {
        this.renderer.setTime(time);
        float aspect = (float)w / (float)Math.max(1, h);
        this.projection.perspective(fov, aspect, 0.02f, 8.0f);
        float shift = 1.0f - 1.7777778f / aspect;
        this.projRight.set(this.projection).screenAdjust(shift, 0.0f, 1.0f, 1.0f);
        this.projLeft.set(this.projection).screenAdjust(-shift, 0.0f, 1.0f, 1.0f);
        this.camera.identity();
        this.light.studio(0.0f, 180.0f);
        boolean simple = this.failed || WeaponsModule.simpleShading() || !this.renderer.shaders().supported() || this.renderer.shaders().weapon() == null;
        GlStateManager.func_179126_j();
        GlStateManager.func_179143_c((int)515);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179129_p();
        GlStateManager.func_179140_f();
        GlStateManager.func_179103_j((int)7425);
        if (simple) {
            GlStateManager.func_179084_k();
            GlStateManager.func_179141_d();
            GlStateManager.func_179091_B();
            OpenGlHelper.func_77475_a((int)OpenGlHelper.field_77476_b, (float)240.0f, (float)240.0f);
            for (int i = 0; i < this.count; ++i) {
                Item it = this.items[i];
                if (it.ghost) continue;
                this.load(it, null, this.camera);
                if (it.arm) {
                    mc.func_110434_K().func_110577_a(skin);
                    RenderHelper.func_74519_b();
                    GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                    this.arms.draw(it.slim, it.rightArm, it.sleeve);
                    RenderHelper.func_74518_a();
                    continue;
                }
                this.renderer.draw(it.assets, 1, it.look, WeaponRenderer.Mode.SIMPLE, it.mirrored);
            }
            this.drawFx(null);
            return;
        }
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        if (!this.renderer.beginShaded(this.light, false, time)) {
            return;
        }
        WeaponShader.Program p = this.renderer.program();
        for (int i = 0; i < this.count; ++i) {
            Item it = this.items[i];
            this.load(it, null, this.camera);
            if (it.arm) {
                p.set1f("uMat", 30.0f);
                p.set1f("uAlpha", 1.0f);
                mc.func_110434_K().func_110577_a(skin);
                this.arms.draw(it.slim, it.rightArm, it.sleeve);
                continue;
            }
            if (it.ghost) {
                GlStateManager.func_179132_a((boolean)false);
                this.renderer.draw(it.assets, 1, it.look, WeaponRenderer.Mode.SHADED, it.mirrored);
                GlStateManager.func_179132_a((boolean)true);
                continue;
            }
            this.renderer.draw(it.assets, 0, it.look, WeaponRenderer.Mode.SHADED, it.mirrored);
        }
        this.renderer.endShaded();
        this.drawFx(null);
    }

    void loadStudioProjection() {
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)this.projRight.buffer());
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
    }

    static boolean sleeve(AbstractClientPlayer p, boolean right) {
        return p.func_175148_a(right ? EnumPlayerModelParts.RIGHT_SLEEVE : EnumPlayerModelParts.LEFT_SLEEVE);
    }

    void release() {
        this.ssaa.delete();
        this.fx.release();
        this.fx.clear();
    }

    static final class Item {
        final Mat4 matrix = new Mat4();
        boolean left;
        boolean arm;
        boolean slim;
        boolean rightArm;
        boolean sleeve;
        WeaponAssets assets;
        WeaponRenderer.Look look = new WeaponRenderer.Look();
        boolean mirrored;
        boolean ghost;
        final float[] bounds = new float[6];

        Item() {
        }
    }
}


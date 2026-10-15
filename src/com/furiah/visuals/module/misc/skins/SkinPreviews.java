/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.GlTarget;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class SkinPreviews {
    private static final long FRAME = 33000000L;
    private static final int TOP = -13881285;
    private static final int BOTTOM = -15460836;
    private static final float FOV = 30.0f;
    private static final int PER_FRAME = 2;
    private static final int KEEP = 160;
    private final GlSave save = new GlSave();
    private final Camera cam = new Camera();
    private final BodyProxy.Snapshot body = new BodyProxy.Snapshot();
    private final BodyProxy.Part[] parts = BodyProxy.newParts();
    private final BodyProxy.Look look = new BodyProxy.Look();
    private final Map<String, Picture> pictures = new HashMap<String, Picture>();
    private GlTarget bigTarget;
    private GlTarget cardTarget;
    private long bigDrawn;
    private long frameNanos;
    private int drawnThisFrame;
    private boolean failed;
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer((int)16);
    static final int HOVER = 0;
    static final int SEARCH = 1;
    private final GlTarget[] liveTargets = new GlTarget[2];
    private final String[] liveKeys = new String[2];
    private final long[] liveDrawn = new long[2];
    static final float CARD_YAW = 22.0f;

    SkinPreviews() {
    }

    boolean failed() {
        return this.failed;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int drawBig(ResourceLocation skin, boolean slim, int w, int h, float yaw, boolean walk, double time) {
        if (this.failed || skin == null) {
            return -1;
        }
        w = Math.max(16, Math.min(2048, w));
        h = Math.max(16, Math.min(2048, h));
        if (this.bigTarget != null && (this.bigTarget.width != w || this.bigTarget.height != h)) {
            GlTarget.delete(this.bigTarget);
            this.bigTarget = null;
        }
        long now = ClientClock.nanos();
        if (this.bigTarget != null && now - this.bigDrawn < 33000000L) {
            return this.bigTarget.texture;
        }
        this.bigDrawn = now;
        this.begin();
        try {
            if (this.bigTarget == null) {
                this.bigTarget = GlTarget.create(w, h, 32856, 6408, true, true);
                if (this.bigTarget == null) {
                    this.fail(null);
                    int n = -1;
                    return n;
                }
            }
            this.bigTarget.bind();
            this.scene(skin, slim, w, h, yaw, walk, time, 4.6f, true);
            int n = this.bigTarget.texture;
            return n;
        }
        catch (LinkageError | RuntimeException e) {
            this.fail(e);
            int n = -1;
            return n;
        }
        finally {
            this.end();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int drawLive(int slot, String key, ResourceLocation skin, boolean slim, int w, int h, double time) {
        if (this.failed || skin == null) {
            return -1;
        }
        w = Math.max(16, Math.min(1024, w));
        h = Math.max(16, Math.min(1024, h));
        GlTarget t = this.liveTargets[slot];
        if (t != null && (t.width != w || t.height != h)) {
            GlTarget.delete(t);
            this.liveTargets[slot] = null;
            t = null;
        }
        long now = ClientClock.nanos();
        if (t != null && key.equals(this.liveKeys[slot]) && now - this.liveDrawn[slot] < 33000000L) {
            return t.texture;
        }
        this.liveDrawn[slot] = now;
        this.liveKeys[slot] = key;
        this.begin();
        try {
            if (t == null && (t = (this.liveTargets[slot] = GlTarget.create(w, h, 32856, 6408, true, true))) == null) {
                this.fail(null);
                int n = -1;
                return n;
            }
            t.bind();
            this.scene(skin, slim, w, h, 22.0f + (float)(time * 40.0 % 360.0), false, time, 4.4f, false);
            int n = t.texture;
            return n;
        }
        catch (LinkageError | RuntimeException e) {
            this.fail(e);
            int n = -1;
            return n;
        }
        finally {
            this.end();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int card(String key, ResourceLocation skin, boolean slim, int version, boolean ready, int w, int h) {
        w = Math.max(16, Math.min(512, w));
        h = Math.max(16, Math.min(512, h));
        Picture p = this.pictures.get(key);
        long now = System.nanoTime();
        if (p != null) {
            p.usedAt = now;
            if (p.w == w && p.h == h && p.version == version && p.slim == slim) {
                return p.texture;
            }
        }
        if (this.failed || !ready || skin == null) {
            return p != null ? p.texture : -1;
        }
        if (now - this.frameNanos > 8000000L) {
            this.frameNanos = now;
            this.drawnThisFrame = 0;
        }
        if (this.drawnThisFrame >= 2) {
            return p != null ? p.texture : -1;
        }
        ++this.drawnThisFrame;
        if (p == null) {
            if (this.pictures.size() >= 160) {
                this.forgetOldest();
            }
            p = new Picture();
            this.pictures.put(key, p);
        }
        this.begin();
        try {
            if (this.cardTarget != null && (this.cardTarget.width != w || this.cardTarget.height != h)) {
                GlTarget.delete(this.cardTarget);
                this.cardTarget = null;
            }
            if (this.cardTarget == null) {
                this.cardTarget = GlTarget.create(w, h, 32856, 6408, true, true);
                if (this.cardTarget == null) {
                    this.fail(null);
                    int n = -1;
                    return n;
                }
            }
            this.cardTarget.bind();
            this.scene(skin, slim, w, h, 22.0f, false, 0.0, 4.4f, false);
            if (p.texture < 0) {
                p.texture = TextureUtil.func_110996_a();
            }
            GlStateManager.func_179144_i((int)p.texture);
            GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
            GL11.glTexParameteri((int)3553, (int)10240, (int)9728);
            GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
            GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
            GL11.glCopyTexImage2D((int)3553, (int)0, (int)32856, (int)0, (int)0, (int)w, (int)h, (int)0);
            p.w = w;
            p.h = h;
            p.version = version;
            p.slim = slim;
            p.usedAt = now;
            int n = p.texture;
            return n;
        }
        catch (LinkageError | RuntimeException e) {
            this.fail(e);
            int n = -1;
            return n;
        }
        finally {
            this.end();
        }
    }

    boolean cardFresh(String key, int version, boolean slim, int w, int h) {
        Picture p = this.pictures.get(key);
        return p != null && p.w == Math.max(16, Math.min(512, w)) && p.h == Math.max(16, Math.min(512, h)) && p.version == version && p.slim == slim;
    }

    void forget(String key) {
        Picture p = this.pictures.remove(key);
        if (p != null && p.texture > 0) {
            TextureUtil.func_147942_a((int)p.texture);
        }
    }

    private void forgetOldest() {
        String oldest = null;
        long at = Long.MAX_VALUE;
        for (Map.Entry<String, Picture> e : this.pictures.entrySet()) {
            if (e.getValue().usedAt >= at) continue;
            at = e.getValue().usedAt;
            oldest = e.getKey();
        }
        if (oldest != null) {
            this.forget(oldest);
        }
    }

    void trim() {
        long now = System.nanoTime();
        Iterator<Map.Entry<String, Picture>> it = this.pictures.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Picture> e = it.next();
            if (now - e.getValue().usedAt <= 60000000000L) continue;
            if (e.getValue().texture > 0) {
                TextureUtil.func_147942_a((int)e.getValue().texture);
            }
            it.remove();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void scene(ResourceLocation skin, boolean slim, int w, int h, float yaw, boolean walk, double time, float dist, boolean floor) {
        SkinPreviews.backdrop();
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        SkinPreviews.perspective(30.0f, (float)w / (float)h, 0.05f, 50.0f);
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179109_b((float)0.0f, (float)0.0f, (float)(-dist));
        GlStateManager.func_179114_b((float)7.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        GlStateManager.func_179109_b((float)0.0f, (float)-0.93f, (float)0.0f);
        RenderState.begin();
        try {
            Vfx.setCamera(this.cam);
            this.cam.captureModelView();
            if (floor) {
                RenderState.translucent(false);
                Vfx.flatSprite(Textures.GLOW, 0.0, 0.004, 0.0, 0.62, 0.0, 0x6E000000);
                Vfx.flush();
            }
            BodyProxy.Snapshot b = this.body;
            b.skin = skin;
            b.cape = null;
            b.slim = slim;
            for (int i = 0; i < 4; ++i) {
                b.armor[i] = null;
            }
            b.held = null;
            b.entity = null;
            b.name = "";
            b.id = null;
            b.entityId = -5;
            b.vz = 0.0;
            b.vy = 0.0;
            b.vx = 0.0;
            b.light = 0xF000F0;
            b.valid = true;
            b.pose.mannequin((float)(time * 20.0), slim, 0.0);
            b.pose.bodyYaw = yaw;
            if (walk) {
                b.pose.limbSwing = (float)(time * 13.0);
                b.pose.limbSwingAmount = 0.75f;
            }
            BodyProxy.rest(b, this.parts);
            this.look.reset();
            this.look.lightmap = false;
            this.look.cape = false;
            BodyProxy.draw(b, this.parts, this.look, 0.0, 0.0, 0.0);
            Vfx.flush();
        }
        finally {
            RenderState.end();
        }
    }

    private static void backdrop() {
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179129_p();
        GlStateManager.func_179084_k();
        GlStateManager.func_179118_c();
        GlStateManager.func_179140_f();
        GlStateManager.func_179106_n();
        GlStateManager.func_179098_w();
        GlStateManager.func_179126_j();
        GlStateManager.func_179143_c((int)519);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        GlStateManager.func_179103_j((int)7425);
        Vfx.resetTextureBinding();
        Vfx.quad(-1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, -1.0, 1.0, -1.0, -1.0, 1.0, -13881285, -13881285, -15460836, -15460836);
        Vfx.flush();
        GlStateManager.func_179143_c((int)515);
    }

    private static void perspective(float fovY, float aspect, float near, float far) {
        float f = (float)(1.0 / Math.tan(Math.toRadians(fovY) / 2.0));
        MATRIX.clear();
        MATRIX.put(f / aspect).put(0.0f).put(0.0f).put(0.0f);
        MATRIX.put(0.0f).put(f).put(0.0f).put(0.0f);
        MATRIX.put(0.0f).put(0.0f).put((far + near) / (near - far)).put(-1.0f);
        MATRIX.put(0.0f).put(0.0f).put(2.0f * far * near / (near - far)).put(0.0f);
        MATRIX.flip();
        GlStateManager.func_179110_a((FloatBuffer)MATRIX);
    }

    private void begin() {
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        this.save.save();
        GL20.glUseProgram((int)0);
        GL11.glDisable((int)3089);
        Textures.ensureLoaded();
    }

    private void end() {
        this.save.restore();
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179121_F();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179121_F();
    }

    private void fail(Throwable e) {
        this.failed = true;
        if (e != null) {
            FuriahsVisuals.LOG.warn("Skins' previews are off: they could not be drawn", e);
        } else {
            FuriahsVisuals.LOG.warn("Skins' previews are off: no offscreen target could be made here");
        }
    }

    static final class Picture {
        int texture = -1;
        int w;
        int h;
        int version;
        boolean slim;
        long usedAt;

        Picture() {
        }
    }
}


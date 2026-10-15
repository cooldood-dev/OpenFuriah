/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.targetaura;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.targetaura.AuraState;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.GlTarget;
import com.furiah.visuals.render.ParticleSystem;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class AuraPreviews {
    private static final int COLS = 5;
    private static final int ROWS = 4;
    private static final int CELLS = 20;
    private static final long FRAME = 33000000L;
    private static final float FOV = 34.0f;
    private static final int STAGE_TOP = -15394262;
    private static final int STAGE_HORIZON = -14011568;
    private static final int PLATFORM = -14275784;
    private static final int PLATFORM_RIM = -12959406;
    private final TargetAuraModule module;
    private final Card[] cards = new Card[EffectType.values().length];
    private final GlSave save = new GlSave();
    private GlTarget atlas;
    private int cellW;
    private int cellH;
    private final EffectType[] cellOwner = new EffectType[20];
    private final boolean[] cellTaken = new boolean[20];
    private final boolean[] fresh = new boolean[20];
    private long drawn;
    private long drawnClock;
    private boolean failed;
    private float drawMillis;
    private final BodyProxy.Snapshot body = new BodyProxy.Snapshot();
    private final BodyProxy.Part[] parts = BodyProxy.newParts();
    private final BodyProxy.Look look = new BodyProxy.Look();
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer((int)16);

    AuraPreviews(TargetAuraModule module) {
        this.module = module;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int drawCards(List<EffectType> shown, int w, int h, int[] cells) {
        int i;
        long start;
        float dt;
        long now;
        boolean due;
        int n;
        block17: {
            int k;
            EffectType t;
            int i2;
            Arrays.fill(cells, -1);
            if (this.failed || shown.isEmpty()) {
                return -1;
            }
            w = Math.max(16, Math.min(512, w));
            h = Math.max(16, Math.min(512, h));
            if (this.atlas != null && (this.cellW != w || this.cellH != h)) {
                GlTarget.delete(this.atlas);
                this.atlas = null;
            }
            if (this.atlas == null) {
                Arrays.fill(this.cellOwner, null);
            }
            this.cellW = w;
            this.cellH = h;
            Arrays.fill(this.cellTaken, false);
            n = Math.min(shown.size(), 20);
            for (i2 = 0; i2 < n; ++i2) {
                t = shown.get(i2);
                for (k = 0; k < 20; ++k) {
                    if (this.cellTaken[k] || this.cellOwner[k] != t) continue;
                    cells[t.ordinal()] = k;
                    this.cellTaken[k] = true;
                    break;
                }
                this.fresh[i2] = cells[t.ordinal()] < 0;
            }
            block7: for (i2 = 0; i2 < n; ++i2) {
                t = shown.get(i2);
                if (cells[t.ordinal()] >= 0) continue;
                for (k = 0; k < 20; ++k) {
                    if (this.cellTaken[k]) continue;
                    cells[t.ordinal()] = k;
                    this.cellTaken[k] = true;
                    continue block7;
                }
            }
            long wall = System.nanoTime();
            due = wall - this.drawn >= 33000000L;
            boolean anyFresh = false;
            for (int i3 = 0; i3 < n; ++i3) {
                anyFresh |= this.fresh[i3];
            }
            if (!due && !anyFresh && this.atlas != null) {
                return this.atlas.texture;
            }
            now = ClientClock.nanos();
            float f = dt = this.drawn == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.drawnClock) / 1.0E9f);
            if (due) {
                this.drawn = wall;
                this.drawnClock = now;
            }
            start = System.nanoTime();
            this.begin();
            if (this.atlas != null) break block17;
            this.atlas = GlTarget.create(w * 5, h * 4, 32856, 6408, true, true);
            if (this.atlas != null) break block17;
            this.fail(null);
            int n2 = -1;
            this.end();
            float ms = (float)(System.nanoTime() - start) / 1000000.0f;
            this.drawMillis = this.drawMillis == 0.0f ? ms : this.drawMillis + (ms - this.drawMillis) * 0.1f;
            return n2;
        }
        try {
            this.atlas.bind();
            this.prepareBody();
            for (i = 0; i < n; ++i) {
                EffectType t = shown.get(i);
                int cell = cells[t.ordinal()];
                if (cell < 0 || !due && !this.fresh[i]) continue;
                Card card = this.cards[t.ordinal()];
                if (card == null) {
                    Card card2 = new Card();
                    this.cards[t.ordinal()] = card2;
                    card = card2;
                }
                GlStateManager.func_179083_b((int)(cell % 5 * w), (int)(cell / 5 * h), (int)w, (int)h);
                this.scene(t, card, w, h, dt, now);
                this.cellOwner[cell] = t;
            }
            i = this.atlas.texture;
        }
        catch (LinkageError | RuntimeException e) {
            int n3;
            try {
                this.fail(e);
                n3 = -1;
                this.end();
            }
            catch (Throwable throwable) {
                this.end();
                float ms = (float)(System.nanoTime() - start) / 1000000.0f;
                this.drawMillis = this.drawMillis == 0.0f ? ms : this.drawMillis + (ms - this.drawMillis) * 0.1f;
                throw throwable;
            }
            float ms = (float)(System.nanoTime() - start) / 1000000.0f;
            this.drawMillis = this.drawMillis == 0.0f ? ms : this.drawMillis + (ms - this.drawMillis) * 0.1f;
            return n3;
        }
        this.end();
        float ms = (float)(System.nanoTime() - start) / 1000000.0f;
        this.drawMillis = this.drawMillis == 0.0f ? ms : this.drawMillis + (ms - this.drawMillis) * 0.1f;
        return i;
    }

    float[] cellUv(int cell, float[] out) {
        float aw = this.cellW * 5;
        float ah = this.cellH * 4;
        int cx = cell % 5 * this.cellW;
        int cy = cell / 5 * this.cellH;
        out[0] = (float)cx / aw;
        out[2] = (float)(cx + this.cellW) / aw;
        out[1] = (float)(cy + this.cellH) / ah;
        out[3] = (float)cy / ah;
        return out;
    }

    float drawMillisForTest() {
        return this.drawMillis;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void scene(EffectType type, Card card, int vw, int vh, float dt, long now) {
        AuraPreviews.backdrop();
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        AuraPreviews.perspective(34.0f, (float)vw / (float)vh, 0.05f, 100.0f);
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179109_b((float)0.0f, (float)0.0f, (float)-5.6f);
        GlStateManager.func_179114_b((float)10.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        GlStateManager.func_179114_b((float)-28.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.func_179109_b((float)0.0f, (float)-1.12f, (float)0.0f);
        RenderState.begin();
        try {
            card.cam.captureModelView();
            Vfx.setCamera(card.cam);
            AuraPreviews.platform();
            this.figure(card.state.age(now));
        }
        finally {
            RenderState.end();
        }
        card.particles.update(dt);
        this.module.drawCard(type, card.ctx, card.state, card.particles, card.cam, dt, now);
    }

    private void figure(double time) {
        BodyProxy.Snapshot b = this.body;
        b.pose.mannequin((float)(time * 20.0), b.slim, 0.0);
        b.pose.x = 0.0;
        b.pose.z = 0.0;
        b.pose.bodyYaw = 0.0f;
        b.pose.limbSwing = 0.0f;
        b.pose.limbSwingAmount = 0.0f;
        b.pose.sneaking = false;
        BodyProxy.rest(b, this.parts);
        this.look.reset();
        this.look.lightmap = false;
        this.look.cape = false;
        BodyProxy.draw(b, this.parts, this.look, 0.0, 0.0, 0.0);
        Vfx.flush();
    }

    private void prepareBody() {
        Minecraft mc = Minecraft.func_71410_x();
        UUID id = mc.field_71439_g != null ? mc.field_71439_g.func_110124_au() : mc.func_110432_I().func_148256_e().getId();
        BodyProxy.Snapshot b = this.body;
        b.skin = SkinHooks.ownSkin();
        b.slim = SkinHooks.ownSlim();
        b.cape = null;
        for (int i = 0; i < 4; ++i) {
            b.armor[i] = null;
        }
        b.held = null;
        b.entity = null;
        b.name = mc.func_110432_I().func_111285_a();
        b.id = id;
        b.entityId = -5;
        b.vz = 0.0;
        b.vy = 0.0;
        b.vx = 0.0;
        b.light = 0xF000F0;
        b.valid = true;
    }

    private static void platform() {
        RenderState.translucent(true);
        Vfx.flatSprite(Textures.RADIAL_FILL, 0.0, 0.001, 0.0, 1.15, 0.0, -1339675848);
        Vfx.flatRing(Textures.LINE_CORE, 0.0, 0.002, 0.0, 1.12, 0.03, 64, 1614430546);
        Vfx.flush();
        RenderState.additive();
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
        Vfx.quad(-1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, -1.0, 1.0, -1.0, -1.0, 1.0, -15394262, -15394262, -14011568, -14011568);
        Vfx.flush();
        GlStateManager.func_179143_c((int)515);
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
            FuriahsVisuals.LOG.warn("Target Aura's card previews are off: they could not be drawn", e);
        } else {
            FuriahsVisuals.LOG.warn("Target Aura's card previews are off: no offscreen target could be made here");
        }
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

    private static final class Card {
        final AuraState state;
        final EffectContext[] ctx = new EffectContext[]{new EffectContext()};
        final ParticleSystem particles = new ParticleSystem(192);
        final Camera cam = new Camera();

        Card() {
            this.state = new AuraState(null, ClientClock.nanos() - 2000000000L);
            this.state.aimed = true;
            this.state.fade = 1.0f;
            this.state.alpha = 1.0f;
        }
    }
}


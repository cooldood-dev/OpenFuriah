/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbientEnv;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.ambience.AmbientStyleBase;
import com.furiah.visuals.module.ambience.Wind;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.GlTarget;
import com.furiah.visuals.render.PreviewBackdrop;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.ViewFrustum;
import com.furiah.visuals.setting.Setting;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class AmbiencePreviews {
    private static final int COLS = 4;
    private static final int ROWS = 4;
    private static final int CELLS = 16;
    private static final long FRAME = 33000000L;
    private static final double GROUND = 64.0;
    private static final double EYE = 65.62;
    private static final double CAM_X = 0.5;
    private static final double CAM_Z = 0.5;
    private static final float PITCH = 12.0f;
    private static final float FOV = 48.0f;
    private static final float CARD_RADIUS = 11.0f;
    private static final float BIG_RADIUS = 16.0f;
    private static final int CARD_CAP = 260;
    private static final int BIG_CAP = 1400;
    private static final float CARD_DENSITY = 2.8f;
    private static final float BIG_DENSITY = 3.2f;
    private static final int WARM_TICKS = 70;
    private static final int DAY_TOP = -13873268;
    private static final int DAY_HORIZON = -6440486;
    private static final int DAY_GROUND = -12820940;
    private static final int DAY_FAR = -7428724;
    private final AmbienceModule module;
    private final Wind wind = new Wind();
    private final AmbientEnv cardEnv = AmbiencePreviews.previewEnv(11.0f, 260);
    private final AmbientEnv bigEnv = AmbiencePreviews.previewEnv(16.0f, 1400);
    private final Scene[] cards = new Scene[AmbientStyle.values().length];
    private Scene big;
    private final int[] versions = new int[AmbientStyle.values().length];
    private long lastNanos;
    private float tickAccum;
    private float frameDt;
    private double time;
    private final GlSave save = new GlSave();
    private final Camera camera = new Camera();
    private final ViewFrustum frustum = new ViewFrustum();
    private GlTarget atlas;
    private GlTarget bigTarget;
    private int cellW;
    private int cellH;
    private final AmbientStyle[] cellOwner = new AmbientStyle[16];
    private final boolean[] cellTaken = new boolean[16];
    private final boolean[] fresh = new boolean[16];
    private long cardsDrawn;
    private long bigDrawn;
    private boolean failed;
    private float drawMillis;
    private long draws;
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer((int)16);
    private static final float EDGE_Y = AmbiencePreviews.edgeY();

    AmbiencePreviews(AmbienceModule module) {
        this.module = module;
    }

    private static AmbientEnv previewEnv(float radius, int cap) {
        AmbientEnv env = new AmbientEnv();
        env.preview = true;
        env.flatGround = 64.0;
        env.radius = radius;
        env.previewCap = cap;
        env.previewFar = 64.0f;
        env.camX = 0.5;
        env.camY = 65.62;
        env.camZ = 0.5;
        env.outdoorsOnly = true;
        env.dayCycle = true;
        env.globalAlpha = 1.0f;
        env.fogStart = 1.0E9f;
        env.fogEnd = 2.0E9f;
        return env;
    }

    void settingsChanged(AmbientStyle type) {
        int n = type.ordinal();
        this.versions[n] = this.versions[n] + 1;
    }

    void gust() {
        this.wind.gustNow(this.module.gustStrength.getFloat() / 100.0f);
    }

    boolean nightOnCard(AmbientStyle type) {
        return this.module.style((AmbientStyle)type).time.get() == AmbientStyleBase.TimeRule.NIGHT;
    }

    private int advance(long now) {
        float dt = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastNanos) / 1.0E9f);
        this.lastNanos = now;
        this.frameDt = dt;
        this.time += (double)dt;
        this.tickAccum += dt * 20.0f;
        int n = (int)this.tickAccum;
        this.tickAccum -= (float)n;
        return Math.min(3, n);
    }

    private void tickWind() {
        this.wind.tick(0.05f, this.module.windMode.get() == AmbienceModule.WindMode.FIXED ? this.module.windDirection.getFloat() : Float.NaN, this.module.windStrength.getFloat() / 100.0f, this.module.gustFrequency.getFloat() / 100.0f, this.module.gustStrength.getFloat() / 100.0f, this.module.turbulence.getFloat() / 100.0f);
    }

    private void sync(Scene sc) {
        int v = this.versions[sc.type.ordinal()];
        if (sc.version == v) {
            return;
        }
        sc.version = v;
        AmbientStyleBase real = this.module.style(sc.type);
        List<Setting> from = real.getSettings();
        List<Setting> to = sc.twin.getSettings();
        for (int i = 0; i < from.size() && i < to.size(); ++i) {
            Setting a = from.get(i);
            Setting b = to.get(i);
            if (!a.isSaved() || !a.getId().equals(b.getId())) continue;
            b.fromJson(a.toJson());
        }
        sc.twin.on.fromJson(real.on.toJson());
    }

    private static void light(Scene sc) {
        sc.env.daylight = sc.night ? 0.0f : 1.0f;
        sc.env.light = sc.night ? 0.36f : 1.0f;
    }

    private void tickScene(Scene sc, boolean reseed, boolean refill) {
        AmbiencePreviews.light(sc);
        sc.twin.tick(sc.env, sc.env == this.cardEnv ? 2.8f : 3.2f, reseed, refill);
    }

    private void warm(Scene sc) {
        if (sc.warmed) {
            return;
        }
        sc.warmed = true;
        this.sync(sc);
        for (int i = 0; i < 70; ++i) {
            ++sc.env.tickCount;
            this.tickScene(sc, i == 0, true);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int drawCards(List<AmbientStyle> shown, int w, int h, int[] cells) {
        int i;
        int k;
        AmbientStyle t;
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
        int n = Math.min(shown.size(), 16);
        for (i2 = 0; i2 < n; ++i2) {
            t = shown.get(i2);
            for (k = 0; k < 16; ++k) {
                if (this.cellTaken[k] || this.cellOwner[k] != t) continue;
                cells[t.ordinal()] = k;
                this.cellTaken[k] = true;
                break;
            }
            this.fresh[i2] = cells[t.ordinal()] < 0;
        }
        block8: for (i2 = 0; i2 < n; ++i2) {
            t = shown.get(i2);
            if (cells[t.ordinal()] >= 0) continue;
            for (k = 0; k < 16; ++k) {
                if (this.cellTaken[k]) continue;
                cells[t.ordinal()] = k;
                this.cellTaken[k] = true;
                continue block8;
            }
        }
        long now = ClientClock.nanos();
        boolean due = now - this.cardsDrawn >= 33000000L;
        boolean anyFresh = false;
        for (i = 0; i < n; ++i) {
            anyFresh |= this.fresh[i];
        }
        if (!due && !anyFresh && this.atlas != null) {
            return this.atlas.texture;
        }
        for (i = 0; i < n; ++i) {
            AmbientStyle t2 = shown.get(i);
            Scene sc = this.cards[t2.ordinal()];
            if (sc == null) {
                Scene scene = new Scene(t2, this.cardEnv);
                this.cards[t2.ordinal()] = scene;
                sc = scene;
            }
            sc.dark = true;
            sc.night = this.nightOnCard(t2);
            this.sync(sc);
            this.warm(sc);
        }
        if (due) {
            int ticks = this.advance(now);
            for (int k2 = 0; k2 < ticks; ++k2) {
                this.tickWind();
                ++this.cardEnv.tickCount;
                for (int i3 = 0; i3 < n; ++i3) {
                    this.tickScene(this.cards[shown.get(i3).ordinal()], false, false);
                }
            }
            this.cardsDrawn = now;
        }
        long start = System.nanoTime();
        if (!this.begin()) {
            return -1;
        }
        try {
            if (this.atlas == null) {
                this.atlas = GlTarget.create(w * 4, h * 4, 32856, 6408, true, false);
                if (this.atlas == null) {
                    this.fail(null);
                    int i3 = -1;
                    return i3;
                }
            }
            this.atlas.bind();
            boolean captured = false;
            for (int i4 = 0; i4 < n; ++i4) {
                AmbientStyle t3 = shown.get(i4);
                int cell = cells[t3.ordinal()];
                if (cell < 0 || !due && !this.fresh[i4]) continue;
                captured = this.render(this.cards[t3.ordinal()], cell % 4 * w, cell / 4 * h, w, h, captured);
                this.cellOwner[cell] = t3;
            }
            int n2 = this.atlas.texture;
            return n2;
        }
        catch (LinkageError | RuntimeException e) {
            this.fail(e);
            int n3 = -1;
            return n3;
        }
        finally {
            this.end();
            this.timed(start);
        }
    }

    private void timed(long start) {
        float ms = (float)(System.nanoTime() - start) / 1000000.0f;
        this.drawMillis = this.drawMillis == 0.0f ? ms : this.drawMillis + (ms - this.drawMillis) * 0.1f;
        ++this.draws;
    }

    float drawMillisForTest() {
        return this.drawMillis;
    }

    long drawsForTest() {
        return this.draws;
    }

    float[] cellUv(int cell, float[] out) {
        float aw = this.cellW * 4;
        float ah = this.cellH * 4;
        int cx = cell % 4 * this.cellW;
        int cy = cell / 4 * this.cellH;
        out[0] = (float)cx / aw;
        out[2] = (float)(cx + this.cellW) / aw;
        out[1] = (float)(cy + this.cellH) / ah;
        out[3] = (float)cy / ah;
        return out;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int drawBig(AmbientStyle type, int w, int h, boolean day) {
        long now;
        boolean due;
        if (this.failed) {
            return -1;
        }
        w = Math.max(16, Math.min(2048, w));
        h = Math.max(16, Math.min(2048, h));
        boolean fresh = false;
        if (this.big == null || this.big.type != type) {
            this.big = new Scene(type, this.bigEnv);
            fresh = true;
        }
        this.big.dark = !day;
        this.big.night = !day && this.nightOnCard(type);
        this.sync(this.big);
        this.warm(this.big);
        if (this.bigTarget != null && (this.bigTarget.width != w || this.bigTarget.height != h)) {
            GlTarget.delete(this.bigTarget);
            this.bigTarget = null;
        }
        boolean bl = due = (now = ClientClock.nanos()) - this.bigDrawn >= 33000000L;
        if (!due && !fresh && this.bigTarget != null) {
            return this.bigTarget.texture;
        }
        if (due) {
            int ticks = this.advance(now);
            for (int k = 0; k < ticks; ++k) {
                this.tickWind();
                ++this.bigEnv.tickCount;
                this.tickScene(this.big, false, false);
            }
            this.bigDrawn = now;
        }
        long start = System.nanoTime();
        if (!this.begin()) {
            return -1;
        }
        try {
            if (this.bigTarget == null) {
                this.bigTarget = GlTarget.create(w, h, 32856, 6408, true, false);
                if (this.bigTarget == null) {
                    this.fail(null);
                    int n = -1;
                    return n;
                }
            }
            this.bigTarget.bind();
            this.render(this.big, 0, 0, w, h, false);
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
            this.timed(start);
        }
    }

    int bigCountForTest() {
        return this.big == null ? 0 : this.big.twin.count();
    }

    float bigPresenceForTest() {
        return this.big == null ? 0.0f : this.big.twin.presence;
    }

    int cardCountForTest(AmbientStyle type) {
        Scene sc = this.cards[type.ordinal()];
        return sc == null ? 0 : sc.twin.count();
    }

    String twinSettingForTest(AmbientStyle type, boolean bigOne, String id) {
        Scene sc;
        Scene scene = bigOne ? (this.big != null && this.big.type == type ? this.big : null) : (sc = this.cards[type.ordinal()]);
        if (sc == null) {
            return null;
        }
        for (Setting s : sc.twin.getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s.toJson().toString();
        }
        return null;
    }

    float windSpeedForTest() {
        return this.wind.speed;
    }

    private boolean begin() {
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        this.save.save();
        GL20.glUseProgram((int)0);
        GL11.glDisable((int)3089);
        Textures.ensureAmbienceLoaded();
        return true;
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
            FuriahsVisuals.LOG.warn("Ambience's previews are off: they could not be drawn", e);
        } else {
            FuriahsVisuals.LOG.warn("Ambience's previews are off: no offscreen target could be made here");
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean render(Scene sc, int vx, int vy, int vw, int vh, boolean captured) {
        GlStateManager.func_179083_b((int)vx, (int)vy, (int)vw, (int)vh);
        AmbiencePreviews.backdrop(sc.dark);
        AmbiencePreviews.lens(vw, vh);
        AmbiencePreviews.ground(sc.dark);
        if (sc.dark) {
            AmbiencePreviews.groundEdge(vh);
            AmbiencePreviews.lens(vw, vh);
        }
        if (!captured) {
            this.camera.captureModelView();
            this.frustum.capture();
        }
        AmbientEnv env = sc.env;
        AmbiencePreviews.light(sc);
        env.cam = this.camera;
        env.frustum = this.frustum;
        env.partialTicks = this.tickAccum;
        env.eyeX = 0.5;
        env.viewX = 0.5;
        env.eyeY = 65.62;
        env.viewY = 65.62;
        env.eyeZ = 0.5;
        env.viewZ = 0.5;
        env.frameDt = this.frameDt;
        env.time = this.time;
        env.skyPass = true;
        env.fogColor = sc.dark ? -15723493 : -6440486;
        RenderState.begin();
        try {
            Vfx.setCamera(this.camera);
            AmbientStyleBase s = sc.twin;
            if (!s.spec.volume) {
                if (s.presence > 0.0f) {
                    s.drawSky(env);
                }
            } else if (s.count() > 0) {
                s.draw(env);
            }
            Vfx.flush();
        }
        finally {
            RenderState.end();
        }
        return true;
    }

    private static void lens(int vw, int vh) {
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        AmbiencePreviews.perspective(48.0f, (float)vw / (float)vh, 0.05f, 400.0f);
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179114_b((float)-12.0f, (float)1.0f, (float)0.0f, (float)0.0f);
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

    private static void backdrop(boolean dark) {
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179097_i();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179090_x();
        GlStateManager.func_179129_p();
        GlStateManager.func_179118_c();
        GlStateManager.func_179140_f();
        GlStateManager.func_179106_n();
        GlStateManager.func_179103_j((int)7425);
        GlStateManager.func_179084_k();
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        if (dark) {
            int n = 8;
            int row = n + 1;
            int[] c = PreviewBackdrop.corners(false);
            for (int j = 0; j < n; ++j) {
                float y0 = -1.0f + 2.0f * (float)j / (float)n;
                float y1 = -1.0f + 2.0f * (float)(j + 1) / (float)n;
                for (int i = 0; i < n; ++i) {
                    float x0 = -1.0f + 2.0f * (float)i / (float)n;
                    float x1 = -1.0f + 2.0f * (float)(i + 1) / (float)n;
                    AmbiencePreviews.color(wr.func_181662_b((double)x0, (double)y0, 0.0), c[j * row + i]);
                    AmbiencePreviews.color(wr.func_181662_b((double)x1, (double)y0, 0.0), c[j * row + i + 1]);
                    AmbiencePreviews.color(wr.func_181662_b((double)x1, (double)y1, 0.0), c[(j + 1) * row + i + 1]);
                    AmbiencePreviews.color(wr.func_181662_b((double)x0, (double)y1, 0.0), c[(j + 1) * row + i]);
                }
            }
        } else {
            float hy = (float)(-Math.tan(Math.toRadians(12.0)) / Math.tan(Math.toRadians(24.0)));
            AmbiencePreviews.color(wr.func_181662_b(-1.0, (double)hy, 0.0), -6440486);
            AmbiencePreviews.color(wr.func_181662_b(1.0, (double)hy, 0.0), -6440486);
            AmbiencePreviews.color(wr.func_181662_b(1.0, 1.0, 0.0), -13873268);
            AmbiencePreviews.color(wr.func_181662_b(-1.0, 1.0, 0.0), -13873268);
            AmbiencePreviews.color(wr.func_181662_b(-1.0, -1.0, 0.0), -6440486);
            AmbiencePreviews.color(wr.func_181662_b(1.0, -1.0, 0.0), -6440486);
            AmbiencePreviews.color(wr.func_181662_b(1.0, (double)hy, 0.0), -6440486);
            AmbiencePreviews.color(wr.func_181662_b(-1.0, (double)hy, 0.0), -6440486);
        }
        t.func_78381_a();
        GlStateManager.func_179098_w();
    }

    private static void ground(boolean dark) {
        int mid;
        int far;
        int near;
        if (dark) {
            near = ColorUtil.shade(-15065305, 0.85f);
            far = -15065305;
            mid = -15065305;
        } else {
            near = -12820940;
            far = -7428724;
            mid = ColorUtil.lerp(near, far, 0.35f);
        }
        float y = -1.62f;
        GlStateManager.func_179090_x();
        GlStateManager.func_179084_k();
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        AmbiencePreviews.color(wr.func_181662_b(-400.0, (double)y, 2.0), near);
        AmbiencePreviews.color(wr.func_181662_b(400.0, (double)y, 2.0), near);
        AmbiencePreviews.color(wr.func_181662_b(400.0, (double)y, -30.0), mid);
        AmbiencePreviews.color(wr.func_181662_b(-400.0, (double)y, -30.0), mid);
        AmbiencePreviews.color(wr.func_181662_b(-400.0, (double)y, -30.0), mid);
        AmbiencePreviews.color(wr.func_181662_b(400.0, (double)y, -30.0), mid);
        AmbiencePreviews.color(wr.func_181662_b(400.0, (double)y, -390.0), far);
        AmbiencePreviews.color(wr.func_181662_b(-400.0, (double)y, -390.0), far);
        t.func_78381_a();
        GlStateManager.func_179098_w();
    }

    private static float edgeY() {
        double p = Math.toRadians(12.0);
        double y = -1.6200000000000045;
        double z = -390.0;
        double ry = y * Math.cos(p) + z * Math.sin(p);
        double rz = -y * Math.sin(p) + z * Math.cos(p);
        return (float)(ry / -rz / Math.tan(Math.toRadians(24.0)));
    }

    private static void groundEdge(int vh) {
        float px = 2.0f / (float)vh;
        float top = EDGE_Y;
        float line = top - px;
        float bottom = top - 3.0f * px;
        int edge = PreviewBackdrop.groundEdge();
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179090_x();
        GlStateManager.func_179084_k();
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        AmbiencePreviews.color(wr.func_181662_b(-1.0, (double)line, 0.0), edge);
        AmbiencePreviews.color(wr.func_181662_b(1.0, (double)line, 0.0), edge);
        AmbiencePreviews.color(wr.func_181662_b(1.0, (double)top, 0.0), edge);
        AmbiencePreviews.color(wr.func_181662_b(-1.0, (double)top, 0.0), edge);
        AmbiencePreviews.color(wr.func_181662_b(-1.0, (double)bottom, 0.0), -15065305);
        AmbiencePreviews.color(wr.func_181662_b(1.0, (double)bottom, 0.0), -15065305);
        AmbiencePreviews.color(wr.func_181662_b(1.0, (double)line, 0.0), edge);
        AmbiencePreviews.color(wr.func_181662_b(-1.0, (double)line, 0.0), edge);
        t.func_78381_a();
        GlStateManager.func_179098_w();
    }

    private static void color(WorldRenderer wr, int argb) {
        wr.func_181669_b(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24 & 0xFF).func_181675_d();
    }

    private final class Scene {
        final AmbientStyle type;
        final AmbientStyleBase twin;
        final AmbientEnv env;
        int version = -1;
        boolean dark = true;
        boolean night;
        boolean warmed;

        Scene(AmbientStyle type, AmbientEnv env) {
            this.type = type;
            this.env = env;
            this.twin = type.create(AmbiencePreviews.this.module);
            this.twin.getSettings();
        }
    }
}


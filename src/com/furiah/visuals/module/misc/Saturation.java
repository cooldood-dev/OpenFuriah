/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.misc;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.gui.GuiColors;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.misc.SaturationShader;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.GlTarget;
import com.furiah.visuals.render.GpuTimer;
import com.furiah.visuals.render.post.PostChain;
import com.furiah.visuals.render.post.PostFrame;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

final class Saturation
implements PostChain.Pass {
    static final int PREVIEW_W = 480;
    private static final long CAPTURE_MS = 100L;
    private final MiscModule misc;
    private float sat = 1.0f;
    private float con = 1.0f;
    private float vib = 0.0f;
    private float amount;
    private long updatedFrame = -1L;
    private long lastUpdateNanos;
    private int dimension = Integer.MIN_VALUE;
    private long dimensionBlendUntilMs;
    private boolean active;
    private PostChain.Point point = PostChain.Point.BEFORE_HUD;
    private GlTarget before;
    private GlTarget after;
    private long previewWantedUntil;
    private long lastCaptureMs;
    private boolean captureDue;
    private boolean captured;
    private int captures;
    private String failure;
    static boolean timingForTest;
    static PostChain.Point pointForTest;
    private final GpuTimer copyTimer = new GpuTimer();
    private final GpuTimer gradeTimer = new GpuTimer();

    Saturation(MiscModule misc) {
        this.misc = misc;
    }

    @Override
    public String name() {
        return "saturation";
    }

    static boolean allowedHere(Minecraft mc) {
        return !mc.field_71474_y.field_74337_g && OpenGlHelper.field_148824_g && !GuiColors.isOpen();
    }

    private void update() {
        long frame = GameClock.frame();
        if (frame == this.updatedFrame) {
            return;
        }
        this.updatedFrame = frame;
        Minecraft mc = Minecraft.func_71410_x();
        long now = ClientClock.nanos();
        float clientDt = this.lastUpdateNanos == 0L ? 0.0f : Math.min(0.5f, (float)(now - this.lastUpdateNanos) / 1.0E9f);
        this.lastUpdateNanos = now;
        float dt = GameClock.paused() ? clientDt : GameClock.dt();
        long nowMs = ClientClock.millis();
        int dim = this.misc.dimensionIndex(mc);
        if (dim != this.dimension) {
            if (this.dimension != Integer.MIN_VALUE) {
                this.dimensionBlendUntilMs = nowMs + 1200L;
            }
            this.dimension = dim;
        }
        this.misc.followDimension(mc, dim);
        boolean on = this.misc.isEnabled() && this.misc.satOn.get() && Saturation.allowedHere(mc);
        float[] target = this.misc.satValues(dim);
        float tau = nowMs < this.dimensionBlendUntilMs ? 0.33333334f : this.misc.satTransition.getFloat() / 3.0f;
        float k = tau <= 1.0E-4f ? 1.0f : 1.0f - (float)Math.exp(-dt / tau);
        this.sat += (target[0] - this.sat) * k;
        this.con += (target[1] - this.con) * k;
        this.vib += (target[2] - this.vib) * k;
        this.amount += ((on ? 1.0f : 0.0f) - this.amount) * k;
        if (Math.abs(target[0] - this.sat) < 5.0E-4f) {
            this.sat = target[0];
        }
        if (Math.abs(target[1] - this.con) < 5.0E-4f) {
            this.con = target[1];
        }
        if (Math.abs(target[2] - this.vib) < 5.0E-4f) {
            this.vib = target[2];
        }
        float f = on ? 1.0f : 0.0f;
        if (Math.abs(f - this.amount) < 0.001f) {
            this.amount = on ? 1.0f : 0.0f;
        }
        boolean neutral = this.sat == 1.0f && this.con == 1.0f && this.vib == 0.0f;
        this.active = this.amount > 0.0f && !neutral && Saturation.allowedHere(mc) && this.failure == null;
        boolean hud = this.misc.satApplyTo.get() == MiscModule.ApplyTo.WORLD_AND_HUD;
        boolean hudDrawn = !mc.field_71474_y.field_74319_N || mc.field_71462_r != null;
        PostChain.Point point = this.point = hud && hudDrawn ? PostChain.Point.AFTER_HUD : PostChain.Point.BEFORE_HUD;
        if (pointForTest != null) {
            this.point = pointForTest;
        }
        this.captureDue = nowMs < this.previewWantedUntil && nowMs - this.lastCaptureMs >= 100L && Saturation.allowedHere(mc);
    }

    @Override
    public boolean wants(PostChain.Point at) {
        this.update();
        return this.active && at == this.point || this.captureDue && at == PostChain.Point.BEFORE_HUD;
    }

    @Override
    public void run(PostChain.Point at, PostFrame frame) {
        if (this.captureDue && at == PostChain.Point.BEFORE_HUD) {
            this.capture(frame);
        }
        if (this.active && at == this.point) {
            if (timingForTest) {
                GL11.glFinish();
                this.copyTimer.begin();
            }
            int source = frame.color();
            if (timingForTest) {
                this.copyTimer.end();
                this.gradeTimer.begin();
            }
            frame.bindTarget();
            SaturationShader.grade(source, frame.width(), frame.height(), this.sat, this.con, this.vib, this.amount, true);
            if (timingForTest) {
                this.gradeTimer.end();
            }
        }
    }

    String timesForTest() {
        return String.format(Locale.ROOT, "copy %.3f ms, grade %.3f ms", Float.valueOf(this.copyTimer.millis()), Float.valueOf(this.gradeTimer.millis()));
    }

    void resetTimesForTest() {
        this.copyTimer.reset();
        this.gradeTimer.reset();
    }

    private void capture(PostFrame frame) {
        int w = 480;
        int h = Math.max(1, Math.round((float)(480 * frame.height()) / (float)Math.max(1, frame.width())));
        if (this.before == null || this.before.width != w || this.before.height != h) {
            GlTarget.delete(this.before);
            this.before = GlTarget.create(w, h, 32856, 6408, true, false);
            if (this.before == null) {
                throw new IllegalStateException("the preview's framebuffer is incomplete");
            }
        }
        int source = frame.color();
        this.before.bind();
        SaturationShader.downscale(source, frame.width(), frame.height(), w, h);
        frame.bindTarget();
        this.captureDue = false;
        this.captured = true;
        ++this.captures;
        this.lastCaptureMs = ClientClock.millis();
    }

    void previewShown() {
        this.previewWantedUntil = ClientClock.millis() + 300L;
    }

    int beforeTexture() {
        return this.captured && this.before != null ? this.before.texture : 0;
    }

    int beforeWidth() {
        return this.before == null ? 480 : this.before.width;
    }

    int beforeHeight() {
        return this.before == null ? 270 : this.before.height;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int renderAfter(int source, int w, int h, float saturation, float contrast, float vibrance) {
        if (source <= 0 || this.failure != null) {
            return 0;
        }
        GlSave save = new GlSave().save();
        try {
            if (this.after == null || this.after.width != w || this.after.height != h) {
                GlTarget.delete(this.after);
                this.after = GlTarget.create(w, h, 32856, 6408, true, false);
                if (this.after == null) {
                    int n = 0;
                    return n;
                }
            }
            this.after.bind();
            GlStateManager.func_179084_k();
            GlStateManager.func_179097_i();
            GlStateManager.func_179118_c();
            GlStateManager.func_179129_p();
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
            SaturationShader.grade(source, w, h, saturation, contrast, vibrance, 1.0f, false);
            int n = this.after.texture;
            return n;
        }
        catch (LinkageError | RuntimeException e) {
            this.failed(e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage()));
            int n = 0;
            return n;
        }
        finally {
            save.restore();
        }
    }

    @Override
    public void failed(String why) {
        this.failure = why;
    }

    String failure() {
        return this.failure;
    }

    @Override
    public void release() {
        GlTarget.delete(this.before);
        GlTarget.delete(this.after);
        this.before = null;
        this.after = null;
        this.captured = false;
    }

    String stateForTest() {
        Object[] objectArray = new Object[7];
        objectArray[0] = this.active ? (this.point == PostChain.Point.AFTER_HUD ? "grades after the HUD" : "grades before the HUD") : "off";
        objectArray[1] = Float.valueOf(this.sat);
        objectArray[2] = Float.valueOf(this.con);
        objectArray[3] = Float.valueOf(this.vib);
        objectArray[4] = Float.valueOf(this.amount);
        objectArray[5] = this.captures;
        objectArray[6] = this.failure == null ? "" : ", failed: " + this.failure;
        return String.format(Locale.ROOT, "%s: saturation %.2f contrast %.2f vibrance %.2f, amount %.2f, %d pictures%s", objectArray);
    }

    float[] blendedForTest() {
        return new float[]{this.sat, this.con, this.vib, this.amount};
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.entity.Entity
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.motionblur;

import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.module.motionblur.BlurStyle;
import com.furiah.visuals.module.motionblur.CameraBlur;
import com.furiah.visuals.module.motionblur.MotionBlurModule;
import com.furiah.visuals.module.motionblur.TrailLayer;
import com.furiah.visuals.render.GpuTimer;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.render.post.PostChain;
import com.furiah.visuals.render.post.PostFrame;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

final class MotionBlurPass
implements PostChain.Pass {
    private static final float TURN_SMOOTH = 0.06f;
    private static final long GAP_NANOS = 250000000L;
    private static final double JUMP = 4.0;
    private final MotionBlurModule module;
    private final TrailLayer trails = new TrailLayer();
    private final CameraBlur camera = new CameraBlur();
    private long decidedFrame = -1L;
    private boolean trailRuns;
    private boolean cameraRuns;
    private PostChain.Point trailPoint = PostChain.Point.BEFORE_HAND;
    private float keep;
    private boolean hold;
    private float cameraScale;
    private Entity lastView;
    private int lastPerspective = -1;
    private double lastX;
    private double lastY;
    private double lastZ;
    private boolean haveOrigin;
    private long lastRunNanos;
    private long lastDecideNanos;
    private long lastDecideGameNanos;
    private long lastRunGameNanos;
    private boolean trailReset = true;
    private boolean cameraReset = true;
    private float lastYaw;
    private float lastPitch;
    private boolean haveAngles;
    private float turnAngle;
    private float turnFactor;
    private float lastDt = 0.016666668f;
    private String failure;
    private float lastKeep;
    private final GpuTimer handTimer = new GpuTimer();
    private final GpuTimer hudTimer = new GpuTimer();
    private float cpuHand;
    private float cpuHud;
    private float frameMs = 16.666666f;
    private long handUsedMs;
    private long hudUsedMs;
    private int lastGlError;
    private int resets;
    private String resetReason = "none";

    MotionBlurPass(MotionBlurModule module) {
        this.module = module;
    }

    @Override
    public String name() {
        return "motion_blur";
    }

    @Override
    public boolean wants(PostChain.Point at) {
        this.decide();
        return this.cameraRuns && at == PostChain.Point.BEFORE_HAND || this.trailRuns && at == this.trailPoint;
    }

    private void decide() {
        float s;
        long frame = GameClock.frame();
        if (frame == this.decidedFrame) {
            return;
        }
        this.decidedFrame = frame;
        this.trailRuns = false;
        this.cameraRuns = false;
        Minecraft mc = Minecraft.func_71410_x();
        Entity view = mc.func_175606_aa();
        long now = System.nanoTime();
        float realDt = this.lastDecideNanos == 0L ? 0.0f : (float)(now - this.lastDecideNanos) / 1.0E9f;
        this.lastDecideNanos = now;
        long game = GameClock.nanos();
        long gameGap = this.lastDecideGameNanos == 0L ? 0L : game - this.lastDecideGameNanos;
        this.lastDecideGameNanos = game;
        if (!this.module.isEnabled() || mc.field_71441_e == null || view == null || !this.allowedHere(mc)) {
            this.trailReset = true;
            this.cameraReset = true;
            this.haveAngles = false;
            return;
        }
        if (gameGap > 250000000L) {
            this.reset("a gap of " + gameGap / 1000000L + " ms");
        }
        float pt = GameClock.partialTicks();
        double x = view.field_70142_S + (view.field_70165_t - view.field_70142_S) * (double)pt;
        double y = view.field_70137_T + (view.field_70163_u - view.field_70137_T) * (double)pt;
        double z = view.field_70136_U + (view.field_70161_v - view.field_70136_U) * (double)pt;
        int perspective = mc.field_71474_y.field_74320_O;
        if (view != this.lastView || perspective != this.lastPerspective) {
            this.reset(view != this.lastView ? "another camera entity" : "the F5 view changed");
            this.haveAngles = false;
        } else if (this.haveOrigin && (x - this.lastX) * (x - this.lastX) + (y - this.lastY) * (y - this.lastY) + (z - this.lastZ) * (z - this.lastZ) > 16.0) {
            this.reset("the camera jumped");
        }
        this.lastView = view;
        this.lastPerspective = perspective;
        this.lastX = x;
        this.lastY = y;
        this.lastZ = z;
        this.haveOrigin = true;
        float dt = GameClock.dt();
        boolean paused = GameClock.paused();
        if (dt > 0.0f) {
            this.lastDt = dt;
        }
        if (realDt > 0.0f && realDt < 1.0f) {
            this.frameMs += (realDt * 1000.0f - this.frameMs) * 0.05f;
        }
        float step = paused || dt <= 0.0f ? this.lastDt : dt;
        float turn = this.turnFactor(view, pt, dt, paused);
        BlurStyle style = this.module.style.get();
        boolean independent = this.module.fpsIndependent.get();
        if (style.camera()) {
            s = this.module.cameraStrength() / 100.0f;
            boolean skip = this.cameraReset;
            this.cameraReset = false;
            float movement = view.field_70154_o != null ? 0.0f : this.module.movement();
            boolean motion = this.camera.prepare(x, y, z, GameClock.seconds(), movement, skip, independent ? 0.01 : 0.0);
            if (s > 0.0f && motion) {
                this.cameraScale = independent ? s * (1.0f / this.module.referenceHz()) / MotionBlurPass.clamp(this.camera.span(), 5.0E-4f, 0.1f) : s;
                this.cameraRuns = true;
            }
        } else {
            this.camera.reset();
        }
        s = this.module.trailStrength() / 100.0f;
        if (style.trails() && s > 0.0f) {
            float k;
            float tau = 0.3f * s * s * 60.0f / this.module.referenceHz();
            float f = k = independent ? (float)Math.exp(-MotionBlurPass.clamp(step, 5.0E-4f, 0.1f) / tau) : (float)Math.exp(-0.016666668f / tau);
            if (this.module.onlyTurning.get()) {
                k *= turn;
            }
            this.keep = k;
            this.lastKeep = k;
            if (k >= 0.004f) {
                this.hold = independent && !paused && dt <= 0.0f;
                this.trailPoint = this.module.blurHand.get() ? PostChain.Point.BEFORE_HUD : PostChain.Point.BEFORE_HAND;
                this.trailRuns = true;
            } else {
                this.trailReset = true;
            }
        } else {
            this.trailReset = true;
        }
    }

    private boolean allowedHere(Minecraft mc) {
        boolean third;
        if (mc.field_71474_y.field_74337_g || OptiFineCompat.shadersActive() || PostChain.broken(this)) {
            return false;
        }
        boolean bl = third = mc.field_71474_y.field_74320_O != 0;
        if (third ? !this.module.thirdPerson.get() : !this.module.firstPerson.get()) {
            return false;
        }
        GuiScreen screen = mc.field_71462_r;
        return screen == null || screen instanceof FuriahScreen || this.module.inMenus.get();
    }

    private float turnFactor(Entity view, float pt, float dt, boolean paused) {
        float yaw = view.field_70126_B + (view.field_70177_z - view.field_70126_B) * pt;
        float pitch = view.field_70127_C + (view.field_70125_A - view.field_70127_C) * pt;
        if (this.haveAngles) {
            float dy = MotionBlurPass.wrap(yaw - this.lastYaw);
            float dp = pitch - this.lastPitch;
            this.turnAngle += (float)Math.sqrt(dy * dy + dp * dp);
        } else {
            this.turnAngle = 0.0f;
        }
        this.lastYaw = yaw;
        this.lastPitch = pitch;
        this.haveAngles = true;
        if (dt > 0.0f && !paused) {
            float speed = this.turnAngle / dt;
            this.turnAngle = 0.0f;
            float target = MotionBlurPass.clamp(speed / this.module.turnSpeed.getFloat(), 0.0f, 1.0f);
            this.turnFactor += (target - this.turnFactor) * (1.0f - (float)Math.exp(-dt / 0.06f));
        }
        return this.turnFactor;
    }

    @Override
    public void run(PostChain.Point at, PostFrame frame) {
        boolean debug = this.module.debug.get();
        if (!debug) {
            this.draw(at, frame);
            return;
        }
        boolean hand = at == PostChain.Point.BEFORE_HAND;
        GpuTimer timer = hand ? this.handTimer : this.hudTimer;
        long start = System.nanoTime();
        timer.begin();
        this.draw(at, frame);
        timer.end();
        float ms = (float)(System.nanoTime() - start) / 1000000.0f;
        if (hand) {
            this.cpuHand += (ms - this.cpuHand) * 0.1f;
            this.handUsedMs = System.currentTimeMillis();
        } else {
            this.cpuHud += (ms - this.cpuHud) * 0.1f;
            this.hudUsedMs = System.currentTimeMillis();
        }
        int error = GL11.glGetError();
        if (error != 0) {
            this.lastGlError = error;
        }
    }

    String debugLine() {
        boolean hudNow;
        long now;
        boolean handNow;
        float gpu;
        String hand;
        Minecraft mc = Minecraft.func_71410_x();
        BlurStyle style = this.module.style.get();
        StringBuilder sb = new StringBuilder("Motion Blur \u00b7 ").append(style.displayName()).append(" \u00b7 ").append(Minecraft.func_175610_ah()).append(" FPS \u00b7 ").append(String.format(Locale.ROOT, "%.2f ms", Float.valueOf(this.frameMs)));
        if (style.trails()) {
            Object[] objectArray = new Object[2];
            objectArray[0] = Float.valueOf(this.lastKeep);
            objectArray[1] = this.trails.allocated() ? (this.trails.high() ? "16-bit" : "8-bit") : "no history";
            sb.append(String.format(Locale.ROOT, " \u00b7 keep %.2f \u00b7 %s", objectArray));
        }
        String string = hand = PostChain.handHooked() ? "hand hook" : "hand event";
        if (this.cameraRuns || this.trailRuns) {
            sb.append(" \u00b7 ");
            if (this.cameraRuns) {
                sb.append("camera ").append(hand);
            }
            if (this.trailRuns) {
                sb.append(this.cameraRuns ? ", trails " : "trails ").append(this.trailPoint == PostChain.Point.BEFORE_HUD ? (PostChain.hudHooked() ? "HUD hook" : "HUD event") : hand);
            }
        } else {
            sb.append(" \u00b7 idle");
        }
        if ((gpu = ((handNow = (now = System.currentTimeMillis()) - this.handUsedMs < 500L) ? this.handTimer.millis() : 0.0f) + ((hudNow = now - this.hudUsedMs < 500L) ? this.hudTimer.millis() : 0.0f)) > 0.0f) {
            sb.append(String.format(Locale.ROOT, " \u00b7 %.3f ms GPU", Float.valueOf(gpu)));
        } else {
            sb.append(String.format(Locale.ROOT, " \u00b7 %.3f ms CPU", Float.valueOf((handNow ? this.cpuHand : 0.0f) + (hudNow ? this.cpuHud : 0.0f))));
        }
        if (this.lastGlError != 0) {
            sb.append(" \u00b7 GL error ").append(this.lastGlError);
        }
        if (this.failure != null) {
            sb.append(" \u00b7 off: ").append(this.failure);
        }
        return sb.toString();
    }

    private void draw(PostChain.Point at, PostFrame frame) {
        if (this.cameraRuns && at == PostChain.Point.BEFORE_HAND) {
            this.camera.run(frame, this.cameraScale, this.module.maxLength(), this.module.quality(), this.module.naturalLight.get());
            frame.frameWritten();
        }
        if (this.trailRuns && at == this.trailPoint) {
            long game = GameClock.nanos();
            if (this.lastRunGameNanos != 0L && game - this.lastRunGameNanos > 250000000L) {
                this.reset("a gap of " + (game - this.lastRunGameNanos) / 1000000L + " ms without trails");
            }
            this.lastRunGameNanos = game;
            this.lastRunNanos = System.nanoTime();
            if (this.trailReset) {
                this.trailReset = false;
                ++this.resets;
                this.trails.reset();
            }
            this.trails.run(frame, this.keep, this.module.trailLook.get() == MotionBlurModule.TrailLook.PHOSPHOR, this.module.naturalLight.get(), this.module.precision.get() != MotionBlurModule.Precision.STANDARD, this.hold);
        }
    }

    void reset() {
        this.reset("asked");
    }

    private void reset(String why) {
        this.trailReset = true;
        this.cameraReset = true;
        this.resetReason = why;
    }

    String resetsForTest() {
        return this.resets + " resets, last: " + this.resetReason;
    }

    @Override
    public void failed(String why) {
        this.failure = why;
    }

    @Override
    public void release() {
        this.trails.release();
        this.trailReset = true;
        this.cameraReset = true;
    }

    void releaseIfIdle() {
        if (this.trails.allocated() && System.nanoTime() - this.lastRunNanos > 3000000000L) {
            this.trails.release();
            this.trailReset = true;
        }
    }

    String failure() {
        return this.failure;
    }

    boolean highRefused() {
        return this.trails.highRefused();
    }

    boolean high() {
        return this.trails.high();
    }

    String stateForTest() {
        String what;
        String string = this.cameraRuns && this.trailRuns ? "camera + trails" : (this.cameraRuns ? "camera" : (what = this.trailRuns ? "trails" : null));
        what = what == null ? "off" : "runs (" + what + ") " + (this.trailRuns && this.trailPoint == PostChain.Point.BEFORE_HUD ? "before the HUD" : "before the hand");
        Object[] objectArray = new Object[7];
        objectArray[0] = Float.valueOf(this.lastKeep);
        objectArray[1] = this.hold;
        objectArray[2] = Float.valueOf(this.turnFactor);
        objectArray[3] = Float.valueOf(this.cameraScale);
        objectArray[4] = Float.valueOf(this.camera.span() * 1000.0f);
        objectArray[5] = this.trails.allocated() ? (this.trails.high() ? "16-bit float" : "8-bit") : "none";
        objectArray[6] = this.failure == null ? "" : ", failed: " + this.failure;
        return what + String.format(Locale.ROOT, ", keep %.3f, hold %s, turn %.2f, camera scale %.2f over %.1f ms, history %s%s", objectArray);
    }

    boolean allocatedForTest() {
        return this.trails.allocated();
    }

    CameraBlur cameraForTest() {
        return this.camera;
    }

    private static float wrap(float degrees) {
        float d = degrees % 360.0f;
        if (d >= 180.0f) {
            d -= 360.0f;
        } else if (d < -180.0f) {
            d += 360.0f;
        }
        return d;
    }

    private static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}


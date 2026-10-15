/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.util.MathHelper
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.WeaponSettings;
import java.util.Random;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MathHelper;

final class Motion {
    final float[] offset = new float[3];
    float pitch;
    float yaw;
    float roll;
    float sprint;
    float sprintHand;
    private final Spring lagYaw = new Spring();
    private final Spring lagPitch = new Spring();
    private final Spring strafe = new Spring();
    private final Spring bounce = new Spring();
    private final Spring crouch = new Spring();
    private final Spring jolt = new Spring();
    private final Spring joltRoll = new Spring();
    private final Spring hitBack = new Spring();
    private final Spring bobAmount = new Spring();
    private final Spring fidget = new Spring();
    private float lastYaw;
    private float lastPitch;
    private boolean started;
    private boolean wasOnGround = true;
    private float lastMotionY;
    private int lastHurt;
    private float idle;
    private float nextFidget = 12.0f;
    private float fidgetTime = -1.0f;
    private float fidgetSign = 1.0f;
    private double time;
    private final Random random = new Random();

    Motion() {
    }

    void hit() {
        this.hitBack.v += 1.6f;
    }

    void attacked() {
        this.sprint = 0.0f;
        this.idle = 0.0f;
    }

    void reset() {
        this.lagYaw.reset();
        this.lagPitch.reset();
        this.strafe.reset();
        this.bounce.reset();
        this.crouch.reset();
        this.jolt.reset();
        this.joltRoll.reset();
        this.hitBack.reset();
        this.bobAmount.reset();
        this.fidget.reset();
        this.started = false;
        this.sprint = 0.0f;
        this.idle = 0.0f;
    }

    void update(EntityPlayerSP p, float pt, float dt, WeaponSettings s, float mass, boolean twoHanded) {
        int hurtTime;
        float motionY;
        float pitchNow;
        dt = Math.max(0.0f, Math.min(0.1f, dt));
        this.time += (double)dt;
        float heavy = (float)Math.sqrt(Math.max(0.2f, mass) / 0.5f);
        float omega = 16.0f / heavy;
        Random rng = p != null ? p.func_70681_au() : this.random;
        float yawNow = p == null ? 0.0f : p.field_70126_B + (p.field_70177_z - p.field_70126_B) * pt;
        float f = pitchNow = p == null ? 0.0f : p.field_70127_C + (p.field_70125_A - p.field_70127_C) * pt;
        if (!this.started) {
            this.lastYaw = yawNow;
            this.lastPitch = pitchNow;
            this.started = true;
        }
        float yawRate = dt > 0.0f ? MathHelper.func_76142_g((float)(yawNow - this.lastYaw)) / dt : 0.0f;
        float pitchRate = dt > 0.0f ? (pitchNow - this.lastPitch) / dt : 0.0f;
        this.lastYaw = yawNow;
        this.lastPitch = pitchNow;
        float sway = s.lookSway.getFloat();
        float maxLag = 5.0f * sway;
        this.lagYaw.step(Motion.clamp(-yawRate * 0.012f * sway * heavy, maxLag), omega, 0.72f, dt);
        this.lagPitch.step(Motion.clamp(-pitchRate * 0.01f * sway * heavy, maxLag * 0.8f), omega, 0.72f, dt);
        float lateral = 0.0f;
        if (p != null) {
            double yawRad = Math.toRadians(p.field_70177_z);
            double rightX = -Math.cos(yawRad);
            double rightZ = -Math.sin(yawRad);
            lateral = (float)(p.field_70159_w * rightX + p.field_70179_y * rightZ);
        }
        this.strafe.step(Motion.clamp(lateral * 38.0f * s.strafeTilt.getFloat(), 7.0f), omega * 0.8f, 0.8f, dt);
        boolean onGround = p == null || p.field_70122_E;
        float f2 = motionY = p == null ? 0.0f : (float)p.field_70181_x;
        if (this.wasOnGround && !onGround && motionY > 0.1f) {
            this.bounce.v -= 0.5f * s.jumpLand.getFloat();
        } else if (!this.wasOnGround && onGround) {
            float fall = Math.min(1.5f, Math.max(0.0f, -this.lastMotionY) * 1.6f);
            this.bounce.v -= (0.35f + fall) * s.jumpLand.getFloat();
        }
        this.wasOnGround = onGround;
        this.lastMotionY = motionY;
        this.bounce.step(0.0f, omega * 0.75f, 0.42f, dt);
        this.crouch.step(p != null && p.func_70093_af() ? s.crouch.getFloat() : 0.0f, omega * 0.7f, 1.0f, dt);
        int n = hurtTime = p == null ? 0 : p.field_70737_aN;
        if (hurtTime > this.lastHurt && hurtTime > 0) {
            float k = s.hurt.getFloat();
            this.jolt.v -= 1.2f * k;
            this.joltRoll.v = this.joltRoll.v + (rng.nextBoolean() ? 1.0f : -1.0f) * 60.0f * k;
        }
        this.lastHurt = hurtTime;
        this.jolt.step(0.0f, omega * 1.2f, 0.5f, dt);
        this.joltRoll.step(0.0f, omega * 1.2f, 0.5f, dt);
        this.hitBack.step(0.0f, omega * 1.3f, 0.55f, dt);
        float want = p != null && p.func_70051_ag() ? 1.0f : 0.0f;
        float rate = dt / 0.2f;
        this.sprintHand = this.sprint = want > this.sprint ? Math.min(want, this.sprint + rate) : Math.max(want, this.sprint - rate * 1.4f);
        float bob = p == null ? 0.0f : p.field_71107_bF + (p.field_71109_bG - p.field_71107_bF) * pt;
        this.bobAmount.step(Math.min(1.2f, bob * 10.0f), 10.0f / heavy, 1.0f, dt);
        float phase = 0.0f;
        if (p != null) {
            float walked = p.field_70140_Q - p.field_70141_P;
            phase = -(p.field_70140_Q + walked * pt) * (float)Math.PI;
        }
        float a = this.bobAmount.x * s.walkBob.getFloat() * (0.8f + 0.2f * heavy);
        boolean still = Math.abs(yawRate) < 2.0f && Math.abs(pitchRate) < 2.0f && bob < 0.005f && (p == null || !p.field_82175_bq);
        float f3 = this.idle = still ? this.idle + dt : 0.0f;
        if (!s.fidgets.get()) {
            this.fidgetTime = -1.0f;
        } else if (this.fidgetTime < 0.0f && this.idle > 10.0f && this.idle > this.nextFidget) {
            this.fidgetTime = 0.0f;
            this.fidgetSign = rng.nextBoolean() ? 1.0f : -1.0f;
            this.nextFidget = this.idle + 6.0f + rng.nextFloat() * 6.0f;
        }
        float fid = 0.0f;
        if (this.fidgetTime >= 0.0f) {
            this.fidgetTime += dt;
            float u = this.fidgetTime / 0.8f;
            if (u >= 1.0f || !still) {
                this.fidgetTime = -1.0f;
            } else {
                fid = (float)Math.sin((double)u * Math.PI) * this.fidgetSign;
            }
        }
        this.fidget.step(fid, 12.0f, 1.0f, dt);
        float br = s.breathing.getFloat();
        double t = this.time * Math.PI * 2.0 / 3.6;
        float sp = s.sprintPose.getFloat() * this.sprint;
        this.offset[0] = (float)(Math.sin(phase) * (double)0.013f * (double)a) - this.lagYaw.x * 0.0035f - this.strafe.x * 0.0022f + (twoHanded ? -0.1f : 0.05f) * sp;
        this.offset[1] = (float)(Math.sin(t) * (double)0.0045f * (double)br) - (float)Math.abs(Math.cos(phase)) * 0.016f * a + this.bounce.x * 0.03f - this.crouch.x * 0.04f + this.jolt.x * 0.012f + this.lagPitch.x * 0.003f - (twoHanded ? 0.06f : 0.09f) * sp;
        this.offset[2] = this.crouch.x * 0.03f + this.hitBack.x * 0.02f + 0.05f * sp;
        this.pitch = (float)(Math.sin(t + 0.9) * (double)0.7f * (double)br) + this.lagPitch.x * 0.9f + this.bounce.x * 1.6f + (float)Math.abs(Math.cos(phase)) * 1.2f * a + this.hitBack.x * 2.2f - (twoHanded ? 12.0f : 24.0f) * sp + this.fidget.x * 4.0f;
        this.yaw = (float)(Math.sin(t * 0.5) * 0.5 * (double)br) + this.lagYaw.x * 0.9f + (twoHanded ? -34.0f : 10.0f) * sp;
        this.roll = (float)(Math.sin(phase) * (double)1.6f * (double)a) - this.strafe.x + this.joltRoll.x * 0.06f + (twoHanded ? -18.0f : 16.0f) * sp + this.fidget.x * 7.0f;
    }

    private static float clamp(float v, float max) {
        return v < -max ? -max : (v > max ? max : v);
    }

    static final class Spring {
        float x;
        float v;

        Spring() {
        }

        void step(float target, float omega, float zeta, float dt) {
            int n = Math.max(1, (int)Math.ceil(dt * 240.0f));
            float h = dt / (float)n;
            for (int i = 0; i < n; ++i) {
                float a = -2.0f * zeta * omega * this.v - omega * omega * (this.x - target);
                this.v += a * h;
                this.x += this.v * h;
            }
        }

        void reset() {
            this.v = 0.0f;
            this.x = 0.0f;
        }
    }
}


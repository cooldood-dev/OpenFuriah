/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.Clip;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.Pose;

final class Animator {
    static final float GUARD_SECONDS = 0.06f;
    static final float SWING_BLEND = 0.06f;
    static final float CANCEL_SECONDS = 0.09f;
    private final Pose tmp = new Pose();
    private final Pose from = new Pose();
    private final float[] holdPos = new float[3];
    private final float[] holdRot = new float[]{0.0f, 0.0f, 0.0f, 1.0f};
    private Clip draw;
    private float drawTime;
    private float drawLength;
    private Clip swing;
    private float swingTime;
    private float swingLength;
    private float swingFade;
    private float fromFade;
    private boolean hasFrom;
    private Clip guard;
    private float guardWeight;
    private Clip inspect;
    private float inspectTime;
    private float inspectSpeed = 1.0f;
    private float inspectWeight;
    private boolean inspectCancelled;
    private float leaving = -1.0f;
    Events events;

    Animator() {
    }

    boolean drawing() {
        return this.draw != null;
    }

    boolean swinging() {
        return this.swing != null && this.swingTime < this.swingLength;
    }

    boolean inspecting() {
        return this.inspect != null && !this.inspectCancelled;
    }

    Clip inspectClip() {
        return this.inspect;
    }

    float inspectWeight() {
        return this.inspect == null ? 0.0f : this.inspectWeight;
    }

    float inspectProgress() {
        return this.inspect == null ? 0.0f : Math.min(1.0f, this.inspectTime / this.inspect.length);
    }

    void setHold(float[] pos, float[] rot) {
        System.arraycopy(pos, 0, this.holdPos, 0, 3);
        System.arraycopy(rot, 0, this.holdRot, 0, 4);
    }

    void startDraw(Clip clip, float speed) {
        this.draw = clip;
        this.drawTime = 0.0f;
        this.drawLength = clip == null ? 0.0f : clip.length / Math.max(0.1f, speed);
        this.leaving = -1.0f;
    }

    void startSwing(Clip clip, float seconds, Pose current) {
        if (this.swing != null && this.swingTime < this.swingLength + 0.06f) {
            this.sampleSwing(this.from);
            this.hasFrom = true;
            this.fromFade = 1.0f - Math.min(1.0f, Math.max(0.0f, this.swingTime - this.swingLength) / 0.06f);
        } else {
            this.hasFrom = false;
        }
        this.swing = clip;
        this.swingTime = 0.0f;
        this.swingLength = Math.max(0.05f, seconds);
        this.swingFade = 1.0f;
    }

    void setGuard(Clip clip) {
        this.guard = clip;
    }

    void startInspect(Clip clip, float speed) {
        this.inspect = clip;
        this.inspectTime = 0.0f;
        this.inspectSpeed = Math.max(0.1f, speed);
        this.inspectCancelled = false;
        if (this.inspectWeight <= 0.0f) {
            this.inspectWeight = 0.001f;
        }
    }

    void cancelInspect() {
        if (this.inspect != null) {
            this.inspectCancelled = true;
        }
    }

    void leave() {
        if (this.leaving < 0.0f) {
            this.leaving = 0.0f;
        }
    }

    boolean left() {
        return this.leaving >= 1.0f;
    }

    float leaveProgress() {
        return this.leaving;
    }

    void reset() {
        this.draw = null;
        this.swing = null;
        this.inspect = null;
        this.inspectWeight = 0.0f;
        this.guardWeight = 0.0f;
        this.hasFrom = false;
        this.leaving = -1.0f;
    }

    void update(float dt, boolean blocking, boolean swingsOverGuard, Pose out) {
        float before;
        out.identity();
        if (this.draw != null) {
            float before2 = this.drawTime;
            this.drawTime += dt;
            float u = this.drawLength <= 0.0f ? 1.0f : this.drawTime / this.drawLength;
            this.fire(this.draw, before2 / Math.max(1.0E-4f, this.drawLength), u);
            if (u >= 1.0f) {
                this.draw = null;
            } else {
                this.draw.sample(u, this.tmp, this.holdPos, this.holdRot);
                out.add(this.tmp, 1.0f);
            }
        }
        float target = blocking && this.guard != null ? 1.0f : 0.0f;
        float f = this.guardWeight = target > this.guardWeight ? Math.min(1.0f, this.guardWeight + dt / 0.06f) : Math.max(0.0f, this.guardWeight - dt / 0.12f);
        if (this.guardWeight > 0.0f && this.guard != null) {
            this.guard.sample(1.0f, this.tmp, this.holdPos, this.holdRot);
            out.add(this.tmp, Clip.Ease.apply(6, this.guardWeight));
        }
        if (this.swing != null) {
            before = this.swingTime;
            this.swingTime += dt;
            this.fire(this.swing, before / this.swingLength, this.swingTime / this.swingLength);
            float over = this.swingTime - this.swingLength;
            this.swingFade = over <= 0.0f ? 1.0f : Math.max(0.0f, 1.0f - over / 0.06f);
            float w = this.swingFade * (this.guardWeight > 0.5f && !swingsOverGuard ? 0.0f : 1.0f);
            if (w > 0.0f) {
                this.sampleSwing(this.tmp);
                out.add(this.tmp, w);
            }
            if (this.swingFade <= 0.0f) {
                this.swing = null;
            }
        }
        if (this.hasFrom) {
            this.fromFade -= dt / 0.06f;
            if (this.fromFade <= 0.0f) {
                this.hasFrom = false;
            } else {
                out.add(this.from, this.fromFade);
            }
        }
        if (this.inspect != null) {
            before = this.inspectTime;
            this.inspectTime += dt * this.inspectSpeed;
            float u = this.inspectTime / this.inspect.length;
            if (!this.inspectCancelled) {
                this.fire(this.inspect, before / this.inspect.length, u);
                this.inspectWeight = Math.min(1.0f, this.inspectWeight + dt / 0.15f);
            } else {
                this.inspectWeight -= dt / 0.09f;
            }
            if (u >= 1.0f || this.inspectWeight <= 0.0f) {
                this.inspect = null;
                this.inspectWeight = 0.0f;
            } else {
                this.inspect.sample(u, this.tmp, this.holdPos, this.holdRot);
                out.add(this.tmp, Clip.Ease.apply(3, this.inspectWeight));
            }
        }
        if (this.leaving >= 0.0f) {
            this.leaving = Math.min(1.0f, this.leaving + dt / 0.1f);
            float k = this.leaving * this.leaving;
            out.rPos[1] = out.rPos[1] - 0.55f * k;
            out.rPos[0] = out.rPos[0] + 0.08f * k;
            float[] q = new float[4];
            Mat4.axisAngle(-25.0f * k, 1.0f, 0.0f, 0.0f, q);
            Mat4.qmul(q, out.rRot, out.rRot);
        }
    }

    private void sampleSwing(Pose into) {
        float u = Math.min(1.0f, this.swingTime / this.swingLength);
        this.swing.sample(u, into, this.holdPos, this.holdRot);
    }

    private void fire(Clip c, float from, float to) {
        if (this.events == null || c.events.isEmpty()) {
            return;
        }
        for (Clip.Event e : c.events) {
            if (!(e.t > from) || !(e.t <= to)) continue;
            this.events.event(c, e);
        }
    }

    static interface Events {
        public void event(Clip var1, Clip.Event var2);
    }
}


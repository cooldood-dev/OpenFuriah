/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.WeaponDef;
import java.util.Map;
import java.util.Random;

final class EyeMotion {
    private static final int FOLLOW = 0;
    private static final int HOLDER = 1;
    private static final int AROUND = 2;
    private static final float SPRING = 34.0f;
    private static final float CLOSING = 0.07f;
    private static final float SHUT = 0.03f;
    private static final float OPENING = 0.12f;
    private static final float PX_STEP = 0.045f;
    private static final float PX_FRAME = 0.05f;
    private static final float[][] AROUND_LOOKS = new float[][]{{-42.0f, 6.0f}, {42.0f, 0.0f}, {0.0f, 26.0f}};
    private static final float AROUND_EACH = 0.42f;
    float yaw;
    float pitch;
    private float yawVel;
    private float pitchVel;
    float lids = 1.0f;
    private float open = 1.0f;
    private float openTarget = 1.0f;
    private int mode = 0;
    private float modeT;
    private float blinkIn = 2.5f;
    private float blinkT = -1.0f;
    private boolean again;
    private float glanceIn = 3.0f;
    private float glanceLeft;
    private float glanceYaw;
    private float glancePitch;
    private boolean glanceHolder;
    final float[] pixel = new float[]{0.0f, 0.0f, 0.0f, 1.0f};
    private float pxStepT;
    private float pxFrameT;
    private boolean fresh = true;
    private boolean snapFrame;
    private final Random random = new Random();

    EyeMotion() {
    }

    void reset() {
        this.fresh = true;
        this.lids = 1.0f;
        this.openTarget = 1.0f;
        this.open = 1.0f;
        this.mode = 0;
        this.blinkT = -1.0f;
        this.glanceLeft = 0.0f;
        this.snapFrame = true;
    }

    void event(String what) {
        if ("shut".equals(what)) {
            this.openTarget = 0.0f;
            this.open = 0.0f;
            this.blinkT = -1.0f;
            this.snapFrame = true;
        } else if ("open".equals(what)) {
            this.openTarget = 1.0f;
        } else if ("blink".equals(what)) {
            this.blinkT = 0.0f;
            this.again = false;
        } else if ("me".equals(what)) {
            this.mode = 1;
            this.glanceLeft = 0.0f;
        } else if ("around".equals(what)) {
            this.mode = 2;
            this.modeT = 0.0f;
            this.glanceLeft = 0.0f;
        } else if ("forward".equals(what)) {
            this.mode = 0;
        }
    }

    void update(float dt, float[] look, float[] holder, boolean glances, int[] pixels) {
        dt = Math.max(0.0f, Math.min(dt, 0.1f));
        float[] base = this.mode == 0 || holder == null ? look : holder;
        float ty = EyeMotion.yawOf(base);
        float tp = EyeMotion.pitchOf(base);
        if (this.mode == 2) {
            this.modeT += dt;
            int k = (int)(this.modeT / 0.42f);
            if (k >= AROUND_LOOKS.length) {
                this.mode = holder != null ? 1 : 0;
            } else {
                ty += AROUND_LOOKS[k][0];
                tp += AROUND_LOOKS[k][1];
            }
        }
        if (this.mode == 0 && glances) {
            if (this.glanceLeft > 0.0f) {
                this.glanceLeft -= dt;
            } else {
                float f;
                this.glanceIn -= dt;
                if (f <= 0.0f) {
                    this.glanceIn = 2.5f + this.random.nextFloat() * 4.5f;
                    this.glanceLeft = 0.45f + this.random.nextFloat() * 0.6f;
                    this.glanceHolder = holder != null && this.random.nextFloat() < 0.15f;
                    this.glanceYaw = (25.0f + this.random.nextFloat() * 25.0f) * (this.random.nextBoolean() ? 1.0f : -1.0f);
                    this.glancePitch = -6.0f + this.random.nextFloat() * 24.0f;
                }
            }
            if (this.glanceLeft > 0.0f) {
                if (this.glanceHolder) {
                    ty = EyeMotion.yawOf(holder);
                    tp = EyeMotion.pitchOf(holder);
                } else {
                    ty += this.glanceYaw;
                    tp += this.glancePitch;
                }
            }
        } else {
            this.glanceLeft = 0.0f;
        }
        tp = Math.max(-60.0f, Math.min(60.0f, tp));
        if (this.fresh) {
            this.yaw = ty;
            this.pitch = tp;
            this.pitchVel = 0.0f;
            this.yawVel = 0.0f;
        }
        ty += 360.0f * (float)Math.round((this.yaw - ty) / 360.0f);
        int n = Math.max(1, (int)Math.ceil(dt / 0.008f));
        float h = dt / (float)n;
        for (int i = 0; i < n; ++i) {
            this.yawVel += (1156.0f * (ty - this.yaw) - 68.0f * this.yawVel) * h;
            this.yaw += this.yawVel * h;
            this.pitchVel += (1156.0f * (tp - this.pitch) - 68.0f * this.pitchVel) * h;
            this.pitch += this.pitchVel * h;
        }
        if (Math.abs(this.yaw) > 540.0f) {
            this.yaw -= 360.0f * (float)Math.round(this.yaw / 360.0f);
        }
        this.open = this.openTarget > this.open ? Math.min(this.openTarget, this.open + dt / 0.3f) : this.openTarget;
        float blink = 1.0f;
        if (this.blinkT >= 0.0f) {
            this.blinkT += dt;
            float f = this.blinkT < 0.07f ? 1.0f - this.blinkT / 0.07f : (blink = this.blinkT < 0.1f ? 0.0f : Math.min(1.0f, (this.blinkT - 0.07f - 0.03f) / 0.12f));
            if (this.blinkT >= 0.22f) {
                this.blinkT = this.again ? 0.0f : -1.0f;
                this.again = false;
            }
        } else if (this.open > 0.99f) {
            float f;
            this.blinkIn -= dt;
            if (f <= 0.0f) {
                this.blinkIn = 2.5f + this.random.nextFloat() * 4.0f;
                this.blinkT = 0.0f;
                this.again = this.random.nextFloat() < 0.2f;
            }
        }
        this.lids = Math.min(this.open, blink);
        if (pixels != null) {
            this.stepPixels(dt, pixels);
        }
        this.fresh = false;
    }

    private void stepPixels(float dt, int[] pixels) {
        float yr = (float)Math.toRadians(this.yaw);
        float pr = (float)Math.toRadians(this.pitch);
        float dx = (float)(Math.sin(yr) * Math.cos(pr));
        float dy = (float)Math.sin(pr);
        float dz = (float)(Math.cos(yr) * Math.cos(pr));
        int tx = Math.round(Math.max((float)(-pixels[0]), Math.min((float)pixels[0], dx * 2.2f)));
        int ty = Math.round(Math.max((float)(-pixels[1]), Math.min((float)pixels[1], dy * 2.2f)));
        int frame = Math.round((1.0f - this.lids) * (float)pixels[2]);
        if (this.fresh || (this.pixel[3] > 0.0f ? dz < -0.88f : dz > -0.82f)) {
            float f = this.pixel[3] = dz < -0.85f ? -1.0f : 1.0f;
        }
        if (this.fresh) {
            this.pixel[0] = tx;
            this.pixel[1] = ty;
            this.pixel[2] = frame;
            this.snapFrame = false;
            return;
        }
        if (this.snapFrame) {
            this.pixel[2] = frame;
            this.snapFrame = false;
        }
        this.pxStepT = Math.min(0.045f, this.pxStepT + dt);
        if (this.pxStepT >= 0.045f && (this.pixel[0] != (float)tx || this.pixel[1] != (float)ty)) {
            if (this.pixel[0] != (float)tx) {
                this.pixel[0] = this.pixel[0] + Math.signum((float)tx - this.pixel[0]);
            } else {
                this.pixel[1] = this.pixel[1] + Math.signum((float)ty - this.pixel[1]);
            }
            this.pxStepT = 0.0f;
        }
        this.pxFrameT = Math.min(0.05f, this.pxFrameT + dt);
        if (this.pxFrameT >= 0.05f && this.pixel[2] != (float)frame) {
            this.pixel[2] = this.pixel[2] + Math.signum((float)frame - this.pixel[2]);
            this.pxFrameT = 0.0f;
        }
    }

    void poses(WeaponDef.Eye e, Map<String, float[]> parts) {
        EyeMotion.poses(e, this.yaw, this.pitch, this.lids, parts);
    }

    static void poses(WeaponDef.Eye e, float yaw, float pitch, float lids, Map<String, float[]> parts) {
        EyeMotion.put(parts, e.gem, yaw);
        EyeMotion.put(parts, e.iris, -pitch);
        EyeMotion.put(parts, e.pupil, -pitch);
        EyeMotion.put(parts, e.upper, -pitch + e.close * (1.0f - lids));
        EyeMotion.put(parts, e.lower, -pitch - e.close * (1.0f - lids));
    }

    private static void put(Map<String, float[]> parts, String name, float angle) {
        float[] fArray;
        if (name == null) {
            return;
        }
        float[] clip = parts.get(name);
        if (clip == null) {
            float[] fArray2 = new float[4];
            fArray2[0] = angle;
            fArray2[1] = 0.0f;
            fArray2[2] = 1.0f;
            fArray = fArray2;
            fArray2[3] = 1.0f;
        } else {
            float[] fArray3 = new float[4];
            fArray3[0] = clip[0] + angle;
            fArray3[1] = clip[1];
            fArray3[2] = clip[2];
            fArray = fArray3;
            fArray3[3] = clip[3];
        }
        parts.put(name, fArray);
    }

    static void still(WeaponDef.Eye e, float[] look, double time, int seed, Map<String, float[]> parts, float[] px) {
        float yaw = EyeMotion.yawOf(look);
        float pitch = EyeMotion.pitchOf(look);
        double w = time / 3.5 + (double)(seed & 0x3FF) / 97.0;
        long win = (long)Math.floor(w);
        double f = w - (double)win;
        if (EyeMotion.hash(win, seed) < 0.5f && f > 0.3 && f < 0.5) {
            yaw += (EyeMotion.hash(win, seed + 7) - 0.5f) * 80.0f;
            pitch += (EyeMotion.hash(win, seed + 13) - 0.5f) * 30.0f;
        }
        pitch = Math.max(-60.0f, Math.min(60.0f, pitch));
        double b = (time + (double)(seed & 0xFF) / 61.0) % 4.1;
        float lids = b < (double)0.07f ? 1.0f - (float)(b / (double)0.07f) : (b < (double)0.1f ? 0.0f : (b < (double)0.22f ? (float)((b - (double)0.07f - (double)0.03f) / (double)0.12f) : 1.0f));
        EyeMotion.poses(e, yaw, pitch, lids, parts);
        float yr = (float)Math.toRadians(yaw);
        float pr = (float)Math.toRadians(pitch);
        float dx = (float)(Math.sin(yr) * Math.cos(pr));
        float dy = (float)Math.sin(pr);
        float dz = (float)(Math.cos(yr) * Math.cos(pr));
        px[0] = Math.round(Math.max((float)(-e.pixels[0]), Math.min((float)e.pixels[0], dx * 2.2f)));
        px[1] = Math.round(Math.max((float)(-e.pixels[1]), Math.min((float)e.pixels[1], dy * 2.2f)));
        px[2] = Math.round((1.0f - lids) * (float)e.pixels[2]);
        px[3] = dz < -0.85f ? -1.0f : 1.0f;
    }

    static float yawOf(float[] d) {
        return (float)Math.toDegrees(Math.atan2(d[0], d[2]));
    }

    static float pitchOf(float[] d) {
        return (float)Math.toDegrees(Math.asin(Math.max(-1.0f, Math.min(1.0f, d[1]))));
    }

    private static float hash(long a, int b) {
        long h = a * 374761393L + (long)b * 668265263L;
        h = (h ^ h >>> 13) * 1274126177L;
        h ^= h >>> 16;
        return (float)(h & 0xFFFFFFL) / 1.6777215E7f;
    }
}


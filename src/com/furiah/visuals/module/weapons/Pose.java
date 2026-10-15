/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.Mat4;
import java.util.HashMap;
import java.util.Map;

final class Pose {
    final float[] rPos = new float[3];
    final float[] rRot = new float[]{0.0f, 0.0f, 0.0f, 1.0f};
    final float[] wPos = new float[3];
    final float[] wRot = new float[]{0.0f, 0.0f, 0.0f, 1.0f};
    final float[] lPos = new float[3];
    final float[] lRot = new float[]{0.0f, 0.0f, 0.0f, 1.0f};
    float lShow;
    float lFree;
    String lAtPart;
    float lAt;
    boolean released;
    boolean weaponInView;
    float glint = -1.0f;
    float reveal = -1.0f;
    float flare;
    float bend;
    float[] lAlongFrom;
    float[] lAlongTo;
    float lAlong;
    float lAlongHold;
    final Map<String, float[]> parts = new HashMap<String, float[]>();
    private static final float[] ID = new float[]{0.0f, 0.0f, 0.0f, 1.0f};
    private static final float[] TMP = new float[4];

    Pose() {
    }

    Pose identity() {
        Pose.clear(this.rPos);
        Pose.clear(this.wPos);
        Pose.clear(this.lPos);
        Mat4.qidentity(this.rRot);
        Mat4.qidentity(this.wRot);
        Mat4.qidentity(this.lRot);
        this.lShow = 0.0f;
        this.lFree = 0.0f;
        this.lAtPart = null;
        this.lAt = 0.0f;
        this.released = false;
        this.weaponInView = false;
        this.glint = -1.0f;
        this.reveal = -1.0f;
        this.flare = 0.0f;
        this.bend = 0.0f;
        this.lAlongTo = null;
        this.lAlongFrom = null;
        this.lAlong = 0.0f;
        this.lAlongHold = 0.0f;
        this.parts.clear();
        return this;
    }

    private static void clear(float[] v) {
        v[2] = 0.0f;
        v[1] = 0.0f;
        v[0] = 0.0f;
    }

    Pose set(Pose o) {
        System.arraycopy(o.rPos, 0, this.rPos, 0, 3);
        System.arraycopy(o.wPos, 0, this.wPos, 0, 3);
        System.arraycopy(o.lPos, 0, this.lPos, 0, 3);
        System.arraycopy(o.rRot, 0, this.rRot, 0, 4);
        System.arraycopy(o.wRot, 0, this.wRot, 0, 4);
        System.arraycopy(o.lRot, 0, this.lRot, 0, 4);
        this.lShow = o.lShow;
        this.lFree = o.lFree;
        this.lAtPart = o.lAtPart;
        this.lAt = o.lAt;
        this.released = o.released;
        this.weaponInView = o.weaponInView;
        this.glint = o.glint;
        this.reveal = o.reveal;
        this.flare = o.flare;
        this.bend = o.bend;
        this.lAlongFrom = o.lAlongFrom;
        this.lAlongTo = o.lAlongTo;
        this.lAlong = o.lAlong;
        this.lAlongHold = o.lAlongHold;
        this.parts.clear();
        for (Map.Entry<String, float[]> e : o.parts.entrySet()) {
            this.parts.put(e.getKey(), (float[])e.getValue().clone());
        }
        return this;
    }

    Pose add(Pose o, float w) {
        if (w <= 0.0f) {
            return this;
        }
        for (int i = 0; i < 3; ++i) {
            int n = i;
            this.rPos[n] = this.rPos[n] + o.rPos[i] * w;
            int n2 = i;
            this.wPos[n2] = this.wPos[n2] + o.wPos[i] * w;
            int n3 = i;
            this.lPos[n3] = this.lPos[n3] + o.lPos[i] * w;
        }
        Pose.addRot(this.rRot, o.rRot, w);
        Pose.addRot(this.wRot, o.wRot, w);
        Pose.addRot(this.lRot, o.lRot, w);
        this.lShow = Math.max(this.lShow, o.lShow * w);
        this.lFree = Math.max(this.lFree, o.lFree * w);
        if (o.lAtPart != null && o.lAt * w > this.lAt) {
            this.lAtPart = o.lAtPart;
            this.lAt = o.lAt * w;
        }
        this.released |= o.released && w > 0.5f;
        if (w > 0.5f && o.weaponInView) {
            this.weaponInView = true;
        }
        if (o.glint >= 0.0f && w > 0.3f) {
            this.glint = o.glint;
        }
        if (o.reveal >= 0.0f && w > 0.3f) {
            this.reveal = o.reveal;
        }
        this.flare = o.flare < 0.0f ? Math.min(this.flare, o.flare * w) : Math.max(this.flare, o.flare * w);
        this.bend += o.bend * w;
        if (o.lAlongFrom != null && o.lAlongHold * w > this.lAlongHold) {
            this.lAlongFrom = o.lAlongFrom;
            this.lAlongTo = o.lAlongTo;
            this.lAlong = o.lAlong;
            this.lAlongHold = o.lAlongHold * w;
        }
        for (Map.Entry<String, float[]> e : o.parts.entrySet()) {
            float[] mine = this.parts.get(e.getKey());
            float[] theirs = e.getValue();
            if (mine == null) {
                mine = new float[]{0.0f, 0.0f, 1.0f, 1.0f};
                this.parts.put(e.getKey(), mine);
            }
            mine[0] = mine[0] + theirs[0] * w;
            mine[1] = mine[1] + theirs[1] * w;
            mine[2] = mine[2] + (theirs[2] - 1.0f) * w;
            mine[3] = w > 0.5f ? theirs[3] : mine[3];
        }
        return this;
    }

    Pose blend(Pose o, float k) {
        for (int i = 0; i < 3; ++i) {
            int n = i;
            this.rPos[n] = this.rPos[n] + (o.rPos[i] - this.rPos[i]) * k;
            int n2 = i;
            this.wPos[n2] = this.wPos[n2] + (o.wPos[i] - this.wPos[i]) * k;
            int n3 = i;
            this.lPos[n3] = this.lPos[n3] + (o.lPos[i] - this.lPos[i]) * k;
        }
        Mat4.slerp(this.rRot, o.rRot, k, this.rRot);
        Mat4.slerp(this.wRot, o.wRot, k, this.wRot);
        Mat4.slerp(this.lRot, o.lRot, k, this.lRot);
        this.lShow += (o.lShow - this.lShow) * k;
        this.lFree += (o.lFree - this.lFree) * k;
        if (o.lAtPart != null || this.lAtPart != null) {
            this.lAtPart = o.lAtPart != null ? o.lAtPart : this.lAtPart;
            this.lAt += ((o.lAtPart != null ? o.lAt : 0.0f) - this.lAt) * k;
        }
        this.released = k > 0.5f ? o.released : this.released;
        this.weaponInView = k > 0.5f ? o.weaponInView : this.weaponInView;
        this.glint = k > 0.5f ? o.glint : this.glint;
        this.reveal = k > 0.5f ? o.reveal : this.reveal;
        this.flare += (o.flare - this.flare) * k;
        this.bend += (o.bend - this.bend) * k;
        if (o.lAlongFrom != null || this.lAlongFrom != null) {
            if (o.lAlongFrom != null) {
                this.lAlongFrom = o.lAlongFrom;
                this.lAlongTo = o.lAlongTo;
                this.lAlong += (o.lAlong - this.lAlong) * k;
            }
            this.lAlongHold += ((o.lAlongFrom != null ? o.lAlongHold : 0.0f) - this.lAlongHold) * k;
        }
        for (Map.Entry<String, float[]> e : o.parts.entrySet()) {
            float[] mine = this.parts.get(e.getKey());
            if (mine == null) {
                mine = new float[]{0.0f, 0.0f, 1.0f, 1.0f};
                this.parts.put(e.getKey(), mine);
            }
            float[] theirs = e.getValue();
            for (int i = 0; i < 3; ++i) {
                int n = i;
                mine[n] = mine[n] + (theirs[i] - mine[i]) * k;
            }
            mine[3] = k > 0.5f ? theirs[3] : mine[3];
        }
        return this;
    }

    private static void addRot(float[] rot, float[] add, float w) {
        if (w >= 1.0f) {
            Mat4.qmul(rot, add, rot);
        } else {
            Mat4.slerp(ID, add, w, TMP);
            Mat4.qmul(rot, TMP, rot);
        }
    }

    static float angleOf(float[] q) {
        float w = Math.min(1.0f, Math.abs(q[3]));
        return (float)Math.toDegrees(2.0 * Math.acos(w));
    }
}


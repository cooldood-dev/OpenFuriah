/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill;

import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.SkinSampler;
import java.util.Arrays;

public final class SkinDust {
    public final float[] x;
    public final float[] y;
    public final float[] z;
    public final float[] at;
    public final int[] color;
    public final byte[] part;
    public int count;
    public int next;
    private final long[] keys;
    private final float[] tf;
    private final int[] ti;
    private final byte[] tb;
    private final float[] lx;
    private final float[] ly;
    private final float[] lz;
    private final int[] lc;

    public SkinDust(int capacity) {
        this.x = new float[capacity];
        this.y = new float[capacity];
        this.z = new float[capacity];
        this.at = new float[capacity];
        this.color = new int[capacity];
        this.part = new byte[capacity];
        this.keys = new long[capacity];
        this.tf = new float[capacity];
        this.ti = new int[capacity];
        this.tb = new byte[capacity];
        this.lx = new float[capacity];
        this.ly = new float[capacity];
        this.lz = new float[capacity];
        this.lc = new int[capacity];
    }

    public int capacity() {
        return this.x.length;
    }

    public SkinDust sample(KillFx fx, int wanted, Threshold threshold) {
        wanted = Math.min(wanted, this.capacity());
        int per = Math.max(1, wanted / 6);
        int n = 0;
        int fallback = fx.color(0.5f);
        for (int p = 0; p < 6 && n < wanted; ++p) {
            BodyProxy.Part part = fx.parts[p];
            if (!part.visible) continue;
            int got = SkinSampler.sample(fx.ctx.body, p, Math.min(per, wanted - n), fx.rng, this.lx, this.ly, this.lz, this.lc, 0, fallback);
            for (int i = 0; i < got; ++i) {
                double wx = part.x + part.r[0] * (double)this.lx[i] + part.r[1] * (double)this.ly[i] + part.r[2] * (double)this.lz[i];
                double wy = part.y + part.r[3] * (double)this.lx[i] + part.r[4] * (double)this.ly[i] + part.r[5] * (double)this.lz[i];
                double wz = part.z + part.r[6] * (double)this.lx[i] + part.r[7] * (double)this.ly[i] + part.r[8] * (double)this.lz[i];
                this.x[n] = (float)(wx - fx.ctx.feetX);
                this.y[n] = (float)(wy - fx.ctx.feetY);
                this.z[n] = (float)(wz - fx.ctx.feetZ);
                this.at[n] = threshold == null ? 0.0f : Math.max(0.0f, threshold.at(wx, wy, wz));
                this.color[n] = this.lc[i];
                this.part[n] = (byte)p;
                ++n;
            }
        }
        this.count = n;
        this.next = 0;
        if (threshold != null) {
            this.sort();
        }
        return this;
    }

    private void sort() {
        int i;
        for (i = 0; i < this.count; ++i) {
            this.keys[i] = (long)Float.floatToIntBits(this.at[i]) << 32 | (long)i;
        }
        Arrays.sort(this.keys, 0, this.count);
        this.permute(this.x);
        this.permute(this.y);
        this.permute(this.z);
        this.permute(this.at);
        for (i = 0; i < this.count; ++i) {
            this.ti[i] = this.color[(int)this.keys[i]];
            this.tb[i] = this.part[(int)this.keys[i]];
        }
        System.arraycopy(this.ti, 0, this.color, 0, this.count);
        System.arraycopy(this.tb, 0, this.part, 0, this.count);
    }

    private void permute(float[] a) {
        for (int i = 0; i < this.count; ++i) {
            this.tf[i] = a[(int)this.keys[i]];
        }
        System.arraycopy(this.tf, 0, a, 0, this.count);
    }

    public static interface Threshold {
        public float at(double var1, double var3, double var5);
    }
}


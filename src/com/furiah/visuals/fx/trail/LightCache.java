/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.EnumSkyBlock
 *  net.minecraft.world.World
 */
package com.furiah.visuals.fx.trail;

import com.furiah.visuals.fx.look.LightBoost;
import java.util.Arrays;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

public final class LightCache {
    private static final int SIZE = 512;
    private static final int MASK = 511;
    private static final int PROBES = 8;
    private static final long FORGET_NANOS = 500000000L;
    private static final float[] CURVE = new float[16];
    private final long[] keys = new long[512];
    private final float[] values = new float[512];
    private final boolean[] used = new boolean[512];
    private World world;
    private long since;
    private int skyDarkening;

    public void frame(World w, float partialTicks) {
        int d;
        int n = d = w == null ? 0 : w.func_72967_a(partialTicks);
        if (d != this.skyDarkening) {
            this.skyDarkening = d;
            Arrays.fill(this.used, false);
        }
    }

    public float at(World w, double x, double y, double z) {
        return LightBoost.lift(this.raw(w, x, y, z));
    }

    private float raw(World w, double x, double y, double z) {
        if (w == null) {
            return 1.0f;
        }
        long now = System.nanoTime();
        if (w != this.world || now - this.since > 500000000L) {
            Arrays.fill(this.used, false);
            this.world = w;
            this.since = now;
        }
        int bx = (int)Math.floor(x);
        int by = (int)Math.floor(y);
        int bz = (int)Math.floor(z);
        long key = ((long)bx & 0x3FFFFFFL) << 38 | ((long)bz & 0x3FFFFFFL) << 12 | (long)by & 0xFFFL;
        int h = (int)(key * -7046029254386353131L >>> 55) & 0x1FF;
        for (int i = 0; i < 8; ++i) {
            int slot = h + i & 0x1FF;
            if (!this.used[slot]) {
                float v = LightCache.look(w, bx, by, bz, this.skyDarkening);
                this.used[slot] = true;
                this.keys[slot] = key;
                this.values[slot] = v;
                return v;
            }
            if (this.keys[slot] != key) continue;
            return this.values[slot];
        }
        return LightCache.look(w, bx, by, bz, this.skyDarkening);
    }

    private static float look(World w, int x, int y, int z, int skyDarkening) {
        if (y < 0 || y > 255) {
            return 1.0f;
        }
        BlockPos pos = new BlockPos(x, y, z);
        int sky = w.func_175642_b(EnumSkyBlock.SKY, pos) - skyDarkening;
        int block = w.func_175642_b(EnumSkyBlock.BLOCK, pos);
        int level = Math.max(0, Math.min(15, Math.max(sky, block)));
        return 0.12f + 0.88f * CURVE[level];
    }

    static {
        for (int i = 0; i < 16; ++i) {
            float f = 1.0f - (float)i / 15.0f;
            LightCache.CURVE[i] = (1.0f - f) / (f * 3.0f + 1.0f) * 0.95f + 0.05f;
        }
    }
}


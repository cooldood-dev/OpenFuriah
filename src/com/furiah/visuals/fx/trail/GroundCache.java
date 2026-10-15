/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 */
package com.furiah.visuals.fx.trail;

import com.furiah.visuals.fx.Terrain;
import java.util.Arrays;
import net.minecraft.world.World;

public final class GroundCache {
    private static final int SIZE = 1024;
    private static final int MASK = 1023;
    private static final int PROBES = 8;
    private static final long FORGET_NANOS = 1000000000L;
    private final long[] keys = new long[1024];
    private final double[] tops = new double[1024];
    private final boolean[] used = new boolean[1024];
    private World world;
    private long since;

    public double surface(World w, double x, double y, double z, double up, double down) {
        if (w == null) {
            return y - down <= 0.0 && 0.0 <= y + up ? 0.0 : Double.NaN;
        }
        long now = System.nanoTime();
        if (w != this.world || now - this.since > 1000000000L) {
            Arrays.fill(this.used, false);
            this.world = w;
            this.since = now;
        }
        int bx = (int)Math.floor(x);
        int by = (int)Math.floor(y);
        int bz = (int)Math.floor(z);
        long key = ((long)bx & 0x3FFFFFFL) << 38 | ((long)bz & 0x3FFFFFFL) << 12 | (long)by & 0xFFFL;
        int h = (int)(key * -7046029254386353131L >>> 54) & 0x3FF;
        for (int i = 0; i < 8; ++i) {
            int slot = h + i & 0x3FF;
            if (!this.used[slot]) {
                double top = Terrain.surfaceAt(w, (double)bx + 0.5, (double)bz + 0.5, y, up, down);
                this.used[slot] = true;
                this.keys[slot] = key;
                this.tops[slot] = top;
                return top;
            }
            if (this.keys[slot] != key) continue;
            return this.tops[slot];
        }
        return Terrain.surfaceAt(w, (double)bx + 0.5, (double)bz + 0.5, y, up, down);
    }
}


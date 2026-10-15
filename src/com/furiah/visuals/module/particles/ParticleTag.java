/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.particles;

public interface ParticleTag {
    public static final int CRIT = 1;
    public static final int SHARP = 2;
    public static final int KIND_MASK = 3;
    public static final int MINE = 4;
    public static final int REPLACED = 8;
    public static final int HAS_IMAGE = 16;
    public static final int IMAGE_SHIFT = 8;
    public static final int IMAGE_MASK = 65280;
    public static final int SILENT = 32;

    public int getFvTag();

    public void setFvTag(int var1);

    public int getFvSeed();

    public void setFvSeed(int var1);

    public long getFvBorn();

    public void setFvBorn(long var1);

    public int getFvAge();

    public int getFvMaxAge();
}


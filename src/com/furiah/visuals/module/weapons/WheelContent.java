/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.settings.KeyBinding
 */
package com.furiah.visuals.module.weapons;

import net.minecraft.client.settings.KeyBinding;

public interface WheelContent {
    public int size();

    public int perPage();

    public int current();

    public boolean apply(int var1);

    public boolean swapBack();

    public String name(int var1);

    public String detail(int var1);

    public String target();

    public boolean usable();

    public KeyBinding key();

    public void pressed();

    public void lit(int var1);

    public void idle();

    public void prepare(int[] var1, int var2, int var3, int var4, int var5, int var6, boolean var7, double var8);

    public boolean picture(int var1, float var2, float var3, float var4, float var5);

    public boolean bigPicture(int var1, float var2, float var3, float var4, float var5);
}


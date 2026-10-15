/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.client.resources.IResourceManager
 */
package com.furiah.visuals.module.misc.skins;

import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;

final class SkinTexture
extends AbstractTexture {
    private int[] pixels;
    private final int size;

    SkinTexture(int[] pixels, int size) {
        this.pixels = pixels;
        this.size = size;
    }

    public void func_110551_a(IResourceManager manager) {
        int[] p = this.pixels;
        if (p == null) {
            return;
        }
        int id = this.func_110552_b();
        TextureUtil.func_110991_a((int)id, (int)this.size, (int)this.size);
        TextureUtil.func_110988_a((int)id, (int[])p, (int)this.size, (int)this.size);
        this.pixels = null;
    }
}


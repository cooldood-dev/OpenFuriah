/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.EntityRenderer
 */
package com.furiah.visuals.mixin;

import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={EntityRenderer.class})
public interface AccessorEntityRenderer {
    @Accessor(value="lightmapUpdateNeeded")
    public boolean getFvLightmapUpdateNeeded();

    @Accessor(value="lightmapUpdateNeeded")
    public void setFvLightmapUpdateNeeded(boolean var1);
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.WorldRenderer
 */
package com.furiah.visuals.mixin;

import net.minecraft.client.renderer.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={WorldRenderer.class})
public interface AccessorWorldRenderer {
    @Accessor(value="vertexCount")
    public int getFvVertexCount();

    @Accessor(value="vertexCount")
    public void setFvVertexCount(int var1);
}


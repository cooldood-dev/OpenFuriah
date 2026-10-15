/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.audio.SoundHandler
 *  net.minecraft.client.audio.SoundRegistry
 */
package com.furiah.visuals.mixin;

import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={SoundHandler.class})
public interface AccessorSoundHandler {
    @Accessor(value="sndRegistry")
    public SoundRegistry getFvSoundRegistry();
}


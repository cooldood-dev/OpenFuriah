/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.particle.EntityParticleEmitter
 *  net.minecraft.util.EnumParticleTypes
 *  net.minecraft.world.World
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.particles.ParticleHooks;
import net.minecraft.client.particle.EntityParticleEmitter;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={EntityParticleEmitter.class})
public abstract class MixinEntityParticleEmitter {
    @Redirect(method={"onUpdate"}, at=@At(value="INVOKE", target="Lnet/minecraft/world/World;spawnParticle(Lnet/minecraft/util/EnumParticleTypes;ZDDDDDD[I)V"))
    private void fv$emitterSpawn(World world, EnumParticleTypes type, boolean force, double x, double y, double z, double xOffset, double yOffset, double zOffset, int[] parameters) {
        ParticleHooks.emitterSpawn(this, world, type, force, x, y, z, xOffset, yOffset, zOffset, parameters);
    }
}


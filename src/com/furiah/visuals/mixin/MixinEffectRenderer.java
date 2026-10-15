/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.particle.EffectRenderer
 *  net.minecraft.client.particle.EntityFX
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.EnumParticleTypes
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.particles.ParticleHooks;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={EffectRenderer.class})
public abstract class MixinEffectRenderer {
    @Inject(method={"spawnEffectParticle"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$spawnHead(int particleId, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, int[] parameters, CallbackInfoReturnable<EntityFX> cir) {
        if (ParticleHooks.spawnHead((EffectRenderer)this, particleId, x, y, z, xSpeed, ySpeed, zSpeed, parameters)) {
            cir.setReturnValue(ParticleHooks.takeSpawnResult());
        }
    }

    @Inject(method={"spawnEffectParticle"}, at={@At(value="RETURN")})
    private void fv$spawnTail(int particleId, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, int[] parameters, CallbackInfoReturnable<EntityFX> cir) {
        ParticleHooks.spawnTail(particleId, cir.getReturnValue());
    }

    @Inject(method={"emitParticleAtEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$emitHead(Entity entity, EnumParticleTypes type, CallbackInfo ci) {
        if (ParticleHooks.emitHead((EffectRenderer)this, entity, type)) {
            ci.cancel();
        }
    }

    @Inject(method={"renderParticles"}, at={@At(value="HEAD")})
    private void fv$drawStart(Entity entity, float partialTicks, CallbackInfo ci) {
        ParticleHooks.drawStart(partialTicks);
    }

    @Redirect(method={"renderParticles"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/particle/EntityFX;renderParticle(Lnet/minecraft/client/renderer/WorldRenderer;Lnet/minecraft/entity/Entity;FFFFFF)V"))
    private void fv$drawParticle(EntityFX particle, WorldRenderer worldRenderer, Entity entity, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
        ParticleHooks.drawParticle(particle, worldRenderer, entity, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
    }

    @Inject(method={"renderParticles"}, at={@At(value="RETURN")})
    private void fv$drawEnd(Entity entity, float partialTicks, CallbackInfo ci) {
        ParticleHooks.drawEnd();
    }
}


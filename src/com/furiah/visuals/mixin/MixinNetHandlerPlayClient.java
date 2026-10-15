/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.NetHandlerPlayClient
 *  net.minecraft.client.particle.EffectRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.EnumParticleTypes
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.particles.ParticleHooks;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={NetHandlerPlayClient.class})
public abstract class MixinNetHandlerPlayClient {
    @Redirect(method={"handleAnimation"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/particle/EffectRenderer;emitParticleAtEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/EnumParticleTypes;)V"))
    private void fv$critPacket(EffectRenderer renderer, Entity entity, EnumParticleTypes type) {
        ParticleHooks.critPacket(renderer, entity, type);
    }
}


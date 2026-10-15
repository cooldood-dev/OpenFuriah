/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.entity.Entity
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.particles.ParticleHooks;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={EntityPlayerSP.class})
public abstract class MixinEntityPlayerSP {
    @Inject(method={"onCriticalHit"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$critPrediction(Entity target, CallbackInfo ci) {
        if (ParticleHooks.prediction(target)) {
            ci.cancel();
        }
    }

    @Inject(method={"onEnchantmentCritical"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$sharpPrediction(Entity target, CallbackInfo ci) {
        if (ParticleHooks.prediction(target)) {
            ci.cancel();
        }
    }
}


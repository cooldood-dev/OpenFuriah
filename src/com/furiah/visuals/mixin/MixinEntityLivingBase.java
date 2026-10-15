/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.kill.KillHooks;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={EntityLivingBase.class})
public abstract class MixinEntityLivingBase {
    @Inject(method={"onDeathUpdate"}, at={@At(value="INVOKE", target="Lnet/minecraft/world/World;spawnParticle(Lnet/minecraft/util/EnumParticleTypes;DDDDDD[I)V")}, cancellable=true)
    private void fv$poof(CallbackInfo ci) {
        if (KillHooks.skipPoof((EntityLivingBase)this)) {
            ci.cancel();
        }
    }
}


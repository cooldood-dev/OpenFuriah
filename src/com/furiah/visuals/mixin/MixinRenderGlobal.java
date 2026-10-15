/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.particle.EntityFX
 *  net.minecraft.client.renderer.RenderGlobal
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.ambience.AmbienceHooks;
import com.furiah.visuals.module.particles.ParticleHooks;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderGlobal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={RenderGlobal.class})
public abstract class MixinRenderGlobal {
    @Inject(method={"spawnEntityFX"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$bypassSetting(int particleId, boolean ignoreRange, double x, double y, double z, double xOffset, double yOffset, double zOffset, int[] parameters, CallbackInfoReturnable<EntityFX> cir) {
        if (ParticleHooks.bypassSetting(particleId, ignoreRange, x, y, z, xOffset, yOffset, zOffset, parameters)) {
            cir.setReturnValue(ParticleHooks.takeSpawnResult());
        }
    }

    @Inject(method={"renderSky(FI)V"}, at={@At(value="RETURN")})
    private void fv$skyLast(float partialTicks, int pass, CallbackInfo ci) {
        AmbienceHooks.afterSky(partialTicks);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.misc.skins.SkinHooks;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={AbstractClientPlayer.class})
public abstract class MixinAbstractClientPlayer {
    @Inject(method={"getLocationSkin()Lnet/minecraft/util/ResourceLocation;"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$skinPlayer(CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation r = SkinHooks.skinFor(((AbstractClientPlayer)this).func_110124_au());
        if (r != null) {
            cir.setReturnValue(r);
        }
    }

    @Inject(method={"getSkinType"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$modelPlayer(CallbackInfoReturnable<String> cir) {
        String t = SkinHooks.typeFor(((AbstractClientPlayer)this).func_110124_au());
        if (t != null) {
            cir.setReturnValue(t);
        }
    }
}


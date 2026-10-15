/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.NetworkPlayerInfo
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.misc.skins.SkinHooks;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={NetworkPlayerInfo.class})
public abstract class MixinNetworkPlayerInfo {
    @Inject(method={"getLocationSkin"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$skinInfo(CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation r = SkinHooks.skinFor(((NetworkPlayerInfo)this).func_178845_a());
        if (r != null) {
            cir.setReturnValue(r);
        }
    }

    @Inject(method={"getSkinType"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$modelInfo(CallbackInfoReturnable<String> cir) {
        String t = SkinHooks.typeFor(((NetworkPlayerInfo)this).func_178845_a());
        if (t != null) {
            cir.setReturnValue(t);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.layers.LayerCustomHead
 *  net.minecraft.entity.EntityLivingBase
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.misc.MiscHooks;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LayerCustomHead.class})
public abstract class MixinLayerCustomHead {
    @Inject(method={"doRenderLayer"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$hideHead(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        if (MiscHooks.hideHead(entity)) {
            ci.cancel();
        }
    }
}


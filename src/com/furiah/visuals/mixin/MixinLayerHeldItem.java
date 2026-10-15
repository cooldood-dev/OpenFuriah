/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.RendererLivingEntity
 *  net.minecraft.client.renderer.entity.layers.LayerHeldItem
 *  net.minecraft.entity.EntityLivingBase
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.weapons.WeaponHooks;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LayerHeldItem.class})
public abstract class MixinLayerHeldItem {
    @Shadow
    @Final
    private RendererLivingEntity<?> field_177206_a;

    @Inject(method={"doRenderLayer"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$heldItem(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        if (WeaponHooks.heldItem(this.field_177206_a.func_177087_b(), entity, partialTicks)) {
            ci.cancel();
        }
    }

    @Inject(method={"doRenderLayer"}, at={@At(value="RETURN")})
    private void fv$heldItemEnd(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        WeaponHooks.heldItemEnd(this.field_177206_a.func_177087_b(), entity);
    }
}


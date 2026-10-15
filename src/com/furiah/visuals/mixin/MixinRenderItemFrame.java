/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType
 *  net.minecraft.client.renderer.entity.RenderItem
 *  net.minecraft.client.renderer.tileentity.RenderItemFrame
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.item.EntityItemFrame
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.weapons.WeaponHooks;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={RenderItemFrame.class})
public abstract class MixinRenderItemFrame {
    @Inject(method={"doRender(Lnet/minecraft/entity/item/EntityItemFrame;DDDFF)V"}, at={@At(value="HEAD")})
    private void fv$frameStart(EntityItemFrame entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        WeaponHooks.worldItemEntity((Entity)entity, partialTicks);
    }

    @Redirect(method={"renderItem"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/renderer/entity/RenderItem;renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/renderer/block/model/ItemCameraTransforms$TransformType;)V"))
    private void fv$frameItem(RenderItem renderer, ItemStack stack, ItemCameraTransforms.TransformType type) {
        if (!WeaponHooks.worldItem(stack, true)) {
            renderer.func_181564_a(stack, type);
        }
    }
}


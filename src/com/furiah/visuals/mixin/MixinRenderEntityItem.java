/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.RenderEntityItem
 *  net.minecraft.client.renderer.entity.RenderItem
 *  net.minecraft.client.resources.model.IBakedModel
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.weapons.WeaponHooks;
import net.minecraft.client.renderer.entity.RenderEntityItem;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={RenderEntityItem.class})
public abstract class MixinRenderEntityItem {
    @Inject(method={"doRender(Lnet/minecraft/entity/item/EntityItem;DDDFF)V"}, at={@At(value="HEAD")})
    private void fv$droppedStart(EntityItem entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        WeaponHooks.worldItemEntity((Entity)entity, partialTicks);
    }

    @Redirect(method={"doRender(Lnet/minecraft/entity/item/EntityItem;DDDFF)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/renderer/entity/RenderItem;renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/resources/model/IBakedModel;)V"))
    private void fv$droppedItem(RenderItem renderer, ItemStack stack, IBakedModel model) {
        if (!WeaponHooks.worldItem(stack, false)) {
            renderer.func_180454_a(stack, model);
        }
    }
}


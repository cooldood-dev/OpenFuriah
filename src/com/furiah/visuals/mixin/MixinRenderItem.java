/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.RenderItem
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.weapons.WeaponHooks;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={RenderItem.class})
public abstract class MixinRenderItem {
    @Shadow
    public float field_77023_b;

    @Inject(method={"renderItemAndEffectIntoGUI"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$icon(ItemStack stack, int x, int y, CallbackInfo ci) {
        if (WeaponHooks.icon(stack, x, y, this.field_77023_b)) {
            ci.cancel();
        }
    }

    @Inject(method={"renderItemIntoGUI"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$iconPlain(ItemStack stack, int x, int y, CallbackInfo ci) {
        if (WeaponHooks.icon(stack, x, y, this.field_77023_b)) {
            ci.cancel();
        }
    }
}


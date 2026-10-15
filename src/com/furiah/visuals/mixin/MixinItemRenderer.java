/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.ItemRenderer
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.weapons.WeaponHooks;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ItemRenderer.class})
public abstract class MixinItemRenderer {
    @Shadow
    private ItemStack field_78453_b;

    @Inject(method={"renderItemInFirstPerson"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$firstPerson(float partialTicks, CallbackInfo ci) {
        if (WeaponHooks.firstPerson(this.field_78453_b, partialTicks)) {
            ci.cancel();
        }
    }

    @Inject(method={"renderItemInFirstPerson"}, at={@At(value="RETURN")})
    private void fv$firstPersonEnd(float partialTicks, CallbackInfo ci) {
        WeaponHooks.firstPersonEnd(partialTicks);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.weapons.WeaponHooks;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Entity.class})
public abstract class MixinEntity {
    @Inject(method={"setAngles"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$turn(float yaw, float pitch, CallbackInfo ci) {
        if (WeaponHooks.turn(this, yaw, pitch)) {
            ci.cancel();
        }
    }
}


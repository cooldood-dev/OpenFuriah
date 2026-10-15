/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelPlayer
 *  net.minecraft.entity.Entity
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.weapons.WeaponHooks;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ModelPlayer.class})
public abstract class MixinModelPlayer {
    @Inject(method={"setRotationAngles"}, at={@At(value="TAIL")})
    private void fv$armPose(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity, CallbackInfo ci) {
        WeaponHooks.armPose((ModelPlayer)this, entity, limbSwing, limbSwingAmount, ageInTicks);
    }
}


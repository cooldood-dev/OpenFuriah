/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.RendererLivingEntity
 *  net.minecraft.entity.EntityLivingBase
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.ui.UiHooks;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={RendererLivingEntity.class})
public abstract class MixinRendererLivingEntity {
    @Inject(method={"renderName(Lnet/minecraft/entity/EntityLivingBase;DDD)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/renderer/GlStateManager;pushMatrix()V", ordinal=0)}, cancellable=true)
    private void fv$nametagSneak(EntityLivingBase entity, double x, double y, double z, CallbackInfo ci) {
        if (UiHooks.nametagSneaking((RendererLivingEntity)this, entity, x, y, z)) {
            ci.cancel();
        }
    }

    @Inject(method={"canRenderName(Lnet/minecraft/entity/EntityLivingBase;)Z"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$nametagOwn(EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
        Boolean show = UiHooks.nametagOwn(entity);
        if (show != null) {
            cir.setReturnValue(show);
        }
    }
}


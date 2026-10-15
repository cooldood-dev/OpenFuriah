/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.entity.Entity
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.kill.KillHooks;
import com.furiah.visuals.module.ui.UiHooks;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Render.class})
public abstract class MixinRender {
    @Inject(method={"doRenderShadowAndFire"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$hideShadow(Entity entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (KillHooks.hideShadow(entity)) {
            ci.cancel();
        }
    }

    @Inject(method={"renderLivingLabel"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$nametag(Entity entity, String str, double x, double y, double z, int maxDistance, CallbackInfo ci) {
        if (UiHooks.nametag((Render)this, entity, str, x, y, z, maxDistance)) {
            ci.cancel();
        }
    }
}


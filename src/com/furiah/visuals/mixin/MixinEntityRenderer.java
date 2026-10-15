/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.EntityRenderer
 *  net.minecraft.client.settings.GameSettings
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.biome.BiomeGenBase
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.misc.MiscHooks;
import com.furiah.visuals.render.post.PostChain;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={EntityRenderer.class})
public abstract class MixinEntityRenderer {
    @ModifyConstant(method={"hurtCameraEffect"}, constant={@Constant(floatValue=14.0f)})
    private float fv$hurtShake(float tilt) {
        return MiscHooks.hurtShake(tilt);
    }

    @Inject(method={"renderWorldPass"}, at={@At(value="INVOKE", shift=At.Shift.AFTER, remap=false, target="Lnet/minecraftforge/client/ForgeHooksClient;dispatchRenderLast(Lnet/minecraft/client/renderer/RenderGlobal;F)V")})
    private void fv$beforeHand(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
        PostChain.beforeHandHook(pass);
    }

    @Inject(method={"updateCameraAndRender"}, at={@At(value="INVOKE_STRING", target="Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V", args={"ldc=gui"})})
    private void fv$beforeHud(float partialTicks, long nanoTime, CallbackInfo ci) {
        PostChain.beforeHudHook(partialTicks);
    }

    @Inject(method={"updateCameraAndRender"}, at={@At(value="INVOKE", shift=At.Shift.AFTER, target="Lnet/minecraft/client/gui/GuiIngame;renderGameOverlay(F)V")})
    private void fv$afterHud(float partialTicks, long nanoTime, CallbackInfo ci) {
        PostChain.afterHudHook();
    }

    @Inject(method={"updateLightmap"}, at={@At(value="HEAD")})
    private void fv$lightmapStart(float partialTicks, CallbackInfo ci) {
        MiscHooks.lightmapStart((EntityRenderer)this);
    }

    @Redirect(method={"updateLightmap"}, at=@At(value="FIELD", opcode=180, target="Lnet/minecraft/client/settings/GameSettings;gammaSetting:F"))
    private float fv$gamma(GameSettings settings) {
        return MiscHooks.gamma(settings.field_74333_Y);
    }

    @Inject(method={"updateLightmap"}, at={@At(value="RETURN")})
    private void fv$lightmapEnd(float partialTicks, CallbackInfo ci) {
        MiscHooks.lightmapEnd();
    }

    @Redirect(method={"renderRainSnow"}, at=@At(value="INVOKE", target="Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(Lnet/minecraft/util/BlockPos;)F"))
    private float fv$snowFall(BiomeGenBase biome, BlockPos pos) {
        return MiscHooks.temperature(biome, pos);
    }

    @Redirect(method={"addRainParticles"}, at=@At(value="INVOKE", target="Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(Lnet/minecraft/util/BlockPos;)F"))
    private float fv$snowSplash(BiomeGenBase biome, BlockPos pos) {
        return MiscHooks.temperature(biome, pos);
    }
}


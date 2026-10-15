/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraftforge.client.GuiIngameForge
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.ui.UiHooks;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.GuiIngameForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GuiIngameForge.class})
public abstract class MixinGuiIngameForge {
    @Inject(method={"renderToolHightlight"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private void fv$itemName(ScaledResolution res, CallbackInfo ci) {
        if (UiHooks.itemName(res)) {
            ci.cancel();
        }
    }

    @ModifyVariable(method={"renderRecordOverlay"}, at=@At(value="HEAD"), ordinal=1, argsOnly=true, remap=false)
    private int fv$actionBar(int height) {
        return UiHooks.actionBarHeight(height);
    }
}


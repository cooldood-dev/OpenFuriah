/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiIngame
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.scoreboard.ScoreObjective
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.ui.UiHooks;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.ScoreObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GuiIngame.class})
public abstract class MixinGuiIngame {
    @Inject(method={"renderScoreboard"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$scoreboard(ScoreObjective objective, ScaledResolution resolution, CallbackInfo ci) {
        if (UiHooks.scoreboard(objective, resolution)) {
            ci.cancel();
        }
    }
}


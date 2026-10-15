/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiNewChat
 *  net.minecraft.util.IChatComponent
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.ui.UiHooks;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={GuiNewChat.class})
public abstract class MixinGuiNewChat {
    @Inject(method={"drawChat"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$chatDraw(int updateCounter, CallbackInfo ci) {
        if (UiHooks.chatDraw((GuiNewChat)this, updateCounter)) {
            ci.cancel();
        }
    }

    @Inject(method={"getChatComponent"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$chatHit(int mouseX, int mouseY, CallbackInfoReturnable<IChatComponent> cir) {
        if (UiHooks.chatAnswersHits()) {
            cir.setReturnValue(UiHooks.chatHit((GuiNewChat)this, mouseX, mouseY));
        }
    }

    @Inject(method={"scroll"}, at={@At(value="HEAD")})
    private void fv$chatScroll(int amount, CallbackInfo ci) {
        UiHooks.chatScroll(amount);
    }

    @Inject(method={"resetScroll"}, at={@At(value="HEAD")})
    private void fv$chatResetScroll(CallbackInfo ci) {
        UiHooks.chatResetScroll();
    }

    @Inject(method={"setChatLine"}, at={@At(value="HEAD")})
    private void fv$chatLineStart(IChatComponent component, int id, int updateCounter, boolean displayOnly, CallbackInfo ci) {
        UiHooks.chatSettingLine(true);
    }

    @Inject(method={"setChatLine"}, at={@At(value="RETURN")})
    private void fv$chatLineEnd(IChatComponent component, int id, int updateCounter, boolean displayOnly, CallbackInfo ci) {
        UiHooks.chatSettingLine(false);
    }
}


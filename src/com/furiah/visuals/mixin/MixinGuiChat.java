/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.GuiTextField
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.ui.UiHooks;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GuiChat.class})
public abstract class MixinGuiChat
extends GuiScreen {
    @Shadow
    protected GuiTextField field_146415_a;

    @Inject(method={"initGui"}, at={@At(value="RETURN")})
    private void fv$chatInit(CallbackInfo ci) {
        GuiTextField moved = UiHooks.chatInit((GuiChat)this, this.field_146415_a, this.field_146294_l, this.field_146295_m);
        if (moved != null) {
            this.field_146415_a = moved;
        }
    }

    @Inject(method={"drawScreen"}, at={@At(value="HEAD")})
    private void fv$chatInput(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        GuiTextField swapped = UiHooks.chatInput((GuiChat)this, this.field_146415_a, this.field_146294_l, this.field_146295_m, this.field_146292_n);
        if (swapped != null) {
            this.field_146415_a = swapped;
        }
    }

    @ModifyArg(method={"drawScreen"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/GuiChat;drawRect(IIIII)V"), index=4)
    private int fv$chatInputBg(int color) {
        return UiHooks.chatInputBackground((GuiChat)this, this.field_146415_a, color);
    }

    @Inject(method={"drawScreen"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/GuiTextField;drawTextBox()V")})
    private void fv$chatTextBefore(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        UiHooks.chatText((GuiChat)this, this.field_146415_a, true);
    }

    @Inject(method={"drawScreen"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/GuiTextField;drawTextBox()V", shift=At.Shift.AFTER)})
    private void fv$chatTextAfter(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        UiHooks.chatText((GuiChat)this, this.field_146415_a, false);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiTextField
 */
package com.furiah.visuals.mixin;

import net.minecraft.client.gui.GuiTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={GuiTextField.class})
public interface AccessorGuiTextField {
    @Accessor(value="cursorCounter")
    public int getFvCursorCounter();

    @Accessor(value="cursorCounter")
    public void setFvCursorCounter(int var1);

    @Accessor(value="lineScrollOffset")
    public int getFvLineScrollOffset();

    @Accessor(value="enabledColor")
    public int getFvEnabledColor();

    @Accessor(value="enabledColor")
    public void setFvEnabledColor(int var1);
}


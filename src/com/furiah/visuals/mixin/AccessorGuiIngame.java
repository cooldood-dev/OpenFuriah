/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiIngame
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.mixin;

import net.minecraft.client.gui.GuiIngame;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={GuiIngame.class})
public interface AccessorGuiIngame {
    @Accessor(value="remainingHighlightTicks")
    public int getFvRemainingHighlightTicks();

    @Accessor(value="highlightingItemStack")
    public ItemStack getFvHighlightingItemStack();
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

public interface HudEditor {
    public static boolean isOpen() {
        return HudEditor.is(Minecraft.func_71410_x().field_71462_r);
    }

    public static boolean is(GuiScreen screen) {
        return screen instanceof HudEditor;
    }

    public static boolean dragging(Object element) {
        GuiScreen s = Minecraft.func_71410_x().field_71462_r;
        return s instanceof HudEditor && ((HudEditor)s).isDragging(element);
    }

    public boolean isDragging(Object var1);
}


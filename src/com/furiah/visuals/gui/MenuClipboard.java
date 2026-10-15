/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.google.gson.JsonParser;
import net.minecraft.client.gui.GuiScreen;

public final class MenuClipboard {
    private static Setting source;
    private static String value;

    private MenuClipboard() {
    }

    public static void copy(Setting s) {
        source = s;
        value = String.valueOf(s.toJson());
        if (s instanceof ColorSetting) {
            GuiScreen.func_146275_d((String)ColorUtil.toHex(((ColorSetting)s).getColorA()));
        } else if (s instanceof SliderSetting) {
            GuiScreen.func_146275_d((String)((SliderSetting)s).format());
        }
    }

    public static boolean canPaste(Setting s) {
        if (value == null || source == null || s == null || source.getClass() != s.getClass()) {
            return false;
        }
        return !(s instanceof ModeSetting) || ((ModeSetting)source).getType() == ((ModeSetting)s).getType();
    }

    public static boolean paste(Setting s) {
        if (!MenuClipboard.canPaste(s)) {
            return false;
        }
        s.fromJson(new JsonParser().parse(value));
        return true;
    }

    public static String describe() {
        return source == null ? null : source.getLabel();
    }
}


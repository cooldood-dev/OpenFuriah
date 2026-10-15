/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonNull
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.I18n
 *  net.minecraft.client.settings.GameSettings
 *  net.minecraft.client.settings.KeyBinding
 */
package com.furiah.visuals.setting;

import com.furiah.visuals.gui.widget.KeyBindWidget;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

public final class KeyBindSetting
extends Setting
implements HasWidget {
    private final Supplier<KeyBinding> binding;

    public KeyBindSetting(String id, String name, String description, Supplier<KeyBinding> binding) {
        super(id, name, description);
        this.binding = binding;
        this.personal();
    }

    public KeyBinding binding() {
        return this.binding.get();
    }

    public int getKeyCode() {
        KeyBinding kb = this.binding.get();
        return kb == null ? 0 : kb.func_151463_i();
    }

    public void set(int keyCode) {
        KeyBinding kb = this.binding.get();
        if (kb == null || kb.func_151463_i() == keyCode) {
            return;
        }
        Minecraft.func_71410_x().field_71474_y.func_151440_a(kb, keyCode);
        KeyBinding.func_74508_b();
        this.fireChanged();
    }

    public String keyName() {
        int code = this.getKeyCode();
        return code == 0 ? "None" : GameSettings.func_74298_c((int)code);
    }

    public String conflict() {
        KeyBinding kb = this.binding.get();
        int code = this.getKeyCode();
        if (kb == null || code == 0) {
            return null;
        }
        for (KeyBinding other : Minecraft.func_71410_x().field_71474_y.field_74324_K) {
            if (other == kb || other.func_151463_i() != code) continue;
            return I18n.func_135052_a((String)other.func_151464_g(), (Object[])new Object[0]);
        }
        return null;
    }

    @Override
    public Widget createWidget() {
        return new KeyBindWidget(this);
    }

    @Override
    public boolean isSaved() {
        return false;
    }

    @Override
    public void reset() {
        KeyBinding kb = this.binding.get();
        if (kb != null) {
            this.set(kb.func_151469_h());
        }
    }

    @Override
    public JsonElement toJson() {
        return JsonNull.INSTANCE;
    }

    @Override
    public void fromJson(JsonElement json) {
    }
}


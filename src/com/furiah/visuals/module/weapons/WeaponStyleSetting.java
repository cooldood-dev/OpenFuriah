/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.StylePickerWidget;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ModeSetting;

public final class WeaponStyleSetting
extends ModeSetting<WeaponOptions.WeaponStyle>
implements HasWidget {
    private final WeaponsModule module;

    WeaponStyleSetting(WeaponsModule module, String id, String name, String description) {
        super(id, name, description, WeaponOptions.WeaponStyle.class, WeaponOptions.WeaponStyle.HD);
        this.module = module;
    }

    @Override
    public Widget createWidget() {
        return new StylePickerWidget(this.module, this);
    }
}


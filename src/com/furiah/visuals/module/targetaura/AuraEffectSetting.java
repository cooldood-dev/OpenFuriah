/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.targetaura;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.targetaura.AuraCardsWidget;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ModeSetting;

final class AuraEffectSetting
extends ModeSetting<EffectType>
implements HasWidget {
    private final TargetAuraModule module;

    AuraEffectSetting(TargetAuraModule module) {
        super("effect", "Effect", "The look of the aura.", EffectType.class, EffectType.ORBIT_RINGS);
        this.module = module;
        this.style(ModeSetting.Style.CARDS);
    }

    @Override
    public Widget createWidget() {
        return new AuraCardsWidget(this.module);
    }
}


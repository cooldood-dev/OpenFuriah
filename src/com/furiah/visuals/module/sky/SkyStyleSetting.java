/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.sky;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.sky.SkyCardsWidget;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ModeSetting;

public final class SkyStyleSetting
extends ModeSetting<SkyStyle>
implements HasWidget {
    private final SkyModule module;

    SkyStyleSetting(SkyModule module) {
        super("style", "Sky", "The sky you see: click a card (it crossfades in).", SkyStyle.class, SkyStyle.MOLTEN_MARBLE);
        this.module = module;
        this.style(ModeSetting.Style.CARDS);
    }

    @Override
    public Widget createWidget() {
        return new SkyCardsWidget(this.module, this);
    }
}


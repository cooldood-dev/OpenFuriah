/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.ui.crosshair.CrosshairCardsWidget;
import com.furiah.visuals.module.ui.crosshair.CrosshairElement;
import com.furiah.visuals.module.ui.crosshair.CrosshairStyle;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ModeSetting;

final class CrosshairStyleSetting
extends ModeSetting<CrosshairStyle>
implements HasWidget {
    private final CrosshairElement element;

    CrosshairStyleSetting(CrosshairElement element) {
        super("crosshair.style", "Style", "What the crosshair looks like: click a card.", CrosshairStyle.class, CrosshairStyle.CLASSIC);
        this.element = element;
        this.style(ModeSetting.Style.CARDS);
    }

    @Override
    public Widget createWidget() {
        return new CrosshairCardsWidget(this.element, this);
    }
}


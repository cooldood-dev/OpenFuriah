/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.trails.TrailCardsWidget;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ModeSetting;

final class TrailStyleSetting
extends ModeSetting<TrailStyle>
implements HasWidget {
    private final TrailsModule module;

    TrailStyleSetting(TrailsModule module) {
        super("style", "Style", "The look of the trail: click a card for its settings (with Combine Styles, its switch runs it).", TrailStyle.class, TrailStyle.RIBBON);
        this.module = module;
        this.style(ModeSetting.Style.CARDS);
    }

    @Override
    public Widget createWidget() {
        return new TrailCardsWidget(this.module);
    }
}


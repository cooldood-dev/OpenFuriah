/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ui;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.setting.WidgetSetting;
import java.util.function.Supplier;

final class UiRow
extends WidgetSetting {
    private final Supplier<Widget> widget;

    UiRow(String id, String name, String description, Supplier<Widget> widget) {
        super(id, name, description);
        this.widget = widget;
    }

    @Override
    public Widget createWidget() {
        Widget w = this.widget.get();
        if (w instanceof RowWidget) {
            ((RowWidget)w).row = this;
        }
        return w;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.setting.WidgetSetting;
import java.util.function.Supplier;

final class PageRow
extends WidgetSetting {
    private final Supplier<Widget> widget;

    PageRow(String id, String name, String description, Supplier<Widget> widget) {
        super(id, name, description);
        this.widget = widget;
    }

    @Override
    public boolean showInMenu() {
        return true;
    }

    @Override
    public Widget createWidget() {
        return this.widget.get();
    }
}


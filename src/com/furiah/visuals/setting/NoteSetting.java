/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.setting;

import com.furiah.visuals.gui.widget.NoteWidget;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.setting.WidgetSetting;

public final class NoteSetting
extends WidgetSetting {
    public NoteSetting(String id, String text) {
        super(id, "", text);
    }

    @Override
    public Widget createWidget() {
        return new NoteWidget(this);
    }
}


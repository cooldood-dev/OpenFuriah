/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ui;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.setting.Setting;

public abstract class RowWidget
extends Widget {
    public Setting row;

    @Override
    public boolean isVisible() {
        return this.row == null || this.row.isVisible();
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.AppListWidget;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.StringListSetting;
import java.util.Locale;

final class AppListSetting
extends StringListSetting
implements HasWidget {
    static final String SYSTEM_SOUNDS = "@system";
    private final WaterMarkModule wm;
    private final boolean ignored;

    AppListSetting(WaterMarkModule wm, String id, String name, String description, boolean ignored, String ... defaults) {
        super(id, name, description, defaults);
        this.wm = wm;
        this.ignored = ignored;
    }

    boolean isIgnoredList() {
        return this.ignored;
    }

    @Override
    public boolean showInMenu() {
        return true;
    }

    @Override
    public Widget createWidget() {
        return new AppListWidget(this.wm, this);
    }

    static String label(String entry) {
        return SYSTEM_SOUNDS.equals(entry) ? "Windows system sounds" : entry;
    }

    static String normalize(String typed) {
        String s = typed.trim();
        if (s.isEmpty() || SYSTEM_SOUNDS.equals(s)) {
            return s;
        }
        return s.toLowerCase(Locale.ROOT).endsWith(".exe") ? s : s + ".exe";
    }
}


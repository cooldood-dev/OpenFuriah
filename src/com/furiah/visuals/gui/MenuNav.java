/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.gui.layout.SectionLayouts;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.SettingStyle;

public final class MenuNav {
    static Host host;

    private MenuNav() {
    }

    public static boolean hasPage(Module m, String key) {
        return SectionLayouts.of(m).page(key) != null;
    }

    public static boolean openPage(Module m, String key) {
        return host != null && host.openPage(m, key);
    }

    public static boolean openStylePage(Module m, SettingStyle style) {
        return host != null && host.openStylePage(m, style);
    }

    static interface Host {
        public boolean openPage(Module var1, String var2);

        public boolean openStylePage(Module var1, SettingStyle var2);
    }
}


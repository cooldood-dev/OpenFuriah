/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.web;

import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.web.WebValues;

public final class WebKeys {
    public static final String GENERAL = "settings.";
    public static final String ACTIVE = "active";

    private WebKeys() {
    }

    public static String section(Module m) {
        return WebValues.id(m.getId());
    }

    public static String key(Module m, Setting s) {
        return (m == null ? GENERAL : WebKeys.section(m) + ".") + s.getId();
    }
}


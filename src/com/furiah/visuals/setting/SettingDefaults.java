/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.setting;

import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.IdentityHashMap;
import java.util.Map;

public final class SettingDefaults {
    private static final Map<Setting, JsonElement> DEFAULTS = new IdentityHashMap<Setting, JsonElement>();

    private SettingDefaults() {
    }

    public static void capture(Iterable<? extends Setting> settings) {
        for (Setting setting : settings) {
            try {
                JsonElement json = setting.toJson();
                if (json == null) continue;
                DEFAULTS.put(setting, json);
            }
            catch (RuntimeException runtimeException) {}
        }
    }

    public static boolean known(Setting s) {
        return DEFAULTS.containsKey(s);
    }

    public static JsonElement get(Setting s) {
        JsonElement d = DEFAULTS.get(s);
        return d == null ? null : new JsonParser().parse(d.toString());
    }

    public static boolean isDefault(Setting s) {
        JsonElement d = DEFAULTS.get(s);
        if (d == null) {
            return true;
        }
        try {
            return d.equals(s.toJson());
        }
        catch (RuntimeException e) {
            return true;
        }
    }
}


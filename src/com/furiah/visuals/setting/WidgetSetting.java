/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonNull
 */
package com.furiah.visuals.setting;

import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;

public abstract class WidgetSetting
extends Setting
implements HasWidget {
    protected WidgetSetting(String id, String name, String description) {
        super(id, name, description);
    }

    @Override
    public boolean isSaved() {
        return false;
    }

    @Override
    public void reset() {
    }

    @Override
    public JsonElement toJson() {
        return JsonNull.INSTANCE;
    }

    @Override
    public void fromJson(JsonElement json) {
    }
}


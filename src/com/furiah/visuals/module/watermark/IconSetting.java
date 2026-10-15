/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.IconPickerWidget;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.setting.Choices;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class IconSetting
extends Setting
implements HasWidget,
Choices {
    private final IslandIcons.Icon[] choices;
    private final IslandIcons.Icon defaultIcon;
    private final Map<IslandIcons.Icon, String> tips = new EnumMap<IslandIcons.Icon, String>(IslandIcons.Icon.class);
    private IslandIcons.Icon value;

    IconSetting(String id, String name, String description, IslandIcons.Icon defaultIcon, IslandIcons.Icon ... choices) {
        super(id, name, description);
        this.choices = choices;
        this.defaultIcon = defaultIcon;
        this.value = defaultIcon;
    }

    IconSetting tip(IslandIcons.Icon icon, String text) {
        this.tips.put(icon, text);
        return this;
    }

    IslandIcons.Icon get() {
        return this.value;
    }

    void set(IslandIcons.Icon icon) {
        if (icon != this.value && (icon == null || this.allows(icon))) {
            this.value = icon;
            this.fireChanged();
        }
    }

    IslandIcons.Icon[] icons() {
        return this.choices;
    }

    @Override
    public List<String[]> choices() {
        ArrayList<String[]> out = new ArrayList<String[]>();
        out.add(new String[]{"NONE", "No icon"});
        for (IslandIcons.Icon c : this.choices) {
            out.add(new String[]{c.name(), ModeSetting.displayName(c)});
        }
        return out;
    }

    private boolean allows(IslandIcons.Icon icon) {
        for (IslandIcons.Icon c : this.choices) {
            if (c != icon) continue;
            return true;
        }
        return false;
    }

    String describe(IslandIcons.Icon icon) {
        if (icon == null) {
            return "No icon";
        }
        String tip = this.tips.get((Object)icon);
        return tip != null ? tip : ModeSetting.displayName(icon);
    }

    @Override
    public Widget createWidget() {
        return new IconPickerWidget(this);
    }

    @Override
    public void reset() {
        this.set(this.defaultIcon);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value == null ? "NONE" : this.value.name());
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json == null || !json.isJsonPrimitive()) {
            return;
        }
        String name = json.getAsString();
        if ("NONE".equalsIgnoreCase(name)) {
            this.set(null);
            return;
        }
        for (IslandIcons.Icon c : this.choices) {
            if (!c.name().equalsIgnoreCase(name)) continue;
            this.set(c);
            return;
        }
    }
}


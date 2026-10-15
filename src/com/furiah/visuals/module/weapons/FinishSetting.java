/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.FinishWidget;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.setting.Choices;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class FinishSetting
extends Setting
implements HasWidget,
Choices {
    private final List<WeaponOptions.Finish> options;
    private final WeaponOptions.Finish defaultValue;
    private WeaponOptions.Finish value;

    FinishSetting(String id, String name, String description, List<String> finishes, String start) {
        super(id, name, description);
        ArrayList<WeaponOptions.Finish> list = new ArrayList<WeaponOptions.Finish>();
        for (String s : finishes) {
            WeaponOptions.Finish f = WeaponOptions.Finish.of(s);
            if (f == null || f == WeaponOptions.Finish.CUSTOM || list.contains(f)) continue;
            list.add(f);
        }
        if (list.isEmpty()) {
            list.add(WeaponOptions.Finish.STEEL_POLISHED);
        }
        list.add(WeaponOptions.Finish.CUSTOM);
        this.options = Collections.unmodifiableList(list);
        WeaponOptions.Finish d = WeaponOptions.Finish.of(start);
        this.value = this.defaultValue = d != null && list.contains(d) ? d : (WeaponOptions.Finish)list.get(0);
    }

    public List<WeaponOptions.Finish> options() {
        return this.options;
    }

    @Override
    public List<String[]> choices() {
        ArrayList<String[]> out = new ArrayList<String[]>();
        for (WeaponOptions.Finish f : this.options) {
            out.add(new String[]{f.name(), ModeSetting.displayName(f)});
        }
        return out;
    }

    public WeaponOptions.Finish get() {
        return this.value;
    }

    public WeaponOptions.Finish getDefault() {
        return this.defaultValue;
    }

    public void set(WeaponOptions.Finish f) {
        if (f != null && f != this.value && this.options.contains(f)) {
            this.value = f;
            this.fireChanged();
        }
    }

    @Override
    public boolean showInMenu() {
        return true;
    }

    @Override
    public Widget createWidget() {
        return new FinishWidget(this);
    }

    @Override
    public void reset() {
        this.set(this.defaultValue);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value.name());
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            this.set(WeaponOptions.Finish.of(json.getAsString()));
        }
    }
}


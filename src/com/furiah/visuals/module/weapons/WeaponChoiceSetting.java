/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.WeaponChoiceWidget;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.setting.Choices;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;

public final class WeaponChoiceSetting
extends Setting
implements HasWidget,
Choices {
    public static final String SAME = "same";
    private final String defaultValue;
    private String value;
    WeaponsModule module;
    WeaponDef def;

    WeaponChoiceSetting(String id, String name, String description, String defaultValue) {
        super(id, name, description);
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String get() {
        return this.value;
    }

    public void set(String v) {
        if (v != null && !v.equals(this.value)) {
            this.value = v;
            this.fireChanged();
        }
    }

    @Override
    public List<String[]> choices() {
        ArrayList<String[]> out = new ArrayList<String[]>();
        out.add(new String[]{SAME, "Same as the right hand"});
        if (this.module != null) {
            for (WeaponDef d : this.module.cardWeapons()) {
                if (d.twoHanded) continue;
                out.add(new String[]{d.id, d.name});
            }
        }
        return out;
    }

    @Override
    public boolean showInMenu() {
        return true;
    }

    @Override
    public Widget createWidget() {
        return new WeaponChoiceWidget(this.module, this, this.def);
    }

    @Override
    public void reset() {
        this.set(this.defaultValue);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value);
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            this.set(json.getAsString());
        }
    }
}


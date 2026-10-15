/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.layout;

import com.furiah.visuals.gui.layout.LayoutGroup;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import java.util.ArrayList;
import java.util.List;

public final class LayoutPage {
    public final String key;
    public final String title;
    public final LayoutPage parent;
    public final SettingStyle style;
    public final BooleanSetting styleSwitch;
    public final String description;
    public final MiniSection tab;
    public final List<LayoutGroup> groups = new ArrayList<LayoutGroup>();
    boolean headerless;

    LayoutPage(String key, String title, LayoutPage parent, SettingStyle style, BooleanSetting styleSwitch, String description) {
        this(key, title, parent, style, styleSwitch, description, null);
    }

    LayoutPage(String key, String title, LayoutPage parent, SettingStyle style, BooleanSetting styleSwitch, String description, MiniSection tab) {
        this.key = key;
        this.title = title;
        this.parent = parent;
        this.style = style;
        this.styleSwitch = styleSwitch;
        this.description = description;
        this.tab = tab;
    }

    public boolean isSection() {
        return this.parent == null;
    }

    public boolean isTab() {
        return this.tab != null;
    }

    public LayoutPage tabPage() {
        LayoutPage p = this;
        while (p != null) {
            if (p.tab != null) {
                return p;
            }
            p = p.parent;
        }
        return null;
    }

    public String path() {
        if (this.parent == null) {
            return null;
        }
        String up = this.parent.path();
        return up == null ? this.title : up + " \u203a " + this.title;
    }

    public List<Setting> settings() {
        ArrayList<Setting> out = new ArrayList<Setting>();
        for (LayoutGroup g : this.groups) {
            out.addAll(g.members());
        }
        return out;
    }

    public int count() {
        return this.settings().size();
    }

    public String toString() {
        return this.key.isEmpty() ? "(section)" : this.key;
    }
}


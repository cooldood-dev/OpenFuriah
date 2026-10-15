/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.setting;

public interface SettingStyle {
    public String styleName();

    public boolean isShown();

    public boolean isActive();

    public boolean isMultiple();

    public void show();

    default public String kind() {
        return "style";
    }

    default public String kinds() {
        return "styles";
    }

    default public String searchGroup(String group) {
        return group;
    }

    default public boolean foundElsewhereByNameOnly() {
        return false;
    }

    default public float slideOffset(boolean shown, float appear) {
        return 0.0f;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.WaterMarkModule;

final class SettingsItem
extends IslandItem {
    SettingsItem(WaterMarkModule wm) {
        super(wm, "settings", "Settings \u2699", "The gear: quick settings in the island (click it with chat open).", IslandIcons.Icon.GEAR);
    }

    @Override
    float measure(IslandDraw d, IslandStyle s) {
        return s.icon;
    }

    @Override
    void draw(IslandDraw d, IslandStyle s, float x, float cy) {
        int color;
        boolean open = this.wm.isSettingsViewOpen();
        int accent = s.accentAt(x + s.icon / 2.0f);
        int n = color = open ? accent : s.dim;
        if (open) {
            d.glow(x + s.icon / 2.0f, cy, s.icon * 2.6f, accent & 0xFFFFFF | 0x40000000);
        }
        d.icon(IslandIcons.Icon.GEAR, x, cy - s.icon / 2.0f, s.icon, color);
    }

    @Override
    boolean hit(float mx, float my, float x, float cy, IslandStyle s, IslandItem.Hit hit) {
        hit.set(this, x - s.pad, cy - s.height / 2.0f, s.icon + s.pad * 2.0f, s.height, 1, this.wm.isSettingsViewOpen() ? "Back to the island" : "Quick settings", true);
        return true;
    }

    @Override
    void click(IslandItem.Hit hit, float mx, float my) {
        this.wm.toggleSettingsView();
    }
}


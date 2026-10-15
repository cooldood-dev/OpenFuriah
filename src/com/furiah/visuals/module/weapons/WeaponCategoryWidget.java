/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.ChipRow;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

final class WeaponCategoryWidget
extends Widget {
    static final WeaponDef.Category[] CATEGORIES = new WeaponDef.Category[]{null, WeaponDef.Category.KNIVES, WeaponDef.Category.SWORDS, WeaponDef.Category.POLEARMS, WeaponDef.Category.AXES_HAMMERS, WeaponDef.Category.BOWS, WeaponDef.Category.MODERN, WeaponDef.Category.MAGIC, WeaponDef.Category.IMPORTED};
    private final WeaponsModule module;
    private final ChipRow chips = new ChipRow();
    private final String[] labels = new String[CATEGORIES.length];
    private final boolean[] selected = new boolean[CATEGORIES.length];
    private final boolean[] enabled = new boolean[CATEGORIES.length];

    WeaponCategoryWidget(WeaponsModule module) {
        this.module = module;
        for (int i = 0; i < CATEGORIES.length; ++i) {
            this.labels[i] = CATEGORIES[i] == null ? "All" : WeaponCategoryWidget.CATEGORIES[i].displayName;
        }
    }

    @Override
    public float height() {
        this.chips.layout(this.x, this.y + 2.0f, this.w, this.labels, null);
        return this.chips.height + 8.0f;
    }

    @Override
    public boolean isVisible() {
        return !this.module.editing();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.chips.layout(this.x, this.y + 2.0f, this.w, this.labels, null);
        for (int i = 0; i < CATEGORIES.length; ++i) {
            this.selected[i] = CATEGORIES[i] == this.module.category;
            this.enabled[i] = CATEGORIES[i] == null || this.module.countIn(CATEGORIES[i]) > 0;
        }
        this.chips.draw(this.labels, this.selected, this.enabled, null, mx, my, dt, accent);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            return false;
        }
        int i = this.chips.at(mx, my);
        if (i >= 0) {
            if (CATEGORIES[i] != null && this.module.countIn(CATEGORIES[i]) == 0) {
                ModSounds.gui(Sfx.ERROR);
            } else if (this.module.category != CATEGORIES[i]) {
                this.module.category = CATEGORIES[i];
                ModSounds.gui(Sfx.SELECT);
            }
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        int i = this.chips.at(mx, my);
        if (i < 0) {
            return null;
        }
        WeaponDef.Category c = CATEGORIES[i];
        if (c == null) {
            return "Every weapon";
        }
        int n = this.module.countIn(c);
        if (n == 0) {
            return c == WeaponDef.Category.IMPORTED ? "No imported weapons yet: import one under Import" : "No weapons here";
        }
        String what = n + (n == 1 ? " weapon" : " weapons") + " (Vanilla stays first)";
        return c == WeaponDef.Category.BOWS ? what + ". Bows only replace bows" : what;
    }
}


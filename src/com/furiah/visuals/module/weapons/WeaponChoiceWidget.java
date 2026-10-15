/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.ChipRow;
import com.furiah.visuals.module.weapons.WeaponChoiceSetting;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;

final class WeaponChoiceWidget
extends Widget {
    private final WeaponsModule module;
    private final WeaponChoiceSetting setting;
    private final WeaponDef owner;
    private final ChipRow chips = new ChipRow();
    private final List<String> ids = new ArrayList<String>();
    private String[] labels = new String[0];
    private boolean[] selected = new boolean[0];
    private int version = -1;

    WeaponChoiceWidget(WeaponsModule module, WeaponChoiceSetting setting, WeaponDef owner) {
        this.module = module;
        this.setting = setting;
        this.owner = owner;
    }

    private void refresh() {
        if (this.version == this.module.library.version()) {
            return;
        }
        this.version = this.module.library.version();
        this.ids.clear();
        ArrayList<String> names = new ArrayList<String>();
        this.ids.add("same");
        names.add("Same, Mirrored");
        for (WeaponDef d : this.module.library.all()) {
            if (d == this.owner || d.twoHanded) continue;
            this.ids.add(d.id);
            names.add(d.name);
        }
        this.labels = names.toArray(new String[0]);
        this.selected = new boolean[this.labels.length];
    }

    @Override
    public float height() {
        this.refresh();
        this.chips.layout(this.x, this.y + 22.0f, this.w, this.labels, null);
        return 22.0f + this.chips.height + 6.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.refresh();
        this.chips.layout(this.x, this.y + 22.0f, this.w, this.labels, null);
        boolean usable = !this.owner.twoHanded;
        Ui.pushAlpha(usable ? 1.0f : 0.45f);
        Ui.text(this.setting.getName(), this.x, this.y + 4.0f, 10.0f, Theme.TEXT);
        String current = this.setting.get();
        for (int i = 0; i < this.ids.size(); ++i) {
            this.selected[i] = this.ids.get(i).equals(current);
        }
        this.chips.draw(this.labels, this.selected, null, null, usable ? mx : -1.0f, usable ? my : -1.0f, dt, accent);
        Ui.popAlpha();
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            return false;
        }
        if (this.owner.twoHanded) {
            ModSounds.gui(Sfx.ERROR);
            return true;
        }
        int i = this.chips.at(mx, my);
        if (i >= 0) {
            this.setting.set(this.ids.get(i));
            ModSounds.gui(Sfx.SELECT);
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        if (this.owner.isBow()) {
            return "Not for bows: a bow takes both hands, one on the bow and one on the string";
        }
        if (this.owner.twoHanded) {
            return this.owner.name + " is two-handed: it stays in both hands when Dual Wield is on";
        }
        return this.setting.getDescription();
    }
}


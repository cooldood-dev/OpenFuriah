/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.web;

import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.web.WebSchema;
import com.furiah.visuals.web.WebValues;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class WebStyles {
    private WebStyles() {
    }

    static ModeSetting<?> picker(Module m, Object tab, List<Setting> settings) {
        for (Setting s : settings) {
            if (!(s instanceof ModeSetting) || s.getOwner() != tab || !(m instanceof AmbienceModule ? s.getId().equals("editing") : ((ModeSetting)s).getStyle() == ModeSetting.Style.CARDS)) continue;
            return (ModeSetting)s;
        }
        return null;
    }

    public static List<Card> cards(Module m) {
        ArrayList<Card> out = new ArrayList<Card>();
        if (m instanceof WeaponsModule) {
            for (WeaponDef d : ((WeaponsModule)m).cardWeapons()) {
                out.add(new Card(WebValues.id(d.id), d.name, null, d.id));
            }
            return out;
        }
        ModeSetting<?> pick = WebStyles.picker(m, null, m.getSettings());
        if (pick == null) {
            return Collections.emptyList();
        }
        for (Enum c : pick.getValues()) {
            out.add(new Card(WebValues.id(c.name()), ModeSetting.displayName(c), c, null));
        }
        return out;
    }

    public static void select(Module m, Card c) {
        ModeSetting<?> pick;
        ModeSetting<?> modeSetting = pick = c.choice == null ? null : WebStyles.picker(m, null, m.getSettings());
        if (pick == null) {
            return;
        }
        pick.setIndex(c.choice.ordinal());
        if (m instanceof TrailsModule || m instanceof AmbienceModule) {
            for (Enum v : pick.getValues()) {
                BooleanSetting sw = WebSchema.styleSwitch(m, v);
                if (sw == null) continue;
                sw.set(v == c.choice);
            }
        }
    }

    public static final class Card {
        public final String id;
        public final String label;
        public final Enum<?> choice;
        public final String weapon;

        Card(String id, String label, Enum<?> choice, String weapon) {
            this.id = id;
            this.label = label;
            this.choice = choice;
            this.weapon = weapon;
        }
    }
}


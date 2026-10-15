/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.module.weapons.WheelSlotsWidget;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class WheelSlotsSetting
extends Setting
implements HasWidget {
    static final int MAX = 48;
    private static final String[] DEFAULTS = new String[]{"vanilla", "tactical_bayonet", "dagger", "katana", "scythe", "halberd", "chainsaw", "photon_edge"};
    private final WeaponsModule module;
    private final List<Slot> slots = new ArrayList<Slot>();
    private int version;

    WheelSlotsSetting(WeaponsModule module) {
        super("wheel.slots", "Slots", "The weapons on the wheel, each in a finish of its own: drag to reorder; the same weapon may be in it twice.");
        this.module = module;
        this.fillDefaults();
    }

    private void fillDefaults() {
        this.slots.clear();
        for (String id : DEFAULTS) {
            this.slots.add(new Slot(id, null));
        }
    }

    @Override
    public Widget createWidget() {
        return new WheelSlotsWidget(this.module, this);
    }

    public List<Slot> get() {
        return Collections.unmodifiableList(this.slots);
    }

    public int size() {
        return this.slots.size();
    }

    public int version() {
        return this.version;
    }

    void add(Slot s) {
        if (this.slots.size() < 48) {
            this.slots.add(s);
            this.changed();
        }
    }

    void set(int index, Slot s) {
        if (index >= 0 && index < this.slots.size()) {
            this.slots.set(index, s);
            this.changed();
        }
    }

    void remove(int index) {
        if (index >= 0 && index < this.slots.size()) {
            this.slots.remove(index);
            this.changed();
        }
    }

    void move(int from, int to) {
        if (from < 0 || from >= this.slots.size() || to < 0 || to >= this.slots.size() || from == to) {
            return;
        }
        this.slots.add(to, this.slots.remove(from));
        this.changed();
    }

    void setAll(List<Slot> list) {
        this.slots.clear();
        for (Slot s : list) {
            if (this.slots.size() >= 48) continue;
            this.slots.add(s);
        }
        this.changed();
    }

    private void changed() {
        ++this.version;
        this.fireChanged();
    }

    @Override
    public boolean showInMenu() {
        return true;
    }

    @Override
    public void reset() {
        this.fillDefaults();
        this.changed();
    }

    @Override
    public JsonElement toJson() {
        JsonArray a = new JsonArray();
        for (Slot s : this.slots) {
            a.add((JsonElement)s.toJson());
        }
        return a;
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json == null || !json.isJsonArray()) {
            return;
        }
        ArrayList<Slot> read = new ArrayList<Slot>();
        for (JsonElement e : json.getAsJsonArray()) {
            try {
                Slot s = Slot.fromJson(e);
                if (s == null || read.size() >= 48) continue;
                read.add(s);
            }
            catch (RuntimeException runtimeException) {}
        }
        this.slots.clear();
        this.slots.addAll(read);
        this.changed();
    }

    static final class Slot {
        final String weapon;
        final String finish;
        final String style;

        Slot(String weapon, String finish) {
            this(weapon, finish, null);
        }

        Slot(String weapon, String finish, String style) {
            this.weapon = weapon;
            this.finish = finish;
            this.style = style;
        }

        boolean same(String weapon, String finish) {
            return this.weapon.equals(weapon) && (this.finish == null ? finish == null : this.finish.equalsIgnoreCase(finish));
        }

        boolean same(String weapon, String finish, String style) {
            return this.same(weapon, finish) && (this.style == null ? style == null : this.style.equals(style));
        }

        WeaponOptions.Finish finishOrNull() {
            return WeaponOptions.Finish.of(this.finish);
        }

        WeaponOptions.StyleChoice styleChoice() {
            return WeaponOptions.StyleChoice.of(this.style);
        }

        JsonObject toJson() {
            JsonObject o = new JsonObject();
            o.addProperty("weapon", this.weapon);
            if (this.finish != null) {
                o.addProperty("finish", this.finish);
            }
            if (this.style != null) {
                o.addProperty("style", this.style);
            }
            return o;
        }

        static Slot fromJson(JsonElement e) {
            if (e == null || !e.isJsonObject()) {
                return null;
            }
            JsonObject o = e.getAsJsonObject();
            String weapon = WeaponDef.str(o, "weapon", null);
            if (weapon == null || weapon.trim().isEmpty()) {
                return null;
            }
            String finish = WeaponDef.str(o, "finish", null);
            WeaponOptions.Finish f = WeaponOptions.Finish.of(finish);
            return new Slot(weapon.trim().toLowerCase(Locale.ROOT), f == null ? null : f.name().toLowerCase(Locale.ROOT), WeaponOptions.StyleChoice.of(WeaponDef.str(o, "style", null)).json());
        }
    }
}


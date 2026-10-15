/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.particles.AssignmentWidget;
import com.furiah.visuals.module.particles.ParticlesModule;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class ImageAssignmentSetting
extends Setting
implements HasWidget {
    private final ParticlesModule module;
    private final int kind;
    private Mode mode = Mode.VANILLA;
    private String single;
    private final List<String> set = new ArrayList<String>();
    private int version;

    ImageAssignmentSetting(ParticlesModule module, int kind, String id, String name, String description) {
        super(id, name, description);
        this.module = module;
        this.kind = kind;
    }

    @Override
    public Widget createWidget() {
        return new AssignmentWidget(this.module, this, this.kind);
    }

    Mode getMode() {
        return this.mode;
    }

    void setMode(Mode mode) {
        if (mode != null && mode != this.mode) {
            this.mode = mode;
            this.changed();
        }
    }

    String getSingle() {
        return this.single;
    }

    List<String> getSet() {
        return Collections.unmodifiableList(this.set);
    }

    List<String> active() {
        if (this.mode == Mode.IMAGE) {
            return this.single == null ? Collections.emptyList() : Collections.singletonList(this.single);
        }
        return this.mode == Mode.RANDOM ? this.getSet() : Collections.emptyList();
    }

    int activeCount() {
        if (this.mode == Mode.IMAGE) {
            return this.single == null ? 0 : 1;
        }
        return this.mode == Mode.RANDOM ? this.set.size() : 0;
    }

    boolean uses(String name) {
        return this.active().contains(name);
    }

    void click(String name) {
        if (this.mode == Mode.IMAGE) {
            if (!name.equals(this.single)) {
                this.single = name;
                this.changed();
            }
        } else if (this.mode == Mode.RANDOM) {
            if (!this.set.remove(name)) {
                this.set.add(name);
            }
            this.changed();
        }
    }

    void rename(String from, String to) {
        boolean c = false;
        if (from.equals(this.single)) {
            this.single = to;
            c = true;
        }
        for (int i = 0; i < this.set.size(); ++i) {
            if (!this.set.get(i).equals(from)) continue;
            this.set.set(i, to);
            c = true;
        }
        if (c) {
            this.changed();
        }
    }

    void remove(String name) {
        boolean c = this.set.remove(name);
        if (name.equals(this.single)) {
            this.single = null;
            c = true;
        }
        if (c) {
            this.changed();
        }
    }

    int version() {
        return this.version;
    }

    private void changed() {
        ++this.version;
        this.fireChanged();
    }

    @Override
    public void reset() {
        this.mode = Mode.VANILLA;
        this.single = null;
        this.set.clear();
        this.changed();
    }

    @Override
    public JsonElement toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("mode", this.mode.name());
        if (this.single != null) {
            o.addProperty("image", this.single);
        }
        JsonArray list = new JsonArray();
        for (String s : this.set) {
            list.add((JsonElement)new JsonPrimitive(s));
        }
        o.add("set", (JsonElement)list);
        return o;
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json == null || !json.isJsonObject()) {
            return;
        }
        JsonObject o = json.getAsJsonObject();
        try {
            if (o.has("mode")) {
                for (Mode m : Mode.values()) {
                    if (!m.name().equalsIgnoreCase(o.get("mode").getAsString())) continue;
                    this.mode = m;
                }
            }
            this.single = o.has("image") && o.get("image").isJsonPrimitive() ? o.get("image").getAsString() : null;
            this.set.clear();
            if (o.has("set") && o.get("set").isJsonArray()) {
                for (JsonElement e : o.getAsJsonArray("set")) {
                    if (!e.isJsonPrimitive() || this.set.contains(e.getAsString())) continue;
                    this.set.add(e.getAsString());
                }
            }
            this.changed();
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    static enum Mode implements Displayable
    {
        VANILLA("Vanilla sprite", "The particle's own sprite"),
        IMAGE("One image", "Every particle uses the chosen image"),
        RANDOM("Random from set", "Each particle picks one of the chosen images when it spawns");

        private final String displayName;
        private final String description;

        private Mode(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}


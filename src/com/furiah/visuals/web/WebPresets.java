/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.web;

import com.furiah.visuals.core.ConfigManager;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.KeyBindSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.PresetSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingDefaults;
import com.furiah.visuals.setting.WidgetSetting;
import com.furiah.visuals.web.WebKeys;
import com.furiah.visuals.web.WebSchema;
import com.furiah.visuals.web.WebValues;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class WebPresets {
    public static final String NAME = "$name";
    private static final String CROSSHAIR = "crosshair.";

    private WebPresets() {
    }

    static List<Binding> bindings() {
        ArrayList<Binding> out = new ArrayList<Binding>();
        ConfigManager config = FuriahsVisuals.instance.getConfig();
        for (Setting s : config.presetGeneral()) {
            if (!s.isSaved() || s.isPersonal()) continue;
            out.add(new Plain(null, s));
        }
        for (Module m : FuriahsVisuals.instance.getModules().getModules()) {
            ModeSetting<?> picker;
            Set covered = Collections.newSetFromMap(new IdentityHashMap());
            ModeSetting<Object> modeSetting = m instanceof TrailsModule ? WebPresets.mode(m, "style") : (picker = m instanceof AmbienceModule ? WebPresets.mode(m, "editing") : null);
            if (picker != null) {
                Active a = new Active(m, picker);
                out.add(a);
                covered.addAll(a.switches);
            }
            for (Setting s : m.getSettings()) {
                if (covered.contains(s) || !s.isSaved() || s.isPersonal()) continue;
                out.add(new Plain(m, s));
                if (!(s instanceof PresetSetting)) continue;
                out.add(new PresetList(m, s));
            }
            if (!(m instanceof UiModule)) continue;
            Setting store = WebPresets.byId(m, "crosshair.defs");
            for (Setting s : m.getSettings()) {
                if (store == null || !(s.getOwner() instanceof MiniSection) || !((MiniSection)s.getOwner()).getId().equals("crosshair") || s.isSaved() || s instanceof WidgetSetting || s instanceof KeyBindSetting || !s.getId().startsWith(CROSSHAIR)) continue;
                out.add(new CrosshairField(m, store, s));
            }
        }
        return out;
    }

    public static JsonObject values(JsonObject config, String name) {
        JsonObject out = new JsonObject();
        if (name != null) {
            out.addProperty(NAME, name);
        }
        for (Binding b : WebPresets.bindings()) {
            JsonElement v;
            try {
                v = b.read(config);
            }
            catch (RuntimeException e) {
                continue;
            }
            if (v == null || v.equals(b.defaults())) continue;
            out.add(b.key, v);
        }
        return out;
    }

    public static JsonObject config(JsonObject values) {
        JsonObject config = new JsonObject();
        config.add("general", (JsonElement)new JsonObject());
        config.add("modules", (JsonElement)new JsonObject());
        LinkedHashMap byKey = new LinkedHashMap();
        for (Map.Entry e : values.entrySet()) {
            int at = ((String)e.getKey()).indexOf(64);
            byKey.put(at > 0 ? ((String)e.getKey()).substring(0, at) : (String)e.getKey(), e.getValue());
        }
        for (Binding b : WebPresets.bindings()) {
            JsonElement v = (JsonElement)byKey.get(b.key);
            if ((v == null || v.isJsonNull()) && b instanceof Plain && ((Plain)b).setting instanceof PresetSetting) {
                v = b.defaults();
            }
            if (v == null || v.isJsonNull()) continue;
            try {
                b.write(config, v);
            }
            catch (RuntimeException runtimeException) {}
        }
        return config;
    }

    public static String name(JsonObject values) {
        JsonElement n = values.get(NAME);
        return n != null && n.isJsonPrimitive() ? n.getAsString() : null;
    }

    static JsonObject section(JsonObject config, Module m, boolean create) {
        if (m == null) {
            return WebPresets.child(config, "general", create);
        }
        JsonObject modules = WebPresets.child(config, "modules", create);
        if (modules == null) {
            return null;
        }
        JsonObject found = ConfigManager.section(modules, m);
        if (found == null && create) {
            found = new JsonObject();
            modules.add(m.getId(), (JsonElement)found);
        }
        return found;
    }

    private static JsonObject child(JsonObject o, String key, boolean create) {
        JsonElement e = o.get(key);
        if (e != null && e.isJsonObject()) {
            return e.getAsJsonObject();
        }
        if (!create) {
            return null;
        }
        JsonObject c = new JsonObject();
        o.add(key, (JsonElement)c);
        return c;
    }

    private static ModeSetting<?> mode(Module m, String id) {
        Setting s = WebPresets.byId(m, id);
        return s instanceof ModeSetting ? (ModeSetting)s : null;
    }

    private static Setting byId(Module m, String id) {
        for (Setting s : m.getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        return null;
    }

    static final class CrosshairField
    extends Binding {
        final Module module;
        final Setting store;
        final Setting field;
        final String name;

        CrosshairField(Module module, Setting store, Setting field) {
            super(WebKeys.key(module, field));
            this.module = module;
            this.store = store;
            this.field = field;
            this.name = field.getId().substring(WebPresets.CROSSHAIR.length());
        }

        @Override
        JsonElement read(JsonObject config) {
            JsonObject main = this.main(WebPresets.section(config, this.module, false), false);
            return main == null || !main.has(this.name) ? null : WebValues.toWeb(this.field, main.get(this.name));
        }

        @Override
        void write(JsonObject config, JsonElement web) {
            JsonElement mod = WebValues.toMod(this.field, web);
            if (mod != null) {
                this.main(WebPresets.section(config, this.module, true), true).add(this.name, mod);
            }
        }

        @Override
        JsonElement defaults() {
            JsonElement d = SettingDefaults.get(this.store);
            JsonObject main = d != null && d.isJsonObject() && d.getAsJsonObject().has("main") ? d.getAsJsonObject().getAsJsonObject("main") : null;
            return main == null || !main.has(this.name) ? null : WebValues.toWeb(this.field, main.get(this.name));
        }

        private JsonObject main(JsonObject sec, boolean create) {
            JsonElement main;
            if (sec == null) {
                return null;
            }
            JsonElement defs = sec.get(this.store.getId());
            if (defs == null || !defs.isJsonObject()) {
                if (!create) {
                    return null;
                }
                JsonElement d = SettingDefaults.get(this.store);
                defs = d != null && d.isJsonObject() ? d : new JsonObject();
                sec.add(this.store.getId(), defs);
            }
            if ((main = defs.getAsJsonObject().get("main")) == null || !main.isJsonObject()) {
                if (!create) {
                    return null;
                }
                main = new JsonObject();
                defs.getAsJsonObject().add("main", main);
            }
            return main.getAsJsonObject();
        }
    }

    static final class Active
    extends Binding {
        final Module module;
        final List<Enum<?>> styles = new ArrayList();
        final List<BooleanSetting> switches = new ArrayList<BooleanSetting>();

        Active(Module module, ModeSetting<?> picker) {
            super(WebKeys.section(module) + "." + "active");
            this.module = module;
            for (Enum c : picker.getValues()) {
                BooleanSetting sw = WebSchema.styleSwitch(module, c);
                if (sw == null) continue;
                this.styles.add(c);
                this.switches.add(sw);
            }
        }

        @Override
        JsonElement read(JsonObject config) {
            JsonObject sec = WebPresets.section(config, this.module, false);
            if (sec == null) {
                return null;
            }
            JsonArray on = new JsonArray();
            for (int i = 0; i < this.styles.size(); ++i) {
                BooleanSetting sw = this.switches.get(i);
                JsonElement v = sec.get(sw.getId());
                if (!(v != null && v.isJsonPrimitive() ? v.getAsBoolean() : sw.getDefault())) continue;
                on.add((JsonElement)new JsonPrimitive(WebValues.id(this.styles.get(i).name())));
            }
            return on;
        }

        @Override
        void write(JsonObject config, JsonElement web) {
            if (!web.isJsonArray()) {
                return;
            }
            HashSet<String> on = new HashSet<String>();
            for (JsonElement e : web.getAsJsonArray()) {
                if (!e.isJsonPrimitive()) continue;
                on.add(e.getAsString());
            }
            JsonObject sec = WebPresets.section(config, this.module, true);
            for (int i = 0; i < this.styles.size(); ++i) {
                sec.addProperty(this.switches.get(i).getId(), Boolean.valueOf(on.contains(WebValues.id(this.styles.get(i).name()))));
            }
        }

        @Override
        JsonElement defaults() {
            JsonArray on = new JsonArray();
            for (int i = 0; i < this.styles.size(); ++i) {
                if (!this.switches.get(i).getDefault()) continue;
                on.add((JsonElement)new JsonPrimitive(WebValues.id(this.styles.get(i).name())));
            }
            return on;
        }
    }

    static final class PresetList
    extends Binding {
        final Module module;
        final Setting setting;

        PresetList(Module module, Setting setting) {
            super(WebKeys.key(module, setting) + ".user");
            this.module = module;
            this.setting = setting;
        }

        @Override
        JsonElement read(JsonObject config) {
            JsonObject sec = WebPresets.section(config, this.module, false);
            JsonElement v = sec == null ? null : sec.get(this.setting.getId());
            return v != null && v.isJsonObject() && v.getAsJsonObject().has("user") ? v.getAsJsonObject().get("user") : null;
        }

        @Override
        void write(JsonObject config, JsonElement web) {
            if (!web.isJsonArray()) {
                return;
            }
            JsonObject sec = WebPresets.section(config, this.module, true);
            JsonElement v = sec.get(this.setting.getId());
            JsonObject o = v != null && v.isJsonObject() ? v.getAsJsonObject() : new JsonObject();
            o.add("user", web);
            sec.add(this.setting.getId(), (JsonElement)o);
        }

        @Override
        JsonElement defaults() {
            return new JsonArray();
        }
    }

    static final class Plain
    extends Binding {
        final Module module;
        final Setting setting;

        Plain(Module module, Setting setting) {
            super(WebKeys.key(module, setting));
            this.module = module;
            this.setting = setting;
        }

        @Override
        JsonElement read(JsonObject config) {
            JsonObject sec = WebPresets.section(config, this.module, false);
            return sec == null || !sec.has(this.setting.getId()) ? null : WebValues.toWeb(this.setting, sec.get(this.setting.getId()));
        }

        @Override
        void write(JsonObject config, JsonElement web) {
            JsonElement mod = WebValues.toMod(this.setting, web);
            if (mod == null) {
                return;
            }
            JsonElement def = SettingDefaults.get(this.setting);
            if (this.setting instanceof ColorSetting && mod.isJsonObject() && def != null && def.isJsonObject()) {
                JsonObject full = def.getAsJsonObject();
                for (Map.Entry e : mod.getAsJsonObject().entrySet()) {
                    full.add((String)e.getKey(), (JsonElement)e.getValue());
                }
                mod = full;
            }
            WebPresets.section(config, this.module, true).add(this.setting.getId(), mod);
        }

        @Override
        JsonElement defaults() {
            JsonElement def = SettingDefaults.get(this.setting);
            return WebValues.toWeb(this.setting, def != null ? def : this.setting.toJson());
        }
    }

    static abstract class Binding {
        final String key;

        Binding(String key) {
            this.key = key;
        }

        abstract JsonElement read(JsonObject var1);

        abstract void write(JsonObject var1, JsonElement var2);

        abstract JsonElement defaults();
    }
}


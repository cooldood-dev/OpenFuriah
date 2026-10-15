/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.settings.KeyBinding
 *  org.lwjgl.input.Keyboard
 */
package com.furiah.visuals.web;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.gui.MenuIcons;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.SectionCategories;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.layout.LayoutEntry;
import com.furiah.visuals.gui.layout.LayoutGroup;
import com.furiah.visuals.gui.layout.LayoutPage;
import com.furiah.visuals.gui.layout.SectionLayout;
import com.furiah.visuals.gui.layout.SectionLayouts;
import com.furiah.visuals.gui.layout.Slot;
import com.furiah.visuals.gui.widget.StartingLookWidget;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Choices;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.EnumChoices;
import com.furiah.visuals.setting.KeyBindSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.NoteSetting;
import com.furiah.visuals.setting.PresetSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingDefaults;
import com.furiah.visuals.setting.SettingProbe;
import com.furiah.visuals.setting.SettingStyle;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.WidgetSetting;
import com.furiah.visuals.sound.SoundSettings;
import com.furiah.visuals.web.IconExport;
import com.furiah.visuals.web.WebKeys;
import com.furiah.visuals.web.WebStyles;
import com.furiah.visuals.web.WebValues;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

final class WebSchema {
    static final int SCHEMA_VERSION = 1;
    static final int ICON = 128;
    final List<String> problems = new ArrayList<String>();
    final Map<String, Object> icons = new LinkedHashMap<String, Object>();
    private Map<IslandIcons.Icon, BufferedImage> islandIcons;
    int sectionCount;
    int styleCount;
    int settingCount;
    int ruleCount;
    private static final String[] LOOKS = new String[]{"subtle", "balanced", "intense"};

    WebSchema() {
    }

    JsonObject build() {
        JsonObject root = new JsonObject();
        root.addProperty("schemaVersion", (Number)1);
        root.addProperty("modVersion", "1.3.0");
        List<Module> modules = FuriahsVisuals.instance.getModules().getModules();
        JsonArray categories = new JsonArray();
        JsonArray sections = new JsonArray();
        for (String category : SectionCategories.NAMES) {
            List<Module> in = SectionCategories.in(category, modules);
            if (in.isEmpty()) continue;
            JsonObject c = new JsonObject();
            c.addProperty("id", WebValues.id(category));
            c.addProperty("label", category);
            JsonArray ids = new JsonArray();
            for (Module m : in) {
                try {
                    sections.add((JsonElement)this.section(m));
                    ids.add((JsonElement)new JsonPrimitive(WebKeys.section(m)));
                    ++this.sectionCount;
                }
                catch (RuntimeException e) {
                    this.problems.add(m.getName() + ": not exported (" + e + ")");
                    FuriahsVisuals.LOG.warn("Website export: {} failed", new Object[]{m.getName(), e});
                }
            }
            c.add("sectionIds", (JsonElement)ids);
            categories.add((JsonElement)c);
        }
        root.add("categories", (JsonElement)categories);
        root.add("sections", (JsonElement)sections);
        root.add("settingsPage", (JsonElement)this.settingsPage());
        JsonObject special = new JsonObject();
        special.addProperty("guiTheme", "settings.theme");
        special.addProperty("viewTheme", "settings." + MenuPrefs.VIEW_THEME.getId());
        special.addProperty("guiScale", "settings." + MenuPrefs.GUI_SCALE.getId());
        special.addProperty("globalColor", "settings.globalColor");
        special.addProperty("soundTheme", "settings." + FuriahsVisuals.instance.getSounds().theme.getId());
        special.addProperty("muteSounds", "settings." + FuriahsVisuals.instance.getSounds().mute.getId());
        special.addProperty("reduceFlashing", "settings.reduceFlashing");
        special.addProperty("sidebarStyle", "settings." + MenuPrefs.SIDEBAR.getId());
        root.add("specialKeys", (JsonElement)special);
        root.add("themes", (JsonElement)this.themes());
        return root;
    }

    private JsonObject section(Module m) {
        String id = WebKeys.section(m);
        JsonObject s = new JsonObject();
        s.addProperty("id", id);
        s.addProperty("label", m.getName());
        s.addProperty("icon", this.sectionIcon(m));
        s.addProperty("description", m.getDescription());
        s.addProperty("enabledKey", WebKeys.key(m, m.getEnabledSetting()));
        s.addProperty("enabledByDefault", Boolean.valueOf(m.getEnabledSetting().getDefault()));
        s.add("headerActions", (JsonElement)this.headerActions(m));
        SectionLayout layout = SectionLayouts.fresh(m);
        Owner own = new Owner(m, null, m.getName());
        own.skip.add(m.getEnabledSetting());
        this.findStyles(own, m.getSettings());
        if (layout.tabbed()) {
            JsonArray tabs = new JsonArray();
            for (LayoutPage page : layout.tabPages()) {
                tabs.add((JsonElement)this.tab(m, layout, page));
            }
            s.add("tabs", (JsonElement)tabs);
            if (!layout.sectionPage().groups.isEmpty()) {
                this.problems.add(m.getName() + ": its own page has groups besides its tabs; the website shows only the tabs");
            }
        } else {
            LinkedHashSet<LayoutPage> done = new LinkedHashSet<LayoutPage>();
            this.addPage(own, layout, layout.sectionPage(), null, done);
            for (LayoutPage page : layout.pages) {
                if (page.style == null) continue;
                if (page.styleSwitch != null) {
                    own.skip.add(page.styleSwitch);
                }
                this.addGroups(own, page, null, true);
                done.add(page);
            }
            this.addUnlinked(own, layout, null, done);
            s.add("groups", (JsonElement)own.finishedGroups());
            JsonArray looks = this.looks(own);
            if (looks != null) {
                s.add("startingLooks", (JsonElement)looks);
            }
        }
        if (own.styles.size() > 0) {
            s.add("styles", (JsonElement)own.styles);
            s.add("stylePicker", (JsonElement)own.stylePicker);
        }
        return s;
    }

    private JsonObject tab(Module m, SectionLayout layout, LayoutPage page) {
        MiniSection mini = page.tab;
        Owner own = new Owner(m, mini, m.getName() + " \u203a " + page.title);
        own.skip.add(m.getEnabledSetting());
        String id = WebSchema.slug(mini.getName());
        JsonObject t = new JsonObject();
        t.addProperty("id", id);
        t.addProperty("label", mini.getName());
        String icon = WebKeys.section(m) + "-" + id + ".png";
        t.addProperty("icon", icon);
        this.icons.put(icon, this.island(mini.getIcon()));
        if (mini.getSwitch() != null) {
            own.skip.add(mini.getSwitch());
            t.addProperty("enabledKey", WebKeys.key(m, mini.getSwitch()));
            t.addProperty("enabledByDefault", Boolean.valueOf(mini.getSwitch().getDefault()));
        }
        ArrayList<Setting> mine = new ArrayList<Setting>();
        for (Setting s : m.getSettings()) {
            if (s.getOwner() != mini) continue;
            mine.add(s);
        }
        this.findStyles(own, mine);
        LinkedHashSet<LayoutPage> done = new LinkedHashSet<LayoutPage>();
        this.addPage(own, layout, page, null, done);
        this.addUnlinked(own, layout, page, done);
        t.add("groups", (JsonElement)own.finishedGroups());
        if (own.styles.size() > 0) {
            t.add("styles", (JsonElement)own.styles);
            t.add("stylePicker", (JsonElement)own.stylePicker);
        }
        return t;
    }

    private JsonArray headerActions(Module m) {
        JsonArray out = new JsonArray();
        out.add((JsonElement)WebSchema.action("reset-section", "Reset section", "reset.png", false));
        this.icons.put("reset.png", new IconExport.Painter(){

            @Override
            public void paint(float size) {
                MenuIcons.reset(size / 2.0f, size / 2.0f, size * 0.34f, -1);
            }
        });
        if (m.hasTestAction()) {
            out.add((JsonElement)WebSchema.action("test", m.getTestLabel(), "test.png", true));
            this.icons.put("test.png", this.island(IslandIcons.Icon.PLAY));
        }
        if (m.hasMoveHud()) {
            out.add((JsonElement)WebSchema.action("move-hud", "Move HUD", "move-hud.png", true));
            this.icons.put("move-hud.png", new IconExport.Painter(){

                @Override
                public void paint(float size) {
                    MenuIcons.move(size / 2.0f, size / 2.0f, size * 0.78f, -1);
                }
            });
        }
        for (Module.HeaderAction a : m.headerActions()) {
            String icon = a.icon.name().toLowerCase(Locale.ROOT) + ".png";
            this.icons.put(icon, this.island(a.icon));
            out.add((JsonElement)WebSchema.action(WebSchema.slug(a.label), a.label, icon, true));
        }
        return out;
    }

    private static JsonObject action(String id, String label, String icon, boolean inGameOnly) {
        JsonObject a = new JsonObject();
        a.addProperty("id", id);
        a.addProperty("label", label);
        a.addProperty("icon", icon);
        if (inGameOnly) {
            a.addProperty("inGameOnly", Boolean.valueOf(true));
        }
        return a;
    }

    private String sectionIcon(final Module m) {
        String file = WebKeys.section(m) + ".png";
        this.icons.put(file, new IconExport.Painter(){

            @Override
            public void paint(float size) {
                MenuIcons.section(m.getId(), size / 2.0f, size / 2.0f, size * 0.8f, -1);
            }
        });
        return file;
    }

    private BufferedImage island(IslandIcons.Icon icon) {
        if (this.islandIcons == null) {
            this.islandIcons = IslandIcons.images();
        }
        return this.islandIcons.get((Object)icon);
    }

    private void findStyles(Owner o, List<Setting> settings) {
        Module m = o.module;
        if (o.tab == null && m instanceof WeaponsModule) {
            for (WeaponDef d : ((WeaponsModule)m).cardWeapons()) {
                o.style(WebValues.id(d.id), d.name, d.category.displayName, d.description);
            }
            o.pickerKey = WebKeys.section(m) + ".card";
            o.stylePicker = WebSchema.picker(o.pickerKey, "vanilla", null);
            for (Setting s : settings) {
                if (!s.getId().equals("cards")) continue;
                o.skip.add(s);
            }
            return;
        }
        ModeSetting<?> pick = WebStyles.picker(m, o.tab, settings);
        if (pick == null) {
            return;
        }
        for (Enum enum_ : pick.getValues()) {
            String tag = enum_ instanceof Displayable ? ((Displayable)((Object)enum_)).tag() : null;
            o.style(WebValues.id(enum_.name()), ModeSetting.displayName(enum_), tag, ModeSetting.description(enum_));
        }
        o.picker = pick;
        o.pickerKey = WebKeys.key(m, pick);
        o.skip.add(pick);
        String def = WebSchema.defaultChoice(pick);
        JsonObject combinable = null;
        if (m instanceof TrailsModule || m instanceof AmbienceModule) {
            JsonArray on = new JsonArray();
            for (Enum c : pick.getValues()) {
                BooleanSetting sw = WebSchema.styleSwitch(m, c);
                if (sw == null) {
                    this.problems.add(o.path + ": no on/off switch for " + c.name());
                    continue;
                }
                o.skip.add(sw);
                if (!sw.getDefault()) continue;
                on.add((JsonElement)new JsonPrimitive(WebValues.id(c.name())));
            }
            combinable = new JsonObject();
            combinable.addProperty("max", (Number)(m instanceof TrailsModule ? 3 : pick.getValues().length));
            combinable.addProperty("activeKey", WebKeys.section(m) + "." + "active");
            combinable.add("defaultActive", (JsonElement)on);
        }
        o.stylePicker = WebSchema.picker(o.pickerKey, def, combinable);
        if (m instanceof AmbienceModule) {
            for (Setting setting : settings) {
                if (!setting.getId().equals("styles")) continue;
                o.skip.add(setting);
            }
        }
    }

    private static JsonObject picker(String key, String def, JsonObject combinable) {
        JsonObject p = new JsonObject();
        p.addProperty("key", key);
        if (def != null) {
            p.addProperty("default", def);
        }
        if (combinable != null) {
            p.add("combinable", (JsonElement)combinable);
        }
        return p;
    }

    static BooleanSetting styleSwitch(Module m, Enum<?> style) {
        String byId = style.name().toLowerCase(Locale.ROOT) + ".on";
        String name = ModeSetting.displayName(style);
        for (Setting s : m.getSettings()) {
            if (!(s instanceof BooleanSetting) || !s.getId().endsWith(".on") || !s.getId().equals(byId) && !s.getName().equals(name)) continue;
            return (BooleanSetting)s;
        }
        return null;
    }

    private static String defaultChoice(ModeSetting<?> s) {
        JsonElement d = SettingDefaults.get(s);
        JsonElement web = WebValues.toWeb(s, d != null ? d : s.toJson());
        return web == null ? WebValues.id(((Enum)s.getDefault()).name()) : web.getAsString();
    }

    private void addPage(Owner o, SectionLayout layout, LayoutPage page, String prefix, Set<LayoutPage> done) {
        if (!done.add(page)) {
            return;
        }
        List<LayoutPage> links = this.addGroups(o, page, prefix, false);
        for (LayoutPage sub : links) {
            this.addPage(o, layout, sub, WebSchema.subTitle(o, sub), done);
        }
    }

    private void addUnlinked(Owner o, SectionLayout layout, LayoutPage tab, Set<LayoutPage> done) {
        for (LayoutPage page : layout.pages) {
            if (page.parent == null || page.style != null || page.tab != null || done.contains(page) || page.tabPage() != tab) continue;
            this.problems.add(o.path + ": the page " + page.title + " is not opened by a row; its groups follow the others");
            this.addPage(o, layout, page, WebSchema.subTitle(o, page), done);
        }
    }

    private static String subTitle(Owner o, LayoutPage sub) {
        LayoutPage tab;
        String path = sub.path();
        if (o.tab != null && (tab = sub.tabPage()) != null && path.startsWith(tab.title + " \u203a ")) {
            path = path.substring(tab.title.length() + 3);
        }
        return path;
    }

    private List<LayoutPage> addGroups(Owner o, LayoutPage page, String prefix, boolean merge) {
        ArrayList<LayoutPage> links = new ArrayList<LayoutPage>();
        for (LayoutGroup g : page.groups) {
            String label = prefix == null ? g.title : (g.slot == Slot.MAIN || page.groups.size() == 1 ? prefix : prefix + " \u203a " + g.title);
            String kind = prefix == null ? WebSchema.kind(g.slot) : "feature";
            JsonObject group = o.group(label, kind, merge || prefix != null);
            JsonArray rows = group.getAsJsonArray("settings");
            IdentityHashMap<Setting, JsonObject> made = new IdentityHashMap<Setting, JsonObject>();
            for (LayoutEntry e : g.entries) {
                JsonObject rule;
                JsonObject parent;
                if (e.link != null) {
                    links.add(e.link);
                    continue;
                }
                JsonObject row = this.setting(o, e.setting);
                if (row == null) continue;
                made.put(e.setting, row);
                o.exported.add(e.setting);
                if (prefix == null && (g.slot == Slot.SIZE || g.slot == Slot.MOTION) && e.setting instanceof SliderSetting) {
                    o.lookSliders.add((SliderSetting)e.setting);
                }
                JsonObject jsonObject = parent = e.parent == null ? null : (JsonObject)made.get(e.parent);
                if (parent != null && (rule = WebSchema.rule(e.setting, e.parent, parent.get("key").getAsString())) != null) {
                    this.addRule(row, rule);
                }
                if (parent != null && "toggle".equals(parent.get("type").getAsString())) {
                    if (!parent.has("children")) {
                        parent.add("children", (JsonElement)new JsonArray());
                    }
                    parent.getAsJsonArray("children").add((JsonElement)row);
                    continue;
                }
                rows.add((JsonElement)row);
            }
        }
        return links;
    }

    private static String kind(Slot slot) {
        switch (slot) {
            case MAIN: {
                return "main";
            }
            case COLORS: {
                return "colors";
            }
            case SIZE: {
                return "size";
            }
            case MOTION: {
                return "motion";
            }
            case WHEN: {
                return "when";
            }
            case OPTIONS: {
                return "styleOptions";
            }
            case EXTRAS: {
                return "extras";
            }
            case ADVANCED: {
                return "advanced";
            }
        }
        return "feature";
    }

    private JsonObject setting(Owner o, Setting s) {
        JsonObject r;
        if (o.skip.contains(s) || s instanceof NoteSetting) {
            return null;
        }
        if (s instanceof WidgetSetting) {
            return null;
        }
        String style = o.styleOf(s);
        if ("".equals(style)) {
            String owner = s.getOwner().styleName();
            Integer n = o.unknownStyles.get(owner);
            o.unknownStyles.put(owner, n == null ? 1 : n + 1);
            return null;
        }
        JsonObject row = this.row(o.module, s);
        if (row == null) {
            return null;
        }
        if (style != null && o.pickerKey != null) {
            JsonObject r2 = new JsonObject();
            r2.addProperty("key", o.pickerKey);
            r2.addProperty("equals", style);
            this.addRule(row, r2);
        } else if (style == null && o.picker != null && s.hasCondition() && (r = WebSchema.styleRule(o, s)) != null) {
            this.addRule(row, r);
        }
        return row;
    }

    JsonObject row(Module m, Setting s) {
        JsonElement def;
        JsonObject row = new JsonObject();
        String label = s.getLabel();
        row.addProperty("key", WebKeys.key(m, s));
        row.addProperty("label", label == null || label.isEmpty() ? s.getId() : label);
        if (s.getDescription() != null && !s.getDescription().trim().isEmpty()) {
            row.addProperty("tooltip", s.getDescription().trim());
        }
        if (s.getKeywords().length > 0) {
            JsonArray k = new JsonArray();
            for (String w : s.getKeywords()) {
                k.add((JsonElement)new JsonPrimitive(w));
            }
            row.add("keywords", (JsonElement)k);
        }
        if (s instanceof KeyBindSetting) {
            KeyBinding kb = ((KeyBindSetting)s).binding();
            row.addProperty("type", "keybind");
            row.addProperty("default", WebSchema.keyName(kb == null ? 0 : kb.func_151469_h()));
            ++this.settingCount;
            return row;
        }
        String type = WebValues.type(s);
        row.addProperty("type", type);
        JsonElement mod = SettingDefaults.get(s);
        if (mod == null) {
            mod = s.toJson();
        }
        if ((def = WebValues.toWeb(s, mod)) == null || def.isJsonNull()) {
            this.problems.add((m == null ? "Settings" : m.getName()) + " \u203a " + row.get("label").getAsString() + ": no default value");
            return null;
        }
        row.add("default", def);
        if (s instanceof SliderSetting) {
            String unit;
            SliderSetting sl = (SliderSetting)s;
            row.addProperty("min", (Number)WebValues.number(sl.getMin()));
            row.addProperty("max", (Number)WebValues.number(sl.getMax()));
            row.addProperty("step", (Number)WebValues.number(sl.getStep()));
            String string = unit = sl.isClock() ? "min" : sl.getUnit().trim();
            if (!unit.isEmpty()) {
                row.addProperty("unit", unit);
            }
        } else if (s instanceof ModeSetting) {
            JsonArray options = new JsonArray();
            for (Enum c : ((ModeSetting)s).getValues()) {
                options.add((JsonElement)WebSchema.option(WebValues.id(c.name()), ModeSetting.displayName(c)));
            }
            row.add("options", (JsonElement)options);
        } else if (s instanceof EnumChoices) {
            JsonArray options = new JsonArray();
            for (Enum<?> c : ((EnumChoices)((Object)s)).choices()) {
                options.add((JsonElement)WebSchema.option(WebValues.id(c.name()), ModeSetting.displayName(c)));
            }
            row.add("options", (JsonElement)options);
        } else if (s instanceof Choices) {
            JsonArray options = new JsonArray();
            for (String[] c : ((Choices)((Object)s)).choices()) {
                options.add((JsonElement)WebSchema.option(c[0], c[1]));
            }
            row.add("options", (JsonElement)options);
        } else if (s instanceof PresetSetting) {
            JsonArray options = new JsonArray();
            for (PresetSetting.Chip chip : WebValues.builtIn((PresetSetting)s)) {
                options.add((JsonElement)WebSchema.option(WebValues.id(chip.id), chip.name));
            }
            options.add((JsonElement)WebSchema.option("custom", "Custom"));
            row.add("options", (JsonElement)options);
        } else if (s instanceof ColorSetting) {
            JsonArray modes = new JsonArray();
            for (ColorSetting.Mode mode : ColorSetting.Mode.values()) {
                if (mode == ColorSetting.Mode.GLOBAL && !((ColorSetting)s).allowsGlobal()) continue;
                modes.add((JsonElement)new JsonPrimitive(mode.name().toLowerCase(Locale.ROOT)));
            }
            row.add("colorModes", (JsonElement)modes);
        }
        ++this.settingCount;
        return row;
    }

    private static JsonObject option(String value, String label) {
        JsonObject o = new JsonObject();
        o.addProperty("value", value);
        o.addProperty("label", label);
        return o;
    }

    private static String keyName(int code) {
        if (code <= 0) {
            return "NONE";
        }
        String name = Keyboard.getKeyName((int)code);
        return name == null || name.isEmpty() ? "NONE" : name;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private JsonArray looks(Owner o) {
        Module m = o.module;
        LinkedHashMap<SliderSetting, double[]> values = new LinkedHashMap<SliderSetting, double[]>();
        Module.StartingLooks own = m.startingLooks();
        if (own == null || own.withPage()) {
            for (SliderSetting s : o.lookSliders) {
                if (StartingLookWidget.notAStrength(s)) continue;
                double[] v = new double[3];
                for (int look = 0; look < 3; ++look) {
                    v[look] = StartingLookWidget.value(s, look);
                }
                values.put(s, v);
            }
        }
        if (own != null) {
            ModeSetting pick = o.picker instanceof ModeSetting ? (ModeSetting)o.picker : null;
            Object was = pick == null ? null : SettingProbe.current(pick);
            try {
                Enum[] styles;
                Enum[] enumArray;
                if (pick == null) {
                    Enum[] enumArray2 = new Enum[1];
                    enumArray = enumArray2;
                    enumArray2[0] = null;
                } else {
                    enumArray = pick.getValues();
                }
                for (Enum c : styles = enumArray) {
                    if (c != null) {
                        SettingProbe.set(pick, c);
                    }
                    for (SliderSetting t : own.targets()) {
                        if (!o.exported.contains(t) || values.containsKey(t)) continue;
                        double[] v = new double[3];
                        for (int look = 0; look < 3; ++look) {
                            v[look] = own.value(t, look);
                        }
                        values.put(t, v);
                    }
                }
            }
            finally {
                if (pick != null) {
                    SettingProbe.set(pick, was);
                }
            }
        }
        if (values.isEmpty()) {
            return null;
        }
        JsonArray out = new JsonArray();
        for (int look = 0; look < 3; ++look) {
            JsonObject set = new JsonObject();
            for (Map.Entry e : values.entrySet()) {
                set.addProperty(WebKeys.key(m, (Setting)e.getKey()), (Number)WebValues.number(WebSchema.snap((SliderSetting)e.getKey(), ((double[])e.getValue())[look])));
            }
            JsonObject l = new JsonObject();
            l.addProperty("look", LOOKS[look]);
            l.add("values", (JsonElement)set);
            out.add((JsonElement)l);
        }
        return out;
    }

    private static double snap(SliderSetting s, double v) {
        v = Math.max(s.getMin(), Math.min(s.getMax(), v));
        double steps = Math.round((v - s.getMin()) / s.getStep());
        int decimals = Math.max(0, BigDecimal.valueOf(s.getStep()).stripTrailingZeros().scale());
        double snapped = BigDecimal.valueOf(s.getMin() + steps * s.getStep()).setScale(decimals, RoundingMode.HALF_UP).doubleValue();
        return Math.max(s.getMin(), Math.min(s.getMax(), snapped));
    }

    private void addRule(JsonObject row, JsonObject rule) {
        if (!row.has("dependsOn")) {
            row.add("dependsOn", (JsonElement)new JsonArray());
        }
        row.getAsJsonArray("dependsOn").add((JsonElement)rule);
        ++this.ruleCount;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static JsonObject rule(Setting s, Setting parent, String parentKey) {
        Object[] trials = SettingProbe.trials(parent);
        if (trials == null || parent instanceof ColorSetting) {
            return null;
        }
        Object was = SettingProbe.current(parent);
        ArrayList<Object> values = new ArrayList<Object>();
        values.add(was);
        for (Object object : trials) {
            values.add(object);
        }
        ArrayList shown = new ArrayList();
        ArrayList hidden = new ArrayList();
        try {
            for (Object e : values) {
                SettingProbe.set(parent, e);
                (WebSchema.visible(s) ? shown : hidden).add(e);
            }
        }
        finally {
            SettingProbe.set(parent, was);
        }
        if (shown.isEmpty() || hidden.isEmpty()) {
            return null;
        }
        JsonObject r = new JsonObject();
        r.addProperty("key", parentKey);
        if (parent instanceof BooleanSetting) {
            if (!shown.contains(Boolean.TRUE)) {
                r.addProperty("equals", Boolean.valueOf(false));
            }
            return r;
        }
        if (parent instanceof ModeSetting) {
            if (shown.size() == 1) {
                r.addProperty("equals", WebValues.id(((Enum)shown.get(0)).name()));
            } else {
                JsonArray jsonArray = new JsonArray();
                for (Object v : shown) {
                    jsonArray.add((JsonElement)new JsonPrimitive(WebValues.id(((Enum)v).name())));
                }
                r.add("oneOf", (JsonElement)jsonArray);
            }
            return r;
        }
        if (parent instanceof SliderSetting && hidden.size() == 1) {
            r.addProperty("notEquals", (Number)WebValues.number((Double)hidden.get(0)));
            return r;
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static JsonObject styleRule(Owner o, Setting s) {
        if (!(o.picker instanceof ModeSetting)) {
            return null;
        }
        ModeSetting pick = (ModeSetting)o.picker;
        Object was = SettingProbe.current(pick);
        JsonArray shown = new JsonArray();
        int count = 0;
        try {
            for (Enum c : pick.getValues()) {
                SettingProbe.set(pick, c);
                if (!WebSchema.visible(s)) continue;
                shown.add((JsonElement)new JsonPrimitive(WebValues.id(c.name())));
                ++count;
            }
        }
        finally {
            SettingProbe.set(pick, was);
        }
        if (count == 0 || count == pick.getValues().length) {
            return null;
        }
        JsonObject r = new JsonObject();
        r.addProperty("key", o.pickerKey);
        r.add("oneOf", (JsonElement)shown);
        return r;
    }

    private static boolean visible(Setting s) {
        try {
            return s.isVisibleIgnoringStyle();
        }
        catch (RuntimeException e) {
            return false;
        }
    }

    private JsonObject settingsPage() {
        FuriahsVisuals fv = FuriahsVisuals.instance;
        SoundSettings sounds = fv.getSounds();
        JsonObject page = new JsonObject();
        page.addProperty("id", "settings");
        page.addProperty("label", "Settings");
        page.addProperty("icon", "settings.png");
        this.icons.put("settings.png", this.island(IslandIcons.Icon.GEAR));
        page.addProperty("description", "Global color, menu key, view theme and the look of this menu.");
        page.addProperty("enabledKey", "settings.enabled");
        page.addProperty("enabledByDefault", Boolean.valueOf(true));
        JsonArray groups = new JsonArray();
        JsonArray color = new JsonArray();
        WebSchema.add(color, this.row(null, fv.getGlobalColor()));
        groups.add((JsonElement)WebSchema.settingsGroup("global-color", "Global Color", color));
        JsonArray key = new JsonArray();
        KeyBinding menuKey = Keybinds.openMenu;
        JsonObject k = new JsonObject();
        k.addProperty("key", "settings.menuKey");
        k.addProperty("label", "Menu Key");
        k.addProperty("tooltip", "The key that opens this menu (also in Options \u203a Controls).");
        k.addProperty("type", "keybind");
        k.addProperty("default", WebSchema.keyName(menuKey == null ? 54 : menuKey.func_151469_h()));
        key.add((JsonElement)k);
        ++this.settingCount;
        groups.add((JsonElement)WebSchema.settingsGroup("menu-key", "Menu Key", key));
        JsonArray ui = new JsonArray();
        WebSchema.add(ui, this.row(null, MenuPrefs.VIEW_THEME));
        WebSchema.add(ui, this.row(null, MenuPrefs.SIDEBAR));
        ui.add((JsonElement)this.guiScale());
        WebSchema.add(ui, this.row(null, MenuPrefs.FULL_SCREEN));
        groups.add((JsonElement)WebSchema.settingsGroup("interface", "Interface", ui));
        JsonArray access = new JsonArray();
        WebSchema.add(access, this.row(null, fv.getReduceFlashing()));
        groups.add((JsonElement)WebSchema.settingsGroup("accessibility", "Accessibility", access));
        JsonArray sound = new JsonArray();
        IdentityHashMap<Setting, JsonObject> made = new IdentityHashMap<Setting, JsonObject>();
        for (Setting s : sounds.all()) {
            JsonObject rule;
            JsonObject row;
            if (s instanceof NoteSetting || !s.isSaved() || (row = this.row(null, s)) == null) continue;
            made.put(s, row);
            JsonObject parent = s != sounds.gui && s.hasCondition() ? (JsonObject)made.get(sounds.gui) : null;
            JsonObject jsonObject = rule = parent == null ? null : WebSchema.rule(s, sounds.gui, parent.get("key").getAsString());
            if (rule != null) {
                this.addRule(row, rule);
                if (!parent.has("children")) {
                    parent.add("children", (JsonElement)new JsonArray());
                }
                parent.getAsJsonArray("children").add((JsonElement)row);
                continue;
            }
            sound.add((JsonElement)row);
        }
        groups.add((JsonElement)WebSchema.settingsGroup("sounds", "Sounds", sound));
        JsonArray theme = new JsonArray();
        WebSchema.add(theme, this.row(null, fv.getTheme()));
        groups.add((JsonElement)WebSchema.settingsGroup("theme", "Theme", theme));
        page.add("groups", (JsonElement)groups);
        return page;
    }

    private JsonObject guiScale() {
        JsonObject row = new JsonObject();
        row.addProperty("key", "settings." + MenuPrefs.GUI_SCALE.getId());
        row.addProperty("label", "GUI Scale");
        row.addProperty("tooltip", MenuPrefs.GUI_SCALE.getDescription());
        row.addProperty("type", "choice");
        row.addProperty("default", MenuPrefs.GUI_SCALE_AUTO.getDefault() ? "auto" : Integer.toString((int)MenuPrefs.GUI_SCALE.getDefault()));
        JsonArray options = new JsonArray();
        options.add((JsonElement)WebSchema.option("auto", "Auto"));
        for (int step : MenuPrefs.SCALE_STEPS) {
            options.add((JsonElement)WebSchema.option(Integer.toString(step), step + "%"));
        }
        row.add("options", (JsonElement)options);
        ++this.settingCount;
        return row;
    }

    private static void add(JsonArray rows, JsonObject row) {
        if (row != null) {
            rows.add((JsonElement)row);
        }
    }

    private static JsonObject settingsGroup(String id, String label, JsonArray settings) {
        JsonObject g = new JsonObject();
        g.addProperty("id", id);
        g.addProperty("label", label);
        g.addProperty("kind", "feature");
        g.addProperty("scope", "section");
        g.add("settings", (JsonElement)settings);
        return g;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private JsonArray themes() {
        JsonArray out = new JsonArray();
        int accent = Theme.readableAccent(WebSchema.defaultAccent());
        Theme.Style before = FuriahsVisuals.instance.getTheme().get();
        int beforeAccent = Theme.ACCENT;
        try {
            for (Theme.Style style : Theme.Style.values()) {
                Theme.apply(style, accent);
                int base = Theme.LIGHT ? -1 : -16777216;
                int panel = WebSchema.over(Theme.PANEL, base);
                JsonObject t = new JsonObject();
                t.addProperty("accent", WebValues.rgba(Theme.ACCENT));
                t.addProperty("accentHover", WebValues.rgba(Theme.ACCENT_HOVER));
                t.addProperty("accentSoft", WebValues.rgba(Theme.ACCENT_SOFT));
                t.addProperty("text", WebValues.rgba(Theme.TEXT));
                t.addProperty("textDim", WebValues.rgba(Theme.TEXT_DIM));
                t.addProperty("background", WebValues.rgba(WebSchema.over(Theme.SIDEBAR, panel)));
                t.addProperty("panel", WebValues.rgba(panel));
                t.addProperty("border", WebValues.rgba(Theme.PANEL_BORDER));
                t.addProperty("on", WebValues.rgba(Theme.ACCENT));
                t.addProperty("off", WebValues.rgba(WebSchema.over(Theme.TRACK, panel)));
                t.addProperty("textMuted", WebValues.rgba(Theme.TEXT_MUTED));
                t.addProperty("accentSoftHover", WebValues.rgba(Theme.ACCENT_SOFT_HOVER));
                t.addProperty("accentFaint", WebValues.rgba(Theme.ACCENT_FAINT));
                t.addProperty("accentSelection", WebValues.rgba(Theme.ACCENT_SELECTION));
                t.addProperty("accentLine", WebValues.rgba(Theme.ACCENT_LINE));
                t.addProperty("statusOn", WebValues.rgba(-12723068));
                t.addProperty("danger", WebValues.rgba(Theme.DANGER));
                t.addProperty("knob", WebValues.rgba(Theme.KNOB));
                t.addProperty("sidebar", WebValues.rgba(Theme.SIDEBAR));
                t.addProperty("surface", WebValues.rgba(Theme.SURFACE));
                t.addProperty("surfaceHover", WebValues.rgba(Theme.SURFACE_HOVER));
                t.addProperty("track", WebValues.rgba(Theme.TRACK));
                t.addProperty("divider", WebValues.rgba(Theme.DIVIDER));
                t.addProperty("pill", WebValues.rgba(Theme.PILL));
                t.addProperty("scrollTrack", WebValues.rgba(Theme.SCROLL_TRACK));
                t.addProperty("outline", WebValues.rgba(Theme.OUTLINE));
                t.addProperty("outlineHover", WebValues.rgba(Theme.OUTLINE_HOVER));
                t.addProperty("tooltip", WebValues.rgba(Theme.TOOLTIP));
                t.addProperty("tooltipBorder", WebValues.rgba(Theme.TOOLTIP_BORDER));
                t.addProperty("panelSheen", WebValues.rgba(Theme.PANEL_SHEEN));
                t.addProperty("shadow", WebValues.rgba(Theme.SHADOW));
                t.addProperty("previewStage", WebValues.rgba(Theme.PREVIEW_STAGE));
                if (Theme.GLASS) {
                    t.addProperty("glassTint", WebValues.rgba(Theme.GLASS_TINT));
                    t.addProperty("glassRim", WebValues.rgba(Theme.GLASS_RIM));
                }
                JsonObject theme = new JsonObject();
                theme.addProperty("id", WebValues.id(style.name()));
                theme.addProperty("label", style.displayName());
                theme.add("tokens", (JsonElement)t);
                out.add((JsonElement)theme);
            }
        }
        finally {
            Theme.apply(before, beforeAccent);
        }
        return out;
    }

    private static int defaultAccent() {
        JsonElement d = SettingDefaults.get(FuriahsVisuals.instance.getGlobalColor());
        if (d != null && d.isJsonObject() && d.getAsJsonObject().has("a")) {
            return ColorUtil.parseHex(d.getAsJsonObject().get("a").getAsString(), -7635713);
        }
        return -7635713;
    }

    private static int over(int top, int base) {
        float a = (float)ColorUtil.alpha(top) / 255.0f;
        return ColorUtil.lerp(base | 0xFF000000, top | 0xFF000000, a) | 0xFF000000;
    }

    static String slug(String label) {
        String s = label.toLowerCase(Locale.ROOT).replace("&", " and ").replace("+", " ");
        s = s.replaceAll("[^a-z0-9]+", "-");
        s = s.replaceAll("^-+|-+$", "");
        return s;
    }

    private final class Owner {
        final Module module;
        final String sectionId;
        final MiniSection tab;
        final String path;
        final JsonArray styles = new JsonArray();
        final Set<String> styleIds = new LinkedHashSet<String>();
        final Map<String, String> styleByName = new LinkedHashMap<String, String>();
        Setting picker;
        String pickerKey;
        JsonObject stylePicker;
        final List<JsonObject> groups = new ArrayList<JsonObject>();
        final Map<String, JsonObject> groupByLabel = new LinkedHashMap<String, JsonObject>();
        final Set<String> groupIds = new LinkedHashSet<String>();
        final Set<Setting> skip = Collections.newSetFromMap(new IdentityHashMap());
        final Map<String, Integer> unknownStyles = new LinkedHashMap<String, Integer>();
        final Set<Setting> exported = Collections.newSetFromMap(new IdentityHashMap());
        final List<SliderSetting> lookSliders = new ArrayList<SliderSetting>();

        Owner(Module module, MiniSection tab, String path) {
            this.module = module;
            this.sectionId = WebKeys.section(module);
            this.tab = tab;
            this.path = path;
        }

        void style(String id, String label, String tag, String description) {
            if (!this.styleIds.add(id)) {
                WebSchema.this.problems.add(this.path + ": two styles are called " + id);
                return;
            }
            JsonObject s = new JsonObject();
            s.addProperty("id", id);
            s.addProperty("label", label);
            if (tag != null && !tag.trim().isEmpty() && !"NEW".equalsIgnoreCase(tag.trim())) {
                s.addProperty("tag", tag.trim());
            }
            s.addProperty("description", description == null ? "" : description);
            this.styles.add((JsonElement)s);
            this.styleByName.put(label, id);
            ++WebSchema.this.styleCount;
        }

        String styleOf(Setting s) {
            SettingStyle o = s.getOwner();
            if (o == null || o == this.tab || o instanceof MiniSection || this.styleIds.isEmpty()) {
                return null;
            }
            String id = this.styleByName.get(o.styleName());
            if (id == null) {
                int dot = s.getId().indexOf(46);
                String prefix = dot > 0 ? WebValues.id(s.getId().substring(0, dot)) : null;
                id = prefix != null && this.styleIds.contains(prefix) ? prefix : "";
            }
            return id;
        }

        JsonObject group(String label, String kind, boolean merge) {
            if (merge && this.groupByLabel.containsKey(label)) {
                return this.groupByLabel.get(label);
            }
            String base = WebSchema.slug(label);
            String id = base.isEmpty() ? "group" : base;
            int n = 2;
            while (!this.groupIds.add(id)) {
                id = base + "-" + n;
                ++n;
            }
            JsonObject g = new JsonObject();
            g.addProperty("id", id);
            g.addProperty("label", label);
            g.addProperty("kind", kind);
            g.addProperty("scope", "section");
            g.add("settings", (JsonElement)new JsonArray());
            this.groups.add(g);
            if (!this.groupByLabel.containsKey(label)) {
                this.groupByLabel.put(label, g);
            }
            return g;
        }

        JsonArray finishedGroups() {
            for (Map.Entry<String, Integer> e : this.unknownStyles.entrySet()) {
                WebSchema.this.problems.add(this.path + ": " + e.getValue() + " settings of \"" + e.getKey() + "\" left out (the website has no card for it)");
            }
            this.unknownStyles.clear();
            JsonArray out = new JsonArray();
            for (JsonObject g : this.groups) {
                if (g.getAsJsonArray("settings").size() <= 0) continue;
                out.add((JsonElement)g);
            }
            return out;
        }
    }
}


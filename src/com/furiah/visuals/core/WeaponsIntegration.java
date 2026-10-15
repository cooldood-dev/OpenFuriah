/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.search.SearchEntry;
import com.furiah.visuals.gui.search.SearchResult;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.Deflater;
import net.minecraft.client.Minecraft;

final class WeaponsIntegration {
    static final String[] NEW_WEAPONS = new String[]{"longbow", "longsword", "spear", "battle_axe", "glaive", "inferno_scythe", "greataxe", "trident", "dragon_halberd", "naginata", "warhammer", "sabre", "seraph_bow", "kunai", "mace", "flamberge", "crescent_bow", "sai", "verdant_lance", "seers_staff"};
    private static final String[] STYLE_WORDS = new String[]{"pixel", "pixelated", "voxel", "8-bit", "retro", "minecraft style", "hd"};
    private static final String[] NEW_FINISHES = new String[]{"Yew", "Infernal", "Bone", "Crimson", "Sapphire", "Dragonscale", "Moonsilver", "Living Wood"};
    private static final String[][] NEW_OPTIONS = new String[][]{{"Weapon Style", "style"}, {"Pixel Effects", "pixel.effects"}, {"Glow Style", "pixel.glowStyle"}, {"Shading", "pixel.shading"}, {"Switch Animation", "pixel.switchAnimation"}, {"Toggle Weapon Style", "pixel.key"}, {"Auto-Pixelate Imported Models", "pixel.autoPixelate"}};
    private static final String[][] TAGS = new String[][]{{"bow", "longbow", "seraph_bow", "crescent_bow"}, {"axe", "battle_axe", "greataxe"}, {"spear", "spear", "trident", "verdant_lance"}};
    private static final String[][] ROUND_TRIP = new String[][]{{"style", "PIXELATED", "HD"}, {"katana.style", "HD", "PIXELATED"}, {"seers_staff.style", "PIXELATED", "SECTION"}, {"pixel.effects", "false", "true"}, {"pixel.glowStyle", "SOFT", "OFF"}, {"pixel.shading", "FLAT", "VANILLA"}, {"pixel.switchAnimation", "false", "true"}, {"pixel.autoPixelate", "false", "true"}, {"katana.finish", "CRIMSON", "DAMASCUS"}, {"longbow.finish", "BONE", "GOLD"}, {"crescent_bow.finish", "SAPPHIRE", "GOLD"}, {"seers_staff.wear", "55", "20"}};
    private static final String WHEEL = "[{\"weapon\":\"katana\",\"style\":\"pixelated\"},{\"weapon\":\"longbow\",\"finish\":\"yew\",\"style\":\"hd\"}]";
    private static final String WHEEL_OTHER = "[{\"weapon\":\"dagger\"}]";
    private static final String PRESET = "FV Weapons Integration";
    private static final String OLD_PRESET = "FV Before 1.98";
    private static JsonObject original;
    private static final List<String> made;

    private WeaponsIntegration() {
    }

    private static void report(String line) {
        SelfTest.report("weapons integration: " + line);
    }

    private static Module weapons() {
        return FuriahsVisuals.instance.getModules().get("weapons");
    }

    private static WeaponsModule module() {
        return (WeaponsModule)WeaponsIntegration.weapons();
    }

    private static Setting setting(String id) {
        for (Setting s : WeaponsIntegration.weapons().getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        throw new IllegalArgumentException("no setting weapons." + id);
    }

    private static JsonElement json(String value) {
        if (value.startsWith("[")) {
            return new JsonParser().parse(value);
        }
        if (value.equals("true") || value.equals("false")) {
            return new JsonPrimitive(Boolean.valueOf(Boolean.parseBoolean(value)));
        }
        if (value.matches("-?[0-9.]+")) {
            return new JsonPrimitive((Number)Double.parseDouble(value));
        }
        return new JsonPrimitive(value);
    }

    private static boolean is(Setting s, String value) {
        JsonElement now = s.toJson();
        s.fromJson(WeaponsIntegration.json(value));
        JsonElement want = s.toJson();
        s.fromJson(now);
        return now.equals(want);
    }

    static void begin() {
        original = FuriahsVisuals.instance.getConfig().snapshot();
    }

    private static List<String> cards(List<SearchResult> results) {
        ArrayList<String> out = new ArrayList<String>();
        for (SearchResult r : results) {
            if (r.entry.kind != SearchEntry.Kind.ITEM || r.entry.row == null || !"cards".equals(r.entry.row.getId()) || r.entry.key == null) continue;
            out.add(String.valueOf(r.entry.key));
        }
        return out;
    }

    private static boolean hasSetting(List<SearchResult> results, String id) {
        for (SearchResult r : results) {
            if (r.entry.kind != SearchEntry.Kind.SETTING || r.entry.row == null || !r.entry.row.getId().equals(id)) continue;
            return true;
        }
        return false;
    }

    static void search(Minecraft mc) {
        FuriahScreen s = SelfTest.screen(mc);
        StringBuilder missed = new StringBuilder();
        int found = 0;
        for (String word : STYLE_WORDS) {
            s.searchForTest(word);
            if (WeaponsIntegration.hasSetting(s.searchResultsForTest(), "style")) {
                ++found;
                continue;
            }
            missed.append(" '").append(word).append('\'');
        }
        WeaponsIntegration.report(String.format(Locale.ROOT, "Weapon Style found by %d of %d words%s", found, STYLE_WORDS.length, missed.length() == 0 ? "" : "; missed:" + missed));
        found = 0;
        missed.setLength(0);
        for (String id : NEW_WEAPONS) {
            String name = WeaponsIntegration.module().nameForTest(id);
            s.searchForTest(name);
            if (WeaponsIntegration.cards(s.searchResultsForTest()).contains(id)) {
                ++found;
                continue;
            }
            missed.append(' ').append(name);
        }
        WeaponsIntegration.report(String.format(Locale.ROOT, "the new weapons by name: %d of %d%s", found, NEW_WEAPONS.length, missed.length() == 0 ? "" : "; missed:" + missed));
        LinkedHashMap byCategory = new LinkedHashMap();
        for (String id : NEW_WEAPONS) {
            String c = WeaponsIntegration.module().categoryNameForTest(id);
            if (!byCategory.containsKey(c)) {
                byCategory.put(c, new ArrayList());
            }
            ((List)byCategory.get(c)).add(id);
        }
        StringBuilder cats = new StringBuilder();
        found = 0;
        for (Map.Entry e : byCategory.entrySet()) {
            s.searchForTest((String)e.getKey());
            List<String> got = WeaponsIntegration.cards(s.searchResultsForTest());
            int here = 0;
            for (String id : (List)e.getValue()) {
                here += got.contains(id) ? 1 : 0;
            }
            found += here;
            cats.append(String.format(Locale.ROOT, " \"%s\" %d of %d new (%d cards);", e.getKey(), here, ((List)e.getValue()).size(), got.size()));
        }
        WeaponsIntegration.report(String.format(Locale.ROOT, "the new weapons by their category: %d of %d:%s", found, NEW_WEAPONS.length, cats));
        for (String[] t : TAGS) {
            s.searchForTest(t[0]);
            List<String> list = WeaponsIntegration.cards(s.searchResultsForTest());
            StringBuilder want = new StringBuilder();
            int hits = 0;
            for (int i = 1; i < t.length; ++i) {
                boolean hit = list.contains(t[i]);
                hits += hit ? 1 : 0;
                want.append(hit ? " " : " !").append(t[i]);
            }
            WeaponsIntegration.report(String.format(Locale.ROOT, "\"%s\" finds %d of %d (%s), all its cards: %s", t[0], hits, t.length - 1, want.toString().trim(), list));
        }
        StringBuilder fins = new StringBuilder();
        found = 0;
        for (String string : NEW_FINISHES) {
            s.searchForTest(string);
            List<SearchResult> results = s.searchResultsForTest();
            int finishRows = 0;
            for (SearchResult r : results) {
                if (r.entry.row == null || !r.entry.row.getId().endsWith(".finish")) continue;
                ++finishRows;
            }
            int weaponCards = WeaponsIntegration.cards(results).size();
            found += finishRows > 0 || weaponCards > 0 ? 1 : 0;
            fins.append(String.format(Locale.ROOT, " %s (%d cards, %d Finish options);", string, weaponCards, finishRows));
        }
        WeaponsIntegration.report(String.format(Locale.ROOT, "the new finishes by name: %d of %d:%s", found, NEW_FINISHES.length, fins));
        found = 0;
        missed.setLength(0);
        for (String string : NEW_OPTIONS) {
            s.searchForTest(string[0]);
            if (WeaponsIntegration.hasSetting(s.searchResultsForTest(), string[1])) {
                ++found;
                continue;
            }
            missed.append(" '").append(string[0]).append('\'');
        }
        s.searchForTest("katana style");
        boolean own = WeaponsIntegration.hasSetting(s.searchResultsForTest(), "katana.style");
        WeaponsIntegration.report(String.format(Locale.ROOT, "the new options by name: %d of %d%s; a weapon's own Style (\"katana style\"): %s", found, NEW_OPTIONS.length, missed.length() == 0 ? "" : "; missed:" + missed, own ? "found" : "MISSED"));
        s.searchForTest("");
    }

    static void globalSearch(Minecraft mc) {
        FuriahScreen s = SelfTest.screen(mc);
        String[] words = new String[]{"Weapon Style", "Seer's Staff", "Moonsilver", "Auto-Pixelate", "voxel"};
        int found = 0;
        StringBuilder missed = new StringBuilder();
        for (String w : words) {
            s.globalSearchForTest(w);
            boolean hit = false;
            for (String line : s.globalResultsForTest()) {
                if (!line.contains("Weapons")) continue;
                hit = true;
                break;
            }
            if (hit) {
                ++found;
                continue;
            }
            missed.append(" '").append(w).append('\'');
        }
        s.globalSearchForTest("");
        WeaponsIntegration.report(String.format(Locale.ROOT, "the search through every section finds under Weapons %d of %d%s", found, words.length, missed.length() == 0 ? "" : "; missed:" + missed));
    }

    static void presets() {
        String imported;
        PresetManager presets = FuriahsVisuals.instance.getPresets();
        for (String[] v : ROUND_TRIP) {
            WeaponsIntegration.setting(v[0]).fromJson(WeaponsIntegration.json(v[1]));
        }
        WeaponsIntegration.setting("wheel.slots").fromJson(WeaponsIntegration.json(WHEEL));
        String error = presets.create(PRESET);
        made.add(PRESET);
        PresetManager.Preset p = presets.find(PRESET);
        String code = p == null ? null : presets.exportCode(p);
        for (String string : ROUND_TRIP) {
            WeaponsIntegration.setting(string[0]).fromJson(WeaponsIntegration.json(string[2]));
        }
        WeaponsIntegration.setting("wheel.slots").fromJson(WeaponsIntegration.json(WHEEL_OTHER));
        String string = imported = code == null ? "!no code" : presets.importCode(code);
        if (!imported.startsWith("!")) {
            made.add(imported);
            presets.load(presets.find(imported));
        }
        int back = 0;
        StringBuilder wrong = new StringBuilder();
        for (String[] v : ROUND_TRIP) {
            if (WeaponsIntegration.is(WeaponsIntegration.setting(v[0]), v[1])) {
                ++back;
                continue;
            }
            wrong.append(' ').append(v[0]).append('=').append(WeaponsIntegration.setting(v[0]).toJson());
        }
        boolean bl = WeaponsIntegration.setting("wheel.slots").toJson().equals(new JsonParser().parse(WHEEL));
        WeaponsIntegration.report(String.format(Locale.ROOT, "preset and share code: saved %s, code %d characters, imported as \"%s\": %d of %d values back, the wheel's slot styles %s%s", error == null ? "ok" : error, code == null ? 0 : code.length(), imported, back, ROUND_TRIP.length, bl ? "back" : "NOT back (" + WeaponsIntegration.setting("wheel.slots").toJson() + ")", wrong.length() == 0 ? "" : "; wrong:" + wrong));
    }

    static void oldPreset() {
        PresetManager presets = FuriahsVisuals.instance.getPresets();
        JsonObject config = FuriahsVisuals.instance.getConfig().snapshot();
        JsonObject m = config.getAsJsonObject("modules").getAsJsonObject("weapons");
        Iterator it = m.entrySet().iterator();
        int removed = 0;
        while (it.hasNext()) {
            String key = (String)((Map.Entry)it.next()).getKey();
            if (!WeaponsIntegration.isNewSetting(key)) continue;
            it.remove();
            ++removed;
        }
        m.addProperty("katana.finish", "GOLD");
        JsonArray slots = new JsonArray();
        JsonObject slot = new JsonObject();
        slot.addProperty("weapon", "katana");
        slots.add((JsonElement)slot);
        m.add("wheel.slots", (JsonElement)slots);
        WeaponsIntegration.setting("style").fromJson(WeaponsIntegration.json("PIXELATED"));
        WeaponsIntegration.setting("pixel.glowStyle").fromJson(WeaponsIntegration.json("OFF"));
        WeaponsIntegration.setting("seers_staff.wear").fromJson(WeaponsIntegration.json("80"));
        String imported = presets.importCode(WeaponsIntegration.code(OLD_PRESET, config));
        if (!imported.startsWith("!")) {
            made.add(imported);
            presets.load(presets.find(imported));
        }
        int atDefault = 0;
        int newOnes = 0;
        StringBuilder off = new StringBuilder();
        for (Setting s : WeaponsIntegration.weapons().getSettings()) {
            if (!WeaponsIntegration.isNewSetting(s.getId())) continue;
            ++newOnes;
            if (s.toJson().equals(WeaponsIntegration.defaultOf(s))) {
                ++atDefault;
                continue;
            }
            if (off.length() >= 300) continue;
            off.append(' ').append(s.getId()).append('=').append(s.toJson());
        }
        boolean hd = WeaponsIntegration.is(WeaponsIntegration.setting("style"), "HD");
        boolean gold = WeaponsIntegration.is(WeaponsIntegration.setting("katana.finish"), "GOLD");
        WeaponsIntegration.report(String.format(Locale.ROOT, "a preset from before the update (\"%s\", %d new settings left out): Weapon Style %s, %d of %d new settings at their defaults, the Katana's Gold finish %s%s", imported, removed, hd ? "HD" : "NOT HD (" + WeaponsIntegration.setting("style").toJson() + ")", atDefault, newOnes, gold ? "kept" : "NOT kept", off.length() == 0 ? "" : "; not at default:" + off));
    }

    private static boolean isNewSetting(String id) {
        if (id.equals("style") || id.endsWith(".style") || id.startsWith("pixel.")) {
            return true;
        }
        for (String w : NEW_WEAPONS) {
            if (!id.startsWith(w + ".")) continue;
            return true;
        }
        return false;
    }

    private static JsonElement defaultOf(Setting s) {
        JsonElement now = s.toJson();
        s.reset();
        JsonElement d = s.toJson();
        s.fromJson(now);
        return d;
    }

    static void restore() {
        PresetManager presets = FuriahsVisuals.instance.getPresets();
        for (String name : made) {
            PresetManager.Preset p = presets.find(name);
            if (p == null) continue;
            presets.delete(p);
        }
        made.clear();
        if (original != null) {
            FuriahsVisuals.instance.getConfig().apply(original);
        }
    }

    private static String code(String name, JsonObject config) {
        JsonObject body = new JsonObject();
        body.addProperty("name", name);
        body.add("config", (JsonElement)config);
        byte[] json = body.toString().getBytes(StandardCharsets.UTF_8);
        Deflater deflater = new Deflater(9);
        deflater.setInput(json);
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        while (!deflater.finished()) {
            out.write(buf, 0, deflater.deflate(buf));
        }
        deflater.end();
        return "FVP1-" + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    static {
        made = new ArrayList<String>();
    }
}


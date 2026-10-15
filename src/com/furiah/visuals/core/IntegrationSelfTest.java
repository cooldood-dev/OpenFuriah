/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.fx.kit.KitTextures;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.search.SearchEntry;
import com.furiah.visuals.gui.search.SearchResult;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.zip.Deflater;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

final class IntegrationSelfTest {
    private static final String[] SECTIONS = new String[]{"hit_effect", "kill_effects", "landing_impact", "trails"};
    private static final String[] SETTING = new String[]{"shadowburst.density", "consumed.crumbleSpeed", "shadowpool.ringSize", "mercury.dropSize"};
    private static final double[] VALUE = new double[]{85.0, 150.0, 120.0, 135.0};
    private static final double[] OTHER = new double[]{35.0, 75.0, 70.0, 60.0};
    private static final String[] NEW_STYLE = new String[]{HitStyle.THORN_LASH.name(), KillStyle.OVERGROWTH.name(), LandingStyle.CHROME_SPLASH.name(), TrailStyle.MERCURY.name()};
    private static final String[] OLD_STYLE = new String[]{HitStyle.VORTEX.name(), KillStyle.RAGDOLL.name(), LandingStyle.JUMP_CIRCLES.name(), TrailStyle.RIBBON.name()};
    private static final String PRESET = "FV Integration";
    private static final String OLD_PRESET = "FV Before 1.67";
    private static int step;
    private static JsonObject original;
    private static final List<String> made;

    private IntegrationSelfTest() {
    }

    private static void report(String line) {
        SelfTest.report("integration: " + line);
    }

    private static Module module(String id) {
        return FuriahsVisuals.instance.getModules().get(id);
    }

    private static Setting setting(Module m, String id) {
        for (Setting s : m.getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        throw new IllegalArgumentException("no setting " + m.getId() + "." + id);
    }

    private static List<Enum<?>> newStyles(int section) {
        HitStyle[] all = section == 0 ? HitStyle.values() : (section == 1 ? KillStyle.values() : (section == 2 ? LandingStyle.values() : TrailStyle.values()));
        ArrayList out = new ArrayList();
        for (HitStyle e : all) {
            boolean isNew;
            boolean bl = e instanceof HitStyle ? e.isNew() : (e instanceof KillStyle ? ((KillStyle)((Object)e)).isNew() : (isNew = e instanceof LandingStyle ? ((LandingStyle)((Object)e)).isNew() : ((TrailStyle)((Object)e)).isNew()));
            if (!isNew) continue;
            out.add(e);
        }
        return out;
    }

    private static boolean hasCard(List<SearchResult> results, String name) {
        for (SearchResult r : results) {
            if (r.entry.kind != SearchEntry.Kind.CARD || !r.entry.label.equals(name)) continue;
            return true;
        }
        return false;
    }

    static int step(Minecraft mc) {
        int k;
        if ((k = step++) == 0) {
            original = FuriahsVisuals.instance.getConfig().snapshot();
            mc.field_71474_y.field_74319_N = false;
            mc.func_147108_a((GuiScreen)new FuriahScreen(null));
            return 20;
        }
        if (k <= SECTIONS.length * 2) {
            int section = (k - 1) / 2;
            FuriahScreen s = SelfTest.screen(mc);
            if ((k - 1) % 2 == 0) {
                s.selectModuleForTest(SECTIONS[section]);
                return 4;
            }
            int byName = 0;
            int byWord = 0;
            StringBuilder missed = new StringBuilder();
            List<Enum<?>> styles = IntegrationSelfTest.newStyles(section);
            for (Enum<?> e : styles) {
                String[] words;
                String word;
                Displayable d = (Displayable)((Object)e);
                s.searchForTest(d.displayName());
                if (IntegrationSelfTest.hasCard(s.searchResultsForTest(), d.displayName())) {
                    ++byName;
                } else {
                    missed.append(" name:").append(d.displayName());
                }
                if ((word = (words = d.keywords()) == null || words.length == 0 ? null : words[words.length > 1 ? 1 : 0]) == null) continue;
                s.searchForTest(word);
                if (IntegrationSelfTest.hasCard(s.searchResultsForTest(), d.displayName())) {
                    ++byWord;
                    continue;
                }
                missed.append(" '").append(word).append("':").append(d.displayName());
            }
            s.searchForTest("");
            IntegrationSelfTest.report(String.format(Locale.ROOT, "%s search: by name %d of %d, by a keyword %d of %d%s", SECTIONS[section], byName, styles.size(), byWord, styles.size(), missed.length() == 0 ? "" : "; missed" + missed));
            return 2;
        }
        switch (k - SECTIONS.length * 2) {
            case 1: {
                FuriahScreen s = SelfTest.screen(mc);
                int found = 0;
                int total = 0;
                StringBuilder missed = new StringBuilder();
                for (int section = 0; section < SECTIONS.length; ++section) {
                    String page = IntegrationSelfTest.module(SECTIONS[section]).getName();
                    for (Enum<?> e : IntegrationSelfTest.newStyles(section)) {
                        String name = ((Displayable)((Object)e)).displayName();
                        ++total;
                        s.globalSearchForTest(name);
                        boolean hit = false;
                        for (String line : s.globalResultsForTest()) {
                            if (!line.contains(page) || !line.contains(name)) continue;
                            hit = true;
                            break;
                        }
                        if (hit) {
                            ++found;
                            continue;
                        }
                        missed.append(' ').append(name);
                    }
                }
                s.globalSearchForTest("");
                IntegrationSelfTest.report(String.format(Locale.ROOT, "the search through every section: %d of %d new styles by name, under their section%s", found, total, missed.length() == 0 ? "" : "; missed:" + missed));
                return 2;
            }
            case 2: {
                String imported;
                PresetManager presets = FuriahsVisuals.instance.getPresets();
                for (int i = 0; i < SECTIONS.length; ++i) {
                    Module m = IntegrationSelfTest.module(SECTIONS[i]);
                    IntegrationSelfTest.setting(m, "style").fromJson((JsonElement)new JsonPrimitive(NEW_STYLE[i]));
                    IntegrationSelfTest.setting(m, SETTING[i]).fromJson((JsonElement)new JsonPrimitive((Number)VALUE[i]));
                }
                String error = presets.create(PRESET);
                made.add(PRESET);
                PresetManager.Preset p = presets.find(PRESET);
                String code = p == null ? null : presets.exportCode(p);
                for (int i = 0; i < SECTIONS.length; ++i) {
                    Module m = IntegrationSelfTest.module(SECTIONS[i]);
                    IntegrationSelfTest.setting(m, "style").fromJson((JsonElement)new JsonPrimitive(OLD_STYLE[i]));
                    IntegrationSelfTest.setting(m, SETTING[i]).fromJson((JsonElement)new JsonPrimitive((Number)OTHER[i]));
                }
                String string = imported = code == null ? "!no code" : presets.importCode(code);
                if (!imported.startsWith("!")) {
                    made.add(imported);
                    presets.load(presets.find(imported));
                }
                int same = 0;
                StringBuilder got = new StringBuilder();
                for (int i = 0; i < SECTIONS.length; ++i) {
                    Module m = IntegrationSelfTest.module(SECTIONS[i]);
                    String style = IntegrationSelfTest.setting(m, "style").toJson().getAsString();
                    double value = IntegrationSelfTest.setting(m, SETTING[i]).toJson().getAsDouble();
                    same += (style.equals(NEW_STYLE[i]) ? 1 : 0) + (Math.abs(value - VALUE[i]) < 1.0E-6 ? 1 : 0);
                    got.append(' ').append(style).append(' ').append(SETTING[i]).append('=').append(value);
                }
                IntegrationSelfTest.report(String.format(Locale.ROOT, "preset and share code: saved %s, code %d characters, imported as \"%s\": %d of 8 values back (%s)", error == null ? "ok" : error, code == null ? 0 : code.length(), imported, same, got.toString().trim()));
                return 4;
            }
            case 3: {
                PresetManager presets = FuriahsVisuals.instance.getPresets();
                JsonObject config = FuriahsVisuals.instance.getConfig().snapshot();
                JsonObject modules = config.getAsJsonObject("modules");
                for (int i = 0; i < SECTIONS.length; ++i) {
                    JsonObject m = modules.getAsJsonObject(SECTIONS[i]);
                    m.addProperty("style", OLD_STYLE[i]);
                    m.remove(SETTING[i]);
                }
                String imported = presets.importCode(IntegrationSelfTest.code(OLD_PRESET, config));
                if (!imported.startsWith("!")) {
                    made.add(imported);
                    presets.load(presets.find(imported));
                }
                int ok = 0;
                StringBuilder got = new StringBuilder();
                for (int i = 0; i < SECTIONS.length; ++i) {
                    Module m = IntegrationSelfTest.module(SECTIONS[i]);
                    Setting s = IntegrationSelfTest.setting(m, SETTING[i]);
                    String style = IntegrationSelfTest.setting(m, "style").toJson().getAsString();
                    boolean atDefault = s.toJson().equals(IntegrationSelfTest.defaultOf(s));
                    ok += (style.equals(OLD_STYLE[i]) ? 1 : 0) + (atDefault ? 1 : 0);
                    got.append(' ').append(style).append(' ').append(SETTING[i]).append(atDefault ? " default" : "=" + s.toJson());
                }
                IntegrationSelfTest.report(String.format(Locale.ROOT, "a preset from before the update (\"%s\"): %d of 8 right: the old styles kept, the new settings at their defaults (%s)", imported, ok, got.toString().trim()));
                return 4;
            }
            case 4: {
                int follow = 0;
                int inGlobal = 0;
                int colors = 0;
                ArrayList<String> stays = new ArrayList<String>();
                FuriahsVisuals.instance.setAllEffectsToGlobal();
                for (String id : SECTIONS) {
                    for (Setting s : IntegrationSelfTest.module(id).getSettings()) {
                        if (!(s instanceof ColorSetting)) continue;
                        ColorSetting c = (ColorSetting)s;
                        ++colors;
                        if (c.followsSetAll()) {
                            ++follow;
                            inGlobal += c.getMode() == ColorSetting.Mode.GLOBAL ? 1 : 0;
                            continue;
                        }
                        stays.add(id + "." + c.getId());
                    }
                }
                IntegrationSelfTest.report(String.format(Locale.ROOT, "Set all effects to Global: %d colors in the four sections, %d follow it, %d of them now Global; left alone by design (%d): %s", colors, follow, inGlobal, stays.size(), stays));
                FuriahsVisuals.instance.getConfig().apply(original);
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.head iron_helmet");
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.chest iron_chestplate");
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.legs iron_leggings");
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.feet iron_boots");
                return 20;
            }
            case 5: {
                Module misc = IntegrationSelfTest.module("misc");
                int shown = IntegrationSelfTest.armorOf(new BodyProxy.Snapshot().capture((EntityPlayer)mc.field_71439_g, 1.0f));
                misc.setEnabled(true);
                IntegrationSelfTest.setting(misc, "armor.enabled").fromJson((JsonElement)new JsonPrimitive(Boolean.valueOf(true)));
                for (Setting s : misc.getSettings()) {
                    if (!s.getId().startsWith("armor.me.")) continue;
                    s.fromJson((JsonElement)new JsonPrimitive(Boolean.valueOf(true)));
                }
                int hidden = IntegrationSelfTest.armorOf(new BodyProxy.Snapshot().capture((EntityPlayer)mc.field_71439_g, 1.0f));
                IntegrationSelfTest.report(String.format(Locale.ROOT, "Hide Armor: a body copy of you wears %d of 4 pieces; with Misc hiding all of yours, %d (expected 4, then 0)", shown, hidden));
                FuriahsVisuals.instance.getConfig().apply(original);
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.head air");
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.chest air");
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.legs air");
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.feet air");
                return 4;
            }
            case 6: {
                IntegrationSelfTest.report("kit textures: " + KitTextures.stateForTest());
                PresetManager presets = FuriahsVisuals.instance.getPresets();
                for (String name : made) {
                    PresetManager.Preset p = presets.find(name);
                    if (p == null) continue;
                    presets.delete(p);
                }
                FuriahsVisuals.instance.getConfig().apply(original);
                mc.func_147108_a(null);
                return 4;
            }
        }
        return -1;
    }

    private static int armorOf(BodyProxy.Snapshot s) {
        int n = 0;
        for (ItemStack a : s.armor) {
            n += a != null ? 1 : 0;
        }
        return n;
    }

    private static JsonElement defaultOf(Setting s) {
        JsonElement now = s.toJson();
        s.reset();
        JsonElement d = s.toJson();
        s.fromJson(now);
        return d;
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


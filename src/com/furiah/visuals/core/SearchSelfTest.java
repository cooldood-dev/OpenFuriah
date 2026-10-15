/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.search.SearchResult;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Setting;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

final class SearchSelfTest {
    private static final String[] QUERIES = new String[]{"a", "op", "opac", "glow size", "opcity", "color", "speed fast", "zzz", "distance range"};
    private static int step;
    private static float worstMicros;
    private static String worst;
    private static boolean trailsBefore;

    private SearchSelfTest() {
    }

    private static FuriahScreen s(Minecraft mc) {
        return SelfTest.screen(mc);
    }

    private static void shot(Minecraft mc, String name) {
        SelfTest.screenshot(mc, "search_" + name);
    }

    private static void report(String line) {
        SelfTest.report("Search: " + line);
    }

    private static KillEffectsModule kill() {
        return FuriahsVisuals.instance.getKillEffects();
    }

    private static Setting setting(Module m, String id) {
        for (Setting s : m.getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        throw new IllegalArgumentException("no setting " + id);
    }

    private static String top(List<SearchResult> results, int max) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < results.size() && i < max; ++i) {
            SearchResult r = results.get(i);
            if (b.length() > 0) {
                b.append(", ");
            }
            b.append(r.entry.label);
            if (r.entry.group != null) {
                b.append(" [").append(r.entry.group).append(']');
            }
            b.append(" (").append(r.tier).append(')');
        }
        return results.size() + " results: " + b;
    }

    static int step(Minecraft mc) {
        switch (step++) {
            case 0: {
                mc.field_71474_y.field_74319_N = false;
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 1: {
                SearchSelfTest.s(mc).selectModuleForTest("glow");
                SearchSelfTest.s(mc).searchForTest("opac");
                return 14;
            }
            case 2: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Glow, 'opac': " + SearchSelfTest.top(s.searchResultsForTest(), 4) + "; rows " + s.searchRowsForTest());
                SearchSelfTest.shot(mc, "01_glow_opac");
                s.searchForTest("opcity");
                return 8;
            }
            case 3: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Glow, 'opcity' (one typo): " + SearchSelfTest.top(s.searchResultsForTest(), 3));
                s.selectModuleForTest("particles");
                s.searchForTest("glow size");
                return 14;
            }
            case 4: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Particles, 'glow size': " + SearchSelfTest.top(s.searchResultsForTest(), 3) + "; rows " + s.searchRowsForTest());
                SearchSelfTest.shot(mc, "02_particles_glow_size");
                s.selectModuleForTest("ambience");
                s.searchForTest("hexagon");
                return 14;
            }
            case 5: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Ambience, 'hexagon': " + SearchSelfTest.top(s.searchResultsForTest(), 3) + "; rows " + s.searchRowsForTest());
                SearchSelfTest.shot(mc, "03_ambience_hexagon");
                s.selectModuleForTest("target_aura");
                s.searchForTest("rainbow");
                return 14;
            }
            case 6: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Target Aura, 'rainbow': " + SearchSelfTest.top(s.searchResultsForTest(), 5));
                SearchSelfTest.shot(mc, "04_target_aura_rainbow");
                SearchSelfTest.kill().style.set(KillStyle.RAGDOLL);
                s.selectModuleForTest("kill_effects");
                s.searchForTest("trails");
                return 14;
            }
            case 7: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Kill Effects, 'trails' (Ragdoll selected): rows " + s.searchRowsForTest());
                SearchSelfTest.shot(mc, "05_kill_other_styles");
                BooleanSetting trails = (BooleanSetting)SearchSelfTest.setting(SearchSelfTest.kill(), "firework.trail");
                trailsBefore = trails.get();
                boolean clicked = s.clickResultForTest("Trails");
                SearchSelfTest.report("Firework's Trails clicked in the results (" + clicked + "): " + trailsBefore + " -> " + trails.get() + ", the selected style is still " + SearchSelfTest.kill().style.get());
                return 8;
            }
            case 8: {
                SearchSelfTest.s(mc).useStyleForTest("Firework");
                return 10;
            }
            case 9: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("'Use this style' on Firework: the selected style is " + SearchSelfTest.kill().style.get() + "; rows now " + s.searchRowsForTest());
                ((BooleanSetting)SearchSelfTest.setting(SearchSelfTest.kill(), "firework.trail")).set(trailsBefore);
                SearchSelfTest.kill().style.set(KillStyle.RAGDOLL);
                s.searchForTest("");
                SearchSelfTest.report("Detection folded before searching: " + s.groupFoldedForTest("Detection"));
                s.searchForTest("credit");
                return 12;
            }
            case 10: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("'credit': rows " + s.searchRowsForTest() + "; Detection still folded in the section: " + s.groupFoldedForTest("Detection"));
                SearchSelfTest.shot(mc, "06_kill_folded_group_match");
                s.searchForTest("");
                return 12;
            }
            case 11: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("search cleared: Detection folded: " + s.groupFoldedForTest("Detection"));
                s.selectModuleForTest("watermark");
                s.searchForTest("glint strength");
                return 12;
            }
            case 12: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("WaterMark, 'glint strength': " + SearchSelfTest.top(s.searchResultsForTest(), 3));
                s.keyForTest('\u0000', 28, false);
                return 24;
            }
            case 13: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report(String.format(Locale.ROOT, "Enter: the search is '%s', pulsing: %s, the list glides to %.0f", s.searchTextForTest(), s.pulseForTest(), Float.valueOf(s.listScrollForTest())));
                SearchSelfTest.shot(mc, "07_show_in_section");
                return 20;
            }
            case 14: {
                FuriahScreen s = SearchSelfTest.s(mc);
                s.keyForTest('o', 24, false);
                s.keyForTest('p', 25, false);
                SearchSelfTest.report("typed 'op' with nothing focused: the bar has '" + s.searchTextForTest() + "', and the keyboard: " + s.searchFocusedForTest());
                int menuKey = Keybinds.openMenu != null ? Keybinds.openMenu.func_151463_i() : 54;
                s.keyForTest('\u0000', menuKey, false);
                s.keyForTest('e', 18, false);
                SearchSelfTest.report("the menu key and 'e' (inventory) while typing: menu closing " + s.closingForTest() + ", the bar has '" + s.searchTextForTest() + "'");
                s.keyForTest('\u0000', 1, false);
                SearchSelfTest.report("Esc: the bar has '" + s.searchTextForTest() + "', keyboard " + s.searchFocusedForTest() + ", menu closing " + s.closingForTest());
                s.keyForTest('f', 33, true);
                SearchSelfTest.report("Ctrl+F: the bar has the keyboard: " + s.searchFocusedForTest());
                s.keyForTest('\u0000', 1, false);
                SearchSelfTest.report("Esc on the empty bar: keyboard " + s.searchFocusedForTest() + ", menu closing " + s.closingForTest());
                s.keyForTest('\u0000', 1, false);
                SearchSelfTest.report("Esc again: menu closing " + s.closingForTest());
                return 20;
            }
            case 15: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 16: {
                FuriahScreen s = SearchSelfTest.s(mc);
                s.selectModuleForTest("glow");
                s.searchForTest("glow");
                s.selectModuleForTest("particles");
                s.searchForTest("size");
                s.selectModuleForTest("glow");
                s.searchRowsForTest();
                String glow = s.searchTextForTest();
                s.selectModuleForTest("particles");
                s.searchRowsForTest();
                SearchSelfTest.report("switching sections: Glow kept '" + glow + "', Particles kept '" + s.searchTextForTest() + "'");
                mc.func_147108_a(null);
                return 10;
            }
            case 17: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 18: {
                FuriahScreen s = SearchSelfTest.s(mc);
                s.selectModuleForTest("particles");
                s.searchRowsForTest();
                String particles = s.searchTextForTest();
                s.selectModuleForTest("glow");
                s.searchRowsForTest();
                SearchSelfTest.report("menu closed and opened again: Particles '" + particles + "', Glow '" + s.searchTextForTest() + "'");
                s.searchForTest("opqcitx");
                return 30;
            }
            case 19: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Glow, 'opqcitx': " + s.searchResultsForTest().size() + " results, did you mean: " + s.didYouMeanForTest() + "; rows " + s.searchRowsForTest());
                SearchSelfTest.shot(mc, "08_did_you_mean");
                s.searchForTest("snowfall");
                return 30;
            }
            case 20: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Glow, 'snowfall': " + s.searchResultsForTest().size() + " results here, " + s.searchOtherCountForTest() + " in other sections; rows " + s.searchRowsForTest());
                SearchSelfTest.shot(mc, "09_other_sections");
                s.openOtherForTest(0);
                return 24;
            }
            case 21: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("opened from there: page " + s.pageForTest() + ", search '" + s.searchTextForTest() + "', rows " + s.searchRowsForTest());
                SearchSelfTest.shot(mc, "10_opened_other_section");
                s.selectModuleForTest("glow");
                s.searchForTest("opacity");
                return 30;
            }
            case 22: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Glow, 'opacity': " + SearchSelfTest.top(s.searchResultsForTest(), 2) + ", also " + s.searchOtherCountForTest() + " in other sections; rows " + s.searchRowsForTest());
                SearchSelfTest.shot(mc, "11_also_in_other_sections");
                worstMicros = 0.0f;
                for (Module m : FuriahsVisuals.instance.getModules().getModules()) {
                    s.selectModuleForTest(m.getId());
                    for (String q : QUERIES) {
                        s.searchForTest("");
                        s.searchForTest(q);
                        float us = s.searchMicrosForTest();
                        if (!(us > worstMicros)) continue;
                        worstMicros = us;
                        worst = m.getName() + " '" + q + "'";
                    }
                }
                SearchSelfTest.report(String.format(Locale.ROOT, "speed: the slowest of %d searches took %.0f \u00b5s (%s)", FuriahsVisuals.instance.getModules().getModules().size() * QUERIES.length, Float.valueOf(worstMicros), worst));
                s.searchForTest("");
                return 10;
            }
            case 23: {
                FuriahScreen s = SearchSelfTest.s(mc);
                s.openSettingsForTest();
                s.searchForTest("flash");
                return 14;
            }
            case 24: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Settings, 'flash': " + SearchSelfTest.top(s.searchResultsForTest(), 3) + "; rows " + s.searchRowsForTest());
                SearchSelfTest.shot(mc, "12_settings_flash");
                s.showPresetsForTest();
                s.searchForTest("zzzz");
                return 10;
            }
            case 25: {
                FuriahScreen s = SearchSelfTest.s(mc);
                SearchSelfTest.report("Presets, 'zzzz': " + s.presetMatchesForTest() + " presets listed");
                SearchSelfTest.shot(mc, "13_presets_no_match");
                s.searchForTest("");
                mc.func_147108_a(null);
                return 10;
            }
        }
        return -1;
    }

    static {
        worst = "";
    }
}


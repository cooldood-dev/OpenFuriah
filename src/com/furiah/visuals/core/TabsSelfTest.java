/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

final class TabsSelfTest {
    private static int step;
    private static Density.Mode viewBefore;
    private static boolean uiBefore;
    private static boolean chatBefore;
    private static int scaleBefore;
    private static int panelWBefore;
    private static int panelHBefore;
    private static boolean autoBefore;
    private static boolean fullBefore;

    private TabsSelfTest() {
    }

    private static UiModule ui() {
        return FuriahsVisuals.instance.getUi();
    }

    private static MiscModule misc() {
        return (MiscModule)FuriahsVisuals.instance.getModules().get("misc");
    }

    private static BooleanSetting bool(Module m, String id) {
        for (Setting s : m.getSettings()) {
            if (!s.getId().equals(id)) continue;
            return (BooleanSetting)s;
        }
        throw new IllegalArgumentException(id);
    }

    private static String shownPrefixes(FuriahScreen s) {
        LinkedHashMap<String, Integer> n = new LinkedHashMap<String, Integer>();
        for (String id : s.shownSettingsForTest()) {
            int dot = id.indexOf(46);
            String p = dot < 0 ? id : id.substring(0, dot);
            n.put(p, n.containsKey(p) ? (Integer)n.get(p) + 1 : 1);
        }
        return ((Object)n).toString();
    }

    private static void click(FuriahScreen s, float[] box) {
        s.clickForTest(box[0] + box[2] / 2.0f, box[1] + box[3] / 2.0f);
    }

    static int step(Minecraft mc) {
        FuriahScreen s = mc.field_71462_r instanceof FuriahScreen ? (FuriahScreen)mc.field_71462_r : null;
        UiModule u = TabsSelfTest.ui();
        switch (step++) {
            case 0: {
                viewBefore = MenuPrefs.VIEW_THEME.get();
                scaleBefore = MenuPrefs.GUI_SCALE.getInt();
                autoBefore = MenuPrefs.GUI_SCALE_AUTO.get();
                panelWBefore = MenuPrefs.PANEL_W.getInt();
                panelHBefore = MenuPrefs.PANEL_H.getInt();
                fullBefore = MenuPrefs.FULL_SCREEN.get();
                uiBefore = u.isEnabled();
                chatBefore = TabsSelfTest.bool(u, "chat.enabled").get();
                MenuPrefs.VIEW_THEME.set(Density.Mode.COMFORTABLE);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 1: {
                s.selectModuleForTest("ui");
                return 20;
            }
            case 2: {
                SelfTest.screenshot(mc, "tabs_01_ui_crosshair");
                SelfTest.report("tabs: UI's row: " + s.tabsForTest());
                SelfTest.report("tabs: UI's header buttons: " + s.headerActionsForTest());
                SelfTest.report("tabs: UI shows " + TabsSelfTest.shownPrefixes(s) + ", groups " + s.groupsForTest() + " (expected only crosshair's settings, on page " + s.subPageForTest() + ")");
                u.setEnabled(false);
                TabsSelfTest.bool(u, "chat.enabled").set(false);
                return 4;
            }
            case 3: {
                float[] chat = s.tabForTest("chat");
                s.clickForTest(chat[4], chat[5]);
                SelfTest.report("tabs: Chat's dot clicked (UI and Chat off before): chat.enabled " + TabsSelfTest.bool(u, "chat.enabled").get() + ", UI " + u.isEnabled() + " (expected true, true), page still " + s.subPageForTest() + " (expected crosshair)");
                TabsSelfTest.click(s, chat);
                return 12;
            }
            case 4: {
                SelfTest.screenshot(mc, "tabs_02_ui_chat");
                SelfTest.report("tabs: Chat opened: page " + s.subPageForTest() + ", shows " + TabsSelfTest.shownPrefixes(s) + ", groups " + s.groupsForTest());
                TabsSelfTest.click(s, s.switchForTest());
                SelfTest.report("tabs: header switch: UI " + u.isEnabled() + ", chat.enabled " + TabsSelfTest.bool(u, "chat.enabled").get() + " (expected false, true)");
                return 6;
            }
            case 5: {
                SelfTest.screenshot(mc, "tabs_03_section_off");
                TabsSelfTest.click(s, s.switchForTest());
                SelfTest.report("tabs: header switch again: UI " + u.isEnabled() + ", chat.enabled " + TabsSelfTest.bool(u, "chat.enabled").get() + " (expected true, true)");
                s.keyForTest('\t', 15, true, false);
                String next = s.subPageForTest();
                s.keyForTest('\t', 15, true, true);
                s.keyForTest('\t', 15, true, true);
                SelfTest.report("tabs: Ctrl+Tab -> " + next + " (expected nametag), Ctrl+Shift+Tab twice -> " + s.subPageForTest() + " (expected tab)");
                s.keyForTest('\t', 15, true, false);
                return 8;
            }
            case 6: {
                s.scrollForTest(120.0f);
                return 12;
            }
            case 7: {
                float chatScroll = s.listScrollForTest();
                TabsSelfTest.click(s, s.tabForTest("crosshair"));
                SelfTest.report(String.format(Locale.ROOT, "tabs: Chat scrolled to %.0f; Crosshair opened at %.0f", Float.valueOf(chatScroll), Float.valueOf(s.listScrollForTest())));
                return 10;
            }
            case 8: {
                TabsSelfTest.click(s, s.tabForTest("chat"));
                return 12;
            }
            case 9: {
                SelfTest.report(String.format(Locale.ROOT, "tabs: back on Chat: scrolled to %.0f (expected about 120)", Float.valueOf(s.listScrollForTest())));
                float[] row = s.tabForTest("tab");
                float before = s.listScrollForTest();
                s.wheelForTest(row[0] + 3.0f, row[1] + row[3] / 2.0f, -120);
                SelfTest.report(String.format(Locale.ROOT, "tabs: wheel over the tabs: scroll %.0f -> %.0f (expected more), page %s (expected chat)", Float.valueOf(before), Float.valueOf(s.listScrollForTest()), s.subPageForTest()));
                s.searchForTest("background");
                return 8;
            }
            case 10: {
                SelfTest.screenshot(mc, "tabs_04_search_counts");
                SelfTest.report("tabs: search 'background': counts " + s.tabCountsForTest());
                SelfTest.report("tabs: search rows: " + s.searchRowsForTest());
                float before = s.searchScrollForTest();
                TabsSelfTest.click(s, s.tabForTest("nametag"));
                SelfTest.report(String.format(Locale.ROOT, "tabs: Nametag clicked while searching: results scroll %.0f -> %.0f, page %s (expected chat)", Float.valueOf(before), Float.valueOf(s.searchScrollForTest()), s.subPageForTest()));
                return 8;
            }
            case 11: {
                SelfTest.screenshot(mc, "tabs_05_search_nametag");
                s.searchForTest("player heads");
                return 6;
            }
            case 12: {
                SelfTest.report("tabs: search 'player heads': " + s.searchRowsForTest());
                SelfTest.report("tabs: picked its result: " + s.jumpResultForTest("Player Heads") + " -> page " + s.subPageForTest() + " (expected tab), search \"" + s.searchTextForTest() + "\" (expected empty)");
                return 12;
            }
            case 13: {
                SelfTest.screenshot(mc, "tabs_06_revealed");
                s.pressForTest(s.tabForTest("scoreboard")[0] + 8.0f, s.tabForTest("scoreboard")[1] + 6.0f, 1);
                SelfTest.report("tabs: right-click on Scoreboard: menu open " + Popovers.isOpen());
                return 6;
            }
            case 14: {
                SelfTest.screenshot(mc, "tabs_07_tab_menu");
                Popovers.close();
                s.tabModeForTest(1);
                return 6;
            }
            case 15: {
                SelfTest.screenshot(mc, "tabs_08_short_names");
                SelfTest.report("tabs: shortened: " + s.tabsForTest());
                s.tabModeForTest(2);
                return 6;
            }
            case 16: {
                SelfTest.screenshot(mc, "tabs_09_icons");
                SelfTest.report("tabs: icons only: " + s.tabsForTest());
                s.tabModeForTest(3);
                return 6;
            }
            case 17: {
                SelfTest.screenshot(mc, "tabs_10_more");
                SelfTest.report("tabs: \u22ef: " + s.tabsForTest());
                float[] more = s.tabMoreForTest();
                if (more != null) {
                    TabsSelfTest.click(s, more);
                }
                return 6;
            }
            case 18: {
                SelfTest.screenshot(mc, "tabs_11_more_menu");
                SelfTest.report("tabs: \u22ef clicked: menu open " + Popovers.isOpen());
                Popovers.close();
                s.tabModeForTest(-1);
                MenuPrefs.FULL_SCREEN.set(false);
                MenuPrefs.PANEL_W.set(1.0);
                MenuPrefs.PANEL_H.set(1.0);
                MenuPrefs.GUI_SCALE_AUTO.set(false);
                MenuPrefs.GUI_SCALE.set(200.0);
                return 30;
            }
            case 19: {
                SelfTest.screenshot(mc, "tabs_12_small_panel");
                SelfTest.report("tabs: small panel at 200%: " + s.tabsForTest());
                SelfTest.report("tabs: small panel's header buttons: " + s.headerActionsForTest());
                MenuPrefs.GUI_SCALE.set(scaleBefore);
                MenuPrefs.GUI_SCALE_AUTO.set(autoBefore);
                MenuPrefs.PANEL_W.set(panelWBefore);
                MenuPrefs.PANEL_H.set(panelHBefore);
                MenuPrefs.FULL_SCREEN.set(fullBefore);
                MenuPrefs.VIEW_THEME.set(Density.Mode.COMPACT);
                return 30;
            }
            case 20: {
                SelfTest.screenshot(mc, "tabs_13_compact");
                SelfTest.report("tabs: Compact: " + s.tabsForTest());
                MenuPrefs.VIEW_THEME.set(Density.Mode.DENSE);
                return 20;
            }
            case 21: {
                SelfTest.screenshot(mc, "tabs_14_dense");
                SelfTest.report("tabs: Dense: " + s.tabsForTest() + "; header " + s.headerActionsForTest());
                MenuPrefs.VIEW_THEME.set(Density.Mode.COMFORTABLE);
                TabsSelfTest.click(s, s.tabForTest("look"));
                return 15;
            }
            case 22: {
                SelfTest.screenshot(mc, "tabs_15_shared_look");
                SelfTest.report("tabs: Shared look shows " + s.shownSettingsForTest() + " (expected lookPreview, glintSync, animations, animationSpeed)");
                s.globalSearchForTest("hurt shake");
                return 10;
            }
            case 23: {
                SelfTest.report("tabs: everywhere 'hurt shake': " + s.globalResultsForTest());
                float[] r = s.globalResultForTest("misc");
                if (r != null) {
                    s.clickForTest(r[0], r[1]);
                }
                return 15;
            }
            case 24: {
                SelfTest.report("tabs: its Misc match picked -> " + s.pageForTest() + " / " + s.subPageForTest() + " (expected misc / hurt)");
                TabsSelfTest.click(s, s.tabForTest("armor"));
                return 12;
            }
            case 25: {
                SelfTest.screenshot(mc, "tabs_16_misc");
                SelfTest.report("tabs: Misc's row: " + s.tabsForTest());
                SelfTest.report("tabs: Misc shows " + s.shownSettingsForTest() + ", groups " + s.groupsForTest());
                TabsSelfTest.click(s, s.tabForTest("hurt"));
                return 12;
            }
            case 26: {
                SelfTest.screenshot(mc, "tabs_17_misc_hurtcam");
                SelfTest.report("tabs: Hurtcam shows " + s.shownSettingsForTest() + ", groups " + s.groupsForTest());
                MiscModule m = TabsSelfTest.misc();
                boolean armor = m.armorOn.get();
                boolean hurt = m.hurtOn.get();
                int shake = m.hurtShake.getInt();
                m.armorOn.set(false);
                m.hurtOn.set(false);
                m.hideForTest(1, false, true);
                m.armorOn.set(false);
                m.hurtShake.set(40.0);
                JsonObject old = new JsonObject();
                old.addProperty("hurtShake", (Number)40);
                boolean reshaped = m.afterLoad(old);
                SelfTest.report("tabs: Misc from an old config (a piece hidden, shake 40%): Hide armor " + m.armorOn.get() + ", Hurtcam " + m.hurtOn.get() + " (expected true, true; saved again " + reshaped + ")");
                m.hideForTest(1, false, false);
                m.hurtShake.set(100.0);
                JsonObject vanilla = new JsonObject();
                m.armorOn.set(true);
                m.hurtOn.set(true);
                m.afterLoad(vanilla);
                SelfTest.report("tabs: Misc from an old vanilla config: Hide armor " + m.armorOn.get() + ", Hurtcam " + m.hurtOn.get() + " (expected false, false)");
                m.armorOn.set(armor);
                m.hurtOn.set(hurt);
                m.hurtShake.set(shake);
                s.selectModuleForTest("ui");
                return 10;
            }
            case 27: {
                TabsSelfTest.click(s, s.tabForTest("itemhud"));
                return 10;
            }
            case 28: {
                mc.func_147108_a(null);
                return 10;
            }
            case 29: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 25;
            }
            case 30: {
                SelfTest.screenshot(mc, "tabs_18_reopened");
                SelfTest.report("tabs: reopened: " + s.pageForTest() + " / " + s.subPageForTest() + " (expected ui / itemhud)");
                mc.func_147108_a(null);
                MenuPrefs.VIEW_THEME.set(viewBefore);
                TabsSelfTest.bool(u, "chat.enabled").set(chatBefore);
                u.setEnabled(uiBefore);
                return 10;
            }
        }
        return -1;
    }

    static String join(List<String> ids) {
        return String.join((CharSequence)", ", ids);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.module.watermark.IslandCheck;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.sound.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;

final class IslandModulesTest {
    private static final String[] IDS = new String[]{"user", "server", "fps", "ping", "bps", "xyz", "system", "time", "weather", "text", "audio", "discord"};
    private static int step;
    private static final List<Boolean> before;
    private static int soundsBefore;
    private static float scaleBefore;
    private static Object anchorBefore;
    private static Object columnsBefore;
    private static int anchorIndex;
    private static String undoTo;

    private IslandModulesTest() {
    }

    private static WaterMarkModule wm() {
        return (WaterMarkModule)FuriahsVisuals.instance.getModules().get("watermark");
    }

    private static Setting setting(String id) {
        for (Setting s : IslandModulesTest.wm().getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        return null;
    }

    private static BooleanSetting shown(String id) {
        return (BooleanSetting)IslandModulesTest.setting("item." + id);
    }

    private static SliderSetting scale() {
        return (SliderSetting)IslandModulesTest.setting("scale");
    }

    private static ModeSetting<WaterMarkModule.PanelColumns> columns() {
        return (ModeSetting)IslandModulesTest.setting("panelColumns");
    }

    private static ModeSetting<WaterMarkModule.Anchor> anchor() {
        return (ModeSetting)IslandModulesTest.setting("position");
    }

    private static float[] find(String tip) {
        float[] fArray;
        WaterMarkModule wm = IslandModulesTest.wm();
        float[] p = wm.pillForTest();
        float cy = p[1] + p[3] / 2.0f;
        float first = -1.0f;
        float last = -1.0f;
        for (float x = p[0]; x < p[0] + p[2]; x += 0.5f) {
            String t = wm.tooltipForTest(x, cy);
            if (t == null || !t.startsWith(tip)) continue;
            if (first < 0.0f) {
                first = x;
            }
            last = x;
        }
        if (first < 0.0f) {
            fArray = null;
        } else {
            float[] fArray2 = new float[2];
            fArray2[0] = (first + last) / 2.0f;
            fArray = fArray2;
            fArray2[1] = cy;
        }
        return fArray;
    }

    private static boolean click(String tip) {
        float[] at = IslandModulesTest.find(tip);
        return at != null && IslandModulesTest.wm().clickForTest(at[0], at[1]);
    }

    private static boolean clickRow(String id) {
        float[] at = IslandModulesTest.wm().panelRowForTest(id);
        return at != null && IslandModulesTest.wm().clickForTest(at[0], at[1]);
    }

    private static boolean clickButton(int n) {
        float[] b = IslandModulesTest.wm().panelButtonsForTest();
        float x = b[n * 2];
        float y = b[n * 2 + 1];
        return !Float.isNaN(x) && IslandModulesTest.wm().clickForTest(x, y);
    }

    private static String presence(String id) {
        float[] b = IslandModulesTest.wm().blockForTest(id);
        return b == null ? "?" : String.format(Locale.ROOT, "%.2f", Float.valueOf(b[2]));
    }

    private static List<String> sounds() {
        List<String> all = ModSounds.playedForTest();
        return all.subList(Math.min(soundsBefore, all.size()), all.size());
    }

    private static String panel() {
        float[] p = IslandModulesTest.wm().panelForTest();
        return String.format(Locale.ROOT, "%d columns x %d rows, %.0fx%.0f, scroll %.0f of %.0f, grown %.2f, header %.2f, rows %.2f, at %.0f,%.0f %.0fx%.0f", (int)p[0], (int)p[1], Float.valueOf(p[2]), Float.valueOf(p[3]), Float.valueOf(p[4]), Float.valueOf(p[5]), Float.valueOf(p[6]), Float.valueOf(p[7]), Float.valueOf(p[8]), Float.valueOf(p[9]), Float.valueOf(p[10]), Float.valueOf(p[11]), Float.valueOf(p[12]));
    }

    private static String states() {
        StringBuilder sb = new StringBuilder();
        for (String id : IDS) {
            sb.append(IslandModulesTest.shown(id).get() ? (char)'1' : '0');
        }
        return sb.toString();
    }

    static int step(Minecraft mc) {
        WaterMarkModule wm = IslandModulesTest.wm();
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                wm.setEnabled(true);
                before.clear();
                for (String id : IDS) {
                    before.add(IslandModulesTest.shown(id).get());
                }
                scaleBefore = IslandModulesTest.scale().getFloat();
                anchorBefore = IslandModulesTest.anchor().get();
                columnsBefore = IslandModulesTest.columns().get();
                IslandModulesTest.anchor().set(WaterMarkModule.Anchor.TOP_CENTER);
                IslandModulesTest.columns().set(WaterMarkModule.PanelColumns.AUTO);
                IslandModulesTest.shown("fps").set(true);
                IslandModulesTest.shown("bps").set(false);
                IslandModulesTest.shown("xyz").set(false);
                ModSounds.recordForTest(true);
                ModSounds.resetSpamGuardForTest();
                mc.func_147108_a((GuiScreen)new GuiChat());
                return 20;
            }
            case 1: {
                SelfTest.report("island: the gear clicked " + IslandModulesTest.click("Quick settings"));
                return 14;
            }
            case 2: {
                SelfTest.screenshot(mc, "isl_01_quick_settings");
                SelfTest.report("island: quick settings open, layer " + wm.layerForTest() + " (expected 1); Modules chip: " + (IslandModulesTest.find("The island's modules") != null));
                soundsBefore = ModSounds.playedCountForTest();
                SelfTest.report("island: Modules chip clicked " + IslandModulesTest.click("The island's modules"));
                return 3;
            }
            case 3: {
                SelfTest.screenshot(mc, "isl_02_morph_start");
                SelfTest.report("island: morph starting: " + IslandModulesTest.panel());
                return 3;
            }
            case 4: {
                SelfTest.screenshot(mc, "isl_03_morph_mid");
                SelfTest.report("island: morph later: " + IslandModulesTest.panel());
                return 20;
            }
            case 5: {
                SelfTest.screenshot(mc, "isl_04_panel");
                SelfTest.report("island: panel open, layer " + wm.layerForTest() + " (expected 4): " + IslandModulesTest.panel() + "; opening sounds " + IslandModulesTest.sounds());
                SelfTest.report("island: rows " + wm.panelDetailsForTest());
                SelfTest.report("island: FV in it " + (wm.panelRowForTest("fv") != null) + ", the gear in it " + (wm.panelRowForTest("settings") != null) + " (expected false, false)");
                wm.soundMuteChanged(false);
                return 6;
            }
            case 6: {
                SelfTest.report("island: a notice while open: queued " + wm.queuedNoticesForTest() + " (expected 1), layer " + wm.layerForTest() + " (expected 4)");
                soundsBefore = ModSounds.playedCountForTest();
                boolean a = IslandModulesTest.clickRow("fps");
                boolean b = IslandModulesTest.clickRow("bps");
                SelfTest.report("island: FPS row clicked " + a + ", BPS row clicked " + b + "; the WaterMark page's switches: FPS " + IslandModulesTest.shown("fps").get() + ", BPS " + IslandModulesTest.shown("bps").get() + " (expected false, true); sounds " + IslandModulesTest.sounds());
                IslandModulesTest.shown("xyz").set(true);
                return 10;
            }
            case 7: {
                SelfTest.screenshot(mc, "isl_05_toggled");
                SelfTest.report("island: while open the bar keeps its modules: FPS presence " + IslandModulesTest.presence("fps") + " (expected 1.00), BPS " + IslandModulesTest.presence("bps") + " (expected 0.00); rows " + wm.panelDetailsForTest().subList(2, 6));
                String was = IslandModulesTest.states();
                soundsBefore = ModSounds.playedCountForTest();
                boolean off = IslandModulesTest.clickButton(2);
                SelfTest.report("island: All off clicked " + off + ": " + was + " -> " + IslandModulesTest.states() + " (expected all 0); sounds " + IslandModulesTest.sounds());
                return 8;
            }
            case 8: {
                SelfTest.screenshot(mc, "isl_06_all_off_undo");
                float[] btn = wm.panelButtonsForTest();
                SelfTest.report("island: Undo chip shown " + !Float.isNaN(btn[6]) + ", All on/off hidden " + (Float.isNaN(btn[2]) && Float.isNaN(btn[4])));
                boolean undo = IslandModulesTest.clickButton(3);
                SelfTest.report("island: Undo clicked " + undo + ": " + IslandModulesTest.states());
                return 8;
            }
            case 9: {
                undoTo = IslandModulesTest.states();
                SelfTest.report("island: All on clicked " + IslandModulesTest.clickButton(1) + ": " + undoTo + " -> " + IslandModulesTest.states() + " (expected all 1)");
                return 8;
            }
            case 10: {
                IslandModulesTest.clickButton(3);
                SelfTest.report("island: and Undo: " + IslandModulesTest.states() + " (expected " + undoTo + ")");
                IslandModulesTest.columns().set(WaterMarkModule.PanelColumns.ONE);
                return 12;
            }
            case 11: {
                SelfTest.screenshot(mc, "isl_07_one_column");
                SelfTest.report("island: Columns 1: " + IslandModulesTest.panel());
                IslandModulesTest.columns().set(WaterMarkModule.PanelColumns.TWO);
                return 12;
            }
            case 12: {
                SelfTest.screenshot(mc, "isl_08_two_columns");
                SelfTest.report("island: Columns 2: " + IslandModulesTest.panel());
                IslandModulesTest.columns().set(WaterMarkModule.PanelColumns.THREE);
                return 12;
            }
            case 13: {
                SelfTest.screenshot(mc, "isl_09_three_columns");
                SelfTest.report("island: Columns 3: " + IslandModulesTest.panel());
                IslandModulesTest.columns().set(WaterMarkModule.PanelColumns.ONE);
                IslandModulesTest.scale().set(2.0);
                return 14;
            }
            case 14: {
                SelfTest.report("island: scale 2, one column: " + IslandModulesTest.panel());
                SelfTest.report("island: the wheel over it scrolled " + wm.panelWheelForTest(-120));
                return 12;
            }
            case 15: {
                SelfTest.screenshot(mc, "isl_10_scrolled");
                SelfTest.report("island: scrolled: " + IslandModulesTest.panel());
                IslandModulesTest.scale().set(scaleBefore);
                IslandModulesTest.columns().set(WaterMarkModule.PanelColumns.AUTO);
                anchorIndex = 0;
                return 12;
            }
            case 16: {
                WaterMarkModule.Anchor[] all = WaterMarkModule.Anchor.values();
                if (anchorIndex > 0) {
                    SelfTest.screenshot(mc, "isl_11_at_" + all[anchorIndex - 1].name().toLowerCase(Locale.ROOT));
                    SelfTest.report("island: at " + all[anchorIndex - 1] + ": " + IslandModulesTest.panel());
                }
                if (anchorIndex < all.length) {
                    IslandModulesTest.anchor().set(all[anchorIndex]);
                    ++anchorIndex;
                    --step;
                    return 30;
                }
                IslandModulesTest.anchor().set(WaterMarkModule.Anchor.TOP_CENTER);
                return 30;
            }
            case 17: {
                SelfTest.report("island: Esc taken by the panel " + wm.escapeForTest());
                return 20;
            }
            case 18: {
                SelfTest.screenshot(mc, "isl_12_back_to_quick_settings");
                SelfTest.report("island: back on the quick settings, layer " + wm.layerForTest() + " (expected 1); chat still open " + (mc.field_71462_r instanceof GuiChat) + "; " + IslandModulesTest.panel());
                SelfTest.report("island: Modules chip clicked again " + IslandModulesTest.click("The island's modules"));
                return 25;
            }
            case 19: {
                mc.func_147108_a(null);
                return 12;
            }
            case 20: {
                SelfTest.screenshot(mc, "isl_13_chat_closed");
                SelfTest.report("island: chat closed: layer " + wm.layerForTest() + " (expected 0 or 2), the panel open " + wm.modulesRowOpenForTest() + " (expected false); a moment in: FPS " + IslandModulesTest.presence("fps") + ", BPS " + IslandModulesTest.presence("bps") + ", XYZ " + IslandModulesTest.presence("xyz"));
                return 30;
            }
            case 21: {
                SelfTest.screenshot(mc, "isl_14_closed");
                SelfTest.report("island: closed: FPS " + IslandModulesTest.presence("fps") + " (expected 0.00), BPS " + IslandModulesTest.presence("bps") + ", XYZ " + IslandModulesTest.presence("xyz") + " (expected 1.00, 1.00); the notice that waited: queued " + wm.queuedNoticesForTest() + ", layer " + wm.layerForTest() + " (2: it shows now, 0: already shown)");
                mc.func_147108_a((GuiScreen)new GuiChat());
                return 10;
            }
            case 22: {
                IslandModulesTest.click("Quick settings");
                return 10;
            }
            case 23: {
                IslandModulesTest.click("The island's modules");
                return 25;
            }
            case 24: {
                SelfTest.report("island: the menu link clicked " + IslandModulesTest.clickButton(4));
                return 25;
            }
            case 25: {
                boolean menu = mc.field_71462_r instanceof FuriahScreen;
                SelfTest.screenshot(mc, "isl_15_menu_at_modules");
                SelfTest.report("island: menu open " + menu + " on " + (menu ? ((FuriahScreen)mc.field_71462_r).pageForTest() : "-") + " (expected watermark)");
                mc.func_147108_a(null);
                return 10;
            }
            case 26: {
                ModSounds.recordForTest(false);
                for (int i = 0; i < IDS.length; ++i) {
                    IslandModulesTest.shown(IDS[i]).set(before.get(i));
                }
                IslandModulesTest.anchor().set((WaterMarkModule.Anchor)anchorBefore);
                IslandModulesTest.columns().set((WaterMarkModule.PanelColumns)columnsBefore);
                SelfTest.report("island: its overlap check started " + IslandCheck.start("(menu not checked)", 0));
                return 10;
            }
            case 27: {
                if (IslandCheck.isRunning()) {
                    --step;
                    return 10;
                }
                SelfTest.report("island: overlap check: " + IslandCheck.lastSummary);
                return 5;
            }
        }
        return -1;
    }

    static {
        before = new ArrayList<Boolean>();
    }
}


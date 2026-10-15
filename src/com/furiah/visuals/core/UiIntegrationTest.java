/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.client.Minecraft
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 *  org.lwjgl.opengl.Display
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.module.ui.LabyCompat;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.ui.itemhud.HudIconsExport;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.opengl.Display;

final class UiIntegrationTest {
    private static final String PRESET = "UI Self-Test";
    private static final String[] WORDS = new String[]{"crosshair", "reticle", "hit marker", "hitmarker", "zoom", "profile", "scoreboard", "sidebar", "tab", "player list", "chat", "nametag", "name tag", "hotbar", "health", "hearts", "hunger", "food", "xp", "level", "move hud"};

    private UiIntegrationTest() {
    }

    static boolean handles(String action) {
        return action.startsWith("int");
    }

    static void run(Minecraft mc, UiModule u, String action) {
        if (action.equals("intquick")) {
            FuriahsVisuals.instance.getWaterMark().settingsViewForTest(true);
        } else if (action.equals("intchip")) {
            UiIntegrationTest.chip(u);
        } else if (action.equals("intpreset")) {
            UiIntegrationTest.preset(u);
        } else if (action.equals("intcode")) {
            UiIntegrationTest.code(u);
        } else if (action.equals("intsearch")) {
            UiIntegrationTest.search(mc);
        } else if (action.equals("intexport")) {
            try {
                SelfTest.report("icon set written: " + HudIconsExport.export(new File(mc.field_71412_D, "screenshots/furiah-selftest")));
            }
            catch (IOException e) {
                SelfTest.report("icon set: could not write it: " + e);
            }
        } else if (action.equals("intcleanup")) {
            PresetManager pm = FuriahsVisuals.instance.getPresets();
            for (PresetManager.Preset p : pm.list().toArray(new PresetManager.Preset[0])) {
                if (!p.name.startsWith(PRESET)) continue;
                pm.delete(p);
            }
        } else if (action.startsWith("intminimize:")) {
            boolean on = action.endsWith("on");
            int w = on ? 1 : Display.getWidth();
            int h = on ? 1 : Display.getHeight();
            try {
                Method resize = ReflectionHelper.findMethod(Minecraft.class, (Object)mc, (String[])new String[]{"resize", "func_71370_a"}, (Class[])new Class[]{Integer.TYPE, Integer.TYPE});
                resize.invoke(mc, w, h);
            }
            catch (Exception e) {
                SelfTest.report("could not resize: " + e);
            }
            float[] b = FuriahsVisuals.instance.getWaterMark().islandBounds();
            SelfTest.report("minimize " + (on ? "on" : "off") + ": the game's window " + mc.field_71443_c + " x " + mc.field_71440_d + ", the island " + (b == null ? "not drawn" : String.format(Locale.ROOT, "at %.1f, %.1f, %.1f x %.1f", Float.valueOf(b[0]), Float.valueOf(b[1]), Float.valueOf(b[2]), Float.valueOf(b[3]))));
        } else if (action.equals("intisland")) {
            float[] b = FuriahsVisuals.instance.getWaterMark().islandBounds();
            SelfTest.report("the island " + (b == null ? "not drawn" : String.format(Locale.ROOT, "at %.1f, %.1f, %.1f x %.1f (GUI units)", Float.valueOf(b[0]), Float.valueOf(b[1]), Float.valueOf(b[2]), Float.valueOf(b[3]))));
        } else if (action.startsWith("intlaby:")) {
            String[] v = action.substring(8).split(",");
            LabyCompat.overrideForTest(UiIntegrationTest.answer(v[0]), UiIntegrationTest.answer(v[1]), UiIntegrationTest.answer(v[2]));
        } else if (action.equals("intlabystate")) {
            SelfTest.report("with LabyMod's own on: scoreboard steps aside " + ScoreboardElement.labyModDraws() + " (" + u.scoreboard().notice() + "); tab " + u.tab().notice() + "; chat movable in Move HUD " + u.chatMovable());
        } else {
            throw new IllegalArgumentException("unknown integration self-test action " + action);
        }
    }

    private static Boolean answer(String v) {
        return v.equals("-") ? null : Boolean.valueOf(v);
    }

    private static void chip(UiModule u) {
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        int i = wm.chipIndexForTest("ui");
        float[] c = i < 0 ? null : wm.chipForTest(i);
        String before = u.stateForTest();
        boolean clicked = c != null && wm.clickForTest(c[0], c[1]);
        SelfTest.report("UI chip (" + i + ") clicked " + clicked + ": " + before + " -> " + u.stateForTest());
    }

    private static String uiJson(UiModule u) {
        JsonObject o = new JsonObject();
        for (Setting s : u.getSettings()) {
            if (!s.isSaved()) continue;
            o.add(s.getId(), s.toJson());
        }
        return o.toString();
    }

    private static void preset(UiModule u) {
        u.resetToDefaults();
        String defaults = UiIntegrationTest.uiJson(u);
        u.setForTest("crosshair.enabled", "true");
        u.crosshair().editForTest("main");
        u.setForTest("crosshair.style", "HEX");
        u.setForTest("crosshair.size", "11");
        String profile = u.crosshair().saveProfileForTest("Integration");
        u.setForTest("crosshair.style", "SPINNER");
        u.setForTest("scoreboard.enabled", "true");
        u.setForTest("scoreboard.style", "VANILLA");
        u.setForTest("tab.enabled", "true");
        u.setForTest("chat.enabled", "true");
        u.setForTest("chat.scale", "1.3");
        u.setForTest("nametag.enabled", "true");
        u.setForTest("itemhud.enabled", "true");
        u.setForTest("itemhud.scale", "0.8");
        u.setForTest("glintSync", "WAVE");
        u.scoreboard().placeGui(10.0f, 20.0f, 80.0f, 100.0f, 480.0f, 270.0f);
        u.chat().placeGui(150.0f, 30.0f, 200.0f, 120.0f, 480.0f, 270.0f);
        String changed = UiIntegrationTest.uiJson(u);
        PresetManager pm = FuriahsVisuals.instance.getPresets();
        PresetManager.Preset old = pm.find(PRESET);
        if (old != null) {
            pm.delete(old);
        }
        String made = pm.create(PRESET);
        u.resetToDefaults();
        String reset = UiIntegrationTest.uiJson(u);
        String warning = pm.load(pm.find(PRESET));
        String back = UiIntegrationTest.uiJson(u);
        boolean same = back.equals(changed);
        SelfTest.report(String.format(Locale.ROOT, "UI preset: %d settings differ from the defaults (profile: %s), saved (%s); reset, %s; loaded: every one back %s; profiles %s; scoreboard %s, chat %s; load warning: %s", UiIntegrationTest.differing(defaults, changed), profile, made == null ? "OK" : made, reset.equals(defaults) ? "all defaults" : "NOT all defaults (" + UiIntegrationTest.firstDifference(defaults, reset) + ")", same ? "(OK)" : "(FAIL: " + UiIntegrationTest.firstDifference(changed, back) + ")", u.crosshair().profilesForTest(), u.scoreboard().positionSetting().describe(), u.chat().positionSetting().describe(), warning == null ? "none (OK)" : warning + (warning.contains("Crosshair") ? " (FAIL: no crosshair warning expected)" : "")));
    }

    private static void code(UiModule u) {
        PresetManager pm = FuriahsVisuals.instance.getPresets();
        PresetManager.Preset p = pm.find(PRESET);
        if (p == null) {
            SelfTest.report("UI preset code: no preset to share (FAIL)");
            return;
        }
        String code = pm.exportCode(p);
        String name = pm.importCode(code);
        PresetManager.Preset in = name == null || name.startsWith("!") ? null : pm.find(name);
        boolean same = in != null && UiIntegrationTest.ui(in).equals(UiIntegrationTest.ui(p));
        SelfTest.report("UI preset code: " + (code == null ? 0 : code.length()) + " characters, imported as \"" + name + "\": the UI part " + (same ? "is the same (OK)" : "DIFFERS (FAIL)"));
    }

    private static String ui(PresetManager.Preset p) {
        JsonObject modules = p.config.has("modules") ? p.config.getAsJsonObject("modules") : new JsonObject();
        return modules.has("ui") ? modules.get("ui").toString() : "";
    }

    private static int differing(String a, String b) {
        JsonObject x = new JsonParser().parse(a).getAsJsonObject();
        JsonObject y = new JsonParser().parse(b).getAsJsonObject();
        int n = 0;
        for (Map.Entry e : y.entrySet()) {
            if (((JsonElement)e.getValue()).equals(x.get((String)e.getKey()))) continue;
            ++n;
        }
        return n;
    }

    private static String firstDifference(String a, String b) {
        JsonObject x = new JsonParser().parse(a).getAsJsonObject();
        JsonObject y = new JsonParser().parse(b).getAsJsonObject();
        for (Map.Entry e : x.entrySet()) {
            if (((JsonElement)e.getValue()).equals(y.get((String)e.getKey()))) continue;
            return (String)e.getKey() + " " + e.getValue() + " vs " + y.get((String)e.getKey());
        }
        return "?";
    }

    private static void search(Minecraft mc) {
        FuriahScreen s = SelfTest.screen(mc);
        StringBuilder sb = new StringBuilder();
        int none = 0;
        for (String w : WORDS) {
            s.searchForTest(w);
            List<String> rows = s.searchRowsForTest();
            int n = s.searchResultsForTest().size();
            String first = null;
            for (String r : rows) {
                if (r.startsWith("#")) continue;
                first = r;
                break;
            }
            sb.append(w).append(": ").append(n).append(first == null ? "" : " (" + first + ")").append("; ");
            if (n != 0) continue;
            ++none;
        }
        s.searchForTest("");
        SelfTest.report("UI search: " + sb + (none == 0 ? "every word found (OK)" : none + " found nothing (FAIL)"));
    }
}


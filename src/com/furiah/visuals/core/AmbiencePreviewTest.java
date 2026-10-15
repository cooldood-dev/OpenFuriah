/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

final class AmbiencePreviewTest {
    private static int step;
    private static String sizeBefore;
    private static float windBefore;
    private static long drawsClosed;
    private static Density.Mode viewBefore;
    private static final String[] onBefore;

    private AmbiencePreviewTest() {
    }

    private static AmbienceModule ambience() {
        return (AmbienceModule)FuriahsVisuals.instance.getModules().get("ambience");
    }

    private static Setting setting(String id) {
        for (Setting s : AmbiencePreviewTest.ambience().getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        throw new IllegalStateException("no setting " + id);
    }

    private static String cardCounts(AmbienceModule a) {
        StringBuilder sb = new StringBuilder();
        for (AmbientStyle t : AmbientStyle.values()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(t.displayName()).append(' ').append(a.cardPreviewCountForTest(t));
        }
        return sb.toString();
    }

    private static String cost(AmbienceModule a) {
        float[] d = a.previewDrawsForTest();
        return String.format(Locale.ROOT, "%.0f frames drawn, %.2f ms each", Float.valueOf(d[0]), Float.valueOf(d[1]));
    }

    static int step(Minecraft mc) {
        AmbienceModule a = AmbiencePreviewTest.ambience();
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                a.setEnabled(true);
                for (AmbientStyle t : AmbientStyle.values()) {
                    AmbiencePreviewTest.onBefore[t.ordinal()] = AmbiencePreviewTest.setting(t.key() + ".on").toJson().toString();
                    AmbiencePreviewTest.setting(t.key() + ".on").fromJson((JsonElement)new JsonPrimitive(Boolean.valueOf(t == AmbientStyle.SNOWFALL || t == AmbientStyle.FIREFLIES)));
                }
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 1: {
                viewBefore = MenuPrefs.VIEW_THEME.get();
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("ambience");
                return 40;
            }
            case 2: {
                SelfTest.screenshot(mc, "ambprev_01_cards");
                SelfTest.report("ambience previews: the cards (Comfortable, on the dark backdrop): " + AmbiencePreviewTest.cardCounts(a) + " (every style but the Aurora with particles; Fireflies and Aurora at night, all but Snowfall and Fireflies dimmed); " + AmbiencePreviewTest.cost(a));
                sizeBefore = AmbiencePreviewTest.setting("snow.size").toJson().toString();
                AmbiencePreviewTest.setting("snow.size").fromJson((JsonElement)new JsonPrimitive((Number)2.5));
                return 3;
            }
            case 3: {
                SelfTest.report("ambience previews: Snowfall's Size set to 2.5: its card's twin has " + a.previewSettingForTest(AmbientStyle.SNOWFALL, false, "snow.size") + " (expected 2.5)");
                SelfTest.screenshot(mc, "ambprev_02_snow_bigger");
                AmbiencePreviewTest.setting("snow.size").fromJson(new JsonParser().parse(sizeBefore));
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                return 30;
            }
            case 4: {
                SelfTest.screenshot(mc, "ambprev_03_compact");
                SelfTest.report("ambience previews: Compact: " + AmbiencePreviewTest.cost(a));
                SelfTest.screen(mc).densityForTest(Density.Mode.DENSE);
                return 30;
            }
            case 5: {
                SelfTest.screenshot(mc, "ambprev_04_dense");
                SelfTest.report("ambience previews: Dense: " + AmbiencePreviewTest.cost(a));
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                return 10;
            }
            case 6: {
                MenuMemory.previewDay("ambience", false);
                SelfTest.report("ambience previews: Snowfall's page opened " + a.openStylePageForTest(AmbientStyle.SNOWFALL));
                return 40;
            }
            case 7: {
                SelfTest.screenshot(mc, "ambprev_05_big_dark");
                SelfTest.report("ambience previews: the big preview of Snowfall on Dark (" + (Boolean.FALSE.equals(a.previewDayForTest()) ? "Dark lit" : "NOT on Dark") + "): " + a.bigPreviewCountForTest() + " particles; " + AmbiencePreviewTest.cost(a));
                a.previewPressForTest(1);
                return 30;
            }
            case 8: {
                SelfTest.screenshot(mc, "ambprev_06_big_day");
                SelfTest.report("ambience previews: by day: " + a.bigPreviewCountForTest() + " particles");
                SelfTest.report("ambience previews: Snowfall's page opened again " + a.openStylePageForTest(AmbientStyle.SNOWFALL));
                return 30;
            }
            case 9: {
                SelfTest.report("ambience previews: after the page was made again, the big preview is " + (Boolean.TRUE.equals(a.previewDayForTest()) ? "on Day (remembered)" : "NOT on Day (not remembered)"));
                windBefore = a.previewWindForTest();
                a.previewPressForTest(2);
                return 24;
            }
            case 10: {
                SelfTest.screenshot(mc, "ambprev_07_gust");
                SelfTest.report(String.format(Locale.ROOT, "ambience previews: Gust: the wind %.1f -> %.1f blocks/s (expected faster)", Float.valueOf(windBefore), Float.valueOf(a.previewWindForTest())));
                a.previewPressForTest(0);
                SelfTest.report("ambience previews: Fireflies' page opened " + a.openStylePageForTest(AmbientStyle.FIREFLIES));
                return 40;
            }
            case 11: {
                SelfTest.screenshot(mc, "ambprev_08_fireflies_dark");
                SelfTest.report("ambience previews: Fireflies (night only) on Dark: " + a.bigPreviewCountForTest() + " particles");
                a.previewPressForTest(1);
                return 50;
            }
            case 12: {
                SelfTest.screenshot(mc, "ambprev_09_fireflies_day");
                SelfTest.report(String.format(Locale.ROOT, "ambience previews: Fireflies by day: faded to %.2f (expected under 0.1: night only)", Float.valueOf(a.bigPreviewPresenceForTest())));
                a.previewPressForTest(0);
                SelfTest.report("ambience previews: the Aurora's page opened " + a.openStylePageForTest(AmbientStyle.AURORA));
                return 40;
            }
            case 13: {
                SelfTest.screenshot(mc, "ambprev_10_aurora");
                SelfTest.report("ambience previews: the Aurora (night only, a sky) shown; " + AmbiencePreviewTest.cost(a));
                SelfTest.report("ambience previews: Wind's page opened " + a.openStylePageForTest(AmbientStyle.WIND));
                return 40;
            }
            case 14: {
                SelfTest.screenshot(mc, "ambprev_11_wind");
                a.previewPressForTest(2);
                return 30;
            }
            case 15: {
                SelfTest.screenshot(mc, "ambprev_12_wind_gust");
                SelfTest.screen(mc).densityForTest(viewBefore);
                mc.func_147108_a(null);
                return 5;
            }
            case 16: {
                drawsClosed = (long)a.previewDrawsForTest()[0];
                return 40;
            }
            case 17: {
                long now = (long)a.previewDrawsForTest()[0];
                SelfTest.report("ambience previews: with the menu closed for 2 s: " + (now - drawsClosed) + " frames drawn (expected 0)");
                for (AmbientStyle t : AmbientStyle.values()) {
                    AmbiencePreviewTest.setting(t.key() + ".on").fromJson(new JsonParser().parse(onBefore[t.ordinal()]));
                }
                return 5;
            }
        }
        return -1;
    }

    static {
        onBefore = new String[AmbientStyle.values().length];
    }
}


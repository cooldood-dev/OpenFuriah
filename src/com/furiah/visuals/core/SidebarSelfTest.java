/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GlowSelfTest;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.widget.ScrollBar;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

final class SidebarSelfTest {
    private static int step;
    private static Theme.Style themeBefore;
    private static Density.Mode viewBefore;
    private static int guiScaleBefore;
    private static float[] geometryBefore;

    private SidebarSelfTest() {
    }

    private static FuriahScreen s(Minecraft mc) {
        return SelfTest.screen(mc);
    }

    private static void shot(Minecraft mc, String name) {
        SelfTest.screenshot(mc, "sidebar_" + name);
    }

    private static void report(String line) {
        SelfTest.report("Sidebar: " + line);
    }

    private static String state(FuriahScreen s) {
        float[] g = s.navGeometryForTest();
        ScrollBar bar = s.navBarForTest();
        return String.format(Locale.ROOT, "view %.0f of %.0f, scroll %.1f/%.1f, fades top %.1f bottom %.1f, bar %s, list ends %.0f above the Settings button (panel %.0f tall)", Float.valueOf(g[2]), Float.valueOf(g[3]), Float.valueOf(bar.scroll), Float.valueOf(bar.max()), Float.valueOf(g[4]), Float.valueOf(g[5]), bar.isNeeded() ? "shown" : "hidden", Float.valueOf(g[6] - (g[1] + g[2])), Float.valueOf(g[7]));
    }

    private static String inView(FuriahScreen s, String id) {
        float[] g = s.navGeometryForTest();
        float[] row = s.navRowForTest(id);
        float top = row[1] - 14.0f;
        float bottom = row[1] + 14.0f;
        boolean visible = top >= g[1] - 0.5f && bottom <= g[1] + g[2] + 0.5f;
        boolean clear = top >= g[1] + g[4] - 0.5f && bottom <= g[1] + g[2] - g[5] + 0.5f;
        return String.format(Locale.ROOT, "%s's row %.0f..%.0f in the list %.0f..%.0f: %s", id, Float.valueOf(top), Float.valueOf(bottom), Float.valueOf(g[1]), Float.valueOf(g[1] + g[2]), clear ? "in view, clear of the fades" : (visible ? "in view, under a fade" : "OUT OF VIEW"));
    }

    static int step(Minecraft mc) {
        switch (step++) {
            case 0: {
                mc.field_71474_y.field_74319_N = false;
                themeBefore = FuriahsVisuals.instance.getTheme().get();
                guiScaleBefore = mc.field_71474_y.field_74335_Z;
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                GlowSelfTest.resize(mc, 1920, 1080);
                return 10;
            }
            case 1: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 2: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                s.selectModuleForTest("target_aura");
                return 15;
            }
            case 3: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("1920x1080: " + SidebarSelfTest.state(s));
                SidebarSelfTest.shot(mc, "01_1080p_all_fit");
                GlowSelfTest.resize(mc, 1280, 300);
                return 20;
            }
            case 4: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report(mc.field_71443_c + "x" + mc.field_71440_d + ": " + SidebarSelfTest.state(s));
                SidebarSelfTest.shot(mc, "02_short_top");
                float[] g = s.navGeometryForTest();
                float[] row = s.navRowForTest("hit_effect");
                s.wheelForTest(row[0], g[1] + 20.0f, -120);
                s.wheelForTest(row[0], g[1] + 20.0f, -120);
                return 20;
            }
            case 5: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("two wheel notches down over the list: " + SidebarSelfTest.state(s));
                SidebarSelfTest.shot(mc, "03_short_wheel");
                float[] g = s.navGeometryForTest();
                float[] row = s.navRowForTest("hit_effect");
                s.wheelForTest(row[0], g[1] - 50.0f, 120);
                return 20;
            }
            case 6: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("one notch up over the logo: " + SidebarSelfTest.state(s));
                float[] l = s.listGeometryForTest();
                float before = s.navBarForTest().target;
                s.wheelForTest(l[0] - 60.0f, l[1] + 40.0f, -120);
                SidebarSelfTest.report(String.format(Locale.ROOT, "a notch over the page's list: the sidebar stays (%.1f -> %.1f)", Float.valueOf(before), Float.valueOf(s.navBarForTest().target)));
                float[] g = s.navGeometryForTest();
                ScrollBar bar = s.navBarForTest();
                float thumbH = Math.min(g[2], Math.max(24.0f, g[2] * g[2] / g[3]));
                float thumbY = g[1] + (g[2] - thumbH) * (bar.scroll / bar.max());
                s.dragForTest(g[0] + 1.0f, thumbY + thumbH / 2.0f, g[0] + 1.0f, g[1] + g[2] + 40.0f);
                return 20;
            }
            case 7: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("thumb dragged to the bottom: " + SidebarSelfTest.state(s) + "; " + SidebarSelfTest.inView(s, "watermark"));
                SidebarSelfTest.shot(mc, "04_short_bottom");
                float[] g = s.navGeometryForTest();
                s.clickForTest(g[0] + 1.0f, g[1] + 2.0f);
                return 25;
            }
            case 8: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("track clicked near its top: " + SidebarSelfTest.state(s));
                float[] p = s.pinnedForTest();
                float[] g = s.navGeometryForTest();
                s.wheelForTest(p[0] + 20.0f, g[1] + 10.0f, -120);
                geometryBefore = p;
                return 15;
            }
            case 9: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                float[] p = s.pinnedForTest();
                SidebarSelfTest.report(String.format(Locale.ROOT, "Settings at y %.1f and Presets at y %.1f while scrolled to %.1f (before: %.1f, %.1f)", Float.valueOf(p[1]), Float.valueOf(p[5]), Float.valueOf(s.navBarForTest().scroll), Float.valueOf(geometryBefore[1]), Float.valueOf(geometryBefore[5])));
                String under = s.navAtForTest(p[0] + 20.0f, p[1] + 4.0f);
                s.clickForTest(p[0] + 20.0f, p[1] + p[3] / 2.0f);
                SidebarSelfTest.report("clicking Settings opens " + s.pageForTest() + " (a section there: " + under + ")");
                float scroll = s.navBarForTest().target;
                s.clickForTest(p[4] + p[6] / 2.0f, p[5] + p[7] / 2.0f);
                SidebarSelfTest.report(String.format(Locale.ROOT, "clicking Presets opens %s; the sidebar kept its place: %.1f -> %.1f", s.pageForTest(), Float.valueOf(scroll), Float.valueOf(s.navBarForTest().target)));
                return 15;
            }
            case 10: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.shot(mc, "05_short_presets_pinned");
                float scroll = s.navBarForTest().target;
                float[] row = s.navRowForTest("glow");
                String at = s.navAtForTest(row[0], row[1]);
                s.clickForTest(row[0], row[1]);
                SidebarSelfTest.report(String.format(Locale.ROOT, "clicking the row of %s opens %s; scroll %.1f -> %.1f", at, s.pageForTest(), Float.valueOf(scroll), Float.valueOf(s.navBarForTest().target)));
                return 15;
            }
            case 11: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                float[] g = s.navGeometryForTest();
                for (int i = 0; i < 6; ++i) {
                    s.wheelForTest(g[0] - 30.0f, g[1] + 10.0f, 120);
                }
                s.selectModuleForTest("target_aura");
                return 20;
            }
            case 12: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("scrolled back up: " + SidebarSelfTest.state(s) + "; " + SidebarSelfTest.inView(s, "watermark"));
                s.searchForTest("island");
                return 20;
            }
            case 13: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                int others = s.searchOtherCountForTest();
                boolean opened = s.openOtherForTest("watermark");
                SidebarSelfTest.report("Target Aura, 'island': " + others + " matches in other sections; opened the WaterMark's: " + opened + " -> page " + s.pageForTest());
                return 25;
            }
            case 14: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("after opening it from the search: " + SidebarSelfTest.state(s) + "; " + SidebarSelfTest.inView(s, "watermark"));
                SidebarSelfTest.shot(mc, "06_short_revealed_from_search");
                s.searchForTest("");
                GlowSelfTest.resize(mc, 1000, 220);
                return 25;
            }
            case 15: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report(mc.field_71443_c + "x" + mc.field_71440_d + ": " + SidebarSelfTest.state(s) + "; " + SidebarSelfTest.inView(s, "watermark"));
                SidebarSelfTest.shot(mc, "07_very_short");
                s.selectModuleForTest("target_aura");
                return 25;
            }
            case 16: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("very short, Target Aura opened: " + SidebarSelfTest.state(s) + "; " + SidebarSelfTest.inView(s, "target_aura"));
                SidebarSelfTest.shot(mc, "08_very_short_first");
                GlowSelfTest.resize(mc, 1280, 300);
                return 20;
            }
            case 17: {
                geometryBefore = SidebarSelfTest.s(mc).navGeometryForTest();
                mc.field_71474_y.field_74335_Z = 3;
                mc.func_147108_a(null);
                return 5;
            }
            case 18: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 25;
            }
            case 19: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                float[] g = s.navGeometryForTest();
                SidebarSelfTest.report(String.format(Locale.ROOT, "GUI scale Large at %dx%d: list %.0f tall (%.0f with the scale before), %s", mc.field_71443_c, mc.field_71440_d, Float.valueOf(g[2]), Float.valueOf(geometryBefore[2]), SidebarSelfTest.state(s)));
                s.wheelForTest(g[0] - 30.0f, g[1] + 10.0f, -120);
                return 20;
            }
            case 20: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("GUI scale Large, a notch down: " + SidebarSelfTest.state(s));
                SidebarSelfTest.shot(mc, "09_short_gui_scale_large");
                mc.field_71474_y.field_74335_Z = guiScaleBefore;
                FuriahsVisuals.instance.getTheme().set(Theme.Style.LIQUID_GLASS);
                return 25;
            }
            case 21: {
                SidebarSelfTest.shot(mc, "10_short_liquid_glass");
                FuriahsVisuals.instance.getTheme().set(Theme.Style.LIGHT);
                return 20;
            }
            case 22: {
                SidebarSelfTest.shot(mc, "11_short_light");
                FuriahsVisuals.instance.getTheme().set(themeBefore);
                GlowSelfTest.resize(mc, 1920, 1080);
                return 25;
            }
            case 23: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("back to 1920x1080: " + SidebarSelfTest.state(s));
                viewBefore = MenuPrefs.VIEW_THEME.get();
                MenuPrefs.VIEW_THEME.set(Density.Mode.DENSE);
                return 15;
            }
            case 24: {
                FuriahScreen s = SidebarSelfTest.s(mc);
                SidebarSelfTest.report("1920x1080, Dense: " + SidebarSelfTest.state(s));
                SidebarSelfTest.shot(mc, "12_1080p_dense");
                MenuPrefs.VIEW_THEME.set(viewBefore);
                mc.func_147108_a(null);
                return 10;
            }
        }
        return -1;
    }
}


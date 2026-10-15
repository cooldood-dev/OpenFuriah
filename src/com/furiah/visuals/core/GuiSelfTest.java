/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GlowSelfTest;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.GuiCheck;
import com.furiah.visuals.gui.GuiColors;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.UiProbe;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

final class GuiSelfTest {
    private static final String[][] LAYOUT_SCRIPT = new String[][]{{"menu", "25"}, {"select:kill_effects", "35"}, {"shot:layout_01_kill", "1"}, {"report", "1"}, {"scroll:330", "30"}, {"shot:layout_02_kill_lower", "1"}, {"select:target_aura", "35"}, {"shot:layout_03_aura", "1"}, {"select:hit_effect", "35"}, {"shot:layout_04_hit", "1"}, {"select:landing_impact", "35"}, {"shot:layout_05_landing", "1"}, {"select:weapons", "45"}, {"shot:layout_06_weapons", "1"}, {"scroll:420", "30"}, {"shot:layout_07_weapons_lower", "1"}, {"page:inspects", "35"}, {"shot:layout_08_weapons_inspects", "1"}, {"report", "1"}, {"back", "30"}, {"select:glow", "35"}, {"shot:layout_09_glow", "1"}, {"select:particles", "35"}, {"shot:layout_10_particles", "1"}, {"select:ambience", "35"}, {"shot:layout_11_ambience", "1"}, {"page:style:Snowfall", "35"}, {"shot:layout_12_ambience_snowfall", "1"}, {"report", "1"}, {"back", "30"}, {"select:dynamic_skies", "45"}, {"shot:layout_13_skies", "1"}, {"scroll:360", "30"}, {"shot:layout_14_skies_lower", "1"}, {"select:watermark", "35"}, {"shot:layout_15_watermark", "1"}, {"scroll:300", "30"}, {"shot:layout_16_watermark_lower", "1"}, {"page:module:audio", "35"}, {"shot:layout_17_watermark_audio", "1"}, {"back", "20"}, {"page:module:time", "35"}, {"shot:layout_18_watermark_time", "1"}, {"back", "20"}, {"select:ui", "45"}, {"shot:layout_19_ui_crosshair", "1"}, {"scroll:400", "30"}, {"shot:layout_20_ui_crosshair_lower", "1"}, {"set:ui.crosshair.style=CLASSIC", "10"}, {"page:fps", "35"}, {"shot:layout_21_ui_fps_builder", "1"}, {"back", "20"}, {"select:kill_effects", "25"}, {"search:speed", "35"}, {"shot:layout_22_search_kill_speed", "1"}, {"report", "1"}, {"search:", "10"}, {"select:watermark", "25"}, {"search:label", "35"}, {"shot:layout_23_search_wm_label", "1"}, {"report", "1"}, {"search:", "10"}, {"select:glow", "25"}, {"search:width", "35"}, {"report", "1"}, {"search:", "10"}, {"select:watermark", "25"}, {"reveal:fps.labelText", "40"}, {"shot:layout_24_reveal_fps_label", "1"}, {"report", "1"}, {"close", "10"}};
    private static final String[][] COMPACT_SCRIPT = new String[][]{{"menu", "25"}, {"density:COMPACT", "10"}, {"select:kill_effects", "35"}, {"top", "20"}, {"shot:compact_01_kill", "1"}, {"onscreen", "1"}, {"scroll:250", "25"}, {"shot:compact_02_kill_lower", "1"}, {"onscreen", "1"}, {"density:DENSE", "25"}, {"shot:compact_03_kill_dense", "1"}, {"onscreen", "1"}, {"density:COMFORTABLE", "25"}, {"shot:compact_04_kill_comfortable", "1"}, {"onscreen", "1"}, {"density:COMPACT", "20"}, {"select:watermark", "35"}, {"top", "20"}, {"shot:compact_05_watermark", "1"}, {"onscreen", "1"}, {"options:glint=true", "20"}, {"shot:compact_06_wm_glint_open", "1"}, {"popover:accent", "25"}, {"shot:compact_07_color_popover", "1"}, {"closepop", "10"}, {"popover:glass", "20"}, {"shot:compact_08_choice_popover", "1"}, {"closepop", "10"}, {"menu:opacity", "20"}, {"shot:compact_09_context_menu", "1"}, {"closepop", "10"}, {"type:opacity=0.5", "10"}, {"report", "1"}, {"pin:rolling", "25"}, {"top", "20"}, {"shot:compact_10_pinned", "1"}, {"report", "1"}, {"pin:rolling", "10"}, {"select:weapons", "40"}, {"top", "20"}, {"shot:compact_11_weapons", "1"}, {"onscreen", "1"}, {"select:ambience", "35"}, {"top", "20"}, {"shot:compact_12_ambience", "1"}, {"onscreen", "1"}, {"select:ui", "40"}, {"top", "20"}, {"shot:compact_13_ui", "1"}, {"select:dynamic_skies", "40"}, {"top", "20"}, {"shot:compact_14_skies", "1"}, {"select:particles", "35"}, {"top", "20"}, {"popover:replaceWith", "20"}, {"shot:compact_15_dropdown", "1"}, {"closepop", "5"}, {"select:glow", "35"}, {"top", "20"}, {"shot:compact_16_glow", "1"}, {"select:target_aura", "35"}, {"top", "20"}, {"shot:compact_17_aura", "1"}, {"onscreen", "1"}, {"density:DENSE", "20"}, {"select:weapons", "35"}, {"top", "20"}, {"shot:compact_18_weapons_dense", "1"}, {"select:dynamic_skies", "35"}, {"top", "20"}, {"shot:compact_19_skies_dense", "1"}, {"onscreen", "1"}, {"density:COMPACT", "20"}, {"select:kill_effects", "25"}, {"search:glow", "30"}, {"shot:compact_20_search", "1"}, {"report", "1"}, {"search:", "10"}, {"settings", "30"}, {"shot:compact_21_settings_page", "1"}, {"close", "10"}};
    private static final String[][] NAV_SCRIPT = new String[][]{{"forget", "1"}, {"density:COMPACT", "1"}, {"sidebar:FULL", "1"}, {"menu", "30"}, {"report", "1"}, {"backshown", "1"}, {"nav", "1"}, {"shot:nav_01_first_open", "1"}, {"navdot:landing_impact", "10"}, {"navdot:landing_impact", "10"}, {"navclick:kill_effects", "40"}, {"report", "1"}, {"backshown", "1"}, {"header", "1"}, {"jump", "1"}, {"onscreen", "1"}, {"shot:nav_02_kill_header", "1"}, {"chip:Motion", "40"}, {"jump", "1"}, {"sticky", "1"}, {"shot:nav_03_kill_jump_motion", "1"}, {"scroll:150", "30"}, {"sticky", "1"}, {"jump", "1"}, {"shot:nav_04_kill_sticky", "1"}, {"chip:*all", "30"}, {"report", "1"}, {"jump", "1"}, {"shot:nav_05_kill_collapsed", "1"}, {"chip:*all", "30"}, {"jump", "1"}, {"goback", "30"}, {"report", "1"}, {"global:glow", "30"}, {"globalreport", "1"}, {"shot:nav_06_global_search", "1"}, {"enter", "14"}, {"report", "1"}, {"shot:nav_07_revealed_from_search", "1"}, {"wait", "25"}, {"globalbutton", "20"}, {"report", "1"}, {"global:color", "25"}, {"globalclick:kill_effects", "30"}, {"report", "1"}, {"globalbutton", "20"}, {"report", "1"}, {"escape", "10"}, {"report", "1"}, {"globalbutton", "20"}, {"escape", "10"}, {"report", "1"}, {"global:no such setting at all", "20"}, {"globalreport", "1"}, {"escape", "10"}, {"report", "1"}, {"sidebar:ICONS", "30"}, {"nav", "1"}, {"shot:nav_08_sidebar_icons", "1"}, {"navclick:weapons", "40"}, {"report", "1"}, {"shot:nav_09_icons_weapons", "1"}, {"navdot:weapons", "10"}, {"navdot:weapons", "10"}, {"globalbutton", "25"}, {"report", "1"}, {"global:speed", "25"}, {"globalreport", "1"}, {"shot:nav_10_icons_search", "1"}, {"escape", "10"}, {"escape", "10"}, {"report", "1"}, {"select:watermark", "40"}, {"top", "20"}, {"sticky", "1"}, {"onscreen", "1"}, {"shot:nav_11_two_columns", "1"}, {"scroll:120", "30"}, {"sticky", "1"}, {"shot:nav_12_two_columns_sticky", "1"}, {"sidebar:HIDDEN", "30"}, {"header", "1"}, {"shot:nav_13_sidebar_hidden", "1"}, {"sectionsmenu", "20"}, {"shot:nav_14_hidden_sections", "1"}, {"sectionsdot:glow", "10"}, {"sectionsdot:glow", "10"}, {"sectionspick:weapons", "35"}, {"report", "1"}, {"globalbutton", "25"}, {"report", "1"}, {"global:color", "25"}, {"globalreport", "1"}, {"shot:nav_15_hidden_search", "1"}, {"escape", "10"}, {"escape", "10"}, {"report", "1"}, {"ctrlshiftf", "20"}, {"report", "1"}, {"escape", "10"}, {"report", "1"}, {"sidebar:FULL", "30"}, {"navtop", "15"}, {"fold:Combat", "25"}, {"nav", "1"}, {"shot:nav_16_category_folded", "1"}, {"fold:Combat", "25"}, {"nav", "1"}, {"density:DENSE", "20"}, {"select:kill_effects", "35"}, {"top", "20"}, {"onscreen", "1"}, {"shot:nav_17_dense", "1"}, {"density:COMFORTABLE", "20"}, {"top", "20"}, {"onscreen", "1"}, {"shot:nav_18_comfortable", "1"}, {"density:COMPACT", "20"}, {"top", "20"}, {"onscreen", "1"}, {"select:ambience", "35"}, {"page:style:Snowfall", "35"}, {"report", "1"}, {"backshown", "1"}, {"goback", "30"}, {"report", "1"}, {"backshown", "1"}, {"goback", "30"}, {"report", "1"}, {"settings", "30"}, {"backshown", "1"}, {"scrollsettings:200", "25"}, {"shot:nav_19_settings_interface", "1"}, {"close", "15"}, {"menu", "30"}, {"report", "1"}, {"select:glow", "30"}, {"close", "15"}, {"menu", "30"}, {"report", "1"}, {"close", "15"}, {"memorypage:#overview", "1"}, {"menu", "30"}, {"report", "1"}, {"select:kill_effects", "30"}, {"density:COMFORTABLE", "15"}, {"chip:Colors", "40"}, {"onscreen", "1"}, {"density:COMPACT", "15"}, {"chip:Colors", "40"}, {"onscreen", "1"}, {"shot:nav_18_kill_compact_colors", "1"}, {"density:DENSE", "15"}, {"chip:Colors", "40"}, {"onscreen", "1"}, {"shot:nav_19_kill_dense_colors", "1"}, {"select:watermark", "30"}, {"density:COMFORTABLE", "15"}, {"chip:Colors", "40"}, {"onscreen", "1"}, {"density:COMPACT", "15"}, {"chip:Colors", "40"}, {"onscreen", "1"}, {"density:DENSE", "15"}, {"chip:Colors", "40"}, {"onscreen", "1"}, {"select:target_aura", "30"}, {"density:COMFORTABLE", "15"}, {"chip:Size", "40"}, {"onscreen", "1"}, {"density:COMPACT", "15"}, {"chip:Size", "40"}, {"onscreen", "1"}, {"density:DENSE", "15"}, {"chip:Size", "40"}, {"onscreen", "1"}, {"density:COMPACT", "10"}, {"close", "10"}};
    private static final String[][] SCALE_SCRIPT = new String[][]{{"forget", "1"}, {"density:COMPACT", "1"}, {"sidebar:FULL", "1"}, {"scale:AUTO", "1"}, {"panelreset", "1"}, {"menu", "30"}, {"select:kill_effects", "35"}, {"scalereport", "1"}, {"onscreen", "1"}, {"shot:scale_01_auto_1080p", "1"}, {"scale:75", "30"}, {"scalereport", "1"}, {"onscreen", "1"}, {"shot:scale_02_75", "1"}, {"scale:150", "30"}, {"scalereport", "1"}, {"onscreen", "1"}, {"shot:scale_03_150", "1"}, {"scale:200", "30"}, {"scalereport", "1"}, {"onscreen", "1"}, {"shot:scale_04_200", "1"}, {"ctrlwheel:-1", "30"}, {"scalereport", "1"}, {"shot:scale_05_ctrl_wheel_down", "1"}, {"ctrl0", "30"}, {"scalereport", "1"}, {"fullscreen:true", "30"}, {"scalereport", "1"}, {"onscreen", "1"}, {"shot:scale_06_full_screen", "1"}, {"select:watermark", "35"}, {"sticky", "1"}, {"shot:scale_07_full_screen_watermark", "1"}, {"fullscreen:false", "30"}, {"select:kill_effects", "30"}, {"resize:120,60", "30"}, {"scalereport", "1"}, {"onscreen", "1"}, {"shot:scale_08_resized", "1"}, {"resize:-260,-200", "30"}, {"scalereport", "1"}, {"shot:scale_09_resized_small", "1"}, {"gripdouble", "30"}, {"scalereport", "1"}, {"resize:80,40", "30"}, {"close", "10"}, {"menu", "30"}, {"scalereport", "1"}, {"panelreset", "20"}, {"settings", "30"}, {"scrollsettings:200", "25"}, {"shot:scale_10_settings_interface", "1"}, {"winsize:1280x720", "40"}, {"scalereport", "1"}, {"shot:scale_11_720p_auto", "1"}, {"scale:150", "30"}, {"scalereport", "1"}, {"shot:scale_12_720p_150", "1"}, {"scale:AUTO", "10"}, {"winsize:1920x1080", "40"}, {"scalereport", "1"}, {"close", "10"}};
    private static final String[][] SETUP_SCRIPT = new String[][]{{"forget", "1"}, {"firsttime:true", "1"}, {"density:COMPACT", "1"}, {"sidebar:FULL", "1"}, {"scale:AUTO", "1"}, {"panelreset", "1"}, {"menu", "35"}, {"guide", "1"}, {"report", "1"}, {"nav", "1"}, {"shot:setup_01_guide_look", "1"}, {"guidekey:RETURN", "25"}, {"guide", "1"}, {"shot:setup_02_guide_size", "1"}, {"guidekey:RETURN", "30"}, {"guide", "1"}, {"report", "1"}, {"shot:setup_03_guide_effects", "1"}, {"navdot:hit_effect", "10"}, {"navdot:hit_effect", "10"}, {"guidekey:RETURN", "25"}, {"guide", "1"}, {"shot:setup_04_guide_where", "1"}, {"guidekey:LEFT", "10"}, {"guide", "1"}, {"guidekey:RETURN", "10"}, {"guidekey:RETURN", "15"}, {"guide", "1"}, {"navclick:kill_effects", "40"}, {"report", "1"}, {"hint", "1"}, {"look:-1", "1"}, {"top", "15"}, {"shot:setup_05_first_open_hint", "1"}, {"colors", "1"}, {"look:0", "15"}, {"colorscheck", "1"}, {"shot:setup_06_subtle", "1"}, {"look:2", "15"}, {"colorscheck", "1"}, {"look:1", "15"}, {"colorscheck", "1"}, {"navclick:target_aura", "30"}, {"nav", "1"}, {"navclick:kill_effects", "35"}, {"hint", "1"}, {"select:ambience", "35"}, {"look:-1", "1"}, {"page:style:Snowfall", "35"}, {"look:-1", "1"}, {"colors", "1"}, {"look:2", "15"}, {"colorscheck", "1"}, {"top", "15"}, {"shot:setup_07_ambience_style_look", "1"}, {"look:1", "10"}, {"select:target_aura", "35"}, {"look:-1", "1"}, {"select:weapons", "35"}, {"look:-1", "1"}, {"select:watermark", "35"}, {"look:-1", "1"}, {"select:ui", "35"}, {"look:-1", "1"}, {"select:dynamic_skies", "35"}, {"look:-1", "1"}, {"select:particles", "35"}, {"look:-1", "1"}, {"select:glow", "35"}, {"look:-1", "1"}, {"select:hit_effect", "35"}, {"look:-1", "1"}, {"select:landing_impact", "35"}, {"look:-1", "1"}, {"settings", "30"}, {"scrollsettings:330", "25"}, {"guideopen", "20"}, {"guide", "1"}, {"shot:setup_08_guide_again", "1"}, {"guidekey:ESCAPE", "10"}, {"guide", "1"}, {"firsttime:false", "1"}, {"close", "10"}};
    private static final String[][] MEASURE_SCRIPT = GuiSelfTest.buildMeasureScript();
    private static final String[][] CLICKS_SCRIPT = GuiSelfTest.buildClicksScript();
    private static final String[][] CHECK_SCRIPT = new String[][]{{"forget", "1"}, {"firsttime:false", "1"}, {"density:COMPACT", "1"}, {"sidebar:FULL", "1"}, {"scale:AUTO", "1"}, {"panelreset", "1"}, {"menu", "30"}, {"select:weapons", "40"}, {"overlay:true", "20"}, {"shot:check_01_overlay_weapons", "1"}, {"overlay:false", "5"}, {"close", "10"}, {"guicheck", "40"}, {"guicheckwait", "20"}, {"guicheckreport", "1"}, {"close", "10"}};
    private static final String[][] FIXES_SCRIPT = new String[][]{{"forget", "1"}, {"firsttime:false", "1"}, {"density:COMFORTABLE", "1"}, {"sidebar:FULL", "1"}, {"scale:AUTO", "1"}, {"panelreset", "1"}, {"theme:DARK", "1"}, {"menu", "30"}, {"select:glow", "40"}, {"revealslider", "25"}, {"sliderwheel", "25"}, {"sliderwheel", "25"}, {"density:COMPACT", "20"}, {"top", "20"}, {"sliderwheel", "25"}, {"density:COMFORTABLE", "20"}, {"colorstatic", "10"}, {"expandcolor", "40"}, {"colorwheel", "25"}, {"shot:fixes_01_color_picker_wheel", "1"}, {"colorrestore", "5"}, {"close", "15"}, {"guicolors", "50"}, {"guicolorswait", "5"}, {"shot:fixes_02_colors_dark", "1"}, {"guicolorsreport", "1"}, {"theme:LIGHT", "10"}, {"guicolorsagain", "10"}, {"guicolorswait", "5"}, {"shot:fixes_03_colors_light", "1"}, {"guicolorsreport", "1"}, {"theme:LIQUID_GLASS", "10"}, {"guicolorsagain", "10"}, {"guicolorswait", "5"}, {"shot:fixes_04_colors_liquid_glass", "1"}, {"guicolorsreport", "1"}, {"theme:TINTED_GLASS", "10"}, {"guicolorsagain", "10"}, {"guicolorswait", "5"}, {"shot:fixes_05_colors_tinted_glass", "1"}, {"guicolorsreport", "1"}, {"theme:DARK", "5"}, {"close", "15"}, {"scale:75", "1"}, {"guicolors", "60"}, {"guicolorswait", "5"}, {"shot:fixes_06_colors_75", "1"}, {"guicolorsreport", "1"}, {"close", "15"}, {"scale:200", "1"}, {"guicolors", "60"}, {"guicolorswait", "5"}, {"shot:fixes_07_colors_200", "1"}, {"guicolorsreport", "1"}, {"close", "15"}, {"scale:AUTO", "1"}, {"theme:RESTORE", "1"}};
    private static final boolean FIXES = "gui_fixes".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static Theme.Style themeBefore;
    private static final boolean CHECK;
    private static final boolean CLICKS;
    private static final boolean MEASURE;
    private static final boolean COMPACT;
    private static final boolean NAV;
    private static final boolean SCALE;
    private static final boolean SETUP;
    private static String colorsBefore;
    private static int step;

    private static String[][] buildMeasureScript() {
        String[] sections = new String[]{"weapons", "kill_effects", "ambience", "watermark", "target_aura", "hit_effect", "landing_impact", "particles", "glow", "dynamic_skies", "ui"};
        ArrayList<String[]> s = new ArrayList<String[]>();
        s.add(new String[]{"forget", "1"});
        s.add(new String[]{"sidebar:FULL", "1"});
        s.add(new String[]{"scale:AUTO", "1"});
        s.add(new String[]{"panelreset", "1"});
        s.add(new String[]{"density:COMPACT", "1"});
        s.add(new String[]{"menu", "1"});
        s.add(new String[]{"perf:reset", "60"});
        s.add(new String[]{"perf:opening the menu (search indexes built ahead)", "1"});
        for (String density : new String[]{"COMPACT", "COMFORTABLE", "DENSE"}) {
            s.add(new String[]{"density:" + density, "10"});
            for (String id : sections) {
                s.add(new String[]{"select:" + id, "45"});
                s.add(new String[]{"top", "10"});
                s.add(new String[]{"scrollmax", "1"});
                if (!density.equals("COMPACT")) continue;
                s.add(new String[]{"inview", "1"});
            }
        }
        s.add(new String[]{"density:COMPACT", "10"});
        s.add(new String[]{"select:dynamic_skies", "40"});
        s.add(new String[]{"perf:reset", "1"});
        s.add(new String[]{"scroll:300", "25"});
        s.add(new String[]{"scroll:600", "25"});
        s.add(new String[]{"scroll:0", "25"});
        s.add(new String[]{"perf:scrolling", "1"});
        s.add(new String[]{"chip:*all", "20"});
        s.add(new String[]{"chip:*all", "25"});
        s.add(new String[]{"perf:folding and unfolding every group", "1"});
        s.add(new String[]{"search:speed", "25"});
        s.add(new String[]{"search:glow", "25"});
        s.add(new String[]{"search:", "20"});
        s.add(new String[]{"perf:searching", "1"});
        s.add(new String[]{"ctrlwheel:+1", "20"});
        s.add(new String[]{"ctrlwheel:+1", "20"});
        s.add(new String[]{"ctrl0", "25"});
        s.add(new String[]{"resize:200,80", "20"});
        s.add(new String[]{"gripdouble", "25"});
        s.add(new String[]{"perf:zooming and resizing", "1"});
        s.add(new String[]{"close", "10"});
        return (String[][])s.toArray((T[])new String[0][]);
    }

    private static String[][] buildClicksScript() {
        ArrayList<String[]> s = new ArrayList<String[]>();
        s.add(new String[]{"sidebar:FULL", "1"});
        s.add(new String[]{"scale:AUTO", "1"});
        s.add(new String[]{"panelreset", "1"});
        s.add(new String[]{"menu", "30"});
        for (String density : new String[]{"COMPACT", "DENSE"}) {
            s.add(new String[]{"density:" + density, "15"});
            s.add(new String[]{"select:ui", "35"});
            for (String tab : new String[]{"crosshair", "scoreboard", "tab", "chat", "nametag", "itemhud"}) {
                s.add(new String[]{"uitab:" + tab, "25"});
                s.add(new String[]{"top", "15"});
                s.add(new String[]{"previewclicks", "5"});
                s.add(new String[]{"scroll:60", "20"});
                s.add(new String[]{"previewclicks", "5"});
            }
            for (String id : new String[]{"weapons", "watermark"}) {
                s.add(new String[]{"select:" + id, "35"});
                s.add(new String[]{"top", "15"});
                s.add(new String[]{"previewclicks", "5"});
                s.add(new String[]{"scroll:60", "20"});
                s.add(new String[]{"previewclicks", "5"});
            }
        }
        s.add(new String[]{"density:COMPACT", "5"});
        s.add(new String[]{"close", "10"});
        return (String[][])s.toArray((T[])new String[0][]);
    }

    private GuiSelfTest() {
    }

    private static FuriahScreen screen(Minecraft mc) {
        return SelfTest.screen(mc);
    }

    static int step(Minecraft mc) {
        String[][] script;
        if (step == 0) {
            SelfTest.calm(mc);
            mc.field_71474_y.field_74319_N = false;
            step = 1;
            return 20;
        }
        int i = step - 1;
        String[][] stringArray = FIXES ? FIXES_SCRIPT : (CHECK ? CHECK_SCRIPT : (CLICKS ? CLICKS_SCRIPT : (MEASURE ? MEASURE_SCRIPT : (SETUP ? SETUP_SCRIPT : (SCALE ? SCALE_SCRIPT : (NAV ? NAV_SCRIPT : (script = COMPACT ? COMPACT_SCRIPT : LAYOUT_SCRIPT)))))));
        if (i >= script.length) {
            return -1;
        }
        String action = script[i][0];
        int wait = Integer.parseInt(script[i][1]);
        if (GuiSelfTest.navAction(mc, action)) {
            ++step;
            return wait;
        }
        if (action.startsWith("density:")) {
            GuiSelfTest.screen(mc).densityForTest(Density.Mode.valueOf(action.substring(8)));
        } else if (action.equals("onscreen")) {
            int[] n = GuiSelfTest.screen(mc).onScreenForTest();
            SelfTest.report("on screen (" + Density.get() + ", " + GuiSelfTest.screen(mc).pageForTest() + "): " + n[0] + " settings in " + n[1] + " rows");
        } else if (action.startsWith("popover:")) {
            if (!GuiSelfTest.screen(mc).popoverForTest(action.substring(8), false)) {
                SelfTest.report("no popover for " + action.substring(8));
            }
        } else if (action.startsWith("menu:")) {
            if (!GuiSelfTest.screen(mc).popoverForTest(action.substring(5), true)) {
                SelfTest.report("no menu for " + action.substring(5));
            }
        } else if (action.equals("closepop")) {
            GuiSelfTest.screen(mc).closePopoverForTest();
        } else if (action.startsWith("options:")) {
            String[] kv = action.substring(8).split("=", 2);
            SelfTest.report("options of " + kv[0] + ": " + GuiSelfTest.screen(mc).optionsForTest(kv[0], Boolean.parseBoolean(kv[1])));
        } else if (action.startsWith("type:")) {
            String[] kv = action.substring(5).split("=", 2);
            SelfTest.report("typed " + kv[1] + " into " + kv[0] + ": now " + GuiSelfTest.screen(mc).typeSliderForTest(kv[0], kv[1]));
        } else if (action.startsWith("pin:")) {
            GuiSelfTest.screen(mc).pinForTest(action.substring(4));
        } else if (action.equals("settings")) {
            GuiSelfTest.screen(mc).openSettingsForTest();
        } else if (action.equals("menu")) {
            mc.func_147108_a((GuiScreen)new FuriahScreen(null));
        } else if (action.equals("close")) {
            mc.func_147108_a(null);
        } else if (action.startsWith("select:")) {
            GuiSelfTest.screen(mc).selectModuleForTest(action.substring(7));
        } else if (action.startsWith("page:")) {
            if (!GuiSelfTest.screen(mc).openPageForTest(action.substring(5))) {
                SelfTest.report("no page " + action.substring(5));
            }
        } else if (action.equals("back")) {
            GuiSelfTest.screen(mc).backForTest();
        } else if (action.equals("top")) {
            GuiSelfTest.screen(mc).scrollToTopForTest();
        } else if (action.startsWith("scroll:")) {
            GuiSelfTest.screen(mc).scrollForTest(Float.parseFloat(action.substring(7)));
        } else if (action.startsWith("search:")) {
            GuiSelfTest.screen(mc).searchForTest(action.substring(7));
        } else if (action.startsWith("reveal:")) {
            String id = action.substring(7);
            if (!GuiSelfTest.screen(mc).revealSettingForTest(id)) {
                SelfTest.report("cannot reveal " + id);
            }
        } else if (action.startsWith("set:")) {
            String[] kv = action.substring(4).split("=", 2);
            int dot = kv[0].indexOf(46);
            GuiSelfTest.set(kv[0].substring(0, dot), kv[0].substring(dot + 1), kv[1]);
        } else if (action.startsWith("shot:")) {
            SelfTest.screenshot(mc, action.substring(5));
        } else if (action.equals("report")) {
            FuriahScreen s = GuiSelfTest.screen(mc);
            SelfTest.report("menu: page " + s.pageForTest() + " / " + s.subPageForTest() + ", groups " + s.groupsForTest() + (s.searchTextForTest().isEmpty() ? "" : ", search '" + s.searchTextForTest() + "': " + s.searchRowsForTest()) + (s.pulseForTest() != null ? ", pulsing " + s.pulseForTest() : ""));
        } else {
            throw new IllegalArgumentException("unknown gui self-test action " + action);
        }
        ++step;
        return wait;
    }

    private static boolean navAction(Minecraft mc, String action) {
        if (action.equals("forget")) {
            MenuMemory.forget();
            return true;
        }
        if (action.startsWith("memorypage:")) {
            MenuMemory.pageForTest(action.substring(11));
            return true;
        }
        if (action.equals("guicheck")) {
            GuiCheck.request();
            return true;
        }
        if (action.equals("guicheckwait")) {
            if (GuiCheck.isRunning()) {
                --step;
            }
            return true;
        }
        if (action.equals("guicheckreport")) {
            SelfTest.report("GUI check: " + GuiCheck.lastSummary);
            return true;
        }
        if (action.startsWith("overlay:")) {
            UiProbe.overlay = Boolean.parseBoolean(action.substring(8));
            return true;
        }
        if (action.equals("sliderwheel")) {
            SelfTest.report("wheel over a slider: " + GuiSelfTest.screen(mc).sliderWheelForTest());
            return true;
        }
        if (action.equals("colorwheel")) {
            SelfTest.report("wheel over a color picker: " + GuiSelfTest.screen(mc).colorWheelForTest());
            return true;
        }
        if (action.equals("expandcolor")) {
            GuiSelfTest.screen(mc).expandColorPickerForTest();
            return true;
        }
        if (action.equals("revealslider")) {
            GuiSelfTest.screen(mc).revealSliderForTest();
            return true;
        }
        if (action.equals("colorstatic") || action.equals("colorrestore")) {
            GuiSelfTest.screen(mc).colorStaticForTest(action.equals("colorrestore"));
            return true;
        }
        if (action.equals("guicolors")) {
            GuiColors.request();
            return true;
        }
        if (action.equals("guicolorsagain")) {
            GuiColors.againForTest();
            return true;
        }
        if (action.equals("guicolorswait")) {
            if (GuiColors.isOpen() && GuiColors.lastOff < 0) {
                --step;
            }
            return true;
        }
        if (action.equals("guicolorsreport")) {
            SelfTest.report("GUI colors: " + GuiColors.lastSummary);
            return true;
        }
        if (action.startsWith("theme:")) {
            String style = action.substring(6);
            if (themeBefore == null) {
                themeBefore = FuriahsVisuals.instance.getTheme().get();
            }
            FuriahsVisuals.instance.getTheme().set(style.equals("RESTORE") ? themeBefore : Theme.Style.valueOf(style));
            return true;
        }
        if (action.startsWith("sidebar:")) {
            MenuPrefs.SIDEBAR.set(MenuPrefs.SidebarStyle.valueOf(action.substring(8)));
            return true;
        }
        if (action.startsWith("density:")) {
            MenuPrefs.VIEW_THEME.set(Density.Mode.valueOf(action.substring(8)));
            return true;
        }
        if (action.startsWith("scale:")) {
            String v = action.substring(6);
            if (v.equals("AUTO")) {
                MenuPrefs.GUI_SCALE_AUTO.set(true);
            } else {
                MenuPrefs.GUI_SCALE.set(Integer.parseInt(v));
                MenuPrefs.GUI_SCALE_AUTO.set(false);
            }
            return true;
        }
        if (action.startsWith("firsttime:")) {
            FuriahScreen.firstTimeForTest = Boolean.parseBoolean(action.substring(10));
            return true;
        }
        if (action.startsWith("fullscreen:")) {
            MenuPrefs.FULL_SCREEN.set(Boolean.parseBoolean(action.substring(11)));
            return true;
        }
        if (action.equals("panelreset")) {
            MenuPrefs.PANEL_W.set(0.0);
            MenuPrefs.PANEL_H.set(0.0);
            MenuPrefs.FULL_SCREEN.set(false);
            return true;
        }
        if (action.startsWith("winsize:")) {
            String[] wh = action.substring(8).split("x");
            GlowSelfTest.resize(mc, Integer.parseInt(wh[0]), Integer.parseInt(wh[1]));
            return true;
        }
        if (!(mc.field_71462_r instanceof FuriahScreen)) {
            return false;
        }
        FuriahScreen s = GuiSelfTest.screen(mc);
        if (action.equals("backshown")) {
            SelfTest.report("header \u2190 on " + s.pageForTest() + " / " + s.subPageForTest() + ": " + (s.backShownForTest() ? "shown" : "none"));
        } else if (action.startsWith("navdot:")) {
            String id = action.substring(7);
            float[] p = s.navDotForTest(id);
            if (p == null) {
                SelfTest.report("no sidebar dot for " + id);
            } else {
                s.clickForTest(p[0], p[1]);
                SelfTest.report("clicked the sidebar dot of " + id + " -> " + id + " " + (FuriahsVisuals.instance.getModules().get(id).isEnabled() ? "on" : "off") + ", page " + s.pageForTest());
            }
        } else if (action.startsWith("global:")) {
            s.globalSearchForTest(action.substring(7));
            SelfTest.report("typed '" + action.substring(7) + "' into the search through every section -> page " + s.pageForTest());
        } else if (action.equals("globalreport")) {
            SelfTest.report("search through every section ('" + s.globalTextForTest() + "', page " + s.pageForTest() + "): " + s.globalResultsForTest());
        } else if (action.equals("globalbutton")) {
            float[] p = s.globalButtonForTest();
            if (p != null) {
                s.clickForTest(p[0], p[1]);
            }
            SelfTest.report("search box / magnifier " + (p == null ? "not shown" : "clicked") + " -> page " + s.pageForTest() + ", box " + (s.globalBoxForTest() == null ? "hidden" : "shown") + " with '" + s.globalTextForTest() + "'");
        } else if (action.startsWith("globalclick:")) {
            String page = action.substring(12);
            float[] p = s.globalResultForTest(page);
            if (p == null) {
                SelfTest.report("no match listed for " + page);
            } else {
                s.clickForTest(p[0], p[1]);
            }
        } else if (action.equals("escape")) {
            s.keyForTest('\u0000', 1, false);
        } else if (action.equals("ctrlshiftf")) {
            s.keyForTest('\u0006', 33, true, true);
        } else if (action.equals("sectionsmenu")) {
            float[] p = s.sectionsButtonForTest();
            if (p != null) {
                s.clickForTest(p[0], p[1]);
            }
            SelfTest.report("\u2630 " + (p == null ? "not shown" : "clicked") + " -> its list " + (s.sectionsRowForTest("target_aura", false) != null ? "open" : "closed"));
        } else if (action.startsWith("sectionsdot:") || action.startsWith("sectionspick:")) {
            boolean dot = action.startsWith("sectionsdot:");
            String id = action.substring(action.indexOf(58) + 1);
            float[] p = s.sectionsRowForTest(id, dot);
            if (p == null) {
                SelfTest.report("no row for " + id + " in the sections' list");
            } else {
                s.clickForTest(p[0], p[1]);
                SelfTest.report("clicked " + (dot ? "the dot of " : "") + id + " in the sections' list -> page " + s.pageForTest() + (dot ? ", " + id + " " + (FuriahsVisuals.instance.getModules().get(id).isEnabled() ? "on" : "off") : "") + ", list " + (s.sectionsRowForTest(id, false) != null ? "open" : "closed"));
            }
        } else if (action.equals("jump")) {
            SelfTest.report("jump bar: " + s.jumpBarForTest());
        } else if (action.startsWith("chip:")) {
            float[] p = s.jumpChipForTest(action.substring(5));
            if (p == null) {
                SelfTest.report("no chip " + action.substring(5));
            } else {
                s.clickForTest(p[0], p[1]);
            }
        } else if (action.equals("sticky")) {
            SelfTest.report("list: " + s.stickyForTest() + ", scrolled " + s.listScrollForTest());
        } else if (action.equals("goback")) {
            boolean went = s.goBackForTest();
            SelfTest.report("\u2190 " + (went ? "went back" : "did nothing") + " -> page " + s.pageForTest() + " / " + s.subPageForTest());
        } else if (action.equals("enter")) {
            s.keyForTest('\r', 28, false);
        } else if (action.equals("nav")) {
            SelfTest.report("sidebar: " + s.sidebarForTest());
        } else if (action.startsWith("fold:")) {
            float[] p = s.navCategoryForTest(action.substring(5));
            if (p == null) {
                SelfTest.report("no category " + action.substring(5));
            } else {
                s.clickForTest(p[0], p[1]);
            }
        } else if (action.startsWith("navclick:")) {
            String at;
            float[] p = s.navRowForTest(action.substring(9));
            String string = at = p == null ? null : s.navAtForTest(p[0], p[1]);
            if (p != null) {
                s.clickForTest(p[0], p[1]);
            }
            SelfTest.report("sidebar click on " + at + " -> page " + s.pageForTest());
        } else if (action.equals("header")) {
            float[] h = s.headerForTest();
            SelfTest.report(String.format(Locale.ROOT, "header %.0f tall: back %s, switch %.0f,%.0f, reset %.0f,%.0f, move HUD %s, Settings icon %s, search %.0f,%.0f %.0fx%.0f", Float.valueOf(h[10]), h[0] < -5000.0f ? "none" : String.format(Locale.ROOT, "%.0f,%.0f", Float.valueOf(h[0]), Float.valueOf(h[1])), Float.valueOf(h[2]), Float.valueOf(h[3]), Float.valueOf(h[4]), Float.valueOf(h[5]), h[6] < -5000.0f ? "none" : String.format(Locale.ROOT, "%.0f,%.0f", Float.valueOf(h[6]), Float.valueOf(h[7])), h[8] < -5000.0f ? "none" : String.format(Locale.ROOT, "%.0f,%.0f", Float.valueOf(h[8]), Float.valueOf(h[9])), Float.valueOf(h[11]), Float.valueOf(h[12]), Float.valueOf(h[13]), Float.valueOf(h[14])));
        } else if (action.startsWith("scrollsettings:")) {
            s.scrollSettingsForTest(Float.parseFloat(action.substring(15)));
        } else if (action.equals("navtop")) {
            s.navBarForTest().jumpTo(0.0f);
        } else if (action.equals("scalereport")) {
            SelfTest.report("GUI scale: " + s.scaleForTest());
        } else if (action.startsWith("ctrlwheel:")) {
            s.ctrlWheelForTest(Integer.parseInt(action.substring(10).replace("+", "")));
        } else if (action.equals("ctrl0")) {
            s.keyForTest('0', 11, true);
        } else if (action.startsWith("resize:")) {
            String[] d = action.substring(7).split(",");
            s.resizeForTest(Float.parseFloat(d[0]), Float.parseFloat(d[1]));
        } else if (action.equals("gripdouble")) {
            s.gripDoubleClickForTest();
        } else if (action.startsWith("uitab:")) {
            FuriahsVisuals.instance.getUi().selectForTest(action.substring(6));
        } else if (action.equals("previewclicks")) {
            SelfTest.report("clicks next to a folded preview (" + Density.get() + ", " + s.pageForTest() + "): " + s.clickNearPreviewForTest());
        } else if (action.startsWith("perf:")) {
            String what = action.substring(5);
            String t = FuriahScreen.drawTimeForTest(true);
            if (!what.equals("reset")) {
                SelfTest.report("menu draw time while " + what + " (" + s.pageForTest() + "): " + t);
            }
        } else if (action.equals("scrollmax")) {
            float[] e = s.scrollExtentForTest();
            SelfTest.report(String.format(Locale.ROOT, "scroll extent (%s, %s): %.0f units past a %.0f-unit view", Density.get(), s.pageForTest(), Float.valueOf(e[0]), Float.valueOf(e[1])));
        } else if (action.equals("inview")) {
            SelfTest.report("groups in view without scrolling (" + s.pageForTest() + "): " + s.groupsInViewForTest());
        } else if (action.equals("guide")) {
            int g = s.guideStepForTest();
            SelfTest.report("welcome guide: " + (g < 0 ? "closed" : "step " + (g + 1) + " of 4") + ", page " + s.pageForTest());
        } else if (action.startsWith("guidekey:")) {
            String k = action.substring(9);
            int code = k.equals("RETURN") ? 28 : (k.equals("LEFT") ? 203 : 1);
            s.keyForTest('\u0000', code, false);
        } else if (action.equals("guideopen")) {
            s.openGuideForTest();
        } else if (action.equals("hint")) {
            SelfTest.report("first-open hint on " + s.pageForTest() + ": " + (s.hintShownForTest() ? "shown" : "not shown"));
        } else if (action.startsWith("look:")) {
            SelfTest.report("starting look (" + s.pageForTest() + " / " + s.subPageForTest() + "): " + s.lookForTest(Integer.parseInt(action.substring(5))));
        } else if (action.equals("colors")) {
            colorsBefore = s.colorsForTest();
        } else if (action.equals("colorscheck")) {
            SelfTest.report("colors unchanged by the starting look: " + s.colorsForTest().equals(colorsBefore));
        } else {
            return action.equals("wait");
        }
        return true;
    }

    private static void set(String module, String id, String value) {
        Module m = FuriahsVisuals.instance.getModules().get(module);
        JsonPrimitive v = value.equals("true") || value.equals("false") ? new JsonPrimitive(Boolean.valueOf(Boolean.parseBoolean(value))) : (value.matches("-?[0-9.]+") ? new JsonPrimitive((Number)Double.parseDouble(value)) : new JsonPrimitive(value));
        for (Setting s : m.getSettings()) {
            if (!s.getId().equals(id)) continue;
            s.fromJson((JsonElement)v);
            return;
        }
        SelfTest.report("no setting " + module + "." + id);
    }

    static {
        CHECK = "gui_check".equals(System.getProperty("furiahsvisuals.selftest.only"));
        CLICKS = "gui_clicks".equals(System.getProperty("furiahsvisuals.selftest.only"));
        MEASURE = "gui_measure".equals(System.getProperty("furiahsvisuals.selftest.only"));
        COMPACT = "gui_compact".equals(System.getProperty("furiahsvisuals.selftest.only"));
        NAV = "gui_nav".equals(System.getProperty("furiahsvisuals.selftest.only"));
        SCALE = "gui_scale".equals(System.getProperty("furiahsvisuals.selftest.only"));
        SETUP = "gui_setup".equals(System.getProperty("furiahsvisuals.selftest.only"));
    }
}


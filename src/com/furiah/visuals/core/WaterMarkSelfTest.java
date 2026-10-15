/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.entity.boss.BossStatus
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.widget.ScrollBar;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.audio.MediaState;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.StringListSetting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.zip.InflaterInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.boss.BossStatus;

final class WaterMarkSelfTest {
    private static int step;
    private static int ticks;
    private static int index;
    private static final List<String> noticeLog;
    private static String lastNotice;
    private static final List<Float> costs;
    private static float scrollTarget;
    private static final String[][] CUSTOM;
    private static final float[] SCALES;
    private static int scaleIndex;
    private static final StringBuilder offsets;
    private static final String[][] EFFECTS;
    private static int effectIndex;

    private WaterMarkSelfTest() {
    }

    private static WaterMarkModule wm() {
        return (WaterMarkModule)FuriahsVisuals.instance.getModules().get("watermark");
    }

    private static Setting setting(String id) {
        for (Setting s : WaterMarkSelfTest.wm().getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        throw new IllegalArgumentException("no WaterMark setting " + id);
    }

    private static SliderSetting slider(String id) {
        return (SliderSetting)WaterMarkSelfTest.setting(id);
    }

    private static BooleanSetting bool(String id) {
        return (BooleanSetting)WaterMarkSelfTest.setting(id);
    }

    private static void anchor(String name) {
        ModeSetting a = (ModeSetting)WaterMarkSelfTest.setting("position");
        a.set(WaterMarkModule.Anchor.valueOf(name));
    }

    private static void shot(Minecraft mc, String name) {
        SelfTest.screenshot(mc, "wm_" + name);
    }

    private static String pill() {
        float[] p = WaterMarkSelfTest.wm().pillForTest();
        return String.format(Locale.ROOT, "x %.1f y %.1f w %.1f h %.1f (units; %.3f px each)", Float.valueOf(p[0]), Float.valueOf(p[1]), Float.valueOf(p[2]), Float.valueOf(p[3]), Float.valueOf(p[4]));
    }

    private static Module module(String id) {
        return FuriahsVisuals.instance.getModules().get(id);
    }

    /*
     * WARNING - void declaration
     */
    static int step(Minecraft mc) {
        WaterMarkModule wm = WaterMarkSelfTest.wm();
        if (step == 22 || step == 23) {
            BossStatus.field_82827_c = "Self-Test Boss";
            BossStatus.field_82826_b = 1000000;
            BossStatus.field_82828_a = 0.65f;
        }
        switch (step++) {
            case 0: {
                for (String string : new String[]{"target_aura", "hit_effect", "landing_impact", "glow", "particles", "dynamic_skies"}) {
                    WaterMarkSelfTest.module(string).setEnabled(true);
                }
                WaterMarkSelfTest.module("glow").setEnabled(false);
                WaterMarkSelfTest.module("dynamic_skies").setEnabled(false);
                SelfTest.report("WaterMark: as loaded from the config: FPS label " + WaterMarkSelfTest.bool("fps.suffix").get() + ", FPS icon " + WaterMarkSelfTest.setting("fps.icon").toJson() + ", Ping label " + WaterMarkSelfTest.bool("ping.label").get());
                wm.resetToDefaults();
                wm.setEnabled(true);
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                SelfTest.aim(mc, 180.0f, -4.0f);
                SelfTest.report("WaterMark: default order " + wm.orderForTest());
                return 40;
            }
            case 1: {
                WaterMarkSelfTest.shot(mc, "01_default");
                float[] p = wm.pillForTest();
                float sw = (float)mc.field_71443_c / p[4];
                SelfTest.report("WaterMark: default island " + WaterMarkSelfTest.pill() + ", centered: " + (Math.abs(p[0] + p[2] / 2.0f - sw / 2.0f) < 1.5f) + ", ping hidden in singleplayer: " + (wm.blockForTest("ping")[1] < 0.5f));
                FuriahsVisuals.instance.getTheme().set(Theme.Style.LIGHT);
                return 1;
            }
            case 2: {
                WaterMarkSelfTest.shot(mc, "02_theme_crossfade");
                return 12;
            }
            case 3: {
                WaterMarkSelfTest.shot(mc, "03_light");
                FuriahsVisuals.instance.getTheme().set(Theme.Style.LIQUID_GLASS);
                return 14;
            }
            case 4: {
                WaterMarkSelfTest.shot(mc, "04_liquid_glass");
                SelfTest.report("WaterMark: glass available: " + wm.glassForTest());
                FuriahsVisuals.instance.getTheme().set(Theme.Style.TINTED_GLASS);
                return 14;
            }
            case 5: {
                WaterMarkSelfTest.shot(mc, "05_tinted_glass");
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                for (String string : new String[]{"bps", "xyz", "system", "weather", "text", "audio"}) {
                    wm.showItemForTest(string, true);
                }
                return 2;
            }
            case 6: {
                WaterMarkSelfTest.shot(mc, "06_growing");
                SelfTest.report("WaterMark: growing " + WaterMarkSelfTest.pill());
                return 30;
            }
            case 7: {
                WaterMarkSelfTest.shot(mc, "07_all_modules");
                SelfTest.report("WaterMark: all modules " + WaterMarkSelfTest.pill() + " order " + wm.orderForTest());
                noticeLog.clear();
                lastNotice = null;
                WaterMarkSelfTest.module("landing_impact").setEnabled(false);
                WaterMarkSelfTest.module("hit_effect").setEnabled(false);
                WaterMarkSelfTest.module("landing_impact").setEnabled(true);
                WaterMarkSelfTest.module("target_aura").setEnabled(false);
                ticks = 0;
                return 4;
            }
            case 8: {
                WaterMarkSelfTest.shot(mc, "08_notice");
                step = 9;
                return 0;
            }
            case 9: {
                String n = wm.currentNoticeForTest();
                if (n != null && !n.equals(lastNotice)) {
                    noticeLog.add(n + " @" + ticks);
                }
                lastNotice = n;
                if (++ticks < 180 && (n != null || wm.queuedNoticesForTest() > 0 || ticks < 10)) {
                    step = 9;
                    return 0;
                }
                SelfTest.report("WaterMark: notices in order " + noticeLog + " (queued left " + wm.queuedNoticesForTest() + ")");
                WaterMarkSelfTest.module("hit_effect").setEnabled(true);
                WaterMarkSelfTest.module("target_aura").setEnabled(true);
                return 70;
            }
            case 10: {
                mc.func_147108_a((GuiScreen)new GuiChat());
                return 5;
            }
            case 11: {
                wm.settingsViewForTest(true);
                return 14;
            }
            case 12: {
                WaterMarkSelfTest.shot(mc, "09_settings_view");
                SelfTest.report("WaterMark: quick settings layer " + wm.layerForTest() + " " + WaterMarkSelfTest.pill());
                float[] chip = wm.chipForTest(wm.chipIndexForTest("particles"));
                boolean before = WaterMarkSelfTest.module("particles").isEnabled();
                boolean clicked = chip != null && wm.clickForTest(chip[0], chip[1]);
                SelfTest.report("WaterMark: chip click " + clicked + ", Particles " + before + " -> " + WaterMarkSelfTest.module("particles").isEnabled());
                return 6;
            }
            case 13: {
                WaterMarkSelfTest.shot(mc, "10_settings_capsule");
                WaterMarkSelfTest.module("particles").setEnabled(true);
                mc.func_147108_a(null);
                return 20;
            }
            case 14: {
                SelfTest.report("WaterMark: after chat closed, layer " + wm.layerForTest() + " (0 = modules)");
                for (String string : new String[]{"bps", "xyz", "system", "weather", "text", "audio"}) {
                    wm.showItemForTest(string, false);
                }
                WaterMarkSelfTest.bool("hideF3").set(true);
                return 30;
            }
            case 15: {
                WaterMarkSelfTest.anchor("TOP_LEFT");
                return 3;
            }
            case 16: {
                WaterMarkSelfTest.shot(mc, "11_moving");
                return 12;
            }
            case 17: {
                WaterMarkSelfTest.shot(mc, "12_top_left");
                SelfTest.report("WaterMark: top left " + WaterMarkSelfTest.pill());
                WaterMarkSelfTest.anchor("TOP_RIGHT");
                return 14;
            }
            case 18: {
                WaterMarkSelfTest.shot(mc, "13_top_right");
                SelfTest.report("WaterMark: top right " + WaterMarkSelfTest.pill());
                WaterMarkSelfTest.anchor("BOTTOM_RIGHT");
                return 14;
            }
            case 19: {
                WaterMarkSelfTest.shot(mc, "14_bottom_right");
                SelfTest.report("WaterMark: bottom right " + WaterMarkSelfTest.pill());
                WaterMarkSelfTest.anchor("BOTTOM_LEFT");
                return 14;
            }
            case 20: {
                WaterMarkSelfTest.shot(mc, "15_bottom_left");
                SelfTest.report("WaterMark: bottom left " + WaterMarkSelfTest.pill());
                mc.func_147108_a((GuiScreen)new GuiChat());
                return 14;
            }
            case 21: {
                WaterMarkSelfTest.shot(mc, "16_bottom_left_chat");
                float[] p = wm.pillForTest();
                float sh = (float)mc.field_71440_d / p[4];
                float chatTop = sh - 14.0f * (float)new ScaledResolution(mc).func_78325_e() / p[4];
                SelfTest.report("WaterMark: bottom left with chat " + WaterMarkSelfTest.pill() + ", clear of the chat input: " + (p[1] + p[3] <= chatTop + 0.5f));
                mc.func_147108_a(null);
                WaterMarkSelfTest.anchor("TOP_CENTER");
                return 16;
            }
            case 22: {
                return 16;
            }
            case 23: {
                WaterMarkSelfTest.shot(mc, "17_boss_bar");
                float[] p = wm.pillForTest();
                int sf = new ScaledResolution(mc).func_78325_e();
                SelfTest.report("WaterMark: with a boss bar " + WaterMarkSelfTest.pill() + ", below it: " + (p[1] * p[4] >= 17.0f * (float)sf));
                BossStatus.field_82826_b = 0;
                mc.field_71474_y.field_74330_P = true;
                return 12;
            }
            case 24: {
                WaterMarkSelfTest.shot(mc, "18_f3_hidden");
                SelfTest.report("WaterMark: F3 open, visibility " + wm.visibilityForTest());
                mc.field_71474_y.field_74330_P = false;
                WaterMarkSelfTest.slider("scale").set(0.5);
                return 14;
            }
            case 25: {
                WaterMarkSelfTest.shot(mc, "19_scale_half");
                SelfTest.report("WaterMark: scale 0.5 " + WaterMarkSelfTest.pill());
                WaterMarkSelfTest.slider("scale").set(2.0);
                return 14;
            }
            case 26: {
                WaterMarkSelfTest.shot(mc, "20_scale_double");
                SelfTest.report("WaterMark: scale 2 " + WaterMarkSelfTest.pill());
                WaterMarkSelfTest.slider("scale").set(1.0);
                WaterMarkSelfTest.setting("glass").fromJson((JsonElement)new JsonPrimitive("ON"));
                return 14;
            }
            case 27: {
                WaterMarkSelfTest.shot(mc, "21_glass_on_dark");
                WaterMarkSelfTest.setting("glass").reset();
                WaterMarkSelfTest.bool("hideF3").set(true);
                WaterMarkSelfTest.bool("time.seconds").set(true);
                ticks = 0;
                return 10;
            }
            case 28: {
                long ms = System.currentTimeMillis() % 1000L;
                if ((ms < 60L || ms > 150L) && ++ticks < 200) {
                    step = 28;
                    return 0;
                }
                WaterMarkSelfTest.shot(mc, "22_rolling_digits");
                WaterMarkSelfTest.bool("time.seconds").set(false);
                for (String id : new String[]{"bps", "xyz", "system", "weather", "text"}) {
                    wm.showItemForTest(id, true);
                }
                costs.clear();
                ticks = 0;
                return 40;
            }
            case 29: {
                costs.add(Float.valueOf(wm.costForTest()));
                if (++ticks < 200) {
                    step = 29;
                    return 0;
                }
                SelfTest.report(String.format(Locale.ROOT, "WaterMark: cost with 11 modules: avg %.4f ms, max %.4f ms per frame", Float.valueOf(WaterMarkSelfTest.avg(costs)), Float.valueOf(WaterMarkSelfTest.max(costs))));
                WaterMarkSelfTest.setting("glass").fromJson((JsonElement)new JsonPrimitive("ON"));
                costs.clear();
                ticks = 0;
                return 40;
            }
            case 30: {
                costs.add(Float.valueOf(wm.costForTest()));
                if (++ticks < 200) {
                    step = 30;
                    return 0;
                }
                SelfTest.report(String.format(Locale.ROOT, "WaterMark: cost with glass: avg %.4f ms, max %.4f ms per frame", Float.valueOf(WaterMarkSelfTest.avg(costs)), Float.valueOf(WaterMarkSelfTest.max(costs))));
                WaterMarkSelfTest.setting("glass").reset();
                WaterMarkSelfTest.shot(mc, "23_all_modules_again");
                for (String[] stringArray : CUSTOM) {
                    WaterMarkSelfTest.setting(stringArray[0]).fromJson((JsonElement)new JsonPrimitive(stringArray[1]));
                }
                WaterMarkSelfTest.bool("bps.label").set(false);
                WaterMarkSelfTest.bool("xyz.letters").set(false);
                WaterMarkSelfTest.bool("system.percent").set(false);
                WaterMarkSelfTest.bool("time.label").set(true);
                WaterMarkSelfTest.bool("server.label").set(true);
                return 20;
            }
            case 31: {
                WaterMarkSelfTest.shot(mc, "23b_custom_icons_labels");
                SelfTest.report("WaterMark: own icons and labels " + WaterMarkSelfTest.pill());
                for (String[] stringArray : CUSTOM) {
                    WaterMarkSelfTest.setting(stringArray[0]).reset();
                }
                for (String[] stringArray : new String[]{"bps.label", "xyz.letters", "system.percent", "time.label", "server.label"}) {
                    WaterMarkSelfTest.setting((String)stringArray).reset();
                }
                SelfTest.report("WaterMark: back to the usual icons and labels " + WaterMarkSelfTest.pill());
                wm.expandRowForTest("fps");
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                SelfTest.screen(mc).selectModuleForTest("watermark");
                return 25;
            }
            case 32: {
                WaterMarkSelfTest.shot(mc, "24_menu_page");
                SelfTest.screen(mc).scrollForTest(330.0f);
                return 20;
            }
            case 33: {
                WaterMarkSelfTest.shot(mc, "25_menu_page_style");
                SelfTest.screen(mc).expandGroupsForTest(true);
                SelfTest.screen(mc).scrollForTest(900.0f);
                return 20;
            }
            case 34: {
                WaterMarkSelfTest.shot(mc, "26_menu_page_audio");
                SelfTest.screen(mc).scrollForTest(1500.0f);
                return 20;
            }
            case 35: {
                WaterMarkSelfTest.shot(mc, "27_menu_page_weather");
                FuriahScreen screen = SelfTest.screen(mc);
                ScrollBar bar = screen.listBarForTest();
                float[] g = screen.listGeometryForTest();
                bar.jumpTo(0.0f);
                screen.dragListBarForTest(g[0] + 1.0f, g[1] + 5.0f, g[0] + 1.0f, g[1] + 125.0f);
                float f = bar.target;
                bar.wheel(120);
                float wheeled = bar.target;
                boolean track = bar.mouseDown(g[0] + 1.0f, g[1] + g[2] - 4.0f);
                bar.mouseUp();
                SelfTest.report(String.format(Locale.ROOT, "Scrollbar: content scrolls %.0f units; dragging the thumb 120 units down moved it to %.0f, a wheel turn up to %.0f (step %.0f), a click near the track's bottom (%s) glides to %.0f", Float.valueOf(bar.max()), Float.valueOf(f), Float.valueOf(wheeled), Float.valueOf(f - wheeled), track, Float.valueOf(bar.target)));
                scrollTarget = bar.target;
                return 20;
            }
            case 36: {
                ScrollBar bar = SelfTest.screen(mc).listBarForTest();
                SelfTest.report(String.format(Locale.ROOT, "Scrollbar: a second later it is at %.1f of %.1f", Float.valueOf(bar.scroll), Float.valueOf(scrollTarget)));
                SelfTest.screen(mc).showPresetsForTest();
                return 10;
            }
            case 37: {
                PresetManager pm = FuriahsVisuals.instance.getPresets();
                PresetManager.Preset old = pm.find("WM Self-Test");
                if (old != null) {
                    pm.delete(old);
                }
                String made = SelfTest.screen(mc).createPresetForTest("WM Self-Test");
                WaterMarkSelfTest.anchor("BOTTOM_RIGHT");
                WaterMarkSelfTest.slider("scale").set(1.5);
                WaterMarkSelfTest.shot(mc, "28_presets_page");
                SelfTest.report("WaterMark: preset saved: " + made + ", modified now: " + pm.isModified(pm.find("WM Self-Test")));
                return 10;
            }
            case 38: {
                PresetManager pm = FuriahsVisuals.instance.getPresets();
                PresetManager.Preset p = pm.find("WM Self-Test");
                String loaded = pm.load(p);
                String string = pm.exportCode(p);
                boolean cityInCode = WaterMarkSelfTest.decode(string).contains("weatherCity");
                SelfTest.report("WaterMark: preset loaded (" + loaded + "), position back to " + WaterMarkSelfTest.setting("position").toJson() + ", scale " + WaterMarkSelfTest.slider("scale").get() + ", code " + string.length() + " chars, city in code: " + cityInCode);
                mc.func_147108_a(null);
                return 8;
            }
            case 39: {
                MenuMemory.forget();
                WaterMarkSelfTest.shot(mc, "29_preset_loaded_notice");
                SelfTest.report("WaterMark: notice after loading: " + wm.currentNoticeForTest());
                PresetManager pm = FuriahsVisuals.instance.getPresets();
                PresetManager.Preset p = pm.find("WM Self-Test");
                if (p != null) {
                    pm.delete(p);
                }
                wm.resetToDefaults();
                return 40;
            }
            case 40: {
                WaterMarkSelfTest.setting("audioPreference").fromJson((JsonElement)new JsonPrimitive("ONLY"));
                ((StringListSetting)WaterMarkSelfTest.setting("audioOnlyApps")).set(Collections.singletonList("furiah-test-player.exe"));
                for (String string : new String[]{"server", "ping"}) {
                    wm.showItemForTest(string, false);
                }
                wm.showItemForTest("audio", true);
                ticks = 0;
                return 20;
            }
            case 41: {
                MediaState m = wm.audioForTest().media();
                if (!"Furiah-test-player".equals(m.app) && ++ticks < 120) {
                    step = 41;
                    return 2;
                }
                if (!"Furiah-test-player".equals(m.app)) {
                    SelfTest.report("WaterMark audio: no test player found (" + wm.audioForTest().status() + "), audio steps skipped");
                    wm.showItemForTest("audio", false);
                    step = 51;
                    return 10;
                }
                return 40;
            }
            case 42: {
                WaterMarkSelfTest.shot(mc, "30_audio_playing");
                MediaState m = wm.audioForTest().media();
                SelfTest.report("WaterMark audio: " + m.app + " '" + m.title + "' by " + m.artist + ", " + m.status + ", " + m.positionNow() + "/" + m.durationMs + " ms, cover " + !m.thumbKey.isEmpty() + ", real levels " + wm.audioForTest().levels(new float[17]) + ", listening " + wm.audioForTest().listening());
                mc.func_147108_a((GuiScreen)new GuiChat());
                return 10;
            }
            case 43: {
                float[] next = WaterMarkSelfTest.find(wm, "Next");
                boolean clicked = next != null && wm.clickForTest(next[0], next[1]);
                SelfTest.report("WaterMark audio: 'Next' clicked " + clicked);
                return 30;
            }
            case 44: {
                MediaState m = wm.audioForTest().media();
                SelfTest.report("WaterMark audio: after Next, '" + m.title + "'");
                WaterMarkSelfTest.shot(mc, "31_audio_next_chat");
                float[] pause = WaterMarkSelfTest.find(wm, "Pause");
                boolean clicked = pause != null && wm.clickForTest(pause[0], pause[1]);
                SelfTest.report("WaterMark audio: 'Pause' clicked " + clicked + ", shown at once as " + wm.audioForTest().media().status);
                return 24;
            }
            case 45: {
                WaterMarkSelfTest.shot(mc, "32_audio_paused");
                SelfTest.report("WaterMark audio: after Pause the player reports " + wm.audioForTest().media().status);
                float[] block = wm.blockForTest("audio");
                float[] pill = wm.pillForTest();
                boolean clicked = wm.clickForTest(block[0] + block[1] / 2.0f, pill[1] + pill[3] - 2.0f);
                SelfTest.report("WaterMark audio: progress line clicked " + clicked + ", position now " + wm.audioForTest().media().positionNow() + " ms");
                float[] fArray = WaterMarkSelfTest.find(wm, "Play");
                if (fArray != null) {
                    wm.clickForTest(fArray[0], fArray[1]);
                }
                WaterMarkSelfTest.setting("audioVisStyle").fromJson((JsonElement)new JsonPrimitive("BASS_PULSE"));
                WaterMarkSelfTest.bool("notifyTrack").set(true);
                return 30;
            }
            case 46: {
                WaterMarkSelfTest.shot(mc, "33_audio_bass_pulse");
                SelfTest.report("WaterMark audio: after Play the player reports " + wm.audioForTest().media().status);
                float[] next = WaterMarkSelfTest.find(wm, "Next");
                if (next != null) {
                    wm.clickForTest(next[0], next[1]);
                }
                return 14;
            }
            case 47: {
                WaterMarkSelfTest.shot(mc, "34_audio_track_notice");
                SelfTest.report("WaterMark audio: notice " + wm.currentNoticeForTest());
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 48: {
                SelfTest.screen(mc).selectModuleForTest("watermark");
                SelfTest.screen(mc).expandGroupsForTest(true);
                SelfTest.screen(mc).scrollForTest(1350.0f);
                return 25;
            }
            case 49: {
                WaterMarkSelfTest.shot(mc, "35_menu_audio_status");
                mc.func_147108_a(null);
                wm.showItemForTest("audio", false);
                return 30;
            }
            case 50: {
                SelfTest.report("WaterMark audio: helper after the Audio module was hidden: running " + wm.audioForTest().isRunning() + ", wanted " + wm.audioForTest().isWanted());
                wm.resetToDefaults();
                return 10;
            }
            case 51: {
                wm.resetToDefaults();
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                for (String string : new String[]{"bps", "xyz", "system", "weather", "text"}) {
                    wm.showItemForTest(string, true);
                }
                scaleIndex = 0;
                return 30;
            }
            case 52: {
                float[] o = wm.fvOffsetForTest();
                offsets.append(String.format(Locale.ROOT, "scale %.2f: %+.1f px (line-box centering: %+.1f px); ", Float.valueOf(SCALES[scaleIndex]), Float.valueOf(o[0]), Float.valueOf(o[1])));
                if (scaleIndex == 0) {
                    WaterMarkSelfTest.shot(mc, "36_fv_centered_separator");
                }
                if (++scaleIndex < SCALES.length) {
                    WaterMarkSelfTest.slider("scale").set(SCALES[scaleIndex]);
                    step = 52;
                    return 4;
                }
                SelfTest.report("WaterMark: FV's capitals against the middle line: " + offsets.toString().trim());
                WaterMarkSelfTest.slider("scale").set(1.0);
                WaterMarkSelfTest.setting("fvColor").fromJson((JsonElement)new JsonPrimitive("GLOBAL"));
                WaterMarkSelfTest.setting("text.color").fromJson((JsonElement)new JsonPrimitive("GLOBAL"));
                WaterMarkSelfTest.setting("fps.iconColor").fromJson((JsonElement)new JsonPrimitive("GLOBAL"));
                WaterMarkSelfTest.setting("weather.iconColor").fromJson((JsonElement)new JsonPrimitive("GLOBAL"));
                ((ColorSetting)WaterMarkSelfTest.setting("accent")).setMode(ColorSetting.Mode.GLOBAL);
                return 10;
            }
            case 53: {
                int[] c = wm.colorsForTest();
                boolean same = c[0] == c[5] && c[1] == c[5] && c[2] == c[5] && c[3] == c[5] && c[4] == c[5] && c[6] == c[5];
                SelfTest.report("WaterMark: all on Global: FV " + WaterMarkSelfTest.hex(c[0]) + ", FPS icon " + WaterMarkSelfTest.hex(c[1]) + ", weather icon " + WaterMarkSelfTest.hex(c[2]) + ", custom text " + WaterMarkSelfTest.hex(c[3]) + ", axis letters (accent on Global) " + WaterMarkSelfTest.hex(c[4]) + "; Global " + WaterMarkSelfTest.hex(c[5]) + " -> all the same: " + same);
                WaterMarkSelfTest.shot(mc, "37_colors_match");
                WaterMarkSelfTest.setting("gradients").fromJson((JsonElement)new JsonPrimitive("ACROSS"));
                return 6;
            }
            case 54: {
                void var5_80;
                int[] c = wm.colorsForTest();
                SelfTest.report("WaterMark: gradients across the island: FV " + WaterMarkSelfTest.hex(c[0]) + ", FPS icon " + WaterMarkSelfTest.hex(c[1]) + ", custom text " + WaterMarkSelfTest.hex(c[3]) + ", weather icon " + WaterMarkSelfTest.hex(c[2]) + " (left to right along the Global Color)");
                WaterMarkSelfTest.shot(mc, "38_gradient_across");
                String[] stringArray = new String[]{"fvColor", "text.color", "fps.iconColor", "weather.iconColor", "accent", "gradients"};
                int n = stringArray.length;
                boolean bl = false;
                while (var5_80 < n) {
                    String id = stringArray[var5_80];
                    WaterMarkSelfTest.setting(id).reset();
                    ++var5_80;
                }
                WaterMarkSelfTest.bool("glint").set(true);
                wm.glintForTest(0.5f);
                return 6;
            }
            case 55: {
                WaterMarkSelfTest.shot(mc, "39_glint");
                wm.glintForTest(0.3f);
                FuriahsVisuals.instance.getTheme().set(Theme.Style.LIGHT);
                return 14;
            }
            case 56: {
                WaterMarkSelfTest.shot(mc, "40_glint_light");
                FuriahsVisuals.instance.getTheme().set(Theme.Style.LIQUID_GLASS);
                wm.glintForTest(0.7f);
                return 14;
            }
            case 57: {
                WaterMarkSelfTest.shot(mc, "41_glint_glass");
                SelfTest.report("WaterMark: glint drawn at 50% (dark), 30% (light) and 70% (glass) of its sweep");
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                wm.glintForTest(Float.NaN);
                WaterMarkSelfTest.bool("glint").reset();
                effectIndex = 0;
                return 14;
            }
            case 58: {
                if (effectIndex > 0) {
                    WaterMarkSelfTest.shot(mc, "42_fv_" + EFFECTS[effectIndex - 1][0].toLowerCase(Locale.ROOT));
                }
                if (effectIndex < EFFECTS.length) {
                    WaterMarkSelfTest.setting("fv.effect").fromJson((JsonElement)new JsonPrimitive(EFFECTS[effectIndex][0]));
                    wm.fvEffectTimeForTest(Double.parseDouble(EFFECTS[effectIndex][1]));
                    ++effectIndex;
                    step = 58;
                    return 4;
                }
                SelfTest.report("WaterMark: FV effects shot: " + EFFECTS.length + " (" + WaterMarkSelfTest.setting("fv.effect").toJson() + " last)");
                wm.fvEffectTimeForTest(Double.NaN);
                WaterMarkSelfTest.setting("fv.effect").fromJson((JsonElement)new JsonPrimitive("SPIN"));
                costs.clear();
                ticks = 0;
                return 20;
            }
            case 59: {
                costs.add(Float.valueOf(wm.costForTest()));
                if (++ticks < 120) {
                    step = 59;
                    return 0;
                }
                SelfTest.report(String.format(Locale.ROOT, "WaterMark: cost with FV spinning in 3D (same modules): avg %.4f ms, max %.4f ms per frame", Float.valueOf(WaterMarkSelfTest.avg(costs)), Float.valueOf(WaterMarkSelfTest.max(costs))));
                WaterMarkSelfTest.setting("fv.effect").reset();
                wm.expandRowForTest("fps");
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                SelfTest.screen(mc).selectModuleForTest("watermark");
                SelfTest.screen(mc).scrollForTest(620.0f);
                return 30;
            }
            case 60: {
                scrollTarget = SelfTest.screen((Minecraft)mc).listBarForTest().target;
                mc.func_147108_a(null);
                return 10;
            }
            case 61: {
                SelfTest.report("WaterMark: the menu closed on page watermark at " + Math.round(scrollTarget) + "; remembered " + MenuMemory.describe());
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 25;
            }
            case 62: {
                FuriahScreen screen = SelfTest.screen(mc);
                SelfTest.report("WaterMark: reopened on page " + screen.pageForTest() + ", scrolled to " + Math.round(screen.listBarForTest().target) + " (was " + Math.round(scrollTarget) + ")");
                WaterMarkSelfTest.shot(mc, "43_menu_reopened");
                wm.expandRowForTest("fv");
                WaterMarkSelfTest.setting("fv.effect").fromJson((JsonElement)new JsonPrimitive("SPIN"));
                screen.scrollForTest(280.0f);
                return 20;
            }
            case 63: {
                WaterMarkSelfTest.shot(mc, "44_menu_fv_options");
                WaterMarkSelfTest.setting("fv.effect").reset();
                SelfTest.screen(mc).openSettingsForTest();
                return 10;
            }
            case 64: {
                mc.func_147108_a(null);
                return 10;
            }
            case 65: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 15;
            }
            case 66: {
                SelfTest.report("WaterMark: closed on Settings, reopened on " + SelfTest.screen(mc).pageForTest());
                mc.func_147108_a(null);
                wm.resetToDefaults();
                return 10;
            }
        }
        return -1;
    }

    private static String hex(int c) {
        return String.format(Locale.ROOT, "#%06X", c & 0xFFFFFF);
    }

    private static float[] find(WaterMarkModule wm, String tip) {
        float[] fArray;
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

    private static String decode(String code) {
        try {
            byte[] raw = Base64.getUrlDecoder().decode(code.substring(code.indexOf(45) + 1));
            JsonObject o = new JsonParser().parse((Reader)new InputStreamReader((InputStream)new InflaterInputStream(new ByteArrayInputStream(raw)), StandardCharsets.UTF_8)).getAsJsonObject();
            return o.toString();
        }
        catch (Exception e) {
            return "undecodable: " + e;
        }
    }

    private static float avg(List<Float> list) {
        float s = 0.0f;
        for (float f : list) {
            s += f;
        }
        return list.isEmpty() ? 0.0f : s / (float)list.size();
    }

    private static float max(List<Float> list) {
        float m = 0.0f;
        for (float f : list) {
            m = Math.max(m, f);
        }
        return m;
    }

    static {
        noticeLog = new ArrayList<String>();
        costs = new ArrayList<Float>();
        CUSTOM = new String[][]{{"fps.icon", "BOLT"}, {"fps.labelText", "FPS"}, {"fps.labelPlace", "BEFORE"}, {"fps.iconColor", "ACCENT"}, {"server.icon", "SERVER"}, {"xyz.icon", "PIN"}, {"system.icon", "CHART"}, {"system.cpuLabel", "Load"}, {"time.icon", "HOURGLASS"}, {"weather.icon", "THERMO"}, {"weather.iconColor", "WEATHER"}, {"weather.unitText", "DEGREE"}, {"text.icon", "HEART"}, {"text.iconColor", "GLOBAL"}};
        SCALES = new float[]{1.0f, 1.25f, 1.5f, 2.0f};
        offsets = new StringBuilder();
        EFFECTS = new String[][]{{"SPIN", "0.9"}, {"SWING", "1.0"}, {"FLIP", "0.25"}, {"TILT", "0"}, {"WAVE", "0.3"}, {"PULSE", "0.55"}, {"NEON", "3.5"}, {"GLITCH", "0.12"}};
    }
}


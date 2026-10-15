/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.util.Vec3
 *  org.lwjgl.input.Keyboard
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.ConfigManager;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.GlowSelfTest;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.search.SearchResult;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.sky.SkySettings;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Keyboard;

final class SkySelfTest {
    private static int step;
    private static int index;
    private static int ticks;
    private static float beatMax;
    private static float beatMin;
    private static float timeAt;
    private static long gameAt;
    private static JsonObject before;
    private static final List<SkyStyle> NEW;
    private static final SkyStyle[] SOFT;

    private SkySelfTest() {
    }

    private static SkyModule sky() {
        return FuriahsVisuals.instance.getSky();
    }

    private static SkySettings of(SkyStyle s) {
        return SkySelfTest.sky().of(s);
    }

    private static void shot(Minecraft mc, String name) {
        SelfTest.screenshot(mc, "skies_" + name);
    }

    private static void report(String line) {
        SelfTest.report("Skies: " + line);
    }

    private static String name(SkyStyle s) {
        return s.name().toLowerCase(Locale.ROOT);
    }

    private static String state() {
        float[] s = SkySelfTest.sky().stateForTest();
        return String.format(Locale.ROOT, "visibility %.2f, beat %.2f, fade %.2f%s, brightness %.2f, rain %.2f", Float.valueOf(s[0]), Float.valueOf(s[1]), Float.valueOf(s[2]), s[3] > 0.5f ? " (fading)" : "", Float.valueOf(s[4]), Float.valueOf(s[5]));
    }

    private static String rgb(float r, float g, float b) {
        return String.format(Locale.ROOT, "(%.3f, %.3f, %.3f)", Float.valueOf(r), Float.valueOf(g), Float.valueOf(b));
    }

    private static String top(List<SearchResult> results) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < results.size() && i < 3; ++i) {
            if (b.length() > 0) {
                b.append(", ");
            }
            b.append(results.get((int)i).entry.label);
            if (results.get((int)i).entry.group == null) continue;
            b.append(" [").append(results.get((int)i).entry.group).append(']');
        }
        return results.size() + " results: " + b;
    }

    private static void search(FuriahScreen s, String text) {
        s.searchForTest(text);
        SkySelfTest.report("search '" + text + "': " + SkySelfTest.top(s.searchResultsForTest()) + "; rows " + s.searchRowsForTest().subList(0, Math.min(6, s.searchRowsForTest().size())));
    }

    private static void fadeAll(double seconds) {
        for (SkyStyle s : SkyStyle.values()) {
            SkySelfTest.of((SkyStyle)s).fadeIn.set(seconds);
        }
    }

    private static int withSpeed(double speed) {
        int n = 0;
        for (SkyStyle s : SkyStyle.values()) {
            if (!(Math.abs(SkySelfTest.of((SkyStyle)s).speed.get() - speed) < 1.0E-6)) continue;
            ++n;
        }
        return n;
    }

    private static int modifiedCount() {
        int n = 0;
        for (SkyStyle s : SkyStyle.values()) {
            if (!SkySelfTest.sky().modifiedForTest(s)) continue;
            ++n;
        }
        return n;
    }

    static int step(Minecraft mc) {
        return SkySelfTest.stepInner(mc, SkySelfTest.sky());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static int stepInner(Minecraft mc, SkyModule sky) {
        switch (step++) {
            case 0: {
                GlowSelfTest.resize(mc, 1920, 1080);
                before = FuriahsVisuals.instance.getConfig().snapshot();
                mc.func_147108_a(null);
                mc.field_71474_y.field_74319_N = true;
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                sky.resetToDefaults();
                sky.setEnabled(true);
                sky.setMeasureRepeatForTest(12);
                SkySelfTest.fadeAll(0.0);
                SelfTest.command(mc, "/weather clear");
                SelfTest.command(mc, "/time set 18000");
                SkySelfTest.report("module id " + sky.getId() + ", name " + sky.getName() + ", found by its old id 'sky': " + (FuriahsVisuals.instance.getModules().get("sky") == sky) + ", " + NEW.size() + " new skies of " + SkyStyle.values().length + ", " + sky.getSettings().size() + " settings in all");
                index = 0;
                return 20;
            }
            case 1: {
                sky.style.set((Enum)NEW.get(index));
                SelfTest.aim(mc, 180.0f, -14.0f);
                sky.setMeasuring(true);
                return 34;
            }
            case 2: {
                SkyStyle s = NEW.get(index);
                SkySelfTest.shot(mc, String.format(Locale.ROOT, "%02d_%s", index + 1, SkySelfTest.name(s)));
                SkySelfTest.report(String.format(Locale.ROOT, "%-15s %.3f ms GPU at 1080p High (%s)", s.displayName(), Float.valueOf(sky.getGpuMillis()), Arrays.asList(SOFT).contains(s) ? "soft: half resolution" : "crisp: full resolution"));
                SelfTest.aim(mc, 180.0f, -90.0f);
                return 8;
            }
            case 3: {
                SkySelfTest.shot(mc, String.format(Locale.ROOT, "%02d_%s_up", index + 1, SkySelfTest.name(NEW.get(index))));
                if (++index < NEW.size()) {
                    step = 1;
                }
                return 2;
            }
            case 4: {
                for (SkyStyle s : SOFT) {
                    SkySelfTest.of((SkyStyle)s).quality.set(SkyModule.Quality.ULTRA);
                }
                SelfTest.aim(mc, 180.0f, -14.0f);
                index = 0;
                return 2;
            }
            case 5: {
                sky.style.set(SOFT[index]);
                sky.setMeasuring(true);
                return 34;
            }
            case 6: {
                SkySelfTest.report(String.format(Locale.ROOT, "%-15s %.3f ms GPU at 1080p Ultra (full resolution)", SOFT[index].displayName(), Float.valueOf(sky.getGpuMillis())));
                if (++index < SOFT.length) {
                    step = 5;
                }
                return 2;
            }
            case 7: {
                for (SkyStyle s : SOFT) {
                    SkySelfTest.of((SkyStyle)s).quality.reset();
                }
                SkySelfTest.of((SkyStyle)SkyStyle.CIRCUIT_MAZE).quality.set(SkyModule.Quality.LOW);
                sky.style.set(SkyStyle.CIRCUIT_MAZE);
                sky.setMeasuring(true);
                return 34;
            }
            case 8: {
                SkySelfTest.shot(mc, "circuit_maze_low");
                SkySelfTest.report(String.format(Locale.ROOT, "Circuit Maze    %.3f ms GPU at 1080p Low", Float.valueOf(sky.getGpuMillis())));
                SkySelfTest.of((SkyStyle)SkyStyle.CIRCUIT_MAZE).quality.reset();
                sky.setMeasuring(false);
                return 2;
            }
            case 9: {
                sky.style.set(SkyStyle.CODE_RAIN);
                return 20;
            }
            case 10: {
                SkySelfTest.of((SkyStyle)SkyStyle.PLASMA_VEINS).fadeIn.set(1.5);
                sky.style.set(SkyStyle.PLASMA_VEINS);
                return 15;
            }
            case 11: {
                SkySelfTest.shot(mc, "crossfade_middle");
                SkySelfTest.report("Plasma Veins' Fade-In 1.5 s, 0.75 s after picking it over Code Rain: " + SkySelfTest.state());
                return 25;
            }
            case 12: {
                SkySelfTest.report("2 s after: " + SkySelfTest.state() + ", on the sky: " + sky.shownForTest());
                SkySelfTest.of((SkyStyle)SkyStyle.VIOLET_STORM).fadeIn.set(4.0);
                sky.style.set(SkyStyle.VIOLET_STORM);
                return 40;
            }
            case 13: {
                SkySelfTest.report("Violet Storm's Fade-In 4 s, 2 s after picking it: " + SkySelfTest.state());
                sky.style.set(SkyStyle.CODE_RAIN);
                return 2;
            }
            case 14: {
                SkySelfTest.report("back to Code Rain (Fade-In 0: at once): " + SkySelfTest.state() + ", on the sky: " + sky.shownForTest());
                SkySelfTest.of((SkyStyle)SkyStyle.PLASMA_VEINS).fadeIn.set(0.0);
                SkySelfTest.of((SkyStyle)SkyStyle.VIOLET_STORM).fadeIn.set(0.0);
                return 2;
            }
            case 15: {
                sky.style.set(SkyStyle.KALEIDOSCOPE);
                SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).show.set(SkyModule.Show.NIGHT);
                SelfTest.command(mc, "/time set 6000");
                SelfTest.aim(mc, 180.0f, -14.0f);
                return 30;
            }
            case 16: {
                SkySelfTest.shot(mc, "night_only_noon");
                SkySelfTest.report("Kaleidoscope, Night Only, noon: " + SkySelfTest.state());
                SelfTest.command(mc, "/time set 12500");
                return 30;
            }
            case 17: {
                SkySelfTest.shot(mc, "night_only_dusk");
                SkySelfTest.report("dusk (12500): " + SkySelfTest.state());
                SelfTest.command(mc, "/time set 18000");
                return 30;
            }
            case 18: {
                SkySelfTest.shot(mc, "night_only_night");
                SkySelfTest.report("night: " + SkySelfTest.state());
                sky.style.set(SkyStyle.CIRCUIT_MAZE);
                SkySelfTest.report("Circuit Maze keeps its own: Show " + SkySelfTest.of((SkyStyle)SkyStyle.CIRCUIT_MAZE).show.get().displayName() + ", Day Brightness " + SkySelfTest.of((SkyStyle)SkyStyle.CIRCUIT_MAZE).dayBrightness.get());
                SkySelfTest.of((SkyStyle)SkyStyle.CIRCUIT_MAZE).dayBrightness.set(0.4);
                SelfTest.command(mc, "/time set 6000");
                return 30;
            }
            case 19: {
                SkySelfTest.shot(mc, "day_brightness_40_noon");
                SkySelfTest.report("Circuit Maze, Day Brightness 0.4, noon: " + SkySelfTest.state());
                sky.style.set(SkyStyle.KALEIDOSCOPE);
                SkySelfTest.report("on Kaleidoscope at noon: " + SkySelfTest.state() + " (its own Show: " + SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).show.get().displayName() + ", Day Brightness " + SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).dayBrightness.get() + ")");
                sky.style.set(SkyStyle.CIRCUIT_MAZE);
                SelfTest.command(mc, "/time set 18000");
                return 30;
            }
            case 20: {
                SkySelfTest.report("Circuit Maze, Day Brightness 0.4, night: " + SkySelfTest.state());
                SkySelfTest.of((SkyStyle)SkyStyle.CIRCUIT_MAZE).dayBrightness.reset();
                SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).show.reset();
                sky.style.set(SkyStyle.KALEIDOSCOPE);
                return 2;
            }
            case 21: {
                sky.style.set(SkyStyle.VIOLET_STORM);
                SelfTest.command(mc, "/weather rain");
                return 130;
            }
            case 22: {
                SkySelfTest.shot(mc, "rain_dimmed");
                SkySelfTest.report("Violet Storm in the rain, Dim During Rain on: " + SkySelfTest.state());
                SkySelfTest.of((SkyStyle)SkyStyle.VIOLET_STORM).weather.set(false);
                return 10;
            }
            case 23: {
                SkySelfTest.shot(mc, "rain_not_dimmed");
                SkySelfTest.report("Dim During Rain off: " + SkySelfTest.state() + "; Code Rain's own is still on: " + SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).weather.get());
                SkySelfTest.of((SkyStyle)SkyStyle.VIOLET_STORM).weather.reset();
                SelfTest.command(mc, "/weather clear");
                return 110;
            }
            case 24: {
                sky.style.set(SkyStyle.SKY_BEAMS);
                SelfTest.command(mc, "/time set 6000");
                SelfTest.aim(mc, 180.0f, 0.0f);
                return 30;
            }
            case 25: {
                float[] f = sky.fogForTest();
                int hz = sky.horizonForTest();
                float k = SkySelfTest.of((SkyStyle)SkyStyle.SKY_BEAMS).fogBlend.getFloat();
                float br = sky.stateForTest()[4];
                float er = f[0] + ((float)ColorUtil.red(hz) / 255.0f * br - f[0]) * k;
                float eg = f[1] + ((float)ColorUtil.green(hz) / 255.0f * br - f[1]) * k;
                float eb = f[2] + ((float)ColorUtil.blue(hz) / 255.0f * br - f[2]) * k;
                SkySelfTest.shot(mc, "fog_matched");
                SkySelfTest.report("Match Fog on: fog in " + SkySelfTest.rgb(f[0], f[1], f[2]) + ", out " + SkySelfTest.rgb(f[3], f[4], f[5]) + ", expected " + SkySelfTest.rgb(er, eg, eb) + String.format(Locale.ROOT, " (horizon #%06X)", hz & 0xFFFFFF));
                SkySelfTest.of((SkyStyle)SkyStyle.SKY_BEAMS).matchFog.set(false);
                return 10;
            }
            case 26: {
                float[] f = sky.fogForTest();
                SkySelfTest.shot(mc, "fog_not_matched");
                SkySelfTest.report("Match Fog off (Sky Beams only): fog in " + SkySelfTest.rgb(f[0], f[1], f[2]) + ", out " + SkySelfTest.rgb(f[3], f[4], f[5]));
                SkySelfTest.of((SkyStyle)SkyStyle.SKY_BEAMS).matchFog.reset();
                AmbienceModule a = FuriahsVisuals.instance.getAmbience();
                a.setEnabled(true);
                a.atmosphere.set(true);
                return 60;
            }
            case 27: {
                AmbienceModule a = FuriahsVisuals.instance.getAmbience();
                float[] f = sky.fogForTest();
                SkySelfTest.shot(mc, "fog_ambience_wins");
                SkySelfTest.report("Ambience Atmosphere on (tints fog: " + a.tintsFog() + "): the sky's fog in " + SkySelfTest.rgb(f[0], f[1], f[2]) + ", out " + SkySelfTest.rgb(f[3], f[4], f[5]) + " (the sky leaves it to Ambience)");
                a.atmosphere.set(false);
                a.setEnabled(false);
                return 10;
            }
            case 28: {
                SkySelfTest.of((SkyStyle)SkyStyle.SKY_BEAMS).clouds.set(SkyModule.Clouds.TINTED);
                SelfTest.aim(mc, 180.0f, -32.0f);
                return 30;
            }
            case 29: {
                Vec3 c = sky.tintClouds(new Vec3(1.0, 1.0, 1.0));
                SkySelfTest.shot(mc, "clouds_tinted");
                SkySelfTest.report("Clouds Tinted: white clouds become " + SkySelfTest.rgb((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c));
                SkySelfTest.of((SkyStyle)SkyStyle.SKY_BEAMS).clouds.set(SkyModule.Clouds.VANILLA);
                return 20;
            }
            case 30: {
                SkySelfTest.shot(mc, "clouds_vanilla");
                SkySelfTest.of((SkyStyle)SkyStyle.SKY_BEAMS).clouds.set(SkyModule.Clouds.HIDDEN);
                return 20;
            }
            case 31: {
                SkySelfTest.shot(mc, "clouds_hidden");
                SkySelfTest.of((SkyStyle)SkyStyle.SKY_BEAMS).clouds.reset();
                return 2;
            }
            case 32: {
                sky.style.set(SkyStyle.VIOLET_STORM);
                SelfTest.command(mc, "/time set 18000");
                SelfTest.aim(mc, 180.0f, -14.0f);
                SkySelfTest.of((SkyStyle)SkyStyle.VIOLET_STORM).reactMusic.set(true);
                sky.musicForTest(0.1f);
                return 30;
            }
            case 33: {
                beatMax = 0.0f;
                beatMin = 1.0f;
                ticks = 0;
                timeAt = sky.stateForTest()[6];
                gameAt = GameClock.nanos();
                return 1;
            }
            case 34: {
                sky.musicForTest(ticks % 10 < 2 ? 0.95f : 0.1f);
                float b = sky.stateForTest()[1];
                beatMax = Math.max(beatMax, b);
                if (ticks > 20) {
                    beatMin = Math.min(beatMin, b);
                }
                if (ticks == 41) {
                    SkySelfTest.shot(mc, "music_on_the_beat");
                }
                if (++ticks < 80) {
                    --step;
                }
                return 1;
            }
            case 35: {
                float seconds = (float)(GameClock.nanos() - gameAt) / 1.0E9f;
                float rate = (sky.stateForTest()[6] - timeAt) / seconds;
                SkySelfTest.report(String.format(Locale.ROOT, "React to Music, a kick every 0.5 s: pulse up to %.2f, down to %.2f between kicks; the sky ran at %.2fx its speed (Animation Speed %.1f)", Float.valueOf(beatMax), Float.valueOf(beatMin), Float.valueOf(rate), SkySelfTest.of((SkyStyle)SkyStyle.VIOLET_STORM).speed.get()));
                sky.musicForTest(-1.0f);
                SkySelfTest.report("with the WaterMark off, React to Music is unavailable: \"" + SkySelfTest.of((SkyStyle)SkyStyle.VIOLET_STORM).reactMusic.unavailableReason() + "\"; Code Rain's own React to Music: " + SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).reactMusic.get());
                SkySelfTest.of((SkyStyle)SkyStyle.VIOLET_STORM).reactMusic.reset();
                return 2;
            }
            case 36: {
                sky.resetToDefaults();
                sky.setEnabled(true);
                SkySelfTest.report("all skies at their defaults: " + SkySelfTest.modifiedCount() + " modified");
                SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).speed.set(2.0);
                SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).colorSource.set(SkyModule.ColorSource.CUSTOM);
                SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).brightness.set(1.3);
                SkySettings plasma = SkySelfTest.of(SkyStyle.PLASMA_VEINS);
                SkySelfTest.report("Code Rain's Animation Speed 2.0, Colors Custom, Brightness 1.3; Plasma Veins still has " + plasma.speed.get() + ", " + plasma.colorSource.get().displayName() + ", " + plasma.brightness.get() + "; skies at speed 2.0: " + SkySelfTest.withSpeed(2.0) + "; modified: Code Rain " + sky.modifiedForTest(SkyStyle.CODE_RAIN) + ", Plasma Veins " + sky.modifiedForTest(SkyStyle.PLASMA_VEINS) + " (" + SkySelfTest.modifiedCount() + " in all)");
                SkySelfTest.of((SkyStyle)SkyStyle.MOLTEN_MARBLE).overworld.set(false);
                sky.style.set(SkyStyle.MOLTEN_MARBLE);
                return 5;
            }
            case 37: {
                SkySelfTest.report("Molten Marble with Overworld off, in the Overworld: \"" + sky.statusForTest() + "\"");
                sky.style.set(SkyStyle.CODE_RAIN);
                return 5;
            }
            case 38: {
                SkySelfTest.report("back on Code Rain (its Overworld on): " + (sky.statusForTest() == null ? "drawn" : "\"" + sky.statusForTest() + "\""));
                SkySelfTest.of((SkyStyle)SkyStyle.MOLTEN_MARBLE).overworld.reset();
                SkySelfTest.of((SkyStyle)SkyStyle.PLASMA_VEINS).fadeIn.set(0.0);
                SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).fadeIn.set(0.0);
                sky.copyForTest(SkyStyle.CODE_RAIN, SkyStyle.PLASMA_VEINS);
                SkySelfTest.report("Copy from Code Rain into Plasma Veins: speed " + SkySelfTest.of((SkyStyle)SkyStyle.PLASMA_VEINS).speed.get() + ", colors " + SkySelfTest.of((SkyStyle)SkyStyle.PLASMA_VEINS).colorSource.get().displayName() + ", brightness " + SkySelfTest.of((SkyStyle)SkyStyle.PLASMA_VEINS).brightness.get() + "; skies at speed 2.0: " + SkySelfTest.withSpeed(2.0));
                sky.applyToAllForTest(SkyStyle.CODE_RAIN);
                SkySelfTest.report("Apply Code Rain to all skies: skies at speed 2.0: " + SkySelfTest.withSpeed(2.0) + " of " + SkyStyle.values().length + ", modified " + SkySelfTest.modifiedCount());
                return 2;
            }
            case 39: {
                SliderSetting columns = (SliderSetting)SkySelfTest.findSetting(sky, "rain.columns");
                columns.set(1.8);
                sky.resetSkyForTest(SkyStyle.CODE_RAIN);
                SkySelfTest.report("Reset Code Rain: speed " + SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).speed.get() + ", Column Density " + columns.get() + ", modified " + sky.modifiedForTest(SkyStyle.CODE_RAIN) + "; Plasma Veins keeps speed " + SkySelfTest.of((SkyStyle)SkyStyle.PLASMA_VEINS).speed.get() + "; skies at speed 2.0: " + SkySelfTest.withSpeed(2.0));
                return 2;
            }
            case 40: {
                SkySelfTest.of((SkyStyle)SkyStyle.AURORA_NIGHT).speed.set(0.35);
                SkySelfTest.of((SkyStyle)SkyStyle.NEON_LOTUS).show.set(SkyModule.Show.NIGHT);
                JsonObject preset = FuriahsVisuals.instance.getConfig().snapshot();
                sky.resetToDefaults();
                int cleared = SkySelfTest.modifiedCount();
                FuriahsVisuals.instance.getConfig().apply(preset);
                SkySelfTest.report("a whole-mod preset with every sky's settings: after Reset to defaults " + cleared + " skies modified; loaded back: " + SkySelfTest.modifiedCount() + " modified, Aurora Night speed " + SkySelfTest.of((SkyStyle)SkyStyle.AURORA_NIGHT).speed.get() + ", Neon Lotus Show " + SkySelfTest.of((SkyStyle)SkyStyle.NEON_LOTUS).show.get().displayName() + ", Plasma Veins speed " + SkySelfTest.of((SkyStyle)SkyStyle.PLASMA_VEINS).speed.get() + ", " + SkySelfTest.withSpeed(2.0) + " skies at 2.0");
                sky.resetToDefaults();
                sky.setEnabled(true);
                SkySelfTest.fadeAll(0.0);
                return 2;
            }
            case 41: {
                JsonObject old = new JsonParser().parse("{\"modules\": {\"dynamic_skies\": {\"enabled\": true, \"style\": \"CODE_RAIN\", \"speed\": 1.4, \"smooth\": false, \"brightness\": 0.8, \"stars\": false, \"quality\": \"MEDIUM\", \"whenPerSky\": {\"KALEIDOSCOPE\": \"NIGHT:0.40\"}}}}").getAsJsonObject();
                FuriahsVisuals.instance.getConfig().apply(old);
                SkySelfTest.report("an old preset (shared speed 1.4, Smooth Switching off, brightness 0.8, stars off, Medium; Kaleidoscope Night Only 0.4): skies at speed 1.4: " + SkySelfTest.withSpeed(1.4) + ", Code Rain fade-in " + SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).fadeIn.get() + ", Liquid Vortex brightness " + SkySelfTest.of((SkyStyle)SkyStyle.LIQUID_VORTEX).brightness.get() + ", stars " + SkySelfTest.of((SkyStyle)SkyStyle.LIQUID_VORTEX).stars.get() + ", quality " + SkySelfTest.of((SkyStyle)SkyStyle.LIQUID_VORTEX).quality.get().displayName() + "; Kaleidoscope " + SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).show.get().displayName() + " " + SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).dayBrightness.get() + ", Code Rain " + SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).show.get().displayName());
                sky.resetToDefaults();
                sky.setEnabled(true);
                SkySelfTest.fadeAll(0.0);
                return 2;
            }
            case 42: {
                mc.field_71474_y.field_74319_N = false;
                MenuMemory.forget();
                for (SkyStyle s : SkyStyle.values()) {
                    SkySelfTest.of((SkyStyle)s).fadeIn.reset();
                }
                SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).speed.set(1.6);
                SkySelfTest.of((SkyStyle)SkyStyle.AURORA_NIGHT).brightness.set(1.2);
                sky.style.set(SkyStyle.KALEIDOSCOPE);
                SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).contrast.set(1.2);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 43: {
                SelfTest.screen(mc).selectModuleForTest("dynamic_skies");
                return 30;
            }
            case 44: {
                SkySelfTest.shot(mc, "gui_1_page");
                SkySelfTest.report("sky cards drew their live views: " + sky.cardViewsForTest() + "; modified dots on " + SkySelfTest.modifiedCount() + " skies");
                SelfTest.screen(mc).scrollForTest(420.0f);
                return 30;
            }
            case 45: {
                SkySelfTest.shot(mc, "gui_2_classic_skies");
                SelfTest.screen(mc).revealSettingForTest("skyTools");
                return 30;
            }
            case 46: {
                SkySelfTest.shot(mc, "gui_3_this_sky_buttons");
                sky.toolsForTest(true, false);
                return 25;
            }
            case 47: {
                SkySelfTest.shot(mc, "gui_4_copy_from_list");
                sky.toolsForTest(false, true);
                return 15;
            }
            case 48: {
                SkySelfTest.shot(mc, "gui_5_apply_to_all_confirm");
                sky.toolsForTest(false, false);
                SelfTest.screen(mc).scrollForTest(1100.0f);
                return 30;
            }
            case 49: {
                SkySelfTest.shot(mc, "gui_6_kaleidoscope_settings");
                SelfTest.screen(mc).scrollForTest(1700.0f);
                return 30;
            }
            case 50: {
                SkySelfTest.shot(mc, "gui_7_kaleidoscope_settings_2");
                SkySelfTest.search(SelfTest.screen(mc), "react to music");
                return 20;
            }
            case 51: {
                FuriahScreen s = SelfTest.screen(mc);
                SkySelfTest.shot(mc, "gui_8_react_to_music_unavailable");
                SkySelfTest.search(s, "animated sky");
                SkySelfTest.search(s, "skybox");
                SkySelfTest.search(s, "petals");
                SkySelfTest.search(s, "dim during rain");
                SkySelfTest.search(s, "weather");
                SkySelfTest.search(s, "circuit");
                SkySelfTest.search(s, "night only");
                SkySelfTest.search(s, "code rain speed");
                SkySelfTest.search(s, "fade-in");
                s.searchForTest("animation speed");
                return 20;
            }
            case 52: {
                FuriahScreen s = SelfTest.screen(mc);
                List<String> rows = s.searchRowsForTest();
                int skiesListed = 0;
                for (String r : rows) {
                    if (!r.startsWith("@")) continue;
                    ++skiesListed;
                }
                SkySelfTest.report("search 'animation speed' on the page: " + s.searchResultsForTest().size() + " results, " + skiesListed + " skies under Other skies; rows " + rows.subList(0, Math.min(8, rows.size())));
                SkySelfTest.shot(mc, "gui_9_search_other_skies");
                boolean pressed = s.pressResultForTest(SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).speed, 0.75f);
                SkySelfTest.report("pressed Code Rain's Animation Speed under Other skies (" + pressed + "): Code Rain " + SkySelfTest.of((SkyStyle)SkyStyle.CODE_RAIN).speed.get() + ", the selected sky still " + ((SkyStyle)sky.style.get()).displayName() + " at " + SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).speed.get());
                s.searchForTest("petals");
                return 20;
            }
            case 53: {
                FuriahScreen s = SelfTest.screen(mc);
                SkySelfTest.shot(mc, "gui_10_search_petals");
                s.searchForTest("");
                s.selectModuleForTest("target_aura");
                return 20;
            }
            case 54: {
                SelfTest.screen(mc).searchForTest("animated sky");
                return 15;
            }
            case 55: {
                FuriahScreen s = SelfTest.screen(mc);
                SkySelfTest.report("from Target Aura's page, 'animated sky': " + s.searchOtherCountForTest() + " in other sections, rows " + s.searchRowsForTest());
                SkySelfTest.shot(mc, "gui_11_search_from_another_page");
                s.searchForTest("code rain speed");
                return 15;
            }
            case 56: {
                FuriahScreen s = SelfTest.screen(mc);
                SkySelfTest.report("from Target Aura's page, 'code rain speed': " + s.searchOtherCountForTest() + " in other sections, rows " + s.searchRowsForTest());
                s.searchForTest("animation speed");
                return 15;
            }
            case 57: {
                FuriahScreen s = SelfTest.screen(mc);
                SkySelfTest.report("from Target Aura's page, 'animation speed' (only the selected sky's, the others need their name): " + s.searchOtherCountForTest() + " in other sections, rows " + s.searchRowsForTest());
                s.searchForTest("");
                OptiFineCompat.shadersForTest(true);
                sky.style.set(SkyStyle.CODE_RAIN);
                s.selectModuleForTest("dynamic_skies");
                s.scrollToTopForTest();
                return 30;
            }
            case 58: {
                SkySelfTest.shot(mc, "gui_12_shader_pack_notice");
                SkySelfTest.report("shader pack on, Code Rain: notice \"" + (sky.getNotice() == null ? "none" : sky.getNotice().text) + "\"");
                SelfTest.screen(mc).scrollForTest(300.0f);
                return 30;
            }
            case 59: {
                SkySelfTest.shot(mc, "gui_13_shader_pack_cards");
                mc.func_147108_a(null);
                mc.field_71474_y.field_74319_N = true;
                return 20;
            }
            case 60: {
                SkySelfTest.report("shader pack on, Code Rain in the world: \"" + sky.statusForTest() + "\"");
                SkySelfTest.of((SkyStyle)SkyStyle.MOLTEN_MARBLE).offWithShaders.set(false);
                sky.style.set(SkyStyle.MOLTEN_MARBLE);
                return 20;
            }
            case 61: {
                SkySelfTest.report("shader pack on, Molten Marble's Off With Shader Packs off (a classic sky): " + (sky.statusForTest() == null ? "drawn" : "\"" + sky.statusForTest() + "\""));
                SkySelfTest.shot(mc, "shader_pack_classic_sky");
                OptiFineCompat.shadersForTest(null);
                SkySelfTest.of((SkyStyle)SkyStyle.MOLTEN_MARBLE).offWithShaders.reset();
                return 2;
            }
            case 62: {
                File file = new File(mc.field_71412_D, "config/furiahsvisuals-renametest.json");
                File backup = new File(file.getParentFile(), file.getName() + ".before-rename");
                try {
                    String old = "{\"version\": 2, \"general\": {}, \"modules\": {\"sky\": {\"enabled\": true, \"style\": \"AURORA_NIGHT\", \"speed\": 1.7, \"weather\": false, \"clouds\": \"HIDDEN\"}}}";
                    Files.write(file.toPath(), old.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
                    new ConfigManager(file, FuriahsVisuals.instance.getModules()).load();
                    String written = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
                    SkySelfTest.report("a config from before the rename (section 'sky'): style " + ((SkyStyle)sky.style.get()).displayName() + ", speed " + SkySelfTest.of((SkyStyle)SkyStyle.AURORA_NIGHT).speed.get() + ", Dim During Rain " + SkySelfTest.of((SkyStyle)SkyStyle.AURORA_NIGHT).weather.get() + ", clouds " + SkySelfTest.of((SkyStyle)SkyStyle.AURORA_NIGHT).clouds.get().displayName() + " (and every other sky: " + SkySelfTest.withSpeed(1.7) + " at speed 1.7); saved again as 'dynamic_skies': " + written.contains("\"dynamic_skies\"") + ", 'sky' gone: " + !written.contains("\"sky\":") + ", old file kept: " + backup.isFile());
                }
                catch (Exception e) {
                    SkySelfTest.report("config rename test failed: " + e);
                }
                finally {
                    if (!file.delete() || !backup.delete()) {
                        SkySelfTest.report("(test files not deleted)");
                    }
                }
                return 2;
            }
            case 63: {
                sky.resetToDefaults();
                File file = new File(mc.field_71412_D, "config/furiahsvisuals-persky.json");
                File backup = new File(file.getParentFile(), file.getName() + ".before-reshape");
                try {
                    String old = "{\"version\": 2, \"general\": {}, \"modules\": {\"dynamic_skies\": {\"enabled\": true, \"style\": \"CIRCUIT_MAZE\", \"speed\": 1.3, \"scale\": 1.2, \"rotation\": 1.5, \"smooth\": true, \"colorSource\": \"CUSTOM\", \"color\": {\"mode\": \"STATIC\", \"a\": \"#FF20C0FF\"}, \"contrast\": 1.1, \"matchFog\": false, \"reactMusic\": true, \"musicAmount\": 0.8, \"sunMoon\": \"VANILLA\", \"stars\": true, \"starDensity\": 0.9, \"nether\": true, \"blend\": \"OVERLAY\", \"opacity\": 0.7, \"quality\": \"ULTRA\", \"offWithShaders\": false, \"show\": \"ALWAYS\", \"dayBrightness\": 0.6, \"whenPerSky\": {\"CIRCUIT_MAZE\": \"ALWAYS:0.60\", \"KALEIDOSCOPE\": \"NIGHT:0.40\"}, \"circuit.density\": 1.5, \"hoverPreview\": false}}}";
                    Files.write(file.toPath(), old.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
                    new ConfigManager(file, FuriahsVisuals.instance.getModules()).load();
                    String written = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
                    JsonObject section = new JsonParser().parse(written).getAsJsonObject().getAsJsonObject("modules").getAsJsonObject("dynamic_skies");
                    SkySettings any = SkySelfTest.of(SkyStyle.LIQUID_VORTEX);
                    SkySelfTest.report("a 1.12 config (shared settings): every sky has speed 1.3: " + SkySelfTest.withSpeed(1.3) + " of " + SkyStyle.values().length + "; Liquid Vortex: scale " + any.scale.get() + ", rotation " + any.rotation.get() + ", fade-in " + any.fadeIn.get() + ", colors " + any.colorSource.get().displayName() + " " + String.format("#%08X", any.color.getColor(0.0f)) + ", contrast " + any.contrast.get() + ", Match Fog " + any.matchFog.get() + ", React to Music " + any.reactMusic.get() + " " + any.musicAmount.get() + ", Sun & Moon " + any.sunMoon.get().displayName() + ", star density " + any.starDensity.get() + ", Nether " + any.nether.get() + ", Blend " + any.blend.get().displayName() + " " + any.opacity.get() + ", Quality " + any.quality.get().displayName() + ", Off With Shader Packs " + any.offWithShaders.get() + ", Show " + any.show.get().displayName() + " " + any.dayBrightness.get() + "; Circuit Maze: Show " + SkySelfTest.of((SkyStyle)SkyStyle.CIRCUIT_MAZE).show.get().displayName() + " " + SkySelfTest.of((SkyStyle)SkyStyle.CIRCUIT_MAZE).dayBrightness.get() + ", its Trace Density " + ((SliderSetting)SkySelfTest.findSetting(sky, "circuit.density")).get() + "; Kaleidoscope: " + SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).show.get().displayName() + " " + SkySelfTest.of((SkyStyle)SkyStyle.KALEIDOSCOPE).dayBrightness.get() + "; Preview On Hover " + sky.hoverPreview.get() + "; saved with every sky's own ('circuit_maze.speed'): " + section.has("circuit_maze.speed") + ", the shared 'speed' and 'smooth' gone: " + (!section.has("speed") && !section.has("smooth")) + ", 'whenPerSky' gone: " + !section.has("whenPerSky") + ", old file kept: " + backup.isFile());
                }
                catch (Exception e) {
                    SkySelfTest.report("1.12 config test failed: " + e);
                }
                finally {
                    if (!file.delete() || !backup.delete()) {
                        SkySelfTest.report("(test files not deleted)");
                    }
                }
                return 2;
            }
            case 64: {
                HashMap<String, Integer> saved = new HashMap<String, Integer>();
                saved.put("key_Toggle Animated Sky", 37);
                int k1 = Keybinds.carryOverForTest(sky, saved);
                saved.put("key_" + Keybinds.toggleNameForTest(sky), 0);
                int k2 = Keybinds.carryOverForTest(sky, saved);
                SkySelfTest.report("key binding '" + Keybinds.toggleNameForTest(sky) + "': the old 'Toggle Animated Sky' on K carries over as " + Keyboard.getKeyName((int)k1) + "; once the new name is saved (unbound), it stays " + Keyboard.getKeyName((int)k2));
                FuriahsVisuals.instance.getConfig().apply(before);
                sky.setMeasuring(false);
                sky.setMeasureRepeatForTest(1);
                mc.field_71474_y.field_74319_N = false;
                return 5;
            }
        }
        return -1;
    }

    private static Setting findSetting(SkyModule sky, String id) {
        for (Setting s : sky.getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        throw new IllegalArgumentException(id);
    }

    static {
        NEW = new ArrayList<SkyStyle>();
        SOFT = new SkyStyle[]{SkyStyle.PLASMA_VEINS, SkyStyle.VIOLET_STORM, SkyStyle.SKY_BEAMS, SkyStyle.AMETHYST_CELLS};
        for (SkyStyle s : SkyStyle.values()) {
            if (!s.isDynamic()) continue;
            NEW.add(s);
        }
    }
}


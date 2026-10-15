/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.client.renderer.EntityRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.BlockPos
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.FMLCommonHandler
 *  net.minecraftforge.fml.common.eventhandler.EventBus
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$ClientTickEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$Phase
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.fx.look.LightBoost;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuNav;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonObject;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

final class WorldViewSelfTest {
    private static int step;
    private static float gammaBefore;
    private static Density.Mode viewBefore;
    private static JsonObject skyBefore;
    private static JsonObject ambienceBefore;
    private static boolean skyWasOn;
    private static boolean ambienceWasOn;
    private static final RainSounds SOUNDS;
    private static final SkyStyle NIGHT_SKY;
    private static final String[] WORDS;

    private WorldViewSelfTest() {
    }

    private static MiscModule misc() {
        return (MiscModule)FuriahsVisuals.instance.getModules().get("misc");
    }

    private static SkyModule sky() {
        return FuriahsVisuals.instance.getSky();
    }

    private static AmbienceModule ambience() {
        return FuriahsVisuals.instance.getAmbience();
    }

    private static String f(float v) {
        return String.format(Locale.ROOT, "%.2f", Float.valueOf(v));
    }

    private static String hex(int c) {
        return String.format(Locale.ROOT, "#%06X", c & 0xFFFFFF);
    }

    private static JsonObject save(Module m) {
        JsonObject o = new JsonObject();
        for (Setting s : m.getSettings()) {
            if (!s.isSaved()) continue;
            o.add(s.getId(), s.toJson());
        }
        return o;
    }

    private static void restore(Module m, JsonObject o) {
        for (Setting s : m.getSettings()) {
            if (!o.has(s.getId())) continue;
            s.fromJson(o.get(s.getId()));
        }
    }

    private static Setting setting(Module m, String id) {
        for (Setting s : m.getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        throw new IllegalStateException("no setting " + id + " in " + m.getId());
    }

    private static String savedGamma(Minecraft mc) {
        try {
            for (String line : Files.readAllLines(new File(mc.field_71412_D, "options.txt").toPath(), StandardCharsets.UTF_8)) {
                if (!line.startsWith("gamma:")) continue;
                return line.substring(6);
            }
        }
        catch (Exception e) {
            return "unreadable (" + e + ")";
        }
        return "missing";
    }

    static int step(Minecraft mc) {
        MiscModule m = WorldViewSelfTest.misc();
        WorldClient w = mc.field_71441_e;
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                m.setEnabled(true);
                m.worldViewOffForTest();
                boolean[] hooks = m.worldHooksForTest();
                SelfTest.report("worldview: hooks: Fullbright " + hooks[0] + ", Time Changer " + hooks[1] + ", Weather Changer " + hooks[2] + ", snow " + hooks[3] + " (expected true each)");
                gammaBefore = mc.field_71474_y.field_74333_Y;
                SelfTest.command(mc, "/time set 18000");
                SelfTest.command(mc, "/weather clear");
                mc.field_71439_g.field_70125_A = 10.0f;
                return 40;
            }
            case 1: {
                SelfTest.screenshot(mc, "worldview_01_midnight");
                SelfTest.report("worldview: midnight, vanilla: the lightmap's darkest color " + WorldViewSelfTest.hex(m.lightmapForTest(0)) + ", full sky " + WorldViewSelfTest.hex(m.lightmapForTest(240)) + "; Brightness " + WorldViewSelfTest.f(mc.field_71474_y.field_74333_Y));
                m.fullbrightForTest(true, 100);
                return 20;
            }
            case 2: {
                float[] s = m.fullbrightStateForTest();
                SelfTest.screenshot(mc, "worldview_02_fullbright");
                SelfTest.report("worldview: Fullbright 100%: the darkest color " + WorldViewSelfTest.hex(m.lightmapForTest(0)) + " (expected #FFFFFF), fade " + WorldViewSelfTest.f(s[0]) + ", Brightness " + WorldViewSelfTest.f(mc.field_71474_y.field_74333_Y) + " (expected " + WorldViewSelfTest.f(gammaBefore) + ", unchanged); the mod's own light " + WorldViewSelfTest.f(LightBoost.lift(0.12f)) + " for the darkest (expected 1.00)");
                mc.field_71474_y.func_74303_b();
                SelfTest.report("worldview: options.txt written while Fullbright is on: gamma " + WorldViewSelfTest.savedGamma(mc) + " (expected " + gammaBefore + ")");
                m.fullbrightForTest(true, 50);
                return 10;
            }
            case 3: {
                SelfTest.screenshot(mc, "worldview_03_fullbright_50");
                SelfTest.report("worldview: Fullbright 50%: the darkest color " + WorldViewSelfTest.hex(m.lightmapForTest(0)) + " (expected between the two)");
                return 5;
            }
            case 4: {
                m.fullbrightForTest(false, 100);
                return 2;
            }
            case 5: {
                float[] s = m.fullbrightStateForTest();
                SelfTest.report("worldview: Fullbright turned off, 0.1 s later: fade " + WorldViewSelfTest.f(s[0]) + " (expected between 0 and 1: a quarter-second fade)");
                return 10;
            }
            case 6: {
                float[] s = m.fullbrightStateForTest();
                SelfTest.report("worldview: 0.6 s later: fade " + WorldViewSelfTest.f(s[0]) + ", the darkest color " + WorldViewSelfTest.hex(m.lightmapForTest(0)) + " (expected 0, vanilla's again)");
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                wm.setEnabled(true);
                wm.clearNoticesForTest();
                boolean on = m.fullbrightKey();
                SelfTest.report("worldview: the toggle key: Fullbright " + (on ? "on" : "off") + ", the island says \"" + wm.lastQueuedNoticeForTest() + "\" (expected on, \"Fullbright on\")");
                return 20;
            }
            case 7: {
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                wm.clearNoticesForTest();
                boolean on = m.fullbrightKey();
                SelfTest.report("worldview: the toggle key again: Fullbright " + (on ? "on" : "off") + ", the island says \"" + wm.lastQueuedNoticeForTest() + "\" (expected off, \"Fullbright off\")");
                wm.clearNoticesForTest();
                wm.setEnabled(false);
                m.fullbrightAroundForTest(true);
                m.fullbrightForTest(true, 100);
                return 20;
            }
            case 8: {
                float[] s = m.fullbrightStateForTest();
                SelfTest.report("worldview: raised around the rebuild: the darkest color " + WorldViewSelfTest.hex(m.lightmapForTest(0)) + " (expected #FFFFFF), " + (int)s[4] + " of " + (int)s[3] + " rebuilds raised around; Brightness " + WorldViewSelfTest.f(mc.field_71474_y.field_74333_Y) + " (expected " + WorldViewSelfTest.f(gammaBefore) + ": put back after each)");
                mc.field_71474_y.func_74303_b();
                SelfTest.report("worldview: options.txt written meanwhile: gamma " + WorldViewSelfTest.savedGamma(mc) + " (expected " + gammaBefore + ")");
                m.fullbrightAroundForTest(false);
                m.fullbrightForTest(false, 100);
                m.timeForTest(true, 720, true);
                return 10;
            }
            case 9: {
                SelfTest.report("worldview: Time Changer to Noon, 0.5 s in: shown " + m.timeShownForTest() + " ticks (expected between 18000 and 6000: gliding)");
                return 20;
            }
            case 10: {
                float angle = w.func_72826_c(0.0f);
                SelfTest.screenshot(mc, "worldview_04_noon_at_midnight");
                SelfTest.report("worldview: Noon at midnight: the sun's angle " + WorldViewSelfTest.f(angle) + " (expected 0.00 or 1.00), the real time " + w.func_72820_D() % 24000L + " (expected 18000: untouched), the full sky's light " + WorldViewSelfTest.hex(m.lightmapForTest(240)) + " (expected daylight)");
                m.timeForTest(true, 0, true);
                return 30;
            }
            case 11: {
                float angle = w.func_72826_c(0.0f);
                SelfTest.report("worldview: Midnight: the angle " + WorldViewSelfTest.f(angle) + " (expected 0.50); preset lit: " + m.currentTimePresetForTest() + " (expected 3, Midnight)");
                m.applyTimePresetForTest(0);
                return 30;
            }
            case 12: {
                float angle = w.func_72826_c(0.0f);
                SelfTest.screenshot(mc, "worldview_05_sunrise");
                SelfTest.report("worldview: Sunrise (06:00): the angle " + WorldViewSelfTest.f(angle) + " (expected about 0.78: the sun on the horizon); preset lit " + m.currentTimePresetForTest() + " (expected 0)");
                m.timeForTest(false, 0, true);
                return 30;
            }
            case 13: {
                SelfTest.report("worldview: Time Changer off, 1.5 s later: shown " + m.timeShownForTest() + " (expected NaN: the real time again), the angle " + WorldViewSelfTest.f(w.func_72826_c(0.0f)) + " (expected 0.50, midnight)");
                SelfTest.command(mc, "/time set 6000");
                SkyModule sky = WorldViewSelfTest.sky();
                AmbienceModule amb = WorldViewSelfTest.ambience();
                skyWasOn = sky.isEnabled();
                ambienceWasOn = amb.isEnabled();
                skyBefore = WorldViewSelfTest.save(sky);
                ambienceBefore = WorldViewSelfTest.save(amb);
                sky.setEnabled(true);
                sky.style.set(NIGHT_SKY);
                sky.of((SkyStyle)WorldViewSelfTest.NIGHT_SKY).show.set(SkyModule.Show.NIGHT);
                amb.setEnabled(true);
                for (AmbientStyle t : AmbientStyle.values()) {
                    ((BooleanSetting)WorldViewSelfTest.setting(amb, t.key() + ".on")).set(t == AmbientStyle.FIREFLIES);
                }
                m.timeForTest(true, 0, false);
                return 100;
            }
            case 14: {
                SelfTest.screenshot(mc, "worldview_06_midnight_at_noon");
                SelfTest.report("worldview: Midnight shown at noon: the Night only sky's visibility " + WorldViewSelfTest.f(WorldViewSelfTest.sky().stateForTest()[0]) + ", the fireflies' presence " + WorldViewSelfTest.f(WorldViewSelfTest.ambience().presenceForTest(AmbientStyle.FIREFLIES)) + " (expected 1.00, 1.00)");
                m.timeForTest(false, 0, false);
                return 100;
            }
            case 15: {
                SelfTest.report("worldview: Time Changer off at noon: the sky's visibility " + WorldViewSelfTest.f(WorldViewSelfTest.sky().stateForTest()[0]) + ", the fireflies' presence " + WorldViewSelfTest.f(WorldViewSelfTest.ambience().presenceForTest(AmbientStyle.FIREFLIES)) + " (expected 0.00, 0.00)");
                AmbienceModule amb = WorldViewSelfTest.ambience();
                WorldViewSelfTest.restore(amb, ambienceBefore);
                amb.setEnabled(ambienceWasOn);
                WorldViewSelfTest.sky().of((SkyStyle)WorldViewSelfTest.NIGHT_SKY).show.set(SkyModule.Show.ALWAYS);
                SOUNDS.listen(true);
                m.weatherForTest(true, MiscModule.Weather.RAIN, 100, true);
                return 50;
            }
            case 16: {
                SelfTest.screenshot(mc, "worldview_07_rain");
                SelfTest.report("worldview: Rain under a clear sky: rain " + WorldViewSelfTest.f(w.func_72867_j(1.0f)) + " (expected 1.00), the real rain " + WorldViewSelfTest.f(m.realRainForTest()) + " (expected 0.00), raining " + w.func_72896_J() + "; vanilla's rain sounds played " + WorldViewSelfTest.SOUNDS.count + " (expected some); Dynamic Skies' Dim during rain dims by " + WorldViewSelfTest.f(WorldViewSelfTest.sky().stateForTest()[5]) + " (expected 1.00); the island's in-game Weather reads " + FuriahsVisuals.instance.getWaterMark().weatherForTest() + " (expected the real weather: no rain)");
                SkyModule sky = WorldViewSelfTest.sky();
                WorldViewSelfTest.restore(sky, skyBefore);
                sky.setEnabled(skyWasOn);
                m.weatherForTest(true, MiscModule.Weather.THUNDERSTORM, 100, true);
                return 50;
            }
            case 17: {
                SelfTest.screenshot(mc, "worldview_08_thunderstorm");
                SelfTest.report("worldview: Thunderstorm: rain " + WorldViewSelfTest.f(w.func_72867_j(1.0f)) + ", thunder " + WorldViewSelfTest.f(w.func_72819_i(1.0f)) + " (expected 1.00, 1.00); the sky's light " + WorldViewSelfTest.hex(m.lightmapForTest(240)) + " (expected darker than by day)");
                m.weatherForTest(true, MiscModule.Weather.SNOW, 100, true);
                return 25;
            }
            case 18: {
                float[] s = m.weatherStateForTest();
                SelfTest.report("worldview: Snow, 1.25 s in: rain " + WorldViewSelfTest.f(s[1]) + ", snow " + (s[3] > 0.0f) + " (expected the rain fading out first: through nothing)");
                return 60;
            }
            case 19: {
                float[] s = m.weatherStateForTest();
                BlockPos pos = new BlockPos((Entity)mc.field_71439_g);
                SelfTest.screenshot(mc, "worldview_09_snow");
                SelfTest.report("worldview: Snow: rain " + WorldViewSelfTest.f(w.func_72867_j(1.0f)) + ", snow " + (s[3] > 0.0f) + ", the temperature the rain's drawing reads " + WorldViewSelfTest.f(m.temperatureForTest(w.func_180494_b(pos), pos)) + " (expected 1.00, true, 0.00: cold)");
                SOUNDS.listen(true);
                return 60;
            }
            case 20: {
                SelfTest.report("worldview: 3 s of Snow: rain sounds played " + WorldViewSelfTest.SOUNDS.count + " (expected 0: silent)");
                m.weatherForTest(true, MiscModule.Weather.SNOW, 30, false);
                return 10;
            }
            case 21: {
                SelfTest.screenshot(mc, "worldview_10_snow_30");
                SelfTest.report("worldview: Snow at 30% without Smooth: rain " + WorldViewSelfTest.f(w.func_72867_j(1.0f)) + " (expected 0.30 at once)");
                SelfTest.command(mc, "/weather rain");
                m.weatherForTest(true, MiscModule.Weather.CLEAR, 100, true);
                return 80;
            }
            case 22: {
                SelfTest.screenshot(mc, "worldview_11_clear_in_rain");
                SelfTest.report("worldview: Clear while the server rains: rain " + WorldViewSelfTest.f(w.func_72867_j(1.0f)) + " (expected 0.00), the real rain " + WorldViewSelfTest.f(m.realRainForTest()) + " (expected above 0: the server's, fading in as vanilla's does)");
                SOUNDS.listen(true);
                return 60;
            }
            case 23: {
                SelfTest.report("worldview: 3 s of Clear in the server's rain: rain sounds played " + WorldViewSelfTest.SOUNDS.count + " (expected 0)");
                m.weatherForTest(false, MiscModule.Weather.CLEAR, 100, true);
                return 60;
            }
            case 24: {
                float[] s = m.weatherStateForTest();
                SelfTest.report("worldview: Weather Changer off, 3 s later: shown again by the world " + (s[0] == 0.0f) + ", rain " + WorldViewSelfTest.f(w.func_72867_j(1.0f)) + " (expected true, 1.00: the server's rain)");
                SOUNDS.listen(true);
                return 60;
            }
            case 25: {
                SelfTest.report("worldview: 3 s of the server's rain, off: rain sounds played " + WorldViewSelfTest.SOUNDS.count + " (expected some again)");
                SOUNDS.listen(false);
                SelfTest.command(mc, "/weather clear");
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 26: {
                viewBefore = MenuPrefs.VIEW_THEME.get();
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("misc");
                MenuNav.openPage(m, "fullbright");
                return 25;
            }
            case 27: {
                SelfTest.screenshot(mc, "worldview_12_tab_fullbright");
                SelfTest.report("worldview: the tab: " + SelfTest.screen(mc).subPageForTest() + " (expected fullbright), its notice " + (m.getNotice() == null ? "none" : "\"" + m.getNotice().text + "\"") + " (expected none)");
                OptiFineCompat.shadersForTest(true);
                return 10;
            }
            case 28: {
                SelfTest.screenshot(mc, "worldview_12_tab_fullbright_shader_pack");
                SelfTest.report("worldview: with a shader pack, the Fullbright tab's notice: " + (m.getNotice() == null ? "none" : "\"" + m.getNotice().text + "\" (blocking " + m.getNotice().blocking + ")") + " (expected the shader pack's, not blocking)");
                OptiFineCompat.shadersForTest(null);
                MenuNav.openPage(m, "time");
                return 25;
            }
            case 29: {
                SelfTest.screenshot(mc, "worldview_13_tab_time");
                SelfTest.report("worldview: the tab: " + SelfTest.screen(mc).subPageForTest() + " (expected time)");
                MenuNav.openPage(m, "weather");
                return 25;
            }
            case 30: {
                SelfTest.screenshot(mc, "worldview_14_tab_weather");
                SelfTest.report("worldview: the tab: " + SelfTest.screen(mc).subPageForTest() + " (expected weather)");
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                return 20;
            }
            case 31: {
                SelfTest.screenshot(mc, "worldview_15_tab_weather_compact");
                SelfTest.screen(mc).densityForTest(Density.Mode.DENSE);
                return 20;
            }
            case 32: {
                SelfTest.screenshot(mc, "worldview_16_tab_weather_dense");
                SelfTest.screen(mc).densityForTest(viewBefore);
                return WorldViewSelfTest.search(mc, 0);
            }
            case 33: 
            case 34: 
            case 35: 
            case 36: 
            case 37: 
            case 38: 
            case 39: 
            case 40: 
            case 41: 
            case 42: {
                return WorldViewSelfTest.search(mc, step - 33);
            }
            case 43: {
                SelfTest.screen(mc).searchForTest("");
                mc.func_147108_a(null);
                m.worldViewOffForTest();
                SelfTest.command(mc, "/weather clear");
                SelfTest.command(mc, "/time set 6000");
                return 10;
            }
        }
        return -1;
    }

    private static int search(Minecraft mc, int i) {
        if (i > 0) {
            SelfTest.report("worldview: search '" + WORDS[i - 1] + "': " + SelfTest.screen(mc).searchRowsForTest());
        }
        if (i < WORDS.length) {
            SelfTest.screen(mc).searchForTest(WORDS[i]);
        }
        return 6;
    }

    static {
        SOUNDS = new RainSounds();
        NIGHT_SKY = SkyStyle.AURORA_NIGHT;
        WORDS = new String[]{"brightness", "gamma", "night vision", "day", "night", "clock", "rain", "snow", "thunder", "clear"};
    }

    public static final class RainSounds {
        int count;
        private int last = -1;
        private boolean listening;
        private Field field;

        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.END) {
                return;
            }
            int c = this.counter();
            if (this.last > 0 && c == 0) {
                ++this.count;
            }
            this.last = c;
        }

        private int counter() {
            try {
                if (this.field == null) {
                    this.field = ReflectionHelper.findField(EntityRenderer.class, (String[])new String[]{"rainSoundCounter", "field_78534_ac"});
                }
                return this.field.getInt(Minecraft.func_71410_x().field_71460_t);
            }
            catch (Exception e) {
                return -1;
            }
        }

        void listen(boolean on) {
            if (on != this.listening) {
                EventBus fml = FMLCommonHandler.instance().bus();
                if (on) {
                    MinecraftForge.EVENT_BUS.register((Object)this);
                    if (fml != MinecraftForge.EVENT_BUS) {
                        fml.register((Object)this);
                    }
                } else {
                    MinecraftForge.EVENT_BUS.unregister((Object)this);
                    if (fml != MinecraftForge.EVENT_BUS) {
                        fml.unregister((Object)this);
                    }
                }
                this.listening = on;
            }
            this.count = 0;
            this.last = -1;
        }
    }
}


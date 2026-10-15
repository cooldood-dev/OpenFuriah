/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GlowSelfTest;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.sky.SkySettings;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.Deflater;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

final class NewSkiesSelfTest {
    private static final String[] NAMES = new String[]{"FIREFALL", "GILDED_STORM", "VOID_RIFT", "FROZEN_TIDE"};
    private static final List<SkyStyle> SKIES = new ArrayList<SkyStyle>();
    private static int step;
    private static int index;
    private static JsonObject before;
    private static Density.Mode viewBefore;
    private static int part;
    private static int curSize;
    private static final int[][] SIZES;
    private static final SkyStyle REFERENCE;
    private static final float REFERENCE_MS = 0.18f;
    private static final List<Object[]> JOBS;
    private static final float[] JOB_LEAST;
    private static final String[] WORDS;
    private static final String[] MISC_NEW;
    private static final String[] SKY_NEW;

    private NewSkiesSelfTest() {
    }

    private static SkyModule sky() {
        return FuriahsVisuals.instance.getSky();
    }

    private static SkySettings of(SkyStyle s) {
        return NewSkiesSelfTest.sky().of(s);
    }

    private static String name(SkyStyle s) {
        return s.name().toLowerCase(Locale.ROOT);
    }

    private static void shot(Minecraft mc, SkyStyle s, String what) {
        SelfTest.screenshot(mc, "skynew_" + (SKIES.indexOf(s) + 1) + "_" + NewSkiesSelfTest.name(s) + "_" + what);
    }

    private static void report(String line) {
        SelfTest.report("New skies: " + line);
    }

    private static Setting setting(String id) {
        for (Setting x : NewSkiesSelfTest.sky().getSettings()) {
            if (!x.getId().equals(id)) continue;
            return x;
        }
        throw new IllegalStateException("no sky setting " + id);
    }

    private static void set(String id, Object value) {
        Setting x = NewSkiesSelfTest.setting(id);
        x.fromJson((JsonElement)(value instanceof Boolean ? new JsonPrimitive((Boolean)value) : (value instanceof String ? new JsonPrimitive((String)value) : new JsonPrimitive((Number)value))));
    }

    private static String gpu(SkyModule sky) {
        return String.format(Locale.ROOT, "%.3f ms GPU (least %.3f ms)", Float.valueOf(sky.getGpuMillis()), Float.valueOf(sky.getGpuLeastMillis()));
    }

    private static String state() {
        float[] s = NewSkiesSelfTest.sky().stateForTest();
        return String.format(Locale.ROOT, "visibility %.2f, beat %.2f, fade %.2f%s, brightness %.2f, rain %.2f", Float.valueOf(s[0]), Float.valueOf(s[1]), Float.valueOf(s[2]), s[3] > 0.5f ? " (fading)" : "", Float.valueOf(s[4]), Float.valueOf(s[5]));
    }

    private static float[] feature(SkyStyle s) {
        switch (s.name()) {
            case "FIREFALL": {
                return new float[]{NewSkiesSelfTest.setting("firefall.direction").toJson().getAsNumber().floatValue(), 14.0f};
            }
            case "GILDED_STORM": {
                return new float[]{NewSkiesSelfTest.setting("gilded.direction").toJson().getAsNumber().floatValue(), 16.0f};
            }
            case "VOID_RIFT": {
                String where = NewSkiesSelfTest.setting("rift.placement").toJson().getAsString();
                float dir = "DIRECTION".equals(where) ? NewSkiesSelfTest.setting("rift.direction").toJson().getAsFloat() : 0.0f;
                return new float[]{dir, "ZENITH".equals(where) ? 88.0f : 44.0f};
            }
            case "FROZEN_TIDE": {
                return new float[]{0.0f, 30.0f};
            }
        }
        return new float[]{0.0f, 14.0f};
    }

    private static void look(Minecraft mc, float az, float el) {
        SelfTest.aim(mc, 180.0f + az, -el);
    }

    private static void renderSize(Minecraft mc, int w, int h) {
        try {
            Method resize = ReflectionHelper.findMethod(Minecraft.class, (Object)mc, (String[])new String[]{"resize", "func_71370_a"}, (Class[])new Class[]{Integer.TYPE, Integer.TYPE});
            resize.invoke(mc, w, h);
        }
        catch (Exception e) {
            FuriahsVisuals.LOG.warn("[SelfTest] could not draw at {}x{}", new Object[]{w, h, e});
        }
    }

    private static Object[][] breakdown(SkyStyle s) {
        if ("FIREFALL".equals(s.name())) {
            return new Object[][]{{"the great blade", "firefall.greatBlade", false}, {"the horizon blades", "firefall.blades", 0}, {"the streaks", "firefall.rate", 0}, {"the embers", "firefall.embers", 0}, {"the smoke", "firefall.smoke", 0}};
        }
        if ("GILDED_STORM".equals(s.name())) {
            return new Object[][]{{"the sigil", "gilded.sigil", false}, {"the rays", "gilded.rays", 0}, {"the motes", "gilded.motes", 0}, {"the clouds", "gilded.cover", 0}};
        }
        if ("VOID_RIFT".equals(s.name())) {
            return new Object[][]{{"the energy", "rift.energy", 0}, {"the streaks", "rift.streaks", 0}, {"the sparks", "rift.sparks", 0}};
        }
        if ("FROZEN_TIDE".equals(s.name())) {
            return new Object[][]{{"the spires", "tide.spires", 0}, {"the sparkles", "tide.sparkles", 0}};
        }
        return new Object[0][];
    }

    private static void planJobs(SkyStyle s) {
        JOBS.clear();
        for (int size = 0; size < SIZES.length; ++size) {
            for (int rep = 0; rep < 2; ++rep) {
                JOBS.add(new Object[]{REFERENCE.displayName(), REFERENCE, null, size});
                JOBS.add(new Object[]{s.displayName(), s, null, size});
            }
        }
        for (Object[] off : NewSkiesSelfTest.breakdown(s)) {
            JOBS.add(new Object[]{REFERENCE.displayName(), REFERENCE, null, 0});
            JOBS.add(new Object[]{s.displayName() + " without " + off[0], s, off, 0});
        }
        curSize = 0;
    }

    private static void reportJobs(SkyStyle s) {
        for (int size = 0; size < SIZES.length; ++size) {
            float ref = Float.MAX_VALUE;
            float own = Float.MAX_VALUE;
            for (int i = 0; i < JOBS.size(); ++i) {
                Object[] job = JOBS.get(i);
                if ((Integer)job[3] != size || job[2] != null) continue;
                if (job[1] == REFERENCE) {
                    ref = Math.min(ref, JOB_LEAST[i]);
                    continue;
                }
                own = Math.min(own, JOB_LEAST[i]);
            }
            float ratio = own / ref;
            NewSkiesSelfTest.report(String.format(Locale.ROOT, "%-13s at %dx%d: least %.3f ms, %s's %.3f ms: %.2fx%s", s.displayName(), SIZES[size][0], SIZES[size][1], Float.valueOf(own), REFERENCE.displayName(), Float.valueOf(ref), Float.valueOf(ratio), size == 0 ? String.format(Locale.ROOT, " (so about %.3f ms in quiet conditions, as %s's %.2f ms)", Float.valueOf(ratio * 0.18f), REFERENCE.displayName(), Float.valueOf(0.18f)) : ""));
        }
        for (int i = 1; i < JOBS.size(); i += 2) {
            Object[] job = JOBS.get(i);
            if (job[2] == null) continue;
            NewSkiesSelfTest.report(String.format(Locale.ROOT, "%s: least %.3f ms next to %s's %.3f ms (%.2fx)", job[0], Float.valueOf(JOB_LEAST[i]), REFERENCE.displayName(), Float.valueOf(JOB_LEAST[i - 1]), Float.valueOf(JOB_LEAST[i] / JOB_LEAST[i - 1])));
        }
    }

    private static void variant(SkyStyle s, int which) {
        if ("FIREFALL".equals(s.name())) {
            if (which == 1) {
                NewSkiesSelfTest.set("firefall.rate", 1.0);
                NewSkiesSelfTest.set("firefall.angle", 45);
                NewSkiesSelfTest.set("firefall.blades", 16);
                NewSkiesSelfTest.set("firefall.embers", 1.0);
            } else {
                NewSkiesSelfTest.set("firefall.greatBlade", false);
                NewSkiesSelfTest.set("firefall.smoke", 0.15);
                NewSkiesSelfTest.set("firefall.blades", 3);
                NewSkiesSelfTest.set("firefall.rate", 0.2);
            }
        }
        if ("GILDED_STORM".equals(s.name())) {
            if (which == 1) {
                NewSkiesSelfTest.set("gilded.cover", 0.9);
                NewSkiesSelfTest.set("gilded.rays", 1.0);
                NewSkiesSelfTest.set("gilded.motes", 1.0);
                NewSkiesSelfTest.set("gilded.haze", 1.0);
            } else {
                NewSkiesSelfTest.set("gilded.sigil", false);
                NewSkiesSelfTest.set("gilded.cover", 0.25);
                NewSkiesSelfTest.set("gilded.rays", 0.3);
                NewSkiesSelfTest.set("gilded.motes", 0.1);
            }
        }
        if ("VOID_RIFT".equals(s.name())) {
            if (which == 1) {
                NewSkiesSelfTest.set("rift.size", 1.6);
                NewSkiesSelfTest.set("rift.energy", 1.0);
                NewSkiesSelfTest.set("rift.streaks", 1.0);
                NewSkiesSelfTest.set("rift.sparks", 1.0);
            } else {
                NewSkiesSelfTest.set("rift.placement", "ZENITH");
                NewSkiesSelfTest.set("rift.size", 0.6);
                NewSkiesSelfTest.set("rift.energy", 0.3);
                NewSkiesSelfTest.set("rift.streaks", 0.2);
                NewSkiesSelfTest.set("rift.sparks", 0);
            }
        }
        if ("FROZEN_TIDE".equals(s.name())) {
            if (which == 1) {
                NewSkiesSelfTest.set("tide.size", 1.6);
                NewSkiesSelfTest.set("tide.speed", 2.0);
                NewSkiesSelfTest.set("tide.spires", 24);
                NewSkiesSelfTest.set("tide.height", 1.4);
                NewSkiesSelfTest.set("tide.sparkles", 1.0);
            } else {
                NewSkiesSelfTest.set("tide.size", 0.6);
                NewSkiesSelfTest.set("tide.spires", 4);
                NewSkiesSelfTest.set("tide.sparkles", 0);
                NewSkiesSelfTest.set("tide.stars", false);
            }
        }
    }

    static int step(Minecraft mc) {
        SkyModule sky = NewSkiesSelfTest.sky();
        SkyStyle s = index < SKIES.size() ? SKIES.get(index) : null;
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
                for (SkyStyle x : SkyStyle.values()) {
                    NewSkiesSelfTest.of((SkyStyle)x).fadeIn.set(0.0);
                }
                SelfTest.command(mc, "/weather clear");
                SelfTest.command(mc, "/time set 18000");
                NewSkiesSelfTest.report(SKIES.size() + " new skies here: " + SKIES + "; " + SkyStyle.values().length + " skies in all");
                index = 0;
                return 20;
            }
            case 1: {
                sky.style.set(s);
                float[] f = NewSkiesSelfTest.feature(s);
                NewSkiesSelfTest.look(mc, f[0], f[1]);
                return 40;
            }
            case 2: {
                sky.setMeasuring(true);
                return 60;
            }
            case 3: {
                NewSkiesSelfTest.shot(mc, s, "1_feature");
                NewSkiesSelfTest.report(String.format(Locale.ROOT, "%-13s %s at %dx%d High (full resolution); status %s", s.displayName(), NewSkiesSelfTest.gpu(sky), mc.field_71443_c, mc.field_71440_d, sky.statusForTest()));
                NewSkiesSelfTest.look(mc, 0.0f, 90.0f);
                return 8;
            }
            case 4: {
                NewSkiesSelfTest.shot(mc, s, "2_zenith");
                float[] f = NewSkiesSelfTest.feature(s);
                NewSkiesSelfTest.look(mc, f[0] + 180.0f, 12.0f);
                return 8;
            }
            case 5: {
                NewSkiesSelfTest.shot(mc, s, "3_behind");
                NewSkiesSelfTest.variant(s, 1);
                float[] f = NewSkiesSelfTest.feature(s);
                NewSkiesSelfTest.look(mc, f[0], f[1]);
                return 20;
            }
            case 6: {
                NewSkiesSelfTest.shot(mc, s, "4_busy");
                sky.resetSkyForTest(s);
                NewSkiesSelfTest.of((SkyStyle)s).fadeIn.set(0.0);
                NewSkiesSelfTest.variant(s, 2);
                float[] f = NewSkiesSelfTest.feature(s);
                NewSkiesSelfTest.look(mc, f[0], f[1]);
                return 20;
            }
            case 7: {
                NewSkiesSelfTest.shot(mc, s, "5_sparse");
                sky.resetSkyForTest(s);
                float[] f = NewSkiesSelfTest.feature(s);
                NewSkiesSelfTest.look(mc, f[0], f[1]);
                NewSkiesSelfTest.of((SkyStyle)s).fadeIn.set(0.0);
                NewSkiesSelfTest.of((SkyStyle)s).reactMusic.set(true);
                sky.musicForTest(1.0f);
                return 12;
            }
            case 8: {
                NewSkiesSelfTest.shot(mc, s, "6_music_beat");
                NewSkiesSelfTest.report(s.displayName() + ", React to Music with a full beat: " + NewSkiesSelfTest.state());
                sky.musicForTest(0.0f);
                return 12;
            }
            case 9: {
                NewSkiesSelfTest.report(s.displayName() + ", the beat gone: " + NewSkiesSelfTest.state());
                sky.musicForTest(-1.0f);
                NewSkiesSelfTest.of((SkyStyle)s).reactMusic.reset();
                NewSkiesSelfTest.of((SkyStyle)s).show.set(SkyModule.Show.NIGHT);
                SelfTest.command(mc, "/time set 6000");
                return 40;
            }
            case 10: {
                NewSkiesSelfTest.report(s.displayName() + ", Night Only at noon: " + NewSkiesSelfTest.state() + " (expected visibility 0)");
                SelfTest.command(mc, "/time set 18000");
                return 40;
            }
            case 11: {
                NewSkiesSelfTest.report(s.displayName() + ", Night Only at midnight: " + NewSkiesSelfTest.state() + " (expected visibility 1)");
                NewSkiesSelfTest.of((SkyStyle)s).show.reset();
                SelfTest.command(mc, "/weather rain");
                return 140;
            }
            case 12: {
                NewSkiesSelfTest.shot(mc, s, "7_rain");
                NewSkiesSelfTest.report(s.displayName() + ", in the rain (Dim During Rain on): " + NewSkiesSelfTest.state() + " (expected rain 1)");
                SelfTest.command(mc, "/weather clear");
                return 20;
            }
            case 13: {
                int hz = sky.horizonForTest();
                int want = s.horizonColor(s.colorA, s.colorB, false);
                float[] fog = sky.fogForTest();
                NewSkiesSelfTest.report(s.displayName() + ", Match Fog: the horizon " + ColorUtil.toHex(hz) + " (as Java has it: " + ColorUtil.toHex(want) + "); the fog " + String.format(Locale.ROOT, "(%.3f, %.3f, %.3f) -> (%.3f, %.3f, %.3f)", Float.valueOf(fog[0]), Float.valueOf(fog[1]), Float.valueOf(fog[2]), Float.valueOf(fog[3]), Float.valueOf(fog[4]), Float.valueOf(fog[5])));
                sky.style.set(SkyStyle.CODE_RAIN);
                return 10;
            }
            case 14: {
                NewSkiesSelfTest.of((SkyStyle)s).fadeIn.set(1.5);
                sky.style.set(s);
                return 15;
            }
            case 15: {
                NewSkiesSelfTest.report(s.displayName() + ", its Fade-In 1.5 s, 0.75 s in: " + NewSkiesSelfTest.state());
                return 30;
            }
            case 16: {
                NewSkiesSelfTest.report(s.displayName() + ", 1.5 s later: " + NewSkiesSelfTest.state() + ", on the sky: " + sky.shownForTest());
                NewSkiesSelfTest.of((SkyStyle)s).fadeIn.set(0.0);
                NewSkiesSelfTest.renderSize(mc, 2560, 1440);
                float[] f = NewSkiesSelfTest.feature(s);
                NewSkiesSelfTest.look(mc, f[0], f[1]);
                return 30;
            }
            case 17: {
                sky.setMeasuring(true);
                return 50;
            }
            case 18: {
                NewSkiesSelfTest.shot(mc, s, "8_1440p");
                NewSkiesSelfTest.report(String.format(Locale.ROOT, "%-13s %s at %dx%d High", s.displayName(), NewSkiesSelfTest.gpu(sky), mc.field_71443_c, mc.field_71440_d));
                NewSkiesSelfTest.renderSize(mc, 3840, 2160);
                return 30;
            }
            case 19: {
                sky.setMeasuring(true);
                return 50;
            }
            case 20: {
                NewSkiesSelfTest.shot(mc, s, "9_4k");
                NewSkiesSelfTest.report(String.format(Locale.ROOT, "%-13s %s at %dx%d High", s.displayName(), NewSkiesSelfTest.gpu(sky), mc.field_71443_c, mc.field_71440_d));
                GlowSelfTest.resize(mc, 1920, 1080);
                NewSkiesSelfTest.planJobs(s);
                part = 0;
                return 10;
            }
            case 21: {
                int want;
                if (part >= JOBS.size()) {
                    NewSkiesSelfTest.reportJobs(s);
                    GlowSelfTest.resize(mc, 1920, 1080);
                    sky.setMeasuring(false);
                    sky.resetSkyForTest(s);
                    NewSkiesSelfTest.of((SkyStyle)s).fadeIn.set(0.0);
                    step = ++index < SKIES.size() ? 1 : 24;
                    return 5;
                }
                Object[] job = JOBS.get(part);
                SkyStyle on = (SkyStyle)job[1];
                sky.resetSkyForTest(s);
                NewSkiesSelfTest.of((SkyStyle)s).fadeIn.set(0.0);
                NewSkiesSelfTest.of((SkyStyle)NewSkiesSelfTest.REFERENCE).fadeIn.set(0.0);
                Object[] off = (Object[])job[2];
                if (off != null) {
                    NewSkiesSelfTest.set((String)off[1], off[2]);
                }
                if ((want = ((Integer)job[3]).intValue()) != curSize) {
                    curSize = want;
                    if (want == 0) {
                        GlowSelfTest.resize(mc, 1920, 1080);
                    } else {
                        NewSkiesSelfTest.renderSize(mc, SIZES[want][0], SIZES[want][1]);
                    }
                }
                sky.style.set(on);
                float[] f = NewSkiesSelfTest.feature(s);
                NewSkiesSelfTest.look(mc, f[0], f[1]);
                return 25;
            }
            case 22: {
                sky.setMeasuring(true);
                return 45;
            }
            case 23: {
                NewSkiesSelfTest.JOB_LEAST[NewSkiesSelfTest.part] = sky.getGpuLeastMillis();
                ++part;
                step = 21;
                return 2;
            }
            case 24: {
                StringBuilder b = new StringBuilder();
                for (SkyStyle x : SKIES) {
                    MenuMemory.forgetSeenForTest(x.seenKey());
                    b.append(x.displayName()).append(' ').append(x.tag()).append("; ");
                }
                NewSkiesSelfTest.report("not picked yet: " + b + "(expected NEW each)");
                sky.style.set(SkyStyle.CODE_RAIN);
                mc.field_71474_y.field_74319_N = false;
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 25: {
                viewBefore = MenuPrefs.VIEW_THEME.get();
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("dynamic_skies");
                return 30;
            }
            case 26: {
                SelfTest.screen(mc).scrollForTest(200.0f);
                return 25;
            }
            case 27: {
                SelfTest.screenshot(mc, "skynew_cards_new");
                sky.style.set((Enum)SKIES.get(0));
                StringBuilder b = new StringBuilder();
                for (SkyStyle x : SKIES) {
                    b.append(x.displayName()).append(' ').append(x.tag()).append("; ");
                }
                NewSkiesSelfTest.report("after picking " + SKIES.get(0).displayName() + ": " + b + "(expected null for it, NEW for the others)");
                return 25;
            }
            case 28: {
                SelfTest.screenshot(mc, "skynew_cards_picked");
                return NewSkiesSelfTest.search(mc, 0);
            }
            case 29: 
            case 30: 
            case 31: 
            case 32: 
            case 33: 
            case 34: 
            case 35: 
            case 36: 
            case 37: 
            case 38: 
            case 39: {
                return NewSkiesSelfTest.search(mc, step - 29);
            }
            case 40: {
                SelfTest.screen(mc).searchForTest("");
                SelfTest.screen(mc).densityForTest(viewBefore);
                mc.func_147108_a(null);
                NewSkiesSelfTest.presetsAndCodes();
                return 5;
            }
            case 41: {
                FuriahsVisuals.instance.getConfig().apply(before);
                sky.setMeasuring(false);
                sky.setMeasureRepeatForTest(1);
                mc.field_71474_y.field_74319_N = false;
                SelfTest.command(mc, "/weather clear");
                return 5;
            }
        }
        return -1;
    }

    private static int search(Minecraft mc, int i) {
        if (i > 0) {
            List<String> rows = SelfTest.screen(mc).searchRowsForTest();
            NewSkiesSelfTest.report("search '" + WORDS[i - 1] + "': " + rows.subList(0, Math.min(6, rows.size())));
        }
        if (i < WORDS.length) {
            SelfTest.screen(mc).searchForTest(WORDS[i]);
        }
        return 6;
    }

    private static Module misc() {
        return FuriahsVisuals.instance.getModules().get("misc");
    }

    private static boolean startsWithAny(String id, String[] prefixes) {
        for (String p : prefixes) {
            if (!id.startsWith(p)) continue;
            return true;
        }
        return false;
    }

    private static List<Setting> updateSettings() {
        ArrayList<Setting> out = new ArrayList<Setting>();
        for (Setting s : NewSkiesSelfTest.misc().getSettings()) {
            if (!s.isSaved() || !NewSkiesSelfTest.startsWithAny(s.getId(), MISC_NEW)) continue;
            out.add(s);
        }
        for (Setting s : NewSkiesSelfTest.sky().getSettings()) {
            if (!s.isSaved() || !NewSkiesSelfTest.startsWithAny(s.getId(), SKY_NEW)) continue;
            out.add(s);
        }
        return out;
    }

    private static Map<String, String> values() {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        for (Setting s : NewSkiesSelfTest.updateSettings()) {
            out.put(s.getId(), s.toJson().toString());
        }
        return out;
    }

    private static String compare(Map<String, String> want, Map<String, String> got) {
        StringBuilder b = new StringBuilder();
        int same = 0;
        for (Map.Entry<String, String> e : want.entrySet()) {
            String g = got.get(e.getKey());
            if (e.getValue().equals(g)) {
                ++same;
                continue;
            }
            if (b.length() >= 300) continue;
            b.append(e.getKey()).append(' ').append(g).append(" (wanted ").append(e.getValue()).append("); ");
        }
        return same == want.size() ? "all " + same + " the same (OK)" : same + " of " + want.size() + " the same (FAIL: " + b + ")";
    }

    private static void setMisc(String id, Object value) {
        for (Setting s : NewSkiesSelfTest.misc().getSettings()) {
            if (!s.getId().equals(id)) continue;
            s.fromJson((JsonElement)(value instanceof Boolean ? new JsonPrimitive((Boolean)value) : (value instanceof String ? new JsonPrimitive((String)value) : new JsonPrimitive((Number)value))));
            return;
        }
        throw new IllegalStateException("no Misc setting " + id);
    }

    private static void presetsAndCodes() {
        PresetManager pm = FuriahsVisuals.instance.getPresets();
        for (Setting s : NewSkiesSelfTest.updateSettings()) {
            s.reset();
        }
        Map<String, String> defaults = NewSkiesSelfTest.values();
        NewSkiesSelfTest.setMisc("fullbright.enabled", true);
        NewSkiesSelfTest.setMisc("fullbright.strength", 60);
        NewSkiesSelfTest.setMisc("time.enabled", true);
        NewSkiesSelfTest.setMisc("time.clock", 1110);
        NewSkiesSelfTest.setMisc("weather.enabled", true);
        NewSkiesSelfTest.setMisc("weather.type", "SNOW");
        NewSkiesSelfTest.set("firefall.rate", 0.9);
        NewSkiesSelfTest.set("gilded.cover", 0.3);
        NewSkiesSelfTest.set("rift.placement", "DIRECTION");
        NewSkiesSelfTest.set("rift.direction", 135);
        NewSkiesSelfTest.set("tide.spires", 20);
        NewSkiesSelfTest.of((SkyStyle)SkyStyle.FROZEN_TIDE).speed.set(1.7);
        Map<String, String> changed = NewSkiesSelfTest.values();
        int differing = 0;
        for (Map.Entry<String, String> e : changed.entrySet()) {
            if (e.getValue().equals(defaults.get(e.getKey()))) continue;
            ++differing;
        }
        String name = "New Skies Self-Test";
        PresetManager.Preset stale = pm.find(name);
        if (stale != null) {
            pm.delete(stale);
        }
        String made = pm.create(name);
        PresetManager.Preset p = pm.find(name);
        if (p == null) {
            NewSkiesSelfTest.report("presets: the update's settings: not saved (FAIL: " + made + ")");
            return;
        }
        for (Setting s : NewSkiesSelfTest.updateSettings()) {
            s.reset();
        }
        String warning = pm.load(p);
        NewSkiesSelfTest.report("presets: " + changed.size() + " settings of the update (" + differing + " changed, Misc's three tabs on): a preset loaded back: " + NewSkiesSelfTest.compare(changed, NewSkiesSelfTest.values()) + ", load warning: " + (warning == null ? "none (OK)" : warning));
        String in = pm.importCode(pm.exportCode(p));
        PresetManager.Preset imported = in == null || in.startsWith("!") ? null : pm.find(in);
        for (Setting s : NewSkiesSelfTest.updateSettings()) {
            s.reset();
        }
        if (imported == null) {
            NewSkiesSelfTest.report("presets: its share code: not imported (FAIL: " + in + ")");
        } else {
            pm.load(imported);
            NewSkiesSelfTest.report("presets: its share code, imported as \"" + in + "\" and loaded: " + NewSkiesSelfTest.compare(changed, NewSkiesSelfTest.values()));
            pm.delete(imported);
        }
        JsonObject old = new JsonParser().parse(p.config.toString()).getAsJsonObject();
        JsonObject modules = old.getAsJsonObject("modules");
        int removed = 0;
        for (String section : new String[]{"misc", "dynamic_skies"}) {
            JsonObject json = modules.has(section) ? modules.getAsJsonObject(section) : new JsonObject();
            ArrayList ids = new ArrayList();
            for (Map.Entry e : json.entrySet()) {
                ids.add(e.getKey());
            }
            for (String id : ids) {
                if (!NewSkiesSelfTest.startsWithAny(id, "misc".equals(section) ? MISC_NEW : SKY_NEW)) continue;
                json.remove(id);
                ++removed;
            }
            if (!"dynamic_skies".equals(section)) continue;
            json.addProperty("style", SkyStyle.CODE_RAIN.name());
        }
        String oldName = pm.importCode(NewSkiesSelfTest.code("Before 1.128", old));
        PresetManager.Preset oldPreset = oldName == null || oldName.startsWith("!") ? null : pm.find(oldName);
        String oldWarning = oldPreset == null ? "not imported: " + oldName : pm.load(oldPreset);
        NewSkiesSelfTest.report("presets: a code from before 1.128.0 (" + removed + " of the update's settings left out, Code Rain picked): its settings " + NewSkiesSelfTest.compare(defaults, NewSkiesSelfTest.values()) + "; Fullbright, Time Changer, Weather Changer on: " + NewSkiesSelfTest.tabsOn() + " (expected 0), the sky " + ((SkyStyle)NewSkiesSelfTest.sky().style.get()).name() + ", load warning: " + (oldWarning == null ? "none (OK)" : oldWarning));
        if (oldPreset != null) {
            pm.delete(oldPreset);
        }
        pm.delete(p);
        for (Setting s : NewSkiesSelfTest.updateSettings()) {
            s.reset();
        }
    }

    private static int tabsOn() {
        int on = 0;
        for (Setting s : NewSkiesSelfTest.misc().getSettings()) {
            if (!s.getId().endsWith(".enabled") || !NewSkiesSelfTest.startsWithAny(s.getId(), MISC_NEW) || !"true".equals(s.toJson().toString())) continue;
            ++on;
        }
        return on;
    }

    private static String code(String name, JsonObject config) {
        JsonObject body = new JsonObject();
        body.addProperty("name", name);
        body.add("config", (JsonElement)config);
        Deflater deflater = new Deflater(9);
        deflater.setInput(body.toString().getBytes(StandardCharsets.UTF_8));
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        while (!deflater.finished()) {
            out.write(buf, 0, deflater.deflate(buf));
        }
        deflater.end();
        return "FVP1-" + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    static {
        for (String n : NAMES) {
            for (SkyStyle s : SkyStyle.values()) {
                if (!s.name().equals(n)) continue;
                SKIES.add(s);
            }
        }
        if ("skies_newest".equals(System.getProperty("furiahsvisuals.selftest.only")) && SKIES.size() > 1) {
            SKIES.subList(0, SKIES.size() - 1).clear();
        }
        SIZES = new int[][]{{1920, 1080}, {2560, 1440}, {3840, 2160}};
        REFERENCE = SkyStyle.NEON_FRACTURE;
        JOBS = new ArrayList<Object[]>();
        JOB_LEAST = new float[64];
        WORDS = new String[]{"void", "rift", "purple", "frost", "ice", "fire", "swords", "embers", "gold", "holy", "rays"};
        MISC_NEW = new String[]{"fullbright.", "time.", "weather."};
        SKY_NEW = new String[]{"firefall.", "gilded.", "gilded_storm.", "rift.", "void_rift.", "tide.", "frozen_tide."};
    }
}


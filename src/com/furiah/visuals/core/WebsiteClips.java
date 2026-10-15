/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.audio.SoundCategory
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Pre
 *  net.minecraftforge.client.event.RenderHandEvent
 *  net.minecraftforge.client.event.RenderLivingEvent$Specials$Pre
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  org.lwjgl.opengl.Display
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.AmbienceSelfTest;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.GlowSelfTest;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.misc.skins.Skins;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.web.ClipCapture;
import com.furiah.visuals.web.ClipEncoder;
import com.furiah.visuals.web.WebKeys;
import com.furiah.visuals.web.WebStyles;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.Display;

final class WebsiteClips {
    static final String FOLDER = "furiahsvisuals-clips";
    private static final int OUT_W = 1280;
    private static final int OUT_H = 800;
    static final int WIN_W = 1600;
    static final int WIN_H = 1000;
    static final double FADE = 0.5;
    private static final double LOOP = 4.0;
    private static final double SPOT_X = 0.5;
    private static final double SPOT_Y = 4.0;
    private static final double SPOT_Z = 0.5;
    private static final double DUMMY_Z = 3.5;
    private static final double EYE = 1.62;
    private static final int[][] TREES = new int[][]{{-10, 15}, {8, 18}, {-3, 24}, {15, 12}, {-16, 4}, {17, 2}, {-13, -9}, {12, -11}, {2, -15}, {-22, 20}, {24, 22}, {-6, -24}};
    private static Phase phase = Phase.INIT;
    private static final List<Clip> CLIPS = new ArrayList<Clip>();
    private static final List<String> PROBLEMS = new ArrayList<String>();
    private static int index = -1;
    private static Clip clip;
    private static Module section;
    private static int calls;
    private static int rec;
    private static int beatWait;
    private static int skinWait;
    private static long clipStartMs;
    private static long runStartMs;
    private static long drainLogMs;
    private static long recStartNanos;
    private static ClipCapture capture;
    private static ClipEncoder encoder;
    private static String ffmpeg;
    private static File out;
    private static File media;
    private static File rawDir;
    private static File logs;
    private static JsonObject before;
    private static Hider hider;
    private static float fovBefore;
    private static float volumeBefore;
    private static boolean bobbingBefore;
    private static boolean vsyncBefore;
    private static int framerateBefore;
    private static volatile boolean showHand;

    private WebsiteClips() {
    }

    static int step(Minecraft mc) {
        try {
            return WebsiteClips.run(mc);
        }
        catch (RuntimeException e) {
            if (clip != null && (phase == Phase.PREPARE || phase == Phase.WARMUP || phase == Phase.RECORD)) {
                FuriahsVisuals.LOG.error("[SelfTest] clips: {} failed", new Object[]{clip.name(), e});
                WebsiteClips.fail(mc, e.toString());
                return 5;
            }
            throw e;
        }
    }

    private static int run(Minecraft mc) {
        switch (phase) {
            case INIT: {
                return WebsiteClips.init(mc);
            }
            case STAGE: {
                return WebsiteClips.stage(mc);
            }
            case SKIN: {
                return WebsiteClips.skin(mc);
            }
            case NEXT: {
                return WebsiteClips.next(mc);
            }
            case PREPARE: {
                int w = WebsiteClips.clip.scene.prepare(mc, calls++);
                if (w >= 0) {
                    if (System.currentTimeMillis() - clipStartMs > 60000L) {
                        throw new IllegalStateException("not ready after a minute");
                    }
                    return w;
                }
                rec = -WebsiteClips.clip.scene.warmup();
                recStartNanos = GameClock.nanos() + (long)rec * -50000000L;
                beatWait = 0;
                phase = Phase.WARMUP;
                return 0;
            }
            case WARMUP: {
                if (rec < 0) {
                    WebsiteClips.clip.scene.tick(mc, rec);
                    ++rec;
                    return 0;
                }
                if (!WebsiteClips.clip.scene.ready(mc) && beatWait++ < 100) {
                    return 0;
                }
                WebsiteClips.startCapture(mc);
                return 0;
            }
            case RECORD: {
                String p = capture.problem();
                if (p != null) {
                    WebsiteClips.fail(mc, "recording: " + p);
                    return 5;
                }
                if (capture.done()) {
                    WebsiteClips.finishClip(mc);
                    return 2;
                }
                if (capture.started()) {
                    WebsiteClips.clip.scene.tick(mc, ++rec);
                }
                if ((double)rec > (WebsiteClips.clip.scene.loop + 0.5) * 20.0 + 200.0) {
                    WebsiteClips.fail(mc, "the recording did not finish (the game drew no frames?)");
                    return 5;
                }
                return 0;
            }
            case DRAIN: {
                return WebsiteClips.drain(mc);
            }
        }
        return -1;
    }

    private static int init(Minecraft mc) {
        String version;
        File[] sections;
        runStartMs = System.currentTimeMillis();
        out = new File(mc.field_71412_D, FOLDER);
        media = new File(out, "media/styles");
        rawDir = new File(out, "raw");
        logs = new File(out, "logs");
        WebsiteClips.empty(rawDir);
        WebsiteClips.empty(logs);
        new File(out, "clips.json").delete();
        if (System.getProperty("furiahsvisuals.clips.only", "").trim().isEmpty() && (sections = media.listFiles()) != null) {
            for (File dir : sections) {
                if (!dir.isDirectory()) continue;
                WebsiteClips.empty(dir);
                dir.delete();
            }
        }
        if ((version = WebsiteClips.ffmpegVersion(ffmpeg = System.getProperty("furiahsvisuals.clips.ffmpeg", "ffmpeg"))) == null) {
            SelfTest.report("clips: ffmpeg was not found (put it on the PATH, or -Dfuriahsvisuals.clips.ffmpeg=<ffmpeg.exe>)");
            return -1;
        }
        SelfTest.report("clips: " + version);
        before = FuriahsVisuals.instance.getConfig().snapshot();
        SelfTest.calm(mc);
        fovBefore = mc.field_71474_y.field_74334_X;
        volumeBefore = mc.field_71474_y.func_151438_a(SoundCategory.MASTER);
        bobbingBefore = mc.field_71474_y.field_74336_f;
        vsyncBefore = mc.field_71474_y.field_74352_v;
        framerateBefore = mc.field_71474_y.field_74350_i;
        mc.field_71474_y.field_74334_X = 70.0f;
        mc.field_71474_y.func_151439_a(SoundCategory.MASTER, 0.0f);
        mc.field_71474_y.field_74336_f = false;
        mc.field_71474_y.field_74352_v = false;
        Display.setVSyncEnabled((boolean)false);
        mc.field_71474_y.field_74350_i = 260;
        mc.field_71474_y.field_74319_N = false;
        mc.field_71474_y.field_74320_O = 0;
        mc.field_71474_y.field_74362_aa = 0;
        mc.field_71474_y.field_74326_T = false;
        mc.field_71474_y.field_74330_P = false;
        mc.field_71456_v.func_146158_b().func_146231_a();
        mc.field_71458_u.func_146257_b();
        if (mc.field_71443_c != 1600 || mc.field_71440_d != 1000) {
            GlowSelfTest.resize(mc, 1600, 1000);
        }
        hider = new Hider();
        MinecraftForge.EVENT_BUS.register((Object)hider);
        SelfTest.command(mc, "/gamerule sendCommandFeedback false");
        WebsiteClips.stand(mc, 0.5, 4.0, 0.5, 0.0f, 8.0f, false);
        WebsiteClips.list();
        if (CLIPS.isEmpty()) {
            SelfTest.report("clips: no card matches -Pclips=" + System.getProperty("furiahsvisuals.clips.only"));
        }
        encoder = new ClipEncoder(ffmpeg, 1, 4);
        String skin = System.getProperty("furiahsvisuals.clips.skin", "Furiah").trim();
        MiscModule misc = WebsiteClips.misc();
        misc.resetToDefaults();
        misc.setEnabled(true);
        misc.worldViewOffForTest();
        if (!skin.isEmpty()) {
            Skins skins = misc.skins;
            skins.on.set(true);
            skins.rememberSearches.set(false);
            skins.searchForTest(skin);
            skinWait = 0;
            TestDummy.nameForTest(skin);
        }
        phase = Phase.STAGE;
        return 80;
    }

    private static int stage(Minecraft mc) {
        SelfTest.command(mc, "/gamerule doDaylightCycle false");
        SelfTest.command(mc, "/gamerule doMobSpawning false");
        SelfTest.command(mc, "/gamerule doFireTick false");
        SelfTest.command(mc, "/weather clear 1000000");
        SelfTest.command(mc, "/time set 6000");
        SelfTest.command(mc, "/kill @e[type=!Player]");
        for (int[] t : TREES) {
            int x = t[0];
            int z = t[1];
            SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d 4 %d %d 8 %d log 0", x, z, x, z));
            SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d 7 %d %d 8 %d leaves 4 keep", x - 2, z - 2, x + 2, z + 2));
            SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d 9 %d %d 10 %d leaves 4 keep", x - 1, z - 1, x + 1, z + 1));
        }
        WebsiteClips.stand(mc, 0.5, 4.0, 0.5, 0.0f, 8.0f, false);
        phase = System.getProperty("furiahsvisuals.clips.skin", "Furiah").trim().isEmpty() ? Phase.NEXT : Phase.SKIN;
        return 40;
    }

    private static int skin(Minecraft mc) {
        Skins skins = WebsiteClips.misc().skins;
        String s = skins.searchStateForTest();
        if (s.startsWith("found")) {
            skins.tryOnForTest();
            SkinHooks.alsoForTest(TestDummy.profileId());
            SelfTest.report("clips: the players wear the skin found (" + s + ")");
            phase = Phase.NEXT;
            return 10;
        }
        if ((s.startsWith("searching") || s.equals("none")) && skinWait++ < 100) {
            return 5;
        }
        WebsiteClips.problem("the skin wasn't found (" + s + "): the players wear the default skins");
        phase = Phase.NEXT;
        return 1;
    }

    private static int next(Minecraft mc) {
        if (++index >= CLIPS.size()) {
            if (section != null) {
                WebsiteClips.clip.scene.leave(mc);
            }
            clip = null;
            showHand = false;
            phase = Phase.DRAIN;
            encoder.widen(4, 5);
            drainLogMs = System.currentTimeMillis();
            return 1;
        }
        Clip c = CLIPS.get(index);
        if (c.module != section) {
            if (section != null) {
                WebsiteClips.clip.scene.leave(mc);
            }
            WebsiteClips.enter(mc, c);
        }
        clip = c;
        c.scene.card = c.card;
        c.scene.loop = 4.0;
        c.scene.poster = 2.5;
        showHand = c.scene.hand();
        mc.field_71474_y.field_74334_X = c.scene.fov();
        calls = 0;
        clipStartMs = System.currentTimeMillis();
        phase = Phase.PREPARE;
        return 1;
    }

    private static void enter(Minecraft mc, Clip c) {
        section = c.module;
        MiscModule misc = WebsiteClips.misc();
        for (Module m : FuriahsVisuals.instance.getModules().getModules()) {
            if (m == c.module || m == misc) continue;
            m.setEnabled(false);
        }
        c.module.resetToDefaults();
        c.module.setEnabled(true);
        TestDummy.remove(mc, false);
        TestDummy.setJumping(false);
        TestDummy.respawnAfterForTest(0L);
        SelfTest.command(mc, "/time set 6000");
        SelfTest.command(mc, "/kill @e[type=!Player]");
        c.scene.m = c.module;
        c.scene.section(mc);
        SelfTest.report("clips: " + c.section + " (" + WebsiteClips.countIn(c.section) + " cards)");
    }

    private static int countIn(String sec) {
        int n = 0;
        for (Clip c : CLIPS) {
            if (!c.section.equals(sec)) continue;
            ++n;
        }
        return n;
    }

    private static void startCapture(Minecraft mc) {
        double seconds = WebsiteClips.clip.scene.loop + 0.5;
        File raw = new File(rawDir, WebsiteClips.clip.section + "__" + WebsiteClips.clip.card.id + ".mkv");
        File log = new File(logs, WebsiteClips.clip.section + "__" + WebsiteClips.clip.card.id + ".log");
        int w = mc.func_147110_a().field_147621_c;
        int h = mc.func_147110_a().field_147618_d;
        try {
            capture = new ClipCapture(ffmpeg, raw, log, w, h, 1280, 800, seconds);
        }
        catch (IOException e) {
            throw new IllegalStateException("could not start ffmpeg: " + e.getMessage(), e);
        }
        WebsiteClips.clip.capture = capture;
        rec = 0;
        phase = Phase.RECORD;
    }

    private static void finishClip(Minecraft mc) {
        capture.close();
        WebsiteClips.clip.repeated = capture.repeated();
        WebsiteClips.clip.loop = WebsiteClips.clip.scene.loop;
        File raw = new File(rawDir, WebsiteClips.clip.section + "__" + WebsiteClips.clip.card.id + ".mkv");
        File log = new File(logs, WebsiteClips.clip.section + "__" + WebsiteClips.clip.card.id + ".log");
        double poster = WebsiteClips.clamp(WebsiteClips.clip.scene.poster - 0.5, 0.0, WebsiteClips.clip.scene.loop - 0.1);
        WebsiteClips.clip.result = encoder.submit(new ClipEncoder.Job(WebsiteClips.clip.section, WebsiteClips.clip.card.id, capture, raw, log, new File(media, WebsiteClips.clip.section), WebsiteClips.clip.scene.loop, 0.5, poster));
        SelfTest.report(String.format(Locale.ROOT, "clips: %-36s %.1f s, %d frames read at %s, %d late", clip.name(), WebsiteClips.clip.scene.loop, capture.frames(), capture.readSize(), WebsiteClips.clip.repeated));
        if (WebsiteClips.clip.repeated > capture.frames() / 20) {
            WebsiteClips.problem(clip.name() + ": " + WebsiteClips.clip.repeated + " of " + capture.frames() + " frames came late (it may stutter)");
        }
        capture = null;
        WebsiteClips.clip.scene.after(mc);
        phase = Phase.NEXT;
    }

    private static void fail(Minecraft mc, String why) {
        if (capture != null) {
            capture.abort();
            capture = null;
        }
        WebsiteClips.clip.problem = why;
        WebsiteClips.problem(clip.name() + ": " + why);
        try {
            WebsiteClips.clip.scene.after(mc);
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("[SelfTest] clips: cleaning up after {} failed", new Object[]{clip.name(), e});
        }
        phase = Phase.NEXT;
    }

    private static int drain(Minecraft mc) {
        int done = 0;
        int total = 0;
        for (Clip c : CLIPS) {
            if (c.result == null) continue;
            ++total;
            if (!c.result.isDone()) continue;
            ++done;
        }
        if (done < total) {
            if (System.currentTimeMillis() - drainLogMs > 15000L) {
                drainLogMs = System.currentTimeMillis();
                FuriahsVisuals.LOG.info("[SelfTest] clips: making the files, {} of {} done", new Object[]{done, total});
            }
            return 20;
        }
        JsonArray list = new JsonArray();
        int ok = 0;
        long bytes = 0L;
        for (Clip c : CLIPS) {
            JsonObject o = new JsonObject();
            o.addProperty("section", c.section);
            o.addProperty("style", c.card.id);
            o.addProperty("label", c.card.label);
            JsonArray problems = new JsonArray();
            if (c.problem != null) {
                problems.add((JsonElement)new JsonPrimitive(c.problem));
            }
            ClipEncoder.Result r = null;
            if (c.result != null) {
                try {
                    r = c.result.get();
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                catch (ExecutionException e) {
                    problems.add((JsonElement)new JsonPrimitive("making the files: " + e.getCause()));
                }
            }
            if (r != null) {
                o.addProperty("seconds", (Number)c.loop);
                o.addProperty("webm", (Number)r.webm);
                o.addProperty("mp4", (Number)r.mp4);
                o.addProperty("jpg", (Number)r.jpg);
                o.addProperty("webmCrf", (Number)r.webmCrf);
                o.addProperty("mp4Crf", (Number)r.mp4Crf);
                o.addProperty("lateFrames", (Number)c.repeated);
                for (String p : r.problems) {
                    problems.add((JsonElement)new JsonPrimitive(p));
                    WebsiteClips.problem(c.name() + ": " + p);
                }
                SelfTest.report(String.format(Locale.ROOT, "clips: %-36s %s", c.name(), r.summary()));
                if (r.ok) {
                    ++ok;
                    bytes += r.webm + r.mp4 + r.jpg;
                }
            }
            o.addProperty("ok", Boolean.valueOf(r != null && r.ok));
            o.add("problems", (JsonElement)problems);
            list.add((JsonElement)o);
        }
        JsonObject root = new JsonObject();
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));
        root.addProperty("made", iso.format(new Date()));
        root.addProperty("modVersion", "1.3.0");
        root.addProperty("size", "1280x800");
        root.addProperty("fps", (Number)30);
        root.addProperty("skin", System.getProperty("furiahsvisuals.clips.skin", "Furiah"));
        root.add("clips", (JsonElement)list);
        JsonArray problems = new JsonArray();
        for (String p : PROBLEMS) {
            problems.add((JsonElement)new JsonPrimitive(p));
        }
        root.add("problems", (JsonElement)problems);
        try {
            out.mkdirs();
            Files.write(new File(out, "clips.json").toPath(), new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)root).getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (IOException e) {
            SelfTest.report("clips: could not write clips.json: " + e.getMessage());
        }
        SelfTest.report(String.format(Locale.ROOT, "clips: %d of %d made, %.1f MB in all, %d problems, %.1f minutes", ok, CLIPS.size(), (double)bytes / 1000000.0, PROBLEMS.size(), (double)(System.currentTimeMillis() - runStartMs) / 60000.0));
        for (String p : PROBLEMS) {
            SelfTest.report("clips problem: " + p);
        }
        WebsiteClips.restore(mc);
        return -1;
    }

    private static void restore(Minecraft mc) {
        if (hider != null) {
            MinecraftForge.EVENT_BUS.unregister((Object)hider);
            hider = null;
        }
        SkinHooks.alsoForTest(null);
        TestDummy.setJumping(false);
        TestDummy.respawnAfterForTest(0L);
        TestDummy.remove(mc, false);
        TestDummy.nameForTest(null);
        WebsiteClips.releaseUseKey(mc);
        if (before != null) {
            FuriahsVisuals.instance.getConfig().apply(before);
        }
        mc.field_71474_y.field_74334_X = fovBefore;
        mc.field_71474_y.func_151439_a(SoundCategory.MASTER, volumeBefore);
        mc.field_71474_y.field_74336_f = bobbingBefore;
        mc.field_71474_y.field_74352_v = vsyncBefore;
        mc.field_71474_y.field_74350_i = framerateBefore;
        if (encoder != null) {
            encoder.shutdown();
        }
    }

    static void frameStart() {
        long now = GameClock.nanos();
        Minecraft mc = Minecraft.func_71410_x();
        if (capture != null && phase == Phase.RECORD) {
            capture.frameStart(now);
        }
        if (clip != null && (phase == Phase.WARMUP || phase == Phase.RECORD) && mc.field_71439_g != null) {
            WebsiteClips.clip.scene.frame(mc, (double)(now - recStartNanos) / 1.0E9);
        }
    }

    static void frameEnd() {
        if (capture != null && phase == Phase.RECORD) {
            capture.frameEnd();
        }
    }

    private static void stand(Minecraft mc, double x, double y, double z, float yaw, float pitch, boolean fly) {
        EntityPlayerSP p = mc.field_71439_g;
        if (p.field_71075_bZ.field_75100_b != fly) {
            p.field_71075_bZ.field_75100_b = fly;
            p.func_71016_p();
        }
        p.field_70179_y = 0.0;
        p.field_70181_x = 0.0;
        p.field_70159_w = 0.0;
        SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.3f %.3f %.3f %.2f %.2f", x, y, z, Float.valueOf(yaw), Float.valueOf(pitch)));
        SelfTest.aim(mc, yaw, pitch);
    }

    private static void standLooking(Minecraft mc, double x, double y, double z, boolean fly, double tx, double ty, double tz) {
        double dx = tx - x;
        double dy = ty - (y + 1.62);
        double dz = tz - z;
        float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float)(-(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));
        WebsiteClips.stand(mc, x, y, z, yaw, pitch, fly);
    }

    private static void dummyAt(Minecraft mc, double x, double z, float facing) {
        if (TestDummy.get() == null) {
            TestDummy.spawnQuietly(mc);
        }
        TestDummy.place(x, 4.0, z, facing);
    }

    private static void releaseUseKey(Minecraft mc) {
        KeyBinding.func_74510_a((int)mc.field_71474_y.field_74313_G.func_151463_i(), (boolean)false);
    }

    private static void list() {
        CLIPS.clear();
        String only = System.getProperty("furiahsvisuals.clips.only", "").trim();
        ArrayList<String> wanted = new ArrayList<String>();
        for (String w : only.split(",")) {
            if (w.trim().isEmpty()) continue;
            wanted.add(w.trim().toLowerCase(Locale.ROOT));
        }
        for (Module m : FuriahsVisuals.instance.getModules().getModules()) {
            String sec = WebKeys.section(m);
            Scene scene = WebsiteClips.sceneFor(sec);
            if (scene == null) continue;
            for (WebStyles.Card c : WebStyles.cards(m)) {
                if (scene.skips(c)) {
                    for (String ext : new String[]{".webm", ".mp4", ".jpg"}) {
                        new File(media, sec + "/" + c.id + ext).delete();
                    }
                    continue;
                }
                if (!wanted.isEmpty() && !wanted.contains(sec) && !wanted.contains(sec + "/" + c.id)) continue;
                CLIPS.add(new Clip(m, sec, c, scene));
            }
        }
        SelfTest.report("clips: " + CLIPS.size() + " cards to record" + (only.isEmpty() ? "" : " (-Pclips=" + only + ")"));
    }

    private static Scene sceneFor(String section) {
        if (section.equals("target-aura")) {
            return new AuraScene();
        }
        if (section.equals("hit-effect")) {
            return new HitScene();
        }
        if (section.equals("kill-effects")) {
            return new KillScene();
        }
        if (section.equals("landing-impact")) {
            return new LandingScene();
        }
        if (section.equals("trails")) {
            return new TrailsScene();
        }
        if (section.equals("weapons")) {
            return new WeaponsScene();
        }
        if (section.equals("ambience")) {
            return new AmbienceScene();
        }
        if (section.equals("dynamic-skies")) {
            return new SkyScene();
        }
        if (section.equals("motion-blur")) {
            return new MotionBlurScene();
        }
        return null;
    }

    private static MiscModule misc() {
        return (MiscModule)FuriahsVisuals.instance.getModules().get("misc");
    }

    private static void problem(String p) {
        PROBLEMS.add(p);
        FuriahsVisuals.LOG.warn("[SelfTest] clips problem: {}", new Object[]{p});
    }

    private static String ffmpegVersion(String exe) {
        try {
            Process p = new ProcessBuilder(exe, "-hide_banner", "-version").redirectErrorStream(true).start();
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8));
            String first = r.readLine();
            while (r.readLine() != null) {
            }
            return p.waitFor() == 0 && first != null ? first.trim() : null;
        }
        catch (IOException e) {
            return null;
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    private static void empty(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (!f.isFile()) continue;
                f.delete();
            }
        }
        dir.mkdirs();
    }

    private static double halfUp(double s) {
        return Math.ceil(s * 2.0) / 2.0;
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public static final class Hider {
        @SubscribeEvent
        public void hud(RenderGameOverlayEvent.Pre event) {
            if (event.type == RenderGameOverlayEvent.ElementType.ALL) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent(priority=EventPriority.HIGHEST)
        public void hand(RenderHandEvent event) {
            if (!showHand) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public void names(RenderLivingEvent.Specials.Pre<?> event) {
            event.setCanceled(true);
        }
    }

    private static final class MotionBlurScene
    extends DummyScene {
        private MotionBlurScene() {
        }

        @Override
        int prepare(Minecraft mc, int n) {
            this.poster = 2.0;
            return super.prepare(mc, n);
        }

        @Override
        void frame(Minecraft mc, double t) {
            SelfTest.aim(mc, (float)(50.0 * Math.sin(Math.PI * 2 * t / (this.loop / 2.0))), 6.0f);
        }
    }

    private static final class SkyScene
    extends Scene {
        private static final float PITCH = -24.0f;

        private SkyScene() {
        }

        @Override
        void section(Minecraft mc) {
            TestDummy.remove(mc, false);
            SelfTest.command(mc, "/time set 18000");
            WebsiteClips.stand(mc, 0.5, 4.0, 0.5, 180.0f, -24.0f, false);
        }

        @Override
        boolean skips(WebStyles.Card c) {
            return c.choice == SkyStyle.CUSTOM_IMAGE;
        }

        @Override
        int prepare(Minecraft mc, int n) {
            if (n == 0) {
                WebStyles.select(this.m, this.card);
                float fade = ((SkyModule)this.m).of((SkyStyle)((SkyStyle)this.card.choice)).fadeIn.getFloat();
                return Math.max(10, Math.round((fade + 0.5f) * 20.0f));
            }
            return -1;
        }

        @Override
        int warmup() {
            return 20;
        }

        @Override
        void frame(Minecraft mc, double t) {
            SelfTest.aim(mc, 180.0f + (float)(8.0 * Math.sin(Math.PI * 2 * t / this.loop)), -24.0f);
        }

        @Override
        void leave(Minecraft mc) {
            SelfTest.command(mc, "/time set 6000");
        }
    }

    private static final class AmbienceScene
    extends Scene {
        private float pitch;

        private AmbienceScene() {
        }

        @Override
        void section(Minecraft mc) {
            TestDummy.remove(mc, false);
            WebsiteClips.stand(mc, 0.5, 4.0, 0.5, 0.0f, -4.0f, false);
        }

        @Override
        int prepare(Minecraft mc, int n) {
            if (n == 0) {
                AmbientStyle s = (AmbientStyle)this.card.choice;
                SelfTest.command(mc, "/time set " + (AmbienceSelfTest.nightOnly(s) ? 18000 : 6000));
                this.pitch = s == AmbientStyle.AURORA ? -28.0f : (s == AmbientStyle.GROUND_MIST ? 8.0f : -4.0f);
            }
            return super.prepare(mc, n);
        }

        @Override
        int warmup() {
            return 100;
        }

        @Override
        void frame(Minecraft mc, double t) {
            SelfTest.aim(mc, (float)(6.0 * Math.sin(Math.PI * 2 * t / this.loop)), this.pitch);
        }

        @Override
        void leave(Minecraft mc) {
            SelfTest.command(mc, "/time set 6000");
        }
    }

    private static final class WeaponsScene
    extends Scene {
        private WeaponDef def;
        private boolean bow;
        private int state;
        private long probeAt;
        private int[] swings = new int[0];
        private int[] draws = new int[0];
        private int[] releases = new int[0];
        private int inspectAt = -1;

        private WeaponsScene() {
        }

        @Override
        void section(Minecraft mc) {
            ((WeaponsModule)this.m).resetForTest();
            TestDummy.remove(mc, false);
            SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.0 minecraft:diamond_sword");
            SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.1 minecraft:bow");
            SelfTest.command(mc, "/replaceitem entity @p slot.inventory.0 minecraft:arrow 64");
            WebsiteClips.stand(mc, 0.5, 4.0, 0.5, 0.0f, 10.0f, false);
        }

        @Override
        boolean hand() {
            return true;
        }

        @Override
        int prepare(Minecraft mc, int n) {
            WeaponsModule w = (WeaponsModule)this.m;
            if (n == 0) {
                this.def = null;
                for (WeaponDef d : w.cardWeapons()) {
                    if (!d.id.equals(this.card.weapon)) continue;
                    this.def = d;
                }
                if (this.def == null) {
                    throw new IllegalStateException("no weapon " + this.card.weapon);
                }
                this.bow = this.def.isBow();
                WebsiteClips.releaseUseKey(mc);
                if (this.bow) {
                    w.bowRuleForTest(this.def.id);
                } else {
                    w.ruleWeaponForTest(this.def.id);
                }
                mc.field_71439_g.field_71071_by.field_70461_c = this.bow ? 1 : 0;
                this.state = 1;
                return 2;
            }
            if (this.state == 1) {
                if (!w.readyForTest(this.def.id)) {
                    return 2;
                }
                this.state = 2;
                return 30;
            }
            if (this.state == 2) {
                this.swings = new int[0];
                this.draws = new int[0];
                this.releases = new int[0];
                this.inspectAt = -1;
                this.loop = 4.0;
                this.state = 4;
                if (this.bow) {
                    this.draws = new int[]{13, 50};
                    this.releases = new int[]{38, 75};
                    this.poster = 1.7;
                    return -1;
                }
                this.poster = 0.55;
                if (this.def.inspects.isEmpty() || !w.inspectForTest("#0")) {
                    this.swings = new int[]{13, 21, 29, 53, 61};
                    return -1;
                }
                this.probeAt = GameClock.millis();
                this.state = 3;
                return 2;
            }
            if (this.state == 3) {
                if (w.inspectingForTest() && GameClock.millis() - this.probeAt < 8000L) {
                    return 1;
                }
                double d = (double)(GameClock.millis() - this.probeAt) / 1000.0;
                this.swings = new int[]{13, 23};
                this.inspectAt = 33;
                this.loop = WebsiteClips.clamp(WebsiteClips.halfUp(1.65 + d + 0.35), 4.0, 5.0);
                this.state = 4;
                return 20;
            }
            return -1;
        }

        @Override
        int warmup() {
            return 10;
        }

        @Override
        void tick(Minecraft mc, int rec) {
            WeaponsModule w = (WeaponsModule)this.m;
            for (int s : this.swings) {
                if (rec != s) continue;
                w.swingForTest();
            }
            if (rec == this.inspectAt) {
                w.inspectForTest("#0");
            }
            int code = mc.field_71474_y.field_74313_G.func_151463_i();
            for (int s : this.draws) {
                if (rec != s) continue;
                KeyBinding.func_74510_a((int)code, (boolean)true);
                KeyBinding.func_74507_a((int)code);
            }
            for (int s : this.releases) {
                if (rec != s) continue;
                KeyBinding.func_74510_a((int)code, (boolean)false);
            }
        }

        @Override
        void after(Minecraft mc) {
            WebsiteClips.releaseUseKey(mc);
            SelfTest.command(mc, "/kill @e[type=Arrow]");
        }
    }

    private static final class TrailsScene
    extends Scene {
        private static final double R = 3.565070725258456;
        private static final double CX = 0.5;
        private static final double CZ = 6.5;

        private TrailsScene() {
        }

        @Override
        void section(Minecraft mc) {
            ((TrailsModule)this.m).showFor.set(TrailsModule.ShowFor.ALL);
            WebsiteClips.dummyAt(mc, -3.065070725258456, 6.5, 0.0f);
            TestDummy.runAround(0.5, 6.5, 3.565070725258456, Long.MAX_VALUE, false);
            WebsiteClips.standLooking(mc, 0.5, 6.0, -0.5, true, 0.5, 4.8, 6.5);
        }

        @Override
        float fov() {
            return 60.0f;
        }

        @Override
        int warmup() {
            return 80;
        }

        @Override
        void leave(Minecraft mc) {
            TestDummy.remove(mc, false);
        }
    }

    private static final class LandingScene
    extends Scene {
        private LandingScene() {
        }

        @Override
        void section(Minecraft mc) {
            ((LandingImpactModule)this.m).showFor.set(LandingImpactModule.ShowFor.ALL_PLAYERS);
            WebsiteClips.dummyAt(mc, 0.5, 3.5, 180.0f);
            TestDummy.setJumping(true);
            WebsiteClips.standLooking(mc, 0.5, 5.0, -0.5, true, 0.5, 4.5, 3.5);
            this.poster = 1.3;
        }

        @Override
        int prepare(Minecraft mc, int n) {
            this.poster = 1.3;
            return super.prepare(mc, n);
        }

        @Override
        int warmup() {
            return 40;
        }

        @Override
        boolean ready(Minecraft mc) {
            return TestDummy.ticksForTest() % 40 == 32;
        }

        @Override
        float fov() {
            return 60.0f;
        }

        @Override
        void leave(Minecraft mc) {
            TestDummy.setJumping(false);
        }
    }

    private static final class KillScene
    extends DummyScene {
        private long killedAt;
        private boolean started;

        private KillScene() {
        }

        @Override
        int prepare(Minecraft mc, int n) {
            KillEffectsModule k = (KillEffectsModule)this.m;
            if (n == 0) {
                WebStyles.select(this.m, this.card);
                this.m.onWorldChange();
                if (TestDummy.get() == null) {
                    WebsiteClips.dummyAt(mc, 0.5, 3.5, 180.0f);
                }
                return 10;
            }
            if (n == 1) {
                TestDummy.respawnAfterForTest(60000L);
                k.testKill(mc, false);
                this.killedAt = Math.max(1L, GameClock.millis());
                this.started = false;
                return 1;
            }
            long since = GameClock.millis() - this.killedAt;
            if (this.killedAt != 0L) {
                boolean running = !k.getEffectsForTest().isEmpty();
                this.started |= running;
                if ((running || !this.started && since < 1500L) && since < 9000L) {
                    return 1;
                }
                double d = (double)since / 1000.0;
                if (!this.started) {
                    WebsiteClips.problem(this.card.id + ": the kill showed no effect");
                }
                this.loop = WebsiteClips.clamp(WebsiteClips.halfUp(0.65 + d + 0.6), 4.0, 5.0);
                this.poster = 0.65 + Math.min(d, this.loop - 1.0) * 0.35;
                TestDummy.respawnAfterForTest((long)(Math.min(d + 0.15, this.loop - 0.85) * 1000.0));
                TestDummy.respawnNowForTest();
                this.killedAt = 0L;
                return 20;
            }
            return TestDummy.get() == null ? 2 : -1;
        }

        @Override
        int warmup() {
            return 10;
        }

        @Override
        void tick(Minecraft mc, int rec) {
            if (rec == 13) {
                ((KillEffectsModule)this.m).testKill(mc, false);
            }
        }

        @Override
        void after(Minecraft mc) {
            if (TestDummy.isDead()) {
                TestDummy.respawnNowForTest();
            }
        }
    }

    private static final class HitScene
    extends DummyScene {
        private int period = 20;

        private HitScene() {
        }

        @Override
        int prepare(Minecraft mc, int n) {
            int w = super.prepare(mc, n);
            if (n == 0) {
                float base = ((HitEffectModule)this.m).getStyle((HitStyle)this.card.choice).baseSeconds();
                this.period = base > 1.05f ? 40 : 20;
                this.poster = 0.65 + (double)base * 0.3;
            }
            return w;
        }

        @Override
        int warmup() {
            return this.period * 2;
        }

        @Override
        void tick(Minecraft mc, int rec) {
            if (Math.floorMod(rec - 13, this.period) == 0) {
                ((HitEffectModule)this.m).playTest(mc);
                EntityOtherPlayerMP d = TestDummy.get();
                if (d != null) {
                    d.field_70737_aN = 10;
                    d.field_70738_aO = 10;
                    d.field_70739_aP = 0.0f;
                }
            }
        }
    }

    private static final class AuraScene
    extends DummyScene {
        private AuraScene() {
        }

        @Override
        int warmup() {
            return 50;
        }
    }

    private static abstract class DummyScene
    extends Scene {
        private DummyScene() {
        }

        @Override
        void section(Minecraft mc) {
            WebsiteClips.dummyAt(mc, 0.5, 3.5, 180.0f);
            WebsiteClips.standLooking(mc, 0.5, 4.0, 0.5, false, 0.5, 5.15, 3.5);
        }

        @Override
        float fov() {
            return 60.0f;
        }
    }

    private static abstract class Scene {
        Module m;
        WebStyles.Card card;
        double loop = 4.0;
        double poster = 2.5;

        private Scene() {
        }

        void section(Minecraft mc) {
        }

        boolean skips(WebStyles.Card c) {
            return false;
        }

        int prepare(Minecraft mc, int n) {
            if (n == 0) {
                WebStyles.select(this.m, this.card);
                this.m.onWorldChange();
                return 10;
            }
            return -1;
        }

        int warmup() {
            return 40;
        }

        boolean ready(Minecraft mc) {
            return true;
        }

        void tick(Minecraft mc, int rec) {
        }

        void frame(Minecraft mc, double t) {
        }

        boolean hand() {
            return false;
        }

        float fov() {
            return 70.0f;
        }

        void after(Minecraft mc) {
        }

        void leave(Minecraft mc) {
        }
    }

    private static final class Clip {
        final Module module;
        final String section;
        final WebStyles.Card card;
        final Scene scene;
        Future<ClipEncoder.Result> result;
        ClipCapture capture;
        String problem;
        int repeated;
        double loop;

        Clip(Module module, String section, WebStyles.Card card, Scene scene) {
            this.module = module;
            this.section = section;
            this.card = card;
            this.scene = scene;
        }

        String name() {
            return this.section + "/" + this.card.id;
        }
    }

    private static enum Phase {
        INIT,
        STAGE,
        SKIN,
        NEXT,
        PREPARE,
        WARMUP,
        RECORD,
        DRAIN;

    }
}


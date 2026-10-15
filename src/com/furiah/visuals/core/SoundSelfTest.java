/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.audio.SoundCategory
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.resources.IResource
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.input.Keyboard
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GlowSelfTest;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.widget.CardsWidget;
import com.furiah.visuals.gui.widget.SegmentedWidget;
import com.furiah.visuals.gui.widget.SliderWidget;
import com.furiah.visuals.gui.widget.ToggleWidget;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.discord.DiscordEvent;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import com.furiah.visuals.sound.SoundSettings;
import com.furiah.visuals.sound.SoundTheme;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

final class SoundSelfTest {
    private static int step;
    private static int ticks;
    private static SliderWidget slider;
    private static float masterBefore;

    private SoundSelfTest() {
    }

    private static WaterMarkModule wm() {
        return FuriahsVisuals.instance.getWaterMark();
    }

    private static SoundSettings sounds() {
        return FuriahsVisuals.instance.getSounds();
    }

    private static void report(String line) {
        SelfTest.report("Sounds: " + line);
    }

    private static String played() {
        List<String> p = ModSounds.playedForTest();
        return p.isEmpty() ? "(silent)" : p.toString();
    }

    private static BooleanSetting wmBool(String id) {
        for (Setting s : SoundSelfTest.wm().getSettings()) {
            if (!s.getId().equals(id)) continue;
            return (BooleanSetting)s;
        }
        throw new IllegalArgumentException("no WaterMark setting " + id);
    }

    private static SliderSetting wmSlider(String id) {
        for (Setting s : SoundSelfTest.wm().getSettings()) {
            if (!s.getId().equals(id)) continue;
            return (SliderSetting)s;
        }
        throw new IllegalArgumentException("no WaterMark setting " + id);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static int channels(Minecraft mc, String path) {
        int n;
        IResource r = mc.func_110442_L().func_110536_a(new ResourceLocation("furiahsvisuals", path));
        InputStream in = r.func_110527_b();
        try {
            int n2;
            int k;
            byte[] head = new byte[64];
            for (n2 = 0; n2 < head.length && (k = in.read(head, n2, head.length - n2)) > 0; n2 += k) {
            }
            n = n2 > 39 && head[29] == 118 ? head[39] : -1;
        }
        catch (Throwable throwable) {
            try {
                in.close();
                throw throwable;
            }
            catch (Exception e) {
                return -2;
            }
        }
        in.close();
        return n;
    }

    private static int untilSound(int max) {
        if (ModSounds.playedCountForTest() == 0 && ticks < max) {
            ++ticks;
            --step;
            return 1;
        }
        ticks = 0;
        return -2;
    }

    static int step(Minecraft mc) {
        int w = SoundSelfTest.stepInner(mc);
        return w == -2 ? 1 : w;
    }

    /*
     * WARNING - void declaration
     */
    private static int stepInner(Minecraft mc) {
        WaterMarkModule wm = SoundSelfTest.wm();
        switch (step++) {
            case 0: {
                GlowSelfTest.resize(mc, 1920, 1080);
                mc.func_147108_a(null);
                mc.field_71474_y.field_74319_N = false;
                SelfTest.calm(mc);
                for (Setting setting : SoundSelfTest.sounds().all()) {
                    setting.reset();
                }
                wm.setEnabled(true);
                for (String string : new String[]{"islandSounds", "islandVolume", "soundDm", "soundVoice", "soundMentions", "soundKill", "soundStreak", "soundNowPlaying", "soundOther", "soundClicks", "soundWhoosh", "notifications"}) {
                    for (Setting s : wm.getSettings()) {
                        if (!s.getId().equals(string)) continue;
                        s.reset();
                    }
                }
                SoundSelfTest.wmSlider("notifyDuration").set(1.0);
                masterBefore = mc.field_71474_y.func_151438_a(SoundCategory.MASTER);
                if (masterBefore <= 0.0f) {
                    mc.field_71474_y.func_151439_a(SoundCategory.MASTER, 1.0f);
                }
                ModSounds.recordForTest(true);
                ModSounds.resetSpamGuardForTest();
                int events = 0;
                int stereo = 0;
                int total = 0;
                for (SoundTheme theme : SoundTheme.values()) {
                    ArrayList<String> files = new ArrayList<String>();
                    for (Sfx sfx : Sfx.values()) {
                        if (sfx.isOptional()) continue;
                        files.add(sfx.file());
                    }
                    if (theme == SoundTheme.CREAMY) {
                        files.addAll(Arrays.asList("key_1", "key_2", "key_3", "key_4", "key_5", "key_6", "key_space", "key_enter", "key_backspace", "key_up_1", "key_up_2", "key_up_3"));
                    }
                    for (String file : files) {
                        ++total;
                        if (mc.func_147118_V().func_147680_a(new ResourceLocation("furiahsvisuals", theme.dir() + "." + file)) != null) {
                            ++events;
                        }
                        if (SoundSelfTest.channels(mc, "sounds/" + theme.dir() + "/" + file + ".ogg") != 2) continue;
                        ++stereo;
                    }
                }
                SoundSelfTest.report(total + " sounds: " + events + " known to the game (sounds.json), " + stereo + " stereo files; mute key '" + Keybinds.muteSounds.func_151464_g() + "' on " + Keyboard.getKeyName((int)Keybinds.muteSounds.func_151463_i()));
                return 10;
            }
            case 1: {
                MenuMemory.forget();
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 25;
            }
            case 2: {
                SoundSelfTest.report("menu opened: " + SoundSelfTest.played());
                FuriahScreen s = SelfTest.screen(mc);
                float[] row = s.navRowForTest("glow");
                s.clickForTest(row[0], row[1]);
                SoundSelfTest.report("a section in the sidebar: " + SoundSelfTest.played());
                s.clickForTest(row[0], row[1]);
                SoundSelfTest.report("the same section again: " + SoundSelfTest.played());
                ModSounds.resetSpamGuardForTest();
                float[] pinned = s.pinnedForTest();
                s.clickForTest(pinned[0] + pinned[2] / 2.0f, pinned[1] + pinned[3] / 2.0f);
                SoundSelfTest.report("Settings: " + SoundSelfTest.played() + " (page " + s.pageForTest() + ")");
                return 15;
            }
            case 3: {
                FuriahScreen s = SelfTest.screen(mc);
                s.searchForTest("sfx");
                SoundSelfTest.report("Settings page, search 'sfx': " + s.searchResultsForTest().size() + " results; 'mute': " + SoundSelfTest.count(s, "mute") + "; 'volume': " + SoundSelfTest.count(s, "volume"));
                s.searchForTest("");
                SelfTest.screenshot(mc, "sounds_1_settings_page");
                return 5;
            }
            case 4: {
                FuriahScreen s = SelfTest.screen(mc);
                s.scrollSettingsForTest(420.0f);
                return 20;
            }
            case 5: {
                SelfTest.screenshot(mc, "sounds_2_sounds_block");
                SoundSelfTest.sounds().theme.getPreview().run();
                SoundSelfTest.report("\u25b6 Sound Theme: " + SoundSelfTest.played());
                SoundSelfTest.sounds().hover.getPreview().run();
                SoundSelfTest.report("\u25b6 Hover Sounds (off, but \u25b6 plays it): " + SoundSelfTest.played());
                ToggleWidget toggle = new ToggleWidget(SoundSelfTest.sounds().typing);
                toggle.x = 0.0f;
                toggle.y = 0.0f;
                toggle.w = 300.0f;
                toggle.mouseDown(150.0f, 10.0f, 0);
                String on = SoundSelfTest.played();
                toggle.mouseDown(150.0f, 10.0f, 0);
                SoundSelfTest.report("a switch on: " + on + ", off: " + SoundSelfTest.played());
                slider = new SliderWidget(SoundSelfTest.sounds().volume);
                SoundSelfTest.slider.x = 0.0f;
                SoundSelfTest.slider.y = 0.0f;
                SoundSelfTest.slider.w = 200.0f;
                slider.mouseDown(20.0f, 25.0f, 0);
                for (int i = 0; i < 10; ++i) {
                    slider.mouseDrag(22.0f + (float)i * 2.0f, 25.0f);
                }
                SoundSelfTest.report("a slider pressed at 10% and dragged 10 times at once: " + SoundSelfTest.played() + " (ticks at most 20 a second)");
                return 3;
            }
            case 6: {
                slider.mouseDrag(180.0f, 25.0f);
                String high = SoundSelfTest.played();
                slider.mouseUp(180.0f, 25.0f);
                SoundSelfTest.report("dragged on to 90%: " + high + " (higher), released: " + SoundSelfTest.played());
                SoundSelfTest.sounds().volume.reset();
                TargetAuraModule aura = (TargetAuraModule)FuriahsVisuals.instance.getModules().get("target_aura");
                CardsWidget cards = new CardsWidget(aura, aura.effect);
                cards.x = 0.0f;
                cards.y = 0.0f;
                cards.w = 320.0f;
                int n = aura.effect.getIndex();
                cards.mouseDown(170.0f, 10.0f, 0);
                SoundSelfTest.report("a style card: " + SoundSelfTest.played());
                aura.effect.setIndex(n);
                SegmentedWidget seg = new SegmentedWidget(SoundSelfTest.sounds().theme);
                seg.x = 0.0f;
                seg.y = 0.0f;
                seg.w = 420.0f;
                seg.mouseDown(419.0f, 14.0f, 0);
                SoundSelfTest.report("a segmented pick (the last, Creamy): " + SoundSelfTest.played() + ", the theme now " + SoundSelfTest.sounds().theme.get());
                SoundSelfTest.sounds().theme.reset();
                ModSounds.resetSpamGuardForTest();
                for (int i = 0; i < 10; ++i) {
                    ModSounds.gui(Sfx.CLICK);
                }
                SoundSelfTest.report("ten clicks at once: " + SoundSelfTest.played() + " (one sound per 40 ms)");
                ModSounds.hover();
                String hoverOff = SoundSelfTest.played();
                SoundSelfTest.sounds().hover.set(true);
                ModSounds.resetSpamGuardForTest();
                ModSounds.hover();
                SoundSelfTest.report("hover off: " + hoverOff + ", on: " + SoundSelfTest.played());
                SoundSelfTest.sounds().hover.reset();
                ModSounds.key();
                String keyOff = SoundSelfTest.played();
                SoundSelfTest.sounds().typing.set(true);
                ModSounds.key();
                SoundSelfTest.report("typing off: " + keyOff + ", on: " + SoundSelfTest.played());
                for (SoundTheme theme : new SoundTheme[]{SoundTheme.CREAMY, SoundTheme.SOFT}) {
                    SoundSelfTest.sounds().theme.set(theme);
                    StringBuilder letters = new StringBuilder();
                    String last = null;
                    int repeats = 0;
                    TreeSet<String> kinds = new TreeSet<String>();
                    for (int i = 0; i < 24; ++i) {
                        ModSounds.resetSpamGuardForTest();
                        ModSounds.keyEvent(30);
                        ModSounds.key();
                        String p = SoundSelfTest.played();
                        String file = p.substring(1, p.indexOf(32));
                        if (file.equals(last)) {
                            ++repeats;
                        }
                        last = file;
                        kinds.add(file);
                        if (i >= 8) continue;
                        letters.append(file.substring(file.indexOf(46) + 1)).append(' ');
                    }
                    StringBuilder special = new StringBuilder();
                    for (Object code : (String)new int[]{57, 28, 14}) {
                        ModSounds.resetSpamGuardForTest();
                        ModSounds.keyEvent((int)code);
                        ModSounds.key();
                        special.append(Keyboard.getKeyName((int)code)).append(' ').append(SoundSelfTest.played()).append("; ");
                    }
                    StringBuilder ups = new StringBuilder();
                    for (int i = 0; i < 6; ++i) {
                        ModSounds.resetSpamGuardForTest();
                        ModSounds.keyUp(30);
                        String p = SoundSelfTest.played();
                        ups.append(p.equals("(silent)") ? "-" : p.substring(p.indexOf(46) + 1, p.indexOf(32))).append(' ');
                    }
                    ModSounds.keyEvent(0);
                    SoundSelfTest.report(theme.displayName() + " typing: 24 letters used " + kinds.size() + " sounds, the same twice in a row " + repeats + " times (" + letters + "...); " + special + "releases: " + ups);
                }
                SoundSelfTest.sounds().theme.reset();
                SoundSelfTest.sounds().typing.reset();
                return 3;
            }
            case 7: {
                FuriahScreen s = SelfTest.screen(mc);
                s.selectModuleForTest("glow");
                s.searchForTest("opac");
                String some = SoundSelfTest.played();
                s.searchForTest("opaczzq");
                String none = SoundSelfTest.played();
                s.searchForTest("opaczzqq");
                SoundSelfTest.report("search 'opac' (results): " + some + ", 'opaczzq' (none): " + none + ", 'opaczzqq' (still none): " + SoundSelfTest.played());
                s.searchForTest("");
                String string = s.createPresetForTest("");
                SoundSelfTest.report("a preset with no name: " + SoundSelfTest.played() + " \"" + string + "\"");
                String ok = s.createPresetForTest("Sound Test");
                SoundSelfTest.report("a preset saved: " + SoundSelfTest.played() + " \"" + ok + "\"");
                PresetManager presets = FuriahsVisuals.instance.getPresets();
                PresetManager.Preset p = presets.find("Sound Test");
                if (p != null) {
                    presets.delete(p);
                }
                s.selectModuleForTest("dynamic_skies");
                s.searchForTest("react to music");
                return 10;
            }
            case 8: {
                FuriahScreen s = SelfTest.screen(mc);
                boolean clicked = s.clickResultForTest("React to Music");
                SoundSelfTest.report("React to Music, greyed (the WaterMark's Audio module is off), clicked " + clicked + ": " + SoundSelfTest.played());
                s.searchForTest("");
                return 5;
            }
            case 9: {
                FuriahScreen s = SelfTest.screen(mc);
                s.keyForTest('\u0000', 1, false);
                SoundSelfTest.report("Esc: " + SoundSelfTest.played() + " (closing " + s.closingForTest() + ")");
                return 20;
            }
            case 10: {
                wm.clearNoticesForTest();
                ModSounds.playedForTest();
                wm.discordEventForTest(new DiscordEvent(DiscordEvent.Kind.DM, "Alex", "are you on tonight?", "1", ""));
                return 1;
            }
            case 11: {
                if (SoundSelfTest.untilSound(40) == 1) {
                    return 1;
                }
                SoundSelfTest.report("a DM: " + SoundSelfTest.played() + " \"" + wm.currentNoticeForTest() + "\"");
                wm.clearNoticesForTest();
                SoundSelfTest.wmBool("discordMentions").set(true);
                wm.discordEventForTest(new DiscordEvent(DiscordEvent.Kind.MENTION, "Alex", "@you ready?", "2", "#general"));
                return 1;
            }
            case 12: {
                if (SoundSelfTest.untilSound(40) == 1) {
                    return 1;
                }
                SoundSelfTest.report("a mention: " + SoundSelfTest.played());
                SoundSelfTest.wmBool("discordMentions").reset();
                wm.clearNoticesForTest();
                wm.discordEventForTest(new DiscordEvent(DiscordEvent.Kind.JOIN, "Alex", "", null, ""));
                return 1;
            }
            case 13: {
                if (SoundSelfTest.untilSound(40) == 1) {
                    return 1;
                }
                SoundSelfTest.report("someone joins: " + SoundSelfTest.played());
                wm.clearNoticesForTest();
                wm.discordEventForTest(new DiscordEvent(DiscordEvent.Kind.LEAVE, "Alex", "", null, ""));
                return 1;
            }
            case 14: {
                if (SoundSelfTest.untilSound(40) == 1) {
                    return 1;
                }
                SoundSelfTest.report("someone leaves: " + SoundSelfTest.played());
                wm.clearNoticesForTest();
                wm.noticeForTest("source", "Audio source: Chrome", false);
                return 1;
            }
            case 15: {
                if (SoundSelfTest.untilSound(40) == 1) {
                    return 1;
                }
                SoundSelfTest.report("the audio source changing by itself: " + SoundSelfTest.played());
                wm.clearNoticesForTest();
                wm.noticeForTest("source", "Audio source: Spotify", true);
                return 20;
            }
            case 16: {
                SoundSelfTest.report("the audio source switched with the badge: " + SoundSelfTest.played());
                wm.clearNoticesForTest();
                SoundSelfTest.wmBool("notifyTrack").set(true);
                wm.noticeForTest("track", "A song  \u2014  An artist", false);
                return 20;
            }
            case 17: {
                SoundSelfTest.report("a new song (Now Playing off): " + SoundSelfTest.played());
                SoundSelfTest.wmBool("soundNowPlaying").set(true);
                wm.clearNoticesForTest();
                wm.noticeForTest("track", "Another song  \u2014  An artist", false);
                return 1;
            }
            case 18: {
                if (SoundSelfTest.untilSound(40) == 1) {
                    return 1;
                }
                SoundSelfTest.report("a new song (Now Playing on): " + SoundSelfTest.played());
                SoundSelfTest.wmBool("soundNowPlaying").reset();
                SoundSelfTest.wmBool("notifyTrack").reset();
                wm.clearNoticesForTest();
                wm.noticeForTest("section", "Hit Effect enabled", false);
                return 10;
            }
            case 19: {
                SoundSelfTest.report("a section switched (your own change): " + SoundSelfTest.played() + " \"" + wm.currentNoticeForTest() + "\" shown");
                wm.clearNoticesForTest();
                Combat.fightForTest(true);
                for (int i = 1; i <= 3; ++i) {
                    wm.discordEventForTest(new DiscordEvent(DiscordEvent.Kind.DM, "Alex", "message " + i, "1", ""));
                }
                return 10;
            }
            case 20: {
                SoundSelfTest.report("three DMs during a fight: " + SoundSelfTest.played() + ", waiting " + wm.heldNoticesForTest());
                Combat.fightForTest(false);
                return 80;
            }
            case 21: {
                SoundSelfTest.report("the fight over, all three shown: " + SoundSelfTest.played());
                wm.clearNoticesForTest();
                wm.noticeForTest("source", "Audio source: Chrome", false);
                return 3;
            }
            case 22: {
                wm.postKill("Steve", 1);
                String k1 = SoundSelfTest.played();
                SoundSelfTest.report("a kill while another notice shows: " + k1 + ", on the island \"" + wm.currentNoticeForTest() + "\"");
                ModSounds.resetSpamGuardForTest();
                wm.postKill("Alex  \u00d72", 2);
                String k2 = SoundSelfTest.played();
                ModSounds.resetSpamGuardForTest();
                wm.postKill("Alex  \u00d73", 3);
                String k3 = SoundSelfTest.played();
                ModSounds.resetSpamGuardForTest();
                wm.postKill("Alex  \u00d75", 5);
                String string = SoundSelfTest.played();
                ModSounds.resetSpamGuardForTest();
                wm.postKill("Alex  \u00d77", 7);
                SoundSelfTest.report("a streak: \u00d72 " + k2 + ", \u00d73 " + k3 + ", \u00d75 " + string + ", \u00d77 " + SoundSelfTest.played() + " (capped at \u00d75)");
                SoundSelfTest.wmBool("soundStreak").set(false);
                ModSounds.resetSpamGuardForTest();
                wm.postKill("Alex  \u00d74", 4);
                SoundSelfTest.report("Streak Pitch Rise off, \u00d74: " + SoundSelfTest.played());
                SoundSelfTest.wmBool("soundStreak").reset();
                SoundSelfTest.wmBool("soundKill").set(false);
                ModSounds.resetSpamGuardForTest();
                wm.postKill("Steve", 1);
                SoundSelfTest.report("Kill Notification's sound off: " + SoundSelfTest.played());
                SoundSelfTest.wmBool("soundKill").reset();
                SoundSelfTest.wmBool("soundDm").set(false);
                wm.clearNoticesForTest();
                wm.discordEventForTest(new DiscordEvent(DiscordEvent.Kind.DM, "Alex", "hi", "1", ""));
                return 20;
            }
            case 23: {
                SoundSelfTest.report("a DM with Discord DM's sound off: " + SoundSelfTest.played());
                wm.sampleForTest("dm", 1);
                SoundSelfTest.report("its \u25b6 anyway: " + SoundSelfTest.played() + " \"" + wm.currentNoticeForTest() + "\"");
                SoundSelfTest.wmBool("soundDm").reset();
                SoundSelfTest.wmBool("islandSounds").set(false);
                wm.clearNoticesForTest();
                wm.discordEventForTest(new DiscordEvent(DiscordEvent.Kind.DM, "Alex", "hi again", "1", ""));
                return 20;
            }
            case 24: {
                SoundSelfTest.report("a DM with Island Sounds off: " + SoundSelfTest.played());
                SoundSelfTest.wmBool("islandSounds").reset();
                wm.clearNoticesForTest();
                wm.quickSettingsClickForTest(0);
                return 8;
            }
            case 25: {
                SoundSelfTest.report("a section chip in the quick settings: " + SoundSelfTest.played() + " (one sound), then notice \"" + wm.currentNoticeForTest() + "\"");
                wm.quickSettingsClickForTest(0);
                ModSounds.playedForTest();
                wm.clearNoticesForTest();
                wm.quickSettingsClickForTest(-1);
                return 8;
            }
            case 26: {
                SoundSelfTest.report("the speaker chip: muted " + SoundSelfTest.sounds().mute.get() + ", " + SoundSelfTest.played() + ", notice \"" + wm.currentNoticeForTest() + "\"");
                ModSounds.gui(Sfx.CLICK);
                wm.sampleForTest("dm", 1);
                SoundSelfTest.report("muted, a click and a sample: " + SoundSelfTest.played());
                wm.clearNoticesForTest();
                wm.quickSettingsClickForTest(-1);
                return 8;
            }
            case 27: {
                SoundSelfTest.report("the speaker chip again: muted " + SoundSelfTest.sounds().mute.get() + ", " + SoundSelfTest.played() + ", notice \"" + wm.currentNoticeForTest() + "\"");
                FuriahsVisuals.instance.toggleSoundMute();
                String keyMuted = "muted " + SoundSelfTest.sounds().mute.get() + " " + SoundSelfTest.played();
                FuriahsVisuals.instance.toggleSoundMute();
                SoundSelfTest.report("the Mute Mod Sounds key: " + keyMuted + "; again: muted " + SoundSelfTest.sounds().mute.get());
                SoundSelfTest.sounds().volume.set(50.0);
                SoundSelfTest.wmSlider("islandVolume").set(50.0);
                ModSounds.resetSpamGuardForTest();
                wm.sampleForTest("dm", 1);
                SoundSelfTest.report("Volume 50% and Island Volume 50%: " + SoundSelfTest.played());
                SoundSelfTest.sounds().volume.reset();
                SoundSelfTest.wmSlider("islandVolume").reset();
                mc.field_71474_y.func_151439_a(SoundCategory.MASTER, 0.0f);
                ModSounds.resetSpamGuardForTest();
                wm.sampleForTest("dm", 1);
                SoundSelfTest.report("Minecraft's Master at 0: " + SoundSelfTest.played() + " (the game plays nothing at Master 0)");
                mc.field_71474_y.func_151439_a(SoundCategory.MASTER, masterBefore > 0.0f ? masterBefore : 1.0f);
                StringBuilder b = new StringBuilder();
                for (SoundTheme theme : SoundTheme.values()) {
                    SoundSelfTest.sounds().theme.set(theme);
                    ModSounds.resetSpamGuardForTest();
                    wm.sampleForTest("dm", 1);
                    b.append(theme.displayName()).append(' ').append(SoundSelfTest.played()).append("; ");
                }
                SoundSelfTest.sounds().theme.reset();
                SoundSelfTest.report("the themes: " + b);
                return 5;
            }
            case 28: {
                mc.func_147108_a((GuiScreen)new GuiChat());
                return 5;
            }
            case 29: {
                wm.settingsViewForTest(true);
                return 14;
            }
            case 30: {
                SelfTest.screenshot(mc, "sounds_3_quick_settings_speaker");
                wm.settingsViewForTest(false);
                mc.func_147108_a(null);
                return 5;
            }
            case 31: {
                MenuMemory.forget();
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 32: {
                FuriahScreen s = SelfTest.screen(mc);
                s.selectModuleForTest("watermark");
                s.searchForTest("sfx");
                SoundSelfTest.report("WaterMark, search 'sfx': " + s.searchRowsForTest());
                return 20;
            }
            case 33: {
                SelfTest.screenshot(mc, "sounds_4_watermark_sounds");
                FuriahScreen s = SelfTest.screen(mc);
                s.searchForTest("");
                SoundSelfTest.sounds().theme.set(SoundTheme.CREAMY);
                s.showSettingsForTest(true);
                return 15;
            }
            case 34: {
                SelfTest.screen(mc).scrollSettingsForTest(420.0f);
                return 20;
            }
            case 35: {
                SelfTest.screenshot(mc, "sounds_5_creamy_tip");
                SoundSelfTest.report("Creamy picked: the tip shows " + SoundSelfTest.sounds().creamyTip.isVisible() + " (\"" + SoundSelfTest.sounds().creamyTip.getDescription() + "\"); with Soft it would show " + !SoundSelfTest.sounds().creamyTip.isVisible());
                ModSounds.playedForTest();
                SoundSelfTest.sounds().theme.getPreview().run();
                return 50;
            }
            case 36: {
                void var5_44;
                List<String> demo = ModSounds.playedForTest();
                int keys = 0;
                int space = 0;
                boolean bl = false;
                int ups = 0;
                for (String p : demo) {
                    if (p.startsWith("creamy.key_up")) {
                        ++ups;
                        continue;
                    }
                    if (p.startsWith("creamy.key_space")) {
                        ++space;
                        continue;
                    }
                    if (p.startsWith("creamy.key_enter")) {
                        ++var5_44;
                        continue;
                    }
                    if (!p.startsWith("creamy.key")) continue;
                    ++keys;
                }
                SoundSelfTest.report("\u25b6 Sound Theme with Creamy: a typing demo of " + demo.size() + " sounds: " + keys + " letters, " + space + " Space, " + (int)var5_44 + " Enter, " + ups + " releases");
                SoundSelfTest.sounds().typing.set(true);
                FuriahScreen s = SelfTest.screen(mc);
                s.selectModuleForTest("glow");
                ModSounds.resetSpamGuardForTest();
                StringBuilder b = new StringBuilder();
                char[] chars = new char[]{'g', 'l', 'o', ' ', 'w', '\b', '\r'};
                int[] codes = new int[]{34, 38, 24, 57, 17, 14, 28};
                for (int i = 0; i < chars.length; ++i) {
                    ModSounds.resetSpamGuardForTest();
                    s.keyForTest(chars[i] == '\b' || chars[i] == '\r' ? (char)'\u0000' : chars[i], codes[i], false);
                    String p = SoundSelfTest.played();
                    b.append(Keyboard.getKeyName((int)codes[i])).append(' ').append(p.equals("(silent)") ? p : p.substring(1, p.indexOf(32))).append("; ");
                }
                SoundSelfTest.report("typing 'glo w', Backspace, Enter into Glow's search: " + b + "the search now '" + s.searchTextForTest() + "'");
                s.searchForTest("");
                return 5;
            }
            case 37: {
                SoundSelfTest.sounds().theme.reset();
                SoundSelfTest.sounds().typing.reset();
                mc.func_147108_a(null);
                return 5;
            }
        }
        SoundSelfTest.wmSlider("notifyDuration").reset();
        ModSounds.recordForTest(false);
        wm.clearNoticesForTest();
        return -1;
    }

    private static int count(FuriahScreen s, String q) {
        s.searchForTest(q);
        return s.searchResultsForTest().size();
    }
}


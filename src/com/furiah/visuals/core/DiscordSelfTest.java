/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.FakeDiscord;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GlowSelfTest;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.search.SearchResult;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.discord.DiscordClient;
import com.furiah.visuals.module.watermark.discord.DiscordSecrets;
import com.furiah.visuals.module.watermark.discord.DiscordState;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonObject;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;

final class DiscordSelfTest {
    private static int step;
    private static int ticks;
    private static long t0;
    private static FakeDiscord fake;
    private static int authorizesBefore;

    private DiscordSelfTest() {
    }

    private static WaterMarkModule wm() {
        return FuriahsVisuals.instance.getWaterMark();
    }

    private static DiscordClient client() {
        return DiscordSelfTest.wm().discordForTest();
    }

    private static DiscordState state() {
        return DiscordSelfTest.client().state();
    }

    private static void shot(Minecraft mc, String name) {
        SelfTest.screenshot(mc, "discord_" + name);
    }

    private static void report(String line) {
        SelfTest.report("Discord: " + line);
    }

    private static BooleanSetting bool(String id) {
        for (Setting s : DiscordSelfTest.wm().getSettings()) {
            if (!s.getId().equals(id)) continue;
            return (BooleanSetting)s;
        }
        throw new IllegalArgumentException("no WaterMark setting " + id);
    }

    private static int until(boolean done, int max) {
        if (!done && ticks < max) {
            ++ticks;
            --step;
            return 1;
        }
        ticks = 0;
        return -2;
    }

    private static String ms() {
        return System.currentTimeMillis() - t0 + " ms";
    }

    private static String fileText() {
        File f = DiscordSecrets.file();
        try {
            return f.isFile() ? new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8) : "(no file)";
        }
        catch (Exception e) {
            return "(unreadable)";
        }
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

    private static void writeSecrets(String token, String scopes) {
        JsonObject o = new JsonObject();
        o.addProperty("client_id", "123456789012345678");
        o.addProperty("client_secret", "fake-secret-abcdefghijklmnop");
        o.addProperty("access_token", token);
        o.addProperty("refresh_token", "");
        o.addProperty("expires_at", (Number)(System.currentTimeMillis() + 518400000L));
        o.addProperty("user", "Furiah");
        if (scopes != null) {
            o.addProperty("scopes", scopes);
        }
        try {
            File f = DiscordSecrets.file();
            f.getParentFile().mkdirs();
            Files.write(f.toPath(), o.toString().getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (Exception e) {
            DiscordSelfTest.report("could not write the test's file: " + e);
        }
    }

    private static boolean click(float[] at) {
        return at != null && !Float.isNaN(at[0]) && DiscordSelfTest.wm().clickForTest(at[0], at[1]);
    }

    static int step(Minecraft mc) {
        return DiscordSelfTest.stepInner(mc, DiscordSelfTest.wm());
    }

    private static int stepInner(Minecraft mc, WaterMarkModule wm) {
        switch (step++) {
            case 0: {
                mc.field_71474_y.field_74319_N = false;
                GlowSelfTest.resize(mc, 1920, 1080);
                SelfTest.calm(mc);
                DiscordSelfTest.report("before the notices: fighting " + Combat.fighting() + " (Quiet in Combat would hold them)");
                wm.resetToDefaults();
                wm.setEnabled(true);
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                for (String id : new String[]{"user", "server", "fps", "ping"}) {
                    wm.showItemForTest(id, false);
                }
                DiscordSecrets.delete(DiscordSecrets.file());
                fake = new FakeDiscord();
                DiscordSelfTest.client().useForTest(fake, fake);
                WaterMarkModule.discordSyntheticAvatarsForTest(true);
                wm.showItemForTest("discord", true);
                SelfTest.aim(mc, 180.0f, -4.0f);
                try {
                    WaterMarkModule.saveIconsForTest(new File(mc.field_71412_D, "screenshots/furiah-selftest/discord_00_icons.png"));
                }
                catch (Exception e) {
                    DiscordSelfTest.report("icons not saved: " + e);
                }
                return 30;
            }
            case 1: {
                DiscordSelfTest.report("not set up: status " + (Object)((Object)DiscordSelfTest.state().status) + ", tooltip \"" + wm.discordLogoTooltipForTest() + "\"");
                DiscordSelfTest.shot(mc, "01_island_not_set_up");
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 2: {
                FuriahScreen s = SelfTest.screen(mc);
                s.selectModuleForTest("watermark");
                s.searchForTest("client secret");
                return 14;
            }
            case 3: {
                FuriahScreen s = SelfTest.screen(mc);
                DiscordSelfTest.report("search 'client secret': " + DiscordSelfTest.top(s.searchResultsForTest()));
                DiscordSelfTest.shot(mc, "02_menu_search");
                s.searchForTest("streamer");
                DiscordSelfTest.report("search 'streamer': " + DiscordSelfTest.top(s.searchResultsForTest()));
                s.searchForTest("deafen");
                DiscordSelfTest.report("search 'deafen': " + DiscordSelfTest.top(s.searchResultsForTest()));
                s.searchForTest("quiet in combat");
                DiscordSelfTest.report("search 'quiet in combat': " + DiscordSelfTest.top(s.searchResultsForTest()));
                s.searchForTest("client secret");
                s.keyForTest('\u0000', 28, false);
                return 35;
            }
            case 4: {
                DiscordSelfTest.shot(mc, "03_menu_connection");
                DiscordSelfTest.report("Connection row: \"" + wm.discordStatusLineForTest() + "\"");
                t0 = System.currentTimeMillis();
                if (!wm.discordConnectForTest("123456789012345678", "wrong-secret-0123456789")) {
                    DiscordSelfTest.report("the Connection row was never shown");
                }
                return 1;
            }
            case 5: {
                if (DiscordSelfTest.until(DiscordSelfTest.state().status == DiscordState.Status.FAILED, 200) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("wrong secret after " + DiscordSelfTest.ms() + ": " + (Object)((Object)DiscordSelfTest.state().status) + " \"" + DiscordSelfTest.state().message + "\", approvals asked " + DiscordSelfTest.fake.authorizes + ", token exchanges " + DiscordSelfTest.fake.exchanges);
                DiscordSelfTest.shot(mc, "04_menu_refused_secret");
                t0 = System.currentTimeMillis();
                wm.discordConnectForTest("123456789012345678", "fake-secret-abcdefghijklmnop");
                return 1;
            }
            case 6: {
                if (DiscordSelfTest.until(DiscordSelfTest.state().status == DiscordState.Status.WAITING_APPROVAL, 100) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("waiting for approval after " + DiscordSelfTest.ms() + ": \"" + wm.discordStatusLineForTest() + "\"");
                DiscordSelfTest.shot(mc, "05_menu_waiting_approval");
                return 1;
            }
            case 7: {
                String config;
                if (DiscordSelfTest.until(DiscordSelfTest.state().status == DiscordState.Status.CONNECTED, 200) == 1) {
                    return 1;
                }
                String file = DiscordSelfTest.fileText();
                FuriahsVisuals.instance.getConfig().save();
                try {
                    config = new String(Files.readAllBytes(FuriahsVisuals.instance.getConfig().getFile().toPath()), StandardCharsets.UTF_8);
                }
                catch (Exception e) {
                    config = "";
                }
                String snapshot = FuriahsVisuals.instance.getConfig().snapshot().toString();
                DiscordSelfTest.report("connected after " + DiscordSelfTest.ms() + " (the approval took " + DiscordSelfTest.fake.approveDelayMs + " ms): \"" + wm.discordStatusLineForTest() + "\"; secrets file has the token: " + file.contains(fake.accessTokenForTest()) + ", the secret: " + file.contains("fake-secret-abcdefghijklmnop") + "; config file has the secret: " + config.contains("fake-secret-abcdefghijklmnop") + ", the token: " + config.contains("fake-access") + ", the client ID: " + config.contains("123456789012345678") + "; preset snapshot has any of them: " + (snapshot.contains("fake-secret-abcdefghijklmnop") || snapshot.contains("fake-access") || snapshot.contains("123456789012345678")));
                DiscordSelfTest.report("commands sent: " + DiscordSelfTest.fake.commands);
                DiscordSelfTest.shot(mc, "06_menu_connected");
                mc.func_147108_a(null);
                fake.speaking("100000000000000001", true);
                return 20;
            }
            case 8: {
                DiscordState st = DiscordSelfTest.state();
                DiscordSelfTest.report(String.format(Locale.ROOT, "in voice: '%s' in '%s', %d people, speaking %s, voice up %s; tooltip \"%s\"", st.channelName, st.guildName, st.members.size(), st.speaking, st.voiceUp(), wm.discordLogoTooltipForTest()));
                DiscordSelfTest.shot(mc, "07_island_voice_speaking");
                fake.speaking("100000000000000001", false);
                t0 = System.currentTimeMillis();
                fake.setVoice(true, false);
                return 1;
            }
            case 9: {
                if (DiscordSelfTest.until(DiscordSelfTest.state().mute, 40) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("mute made in Discord shows in the island after " + DiscordSelfTest.ms() + " (mute " + DiscordSelfTest.state().mute + ")");
                return 8;
            }
            case 10: {
                DiscordSelfTest.shot(mc, "08_island_muted_in_discord");
                mc.func_147108_a((GuiScreen)new GuiChat());
                return 10;
            }
            case 11: {
                float[] it = wm.discordItemForTest();
                boolean clicked = DiscordSelfTest.click(new float[]{it[2], it[1]});
                DiscordSelfTest.report("Mute button clicked (chat open): " + clicked);
                return 1;
            }
            case 12: {
                if (DiscordSelfTest.until(!fake.voiceForTest()[0], 40) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("unmuted in Discord: " + !fake.voiceForTest()[0] + ", island mute " + DiscordSelfTest.state().mute);
                DiscordSelfTest.click(new float[]{wm.discordItemForTest()[3], wm.discordItemForTest()[1]});
                return 1;
            }
            case 13: {
                if (DiscordSelfTest.until(fake.voiceForTest()[1] && DiscordSelfTest.state().deaf, 40) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("Deafen button: Discord deafened " + fake.voiceForTest()[1] + ", island deaf " + DiscordSelfTest.state().deaf);
                return 6;
            }
            case 14: {
                DiscordSelfTest.shot(mc, "09_island_deafened");
                DiscordSelfTest.click(new float[]{wm.discordItemForTest()[3], wm.discordItemForTest()[1]});
                return 10;
            }
            case 15: {
                DiscordSelfTest.report("undeafened: " + !fake.voiceForTest()[1]);
                float[] it = wm.discordItemForTest();
                boolean clicked = DiscordSelfTest.click(new float[]{it[0], it[1]});
                DiscordSelfTest.report("logo clicked: " + clicked);
                return 25;
            }
            case 16: {
                DiscordSelfTest.report("Discord view: layer " + wm.layerForTest() + " (3 = the view), avatars cached/loaded " + wm.discordAvatarsForTest()[0] + "/" + wm.discordAvatarsForTest()[1]);
                DiscordSelfTest.shot(mc, "10_view");
                fake.join("100000000000000004", "Jordan");
                return 20;
            }
            case 17: {
                DiscordSelfTest.report("while the view is open, someone joins: \"" + wm.currentNoticeForTest() + "\" (in the capsule), " + DiscordSelfTest.state().members.size() + " people");
                DiscordSelfTest.shot(mc, "11_view_join_capsule");
                DiscordSelfTest.click(wm.discordViewButtonForTest(-1));
                return 60;
            }
            case 18: {
                DiscordSelfTest.report("view closed by its logo: layer " + wm.layerForTest());
                fake.leave("100000000000000004");
                return 12;
            }
            case 19: {
                DiscordSelfTest.report("someone leaves: \"" + wm.currentNoticeForTest() + "\"");
                DiscordSelfTest.shot(mc, "12_notice_leave");
                return 60;
            }
            case 20: {
                fake.message("100000000000000002", "Alex", "gg! want to queue again?\nsame team", true);
                return 12;
            }
            case 21: {
                DiscordSelfTest.report("DM: \"" + wm.currentNoticeForTest() + "\", click: \"" + wm.currentNoticeActionForTest() + "\"");
                DiscordSelfTest.shot(mc, "13_notice_dm");
                float[] p = wm.pillForTest();
                boolean clicked = wm.clickForTest(p[0] + p[2] / 2.0f, p[1] + p[3] / 2.0f);
                DiscordSelfTest.report("DM clicked: " + clicked);
                return 10;
            }
            case 22: {
                DiscordSelfTest.report("the DM opened in Discord: " + "700000000000000001".equals(DiscordSelfTest.fake.lastTextChannel));
                DiscordSelfTest.bool("discordStreamer").set(true);
                return 50;
            }
            case 23: {
                fake.message("100000000000000002", "Alex", "secret plans", true);
                return 12;
            }
            case 24: {
                DiscordSelfTest.report("Streamer Mode DM: \"" + wm.currentNoticeForTest() + "\"");
                DiscordSelfTest.shot(mc, "14_notice_dm_streamer");
                DiscordSelfTest.bool("discordStreamer").set(false);
                return 60;
            }
            case 25: {
                fake.message("100000000000000003", "Sam", "@Furiah come check this", false);
                return 12;
            }
            case 26: {
                DiscordSelfTest.report("mention with Server Mentions off: notice " + wm.currentNoticeForTest() + ", waiting " + wm.queuedNoticesForTest());
                DiscordSelfTest.bool("discordMentions").set(true);
                fake.message("100000000000000003", "Sam", "@Furiah come check this", false);
                return 12;
            }
            case 27: {
                DiscordSelfTest.report("mention with Server Mentions on: \"" + wm.currentNoticeForTest() + "\"");
                DiscordSelfTest.shot(mc, "15_notice_mention");
                DiscordSelfTest.bool("discordMentions").set(false);
                return 60;
            }
            case 28: {
                Combat.fightForTest(true);
                fake.message("100000000000000002", "Alex", "first", true);
                fake.message("100000000000000003", "Sam", "second", true);
                return 12;
            }
            case 29: {
                DiscordSelfTest.report("during a fight: notice " + wm.currentNoticeForTest() + ", held " + wm.heldNoticesForTest());
                Combat.fightForTest(false);
                return 3;
            }
            case 30: {
                DiscordSelfTest.report("fight over: \"" + wm.currentNoticeForTest() + "\" silent " + wm.currentNoticeSilentForTest() + ", waiting " + wm.queuedNoticesForTest());
                return 1;
            }
            case 31: {
                if (DiscordSelfTest.until(wm.currentNoticeForTest() != null && wm.currentNoticeForTest().contains("second"), 200) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("then: \"" + wm.currentNoticeForTest() + "\" silent " + wm.currentNoticeSilentForTest());
                return 70;
            }
            case 32: {
                float[] it = wm.discordItemForTest();
                DiscordSelfTest.click(new float[]{it[4], it[1]});
                return 4;
            }
            case 33: {
                DiscordSelfTest.shot(mc, "16_island_leave_armed");
                DiscordSelfTest.report("Disconnect clicked once: still in voice " + DiscordSelfTest.state().inVoice());
                return 40;
            }
            case 34: {
                float[] it = wm.discordItemForTest();
                DiscordSelfTest.click(new float[]{it[4], it[1]});
                return 3;
            }
            case 35: {
                DiscordSelfTest.report("clicked again after 2 s: still in voice " + DiscordSelfTest.state().inVoice());
                float[] it = wm.discordItemForTest();
                DiscordSelfTest.click(new float[]{it[4], it[1]});
                return 1;
            }
            case 36: {
                if (DiscordSelfTest.until(!DiscordSelfTest.state().inVoice(), 40) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("second click within 1.5 s: left the channel " + !fake.inVoice() + ", island in voice " + DiscordSelfTest.state().inVoice());
                DiscordSelfTest.shot(mc, "17_island_left");
                mc.func_147108_a(null);
                t0 = System.currentTimeMillis();
                fake.quit();
                return 1;
            }
            case 37: {
                if (DiscordSelfTest.until(DiscordSelfTest.state().status == DiscordState.Status.NOT_RUNNING, 40) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("Discord quit: " + (Object)((Object)DiscordSelfTest.state().status) + " after " + DiscordSelfTest.ms() + ", tooltip \"" + wm.discordLogoTooltipForTest() + "\"");
                return 5;
            }
            case 38: {
                DiscordSelfTest.shot(mc, "18_island_not_running");
                authorizesBefore = DiscordSelfTest.fake.authorizes;
                t0 = System.currentTimeMillis();
                fake.start();
                return 1;
            }
            case 39: {
                if (DiscordSelfTest.until(DiscordSelfTest.state().status == DiscordState.Status.CONNECTED, 240) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("Discord started again: " + (Object)((Object)DiscordSelfTest.state().status) + " after " + DiscordSelfTest.ms() + " (tries again by itself), approvals asked again: " + (DiscordSelfTest.fake.authorizes - authorizesBefore));
                fake.expireToken();
                authorizesBefore = DiscordSelfTest.fake.authorizes;
                DiscordSelfTest.client().useForTest(fake, fake);
                t0 = System.currentTimeMillis();
                return 1;
            }
            case 40: {
                if (DiscordSelfTest.until(DiscordSelfTest.state().status == DiscordState.Status.CONNECTED && ticks > 2, 200) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("expired token: " + (Object)((Object)DiscordSelfTest.state().status) + " after " + DiscordSelfTest.ms() + ", refreshed " + DiscordSelfTest.fake.refreshes + " time(s), approvals asked " + (DiscordSelfTest.fake.authorizes - authorizesBefore) + ", file has the new token: " + DiscordSelfTest.fileText().contains(fake.accessTokenForTest()));
                return 1;
            }
            case 41: {
                PresetManager presets = FuriahsVisuals.instance.getPresets();
                String err = presets.create("Discord Self-Test");
                PresetManager.Preset p = presets.find("Discord Self-Test");
                String text = "";
                String code = "";
                if (p != null) {
                    try {
                        text = new String(Files.readAllBytes(p.file.toPath()), StandardCharsets.UTF_8);
                    }
                    catch (Exception e) {
                        text = "";
                    }
                    code = presets.exportCode(p);
                    presets.delete(p);
                }
                DiscordSelfTest.report("preset (" + (err == null ? "saved" : err) + ") holds the secret: " + text.contains("fake-secret-abcdefghijklmnop") + ", a token: " + text.contains("fake-access") + ", the client ID: " + text.contains("123456789012345678") + "; its code is " + (code == null ? 0 : code.length()) + " characters");
                wm.discordForgetForTest();
                return 1;
            }
            case 42: {
                if (DiscordSelfTest.until(DiscordSelfTest.state().status == DiscordState.Status.NOT_SET_UP, 60) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("Disconnect Discord: " + (Object)((Object)DiscordSelfTest.state().status) + ", file exists " + DiscordSecrets.file().exists());
                DiscordSelfTest.shot(mc, "19_island_after_disconnect");
                try {
                    new DiscordSecrets("0", "self-test-no-real-app", "self-test-no-real-token", "", 0L, "", DiscordSecrets.currentScopes()).save(DiscordSecrets.file());
                }
                catch (Exception e) {
                    DiscordSelfTest.report("could not write the probe's file: " + e);
                }
                DiscordSelfTest.client().useForTest(null, null);
                DiscordSelfTest.client().reloadForTest();
                t0 = System.currentTimeMillis();
                return 1;
            }
            case 43: {
                DiscordState.Status s = DiscordSelfTest.state().status;
                if (DiscordSelfTest.until(s == DiscordState.Status.FAILED || s == DiscordState.Status.NOT_RUNNING || s == DiscordState.Status.UNSUPPORTED, 200) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("real Discord app, refused client ID: " + (Object)((Object)DiscordSelfTest.state().status) + " \"" + DiscordSelfTest.state().message + "\" after " + DiscordSelfTest.ms());
                wm.discordForgetForTest();
                return 10;
            }
            case 44: {
                DiscordSelfTest.client().useForTest(fake, fake);
                DiscordSelfTest.writeSecrets(fake.accessTokenForTest(), "identify messages.read rpc");
                authorizesBefore = DiscordSelfTest.fake.authenticates;
                DiscordSelfTest.client().reloadForTest();
                t0 = System.currentTimeMillis();
                return 1;
            }
            case 45: {
                if (DiscordSelfTest.until(DiscordSelfTest.state().status == DiscordState.Status.NEEDS_CONNECT, 100) == 1) {
                    return 1;
                }
                String text = DiscordSelfTest.fileText();
                DiscordSelfTest.report("sign-in approved for other scopes: " + (Object)((Object)DiscordSelfTest.state().status) + " \"" + DiscordSelfTest.state().message + "\"; signed in with it " + (DiscordSelfTest.fake.authenticates - authorizesBefore) + " times; the file still has the token: " + text.contains("fake-access") + " (scopes now: " + DiscordSecrets.currentScopes() + ")");
                DiscordSelfTest.writeSecrets(fake.accessTokenForTest(), null);
                authorizesBefore = DiscordSelfTest.fake.authorizes;
                DiscordSelfTest.client().reloadForTest();
                t0 = System.currentTimeMillis();
                return 1;
            }
            case 46: {
                if (DiscordSelfTest.until(DiscordSelfTest.state().status == DiscordState.Status.CONNECTED, 200) == 1) {
                    return 1;
                }
                DiscordSelfTest.report("a file from before 1.30.0: " + (Object)((Object)DiscordSelfTest.state().status) + " after " + DiscordSelfTest.ms() + ", approval prompts " + (DiscordSelfTest.fake.authorizes - authorizesBefore) + ", the file now records the scopes: " + DiscordSelfTest.fileText().contains("\"scopes\""));
                wm.discordForgetForTest();
                return 10;
            }
            case 47: {
                WaterMarkModule.discordSyntheticAvatarsForTest(false);
                wm.showItemForTest("discord", false);
                DiscordSecrets.delete(DiscordSecrets.file());
                wm.resetToDefaults();
                DiscordSelfTest.report("cleaned up: file exists " + DiscordSecrets.file().exists() + ", status " + (Object)((Object)DiscordSelfTest.state().status));
                return 10;
            }
        }
        return -1;
    }
}


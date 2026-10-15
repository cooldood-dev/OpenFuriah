/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.ChatLine
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.util.Session
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 */
package com.furiah.visuals.core;

import com.furiah.visuals.asset.AssetSounds;
import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.BuildInfo;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.license.License;
import com.furiah.visuals.license.SessionJoin;
import com.furiah.visuals.mixin.AccessorGuiNewChat;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.net.ssl.HttpsURLConnection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.Session;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

final class LicenseSelfTest {
    private static final String LINK_CODE = "FV7K2M9Q";
    private static final String ALT_NAME = "FuriahAlt";
    private static final String ALT_UUID = "1f0f0f0f0f0f4f0f8f0f0f0f0f0f0f0f";
    private static final String NONE_NAME = "FuriahNone";
    private static final String NONE_UUID = "2f0f0f0f0f0f4f0f8f0f0f0f0f0f0f0f";
    private static final String OFFLINE_NAME = "FuriahOffline";
    private static final String OFFLINE_UUID = "3f0f0f0f0f0f3f0f8f0f0f0f0f0f0f0f";
    private static volatile String joinMode = "ok";
    private static volatile int joins;
    private static List<Step> title;
    private static List<Step> world;
    private static int at;
    private static int waited;
    private static String name;
    private static String uuid;
    private static Session own;
    private static long[] before;
    private static int skiesDrawn;
    private static long lastFrameNs;
    private static long framesBusy;
    private static long framesIdle;
    private static long longestBusyNs;
    private static long longestIdleNs;
    private static long busyOver50;
    private static String longestBusyAt;
    private static String longestIdleAt;
    private static boolean frameWatch;
    private static int skipFrames;

    private LicenseSelfTest() {
    }

    static boolean asked() {
        return "license".equals(System.getProperty("furiahsvisuals.selftest.only"));
    }

    static void install() {
        License.joinerForTest(new SessionJoin(){

            @Override
            public SessionJoin.Result join(String serverId) {
                joins++;
                String mode = joinMode;
                if (mode.equals("cant")) {
                    return SessionJoin.Result.CANT;
                }
                if (mode.equals("down")) {
                    return SessionJoin.Result.UNAVAILABLE;
                }
                if (mode.equals("skip")) {
                    return SessionJoin.Result.OK;
                }
                try {
                    JsonObject o = new JsonObject();
                    o.addProperty("username", Minecraft.func_71410_x().func_110432_I().func_111285_a());
                    o.addProperty("serverId", serverId);
                    LicenseSelfTest.admin("joined", o.toString());
                    return SessionJoin.Result.OK;
                }
                catch (IOException e) {
                    return SessionJoin.Result.UNAVAILABLE;
                }
            }
        });
    }

    static int title(Minecraft mc) {
        if (title == null) {
            title = LicenseSelfTest.titleSteps();
            at = 0;
        }
        return LicenseSelfTest.run(mc, title);
    }

    static int world(Minecraft mc) {
        if (world == null) {
            world = LicenseSelfTest.worldSteps();
            at = 0;
        }
        return LicenseSelfTest.run(mc, world);
    }

    private static int run(Minecraft mc, List<Step> steps) {
        boolean done;
        if (at >= steps.size()) {
            return -1;
        }
        try {
            done = steps.get(at).run(mc);
        }
        catch (Exception e) {
            LicenseSelfTest.report("step " + at + " FAILED: " + e);
            FuriahsVisuals.LOG.warn("[SelfTest] license step {} failed", new Object[]{at, e});
            done = true;
        }
        skipFrames = 2;
        if (done) {
            ++at;
            waited = 0;
            return 2;
        }
        if (++waited > 1200) {
            LicenseSelfTest.report("step " + at + " TIMED OUT (60 s): " + LicenseSelfTest.state());
            ++at;
            waited = 0;
        }
        return 1;
    }

    private static void report(String s) {
        SelfTest.report("license: " + s);
    }

    static String state() {
        return (Object)((Object)License.kind()) + (License.reason() != null ? " (" + License.reason() + ")" : "") + ", allowed " + License.allowed() + ", pack " + (AssetSource.pack() == null ? "none" : AssetSource.pack().version + " " + AssetSource.pack().sha256.substring(0, 12) + " overlay " + AssetSource.pack().overlaySha256.substring(0, 8)) + (License.message() != null ? ", message \"" + License.message() + "\"" : "") + (License.packError() != null ? ", pack error \"" + License.packError() + "\"" : "") + ", next check " + (License.nextCheckInForTest() < 0L ? "none" : Math.round((double)License.nextCheckInForTest() / 1000.0) + " s");
    }

    private static Step settle(final String what, final License.Kind ... k) {
        return new Step(){

            @Override
            public boolean run(Minecraft mc) {
                if (waited < 30 || License.busy() || License.downloadPercent() >= 0) {
                    return false;
                }
                for (License.Kind want : k) {
                    if (License.kind() != want) continue;
                    LicenseSelfTest.report(what + ": " + LicenseSelfTest.state());
                    return true;
                }
                return false;
            }
        };
    }

    private static Step act(final String what, final Step body) {
        return new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                if (what != null) {
                    LicenseSelfTest.report(what);
                }
                body.run(mc);
                return true;
            }
        };
    }

    private static Step scenario(final String json) {
        return LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                LicenseSelfTest.admin("scenario", json);
                return true;
            }
        });
    }

    private static Step checkAgain(String why) {
        return LicenseSelfTest.act(why + ": Check again", new Step(){

            @Override
            public boolean run(Minecraft mc) {
                License.checkAgain();
                return true;
            }
        });
    }

    private static Step restart(String why, final long clockAheadMs) {
        return LicenseSelfTest.act(why + ": the game starts again" + (clockAheadMs > 0L ? " " + clockAheadMs / 3600000L + " h later" : ""), new Step(){

            @Override
            public boolean run(Minecraft mc) {
                License.clockAheadForTest(clockAheadMs);
                License.restartForTest();
                return true;
            }
        });
    }

    private static Step stats(final String what) {
        return LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                LicenseSelfTest.report(what + ": the mock counted " + LicenseSelfTest.admin("stats", null));
                return true;
            }
        });
    }

    private static List<Step> titleSteps() {
        ArrayList<Step> s = new ArrayList<Step>();
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                own = mc.func_110432_I();
                name = own.func_111285_a();
                uuid = own.func_148255_b().replace("-", "").toLowerCase(Locale.ROOT);
                LicenseSelfTest.report("build " + BuildInfo.get().build.displayName() + ", API " + BuildInfo.get().apiBase + ", keys " + BuildInfo.get().publicKeys.keySet() + ", account " + name + " " + uuid);
                LicenseSelfTest.admin("scenario", "{\"accounts\": {\"" + name + "\": \"" + uuid + "\", \"" + LicenseSelfTest.ALT_NAME + "\": \"" + LicenseSelfTest.ALT_UUID + "\", \"" + LicenseSelfTest.NONE_NAME + "\": \"" + LicenseSelfTest.NONE_UUID + "\"}, \"licenses\": {\"" + LicenseSelfTest.ALT_UUID + "\": \"active\"}, \"codes\": [\"" + LicenseSelfTest.LINK_CODE + "\"]}");
                File[] dirs = License.dirsForTest();
                LicenseSelfTest.report("first start: token saved " + new File(dirs[0], uuid + ".token").isFile() + ", packs " + LicenseSelfTest.list(dirs[1]));
                return true;
            }
        }));
        s.add(LicenseSelfTest.restart("first start", 0L));
        s.add(LicenseSelfTest.settle("first start, before linking", License.Kind.NOT_LICENSED, License.Kind.LOCKED));
        s.add(LicenseSelfTest.menuShot("license_10_locked_skies", "dynamic_skies", false));
        s.add(LicenseSelfTest.menuShot("license_10_locked_trails", "trails", false));
        s.add(LicenseSelfTest.menuShot("license_10_locked_weapons", "weapons", false));
        s.add(LicenseSelfTest.menuShot("license_10_locked_misc", "misc", false));
        s.add(LicenseSelfTest.menuShot("license_11_page_not_licensed", "license", true));
        s.add(LicenseSelfTest.act("Link this account with a wrong code", new Step(){

            @Override
            public boolean run(Minecraft mc) {
                LicenseSelfTest.report("a code that isn't 8 letters is refused here: " + !License.link("ABC"));
                License.link("WRONG234");
                return true;
            }
        }));
        s.add(new Step(){

            @Override
            public boolean run(Minecraft mc) {
                String r = License.linkResult();
                if (License.busy() || r == null || r.startsWith("Linking")) {
                    return false;
                }
                LicenseSelfTest.report("wrong code: \"" + r + "\"");
                return true;
            }
        });
        s.add(LicenseSelfTest.act("Link this account with the website's code", new Step(){

            @Override
            public boolean run(Minecraft mc) {
                License.link(LicenseSelfTest.LINK_CODE);
                return true;
            }
        }));
        s.add(new Step(){

            @Override
            public boolean run(Minecraft mc) {
                if (License.busy() || License.downloadPercent() >= 0 || !AssetSource.ready()) {
                    return false;
                }
                LicenseSelfTest.report("linked: \"" + License.linkResult() + "\"; " + LicenseSelfTest.state());
                return true;
            }
        });
        s.add(LicenseSelfTest.stats("after the first start"));
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                int[] n = License.noticesForTest();
                LicenseSelfTest.report("the island's notices of the download: " + n[0] + " progress updates, " + n[1] + " \"Visuals ready\"");
                LicenseSelfTest.report("frames through the first start: " + LicenseSelfTest.frames());
                return true;
            }
        }));
        s.add(LicenseSelfTest.menuShot("license_12_page_active", "license", false));
        s.add(LicenseSelfTest.menuShot("license_12_skies_active", "dynamic_skies", true));
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                File[] dirs = License.dirsForTest();
                LicenseSelfTest.report("token saved " + new File(dirs[0], uuid + ".token").isFile() + "; packs " + LicenseSelfTest.list(dirs[1]) + "; plan " + License.plan() + ", license until " + License.licenseExpires() + ", works offline until " + new Date(License.worksUntil()));
                return true;
            }
        }));
        return s;
    }

    private static List<Step> worldSteps() {
        ArrayList<Step> s = new ArrayList<Step>();
        s.add(LicenseSelfTest.act("every section on with the pack", new Step(){

            @Override
            public boolean run(Minecraft mc) {
                for (Module m : FuriahsVisuals.instance.getModules().getModules()) {
                    m.setEnabled(true);
                }
                return true;
            }
        }));
        s.add(new Step(){

            @Override
            public boolean run(Minecraft mc) {
                if (waited < 60) {
                    return false;
                }
                StringBuilder on = new StringBuilder();
                for (Module m : FuriahsVisuals.instance.getModules().getModules()) {
                    on.append(m.getId()).append(m.isEnabled() ? "" : " OFF").append(", ");
                }
                LicenseSelfTest.report("sections: " + on);
                SelfTest.screenshot(mc, "license_1_every_section");
                return true;
            }
        });
        for (final SkyStyle style : SkyStyle.values()) {
            s.add(new Step(){

                @Override
                public boolean run(Minecraft mc) {
                    SkyModule sky = FuriahsVisuals.instance.getSky();
                    if (waited == 0) {
                        sky.style.set(style);
                        return false;
                    }
                    if (waited < 8) {
                        return false;
                    }
                    String status = sky.statusForTest();
                    if (style.ordinal() % 6 == 0) {
                        SelfTest.screenshot(mc, "license_2_sky_" + style.name().toLowerCase());
                    }
                    if (status != null || sky.shownForTest() != style) {
                        LicenseSelfTest.report("sky " + style + ": NOT drawn (" + status + ", shown " + sky.shownForTest() + ")");
                    } else {
                        skiesDrawn++;
                    }
                    return true;
                }
            });
        }
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                LicenseSelfTest.report("skies drawn from the pack: " + skiesDrawn + " of " + SkyStyle.values().length);
                return true;
            }
        }));
        s.add(LicenseSelfTest.act("weapons: the katana in HD, then Pixelated", new Step(){

            @Override
            public boolean run(Minecraft mc) {
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.0 minecraft:diamond_sword");
                mc.field_71439_g.field_71071_by.field_70461_c = 0;
                WeaponsModule w = LicenseSelfTest.weapons();
                w.setForTest("style", "HD");
                w.ruleWeaponForTest("katana");
                return true;
            }
        }));
        s.add(new Step(){

            @Override
            public boolean run(Minecraft mc) {
                if (!LicenseSelfTest.weapons().readyForTest("katana")) {
                    return false;
                }
                LicenseSelfTest.report("weapons: the katana's HD model loaded from the pack; " + LicenseSelfTest.weapons().memoryForTest());
                SelfTest.screenshot(mc, "license_3_weapon_hd");
                LicenseSelfTest.weapons().setForTest("style", "PIXELATED");
                return true;
            }
        });
        s.add(new Step(){

            @Override
            public boolean run(Minecraft mc) {
                if (!LicenseSelfTest.weapons().pixelReadyForTest("katana") || waited < 10) {
                    return false;
                }
                LicenseSelfTest.report("weapons: the katana's Pixelated model loaded from the pack");
                SelfTest.screenshot(mc, "license_4_weapon_pixelated");
                LicenseSelfTest.weapons().setForTest("style", "HD");
                return true;
            }
        });
        s.add(LicenseSelfTest.act("the Chainsaw's sounds: (checked below)", new Step(){

            @Override
            public boolean run(Minecraft mc) {
                LicenseSelfTest.report("effect sounds: " + AssetSounds.checkForTest());
                return true;
            }
        }));
        s.add(LicenseSelfTest.scenario("{\"offline\": true}"));
        s.add(LicenseSelfTest.restart("offline", 90000000L));
        s.add(LicenseSelfTest.settle("offline 25 h after the check", License.Kind.OFFLINE, License.Kind.LOCKED));
        s.add(LicenseSelfTest.menuShot("license_13_page_offline", "license", true));
        s.add(LicenseSelfTest.restart("still offline", 262800000L));
        s.add(LicenseSelfTest.settle("offline 73 h after the check", License.Kind.LOCKED, License.Kind.OFFLINE));
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                SelfTest.screenshotKeepChat(mc, "license_5_locked_offline");
                LicenseSelfTest.report("locked in the world: " + LicenseSelfTest.sectionsOn() + "; chat line said: " + License.chatSaidForTest() + ", lines: " + LicenseSelfTest.chatLines(mc));
                return true;
            }
        }));
        s.add(LicenseSelfTest.menuShot("license_14_locked_ambience", "ambience", false));
        s.add(LicenseSelfTest.menuShot("license_14_page_locked", "license", true));
        s.add(LicenseSelfTest.scenario("{\"offline\": false}"));
        s.add(LicenseSelfTest.stats("before coming back online"));
        s.add(LicenseSelfTest.restart("back online", 0L));
        s.add(LicenseSelfTest.settle("online again (the token is new enough: no check)", License.Kind.ACTIVE));
        s.add(LicenseSelfTest.waitPack());
        s.add(LicenseSelfTest.stats("after coming back (no new download)"));
        s.add(LicenseSelfTest.scenario("{\"mojang\": \"down\"}"));
        s.add(LicenseSelfTest.checkAgain("MOJANG_UNAVAILABLE"));
        s.add(LicenseSelfTest.settle("Mojang's session server down", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.act("the next tries", new Step(){

            @Override
            public boolean run(Minecraft mc) {
                License.checkNowForTest();
                return true;
            }
        }));
        s.add(LicenseSelfTest.settle("tried again (2nd)", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                License.checkNowForTest();
                return true;
            }
        }));
        s.add(LicenseSelfTest.settle("tried again (3rd)", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                License.checkNowForTest();
                return true;
            }
        }));
        s.add(LicenseSelfTest.settle("tried again (4th)", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                License.checkNowForTest();
                return true;
            }
        }));
        s.add(LicenseSelfTest.settle("tried again (5th)", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.scenario("{\"mojang\": \"ok\", \"rateLimit\": 120}"));
        s.add(LicenseSelfTest.checkAgain("RATE_LIMITED with Retry-After 120"));
        s.add(LicenseSelfTest.settle("rate limited", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.scenario("{\"rateLimit\": 0}"));
        s.add(LicenseSelfTest.act("the join not recorded by Mojang", new Step(){

            @Override
            public boolean run(Minecraft mc) {
                joinMode = "skip";
                return true;
            }
        }));
        s.add(LicenseSelfTest.checkAgain("NOT_PROVEN"));
        s.add(LicenseSelfTest.settle("not proven", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                joinMode = "ok";
                return true;
            }
        }));
        s.add(LicenseSelfTest.scenario("{\"expireChallenges\": true}"));
        s.add(LicenseSelfTest.checkAgain("CHALLENGE_EXPIRED"));
        s.add(LicenseSelfTest.settle("challenge expired", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.scenario("{\"expireChallenges\": false, \"badRequest\": true}"));
        s.add(LicenseSelfTest.checkAgain("BAD_REQUEST"));
        s.add(LicenseSelfTest.settle("bad request (no retry soon)", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.scenario("{\"badRequest\": false, \"versions\": []}"));
        s.add(LicenseSelfTest.checkAgain("MOD_VERSION_UNKNOWN"));
        s.add(LicenseSelfTest.settle("version unknown", License.Kind.OFFLINE));
        s.add(LicenseSelfTest.scenario("{\"versions\": null}"));
        s.add(LicenseSelfTest.checkAgain("all well again"));
        s.add(LicenseSelfTest.settle("all well", License.Kind.ACTIVE));
        s.add(LicenseSelfTest.act("an updated pack, its download cut halfway", new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                long half = AssetSource.pack().file().length() / 2L;
                LicenseSelfTest.admin("scenario", "{\"variant\": \"update1\", \"cutAfter\": " + half + "}");
                License.checkAgain();
                return true;
            }
        }));
        s.add(new Step(){

            @Override
            public boolean run(Minecraft mc) {
                if (License.busy() || License.downloadPercent() >= 0 || License.packError() == null || waited < 4) {
                    return false;
                }
                File[] dirs = License.dirsForTest();
                LicenseSelfTest.report("download cut: " + LicenseSelfTest.state() + "; packs " + LicenseSelfTest.list(dirs[1]));
                License.packNowForTest();
                return true;
            }
        });
        s.add(LicenseSelfTest.waitPack());
        s.add(LicenseSelfTest.stats("the download went on"));
        s.add(LicenseSelfTest.act("a damaged pack", new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                LicenseSelfTest.admin("scenario", "{\"variant\": \"update2\", \"corrupt\": true}");
                License.checkAgain();
                return true;
            }
        }));
        s.add(LicenseSelfTest.packFailed("damaged pack"));
        s.add(LicenseSelfTest.stats("damaged: downloaded twice, refused twice"));
        s.add(LicenseSelfTest.act("an altered pack (another file than the website names)", new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                LicenseSelfTest.admin("scenario", "{\"variant\": \"update3\", \"corrupt\": false, \"serveVariant\": \"altered\"}");
                License.checkAgain();
                return true;
            }
        }));
        s.add(LicenseSelfTest.packFailed("altered pack"));
        s.add(LicenseSelfTest.scenario("{\"serveVariant\": null, \"packMissing\": true}"));
        s.add(LicenseSelfTest.checkAgain("PACK_NOT_FOUND"));
        s.add(LicenseSelfTest.packFailed("pack not found"));
        s.add(LicenseSelfTest.scenario("{\"packMissing\": false, \"rejectTokens\": true}"));
        s.add(LicenseSelfTest.checkAgain("TOKEN_INVALID"));
        s.add(LicenseSelfTest.packFailed("token refused"));
        s.add(LicenseSelfTest.scenario("{\"rejectTokens\": false, \"fullDownloadsLeft\": 0}"));
        s.add(LicenseSelfTest.checkAgain("RATE_LIMITED downloads"));
        s.add(LicenseSelfTest.packFailed("too many downloads"));
        s.add(LicenseSelfTest.scenario("{\"fullDownloadsLeft\": 10}"));
        s.add(LicenseSelfTest.checkAgain("all well again"));
        s.add(LicenseSelfTest.waitPack());
        s.add(LicenseSelfTest.scenario("{\"overlayTag\": \"second\"}"));
        s.add(LicenseSelfTest.checkAgain("a new license: its own overlay"));
        s.add(LicenseSelfTest.waitPack());
        s.add(LicenseSelfTest.stats("the new overlay alone downloaded"));
        s.add(LicenseSelfTest.scenario("{\"overlayTag\": \"third\", \"staleOverlay\": true}"));
        s.add(LicenseSelfTest.checkAgain("an overlay made for another license"));
        s.add(LicenseSelfTest.packFailed("stale overlay"));
        s.add(LicenseSelfTest.stats("stale overlay: checked again, then downloaded twice more, refused"));
        s.add(LicenseSelfTest.scenario("{\"staleOverlay\": false}"));
        s.add(LicenseSelfTest.checkAgain("all well again"));
        s.add(LicenseSelfTest.waitPack());
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                File[] dirs = License.dirsForTest();
                LicenseSelfTest.report("the packs folder: " + LicenseSelfTest.list(dirs[1]));
                return true;
            }
        }));
        s.add(LicenseSelfTest.act("the license revoked", new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                LicenseSelfTest.admin("scenario", "{\"licenses\": {\"" + uuid + "\": \"none\", \"" + LicenseSelfTest.ALT_UUID + "\": \"active\"}}");
                License.checkAgain();
                return true;
            }
        }));
        s.add(LicenseSelfTest.settle("revoked", License.Kind.NOT_LICENSED));
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                File[] dirs = License.dirsForTest();
                LicenseSelfTest.report("token deleted " + !new File(dirs[0], uuid + ".token").isFile() + "; " + LicenseSelfTest.sectionsOn() + "; chat lines: " + LicenseSelfTest.chatLines(mc));
                SelfTest.screenshotKeepChat(mc, "license_6_revoked");
                return true;
            }
        }));
        s.add(LicenseSelfTest.menuShot("license_15_page_revoked", "license", true));
        s.add(LicenseSelfTest.act("the account blocked", new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                LicenseSelfTest.admin("scenario", "{\"licenses\": {\"" + uuid + "\": \"blocked\", \"" + LicenseSelfTest.ALT_UUID + "\": \"active\"}}");
                License.checkAgain();
                return true;
            }
        }));
        s.add(LicenseSelfTest.settle("blocked", License.Kind.LOCKED));
        s.add(LicenseSelfTest.menuShot("license_16_page_blocked", "license", true));
        s.add(LicenseSelfTest.switchTo(ALT_NAME, ALT_UUID));
        s.add(LicenseSelfTest.settle("switched to another licensed account", License.Kind.ACTIVE));
        s.add(LicenseSelfTest.waitPack());
        s.add(LicenseSelfTest.switchTo(NONE_NAME, NONE_UUID));
        s.add(LicenseSelfTest.settle("switched to an account without a license", License.Kind.NOT_LICENSED));
        s.add(LicenseSelfTest.switchTo(OFFLINE_NAME, OFFLINE_UUID));
        s.add(LicenseSelfTest.settle("switched to an offline-mode account", License.Kind.LOCKED));
        s.add(LicenseSelfTest.menuShot("license_17_page_sign_in", "license", true));
        s.add(LicenseSelfTest.act("back to the first account, licensed again", new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                LicenseSelfTest.admin("scenario", "{\"licenses\": {\"" + uuid + "\": \"active\", \"" + LicenseSelfTest.ALT_UUID + "\": \"active\"}}");
                ReflectionHelper.setPrivateValue(Minecraft.class, (Object)mc, (Object)own, (String[])new String[]{"session", "field_71449_j"});
                return true;
            }
        }));
        s.add(LicenseSelfTest.settle("the first account again", License.Kind.ACTIVE));
        s.add(LicenseSelfTest.waitPack());
        s.add(LicenseSelfTest.stats("in all"));
        s.add(LicenseSelfTest.act(null, new Step(){

            @Override
            public boolean run(Minecraft mc) throws Exception {
                JsonObject r = LicenseSelfTest.admin("requests", null);
                int n = r.getAsJsonArray("requests").size();
                LicenseSelfTest.report("requests the mock got: " + n + "; session joins " + joins);
                LicenseSelfTest.report("frames: " + LicenseSelfTest.frames());
                SelfTest.screenshot(mc, "license_7_end");
                return true;
            }
        }));
        return s;
    }

    static void frame() {
        boolean busy;
        long now = System.nanoTime();
        long gap = lastFrameNs == 0L ? 0L : now - lastFrameNs;
        lastFrameNs = now;
        if (skipFrames > 0) {
            --skipFrames;
            return;
        }
        if (gap <= 0L || !frameWatch) {
            return;
        }
        boolean bl = busy = License.busy() || License.downloadPercent() >= 0;
        if (busy) {
            ++framesBusy;
            if (gap > 50000000L) {
                ++busyOver50;
            }
            if (gap > longestBusyNs) {
                longestBusyNs = gap;
                longestBusyAt = "step " + at;
            }
        } else {
            ++framesIdle;
            if (gap > longestIdleNs) {
                longestIdleNs = gap;
                longestIdleAt = "step " + at;
            }
        }
    }

    static String frames() {
        return String.format(Locale.ROOT, "%d frames while the license worked, the longest %.1f ms (%s), %d over 50 ms; %d frames otherwise, the longest %.1f ms (%s)", framesBusy, (double)longestBusyNs / 1000000.0, longestBusyAt, busyOver50, framesIdle, (double)longestIdleNs / 1000000.0, longestIdleAt);
    }

    private static String sectionsOn() {
        int on = 0;
        int switched = 0;
        for (Module m : FuriahsVisuals.instance.getModules().getModules()) {
            on += m.isEnabled() ? 1 : 0;
            switched += m.isSwitchedOn() ? 1 : 0;
        }
        return on + " sections running (" + switched + " switched on)";
    }

    private static Step menuShot(final String name, final String page, final boolean close) {
        return new Step(){

            @Override
            public boolean run(Minecraft mc) {
                if (waited == 0) {
                    if (!(mc.field_71462_r instanceof FuriahScreen)) {
                        mc.func_147108_a((GuiScreen)new FuriahScreen(mc.field_71462_r));
                    }
                    return false;
                }
                FuriahScreen s = (FuriahScreen)mc.field_71462_r;
                if (waited == 4) {
                    if ("license".equals(page)) {
                        s.revealLicenseForTest();
                    } else {
                        s.selectModuleForTest(page);
                    }
                    return false;
                }
                if (waited < 45) {
                    return false;
                }
                SelfTest.screenshotKeepChat(mc, name);
                String banner = s.lockBannerForTest();
                String click = "license".equals(page) ? "" : "; a click on the header's switch " + (s.clickHeaderSwitchForTest() ? "MOVED it" : "left it");
                LicenseSelfTest.report(name + ": banner " + (banner == null ? "none" : "\"" + banner + "\"") + click + "; " + LicenseSelfTest.sectionsOn());
                if (close) {
                    mc.func_147108_a(null);
                }
                return true;
            }
        };
    }

    private static Step waitPack() {
        return new Step(){

            @Override
            public boolean run(Minecraft mc) {
                if (waited < 30 || License.busy() || License.downloadPercent() >= 0 || !AssetSource.ready() || License.packError() != null) {
                    return false;
                }
                LicenseSelfTest.report("pack in use: " + LicenseSelfTest.state());
                return true;
            }
        };
    }

    private static Step packFailed(final String what) {
        return new Step(){

            @Override
            public boolean run(Minecraft mc) {
                if (waited < 30 || License.busy() || License.downloadPercent() >= 0 || License.packError() == null) {
                    return false;
                }
                LicenseSelfTest.report(what + ": " + LicenseSelfTest.state());
                return true;
            }
        };
    }

    private static Step switchTo(final String n, final String id) {
        return LicenseSelfTest.act("the game's account is now " + n, new Step(){

            @Override
            public boolean run(Minecraft mc) {
                ReflectionHelper.setPrivateValue(Minecraft.class, (Object)mc, (Object)new Session(n, id, "fv-test-alt-session", "mojang"), (String[])new String[]{"session", "field_71449_j"});
                return true;
            }
        });
    }

    private static WeaponsModule weapons() {
        return (WeaponsModule)FuriahsVisuals.instance.getModules().get("weapons");
    }

    private static int chatLines(Minecraft mc) {
        int n = 0;
        for (ChatLine l : ((AccessorGuiNewChat)mc.field_71456_v.func_146158_b()).getFvChatLines()) {
            if (!l.func_151461_a().func_150260_c().startsWith("Furiah's Visuals: visuals locked")) continue;
            ++n;
        }
        return n;
    }

    private static String list(File dir) {
        Object[] names = dir == null ? null : dir.list();
        return names == null ? "[]" : Arrays.toString(names);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static byte[] readAll(InputStream in) throws IOException {
        try {
            int r;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[65536];
            while ((r = in.read(buf)) > 0) {
                out.write(buf, 0, r);
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
        finally {
            in.close();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static JsonObject admin(String what, String body) throws IOException {
        String base = BuildInfo.get().apiBase;
        int slash = base.indexOf(47, base.indexOf("://") + 3);
        URL url = new URL((slash < 0 ? base : base.substring(0, slash)) + "/admin/" + what);
        HttpsURLConnection c = (HttpsURLConnection)url.openConnection();
        c.setConnectTimeout(5000);
        c.setReadTimeout(30000);
        try {
            String text;
            int status;
            if (body != null) {
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                byte[] b = body.getBytes(StandardCharsets.UTF_8);
                c.setFixedLengthStreamingMode(b.length);
                OutputStream o = c.getOutputStream();
                o.write(b);
                o.close();
            }
            InputStream in = (status = c.getResponseCode()) >= 400 ? c.getErrorStream() : c.getInputStream();
            String string = text = in == null ? "" : new String(LicenseSelfTest.readAll(in), StandardCharsets.UTF_8);
            if (status != 200) {
                throw new IOException("the mock answered " + status + ": " + text);
            }
            JsonElement e = new JsonParser().parse(text);
            JsonObject jsonObject = e.getAsJsonObject();
            return jsonObject;
        }
        finally {
            c.disconnect();
        }
    }

    static {
        longestBusyAt = "";
        longestIdleAt = "";
        frameWatch = true;
    }

    private static interface Step {
        public boolean run(Minecraft var1) throws Exception;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.inventory.GuiInventory
 *  net.minecraft.client.network.NetworkPlayerInfo
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.client.renderer.texture.ITextureObject
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuNav;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.image.ImageLoader;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.misc.skins.SkinImage;
import com.furiah.visuals.module.misc.skins.SkinLibrary;
import com.furiah.visuals.module.misc.skins.Skins;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.data.TrustedHttp;
import com.furiah.visuals.module.weapons.RadialWheel;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

final class SkinsSelfTest {
    private static int step;
    private static int waited;
    private static File input;
    private static Density.Mode viewBefore;
    private static boolean miscBefore;
    private static List<String> recentBefore;
    private static SkinLibrary.Entry classic;
    private static SkinLibrary.Entry slim;
    private static SkinLibrary.Entry legacy;
    private static SkinLibrary.Entry hd;
    private static int textureBeforeReload;
    private static final String[] FILES;
    private static int moreStep;
    private static final String TOKEN = "fv-test-token-7f3a91c2e8";
    private static int quick;
    private static boolean islandBefore;
    private static int sub;
    private static final String NOTCH = "069a79f444e94726a5befca90e38aaf5";

    private SkinsSelfTest() {
    }

    private static MiscModule misc() {
        return (MiscModule)FuriahsVisuals.instance.getModules().get("misc");
    }

    private static Skins skins() {
        return SkinsSelfTest.misc().skins;
    }

    private static SkinLibrary lib() {
        return SkinsSelfTest.skins().library();
    }

    static int step(Minecraft mc) {
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/time set 6000");
                SelfTest.command(mc, "/weather clear");
                mc.field_71474_y.field_74320_O = 0;
                mc.field_71439_g.field_71071_by.field_70461_c = 0;
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.0 minecraft:air");
                miscBefore = SkinsSelfTest.misc().isEnabled();
                SkinsSelfTest.misc().setEnabled(true);
                recentBefore = new ArrayList<String>(SkinsSelfTest.lib().recent());
                SkinsSelfTest.lib().clearRecent();
                SkinsSelfTest.clearFolder(SkinsSelfTest.lib().getDir());
                input = new File(mc.field_71412_D, "skin-test");
                SkinsSelfTest.clearFolder(input);
                try {
                    SkinsSelfTest.makeFiles(input);
                }
                catch (IOException e) {
                    SelfTest.report("skins: could not make the test files: " + e);
                }
                SkinsSelfTest.lib().refresh();
                SkinsSelfTest.lib().messagesForTest(true);
                for (String f : FILES) {
                    SkinsSelfTest.lib().importFile(new File(input, f));
                }
                return 20;
            }
            case 1: {
                List<String> said = SkinsSelfTest.lib().messagesForTest(false);
                SelfTest.report("skins: added " + SkinsSelfTest.lib().entries().size() + " skins (expected 8: classic64, slim64, legacy, hd128, hd256, hd512, hd1024, solidhat)");
                SkinLibrary.Entry h1024 = SkinsSelfTest.lib().byName("hd1024");
                SkinLibrary.Entry h512 = SkinsSelfTest.lib().byName("hd512");
                SkinLibrary.Entry h256 = SkinsSelfTest.lib().byName("hd256");
                SelfTest.report("skins: HD sizes: " + (h256 == null ? "missing" : Integer.valueOf(h256.size)) + ", " + (h512 == null ? "missing" : Integer.valueOf(h512.size)) + ", " + (h1024 == null ? "missing" : Integer.valueOf(h1024.size)) + " (expected 256, 512, 1024)");
                for (String m : said) {
                    SelfTest.report("skins: said: " + m);
                }
                SelfTest.report("skins: (expected: Added for the five; wrong.png the size message with 300\u00d7200; dup.png Already in your library: classic64; photo.jpg Skins are PNG images)");
                classic = SkinsSelfTest.lib().byName("classic64");
                slim = SkinsSelfTest.lib().byName("slim64");
                legacy = SkinsSelfTest.lib().byName("legacy");
                hd = SkinsSelfTest.lib().byName("hd128");
                SelfTest.report("skins: models: classic64 " + SkinsSelfTest.model(classic) + ", slim64 " + SkinsSelfTest.model(slim) + ", legacy " + SkinsSelfTest.model(legacy) + ", hd128 " + SkinsSelfTest.model(hd) + " (expected Classic, Slim, Classic, Classic); hd128 HD " + (hd != null && hd.hd()) + " size " + (hd == null ? -1 : SkinsSelfTest.hd.size) + " (expected true 128)");
                SkinsSelfTest.processing();
                return 5;
            }
            case 2: {
                SkinsSelfTest.skins().wear(classic);
                waited = 0;
                return 2;
            }
            case 3: {
                if (SkinHooks.worn() == null && waited++ < 40) {
                    --step;
                    return 2;
                }
                SelfTest.report("skins: wearing classic64: " + SkinsSelfTest.wearing(mc, classic) + " (expected yours, default, info yours, wide renderer)");
                mc.field_71474_y.field_74320_O = 2;
                SelfTest.aim(mc, 0.0f, 10.0f);
                return 20;
            }
            case 4: {
                SelfTest.screenshot(mc, "skins_01_front_classic");
                SkinsSelfTest.skins().wear(slim);
                waited = 0;
                return 2;
            }
            case 5: {
                if (!(SkinHooks.worn() != null && SkinHooks.worn().equals((Object)slim.location()) || waited++ >= 40)) {
                    --step;
                    return 2;
                }
                SelfTest.report("skins: wearing slim64: " + SkinsSelfTest.wearing(mc, slim) + " (expected yours, slim, info yours, slim renderer)");
                return 20;
            }
            case 6: {
                SelfTest.screenshot(mc, "skins_02_front_slim");
                SkinsSelfTest.skins().wear(hd);
                return 20;
            }
            case 7: {
                SelfTest.report("skins: wearing hd128: " + SkinsSelfTest.wearing(mc, hd) + " (expected yours, default, info yours, wide renderer)");
                SelfTest.screenshot(mc, "skins_03_front_hd");
                SkinsSelfTest.skins().wear(legacy);
                return 20;
            }
            case 8: {
                SelfTest.screenshot(mc, "skins_04_front_legacy");
                mc.field_71474_y.field_74320_O = 0;
                SelfTest.aim(mc, 0.0f, 50.0f);
                return 20;
            }
            case 9: {
                SelfTest.screenshot(mc, "skins_05_first_person_arm");
                SelfTest.command(mc, "/gamemode 0");
                return 10;
            }
            case 10: {
                mc.func_147108_a((GuiScreen)new GuiInventory((EntityPlayer)mc.field_71439_g));
                return 20;
            }
            case 11: {
                SelfTest.screenshot(mc, "skins_06_inventory");
                mc.func_147108_a(null);
                SelfTest.command(mc, "/gamemode 1");
                SelfTest.command(mc, "/scoreboard objectives add fvskins dummy");
                SelfTest.command(mc, "/scoreboard objectives setdisplay list fvskins");
                KeyBinding.func_74510_a((int)mc.field_71474_y.field_74321_H.func_151463_i(), (boolean)true);
                return 10;
            }
            case 12: {
                SelfTest.screenshot(mc, "skins_07_tab_list");
                KeyBinding.func_74510_a((int)mc.field_71474_y.field_74321_H.func_151463_i(), (boolean)false);
                SelfTest.command(mc, "/scoreboard objectives remove fvskins");
                SelfTest.report("skins: the previews' own skin: " + (legacy.location().equals((Object)SkinHooks.ownSkin()) ? "the custom one" : SkinHooks.ownSkin()) + ", slim " + SkinHooks.ownSlim() + " (expected the custom one, false)");
                textureBeforeReload = SkinsSelfTest.glId(legacy.location());
                mc.func_110436_a();
                return 40;
            }
            case 13: {
                int after = SkinsSelfTest.glId(legacy.location());
                SelfTest.report("skins: after F3+T: the texture " + (after > 0 && after == textureBeforeReload ? "kept" : "lost (" + textureBeforeReload + " -> " + after + ")") + ", still worn " + legacy.location().equals((Object)mc.field_71439_g.func_110306_p()) + " (expected kept, true)");
                SkinsSelfTest.skins().delete(legacy);
                return 4;
            }
            case 14: {
                SelfTest.report("skins: deleted the one worn: shown " + SkinsSelfTest.lib().entries().size() + " skins, Use a Custom Skin " + SkinsSelfTest.skins().on.get() + ", the game's skin " + (SkinHooks.worn() == null ? "the account's" : "still custom") + ", Undo for " + SkinsSelfTest.name(SkinsSelfTest.lib().undoEntry()) + " (expected 7, false, the account's, legacy)");
                SkinsSelfTest.skins().undo();
                return 10;
            }
            case 15: {
                SelfTest.report("skins: Undo: " + SkinsSelfTest.lib().entries().size() + " skins, wearing legacy " + SkinsSelfTest.skins().wearing(legacy) + ", the game's skin " + (legacy.location().equals((Object)SkinHooks.worn()) ? "legacy" : String.valueOf(SkinHooks.worn())) + " (expected 8, true, legacy)");
                SkinsSelfTest.lib().rename(classic, "  My Classic  ");
                SkinsSelfTest.lib().setSlim(hd, true);
                SkinsSelfTest.skins().changed(hd);
                SkinsSelfTest.lib().setFavorite(slim, true);
                return 30;
            }
            case 16: {
                String json = SkinsSelfTest.readJson();
                SelfTest.report("skins: library.json: name \"My Classic\" " + json.contains("\"My Classic\"") + ", hd128 slim " + json.replaceAll("\\s", "").contains("\"file\":\"hd128.png\",\"model\":\"slim\"") + ", a favorite " + json.contains("\"favorite\": true") + " (expected true, true, true)");
                SkinLibrary again = new SkinLibrary(SkinsSelfTest.lib().getDir());
                again.load();
                SelfTest.report("skins: read back by a new library: " + again.entries().size() + " skins, " + SkinsSelfTest.names(again.sorted(SkinLibrary.Sort.NAME, false, null)) + " (expected 8: hd1024, hd128, hd256, hd512, legacy, My Classic, slim64, solidhat)");
                SelfTest.report("skins: Recently used, favorites first: " + SkinsSelfTest.names(SkinsSelfTest.lib().sorted(SkinLibrary.Sort.RECENT, true, null)) + " (expected slim64 first (the favorite), then legacy, hd128...)");
                SelfTest.report("skins: filter 'cla': " + SkinsSelfTest.names(SkinsSelfTest.lib().sorted(SkinLibrary.Sort.NAME, true, "cla")) + " (expected My Classic)");
                SkinsSelfTest.lib().messagesForTest(false);
                SkinsSelfTest.skins().worn.set("0123456789abcdef0123456789abcdef01234567|NotInTheLibrary");
                return 10;
            }
            case 17: {
                SelfTest.report("skins: a preset's skin that isn't there: the game's skin " + (SkinHooks.worn() == null ? "the account's" : "custom") + ", picked " + SkinsSelfTest.name(SkinsSelfTest.skins().wornEntry()) + " (expected the account's, none; chat says it once)");
                SkinsSelfTest.skins().wear(classic);
                return 10;
            }
            case 18: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 19: {
                viewBefore = MenuPrefs.VIEW_THEME.get();
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("misc");
                MenuNav.openPage(SkinsSelfTest.misc(), "skins");
                return 40;
            }
            case 20: {
                SelfTest.report("skins: the tab: " + SelfTest.screen(mc).subPageForTest() + " (expected skins)");
                SelfTest.screenshot(mc, "skins_10_tab");
                SelfTest.screen(mc).revealSettingForTest("skin.library");
                return 30;
            }
            case 21: {
                SelfTest.screenshot(mc, "skins_11_library");
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                return 30;
            }
            case 22: {
                SelfTest.screenshot(mc, "skins_12_library_compact");
                SelfTest.screen(mc).densityForTest(Density.Mode.DENSE);
                return 30;
            }
            case 23: {
                SelfTest.screenshot(mc, "skins_13_library_dense");
                SelfTest.screen(mc).densityForTest(viewBefore);
                SelfTest.screen(mc).searchForTest("slim64");
                return 8;
            }
            case 24: {
                SelfTest.report("skins: search 'slim64': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("hd skin");
                return 8;
            }
            case 25: {
                int wait;
                if (sub == 0) {
                    SelfTest.report("skins: search 'hd skin': " + SelfTest.screen(mc).searchRowsForTest());
                    SelfTest.screen(mc).searchForTest("");
                }
                if ((wait = SkinsSelfTest.playerSearch(mc)) >= 0) {
                    --step;
                    return wait;
                }
                mc.func_147108_a(null);
                return 10;
            }
            case 26: {
                int wait = SkinsSelfTest.quickSwitch(mc);
                if (wait >= 0) {
                    --step;
                    return wait;
                }
                wait = SkinsSelfTest.more(mc);
                if (wait >= 0) {
                    --step;
                    return wait;
                }
                SkinsSelfTest.skins().wearAccount();
                SkinsSelfTest.skins().worn.set("");
                for (SkinLibrary.Entry e : SkinsSelfTest.lib().entries()) {
                    SkinsSelfTest.skins().delete(e);
                    SkinsSelfTest.lib().finishDelete();
                }
                SkinsSelfTest.lib().recentForTest(recentBefore);
                SkinsSelfTest.misc().setEnabled(miscBefore);
                mc.field_71474_y.field_74320_O = 0;
                return 10;
            }
            case 27: {
                SelfTest.report("skins: put back: " + SkinsSelfTest.lib().entries().size() + " skins, the game's skin " + (SkinHooks.worn() == null ? "the account's" : "custom") + ", recent searches as before " + SkinsSelfTest.lib().recent().equals(recentBefore) + " (expected 0, the account's, true)");
                SkinsSelfTest.clearFolder(input);
                input.delete();
                return 1;
            }
        }
        return -1;
    }

    private static TrustedHttp.Answer answer(int status, int retry, String body) {
        return new TrustedHttp.Answer(status, retry, body.getBytes(StandardCharsets.UTF_8));
    }

    private static boolean searching(Skins s, int limit) {
        return s.searchStateForTest().startsWith("searching") && waited++ < limit;
    }

    private static int more(Minecraft mc) {
        Skins s = SkinsSelfTest.skins();
        switch (moreStep++) {
            case 0: {
                try {
                    SkinsSelfTest.write(new File(SkinsSelfTest.lib().getDir(), "dropped.png"), 64, 64, SkinsSelfTest.tint(SkinsSelfTest.pattern(64, 64, true, false), 0x404040));
                }
                catch (IOException e) {
                    SelfTest.report("skins: could not write dropped.png: " + e);
                }
                SkinsSelfTest.lib().refresh();
                return 15;
            }
            case 1: {
                SkinLibrary.Entry d = SkinsSelfTest.lib().byName("dropped");
                SelfTest.report("skins: a PNG dropped into the folder, then Reload: " + (d == null ? "missing" : d.name + " " + (Object)((Object)d.source) + " " + (Object)((Object)d.state) + " " + SkinsSelfTest.model(d)) + " (expected dropped FOLDER READY Slim)");
                s.wear(SkinsSelfTest.lib().byName("My Classic"));
                SelfTest.command(mc, "/kill");
                return 20;
            }
            case 2: {
                if (mc.field_71439_g.field_70128_L || mc.field_71439_g.func_110143_aJ() <= 0.0f) {
                    mc.field_71439_g.func_71004_bE();
                }
                mc.func_147108_a(null);
                return 40;
            }
            case 3: {
                SkinLibrary.Entry mine = SkinsSelfTest.lib().byName("My Classic");
                SelfTest.report("skins: after dying and respawning: your skin " + (mine != null && mine.location().equals((Object)mc.field_71439_g.func_110306_p()) ? "still My Classic" : String.valueOf(mc.field_71439_g.func_110306_p())) + " (expected still My Classic)");
                TestDummy.spawnQuietly(mc);
                return 20;
            }
            case 4: {
                EntityOtherPlayerMP d = TestDummy.get();
                ResourceLocation ds = d == null ? null : d.func_110306_p();
                SelfTest.report("skins: the test dummy's skin: " + (d == null ? "no dummy" : (ds != null && ds.equals((Object)SkinHooks.worn()) ? "yours (wrong)" : "its own")) + " (expected its own)");
                TestDummy.remove(mc, false);
                SkinLibrary.Entry hd = SkinsSelfTest.lib().byName("hd128");
                s.worn.set(hd.hash + "|hd128");
                s.on.set(true);
                return 10;
            }
            case 5: {
                SkinLibrary.Entry hd = SkinsSelfTest.lib().byName("hd128");
                SelfTest.report("skins: a preset naming hd128: wearing it " + s.wearing(hd) + " (expected true)");
                Skins.searchAnswersForTest(new Function<String, TrustedHttp.Answer>(){

                    @Override
                    public TrustedHttp.Answer apply(String url) {
                        return SkinsSelfTest.answer(429, 3, "");
                    }
                });
                s.forgetSearchesForTest();
                s.searchForTest("BusyTester");
                waited = 0;
                return 3;
            }
            case 6: {
                if (SkinsSelfTest.searching(s, 40)) {
                    --moreStep;
                    return 3;
                }
                SelfTest.report("skins: Mojang busy (made up): " + s.searchStateForTest() + " (expected busy (Mojang is busy, try again in 3 seconds.))");
                Skins.searchAnswersForTest(new Function<String, TrustedHttp.Answer>(){

                    @Override
                    public TrustedHttp.Answer apply(String url) {
                        return null;
                    }
                });
                s.forgetSearchesForTest();
                s.searchForTest("OfflineTester");
                waited = 0;
                return 3;
            }
            case 7: {
                byte[] slimPng;
                if (SkinsSelfTest.searching(s, 40)) {
                    --moreStep;
                    return 3;
                }
                SelfTest.report("skins: no network (made up): " + s.searchStateForTest() + " (expected offline (Can't reach Mojang right now.))");
                try {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    BufferedImage img = new BufferedImage(64, 64, 2);
                    img.setRGB(0, 0, 64, 64, SkinsSelfTest.tint(SkinsSelfTest.pattern(64, 64, true, false), 0x505050), 0, 64);
                    ImageIO.write((RenderedImage)img, "png", out);
                    slimPng = out.toByteArray();
                }
                catch (IOException e) {
                    SelfTest.report("skins: could not make the slim profile's skin: " + e);
                    return 1;
                }
                String textures = "{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/0f1e2d3c4b5a\",\"metadata\":{\"model\":\"slim\"}}}}";
                final String profile = "{\"id\":\"0123456789abcdef0123456789abcdef\",\"name\":\"SlimTester\",\"properties\":[{\"name\":\"textures\",\"value\":\"" + Base64.getEncoder().encodeToString(textures.getBytes(StandardCharsets.UTF_8)) + "\"}]}";
                Skins.searchAnswersForTest(new Function<String, TrustedHttp.Answer>(){

                    @Override
                    public TrustedHttp.Answer apply(String url) {
                        if (url.contains("api.mojang.com")) {
                            return SkinsSelfTest.answer(200, 0, "{\"id\":\"0123456789abcdef0123456789abcdef\",\"name\":\"SlimTester\"}");
                        }
                        if (url.contains("sessionserver.mojang.com")) {
                            return SkinsSelfTest.answer(200, 0, profile);
                        }
                        if (url.startsWith("https://textures.minecraft.net/")) {
                            return new TrustedHttp.Answer(200, 0, slimPng);
                        }
                        return SkinsSelfTest.answer(404, 0, "");
                    }
                });
                s.forgetSearchesForTest();
                s.searchForTest("SlimTester");
                waited = 0;
                return 3;
            }
            case 8: {
                if (SkinsSelfTest.searching(s, 40)) {
                    --moreStep;
                    return 3;
                }
                SelfTest.report("skins: a profile with the slim model (made up): " + s.searchStateForTest() + " (expected found SlimTester slim 64)");
                Skins.searchAnswersForTest(null);
                s.forgetSearchesForTest();
                s.searchForTest("jeb_");
                waited = 0;
                return 5;
            }
            case 9: {
                if (SkinsSelfTest.searching(s, 60)) {
                    --moreStep;
                    return 5;
                }
                SelfTest.report("skins: search 'jeb_': " + s.searchStateForTest() + " (expected found jeb_ with his profile's model; or offline)");
                Skins.availableForTest(true);
                Skins.accountAnswersForTest(TOKEN, new BiFunction<Integer, String, TrustedHttp.Answer>(){

                    @Override
                    public TrustedHttp.Answer apply(Integer n, String variant) {
                        return n == 1 ? SkinsSelfTest.answer(429, 1, "") : SkinsSelfTest.answer(200, 0, "{}");
                    }
                });
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                boolean bl = islandBefore = wm != null && wm.isEnabled();
                if (wm != null) {
                    wm.setEnabled(true);
                }
                s.uploadToAccount(SkinsSelfTest.lib().byName("My Classic"));
                waited = 0;
                return 5;
            }
            case 10: {
                if (s.uploadingForTest() && waited++ < 80) {
                    --moreStep;
                    return 5;
                }
                SkinLibrary.Entry mine = SkinsSelfTest.lib().byName("My Classic");
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                SelfTest.report("skins: Set as my account skin (a made-up token; Mojang busy once): " + s.accountMessageForTest() + "; " + Skins.uploadsForTest(TOKEN) + "; My Classic has the Account badge " + (mine != null && mine.account) + "; the island says " + (wm == null ? "(no WaterMark)" : wm.currentNoticeForTest()) + " (expected Your account skin is now My Classic...; 2 sent, header Bearer + the token; true; Account skin updated)");
                if (wm != null) {
                    wm.setEnabled(islandBefore);
                }
                s.uploadToAccount(SkinsSelfTest.lib().byName("hd128"));
                SelfTest.report("skins: an HD skin: " + s.accountMessageForTest() + " (expected HD skins can only be worn in the mod)");
                Skins.accountAnswersForTest(TOKEN, new BiFunction<Integer, String, TrustedHttp.Answer>(){

                    @Override
                    public TrustedHttp.Answer apply(Integer n, String variant) {
                        return SkinsSelfTest.answer(401, 0, "");
                    }
                });
                s.uploadToAccount(SkinsSelfTest.lib().byName("slim64"));
                waited = 0;
                return 5;
            }
            case 11: {
                if (s.uploadingForTest() && waited++ < 40) {
                    --moreStep;
                    return 5;
                }
                SelfTest.report("skins: an expired session (401, made up): " + s.accountMessageForTest() + " (expected Your session expired. Restart the game from the launcher.)");
                Skins.accountAnswersForTest(TOKEN, new BiFunction<Integer, String, TrustedHttp.Answer>(){

                    @Override
                    public TrustedHttp.Answer apply(Integer n, String variant) {
                        return SkinsSelfTest.answer(400, 0, "{\"errorMessage\":\"That skin is not allowed\"}");
                    }
                });
                s.uploadToAccount(SkinsSelfTest.lib().byName("slim64"));
                waited = 0;
                return 5;
            }
            case 12: {
                if (s.uploadingForTest() && waited++ < 40) {
                    --moreStep;
                    return 5;
                }
                SelfTest.report("skins: Mojang refuses (400, made up): " + s.accountMessageForTest() + " (expected Mojang refused it: That skin is not allowed)");
                Skins.accountAnswersForTest(TOKEN, new BiFunction<Integer, String, TrustedHttp.Answer>(){

                    @Override
                    public TrustedHttp.Answer apply(Integer n, String variant) {
                        return null;
                    }
                });
                s.uploadToAccount(SkinsSelfTest.lib().byName("slim64"));
                waited = 0;
                return 5;
            }
            case 13: {
                if (s.uploadingForTest() && waited++ < 40) {
                    --moreStep;
                    return 5;
                }
                SelfTest.report("skins: no network for the upload (made up): " + s.accountMessageForTest() + " (expected Can't reach Mojang right now.)");
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 14: {
                SelfTest.screen(mc).selectModuleForTest("misc");
                MenuNav.openPage(SkinsSelfTest.misc(), "skins");
                s.confirmForTest(SkinsSelfTest.lib().byName("slim64"));
                return 20;
            }
            case 15: {
                SelfTest.report("skins: the confirm step: " + (Popovers.isOpen() ? "open" : "not open") + " (expected open)");
                SelfTest.screenshot(mc, "skins_17_confirm");
                Popovers.close();
                mc.func_147108_a(null);
                SelfTest.report("skins: the made-up token in the log, the config, library.json and the presets: " + SkinsSelfTest.tokenFound(mc) + " (expected nowhere)");
                Skins.availableForTest(false);
                Skins.accountAnswersForTest(null, null);
                Skins.searchAnswersForTest(null);
                return 10;
            }
        }
        return -1;
    }

    private static String tokenFound(Minecraft mc) {
        ArrayList<File> files = new ArrayList<File>();
        files.add(new File(mc.field_71412_D, "logs/latest.log"));
        files.add(new File(mc.field_71412_D, "config/furiahsvisuals.json"));
        files.add(new File(SkinsSelfTest.lib().getDir(), "library.json"));
        File[] presets = new File(mc.field_71412_D, "config/furiahsvisuals/presets").listFiles();
        if (presets != null) {
            for (File p : presets) {
                if (!p.isFile()) continue;
                files.add(p);
            }
        }
        ArrayList<String> found = new ArrayList<String>();
        for (File f : files) {
            try {
                if (!f.isFile() || !new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).contains(TOKEN)) continue;
                found.add(f.getName());
            }
            catch (IOException iOException) {}
        }
        return found.isEmpty() ? "nowhere (" + files.size() + " files)" : "in " + found;
    }

    private static int quickSwitch(Minecraft mc) {
        Skins s = SkinsSelfTest.skins();
        RadialWheel wheel = s.wheel();
        SkinLibrary.Entry mine = SkinsSelfTest.lib().byName("My Classic");
        SkinLibrary.Entry hdSkin = SkinsSelfTest.lib().byName("hd128");
        SkinLibrary.Entry slimSkin = SkinsSelfTest.lib().byName("slim64");
        if (wheel == null || mine == null || hdSkin == null || slimSkin == null) {
            SelfTest.report("skins: quick switch skipped (wheel " + (wheel != null) + ", skins " + (mine != null) + (hdSkin != null) + (slimSkin != null) + ")");
            return -1;
        }
        switch (quick++) {
            case 0: {
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                boolean bl = islandBefore = wm != null && wm.isEnabled();
                if (wm != null) {
                    wm.setEnabled(true);
                }
                SkinsSelfTest.lib().setFavorite(mine, true);
                SkinsSelfTest.lib().setFavorite(hdSkin, true);
                SkinsSelfTest.lib().setFavorite(slimSkin, true);
                s.wear(mine);
                wheel.keyForTest(true);
                return 12;
            }
            case 1: {
                SelfTest.report("skins: the skin wheel held: " + wheel.describeForTest() + " (expected OPEN, lit 2: My Classic, the one worn)");
                SelfTest.screenshot(mc, "skins_16_skin_wheel");
                wheel.scrollForTest(1);
                return 4;
            }
            case 2: {
                SelfTest.report("skins: scrolled to " + wheel.litForTest() + " (expected 3: slim64)");
                wheel.keyForTest(false);
                return 8;
            }
            case 3: {
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                SelfTest.report("skins: let go: wearing slim64 " + s.wearing(slimSkin) + ", the game's skin " + (slimSkin.location().equals((Object)SkinHooks.worn()) ? "slim64" : String.valueOf(SkinHooks.worn())) + ", the island says " + (wm == null || !wm.isEnabled() ? "(WaterMark off)" : wm.currentNoticeForTest()) + " (expected true, slim64, Skin: slim64)");
                wheel.keyForTest(true);
                return 1;
            }
            case 4: {
                wheel.keyForTest(false);
                return 8;
            }
            case 5: {
                SelfTest.report("skins: Quick Swap (a tap): wearing My Classic " + s.wearing(mine) + " (expected true: back)");
                s.cycle(1);
                String a = s.wornEntry() == null ? "none" : s.wornEntry().name;
                s.cycle(-1);
                String b = s.wornEntry() == null ? "none" : s.wornEntry().name;
                s.cycle(1);
                s.cycle(1);
                String c = s.wornEntry() == null ? "none" : s.wornEntry().name;
                SelfTest.report("skins: Next Favorite: " + a + ", Previous: " + b + ", Next twice: " + c + " (expected slim64, My Classic, hd128: round the favorites by name)");
                wheel.keyForTest(null);
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                if (wm != null) {
                    wm.setEnabled(islandBefore);
                }
                return 4;
            }
        }
        return -1;
    }

    private static int playerSearch(Minecraft mc) {
        Skins s = SkinsSelfTest.skins();
        switch (sub++) {
            case 0: {
                s.searchForTest("ab");
                String a = s.searchStateForTest();
                s.searchForTest("bad name!");
                SelfTest.report("skins: search 'ab': " + a + "; 'bad name!': " + s.searchStateForTest() + " (expected refused: at least 3 letters; refused: letters, digits and underscores)");
                s.searchForTest("Notch");
                waited = 0;
                return 5;
            }
            case 1: {
                if (s.searchStateForTest().startsWith("searching") && waited++ < 60) {
                    --sub;
                    return 5;
                }
                SelfTest.report("skins: search 'Notch': " + s.searchStateForTest() + " (expected found Notch classic 64; or can't reach Mojang offline)");
                SelfTest.screen(mc).revealSettingForTest("skin.search");
                return 30;
            }
            case 2: {
                SelfTest.screenshot(mc, "skins_14_search_found");
                if (!s.searchStateForTest().startsWith("found")) {
                    sub = 6;
                    return 1;
                }
                s.tryOnForTest();
                return 10;
            }
            case 3: {
                SelfTest.report("skins: Try on: the search's skin shown " + s.triedShownForTest() + ", your player's skin " + (String.valueOf(mc.field_71439_g.func_110306_p()).contains("search_") ? "the one tried on" : String.valueOf(mc.field_71439_g.func_110306_p())) + " (expected true, the one tried on)");
                SelfTest.screen(mc).revealSettingForTest("skin.current");
                return 30;
            }
            case 4: {
                SelfTest.screenshot(mc, "skins_15_tried_on");
                s.saveForTest();
                return 30;
            }
            case 5: {
                SkinLibrary.Entry notch = SkinsSelfTest.lib().byName("Notch");
                SelfTest.report("skins: Save: in the library " + (notch != null) + (notch != null ? ", source " + (Object)((Object)notch.source) + ", wearing it " + s.wearing(notch) : "") + "; recent searches " + SkinsSelfTest.lib().recent() + " (expected true, SEARCH, true; [Notch])");
                return 1;
            }
            case 6: {
                s.searchForTest("zq9xw_nobody_77");
                waited = 0;
                return 5;
            }
            case 7: {
                if (s.searchStateForTest().startsWith("searching") && waited++ < 60) {
                    --sub;
                    return 5;
                }
                SelfTest.report("skins: search 'zq9xw_nobody_77': " + s.searchStateForTest() + " (expected no_player (No player called ...))");
                s.searchForTest("Notch");
                SelfTest.report("skins: 'Notch' again at once: " + s.searchStateForTest() + " (expected found, kept: no new lookup)");
                s.accountForTest(NOTCH);
                waited = 0;
                return 5;
            }
            case 8: {
                if (s.accountStateForTest().startsWith("searching") && waited++ < 60) {
                    --sub;
                    return 5;
                }
                SelfTest.report("skins: the account skin fetched: " + s.accountStateForTest() + " (expected found Notch; or offline)");
                return 10;
            }
        }
        return -1;
    }

    private static void processing() {
        String sizeMessage;
        int[] old = SkinsSelfTest.pattern(64, 32, false, false);
        SkinImage up = SkinImage.process(64, 32, old);
        boolean mirrored = up.argb[3348] == (old[1287] | 0xFF000000) && up.argb[3351] == (old[1284] | 0xFF000000);
        boolean arm = up.argb[3364] == (old[1327] | 0xFF000000) && up.argb[3367] == (old[1324] | 0xFF000000);
        int[] holes = SkinsSelfTest.pattern(64, 64, false, false);
        holes[585] = holes[585] & 0xFFFFFF;
        boolean solid = SkinImage.process((int)64, (int)64, (int[])holes).argb[585] >>> 24 == 255;
        int[] hat = SkinsSelfTest.pattern(64, 64, false, true);
        boolean emptied = SkinImage.process((int)64, (int)64, (int[])hat).argb[617] >>> 24 == 0;
        int[] kept = SkinsSelfTest.pattern(64, 64, false, false);
        boolean keeps = SkinImage.process((int)64, (int)64, (int[])kept).argb[617] >>> 24 == 255;
        SkinImage s = SkinImage.process(64, 64, SkinsSelfTest.pattern(64, 64, true, false));
        SelfTest.report("skins: processing: old layout's left leg " + (mirrored ? "mirrored" : "wrong") + ", left arm " + (arm ? "mirrored" : "wrong") + ", the base solid " + solid + ", a solid hat emptied " + emptied + ", a drawn hat kept " + keeps + ", slim detected " + s.slim + " (expected mirrored, mirrored, true, true, true, true)");
        try {
            SkinImage.read(SkinsSelfTest.png(300, 200), "wrong.png");
            sizeMessage = "accepted";
        }
        catch (ImageLoader.LoadException e) {
            sizeMessage = e.getMessage();
        }
        catch (IOException e) {
            sizeMessage = e.toString();
        }
        SelfTest.report("skins: a 300\u00d7200 picture: " + sizeMessage);
    }

    private static String wearing(Minecraft mc, SkinLibrary.Entry e) {
        NetworkPlayerInfo info;
        if (e == null) {
            return "no such skin";
        }
        ResourceLocation r = mc.field_71439_g.func_110306_p();
        String type = mc.field_71439_g.func_175154_l();
        NetworkPlayerInfo networkPlayerInfo = info = mc.func_147114_u() == null ? null : mc.func_147114_u().func_175102_a(mc.field_71439_g.func_110124_au());
        String infoSkin = info == null ? "no info" : (e.location().equals((Object)info.func_178837_g()) ? "info yours" : "info " + info.func_178837_g());
        Render renderer = mc.func_175598_ae().func_78713_a((Entity)mc.field_71439_g);
        String which = renderer == mc.func_175598_ae().getSkinMap().get("slim") ? "slim renderer" : (renderer == mc.func_175598_ae().getSkinMap().get("default") ? "wide renderer" : "renderer " + renderer);
        return (e.location().equals((Object)r) ? "yours" : "the game's " + r) + ", " + type + ", " + infoSkin + ", " + which;
    }

    private static String model(SkinLibrary.Entry e) {
        return e == null ? "missing" : (e.slim ? "Slim" : "Classic");
    }

    private static String name(SkinLibrary.Entry e) {
        return e == null ? "none" : e.name;
    }

    private static String names(List<SkinLibrary.Entry> list) {
        ArrayList<String> out = new ArrayList<String>();
        for (SkinLibrary.Entry e : list) {
            out.add(e.name);
        }
        return ((Object)out).toString();
    }

    private static int glId(ResourceLocation r) {
        ITextureObject t = Minecraft.func_71410_x().func_110434_K().func_110581_b(r);
        return t == null ? -1 : t.func_110552_b();
    }

    private static String readJson() {
        try {
            return new String(Files.readAllBytes(new File(SkinsSelfTest.lib().getDir(), "library.json").toPath()), StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            return "";
        }
    }

    private static void makeFiles(File dir) throws IOException {
        dir.mkdirs();
        SkinsSelfTest.write(new File(dir, "classic64.png"), 64, 64, SkinsSelfTest.pattern(64, 64, false, false));
        SkinsSelfTest.write(new File(dir, "slim64.png"), 64, 64, SkinsSelfTest.pattern(64, 64, true, false));
        SkinsSelfTest.write(new File(dir, "legacy.png"), 64, 32, SkinsSelfTest.pattern(64, 32, false, false));
        SkinsSelfTest.write(new File(dir, "hd128.png"), 128, 128, SkinsSelfTest.scale2(SkinsSelfTest.pattern(64, 64, false, false)));
        SkinsSelfTest.write(new File(dir, "hd256.png"), 256, 256, SkinsSelfTest.scaleN(SkinsSelfTest.tint(SkinsSelfTest.pattern(64, 64, false, false), 0x101010), 4));
        SkinsSelfTest.write(new File(dir, "hd512.png"), 512, 512, SkinsSelfTest.scaleN(SkinsSelfTest.tint(SkinsSelfTest.pattern(64, 64, false, false), 0x202020), 8));
        SkinsSelfTest.write(new File(dir, "hd1024.png"), 1024, 1024, SkinsSelfTest.scaleN(SkinsSelfTest.tint(SkinsSelfTest.pattern(64, 64, false, false), 0x303030), 16));
        SkinsSelfTest.write(new File(dir, "wrong.png"), 300, 200, new int[60000]);
        SkinsSelfTest.write(new File(dir, "dup.png"), 64, 64, SkinsSelfTest.pattern(64, 64, false, false));
        SkinsSelfTest.write(new File(dir, "solidhat.png"), 64, 64, SkinsSelfTest.pattern(64, 64, false, true));
        BufferedImage jpg = new BufferedImage(64, 64, 1);
        ImageIO.write((RenderedImage)jpg, "jpg", new File(dir, "photo.jpg"));
    }

    private static int[] pattern(int w, int h, boolean slimStrip, boolean solidHat) {
        int[] px = new int[w * h];
        if (solidHat) {
            for (int i = 0; i < px.length; ++i) {
                px[i] = -12558208;
            }
            return px;
        }
        SkinsSelfTest.fill(px, w, 0, 0, 32, 16, -4161440);
        SkinsSelfTest.fill(px, w, 16, 16, 40, 32, -12809146);
        SkinsSelfTest.fill(px, w, 0, 16, 16, 32, -12955744);
        SkinsSelfTest.fill(px, w, 40, 16, 56, 32, -3104704);
        for (int x = 0; x < 4; ++x) {
            SkinsSelfTest.fill(px, w, 4 + x, 20, 5 + x, 32, 0xFF000000 | 60 * x + 40 << 16 | 0x2000 | 220 - 50 * x);
            SkinsSelfTest.fill(px, w, 44 + x, 20, 45 + x, 32, 0xFF000000 | 220 - 50 * x << 16 | 60 * x + 40 << 8 | 0x30);
        }
        SkinsSelfTest.fill(px, w, 40, 9, 48, 11, -14671840);
        if (slimStrip) {
            SkinsSelfTest.fill(px, w, 54, 20, 56, 32, 0);
        }
        if (h == 64) {
            SkinsSelfTest.fill(px, w, 16, 48, 32, 64, -12955744);
            SkinsSelfTest.fill(px, w, 32, 48, 48, 64, -3104704);
        }
        return px;
    }

    private static void fill(int[] px, int w, int x0, int y0, int x1, int y1, int color) {
        for (int y = y0; y < y1; ++y) {
            for (int x = x0; x < x1; ++x) {
                px[y * w + x] = color;
            }
        }
    }

    private static int[] scaleN(int[] src, int n) {
        int size = 64 * n;
        int[] out = new int[size * size];
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                out[y * size + x] = src[y / n * 64 + x / n];
            }
        }
        return out;
    }

    private static int[] tint(int[] px, int add) {
        for (int i = 0; i < px.length; ++i) {
            if (px[i] >>> 24 == 0) continue;
            int r = Math.min(255, (px[i] >> 16 & 0xFF) + (add >> 16 & 0xFF));
            int g = Math.min(255, (px[i] >> 8 & 0xFF) + (add >> 8 & 0xFF));
            int b = Math.min(255, (px[i] & 0xFF) + (add & 0xFF));
            px[i] = px[i] & 0xFF000000 | r << 16 | g << 8 | b;
        }
        return px;
    }

    private static int[] scale2(int[] src) {
        int[] out = new int[16384];
        for (int y = 0; y < 128; ++y) {
            for (int x = 0; x < 128; ++x) {
                out[y * 128 + x] = src[y / 2 * 64 + x / 2];
            }
        }
        return out;
    }

    private static void write(File f, int w, int h, int[] argb) throws IOException {
        BufferedImage img = new BufferedImage(w, h, 2);
        img.setRGB(0, 0, w, h, argb, 0, w);
        ImageIO.write((RenderedImage)img, "png", f);
    }

    private static byte[] png(int w, int h) throws IOException {
        BufferedImage img = new BufferedImage(w, h, 2);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write((RenderedImage)img, "png", out);
        return out.toByteArray();
    }

    private static void clearFolder(File dir) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (!f.isFile()) continue;
            f.delete();
        }
    }

    static {
        FILES = new String[]{"classic64.png", "slim64.png", "legacy.png", "hd128.png", "hd256.png", "hd512.png", "hd1024.png", "wrong.png", "dup.png", "solidhat.png", "photo.jpg"};
    }
}


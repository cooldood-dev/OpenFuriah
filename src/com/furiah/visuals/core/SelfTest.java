/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiIngameMenu
 *  net.minecraft.client.gui.GuiMainMenu
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.shader.Framebuffer
 *  net.minecraft.command.ICommandSender
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.ScreenShotHelper
 *  net.minecraft.world.World
 *  net.minecraft.world.WorldSettings
 *  net.minecraft.world.WorldSettings$GameType
 *  net.minecraft.world.WorldType
 *  net.minecraftforge.client.ClientCommandHandler
 *  org.lwjgl.input.Keyboard
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.AmbiencePreviewTest;
import com.furiah.visuals.core.AmbienceSelfTest;
import com.furiah.visuals.core.AuraSelfTest;
import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.DiscordSelfTest;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.FxSelfTest;
import com.furiah.visuals.core.GlowSelfTest;
import com.furiah.visuals.core.GuiSelfTest;
import com.furiah.visuals.core.IntegrationSelfTest;
import com.furiah.visuals.core.IslandModulesTest;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.core.KillSelfTest;
import com.furiah.visuals.core.LandingJumpTest;
import com.furiah.visuals.core.LicenseSelfTest;
import com.furiah.visuals.core.MiscSelfTest;
import com.furiah.visuals.core.MotionBlurSelfTest;
import com.furiah.visuals.core.NewSkiesSelfTest;
import com.furiah.visuals.core.ParticlesSelfTest;
import com.furiah.visuals.core.PickerSelfTest;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SaturationSelfTest;
import com.furiah.visuals.core.SearchSelfTest;
import com.furiah.visuals.core.SettingsAudit;
import com.furiah.visuals.core.SidebarSelfTest;
import com.furiah.visuals.core.SkinsSelfTest;
import com.furiah.visuals.core.SkySelfTest;
import com.furiah.visuals.core.SoundSelfTest;
import com.furiah.visuals.core.StyleTour;
import com.furiah.visuals.core.TabsSelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.core.TicksSelfTest;
import com.furiah.visuals.core.TrailsSelfTest;
import com.furiah.visuals.core.UiSelfTest;
import com.furiah.visuals.core.WaterMarkSelfTest;
import com.furiah.visuals.core.WeaponsSelfTest;
import com.furiah.visuals.core.WebsiteClips;
import com.furiah.visuals.core.WheelSelfTest;
import com.furiah.visuals.core.WorldViewSelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.layout.SettingsMap;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.web.JsJson;
import com.furiah.visuals.web.WebPresets;
import com.furiah.visuals.web.WebsiteExport;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.client.ClientCommandHandler;
import org.lwjgl.input.Keyboard;

final class SelfTest {
    static final String DIR = "furiah-selftest";
    private static final int SETTLE_TICKS = 30;
    private static final boolean GLOW_ONLY = "glow".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean PARTICLES_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("particles");
    private static final boolean WATERMARK_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("watermark");
    private static final boolean AMBIENCE_PREVIEWS_ONLY = "ambience_previews".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean AMBIENCE_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("ambience") && !AMBIENCE_PREVIEWS_ONLY;
    private static final boolean KILL_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("kill");
    private static final boolean SEARCH_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("search");
    private static final boolean SIDEBAR_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("sidebar");
    private static final boolean DISCORD_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("discord");
    private static final boolean SKIES_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("skies") || String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("sky");
    private static final boolean SOUNDS_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("sound");
    private static final boolean PICKER_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("picker");
    private static final boolean WEAPONS_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("weapon");
    private static final boolean UI_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("ui");
    private static final boolean MENU_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("gui");
    private static final boolean LANDING_ONLY = "landing".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean ISLAND_ONLY = "island".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean MISC_ONLY = "misc".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean WHEEL_ONLY = "wheel".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean TABS_ONLY = "tabs".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean MOTIONBLUR_ONLY = "motionblur".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean SATURATION_ONLY = "saturation".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean TRAILS_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("trails");
    private static final boolean SKINS_ONLY = "skins".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean AURAS_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("auras");
    private static final boolean FX_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("fx");
    private static final boolean WORLDVIEW_ONLY = "worldview".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean NEW_SKIES_ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).startsWith("skies_new");
    private static final boolean LICENSE_ONLY = "license".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean CLIPS_ONLY = "clips".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean TICKS_ONLY = "ticks".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final String CLIPS_WORLD = "furiah-clips";
    private static boolean active;
    private static int step;
    private static int wait;
    private static int effect;
    private static boolean night;
    private static EntityOtherPlayerMP dummy;
    private static int skyIndex;
    private static final StringBuilder REPORT;
    private static final boolean AUDIT_ONLY;
    private static final boolean LAYOUT_ONLY;
    private static final boolean WEBSITE_ONLY;
    private static int hitIndex;
    private static int landIndex;
    private static int dirIndex;
    private static int phaseTicks;
    private static int clicks;
    private static int countBefore;
    private static int colorPhase;
    private static final Shot[] SHOTS;
    private static final int[] STRIPES;

    private SelfTest() {
    }

    static boolean isRequested() {
        return Boolean.getBoolean("furiahsvisuals.selftest");
    }

    static void start() {
        active = true;
        MenuMemory.forget();
        if (LicenseSelfTest.asked()) {
            LicenseSelfTest.install();
        }
        FuriahsVisuals.LOG.info("[SelfTest] enabled");
    }

    static boolean isActive() {
        return active;
    }

    static void frame() {
        MotionBlurSelfTest.frameStart();
        if (LICENSE_ONLY) {
            LicenseSelfTest.frame();
        }
        if (CLIPS_ONLY) {
            WebsiteClips.frameStart();
        }
    }

    static void frameEnd() {
        if (CLIPS_ONLY) {
            WebsiteClips.frameEnd();
        }
    }

    private static TargetAuraModule aura() {
        return (TargetAuraModule)FuriahsVisuals.instance.getModules().get("target_aura");
    }

    static void tick() {
        Minecraft mc = Minecraft.func_71410_x();
        if (wait > 0) {
            --wait;
            return;
        }
        try {
            SelfTest.run(mc);
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.error("[SelfTest] failed at step {}", new Object[]{step, e});
            active = false;
            mc.func_71400_g();
        }
    }

    private static void run(Minecraft mc) {
        if (WEBSITE_ONLY) {
            if (!(mc.field_71462_r instanceof GuiMainMenu)) {
                return;
            }
            WebsiteExport.Result r = WebsiteExport.write(new File(mc.field_71412_D, "furiahsvisuals-website"));
            FuriahsVisuals.LOG.info("[SelfTest] website export: {}", new Object[]{r.summary()});
            for (String p : r.problems) {
                FuriahsVisuals.LOG.info("[SelfTest] website export problem: {}", new Object[]{p});
            }
            if (r.ok()) {
                try {
                    JsonObject schema = new JsonParser().parse(new String(Files.readAllBytes(new File(r.dir, "content/mod/schema.json").toPath()), StandardCharsets.UTF_8)).getAsJsonObject();
                    List<String> codes = WebsiteExport.checkCodes(schema);
                    FuriahsVisuals.LOG.info("[SelfTest] website codes check: {}", new Object[]{codes.isEmpty() ? "every value came back" : codes.size() + " differences"});
                    for (String c : codes) {
                        FuriahsVisuals.LOG.info("[SelfTest] website codes: {}", new Object[]{c});
                    }
                    String importFile = System.getProperty("furiahsvisuals.selftest.importcode");
                    if (importFile != null) {
                        PresetManager pm = FuriahsVisuals.instance.getPresets();
                        for (String code : Files.readAllLines(new File(importFile).toPath(), StandardCharsets.UTF_8)) {
                            if (code.trim().isEmpty()) continue;
                            String name = pm.importCode(code.trim());
                            PresetManager.Preset p = name.startsWith("!") ? null : pm.find(name);
                            FuriahsVisuals.LOG.info("[SelfTest] website code imported as {}: {}", new Object[]{name, p == null ? "-" : JsJson.stringify((JsonElement)WebPresets.values(p.settings(), null))});
                            if (p == null) continue;
                            pm.delete(p);
                        }
                    }
                }
                catch (IOException | RuntimeException e) {
                    FuriahsVisuals.LOG.error("[SelfTest] website codes check failed", (Throwable)e);
                }
            }
            FuriahsVisuals.LOG.info("[SelfTest] finished");
            active = false;
            mc.func_71400_g();
            return;
        }
        if (LAYOUT_ONLY) {
            try {
                List<Module> all = FuriahsVisuals.instance.getModules().getModules();
                IdentityHashMap<Module, Object> before = new IdentityHashMap<Module, Object>();
                for (Module m : all) {
                    JsonObject o = new JsonObject();
                    for (Setting s : m.getSettings()) {
                        if (!s.isSaved()) continue;
                        o.add(s.getId(), s.toJson());
                    }
                    before.put(m, o);
                    m.resetToDefaults();
                }
                File out = new File(mc.field_71412_D, "settings-map.md");
                List<String> problems = SettingsMap.write(all, out);
                for (Module m : all) {
                    JsonObject o = (JsonObject)before.get(m);
                    for (Setting s : m.getSettings()) {
                        if (!s.isSaved() || !o.has(s.getId())) continue;
                        s.fromJson(o.get(s.getId()));
                    }
                    m.afterLoad(o);
                }
                FuriahsVisuals.LOG.info("[SelfTest] settings map written to {}: {} problems", new Object[]{out, problems.size()});
                for (String p : problems) {
                    FuriahsVisuals.LOG.info("[SelfTest] layout problem: {}", new Object[]{p});
                }
                FuriahsVisuals.LOG.info("[SelfTest] finished");
            }
            catch (IOException e) {
                FuriahsVisuals.LOG.error("[SelfTest] settings map failed", (Throwable)e);
            }
            active = false;
            mc.func_71400_g();
            return;
        }
        if (AUDIT_ONLY) {
            try {
                File out = new File(mc.field_71412_D, "settings-audit.tsv");
                FuriahsVisuals.LOG.info("[SelfTest] settings audit written to {}: {}", new Object[]{out, SettingsAudit.write(out)});
            }
            catch (IOException e) {
                FuriahsVisuals.LOG.error("[SelfTest] settings audit failed", (Throwable)e);
            }
            active = false;
            mc.func_71400_g();
            return;
        }
        TargetAuraModule aura = SelfTest.aura();
        mc.field_71474_y.field_82881_y = false;
        mc.field_71474_y.field_151441_H = false;
        if (mc.field_71462_r instanceof GuiIngameMenu) {
            mc.func_147108_a(null);
        }
        switch (step) {
            case 0: {
                if (LICENSE_ONLY && mc.field_71462_r instanceof GuiMainMenu) {
                    new File(mc.field_71412_D, "screenshots/furiah-selftest").mkdirs();
                    step = 2900;
                    wait = 20;
                    break;
                }
                if (TICKS_ONLY && mc.field_71462_r instanceof GuiMainMenu) {
                    step = 3100;
                    wait = 20;
                    break;
                }
                if (!(mc.field_71462_r instanceof GuiMainMenu)) break;
                new File(mc.field_71412_D, "screenshots/furiah-selftest").mkdirs();
                mc.func_147108_a((GuiScreen)new FuriahScreen(mc.field_71462_r));
                step = 20;
                wait = 25;
                break;
            }
            case 20: {
                SelfTest.screenshot(mc, "gui_0_main_menu");
                SelfTest.screen(mc).selectModuleForTest("glow");
                step = 27;
                wait = 20;
                break;
            }
            case 27: {
                SelfTest.screenshot(mc, "gui_0_glow_page_no_world");
                SelfTest.screen(mc).selectModuleForTest("particles");
                step = 28;
                wait = 20;
                break;
            }
            case 28: {
                SelfTest.screenshot(mc, "gui_0_particles_page_no_world");
                SelfTest.screen(mc).selectModuleForTest("watermark");
                step = 280;
                wait = 20;
                break;
            }
            case 280: {
                SelfTest.screenshot(mc, "gui_0_watermark_page_no_world");
                SelfTest.setWaterMarkInMenus(true);
                mc.func_147108_a(null);
                step = 281;
                wait = 20;
                break;
            }
            case 281: {
                SelfTest.screenshot(mc, "gui_0_title_screen_island");
                SelfTest.setWaterMarkInMenus(false);
                step = 1;
                wait = 10;
                break;
            }
            case 300: {
                int w = WaterMarkSelfTest.step(mc);
                if (w < 0) {
                    if (WATERMARK_ONLY) {
                        FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                        active = false;
                        mc.func_71400_g();
                        break;
                    }
                    step = 400;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 400: {
                int w = AmbienceSelfTest.step(mc);
                if (w < 0) {
                    if (AMBIENCE_ONLY) {
                        FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                        active = false;
                        mc.func_71400_g();
                        break;
                    }
                    step = 500;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 500: {
                int w = KillSelfTest.step(mc);
                if (w < 0) {
                    if (KILL_ONLY) {
                        FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                        active = false;
                        mc.func_71400_g();
                        break;
                    }
                    step = 600;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 600: {
                int w = SearchSelfTest.step(mc);
                if (w < 0) {
                    if (SEARCH_ONLY) {
                        FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                        active = false;
                        mc.func_71400_g();
                        break;
                    }
                    step = 700;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 700: {
                int w = SidebarSelfTest.step(mc);
                if (w < 0) {
                    if (SIDEBAR_ONLY) {
                        FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                        active = false;
                        mc.func_71400_g();
                        break;
                    }
                    step = 800;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 800: {
                int w = DiscordSelfTest.step(mc);
                if (w < 0) {
                    if (DISCORD_ONLY) {
                        FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                        active = false;
                        mc.func_71400_g();
                        break;
                    }
                    step = 900;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 900: {
                int w = SkySelfTest.step(mc);
                if (w < 0) {
                    if (SKIES_ONLY) {
                        FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                        active = false;
                        mc.func_71400_g();
                        break;
                    }
                    step = 1000;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 1000: {
                int w = SoundSelfTest.step(mc);
                if (w < 0) {
                    if (SOUNDS_ONLY) {
                        FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                        active = false;
                        mc.func_71400_g();
                        break;
                    }
                    step = 1200;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 1200: {
                int w = WeaponsSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 1500: {
                int w = LandingJumpTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2800: {
                int w = NewSkiesSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2900: {
                int w = LicenseSelfTest.title(mc);
                if (w < 0) {
                    step = 1;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 2950: {
                int w = LicenseSelfTest.world(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 3000: {
                int w = WebsiteClips.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 3100: {
                int w = TicksSelfTest.title(mc);
                if (w < 0) {
                    step = 1;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 3150: {
                int w = TicksSelfTest.world(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2700: {
                int w = WorldViewSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2600: {
                int w;
                String only = String.valueOf(System.getProperty("furiahsvisuals.selftest.only"));
                int n = "fx".equals(only) ? FxSelfTest.step(mc) : (w = "fx_integration".equals(only) ? IntegrationSelfTest.step(mc) : StyleTour.step(mc, only));
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2500: {
                int w = AuraSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2400: {
                int w = SkinsSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2300: {
                int w = TrailsSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2200: {
                int w = SaturationSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2100: {
                int w = MotionBlurSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 2000: {
                int w = TabsSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 1900: {
                int w = WheelSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 1800: {
                int w = MiscSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 1700: {
                int w = AmbiencePreviewTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 1600: {
                int w = IslandModulesTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 1400: {
                int w = GuiSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 1300: {
                int w = UiSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 1100: {
                int w = PickerSelfTest.step(mc);
                if (w < 0) {
                    FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                    active = false;
                    mc.func_71400_g();
                    break;
                }
                wait = w;
                break;
            }
            case 100: {
                int w = GlowSelfTest.step(mc);
                if (w < 0) {
                    step = 200;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 200: {
                int w = ParticlesSelfTest.step(mc);
                if (w < 0) {
                    if (PARTICLES_ONLY) {
                        FuriahsVisuals.LOG.info("[SelfTest] finished\n{}", new Object[]{REPORT});
                        active = false;
                        mc.func_71400_g();
                        break;
                    }
                    step = 300;
                    wait = 5;
                    break;
                }
                wait = w;
                break;
            }
            case 1: {
                WorldSettings settings = new WorldSettings(4242L, WorldSettings.GameType.CREATIVE, false, false, WorldType.field_77138_c);
                settings.func_77166_b();
                if (CLIPS_ONLY) {
                    mc.func_71359_d().func_75802_e(CLIPS_WORLD);
                    settings.func_82750_a("3;minecraft:bedrock,2*minecraft:dirt,minecraft:grass;1;");
                    mc.func_71371_a(CLIPS_WORLD, "Furiah Clips", settings);
                } else {
                    mc.func_71371_a(DIR, "Furiah Self-Test", settings);
                }
                ++step;
                break;
            }
            case 2: {
                if (mc.field_71439_g == null || mc.field_71441_e == null || mc.field_71462_r != null) break;
                ++step;
                wait = 40;
                break;
            }
            case 3: {
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/gamerule doDaylightCycle false");
                SelfTest.command(mc, "/gamerule doMobSpawning false");
                SelfTest.command(mc, "/weather clear");
                SelfTest.command(mc, "/time set 6000");
                if (CLIPS_ONLY) {
                    step = 3000;
                    wait = 20;
                    break;
                }
                new File(mc.field_71412_D, "screenshots/furiah-selftest").mkdirs();
                aura.setEnabled(true);
                aura.range.set(3.0);
                SelfTest.sky().setEnabled(false);
                FuriahsVisuals.instance.getModules().get("glow").setEnabled(false);
                FuriahsVisuals.instance.getModules().get("particles").setEnabled(false);
                FuriahsVisuals.instance.getModules().get("watermark").setEnabled(false);
                FuriahsVisuals.instance.getModules().get("ambience").setEnabled(false);
                FuriahsVisuals.instance.getModules().get("kill_effects").setEnabled(false);
                ((MiscModule)FuriahsVisuals.instance.getModules().get("misc")).worldViewOffForTest();
                step = TICKS_ONLY ? 3150 : (LICENSE_ONLY ? 2950 : (NEW_SKIES_ONLY ? 2800 : (WORLDVIEW_ONLY ? 2700 : (FX_ONLY ? 2600 : (AURAS_ONLY ? 2500 : (SKINS_ONLY ? 2400 : (TRAILS_ONLY ? 2300 : (SATURATION_ONLY ? 2200 : (MOTIONBLUR_ONLY ? 2100 : (TABS_ONLY ? 2000 : (WHEEL_ONLY ? 1900 : (MISC_ONLY ? 1800 : (AMBIENCE_PREVIEWS_ONLY ? 1700 : (ISLAND_ONLY ? 1600 : (LANDING_ONLY ? 1500 : (MENU_ONLY ? 1400 : (UI_ONLY ? 1300 : (WEAPONS_ONLY ? 1200 : (PICKER_ONLY ? 1100 : (SOUNDS_ONLY ? 1000 : (SKIES_ONLY ? 900 : (DISCORD_ONLY ? 800 : (SIDEBAR_ONLY ? 700 : (SEARCH_ONLY ? 600 : (KILL_ONLY ? 500 : (AMBIENCE_ONLY ? 400 : (WATERMARK_ONLY ? 300 : (PARTICLES_ONLY ? 200 : (GLOW_ONLY ? 100 : step + 1)))))))))))))))))))))))))))));
                wait = 20;
                break;
            }
            case 4: {
                SelfTest.spawnDummy(mc);
                SelfTest.aim(mc, 0.0f);
                mc.field_71456_v.func_146158_b().func_146231_a();
                effect = 0;
                ++step;
                wait = 10;
                break;
            }
            case 5: {
                aura.effect.set(EffectType.values()[effect]);
                aura.onWorldChange();
                SelfTest.aim(mc, 0.0f);
                mc.field_71456_v.func_146158_b().func_146231_a();
                ++step;
                wait = 30;
                break;
            }
            case 6: {
                EffectType type = EffectType.values()[effect];
                String name = String.format(Locale.ROOT, "%s_%02d_%s", night ? "night" : "day", effect + 1, type.name().toLowerCase(Locale.ROOT));
                SelfTest.screenshot(mc, name);
                String line = String.format(Locale.ROOT, "%-14s %s  %.3f ms/frame, %d aura(s)", type.displayName(), night ? "night" : "day", Float.valueOf(aura.getRenderMillis()), aura.getActiveAuraCount());
                FuriahsVisuals.LOG.info("[SelfTest] {}", new Object[]{line});
                REPORT.append(line).append('\n');
                if (++effect < EffectType.values().length) {
                    step = 5;
                    break;
                }
                if (!night) {
                    night = true;
                    effect = 0;
                    SelfTest.command(mc, "/time set 18000");
                    mc.field_71456_v.func_146158_b().func_146231_a();
                    step = 5;
                    wait = 10;
                    break;
                }
                step = 7;
                break;
            }
            case 7: {
                aura.effect.set(EffectType.ORBIT_RINGS);
                aura.onWorldChange();
                SelfTest.aim(mc, 0.0f);
                ++step;
                wait = 3;
                break;
            }
            case 8: {
                SelfTest.screenshot(mc, "life_1_intro");
                SelfTest.aim(mc, 16.0f);
                ++step;
                wait = 10;
                break;
            }
            case 9: {
                SelfTest.screenshot(mc, "life_2_linger");
                ++step;
                wait = 12;
                break;
            }
            case 10: {
                SelfTest.screenshot(mc, "life_3_fading");
                ++step;
                wait = 10;
                break;
            }
            case 11: {
                SelfTest.screenshot(mc, "life_4_gone");
                FuriahsVisuals.LOG.info("[SelfTest] auras alive after fade-out: {}", new Object[]{aura.getActiveAuraCount()});
                REPORT.append("auras alive after fade-out: ").append(aura.getActiveAuraCount()).append('\n');
                SelfTest.aim(mc, 0.0f);
                SelfTest.command(mc, "/time set 6000");
                mc.field_71456_v.func_146158_b().func_146231_a();
                step = 40;
                wait = 5;
                break;
            }
            case 40: 
            case 41: 
            case 42: 
            case 43: 
            case 44: 
            case 45: 
            case 46: 
            case 47: 
            case 48: 
            case 49: 
            case 50: 
            case 51: 
            case 52: 
            case 53: 
            case 54: 
            case 55: 
            case 56: 
            case 57: 
            case 58: 
            case 59: 
            case 60: 
            case 61: 
            case 62: 
            case 63: 
            case 64: 
            case 65: 
            case 66: 
            case 67: 
            case 68: 
            case 72: 
            case 73: {
                SelfTest.effectSteps(mc);
                break;
            }
            case 70: {
                SelfTest.screenshot(mc, "gui_13_hit_page");
                SelfTest.screen(mc).selectModuleForTest("landing_impact");
                step = 71;
                wait = 30;
                break;
            }
            case 71: {
                SelfTest.screenshot(mc, "gui_14_landing_page");
                SelfTest.sky().setEnabled(true);
                for (SkyStyle s : SkyStyle.values()) {
                    SelfTest.sky().of((SkyStyle)s).fadeIn.set(0.0);
                }
                SelfTest.sky().style.set(SkyStyle.NEON_LOTUS);
                SelfTest.screen(mc).selectModuleForTest("dynamic_skies");
                step = 30;
                wait = 30;
                break;
            }
            case 25: {
                SelfTest.buildBackdrop(mc);
                step = 26;
                wait = 20;
                break;
            }
            case 26: {
                mc.field_71456_v.func_146158_b().func_146231_a();
                MenuMemory.forget();
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                step = 12;
                wait = 25;
                break;
            }
            case 12: {
                SelfTest.screenshot(mc, "gui_1_main");
                if (mc.field_71462_r instanceof FuriahScreen) {
                    ((FuriahScreen)mc.field_71462_r).expandColorPickerForTest();
                }
                ++step;
                wait = 25;
                break;
            }
            case 13: {
                SelfTest.screenshot(mc, "gui_2_color");
                aura.effect.set(EffectType.CRYSTAL_HALO);
                if (mc.field_71462_r instanceof FuriahScreen) {
                    ((FuriahScreen)mc.field_71462_r).scrollToTopForTest();
                }
                ++step;
                wait = 25;
                break;
            }
            case 14: {
                SelfTest.screenshot(mc, "gui_3_crystal");
                SelfTest.screen(mc).listenForMenuKeyForTest();
                ++step;
                wait = 10;
                break;
            }
            case 15: {
                SelfTest.screenshot(mc, "gui_4_key_listening");
                SelfTest.screen(mc).pressKeyForTest(18);
                SelfTest.report("menu key after pressing E: " + Keyboard.getKeyName((int)Keybinds.openMenu.func_151463_i()));
                ++step;
                wait = 10;
                break;
            }
            case 16: {
                SelfTest.screenshot(mc, "gui_5_key_conflict");
                SelfTest.screen(mc).listenForMenuKeyForTest();
                SelfTest.screen(mc).pressKeyForTest(1);
                SelfTest.report("menu key after Esc: " + Keyboard.getKeyName((int)Keybinds.openMenu.func_151463_i()) + ", menu still open: " + (mc.field_71462_r instanceof FuriahScreen));
                SelfTest.screen(mc).listenForMenuKeyForTest();
                SelfTest.screen(mc).pressKeyForTest(54);
                SelfTest.report("menu key after Right Shift: " + Keyboard.getKeyName((int)Keybinds.openMenu.func_151463_i()) + ", menu still open: " + (mc.field_71462_r instanceof FuriahScreen));
                ++step;
                wait = 10;
                break;
            }
            case 17: {
                SelfTest.screenshot(mc, "gui_6_settings_dark");
                SelfTest.themeStep(mc, Theme.Style.LIGHT, true);
                break;
            }
            case 18: {
                SelfTest.screenshot(mc, "gui_7_settings_light");
                SelfTest.themeStep(mc, Theme.Style.LIGHT, false);
                break;
            }
            case 19: {
                SelfTest.screenshot(mc, "gui_8_main_light");
                SelfTest.themeStep(mc, Theme.Style.LIQUID_GLASS, false);
                break;
            }
            case 21: {
                SelfTest.screenshot(mc, "gui_9_main_liquid_glass");
                SelfTest.themeStep(mc, Theme.Style.LIQUID_GLASS, true);
                break;
            }
            case 22: {
                SelfTest.screenshot(mc, "gui_10_settings_liquid_glass");
                SelfTest.themeStep(mc, Theme.Style.TINTED_GLASS, false);
                break;
            }
            case 23: {
                SelfTest.screenshot(mc, "gui_11_main_tinted_glass");
                SelfTest.themeStep(mc, Theme.Style.TINTED_GLASS, true);
                break;
            }
            case 24: {
                SelfTest.screenshot(mc, "gui_12_settings_tinted_glass");
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                SelfTest.screen(mc).showSettingsForTest(false);
                SelfTest.screen(mc).selectModuleForTest("hit_effect");
                step = 70;
                wait = 40;
                break;
            }
            case 30: {
                SelfTest.screenshot(mc, "gui_15_sky_page");
                mc.func_147108_a(null);
                mc.field_71474_y.field_74319_N = true;
                SelfTest.writeTestPanorama(mc);
                SelfTest.aim(mc, 180.0f, -14.0f);
                skyIndex = 0;
                step = 31;
                wait = 10;
                break;
            }
            case 31: {
                SelfTest.sky().style.set(SkyStyle.values()[skyIndex]);
                SelfTest.sky().setMeasuring(true);
                step = 32;
                wait = 22;
                break;
            }
            case 32: {
                SkyStyle s = SkyStyle.values()[skyIndex];
                SelfTest.screenshot(mc, String.format(Locale.ROOT, "sky_%02d_%s", skyIndex + 1, s.name().toLowerCase(Locale.ROOT)));
                SelfTest.report(String.format(Locale.ROOT, "sky %-15s %.3f ms GPU", s.displayName(), Float.valueOf(SelfTest.sky().getGpuMillis())));
                step = ++skyIndex < SkyStyle.values().length ? 31 : 33;
                break;
            }
            case 33: {
                SelfTest.sky().style.set(SkyStyle.LIQUID_VORTEX);
                SelfTest.aim(mc, 180.0f, -75.0f);
                step = 34;
                wait = 22;
                break;
            }
            case 34: {
                SelfTest.screenshot(mc, "sky_up_liquid_vortex");
                SelfTest.sky().style.set(SkyStyle.MOLTEN_MARBLE);
                SelfTest.sky().of((SkyStyle)SkyStyle.MOLTEN_MARBLE).quality.set(SkyModule.Quality.LOW);
                SelfTest.aim(mc, 180.0f, -14.0f);
                SelfTest.sky().setMeasuring(true);
                step = 35;
                wait = 22;
                break;
            }
            case 35: {
                SelfTest.screenshot(mc, "sky_low_quality");
                SelfTest.report(String.format(Locale.ROOT, "sky Low quality     %.3f ms GPU", Float.valueOf(SelfTest.sky().getGpuMillis())));
                SelfTest.sky().of((SkyStyle)SkyStyle.MOLTEN_MARBLE).quality.set(SkyModule.Quality.HIGH);
                SelfTest.sky().of((SkyStyle)SkyStyle.MOLTEN_MARBLE).blend.set(SkyModule.Blend.OVERLAY);
                step = 36;
                wait = 22;
                break;
            }
            case 36: {
                SelfTest.screenshot(mc, "sky_overlay");
                SelfTest.sky().of((SkyStyle)SkyStyle.MOLTEN_MARBLE).blend.set(SkyModule.Blend.REPLACE);
                SelfTest.sky().style.set(SkyStyle.MOLTEN_MARBLE);
                SelfTest.sky().setMeasuring(false);
                SelfTest.sky().of((SkyStyle)SkyStyle.MOLTEN_MARBLE).speed.set(0.0);
                SelfTest.sky().of((SkyStyle)SkyStyle.MOLTEN_MARBLE).shootingStars.set(0.0);
                SelfTest.command(mc, "/tp @p -0.3 ~ ~");
                step = 37;
                wait = 20;
                break;
            }
            case 37: {
                SelfTest.screenshot(mc, "parallax_1_west_of_0");
                SelfTest.command(mc, "/tp @p 0.3 ~ ~");
                step = 38;
                wait = 20;
                break;
            }
            case 38: {
                SelfTest.screenshot(mc, "parallax_2_east_of_0");
                for (SkyStyle s : SkyStyle.values()) {
                    SelfTest.sky().resetSkyForTest(s);
                }
                SelfTest.sky().setEnabled(false);
                mc.field_71474_y.field_74319_N = false;
                step = 100;
                wait = 10;
                break;
            }
        }
    }

    static void command(Minecraft mc, String cmd) {
        if (ClientCommandHandler.instance.func_71556_a((ICommandSender)mc.field_71439_g, cmd) != 0) {
            return;
        }
        mc.field_71439_g.func_71165_d(cmd);
    }

    static void stopFlying(Minecraft mc) {
        if (mc.field_71439_g.field_71075_bZ.field_75100_b) {
            mc.field_71439_g.field_71075_bZ.field_75100_b = false;
            mc.field_71439_g.func_71016_p();
        }
    }

    private static HitEffectModule hits() {
        return (HitEffectModule)FuriahsVisuals.instance.getModules().get("hit_effect");
    }

    private static LandingImpactModule landing() {
        return (LandingImpactModule)FuriahsVisuals.instance.getModules().get("landing_impact");
    }

    private static int ticks(float seconds) {
        return Math.max(1, Math.round(seconds * 20.0f) - 1);
    }

    private static void lookAt(Minecraft mc, double x, double y, double z) {
        EntityPlayerSP p = mc.field_71439_g;
        double dx = x - p.field_70165_t;
        double dy = y - (p.field_70163_u + (double)p.func_70047_e());
        double dz = z - p.field_70161_v;
        float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float)(-(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));
        SelfTest.aim(mc, yaw, pitch);
    }

    static void lookAtDummy(Minecraft mc) {
        EntityOtherPlayerMP d = TestDummy.get();
        if (d != null) {
            SelfTest.lookAt(mc, d.field_70165_t, d.field_70163_u + 1.15, d.field_70161_v);
        }
    }

    static void goTo(Minecraft mc, double ox, double oy, double oz) {
        EntityOtherPlayerMP d = TestDummy.get();
        if (d == null) {
            return;
        }
        double x = d.field_70165_t + ox;
        double y = d.field_70163_u + oy;
        double z = d.field_70161_v + oz;
        double dx = d.field_70165_t - x;
        double dy = d.field_70163_u + 1.15 - (y + 1.62);
        double dz = d.field_70161_v - z;
        float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float)(-(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));
        SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.3f %.3f %.3f %.2f %.2f", x, y, z, Float.valueOf(yaw), Float.valueOf(pitch)));
    }

    private static void effectSteps(Minecraft mc) {
        HitEffectModule hits = SelfTest.hits();
        LandingImpactModule landing = SelfTest.landing();
        switch (step) {
            case 40: {
                mc.field_71441_e.func_73028_b(-4242);
                SelfTest.aura().setEnabled(false);
                hits.setEnabled(true);
                landing.setEnabled(true);
                landing.showFor.set(LandingImpactModule.ShowFor.ONLY_ME);
                hits.trigger.set(HitEffectModule.Trigger.EVERY_ATTACK);
                SelfTest.aim(mc, 0.0f, 8.0f);
                TestDummy.spawn(mc);
                hitIndex = 0;
                step = 41;
                wait = 20;
                break;
            }
            case 41: {
                HitStyle s = HitStyle.values()[hitIndex];
                hits.style.set(s);
                hits.onWorldChange();
                SelfTest.lookAtDummy(mc);
                hits.playTest(mc);
                step = 42;
                wait = SelfTest.ticks(hits.getStyle(s).baseSeconds() * 0.3f);
                break;
            }
            case 42: {
                HitStyle s = HitStyle.values()[hitIndex];
                SelfTest.screenshot(mc, String.format(Locale.ROOT, "hit_%02d_%s_a", hitIndex + 1, s.name().toLowerCase(Locale.ROOT)));
                step = 43;
                wait = SelfTest.ticks(hits.getStyle(s).baseSeconds() * 0.3f);
                break;
            }
            case 43: {
                HitStyle s = HitStyle.values()[hitIndex];
                SelfTest.screenshot(mc, String.format(Locale.ROOT, "hit_%02d_%s_b", hitIndex + 1, s.name().toLowerCase(Locale.ROOT)));
                SelfTest.report(String.format(Locale.ROOT, "hit %-15s %.3f ms/frame", s.displayName(), Float.valueOf(hits.getRenderMillis())));
                step = ++hitIndex < HitStyle.values().length ? 41 : 44;
                wait = 12;
                break;
            }
            case 44: {
                hits.style.set(HitStyle.VORTEX);
                hits.onWorldChange();
                SelfTest.lookAtDummy(mc);
                hits.playTest(mc, true);
                step = 45;
                wait = 4;
                break;
            }
            case 45: {
                SelfTest.screenshot(mc, "hit_crit_vortex");
                hits.style.set(HitStyle.SHOCKWAVE_CONE);
                hits.onWorldChange();
                SelfTest.lookAtDummy(mc);
                hits.playTest(mc, true);
                step = 46;
                wait = 3;
                break;
            }
            case 46: {
                SelfTest.screenshot(mc, "hit_crit_shockwave");
                dirIndex = 0;
                step = 47;
                wait = 10;
                break;
            }
            case 47: {
                Shot shot = SHOTS[dirIndex];
                SelfTest.goTo(mc, shot.ax, shot.ay, shot.az);
                step = 48;
                wait = shot.settle;
                break;
            }
            case 48: {
                Shot shot = SHOTS[dirIndex];
                hits.style.set(shot.style);
                hits.onWorldChange();
                SelfTest.lookAtDummy(mc);
                hits.playTest(mc, shot.crit);
                SelfTest.goTo(mc, shot.cx, shot.cy, shot.cz);
                step = 49;
                wait = shot.wait;
                break;
            }
            case 49: {
                SelfTest.screenshot(mc, SelfTest.SHOTS[SelfTest.dirIndex].name);
                step = ++dirIndex < SHOTS.length ? 47 : 50;
                wait = 10;
                break;
            }
            case 50: {
                SelfTest.goTo(mc, 0.0, 0.0, -3.0);
                step = 51;
                wait = 8;
                break;
            }
            case 51: {
                hits.style.set(HitStyle.SOUL_KNOCK);
                hits.onWorldChange();
                SelfTest.lookAtDummy(mc);
                hits.playTest(mc);
                step = 52;
                wait = 2;
                break;
            }
            case 52: {
                TestDummy.remove(mc, false);
                step = 53;
                wait = 2;
                break;
            }
            case 53: {
                SelfTest.screenshot(mc, "hit_target_removed_mid_animation");
                SelfTest.report("effects still playing after the target vanished: " + hits.getActiveEffectCount());
                SelfTest.aim(mc, 0.0f, 8.0f);
                TestDummy.spawn(mc);
                step = 54;
                wait = 15;
                break;
            }
            case 54: {
                hits.trigger.set(HitEffectModule.Trigger.CONFIRMED);
                hits.style.set(HitStyle.SPARK_SPRAY);
                countBefore = hits.getSpawnCount();
                phaseTicks = 0;
                clicks = 0;
                step = 55;
                break;
            }
            case 55: 
            case 56: {
                if (phaseTicks % 4 != 3) {
                    SelfTest.lookAtDummy(mc);
                    TestDummy.simulateClick(mc);
                    ++clicks;
                }
                if (++phaseTicks < 40) break;
                boolean confirmed = step == 55;
                SelfTest.report(String.format(Locale.ROOT, "%s at 15 CPS: %d effects from %d clicks in 2 s", confirmed ? "Confirmed hit" : "Every attack", hits.getSpawnCount() - countBefore, clicks));
                hits.trigger.set(HitEffectModule.Trigger.EVERY_ATTACK);
                countBefore = hits.getSpawnCount();
                phaseTicks = 0;
                clicks = 0;
                step = confirmed ? 56 : 57;
                wait = 15;
                break;
            }
            case 57: {
                TestDummy.remove(mc, false);
                hits.onWorldChange();
                mc.field_71474_y.field_74320_O = 1;
                SelfTest.aim(mc, 0.0f, 38.0f);
                landIndex = 0;
                step = 58;
                wait = 10;
                break;
            }
            case 58: {
                LandingStyle s = LandingStyle.values()[landIndex];
                landing.style.set(s);
                landing.onWorldChange();
                landing.playTest(mc);
                step = 59;
                wait = SelfTest.ticks(landing.getStyle(s).baseSeconds() * 0.3f);
                break;
            }
            case 59: {
                LandingStyle s = LandingStyle.values()[landIndex];
                SelfTest.screenshot(mc, String.format(Locale.ROOT, "land_%02d_%s_a", landIndex + 1, s.name().toLowerCase(Locale.ROOT)));
                step = 60;
                wait = SelfTest.ticks(landing.getStyle(s).baseSeconds() * 0.3f);
                break;
            }
            case 60: {
                LandingStyle s = LandingStyle.values()[landIndex];
                SelfTest.screenshot(mc, String.format(Locale.ROOT, "land_%02d_%s_b", landIndex + 1, s.name().toLowerCase(Locale.ROOT)));
                SelfTest.report(String.format(Locale.ROOT, "landing %-15s %.3f ms/frame", s.displayName(), Float.valueOf(landing.getRenderMillis())));
                step = ++landIndex < LandingStyle.values().length ? 58 : 61;
                wait = 12;
                break;
            }
            case 61: {
                landing.style.set(LandingStyle.JUMP_CIRCLES);
                colorPhase = 0;
                SelfTest.globalMode(ColorSetting.Mode.STATIC);
                landing.onWorldChange();
                landing.playTest(mc);
                step = 62;
                wait = 9;
                break;
            }
            case 62: {
                SelfTest.screenshot(mc, "global_" + colorPhase + "_" + FuriahsVisuals.instance.getGlobalColor().getMode().name().toLowerCase(Locale.ROOT));
                if (++colorPhase < 3) {
                    SelfTest.globalMode(colorPhase == 1 ? ColorSetting.Mode.GRADIENT : ColorSetting.Mode.CHROMA);
                    landing.onWorldChange();
                    landing.playTest(mc);
                    wait = 9;
                    break;
                }
                FuriahsVisuals.instance.getGlobalColor().reset();
                step = 63;
                wait = 5;
                break;
            }
            case 63: {
                landing.onWorldChange();
                countBefore = landing.getSpawnCount();
                mc.field_71439_g.func_70664_aZ();
                step = 64;
                wait = 30;
                break;
            }
            case 64: {
                SelfTest.report("jump in place: " + (landing.getSpawnCount() - countBefore) + " landing effect(s) (expected 1), fall " + String.format(Locale.ROOT, "%.2f, scale %.2f", Float.valueOf(landing.getLastFall()), Float.valueOf(landing.getLastScale())));
                countBefore = landing.getSpawnCount();
                SelfTest.command(mc, "/tp @p ~ ~10 ~");
                step = 65;
                wait = 36;
                break;
            }
            case 65: {
                SelfTest.screenshot(mc, "land_after_10_block_drop");
                SelfTest.report("10-block drop: " + (landing.getSpawnCount() - countBefore) + " landing effect(s) (expected 1), fall " + String.format(Locale.ROOT, "%.2f, scale %.2f", Float.valueOf(landing.getLastFall()), Float.valueOf(landing.getLastScale())));
                countBefore = landing.getSpawnCount();
                SelfTest.command(mc, "/tp @p ~ ~0.5 ~");
                step = 66;
                wait = 25;
                break;
            }
            case 66: {
                SelfTest.report("half-block drop (a slab step): " + (landing.getSpawnCount() - countBefore) + " landing effect(s) (expected 0)");
                landing.showFor.set(LandingImpactModule.ShowFor.ALL_PLAYERS);
                SelfTest.aim(mc, 0.0f, 20.0f);
                TestDummy.spawn(mc);
                landing.dummyJumps.set(true);
                countBefore = landing.getOtherSpawnCount();
                step = 67;
                wait = 110;
                break;
            }
            case 67: {
                SelfTest.report(String.format(Locale.ROOT, "test dummy landings seen: %d (it jumped every 2 s), its drawn feet were %.3f above the surface when the effect started", landing.getOtherSpawnCount() - countBefore, landing.getLastModelGap()));
                mc.field_71474_y.field_74320_O = 0;
                SelfTest.aura().setEnabled(true);
                SelfTest.aura().effect.set(EffectType.ORBIT_RINGS);
                hits.style.set(HitStyle.VORTEX);
                landing.style.set(LandingStyle.JUMP_CIRCLES);
                landing.showFor.set(LandingImpactModule.ShowFor.ONLY_ME);
                landing.dummyJumps.set(false);
                phaseTicks = 0;
                step = 72;
                wait = 10;
                break;
            }
            case 72: {
                SelfTest.lookAtDummy(mc);
                if (phaseTicks % 4 == 0) {
                    hits.playTest(mc);
                }
                if (phaseTicks % 11 == 0) {
                    landing.playTest(mc);
                }
                if (++phaseTicks == 70) {
                    SelfTest.screenshot(mc, "fight_aura_hits_landings");
                }
                if (phaseTicks < 80) break;
                float auraMs = SelfTest.aura().getRenderMillis();
                float hitMs = hits.getRenderMillis();
                float landMs = landing.getRenderMillis();
                SelfTest.report(String.format(Locale.ROOT, "normal fight (Target Aura + %d hit effects + %d landing effects): aura %.3f + hits %.3f + landings %.3f = %.3f ms/frame", hits.getActiveEffectCount(), landing.getActiveEffectCount(), Float.valueOf(auraMs), Float.valueOf(hitMs), Float.valueOf(landMs), Float.valueOf(auraMs + hitMs + landMs)));
                step = 73;
                break;
            }
            case 73: {
                landing.dummyJumps.set(false);
                TestDummy.remove(mc, false);
                landing.showFor.set(LandingImpactModule.ShowFor.ONLY_ME);
                mc.field_71474_y.field_74320_O = 0;
                SelfTest.aura().setEnabled(true);
                step = 68;
                wait = 5;
                break;
            }
            default: {
                step = 25;
                wait = 5;
            }
        }
    }

    private static void globalMode(ColorSetting.Mode mode) {
        ColorSetting g = FuriahsVisuals.instance.getGlobalColor();
        g.setMode(mode);
        if (mode == ColorSetting.Mode.STATIC) {
            g.setColorA(-13896248);
        }
    }

    private static SkyModule sky() {
        return FuriahsVisuals.instance.getSky();
    }

    private static void writeTestPanorama(Minecraft mc) {
        File file = new File(mc.field_71412_D, "config/furiahsvisuals/sky.png");
        if (file.isFile()) {
            return;
        }
        int w = 1024;
        int h = 512;
        BufferedImage img = new BufferedImage(w, h, 1);
        Graphics2D g = img.createGraphics();
        g.setPaint(new GradientPaint(0.0f, 0.0f, new Color(20, 30, 90), 0.0f, (float)h / 2.0f, new Color(240, 150, 120)));
        g.fillRect(0, 0, w, h / 2);
        g.setPaint(new GradientPaint(0.0f, (float)h / 2.0f, new Color(60, 40, 50), 0.0f, h, new Color(10, 10, 15)));
        g.fillRect(0, h / 2, w, h / 2);
        g.setColor(new Color(255, 255, 255, 60));
        for (int x = 0; x < w; x += w / 24) {
            g.drawLine(x, 0, x, h);
        }
        for (int y = 0; y < h; y += h / 12) {
            g.drawLine(0, y, w, y);
        }
        String[] names = new String[]{"S", "W", "N", "E"};
        Color[] colors = new Color[]{Color.RED, Color.GREEN, Color.CYAN, Color.YELLOW};
        g.setFont(new Font("SansSerif", 1, 48));
        for (int i = 0; i < 4; ++i) {
            int x = i * w / 4;
            g.setColor(colors[i]);
            g.fillOval(x - 20, h / 2 - 90, 40, 40);
            g.drawString(names[i], x - 14, h / 2 - 110);
        }
        g.dispose();
        try {
            file.getParentFile().mkdirs();
            ImageIO.write((RenderedImage)img, "png", file);
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.warn("[SelfTest] could not write the test panorama", (Throwable)e);
        }
    }

    static void buildBackdrop(Minecraft mc) {
        SelfTest.command(mc, "/gamerule sendCommandFeedback false");
        for (int i = 0; i < 15; ++i) {
            int x0 = -22 + i * 3;
            int wool = STRIPES[i % STRIPES.length];
            SelfTest.command(mc, String.format(Locale.ROOT, "/fill ~%d ~ ~12 ~%d ~9 ~12 wool %d", x0, x0 + 2, wool));
            SelfTest.command(mc, String.format(Locale.ROOT, "/fill ~%d ~-1 ~5 ~%d ~-1 ~11 wool %d", x0, x0 + 2, wool));
        }
    }

    private static void themeStep(Minecraft mc, Theme.Style style, boolean settingsPage) {
        FuriahsVisuals.instance.getTheme().set(style);
        SelfTest.screen(mc).showSettingsForTest(settingsPage);
        step = step == 19 ? 21 : step + 1;
        wait = 12;
    }

    static FuriahScreen screen(Minecraft mc) {
        if (!(mc.field_71462_r instanceof FuriahScreen)) {
            throw new IllegalStateException("menu is not open: " + mc.field_71462_r);
        }
        return (FuriahScreen)mc.field_71462_r;
    }

    static void report(String line) {
        FuriahsVisuals.LOG.info("[SelfTest] {}", new Object[]{line});
        REPORT.append(line).append('\n');
    }

    static void calm(Minecraft mc) {
        TestDummy.remove(mc, false);
        if (mc.field_71441_e != null && dummy != null) {
            mc.field_71441_e.func_73028_b(dummy.func_145782_y());
            dummy = null;
        }
        Combat.fightForTest(false);
    }

    static void spawnDummy(Minecraft mc) {
        EntityPlayerSP p = mc.field_71439_g;
        dummy = new EntityOtherPlayerMP((World)mc.field_71441_e, new GameProfile(UUID.randomUUID(), "Target"));
        dummy.func_70080_a(p.field_70165_t, p.field_70163_u, p.field_70161_v + 3.2, 180.0f, 0.0f);
        SelfTest.dummy.field_70759_as = 180.0f;
        SelfTest.dummy.field_70761_aq = 180.0f;
        mc.field_71441_e.func_73027_a(-4242, (Entity)dummy);
    }

    static void aim(Minecraft mc, float yawOffset) {
        SelfTest.aim(mc, yawOffset, 8.0f);
    }

    static void aim(Minecraft mc, float yaw, float pitch) {
        EntityPlayerSP p = mc.field_71439_g;
        p.field_70177_z = p.field_70126_B = yaw;
        p.field_70759_as = p.field_70758_at = yaw;
        p.field_70125_A = p.field_70127_C = pitch;
    }

    private static void setWaterMarkInMenus(boolean on) {
        for (Setting s : FuriahsVisuals.instance.getModules().get("watermark").getSettings()) {
            if (!s.getId().equals("showInMenus")) continue;
            ((BooleanSetting)s).set(on);
        }
    }

    static void screenshot(Minecraft mc, String name) {
        ScreenShotHelper.func_148259_a((File)mc.field_71412_D, (String)("furiah-selftest/" + name + ".png"), (int)mc.field_71443_c, (int)mc.field_71440_d, (Framebuffer)mc.func_147110_a());
        mc.field_71456_v.func_146158_b().func_146231_a();
        mc.field_71458_u.func_146257_b();
    }

    static void screenshotKeepChat(Minecraft mc, String name) {
        ScreenShotHelper.func_148259_a((File)mc.field_71412_D, (String)("furiah-selftest/" + name + ".png"), (int)mc.field_71443_c, (int)mc.field_71440_d, (Framebuffer)mc.func_147110_a());
    }

    static {
        REPORT = new StringBuilder();
        AUDIT_ONLY = "audit".equals(System.getProperty("furiahsvisuals.selftest.only"));
        LAYOUT_ONLY = "layout".equals(System.getProperty("furiahsvisuals.selftest.only"));
        WEBSITE_ONLY = "website".equals(System.getProperty("furiahsvisuals.selftest.only"));
        SHOTS = new Shot[]{new Shot(HitStyle.VORTEX, 0.0, 0.0, -3.0, 3.6, 0.6, 0.4, false, 8, 4, "dir_1_vortex_from_front_seen_from_side"), new Shot(HitStyle.VORTEX, -3.0, 0.0, 0.0, 0.4, 0.6, -3.6, false, 8, 4, "dir_2_vortex_from_left_seen_from_front"), new Shot(HitStyle.BLOCK_BURST, 0.0, 2.3, -1.4, 3.6, 0.6, 0.4, true, 2, 4, "dir_3_blockburst_crit_from_above_seen_from_side"), new Shot(HitStyle.SOUL_KNOCK, 0.0, 0.0, -3.0, 3.6, 0.6, 0.4, false, 8, 4, "dir_4_soulknock_from_front_seen_from_side"), new Shot(HitStyle.PIERCE, 0.0, 0.0, -3.0, 3.4, 0.6, 1.2, false, 8, 2, "dir_5_pierce_from_front_seen_from_side"), new Shot(HitStyle.SPARK_SPRAY, -3.0, 0.0, 0.0, 0.4, 0.6, -3.6, true, 8, 3, "dir_6_sparks_crit_from_left_seen_from_front")};
        STRIPES = new int[]{14, 1, 4, 5, 3, 11, 10, 2};
    }

    private static final class Shot {
        final HitStyle style;
        final double ax;
        final double ay;
        final double az;
        final double cx;
        final double cy;
        final double cz;
        final boolean crit;
        final int settle;
        final int wait;
        final String name;

        Shot(HitStyle style, double ax, double ay, double az, double cx, double cy, double cz, boolean crit, int settle, int wait, String name) {
            this.style = style;
            this.ax = ax;
            this.ay = ay;
            this.az = az;
            this.cx = cx;
            this.cy = cy;
            this.cz = cz;
            this.crit = crit;
            this.settle = settle;
            this.wait = wait;
            this.name = name;
        }
    }
}


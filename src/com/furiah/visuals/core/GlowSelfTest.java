/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.resources.ResourcePackRepository
 *  net.minecraft.client.resources.ResourcePackRepository$Entry
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 *  org.lwjgl.opengl.Display
 *  org.lwjgl.opengl.DisplayMode
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.glow.GlowModule;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ItemRulesSetting;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

final class GlowSelfTest {
    private static final String[][] ITEMS = new String[][]{{"diamond_sword", "sword", ""}, {"stone", "block", ""}, {"bow", "bow_drawing", "use"}, {"fishing_rod", "fishing_rod", ""}, {"filled_map", "map_both_hands", ""}, {"bread", "food_eating", "use"}, {"potion", "potion_drinking", "use"}, {"glass_pane", "glass_pane", ""}, {"stick", "resource_pack_3d_model", ""}, {"diamond_sword", "sword_blocking", "use"}};
    private static final String PACK = "furiah-glow-test-3d";
    private static int step;
    private static int index;
    private static int phase;
    private static int ticks;
    private static int flashesBefore;
    private static long fpsFrames;
    private static long fpsNanos;

    private GlowSelfTest() {
    }

    private static GlowModule glow() {
        return (GlowModule)FuriahsVisuals.instance.getModules().get("glow");
    }

    private static Module module(String id) {
        return FuriahsVisuals.instance.getModules().get(id);
    }

    private static void hold(Minecraft mc, String item) {
        if (item == null) {
            mc.field_71439_g.field_71071_by.field_70461_c = 8;
            return;
        }
        SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.0 " + item);
        mc.field_71439_g.field_71071_by.field_70461_c = 0;
    }

    private static void swing(Minecraft mc) {
        GlowSelfTest.glow().runTest();
    }

    private static void shot(Minecraft mc, String name) {
        SelfTest.screenshot(mc, "glow_" + name);
    }

    static int step(Minecraft mc) {
        GlowModule glow = GlowSelfTest.glow();
        EntityPlayerSP p = mc.field_71439_g;
        switch (step) {
            case 0: {
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/tp @p 200.5 4 200.5 0 6");
                step = 90;
                return 30;
            }
            case 90: {
                SelfTest.aim(mc, 0.0f, 6.0f);
                SelfTest.buildBackdrop(mc);
                step = 91;
                return 20;
            }
            case 91: {
                for (String id : new String[]{"target_aura", "hit_effect", "landing_impact", "dynamic_skies"}) {
                    GlowSelfTest.module(id).setEnabled(false);
                }
                glow.setEnabled(true);
                glow.resetToDefaults();
                glow.setMeasuring(true);
                SelfTest.command(mc, "/time set 18000");
                SelfTest.command(mc, "/clear");
                mc.field_71474_y.field_74320_O = 0;
                mc.field_71474_y.field_74319_N = false;
                mc.field_71474_y.field_74336_f = true;
                SelfTest.aim(mc, 0.0f, 6.0f);
                GlowSelfTest.writeTestPack(mc);
                SelfTest.report(String.format(Locale.ROOT, "glow: window %dx%d, preset codes: %s", mc.field_71443_c, mc.field_71440_d, glow.checkPresetCodes()));
                step = 1;
                return 20;
            }
            case 1: {
                GlowSelfTest.enablePack(mc, true);
                glow.applyPresetForTest("emerald_edge");
                index = 0;
                step = 2;
                return 40;
            }
            case 2: {
                String[] item = ITEMS[index];
                GlowSelfTest.hold(mc, item[0]);
                step = 3;
                return 12;
            }
            case 3: {
                String[] item = ITEMS[index];
                if ("use".equals(item[2]) && p.func_70694_bm() != null) {
                    ItemStack held = p.func_70694_bm();
                    p.func_71008_a(held, held.func_77988_m());
                }
                step = 4;
                return "use".equals(item[2]) ? 7 : 1;
            }
            case 4: {
                String[] item = ITEMS[index];
                GlowSelfTest.shot(mc, String.format(Locale.ROOT, "item_%02d_%s", index + 1, item[1]));
                if (index == 0) {
                    SelfTest.report("glow dump: " + glow.dumpForTest(new File(mc.field_71412_D, "screenshots/furiah-selftest")));
                }
                p.func_71041_bz();
                step = ++index < ITEMS.length ? 2 : 5;
                return 3;
            }
            case 5: {
                GlowSelfTest.enablePack(mc, false);
                GlowSelfTest.hold(mc, "diamond_sword");
                step = 6;
                return 25;
            }
            case 6: {
                GlowSelfTest.swing(mc);
                step = 7;
                return 2;
            }
            case 7: {
                GlowSelfTest.shot(mc, "motion_1_mid_swing");
                mc.field_71439_g.field_70737_aN = 10;
                mc.field_71439_g.field_70738_aO = 10;
                step = 8;
                return 3;
            }
            case 8: {
                GlowSelfTest.shot(mc, "motion_2_hurt_cam");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.1 golden_axe");
                step = 9;
                return 10;
            }
            case 9: {
                mc.field_71439_g.field_71071_by.field_70461_c = 1;
                step = 10;
                return 2;
            }
            case 10: {
                GlowSelfTest.shot(mc, "motion_3_mid_switch");
                mc.field_71439_g.field_71071_by.field_70461_c = 0;
                index = 0;
                phase = 0;
                step = 11;
                return 20;
            }
            case 11: {
                String id = GlowSelfTest.presetId(index);
                glow.applyPresetForTest(id);
                GlowSelfTest.hold(mc, "white_aura".equals(id) ? null : "diamond_sword");
                step = 12;
                return 14;
            }
            case 12: {
                GlowSelfTest.shot(mc, String.format(Locale.ROOT, "preset_%02d_%s_a_idle", index + 1, GlowSelfTest.presetId(index)));
                GlowSelfTest.swing(mc);
                step = 13;
                return 3;
            }
            case 13: {
                GlowSelfTest.shot(mc, String.format(Locale.ROOT, "preset_%02d_%s_b_swing", index + 1, GlowSelfTest.presetId(index)));
                step = ++index < 9 ? 11 : 60;
                return 12;
            }
            case 60: {
                glow.applyPresetForTest("electric");
                GlowSelfTest.hold(mc, "diamond_sword");
                phase = 0;
                step = 61;
                return 14;
            }
            case 61: {
                GlowSelfTest.shot(mc, "anim_electric_" + (phase + 1));
                if (++phase < 4) {
                    return 3;
                }
                glow.applyPresetForTest("ember");
                phase = 0;
                step = 62;
                return 14;
            }
            case 62: {
                GlowSelfTest.shot(mc, "anim_ember_" + (phase + 1));
                if (++phase < 2) {
                    return 4;
                }
                step = 14;
                return 2;
            }
            case 14: {
                SelfTest.command(mc, "/time set 6000");
                glow.applyPresetForTest("emerald_edge");
                GlowSelfTest.hold(mc, "diamond_sword");
                step = 15;
                return 20;
            }
            case 15: {
                GlowSelfTest.shot(mc, "day_1_emerald_edge");
                glow.applyPresetForTest("white_aura");
                GlowSelfTest.hold(mc, null);
                step = 16;
                return 14;
            }
            case 16: {
                GlowSelfTest.shot(mc, "day_2_white_aura");
                SelfTest.command(mc, "/time set 18000");
                glow.applyPresetForTest("emerald_edge");
                GlowSelfTest.hold(mc, "diamond_sword");
                mc.field_71474_y.field_74350_i = 60;
                mc.field_71474_y.field_74352_v = false;
                Display.setVSyncEnabled((boolean)false);
                step = 17;
                return 30;
            }
            case 17: 
            case 19: {
                GlowSelfTest.swing(mc);
                fpsFrames = glow.getFramesForTest();
                fpsNanos = System.nanoTime();
                ++step;
                return 3;
            }
            case 18: {
                SelfTest.report(String.format(Locale.ROOT, "glow trail at 60 FPS: %.0f FPS while the swing was photographed", GlowSelfTest.fps(glow)));
                GlowSelfTest.shot(mc, "trail_1_at_60_fps");
                mc.field_71474_y.field_74350_i = 240;
                step = 19;
                return 30;
            }
            case 20: {
                SelfTest.report(String.format(Locale.ROOT, "glow trail at 240 FPS: %.0f FPS while the swing was photographed", GlowSelfTest.fps(glow)));
                GlowSelfTest.shot(mc, "trail_2_at_240_fps");
                mc.field_71474_y.field_74350_i = 260;
                step = 21;
                return 20;
            }
            case 21: {
                mc.field_71474_y.field_74320_O = 1;
                step = 22;
                return 10;
            }
            case 22: {
                GlowSelfTest.shot(mc, "none_1_third_person");
                mc.field_71474_y.field_74320_O = 0;
                mc.field_71474_y.field_74319_N = true;
                step = 23;
                return 8;
            }
            case 23: {
                GlowSelfTest.shot(mc, "none_2_f1");
                mc.field_71474_y.field_74319_N = false;
                SelfTest.command(mc, "/gamemode 3");
                step = 24;
                return 15;
            }
            case 24: {
                GlowSelfTest.shot(mc, "none_3_spectator");
                SelfTest.command(mc, "/gamemode 1");
                step = 51;
                return 10;
            }
            case 51: {
                SelfTest.stopFlying(mc);
                step = 25;
                return 10;
            }
            case 25: {
                glow.applyPresetForTest("heartbeat");
                GlowSelfTest.hold(mc, "diamond_sword");
                SelfTest.aim(mc, 0.0f, 8.0f);
                TestDummy.spawn(mc);
                step = 26;
                return 20;
            }
            case 26: {
                SelfTest.lookAtDummy(mc);
                flashesBefore = glow.getFlashCountForTest();
                TestDummy.simulateClick(mc);
                step = 27;
                return 2;
            }
            case 27: {
                GlowSelfTest.shot(mc, "reactive_1_hit_flash");
                TestDummy.simulateClick(mc);
                step = 50;
                return 12;
            }
            case 50: {
                SelfTest.report(String.format(Locale.ROOT, "glow hit flashes from 2 clicks (1 real hit, 1 inside the damage cooldown), Hit Effect %s: %d", GlowSelfTest.module("hit_effect").isEnabled() ? "on" : "off", glow.getFlashCountForTest() - flashesBefore));
                glow.applyPresetForTest("emerald_edge");
                glow.targetBoost.set(1.0);
                TestDummy.place(p.field_70165_t, p.field_70163_u, p.field_70161_v + 2.4, 180.0f);
                SelfTest.lookAtDummy(mc);
                step = 28;
                return 20;
            }
            case 28: {
                GlowSelfTest.shot(mc, "reactive_2_target_boost");
                SelfTest.report(String.format(Locale.ROOT, "glow target boost while aiming at the dummy (Target Aura %s): %.2f", GlowSelfTest.module("target_aura").isEnabled() ? "on" : "off", Float.valueOf(glow.getBoostForTest())));
                SelfTest.aim(mc, 60.0f, 8.0f);
                step = 29;
                return 40;
            }
            case 29: {
                SelfTest.report(String.format(Locale.ROOT, "glow target boost two seconds after looking away: %.2f", Float.valueOf(glow.getBoostForTest())));
                TestDummy.remove(mc, false);
                glow.targetBoost.set(0.0);
                SelfTest.aim(mc, 0.0f, 6.0f);
                glow.applyPresetForTest("neon_outline");
                step = 30;
                return 15;
            }
            case 30: {
                GlowSelfTest.shot(mc, "color_1_chroma_around_a");
                SelfTest.report("glow dump with Around: " + glow.dumpForTest(new File(mc.field_71412_D, "screenshots/furiah-selftest")));
                step = 31;
                return 20;
            }
            case 31: {
                GlowSelfTest.shot(mc, "color_2_chroma_around_b");
                glow.applyPresetForTest("emerald_edge");
                glow.color.setMode(ColorSetting.Mode.GLOBAL);
                FuriahsVisuals.instance.getGlobalColor().setMode(ColorSetting.Mode.STATIC);
                FuriahsVisuals.instance.getGlobalColor().setColorA(-53200);
                step = 32;
                return 2;
            }
            case 32: {
                GlowSelfTest.shot(mc, "color_3_global_red");
                FuriahsVisuals.instance.getGlobalColor().reset();
                ItemRulesSetting rules = glow.overrides;
                ItemRulesSetting.Rule bow = rules.add("minecraft:bow");
                rules.setColor(bow, true, -12747777);
                ItemRulesSetting.Rule sword = rules.add("minecraft:diamond_sword");
                rules.setPreset(sword, "ghost_echo");
                GlowSelfTest.hold(mc, "bow");
                step = 33;
                return 14;
            }
            case 33: {
                GlowSelfTest.shot(mc, "override_1_bow_blue");
                GlowSelfTest.hold(mc, "diamond_sword");
                step = 34;
                return 14;
            }
            case 34: {
                GlowSelfTest.swing(mc);
                step = 35;
                return 3;
            }
            case 35: {
                GlowSelfTest.shot(mc, "override_2_sword_ghost_echo");
                glow.overrides.reset();
                glow.applyPresetForTest("emerald_edge");
                glow.color.setMode(ColorSetting.Mode.GRADIENT);
                glow.color.setColorA(-8128);
                glow.color.setColorB(-54678);
                glow.trailColorByAge.set(true);
                glow.trailLength.set(400.0);
                step = 70;
                return 14;
            }
            case 70: {
                GlowSelfTest.swing(mc);
                step = 71;
                return 4;
            }
            case 71: {
                GlowSelfTest.shot(mc, "blend_1_trail_color_by_age");
                glow.trailColorByAge.set(false);
                glow.trailLength.reset();
                glow.color.setMode(ColorSetting.Mode.STATIC);
                glow.color.setColorA(-16777216);
                glow.blend.set(GlowModule.Blend.ALPHA);
                glow.haloRadius.set(24.0);
                SelfTest.command(mc, "/time set 6000");
                step = 72;
                return 14;
            }
            case 72: {
                GlowSelfTest.shot(mc, "blend_2_alpha_black_shadow_by_day");
                glow.applyPresetForTest("soft_bloom");
                glow.blend.set(GlowModule.Blend.SCREEN);
                step = 73;
                return 14;
            }
            case 73: {
                GlowSelfTest.shot(mc, "blend_3_screen_soft_bloom_by_day");
                glow.blend.set(GlowModule.Blend.ADDITIVE);
                SelfTest.command(mc, "/time set 18000");
                glow.applyPresetForTest("emerald_edge");
                glow.color.setMode(ColorSetting.Mode.GLOBAL);
                SelfTest.aim(mc, 0.0f, 6.0f);
                glow.onlyFor.set(GlowModule.OnlyFor.WEAPONS);
                GlowSelfTest.hold(mc, "stone");
                step = 74;
                return 14;
            }
            case 74: {
                GlowSelfTest.shot(mc, "target_1_weapons_only_stone_no_glow");
                glow.onlyFor.set(GlowModule.OnlyFor.CUSTOM);
                glow.customItems.add("minecraft:stone");
                step = 75;
                return 6;
            }
            case 75: {
                GlowSelfTest.shot(mc, "target_2_custom_list_stone_glows");
                glow.onlyFor.set(GlowModule.OnlyFor.ALL);
                glow.customItems.reset();
                glow.bareHand.set(false);
                GlowSelfTest.hold(mc, null);
                step = 76;
                return 14;
            }
            case 76: {
                GlowSelfTest.shot(mc, "target_3_bare_hand_off");
                glow.bareHand.set(true);
                GlowSelfTest.hold(mc, "diamond_sword");
                SelfTest.report("glow presets: " + glow.checkPresetRow());
                phase = 0;
                ticks = 0;
                step = 36;
                return 20;
            }
            case 36: {
                if (phase > 0 && ++ticks % 7 == 0) {
                    GlowSelfTest.swing(mc);
                }
                if (ticks == 60) {
                    String[] names = new String[]{"Medium idle", "Medium swinging", "Low swinging", "High swinging"};
                    SelfTest.report(String.format(Locale.ROOT, "glow cost %dx%d %-16s %.3f ms GPU, %.3f ms CPU (mask %dx)", mc.field_71443_c, mc.field_71440_d, names[phase], Float.valueOf(glow.getGpuMillis()), Float.valueOf(glow.getCpuMillis()), glow.getMaskScale()));
                    ticks = 0;
                    if (++phase == 2) {
                        glow.quality.set(GlowModule.Quality.LOW);
                    } else if (phase == 3) {
                        glow.quality.set(GlowModule.Quality.HIGH);
                    } else if (phase == 4) {
                        glow.quality.set(GlowModule.Quality.MEDIUM);
                        glow.setProfiling(true);
                        step = 77;
                        return 0;
                    }
                }
                return 0;
            }
            case 77: {
                if (++ticks % 7 == 0) {
                    GlowSelfTest.swing(mc);
                }
                if (ticks >= 60) {
                    SelfTest.report(String.format(Locale.ROOT, "glow parts %dx%d Medium swinging: %s", mc.field_71443_c, mc.field_71440_d, glow.getPartReport()));
                    glow.setProfiling(false);
                    index = 0;
                    step = 37;
                    return 10;
                }
                return 0;
            }
            case 37: {
                int[][] sizes = new int[][]{{1280, 720}, {2560, 1440}, {3840, 2160}, {1920, 1080}};
                GlowSelfTest.resize(mc, sizes[index][0], sizes[index][1]);
                step = 38;
                return 25;
            }
            case 38: {
                if (index < 3) {
                    GlowSelfTest.shot(mc, String.format(Locale.ROOT, "size_%d_%dx%d", index + 1, mc.field_71443_c, mc.field_71440_d));
                    SelfTest.report(String.format(Locale.ROOT, "glow at %dx%d renders at %s, %.3f ms GPU", mc.field_71443_c, mc.field_71440_d, glow.getRenderSize(), Float.valueOf(glow.getGpuMillis())));
                }
                step = ++index < 4 ? 37 : 39;
                return 5;
            }
            case 39: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                step = 40;
                return 5;
            }
            case 40: {
                SelfTest.screen(mc).selectModuleForTest("glow");
                step = 41;
                return 25;
            }
            case 41: {
                GlowSelfTest.shot(mc, "menu_1_page");
                SelfTest.screen(mc).expandGroupsForTest(true);
                SelfTest.screen(mc).scrollForTest(330.0f);
                step = 42;
                return 25;
            }
            case 42: {
                GlowSelfTest.shot(mc, "menu_2_groups_open");
                SelfTest.screen(mc).dragSliderForTest(true);
                step = 43;
                return 15;
            }
            case 43: {
                GlowSelfTest.shot(mc, "menu_3_dragging_a_slider");
                SelfTest.screen(mc).dragSliderForTest(false);
                SelfTest.screen(mc).scrollForTest(0.0f);
                SelfTest.screen(mc).expandGroupsForTest(false);
                glow.applyPresetForTest("white_aura");
                step = 44;
                return 20;
            }
            case 44: {
                glow.runTest();
                step = 45;
                return 3;
            }
            case 45: {
                GlowSelfTest.shot(mc, "menu_4_swing_button");
                glow.simulateNoticeForTest("Glow is paused while an OptiFine shader pack is on (shader packs draw the hand their own way). Turn the shader pack off to use it.");
                step = 46;
                return 15;
            }
            case 46: {
                GlowSelfTest.shot(mc, "menu_5_unsupported_notice");
                glow.simulateNoticeForTest(null);
                glow.applyPresetForTest("emerald_edge");
                glow.color.setMode(ColorSetting.Mode.GLOBAL);
                glow.setMeasuring(false);
                mc.func_147108_a(null);
                return -1;
            }
        }
        return -1;
    }

    private static double fps(GlowModule glow) {
        double seconds = (double)(System.nanoTime() - fpsNanos) / 1.0E9;
        return seconds <= 0.0 ? 0.0 : (double)(glow.getFramesForTest() - fpsFrames) / seconds;
    }

    private static String presetId(int i) {
        String[] ids = new String[]{"emerald_edge", "white_aura", "neon_outline", "soft_bloom", "ghost_echo", "ember", "heartbeat", "inner_light", "electric"};
        return ids[i];
    }

    static void resize(Minecraft mc, int w, int h) {
        try {
            Display.setDisplayMode((DisplayMode)new DisplayMode(w, h));
            Method resize = ReflectionHelper.findMethod(Minecraft.class, (Object)mc, (String[])new String[]{"resize", "func_71370_a"}, (Class[])new Class[]{Integer.TYPE, Integer.TYPE});
            resize.invoke(mc, Display.getWidth(), Display.getHeight());
        }
        catch (Exception e) {
            FuriahsVisuals.LOG.warn("[SelfTest] could not resize the window to {}x{}", new Object[]{w, h, e});
        }
    }

    private static void writeTestPack(Minecraft mc) {
        File dir = new File(mc.field_71412_D, "resourcepacks/furiah-glow-test-3d");
        File model = new File(dir, "assets/minecraft/models/item/stick.json");
        if (model.isFile()) {
            return;
        }
        String faces = "{\"north\":{\"texture\":\"#all\"},\"south\":{\"texture\":\"#all\"},\"east\":{\"texture\":\"#all\"},\"west\":{\"texture\":\"#all\"},\"up\":{\"texture\":\"#all\"},\"down\":{\"texture\":\"#all\"}}";
        String json = "{\n  \"textures\": {\"all\": \"blocks/diamond_block\", \"particle\": \"blocks/diamond_block\"},\n  \"elements\": [\n    {\"from\": [7, 0, 7], \"to\": [9, 16, 9], \"faces\": " + faces + "},\n    {\"from\": [2, 11, 7.5], \"to\": [14, 13, 8.5], \"faces\": " + faces + "},\n    {\"from\": [4, 4, 4], \"to\": [12, 5, 12], \"rotation\": {\"origin\": [8, 4, 8], \"axis\": \"y\", \"angle\": 45}, \"faces\": " + faces + "},\n    {\"from\": [7.5, 13, 3], \"to\": [8.5, 15, 13], \"rotation\": {\"origin\": [8, 14, 8], \"axis\": \"x\", \"angle\": 22.5}, \"faces\": " + faces + "}\n  ],\n  \"display\": {\n    \"thirdperson\": {\"rotation\": [0, 90, -35], \"translation\": [0, 1.25, -3.5], \"scale\": [0.85, 0.85, 0.85]},\n    \"firstperson\": {\"rotation\": [0, -135, 25], \"translation\": [0, 4, 2], \"scale\": [1.7, 1.7, 1.7]},\n    \"gui\": {\"rotation\": [30, 45, 0], \"scale\": [0.8, 0.8, 0.8]}\n  }\n}\n";
        try {
            model.getParentFile().mkdirs();
            Files.write(model.toPath(), json.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
            Files.write(new File(dir, "pack.mcmeta").toPath(), "{\"pack\": {\"pack_format\": 1, \"description\": \"Furiah's Visuals glow test\"}}".getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.warn("[SelfTest] could not write the test resource pack", (Throwable)e);
        }
    }

    private static void enablePack(Minecraft mc, boolean on) {
        ResourcePackRepository repo = mc.func_110438_M();
        repo.func_110611_a();
        List<Object> chosen = Collections.emptyList();
        if (on) {
            for (ResourcePackRepository.Entry e : repo.func_110609_b()) {
                if (!e.func_110515_d().equals(PACK)) continue;
                chosen = Collections.singletonList(e);
            }
            if (chosen.isEmpty()) {
                SelfTest.report("glow: the test resource pack was not found");
                return;
            }
        }
        repo.func_148527_a(chosen);
        mc.field_71474_y.field_151453_l.clear();
        if (on) {
            mc.field_71474_y.field_151453_l.add(PACK);
        }
        mc.func_110436_a();
    }
}


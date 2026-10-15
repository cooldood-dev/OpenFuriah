/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.settings.KeyBinding
 *  org.lwjgl.input.Keyboard
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GlowSelfTest;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.sound.ModSounds;
import com.google.gson.JsonObject;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

final class WheelSelfTest {
    private static int step;
    private static int waits;
    private static float yaw0;
    private static float pitch0;
    private static int slot0;
    private static int lit0;
    private static double x0;
    private static double z0;
    private static Density.Mode viewBefore;
    private static Theme.Style themeBefore;

    private WheelSelfTest() {
    }

    private static WeaponsModule w() {
        return (WeaponsModule)FuriahsVisuals.instance.getModules().get("weapons");
    }

    private static void report(String line) {
        SelfTest.report("wheel: " + line);
    }

    private static String sounds() {
        return ModSounds.playedForTest().toString();
    }

    private static void islandOffsetY(double value) {
        for (Setting s : FuriahsVisuals.instance.getModules().get("watermark").getSettings()) {
            if (!s.getId().equals("offsetY")) continue;
            ((SliderSetting)s).set(value);
        }
    }

    static int step(Minecraft mc) {
        WeaponsModule m = WheelSelfTest.w();
        EntityPlayerSP p = mc.field_71439_g;
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                GlowSelfTest.resize(mc, 1920, 1080);
                themeBefore = FuriahsVisuals.instance.getTheme().get();
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                m.setEnabled(true);
                m.resetForTest();
                m.wheelForgetForTest();
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.0 minecraft:diamond_sword");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.1 minecraft:stick");
                p.field_71071_by.field_70461_c = 0;
                SelfTest.aim(mc, 0.0f, 6.0f);
                mc.field_71474_y.field_74320_O = 0;
                ModSounds.recordForTest(true);
                ModSounds.resetSpamGuardForTest();
                WheelSelfTest.report("key " + m.wheelKeySettingForTest().keyName() + " (Controls' Weapon Wheel: " + Keyboard.getKeyName((int)Keybinds.weaponWheel.func_151463_i()) + "), camera hook " + m.wheelTurnHookedForTest() + ", rule " + m.wheelRuleForTest() + ", slots " + m.wheelSlotsJsonForTest());
                return 40;
            }
            case 1: {
                WheelSelfTest.sounds();
                m.wheelKeyForTest(true);
                return 2;
            }
            case 2: {
                WheelSelfTest.report("100 ms after the key went down: " + m.wheelForTest() + " (expected PENDING: a tap would swap back)");
                return 4;
            }
            case 3: {
                WheelSelfTest.report("held 300 ms: " + m.wheelForTest() + " (expected OPEN, lit 0: Vanilla, the weapon the sword is now)");
                yaw0 = p.field_70177_z;
                pitch0 = p.field_70125_A;
                return 6;
            }
            case 4: {
                SelfTest.screenshot(mc, "wheel_01_open");
                p.func_70082_c(119.0f, -241.0f);
                return 2;
            }
            case 5: {
                WheelSelfTest.report(String.format(Locale.ROOT, "the mouse moved: camera %.1f/%.1f -> %.1f/%.1f (expected the same), lit %d (expected 3: Katana)", Float.valueOf(yaw0), Float.valueOf(pitch0), Float.valueOf(p.field_70177_z), Float.valueOf(p.field_70125_A), m.wheelLitForTest()));
                SelfTest.screenshot(mc, "wheel_02_lit_katana");
                waits = 0;
                return 1;
            }
            case 6: {
                if (!m.readyForTest("katana") && waits++ < 100) {
                    --step;
                    return 1;
                }
                m.wheelKeyForTest(false);
                return 2;
            }
            case 7: {
                WheelSelfTest.report("let go: " + m.wheelForTest() + ", rule " + m.wheelRuleForTest() + " (expected All swords -> katana), draw playing " + m.drawingForTest() + " (expected true), hotbar slot " + p.field_71071_by.field_70461_c + " (expected 0)");
                WheelSelfTest.report("sounds: open, ticks, pick: " + WheelSelfTest.sounds());
                return 12;
            }
            case 8: {
                SelfTest.screenshot(mc, "wheel_03_katana_drawn");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 9: {
                m.wheelKeyForTest(false);
                return 2;
            }
            case 10: {
                WheelSelfTest.report("a 50 ms tap: " + m.wheelForTest() + " (expected CLOSED: never shown), rule " + m.wheelRuleForTest() + " (expected vanilla: the previous weapon), sounds " + WheelSelfTest.sounds());
                m.wheelKeyForTest(true);
                return 1;
            }
            case 11: {
                m.wheelKeyForTest(false);
                return 2;
            }
            case 12: {
                WheelSelfTest.report("another tap: rule " + m.wheelRuleForTest() + " (expected katana again)");
                m.setForTest("wheel.mode", "TOGGLE");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 13: {
                m.wheelKeyForTest(false);
                return 2;
            }
            case 14: {
                WheelSelfTest.report("Toggle, pressed once and let go: " + m.wheelForTest() + " (expected OPEN, lit 3)");
                slot0 = p.field_71071_by.field_70461_c;
                boolean c1 = m.wheelMouseForTest(-1, false, -120);
                boolean c2 = m.wheelMouseForTest(-1, false, -120);
                WheelSelfTest.report("two scroll notches down: lit " + m.wheelLitForTest() + " (expected 5: Halberd), cancelled " + c1 + "/" + c2 + " (expected true: the hotbar does not scroll), hotbar slot " + p.field_71071_by.field_70461_c + " (expected " + slot0 + ")");
                KeyBinding.func_74507_a((int)mc.field_71474_y.field_151456_ac[2].func_151463_i());
                m.wheelKeyInputForTest();
                WheelSelfTest.report("hotbar key 3 while open: still pressed " + mc.field_71474_y.field_151456_ac[2].func_151468_f() + " (expected false: used up)");
                x0 = p.field_70165_t;
                z0 = p.field_70161_v;
                KeyBinding.func_74510_a((int)mc.field_71474_y.field_74351_w.func_151463_i(), (boolean)true);
                return 10;
            }
            case 15: {
                KeyBinding.func_74510_a((int)mc.field_71474_y.field_74351_w.func_151463_i(), (boolean)false);
                double moved = Math.sqrt((p.field_70165_t - x0) * (p.field_70165_t - x0) + (p.field_70161_v - z0) * (p.field_70161_v - z0));
                WheelSelfTest.report(String.format(Locale.ROOT, "walking while open: moved %.2f blocks (expected more than 1), %s, hotbar slot %d (expected %d)", moved, m.wheelForTest(), p.field_71071_by.field_70461_c, slot0));
                boolean c = m.wheelMouseForTest(0, true, 0);
                boolean released = m.wheelMouseForTest(0, false, 0);
                WheelSelfTest.report("left click: cancelled " + c + " (expected true: no attack), its release cancelled " + released + " (expected false), rule " + m.wheelRuleForTest() + " (expected halberd)");
                return 6;
            }
            case 16: {
                m.wheelKeyForTest(true);
                return 1;
            }
            case 17: {
                m.wheelKeyForTest(false);
                m.wheelMouseForTest(-1, false, 120);
                return 1;
            }
            case 18: {
                WheelSelfTest.report("open again (lit 5), one notch up: lit " + m.wheelLitForTest() + " (expected 4: Scythe)");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 19: {
                m.wheelKeyForTest(false);
                WheelSelfTest.report("Toggle, the key again: rule " + m.wheelRuleForTest() + " (expected scythe), " + m.wheelForTest());
                return 6;
            }
            case 20: {
                m.wheelKeyForTest(true);
                return 1;
            }
            case 21: {
                m.wheelKeyForTest(false);
                boolean rc = m.wheelMouseForTest(1, true, 0);
                WheelSelfTest.report("right click: cancelled " + rc + ", " + m.wheelForTest() + " (expected CLOSING), rule " + m.wheelRuleForTest() + " (expected scythe: unchanged), sounds " + WheelSelfTest.sounds());
                return 6;
            }
            case 22: {
                m.wheelKeyForTest(true);
                return 1;
            }
            case 23: {
                m.wheelKeyForTest(false);
                p.func_70082_c(0.0f, 122.4f);
                WheelSelfTest.report("the selector moved to the middle: lit " + m.wheelLitForTest() + " (expected -1)");
                m.wheelMouseForTest(0, true, 0);
                m.wheelMouseForTest(0, false, 0);
                WheelSelfTest.report("a click in the middle: " + m.wheelForTest() + ", rule " + m.wheelRuleForTest() + " (expected scythe: unchanged)");
                return 6;
            }
            case 24: {
                m.wheelKeyForTest(true);
                return 1;
            }
            case 25: {
                m.wheelKeyForTest(false);
                mc.func_71385_j();
                m.wheelKeyInputForTest();
                WheelSelfTest.report("Esc: screen " + (mc.field_71462_r == null ? "none" : mc.field_71462_r.getClass().getSimpleName()) + " (expected none: no pause menu), " + m.wheelForTest() + ", rule " + m.wheelRuleForTest() + " (expected scythe)");
                return 6;
            }
            case 26: {
                m.setForTest("wheel.freezeCamera", "false");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 27: {
                m.wheelKeyForTest(false);
                yaw0 = p.field_70177_z;
                lit0 = m.wheelLitForTest();
                p.func_70082_c(60.0f, 0.0f);
                WheelSelfTest.report(String.format(Locale.ROOT, "Freeze Camera off: the camera turned %.1f degrees (expected 9: vanilla's 0.15 a step), lit %d -> %d (expected the same)", Float.valueOf(p.field_70177_z - yaw0), lit0, m.wheelLitForTest()));
                m.wheelMouseForTest(1, true, 0);
                m.setForTest("wheel.freezeCamera", "true");
                SelfTest.aim(mc, 0.0f, 6.0f);
                return 6;
            }
            case 28: {
                m.setForTest("wheel.closeOnDamage", "true");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 29: {
                m.wheelKeyForTest(false);
                p.field_70738_aO = 10;
                p.field_70737_aN = 10;
                return 2;
            }
            case 30: {
                WheelSelfTest.report("hurt while open (Close When Hurt): " + m.wheelForTest() + " (expected CLOSING or CLOSED), rule " + m.wheelRuleForTest());
                p.field_70737_aN = 0;
                m.setForTest("wheel.closeOnDamage", "false");
                return 6;
            }
            case 31: {
                m.wheelSlotsForTest("vanilla,dagger,tactical_bayonet,karambit,butterfly_knife,katana,katana:gold,rapier,greatsword,scythe,scythe:void,halberd,chainsaw,photon_edge");
                m.setForTest("wheel.perPage", "8");
                m.ruleWeaponForTest("vanilla");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 32: {
                m.wheelKeyForTest(false);
                return 8;
            }
            case 33: {
                WheelSelfTest.report("14 slots, 8 a page: " + m.wheelForTest() + " (expected lit 0, page 0/2)");
                SelfTest.screenshot(mc, "wheel_04_page1");
                for (int i = 0; i < 8; ++i) {
                    m.wheelMouseForTest(-1, false, -120);
                }
                return 2;
            }
            case 34: {
                SelfTest.screenshot(mc, "wheel_05_page_turning");
                return 8;
            }
            case 35: {
                WheelSelfTest.report("eight notches down: " + m.wheelForTest() + " (expected lit 8, page 1/2)");
                SelfTest.screenshot(mc, "wheel_06_page2");
                m.wheelMouseForTest(-1, false, 120);
                m.wheelMouseForTest(-1, false, 120);
                return 6;
            }
            case 36: {
                WheelSelfTest.report("two notches back: " + m.wheelForTest() + " (expected lit 6: the gold Katana, page 0)");
                m.wheelMouseForTest(0, true, 0);
                m.wheelMouseForTest(0, false, 0);
                return 8;
            }
            case 37: {
                WheelSelfTest.report("picked: rule " + m.wheelRuleForTest() + " (expected katana (gold))");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 38: {
                m.wheelKeyForTest(false);
                return 8;
            }
            case 39: {
                WheelSelfTest.report("open again: " + m.wheelForTest() + " (expected lit 6: the gold Katana, not the plain one at 5)");
                SelfTest.screenshot(mc, "wheel_07_gold_katana_lit");
                m.wheelMouseForTest(1, true, 0);
                m.wheelSlotsForTest("vanilla,tactical_bayonet,dagger,katana,scythe,halberd,chainsaw,photon_edge");
                FuriahsVisuals.instance.getTheme().set(Theme.Style.LIQUID_GLASS);
                return 6;
            }
            case 40: {
                m.wheelKeyForTest(true);
                return 1;
            }
            case 41: {
                m.wheelKeyForTest(false);
                SelfTest.screenshot(mc, "wheel_08_opening");
                return 10;
            }
            case 42: {
                SelfTest.screenshot(mc, "wheel_09_match_liquid_glass");
                FuriahsVisuals.instance.getTheme().set(Theme.Style.LIGHT);
                return 8;
            }
            case 43: {
                SelfTest.screenshot(mc, "wheel_10_match_light");
                FuriahsVisuals.instance.getTheme().set(Theme.Style.DARK);
                m.setForTest("wheel.theme", "CUSTOM");
                m.setForTest("wheel.glass", "true");
                m.setForTest("wheel.border", "false");
                m.setForTest("wheel.backgroundOpacity", "45");
                return 8;
            }
            case 44: {
                SelfTest.screenshot(mc, "wheel_11_custom_glass");
                m.setForTest("wheel.theme", "MINIMAL");
                return 8;
            }
            case 45: {
                SelfTest.screenshot(mc, "wheel_12_minimal");
                m.setForTest("wheel.theme", "MATCH");
                m.setForTest("wheel.labels", "UNDER");
                return 8;
            }
            case 46: {
                SelfTest.screenshot(mc, "wheel_13_names_under");
                m.setForTest("wheel.labels", "NONE");
                m.setForTest("wheel.icons", "STATIC");
                return 10;
            }
            case 47: {
                SelfTest.screenshot(mc, "wheel_14_no_names_static");
                m.setForTest("wheel.labels", "CENTER");
                m.setForTest("wheel.blur", "false");
                return 8;
            }
            case 48: {
                SelfTest.screenshot(mc, "wheel_15_no_blur");
                m.setForTest("wheel.blur", "true");
                m.setForTest("wheel.icons", "LIVE");
                m.wheelMouseForTest(1, true, 0);
                return 1;
            }
            case 49: {
                SelfTest.screenshot(mc, "wheel_16_closing");
                return 8;
            }
            case 50: {
                m.wheelSlotsForTest("vanilla,dagger,tactical_bayonet,karambit,butterfly_knife,katana,rapier,greatsword,scythe,halberd,chainsaw,photon_edge");
                m.setForTest("wheel.perPage", "12");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 51: {
                m.wheelKeyForTest(false);
                return 30;
            }
            case 52: {
                m.wheelCostForTest();
                return 80;
            }
            case 53: {
                WheelSelfTest.report("cost, 12 live 3D pictures at 1080p: " + m.wheelCostForTest() + " (budget 0.5 ms); pictures last frame " + m.wheelPicturesForTest() + "; " + m.wheelLayoutForTest());
                SelfTest.screenshot(mc, "wheel_17_twelve_live");
                m.setForTest("wheel.icons", "STATIC");
                return 30;
            }
            case 54: {
                m.wheelCostForTest();
                return 60;
            }
            case 55: {
                WheelSelfTest.report("cost, 12 static pictures: " + m.wheelCostForTest());
                m.setForTest("wheel.icons", "LIVE");
                m.wheelMouseForTest(1, true, 0);
                return 20;
            }
            case 56: {
                m.wheelCostForTest();
                return 40;
            }
            case 57: {
                WheelSelfTest.report("cost while closed: " + m.wheelCostForTest() + " (expected 0 frames: nothing runs)");
                FuriahsVisuals.instance.getModules().get("watermark").setEnabled(true);
                FuriahsVisuals.instance.getWaterMark().islandScale().set(2.0);
                WheelSelfTest.islandOffsetY(160.0);
                m.setForTest("wheel.size", "60");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 58: {
                m.wheelKeyForTest(false);
                return 12;
            }
            case 59: {
                float[] island = FuriahsVisuals.instance.getWaterMark().islandBounds();
                WheelSelfTest.report("60% with the island lower and twice its size: " + m.wheelLayoutForTest() + "; island " + (island == null ? "none" : String.format(Locale.ROOT, "%.0f,%.0f %.0fx%.0f GUI units", Float.valueOf(island[0]), Float.valueOf(island[1]), Float.valueOf(island[2]), Float.valueOf(island[3]))) + " (expected shrunk yes)");
                SelfTest.screenshot(mc, "wheel_18_shrunk_for_island");
                m.wheelMouseForTest(1, true, 0);
                FuriahsVisuals.instance.getWaterMark().islandScale().reset();
                WheelSelfTest.islandOffsetY(0.0);
                FuriahsVisuals.instance.getModules().get("watermark").setEnabled(false);
                m.setForTest("wheel.size", "36");
                return 8;
            }
            case 60: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 61: {
                viewBefore = MenuPrefs.VIEW_THEME.get();
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                SelfTest.screen(mc).selectModuleForTest("weapons");
                return 20;
            }
            case 62: {
                WheelSelfTest.report("Weapons page: the wheel's group " + SelfTest.screen(mc).revealSettingForTest("wheel.key"));
                return 10;
            }
            case 63: {
                SelfTest.screenshot(mc, "wheel_19_weapons_group");
                WheelSelfTest.report("open the sub-page: " + SelfTest.screen(mc).openPageForTest("wheel"));
                return 20;
            }
            case 64: {
                WheelSelfTest.report("its groups: " + SelfTest.screen(mc).groupsForTest());
                SelfTest.screenshot(mc, "wheel_20_page_compact");
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                return 20;
            }
            case 65: {
                SelfTest.screenshot(mc, "wheel_21_page_comfortable");
                SelfTest.screen(mc).densityForTest(Density.Mode.DENSE);
                return 20;
            }
            case 66: {
                SelfTest.screenshot(mc, "wheel_22_page_dense");
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                SelfTest.screen(mc).searchForTest("quick swap");
                return 6;
            }
            case 67: {
                WheelSelfTest.report("search 'quick swap': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("weapon wheel");
                return 6;
            }
            case 68: {
                WheelSelfTest.report("search 'weapon wheel': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("");
                m.ruleWeaponForTest("vanilla");
                m.tryWheelForTest();
                return 12;
            }
            case 69: {
                SelfTest.screenshot(mc, "wheel_23_try_it");
                m.tryWheelPointForTest(0.7f, 0.7f);
                return 4;
            }
            case 70: {
                WheelSelfTest.report("Try It, the selector down and to the right: " + m.wheelForTest() + " (expected OPEN (menu), lit 5: the Katana of 12)");
                SelfTest.screenshot(mc, "wheel_24_try_it_lit");
                m.tryWheelClickForTest(0);
                return 12;
            }
            case 71: {
                WheelSelfTest.report("Try It, a click: rule " + m.wheelRuleForTest() + " (expected katana), " + m.wheelForTest() + ", popover open " + Popovers.isOpen() + " (expected false: closed after fading)");
                m.wheelKeySettingForTest().set(34);
                String set = Keyboard.getKeyName((int)Keybinds.weaponWheel.func_151463_i());
                m.wheelKeySettingForTest().reset();
                WheelSelfTest.report("the key set to G here: Controls' Weapon Wheel " + set + " (expected G); Reset: " + m.wheelKeySettingForTest().keyName() + " (expected B)");
                JsonObject snap = FuriahsVisuals.instance.getConfig().snapshot();
                JsonObject weapons = snap.getAsJsonObject("modules").getAsJsonObject("weapons");
                WheelSelfTest.report("a preset has wheel.slots " + weapons.has("wheel.slots") + ", wheel.size " + weapons.has("wheel.size") + ", wheel.theme " + weapons.has("wheel.theme") + ", wheel.key " + weapons.has("wheel.key") + " (expected true, true, true, false)");
                SelfTest.screen(mc).densityForTest(viewBefore);
                mc.func_147108_a(null);
                return 10;
            }
            case 72: {
                m.wheelSlotsForTest("vanilla,dagger,katana,longbow");
                m.wheelKeyForTest(true);
                return 1;
            }
            case 73: {
                m.wheelKeyForTest(false);
                return 8;
            }
            case 74: {
                WheelSelfTest.report("bows: " + m.wheelForTest() + " (expected OPEN, lit 2: the Katana), rules " + m.rulesForTest());
                m.wheelMouseForTest(-1, false, -120);
                return 4;
            }
            case 75: {
                WheelSelfTest.report("the Longbow lit, holding the sword: " + m.wheelForTest() + " (expected lit 3), the middle says " + m.wheelTargetForTest() + " (expected All bows (new rule))");
                SelfTest.screenshot(mc, "wheel_25_bow_lit");
                m.wheelMouseForTest(0, true, 0);
                m.wheelMouseForTest(0, false, 0);
                return 8;
            }
            case 76: {
                WheelSelfTest.report("the Longbow picked: rules " + m.rulesForTest() + " (expected All swords -> katana, All bows -> longbow), draw playing " + m.drawingForTest() + " (expected false: the sword in hand did not change)");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.2 minecraft:bow");
                p.field_71071_by.field_70461_c = 2;
                return 12;
            }
            case 77: {
                m.wheelKeyForTest(true);
                return 1;
            }
            case 78: {
                m.wheelKeyForTest(false);
                return 8;
            }
            case 79: {
                WheelSelfTest.report("holding the bow: " + m.wheelForTest() + " (expected lit 3: the bow rule's Longbow), the middle says " + m.wheelTargetForTest() + " (expected All bows)");
                m.wheelMouseForTest(-1, false, 120);
                return 4;
            }
            case 80: {
                WheelSelfTest.report("the Katana lit, holding the bow: the middle says " + m.wheelTargetForTest() + " (expected All bows: a melee weapon on a bow rule, as before)");
                SelfTest.screenshot(mc, "wheel_26_katana_for_the_bow");
                m.wheelMouseForTest(0, true, 0);
                m.wheelMouseForTest(0, false, 0);
                return 8;
            }
            case 81: {
                WheelSelfTest.report("the Katana picked, holding the bow: rules " + m.rulesForTest() + " (expected All swords -> katana, All bows -> katana)");
                p.field_71071_by.field_70461_c = 0;
                return 6;
            }
            case 82: {
                m.wheelKeyForTest(null);
                m.resetForTest();
                m.wheelForgetForTest();
                ModSounds.recordForTest(false);
                FuriahsVisuals.instance.getTheme().set(themeBefore);
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.0 minecraft:air");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.1 minecraft:air");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.2 minecraft:air");
                return 10;
            }
        }
        return -1;
    }
}


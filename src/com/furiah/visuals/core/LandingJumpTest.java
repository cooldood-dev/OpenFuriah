/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.block.Block
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.util.BlockPos
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.zip.Deflater;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.BlockPos;

final class LandingJumpTest {
    private static int step;
    private static int jumpsBefore;
    private static int landingsBefore;
    private static int phase;
    private static BlockPos block;
    private static String groundBlock;
    private static boolean wasInAir;
    private static boolean inWater;
    private static final String PRESET = "Landing Jump Test";
    private static final String[] NEW_IDS;

    private LandingJumpTest() {
    }

    private static LandingImpactModule landing() {
        return (LandingImpactModule)FuriahsVisuals.instance.getModules().get("landing_impact");
    }

    private static void mark() {
        jumpsBefore = LandingJumpTest.landing().getJumpCount();
        landingsBefore = LandingJumpTest.landing().getSpawnCount();
    }

    private static int jumps() {
        return LandingJumpTest.landing().getJumpCount() - jumpsBefore;
    }

    private static int landings() {
        return LandingJumpTest.landing().getSpawnCount() - landingsBefore;
    }

    private static void forward(Minecraft mc, boolean down) {
        KeyBinding.func_74510_a((int)mc.field_71474_y.field_74351_w.func_151463_i(), (boolean)down);
    }

    private static String at(int x, int y, int z) {
        return x + " " + y + " " + z;
    }

    private static String jumpSettings(LandingImpactModule l) {
        return String.format(Locale.ROOT, "trigger %s, strength %.0f, sprint %s, cooldown %.2f, edges %s, knockback %s", l.trigger.get(), l.jumpStrength.get(), l.sprintBoost.get(), l.jumpCooldown.get(), l.edgeJumps.get(), l.ignoreKnockback.get());
    }

    private static String landingJson(PresetManager.Preset p) {
        JsonObject modules = p.config.has("modules") ? p.config.getAsJsonObject("modules") : new JsonObject();
        return modules.has("landing_impact") ? modules.get("landing_impact").toString() : "";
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

    private static void presetsAndCodes(LandingImpactModule l) {
        PresetManager pm = FuriahsVisuals.instance.getPresets();
        l.trigger.set(LandingImpactModule.Trigger.BOTH);
        l.jumpStrength.set(120.0);
        l.sprintBoost.set(false);
        l.jumpCooldown.set(1.0);
        l.edgeJumps.set(true);
        l.ignoreKnockback.set(false);
        String changed = LandingJumpTest.jumpSettings(l);
        PresetManager.Preset old = pm.find(PRESET);
        if (old != null) {
            pm.delete(old);
        }
        String made = pm.create(PRESET);
        l.trigger.reset();
        l.jumpStrength.reset();
        l.sprintBoost.reset();
        l.jumpCooldown.reset();
        l.edgeJumps.reset();
        l.ignoreKnockback.reset();
        PresetManager.Preset p = pm.find(PRESET);
        if (p == null) {
            SelfTest.report("preset with the jump settings: not saved (FAIL: " + made + ")");
            return;
        }
        String warning = pm.load(p);
        String back = LandingJumpTest.jumpSettings(l);
        SelfTest.report("preset with the jump settings (" + changed + "): loaded back " + (back.equals(changed) ? "the same (OK)" : "DIFFERENT (FAIL: " + back + ")") + ", load warning: " + (warning == null ? "none (OK)" : warning));
        String name = pm.importCode(pm.exportCode(p));
        PresetManager.Preset in = name == null || name.startsWith("!") ? null : pm.find(name);
        SelfTest.report("its share code, imported as \"" + name + "\": the Landing Impact part " + (in != null && LandingJumpTest.landingJson(in).equals(LandingJumpTest.landingJson(p)) ? "is the same (OK)" : "DIFFERS (FAIL)"));
        if (in != null) {
            pm.delete(in);
        }
        JsonObject before = new JsonParser().parse(p.config.toString()).getAsJsonObject();
        JsonObject section = before.getAsJsonObject("modules").getAsJsonObject("landing_impact");
        for (String id : NEW_IDS) {
            section.remove(id);
        }
        String oldName = pm.importCode(LandingJumpTest.code("Before 1.33", before));
        PresetManager.Preset oldPreset = oldName == null || oldName.startsWith("!") ? null : pm.find(oldName);
        String oldWarning = oldPreset == null ? "not imported: " + oldName : pm.load(oldPreset);
        String loaded = LandingJumpTest.jumpSettings(l);
        String expected = "trigger LANDING, strength 70, sprint true, cooldown 0.30, edges false, knockback true";
        SelfTest.report("a code from before 1.33.0 (no Trigger, no jump settings): loaded as " + loaded + (loaded.equals(expected) ? " (OK)" : " (FAIL: expected " + expected + ")") + ", load warning: " + (oldWarning == null ? "none (OK)" : oldWarning));
        if (oldPreset != null) {
            pm.delete(oldPreset);
        }
        pm.delete(p);
    }

    static int step(Minecraft mc) {
        LandingImpactModule l = LandingJumpTest.landing();
        EntityPlayerSP p = mc.field_71439_g;
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                mc.func_147108_a(null);
                l.setEnabled(true);
                l.style.set(LandingStyle.JUMP_CIRCLES);
                l.showFor.set(LandingImpactModule.ShowFor.ONLY_ME);
                l.firstPerson.set(true);
                l.trigger.set(LandingImpactModule.Trigger.JUMP);
                l.jumpStrength.set(70.0);
                l.sprintBoost.set(true);
                l.jumpCooldown.set(0.3);
                l.ignoreKnockback.set(true);
                l.edgeJumps.set(false);
                l.onWorldChange();
                mc.field_71474_y.field_74320_O = 1;
                SelfTest.aim(mc, 0.0f, 35.0f);
                return 20;
            }
            case 1: {
                LandingJumpTest.mark();
                p.func_70664_aZ();
                return 3;
            }
            case 2: {
                SelfTest.screenshot(mc, "landjump_01_takeoff");
                return 20;
            }
            case 3: {
                SelfTest.report(String.format(Locale.ROOT, "jump in place (On jump): %d jump effect(s) (expected 1), %d landing effect(s) (expected 0), size %.3f (expected %.3f: a jump's landing at 70%%)", LandingJumpTest.jumps(), LandingJumpTest.landings(), Float.valueOf(l.getLastJumpScale()), Float.valueOf(l.normalJumpScaleForTest() * 0.7f)));
                LandingJumpTest.mark();
                LandingJumpTest.forward(mc, true);
                p.func_70031_b(true);
                p.func_70664_aZ();
                return 20;
            }
            case 4: {
                LandingJumpTest.forward(mc, false);
                p.func_70031_b(false);
                SelfTest.report(String.format(Locale.ROOT, "sprint-jump: %d jump effect(s) (expected 1), size %.3f (expected %.3f)", LandingJumpTest.jumps(), Float.valueOf(l.getLastJumpScale()), Float.valueOf(l.normalJumpScaleForTest() * 0.7f * 1.25f)));
                l.jumpCooldown.set(2.0);
                return 45;
            }
            case 5: {
                LandingJumpTest.mark();
                p.func_70664_aZ();
                return 14;
            }
            case 6: {
                p.func_70664_aZ();
                return 20;
            }
            case 7: {
                SelfTest.report("two jumps 0.7 s apart, Cooldown 2 s: " + LandingJumpTest.jumps() + " jump effect(s) (expected 1)");
                l.jumpCooldown.set(0.3);
                LandingJumpTest.mark();
                p.field_70738_aO = 10;
                p.field_70737_aN = 10;
                p.field_70181_x = 0.42;
                return 20;
            }
            case 8: {
                SelfTest.report("knocked into the air by a hit, Ignore Knockback on: " + LandingJumpTest.jumps() + " jump effect(s) (expected 0)");
                l.ignoreKnockback.set(false);
                LandingJumpTest.mark();
                p.field_70738_aO = 10;
                p.field_70737_aN = 10;
                p.field_70181_x = 0.42;
                return 20;
            }
            case 9: {
                SelfTest.report("the same with Ignore Knockback off: " + LandingJumpTest.jumps() + " jump effect(s) (expected 1)");
                l.ignoreKnockback.set(true);
                block = new BlockPos(p.field_70165_t, p.field_70163_u, p.field_70161_v);
                SelfTest.command(mc, "/setblock " + LandingJumpTest.at(block.func_177958_n(), block.func_177956_o(), block.func_177952_p()) + " minecraft:stone");
                return 5;
            }
            case 10: {
                SelfTest.command(mc, "/tp @p " + ((double)block.func_177958_n() + 0.5) + " " + (block.func_177956_o() + 1) + " " + ((double)block.func_177952_p() + 0.5));
                return 15;
            }
            case 11: {
                LandingJumpTest.mark();
                phase = 0;
                return 1;
            }
            case 12: {
                p.field_70159_w = 0.3;
                if (++phase < 6) {
                    --step;
                    return 1;
                }
                return 25;
            }
            case 13: {
                SelfTest.report("walking off an edge, Also When Walking Off Edges off: " + LandingJumpTest.jumps() + " jump effect(s) (expected 0)");
                l.edgeJumps.set(true);
                SelfTest.command(mc, "/tp @p " + ((double)block.func_177958_n() + 0.5) + " " + (block.func_177956_o() + 1) + " " + ((double)block.func_177952_p() + 0.5));
                return 15;
            }
            case 14: {
                LandingJumpTest.mark();
                phase = 0;
                return 1;
            }
            case 15: {
                p.field_70159_w = 0.3;
                if (++phase < 6) {
                    --step;
                    return 1;
                }
                return 25;
            }
            case 16: {
                SelfTest.report("walking off an edge, Also When Walking Off Edges on: " + LandingJumpTest.jumps() + " jump effect(s) (expected 1)");
                SelfTest.command(mc, "/setblock " + LandingJumpTest.at(block.func_177958_n(), block.func_177956_o(), block.func_177952_p()) + " minecraft:air");
                SelfTest.command(mc, "/setblock " + LandingJumpTest.at(block.func_177958_n() + 1, block.func_177956_o(), block.func_177952_p()) + " minecraft:stone_slab 0");
                SelfTest.command(mc, "/tp @p " + ((double)block.func_177958_n() + 0.5) + " " + block.func_177956_o() + " " + ((double)block.func_177952_p() + 0.5));
                return 15;
            }
            case 17: {
                LandingJumpTest.mark();
                phase = 0;
                return 1;
            }
            case 18: {
                p.field_70159_w = 0.3;
                if (++phase < 10) {
                    --step;
                    return 1;
                }
                return 25;
            }
            case 19: {
                SelfTest.report("walking up a slab and down its other side, Also When Walking Off Edges on: " + LandingJumpTest.jumps() + " jump effect(s) (expected 0)");
                l.edgeJumps.set(false);
                SelfTest.command(mc, "/setblock " + LandingJumpTest.at(block.func_177958_n() + 1, block.func_177956_o(), block.func_177952_p()) + " minecraft:air");
                l.trigger.set(LandingImpactModule.Trigger.BOTH);
                l.onWorldChange();
                return 15;
            }
            case 20: {
                LandingJumpTest.mark();
                p.func_70664_aZ();
                wasInAir = false;
                phase = 0;
                return 1;
            }
            case 21: {
                if (!p.field_70122_E) {
                    wasInAir = true;
                }
                if (!(wasInAir && p.field_70122_E || ++phase >= 40)) {
                    --step;
                    return 1;
                }
                p.func_70664_aZ();
                return 25;
            }
            case 22: {
                SelfTest.report("Both, bunny hopping (jump, land, jump at once, land): " + LandingJumpTest.jumps() + " jump effect(s) (expected 1), " + LandingJumpTest.landings() + " landing effect(s) (expected 2)");
                l.trigger.set(LandingImpactModule.Trigger.JUMP);
                l.showFor.set(LandingImpactModule.ShowFor.ALL_PLAYERS);
                SelfTest.aim(mc, 0.0f, 20.0f);
                TestDummy.spawn(mc);
                l.dummyJumps.set(true);
                jumpsBefore = l.getOtherJumpCount();
                return 110;
            }
            case 23: {
                SelfTest.report("test dummy's jumps seen (it jumps every 2 s): " + (l.getOtherJumpCount() - jumpsBefore) + " (expected 2 or more)");
                SelfTest.screenshot(mc, "landjump_02_dummy");
                TestDummy.setSendsGround(false);
                l.onWorldChange();
                jumpsBefore = l.getOtherJumpCount();
                return 110;
            }
            case 24: {
                SelfTest.report("the dummy's jumps when its packets never say \"on ground\": " + (l.getOtherJumpCount() - jumpsBefore) + " (expected 2 or more)");
                TestDummy.setSendsGround(true);
                l.dummyJumps.set(false);
                TestDummy.remove(mc, false);
                l.showFor.set(LandingImpactModule.ShowFor.ONLY_ME);
                block = new BlockPos(p.field_70165_t, p.field_70163_u - 0.5, p.field_70161_v);
                IBlockState under = mc.field_71441_e.func_180495_p(block);
                groundBlock = Block.field_149771_c.func_177774_c((Object)under.func_177230_c()) + " " + under.func_177230_c().func_176201_c(under);
                SelfTest.command(mc, "/tp @p " + ((double)block.func_177958_n() + 0.5) + " " + (block.func_177956_o() + 1) + " " + ((double)block.func_177952_p() + 0.5));
                SelfTest.command(mc, "/setblock " + LandingJumpTest.at(block.func_177958_n(), block.func_177956_o(), block.func_177952_p()) + " minecraft:water");
                return 20;
            }
            case 25: {
                inWater = p.field_70122_E && p.func_70090_H();
                LandingJumpTest.mark();
                p.func_70664_aZ();
                return 20;
            }
            case 26: {
                SelfTest.report("a jump from the bottom of a pool (standing in water: " + inWater + "): " + LandingJumpTest.jumps() + " jump effect(s) (expected 0)");
                SelfTest.command(mc, "/tp @p " + ((double)block.func_177958_n() + 0.5) + " " + (block.func_177956_o() + 1) + " " + ((double)block.func_177952_p() + 0.5));
                SelfTest.command(mc, "/setblock " + LandingJumpTest.at(block.func_177958_n(), block.func_177956_o(), block.func_177952_p()) + " " + groundBlock);
                phase = 0;
                return 15;
            }
            case 27: {
                if (phase == 0) {
                    l.trigger.set(LandingImpactModule.Trigger.BOTH);
                    LandingJumpTest.mark();
                    SelfTest.command(mc, "/tp @p ~ ~5 ~");
                    phase = 1;
                    --step;
                    return 40;
                }
                if (phase == 1) {
                    SelfTest.report(String.format(Locale.ROOT, "teleported 5 blocks up (Both): %d jump effect(s) (expected 0), %d landing effect(s) (expected 1, the fall from there), fall %.2f (expected about 5)", LandingJumpTest.jumps(), LandingJumpTest.landings(), Float.valueOf(l.getLastFall())));
                    LandingJumpTest.mark();
                    SelfTest.command(mc, "/tp @p ~10 ~ ~");
                    phase = 2;
                    --step;
                    return 20;
                }
                SelfTest.report("teleported 10 blocks sideways (Both): " + LandingJumpTest.jumps() + " jump effect(s) (expected 0), " + LandingJumpTest.landings() + " landing effect(s) (expected 0)");
                l.trigger.set(LandingImpactModule.Trigger.JUMP);
                mc.field_71474_y.field_74320_O = 0;
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 30;
            }
            case 28: {
                SelfTest.screen(mc).selectModuleForTest("landing_impact");
                return 40;
            }
            case 29: {
                SelfTest.report("preview buttons: " + SelfTest.screen(mc).previewTestsForTest());
                SelfTest.screen(mc).previewTestForTest(1);
                return 6;
            }
            case 30: {
                SelfTest.screenshot(mc, "landjump_03_preview_test_jump");
                SelfTest.report("preview after Test jump: " + l.previewEffectsForTest() + " effect(s) playing (expected 1)");
                SelfTest.screen(mc).previewTestForTest(0);
                return 22;
            }
            case 31: {
                SelfTest.screenshot(mc, "landjump_04_preview_test_landing");
                SelfTest.report("preview after Test landing: " + l.previewEffectsForTest() + " effect(s) playing (expected 1)");
                return 2;
            }
            case 32: {
                l.trigger.set(LandingImpactModule.Trigger.BOTH);
                return 10;
            }
            case 33: {
                SelfTest.report("the Trigger's options unfold under it: " + SelfTest.screen(mc).optionsForTest("trigger", true));
                return 20;
            }
            case 34: {
                SelfTest.screenshot(mc, "landjump_05_trigger_options");
                SelfTest.screen(mc).optionsForTest("trigger", false);
                return 10;
            }
            case 35: {
                for (String words : new String[]{"on jump", "takeoff", "ledge", "knockback", "sprint", "bunny hop", "jump strength"}) {
                    SelfTest.screen(mc).searchForTest(words);
                    SelfTest.report("search '" + words + "': " + SelfTest.screen(mc).searchRowsForTest());
                }
                SelfTest.screen(mc).searchForTest("");
                return 5;
            }
            case 36: {
                LandingJumpTest.presetsAndCodes(l);
                return 10;
            }
            case 37: {
                l.trigger.set(LandingImpactModule.Trigger.LANDING);
                mc.func_147108_a(null);
                return 10;
            }
        }
        return -1;
    }

    static {
        NEW_IDS = new String[]{"trigger", "edgeJumps", "ignoreKnockback", "jumpStrength", "sprintBoost", "jumpCooldown"};
    }
}


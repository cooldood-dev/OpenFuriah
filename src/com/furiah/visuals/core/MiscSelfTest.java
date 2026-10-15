/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.inventory.GuiInventory
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.render.BodyProxy;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

final class MiscSelfTest {
    private static int step;
    private static int armorBefore;
    private static Density.Mode viewBefore;

    private MiscSelfTest() {
    }

    private static MiscModule misc() {
        return (MiscModule)FuriahsVisuals.instance.getModules().get("misc");
    }

    private static void hideAll(MiscModule m, boolean on) {
        for (int p = 0; p < 4; ++p) {
            m.hideForTest(p, true, on);
            m.hideForTest(p, false, on);
        }
    }

    private static void dress(EntityOtherPlayerMP d, boolean pumpkin) {
        d.func_70062_b(4, pumpkin ? new ItemStack(Blocks.field_150423_aK) : new ItemStack((Item)Items.field_151161_ac));
        d.func_70062_b(3, new ItemStack((Item)Items.field_151163_ad));
        d.func_70062_b(2, new ItemStack((Item)Items.field_151165_aa));
        d.func_70062_b(1, new ItemStack((Item)Items.field_151151_aj));
    }

    static int step(Minecraft mc) {
        MiscModule m = MiscSelfTest.misc();
        EntityPlayerSP p = mc.field_71439_g;
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                m.setEnabled(true);
                MiscSelfTest.hideAll(m, false);
                m.heads.set(true);
                m.hurtShake.set(100.0);
                boolean[] hooks = m.hooksForTest();
                SelfTest.report("misc: hooks: armor pieces and heads " + hooks[0] + ", hurt camera " + hooks[1] + " (expected true, true)");
                String ench = " 1 0 {ench:[{id:0,lvl:1}]}";
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.head minecraft:diamond_helmet" + ench);
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.chest minecraft:diamond_chestplate" + ench);
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.legs minecraft:iron_leggings" + ench);
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.feet minecraft:golden_boots" + ench);
                SelfTest.command(mc, "/summon Zombie ~2.4 ~ ~5 {NoAI:1,PersistenceRequired:1,Silent:1}");
                SelfTest.command(mc, "/summon ArmorStand ~-2.4 ~ ~5");
                SelfTest.aim(mc, 0.0f, 12.0f);
                TestDummy.spawn(mc);
                return 20;
            }
            case 1: {
                MiscSelfTest.dress(TestDummy.get(), false);
                String[][] gear = new String[][]{{"head", "diamond_helmet"}, {"chest", "diamond_chestplate"}, {"legs", "iron_leggings"}, {"feet", "golden_boots"}};
                for (String mob : new String[]{"Zombie", "ArmorStand"}) {
                    for (String[] g : gear) {
                        SelfTest.command(mc, "/replaceitem entity @e[type=" + mob + ",c=1] slot.armor." + g[0] + " minecraft:" + g[1]);
                    }
                }
                SelfTest.aim(mc, -28.0f, 12.0f);
                mc.field_71474_y.field_74320_O = 1;
                armorBefore = p.func_70658_aO();
                return 15;
            }
            case 2: {
                SelfTest.screenshot(mc, "misc_01_all_armor");
                m.hideForTest(0, true, true);
                m.hideForTest(1, true, true);
                m.hideForTest(2, false, true);
                m.hideForTest(3, false, true);
                return 6;
            }
            case 3: {
                SelfTest.screenshot(mc, "misc_02_some_hidden");
                SelfTest.report("misc: your helmet and chestplate hidden, the dummy's leggings and boots: your armor value " + armorBefore + " -> " + p.func_70658_aO() + " (expected the same); summary \"" + m.summary() + "\"");
                MiscSelfTest.hideAll(m, true);
                return 6;
            }
            case 4: {
                SelfTest.screenshot(mc, "misc_03_all_hidden_mobs_untouched");
                MiscSelfTest.dress(TestDummy.get(), true);
                return 4;
            }
            case 5: {
                SelfTest.screenshot(mc, "misc_04_pumpkin_hidden");
                m.heads.set(false);
                return 4;
            }
            case 6: {
                SelfTest.screenshot(mc, "misc_05_pumpkin_shown");
                m.heads.set(true);
                MiscSelfTest.dress(TestDummy.get(), false);
                MiscSelfTest.hideAll(m, false);
                m.hideForTest(0, true, true);
                m.hideForTest(1, true, true);
                SelfTest.command(mc, "/gamemode 0");
                return 10;
            }
            case 7: {
                mc.func_147108_a((GuiScreen)new GuiInventory((EntityPlayer)p));
                return 10;
            }
            case 8: {
                SelfTest.screenshot(mc, "misc_06_inventory");
                mc.func_147108_a(null);
                SelfTest.command(mc, "/gamemode 1");
                m.hideForTest(0, false, true);
                m.hideForTest(1, false, true);
                BodyProxy.Snapshot copy = new BodyProxy.Snapshot().capture((EntityPlayer)TestDummy.get(), 1.0f);
                SelfTest.report("misc: a body copy of the dummy (its helmet and chestplate hidden): helmet " + (copy.armor[3] != null) + ", chestplate " + (copy.armor[2] != null) + ", leggings " + (copy.armor[1] != null) + ", boots " + (copy.armor[0] != null) + " (expected false, false, true, true)");
                FuriahsVisuals.instance.getModules().get("kill_effects").setEnabled(true);
                TestDummy.kill(mc);
                return 7;
            }
            case 9: {
                SelfTest.screenshot(mc, "misc_07_kill_body_copy");
                return 80;
            }
            case 10: {
                MiscSelfTest.hideAll(m, false);
                mc.field_71474_y.field_74320_O = 0;
                SelfTest.aim(mc, 0.0f, 0.0f);
                m.hurtOn.set(true);
                m.hurtShake.set(0.0);
                p.field_70738_aO = 10;
                p.field_70737_aN = 9;
                p.field_70739_aP = 0.0f;
                return 1;
            }
            case 11: {
                p.field_70737_aN = 9;
                SelfTest.screenshot(mc, "misc_08_hurt_0");
                SelfTest.report(String.format(Locale.ROOT, "misc: Hurt Shake 0%%: tilt %.1f\u00b0 (expected 0)", Float.valueOf(m.lastTiltForTest())));
                m.hurtShake.set(50.0);
                return 1;
            }
            case 12: {
                p.field_70737_aN = 9;
                SelfTest.screenshot(mc, "misc_09_hurt_50");
                SelfTest.report(String.format(Locale.ROOT, "misc: Hurt Shake 50%%: tilt %.1f\u00b0 (expected 7)", Float.valueOf(m.lastTiltForTest())));
                m.hurtShake.set(100.0);
                return 1;
            }
            case 13: {
                p.field_70737_aN = 9;
                SelfTest.screenshot(mc, "misc_10_hurt_100");
                SelfTest.report(String.format(Locale.ROOT, "misc: Hurt Shake 100%%: tilt %.1f\u00b0 (expected 14, vanilla)", Float.valueOf(m.lastTiltForTest())));
                p.field_70737_aN = 0;
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 14: {
                viewBefore = MenuPrefs.VIEW_THEME.get();
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("misc");
                m.hideForTest(0, true, true);
                m.hideForTest(2, false, true);
                return 25;
            }
            case 15: {
                SelfTest.screenshot(mc, "misc_11_page");
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                return 20;
            }
            case 16: {
                SelfTest.screenshot(mc, "misc_12_page_compact");
                SelfTest.screen(mc).densityForTest(Density.Mode.DENSE);
                return 20;
            }
            case 17: {
                SelfTest.screenshot(mc, "misc_13_page_dense");
                SelfTest.screen(mc).searchForTest("helmet");
                return 6;
            }
            case 18: {
                SelfTest.report("misc: search 'helmet': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("hurt cam");
                return 4;
            }
            case 19: {
                SelfTest.report("misc: search 'hurt cam': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("");
                SelfTest.screen(mc).densityForTest(viewBefore);
                mc.func_147108_a(null);
                MiscSelfTest.hideAll(m, false);
                m.armorOn.set(false);
                m.hurtOn.set(false);
                for (String slot : new String[]{"head", "chest", "legs", "feet"}) {
                    SelfTest.command(mc, "/replaceitem entity @p slot.armor." + slot + " minecraft:air");
                }
                SelfTest.command(mc, "/kill @e[type=Zombie]");
                SelfTest.command(mc, "/kill @e[type=ArmorStand]");
                TestDummy.remove(mc, false);
                return 10;
            }
        }
        return -1;
    }
}


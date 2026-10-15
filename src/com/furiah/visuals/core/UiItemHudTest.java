/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.SelfTest;
import net.minecraft.client.Minecraft;

final class UiItemHudTest {
    private UiItemHudTest() {
    }

    private static void run(Minecraft mc, String cmd) {
        SelfTest.command(mc, cmd);
    }

    static void setup(Minecraft mc) {
        UiItemHudTest.run(mc, "/gamemode 0");
        UiItemHudTest.run(mc, "/effect @p clear");
        String[] items = new String[]{"diamond_sword", "bow", "iron_pickaxe 1 180", "planks 48", "golden_apple 3", "ender_pearl 16", "cooked_beef 12", "", "water_bucket"};
        for (int i = 0; i < items.length; ++i) {
            UiItemHudTest.run(mc, items[i].isEmpty() ? "/replaceitem entity @p slot.hotbar." + i + " air" : "/replaceitem entity @p slot.hotbar." + i + " minecraft:" + items[i]);
        }
        UiItemHudTest.run(mc, "/replaceitem entity @p slot.armor.chest minecraft:iron_chestplate");
        UiItemHudTest.run(mc, "/replaceitem entity @p slot.armor.legs minecraft:iron_leggings");
        UiItemHudTest.run(mc, "/xp -1000L @p");
        UiItemHudTest.run(mc, "/xp 23L @p");
        UiItemHudTest.run(mc, "/xp 60 @p");
        mc.field_71439_g.field_71071_by.field_70461_c = 0;
    }

    static void damage(Minecraft mc) {
        UiItemHudTest.run(mc, "/effect @p minecraft:instant_damage 1 0");
    }

    static void heal(Minecraft mc) {
        UiItemHudTest.run(mc, "/effect @p minecraft:instant_health 1 1");
    }

    static void effect(Minecraft mc, String name) {
        UiItemHudTest.run(mc, "/effect @p minecraft:" + name + " 30 0");
    }

    static void clear(Minecraft mc) {
        UiItemHudTest.run(mc, "/effect @p clear");
    }

    static void water(Minecraft mc, boolean on) {
        UiItemHudTest.run(mc, on ? "/fill ~-1 ~ ~-1 ~1 ~2 ~1 water" : "/fill ~-6 ~ ~-6 ~6 ~3 ~6 air");
    }

    static void give(Minecraft mc) {
        UiItemHudTest.run(mc, "/give @p minecraft:planks 8");
    }

    static void level(Minecraft mc) {
        UiItemHudTest.run(mc, "/xp 1L @p");
    }

    static void end(Minecraft mc) {
        UiItemHudTest.run(mc, "/effect @p clear");
        UiItemHudTest.run(mc, "/fill ~-6 ~ ~-6 ~6 ~3 ~6 air");
        UiItemHudTest.run(mc, "/gamemode 1");
    }
}


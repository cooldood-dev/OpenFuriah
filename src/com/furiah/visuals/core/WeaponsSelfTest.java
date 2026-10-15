/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.item.EntityItemFrame
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.EnumFacing
 *  net.minecraft.util.MathHelper
 *  net.minecraft.world.World
 *  net.minecraft.world.chunk.Chunk
 */
package com.furiah.visuals.core;

import com.furiah.visuals.asset.AssetSounds;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.WeaponsIntegration;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.module.weapons.WeaponHooks;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.sound.ModSounds;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

final class WeaponsSelfTest {
    private static int step;
    private static int waited;
    private static boolean drawBack;
    private static final String[][] SCRIPT;
    private static final String[][] GUI_SCRIPT;
    private static final boolean GUI;
    private static final boolean HOLD;
    private static String[][] holdScript;
    private static final boolean IMPORT;
    private static final boolean WORLD;
    private static final boolean PERF;
    private static String[][] perf;
    private static final String[][] WORLD_SCRIPT;
    private static final boolean INTEGRATION;
    private static final String[][] INTEGRATION_SCRIPT;
    private static float flareMax;
    private static int flareTicks;
    private static final boolean IMPORT_PX;
    private static String[][] importPx;
    private static final boolean PIXEL;
    private static String[][] pixelScript;
    private static final boolean BOW;
    private static String[][] bowScript;
    private static EntityOtherPlayerMP dummy;
    private static boolean hooksReported;
    private static boolean lastListed;

    private static String[][] perfScript() {
        String[] stringArray;
        ArrayList<String[]> s = new ArrayList<String[]>();
        s.add(new String[]{"set:otherPlayers=true", "1"});
        s.add(new String[]{"dummy", "10"});
        String only = System.getProperty("furiahsvisuals.selftest.weapon");
        if (only != null) {
            stringArray = only.split(",");
        } else {
            String[] stringArray2 = new String[7];
            stringArray2[0] = "chainsaw";
            stringArray2[1] = "greatsword";
            stringArray2[2] = "photon_edge";
            stringArray2[3] = "crystal_staff";
            stringArray2[4] = "thermal_machete";
            stringArray2[5] = "shock_baton";
            stringArray = stringArray2;
            stringArray2[6] = "frostbrand";
        }
        String[] ids = stringArray;
        List<String> bows = Arrays.asList("longbow", "seraph_bow", "crescent_bow");
        for (String id : ids) {
            boolean bow = bows.contains(id);
            s.add(new String[]{bow ? "give:bow" : "give:sword", "2"});
            for (String style : new String[]{"HD", "PIXELATED"}) {
                s.add(new String[]{"set:style=" + style, "1"});
                s.add(new String[]{(bow ? "bowrule:" : "rule:") + id, "1"});
                s.add(new String[]{"load:" + id, "2"});
                if (style.equals("PIXELATED")) {
                    s.add(new String[]{"pixload:" + id, "2"});
                }
                s.add(new String[]{"aim:0,10", "40"});
                s.add(new String[]{"timing:on", "80"});
                s.add(new String[]{"timing:off:" + id + " " + style + " first person", "1"});
                s.add(new String[]{"view:1", "10"});
                s.add(new String[]{"timing:on", "60"});
                s.add(new String[]{"timing:off:" + id + " " + style + " third person", "1"});
                s.add(new String[]{"view:0", "5"});
            }
        }
        s.add(new String[]{"set:style=HD", "1"});
        s.add(new String[]{"undummy", "2"});
        s.add(new String[]{"menu", "20"});
        s.add(new String[]{"pageof:glow", "30"});
        s.add(new String[]{"search:sound", "30"});
        s.add(new String[]{"shot:weapons_perf_search_sound", "1"});
        s.add(new String[]{"search:", "5"});
        s.add(new String[]{"close", "10"});
        s.add(new String[]{"set:otherPlayers=false", "1"});
        s.add(new String[]{"report", "1"});
        return (String[][])s.toArray((T[])new String[0][]);
    }

    private static String[][] importPxScript() {
        String[][] good;
        String dir = System.getProperty("furiahsvisuals.selftest.importdir", ".");
        ArrayList<String[]> s = new ArrayList<String[]>();
        s.add(new String[]{"set:style=HD", "1"});
        for (String bad : new String[]{"Broken.vox", "Big.vox", "NoTex.bbmodel", "Jpeg.bbmodel", "Many.bbmodel", "Flat Sword.json"}) {
            s.add(new String[]{"importfile:" + dir + "/" + bad, "3"});
            s.add(new String[]{"importsay", "1"});
        }
        for (String[] g : good = new String[][]{{"Vox Sword.vox", "1_vox"}, {"Vox Parts.vox", "2_vox_parts"}, {"Cube Sword.bbmodel", "3_bbmodel"}, {"Cube Sword 5.bbmodel", "4_bbmodel5"}, {"Flat Sword.json|" + dir + "/flat_sword.png", "5_item_flat"}, {"Elem Sword.json|" + dir + "/parts16.png", "6_item_elements"}}) {
            s.add(new String[]{"importfile:" + dir + "/" + g[0], "4"});
            s.add(new String[]{"importsay", "1"});
            s.add(new String[]{"uselast:" + g[1], "1"});
            s.add(new String[]{"aim:0,10", "4"});
            s.add(new String[]{"shot:weapons_import_px_" + g[1], "1"});
        }
        s.add(new String[]{"view:2", "10"});
        s.add(new String[]{"shot:weapons_import_px_6b_item_elements_tp", "1"});
        s.add(new String[]{"view:0", "5"});
        s.add(new String[]{"set:pixel.autoPixelate=true", "1"});
        s.add(new String[]{"importfile:" + dir + "/../import_test/Test Blade.obj", "6"});
        s.add(new String[]{"importsay", "1"});
        s.add(new String[]{"uselast:7_obj_hd", "1"});
        s.add(new String[]{"shot:weapons_import_px_7_obj_hd", "1"});
        s.add(new String[]{"set:style=PIXELATED", "2"});
        s.add(new String[]{"uselast:8_obj_pixelated", "20"});
        s.add(new String[]{"shot:weapons_import_px_8_obj_pixelated", "1"});
        s.add(new String[]{"set:pixel.autoPixelate=false", "2"});
        s.add(new String[]{"uselast:9_obj_auto_off", "10"});
        s.add(new String[]{"shot:weapons_import_px_9_obj_auto_off", "1"});
        s.add(new String[]{"set:pixel.autoPixelate=true", "2"});
        s.add(new String[]{"touchlast", "1"});
        s.add(new String[]{"importreload", "40"});
        s.add(new String[]{"importsay", "1"});
        s.add(new String[]{"set:style=HD", "2"});
        s.add(new String[]{"menu", "20"});
        s.add(new String[]{"page", "40"});
        s.add(new String[]{"category:IMPORTED", "40"});
        s.add(new String[]{"shot:weapons_import_px_10_cards", "1"});
        s.add(new String[]{"category:ALL", "2"});
        s.add(new String[]{"select:import:cube sword 5", "10"});
        s.add(new String[]{"top", "2"});
        s.add(new String[]{"tab:MODEL", "30"});
        s.add(new String[]{"shot:weapons_import_px_11_model_tab", "1"});
        s.add(new String[]{"tab:FIRST_PERSON", "2"});
        s.add(new String[]{"reveal:gripSetup", "30"});
        s.add(new String[]{"shot:weapons_import_px_12_grip_setup", "1"});
        s.add(new String[]{"close", "10"});
        s.add(new String[]{"importgrip:import:flat sword:size=1.4,along=0.2", "4"});
        s.add(new String[]{"importsay", "1"});
        s.add(new String[]{"rule:import:flat sword", "1"});
        s.add(new String[]{"load:import:flat sword", "2"});
        s.add(new String[]{"pixload:import:flat sword", "20"});
        s.add(new String[]{"aim:0,10", "4"});
        s.add(new String[]{"shot:weapons_import_px_13_flat_regripped", "1"});
        s.add(new String[]{"rule:import:vox sword", "1"});
        s.add(new String[]{"pixload:import:vox sword", "20"});
        s.add(new String[]{"importreplace:import:vox sword|" + dir + "/Vox Axe.vox", "1"});
        s.add(new String[]{"importreload", "40"});
        s.add(new String[]{"importsay", "1"});
        s.add(new String[]{"pixload:import:vox sword", "20"});
        s.add(new String[]{"aim:0,10", "4"});
        s.add(new String[]{"shot:weapons_import_px_14_vox_edited", "1"});
        s.add(new String[]{"report", "1"});
        return (String[][])s.toArray((T[])new String[0][]);
    }

    private static String[][] importScript() {
        String dir = System.getProperty("furiahsvisuals.selftest.importdir", ".");
        return new String[][]{{"importfile:" + dir + "/Broken.obj", "3"}, {"importsay", "1"}, {"importfile:" + dir + "/Empty.obj", "3"}, {"importsay", "1"}, {"importfile:" + dir + "/Huge.obj", "3"}, {"importsay", "1"}, {"importfile:" + dir + "/BigTex.obj", "3"}, {"importsay", "1"}, {"importfile:" + dir + "/Test Blade.obj", "4"}, {"importsay", "1"}, {"rule:import:test blade", "1"}, {"load:import:test blade", "30"}, {"shot:weapons_import_1_auto", "1"}, {"importgrip:import:test blade:along=0.25,pitch=180,size=1.3,set=knife", "4"}, {"importsay", "1"}, {"load:import:test blade", "20"}, {"shot:weapons_import_2_gripped", "1"}, {"swing", "3"}, {"shot:weapons_import_3_swing", "10"}, {"view:2", "10"}, {"shot:weapons_import_4_tp", "1"}, {"view:0", "5"}, {"importgrip:import:test blade:hands=2,set=heavy,size=1.0,pitch=180", "4"}, {"importsay", "1"}, {"load:import:test blade", "20"}, {"shot:weapons_import_5_two_hands", "1"}, {"view:2", "10"}, {"shot:weapons_import_6_tp_two_hands", "1"}, {"view:0", "5"}, {"menu", "20"}, {"page", "40"}, {"select:import:test blade", "30"}, {"reveal:gripSetup", "30"}, {"shot:weapons_import_7_grip_setup", "1"}, {"reveal:import", "30"}, {"shot:weapons_import_8_import_buttons", "1"}, {"close", "10"}, {"report", "1"}};
    }

    private static String[][] holdScript(WeaponsModule w) {
        if (holdScript != null) {
            return holdScript;
        }
        ArrayList<String[]> s = new ArrayList<String[]>();
        String list = System.getProperty("furiahsvisuals.selftest.weapon", "tactical_bayonet");
        for (String id : list.split(",")) {
            String holds;
            id = id.trim();
            String p = "weapons_hold_" + id + "_";
            s.add(new String[]{"rule:" + id, "1"});
            s.add(new String[]{"load:" + id, "30"});
            String extra = System.getProperty("furiahsvisuals.selftest.actions");
            if (extra != null) {
                for (String a : extra.split(";")) {
                    if (a.trim().isEmpty()) continue;
                    s.add(new String[]{a.trim(), "1"});
                }
            }
            if (Boolean.getBoolean("furiahsvisuals.selftest.smoke")) {
                s.add(new String[]{"smoke", "6"});
                s.add(new String[]{"shot:" + p + "0_smoke", "1"});
            }
            if ((holds = System.getProperty("furiahsvisuals.selftest.holds")) != null) {
                if (Boolean.getBoolean("furiahsvisuals.selftest.arcs")) {
                    s.add(new String[]{"arcs:on", "1"});
                }
                int n = 0;
                for (String h : holds.split(";")) {
                    s.add(new String[]{"hold:" + h.trim(), "4"});
                    s.add(new String[]{"shot:" + p + "h" + ++n, "1"});
                }
                s.add(new String[]{"hold:none", "1"});
                continue;
            }
            s.add(new String[]{"shot:" + p + "1_idle", "1"});
            s.add(new String[]{"aim:0,-40", "8"});
            s.add(new String[]{"shot:" + p + "2_up", "1"});
            s.add(new String[]{"aim:0,55", "8"});
            s.add(new String[]{"shot:" + p + "3_down", "1"});
            s.add(new String[]{"aim:0,10", "4"});
            s.add(new String[]{"swing", "2"});
            s.add(new String[]{"shot:" + p + "4_swing", "10"});
            s.add(new String[]{"shot:" + p + "4b_after_swing", "2"});
            s.add(new String[]{"block", "4"});
            s.add(new String[]{"shot:" + p + "5_guard", "1"});
            s.add(new String[]{"unblock", "8"});
            String[] drawFrames = System.getProperty("furiahsvisuals.selftest.drawframes", "4").split(",");
            s.add(new String[]{"draw", drawFrames[0].trim()});
            for (int k = 0; k < drawFrames.length; ++k) {
                int gap = k + 1 < drawFrames.length ? Integer.parseInt(drawFrames[k + 1].trim()) - Integer.parseInt(drawFrames[k].trim()) : 25;
                s.add(new String[]{"shot:" + p + "6_draw" + (k == 0 ? "" : "_" + (char)(97 + k)), Integer.toString(gap)});
            }
            String[] frames = System.getProperty("furiahsvisuals.selftest.frames", "12,30").split(",");
            for (String inspect : w.inspectsForTest(id)) {
                s.add(new String[]{"aim:0,10", "2"});
                s.add(new String[]{"inspect:" + inspect, frames[0].trim()});
                for (int k = 0; k < frames.length; ++k) {
                    int gap = k + 1 < frames.length ? Integer.parseInt(frames[k + 1].trim()) - Integer.parseInt(frames[k].trim()) : 60;
                    s.add(new String[]{"shot:" + p + "7_inspect_" + inspect + "_" + (char)(97 + k), Integer.toString(gap)});
                }
            }
            s.add(new String[]{"view:1", "10"});
            s.add(new String[]{"shot:" + p + "8_tp_back", "1"});
            s.add(new String[]{"view:2", "10"});
            s.add(new String[]{"shot:" + p + "9_tp_front", "1"});
            s.add(new String[]{"swing", "1"});
            s.add(new String[]{"shot:" + p + "9b_tp_swing_a", "2"});
            s.add(new String[]{"shot:" + p + "9b_tp_swing_b", "8"});
            s.add(new String[]{"block", "4"});
            s.add(new String[]{"shot:" + p + "9c_tp_guard", "1"});
            s.add(new String[]{"unblock", "4"});
            s.add(new String[]{"view:0", "6"});
        }
        s.add(new String[]{"report", "1"});
        holdScript = (String[][])s.toArray((T[])new String[0][]);
        return holdScript;
    }

    private static String[][] bowScript() {
        if (bowScript != null) {
            return bowScript;
        }
        ArrayList<String[]> s = new ArrayList<String[]>();
        String id = System.getProperty("furiahsvisuals.selftest.weapon", "longbow").split(",")[0].trim();
        s.add(new String[]{"bowrule:" + id, "1"});
        s.add(new String[]{"load:" + id, "30"});
        for (String style : new String[]{"HD", "PIXELATED"}) {
            String p = "weapons_bow_" + id + "_" + (style.equals("HD") ? "hd" : "px") + "_";
            s.add(new String[]{"set:style=" + style, "2"});
            if (style.equals("PIXELATED")) {
                s.add(new String[]{"pixload:" + id, "16"});
            }
            s.add(new String[]{"aim:0,10", "4"});
            s.add(new String[]{"shot:" + p + "01_idle", "1"});
            s.add(new String[]{"bowreport:idle", "1"});
            s.add(new String[]{"usebow:on", "1"});
            s.add(new String[]{"shot:" + p + "02_nocking", "1"});
            s.add(new String[]{"bowreport:nocking", "5"});
            s.add(new String[]{"shot:" + p + "03_quarter", "1"});
            s.add(new String[]{"bowreport:quarter", "7"});
            s.add(new String[]{"shot:" + p + "04_half", "1"});
            s.add(new String[]{"bowreport:half", "10"});
            s.add(new String[]{"shot:" + p + "05_full", "1"});
            s.add(new String[]{"glow:on", "6"});
            s.add(new String[]{"shot:" + p + "05g_full_glow", "1"});
            s.add(new String[]{"glow:off", "1"});
            s.add(new String[]{"bowreport:full", "32"});
            s.add(new String[]{"shot:" + p + "06_tremble", "1"});
            s.add(new String[]{"bowreport:held", "1"});
            s.add(new String[]{"usebow:off", "1"});
            s.add(new String[]{"shot:" + p + "07_release", "1"});
            s.add(new String[]{"bowreport:released", "8"});
            s.add(new String[]{"shot:" + p + "08_after", "1"});
            s.add(new String[]{"bowreport:after", "10"});
            s.add(new String[]{"usebow:on", "1"});
            s.add(new String[]{"usebow:off", "1"});
            s.add(new String[]{"shot:" + p + "09_short_pull", "1"});
            s.add(new String[]{"bowreport:short pull", "10"});
            s.add(new String[]{"swing", "2"});
            s.add(new String[]{"shot:" + p + "10_bash", "10"});
            s.add(new String[]{"draw", "4"});
            s.add(new String[]{"shot:" + p + "10b_equip", "16"});
            s.add(new String[]{"aim:0,10", "2"});
            s.add(new String[]{"inspect:#0", "12"});
            s.add(new String[]{"shot:" + p + "12_own_a", "10"});
            s.add(new String[]{"shot:" + p + "12_own_b", "10"});
            s.add(new String[]{"shot:" + p + "12_own_c", "40"});
            s.add(new String[]{"aim:0,10", "2"});
            s.add(new String[]{"inspect:string_pluck", "15"});
            s.add(new String[]{"shot:" + p + "13_pluck_a", "3"});
            s.add(new String[]{"shot:" + p + "13_pluck_b", "40"});
            s.add(new String[]{"aim:0,10", "2"});
            s.add(new String[]{"inspect:bow_spin", "12"});
            s.add(new String[]{"shot:" + p + "14_spin_a", "5"});
            s.add(new String[]{"shot:" + p + "14_spin_b", "30"});
            s.add(new String[]{"aim:0,10", "2"});
            s.add(new String[]{"inspect:look_over", "24"});
            s.add(new String[]{"shot:" + p + "15_look_over_a", "30"});
            s.add(new String[]{"shot:" + p + "15_look_over_b", "40"});
            s.add(new String[]{"view:2", "10"});
            s.add(new String[]{"shot:" + p + "16_tp_front", "1"});
            s.add(new String[]{"usebow:on", "6"});
            s.add(new String[]{"shot:" + p + "16b_tp_front_drawing", "1"});
            s.add(new String[]{"nop", "20"});
            s.add(new String[]{"shot:" + p + "16c_tp_front_full", "1"});
            s.add(new String[]{"usebow:off", "8"});
            s.add(new String[]{"view:1", "10"});
            s.add(new String[]{"shot:" + p + "17_tp_back", "1"});
            s.add(new String[]{"usebow:on", "25"});
            s.add(new String[]{"shot:" + p + "17b_tp_back_full", "1"});
            s.add(new String[]{"usebow:off", "8"});
            s.add(new String[]{"view:0", "6"});
        }
        s.add(new String[]{"set:style=HD", "2"});
        s.add(new String[]{"set:otherPlayers=true", "1"});
        s.add(new String[]{"aim:0,8", "2"});
        s.add(new String[]{"dummybow:225", "20"});
        s.add(new String[]{"shot:weapons_bow_" + id + "_18_other", "1"});
        s.add(new String[]{"dummyuse:on", "7"});
        s.add(new String[]{"dummyreport:drawing", "1"});
        s.add(new String[]{"shot:weapons_bow_" + id + "_18b_other_drawing", "1"});
        s.add(new String[]{"nop", "20"});
        s.add(new String[]{"dummyreport:full", "1"});
        s.add(new String[]{"shot:weapons_bow_" + id + "_18c_other_full", "1"});
        s.add(new String[]{"dummyuse:off", "6"});
        s.add(new String[]{"dummyreport:let go", "1"});
        s.add(new String[]{"dummybow:270", "10"});
        s.add(new String[]{"dummyuse:on", "25"});
        s.add(new String[]{"shot:weapons_bow_" + id + "_18d_other_side_full", "1"});
        s.add(new String[]{"dummyuse:off", "4"});
        s.add(new String[]{"undummy", "4"});
        s.add(new String[]{"set:" + id + ".leftHanded=true", "4"});
        s.add(new String[]{"shot:weapons_bow_" + id + "_11_left_handed", "1"});
        s.add(new String[]{"usebow:on", "25"});
        s.add(new String[]{"shot:weapons_bow_" + id + "_12_left_handed_full", "1"});
        s.add(new String[]{"usebow:off", "10"});
        s.add(new String[]{"set:" + id + ".leftHanded=false", "2"});
        s.add(new String[]{"set:style=HD", "2"});
        s.add(new String[]{"report", "1"});
        bowScript = (String[][])s.toArray((T[])new String[0][]);
        return bowScript;
    }

    private static String[][] pixelScript(WeaponsModule w) {
        if (pixelScript != null) {
            return pixelScript;
        }
        ArrayList<String[]> s = new ArrayList<String[]>();
        s.add(new String[]{"pixcheck", "1"});
        String list = System.getProperty("furiahsvisuals.selftest.weapon", "tactical_bayonet,katana,scythe");
        for (String id : list.split(",")) {
            String first;
            id = id.trim();
            String p = "weapons_px_" + id + "_";
            s.add(new String[]{"rule:" + id, "1"});
            s.add(new String[]{"load:" + id, "10"});
            s.add(new String[]{"set:style=HD", "8"});
            s.add(new String[]{"shot:" + p + "01_hd", "1"});
            s.add(new String[]{"set:style=PIXELATED", "1"});
            s.add(new String[]{"pixload:" + id, "16"});
            s.add(new String[]{"shot:" + p + "02_px", "1"});
            s.add(new String[]{"pixstats:" + id, "1"});
            s.add(new String[]{"aim:0,-40", "8"});
            s.add(new String[]{"shot:" + p + "03_px_up", "1"});
            s.add(new String[]{"aim:0,55", "8"});
            s.add(new String[]{"shot:" + p + "04_px_down", "1"});
            s.add(new String[]{"aim:0,10", "4"});
            s.add(new String[]{"swing", "2"});
            s.add(new String[]{"shot:" + p + "05_px_swing", "12"});
            s.add(new String[]{"set:" + id + ".trail=STRONG", "2"});
            s.add(new String[]{"swing", "3"});
            s.add(new String[]{"shot:" + p + "05_px_trail_pixel_fx", "14"});
            s.add(new String[]{"set:pixel.effects=false", "2"});
            s.add(new String[]{"swing", "3"});
            s.add(new String[]{"shot:" + p + "05_px_trail_smooth", "14"});
            s.add(new String[]{"reset:pixel.effects", "1"});
            s.add(new String[]{"reset:" + id + ".trail", "1"});
            s.add(new String[]{"inspect:edge_check", "16"});
            s.add(new String[]{"shot:" + p + "06_px_edge_check_a", "8"});
            s.add(new String[]{"shot:" + p + "06_px_edge_check_b", "40"});
            List<String> own = w.inspectsForTest(id);
            String string = own.isEmpty() ? null : (first = own.contains("flex") ? "flex" : own.get(0));
            if (first != null) {
                s.add(new String[]{"inspect:" + first, "10"});
                s.add(new String[]{"shot:" + p + "06_px_inspect_a", "12"});
                s.add(new String[]{"shot:" + p + "06_px_inspect_b", "12"});
                s.add(new String[]{"shot:" + p + "06_px_inspect_c", "40"});
            }
            for (String inspect : own) {
                if (inspect.equals(first)) continue;
                s.add(new String[]{"aim:0,10", "2"});
                s.add(new String[]{"inspect:" + inspect, "12"});
                s.add(new String[]{"shot:" + p + "06_px_inspect_" + inspect + "_a", "18"});
                s.add(new String[]{"shot:" + p + "06_px_inspect_" + inspect + "_b", "50"});
            }
            s.add(new String[]{"aim:0,10", "2"});
            s.add(new String[]{"draw", "4"});
            s.add(new String[]{"shot:" + p + "06_px_draw_a", "5"});
            s.add(new String[]{"shot:" + p + "06_px_draw_b", "30"});
            s.add(new String[]{"view:1", "10"});
            s.add(new String[]{"shot:" + p + "07_px_tp_back", "1"});
            s.add(new String[]{"view:2", "10"});
            s.add(new String[]{"shot:" + p + "08_px_tp_front", "1"});
            s.add(new String[]{"set:style=HD", "8"});
            s.add(new String[]{"shot:" + p + "08_hd_tp_front", "1"});
            s.add(new String[]{"set:style=PIXELATED", "4"});
            s.add(new String[]{"view:0", "6"});
            s.add(new String[]{"time:18000", "20"});
            s.add(new String[]{"shot:" + p + "09_px_night", "1"});
            s.add(new String[]{"time:6000", "24"});
            for (String f : w.finishesForTest(id)) {
                s.add(new String[]{"set:" + id + ".finish=" + f, "4"});
                s.add(new String[]{"shot:" + p + "10_finish_" + f.toLowerCase(Locale.ROOT), "1"});
            }
            s.add(new String[]{"reset:" + id + ".finish", "2"});
            for (String h : new String[]{"LEATHER", "WOOD", "RUBBER", "CORD", "METAL"}) {
                s.add(new String[]{"set:" + id + ".handleMaterial=" + h, "4"});
                s.add(new String[]{"shot:" + p + "11_handle_" + h.toLowerCase(Locale.ROOT), "1"});
            }
            s.add(new String[]{"reset:" + id + ".handleMaterial", "2"});
            s.add(new String[]{"set:" + id + ".wear=100", "4"});
            s.add(new String[]{"shot:" + p + "12_wear_100", "1"});
            s.add(new String[]{"reset:" + id + ".wear", "2"});
            s.add(new String[]{"enchanted:on", "4"});
            s.add(new String[]{"set:enchant=SHEEN", "10"});
            s.add(new String[]{"shot:" + p + "13_sheen_a", "6"});
            s.add(new String[]{"shot:" + p + "13_sheen_b", "1"});
            s.add(new String[]{"set:enchant=VANILLA", "10"});
            s.add(new String[]{"shot:" + p + "14_vanilla_glint", "1"});
            s.add(new String[]{"reset:enchant", "1"});
            s.add(new String[]{"enchanted:off", "4"});
            s.add(new String[]{"set:pixel.shading=FLAT", "4"});
            s.add(new String[]{"shot:" + p + "15_flat", "1"});
            s.add(new String[]{"reset:pixel.shading", "2"});
            s.add(new String[]{"simple:on", "6"});
            s.add(new String[]{"shot:" + p + "16_no_shader", "1"});
            s.add(new String[]{"view:2", "10"});
            s.add(new String[]{"shot:" + p + "16_no_shader_tp", "1"});
            s.add(new String[]{"view:0", "4"});
            s.add(new String[]{"simple:off", "4"});
            for (int g = 1; g <= 4; ++g) {
                s.add(new String[]{"guiscale:" + g, "4"});
                s.add(new String[]{"shot:" + p + "17_icon_gui" + g, "1"});
            }
            s.add(new String[]{"guiscale:0", "2"});
            s.add(new String[]{"timing:on", "80"});
            s.add(new String[]{"timing:off", "1"});
            s.add(new String[]{"set:style=HD", "8"});
            s.add(new String[]{"timing:on", "80"});
            s.add(new String[]{"timing:off", "1"});
            s.add(new String[]{"set:style=PIXELATED", "4"});
        }
        s.add(new String[]{"aim:0,10", "10"});
        s.add(new String[]{"stylekey", "2"});
        s.add(new String[]{"shot:weapons_px_switch_mosaic", "6"});
        s.add(new String[]{"shot:weapons_px_switch_after", "1"});
        s.add(new String[]{"set:style=HD", "2"});
        s.add(new String[]{"report", "1"});
        pixelScript = (String[][])s.toArray((T[])new String[0][]);
        return pixelScript;
    }

    private WeaponsSelfTest() {
    }

    private static WeaponsModule weapons() {
        return (WeaponsModule)FuriahsVisuals.instance.getModules().get("weapons");
    }

    static int step(Minecraft mc) {
        String[][] script;
        WeaponsModule w = WeaponsSelfTest.weapons();
        if (step == 0) {
            SelfTest.calm(mc);
            mc.field_71474_y.field_74319_N = false;
            w.setEnabled(true);
            w.resetForTest();
            SelfTest.command(mc, BOW ? "/replaceitem entity @p slot.hotbar.0 minecraft:bow" : "/replaceitem entity @p slot.hotbar.0 minecraft:diamond_sword");
            if (BOW) {
                SelfTest.command(mc, "/replaceitem entity @p slot.inventory.0 minecraft:arrow 64");
            }
            mc.field_71439_g.field_71071_by.field_70461_c = 0;
            SelfTest.aim(mc, 0.0f, 10.0f);
            if (HOLD) {
                ModSounds.recordForTest(true);
                SelfTest.report("weapons: effect sounds: " + AssetSounds.checkForTest());
            }
            step = 1;
            return 40;
        }
        if (drawBack) {
            mc.field_71439_g.field_71071_by.field_70461_c = 0;
            drawBack = false;
            return 3;
        }
        int i = step - 1;
        if (PERF && perf == null) {
            perf = WeaponsSelfTest.perfScript();
        }
        if (IMPORT_PX && importPx == null) {
            importPx = WeaponsSelfTest.importPxScript();
        }
        String[][] stringArray = GUI ? GUI_SCRIPT : (HOLD ? WeaponsSelfTest.holdScript(w) : (IMPORT ? WeaponsSelfTest.importScript() : (IMPORT_PX ? importPx : (WORLD ? WORLD_SCRIPT : (PERF ? perf : (PIXEL ? WeaponsSelfTest.pixelScript(w) : (BOW ? WeaponsSelfTest.bowScript() : (script = INTEGRATION ? INTEGRATION_SCRIPT : SCRIPT))))))));
        if (i >= script.length) {
            w.blockForTest(false);
            return -1;
        }
        String action = script[i][0];
        int wait = Integer.parseInt(script[i][1]);
        if (!WeaponsSelfTest.inChunkList(mc)) {
            if (lastListed) {
                SelfTest.report("weapons: your player was missing from its chunk's entities (a chunk sent twice at the start); put back");
                lastListed = false;
            }
            mc.field_71439_g.field_70175_ag = false;
        }
        if (WeaponsSelfTest.gui(mc, w, action)) {
            ++step;
            return wait;
        }
        if (action.startsWith("load:")) {
            String id = action.substring(5);
            if (!w.readyForTest(id)) {
                if (++waited > 400) {
                    throw new IllegalStateException(id + " did not load in 20 s");
                }
                return 1;
            }
            SelfTest.report("weapons: " + id + " loaded after " + waited + " ticks; " + w.memoryForTest());
            waited = 0;
        } else if (action.startsWith("pixload:")) {
            String id = action.substring(8);
            if (!w.pixelReadyForTest(id)) {
                if (++waited > 400) {
                    throw new IllegalStateException(id + "'s Pixelated variant did not load in 20 s");
                }
                return 1;
            }
            SelfTest.report("weapons: " + id + " Pixelated loaded after " + waited + " ticks");
            waited = 0;
        } else if (action.startsWith("pixstats:")) {
            SelfTest.report("weapons pixel: " + w.pixelStatsForTest(action.substring(9)));
        } else if (action.equals("pixcheck")) {
            for (String line : w.weaponCheckForTest()) {
                SelfTest.report("weapons check: " + line.replaceAll("\u00a7.", ""));
            }
        } else if (action.startsWith("reset:")) {
            w.resetSettingForTest(action.substring(6));
        } else if (action.startsWith("enchanted:")) {
            SelfTest.command(mc, action.endsWith("on") ? "/replaceitem entity @p slot.hotbar.0 minecraft:diamond_sword 1 0 {ench:[{id:16,lvl:1}]}" : "/replaceitem entity @p slot.hotbar.0 minecraft:diamond_sword");
        } else if (action.startsWith("guiscale:")) {
            mc.field_71474_y.field_74335_Z = Integer.parseInt(action.substring(9));
        } else if (action.equals("stylekey")) {
            w.toggleStyle();
        } else if (action.startsWith("shot:")) {
            SelfTest.screenshot(mc, action.substring(5));
            if (HOLD) {
                List<String> heard = ModSounds.playedForTest();
                int fx = w.fxCountForTest();
                if (!heard.isEmpty() || fx > 0) {
                    SelfTest.report("weapons: " + action.substring(5) + ": sounds " + heard + " (" + w.chainsawPlayingForTest() + " playing now), " + fx + " particles " + (action.contains("swing") || action.contains("_tap_") ? w.fxForTest() : ""));
                }
            }
        } else if (action.startsWith("inspect:")) {
            if (!w.inspectForTest(action.substring(8))) {
                SelfTest.report("weapons: could not start " + action);
            }
        } else if (action.equals("swing")) {
            w.swingForTest();
        } else if (action.equals("smoke")) {
            w.smokeForTest();
        } else if (action.startsWith("arcs:")) {
            w.arcsForTest(action.endsWith("on"));
        } else if (action.equals("spawnitem") || action.equals("spawnframe")) {
            ItemStack held = mc.field_71439_g.func_70694_bm();
            if (held != null) {
                double yaw = Math.toRadians(mc.field_71439_g.field_70177_z);
                double dx = -Math.sin(yaw);
                double dz = Math.cos(yaw);
                if (action.equals("spawnitem")) {
                    EntityItem item = new EntityItem((World)mc.field_71441_e, mc.field_71439_g.field_70165_t + dx * 2.0, mc.field_71439_g.field_70163_u + 0.2, mc.field_71439_g.field_70161_v + dz * 2.0, held.func_77946_l());
                    item.func_174871_r();
                    item.field_70179_y = 0.0;
                    item.field_70181_x = 0.0;
                    item.field_70159_w = 0.0;
                    mc.field_71441_e.func_72838_d((Entity)item);
                } else {
                    BlockPos pos = new BlockPos(mc.field_71439_g.field_70165_t + dx * 2.6, mc.field_71439_g.field_70163_u + (double)mc.field_71439_g.func_70047_e() - 0.5, mc.field_71439_g.field_70161_v + dz * 2.6);
                    EnumFacing facing = EnumFacing.func_176731_b((int)(MathHelper.func_76128_c((double)((double)mc.field_71439_g.field_70177_z * 4.0 / 360.0 + 0.5)) & 3)).func_176734_d();
                    EntityItemFrame frame = new EntityItemFrame((World)mc.field_71441_e, pos, facing);
                    frame.func_82334_a(held.func_77946_l());
                    frame.func_145769_d(-424242);
                    mc.field_71441_e.func_73027_a(frame.func_145782_y(), (Entity)frame);
                }
            }
        } else if (action.startsWith("importfile:")) {
            w.importFileForTest(action.substring(11));
        } else if (action.equals("importsay")) {
            SelfTest.report("weapons import: " + w.importMessageForTest());
        } else if (action.startsWith("uselast:")) {
            String id = w.lastImportForTest();
            if (id == null) {
                SelfTest.report("weapons import: nothing was imported");
            } else {
                boolean pixel;
                w.ruleWeaponForTest(id);
                String tag = w.importStylesForTest(id);
                boolean bl = pixel = tag.endsWith("Pixel only") || tag.endsWith(": PX");
                if (!w.readyForTest(id) || pixel && !w.pixelReadyForTest(id)) {
                    if (++waited > 400) {
                        throw new IllegalStateException(id + " did not load in 20 s");
                    }
                    return 1;
                }
                SelfTest.report("weapons import " + action.substring(8) + ": " + w.importStylesForTest(id) + " (" + id + "); " + w.importPartsForTest(id));
                waited = 0;
            }
        } else if (action.startsWith("integ:")) {
            String what = action.substring(6);
            if (what.equals("begin")) {
                WeaponsIntegration.begin();
            } else if (what.equals("search")) {
                WeaponsIntegration.search(mc);
            } else if (what.equals("global")) {
                WeaponsIntegration.globalSearch(mc);
            } else if (what.equals("presets")) {
                WeaponsIntegration.presets();
            } else if (what.equals("oldpreset")) {
                WeaponsIntegration.oldPreset();
            } else {
                WeaponsIntegration.restore();
            }
        } else if (action.startsWith("calm:")) {
            FuriahsVisuals.instance.getReduceFlashing().set(action.endsWith("on"));
        } else if (action.equals("hit")) {
            w.hitForTest();
        } else if (action.startsWith("flaremax:")) {
            int cut = action.lastIndexOf(58);
            flareMax = Math.max(flareMax, w.flareForTest());
            if (++flareTicks < Integer.parseInt(action.substring(cut + 1))) {
                return 1;
            }
            SelfTest.report(String.format(Locale.ROOT, "weapons integration: flare, %s: peak %.2f", action.substring(9, cut), Float.valueOf(flareMax)));
            flareMax = 0.0f;
            flareTicks = 0;
        } else if (action.startsWith("give:")) {
            SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.0 minecraft:" + (action.endsWith("bow") ? "bow" : "diamond_sword"));
            if (action.endsWith("bow")) {
                SelfTest.command(mc, "/replaceitem entity @p slot.inventory.0 minecraft:arrow 64");
            }
        } else if (action.equals("touchlast")) {
            SelfTest.report("weapons import: " + w.touchImportForTest(w.lastImportForTest()));
        } else if (action.startsWith("importreplace:")) {
            String[] p = action.substring(14).split("\\|", 2);
            SelfTest.report("weapons import: " + w.replaceImportForTest(p[0], p[1]));
        } else if (action.equals("importreload")) {
            w.importReloadForTest();
        } else if (action.startsWith("importgrip:")) {
            String rest = action.substring(11);
            int cut = rest.lastIndexOf(58);
            w.importGripForTest(rest.substring(0, cut), rest.substring(cut + 1));
        } else if (action.startsWith("simple:")) {
            w.simpleForTest(action.endsWith("on"));
        } else if (action.startsWith("timing:")) {
            if (action.equals("timing:on")) {
                w.timingForTest(true);
            } else {
                String what = action.startsWith("timing:off:") ? " (" + action.substring(11) + ")" : "";
                SelfTest.report("weapons timing" + what + ": " + w.timingReportForTest());
                w.timingForTest(false);
            }
        } else if (action.startsWith("pageof:")) {
            SelfTest.screen(mc).selectModuleForTest(action.substring(7));
        } else if (action.startsWith("shimmer:")) {
            w.shimmerForTest(Float.parseFloat(action.substring(8)));
        } else if (action.equals("block")) {
            w.blockForTest(true);
        } else if (action.equals("unblock")) {
            w.blockForTest(false);
        } else if (action.equals("draw")) {
            mc.field_71439_g.field_71071_by.field_70461_c = 1;
            drawBack = true;
        } else if (action.startsWith("set:")) {
            String[] kv = action.substring(4).split("=", 2);
            w.setForTest(kv[0], kv[1]);
        } else if (action.startsWith("rule:")) {
            w.ruleWeaponForTest(action.substring(5));
        } else if (action.startsWith("bowrule:")) {
            w.bowRuleForTest(action.substring(8));
        } else if (action.startsWith("usebow:")) {
            int code = mc.field_71474_y.field_74313_G.func_151463_i();
            boolean on = action.endsWith("on");
            KeyBinding.func_74510_a((int)code, (boolean)on);
            if (on) {
                KeyBinding.func_74507_a((int)code);
            }
        } else if (action.startsWith("glow:")) {
            FuriahsVisuals.instance.getModules().get("glow").setEnabled(action.endsWith("on"));
        } else if (action.startsWith("bowreport:")) {
            int arrows = 0;
            for (Object e : mc.field_71441_e.field_72996_f) {
                if (!(e instanceof EntityArrow)) continue;
                ++arrows;
            }
            SelfTest.report("weapons bow " + action.substring(10) + ": " + w.bowForTest() + "; arrows in the world " + arrows);
        } else if (action.startsWith("hold:")) {
            if (action.equals("hold:none")) {
                w.holdForTest(null, null, null, null, null);
            } else {
                float[] fArray;
                String[] v = action.substring(5).split(",");
                float[] f = new float[v.length];
                for (int k = 0; k < v.length; ++k) {
                    f[k] = Float.parseFloat(v[k].trim());
                }
                float[] fArray2 = new float[]{f[0], f[1], f[2]};
                float[] fArray3 = new float[]{f[3], f[4], f[5]};
                float[] fArray4 = new float[]{f[6], f[7], f[8]};
                float[] fArray5 = new float[]{f[9]};
                if (f.length >= 13) {
                    float[] fArray6 = new float[3];
                    fArray6[0] = f[10];
                    fArray6[1] = f[11];
                    fArray = fArray6;
                    fArray6[2] = f[12];
                } else {
                    fArray = null;
                }
                w.holdForTest(fArray2, fArray3, fArray4, null, fArray5, fArray);
            }
        } else if (action.startsWith("aim:")) {
            String[] a = action.substring(4).split(",");
            SelfTest.aim(mc, Float.parseFloat(a[0]), Float.parseFloat(a[1]));
        } else if (action.startsWith("time:")) {
            SelfTest.command(mc, "/time set " + action.substring(5));
        } else if (action.equals("icons")) {
            w.saveIconsForTest(new File(mc.field_71412_D, "screenshots/furiah-selftest/weapons_icon_atlas.png"));
        } else if (action.startsWith("view:")) {
            mc.field_71474_y.field_74320_O = Integer.parseInt(action.substring(5));
        } else if (action.equals("dummy")) {
            EntityPlayerSP p = mc.field_71439_g;
            dummy = new EntityOtherPlayerMP((World)mc.field_71441_e, new GameProfile(UUID.randomUUID(), "Duelist"));
            dummy.func_70080_a(p.field_70165_t + 0.9, p.field_70163_u, p.field_70161_v + 2.6, 160.0f, 0.0f);
            WeaponsSelfTest.dummy.field_70759_as = 160.0f;
            WeaponsSelfTest.dummy.field_70761_aq = 160.0f;
            WeaponsSelfTest.dummy.field_70760_ar = 160.0f;
            dummy.func_70062_b(0, new ItemStack(Items.field_151048_u));
            mc.field_71441_e.func_73027_a(-4343, (Entity)dummy);
        } else if (action.startsWith("dummybow:")) {
            float yaw = Float.parseFloat(action.substring(9));
            EntityPlayerSP p = mc.field_71439_g;
            if (dummy == null) {
                dummy = new EntityOtherPlayerMP((World)mc.field_71441_e, new GameProfile(UUID.randomUUID(), "Archer"));
                dummy.func_70062_b(0, new ItemStack((Item)Items.field_151031_f));
                mc.field_71441_e.func_73027_a(-4343, (Entity)dummy);
            }
            dummy.func_70080_a(p.field_70165_t - 0.5, p.field_70163_u, p.field_70161_v + 2.8, yaw, 0.0f);
            WeaponsSelfTest.dummy.field_70759_as = yaw;
            WeaponsSelfTest.dummy.field_70758_at = yaw;
            WeaponsSelfTest.dummy.field_70761_aq = yaw;
            WeaponsSelfTest.dummy.field_70760_ar = yaw;
        } else if (action.startsWith("dummyuse:")) {
            if (dummy != null) {
                dummy.func_70019_c(action.endsWith("on"));
            }
        } else if (action.startsWith("dummyreport:")) {
            SelfTest.report("weapons bow other player " + action.substring(12) + ": " + (dummy == null ? "no dummy" : w.otherBowForTest((EntityPlayer)dummy)));
        } else if (action.equals("undummy")) {
            if (dummy != null) {
                mc.field_71441_e.func_73028_b(dummy.func_145782_y());
                dummy = null;
            }
        } else if (action.equals("report")) {
            SelfTest.report("weapons: the sword is " + w.heldWeaponForTest() + "; " + w.memoryForTest() + "; " + w.clipsForTest());
            if (!hooksReported) {
                hooksReported = true;
                SelfTest.report("weapons hooks: " + WeaponHooks.hookCheckForTest());
            }
        }
        ++step;
        return wait;
    }

    private static boolean inChunkList(Minecraft mc) {
        Chunk chunk = mc.field_71441_e.func_175726_f(new BlockPos((Entity)mc.field_71439_g));
        int section = MathHelper.func_76125_a((int)MathHelper.func_76128_c((double)(mc.field_71439_g.field_70163_u / 16.0)), (int)0, (int)15);
        for (Object e : chunk.func_177429_s()[section]) {
            if (e != mc.field_71439_g) continue;
            return true;
        }
        return false;
    }

    private static boolean gui(Minecraft mc, WeaponsModule w, String action) {
        if (action.equals("menu")) {
            mc.func_147108_a((GuiScreen)new FuriahScreen(null));
        } else if (action.equals("page")) {
            SelfTest.screen(mc).selectModuleForTest("weapons");
        } else if (action.equals("close")) {
            mc.func_147108_a(null);
        } else if (action.equals("back")) {
            SelfTest.screen(mc).backForTest();
        } else if (action.equals("unfold")) {
            SelfTest.screen(mc).previewsOpenForTest(true);
        } else if (action.equals("top")) {
            SelfTest.screen(mc).scrollToTopForTest();
        } else if (action.startsWith("scroll:")) {
            SelfTest.screen(mc).scrollForTest(Float.parseFloat(action.substring(7)));
        } else if (action.startsWith("reveal:")) {
            if (!SelfTest.screen(mc).revealSettingForTest(action.substring(7))) {
                SelfTest.report("weapons gui: could not reveal " + action.substring(7));
            }
        } else if (action.startsWith("select:")) {
            w.selectForTest(action.substring(7));
        } else if (action.startsWith("selectrule:")) {
            w.selectRuleForTest(Integer.parseInt(action.substring(11)));
        } else if (action.startsWith("pblock:")) {
            w.previewBlockForTest(Boolean.parseBoolean(action.substring(7)));
        } else if (action.startsWith("equip:")) {
            if (!w.equipForTest(action.substring(6))) {
                SelfTest.report("weapons gui: equip " + action.substring(6) + " refused (bows only replace bows)");
            }
        } else if (action.startsWith("tab:")) {
            w.previewForTest(action.substring(4), null, 0.0f);
        } else if (action.startsWith("stance:")) {
            w.previewForTest(null, action.substring(7), 0.0f);
        } else if (action.startsWith("zoom:")) {
            w.previewForTest(null, null, Float.parseFloat(action.substring(5)));
        } else if (action.startsWith("pinspect:")) {
            SelfTest.report("weapons gui: preview inspect " + action.substring(9) + " started: " + w.previewInspectForTest(action.substring(9)));
        } else if (action.startsWith("editor:")) {
            w.editorForTest(Boolean.parseBoolean(action.substring(7)));
        } else if (action.startsWith("category:")) {
            w.categoryForTest(action.substring(9));
        } else if (action.startsWith("ruleeditor:")) {
            w.ruleEditorForTest(action.substring(11));
        } else if (action.startsWith("search:")) {
            SelfTest.screen(mc).searchForTest(action.substring(7));
        } else if (action.startsWith("tagHover:")) {
            w.tagHoverForTest(action.substring(9));
        } else if (action.startsWith("compare:")) {
            w.compareForTest(Boolean.parseBoolean(action.substring(8)), -1.0f);
        } else if (action.startsWith("split:")) {
            w.compareForTest(true, Float.parseFloat(action.substring(6)));
        } else {
            return false;
        }
        return true;
    }

    static {
        SCRIPT = new String[][]{{"shot:weapons_01_default_vanilla", "1"}, {"report", "1"}, {"inspect:flip_present", "8"}, {"shot:weapons_vanilla_flip_a", "10"}, {"shot:weapons_vanilla_flip_b", "40"}, {"inspect:look_over", "20"}, {"shot:weapons_vanilla_look_over", "60"}, {"set:dualWield=true", "10"}, {"shot:weapons_vanilla_dual", "1"}, {"set:dualWield=false", "2"}, {"set:vanilla.placement=MINIMAL", "6"}, {"shot:weapons_vanilla_minimal", "1"}, {"set:vanilla.placement=DEFAULT", "2"}, {"set:vanilla.weaponMotion=true", "4"}, {"shot:weapons_vanilla_motion", "1"}, {"set:vanilla.weaponMotion=false", "2"}, {"rule:tactical_bayonet", "1"}, {"load:tactical_bayonet", "10"}, {"shot:weapons_02_bayonet", "1"}, {"report", "1"}, {"icons", "1"}, {"aim:0,-35", "8"}, {"shot:weapons_03_bayonet_look_up", "1"}, {"aim:0,60", "8"}, {"shot:weapons_04_bayonet_look_down", "1"}, {"aim:0,10", "1"}, {"time:18000", "20"}, {"shot:weapons_05_bayonet_night", "1"}, {"time:6000", "10"}, {"set:antiAliasing=OFF", "8"}, {"shot:weapons_06_bayonet_aa_off", "1"}, {"set:antiAliasing=X4", "8"}, {"shot:weapons_07_bayonet_aa_4x", "1"}, {"set:antiAliasing=X2", "2"}, {"set:emptyHand=ALWAYS", "8"}, {"shot:weapons_08_empty_left_hand", "1"}, {"set:emptyHand=SPRINT_INSPECT", "2"}, {"report", "10"}, {"inspect:look_over", "14"}, {"shot:weapons_anim_look_over_a", "18"}, {"shot:weapons_anim_look_over_b", "16"}, {"shot:weapons_anim_look_over_c", "30"}, {"shot:weapons_anim_idle_after_inspect", "2"}, {"inspect:flip_present", "8"}, {"shot:weapons_anim_flip_present_a", "5"}, {"shot:weapons_anim_flip_present_b", "14"}, {"shot:weapons_anim_flip_present_c", "30"}, {"inspect:toss_catch", "13"}, {"shot:weapons_anim_toss_catch_a", "30"}, {"inspect:grip_change", "18"}, {"shot:weapons_anim_grip_change", "30"}, {"inspect:twirl", "9"}, {"shot:weapons_anim_twirl", "30"}, {"inspect:edge_check", "22"}, {"shot:weapons_anim_edge_check", "40"}, {"swing", "2"}, {"shot:weapons_anim_swing_a", "10"}, {"swing", "2"}, {"shot:weapons_anim_swing_b", "10"}, {"block", "3"}, {"shot:weapons_anim_guard", "1"}, {"swing", "2"}, {"shot:weapons_anim_guard_swing", "1"}, {"unblock", "10"}, {"draw", "3"}, {"shot:weapons_anim_draw", "20"}, {"shot:weapons_anim_after_draw", "1"}, {"view:1", "10"}, {"shot:weapons_tp_back", "1"}, {"view:2", "10"}, {"shot:weapons_tp_front", "1"}, {"block", "4"}, {"shot:weapons_tp_front_block", "1"}, {"unblock", "4"}, {"swing", "2"}, {"shot:weapons_tp_front_swing", "10"}, {"inspect:look_over", "20"}, {"shot:weapons_tp_front_inspect", "60"}, {"view:0", "4"}, {"set:otherPlayers=true", "1"}, {"dummy", "20"}, {"shot:weapons_tp_other_player", "1"}, {"set:dualWield=true", "10"}, {"shot:weapons_tp_other_dual", "1"}, {"view:0", "6"}, {"shot:weapons_dual_bayonet", "1"}, {"swing", "2"}, {"shot:weapons_dual_swing_1", "10"}, {"swing", "2"}, {"shot:weapons_dual_swing_2", "10"}, {"block", "4"}, {"shot:weapons_dual_guard", "1"}, {"unblock", "8"}, {"inspect:twirl", "9"}, {"shot:weapons_dual_inspect", "30"}, {"set:tactical_bayonet.leftWeapon=vanilla", "8"}, {"shot:weapons_dual_mixed_vanilla", "1"}, {"set:tactical_bayonet.leftWeapon=same", "2"}, {"set:dualWield=false", "2"}, {"undummy", "2"}, {"set:otherPlayers=false", "2"}};
        GUI_SCRIPT = new String[][]{{"menu", "20"}, {"page", "40"}, {"unfold", "20"}, {"shot:weapons_gui_01_top", "1"}, {"set:style=PIXELATED", "30"}, {"shot:weapons_gui_01b_top_pixelated", "1"}, {"set:style=HD", "10"}, {"tagHover:tactical_bayonet", "25"}, {"shot:weapons_gui_01c_tag_hover", "1"}, {"tagHover:", "5"}, {"select:tactical_bayonet", "30"}, {"shot:weapons_gui_02_selected_bayonet", "1"}, {"reveal:preview", "30"}, {"shot:weapons_gui_03_preview_fp", "1"}, {"pinspect:flip_present", "12"}, {"shot:weapons_gui_04_preview_fp_inspect", "40"}, {"tab:THIRD_PERSON", "20"}, {"shot:weapons_gui_05_preview_tp", "1"}, {"stance:BLOCK", "10"}, {"shot:weapons_gui_06_preview_tp_block", "1"}, {"stance:WALK", "12"}, {"shot:weapons_gui_07_preview_tp_walk", "1"}, {"stance:IDLE", "1"}, {"tab:MODEL", "20"}, {"shot:weapons_gui_08_preview_model", "1"}, {"zoom:3", "10"}, {"shot:weapons_gui_09_preview_model_zoom", "1"}, {"zoom:1", "1"}, {"compare:true", "30"}, {"shot:weapons_gui_09b_compare_model", "1"}, {"tab:THIRD_PERSON", "25"}, {"shot:weapons_gui_09c_compare_tp", "1"}, {"tab:FIRST_PERSON", "25"}, {"shot:weapons_gui_09d_compare_fp", "1"}, {"split:0.8", "5"}, {"shot:weapons_gui_09e_compare_line_moved", "1"}, {"split:0.66", "1"}, {"select:photon_edge", "50"}, {"shot:weapons_gui_09f_compare_photon_edge", "1"}, {"split:0.2", "5"}, {"shot:weapons_gui_09f2_compare_photon_edge_pixelated", "1"}, {"split:0.66", "1"}, {"arcs:on", "1"}, {"select:shock_baton", "50"}, {"shot:weapons_gui_09g_compare_shock_baton", "1"}, {"split:0.2", "5"}, {"shot:weapons_gui_09g2_compare_shock_baton_pixelated", "1"}, {"split:0.66", "1"}, {"arcs:off", "1"}, {"select:vanilla", "10"}, {"tab:FIRST_PERSON", "20"}, {"shot:weapons_gui_10_vanilla_fp", "1"}, {"tab:THIRD_PERSON", "20"}, {"shot:weapons_gui_11_vanilla_tp", "1"}, {"tab:MODEL", "20"}, {"shot:weapons_gui_12_vanilla_model", "1"}, {"compare:false", "1"}, {"tab:FIRST_PERSON", "10"}, {"reveal:vanilla.placement", "25"}, {"shot:weapons_gui_12b_vanilla_below_preview", "1"}, {"reveal:antiAliasing", "25"}, {"shot:weapons_gui_12c_vanilla_further_down", "1"}, {"select:tactical_bayonet", "5"}, {"tab:FIRST_PERSON", "5"}, {"reveal:tactical_bayonet.finish", "30"}, {"shot:weapons_gui_13_bayonet_look", "1"}, {"reveal:tactical_bayonet.inspects", "30"}, {"shot:weapons_gui_14_bayonet_inspects", "1"}, {"back", "20"}, {"equip:tactical_bayonet", "10"}, {"top", "25"}, {"shot:weapons_gui_15_equipped", "1"}, {"ruleeditor:item", "20"}, {"shot:weapons_gui_16_rule_editor_item", "1"}, {"ruleeditor:name", "15"}, {"shot:weapons_gui_17_rule_editor_name", "1"}, {"ruleeditor:group", "5"}, {"ruleeditor:close", "5"}, {"category:KNIVES", "12"}, {"shot:weapons_gui_18_category_knives", "1"}, {"category:ALL", "2"}, {"editor:true", "30"}, {"shot:weapons_gui_19_editor", "1"}, {"set:tactical_bayonet.placement=CUSTOM", "5"}, {"set:tactical_bayonet.offsetX=-0.12", "12"}, {"shot:weapons_gui_20_editor_moved", "1"}, {"set:tactical_bayonet.placement=DEFAULT", "2"}, {"editor:false", "10"}, {"search:knife", "30"}, {"shot:weapons_gui_21_search_knife", "1"}, {"search:", "5"}, {"search:bow", "30"}, {"shot:weapons_gui_21b_search_bow", "1"}, {"search:", "5"}, {"top", "10"}, {"selectrule:0", "2"}, {"category:BOWS", "25"}, {"shot:weapons_gui_23_bows_greyed", "1"}, {"equip:longbow", "5"}, {"category:AXES_HAMMERS", "10"}, {"shot:weapons_gui_23b_axes_empty", "1"}, {"category:BOWS", "2"}, {"bowrule:vanilla", "15"}, {"shot:weapons_gui_24_bows_on_bow_rule", "1"}, {"equip:longbow", "15"}, {"shot:weapons_gui_24b_longbow_equipped", "1"}, {"select:longbow", "20"}, {"tab:FIRST_PERSON", "5"}, {"reveal:preview", "30"}, {"shot:weapons_gui_25_longbow_fp", "1"}, {"pblock:true", "30"}, {"shot:weapons_gui_25b_longbow_fp_drawn", "1"}, {"pblock:false", "3"}, {"shot:weapons_gui_25c_longbow_fp_loosed", "1"}, {"tab:THIRD_PERSON", "20"}, {"stance:BLOCK", "26"}, {"shot:weapons_gui_26_longbow_tp_draw", "1"}, {"stance:IDLE", "5"}, {"shot:weapons_gui_26b_longbow_tp_idle", "1"}, {"compare:true", "30"}, {"shot:weapons_gui_27_longbow_compare_tp", "1"}, {"tab:MODEL", "25"}, {"shot:weapons_gui_27b_longbow_compare_model", "1"}, {"compare:false", "2"}, {"tab:FIRST_PERSON", "5"}, {"reveal:longbow.leftWeapon", "30"}, {"shot:weapons_gui_28_longbow_dual_wield", "1"}, {"back", "20"}, {"top", "10"}, {"ruleeditor:group", "20"}, {"shot:weapons_gui_29_rule_editor_bows", "1"}, {"ruleeditor:close", "5"}, {"category:ALL", "2"}, {"close", "10"}, {"shot:weapons_gui_22_game_after", "1"}, {"report", "1"}};
        GUI = "weapons_gui".equals(System.getProperty("furiahsvisuals.selftest.only"));
        HOLD = "weapons_hold".equals(System.getProperty("furiahsvisuals.selftest.only"));
        IMPORT = "weapons_import".equals(System.getProperty("furiahsvisuals.selftest.only"));
        WORLD = "weapons_world".equals(System.getProperty("furiahsvisuals.selftest.only"));
        PERF = "weapons_perf".equals(System.getProperty("furiahsvisuals.selftest.only"));
        WORLD_SCRIPT = new String[][]{{"set:dropped=true", "1"}, {"rule:katana", "1"}, {"load:katana", "30"}, {"aim:0,25", "4"}, {"spawnitem", "20"}, {"shot:weapons_world_1_dropped", "1"}, {"aim:0,0", "4"}, {"spawnframe", "20"}, {"shot:weapons_world_2_frame", "1"}, {"aim:0,10", "4"}, {"inspect:twirl", "6"}, {"shot:weapons_world_3_blur_a", "2"}, {"shot:weapons_world_3_blur_b", "2"}, {"shot:weapons_world_3_blur_c", "30"}, {"rule:butterfly_knife", "1"}, {"load:butterfly_knife", "30"}, {"inspect:basic", "10"}, {"shot:weapons_world_4_blur_flip_a", "3"}, {"shot:weapons_world_4_blur_flip_b", "3"}, {"shot:weapons_world_4_blur_flip_c", "60"}, {"rule:frostbrand", "1"}, {"load:frostbrand", "30"}, {"shot:weapons_world_5_frostbrand", "1"}, {"rule:crystal_staff", "1"}, {"load:crystal_staff", "30"}, {"shot:weapons_world_6_staff", "1"}, {"arcs:on", "1"}, {"rule:shock_baton", "1"}, {"load:shock_baton", "30"}, {"aim:45,30", "4"}, {"spawnitem", "20"}, {"shot:weapons_world_6b_baton_dropped", "1"}, {"arcs:off", "1"}, {"rule:photon_edge", "1"}, {"load:photon_edge", "30"}, {"aim:-45,30", "4"}, {"spawnitem", "20"}, {"shot:weapons_world_6c_photon_dropped", "1"}, {"aim:0,10", "4"}, {"simple:on", "1"}, {"rule:chainsaw", "1"}, {"load:chainsaw", "30"}, {"shot:weapons_world_7_simple_chainsaw", "1"}, {"view:2", "10"}, {"shot:weapons_world_8_simple_chainsaw_tp", "1"}, {"view:0", "5"}, {"rule:shock_baton", "1"}, {"load:shock_baton", "30"}, {"shot:weapons_world_9_simple_baton", "1"}, {"simple:off", "1"}, {"set:dropped=false", "1"}, {"report", "1"}};
        INTEGRATION = "weapons_integration".equals(System.getProperty("furiahsvisuals.selftest.only"));
        INTEGRATION_SCRIPT = new String[][]{{"integ:begin", "1"}, {"menu", "20"}, {"page", "40"}, {"integ:search", "2"}, {"integ:global", "2"}, {"close", "10"}, {"integ:presets", "4"}, {"integ:oldpreset", "4"}, {"integ:restore", "4"}, {"set:style=HD", "1"}, {"rule:inferno_scythe", "1"}, {"load:inferno_scythe", "30"}, {"calm:off", "1"}, {"inspect:hellfire", "1"}, {"flaremax:Hellfire, Reduce Flashing off:140", "20"}, {"calm:on", "1"}, {"inspect:hellfire", "1"}, {"flaremax:Hellfire, Reduce Flashing on:140", "20"}, {"rule:seers_staff", "1"}, {"load:seers_staff", "30"}, {"calm:off", "1"}, {"hit", "1"}, {"flaremax:the Seer's Staff's eye on a hit, Reduce Flashing off:20", "10"}, {"calm:on", "1"}, {"hit", "1"}, {"flaremax:the Seer's Staff's eye on a hit, Reduce Flashing on:20", "10"}, {"calm:off", "1"}, {"set:style=PIXELATED", "2"}, {"glow:on", "2"}, {"rule:katana", "1"}, {"load:katana", "2"}, {"pixload:katana", "30"}, {"aim:0,10", "4"}, {"shot:weapons_integ_1_glow_katana_px", "1"}, {"set:dualWield=true", "30"}, {"shot:weapons_integ_2_glow_dual_px", "1"}, {"set:dualWield=false", "5"}, {"view:2", "10"}, {"shot:weapons_integ_3_glow_tp_px", "1"}, {"view:0", "5"}, {"give:bow", "2"}, {"bowrule:longbow", "1"}, {"load:longbow", "2"}, {"pixload:longbow", "30"}, {"usebow:on", "30"}, {"shot:weapons_integ_4_glow_longbow_drawn_px", "1"}, {"usebow:off", "20"}, {"glow:off", "1"}, {"give:sword", "2"}, {"set:style=HD", "2"}, {"integ:restore", "4"}, {"report", "1"}};
        IMPORT_PX = "weapons_import_px".equals(System.getProperty("furiahsvisuals.selftest.only"));
        PIXEL = "weapons_pixel".equals(System.getProperty("furiahsvisuals.selftest.only"));
        BOW = "weapons_bow".equals(System.getProperty("furiahsvisuals.selftest.only"));
        lastListed = true;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiOptions
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.integrated.IntegratedServer
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.Teleporter
 *  net.minecraft.world.WorldServer
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.mixin.FuriahMixinPlugin;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

final class AmbienceSelfTest {
    private static final int X0 = 3000;
    private static final int Z0 = 3000;
    private static final int GROUND = 4;
    private static int step;
    private static int ticks;
    private static int index;
    private static int jumpedAt;
    private static double checksum;
    private static float minSpeed;
    private static float maxSpeed;
    private static int gusts;
    private static boolean inGust;
    private static boolean gustShot;
    private static int blockedBefore;
    private static double startZ;
    private static int maxKicked;
    private static int savedChunks;
    private static final StringBuilder samples;

    private AmbienceSelfTest() {
    }

    private static AmbienceModule amb() {
        return (AmbienceModule)FuriahsVisuals.instance.getModules().get("ambience");
    }

    private static Setting setting(String id) {
        for (Setting s : AmbienceSelfTest.amb().getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        throw new IllegalArgumentException("no Ambience setting " + id);
    }

    private static SliderSetting slider(String id) {
        return (SliderSetting)AmbienceSelfTest.setting(id);
    }

    private static BooleanSetting bool(String id) {
        return (BooleanSetting)AmbienceSelfTest.setting(id);
    }

    private static void only(AmbientStyle ... types) {
        for (AmbientStyle t : AmbientStyle.values()) {
            AmbienceSelfTest.bool(t.key() + ".on").set(false);
        }
        for (AmbientStyle t : types) {
            AmbienceSelfTest.bool(t.key() + ".on").set(true);
        }
    }

    private static void shot(Minecraft mc, String name) {
        SelfTest.screenshot(mc, "amb_" + name);
    }

    private static void report(String line) {
        SelfTest.report("Ambience: " + line);
    }

    private static void tp(Minecraft mc, double x, double y, double z, float yaw, float pitch) {
        SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f %.1f %.1f", x, y, z, Float.valueOf(yaw), Float.valueOf(pitch)));
        SelfTest.aim(mc, yaw, pitch);
    }

    private static void fly(Minecraft mc, boolean on) {
        mc.field_71439_g.field_71075_bZ.field_75100_b = on;
        mc.field_71439_g.func_71016_p();
    }

    private static void time(Minecraft mc, int t) {
        SelfTest.command(mc, "/time set " + t);
    }

    private static String cost() {
        AmbienceModule a = AmbienceSelfTest.amb();
        return String.format(Locale.ROOT, "render %.3f ms/frame, tick %.3f ms/tick", Float.valueOf(a.renderMillisForTest()), Float.valueOf(a.tickMillisForTest()));
    }

    private static <E extends Enum<E>> void mode(String id, E value) {
        ((ModeSetting)AmbienceSelfTest.setting(id)).set(value);
    }

    static boolean nightOnly(AmbientStyle t) {
        return t == AmbientStyle.FIREFLIES || t == AmbientStyle.AURORA;
    }

    static int step(Minecraft mc) {
        AmbienceModule a = AmbienceSelfTest.amb();
        switch (step++) {
            case 0: {
                for (String id : new String[]{"target_aura", "hit_effect", "landing_impact", "glow", "particles", "dynamic_skies", "watermark"}) {
                    Module m = FuriahsVisuals.instance.getModules().get(id);
                    if (m == null) continue;
                    m.setEnabled(false);
                }
                savedChunks = mc.field_71474_y.field_151451_c;
                mc.field_71474_y.field_151451_c = 8;
                mc.field_71474_y.field_74319_N = true;
                mc.field_71474_y.field_74320_O = 0;
                SelfTest.command(mc, "/gamerule sendCommandFeedback false");
                SelfTest.command(mc, "/weather clear");
                AmbienceSelfTest.time(mc, 6000);
                a.resetToDefaults();
                a.setEnabled(true);
                AmbienceSelfTest.mode("windMode", AmbienceModule.WindMode.FIXED);
                AmbienceSelfTest.slider("windDirection").set(90.0);
                SelfTest.stopFlying(mc);
                AmbienceSelfTest.tp(mc, 3000.5, 4.0, 3000.5, 180.0f, -4.0f);
                AmbienceSelfTest.report("defaults: styles on " + a.countsForTest() + ", estimate " + a.estimateForTest() + ", distance info \"" + AmbienceSelfTest.slider("distance").getInfo() + "\"");
                Set hooks = FuriahMixinPlugin.INSTALLED;
                AmbienceSelfTest.report("hooks: sky pass " + hooks.contains("skyLast") + ", sky color " + hooks.contains("skyColor") + ", cloud color " + hooks.contains("cloudColor"));
                return 120;
            }
            case 1: {
                AmbienceSelfTest.shot(mc, "01_wind_day");
                AmbienceSelfTest.report("wind at 32: " + a.countsForTest() + " (estimate " + a.estimateForTest() + "), farthest " + AmbienceSelfTest.fmt(a.farthestForTest(AmbientStyle.WIND)) + " blocks, inside blocks " + a.insideBlocksForTest(AmbientStyle.WIND) + ", " + AmbienceSelfTest.cost());
                AmbienceSelfTest.only(AmbientStyle.WIND, AmbientStyle.SNOWFALL);
                AmbienceSelfTest.slider("distance").set(16.0);
                return 100;
            }
            case 2: {
                AmbienceSelfTest.report("distance 16: " + a.countsForTest() + ", farthest wind " + AmbienceSelfTest.fmt(a.farthestForTest(AmbientStyle.WIND)) + ", farthest snow " + AmbienceSelfTest.fmt(a.farthestForTest(AmbientStyle.SNOWFALL)) + ", info \"" + AmbienceSelfTest.slider("distance").getInfo() + "\"");
                AmbienceSelfTest.shot(mc, "02_distance_16");
                AmbienceSelfTest.slider("distance").set(64.0);
                return 140;
            }
            case 3: {
                AmbienceSelfTest.report("distance 64: " + a.countsForTest() + ", farthest wind " + AmbienceSelfTest.fmt(a.farthestForTest(AmbientStyle.WIND)) + ", farthest snow " + AmbienceSelfTest.fmt(a.farthestForTest(AmbientStyle.SNOWFALL)) + ", info \"" + AmbienceSelfTest.slider("distance").getInfo() + "\", " + AmbienceSelfTest.cost());
                AmbienceSelfTest.shot(mc, "03_distance_64");
                AmbienceSelfTest.slider("distance").set(32.0);
                return 80;
            }
            case 4: {
                AmbienceSelfTest.report("before the teleport: " + a.countsForTest());
                AmbienceSelfTest.tp(mc, 3400.5, 4.0, 3000.5, 180.0f, -4.0f);
                ticks = 0;
                jumpedAt = -1;
                samples.setLength(0);
                return 0;
            }
            case 5: {
                int since;
                ++ticks;
                if (jumpedAt < 0 && Math.abs(mc.field_71439_g.field_70165_t - 3400.5) < 2.0) {
                    jumpedAt = ticks;
                }
                int n = since = jumpedAt < 0 ? -1 : ticks - jumpedAt;
                if (since == 1 || since == 5 || since == 10 || since == 20 || since == 40) {
                    samples.append(" +").append(since).append("t: ").append(a.totalCountForTest());
                }
                if (since == 40) {
                    AmbienceSelfTest.shot(mc, "04_after_teleport");
                    double far = Math.max(a.farthestForTest(AmbientStyle.WIND), a.farthestForTest(AmbientStyle.SNOWFALL));
                    AmbienceSelfTest.report("after the teleport (counts by tick):" + samples + "; farthest from the new spot " + AmbienceSelfTest.fmt(far));
                    step = 150;
                    return 60;
                }
                if (ticks > 200) {
                    AmbienceSelfTest.report("teleport never arrived");
                    return 0;
                }
                step = 5;
                return 0;
            }
            case 150: {
                int[] b = a.balanceForTest(AmbientStyle.SNOWFALL, 0.0, -1.0);
                AmbienceSelfTest.report("before sprinting: snow ahead " + b[0] + ", behind " + b[1] + ", within 10 blocks " + b[3]);
                startZ = mc.field_71439_g.field_70161_v;
                maxKicked = 0;
                ticks = 0;
                return 0;
            }
            case 151: {
                KeyBinding.func_74510_a((int)mc.field_71474_y.field_74351_w.func_151463_i(), (boolean)true);
                mc.field_71439_g.func_70031_b(true);
                maxKicked = Math.max(maxKicked, a.balanceForTest(AmbientStyle.SNOWFALL, 0.0, -1.0)[2]);
                if (++ticks == 60) {
                    AmbienceSelfTest.shot(mc, "04b_sprinting");
                }
                if (ticks < 100) {
                    step = 151;
                    return 0;
                }
                KeyBinding.func_74510_a((int)mc.field_71474_y.field_74351_w.func_151463_i(), (boolean)false);
                mc.field_71439_g.func_70031_b(false);
                int[] b = a.balanceForTest(AmbientStyle.SNOWFALL, 0.0, -1.0);
                AmbienceSelfTest.report("after sprinting " + AmbienceSelfTest.fmt(startZ - mc.field_71439_g.field_70161_v) + " blocks north in 5 s: snow ahead " + b[0] + ", behind " + b[1] + ", within 10 blocks " + b[3] + "; up to " + maxKicked + " flakes pushed by your wake at once");
                AmbienceSelfTest.tp(mc, 3400.5, 4.0, 3000.5, 180.0f, -4.0f);
                step = 6;
                return 60;
            }
            case 6: {
                AmbienceSelfTest.report("wind blows toward " + AmbienceSelfTest.fmt(a.windDegreesForTest()) + "\u00b0, speed " + AmbienceSelfTest.fmt(a.windSpeedForTest()) + " b/s");
                AmbienceSelfTest.slider("windDirection").set(270.0);
                ticks = 0;
                samples.setLength(0);
                return 0;
            }
            case 7: {
                if (++ticks == 5 || ticks == 10 || ticks == 20 || ticks == 40 || ticks == 80) {
                    samples.append(" t").append(ticks).append(' ').append(AmbienceSelfTest.fmt(a.windDegreesForTest())).append('\u00b0');
                }
                if (ticks < 80) {
                    step = 7;
                    return 0;
                }
                AmbienceSelfTest.report("wind turning to 270\u00b0:" + samples);
                AmbienceSelfTest.shot(mc, "05_wind_turned_west");
                AmbienceSelfTest.slider("windDirection").set(90.0);
                AmbienceSelfTest.slider("gustFrequency").set(100.0);
                AmbienceSelfTest.slider("gustStrength").set(100.0);
                ticks = 0;
                minSpeed = Float.MAX_VALUE;
                maxSpeed = 0.0f;
                gusts = 0;
                inGust = false;
                return 20;
            }
            case 8: {
                boolean g;
                ++ticks;
                float s = a.windSpeedForTest();
                minSpeed = Math.min(minSpeed, s);
                maxSpeed = Math.max(maxSpeed, s);
                boolean bl = g = s > 4.32f;
                if (g && !inGust) {
                    ++gusts;
                }
                inGust = g;
                if (s > 7.2000003f && !gustShot) {
                    gustShot = true;
                    AmbienceSelfTest.shot(mc, "06_gust");
                }
                if (ticks < 400) {
                    step = 8;
                    return 0;
                }
                AmbienceSelfTest.report(String.format(Locale.ROOT, "gusts at 100%%/100%% over 20 s: %d gusts, speed %.2f..%.2f b/s (base %.2f)", gusts, Float.valueOf(minSpeed), Float.valueOf(maxSpeed), Float.valueOf(3.6000001f)));
                AmbienceSelfTest.slider("gustFrequency").reset();
                AmbienceSelfTest.slider("gustStrength").reset();
                AmbienceSelfTest.only(AmbientStyle.WIND);
                int x = 3408;
                int z = 3000;
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d stone", x, 4, z - 14, x, 6, z - 1));
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d stone", x, 4, z + 1, x, 13, z + 14));
                AmbienceSelfTest.fly(mc, true);
                AmbienceSelfTest.tp(mc, 3404.5, 7.0, 2977.5, 0.0f, 6.0f);
                blockedBefore = a.windBlockedForTest();
                return 200;
            }
            case 9: {
                AmbienceSelfTest.shot(mc, "07_wind_walls");
                AmbienceSelfTest.report("wind vs walls: " + (a.windBlockedForTest() - blockedBefore) + " streaks ended against the tall wall in 10 s, " + a.insideBlocksForTest(AmbientStyle.WIND) + " inside blocks now");
                AmbienceSelfTest.tp(mc, 3401.5, 9.0, 2992.5, 270.0f, 25.0f);
                return 80;
            }
            case 10: {
                AmbienceSelfTest.shot(mc, "08_wind_over_low_wall");
                int x = 3408;
                int z = 3000;
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d air", x, 4, z - 14, x, 13, z + 14));
                AmbienceSelfTest.fly(mc, false);
                AmbienceSelfTest.only(AmbientStyle.SNOWFALL);
                AmbienceSelfTest.tp(mc, 3000.5, 4.0, 3200.5, 180.0f, 0.0f);
                step = 110;
                return 60;
            }
            case 110: {
                int rx = 3000;
                int rz = 3200;
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d stone", rx - 8, 8, rz - 8, rx + 8, 8, rz + 8));
                step = 11;
                return 160;
            }
            case 11: {
                AmbienceSelfTest.report("snow under a roof, Outdoors Only: " + a.countForTest(AmbientStyle.SNOWFALL) + " flakes, " + a.coveredForTest(AmbientStyle.SNOWFALL) + " under the roof, " + a.insideBlocksForTest(AmbientStyle.SNOWFALL) + " inside blocks");
                AmbienceSelfTest.shot(mc, "09_snow_under_roof_outdoors_only");
                AmbienceSelfTest.mode("location", AmbienceModule.Location.EVERYWHERE);
                return 160;
            }
            case 12: {
                AmbienceSelfTest.report("snow under a roof, Everywhere: " + a.countForTest(AmbientStyle.SNOWFALL) + " flakes, " + a.coveredForTest(AmbientStyle.SNOWFALL) + " under the roof, " + a.insideBlocksForTest(AmbientStyle.SNOWFALL) + " inside blocks");
                AmbienceSelfTest.shot(mc, "10_snow_under_roof_everywhere");
                AmbienceSelfTest.mode("location", AmbienceModule.Location.OUTDOORS);
                int rx = 3000;
                int rz = 3200;
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d air", rx - 8, 8, rz - 8, rx + 8, 8, rz + 8));
                SelfTest.aim(mc, 180.0f, 55.0f);
                return 120;
            }
            case 13: {
                AmbienceSelfTest.shot(mc, "11_snow_landing");
                SelfTest.aim(mc, 180.0f, -4.0f);
                index = 0;
                return 0;
            }
            case 14: {
                AmbientStyle t = AmbientStyle.values()[index];
                AmbienceSelfTest.only(t);
                a.editing.set(t);
                AmbienceSelfTest.time(mc, AmbienceSelfTest.nightOnly(t) ? 18000 : 6000);
                SelfTest.aim(mc, 180.0f, t == AmbientStyle.AURORA ? -28.0f : (t == AmbientStyle.GROUND_MIST ? 8.0f : -4.0f));
                return 120;
            }
            case 15: {
                AmbientStyle t = AmbientStyle.values()[index];
                String name = String.format(Locale.ROOT, "style_%02d_%s", index + 1, t.key());
                if (!AmbienceSelfTest.nightOnly(t)) {
                    AmbienceSelfTest.shot(mc, name + "_day");
                    AmbienceSelfTest.report(t.displayName() + " by day: " + a.countsForTest() + ", " + AmbienceSelfTest.cost());
                    AmbienceSelfTest.time(mc, 18000);
                    return 60;
                }
                return 0;
            }
            case 16: {
                AmbientStyle t = AmbientStyle.values()[index];
                AmbienceSelfTest.shot(mc, String.format(Locale.ROOT, "style_%02d_%s_night", index + 1, t.key()));
                AmbienceSelfTest.report(t.displayName() + " by night: " + a.countsForTest() + ", presence " + AmbienceSelfTest.fmt(a.presenceForTest(t)) + ", " + AmbienceSelfTest.cost());
                if (++index < AmbientStyle.values().length) {
                    step = 14;
                }
                return 0;
            }
            case 17: {
                AmbienceSelfTest.only(AmbientStyle.WIND, AmbientStyle.SNOWFALL, AmbientStyle.WIRE_CRYSTALS, AmbientStyle.PETALS, AmbientStyle.PLEXUS, AmbientStyle.BOKEH, AmbientStyle.GROUND_MIST, AmbientStyle.COMET_SPARKS);
                AmbienceSelfTest.time(mc, 6000);
                SelfTest.aim(mc, 180.0f, -2.0f);
                return 140;
            }
            case 18: {
                AmbienceSelfTest.shot(mc, "12_mix_day");
                AmbienceSelfTest.report("mix by day: " + a.countsForTest() + ", total " + a.totalCountForTest() + ", " + AmbienceSelfTest.cost());
                AmbienceSelfTest.bool(AmbientStyle.FIREFLIES.key() + ".on").set(true);
                AmbienceSelfTest.bool(AmbientStyle.AURORA.key() + ".on").set(true);
                AmbienceSelfTest.time(mc, 18000);
                return 120;
            }
            case 19: {
                AmbienceSelfTest.shot(mc, "13_mix_night");
                AmbienceSelfTest.report("mix by night: " + a.countsForTest() + ", total " + a.totalCountForTest() + ", " + AmbienceSelfTest.cost());
                AmbienceSelfTest.only(AmbientStyle.WIND, AmbientStyle.FIREFLIES);
                return 60;
            }
            case 20: {
                AmbienceSelfTest.report("before the dimension rule: alpha " + AmbienceSelfTest.fmt(a.globalAlphaForTest()) + ", " + a.countsForTest());
                a.overworld.set(false);
                return 40;
            }
            case 21: {
                AmbienceSelfTest.report("overworld off (2 s): alpha " + AmbienceSelfTest.fmt(a.globalAlphaForTest()) + ", particles " + a.totalCountForTest());
                a.overworld.set(true);
                return 60;
            }
            case 22: {
                AmbienceSelfTest.report("overworld on again (3 s): alpha " + AmbienceSelfTest.fmt(a.globalAlphaForTest()) + ", " + a.countsForTest());
                AmbienceSelfTest.time(mc, 6000);
                return 80;
            }
            case 23: {
                AmbienceSelfTest.report("fireflies by day (night only): " + a.countForTest(AmbientStyle.FIREFLIES) + ", presence " + AmbienceSelfTest.fmt(a.presenceForTest(AmbientStyle.FIREFLIES)));
                AmbienceSelfTest.time(mc, 18000);
                return 80;
            }
            case 24: {
                AmbienceSelfTest.report("fireflies at night: " + a.countForTest(AmbientStyle.FIREFLIES) + ", presence " + AmbienceSelfTest.fmt(a.presenceForTest(AmbientStyle.FIREFLIES)));
                AmbienceSelfTest.tp(mc, 3060.5, 4.0, 3000.5, 180.0f, 0.0f);
                step = 124;
                return 40;
            }
            case 124: {
                int x = 3060;
                int z = 3000;
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d glass", x - 3, 3, z - 3, x + 3, 9, z + 3));
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d water", x - 2, 4, z - 2, x + 2, 9, z + 2));
                step = 25;
                return 60;
            }
            case 25: {
                BlockPos eyes = new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + (double)mc.field_71439_g.func_70047_e(), mc.field_71439_g.field_70161_v);
                AmbienceSelfTest.report("under water (3 s): alpha " + AmbienceSelfTest.fmt(a.globalAlphaForTest()) + ", particles " + a.totalCountForTest() + "; player at " + AmbienceSelfTest.fmt(mc.field_71439_g.field_70165_t) + " " + AmbienceSelfTest.fmt(mc.field_71439_g.field_70163_u) + " " + AmbienceSelfTest.fmt(mc.field_71439_g.field_70161_v) + ", block at the eyes " + mc.field_71441_e.func_180495_p(eyes).func_177230_c().func_149739_a() + ", in water " + mc.field_71439_g.func_70055_a(Material.field_151586_h));
                AmbienceSelfTest.shot(mc, "14a_under_water");
                AmbienceSelfTest.tp(mc, 3000.5, 4.0, 3000.5, 180.0f, -4.0f);
                return 60;
            }
            case 26: {
                AmbienceSelfTest.report("out of the water (3 s): alpha " + AmbienceSelfTest.fmt(a.globalAlphaForTest()));
                int x = 3060;
                int z = 3000;
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d air", x - 3, 4, z - 3, x + 3, 9, z + 3));
                a.calmInCombat.set(true);
                Combat.fightForTest(true);
                return 30;
            }
            case 27: {
                AmbienceSelfTest.report("calm in combat, 1.5 s after a hit: alpha " + AmbienceSelfTest.fmt(a.globalAlphaForTest()) + " (Opacity in Combat " + AmbienceSelfTest.slider("calmOpacity").getInt() + "%)");
                AmbienceSelfTest.shot(mc, "14_calm_in_combat");
                return 110;
            }
            case 28: {
                AmbienceSelfTest.report("calm in combat, 7 s after the hit: alpha " + AmbienceSelfTest.fmt(a.globalAlphaForTest()));
                a.calmInCombat.set(false);
                AmbienceSelfTest.only(AmbientStyle.WIND, AmbientStyle.SNOWFALL);
                AmbienceSelfTest.time(mc, 6000);
                SelfTest.aim(mc, 180.0f, -2.0f);
                return 60;
            }
            case 29: {
                AmbienceSelfTest.shot(mc, "15_atmosphere_off");
                AmbienceSelfTest.report("fog without Atmosphere: " + AmbienceSelfTest.fmtFog(a.fogForTest()));
                a.atmosphere.set(true);
                return 50;
            }
            case 30: {
                AmbienceSelfTest.shot(mc, "16_atmosphere_on");
                AmbienceSelfTest.report("Atmosphere on: active " + a.atmosphereActiveForTest() + ", fog " + AmbienceSelfTest.fmtFog(a.fogForTest()));
                AmbienceSelfTest.slider("atmo.overworld.fog").set(0.5);
                return 50;
            }
            case 31: {
                AmbienceSelfTest.shot(mc, "17_atmosphere_fog_half");
                AmbienceSelfTest.report("Atmosphere fog 0.5x: " + AmbienceSelfTest.fmtFog(a.fogForTest()));
                AmbienceSelfTest.slider("atmo.overworld.fog").set(2.0);
                AmbienceSelfTest.slider("atmo.overworld.strength").set(100.0);
                return 50;
            }
            case 32: {
                AmbienceSelfTest.shot(mc, "18_atmosphere_fog_double_full_tint");
                AmbienceSelfTest.report("Atmosphere fog 2x: " + AmbienceSelfTest.fmtFog(a.fogForTest()));
                AmbienceSelfTest.slider("atmo.overworld.fog").reset();
                AmbienceSelfTest.slider("atmo.overworld.strength").reset();
                a.atmosphere.set(false);
                return 60;
            }
            case 33: {
                AmbienceSelfTest.shot(mc, "19_atmosphere_back_off");
                AmbienceSelfTest.report("Atmosphere off again: active " + a.atmosphereActiveForTest() + ", fog " + AmbienceSelfTest.fmtFog(a.fogForTest()));
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d stone", 2988, 4, 2996, 3012, 16, 2996));
                AmbienceSelfTest.only(AmbientStyle.WIND, AmbientStyle.SNOWFALL, AmbientStyle.FIREFLIES, AmbientStyle.PLEXUS, AmbientStyle.BOKEH);
                AmbienceSelfTest.time(mc, 18000);
                SelfTest.aim(mc, 180.0f, -10.0f);
                return 120;
            }
            case 34: {
                AmbienceSelfTest.shot(mc, "20_occlusion_wall");
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d air", 2988, 4, 2996, 3012, 16, 2996));
                mc.func_147108_a((GuiScreen)new GuiOptions(null, mc.field_71474_y));
                return 5;
            }
            case 35: {
                checksum = a.checksumForTest();
                AmbienceSelfTest.report("paused: game paused " + mc.func_147113_T());
                return 30;
            }
            case 36: {
                double now = a.checksumForTest();
                AmbienceSelfTest.report("paused 1.5 s: frozen " + (now == checksum));
                mc.func_147108_a(null);
                checksum = now;
                return 20;
            }
            case 37: {
                AmbienceSelfTest.report("resumed: moving again " + (a.checksumForTest() != checksum));
                AmbienceSelfTest.only(AmbientStyle.WIND, AmbientStyle.SNOWFALL);
                AmbienceSelfTest.time(mc, 6000);
                return 240;
            }
            case 38: {
                AmbienceSelfTest.report("cost, Wind + Snowfall at 32: " + a.countsForTest() + ", " + AmbienceSelfTest.cost());
                for (AmbientStyle t : AmbientStyle.values()) {
                    AmbienceSelfTest.bool(t.key() + ".on").set(true);
                }
                return 240;
            }
            case 39: {
                AmbienceSelfTest.report("cost, all twelve at 32: " + a.countsForTest() + ", total " + a.totalCountForTest() + ", " + AmbienceSelfTest.cost());
                for (AmbientStyle t : AmbientStyle.values()) {
                    if (t == AmbientStyle.AURORA) continue;
                    AmbienceSelfTest.slider(t.key() + ".density").set(200.0);
                }
                AmbienceSelfTest.slider("distance").set(96.0);
                return 300;
            }
            case 40: {
                AmbienceSelfTest.report("caps, 200% at 96: " + a.countsForTest() + ", total " + a.totalCountForTest() + " (cap " + AmbienceSelfTest.slider("totalCap").getInt() + ", estimate " + a.estimateForTest() + "), " + AmbienceSelfTest.cost());
                AmbienceSelfTest.shot(mc, "21_everything_capped");
                for (AmbientStyle t : AmbientStyle.values()) {
                    if (t == AmbientStyle.AURORA) continue;
                    AmbienceSelfTest.slider(t.key() + ".density").reset();
                }
                AmbienceSelfTest.slider("distance").reset();
                AmbienceSelfTest.only(AmbientStyle.WIND, AmbientStyle.SNOWFALL);
                mc.field_71474_y.field_74319_N = false;
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 10;
            }
            case 41: {
                SelfTest.screen(mc).selectModuleForTest("ambience");
                a.editing.set(AmbientStyle.SNOWFALL);
                return 30;
            }
            case 42: {
                AmbienceSelfTest.shot(mc, "22_menu_page");
                AmbienceSelfTest.report("menu: distance info \"" + AmbienceSelfTest.slider("distance").getInfo() + "\", snow density info \"" + AmbienceSelfTest.slider("snow.density").getInfo() + "\" warning " + AmbienceSelfTest.slider("snow.density").isInfoWarning());
                SelfTest.screen(mc).scrollForTest(420.0f);
                return 20;
            }
            case 43: {
                AmbienceSelfTest.shot(mc, "23_menu_style_settings");
                AmbienceSelfTest.slider("snow.density").set(200.0);
                AmbienceSelfTest.slider("snow.cap").set(300.0);
                return 10;
            }
            case 44: {
                AmbienceSelfTest.report("snow at 200% with a 300 cap: info \"" + AmbienceSelfTest.slider("snow.density").getInfo() + "\" warning " + AmbienceSelfTest.slider("snow.density").isInfoWarning());
                AmbienceSelfTest.slider("snow.density").reset();
                AmbienceSelfTest.slider("snow.cap").reset();
                mc.func_147108_a(null);
                mc.field_71474_y.field_74319_N = true;
                AmbienceSelfTest.only(AmbientStyle.WIND, AmbientStyle.EMBERS, AmbientStyle.GROUND_MIST);
                AmbienceSelfTest.toDimension(mc, -1, 0.5, 72.0, 0.5);
                ticks = 0;
                return 20;
            }
            case 45: {
                if (mc.field_71441_e.field_73011_w.func_177502_q() != -1 && ++ticks < 400) {
                    step = 45;
                    return 0;
                }
                SelfTest.command(mc, "/fill -12 70 -12 12 80 12 air");
                SelfTest.command(mc, "/fill -12 69 -12 12 69 12 netherrack");
                AmbienceSelfTest.fly(mc, false);
                AmbienceSelfTest.tp(mc, 0.5, 70.0, 0.5, 180.0f, -4.0f);
                return 160;
            }
            case 46: {
                AmbienceSelfTest.shot(mc, "24_nether");
                AmbienceSelfTest.report("the Nether (dimension " + mc.field_71441_e.field_73011_w.func_177502_q() + "): " + a.countsForTest() + ", alpha " + AmbienceSelfTest.fmt(a.globalAlphaForTest()));
                a.atmosphere.set(true);
                return 50;
            }
            case 47: {
                AmbienceSelfTest.shot(mc, "25_nether_atmosphere");
                AmbienceSelfTest.report("Nether Atmosphere: active " + a.atmosphereActiveForTest() + ", fog " + AmbienceSelfTest.fmtFog(a.fogForTest()));
                a.atmosphere.set(false);
                a.nether.set(false);
                return 40;
            }
            case 48: {
                AmbienceSelfTest.report("Nether switched off (2 s): alpha " + AmbienceSelfTest.fmt(a.globalAlphaForTest()) + ", particles " + a.totalCountForTest());
                a.nether.set(true);
                AmbienceSelfTest.toDimension(mc, 0, 3000.5, 4.0, 3000.5);
                ticks = 0;
                return 20;
            }
            case 49: {
                if (mc.field_71441_e.field_73011_w.func_177502_q() != 0 && ++ticks < 400) {
                    step = 49;
                    return 0;
                }
                return 100;
            }
            case 50: {
                AmbienceSelfTest.report("back in the overworld: " + a.countsForTest());
                a.resetToDefaults();
                mc.field_71474_y.field_151451_c = savedChunks;
                mc.field_71474_y.field_74319_N = false;
                SelfTest.stopFlying(mc);
                return -1;
            }
        }
        return -1;
    }

    private static void toDimension(Minecraft mc, int dimension, double x, double y, double z) {
        IntegratedServer server = mc.func_71401_C();
        UUID id = mc.field_71439_g.func_110124_au();
        server.func_152344_a(new Runnable((MinecraftServer)server, id, dimension, x, y, z){
            final /* synthetic */ MinecraftServer val$server;
            final /* synthetic */ UUID val$id;
            final /* synthetic */ int val$dimension;
            final /* synthetic */ double val$x;
            final /* synthetic */ double val$y;
            final /* synthetic */ double val$z;
            {
                this.val$server = minecraftServer;
                this.val$id = uUID;
                this.val$dimension = n;
                this.val$x = d;
                this.val$y = d2;
                this.val$z = d3;
            }

            @Override
            public void run() {
                EntityPlayerMP player = this.val$server.func_71203_ab().func_177451_a(this.val$id);
                if (player == null || player.field_71093_bK == this.val$dimension) {
                    return;
                }
                WorldServer target = this.val$server.func_71218_a(this.val$dimension);
                this.val$server.func_71203_ab().transferPlayerToDimension(player, this.val$dimension, new Teleporter(target){

                    public void func_180266_a(Entity entity, float yaw) {
                        entity.func_70012_b(val$x, val$y, val$z, 180.0f, 0.0f);
                    }

                    public boolean func_180620_b(Entity entity, float yaw) {
                        entity.func_70012_b(val$x, val$y, val$z, 180.0f, 0.0f);
                        return true;
                    }

                    public boolean func_85188_a(Entity entity) {
                        return true;
                    }

                    public void func_85189_a(long worldTime) {
                    }
                });
            }
        });
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    private static String fmtFog(float[] f) {
        return String.format(Locale.ROOT, "%.1f..%.1f blocks", Float.valueOf(f[0]), Float.valueOf(f[1]));
    }

    static {
        samples = new StringBuilder();
    }
}


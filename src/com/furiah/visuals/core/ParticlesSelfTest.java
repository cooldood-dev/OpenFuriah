/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.resources.ResourcePackRepository
 *  net.minecraft.client.resources.ResourcePackRepository$Entry
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.monster.EntityZombie
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.network.play.server.S0BPacketAnimation
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.world.World
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.particles.ParticlesModule;
import com.furiah.visuals.setting.ColorSetting;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.color.ColorSpace;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.awt.image.ComponentColorModel;
import java.awt.image.IndexColorModel;
import java.awt.image.RenderedImage;
import java.awt.image.WritableRaster;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

final class ParticlesSelfTest {
    private static final String PACK = "furiah-particles-test";
    private static final boolean PERF_ONLY = "particles-perf".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final String[] IMAGES = new String[]{"star_rgba.png", "square_248.png", "pixel_16.png", "gray_alpha.png", "palette_trns.png", "deep16.png", "photo.jpg", "huge.png", "broken.png", "pixel_art.gif", "notes.png"};
    private static int step;
    private static int index;
    private static int ticks;
    private static int[] before;
    private static EntityZombie zombie;
    private static int landed;
    private static int lastHurt;
    private static final List<Float> costs;
    private static final List<Float> offCosts;
    private static final List<Float> selfCosts;
    private static final List<Integer> counts;
    private static int phase;
    private static int maxTotal;
    private static int maxTotalOff;
    private static int maxDrawn;
    private static int fpsSum;
    private static int fpsFrames;
    private static boolean night;

    private ParticlesSelfTest() {
    }

    private static ParticlesModule particles() {
        return (ParticlesModule)FuriahsVisuals.instance.getModules().get("particles");
    }

    private static Module module(String id) {
        return FuriahsVisuals.instance.getModules().get(id);
    }

    private static void shot(Minecraft mc, String name) {
        SelfTest.screenshot(mc, "particles_" + name);
    }

    private static Shot[] looks(ParticlesModule pm) {
        return new Shot[]{new Shot("color_1_vanilla", false, 3, () -> {
            pm.critColor.set(ParticlesModule.ColorSource.VANILLA);
            pm.sharpColor.set(ParticlesModule.ColorSource.VANILLA);
        }), new Shot("color_2_native", false, 3, () -> {}), new Shot("color_3_custom_global", false, 3, () -> {
            pm.critColor.set(ParticlesModule.ColorSource.CUSTOM);
            pm.sharpColor.set(ParticlesModule.ColorSource.CUSTOM);
        }), new Shot("color_4_custom_static_random_point", false, 3, () -> {
            pm.critColor.set(ParticlesModule.ColorSource.CUSTOM);
            pm.critCustom.setMode(ColorSetting.Mode.STATIC);
            pm.critCustom.setColorA(-50646);
            pm.sharpColor.set(ParticlesModule.ColorSource.CUSTOM);
            pm.sharpCustom.setMode(ColorSetting.Mode.CHROMA);
            pm.sharpRandomPoint.set(true);
        }), new Shot("look_scale_2x", false, 3, () -> pm.scale.set(2.0)), new Shot("look_spin_scale_1_6", false, 3, () -> {
            pm.spin.set(true);
            pm.spinSpeed.set(540.0);
            pm.scale.set(1.6);
        }), new Shot("look_pulse", false, 3, () -> {
            pm.pulseAmount.set(100.0);
            pm.pulseSpeed.set(4.0);
            pm.scale.set(1.5);
        }), new Shot("look_flicker_strobe", false, 3, () -> {
            pm.flickerAmount.set(100.0);
            pm.flickerStyle.set(ParticlesModule.FlickerStyle.STROBE);
            pm.flickerSpeed.set(12.0);
        }), new Shot("look_fade_out_late", false, 6, () -> pm.fadeOut.set(70.0)), new Shot("look_glow_night", true, 3, () -> {
            pm.glow.set(true);
            pm.glowIntensity.set(1.2);
            pm.glowSize.set(3.0);
        }), new Shot("look_glow_custom_night", true, 3, () -> {
            pm.glow.set(true);
            pm.glowColorMode.set(ParticlesModule.GlowColor.CUSTOM);
            pm.glowColor.setMode(ColorSetting.Mode.STATIC);
            pm.glowColor.setColorA(-12920577);
        }), new Shot("look_pixel_3x", false, 3, () -> pm.scale.set(3.0)), new Shot("look_smooth_3x", false, 3, () -> {
            pm.scale.set(3.0);
            pm.smoothFiltering.set(true);
        }), new Shot("look_night_plain", true, 3, () -> pm.scale.set(1.5)), new Shot("look_night_fullbright", true, 3, () -> {
            pm.scale.set(1.5);
            pm.fullbright.set(true);
        }), new Shot("look_applies_scale_crits_spin_sharpness", false, 3, () -> {
            pm.scale.set(2.5);
            pm.scaleApplies.set(ParticlesModule.AppliesTo.CRITS);
            pm.spin.set(true);
            pm.spinApplies.set(ParticlesModule.AppliesTo.SHARPNESS);
        }), new Shot("replace_hearts", false, 6, () -> pm.replacement.set(ParticlesModule.Replacement.HEARTS)), new Shot("replace_flames", false, 6, () -> pm.replacement.set(ParticlesModule.Replacement.FLAMES)), new Shot("replace_notes", false, 4, () -> pm.replacement.set(ParticlesModule.Replacement.NOTES)), new Shot("replace_redstone", false, 4, () -> pm.replacement.set(ParticlesModule.Replacement.REDSTONE)), new Shot("replace_witch_magic", false, 5, () -> pm.replacement.set(ParticlesModule.Replacement.WITCH_MAGIC)), new Shot("replace_firework_spark", false, 8, () -> pm.replacement.set(ParticlesModule.Replacement.FIREWORK_SPARK)), new Shot("replace_portal", false, 8, () -> pm.replacement.set(ParticlesModule.Replacement.PORTAL)), new Shot("replace_snowball", false, 4, () -> pm.replacement.set(ParticlesModule.Replacement.SNOWBALL)), new Shot("replace_hearts_custom_glow_night", true, 6, () -> {
            pm.replacement.set(ParticlesModule.Replacement.HEARTS);
            pm.critColor.set(ParticlesModule.ColorSource.CUSTOM);
            pm.glow.set(true);
        })};
    }

    private static Shot[] images(ParticlesModule pm) {
        return new Shot[]{new Shot("image_1_star_crits_pixel_sharpness", false, 3, () -> {
            pm.assignImagesForTest(false, "star_rgba.png");
            pm.assignImagesForTest(true, "pixel_16.png");
            pm.scale.set(1.5);
        }), new Shot("image_2_random_sets_glow_night", true, 3, () -> {
            pm.assignImagesForTest(false, "star_rgba.png", "square_248.png", "gray_alpha.png", "palette_trns.png", "deep16.png");
            pm.assignImagesForTest(true, "photo.jpg", "pixel_16.png");
            pm.glow.set(true);
            pm.scale.set(1.5);
        }), new Shot("image_3_night_fullbright", true, 3, () -> {
            pm.assignImagesForTest(false, "star_rgba.png");
            pm.assignImagesForTest(true, "gray_alpha.png");
            pm.fullbright.set(true);
            pm.scale.set(2.0);
        }), new Shot("image_4_custom_tint_spin", false, 3, () -> {
            pm.assignImagesForTest(false, "gray_alpha.png");
            pm.assignImagesForTest(true, "gray_alpha.png");
            pm.critColor.set(ParticlesModule.ColorSource.CUSTOM);
            pm.sharpColor.set(ParticlesModule.ColorSource.CUSTOM);
            pm.spin.set(true);
            pm.scale.set(2.0);
        }), new Shot("image_5_vanilla_tint_x_image", false, 3, () -> {
            pm.assignImagesForTest(false, "gray_alpha.png");
            pm.assignImagesForTest(true, "gray_alpha.png");
            pm.critColor.set(ParticlesModule.ColorSource.VANILLA);
            pm.sharpColor.set(ParticlesModule.ColorSource.VANILLA);
            pm.scale.set(2.0);
        })};
    }

    private static int setUpShot(Minecraft mc, ParticlesModule pm, Shot shot) {
        ParticlesSelfTest.base(pm);
        shot.setup.run();
        ParticlesSelfTest.placeDummy(mc);
        mc.field_71452_i.func_78870_a((World)mc.field_71441_e);
        return ParticlesSelfTest.setNight(mc, shot.night);
    }

    private static int setNight(Minecraft mc, boolean on) {
        if (on == night) {
            return 2;
        }
        night = on;
        SelfTest.command(mc, on ? "/time set 18000" : "/time set 6000");
        return 30;
    }

    private static void placeDummy(Minecraft mc) {
        EntityPlayerSP p = mc.field_71439_g;
        TestDummy.place(300.5, p.field_70163_u, 303.5, 180.0f);
        SelfTest.aim(mc, 0.0f, 8.0f);
        SelfTest.lookAtDummy(mc);
    }

    private static void base(ParticlesModule pm) {
        pm.resetToDefaults();
        pm.critMultiplier.set(3.0);
        pm.sharpMultiplier.set(3.0);
        pm.setMeasuringForTest(true);
    }

    private static int[] counts(ParticlesModule pm) {
        return pm.countsForTest();
    }

    private static String delta(int[] a, int[] b) {
        return String.format(Locale.ROOT, "crit bursts %d, sharpness bursts %d, crit particles %d, sharpness particles %d, yours %d", b[0] - a[0], b[1] - a[1], b[2] - a[2], b[3] - a[3], b[4] - a[4]);
    }

    static int step(Minecraft mc) {
        ParticlesModule pm = ParticlesSelfTest.particles();
        EntityPlayerSP p = mc.field_71439_g;
        switch (step) {
            case 0: {
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/tp @p 300.5 4 300.5 0 8");
                step = 1;
                return 30;
            }
            case 1: {
                for (String id : new String[]{"target_aura", "hit_effect", "landing_impact", "glow", "dynamic_skies"}) {
                    ParticlesSelfTest.module(id).setEnabled(false);
                }
                pm.setEnabled(true);
                ParticlesSelfTest.base(pm);
                SelfTest.command(mc, "/gamerule doDaylightCycle false");
                SelfTest.command(mc, "/time set 6000");
                SelfTest.command(mc, "/clear");
                SelfTest.command(mc, "/kill @e[type=Zombie]");
                mc.field_71474_y.field_74320_O = 0;
                mc.field_71474_y.field_74319_N = true;
                mc.field_71474_y.field_74362_aa = 0;
                mc.field_71474_y.field_74350_i = 120;
                SelfTest.aim(mc, 0.0f, 8.0f);
                ParticlesSelfTest.writeTestImages(mc, pm.getLibraryDirForTest());
                ParticlesSelfTest.writeTestPack(mc);
                SelfTest.report("particles: hooks " + pm.hooksForTest());
                SelfTest.report("particles: default pack sprites plain: crit " + pm.isPlainSpriteForTest(false) + ", sharpness " + pm.isPlainSpriteForTest(true));
                step = 2;
                return 10;
            }
            case 2: {
                TestDummy.spawn(mc);
                pm.refreshLibraryForTest();
                ticks = 0;
                step = 3;
                return 20;
            }
            case 3: {
                if (!pm.libraryReadyForTest() && ticks++ < 60) {
                    return 5;
                }
                SelfTest.lookAtDummy(mc);
                SelfTest.report("particles: library " + pm.describeLibraryForTest());
                index = 0;
                step = PERF_ONLY ? 90 : 10;
                return 5;
            }
            case 10: {
                step = 12;
                return ParticlesSelfTest.setUpShot(mc, pm, ParticlesSelfTest.looks(pm)[index]);
            }
            case 12: {
                pm.burst();
                step = 11;
                return ParticlesSelfTest.looks((ParticlesModule)pm)[ParticlesSelfTest.index].after;
            }
            case 11: {
                Shot[] shots = ParticlesSelfTest.looks(pm);
                ParticlesSelfTest.shot(mc, shots[ParticlesSelfTest.index].name);
                SelfTest.report(String.format(Locale.ROOT, "particles %s: %d drawn, %d glowing, %d batches, %.3f ms", shots[ParticlesSelfTest.index].name, pm.getDrawnForTest(), pm.getGlowsForTest(), pm.getBatchesForTest(), Float.valueOf(pm.getMillisForTest())));
                step = ++index < shots.length ? 10 : 20;
                return 14;
            }
            case 20: {
                ParticlesSelfTest.base(pm);
                ParticlesSelfTest.placeDummy(mc);
                step = 22;
                index = 0;
                return ParticlesSelfTest.setNight(mc, false);
            }
            case 22: {
                ParticlesSelfTest.base(pm);
                boolean off = index % 2 == 0;
                pm.setEnabled(!off);
                pm.critColor.set(ParticlesModule.ColorSource.VANILLA);
                pm.sharpColor.set(ParticlesModule.ColorSource.VANILLA);
                pm.critMultiplier.set(1.0);
                pm.sharpMultiplier.set(1.0);
                before = ParticlesSelfTest.counts(pm);
                for (int i = 0; i < 3; ++i) {
                    pm.foreignBurstForTest((Entity)TestDummy.get(), false);
                    pm.foreignBurstForTest((Entity)TestDummy.get(), true);
                }
                step = 21;
                return 3;
            }
            case 21: {
                boolean wasOff = index % 2 == 0;
                String name = (night ? "night_" : "day_") + (wasOff ? "off_pure_vanilla" : "on_vanilla_colors");
                ParticlesSelfTest.shot(mc, name);
                SelfTest.report("particles " + name + ": " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + (wasOff ? " (all 0: nothing tagged or changed)" : " (tagged, drawn by the section)"));
                pm.setEnabled(true);
                if (++index == 2) {
                    step = 22;
                    return ParticlesSelfTest.setNight(mc, true);
                }
                step = index < 4 ? 22 : 23;
                return 12;
            }
            case 23: {
                step = 30;
                return ParticlesSelfTest.setNight(mc, false);
            }
            case 30: {
                ParticlesSelfTest.enablePack(mc, true);
                step = 31;
                return 60;
            }
            case 31: {
                SelfTest.report("particles: colored pack sprites plain: crit " + pm.isPlainSpriteForTest(false) + ", sharpness " + pm.isPlainSpriteForTest(true) + " (both false expected)");
                ParticlesSelfTest.base(pm);
                pm.critColor.set(ParticlesModule.ColorSource.VANILLA);
                pm.sharpColor.set(ParticlesModule.ColorSource.VANILLA);
                pm.scale.set(1.6);
                SelfTest.lookAtDummy(mc);
                pm.burst();
                step = 32;
                return 3;
            }
            case 32: {
                ParticlesSelfTest.shot(mc, "pack_1_vanilla");
                ParticlesSelfTest.base(pm);
                pm.scale.set(1.6);
                pm.burst();
                step = 33;
                return 3;
            }
            case 33: {
                ParticlesSelfTest.shot(mc, "pack_2_native_exact_colors");
                ParticlesSelfTest.base(pm);
                pm.scale.set(1.6);
                pm.critColor.set(ParticlesModule.ColorSource.VANILLA);
                pm.sharpColor.set(ParticlesModule.ColorSource.VANILLA);
                pm.burst();
                step = 34;
                return 2;
            }
            case 34: {
                before = ParticlesSelfTest.counts(pm);
                pm.critColor.set(ParticlesModule.ColorSource.NATIVE);
                pm.sharpColor.set(ParticlesModule.ColorSource.NATIVE);
                step = 35;
                return 1;
            }
            case 35: {
                ParticlesSelfTest.shot(mc, "pack_3_switched_live_to_native");
                SelfTest.report("particles live switch: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (no new particles: the same ones recolored)");
                ParticlesSelfTest.enablePack(mc, false);
                step = 40;
                return 60;
            }
            case 40: {
                SelfTest.report("particles: library after reload " + pm.describeLibraryForTest());
                index = 0;
                step = 41;
                return 5;
            }
            case 41: {
                step = 39;
                return ParticlesSelfTest.setUpShot(mc, pm, ParticlesSelfTest.images(pm)[index]);
            }
            case 39: {
                pm.burst();
                step = 42;
                return ParticlesSelfTest.images((ParticlesModule)pm)[ParticlesSelfTest.index].after;
            }
            case 42: {
                Shot[] shots = ParticlesSelfTest.images(pm);
                ParticlesSelfTest.shot(mc, shots[ParticlesSelfTest.index].name);
                SelfTest.report(String.format(Locale.ROOT, "particles %s: %d drawn, %d glowing, %d batches, %.3f ms", shots[ParticlesSelfTest.index].name, pm.getDrawnForTest(), pm.getGlowsForTest(), pm.getBatchesForTest(), Float.valueOf(pm.getMillisForTest())));
                step = ++index < shots.length ? 41 : 38;
                return 14;
            }
            case 38: {
                step = 43;
                return ParticlesSelfTest.setNight(mc, false);
            }
            case 43: {
                ParticlesSelfTest.base(pm);
                pm.assignImagesForTest(false, "star_rgba.png");
                pm.assignImagesForTest(true, "gray_alpha.png");
                pm.scale.set(2.2);
                SelfTest.aim(mc, 0.0f, -28.0f);
                pm.burstAtForTest(p.field_70165_t, p.field_70163_u + (double)p.func_70047_e() + 1.6, p.field_70161_v + 3.0);
                step = 44;
                return 3;
            }
            case 44: {
                ParticlesSelfTest.shot(mc, "image_6_against_the_sky");
                pm.squareMode.set(ParticlesModule.SquareMode.FIT);
                ticks = 0;
                step = 45;
                return 10;
            }
            case 45: {
                if (!pm.libraryReadyForTest() && ticks++ < 60) {
                    return 5;
                }
                SelfTest.report("particles: Fit " + pm.describeLibraryForTest());
                pm.squareMode.set(ParticlesModule.SquareMode.CROP);
                ticks = 0;
                step = 46;
                return 10;
            }
            case 46: {
                if (!pm.libraryReadyForTest() && ticks++ < 60) {
                    return 5;
                }
                SelfTest.report("particles: Crop " + pm.describeLibraryForTest());
                pm.squareMode.set(ParticlesModule.SquareMode.STRETCH);
                pm.maxSize.set(128.0);
                ticks = 0;
                step = 47;
                return 10;
            }
            case 47: {
                if (!pm.libraryReadyForTest() && ticks++ < 60) {
                    return 5;
                }
                SelfTest.report("particles: Max size 128 " + pm.describeLibraryForTest());
                pm.maxSize.set(512.0);
                ticks = 0;
                step = 48;
                return 10;
            }
            case 48: {
                if (!pm.libraryReadyForTest() && ticks++ < 60) {
                    return 5;
                }
                ParticlesSelfTest.base(pm);
                pm.assignImagesForTest(false, "star_rgba.png", "square_248.png");
                pm.assignImagesForTest(true, "pixel_16.png");
                mc.func_110436_a();
                step = 49;
                return 20;
            }
            case 49: {
                SelfTest.lookAtDummy(mc);
                pm.scale.set(1.5);
                pm.burst();
                step = 50;
                return 3;
            }
            case 50: {
                ParticlesSelfTest.shot(mc, "image_7_after_resource_reload");
                SelfTest.report("particles: after F3+T " + pm.describeLibraryForTest());
                pm.deleteImageForTest("square_248.png");
                pm.burst();
                step = 51;
                return 3;
            }
            case 51: {
                ParticlesSelfTest.shot(mc, "image_8_after_delete");
                SelfTest.report("particles: after delete " + pm.describeLibraryForTest());
                new File(pm.getLibraryDirForTest(), "pixel_16.png").delete();
                pm.refreshLibraryForTest();
                pm.burst();
                step = 52;
                return 3;
            }
            case 52: {
                ParticlesSelfTest.shot(mc, "image_9_missing_file");
                SelfTest.report("particles: notice with a missing file: " + (pm.getNotice() == null ? "none" : pm.getNotice().text));
                ParticlesSelfTest.writeTestImages(mc, pm.getLibraryDirForTest());
                pm.refreshLibraryForTest();
                step = 60;
                return 20;
            }
            case 60: {
                ParticlesSelfTest.base(pm);
                pm.critMultiplier.set(1.0);
                pm.sharpMultiplier.set(1.0);
                pm.showCrit.set(false);
                before = ParticlesSelfTest.counts(pm);
                pm.burst();
                step = 61;
                return 4;
            }
            case 61: {
                SelfTest.report("particles, Show Crits off, one burst each: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (crits 0)");
                pm.showCrit.set(true);
                pm.critAmount.set(50.0);
                before = ParticlesSelfTest.counts(pm);
                for (int i = 0; i < 10; ++i) {
                    pm.burst();
                }
                step = 62;
                return 4;
            }
            case 62: {
                int[] now = ParticlesSelfTest.counts(pm);
                SelfTest.report(String.format(Locale.ROOT, "particles, Crit Amount 50%%: %d crit particles vs %d sharpness particles", now[2] - before[2], now[3] - before[3]));
                pm.critAmount.set(100.0);
                mc.field_71474_y.field_74362_aa = 2;
                before = ParticlesSelfTest.counts(pm);
                pm.burst();
                step = 63;
                return 4;
            }
            case 63: {
                SelfTest.report("particles, Minimal particles: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (particles 0)");
                pm.ignoreParticleSetting.set(true);
                before = ParticlesSelfTest.counts(pm);
                pm.burst();
                step = 64;
                return 4;
            }
            case 64: {
                SelfTest.report("particles, Minimal particles + ignore setting: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (particles shown)");
                mc.field_71474_y.field_74362_aa = 0;
                pm.ignoreParticleSetting.set(false);
                pm.critMultiplier.set(5.0);
                pm.sharpMultiplier.set(2.0);
                before = ParticlesSelfTest.counts(pm);
                pm.burst();
                step = 65;
                return 4;
            }
            case 65: {
                SelfTest.report("particles, multipliers x5 / x2, one burst each: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (bursts 5 and 2)");
                pm.critMultiplier.set(1.0);
                pm.sharpMultiplier.set(1.0);
                pm.critMultiplier.set(4.0);
                before = ParticlesSelfTest.counts(pm);
                pm.foreignBurstForTest((Entity)TestDummy.get(), false);
                step = 66;
                return 4;
            }
            case 66: {
                SelfTest.report("particles, someone else's crit burst with x4 on My hits: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (1 burst, yours 0)");
                pm.multiplierScope.set(ParticlesModule.MultiplierScope.ALL);
                before = ParticlesSelfTest.counts(pm);
                pm.foreignBurstForTest((Entity)TestDummy.get(), false);
                step = 67;
                return 4;
            }
            case 67: {
                SelfTest.report("particles, someone else's crit burst with x4 on All hits I see: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (4 bursts)");
                ParticlesSelfTest.base(pm);
                pm.critMultiplier.set(1.0);
                pm.sharpMultiplier.set(1.0);
                before = ParticlesSelfTest.counts(pm);
                p.func_71009_b((Entity)TestDummy.get());
                p.func_71047_c((Entity)TestDummy.get());
                step = 68;
                return 4;
            }
            case 68: {
                SelfTest.report("particles, Every attack, client guess: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (1 + 1 bursts, yours)");
                pm.appearOn.set(ParticlesModule.AppearOn.REAL_HITS);
                before = ParticlesSelfTest.counts(pm);
                p.func_71009_b((Entity)TestDummy.get());
                p.func_71047_c((Entity)TestDummy.get());
                step = 69;
                return 4;
            }
            case 69: {
                SelfTest.report("particles, Real hits only (" + pm.realHitsActiveForTest() + "), client guess: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (0 bursts)");
                before = ParticlesSelfTest.counts(pm);
                mc.func_147114_u().func_147279_a(new S0BPacketAnimation((Entity)TestDummy.get(), 4));
                step = 70;
                return 4;
            }
            case 70: {
                SelfTest.report("particles, Real hits only, server crit animation, not attacked: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (1 burst, not yours)");
                pm.alwaysCrit.set(true);
                pm.alwaysTargets.set(ParticlesModule.Targets.PLAYERS_AND_MOBS);
                before = ParticlesSelfTest.counts(pm);
                index = 0;
                landed = 0;
                step = 71;
                return 1;
            }
            case 71: {
                TestDummy.simulateClick(mc);
                if (TestDummy.get().field_70737_aN == 10) {
                    ++landed;
                }
                if (index == 0) {
                    mc.func_147114_u().func_147279_a(new S0BPacketAnimation((Entity)TestDummy.get(), 4));
                }
                step = ++index < 12 ? 71 : 72;
                return 1;
            }
            case 72: {
                SelfTest.report("particles, Real hits only, 12 fast clicks on the dummy (always show crits), " + landed + " landed: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (one crit burst per landed hit)");
                pm.appearOn.set(ParticlesModule.AppearOn.EVERY_ATTACK);
                before = ParticlesSelfTest.counts(pm);
                index = 0;
                step = 73;
                return 12;
            }
            case 73: {
                TestDummy.simulateClick(mc);
                step = ++index < 12 ? 73 : 74;
                return 1;
            }
            case 74: {
                SelfTest.report("particles, Every attack, 12 clicks on the dummy (always show crits): " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (12 crit bursts)");
                SelfTest.command(mc, "/summon Zombie ~1.2 ~ ~2.2 {NoAI:1,HealF:1000,Attributes:[{Name:generic.maxHealth,Base:1000}]}");
                step = 75;
                return 20;
            }
            case 75: {
                zombie = null;
                for (Entity e : mc.field_71441_e.field_72996_f) {
                    if (!(e instanceof EntityZombie) || zombie != null && !(e.func_70068_e((Entity)p) < zombie.func_70068_e((Entity)p))) continue;
                    zombie = (EntityZombie)e;
                }
                if (zombie == null) {
                    SelfTest.report("particles: no zombie to attack");
                    step = 90;
                    return 1;
                }
                ParticlesSelfTest.base(pm);
                pm.critMultiplier.set(1.0);
                pm.sharpMultiplier.set(1.0);
                pm.alwaysSharp.set(true);
                pm.alwaysTargets.set(ParticlesModule.Targets.PLAYERS_AND_MOBS);
                SelfTest.command(mc, "/effect @e[type=Zombie] 12 1000 0 true");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.0 diamond_sword 1 0 {ench:[{id:16,lvl:5}]}");
                p.field_71071_by.field_70461_c = 0;
                step = 76;
                return 10;
            }
            case 76: {
                ParticlesSelfTest.lookAt(mc, (Entity)zombie);
                before = ParticlesSelfTest.counts(pm);
                landed = 0;
                lastHurt = ParticlesSelfTest.zombie.field_70737_aN;
                index = 0;
                step = 77;
                return 2;
            }
            case 77: {
                ParticlesSelfTest.lookAt(mc, (Entity)zombie);
                ParticlesSelfTest.watchHurt((EntityLivingBase)zombie);
                if (index % 11 == 0 && index < 34) {
                    mc.field_71442_b.func_78764_a((EntityPlayer)p, (Entity)zombie);
                }
                step = ++index < 40 ? 77 : 78;
                return 1;
            }
            case 78: {
                ParticlesSelfTest.watchHurt((EntityLivingBase)zombie);
                SelfTest.report("particles, Every attack, Sharpness V sword + Always show sharpness, 4 attacks on a zombie (" + landed + " landed): " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (one sharpness burst per attack, never two)");
                p.field_71071_by.field_70461_c = 8;
                before = ParticlesSelfTest.counts(pm);
                index = 0;
                step = 79;
                return 5;
            }
            case 79: {
                ParticlesSelfTest.lookAt(mc, (Entity)zombie);
                if (index % 11 == 0 && index < 34) {
                    mc.field_71442_b.func_78764_a((EntityPlayer)p, (Entity)zombie);
                }
                step = ++index < 40 ? 79 : 80;
                return 1;
            }
            case 80: {
                SelfTest.report("particles, Every attack, bare hand + Always show sharpness, 4 attacks: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (4 sharpness bursts, yours)");
                pm.appearOn.set(ParticlesModule.AppearOn.REAL_HITS);
                p.field_71071_by.field_70461_c = 0;
                before = ParticlesSelfTest.counts(pm);
                index = 0;
                step = 81;
                return 5;
            }
            case 81: {
                ParticlesSelfTest.lookAt(mc, (Entity)zombie);
                if (index == 0) {
                    landed = 0;
                    lastHurt = ParticlesSelfTest.zombie.field_70737_aN;
                } else {
                    ParticlesSelfTest.watchHurt((EntityLivingBase)zombie);
                }
                mc.field_71442_b.func_78764_a((EntityPlayer)p, (Entity)zombie);
                step = ++index < 30 ? 81 : 82;
                return 1;
            }
            case 82: {
                ParticlesSelfTest.watchHurt((EntityLivingBase)zombie);
                SelfTest.report("particles, Real hits only, Sharpness V sword, 30 fast attacks on a zombie, " + landed + " landed: " + ParticlesSelfTest.delta(before, ParticlesSelfTest.counts(pm)) + " (one sharpness burst per landed hit)");
                SelfTest.command(mc, "/kill @e[type=Zombie]");
                SelfTest.command(mc, "/clear");
                step = 90;
                return 10;
            }
            case 90: {
                ParticlesSelfTest.base(pm);
                pm.critMultiplier.set(10.0);
                pm.sharpMultiplier.set(10.0);
                pm.scale.set(1.2);
                pm.pulseAmount.set(40.0);
                pm.spin.set(true);
                pm.flickerAmount.set(50.0);
                pm.fadeOut.set(40.0);
                pm.closeFade.set(1.0);
                pm.fullbright.set(true);
                pm.smoothFiltering.set(true);
                pm.glow.set(true);
                pm.maxGlowing.set(4000.0);
                pm.critColor.set(ParticlesModule.ColorSource.CUSTOM);
                pm.assignImagesForTest(true, "star_rgba.png", "photo.jpg", "gray_alpha.png");
                pm.setMeasuringForTest(false);
                ParticlesSelfTest.placeDummy(mc);
                phase = 0;
                index = 0;
                costs.clear();
                counts.clear();
                offCosts.clear();
                selfCosts.clear();
                maxTotal = 0;
                maxDrawn = 0;
                fpsSum = 0;
                fpsFrames = 0;
                step = 91;
                return ParticlesSelfTest.setNight(mc, true);
            }
            case 91: {
                EntityOtherPlayerMP d;
                boolean sectionOff;
                boolean bl = sectionOff = phase == 2 || phase == 4;
                if (index % 2 == 0) {
                    if (sectionOff) {
                        for (int i = 0; i < 10; ++i) {
                            pm.foreignBurstForTest((Entity)TestDummy.get(), false);
                            pm.foreignBurstForTest((Entity)TestDummy.get(), true);
                        }
                    } else {
                        pm.burst();
                    }
                }
                if (index % 4 == 0 && (d = TestDummy.get()) != null) {
                    for (int i = -1; i <= 1; ++i) {
                        int bx = (int)Math.floor(d.field_70165_t) + i * 2;
                        int by = (int)Math.floor(d.field_70163_u);
                        int bz = (int)Math.floor(d.field_70161_v) + 2;
                        SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d stone", bx, by, bz));
                        SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d air 0 destroy", bx, by, bz));
                    }
                }
                if (index > 20) {
                    int total = ParticlesSelfTest.totalParticles(mc);
                    if (phase == 1 || phase == 3) {
                        costs.add(Float.valueOf(pm.getFrameMillisForTest()));
                        counts.add(pm.getDrawnForTest());
                        maxDrawn = Math.max(maxDrawn, pm.getDrawnForTest());
                        maxTotal = Math.max(maxTotal, total);
                        fpsSum += Minecraft.func_175610_ah();
                        ++fpsFrames;
                    } else if (sectionOff) {
                        offCosts.add(Float.valueOf(pm.getFrameMillisForTest()));
                        maxTotalOff = Math.max(maxTotalOff, total);
                    } else if (phase == 5) {
                        selfCosts.add(Float.valueOf(pm.getMillisForTest()));
                    }
                }
                if (index == 50 && phase == 1) {
                    ParticlesSelfTest.shot(mc, "cost_2000_hit_particles_everything_on");
                }
                if (++index < 120) {
                    step = 91;
                    return 0;
                }
                index = 0;
                pm.setEnabled(++phase != 2 && phase != 4);
                if (phase == 5) {
                    pm.setMeasuringForTest(true);
                    pm.setProfilingForTest(true);
                }
                step = phase < 6 ? 91 : 92;
                return 30;
            }
            case 92: {
                int drawnSum = 0;
                for (int c : counts) {
                    drawnSum += c;
                }
                float onMs = ParticlesSelfTest.average(costs);
                float offMs = ParticlesSelfTest.average(offCosts);
                float self = ParticlesSelfTest.average(selfCosts);
                SelfTest.report(String.format(Locale.ROOT, "particles cost, every modifier + glow + smooth + images + multipliers x10: hit particles drawn avg %d, max %d; all particles max %d (section off: %d); whole particle pass %.3f ms on vs %.3f ms off (added %.3f ms, median %.3f vs %.3f); the section's own work %.3f ms (median %.3f, max %.3f); %d FPS avg", counts.isEmpty() ? 0 : drawnSum / counts.size(), maxDrawn, maxTotal, maxTotalOff, Float.valueOf(onMs), Float.valueOf(offMs), Float.valueOf(onMs - offMs), Float.valueOf(ParticlesSelfTest.median(costs)), Float.valueOf(ParticlesSelfTest.median(offCosts)), Float.valueOf(self), Float.valueOf(ParticlesSelfTest.median(selfCosts)), Float.valueOf(ParticlesSelfTest.max(selfCosts)), fpsFrames == 0 ? 0 : fpsSum / fpsFrames));
                SelfTest.report("particles cost, parts: " + pm.profileForTest());
                long acc = 0L;
                for (int i = 0; i < 20000; ++i) {
                    long a = System.nanoTime();
                    acc += System.nanoTime() - a;
                }
                double clockNanos = (double)acc / 20000.0;
                float corrected = Math.max(0.0f, self - (float)(clockNanos * (double)(counts.isEmpty() ? 0 : drawnSum / counts.size()) / 1000000.0));
                SelfTest.report(String.format(Locale.ROOT, "particles cost, the section's own CPU work without the timing: %.3f ms (a clock read costs %.0f ns); per hit particle %.3f us; for 2,000 hit particles about %.3f ms", Float.valueOf(corrected), clockNanos, Float.valueOf(corrected * 1000.0f / (float)Math.max(1, counts.isEmpty() ? 1 : drawnSum / counts.size())), Float.valueOf(corrected * 2000.0f / (float)Math.max(1, counts.isEmpty() ? 1 : drawnSum / counts.size()))));
                pm.setProfilingForTest(false);
                ParticlesSelfTest.base(pm);
                pm.critMultiplier.set(10.0);
                pm.sharpMultiplier.set(10.0);
                pm.setMeasuringForTest(true);
                selfCosts.clear();
                counts.clear();
                index = 0;
                step = 93;
                return 10;
            }
            case 93: {
                if (index % 2 == 0) {
                    pm.burst();
                }
                if (index > 30) {
                    selfCosts.add(Float.valueOf(pm.getMillisForTest()));
                    counts.add(pm.getDrawnForTest());
                }
                if (++index < 120) {
                    step = 93;
                    return 0;
                }
                long acc = 0L;
                for (int i = 0; i < 20000; ++i) {
                    long a = System.nanoTime();
                    acc += System.nanoTime() - a;
                }
                int drawnAvg = 0;
                for (int c : counts) {
                    drawnAvg += c;
                }
                drawnAvg = counts.isEmpty() ? 0 : drawnAvg / counts.size();
                float corrected = Math.max(0.0f, ParticlesSelfTest.average(selfCosts) - (float)((double)acc / 20000.0 * (double)drawnAvg / 1000000.0));
                SelfTest.report(String.format(Locale.ROOT, "particles cost with the defaults (Native colors): %d hit particles, the section's own CPU work %.3f ms (%.3f us per particle)", drawnAvg, Float.valueOf(corrected), Float.valueOf(corrected * 1000.0f / (float)Math.max(1, drawnAvg))));
                step = PERF_ONLY ? 103 : 100;
                return 20;
            }
            case 100: {
                ParticlesSelfTest.base(pm);
                pm.glow.set(true);
                pm.spin.set(true);
                pm.assignImagesForTest(false, "star_rgba.png");
                ParticlesSelfTest.placeDummy(mc);
                TestDummy.remove(mc, false);
                mc.field_71474_y.field_74319_N = false;
                FuriahsVisuals.instance.openMenu();
                step = 101;
                return ParticlesSelfTest.setNight(mc, false);
            }
            case 101: {
                SelfTest.screen(mc).selectModuleForTest("particles");
                SelfTest.screen(mc).expandGroupsForTest(true);
                pm.burst();
                step = 102;
                index = 0;
                return 20;
            }
            case 102: {
                pm.burst();
                ParticlesSelfTest.shot(mc, String.format(Locale.ROOT, "menu_%d", index + 1));
                SelfTest.screen(mc).scrollForTest((float)(++index) * 420.0f);
                step = index < 7 ? 102 : 103;
                return 18;
            }
            case 103: {
                mc.func_147108_a(null);
                pm.resetToDefaults();
                mc.field_71474_y.field_74319_N = false;
                return -1;
            }
        }
        return -1;
    }

    private static float average(List<Float> values) {
        float sum = 0.0f;
        for (float v : values) {
            sum += v;
        }
        return values.isEmpty() ? 0.0f : sum / (float)values.size();
    }

    private static float median(List<Float> values) {
        if (values.isEmpty()) {
            return 0.0f;
        }
        ArrayList<Float> copy = new ArrayList<Float>(values);
        Collections.sort(copy);
        return ((Float)copy.get(copy.size() / 2)).floatValue();
    }

    private static float max(List<Float> values) {
        float m = 0.0f;
        for (float v : values) {
            m = Math.max(m, v);
        }
        return m;
    }

    private static int totalParticles(Minecraft mc) {
        try {
            return Integer.parseInt(mc.field_71452_i.func_78869_b().trim());
        }
        catch (RuntimeException e) {
            return -1;
        }
    }

    private static void lookAt(Minecraft mc, Entity e) {
        EntityPlayerSP p = mc.field_71439_g;
        double dx = e.field_70165_t - p.field_70165_t;
        double dy = e.field_70163_u + (double)e.field_70131_O * 0.6 - (p.field_70163_u + (double)p.func_70047_e());
        double dz = e.field_70161_v - p.field_70161_v;
        float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float)(-(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));
        SelfTest.aim(mc, yaw, pitch);
    }

    private static void watchHurt(EntityLivingBase e) {
        if (e.field_70737_aN > lastHurt) {
            ++landed;
        }
        lastHurt = e.field_70737_aN;
    }

    private static void writeTestImages(Minecraft mc, File dir) {
        try {
            dir.mkdirs();
            for (String name : IMAGES) {
                new File(dir, name).delete();
            }
            new File(dir, "not_image.gif").delete();
            ImageIO.write((RenderedImage)ParticlesSelfTest.star(300, 200), "png", new File(dir, "star_rgba.png"));
            ImageIO.write((RenderedImage)ParticlesSelfTest.ring(248), "png", new File(dir, "square_248.png"));
            ImageIO.write((RenderedImage)ParticlesSelfTest.pixelArt(), "png", new File(dir, "pixel_16.png"));
            ImageIO.write((RenderedImage)ParticlesSelfTest.grayAlpha(96), "png", new File(dir, "gray_alpha.png"));
            ImageIO.write((RenderedImage)ParticlesSelfTest.palette(64), "png", new File(dir, "palette_trns.png"));
            ImageIO.write((RenderedImage)ParticlesSelfTest.deep(128), "png", new File(dir, "deep16.png"));
            BufferedImage photo = new BufferedImage(640, 360, 1);
            Graphics2D g = photo.createGraphics();
            g.setPaint(new GradientPaint(0.0f, 0.0f, new Color(16742936), 640.0f, 360.0f, new Color(3808511)));
            g.fillRect(0, 0, 640, 360);
            g.setColor(Color.WHITE);
            g.fillOval(220, 80, 200, 200);
            g.dispose();
            ImageIO.write((RenderedImage)photo, "jpg", new File(dir, "photo.jpg"));
            ImageIO.write((RenderedImage)new BufferedImage(5000, 8, 2), "png", new File(dir, "huge.png"));
            byte[] broken = new byte[400];
            byte[] sig = new byte[]{-119, 80, 78, 71, 13, 10, 26, 10};
            System.arraycopy(sig, 0, broken, 0, sig.length);
            for (int i = 8; i < broken.length; ++i) {
                broken[i] = (byte)(i * 37);
            }
            Files.write(new File(dir, "broken.png").toPath(), broken, new OpenOption[0]);
            ImageIO.write((RenderedImage)ParticlesSelfTest.pixelArt(), "gif", new File(dir, "pixel_art.gif"));
            Files.write(new File(dir, "notes.png").toPath(), "not a picture".getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.warn("[SelfTest] could not write the test images", (Throwable)e);
        }
    }

    private static BufferedImage star(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, 2);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float cx = (float)w / 2.0f;
        float cy = (float)h / 2.0f;
        float r = (float)Math.min(w, h) * 0.48f;
        g.setPaint(new RadialGradientPaint(cx, cy, r, new float[]{0.0f, 0.5f, 1.0f}, new Color[]{new Color(255, 240, 150, 220), new Color(255, 140, 40, 90), new Color(255, 60, 0, 0)}));
        g.fillOval((int)(cx - r), (int)(cy - r), (int)(2.0f * r), (int)(2.0f * r));
        Path2D.Float path = new Path2D.Float();
        for (int i = 0; i < 10; ++i) {
            double a = -1.5707963267948966 + (double)i * Math.PI / 5.0;
            float rr = i % 2 == 0 ? r * 0.9f : r * 0.38f;
            float px = cx + (float)Math.cos(a) * rr;
            float py = cy + (float)Math.sin(a) * rr;
            if (i == 0) {
                path.moveTo(px, py);
                continue;
            }
            path.lineTo(px, py);
        }
        path.closePath();
        g.setColor(new Color(255, 214, 60, 255));
        g.fill(path);
        g.dispose();
        return img;
    }

    private static BufferedImage ring(int size) {
        BufferedImage img = new BufferedImage(size, size, 2);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke((float)size * 0.12f));
        g.setColor(new Color(90, 255, 170, 230));
        g.drawOval(size / 6, size / 6, size * 2 / 3, size * 2 / 3);
        g.dispose();
        return img;
    }

    private static BufferedImage pixelArt() {
        String[] rows = new String[]{"..............##", ".............#w#", "............#w#.", "...........#w#..", "..........#w#...", ".........#w#....", "........#w#.....", ".......#w#......", "..#...#w#.......", "..##.#w#........", "...##w#.........", "....##..........", "...#oo#.........", "..#o#.##........", ".#o#............", "##.............."};
        BufferedImage img = new BufferedImage(16, 16, 2);
        for (int y = 0; y < 16; ++y) {
            for (int x = 0; x < 16; ++x) {
                char c = rows[y].charAt(x);
                int argb = c == '#' ? -14999750 : (c == 'w' ? -6297345 : (c == 'o' ? -4889315 : 0));
                img.setRGB(x, y, argb);
            }
        }
        return img;
    }

    private static BufferedImage grayAlpha(int size) {
        ComponentColorModel cm = new ComponentColorModel(ColorSpace.getInstance(1003), new int[]{8, 8}, true, false, 3, 0);
        WritableRaster raster = cm.createCompatibleWritableRaster(size, size);
        int[] px = new int[2];
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                double d = Math.hypot((double)x - (double)size / 2.0 + 0.5, (double)y - (double)size / 2.0 + 0.5) / ((double)size / 2.0);
                px[0] = (int)(200.0 + 55.0 * (1.0 - Math.min(1.0, d)));
                px[1] = (int)(255.0 * Math.max(0.0, 1.0 - d * d));
                raster.setPixel(x, y, px);
            }
        }
        return new BufferedImage(cm, raster, false, null);
    }

    private static BufferedImage palette(int size) {
        byte[] r = new byte[16];
        byte[] g = new byte[16];
        byte[] b = new byte[16];
        byte[] a = new byte[16];
        for (int i = 1; i < 16; ++i) {
            Color c = Color.getHSBColor((float)i / 15.0f, 0.9f, 1.0f);
            r[i] = (byte)c.getRed();
            g[i] = (byte)c.getGreen();
            b[i] = (byte)c.getBlue();
            a[i] = (byte)(i % 2 == 0 ? 255 : 128);
        }
        IndexColorModel icm = new IndexColorModel(8, 16, r, g, b, a);
        BufferedImage img = new BufferedImage(size, size, 13, icm);
        WritableRaster raster = img.getRaster();
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                double d = Math.hypot((double)x - (double)size / 2.0 + 0.5, (double)y - (double)size / 2.0 + 0.5);
                int ringIndex = d < (double)size / 2.0 ? 1 + (int)(d / 4.0) % 15 : 0;
                raster.setSample(x, y, 0, ringIndex);
            }
        }
        return img;
    }

    private static BufferedImage deep(int size) {
        ComponentColorModel cm = new ComponentColorModel(ColorSpace.getInstance(1000), new int[]{16, 16, 16, 16}, true, false, 3, 1);
        WritableRaster raster = cm.createCompatibleWritableRaster(size, size);
        int[] px = new int[4];
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                double d = (Math.abs((double)x - (double)size / 2.0 + 0.5) + Math.abs((double)y - (double)size / 2.0 + 0.5)) / ((double)size / 2.0);
                px[0] = (int)(65535.0 * (0.3 + 0.7 * (double)x / (double)size));
                px[1] = 22937;
                px[2] = (int)(65535.0 * (1.0 - 0.6 * (double)y / (double)size));
                px[3] = (int)(65535.0 * Math.max(0.0, Math.min(1.0, (1.0 - d) * 3.0)));
                raster.setPixel(x, y, px);
            }
        }
        return new BufferedImage(cm, raster, false, null);
    }

    private static void writeTestPack(Minecraft mc) {
        File dir = new File(mc.field_71412_D, "resourcepacks/furiah-particles-test");
        File png = new File(dir, "assets/minecraft/textures/particle/particles.png");
        try (InputStream in = mc.func_110438_M().field_110620_b.func_110590_a(new ResourceLocation("textures/particle/particles.png"));){
            BufferedImage src = ImageIO.read(in);
            BufferedImage img = new BufferedImage(src.getWidth(), src.getHeight(), 2);
            Graphics2D g = img.createGraphics();
            g.drawImage((Image)src, 0, 0, null);
            g.dispose();
            int cell = img.getWidth() / 16;
            for (int sprite = 65; sprite <= 66; ++sprite) {
                int x0 = sprite % 16 * cell;
                int y0 = sprite / 16 * cell;
                for (int y = 0; y < cell; ++y) {
                    for (int x = 0; x < cell; ++x) {
                        int c = img.getRGB(x0 + x, y0 + y);
                        int a = c >>> 24;
                        if (a == 0) continue;
                        float t = (float)x / (float)Math.max(1, cell - 1);
                        Color col = sprite == 65 ? Color.getHSBColor(0.0f + 0.15f * t, 1.0f, 1.0f) : Color.getHSBColor(0.6f + 0.25f * t, 0.9f, 1.0f);
                        img.setRGB(x0 + x, y0 + y, a << 24 | col.getRGB() & 0xFFFFFF);
                    }
                }
            }
            png.getParentFile().mkdirs();
            ImageIO.write((RenderedImage)img, "png", png);
            Files.write(new File(dir, "pack.mcmeta").toPath(), "{\"pack\": {\"pack_format\": 1, \"description\": \"Furiah's Visuals particles test\"}}".getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (IOException | RuntimeException e) {
            FuriahsVisuals.LOG.warn("[SelfTest] could not write the particles test pack", (Throwable)e);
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
                SelfTest.report("particles: the test resource pack was not found");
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

    static {
        costs = new ArrayList<Float>();
        offCosts = new ArrayList<Float>();
        selfCosts = new ArrayList<Float>();
        counts = new ArrayList<Integer>();
    }

    private static final class Shot {
        final String name;
        final Runnable setup;
        final boolean night;
        final int after;

        Shot(String name, boolean night, int after, Runnable setup) {
            this.name = name;
            this.night = night;
            this.after = after;
            this.setup = setup;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.world.World
 *  net.minecraftforge.client.event.RenderWorldLastEvent
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.fx.Breeze;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.fx.kit.CardArt;
import com.furiah.visuals.fx.kit.Cards;
import com.furiah.visuals.fx.kit.Chains;
import com.furiah.visuals.fx.kit.Clockwork;
import com.furiah.visuals.fx.kit.Comic;
import com.furiah.visuals.fx.kit.Glass;
import com.furiah.visuals.fx.kit.Glitch;
import com.furiah.visuals.fx.kit.Halftone;
import com.furiah.visuals.fx.kit.Ink;
import com.furiah.visuals.fx.kit.KitTextures;
import com.furiah.visuals.fx.kit.Liquid;
import com.furiah.visuals.fx.kit.Paper;
import com.furiah.visuals.fx.kit.Smoke;
import com.furiah.visuals.fx.kit.Surface;
import com.furiah.visuals.fx.kit.Vines;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.pass.FxPasses;
import com.furiah.visuals.fx.pass.PassItem;
import com.furiah.visuals.fx.trail.GroundCache;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.render.PoseSnapshot;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Silhouette;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.look.BodyLook;
import com.furiah.visuals.render.look.BodyLookShader;
import com.furiah.visuals.render.look.LookTextures;
import com.furiah.visuals.render.look.Portrait;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Matcaps;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.Setting;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

final class FxSelfTest {
    private static int step;
    private static PassBoard passes;
    private static ToonBoard toon;
    private static Probe probe;
    private static final double SPOT_X = 0.5;
    private static final double SPOT_Y = 4.0;
    private static final double SPOT_Z = 0.5;
    private static KitsBoardB kitsB;
    private static KitsBoard kits;
    private static KitsBoardC kitsC;
    private static KitsBoardD kitsD;
    private static LooksBoard looks;
    private static int slotBefore;

    private FxSelfTest() {
    }

    static int step(Minecraft mc) {
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/time set 6000");
                SelfTest.command(mc, "/weather clear");
                SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 0 8", 0.5, 4.0, 0.5));
                return 20;
            }
            case 1: {
                SelfTest.buildBackdrop(mc);
                Matcaps.paintAllForTest();
                FxSelfTest.look(mc, 0.0f, 8.0f);
                passes = new PassBoard();
                FxPasses.testSubmitter = passes;
                probe = new Probe();
                MinecraftForge.EVENT_BUS.register((Object)probe);
                return 20;
            }
            case 2: {
                mc.field_71456_v.func_146158_b().func_146231_a();
                probe.request(passes.points());
                return 6;
            }
            case 3: {
                SelfTest.screenshot(mc, "fx_passes");
                SelfTest.report("fx: the passes: " + passes.describe(probe));
                SelfTest.command(mc, "/fill -1 4 1 2 7 1 stone");
                mc.field_71456_v.func_146158_b().func_146231_a();
                return 10;
            }
            case 4: {
                mc.field_71456_v.func_146158_b().func_146231_a();
                probe.request(passes.points());
                return 6;
            }
            case 5: {
                SelfTest.screenshot(mc, "fx_passes_wall");
                SelfTest.report("fx: behind a wall: " + passes.describeWall(probe));
                SelfTest.command(mc, "/fill -1 4 1 2 7 1 air");
                mc.field_71456_v.func_146158_b().func_146231_a();
                FxPasses.testSubmitter = null;
                passes = null;
                return 10;
            }
            case 6: {
                toon = new ToonBoard();
                MinecraftForge.EVENT_BUS.register((Object)toon);
                return 15;
            }
            case 7: {
                SelfTest.screenshot(mc, "fx_toon_shader");
                SelfTest.report("fx: Toon and outlines with " + MeshBatch.stateForTest() + " (rows: Custom Toon red with outlines, Custom Toon blue with boiling outlines, Gold with outlines; a cube, a sphere, a link, a tall box)");
                return 4;
            }
            case 8: {
                SelfTest.screenshot(mc, "fx_toon_boil");
                MeshBatch.forceFallbackForTest(true);
                return 10;
            }
            case 9: {
                SelfTest.screenshot(mc, "fx_toon_fallback");
                SelfTest.report("fx: Toon and outlines with " + MeshBatch.stateForTest());
                MeshBatch.forceFallbackForTest(null);
                OptiFineCompat.shadersForTest(true);
                return 10;
            }
            case 10: {
                SelfTest.screenshot(mc, "fx_toon_shaderpack");
                SelfTest.report("fx: Toon and outlines with " + MeshBatch.stateForTest());
                OptiFineCompat.shadersForTest(null);
                MinecraftForge.EVENT_BUS.unregister((Object)toon);
                toon = null;
                MinecraftForge.EVENT_BUS.unregister((Object)probe);
                probe = null;
                return 5;
            }
            case 11: {
                for (String id : new String[]{"hit_effect", "kill_effects", "landing_impact", "trails"}) {
                    SelfTest.report("fx: " + id + ": " + FxSelfTest.settingsOf(id));
                }
                SelfTest.report(String.format(Locale.ROOT, "fx: near the camera: fade %.2f at 0.3 blocks, %.2f at 0.8, %.2f at 1.5; a dark part at 90%%: %.2f at 1.0 blocks, %.2f at 2.5", Float.valueOf(FxSelfTest.nearFade(0.3)), Float.valueOf(FxSelfTest.nearFade(0.8)), Float.valueOf(FxSelfTest.nearFade(1.5)), Float.valueOf(FxSelfTest.nearDark(1.0)), Float.valueOf(FxSelfTest.nearDark(2.5))));
                return 5;
            }
            case 12: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 15;
            }
            case 13: {
                SelfTest.screen(mc).selectModuleForTest("hit_effect");
                return 15;
            }
            case 14: {
                SelfTest.screen(mc).expandGroupsForTest(true);
                return 5;
            }
            case 15: {
                SelfTest.screen(mc).revealSettingForTest("keepVisible");
                return 15;
            }
            case 16: {
                SelfTest.screenshot(mc, "fx_menu_hit_advanced");
                SelfTest.screen(mc).selectModuleForTest("trails");
                return 15;
            }
            case 17: {
                SelfTest.screen(mc).expandGroupsForTest(true);
                return 5;
            }
            case 18: {
                SelfTest.screen(mc).revealSettingForTest("matchLighting");
                return 15;
            }
            case 19: {
                SelfTest.screenshot(mc, "fx_menu_trails_advanced");
                SelfTest.screen(mc).expandGroupsForTest(false);
                mc.func_147108_a(null);
                return 5;
            }
            case 20: {
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.chest iron_chestplate");
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.feet golden_boots");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.8 diamond_sword");
                slotBefore = mc.field_71439_g.field_71071_by.field_70461_c;
                mc.field_71439_g.field_71071_by.field_70461_c = 8;
                FxSelfTest.look(mc, 0.0f, 10.0f);
                return 10;
            }
            case 21: {
                looks = new LooksBoard(mc);
                FxPasses.testSubmitter = looks;
                return 40;
            }
            case 22: {
                mc.field_71456_v.func_146158_b().func_146231_a();
                SelfTest.screenshot(mc, "fx_looks");
                FxSelfTest.dumpLooks(mc);
                SelfTest.report("fx: the looks (" + LookTextures.stateForTest() + "), left to right: skin, gold, ink, sketch, glass, paper, shadow, toon, glitch; armor, the cape and the sword in each");
                FxSelfTest.looks.sweep = 0.5f;
                return 6;
            }
            case 23: {
                SelfTest.screenshot(mc, "fx_looks_sweep_shader");
                SelfTest.report("fx: sweeps half way with " + BodyLookShader.stateForTest() + " (from the skin: ink and chrome from the feet up, glass, shadow and sketch from the head down, toon and paper out from the chest)");
                BodyLookShader.forceFallbackForTest(true);
                return 6;
            }
            case 24: {
                SelfTest.screenshot(mc, "fx_looks_sweep_fallback");
                SelfTest.report("fx: sweeps half way with " + BodyLookShader.stateForTest() + " (a crossfade)");
                BodyLookShader.forceFallbackForTest(false);
                FxSelfTest.looks.sweep = -1.0f;
                FxSelfTest.looks.portrait = true;
                return 10;
            }
            case 25: {
                SelfTest.screenshot(mc, "fx_portrait");
                try {
                    BufferedImage p = Portrait.readForTest(looks.portraitTexture);
                    if (p != null) {
                        ImageIO.write((RenderedImage)p, "png", new File(mc.field_71412_D, "screenshots/furiah-selftest/look_portrait.png"));
                    }
                }
                catch (IOException p) {
                    // empty catch block
                }
                SelfTest.report(String.format(Locale.ROOT, "fx: a portrait (512 x 768, the copy's front, its pose, transparent round it): drawn in %.2f ms, shown as a card in front of the row", Float.valueOf(Portrait.lastMillisForTest())));
                FxSelfTest.looks.portrait = false;
                FxSelfTest.looks.glitch = true;
                return 6;
            }
            case 26: {
                SelfTest.screenshot(mc, "fx_glitch_silhouette");
                SelfTest.report("fx: the silhouette's Glitch look (two copies in the channels' colors, split apart, and bands jumping sideways)");
                FxPasses.testSubmitter = null;
                looks = null;
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.chest air");
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.feet air");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.8 air");
                mc.field_71439_g.field_71071_by.field_70461_c = slotBefore;
                SelfTest.command(mc, "/setblock -3 4 4 stone_slab");
                SelfTest.command(mc, "/setblock -4 4 4 stone");
                return 5;
            }
            case 27: {
                SelfTest.report("fx: chain physics: " + KitsBoard.ropeNumbers());
                FxSelfTest.look(mc, 0.0f, 24.0f);
                kits = new KitsBoard();
                FxPasses.testSubmitter = kits;
                return 20;
            }
            case 28: {
                mc.field_71456_v.func_146158_b().func_146231_a();
                SelfTest.screenshot(mc, "fx_kits");
                SelfTest.report("fx: the kits: links along a curve and a padlock (gold), a chain hanging and swinging (iron), gears of 8, 12, 16 and 24 teeth meshing, a spring and a dial with ticks, numerals and a hand ticking round (brass), the ink shapes (blots, rays, droplets) on the ground, a vine along the ground with thorns and two roses, one withering, and a vine creeping over the floor, a slab and a block");
                SelfTest.report(String.format(Locale.ROOT, "fx: the creeping vine: %d of 24 points on the ground, its end %.2f above the floor (expected 1.00, on the block) %s", FxSelfTest.kits.creeperPoints, FxSelfTest.kits.creeperTop - 4.0, FxSelfTest.kits.creeperPoints == 24 && Math.abs(FxSelfTest.kits.creeperTop - 4.0 - 1.0) < 0.01 ? "OK" : "CHECK"));
                FxSelfTest.kits.loosen = true;
                return 30;
            }
            case 29: {
                SelfTest.screenshot(mc, "fx_kits_fallen");
                SelfTest.report("fx: the hanging chain let go: " + kits.ropeState());
                FxPasses.testSubmitter = null;
                kits = null;
                SelfTest.command(mc, "/setblock -3 4 4 air");
                SelfTest.command(mc, "/setblock -4 4 4 air");
                return 5;
            }
            case 30: {
                SelfTest.report("fx: " + KitsBoardB.curlNumbers());
                SelfTest.report("fx: glitch bursts at 6 a second: " + new Glitch.Bursts().countForTest(6.0, false) + "; " + new Glitch.Bursts().countForTest(6.0, true));
                FxSelfTest.look(mc, 0.0f, 10.0f);
                CardArt.paintAllForTest();
                kitsB = new KitsBoardB();
                FxSelfTest.kitsB.hideBurning = true;
                FxPasses.testSubmitter = kitsB;
                probe = new Probe();
                MinecraftForge.EVENT_BUS.register((Object)probe);
                return 30;
            }
            case 31: {
                mc.field_71456_v.func_146158_b().func_146231_a();
                probe.request(kitsB.probePoints());
                return 4;
            }
            case 32: {
                kitsB.background(probe);
                FxSelfTest.kitsB.hideBurning = false;
                probe.request(kitsB.probePoints());
                return 4;
            }
            case 33: {
                SelfTest.screenshot(mc, "fx_kits_b");
                SelfTest.report("fx: the kits B: cards (gold foil; face, back, mid-flip, and one burning away from its edges), balloons (spiky with POW! and action lines, cloud, round) with halftone dots, puffs with outlines at 50, 100 and 200 %, a glitch plane (split frame, scanlines, blocks, pixel sort, glyphs), smoke in a curl flow with mist, cracks and embers");
                SelfTest.report("fx: the burn half way (" + Cards.burnWorks() + "): " + kitsB.describeBurn(probe, false));
                SelfTest.report("fx: comic: halftone " + Halftone.stateForTest() + "; " + Comic.stateForTest());
                SelfTest.report("fx: kit textures: " + KitTextures.stateForTest());
                float[] w = Breeze.at(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.0, mc.field_71439_g.field_70161_v, false, new float[3]);
                AmbienceModule amb = FuriahsVisuals.instance.getAmbience();
                SelfTest.report(String.format(Locale.ROOT, "fx: the new styles' wind here (Ambience %s): %.2f, %.2f, %.2f blocks a second (%.2f; the gentle breeze while Ambience is off: about %.2f)", amb != null && amb.isEnabled() ? "on" : "off", Float.valueOf(w[0]), Float.valueOf(w[1]), Float.valueOf(w[2]), Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]), Float.valueOf(0.55f)));
                FxSelfTest.kitsB.burn = 1.0f;
                probe.request(kitsB.probePoints());
                return 4;
            }
            case 34: {
                SelfTest.report("fx: the burn all the way: " + kitsB.describeBurn(probe, true));
                FxSelfTest.kitsB.burn = 0.55f;
                Halftone.forceFallbackForTest(true);
                OptiFineCompat.shadersForTest(true);
                return 8;
            }
            case 35: {
                SelfTest.screenshot(mc, "fx_kits_b_fallback");
                SelfTest.report("fx: the kits B without shaders: halftone " + Halftone.stateForTest() + " (the dots printed in), the burn " + (Cards.burnWorks() ? "with holes (WRONG)" : "as a fade (no holes under a shader pack)"));
                Halftone.forceFallbackForTest(false);
                OptiFineCompat.shadersForTest(null);
                MinecraftForge.EVENT_BUS.unregister((Object)probe);
                probe = null;
                FxPasses.testSubmitter = null;
                kitsB = null;
                return 5;
            }
            case 36: {
                SelfTest.report("fx: " + KitsBoardC.voronoiNumbers());
                FxSelfTest.look(mc, 0.0f, 12.0f);
                kitsC = new KitsBoardC();
                FxPasses.testSubmitter = kitsC;
                return 40;
            }
            case 37: {
                mc.field_71456_v.func_146158_b().func_146231_a();
                SelfTest.screenshot(mc, "fx_kits_c");
                SelfTest.report("fx: the kits C: a chrome field of three drops merging, a mirror disc and a puddle (flattened balls), eight small fields in a row (the farthest past the six a frame), a Voronoi medallion and an arched Voronoi window in the Cathedral set with lead and light, a rose window's cells falling as shards");
                SelfTest.report("fx: liquid: " + Liquid.stateForTest() + "; the row, nearest first: " + kitsC.rowModes() + String.format(Locale.ROOT, "; the three drops meshed in %.3f ms (%d points, %d triangles)", FxSelfTest.kitsC.meshMillis, FxSelfTest.kitsC.drops.lastPoints, FxSelfTest.kitsC.drops.lastTriangles));
                FxSelfTest.kitsC.swap = true;
                return 10;
            }
            case 38: {
                SelfTest.screenshot(mc, "fx_kits_c_swapped");
                SelfTest.report("fx: liquid with the row turned round (the far ones now near): " + Liquid.stateForTest() + "; the row as before: " + kitsC.rowModes() + " (meshed before and now seventh or more: R, its last mesh)");
                FxPasses.testSubmitter = null;
                kitsC = null;
                return 5;
            }
            case 39: {
                SelfTest.report("fx: " + KitsBoardD.paperNumbers());
                SelfTest.report("fx: " + KitsBoardD.flutterNumbers());
                SelfTest.command(mc, "/setblock -1 4 2 stone_slab");
                SelfTest.command(mc, "/setblock -2 4 2 stone");
                FxSelfTest.look(mc, 0.0f, 22.0f);
                return 5;
            }
            case 40: {
                kitsD = new KitsBoardD(mc);
                FxPasses.testSubmitter = kitsD;
                return 40;
            }
            case 41: {
                mc.field_71456_v.func_146158_b().func_146231_a();
                SelfTest.screenshot(mc, "fx_kits_d");
                SelfTest.report("fx: the kits D: the paper shapes folding and unfolding (crane, plane, star, heart, boat, confetti) in the Pastel set with their fibers, pop-up cutouts standing up (tree, flower, star, heart), paper fluttering down and settling, an ink blot lying over a block, a slab and the floor");
                SelfTest.report("fx: the ground decal: " + kitsD.decalNumbers());
                FxPasses.testSubmitter = null;
                kitsD = null;
                SelfTest.command(mc, "/setblock -1 4 2 air");
                SelfTest.command(mc, "/setblock -2 4 2 air");
                return 5;
            }
        }
        return -1;
    }

    private static void dumpLooks(Minecraft mc) {
        BodyProxy.Look l = new BodyProxy.Look();
        ResourceLocation skin = mc.field_71439_g.func_110306_p();
        int[] size = new int[2];
        File dir = new File(mc.field_71412_D, "screenshots/furiah-selftest");
        StringBuilder made = new StringBuilder();
        for (BodyLook k : BodyLook.values()) {
            if (!k.derived()) continue;
            int[] p = (int[])l.params.clone();
            p[0] = 0;
            int[] px = LookTextures.paintForTest(skin, k, p, size);
            if (px == null) continue;
            try {
                BufferedImage img = new BufferedImage(size[0], size[1], 2);
                img.setRGB(0, 0, size[0], size[1], px, 0, size[0]);
                ImageIO.write((RenderedImage)img, "png", new File(dir, "look_" + k.name().toLowerCase(Locale.ROOT) + ".png"));
                made.append(k.name().toLowerCase(Locale.ROOT)).append(' ');
            }
            catch (IOException e) {
                made.append(k.name()).append(" (not written) ");
            }
        }
        SelfTest.report("fx: the looks' textures from your skin written: " + made);
    }

    private static void look(Minecraft mc, float yaw, float pitch) {
        SelfTest.stopFlying(mc);
        SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.3f %.3f %.3f %.2f %.2f", 0.5, 4.0, 0.5, Float.valueOf(yaw), Float.valueOf(pitch)));
        SelfTest.aim(mc, yaw, pitch);
        mc.field_71456_v.func_146158_b().func_146231_a();
    }

    private static String settingsOf(String id) {
        Module m = FuriahsVisuals.instance.getModules().get(id);
        StringBuilder b = new StringBuilder();
        for (String key : new String[]{"matchLighting", "minBrightness", "nightVisibility", "keepVisible", "keepVisible.opacity"}) {
            Setting s = FxSelfTest.find(m, key);
            if (s == null) continue;
            b.append(key).append(' ').append(s.toJson()).append(s.getGroup() != null ? " (" + s.getGroup() + ")" : "").append(", ");
        }
        Setting sig = FxSelfTest.find(m, "signatureColors");
        b.append("Use signature colors ").append(sig == null ? "missing" : (sig.isVisible() ? "shows" : "hidden (no signature)"));
        Module.StartingLooks looks = m.startingLooks();
        b.append(", Starting looks ").append(looks == null ? "the usual" : (looks.withPage() ? "the page's and the style's own (" + looks.targets().size() + " of its own)" : "its own (" + looks.targets().size() + ")"));
        return b.toString();
    }

    private static Setting find(Module m, String id) {
        for (Setting s : m.getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        return null;
    }

    private static float nearFade(double d) {
        Camera c = new Camera();
        c.forwardZ = 1.0;
        return NearCamera.fade(c, 0.0, 0.0, d);
    }

    private static float nearDark(double d) {
        Camera c = new Camera();
        c.forwardZ = 1.0;
        return NearCamera.dark(c, 0.0, 0.0, d, 0.9f);
    }

    static final class ToonBoard {
        private final Camera cam = new Camera();

        ToonBoard() {
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @SubscribeEvent
        public void onRender(RenderWorldLastEvent event) {
            Minecraft mc = Minecraft.func_71410_x();
            RenderManager rm = mc.func_175598_ae();
            Textures.ensureLoaded();
            RenderState.begin();
            try {
                this.cam.captureWorld();
                Vfx.setCamera(this.cam);
                FxPasses.state(FxPass.SOLID);
                for (int row = 0; row < 3; ++row) {
                    Finish f;
                    Material m = row == 2 ? Material.GOLD : Material.CUSTOM;
                    Finish finish = f = row == 2 ? Finish.METALLIC : Finish.TOON;
                    int color = row == 0 ? -1689274 : (row == 1 ? -13668371 : -1);
                    MeshBatch.begin(m, f, 1.0f, 0.0f, -1, true, true);
                    MeshBatch.outline(-15658735, 2.0f, row == 1 ? 0.6f : 0.0f, 10.0f);
                    block9: for (int col = 0; col < 4; ++col) {
                        double cx = 1.55 - (double)col * 0.7 - rm.field_78730_l;
                        double cy = 6.3 - (double)row * 0.62 - rm.field_78731_m;
                        double cz = 3.9 - rm.field_78728_n;
                        switch (col) {
                            case 0: {
                                ToonBoard.box(cx, cy, cz, 0.2, 0.2, 0.2, color);
                                continue block9;
                            }
                            case 1: {
                                ToonBoard.sphere(cx, cy, cz, 0.22, color);
                                continue block9;
                            }
                            case 2: {
                                ToonBoard.link(cx, cy, cz, color);
                                continue block9;
                            }
                            default: {
                                ToonBoard.box(cx, cy, cz, 0.1, 0.26, 0.14, color);
                            }
                        }
                    }
                    MeshBatch.end();
                }
            }
            finally {
                RenderState.end();
            }
        }

        static void box(double cx, double cy, double cz, double hx, double hy, double hz, int color) {
            int b;
            int v = b = MeshBatch.stage(24);
            for (int axis = 0; axis < 3; ++axis) {
                for (int sign = -1; sign <= 1; sign += 2) {
                    double nx = axis == 0 ? (double)sign : 0.0;
                    double ny = axis == 1 ? (double)sign : 0.0;
                    double nz = axis == 2 ? (double)sign : 0.0;
                    for (int k = 0; k < 4; ++k) {
                        double z;
                        double y;
                        double x;
                        double w;
                        double u = k == 1 || k == 2 ? 1.0 : -1.0;
                        double d = w = k >= 2 ? 1.0 : -1.0;
                        if (axis == 0) {
                            x = (double)sign * hx;
                            y = u * hy;
                            z = w * hz;
                        } else if (axis == 1) {
                            x = u * hx;
                            y = (double)sign * hy;
                            z = w * hz;
                        } else {
                            x = u * hx;
                            y = w * hy;
                            z = (double)sign * hz;
                        }
                        MeshBatch.vertex(v++, cx + x, cy + y, cz + z, nx, ny, nz, color, 0.4f);
                    }
                    int f = v - 4;
                    MeshBatch.quad(f, f + 1, f + 2, f + 3);
                }
            }
        }

        static void sphere(double cx, double cy, double cz, double r, int color) {
            int a;
            int lat = 14;
            int lon = 24;
            int base = MeshBatch.stage((lat + 1) * (lon + 1));
            for (a = 0; a <= lat; ++a) {
                double th = Math.PI * (double)a / (double)lat;
                for (int b = 0; b <= lon; ++b) {
                    double ph = Math.PI * 2 * (double)b / (double)lon;
                    double nx = Math.sin(th) * Math.cos(ph);
                    double ny = Math.cos(th);
                    double nz = Math.sin(th) * Math.sin(ph);
                    MeshBatch.vertex(base + a * (lon + 1) + b, cx + nx * r, cy + ny * r, cz + nz * r, nx, ny, nz, color, 0.4f);
                }
            }
            for (a = 0; a < lat; ++a) {
                for (int b = 0; b < lon; ++b) {
                    int i = base + a * (lon + 1) + b;
                    MeshBatch.quad(i, i + lon + 1, i + lon + 2, i + 1);
                }
            }
        }

        static void link(double cx, double cy, double cz, int color) {
            int i;
            int segs = 24;
            int sides = 10;
            double r = 0.045;
            double ax = 0.12;
            double ay = 0.2;
            int base = MeshBatch.stage((segs + 1) * (sides + 1));
            for (i = 0; i <= segs; ++i) {
                double t = Math.PI * 2 * (double)i / (double)segs;
                double px = ax * Math.cos(t);
                double py = ay * Math.sin(t);
                double tx = -ax * Math.sin(t);
                double ty = ay * Math.cos(t);
                double tl = Math.sqrt(tx * tx + ty * ty);
                double ox = ty /= tl;
                double oy = -(tx /= tl);
                for (int j = 0; j <= sides; ++j) {
                    double s = Math.PI * 2 * (double)j / (double)sides;
                    double nx = ox * Math.cos(s);
                    double ny = oy * Math.cos(s);
                    double nz = Math.sin(s);
                    MeshBatch.vertex(base + i * (sides + 1) + j, cx + px + nx * r, cy + py + ny * r, cz + nz * r, nx, ny, nz, color, 0.4f);
                }
            }
            for (i = 0; i < segs; ++i) {
                for (int j = 0; j < sides; ++j) {
                    int a = base + i * (sides + 1) + j;
                    MeshBatch.quad(a, a + sides + 1, a + sides + 2, a + 1);
                }
            }
        }
    }

    static final class Probe {
        private double[][] points;
        private final int[] colors = new int[8];
        private final ByteBuffer pixel = BufferUtils.createByteBuffer((int)4);

        Probe() {
        }

        void request(double[][] points) {
            this.points = points;
        }

        int color(int i) {
            return this.colors[i];
        }

        @SubscribeEvent(priority=EventPriority.LOW)
        public void onRender(RenderWorldLastEvent event) {
            if (this.points == null) {
                return;
            }
            Minecraft mc = Minecraft.func_71410_x();
            RenderManager rm = mc.func_175598_ae();
            Camera c = new Camera();
            c.captureWorld();
            int w = mc.field_71443_c;
            int h = mc.field_71440_d;
            double scale = c.projectionScaleY > 0.1 ? c.projectionScaleY : 1.428;
            for (int i = 0; i < this.points.length && i < this.colors.length; ++i) {
                double x = this.points[i][0] - rm.field_78730_l - c.posX;
                double y = this.points[i][1] - rm.field_78731_m - c.posY;
                double z = this.points[i][2] - rm.field_78728_n - c.posZ;
                double d = x * c.forwardX + y * c.forwardY + z * c.forwardZ;
                double sx = (x * c.rightX + y * c.rightY + z * c.rightZ) / d * scale * (double)h / (double)w;
                double sy = (x * c.upX + y * c.upY + z * c.upZ) / d * scale;
                int px = (int)Math.round((sx + 1.0) / 2.0 * (double)w);
                int py = (int)Math.round((sy + 1.0) / 2.0 * (double)h);
                this.pixel.clear();
                GL11.glReadPixels((int)Math.max(0, Math.min(w - 1, px)), (int)Math.max(0, Math.min(h - 1, py)), (int)1, (int)1, (int)6408, (int)5121, (ByteBuffer)this.pixel);
                this.colors[i] = 0xFF000000 | (this.pixel.get(0) & 0xFF) << 16 | (this.pixel.get(1) & 0xFF) << 8 | this.pixel.get(2) & 0xFF;
            }
            this.points = null;
        }
    }

    static final class PassBoard
    implements Runnable {
        static final double[] CUBE = new double[]{0.5, 5.55, 2.6};
        static final double[] PANE = new double[]{1.05, 5.55, 3.3};
        static final double[] PUFF = new double[]{0.96, 5.55, 2.1};
        static final double[] GLOW = new double[]{0.5, 5.75, 3.8};
        private final Item cube = new Item(FxPass.SOLID, CUBE);
        private final Item pane = new Item(FxPass.TRANSLUCENT, PANE);
        private final Item puff = new Item(FxPass.TRANSLUCENT, PUFF);
        private final Item glow = new Item(FxPass.GLOW, GLOW);

        PassBoard() {
        }

        @Override
        public void run() {
            FxPasses.submit(this.glow, null);
            FxPasses.submit(this.pane, null);
            FxPasses.submit(this.cube, null);
            FxPasses.submit(this.puff, null);
        }

        double[][] points() {
            return new double[][]{CUBE, {GLOW[0], GLOW[1] + 0.5, GLOW[2]}, PUFF, {PANE[0] + 0.4, PANE[1] + 0.42, PANE[2]}};
        }

        String describe(Probe p) {
            int cube = p.color(0);
            int glow = p.color(1);
            int puff = p.color(2);
            int glass = p.color(3);
            boolean cubeOk = PassBoard.red(cube) > PassBoard.blue(cube) + 30 && PassBoard.green(cube) > PassBoard.blue(cube);
            boolean glowOk = PassBoard.green(glow) > 150 && PassBoard.blue(glow) > 150;
            boolean puffOk = PassBoard.sum(puff) < PassBoard.sum(glass) - 40;
            boolean glassOk = PassBoard.blue(glass) > PassBoard.red(glass) + 20;
            return String.format(Locale.ROOT, "the cube over the glow %s %s (gold: the solid hides the glow behind it), the glow above it %s %s (cyan light), the dark puff over the glass %s %s (darker than the glass alone: sorted in front), the glass alone %s %s (blue); translucent order %s", PassBoard.hex(cube), cubeOk ? "OK" : "CHECK", PassBoard.hex(glow), glowOk ? "OK" : "CHECK", PassBoard.hex(puff), puffOk ? "OK" : "CHECK", PassBoard.hex(glass), glassOk ? "OK" : "CHECK", this.translucentOrder());
        }

        private static int red(int c) {
            return c >> 16 & 0xFF;
        }

        private static int green(int c) {
            return c >> 8 & 0xFF;
        }

        private static int blue(int c) {
            return c & 0xFF;
        }

        private static int sum(int c) {
            return PassBoard.red(c) + PassBoard.green(c) + PassBoard.blue(c);
        }

        String describeWall(Probe p) {
            return String.format(Locale.ROOT, "the four spots %s %s %s %s (expected the wall's grey stone everywhere: nothing through it)", PassBoard.hex(p.color(0)), PassBoard.hex(p.color(1)), PassBoard.hex(p.color(2)), PassBoard.hex(p.color(3)));
        }

        private String translucentOrder() {
            return this.pane.drawnAt < this.puff.drawnAt ? "glass then puff (far to near)" : "puff then glass (WRONG)";
        }

        private static String hex(int c) {
            return String.format(Locale.ROOT, "#%06X", c & 0xFFFFFF);
        }

        final class Item
        implements PassItem {
            final FxPass pass;
            final double[] at;
            long drawnAt;

            Item(FxPass pass, double[] at) {
                this.pass = pass;
                this.at = at;
            }

            @Override
            public int passes() {
                return this.pass.bit();
            }

            @Override
            public double passDistanceSq() {
                Camera c = FxPasses.camera();
                RenderManager rm = Minecraft.func_71410_x().func_175598_ae();
                return c.distanceSq(this.at[0] - rm.field_78730_l, this.at[1] - rm.field_78731_m, this.at[2] - rm.field_78728_n);
            }

            @Override
            public void drawPass(FxPass p) {
                this.drawnAt = System.nanoTime();
                RenderManager rm = Minecraft.func_71410_x().func_175598_ae();
                double x = this.at[0] - rm.field_78730_l;
                double y = this.at[1] - rm.field_78731_m;
                double z = this.at[2] - rm.field_78728_n;
                if (this == PassBoard.this.cube) {
                    MeshBatch.begin(Material.GOLD, Finish.METALLIC, 1.0f, 0.2f, -1, true, true);
                    ToonBoard.box(x, y, z, 0.3, 0.3, 0.3, -1);
                    MeshBatch.end();
                } else if (this == PassBoard.this.pane) {
                    Vfx.quadUV(Textures.WHITE, x - 0.45, y - 0.45, z, 0.0, 0.0, -1943315239, x + 0.45, y - 0.45, z, 1.0, 0.0, -1943315239, x + 0.45, y + 0.45, z, 1.0, 1.0, -1943315239, x - 0.45, y + 0.45, z, 0.0, 1.0, -1943315239);
                } else if (this == PassBoard.this.puff) {
                    Vfx.quadUV(Textures.WHITE, x - 0.18, y - 0.18, z, 0.0, 0.0, -1340074984, x + 0.18, y - 0.18, z, 1.0, 0.0, -1340074984, x + 0.18, y + 0.18, z, 1.0, 1.0, -1340074984, x - 0.18, y + 0.18, z, 0.0, 1.0, -1340074984);
                } else {
                    Vfx.quadUV(Textures.WHITE, x - 0.6, y - 0.6, z, 0.0, 0.0, -12525313, x + 0.6, y - 0.6, z, 1.0, 0.0, -12525313, x + 0.6, y + 0.6, z, 1.0, 1.0, -12525313, x - 0.6, y + 0.6, z, 0.0, 1.0, -12525313);
                }
            }
        }
    }

    static final class LooksBoard
    implements Runnable,
    PassItem {
        private static final BodyLook[] ROW = BodyLook.values();
        private final BodyProxy.Snapshot snap = new BodyProxy.Snapshot();
        private final BodyProxy.Part[] parts = BodyProxy.newParts();
        private final BodyProxy.Look look = new BodyProxy.Look();
        private final Silhouette.Look silhouette = new Silhouette.Look();
        float sweep = -1.0f;
        boolean portrait;
        boolean glitch;
        private int portraitTexture = -1;

        LooksBoard(Minecraft mc) {
            this.snap.capture((EntityPlayer)mc.field_71439_g, 1.0f);
        }

        @Override
        public void run() {
            FxPasses.submit(this, null);
        }

        @Override
        public int passes() {
            return FxPass.SOLID.bit() | FxPass.GLOW.bit();
        }

        @Override
        public double passDistanceSq() {
            return 16.0;
        }

        @Override
        public void drawPass(FxPass pass) {
            RenderManager rm = Minecraft.func_71410_x().func_175598_ae();
            if (pass == FxPass.GLOW) {
                if (this.glitch) {
                    this.silhouette.reset();
                    this.silhouette.fill = 0.45f;
                    this.silhouette.rim = 0.8f;
                    this.silhouette.inflate = 0.4f;
                    PoseSnapshot pose = new PoseSnapshot().copy(this.snap.pose);
                    this.place(pose, 4);
                    Silhouette.drawGlitch(pose, rm.field_78730_l, rm.field_78731_m, rm.field_78728_n, this.silhouette, -54314, -16718337, 0.06, 0.0, 0.0, 6, 7, 0.14f, 0.9f, true);
                }
                return;
            }
            for (int i = 0; i < ROW.length; ++i) {
                this.place(this.snap.pose, i);
                BodyProxy.rest(this.snap, this.parts);
                this.look.reset();
                this.look.lightmap = false;
                BodyLook kind = ROW[i];
                if (this.sweep >= 0.0f && kind != BodyLook.SKIN) {
                    this.look.kind = BodyLook.SKIN;
                    this.look.sweepTo = kind;
                    this.look.sweep = this.sweep;
                    this.look.sweepOX = this.snap.pose.x;
                    this.look.sweepOY = this.snap.pose.y;
                    this.look.sweepOZ = this.snap.pose.z;
                    this.look.sweepSpan = 1.95f;
                    this.look.sweepEdgeColor = -11654;
                    switch (i % 3) {
                        case 0: {
                            this.look.sweepMode = 0;
                            break;
                        }
                        case 1: {
                            this.look.sweepMode = 1;
                            break;
                        }
                        default: {
                            this.look.sweepMode = 2;
                            this.look.sweepOY = this.snap.pose.y + 1.1;
                            this.look.sweepSpan = 1.0f;
                            break;
                        }
                    }
                } else {
                    this.look.kind = kind;
                }
                this.look.material = kind == BodyLook.MATERIAL && this.sweep >= 0.0f ? Material.CHROME : Material.GOLD;
                this.look.glint = 0.5f;
                this.look.glitchX = 0.05;
                this.look.slices = 6;
                this.look.sliceSeed = 11;
                this.look.now = GameClock.nanos();
                BodyProxy.draw(this.snap, this.parts, this.look, rm.field_78730_l, rm.field_78731_m, rm.field_78728_n);
                Vfx.flush();
                RenderState.translucent(true);
            }
            if (this.portrait) {
                this.place(this.snap.pose, 4);
                BodyProxy.rest(this.snap, this.parts);
                this.look.reset();
                if (this.portraitTexture < 0) {
                    this.portraitTexture = Portrait.capture(this.snap, this.parts, this.look, this.snap.pose.x, this.snap.pose.y, this.snap.pose.z, this.snap.pose.bodyYaw);
                }
                if (this.portraitTexture >= 0) {
                    double x = 0.5 - rm.field_78730_l;
                    double y = 4.6 - rm.field_78731_m;
                    double z = 2.9 - rm.field_78728_n;
                    RenderState.translucent(false);
                    Vfx.quadUV(this.portraitTexture, x + 0.5, y, z, 0.0, 0.0, -1, x - 0.5, y, z, 1.0, 0.0, -1, x - 0.5, y + 1.5, z, 1.0, 1.0, -1, x + 0.5, y + 1.5, z, 0.0, 1.0, -1);
                    Vfx.flush();
                }
            }
        }

        private void place(PoseSnapshot pose, int i) {
            pose.x = 4.1 - (double)i * 0.9;
            pose.y = 4.0;
            pose.z = 4.5;
            pose.bodyYaw = 180.0f;
            pose.netHeadYaw = 0.0f;
            pose.headPitch = 0.0f;
            pose.limbSwingAmount = 0.0f;
            pose.swingProgress = 0.0f;
        }
    }

    static final class KitsBoardD
    implements Runnable,
    PassItem {
        private static final Paper.Shape[] SHAPES = new Paper.Shape[]{Paper.CRANE, Paper.PLANE, Paper.STAR, Paper.HEART, Paper.BOAT, Paper.CONFETTI};
        private static final int FLUTTERS = 10;
        private static final Surface FLOOR = new Surface(){

            @Override
            public double at(double x, double y, double z) {
                return 4.0;
            }
        };
        private final Paper.Pose pose = new Paper.Pose();
        private final Paper.Flutter[] flutter = new Paper.Flutter[10];
        private final double[] landedAt = new double[10];
        private final Terrain.HeightField field;
        private final FxFrame frame = new FxFrame();
        private final Random random = new Random(5L);
        private final long start;
        private long last = this.start = System.nanoTime();

        KitsBoardD(Minecraft mc) {
            this.field = Terrain.HeightField.sample((World)mc.field_71441_e, -1.0, 4.0, 2.5, 1.5, 2);
            for (int k = 0; k < 10; ++k) {
                this.flutter[k] = new Paper.Flutter();
                this.spawn(k, -0.25 * (double)k);
            }
        }

        private void spawn(int k, double age) {
            this.flutter[k].start(2.8 + this.random.nextDouble() * 0.5, 7.0, 3.7 + this.random.nextDouble() * 0.6, (this.random.nextDouble() - 0.5) * 0.6, 0.0, (this.random.nextDouble() - 0.5) * 0.6, this.random.nextFloat() * 6.28f, 0.45f, (this.random.nextDouble() - 0.5) * 3.0);
            this.flutter[k].age = age;
            this.landedAt[k] = -1.0;
        }

        static String paperNumbers() {
            StringBuilder b = new StringBuilder("paper shapes:");
            boolean ok = true;
            for (Paper.Shape s : SHAPES) {
                int bad = Paper.degenerateFacetsForTest(s);
                ok &= bad == 0;
                b.append(String.format(Locale.ROOT, " %s %d points, %d facets%s;", s.name, s.points(), Paper.facetsForTest(s), bad > 0 ? " (" + bad + " flat or broken)" : ""));
            }
            return b.append(ok ? " every facet sound (OK)" : " (CHECK)").toString();
        }

        static String flutterNumbers() {
            Random r = new Random(3L);
            Paper.Flutter f = new Paper.Flutter();
            Surface ground = new Surface(){

                @Override
                public double at(double x, double y, double z) {
                    return 0.0;
                }
            };
            int landed = 0;
            double time = 0.0;
            double drift = 0.0;
            for (int i = 0; i < 20; ++i) {
                double t;
                f.start(0.0, 3.0, 0.0, (r.nextDouble() - 0.5) * 0.6, 0.0, (r.nextDouble() - 0.5) * 0.6, r.nextFloat() * 6.28f, 0.45f, 1.0);
                for (t = 0.0; !f.landed && t < 15.0; t += 0.016666666666666666) {
                    f.step(0.016666666666666666, ground, 0.0, 0.0, 0.0);
                }
                if (!f.landed) continue;
                ++landed;
                time += t;
                drift += Math.sqrt(f.x * f.x + f.z * f.z);
            }
            double mean = landed > 0 ? time / (double)landed : 0.0;
            return String.format(Locale.ROOT, "paper flutter: %d of 20 landed, taking %.2f s on average from three blocks (a stone takes 0.78 s), drifting %.2f blocks (%s)", landed, mean, landed > 0 ? drift / (double)landed : 0.0, landed == 20 && mean > 1.5 ? "OK" : "CHECK");
        }

        String decalNumbers() {
            double stone = Ground.y(this.field, -1.5, 2.5) - 4.0;
            double slab = Ground.y(this.field, -0.5, 2.5) - 4.0;
            double floor = Ground.y(this.field, -1.0, 1.8) - 4.0;
            boolean ok = Math.abs(stone - 1.012) < 0.005 && Math.abs(slab - 0.512) < 0.005 && Math.abs(floor - 0.012) < 0.005;
            return String.format(Locale.ROOT, "over the block %.3f, the slab %.3f, the floor %.3f above the floor (expected 1.012, 0.512, 0.012: a hair above each) %s", stone, slab, floor, ok ? "OK" : "CHECK");
        }

        @Override
        public void run() {
            FxPasses.submit(this, null);
        }

        @Override
        public int passes() {
            return FxPass.SOLID.bit() | FxPass.TRANSLUCENT.bit();
        }

        @Override
        public double passDistanceSq() {
            return 12.0;
        }

        @Override
        public void drawPass(FxPass pass) {
            RenderManager rm = Minecraft.func_71410_x().func_175598_ae();
            double vx = rm.field_78730_l;
            double vy = rm.field_78731_m;
            double vz = rm.field_78728_n;
            long now = System.nanoTime();
            double t = (double)(now - this.start) / 1.0E9;
            if (pass == FxPass.SOLID) {
                double dt = Math.min(0.1, (double)(now - this.last) / 1.0E9);
                this.last = now;
                for (int k = 0; k < 10; ++k) {
                    this.flutter[k].step(dt, FLOOR, 0.0, 0.0, 0.0);
                    if (this.flutter[k].landed && this.landedAt[k] < 0.0) {
                        this.landedAt[k] = t;
                        continue;
                    }
                    if (!(this.landedAt[k] >= 0.0) || !(t - this.landedAt[k] > 1.2)) continue;
                    this.spawn(k, 0.0);
                }
                MeshBatch.begin(Material.CUSTOM, Finish.MATTE, 1.0f, 0.08f, -1, false, true);
                this.shapes(vx, vy, vz, t, false);
                this.flutters(vx, vy, vz, false);
                MeshBatch.end();
                RenderState.decal(true);
                this.shapes(vx, vy, vz, t, true);
                this.flutters(vx, vy, vz, true);
                Vfx.flush();
                RenderState.decal(false);
                return;
            }
            for (int k = 0; k < 4; ++k) {
                double cyc = (t * 0.5 + (double)k * 0.12) % 2.0;
                double stand = Easing.smoothstep(0.0f, 0.5f, (float)cyc) * (1.0f - Easing.smoothstep(1.4f, 1.9f, (float)cyc));
                Paper.popup(k, 2.1 - (double)k * 0.6 - vx, 4.005 - vy, 2.9 - vz, 0.0, -1.0, 0.45, 0.6, stand, Paper.PASTEL_SET[k]);
            }
            this.frame.viewX = vx;
            this.frame.viewY = vy;
            this.frame.viewZ = vz;
            RenderState.decal(true);
            int tex = Ink.shapes();
            Ground.decal(this.frame, this.field, tex, 0.0f, 0.0f, 0.16666667f, 1.0f, -1.0, 2.5, 0.9, 0.3, -434891756, 12);
            Vfx.flush();
            RenderState.decal(false);
        }

        private void shapes(double vx, double vy, double vz, double t, boolean fibers) {
            for (int k = 0; k < SHAPES.length; ++k) {
                double yaw = t * 0.6 + (double)k;
                double tilt = Math.toRadians(-55.0);
                double f0x = Math.cos(yaw);
                double f0z = Math.sin(yaw);
                double ux = 0.0;
                double uy = Math.cos(tilt);
                double uz = Math.sin(tilt);
                this.pose.x = 2.5 - (double)k * 0.8 - vx;
                this.pose.y = 5.7 - vy;
                this.pose.z = 4.0 - vz;
                this.pose.fx = f0x;
                this.pose.fy = 0.0;
                this.pose.fz = f0z;
                double d = ux * f0x + uz * f0z;
                double ul = Math.sqrt((ux -= f0x * d) * ux + uy * uy + (uz -= f0z * d) * uz);
                this.pose.ux = ux / ul;
                this.pose.uy = uy / ul;
                this.pose.uz = uz / ul;
                this.pose.rx = this.pose.fy * this.pose.uz - this.pose.fz * this.pose.uy;
                this.pose.ry = this.pose.fz * this.pose.ux - this.pose.fx * this.pose.uz;
                this.pose.rz = this.pose.fx * this.pose.uy - this.pose.fy * this.pose.ux;
                this.pose.scale = 0.22;
                this.pose.fold = 0.5 + 0.5 * Math.sin(t * 1.1 + (double)k * 0.9);
                this.pose.flap = k == 0 ? 0.5 * Math.sin(t * 7.0) : 0.0;
                int col = Paper.PASTEL_SET[k % Paper.PASTEL_SET.length];
                if (fibers) {
                    Paper.fibers(SHAPES[k], this.pose, 0x8C000000 | ColorUtil.shade(col, 0.55f) & 0xFFFFFF);
                    continue;
                }
                Paper.facets(SHAPES[k], this.pose, col);
            }
        }

        private void flutters(double vx, double vy, double vz, boolean fibers) {
            for (int k = 0; k < 10; ++k) {
                this.flutter[k].pose(this.pose, (k & 1) == 0 ? 0.09 : 0.07, 1.0);
                this.pose.x -= vx;
                this.pose.y -= vy;
                this.pose.z -= vz;
                Paper.Shape s = (k & 1) == 0 ? Paper.CONFETTI : Paper.STAR;
                int col = Paper.PASTEL_SET[k % Paper.PASTEL_SET.length];
                if (fibers) {
                    Paper.fibers(s, this.pose, Integer.MIN_VALUE | ColorUtil.shade(col, 0.55f) & 0xFFFFFF);
                    continue;
                }
                Paper.facets(s, this.pose, col);
            }
        }
    }

    static final class KitsBoardC
    implements Runnable,
    PassItem {
        private static final int ROW = 8;
        final Liquid.Field drops = new Liquid.Field(8);
        private final Liquid.Field disc = new Liquid.Field(2);
        private final Liquid.Field puddle = new Liquid.Field(6);
        private final Liquid.Field[] row = new Liquid.Field[8];
        private final Glass.Cells medallion = Glass.voronoi(24, 7L, 0);
        private final Glass.Cells arch = Glass.voronoi(18, 11L, 1);
        private final Glass.Pane pane = new Glass.Pane();
        private final double[] su = new double[64];
        private final double[] sv = new double[64];
        private final long start = System.nanoTime();
        boolean swap;
        double meshMillis;

        KitsBoardC() {
            for (int k = 0; k < 8; ++k) {
                this.row[k] = new Liquid.Field(2);
            }
        }

        static String voronoiNumbers() {
            StringBuilder b = new StringBuilder("glass: Voronoi patterns: ");
            for (int shape = 0; shape < 2; ++shape) {
                Glass.Cells c = Glass.voronoi(shape == 0 ? 24 : 18, shape == 0 ? 7L : 11L, shape);
                double sum = 0.0;
                int small = 0;
                for (int i = 0; i < c.n; ++i) {
                    double a = 0.0;
                    for (int k = 0; k < c.count[i]; ++k) {
                        int p = c.start[i] + k;
                        int q = c.start[i] + (k + 1) % c.count[i];
                        a += c.u[p] * c.v[q] - c.u[q] * c.v[p];
                    }
                    a = Math.abs(a) * 0.5;
                    sum += a;
                    if (!(a < 0.002)) continue;
                    ++small;
                }
                double want = Glass.outlineArea(shape);
                b.append(String.format(Locale.ROOT, "%s %d cells, their areas %.4f of the outline's %.4f%s (%s); ", shape == 0 ? "circle" : "arch", c.n, sum, want, small > 0 ? ", " + small + " slivers" : "", Math.abs(sum - want) < 1.0E-6 * Math.max(1.0, want) && small == 0 ? "OK" : "CHECK"));
            }
            return b.toString();
        }

        String rowModes() {
            StringBuilder b = new StringBuilder();
            for (int k = 0; k < 8; ++k) {
                int m = this.row[k].lastMode;
                b.append((char)(m == 0 ? 77 : (m == 1 ? 82 : (m == 2 ? 83 : 45))));
            }
            return b.toString();
        }

        @Override
        public void run() {
            FxPasses.submit(this, null);
        }

        @Override
        public int passes() {
            return 7;
        }

        @Override
        public double passDistanceSq() {
            return 12.0;
        }

        @Override
        public void drawPass(FxPass pass) {
            RenderManager rm = Minecraft.func_71410_x().func_175598_ae();
            double vx = rm.field_78730_l;
            double vy = rm.field_78731_m;
            double vz = rm.field_78728_n;
            double t = (double)(System.nanoTime() - this.start) / 1.0E9;
            Camera cam = Vfx.camera();
            if (pass == FxPass.SOLID) {
                this.liquids(cam, vx, vy, vz, t);
                MeshBatch.begin(Material.CUSTOM, Finish.MATTE, 1.0f, 0.06f, -1, true, true);
                Clockwork.ring(1.7 - vx, 6.0 - vy, 4.5 - vz, 0.0, 0.0, -1.0, 1.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.44, 0.49, 0.03, 48, -7436419, 0.0f);
                MeshBatch.end();
                return;
            }
            if (pass == FxPass.TRANSLUCENT) {
                RenderState.decal(true);
                this.glassPane(this.medallion, 1.7 - vx, 6.0 - vy, 4.5 - vz, 0.45, 0, 0.0);
                this.glassPane(this.arch, 0.3 - vx, 6.0 - vy, 4.5 - vz, 0.42, 0, 0.0);
                this.glassPane(Glass.rose(), -1.1 - vx, 6.0 - vy, 4.5 - vz, 0.4, 1, t);
                Vfx.flush();
                RenderState.decal(false);
                return;
            }
            double mx = 1.7 - vx;
            double my = 6.0 - vy;
            double mz = 4.5 - vz;
            for (int k = 0; k < 4; ++k) {
                double a = Math.PI * (0.25 + 0.5 * (double)k / 3.0);
                double px = mx - Math.cos(a) * 0.3;
                double py = my + Math.sin(a) * 0.3 - 0.3;
                double pz = mz;
                double ex = px - Math.cos(a) * 0.25;
                double ey = 4.02 - vy;
                double ez = pz - 0.9;
                int col = Glass.CATHEDRAL_SET[k];
                Glass.shaft(cam, px, py, pz, ex, ey, ez, 0.08, 0.45, ColorUtil.mulAlpha(col, 0.45f));
                Glass.patch(ex, ey + 0.015, ez, 0.42f, ColorUtil.mulAlpha(col, 0.35f));
                double q = (t * 0.15 + (double)k * 0.25) % 1.0;
                Vfx.sprite(Textures.SPARK, px + (ex - px) * q, py + (ey - py) * q, pz + (ez - pz) * q, 0.03f, 0.0f, -1325403432);
            }
        }

        private void liquids(Camera cam, double vx, double vy, double vz, double t) {
            MeshBatch.begin(Material.CHROME, Finish.METALLIC, 1.0f, 0.24f, -1, true, true);
            double cx = 2.1 - vx;
            double cy = 5.0 - vy;
            double cz = 3.9 - vz;
            this.drops.begin(2.0);
            for (int i = 0; i < 3; ++i) {
                double a = t * 1.3 + (double)i * 2.094;
                this.drops.ball(cx + Math.cos(a) * 0.22, cy + Math.sin(a * 0.7) * 0.06, cz + Math.sin(a) * 0.22, 0.13, 1.0, -Math.sin(a), 0.0, Math.cos(a), 0.85);
            }
            long t0 = System.nanoTime();
            this.drops.mesh(0.03, cx, cy, cz, cam.distanceSq(cx, cy, cz), 1.0f, -1, null);
            double ms = (double)(System.nanoTime() - t0) / 1000000.0;
            this.meshMillis = this.meshMillis == 0.0 ? ms : this.meshMillis * 0.9 + ms * 0.1;
            double dx = 1.1 - vx;
            double dy = 4.9 - vy;
            double dz = 3.9 - vz;
            this.disc.begin(2.0);
            this.disc.ball(dx, dy, dz, 0.28, 1.0, 0.0, 1.0, 0.0, 3.5);
            this.disc.mesh(0.025, dx, dy, dz, cam.distanceSq(dx, dy, dz), 1.0f, -1, null);
            double px = 0.0 - vx;
            double py = 4.03 - vy;
            double pz = 3.5 - vz;
            this.puddle.begin(2.2);
            for (int i = 0; i < 4; ++i) {
                double a = (double)i * 1.7 + 0.3 * Math.sin(t + (double)i);
                this.puddle.ball(px + Math.cos(a) * 0.18, py, pz + Math.sin(a) * 0.12, 0.16, 1.0, 0.0, 1.0, 0.0, 4.0);
            }
            this.puddle.mesh(0.025, px, py, pz, cam.distanceSq(px, py, pz), 1.0f, -1, null);
            for (int k = 0; k < 8; ++k) {
                int place = this.swap ? 7 - k : k;
                double rx = -0.8 - (double)place * 0.32 - vx;
                double ry = 4.5 - vy;
                double rz = 3.5 + (double)place * 0.8 - vz;
                this.row[k].begin(2.0);
                for (int i = 0; i < 2; ++i) {
                    double a = t * 2.0 + (double)i * Math.PI + (double)k;
                    this.row[k].ball(rx + Math.cos(a) * 0.07, ry, rz + Math.sin(a) * 0.07, 0.07, 1.0, 0.0, 1.0, 0.0, 1.0);
                }
                this.row[k].mesh(0.025, rx, ry, rz, cam.distanceSq(rx, ry, rz), 1.0f, -1, null);
            }
            MeshBatch.end();
        }

        private void glassPane(Glass.Cells c, double x, double y, double z, double scale, int falling, double t) {
            this.pane.ox = x;
            this.pane.oy = y;
            this.pane.oz = z;
            this.pane.rx = -1.0;
            this.pane.ry = 0.0;
            this.pane.rz = 0.0;
            this.pane.ux = 0.0;
            this.pane.uy = 1.0;
            this.pane.uz = 0.0;
            this.pane.nx = 0.0;
            this.pane.ny = 0.0;
            this.pane.nz = -1.0;
            this.pane.scale = scale;
            for (int i = 0; i < c.n; ++i) {
                double f = 0.0;
                if (falling == 1) {
                    double loop = t % 3.0;
                    double at = 0.6 + (1.0 - Math.min(1.0, c.rad[i])) * 0.9 + 0.1 * (double)(i * 7 % 5);
                    f = Math.max(0.0, Math.min(1.0, (loop - at) / 0.9));
                }
                this.pane.offX = 0.0;
                this.pane.offY = -1.5 * f * f;
                this.pane.offZ = -0.25 * f;
                int n = Glass.shard(c, i, f * 2.5 * (double)((i & 1) == 0 ? 1 : -1), 1.0, c.cu[i], c.cv[i], this.su, this.sv);
                float a = (float)(1.0 - Math.max(0.0, f - 0.6) / 0.4);
                int base = Glass.CATHEDRAL_SET[c.color[i] & 3];
                int mid = ColorUtil.mulAlpha(ColorUtil.lerp(base, -1, 0.22f), 0.85f * a);
                int edge = ColorUtil.mulAlpha(ColorUtil.shade(base, 0.78f), 0.85f * a);
                Glass.glass(this.pane, this.su, this.sv, n, c.cu[i], c.cv[i], mid, edge);
                Glass.lead(this.pane, this.su, this.sv, n, 0.028, ColorUtil.mulAlpha(-15066594, a));
            }
            this.pane.offZ = 0.0;
            this.pane.offY = 0.0;
            this.pane.offX = 0.0;
        }
    }

    static final class KitsBoard
    implements Runnable,
    PassItem {
        private static final Surface FLOOR = new Surface(){

            @Override
            public double at(double x, double y, double z) {
                return 4.0;
            }
        };
        private final GroundCache groundCache = new GroundCache();
        private final Surface world = new Surface(){

            @Override
            public double at(double x, double y, double z) {
                return groundCache.surface((World)Minecraft.func_71410_x().field_71441_e, x, y, z, 1.2, 1.2);
            }
        };
        private final Vines creeper = new Vines(24);
        int creeperPoints;
        double creeperTop;
        private static final double DIAL_X = -1.05;
        private static final double DIAL_Y = 4.95;
        private static final double DIAL_Z = 3.9;
        private static final double DIAL_R = 0.3;
        private final int[] dialColors = new int[48];
        private final Chains.Rope rope = new Chains.Rope();
        private final Vines vine = new Vines(40);
        private final long start;
        private long last = this.start = System.nanoTime();
        boolean loosen;
        private boolean loosened;

        KitsBoard() {
            this.rope.reset(18, 0.1, 2.1, 6.0, 3.5, 1.0, 0.0, 0.0);
            this.rope.pin(0, true, 2.1, 6.0, 3.5);
        }

        static String ropeNumbers() {
            StringBuilder b = new StringBuilder();
            double[] endX = new double[3];
            double[] endY = new double[3];
            int[] fps = new int[]{30, 60, 240};
            double worst = 0.0;
            for (int k = 0; k < 3; ++k) {
                Chains.Rope r = new Chains.Rope();
                r.reset(18, 0.1, 0.0, 2.0, 0.0, 1.0, 0.0, 0.0);
                r.pin(0, true, 0.0, 2.0, 0.0);
                double peak = 0.0;
                for (int i = 0; i < fps[k] * 3; ++i) {
                    r.step(1.0 / (double)fps[k], null);
                    peak = Math.max(peak, r.stretchForTest());
                }
                endX[k] = r.x(17);
                endY[k] = r.y(17);
                worst = Math.max(worst, peak);
                b.append(String.format(Locale.ROOT, "%d FPS: the end at (%.3f, %.3f), stretch at most %.4f; ", fps[k], endX[k], endY[k], peak));
            }
            double diff = Math.max(Math.hypot(endX[0] - endX[1], endY[0] - endY[1]), Math.hypot(endX[2] - endX[1], endY[2] - endY[1]));
            b.append(String.format(Locale.ROOT, "the end's place differs by at most %.4f blocks between frame rates (%s)", diff, diff < 0.02 && worst < 0.01 ? "OK" : "CHECK"));
            return b.toString();
        }

        String ropeState() {
            double low = 9.0;
            for (int i = 0; i < this.rope.count(); ++i) {
                low = Math.min(low, this.rope.y(i) - 4.0);
            }
            return String.format(Locale.ROOT, "%d links, the lowest %.3f above the ground (expected about a link's thickness)", this.rope.count(), low);
        }

        @Override
        public void run() {
            FxPasses.submit(this, null);
        }

        @Override
        public int passes() {
            return FxPass.SOLID.bit() | FxPass.TRANSLUCENT.bit();
        }

        @Override
        public double passDistanceSq() {
            return 9.0;
        }

        @Override
        public void drawPass(FxPass pass) {
            RenderManager rm = Minecraft.func_71410_x().func_175598_ae();
            double vx = rm.field_78730_l;
            double vy = rm.field_78731_m;
            double vz = rm.field_78728_n;
            long now = System.nanoTime();
            double t = (double)(now - this.start) / 1.0E9;
            if (pass == FxPass.TRANSLUCENT) {
                RenderState.decal(true);
                int tex = Ink.shapes();
                for (int i = 0; i < 6; ++i) {
                    Ink.quad(tex, i, 6, 2.4 - (double)i * 0.75 - vx, 4.01 - vy, 2.5 - vz, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.7, 0.7, 0.0f, -434891756);
                }
                Vfx.flush();
                RenderState.decal(false);
                return;
            }
            MeshBatch.begin(Material.GOLD, Finish.METALLIC, 1.0f, 0.16f, -1, true, true);
            int n = 14;
            for (int i = 0; i < n; ++i) {
                double a0 = (double)i / (double)n;
                double a1 = (double)(i + 1) / (double)n;
                double x0 = -0.7 + a0 * 1.6;
                double y0 = 5.7 + Math.sin(a0 * 6.0) * 0.12;
                double x1 = -0.7 + a1 * 1.6;
                double y1 = 5.7 + Math.sin(a1 * 6.0) * 0.12;
                Chains.linkBetween(x0 - vx, y0 - vy, 3.7 - vz, x1 - vx, y1 - vy, 3.7 - vz, 0.0, 0.0, 1.0, (i & 1) == 1, 0.16, -1, (float)Math.max(0.0, Math.cos(t * 2.0 + (double)i * 0.4)) * 0.8f);
            }
            Chains.padlock(-0.95 - vx, 5.62 - vy, 3.7 - vz, 0.0, 0.0, -1.0, 0.0, 1.0, 0.0, 0.18, 0.5 + 0.5 * Math.sin(t * 1.5), -1, 0.3f);
            MeshBatch.end();
            float dt = (float)Math.min(0.1, (double)(now - this.last) / 1.0E9);
            this.last = now;
            if (this.loosen && !this.loosened) {
                this.loosened = true;
                this.rope.pin(0, false, 0.0, 0.0, 0.0);
                this.rope.loosen(6);
                this.rope.loosen(12);
                for (int i = 0; i < this.rope.count(); ++i) {
                    this.rope.push(i, (double)(i - 9) * 0.15, 1.2, 0.4);
                }
            }
            if (!this.loosened) {
                this.rope.pin(0, true, 2.1, 6.0, 3.5);
            }
            this.rope.step(dt, FLOOR);
            MeshBatch.begin(Material.IRON, Finish.METALLIC, 1.0f, 0.16f, -1, true, true);
            for (int i = 1; i < this.rope.count(); ++i) {
                Chains.linkBetween(this.rope.x(i - 1) - vx, this.rope.y(i - 1) - vy, this.rope.z(i - 1) - vz, this.rope.x(i) - vx, this.rope.y(i) - vy, this.rope.z(i) - vz, 0.0, 0.0, 1.0, (i & 1) == 1, 0.1388888888888889, -1, 0.0f);
            }
            MeshBatch.end();
            MeshBatch.begin(Material.BRASS, Finish.METALLIC, 1.0f, 0.16f, -1, true, true);
            int[] teeth = new int[]{8, 12, 16, 24};
            double drive = Clockwork.ratchet(t, 0.5, Math.toRadians(15.0), false);
            double x = 1.4;
            double turn = drive;
            double module = 0.022;
            double towards = Clockwork.angleOf(0.0, 0.0, -1.0, -1.0, 0.0, 0.0);
            for (int k = 0; k < 4; ++k) {
                double r = Clockwork.tipRadius(module, teeth[k]);
                if (k > 0) {
                    x -= Clockwork.meshDistance(module, teeth[k - 1], teeth[k]);
                    turn = Clockwork.meshed(turn, teeth[k - 1], teeth[k], towards);
                }
                Clockwork.gear(x - vx, 4.95 - vy, 3.9 - vz, 0.0, 0.0, -1.0, r, 0.05, turn, teeth[k], teeth[k] >= 16 ? 5 : 0, -1, 0.2f);
            }
            double squeeze = 0.12 + 0.05 * Math.sin(t * 4.0);
            Clockwork.spring(2.0 - vx, 4.7 - vy, 3.9 - vz, 2.0 - vx, 4.7 + squeeze * 3.0 - vy, 3.9 - vz, 0.05, 0.012, 7, -1, 0.0f);
            double dx = -1.05 - vx;
            double dy = 4.95 - vy;
            double dz = 3.9 - vz;
            Arrays.fill(this.dialColors, -1);
            Clockwork.band(dx, dy, dz, 0.0, 1.0, 0.0, -1.0, 0.0, 0.0, 0.0, 0.0, -1.0, 0.15, 0.3, 0.025, this.dialColors, 1);
            Clockwork.band(dx, dy, dz, 0.0, 1.0, 0.0, -1.0, 0.0, 0.0, 0.0, 0.0, -1.0, 0.291, 0.03, 0.05, this.dialColors, 1);
            double hour = Clockwork.ratchet(t, 0.5, 0.5235987755982988, false);
            Clockwork.hand(dx, dy, dz - 0.0125, 0.0, 0.0, -1.0, -Math.sin(hour), Math.cos(hour), 0.0, 0.216, 0.03, 0.012, -1, 0.3f);
            MeshBatch.end();
            RenderState.decal(true);
            int ink = -954592244;
            Clockwork.ticks(dx, dy, dz, 0.0, 1.0, 0.0, -1.0, 0.0, 0.0, 0.0, 0.0, -0.0135, 0.258, 0.054, 0.5235987755982988, ink, null);
            Clockwork.glyphs(dx, dy, dz, 0.0, 1.0, 0.0, -1.0, 0.0, 0.0, 0.0, 0.0, -0.0137, 0.192, 0.066, 0.5235987755982988, 0.0, 1, true, ink, null);
            Vfx.flush();
            RenderState.decal(false);
            FxPasses.state(FxPass.SOLID);
            int pts = 30;
            for (int i = 0; i < pts; ++i) {
                double u = (double)i / ((double)pts - 1.0);
                this.vine.px[i] = -1.1 + u * 2.6 - vx;
                this.vine.py[i] = 4.05 - vy;
                this.vine.pz[i] = 3.1 + Math.sin(u * Math.PI * 2.0) * 0.3 - vz;
                this.vine.rad[i] = 0.035 * (1.0 - 0.6 * u) + 0.006;
                this.vine.col[i] = -14734816;
                this.vine.keep[i] = 1.0f;
            }
            this.vine.frames(0, pts, false, 0.5 - vx, 1.5 - vz);
            int cp = 24;
            for (int i = 0; i < cp; ++i) {
                double u = (double)i / ((double)cp - 1.0);
                this.creeper.px[i] = -1.7999999999999998 - u * 1.8 - vx;
                this.creeper.py[i] = 4.05 - vy;
                this.creeper.pz[i] = 4.5 + Math.sin(u * Math.PI * 3.0) * 0.15 - vz;
                this.creeper.rad[i] = 0.03 * (1.0 - 0.5 * u) + 0.006;
                this.creeper.col[i] = -14734816;
                this.creeper.keep[i] = 1.0f;
            }
            this.creeperPoints = this.creeper.followGround(0, cp, this.world, vx, vy, vz, 0.0);
            this.creeperTop = this.creeperPoints > 0 ? this.creeper.py[this.creeperPoints - 1] + vy - this.creeper.rad[this.creeperPoints - 1] : Double.NaN;
            this.creeper.groundFrames(0, this.creeperPoints);
            MeshBatch.begin(Material.CUSTOM, Finish.MATTE, 1.0f, 0.1f, -1, true, true);
            this.vine.tube(0, pts, false, Vfx.camera(), 1.0f);
            if (this.creeperPoints >= 2) {
                this.creeper.tube(0, this.creeperPoints, false, Vfx.camera(), 1.0f);
            }
            MeshBatch.end();
            MeshBatch.begin(Material.CUSTOM, Finish.SATIN, 1.0f, 0.1f, -1, false, true);
            for (int q = 0; q < 12; ++q) {
                this.vine.thorn(0, pts, 1.5 + (double)q * 2.2, (double)q * 2.1, 0.06, -1452088, q >= 6 ? 0.9 : 0.0, 1.0f);
            }
            double bloom = 0.5 + 0.5 * Math.sin(t * 1.2);
            this.vine.rose(0, this.vine.px[8], this.vine.py[8] + 0.05, this.vine.pz[8], 0.0, 1.0, 0.0, 0.09, bloom, -5041618, 1.0f);
            this.vine.rose(1, this.vine.px[22], this.vine.py[22] + 0.05, this.vine.pz[22], 0.0, 1.0, 0.0, 0.07, 0.6, ColorUtil.lerp(-5041618, -15856630, 0.55f), 1.0f);
            if (this.creeperPoints >= 2) {
                for (int q = 0; q < 8; ++q) {
                    this.creeper.thorn(0, this.creeperPoints, 1.5 + (double)q * 2.6, (q & 1) == 0 ? 0.9 : -0.9, 0.05, -1452088, 0.0, 1.0f);
                }
                int top = this.creeperPoints - 2;
                this.creeper.rose(2, this.creeper.px[top], this.creeper.py[top] + 0.04, this.creeper.pz[top], 0.0, 1.0, 0.0, 0.08, 0.9, -5041618, 1.0f);
            }
            MeshBatch.end();
        }
    }

    static final class KitsBoardB
    implements Runnable,
    PassItem {
        private static final double CARD_Y = 5.6;
        private static final double CARD_Z = 4.0;
        private static final double CARD_HALF = 0.22;
        private static final double BURN_X = -0.5;
        private final Cards.Card[] cards = new Cards.Card[4];
        private final Smoke.Puffs smoke = new Smoke.Puffs(30);
        private final double[] age = new double[30];
        private final double[] flow = new double[3];
        private final Glitch.Plane plane = new Glitch.Plane();
        private final long start;
        private long last = this.start = System.nanoTime();
        boolean hideBurning;
        float burn = 0.55f;
        private int bgCenter;
        private int bgEdge;

        KitsBoardB() {
            for (int k = 0; k < 4; ++k) {
                this.cards[k] = new Cards.Card();
            }
            for (int i = 0; i < this.age.length; ++i) {
                this.age[i] = (double)(-i) * 0.1;
            }
        }

        static String curlNumbers() {
            double[] v = new double[3];
            double[] a = new double[3];
            double[] b = new double[3];
            Random r = new Random(7L);
            double e = 0.01;
            double speed = 0.0;
            double div = 0.0;
            int n = 300;
            for (int i = 0; i < n; ++i) {
                double x = r.nextDouble() * 8.0;
                double y = r.nextDouble() * 8.0;
                double z = r.nextDouble() * 8.0;
                double t = r.nextDouble() * 5.0;
                Smoke.curl(x, y, z, t, 1.0, v);
                speed += Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
                double d = 0.0;
                Smoke.curl(x + e, y, z, t, 1.0, a);
                Smoke.curl(x - e, y, z, t, 1.0, b);
                d += (a[0] - b[0]) / (2.0 * e);
                Smoke.curl(x, y + e, z, t, 1.0, a);
                Smoke.curl(x, y - e, z, t, 1.0, b);
                d += (a[1] - b[1]) / (2.0 * e);
                Smoke.curl(x, y, z + e, t, 1.0, a);
                Smoke.curl(x, y, z - e, t, 1.0, b);
                div += Math.abs(d += (a[2] - b[2]) / (2.0 * e));
            }
            return String.format(Locale.ROOT, "smoke's curl flow: mean speed %.3f, mean divergence %.4f per block (%s: smoke neither bunches up nor thins out)", speed /= (double)n, div /= (double)n, div < 0.1 * speed ? "OK" : "CHECK");
        }

        double[][] probePoints() {
            double s = 0.44;
            return new double[][]{{-0.5, 5.6, 3.98}, {-0.5 - 0.44 * s, 5.6, 3.98}};
        }

        void background(Probe p) {
            this.bgCenter = p.color(0);
            this.bgEdge = p.color(1);
        }

        String describeBurn(Probe p, boolean all) {
            int center = p.color(0);
            int edge = p.color(1);
            boolean edgeGone = KitsBoardB.near(edge, this.bgEdge);
            boolean centerGone = KitsBoardB.near(center, this.bgCenter);
            if (all) {
                return String.format(Locale.ROOT, "the middle %s, behind it %s (%s)", KitsBoardB.hex(center), KitsBoardB.hex(this.bgCenter), centerGone ? "OK: gone" : "CHECK: still there");
            }
            return String.format(Locale.ROOT, "near the edge %s, behind it %s (%s); the middle %s, behind it %s (%s)", KitsBoardB.hex(edge), KitsBoardB.hex(this.bgEdge), edgeGone ? "OK: burned through" : "CHECK: not burned", KitsBoardB.hex(center), KitsBoardB.hex(this.bgCenter), centerGone ? "CHECK: gone too soon" : "OK: still there");
        }

        private static boolean near(int a, int b) {
            return Math.abs((a >> 16 & 0xFF) - (b >> 16 & 0xFF)) <= 14 && Math.abs((a >> 8 & 0xFF) - (b >> 8 & 0xFF)) <= 14 && Math.abs((a & 0xFF) - (b & 0xFF)) <= 14;
        }

        private static String hex(int c) {
            return String.format(Locale.ROOT, "#%06X", c & 0xFFFFFF);
        }

        @Override
        public void run() {
            FxPasses.submit(this, null);
        }

        @Override
        public int passes() {
            return 7;
        }

        @Override
        public double passDistanceSq() {
            return 12.0;
        }

        private void layoutCards(double vx, double vy, double vz, double t) {
            for (int k = 0; k < 4; ++k) {
                Cards.Card c = this.cards[k];
                double turn = k == 1 ? Math.PI : (k == 2 ? Math.toRadians(70.0) + 0.3 * Math.sin(t) : 0.0);
                double nx = -Math.sin(turn);
                double nz = -Math.cos(turn);
                c.x = (k == 3 ? -0.5 : 2.1 - (double)k * 0.75) - vx;
                c.y = 5.6 - vy;
                c.z = 4.0 - vz;
                c.nx = nx;
                c.ny = 0.0;
                c.nz = nz;
                c.ux = 0.0;
                c.uy = 1.0;
                c.uz = 0.0;
                c.rx = c.uy * c.nz - c.uz * c.ny;
                c.ry = c.uz * c.nx - c.ux * c.nz;
                c.rz = c.ux * c.ny - c.uy * c.nx;
                c.half = k == 3 && this.hideBurning ? 0.0 : 0.22;
                c.alpha = 1.0f;
                c.symbol = k == 0 ? 0 : (k == 2 ? 3 : 1);
            }
        }

        @Override
        public void drawPass(FxPass pass) {
            RenderManager rm = Minecraft.func_71410_x().func_175598_ae();
            double vx = rm.field_78730_l;
            double vy = rm.field_78731_m;
            double vz = rm.field_78728_n;
            long now = System.nanoTime();
            double t = (double)(now - this.start) / 1.0E9;
            Camera cam = Vfx.camera();
            this.layoutCards(vx, vy, vz, t);
            boolean burnHoles = Cards.burnWorks();
            if (pass == FxPass.SOLID) {
                int k;
                if (burnHoles) {
                    Cards.burnHoles(this.cards[3], this.burn, 1, cam);
                } else {
                    this.cards[3].alpha = 1.0f - this.burn;
                }
                MeshBatch.begin(Material.CUSTOM, Finish.SATIN, 1.0f, 0.14f, -1, true, true);
                for (k = 0; k < 4; ++k) {
                    Cards.body(this.cards[k], Cards.withAlpha(-12903590, this.cards[k].alpha));
                }
                MeshBatch.end();
                MeshBatch.begin(Material.GOLD, Finish.METALLIC, 1.0f, 0.14f, -1, true, true);
                for (k = 0; k < 4; ++k) {
                    Cards.foil(this.cards[k], Cards.withAlpha(-1, this.cards[k].alpha), (t * 0.45 + (double)k * 0.37) % 1.8 - 0.4, true);
                }
                MeshBatch.end();
                RenderState.decal(true);
                Cards.art(this.cards, 4, 0, -1185802, 0.9f);
                Vfx.flush();
                RenderState.decal(false);
                return;
            }
            if (pass == FxPass.GLOW) {
                Cards.burnEdge(this.cards[3], this.burn, 0.08f, 1, -15809, 1.0f, cam);
                double gx = 3.1 - vx;
                double gy = 4.02 - vy;
                double gz = 4.5 - vz;
                for (int k = 0; k < 3; ++k) {
                    double a = Math.PI * 2 * (double)k / 3.0 + 0.4;
                    Smoke.crack(gx, gy, gz, gx + Math.cos(a) * 0.45, gz + Math.sin(a) * 0.45, 0.05, ColorUtil.mulAlpha(-45778, 0.55f));
                }
                for (int i = 0; i < this.smoke.count; i += 4) {
                    Smoke.ember(this.smoke.x[i], this.smoke.y[i], this.smoke.z[i], 0.14f, 0.04f, -45778, 0.6f * this.smoke.alpha[i]);
                }
                return;
            }
            this.drawComic(cam, vx, vy, vz, t);
            this.drawGlitch(cam, vx, vy, vz, t);
            this.drawSmoke(cam, vx, vy, vz, now);
        }

        private void drawComic(Camera cam, double vx, double vy, double vz, double t) {
            double rx = cam.rightX;
            double ry = cam.rightY;
            double rz = cam.rightZ;
            double ux = cam.upX;
            double uy = cam.upY;
            double uz = cam.upZ;
            int burst = -11713;
            int dots = ColorUtil.lerp(burst, -16777216, 0.35f);
            int ink = -15658735;
            double y = 4.75 - vy;
            double z = 3.7 - vz;
            double sx = 2.2 - vx;
            Comic.actionLines(sx, y, z, rx, ry, rz, ux, uy, uz, 0.5, 0.82, 14, 3, 0.035, ink);
            Comic.balloon(0, 1, sx, y, z, rx, ry, rz, ux, uy, uz, 0.95, 0.95, 0.0, burst, dots, true, ink, 1.0f);
            Comic.Word pow = Comic.word("POW!");
            Comic.lettering(pow, sx, y, z, rx, ry, rz, ux, uy, uz, 0.26, -0.15 + 0.05 * Math.sin(t * 9.0), -1689274, ink, 1.0f);
            Comic.balloon(1, 2, 1.1 - vx, y, z, rx, ry, rz, ux, uy, uz, 0.9, 0.9, 0.0, -6555905, ColorUtil.lerp(-6555905, -16777216, 0.35f), true, ink, 1.5f);
            Comic.balloon(2, 0, 0.0 - vx, y, z, rx, ry, rz, ux, uy, uz, 0.85, 0.85, 0.0, -1, -7697782, true, ink, 0.75f);
            for (int k = 0; k < 3; ++k) {
                Comic.puff(k, -1.0 - (double)k * 0.6 - vx, 4.25 - vy, 3.5 - vz, rx, ry, rz, ux, uy, uz, 0.5, 0.5, 0.0, -725535, ink, k == 0 ? 0.5f : (k == 1 ? 1.0f : 2.0f));
            }
        }

        private void drawGlitch(Camera cam, double vx, double vy, double vz, double t) {
            this.plane.set(-1.5 - vx, 5.55 - vy, 4.3 - vz, cam.rightX, cam.rightY, cam.rightZ, cam.upX, cam.upY, cam.upZ);
            int ca = -54314;
            int cb = -16718337;
            int cg = -657931;
            double w = 0.55;
            double h = 0.4;
            double d = 0.02;
            double th = 0.009;
            float burst = (float)(0.5 + 0.5 * Math.sin(t * 3.0));
            int seed = (int)Math.floor(t * 4.0);
            this.plane.splitRect(-w, h - th, w, h + th, d, Glitch.alphaOf(ca, 0.8f), Glitch.alphaOf(cb, 0.8f), cg);
            this.plane.splitRect(-w, -h - th, w, -h + th, d, Glitch.alphaOf(ca, 0.8f), Glitch.alphaOf(cb, 0.8f), cg);
            this.plane.splitRect(-w - th, -h, -w + th, h, d, Glitch.alphaOf(ca, 0.8f), Glitch.alphaOf(cb, 0.8f), cg);
            this.plane.splitRect(w - th, -h, w + th, h, d, Glitch.alphaOf(ca, 0.8f), Glitch.alphaOf(cb, 0.8f), cg);
            Glitch.scanlines(this.plane, t, 1.0, w, h, 1.0f, burst, cg, ca, cb);
            Glitch.blocks(this.plane, seed, burst, w, h, d, 1.0f, ca, cb, cg, 0.92f);
            Glitch.streaks(this.plane, seed, Math.max(0.4f, burst), 7, w, h, h, 1.0f, ca, cb, cg);
            int tex = Glitch.atlas();
            this.plane.splitText(tex, "ERR 0x7F", -w, h + 0.06, 0.12, d, Glitch.alphaOf(ca, 0.7f), Glitch.alphaOf(cb, 0.7f), cg);
        }

        private void drawSmoke(Camera cam, double vx, double vy, double vz, long now) {
            double dt = Math.min(0.1, (double)(now - this.last) / 1.0E9);
            this.last = now;
            double sx = 3.1;
            double sy = 4.1;
            double sz = 4.5;
            this.smoke.count = this.age.length;
            for (int i = 0; i < this.age.length; ++i) {
                int n = i;
                this.age[n] = this.age[n] + dt;
                if (this.age[i] < 0.0) {
                    this.smoke.alpha[i] = 0.0f;
                    continue;
                }
                if (this.age[i] > 3.0 || this.smoke.size[i] == 0.0f) {
                    this.age[i] = this.age[i] > 3.0 ? this.age[i] - 3.0 : this.age[i];
                    this.smoke.x[i] = sx - vx + (Math.random() - 0.5) * 0.2;
                    this.smoke.y[i] = sy - vy;
                    this.smoke.z[i] = sz - vz + (Math.random() - 0.5) * 0.2;
                    this.smoke.turn[i] = (float)(Math.random() * Math.PI * 2.0);
                    this.smoke.cell[i] = (int)(Math.random() * 4.0);
                }
                Smoke.curl(this.smoke.x[i] + vx, this.smoke.y[i] + vy, this.smoke.z[i] + vz, (double)(now - this.start) / 1.0E9, 1.4, this.flow);
                int n2 = i;
                this.smoke.x[n2] = this.smoke.x[n2] + this.flow[0] * 0.9 * dt;
                int n3 = i;
                this.smoke.y[n3] = this.smoke.y[n3] + (0.55 + this.flow[1] * 0.5) * dt;
                int n4 = i;
                this.smoke.z[n4] = this.smoke.z[n4] + this.flow[2] * 0.9 * dt;
                double p = this.age[i] / 3.0;
                this.smoke.size[i] = (float)(0.35 + 0.55 * p);
                this.smoke.alpha[i] = (float)(Math.min(1.0, p * 8.0) * Math.pow(1.0 - p, 1.3) * 0.75);
            }
            this.smoke.sort(cam);
            this.smoke.draw(-15593964, 1.0f, null, cam, 0.0, 0.0, 5.0);
            for (int k = 0; k < 4; ++k) {
                double a = Math.PI * 2 * (double)k / 4.0 + (double)(now - this.start) / 1.0E9 * 0.1;
                Smoke.mist(sx - vx + Math.cos(a) * 0.3, 4.015 - vy, sz - vz + Math.sin(a) * 0.3, 0.5, a, k, 1796345364);
            }
        }
    }
}


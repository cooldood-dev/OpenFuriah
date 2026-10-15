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
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.World
 *  net.minecraftforge.client.event.RenderWorldLastEvent
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.fx.kit.Cards;
import com.furiah.visuals.fx.kit.Glass;
import com.furiah.visuals.fx.kit.Ink;
import com.furiah.visuals.fx.kit.Sketch;
import com.furiah.visuals.fx.kit.Smoke;
import com.furiah.visuals.fx.look.KeepVisible;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.search.SearchResult;
import com.furiah.visuals.gui.widget.StartingLookWidget;
import com.furiah.visuals.module.targetaura.AuraEffect;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.module.targetaura.effects.ArmillaryEffect;
import com.furiah.visuals.module.targetaura.effects.ChainBindEffect;
import com.furiah.visuals.module.targetaura.effects.DoodleEffect;
import com.furiah.visuals.module.targetaura.effects.GlitchFrameEffect;
import com.furiah.visuals.module.targetaura.effects.InkEnsoEffect;
import com.furiah.visuals.module.targetaura.effects.LiquidChromeEffect;
import com.furiah.visuals.module.targetaura.effects.PaperCranesEffect;
import com.furiah.visuals.module.targetaura.effects.RoseWindowEffect;
import com.furiah.visuals.module.targetaura.effects.ShadowVeilEffect;
import com.furiah.visuals.module.targetaura.effects.TarotEffect;
import com.furiah.visuals.module.targetaura.effects.ThornCrownEffect;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Matcaps;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.render.stroke.Strokes;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.zip.Deflater;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

final class AuraSelfTest {
    private static int step;
    private static int view;
    private static int index;
    private static boolean night;
    private static boolean relit;
    private static Board board;
    private static StrokeBoard strokes;
    private static Density.Mode viewBefore;
    private static final double[][] VIEWS;
    private static final String[] VIEW_NAMES;
    private static final double SPOT_X = 0.5;
    private static final double SPOT_Y = 4.0;
    private static final double SPOT_Z = 0.5;
    private static final double DUMMY_Z = 3.7;
    private static final Material[] CHAIN_MATERIALS;
    private static final String[][] QUERIES;
    private static int query;
    private static int modeStyle;
    private static int modeIndex;
    private static EffectType effectBefore;
    private static final String ONLY;
    private static EffectType[] tourStyles;
    private static int styleIndex;
    private static int tourStep;
    private static int variation;
    private static Variation[] variations;
    private static EntityOtherPlayerMP second;

    private AuraSelfTest() {
    }

    private static TargetAuraModule aura() {
        return (TargetAuraModule)FuriahsVisuals.instance.getModules().get("target_aura");
    }

    static int step(Minecraft mc) {
        TargetAuraModule aura = AuraSelfTest.aura();
        ChainBindEffect chain = (ChainBindEffect)aura.getEffect(EffectType.CHAIN_BIND);
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/time set 6000");
                SelfTest.command(mc, "/weather clear 1000000");
                SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 0 8", 0.5, 4.0, 0.5));
                return 10;
            }
            case 1: {
                SelfTest.buildBackdrop(mc);
                SelfTest.spawnDummy(mc);
                aura.setEnabled(true);
                aura.range.set(4.0);
                aura.effect.set(EffectType.CHAIN_BIND);
                SelfTest.report("auras: materials " + MeshBatch.stateForTest());
                view = 0;
                night = false;
                if (ONLY.startsWith("auras_")) {
                    step = 41;
                }
                return 10;
            }
            case 2: {
                AuraSelfTest.look(mc, VIEWS[view]);
                aura.onWorldChange();
                return 30;
            }
            case 3: {
                String name = String.format(Locale.ROOT, "auras_chain_%s_%s", VIEW_NAMES[view], night ? "night" : "day");
                SelfTest.screenshot(mc, name);
                SelfTest.report(String.format(Locale.ROOT, "auras: Chain Bind %s %s: %d aura(s), %.3f ms/frame, %s", VIEW_NAMES[view], night ? "night" : "day", aura.getActiveAuraCount(), Float.valueOf(aura.getRenderMillis()), aura.lightForTest()));
                if (++view < VIEWS.length) {
                    step = 2;
                    return 1;
                }
                if (!night) {
                    night = true;
                    view = 0;
                    SelfTest.command(mc, "/time set 18000");
                    step = 2;
                    return 5;
                }
                SelfTest.command(mc, "/time set 6000");
                index = 0;
                return 5;
            }
            case 4: {
                AuraSelfTest.look(mc, VIEWS[1]);
                chain.material.set(CHAIN_MATERIALS[index]);
                chain.finish.set(CHAIN_MATERIALS[index] == Material.CUSTOM ? Finish.GLASS : Finish.METALLIC);
                aura.onWorldChange();
                return 30;
            }
            case 5: {
                String name = CHAIN_MATERIALS[index] == Material.CUSTOM ? "custom_glass" : CHAIN_MATERIALS[index].name().toLowerCase(Locale.ROOT);
                SelfTest.screenshot(mc, "auras_chain_material_" + name);
                SelfTest.report(String.format(Locale.ROOT, "auras: Chain Bind in %s: %.3f ms/frame", name, Float.valueOf(aura.getRenderMillis())));
                if (++index < CHAIN_MATERIALS.length) {
                    step = 4;
                    return 1;
                }
                chain.material.set(Material.CUSTOM);
                chain.finish.set(Finish.METALLIC);
                MeshBatch.forceFallbackForTest(true);
                aura.onWorldChange();
                return 30;
            }
            case 6: {
                SelfTest.screenshot(mc, "auras_chain_fallback");
                SelfTest.report("auras: Chain Bind with " + MeshBatch.stateForTest() + String.format(Locale.ROOT, ": %.3f ms/frame", Float.valueOf(aura.getRenderMillis())));
                MeshBatch.forceFallbackForTest(null);
                return 1;
            }
            case 7: {
                SelfTest.calm(mc);
                AuraSelfTest.look(mc, new double[]{0.0, 0.0, -3.2});
                SelfTest.aim(mc, 0.0f, 0.0f);
                Matcaps.paintAllForTest();
                board = new Board();
                MinecraftForge.EVENT_BUS.register((Object)board);
                return 15;
            }
            case 8: {
                SelfTest.screenshot(mc, "auras_materials_shader");
                SelfTest.report("auras: the material board with " + MeshBatch.stateForTest() + " (rows: Gold, Rose gold, Silver, Chrome, Brass / Bronze, Iron, Obsidian, Pearl, Jade / Custom in blue: Metallic, Satin, Matte, Glass, Pearlescent)");
                MeshBatch.forceFallbackForTest(true);
                return 10;
            }
            case 9: {
                SelfTest.screenshot(mc, "auras_materials_fallback");
                SelfTest.report("auras: the material board with " + MeshBatch.stateForTest());
                MeshBatch.forceFallbackForTest(null);
                OptiFineCompat.shadersForTest(true);
                return 10;
            }
            case 10: {
                SelfTest.screenshot(mc, "auras_materials_shaderpack");
                SelfTest.report("auras: the material board with " + MeshBatch.stateForTest());
                OptiFineCompat.shadersForTest(null);
                MinecraftForge.EVENT_BUS.unregister((Object)board);
                board = null;
                return 5;
            }
            case 11: {
                SelfTest.report("auras: Keep the target visible: " + AuraSelfTest.keepNumbers());
                SelfTest.spawnDummy(mc);
                AuraSelfTest.look(mc, VIEWS[0]);
                chain.size.set(2.0);
                aura.keepVisible.set(true);
                aura.onWorldChange();
                return 30;
            }
            case 12: {
                SelfTest.screenshot(mc, "auras_keep_on");
                aura.keepVisible.set(false);
                return 10;
            }
            case 13: {
                SelfTest.screenshot(mc, "auras_keep_off");
                aura.keepVisible.set(true);
                chain.size.set(1.0);
                return 2;
            }
            case 14: {
                chain.material.set(Material.GOLD);
                aura.onWorldChange();
                return 30;
            }
            case 15: {
                SelfTest.report("auras: lighting by day: " + aura.lightForTest() + " (expected level near 1, light 1)");
                SelfTest.screenshot(mc, "auras_light_day");
                SelfTest.command(mc, "/time set 18000");
                return 40;
            }
            case 16: {
                SelfTest.report("auras: lighting at night: " + aura.lightForTest() + " (expected low level and light, night near 1 on Auto)");
                SelfTest.screenshot(mc, "auras_light_night");
                aura.matchLighting.set(false);
                return 10;
            }
            case 17: {
                SelfTest.report("auras: at night, Match World Lighting off: " + aura.lightForTest() + " (expected light 1)");
                SelfTest.screenshot(mc, "auras_light_night_unlit");
                aura.matchLighting.set(true);
                SelfTest.command(mc, "/time set 6000");
                SelfTest.command(mc, "/fill -3 3 -2 4 8 6 stone 0 hollow");
                return 40;
            }
            case 18: {
                if (!relit) {
                    relit = true;
                    for (int x = -2; x <= 3; ++x) {
                        for (int y = 4; y <= 7; ++y) {
                            for (int z = -1; z <= 5; ++z) {
                                mc.field_71441_e.func_175664_x(new BlockPos(x, y, z));
                            }
                        }
                    }
                    --step;
                    return 30;
                }
                relit = false;
                SelfTest.report("auras: in a closed dark box: " + aura.lightForTest() + " (expected light at Minimum Brightness, 0.25)");
                SelfTest.screenshot(mc, "auras_light_cave");
                SelfTest.command(mc, "/fill -3 4 -2 4 8 6 air");
                SelfTest.command(mc, "/fill -3 3 -2 4 3 6 grass");
                SelfTest.buildBackdrop(mc);
                return 10;
            }
            case 19: {
                chain.material.set(Material.CUSTOM);
                SelfTest.command(mc, "/fill -1 4 2 1 4 2 stone");
                AuraSelfTest.look(mc, VIEWS[0]);
                aura.onWorldChange();
                return 30;
            }
            case 20: {
                SelfTest.screenshot(mc, "auras_wall");
                SelfTest.command(mc, "/fill -1 4 2 1 4 2 air");
                return 5;
            }
            case 21: {
                AuraSelfTest.look(mc, VIEWS[0]);
                aura.onWorldChange();
                return 20;
            }
            case 22: {
                SelfTest.report("auras: aimed at: " + aura.outroForTest() + " (expected fade 1, outro 0)");
                SelfTest.aim(mc, 35.0f, 8.0f);
                return 23;
            }
            case 23: {
                SelfTest.report("auras: fading out: " + aura.outroForTest() + " (expected fading out, the outro part way)");
                SelfTest.aim(mc, 0.0f, 8.0f);
                return 2;
            }
            case 24: {
                SelfTest.report("auras: aimed at again: " + aura.outroForTest() + " (expected not fading out, the outro running back)");
                return 10;
            }
            case 25: {
                chain.color.setMode(ColorSetting.Mode.CHROMA);
                boolean before = chain.hasSignatureColors();
                chain.useSignatureColors();
                SelfTest.report(String.format(Locale.ROOT, "auras: Use signature colors: before %s, after %s, %s #%06X (expected false, true, Static #FFC23F)", before, chain.hasSignatureColors(), chain.color.getMode().displayName(), chain.color.getColorA() & 0xFFFFFF));
                chain.color.reset();
                return 1;
            }
            case 26: {
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 15;
            }
            case 27: {
                SelfTest.screen(mc).selectModuleForTest("target_aura");
                return 15;
            }
            case 28: {
                SelfTest.screen(mc).revealSettingForTest("chains.material");
                return 15;
            }
            case 29: {
                SelfTest.screenshot(mc, "auras_menu_colors");
                SelfTest.screen(mc).expandGroupsForTest(true);
                return 5;
            }
            case 30: {
                SelfTest.screen(mc).revealSettingForTest("keepVisible");
                return 15;
            }
            case 31: {
                SelfTest.screenshot(mc, "auras_menu_advanced");
                SelfTest.screen(mc).expandGroupsForTest(false);
                mc.func_147108_a(null);
                return 5;
            }
            case 32: {
                SelfTest.calm(mc);
                AuraSelfTest.look(mc, new double[]{0.0, 0.0, -3.2});
                SelfTest.aim(mc, 0.0f, 4.0f);
                strokes = new StrokeBoard();
                MinecraftForge.EVENT_BUS.register((Object)strokes);
                return 15;
            }
            case 33: {
                SelfTest.screenshot(mc, "auras_strokes");
                SelfTest.report("auras: the stroke board (rows: brush, pencil, marker, chalk; columns: whole, half drawn, diffusing, half erased, boiling; a brush ring on the ground)");
                MinecraftForge.EVENT_BUS.unregister((Object)strokes);
                strokes = null;
                SelfTest.spawnDummy(mc);
                return 5;
            }
            case 34: {
                viewBefore = MenuPrefs.VIEW_THEME.get();
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 15;
            }
            case 35: {
                SelfTest.screen(mc).selectModuleForTest("target_aura");
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).expandGroupsForTest(true);
                SelfTest.screen(mc).scrollToTopForTest();
                return 25;
            }
            case 36: {
                SelfTest.screenshot(mc, "auras_cards_comfortable");
                SelfTest.report(String.format(Locale.ROOT, "auras: the cards' previews: %.2f ms a draw (at most 30 a second)", Float.valueOf(aura.cardDrawMillisForTest())));
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                return 20;
            }
            case 37: {
                SelfTest.screenshot(mc, "auras_cards_compact");
                SelfTest.screen(mc).densityForTest(Density.Mode.DENSE);
                return 20;
            }
            case 38: {
                SelfTest.screenshot(mc, "auras_cards_dense");
                SelfTest.screen(mc).densityForTest(viewBefore);
                SelfTest.screen(mc).searchForTest("sonar");
                return 12;
            }
            case 39: {
                StringBuilder found = new StringBuilder();
                for (SearchResult r : SelfTest.screen(mc).searchResultsForTest()) {
                    found.append(found.length() > 0 ? ", " : "").append(r.entry.label);
                }
                SelfTest.report("auras: search 'sonar' finds: " + found + " (expected Pulse Wave, by its keyword)");
                SelfTest.screen(mc).searchForTest("");
                mc.func_147108_a(null);
                return 5;
            }
            case 40: {
                chain.material.set(Material.CUSTOM);
                chain.finish.set(Finish.METALLIC);
                chain.size.set(1.0);
                aura.keepVisible.set(true);
                aura.matchLighting.set(true);
                SelfTest.command(mc, "/time set 6000");
                return 1;
            }
            case 41: {
                ArrayList<EffectType> list = new ArrayList<EffectType>();
                for (EffectType t : EffectType.values()) {
                    if (!t.isNew() || ONLY.startsWith("auras_") && !ONLY.equalsIgnoreCase("auras_" + t.name())) continue;
                    list.add(t);
                }
                tourStyles = list.toArray(new EffectType[0]);
                styleIndex = 0;
                tourStep = 0;
                SelfTest.calm(mc);
                SelfTest.spawnDummy(mc);
                return 5;
            }
            case 42: {
                if (styleIndex >= tourStyles.length) {
                    return 1;
                }
                int w = AuraSelfTest.tour(mc, aura, tourStyles[styleIndex]);
                if (w < 0) {
                    ++styleIndex;
                    tourStep = 0;
                    w = 1;
                }
                step = 42;
                return w;
            }
            case 43: {
                aura.range.set(3.0);
                aura.linger.set(1.0);
                SelfTest.command(mc, "/time set 6000");
                return ONLY.startsWith("auras_") ? -1 : 1;
            }
            case 44: {
                effectBefore = aura.effect.get();
                AuraSelfTest.looksAndSignatures(aura);
                aura.range.set(4.0);
                AuraSelfTest.look(mc, VIEWS[0]);
                modeStyle = 0;
                modeIndex = 0;
                return 10;
            }
            case 45: {
                EffectType[] news = AuraSelfTest.newStyles();
                if (modeStyle >= news.length) {
                    SelfTest.report("auras: every color mode (Global, Static, Gradient, Chroma) on every slot of the " + news.length + " new styles, drawn on the target: done (any error would be in the log)");
                    return 1;
                }
                EffectType t = news[modeStyle];
                AuraEffect fx = aura.getEffect(t);
                ColorSetting.Mode[] modes = ColorSetting.Mode.values();
                if (modeIndex >= modes.length) {
                    fx.useSignatureColors();
                    ++modeStyle;
                    modeIndex = 0;
                    step = 45;
                    return 1;
                }
                aura.effect.set(t);
                for (Setting s : fx.getSettings()) {
                    if (!(s instanceof ColorSetting)) continue;
                    ((ColorSetting)s).setMode(modes[modeIndex]);
                }
                ++modeIndex;
                step = 45;
                return 4;
            }
            case 46: {
                AuraSelfTest.presetsAndCodes(aura);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 15;
            }
            case 47: {
                SelfTest.screen(mc).selectModuleForTest("target_aura");
                query = 0;
                SelfTest.screen(mc).searchForTest(QUERIES[0][0]);
                return 12;
            }
            case 48: {
                StringBuilder found = new StringBuilder();
                for (SearchResult r : SelfTest.screen(mc).searchResultsForTest()) {
                    found.append(found.length() > 0 ? ", " : "").append(r.entry.label);
                }
                SelfTest.report("auras: search '" + QUERIES[query][0] + "' finds: " + found + " (expected " + QUERIES[query][1] + ")");
                if (++query < QUERIES.length) {
                    SelfTest.screen(mc).searchForTest(QUERIES[query][0]);
                    step = 48;
                    return 12;
                }
                SelfTest.screen(mc).searchForTest("");
                SelfTest.screen(mc).globalSearchForTest("ink enso");
                return 12;
            }
            case 49: {
                SelfTest.report("auras: the search through every section, 'ink enso': " + SelfTest.screen(mc).globalResultsForTest() + " (expected Target Aura's Ink Enso)");
                mc.func_147108_a(null);
                return 5;
            }
            case 50: {
                aura.effect.set(effectBefore);
                aura.range.set(3.0);
                return 1;
            }
        }
        return -1;
    }

    private static EffectType[] newStyles() {
        ArrayList<EffectType> list = new ArrayList<EffectType>();
        for (EffectType t : EffectType.values()) {
            if (!t.isNew()) continue;
            list.add(t);
        }
        return list.toArray(new EffectType[0]);
    }

    private static void looksAndSignatures(TargetAuraModule aura) {
        StringBuilder bad = new StringBuilder();
        int targets = 0;
        for (EffectType t : AuraSelfTest.newStyles()) {
            aura.effect.set(t);
            AuraEffect fx = aura.getEffect(t);
            ArrayList<ColorSetting> colors = new ArrayList<ColorSetting>();
            for (Setting s : fx.getSettings()) {
                if (!(s instanceof ColorSetting)) continue;
                colors.add((ColorSetting)s);
            }
            int[] before = new int[colors.size()];
            for (int i = 0; i < before.length; ++i) {
                before[i] = ((ColorSetting)colors.get(i)).getColorA();
            }
            for (SliderSetting s : fx.lookTargets()) {
                ++targets;
                double subtle = StartingLookWidget.value(s, 0);
                double balanced = StartingLookWidget.value(s, 1);
                double intense = StartingLookWidget.value(s, 2);
                if (subtle <= balanced && balanced <= intense && subtle < intense) continue;
                bad.append(" ").append(t.displayName()).append("'s ").append(s.getName()).append(" doesn't move;");
            }
            for (int look = 0; look < 3; ++look) {
                for (SliderSetting s : fx.lookTargets()) {
                    s.set(StartingLookWidget.value(s, look));
                }
                for (int i = 0; i < before.length; ++i) {
                    if (((ColorSetting)colors.get(i)).getColorA() == before[i]) continue;
                    bad.append(" ").append(t.displayName()).append("'s look changed ").append(((ColorSetting)colors.get(i)).getName()).append(";");
                }
            }
            for (SliderSetting s : fx.lookTargets()) {
                s.set(StartingLookWidget.value(s, 1));
            }
            for (ColorSetting cs : colors) {
                cs.setMode(ColorSetting.Mode.CHROMA);
            }
            boolean off = fx.hasSignatureColors();
            fx.useSignatureColors();
            if (!off && fx.hasSignatureColors()) continue;
            bad.append(" ").append(t.displayName()).append("'s Use signature colors didn't bring them back;");
        }
        SelfTest.report("auras: Starting looks and Use signature colors on the " + AuraSelfTest.newStyles().length + " new styles (" + targets + " look targets): " + (bad.length() == 0 ? "the looks move every target and no color, the signature colors come back (OK)" : "FAIL:" + bad));
    }

    private static void presetsAndCodes(TargetAuraModule aura) {
        PresetManager pm = FuriahsVisuals.instance.getPresets();
        GlitchFrameEffect g = (GlitchFrameEffect)aura.getEffect(EffectType.GLITCH_FRAME);
        ArmillaryEffect ar = (ArmillaryEffect)aura.getEffect(EffectType.ARMILLARY);
        ChainBindEffect cb = (ChainBindEffect)aura.getEffect(EffectType.CHAIN_BIND);
        String defaults = AuraSelfTest.auraSummary(aura, g, ar, cb);
        aura.effect.set(EffectType.GLITCH_FRAME);
        g.rate.set(4.0);
        g.glyphSet.set(GlitchFrameEffect.GlyphSet.CUSTOM);
        g.text.set("CODE 7");
        ar.rings.set(5.0);
        ar.material.set(Material.GOLD);
        cb.material.set(Material.IRON);
        aura.keepVisible.set(false);
        aura.minBrightness.set(40.0);
        String changed = AuraSelfTest.auraSummary(aura, g, ar, cb);
        String presetName = "Aura Self-Test";
        PresetManager.Preset old = pm.find(presetName);
        if (old != null) {
            pm.delete(old);
        }
        String made = pm.create(presetName);
        AuraSelfTest.resetChanged(aura, g, ar, cb);
        PresetManager.Preset p = pm.find(presetName);
        if (p == null) {
            SelfTest.report("auras: preset with the new styles' settings: not saved (FAIL: " + made + ")");
            return;
        }
        String warning = pm.load(p);
        String back = AuraSelfTest.auraSummary(aura, g, ar, cb);
        SelfTest.report("auras: preset with the new styles' settings (" + changed + "): loaded back " + (back.equals(changed) ? "the same (OK)" : "DIFFERENT (FAIL: " + back + ")") + ", load warning: " + (warning == null ? "none (OK)" : warning));
        String name = pm.importCode(pm.exportCode(p));
        PresetManager.Preset in = name == null || name.startsWith("!") ? null : pm.find(name);
        SelfTest.report("auras: its share code, imported as \"" + name + "\": the Target Aura part " + (in != null && AuraSelfTest.auraJson(in).equals(AuraSelfTest.auraJson(p)) ? "is the same (OK)" : "DIFFERS (FAIL)"));
        if (in != null) {
            pm.delete(in);
        }
        JsonObject before = new JsonParser().parse(p.config.toString()).getAsJsonObject();
        JsonObject section = before.getAsJsonObject("modules").getAsJsonObject("target_aura");
        int removed = 0;
        for (String id : AuraSelfTest.newIds(aura)) {
            if (section.remove(id) == null) continue;
            ++removed;
        }
        section.addProperty("effect", EffectType.ORBIT_RINGS.name());
        String oldName = pm.importCode(AuraSelfTest.code("Before 1.54", before));
        PresetManager.Preset oldPreset = oldName == null || oldName.startsWith("!") ? null : pm.find(oldName);
        String oldWarning = oldPreset == null ? "not imported: " + oldName : pm.load(oldPreset);
        String loaded = AuraSelfTest.auraSummary(aura, g, ar, cb);
        String expected = defaults.replaceFirst("effect [A-Z_]+", "effect ORBIT_RINGS");
        SelfTest.report("auras: a code from before 1.54.0 (" + removed + " new settings left out, Orbit Rings picked): loaded as " + loaded + (loaded.equals(expected) ? " (OK)" : " (FAIL: expected " + expected + ")") + ", load warning: " + (oldWarning == null ? "none (OK)" : oldWarning));
        if (oldPreset != null) {
            pm.delete(oldPreset);
        }
        pm.delete(p);
        AuraSelfTest.resetChanged(aura, g, ar, cb);
    }

    private static String auraSummary(TargetAuraModule aura, GlitchFrameEffect g, ArmillaryEffect ar, ChainBindEffect cb) {
        return String.format(Locale.ROOT, "effect %s, glitch rate %.1f, glyphs %s \"%s\", armillary %d rings in %s, chains in %s, keep visible %s, min brightness %.0f", aura.effect.get().name(), g.rate.get(), g.glyphSet.get(), g.text.get(), ar.rings.getInt(), ar.material.get(), cb.material.get(), aura.keepVisible.get(), aura.minBrightness.get());
    }

    private static void resetChanged(TargetAuraModule aura, GlitchFrameEffect g, ArmillaryEffect ar, ChainBindEffect cb) {
        aura.effect.reset();
        g.rate.reset();
        g.glyphSet.reset();
        g.text.reset();
        ar.rings.reset();
        ar.material.reset();
        cb.material.reset();
        aura.keepVisible.reset();
        aura.minBrightness.reset();
    }

    private static Set<String> newIds(TargetAuraModule aura) {
        LinkedHashSet<String> ids = new LinkedHashSet<String>();
        for (EffectType t : AuraSelfTest.newStyles()) {
            for (Setting s : aura.getEffect(t).getSettings()) {
                ids.add(s.getId());
            }
        }
        Collections.addAll(ids, "chains.material", "chains.finish", "keepVisible", "keepVisible.opacity", "keepVisible.dark", "matchLighting", "minBrightness", "nightVisibility", "signatureColors");
        return ids;
    }

    private static String auraJson(PresetManager.Preset p) {
        JsonObject modules = p.config.has("modules") ? p.config.getAsJsonObject("modules") : new JsonObject();
        return modules.has("target_aura") ? modules.get("target_aura").toString() : "";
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

    private static Variation[] variationsOf(TargetAuraModule aura, EffectType t) {
        if (t == EffectType.ARMILLARY) {
            ArmillaryEffect a = (ArmillaryEffect)aura.getEffect(t);
            SelfTest.report(String.format(Locale.ROOT, "auras: Armillary's clockwork, ring 1 (degrees) at 0, 0.1, 0.2, 0.5, 1.0, 1.1 s: %.1f, %.1f, %.1f, %.1f, %.1f, %.1f (expected a step with a small overshoot, then rest)", a.turnForTest(0.0, 1), a.turnForTest(0.1, 1), a.turnForTest(0.2, 1), a.turnForTest(0.5, 1), a.turnForTest(1.0, 1), a.turnForTest(1.1, 1)));
            return new Variation[]{new Variation("roman", () -> a.glyphs.set(ArmillaryEffect.Glyphs.ROMAN), () -> a.glyphs.set(ArmillaryEffect.Glyphs.TICKS)), new Variation("stars", () -> a.glyphs.set(ArmillaryEffect.Glyphs.STARS), () -> a.glyphs.set(ArmillaryEffect.Glyphs.TICKS)), new Variation("plain", () -> a.glyphs.set(ArmillaryEffect.Glyphs.NONE), () -> a.glyphs.set(ArmillaryEffect.Glyphs.TICKS)), new Variation("glyph_glow", () -> {
                a.glyphs.set(ArmillaryEffect.Glyphs.ROMAN);
                a.glyphGlow.set(true);
            }, () -> {
                a.glyphs.set(ArmillaryEffect.Glyphs.TICKS);
                a.glyphGlow.set(false);
            }), new Variation("head", () -> a.position.set(ArmillaryEffect.Position.HEAD), () -> a.position.set(ArmillaryEffect.Position.BODY), VIEWS[0]), new Variation("rings_3", () -> a.rings.set(3.0), () -> a.rings.set(4.0)), new Variation("rings_5", () -> a.rings.set(5.0), () -> a.rings.set(4.0)), new Variation("smooth", () -> a.motion.set(ArmillaryEffect.Motion.SMOOTH), () -> a.motion.set(ArmillaryEffect.Motion.CLOCKWORK)), new Variation("gold", () -> a.material.set(Material.GOLD), () -> a.material.set(Material.BRASS)), new Variation("chrome", () -> a.material.set(Material.CHROME), () -> a.material.set(Material.BRASS)), new Variation("custom_glass", () -> {
                a.material.set(Material.CUSTOM);
                a.finish.set(Finish.GLASS);
            }, () -> {
                a.material.set(Material.BRASS);
                a.finish.set(Finish.METALLIC);
            }), new Variation("no_star", () -> a.star.set(false), () -> a.star.set(true))};
        }
        if (t == EffectType.THORN_CROWN) {
            ThornCrownEffect a = (ThornCrownEffect)aura.getEffect(t);
            return new Variation[]{new Variation("vines_1", () -> a.vines.set(1.0), () -> a.vines.set(3.0)), new Variation("vines_4", () -> a.vines.set(4.0), () -> a.vines.set(3.0)), new Variation("thorns_0", () -> a.thornDensity.set(0.0), () -> a.thornDensity.set(60.0)), new Variation("thorns_100", () -> a.thornDensity.set(100.0), () -> a.thornDensity.set(60.0)), new Variation("roses_0", () -> a.roses.set(0.0), () -> a.roses.set(4.0)), new Variation("roses_6", () -> a.roses.set(6.0), () -> a.roses.set(4.0)), new Variation("no_crown", () -> a.crown.set(false), () -> a.crown.set(true), VIEWS[0]), new Variation("height_50", () -> a.height.set(50.0), () -> a.height.set(100.0), VIEWS[0]), new Variation("height_120", () -> a.height.set(120.0), () -> a.height.set(100.0), VIEWS[0]), new Variation("size_150", () -> a.size.set(150.0), () -> a.size.set(100.0), VIEWS[0]), new Variation("sway_100", () -> a.sway.set(100.0), () -> a.sway.set(40.0), VIEWS[0]), new Variation("air", () -> AuraSelfTest.lift(1.2), () -> AuraSelfTest.lift(0.0), VIEWS[0])};
        }
        if (t == EffectType.LIQUID_CHROME) {
            LiquidChromeEffect a = (LiquidChromeEffect)aura.getEffect(t);
            LiquidChromeEffect.Quality medium = LiquidChromeEffect.Quality.MEDIUM;
            double meet = a.meetForTest(4, 2.0);
            SelfTest.report(String.format(Locale.ROOT, "auras: Liquid Chrome, two drops first flow together %.2f s in (the 'merging' shot)", meet));
            return new Variation[]{new Variation("merging", () -> {}, () -> {}, VIEWS[3], Math.max(26, (int)Math.round(meet * 20.0))), new Variation("ring", () -> {}, () -> {}, VIEWS[0], 98), new Variation("ring_above", () -> {}, () -> {}, VIEWS[3], 98), new Variation("drops_2", () -> a.drops.set(2.0), () -> a.drops.set(4.0)), new Variation("drops_6", () -> a.drops.set(6.0), () -> a.drops.set(4.0)), new Variation("merge_0", () -> a.merge.set(0.0), () -> a.merge.set(60.0)), new Variation("merge_100", () -> a.merge.set(100.0), () -> a.merge.set(60.0)), new Variation("wobble_100", () -> a.wobble.set(100.0), () -> a.wobble.set(40.0)), new Variation("low", () -> a.quality.set(LiquidChromeEffect.Quality.LOW), () -> a.quality.set(medium)), new Variation("high", () -> a.quality.set(LiquidChromeEffect.Quality.HIGH), () -> a.quality.set(medium)), new Variation("gold", () -> a.material.set(Material.GOLD), () -> a.material.set(Material.CHROME)), new Variation("custom_glass", () -> {
                a.material.set(Material.CUSTOM);
                a.finish.set(Finish.GLASS);
            }, () -> {
                a.material.set(Material.CHROME);
                a.finish.set(Finish.METALLIC);
            }), new Variation("size_150", () -> a.size.set(150.0), () -> a.size.set(100.0), VIEWS[0])};
        }
        if (t == EffectType.INK_ENSO) {
            InkEnsoEffect a = (InkEnsoEffect)aura.getEffect(t);
            Ink.SealDesign sun = Ink.SealDesign.SUN;
            return new Variation[]{new Variation("painting", () -> {}, () -> {}, VIEWS[0], 3), new Variation("stamping", () -> {}, () -> {}, VIEWS[1], 10), new Variation("ground", () -> a.placement.set(InkEnsoEffect.Placement.GROUND), () -> a.placement.set(InkEnsoEffect.Placement.BODY), VIEWS[3]), new Variation("dry", () -> a.dryness.set(100.0), () -> a.dryness.set(50.0), VIEWS[0]), new Variation("wet", () -> a.dryness.set(0.0), () -> a.dryness.set(50.0), VIEWS[0]), new Variation("wide", () -> a.brushWidth.set(0.4), () -> a.brushWidth.set(0.18), VIEWS[0]), new Variation("gap_60", () -> a.gap.set(60.0), () -> a.gap.set(25.0), VIEWS[0]), new Variation("waves", () -> a.sealDesign.set(Ink.SealDesign.WAVES), () -> a.sealDesign.set(sun)), new Variation("pine", () -> a.sealDesign.set(Ink.SealDesign.PINE), () -> a.sealDesign.set(sun)), new Variation("lattice", () -> a.sealDesign.set(Ink.SealDesign.LATTICE), () -> a.sealDesign.set(sun)), new Variation("splatter_100", () -> a.splatter.set(100.0), () -> a.splatter.set(40.0), VIEWS[0]), new Variation("no_seal", () -> a.seal.set(false), () -> a.seal.set(true), VIEWS[0])};
        }
        if (t == EffectType.DOODLE) {
            DoodleEffect a = (DoodleEffect)aura.getEffect(t);
            Sketch.Tool pencil = Sketch.Tool.PENCIL;
            DoodleEffect.Doodles stars = DoodleEffect.Doodles.STARS;
            int before = a.color.getColorA();
            a.color.setMode(ColorSetting.Mode.STATIC);
            a.color.setColorA(-12961222);
            a.tool.set(Sketch.Tool.MARKER);
            String marker = ColorUtil.toHex(a.color.getColorA());
            a.tool.set(Sketch.Tool.CHALK);
            String chalk = ColorUtil.toHex(a.color.getColorA());
            a.color.setColorA(-16733628);
            a.tool.set(pencil);
            String own = ColorUtil.toHex(a.color.getColorA());
            SelfTest.report("auras: Doodle's tool switch: graphite -> marker " + marker + ", -> chalk " + chalk + "; a color of your own stays " + own + " (expected #2F6FED, #F4F4F0, #00AA44)");
            a.color.setColorA(before);
            return new Variation[]{new Variation("drawing", () -> {}, () -> {}, VIEWS[0], 5), new Variation("marker", () -> a.tool.set(Sketch.Tool.MARKER), () -> a.tool.set(pencil), VIEWS[0]), new Variation("chalk", () -> a.tool.set(Sketch.Tool.CHALK), () -> a.tool.set(pencil), VIEWS[0]), new Variation("all", () -> a.doodles.set(DoodleEffect.Doodles.ALL), () -> a.doodles.set(stars), VIEWS[0]), new Variation("crown", () -> a.doodles.set(DoodleEffect.Doodles.CROWN), () -> a.doodles.set(stars), VIEWS[1]), new Variation("hearts", () -> a.doodles.set(DoodleEffect.Doodles.HEARTS), () -> a.doodles.set(stars), VIEWS[0]), new Variation("circle_arrows", () -> a.doodles.set(DoodleEffect.Doodles.CIRCLE_ARROWS), () -> a.doodles.set(stars), VIEWS[0]), new Variation("thick", () -> a.lineWidth.set(200.0), () -> a.lineWidth.set(100.0), VIEWS[0]), new Variation("steady", () -> {
                a.wobble.set(0.0);
                a.boil.set(0.0);
            }, () -> {
                a.wobble.set(50.0);
                a.boil.set(10.0);
            }, VIEWS[0])};
        }
        if (t == EffectType.SHADOW_VEIL) {
            ShadowVeilEffect a = (ShadowVeilEffect)aura.getEffect(t);
            Smoke.EdgeLight auto = Smoke.EdgeLight.AUTO;
            return new Variation[]{new Variation("dense", () -> a.density.set(100.0), () -> a.density.set(60.0)), new Variation("thin", () -> a.density.set(0.0), () -> a.density.set(60.0), VIEWS[0]), new Variation("height_120", () -> a.height.set(120.0), () -> a.height.set(90.0), VIEWS[0]), new Variation("height_50", () -> a.height.set(50.0), () -> a.height.set(90.0), VIEWS[0]), new Variation("embers_100", () -> a.embers.set(100.0), () -> a.embers.set(40.0), VIEWS[0]), new Variation("edge_on", () -> a.edgeLight.set(Smoke.EdgeLight.ON), () -> a.edgeLight.set(auto), VIEWS[0]), new Variation("no_mist", () -> a.groundMist.set(false), () -> a.groundMist.set(true), VIEWS[3]), new Variation("flow_200", () -> a.flowSpeed.set(200.0), () -> a.flowSpeed.set(100.0), VIEWS[0]), new Variation("swirl_in", () -> {}, () -> {}, VIEWS[0], 3)};
        }
        if (t == EffectType.GLITCH_FRAME) {
            GlitchFrameEffect a = (GlitchFrameEffect)aura.getEffect(t);
            BooleanSetting reduce = FuriahsVisuals.instance.getReduceFlashing();
            boolean reduceBefore = reduce.get();
            GlitchFrameEffect.GlyphSet errors = GlitchFrameEffect.GlyphSet.ERRORS;
            GlitchFrameEffect.Frame brackets = GlitchFrameEffect.Frame.BRACKETS;
            reduce.set(false);
            SelfTest.report("auras: Glitch Frame at 6 a second: " + AuraSelfTest.withRate(a, 6.0));
            reduce.set(true);
            SelfTest.report("auras: Glitch Frame at 6 a second: " + AuraSelfTest.withRate(a, 6.0) + " (expected at most 2 in any second)");
            reduce.set(reduceBefore);
            return new Variation[]{new Variation("bursting", () -> {
                a.rate.set(6.0);
                a.amount.set(100.0);
            }, () -> {
                a.rate.set(2.0);
                a.amount.set(60.0);
            }, VIEWS[0], 30), new Variation("reduce_flashing", () -> {
                reduce.set(true);
                a.rate.set(6.0);
                a.amount.set(100.0);
            }, () -> {
                reduce.set(reduceBefore);
                a.rate.set(2.0);
                a.amount.set(60.0);
            }, VIEWS[0], 30), new Variation("full_frame", () -> a.frame.set(GlitchFrameEffect.Frame.FULL), () -> a.frame.set(brackets), VIEWS[0]), new Variation("no_frame", () -> a.frame.set(GlitchFrameEffect.Frame.NONE), () -> a.frame.set(brackets), VIEWS[0]), new Variation("hex", () -> a.glyphSet.set(GlitchFrameEffect.GlyphSet.HEX), () -> a.glyphSet.set(errors), VIEWS[0]), new Variation("blocks", () -> a.glyphSet.set(GlitchFrameEffect.GlyphSet.BLOCKS), () -> a.glyphSet.set(errors), VIEWS[0]), new Variation("custom_text", () -> {
                a.glyphSet.set(GlitchFrameEffect.GlyphSet.CUSTOM);
                a.text.set("FURIAH 404");
            }, () -> {
                a.glyphSet.set(errors);
                a.text.set("GG");
            }, VIEWS[0]), new Variation("split_100", () -> a.split.set(100.0), () -> a.split.set(50.0), VIEWS[0]), new Variation("plain", () -> {
                a.scanlines.set(false);
                a.pixelSort.set(false);
                a.glyphs.set(false);
            }, () -> {
                a.scanlines.set(true);
                a.pixelSort.set(true);
                a.glyphs.set(true);
            }, VIEWS[0])};
        }
        if (t == EffectType.ROSE_WINDOW) {
            RoseWindowEffect a = (RoseWindowEffect)aura.getEffect(t);
            RoseWindowEffect.Pattern rose = RoseWindowEffect.Pattern.ROSE;
            return new Variation[]{new Variation("assembling", () -> {}, () -> {}, VIEWS[0], 4), new Variation("mandala", () -> a.pattern.set(RoseWindowEffect.Pattern.MANDALA), () -> a.pattern.set(rose)), new Variation("lancet", () -> a.pattern.set(RoseWindowEffect.Pattern.LANCET), () -> a.pattern.set(rose)), new Variation("tinted", () -> a.glassColors.set(Glass.GlassColors.TINTED), () -> a.glassColors.set(Glass.GlassColors.CATHEDRAL)), new Variation("body", () -> a.position.set(RoseWindowEffect.Position.BODY), () -> a.position.set(RoseWindowEffect.Position.HEAD), VIEWS[0]), new Variation("shafts_100", () -> a.shafts.set(100.0), () -> a.shafts.set(60.0), VIEWS[0]), new Variation("no_light", () -> {
                a.shafts.set(0.0);
                a.groundLight.set(false);
            }, () -> {
                a.shafts.set(60.0);
                a.groundLight.set(true);
            }, VIEWS[0]), new Variation("opacity_40", () -> a.opacity.set(40.0), () -> a.opacity.set(85.0)), new Variation("size_150", () -> a.size.set(150.0), () -> a.size.set(100.0), VIEWS[0])};
        }
        if (t == EffectType.PAPER_CRANES) {
            PaperCranesEffect a = (PaperCranesEffect)aura.getEffect(t);
            PaperCranesEffect.Flight orbit = PaperCranesEffect.Flight.ORBIT;
            PaperCranesEffect.PaperColors pastel = PaperCranesEffect.PaperColors.PASTEL;
            return new Variation[]{new Variation("perched", () -> {}, () -> {}, VIEWS[1], 68), new Variation("cranes_3", () -> a.cranes.set(3.0), () -> a.cranes.set(6.0), VIEWS[0]), new Variation("cranes_9", () -> a.cranes.set(9.0), () -> a.cranes.set(6.0), VIEWS[0]), new Variation("one_color", () -> a.paperColors.set(PaperCranesEffect.PaperColors.ONE), () -> a.paperColors.set(pastel), VIEWS[0]), new Variation("gradient", () -> a.paperColors.set(PaperCranesEffect.PaperColors.GRADIENT), () -> a.paperColors.set(pastel), VIEWS[0]), new Variation("swarm", () -> a.flight.set(PaperCranesEffect.Flight.SWARM), () -> a.flight.set(orbit), VIEWS[0]), new Variation("figure_eight", () -> a.flight.set(PaperCranesEffect.Flight.FIGURE_EIGHT), () -> a.flight.set(orbit), VIEWS[0]), new Variation("flap_200", () -> a.flapSpeed.set(200.0), () -> a.flapSpeed.set(100.0)), new Variation("no_texture", () -> a.paperTexture.set(false), () -> a.paperTexture.set(true)), new Variation("size_150", () -> a.size.set(150.0), () -> a.size.set(100.0), VIEWS[0])};
        }
        if (t == EffectType.TAROT) {
            TarotEffect a = (TarotEffect)aura.getEffect(t);
            TarotEffect.paintArtForTest();
            Cards.Design celestial = Cards.Design.CELESTIAL;
            Cards.Symbols sky = Cards.Symbols.SKY;
            TarotEffect.Arrangement arc = TarotEffect.Arrangement.ARC;
            return new Variation[]{new Variation("flipping", () -> a.flipEvery.set(3.0), () -> a.flipEvery.set(5.0), VIEWS[1], 69), new Variation("backs", () -> {}, () -> {}, new double[]{0.0, 0.0, 3.2}), new Variation("floral", () -> a.design.set(Cards.Design.FLORAL), () -> a.design.set(celestial)), new Variation("minimal", () -> a.design.set(Cards.Design.MINIMAL), () -> a.design.set(celestial)), new Variation("fate", () -> a.symbols.set(Cards.Symbols.FATE), () -> a.symbols.set(sky)), new Variation("mixed_5", () -> {
                a.symbols.set(Cards.Symbols.MIXED);
                a.cards.set(5.0);
            }, () -> {
                a.symbols.set(sky);
                a.cards.set(3.0);
            }, VIEWS[0]), new Variation("orbit", () -> a.arrangement.set(TarotEffect.Arrangement.ORBIT), () -> a.arrangement.set(arc), VIEWS[0]), new Variation("crown", () -> a.arrangement.set(TarotEffect.Arrangement.CROWN), () -> a.arrangement.set(arc), VIEWS[0]), new Variation("silver", () -> a.foil.set(Cards.Foil.SILVER), () -> a.foil.set(Cards.Foil.GOLD)), new Variation("rose_gold", () -> a.foil.set(Cards.Foil.ROSE_GOLD), () -> a.foil.set(Cards.Foil.GOLD)), new Variation("size_150", () -> a.size.set(150.0), () -> a.size.set(100.0), VIEWS[0])};
        }
        return new Variation[0];
    }

    private static String withRate(GlitchFrameEffect a, double rate) {
        double before = a.rate.get();
        a.rate.set(rate);
        String s = a.burstsForTest();
        a.rate.set(before);
        return s;
    }

    private static void lift(double dy) {
        Entity e;
        Minecraft mc = Minecraft.func_71410_x();
        Entity entity = e = mc.field_71441_e == null ? null : mc.field_71441_e.func_73045_a(-4242);
        if (e != null) {
            e.func_70107_b(0.5, 4.0 + dy, 3.7);
            e.field_70142_S = e.field_70169_q = e.field_70165_t;
            e.field_70137_T = e.field_70167_r = e.field_70163_u;
            e.field_70136_U = e.field_70166_s = e.field_70161_v;
        }
    }

    private static int tour(Minecraft mc, TargetAuraModule aura, EffectType t) {
        String n = t.name().toLowerCase(Locale.ROOT);
        switch (tourStep++) {
            case 0: {
                aura.effect.set(t);
                aura.range.set(4.0);
                AuraSelfTest.look(mc, VIEWS[0]);
                aura.onWorldChange();
                return 4;
            }
            case 1: {
                SelfTest.screenshot(mc, "auras_" + n + "_intro");
                return 26;
            }
            case 2: {
                SelfTest.screenshot(mc, "auras_" + n + "_front");
                SelfTest.report(String.format(Locale.ROOT, "auras: %s front: %.3f ms/frame, %d aura(s)", t.displayName(), Float.valueOf(aura.getRenderMillis()), aura.getActiveAuraCount()));
                AuraSelfTest.heights(aura, t, "front");
                AuraSelfTest.look(mc, VIEWS[1]);
                return 20;
            }
            case 3: {
                SelfTest.screenshot(mc, "auras_" + n + "_close");
                AuraSelfTest.look(mc, VIEWS[2]);
                return 20;
            }
            case 4: {
                SelfTest.screenshot(mc, "auras_" + n + "_side");
                AuraSelfTest.look(mc, VIEWS[3]);
                return 20;
            }
            case 5: {
                SelfTest.screenshot(mc, "auras_" + n + "_above");
                SelfTest.command(mc, "/time set 18000");
                AuraSelfTest.look(mc, VIEWS[0]);
                return 40;
            }
            case 6: {
                SelfTest.screenshot(mc, "auras_" + n + "_night");
                SelfTest.command(mc, "/time set 6000");
                aura.linger.set(3.0);
                second = new EntityOtherPlayerMP((World)mc.field_71441_e, new GameProfile(UUID.randomUUID(), "Target 2"));
                second.func_70080_a(2.3, 4.0, 3.7, 160.0f, 0.0f);
                AuraSelfTest.second.field_70761_aq = 160.0f;
                AuraSelfTest.second.field_70759_as = 160.0f;
                mc.field_71441_e.func_73027_a(-4243, (Entity)second);
                return 10;
            }
            case 7: {
                double dx = 1.7999999999999998;
                double dy = -0.46999999999999975;
                double dz = 3.2;
                float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
                float pitch = (float)(-(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));
                SelfTest.aim(mc, yaw, pitch);
                return 40;
            }
            case 8: {
                SelfTest.report(String.format(Locale.ROOT, "auras: %s with %d auras (the target and the last one lingering): %.3f ms/frame (budget 0.5)", t.displayName(), aura.getActiveAuraCount(), Float.valueOf(aura.getRenderMillis())));
                SelfTest.screenshot(mc, "auras_" + n + "_two");
                mc.field_71441_e.func_73028_b(-4243);
                second = null;
                aura.linger.set(1.0);
                AuraSelfTest.look(mc, VIEWS[0]);
                aura.onWorldChange();
                return 30;
            }
            case 9: {
                SelfTest.aim(mc, 32.0f, 8.0f);
                return 23;
            }
            case 10: {
                SelfTest.report("auras: " + t.displayName() + " fading out: " + aura.outroForTest());
                SelfTest.screenshot(mc, "auras_" + n + "_outro");
                SelfTest.aim(mc, 0.0f, 8.0f);
                variations = AuraSelfTest.variationsOf(aura, t);
                variation = 0;
                return 15;
            }
            case 11: {
                if (variation >= variations.length) {
                    AuraSelfTest.look(mc, VIEWS[0]);
                    mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                    tourStep = 13;
                    return 15;
                }
                AuraSelfTest.look(mc, AuraSelfTest.variations[AuraSelfTest.variation].view);
                AuraSelfTest.variations[AuraSelfTest.variation].apply.run();
                aura.onWorldChange();
                return AuraSelfTest.variations[AuraSelfTest.variation].wait;
            }
            case 12: {
                SelfTest.screenshot(mc, "auras_" + n + "_" + AuraSelfTest.variations[AuraSelfTest.variation].name);
                SelfTest.report(String.format(Locale.ROOT, "auras: %s, %s: %.3f ms/frame", t.displayName(), AuraSelfTest.variations[AuraSelfTest.variation].name, Float.valueOf(aura.getRenderMillis())));
                AuraSelfTest.heights(aura, t, AuraSelfTest.variations[AuraSelfTest.variation].name);
                AuraSelfTest.variations[AuraSelfTest.variation].undo.run();
                ++variation;
                tourStep = 11;
                return 1;
            }
            case 13: {
                SelfTest.screen(mc).selectModuleForTest("target_aura");
                SelfTest.screen(mc).expandGroupsForTest(true);
                SelfTest.screen(mc).scrollToTopForTest();
                return 30;
            }
            case 14: {
                SelfTest.screenshot(mc, "auras_" + n + "_menu");
                SelfTest.screen(mc).expandGroupsForTest(false);
                mc.func_147108_a(null);
                return -1;
            }
        }
        return -1;
    }

    private static void heights(TargetAuraModule aura, EffectType t, String when) {
        EffectContext c = aura.contextForTest();
        if (c != null && t == EffectType.LIQUID_CHROME && ("front".equals(when) || "ring".equals(when) || "low".equals(when) || "high".equals(when))) {
            SelfTest.report("auras: Liquid Chrome, " + when + ": " + ((LiquidChromeEffect)aura.getEffect(t)).stateForTest());
        }
        if (c != null && t == EffectType.DOODLE && ("front".equals(when) || "marker".equals(when) || "crown".equals(when))) {
            SelfTest.report("auras: Doodle, " + when + ": " + ((DoodleEffect)aura.getEffect(t)).stateForTest(c));
        }
        if (c != null && t == EffectType.SHADOW_VEIL && ("front".equals(when) || "dense".equals(when))) {
            SelfTest.report("auras: Shadow Veil, " + when + ": " + ((ShadowVeilEffect)aura.getEffect(t)).stateForTest(c) + " (expected at most the cap)");
        }
        if (c != null && t == EffectType.ROSE_WINDOW && ("front".equals(when) || "body".equals(when) || "size_150".equals(when))) {
            SelfTest.report("auras: Rose Window, " + when + ": " + ((RoseWindowEffect)aura.getEffect(t)).stateForTest(c) + " (expected 0.40 behind; with a name tag, the top under it)");
        }
        if (c != null && t == EffectType.INK_ENSO && ("front".equals(when) || "painting".equals(when) || "stamping".equals(when))) {
            SelfTest.report("auras: Ink Enso, " + when + ": " + ((InkEnsoEffect)aura.getEffect(t)).stateForTest(c));
        }
        if (c != null && t == EffectType.PAPER_CRANES && ("front".equals(when) || "perched".equals(when))) {
            SelfTest.report("auras: Paper Cranes, " + when + ": " + ((PaperCranesEffect)aura.getEffect(t)).stateForTest(c) + " (perched: about 1.45 up, 0.3 out)");
        }
        if (c != null && t == EffectType.TAROT && ("front".equals(when) || "flipping".equals(when) || "mixed_5".equals(when))) {
            SelfTest.report("auras: Tarot, " + when + ": " + ((TarotEffect)aura.getEffect(t)).stateForTest());
        }
        if (c != null && t == EffectType.THORN_CROWN && ("front".equals(when) || "air".equals(when) || when.startsWith("height"))) {
            SelfTest.report("auras: Thorn Crown, " + when + ": " + ((ThornCrownEffect)aura.getEffect(t)).layoutForTest(c) + String.format(Locale.ROOT, " (head top %.2f)", Float.valueOf(c.headTop)));
        }
        if (c == null || t != EffectType.ARMILLARY) {
            return;
        }
        ArmillaryEffect a = (ArmillaryEffect)aura.getEffect(t);
        if ("front".equals(when)) {
            SelfTest.report(String.format(Locale.ROOT, "auras: Armillary's star %.2f above the feet (head top %.2f, name tag %.2f-%.2f: expected between the head and the name)", a.starHeightForTest(c), Float.valueOf(c.headTop), Float.valueOf(c.nameBottom), Float.valueOf(c.nameTop)));
        } else if ("head".equals(when)) {
            SelfTest.report(String.format(Locale.ROOT, "auras: Armillary above the head: its lowest point %.2f above the feet (name tag top %.2f: expected above it)", a.bottomForTest(c), Float.valueOf(c.nameTop)));
        }
    }

    private static String keepNumbers() {
        Camera cam = new Camera();
        cam.posX = 0.0;
        cam.posY = 1.62;
        cam.posZ = 0.0;
        cam.forwardX = 0.0;
        cam.forwardY = 0.0;
        cam.forwardZ = 1.0;
        cam.rightX = -1.0;
        cam.rightY = 0.0;
        cam.rightZ = 0.0;
        cam.upX = 0.0;
        cam.upY = 1.0;
        cam.upZ = 0.0;
        KeepVisible k = new KeepVisible();
        k.set(cam, 0.0, 0.0, 3.0, 0.6f, 1.8f, true, 0.3f, 0.35f);
        return String.format(Locale.ROOT, "in the way %.2f, hugging the body %.2f, behind %.2f, to the side %.2f, a dark part in front %.2f, close in front of the face %.2f, beside the face %.2f (expected 0.30, 1.00, 1.00, 1.00, 0.35, 0.30, 1.00)", Float.valueOf(k.solid(0.0, 1.2, 1.8)), Float.valueOf(k.solid(0.0, 1.2, 2.55)), Float.valueOf(k.solid(0.0, 1.2, 3.5)), Float.valueOf(k.solid(1.6, 1.2, 1.8)), Float.valueOf(k.dark(0.0, 1.0, 2.6, 0.8f)), Float.valueOf(k.face(0.0, 1.6, 2.58)), Float.valueOf(k.face(0.62, 1.6, 3.0)));
    }

    private static void look(Minecraft mc, double[] offset) {
        double x = 0.5 + offset[0];
        double y = 4.0 + offset[1];
        double z = 3.7 + offset[2];
        double dx = 0.5 - x;
        double dy = 5.15 - (y + 1.62);
        double dz = 3.7 - z;
        float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float)(-(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));
        if (offset[1] > 0.3) {
            mc.field_71439_g.field_71075_bZ.field_75100_b = true;
            mc.field_71439_g.func_71016_p();
        } else {
            SelfTest.stopFlying(mc);
        }
        SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.3f %.3f %.3f %.2f %.2f", x, y, z, Float.valueOf(yaw), Float.valueOf(pitch)));
        SelfTest.aim(mc, yaw, pitch);
        mc.field_71456_v.func_146158_b().func_146231_a();
    }

    static {
        VIEWS = new double[][]{{0.0, 0.0, -3.2}, {0.0, 0.1, -1.7}, {1.9, 0.2, -0.5}, {0.7, 1.7, -1.5}};
        VIEW_NAMES = new String[]{"front", "close", "side", "above"};
        CHAIN_MATERIALS = new Material[]{Material.GOLD, Material.SILVER, Material.IRON, Material.OBSIDIAN, Material.CUSTOM};
        QUERIES = new String[][]{{"brambles", "Thorn Crown"}, {"sumi-e", "Ink Enso"}, {"origami", "Paper Cranes"}, {"stained glass", "Rose Window"}, {"datamosh", "Glitch Frame"}, {"mercury", "Liquid Chrome"}, {"demon", "Shadow Veil"}, {"steampunk", "Armillary"}, {"arcana", "Tarot"}, {"cartoon", "Doodle"}, {"glyph set", "Glitch Frame's Glyph Set"}, {"seal design", "Ink Enso's Seal Design"}, {"metal tint", "Armillary's Metal Tint"}, {"falling petals", "Thorn Crown's Falling Petals"}};
        effectBefore = EffectType.ORBIT_RINGS;
        ONLY = String.valueOf(System.getProperty("furiahsvisuals.selftest.only")).toLowerCase(Locale.ROOT);
        tourStyles = new EffectType[0];
    }

    static final class Board {
        private static final int LAT = 18;
        private static final int LON = 32;
        private final Camera cam = new Camera();

        Board() {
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
                this.cam.captureModelView();
                Vfx.setCamera(this.cam);
                for (int i = 0; i < 15; ++i) {
                    Material m = i < 10 ? Material.values()[i] : Material.CUSTOM;
                    Finish f = i < 10 ? Finish.METALLIC : Finish.values()[i - 10];
                    boolean glass = m.translucent(f);
                    RenderState.translucent(!glass);
                    int row = i / 5;
                    int col = i % 5;
                    double cx = 1.6 - (double)col * 0.55 - rm.field_78730_l;
                    double cy = 6.17 - (double)row * 0.55 - rm.field_78731_m;
                    double cz = 3.5 - rm.field_78728_n;
                    MeshBatch.begin(m, f, 1.0f, 0.16f, -1, true, !glass);
                    Board.sphere(cx, cy, cz, 0.21, i < 10 ? -1 : -12874753);
                    MeshBatch.end();
                }
            }
            finally {
                RenderState.end();
            }
        }

        private static void sphere(double cx, double cy, double cz, double r, int color) {
            int a;
            int base = MeshBatch.stage(627);
            for (a = 0; a <= 18; ++a) {
                double th = Math.PI * (double)a / 18.0;
                for (int b = 0; b <= 32; ++b) {
                    double ph = Math.PI * 2 * (double)b / 32.0;
                    double nx = Math.sin(th) * Math.cos(ph);
                    double ny = Math.cos(th);
                    double nz = Math.sin(th) * Math.sin(ph);
                    MeshBatch.vertex(base + a * 33 + b, cx + nx * r, cy + ny * r, cz + nz * r, nx, ny, nz, color, 0.0f);
                }
            }
            for (a = 0; a < 18; ++a) {
                for (int b = 0; b < 32; ++b) {
                    int i = base + a * 33 + b;
                    MeshBatch.quad(i, i + 32 + 1, i + 32 + 2, i + 1);
                }
            }
        }
    }

    static final class StrokeBoard {
        private static final Strokes.Tool[] TOOLS = Strokes.Tool.values();
        private static final int[] COLORS = new int[]{-15461356, -12961222, -13668371, -723728};
        private final Camera cam = new Camera();
        private final Strokes.Style style = new Strokes.Style();

        StrokeBoard() {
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
                this.cam.captureModelView();
                Vfx.setCamera(this.cam);
                RenderState.translucent(false);
                double t = (double)System.nanoTime() / 1.0E9;
                double[] x = Strokes.X;
                double[] y = Strokes.Y;
                double[] z = Strokes.Z;
                for (int row = 0; row < 4; ++row) {
                    for (int col = 0; col < 5; ++col) {
                        double cx = 1.6 - (double)col * 0.55 - rm.field_78730_l;
                        double cy = 6.3 - (double)row * 0.4 - rm.field_78731_m;
                        double cz = 3.5 - rm.field_78728_n;
                        int n = 28;
                        for (int i = 0; i < n; ++i) {
                            double f = (double)i / (double)(n - 1);
                            x[i] = cx + 0.23 - f * 0.46;
                            y[i] = cy + 0.06 * Math.sin(f * Math.PI * 2.0);
                            z[i] = cz;
                        }
                        if (col == 4) {
                            Strokes.wobble(n, 0.018, (int)(t * 10.0), 0.0, 0.0, 1.0);
                        }
                        this.style.reset();
                        this.style.tool = TOOLS[row];
                        this.style.color = COLORS[row];
                        this.style.width = row == 0 ? 0.09 : 0.045;
                        this.style.tile = 0.25;
                        this.style.progress = col == 1 ? 0.5f : 1.0f;
                        this.style.diffuse = col == 2 ? 0.45f : 0.0f;
                        this.style.erase = col == 3 ? 0.5f : 0.0f;
                        this.style.eraseX = -1.0;
                        this.style.eraseY = 0.0;
                        this.style.eraseZ = 0.0;
                        Strokes.draw(n, this.style);
                    }
                }
                int n = 72;
                double gx = 0.5 - rm.field_78730_l;
                double gy = 4.01 - rm.field_78731_m;
                double gz = 4.1 - rm.field_78728_n;
                for (int i = 0; i < n; ++i) {
                    double a = 0.35 + (double)i / (double)(n - 1) * 5.783185307179586;
                    x[i] = gx + Math.cos(a) * 0.42;
                    y[i] = gy;
                    z[i] = gz + Math.sin(a) * 0.42;
                }
                this.style.reset();
                this.style.tool = Strokes.Tool.BRUSH;
                this.style.color = -15461356;
                this.style.width = 0.12;
                this.style.flat = true;
                this.style.normalX = 0.0;
                this.style.normalY = 1.0;
                this.style.normalZ = 0.0;
                Strokes.draw(n, this.style);
            }
            finally {
                RenderState.end();
            }
        }
    }

    private static final class Variation {
        final String name;
        final Runnable apply;
        final Runnable undo;
        final double[] view;
        final int wait;

        Variation(String name, Runnable apply, Runnable undo) {
            this(name, apply, undo, VIEWS[1]);
        }

        Variation(String name, Runnable apply, Runnable undo, double[] view) {
            this(name, apply, undo, view, 26);
        }

        Variation(String name, Runnable apply, Runnable undo, double[] view, int wait) {
            this.name = name;
            this.apply = apply;
            this.undo = undo;
            this.view = view;
            this.wait = wait;
        }
    }
}


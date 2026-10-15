/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemAxe
 *  net.minecraft.item.ItemBow
 *  net.minecraft.item.ItemFishingRod
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemSword
 */
package com.furiah.visuals.module.glow;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.HitConfirmer;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.glow.GlowParams;
import com.furiah.visuals.module.glow.GlowPresets;
import com.furiah.visuals.module.glow.GlowRenderer;
import com.furiah.visuals.module.glow.PresetCodec;
import com.furiah.visuals.module.glow.ViewModel;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ItemListSetting;
import com.furiah.visuals.setting.ItemRulesSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

public final class GlowModule
extends Module {
    static final BuiltIn[] BUILT_IN = new BuiltIn[]{new BuiltIn("emerald_edge", "Emerald Edge", "A thin mint rim, a soft halo and a smoky trail", ColorSetting.Mode.STATIC, -8519782, -14756192, Direction.EDGE), new BuiltIn("white_aura", "White Aura", "An overexposed rim in a wide, milky halo and trail", ColorSetting.Mode.STATIC, -1, -2694401, Direction.EDGE).set("rim.width", 3.0).set("rim.intensity", 1.2).set("rim.hotCore", 0.9).set("halo.radius", 32.0).set("halo.intensity", 1.0).set("trail.length", 280.0).set("trail.intensity", 0.9).set("trail.spread", 0.6), new BuiltIn("neon_outline", "Neon Outline", "A crisp neon tube around the item, no trail", ColorSetting.Mode.CHROMA, -53905, -13773569, Direction.AROUND).set("rim.width", 3.0).set("rim.softness", 0.1).set("rim.intensity", 1.3).set("rim.hotCore", 0.35).set("halo.radius", 5.0).set("trail.length", 0.0), new BuiltIn("soft_bloom", "Soft Bloom", "No outline: a wide, dreamy bloom", ColorSetting.Mode.STATIC, -19495, -10516, Direction.EDGE).set("rim.width", 0.0).set("halo.radius", 45.0).set("halo.intensity", 0.55).set("halo.falloff", Falloff.EXPONENTIAL.ordinal()).set("trail.length", 150.0), new BuiltIn("ghost_echo", "Ghost Echo", "Swings leave crisp ghost copies behind", ColorSetting.Mode.STATIC, -11668481, -8745729, Direction.EDGE).set("rim.width", 2.0).set("halo.radius", 12.0).set("trail.length", 450.0).set("trail.intensity", 0.9).set("trail.style", TrailStyle.ECHO.ordinal()), new BuiltIn("ember", "Ember", "Flickering flames rising off the item", ColorSetting.Mode.GRADIENT, -24023, -54758, Direction.VERTICAL).set("rim.width", 2.0).set("halo.radius", 22.0).set("halo.intensity", 1.0).set("flow.amount", 0.6).set("flow.direction", FlowDirection.UP.ordinal()).set("flow.scale", 1.2).set("flow.speed", 1.3).set("flicker.amount", 0.3).set("flicker.speed", 9.0), new BuiltIn("heartbeat", "Heartbeat", "Beats like a heart, flashes on every hit", ColorSetting.Mode.STATIC, -53941, -34164, Direction.EDGE).set("rim.width", 2.5).set("halo.radius", 16.0).set("pulse.depth", 0.6).set("pulse.speed", 1.1).set("pulse.shape", PulseShape.HEARTBEAT.ordinal()).set("hitFlash", 1.0), new BuiltIn("inner_light", "Inner Light", "Lit from within, with a golden touch", ColorSetting.Mode.STATIC, -11702, -3920, Direction.EDGE).set("rim.width", 1.5).set("halo.radius", 8.0).set("inner.glow", 0.6).set("inner.tint", 0.15), new BuiltIn("electric", "Electric", "Fast crackling flicker and a light sweeping along it", ColorSetting.Mode.STATIC, -12737025, -4659969, Direction.EDGE).set("rim.width", 2.0).set("halo.radius", 10.0).set("flicker.amount", 0.6).set("flicker.speed", 22.0).set("shimmer", 1.0).set("shimmer.speed", 1.6).set("shimmer.width", 0.12).set("shimmer.pause", 0.5)};
    private static final long SWING_TRAIL_TAIL_NANOS = 150000000L;
    private static final float ECHO_INTERVAL = 0.022222223f;
    public final GlowPresets presets;
    public final BooleanSetting heldItems;
    public final BooleanSetting bareHand;
    public final ModeSetting<OnlyFor> onlyFor;
    public final ItemListSetting customItems;
    public final ItemRulesSetting overrides;
    public final SliderSetting rimWidth;
    public final SliderSetting rimIntensity;
    public final SliderSetting rimSoftness;
    public final SliderSetting hotCore;
    public final ModeSetting<RimColor> rimColorMode;
    public final ColorSetting rimColor;
    public final SliderSetting haloRadius;
    public final SliderSetting haloIntensity;
    public final SliderSetting haloCurve;
    public final ModeSetting<Falloff> haloFalloff;
    public final SliderSetting innerGlow;
    public final SliderSetting itemTint;
    public final SliderSetting trailLength;
    public final SliderSetting trailIntensity;
    public final SliderSetting trailSpread;
    public final ModeSetting<TrailStyle> trailStyle;
    public final BooleanSetting trailOnlySwings;
    public final BooleanSetting trailColorByAge;
    public final SliderSetting pulseDepth;
    public final SliderSetting pulseSpeed;
    public final ModeSetting<PulseShape> pulseShape;
    public final SliderSetting flickerAmount;
    public final SliderSetting flickerSpeed;
    public final SliderSetting flowAmount;
    public final SliderSetting flowScale;
    public final SliderSetting flowSpeed;
    public final ModeSetting<FlowDirection> flowDirection;
    public final BooleanSetting shimmer;
    public final SliderSetting shimmerSpeed;
    public final SliderSetting shimmerWidth;
    public final SliderSetting shimmerPause;
    public final BooleanSetting hitFlash;
    public final SliderSetting hitFlashAmount;
    public final SliderSetting hitFlashDuration;
    public final SliderSetting targetBoost;
    public final ColorSetting color;
    public final ModeSetting<Direction> direction;
    public final ModeSetting<Blend> blend;
    public final SliderSetting opacity;
    public final ModeSetting<Quality> quality;
    public final SliderSetting alphaCutoff;
    private final List<Setting> presetSettings = new ArrayList<Setting>();
    private final int rimWidthI;
    private final int rimIntensityI;
    private final int rimSoftnessI;
    private final int hotCoreI;
    private final int haloRadiusI;
    private final int haloIntensityI;
    private final int haloFalloffI;
    private final int haloCurveI;
    private final int innerGlowI;
    private final int itemTintI;
    private final int trailLengthI;
    private final int trailIntensityI;
    private final int trailSpreadI;
    private final int trailStyleI;
    private final int pulseDepthI;
    private final int pulseSpeedI;
    private final int pulseShapeI;
    private final int flickerAmountI;
    private final int flickerSpeedI;
    private final int flowAmountI;
    private final int flowScaleI;
    private final int flowSpeedI;
    private final int flowDirectionI;
    private final int shimmerI;
    private final int shimmerSpeedI;
    private final int shimmerWidthI;
    private final int shimmerPauseI;
    private final int hitFlashI;
    private final int hitFlashAmountI;
    private final int hitFlashDurationI;
    private final int targetBoostI;
    private final GlowRenderer renderer = new GlowRenderer();
    private final GlowParams params = new GlowParams();
    private final int[] steps;
    private int[] lookOverride;
    private long lastFrameNanos;
    private long frames;
    private long lastFilledNanos;
    private long lastActiveNanos;
    private float echoClock;
    private float pulseClock;
    private float flickerClock;
    private float flowClock;
    private float shimmerClock;
    private float boostLevel;
    private long flashStart;
    private int flashCount;
    private long infoRequested;
    private boolean forceMeasuring;
    private TargetAuraModule targetAura;
    private final float[] hsv = new float[3];
    private final Module.Notice noWorld = new Module.Notice("Join a world to see the glow live on your hand while you change it.", false);
    private final Module.Notice shaderPack = new Module.Notice("Glow is paused while an OptiFine shader pack is on (shader packs draw the hand their own way). Turn the shader pack off to use it.", true);
    private Module.Notice unsupported;
    private Module.Notice simulatedNotice;

    static BuiltIn builtIn(String id) {
        for (BuiltIn b : BUILT_IN) {
            if (!b.id.equals(id)) continue;
            return b;
        }
        return null;
    }

    public GlowModule() {
        super("glow", "Glow", "Your held item or bare hand glows.", true);
        this.presets = this.add(new GlowPresets(this));
        this.heldItems = (BooleanSetting)this.add(new BooleanSetting("heldItems", "Glow Held Items", "The item in your hand glows.", true).group("Target"));
        this.bareHand = (BooleanSetting)this.add(new BooleanSetting("bareHand", "Glow Bare Hand", "Your arm glows when you hold nothing.", true).group("Target"));
        this.onlyFor = (ModeSetting)this.add(((ModeSetting)new ModeSetting<OnlyFor>("onlyFor", "Only For", "Which held items glow.", OnlyFor.class, OnlyFor.ALL).group("Target")).visibleWhen(GlowModule.on(this.heldItems)));
        this.customItems = (ItemListSetting)this.add(((ItemListSetting)new ItemListSetting("customItems", "Items", "The items that glow with Custom list.").group("Target")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return GlowModule.this.heldItems.get() && GlowModule.this.onlyFor.get() == OnlyFor.CUSTOM;
            }
        }));
        this.overrides = (ItemRulesSetting)this.add(new ItemRulesSetting("overrides", "Per-Item Overrides", "Give single items their own preset or colors (a bow blue, a sword red).", this.presets).group("Target"));
        this.rimWidth = (SliderSetting)this.preset(new SliderSetting("rim.width", "Width", "How wide the bright line around the item is (0: no rim).", 0.0, 6.0, 2.5, 0.1).unit(" px").group("Rim"));
        this.rimIntensity = (SliderSetting)this.preset(new SliderSetting("rim.intensity", "Intensity", "How bright the rim is.", 0.0, 2.0, 1.0, 0.05).group("Rim"));
        this.rimSoftness = (SliderSetting)this.preset(new SliderSetting("rim.softness", "Softness", "How softly the rim's outer edge fades.", 0.0, 1.0, 0.3, 0.05).group("Rim"));
        this.hotCore = (SliderSetting)this.preset(new SliderSetting("rim.hotCore", "Hot Core", "Pushes the rim towards white right at the outline.", 0.0, 1.0, 0.5, 0.05).group("Rim"));
        this.rimColorMode = (ModeSetting)this.add(new ModeSetting<RimColor>("rim.colorMode", "Rim Color", "The rim's color.", RimColor.class, RimColor.SAME).group("Rim"));
        this.rimColor = (ColorSetting)this.add(((ColorSetting)new ColorSetting("rim.color", "Rim Own Color", "The rim's own color.", ColorSetting.Mode.STATIC, -1, -4194346, 1.0).secondary().group("Rim")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return GlowModule.this.rimColorMode.get() == RimColor.OWN;
            }
        }));
        this.haloRadius = (SliderSetting)this.preset(new SliderSetting("halo.radius", "Radius", "How far the soft glow reaches (0: no halo).", 0.0, 64.0, 14.0, 1.0).unit(" px").group("Halo"));
        this.haloIntensity = (SliderSetting)this.preset(new SliderSetting("halo.intensity", "Intensity", "How bright the halo is.", 0.0, 2.0, 0.8, 0.05).group("Halo"));
        this.haloFalloff = (ModeSetting)this.preset(new ModeSetting<Falloff>("halo.falloff", "Falloff", "How the halo fades with distance.", Falloff.class, Falloff.SMOOTH).group("Halo"));
        this.haloCurve = (SliderSetting)this.preset(new SliderSetting("halo.curve", "Curve", "Below 1 a fuller halo, above 1 a tighter one.", 0.3, 3.0, 1.0, 0.05).unit("x").group("Halo"));
        this.innerGlow = (SliderSetting)this.preset(new SliderSetting("inner.glow", "Inner Glow", "The glow also covers the item itself.", 0.0, 1.0, 0.0, 0.05).group("Inside the item"));
        this.itemTint = (SliderSetting)this.preset(new SliderSetting("inner.tint", "Item Tint", "Tints the item's own texture (0 keeps it as it is).", 0.0, 1.0, 0.0, 0.05).group("Inside the item"));
        this.trailLength = (SliderSetting)this.preset(new SliderSetting("trail.length", "Length", "How long the trail takes to fade (0: no trail).", 0.0, 800.0, 200.0, 10.0).unit(" ms").group("Trail"));
        BooleanSupplier trailOn = GlowModule.above(this.trailLength);
        this.trailIntensity = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("trail.intensity", "Intensity", "How bright the trail is.", 0.0, 2.0, 0.8, 0.05).group("Trail")).visibleWhen(trailOn));
        this.trailSpread = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("trail.spread", "Spread", "How much the smoke spreads and swells as it fades.", 0.0, 1.0, 0.4, 0.05).group("Trail")).visibleWhen(trailOn));
        this.trailStyle = (ModeSetting)this.preset(((ModeSetting)new ModeSetting<TrailStyle>("trail.style", "Style", "Smoke smears or crisp echoes.", TrailStyle.class, TrailStyle.SMOKE).group("Trail")).visibleWhen(trailOn));
        this.trailOnlySwings = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("trail.onlySwings", "Only During Swings And Switches", "No trail from walking or turning: only from swings and item switches.", false).group("Trail")).visibleWhen(trailOn));
        this.trailColorByAge = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("trail.colorByAge", "Color By Age", "With a gradient: a fresh trail has color A and turns into color B as it fades.", false).group("Trail")).visibleWhen(trailOn));
        this.pulseDepth = (SliderSetting)this.preset(new SliderSetting("pulse.depth", "Pulse", "How strongly the glow pulses (0: off).", 0.0, 1.0, 0.0, 0.05).group("Animation"));
        BooleanSupplier pulseOn = GlowModule.above(this.pulseDepth);
        this.pulseSpeed = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("pulse.speed", "Pulse Speed", "Pulses per second.", 0.1, 4.0, 1.0, 0.05).unit(" Hz").group("Animation")).visibleWhen(pulseOn));
        this.pulseShape = (ModeSetting)this.preset(((ModeSetting)new ModeSetting<PulseShape>("pulse.shape", "Pulse Shape", "Breathing or a heartbeat.", PulseShape.class, PulseShape.SINE).group("Animation")).visibleWhen(pulseOn));
        this.flickerAmount = (SliderSetting)this.preset(new SliderSetting("flicker.amount", "Flicker", "Random flicker, like a flame or a faulty neon (0: off).", 0.0, 1.0, 0.0, 0.05).group("Animation"));
        this.flickerSpeed = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("flicker.speed", "Flicker Speed", "How fast it flickers.", 1.0, 30.0, 12.0, 0.5).unit(" Hz").group("Animation")).visibleWhen(GlowModule.above(this.flickerAmount)));
        this.flowAmount = (SliderSetting)this.preset(new SliderSetting("flow.amount", "Flow Noise", "The glow drifts through moving noise (0: off).", 0.0, 1.0, 0.0, 0.05).group("Animation"));
        BooleanSupplier flowOn = GlowModule.above(this.flowAmount);
        this.flowScale = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("flow.scale", "Flow Scale", "Size of the noise.", 0.25, 4.0, 1.0, 0.05).unit("x").group("Animation")).visibleWhen(flowOn));
        this.flowSpeed = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("flow.speed", "Flow Speed", "How fast the noise moves.", 0.1, 3.0, 1.0, 0.05).unit("x").group("Animation")).visibleWhen(flowOn));
        this.flowDirection = (ModeSetting)this.preset(((ModeSetting)new ModeSetting<FlowDirection>("flow.direction", "Flow Direction", "Where the noise moves.", FlowDirection.class, FlowDirection.UP).group("Animation")).visibleWhen(flowOn));
        this.shimmer = (BooleanSetting)this.preset(new BooleanSetting("shimmer", "Shimmer", "A highlight sweeps along the rim now and then.", false).group("Animation"));
        BooleanSupplier shimmerOn = GlowModule.on(this.shimmer);
        this.shimmerSpeed = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("shimmer.speed", "Shimmer Speed", "How fast the highlight sweeps.", 0.2, 3.0, 1.0, 0.05).unit("x").group("Animation")).visibleWhen(shimmerOn));
        this.shimmerWidth = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("shimmer.width", "Shimmer Width", "How wide the highlight is.", 0.05, 0.5, 0.15, 0.01).group("Animation")).visibleWhen(shimmerOn));
        this.shimmerPause = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("shimmer.pause", "Shimmer Pause", "Rest between sweeps.", 0.0, 3.0, 0.8, 0.05).unit("s").group("Animation")).visibleWhen(shimmerOn));
        this.hitFlash = (BooleanSetting)this.preset(new BooleanSetting("hitFlash", "Hit Flash", "Flashes brighter and whiter on every confirmed hit (works while Hit Effect is off too).", false).group("Reactive"));
        this.hitFlashAmount = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("hitFlash.amount", "Flash Amount", "How strong the flash is.", 0.1, 2.0, 1.0, 0.05).group("Reactive")).visibleWhen(GlowModule.on(this.hitFlash)));
        this.hitFlashDuration = (SliderSetting)this.preset(((SliderSetting)new SliderSetting("hitFlash.duration", "Flash Duration", "How long the flash takes to fade.", 50.0, 800.0, 250.0, 10.0).unit(" ms").group("Reactive")).visibleWhen(GlowModule.on(this.hitFlash)));
        this.targetBoost = (SliderSetting)this.preset(new SliderSetting("targetBoost", "Target Boost", "Brighter and bigger while Target Aura has a target (works while Target Aura is off too; 0: off).", 0.0, 1.0, 0.0, 0.05).group("Reactive"));
        this.color = (ColorSetting)this.add(new ColorSetting("color", "Glow Color", "The glow's color (Global follows the Global Color).", -8519782).group("Color"));
        this.direction = (ModeSetting)this.add(((ModeSetting)new ModeSetting<Direction>("color.direction", "Gradient Direction", "Where a gradient's colors run (chroma's spread uses it too).", Direction.class, Direction.EDGE).group("Color")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return GlowModule.this.color.getEffectiveMode() != ColorSetting.Mode.STATIC || GlowModule.this.rimColorMode.get() == RimColor.OWN && GlowModule.this.rimColor.getEffectiveMode() != ColorSetting.Mode.STATIC;
            }
        }));
        this.blend = (ModeSetting)this.add(new ModeSetting<Blend>("render.blend", "Blend Mode", "How the glow mixes with the scene.", Blend.class, Blend.ADDITIVE).group("Rendering"));
        this.opacity = (SliderSetting)this.add(new SliderSetting("render.opacity", "Opacity", "Fades the whole glow.", 0.0, 1.0, 1.0, 0.05).group("Rendering"));
        this.quality = (ModeSetting)this.add(new ModeSetting<Quality>("render.quality", "Quality", "Resolution of the blur (and of the mask on High).", Quality.class, Quality.MEDIUM).group("Rendering"));
        this.alphaCutoff = (SliderSetting)this.add(new SliderSetting("render.alphaCutoff", "Alpha Cutoff (Advanced)", "How opaque a pixel of the item's texture must be to count as part of it.", 0.01, 0.9, 0.1, 0.01).group("Rendering"));
        this.rimWidthI = this.index(this.rimWidth);
        this.rimIntensityI = this.index(this.rimIntensity);
        this.rimSoftnessI = this.index(this.rimSoftness);
        this.hotCoreI = this.index(this.hotCore);
        this.haloRadiusI = this.index(this.haloRadius);
        this.haloIntensityI = this.index(this.haloIntensity);
        this.haloFalloffI = this.index(this.haloFalloff);
        this.haloCurveI = this.index(this.haloCurve);
        this.innerGlowI = this.index(this.innerGlow);
        this.itemTintI = this.index(this.itemTint);
        this.trailLengthI = this.index(this.trailLength);
        this.trailIntensityI = this.index(this.trailIntensity);
        this.trailSpreadI = this.index(this.trailSpread);
        this.trailStyleI = this.index(this.trailStyle);
        this.pulseDepthI = this.index(this.pulseDepth);
        this.pulseSpeedI = this.index(this.pulseSpeed);
        this.pulseShapeI = this.index(this.pulseShape);
        this.flickerAmountI = this.index(this.flickerAmount);
        this.flickerSpeedI = this.index(this.flickerSpeed);
        this.flowAmountI = this.index(this.flowAmount);
        this.flowScaleI = this.index(this.flowScale);
        this.flowSpeedI = this.index(this.flowSpeed);
        this.flowDirectionI = this.index(this.flowDirection);
        this.shimmerI = this.index(this.shimmer);
        this.shimmerSpeedI = this.index(this.shimmerSpeed);
        this.shimmerWidthI = this.index(this.shimmerWidth);
        this.shimmerPauseI = this.index(this.shimmerPause);
        this.hitFlashI = this.index(this.hitFlash);
        this.hitFlashAmountI = this.index(this.hitFlashAmount);
        this.hitFlashDurationI = this.index(this.hitFlashDuration);
        this.targetBoostI = this.index(this.targetBoost);
        this.steps = new int[this.presetSettings.size()];
        for (BuiltIn b : BUILT_IN) {
            b.steps = new int[this.presetSettings.size()];
            for (int i = 0; i < this.presetSettings.size(); ++i) {
                Setting s = this.presetSettings.get(i);
                Double v = b.values.get(s.getId());
                b.steps[i] = v == null ? PresetCodec.defaultStepOf(s) : GlowModule.valueToStep(s, v);
            }
        }
        FuriahsVisuals.instance.getHitConfirmer().addListener(new HitConfirmer.Listener(){

            @Override
            public void onConfirmedHit(HitConfirmer.Attack attack) {
                if (GlowModule.this.isEnabled() && GlowModule.this.look(GlowModule.this.hitFlashI) > 0.5) {
                    GlowModule.this.flashStart = GameClock.nanos();
                    GlowModule.this.flashCount++;
                }
            }
        });
        this.quality.addListener(new Runnable(){

            @Override
            public void run() {
                GlowModule.this.renderer.clearTrail();
            }
        });
    }

    private <S extends Setting> S preset(S setting) {
        this.presetSettings.add(setting);
        return this.add(setting);
    }

    private int index(Setting s) {
        return this.presetSettings.indexOf(s);
    }

    private static int valueToStep(Setting s, double v) {
        if (s instanceof SliderSetting) {
            SliderSetting slider = (SliderSetting)s;
            return (int)Math.round((v - slider.getMin()) / slider.getStep());
        }
        return (int)Math.round(v);
    }

    private static BooleanSupplier on(final BooleanSetting b) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return b.get();
            }
        };
    }

    private static BooleanSupplier above(final SliderSetting s) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return s.get() > s.getMin();
            }
        };
    }

    int[] currentSteps() {
        for (int i = 0; i < this.steps.length; ++i) {
            this.steps[i] = PresetCodec.stepOf(this.presetSettings.get(i));
        }
        return this.steps;
    }

    int[] completeSteps(int[] code) {
        int[] full = new int[this.presetSettings.size()];
        for (int i = 0; i < full.length; ++i) {
            full[i] = i < code.length ? code[i] : PresetCodec.defaultStepOf(this.presetSettings.get(i));
        }
        return full;
    }

    void applySteps(int[] values) {
        for (int i = 0; i < this.presetSettings.size() && i < values.length; ++i) {
            PresetCodec.apply(this.presetSettings.get(i), values[i]);
        }
    }

    void applyColor(ColorSetting.Mode mode, int a, int b, int dir) {
        this.color.setMode(mode);
        if (mode != ColorSetting.Mode.GLOBAL) {
            this.color.setColorA(a | 0xFF000000);
            this.color.setColorB(b | 0xFF000000);
        }
        this.direction.setIndex(Math.max(0, Math.min(Direction.values().length - 1, dir)));
    }

    String capture(String name) {
        PresetCodec.Preset p = new PresetCodec.Preset();
        p.name = name;
        p.steps = (int[])this.currentSteps().clone();
        p.hasColor = true;
        p.mode = this.color.getMode();
        p.colorA = this.color.getColorA();
        p.colorB = this.color.getColorB();
        p.direction = this.direction.getIndex();
        return PresetCodec.encode(p);
    }

    String encodeBuiltIn(BuiltIn b) {
        PresetCodec.Preset p = new PresetCodec.Preset();
        p.name = b.name;
        p.steps = b.steps;
        p.hasColor = true;
        p.mode = b.mode;
        p.colorA = b.colorA;
        p.colorB = b.colorB;
        p.direction = b.direction.ordinal();
        return PresetCodec.encode(p);
    }

    private double look(int i) {
        Setting s = this.presetSettings.get(i);
        if (this.lookOverride != null) {
            return PresetCodec.valueOf(s, this.lookOverride[i]);
        }
        if (s instanceof SliderSetting) {
            return ((SliderSetting)s).get();
        }
        if (s instanceof ModeSetting) {
            return ((ModeSetting)s).getIndex();
        }
        return ((BooleanSetting)s).get() ? 1.0 : 0.0;
    }

    private float lookF(int i) {
        return (float)this.look(i);
    }

    public static String idOf(ItemStack stack) {
        return ItemListSetting.idOf(stack);
    }

    private boolean shouldGlow(Minecraft mc, ItemStack stack) {
        if (stack == null) {
            return this.bareHand.get() && !mc.field_71439_g.func_82150_aj();
        }
        if (!this.heldItems.get()) {
            return false;
        }
        switch (this.onlyFor.get()) {
            case WEAPONS: {
                Item item = stack.func_77973_b();
                return item instanceof ItemSword || item instanceof ItemAxe || item instanceof ItemBow || item instanceof ItemFishingRod;
            }
            case CUSTOM: {
                return this.customItems.contains(GlowModule.idOf(stack));
            }
        }
        return true;
    }

    private boolean available() {
        return this.renderer.unavailableReason() == null && !OptiFineCompat.shadersActive();
    }

    @Override
    public void onRenderHand(float partialTicks, int renderPass) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g == null || mc.field_71474_y.field_74337_g || mc.field_71474_y.field_74320_O != 0 || mc.field_71474_y.field_74319_N || mc.field_71442_b == null || mc.field_71442_b.func_78747_a() || !this.available() || !ViewModel.handEnabled(mc)) {
            return;
        }
        Entity view = mc.func_175606_aa();
        if (view instanceof EntityLivingBase && ((EntityLivingBase)view).func_70608_bn()) {
            return;
        }
        ItemStack stack = ViewModel.stack(mc);
        this.renderer.renderMask(mc, partialTicks, this.shouldGlow(mc, stack), this.alphaCutoff.getFloat(), this.quality.get().ordinal());
    }

    @Override
    public void onAfterHand(float partialTicks) {
        Minecraft mc = Minecraft.func_71410_x();
        long now = GameClock.nanos();
        ++this.frames;
        float dt = this.lastFrameNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrameNanos) / 1.0E9f);
        this.lastFrameNanos = now;
        if (!this.renderer.takeMask()) {
            this.renderer.clearTrail();
            return;
        }
        boolean filled = this.renderer.maskFilled();
        if (filled) {
            this.lastFilledNanos = now;
        }
        float trailSeconds = this.trailLength.getFloat() / 1000.0f;
        if (!filled) {
            if (this.renderer.isTrailClean()) {
                return;
            }
            if (trailSeconds <= 0.0f || now - this.lastFilledNanos > (long)((trailSeconds * 1.3f + 0.1f) * 1.0E9f)) {
                this.renderer.clearTrail();
                return;
            }
        }
        this.renderer.setMeasuring(this.forceMeasuring || System.nanoTime() - this.infoRequested < 500000000L);
        this.fillParams(mc, dt, now, filled);
        this.renderer.renderGlow(this.params, dt, this.quality.get().ordinal());
    }

    private void fillParams(Minecraft mc, float dt, long now, boolean filled) {
        boolean allowed;
        boolean active;
        ItemStack stack = ViewModel.stack(mc);
        ItemRulesSetting.Rule rule = stack == null ? null : this.overrides.find(GlowModule.idOf(stack));
        this.lookOverride = rule != null && rule.getPreset() != null ? this.presets.stepsOf(rule.getPreset()) : null;
        GlowParams p = this.params;
        float px = (float)mc.field_71440_d / 1080.0f;
        float pulseGain = 1.0f;
        float pulseSize = 1.0f;
        float depth = this.lookF(this.pulseDepthI);
        this.pulseClock = (this.pulseClock + dt * this.lookF(this.pulseSpeedI)) % 1000.0f;
        if (depth > 0.0f) {
            float phase = this.pulseClock - (float)Math.floor(this.pulseClock);
            float shape = this.look(this.pulseShapeI) >= (double)PulseShape.HEARTBEAT.ordinal() ? GlowModule.heartbeat(phase) : 0.5f + 0.5f * (float)Math.cos((double)phase * Math.PI * 2.0);
            pulseGain = 1.0f - depth + depth * shape;
            pulseSize = 1.0f + 0.3f * depth * (shape - 0.5f);
        }
        float flickerGain = 1.0f;
        float flicker = this.lookF(this.flickerAmountI);
        this.flickerClock = (this.flickerClock + dt * this.lookF(this.flickerSpeedI)) % 4096.0f;
        if (flicker > 0.0f) {
            flickerGain = 1.0f - flicker * 0.75f * GlowModule.smoothNoise(this.flickerClock);
        }
        float flash = this.flashLevel(now);
        boolean target = this.lookF(this.targetBoostI) > 0.0f && this.hasTarget();
        this.boostLevel += ((target ? 1.0f : 0.0f) - this.boostLevel) * (1.0f - (float)Math.exp(-7.0f * dt));
        float boost = this.boostLevel * this.lookF(this.targetBoostI);
        p.rimWidth = this.lookF(this.rimWidthI) * px * (1.0f + 0.25f * boost + 0.15f * Math.min(1.0f, flash));
        p.rimSoftness = this.lookF(this.rimSoftnessI);
        p.rimIntensity = this.lookF(this.rimIntensityI);
        p.hotCore = this.lookF(this.hotCoreI);
        p.haloRadius = this.lookF(this.haloRadiusI) * px * pulseSize * (1.0f + 0.5f * boost + 0.2f * Math.min(1.0f, flash));
        p.haloIntensity = this.lookF(this.haloIntensityI);
        p.haloFalloff = (int)this.look(this.haloFalloffI);
        p.haloCurve = this.lookF(this.haloCurveI);
        p.innerGlow = this.lookF(this.innerGlowI);
        p.itemTint = this.lookF(this.itemTintI);
        p.trailSeconds = this.lookF(this.trailLengthI) / 1000.0f;
        p.trailIntensity = this.lookF(this.trailIntensityI);
        p.trailSpread = this.lookF(this.trailSpreadI);
        p.trailEcho = this.look(this.trailStyleI) >= (double)TrailStyle.ECHO.ordinal();
        p.trailColorByAge = this.trailColorByAge.get();
        EntityPlayerSP me = mc.field_71439_g;
        boolean bl = active = me != null && (me.field_82175_bq || ViewModel.switching(mc));
        if (active) {
            this.lastActiveNanos = now;
        }
        boolean bl2 = allowed = filled && (!this.trailOnlySwings.get() || now - this.lastActiveNanos < 150000000L);
        if (p.trailEcho) {
            boolean due;
            this.echoClock += dt;
            boolean bl3 = due = this.echoClock >= 0.022222223f;
            if (due) {
                this.echoClock = Math.min(0.022222223f, this.echoClock - 0.022222223f);
            }
            p.trailCapture = allowed && due;
        } else {
            p.trailCapture = allowed;
        }
        p.flowAmount = this.lookF(this.flowAmountI);
        p.flowCell = 38.0f * px * this.lookF(this.flowScaleI);
        p.flowTravel = this.flowClock = (this.flowClock + dt * this.lookF(this.flowSpeedI) * 0.9f) % 4096.0f;
        p.flowDirection = (int)this.look(this.flowDirectionI);
        p.shimmerStrength = 0.0f;
        if (this.look(this.shimmerI) > 0.5) {
            float sweep = 0.7f / Math.max(0.05f, this.lookF(this.shimmerSpeedI));
            float cycle = sweep + this.lookF(this.shimmerPauseI);
            this.shimmerClock = (this.shimmerClock + dt) % Math.max(0.05f, cycle);
            if (this.shimmerClock < sweep) {
                p.shimmerPos = -0.25f + 1.5f * (this.shimmerClock / sweep);
                p.shimmerStrength = 1.0f;
            }
            p.shimmerWidth = this.lookF(this.shimmerWidthI);
        }
        p.gain = pulseGain * flickerGain * (1.0f + 0.8f * boost) * (1.0f + 0.9f * flash);
        p.flash = Math.min(1.0f, 0.6f * flash);
        p.opacity = this.opacity.getFloat();
        p.blend = this.blend.get().ordinal();
        ColorSetting glow = rule != null && rule.getColor() != null ? rule.getColor() : this.color;
        ColorSetting rim = this.rimColorMode.get() == RimColor.OWN ? this.rimColor : glow;
        Direction dir = this.direction.get();
        this.sample(glow, dir, p.glowColors);
        this.sample(rim, dir, p.rimColors);
        p.direction = dir.ordinal();
        p.mirror = dir == Direction.AROUND && GlowModule.effective(glow).getMode() != ColorSetting.Mode.CHROMA;
        p.gradientReach = p.rimWidth * (1.0f + p.rimSoftness) + 1.0f;
    }

    private void sample(ColorSetting c, Direction dir, int[] out) {
        ColorSetting e = GlowModule.effective(c);
        boolean rainbow = dir == Direction.AROUND && e.getMode() == ColorSetting.Mode.CHROMA;
        for (int i = 0; i < out.length; ++i) {
            float t = (float)i / (float)(out.length - 1);
            if (rainbow) {
                ColorUtil.toHsv(e.getColorA(), this.hsv);
                double hue = (double)this.hsv[0] + ColorSetting.clock() * e.getChromaSpeed() * 0.2 + (double)t;
                out[i] = ColorUtil.withAlpha(ColorUtil.hsv((float)(hue - Math.floor(hue)), e.getChromaSaturation(), e.getChromaBrightness()), ColorUtil.alpha(e.getColorA()));
                continue;
            }
            out[i] = c.getColor(t);
        }
    }

    private static ColorSetting effective(ColorSetting c) {
        return c.getMode() == ColorSetting.Mode.GLOBAL && ColorSetting.getGlobal() != null ? ColorSetting.getGlobal() : c;
    }

    private static float heartbeat(float phase) {
        float a = (phase - 0.1f) / 0.05f;
        float b = (phase - 0.3f) / 0.06f;
        return Math.min(1.0f, Math.max((float)Math.exp(-a * a), 0.75f * (float)Math.exp(-b * b)));
    }

    private static float smoothNoise(float t) {
        int i = (int)Math.floor(t);
        float f = t - (float)i;
        float u = f * f * (3.0f - 2.0f * f);
        return GlowModule.hash(i) + (GlowModule.hash(i + 1) - GlowModule.hash(i)) * u;
    }

    private static float hash(int n) {
        int x = n * 668265261;
        x ^= x >>> 15;
        x *= 739982445;
        x ^= x >>> 12;
        return (float)(x & 0xFFFF) / 65535.0f;
    }

    private float flashLevel(long now) {
        if (this.flashStart == 0L || this.look(this.hitFlashI) < 0.5) {
            return 0.0f;
        }
        float t = (float)(now - this.flashStart) / 1.0E9f;
        float duration = Math.max(0.05f, this.lookF(this.hitFlashDurationI) / 1000.0f);
        if (t >= duration) {
            this.flashStart = 0L;
            return 0.0f;
        }
        float attack = Math.min(1.0f, t / 0.03f);
        float decay = 1.0f - t / duration;
        return this.lookF(this.hitFlashAmountI) * attack * decay * decay;
    }

    private boolean hasTarget() {
        if (this.targetAura == null) {
            Module m = FuriahsVisuals.instance.getModules().get("target_aura");
            if (!(m instanceof TargetAuraModule)) {
                return false;
            }
            this.targetAura = (TargetAuraModule)m;
        }
        return this.targetAura.hasTarget();
    }

    @Override
    public void onWorldChange() {
        this.renderer.clearTrail();
        this.flashStart = 0L;
        this.boostLevel = 0.0f;
        this.lastFrameNanos = 0L;
    }

    @Override
    protected void onDisable() {
        this.renderer.release();
        this.flashStart = 0L;
        this.boostLevel = 0.0f;
        this.lastFrameNanos = 0L;
    }

    @Override
    public int getAccentColor(double time) {
        return this.color.getDisplayColor();
    }

    @Override
    public boolean previewsInWorld() {
        return true;
    }

    @Override
    public boolean isGroupCollapsible(String group) {
        return true;
    }

    @Override
    public boolean isGroupCollapsedByDefault(String group) {
        return "Inside the item".equals(group) || "Animation".equals(group) || "Reactive".equals(group) || "Rendering".equals(group);
    }

    @Override
    public Module.Notice getNotice() {
        if (this.simulatedNotice != null) {
            return this.simulatedNotice;
        }
        String reason = this.renderer.unavailableReason();
        if (reason != null) {
            if (this.unsupported == null || !this.unsupported.text.equals(reason)) {
                this.unsupported = new Module.Notice(reason, true);
            }
            return this.unsupported;
        }
        if (OptiFineCompat.shadersActive()) {
            return this.shaderPack;
        }
        return Minecraft.func_71410_x().field_71441_e == null ? this.noWorld : null;
    }

    @Override
    public boolean hasTestAction() {
        return true;
    }

    @Override
    public String getTestLabel() {
        return "Swing";
    }

    @Override
    public boolean testClosesMenu() {
        return false;
    }

    @Override
    public String getTestTooltip() {
        return "Swings your arm to show the trail (on your screen only: nothing is sent)";
    }

    @Override
    public void runTest() {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        if (!(p == null || p.field_82175_bq && p.field_110158_av < 3 && p.field_110158_av >= 0)) {
            p.field_110158_av = -1;
            p.field_82175_bq = true;
        }
    }

    @Override
    public String getPreviewInfo() {
        this.infoRequested = System.nanoTime();
        float gpu = this.renderer.gpuMillis();
        float cpu = this.renderer.cpuMillis();
        if (gpu > 0.0f) {
            return String.format(Locale.ROOT, "%.2f ms GPU  \u00b7  %.2f ms CPU", Float.valueOf(gpu), Float.valueOf(cpu));
        }
        return cpu > 0.0f ? String.format(Locale.ROOT, "%.2f ms CPU", Float.valueOf(cpu)) : null;
    }

    public void setMeasuring(boolean on) {
        this.forceMeasuring = on;
    }

    public void setProfiling(boolean on) {
        this.renderer.setProfiling(on);
    }

    public String getPartReport() {
        return this.renderer.partReport();
    }

    public float getGpuMillis() {
        return this.renderer.gpuMillis();
    }

    public float getCpuMillis() {
        return this.renderer.cpuMillis();
    }

    public float[] getCenter() {
        return new float[]{this.renderer.centerX(), this.renderer.centerY()};
    }

    public int getMaskScale() {
        return this.renderer.maskScale();
    }

    public String dumpForTest(File dir) {
        return this.renderer.dump(dir);
    }

    public void simulateNoticeForTest(String text) {
        this.simulatedNotice = text == null ? null : new Module.Notice(text, true);
    }

    public long getFramesForTest() {
        return this.frames;
    }

    public int getFlashCountForTest() {
        return this.flashCount;
    }

    public float getBoostForTest() {
        return this.boostLevel;
    }

    public String getRenderSize() {
        return this.renderer.screenWidth() + "x" + this.renderer.screenHeight();
    }

    public void applyPresetForTest(String id) {
        this.presets.apply(id);
        this.presets.applySuggestedColor(id);
    }

    public String checkPresetRow() {
        StringBuilder sb = new StringBuilder();
        this.presets.apply("ghost_echo");
        sb.append("after Ghost Echo the row shows ").append(this.presets.current());
        this.rimWidth.set(this.rimWidth.get() + 0.5);
        sb.append(", after a change ").append(this.presets.current());
        String id = this.presets.saveCurrent();
        sb.append(", saved as ").append(id).append(" (shows ").append(this.presets.current()).append(")");
        int[] saved = (int[])this.currentSteps().clone();
        String code = this.presets.exportCode();
        this.presets.apply("emerald_edge");
        String message = this.presets.importCode(code);
        sb.append(", pasting its code: \"").append(message).append("\", same settings ").append(Arrays.equals(saved, this.currentSteps()));
        this.presets.remove(id);
        this.presets.remove(this.presets.getSelected());
        this.presets.apply("emerald_edge");
        sb.append(", own presets left ").append(this.presets.userPresets().size());
        return sb.toString();
    }

    public String checkPresetCodes() {
        StringBuilder sb = new StringBuilder();
        for (BuiltIn b : BUILT_IN) {
            String code = this.encodeBuiltIn(b);
            PresetCodec.Preset p = PresetCodec.decode(code);
            boolean same = p != null && Arrays.equals(this.completeSteps(p.steps), b.steps) && p.name.equals(b.name) && p.mode == b.mode && (p.colorA & 0xFFFFFF) == (b.colorA & 0xFFFFFF);
            sb.append(b.name).append(same ? " ok" : " MISMATCH").append(" (").append(code.length()).append(" chars)  ");
        }
        String broken = PresetCodec.encode(new PresetCodec.Preset()).replace('A', 'B');
        sb.append("| a damaged code is ").append(PresetCodec.decode(broken) == null ? "rejected" : "ACCEPTED");
        return sb.toString();
    }

    static final class BuiltIn {
        final String id;
        final String name;
        final String description;
        final ColorSetting.Mode mode;
        final int colorA;
        final int colorB;
        final Direction direction;
        final Map<String, Double> values = new HashMap<String, Double>();
        int[] steps;

        BuiltIn(String id, String name, String description, ColorSetting.Mode mode, int colorA, int colorB, Direction direction) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.mode = mode;
            this.colorA = colorA;
            this.colorB = colorB;
            this.direction = direction;
        }

        BuiltIn set(String setting, double value) {
            this.values.put(setting, value);
            return this;
        }
    }

    public static enum Quality implements Displayable
    {
        LOW("Low", "Quarter-resolution blur"),
        MEDIUM("Medium", "Half-resolution blur"),
        HIGH("High", "Full-resolution blur, 2x mask");

        private final String displayName;
        private final String description;

        private Quality(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum Blend implements Displayable
    {
        ADDITIVE("Additive", "Light added to the scene"),
        SCREEN("Screen", "Softer light, never harsh white"),
        ALPHA("Alpha", "Painted over: dark colors work too");

        private final String displayName;
        private final String description;

        private Blend(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum Direction implements Displayable
    {
        EDGE("Edge", "From the outline outwards"),
        VERTICAL("Vertical", "Bottom to top"),
        HORIZONTAL("Horizontal", "Left to right"),
        DIAGONAL("Diagonal", "Bottom left to top right"),
        RADIAL("Radial", "From the item's center"),
        AROUND("Around", "Around the item (a chroma rainbow circles it)");

        private final String displayName;
        private final String description;

        private Direction(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum FlowDirection implements Displayable
    {
        UP("Up", "Rises like flames"),
        OUTWARD("Outward", "Streams away from the item");

        private final String displayName;
        private final String description;

        private FlowDirection(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum PulseShape implements Displayable
    {
        SINE("Sine", "Breathes in and out"),
        HEARTBEAT("Heartbeat", "Two quick beats, then rest");

        private final String displayName;
        private final String description;

        private PulseShape(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum TrailStyle implements Displayable
    {
        SMOKE("Smoke", "Soft smears that spread as they fade"),
        ECHO("Echo", "Crisp ghost copies");

        private final String displayName;
        private final String description;

        private TrailStyle(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum Falloff implements Displayable
    {
        LINEAR("Linear", "Fades evenly"),
        SMOOTH("Smooth", "Full near the item, soft at the end"),
        EXPONENTIAL("Exponential", "A long, faint tail");

        private final String displayName;
        private final String description;

        private Falloff(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum RimColor implements Displayable
    {
        SAME("Same as glow", "The rim uses the glow color"),
        OWN("Own color", "The rim has a color of its own");

        private final String displayName;
        private final String description;

        private RimColor(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum OnlyFor implements Displayable
    {
        ALL("All items", "Every item you hold"),
        WEAPONS("Weapons", "Swords, axes, bows and fishing rods"),
        CUSTOM("Custom list", "Only the items in the list");

        private final String displayName;
        private final String description;

        private OnlyFor(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}


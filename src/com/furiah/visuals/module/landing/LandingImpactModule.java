/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Blocks
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.landing;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.fx.Anchor;
import com.furiah.visuals.fx.EffectEngine;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.Lifecycle;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.fx.look.WorldLight;
import com.furiah.visuals.fx.pass.FxPasses;
import com.furiah.visuals.fx.style.Signature;
import com.furiah.visuals.gui.widget.SignatureColorsWidget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.landing.LandingContext;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.PoseSnapshot;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public final class LandingImpactModule
extends Module {
    private static final long WAIT_FOR_MODEL_NANOS = 200000000L;
    private static final double LOD_DISTANCE = 16.0;
    private static final float NORMAL_JUMP = 1.25f;
    private static final int KNOCKBACK_TICKS = 3;
    private static final long BUNNY_HOP_NANOS = 150000000L;
    private static final float SPRINT_BOOST = 1.25f;
    private static final double TELEPORT_XZ = 4.0;
    private static final double TELEPORT_UP = 2.5;
    private static final double TELEPORT_DOWN = 8.0;
    public final ModeSetting<LandingStyle> style;
    public final ModeSetting<Trigger> trigger;
    public final BooleanSetting edgeJumps;
    public final BooleanSetting ignoreKnockback;
    public final SliderSetting jumpStrength;
    public final BooleanSetting sprintBoost;
    public final SliderSetting jumpCooldown;
    public final ModeSetting<ShowFor> showFor;
    public final SliderSetting maxDistance;
    public final BooleanSetting firstPerson;
    public final SliderSetting minAirTime;
    public final SliderSetting minFallHeight;
    public final BooleanSetting scaleWithFall;
    public final SliderSetting maxScale;
    public final SliderSetting size;
    public final SliderSetting duration;
    public final SliderSetting speed;
    public final SliderSetting opacity;
    public final SliderSetting density;
    public final BooleanSetting conform;
    public final SliderSetting maxEffects;
    public final WorldLight lighting;
    public final BooleanSetting dummyJumps;
    private final LandingStyleBase[] styles;
    private final EffectEngine<LandingFx> engine = new EffectEngine("Landing Impact");
    private final FxParticles particles = new FxParticles(2048);
    private final Camera camera = new Camera();
    private final FxFrame frame = new FxFrame();
    private long lastFrameNanos;
    private float renderMillis;
    private int seedCounter = 1;
    private long tickCounter;
    private long testAt;
    private int spawnCount;
    private int otherSpawnCount;
    private int jumpCount;
    private int otherJumpCount;
    private float lastFall;
    private float lastScale;
    private float lastJumpScale;
    private double lastModelGap;
    private final Tracker me = new Tracker();
    private final Map<Integer, Tracker> others = new HashMap<Integer, Tracker>();
    private final List<Pending> pending = new ArrayList<Pending>();
    private final EffectEngine<LandingFx> previewEngine = new EffectEngine("Landing Impact preview");
    private final FxParticles previewParticles = new FxParticles(768, true);
    private final FxFrame previewFrame = new FxFrame();
    private float previewClock;
    private boolean previewLanded;
    private boolean previewJumped;
    private int previewForce;
    private static final float PREVIEW_JUMP_AT = 0.35f;
    private static final float PREVIEW_AIR = 0.62f;
    private static final float PREVIEW_HEIGHT = 1.1f;
    private final Module.StartingLooks looks = LandingImpactModule.styleLooks(new Supplier<List<SliderSetting>>(){

        @Override
        public List<SliderSetting> get() {
            return LandingImpactModule.this.getSelectedStyle().lookTargets();
        }
    });
    private float frameDt;
    private long frameNow;
    private final FxPasses.Clock passClock = new FxPasses.Clock();
    private double costSum;
    private int costFrames;
    private float costPeak;
    private float lastSetupMillis;
    public static boolean farForTest;

    public LandingImpactModule() {
        super("landing_impact", "Landing Impact", "An effect on the ground where you (or others) land or jump.", true);
        this.style = (ModeSetting)this.add(new ModeSetting<LandingStyle>("style", "Style", "The look of the effect.", LandingStyle.class, LandingStyle.JUMP_CIRCLES).style(ModeSetting.Style.CARDS).group("Style"));
        this.trigger = (ModeSetting)this.add(((ModeSetting)new ModeSetting<Trigger>("trigger", "Trigger", "When the effect plays: where you land, where you jump (the moment your feet leave the ground), or both.", Trigger.class, Trigger.LANDING).group("Style")).keywords("jump", "on jump", "takeoff", "when"));
        LandingStyle[] types = LandingStyle.values();
        this.styles = new LandingStyleBase[types.length];
        for (LandingStyle type : types) {
            LandingStyleBase s;
            this.styles[type.ordinal()] = s = type.create(this);
            for (Setting setting : s.getSettings()) {
                this.add(setting);
            }
        }
        BooleanSupplier fade = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return LandingImpactModule.this.style.get().lifecycle() == Lifecycle.FADE;
            }
        };
        BooleanSupplier animation = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return LandingImpactModule.this.style.get().lifecycle() == Lifecycle.ANIMATION;
            }
        };
        BooleanSupplier everyone = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return LandingImpactModule.this.showFor.get() == ShowFor.ALL_PLAYERS;
            }
        };
        BooleanSupplier scaling = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return LandingImpactModule.this.scaleWithFall.get();
            }
        };
        this.showFor = (ModeSetting)this.add(new ModeSetting<ShowFor>("showFor", "Show For", "Whose landings (and jumps) get an effect.", ShowFor.class, ShowFor.ONLY_ME).group("Who"));
        this.maxDistance = (SliderSetting)this.add(((SliderSetting)new SliderSetting("maxDistance", "Max Distance", "Other players farther away than this get no effect.", 8.0, 64.0, 32.0, 1.0).unit(" blocks").group("Who")).visibleWhen(everyone));
        this.firstPerson = (BooleanSetting)this.add(new BooleanSetting("firstPerson", "Show Mine In First Person", "Your own landings while you look through your own eyes.", true).group("Who"));
        BooleanSupplier landings = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return LandingImpactModule.this.trigger.get().landing();
            }
        };
        BooleanSupplier jumps = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return LandingImpactModule.this.trigger.get().jump();
            }
        };
        this.minAirTime = (SliderSetting)this.add(((SliderSetting)new SliderSetting("minAirTime", "Min Air Time", "Ticks in the air before a landing counts. 5 skips stairs and slabs but keeps jumps and 1-block drops.", 1.0, 20.0, 5.0, 1.0).unit(" ticks").group("Detection")).visibleWhen(landings));
        this.minFallHeight = (SliderSetting)this.add(((SliderSetting)new SliderSetting("minFallHeight", "Min Fall Height", "Only landings from at least this high.", 0.0, 10.0, 0.0, 0.25).unit(" blocks").group("Detection")).visibleWhen(landings));
        this.edgeJumps = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)new BooleanSetting("edgeJumps", "Also When Walking Off Edges", "Walking off a ledge counts as a jump too (a step down a stair or slab never does). Off: only real jumps, leaving the ground moving up.", false).group("Jump")).visibleWhen(jumps)).keywords("ledge", "edge", "fall off"));
        this.ignoreKnockback = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)new BooleanSetting("ignoreKnockback", "Ignore Knockback", "No jump effect within about 150 ms of being hit (a hit can knock you into the air).", true).group("Jump")).visibleWhen(jumps)).keywords("hit", "knocked", "kb"));
        this.jumpStrength = (SliderSetting)this.add(((SliderSetting)new SliderSetting("jumpStrength", "Jump Strength", "How big and strong a jump's effect is, compared with a landing's.", 10.0, 200.0, 70.0, 5.0).unit("%").group("Jump")).visibleWhen(jumps));
        this.sprintBoost = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)new BooleanSetting("sprintBoost", "Bigger When Sprint-Jumping", "A sprint-jump's effect is a quarter bigger.", true).group("Jump")).visibleWhen(jumps)).keywords("sprint"));
        this.jumpCooldown = (SliderSetting)this.add(((SliderSetting)((SliderSetting)new SliderSetting("jumpCooldown", "Cooldown", "The least time between two jump effects of the same player, so bunny hopping doesn't spam them.", 0.0, 2.0, 0.3, 0.05).unit(" s").group("Jump")).visibleWhen(jumps)).keywords("bunny hop", "spam"));
        this.scaleWithFall = (BooleanSetting)this.add(new BooleanSetting("scaleWithFall", "Scale With Fall Height", "Bigger and brighter the higher the fall (about x0.85 for a jump).", true).group("Detection"));
        this.maxScale = (SliderSetting)this.add(((SliderSetting)new SliderSetting("maxScale", "Max Scale", "The size a fall of 10 blocks or more reaches.", 1.0, 2.5, 1.6, 0.05).unit("x").group("Detection")).visibleWhen(scaling));
        this.size = (SliderSetting)this.add(new SliderSetting("size", "Size", "Scales the whole effect.", 0.5, 2.0, 1.0, 0.05).unit("x").group("Look"));
        this.duration = (SliderSetting)this.add(((SliderSetting)new SliderSetting("duration", "Duration", "How long the effect lasts before it fades.", 0.5, 2.0, 1.0, 0.05).unit("x").group("Look")).visibleWhen(fade));
        this.speed = (SliderSetting)this.add(((SliderSetting)new SliderSetting("speed", "Speed", "How fast the animation plays. It always plays to the end.", 0.5, 2.0, 1.0, 0.05).unit("x").group("Look")).visibleWhen(animation));
        this.opacity = (SliderSetting)this.add(new SliderSetting("opacity", "Opacity", "How strong the effect is.", 0.1, 1.0, 1.0, 0.05).group("Look"));
        this.density = (SliderSetting)this.add(new SliderSetting("density", "Density", "How many particles and pieces.", 0.25, 2.0, 1.0, 0.05).unit("x").group("Look"));
        this.conform = (BooleanSetting)this.add(new BooleanSetting("conform", "Conform To Terrain", "Ground effects bend over steps and slabs. Off: a flat plane at the landing height.", true).group("Look"));
        this.maxEffects = (SliderSetting)this.add(new SliderSetting("maxEffects", "Max Effects At Once", "Landing effects on screen at the same time.", 4.0, 64.0, 32.0, 1.0).group("Limits"));
        this.lighting = new WorldLight("Solid materials, paper and drawn strokes", "Bramble Bloom, Ink Blot, Shadow Pool, and Sketch Rings with Pencil");
        this.add(this.lighting.match);
        this.add(this.lighting.minimum);
        this.add(this.lighting.night);
        this.add(SignatureColorsWidget.setting(new SignatureColorsWidget.Source(){

            @Override
            public Signature selectedSignature() {
                return LandingImpactModule.this.getSelectedStyle().signature();
            }

            @Override
            public String selectedStyleName() {
                return LandingImpactModule.this.style.get().displayName();
            }
        }));
        this.dummyJumps = (BooleanSetting)this.add(new BooleanSetting("dummyJumps", "Test Dummy Jumps", "Your test dummy (/furiah dummy) jumps every 2 seconds. Set Show For to All Players to see its effects.", false).group("Testing"));
        this.dummyJumps.addListener(new Runnable(){

            @Override
            public void run() {
                TestDummy.setJumping(LandingImpactModule.this.dummyJumps.get());
            }
        });
        Runnable restart = new Runnable(){

            @Override
            public void run() {
                LandingImpactModule.this.restartPreview();
            }
        };
        this.style.addListener(restart);
        this.trigger.addListener(restart);
    }

    public LandingStyleBase getStyle(LandingStyle type) {
        return this.styles[type.ordinal()];
    }

    @Override
    public Module.StartingLooks startingLooks() {
        return this.looks;
    }

    public LandingStyleBase getSelectedStyle() {
        return this.styles[this.style.get().ordinal()];
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.func_71410_x();
        EntityPlayerSP self = mc.field_71439_g;
        WorldClient world = mc.field_71441_e;
        if (self == null || world == null) {
            return;
        }
        ++this.tickCounter;
        if (this.testAt != 0L && GameClock.millis() >= this.testAt && mc.field_71462_r == null) {
            this.testAt = 0L;
            if (this.trigger.get() == Trigger.JUMP) {
                this.playJumpTest(mc);
            } else {
                this.playTest(mc);
            }
        }
        this.track((World)world, (EntityPlayer)self, this.me, true);
        if (this.showFor.get() == ShowFor.ALL_PLAYERS) {
            double max = this.maxDistance.get();
            for (int i = 0; i < world.field_73010_i.size(); ++i) {
                EntityPlayer p = (EntityPlayer)world.field_73010_i.get(i);
                if (!(p instanceof EntityOtherPlayerMP) || p.func_70068_e((Entity)self) > max * max) continue;
                Tracker t = this.others.get(p.func_145782_y());
                if (t == null) {
                    t = new Tracker();
                    this.others.put(p.func_145782_y(), t);
                }
                t.seen = this.tickCounter;
                this.track((World)world, p, t, false);
            }
            Iterator<Tracker> it = this.others.values().iterator();
            while (it.hasNext()) {
                if (it.next().seen == this.tickCounter) continue;
                it.remove();
            }
        } else if (!this.others.isEmpty()) {
            this.others.clear();
        }
    }

    private static boolean inWeb(World world, EntityPlayer p) {
        BlockPos feet = new BlockPos(p.field_70165_t, p.field_70163_u + 0.1, p.field_70161_v);
        return world.func_180495_p(feet).func_177230_c() == Blocks.field_150321_G || world.func_180495_p(feet.func_177984_a()).func_177230_c() == Blocks.field_150321_G;
    }

    private void track(World world, EntityPlayer p, Tracker t, boolean self) {
        boolean teleported;
        boolean ground = p.field_70122_E;
        double y = self ? p.field_70163_u : (double)p.field_70117_cu / 32.0;
        double x = self ? p.field_70165_t : (double)p.field_70118_ct / 32.0;
        double z = self ? p.field_70161_v : (double)p.field_70116_cv / 32.0;
        boolean spoil = p.func_70090_H() || p.func_180799_ab() || p.func_70617_f_() || p.field_70154_o != null || p.func_175149_v() || p.field_71075_bZ.field_75100_b || LandingImpactModule.inWeb(world, p);
        boolean bl = teleported = !Double.isNaN(t.lastY) && (Math.abs(x - t.lastX) > 4.0 || Math.abs(z - t.lastZ) > 4.0 || y - t.lastY > 2.5 || t.lastY - y > 8.0);
        if (Double.isNaN(t.lastY) || teleported) {
            t.lastY = y;
            t.lastX = x;
            t.lastZ = z;
            t.groundY = y;
            t.peakY = y;
            t.airTicks = 0;
            t.falling = false;
            t.spoiled = false;
            t.takeoffWait = 0;
            t.wasOnGround = ground && !teleported;
            return;
        }
        double moved = y - t.lastY;
        if (!self) {
            if (ground) {
                t.sawGround = true;
            } else if (!t.sawGround) {
                ground = LandingImpactModule.resting(world, p, t, x, y, z, moved);
            }
        }
        boolean wasFalling = t.falling;
        if (moved < -1.0E-4) {
            t.falling = true;
        } else if (moved > 1.0E-4) {
            t.falling = false;
        }
        this.trackTakeoff(world, p, t, self, ground, x, y, z, spoil);
        if (!ground) {
            double half;
            double surface;
            if (t.wasOnGround) {
                t.airTicks = 0;
                t.peakY = Math.max(t.groundY, y);
                t.spoiled = false;
            }
            ++t.airTicks;
            t.peakY = Math.max(t.peakY, y);
            if (spoil) {
                t.spoiled = true;
            }
            if (!self && wasFalling && Math.abs(moved) < 1.0E-4 && t.airTicks >= 3 && !Double.isNaN(surface = Terrain.standingSurface(world, x - (half = (double)(p.field_70130_N / 2.0f)), z - half, x + half, z + half, y)) && Math.abs(y - surface) < 0.05) {
                this.landed(world, p, t, self, y, spoil);
                ground = true;
            }
        } else if (!t.wasOnGround) {
            this.landed(world, p, t, self, y, spoil);
        }
        if (ground) {
            t.groundY = y;
            t.falling = false;
        }
        t.lastY = y;
        t.lastX = x;
        t.lastZ = z;
        t.wasOnGround = ground;
    }

    private void trackTakeoff(World world, EntityPlayer p, Tracker t, boolean self, boolean ground, double x, double y, double z, boolean spoil) {
        if (t.wasOnGround && !ground) {
            t.takeoffX = t.lastX;
            t.takeoffZ = t.lastZ;
            t.takeoffY = t.groundY;
            t.takeoffSprint = p.func_70051_ag();
            t.takeoffKnocked = LandingImpactModule.knocked(p);
            t.takeoffSpoiled = spoil;
            t.takeoffWait = 3;
        }
        if (t.takeoffWait <= 0) {
            return;
        }
        t.takeoffSpoiled |= spoil;
        t.takeoffKnocked |= LandingImpactModule.knocked(p);
        double rise = y - t.takeoffY;
        if (rise > 0.05) {
            t.takeoffWait = 0;
            this.jumped(world, p, t, self);
        } else if (rise < -0.05) {
            t.takeoffWait = 0;
            if (this.edgeJumps.get() && !LandingImpactModule.stepDown(world, p, t, x, z)) {
                this.jumped(world, p, t, self);
            }
        } else {
            --t.takeoffWait;
        }
    }

    private static boolean stepDown(World world, EntityPlayer p, Tracker t, double x, double z) {
        double half = p.field_70130_N / 2.0f;
        double below = Terrain.standingSurface(world, x - half, z - half, x + half, z + half, t.takeoffY - 0.1);
        return !Double.isNaN(below) && below >= t.takeoffY - 0.6;
    }

    private static boolean resting(World world, EntityPlayer p, Tracker t, double x, double y, double z, double moved) {
        if (!(!(moved > 1.0E-4) || t.wasOnGround && moved <= 0.6)) {
            return false;
        }
        double half = p.field_70130_N / 2.0f;
        double surface = Terrain.standingSurface(world, x - half, z - half, x + half, z + half, y);
        return !Double.isNaN(surface) && Math.abs(y - surface) < 0.05;
    }

    private static boolean knocked(EntityPlayer p) {
        return p.field_70737_aN > 0 && p.field_70738_aO > 0 && p.field_70738_aO - p.field_70737_aN <= 3;
    }

    private void jumped(World world, EntityPlayer p, Tracker t, boolean self) {
        Trigger tr = this.trigger.get();
        if (!tr.jump() || t.takeoffSpoiled || this.ignoreKnockback.get() && t.takeoffKnocked || p.func_82150_aj() || p.func_175149_v()) {
            return;
        }
        long now = GameClock.nanos();
        if (t.lastJumpEffect != 0L && now - t.lastJumpEffect < (long)(this.jumpCooldown.get() * 1.0E9)) {
            return;
        }
        if (tr == Trigger.BOTH && t.lastLandingEffect != 0L && now - t.lastLandingEffect < 150000000L) {
            return;
        }
        t.lastJumpEffect = now;
        double half = p.field_70130_N / 2.0f;
        double surface = Terrain.standingSurface(world, t.takeoffX - half, t.takeoffZ - half, t.takeoffX + half, t.takeoffZ + half, t.takeoffY);
        if (Double.isNaN(surface)) {
            surface = t.takeoffY;
        }
        float strength = this.jumpStrength.getFloat() / 100.0f * (this.sprintBoost.get() && t.takeoffSprint ? 1.25f : 1.0f);
        this.pending.add(new Pending(p, self, surface, 1.25f, now, true, strength, t.takeoffX, t.takeoffZ));
    }

    private void landed(World world, EntityPlayer p, Tracker t, boolean self, double y, boolean spoilNow) {
        double z;
        double half;
        boolean rose;
        int airTime = t.airTicks + 1;
        double fall = t.peakY - y;
        boolean bl = rose = t.peakY > t.groundY + 0.2;
        if (t.spoiled || spoilNow || p.func_82150_aj() || p.func_175149_v()) {
            return;
        }
        if (airTime < this.minAirTime.getInt() || fall < this.minFallHeight.get() || !rose && fall < 0.6) {
            return;
        }
        double x = self ? p.field_70165_t : (double)p.field_70118_ct / 32.0;
        double surface = Terrain.standingSurface(world, x - (half = (double)(p.field_70130_N / 2.0f)), (z = self ? p.field_70161_v : (double)p.field_70116_cv / 32.0) - half, x + half, z + half, y);
        if (Double.isNaN(surface)) {
            surface = y;
        }
        if (!this.trigger.get().landing()) {
            return;
        }
        t.lastLandingEffect = GameClock.nanos();
        this.pending.add(new Pending(p, self, surface, (float)Math.max(0.0, fall), GameClock.nanos()));
    }

    private float fallScale(float fall) {
        if (!this.scaleWithFall.get()) {
            return 1.0f;
        }
        float t = Easing.clamp01((fall - 1.25f) / 8.75f);
        return 0.85f + (this.maxScale.getFloat() - 0.85f) * (float)Math.sqrt(t);
    }

    private boolean spawn(LandingContext land, boolean preview) {
        long started = System.nanoTime();
        boolean added = this.spawnNow(land, preview);
        if (added && !preview) {
            this.lastSetupMillis = (float)(System.nanoTime() - started) / 1000000.0f;
        }
        return added;
    }

    private boolean spawnNow(LandingContext land, boolean preview) {
        EffectEngine<LandingFx> target = preview ? this.previewEngine : this.engine;
        FxParticles pool = preview ? this.previewParticles : this.particles;
        LandingStyleBase s = this.getSelectedStyle();
        target.setLimits(this.maxEffects.getInt(), 4);
        if (!target.hasRoom(land.playerId)) {
            return false;
        }
        float timeScale = s.lifecycle() == Lifecycle.FADE ? this.duration.getFloat() : 1.0f / this.speed.getFloat();
        float k = land.fallScale = land.jump ? this.fallScale(1.25f) * land.strength : this.fallScale(land.fallHeight);
        float opacityK = Math.min(1.0f, 0.75f + 0.18f * k);
        int seed = Rng.mix(this.seedCounter++ * -1640531535 ^ (int)System.nanoTime());
        LandingFx fx = new LandingFx(s, land, Anchor.world(land.x, land.y, land.z), s.baseSeconds() * timeScale, timeScale, seed, pool, this.size.getFloat() * k, this.opacity.getFloat() * opacityK, this.density.getFloat() * Math.max(1.0f, k), preview);
        Minecraft mc = Minecraft.func_71410_x();
        WorldClient world = preview ? null : mc.field_71441_e;
        double reach = (double)(s.reach() * fx.size) + 0.6;
        Terrain.HeightField heightField = fx.ground = this.conform.get() && world != null ? Terrain.HeightField.sample((World)world, land.x, land.y, land.z, reach, 2) : Terrain.HeightField.flat(land.y);
        if (!preview) {
            Entity viewer = mc.func_175606_aa();
            if (farForTest || viewer != null && viewer.func_70092_e(land.x, land.y, land.z) > 256.0) {
                fx.lod = true;
            }
        }
        return target.add(fx);
    }

    private LandingContext context(World world, EntityPlayer p, boolean self, double surface, float fall, float pt) {
        return this.context(world, p, self, surface, fall, pt, Double.NaN, Double.NaN);
    }

    private LandingContext context(World world, EntityPlayer p, boolean self, double surface, float fall, float pt, double atX, double atZ) {
        LandingContext land = new LandingContext();
        land.player = p;
        land.playerId = p.func_145782_y();
        land.self = self;
        land.x = Double.isNaN(atX) ? p.field_70142_S + (p.field_70165_t - p.field_70142_S) * (double)pt : atX;
        land.z = Double.isNaN(atZ) ? p.field_70136_U + (p.field_70161_v - p.field_70136_U) * (double)pt : atZ;
        land.y = surface;
        land.fallHeight = fall;
        land.pose.capture((EntityLivingBase)p, pt);
        land.pose.y = surface;
        land.yaw = land.pose.bodyYaw;
        land.blockColor = Terrain.mapColor(world, land.x, surface, land.z, -7697782);
        return land;
    }

    @Override
    public void onPrepareWorld(float partialTicks) {
        Minecraft mc = Minecraft.func_71410_x();
        long now = GameClock.nanos();
        float dt = this.lastFrameNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrameNanos) / 1.0E9f);
        this.lastFrameNanos = now;
        this.frameDt = dt;
        this.frameNow = now;
        WorldClient world = mc.field_71441_e;
        for (int i = this.pending.size() - 1; i >= 0; --i) {
            boolean ready;
            Pending p = this.pending.get(i);
            EntityPlayer pl = p.player;
            if (pl.field_70128_L || pl.field_70170_p != world) {
                this.pending.remove(i);
                continue;
            }
            double drawnY = pl.field_70137_T + (pl.field_70163_u - pl.field_70137_T) * (double)partialTicks;
            boolean bl = p.jump ? drawnY >= p.surface + 0.05 : (ready = drawnY <= p.surface + 0.03);
            if (!ready && now - p.since <= 200000000L) continue;
            this.pending.remove(i);
            if (p.self && mc.field_71474_y.field_74320_O == 0 && mc.func_175606_aa() == pl && !this.firstPerson.get()) continue;
            LandingContext land = this.context((World)world, pl, p.self, p.surface, p.fall, partialTicks, p.x, p.z);
            land.jump = p.jump;
            land.strength = p.strength;
            if (!this.spawn(land, false)) continue;
            if (p.jump) {
                ++this.jumpCount;
                this.lastJumpScale = land.fallScale;
                if (p.self) continue;
                ++this.otherJumpCount;
                continue;
            }
            ++this.spawnCount;
            this.lastFall = p.fall;
            this.lastScale = this.fallScale(p.fall);
            if (p.self) continue;
            ++this.otherSpawnCount;
            this.lastModelGap = drawnY - p.surface;
        }
        this.engine.update(dt, partialTicks, (World)world);
        this.particles.update(dt);
        boolean passes = false;
        for (int i = 0; i < this.engine.size() && !passes; ++i) {
            passes = this.engine.list().get(i).passes() != 0;
        }
        if (!passes) {
            return;
        }
        long start = System.nanoTime();
        this.camera.captureWorld();
        this.fillFrame(mc, partialTicks, dt, now, (World)world);
        this.lighting.frame((World)world, partialTicks);
        for (int i = 0; i < this.engine.size(); ++i) {
            LandingFx fx = this.engine.list().get(i);
            if (fx.passes() == 0) continue;
            fx.passFrame = this.frame;
            float level = this.lighting.level((World)world, fx.x(), fx.y() + 0.5, fx.z());
            fx.light = this.lighting.light(level);
            fx.night = this.lighting.night(level);
            FxPasses.submit(fx, this.passClock);
        }
        this.passClock.nanos += System.nanoTime() - start;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void onRenderWorld(float partialTicks) {
        Minecraft mc = Minecraft.func_71410_x();
        float passMillis = this.passClock.takeMillis();
        if (this.engine.isEmpty() && this.particles.isEmpty()) {
            return;
        }
        long start = System.nanoTime();
        Textures.ensureLoaded();
        RenderState.begin();
        try {
            this.camera.captureModelView();
            Vfx.setCamera(this.camera);
            FxFrame f = this.frame;
            this.fillFrame(mc, partialTicks, this.frameDt, this.frameNow, (World)mc.field_71441_e);
            this.engine.render(f);
            this.particles.render(f.viewX, f.viewY, f.viewZ);
        }
        finally {
            RenderState.end();
        }
        float ms = (float)(System.nanoTime() - start) / 1000000.0f + passMillis;
        float f = this.renderMillis = this.renderMillis == 0.0f ? ms : this.renderMillis + (ms - this.renderMillis) * 0.05f;
        if (!this.engine.isEmpty()) {
            this.costSum += (double)ms;
            ++this.costFrames;
            this.costPeak = Math.max(this.costPeak, ms);
        }
    }

    public void resetCostForTest() {
        this.costSum = 0.0;
        this.costFrames = 0;
        this.costPeak = 0.0f;
    }

    public float averageCostForTest() {
        return this.costFrames == 0 ? 0.0f : (float)(this.costSum / (double)this.costFrames);
    }

    public float peakCostForTest() {
        return this.costPeak;
    }

    public float getLastSetupMillis() {
        return this.lastSetupMillis;
    }

    public List<LandingFx> getEffectsForTest() {
        return this.engine.list();
    }

    public boolean landForTest(double x, double y, double z, float fall, boolean jump, float strength, int id, boolean self) {
        Minecraft mc = Minecraft.func_71410_x();
        EntityPlayerSP p = mc.field_71439_g;
        if (p == null || mc.field_71441_e == null) {
            return false;
        }
        double surface = Terrain.standingSurface((World)mc.field_71441_e, x - 0.3, z - 0.3, x + 0.3, z + 0.3, y);
        if (Double.isNaN(surface)) {
            surface = y;
        }
        LandingContext land = this.context((World)mc.field_71441_e, (EntityPlayer)p, self, surface, fall, 1.0f, x, z);
        land.playerId = id;
        land.jump = jump;
        land.strength = jump ? strength : 1.0f;
        return this.spawn(land, false);
    }

    private void fillFrame(Minecraft mc, float partialTicks, float dt, long now, World world) {
        Entity v;
        FxFrame f = this.frame;
        f.cam = this.camera;
        f.viewX = mc.func_175598_ae().field_78730_l;
        f.viewY = mc.func_175598_ae().field_78731_m;
        f.viewZ = mc.func_175598_ae().field_78728_n;
        Object object = v = mc.func_175606_aa() != null ? mc.func_175606_aa() : mc.field_71439_g;
        if (v != null) {
            f.eyeX = v.field_70142_S + (v.field_70165_t - v.field_70142_S) * (double)partialTicks;
            f.eyeY = v.field_70137_T + (v.field_70163_u - v.field_70137_T) * (double)partialTicks + (double)v.func_70047_e();
            f.eyeZ = v.field_70136_U + (v.field_70161_v - v.field_70136_U) * (double)partialTicks;
        }
        f.partialTicks = partialTicks;
        f.dt = dt;
        f.now = now;
        f.frameId = FxFrame.currentFrame();
        f.preview = false;
        f.world = world;
        f.firstPerson = mc.field_71474_y.field_74320_O == 0 && v == mc.field_71439_g;
    }

    @Override
    public void onWorldChange() {
        this.engine.clear();
        this.particles.clear();
        this.pending.clear();
        this.others.clear();
        this.me.lastY = Double.NaN;
        this.me.wasOnGround = true;
        this.lastFrameNanos = 0L;
    }

    @Override
    protected void onDisable() {
        this.onWorldChange();
    }

    public float getRenderMillis() {
        return this.renderMillis;
    }

    public int getActiveEffectCount() {
        return this.engine.size();
    }

    public int getSpawnCount() {
        return this.spawnCount;
    }

    public int getOtherSpawnCount() {
        return this.otherSpawnCount;
    }

    public float getLastFall() {
        return this.lastFall;
    }

    public float getLastScale() {
        return this.lastScale;
    }

    public double getLastModelGap() {
        return this.lastModelGap;
    }

    public int getJumpCount() {
        return this.jumpCount;
    }

    public int getOtherJumpCount() {
        return this.otherJumpCount;
    }

    public float getLastJumpScale() {
        return this.lastJumpScale;
    }

    public float normalJumpScaleForTest() {
        return this.fallScale(1.25f);
    }

    public int previewEffectsForTest() {
        return this.previewEngine.size();
    }

    @Override
    public boolean hasTestAction() {
        return true;
    }

    @Override
    public String getTestTooltip() {
        return "Closes the menu, then plays the style at your feet";
    }

    @Override
    public void runTest() {
        this.testAt = GameClock.millis() + 250L;
    }

    public void playTest(Minecraft mc) {
        EntityPlayerSP p = mc.field_71439_g;
        if (p == null || mc.field_71441_e == null) {
            return;
        }
        double half = p.field_70130_N / 2.0f;
        double surface = Terrain.standingSurface((World)mc.field_71441_e, p.field_70165_t - half, p.field_70161_v - half, p.field_70165_t + half, p.field_70161_v + half, p.field_70163_u);
        if (Double.isNaN(surface)) {
            surface = p.field_70163_u;
        }
        this.spawn(this.context((World)mc.field_71441_e, (EntityPlayer)p, true, surface, 1.25f, 1.0f), false);
    }

    public void playJumpTest(Minecraft mc) {
        EntityPlayerSP p = mc.field_71439_g;
        if (p == null || mc.field_71441_e == null) {
            return;
        }
        double half = p.field_70130_N / 2.0f;
        double surface = Terrain.standingSurface((World)mc.field_71441_e, p.field_70165_t - half, p.field_70161_v - half, p.field_70165_t + half, p.field_70161_v + half, p.field_70163_u);
        if (Double.isNaN(surface)) {
            surface = p.field_70163_u;
        }
        LandingContext land = this.context((World)mc.field_71441_e, (EntityPlayer)p, true, surface, 1.25f, 1.0f);
        land.jump = true;
        land.strength = this.jumpStrength.getFloat() / 100.0f;
        this.spawn(land, false);
    }

    @Override
    public int getAccentColor(double time) {
        return this.getSelectedStyle().color.getDisplayColor();
    }

    @Override
    public int getOptionColor(Setting setting, Enum<?> option, double time) {
        if (setting == this.style && option instanceof LandingStyle) {
            return this.getStyle((LandingStyle)((LandingStyle)option)).color.getDisplayColor();
        }
        return 0;
    }

    @Override
    public boolean hasPreview() {
        return true;
    }

    @Override
    public String getPreviewLabel() {
        return this.style.get().displayName();
    }

    @Override
    public String getPreviewInfo() {
        if (this.renderMillis <= 0.0f) {
            return null;
        }
        return String.format(Locale.ROOT, "%.2f ms / frame", Float.valueOf(this.renderMillis));
    }

    @Override
    public void restartPreview() {
        this.previewEngine.clear();
        this.previewParticles.clear();
        this.previewClock = 0.0f;
        this.previewLanded = false;
        this.previewJumped = false;
        this.previewForce = 0;
    }

    @Override
    public String[] getPreviewTests() {
        return new String[]{"Test landing", "Test jump"};
    }

    @Override
    public String getPreviewTestTooltip(int index) {
        return index == 0 ? "The mannequin jumps, and the style plays where it lands" : "The mannequin jumps, and the style plays where it leaves the ground (at Jump Strength)";
    }

    @Override
    public void runPreviewTest(int index) {
        this.restartPreview();
        this.previewForce = index == 0 ? 1 : 2;
        this.previewClock = 0.29999998f;
    }

    private LandingContext previewContext(boolean jump) {
        LandingContext land = new LandingContext();
        land.playerId = -2;
        land.fallHeight = 1.25f;
        land.pose.copy(PoseSnapshot.PREVIEW_MANNEQUIN);
        land.pose.y = 0.0;
        land.blockColor = -8408520;
        land.jump = jump;
        land.strength = jump ? this.jumpStrength.getFloat() / 100.0f : 1.0f;
        return land;
    }

    private float previewCycle() {
        LandingStyleBase s = this.getSelectedStyle();
        float timeScale = s.lifecycle() == Lifecycle.FADE ? this.duration.getFloat() : 1.0f / this.speed.getFloat();
        return 0.97f + Math.max(1.0f, s.baseSeconds() * timeScale + 0.45f);
    }

    @Override
    public double getPreviewModelOffsetY() {
        float u = (this.previewClock - 0.35f) / 0.62f;
        if (u <= 0.0f || u >= 1.0f) {
            return 0.0;
        }
        return (double)4.4f * (double)u * (1.0 - (double)u);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPreview(float dt) {
        boolean landFx;
        this.previewClock += dt;
        if (this.previewClock >= this.previewCycle()) {
            this.previewClock = 0.0f;
            this.previewLanded = false;
            this.previewJumped = false;
            this.previewForce = 0;
        }
        Trigger tr = this.trigger.get();
        boolean jumpFx = this.previewForce == 2 || this.previewForce == 0 && tr.jump();
        boolean bl = landFx = this.previewForce == 1 || this.previewForce == 0 && tr.landing();
        if (!this.previewJumped && this.previewClock >= 0.35f) {
            this.previewJumped = true;
            if (jumpFx) {
                this.spawn(this.previewContext(true), true);
            }
        }
        if (!this.previewLanded && this.previewClock >= 0.97f) {
            this.previewLanded = true;
            if (landFx) {
                this.spawn(this.previewContext(false), true);
            }
        }
        this.previewEngine.update(dt, 1.0f, null);
        this.previewParticles.update(dt);
        Textures.ensureLoaded();
        RenderState.begin();
        try {
            this.camera.captureModelView();
            Vfx.setCamera(this.camera);
            FxFrame f = this.previewFrame;
            f.cam = this.camera;
            f.viewZ = 0.0;
            f.viewY = 0.0;
            f.viewX = 0.0;
            f.eyeX = this.camera.posX;
            f.eyeY = this.camera.posY;
            f.eyeZ = this.camera.posZ;
            f.partialTicks = 1.0f;
            f.dt = dt;
            f.now = ClientClock.nanos();
            f.frameId = FxFrame.currentFrame();
            f.preview = true;
            f.world = null;
            f.firstPerson = false;
            this.previewEngine.render(f);
            for (int i = 0; i < this.previewEngine.size(); ++i) {
                LandingFx fx = this.previewEngine.list().get(i);
                fx.passFrame = f;
                fx.light = 1.0f;
                fx.night = this.lighting.previewNight();
            }
            FxPasses.drawNow(this.previewEngine.list());
            this.previewParticles.render(0.0, 0.0, 0.0);
        }
        finally {
            RenderState.end();
        }
    }

    private static final class Pending {
        final EntityPlayer player;
        final boolean self;
        final double surface;
        final float fall;
        final long since;
        final boolean jump;
        final float strength;
        final double x;
        final double z;

        Pending(EntityPlayer player, boolean self, double surface, float fall, long since) {
            this(player, self, surface, fall, since, false, 1.0f, Double.NaN, Double.NaN);
        }

        Pending(EntityPlayer player, boolean self, double surface, float fall, long since, boolean jump, float strength, double x, double z) {
            this.player = player;
            this.self = self;
            this.surface = surface;
            this.fall = fall;
            this.since = since;
            this.jump = jump;
            this.strength = strength;
            this.x = x;
            this.z = z;
        }
    }

    private static final class Tracker {
        boolean wasOnGround = true;
        int airTicks;
        double groundY;
        double peakY;
        double lastY = Double.NaN;
        double lastX;
        double lastZ;
        boolean falling;
        boolean spoiled;
        long seen;
        int takeoffWait;
        double takeoffX;
        double takeoffY;
        double takeoffZ;
        boolean takeoffSprint;
        boolean takeoffKnocked;
        boolean takeoffSpoiled;
        long lastJumpEffect;
        long lastLandingEffect;
        boolean sawGround;

        private Tracker() {
        }
    }

    public static enum ShowFor implements Displayable
    {
        ONLY_ME("Only Me", "Just your own landings"),
        ALL_PLAYERS("All Players", "Everyone around you");

        private final String displayName;
        private final String description;

        private ShowFor(String displayName, String description) {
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

    public static enum Trigger implements Displayable
    {
        LANDING("On landing", "Where you land"),
        JUMP("On jump", "Where you jump, the moment your feet leave the ground"),
        BOTH("Both", "Where you jump and where you land");

        private final String displayName;
        private final String description;

        private Trigger(String displayName, String description) {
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

        public boolean landing() {
            return this != JUMP;
        }

        public boolean jump() {
            return this != LANDING;
        }
    }
}


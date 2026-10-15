/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.potion.Potion
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.hit;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.HitConfirmer;
import com.furiah.visuals.core.PlayerFilter;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.fx.Anchor;
import com.furiah.visuals.fx.Basis;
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
import com.furiah.visuals.module.hit.HitContext;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.PoseSnapshot;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Silhouette;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public final class HitEffectModule
extends Module {
    private static final long EVERY_ATTACK_GAP_NANOS = 100000000L;
    private static final long SWIPE_NANOS = 60000000L;
    private static final float TINT_SECONDS = 0.25f;
    private static final double LOD_DISTANCE = 16.0;
    public final ModeSetting<HitStyle> style;
    public final ModeSetting<Trigger> trigger;
    public final BooleanSetting critBoost;
    public final BooleanSetting ignoreTeammates;
    public final BooleanSetting alsoOnMobs;
    public final BooleanSetting bodyTint;
    public final ColorSetting tintColor;
    public final SliderSetting tintIntensity;
    public final SliderSetting size;
    public final SliderSetting duration;
    public final SliderSetting speed;
    public final SliderSetting opacity;
    public final SliderSetting density;
    public final SliderSetting closeRange;
    public final BooleanSetting follow;
    public final ModeSetting<Again> again;
    public final SliderSetting maxPerTarget;
    public final BooleanSetting keepVisible;
    public final SliderSetting inWayOpacity;
    public final WorldLight lighting;
    public static final float DARK_CAP = 0.35f;
    private final HitStyleBase[] styles;
    private final EffectEngine<HitFx> engine = new EffectEngine("Hit Effect");
    private final FxParticles particles = new FxParticles(2048);
    private final Camera camera = new Camera();
    private final FxFrame frame = new FxFrame();
    private final Basis scratchBasis = new Basis();
    private final Rng rng = new Rng();
    private int seedCounter = 1;
    private int spawnCount;
    private long lastFrameNanos;
    private float renderMillis;
    private final Map<HitConfirmer.Attack, HitContext> waiting = new IdentityHashMap<HitConfirmer.Attack, HitContext>();
    private final Map<Integer, Long> lastSpawn = new HashMap<Integer, Long>();
    private static final int SWIPE_SAMPLES = 32;
    private final long[] lookTime = new long[32];
    private final float[] lookYaw = new float[32];
    private final float[] lookPitch = new float[32];
    private int lookHead;
    private final List<Tint> tints = new ArrayList<Tint>();
    private final PoseSnapshot tintPose = new PoseSnapshot();
    private final Silhouette.Look tintLook = new Silhouette.Look();
    private long testAt;
    private final EffectEngine<HitFx> previewEngine = new EffectEngine("Hit Effect preview");
    private final FxParticles previewParticles = new FxParticles(768, true);
    private final FxFrame previewFrame = new FxFrame();
    private float previewClock;
    private float nextPreviewHit;
    private int previewIndex;
    private float previewTint = -1.0f;
    private final Module.StartingLooks looks = HitEffectModule.styleLooks(new Supplier<List<SliderSetting>>(){

        @Override
        public List<SliderSetting> get() {
            return HitEffectModule.this.getSelectedStyle().lookTargets();
        }
    });
    private float frameDt;
    private long frameNow;
    private final FxPasses.Clock passClock = new FxPasses.Clock();
    private static final double[][] PREVIEW_EYES = new double[][]{{0.0, 1.62, 3.0}, {-2.5, 1.6, 1.8}, {2.5, 1.6, 1.8}, {0.25, 3.3, 2.1}, {-0.5, 0.35, 2.6}, {1.8, 2.3, 2.3}};
    private static final double[][] PREVIEW_SWIPES = new double[][]{{1.0, 0.25}, {-1.0, 0.35}, {0.8, -0.6}, {0.2, -1.0}, {-0.6, 0.8}, {1.0, -0.4}};

    public HitEffectModule() {
        super("hit_effect", "Hit Effect", "An effect on the players you hit, shaped by where and how you hit them.", true);
        this.style = (ModeSetting)this.add(new ModeSetting<HitStyle>("style", "Style", "The look of the effect.", HitStyle.class, HitStyle.VORTEX).style(ModeSetting.Style.CARDS).group("Style"));
        HitStyle[] types = HitStyle.values();
        this.styles = new HitStyleBase[types.length];
        for (HitStyle type : types) {
            HitStyleBase s;
            this.styles[type.ordinal()] = s = type.create(this);
            for (Setting setting : s.getSettings()) {
                this.add(setting);
            }
        }
        BooleanSupplier fade = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return HitEffectModule.this.style.get().lifecycle() == Lifecycle.FADE;
            }
        };
        BooleanSupplier animation = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return HitEffectModule.this.style.get().lifecycle() == Lifecycle.ANIMATION;
            }
        };
        BooleanSupplier tintOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return HitEffectModule.this.bodyTint.get();
            }
        };
        this.trigger = (ModeSetting)this.add(new ModeSetting<Trigger>("trigger", "Trigger", "Confirmed shows exactly one effect per real hit; Every Attack reacts to each click.", Trigger.class, Trigger.CONFIRMED).group("Trigger"));
        this.critBoost = (BooleanSetting)this.add(new BooleanSetting("critBoost", "Critical Boost", "Critical hits (while falling) get a bigger, brighter version.", true).group("Trigger"));
        this.ignoreTeammates = (BooleanSetting)this.add(new BooleanSetting("ignoreTeammates", "Ignore Teammates", "No effect on players of your team or name color.", false).group("Trigger"));
        this.alsoOnMobs = (BooleanSetting)this.add(new BooleanSetting("alsoOnMobs", "Also On Mobs", "Mobs and armor stands too (for testing).", false).group("Trigger"));
        this.bodyTint = (BooleanSetting)this.add(new BooleanSetting("bodyTint", "Body Tint", "Flashes the target's whole body with a color for a moment. Works with every style.", false).group("Body Tint"));
        this.tintColor = (ColorSetting)this.add(((ColorSetting)new ColorSetting("tintColor", "Tint Color", "Color of the flash.", -50066).group("Body Tint")).visibleWhen(tintOn));
        this.tintIntensity = (SliderSetting)this.add(((SliderSetting)new SliderSetting("tintIntensity", "Tint Intensity", "How strong the flash is.", 0.1, 1.0, 0.6, 0.05).group("Body Tint")).visibleWhen(tintOn));
        this.size = (SliderSetting)this.add(new SliderSetting("size", "Size", "Scales the whole effect.", 0.5, 2.0, 1.0, 0.05).unit("x").group("Look"));
        this.duration = (SliderSetting)this.add(((SliderSetting)new SliderSetting("duration", "Duration", "How long the effect lasts before it fades.", 0.5, 2.0, 1.0, 0.05).unit("x").group("Look")).visibleWhen(fade));
        this.speed = (SliderSetting)this.add(((SliderSetting)new SliderSetting("speed", "Speed", "How fast the animation plays. It always plays to the end.", 0.5, 2.0, 1.0, 0.05).unit("x").group("Look")).visibleWhen(animation));
        this.opacity = (SliderSetting)this.add(new SliderSetting("opacity", "Opacity", "How strong the effect is.", 0.1, 1.0, 1.0, 0.05).group("Look"));
        this.density = (SliderSetting)this.add(new SliderSetting("density", "Density", "How many particles, pieces and sparks.", 0.25, 2.0, 1.0, 0.05).unit("x").group("Look"));
        this.closeRange = (SliderSetting)this.add(new SliderSetting("closeRange", "Close-Range Opacity", "When the target is within 1.5 blocks, effects fade to this, so they never block your view in combos.", 0.1, 1.0, 0.6, 0.05).group("Look"));
        this.follow = (BooleanSetting)this.add(new BooleanSetting("follow", "Follow Target", "The effect moves with the target; off, it stays where the hit happened.", true).group("Behavior"));
        this.again = (ModeSetting)this.add(new ModeSetting<Again>("again", "When Hit Again", "A new hit while an animation still plays: another one on top, or none.", Again.class, Again.STACK).group("Behavior"));
        this.maxPerTarget = (SliderSetting)this.add(new SliderSetting("maxPerTarget", "Max Per Target", "Effects at once on one target.", 1.0, 6.0, 3.0, 1.0).group("Behavior"));
        final BooleanSetting keep = this.keepVisible = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("keepVisible", "Keep the Target Visible", "The effect never hides the player you hit: solid, glass and dark parts fade while they cover their body, and dark smoke stays see-through there. Close-Range Opacity still applies on top.", true).group("Advanced")).keywords("visible", "hide", "hidden", "see", "fade", "readability", "transparent", "block view"));
        this.inWayOpacity = (SliderSetting)this.add(((SliderSetting)new SliderSetting("keepVisible.opacity", "In-the-Way Opacity", "How much of a solid, glass or dark part still shows where it covers the target's body.", 20.0, 100.0, 50.0, 5.0).unit("%").group("Advanced")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return keep.get();
            }
        }));
        this.lighting = new WorldLight("Solid materials, paper and drawn strokes", "Thorn Lash, Ink Slash, Shadow Burst, and Scribble with Pencil");
        this.add(this.lighting.match);
        this.add(this.lighting.minimum);
        this.add(this.lighting.night);
        this.add(SignatureColorsWidget.setting(new SignatureColorsWidget.Source(){

            @Override
            public Signature selectedSignature() {
                return HitEffectModule.this.getSelectedStyle().signature();
            }

            @Override
            public String selectedStyleName() {
                return HitEffectModule.this.style.get().displayName();
            }
        }));
        this.style.addListener(new Runnable(){

            @Override
            public void run() {
                HitEffectModule.this.restartPreview();
            }
        });
        FuriahsVisuals.instance.getHitConfirmer().addListener(new HitConfirmer.Listener(){

            @Override
            public void onConfirmedHit(HitConfirmer.Attack attack) {
                HitEffectModule.this.confirmed(attack);
            }
        });
    }

    public HitStyleBase getStyle(HitStyle type) {
        return this.styles[type.ordinal()];
    }

    @Override
    public Module.StartingLooks startingLooks() {
        return this.looks;
    }

    public HitStyleBase getSelectedStyle() {
        return this.styles[this.style.get().ordinal()];
    }

    @Override
    public void onAttack(EntityPlayer attacker, Entity target) {
        Minecraft mc = Minecraft.func_71410_x();
        EntityPlayerSP me = mc.field_71439_g;
        if (attacker != me || me == null || target == null || target == me || !this.isValidTarget(mc, target)) {
            return;
        }
        long now = GameClock.nanos();
        this.recordLook(me, now);
        HitContext hit = this.measure(mc, me, target, now);
        int id = target.func_145782_y();
        if (this.trigger.get() == Trigger.EVERY_ATTACK) {
            Long last = this.lastSpawn.get(id);
            if (last != null && now - last < 100000000L) {
                return;
            }
            this.lastSpawn.put(id, now);
            this.spawn(hit, false);
            return;
        }
        HitConfirmer.Attack attack = FuriahsVisuals.instance.getHitConfirmer().lastAttack();
        if (attack != null && attack.target == target) {
            this.waiting.put(attack, hit);
        }
    }

    private void confirmed(HitConfirmer.Attack attack) {
        if (!this.isEnabled() || this.trigger.get() != Trigger.CONFIRMED) {
            return;
        }
        HitContext hit = this.waiting.remove(attack);
        Iterator<HitConfirmer.Attack> it = this.waiting.keySet().iterator();
        while (it.hasNext()) {
            if (it.next().targetId != attack.targetId) continue;
            it.remove();
        }
        if (hit != null) {
            this.spawn(hit, false);
        }
    }

    private boolean isValidTarget(Minecraft mc, Entity target) {
        if (!(target instanceof EntityLivingBase) || target.field_70128_L || target.func_82150_aj()) {
            return false;
        }
        if (target instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer)target;
            if (p.func_175149_v()) {
                return false;
            }
            return !this.ignoreTeammates.get() || !PlayerFilter.isTeammate(mc, p);
        }
        return this.alsoOnMobs.get();
    }

    private HitContext measure(Minecraft mc, EntityPlayerSP me, Entity target, long now) {
        HitContext hit = new HitContext();
        hit.target = target;
        hit.targetId = target.func_145782_y();
        hit.time = now;
        hit.feetX = target.field_70165_t;
        hit.feetY = target.field_70163_u;
        hit.feetZ = target.field_70161_v;
        hit.width = target.field_70130_N;
        hit.height = target.field_70131_O;
        Vec3 eye = me.func_174824_e(1.0f);
        Vec3 look = me.func_70676_i(1.0f);
        double border = target.func_70111_Y();
        AxisAlignedBB box = target.func_174813_aQ().func_72314_b(border, border, border);
        Vec3 impact = null;
        MovingObjectPosition over = mc.field_71476_x;
        if (over != null && over.field_72308_g == target && over.field_72307_f != null && !box.func_72318_a(eye)) {
            impact = over.field_72307_f;
        }
        if (impact == null) {
            MovingObjectPosition m = box.func_72327_a(eye, eye.func_72441_c(look.field_72450_a * 8.0, look.field_72448_b * 8.0, look.field_72449_c * 8.0));
            impact = m != null && m.field_72307_f != null ? m.field_72307_f : HitEffectModule.closestPointOnBox(box, eye, look);
        }
        hit.offX = impact.field_72450_a - hit.feetX;
        hit.offY = impact.field_72448_b - hit.feetY;
        hit.offZ = impact.field_72449_c - hit.feetZ;
        this.direction(hit, eye.field_72450_a, eye.field_72448_b, eye.field_72449_c, look.field_72450_a, look.field_72448_b, look.field_72449_c);
        this.swipe(hit, now, me.field_70173_aa);
        hit.crit = HitEffectModule.isCrit(me, target);
        double ground = Terrain.surfaceAt((World)mc.field_71441_e, target.field_70165_t, target.field_70161_v, target.field_70163_u, 0.3, 6.0);
        hit.groundY = Double.isNaN(ground) ? target.field_70163_u - 6.0 : ground;
        return hit;
    }

    private static Vec3 closestPointOnBox(AxisAlignedBB box, Vec3 eye, Vec3 look) {
        double cx = (box.field_72340_a + box.field_72336_d) / 2.0;
        double cy = (box.field_72338_b + box.field_72337_e) / 2.0;
        double cz = (box.field_72339_c + box.field_72334_f) / 2.0;
        double t = Math.max(0.0, (cx - eye.field_72450_a) * look.field_72450_a + (cy - eye.field_72448_b) * look.field_72448_b + (cz - eye.field_72449_c) * look.field_72449_c);
        double px = eye.field_72450_a + look.field_72450_a * t;
        double py = eye.field_72448_b + look.field_72448_b * t;
        double pz = eye.field_72449_c + look.field_72449_c * t;
        return new Vec3(HitEffectModule.clamp(px, box.field_72340_a, box.field_72336_d), HitEffectModule.clamp(py, box.field_72338_b, box.field_72337_e), HitEffectModule.clamp(pz, box.field_72339_c, box.field_72334_f));
    }

    private static double clamp(double v, double min, double max) {
        return v < min ? min : (v > max ? max : v);
    }

    private void direction(HitContext hit, double ex, double ey, double ez, double lookX, double lookY, double lookZ) {
        double dz;
        double dy;
        double dx = hit.impactX() - ex;
        double len = Math.sqrt(dx * dx + (dy = hit.impactY() - ey) * dy + (dz = hit.impactZ() - ez) * dz);
        if (len < 1.0E-4) {
            dx = lookX;
            dy = lookY;
            dz = lookZ;
            len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
        hit.dirX = dx / len;
        hit.dirY = dy / len;
        hit.dirZ = dz / len;
        Basis b = this.scratchBasis.set(hit.dirX, hit.dirY, hit.dirZ);
        double across = hit.offX * b.rx + hit.offZ * b.rz;
        hit.side = across >= 0.0 ? 1 : -1;
    }

    private static boolean isCrit(EntityPlayerSP me, Entity target) {
        return me.field_70143_R > 0.0f && !me.field_70122_E && !me.func_70617_f_() && !me.func_70090_H() && !me.func_70644_a(Potion.field_76440_q) && me.field_70154_o == null && target instanceof EntityLivingBase;
    }

    private void recordLook(EntityPlayerSP me, long now) {
        if (now - this.lookTime[this.lookHead] < 4000000L) {
            this.lookYaw[this.lookHead] = me.field_70177_z;
            this.lookPitch[this.lookHead] = me.field_70125_A;
            return;
        }
        this.lookHead = (this.lookHead + 1) % 32;
        this.lookTime[this.lookHead] = now;
        this.lookYaw[this.lookHead] = me.field_70177_z;
        this.lookPitch[this.lookHead] = me.field_70125_A;
    }

    private void swipe(HitContext hit, long now, int tick) {
        double sy;
        double sx;
        double len;
        int j;
        float yawNow = this.lookYaw[this.lookHead];
        float pitchNow = this.lookPitch[this.lookHead];
        float dYaw = 0.0f;
        float dPitch = 0.0f;
        for (int k = 1; k < 32 && this.lookTime[j = (this.lookHead - k + 32) % 32] != 0L; ++k) {
            dYaw = MathHelper.func_76142_g((float)(yawNow - this.lookYaw[j]));
            dPitch = pitchNow - this.lookPitch[j];
            if (now - this.lookTime[j] >= 60000000L) break;
        }
        if ((len = Math.sqrt((sx = (double)dYaw) * sx + (sy = (double)(-dPitch)) * sy)) < 0.35) {
            this.rng.seed(tick, hit.targetId);
            sx = this.rng.next() < 0.5f ? 1.0 : -1.0;
            sy = this.rng.next() < 0.5f ? 0.75 : -0.75;
            len = Math.sqrt(sx * sx + sy * sy);
        }
        hit.screenSwipeX = (float)(sx /= len);
        hit.screenSwipeY = (float)(sy /= len);
        Basis b = this.scratchBasis.set(hit.dirX, hit.dirY, hit.dirZ);
        hit.swipeX = b.rx * sx + b.ux * sy;
        hit.swipeY = b.ry * sx + b.uy * sy;
        hit.swipeZ = b.rz * sx + b.uz * sy;
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.func_71410_x();
        long now = GameClock.nanos();
        if (mc.field_71439_g != null) {
            this.recordLook(mc.field_71439_g, now);
        }
        if (this.testAt != 0L && GameClock.millis() >= this.testAt && mc.field_71462_r == null) {
            this.testAt = 0L;
            this.playTest(mc);
        }
        if (!this.waiting.isEmpty()) {
            HitConfirmer confirmer = FuriahsVisuals.instance.getHitConfirmer();
            Iterator<HitConfirmer.Attack> it = this.waiting.keySet().iterator();
            while (it.hasNext()) {
                if (confirmer.isPending(it.next())) continue;
                it.remove();
            }
        }
        if (this.lastSpawn.size() > 64) {
            this.lastSpawn.clear();
        }
    }

    private void spawn(HitContext hit, boolean preview) {
        Minecraft mc;
        Entity viewer;
        EffectEngine<HitFx> target = preview ? this.previewEngine : this.engine;
        FxParticles pool = preview ? this.previewParticles : this.particles;
        HitStyleBase s = this.getSelectedStyle();
        Lifecycle lifecycle = s.lifecycle();
        if (!preview && this.again.get() == Again.IGNORE && target.isRunning(hit.targetId, Lifecycle.ANIMATION)) {
            return;
        }
        target.setLimits(32, this.maxPerTarget.getInt());
        float timeScale = lifecycle == Lifecycle.FADE ? this.duration.getFloat() : 1.0f / this.speed.getFloat();
        boolean crit = hit.crit && this.critBoost.get();
        Anchor anchor = !preview && this.follow.get() && hit.target != null ? Anchor.entity(hit.target, hit.offX, hit.offY, hit.offZ, true, 1.0f) : Anchor.fixed(hit.feetX, hit.feetY, hit.feetZ, hit.offX, hit.offY, hit.offZ);
        if (hit.target instanceof EntityLivingBase) {
            hit.pose.capture((EntityLivingBase)hit.target, 1.0f);
        } else if (preview) {
            hit.pose.copy(PoseSnapshot.PREVIEW_MANNEQUIN);
        }
        int seed = Rng.mix(this.seedCounter++ * -1640531535 ^ (int)System.nanoTime());
        HitFx fx = new HitFx(s, hit, anchor, s.baseSeconds() * timeScale, timeScale, seed, pool, this.size.getFloat(), this.opacity.getFloat(), this.density.getFloat(), crit, preview);
        if (!preview && (viewer = (mc = Minecraft.func_71410_x()).func_175606_aa()) != null && viewer.func_70092_e(hit.impactX(), hit.impactY(), hit.impactZ()) > 256.0) {
            fx.lod = true;
        }
        if (!target.add(fx)) {
            return;
        }
        if (!preview) {
            ++this.spawnCount;
        }
        if (this.bodyTint.get()) {
            if (preview) {
                this.previewTint = 0.0f;
            } else if (hit.target instanceof EntityPlayer) {
                this.startTint((EntityLivingBase)hit.target);
            }
        }
    }

    private void startTint(EntityLivingBase e) {
        long now = GameClock.nanos();
        for (int i = 0; i < this.tints.size(); ++i) {
            if (this.tints.get((int)i).entity != e) continue;
            this.tints.get((int)i).start = now;
            return;
        }
        this.tints.add(new Tint(e, now));
    }

    @Override
    public void onPrepareWorld(float partialTicks) {
        Minecraft mc = Minecraft.func_71410_x();
        long now = GameClock.nanos();
        float dt = this.lastFrameNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrameNanos) / 1.0E9f);
        this.lastFrameNanos = now;
        this.frameDt = dt;
        this.frameNow = now;
        if (mc.field_71439_g != null) {
            this.recordLook(mc.field_71439_g, now);
        }
        this.engine.update(dt, partialTicks, (World)mc.field_71441_e);
        this.particles.update(dt);
        for (int i = this.tints.size() - 1; i >= 0; --i) {
            Tint t = this.tints.get(i);
            if (!((float)(now - t.start) / 1.0E9f > 0.25f) && !t.entity.field_70128_L) continue;
            this.tints.remove(i);
        }
        boolean passes = false;
        for (int i = 0; i < this.engine.size() && !passes; ++i) {
            passes = this.engine.list().get(i).passes() != 0;
        }
        if (!passes) {
            return;
        }
        long start = System.nanoTime();
        this.camera.captureWorld();
        this.fillFrame(mc, partialTicks, dt, now);
        this.fades();
        this.lighting.frame((World)mc.field_71441_e, partialTicks);
        float inWay = this.inWayOpacity.getFloat() / 100.0f;
        for (int i = 0; i < this.engine.size(); ++i) {
            HitFx fx = this.engine.list().get(i);
            if (fx.passes() == 0) continue;
            fx.passFrame = this.frame;
            float level = this.lighting.level((World)mc.field_71441_e, fx.cx(), fx.cy(), fx.cz());
            fx.light = this.lighting.light(level);
            fx.night = this.lighting.night(level);
            fx.keep.set(this.camera, fx.anchor.feetX() - this.frame.viewX, fx.anchor.feetY() - this.frame.viewY, fx.anchor.feetZ() - this.frame.viewZ, fx.hit.width, fx.hit.height, this.keepVisible.get(), inWay, 0.35f);
            FxPasses.submit(fx, this.passClock);
        }
        this.passClock.nanos += System.nanoTime() - start;
    }

    private void fades() {
        for (int i = 0; i < this.engine.size(); ++i) {
            HitFx fx = this.engine.list().get(i);
            float d = (float)Math.sqrt(this.frame.distanceSqToEye(fx.cx(), fx.cy(), fx.cz()));
            fx.fade = Easing.lerp(this.closeRange.getFloat(), 1.0f, Easing.smoothstep(1.5f, 2.3f, d));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void onRenderWorld(float partialTicks) {
        Minecraft mc = Minecraft.func_71410_x();
        long now = this.frameNow;
        float dt = this.frameDt;
        float passMillis = this.passClock.takeMillis();
        if (this.engine.isEmpty() && this.particles.isEmpty() && this.tints.isEmpty()) {
            return;
        }
        long start = System.nanoTime();
        Textures.ensureLoaded();
        RenderState.begin();
        try {
            this.camera.captureModelView();
            Vfx.setCamera(this.camera);
            this.fillFrame(mc, partialTicks, dt, now);
            this.fades();
            for (int i = 0; i < this.tints.size(); ++i) {
                Tint t = this.tints.get(i);
                if (t.entity.func_82150_aj() || t.entity instanceof EntityPlayer && FuriahsVisuals.instance.getModules().hidesPlayer((EntityPlayer)t.entity)) continue;
                this.drawTint(this.tintPose.capture(t.entity, partialTicks), (float)(now - t.start) / 1.0E9f, this.frame.viewX, this.frame.viewY, this.frame.viewZ);
            }
            this.engine.render(this.frame);
            this.particles.render(this.frame.viewX, this.frame.viewY, this.frame.viewZ);
        }
        finally {
            RenderState.end();
        }
        float ms = (float)(System.nanoTime() - start) / 1000000.0f + passMillis;
        this.renderMillis = this.renderMillis == 0.0f ? ms : this.renderMillis + (ms - this.renderMillis) * 0.05f;
    }

    private void fillFrame(Minecraft mc, float pt, float dt, long now) {
        Entity v;
        FxFrame f = this.frame;
        f.cam = this.camera;
        f.viewX = mc.func_175598_ae().field_78730_l;
        f.viewY = mc.func_175598_ae().field_78731_m;
        f.viewZ = mc.func_175598_ae().field_78728_n;
        Object object = v = mc.func_175606_aa() != null ? mc.func_175606_aa() : mc.field_71439_g;
        if (v != null) {
            f.eyeX = v.field_70142_S + (v.field_70165_t - v.field_70142_S) * (double)pt;
            f.eyeY = v.field_70137_T + (v.field_70163_u - v.field_70137_T) * (double)pt + (double)v.func_70047_e();
            f.eyeZ = v.field_70136_U + (v.field_70161_v - v.field_70136_U) * (double)pt;
        }
        f.partialTicks = pt;
        f.dt = dt;
        f.now = now;
        f.frameId = FxFrame.currentFrame();
        f.preview = false;
        f.world = mc.field_71441_e;
        f.firstPerson = mc.field_71474_y.field_74320_O == 0;
    }

    private void drawTint(PoseSnapshot pose, float t, double offX, double offY, double offZ) {
        float k = t < 0.04f ? t / 0.04f : (float)Math.pow(Math.max(0.0f, 1.0f - (t - 0.04f) / 0.21000001f), 1.6);
        float strength = this.tintIntensity.getFloat() * k;
        if (strength <= 0.003f) {
            return;
        }
        this.tintLook.reset();
        this.tintLook.color = this.tintColor;
        this.tintLook.fill = 0.85f * strength;
        this.tintLook.rim = 0.7f * strength;
        this.tintLook.inflate = 1.1f;
        this.tintLook.rimWidth = 0.6f;
        Silhouette.draw(pose, offX, offY, offZ, this.tintLook);
    }

    @Override
    public void onWorldChange() {
        this.engine.clear();
        this.particles.clear();
        this.waiting.clear();
        this.lastSpawn.clear();
        this.tints.clear();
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

    public HitFx newestForTest() {
        return this.engine.isEmpty() ? null : this.engine.list().get(this.engine.size() - 1);
    }

    public int runningForTest() {
        return this.engine.size();
    }

    public int cutShort(int targetId) {
        int i;
        int n = 0;
        for (i = 0; i < this.engine.size(); ++i) {
            HitFx fx = this.engine.list().get(i);
            if (fx.entityId != targetId || !(fx.cut < 0.0f) || !(fx.age < 0.6f)) continue;
            fx.cut = 0.0f;
            ++n;
        }
        for (i = this.tints.size() - 1; i >= 0; --i) {
            if (this.tints.get((int)i).entity.func_145782_y() != targetId) continue;
            this.tints.remove(i);
        }
        return n;
    }

    @Override
    public boolean hasTestAction() {
        return true;
    }

    @Override
    public String getTestTooltip() {
        return "Closes the menu, then plays the style on the player you look at, or on your test dummy";
    }

    @Override
    public void runTest() {
        this.testAt = GameClock.millis() + 250L;
    }

    public void playTest(Minecraft mc) {
        this.playTest(mc, false);
    }

    public void playTest(Minecraft mc, boolean forceCrit) {
        if (mc.field_71439_g == null || mc.field_71441_e == null) {
            return;
        }
        EntityOtherPlayerMP target = null;
        MovingObjectPosition over = mc.field_71476_x;
        if (over != null && over.field_72308_g instanceof EntityLivingBase && !over.field_72308_g.func_82150_aj()) {
            target = over.field_72308_g;
        }
        if (target == null) {
            target = TestDummy.get();
        }
        if (target == null) {
            FuriahsVisuals.chat("Look at a player, or spawn a test dummy with /furiah dummy.");
            return;
        }
        long now = GameClock.nanos();
        this.recordLook(mc.field_71439_g, now);
        HitContext hit = this.measure(mc, mc.field_71439_g, (Entity)target, now);
        hit.crit |= forceCrit;
        this.spawn(hit, false);
    }

    public int getSpawnCount() {
        return this.spawnCount;
    }

    @Override
    public int getAccentColor(double time) {
        return this.getSelectedStyle().color.getDisplayColor();
    }

    @Override
    public int getOptionColor(Setting setting, Enum<?> option, double time) {
        if (setting == this.style && option instanceof HitStyle) {
            return this.getStyle((HitStyle)((HitStyle)option)).color.getDisplayColor();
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
            return "Hits come from changing sides";
        }
        return String.format(Locale.ROOT, "%.2f ms / frame", Float.valueOf(this.renderMillis));
    }

    @Override
    public void restartPreview() {
        this.previewEngine.clear();
        this.previewParticles.clear();
        this.previewClock = 0.0f;
        this.nextPreviewHit = 0.25f;
        this.previewTint = -1.0f;
    }

    private void spawnPreviewHit() {
        int k = this.previewIndex++ % PREVIEW_EYES.length;
        double ex = PREVIEW_EYES[k][0];
        double ey = PREVIEW_EYES[k][1];
        double ez = PREVIEW_EYES[k][2];
        this.rng.seed(this.previewIndex, 77);
        double ax = (double)this.rng.signed() * 0.12;
        double ay = 1.2 + (double)this.rng.signed() * 0.2;
        AxisAlignedBB box = new AxisAlignedBB(-0.4, -0.1, -0.4, 0.4, 1.9, 0.4);
        Vec3 eye = new Vec3(ex, ey, ez);
        double lx = ax - ex;
        double ly = ay - ey;
        double lz = -ez;
        double ll = Math.sqrt(lx * lx + ly * ly + lz * lz);
        Vec3 look = new Vec3(lx / ll, ly / ll, lz / ll);
        MovingObjectPosition m = box.func_72327_a(eye, eye.func_72441_c(look.field_72450_a * 8.0, look.field_72448_b * 8.0, look.field_72449_c * 8.0));
        Vec3 impact = m != null && m.field_72307_f != null ? m.field_72307_f : HitEffectModule.closestPointOnBox(box, eye, look);
        HitContext hit = new HitContext();
        hit.targetId = -2;
        hit.time = ClientClock.nanos();
        hit.offX = impact.field_72450_a;
        hit.offY = impact.field_72448_b;
        hit.offZ = impact.field_72449_c;
        this.direction(hit, ex, ey, ez, look.field_72450_a, look.field_72448_b, look.field_72449_c);
        Basis b = this.scratchBasis.set(hit.dirX, hit.dirY, hit.dirZ);
        double sx = PREVIEW_SWIPES[k][0];
        double sy = PREVIEW_SWIPES[k][1];
        double sl = Math.sqrt(sx * sx + sy * sy);
        hit.swipeX = (b.rx * sx + b.ux * sy) / sl;
        hit.swipeY = (b.ry * sx + b.uy * sy) / sl;
        hit.swipeZ = (b.rz * sx + b.uz * sy) / sl;
        hit.crit = k == 3;
        hit.groundY = 0.0;
        this.spawn(hit, true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPreview(float dt) {
        this.previewClock += dt;
        if (this.previewClock >= this.nextPreviewHit) {
            this.spawnPreviewHit();
            HitStyleBase s = this.getSelectedStyle();
            float scale = s.lifecycle() == Lifecycle.FADE ? this.duration.getFloat() : 1.0f / this.speed.getFloat();
            this.nextPreviewHit = this.previewClock + Math.max(1.0f, s.baseSeconds() * scale + 0.35f);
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
            if (this.previewTint >= 0.0f) {
                this.previewTint += dt;
                if (this.previewTint > 0.25f) {
                    this.previewTint = -1.0f;
                } else {
                    this.drawTint(PoseSnapshot.PREVIEW_MANNEQUIN, this.previewTint, 0.0, 0.0, 0.0);
                }
            }
            this.previewEngine.render(f);
            for (int i = 0; i < this.previewEngine.size(); ++i) {
                HitFx fx = this.previewEngine.list().get(i);
                fx.passFrame = f;
                fx.light = 1.0f;
                fx.night = this.lighting.previewNight();
                fx.keep.set(this.camera, 0.0, 0.0, 0.0, fx.hit.width, fx.hit.height, this.keepVisible.get(), this.inWayOpacity.getFloat() / 100.0f, 0.35f);
            }
            FxPasses.drawNow(this.previewEngine.list());
            this.previewParticles.render(0.0, 0.0, 0.0);
        }
        finally {
            RenderState.end();
        }
    }

    private static final class Tint {
        final EntityLivingBase entity;
        long start;

        Tint(EntityLivingBase entity, long start) {
            this.entity = entity;
            this.start = start;
        }
    }

    public static enum Again implements Displayable
    {
        STACK("Stack", "Play another one on top, up to the limit"),
        IGNORE("Ignore", "Skip hits until the animation has finished");

        private final String displayName;
        private final String description;

        private Again(String displayName, String description) {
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
        CONFIRMED("Confirmed Hit", "When the server confirms the damage"),
        EVERY_ATTACK("Every Attack", "On every attack that connects");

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
    }
}


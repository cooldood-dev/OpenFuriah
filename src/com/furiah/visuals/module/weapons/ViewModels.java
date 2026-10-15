/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.MovingObjectPosition$MovingObjectType
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.module.weapons.Animator;
import com.furiah.visuals.module.weapons.BowDraw;
import com.furiah.visuals.module.weapons.Clip;
import com.furiah.visuals.module.weapons.Engine;
import com.furiah.visuals.module.weapons.EyeMotion;
import com.furiah.visuals.module.weapons.FirstPersonRenderer;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.Motion;
import com.furiah.visuals.module.weapons.Pose;
import com.furiah.visuals.module.weapons.Rig;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponRenderer;
import com.furiah.visuals.module.weapons.WeaponRule;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponsModule;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.opengl.GL11;

final class ViewModels {
    static final float[] SHOULDER_R = new float[]{1.4f, -1.2f, -0.2f};
    static final float[] SHOULDER_L = new float[]{-1.4f, -1.2f, -0.2f};
    static final float[] EMPTY_FIST = new float[]{-0.5f, -0.5f, -0.78f};
    static final float[] EMPTY_HANDLE = new float[]{0.62f, 0.3f, -0.72f};
    private static final float DUAL_OUT = 0.05f;
    private static final float DUAL_DOWN = 0.04f;
    static WeaponDef.Hold testHold;
    static float[] testShoulder;
    static boolean testBlocking;
    static boolean testArcs;
    static float lastFlareForTest;
    private final WeaponsModule module;
    private final FirstPersonRenderer fp;
    boolean game;
    final Hand right = new Hand(false);
    final Hand left = new Hand(true);
    private final Random random = new Random();
    private final Body body = new Body();
    Boolean dualOverride;
    private long frame = -1L;
    private long lastNanos;
    private int lastSlot = -1;
    private Item lastItem;
    private String lastWeapon;
    private String lastLeft;
    private boolean lastSwinging;
    private int lastSwingInt;
    private boolean showing;
    private boolean nextLeft;
    private final float[] swipe = new float[2];
    private WeaponDef leftDef;
    private float vanillaLeftSwing = -1.0f;
    private long vanillaLeftStart;
    private final Mat4 fist = new Mat4();
    private final Mat4 fistRot = new Mat4();
    private final Mat4 weapon = new Mat4();
    private final Mat4 basis = new Mat4();
    private final float[] pos = new float[3];
    private final float[] tip = new float[3];
    private final float[] edge = new float[3];
    private final float[] v = new float[4];
    private final float[] h = new float[4];
    private final float[] q = new float[4];
    private final float[] bx = new float[3];
    private final float[] by = new float[3];
    private final float[] bz = new float[3];
    private boolean previewSwing;
    private boolean previewDraw;
    boolean previewBlocking;
    boolean compareFx;
    long guardUntil;
    private float turnYaw;
    private float turnPitch;
    private float lastYaw;
    private float lastPitch;
    private float lookFar = 8.0f;
    private boolean turnFresh = true;
    private final float[] eyeAt = new float[4];
    private final float[] eyeLook = new float[3];
    private final float[] eyeHolder = new float[3];

    long nanos() {
        return this.game ? GameClock.nanos() : ClientClock.nanos();
    }

    ViewModels(WeaponsModule module, FirstPersonRenderer fp) {
        this.module = module;
        this.fp = fp;
    }

    private boolean dual(WeaponDef def) {
        boolean on = this.dualOverride != null ? this.dualOverride.booleanValue() : this.module.dualWield.get();
        return on && (!def.twoHanded || def.dualHold != null);
    }

    boolean render(Minecraft mc, ItemStack held, WeaponDef def, WeaponSettings s, float pt, boolean mask, boolean leaving) {
        long id;
        EntityPlayerSP player = mc.field_71439_g;
        if (player == null) {
            return false;
        }
        WeaponAssets a = WeaponAssets.of(def, WeaponAssets.Tier.FULL);
        a.request(this.module.textureSize());
        if (!a.ready()) {
            WeaponAssets.pump();
            if (!a.ready()) {
                return leaving;
            }
        }
        this.leftDef = this.dual(def) ? this.module.leftWeaponOf(def) : null;
        WeaponAssets la = null;
        if (this.leftDef != null && !this.leftDef.isVanilla()) {
            la = WeaponAssets.of(this.leftDef, WeaponAssets.Tier.FULL);
            la.request(this.module.textureSize());
            if (!la.ready()) {
                la = null;
            }
        }
        if ((id = FxFrame.currentFrame()) != this.frame || !mask && this.frame < 0L) {
            this.frame = id;
            long now = this.nanos();
            float dt = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastNanos) / 1.0E9f);
            this.lastNanos = now;
            this.update(player, held, def, s, leaving, pt, dt, now);
        }
        if (leaving && this.right.anim.left()) {
            return true;
        }
        boolean timing = WeaponsModule.timingForTest && !mask;
        long started = 0L;
        if (timing) {
            started = System.nanoTime();
        }
        this.fp.clear();
        this.fp.fx.frame((Entity)player, pt, this.nanos());
        boolean leftHanded = s.leftHanded.get();
        boolean dual = this.leftDef != null;
        this.body.of((AbstractClientPlayer)player);
        this.compose(this.body, this.right, a, s, def.isBow() != leftHanded, dual, dual ? null : this.right.pose);
        if (dual && la != null) {
            this.compose(this.body, this.left, la, this.module.settingsOf(this.leftDef), !leftHanded, true, null);
        }
        this.addGhosts();
        this.fp.draw(mc, pt, s.fov.getFloat(), this.module.antiAliasing.get(), mask, this.module.time(), this.nanos());
        if (timing) {
            WeaponsModule.noteFirstPerson(System.nanoTime() - started);
        }
        if (dual && this.leftDef.isVanilla() && held != null && !mask) {
            this.drawVanillaLeft(mc, player, held, !leftHanded, pt);
        }
        return true;
    }

    void previewSwing() {
        this.previewSwing = true;
    }

    void previewDraw() {
        this.previewDraw = true;
    }

    boolean preview(WeaponDef def, WeaponSettings s, Body look, float dt) {
        String leftId;
        WeaponAssets a = WeaponAssets.of(def, WeaponAssets.Tier.FULL);
        a.request(this.module.textureSize());
        if (!a.ready()) {
            WeaponAssets.pump();
            if (!a.ready()) {
                return false;
            }
        }
        this.leftDef = this.dual(def) ? this.module.leftWeaponOf(def) : null;
        WeaponAssets la = null;
        if (this.leftDef != null && !this.leftDef.isVanilla()) {
            la = WeaponAssets.of(this.leftDef, WeaponAssets.Tier.FULL);
            la.request(this.module.textureSize());
            if (!la.ready()) {
                la = null;
            }
        }
        long now = this.nanos();
        boolean dual = this.leftDef != null;
        this.turnPitch = 0.0f;
        this.turnYaw = 0.0f;
        this.turnFresh = true;
        this.lookFar = 8.0f;
        this.right.set(def, s, dual);
        if (dual && !this.leftDef.isVanilla()) {
            this.left.set(this.leftDef, this.module.settingsOf(this.leftDef), true);
        }
        String string = leftId = dual ? this.leftDef.id : null;
        if (!this.showing || this.previewDraw || !def.id.equals(this.lastWeapon) || (leftId == null ? this.lastLeft != null : !leftId.equals(this.lastLeft))) {
            this.startDraw(this.right);
            if (dual && !this.leftDef.isVanilla()) {
                this.startDraw(this.left);
            }
            this.previewDraw = false;
        }
        this.showing = true;
        this.lastWeapon = def.id;
        this.lastLeft = leftId;
        if (this.previewSwing) {
            this.previewSwing = false;
            this.swingHands(false, 6, dual, now);
        }
        if (this.previewBlocking) {
            this.cancelInspects();
        }
        this.step(this.right, null, def, s, dual, this.previewBlocking, 1.0f, dt);
        if (dual && !this.leftDef.isVanilla()) {
            this.step(this.left, null, this.leftDef, this.module.settingsOf(this.leftDef), true, this.previewBlocking, 1.0f, dt);
        }
        if (this.vanillaLeftSwing >= 0.0f) {
            this.vanillaLeftSwing = (float)(now - this.vanillaLeftStart) / 1.0E9f / 0.3f;
            if (this.vanillaLeftSwing >= 1.0f) {
                this.vanillaLeftSwing = -1.0f;
            }
        }
        this.fp.clear();
        this.fp.fx.frameStill(now);
        this.fp.fx.update(dt);
        boolean leftHanded = s.leftHanded.get();
        this.compose(look, this.right, a, s, def.isBow() != leftHanded, dual, dual ? null : this.right.pose);
        if (dual && la != null) {
            this.compose(look, this.left, la, this.module.settingsOf(this.leftDef), !leftHanded, true, null);
        }
        this.addGhosts();
        return true;
    }

    boolean previewInspect(String id) {
        Clip lc;
        Clip c;
        Clip clip = c = this.right.def == null ? null : this.module.inspects.clipFor(this.right.def, id);
        if (c == null) {
            return false;
        }
        this.right.anim.startInspect(c, this.module.inspectSpeed.getFloat());
        if (this.leftDef != null && !this.leftDef.isVanilla() && this.left.def == this.leftDef && (lc = this.module.inspects.clipFor(this.left.def, id)) != null) {
            this.left.anim.startInspect(lc, this.module.inspectSpeed.getFloat());
        }
        return true;
    }

    boolean previewVanillaLeft() {
        return this.leftDef != null && this.leftDef.isVanilla();
    }

    void drawPreviewVanillaLeft(Minecraft mc, ItemStack stack, boolean leftHanded) {
        this.drawVanillaLeft(mc, null, stack, !leftHanded, 1.0f);
    }

    void updateOnly(Minecraft mc, ItemStack held, WeaponDef def, WeaponSettings s, float pt) {
        EntityPlayerSP player = mc.field_71439_g;
        long id = FxFrame.currentFrame();
        if (player == null || id == this.frame) {
            return;
        }
        this.frame = id;
        long now = this.nanos();
        float dt = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastNanos) / 1.0E9f);
        this.lastNanos = now;
        this.leftDef = this.dual(def) ? this.module.leftWeaponOf(def) : null;
        this.update(player, held, def, s, false, pt, dt, now);
    }

    private void update(EntityPlayerSP p, ItemStack held, WeaponDef def, WeaponSettings s, boolean leaving, float pt, float dt, long now) {
        boolean blocking;
        String leftId;
        boolean dual = this.leftDef != null;
        this.turning(p, pt, dt);
        this.right.set(def, s, dual);
        if (dual && !this.leftDef.isVanilla()) {
            this.left.set(this.leftDef, this.module.settingsOf(this.leftDef), true);
        }
        int slot = p.field_71071_by.field_70461_c;
        Item item = held == null ? null : held.func_77973_b();
        String string = leftId = dual ? this.leftDef.id : null;
        if (leaving) {
            this.right.anim.leave();
            this.left.anim.leave();
        } else if (!this.showing || slot != this.lastSlot || item != this.lastItem || !def.id.equals(this.lastWeapon) || (leftId == null ? this.lastLeft != null : !leftId.equals(this.lastLeft))) {
            this.startDraw(this.right);
            if (dual && !this.leftDef.isVanilla()) {
                this.startDraw(this.left);
            }
            this.lastSwinging = p.field_82175_bq;
            this.lastSwingInt = p.field_110158_av;
            this.module.inspects.drawn(this.right);
        }
        this.showing = !leaving;
        this.lastSlot = slot;
        this.lastItem = item;
        this.lastWeapon = def.id;
        this.lastLeft = leftId;
        boolean swinging = p.field_82175_bq;
        int si = p.field_110158_av;
        if (!(leaving || !swinging || this.lastSwinging && si >= this.lastSwingInt)) {
            this.swing(p, dual, now);
        }
        this.lastSwinging = swinging;
        this.lastSwingInt = si;
        boolean bl = blocking = p.func_70632_aY() || testBlocking || now < this.guardUntil;
        if (blocking || p.func_71039_bw()) {
            this.cancelInspects();
        }
        this.step(this.right, p, def, s, dual, blocking, pt, dt);
        if (dual && !this.leftDef.isVanilla()) {
            this.step(this.left, p, this.leftDef, this.module.settingsOf(this.leftDef), true, blocking, pt, dt);
        }
        if (this.vanillaLeftSwing >= 0.0f) {
            this.vanillaLeftSwing = (float)(now - this.vanillaLeftStart) / 1.0E9f / ((float)ViewModels.armSwingTicks(p) * 0.05f);
            if (this.vanillaLeftSwing >= 1.0f) {
                this.vanillaLeftSwing = -1.0f;
            }
        }
    }

    private void cancelInspects() {
        this.right.anim.cancelInspect();
        this.left.anim.cancelInspect();
    }

    private void startDraw(Hand hand) {
        WeaponOptions.Draw d = this.module.draw.get();
        Clip clip = d == WeaponOptions.Draw.OFF ? null : this.module.clips.get(hand.def.draw != null ? hand.def.draw : hand.def.animations + "_draw");
        hand.anim.reset();
        hand.anim.startDraw(clip, d == WeaponOptions.Draw.QUICK ? 2.0f : 1.0f);
        if (hand.def.engine) {
            hand.engine.draw();
        }
    }

    private void onEvent(Hand hand, Clip.Event e) {
        if (hand.def == null) {
            return;
        }
        if ("ignite".equals(e.type)) {
            hand.ignite = true;
            return;
        }
        if ("flare".equals(e.type)) {
            hand.emberBurst = true;
            return;
        }
        if ("dust".equals(e.type)) {
            hand.dust = true;
            return;
        }
        if ("leaves".equals(e.type)) {
            int n = 3;
            try {
                n = e.arg != null ? Integer.parseInt(e.arg.trim()) : 3;
            }
            catch (NumberFormatException ex) {
                n = 3;
            }
            hand.leaves = Math.min(12, hand.leaves + Math.max(0, n));
            return;
        }
        if ("spark".equals(e.type)) {
            hand.zap = 1.0f;
            hand.arcSparks = true;
            return;
        }
        if ("pluck".equals(e.type)) {
            hand.bow.pluck();
            return;
        }
        if ("eye".equals(e.type)) {
            hand.eye.event(e.arg != null ? e.arg.trim() : "");
            return;
        }
        if (!hand.def.engine) {
            return;
        }
        if ("rev".equals(e.type)) {
            hand.engine.rev();
        } else if ("stall".equals(e.type)) {
            hand.engine.stop();
        } else if ("pull".equals(e.type)) {
            if (this.game) {
                this.module.chainsawSound.pull();
            }
        } else if ("start".equals(e.type)) {
            hand.engine.caught();
        } else if ("smoke".equals(e.type)) {
            Hand hand2 = hand;
            hand2.smoke = hand2.smoke + 1.0f;
        }
    }

    private void step(Hand hand, EntityPlayerSP p, WeaponDef def, WeaponSettings s, boolean dual, boolean blocking, float pt, float dt) {
        hand.motion.update(p, pt, dt, s, def.mass, def.twoHanded && !dual);
        hand.stepDangles(dt);
        hand.lastDt = dt;
        if (def.engine) {
            if (!hand.engine.running && !hand.anim.inspecting()) {
                hand.engine.start();
            }
            hand.engine.update(dt, s.vibration == null || s.vibration.get());
            if (hand.engine.running) {
                Hand hand2 = hand;
                hand2.wisp = hand2.wisp + dt * (0.45f + 2.2f * hand.engine.throttle);
                if (hand.wisp >= 1.0f) {
                    hand2 = hand;
                    hand2.wisp = hand2.wisp - 1.0f;
                    hand2 = hand;
                    hand2.smoke = hand2.smoke + (0.15f + 0.25f * hand.engine.throttle);
                }
            }
        }
        if (def.isBow()) {
            float upt;
            int count;
            boolean using;
            if (p != null && p.func_71039_bw() && WeaponRule.isBow(p.func_71011_bu())) {
                using = true;
                count = p.func_71052_bv();
                upt = pt;
                hand.previewUse = 0.0f;
            } else {
                using = blocking;
                hand.previewUse = using ? hand.previewUse + dt * 20.0f : 0.0f;
                count = 72000 - (int)Math.floor(hand.previewUse);
                upt = hand.previewUse - (float)Math.floor(hand.previewUse);
            }
            hand.bow.update(using, count, upt, dt);
            hand.bow.stepPluck(dt);
            blocking = false;
        }
        ViewModels.hold(def, s, dual, this.pos, this.tip, this.edge);
        Rig.basis(this.tip, this.edge, this.by, this.bx, this.bz);
        Mat4.fromBasis(this.bx, this.by, this.bz, this.q);
        hand.anim.setHold(this.pos, this.q);
        hand.anim.update(dt, blocking, this.module.blockHit.get(), hand.pose);
        hand.partsDue = true;
        hand.guarding = blocking;
    }

    private void swing(EntityPlayerSP p, boolean dual, long now) {
        boolean crit = p.field_70143_R > 0.0f && !p.field_70122_E && !p.func_70617_f_() && !p.func_70090_H() && !p.func_70644_a(Potion.field_76440_q) && p.field_70154_o == null;
        this.swingHands(crit, ViewModels.armSwingTicks(p), dual, now);
    }

    private void swingHands(boolean crit, int ticks, boolean dual, long now) {
        boolean rightHand;
        boolean leftHand;
        if (!dual) {
            this.startSwing(this.right, ticks, crit);
            return;
        }
        WeaponOptions.DualSwings ds = this.module.dualSwings.get();
        if (crit || ds == WeaponOptions.DualSwings.BOTH) {
            leftHand = true;
            rightHand = true;
        } else if (ds == WeaponOptions.DualSwings.RIGHT_ONLY) {
            rightHand = true;
            leftHand = false;
        } else if (this.right.settings.swingPattern != null && this.right.settings.swingPattern.get() == WeaponOptions.SwingPattern.DIRECTIONAL && this.swipe()) {
            leftHand = this.swipe[0] > 0.0f;
            rightHand = !leftHand;
        } else {
            leftHand = this.nextLeft;
            rightHand = !this.nextLeft;
            boolean bl = this.nextLeft = !this.nextLeft;
        }
        if (rightHand) {
            this.startSwing(this.right, ticks, crit);
        }
        if (leftHand) {
            if (this.leftDef != null && this.leftDef.isVanilla()) {
                this.vanillaLeftStart = now;
                this.vanillaLeftSwing = 0.0f;
            } else {
                this.startSwing(this.left, ticks, crit);
            }
        }
        this.cancelInspects();
    }

    private boolean swipe() {
        if (!this.module.swipeFromHit(this.swipe)) {
            this.module.measurer().screenSwipe(GameClock.nanos(), this.swipe);
        }
        return Math.sqrt(this.swipe[0] * this.swipe[0] + this.swipe[1] * this.swipe[1]) >= 0.35;
    }

    private void startSwing(Hand hand, int ticks, boolean crit) {
        if (hand.def == null) {
            return;
        }
        this.cancelInspects();
        hand.motion.attacked();
        if (hand.def.engine) {
            hand.engine.start();
            hand.engine.rev();
        }
        String set = hand.def.animations;
        boolean quick = hand.anim.swinging();
        Clip clip = null;
        if (crit) {
            clip = this.module.clips.find("crit", hand.def.id, set);
        }
        if (clip == null) {
            List<Clip> variants;
            List<Clip> list = variants = quick ? this.module.clips.swings(set + "_quick") : null;
            if (variants == null || variants.isEmpty()) {
                variants = this.module.clips.swings(hand.def.id);
            }
            if (variants.isEmpty()) {
                variants = this.module.clips.swings(set);
            }
            if (!variants.isEmpty()) {
                clip = this.pick(hand, variants);
            }
        }
        if (clip == null) {
            return;
        }
        float seconds = (float)ticks * 0.05f;
        hand.anim.startSwing(clip, seconds, hand.pose);
        hand.lastSwing = clip;
        hand.newSwing = true;
        hand.heatKick = 1.0f;
    }

    private Clip pick(Hand hand, List<Clip> variants) {
        WeaponOptions.SwingPattern pattern = hand.settings.swingPattern != null ? hand.settings.swingPattern.get() : WeaponOptions.SwingPattern.ALTERNATE;
        int n = variants.size();
        if (pattern == WeaponOptions.SwingPattern.DIRECTIONAL && this.swipe()) {
            float sx = hand.left ? -this.swipe[0] : this.swipe[0];
            float sy = this.swipe[1];
            float len = (float)Math.sqrt(sx * sx + sy * sy);
            Clip best = null;
            float bestDot = -2.0f;
            for (Clip c : variants) {
                float d;
                if (c.dirX == 0.0f && c.dirY == 0.0f || !((d = (c.dirX * sx + c.dirY * sy) / len) > bestDot)) continue;
                bestDot = d;
                best = c;
            }
            if (best != null) {
                return best;
            }
        }
        if (pattern == WeaponOptions.SwingPattern.RANDOM && n > 1) {
            Clip c;
            while ((c = variants.get(this.random.nextInt(n))) == hand.lastSwing) {
            }
            return c;
        }
        return variants.get(hand.swingCount++ % n);
    }

    static int armSwingTicks(EntityPlayerSP p) {
        if (p.func_70644_a(Potion.field_76422_e)) {
            return 6 - (1 + p.func_70660_b(Potion.field_76422_e).func_76458_c());
        }
        if (p.func_70644_a(Potion.field_76419_f)) {
            return 6 + (1 + p.func_70660_b(Potion.field_76419_f).func_76458_c()) * 2;
        }
        return 6;
    }

    void forceDraw() {
        this.showing = false;
    }

    void reset() {
        this.showing = false;
        this.lastWeapon = null;
        this.lastLeft = null;
        this.right.anim.reset();
        this.right.motion.reset();
        this.left.anim.reset();
        this.left.motion.reset();
    }

    Hand dualLeft() {
        return this.leftDef != null && !this.leftDef.isVanilla() && this.left.def == this.leftDef ? this.left : null;
    }

    private void compose(Body b, Hand hand, WeaponAssets a, WeaponSettings s, boolean mirrored, boolean dual, Pose emptyPose) {
        float share;
        float tremble;
        WeaponDef def = hand.def != null ? hand.def : a.def;
        boolean slim = b.slim;
        boolean hideArms = this.module.hideArms.get();
        float vmScale = ViewModels.placementScale(s);
        Pose pose = hand.pose;
        Motion m = hand.motion;
        ViewModels.hold(def, s, dual, this.pos, this.tip, this.edge);
        if (dual) {
            this.pos[0] = this.pos[0] + 0.05f;
            this.pos[1] = this.pos[1] - 0.04f;
        }
        if (def.isBow()) {
            ViewModels.aimBow(def, ViewModels.holdFor(def, dual), hand.bow.aim(), this.pos, this.tip, this.edge);
        }
        Rig.basis(this.tip, this.edge, this.by, this.bx, this.bz);
        this.basis.frame(this.bx, this.by, this.bz, 0.0f, 0.0f, 0.0f);
        float fx = this.pos[0] + m.offset[0] + pose.rPos[0];
        float fy = this.pos[1] + m.offset[1] + pose.rPos[1];
        float fz = this.pos[2] + m.offset[2] + pose.rPos[2];
        if (def.engine) {
            fx += hand.engine.shake[0];
            fy += hand.engine.shake[1];
            fz += hand.engine.shake[2];
        }
        float f = tremble = def.isBow() ? hand.bow.tremble() : 0.0f;
        if (tremble > 0.0f) {
            double t = (double)(this.nanos() % 3600000000000L) / 1.0E9;
            float a0 = 0.0035f * tremble;
            fx += a0 * (float)(Math.sin(t * 25.1) + 0.5 * Math.sin(t * 41.7 + 1.3));
            fy += a0 * (float)(Math.sin(t * 29.3 + 0.7) + 0.5 * Math.sin(t * 37.9 + 2.1));
        }
        this.fistRot.identity();
        this.fistRot.rotate(pose.rRot);
        Mat4.euler(m.pitch, m.yaw, m.roll, this.q);
        this.fistRot.rotate(this.q);
        this.fistRot.mul(this.basis);
        this.fist.identity();
        this.fist.translate(fx, fy, fz);
        this.fist.mul(this.fistRot);
        if (pose.weaponInView) {
            this.weapon.identity();
            this.weapon.translate(fx + pose.wPos[0], fy + pose.wPos[1], fz + pose.wPos[2]);
            this.weapon.rotate(pose.wRot);
            this.weapon.mul(this.fistRot);
        } else {
            this.weapon.set(this.fist);
            this.weapon.translate(pose.wPos[0], pose.wPos[1], pose.wPos[2]);
            this.weapon.rotate(pose.wRot);
        }
        WeaponDef.Hold hold = ViewModels.holdFor(def, dual);
        float scale = hold.scale * ViewModels.sizeFirst(s) * vmScale;
        Rig.gripToFist(def.right, scale, this.weapon);
        if (hand.partsDue) {
            hand.partsDue = false;
            this.dangle(hand, def, b.pitch);
            if (def.eye != null) {
                this.eye(hand, def, mirrored);
            }
        }
        if (hand.smoke > 0.0f) {
            this.exhaust(hand, def, scale, mirrored);
        }
        ViewModels.retract(hand, def, pose);
        hand.hitFlash = Math.max(0.0f, hand.hitFlash - hand.lastDt * 3.0f);
        hand.zap = Math.max(0.0f, hand.zap - hand.lastDt * 3.5f);
        ViewModels.heat(hand, def, pose);
        boolean pixel = hand.styleShown(def, this.module.pixelFor(b.held, def), this.module.switchAnimation.get());
        this.fp.mosaic = Math.max(this.fp.mosaic, hand.mosaic());
        this.effects(hand, def, s, pose, scale, mirrored, pixel, a.arcs(pixel), this.compareFx ? a.arcs(!pixel) : null);
        FirstPersonRenderer.Item w = this.fp.addWeapon(a, mirrored, mirrored);
        if (w != null) {
            w.matrix.set(this.weapon);
            if (mirrored) {
                w.matrix.mirrorOuterX();
            }
            w.look.set(s);
            w.look.finish = this.module.ruleFinish(b.held, def);
            w.look.pixel = pixel;
            w.look.poses = pose.parts.isEmpty() ? null : pose.parts;
            w.look.eye = def.eye != null ? hand.eye.pixel : null;
            WeaponRenderer.growForPoses(def, a.mesh(0), w.look.poses, w.bounds);
            if (pixel) {
                WeaponRenderer.growForPoses(def, a.pixelTwin().pixelMesh(0), w.look.poses, w.bounds);
                this.fp.pixelDrawn = true;
            }
            w.look.enchant = this.module.enchantMode(b.held);
            w.look.glint = pose.glint;
            w.look.chainPhase = hand.engine.phase;
            w.look.flare = Math.max(Math.max(0.0f, pose.flare), def.flareOnHit ? hand.hitFlash : 0.0f) * (ViewModels.calm() ? 0.35f : 1.0f);
            lastFlareForTest = w.look.flare;
            w.look.reveal = pose.reveal >= 0.0f && def.runes != null ? def.runes[0] + (def.runes[1] - def.runes[0]) * pose.reveal : 10000.0f;
            float f2 = w.look.heat = def.heatIdle > 0.0f ? hand.heat : -1.0f;
            if (def.isBow()) {
                float extra = Math.max(0.0f, pose.bend);
                w.look.bowPull = hand.bow.pull() + extra + hand.bow.pluckShake();
                w.look.bowBend = hand.bow.bend() + extra;
                w.look.bowNocked = hand.bow.nocked();
                w.bounds[0] = Math.min(w.bounds[0], def.bow.nock[0] - def.bow.draw * Math.max(0.0f, w.look.bowPull) - 0.02f);
                WeaponRenderer.growForFan(def, a.mesh(0), w.bounds);
                if (pixel) {
                    WeaponRenderer.growForFan(def, a.pixelTwin().pixelMesh(0), w.bounds);
                }
            } else {
                w.look.bend = pose.bend;
            }
        }
        this.motionBlur(hand, a, w, mirrored);
        if (hideArms) {
            return;
        }
        float[] fistPos = new float[]{this.fist.tx(), this.fist.ty(), this.fist.tz()};
        this.fist.direction(0.0f, 1.0f, 0.0f, this.h);
        float[] shoulder = testShoulder != null ? testShoulder : (hold.shoulder != null ? hold.shoulder : SHOULDER_R);
        this.arm(b, true, fistPos, this.h, shoulder, vmScale, mirrored, mirrored);
        if (def.twoHanded && def.left != null && !dual) {
            float free;
            if (def.isBow()) {
                ViewModels.bowHand(def, hand.bow, pose.reveal, hand.bow.pull() + Math.max(0.0f, pose.bend), this.v);
                this.weapon.transform(this.v[0], this.v[1], this.v[2], this.v);
            } else {
                this.weapon.transform(def.left.x, def.left.y, def.left.z, this.v);
            }
            float[] lp = new float[]{this.v[0] + pose.lPos[0], this.v[1] + pose.lPos[1], this.v[2] + pose.lPos[2]};
            this.weapon.direction(def.left.ax, def.left.ay, def.left.az, this.h);
            this.reachPart(def, pose, lp, this.h);
            float f3 = free = pose.lFree <= 0.0f ? 0.0f : Math.min(1.0f, pose.lFree);
            if (free > 0.0f) {
                float k = free * free * (3.0f - 2.0f * free);
                lp[0] = lp[0] + (EMPTY_FIST[0] - lp[0]) * k;
                lp[1] = lp[1] + (EMPTY_FIST[1] - 0.6f - lp[1]) * k;
                lp[2] = lp[2] + (EMPTY_FIST[2] - lp[2]) * k;
                for (int i = 0; i < 3; ++i) {
                    int n = i;
                    this.h[n] = this.h[n] + (EMPTY_HANDLE[i] - this.h[i]) * k;
                }
                Mat4.normalize(this.h);
            }
            if (free < 0.98f) {
                float k;
                float onPart;
                float[] ls = hold.leftShoulder != null ? hold.leftShoulder : SHOULDER_L;
                boolean exact = false;
                float f4 = onPart = pose.lAtPart == null ? 0.0f : Math.min(1.0f, pose.lAt);
                if (def.left.reach != null && onPart < 1.0f) {
                    this.weapon.direction(def.left.reach[0], def.left.reach[1], def.left.reach[2], this.q);
                    Mat4.normalize(this.q);
                    k = onPart * onPart * (3.0f - 2.0f * onPart);
                    float[] r = new float[]{lp[0] + this.q[0] * 2.0f, lp[1] + this.q[1] * 2.0f, lp[2] + this.q[2] * 2.0f};
                    ls = new float[]{r[0] + (ls[0] - r[0]) * k, r[1] + (ls[1] - r[1]) * k, r[2] + (ls[2] - r[2]) * k};
                    boolean bl = exact = k < 0.5f;
                }
                if (free > 0.0f && ls != SHOULDER_L) {
                    k = free * free * (3.0f - 2.0f * free);
                    ls = new float[]{ls[0] + (SHOULDER_L[0] - ls[0]) * k, ls[1] + (SHOULDER_L[1] - ls[1]) * k, ls[2] + (SHOULDER_L[2] - ls[2]) * k};
                    exact &= k < 0.5f;
                }
                this.arm(b, false, lp, this.h, ls, vmScale, mirrored, mirrored, exact);
            }
        } else if (emptyPose != null && (share = this.emptyHandShare(emptyPose, m)) > 0.01f) {
            float k = 1.0f - share;
            float[] ep = new float[]{EMPTY_FIST[0] + emptyPose.lPos[0], EMPTY_FIST[1] + emptyPose.lPos[1] - 0.45f * k * k, EMPTY_FIST[2] + emptyPose.lPos[2]};
            if (m.sprintHand > 0.0f) {
                ep[1] = ep[1] + (float)Math.sin((double)b.walked * Math.PI) * 0.03f * m.sprintHand;
            }
            float[] eh = (float[])EMPTY_HANDLE.clone();
            Mat4 r = new Mat4().rotate(emptyPose.lRot);
            r.direction(eh[0], eh[1], eh[2], eh);
            this.slideAlong(def, emptyPose, ep, eh);
            this.arm(b, false, ep, eh, SHOULDER_L, 1.0f, mirrored, !mirrored);
        }
    }

    private void motionBlur(Hand hand, WeaponAssets a, FirstPersonRenderer.Item w, boolean mirrored) {
        hand.ghosts = 0;
        if (w == null || WeaponsModule.maskPass || !this.module.motionBlur.get() || !hand.anim.inspecting()) {
            hand.pastCount = 0;
            hand.blur = 0.0f;
            return;
        }
        long now = this.nanos();
        if (hand.pastCount > 0) {
            float k;
            if (now > hand.pastAt) {
                float seconds = Math.max(0.001f, (float)(now - hand.pastAt) / 1.0E9f);
                float speed = this.turnBetween(hand.past[0], w.matrix) / seconds;
                hand.blur = Math.min(1.0f, (speed - 300.0f) / 700.0f);
            }
            if ((k = hand.blur) > 0.0f) {
                for (int i = 0; i < hand.pastCount; ++i) {
                    ((Hand)hand).ghostAlpha[i] = 0.24f * k * (1.0f - (float)i / 3.0f);
                }
                hand.ghosts = hand.pastCount;
                hand.ghostAssets = a;
                hand.ghostMirrored = mirrored;
                hand.ghostLook.copy(w.look);
            }
        }
        if (now - hand.pastAt >= 15000000L) {
            Mat4 oldest = hand.past[2];
            ((Hand)hand).past[2] = hand.past[1];
            ((Hand)hand).past[1] = hand.past[0];
            ((Hand)hand).past[0] = oldest;
            oldest.set(w.matrix);
            hand.pastCount = Math.min(3, hand.pastCount + 1);
            hand.pastAt = now;
        }
    }

    private float turnBetween(Mat4 a, Mat4 b) {
        float[] u = new float[3];
        float[] v2 = new float[3];
        float most = 0.0f;
        for (int axis = 0; axis < 2; ++axis) {
            a.direction(axis == 0 ? 1.0f : 0.0f, axis == 1 ? 1.0f : 0.0f, 0.0f, u);
            b.direction(axis == 0 ? 1.0f : 0.0f, axis == 1 ? 1.0f : 0.0f, 0.0f, v2);
            Mat4.normalize(u);
            Mat4.normalize(v2);
            float d = Math.max(-1.0f, Math.min(1.0f, u[0] * v2[0] + u[1] * v2[1] + u[2] * v2[2]));
            most = Math.max(most, (float)Math.toDegrees(Math.acos(d)));
        }
        return most;
    }

    private void addGhosts() {
        for (Hand hand : new Hand[]{this.right, this.left}) {
            for (int i = 0; i < hand.ghosts; ++i) {
                FirstPersonRenderer.Item g = this.fp.addWeapon(hand.ghostAssets, hand.ghostMirrored, hand.ghostMirrored);
                if (g == null) {
                    return;
                }
                g.ghost = true;
                g.matrix.set(hand.past[i]);
                g.look.copy(hand.ghostLook);
                g.look.alpha = hand.ghostAlpha[i];
            }
            hand.ghosts = 0;
        }
    }

    private void slideAlong(WeaponDef def, Pose pose, float[] ep, float[] eh) {
        float hold = pose.lAlongHold;
        if (hold <= 0.0f || pose.lAlongFrom == null) {
            return;
        }
        float[] f = pose.lAlongFrom;
        float[] t = pose.lAlongTo;
        float a = pose.lAlong;
        float[] on = new float[4];
        float x = f[0] + (t[0] - f[0]) * a;
        float y = f[1] + (t[1] - f[1]) * a;
        float d = Math.max(0.0f, y - def.bendFrom);
        this.weapon.transform(x += pose.bend * d * d, y, f[2] + (t[2] - f[2]) * a, on);
        float[] n = new float[3];
        this.weapon.direction(0.0f, 0.0f, 1.0f, n);
        Mat4.normalize(n);
        if (n[0] * on[0] + n[1] * on[1] + n[2] * on[2] > 0.0f) {
            n[0] = -n[0];
            n[1] = -n[1];
            n[2] = -n[2];
        }
        float[] along = new float[3];
        this.weapon.direction(0.0f, 1.0f, 0.0f, along);
        Mat4.normalize(along);
        float k = Math.min(1.0f, hold);
        k = k * k * (3.0f - 2.0f * k);
        for (int i = 0; i < 3; ++i) {
            int n2 = i;
            ep[n2] = ep[n2] + (on[i] + n[i] * 0.04f - ep[i]) * k;
            int n3 = i;
            eh[n3] = eh[n3] + (along[i] - eh[i]) * k;
        }
        Mat4.normalize(eh);
    }

    private void motes(Hand hand, WeaponDef def, int accent, float scale, boolean mirrored, float flare) {
        float[] mo = def.motes;
        float hot = def.heatIdle > 0.0f ? hand.heat / def.heatIdle : 1.0f + 2.0f * Math.max(0.0f, Math.min(1.0f, flare));
        Hand hand2 = hand;
        hand2.moteClock = hand2.moteClock + hand.lastDt * mo[6] * hot * hot;
        for (int n = 0; hand.moteClock >= 1.0f && n < 4; ++n) {
            Hand hand3 = hand;
            hand3.moteClock = hand3.moteClock - 1.0f;
            this.fp.fx.mote(this.motePoint(mo, this.random.nextFloat(), mirrored), scale, accent, mo[7], def.moteKind);
        }
        hand.moteClock = Math.min(hand.moteClock, 1.0f);
    }

    private float[] motePoint(float[] mo, float k, boolean mirrored) {
        if (mo.length < 11) {
            return this.point(mo[0] + (mo[3] - mo[0]) * k, mo[1] + (mo[4] - mo[1]) * k, mo[2] + (mo[5] - mo[2]) * k, mirrored);
        }
        float a = (1.0f - k) * (1.0f - k);
        float b = 2.0f * (1.0f - k) * k;
        float c = k * k;
        float[] p = new float[3];
        for (int i = 0; i < 3; ++i) {
            float control = 2.0f * mo[8 + i] - (mo[i] + mo[3 + i]) * 0.5f;
            p[i] = a * mo[i] + b * control + c * mo[3 + i];
        }
        return this.point(p[0], p[1], p[2], mirrored);
    }

    private void emberBurst(WeaponDef def, int accent, float scale, boolean mirrored) {
        if (def.motes == null) {
            return;
        }
        float[] push = null;
        if (def.moteBurst != null) {
            float[] mo = def.motes;
            float[] b = def.moteBurst;
            float[] a0 = this.point(mo[0], mo[1], mo[2], mirrored);
            float[] a1 = this.point(mo[0] + b[0], mo[1] + b[1], mo[2] + b[2], mirrored);
            push = new float[]{a1[0] - a0[0], a1[1] - a0[1], a1[2] - a0[2]};
        }
        int n = ViewModels.calm() ? 8 : 26;
        for (int i = 0; i < n; ++i) {
            float[] at = this.motePoint(def.motes, this.random.nextFloat(), mirrored);
            float rise = def.motes[7] * (1.5f + this.random.nextFloat());
            if (push == null) {
                this.fp.fx.mote(at, scale, accent, rise, "ember");
                continue;
            }
            this.fp.fx.mote(at, scale, accent, rise, "ember", push);
        }
    }

    private static void heat(Hand hand, WeaponDef def, Pose pose) {
        if (def.heatIdle <= 0.0f) {
            hand.heat = 0.0f;
            return;
        }
        float dt = hand.lastDt;
        Hand hand2 = hand;
        hand2.heatFlush = hand2.heatFlush + (hand.heatKick - hand.heatFlush) * (1.0f - (float)Math.exp(-dt * 30.0f));
        hand2 = hand;
        hand2.heatKick = hand2.heatKick * (float)Math.exp(-dt * 2.2f);
        float idle = def.heatIdle;
        float f = pose.flare;
        float h = f >= 0.0f ? idle + (1.0f - idle) * Math.min(1.0f, f) : idle * Math.max(0.0f, 1.0f + f);
        float target = Math.max(0.0f, Math.min(1.0f, h + def.heatSwing * hand.heatFlush));
        hand.heat = ViewModels.calm() ? hand.heat + (target - hand.heat) * (1.0f - (float)Math.exp(-dt * 5.0f)) : target;
    }

    private static void retract(Hand hand, WeaponDef def, Pose pose) {
        float leave = hand.anim.leaveProgress();
        if (def.extend == null || leave < 0.0f) {
            return;
        }
        float k = Math.max(0.001f, 1.0f - leave * 1.8f);
        float[] e = pose.parts.get(def.extend);
        if (e == null) {
            pose.parts.put(def.extend, new float[]{0.0f, 0.0f, k, 1.0f});
        } else {
            e[2] = Math.min(e[2], k);
        }
    }

    private void effects(Hand hand, WeaponDef def, WeaponSettings s, Pose pose, float scale, boolean mirrored, boolean pixel, float[] arcs, float[] otherArcs) {
        float[] e;
        if (WeaponsModule.maskPass) {
            return;
        }
        boolean softPixel = this.module.glowStyle.get() == WeaponOptions.GlowStyle.SOFT || this.module.drawnAsHd(def);
        boolean soft = !pixel || softPixel;
        int glowSide = !this.compareFx || softPixel ? 0 : 1;
        int accent = s.accent != null ? s.accent.getColor(0.5f) : def.accentColor;
        float out = 1.0f;
        if (def.glowPart != null && (e = pose.parts.get(def.glowPart)) != null) {
            out = e[2];
        }
        if (def.glow != null) {
            float[] g = def.glow;
            float[] a = this.point(g[0], g[1], g[2], mirrored);
            if (out > 0.02f) {
                float[] b = this.point(g[0] + (g[3] - g[0]) * out, g[1] + (g[4] - g[1]) * out, g[2] + (g[5] - g[2]) * out, mirrored);
                float flare = Math.max(Math.max(0.0f, pose.flare), def.flareOnHit ? hand.hitFlash : 0.0f);
                float strength = (s.glow != null ? s.glow.getFloat() : 1.0f) * (1.0f + 1.4f * Math.min(1.0f, flare));
                if (def.core != null && def.heatIdle > 0.0f) {
                    strength *= Math.min(1.0f, hand.heat / def.heatIdle * 4.0f);
                }
                if (soft || this.compareFx) {
                    this.fp.fx.side = glowSide;
                    this.fp.fx.beam(a, b, g[6] * scale, accent, 0.42f * strength);
                    this.fp.fx.beam(a, b, g[6] * scale * 0.38f, ViewModels.mix(accent, 0xFFFFFF, 0.45f), 0.38f * strength);
                    this.fp.fx.side = 0;
                }
            }
            if (hand.ignite) {
                hand.ignite = false;
                float[] tip = this.point(g[3], g[4], g[5], mirrored);
                float[] dir = new float[]{tip[0] - a[0], tip[1] - a[1], tip[2] - a[2]};
                Mat4.normalize(dir);
                this.fp.fx.sparks(a, dir, ViewModels.calm() ? 5 : 16, scale, ViewModels.mix(accent, 0xFFFFFF, ViewModels.calm() ? 0.2f : 0.6f));
            }
        }
        if (def.bow != null && def.bow.stringGlow && (soft || this.compareFx)) {
            this.fp.fx.side = glowSide;
            this.stringGlow(hand, def, pose, accent, scale, mirrored, s);
            this.fp.fx.side = 0;
        }
        if (def.motes != null && out > 0.5f) {
            this.motes(hand, def, accent, scale, mirrored, Math.max(pose.flare, def.flareOnHit ? hand.hitFlash : 0.0f));
        }
        if (hand.emberBurst) {
            hand.emberBurst = false;
            this.emberBurst(def, accent, scale, mirrored);
        }
        if (hand.dust) {
            hand.dust = false;
            if (def.dust != null) {
                this.fp.fx.dust(this.point(def.dust[0], def.dust[1], def.dust[2], mirrored), scale, ViewModels.calm());
            }
        }
        if (hand.leaves > 0) {
            int n = hand.leaves;
            hand.leaves = 0;
            float[] t = def.trailSpan;
            if (t != null) {
                this.fp.fx.leaves(this.point(t[0], t[1], t[2], mirrored), this.point(t[3], t[4], t[5], mirrored), ViewModels.calm() ? Math.max(1, n / 2) : n, scale);
            }
        }
        if (arcs != null) {
            this.arcs(hand, def, s, pose, accent, scale, mirrored, arcs, pixel, otherArcs);
        }
        if (def.shimmer != null && hand.heat > 0.05f && (s.heatShimmer == null || s.heatShimmer.get()) && !pixel) {
            float[] g = def.shimmer;
            this.fp.fx.shimmer(this.point(g[0], g[1], g[2], mirrored), this.point(g[3], g[4], g[5], mirrored), g[6] * scale, hand.heat);
        }
        this.trail(hand, def, s, accent, out, scale, mirrored);
    }

    private void arcs(Hand hand, WeaponDef def, WeaponSettings s, Pose pose, int accent, float scale, boolean mirrored, float[] g, boolean pixel, float[] other) {
        boolean both;
        float glow;
        float big;
        Hand hand2;
        float dt = hand.lastDt;
        if (hand.arcLeft > 0.0f) {
            hand2 = hand;
            hand2.arcLeft = hand2.arcLeft - dt;
        } else {
            hand2 = hand;
            hand2.arcWait = hand2.arcWait - dt * (hand.anim.swinging() ? 7.0f : 1.0f);
            if (hand.arcWait <= 0.0f) {
                hand.arcLeft = 0.05f + 0.1f * this.random.nextFloat();
                hand.arcWait = (0.35f + 1.3f * this.random.nextFloat()) / Math.max(0.1f, g[7]);
            }
        }
        boolean calm = ViewModels.calm();
        float f = testArcs ? 1.0f : (big = Math.max(Math.min(1.0f, pose.flare), Math.max(hand.zap, hand.hitFlash)) * (calm ? 0.5f : 1.0f));
        if (dt > 0.0f) {
            hand.arcFlicker = this.random.nextFloat();
            hand.arcJitter = this.random.nextFloat();
        }
        float flicker = calm ? 0.6f : 0.55f + 0.45f * hand.arcFlicker;
        float strength = Math.max(hand.arcLeft > 0.0f ? flicker : 0.0f, big * (calm ? 0.9f : 0.8f + 0.2f * hand.arcJitter));
        float f2 = glow = s.glow != null ? s.glow.getFloat() : 1.0f;
        if (strength * glow <= 0.01f) {
            hand.arcSparks = false;
            return;
        }
        Hand hand3 = hand;
        hand3.arcClock = hand3.arcClock + dt;
        float f3 = hand.arcClock;
        float f4 = calm ? 0.12f : 0.04f;
        if (f3 >= f4) {
            hand.arcClock = 0.0f;
            hand.arcSeed = this.random.nextInt();
        }
        boolean bl = both = other != null && other != g;
        float[][] at = this.arcAt(hand, def, pose, accent, scale, mirrored, g, big, strength * glow, calm, both ? (pixel ? 2 : 1) : 0);
        if (both) {
            this.arcAt(hand, def, pose, accent, scale, mirrored, other, big, strength * glow, calm, pixel ? 1 : 2);
        }
        if (hand.arcSparks) {
            hand.arcSparks = false;
            float[] va = at[0];
            float[] vb = at[1];
            float[] vbow = at[2];
            float[] dir = new float[]{vbow[0] - (va[0] + vb[0]) * 0.5f, vbow[1] - (va[1] + vb[1]) * 0.5f, vbow[2] - (va[2] + vb[2]) * 0.5f};
            Mat4.normalize(dir);
            this.fp.fx.sparks(vbow, dir, calm ? 4 : 12, scale, ViewModels.mix(accent, 0xFFFFFF, calm ? 0.25f : 0.65f));
        }
    }

    private float[][] arcAt(Hand hand, WeaponDef def, Pose pose, int accent, float scale, boolean mirrored, float[] g, float big, float strength, boolean calm, int side) {
        float[] a = new float[]{g[0], g[1], g[2]};
        float[] b = new float[]{g[3], g[4], g[5]};
        float span = (float)Math.sqrt((g[3] - g[0]) * (g[3] - g[0]) + (g[4] - g[1]) * (g[4] - g[1]) + (g[5] - g[2]) * (g[5] - g[2]));
        float[] bow = new float[]{(g[0] + g[3]) * 0.5f, (g[1] + g[4]) * 0.5f + span * (0.3f + 0.7f * big), (g[2] + g[5]) * 0.5f};
        WeaponRenderer.posedPoint(def, pose.parts, def.arcPart, a);
        WeaponRenderer.posedPoint(def, pose.parts, def.arcPart, b);
        WeaponRenderer.posedPoint(def, pose.parts, def.arcPart, bow);
        float[] va = this.point(a[0], a[1], a[2], mirrored);
        float[] vb = this.point(b[0], b[1], b[2], mirrored);
        float[] vbow = this.point(bow[0], bow[1], bow[2], mirrored);
        float width = g[6] * scale * (1.0f + 0.5f * big);
        this.fp.fx.side = side;
        this.fp.fx.arc(va, vb, vbow, width, accent, strength, hand.arcSeed, 0.26f + 0.14f * big);
        if (big > 0.35f && !calm) {
            this.fp.fx.arc(va, vb, vbow, width * 0.6f, accent, strength * 0.8f, hand.arcSeed * 31 + 7, 0.4f);
        }
        this.fp.fx.side = 0;
        return new float[][]{va, vb, vbow};
    }

    private static boolean calm() {
        return FuriahsVisuals.instance != null && FuriahsVisuals.instance.isReduceFlashing();
    }

    private void trail(Hand hand, WeaponDef def, WeaponSettings s, int accent, float out, float scale, boolean mirrored) {
        float life;
        float strength;
        float[] at;
        float f22;
        float k;
        float[] span;
        int index;
        WeaponOptions.Trail mode = s.trail != null ? s.trail.get() : WeaponOptions.Trail.OFF;
        boolean on = mode == WeaponOptions.Trail.SUBTLE || mode == WeaponOptions.Trail.STRONG || mode == WeaponOptions.Trail.DEFAULT && !"none".equals(def.trail);
        int n = index = hand.left ? 1 : 0;
        if (!on || !hand.anim.swinging() || out < 0.5f) {
            return;
        }
        if (hand.newSwing) {
            hand.newSwing = false;
            this.fp.fx.cutTrail(index);
        }
        if ((span = def.trailSpan) == null) {
            float[] bb = def.bounds;
            span = new float[]{0.0f, bb[1] + (bb[4] - bb[1]) * 0.6f, 0.0f, 0.0f, bb[4], 0.0f};
        }
        float[] base = this.point(span[0], span[1], span[2], mirrored);
        float[] tip = this.point(span[3], span[4], span[5], mirrored);
        int color = s.trailColor != null ? s.trailColor.getColor(0.5f) : accent;
        boolean embers = "embers".equals(def.trail);
        if (embers) {
            k = mode == WeaponOptions.Trail.SUBTLE ? 0.5f : (mode == WeaponOptions.Trail.STRONG ? 1.6f : 1.0f);
            Hand hand2 = hand;
            hand2.glintClock = hand2.glintClock + hand.lastDt * 40.0f * k;
            for (int n2 = 0; hand.glintClock >= 1.0f && n2 < 4; ++n2) {
                Hand hand3 = hand;
                hand3.glintClock = hand3.glintClock - 1.0f;
                f22 = this.random.nextFloat();
                at = new float[]{base[0] + (tip[0] - base[0]) * f22, base[1] + (tip[1] - base[1]) * f22, base[2] + (tip[2] - base[2]) * f22};
                this.fp.fx.mote(at, scale, color, 0.06f, "ember");
            }
            hand.glintClock = Math.min(hand.glintClock, 1.0f);
        }
        if ("ice".equals(def.trail)) {
            k = mode == WeaponOptions.Trail.SUBTLE ? 0.5f : (mode == WeaponOptions.Trail.STRONG ? 1.6f : 1.0f);
            Hand n2 = hand;
            n2.glintClock = n2.glintClock + hand.lastDt * 70.0f * k;
            for (int n3 = 0; hand.glintClock >= 1.0f && n3 < 6; ++n3) {
                Hand f22 = hand;
                f22.glintClock = f22.glintClock - 1.0f;
                f22 = this.random.nextFloat();
                at = new float[]{base[0] + (tip[0] - base[0]) * f22, base[1] + (tip[1] - base[1]) * f22, base[2] + (tip[2] - base[2]) * f22};
                this.fp.fx.mote(at, scale, color, 0.0f, "glint");
            }
            hand.glintClock = Math.min(hand.glintClock, 1.0f);
            return;
        }
        if (mode == WeaponOptions.Trail.SUBTLE) {
            strength = 0.4f;
            life = 0.12f;
        } else if (mode == WeaponOptions.Trail.STRONG) {
            strength = 1.0f;
            life = 0.16f;
        } else if ("light".equals(def.trail)) {
            strength = 0.85f;
            life = 0.1f;
        } else if ("glow".equals(def.trail)) {
            strength = 0.5f;
            life = 0.17f;
        } else if (embers) {
            strength = 0.55f;
            life = 0.08f;
        } else {
            strength = 0.6f;
            life = 0.13f;
        }
        this.fp.fx.trail(index, tip, base, color, strength, life);
    }

    private void stringGlow(Hand hand, WeaponDef def, Pose pose, int accent, float scale, boolean mirrored, WeaponSettings s) {
        WeaponDef.Bow b = def.bow;
        float extra = Math.max(0.0f, pose.bend);
        float pull = hand.bow.pull() + extra;
        float k = b.bend * (hand.bow.bend() + extra);
        float[] nock = this.point(b.nock[0] - b.draw * Math.max(0.0f, pull), b.nock[1], hand.bow.nocked() ? b.nock[2] : 0.0f, mirrored);
        float strength = (s.glow != null ? s.glow.getFloat() : 1.0f) * b.glow(pull, pose.flare);
        for (int i = 0; i < 2; ++i) {
            float ty = b.tips[i * 3 + 1];
            float sg = ty < 0.0f ? -1.0f : 1.0f;
            float d = Math.max(0.0f, Math.abs(ty) - b.from);
            float[] tip = this.point(b.tips[i * 3] - k * d * d, ty - sg * 0.6667f * k * k * d * d * d, b.tips[i * 3 + 2], mirrored);
            this.fp.fx.beam(tip, nock, 0.012f * scale, accent, 0.3f * strength);
        }
    }

    private float[] point(float x, float y, float z, boolean mirrored) {
        float[] p = new float[4];
        this.weapon.transform(x, y, z, p);
        if (mirrored) {
            p[0] = -p[0];
        }
        return p;
    }

    private static int mix(int a, int b, float k) {
        int r = Math.round((float)(a >> 16 & 0xFF) * (1.0f - k) + (float)(b >> 16 & 0xFF) * k);
        int g = Math.round((float)(a >> 8 & 0xFF) * (1.0f - k) + (float)(b >> 8 & 0xFF) * k);
        int bl = Math.round((float)(a & 0xFF) * (1.0f - k) + (float)(b & 0xFF) * k);
        return r << 16 | g << 8 | bl;
    }

    private void exhaust(Hand hand, WeaponDef def, float scale, boolean mirrored) {
        if (WeaponsModule.maskPass) {
            return;
        }
        float amount = hand.smoke;
        hand.smoke = 0.0f;
        float[] e = def.exhaust;
        if (e == null) {
            return;
        }
        float[] at = new float[4];
        float[] dir = new float[3];
        this.weapon.transform(e[0], e[1], e[2], at);
        this.weapon.direction(e[3], e[4], e[5], dir);
        Mat4.normalize(dir);
        if (mirrored) {
            at[0] = -at[0];
            dir[0] = -dir[0];
        }
        this.fp.fx.smoke(at, dir, amount, scale);
    }

    private void reachPart(WeaponDef def, Pose pose, float[] lp, float[] h) {
        if (pose.lAtPart == null || pose.lAt <= 0.0f) {
            return;
        }
        WeaponDef.Pivot pv = def.pivots.get(pose.lAtPart);
        if (pv == null) {
            return;
        }
        float[] part = pose.parts.get(pose.lAtPart);
        float al = (float)Math.sqrt(pv.axis[0] * pv.axis[0] + pv.axis[1] * pv.axis[1] + pv.axis[2] * pv.axis[2]);
        float s = part == null || al < 1.0E-6f ? 0.0f : part[1] / al;
        this.weapon.transform(pv.origin[0] + pv.axis[0] * s, pv.origin[1] + pv.axis[1] * s, pv.origin[2] + pv.axis[2] * s, this.v);
        float k = Math.min(1.0f, pose.lAt);
        k = k * k * (3.0f - 2.0f * k);
        this.weapon.direction(0.0f, 1.0f, 0.0f, this.q);
        Mat4.normalize(this.q);
        for (int i = 0; i < 3; ++i) {
            int n = i;
            lp[n] = lp[n] + (this.v[i] - lp[i]) * k;
            int n2 = i;
            h[n2] = h[n2] + (this.q[i] - h[i]) * k;
        }
        Mat4.normalize(h);
    }

    private void dangle(Hand hand, WeaponDef def, float cameraPitch) {
        if (def.dangle.isEmpty()) {
            return;
        }
        float pr = (float)Math.toRadians(cameraPitch);
        float gx = 0.0f;
        float gy = -((float)Math.cos(pr));
        float gz = -((float)Math.sin(pr));
        float mx = this.weapon.m[0] * gx + this.weapon.m[1] * gy + this.weapon.m[2] * gz;
        float my = this.weapon.m[4] * gx + this.weapon.m[5] * gy + this.weapon.m[6] * gz;
        float target = (float)Math.toDegrees(Math.atan2(mx, -my));
        for (Map.Entry<String, Float> e : def.dangle.entrySet()) {
            float[] fArray;
            float[] d = (float[])hand.dangles.get(e.getKey());
            if (d == null) {
                d = new float[]{target * e.getValue().floatValue(), 0.0f, 0.0f};
                hand.dangles.put(e.getKey(), d);
            }
            d[2] = Math.max(-85.0f, Math.min(85.0f, target * e.getValue().floatValue()));
            float[] clip = hand.pose.parts.get(e.getKey());
            Map<String, float[]> map = hand.pose.parts;
            String string = e.getKey();
            if (clip == null) {
                float[] fArray2 = new float[4];
                fArray2[0] = d[0];
                fArray2[1] = 0.0f;
                fArray2[2] = 1.0f;
                fArray = fArray2;
                fArray2[3] = 1.0f;
            } else {
                float[] fArray3 = new float[4];
                fArray3[0] = clip[0] + d[0];
                fArray3[1] = clip[1];
                fArray3[2] = clip[2];
                fArray = fArray3;
                fArray3[3] = clip[3];
            }
            map.put(string, fArray);
        }
    }

    private void eye(Hand hand, WeaponDef def, boolean mirrored) {
        WeaponDef.Eye e = def.eye;
        this.weapon.transform(e.at[0], e.at[1], e.at[2], this.eyeAt);
        float far = this.lookFar;
        float lx = far * (float)Math.tan(Math.toRadians(Math.max(-22.0f, Math.min(22.0f, this.turnYaw * 0.06f))));
        float ly = -far * (float)Math.tan(Math.toRadians(Math.max(-16.0f, Math.min(16.0f, this.turnPitch * 0.06f))));
        if (mirrored) {
            lx = -lx;
        }
        hand.eye.update(hand.lastDt, this.toModel(lx - this.eyeAt[0], ly - this.eyeAt[1], -far - this.eyeAt[2], this.eyeLook), this.toModel(-this.eyeAt[0], -this.eyeAt[1], -this.eyeAt[2], this.eyeHolder), !hand.guarding, e.pixels);
        hand.eye.poses(e, hand.pose.parts);
    }

    private float[] toModel(float x, float y, float z, float[] out) {
        float mx = this.weapon.m[0] * x + this.weapon.m[1] * y + this.weapon.m[2] * z;
        float my = this.weapon.m[4] * x + this.weapon.m[5] * y + this.weapon.m[6] * z;
        float mz = this.weapon.m[8] * x + this.weapon.m[9] * y + this.weapon.m[10] * z;
        float l = (float)Math.sqrt(mx * mx + my * my + mz * mz);
        if (l < 1.0E-6f) {
            out[0] = 0.0f;
            out[1] = 0.0f;
            out[2] = 1.0f;
        } else {
            out[0] = mx / l;
            out[1] = my / l;
            out[2] = mz / l;
        }
        return out;
    }

    private void turning(EntityPlayerSP p, float pt, float dt) {
        float yaw = p.field_70126_B + (p.field_70177_z - p.field_70126_B) * pt;
        float pitch = p.field_70127_C + (p.field_70125_A - p.field_70127_C) * pt;
        if (!this.turnFresh && dt > 0.0f) {
            float k = 1.0f - (float)Math.exp(-dt / 0.08f);
            this.turnYaw += (MathHelper.func_76142_g((float)(yaw - this.lastYaw)) / dt - this.turnYaw) * k;
            this.turnPitch += ((pitch - this.lastPitch) / dt - this.turnPitch) * k;
        }
        this.turnFresh = false;
        this.lastYaw = yaw;
        this.lastPitch = pitch;
        MovingObjectPosition hit = Minecraft.func_71410_x().field_71476_x;
        this.lookFar = hit != null && hit.field_72307_f != null && hit.field_72313_a != MovingObjectPosition.MovingObjectType.MISS ? Math.max(1.5f, Math.min(20.0f, (float)hit.field_72307_f.func_72438_d(p.func_174824_e(pt)))) : 20.0f;
    }

    private float emptyHandShare(Pose pose, Motion m) {
        WeaponOptions.EmptyHand e = this.module.emptyHand.get();
        if (e == WeaponOptions.EmptyHand.OFF) {
            return 0.0f;
        }
        if (e == WeaponOptions.EmptyHand.ALWAYS) {
            return 1.0f;
        }
        return Math.max(pose.lShow, m.sprintHand);
    }

    private void arm(Body b, boolean rightArm, float[] at, float[] handle, float[] shoulder, float scale, boolean mirrored, boolean leftAnchored) {
        this.arm(b, rightArm, at, handle, shoulder, scale, mirrored, leftAnchored, false);
    }

    private void arm(Body b, boolean rightArm, float[] at, float[] handle, float[] shoulder, float scale, boolean mirrored, boolean leftAnchored, boolean exact) {
        boolean slim = b.slim;
        boolean drawRight = rightArm != mirrored;
        FirstPersonRenderer.Item it = this.fp.addArm(slim, drawRight, drawRight ? b.sleeveRight : b.sleeveLeft, leftAnchored, false);
        if (it == null) {
            return;
        }
        if (mirrored) {
            float[] a = new float[]{-at[0], at[1], at[2]};
            float[] hh = new float[]{-handle[0], handle[1], handle[2]};
            float[] sh = new float[]{-shoulder[0], shoulder[1], shoulder[2]};
            Rig.arm(a, hh, sh, slim, drawRight, scale, exact, it.matrix);
        } else {
            Rig.arm(at, handle, shoulder, slim, drawRight, scale, exact, it.matrix);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawVanillaLeft(Minecraft mc, EntityPlayerSP player, ItemStack stack, boolean mirrored, float pt) {
        GlStateManager.func_179094_E();
        try {
            if (mirrored) {
                GlStateManager.func_179152_a((float)-1.0f, (float)1.0f, (float)1.0f);
                GL11.glFrontFace((int)2304);
            }
            if (player != null) {
                float pitch = player.field_70127_C + (player.field_70125_A - player.field_70127_C) * pt;
                float yaw = player.field_70126_B + (player.field_70177_z - player.field_70126_B) * pt;
                GlStateManager.func_179094_E();
                GlStateManager.func_179114_b((float)pitch, (float)1.0f, (float)0.0f, (float)0.0f);
                GlStateManager.func_179114_b((float)yaw, (float)0.0f, (float)1.0f, (float)0.0f);
                RenderHelper.func_74519_b();
                GlStateManager.func_179121_F();
                int light = mc.field_71441_e.func_175626_b(new BlockPos(player.field_70165_t, player.field_70163_u + (double)player.func_70047_e(), player.field_70161_v), 0);
                OpenGlHelper.func_77475_a((int)OpenGlHelper.field_77476_b, (float)(light & 0xFFFF), (float)(light >> 16));
            } else {
                RenderHelper.func_74519_b();
            }
            GlStateManager.func_179091_B();
            float s = this.vanillaLeftSwing < 0.0f ? 0.0f : this.vanillaLeftSwing;
            float root = MathHelper.func_76129_c((float)s);
            float pi = (float)Math.PI;
            GlStateManager.func_179109_b((float)(-0.4f * MathHelper.func_76126_a((float)(root * pi))), (float)(0.2f * MathHelper.func_76126_a((float)(root * pi * 2.0f))), (float)(-0.2f * MathHelper.func_76126_a((float)(s * pi))));
            GlStateManager.func_179109_b((float)0.61f, (float)-0.56f, (float)-0.72f);
            GlStateManager.func_179114_b((float)45.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            float f = MathHelper.func_76126_a((float)(s * s * pi));
            float f1 = MathHelper.func_76126_a((float)(root * pi));
            GlStateManager.func_179114_b((float)(f * -20.0f), (float)0.0f, (float)1.0f, (float)0.0f);
            GlStateManager.func_179114_b((float)(f1 * -20.0f), (float)0.0f, (float)0.0f, (float)1.0f);
            GlStateManager.func_179114_b((float)(f1 * -80.0f), (float)1.0f, (float)0.0f, (float)0.0f);
            GlStateManager.func_179152_a((float)0.4f, (float)0.4f, (float)0.4f);
            if (player != null) {
                mc.func_175597_ag().func_178099_a((EntityLivingBase)player, stack, ItemCameraTransforms.TransformType.FIRST_PERSON);
            } else {
                mc.func_175599_af().func_181564_a(stack, ItemCameraTransforms.TransformType.FIRST_PERSON);
            }
        }
        finally {
            GL11.glFrontFace((int)2305);
            GlStateManager.func_179101_C();
            RenderHelper.func_74518_a();
            GlStateManager.func_179121_F();
        }
    }

    private static float sizeFirst(WeaponSettings s) {
        return s.sizeFirst != null ? s.sizeFirst.getFloat() : 1.0f;
    }

    private static WeaponDef.Hold holdFor(WeaponDef def, boolean dual) {
        if (testHold != null) {
            return testHold;
        }
        return dual && def.dualHold != null ? def.dualHold : def.firstPerson;
    }

    static void hold(WeaponDef def, WeaponSettings s, boolean dual, float[] pos, float[] tip, float[] edge) {
        WeaponDef.Hold hold = ViewModels.holdFor(def, dual);
        float[] o = ViewModels.placement(s);
        pos[0] = hold.pos[0] + o[0];
        pos[1] = hold.pos[1] + o[1];
        pos[2] = hold.pos[2] + o[2];
        System.arraycopy(hold.tip, 0, tip, 0, 3);
        System.arraycopy(hold.edge, 0, edge, 0, 3);
        float rp = o[3];
        float ry = o[4];
        float rr = o[5];
        if (rp != 0.0f || ry != 0.0f || rr != 0.0f) {
            Mat4 r = new Mat4();
            r.rotate(ry, 0.0f, 1.0f, 0.0f).rotate(rp, 1.0f, 0.0f, 0.0f);
            float[] t = new float[3];
            Mat4.normalize(tip);
            Mat4 roll = new Mat4().rotate(rr, tip[0], tip[1], tip[2]);
            roll.direction(edge[0], edge[1], edge[2], t);
            System.arraycopy(t, 0, edge, 0, 3);
            r.direction(tip[0], tip[1], tip[2], t);
            System.arraycopy(t, 0, tip, 0, 3);
            r.direction(edge[0], edge[1], edge[2], t);
            System.arraycopy(t, 0, edge, 0, 3);
        }
    }

    static void aimBow(WeaponDef def, WeaponDef.Hold hold, float k, float[] pos, float[] tip, float[] edge) {
        if (k <= 0.0f) {
            return;
        }
        WeaponDef.Hold aim = def.bow.aim;
        for (int i = 0; i < 3; ++i) {
            int n = i;
            pos[n] = pos[n] + (aim.pos[i] - hold.pos[i]) * k;
            int n2 = i;
            tip[n2] = tip[n2] + (aim.tip[i] - tip[i]) * k;
            int n3 = i;
            edge[n3] = edge[n3] + (aim.edge[i] - edge[i]) * k;
        }
    }

    static void bowHand(WeaponDef def, BowDraw d, float onString, float pull, float[] out) {
        WeaponDef.Bow b = def.bow;
        float on = Math.max(d.handOn(), Math.min(1.0f, onString));
        float dip = d.dip();
        pull = Math.max(0.0f, pull);
        float nx = b.nock[0] - b.draw * pull;
        float ny = b.nock[1];
        float nz = b.nock[2];
        float rx = b.nock[0] + b.rest[0];
        float ry = b.nock[1] + b.rest[1];
        float rz = b.nock[2] + b.rest[2];
        out[0] = rx + (nx - rx) * on + 0.04f * dip;
        out[1] = ry + (ny - ry) * on - 0.2f * dip;
        out[2] = rz + (nz - rz) * on + 0.06f * dip;
    }

    static float[] placement(WeaponSettings s) {
        WeaponOptions.Placement p = s.placement.get();
        switch (p) {
            case MINIMAL: {
                return new float[]{0.04f, -0.07f, -0.05f, -4.0f, 0.0f, 0.0f, 0.82f};
            }
            case CENTERED: {
                return new float[]{-0.14f, 0.02f, 0.0f, 0.0f, 8.0f, 0.0f, 1.0f};
            }
            case CUSTOM: {
                return new float[]{s.offsetX.getFloat(), s.offsetY.getFloat(), s.offsetZ.getFloat(), s.pitch.getFloat(), s.yaw.getFloat(), s.roll.getFloat(), s.size.getFloat()};
            }
        }
        return new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f};
    }

    static float placementScale(WeaponSettings s) {
        return ViewModels.placement(s)[6];
    }

    static final class Body {
        boolean slim;
        boolean sleeveRight = true;
        boolean sleeveLeft = true;
        ItemStack held;
        float walked;
        float pitch;

        Body() {
        }

        Body of(AbstractClientPlayer p) {
            this.slim = "slim".equals(p.func_175154_l());
            this.sleeveRight = FirstPersonRenderer.sleeve(p, true);
            this.sleeveLeft = FirstPersonRenderer.sleeve(p, false);
            this.held = p.func_70694_bm();
            this.walked = p.field_70140_Q;
            this.pitch = p.field_70125_A;
            return this;
        }
    }

    final class Hand {
        final boolean left;
        WeaponDef def;
        WeaponSettings settings;
        final Animator anim = new Animator();
        final Motion motion = new Motion();
        final Pose pose = new Pose();
        final BowDraw bow = new BowDraw();
        float previewUse;
        private int swingCount;
        private Clip lastSwing;
        private boolean dualGuard;
        private final Map<String, float[]> dangles = new HashMap<String, float[]>();
        final Engine engine = new Engine();
        private float smoke;
        private float wisp;
        private boolean newSwing;
        private boolean ignite;
        private boolean emberBurst;
        private boolean dust;
        private int leaves;
        final EyeMotion eye = new EyeMotion();
        private boolean partsDue;
        private boolean guarding;
        private float lastDt;
        private float moteClock;
        private float glintClock;
        private float arcLeft;
        private float arcWait = 0.5f;
        private float arcClock;
        private float hitFlash;
        private float zap;
        private int arcSeed;
        private boolean arcSparks;
        private float arcFlicker;
        private float arcJitter;
        private float heatKick;
        private float heatFlush;
        private float heat;
        private final Mat4[] past = new Mat4[]{new Mat4(), new Mat4(), new Mat4()};
        private int pastCount;
        private long pastAt;
        private float blur;
        private final float[] ghostAlpha = new float[3];
        private int ghosts;
        private WeaponAssets ghostAssets;
        private boolean ghostMirrored;
        private final WeaponRenderer.Look ghostLook = new WeaponRenderer.Look();
        private boolean shownPixel;
        private boolean switchFrom;
        private WeaponDef styleDef;
        private long switchStart = -1L;
        static final long SWITCH_NANOS = 250000000L;

        boolean styleShown(WeaponDef d, boolean want, boolean animate) {
            long now = ViewModels.this.nanos();
            if (d != this.styleDef) {
                this.styleDef = d;
                this.shownPixel = want;
                this.switchStart = -1L;
                return want;
            }
            if (want != this.shownPixel) {
                if (animate) {
                    boolean onScreen;
                    boolean bl = onScreen = this.switchStart >= 0L && now - this.switchStart < 125000000L ? this.switchFrom : this.shownPixel;
                    if (onScreen != want) {
                        this.switchStart = now;
                        this.switchFrom = onScreen;
                    }
                }
                this.shownPixel = want;
            }
            if (this.switchStart >= 0L) {
                long t = now - this.switchStart;
                if (t >= 250000000L) {
                    this.switchStart = -1L;
                    return want;
                }
                return t < 125000000L ? this.switchFrom : want;
            }
            return want;
        }

        float mosaic() {
            if (this.switchStart < 0L) {
                return 0.0f;
            }
            float t = Math.min(1.0f, (float)(ViewModels.this.nanos() - this.switchStart) / 2.5E8f);
            float k = t < 0.5f ? t * 2.0f : (1.0f - t) * 2.0f;
            return k * k * (3.0f - 2.0f * k);
        }

        void hit() {
            if (this.def != null && (this.def.arcs != null || this.def.flareOnHit)) {
                this.hitFlash = 1.0f;
                this.arcSparks = this.def.arcs != null;
            }
        }

        void stepDangles(float dt) {
            if (this.def == null || this.def.dangle.isEmpty()) {
                return;
            }
            int n = Math.max(1, (int)Math.ceil(dt / 0.01f));
            float h = dt / (float)n;
            for (Map.Entry<String, Float> e : this.def.dangle.entrySet()) {
                float[] d = this.dangles.get(e.getKey());
                if (d == null) continue;
                for (int i = 0; i < n; ++i) {
                    float acc = -70.0f * (d[0] - d[2]) - 0.44f * (float)Math.sqrt(70.0) * d[1];
                    d[1] = d[1] + acc * h;
                    d[0] = d[0] + d[1] * h;
                }
                d[0] = Math.max(-85.0f, Math.min(85.0f, d[0]));
            }
        }

        Hand(boolean left) {
            this.left = left;
            this.anim.events = new Animator.Events(){

                @Override
                public void event(Clip clip, Clip.Event event) {
                    ViewModels.this.onEvent(Hand.this, event);
                }
            };
        }

        Hand() {
            this(false);
        }

        void set(WeaponDef d, WeaponSettings s, boolean dual) {
            if (d != this.def || dual != this.dualGuard) {
                if (d != this.def) {
                    this.anim.reset();
                    this.motion.reset();
                    this.eye.reset();
                }
                this.def = d;
                this.dualGuard = dual;
                String set = d.animations;
                Clip g = dual ? ((ViewModels)ViewModels.this).module.clips.find("dual_guard", d.id, set) : null;
                this.anim.setGuard(g != null ? g : ((ViewModels)ViewModels.this).module.clips.find("guard", d.id, set));
            }
            this.settings = s;
        }

        void set(WeaponDef d, WeaponSettings s) {
            this.set(d, s, false);
        }
    }
}


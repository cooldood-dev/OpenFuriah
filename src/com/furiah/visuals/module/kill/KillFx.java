/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.kill;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.Anchor;
import com.furiah.visuals.fx.EffectInstance;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.Lifecycle;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.pass.PassItem;
import com.furiah.visuals.fx.physics.BlockCollider;
import com.furiah.visuals.fx.physics.PhysicsClock;
import com.furiah.visuals.fx.physics.Ragdoll;
import com.furiah.visuals.fx.physics.RigidBox;
import com.furiah.visuals.module.kill.KillContext;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.DissolveShader;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.SkinSampler;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class KillFx
extends EffectInstance
implements PassItem {
    static final float SLOWMO_SECONDS = 0.3f;
    static final float SLOWMO_SPEED = 0.35f;
    static final float END_SECONDS = 1.0f;
    public final KillStyleBase style;
    public final KillContext ctx;
    public final BodyProxy.Part[] parts = BodyProxy.newParts();
    public final BodyProxy.Part[] rest = BodyProxy.newParts();
    public final BodyProxy.Look look = new BodyProxy.Look();
    public final FxParticles particles;
    public final float size;
    public final float speed;
    public final float intensity;
    public final float opacity;
    public final float glow;
    public final boolean crit;
    public final boolean slowmo;
    public final boolean classicRed;
    public final float linger;
    public final KillEffectsModule.BodyEnd bodyEnd;
    public final boolean preview;
    public float t;
    public final float styleSeconds;
    public final float total;
    public Object data;
    public final Rng rng = new Rng();
    private Ragdoll ragdoll;
    private final PhysicsClock clock = new PhysicsClock();
    private final BlockCollider collider = new BlockCollider(null);
    private boolean dustSpawned;
    public float settledAt = -1.0f;
    public boolean trace;
    public static boolean traceNext;
    private int traceSteps;
    FxFrame passFrame;
    public float light = 1.0f;
    public float night;
    private long sparkleFrame = -1L;
    private float sparklesDue;
    private float dustDue;
    private final float[] sx = new float[512];
    private final float[] sy = new float[512];
    private final float[] sz = new float[512];
    private final int[] sc = new int[512];

    KillFx(KillStyleBase style, KillContext ctx, int seed, FxParticles particles, KillEffectsModule m, boolean preview) {
        super(Anchor.fixed(ctx.feetX, ctx.feetY, ctx.feetZ, 0.0, 0.0, 0.0), Lifecycle.ANIMATION, 1000000.0f, 1.0f, seed, ctx.body.entityId);
        this.style = style;
        this.ctx = ctx;
        this.particles = particles;
        this.preview = preview;
        this.size = m.size.getFloat();
        this.speed = m.speed.getFloat();
        this.intensity = m.intensity.getFloat();
        this.opacity = m.opacity.getFloat();
        this.glow = m.glow.get() ? m.glowIntensity.getFloat() : 0.0f;
        this.crit = ctx.crit && m.critBoost.get();
        this.slowmo = m.slowmo.get();
        this.classicRed = m.particleStyle.get() == KillEffectsModule.ParticleStyle.CLASSIC_RED;
        this.linger = preview ? Math.min(0.8f, m.linger.getFloat()) : m.linger.getFloat();
        this.bodyEnd = m.bodyEnd.get();
        this.rng.seed(seed);
        BodyProxy.rest(ctx.body, this.rest);
        for (int i = 0; i < 6; ++i) {
            this.parts[i].copy(this.rest[i]);
        }
        this.look.reset();
        this.look.armor = m.showArmor.get();
        this.look.heldItem = m.showItem.get() && !preview;
        this.look.cape = m.showCape.get();
        this.styleSeconds = style.seconds(this);
        this.total = this.styleSeconds + (style.leavesBody() ? this.linger + 1.0f : 0.0f);
        if (preview) {
            this.collider.setFloor(0.0);
        } else {
            this.collider.world = Minecraft.func_71410_x().field_71441_e;
            this.trace = traceNext;
            traceNext = false;
            if (this.trace) {
                FuriahsVisuals.LOG.info(String.format(Locale.ROOT, "[ragdoll] kill: impact (%.2f %.2f %.2f) from the feet, dir (%.2f %.2f %.2f), crit %s, pose yaw %.1f limbs %.2f/%.2f swing %.2f, v (%.2f %.2f %.2f)", ctx.impactX - ctx.feetX, ctx.impactY - ctx.feetY, ctx.impactZ - ctx.feetZ, ctx.dirX, ctx.dirY, ctx.dirZ, this.crit, Float.valueOf(ctx.body.pose.bodyYaw), Float.valueOf(ctx.body.pose.limbSwing), Float.valueOf(ctx.body.pose.limbSwingAmount), Float.valueOf(ctx.body.pose.swingProgress), ctx.body.vx, ctx.body.vy, ctx.body.vz));
            }
        }
    }

    @Override
    public void start() {
        this.style.start(this);
    }

    @Override
    public void update(float dt) {
        this.age += dt;
        float k = this.speed;
        if (this.slowmo && this.t < 0.3f) {
            k *= 0.35f;
        }
        float sdt = dt * k;
        this.t += sdt;
        this.style.update(this, sdt);
        if (this.ragdoll != null) {
            int steps = this.clock.advance(sdt);
            if (!this.preview) {
                this.collider.world = Minecraft.func_71410_x().field_71441_e;
            }
            for (int i = 0; i < steps; ++i) {
                this.ragdoll.step(this.collider);
                if (!this.trace || ++this.traceSteps % 12 != 0) continue;
                RigidBox b = this.ragdoll.parts[1];
                StringBuilder speeds = new StringBuilder();
                for (RigidBox p : this.ragdoll.parts) {
                    speeds.append(String.format(Locale.ROOT, " %.2f", Math.sqrt(p.rigidStepSq()) * 120.0));
                }
                FuriahsVisuals.LOG.info(String.format(Locale.ROOT, "[ragdoll] t=%.2f body c=(%.2f %.2f %.2f) axisY=(%.2f %.2f %.2f) sleeping=%s speeds%s", (double)this.traceSteps / 120.0, b.cx - this.ctx.feetX, b.cy - this.ctx.feetY, b.cz - this.ctx.feetZ, b.rot[1], b.rot[4], b.rot[7], b.sleeping, speeds));
            }
            if (this.settledAt < 0.0f && this.ragdoll.asleep()) {
                this.settledAt = this.t;
            }
        }
    }

    public float realSeconds() {
        float slow = this.slowmo ? Math.min(0.3f, this.total) : 0.0f;
        return (slow / 0.35f + (this.total - slow)) / this.speed;
    }

    @Override
    public boolean isFinished() {
        return this.t >= this.total || this.age >= this.life;
    }

    @Override
    public void render(FxFrame f) {
        this.style.render(this, f);
    }

    @Override
    public int passes() {
        return this.style.passes(this);
    }

    @Override
    public void drawPass(FxPass pass) {
        if (this.passFrame != null) {
            this.style.renderPass(this, this.passFrame, pass);
        }
    }

    @Override
    public double passDistanceSq() {
        return this.passFrame == null ? 0.0 : this.passFrame.distanceSqToEye(this.ctx.feetX, this.ctx.feetY + 0.9, this.ctx.feetZ);
    }

    @Override
    public void passFailed() {
        this.age = this.life;
    }

    public float p() {
        return Easing.clamp01(this.t / this.styleSeconds);
    }

    public float phase(float from, float to) {
        return Easing.clamp01((this.t - from) / Math.max(1.0E-4f, to - from));
    }

    public float alpha() {
        return this.opacity;
    }

    public int color(float at) {
        return this.style.color.getColor(at);
    }

    public int count(float base, boolean critDoubles) {
        float n = base * this.intensity * (critDoubles && this.crit ? 1.8f : 1.0f) * (this.lod ? 0.35f : 1.0f);
        return Math.max(1, Math.round(n));
    }

    public int goreColor(int i) {
        if (this.classicRed) {
            float k = Rng.hash(this.seed, 9000 + i);
            return ColorUtil.lerp(-8779254, -2875874, k);
        }
        return this.color(Rng.hash(this.seed, 9100 + i));
    }

    public void burst(double x, double y, double z, double dx, double dy, double dz, int n, float speed, float spread) {
        for (int i = 0; i < n; ++i) {
            double uz;
            double uy;
            double ux = dx + (double)(this.rng.signed() * spread);
            double ul = Math.sqrt(ux * ux + (uy = dy + (double)(this.rng.signed() * spread) + 0.15) * uy + (uz = dz + (double)(this.rng.signed() * spread)) * uz);
            if (ul < 1.0E-6) continue;
            float v = speed * (0.35f + this.rng.next() * 0.9f) * this.size;
            float vx = (float)(ux / ul * (double)v);
            float vy = (float)(uy / ul * (double)v);
            float vz = (float)(uz / ul * (double)v);
            if (this.classicRed) {
                this.particles.spawn(12, x, y, z, vx, vy, vz, 1.4f + this.rng.next() * 0.8f, (0.035f + this.rng.next() * 0.045f) * this.size).gravity(17.0f).drag(0.5f).ground(this.ctx.groundY + 0.01, 0, 0.05f).flags(4).color(this.goreColor(i)).alpha(this.opacity).fade(0.0f, 0.75f);
                continue;
            }
            if (i % 3 == 0) {
                this.particles.spawn(10, x, y, z, vx, vy, vz, 0.8f + this.rng.next() * 0.5f, (0.05f + this.rng.next() * 0.05f) * this.size).gravity(12.0f).drag(1.2f).ground(this.ctx.groundY + 0.02, 2, 0.35f).spin(this.rng.next() * 6.0f, this.rng.signed() * 9.0f).axis(this.rng.signed(), this.rng.signed(), this.rng.signed()).color(this.style.color, this.rng.next()).alpha(this.opacity).hot(0.3f);
                continue;
            }
            this.particles.spawn(1, x, y, z, vx, vy, vz, 0.45f + this.rng.next() * 0.4f, (0.05f + this.rng.next() * 0.04f) * this.size).gravity(9.0f).drag(2.2f).ground(this.ctx.groundY + 0.02, 1, 0.3f).color(this.style.color, this.rng.next()).alpha(this.opacity).hot(0.7f).end(0.01f);
        }
    }

    public Ragdoll ragdoll() {
        if (this.ragdoll == null) {
            this.ragdoll = new Ragdoll();
            this.ragdoll.build(this.parts, this.ctx.body.slim);
        }
        return this.ragdoll;
    }

    public boolean hasRagdoll() {
        return this.ragdoll != null;
    }

    public boolean focus(double[] out) {
        if (this.ragdoll != null) {
            out[0] = this.ragdoll.parts[1].cx;
            out[1] = this.ragdoll.parts[1].cz;
            return true;
        }
        return this.style.focus(this, out);
    }

    public void applyRagdoll() {
        if (this.ragdoll != null) {
            this.ragdoll.apply(this.parts, this.clock.alpha());
        }
    }

    public BlockCollider collider() {
        return this.collider;
    }

    public float endPhase() {
        if (!this.style.leavesBody()) {
            return 0.0f;
        }
        return Easing.clamp01((this.t - this.styleSeconds - this.linger) / 1.0f);
    }

    public void drawBody(FxFrame f) {
        this.applyRagdoll();
        this.drawParts(f, this.parts);
    }

    public void drawParts(FxFrame f, BodyProxy.Part[] parts) {
        double down;
        float end = this.endPhase();
        float alpha = this.look.alpha;
        if (end > 0.0f) {
            switch (this.bodyEnd) {
                case SINK: {
                    down = (double)Easing.inCubic(end) * 1.1;
                    for (BodyProxy.Part p : parts) {
                        p.y -= down;
                    }
                    this.look.alpha = alpha * (1.0f - Easing.smoothstep(0.7f, 1.0f, end));
                    if (!(Rng.hash(this.seed, (int)(this.t * 20.0f)) < 0.35f) || this.lod) break;
                    this.dustDue += f.dt * 60.0f;
                    while (this.dustDue >= 1.0f) {
                        this.dustDue -= 1.0f;
                        this.dustPuff(end);
                    }
                    break;
                }
                case DUST: {
                    if (!this.dustSpawned) {
                        this.dustSpawned = true;
                        this.spawnSkinDust(this.count(160.0f, false), 0.6f, 1.3f);
                    }
                    if (DissolveShader.available()) {
                        this.look.dissolve = end;
                        this.look.dissolveNoise = 0.55f;
                        this.look.sweepX = 0.0;
                        this.look.sweepY = -1.0;
                        this.look.sweepZ = 0.0;
                        this.look.sweepFrom = -(this.ctx.feetY + 2.0);
                        this.look.sweepLength = 2.0;
                        this.look.edgeColor = -5201776;
                        this.look.edgeWidth = 0.06f;
                        break;
                    }
                    this.look.alpha = alpha * (1.0f - end);
                    break;
                }
                default: {
                    this.look.alpha = alpha * (1.0f - Easing.smoothstep(0.0f, 1.0f, end));
                }
            }
        }
        this.look.alpha *= this.opacity;
        this.look.lightmap = !this.preview;
        this.look.crossfade = this.lod;
        if (this.look.sweepTo != null && this.look.sweep > 0.0f && this.look.sweep < 1.0f && !this.lod && BodyProxy.sweepCrossfades() && f.frameId != this.sparkleFrame) {
            this.sparkleFrame = f.frameId;
            this.sweepSparkles(f.dt);
        }
        this.look.now = f.now;
        BodyProxy.draw(this.ctx.body, parts, this.look, f.viewX, f.viewY, f.viewZ);
        this.look.alpha = alpha;
        if (end > 0.0f && this.bodyEnd == KillEffectsModule.BodyEnd.SINK) {
            down = (double)Easing.inCubic(end) * 1.1;
            for (BodyProxy.Part p : parts) {
                p.y += down;
            }
        }
    }

    private void sweepSparkles(float dt) {
        this.sparklesDue += dt * 45.0f * this.intensity;
        BodyProxy.Part b = this.parts[1];
        while (this.sparklesDue >= 1.0f) {
            double z;
            double y;
            double x;
            this.sparklesDue -= 1.0f;
            if (this.look.sweepMode == 2) {
                double w;
                double v;
                double u = this.rng.signed();
                double l = Math.sqrt(u * u + (v = (double)this.rng.signed()) * v + (w = (double)this.rng.signed()) * w);
                if (l < 0.001) continue;
                double r = (double)(this.look.sweep * this.look.sweepSpan) / l;
                x = this.look.sweepOX + u * r;
                y = this.look.sweepOY + v * r;
                z = this.look.sweepOZ + w * r;
                if (Math.abs(x - b.x) > 0.45 || Math.abs(z - b.z) > 0.45 || y < this.ctx.feetY - 0.1 || y > this.ctx.feetY + 2.0) {
                    continue;
                }
            } else {
                double up = this.look.sweepMode == 1 ? 1.0 - (double)this.look.sweep : (double)this.look.sweep;
                double a = (double)this.rng.next() * Math.PI * 2.0;
                double r = 0.22 + 0.12 * (double)this.rng.next();
                x = b.x + Math.cos(a) * r;
                y = this.look.sweepOY + up * (double)this.look.sweepSpan;
                z = b.z + Math.sin(a) * r;
            }
            this.particles.spawn(5, x, y, z, this.rng.signed() * 0.15f, 0.15f + this.rng.next() * 0.25f, this.rng.signed() * 0.15f, 0.35f + this.rng.next() * 0.25f, (0.06f + this.rng.next() * 0.04f) * this.size).color(this.look.sweepEdgeColor | 0xFF000000).alpha(this.opacity).end(0.01f);
        }
    }

    private void dustPuff(float end) {
        BodyProxy.Part b = this.parts[1];
        double gx = b.x + (double)this.rng.signed() * 0.5;
        double gz = b.z + (double)this.rng.signed() * 0.5;
        this.particles.spawn(8, gx, this.ctx.groundY + 0.05, gz, this.rng.signed() * 0.3f, 0.4f + this.rng.next() * 0.3f, this.rng.signed() * 0.3f, 0.9f, 0.35f).end(0.7f).drag(1.5f).color(-7701398);
    }

    public void spawnSkinDust(int n, float lift, float life) {
        n = Math.min(n, this.sc.length);
        int per = Math.max(1, n / 6);
        int k = 0;
        for (int part = 0; part < 6; ++part) {
            if (!this.parts[part].visible) continue;
            k += SkinSampler.sample(this.ctx.body, part, per, this.rng, this.sx, this.sy, this.sz, this.sc, k, this.color(0.5f));
        }
        for (int i = 0; i < k; ++i) {
            int part = Math.min(5, i / per);
            BodyProxy.Part p = this.parts[part];
            double wx = p.x + p.r[0] * (double)this.sx[i] + p.r[1] * (double)this.sy[i] + p.r[2] * (double)this.sz[i];
            double wy = p.y + p.r[3] * (double)this.sx[i] + p.r[4] * (double)this.sy[i] + p.r[5] * (double)this.sz[i];
            double wz = p.z + p.r[6] * (double)this.sx[i] + p.r[7] * (double)this.sy[i] + p.r[8] * (double)this.sz[i];
            float delay = this.rng.next() * 0.8f;
            this.particles.spawn(12, wx, wy, wz, this.rng.signed() * 0.25f, lift * (0.5f + this.rng.next()), this.rng.signed() * 0.25f, life, 0.04f * this.size).drag(0.8f).color(this.sc[i]).spin(this.rng.next() * 6.0f, this.rng.signed() * 4.0f).end(0.01f).delay(delay);
        }
    }
}


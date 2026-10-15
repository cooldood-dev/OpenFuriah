/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.module.kill.SkinDust;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.DissolveShader;
import com.furiah.visuals.render.Distortion;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Procedural;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class BeamStyle
extends KillStyleBase {
    private final ModeSetting<Variant> variant;
    private final SliderSetting width;
    private final SliderSetting height;
    private final SliderSetting duration;
    private static final int DUST = 420;
    private final Rng boltRng = new Rng();
    private static final float[][] FLICKERS = new float[][]{{0.0f, 0.08f}, {0.13f, 0.2f}, {0.29f, 0.34f}, {0.42f, 0.46f}};

    public BeamStyle(KillEffectsModule module) {
        super(module, KillStyle.BEAM, new ColorSetting("beam.color", "Color", "Color of the beam's glow.", -8399617));
        this.variant = this.setting(new ModeSetting<Variant>("beam.variant", "Variant", "Which beam.", Variant.class, Variant.PILLAR).style(ModeSetting.Style.CHIPS));
        this.width = this.setting(new SliderSetting("beam.width", "Width", "How thick the beam is.", 0.5, 2.0, 1.0, 0.05).unit("x"));
        this.height = this.setting(new SliderSetting("beam.height", "Height", "How high up the beam starts.", 10.0, 60.0, 30.0, 1.0).unit(" blocks"));
        this.duration = this.setting(new SliderSetting("beam.duration", "Duration", "How long the beam lasts.", 0.5, 2.0, 1.0, 0.05).unit("x"));
    }

    private Variant variant(KillFx fx) {
        return this.variant.get();
    }

    @Override
    public float seconds(KillFx fx) {
        float base = this.variant.get() == Variant.LIGHTNING ? 2.2f : (this.variant.get() == Variant.ORBITAL ? 2.6f : 2.3f);
        return base * this.duration.getFloat();
    }

    private float time(KillFx fx) {
        return fx.t / this.duration.getFloat();
    }

    private double beamWidth(KillFx fx) {
        return 0.55 * (double)this.width.getFloat() * (double)fx.size * (fx.crit ? 1.5 : 1.0);
    }

    @Override
    public void start(final KillFx fx) {
        State s = new State();
        fx.data = s;
        final boolean up = this.variant.get() != Variant.LIGHTNING;
        final float share = this.noiseShare();
        s.dust.sample(fx, fx.count(this.variant.get() == Variant.LIGHTNING ? 320.0f : 260.0f, true), new SkinDust.Threshold(){

            @Override
            public float at(double x, double y, double z) {
                float h = Easing.clamp01((float)((y - fx.ctx.feetY) / 2.0));
                float noise = DissolveShader.noiseAt(x - fx.ctx.body.pose.x, y - fx.ctx.body.pose.y, z - fx.ctx.body.pose.z);
                return DissolveShader.thresholdAt(up ? h : 1.0f - h, noise, share, 0.08f);
            }
        });
        for (int i = 0; i < s.arc.length; ++i) {
            s.arc[i] = fx.rng.next() * 6.2832f;
        }
    }

    private float noiseShare() {
        return this.variant.get() == Variant.LIGHTNING ? 0.7f : 0.3f;
    }

    private float dissolve(KillFx fx) {
        float t = this.time(fx);
        switch (this.variant(fx)) {
            case LIGHTNING: {
                return Easing.smoothstep(0.0f, 1.0f, Easing.clamp01((t - 0.62f) / 1.0f));
            }
            case ORBITAL: {
                return Easing.clamp01((t - 0.5f) / 0.55f);
            }
        }
        return Easing.clamp01((t - 0.35f) / 1.05f);
    }

    @Override
    public void update(KillFx fx, float dt) {
        State s = (State)fx.data;
        Variant v = this.variant(fx);
        float t = this.time(fx);
        float p = this.dissolve(fx);
        Rng rng = fx.rng;
        double lift = v == Variant.PILLAR ? BeamStyle.liftOf(t) : 0.0;
        SkinDust d = s.dust;
        block4: while (d.next < d.count && d.at[d.next] <= p) {
            int i;
            ++d.next;
            double x = fx.ctx.feetX + (double)d.x[i];
            double y = fx.ctx.feetY + (double)d.y[i] + lift;
            double z = fx.ctx.feetZ + (double)d.z[i];
            switch (v) {
                case LIGHTNING: {
                    fx.particles.spawn(12, x, y, z, rng.signed() * 0.3f, 0.3f + rng.next() * 0.6f, rng.signed() * 0.3f, 1.2f + rng.next() * 0.8f, (0.03f + rng.next() * 0.03f) * fx.size).drag(0.8f).end(0.01f).color(ColorUtil.lerp(-14935528, -11909566, rng.next())).alpha(fx.opacity).fade(0.0f, 0.5f);
                    if (!(rng.next() < 0.3f)) continue block4;
                    fx.particles.spawn(7, x, y, z, rng.signed() * 0.4f, 0.5f + rng.next() * 0.7f, rng.signed() * 0.4f, 0.6f + rng.next() * 0.6f, (0.04f + rng.next() * 0.03f) * fx.size).drag(1.0f).color(ColorUtil.lerp(-38374, -19641, rng.next())).alpha(fx.opacity).hot(0.9f);
                    continue block4;
                }
                case ORBITAL: {
                    fx.particles.spawn(7, x, y, z, rng.signed() * 0.8f, 2.0f + rng.next() * 3.0f, rng.signed() * 0.8f, 0.5f + rng.next() * 0.6f, (0.04f + rng.next() * 0.04f) * fx.size).drag(1.3f).color(ColorUtil.lerp(d.color[i], this.color.getColor(rng.next()), 0.6f)).alpha(fx.opacity).hot(0.8f);
                    continue block4;
                }
            }
            fx.particles.spawn(3, x, y, z, rng.signed() * 0.15f, 1.2f + rng.next() * 1.6f, rng.signed() * 0.15f, 0.8f + rng.next() * 0.8f, (0.05f + rng.next() * 0.04f) * fx.size).drag(0.4f).color(ColorUtil.lerp(d.color[i], this.color.getColor(rng.next()), 0.55f)).alpha(fx.opacity).hot(0.6f);
        }
        if (v != Variant.LIGHTNING && !fx.lod && this.beamOpen(fx) > 0.3f && rng.next() < dt * 40.0f) {
            double r = this.beamWidth(fx) * 0.45 * (double)rng.next();
            double a = (double)rng.next() * 6.2832;
            fx.particles.spawn(3, fx.ctx.feetX + Math.cos(a) * r, fx.ctx.feetY + (double)rng.next() * 3.5, fx.ctx.feetZ + Math.sin(a) * r, 0.0f, 1.5f + rng.next() * 2.0f, 0.0f, 0.9f, 0.05f * fx.size).color(this.color, rng.next()).alpha(fx.opacity).hot(0.7f).flags(2);
        }
        if (v == Variant.LIGHTNING && !s.fired && t >= 0.0f) {
            s.fired = true;
            fx.burst(fx.ctx.feetX, fx.ctx.feetY + 1.8, fx.ctx.feetZ, 0.0, 1.0, 0.0, fx.count(18.0f, true), 5.0f, 1.0f);
        }
        if (v == Variant.ORBITAL && !s.fired && t >= 0.45f) {
            s.fired = true;
            if (!fx.lod) {
                for (int i = 0; i < fx.count(26.0f, true); ++i) {
                    double a = (double)rng.next() * 6.2832;
                    float sp = 3.0f + rng.next() * 4.0f;
                    fx.particles.spawn(1, fx.ctx.feetX, fx.ctx.groundY + 0.05, fx.ctx.feetZ, (float)Math.cos(a) * sp, 1.0f + rng.next() * 2.0f, (float)Math.sin(a) * sp, 0.5f + rng.next() * 0.4f, 0.06f * fx.size).gravity(9.0f).drag(1.5f).ground(fx.ctx.groundY + 0.02, 1, 0.3f).color(this.color, rng.next()).alpha(fx.opacity).hot(0.8f);
                }
            }
        }
    }

    private static double liftOf(float t) {
        return 0.4 * (double)Easing.inOutSine(Easing.clamp01((t - 0.3f) / 1.2f));
    }

    private float beamOpen(KillFx fx) {
        float t = this.time(fx);
        if (this.variant(fx) == Variant.ORBITAL) {
            if (t < 0.45f) {
                return 0.0f;
            }
            return Easing.outCubic(Easing.clamp01((t - 0.45f) / 0.08f)) * (1.0f - Easing.smoothstep(1.8f, 2.5f, t));
        }
        return Easing.outCubic(Easing.clamp01((t - 0.08f) / 0.3f)) * (1.0f - Easing.smoothstep(1.45f, 2.2f, t));
    }

    @Override
    public void render(KillFx fx, FxFrame f) {
        switch (this.variant(fx)) {
            case LIGHTNING: {
                this.renderLightning(fx, f);
                break;
            }
            case ORBITAL: {
                this.renderOrbital(fx, f);
                break;
            }
            default: {
                this.renderPillar(fx, f);
            }
        }
    }

    private void column(KillFx fx, FxFrame f, double w, float a, float pulse) {
        if (a <= 0.003f || w <= 0.002) {
            return;
        }
        double x = f.rx(fx.ctx.feetX);
        double z = f.rz(fx.ctx.feetZ);
        double y0 = f.ry(fx.ctx.groundY);
        double y1 = f.ry(fx.ctx.groundY + (double)this.height.getFloat());
        int c = this.color.getColor(0.3f);
        float glow = Math.max(0.35f, fx.glow);
        RenderState.additive();
        Vfx.line(Textures.LINE_GLOW, x, y0, z, x, y1, z, w * 3.4, BeamStyle.alpha(c, 0.3f * a * glow), BeamStyle.alpha(c, 0.0f));
        Vfx.line(Textures.LINE_GLOW, x, y0, z, x, y1, z, w * 1.5, BeamStyle.alpha(this.color.getColor(0.6f), 0.75f * a * pulse), BeamStyle.alpha(c, 0.1f * a));
        Vfx.line(Textures.LINE_CORE, x, y0, z, x, y1, z, w * 0.42, BeamStyle.core(c, 0.95f * a), BeamStyle.core(c, 0.25f * a));
        double half = w * 0.6;
        double rx = Vfx.camera().rightX;
        double rz = Vfx.camera().rightZ;
        double rl = Math.sqrt(rx * rx + rz * rz);
        if (rl > 1.0E-4) {
            double scroll = (double)fx.t * 1.8;
            int sc = BeamStyle.alpha(ColorUtil.core(c), 0.35f * a);
            Vfx.quadUV(Textures.STREAKS, x - (rx /= rl) * half, y0, z - (rz /= rl) * half, 0.0, scroll, sc, x + rx * half, y0, z + rz * half, 1.0, scroll, sc, x + rx * half, y1, z + rz * half, 1.0, scroll + (double)this.height.getFloat() * 0.15, BeamStyle.alpha(sc, 0.0f), x - rx * half, y1, z - rz * half, 0.0, scroll + (double)this.height.getFloat() * 0.15, BeamStyle.alpha(sc, 0.0f));
        }
    }

    private void shimmer(KillFx fx, FxFrame f, double radius, float strength, float a) {
        if (a <= 0.02f || fx.lod || f.preview || !Distortion.refracts()) {
            return;
        }
        double x = fx.ctx.feetX - f.viewX;
        double z = fx.ctx.feetZ - f.viewZ;
        double y0 = fx.ctx.groundY - f.viewY;
        float wobble = 0.85f + 0.15f * (float)Math.sin(fx.t * 23.0f);
        Vfx.flush();
        Distortion.begin(f.frameId, strength * wobble, -1, 0.0f, a * 0.6f, true);
        int segments = 16;
        int rings = 4;
        double top = this.height.getFloat();
        for (int j = 0; j < rings; ++j) {
            double h0 = top * (double)j / (double)rings;
            double h1 = top * (double)(j + 1) / (double)rings;
            double r0 = radius * (1.0 - 0.6 * (double)j / (double)rings);
            double r1 = radius * (1.0 - 0.6 * (double)(j + 1) / (double)rings);
            for (int i = 0; i < segments; ++i) {
                double a0 = Math.PI * 2 * (double)i / (double)segments;
                double a1 = Math.PI * 2 * (double)(i + 1) / (double)segments;
                double c0 = Math.cos(a0);
                double s0 = Math.sin(a0);
                double c1 = Math.cos(a1);
                double s1 = Math.sin(a1);
                Distortion.vertex(x + c0 * r0, y0 + h0, z + s0 * r0, c0, 0.0, s0);
                Distortion.vertex(x + c1 * r0, y0 + h0, z + s1 * r0, c1, 0.0, s1);
                Distortion.vertex(x + c1 * r1, y0 + h1, z + s1 * r1, c1, 0.0, s1);
                Distortion.vertex(x + c0 * r1, y0 + h1, z + s0 * r1, c0, 0.0, s0);
            }
        }
        Distortion.end();
        RenderState.additive();
    }

    private void dissolveBody(KillFx fx, FxFrame f, float p, boolean up, int edge, double lift) {
        if (p >= 1.0f) {
            return;
        }
        for (BodyProxy.Part part : fx.parts) {
            part.y += lift;
        }
        if (DissolveShader.available()) {
            fx.look.dissolve = p;
            fx.look.sweepX = 0.0;
            fx.look.sweepY = up ? 1.0 : -1.0;
            fx.look.sweepZ = 0.0;
            fx.look.sweepFrom = up ? fx.ctx.feetY : -(fx.ctx.feetY + 2.0);
            fx.look.sweepLength = 2.0;
            fx.look.dissolveNoise = this.noiseShare();
            fx.look.edgeColor = edge | 0xFF000000;
            fx.look.edgeWidth = 0.08f;
        } else {
            fx.look.dissolve = -1.0f;
            fx.look.alpha = 1.0f - Easing.smoothstep(0.0f, 0.95f, p);
        }
        fx.drawBody(f);
        fx.look.alpha = 1.0f;
        for (BodyProxy.Part part : fx.parts) {
            part.y -= lift;
        }
    }

    private void renderPillar(KillFx fx, FxFrame f) {
        float pool;
        float t = this.time(fx);
        float a = fx.alpha();
        float open = this.beamOpen(fx);
        double w = this.beamWidth(fx) * (0.04 + 0.96 * (double)open) * (double)(1.0f - Easing.smoothstep(1.5f, 2.2f, t) * 0.7f);
        float lineA = Easing.smoothstep(0.0f, 0.05f, t) * (1.0f - Easing.smoothstep(1.9f, 2.25f, t));
        float pulse = 0.85f + 0.15f * (float)Math.sin(t * 17.0f);
        fx.look.glow = this.color.getColor(0.5f);
        fx.look.glowAmount = 0.45f * open * Math.max(0.3f, fx.glow);
        this.dissolveBody(fx, f, this.dissolve(fx), true, ColorUtil.core(this.color.getColor(0.5f)), BeamStyle.liftOf(t));
        this.column(fx, f, w, a * lineA, pulse);
        double gx = f.rx(fx.ctx.feetX);
        double gy = f.ry(fx.ctx.groundY) + 0.02;
        double gz = f.rz(fx.ctx.feetZ);
        float ringT = Easing.clamp01((t - 0.2f) / 0.55f);
        if (ringT > 0.0f && ringT < 1.0f) {
            double r = (0.5 + 2.6 * (double)Easing.outCubic(ringT)) * (double)fx.size * (fx.crit ? 1.6 : 1.0);
            RenderState.decal(true);
            Vfx.flatRing(Textures.LINE_GLOW, gx, gy, gz, r, 0.45 * (double)fx.size, 64, BeamStyle.alpha(this.color.getColor(0.4f), a * (1.0f - ringT)));
            RenderState.decal(false);
        }
        if ((pool = open * a) > 0.01f) {
            RenderState.decal(true);
            Vfx.flatSprite(Textures.GROUND_GLOW, gx, gy, gz, 1.6 * (double)fx.size * (fx.crit ? 1.4 : 1.0), (double)t * 0.4, BeamStyle.alpha(this.color.getColor(0.2f), 0.7f * pool));
            RenderState.decal(false);
        }
        Vfx.sprite(Textures.GLOW, gx, gy + 0.3, gz, 2.4 * (double)fx.size, 0.0f, BeamStyle.alpha(this.color.getColor(0.5f), 0.35f * pool * Math.max(0.3f, fx.glow)));
    }

    private int flicker(KillFx fx, float t) {
        int n = fx.crit ? 4 : 3;
        for (int i = 0; i < n; ++i) {
            if (!(t >= FLICKERS[i][0]) || !(t < FLICKERS[i][1])) continue;
            return i;
        }
        return -1;
    }

    private void renderLightning(KillFx fx, FxFrame f) {
        int k;
        float crawl;
        State s = (State)fx.data;
        float t = this.time(fx);
        float a = fx.alpha();
        float flash = this.flicker(fx, t) >= 0 ? 1.0f : 0.0f;
        fx.look.glow = -1;
        fx.look.glowAmount = flash * 0.9f;
        fx.look.tint = -15461614;
        fx.look.tintAmount = 0.93f * Easing.smoothstep(0.04f, 0.3f, t);
        this.dissolveBody(fx, f, this.dissolve(fx), false, -42478, 0.0);
        fx.look.glowAmount = 0.0f;
        double gx = f.rx(fx.ctx.feetX);
        double gy = f.ry(fx.ctx.groundY) + 0.02;
        double gz = f.rz(fx.ctx.feetZ);
        double scorch = (fx.crit ? 1.5 : 1.1) * (double)fx.size;
        float mark = a * (1.0f - Easing.smoothstep(1.4f, 2.2f, t)) * Easing.smoothstep(0.0f, 0.06f, t);
        if (mark > 0.01f) {
            RenderState.translucent(false);
            RenderState.decal(true);
            Vfx.flatSprite(Textures.GLOW, gx, gy, gz, scorch * 1.1, fx.seed, BeamStyle.alpha(-16119544, 0.95f * mark));
            Vfx.flatSprite(Textures.GLOW, gx, gy, gz, scorch * 0.6, fx.seed + 1, BeamStyle.alpha(-16448508, 0.8f * mark));
            RenderState.additive();
            float heat = 1.0f - Easing.smoothstep(0.05f, 1.4f, t);
            int hot = ColorUtil.lerp(-5232120, -20400, heat * heat);
            Vfx.flatSprite(Textures.GLOW, gx, gy + 0.005, gz, scorch * 0.55, (double)fx.seed * 0.1, BeamStyle.alpha(hot, 0.85f * mark * heat));
            RenderState.decal(false);
        }
        if ((crawl = a * Easing.smoothstep(0.05f, 0.15f, t) * (1.0f - Easing.smoothstep(0.9f, 1.3f, t))) > 0.01f && !fx.lod) {
            int bucket = (int)(t / 0.05f);
            int arcs = fx.crit ? 6 : 4;
            for (int k2 = 0; k2 < arcs; ++k2) {
                this.boltRng.seed(fx.seed + k2 * 131, bucket);
                double ang = (double)s.arc[k2] + (double)this.boltRng.signed() * 0.4;
                double r0 = scorch * (0.3 + 0.3 * (double)this.boltRng.next());
                double r1 = r0 + scorch * (0.4 + 0.6 * (double)this.boltRng.next());
                int n = Procedural.bolt(this.boltRng, 0, fx.ctx.feetX + Math.cos(ang) * r0, fx.ctx.groundY + 0.04, fx.ctx.feetZ + Math.sin(ang) * r0, fx.ctx.feetX + Math.cos(ang) * r1, fx.ctx.groundY + 0.04, fx.ctx.feetZ + Math.sin(ang) * r1, 3, 0.35);
                for (int i = 0; i < n; ++i) {
                    Vfx.X[i] = f.rx(Vfx.X[i]);
                    Vfx.Y[i] = f.ry(fx.ctx.groundY + 0.04);
                    Vfx.Z[i] = f.rz(Vfx.Z[i]);
                    Vfx.W[i] = (float)(0.05 * (double)fx.size * (1.0 - (double)i / (double)n));
                    Vfx.C[i] = BeamStyle.alpha(this.color.getColor((float)i / (float)n), crawl * (0.6f + 0.4f * this.boltRng.next()));
                }
                Neon.add(0, n, false);
                Neon.flush();
            }
        }
        if ((k = this.flicker(fx, t)) >= 0) {
            int n;
            this.boltRng.seed(fx.seed, k * 7919);
            double topX = fx.ctx.feetX + (double)(this.boltRng.signed() * 3.0f);
            double topZ = fx.ctx.feetZ + (double)(this.boltRng.signed() * 3.0f);
            double topY = fx.ctx.groundY + (double)this.height.getFloat();
            int offset = n = Procedural.bolt(this.boltRng, 0, topX, topY, topZ, fx.ctx.feetX, fx.ctx.feetY + 1.9, fx.ctx.feetZ, 6, 0.18);
            int forks = 2 + this.boltRng.nextInt(3);
            for (int j = 0; j < forks && n > 8; ++j) {
                int from = 2 + this.boltRng.nextInt(n / 2);
                double bx = Vfx.X[from];
                double by = Vfx.Y[from];
                double bz = Vfx.Z[from];
                double len = 2.5 + (double)this.boltRng.next() * 4.0;
                int bp = Procedural.bolt(this.boltRng, offset, bx, by, bz, bx + (double)this.boltRng.signed() * len * 0.7, by - len, bz + (double)this.boltRng.signed() * len * 0.7, 3, 0.3);
                this.boltPoints(f, offset, bp, 0.08 * (double)this.width.getFloat() * (double)fx.size, a * 0.7f);
                offset += bp;
            }
            this.boltPoints(f, 0, n, 0.2 * (double)this.width.getFloat() * (double)fx.size * (fx.crit ? 1.5 : 1.0), a);
            Neon.flush(1.2f, 1.0f, 1.2f);
            Vfx.sprite(Textures.GLOW, f.rx(fx.ctx.feetX), f.ry(fx.ctx.feetY + 1.2), f.rz(fx.ctx.feetZ), 5.0 * (double)fx.size, 0.0f, BeamStyle.alpha(-1, 0.55f * a * Math.max(0.4f, fx.glow)));
            Vfx.sprite(Textures.GLOW, f.rx(fx.ctx.feetX), f.ry(fx.ctx.groundY + 0.2), f.rz(fx.ctx.feetZ), 3.0 * (double)fx.size, 0.0f, BeamStyle.alpha(this.color.getColor(0.5f), 0.6f * a));
        }
    }

    private void boltPoints(FxFrame f, int offset, int n, double w, float a) {
        for (int i = offset; i < offset + n; ++i) {
            float s = (float)(i - offset) / (float)Math.max(1, n - 1);
            Vfx.X[i] = f.rx(Vfx.X[i]);
            Vfx.Y[i] = f.ry(Vfx.Y[i]);
            Vfx.Z[i] = f.rz(Vfx.Z[i]);
            Vfx.W[i] = (float)(w * (0.6 + 0.4 * (double)s));
            Vfx.C[i] = BeamStyle.alpha(this.color.getColor(s), a);
        }
        Neon.add(offset, n, false);
    }

    private void renderOrbital(KillFx fx, FxFrame f) {
        float t = this.time(fx);
        float a = fx.alpha();
        double gx = f.rx(fx.ctx.feetX);
        double gy = f.ry(fx.ctx.groundY) + 0.02;
        double gz = f.rz(fx.ctx.feetZ);
        float open = this.beamOpen(fx);
        fx.look.glow = this.color.getColor(0.5f);
        fx.look.glowAmount = 0.6f * open;
        this.dissolveBody(fx, f, this.dissolve(fx), true, ColorUtil.core(this.color.getColor(0.5f)), 0.0);
        if (t < 0.55f) {
            float lock = Easing.smoothstep(0.0f, 0.4f, t);
            float wob = (1.0f - lock) * 1.6f;
            double topX = fx.ctx.feetX + (double)(Procedural.noise(t * 7.0f, fx.seed) * wob);
            double topZ = fx.ctx.feetZ + (double)(Procedural.noise(t * 7.0f, fx.seed + 5) * wob);
            double aimX = fx.ctx.feetX + (double)(Procedural.noise(t * 9.0f, fx.seed + 9) * wob) * 0.3;
            double aimZ = fx.ctx.feetZ + (double)(Procedural.noise(t * 9.0f, fx.seed + 13) * wob) * 0.3;
            float blink = t < 0.4f ? 1.0f : ((int)(t * 30.0f) % 2 == 0 ? 1.0f : 0.4f);
            float la = a * Easing.smoothstep(0.0f, 0.05f, t) * blink;
            int c = this.color.getColor(0.8f);
            Vfx.line(Textures.LINE_GLOW, f.rx(topX), f.ry(fx.ctx.groundY + (double)this.height.getFloat()), f.rz(topZ), f.rx(aimX), f.ry(fx.ctx.feetY + 1.0), f.rz(aimZ), 0.12 * (double)fx.size, BeamStyle.alpha(c, 0.0f), BeamStyle.alpha(c, 0.8f * la));
            Vfx.line(Textures.LINE_CORE, f.rx(topX), f.ry(fx.ctx.groundY + (double)this.height.getFloat()), f.rz(topZ), f.rx(aimX), f.ry(fx.ctx.feetY + 1.0), f.rz(aimZ), 0.03 * (double)fx.size, BeamStyle.core(c, 0.1f * la), BeamStyle.core(c, 0.95f * la));
            double r = (1.7 - 1.0 * (double)lock) * (double)fx.size;
            RenderState.decal(true);
            Vfx.flatRing(Textures.LINE_CORE, gx, gy, gz, r, 0.05 * (double)fx.size, 64, BeamStyle.alpha(c, 0.85f * la));
            Vfx.flatRing(Textures.LINE_GLOW, gx, gy, gz, r, 0.3 * (double)fx.size, 64, BeamStyle.alpha(c, 0.35f * la));
            for (int i = 0; i < 4; ++i) {
                double ang = (double)i * Math.PI / 2.0 + (double)t * 3.0;
                double cx = Math.cos(ang);
                double cz = Math.sin(ang);
                Vfx.flatLine(Textures.LINE_CORE, gx + cx * (r + 0.1), gz + cz * (r + 0.1), gx + cx * (r + 0.45 * (double)fx.size), gz + cz * (r + 0.45 * (double)fx.size), gy, 0.06 * (double)fx.size, BeamStyle.alpha(c, 0.9f * la), BeamStyle.alpha(c, 0.2f * la));
            }
            RenderState.decal(false);
        }
        if (open <= 0.0f) {
            return;
        }
        double w = this.beamWidth(fx) * 1.7 * (double)open;
        float pulse = 0.8f + 0.2f * (float)Math.sin(t * 40.0f);
        this.shimmer(fx, f, w * 0.75, 0.05f, a * open);
        this.column(fx, f, w, a, pulse);
        float ringT = Easing.clamp01((t - 0.45f) / 0.7f);
        if (ringT < 1.0f) {
            double r = (0.4 + 3.6 * (double)Easing.outCubic(ringT)) * (double)fx.size * (fx.crit ? 1.6 : 1.0);
            double band = 0.7 * (double)fx.size * (double)(1.0f - 0.5f * ringT);
            RenderState.decal(true);
            Vfx.flatBand(Textures.WAVE, gx, gy, gz, Math.max(0.0, r - band), r, 0.0, Math.PI * 2, 64, BeamStyle.alpha(this.color.getColor(0.4f), a * (1.0f - ringT)));
            RenderState.decal(false);
        }
        RenderState.decal(true);
        Vfx.flatSprite(Textures.GROUND_GLOW, gx, gy, gz, 2.2 * (double)fx.size * (fx.crit ? 1.4 : 1.0), t, BeamStyle.alpha(ColorUtil.core(this.color.getColor(0.3f)), 0.8f * a * open));
        RenderState.decal(false);
        Vfx.sprite(Textures.GLOW, gx, gy + 0.4, gz, 4.0 * (double)fx.size, 0.0f, BeamStyle.alpha(this.color.getColor(0.5f), 0.4f * a * open * Math.max(0.3f, fx.glow)));
    }

    private static final class State {
        final SkinDust dust = new SkinDust(420);
        final float[] arc = new float[6];
        boolean fired;

        private State() {
        }
    }

    static enum Variant implements Displayable
    {
        PILLAR("Pillar of Light", "A beam from the sky lifts the body away"),
        LIGHTNING("Lightning", "A bolt strikes; the body chars and crumbles"),
        ORBITAL("Orbital Laser", "A targeting laser locks on, then the big one fires");

        private final String displayName;
        private final String description;

        private Variant(String displayName, String description) {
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


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.module.kill.SkinDust;
import com.furiah.visuals.render.DissolveShader;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class DisintegrateStyle
extends KillStyleBase {
    private static final float FREEZE = 0.35f;
    private static final float SWEEP = 1.6f;
    private static final float DRIFT_OUT = 1.0f;
    private static final float NOISE = 0.5f;
    private static final int MAX_DUST = 1400;
    private final ModeSetting<Start> start = this.setting(new ModeSetting<Start>("disintegrate.start", "Start Point", "Where the crumbling begins.", Start.class, Start.HIT_POINT));
    private final SliderSetting sweepSpeed = this.setting(new SliderSetting("disintegrate.speed", "Crumble Speed", "How fast the edge sweeps across the body.", 0.5, 2.0, 1.0, 0.05).unit("x"));
    private final SliderSetting dust = this.setting(new SliderSetting("disintegrate.dust", "Dust Amount", "How many specks the body turns into.", 0.25, 2.0, 1.0, 0.05).unit("x"));
    private final SliderSetting drift = this.setting(new SliderSetting("disintegrate.drift", "Drift", "How far the dust drifts away.", 0.0, 2.0, 1.0, 0.05).unit("x"));

    public DisintegrateStyle(KillEffectsModule module) {
        super(module, KillStyle.DISINTEGRATE, new ColorSetting("disintegrate.color", "Edge Glow", "Color of the burning edge and the embers.", -34257));
    }

    private float sweepSeconds(KillFx fx) {
        return 1.6f / this.sweepSpeed.getFloat() * (fx.crit ? 0.8f : 1.0f);
    }

    @Override
    public float seconds(KillFx fx) {
        return 0.35f + this.sweepSeconds(fx) + 1.0f;
    }

    private float edge(KillFx fx) {
        return fx.crit ? 0.12f : 0.08f;
    }

    @Override
    public void start(final KillFx fx) {
        final State s = new State();
        fx.data = s;
        switch (this.start.get()) {
            case TOP_DOWN: {
                s.sx = 0.0;
                s.sy = -1.0;
                s.sz = 0.0;
                s.from = -(fx.ctx.feetY + 2.05);
                s.length = 2.15;
                break;
            }
            case BOTTOM_UP: {
                s.sx = 0.0;
                s.sy = 1.0;
                s.sz = 0.0;
                s.from = fx.ctx.feetY - 0.1;
                s.length = 2.15;
                break;
            }
            default: {
                double l = Math.sqrt(fx.ctx.dirX * fx.ctx.dirX + fx.ctx.dirY * fx.ctx.dirY + fx.ctx.dirZ * fx.ctx.dirZ);
                s.sx = fx.ctx.dirX / l;
                s.sy = fx.ctx.dirY / l;
                s.sz = fx.ctx.dirZ / l;
                s.from = fx.ctx.impactX * s.sx + fx.ctx.impactY * s.sy + fx.ctx.impactZ * s.sz - 0.35;
                s.length = 1.25;
                break;
            }
        }
        final float edge = this.edge(fx);
        s.dust.sample(fx, fx.count(900.0f * this.dust.getFloat(), true), new SkinDust.Threshold(){

            @Override
            public float at(double x, double y, double z) {
                float sweep = Easing.clamp01((float)((x * s.sx + y * s.sy + z * s.sz - s.from) / s.length));
                float noise = DissolveShader.noiseAt(x - fx.ctx.body.pose.x, y - fx.ctx.body.pose.y, z - fx.ctx.body.pose.z);
                return DissolveShader.thresholdAt(sweep, noise, 0.5f, edge);
            }
        });
        AmbienceModule ambience = FuriahsVisuals.instance.getAmbience();
        if (fx.preview || ambience == null || !ambience.windAt(fx.ctx.midX(), fx.ctx.midY(), fx.ctx.midZ(), s.wind)) {
            s.wind[0] = (float)(fx.ctx.dirX * 1.2);
            s.wind[1] = 0.2f;
            s.wind[2] = (float)(fx.ctx.dirZ * 1.2);
        }
    }

    private float progress(KillFx fx) {
        return fx.phase(0.35f, 0.35f + this.sweepSeconds(fx));
    }

    @Override
    public void update(KillFx fx, float dt) {
        State s = (State)fx.data;
        SkinDust d = s.dust;
        float p = this.progress(fx);
        float drifts = this.drift.getFloat();
        boolean shader = DissolveShader.available();
        Rng rng = fx.rng;
        while (d.next < d.count && d.at[d.next] <= p) {
            int i;
            ++d.next;
            double x = fx.ctx.feetX + (double)d.x[i];
            double y = fx.ctx.feetY + (double)d.y[i];
            double z = fx.ctx.feetZ + (double)d.z[i];
            float vx = s.wind[0] * 0.45f * drifts + rng.signed() * 0.25f;
            float vy = s.wind[1] * 0.45f * drifts + (0.25f + rng.next() * 0.55f) * (0.5f + 0.5f * drifts);
            float vz = s.wind[2] * 0.45f * drifts + rng.signed() * 0.25f;
            fx.particles.spawn(12, x, y, z, vx, vy, vz, 1.1f + rng.next() * 0.9f, (0.03f + rng.next() * 0.025f) * fx.size).drag(0.7f).end(0.008f).color(d.color[i]).alpha(fx.opacity).fade(0.0f, 0.45f).spin(rng.next() * 6.3f, rng.signed() * 5.0f);
            float f = rng.next();
            float f2 = shader ? 0.07f : 0.2f;
            float f3 = fx.lod ? 0.5f : 1.0f;
            if (!(f < f2 * f3)) continue;
            fx.particles.spawn(7, x, y, z, vx * 0.6f, vy * 0.8f + 0.3f, vz * 0.6f, 0.5f + rng.next() * 0.5f, (0.04f + rng.next() * 0.03f) * fx.size).drag(1.2f).color(this.color, rng.next()).alpha(fx.opacity).hot(0.8f);
        }
    }

    @Override
    public void render(KillFx fx, FxFrame f) {
        State s = (State)fx.data;
        float p = this.progress(fx);
        if (p >= 1.0f) {
            return;
        }
        fx.look.tint = -4607318;
        fx.look.tintAmount = 0.25f * Easing.smoothstep(0.0f, 0.35f, fx.t);
        fx.look.glow = this.color.getColor(0.5f);
        fx.look.glowAmount = 0.18f * Easing.smoothstep(0.1f, 0.35f, fx.t) * (1.0f - Easing.smoothstep(0.0f, 0.15f, p)) * Math.max(0.3f, fx.glow);
        if (DissolveShader.available()) {
            fx.look.dissolve = p;
            fx.look.sweepX = s.sx;
            fx.look.sweepY = s.sy;
            fx.look.sweepZ = s.sz;
            fx.look.sweepFrom = s.from;
            fx.look.sweepLength = s.length;
            fx.look.dissolveNoise = 0.5f;
            fx.look.edgeColor = this.color.getColor(0.5f) | 0xFF000000;
            fx.look.edgeWidth = this.edge(fx);
        } else {
            fx.look.dissolve = -1.0f;
            fx.look.alpha = 1.0f - Easing.smoothstep(0.0f, 0.95f, p);
        }
        fx.drawBody(f);
        fx.look.alpha = 1.0f;
    }

    private static final class State {
        final SkinDust dust = new SkinDust(1400);
        double sx;
        double sy;
        double sz;
        double from;
        double length;
        final float[] wind = new float[3];

        private State() {
        }
    }

    static enum Start implements Displayable
    {
        HIT_POINT("Hit Point", "From where the killing blow landed"),
        TOP_DOWN("Top Down", "From the head down"),
        BOTTOM_UP("Bottom Up", "From the feet up");

        private final String displayName;
        private final String description;

        private Start(String displayName, String description) {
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


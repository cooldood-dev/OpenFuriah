/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.PoseSnapshot;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Silhouette;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class SoulAscendStyle
extends KillStyleBase {
    private final SliderSetting rise;
    private final SliderSetting riseSpeed;
    private final BooleanSetting halo;
    private final Silhouette.Look ghost = new Silhouette.Look();
    private final double[] point = new double[3];

    public SoulAscendStyle(KillEffectsModule module) {
        super(module, KillStyle.SOUL_ASCEND, new ColorSetting("soul.color", "Color", "Color of the soul, its halo and sparkles.", -6297601));
        this.rise = this.setting(new SliderSetting("soul.rise", "Rise Height", "How high the soul rises before it dissolves.", 1.5, 5.0, 3.0, 0.25).unit(" blocks"));
        this.riseSpeed = this.setting(new SliderSetting("soul.speed", "Rise Speed", "How fast it rises.", 0.5, 2.0, 1.0, 0.05).unit("x"));
        this.halo = this.setting(new BooleanSetting("soul.halo", "Halo", "A thin ring floating over the soul's head.", true));
    }

    private float riseSeconds() {
        return 2.2f / this.riseSpeed.getFloat();
    }

    @Override
    public float seconds(KillFx fx) {
        return 0.3f + this.riseSeconds() + 0.9f;
    }

    @Override
    public void start(KillFx fx) {
        State s = new State();
        s.pose.copy(fx.ctx.body.pose);
        s.pose.deathAngle = 0.0f;
        s.pose.limbSwingAmount = 0.0f;
        s.pose.swingProgress = 0.0f;
        s.pose.sneaking = false;
        s.pose.netHeadYaw = 0.0f;
        s.pose.headPitch = -8.0f;
        s.pose.heldItemRight = 0;
        fx.data = s;
    }

    @Override
    public void render(KillFx fx, FxFrame f) {
        float lift;
        State s = (State)fx.data;
        float t = fx.t;
        float a = fx.alpha();
        float up = Easing.inOutSine(Easing.clamp01((t - 0.3f) / this.riseSeconds()));
        double height = Math.min(fx.preview ? 1.6 : 1.0E9, (double)(this.rise.getFloat() * fx.size) * (fx.crit ? 1.25 : 1.0));
        float leave = Easing.clamp01((t - 0.3f - this.riseSeconds() * 0.85f) / 0.9f);
        fx.look.alpha = 1.0f - Easing.smoothstep(0.35f, 0.3f + this.riseSeconds() * 0.8f, t);
        fx.look.glow = this.color.getColor(0.3f);
        fx.look.glowAmount = 0.35f * (1.0f - Easing.smoothstep(0.2f, 1.2f, t)) * Easing.smoothstep(0.0f, 0.25f, t);
        fx.drawBody(f);
        fx.look.alpha = 1.0f;
        fx.look.glowAmount = 0.0f;
        RenderState.additive();
        double sway = Math.sin((double)t * 2.1) * 0.12 * (double)up;
        double swayZ = Math.sin((double)t * 1.6 + 1.0) * 0.07 * (double)up;
        double dy = height * (double)up;
        float emerge = Easing.smoothstep(0.05f, 0.45f, t);
        float ga = a * emerge * (1.0f - Easing.smoothstep(0.6f, 1.0f, leave));
        if (ga > 0.003f) {
            this.ghost.reset();
            this.ghost.color = this.color;
            this.ghost.alpha = ga;
            this.ghost.fill = 0.24f;
            this.ghost.rim = 0.75f;
            this.ghost.inflate = 0.35f;
            this.ghost.rimWidth = 0.9f;
            this.ghost.additive = true;
            this.ghost.shiftX = sway;
            this.ghost.shiftY = dy;
            this.ghost.shiftZ = swayZ;
            this.ghost.dissolve = leave > 0.0f ? leave * 1.1f : -1.0f;
            Silhouette.draw(s.pose, f.viewX, f.viewY, f.viewZ, this.ghost);
            float rate = leave > 0.0f ? 120.0f : 10.0f;
            s.sparkled = s.sparkled + rate * f.dt * (fx.lod ? 0.4f : 1.0f) * fx.intensity;
            while (s.sparkled >= 1.0f) {
                s.sparkled -= 1.0f;
                Silhouette.randomPoint(fx.rng.next(), fx.rng.next(), fx.rng.next(), this.point);
                fx.particles.spawn(5, this.point[0], this.point[1], this.point[2], fx.rng.signed() * 0.3f, 0.4f + fx.rng.next() * 0.6f, fx.rng.signed() * 0.3f, 0.7f + fx.rng.next() * 0.5f, (0.06f + fx.rng.next() * 0.05f) * fx.size).drag(0.8f).color(this.color, fx.rng.next()).alpha(fx.opacity).flags(2);
            }
        }
        if (this.halo.get() && ga > 0.01f) {
            double hx = f.rx(fx.ctx.feetX + sway);
            double hy = f.ry(fx.ctx.feetY + 2.15 + dy);
            double hz = f.rz(fx.ctx.feetZ + swayZ);
            float ha = ga * Easing.smoothstep(0.25f, 0.7f, t);
            double r = 0.3 * (double)fx.size;
            int c = this.color.getColor(0.9f);
            Vfx.flatRing(Textures.LINE_GLOW, hx, hy, hz, r, 0.16 * (double)fx.size, 48, SoulAscendStyle.alpha(c, 0.55f * ha));
            Vfx.flatRing(Textures.LINE_CORE, hx, hy, hz, r, 0.035 * (double)fx.size, 48, SoulAscendStyle.core(c, 0.95f * ha));
            Vfx.sprite(Textures.GLOW, hx, hy, hz, 0.9 * (double)fx.size, 0.0f, SoulAscendStyle.alpha(ColorUtil.core(c), 0.25f * ha * Math.max(0.3f, fx.glow)));
        }
        if ((lift = a * Easing.smoothstep(0.1f, 0.4f, t) * (1.0f - Easing.smoothstep(0.6f, 1.6f, t))) > 0.01f) {
            Vfx.sprite(Textures.GLOW, f.rx(fx.ctx.midX()), f.ry(fx.ctx.midY() + 0.3), f.rz(fx.ctx.midZ()), 2.2 * (double)fx.size, 0.0f, SoulAscendStyle.alpha(this.color.getColor(0.4f), 0.3f * lift * Math.max(0.3f, fx.glow)));
        }
    }

    private static final class State {
        final PoseSnapshot pose = new PoseSnapshot();
        float sparkled;

        private State() {
        }
    }
}


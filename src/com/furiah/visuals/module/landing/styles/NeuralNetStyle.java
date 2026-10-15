/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Procedural;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class NeuralNetStyle
extends LandingStyleBase {
    private static final int POINTS = 26;
    private static final int FORK_POINTS = 12;
    private static final float GROW_END = 0.55f;
    private static final float RETRACT_END = 0.86f;
    public final SliderSetting tendrils;
    public final SliderSetting length;
    public final SliderSetting wiggle;
    private final Rng rng = new Rng();

    public NeuralNetStyle(LandingImpactModule module) {
        super(module, LandingStyle.NEURAL_NET, 1.3f, 2.4f, new ColorSetting("neural.color", "Color", "Tendril glow (gradient: a different mix per tendril).", -12717313));
        this.tendrils = this.setting(new SliderSetting("neural.tendrils", "Tendrils", "How many tendrils crawl out.", 8.0, 14.0, 11.0, 1.0));
        this.length = this.setting(new SliderSetting("neural.length", "Length", "How far they reach.", 1.0, 3.0, 2.0, 0.05).unit(" blocks"));
        this.wiggle = this.setting(new SliderSetting("neural.wiggle", "Wiggle", "How much they wriggle.", 0.0, 2.0, 1.0, 0.05).unit("x"));
    }

    private int count(LandingFx fx) {
        return this.tendrils.getInt();
    }

    private double angle(LandingFx fx, int i, int n) {
        return Math.PI * 2 * ((double)i + 0.35 * (double)fx.srand(i * 3 + 1)) / (double)n;
    }

    private void path(LandingFx fx, int i, int n, int offset) {
        double step = this.length.get() * (double)fx.size / 25.0 * (0.8 + 0.4 * (double)fx.rand(i * 3 + 2));
        Procedural.tendril(offset, 26, fx.x(), fx.y(), fx.z(), this.angle(fx, i, n), step, 0.95f * this.wiggle.getFloat(), 1.3f, fx.seed + i * 101);
    }

    @Override
    public void start(LandingFx fx) {
        if (fx.lod) {
            return;
        }
        this.rng.seed(fx.seed);
        int n = this.count(fx);
        for (int i = 0; i < n; ++i) {
            this.path(fx, i, n, 0);
            int sparks = fx.count(4.0f);
            for (int s = 0; s < sparks; ++s) {
                float along = 0.3f + 0.7f * this.rng.next();
                int idx = Math.min(25, (int)(along * 25.0f));
                double x = Vfx.X[idx];
                double z = Vfx.Z[idx];
                double dx = x - fx.x();
                double dz = z - fx.z();
                double dl = Math.max(1.0E-4, Math.sqrt(dx * dx + dz * dz));
                float out = this.rng.range(0.8f, 1.8f) * (float)Math.sqrt(fx.size);
                float when = 0.55f + 0.31f * (float)Math.pow(along, 1.4);
                fx.particles.spawn(7, x, fx.ground.at(x, z) + 0.06, z, (float)(dx / dl * (double)out), this.rng.range(0.3f, 0.9f), (float)(dz / dl * (double)out), fx.seconds(this.rng.range(0.45f, 0.65f)), this.rng.range(0.045f, 0.07f) * fx.size).gravity(3.0f).drag(2.6f).color(this.color, (float)i / (float)Math.max(1, n - 1)).alpha(fx.opacity).flags(2).sway(0.0f, this.rng.next()).delay(fx.life * when).ground(fx.y() + 0.04, 0, 0.3f);
            }
        }
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        float p = fx.progress();
        float a = fx.alpha();
        int n = this.count(fx);
        float flash = 1.0f - Easing.smoothstep(0.0f, 0.14f, p);
        if (flash > 0.003f) {
            double x = f.rx(fx.x());
            double y = f.ry(fx.y() + 0.15);
            double z = f.rz(fx.z());
            int c = this.color.getColor(0.5f);
            RenderState.translucent(false);
            Vfx.sprite(Textures.FLARE, x, y, z, 1.2 * (double)fx.size * (double)(1.2f - 0.2f * flash), 0.3f, NeuralNetStyle.alpha(c, 0.7f * flash * a));
            RenderState.additive();
            Vfx.sprite(Textures.GLOW, x, y, z, 1.6 * (double)fx.size, 0.0f, NeuralNetStyle.alpha(c, 0.5f * flash * a));
            if (this.color.getEffectiveMode() == ColorSetting.Mode.CHROMA) {
                for (int k = 0; k < 8; ++k) {
                    double ang = Math.PI * 2 * (double)k / 8.0 + 0.2;
                    double len = (0.5 + 0.3 * (double)(k % 2)) * (double)fx.size * (double)(1.2f - 0.2f * flash);
                    int rc = this.color.getColor((float)k / 8.0f * 4.0f);
                    Vfx.line(Textures.LINE_GLOW, x, y, z, x + Math.cos(ang) * len, y + 0.05, z + Math.sin(ang) * len, 0.07 * (double)fx.size, NeuralNetStyle.alpha(rc, flash * a), rc & 0xFFFFFF);
                }
            }
            Vfx.sprite(Textures.FLARE, x, y, z, 0.8 * (double)fx.size * (double)(1.2f - 0.2f * flash), 0.3f, NeuralNetStyle.alpha(Neon.tint(c), flash * a));
        }
        float grow = Easing.outCubic(Easing.clamp01((p - 0.04f) / 0.51f));
        float retract = Easing.inQuad(Easing.clamp01((p - 0.55f) / 0.31f));
        if (grow <= 0.0f || retract >= 1.0f) {
            return;
        }
        RenderState.decal(true);
        int offset = 0;
        for (int i = 0; i < n; ++i) {
            offset = this.addTendril(fx, f, i, n, (float)i / (float)Math.max(1, n - 1), grow, retract, a, offset);
        }
        Neon.flush();
        RenderState.decal(false);
    }

    private int addTendril(LandingFx fx, FxFrame f, int i, int n, float t, float grow, float retract, float a, int offset) {
        this.path(fx, i, n, offset);
        int head = Math.max(1, Math.round(grow * 25.0f));
        int tail = Math.round(retract * 25.0f);
        int c = this.color.getColor(t);
        double baseW = 0.095 * Math.sqrt(fx.size);
        int from = 7 + (int)(fx.rand(i * 5 + 7) * 8.0f);
        double rootX = Vfx.X[offset + from];
        double rootZ = Vfx.Z[offset + from];
        int count = NeuralNetStyle.fill(offset, tail, head, c, baseW, a);
        if (count >= 2) {
            Ground.toRender(f, fx.ground, offset + tail, count);
            Neon.addFlat(offset + tail, count);
        }
        int next = offset + 26;
        if (head > from + 1 && tail < from) {
            double dir = this.angle(fx, i, n) + (fx.rand(i * 5 + 9) < 0.5f ? -0.7 : 0.7);
            double step = this.length.get() * (double)fx.size / 25.0 * 0.8;
            int forkLen = Math.max(2, Math.round((float)(head - from) / (float)(25 - from) * 12.0f));
            Procedural.tendril(next, forkLen, rootX, fx.y(), rootZ, dir, step, 0.8f * this.wiggle.getFloat(), 1.6f, fx.seed + i * 211);
            int fc = NeuralNetStyle.fill(next, 0, forkLen - 1, c, baseW * 0.6, a * 0.85f);
            if (fc >= 2) {
                Ground.toRender(f, fx.ground, next, fc);
                Neon.addFlat(next, fc);
            }
            next += 12;
        }
        return next;
    }

    private static int fill(int offset, int tail, int head, int c, double baseW, float a) {
        for (int k = tail; k <= head; ++k) {
            float s = (float)k / (float)Math.max(1, head);
            float taper = 1.0f - 0.7f * s;
            float tipGlow = 1.0f + 0.5f * (float)Math.exp((double)(-(head - k)) * 0.6);
            Vfx.W[offset + k] = (float)(baseW * (double)taper);
            Vfx.C[offset + k] = ColorUtil.mulAlpha(c, Math.min(1.0f, a * tipGlow));
        }
        return head - tail + 1;
    }
}


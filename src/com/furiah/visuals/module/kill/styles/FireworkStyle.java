/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.module.kill.SkinDust;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class FireworkStyle
extends KillStyleBase {
    private static final float LAUNCH = 0.85f;
    private final SliderSetting height;
    private final SliderSetting burstSize;
    private final ModeSetting<Shape> shape;
    private final BooleanSetting trail;
    private final double[] flat = new double[2];

    public FireworkStyle(KillEffectsModule module) {
        super(module, KillStyle.FIREWORK, new ColorSetting("firework.color", "Color", "Colors of the burst (a gradient spreads over it).", -41054));
        this.height = this.setting(new SliderSetting("firework.height", "Height", "How high the body flies before it bursts.", 2.0, 20.0, 3.0, 0.5).unit(" blocks"));
        this.burstSize = this.setting(new SliderSetting("firework.size", "Burst Size", "How big the burst is.", 0.5, 2.0, 1.0, 0.05).unit("x"));
        this.shape = this.setting(new ModeSetting<Shape>("firework.shape", "Burst Shape", "The shape of the burst.", Shape.class, Shape.SPHERE).style(ModeSetting.Style.CHIPS));
        this.trail = this.setting(new BooleanSetting("firework.trail", "Trails", "Every spark leaves a streak of light.", true));
    }

    @Override
    public float seconds(KillFx fx) {
        return 2.65f;
    }

    @Override
    public void start(KillFx fx) {
        State s = new State();
        fx.data = s;
        s.skin.sample(fx, 36, null);
    }

    private double rise(KillFx fx) {
        float u = Easing.clamp01(fx.t / 0.85f);
        return (fx.preview ? 1.4 : (double)this.height.getFloat()) * (double)u * (double)u * (fx.crit ? 1.15 : 1.0);
    }

    @Override
    public void update(KillFx fx, float dt) {
        State s = (State)fx.data;
        Rng rng = fx.rng;
        double y = fx.ctx.feetY + this.rise(fx);
        if (!s.burst && fx.t < 0.85f) {
            s.trailed = s.trailed + dt * 140.0f * (fx.lod ? 0.4f : 1.0f);
            while (s.trailed >= 1.0f) {
                s.trailed -= 1.0f;
                fx.particles.spawn(rng.next() < 0.3f ? 5 : 1, fx.ctx.feetX + (double)rng.signed() * 0.15, y, fx.ctx.feetZ + (double)rng.signed() * 0.15, rng.signed() * 0.8f, -1.5f - rng.next() * 2.0f, rng.signed() * 0.8f, 0.4f + rng.next() * 0.5f, (0.05f + rng.next() * 0.04f) * fx.size).gravity(3.0f).drag(1.5f).color(ColorUtil.lerp(-5720, this.color.getColor(rng.next()), rng.next() * 0.6f)).alpha(fx.opacity).hot(0.9f).flags(2);
            }
        }
        if (!s.burst && fx.t >= 0.85f) {
            s.burst = true;
            this.burst(fx, s, fx.ctx.feetX, fx.ctx.feetY + this.rise(fx) + 1.0, fx.ctx.feetZ);
        }
    }

    private void burst(KillFx fx, State s, double x, double y, double z) {
        double e;
        double a;
        int i;
        Rng rng = fx.rng;
        float k = this.burstSize.getFloat() * fx.size * (fx.crit ? 1.3f : 1.0f) * (fx.preview ? 0.4f : 1.0f);
        int n = fx.count(170.0f * this.burstSize.getFloat(), true);
        double rx = Vfx.camera().rightX;
        double ry = Vfx.camera().rightY;
        double rz = Vfx.camera().rightZ;
        double ux = Vfx.camera().upX;
        double uy = Vfx.camera().upY;
        double uz = Vfx.camera().upZ;
        boolean trails = this.trail.get() && !fx.lod;
        for (i = 0; i < n; ++i) {
            double dz;
            double dy;
            double dx;
            float u = (float)i / (float)n;
            Shape sh = this.shape.get();
            if (sh == Shape.SPHERE) {
                double yy = 1.0 - 2.0 * ((double)i + 0.5) / (double)n;
                double r = Math.sqrt(1.0 - yy * yy);
                double a2 = (double)i * 2.39996;
                dx = Math.cos(a2) * r;
                dy = yy;
                dz = Math.sin(a2) * r;
            } else {
                double[] p = this.flat(sh, u, rng);
                dx = rx * p[0] + ux * p[1];
                dy = ry * p[0] + uy * p[1];
                dz = rz * p[0] + uz * p[1];
                double fx2 = uy * rz - uz * ry;
                double fy2 = uz * rx - ux * rz;
                double fz2 = ux * ry - uy * rx;
                double d = (double)rng.signed() * 0.12;
                dx += fx2 * d;
                dy += fy2 * d;
                dz += fz2 * d;
            }
            float speed = 9.0f * k * (0.92f + rng.next() * 0.16f);
            int kind = trails ? 2 : 1;
            fx.particles.spawn(kind, x, y, z, (float)dx * speed, (float)dy * speed, (float)dz * speed, 1.3f + rng.next() * 0.5f, (trails ? 0.06f : 0.09f) * fx.size).gravity(2.2f).drag(2.3f).color(this.color, u).alpha(fx.opacity).hot(0.8f).fade(0.0f, 0.6f).flags(2);
        }
        for (i = 0; i < s.skin.count && !fx.lod; ++i) {
            a = (double)rng.next() * 6.2832;
            e = (double)rng.signed() * 1.4;
            float sp = (3.0f + rng.next() * 3.0f) * k;
            fx.particles.spawn(10, x, y, z, (float)(Math.cos(a) * Math.cos(e)) * sp, (float)Math.sin(e) * sp, (float)(Math.sin(a) * Math.cos(e)) * sp, 1.0f + rng.next() * 0.6f, 0.07f * fx.size).gravity(6.0f).drag(1.4f).color(s.skin.color[i]).alpha(fx.opacity).hot(0.2f).spin(rng.next() * 6.0f, rng.signed() * 8.0f).axis(rng.signed(), rng.signed(), rng.signed()).end(0.02f);
        }
        for (i = 0; i < fx.count(24.0f, false) && !fx.lod; ++i) {
            a = (double)rng.next() * 6.2832;
            e = (double)rng.signed() * 1.4;
            double r = (double)((2.0f + rng.next() * 2.5f) * k) * 0.55;
            fx.particles.spawn(5, x + Math.cos(a) * Math.cos(e) * r, y + Math.sin(e) * r, z + Math.sin(a) * Math.cos(e) * r, 0.0f, -0.3f, 0.0f, 0.35f, 0.12f * fx.size).delay(0.45f + rng.next() * 0.6f).color(-3128).alpha(fx.opacity).flags(2);
        }
    }

    private double[] flat(Shape sh, float u, Rng rng) {
        double t = (double)u * Math.PI * 2.0;
        switch (sh) {
            case RING: {
                this.flat[0] = Math.cos(t);
                this.flat[1] = Math.sin(t);
                break;
            }
            case STAR: {
                double seg = u * 10.0f;
                int i = (int)seg;
                double f = seg - (double)i;
                double a0 = 1.5707963267948966 + (double)i * Math.PI / 5.0;
                double a1 = 1.5707963267948966 + (double)(i + 1) * Math.PI / 5.0;
                double r0 = i % 2 == 0 ? 1.0 : 0.42;
                double r1 = i % 2 == 0 ? 0.42 : 1.0;
                this.flat[0] = Math.cos(a0) * r0 + (Math.cos(a1) * r1 - Math.cos(a0) * r0) * f;
                this.flat[1] = Math.sin(a0) * r0 + (Math.sin(a1) * r1 - Math.sin(a0) * r0) * f;
                break;
            }
            case HEART: {
                double hx = 16.0 * Math.pow(Math.sin(t), 3.0);
                double hy = 13.0 * Math.cos(t) - 5.0 * Math.cos(2.0 * t) - 2.0 * Math.cos(3.0 * t) - Math.cos(4.0 * t);
                this.flat[0] = hx / 17.0;
                this.flat[1] = hy / 17.0 + 0.1;
                break;
            }
            case SKULL: {
                if (u < 0.5f) {
                    double a = Math.PI * (-0.2 + 1.4 * ((double)u / 0.5));
                    this.flat[0] = Math.cos(a) * 0.95;
                    this.flat[1] = Math.sin(a) * 0.95 + 0.15;
                    break;
                }
                if (u < 0.66f) {
                    double v = (u - 0.5f) / 0.16f;
                    double[] jaw = new double[]{-0.62, -0.45, -0.42, -0.95, 0.42, -0.95, 0.62, -0.45};
                    int seg = Math.min(2, (int)(v * 3.0));
                    double f = v * 3.0 - (double)seg;
                    this.flat[0] = jaw[seg * 2] + (jaw[seg * 2 + 2] - jaw[seg * 2]) * f;
                    this.flat[1] = jaw[seg * 2 + 1] + (jaw[seg * 2 + 3] - jaw[seg * 2 + 1]) * f;
                    break;
                }
                if (u < 0.9f) {
                    double v = (u - 0.66f) / 0.24f;
                    boolean left = v < 0.5;
                    double a = (left ? v * 2.0 : v * 2.0 - 1.0) * Math.PI * 2.0;
                    this.flat[0] = (left ? -0.36 : 0.36) + Math.cos(a) * 0.22;
                    this.flat[1] = 0.05 + Math.sin(a) * 0.24;
                    break;
                }
                double v = (u - 0.9f) / 0.1f;
                double[] nose = new double[]{0.0, -0.18, -0.12, -0.42, 0.12, -0.42, 0.0, -0.18};
                int seg = Math.min(2, (int)(v * 3.0));
                double f = v * 3.0 - (double)seg;
                this.flat[0] = nose[seg * 2] + (nose[seg * 2 + 2] - nose[seg * 2]) * f;
                this.flat[1] = nose[seg * 2 + 1] + (nose[seg * 2 + 3] - nose[seg * 2 + 1]) * f;
                break;
            }
            default: {
                this.flat[0] = Math.cos(t);
                this.flat[1] = Math.sin(t);
            }
        }
        return this.flat;
    }

    @Override
    public void render(KillFx fx, FxFrame f) {
        State s = (State)fx.data;
        float a = fx.alpha();
        if (!s.burst) {
            double lift = this.rise(fx);
            float turn = fx.t * 4.0f;
            double c = Math.cos(turn);
            double sn = Math.sin(turn);
            for (int i = 0; i < 6; ++i) {
                BodyProxy.Part p = fx.parts[i];
                BodyProxy.Part r = fx.rest[i];
                p.copy(r);
                double ox = r.x - fx.ctx.feetX;
                double oz = r.z - fx.ctx.feetZ;
                p.x = fx.ctx.feetX + ox * c - oz * sn;
                p.z = fx.ctx.feetZ + ox * sn + oz * c;
                p.y = r.y + lift;
                for (int row = 0; row < 3; ++row) {
                    double r0 = r.r[row];
                    double r2 = r.r[6 + row];
                    p.r[row] = r0 * c - r2 * sn;
                    p.r[6 + row] = r0 * sn + r2 * c;
                }
            }
            fx.look.glow = this.color.getColor(0.5f);
            fx.look.glowAmount = 0.6f * Easing.smoothstep(0.2f, 0.85f, fx.t);
            fx.drawBody(f);
            fx.look.glowAmount = 0.0f;
            double y = f.ry(fx.ctx.feetY + lift);
            Vfx.sprite(Textures.GLOW, f.rx(fx.ctx.feetX), y, f.rz(fx.ctx.feetZ), 1.1 * (double)fx.size, 0.0f, FireworkStyle.alpha(-11654, 0.7f * a * Math.max(0.4f, fx.glow)));
            Vfx.sprite(Textures.SPARK, f.rx(fx.ctx.feetX), y, f.rz(fx.ctx.feetZ), 0.5 * (double)fx.size, 0.0f, FireworkStyle.alpha(-1, 0.9f * a));
            return;
        }
        float ft = (fx.t - 0.85f) / 0.4f;
        if (ft < 1.0f) {
            double y = f.ry(fx.ctx.feetY + this.rise(fx) + 1.0);
            float fl = 1.0f - ft;
            Vfx.sprite(Textures.GLOW, f.rx(fx.ctx.feetX), y, f.rz(fx.ctx.feetZ), 6.0 * (double)this.burstSize.getFloat() * (double)fx.size, 0.0f, FireworkStyle.alpha(this.color.getColor(0.5f), 0.7f * a * fl * fl * Math.max(0.4f, fx.glow)));
            Vfx.sprite(Textures.FLARE, f.rx(fx.ctx.feetX), y, f.rz(fx.ctx.feetZ), 2.5 * (double)fx.size, ft, FireworkStyle.core(this.color.getColor(0.5f), a * fl));
        }
    }

    private static final class State {
        boolean burst;
        float trailed;
        final SkinDust skin = new SkinDust(48);

        private State() {
        }
    }

    static enum Shape implements Displayable
    {
        SPHERE("Sphere", "A round burst"),
        RING("Ring", "A ring facing you"),
        STAR("Star", "A five-pointed star"),
        HEART("Heart", "A heart"),
        SKULL("Skull", "A skull");

        private final String displayName;
        private final String description;

        private Shape(String displayName, String description) {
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


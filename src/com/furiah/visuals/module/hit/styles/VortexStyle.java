/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class VortexStyle
extends HitStyleBase {
    private static final int ARM_POINTS = 18;
    private static final int RIM_POINTS = 56;
    private static final int INNER_OFFSET = 144;
    private static final int RIM_OFFSET = 216;
    public final SliderSetting arms = this.setting(new SliderSetting("vortex.arms", "Arms", "How many spiral arms.", 5.0, 8.0, 6.0, 1.0));
    public final SliderSetting spin = this.setting(new SliderSetting("vortex.spin", "Spin", "How fast it turns.", 0.5, 2.0, 1.0, 0.05).unit("x"));
    public final BooleanSetting rays = this.setting(new BooleanSetting("vortex.rays", "Light Rays", "Soft wedges of light fanning out behind the target.", true));

    public VortexStyle(HitEffectModule module) {
        super(module, HitStyle.VORTEX, 0.5f, new ColorSetting("vortex.color", "Color", "Arms, rim and glow (gradient: centre to edge).", -6595329));
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        float flash;
        float p = fx.progress();
        float a = fx.alpha();
        if (a <= 0.003f) {
            return;
        }
        Basis b = fx.basis;
        float size = fx.size * (fx.crit ? 1.25f : 1.0f);
        double maxR = 0.95 * (double)size;
        double r = p < 0.12f ? maxR * 0.35 * (double)Math.max(0.0f, Easing.outBack(p / 0.12f, 2.2f)) : (p < 0.58f ? maxR * (0.35 + 0.65 * (double)Easing.outCubic((p - 0.12f) / 0.46f)) : maxR * (1.0 - (double)Easing.inCubic(Easing.clamp01((p - 0.58f) / 0.32f))));
        double t = fx.styleTime();
        int dir = fx.hit.side;
        double angle = (double)dir * this.spin.get() * (13.0 * t + 22.0 * t * t);
        double twist = 1.7 + 3.4 * (double)Easing.smoothstep(0.55f, 0.92f, p);
        double cx = fx.ix() - b.fx * 0.06;
        double cy = fx.iy() - b.fy * 0.06;
        double cz = fx.iz() - b.fz * 0.06;
        float live = 1.0f - Easing.smoothstep(0.86f, 0.93f, p);
        if (this.rays.get() && !fx.lod) {
            this.drawRays(fx, f, p, a, size);
        }
        if (r > 0.005 && live > 0.0f) {
            float la = a * live;
            RenderState.translucent(false);
            Vfx.sprite(Textures.GLOW, f.rx(cx), f.ry(cy), f.rz(cz), r * 1.9, 0.0f, ColorUtil.withAlpha(ColorUtil.shade(this.color.getColor(0.0f), 0.12f), 0.62f * la));
            RenderState.additive();
            Vfx.sprite(Textures.GLOW, f.rx(cx), f.ry(cy), f.rz(cz), r * 3.0, 0.0f, VortexStyle.alpha(this.color.getColor(0.2f), 0.22f * la));
            int n = this.arms.getInt();
            this.spiral(f, b, cx, cy, cz, r, angle, twist, dir, n, 0.075 * (double)size, la, 0);
            if (fx.crit) {
                this.spiral(f, b, cx, cy, cz, r * 0.55, -angle * 1.3, twist * 0.8, -dir, 4, 0.055 * (double)size, la, 144);
            }
            this.rim(f, b, cx, cy, cz, r, angle, la, size);
            Neon.flush();
            this.flakes(fx, f, b, cx, cy, cz, r, angle, la);
        }
        if ((flash = Easing.smoothstep(0.84f, 0.9f, p) * (1.0f - Easing.smoothstep(0.9f, 1.0f, p))) > 0.003f) {
            int c = this.color.getColor(0.5f);
            RenderState.translucent(false);
            Vfx.sprite(Textures.FLARE, f.rx(cx), f.ry(cy), f.rz(cz), 1.1 * (double)size * (double)(0.6f + 0.4f * flash), (float)angle, VortexStyle.alpha(c, 0.7f * flash * a));
            RenderState.additive();
            Vfx.sprite(Textures.GLOW, f.rx(cx), f.ry(cy), f.rz(cz), 1.3 * (double)size, 0.0f, VortexStyle.alpha(c, 0.6f * flash * a));
            Vfx.sprite(Textures.FLARE, f.rx(cx), f.ry(cy), f.rz(cz), 0.8 * (double)size * (double)(0.6f + 0.4f * flash), (float)angle, VortexStyle.core(c, flash * a));
        }
    }

    private void spiral(FxFrame f, Basis b, double cx, double cy, double cz, double r, double angle, double twist, int dir, int n, double width, float a, int offset) {
        for (int arm = 0; arm < n; ++arm) {
            double base = Math.PI * 2 * (double)arm / (double)n + angle;
            int o = offset + arm * 18;
            for (int k = 0; k < 18; ++k) {
                float s = (float)k / 17.0f;
                double rho = r * (0.1 + 0.9 * (double)s);
                double phi = base - (double)dir * twist * (double)s;
                double lx = Math.cos(phi) * rho;
                double ly = Math.sin(phi) * rho;
                Vfx.X[o + k] = f.rx(cx + b.rx * lx + b.ux * ly);
                Vfx.Y[o + k] = f.ry(cy + b.ry * lx + b.uy * ly);
                Vfx.Z[o + k] = f.rz(cz + b.rz * lx + b.uz * ly);
                float taper = (float)Math.pow(Math.sin(Math.PI * (double)s), 0.8);
                Vfx.W[o + k] = (float)(width * (0.25 + 0.75 * (double)taper));
                Vfx.C[o + k] = VortexStyle.alpha(this.color.getColor(s), a * (0.25f + 0.75f * taper));
            }
            Neon.add(o, 18, false);
        }
    }

    private void rim(FxFrame f, Basis b, double cx, double cy, double cz, double r, double angle, float a, float size) {
        for (int k = 0; k < 56; ++k) {
            double phi = Math.PI * 2 * (double)k / 56.0;
            double lx = Math.cos(phi) * r;
            double ly = Math.sin(phi) * r;
            int o = 216 + k;
            Vfx.X[o] = f.rx(cx + b.rx * lx + b.ux * ly);
            Vfx.Y[o] = f.ry(cy + b.ry * lx + b.uy * ly);
            Vfx.Z[o] = f.rz(cz + b.rz * lx + b.uz * ly);
            float wave = 0.55f + 0.45f * (float)Math.sin(phi * 3.0 + angle * 1.5);
            Vfx.W[o] = (float)(0.05 * (double)size);
            Vfx.C[o] = VortexStyle.alpha(this.color.getColor(VortexStyle.loop((float)k / 56.0f * 0.5f + 0.5f)), a * wave);
        }
        Neon.add(216, 56, true);
    }

    private void flakes(HitFx fx, FxFrame f, Basis b, double cx, double cy, double cz, double r, double angle, float a) {
        for (int pass = 0; pass < 2; ++pass) {
            for (int k = 0; k < 9; ++k) {
                float appear = Easing.smoothstep(0.06f + fx.rand(k) * 0.1f, 0.2f + fx.rand(k) * 0.1f, fx.progress());
                if (appear <= 0.0f) continue;
                double phi = Math.PI * 2 * (double)fx.rand(k + 20) + angle * (1.1 + 0.4 * (double)fx.rand(k + 40));
                double rho = r * (1.05 + 0.4 * (double)fx.rand(k + 60));
                double lx = Math.cos(phi) * rho;
                double ly = Math.sin(phi) * rho;
                double px = cx + b.rx * lx + b.ux * ly;
                double py = cy + b.ry * lx + b.uy * ly;
                double pz = cz + b.rz * lx + b.uz * ly;
                float s = (0.035f + 0.03f * fx.rand(k + 80)) * fx.size;
                int c = this.color.getColor(fx.rand(k + 90));
                if (pass == 0) {
                    Vfx.sprite(Textures.GLOW, f.rx(px), f.ry(py), f.rz(pz), s * 3.5f, 0.0f, VortexStyle.alpha(c, 0.35f * a * appear));
                    continue;
                }
                Vfx.sprite(Textures.SPARK, f.rx(px), f.ry(py), f.rz(pz), s, 0.0f, VortexStyle.alpha(Neon.tint(c), a * appear));
            }
        }
    }

    private void drawRays(HitFx fx, FxFrame f, float p, float a, float size) {
        float ra = Easing.smoothstep(0.0f, 0.06f, p) * (1.0f - Easing.smoothstep(0.14f, 0.62f, p));
        if (ra <= 0.003f) {
            return;
        }
        Basis b = fx.basis;
        double ox = fx.cx() + b.fx * (double)fx.hit.width * 0.35;
        double oy = fx.cy() + b.fy * (double)fx.hit.width * 0.35;
        double oz = fx.cz() + b.fz * (double)fx.hit.width * 0.35;
        float grow = Easing.outCubic(Easing.clamp01(p / 0.3f));
        int count = 6 + Math.round(4.0f * fx.rand(500));
        for (int pass = 0; pass < 2; ++pass) {
            if (pass == 0) {
                RenderState.translucent(false);
            } else {
                RenderState.additive();
            }
            for (int k = 0; k < count; ++k) {
                double phi = Math.PI * 2 * ((double)k + 0.5 * (double)fx.rand(k + 510)) / (double)count;
                double spread = 0.8 + 0.4 * (double)fx.rand(k + 520);
                double dx = b.fx * 0.6 + (b.rx * Math.cos(phi) + b.ux * Math.sin(phi)) * spread;
                double dy = b.fy * 0.6 + (b.ry * Math.cos(phi) + b.uy * Math.sin(phi)) * spread;
                double dz = b.fz * 0.6 + (b.rz * Math.cos(phi) + b.uz * Math.sin(phi)) * spread;
                double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double length = (1.3 + 0.9 * (double)fx.rand(k + 530)) * (double)size * (double)grow;
                int c = this.color.getColor(0.3f + 0.7f * fx.rand(k + 540));
                VortexStyle.wedge(f, ox, oy, oz, dx / len, dy / len, dz / len, length, 0.03 * (double)size, 0.45 * length, pass == 0 ? VortexStyle.alpha(c, 0.3f * ra * a) : VortexStyle.alpha(Neon.tint(c), 0.3f * ra * a));
            }
        }
    }

    static void wedge(FxFrame f, double ox, double oy, double oz, double dx, double dy, double dz, double length, double baseWidth, double endWidth, int color) {
        double sz;
        double ex;
        double mx;
        double sy;
        double ey;
        double my;
        double ez;
        Camera cam = Vfx.camera();
        double bx = f.rx(ox);
        double by = f.ry(oy);
        double bz = f.rz(oz);
        double mz = (bz + (ez = bz + dz * length)) * 0.5 - cam.posZ;
        double sx = dy * mz - dz * (my = (by + (ey = by + dy * length)) * 0.5 - cam.posY);
        double sl = Math.sqrt(sx * sx + (sy = dz * (mx = (bx + (ex = bx + dx * length)) * 0.5 - cam.posX) - dx * mz) * sy + (sz = dx * my - dy * mx) * sz);
        if (sl < 1.0E-9) {
            return;
        }
        double h0 = baseWidth * 0.5;
        double h1 = endWidth * 0.5;
        Vfx.quadUV(Textures.RAY, bx - (sx /= sl) * h0, by - (sy /= sl) * h0, bz - (sz /= sl) * h0, 0.0, 0.0, color, bx + sx * h0, by + sy * h0, bz + sz * h0, 1.0, 0.0, color, ex + sx * h1, ey + sy * h1, ez + sz * h1, 1.0, 1.0, color, ex - sx * h1, ey - sy * h1, ez - sz * h1, 0.0, 1.0, color);
    }
}


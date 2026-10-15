/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.fx.trail.TrailShape;
import com.furiah.visuals.fx.trail.TrailStrip;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;

public final class HelixStyle
extends TrailStyleBase {
    public final SliderSetting strands = this.setting(new SliderSetting("helix.strands", "Strands", "How many orbs circle you, each drawing a strand.", 1.0, 4.0, 2.0, 1.0));
    public final SliderSetting radius = this.setting(new SliderSetting("helix.radius", "Radius", "How far from the path the strands turn.", 0.3, 1.2, 0.6, 0.05).unit(" blocks"));
    public final SliderSetting spin = this.setting(new SliderSetting("helix.spin", "Spin Speed", "How fast the orbs circle (turns a second).", 0.2, 3.0, 1.0, 0.1).unit("/s"));
    public final SliderSetting orbSize = this.setting(new SliderSetting("helix.orbSize", "Orb Size", "How big the orbs are.", 0.05, 0.4, 0.14, 0.01).unit(" blocks"));
    public final BooleanSetting rungs = this.setting(new BooleanSetting("helix.rungs", "Rungs", "Thin lines join the strands, like the rungs of a DNA ladder.", false));
    private static final double[] BX = new double[1024];
    private static final double[] BY = new double[1024];
    private static final double[] BZ = new double[1024];
    private static final float[] BW = new float[1024];
    private static final float[] PHASE = new float[1024];
    private static final double[] SX = new double[1024];
    private static final double[] SY = new double[1024];
    private static final double[] SZ = new double[1024];
    private static final double[] UX = new double[1024];
    private static final double[] UY = new double[1024];
    private static final double[] UZ = new double[1024];

    public HelixStyle(TrailsModule module) {
        super(module, TrailStyle.HELIX, HelixStyle.spec().color("Strands", -8587832).size(0.02, 0.3, 0.07, 0.01).taper(40.0).anchor(TrailAnchor.WAIST, false));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.radius);
        out.add(this.orbSize);
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        TrailShape s = p.shape;
        int count = this.strands.getInt();
        double r = (double)this.radius.getFloat() * Math.sqrt(p.widthScale);
        double turnsPerSecond = this.spin.getFloat();
        float glowAmount = this.glow.getFloat() / 100.0f;
        for (int k = 0; k < s.runs; ++k) {
            int n = this.fill(p, f, k, this.size.getFloat(), -1.0f, 0.0f);
            if (n < 2) continue;
            HelixStyle.frames(s, k, n, f.now, turnsPerSecond);
            for (int st = 0; st < count; ++st) {
                double offset = Math.PI * 2 * (double)st / (double)count;
                HelixStyle.place(n, r, offset);
                if (st > 0) {
                    this.recolor(p, f, k, n, (float)st * 0.22f);
                }
                TrailStrip.sides(0, n, 0, f.cam.posX, f.cam.posY, f.cam.posZ, 0.0f, null, 0);
                RenderState.translucent(false);
                TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.3f, 0.0, 0.5f);
                RenderState.additive();
                TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.6f + 2.6f * glowAmount, 0.0, 0.5f * glowAmount);
                for (int j = 0; j < n; ++j) {
                    int c = Vfx.C[j];
                    Vfx.C[j] = c & 0xFF000000 | ColorUtil.core(c) & 0xFFFFFF;
                }
                TrailStrip.draw(Textures.LINE_CORE, 0, n, 0.45f, 0.0, 0.85f);
            }
            if (!this.rungs.get() || count < 2) continue;
            this.drawRungs(p, f, s, k, n, r, count);
        }
        if (!p.ghost && p.style.head > 0.004f) {
            this.orbs(p, f, r, count, turnsPerSecond);
        }
    }

    private static void frames(TrailShape s, int k, int n, double now, double turnsPerSecond) {
        int from = s.runStart[k];
        double lx = 1.0;
        double ly = 0.0;
        double lz = 0.0;
        for (int j = 0; j < n; ++j) {
            double tz;
            double ty;
            HelixStyle.BX[j] = Vfx.X[j];
            HelixStyle.BY[j] = Vfx.Y[j];
            HelixStyle.BZ[j] = Vfx.Z[j];
            HelixStyle.BW[j] = Vfx.W[j];
            int a = Math.max(0, j - 1);
            int b = Math.min(n - 1, j + 1);
            double tx = Vfx.X[b] - Vfx.X[a];
            double tl = Math.sqrt(tx * tx + (ty = Vfx.Y[b] - Vfx.Y[a]) * ty + (tz = Vfx.Z[b] - Vfx.Z[a]) * tz);
            if (tl < 1.0E-6) {
                tx = 0.0;
                ty = 0.0;
                tz = 1.0;
            } else {
                tx /= tl;
                ty /= tl;
                tz /= tl;
            }
            double sx = -tz;
            double sy = 0.0;
            double sz = tx;
            double sl = Math.sqrt(sx * sx + sz * sz);
            if (sl < 1.0E-4) {
                sx = lx;
                sy = ly;
                sz = lz;
            } else {
                sx /= sl;
                sz /= sl;
                if (j > 0 && sx * lx + sz * lz < 0.0) {
                    sx = -sx;
                    sz = -sz;
                }
            }
            lx = sx;
            ly = sy;
            lz = sz;
            HelixStyle.SX[j] = sx;
            HelixStyle.SY[j] = sy;
            HelixStyle.SZ[j] = sz;
            HelixStyle.UX[j] = sy * tz - sz * ty;
            HelixStyle.UY[j] = sz * tx - sx * tz;
            HelixStyle.UZ[j] = sx * ty - sy * tx;
            double laid = now - (double)s.age[from + j];
            HelixStyle.PHASE[j] = (float)(laid * turnsPerSecond % 1.0 * Math.PI * 2.0);
        }
    }

    private static void place(int n, double r, double offset) {
        for (int j = 0; j < n; ++j) {
            double a = (double)PHASE[j] + offset;
            double c = Math.cos(a) * r;
            double sn = Math.sin(a) * r;
            Vfx.X[j] = BX[j] + SX[j] * c + UX[j] * sn;
            Vfx.Y[j] = BY[j] + SY[j] * c + UY[j] * sn;
            Vfx.Z[j] = BZ[j] + SZ[j] * c + UZ[j] * sn;
            Vfx.W[j] = BW[j];
        }
    }

    private void drawRungs(PlayerTrail p, TrailFrame f, TrailShape s, int k, int n, double r, int count) {
        int from = s.runStart[k];
        float last = -1.0f;
        block0: for (int j = 0; j < n; ++j) {
            float along = s.along[from + j];
            if (last >= 0.0f && last - along < 0.35f) continue;
            last = along;
            int a = Math.round(255.0f * POINT_ALPHA[j]);
            if (a <= 2) continue;
            for (int st = 0; st < count; ++st) {
                double a0 = (double)PHASE[j] + Math.PI * 2 * (double)st / (double)count;
                double a1 = (double)PHASE[j] + Math.PI * 2 * (double)((st + 1) % count) / (double)count;
                double x0 = BX[j] + SX[j] * Math.cos(a0) * r + UX[j] * Math.sin(a0) * r;
                double y0 = BY[j] + SY[j] * Math.cos(a0) * r + UY[j] * Math.sin(a0) * r;
                double z0 = BZ[j] + SZ[j] * Math.cos(a0) * r + UZ[j] * Math.sin(a0) * r;
                double x1 = BX[j] + SX[j] * Math.cos(a1) * r + UX[j] * Math.sin(a1) * r;
                double y1 = BY[j] + SY[j] * Math.cos(a1) * r + UY[j] * Math.sin(a1) * r;
                double z1 = BZ[j] + SZ[j] * Math.cos(a1) * r + UZ[j] * Math.sin(a1) * r;
                int c = ColorUtil.withAlpha(this.colorAt(Math.min(1.0f, along / Math.max(0.001f, s.length)), 0.0f, s.speed[from + j], f.colorTime, 0.0f), (float)a / 255.0f * 0.6f);
                Vfx.line(Textures.LINE_GLOW, x0, y0, z0, x1, y1, z1, (double)BW[j] * 0.7, c, c);
                if (count == 2) continue block0;
            }
        }
    }

    private void orbs(PlayerTrail p, TrailFrame f, double r, int count, double turnsPerSecond) {
        double tz;
        TrailShape s = p.shape;
        if (s.runs == 0) {
            return;
        }
        int k = s.runs - 1;
        int last = s.runEnd[k] - 1;
        int prev = Math.max(s.runStart[k], last - 2);
        double tx = s.x[last] - s.x[prev];
        double tl = Math.sqrt(tx * tx + (tz = s.z[last] - s.z[prev]) * tz);
        if (tl < 1.0E-4) {
            double yaw = Math.toRadians(p.pose.bodyYaw);
            tx = -Math.sin(yaw);
            tz = Math.cos(yaw);
        } else {
            tx /= tl;
            tz /= tl;
        }
        double sx = -tz;
        double sz = tx;
        double phase = f.now * turnsPerSecond % 1.0 * Math.PI * 2.0;
        float a = this.opacity.getFloat() / 100.0f * p.alpha * p.style.head;
        float o = this.orbSize.getFloat() * (float)Math.sqrt(p.widthScale);
        for (int st = 0; st < count; ++st) {
            double wz;
            double sn;
            double wy;
            double ang = phase + Math.PI * 2 * (double)st / (double)count;
            double c = Math.cos(ang) * r;
            double wx = p.headX + sx * c;
            float fa = a * f.nearFade(wx, wy = p.headY + (sn = Math.sin(ang) * r), wz = p.headZ + sz * c) * f.fog(wx, wy, wz);
            if (fa <= 0.004f) continue;
            int col = this.colorAt(0.0f, 0.0f, p.speed, f.colorTime, (float)st * 0.22f);
            double x = wx - f.viewX;
            double y = wy - f.viewY;
            double z = wz - f.viewZ;
            Vfx.sprite(Textures.GLOW, x, y, z, o * 3.2f, 0.0f, ColorUtil.mulAlpha(col, fa * 0.55f));
            Vfx.sprite(Textures.SPARK, x, y, z, o * 1.6f, 0.0f, ColorUtil.mulAlpha(ColorUtil.core(col), fa));
        }
    }
}


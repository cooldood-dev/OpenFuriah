/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.Rng;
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
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;

public final class LightningStyle
extends TrailStyleBase {
    public final ColorSetting glowColor;
    public final SliderSetting arcs;
    public final SliderSetting jaggedness;
    public final SliderSetting flicker;
    public final SliderSetting branches;
    private final Rng rng = new Rng();
    private static final int MAX_KNOTS = 96;
    private static final double[] KX = new double[96];
    private static final double[] KY = new double[96];
    private static final double[] KZ = new double[96];
    private static final double[] KSX = new double[96];
    private static final double[] KSY = new double[96];
    private static final double[] KSZ = new double[96];
    private static final double[] KUX = new double[96];
    private static final double[] KUY = new double[96];
    private static final double[] KUZ = new double[96];
    private static final float[] KW = new float[96];
    private static final float[] KA = new float[96];
    private static final float[] KU = new float[96];
    private static final float[] KS = new float[96];

    public LightningStyle(TrailsModule module) {
        super(module, TrailStyle.LIGHTNING, LightningStyle.spec().color("Bolt", -2231809).size(0.01, 0.15, 0.035, 0.005).length(0.5).taper(30.0).anchor(TrailAnchor.FEET, false).animated());
        this.glowColor = this.secondColor("glowColor", "Glow", "The colored glow around the bolts.", -9798401, false);
        this.arcs = this.setting(new SliderSetting("lightning.arcs", "Arcs", "How many bolts crackle along the path at once.", 1.0, 4.0, 2.0, 1.0));
        this.jaggedness = this.setting(new SliderSetting("lightning.jaggedness", "Jaggedness", "How wildly the bolts zigzag.", 0.0, 100.0, 55.0, 1.0).unit("%"));
        this.flicker = this.setting(new SliderSetting("lightning.flicker", "Flicker Rate", "How often the bolts are drawn anew (100%: every 50 ms).", 25.0, 300.0, 100.0, 5.0).unit("%"));
        this.branches = this.setting(new SliderSetting("lightning.branches", "Branches", "Small branches flicking off the bolts.", 0.0, 100.0, 40.0, 1.0).unit("%"));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.jaggedness);
        out.add(this.branches);
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        TrailShape s = p.shape;
        float glowAmount = this.glow.getFloat() / 100.0f;
        float anim = this.animSpeed.getFloat() / 100.0f;
        long slot = (long)Math.floor(f.now * 20.0 * (double)this.flicker.getFloat() / 100.0 * (double)anim);
        int count = this.arcs.getInt();
        float jag = this.jaggedness.getFloat() / 100.0f;
        for (int k = 0; k < s.runs; ++k) {
            int knots;
            int n = this.fill(p, f, k, this.size.getFloat(), -1.0f, 0.0f);
            if (n < 2 || (knots = LightningStyle.knots(s, k, n)) < 2) continue;
            for (int a = 0; a < count; ++a) {
                int seed = (int)(slot * 31L + (long)(a * 7919) + (long)(k * 104729) + (long)(p.entityId * 13));
                this.bolt(f, knots, seed, jag, 0.22, glowAmount, 1.0f, p, s.length);
                if (!(this.branches.getFloat() > 0.0f)) continue;
                this.branchesOf(f, knots, seed, jag, glowAmount, p);
            }
        }
        this.sparks(p, f);
    }

    private static int knots(TrailShape s, int k, int n) {
        int from = s.runStart[k];
        int m = 0;
        float lastAlong = Float.NaN;
        for (int j = 0; j < n && m < 96; ++j) {
            float along = s.along[from + j];
            if (j != 0 && j != n - 1 && !Float.isNaN(lastAlong) && lastAlong - along < 0.22f) continue;
            lastAlong = along;
            LightningStyle.KX[m] = Vfx.X[j];
            LightningStyle.KY[m] = Vfx.Y[j];
            LightningStyle.KZ[m] = Vfx.Z[j];
            LightningStyle.KW[m] = Vfx.W[j];
            LightningStyle.KA[m] = POINT_ALPHA[j];
            LightningStyle.KU[m] = s.length > 0.0f ? Math.min(1.0f, along / s.length) : 0.0f;
            LightningStyle.KS[m] = s.speed[from + j];
            ++m;
        }
        for (int i = 0; i < m; ++i) {
            double tz;
            double ty;
            int a = Math.max(0, i - 1);
            int b = Math.min(m - 1, i + 1);
            double tx = KX[b] - KX[a];
            double tl = Math.sqrt(tx * tx + (ty = KY[b] - KY[a]) * ty + (tz = KZ[b] - KZ[a]) * tz);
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
            double sz = tx;
            double sl = Math.sqrt(sx * sx + sz * sz);
            if (sl < 1.0E-4) {
                sx = 1.0;
                sz = 0.0;
            } else {
                sx /= sl;
                sz /= sl;
            }
            LightningStyle.KSX[i] = sx;
            LightningStyle.KSY[i] = 0.0;
            LightningStyle.KSZ[i] = sz;
            LightningStyle.KUX[i] = -sz * ty;
            LightningStyle.KUY[i] = sz * tx - sx * tz;
            LightningStyle.KUZ[i] = sx * ty;
        }
        return m;
    }

    private void bolt(TrailFrame f, int knots, int seed, float jag, double spread, float glowAmount, float alphaScale, PlayerTrail p, float length) {
        int n = 0;
        for (int i = 0; i < knots && n < 1024; ++n, ++i) {
            double amount = i == 0 || i == knots - 1 ? 0.0 : (double)jag * spread;
            double o1 = (double)(Rng.hash(seed, i * 2) * 2.0f - 1.0f) * amount;
            double o2 = (double)(Rng.hash(seed, i * 2 + 1) * 2.0f - 1.0f) * amount;
            Vfx.X[n] = KX[i] + KSX[i] * o1 + KUX[i] * o2;
            Vfx.Y[n] = KY[i] + KSY[i] * o1 + KUY[i] * o2;
            Vfx.Z[n] = KZ[i] + KSZ[i] * o1 + KUZ[i] * o2;
            Vfx.W[n] = KW[i];
            Vfx.C[n] = ColorUtil.mulAlpha(this.slotColor(this.glowColor, KU[i], f.colorTime), KA[i] * alphaScale);
        }
        this.drawBolt(f, n, glowAmount, knots);
    }

    private void drawBolt(TrailFrame f, int n, float glowAmount, int knots) {
        if (n < 2) {
            return;
        }
        TrailStrip.sides(0, n, 0, f.cam.posX, f.cam.posY, f.cam.posZ, 0.0f, null, 0);
        RenderState.additive();
        TrailStrip.draw(Textures.LINE_GLOW, 0, n, 3.0f + 7.0f * glowAmount, 0.0, 0.45f + 0.4f * glowAmount);
        for (int j = 0; j < n; ++j) {
            int a = Vfx.C[j] >>> 24;
            int c = this.slotColor(this.color, KU[Math.min(j, knots - 1)], f.colorTime);
            Vfx.C[j] = a << 24 | ColorUtil.core(c) & 0xFFFFFF;
        }
        TrailStrip.draw(Textures.LINE_CORE, 0, n, 1.0f, 0.0, 1.0f);
    }

    private void branchesOf(TrailFrame f, int knots, int seed, float jag, float glowAmount, PlayerTrail p) {
        float chance = this.branches.getFloat() / 100.0f * 0.45f;
        for (int i = 1; i < knots - 1; ++i) {
            if (Rng.hash(seed + 977, i) > chance || KA[i] < 0.05f) continue;
            double dirA = (double)Rng.hash(seed + 31, i) * Math.PI * 2.0;
            double dx = KSX[i] * Math.cos(dirA) + KUX[i] * Math.sin(dirA);
            double dy = KSY[i] * Math.cos(dirA) + KUY[i] * Math.sin(dirA);
            double dz = KSZ[i] * Math.cos(dirA) + KUZ[i] * Math.sin(dirA);
            double len = 0.15 + 0.3 * (double)Rng.hash(seed + 59, i);
            int n = 0;
            for (int j = 0; j <= 3; ++j) {
                double t = (double)j / 3.0;
                double wob = j == 0 ? 0.0 : (double)(Rng.hash(seed + 101 + j, i) * 2.0f - 1.0f) * 0.06 * (0.5 + (double)jag);
                Vfx.X[n] = KX[i] + dx * len * t + KUX[i] * wob;
                Vfx.Y[n] = KY[i] + dy * len * t + KUY[i] * wob;
                Vfx.Z[n] = KZ[i] + dz * len * t + KUZ[i] * wob;
                Vfx.W[n] = KW[i] * (float)(0.7 * (1.0 - t * 0.6));
                Vfx.C[n] = ColorUtil.mulAlpha(this.slotColor(this.glowColor, KU[i], f.colorTime), KA[i] * (float)(0.8 * (1.0 - t)));
                ++n;
            }
            this.drawBolt(f, n, glowAmount * 0.7f, knots);
        }
    }

    private void sparks(PlayerTrail p, TrailFrame f) {
        int due = this.piecesDue(p, 2.5, 4);
        for (int i = 0; i < due; ++i) {
            if (this.module.piecesFull(f)) {
                return;
            }
            this.rng.seed((int)(f.now * 1000.0) + i * 17 + p.entityId);
            double x = p.pose.x;
            double y = p.pose.y + 0.05;
            double z = p.pose.z;
            if (f.nearFade(x, y, z) < 0.5f) continue;
            FxParticles pool = f.pieces(this.type);
            pool.spawn(1, x, y, z, this.rng.signed() * 1.6f, 1.2f + this.rng.next() * 1.6f, this.rng.signed() * 1.6f, 0.18f + this.rng.next() * 0.2f, 0.03f + this.rng.next() * 0.03f).gravity(14.0f).ground(p.pose.y, 1, 0.35f).alpha(this.opacity.getFloat() / 100.0f * p.alpha).flags(2).sway(0.0f, this.rng.next() * 10.0f);
            this.colorPiece(pool, this.rng.next(), 0.0f, p.speed);
        }
    }
}


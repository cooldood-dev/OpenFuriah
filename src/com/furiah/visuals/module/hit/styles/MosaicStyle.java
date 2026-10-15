/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Glass;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

public final class MosaicStyle
extends HitStyleBase {
    private static final int RUBY = 0;
    private static final int SAPPHIRE = 1;
    private static final int EMERALD = 2;
    private static final int GOLD = 3;
    private static final float ASSEMBLE = 0.13333334f;
    private static final float GLOWING = 0.33333334f;
    private static final float FIRST_OUT = 0.33333334f;
    private static final float LAST_OUT = 0.56f;
    private static final float FADE = 0.8f;
    private static final float SECONDS = 0.75f;
    private static final int STONE = -7436419;
    private static final int FLECKS = 8;
    private static final int RING_SEGS = 48;
    private static final double[] RIM_R = new double[]{0.875, 0.905, 0.97, 1.0};
    private static final double[] RIM_Z = new double[]{0.0, 0.03, 0.03, 0.0};
    private static final double[] RIM_LEAN = new double[]{-0.7, 0.0, 0.0, 0.7};
    private static final double LEAD = 0.045;
    private static final double FALL_ALONG = 1.1;
    private static final double FALL_OUT = 0.55;
    private static final double POP = 0.8;
    private static final double GRAVITY = 30.0;
    private static final double BOUNCE = 0.3;
    private static final float CRIT_SIZE = 1.35f;
    public final ColorSetting glass2;
    public final ColorSetting glass3;
    public final ColorSetting lead;
    public final ModeSetting<Glass.GlassColors> glassColors;
    public final ModeSetting<Pattern> pattern;
    public final SliderSetting size;
    public final SliderSetting cells;
    public final BooleanSetting flecks;
    public final SliderSetting opacity;
    private static final Medallion[] MEDALLIONS = new Medallion[102];
    private double mx;
    private double my;
    private double mz;
    private double radius;
    private double ground;
    private Basis b;
    private final int[] palette = new int[4];
    private final double[] tu = new double[64];
    private final double[] tv = new double[64];
    private final Glass.Pane pane = new Glass.Pane();
    private final Glass.Pane shard = new Glass.Pane();
    private double shardX;
    private double shardY;
    private double shardZ;
    private float shardGlint;
    private boolean shardBounced;

    public MosaicStyle(HitEffectModule module) {
        super(module, HitStyle.MOSAIC, 0.75f, new ColorSetting("mosaic.color", "Glass 1", "The first glass color (Tinted).", ColorSetting.Mode.STATIC, -13935399, -9794305, 1.0));
        this.glass2 = this.setting(new ColorSetting("mosaic.glass2", "Glass 2", "The second glass color (Tinted).", ColorSetting.Mode.STATIC, -4184513, -38273, 1.0).secondary());
        this.glass3 = this.setting(new ColorSetting("mosaic.glass3", "Glass 3", "The third glass color (Tinted).", ColorSetting.Mode.STATIC, -868018, -6496, 1.0).secondary());
        this.lead = this.setting(new ColorSetting("mosaic.lead", "Lead", "The lead between the cells.", ColorSetting.Mode.STATIC, -15066594, -12961212, 1.0));
        this.signature(this.color, -13935399);
        this.signature(this.glass2, -4184513);
        this.signature(this.glass3, -868018);
        this.signature(this.lead, -15066594);
        this.glassColors = this.setting(new ModeSetting<Glass.GlassColors>("mosaic.glassColors", "Glass Colors", "Cathedral: ruby, sapphire, emerald and gold. Tinted: the three glass colors. The light takes the glass colors.", Glass.GlassColors.class, Glass.GlassColors.CATHEDRAL));
        this.pattern = this.setting(new ModeSetting<Pattern>("mosaic.pattern", "Pattern", "The medallion's design.", Pattern.class, Pattern.ROSE).style(ModeSetting.Style.CHIPS));
        this.size = this.look(this.setting(new SliderSetting("mosaic.size", "Size", "How wide the medallion is.", 0.3, 1.2, 0.6, 0.05).unit(" blocks")));
        this.cells = this.look(this.setting(new SliderSetting("mosaic.cells", "Cells", "About how many glass cells the medallion has.", 12.0, 48.0, 24.0, 1.0)));
        this.flecks = this.setting(new BooleanSetting("mosaic.flecks", "Light Flecks", "Small flecks of colored light land on the target.", true));
        this.opacity = this.setting(new SliderSetting("mosaic.opacity", "Glass Opacity", "How much of what is behind the glass it hides.", 40.0, 100.0, 75.0, 5.0).unit("%"));
    }

    private static int petals(Pattern p, int wanted) {
        double a = (double)(wanted - 1) / 3.0;
        if (p == Pattern.QUATREFOIL) {
            return Math.max(4, Math.min(16, (int)Math.round(a / 4.0) * 4));
        }
        return Math.max(4, Math.min(16, (int)Math.round(a)));
    }

    private static Medallion medallion(Pattern p, int wanted, boolean crit) {
        int a = MosaicStyle.petals(p, wanted);
        int key = (p.ordinal() * 17 + a) * 2 + (crit ? 1 : 0);
        Medallion m = MEDALLIONS[key];
        if (m == null) {
            MosaicStyle.MEDALLIONS[key] = m = MosaicStyle.build(p, a, crit);
        }
        return m;
    }

    private static Medallion build(Pattern p, int a, boolean crit) {
        int heart;
        int[] middle;
        int[] inner;
        double[] edge;
        Glass.Builder b = new Glass.Builder();
        double outer = crit ? 0.655 : 0.875;
        double w = 360.0 / (double)a;
        double start = -w / 2.0;
        if (p == Pattern.QUATREFOIL) {
            edge = Glass.pointed(0.3, 0.26, 90.0, -45.0, 0.5);
            start = -45.0;
            int per = a / 4;
            inner = new int[per * 2];
            for (int i = 0; i < inner.length; ++i) {
                inner[i] = i < per ? 1 : 0;
            }
            middle = new int[]{3, 2};
            heart = 3;
        } else if (p == Pattern.STAR) {
            edge = Glass.pointed(0.2, 0.42, w, start, 1.0);
            inner = new int[]{3};
            middle = new int[]{1, 0};
            heart = 0;
        } else {
            edge = Glass.pointed(0.36, 0.14, w, start, 1.4);
            inner = new int[]{0, 1};
            middle = new int[]{2, 3};
            heart = 3;
        }
        int segs = 2 * Math.max(2, 24 / a);
        Glass.disc(b, 0.0, 0.0, 0.1, heart, false);
        Glass.ring(b, a, start, Glass.arc(0.1), edge, inner, false, segs);
        Glass.ring(b, a * 2, start, edge, Glass.arc(outer), middle, false, segs / 2);
        if (crit) {
            Glass.ring(b, a * 2, start + w / 4.0, Glass.arc(0.705), Glass.arc(0.875), new int[]{1, 0, 1, 3}, false, 2);
        }
        Glass.Cells c = b.build(false);
        final double[] key = new double[c.n];
        Integer[] rank = new Integer[c.n];
        for (int i = 0; i < c.n; ++i) {
            int ring = i == 0 ? 0 : (i <= a ? 1 : (i <= 3 * a ? 2 : 3));
            double clock = (1.5707963267948966 - Math.atan2(c.cv[i], c.cu[i])) / (Math.PI * 2);
            key[i] = (double)(-ring * 10) + (clock - Math.floor(clock));
            rank[i] = i;
        }
        Arrays.sort(rank, new Comparator<Integer>(){

            @Override
            public int compare(Integer x, Integer y) {
                return Double.compare(key[x], key[y]);
            }
        });
        float[] order = new float[c.n];
        for (int r = 0; r < c.n; ++r) {
            order[rank[r].intValue()] = c.n > 1 ? (float)r / (float)(c.n - 1) : 0.0f;
        }
        return new Medallion(c, order, a);
    }

    @Override
    public int passes(HitFx fx) {
        int base = FxPass.SOLID.bit() | FxPass.TRANSLUCENT.bit();
        return fx.lod ? base : base | FxPass.GLOW.bit();
    }

    private void setUp(HitFx fx, FxFrame f) {
        this.b = fx.basis;
        this.radius = 0.5 * (double)this.size.getFloat() * MosaicStyle.scale(fx) * (double)(fx.crit ? 1.35f : 1.0f);
        this.mx = f.rx(fx.ix()) - this.b.fx * 0.08;
        this.my = f.ry(fx.iy()) - this.b.fy * 0.08;
        this.mz = f.rz(fx.iz()) - this.b.fz * 0.08;
        this.ground = f.ry(fx.hit.groundY);
        this.pane(this.pane, this.mx, this.my, this.mz, this.b.rx, this.b.ry, this.b.rz, this.b.ux, this.b.uy, this.b.uz);
        if (this.glassColors.get() == Glass.GlassColors.TINTED) {
            Glass.tinted(this.color.getColor(0.5f), this.glass2.getColor(0.5f), this.glass3.getColor(0.5f), this.palette);
        } else {
            System.arraycopy(Glass.CATHEDRAL_SET, 0, this.palette, 0, 4);
        }
    }

    private void pane(Glass.Pane p, double x, double y, double z, double rx, double ry, double rz, double ux, double uy, double uz) {
        p.ox = x;
        p.oy = y;
        p.oz = z;
        p.rx = rx;
        p.ry = ry;
        p.rz = rz;
        p.ux = ux;
        p.uy = uy;
        p.uz = uz;
        p.nx = ry * uz - rz * uy;
        p.ny = rz * ux - rx * uz;
        p.nz = rx * uy - ry * ux;
        p.scale = this.radius;
        p.offX = 0.0;
        p.offY = 0.0;
        p.offZ = 0.0;
    }

    @Override
    public void renderPass(HitFx fx, FxFrame f, FxPass pass) {
        float p = fx.progress();
        float alpha = fx.alpha() * (1.0f - Easing.smoothstep(0.8f, 1.0f, p));
        if (alpha <= 0.003f) {
            return;
        }
        Medallion m = MosaicStyle.medallion(this.pattern.get(), this.cells.getInt(), fx.crit);
        this.setUp(fx, f);
        if (pass == FxPass.SOLID) {
            this.rim(fx, p, alpha);
        } else if (pass == FxPass.TRANSLUCENT) {
            this.glass(fx, m, p, alpha);
        } else if (pass == FxPass.GLOW) {
            this.light(fx, f, m, p, alpha);
        }
    }

    private static float grown(Glass.Cells c, int i, float p) {
        float at = 0.093333334f * (float)Math.min(1.0, c.rad[i] / 0.875);
        return Easing.clamp01((p - at) / 0.040000003f);
    }

    private static float outAt(Medallion m, int i, int seed) {
        return 0.33333334f + 0.22666666f * m.order[i] + 0.012f * (float)MosaicStyle.hash(seed + i * 41, 9);
    }

    private static float glowAmount(float p) {
        return Easing.smoothstep(0.05333334f, 0.13333334f, p) * (1.0f - 0.6f * Easing.smoothstep(0.33333334f, 0.56f, p));
    }

    private static float tracery(float p) {
        return 1.0f - Easing.smoothstep(0.43333334f, 0.8f, p);
    }

    private int place(Glass.Cells c, int i, double k) {
        int from = c.start[i];
        int n = Math.min(c.count[i], this.tu.length);
        for (int q = 0; q < n; ++q) {
            this.tu[q] = c.cu[i] + (c.u[from + q] - c.cu[i]) * k;
            this.tv[q] = c.cv[i] + (c.v[from + q] - c.cv[i]) * k;
        }
        return n;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void glass(HitFx fx, Medallion m, float p, float alpha) {
        Glass.Cells c = m.cells;
        float op = this.opacity.getFloat() / 100.0f;
        float light = Math.max(fx.light, 0.6f);
        float glow = MosaicStyle.glowAmount(p);
        float tr = MosaicStyle.tracery(p);
        int leadCol = ColorUtil.shade(this.lead.getColor(0.5f), fx.light);
        RenderState.decal(true);
        try {
            float g;
            int edge;
            int mid;
            int base;
            float a;
            int n;
            int i;
            for (i = 0; i < c.n; ++i) {
                float out = MosaicStyle.outAt(m, i, fx.seed);
                if (p < out || !this.fall(fx, c, i, (p - out) * 0.75f)) continue;
                n = Glass.shard(c, i, 0.0, 1.0, 0.0, 0.0, this.tu, this.tv);
                a = alpha * op * fx.keep.cover(this.shardX, this.shardY, this.shardZ);
                base = ColorUtil.shade(this.palette[c.color[i]], light * (0.9f + 0.2f * (float)MosaicStyle.hash(i, 13)));
                mid = MosaicStyle.alpha(ColorUtil.lerp(base, -1, 0.2f + 0.6f * this.shardGlint), a);
                edge = MosaicStyle.alpha(ColorUtil.lerp(ColorUtil.shade(base, 0.78f), -1, 0.4f * this.shardGlint), a);
                Glass.glass(this.shard, this.tu, this.tv, n, 0.0, 0.0, mid, edge);
                Glass.lead(this.shard, this.tu, this.tv, n, 0.027, MosaicStyle.alpha(leadCol, alpha * fx.keep.cover(this.shardX, this.shardY, this.shardZ)));
            }
            for (i = 0; i < c.n; ++i) {
                g = MosaicStyle.grown(c, i, p);
                if (g <= 0.0f || p >= MosaicStyle.outAt(m, i, fx.seed)) continue;
                n = this.place(c, i, Easing.outBack(g, 1.6f));
                a = alpha * op * Easing.clamp01(g * 2.0f) * fx.keep.cover(this.pane.x(c.cu[i], c.cv[i]), this.pane.y(c.cu[i], c.cv[i]), this.pane.z(c.cu[i], c.cv[i]));
                base = ColorUtil.shade(this.palette[c.color[i]], light * (0.9f + 0.2f * (float)MosaicStyle.hash(i, 13)));
                mid = MosaicStyle.alpha(ColorUtil.lerp(base, -1, 0.18f + 0.22f * glow), a);
                edge = MosaicStyle.alpha(ColorUtil.shade(base, 0.78f), a);
                Glass.glass(this.pane, this.tu, this.tv, n, c.cu[i], c.cv[i], mid, edge);
            }
            for (i = 0; i < c.n; ++i) {
                g = MosaicStyle.grown(c, i, p);
                if (g <= 0.0f) continue;
                n = this.place(c, i, Easing.outBack(g, 1.6f));
                a = alpha * tr * Easing.clamp01(g * 2.0f) * fx.keep.cover(this.pane.x(c.cu[i], c.cv[i]), this.pane.y(c.cu[i], c.cv[i]), this.pane.z(c.cu[i], c.cv[i]));
                if (!(a > 0.003f)) continue;
                Glass.lead(this.pane, this.tu, this.tv, n, 0.045, MosaicStyle.alpha(leadCol, a));
            }
            if (fx.crit) {
                float a2 = alpha * tr * Easing.clamp01((p - 0.080000006f) / 0.05333334f) * fx.keep.cover(this.mx, this.my, this.mz);
                Glass.ringLead(this.pane, 0.655, 0.705, MosaicStyle.alpha(leadCol, a2));
            }
        }
        finally {
            RenderState.decal(false);
        }
    }

    private boolean fall(HitFx fx, Glass.Cells c, int i, double t) {
        double spin;
        double y;
        double travel;
        int id = fx.seed + i * 41;
        double s = this.radius / 0.3;
        double ou = c.cu[i];
        double ov = c.cv[i];
        double ol = Math.sqrt(ou * ou + ov * ov);
        if (ol > 1.0E-6) {
            ou /= ol;
            ov /= ol;
        } else {
            ou = 0.0;
            ov = 0.0;
        }
        double along = 1.1 * (0.75 + 0.5 * MosaicStyle.hash(id, 1)) * s;
        double out = 0.55 * (0.5 + MosaicStyle.hash(id, 2)) * s;
        double vx = this.b.fx * along + (this.b.rx * ou + this.b.ux * ov) * out;
        double vy = this.b.fy * along + (this.b.ry * ou + this.b.uy * ov) * out + 0.8 * (0.6 + 0.8 * MosaicStyle.hash(id, 3)) * s;
        double vz = this.b.fz * along + (this.b.rz * ou + this.b.uz * ov) * out;
        double g = 30.0 * s;
        double x0 = this.pane.x(c.cu[i], c.cv[i]);
        double y0 = this.pane.y(c.cu[i], c.cv[i]);
        double z0 = this.pane.z(c.cu[i], c.cv[i]);
        double floor = this.ground + 0.01;
        double h0 = Math.max(0.0, y0 - floor);
        double t1 = (vy + Math.sqrt(vy * vy + 2.0 * g * h0)) / g;
        double rate = 8.0 + 8.0 * MosaicStyle.hash(id, 4);
        if (t <= t1) {
            travel = t;
            y = y0 + vy * t - 0.5 * g * t * t;
            spin = rate * t;
            this.shardBounced = false;
        } else {
            double vb = -(vy - g * t1) * 0.3;
            double t2 = t1 + 2.0 * vb / g;
            double tt = Math.min(t, t2) - t1;
            travel = t1 + 0.5 * tt + 0.15 * Math.max(0.0, Math.min(t - t2, 0.1));
            y = floor + (t <= t2 ? vb * tt - 0.5 * g * tt * tt : 0.0);
            spin = rate * (t1 + 0.4 * (t - t1));
            this.shardBounced = true;
        }
        this.shardX = x0 + vx * travel;
        this.shardY = y;
        this.shardZ = z0 + vz * travel;
        double kx = MosaicStyle.hash(id, 5) - 0.5;
        double ky = MosaicStyle.hash(id, 6) - 0.5;
        double kz = MosaicStyle.hash(id, 7) - 0.5;
        double kl = Math.sqrt(kx * kx + ky * ky + kz * kz) + 1.0E-9;
        double cs = Math.cos(spin);
        double sn = Math.sin(spin);
        double d = (kx /= kl) * this.b.rx + (ky /= kl) * this.b.ry + (kz /= kl) * this.b.rz;
        double rx = this.b.rx * cs + (ky * this.b.rz - kz * this.b.ry) * sn + kx * d * (1.0 - cs);
        double ry = this.b.ry * cs + (kz * this.b.rx - kx * this.b.rz) * sn + ky * d * (1.0 - cs);
        double rz = this.b.rz * cs + (kx * this.b.ry - ky * this.b.rx) * sn + kz * d * (1.0 - cs);
        d = kx * this.b.ux + ky * this.b.uy + kz * this.b.uz;
        double ux = this.b.ux * cs + (ky * this.b.uz - kz * this.b.uy) * sn + kx * d * (1.0 - cs);
        double uy = this.b.uy * cs + (kz * this.b.ux - kx * this.b.uz) * sn + ky * d * (1.0 - cs);
        double uz = this.b.uz * cs + (kx * this.b.uy - ky * this.b.ux) * sn + kz * d * (1.0 - cs);
        this.pane(this.shard, this.shardX, this.shardY, this.shardZ, rx, ry, rz, ux, uy, uz);
        double lx = -this.b.fx * 0.5;
        double ly = 1.0;
        double lz = -this.b.fz * 0.5;
        double hx = lx - this.b.fx;
        double hy = ly - this.b.fy;
        double hz = lz - this.b.fz;
        double hl = Math.sqrt(hx * hx + hy * hy + hz * hz) + 1.0E-9;
        double facing = Math.abs((this.shard.nx * hx + this.shard.ny * hy + this.shard.nz * hz) / hl);
        this.shardGlint = (float)Math.pow(facing, 24.0);
        return true;
    }

    private void rim(HitFx fx, float p, float alpha) {
        int s;
        float in = Easing.clamp01((p - 0.06666667f) / 0.080000006f);
        float a = alpha * in * MosaicStyle.tracery(p);
        if (a <= 0.003f) {
            return;
        }
        MeshBatch.begin(Material.CUSTOM, Finish.MATTE, fx.light, 0.06f, -1, false, true);
        double grow = 0.92 + 0.08 * (double)Easing.outCubic(in);
        double ox = -this.b.fx;
        double oy = -this.b.fy;
        double oz = -this.b.fz;
        int base = MeshBatch.stage(196);
        for (s = 0; s <= 48; ++s) {
            double cs = Glass.RING_COS[s];
            double sn = Glass.RING_SIN[s];
            double dx = this.b.rx * cs + this.b.ux * sn;
            double dy = this.b.ry * cs + this.b.uy * sn;
            double dz = this.b.rz * cs + this.b.uz * sn;
            for (int r = 0; r < 4; ++r) {
                double rr = RIM_R[r] * grow * this.radius;
                double lift = RIM_Z[r] * this.radius;
                double lean = RIM_LEAN[r];
                double nx = ox * (1.0 - Math.abs(lean)) + dx * lean;
                double ny = oy * (1.0 - Math.abs(lean)) + dy * lean;
                double nz = oz * (1.0 - Math.abs(lean)) + dz * lean;
                double l = Math.sqrt(nx * nx + ny * ny + nz * nz);
                double x = this.mx + dx * rr + ox * lift;
                double y = this.my + dy * rr + oy * lift;
                double z = this.mz + dz * rr + oz * lift;
                MeshBatch.vertex(base + s * 4 + r, x, y, z, nx / l, ny / l, nz / l, MosaicStyle.alpha(-7436419, a * fx.keep.cover(x, y, z)), 0.0f);
            }
        }
        for (s = 0; s < 48; ++s) {
            for (int r = 0; r < 3; ++r) {
                int a0 = base + s * 4 + r;
                int b0 = base + (s + 1) * 4 + r;
                MeshBatch.quad(a0, b0, b0 + 1, a0 + 1);
            }
        }
        MeshBatch.end();
    }

    private void light(HitFx fx, FxFrame f, Medallion m, float p, float alpha) {
        float glow;
        Glass.Cells c = m.cells;
        boolean calm = FuriahsVisuals.instance.isReduceFlashing();
        int warm = ColorUtil.lerp(this.palette[3], -1, 0.45f);
        if (p < 0.20000002f) {
            float k = Easing.smoothstep(0.0f, 0.033333335f, p) * (1.0f - Easing.smoothstep(0.05333334f, 0.20000002f, p));
            Vfx.sprite(Textures.GLOW, this.mx, this.my, this.mz, this.radius * 3.2, 0.0f, MosaicStyle.alpha(warm, (calm ? 0.18f : 0.5f) * k * alpha));
        }
        if ((glow = MosaicStyle.glowAmount(p)) > 0.003f) {
            for (int i = 0; i < c.n; ++i) {
                float g = MosaicStyle.grown(c, i, p);
                if (g <= 0.0f || p >= MosaicStyle.outAt(m, i, fx.seed)) continue;
                int n = this.place(c, i, Easing.outBack(g, 1.6f));
                int col = this.palette[c.color[i]];
                Glass.glass(this.pane, this.tu, this.tv, n, c.cu[i], c.cv[i], MosaicStyle.alpha(col, 0.3f * glow * alpha), MosaicStyle.alpha(col, 0.06f * glow * alpha));
            }
            double back = this.radius * 0.05;
            Vfx.sprite(Textures.GLOW, this.mx + this.b.fx * back, this.my + this.b.fy * back, this.mz + this.b.fz * back, this.radius * 2.4, 0.0f, MosaicStyle.alpha(warm, 0.22f * glow * alpha));
        }
        for (int i = 0; i < c.n; ++i) {
            float out = MosaicStyle.outAt(m, i, fx.seed);
            if (p < out || !this.fall(fx, c, i, (p - out) * 0.75f) || this.shardGlint < 0.05f) continue;
            float k = this.shardGlint * (calm ? 0.35f : 0.75f) * alpha;
            Vfx.sprite(Textures.SPARK, this.shardX, this.shardY, this.shardZ, this.radius * 0.3, (float)((double)p * 6.0 + (double)i), MosaicStyle.core(ColorUtil.lerp(this.palette[c.color[i]], -1, 0.6f), k));
        }
        if (this.flecks.get()) {
            this.flecks(fx, f, c, p, alpha);
        }
        if (fx.crit) {
            this.beam(fx, p, alpha, warm);
        }
    }

    private void flecks(HitFx fx, FxFrame f, Glass.Cells c, float p, float alpha) {
        int n = fx.crit ? 12 : 8;
        double dx = fx.cx() - fx.ix();
        double dy = fx.cy() - fx.iy();
        double dz = fx.cz() - fx.iz();
        double bodyR = dx * this.b.rx + dy * this.b.ry + dz * this.b.rz;
        double bodyU = dx * this.b.ux + dy * this.b.uy + dz * this.b.uz;
        double hw = (double)fx.hit.width * 0.45;
        double hh = (double)fx.hit.height * 0.42;
        double ix = f.rx(fx.ix()) - this.b.fx * 0.03;
        double iy = f.ry(fx.iy()) - this.b.fy * 0.03;
        double iz = f.rz(fx.iz()) - this.b.fz * 0.03;
        double size = 0.05 * this.radius / 0.3;
        float fade = 1.0f - Easing.smoothstep(0.78f, 0.96f, p);
        for (int k = 0; k < n; ++k) {
            int id = fx.seed + k * 59;
            float start = 0.13f + 0.14f * (float)MosaicStyle.hash(id, 1);
            if (p < start) continue;
            float q = Easing.clamp01((p - start) / 0.07f);
            float e = Easing.outCubic(q);
            int cell = 1 + (int)(MosaicStyle.hash(id, 2) * (double)(c.n - 1));
            double sx = this.pane.x(c.cu[cell], c.cv[cell]);
            double sy = this.pane.y(c.cu[cell], c.cv[cell]);
            double sz = this.pane.z(c.cu[cell], c.cv[cell]);
            double lr = bodyR + (MosaicStyle.hash(id, 3) * 2.0 - 1.0) * hw;
            double lu = bodyU + (MosaicStyle.hash(id, 4) * 2.0 - 1.0) * hh;
            double tx = ix + this.b.rx * lr + this.b.ux * lu;
            double ty = iy + this.b.ry * lr + this.b.uy * lu;
            double tz = iz + this.b.rz * lr + this.b.uz * lu;
            double x = sx + (tx - sx) * (double)e;
            double y = sy + (ty - sy) * (double)e;
            double z = sz + (tz - sz) * (double)e;
            float a = alpha * (0.4f + 0.6f * q) * fade * (0.75f + 0.25f * (float)Math.sin((double)p * 40.0 + (double)k));
            int col = this.palette[c.color[cell]];
            Vfx.sprite(Textures.GLOW, x, y, z, size * 2.6, 0.0f, MosaicStyle.alpha(col, 0.55f * a));
            Vfx.sprite(Textures.SPARK, x, y, z, size, 0.0f, MosaicStyle.core(col, 0.45f * a));
        }
    }

    private void beam(HitFx fx, float p, float alpha, int warm) {
        float k = Easing.smoothstep(0.13333334f, 0.33333334f, p) * (1.0f - Easing.smoothstep(0.43333334f, 0.61f, p)) * alpha;
        if (k <= 0.003f) {
            return;
        }
        double s = this.radius / 0.3;
        double len = (double)fx.hit.width + 1.6 * s;
        Glass.shaft(Vfx.camera(), this.mx, this.my, this.mz, this.mx + this.b.fx * len, this.my + this.b.fy * len, this.mz + this.b.fz * len, this.radius * 1.1, this.radius * 2.0, MosaicStyle.alpha(warm, 0.5f * k));
        double back = (double)fx.hit.width * 0.5 + 0.43;
        Vfx.sprite(Textures.GLOW, this.mx + this.b.fx * back, this.my + this.b.fy * back, this.mz + this.b.fz * back, this.radius * 3.0, 0.0f, MosaicStyle.alpha(warm, 0.45f * k));
    }

    @Override
    public String stateForTest(HitFx fx) {
        int i;
        float p = fx.progress();
        Medallion m = MosaicStyle.medallion(this.pattern.get(), this.cells.getInt(), fx.crit);
        Glass.Cells c = m.cells;
        double r = 0.5 * (double)this.size.getFloat() * MosaicStyle.scale(fx) * (double)(fx.crit ? 1.35f : 1.0f);
        int inPlace = 0;
        int falling = 0;
        int bounced = 0;
        for (i = 0; i < c.n; ++i) {
            if (MosaicStyle.grown(c, i, p) <= 0.0f) continue;
            if (p < MosaicStyle.outAt(m, i, fx.seed)) {
                ++inPlace;
                continue;
            }
            ++falling;
        }
        if (falling > 0 && this.b != null) {
            for (i = 0; i < c.n; ++i) {
                float out = MosaicStyle.outAt(m, i, fx.seed);
                if (!(p >= out) || !this.fall(fx, c, i, (p - out) * 0.75f) || !this.shardBounced) continue;
                ++bounced;
            }
        }
        return String.format(Locale.ROOT, "%s, %d cells (ring of %d), radius %.2f; %d in the lead, %d falling (%d bounced), tracery %.2f, glow %.2f", this.pattern.get().displayName(), c.n, m.petals, r, inPlace, falling, bounced, Float.valueOf(MosaicStyle.tracery(p)), Float.valueOf(MosaicStyle.glowAmount(p)));
    }

    private static double hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (double)(h >>> 8 & 0xFFFFFF) / 1.6777216E7;
    }

    private static final class Medallion {
        final Glass.Cells cells;
        final float[] order;
        final int petals;

        Medallion(Glass.Cells cells, float[] order, int petals) {
            this.cells = cells;
            this.order = order;
            this.petals = petals;
        }
    }

    public static enum Pattern implements Displayable
    {
        ROSE("Rose", "Petals round a golden heart"),
        QUATREFOIL("Quatrefoil", "Four round lobes"),
        STAR("Star", "A many-pointed star");

        private final String displayName;
        private final String description;

        private Pattern(String displayName, String description) {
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


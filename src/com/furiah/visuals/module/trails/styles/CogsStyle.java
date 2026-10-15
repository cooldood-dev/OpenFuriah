/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.kit.Clockwork;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.trail.GroundCache;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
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
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class CogsStyle
extends TrailStyleBase {
    private static final int MAX_CLUSTERS = 96;
    private static final int PER = 3;
    private static final float GEAR = 0.15f;
    private static final float THICK = 0.28f;
    private static final double FULL_WITHIN = 5.0;
    private static final float ROLL = 0.45f;
    private static final float FADE = 0.5f;
    private static final int[] TEETH = new int[]{10, 12, 14, 8};
    public final ModeSetting<Material> material;
    public final ModeSetting<Finish> finish;
    public final ColorSetting glowColor;
    public final SliderSetting gearSize;
    public final BooleanSetting clusters;
    public final BooleanSetting settle;
    public final BooleanSetting glints;
    public final ModeSetting<Motion> motion;
    private final Rng rng = new Rng();
    private final GroundCache ground = new GroundCache();

    public CogsStyle(TrailsModule module) {
        super(module, TrailStyle.COGS, CogsStyle.spec().color("Tint", -3562422).signature(-993910).length(1.8).anchor(TrailAnchor.BACK, false));
        this.material = this.materialSetting(Material.BRASS, "What the gears are made of. Custom takes the Tint, with a finish.");
        this.finish = this.finishSetting(Finish.METALLIC, this.material);
        this.color.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CogsStyle.this.material.get() == Material.CUSTOM;
            }
        });
        this.glowColor = this.signatureColor("glowColor", "Glow", "The glints on the teeth.", -6237, -15254);
        this.doesNotApply(this.size, this.glow);
        this.gearSize = this.setting(new SliderSetting("cogs.gearSize", "Gear Size", "How big the gears are.", 50.0, 150.0, 100.0, 5.0).unit("%"));
        this.clusters = this.setting(new BooleanSetting("cogs.clusters", "Clusters", "Two or three gears meshing together (off: single gears).", true));
        this.motion = this.setting(new ModeSetting<Motion>("cogs.motion", "Motion", "Ticking round like clockwork, or turning evenly.", Motion.class, Motion.CLOCKWORK).style(ModeSetting.Style.CHIPS));
        this.settle = this.setting(new BooleanSetting("cogs.settle", "Settle on the Ground", "Gears that reach the ground roll a little and tick to a stop.", true));
        this.glints = this.setting(new BooleanSetting("cogs.glints", "Glints", "Glints on the teeth as they turn.", true));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.gearSize);
    }

    @Override
    protected TrailStyleBase.Store newStore() {
        return new Clusters();
    }

    @Override
    public int passes() {
        int body = this.material.get().translucent(this.finish.get()) ? FxPass.TRANSLUCENT.bit() : FxPass.SOLID.bit();
        return this.glints.get() ? body | FxPass.GLOW.bit() : body;
    }

    @Override
    public void renderPass(PlayerTrail p, TrailFrame f, FxPass pass) {
        if (p.ghost || !this.spawnPass(pass)) {
            return;
        }
        int due = this.piecesDue(p, 0.55, 2);
        if (due == 0) {
            return;
        }
        Clusters d = (Clusters)this.store(f);
        double yaw = Math.toRadians(p.pose.bodyYaw);
        float fx = (float)(-Math.sin(yaw));
        float fz = (float)Math.cos(yaw);
        float life = this.lengthNow(p.speed);
        for (int i = 0; i < due && !this.module.piecesFull(f); ++i) {
            this.rng.seed((int)(f.now * 4441.0) + i * 157 + p.entityId * 29);
            double x = p.headX - (double)fx * 0.25 + (double)(fz * this.rng.signed()) * 0.2;
            double y = p.headY + (double)this.rng.signed() * 0.1;
            double z = p.headZ - (double)fz * 0.25 - (double)(fx * this.rng.signed()) * 0.2;
            if (f.nearFade(x, y, z) < 0.35f) continue;
            int k = d.add();
            d.x[k] = x;
            d.y[k] = y;
            d.z[k] = z;
            float back = 0.8f + this.rng.next() * 0.4f;
            d.vx[k] = -fx * back + fz * this.rng.signed() * 0.25f;
            d.vz[k] = -fz * back - fx * this.rng.signed() * 0.25f;
            d.vy[k] = 0.5f + this.rng.next() * 0.4f;
            d.born[k] = d.clock;
            d.life[k] = life * (0.85f + this.rng.next() * 0.3f) + (this.settle.get() ? 0.95f : 0.0f);
            d.alpha[k] = this.opacity.getFloat() / 100.0f * p.alpha;
            double tilt = (double)this.rng.signed() * 0.5;
            double swing = (double)this.rng.signed() * 0.4;
            double axx = (double)fz * Math.cos(swing) + (double)fx * Math.sin(swing);
            double axz = (double)(-fx) * Math.cos(swing) + (double)fz * Math.sin(swing);
            double axy = Math.sin(tilt);
            double l = Math.sqrt(axx * axx * Math.cos(tilt) * Math.cos(tilt) + axy * axy + axz * axz * Math.cos(tilt) * Math.cos(tilt));
            d.ax[k] = (float)(axx * Math.cos(tilt) / l);
            d.ay[k] = (float)(axy / l);
            d.az[k] = (float)(axz * Math.cos(tilt) / l);
            d.tumble[k] = this.rng.signed() * 0.8f;
            d.landed[k] = -1.0f;
            d.settles[k] = this.settle.get();
            double g = this.ground.surface(f.world, x, y, z, 0.5, 6.0);
            d.groundY[k] = Double.isNaN(g) ? Float.NaN : (float)g;
            d.radius[k] = 0.15f * this.gearSize.getFloat() / 100.0f * (0.85f + this.rng.next() * 0.3f) * p.widthScale;
            d.phase[k] = this.rng.next() * 6.283f;
            d.spin[k] = (this.rng.next() < 0.5f ? 1.0f : -1.0f) * (0.9f + this.rng.next() * 0.5f);
            d.count[k] = p.reduced || !this.clusters.get() ? 1 : 2 + (this.rng.next() < 0.45f ? 1 : 0);
            d.tint[k] = this.tint;
            d.seed[k] = (int)(this.rng.next() * 10000.0f);
            d.far[k] = p.reduced;
            d.self[k] = p.self;
        }
    }

    private float alphaOf(Clusters d, int i, TrailFrame f) {
        float age = d.clock - d.born[i];
        float a = d.alpha[i] * Easing.clamp01(age / 0.1f) * (1.0f - Easing.smoothstep(d.life[i] - 0.5f, d.life[i], age));
        return a * f.nearFade(d.x[i], d.y[i], d.z[i]) * f.fog(d.x[i], d.y[i], d.z[i]);
    }

    private double driverTurn(Clusters d, int i) {
        boolean smooth;
        float age = d.clock - d.born[i];
        boolean bl = smooth = this.motion.get() == Motion.SMOOTH;
        if (d.landed[i] >= 0.0f) {
            float since = d.clock - d.landed[i];
            float stop = 0.71999997f;
            float slowed = since >= stop ? stop * 0.5f : since - since * since / (2.0f * stop);
            age = d.landed[i] - d.born[i] + slowed;
        }
        return (double)d.phase[i] + (double)d.spin[i] * Clockwork.ratchet(age, 0.22, 0.5235987755982988, smooth) * 1.0;
    }

    @Override
    public void renderPiecesPass(TrailFrame f, FxPass pass) {
        Clusters d = (Clusters)f.store(this.type);
        if (d == null || d.n == 0) {
            return;
        }
        if (pass == FxPass.GLOW) {
            this.sparkle(f, d);
            return;
        }
        Material mat = this.material.get();
        this.batch(f, d, mat, pass, false);
        this.batch(f, d, Material.CUSTOM, pass, true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void batch(TrailFrame f, Clusters d, Material m, FxPass pass, boolean tinted) {
        int i;
        boolean any = false;
        for (i = 0; i < d.n && !any; ++i) {
            any = d.tint[i] != 0 == tinted;
        }
        if (!any) {
            return;
        }
        MeshBatch.begin(m, tinted ? Finish.METALLIC : this.finish.get(), this.matLight, 0.2f, -1, true, pass == FxPass.SOLID);
        try {
            for (i = 0; i < d.n; ++i) {
                float a;
                if (d.tint[i] != 0 != tinted || (a = this.alphaOf(d, i, f)) <= 0.01f) continue;
                int col = tinted ? d.tint[i] | 0xFF000000 : (m == Material.CUSTOM ? this.color.getColor(0.5f) | 0xFF000000 : -1);
                this.cluster(f, d, i, ColorUtil.mulAlpha(col, a));
            }
        }
        finally {
            MeshBatch.end();
        }
    }

    private void cluster(TrailFrame f, Clusters d, int i, int col) {
        double ez;
        double ey;
        double ex;
        double ax = d.ax[i];
        double ay = d.ay[i];
        double az = d.az[i];
        if (d.landed[i] >= 0.0f) {
            float lie = Easing.outCubic(Easing.clamp01((d.clock - d.landed[i]) / 0.45f));
            ay = ay * (double)(1.0f - lie) + (double)lie;
            double l = Math.sqrt((ax *= (double)(1.0f - lie)) * ax + ay * ay + (az *= (double)(1.0f - lie)) * az);
            ax /= l;
            ay /= l;
            az /= l;
        }
        if (Math.abs(ay) < 0.9) {
            ex = -az;
            ey = 0.0;
            ez = ax;
        } else {
            ex = 1.0;
            ey = 0.0;
            ez = 0.0;
        }
        double el = Math.sqrt(ex * ex + ey * ey + ez * ez);
        double gx = ay * (ez /= el) - az * (ey /= el);
        double gy = az * (ex /= el) - ax * ez;
        double gz = ax * ey - ay * ex;
        double cx = d.x[i] - f.viewX;
        double cy = d.y[i] - f.viewY;
        double cz = d.z[i] - f.viewZ;
        boolean full = d.self[i] && !d.far[i] && cx * cx + cy * cy + cz * cz < 25.0;
        double turn = this.driverTurn(d, i);
        int teeth0 = TEETH[d.seed[i] % 3];
        double r0 = d.radius[i];
        double m = Clockwork.module(r0, teeth0);
        this.gear(cx, cy, cz, ax, ay, az, r0, turn, teeth0, full, col, d.seed[i]);
        for (int k = 1; k < d.count[i]; ++k) {
            int teeth = TEETH[(d.seed[i] / 3 + k) % 4];
            double r = Clockwork.tipRadius(m, teeth);
            double dist = Clockwork.meshDistance(m, teeth0, teeth);
            double ang = (double)(d.seed[i] % 628) / 100.0 + (double)(k - 1) * 2.3;
            double ox = (ex * Math.cos(ang) + gx * Math.sin(ang)) * dist;
            double oy = (ey * Math.cos(ang) + gy * Math.sin(ang)) * dist;
            double oz = (ez * Math.cos(ang) + gz * Math.sin(ang)) * dist;
            double towards = Clockwork.angleOf(ax, ay, az, ox, oy, oz);
            double t = Clockwork.meshed(turn, teeth0, teeth, towards);
            this.gear(cx + ox, cy + oy, cz + oz, ax, ay, az, r, t, teeth, full, col, d.seed[i] + k);
        }
    }

    private void gear(double x, double y, double z, double ax, double ay, double az, double r, double turn, int teeth, boolean full, int col, int seed) {
        if (full) {
            Clockwork.gear(x, y, z, ax, ay, az, r, r * (double)0.28f, turn, teeth, teeth >= 12 ? 4 : 3, col, 0.0f);
        } else {
            Clockwork.kiteGear(x, y, z, ax, ay, az, r, r * (double)0.28f, turn, col);
        }
    }

    private void sparkle(TrailFrame f, Clusters d) {
        RenderState.additive();
        double time = f.now;
        for (int i = 0; i < d.n; ++i) {
            float a;
            double run;
            double cyc;
            if (d.far[i] || (cyc = (run = time * 1.7 + (double)(d.seed[i] % 97) * 0.13) - Math.floor(run)) > 0.18 || (a = this.alphaOf(d, i, f) * (float)Math.sin(Math.PI * cyc / 0.18)) <= 0.02f) continue;
            double r = d.radius[i];
            double turn = this.driverTurn(d, i) + (double)(d.seed[i] % 7);
            double ax = d.ax[i];
            double ay = d.ay[i];
            double az = d.az[i];
            double ex = Math.abs(ay) < 0.9 ? -az : 1.0;
            double ez = Math.abs(ay) < 0.9 ? ax : 0.0;
            double el = Math.sqrt(ex * ex + ez * ez);
            double gx = ay * (ez /= el);
            double gy = az * (ex /= el) - ax * ez;
            double gz = -ay * ex;
            double c = Math.cos(turn) * r * 0.9;
            double s = Math.sin(turn) * r * 0.9;
            double x = d.x[i] - f.viewX + ex * c + gx * s;
            double y = d.y[i] - f.viewY + gy * s;
            double z = d.z[i] - f.viewZ + ez * c + gz * s;
            int col = this.slotColor(this.glowColor, 0.5f, f.colorTime);
            Vfx.sprite(Textures.SPARKLE, x, y, z, r * 1.1, (float)(time * 2.0 + (double)i), ColorUtil.mulAlpha(col, Math.min(1.0f, a)));
        }
    }

    @Override
    public String stateForTest() {
        return String.format(Locale.ROOT, "%s, gear %.0f%%, clusters %s, %s, settle %s, glints %s", this.material.get().displayName(), Float.valueOf(this.gearSize.getFloat()), this.clusters.get() ? "on" : "off", this.motion.get().displayName(), this.settle.get() ? "on" : "off", this.glints.get() ? "on" : "off");
    }

    static final class Clusters
    implements TrailStyleBase.Store {
        final double[] x = new double[96];
        final double[] y = new double[96];
        final double[] z = new double[96];
        final float[] vx = new float[96];
        final float[] vy = new float[96];
        final float[] vz = new float[96];
        final float[] born = new float[96];
        final float[] life = new float[96];
        final float[] alpha = new float[96];
        final float[] ax = new float[96];
        final float[] ay = new float[96];
        final float[] az = new float[96];
        final float[] tumble = new float[96];
        final float[] landed = new float[96];
        final float[] groundY = new float[96];
        final float[] radius = new float[96];
        final float[] phase = new float[96];
        final float[] spin = new float[96];
        final int[] count = new int[96];
        final int[] tint = new int[96];
        final int[] seed = new int[96];
        final boolean[] far = new boolean[96];
        final boolean[] self = new boolean[96];
        final boolean[] settles = new boolean[96];
        int n;
        int oldest;
        float clock;

        Clusters() {
        }

        int add() {
            if (this.n < 96) {
                return this.n++;
            }
            int i = this.oldest;
            this.oldest = (this.oldest + 1) % 96;
            return i;
        }

        @Override
        public void update(float dt) {
            this.clock += dt;
            if (dt <= 0.0f) {
                return;
            }
            float damp = (float)Math.exp(-1.4 * (double)dt);
            int w = 0;
            for (int i = 0; i < this.n; ++i) {
                if (this.clock - this.born[i] >= this.life[i]) continue;
                if (this.landed[i] < 0.0f) {
                    int n = i;
                    this.vx[n] = this.vx[n] * damp;
                    int n2 = i;
                    this.vz[n2] = this.vz[n2] * damp;
                    int n3 = i;
                    this.vy[n3] = this.vy[n3] - 4.5f * dt;
                    int n4 = i;
                    this.x[n4] = this.x[n4] + (double)(this.vx[i] * dt);
                    int n5 = i;
                    this.y[n5] = this.y[n5] + (double)(this.vy[i] * dt);
                    int n6 = i;
                    this.z[n6] = this.z[n6] + (double)(this.vz[i] * dt);
                    if (this.settles[i] && !Float.isNaN(this.groundY[i]) && this.y[i] - (double)this.radius[i] * 0.6 <= (double)this.groundY[i]) {
                        this.y[i] = this.groundY[i] + this.radius[i] * 0.6f;
                        this.landed[i] = this.clock;
                    }
                } else {
                    float k = 1.0f - Easing.clamp01((this.clock - this.landed[i]) / 0.45f);
                    int n = i;
                    this.x[n] = this.x[n] + (double)(this.vx[i] * dt * k);
                    int n7 = i;
                    this.z[n7] = this.z[n7] + (double)(this.vz[i] * dt * k);
                }
                if (w != i) {
                    this.copy(i, w);
                }
                ++w;
            }
            this.n = w;
            this.oldest = 0;
        }

        private void copy(int a, int b) {
            this.x[b] = this.x[a];
            this.y[b] = this.y[a];
            this.z[b] = this.z[a];
            this.vx[b] = this.vx[a];
            this.vy[b] = this.vy[a];
            this.vz[b] = this.vz[a];
            this.born[b] = this.born[a];
            this.life[b] = this.life[a];
            this.alpha[b] = this.alpha[a];
            this.ax[b] = this.ax[a];
            this.ay[b] = this.ay[a];
            this.az[b] = this.az[a];
            this.tumble[b] = this.tumble[a];
            this.landed[b] = this.landed[a];
            this.groundY[b] = this.groundY[a];
            this.radius[b] = this.radius[a];
            this.phase[b] = this.phase[a];
            this.spin[b] = this.spin[a];
            this.count[b] = this.count[a];
            this.tint[b] = this.tint[a];
            this.seed[b] = this.seed[a];
            this.far[b] = this.far[a];
            this.self[b] = this.self[a];
            this.settles[b] = this.settles[a];
        }

        @Override
        public int size() {
            return this.n;
        }

        @Override
        public void clear() {
            this.n = 0;
            this.oldest = 0;
        }
    }

    public static enum Motion implements Displayable
    {
        CLOCKWORK("Clockwork", "Ticking round a tooth at a time"),
        SMOOTH("Smooth", "Turning evenly");

        private final String displayName;
        private final String description;

        private Motion(String displayName, String description) {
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


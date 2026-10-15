/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.MathHelper
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.kit.Liquid;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.trail.GroundCache;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.util.MathHelper;

public final class MercuryStyle
extends TrailStyleBase {
    static final int MAX_DROPS = 24;
    static final int MAX_PUDDLES = 10;
    static final int MAX_SPLASH = 12;
    private static final double DROP = 0.065;
    private static final double GRAVITY = 12.0;
    private static final double PER_BLOCK = 1.6;
    private static final float PUDDLE_LIFE = 1.0f;
    private static final float SPLASH_LIFE = 0.5f;
    private static final float DROP_LIFE = 3.0f;
    private static final float PUDDLE = 2.6f;
    private static final double PUDDLE_CELL = 2.2;
    private static final float RIM = 0.25f;
    public final ModeSetting<Material> material;
    public final ModeSetting<Finish> finish;
    public final SliderSetting dropSize;
    public final SliderSetting mergeStrength;
    public final BooleanSetting puddles;
    public final ModeSetting<Quality> quality;
    private final GroundCache ground = new GroundCache();
    private TrailFrame groundFrame;
    private final Rng rng = new Rng();
    private int lastDrops;
    private int lastPuddles;
    private int lastSplashes;
    private int lastMode = -1;
    private int dropPoints;
    private int dropTris;
    private int floorPoints;
    private int floorTris;
    private double dropCell;
    private double floorCell;
    private double spreadX;
    private double spreadY;
    private double spreadZ;
    private float lastAlpha;

    public MercuryStyle(TrailsModule module) {
        super(module, TrailStyle.MERCURY, MercuryStyle.spec().color("Tint", -2300950).signature(-4668208).length(1.2).anchor(TrailAnchor.WAIST, false));
        this.material = this.materialSetting(Material.CHROME, "What the drops are made of. Custom takes the Tint, with a finish.");
        this.finish = this.finishSetting(Finish.METALLIC, this.material);
        this.color.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return MercuryStyle.this.material.get() == Material.CUSTOM;
            }
        });
        this.doesNotApply(this.size, this.glow);
        this.dropSize = this.setting(new SliderSetting("mercury.dropSize", "Drop Size", "How big the drops are.", 50.0, 150.0, 100.0, 5.0).unit("%"));
        this.mergeStrength = this.setting(new SliderSetting("mercury.mergeStrength", "Merge Strength", "How readily nearby drops flow into one.", 0.0, 100.0, 60.0, 1.0).unit("%"));
        this.puddles = this.setting(new BooleanSetting("mercury.puddles", "Puddles", "Landing drops splash into small mirror puddles that ripple and shrink away.", true));
        this.quality = this.setting(new ModeSetting<Quality>("mercury.quality", "Quality", "How fine the liquid's surface is.", Quality.class, Quality.MEDIUM).style(ModeSetting.Style.CHIPS));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.dropSize);
    }

    @Override
    protected TrailStyleBase.Store newStore() {
        return new Pools(this);
    }

    @Override
    public int passes() {
        return this.material.get().translucent(this.finish.get()) ? FxPass.TRANSLUCENT.bit() : FxPass.SOLID.bit();
    }

    @Override
    public void update(TrailFrame f) {
        this.groundFrame = f;
        super.update(f);
    }

    @Override
    public void renderPass(PlayerTrail p, TrailFrame f, FxPass pass) {
        if (p.ghost || !this.spawnPass(pass)) {
            return;
        }
        this.groundFrame = f;
        Pools all = (Pools)this.store(f);
        Pool pool = all.of(p);
        pool.seen = all.clock;
        pool.alpha = this.opacity.getFloat() / 100.0f * p.alpha;
        pool.tint = this.tint;
        pool.light = this.matLight;
        pool.reduced = p.reduced;
        pool.self = p.self;
        pool.anchorX = Math.floor(p.headX / 4.0) * 4.0;
        pool.anchorY = Math.floor(p.headY / 4.0) * 4.0;
        pool.anchorZ = Math.floor(p.headZ / 4.0) * 4.0;
        this.drip(p, f, pool);
    }

    @Override
    public void renderPiecesPass(TrailFrame f, FxPass pass) {
        Pools all = (Pools)f.store(this.type);
        if (all == null) {
            return;
        }
        for (int i = 0; i < all.count; ++i) {
            this.draw(f, all.list[i], pass);
        }
    }

    private void drip(PlayerTrail p, TrailFrame f, Pool pool) {
        int due = this.piecesDue(p, 1.6, 2);
        if (due == 0) {
            return;
        }
        double yaw = Math.toRadians(p.pose.bodyYaw);
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double r0 = 0.065 * (double)this.dropSize.getFloat() / 100.0 * (double)p.widthScale;
        pool.merge = this.mergeStrength.getFloat() / 100.0f;
        pool.makesPuddles = this.puddles.get();
        for (int i = 0; i < due && pool.drops < 24 && !this.module.piecesFull(f); ++i) {
            this.rng.seed((int)(f.now * 6151.0) + i * 97 + p.entityId * 41);
            double side = (double)this.rng.signed() * 0.2;
            ++pool.drops;
            pool.dx[k] = p.headX - fx * 0.15 + fz * side;
            pool.dy[k] = p.headY - 0.05 + (double)this.rng.signed() * 0.08;
            pool.dz[k] = p.headZ - fz * 0.15 - fx * side;
            pool.dvx[k] = -fx * (0.3 + (double)this.rng.next() * 0.4) + fz * (double)this.rng.signed() * 0.25;
            pool.dvy[k] = (double)this.rng.next() * 0.6;
            pool.dvz[k] = -fz * (0.3 + (double)this.rng.next() * 0.4) - fx * (double)this.rng.signed() * 0.25;
            pool.dr[k] = r0 * (0.75 + (double)this.rng.next() * 0.5);
            pool.dage[k] = 0.0f;
        }
    }

    void step(Pool p, float dt) {
        float pull = p.merge * 3.0f;
        if (pull > 0.0f) {
            for (int a = 0; a < p.drops; ++a) {
                for (int b = a + 1; b < p.drops; ++b) {
                    double ex = p.dx[b] - p.dx[a];
                    double ey = p.dy[b] - p.dy[a];
                    double ez = p.dz[b] - p.dz[a];
                    double d2 = ex * ex + ey * ey + ez * ez;
                    double reach = (p.dr[a] + p.dr[b]) * 2.2;
                    if (d2 > reach * reach || d2 < 1.0E-8) continue;
                    double d = Math.sqrt(d2);
                    double k = (double)pull * (1.0 - d / reach) * (double)dt / d;
                    int n = a;
                    p.dvx[n] = p.dvx[n] + ex * k;
                    int n2 = a;
                    p.dvy[n2] = p.dvy[n2] + ey * k;
                    int n3 = a;
                    p.dvz[n3] = p.dvz[n3] + ez * k;
                    int n4 = b;
                    p.dvx[n4] = p.dvx[n4] - ex * k;
                    int n5 = b;
                    p.dvy[n5] = p.dvy[n5] - ey * k;
                    int n6 = b;
                    p.dvz[n6] = p.dvz[n6] - ez * k;
                }
            }
        }
        double drag = Math.exp(-0.8 * (double)dt);
        int i = 0;
        while (i < p.drops) {
            boolean landed;
            int n = i;
            p.dage[n] = p.dage[n] + dt;
            int n7 = i;
            p.dvx[n7] = p.dvx[n7] * drag;
            int n8 = i;
            p.dvz[n8] = p.dvz[n8] * drag;
            int n9 = i;
            p.dvy[n9] = p.dvy[n9] - 12.0 * (double)dt;
            int n10 = i;
            p.dx[n10] = p.dx[n10] + p.dvx[i] * (double)dt;
            int n11 = i;
            p.dy[n11] = p.dy[n11] + p.dvy[i] * (double)dt;
            int n12 = i;
            p.dz[n12] = p.dz[n12] + p.dvz[i] * (double)dt;
            double g = this.groundUnder(p.dx[i], p.dy[i] + 0.5, p.dz[i]);
            boolean bl = landed = !Double.isNaN(g) && p.dy[i] - p.dr[i] * 0.6 <= g;
            if (landed || p.dage[i] > 3.0f) {
                if (landed) {
                    this.splash(p, i, g);
                }
                MercuryStyle.removeDrop(p, i);
                continue;
            }
            ++i;
        }
        i = 0;
        while (i < p.puddles) {
            int n = i;
            p.page[n] = p.page[n] + dt;
            if (p.page[i] >= 1.0f) {
                int last = --p.puddles;
                p.px[i] = p.px[last];
                p.py[i] = p.py[last];
                p.pz[i] = p.pz[last];
                p.pr[i] = p.pr[last];
                p.page[i] = p.page[last];
                p.pphase[i] = p.pphase[last];
                continue;
            }
            ++i;
        }
        i = 0;
        while (i < p.splashes) {
            double g;
            int n = i;
            p.sage[n] = p.sage[n] + dt;
            int n13 = i;
            p.svy[n13] = p.svy[n13] - 12.0 * (double)dt;
            int n14 = i;
            p.sx[n14] = p.sx[n14] + p.svx[i] * (double)dt;
            int n15 = i;
            p.sy[n15] = p.sy[n15] + p.svy[i] * (double)dt;
            int n16 = i;
            p.sz[n16] = p.sz[n16] + p.svz[i] * (double)dt;
            double d = g = p.svy[i] < 0.0 ? this.groundUnder(p.sx[i], p.sy[i] + 0.3, p.sz[i]) : Double.NaN;
            if (p.sage[i] >= 0.5f || !Double.isNaN(g) && p.sy[i] <= g) {
                int last = --p.splashes;
                p.sx[i] = p.sx[last];
                p.sy[i] = p.sy[last];
                p.sz[i] = p.sz[last];
                p.svx[i] = p.svx[last];
                p.svy[i] = p.svy[last];
                p.svz[i] = p.svz[last];
                p.sr[i] = p.sr[last];
                p.sage[i] = p.sage[last];
                continue;
            }
            ++i;
        }
    }

    private double groundUnder(double x, double y, double z) {
        return this.ground.surface(this.groundFrame == null ? null : this.groundFrame.world, x, y, z, 0.6, 4.0);
    }

    private void splash(Pool p, int i, double g) {
        int k;
        double r = p.dr[i];
        if (p.makesPuddles) {
            int into = -1;
            for (k = 0; k < p.puddles && into < 0; ++k) {
                double ex = p.px[k] - p.dx[i];
                double ez = p.pz[k] - p.dz[i];
                if (!(ex * ex + ez * ez < p.pr[k] * p.pr[k] * 1.5) || !(Math.abs(p.py[k] - g) < 0.2)) continue;
                into = k;
            }
            if (into >= 0) {
                p.pr[into] = Math.min(p.pr[into] * 1.15, r * (double)2.6f * 2.0);
                p.page[into] = Math.min(p.page[into], 0.25f);
            } else if (p.puddles < 10) {
                k = p.puddles++;
                p.px[k] = p.dx[i];
                p.py[k] = g;
                p.pz[k] = p.dz[i];
                p.pr[k] = r * (double)2.6f;
                p.page[k] = 0.0f;
                p.pphase[k] = (float)((double)p.dage[i] * 31.0 % 6.283);
            }
        }
        int n = p.self ? 2 + ((int)((double)p.dage[i] * 97.0) & 1) : 1;
        for (k = 0; k < n && p.splashes < 12; ++k) {
            ++p.splashes;
            double a = (double)k * 2.4 + (double)p.dage[i] * 13.0;
            p.sx[s] = p.dx[i];
            p.sy[s] = g + r * 0.5;
            p.sz[s] = p.dz[i];
            p.svx[s] = (double)MathHelper.func_76134_b((float)((float)a)) * 0.7;
            p.svy[s] = 1.3 + 0.4 * (double)k;
            p.svz[s] = (double)MathHelper.func_76126_a((float)((float)a)) * 0.7;
            p.sr[s] = r * (0.35 + 0.1 * (double)k);
            p.sage[s] = 0.0f;
        }
    }

    private static void removeDrop(Pool p, int i) {
        int last = --p.drops;
        p.dx[i] = p.dx[last];
        p.dy[i] = p.dy[last];
        p.dz[i] = p.dz[last];
        p.dvx[i] = p.dvx[last];
        p.dvy[i] = p.dvy[last];
        p.dvz[i] = p.dvz[last];
        p.dr[i] = p.dr[last];
        p.dage[i] = p.dage[last];
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void draw(TrailFrame f, Pool pool, FxPass pass) {
        Material m;
        int i;
        boolean mine;
        boolean bl = mine = pool.self && !f.preview;
        if (mine) {
            this.lastDrops = pool.drops;
            this.lastPuddles = pool.puddles;
            this.lastSplashes = pool.splashes;
        }
        if (pool.size() == 0 || pool.alpha <= 0.002f) {
            return;
        }
        Liquid.Field fl = pool.field;
        Liquid.Field floor = pool.floor;
        fl.plain = pool.reduced;
        floor.plain = pool.reduced;
        fl.begin(1.5 + 0.9 * (double)pool.merge);
        floor.begin(1.5 + 0.9 * (double)pool.merge);
        float alpha = pool.alpha;
        double vx = f.viewX;
        double vy = f.viewY;
        double vz = f.viewZ;
        for (i = 0; i < pool.drops; ++i) {
            double grow = Easing.outCubic(Easing.clamp01(pool.dage[i] / 0.12f));
            double speed = Math.sqrt(pool.dvx[i] * pool.dvx[i] + pool.dvy[i] * pool.dvy[i] + pool.dvz[i] * pool.dvz[i]);
            double stretch = 1.0 / (1.0 + Math.min(0.6, speed * 0.08));
            fl.ball(pool.dx[i] - vx, pool.dy[i] - vy, pool.dz[i] - vz, pool.dr[i] * (0.4 + 0.6 * grow), 1.0, pool.dvx[i], pool.dvy[i], pool.dvz[i], stretch);
        }
        for (i = 0; i < pool.puddles; ++i) {
            float age = pool.page[i];
            double spread = Easing.outCubic(Easing.clamp01(age / 0.15f));
            double shrink = 1.0 - (double)Easing.smoothstep(0.45f, 1.0f, age);
            double ripple = 1.0 + 0.09 * (double)MathHelper.func_76126_a((float)(age * 22.0f + pool.pphase[i])) * Math.exp((double)(-age) * 3.0);
            double r = pool.pr[i] * (0.4 + 0.6 * spread) * ripple * shrink;
            if (!(r > 0.01)) continue;
            floor.ball(pool.px[i] - vx, pool.py[i] + r * 0.06 - vy, pool.pz[i] - vz, r, 1.0, 0.0, 1.0, 0.0, 4.5);
        }
        for (i = 0; i < pool.splashes; ++i) {
            fl.ball(pool.sx[i] - vx, pool.sy[i] - vy, pool.sz[i] - vz, pool.sr[i] * (1.0 - 0.5 * (double)pool.sage[i] / 0.5), 1.0, pool.svx[i], pool.svy[i], pool.svz[i], 0.85);
        }
        if (fl.balls() == 0 && floor.balls() == 0) {
            return;
        }
        Material material = m = pool.tint != 0 ? Material.CUSTOM : this.material.get();
        int tintCol = pool.tint != 0 ? pool.tint | 0xFF000000 : (m == Material.CUSTOM ? this.color.getColor(0.5f) | 0xFF000000 : -1);
        double ax = pool.anchorX - vx;
        double ay = pool.anchorY - vy;
        double az = pool.anchorZ - vz;
        double ex = pool.anchorX + 2.0 - f.eyeX;
        double ey = pool.anchorY + 2.0 - f.eyeY;
        double ez = pool.anchorZ + 2.0 - f.eyeZ;
        double cell = 0.065 * (double)this.dropSize.getFloat() / 100.0 * (pool.self ? this.quality.get().cell : Math.max(this.quality.get().cell, Quality.LOW.cell));
        MeshBatch.begin(m, pool.tint != 0 ? Finish.METALLIC : this.finish.get(), pool.light, 0.25f, -1, false, pass == FxPass.SOLID);
        try {
            double d2 = ex * ex + ey * ey + ez * ez;
            if (fl.balls() > 0) {
                fl.mesh(cell, ax, ay, az, d2, alpha, tintCol, null);
            }
            if (floor.balls() > 0) {
                floor.mesh(cell * 2.2, ax, ay, az, d2, alpha, tintCol, null);
            }
        }
        finally {
            MeshBatch.end();
        }
        if (mine) {
            int i2;
            this.lastMode = fl.balls() > 0 ? fl.lastMode : floor.lastMode;
            this.dropPoints = fl.balls() > 0 ? fl.lastPoints : 0;
            this.dropCell = fl.balls() > 0 ? fl.lastCell : 0.0;
            this.dropTris = fl.balls() > 0 ? fl.lastTriangles : 0;
            this.floorPoints = floor.balls() > 0 ? floor.lastPoints : 0;
            this.floorCell = floor.balls() > 0 ? floor.lastCell : 0.0;
            this.floorTris = floor.balls() > 0 ? floor.lastTriangles : 0;
            this.lastAlpha = alpha;
            double x0 = Double.MAX_VALUE;
            double y0 = Double.MAX_VALUE;
            double z0 = Double.MAX_VALUE;
            double x1 = -1.7976931348623157E308;
            double y1 = -1.7976931348623157E308;
            double z1 = -1.7976931348623157E308;
            for (i2 = 0; i2 < pool.drops; ++i2) {
                x0 = Math.min(x0, pool.dx[i2]);
                x1 = Math.max(x1, pool.dx[i2]);
                y0 = Math.min(y0, pool.dy[i2]);
                y1 = Math.max(y1, pool.dy[i2]);
                z0 = Math.min(z0, pool.dz[i2]);
                z1 = Math.max(z1, pool.dz[i2]);
            }
            for (i2 = 0; i2 < pool.splashes; ++i2) {
                x0 = Math.min(x0, pool.sx[i2]);
                x1 = Math.max(x1, pool.sx[i2]);
                y0 = Math.min(y0, pool.sy[i2]);
                y1 = Math.max(y1, pool.sy[i2]);
                z0 = Math.min(z0, pool.sz[i2]);
                z1 = Math.max(z1, pool.sz[i2]);
            }
            boolean any = pool.drops + pool.splashes > 0;
            this.spreadX = any ? x1 - x0 : 0.0;
            this.spreadY = any ? y1 - y0 : 0.0;
            this.spreadZ = any ? z1 - z0 : 0.0;
        }
    }

    @Override
    public String stateForTest() {
        String how = this.lastMode == 0 ? "meshed" : (this.lastMode == 1 ? "its last mesh" : (this.lastMode == 2 ? "spheres" : "nothing"));
        return String.format(Locale.ROOT, "%s, drops %.0f%%, merge %.0f%%, puddles %s, %s quality; %d drop(s), %d puddle(s), %d splash(es), %s (drops: %d points, cell %.3f, %d triangles, spread %.2f x %.2f x %.2f; puddles: %d points, cell %.3f, %d triangles; opacity %.2f)", this.material.get().displayName(), Float.valueOf(this.dropSize.getFloat()), Float.valueOf(this.mergeStrength.getFloat()), this.puddles.get() ? "on" : "off", this.quality.get().displayName(), this.lastDrops, this.lastPuddles, this.lastSplashes, how, this.dropPoints, this.dropCell, this.dropTris, this.spreadX, this.spreadY, this.spreadZ, this.floorPoints, this.floorCell, this.floorTris, Float.valueOf(this.lastAlpha));
    }

    private static final class Pools
    implements TrailStyleBase.Store {
        Pool[] list = new Pool[8];
        int count;
        final MercuryStyle style;
        double clock;

        Pools(MercuryStyle style) {
            this.style = style;
        }

        Pool of(PlayerTrail t) {
            for (int i = 0; i < this.count; ++i) {
                if (this.list[i].owner != t) continue;
                return this.list[i];
            }
            if (this.count == this.list.length) {
                this.list = Arrays.copyOf(this.list, this.count * 2);
            }
            Pool pool = new Pool(t);
            this.list[this.count++] = pool;
            Pool p = pool;
            p.seen = this.clock;
            return p;
        }

        @Override
        public void update(float dt) {
            this.clock += (double)dt;
            int i = 0;
            while (i < this.count) {
                Pool p = this.list[i];
                if (this.clock - p.seen > 2.0 && p.size() == 0) {
                    this.list[i] = this.list[--this.count];
                    this.list[this.count] = null;
                    continue;
                }
                if (dt > 0.0f) {
                    this.style.step(p, Math.min(dt, 0.1f));
                }
                ++i;
            }
        }

        @Override
        public int size() {
            int n = 0;
            for (int i = 0; i < this.count; ++i) {
                n += this.list[i].size();
            }
            return n;
        }

        @Override
        public void clear() {
            Arrays.fill(this.list, 0, this.count, null);
            this.count = 0;
        }
    }

    private static final class Pool {
        final PlayerTrail owner;
        final Liquid.Field field = new Liquid.Field(36);
        final Liquid.Field floor = new Liquid.Field(10);
        double seen;
        int drops;
        int puddles;
        int splashes;
        float alpha = 1.0f;
        float light = 1.0f;
        int tint;
        boolean reduced;
        double anchorX;
        double anchorY;
        double anchorZ;
        final double[] dx = new double[24];
        final double[] dy = new double[24];
        final double[] dz = new double[24];
        final double[] dvx = new double[24];
        final double[] dvy = new double[24];
        final double[] dvz = new double[24];
        final double[] dr = new double[24];
        final float[] dage = new float[24];
        final double[] px = new double[10];
        final double[] py = new double[10];
        final double[] pz = new double[10];
        final double[] pr = new double[10];
        final float[] page = new float[10];
        final float[] pphase = new float[10];
        final double[] sx = new double[12];
        final double[] sy = new double[12];
        final double[] sz = new double[12];
        final double[] svx = new double[12];
        final double[] svy = new double[12];
        final double[] svz = new double[12];
        final double[] sr = new double[12];
        final float[] sage = new float[12];
        float merge = 0.6f;
        boolean makesPuddles = true;
        boolean self;

        Pool(PlayerTrail owner) {
            this.owner = owner;
        }

        int size() {
            return this.drops + this.puddles + this.splashes;
        }
    }

    public static enum Quality implements Displayable
    {
        LOW("Low", "Coarse drops, the least work", 0.9),
        MEDIUM("Medium", "Round drops", 0.65),
        HIGH("High", "The smoothest surface", 0.5);

        private final String displayName;
        private final String description;
        final double cell;

        private Quality(String displayName, String description, double cell) {
            this.displayName = displayName;
            this.description = description;
            this.cell = cell;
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


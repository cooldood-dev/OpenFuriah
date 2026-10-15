/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.kit.Comic;
import com.furiah.visuals.fx.kit.Halftone;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.trail.GroundCache;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class CartoonDustStyle
extends TrailStyleBase {
    private static final int MAX_PUFFS = 240;
    private static final float PUFF = 0.42f;
    private static final float SKID = 1.8f;
    private static final float POP_IN = 0.12f;
    private static final float POP_OUT = 0.14f;
    private static final float PUFF_WIND = 0.3f;
    public final ColorSetting outline;
    public final SliderSetting puffSize;
    public final SliderSetting outlineWidth;
    public final BooleanSetting halftone;
    public final BooleanSetting popOut;
    public final BooleanSetting skid;
    public final BooleanSetting actionLines;
    private final Rng rng = new Rng();
    private final GroundCache ground = new GroundCache();
    private int linesShown;
    private int linesCounting;
    private double linesFrame = -1.0;

    public CartoonDustStyle(TrailsModule module) {
        super(module, TrailStyle.CARTOON_DUST, CartoonDustStyle.spec().color("Puffs", -725535).signature(-2503240).length(0.8).anchor(TrailAnchor.FEET, true));
        this.outline = this.signatureColor("outline", "Outline", "The puffs' bold outlines and the action lines.", -15658735, -12965302);
        this.doesNotApply(this.size, this.glow);
        this.puffSize = this.setting(new SliderSetting("cartoon_dust.puffSize", "Puff Size", "How big the dust clouds are.", 50.0, 150.0, 100.0, 5.0).unit("%"));
        this.outlineWidth = this.setting(new SliderSetting("cartoon_dust.outlineWidth", "Outline Width", "How bold the outlines are.", 50.0, 200.0, 100.0, 5.0).unit("%"));
        this.halftone = this.setting(new BooleanSetting("cartoon_dust.halftone", "Halftone Shading", "Printed halftone dots in the puffs' shade.", true));
        this.popOut = this.setting(new BooleanSetting("cartoon_dust.popOut", "Pop Out", "The puffs pop like bubbles at the end (off: they fade).", true));
        this.skid = this.setting(new BooleanSetting("cartoon_dust.skid", "Skid Clouds", "Sharp turns kick up a bigger cloud.", true));
        this.actionLines = this.setting(new BooleanSetting("cartoon_dust.actionLines", "Action Lines", "Short motion lines behind you while sprinting.", true));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.puffSize);
    }

    @Override
    protected TrailStyleBase.Store newStore() {
        return new Puffs();
    }

    @Override
    public void update(TrailFrame f) {
        Puffs d = (Puffs)f.store(this.type);
        if (d != null && d.n > 0) {
            float[] w = this.breeze(f, f.eyeX, f.eyeY, f.eyeZ, 0.3f);
            d.wx = w[0];
            d.wy = w[1];
            d.wz = w[2];
        }
        super.update(f);
    }

    @Override
    public int passes() {
        return FxPass.TRANSLUCENT.bit();
    }

    @Override
    public void renderPass(PlayerTrail p, TrailFrame f, FxPass pass) {
        int extra;
        if (p.ghost) {
            return;
        }
        if (this.actionLines.get() && !p.reduced && p.growing && p.speed > 5.0f) {
            this.lines(p, f);
        }
        if (!this.spawnPass(pass)) {
            return;
        }
        double yaw = Math.toRadians(p.pose.bodyYaw);
        float fx = (float)(-Math.sin(yaw));
        float fz = (float)Math.cos(yaw);
        int due = this.piecesDue(p, 3.0, 6);
        int n = extra = this.skid.get() && p.growing ? this.turnSkid(p, f) : 0;
        if (due == 0 && extra == 0) {
            return;
        }
        Puffs d = (Puffs)this.store(f);
        float w0 = 0.42f * this.puffSize.getFloat() / 100.0f * p.widthScale;
        float life = this.lengthNow(p.speed);
        for (int i = 0; i < due + extra && !this.module.piecesFull(f); ++i) {
            boolean big = i >= due;
            this.rng.seed((int)(f.now * 5231.0) + i * 109 + p.entityId * 23);
            float side = this.rng.signed();
            double x = p.headX - (double)fx * 0.25 + (double)(fz * side) * (big ? 0.35 : 0.18);
            double z = p.headZ - (double)fz * 0.25 - (double)(fx * side) * (big ? 0.35 : 0.18);
            double g = this.ground.surface(f.world, x, p.headY + 0.4, z, 0.6, 2.0);
            double y = (Double.isNaN(g) ? p.headY : g) + 0.12 + (double)this.rng.next() * 0.1;
            if (f.nearFade(x, y, z) < 0.4f) continue;
            int k = d.add();
            d.x[k] = x;
            d.y[k] = y;
            d.z[k] = z;
            float back = big ? 0.3f : 0.5f + this.rng.next() * 0.4f;
            d.vx[k] = -fx * back + fz * side * 0.3f;
            d.vz[k] = -fz * back - fx * side * 0.3f;
            d.vy[k] = 0.2f + this.rng.next() * 0.3f;
            d.born[k] = d.clock;
            d.life[k] = life * (big ? 1.2f : 0.6f + this.rng.next() * 0.4f);
            d.size[k] = w0 * (big ? 1.8f : 0.8f + this.rng.next() * 0.4f);
            d.turn[k] = this.rng.signed() * 0.4f;
            d.alpha[k] = this.opacity.getFloat() / 100.0f * p.alpha;
            d.spot[k] = this.rng.next();
            d.speed[k] = p.speed;
            d.shape[k] = (int)(this.rng.next() * 1000.0f);
            d.tint[k] = this.tint;
            d.far[k] = p.reduced;
        }
    }

    private int turnSkid(PlayerTrail p, TrailFrame f) {
        PlayerTrail.StyleState st = p.style;
        float yaw = p.pose.bodyYaw;
        if (f.now - st.vars[2] > 0.25) {
            double before = st.vars[1];
            st.vars[1] = yaw;
            st.vars[2] = f.now;
            float turn = Math.abs((float)((((double)yaw - before) % 360.0 + 540.0) % 360.0 - 180.0));
            if (turn > 55.0f && f.now - st.vars[0] > 0.45 && p.speed > 3.5f) {
                st.vars[0] = f.now;
                return 3;
            }
        }
        return 0;
    }

    private void lines(PlayerTrail p, TrailFrame f) {
        double fz;
        double yaw = Math.toRadians(p.pose.bodyYaw);
        double fx = -Math.sin(yaw);
        double sx = fz = Math.cos(yaw);
        double sz = -fx;
        int ink = this.outlineColor() | 0xFF000000;
        float op = this.opacity.getFloat() / 100.0f * p.alpha;
        for (int i = 0; i < 3; ++i) {
            double phase = f.now * 6.5 + (double)i * 2.1;
            double cyc = phase - Math.floor(phase);
            if (cyc > 0.55) continue;
            float a = op * (float)Math.sin(Math.PI * cyc / 0.55);
            double off = (double)(i - 1) * 0.22;
            double h = 0.25 + (double)i * 0.28;
            double x0 = p.headX - fx * 0.45 + sx * off;
            double y0 = p.headY + h;
            double z0 = p.headZ - fz * 0.45 + sz * off;
            double len = 0.5 + 0.15 * (double)i;
            float near = f.nearFade(x0, y0, z0);
            if (a * near <= 0.02f) continue;
            for (int k = 0; k < 3; ++k) {
                double t = (double)k / 2.0;
                Vfx.X[k] = x0 - fx * len * t - f.viewX;
                Vfx.Y[k] = y0 - f.viewY;
                Vfx.Z[k] = z0 - fz * len * t - f.viewZ;
                Vfx.W[k] = (float)(0.035 * (k == 0 ? 1.0 : (k == 1 ? 0.7 : 0.1)));
                Vfx.C[k] = ColorUtil.mulAlpha(ink, a * near);
            }
            Vfx.ribbon(Textures.LINE_CORE, 3, false);
            if (!p.self || f.preview) continue;
            if (f.now != this.linesFrame) {
                this.linesShown = this.linesCounting;
                this.linesCounting = 0;
                this.linesFrame = f.now;
            }
            ++this.linesCounting;
        }
    }

    private int outlineColor() {
        return this.tint != 0 ? ColorUtil.shade(this.tint, 0.25f) : this.outline.getColor(0.5f);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPiecesPass(TrailFrame f, FxPass pass) {
        boolean dots;
        Puffs d = (Puffs)f.store(this.type);
        if (d == null || d.n == 0) {
            return;
        }
        int i = 0;
        while (i < d.n) {
            double dx = d.x[i] - f.eyeX;
            double dy = d.y[i] - f.eyeY;
            double dz = d.z[i] - f.eyeZ;
            d.dist[i] = dx * dx + dy * dy + dz * dz;
            for (int j = i; j > 0 && d.dist[d.order[j - 1]] < d.dist[i]; --j) {
                d.order[j] = d.order[j - 1];
            }
            d.order[j] = i++;
        }
        Camera cam = Vfx.camera();
        int ink = this.outline.getColor(0.5f) | 0xFF000000;
        float lineW = this.outlineWidth.getFloat() / 100.0f;
        RenderState.translucent(false);
        this.puffs(f, d, cam, ink, lineW, true);
        boolean bl = dots = this.halftone.get() && Halftone.usable();
        if (dots) {
            Vfx.flush();
            float period = Math.max(3.0f, (float)Minecraft.func_71410_x().field_71440_d / 200.0f);
            Halftone.begin(period, ink & 0xFFFFFF | 0x99000000, 1.0f);
        }
        try {
            this.puffs(f, d, cam, ink, lineW, false);
            Vfx.flush();
        }
        finally {
            if (dots) {
                Halftone.end();
            }
        }
    }

    private void puffs(TrailFrame f, Puffs d, Camera cam, int ink, float lineW, boolean far) {
        for (int o = 0; o < d.n; ++o) {
            int i = d.order[o];
            if (d.far[i] != far) continue;
            float age = d.clock - d.born[i];
            float u = Math.min(1.0f, age / Math.max(0.05f, d.life[i]));
            double x = d.x[i];
            double y = d.y[i];
            double z = d.z[i];
            float scale = Easing.outBack(Easing.clamp01(age / 0.12f), 2.6f) * (0.35f + 0.65f * Easing.clamp01(age / 0.12f));
            scale *= 1.0f + 0.3f * u;
            float a = d.alpha[i] * f.nearFade(x, y, z) * f.fog(x, y, z);
            if (this.popOut.get()) {
                float q = Easing.clamp01((u - 0.86f) / 0.14f);
                scale *= q < 0.4f ? 1.0f + 0.35f * (q / 0.4f) : 1.35f * (1.0f - Easing.smoothstep(0.4f, 1.0f, q));
            } else {
                a *= 1.0f - Easing.smoothstep(0.55f, 1.0f, u);
            }
            if (a <= 0.01f || scale <= 0.01f) continue;
            int fill = CartoonDustStyle.lit(d.tint[i] != 0 ? d.tint[i] : this.colorAt(d.spot[i], u, d.speed[i], f.colorTime, 0.0f), f, x, y, z) | 0xFF000000;
            int line = d.tint[i] != 0 ? ColorUtil.shade(d.tint[i], 0.25f) | 0xFF000000 : ink;
            double w = d.size[i] * scale;
            Comic.puff(d.shape[i], x - f.viewX, y - f.viewY, z - f.viewZ, cam.rightX, cam.rightY, cam.rightZ, cam.upX, cam.upY, cam.upZ, w, w * 0.82, d.turn[i], ColorUtil.mulAlpha(fill, a), ColorUtil.mulAlpha(line, a), lineW);
        }
    }

    @Override
    public String stateForTest() {
        return String.format(Locale.ROOT, "puff %.0f%%, outline %.0f%%, halftone %s (%s), pop out %s, skid %s, lines %s (%d of yours drawn lately)", Float.valueOf(this.puffSize.getFloat()), Float.valueOf(this.outlineWidth.getFloat()), this.halftone.get() ? "on" : "off", Halftone.usable() ? "shader" : "printed", this.popOut.get() ? "on" : "off", this.skid.get() ? "on" : "off", this.actionLines.get() ? "on" : "off", Math.max(this.linesShown, this.linesCounting));
    }

    static final class Puffs
    implements TrailStyleBase.Store {
        final double[] x = new double[240];
        final double[] y = new double[240];
        final double[] z = new double[240];
        final float[] vx = new float[240];
        final float[] vy = new float[240];
        final float[] vz = new float[240];
        final float[] born = new float[240];
        final float[] life = new float[240];
        final float[] size = new float[240];
        final float[] turn = new float[240];
        final float[] alpha = new float[240];
        final float[] spot = new float[240];
        final float[] speed = new float[240];
        final int[] shape = new int[240];
        final int[] tint = new int[240];
        final int[] order = new int[240];
        final boolean[] far = new boolean[240];
        final double[] dist = new double[240];
        int n;
        int oldest;
        float clock;
        float wx;
        float wy;
        float wz;

        Puffs() {
        }

        int add() {
            if (this.n < 240) {
                return this.n++;
            }
            int i = this.oldest;
            this.oldest = (this.oldest + 1) % 240;
            return i;
        }

        @Override
        public void update(float dt) {
            this.clock += dt;
            if (dt <= 0.0f) {
                return;
            }
            float damp = (float)Math.exp(-3.0 * (double)dt);
            int w = 0;
            for (int i = 0; i < this.n; ++i) {
                if (this.clock - this.born[i] >= this.life[i]) continue;
                int n = i;
                this.vx[n] = this.vx[n] * damp;
                int n2 = i;
                this.vy[n2] = this.vy[n2] * damp;
                int n3 = i;
                this.vz[n3] = this.vz[n3] * damp;
                int n4 = i;
                this.x[n4] = this.x[n4] + (double)((this.vx[i] + this.wx) * dt);
                int n5 = i;
                this.y[n5] = this.y[n5] + (double)((this.vy[i] + this.wy) * dt);
                int n6 = i;
                this.z[n6] = this.z[n6] + (double)((this.vz[i] + this.wz) * dt);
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
            this.size[b] = this.size[a];
            this.turn[b] = this.turn[a];
            this.alpha[b] = this.alpha[a];
            this.spot[b] = this.spot[a];
            this.speed[b] = this.speed[a];
            this.shape[b] = this.shape[a];
            this.tint[b] = this.tint[a];
            this.far[b] = this.far[a];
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
}


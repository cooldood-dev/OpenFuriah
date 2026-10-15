/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.targetaura.effects;

import com.furiah.visuals.fx.kit.Paper;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.targetaura.AuraEffect;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;

public final class PaperCranesEffect
extends AuraEffect {
    private static final int[] PASTELS = new int[]{-4855081, -3682582, -9535, -1904437, -801541, -6241025, -3672, -14619};
    public final ModeSetting<PaperColors> paperColors;
    public final SliderSetting cranes;
    public final ModeSetting<Flight> flight;
    public final SliderSetting flapSpeed;
    public final BooleanSetting perch;
    public final BooleanSetting paperTexture;
    private static final int MAX_CRANES = 9;
    private final Paper.Pose pose = new Paper.Pose();
    private final double[] cx = new double[9];
    private final double[] cy = new double[9];
    private final double[] cz = new double[9];
    private final double[] fx = new double[9];
    private final double[] fy = new double[9];
    private final double[] fz = new double[9];
    private final double[] ux = new double[9];
    private final double[] uy = new double[9];
    private final double[] uz = new double[9];
    private final double[] rx = new double[9];
    private final double[] ry = new double[9];
    private final double[] rz = new double[9];
    private final double[] scale = new double[9];
    private final double[] fold = new double[9];
    private final double[] flap = new double[9];
    private final float[] alphaOf = new float[9];
    private final int[] colorOf = new int[9];
    private final double[] path = new double[3];
    private final double[] pathA = new double[3];
    private final double[] pathB = new double[3];
    private int count;
    private final float[] hsb = new float[3];

    public PaperCranesEffect(TargetAuraModule module) {
        super(module, EffectType.PAPER_CRANES, "papercranes", new ColorSetting("papercranes.color", "Paper", "The cranes' paper (the first crane's in the pastel set).", ColorSetting.Mode.STATIC, -19294, -6241025, 1.0), true);
        this.paperColors = this.setting(new ModeSetting<PaperColors>("papercranes.paperColors", "Paper Colors", "Each crane a different pastel, all the Paper color, or the Paper color's hue turning across the flock.", PaperColors.class, PaperColors.PASTEL));
        this.cranes = this.look(this.setting(new SliderSetting("papercranes.cranes", "Cranes", "How many cranes fly round the target.", 3.0, 9.0, 6.0, 1.0)));
        this.flight = this.setting(new ModeSetting<Flight>("papercranes.flight", "Flight", "How the cranes fly: round the target, each its own way, or rising and dipping round it.", Flight.class, Flight.ORBIT).style(ModeSetting.Style.CHIPS));
        this.flapSpeed = this.look(this.setting(new SliderSetting("papercranes.flapSpeed", "Flap Speed", "How fast the wings beat.", 50.0, 200.0, 100.0, 5.0).unit("%")));
        this.perch = this.setting(new BooleanSetting("papercranes.perch", "Perch", "Now and then a crane lands on the target's shoulder for a moment.", true));
        this.paperTexture = this.setting(new BooleanSetting("papercranes.paperTexture", "Paper Texture", "The fine fibers of the paper.", true));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(EffectContext c, FxPass pass) {
        int k;
        if (pass != FxPass.SOLID) {
            return;
        }
        float alpha = this.intensity(c);
        if (alpha <= 0.003f) {
            return;
        }
        this.layout(c);
        MeshBatch.begin(Material.CUSTOM, Finish.MATTE, c.light, 0.08f, -1, false, true);
        for (k = 0; k < this.count; ++k) {
            this.crane(c, k, alpha);
        }
        MeshBatch.end();
        if (this.paperTexture.get()) {
            RenderState.decal(true);
            try {
                for (k = 0; k < this.count; ++k) {
                    this.fibersOn(c, k, alpha);
                }
            }
            finally {
                RenderState.decal(false);
            }
        }
    }

    private void layout(EffectContext c) {
        int n;
        double s = this.size(c);
        double t = c.time;
        double spd = this.speed();
        this.count = n = this.cranes.getInt();
        float out = c.outro;
        double perchEvery = 6.5;
        double perchLong = 3.0;
        long perchIndex = (long)Math.floor((t - 2.0) / perchEvery);
        double perchAt = t - 2.0 - (double)perchIndex * perchEvery;
        int percher = this.perch.get() && t > 2.0 && perchAt < perchLong ? (int)(perchIndex % (long)n) : -1;
        int base = this.color(c, 0.5f);
        for (int k = 0; k < n; ++k) {
            double beat;
            this.pathAt(c, k, n, t * spd, s, this.path);
            this.pathAt(c, k, n, t * spd - 0.05, s, this.pathA);
            this.pathAt(c, k, n, t * spd + 0.05, s, this.pathB);
            double px = this.path[0];
            double py = this.path[1];
            double pz = this.path[2];
            double hx = this.pathB[0] - this.pathA[0];
            double hy = this.pathB[1] - this.pathA[1];
            double hz = this.pathB[2] - this.pathA[2];
            double kx = this.pathB[0] - 2.0 * px + this.pathA[0];
            double kz = this.pathB[2] - 2.0 * pz + this.pathA[2];
            double sc = 0.13 * s;
            double hl = Math.sqrt(hx * hx + hz * hz) + 1.0E-9;
            double side = (kx * -hz + kz * hx) / hl;
            double bank = PaperCranesEffect.clamp(-side / Math.max(1.0E-4, hl * hl) * 1.6, -0.6, 0.6);
            if (k == percher) {
                double yaw = Math.toRadians(c.bodyYaw);
                side = (perchIndex & 1L) == 0L ? 1.0 : -1.0;
                double sx = c.x - Math.cos(yaw) * 0.3 * side;
                double sy = c.y + 1.42 + sc * 0.28;
                double sz = c.z - Math.sin(yaw) * 0.3 * side;
                double w = Easing.smoothstep(0.0f, 0.7f, (float)perchAt) * (1.0f - Easing.smoothstep(2.2f, 3.0f, (float)perchAt));
                px += (sx - px) * w;
                py += (sy - py) * w + Math.sin(w * Math.PI) * 0.25;
                pz += (sz - pz) * w;
                double fxs = -Math.sin(yaw);
                double fzs = Math.cos(yaw);
                hx += (fxs - hx) * w;
                hy *= 1.0 - w;
                hz += (fzs - hz) * w;
                bank *= 1.0 - w;
            }
            if ((hl = Math.sqrt(hx * hx + hy * hy + hz * hz)) < 1.0E-9) {
                hx = 1.0;
                hy = 0.0;
                hz = 0.0;
                hl = 1.0;
            }
            double r0x = -(hz /= hl);
            double r0z = hx /= hl;
            double rl = Math.sqrt(r0x * r0x + r0z * r0z) + 1.0E-9;
            double u0x = -(r0z /= rl) * (hy /= hl);
            double u0y = r0z * hx - (r0x /= rl) * hz;
            double u0z = r0x * hy;
            double cb = Math.cos(bank);
            double sb = Math.sin(bank);
            double rrx = r0x * cb + u0x * sb;
            double rry = u0y * sb;
            double rrz = r0z * cb + u0z * sb;
            double uux = u0x * cb - r0x * sb;
            double uuy = u0y * cb;
            double uuz = u0z * cb - r0z * sb;
            double introFold = Easing.inOutCubic(Easing.clamp01((t - 0.06 * (double)k) / 0.3));
            double unfold = Easing.smoothstep(0.0f, 0.45f, out);
            double f = introFold * (1.0 - unfold);
            if (out > 0.0f) {
                double fall = (double)(out * out) * 1.1;
                py -= fall;
                px += rrx * Math.sin((double)out * 9.0 + (double)k) * 0.12 * (double)out;
                pz += rrz * Math.sin((double)out * 9.0 + (double)k) * 0.12 * (double)out;
            }
            this.cx[k] = px;
            this.cy[k] = py;
            this.cz[k] = pz;
            double flatTurn = (1.0 - f) * (out > 0.0f ? (double)out * 4.0 + (double)k : 0.0);
            double ct = Math.cos(flatTurn);
            double st = Math.sin(flatTurn);
            this.fx[k] = hx * ct + rrx * st;
            this.fy[k] = hy * ct + rry * st;
            this.fz[k] = hz * ct + rrz * st;
            this.rx[k] = rrx * ct - hx * st;
            this.ry[k] = rry * ct - hy * st;
            this.rz[k] = rrz * ct - hz * st;
            this.ux[k] = uux;
            this.uy[k] = uuy;
            this.uz[k] = uuz;
            this.scale[k] = sc;
            this.fold[k] = f;
            double period = 1.2 / Math.max(0.25, (double)this.flapSpeed.getFloat() / 100.0 * spd);
            double cyc = (t + (double)k * 0.37) % period / period;
            double d = beat = cyc < 0.4 ? Math.sin(cyc / 0.4 * Math.PI * 2.0 * 2.0) * 0.85 : 0.18 + 0.05 * Math.sin(t * 2.0 + (double)k);
            if (k == percher) {
                double w = Easing.smoothstep(0.5f, 0.8f, (float)perchAt) * (1.0f - Easing.smoothstep(2.1f, 2.4f, (float)perchAt));
                beat += (0.95 - beat) * w;
            }
            this.flap[k] = beat;
            this.alphaOf[k] = (float)((double)c.keep.solid(px, py, pz) * (1.0 - (double)Easing.smoothstep(0.7f, 1.0f, out)));
            this.colorOf[k] = this.paperColor(base, k, n);
        }
    }

    public String stateForTest(EffectContext c) {
        this.layout(c);
        StringBuilder sb = new StringBuilder(this.count + " cranes, folded");
        for (int k = 0; k < this.count; ++k) {
            sb.append(String.format(Locale.ROOT, " %.2f", this.fold[k]));
        }
        double dx = this.cx[0] - c.x;
        double dz = this.cz[0] - c.z;
        sb.append(String.format(Locale.ROOT, "; crane 1 %.2f up, %.2f out", this.cy[0] - c.y, Math.sqrt(dx * dx + dz * dz)));
        return sb.toString();
    }

    private void pathAt(EffectContext c, int k, int n, double t, double s, double[] out) {
        double radius = 0.9 * (0.8 + 0.2 * s);
        double phase = Math.PI * 2 * (double)k / (double)n;
        double hk = PaperCranesEffect.hash(k, 41);
        double hk2 = PaperCranesEffect.hash(k, 43);
        switch (this.flight.get()) {
            case SWARM: {
                double a = t * (0.55 + 0.35 * hk) + phase * 1.7;
                double b = t * (0.37 + 0.25 * hk2) + phase;
                double r = radius * (0.8 + 0.25 * Math.sin(b * 1.3 + (double)k));
                out[0] = c.x + Math.cos(a) * r;
                out[1] = c.y + 1.15 + 0.5 * Math.sin(b) * (0.8 + 0.4 * hk);
                out[2] = c.z + Math.sin(a) * r;
                break;
            }
            case FIGURE_EIGHT: {
                double a = t * 0.8 + phase;
                double r = radius * (1.0 + 0.06 * Math.sin(a * 3.0 + (double)k));
                out[0] = c.x + Math.cos(a) * r;
                out[1] = c.y + 1.2 + 0.42 * Math.sin(2.0 * a);
                out[2] = c.z + Math.sin(a) * r;
                break;
            }
            default: {
                double a = t * (0.7 + 0.18 * hk) + phase;
                double r = radius * (1.0 + 0.08 * Math.sin(a * 2.0 + (double)k * 1.3));
                out[0] = c.x + Math.cos(a) * r;
                out[1] = c.y + 0.65 + 1.15 * (((double)k + 0.5) / (double)n) + 0.08 * Math.sin(a * 3.0 + (double)k);
                out[2] = c.z + Math.sin(a) * r;
                break;
            }
        }
    }

    private int paperColor(int base, int k, int n) {
        switch (this.paperColors.get()) {
            case ONE: {
                return base;
            }
            case GRADIENT: {
                float t = n <= 1 ? 0.0f : (float)k / (float)(n - 1);
                return Paper.hueTurn(base, (t - 0.5f) * 0.33f, this.hsb);
            }
        }
        return k == 0 ? base : PASTELS[(k - 1) % PASTELS.length];
    }

    private Paper.Pose pose(int k) {
        this.pose.x = this.cx[k];
        this.pose.y = this.cy[k];
        this.pose.z = this.cz[k];
        this.pose.fx = this.fx[k];
        this.pose.fy = this.fy[k];
        this.pose.fz = this.fz[k];
        this.pose.ux = this.ux[k];
        this.pose.uy = this.uy[k];
        this.pose.uz = this.uz[k];
        this.pose.rx = this.rx[k];
        this.pose.ry = this.ry[k];
        this.pose.rz = this.rz[k];
        this.pose.scale = this.scale[k];
        this.pose.fold = this.fold[k];
        this.pose.flap = this.flap[k];
        return this.pose;
    }

    private void crane(EffectContext c, int k, float alpha) {
        float a = alpha * this.alphaOf[k];
        if (a <= 0.003f || this.scale[k] <= 1.0E-4) {
            return;
        }
        Paper.facets(Paper.CRANE, this.pose(k), Math.round(255.0f * Easing.clamp01(a)) << 24 | this.colorOf[k] & 0xFFFFFF);
    }

    private void fibersOn(EffectContext c, int k, float alpha) {
        float a = alpha * this.alphaOf[k] * 0.55f;
        if (a <= 0.01f || this.scale[k] <= 1.0E-4) {
            return;
        }
        Paper.fibers(Paper.CRANE, this.pose(k), Math.round(255.0f * a) << 24 | ColorUtil.shade(this.colorOf[k], 0.55f * c.light) & 0xFFFFFF);
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    public static enum Flight implements Displayable
    {
        ORBIT("Orbit", "Round the target at different heights"),
        SWARM("Swarm", "Each on a wandering path of its own"),
        FIGURE_EIGHT("Figure-eight", "Round the target, rising and dipping twice a lap");

        private final String displayName;
        private final String description;

        private Flight(String displayName, String description) {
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

    public static enum PaperColors implements Displayable
    {
        PASTEL("Pastel set", "Each crane a different pastel"),
        ONE("One color", "Every crane the Paper color"),
        GRADIENT("Gradient across the flock", "The Paper color, its hue turning crane by crane");

        private final String displayName;
        private final String description;

        private PaperColors(String displayName, String description) {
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


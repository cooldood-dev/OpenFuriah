/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Ink;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.stroke.Strokes;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class InkSlashStyle
extends HitStyleBase {
    private static final int POINTS = 40;
    private static final int NIGHT = -3549953;
    private static final float PAINT = 0.17777778f;
    private static final float HOLD = 0.44444448f;
    private static final float SECOND = 0.11111112f;
    private static final float SEAL = 0.2888889f;
    private static final float SQUASH = 0.15555556f;
    private static final double CROSS = Math.toRadians(70.0);
    private static final int MAX_DROPS = 24;
    private static final int MAX_SPLATS = 4;
    private static final int POOL = 8;
    private static final double GRAVITY = 12.0;
    public final ColorSetting sealColor;
    public final ModeSetting<Shape> stroke;
    public final SliderSetting brushWidth;
    public final SliderSetting dryness;
    public final SliderSetting splatter;
    public final BooleanSetting seal;
    public final ModeSetting<Ink.SealDesign> sealDesign;
    private final Strokes.Style style = new Strokes.Style();
    private final Basis plane = new Basis();
    private final double[] end = new double[6];
    private final double[] point = new double[3];
    private final ArrayDeque<State> pool = new ArrayDeque();

    public InkSlashStyle(HitEffectModule module) {
        super(module, HitStyle.INK_SLASH, 0.45f, new ColorSetting("inkslash.color", "Ink", "The brush's ink.", ColorSetting.Mode.STATIC, -15461356, -14015424, 1.0));
        this.signature(this.color, -15461356);
        this.sealColor = this.setting(new ColorSetting("inkslash.seal", "Seal", "The seal stamp's red (critical hits).", ColorSetting.Mode.STATIC, -3660241, -2075078, 1.0).secondary());
        this.signature(this.sealColor, -3660241);
        this.stroke = this.setting(new ModeSetting<Shape>("inkslash.stroke", "Stroke", "The stroke's shape.", Shape.class, Shape.STRAIGHT).style(ModeSetting.Style.CHIPS));
        this.brushWidth = this.look(this.setting(new SliderSetting("inkslash.width", "Brush Width", "How wide the brush is at its heaviest.", 0.05, 0.4, 0.16, 0.01).unit(" blocks")));
        this.dryness = this.setting(new SliderSetting("inkslash.dryness", "Dryness", "How soon the brush runs dry into bristle streaks.", 0.0, 100.0, 50.0, 5.0).unit("%"));
        this.splatter = this.look(this.setting(new SliderSetting("inkslash.splatter", "Splatter", "Ink droplets flung off the stroke's end, and splatters.", 0.0, 100.0, 50.0, 5.0).unit("%")));
        this.seal = this.setting(new BooleanSetting("inkslash.sealOn", "Seal on Crits", "A red seal stamps where a critical hit's strokes cross.", true));
        this.sealDesign = (ModeSetting)this.setting(new ModeSetting<Ink.SealDesign>("inkslash.sealDesign", "Seal Design", "The seal's design.", Ink.SealDesign.class, Ink.SealDesign.SUN).style(ModeSetting.Style.CHIPS).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return InkSlashStyle.this.seal.get();
            }
        }));
    }

    @Override
    public void finish(HitFx fx) {
        if (fx.data instanceof State && this.pool.size() < 8) {
            this.pool.push((State)fx.data);
        }
        fx.data = null;
    }

    @Override
    public void start(HitFx fx) {
        State s = this.pool.poll();
        if (s == null) {
            s = new State();
        }
        Arrays.fill(s.thrown, false);
        float amount = this.splatter.getFloat() / 100.0f;
        s.drops = fx.lod ? 0 : Math.min(24, Math.round(amount * 12.0f * fx.density * (fx.crit ? 1.5f : 1.0f)));
        s.splats = fx.lod ? 0 : Math.min(4, Math.round(amount * 4.0f));
        for (int i = 0; i < s.drops; ++i) {
            boolean k = fx.crit && (i & 1) == 1;
            s.at[i] = 0.17777778f * (0.85f + 0.25f * InkSlashStyle.hash(fx.seed + i, 3)) + (float)k * 0.11111112f;
            s.size[i] = 0.018f + 0.032f * InkSlashStyle.hash(fx.seed + i, 5) * InkSlashStyle.hash(fx.seed + i, 7) * 1.6f;
        }
        fx.data = s;
    }

    @Override
    public int passes(HitFx fx) {
        return fx.night > 0.01f ? FxPass.TRANSLUCENT.bit() | FxPass.GLOW.bit() : FxPass.TRANSLUCENT.bit();
    }

    private void frame(HitFx fx, int k) {
        Basis b = fx.basis;
        double ux = fx.hit.swipeX;
        double uy = fx.hit.swipeY;
        double uz = fx.hit.swipeZ;
        if (k == 1) {
            double c = Math.cos(CROSS);
            double s = Math.sin(CROSS);
            double vx = b.fy * uz - b.fz * uy;
            double vy = b.fz * ux - b.fx * uz;
            double vz = b.fx * uy - b.fy * ux;
            ux = ux * c + vx * s;
            uy = uy * c + vy * s;
            uz = uz * c + vz * s;
        }
        this.plane.rx = ux;
        this.plane.ry = uy;
        this.plane.rz = uz;
        double cx = uy * b.fz - uz * b.fy;
        double cy = uz * b.fx - ux * b.fz;
        double cz = ux * b.fy - uy * b.fx;
        double cl = Math.sqrt(cx * cx + cy * cy + cz * cz);
        if (cl < 1.0E-9) {
            cx = b.ux;
            cy = b.uy;
            cz = b.uz;
            cl = 1.0;
        }
        this.plane.ux = cx / cl;
        this.plane.uy = cy / cl;
        this.plane.uz = cz / cl;
        this.plane.fx = b.fx;
        this.plane.fy = b.fy;
        this.plane.fz = b.fz;
    }

    private static double length(HitFx fx, int k) {
        return 1.7 * InkSlashStyle.scale(fx) * (k == 1 ? 0.85 : 1.0);
    }

    private void path(HitFx fx, int k, double s) {
        double across;
        double along;
        double len = InkSlashStyle.length(fx, k);
        double ox = fx.ix() - fx.basis.fx * 0.12;
        double oy = fx.iy() - fx.basis.fy * 0.12;
        double oz = fx.iz() - fx.basis.fz * 0.12;
        switch (this.stroke.get()) {
            case CURVED: {
                along = (s - 0.5) * len;
                across = (0.16 * Math.sin(Math.PI * s) - 0.06) * len;
                break;
            }
            case HOOKED: {
                double straight = 0.74 * len;
                double rho = (len - straight) / 2.0943951023931953;
                double at = s * len;
                double start = -0.6 * straight;
                if (at <= straight) {
                    along = start + at;
                    across = 0.02 * len * Math.sin(Math.PI * at / straight);
                    break;
                }
                double th = (at - straight) / rho;
                along = start + straight + rho * Math.sin(th);
                across = -rho + rho * Math.cos(th);
                break;
            }
            default: {
                along = (s - 0.5) * len;
                across = 0.035 * len * Math.sin(Math.PI * s);
            }
        }
        this.point[0] = ox + this.plane.rx * along + this.plane.ux * across;
        this.point[1] = oy + this.plane.ry * along + this.plane.uy * across;
        this.point[2] = oz + this.plane.rz * along + this.plane.uz * across;
    }

    private static float painted(float p, int k) {
        return Easing.inOutCubic(Easing.clamp01((p - (float)k * 0.11111112f) / 0.17777778f));
    }

    private static float diffused(float p) {
        return Easing.clamp01((p - 0.44444448f) / 0.5555555f);
    }

    @Override
    public void renderPass(HitFx fx, FxFrame f, FxPass pass) {
        int strokes;
        State s = (State)fx.data;
        float p = fx.progress();
        float alpha = fx.alpha();
        if (s == null || alpha <= 0.003f) {
            return;
        }
        int n = strokes = fx.crit ? 2 : 1;
        if (pass == FxPass.GLOW) {
            this.nightLight(fx, f, p, alpha, strokes);
            return;
        }
        Camera cam = Vfx.camera();
        int ink = ColorUtil.shade(this.color.getColor(0.5f), fx.light);
        float d = InkSlashStyle.diffused(p);
        for (int k = 0; k < strokes; ++k) {
            float painted = InkSlashStyle.painted(p, k);
            if (painted <= 0.0f) continue;
            this.frame(fx, k);
            this.brush(fx, f, cam, k, alpha, painted, d);
            this.splats(fx, f, cam, s, k, alpha, painted, d, ink);
        }
        if (fx.crit && this.seal.get()) {
            this.stamp(fx, f, p, alpha, d);
        }
        this.drops(fx, f, cam, s, p, alpha, d, ink);
    }

    private void brush(HitFx fx, FxFrame f, Camera cam, int k, float alpha, float painted, float d) {
        int i;
        for (i = 0; i < 40; ++i) {
            this.path(fx, k, (double)i / 39.0);
            Strokes.X[i] = f.rx(this.point[0]);
            Strokes.Y[i] = f.ry(this.point[1]);
            Strokes.Z[i] = f.rz(this.point[2]);
        }
        Strokes.wobble(40, 0.012 * InkSlashStyle.length(fx, k), fx.seed + k * 31, this.plane.fx, this.plane.fy, this.plane.fz);
        for (i = 0; i < 40; ++i) {
            double x = Strokes.X[i];
            double y = Strokes.Y[i];
            double z = Strokes.Z[i];
            Strokes.A[i] = fx.keep.cover(x, y, z) * NearCamera.dark(cam, x, y, z, 1.0f);
        }
        this.style.reset();
        this.style.tool = Strokes.Tool.BRUSH;
        this.style.color = this.color.getColor(0.5f);
        this.style.width = (double)this.brushWidth.getFloat() * InkSlashStyle.scale(fx) * (fx.crit ? 1.1 : 1.0) * (k == 1 ? 0.85 : 1.0);
        this.style.alpha = alpha;
        this.style.progress = painted;
        this.style.heavyStart = 0.5f;
        this.style.dryness = this.dryness.getFloat() / 100.0f;
        this.style.thinEnd = 0.45f + 0.3f * this.style.dryness;
        this.style.diffuse = d;
        this.style.light = fx.light;
        this.style.flat = true;
        this.style.normalX = this.plane.fx;
        this.style.normalY = this.plane.fy;
        this.style.normalZ = this.plane.fz;
        this.style.pointAlpha = true;
        Strokes.draw(40, this.style);
    }

    private void splats(HitFx fx, FxFrame f, Camera cam, State s, int k, float alpha, float painted, float d, int ink) {
        if (s.splats == 0 || k == 1) {
            return;
        }
        int tex = Ink.splats();
        double w = (double)this.brushWidth.getFloat() * InkSlashStyle.scale(fx);
        float fade = 1.0f - Easing.smoothstep(0.0f, 0.8f, d);
        for (int i = 0; i < s.splats; ++i) {
            double at = i == 0 ? 0.03 : 0.12 + 0.5 * (double)InkSlashStyle.hash(fx.seed + i, 9);
            float show = Easing.smoothstep(0.0f, 0.08f, (float)((double)painted - at));
            if (show <= 0.0f) continue;
            this.path(fx, k, at);
            double side = (double)((double)InkSlashStyle.hash(fx.seed + i, 11) < 0.5 ? -1 : 1) * w * (0.7 + 0.8 * (double)InkSlashStyle.hash(fx.seed + i, 13));
            double x = f.rx(this.point[0] + this.plane.ux * side);
            double y = f.ry(this.point[1] + this.plane.uy * side);
            double z = f.rz(this.point[2] + this.plane.uz * side);
            double size = InkSlashStyle.scale(fx) * (0.06 + 0.07 * (double)InkSlashStyle.hash(fx.seed + i, 15)) * (0.6 + 0.4 * (double)show);
            float a = alpha * fade * 0.9f * show * fx.keep.cover(x, y, z);
            a = NearCamera.dark(cam, x, y, z, a);
            Ink.quad(tex, i % 4, 4, x, y, z, this.plane.rx, this.plane.ry, this.plane.rz, this.plane.ux, this.plane.uy, this.plane.uz, size, size, (float)((double)InkSlashStyle.hash(fx.seed + i, 17) * Math.PI * 2.0), InkSlashStyle.alpha(ink, a));
        }
    }

    private void stamp(HitFx fx, FxFrame f, float p, float alpha, float d) {
        float t = (p - 0.2888889f) / 0.15555556f;
        if (t <= 0.0f) {
            return;
        }
        this.frame(fx, 0);
        float e = Easing.outBack(Easing.clamp01(t), 2.0f);
        double sx = 1.0 + 0.25 * (1.0 - (double)e);
        double sy = 1.0 - 0.2 * (1.0 - (double)e);
        double size = 0.3 * InkSlashStyle.scale(fx);
        double x = f.rx(fx.ix() - fx.basis.fx * 0.14);
        double y = f.ry(fx.iy() - fx.basis.fy * 0.14);
        double z = f.rz(fx.iz() - fx.basis.fz * 0.14);
        float a = alpha * Easing.clamp01(t * 3.0f) * (1.0f - Easing.smoothstep(0.0f, 0.8f, d));
        int col = InkSlashStyle.alpha(ColorUtil.shade(this.sealColor.getColor(0.5f), fx.light), a);
        Basis b = fx.basis;
        Ink.quad(Ink.seals(), this.sealDesign.get().ordinal(), 4, x, y, z, b.rx, b.ry, b.rz, b.ux, b.uy, b.uz, size * sx, size * sy, 0.06f, col);
    }

    private void drops(HitFx fx, FxFrame f, Camera cam, State s, float p, float alpha, float d, int ink) {
        if (s.drops == 0) {
            return;
        }
        int tex = Ink.drops();
        float fade = 1.0f - Easing.smoothstep(0.1f, 0.9f, d);
        for (int i = 0; i < s.drops; ++i) {
            if (p < s.at[i]) continue;
            if (!s.thrown[i]) {
                this.throwDrop(fx, s, i);
            }
            double t = (p - s.at[i]) * fx.life;
            double wx = s.x[i] + s.vx[i] * t;
            double wy = s.y[i] + s.vy[i] * t - 6.0 * t * t;
            double wz = s.z[i] + s.vz[i] * t;
            double x = f.rx(wx);
            double y = f.ry(wy);
            double z = f.rz(wz);
            double vx = s.vx[i];
            double vy = s.vy[i] - 12.0 * t;
            double vz = s.vz[i];
            double sx = vx * cam.rightX + vy * cam.rightY + vz * cam.rightZ;
            double sy = vx * cam.upX + vy * cam.upY + vz * cam.upZ;
            double speed = Math.sqrt(sx * sx + sy * sy);
            double r = (double)s.size[i] * InkSlashStyle.scale(fx);
            float a = alpha * fade * fx.keep.cover(x, y, z);
            a = NearCamera.dark(cam, x, y, z, a);
            Vfx.sprite(tex, x, y, z, r * (1.0 + Math.min(1.6, speed * 0.25)), r * 0.62, (float)Math.atan2(sy, sx), 0.5f, 0.0f, 1.0f, 1.0f, InkSlashStyle.alpha(ink, a));
        }
    }

    private void throwDrop(HitFx fx, State s, int i) {
        s.thrown[i] = true;
        int k = fx.crit && (i & 1) == 1 ? 1 : 0;
        this.frame(fx, k);
        this.path(fx, k, 0.97);
        double ex = this.point[0];
        double ey = this.point[1];
        double ez = this.point[2];
        this.path(fx, k, 1.0);
        double tx = this.point[0] - ex;
        double ty = this.point[1] - ey;
        double tz = this.point[2] - ez;
        double tl = Math.sqrt(tx * tx + ty * ty + tz * tz) + 1.0E-9;
        tx /= tl;
        ty /= tl;
        tz /= tl;
        double speed = 2.0 + 2.2 * (double)InkSlashStyle.hash(fx.seed + i, 19);
        double spread = ((double)InkSlashStyle.hash(fx.seed + i, 23) - 0.5) * 1.6;
        double away = 1.0 + 1.2 * (double)InkSlashStyle.hash(fx.seed + i, 29);
        Basis b = fx.basis;
        s.x[i] = this.point[0];
        s.y[i] = this.point[1];
        s.z[i] = this.point[2];
        s.vx[i] = tx * speed + this.plane.ux * spread + b.fx * away;
        s.vy[i] = ty * speed + this.plane.uy * spread + b.fy * away + 0.6;
        s.vz[i] = tz * speed + this.plane.uz * spread + b.fz * away;
    }

    private void nightLight(HitFx fx, FxFrame f, float p, float alpha, int strokes) {
        float a = alpha * fx.night * 0.12f * (1.0f - InkSlashStyle.diffused(p));
        if (a <= 0.003f) {
            return;
        }
        float size = (float)((double)this.brushWidth.getFloat() * InkSlashStyle.scale(fx) * 3.2);
        for (int k = 0; k < strokes; ++k) {
            float painted = InkSlashStyle.painted(p, k);
            if (painted <= 0.0f) continue;
            this.frame(fx, k);
            int n = 14;
            for (int i = 0; i < n; ++i) {
                this.path(fx, k, (double)(painted * (float)i) / ((double)n - 1.0));
                Vfx.sprite(Textures.GLOW, f.rx(this.point[0]), f.ry(this.point[1]), f.rz(this.point[2]), size, 0.0f, InkSlashStyle.alpha(-3549953, a));
            }
        }
    }

    @Override
    public String stateForTest(HitFx fx) {
        State s = (State)fx.data;
        float p = fx.progress();
        int flying = 0;
        if (s != null) {
            for (int i = 0; i < s.drops; ++i) {
                flying += p >= s.at[i] ? 1 : 0;
            }
        }
        return String.format(Locale.ROOT, "%s, painted %.2f%s, diffused %.2f, droplets %d of %d, splats %d, light %.2f, night %.2f", this.stroke.get().displayName(), Float.valueOf(InkSlashStyle.painted(p, 0)), fx.crit ? String.format(Locale.ROOT, " and %.2f", Float.valueOf(InkSlashStyle.painted(p, 1))) : "", Float.valueOf(InkSlashStyle.diffused(p)), flying, s == null ? 0 : s.drops, s == null ? 0 : s.splats, Float.valueOf(fx.light), Float.valueOf(fx.night));
    }

    private static float hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (float)(h >>> 8 & 0xFFFFFF) / 1.6777216E7f;
    }

    private static final class State {
        int drops;
        final float[] at = new float[24];
        final float[] size = new float[24];
        final double[] x = new double[24];
        final double[] y = new double[24];
        final double[] z = new double[24];
        final double[] vx = new double[24];
        final double[] vy = new double[24];
        final double[] vz = new double[24];
        final boolean[] thrown = new boolean[24];
        int splats;

        private State() {
        }
    }

    public static enum Shape implements Displayable
    {
        STRAIGHT("Straight", "One straight cut"),
        CURVED("Curved", "A sweeping arc"),
        HOOKED("Hooked", "A cut that hooks back at its end");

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


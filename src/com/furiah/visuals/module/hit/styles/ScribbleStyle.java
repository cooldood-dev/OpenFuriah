/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Sketch;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.stroke.Strokes;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;

public final class ScribbleStyle
extends HitStyleBase {
    private static final float DRAWN = 0.18f;
    private static final float ERASE_FROM = 0.58f;
    private static final float GONE = 0.97f;
    private static final int POINTS = 170;
    private static final int NIGHT = -3549953;
    private static final int STAR = 0;
    private static final int SWIRL = 1;
    private static final int HEART = 2;
    public final ColorSetting highlights;
    public final ModeSetting<Sketch.Tool> tool;
    public final ModeSetting<Doodles> doodles;
    public final SliderSetting lineWidth;
    public final SliderSetting wobble;
    public final SliderSetting boil;
    private final Strokes.Style style = new Strokes.Style();
    private final Sketch.Plane plane = new Sketch.Plane();
    private final Sketch.Plane doodle = new Sketch.Plane();
    private Sketch.Tool lastTool;
    private double cx;
    private double cy;
    private double cz;
    private double sc;
    private final double[] normal = new double[3];

    public ScribbleStyle(HitEffectModule module) {
        super(module, HitStyle.SCRIBBLE, 0.5f, new ColorSetting("scribble.color", "Lines", "The scribble's lines.", ColorSetting.Mode.STATIC, -12961222, -13668371, 1.0));
        this.signature(this.color, -12961222);
        this.highlights = this.setting(new ColorSetting("scribble.highlights", "Highlights", "The little doodles that fly off.", ColorSetting.Mode.STATIC, -14020, -37986, 1.0).secondary());
        this.signature(this.highlights, -14020);
        this.tool = this.setting(new ModeSetting<Sketch.Tool>("scribble.tool", "Tool", "Pencil, marker or chalk. With Lines Static and still the tool's color, switching the tool switches the color too.", Sketch.Tool.class, Sketch.Tool.PENCIL).style(ModeSetting.Style.CHIPS));
        this.doodles = this.setting(new ModeSetting<Doodles>("scribble.doodles", "Doodles", "What flies off the scribble.", Doodles.class, Doodles.MIXED).style(ModeSetting.Style.CHIPS));
        this.lineWidth = this.look(this.setting(new SliderSetting("scribble.lineWidth", "Line Width", "How thick the lines are.", 50.0, 200.0, 100.0, 5.0).unit("%")));
        this.wobble = this.setting(new SliderSetting("scribble.wobble", "Wobble", "How shaky the hand is.", 0.0, 100.0, 50.0, 5.0).unit("%"));
        this.boil = this.setting(new SliderSetting("scribble.boil", "Boiling", "How many times a second the lines are redrawn with a new wobble.", 0.0, 12.0, 10.0, 1.0).unit("/s"));
        this.lastTool = this.tool.get();
        this.tool.addListener(new Runnable(){

            @Override
            public void run() {
                Sketch.Tool now = ScribbleStyle.this.tool.get();
                Sketch.Tool before = ScribbleStyle.this.lastTool;
                ScribbleStyle.this.lastTool = now;
                Sketch.followTool(ScribbleStyle.this.color, before, now);
            }
        });
    }

    @Override
    public int passes(HitFx fx) {
        boolean night = fx.night > 0.01f && this.tool.get() == Sketch.Tool.PENCIL;
        return night ? FxPass.TRANSLUCENT.bit() | FxPass.GLOW.bit() : FxPass.TRANSLUCENT.bit();
    }

    private void setUp(HitFx fx, FxFrame f) {
        double l;
        Basis b = fx.basis;
        this.sc = ScribbleStyle.scale(fx) * (fx.crit ? 1.35 : 1.0);
        this.cx = f.rx(fx.ix()) - b.fx * 0.1;
        this.cy = f.ry(fx.iy()) - b.fy * 0.1;
        this.cz = f.rz(fx.iz()) - b.fz * 0.1;
        double sx = fx.hit.swipeX;
        double sy = fx.hit.swipeY;
        double sz = fx.hit.swipeZ;
        double d = sx * b.fx + sy * b.fy + sz * b.fz;
        if ((l = Math.sqrt((sx -= b.fx * d) * sx + (sy -= b.fy * d) * sy + (sz -= b.fz * d) * sz)) < 1.0E-6) {
            sx = b.rx;
            sy = b.ry;
            sz = b.rz;
        } else {
            sx /= l;
            sy /= l;
            sz /= l;
        }
        double qx = b.fy * sz - b.fz * sy;
        double qy = b.fz * sx - b.fx * sz;
        double qz = b.fx * sy - b.fy * sx;
        this.plane.ox = this.cx;
        this.plane.oy = this.cy;
        this.plane.oz = this.cz;
        this.plane.rx = sx;
        this.plane.ry = sy;
        this.plane.rz = sz;
        this.plane.ux = qx;
        this.plane.uy = qy;
        this.plane.uz = qz;
        this.normal[0] = b.fx;
        this.normal[1] = b.fy;
        this.normal[2] = b.fz;
    }

    @Override
    public void renderPass(HitFx fx, FxFrame f, FxPass pass) {
        float p = fx.progress();
        float alpha = fx.alpha();
        if (alpha <= 0.003f || p >= 0.97f) {
            return;
        }
        this.setUp(fx, f);
        float erase = Easing.clamp01((p - 0.58f) / 0.39000005f);
        if (pass == FxPass.GLOW) {
            this.nightLight(fx, p, alpha, erase);
            return;
        }
        Sketch.Tool tl = this.tool.get();
        Camera cam = Vfx.camera();
        int lines = this.color.getColor(0.5f);
        int high = this.highlights.getColor(0.5f);
        double width = tl.width() * (double)this.lineWidth.getFloat() / 100.0 * this.sc * 1.15;
        int seed = this.boil.getInt() <= 0 ? 0 : (int)Math.floor(fx.age * this.boil.getFloat());
        double amount = (double)this.wobble.getFloat() / 100.0 * 0.03 * this.sc;
        boolean dark = tl == Sketch.Tool.PENCIL;
        int n = this.scribble(fx);
        float drawn = Easing.outCubic(Easing.clamp01(p / 0.18f));
        this.line(fx, cam, n, tl, lines, width, alpha, drawn, erase, seed, amount, 0, dark);
        if (this.doodles.get() != Doodles.NONE) {
            int count = fx.crit ? 4 : 3;
            for (int k = 0; k < count; ++k) {
                this.flyingDoodle(fx, cam, k, count, p, tl, high, width, alpha, erase, seed, amount, dark);
            }
        }
        if (fx.crit) {
            this.bang(fx, f, cam, p, tl, lines, width, alpha, erase, seed, amount, dark);
        }
        if (erase > 0.0f && erase < 1.0f) {
            double len = 0.45 * this.sc;
            int m = Sketch.smear(this.plane, (-1.35 + 2.7 * (double)erase) * len, 0.3 * this.sc, 0.06 * this.sc);
            this.style.reset();
            this.style.tool = Strokes.Tool.CHALK;
            this.style.color = Sketch.smearColor(lines);
            this.style.width = width * 3.2;
            this.style.alpha = alpha * 0.32f * (1.0f - erase);
            this.style.light = fx.light;
            Strokes.draw(m, this.style);
        }
    }

    private int scribble(HitFx fx) {
        double len = 0.42 * this.sc;
        double wid = 0.2 * this.sc;
        double ph1 = ScribbleStyle.hash(fx.seed, 1) * (Math.PI * 2);
        double ph2 = ScribbleStyle.hash(fx.seed, 2) * (Math.PI * 2);
        double ph3 = ScribbleStyle.hash(fx.seed, 3) * (Math.PI * 2);
        for (int i = 0; i < 170; ++i) {
            double t = (double)i / 169.0;
            double open = 0.25 + 0.75 * (double)Easing.smoothstep(0.0f, 0.3f, (float)t);
            double u = (0.62 * Math.sin(Math.PI * 3 * t + ph1) + 0.38 * Math.sin(43.982297150257104 * t + ph2)) * len * open;
            double v = (0.85 * Math.sin(52.15043804959057 * t + ph3) + 0.15 * Math.sin(13.194689145077131 * t)) * wid * open;
            this.plane.at(i, u, v);
        }
        return 170;
    }

    private void line(HitFx fx, Camera cam, int n, Sketch.Tool tl, int color, double width, float alpha, float progress, float erase, int seed, double amount, int index, boolean dark) {
        if (progress <= 0.0f || alpha <= 0.003f) {
            return;
        }
        Strokes.wobble(n, amount, seed * 31 + index * 7 + 1, this.normal[0], this.normal[1], this.normal[2]);
        for (int i = 0; i < n; ++i) {
            double x = Strokes.X[i];
            double y = Strokes.Y[i];
            double z = Strokes.Z[i];
            float k = fx.keep.cover(x, y, z);
            Strokes.A[i] = dark ? k * NearCamera.dark(cam, x, y, z, 1.0f) : k;
        }
        this.style.reset();
        this.style.tool = tl.stroke();
        this.style.color = color;
        this.style.width = width;
        this.style.alpha = alpha;
        this.style.progress = progress;
        this.style.erase = erase;
        this.style.eraseX = this.plane.rx;
        this.style.eraseY = this.plane.ry;
        this.style.eraseZ = this.plane.rz;
        this.style.tile = 0.5;
        this.style.light = fx.light;
        this.style.pointAlpha = true;
        Strokes.draw(n, this.style);
    }

    private void flyingDoodle(HitFx fx, Camera cam, int k, int count, float p, Sketch.Tool tl, int color, double width, float alpha, float erase, int seed, double amount, boolean dark) {
        int n;
        int id = fx.seed + k * 61;
        float start = 0.18f * (0.35f + 0.25f * (float)k);
        if (p < start) {
            return;
        }
        Basis b = fx.basis;
        double t = (double)(p - start) * 0.5;
        double a = Math.toRadians(-40.0 + 260.0 * ((double)k + 0.5 + 0.3 * (ScribbleStyle.hash(id, 1) - 0.5)) / (double)count);
        double dr = Math.cos(a);
        double du = Math.sin(a);
        double travel = (1.0 - Math.exp(-3.0 * t)) / 3.0;
        double out = 0.2 * this.sc + 2.6 * this.sc * travel;
        double along = 0.8 * this.sc * travel;
        double drop = 0.6 * t * t * this.sc;
        double x = this.cx + (b.rx * dr + b.ux * du) * out + b.fx * along;
        double y = this.cy + (b.ry * dr + b.uy * du) * out + b.fy * along - drop;
        double z = this.cz + (b.rz * dr + b.uz * du) * out + b.fz * along;
        double spin = (ScribbleStyle.hash(id, 2) - 0.5) * 3.0 * t;
        double cs = Math.cos(spin);
        double sn = Math.sin(spin);
        this.doodle.ox = x;
        this.doodle.oy = y;
        this.doodle.oz = z;
        this.doodle.rx = b.rx * cs + b.ux * sn;
        this.doodle.ry = b.ry * cs + b.uy * sn;
        this.doodle.rz = b.rz * cs + b.uz * sn;
        this.doodle.ux = b.ux * cs - b.rx * sn;
        this.doodle.uy = b.uy * cs - b.ry * sn;
        this.doodle.uz = b.uz * cs - b.rz * sn;
        double r = 0.075 * this.sc * (0.9 + 0.3 * ScribbleStyle.hash(id, 3));
        switch (this.kind(k)) {
            case 1: {
                n = Sketch.swirl(this.doodle, 0.0, 0.0, r, 1.6, ScribbleStyle.hash(id, 4) < 0.5 ? 1 : -1, ScribbleStyle.hash(id, 5) * (Math.PI * 2));
                break;
            }
            case 2: {
                n = Sketch.heart(this.doodle, 0.0, 0.0, r);
                break;
            }
            default: {
                n = Sketch.star(this.doodle, 0.0, 0.0, r);
            }
        }
        float drawn = Easing.outCubic(Easing.clamp01((p - start) / 0.12f));
        this.line(fx, cam, n, tl, color, width * 0.85, alpha * (1.0f - Easing.smoothstep(0.0f, 0.7f, erase)), drawn, 0.0f, seed, amount * 0.35, 2 + k, dark);
    }

    private int kind(int k) {
        switch (this.doodles.get()) {
            case STARS: {
                return 0;
            }
            case SWIRLS: {
                return 1;
            }
            case HEARTS: {
                return 2;
            }
        }
        return k % 3 == 0 ? 0 : (k % 3 == 1 ? 1 : 2);
    }

    private void bang(HitFx fx, FxFrame f, Camera cam, float p, Sketch.Tool tl, int color, double width, float alpha, float erase, int seed, double amount, boolean dark) {
        float pop;
        float start = 0.10800001f;
        if (p < start) {
            return;
        }
        Basis b = fx.basis;
        double s0 = ScribbleStyle.scale(fx);
        double h = 0.32 * s0 * (double)(pop = Easing.outBack(Easing.clamp01((p - start) / 0.1f), 2.0f));
        if (h <= 0.001) {
            return;
        }
        double top = fx.anchor.feetY() + (double)fx.hit.height - 0.12 * s0;
        double side = 0.45 * s0;
        this.doodle.ox = f.rx(fx.cx()) + b.rx * side - b.fx * 0.1;
        this.doodle.oy = f.ry(top) + b.ry * side - b.fy * 0.1;
        this.doodle.oz = f.rz(fx.cz()) + b.rz * side - b.fz * 0.1;
        double lean = -0.15;
        double cs = Math.cos(lean);
        double sn = Math.sin(lean);
        this.doodle.rx = b.rx * cs + b.ux * sn;
        this.doodle.ry = b.ry * cs + b.uy * sn;
        this.doodle.rz = b.rz * cs + b.uz * sn;
        this.doodle.ux = b.ux * cs - b.rx * sn;
        this.doodle.uy = b.uy * cs - b.ry * sn;
        this.doodle.uz = b.uz * cs - b.rz * sn;
        float a = alpha * (1.0f - Easing.smoothstep(0.0f, 0.7f, erase));
        float drawn = Easing.outCubic(Easing.clamp01((p - start) / 0.08f));
        int n = Sketch.bangBar(this.doodle, 0.0, 0.0, h);
        this.line(fx, cam, n, tl, color, width * 1.4, a, drawn, 0.0f, seed, amount * 0.3, 8, dark);
        n = Sketch.bangDot(this.doodle, 0.0, 0.0, h);
        this.line(fx, cam, n, tl, color, width * 1.6, a, Easing.outCubic(Easing.clamp01((p - start - 0.05f) / 0.05f)), 0.0f, seed, amount * 0.2, 9, dark);
    }

    private void nightLight(HitFx fx, float p, float alpha, float erase) {
        float a = alpha * fx.night * 0.12f * (1.0f - erase) * Easing.clamp01(p / 0.18f);
        if (a <= 0.003f) {
            return;
        }
        int n = this.scribble(fx);
        for (int i = 0; i < n; i += 14) {
            Vfx.sprite(Textures.GLOW, Strokes.X[i], Strokes.Y[i], Strokes.Z[i], 0.22 * this.sc, 0.0f, ScribbleStyle.alpha(-3549953, a));
        }
    }

    @Override
    public String stateForTest(HitFx fx) {
        float p = fx.progress();
        float erase = Easing.clamp01((p - 0.58f) / 0.39000005f);
        return String.format(Locale.ROOT, "%s, lines #%06X, drawn %.2f, erased %.2f, doodles %s%s; light %.2f, night %.2f", this.tool.get().displayName(), this.color.getColorA() & 0xFFFFFF, Float.valueOf(Easing.clamp01(p / 0.18f)), Float.valueOf(erase), this.doodles.get().displayName(), fx.crit ? ", crit !" : "", Float.valueOf(fx.light), Float.valueOf(fx.night));
    }

    private static double hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (double)(h >>> 8 & 0xFFFFFF) / 1.6777216E7;
    }

    public static enum Doodles implements Displayable
    {
        MIXED("Mixed", "Stars, swirls and hearts"),
        STARS("Stars", "Little stars"),
        SWIRLS("Swirls", "Little swirls"),
        HEARTS("Hearts", "Little hearts"),
        NONE("None", "Just the scribble");

        private final String displayName;
        private final String description;

        private Doodles(String displayName, String description) {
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


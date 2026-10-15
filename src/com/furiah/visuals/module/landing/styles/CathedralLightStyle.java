/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.kit.Glass;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class CathedralLightStyle
extends LandingStyleBase {
    private static final float LIT = 0.25f;
    private static final float FADE_FROM = 1.0f;
    private static final float END = 1.6f;
    private static final double RADIUS = 1.35;
    private static final double COLUMN = 3.2;
    private static final double TURN = 0.3;
    private static final double INSET = 0.9;
    private static final int MAX_POINTS = 64;
    private static final int SUB = 3;
    private static final float MOTE_WIND = 0.25f;
    public final ColorSetting lead;
    public final ModeSetting<Glass.GlassColors> glassColors;
    public final ColorSetting glass1;
    public final ColorSetting glass2;
    public final ColorSetting glass3;
    public final ModeSetting<Pattern> pattern;
    public final SliderSetting size;
    public final BooleanSetting column;
    public final BooleanSetting motes;
    public final SliderSetting brightness;
    private final Glass.Pane pane = new Glass.Pane();
    private final double[] tu = new double[64];
    private final double[] tv = new double[64];
    private final int[] palette = new int[4];
    private final double[] center = new double[2];

    public CathedralLightStyle(LandingImpactModule module) {
        super(module, LandingStyle.CATHEDRAL_LIGHT, 1.6f, 2.3f, new ColorSetting("cathedrallight.color", "Light", "The column of light.", ColorSetting.Mode.STATIC, -3639, -9846, 1.0));
        this.signature(this.color, -3639);
        this.lead = this.setting(new ColorSetting("cathedrallight.lead", "Lead", "The lead lines' shadows across the light.", ColorSetting.Mode.STATIC, -15066594, -12961212, 1.0).secondary());
        this.signature(this.lead, -15066594);
        this.glassColors = this.setting(new ModeSetting<Glass.GlassColors>("cathedrallight.glassColors", "Glass Colors", "Cathedral: ruby, sapphire, emerald and gold. Tinted: the three glass colors.", Glass.GlassColors.class, Glass.GlassColors.CATHEDRAL).style(ModeSetting.Style.CHIPS));
        BooleanSupplier tinted = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CathedralLightStyle.this.glassColors.get() == Glass.GlassColors.TINTED;
            }
        };
        this.glass1 = (ColorSetting)this.setting(new ColorSetting("cathedrallight.glass1", "Glass 1", "The first glass color (Tinted).", ColorSetting.Mode.STATIC, -13935399, -9794305, 1.0).secondary().visibleWhen(tinted));
        this.glass2 = (ColorSetting)this.setting(new ColorSetting("cathedrallight.glass2", "Glass 2", "The second glass color (Tinted).", ColorSetting.Mode.STATIC, -4184513, -38273, 1.0).secondary().visibleWhen(tinted));
        this.glass3 = (ColorSetting)this.setting(new ColorSetting("cathedrallight.glass3", "Glass 3", "The third glass color (Tinted).", ColorSetting.Mode.STATIC, -868018, -6496, 1.0).secondary().visibleWhen(tinted));
        this.signature(this.glass1, -13935399);
        this.signature(this.glass2, -4184513);
        this.signature(this.glass3, -868018);
        this.pattern = this.setting(new ModeSetting<Pattern>("cathedrallight.pattern", "Pattern", "The window the light falls through.", Pattern.class, Pattern.ROSE).style(ModeSetting.Style.CHIPS));
        this.size = this.look(this.setting(new SliderSetting("cathedrallight.size", "Size", "How big the pool of light is.", 50.0, 150.0, 100.0, 5.0).unit("%")));
        this.column = this.setting(new BooleanSetting("cathedrallight.column", "Light Column", "A soft column of light rises from the pattern.", true));
        this.motes = this.setting(new BooleanSetting("cathedrallight.motes", "Motes", "Dust motes drift slowly up in the light.", true));
        this.brightness = this.look(this.setting(new SliderSetting("cathedrallight.brightness", "Brightness", "How bright the light is.", 0.0, 100.0, 70.0, 5.0).unit("%")));
    }

    @Override
    public int passes(LandingFx fx) {
        return FxPass.TRANSLUCENT.bit() | FxPass.GLOW.bit();
    }

    @Override
    public void start(LandingFx fx) {
        State s = new State();
        s.jump = fx.land.jump;
        s.radius = 1.35 * (double)this.size.getFloat() / 100.0 * (double)fx.size * (s.jump ? 0.6 : 1.0);
        s.height = 3.2 * Math.sqrt(Math.max(0.6f, fx.land.fallScale)) * (double)this.size.getFloat() / 100.0;
        s.bright = this.brightness.getFloat() / 100.0f * (0.85f + 0.15f * fx.land.fallScale);
        s.yaw = Math.toRadians(fx.land.yaw);
        fx.data = s;
    }

    private static Glass.Cells cells(Pattern p) {
        switch (p) {
            case MANDALA: {
                return Glass.mandala();
            }
            case LANCET: {
                return Glass.lancet();
            }
        }
        return Glass.rose();
    }

    private static float lit(LandingFx fx, Glass.Cells c, int i) {
        double appear = 0.25 * Math.min(1.0, c.rad[i] / 0.875);
        return Easing.clamp01((float)(((double)fx.styleTime() - appear) / 0.07));
    }

    private static float fade(LandingFx fx) {
        return 1.0f - Easing.smoothstep(1.0f, 1.6f, fx.styleTime());
    }

    private Glass.Pane pane(LandingFx fx, FxFrame f, State s, double lift) {
        double cy = Math.cos(s.yaw);
        double sy = Math.sin(s.yaw);
        this.pane.ox = f.rx(fx.x());
        this.pane.oy = f.ry(fx.y());
        this.pane.oz = f.rz(fx.z());
        this.pane.rx = cy;
        this.pane.ry = 0.0;
        this.pane.rz = sy;
        this.pane.ux = -sy;
        this.pane.uy = 0.0;
        this.pane.uz = cy;
        this.pane.nx = 0.0;
        this.pane.ny = 1.0;
        this.pane.nz = 0.0;
        this.pane.scale = s.radius;
        this.pane.offX = 0.0;
        this.pane.offY = 0.0;
        this.pane.offZ = 0.0;
        this.pane.onGround(fx.ground, f.viewX, f.viewY, f.viewZ, lift);
        return this.pane;
    }

    @Override
    public void renderPass(LandingFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        float a = fx.alpha() * CathedralLightStyle.fade(fx);
        if (a <= 0.003f) {
            return;
        }
        if (this.glassColors.get() == Glass.GlassColors.TINTED) {
            Glass.tinted(this.glass1.getColor(0.5f), this.glass2.getColor(0.5f), this.glass3.getColor(0.5f), this.palette);
        } else {
            System.arraycopy(Glass.CATHEDRAL_SET, 0, this.palette, 0, 4);
        }
        Glass.Cells c = CathedralLightStyle.cells(this.pattern.get());
        double turn = (double)fx.styleTime() * 0.3;
        if (pass == FxPass.TRANSLUCENT) {
            this.shadows(fx, f, s, c, turn, a);
        } else {
            this.light(fx, f, s, c, turn, a);
            if (this.column.get() && !s.jump) {
                this.column(fx, f, s, a);
            }
            if (this.motes.get() && !s.jump && !fx.lod) {
                this.motes(fx, f, s);
            }
        }
    }

    private int cell(Glass.Cells c, int i, double turn, double scale, double[] center) {
        double ct = c.turns[i] ? Math.cos(turn) : 1.0;
        double st = c.turns[i] ? Math.sin(turn) : 0.0;
        double cu = c.cu[i] * ct - c.cv[i] * st;
        double cv = c.cu[i] * st + c.cv[i] * ct;
        center[0] = cu;
        center[1] = cv;
        return Glass.shard(c, i, c.turns[i] ? turn : 0.0, scale, cu, cv, this.tu, this.tv);
    }

    private boolean grounded(LandingFx fx, State s, double u, double v) {
        double cy = Math.cos(s.yaw);
        double sy = Math.sin(s.yaw);
        double x = fx.x() + (cy * u - sy * v) * s.radius;
        double z = fx.z() + (sy * u + cy * v) * s.radius;
        Ground.y(fx.ground, x, z);
        return Ground.lastValid();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void shadows(LandingFx fx, FxFrame f, State s, Glass.Cells c, double turn, float a) {
        int shade = ColorUtil.shade(this.lead.getColor(0.5f), Math.max(0.5f, fx.light)) | 0xFF000000;
        float k = a * 0.55f * (0.6f + 0.4f * s.bright);
        Glass.Pane p = this.pane(fx, f, s, 0.008);
        RenderState.decal(true);
        RenderState.translucent(false);
        try {
            int sub;
            float ring = Easing.clamp01((fx.styleTime() - 0.25f) / 0.1f);
            int n = sub = fx.ground.isFlat() ? 1 : 3;
            if (c.stone) {
                this.ringLead(fx, s, p, 0.0, 0.655, CathedralLightStyle.alpha(shade, k * 0.7f * ring));
            }
            for (int i = 0; i < c.n; ++i) {
                float l = CathedralLightStyle.lit(fx, c, i);
                if (l <= 0.01f) continue;
                int n2 = this.cell(c, i, turn, 1.0, this.center);
                if (!this.grounded(fx, s, this.center[0], this.center[1])) continue;
                CathedralLightStyle.lead(p, this.tu, this.tv, n2, 0.044800000000000006, CathedralLightStyle.alpha(shade, k * l), sub);
            }
            this.ringLead(fx, s, p, 0.655, 0.705, CathedralLightStyle.alpha(shade, k * ring));
            this.ringLead(fx, s, p, 0.875, 1.0, CathedralLightStyle.alpha(shade, k * 0.8f * ring));
        }
        finally {
            RenderState.decal(false);
            p.onGround(null, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void light(LandingFx fx, FxFrame f, State s, Glass.Cells c, double turn, float a) {
        float k = a * s.bright * 0.85f;
        if (k <= 0.003f) {
            return;
        }
        Glass.Pane p = this.pane(fx, f, s, 0.012);
        int sub = fx.ground.isFlat() ? 1 : 3;
        RenderState.decal(true);
        RenderState.additive();
        try {
            for (int i = 0; i < c.n; ++i) {
                float l = CathedralLightStyle.lit(fx, c, i);
                if (l <= 0.01f) continue;
                int n = this.cell(c, i, turn, 0.9, this.center);
                if (!this.grounded(fx, s, this.center[0], this.center[1])) continue;
                int base = ColorUtil.shade(this.palette[c.color[i]], 0.9f + 0.2f * CathedralLightStyle.hash(i, 13));
                float flash = (1.0f - l) * 0.6f + 0.15f * (1.0f - Easing.clamp01((fx.styleTime() - 0.25f * (float)(c.rad[i] / 0.875)) / 0.2f));
                int mid = CathedralLightStyle.alpha(ColorUtil.lerp(base, -1, 0.3f + flash), k * l);
                int edge = CathedralLightStyle.alpha(base, k * l * 0.75f);
                CathedralLightStyle.fan(p, this.tu, this.tv, n, this.center[0], this.center[1], mid, edge, sub);
            }
        }
        finally {
            RenderState.decal(false);
            p.onGround(null, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private static void fan(Glass.Pane p, double[] u, double[] v, int n, double cu, double cv, int mid, int edge, int sub) {
        if (sub <= 1) {
            Glass.glass(p, u, v, n, cu, cv, mid, edge);
            return;
        }
        int tex = Glass.texture();
        for (int k = 0; k < n; ++k) {
            int k2 = (k + 1) % n;
            double au = u[k] - cu;
            double av = v[k] - cv;
            double bu = u[k2] - u[k];
            double bv = v[k2] - v[k];
            for (int i = 0; i < sub; ++i) {
                for (int j = 0; j <= i; ++j) {
                    CathedralLightStyle.tri(p, tex, cu, cv, au, av, bu, bv, sub, mid, edge, i, j, i + 1, j, i + 1, j + 1);
                    if (j >= i) continue;
                    CathedralLightStyle.tri(p, tex, cu, cv, au, av, bu, bv, sub, mid, edge, i, j, i + 1, j + 1, i, j + 1);
                }
            }
        }
    }

    private static void tri(Glass.Pane p, int tex, double cu, double cv, double au, double av, double bu, double bv, int sub, int mid, int edge, int i0, int j0, int i1, int j1, int i2, int j2) {
        double u0 = cu + (au * (double)i0 + bu * (double)j0) / (double)sub;
        double v0 = cv + (av * (double)i0 + bv * (double)j0) / (double)sub;
        double u1 = cu + (au * (double)i1 + bu * (double)j1) / (double)sub;
        double v1 = cv + (av * (double)i1 + bv * (double)j1) / (double)sub;
        double u2 = cu + (au * (double)i2 + bu * (double)j2) / (double)sub;
        double v2 = cv + (av * (double)i2 + bv * (double)j2) / (double)sub;
        int c0 = ColorUtil.lerp(mid, edge, (float)i0 / (float)sub);
        int c1 = ColorUtil.lerp(mid, edge, (float)i1 / (float)sub);
        int c2 = ColorUtil.lerp(mid, edge, (float)i2 / (float)sub);
        Vfx.quadUV(tex, p.x(u0, v0), p.y(u0, v0), p.z(u0, v0), u0 * 1.6, v0 * 1.6, c0, p.x(u1, v1), p.y(u1, v1), p.z(u1, v1), u1 * 1.6, v1 * 1.6, c1, p.x(u2, v2), p.y(u2, v2), p.z(u2, v2), u2 * 1.6, v2 * 1.6, c2, p.x(u2, v2), p.y(u2, v2), p.z(u2, v2), u2 * 1.6, v2 * 1.6, c2);
    }

    private static void lead(Glass.Pane p, double[] u, double[] v, int n, double width, int col, int sub) {
        if (sub <= 1) {
            Glass.lead(p, u, v, n, width, col);
            return;
        }
        double hw = width * 0.5;
        for (int k = 0; k < n; ++k) {
            int k2 = (k + 1) % n;
            double eu = u[k2] - u[k];
            double ev = v[k2] - v[k];
            double el = Math.sqrt(eu * eu + ev * ev);
            if (el < 1.0E-6) continue;
            double pu = -(ev /= el) * hw;
            double pv = (eu /= el) * hw;
            double su = u[k] - eu * hw;
            double sv = v[k] - ev * hw;
            double len = el + 2.0 * hw;
            int pieces = Math.max(1, (int)Math.ceil(len * p.scale / 0.12));
            for (int q = 0; q < pieces; ++q) {
                double a0 = len * (double)q / (double)pieces;
                double a1 = len * (double)(q + 1) / (double)pieces;
                double u0 = su + eu * a0;
                double v0 = sv + ev * a0;
                double u1 = su + eu * a1;
                double v1 = sv + ev * a1;
                Vfx.quadUV(Textures.WHITE, p.x(u0 - pu, v0 - pv), p.y(u0 - pu, v0 - pv), p.z(u0 - pu, v0 - pv), 0.5, 0.5, col, p.x(u1 - pu, v1 - pv), p.y(u1 - pu, v1 - pv), p.z(u1 - pu, v1 - pv), 0.5, 0.5, col, p.x(u1 + pu, v1 + pv), p.y(u1 + pu, v1 + pv), p.z(u1 + pu, v1 + pv), 0.5, 0.5, col, p.x(u0 + pu, v0 + pv), p.y(u0 + pu, v0 + pv), p.z(u0 + pu, v0 + pv), 0.5, 0.5, col);
            }
        }
    }

    private void ringLead(LandingFx fx, State s, Glass.Pane p, double r0, double r1, int col) {
        if (col >>> 24 == 0) {
            return;
        }
        double rm = (r0 + r1) * 0.5;
        for (int i = 0; i < 48; ++i) {
            double c0 = Glass.RING_COS[i];
            double c1 = Glass.RING_COS[i + 1];
            double cm = (c0 + c1) * 0.5;
            double s0 = Glass.RING_SIN[i];
            double s1 = Glass.RING_SIN[i + 1];
            double sm = (s0 + s1) * 0.5;
            if (!this.grounded(fx, s, cm * rm, sm * rm)) continue;
            Vfx.quadUV(Textures.WHITE, p.x(c0 * r0, s0 * r0), p.y(c0 * r0, s0 * r0), p.z(c0 * r0, s0 * r0), 0.5, 0.5, col, p.x(c1 * r0, s1 * r0), p.y(c1 * r0, s1 * r0), p.z(c1 * r0, s1 * r0), 0.5, 0.5, col, p.x(c1 * r1, s1 * r1), p.y(c1 * r1, s1 * r1), p.z(c1 * r1, s1 * r1), 0.5, 0.5, col, p.x(c0 * r1, s0 * r1), p.y(c0 * r1, s0 * r1), p.z(c0 * r1, s0 * r1), 0.5, 0.5, col);
        }
    }

    private void column(LandingFx fx, FxFrame f, State s, float a) {
        float on = Easing.smoothstep(0.12f, 0.35f, fx.styleTime());
        Camera cam = Vfx.camera();
        double x = f.rx(fx.x());
        double z = f.rz(fx.z());
        double y0 = f.ry(fx.y() + 0.02);
        double y1 = f.ry(fx.y() + s.height);
        double dx = cam.posX - x;
        double dz = cam.posZ - z;
        float near = Easing.smoothstep(0.7f, 1.8f, (float)Math.sqrt(dx * dx + dz * dz));
        float k = a * on * near * s.bright;
        if (k <= 0.003f) {
            return;
        }
        int light = this.color.getColor(0.5f) | 0xFF000000;
        RenderState.additive();
        Glass.shaft(cam, x, y0, z, x, y1, z, s.radius * 1.7, s.radius * 2.1, CathedralLightStyle.alpha(light, 0.3f * k));
        Glass.shaft(cam, x, y0, z, x, y1, z, s.radius * 0.9, s.radius * 1.1, CathedralLightStyle.alpha(light, 0.42f * k));
    }

    private void motes(LandingFx fx, FxFrame f, State s) {
        float t = fx.styleTime();
        if (t > 1.0f || f.dt <= 0.0f) {
            return;
        }
        s.moteDebt += f.dt * 22.0f * Math.min(2.0f, fx.density) * (float)(s.radius / 1.35);
        int light = this.color.getColor(0.5f) | 0xFF000000;
        while (s.moteDebt >= 1.0f) {
            int i;
            s.moteDebt -= 1.0f;
            ++s.motes;
            double ang = (double)fx.rand(1000 + i % 400) * (Math.PI * 2);
            double d = Math.sqrt(fx.rand(1400 + i % 400)) * s.radius * 0.8;
            double x = fx.x() + Math.cos(ang) * d;
            double z = fx.z() + Math.sin(ang) * d;
            double y = fx.y() + 0.1 + (double)fx.rand(1800 + i % 400) * s.height * (this.column.get() ? 0.75 : 0.25);
            int col = i % 3 == 0 ? light : this.palette[i % 4];
            fx.particles.spawn(3, x, y, z, (fx.rand(2200 + i % 400) - 0.5f) * 0.08f, 0.12f + fx.rand(2600 + i % 400) * 0.18f, (fx.rand(3000 + i % 400) - 0.5f) * 0.08f, fx.seconds(0.9f + fx.rand(3400 + i % 400) * 0.6f), 0.035f + fx.rand(3800 + i % 400) * 0.03f).end(0.01f).drag(0.6f).color(col).alpha(fx.alpha() * s.bright).flags(2).sway(0.06f, fx.rand(4200 + i % 400)).wind(0.25f);
        }
    }

    private static float hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (float)(h >>> 8) / 1.6777216E7f;
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        Glass.Cells c = CathedralLightStyle.cells(this.pattern.get());
        int lit = 0;
        for (int i = 0; i < c.n; ++i) {
            if (!(CathedralLightStyle.lit(fx, c, i) > 0.5f)) continue;
            ++lit;
        }
        float t = fx.styleTime();
        String phase = t < 0.32f ? "lighting up ring by ring" : (t < 1.0f ? "holding, turning" : (t < 1.6f ? "fading" : "gone"));
        return String.format(Locale.ROOT, "%s; %s, %d of %d cells lit, radius %.2f, column %s (%.2f high), %d motes, brightness %.2f, %s; fall %.1f (x%.2f)%s; %s, light %.2f", phase, this.pattern.get().displayName(), lit, c.n, s.radius, this.column.get() && !s.jump ? "on" : "off", s.height, s.motes, Float.valueOf(s.bright), this.glassColors.get().displayName(), Float.valueOf(fx.land.fallHeight), Float.valueOf(fx.land.fallScale), s.jump ? ", a jump" : "", fx.lod ? "far" : "near", Float.valueOf(fx.light));
    }

    private static final class State {
        boolean jump;
        double radius;
        double height;
        double yaw;
        float bright;
        float moteDebt;
        int motes;

        private State() {
        }
    }

    public static enum Pattern implements Displayable
    {
        ROSE("Rose", "A rose window's petals and rings"),
        MANDALA("Mandala", "Rings of pointed cells"),
        LANCET("Lancet trio", "Three tall lancets in a circle of stone");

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


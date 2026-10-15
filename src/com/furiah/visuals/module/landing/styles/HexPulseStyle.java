/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;

public final class HexPulseStyle
extends LandingStyleBase {
    public final BooleanSetting honeycomb;
    public final ModeSetting<Align> align;
    private static final int MAX_HEXES = 7;
    private final double[] hexX = new double[7];
    private final double[] hexZ = new double[7];
    private final double[] hexR = new double[7];
    private final float[] hexA = new float[7];
    private final float[] hexT = new float[7];
    private final float[] hexW = new float[7];
    private int hexes;

    public HexPulseStyle(LandingImpactModule module) {
        super(module, LandingStyle.HEX_PULSE, 1.0f, 2.0f, new ColorSetting("hexpulse.color", "Color", "Hexagon glow (gradient: around the outline).", -16714336));
        this.honeycomb = this.setting(new BooleanSetting("hexpulse.honeycomb", "Honeycomb", "Six smaller hexagons light up around it.", true));
        this.align = this.setting(new ModeSetting<Align>("hexpulse.align", "Align", "Which way the hexagon points.", Align.class, Align.FACING));
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        float p = fx.progress();
        float a = fx.alpha() * (1.0f - Easing.smoothstep(0.45f, 1.0f, p));
        if (a <= 0.003f) {
            return;
        }
        double base = this.align.get() == Align.FACING ? Math.toRadians(fx.land.yaw + 90.0f) : Math.PI * 2 * (double)fx.rand(1);
        double rot = base + 0.26 * (double)Easing.outCubic(p);
        float pop = Math.max(0.0f, Easing.outBack(Easing.clamp01(p / 0.22f), 1.9f));
        double r = 0.95 * (double)fx.size * (double)pop;
        RenderState.decal(true);
        this.hexes = 0;
        this.keep(fx.x(), fx.z(), r, a, 0.0f, 1.0f);
        if (this.honeycomb.get()) {
            double small = 0.95 * (double)fx.size * 0.42;
            for (int k = 0; k < 6; ++k) {
                float q = Easing.clamp01((p - 0.12f - (float)k * 0.045f) / 0.3f);
                if (q <= 0.0f) continue;
                float popK = Math.max(0.0f, Easing.outBack(q, 2.2f));
                float ak = a * Easing.smoothstep(0.0f, 0.3f, q) * (1.0f - 0.35f * Easing.smoothstep(0.4f, 1.0f, q));
                double dir = base + 0.5235987755982988 + (double)k * Math.PI / 3.0 + 0.26 * (double)Easing.outCubic(p);
                double dist = 0.95 * (double)fx.size + small * 0.98;
                this.keep(fx.x() + Math.cos(dir) * dist, fx.z() + Math.sin(dir) * dist, small * (double)popK, ak, (float)(k + 1) / 7.0f, 0.7f);
            }
        }
        RenderState.translucent(false);
        for (int i = 0; i < this.hexes; ++i) {
            Ground.disc(f, fx.ground, Textures.HEX_FILL, this.hexX[i], this.hexZ[i], this.hexR[i], rot, HexPulseStyle.alpha(this.color.getColor(this.hexT[i] + 0.5f), 0.36f * this.hexA[i]), 3, 24);
        }
        int offset = 0;
        for (int i = 0; i < this.hexes; ++i) {
            offset = this.outline(fx, f, i, rot, offset);
        }
        Neon.flush();
        RenderState.decal(false);
    }

    private void keep(double cx, double cz, double r, float a, float t0, float width) {
        if (r <= 0.01 || a <= 0.003f || this.hexes >= 7) {
            return;
        }
        this.hexX[this.hexes] = cx;
        this.hexZ[this.hexes] = cz;
        this.hexR[this.hexes] = r;
        this.hexA[this.hexes] = a;
        this.hexT[this.hexes] = t0;
        this.hexW[this.hexes] = width;
        ++this.hexes;
    }

    private int outline(LandingFx fx, FxFrame f, int i, double rot, int offset) {
        int per = 5;
        int n = 6 * per + 1;
        for (int k = 0; k < n; ++k) {
            int side = Math.min(5, k / per);
            float along = (float)(k - side * per) / (float)per;
            double a0 = rot + (double)side * Math.PI / 3.0;
            double a1 = rot + (double)(side + 1) * Math.PI / 3.0;
            double x0 = this.hexX[i] + Math.cos(a0) * this.hexR[i];
            double z0 = this.hexZ[i] + Math.sin(a0) * this.hexR[i];
            double x1 = this.hexX[i] + Math.cos(a1) * this.hexR[i];
            double z1 = this.hexZ[i] + Math.sin(a1) * this.hexR[i];
            Vfx.X[offset + k] = x0 + (x1 - x0) * (double)along;
            Vfx.Z[offset + k] = z0 + (z1 - z0) * (double)along;
            Vfx.W[offset + k] = (float)(0.1 * (double)this.hexW[i] * Math.sqrt(fx.size));
            Vfx.C[offset + k] = HexPulseStyle.alpha(this.color.getColor(HexPulseStyle.loop(this.hexT[i] + ((float)side + along) / 6.0f)), this.hexA[i]);
        }
        Ground.toRender(f, fx.ground, offset, n);
        Neon.addFlat(offset, n);
        return offset + n;
    }

    public static enum Align implements Displayable
    {
        FACING("Facing", "Lined up with the player"),
        RANDOM("Random", "A random angle");

        private final String displayName;
        private final String description;

        private Align(String displayName, String description) {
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


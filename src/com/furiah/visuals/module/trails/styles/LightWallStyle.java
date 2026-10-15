/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.trail.GroundCache;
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
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;

public final class LightWallStyle
extends TrailStyleBase {
    public final SliderSetting height;
    public final SliderSetting edge;
    public final SliderSetting fillOpacity;
    public final ModeSetting<Variant> variant;
    public final BooleanSetting rise;
    public final BooleanSetting scan;
    public final BooleanSetting dashed;
    private final GroundCache ground = new GroundCache();
    private static final double[] PX = new double[1024];
    private static final double[] PY = new double[1024];
    private static final double[] PZ = new double[1024];
    private static final double[] BASE = new double[1024];
    private static final double[] TOP = new double[1024];
    private static final int[] COL = new int[1024];
    private static final float[] WID = new float[1024];
    private int wallPieces;

    public LightWallStyle(TrailsModule module) {
        super(module, TrailStyle.LIGHT_WALL, LightWallStyle.spec().color("Wall", -11540737).size(0.02, 0.2, 0.06, 0.01).taper(20.0).anchor(TrailAnchor.FEET, true).animated());
        this.variant = this.setting(new ModeSetting<Variant>("light_wall.variant", "Variant", "A standing wall, a line on the ground, or both.", Variant.class, Variant.WALL));
        this.height = this.setting(new SliderSetting("light_wall.height", "Height", "How tall the wall stands.", 0.2, 2.0, 0.6, 0.05).unit(" blocks"));
        this.rise = this.setting(new BooleanSetting("light_wall.rise", "Rise with Jumps", "The wall's top follows your feet when you jump.", false));
        this.edge = this.setting(new SliderSetting("light_wall.edge", "Edge Brightness", "How bright the top edge and the base line are.", 0.0, 100.0, 80.0, 1.0).unit("%"));
        this.fillOpacity = this.setting(new SliderSetting("light_wall.fill", "Fill Opacity", "How strong the light between the edges is.", 0.0, 100.0, 35.0, 1.0).unit("%"));
        this.scan = this.setting(new BooleanSetting("light_wall.scan", "Scan Lines", "Thin lines drifting up the wall.", false));
        this.dashed = this.setting(new BooleanSetting("light_wall.dashed", "Dashed", "The wall in dashes.", false));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.height);
        out.add(this.edge);
        out.add(this.fillOpacity);
    }

    public int wallPiecesForTest() {
        return this.wallPieces;
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        TrailShape s = p.shape;
        Variant v = this.variant.get();
        this.wallPieces = 0;
        for (int k = 0; k < s.runs; ++k) {
            int n = this.fill(p, f, k, this.size.getFloat(), -1.0f, 0.0f);
            if (n < 2) continue;
            this.groundOf(p, f, s, k, n);
            int start = 0;
            for (int j = 1; j <= n; ++j) {
                if (j != n && !(Math.abs(BASE[j] - BASE[j - 1]) > 1.05)) continue;
                if (j - start >= 2) {
                    this.piece(p, f, s, k, start, j, v);
                    ++this.wallPieces;
                }
                start = j;
            }
        }
    }

    private void groundOf(PlayerTrail p, TrailFrame f, TrailShape s, int k, int n) {
        int from = s.runStart[k];
        double h = (double)this.height.getFloat() * Math.sqrt(p.widthScale);
        boolean dash = this.dashed.get();
        double last = Double.NaN;
        for (int j = 0; j < n; ++j) {
            LightWallStyle.PX[j] = Vfx.X[j];
            LightWallStyle.PY[j] = Vfx.Y[j];
            LightWallStyle.PZ[j] = Vfx.Z[j];
            LightWallStyle.WID[j] = Vfx.W[j];
            int c = Vfx.C[j];
            if (dash && ((int)Math.floor(s.along[from + j] / 0.35f) & 1) == 1) {
                c = ColorUtil.mulAlpha(c, 0.12f);
            }
            LightWallStyle.COL[j] = c;
            double wx = PX[j] + f.viewX;
            double feet = PY[j] + f.viewY - 0.06;
            double wz = PZ[j] + f.viewZ;
            double g = this.ground.surface(f.world, wx, feet, wz, 0.6, 3.0);
            if (Double.isNaN(g)) {
                g = Double.isNaN(last) ? feet : last;
            }
            last = g;
            LightWallStyle.BASE[j] = g - f.viewY + 0.012;
            LightWallStyle.TOP[j] = this.rise.get() ? Math.max(BASE[j], feet - f.viewY) + h : BASE[j] + h;
        }
    }

    private void piece(PlayerTrail p, TrailFrame f, TrailShape s, int k, int a, int b, Variant v) {
        float edges = this.edge.getFloat() / 100.0f;
        float fillA = this.fillOpacity.getFloat() / 100.0f;
        float glowAmount = this.glow.getFloat() / 100.0f;
        RenderState.additive();
        if (v != Variant.LINE) {
            if (fillA > 0.0f) {
                for (int pass = 0; pass < 2; ++pass) {
                    if (pass == 0) {
                        RenderState.translucent(false);
                    } else {
                        RenderState.additive();
                    }
                    float bottom = pass == 0 ? 0.95f : 0.45f;
                    float top = pass == 0 ? 0.12f : 0.16f;
                    for (int j = a + 1; j < b; ++j) {
                        int c0 = COL[j - 1];
                        int c1 = COL[j];
                        int b0 = ColorUtil.mulAlpha(c0, fillA * bottom);
                        int b1 = ColorUtil.mulAlpha(c1, fillA * bottom);
                        int t0 = ColorUtil.mulAlpha(c0, fillA * top);
                        int t1 = ColorUtil.mulAlpha(c1, fillA * top);
                        Vfx.quad(PX[j - 1], BASE[j - 1], PZ[j - 1], PX[j - 1], TOP[j - 1], PZ[j - 1], PX[j], TOP[j], PZ[j], PX[j], BASE[j], PZ[j], b0, t0, t1, b1);
                    }
                }
            }
            RenderState.translucent(false);
            this.edgeLine(f, a, b, 1.0, Textures.LINE_GLOW, 1.4f, 0.45f * edges, 0.0f);
            this.edgeLine(f, a, b, 0.0, Textures.LINE_GLOW, 1.8f, 0.55f * edges, 0.0f);
            RenderState.additive();
            if (this.scan.get()) {
                double rate = 0.45 * (double)this.animSpeed.getFloat() / 100.0;
                for (int line = 0; line < 3; ++line) {
                    double u = (f.now * rate + (double)line / 3.0) % 1.0;
                    this.edgeLine(f, a, b, u, Textures.LINE_GLOW, 0.6f, 0.35f * (float)(1.0 - u), 0.0f);
                }
            }
            this.edgeLine(f, a, b, 1.0, Textures.LINE_GLOW, 2.2f + 3.0f * glowAmount, 0.35f * edges * (0.4f + glowAmount), 0.0f);
            this.edgeLine(f, a, b, 1.0, Textures.LINE_CORE, 0.9f, 0.85f * edges, 1.0f);
            this.edgeLine(f, a, b, 0.0, Textures.LINE_GLOW, 2.6f + 3.0f * glowAmount, 0.45f * edges * (0.4f + glowAmount), 0.0f);
            this.edgeLine(f, a, b, 0.0, Textures.LINE_CORE, 1.2f, edges, 1.0f);
        }
        if (v != Variant.WALL) {
            int n = 0;
            for (int j = a; j < b; ++j) {
                Vfx.X[n] = PX[j];
                Vfx.Y[n] = BASE[j] + 0.004;
                Vfx.Z[n] = PZ[j];
                Vfx.W[n] = WID[j] * 4.0f;
                Vfx.C[n] = COL[j];
                ++n;
            }
            TrailStrip.sides(0, n, 1, f.cam.posX, f.cam.posY, f.cam.posZ, 0.0f, null, 0);
            RenderState.translucent(false);
            TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.0f, 0.0, 0.6f);
            RenderState.additive();
            TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.6f + 2.0f * glowAmount, 0.0, 0.5f);
            TrailStrip.draw(Textures.LINE_CORE, 0, n, 0.45f, 0.0, Math.max(0.3f, edges));
        }
    }

    private void edgeLine(TrailFrame f, int a, int b, double u, int texture, float widthScale, float alpha, float white) {
        if (alpha <= 0.0f) {
            return;
        }
        int n = 0;
        for (int j = a; j < b; ++j) {
            Vfx.X[n] = PX[j];
            Vfx.Y[n] = BASE[j] + (TOP[j] - BASE[j]) * u;
            Vfx.Z[n] = PZ[j];
            Vfx.W[n] = WID[j];
            int c = COL[j];
            Vfx.C[n] = white > 0.0f ? c & 0xFF000000 | ColorUtil.lerp(c, ColorUtil.core(c), white) & 0xFFFFFF : c;
            ++n;
        }
        TrailStrip.sides(0, n, 0, f.cam.posX, f.cam.posY, f.cam.posZ, 0.0f, null, 0);
        TrailStrip.draw(texture, 0, n, widthScale, 0.0, alpha);
    }

    public static enum Variant implements Displayable
    {
        WALL("Wall", "A standing sheet of light"),
        LINE("Ground line", "A flat glowing line on the ground"),
        BOTH("Both", "The wall and the line");

        private final String name;
        private final String description;

        private Variant(String name, String description) {
            this.name = name;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.name;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}


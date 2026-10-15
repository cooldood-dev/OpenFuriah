/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.fx.trail.TrailShape;
import com.furiah.visuals.fx.trail.TrailStrip;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class RibbonStyle
extends TrailStyleBase {
    private static final float GAP = 0.35f;
    public final ModeSetting<Orientation> orientation = this.setting(new ModeSetting<Orientation>("ribbon.orientation", "Orientation", "Facing camera never looks paper-thin; Flat lies level like a scarf; Upright stands.", Orientation.class, Orientation.FACING));
    public final SliderSetting bands = this.setting(new SliderSetting("ribbon.bands", "Bands", "Parallel bands with small gaps; with Gradient or Chroma each band gets its own hue, for a prism look.", 1.0, 5.0, 1.0, 1.0));
    public final SliderSetting twist = (SliderSetting)this.setting(new SliderSetting("ribbon.twist", "Twist", "Turns the band around its path (100%: a full turn every block).", 0.0, 100.0, 0.0, 1.0).unit("%").visibleWhen(new BooleanSupplier(){

        @Override
        public boolean getAsBoolean() {
            return RibbonStyle.this.orientation.get() != Orientation.FACING;
        }
    }));
    public final SliderSetting core = this.setting(new SliderSetting("ribbon.core", "Core Brightness", "The white-hot line down the band's middle.", 0.0, 100.0, 70.0, 1.0).unit("%"));
    public final BooleanSetting glint = this.setting(new BooleanSetting("ribbon.glint", "Glint", "A light sweep runs from head to tail, at the same moments as the island's glint.", false));

    public RibbonStyle(TrailsModule module) {
        super(module, TrailStyle.RIBBON, RibbonStyle.spec().color("Trail", -9447169).size(0.05, 1.0, 0.25, 0.01).taper(70.0).anchor(TrailAnchor.WAIST, false));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.core);
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        float bandW;
        TrailShape s = p.shape;
        int count = Math.max(1, this.bands.getInt());
        float size = this.size.getFloat();
        float f2 = bandW = count == 1 ? size : size / ((float)count + (float)(count - 1) * 0.35f);
        int mode = this.orientation.get() == Orientation.FLAT ? 1 : (this.orientation.get() == Orientation.UPRIGHT ? 2 : 0);
        float turns = this.twist.getFloat() / 100.0f;
        float glowAmount = this.glow.getFloat() / 100.0f;
        float coreAmount = this.core.getFloat() / 100.0f;
        float sweep = this.glint.get() ? RibbonStyle.glintAt(s.length) : Float.NaN;
        for (int k = 0; k < s.runs; ++k) {
            int n = this.fill(p, f, k, bandW, -1.0f, 0.0f);
            if (n < 2) continue;
            TrailStrip.sides(0, n, mode, f.cam.posX, f.cam.posY, f.cam.posZ, turns, s.along, s.runStart[k]);
            for (int b = 0; b < count; ++b) {
                double offset;
                double d = offset = count == 1 ? 0.0 : ((double)b - (double)(count - 1) / 2.0) * 1.3499999940395355;
                if (b > 0) {
                    this.recolor(p, f, k, n, (float)b * 0.18f);
                }
                RenderState.translucent(false);
                TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.3f, offset, 0.6f);
                RenderState.additive();
                TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.4f + 2.4f * glowAmount, offset, 0.5f * glowAmount);
                TrailStrip.draw(Textures.LINE_GLOW, 0, n, 0.95f, offset, 0.55f);
                if (!(coreAmount > 0.0f) && Float.isNaN(sweep)) continue;
                RibbonStyle.toCore(n);
                TrailStrip.draw(Textures.LINE_CORE, 0, n, 0.26f, offset, 0.85f * coreAmount);
                if (Float.isNaN(sweep)) continue;
                RibbonStyle.glintColors(s, k, n, sweep);
                TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.25f, offset, 1.0f);
            }
        }
    }

    private static void toCore(int n) {
        for (int j = 0; j < n; ++j) {
            int c = Vfx.C[j];
            Vfx.C[j] = c & 0xFF000000 | ColorUtil.core(c) & 0xFFFFFF;
        }
    }

    private static void glintColors(TrailShape s, int k, int n, float at) {
        int from = s.runStart[k];
        for (int j = 0; j < n; ++j) {
            float d = (s.along[from + j] - at) / 0.45f;
            float bump = (float)Math.exp(-d * d) * (FuriahsVisuals.instance.isReduceFlashing() ? 0.45f : 0.9f);
            int a = Math.round(255.0f * POINT_ALPHA[j] * Math.min(1.0f, bump));
            Vfx.C[j] = a << 24 | Vfx.C[j] & 0xFFFFFF;
        }
    }

    private static float glintAt(float length) {
        WaterMarkModule wm = FuriahsVisuals.instance == null ? null : FuriahsVisuals.instance.getWaterMark();
        float sweepTime = wm == null ? 0.9f : Math.max(0.2f, wm.glintSweep());
        float every = wm == null ? 4.0f : wm.glintEvery();
        float period = Math.max(every, sweepTime + 0.25f);
        double now = ClientClock.seconds();
        double t = (now - Math.floor(now / (double)period) * (double)period) / (double)sweepTime;
        if (t <= 0.0 || t >= 1.0) {
            return Float.NaN;
        }
        return -0.5f + (length + 1.0f) * Easing.inOutSine((float)t);
    }

    public static enum Orientation implements Displayable
    {
        FACING("Facing camera", "Always turned to the camera: it never looks paper-thin"),
        FLAT("Flat", "Lies level, like a scarf in the wind"),
        UPRIGHT("Upright", "A standing band");

        private final String name;
        private final String description;

        private Orientation(String name, String description) {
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


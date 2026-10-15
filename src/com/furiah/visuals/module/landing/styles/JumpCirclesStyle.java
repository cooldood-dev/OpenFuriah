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
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class JumpCirclesStyle
extends LandingStyleBase {
    private static final int SEGMENTS = 96;
    private static final int DASHES = 26;
    public final SliderSetting rings = this.setting(new SliderSetting("circles.rings", "Rings", "How many rings, 80 ms apart.", 1.0, 3.0, 2.0, 1.0));
    public final SliderSetting radius = this.setting(new SliderSetting("circles.radius", "Radius", "How far the rings reach.", 0.5, 3.0, 1.5, 0.05).unit(" blocks"));
    public final SliderSetting thickness = this.setting(new SliderSetting("circles.thickness", "Thickness", "Width of the rings.", 0.5, 2.0, 1.0, 0.05).unit("x"));
    public final ModeSetting<Line> line = this.setting(new ModeSetting<Line>("circles.line", "Line", "How the rings are drawn.", Line.class, Line.SOLID));
    private int offset;

    public JumpCirclesStyle(LandingImpactModule module) {
        super(module, LandingStyle.JUMP_CIRCLES, 1.2f, 1.6f, new ColorSetting("circles.color", "Color", "Ring glow (gradient: around each ring).", -5215233));
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        float p = fx.progress();
        float fadeAll = 1.0f - Easing.smoothstep(0.5f, 1.0f, p);
        int n = this.rings.getInt();
        double maxR = this.radius.get() * (double)fx.size;
        float th = this.thickness.getFloat();
        float stagger = 0.08f / fx.style.baseSeconds();
        RenderState.decal(true);
        this.offset = 0;
        block4: for (int k = 0; k < n; ++k) {
            float q = Easing.clamp01((p - (float)k * stagger) / 0.55f);
            if (q <= 0.0f) continue;
            double r = Math.max(0.04, maxR * (double)Easing.outQuint(q) * (1.0 - 0.12 * (double)k));
            float a = fx.alpha() * fadeAll * Easing.smoothstep(0.0f, 0.05f, q) * (1.0f - 0.18f * (float)k);
            if (a <= 0.003f) continue;
            float shift = (float)k * 0.21f;
            if (k == 0) {
                RenderState.translucent(false);
                Ground.disc(f, fx.ground, Textures.RADIAL_FILL, fx.x(), fx.z(), r, 0.0, JumpCirclesStyle.alpha(this.color.getColor(0.5f), 0.3f * a), 4, 32);
                RenderState.additive();
            }
            double w = 0.115 * (double)th * Math.sqrt(fx.size);
            switch (this.line.get()) {
                case DASHED: {
                    for (int d = 0; d < 26; ++d) {
                        double a0 = Math.PI * 2 * (double)d / 26.0 + (double)p * 0.4;
                        double span = 0.14016336454477538;
                        int c = JumpCirclesStyle.alpha(this.color.getColor(JumpCirclesStyle.loop((float)d / 26.0f + shift)), a);
                        for (int i = 0; i <= 4; ++i) {
                            double ang = a0 + span * (double)i / 4.0;
                            Vfx.X[this.offset + i] = fx.x() + Math.cos(ang) * r;
                            Vfx.Z[this.offset + i] = fx.z() + Math.sin(ang) * r;
                            Vfx.W[this.offset + i] = (float)w;
                            Vfx.C[this.offset + i] = c;
                        }
                        Ground.toRender(f, fx.ground, this.offset, 5);
                        Neon.addFlat(this.offset, 5);
                        this.offset += 5;
                    }
                    continue block4;
                }
                case DOUBLE: {
                    this.ring(fx, f, r, w * 0.8, a, shift);
                    this.ring(fx, f, r * 0.84, w * 0.6, a * 0.75f, shift + 0.3f);
                    continue block4;
                }
                default: {
                    this.ring(fx, f, r, w, a, shift);
                }
            }
        }
        Neon.flush();
        RenderState.decal(false);
    }

    private void ring(LandingFx fx, FxFrame f, double r, double w, float a, float shift) {
        int count = Ground.ringPoints(f, fx.ground, this.offset, fx.x(), fx.z(), r, w, 96, this.color, 0, a, shift);
        Neon.addFlat(this.offset, count);
        this.offset += count;
    }

    public static enum Line implements Displayable
    {
        SOLID("Solid", "One unbroken ring"),
        DASHED("Dashed", "A ring of dashes"),
        DOUBLE("Double", "Two rings side by side");

        private final String displayName;
        private final String description;

        private Line(String displayName, String description) {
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


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbientEnv;
import com.furiah.visuals.module.ambience.AmbientPool;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.ambience.AmbientStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;

final class BokehStyle
extends AmbientStyleBase {
    private static final float NEAR = 5.0f;
    private static final float FAR = 30.0f;
    final ModeSetting<Shape> shape;
    final SliderSetting orbSize;
    final SliderSetting softness;
    private final float[] flow = new float[3];

    BokehStyle(AmbienceModule module) {
        super(module, AmbientStyle.BOKEH, BokehStyle.spec());
        this.shape = this.setting(new ModeSetting<Shape>("bokeh.shape", "Shape", "Round or hexagonal (a hexagon aperture).", Shape.class, Shape.CIRCLE));
        this.orbSize = this.setting(new SliderSetting("bokeh.orbSize", "Orb Size", "How big the orbs are.", 0.5, 5.0, 1.8, 0.1).unit(" blocks"));
        this.softness = this.setting(new SliderSetting("bokeh.softness", "Softness", "From a crisp disc with a bright rim to a very soft glow.", 0.0, 100.0, 60.0, 5.0).unit("%"));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.baseDensity = 0.0012f;
        s.opacity = 28.0f;
        s.followWind = 20.0f;
        s.heightMin = 1.0f;
        s.heightMax = 14.0f;
        s.heightLimit = 40.0f;
        s.distance = 40;
        s.cap = 250;
        s.glow = false;
        s.densityHelp = "How many orbs there are.";
        return s;
    }

    @Override
    double volume(float r) {
        float far = Math.min(30.0f, r);
        float near = Math.min(5.0f, far * 0.5f);
        float band = Math.max(0.5f, this.highest() - this.lowest());
        return Math.PI * (double)(far * far - near * near) * (double)Math.min(band, 2.0f * far);
    }

    @Override
    protected boolean spawn(AmbientEnv env, int i, float r, boolean fresh) {
        float far = Math.min(30.0f, r);
        if (!this.randomPlace(env, i, far, Math.min(5.0f, far * 0.5f))) {
            return false;
        }
        AmbientPool p = this.pool;
        p.size[i] = this.rng.range(0.6f, 1.5f);
        double ang = (double)this.rng.next() * 6.283;
        p.a[i] = (float)Math.cos(ang) * this.rng.range(0.1f, 0.3f);
        p.b[i] = (float)Math.sin(ang) * this.rng.range(0.1f, 0.3f);
        p.c[i] = this.rng.next() * 6.283f;
        return true;
    }

    @Override
    protected boolean step(AmbientEnv env, int i, float r, float dt) {
        AmbientPool p = this.pool;
        float sp = this.speed.getFloat();
        this.windAt(env, i, this.followWind.getFloat() / 100.0f, this.flow);
        int n = i;
        p.x[n] = p.x[n] + (double)((p.a[i] + this.flow[0] * 0.3f) * sp * dt);
        int n2 = i;
        p.z[n2] = p.z[n2] + (double)((p.b[i] + this.flow[2] * 0.3f) * sp * dt);
        int n3 = i;
        p.y[n3] = p.y[n3] + (double)(0.08f * (float)Math.sin(p.age[i] * 0.4f + p.c[i]) * sp * dt);
        return true;
    }

    @Override
    protected boolean wrap(AmbientEnv env, int i, float r) {
        return super.wrap(env, i, Math.min(30.0f, r));
    }

    @Override
    void draw(AmbientEnv env) {
        float r = Math.min(30.0f, this.radius(env));
        float soft = this.softness.getFloat() / 100.0f;
        boolean hex = this.shape.get() == Shape.HEXAGON;
        RenderState.additive();
        if (soft < 1.0f) {
            this.layer(env, r, hex ? Textures.BOKEH_HEX : Textures.BOKEH_CIRCLE, 1.0f - soft);
        }
        if (soft > 0.0f) {
            this.layer(env, r, hex ? Textures.BOKEH_HEX_SOFT : Textures.BOKEH_CIRCLE_SOFT, soft);
        }
    }

    private void layer(AmbientEnv env, float r, int texture, float weight) {
        float s0 = this.orbSize.getFloat() * this.size.getFloat();
        float glowK = this.glowK();
        for (int i = 0; i < this.pool.count; ++i) {
            float s = s0 * this.pool.size[i];
            if (!this.place(env, i, s)) continue;
            float near = Easing.smoothstep(3.0f, 6.0f, this.dist);
            float shimmer = 0.85f + 0.15f * (float)Math.sin(env.time * 0.7 + (double)this.pool.c[i]);
            float a = this.fogged(this.fade(env, i, r)) * near * shimmer * weight * (1.0f + 0.5f * glowK);
            if (!(a > 0.003f)) continue;
            Vfx.sprite(texture, this.rx, this.ry, this.rz, s, 0.0f, ColorUtil.mulAlpha(this.color.getColor(this.hash(i, 7)), a));
        }
        Vfx.flush();
    }

    static enum Shape implements Displayable
    {
        CIRCLE("Circle", "Round discs"),
        HEXAGON("Hexagon", "Six-sided, like a camera's aperture");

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


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.MathHelper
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
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import net.minecraft.util.MathHelper;

final class SnowfallStyle
extends AmbientStyleBase {
    final ModeSetting<Flakes> flakes;
    final SliderSetting fallSpeed;
    final SliderSetting sway;
    final SliderSetting depthOfField;
    final BooleanSetting landAndMelt;
    private final float[] flow = new float[3];
    private static final float MELT_SECONDS = 1.5f;

    SnowfallStyle(AmbienceModule module) {
        super(module, AmbientStyle.SNOWFALL, SnowfallStyle.spec());
        this.flakes = this.setting(new ModeSetting<Flakes>("snow.flakes", "Flakes", "Soft round flakes, crisp crystals, or both.", Flakes.class, Flakes.MIXED));
        this.fallSpeed = this.setting(new SliderSetting("snow.fall", "Fall Speed", "How fast the flakes fall.", 0.2, 3.0, 1.0, 0.05).unit("\u00d7"));
        this.sway = this.setting(new SliderSetting("snow.sway", "Sway", "How much they swing from side to side.", 0.0, 100.0, 50.0, 5.0).unit("%"));
        this.depthOfField = this.setting(new SliderSetting("snow.dof", "Depth of Field", "Flakes right in front of the camera get bigger and softly blurred.", 0.0, 100.0, 60.0, 5.0).unit("%"));
        this.landAndMelt = this.setting(new BooleanSetting("snow.melt", "Land & Melt", "A flake that reaches a block stays on it and melts away.", true));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.baseDensity = 0.028f;
        s.nearBias = 2.5f;
        s.opacity = 90.0f;
        s.glow = false;
        s.followWind = 40.0f;
        s.heightMin = 0.0f;
        s.heightMax = 14.0f;
        s.heightLimit = 60.0f;
        s.cap = 1500;
        s.collides = true;
        s.light = true;
        s.color = new ColorSetting("snow.color", "Color", "The flakes' color (white by default).", ColorSetting.Mode.STATIC, -1, -2691841, 1.0);
        s.densityHelp = "How much snow falls.";
        return s;
    }

    @Override
    protected boolean spawn(AmbientEnv env, int i, float r, boolean fresh) {
        if (!this.randomPlace(env, i, r, 0.0f)) {
            return false;
        }
        AmbientPool p = this.pool;
        if (!fresh && !Double.isNaN(p.ground[i])) {
            double top = this.bandTop(env, i);
            double y = Math.max(p.ground[i] + (double)this.lowest(), top - (double)this.rng.next() * Math.min(2.0, top - p.ground[i]));
            if (!env.solidAt(p.x[i], y, p.z[i])) {
                p.teleport(i, p.x[i], y, p.z[i]);
            }
        }
        p.a[i] = this.rng.next() * 6.283f;
        p.b[i] = this.rng.signed() * 1.4f;
        p.c[i] = this.rng.next() * 6.283f;
        p.vx[i] = MathHelper.func_76134_b((float)(p.c[i] * 3.1f));
        p.vz[i] = MathHelper.func_76126_a((float)(p.c[i] * 3.1f));
        Flakes f = this.flakes.get();
        p.d[i] = f == Flakes.SOFT ? 0.0f : (f == Flakes.CRYSTAL ? 1.0f : (this.rng.next() < 0.45f ? 1.0f : 0.0f));
        p.e[i] = 0.0f;
        p.size[i] = this.rng.range(0.6f, 1.35f);
        p.life[i] = this.rng.range(0.75f, 1.25f);
        p.age[i] = 0.0f;
        return true;
    }

    @Override
    protected boolean step(AmbientEnv env, int i, float r, float dt) {
        AmbientPool p = this.pool;
        if (p.e[i] > 0.0f) {
            int n = i;
            p.e[n] = p.e[n] + dt / 1.5f;
            return p.e[i] < 1.0f;
        }
        float sp = this.speed.getFloat();
        this.windAt(env, i, this.followWind.getFloat() / 100.0f, this.flow);
        float fall = 1.15f * this.fallSpeed.getFloat() * p.life[i] * (p.d[i] > 0.5f ? 0.85f : 1.0f);
        float sw = this.sway.getFloat() / 100.0f * 0.9f;
        float swing = sw * MathHelper.func_76126_a((float)(p.age[i] * 2.1f * sp + p.c[i]));
        float swayX = p.vx[i] * swing;
        float swayZ = p.vz[i] * swing;
        double nx = p.x[i] + (double)((this.flow[0] * sp + swayX) * dt);
        double ny = p.y[i] + (double)((this.flow[1] * 0.3f - fall) * sp * dt);
        double nz = p.z[i] + (double)((this.flow[2] * sp + swayZ) * dt);
        int n = i;
        p.a[n] = p.a[n] + p.b[i] * dt * sp;
        double top = env.outdoorsOnly ? env.groundAt(nx, nz) : Double.NaN;
        boolean hit = !Double.isNaN(top) && ny <= top;
        boolean collide = this.collides.get();
        if (!hit && collide && !env.outdoorsOnly && env.solidAt(nx, ny, nz)) {
            top = Math.floor(ny) + 1.0;
            if (env.solidAt(nx, top + 0.05, nz)) {
                return false;
            }
            hit = true;
        }
        if (hit && collide) {
            if (!this.landAndMelt.get() || env.liquidAt(nx, top - 0.5, nz)) {
                return false;
            }
            p.x[i] = nx;
            p.y[i] = top + 0.03;
            p.z[i] = nz;
            p.e[i] = 0.001f;
            return true;
        }
        if (!Double.isNaN(p.ground[i]) && ny < p.ground[i] - 3.0) {
            return false;
        }
        p.x[i] = nx;
        p.y[i] = ny;
        p.z[i] = nz;
        if (!Double.isNaN(top)) {
            p.ground[i] = top;
        }
        return true;
    }

    @Override
    protected boolean wrap(AmbientEnv env, int i, float r) {
        return this.pool.e[i] > 0.0f || super.wrap(env, i, r);
    }

    @Override
    void draw(AmbientEnv env) {
        float a;
        float s;
        int i;
        float r = this.radius(env);
        int[] order = this.backToFront(env);
        float base = 0.13f * this.size.getFloat();
        float dof = this.depthOfField.getFloat() / 100.0f;
        float cell = 0.33333334f;
        RenderState.translucent(false);
        for (int k = 0; k < this.pool.count; ++k) {
            int cellIndex;
            i = order[k];
            s = base * this.pool.size[i];
            if (!this.place(env, i, s * 3.0f)) continue;
            a = this.fade(env, i, r);
            float melt = this.pool.e[i];
            if (melt > 0.0f) {
                a *= 1.0f - Easing.smoothstep(0.1f, 1.0f, melt);
                s *= 1.0f - 0.55f * melt;
            }
            if (a <= 0.004f || this.fogK >= 1.0f) continue;
            int c = this.fogColor(env, this.lit(env, this.color.getColor(this.hash(i, 3))));
            int n = cellIndex = this.pool.d[i] > 0.5f ? 1 : 0;
            if (dof > 0.0f && this.dist < 2.6f) {
                float k2 = (1.0f - this.dist / 2.6f) * dof;
                s *= 1.0f + 2.2f * k2;
                a *= 1.0f - 0.45f * k2;
                if (k2 > 0.35f) {
                    cellIndex = 2;
                }
            }
            float u0 = (float)cellIndex * cell;
            if (env.light > 0.5f && this.dist < 24.0f) {
                float ub = 2.0f * cell;
                Vfx.sprite(Textures.SNOW_ATLAS, this.rx, this.ry, this.rz, (double)s * 0.85, (double)s * 0.85, 0.0f, ub, 0.0f, ub + cell, 1.0f, ColorUtil.mulAlpha(-14011064, a * 0.16f));
            }
            Vfx.sprite(Textures.SNOW_ATLAS, this.rx, this.ry, this.rz, (double)s * 0.5, (double)s * 0.5, this.pool.a[i], u0, 0.0f, u0 + cell, 1.0f, ColorUtil.mulAlpha(c, a));
        }
        Vfx.flush();
        float glowK = this.glowK();
        if (glowK > 0.0f) {
            RenderState.additive();
            for (i = 0; i < this.pool.count; ++i) {
                s = base * this.pool.size[i];
                if (!this.place(env, i, s * 3.0f) || !((a = this.fogged(this.fade(env, i, r)) * (1.0f - this.pool.e[i])) > 0.004f)) continue;
                Vfx.sprite(Textures.GLOW, this.rx, this.ry, this.rz, s * 3.2f, 0.0f, ColorUtil.mulAlpha(this.color.getColor(this.hash(i, 3)), a * 0.22f * glowK));
            }
            Vfx.flush();
        }
    }

    static enum Flakes implements Displayable
    {
        SOFT("Soft", "Soft round flakes"),
        CRYSTAL("Crystal", "Crisp six-pointed crystals"),
        MIXED("Mixed", "Both");

        private final String displayName;
        private final String description;

        private Flakes(String displayName, String description) {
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


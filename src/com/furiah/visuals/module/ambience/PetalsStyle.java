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
import com.furiah.visuals.module.particles.LibraryImageSetting;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.MiniMesh;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.function.BooleanSupplier;
import net.minecraft.util.MathHelper;

final class PetalsStyle
extends AmbientStyleBase {
    private static final int[] CHERRY = new int[]{-18475, -13857, -24892, -10522, -548412};
    private static final int[] AUTUMN = new int[]{-2074837, -1013212, -1525719, -4179669, -4889315, -678078};
    private static final int[] GREEN = new int[]{-9650102, -11624643, -7613606, -12612561, -6039177};
    private static final float SETTLE_SECONDS = 2.2f;
    final ModeSetting<Kind> kind;
    final LibraryImageSetting image;
    final BooleanSetting tinted;
    final SliderSetting fallSpeed;
    final SliderSetting flutter;
    private final float[] flow = new float[3];
    private final double[] corner = new double[12];

    PetalsStyle(AmbienceModule module) {
        super(module, AmbientStyle.PETALS, PetalsStyle.spec());
        this.kind = this.setting(new ModeSetting<Kind>("petals.kind", "Type", "What falls.", Kind.class, Kind.CHERRY));
        this.image = this.setting(new LibraryImageSetting("petals.image", "Image", "The image that falls (from Particles > Custom Images)."));
        this.image.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return PetalsStyle.this.kind.get() == Kind.CUSTOM;
            }
        });
        this.tinted = this.setting(new BooleanSetting("petals.tinted", "Tinted", "Use the color above instead of their own colors.", false));
        this.fallSpeed = this.setting(new SliderSetting("petals.fall", "Fall Speed", "How fast they fall.", 0.2, 3.0, 1.0, 0.05).unit("\u00d7"));
        this.flutter = this.setting(new SliderSetting("petals.flutter", "Flutter", "How much they tumble and swing as they fall.", 0.0, 100.0, 60.0, 5.0).unit("%"));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.baseDensity = 0.005f;
        s.nearBias = 1.6f;
        s.opacity = 95.0f;
        s.glow = false;
        s.followWind = 70.0f;
        s.heightMin = 0.0f;
        s.heightMax = 16.0f;
        s.heightLimit = 50.0f;
        s.cap = 600;
        s.collides = true;
        s.light = true;
        s.densityHelp = "How many petals or leaves there are.";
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
        p.b[i] = this.rng.signed() * 1.5f;
        p.c[i] = this.rng.next() * 6.283f;
        p.vx[i] = MathHelper.func_76134_b((float)(p.c[i] * 2.3f));
        p.vz[i] = MathHelper.func_76126_a((float)(p.c[i] * 2.3f));
        Kind k = this.kind.get();
        p.d[i] = k == Kind.AUTUMN ? (float)(this.rng.next() < 0.55f ? 2 : 1) : (k == Kind.GREEN ? 1.0f : 0.0f);
        p.e[i] = 0.0f;
        p.size[i] = this.rng.range(0.7f, 1.3f);
        p.life[i] = this.rng.range(0.75f, 1.25f);
        return true;
    }

    @Override
    protected boolean step(AmbientEnv env, int i, float r, float dt) {
        boolean hit;
        AmbientPool p = this.pool;
        if (p.e[i] > 0.0f) {
            int n = i;
            p.e[n] = p.e[n] + dt;
            return p.e[i] < 2.2f;
        }
        float sp = this.speed.getFloat();
        float fl = this.flutter.getFloat() / 100.0f;
        this.windAt(env, i, this.followWind.getFloat() / 100.0f, this.flow);
        float phase = p.age[i] * 2.4f * sp + p.c[i];
        float swing = MathHelper.func_76126_a((float)phase);
        float fall = 0.95f * this.fallSpeed.getFloat() * p.life[i] * (1.0f - 0.45f * fl * swing * swing);
        float sx = p.vx[i] * swing * fl * 1.1f;
        float sz = p.vz[i] * swing * fl * 1.1f;
        double nx = p.x[i] + (double)((this.flow[0] + sx) * sp * dt);
        double ny = p.y[i] + (double)((this.flow[1] * 0.3f - fall) * sp * dt);
        double nz = p.z[i] + (double)((this.flow[2] + sz) * sp * dt);
        int n = i;
        p.a[n] = p.a[n] + p.b[i] * sp * dt;
        double top = env.outdoorsOnly ? env.groundAt(nx, nz) : Double.NaN;
        boolean bl = hit = !Double.isNaN(top) && ny <= top;
        if (!hit && !env.outdoorsOnly && env.solidAt(nx, ny, nz)) {
            hit = true;
            top = Math.floor(ny) + 1.0;
        }
        if (hit && this.collides.get()) {
            if (env.liquidAt(nx, top - 0.5, nz) || !env.outdoorsOnly && env.solidAt(nx, top + 0.05, nz)) {
                return false;
            }
            p.x[i] = nx;
            p.y[i] = top + 0.02;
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

    private int ownColor(int i) {
        switch (this.kind.get()) {
            case AUTUMN: {
                return AUTUMN[(int)(this.hash(i, 9) * (float)AUTUMN.length) % AUTUMN.length];
            }
            case GREEN: {
                return GREEN[(int)(this.hash(i, 9) * (float)GREEN.length) % GREEN.length];
            }
            case CUSTOM: {
                return -1;
            }
        }
        return CHERRY[(int)(this.hash(i, 9) * (float)CHERRY.length) % CHERRY.length];
    }

    @Override
    void draw(AmbientEnv env) {
        float r = this.radius(env);
        int custom = this.kind.get() == Kind.CUSTOM ? this.image.texture() : -1;
        boolean useCustom = custom > 0;
        float cell = 0.33333334f;
        float s0 = 0.3f * this.size.getFloat();
        int[] order = this.backToFront(env);
        RenderState.translucent(false);
        for (int k = 0; k < this.pool.count; ++k) {
            float u1;
            float u0;
            int tex;
            int i = order[k];
            float s = s0 * this.pool.size[i];
            if (!this.place(env, i, s)) continue;
            float a = this.fade(env, i, r);
            if (this.pool.e[i] > 0.0f) {
                a *= 1.0f - Easing.smoothstep(0.88000005f, 2.2f, this.pool.e[i]);
            }
            if (a <= 0.004f || this.fogK >= 1.0f) continue;
            int c = this.tinted.get() ? this.color.getColor(this.hash(i, 9)) : this.ownColor(i);
            c = this.fogColor(env, this.lit(env, c));
            if (useCustom) {
                tex = custom;
                u0 = 0.0f;
                u1 = 1.0f;
            } else {
                tex = Textures.FOLIAGE_ATLAS;
                u0 = (float)((int)this.pool.d[i]) * cell;
                u1 = u0 + cell;
            }
            this.flutterQuad(env, i, tex, u0, u1, s, c, a);
        }
        Vfx.flush();
    }

    private void flutterQuad(AmbientEnv env, int i, int tex, float u0, float u1, float s, int c, float a) {
        AmbientPool p = this.pool;
        double half = (double)s * 0.5;
        double yaw = p.a[i] + p.b[i] * this.speed.getFloat() * 0.05f * (env.partialTicks - 1.0f);
        double landed = p.e[i] > 0.0f ? 1.0 : 0.0;
        double t = (double)p.age[i] + (double)env.partialTicks * 0.05;
        float fl = this.flutter.getFloat() / 100.0f;
        double rock = landed > 0.0 ? 0.0 : 0.6 * (double)fl * Math.sin(t * 2.4 * (double)this.speed.getFloat() + (double)p.c[i]) + 0.5 + (fl > 0.0f ? 0.6 * Math.sin(t * 0.9 + (double)p.c[i] * 3.0) : 0.0);
        double ax = this.hash(i, 1) * 2.0f - 1.0f;
        double az = this.hash(i, 2) * 2.0f - 1.0f;
        MiniMesh.rotation(ax, 0.15, az, rock);
        double cy = Math.cos(yaw);
        double sy = Math.sin(yaw);
        double ux = cy * half;
        double uz = sy * half;
        double vx = -sy * half;
        double vz = cy * half;
        this.corner(ux, uz, vx, vz, -1, -1, 0);
        this.corner(ux, uz, vx, vz, 1, -1, 3);
        this.corner(ux, uz, vx, vz, 1, 1, 6);
        this.corner(ux, uz, vx, vz, -1, 1, 9);
        float light = (float)(0.72 + 0.28 * Math.abs(MiniMesh.ry(0.0, 1.0, 0.0)));
        int shaded = ColorUtil.mulAlpha(ColorUtil.shade(c, light), a);
        double lift = landed > 0.0 ? 0.012 : 0.0;
        Vfx.quadUV(tex, this.rx + this.corner[0], this.ry + this.corner[1] + lift, this.rz + this.corner[2], u0, 1.0, shaded, this.rx + this.corner[3], this.ry + this.corner[4] + lift, this.rz + this.corner[5], u1, 1.0, shaded, this.rx + this.corner[6], this.ry + this.corner[7] + lift, this.rz + this.corner[8], u1, 0.0, shaded, this.rx + this.corner[9], this.ry + this.corner[10] + lift, this.rz + this.corner[11], u0, 0.0, shaded);
    }

    private void corner(double ux, double uz, double vx, double vz, int a, int b, int o) {
        double lx = ux * (double)a + vx * (double)b;
        double lz = uz * (double)a + vz * (double)b;
        this.corner[o] = MiniMesh.rx(lx, 0.0, lz);
        this.corner[o + 1] = MiniMesh.ry(lx, 0.0, lz);
        this.corner[o + 2] = MiniMesh.rz(lx, 0.0, lz);
    }

    static enum Kind implements Displayable
    {
        CHERRY("Cherry Petals", "Pink petals"),
        AUTUMN("Autumn Leaves", "Red, orange and golden leaves"),
        GREEN("Green Leaves", "Fresh green leaves"),
        CUSTOM("Custom Image", "An image from Particles > Custom Images");

        private final String displayName;
        private final String description;

        private Kind(String displayName, String description) {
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


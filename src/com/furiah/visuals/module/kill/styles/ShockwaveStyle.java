/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.client.renderer.texture.TextureMap
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.fx.WarpShell;
import com.furiah.visuals.fx.physics.BlockCollider;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Distortion;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public final class ShockwaveStyle
extends KillStyleBase {
    private static final int MAX_DEBRIS = 72;
    private static final float WAVE_SECONDS = 0.75f;
    private final SliderSetting radius;
    private final SliderSetting strength;
    private final SliderSetting debris;
    private final BooleanSetting distortion;
    private final double[] m = new double[9];
    private static final int[][] FACES = new int[][]{{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
    private final double[] px = new double[8];
    private final double[] py = new double[8];
    private final double[] pz = new double[8];

    public ShockwaveStyle(KillEffectsModule module) {
        super(module, KillStyle.SHOCKWAVE, new ColorSetting("shockwave.color", "Color", "Color of the flash and the ring.", -18340));
        this.radius = this.setting(new SliderSetting("shockwave.radius", "Radius", "How far the ring races out.", 3.0, 10.0, 6.0, 0.5).unit(" blocks"));
        this.strength = this.setting(new SliderSetting("shockwave.strength", "Strength", "How hard the body is thrown and the debris lifted.", 0.3, 2.0, 1.0, 0.05).unit("x"));
        this.debris = this.setting(new SliderSetting("shockwave.debris", "Debris", "How much ground is lifted.", 0.0, 2.0, 1.0, 0.05).unit("x"));
        this.distortion = this.setting(new BooleanSetting("shockwave.distortion", "Distortion", "The swelling shell bends the scene behind it.", true));
    }

    @Override
    public float seconds(KillFx fx) {
        return 1.9f;
    }

    @Override
    public boolean leavesBody() {
        return true;
    }

    private double reach(KillFx fx) {
        return Math.min(fx.preview ? 2.4 : 1.0E9, (double)(this.radius.getFloat() * fx.size) * (fx.crit ? 1.3 : 1.0));
    }

    @Override
    public void start(KillFx fx) {
        State s = new State();
        fx.data = s;
        Minecraft mc = Minecraft.func_71410_x();
        WorldClient world = fx.preview ? null : mc.field_71441_e;
        double r = this.reach(fx);
        s.ground = world == null ? Terrain.HeightField.flat(fx.ctx.groundY) : Terrain.HeightField.sample((World)world, fx.ctx.feetX, fx.ctx.groundY, fx.ctx.feetZ, r + 1.0, 1);
        s.texture = Textures.STONE;
        s.u0 = 0.0f;
        s.v0 = 0.0f;
        s.du = 1.0f;
        s.dv = 1.0f;
        if (world != null) {
            try {
                TextureAtlasSprite sprite;
                BlockPos below = new BlockPos(fx.ctx.feetX, fx.ctx.groundY - 0.5, fx.ctx.feetZ);
                IBlockState state = world.func_180495_p(below);
                if (state.func_177230_c().func_149688_o().func_76220_a() && (sprite = mc.func_175602_ab().func_175023_a().func_178122_a(state)) != null) {
                    s.texture = BodyProxy.texture(TextureMap.field_110575_b);
                    s.u0 = sprite.func_94209_e();
                    s.v0 = sprite.func_94206_g();
                    s.du = sprite.func_94212_f() - sprite.func_94209_e();
                    s.dv = sprite.func_94210_h() - sprite.func_94206_g();
                }
            }
            catch (RuntimeException below) {
                // empty catch block
            }
        }
        Rng rng = fx.rng;
        s.count = Math.min(72, fx.count(30.0f * this.debris.getFloat() * (float)(r / 6.0), true));
        if (this.debris.getFloat() <= 0.0f) {
            s.count = 0;
        }
        for (int i = 0; i < s.count; ++i) {
            float axl;
            s.ringAngle[i] = rng.next() * 6.2832f;
            float dist = (float)(r * (0.18 + 0.8 * Math.sqrt(rng.next())));
            s.born[i] = 0.75f * (float)Math.pow((double)dist / r, 1.5);
            s.x[i] = fx.ctx.feetX + Math.cos(s.ringAngle[i]) * (double)dist;
            s.z[i] = fx.ctx.feetZ + Math.sin(s.ringAngle[i]) * (double)dist;
            double g = s.ground.at(s.x[i], s.z[i]);
            s.y[i] = Double.isNaN(g) ? fx.ctx.groundY : g;
            float lift = this.strength.getFloat() * (1.0f - 0.5f * dist / (float)r);
            s.vx[i] = (float)Math.cos(s.ringAngle[i]) * (1.5f + rng.next() * 2.0f) * lift;
            s.vz[i] = (float)Math.sin(s.ringAngle[i]) * (1.5f + rng.next() * 2.0f) * lift;
            s.vy[i] = (3.5f + rng.next() * 3.5f) * lift;
            do {
                s.ax[i] = rng.signed();
                s.ay[i] = rng.signed();
                s.az[i] = rng.signed();
            } while ((axl = (float)Math.sqrt(s.ax[i] * s.ax[i] + s.ay[i] * s.ay[i] + s.az[i] * s.az[i])) < 0.1f);
            int n = i;
            s.ax[n] = s.ax[n] / axl;
            int n2 = i;
            s.ay[n2] = s.ay[n2] / axl;
            int n3 = i;
            s.az[n3] = s.az[n3] / axl;
            s.spin[i] = rng.signed() * 10.0f;
            s.angle[i] = rng.next() * 6.2832f;
            s.size[i] = (0.07f + rng.next() * 0.09f) * fx.size;
            s.u[i] = rng.next() * 0.75f;
            s.v[i] = rng.next() * 0.75f;
            s.landed[i] = -1.0f;
        }
        fx.ragdoll().fling(fx.ctx.impactX, fx.ctx.impactY, fx.ctx.impactZ, fx.ctx.body.vx * 0.5, 0.0, fx.ctx.body.vz * 0.5, fx.ctx.dirX, Math.max(-0.3, fx.ctx.dirY) + 0.25, fx.ctx.dirZ, 7.5 * (double)this.strength.getFloat() * (fx.crit ? 1.4 : 1.0) * (fx.preview ? 0.35 : 1.0), 4.5 * (double)this.strength.getFloat());
        if (!fx.lod) {
            fx.burst(fx.ctx.midX(), fx.ctx.midY(), fx.ctx.midZ(), fx.ctx.dirX, fx.ctx.dirY, fx.ctx.dirZ, fx.count(14.0f, true), 6.0f, 0.9f);
        }
    }

    @Override
    public void update(KillFx fx, float dt) {
        State s = (State)fx.data;
        BlockCollider solid = fx.collider();
        for (int i = 0; i < s.count; ++i) {
            double g;
            double floor;
            if (fx.t < s.born[i] || s.landed[i] >= 0.0f) continue;
            int n = i;
            s.vy[n] = s.vy[n] - 20.0f * dt;
            double nx = s.x[i] + (double)(s.vx[i] * dt);
            double ny = s.y[i] + (double)(s.vy[i] * dt);
            double nz = s.z[i] + (double)(s.vz[i] * dt);
            if (!fx.preview && solid.solid(nx, s.y[i] + (double)s.size[i], nz)) {
                int n2 = i;
                s.vx[n2] = s.vx[n2] * -0.35f;
                int n3 = i;
                s.vz[n3] = s.vz[n3] * -0.35f;
                nx = s.x[i];
                nz = s.z[i];
            }
            if (ny < (floor = (Double.isNaN(g = s.ground.at(nx, nz)) ? fx.ctx.groundY : g) + (double)s.size[i]) && s.vy[i] < 0.0f) {
                ny = floor;
                if (s.vy[i] < -2.5f) {
                    int n4 = i;
                    s.vy[n4] = s.vy[n4] * -0.3f;
                    int n5 = i;
                    s.vx[n5] = s.vx[n5] * 0.5f;
                    int n6 = i;
                    s.vz[n6] = s.vz[n6] * 0.5f;
                    int n7 = i;
                    s.spin[n7] = s.spin[n7] * 0.5f;
                } else {
                    s.landed[i] = fx.t;
                    s.vz[i] = 0.0f;
                    s.vy[i] = 0.0f;
                    s.vx[i] = 0.0f;
                }
            }
            s.x[i] = nx;
            s.y[i] = ny;
            s.z[i] = nz;
            int n8 = i;
            s.angle[n8] = s.angle[n8] + s.spin[i] * dt;
        }
        int steps = Math.min(24, (int)(Easing.clamp01(fx.t / 0.75f) * 24.0f));
        if (!fx.lod) {
            double r = this.reach(fx);
            while (s.dustDone < steps) {
                int k;
                ++s.dustDone;
                double dr = r * Math.pow((double)(k + 1) / 24.0, 0.66);
                for (int j = 0; j < 3; ++j) {
                    double a = (double)fx.rng.next() * 6.2832;
                    double x = fx.ctx.feetX + Math.cos(a) * dr;
                    double z = fx.ctx.feetZ + Math.sin(a) * dr;
                    double g = s.ground.at(x, z);
                    fx.particles.spawn(8, x, (Double.isNaN(g) ? fx.ctx.groundY : g) + 0.1, z, (float)Math.cos(a) * 1.2f, 0.3f + fx.rng.next() * 0.4f, (float)Math.sin(a) * 1.2f, 1.2f + fx.rng.next() * 0.6f, (0.35f + fx.rng.next() * 0.3f) * fx.size).end(0.9f * fx.size).drag(1.4f).color(-6648712).alpha(0.5f * fx.opacity);
                }
            }
        }
    }

    @Override
    public void render(KillFx fx, FxFrame f) {
        float waveT;
        float shellT;
        State s = (State)fx.data;
        float t = fx.t;
        float a = fx.alpha();
        double r = this.reach(fx);
        double cx = f.rx(fx.ctx.midX());
        double cy = f.ry(fx.ctx.midY());
        double cz = f.rz(fx.ctx.midZ());
        float flash = 1.0f - Easing.smoothstep(0.0f, 0.25f, t);
        fx.look.glow = this.color.getColor(0.5f);
        fx.look.glowAmount = 0.8f * flash;
        fx.drawBody(f);
        RenderState.additive();
        if (flash > 0.01f) {
            float g = Math.max(0.35f, fx.glow);
            Vfx.sprite(Textures.GLOW, cx, cy, cz, 5.5 * (double)fx.size * (fx.crit ? 1.3 : 1.0), 0.0f, ShockwaveStyle.alpha(this.color.getColor(0.5f), 0.6f * a * flash * g));
            Vfx.sprite(Textures.FLARE, cx, cy, cz, 3.2 * (double)fx.size, t * 2.0f, ShockwaveStyle.core(this.color.getColor(0.5f), 0.9f * a * flash));
        }
        if ((shellT = Easing.clamp01(t / 0.6f)) < 1.0f && !fx.lod) {
            double sr = 0.4 + r * 0.55 * (double)Easing.outCubic(shellT);
            float sa = a * (1.0f - shellT);
            if (this.distortion.get()) {
                WarpShell.draw(f, fx.ctx.midX(), fx.ctx.midY(), fx.ctx.midZ(), sr, 0.0, 1.0, 0.0, 1.0, 1.0, 0.0, 1.0, 0.0, 0.0, 1.0, false, 1.4f, this.color.getColor(0.5f), 0.6f, sa, Distortion.refracts() && !f.preview);
                RenderState.additive();
            } else {
                Vfx.sprite(Textures.BUBBLE, cx, cy, cz, sr * 2.0, 0.0f, ShockwaveStyle.alpha(this.color.getColor(0.5f), 0.5f * sa));
            }
        }
        if ((waveT = Easing.clamp01(t / 0.75f)) < 1.0f || t < 1.15f) {
            double wr = r * Math.pow(waveT, 0.66);
            float wa = a * (1.0f - Easing.smoothstep(0.55f, 1.0f, Easing.clamp01(t / 1.15f)));
            if (wa > 0.01f && wr > 0.05) {
                Neon.ring(f, s.ground, fx.ctx.feetX, fx.ctx.feetZ, wr, 0.12 * (double)fx.size, 72, this.color, 0, wa, t * 0.2f);
                RenderState.decal(true);
                double band = 0.9 * (double)fx.size;
                Vfx.flatBand(Textures.WAVE, f.rx(fx.ctx.feetX), f.ry(fx.ctx.groundY) + 0.03, f.rz(fx.ctx.feetZ), Math.max(0.0, wr - band), wr, 0.0, Math.PI * 2, 72, ShockwaveStyle.alpha(this.color.getColor(0.3f), 0.55f * wa));
                RenderState.decal(false);
            }
        }
        this.drawDebris(fx, f, s, a);
    }

    private void drawDebris(KillFx fx, FxFrame f, State s, float a) {
        if (s.count == 0) {
            return;
        }
        RenderState.translucent(true);
        for (int i = 0; i < s.count; ++i) {
            if (fx.t < s.born[i]) continue;
            float fade = s.landed[i] < 0.0f ? 1.0f : 1.0f - Easing.smoothstep(0.35f, 0.9f, fx.t - s.landed[i]);
            float grow = Easing.outCubic(Easing.clamp01((fx.t - s.born[i]) / 0.08f));
            float alpha = a * fade * (1.0f - Easing.smoothstep(fx.styleSeconds - 0.3f, fx.styleSeconds, fx.t));
            if (alpha <= 0.01f) continue;
            ShockwaveStyle.axisAngle(s.ax[i], s.ay[i], s.az[i], s.angle[i], this.m);
            double h = s.size[i] * grow;
            float u0 = s.u0 + s.u[i] * s.du;
            float v0 = s.v0 + s.v[i] * s.dv;
            float u1 = u0 + s.du * 0.25f;
            float v1 = v0 + s.dv * 0.25f;
            this.cube(f, s.texture, s.x[i], s.y[i], s.z[i], h, u0, v0, u1, v1, alpha);
        }
        Vfx.flush();
        RenderState.additive();
    }

    private static void axisAngle(double x, double y, double z, double angle, double[] out) {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        double t = 1.0 - c;
        out[0] = t * x * x + c;
        out[1] = t * x * y - s * z;
        out[2] = t * x * z + s * y;
        out[3] = t * x * y + s * z;
        out[4] = t * y * y + c;
        out[5] = t * y * z - s * x;
        out[6] = t * x * z - s * y;
        out[7] = t * y * z + s * x;
        out[8] = t * z * z + c;
    }

    private void cube(FxFrame f, int texture, double x, double y, double z, double h, float u0, float v0, float u1, float v1, float alpha) {
        for (int c = 0; c < 8; ++c) {
            double lx = (c & 1) != 0 ? h : -h;
            double ly = (c & 2) != 0 ? h : -h;
            double lz = (c & 4) != 0 ? h : -h;
            this.px[c] = f.rx(x) + this.m[0] * lx + this.m[1] * ly + this.m[2] * lz;
            this.py[c] = f.ry(y) + this.m[3] * lx + this.m[4] * ly + this.m[5] * lz;
            this.pz[c] = f.rz(z) + this.m[6] * lx + this.m[7] * ly + this.m[8] * lz;
        }
        for (int[] face : FACES) {
            double cz;
            double cy;
            double cx;
            double mz;
            double my;
            double ay = this.py[face[1]] - this.py[face[0]];
            double bz = this.pz[face[3]] - this.pz[face[0]];
            double az = this.pz[face[1]] - this.pz[face[0]];
            double by = this.py[face[3]] - this.py[face[0]];
            double nx = ay * bz - az * by;
            double bx = this.px[face[3]] - this.px[face[0]];
            double ax = this.px[face[1]] - this.px[face[0]];
            double ny = az * bx - ax * bz;
            double nz = ax * by - ay * bx;
            double nl = Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (nl < 1.0E-12) continue;
            double mx = (this.px[face[0]] + this.px[face[2]]) * 0.5 - f.rx(x);
            if (nx * mx + ny * (my = (this.py[face[0]] + this.py[face[2]]) * 0.5 - f.ry(y)) + nz * (mz = (this.pz[face[0]] + this.pz[face[2]]) * 0.5 - f.rz(z)) < 0.0) {
                nx = -nx;
                ny = -ny;
                nz = -nz;
            }
            if (nx * (cx = this.px[face[0]] - Vfx.camera().posX) + ny * (cy = this.py[face[0]] - Vfx.camera().posY) + nz * (cz = this.pz[face[0]] - Vfx.camera().posZ) > 0.0) continue;
            float shade = (float)(0.62 + 0.38 * Math.max(0.0, ny / nl) + 0.12 * Math.abs(nx / nl));
            int g = Math.min(255, Math.round(255.0f * shade));
            int c = Math.max(0, Math.min(255, Math.round(alpha * 255.0f))) << 24 | g << 16 | g << 8 | g;
            Vfx.quadUV(texture, this.px[face[0]], this.py[face[0]], this.pz[face[0]], u0, v0, c, this.px[face[1]], this.py[face[1]], this.pz[face[1]], u1, v0, c, this.px[face[2]], this.py[face[2]], this.pz[face[2]], u1, v1, c, this.px[face[3]], this.py[face[3]], this.pz[face[3]], u0, v1, c);
        }
    }

    private static final class State {
        final double[] x = new double[72];
        final double[] y = new double[72];
        final double[] z = new double[72];
        final float[] vx = new float[72];
        final float[] vy = new float[72];
        final float[] vz = new float[72];
        final float[] ax = new float[72];
        final float[] ay = new float[72];
        final float[] az = new float[72];
        final float[] angle = new float[72];
        final float[] spin = new float[72];
        final float[] size = new float[72];
        final float[] born = new float[72];
        final float[] landed = new float[72];
        final float[] u = new float[72];
        final float[] v = new float[72];
        final float[] ringAngle = new float[72];
        int count;
        int spawned;
        Terrain.HeightField ground;
        int texture;
        float u0;
        float v0;
        float du;
        float dv;
        int dustDone;

        private State() {
        }
    }
}


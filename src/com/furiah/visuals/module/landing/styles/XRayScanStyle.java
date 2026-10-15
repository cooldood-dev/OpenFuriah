/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Silhouette;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.World;

public final class XRayScanStyle
extends LandingStyleBase {
    public final ColorSetting gridColor;
    public final SliderSetting radius;
    public final BooleanSetting ghost;
    public final BooleanSetting grid;
    private final Silhouette.Look look = new Silhouette.Look();
    private final double[] point = new double[3];

    public XRayScanStyle(LandingImpactModule module) {
        super(module, LandingStyle.XRAY_SCAN, 1.5f, 5.0f, new ColorSetting("xray.color", "Ghost Color", "The afterimage (gradient: feet to head).", -12525313));
        this.gridColor = this.setting(new ColorSetting("xray.gridColor", "Grid Color", "The scan grid (gradient: centre to edge).", -48952).secondary());
        this.radius = this.setting(new SliderSetting("xray.radius", "Scan Radius", "How far the scan wave travels.", 3.0, 6.0, 4.5, 0.1).unit(" blocks"));
        this.ghost = this.setting(new BooleanSetting("xray.ghost", "Afterimage", "The neon copy of the player.", true));
        this.grid = this.setting(new BooleanSetting("xray.grid", "Scan Grid", "The grid wave over the block tops.", true));
    }

    @Override
    public void start(LandingFx fx) {
        if (this.grid.get()) {
            fx.data = this.scan(fx);
        }
    }

    private Scan scan(LandingFx fx) {
        WorldClient world = fx.preview ? null : Minecraft.func_71410_x().field_71441_e;
        double r = this.radius.get() * (double)Math.min(1.4f, Math.max(0.8f, fx.size));
        int cx = (int)Math.floor(fx.x());
        int cz = (int)Math.floor(fx.z());
        int span = (int)Math.ceil(r) + 1;
        HashMap<Long, Float> tops = new HashMap<Long, Float>();
        for (int dx = -span; dx <= span; ++dx) {
            for (int dz = -span; dz <= span; ++dz) {
                double h;
                double ddz;
                double mx = (double)(cx + dx) + 0.5;
                double mz = (double)(cz + dz) + 0.5;
                double ddx = mx - fx.x();
                if (ddx * ddx + (ddz = mz - fx.z()) * ddz > (r + 0.7) * (r + 0.7)) continue;
                double d = h = world == null ? fx.y() : Terrain.surfaceAt((World)world, mx, mz, fx.y(), 2.0, 2.5);
                if (Double.isNaN(h)) continue;
                tops.put(XRayScanStyle.key(cx + dx, cz + dz), Float.valueOf((float)h));
            }
        }
        Scan s = new Scan();
        int cap = tops.size() * 4 + 4;
        s.x1 = new float[cap];
        s.z1 = new float[cap];
        s.x2 = new float[cap];
        s.z2 = new float[cap];
        s.y = new float[cap];
        s.fx = new float[tops.size()];
        s.fz = new float[tops.size()];
        s.fy = new float[tops.size()];
        for (Map.Entry e : tops.entrySet()) {
            Float south;
            int bx = (int)((Long)e.getKey() >> 32);
            int bz = ((Long)e.getKey()).intValue();
            float h = ((Float)e.getValue()).floatValue();
            s.fx[s.faces] = bx;
            s.fz[s.faces] = bz;
            s.fy[s.faces] = h;
            ++s.faces;
            XRayScanStyle.edge(s, bx, bz, bx, bz + 1, h);
            XRayScanStyle.edge(s, bx, bz, bx + 1, bz, h);
            Float east = (Float)tops.get(XRayScanStyle.key(bx + 1, bz));
            if (east == null || (double)Math.abs(east.floatValue() - h) > 0.001) {
                XRayScanStyle.edge(s, bx + 1, bz, bx + 1, bz + 1, h);
            }
            if ((south = (Float)tops.get(XRayScanStyle.key(bx, bz + 1))) != null && !((double)Math.abs(south.floatValue() - h) > 0.001)) continue;
            XRayScanStyle.edge(s, bx, bz + 1, bx + 1, bz + 1, h);
        }
        return s;
    }

    private static long key(int x, int z) {
        return (long)x << 32 | (long)z & 0xFFFFFFFFL;
    }

    private static void edge(Scan s, float x1, float z1, float x2, float z2, float y) {
        int i = s.edges++;
        s.x1[i] = x1;
        s.z1[i] = z1;
        s.x2[i] = x2;
        s.z2[i] = z2;
        s.y[i] = y;
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        float p = fx.progress();
        if (this.grid.get() && fx.data instanceof Scan) {
            this.drawGrid(fx, f, (Scan)fx.data, p);
        }
        if (this.ghost.get()) {
            this.drawGhost(fx, f, p);
        }
    }

    private void drawGrid(LandingFx fx, FxFrame f, Scan s, float p) {
        double r = this.radius.get() * (double)Math.min(1.4f, Math.max(0.8f, fx.size));
        double front = r * (double)Easing.outCubic(Easing.clamp01(p / 0.72f));
        float a = fx.alpha() * (1.0f - Easing.smoothstep(0.72f, 1.0f, p));
        if (a <= 0.003f) {
            return;
        }
        RenderState.decal(true);
        RenderState.translucent(false);
        for (int i = 0; i < s.faces; ++i) {
            double mx = (double)s.fx[i] + 0.5;
            double mz = (double)s.fz[i] + 0.5;
            float k = XRayScanStyle.glow(Math.sqrt((mx - fx.x()) * (mx - fx.x()) + (mz - fx.z()) * (mz - fx.z())), front, r);
            if (!(k > 0.02f)) continue;
            int c = this.gridColor.getColor((float)(Math.hypot(mx - fx.x(), mz - fx.z()) / r));
            Vfx.flatQuad(Textures.WHITE, f.rx(mx), f.ry((double)s.fy[i] + 0.012), f.rz(mz), 0.5, 0.0, 0.0, 0.5, 0.0f, 0.0f, 1.0f, 1.0f, XRayScanStyle.alpha(c, 0.14f * k * a));
        }
        for (int pass = 0; pass < 3; ++pass) {
            float pa;
            double w;
            int tex;
            int n = tex = pass == 2 ? Textures.LINE_CORE : Textures.LINE_GLOW;
            double d = pass == 0 ? 0.24 : (w = pass == 1 ? 0.1 : 0.03);
            float f2 = pass == 0 ? 0.3f : (pa = pass == 1 ? 0.85f : 0.95f);
            if (pass == 0) {
                RenderState.additive();
            } else {
                RenderState.translucent(false);
            }
            for (int i = 0; i < s.edges; ++i) {
                float k2;
                double d1 = Math.hypot((double)s.x1[i] - fx.x(), (double)s.z1[i] - fx.z());
                double d2 = Math.hypot((double)s.x2[i] - fx.x(), (double)s.z2[i] - fx.z());
                float k1 = XRayScanStyle.glow(d1, front, r);
                if (k1 + (k2 = XRayScanStyle.glow(d2, front, r)) <= 0.01f) continue;
                int c1 = this.gridColor.getColor((float)(d1 / r));
                int c2 = this.gridColor.getColor((float)(d2 / r));
                if (pass == 2) {
                    c1 = Neon.tint(c1);
                    c2 = Neon.tint(c2);
                }
                Vfx.flatLine(tex, f.rx(s.x1[i]), f.rz(s.z1[i]), f.rx(s.x2[i]), f.rz(s.z2[i]), f.ry((double)s.y[i] + 0.014), w, XRayScanStyle.alpha(c1, pa * k1 * a), XRayScanStyle.alpha(c2, pa * k2 * a));
            }
        }
        RenderState.additive();
        RenderState.decal(false);
    }

    private static float glow(double d, double front, double r) {
        double off = (d - front) / 0.5;
        float wave = (float)Math.exp(-off * off);
        float trail = d < front ? 0.3f * (float)Math.exp(-(front - d) * 1.1) : 0.0f;
        float edge = 1.0f - Easing.smoothstep((float)(r * 0.7), (float)r, (float)d);
        return Math.max(wave, trail) * edge;
    }

    private void drawGhost(LandingFx fx, FxFrame f, float p) {
        if (!fx.land.pose.valid) {
            return;
        }
        float a = fx.alpha() * Easing.smoothstep(0.0f, 0.03f, p) * (1.0f - Easing.smoothstep(0.9f, 1.0f, p));
        if (a <= 0.003f) {
            return;
        }
        this.look.reset();
        this.look.color = this.color;
        this.look.alpha = a;
        this.look.fill = 0.55f;
        this.look.rim = 1.0f;
        this.look.inflate = 0.35f;
        this.look.rimWidth = 0.9f;
        float dissolve = Easing.smoothstep(0.5f, 0.95f, p);
        float f2 = this.look.dissolve = dissolve > 0.0f ? dissolve * 1.15f - 0.05f : -1.0f;
        if (fx.land.self && f.firstPerson) {
            this.look.nearInner = 0.7f;
            this.look.nearOuter = 1.7f;
        }
        Silhouette.draw(fx.land.pose, f.viewX, f.viewY, f.viewZ, this.look);
        if (!fx.lod && this.look.dissolve > 0.0f && f.dt > 0.0f) {
            int spawn = Math.min(6, Math.round(f.dt * 110.0f * fx.density));
            for (int i = 0; i < spawn; ++i) {
                float r3;
                float r2;
                float r1 = (float)Math.random();
                float h = Silhouette.randomPointHeight(r1, r2 = (float)Math.random(), r3 = (float)Math.random());
                if (Math.abs(h - this.look.dissolve) > 0.16f) continue;
                Silhouette.randomPoint(r1, r2, r3, this.point);
                fx.particles.spawn(3, this.point[0], this.point[1], this.point[2], (float)(Math.random() - 0.5) * 0.25f, 0.6f + (float)Math.random() * 0.6f, (float)(Math.random() - 0.5) * 0.25f, fx.seconds(0.45f + (float)Math.random() * 0.3f), 0.05f).end(0.01f).drag(1.2f).color(this.color, h).alpha(fx.opacity).flags(2).sway(0.0f, (float)Math.random());
            }
        }
    }

    private static final class Scan {
        int edges;
        float[] x1;
        float[] z1;
        float[] x2;
        float[] z2;
        float[] y;
        int faces;
        float[] fx;
        float[] fz;
        float[] fy;

        private Scan() {
        }
    }
}


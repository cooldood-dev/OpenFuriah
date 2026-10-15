/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.trail.PathRecorder;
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
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;

public final class StardustStyle
extends TrailStyleBase {
    public final ColorSetting stars;
    public final SliderSetting nebula;
    public final SliderSetting starCount;
    public final SliderSetting twinkle;
    public final SliderSetting drift;
    private final Rng rng = new Rng();
    private static final float[] BASE_W = new float[1024];

    public StardustStyle(TrailsModule module) {
        super(module, TrailStyle.STARDUST, StardustStyle.spec().color("Nebula", -6657025).size(0.1, 1.5, 0.55, 0.01).taper(55.0).anchor(TrailAnchor.WAIST, false).animated());
        this.stars = this.secondColor("stars", "Stars", "The stars' color (white at first).", -1, true);
        this.nebula = this.setting(new SliderSetting("stardust.nebula", "Nebula Strength", "How thick the drifting clouds are.", 0.0, 100.0, 70.0, 1.0).unit("%"));
        this.starCount = this.setting(new SliderSetting("stardust.starCount", "Star Count", "How many stars twinkle in the band.", 0.0, 200.0, 100.0, 5.0).unit("%"));
        this.twinkle = this.setting(new SliderSetting("stardust.twinkle", "Twinkle Speed", "How fast the stars twinkle.", 25.0, 300.0, 100.0, 5.0).unit("%"));
        this.drift = this.setting(new SliderSetting("stardust.drift", "Drift", "How fast the clouds drift along the band.", 0.0, 100.0, 40.0, 1.0).unit("%"));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.nebula);
        out.add(this.starCount);
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        TrailShape s = p.shape;
        float neb = this.nebula.getFloat() / 100.0f;
        float glowAmount = this.glow.getFloat() / 100.0f;
        double flow = f.now * (0.15 + 0.85 * (double)this.drift.getFloat() / 100.0) * (double)this.animSpeed.getFloat() / 100.0;
        for (int k = 0; k < s.runs; ++k) {
            int j;
            int n = this.fill(p, f, k, this.size.getFloat(), -1.0f, 0.0f);
            if (n < 2) continue;
            int from = s.runStart[k];
            for (j = 0; j < n; ++j) {
                StardustStyle.BASE_W[j] = Vfx.W[j];
            }
            TrailStrip.sides(0, n, 0, f.cam.posX, f.cam.posY, f.cam.posZ, 0.0f, null, 0);
            for (int strand = 0; strand < 3; ++strand) {
                double off = (double)(strand - 1) * 0.33;
                for (int j2 = 0; j2 < n; ++j2) {
                    float along = s.along[from + j2];
                    float cloud = StardustStyle.noise((float)((double)along * 1.4 - flow + (double)strand * 7.31), (float)strand * 3.7f);
                    float dense = 1.0f - neb + neb * cloud;
                    int c = this.colorAt(Math.min(1.0f, along / Math.max(0.001f, s.length)), 0.0f, s.speed[from + j2], f.colorTime, (float)(strand - 1) * 0.12f + (cloud - 0.5f) * 0.25f);
                    Vfx.C[j2] = ColorUtil.mulAlpha(c, POINT_ALPHA[j2] * dense);
                    Vfx.W[j2] = BASE_W[j2] * 0.55f;
                }
                RenderState.translucent(false);
                TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.2f, off / 0.55, 0.32f);
                RenderState.additive();
                TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.6f + 1.4f * glowAmount, off / 0.55, 0.38f * (0.5f + glowAmount));
            }
            for (j = 0; j < n; ++j) {
                Vfx.W[j] = BASE_W[j];
            }
        }
        this.starsOf(p, f);
        this.drifting(p, f);
    }

    private static float noise(float x, float seed) {
        return 0.65f * StardustStyle.value(x, seed) + 0.35f * StardustStyle.value(x * 2.3f + 13.1f, seed + 5.7f);
    }

    private static float value(float x, float seed) {
        int i = (int)Math.floor(x);
        float t = x - (float)i;
        float a = Rng.hash(i, (int)(seed * 1000.0f));
        float b = Rng.hash(i + 1, (int)(seed * 1000.0f));
        float u = t * t * (3.0f - 2.0f * t);
        return a + (b - a) * u;
    }

    private void starsOf(PlayerTrail p, TrailFrame f) {
        PathRecorder r = p.path;
        if (r == null || p.ghost) {
            return;
        }
        float perPoint = 0.55f * this.starCount.getFloat() / 100.0f;
        if (perPoint <= 0.0f) {
            return;
        }
        float maxAge = Math.max(0.05f, p.maxAge);
        double tw = this.twinkle.getFloat() / 100.0f * this.animSpeed.getFloat() / 100.0f;
        float half = this.size.getFloat() * 0.5f * p.widthScale;
        float op = this.opacity.getFloat() / 100.0f * p.alpha;
        int count = r.count();
        for (int i = 1; i < count; ++i) {
            float sparkle;
            double dz;
            double dx;
            double dl;
            int seed;
            double age;
            if ((r.flags(i) & 0x40) != 0 || r.time(i) < p.style.since || (age = f.now - r.time(i)) > (double)maxAge || age < 0.0 || Rng.hash(seed = (int)(r.distance(i) * 1000.0), 7) > perPoint || (dl = Math.sqrt((dx = r.x(i) - r.x(i - 1)) * dx + (dz = r.z(i) - r.z(i - 1)) * dz)) < 1.0E-6) continue;
            double across = (Rng.hash(seed, 11) * 2.0f - 1.0f) * half;
            double up = (double)((Rng.hash(seed, 13) * 2.0f - 1.0f) * half) * 0.6;
            double wx = r.x(i) - dz / dl * across;
            double wy = r.y(i) + up;
            double wz = r.z(i) + dx / dl * across;
            float fade = this.fade((float)(age / (double)maxAge));
            float a = op * fade * (sparkle = 0.45f + 0.55f * (float)Math.max(0.0, Math.sin(f.now * tw * (6.0 + (double)Rng.hash(seed, 17) * 8.0) + (double)Rng.hash(seed, 19) * 6.283))) * f.nearFade(wx, wy, wz) * f.fog(wx, wy, wz);
            if (a <= 0.01f) continue;
            float sz = (0.05f + 0.07f * Rng.hash(seed, 23)) * Math.max(0.5f, this.size.getFloat() / 0.55f);
            int c = this.starColor(Rng.hash(seed, 29), f.colorTime);
            Vfx.sprite(Textures.SPARKLE, wx - f.viewX, wy - f.viewY, wz - f.viewZ, sz * 2.0f, (float)(f.now * 0.6), ColorUtil.mulAlpha(c, a));
            Vfx.sprite(Textures.GLOW, wx - f.viewX, wy - f.viewY, wz - f.viewZ, sz * 3.0f, 0.0f, ColorUtil.mulAlpha(c, a * 0.35f));
        }
    }

    private void drifting(PlayerTrail p, TrailFrame f) {
        int due = this.piecesDue(p, 1.2 * (double)this.starCount.getFloat() / 100.0, 3);
        TrailShape s = p.shape;
        if (due == 0 || s.runs == 0) {
            return;
        }
        int k = s.runs - 1;
        int from = s.runStart[k];
        int to = s.runEnd[k];
        for (int i = 0; i < due; ++i) {
            if (this.module.piecesFull(f)) {
                return;
            }
            this.rng.seed((int)(f.now * 997.0) + i * 31 + p.entityId);
            int j = from + (int)(this.rng.next() * (float)(to - from));
            double x = s.x[j];
            double y = s.y[j];
            double z = s.z[j];
            if (f.nearFade(x, y, z) < 0.5f) continue;
            float sz = 0.07f + 0.05f * this.rng.next();
            FxParticles pool = f.pieces(this.type);
            pool.spawn(5, x, y, z, this.rng.signed() * 0.45f, this.rng.signed() * 0.3f + 0.1f, this.rng.signed() * 0.45f, 0.8f + this.rng.next() * 0.7f, sz).drag(0.8f).alpha(this.opacity.getFloat() / 100.0f * p.alpha).flags(2).sway(0.0f, this.rng.next() * 10.0f).fade(0.15f, 0.5f).end(sz * 0.5f);
            if (this.tint != 0 || this.light < 0.999f) {
                pool.color(this.starColor(this.rng.next(), f.colorTime));
                continue;
            }
            pool.color(this.stars, this.rng.next());
        }
    }

    private int starColor(float pos, double time) {
        int c = this.tint != 0 ? ColorUtil.lerp(this.tint, -1, 0.6f) : this.stars.getColor(pos, time);
        return this.light < 0.999f ? ColorUtil.shade(c, this.light) : c;
    }
}


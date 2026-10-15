/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.Rng;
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
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;

public final class CometStyle
extends TrailStyleBase {
    public final SliderSetting headSize;
    public final SliderSetting flare;
    public final SliderSetting sparkles;
    public final SliderSetting bob;
    private final Rng rng = new Rng();

    public CometStyle(TrailsModule module) {
        super(module, TrailStyle.COMET, CometStyle.spec().color("Trail", -15253).size(0.04, 0.8, 0.3, 0.01).taper(100.0).anchor(TrailAnchor.BACK, false).animated());
        this.headSize = this.setting(new SliderSetting("comet.headSize", "Head Size", "How big the orb is.", 0.1, 1.0, 0.4, 0.01).unit(" blocks"));
        this.flare = this.setting(new SliderSetting("comet.flare", "Flare", "The four-point flare around the orb.", 0.0, 100.0, 60.0, 1.0).unit("%"));
        this.sparkles = this.setting(new SliderSetting("comet.sparkles", "Sparkle Amount", "How many sparkles the tail sheds.", 0.0, 200.0, 100.0, 5.0).unit("%"));
        this.bob = this.setting(new SliderSetting("comet.bob", "Bob", "How much the orb floats up and down.", 0.0, 100.0, 50.0, 1.0).unit("%"));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.headSize);
        out.add(this.flare);
        out.add(this.sparkles);
        out.add(this.bob);
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        TrailShape s = p.shape;
        float anim = this.animSpeed.getFloat() / 100.0f;
        float bobY = (float)Math.sin(f.now * (double)anim * Math.PI + (double)p.entityId * 1.7) * 0.07f * this.bob.getFloat() / 100.0f;
        float glowAmount = this.glow.getFloat() / 100.0f;
        for (int k = 0; k < s.runs; ++k) {
            int n = this.fill(p, f, k, this.size.getFloat(), -1.0f, 0.0f);
            if (n < 2) continue;
            if (k == s.runs - 1 && p.attached) {
                int from = s.runStart[k];
                for (int j = 0; j < n; ++j) {
                    int n2 = j;
                    Vfx.Y[n2] = Vfx.Y[n2] + (double)(bobY * (1.0f - CometStyle.smooth(0.0f, 0.9f, s.along[from + j])));
                }
            }
            TrailStrip.sides(0, n, 0, f.cam.posX, f.cam.posY, f.cam.posZ, 0.0f, null, 0);
            RenderState.translucent(false);
            TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.3f, 0.0, 0.55f);
            RenderState.additive();
            TrailStrip.draw(Textures.LINE_GLOW, 0, n, 1.5f + 2.8f * glowAmount, 0.0, 0.55f * glowAmount);
            TrailStrip.draw(Textures.LINE_GLOW, 0, n, 0.95f, 0.0, 0.6f);
            for (int j = 0; j < n; ++j) {
                int c = Vfx.C[j];
                Vfx.C[j] = c & 0xFF000000 | ColorUtil.core(c) & 0xFFFFFF;
            }
            TrailStrip.draw(Textures.LINE_CORE, 0, n, 0.32f, 0.0, 0.9f);
        }
        if (!p.ghost && p.style.head > 0.004f) {
            this.orb(p, f, bobY, anim);
        }
        if (p.attached && p.alpha > 0.05f) {
            this.shed(p, f);
        }
    }

    private void orb(PlayerTrail p, TrailFrame f, float bobY, float anim) {
        double wx = p.headX;
        double wy = p.headY + (double)bobY;
        double wz = p.headZ;
        float a = this.opacity.getFloat() / 100.0f * p.alpha * p.style.head * f.nearFade(wx, wy, wz) * f.fog(wx, wy, wz);
        if (a <= 0.004f) {
            return;
        }
        float boost = Math.max(0.0f, this.speedBoost(p.speed));
        float r = this.headSize.getFloat() * (float)Math.sqrt(p.widthScale);
        int c = this.colorAt(0.0f, 0.0f, p.speed, f.colorTime, 0.0f);
        double x = wx - f.viewX;
        double y = wy - f.viewY;
        double z = wz - f.viewZ;
        float g = this.glow.getFloat() / 100.0f;
        RenderState.translucent(false);
        Vfx.sprite(Textures.GLOW, x, y, z, r * 1.6f, 0.0f, ColorUtil.mulAlpha(c, a * 0.55f));
        RenderState.additive();
        Vfx.sprite(Textures.GLOW, x, y, z, r * (2.4f + 2.4f * g), 0.0f, ColorUtil.mulAlpha(c, a * (0.4f + 0.45f * g)));
        Vfx.sprite(Textures.SPARK, x, y, z, r * 1.4f, 0.0f, ColorUtil.mulAlpha(ColorUtil.core(c), a));
        float fl = this.flare.getFloat() / 100.0f;
        if (fl > 0.0f) {
            float rot = (float)(f.now * 0.35 * (double)anim);
            Vfx.sprite(Textures.FLARE, x, y, z, r * (2.0f + 3.2f * fl) * (1.0f + 0.5f * boost), rot, ColorUtil.mulAlpha(ColorUtil.core(c), a * Math.min(1.0f, 0.55f * fl + 0.3f * boost)));
        }
    }

    private void shed(PlayerTrail p, TrailFrame f) {
        TrailShape s = p.shape;
        float perBlock = 3.0f * this.sparkles.getFloat() / 100.0f;
        if (perBlock <= 0.0f || s.runs == 0 || p.path == null) {
            return;
        }
        PlayerTrail.StyleState st = p.style;
        double traveled = p.path.traveled() + p.path.sinceLast(p.headX, p.headY, p.headZ);
        double step = 1.0 / (double)perBlock;
        if (st.next[p.side] < traveled - 2.0 || st.next[p.side] > traveled + step) {
            st.next[p.side] = traveled + (double)this.rng.next() * step;
        }
        int k = s.runs - 1;
        int from = s.runStart[k];
        int to = s.runEnd[k];
        float len = s.along[from];
        int spawned = 0;
        while (st.next[p.side] <= traveled && spawned < 8) {
            int i;
            int n = p.side;
            st.next[n] = st.next[n] + step * (0.6 + 0.8 * (double)this.rng.next());
            ++spawned;
            if (len < 0.4f || this.module.piecesFull(f)) continue;
            float want = len * (0.12f + 0.7f * this.rng.next());
            for (i = from; i < to - 1 && s.along[i] > want; ++i) {
            }
            double x = s.x[i];
            double y = s.y[i];
            double z = s.z[i];
            if (f.nearFade(x, y, z) < 0.5f) continue;
            float u = Math.min(1.0f, s.along[i] / Math.max(0.001f, s.length));
            float life = (0.6f + 0.6f * this.rng.next()) * Math.max(0.6f, this.length.getFloat());
            float sz = (0.1f + 0.08f * this.rng.next()) * this.headSize.getFloat() / 0.4f;
            FxParticles pool = f.pieces(this.type);
            pool.spawn(5, x, y, z, (this.rng.next() - 0.5f) * 0.5f, (this.rng.next() - 0.35f) * 0.4f, (this.rng.next() - 0.5f) * 0.5f, life, sz).drag(1.5f).alpha(this.opacity.getFloat() / 100.0f * p.alpha).flags(2).sway(0.0f, this.rng.next() * 10.0f).spin(this.rng.next() * 6.28f, (this.rng.next() - 0.5f) * 3.0f).fade(0.1f, 0.35f).end(sz * 0.4f);
            this.colorPiece(pool, u, Math.min(1.0f, s.age[i] / Math.max(0.05f, p.maxAge)), s.speed[i]);
        }
    }
}


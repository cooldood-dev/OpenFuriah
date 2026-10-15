/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.kit.Chains;
import com.furiah.visuals.fx.kit.Surface;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.trail.GroundCache;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.fx.trail.TrailShape;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;

public final class GildedChainStyle
extends TrailStyleBase {
    private static final double LINK = 0.2;
    private static final float LOOSE_FROM = 0.8f;
    private static final float RIM = 0.25f;
    private static final int MAX_LINKS = 140;
    private static final double FULL_WITHIN = 3.5;
    private static final double COARSE_WITHIN = 8.0;
    private static final double TINY_WITHIN = 13.0;
    private static final double OTHERS_COARSE_WITHIN = 3.0;
    private static final double OTHERS_TINY_WITHIN = 5.0;
    private static final double OTHERS_GLINT_WITHIN = 8.0;
    public final ModeSetting<Material> material;
    public final ModeSetting<Finish> finish;
    public final ModeSetting<Variant> variant;
    public final SliderSetting linkSize;
    public final BooleanSetting loose;
    public final BooleanSetting glint;
    public final SliderSetting chainLength;
    private final GroundCache ground = new GroundCache();
    private final Map<PlayerTrail, Drag> drags = new IdentityHashMap<PlayerTrail, Drag>();
    private TrailFrame groundFrame;
    private final Surface floor = new Surface(){

        @Override
        public double at(double x, double y, double z) {
            return GildedChainStyle.this.ground.surface(GildedChainStyle.this.groundFrame == null ? null : ((GildedChainStyle)GildedChainStyle.this).groundFrame.world, x, y + 0.5, z, 1.0, 3.0);
        }
    };
    private final double[] at = new double[8];
    private int cursor;

    public GildedChainStyle(TrailsModule module) {
        super(module, TrailStyle.GILDED_CHAIN, GildedChainStyle.spec().color("Tint", -1525686).signature(-3656).taper(0.0).length(1.2).anchor(TrailAnchor.WAIST, false));
        this.material = this.materialSetting(Material.GOLD, "What the chain is made of. Custom takes the Tint, with a finish.");
        this.finish = this.finishSetting(Finish.METALLIC, this.material);
        this.color.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return GildedChainStyle.this.material.get() == Material.CUSTOM;
            }
        });
        this.doesNotApply(this.size, this.glow);
        this.variant = this.setting(new ModeSetting<Variant>("gilded_chain.variant", "Variant", "Along your path at the anchor's height, or hanging from it and dragging along the ground.", Variant.class, Variant.FLOATING).style(ModeSetting.Style.CHIPS));
        this.linkSize = this.setting(new SliderSetting("gilded_chain.linkSize", "Link Size", "How big the links are.", 50.0, 150.0, 100.0, 5.0).unit("%"));
        this.loose = this.setting(new BooleanSetting("gilded_chain.loose", "Loose Links at the Tail", "The last links come loose one by one, drop and fade.", true));
        this.glint = this.setting(new BooleanSetting("gilded_chain.glint", "Glint", "The links glint as they catch the light.", true));
        this.chainLength = (SliderSetting)this.setting(new SliderSetting("gilded_chain.chainLength", "Chain Length", "How long the dragging chain is.", 1.0, 8.0, 3.0, 0.5).unit(" blocks").visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return GildedChainStyle.this.variant.get() == Variant.DRAGGING;
            }
        }));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.linkSize);
    }

    @Override
    public int passes() {
        int body = this.material.get().translucent(this.finish.get()) ? FxPass.TRANSLUCENT.bit() : FxPass.SOLID.bit();
        return this.glint.get() ? body | FxPass.GLOW.bit() : body;
    }

    private double linkScale(float u) {
        float tp = this.taper == null ? 0.0f : this.taper.getFloat() / 100.0f;
        return 0.2 * (double)this.linkSize.getFloat() / 100.0 * (1.0 - (double)(tp * u) * 0.6);
    }

    @Override
    public void update(TrailFrame f) {
        super.update(f);
        if (!this.drags.isEmpty()) {
            Iterator<Map.Entry<PlayerTrail, Drag>> it = this.drags.entrySet().iterator();
            while (it.hasNext()) {
                Drag d = it.next().getValue();
                if (d.scene != f || !(f.now - d.seen > 2.0)) continue;
                it.remove();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPass(PlayerTrail p, TrailFrame f, FxPass pass) {
        boolean dragging;
        boolean bl = dragging = this.variant.get() == Variant.DRAGGING && !p.reduced && !p.ghost;
        if (pass == FxPass.GLOW) {
            double gx = p.headX - f.eyeX;
            double gy = p.headY - f.eyeY;
            double gz = p.headZ - f.eyeZ;
            if (!p.reduced && (p.self || gx * gx + gy * gy + gz * gz < 64.0)) {
                this.glints(p, f, dragging);
            }
            return;
        }
        Material m = this.materialFor(this.material.get());
        int vc = m == Material.CUSTOM ? (this.tint != 0 ? this.tint : this.color.getColor(0.5f)) | 0xFF000000 : -1;
        MeshBatch.begin(m, this.finish.get(), this.matLight, 0.25f + 0.3f * this.night, -1, true, pass == FxPass.SOLID);
        try {
            if (dragging) {
                this.drag(p, f, vc, this.spawnPass(pass));
            } else {
                this.floating(p, f, vc);
            }
        }
        finally {
            MeshBatch.end();
        }
    }

    private boolean pointAt(TrailShape s, int k, double along, double[] out, boolean fromHead) {
        int from = s.runStart[k];
        int to = s.runEnd[k];
        if (fromHead || this.cursor > to - 1 || this.cursor <= from) {
            this.cursor = to - 1;
        }
        for (int i = this.cursor; i > from; --i) {
            double a0 = s.along[i];
            double a1 = s.along[i - 1];
            if (!(along >= a0) || !(along <= a1)) continue;
            this.cursor = i;
            double t = a1 - a0 < 1.0E-9 ? 0.0 : (along - a0) / (a1 - a0);
            out[0] = s.x[i] + (s.x[i - 1] - s.x[i]) * t;
            out[1] = s.y[i] + (s.y[i - 1] - s.y[i]) * t;
            out[2] = s.z[i] + (s.z[i - 1] - s.z[i]) * t;
            double tx = s.x[i] - s.x[i - 1];
            double ty = s.y[i] - s.y[i - 1];
            double tz = s.z[i] - s.z[i - 1];
            double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
            if (tl < 1.0E-6) {
                tx = 1.0;
                ty = 0.0;
                tz = 0.0;
                tl = 1.0;
            }
            out[3] = tx / tl;
            out[4] = ty / tl;
            out[5] = tz / tl;
            out[6] = (double)s.age[i] + (double)(s.age[i - 1] - s.age[i]) * t;
            return true;
        }
        return false;
    }

    private void floating(PlayerTrail p, TrailFrame f, int vc) {
        double coarse;
        double full;
        TrailShape s = p.shape;
        if (s == null || s.runs == 0) {
            return;
        }
        double d = full = p.self && !p.reduced ? 12.25 : -1.0;
        double d2 = p.reduced ? -1.0 : (coarse = p.self ? 64.0 : 9.0);
        double tiny = p.reduced ? -1.0 : (p.self ? 169.0 : 25.0);
        boolean drops = this.loose.get() && !p.reduced;
        float total = Math.max(0.001f, s.length);
        float cap = this.maxLength == null ? Float.MAX_VALUE : this.maxLength.getFloat();
        float op = this.opacity.getFloat() / 100.0f * p.alpha;
        double traveled = p.ghost || p.path == null ? 0.0 : p.path.traveled() + p.path.sinceLast(p.headX, p.headY, p.headZ);
        double time = f.now;
        for (int k = 0; k < s.runs; ++k) {
            double head = s.along[s.runEnd[k] - 1];
            double runEnd = s.along[s.runStart[k]];
            double scale0 = this.linkScale(0.0f);
            double pitch = scale0 * 0.72;
            double phase = traveled % pitch;
            int j = 0;
            for (double a = head + phase; a <= runEnd && j < 140; a += pitch, ++j) {
                if (!this.pointAt(s, k, a, this.at, j == 0)) continue;
                float u = (float)Math.min(1.0, a / (double)total);
                float alpha = op * GildedChainStyle.smooth(0.0f, 0.25f, (float)a) * (1.0f - GildedChainStyle.smooth(cap * 0.85f, cap, (float)a)) * f.nearFade(this.at[0], this.at[1], this.at[2]) * f.fog(this.at[0], this.at[1], this.at[2]);
                double x = this.at[0];
                double y = this.at[1];
                double z = this.at[2];
                double fx = this.at[3];
                double fy = this.at[4];
                double fz = this.at[5];
                boolean turned = ((long)Math.floor((traveled - a) / pitch) & 1L) == 1L;
                double spin = 0.0;
                if (u > 0.8f) {
                    float q = (u - 0.8f) / 0.19999999f;
                    alpha *= this.fade(q);
                    if (drops) {
                        y -= (double)(q * q) * 0.7;
                        spin = (double)q * 1.4 * (double)(turned ? -1 : 1);
                    }
                }
                if (alpha <= 0.01f) continue;
                double ex = x - f.viewX;
                double ey = y - f.viewY;
                double ez = z - f.viewZ;
                double d22 = ex * ex + ey * ey + ez * ez;
                this.link(f, x, y, z, fx, fy, fz, turned, spin, this.linkScale(u), ColorUtil.mulAlpha(vc, Math.min(1.0f, alpha)), this.glintAt(j, time), d22 < full ? 0 : (d22 < coarse ? 1 : (d22 < tiny ? 2 : 3)));
            }
        }
    }

    private float glintAt(int j, double time) {
        if (!this.glint.get()) {
            return 0.0f;
        }
        double v = time * 6.0 - (double)j * 0.35;
        double run = v - 9.0 * (double)((long)(v / 9.0));
        return run < 0.0 || run > 1.0 ? 0.0f : (float)Math.sin(Math.PI * run) * 0.9f;
    }

    private void link(TrailFrame f, double x, double y, double z, double fx, double fy, double fz, boolean turned, double spin, double scale, int col, float shine, int detail) {
        double sn;
        double c;
        double wx = -fz;
        double wy = 0.0;
        double wz = fx;
        double wl = Math.sqrt(wx * wx + wz * wz);
        if (wl < 1.0E-6) {
            wx = 1.0;
            wz = 0.0;
            wl = 1.0;
        }
        double ux = fy * (wz /= wl) - fz * wy;
        double uy = fz * (wx /= wl) - fx * wz;
        double uz = fx * wy - fy * wx;
        if (spin == 0.0) {
            c = turned ? 0.0 : 1.0;
            sn = turned ? 1.0 : 0.0;
        } else {
            double ang = (turned ? 1.5707963267948966 : 0.0) + spin;
            c = Math.cos(ang);
            sn = Math.sin(ang);
        }
        double bx = wx * c + ux * sn;
        double by = wy * c + uy * sn;
        double bz = wz * c + uz * sn;
        double qx = ux * c - wx * sn;
        double qy = uy * c - wy * sn;
        double qz = uz * c - wz * sn;
        Chains.linkDetail(x - f.viewX, y - f.viewY, z - f.viewZ, fx, fy, fz, bx, by, bz, qx, qy, qz, scale, col, shine, detail);
    }

    private void drag(PlayerTrail p, TrailFrame f, int vc, boolean step) {
        Drag d = this.drags.get(p);
        double scale = this.linkScale(0.0f);
        double rest = scale * 0.72;
        int n = Math.max(3, Math.min(40, (int)Math.round((double)this.chainLength.getFloat() / rest)));
        if (d == null) {
            d = new Drag();
            this.drags.put(p, d);
        }
        if (!d.ready || d.rope.count() != n || Math.abs(d.rope.rest() - rest) > 1.0E-6) {
            d.rope.reset(n, rest, p.headX, p.headY, p.headZ, 0.0, -1.0, 0.0);
            d.ready = true;
        }
        d.seen = f.now;
        d.scene = f;
        Chains.Rope r = d.rope;
        if (step && f.dt > 0.0f) {
            this.groundFrame = f;
            r.pin(0, true, p.headX, p.headY, p.headZ);
            r.step(Math.min(0.05, (double)f.dt), this.floor);
        }
        float op = this.opacity.getFloat() / 100.0f * p.alpha;
        double full = p.self ? 12.25 : -1.0;
        double coarse = p.self ? 64.0 : 9.0;
        double time = f.now;
        int i = 0;
        while (i + 1 < r.count()) {
            double x0 = r.x(i);
            double y0 = r.y(i);
            double z0 = r.z(i);
            double x1 = r.x(i + 1);
            double y1 = r.y(i + 1);
            double z1 = r.z(i + 1);
            float alpha = op * f.nearFade(x0, y0, z0) * f.fog(x0, y0, z0);
            if (!(alpha <= 0.01f)) {
                double ex = x0 - f.viewX;
                double ey = y0 - f.viewY;
                double ez = z0 - f.viewZ;
                double d2 = ex * ex + ey * ey + ez * ez;
                Chains.linkBetween(ex, ey, ez, x1 - f.viewX, y1 - f.viewY, z1 - f.viewZ, 0.0, 1.0, 0.0, (i & 1) == 1, scale, ColorUtil.mulAlpha(vc, Math.min(1.0f, alpha)), this.glintAt(i, time), d2 < full ? 0 : (d2 < coarse ? 1 : 2));
            }
            ++i;
        }
    }

    private void glints(PlayerTrail p, TrailFrame f, boolean dragging) {
        float op = this.opacity.getFloat() / 100.0f * p.alpha;
        double time = f.now;
        RenderState.additive();
        if (dragging) {
            Drag d = this.drags.get(p);
            if (d == null || !d.ready) {
                return;
            }
            for (int i = 0; i < d.rope.count(); ++i) {
                float g = this.glintAt(i, time);
                if (!(g > 0.4f)) continue;
                this.sparkle(f, d.rope.x(i), d.rope.y(i), d.rope.z(i), g * op, i);
            }
            return;
        }
        TrailShape s = p.shape;
        if (s == null || s.runs == 0) {
            return;
        }
        double traveled = p.ghost || p.path == null ? 0.0 : p.path.traveled() + p.path.sinceLast(p.headX, p.headY, p.headZ);
        double pitch = this.linkScale(0.0f) * 0.72;
        float total = Math.max(0.001f, s.length);
        for (int k = 0; k < s.runs; ++k) {
            double head = s.along[s.runEnd[k] - 1];
            double runEnd = s.along[s.runStart[k]];
            int j = 0;
            boolean first = true;
            for (double a = head + traveled % pitch; a <= runEnd && j < 140; a += pitch, ++j) {
                float g = this.glintAt(j, time);
                if (g <= 0.4f || !this.pointAt(s, k, a, this.at, first)) continue;
                first = false;
                float u = (float)Math.min(1.0, a / (double)total);
                this.sparkle(f, this.at[0], this.at[1], this.at[2], g * op * this.fade((float)(this.at[6] / (double)Math.max(0.05f, p.maxAge))) * (1.0f - u), j);
            }
        }
    }

    private void sparkle(TrailFrame f, double x, double y, double z, float a, int i) {
        float k = a * f.nearFade(x, y, z) * f.fog(x, y, z);
        if (k <= 0.01f) {
            return;
        }
        double size = this.linkScale(0.0f) * 1.1;
        Vfx.sprite(Textures.SPARKLE, x - f.viewX, y - f.viewY, z - f.viewZ, size, (float)((double)i * 0.7 + f.now * 2.0), ColorUtil.mulAlpha(-2858, Math.min(1.0f, k)));
    }

    @Override
    public String stateForTest() {
        return String.format(Locale.ROOT, "%s, %s, link %.0f%%, loose %s, glint %s, %d dragging chain(s)", this.variant.get().displayName(), this.material.get().displayName(), Float.valueOf(this.linkSize.getFloat()), this.loose.get() ? "on" : "off", this.glint.get() ? "on" : "off", this.drags.size());
    }

    private static final class Drag {
        final Chains.Rope rope = new Chains.Rope();
        double seen;
        TrailFrame scene;
        boolean ready;

        private Drag() {
        }
    }

    public static enum Variant implements Displayable
    {
        FLOATING("Floating", "Along your path at the anchor's height"),
        DRAGGING("Dragging", "Hanging from the anchor, dragging along the ground");

        private final String displayName;
        private final String description;

        private Variant(String displayName, String description) {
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


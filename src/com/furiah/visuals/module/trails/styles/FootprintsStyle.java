/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.material.Material
 *  net.minecraft.util.BlockPos
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.module.particles.LibraryImageSetting;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Distortion;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.function.BooleanSupplier;
import net.minecraft.block.material.Material;
import net.minecraft.util.BlockPos;

public final class FootprintsStyle
extends TrailStyleBase {
    public final ModeSetting<Variant> variant;
    public final ModeSetting<Shape> shape;
    public final LibraryImageSetting image;
    public final SliderSetting stride;
    public final SliderSetting popIn;
    private final Rng rng = new Rng();
    private final double[] point = new double[3];
    private static final int WARP_SEGMENTS = 18;

    public FootprintsStyle(TrailsModule module) {
        super(module, TrailStyle.FOOTPRINTS, FootprintsStyle.spec().color("Prints", -8395777).size(0.1, 0.6, 0.35, 0.01).length(3.0).anchor(TrailAnchor.FEET, true).fade(TrailStyleBase.FadeCurve.LATE));
        this.variant = this.setting(new ModeSetting<Variant>("footprints.variant", "Variant", "How the prints look.", Variant.class, Variant.PRINTS));
        this.shape = this.setting(new ModeSetting<Shape>("footprints.shape", "Print Shape", "The shape of each print.", Shape.class, Shape.SHOE).style(ModeSetting.Style.CHIPS));
        this.image = this.setting(new LibraryImageSetting("footprints.image", "Print Image", "An image from the Particles section's library (a missing file falls back to Shoe)."));
        this.image.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return FootprintsStyle.this.shape.get() == Shape.CUSTOM;
            }
        });
        this.stride = this.setting(new SliderSetting("footprints.stride", "Stride Spacing", "How far apart the prints are (100%: every step).", 50.0, 200.0, 100.0, 5.0).unit("%"));
        this.popIn = this.setting(new SliderSetting("footprints.popIn", "Pop-in", "The soft flash and bounce of a new print.", 0.0, 100.0, 60.0, 1.0).unit("%"));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.popIn);
    }

    @Override
    protected TrailStyleBase.Store newStore() {
        return new Prints();
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        double g;
        if (p.ghost) {
            return;
        }
        PlayerTrail.StyleState st = p.style;
        double cycle = 4.715689963359041 * (double)this.stride.getFloat() / 100.0;
        long step = (long)Math.floor((double)p.pose.limbSwing / cycle);
        if (st.vars[1] == 0.0) {
            st.vars[0] = step;
            st.vars[1] = 1.0;
            return;
        }
        if (step == (long)st.vars[0]) {
            return;
        }
        st.vars[0] = step;
        if (!p.growing || p.pose.limbAmount < 0.1f || this.module.piecesFull(f)) {
            return;
        }
        if (this.density.getFloat() < 100.0f) {
            this.rng.seed((int)step * 31 + p.entityId);
            if (this.rng.next() > this.density.getFloat() / 100.0f) {
                return;
            }
        }
        if ((p.state & 1) == 0 || (p.state & 8) != 0 || p.entity != null && (p.entity.func_180799_ab() || p.entity.func_70617_f_())) {
            return;
        }
        boolean leftFoot = (step & 1L) == 0L;
        TrailAnchor.BOTH_FEET.place(p.pose, leftFoot ? 0 : 1, this.point);
        double d = g = f.world == null ? 0.0 : Terrain.surfaceAt(f.world, this.point[0], this.point[2], p.pose.y + 0.3, 0.35, 1.2);
        if (Double.isNaN(g) || Math.abs(g - p.pose.y) > 0.6) {
            return;
        }
        Prints prints = (Prints)this.store(f);
        int i = prints.add();
        double yaw = Math.toRadians(p.pose.bodyYaw);
        prints.x[i] = this.point[0];
        prints.y[i] = g + 0.01;
        prints.z[i] = this.point[2];
        prints.fx[i] = (float)(-Math.sin(yaw));
        prints.fz[i] = (float)Math.cos(yaw);
        prints.size[i] = this.size.getFloat() * (1.0f + 0.35f * this.speedBoost(p.speed)) * p.widthScale;
        prints.born[i] = prints.clock;
        prints.life[i] = this.lengthNow(p.speed);
        prints.alpha[i] = Math.min(1.0f, p.alpha * (1.0f + 0.3f * Math.max(0.0f, this.speedBoost(p.speed))));
        prints.speed[i] = p.speed;
        prints.left[i] = leftFoot;
        prints.lite[i] = p.reduced;
        prints.seed[i] = (int)(step * 7919L + (long)p.entityId);
        prints.tint[i] = this.tint;
    }

    @Override
    protected void drawStore(TrailFrame f, TrailStyleBase.Store store) {
        Prints pr = (Prints)store;
        Textures.ensureTrailsLoaded();
        int tex = this.texture();
        Variant v = this.variant.get();
        float op = this.opacity.getFloat() / 100.0f;
        float g = this.glow.getFloat() / 100.0f;
        float pop = this.popIn.getFloat() / 100.0f;
        boolean warp = v == Variant.RIPPLES && !f.preview && Distortion.refracts();
        RenderState.decal(true);
        if (warp) {
            this.warpRings(f, pr, op);
        }
        for (int pass = 0; pass < 2; ++pass) {
            if (pass == 0) {
                RenderState.translucent(false);
            } else {
                RenderState.additive();
            }
            block6: for (int i = 0; i < pr.n; ++i) {
                float age = pr.clock - pr.born[i];
                float u = Math.min(1.0f, age / Math.max(0.05f, pr.life[i]));
                double wx = pr.x[i];
                double wy = pr.y[i];
                double wz = pr.z[i];
                float a = op * pr.alpha[i] * this.fade(u) * f.fog(wx, wy, wz) * f.nearFade(wx, wy, wz);
                if (a <= 0.004f) continue;
                int c = FootprintsStyle.lit(pr.tint[i] != 0 ? pr.tint[i] : this.colorAt(Rng.hash(pr.seed[i], 11), u, pr.speed[i], f.colorTime, 0.0f), f, wx, wy + 0.3, wz);
                float s = pr.size[i];
                float flash = 0.0f;
                if (pop > 0.0f) {
                    float t = Easing.clamp01(age / 0.18f);
                    s *= 1.0f + pop * 0.35f * (1.0f - Easing.outBack(t, 2.4f));
                    flash = pop * (1.0f - Easing.clamp01(age / 0.22f));
                }
                double x = wx - f.viewX;
                double y = wy - f.viewY;
                double z = wz - f.viewZ;
                switch (v) {
                    case FROST: {
                        FootprintsStyle.frost(pass, tex, pr, i, x, y, z, s * (1.0f + 0.15f * u), c, a * (float)Math.pow(1.0f - u, 0.4), g, flash);
                        continue block6;
                    }
                    case RIPPLES: {
                        FootprintsStyle.ripples(pass, tex, pr, i, x, y, z, s, c, a, u, g, warp && !pr.lite[i]);
                        continue block6;
                    }
                    case SCORCH: {
                        FootprintsStyle.scorch(pass, tex, pr, i, x, y, z, s, c, a, u, g);
                        continue block6;
                    }
                    default: {
                        if (pass == 0) {
                            FootprintsStyle.print(tex, pr, i, x, y, z, s, c, a * 0.8f);
                            continue block6;
                        }
                        Vfx.flatSprite(Textures.GLOW, x, y + 0.002, z, s * (0.9f + 0.9f * g), 0.0, ColorUtil.mulAlpha(c, a * 0.5f * g));
                        FootprintsStyle.print(tex, pr, i, x, y + 0.003, z, s, c, a * 0.55f);
                        if (!(flash > 0.01f)) continue block6;
                        FootprintsStyle.print(tex, pr, i, x, y + 0.004, z, s * 1.05f, ColorUtil.core(c), flash * a);
                    }
                }
            }
        }
        RenderState.decal(false);
        RenderState.additive();
    }

    public String printsForTest(TrailFrame f) {
        Prints pr = (Prints)f.store(this.type);
        if (pr == null || f.world == null) {
            return "no prints";
        }
        int onSurface = 0;
        int overEdge = 0;
        TreeSet<String> heights = new TreeSet<String>();
        for (int i = 0; i < pr.n; ++i) {
            Material m;
            double y = pr.y[i] - 0.01;
            double s = Terrain.surfaceAt(f.world, pr.x[i], pr.z[i], y + 0.3, 0.35, 1.2);
            if (!Double.isNaN(s) && Math.abs(s - y) < 0.005) {
                ++onSurface;
            }
            if ((m = f.world.func_180495_p(new BlockPos(pr.x[i], y - 0.02, pr.z[i])).func_177230_c().func_149688_o()) == Material.field_151579_a || m.func_76224_d()) {
                ++overEdge;
            }
            heights.add(String.format(Locale.ROOT, "%.3f", y - Math.floor(y + 1.0E-4)));
        }
        return pr.n + " prints, " + onSurface + " exactly on the surface under their middle, " + overEdge + " over air or liquid; heights " + heights;
    }

    private int texture() {
        switch (this.shape.get()) {
            case BARE: {
                return Textures.BARE_PRINT;
            }
            case PAW: {
                return Textures.PAW_PRINT;
            }
            case STAR: {
                return Textures.STAR;
            }
            case HEART: {
                return Textures.HEART;
            }
            case HEX: {
                return Textures.HEX_FILL;
            }
            case DOT: {
                return Textures.GLOW;
            }
            case CUSTOM: {
                int t = this.image.texture();
                if (t <= 0) {
                    this.image.warnIfMissing("Trails \u203a Footprints", "the shoe print shows instead");
                }
                return t > 0 ? t : Textures.SHOE_PRINT;
            }
        }
        return Textures.SHOE_PRINT;
    }

    private static void print(int tex, Prints pr, int i, double x, double y, double z, float s, int c, float a) {
        if (a <= 0.003f) {
            return;
        }
        double fx = pr.fx[i];
        double fz = pr.fz[i];
        double rx = -fz;
        double rz = fx;
        double half = (double)s * 0.5;
        double side = pr.left[i] ? -half : half;
        Vfx.flatQuad(tex, x, y, z, rx * side, rz * side, -fx * half, -fz * half, 0.0f, 0.0f, 1.0f, 1.0f, ColorUtil.mulAlpha(c, a));
    }

    private static void frost(int pass, int tex, Prints pr, int i, double x, double y, double z, float s, int c, float a, float g, float flash) {
        int ice = ColorUtil.lerp(c, -1640705, 0.6f);
        if (pass == 0) {
            FootprintsStyle.print(tex, pr, i, x, y, z, s, ice, a * 0.7f);
            return;
        }
        float rot = Rng.hash(pr.seed[i], 3) * 6.283f;
        Vfx.flatSprite(Textures.SNOWFLAKE, x, y + 0.002, z, s * 0.55f, rot, ColorUtil.mulAlpha(ice, a * 0.55f));
        FootprintsStyle.print(tex, pr, i, x, y + 0.003, z, s, ice, a * 0.6f);
        Vfx.flatSprite(Textures.GLOW, x, y + 0.001, z, s * (0.8f + 0.8f * g), 0.0, ColorUtil.mulAlpha(c, a * 0.3f * g));
        if (flash > 0.01f) {
            FootprintsStyle.print(tex, pr, i, x, y + 0.004, z, s * 1.05f, -1, flash * a * 0.8f);
        }
    }

    private static float ringT(float u, int ring) {
        return u * 1.6f - (float)ring * 0.25f;
    }

    private static double ringRadius(float s, float t) {
        return (double)s * (0.25 + 1.4 * (double)Easing.outCubic(t));
    }

    private static void ripples(int pass, int tex, Prints pr, int i, double x, double y, double z, float s, int c, float a, float u, float g, boolean warp) {
        if (pass == 0) {
            FootprintsStyle.print(tex, pr, i, x, y, z, s * 0.9f, c, a * 0.45f * (1.0f - u));
            return;
        }
        for (int ring = 0; ring < 2; ++ring) {
            float t = FootprintsStyle.ringT(u, ring);
            if (t <= 0.0f || t >= 1.0f) continue;
            double radius = FootprintsStyle.ringRadius(s, t);
            float ra = a * (1.0f - t) * (1.0f - t);
            if (!warp) {
                Vfx.flatRing(Textures.LINE_GLOW, x, y + 0.002 + (double)ring * 5.0E-4, z, radius, (double)s * (0.12 + 0.12 * (double)g), 40, ColorUtil.mulAlpha(c, ra));
            }
            Vfx.flatRing(Textures.LINE_CORE, x, y + 0.003 + (double)ring * 5.0E-4, z, radius, (double)s * 0.035, 40, ColorUtil.mulAlpha(ColorUtil.core(c), ra * (warp ? 0.5f : 0.8f)));
        }
        FootprintsStyle.print(tex, pr, i, x, y + 0.001, z, s * 0.9f, c, a * 0.35f * (1.0f - u));
    }

    private void warpRings(TrailFrame f, Prints pr, float op) {
        Distortion.begin(FxFrame.currentFrame(), 0.06f, this.color.getColor(0.5f, f.colorTime), 0.25f, 1.0f, true);
        for (int i = 0; i < pr.n && Distortion.room() >= 72; ++i) {
            if (pr.lite[i]) continue;
            float age = pr.clock - pr.born[i];
            float u = Math.min(1.0f, age / Math.max(0.05f, pr.life[i]));
            double wx = pr.x[i];
            double wy = pr.y[i];
            double wz = pr.z[i];
            float a = op * pr.alpha[i] * this.fade(u) * f.fog(wx, wy, wz) * f.nearFade(wx, wy, wz);
            for (int ring = 0; ring < 2; ++ring) {
                float t = FootprintsStyle.ringT(u, ring);
                if (t <= 0.0f || t >= 1.0f || a <= 0.01f) continue;
                float strength = Math.min(1.0f, a * (1.0f - t) * (1.0f - t) * 1.4f);
                double r = FootprintsStyle.ringRadius(pr.size[i], t);
                double w = (double)pr.size[i] * 0.22;
                double rIn = Math.max(0.0, r - w);
                double rOut = r + w * 0.4;
                double x = wx - f.viewX;
                double y = wy - f.viewY + 0.002;
                double z = wz - f.viewZ;
                for (int k = 0; k < 18; ++k) {
                    double a0 = Math.PI * 2 * (double)k / 18.0;
                    double a1 = Math.PI * 2 * (double)(k + 1) / 18.0;
                    FootprintsStyle.warpVertex(x, y, z, rIn, a0, -0.55, strength);
                    FootprintsStyle.warpVertex(x, y, z, rOut, a0, 0.7, strength);
                    FootprintsStyle.warpVertex(x, y, z, rOut, a1, 0.7, strength);
                    FootprintsStyle.warpVertex(x, y, z, rIn, a1, -0.55, strength);
                }
            }
        }
        Distortion.end();
    }

    private static void warpVertex(double x, double y, double z, double r, double ang, double tilt, float strength) {
        double c = Math.cos(ang);
        double s = Math.sin(ang);
        double nx = c * tilt;
        double nz = s * tilt;
        double l = Math.sqrt(nx * nx + 1.0 + nz * nz);
        Distortion.vertex(x + c * r, y, z + s * r, nx / l, 1.0 / l, nz / l, strength);
    }

    private static void scorch(int pass, int tex, Prints pr, int i, double x, double y, double z, float s, int c, float a, float u, float g) {
        int hot;
        float heat = 1.0f - Easing.smoothstep(0.1f, 0.8f, u);
        int n = hot = u < 0.12f ? ColorUtil.lerp(ColorUtil.core(c), c, u / 0.12f) : ColorUtil.shade(c, 0.4f + 0.6f * heat);
        if (pass == 0) {
            FootprintsStyle.print(tex, pr, i, x, y, z, s, ColorUtil.lerp(-14018030, hot, heat), a * (0.35f + 0.35f * (1.0f - heat)));
            return;
        }
        Vfx.flatSprite(Textures.GLOW, x, y + 0.002, z, s * (0.9f + 0.9f * g), 0.0, ColorUtil.mulAlpha(hot, a * 0.5f * g * heat));
        FootprintsStyle.print(tex, pr, i, x, y + 0.003, z, s, hot, a * 0.9f * heat);
    }

    static final class Prints
    implements TrailStyleBase.Store {
        static final int CAP = 256;
        final double[] x = new double[256];
        final double[] y = new double[256];
        final double[] z = new double[256];
        final float[] fx = new float[256];
        final float[] fz = new float[256];
        final float[] size = new float[256];
        final float[] born = new float[256];
        final float[] life = new float[256];
        final float[] alpha = new float[256];
        final float[] speed = new float[256];
        final boolean[] left = new boolean[256];
        final boolean[] lite = new boolean[256];
        final int[] seed = new int[256];
        final int[] tint = new int[256];
        int n;
        int oldest;
        float clock;

        Prints() {
        }

        int add() {
            int i;
            if (this.n < 256) {
                i = this.n++;
            } else {
                i = this.oldest;
                this.oldest = (this.oldest + 1) % 256;
            }
            return i;
        }

        @Override
        public void update(float dt) {
            this.clock += dt;
            int w = 0;
            for (int i = 0; i < this.n; ++i) {
                if (!(this.clock - this.born[i] < this.life[i])) continue;
                if (w != i) {
                    this.copy(i, w);
                }
                ++w;
            }
            this.n = w;
            this.oldest = 0;
        }

        private void copy(int from, int to) {
            this.x[to] = this.x[from];
            this.y[to] = this.y[from];
            this.z[to] = this.z[from];
            this.fx[to] = this.fx[from];
            this.fz[to] = this.fz[from];
            this.size[to] = this.size[from];
            this.born[to] = this.born[from];
            this.life[to] = this.life[from];
            this.alpha[to] = this.alpha[from];
            this.speed[to] = this.speed[from];
            this.left[to] = this.left[from];
            this.lite[to] = this.lite[from];
            this.seed[to] = this.seed[from];
            this.tint[to] = this.tint[from];
        }

        @Override
        public int size() {
            return this.n;
        }

        @Override
        public void clear() {
            this.n = 0;
            this.oldest = 0;
        }
    }

    public static enum Shape implements Displayable
    {
        SHOE("Shoe", "A shoe's sole"),
        BARE("Bare foot", "A bare foot with its toes"),
        PAW("Paw", "A paw print"),
        STAR("Star", "A star"),
        HEART("Heart", "A heart"),
        HEX("Hex", "A hexagon"),
        DOT("Dot", "A round dot"),
        CUSTOM("Custom image", "An image from the Particles section's library");

        private final String name;
        private final String description;

        private Shape(String name, String description) {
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

    public static enum Variant implements Displayable
    {
        PRINTS("Prints", "Glowing prints"),
        FROST("Frost", "An icy patch with crystal edges that grows a little, then melts"),
        RIPPLES("Ripples", "Water-like rings spreading from each step"),
        SCORCH("Scorch", "Hot glowing prints that cool down as they age");

        private final String name;
        private final String description;

        private Variant(String name, String description) {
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


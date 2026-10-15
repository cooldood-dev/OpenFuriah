/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.kit.Paper;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;

public final class PopUpStyle
extends LandingStyleBase {
    private static final float RIPPLE = 0.2f;
    private static final float POP = 0.15f;
    private static final float WOBBLE_TO = 0.85f;
    private static final float FOLD = 0.3f;
    private static final float FOLDED = 1.25f;
    private static final float END = 1.6f;
    private static final float JUMP_END = 0.6f;
    private static final int MAX_CUTOUTS = 39;
    private static final double HEIGHT = 0.62;
    private static final double THICK = 0.008;
    private static final double EDGE = 1.07;
    private static final double LX = 0.35;
    private static final double LY = 0.86;
    private static final double LZ = 0.37;
    public final ModeSetting<PaperColors> paperColors;
    public final SliderSetting cutouts;
    public final ModeSetting<Shapes> shapes;
    public final SliderSetting radius;
    public final SliderSetting wobble;
    public final BooleanSetting texture;
    private final float[] hsb = new float[3];

    public PopUpStyle(LandingImpactModule module) {
        super(module, LandingStyle.POP_UP, 1.6f, 4.9f, new ColorSetting("popup.color", "Paper", "The paper's color (One color, Gradient).", ColorSetting.Mode.STATIC, -19294, -4345089, 1.0));
        this.signature(this.color, -19294);
        this.paperColors = this.setting(new ModeSetting<PaperColors>("popup.paperColors", "Paper Colors", "A pastel each, the Paper color, or its hue turning round the ring.", PaperColors.class, PaperColors.PASTEL).style(ModeSetting.Style.CHIPS));
        this.cutouts = this.look(this.setting(new SliderSetting("popup.cutouts", "Cutouts", "How many cutouts stand in the ring.", 6.0, 16.0, 10.0, 1.0)));
        this.shapes = this.setting(new ModeSetting<Shapes>("popup.shapes", "Shapes", "Which cutouts pop up.", Shapes.class, Shapes.MIXED).style(ModeSetting.Style.CHIPS));
        this.radius = this.look(this.setting(new SliderSetting("popup.radius", "Ring Radius", "How far round the feet the ring stands.", 0.8, 3.0, 1.5, 0.1).unit(" blocks")));
        this.wobble = this.setting(new SliderSetting("popup.wobble", "Wobble", "How much they wobble on their hinges.", 0.0, 100.0, 50.0, 5.0).unit("%"));
        this.texture = this.setting(new BooleanSetting("popup.texture", "Paper Texture", "The paper's fibers printed on the cutouts.", true));
    }

    @Override
    public int passes(LandingFx fx) {
        return FxPass.TRANSLUCENT.bit();
    }

    @Override
    public void start(LandingFx fx) {
        State s = new State();
        s.jump = fx.land.jump;
        double r = (double)this.radius.getFloat() * Math.sqrt(fx.size) * (s.jump ? 0.5 : 1.0);
        double h = 0.62 * (double)fx.size * (s.jump ? 0.7 : 1.0);
        int inner = s.jump ? 6 : this.cutouts.getInt();
        int outer = !s.jump && fx.land.fallHeight >= 4.0f ? Math.round((float)inner * 1.4f) : 0;
        s.inner = inner;
        s.n = Math.min(39, inner + outer);
        double turn = (double)fx.rand(1) * (Math.PI * 2);
        int base = this.color.getColor(0.5f);
        for (int i = 0; i < s.n; ++i) {
            boolean second = i >= inner;
            int k = second ? i - inner : i;
            int count = second ? outer : inner;
            s.angle[i] = turn + Math.PI * 2 * ((double)k + (second ? 0.5 : 0.0)) / (double)count;
            s.ring[i] = second ? r * 1.6 : r;
            s.height[i] = h * (second ? 1.15 : 1.0) * (0.9 + 0.2 * (double)fx.rand(10 + i));
            s.delay[i] = (second ? 0.16000001f : 0.0f) + 0.120000005f * (float)k / (float)Math.max(1, count);
            s.phase[i] = fx.rand(30 + i) * 6.28f;
            s.kind[i] = this.kind(i);
            s.color[i] = this.cutoutColor(i, count, k, base);
        }
        fx.data = s;
    }

    private int kind(int i) {
        switch (this.shapes.get()) {
            case TREES: {
                return 0;
            }
            case FLOWERS: {
                return 1;
            }
            case STARS: {
                return 2;
            }
            case HEARTS: {
                return 3;
            }
        }
        return i % 4;
    }

    private int cutoutColor(int i, int count, int k, int base) {
        switch (this.paperColors.get()) {
            case ONE: {
                return base | 0xFF000000;
            }
            case GRADIENT: {
                return Paper.hueTurn(base, (float)k / (float)Math.max(1, count), this.hsb) | 0xFF000000;
            }
        }
        return Paper.PASTEL_SET[i % Paper.PASTEL_SET.length];
    }

    private double stand(LandingFx fx, State s, int i) {
        float t = fx.styleTime() - s.delay[i];
        if (t <= 0.0f) {
            return 0.0;
        }
        if (s.jump) {
            return Math.sin(Math.PI * (double)Easing.clamp01(t / 0.45000002f)) * 1.05;
        }
        double up = Easing.outBack(Easing.clamp01(t / 0.15f), 2.2f);
        double w = (double)this.wobble.getFloat() / 100.0;
        double since = t - 0.15f;
        double sway = since > 0.0 ? w * 0.22 * Math.sin(since * 19.0 + (double)s.phase[i]) * Math.exp(-since * 3.2) : 0.0;
        double down = Easing.inOutCubic(Easing.clamp01((t - (0.85f - s.delay[i] * 0.0f)) / 0.3f));
        return (up + sway) * (1.0 - down);
    }

    private static float fade(LandingFx fx, State s) {
        return s.jump ? 1.0f - Easing.smoothstep(0.5f, 0.6f, fx.styleTime()) : 1.0f - Easing.smoothstep(1.25f, 1.6f, fx.styleTime());
    }

    @Override
    public void renderPass(LandingFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        float alpha = fx.alpha() * PopUpStyle.fade(fx, s);
        if (alpha <= 0.003f) {
            return;
        }
        Camera cam = Vfx.camera();
        int atlas = Paper.cutouts(this.texture.get());
        float light = Math.max(0.35f, fx.light);
        RenderState.translucent(true);
        for (int i = 0; i < s.n; ++i) {
            double rz;
            double ry;
            double h;
            double stand = this.stand(fx, s, i);
            double ca = Math.cos(s.angle[i]);
            double sa = Math.sin(s.angle[i]);
            double x = fx.x() + ca * s.ring[i];
            double z = fx.z() + sa * s.ring[i];
            double gy = Ground.y(fx.ground, x, z);
            if (!Ground.lastValid()) continue;
            double fx0 = -ca;
            double fz0 = -sa;
            double w = h = s.height[i];
            double rx = f.rx(x);
            float a = alpha * NearCamera.fade(cam, rx, (ry = f.ry(gy + 0.004)) + h * 0.5, rz = f.rz(z));
            if (a <= 0.003f) continue;
            double lean = (1.0 - (double)Easing.clamp01((float)stand)) * Math.PI * 0.5;
            double nx = fx0 * Math.cos(lean);
            double ny = Math.sin(lean);
            double nz = fz0 * Math.cos(lean);
            float front = (float)(0.8 + 0.2 * Math.max(0.0, nx * 0.35 + ny * 0.86 + nz * 0.37));
            float back = (float)(0.8 + 0.2 * Math.max(0.0, -nx * 0.35 - ny * 0.86 - nz * 0.37));
            int col = s.color[i];
            int faceFront = ColorUtil.mulAlpha(ColorUtil.shade(col, front * light) | 0xFF000000, a);
            if (fx.lod) {
                Paper.popup(atlas, s.kind[i], rx, ry, rz, fx0, fz0, w, h, stand, faceFront);
                continue;
            }
            int faceBack = ColorUtil.mulAlpha(ColorUtil.shade(col, back * light) | 0xFF000000, a);
            int edge = ColorUtil.mulAlpha(ColorUtil.shade(-1, Math.max(front, back) * light) | 0xFF000000, a);
            double ox = nx * 0.008;
            double oy = ny * 0.008;
            double oz = nz * 0.008;
            Paper.popup(atlas, s.kind[i], rx - ox, ry - oy, rz - oz, fx0, fz0, w, h, stand, faceBack);
            Paper.popup(atlas, s.kind[i], rx - ox * 0.5, ry - oy * 0.5, rz - oz * 0.5, fx0, fz0, w * 1.07, h * 1.07, stand, edge);
            Paper.popup(atlas, s.kind[i], rx, ry, rz, fx0, fz0, w, h, stand, faceFront);
        }
        RenderState.translucent(false);
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.styleTime();
        int up = 0;
        for (int i = 0; i < s.n; ++i) {
            if (!(this.stand(fx, s, i) > 0.8)) continue;
            ++up;
        }
        String phase = s.jump ? (t < 0.6f ? "popping up and straight down" : "gone") : (t < 0.35000002f ? "popping up" : (t < 0.85f ? "wobbling" : (t < 1.25f ? "folding down" : (t < 1.6f ? "fading" : "gone"))));
        return String.format(Locale.ROOT, "%s; %d cutouts (%d in a second ring), %d upright, %s, %s, ring %.2f, wobble %.0f%%, texture %s; fall %.1f (x%.2f)%s; %s, light %.2f", phase, s.n, s.n - s.inner, up, this.shapes.get().displayName(), this.paperColors.get().displayName(), s.ring[0], Float.valueOf(this.wobble.getFloat()), this.texture.get() ? "on" : "off", Float.valueOf(fx.land.fallHeight), Float.valueOf(fx.land.fallScale), s.jump ? ", a jump" : "", fx.lod ? "far" : "near", Float.valueOf(fx.light));
    }

    private static final class State {
        boolean jump;
        int n;
        int inner;
        final double[] angle = new double[39];
        final double[] ring = new double[39];
        final double[] height = new double[39];
        final float[] delay = new float[39];
        final float[] phase = new float[39];
        final int[] kind = new int[39];
        final int[] color = new int[39];

        private State() {
        }
    }

    public static enum Shapes implements Displayable
    {
        MIXED("Mixed", "Trees, flowers, stars and hearts in turn"),
        TREES("Trees", "Little fir trees"),
        FLOWERS("Flowers", "Little flowers"),
        STARS("Stars", "Stars"),
        HEARTS("Hearts", "Hearts");

        private final String displayName;
        private final String description;

        private Shapes(String displayName, String description) {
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

    public static enum PaperColors implements Displayable
    {
        PASTEL("Pastel set", "Each cutout a different pastel"),
        ONE("One color", "All in the Paper color"),
        GRADIENT("Gradient around the ring", "The Paper color, its hue turning round the ring");

        private final String displayName;
        private final String description;

        private PaperColors(String displayName, String description) {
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


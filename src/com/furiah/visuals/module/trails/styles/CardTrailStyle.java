/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.kit.Cards;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class CardTrailStyle
extends TrailStyleBase {
    private static final int MAX_CARDS = 96;
    private static final float PEEL = 0.28f;
    private static final float EXIT = 0.6f;
    private static final float FLIP_SECONDS = 1.2f;
    private static final int EMBER = -24512;
    private static final float RIM = 0.2f;
    public final ColorSetting symbolColor;
    public final ColorSetting foilTint;
    public final ModeSetting<Cards.Foil> foil;
    public final SliderSetting spacing;
    public final BooleanSetting flip;
    public final ModeSetting<Cards.Design> design;
    public final ModeSetting<Cards.Symbols> symbols;
    public final ModeSetting<Exit> exit;
    private final Rng rng = new Rng();
    private final Cards.Card[] drawn = new Cards.Card[96];
    private final int[] drawnIndex = new int[96];

    public CardTrailStyle(TrailsModule module) {
        super(module, TrailStyle.CARD_TRAIL, CardTrailStyle.spec().color("Card", -12903590).signature(-14996902).size(0.15, 0.6, 0.34, 0.01).length(2.4).anchor(TrailAnchor.BACK, false));
        this.symbolColor = this.signatureColor("symbols", "Symbols", "The line art on the faces and the backs.", -1185802, -1);
        this.foil = (ModeSetting)this.setting(new ModeSetting<Cards.Foil>("card_trail.foil", "Foil", "The borders' metal leaf: Gold, Silver, Rose gold, or Custom (the Foil Tint).", Cards.Foil.class, Cards.Foil.GOLD).style(ModeSetting.Style.CHIPS).keywords("foil", "gold", "silver", "rose gold", "material", "metal"));
        this.foil.group("Colors");
        this.foilTint = (ColorSetting)this.setting(new ColorSetting("card_trail.foilTint", "Foil Tint", "The foil's color with Custom.", ColorSetting.Mode.STATIC, -1851025, -597080, 1.0).secondary().visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CardTrailStyle.this.foil.get() == Cards.Foil.CUSTOM;
            }
        }));
        this.foilTint.group("Colors");
        this.signature(this.foilTint, -1851025);
        this.doesNotApply(this.density, this.glow);
        this.spacing = this.setting(new SliderSetting("card_trail.spacing", "Spacing", "How far you travel between two cards.", 1.0, 4.0, 2.0, 0.25).unit(" blocks"));
        this.flip = this.setting(new BooleanSetting("card_trail.flip", "Flip", "The cards turn over and over, their backs and faces coming round in turn.", true));
        this.design = this.setting(new ModeSetting<Cards.Design>("card_trail.design", "Card Design", "The frames on the faces and the pattern on the backs.", Cards.Design.class, Cards.Design.CELESTIAL).style(ModeSetting.Style.CHIPS));
        this.symbols = this.setting(new ModeSetting<Cards.Symbols>("card_trail.symbolSet", "Symbols", "Which symbols the faces show.", Cards.Symbols.class, Cards.Symbols.SKY).style(ModeSetting.Style.CHIPS));
        this.exit = this.setting(new ModeSetting<Exit>("card_trail.exit", "Exit", "How each card leaves.", Exit.class, Exit.BURN).style(ModeSetting.Style.CHIPS));
        for (int k = 0; k < 96; ++k) {
            this.drawn[k] = new Cards.Card();
        }
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.spacing);
    }

    @Override
    protected TrailStyleBase.Store newStore() {
        return new Deck();
    }

    @Override
    public int passes() {
        return FxPass.SOLID.bit() | FxPass.GLOW.bit();
    }

    @Override
    public void renderPass(PlayerTrail p, TrailFrame f, FxPass pass) {
        if (p.ghost || !this.spawnPass(pass)) {
            return;
        }
        int due = this.piecesDue(p, 1.0 / (double)this.spacing.getFloat(), 2);
        if (due == 0) {
            return;
        }
        Deck d = (Deck)this.store(f);
        double yawR = Math.toRadians(p.pose.bodyYaw);
        float fx = (float)(-Math.sin(yawR));
        float fz = (float)Math.cos(yawR);
        int[] set = this.symbols.get().set;
        float life = this.lengthNow(p.speed);
        for (int i = 0; i < due && !this.module.piecesFull(f); ++i) {
            this.rng.seed((int)(f.now * 3803.0) + i * 151 + p.entityId * 17);
            double x = p.headX - (double)fx * 0.15;
            double y = p.headY + 0.05;
            double z = p.headZ - (double)fz * 0.15;
            if (f.nearFade(x, y, z) < 0.3f) continue;
            int k = d.add();
            d.x[k] = x;
            d.y[k] = y;
            d.z[k] = z;
            float side = this.rng.signed() * 0.35f;
            d.vx[k] = -fx * (1.3f + this.rng.next() * 0.5f) + fz * side;
            d.vz[k] = -fz * (1.3f + this.rng.next() * 0.5f) - fx * side;
            d.vy[k] = 0.45f + this.rng.next() * 0.35f;
            d.born[k] = d.clock;
            d.life[k] = life * (0.85f + this.rng.next() * 0.3f);
            d.half[k] = this.size.getFloat() * 0.5f * p.widthScale;
            d.alpha[k] = this.opacity.getFloat() / 100.0f * p.alpha;
            d.yaw[k] = (float)(yawR + (this.rng.next() < 0.5f ? 0.5 : -0.5) * Math.PI + (double)this.rng.signed() * 0.4);
            d.spin[k] = this.rng.signed() * 0.45f;
            d.flipAt[k] = this.rng.next();
            d.bob[k] = this.rng.next() * 6.283f;
            d.tumble[k] = this.rng.signed();
            d.symbol[k] = set[d.dealt++ % set.length];
            d.tint[k] = this.tint;
            d.far[k] = p.reduced;
            d.burst[k] = false;
        }
    }

    private static float exitOf(Deck d, int i) {
        float age = d.clock - d.born[i];
        return Easing.clamp01((age - (d.life[i] - 0.6f)) / 0.6f);
    }

    private int layout(TrailFrame f, Deck d, Camera cam) {
        int m = 0;
        Exit how = this.exit.get();
        for (int i = 0; i < d.n && m < 96; ++i) {
            float age = d.clock - d.born[i];
            float e = CardTrailStyle.exitOf(d, i);
            boolean far = d.far[i];
            float peel = Easing.outCubic(Easing.clamp01(age / 0.28f));
            double x = d.x[i];
            double y = d.y[i] + Math.sin(age * 2.2f + d.bob[i]) * 0.035 * (double)peel;
            double z = d.z[i];
            double half = (double)d.half[i] * (0.4 + 0.6 * (double)peel);
            float a = d.alpha[i] * Easing.clamp01(age / 0.08f) * f.nearFade(x, y, z) * f.fog(x, y, z);
            double tilt = 0.0;
            if (far || how == Exit.BURN && !Cards.burnWorks()) {
                a *= 1.0f - e;
            } else if (how == Exit.SPARKLE) {
                half *= 1.0 - 0.75 * (double)Easing.inCubic(e);
                a *= 1.0f - Easing.smoothstep(0.6f, 1.0f, e);
            } else if (how == Exit.FALL) {
                double drop = 1.4 * (double)e * (double)e;
                y -= drop;
                tilt = (double)(d.tumble[i] * e) * 2.2;
                a *= 1.0f - e;
            }
            if (a <= 0.01f || half <= 1.0E-4) continue;
            double turn = d.yaw[i];
            if (this.flip.get() && !far) {
                turn += (double)(age / 1.2f + d.flipAt[i]) * Math.PI;
            }
            double nx = Math.cos(turn);
            double nz = Math.sin(turn);
            Cards.Card c = this.drawn[m];
            double ct = Math.cos(tilt);
            double st = Math.sin(tilt);
            double rx0 = -nz;
            double rz0 = nx;
            c.ux = rx0 * st;
            c.uy = ct;
            c.uz = rz0 * st;
            c.nx = nx;
            c.ny = 0.0;
            c.nz = nz;
            c.rx = c.uy * c.nz - c.uz * c.ny;
            c.ry = c.uz * c.nx - c.ux * c.nz;
            c.rz = c.ux * c.ny - c.uy * c.nx;
            c.x = x - f.viewX;
            c.y = y - f.viewY;
            c.z = z - f.viewZ;
            c.half = half;
            c.alpha = a;
            c.symbol = d.symbol[i];
            c.uncut();
            this.drawnIndex[m] = i;
            ++m;
        }
        return m;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPiecesPass(TrailFrame f, FxPass pass) {
        boolean burning;
        Deck d = (Deck)f.store(this.type);
        if (d == null || d.n == 0) {
            return;
        }
        Camera cam = Vfx.camera();
        int m = this.layout(f, d, cam);
        if (m == 0) {
            return;
        }
        boolean bl = burning = this.exit.get() == Exit.BURN && Cards.burnWorks();
        if (pass == FxPass.GLOW) {
            this.glow(f, d, m, cam, burning);
            return;
        }
        if (burning) {
            for (int k = 0; k < m; ++k) {
                int i = this.drawnIndex[k];
                float e = CardTrailStyle.exitOf(d, i);
                if (!(e > 0.0f) || d.far[i]) continue;
                Cards.burnHoles(this.drawn[k], e, i % 4, cam);
            }
        }
        MeshBatch.begin(Material.CUSTOM, Finish.SATIN, this.matLight, 0.2f + 0.3f * this.night, -1, true, true);
        try {
            int body = this.color.getColor(0.5f);
            for (int k = 0; k < m; ++k) {
                int i = this.drawnIndex[k];
                Cards.body(this.drawn[k], Cards.withAlpha(d.tint[i] != 0 ? d.tint[i] : body, this.drawn[k].alpha));
            }
        }
        finally {
            MeshBatch.end();
        }
        Cards.Foil fl = this.foil.get();
        MeshBatch.begin(fl.material, Finish.METALLIC, this.matLight, 0.2f, -1, true, true);
        try {
            int tintCol = fl == Cards.Foil.CUSTOM ? this.foilTint.getColor(0.5f) : -1;
            for (int k = 0; k < m; ++k) {
                int i = this.drawnIndex[k];
                double sweep = ((double)(d.clock - d.born[i]) * 0.7 + (double)d.flipAt[i]) % 2.2 * 1.8 - 0.4;
                Cards.foil(this.drawn[k], Cards.withAlpha(tintCol, this.drawn[k].alpha), sweep, true);
            }
        }
        finally {
            MeshBatch.end();
        }
        int ink = ColorUtil.shade(this.symbolColor.getColor(0.5f), Math.max(0.45f, this.matLight)) | 0xFF000000;
        RenderState.decal(true);
        RenderState.translucent(false);
        try {
            Cards.art(this.drawn, m, this.design.get().ordinal(), ink, 0.9f);
        }
        finally {
            RenderState.decal(false);
            RenderState.translucent(true);
        }
    }

    private void glow(TrailFrame f, Deck d, int m, Camera cam, boolean burning) {
        Exit how = this.exit.get();
        for (int k = 0; k < m; ++k) {
            int i = this.drawnIndex[k];
            float e = CardTrailStyle.exitOf(d, i);
            if (e <= 0.0f || d.far[i]) continue;
            Cards.Card c = this.drawn[k];
            if (how == Exit.BURN && burning) {
                Cards.burnEdge(c, e, 0.07f, i % 4, -24512, c.alpha, cam);
                continue;
            }
            if (how != Exit.SPARKLE && (how != Exit.BURN || burning) || d.burst[i]) continue;
            d.burst[i] = true;
            this.sparkles(f, d, i);
        }
        FxParticles pool = f.piecesIfAny(this.type);
        if (pool != null) {
            pool.render(f.viewX, f.viewY, f.viewZ);
        }
    }

    private void sparkles(TrailFrame f, Deck d, int i) {
        FxParticles pool = f.pieces(this.type);
        Cards.Foil fl = this.foil.get();
        int col = fl == Cards.Foil.CUSTOM ? this.foilTint.getColor(0.5f) : fl.material.swatch();
        for (int s = 0; s < 7 && !this.module.piecesFull(f); ++s) {
            this.rng.seed(i * 97 + s * 13 + d.dealt);
            pool.spawn(s % 3 == 0 ? 5 : 1, d.x[i] + (double)(this.rng.signed() * d.half[i]), d.y[i] + (double)(this.rng.signed() * d.half[i]) * 1.5, d.z[i] + (double)(this.rng.signed() * d.half[i]), this.rng.signed() * 0.6f, 0.2f + this.rng.next() * 0.6f, this.rng.signed() * 0.6f, 0.45f + this.rng.next() * 0.3f, 0.03f + this.rng.next() * 0.025f).drag(1.5f).color(col).alpha(d.alpha[i]).end(0.01f);
        }
    }

    @Override
    public String stateForTest() {
        return String.format(Locale.ROOT, "spacing %.2f, flip %s, %s, %s, %s foil, exit %s (burn %s)", Float.valueOf(this.spacing.getFloat()), this.flip.get() ? "on" : "off", this.design.get().displayName(), this.symbols.get().displayName(), this.foil.get().displayName(), this.exit.get().displayName(), Cards.burnWorks() ? "with holes" : "as a fade");
    }

    static final class Deck
    implements TrailStyleBase.Store {
        final double[] x = new double[96];
        final double[] y = new double[96];
        final double[] z = new double[96];
        final float[] vx = new float[96];
        final float[] vy = new float[96];
        final float[] vz = new float[96];
        final float[] born = new float[96];
        final float[] life = new float[96];
        final float[] half = new float[96];
        final float[] alpha = new float[96];
        final float[] yaw = new float[96];
        final float[] spin = new float[96];
        final float[] flipAt = new float[96];
        final float[] bob = new float[96];
        final float[] tumble = new float[96];
        final int[] symbol = new int[96];
        final int[] tint = new int[96];
        final boolean[] far = new boolean[96];
        final boolean[] burst = new boolean[96];
        int n;
        int dealt;
        float clock;

        Deck() {
        }

        int add() {
            if (this.n < 96) {
                return this.n++;
            }
            int oldest = 0;
            for (int i = 1; i < this.n; ++i) {
                if (!(this.born[i] < this.born[oldest])) continue;
                oldest = i;
            }
            return oldest;
        }

        @Override
        public void update(float dt) {
            this.clock += dt;
            if (dt <= 0.0f) {
                return;
            }
            float damp = (float)Math.exp(-2.4 * (double)dt);
            int w = 0;
            for (int i = 0; i < this.n; ++i) {
                float age = this.clock - this.born[i];
                if (age >= this.life[i]) continue;
                int n = i;
                this.vx[n] = this.vx[n] * damp;
                int n2 = i;
                this.vz[n2] = this.vz[n2] * damp;
                int n3 = i;
                this.vy[n3] = this.vy[n3] * damp;
                int n4 = i;
                this.x[n4] = this.x[n4] + (double)(this.vx[i] * dt);
                int n5 = i;
                this.y[n5] = this.y[n5] + (double)(this.vy[i] * dt);
                int n6 = i;
                this.z[n6] = this.z[n6] + (double)(this.vz[i] * dt);
                int n7 = i;
                this.yaw[n7] = this.yaw[n7] + this.spin[i] * dt;
                if (w != i) {
                    this.copy(i, w);
                }
                ++w;
            }
            this.n = w;
        }

        private void copy(int a, int b) {
            this.x[b] = this.x[a];
            this.y[b] = this.y[a];
            this.z[b] = this.z[a];
            this.vx[b] = this.vx[a];
            this.vy[b] = this.vy[a];
            this.vz[b] = this.vz[a];
            this.born[b] = this.born[a];
            this.life[b] = this.life[a];
            this.half[b] = this.half[a];
            this.alpha[b] = this.alpha[a];
            this.yaw[b] = this.yaw[a];
            this.spin[b] = this.spin[a];
            this.flipAt[b] = this.flipAt[a];
            this.bob[b] = this.bob[a];
            this.tumble[b] = this.tumble[a];
            this.symbol[b] = this.symbol[a];
            this.tint[b] = this.tint[a];
            this.far[b] = this.far[a];
            this.burst[b] = this.burst[a];
        }

        @Override
        public int size() {
            return this.n;
        }

        @Override
        public void clear() {
            this.n = 0;
        }
    }

    public static enum Exit implements Displayable
    {
        BURN("Burn away", "Eaten away from its edges with a thin ember line"),
        SPARKLE("Sparkle out", "A burst of gold sparkles as it shrinks away"),
        FALL("Fall and fade", "Tumbling down as it fades");

        private final String displayName;
        private final String description;

        private Exit(String displayName, String description) {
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


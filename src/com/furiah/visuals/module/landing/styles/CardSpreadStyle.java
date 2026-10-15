/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.kit.CardArt;
import com.furiah.visuals.fx.kit.Cards;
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
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class CardSpreadStyle
extends LandingStyleBase {
    private static final float SLID = 0.3f;
    private static final float FLIPPED = 0.8f;
    private static final float HELD = 1.1f;
    private static final float END = 1.7f;
    private static final float JUMP_OUT = 0.25f;
    private static final float JUMP_IN = 0.6f;
    private static final int MAX_CARDS = 16;
    private static final double HALF = 0.17;
    private static final double RADIUS = 1.15;
    private static final float RIM = 0.14f;
    private static final float DUST_WIND = 0.3f;
    public final ColorSetting symbolColor;
    public final ModeSetting<Cards.Foil> foil;
    public final ColorSetting foilTint;
    public final SliderSetting cards;
    public final ModeSetting<Spread> spread;
    public final ModeSetting<Cards.Design> design;
    public final ModeSetting<Cards.Symbols> symbols;
    public final BooleanSetting flip;
    private final Cards.Card[] deck = new Cards.Card[16];

    public CardSpreadStyle(LandingImpactModule module) {
        super(module, LandingStyle.CARD_SPREAD, 1.7f, 2.2f, new ColorSetting("cardspread.color", "Card", "The cards' deep background.", ColorSetting.Mode.STATIC, -12903590, -14996902, 1.0));
        this.signature(this.color, -12903590);
        this.symbolColor = this.setting(new ColorSetting("cardspread.symbols", "Symbols", "The line art on the faces and the backs.", ColorSetting.Mode.STATIC, -1185802, -1, 1.0).secondary());
        this.signature(this.symbolColor, -1185802);
        this.foil = (ModeSetting)this.setting(new ModeSetting<Cards.Foil>("cardspread.material", "Foil", "The borders' metal leaf: Gold, Silver, Rose gold, or Custom (the Foil Tint).", Cards.Foil.class, Cards.Foil.GOLD).style(ModeSetting.Style.CHIPS).keywords("foil", "gold", "silver", "rose gold", "material", "metal"));
        this.foilTint = (ColorSetting)this.setting(new ColorSetting("cardspread.foilTint", "Foil Tint", "The foil's color with Custom.", ColorSetting.Mode.STATIC, -1851025, -597080, 1.0).secondary().visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CardSpreadStyle.this.foil.get() == Cards.Foil.CUSTOM;
            }
        }));
        this.signature(this.foilTint, -1851025);
        this.cards = this.look(this.setting(new SliderSetting("cardspread.cards", "Cards", "How many cards are dealt.", 4.0, 12.0, 8.0, 1.0)));
        this.spread = this.setting(new ModeSetting<Spread>("cardspread.spread", "Spread", "How the cards are laid out.", Spread.class, Spread.CIRCLE).style(ModeSetting.Style.CHIPS));
        this.design = this.setting(new ModeSetting<Cards.Design>("cardspread.design", "Card Design", "The frames on the faces and the pattern on the backs.", Cards.Design.class, Cards.Design.CELESTIAL).style(ModeSetting.Style.CHIPS));
        this.symbols = this.setting(new ModeSetting<Cards.Symbols>("cardspread.symbolSet", "Symbols", "Which symbols the faces show.", Cards.Symbols.class, Cards.Symbols.SKY).style(ModeSetting.Style.CHIPS));
        this.flip = this.setting(new BooleanSetting("cardspread.flip", "Flip", "The cards turn face up in a wave round the spread.", true));
        for (int k = 0; k < 16; ++k) {
            this.deck[k] = new Cards.Card();
        }
    }

    @Override
    public int passes(LandingFx fx) {
        return FxPass.SOLID.bit() | (fx.lod ? 0 : FxPass.GLOW.bit());
    }

    @Override
    public void start(LandingFx fx) {
        State s = new State();
        s.jump = fx.land.jump;
        s.half = 0.17 * Math.sqrt(fx.size) * (s.jump ? 0.8 : 1.0);
        int n = this.cards.getInt() + (s.jump ? 0 : Math.round(Math.max(0.0f, fx.land.fallScale - 1.0f) * 4.0f));
        if (fx.lod) {
            n = Math.max(4, n / 2);
        }
        s.n = Math.max(2, Math.min(16, n));
        double r = 1.15 * (double)fx.size * (s.jump ? 0.55 : 1.0);
        double yaw = Math.toRadians(fx.land.yaw);
        double fwdX = -Math.sin(yaw);
        double fwdZ = Math.cos(yaw);
        double facing = Math.atan2(fwdZ, fwdX);
        double turn = (double)fx.rand(1) * (Math.PI * 2);
        int[] set = this.symbols.get().set;
        Spread sp = this.spread.get();
        for (int k = 0; k < s.n; ++k) {
            double dist;
            double ang;
            if (sp == Spread.ARC) {
                ang = facing - 1.5707963267948966 + Math.PI * ((double)k + 0.5) / (double)s.n;
                dist = r;
            } else if (sp == Spread.CROSS) {
                int arm = k % 4;
                int step = k / 4;
                int perArm = (s.n + 3) / 4;
                ang = facing + (double)arm * Math.PI / 2.0;
                dist = r * (0.55 + 0.75 * (double)step / (double)Math.max(1, perArm - 1 + (perArm == 1 ? 1 : 0)));
            } else {
                ang = turn + Math.PI * 2 * (double)k / (double)s.n;
                dist = r;
            }
            s.ax[k] = Math.cos(ang);
            s.az[k] = Math.sin(ang);
            s.px[k] = s.ax[k] * dist;
            s.pz[k] = s.az[k] * dist;
            s.delay[k] = (s.jump ? 0.05f : 0.09f) * (float)k / (float)Math.max(1, s.n - 1);
            s.spinIn[k] = fx.srand(20 + k) * 1.6f;
            s.symbol[k] = set[k % set.length];
        }
        fx.data = s;
    }

    private static float slid(LandingFx fx, State s, int k) {
        float t = fx.styleTime() - s.delay[k];
        float out = Easing.outCubic(Easing.clamp01(t / (s.jump ? 0.25f : 0.21000001f)));
        if (s.jump) {
            out *= 1.0f - Easing.inCubic(Easing.clamp01((fx.styleTime() - 0.25f - 0.08f) / 0.27000004f));
        }
        return out;
    }

    private float flipped(LandingFx fx, State s, int k) {
        if (s.jump || !this.flip.get()) {
            return 0.0f;
        }
        float at = 0.3f + 0.34f * (float)k / (float)Math.max(1, s.n - 1);
        return Easing.inOutCubic(Easing.clamp01((fx.styleTime() - at) / 0.16f));
    }

    private static float sunk(LandingFx fx, State s) {
        return s.jump ? 0.0f : Easing.clamp01((fx.styleTime() - 1.1f) / 0.6f);
    }

    private int layout(LandingFx fx, FxFrame f, State s, Camera cam) {
        float sink = CardSpreadStyle.sunk(fx, s);
        for (int k = 0; k < s.n; ++k) {
            double uz0;
            Cards.Card c = this.deck[k];
            float out = CardSpreadStyle.slid(fx, s, k);
            if (out <= 0.0f) {
                c.half = 0.0;
                continue;
            }
            double x = fx.x() + s.px[k] * (double)out;
            double z = fx.z() + s.pz[k] * (double)out;
            double spin = (double)s.spinIn[k] * (1.0 - (double)out);
            double ux0 = s.ax[k] * Math.cos(spin) - s.az[k] * Math.sin(spin);
            double sx = uz0 = s.ax[k] * Math.sin(spin) + s.az[k] * Math.cos(spin);
            double sz = -ux0;
            double phi = Math.PI * (double)this.flipped(fx, s, k);
            double cp = Math.cos(phi);
            double sp = Math.sin(phi);
            c.nx = sx * sp;
            c.ny = -cp;
            c.nz = sz * sp;
            c.ux = ux0;
            c.uy = 0.0;
            c.uz = uz0;
            c.rx = c.uy * c.nz - c.uz * c.ny;
            c.ry = c.uz * c.nx - c.ux * c.nz;
            c.rz = c.ux * c.ny - c.uy * c.nx;
            double ground = Ground.y(fx.ground, x, z);
            boolean on = Ground.lastValid();
            double lift = s.half * 1.05 * sp + s.half * 0.05;
            double down = (double)Easing.inCubic(sink) * s.half * 0.6;
            c.x = f.rx(x);
            c.y = f.ry(ground + lift - down);
            c.z = f.rz(z);
            c.half = s.half * (0.55 + 0.45 * (double)out);
            c.alpha = fx.alpha() * (on ? 1.0f : 0.0f) * (1.0f - Easing.smoothstep(0.35f, 1.0f, sink)) * NearCamera.fade(cam, c.x, c.y, c.z);
            c.symbol = s.symbol[k];
            c.uncut();
        }
        return s.n;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPass(LandingFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        Camera cam = Vfx.camera();
        int n = this.layout(fx, f, s, cam);
        if (pass == FxPass.GLOW) {
            this.glow(fx, f, s, n);
            return;
        }
        MeshBatch.begin(Material.CUSTOM, Finish.SATIN, fx.light, 0.14f, -1, true, true);
        int body = this.color.getColor(0.5f);
        for (int k = 0; k < n; ++k) {
            Cards.body(this.deck[k], Cards.withAlpha(body, this.deck[k].alpha));
        }
        MeshBatch.end();
        Cards.Foil fl = this.foil.get();
        MeshBatch.begin(fl.material, Finish.METALLIC, fx.light, 0.14f, -1, true, true);
        int tint = fl == Cards.Foil.CUSTOM ? this.foilTint.getColor(0.5f) : -1;
        for (int k = 0; k < n; ++k) {
            double sweep = (double)(fx.styleTime() - (0.3f + 0.34f * (float)k / (float)Math.max(1, s.n - 1))) * 6.0 - 0.4;
            Cards.foil(this.deck[k], Cards.withAlpha(tint, this.deck[k].alpha), sweep, true);
        }
        MeshBatch.end();
        int ink = ColorUtil.shade(this.symbolColor.getColor(0.5f), Math.max(0.45f, fx.light)) | 0xFF000000;
        RenderState.decal(true);
        RenderState.translucent(false);
        try {
            Cards.art(this.deck, n, this.design.get().ordinal(), ink, 0.9f);
        }
        finally {
            RenderState.decal(false);
            RenderState.translucent(true);
        }
        this.dust(fx, s);
    }

    private void dust(LandingFx fx, State s) {
        if (s.dusted || s.jump || fx.lod || CardSpreadStyle.sunk(fx, s) <= 0.0f) {
            return;
        }
        s.dusted = true;
        int col = this.foil.get() == Cards.Foil.CUSTOM ? this.foilTint.getColor(0.5f) : this.foil.get().material.swatch();
        int per = Math.max(2, fx.count(5.0f));
        for (int k = 0; k < s.n; ++k) {
            for (int i = 0; i < per; ++i) {
                double x = fx.x() + s.px[k] + ((double)fx.rand(300 + k * 13 + i) - 0.5) * s.half * 2.0;
                double z = fx.z() + s.pz[k] + ((double)fx.rand(400 + k * 13 + i) - 0.5) * s.half * 2.0;
                double y = Ground.y(fx.ground, x, z) + 0.05;
                fx.particles.spawn(i % 3 == 0 ? 5 : 1, x, y, z, (fx.rand(500 + k * 13 + i) - 0.5f) * 0.3f, 0.5f + fx.rand(600 + k * 13 + i) * 0.7f, (fx.rand(700 + k * 13 + i) - 0.5f) * 0.3f, fx.seconds(0.7f + fx.rand(800 + i) * 0.4f), (0.035f + fx.rand(900 + i) * 0.03f) * (float)Math.sqrt(fx.size)).drag(1.5f).color(col).alpha(fx.alpha()).end(0.01f).wind(0.3f);
            }
        }
    }

    private void glow(LandingFx fx, FxFrame f, State s, int n) {
        int col = this.foil.get() == Cards.Foil.CUSTOM ? this.foilTint.getColor(0.5f) : this.foil.get().material.swatch();
        for (int k = 0; k < n; ++k) {
            Cards.Card c = this.deck[k];
            float fl = this.flipped(fx, s, k);
            float k2 = (float)Math.sin(Math.PI * (double)fl) * c.alpha;
            if (k2 <= 0.01f || c.half <= 1.0E-4) continue;
            Vfx.sprite(Textures.GLOW, c.x, c.y + c.half * 0.3, c.z, c.half * 3.5, 0.0f, CardSpreadStyle.alpha(col, 0.35f * k2));
        }
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.styleTime();
        int up = 0;
        for (int k = 0; k < s.n; ++k) {
            up += this.flipped(fx, s, k) >= 1.0f ? 1 : 0;
        }
        String phase = s.jump ? (t < 0.25f ? "sliding out" : (t < 0.6f ? "sliding back in" : "gone")) : (t < 0.3f ? "sliding out" : (t < 0.8f ? "the flip wave" : (t < 1.1f ? "holding" : (t < 1.7f ? "sinking into gold dust" : "gone"))));
        return String.format(Locale.ROOT, "%s; %d cards (%s), %d face up, %s, %s, %s, %s; fall %.1f (x%.2f)%s; %s, light %.2f", phase, s.n, this.spread.get().displayName(), up, this.design.get().displayName(), this.symbols.get().displayName(), this.foil.get().displayName(), CardArt.stateForTest(), Float.valueOf(fx.land.fallHeight), Float.valueOf(fx.land.fallScale), s.jump ? ", a jump" : "", fx.lod ? "far" : "near", Float.valueOf(fx.light));
    }

    private static final class State {
        int n;
        boolean jump;
        double half;
        final double[] px = new double[16];
        final double[] pz = new double[16];
        final double[] ax = new double[16];
        final double[] az = new double[16];
        final float[] delay = new float[16];
        final float[] spinIn = new float[16];
        final int[] symbol = new int[16];
        boolean dusted;

        private State() {
        }
    }

    public static enum Spread implements Displayable
    {
        CIRCLE("Circle", "All round the feet"),
        ARC("Arc", "A half circle in front"),
        CROSS("Cross", "Four arms");

        private final String displayName;
        private final String description;

        private Spread(String displayName, String description) {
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


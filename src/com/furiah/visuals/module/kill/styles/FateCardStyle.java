/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.CardArt;
import com.furiah.visuals.fx.kit.Cards;
import com.furiah.visuals.fx.kit.Glitch;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.look.BodyLook;
import com.furiah.visuals.render.look.LineArt;
import com.furiah.visuals.render.look.Portrait;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class FateCardStyle
extends KillStyleBase {
    private static final float RISEN = 0.3f;
    private static final float DRAWN = 0.7f;
    private static final float TURNED = 1.3f;
    private static final float FLIPPED = 1.5f;
    private static final float EXIT = 0.5f;
    private static final float PICTURE_FROM = 0.55f;
    private static final float TITLE_FROM = 0.62f;
    private static final float TITLE_TO = 0.82f;
    private static final float GOLD_FROM = 1.02f;
    private static final float GOLD_TO = 1.27f;
    private static final double WIDTH = 1.6;
    private static final double LIFT = 0.04;
    private static final float CLEAR = 0.18f;
    private static final double GA = 0.6;
    private static final double GB = 0.8;
    private static final float RIM = 0.14f;
    private static final int EMBER = -15809;
    private static final int DECK = 6;
    public final ColorSetting lines;
    public final ModeSetting<Cards.Foil> foil;
    public final ColorSetting foilTint;
    public final ModeSetting<Cards.Design> design;
    public final ModeSetting<Title> title;
    public final ModeSetting<Picture> picture;
    public final ModeSetting<Exit> exit;
    public final SliderSetting cardSize;
    private final Glitch.Plane plane = new Glitch.Plane();
    private final float[] uv = new float[4];
    private final double[] top = new double[4];

    public FateCardStyle(KillEffectsModule module) {
        super(module, KillStyle.FATE_CARD, new ColorSetting("fatecard.color", "Card", "The card's deep background.", ColorSetting.Mode.STATIC, -12903590, -14996902, 1.0));
        this.signature(this.color, -12903590);
        this.lines = this.setting(new ColorSetting("fatecard.lines", "Lines", "The portrait's line art, the title and the card's art.", ColorSetting.Mode.STATIC, -1185802, -1, 1.0).secondary());
        this.signature(this.lines, -1185802);
        this.foil = (ModeSetting)this.setting(new ModeSetting<Cards.Foil>("fatecard.material", "Foil", "The border's metal leaf: Gold, Silver, Rose gold, or Custom (the Foil Tint).", Cards.Foil.class, Cards.Foil.GOLD).style(ModeSetting.Style.CHIPS).keywords("foil", "gold", "silver", "rose gold", "material", "metal"));
        this.foilTint = (ColorSetting)this.setting(new ColorSetting("fatecard.foilTint", "Foil Tint", "The foil's color with Custom.", ColorSetting.Mode.STATIC, -1851025, -597080, 1.0).secondary().visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return FateCardStyle.this.foil.get() == Cards.Foil.CUSTOM;
            }
        }));
        this.signature(this.foilTint, -1851025);
        this.design = this.setting(new ModeSetting<Cards.Design>("fatecard.design", "Card Design", "The frame on the face and the pattern on the back.", Cards.Design.class, Cards.Design.CELESTIAL).style(ModeSetting.Style.CHIPS));
        this.title = this.setting(new ModeSetting<Title>("fatecard.title", "Title", "Along the bottom of the face: the victim's name, the kill's number in Roman numerals, or nothing.", Title.class, Title.NAME).style(ModeSetting.Style.CHIPS));
        this.picture = this.setting(new ModeSetting<Picture>("fatecard.portrait", "Portrait", "The body on the card: in fine line art, or in full color.", Picture.class, Picture.LINE_ART).style(ModeSetting.Style.CHIPS));
        this.exit = this.setting(new ModeSetting<Exit>("fatecard.exit", "Exit", "How the card goes: burning away from its edges, flying up and shrinking, or shuffled into a deck.", Exit.class, Exit.BURN).style(ModeSetting.Style.CHIPS));
        this.cardSize = this.look(this.setting(new SliderSetting("fatecard.size", "Card Size", "How big the card is.", 50.0, 150.0, 100.0, 5.0).unit("%")));
    }

    @Override
    public float seconds(KillFx fx) {
        return 2.0f;
    }

    @Override
    public int passes(KillFx fx) {
        return FxPass.SOLID.bit() | FxPass.GLOW.bit();
    }

    @Override
    public void start(KillFx fx) {
        State s = new State();
        switch (this.title.get()) {
            case NAME: {
                s.title = fx.ctx.victimName == null ? "" : fx.ctx.victimName.trim();
                break;
            }
            case NUMERAL: {
                s.title = FateCardStyle.roman(this.module.getKillCount() + 1);
                break;
            }
            default: {
                s.title = "";
            }
        }
        FateCardStyle.aim(s, -fx.ctx.dirX, -fx.ctx.dirZ);
        s.width = 1.6 * (double)this.cardSize.getFloat() / 100.0 * (double)fx.size;
        s.cx = fx.ctx.feetX + s.nX * 0.6;
        s.cz = fx.ctx.feetZ + s.nZ * 0.6;
        s.cy = fx.ctx.groundY + s.width * 0.75 + 0.04;
        fx.data = s;
    }

    private static void aim(State s, double dx, double dz) {
        double l = Math.sqrt(dx * dx + dz * dz);
        if (l < 1.0E-4) {
            if (s.nX == 0.0 && s.nZ == 0.0) {
                s.nZ = 1.0;
                s.rX = 1.0;
            }
            return;
        }
        s.nX = dx / l;
        s.rX = s.nZ = dz / l;
        s.rZ = -s.nX;
    }

    private static void place(KillFx fx, FxFrame f, State s, Camera cam) {
        s.placed = true;
        double dx = f.viewX + cam.posX - fx.ctx.feetX;
        double dz = f.viewZ + cam.posZ - fx.ctx.feetZ;
        FateCardStyle.aim(s, dx, dz);
        double dist = Math.max(0.4, Math.min(0.75, Math.sqrt(dx * dx + dz * dz) - 1.8));
        s.cx = fx.ctx.feetX + s.nX * dist;
        s.cz = fx.ctx.feetZ + s.nZ * dist;
    }

    private static void capture(KillFx fx, State s) {
        s.tried = true;
        if (!Portrait.available()) {
            return;
        }
        long t0 = System.nanoTime();
        BodyProxy.Look look = new BodyProxy.Look();
        look.reset();
        look.armor = fx.look.armor;
        look.heldItem = fx.look.heldItem;
        look.cape = fx.look.cape;
        float yaw = (float)Math.toDegrees(Math.atan2(-s.nX, s.nZ));
        s.picture = Portrait.capture(fx.ctx.body, fx.rest, look, fx.ctx.feetX, fx.ctx.feetY, fx.ctx.feetZ, yaw);
        s.pictureMillis = (float)(System.nanoTime() - t0) / 1000000.0f;
        RenderState.translucent(true);
    }

    @Override
    public void update(KillFx fx, float dt) {
        State s = (State)fx.data;
        if (s == null || !s.placed) {
            return;
        }
        if (!s.sparked && fx.t > 0.03f) {
            s.sparked = true;
            int col = this.foilColor();
            int n = fx.count(14.0f, false);
            for (int i = 0; i < n; ++i) {
                double u = ((double)fx.rng.next() - 0.5) * s.width;
                fx.particles.spawn(1, s.cx + s.rX * u, fx.ctx.groundY + 0.03, s.cz + s.rZ * u, (float)(s.nX * 0.4) + fx.rng.signed() * 0.6f, 1.2f + fx.rng.next() * 1.6f, (float)(s.nZ * 0.4) + fx.rng.signed() * 0.6f, 0.5f + fx.rng.next() * 0.4f, (0.035f + fx.rng.next() * 0.03f) * fx.size).gravity(6.0f).drag(1.8f).color(col).alpha(fx.alpha()).end(0.01f);
            }
        }
    }

    private int foilColor() {
        return this.foil.get() == Cards.Foil.CUSTOM ? this.foilTint.getColor(0.5f) : this.foil.get().material.swatch();
    }

    private static float exitOf(KillFx fx) {
        return fx.phase(1.5f, 2.0f);
    }

    private static float goldOf(KillFx fx) {
        return !fx.crit || fx.t < 1.02f ? -1.0f : fx.phase(1.02f, 1.27f);
    }

    private static double goldLine(double s, float gold) {
        return s * (-0.95 + 1.9 * (double)gold);
    }

    private void layout(KillFx fx, FxFrame f, State s, Camera cam) {
        Cards.Card c = s.card;
        double w = s.width;
        double half = w * 0.5;
        float rise = Easing.outBack(fx.phase(0.0f, 0.3f), 1.3f);
        double y0 = fx.ctx.groundY - w * 0.75 - 0.02;
        double cx = s.cx;
        double cy = y0 + (s.cy - y0) * (double)rise;
        double cz = s.cz;
        double phi = Math.PI * 2 * (double)Easing.inOutCubic(fx.phase(0.7f, 1.3f));
        double theta = Math.PI * (double)Easing.inOutCubic(fx.phase(1.3f, 1.5f));
        float alpha = fx.alpha();
        float e = FateCardStyle.exitOf(fx);
        Exit how = this.exit.get();
        s.deckCount = 0;
        if (e > 0.0f) {
            if (how == Exit.FLY) {
                cy += 2.6 * w / 1.6 * (double)Easing.inCubic(e);
                phi += Math.PI * 3 * (double)Easing.inQuad(e);
                half *= Math.pow(1.0 - (double)e, 1.3);
                alpha *= 1.0f - Easing.smoothstep(0.75f, 1.0f, e);
            } else if (how == Exit.SHUFFLE) {
                double[] top = this.deck(fx, f, s, e);
                float m = Easing.inOutCubic(Easing.clamp01(e / 0.45f));
                cx += (top[0] - cx) * (double)m;
                cy += (top[1] - cy) * (double)m;
                cz += (top[2] - cz) * (double)m;
                half += (top[3] - half) * (double)m;
            } else if (!Cards.burnWorks()) {
                alpha *= 1.0f - e;
            }
        }
        FateCardStyle.axes(c, s, phi, theta);
        c.x = f.rx(cx);
        c.y = f.ry(cy);
        c.z = f.rz(cz);
        c.half = half;
        c.alpha = alpha * FateCardStyle.nearFade(c, cam);
        c.symbol = 4;
        if (fx.t < 0.35000002f) {
            c.cutBelow(f.ry(fx.ctx.groundY));
        } else {
            c.uncut();
        }
    }

    private static void axes(Cards.Card c, State s, double phi, double theta) {
        double cp = Math.cos(phi);
        double sp = Math.sin(phi);
        double ct = Math.cos(theta);
        double st = Math.sin(theta);
        double n1x = s.nX * cp + s.rX * sp;
        double n1z = s.nZ * cp + s.rZ * sp;
        c.rx = s.rX * cp - s.nX * sp;
        c.ry = 0.0;
        c.rz = s.rZ * cp - s.nZ * sp;
        c.ux = n1x * st;
        c.uy = ct;
        c.uz = n1z * st;
        c.nx = n1x * ct;
        c.ny = -st;
        c.nz = n1z * ct;
    }

    private static float nearFade(Cards.Card c, Camera cam) {
        double vx = cam.posX - c.x;
        double vy = cam.posY - c.y;
        double vz = cam.posZ - c.z;
        double lx = Math.max(-c.half, Math.min(c.half, vx * c.rx + vy * c.ry + vz * c.rz));
        double ly = Math.max(-c.half * 1.5, Math.min(c.half * 1.5, vx * c.ux + vy * c.uy + vz * c.uz));
        return NearCamera.fade(cam, c.x + c.rx * lx + c.ux * ly, c.y + c.ry * lx + c.uy * ly, c.z + c.rz * lx + c.uz * ly);
    }

    private double[] deck(KillFx fx, FxFrame f, State s, float e) {
        double w = s.width;
        double dh = w * 0.13;
        float scale = Easing.outBack(Easing.clamp01(e / 0.3f), 1.4f) * (1.0f - Easing.inCubic(Easing.clamp01((e - 0.75f) / 0.25f)));
        double bx = s.cx + s.nX * w * 0.12;
        double bz = s.cz + s.nZ * w * 0.12;
        double by = fx.ctx.groundY + 0.04 + w * 0.42 - dh * 1.5 * (double)scale;
        float riffle = (float)Math.sin(Math.PI * (double)Easing.clamp01((e - 0.35f) / 0.4f));
        double rx = -s.rX;
        double rz = -s.rZ;
        s.deckCount = scale > 0.01f ? 6 : 0;
        for (int k = 0; k < s.deckCount; ++k) {
            Cards.Card d = s.deck[k];
            double a = ((double)k - 2.5) * 0.16 * (double)riffle;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            d.rx = rx * ca;
            d.ry = -sa;
            d.rz = rz * ca;
            d.ux = rx * sa;
            d.uy = ca;
            d.uz = rz * sa;
            d.nx = -s.nX;
            d.ny = 0.0;
            d.nz = -s.nZ;
            double stack = 0.006 * w * (double)k;
            double reach = dh * 1.5 * (double)scale;
            d.x = f.rx(bx + s.nX * stack + d.ux * reach);
            d.y = f.ry(by + d.uy * reach);
            d.z = f.rz(bz + s.nZ * stack + d.uz * reach);
            d.half = dh * (double)scale;
            d.alpha = fx.alpha();
            d.uncut();
        }
        double stack = 0.006 * w * 6.0;
        this.top[0] = bx + s.nX * stack;
        this.top[1] = by + dh * 1.5 * (double)scale;
        this.top[2] = bz + s.nZ * stack;
        this.top[3] = dh * (double)scale;
        return this.top;
    }

    @Override
    public void renderPass(KillFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        Camera cam = Vfx.camera();
        if (pass == FxPass.SOLID) {
            if (!s.placed) {
                FateCardStyle.place(fx, f, s, cam);
            }
            if (!s.tried && !fx.lod) {
                FateCardStyle.capture(fx, s);
            }
            this.layout(fx, f, s, cam);
            this.solid(fx, f, s, cam);
        } else if (pass == FxPass.GLOW && s.placed) {
            this.layout(fx, f, s, cam);
            this.glow(fx, f, s, cam);
        }
    }

    private void solid(KillFx fx, FxFrame f, State s, Camera cam) {
        boolean first;
        Cards.Card c = s.card;
        float drawn = Easing.inOutCubic(fx.phase(0.3f, 0.7f));
        boolean body = fx.t < 0.7f;
        boolean bl = first = drawn < 0.5f;
        if (body && first) {
            this.drawIn(fx, f, s, drawn);
        }
        float e = FateCardStyle.exitOf(fx);
        if (this.exit.get() == Exit.BURN && e > 0.0f && Cards.burnWorks()) {
            Cards.burnHoles(c, e, 0, cam);
        }
        this.meshes(fx, s, c);
        this.art(fx, s, c);
        if (body && !first) {
            this.drawIn(fx, f, s, drawn);
        }
    }

    private void meshes(KillFx fx, State s, Cards.Card c) {
        float gold = FateCardStyle.goldOf(fx);
        Cards.Foil fl = this.foil.get();
        int tint = fl == Cards.Foil.CUSTOM ? this.foilTint.getColor(0.5f) : -1;
        int body = this.color.getColor(0.5f);
        float face = 0.18f + 0.82f * Easing.smoothstep(0.42000002f, 0.7f, fx.t);
        boolean cut = c.cut;
        double ca = c.cutA;
        double cb = c.cutB;
        double cd = c.cutD;
        double sc = c.half * 2.0;
        if (gold < 1.0f) {
            if (gold >= 0.0f) {
                c.cutLine(0.6, 0.8, FateCardStyle.goldLine(sc, gold));
            }
            MeshBatch.begin(Material.CUSTOM, Finish.SATIN, fx.light, 0.14f, -1, true, true);
            if (c.half > 1.0E-4) {
                Cards.body(c, Cards.withAlpha(body, c.alpha * face));
            }
            for (int k = 0; k < s.deckCount; ++k) {
                Cards.body(s.deck[k], Cards.withAlpha(body, s.deck[k].alpha));
            }
            MeshBatch.end();
        }
        if (gold >= 0.0f && c.half > 1.0E-4) {
            if (gold < 1.0f) {
                c.cutLine(-0.6, -0.8, -FateCardStyle.goldLine(sc, gold));
            } else {
                c.uncut();
            }
            MeshBatch.begin(fl.material, Finish.METALLIC, fx.light, 0.14f, -1, true, true);
            Cards.body(c, Cards.withAlpha(tint, c.alpha));
            MeshBatch.end();
        }
        FateCardStyle.restoreCut(c, cut, ca, cb, cd);
        MeshBatch.begin(fl.material, Finish.METALLIC, fx.light, 0.14f, -1, true, true);
        double sweep = (double)fx.t * 1.4 % 1.8 - 0.4;
        if (c.half > 1.0E-4) {
            Cards.foil(c, Cards.withAlpha(tint, c.alpha), sweep, true);
        }
        for (int k = 0; k < s.deckCount; ++k) {
            Cards.foil(s.deck[k], Cards.withAlpha(tint, s.deck[k].alpha), sweep + (double)k * 0.2, true);
        }
        MeshBatch.end();
    }

    private static void restoreCut(Cards.Card c, boolean cut, double a, double b, double d) {
        if (cut) {
            c.cutLine(a, b, d);
        } else {
            c.uncut();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void art(KillFx fx, State s, Cards.Card c) {
        int d = this.design.get().ordinal();
        float gold = FateCardStyle.goldOf(fx);
        int ink = ColorUtil.shade(this.lines.getColor(0.5f), fx.light);
        int engraved = ColorUtil.shade(this.foilColor(), 0.42f * fx.light) | 0xFF000000;
        boolean cut = c.cut;
        double ca = c.cutA;
        double cb = c.cutB;
        double cd = c.cutD;
        double sc = c.half * 2.0;
        RenderState.decal(true);
        RenderState.translucent(false);
        try {
            int back;
            if (c.half > 1.0E-4) {
                if (gold < 1.0f) {
                    if (gold >= 0.0f) {
                        c.cutLine(0.6, 0.8, FateCardStyle.goldLine(sc, gold));
                    }
                    this.faceArt(fx, s, c, d, ink, false);
                }
                if (gold >= 0.0f) {
                    if (gold < 1.0f) {
                        c.cutLine(-0.6, -0.8, -FateCardStyle.goldLine(sc, gold));
                    } else {
                        c.uncut();
                    }
                    this.faceArt(fx, s, c, d, engraved, true);
                }
                FateCardStyle.restoreCut(c, cut, ca, cb, cd);
                double titleAt = 0.8 * sc * -0.5234375;
                boolean goldTitle = gold >= 0.0f && titleAt < FateCardStyle.goldLine(sc, gold);
                this.titleText(fx, s, c, goldTitle ? engraved : ink);
            }
            if ((back = CardArt.back(d)) != 0) {
                for (int k = 0; k < s.deckCount; ++k) {
                    Cards.Card dk = s.deck[k];
                    Cards.decal(dk, back, 0.0f, 0.0f, 1.0f, 1.0f, 0.0, 0.0, 1.0, 1.5, -1, Cards.withAlpha(ink, dk.alpha * 0.9f));
                }
            }
        }
        finally {
            RenderState.decal(false);
            RenderState.translucent(true);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void faceArt(KillFx fx, State s, Cards.Card c, int d, int ink, boolean gold) {
        boolean lineArt;
        float a = c.alpha;
        int back = CardArt.back(d);
        if (back != 0) {
            Cards.decal(c, back, 0.0f, 0.0f, 1.0f, 1.0f, 0.0, 0.0, 1.0, 1.5, -1, Cards.withAlpha(ink, a * 0.9f));
        }
        float in = Easing.smoothstep(0.55f, 0.7f, fx.t);
        if (s.picture < 0 || fx.lod) {
            int sym;
            int face = CardArt.face(d);
            if (face != 0) {
                Cards.decal(c, face, 0.0f, 0.0f, 1.0f, 1.0f, 0.0, 0.0, 1.0, 1.5, 1, Cards.withAlpha(ink, a));
            }
            if ((sym = CardArt.symbols()) != 0 && in > 0.003f) {
                CardArt.cell(c.symbol, this.uv);
                Cards.decal(c, sym, this.uv[0], this.uv[1], this.uv[2], this.uv[3], 0.0, 0.1640625, 0.62, 0.62, 1, Cards.withAlpha(ink, a * in));
            }
            return;
        }
        int face = CardArt.portraitFace(d);
        if (face != 0) {
            Cards.decal(c, face, 0.0f, 0.0f, 1.0f, 1.0f, 0.0, 0.0, 1.0, 1.5, 1, Cards.withAlpha(ink, a));
        }
        if (in <= 0.003f) {
            return;
        }
        boolean bl = lineArt = this.picture.get() == Picture.LINE_ART && LineArt.usable();
        int col = lineArt ? ink : (gold ? ColorUtil.shade(this.foilColor(), fx.light) | 0xFF000000 : ColorUtil.shade(-1, fx.light));
        Vfx.flush();
        if (lineArt) {
            LineArt.begin(3, 0.3f, 0.45f);
        }
        try {
            Cards.decal(c, s.picture, 0.0f, 1.0f, 1.0f, 0.0f, 0.0, 0.0517578125, 0.6640625, 0.99609375, 1, Cards.withAlpha(col, a * in));
            Vfx.flush();
        }
        finally {
            if (lineArt) {
                LineArt.end();
            }
        }
    }

    private void titleText(KillFx fx, State s, Cards.Card c, int ink) {
        float a = c.alpha * fx.phase(0.62f, 0.82f);
        if (s.title.isEmpty() || a <= 0.003f || fx.lod || s.picture < 0) {
            return;
        }
        int tex = Glitch.atlas();
        double sc = c.half * 2.0;
        double z = sc * 0.0255;
        this.plane.set(c.x + c.nx * z, c.y + c.ny * z, c.z + c.nz * z, c.rx, c.ry, c.rz, c.ux, c.uy, c.uz);
        double gh = sc * 0.1328125 * 0.4 / 0.52;
        double wide = Glitch.textWidth(s.title) * gh;
        double room = sc * 0.5859375;
        if (wide > room) {
            gh *= room / wide;
            wide = room;
        }
        this.plane.text(tex, s.title, -wide * 0.5, sc * -0.5234375 - gh * 0.26, gh, Cards.withAlpha(ink, a));
    }

    private void drawIn(KillFx fx, FxFrame f, State s, float k) {
        BodyProxy.Look look = fx.look;
        look.kind = BodyLook.SKIN;
        look.sweepTo = null;
        look.dissolve = -1.0f;
        float before = look.alpha;
        look.alpha = 1.0f - Easing.smoothstep(0.55f, 0.7f, fx.t);
        double w = s.width;
        double scale = w * 0.99609375 / (double)2.1f;
        double feet = w * -0.4462890625 + (double)0.08f * scale;
        double face = w * 0.03;
        double px = s.cx + s.nX * face;
        double pz = s.cz + s.nZ * face;
        for (int i = 0; i < 6; ++i) {
            BodyProxy.Part q = fx.rest[i];
            BodyProxy.Part p = fx.parts[i];
            p.copy(q);
            if (k <= 0.0f) continue;
            double dx = q.x - fx.ctx.feetX;
            double dy = q.y - fx.ctx.feetY;
            double dz = q.z - fx.ctx.feetZ;
            double across = dx * s.rX + dz * s.rZ;
            double tx = px + s.rX * across * scale;
            double ty = s.cy + feet + dy * scale;
            double tz = pz + s.rZ * across * scale;
            p.x = q.x + (tx - q.x) * (double)k;
            p.y = q.y + (ty - q.y) * (double)k;
            p.z = q.z + (tz - q.z) * (double)k;
            p.scale = (float)(1.0 + (scale - 1.0) * (double)k);
            p.stretch = (float)(1.0 - 0.97 * (double)k);
            p.sx = s.nX;
            p.sy = 0.0;
            p.sz = s.nZ;
            p.ox = px;
            p.oy = s.cy;
            p.oz = pz;
        }
        fx.drawBody(f);
        look.alpha = before;
        RenderState.translucent(true);
    }

    private void glow(KillFx fx, FxFrame f, State s, Camera cam) {
        float e;
        float gold;
        Cards.Card c = s.card;
        float alpha = c.alpha;
        boolean calm = FuriahsVisuals.instance.isReduceFlashing();
        int foilCol = this.foilColor();
        float out = fx.phase(0.0f, 0.06f) * (1.0f - fx.phase(0.25f, 0.5f));
        if (out > 0.01f) {
            double gy = f.ry(fx.ctx.groundY + 0.03);
            for (int i = -3; i <= 3; ++i) {
                double u = (double)i / 3.0 * s.width * 0.5;
                Vfx.sprite(Textures.GLOW, f.rx(s.cx + s.rX * u), gy, f.rz(s.cz + s.rZ * u), s.width * 0.35, 0.0f, FateCardStyle.alpha(foilCol, 0.28f * out * fx.alpha()));
            }
        }
        if (c.half <= 1.0E-4) {
            return;
        }
        double sc = c.half * 2.0;
        float pull = (float)Math.sin(Math.PI * (double)fx.phase(0.3f, 0.8f));
        if (pull > 0.01f) {
            double z = sc * 0.05;
            double y = sc * 0.0517578125;
            Vfx.sprite(Textures.GLOW, c.x + c.nx * z + c.ux * y, c.y + c.ny * z + c.uy * y, c.z + c.nz * z + c.uz * y, sc * 0.9, 0.0f, FateCardStyle.alpha(this.lines.getColor(0.5f), (calm ? 0.12f : 0.22f) * pull * alpha));
        }
        if ((gold = FateCardStyle.goldOf(fx)) >= 0.0f && gold < 1.0f) {
            double d = FateCardStyle.goldLine(sc, gold);
            double z = sc * 0.05;
            for (int i = -5; i <= 5; ++i) {
                double along = (double)i / 5.0 * sc * 0.9;
                double lx = 0.6 * d - 0.8 * along;
                double ly = 0.8 * d + 0.6 * along;
                if (Math.abs(lx) > sc * 0.5 || Math.abs(ly) > sc * 0.75) continue;
                Vfx.sprite(Textures.GLOW, c.x + c.rx * lx + c.ux * ly + c.nx * z, c.y + c.ry * lx + c.uy * ly + c.ny * z, c.z + c.rz * lx + c.uz * ly + c.nz * z, sc * 0.16, 0.0f, FateCardStyle.core(foilCol, (calm ? 0.25f : 0.55f) * alpha));
            }
        }
        if ((e = FateCardStyle.exitOf(fx)) <= 0.0f) {
            return;
        }
        Exit how = this.exit.get();
        if (how == Exit.BURN && Cards.burnWorks()) {
            Cards.burnEdge(c, e, 0.07f, 0, -15809, alpha, cam);
        } else if (how != Exit.SHUFFLE || e > 0.7f) {
            Cards.Card at = how == Exit.SHUFFLE && s.deckCount > 0 ? s.deck[s.deckCount - 1] : c;
            float k = (float)Math.sin(Math.PI * (double)(how == Exit.SHUFFLE ? Easing.clamp01((e - 0.7f) / 0.3f) : e)) * fx.alpha();
            double r0 = Math.max(at.half, s.width * 0.08);
            for (int i = 0; i < 8; ++i) {
                double a = (double)i * 0.785 + (double)e * 4.0 + (double)fx.seed;
                double r = r0 * (1.2 + 0.6 * (double)e + 0.25 * Math.sin((double)i * 2.3 + (double)e * 9.0));
                double x = at.x + (at.rx * Math.cos(a) + at.ux * Math.sin(a) * 1.4) * r;
                double y = at.y + (at.ry * Math.cos(a) + at.uy * Math.sin(a) * 1.4) * r;
                double z = at.z + (at.rz * Math.cos(a) + at.uz * Math.sin(a) * 1.4) * r;
                Vfx.sprite(Textures.SPARK, x, y, z, s.width * 0.06, 0.0f, FateCardStyle.core(foilCol, 0.8f * k));
            }
        }
    }

    @Override
    public String stateForTest(KillFx fx) {
        String phase;
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.t;
        String string = t < 0.3f ? "rising" : (t < 0.7f ? "drawing the body in" : (t < 1.3f ? "turning" : (phase = t < 1.5f ? "flipping" : this.exit.get().displayName().toLowerCase(Locale.ROOT))));
        String pic = fx.lod ? "the symbol (far)" : (!s.tried ? "not yet" : (s.picture < 0 ? "the symbol (no portrait)" : (this.picture.get() == Picture.LINE_ART ? "line art (" + LineArt.stateForTest() + ")" : "full color")));
        float gold = FateCardStyle.goldOf(fx);
        return String.format(Locale.ROOT, "%s; card %.2f wide, %s, %s, portrait %s, drawn in %.2f ms; title \"%s\"; exit %.2f (burn %s)%s; light %.2f", phase, s.width, this.design.get().displayName(), this.foil.get().displayName(), pic, Float.valueOf(s.pictureMillis), s.title, Float.valueOf(FateCardStyle.exitOf(fx)), Cards.burnWorks() ? "with holes" : "as a fade", gold < 0.0f ? "" : String.format(Locale.ROOT, ", gold %.2f", Float.valueOf(gold)), Float.valueOf(fx.light));
    }

    static String roman(int n) {
        n = (Math.max(1, n) - 1) % 3999 + 1;
        int[] values = new int[]{1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] digits = new String[]{"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; ++i) {
            while (n >= values[i]) {
                sb.append(digits[i]);
                n -= values[i];
            }
        }
        return sb.toString();
    }

    private static final class State {
        boolean placed;
        double nX;
        double nZ;
        double rX;
        double rZ;
        double cx;
        double cy;
        double cz;
        double width;
        int picture = -1;
        boolean tried;
        float pictureMillis;
        String title;
        boolean sparked;
        final Cards.Card card = new Cards.Card();
        final Cards.Card[] deck = new Cards.Card[6];
        int deckCount;

        State() {
            for (int k = 0; k < 6; ++k) {
                this.deck[k] = new Cards.Card();
            }
        }
    }

    public static enum Exit implements Displayable
    {
        BURN("Burn away", "The card burns away from its edges"),
        FLY("Fly up and shrink", "The card flies up, spinning, and shrinks away"),
        SHUFFLE("Shuffle into a deck", "The card shrinks into a deck that riffles and vanishes");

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

    public static enum Picture implements Displayable
    {
        LINE_ART("Line art", "Fine lines and a few flat tones"),
        FULL_COLOR("Full color", "The body as it was");

        private final String displayName;
        private final String description;

        private Picture(String displayName, String description) {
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

    public static enum Title implements Displayable
    {
        NAME("Victim's name", "The player's name"),
        NUMERAL("Roman numeral", "The kill's number this session: I, II, III ..."),
        NONE("None", "No title");

        private final String displayName;
        private final String description;

        private Title(String displayName, String description) {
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


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.Vec3
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.kit.Comic;
import com.furiah.visuals.fx.kit.Halftone;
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
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.EnumSetSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.TextSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

public final class ThudStyle
extends LandingStyleBase {
    private static final float SPLAT = 0.1f;
    private static final float WORD = 0.25f;
    private static final float HOLD = 0.65f;
    private static final float END = 0.9f;
    private static final int MAX_CUSTOM = 8;
    private static final int MAX_WORD = 8;
    private static final int LINES = 9;
    private static final int LINE_POINTS = 3;
    private static final double SPLAT_W = 1.7;
    private static final double WORD_H = 0.42;
    private static final double BESIDE = 0.95;
    private static final double AHEAD = 2.2;
    private static final String BIG_WORD = "BOOM!";
    private static final String JUMP_WORD = "HOP!";
    public final ColorSetting lettering;
    public final ColorSetting outline;
    public final ModeSetting<Words> words;
    public final EnumSetSetting<Word> wordList;
    public final TextSetting custom;
    public final BooleanSetting wordInFirstPerson;
    public final BooleanSetting halftone;
    public final BooleanSetting puffs;
    public final SliderSetting size;
    private final List<String> pool = new ArrayList<String>();
    private int poolVersion = -1;
    private String poolCustom = null;
    private final float[] uv = new float[4];
    private final double[] ws = new double[2];

    public ThudStyle(LandingImpactModule module) {
        super(module, LandingStyle.THUD, 0.9f, 2.0f, new ColorSetting("thud.color", "Burst", "The splat's fill (its dots a darker shade).", ColorSetting.Mode.STATIC, -11713, -30147, 1.0));
        this.signature(this.color, -11713);
        this.lettering = this.setting(new ColorSetting("thud.lettering", "Lettering", "The word's letters.", ColorSetting.Mode.STATIC, -1689274, -1, 1.0).secondary());
        this.signature(this.lettering, -1689274);
        this.outline = this.setting(new ColorSetting("thud.outline", "Outline", "The outlines and the word's shadow.", ColorSetting.Mode.STATIC, -15658735, -14017974, 1.0).secondary());
        this.signature(this.outline, -15658735);
        this.words = this.setting(new ModeSetting<Words>("thud.words", "Words", "A word from the list each landing, or always the list's first.", Words.class, Words.RANDOM));
        this.wordList = this.setting(new EnumSetSetting("thud.wordList", "Word List", "The words it says.", Word.class, false, (Enum[])new Word[]{Word.THUD, Word.WHUMP}));
        this.custom = this.setting(new TextSetting("thud.custom", "Custom Words", "Your own words for the list, separated by commas, up to 8 characters each.", "", 72));
        this.wordInFirstPerson = this.setting(new BooleanSetting("thud.wordFirstPerson", "Word In First Person", "Show the word for your own landings while you look through your own eyes.", false));
        this.halftone = this.setting(new BooleanSetting("thud.halftone", "Halftone", "Printed halftone dots in the splat's shade.", true));
        this.puffs = this.setting(new BooleanSetting("thud.puffs", "Puffs", "Two comic puffs pop out to the sides.", true));
        this.size = this.look(this.setting(new SliderSetting("thud.size", "Size", "How big the splat and the word are.", 50.0, 150.0, 100.0, 5.0).unit("%")));
    }

    @Override
    public int passes(LandingFx fx) {
        return FxPass.TRANSLUCENT.bit();
    }

    private List<String> pool() {
        String c = this.custom.get();
        if (this.poolVersion != this.wordList.version() || !c.equals(this.poolCustom)) {
            this.poolVersion = this.wordList.version();
            this.poolCustom = c;
            this.pool.clear();
            for (Word w : Word.values()) {
                if (!this.wordList.includes(w)) continue;
                this.pool.add(w.text);
            }
            for (String part : c.split(",")) {
                String t = part.trim();
                if (t.isEmpty() || this.pool.size() >= Word.values().length + 8) continue;
                this.pool.add(t.length() > 8 ? t.substring(0, 8) : t);
            }
            if (this.pool.isEmpty()) {
                this.pool.add(Word.THUD.text);
            }
            for (String w : this.pool) {
                Comic.word(w);
            }
        }
        return this.pool;
    }

    @Override
    public void start(LandingFx fx) {
        State s = new State();
        s.jump = fx.land.jump;
        s.scale = this.size.getFloat() / 100.0f * fx.size;
        s.turn = (double)fx.rand(1) * (Math.PI * 2);
        s.variant = (int)(fx.rand(2) * 4.0f);
        s.seed = fx.seed;
        if (s.jump) {
            s.word = JUMP_WORD;
        } else {
            boolean big;
            List<String> list = this.pool();
            boolean bl = big = this.words.get() == Words.RANDOM && fx.land.fallHeight >= 5.0f;
            s.word = big ? BIG_WORD : (this.words.get() == Words.ONE ? list.get(0) : list.get((int)(fx.rand(3) * (float)list.size()) % list.size()));
        }
        Comic.word(s.word);
        Minecraft mc = Minecraft.func_71410_x();
        boolean firstPerson = fx.land.self && mc.field_71474_y.field_74320_O == 0 && !fx.preview;
        s.showWord = !firstPerson || this.wordInFirstPerson.get();
        Entity eye = mc.func_175606_aa();
        if (firstPerson && s.showWord && eye != null) {
            Vec3 look = eye.func_70676_i(1.0f);
            double flat = Math.sqrt(look.field_72450_a * look.field_72450_a + look.field_72449_c * look.field_72449_c);
            double rx = flat > 0.001 ? -look.field_72449_c / flat : 1.0;
            double rz = flat > 0.001 ? look.field_72450_a / flat : 0.0;
            s.ahead = true;
            s.wx = fx.x() + look.field_72450_a * 2.2 + rx * 0.45;
            s.wz = fx.z() + look.field_72449_c * 2.2 + rz * 0.45;
            s.wy = Math.max(fx.y() + 0.65, fx.y() + (double)eye.func_70047_e() + look.field_72448_b * 2.2 + 0.1);
        }
        fx.data = s;
    }

    private static double splat(LandingFx fx) {
        float t = fx.styleTime();
        return (double)Easing.outBack(Easing.clamp01(t / 0.1f), 1.6f) * (1.0 - (double)Easing.inCubic(Easing.clamp01((t - 0.65f) / 0.25f)));
    }

    private static void wordScale(LandingFx fx, double[] out) {
        float t = fx.styleTime();
        if (t < 0.1f) {
            out[1] = 0.0;
            out[0] = 0.0;
            return;
        }
        float in = Easing.clamp01((t - 0.1f) / 0.15f);
        if (t < 0.25f) {
            double e = Easing.outBack(in, 2.4f);
            out[0] = e * (1.0 - 0.25 * Math.sin(Math.PI * (double)in));
            out[1] = e * (1.0 + 0.3 * Math.sin(Math.PI * (double)in));
        } else if (t < 0.65f) {
            double bob = 0.04 * Math.sin((double)(t - 0.25f) * 14.0) * Math.exp((double)(-(t - 0.25f)) * 4.0);
            out[0] = 1.0 - bob;
            out[1] = 1.0 + bob;
        } else {
            float o = Easing.clamp01((t - 0.65f) / 0.25f);
            out[0] = (1.0 + 0.35 * (double)Easing.outCubic(o)) * (1.0 - (double)Easing.inCubic(o));
            out[1] = (1.0 - (double)Easing.inCubic(o)) * (1.0 - 0.6 * (double)o);
        }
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
        float alpha = fx.alpha();
        int burst = this.color.getColor(0.5f) | 0xFF000000;
        int line = this.outline.getColor(0.5f) | 0xFF000000;
        int dots = ColorUtil.shade(burst, 0.62f) | 0xFF000000;
        double k = ThudStyle.splat(fx);
        RenderState.translucent(false);
        if (!s.jump && k > 0.01) {
            RenderState.decal(true);
            try {
                this.splatDecal(fx, f, s, k, burst, dots, line, alpha);
                this.lines(fx, f, s, k, line, alpha);
            }
            finally {
                RenderState.decal(false);
            }
        }
        if (this.puffs.get() && k > 0.01 && (!fx.lod || s.jump)) {
            this.puffPair(fx, f, s, cam, k, line, alpha);
        }
        if (s.showWord) {
            this.word(fx, f, s, cam, line, alpha);
        }
        RenderState.translucent(true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void splatDecal(LandingFx fx, FxFrame f, State s, double k, int fill, int dots, int line, float alpha) {
        Comic.balloonCell(0, s.variant, this.uv);
        double half = 0.85 * s.scale * k;
        int a = ColorUtil.mulAlpha(fill, alpha * 0.95f);
        if (Halftone.usable()) {
            Vfx.flush();
            float period = Math.max(3.0f, (float)Minecraft.func_71410_x().field_71440_d / 180.0f);
            Halftone.begin(period, this.halftone.get() ? dots : 0, 1.0f);
            try {
                Ground.decal(f, fx.ground, Comic.balloonShade(), this.uv[0], this.uv[1], this.uv[2], this.uv[3], fx.x(), fx.z(), half, s.turn, a, 6);
                Vfx.flush();
            }
            finally {
                Halftone.end();
            }
        } else {
            Ground.decal(f, fx.ground, this.halftone.get() ? Comic.balloonFill() : Comic.balloonShade(), this.uv[0], this.uv[1], this.uv[2], this.uv[3], fx.x(), fx.z(), half, s.turn, a, 6);
        }
        Ground.decal(f, fx.ground, Comic.balloonOutline(), this.uv[0], this.uv[1], this.uv[2], this.uv[3], fx.x(), fx.z(), half, s.turn, ColorUtil.mulAlpha(line, alpha), 6);
    }

    private void lines(LandingFx fx, FxFrame f, State s, double k, int line, float alpha) {
        double inner = 0.935 * s.scale * Math.min(1.0, k);
        double outer = 1.7 * (0.8 + 0.55 * k) * s.scale;
        int col = ColorUtil.mulAlpha(line, alpha);
        for (int i = 0; i < 9; ++i) {
            double a = s.turn + Math.PI * 2 * ((double)i + 0.5 * (double)fx.rand(50 + i)) / 9.0;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double r0 = inner * (0.95 + 0.2 * (double)fx.rand(70 + i));
            double r1 = outer * (0.8 + 0.3 * (double)fx.rand(90 + i));
            double w = 0.07 * s.scale * (0.7 + 0.6 * (double)fx.rand(110 + i));
            int n = Ground.linePoints(f, fx.ground, 0, fx.x() + ca * r0, fx.z() + sa * r0, fx.x() + ca * r1, fx.z() + sa * r1, w, col, col, 2);
            for (int j = 0; j < n; ++j) {
                Vfx.W[j] = (float)(w * (j == 0 ? 0.05 : (double)j / (double)(n - 1)));
            }
            Vfx.flatRibbon(Textures.LINE_CORE, 0, n);
        }
    }

    private void puffPair(LandingFx fx, FxFrame f, State s, Camera cam, double k, int line, float alpha) {
        double side = (s.jump ? 0.5 : 0.95) * s.scale * Math.min(1.0, k);
        double w = (s.jump ? 0.5 : 0.75) * s.scale * k;
        double h = w * 0.62;
        for (int d = -1; d <= 1; d += 2) {
            double x = fx.x() + cam.rightX * side * (double)d;
            double z = fx.z() + cam.rightZ * side * (double)d;
            double y = Ground.y(fx.ground, x, z) + h * 0.42;
            double rx = f.rx(x);
            double ry = f.ry(y);
            double rz = f.rz(z);
            float a = alpha * NearCamera.fade(cam, rx, ry, rz);
            Comic.puff(s.seed + d, rx, ry, rz, cam.rightX, cam.rightY, cam.rightZ, cam.upX, cam.upY, cam.upZ, w, h, (double)d * 0.15, ColorUtil.mulAlpha(-1, a), ColorUtil.mulAlpha(line, a), 1.0f);
        }
    }

    private void word(LandingFx fx, FxFrame f, State s, Camera cam, int line, float alpha) {
        double rz;
        double ry;
        double rx;
        float a;
        Comic.Word w = Comic.word(s.word);
        ThudStyle.wordScale(fx, this.ws);
        if (!w.ready() || this.ws[0] <= 0.01 || this.ws[1] <= 0.01) {
            return;
        }
        double h = 0.42 * s.scale * (s.jump ? 0.6 : 1.0);
        double x = fx.x() + cam.rightX * 0.95 * s.scale;
        double z = fx.z() + cam.rightZ * 0.95 * s.scale;
        double y = fx.y() + (s.jump ? 0.7 : 1.35) * Math.sqrt(s.scale);
        if (s.ahead) {
            x = s.wx;
            y = s.wy;
            z = s.wz;
        }
        if ((a = alpha * NearCamera.fade(cam, rx = f.rx(x), ry = f.ry(y), rz = f.rz(z))) <= 0.003f) {
            return;
        }
        int letters = ColorUtil.mulAlpha(this.lettering.getColor(0.5f) | 0xFF000000, a);
        double tilt = -0.12;
        double sx = this.ws[0];
        double sy = this.ws[1];
        Comic.lettering(w, rx, ry, rz, cam.rightX * sx, cam.rightY * sx, cam.rightZ * sx, cam.upX * sy, cam.upY * sy, cam.upZ * sy, h, tilt, letters, ColorUtil.mulAlpha(line, a), 1.2f);
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.styleTime();
        String phase = t < 0.1f ? "splat" : (t < 0.25f ? "the word popping up" : (t < 0.65f ? "holding" : (t < 0.9f ? "popping away" : "gone")));
        Comic.Word w = Comic.word(s.word);
        Object[] objectArray = new Object[13];
        objectArray[0] = phase;
        objectArray[1] = s.word;
        Object object = objectArray[2] = w.ready() ? "ready" : "painting";
        objectArray[3] = !s.showWord ? ", hidden in first person" : (s.ahead ? ", ahead of you" : "");
        objectArray[4] = ThudStyle.splat(fx);
        objectArray[5] = this.puffs.get() ? (fx.lod && !s.jump ? "on (not far away)" : "on") : "off";
        objectArray[6] = this.halftone.get() ? "on" : "off";
        objectArray[7] = Halftone.usable() ? "shader" : "printed";
        objectArray[8] = Float.valueOf(fx.land.fallHeight);
        objectArray[9] = Float.valueOf(fx.land.fallScale);
        objectArray[10] = s.jump ? ", a jump" : "";
        objectArray[11] = fx.lod ? "far" : "near";
        objectArray[12] = Float.valueOf(fx.light);
        return String.format(Locale.ROOT, "%s; \"%s\" (%s%s), splat %.2f, puffs %s, halftone %s (%s); fall %.1f (x%.2f)%s; %s, light %.2f", objectArray);
    }

    private static final class State {
        String word;
        boolean jump;
        boolean showWord;
        double scale;
        double turn;
        int variant;
        int seed;
        boolean ahead;
        double wx;
        double wy;
        double wz;

        private State() {
        }
    }

    public static enum Word implements Displayable
    {
        THUD("THUD!"),
        WHUMP("WHUMP!");

        final String text;

        private Word(String text) {
            this.text = text;
        }

        @Override
        public String displayName() {
            return this.text;
        }

        @Override
        public String description() {
            return "Says \"" + this.text + "\"";
        }
    }

    public static enum Words implements Displayable
    {
        RANDOM("Random from the list", "A word from the list each landing"),
        ONE("One word", "Always the list's first word");

        private final String displayName;
        private final String description;

        private Words(String displayName, String description) {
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


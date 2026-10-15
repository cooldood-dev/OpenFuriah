/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Comic;
import com.furiah.visuals.fx.kit.Halftone;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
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

public final class PowStyle
extends HitStyleBase {
    private static final float POP = 0.14545454f;
    private static final float SLAM = 0.25454545f;
    private static final float SHAKE = 0.5272727f;
    private static final float HOLD = 0.7090909f;
    private static final String[] CRIT_WORDS = new String[]{"KAPOW!", "KRAK!"};
    private static final int MAX_CUSTOM = 8;
    private static final int MAX_WORD = 8;
    public final ColorSetting lettering;
    public final ColorSetting outline;
    public final ModeSetting<Words> words;
    public final EnumSetSetting<Word> wordList;
    public final TextSetting custom;
    public final ModeSetting<Shape> shape;
    public final BooleanSetting halftone;
    public final BooleanSetting actionLines;
    public final SliderSetting size;
    public final SliderSetting fill;
    private final List<String> pool = new ArrayList<String>();
    private int poolVersion = -1;
    private String poolCustom = null;

    public PowStyle(HitEffectModule module) {
        super(module, HitStyle.POW, 0.55f, new ColorSetting("pow.color", "Burst", "The balloon's fill (its dots a darker shade).", ColorSetting.Mode.STATIC, -11713, -30147, 1.0));
        this.signature(this.color, -11713);
        this.lettering = this.setting(new ColorSetting("pow.lettering", "Lettering", "The word's letters.", ColorSetting.Mode.STATIC, -1689274, -1, 1.0).secondary());
        this.signature(this.lettering, -1689274);
        this.outline = this.setting(new ColorSetting("pow.outline", "Outline", "The outlines and the word's shadow.", ColorSetting.Mode.STATIC, -15658735, -14017974, 1.0).secondary());
        this.signature(this.outline, -15658735);
        this.words = this.setting(new ModeSetting<Words>("pow.words", "Words", "A word from the list each hit, or always the list's first.", Words.class, Words.RANDOM));
        this.wordList = this.setting(new EnumSetSetting("pow.wordList", "Word List", "The words it says.", Word.class, false, (Enum[])new Word[]{Word.POW, Word.BAM, Word.WHAM, Word.SMACK, Word.BONK}));
        this.custom = this.setting(new TextSetting("pow.custom", "Custom Words", "Your own words for the list, separated by commas, up to 8 characters each.", "", 72));
        this.shape = this.setting(new ModeSetting<Shape>("pow.shape", "Burst Shape", "The balloon's shape.", Shape.class, Shape.SPIKY).style(ModeSetting.Style.CHIPS));
        this.halftone = this.setting(new BooleanSetting("pow.halftone", "Halftone", "Printed halftone dots in the balloon's shade.", true));
        this.actionLines = this.setting(new BooleanSetting("pow.actionLines", "Action Lines", "Speed lines all round the balloon.", true));
        this.size = this.look(this.setting(new SliderSetting("pow.size", "Size", "How big the balloon and the word are.", 50.0, 150.0, 100.0, 5.0).unit("%")));
        this.fill = this.setting(new SliderSetting("pow.fill", "Fill Opacity", "How solid the balloon's fill is.", 40.0, 100.0, 85.0, 5.0).unit("%"));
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
                this.pool.add(Word.POW.text);
            }
            for (String w : this.pool) {
                Comic.word(w);
            }
        }
        return this.pool;
    }

    private String wordOf(HitFx fx) {
        if (fx.crit) {
            return CRIT_WORDS[(int)(PowStyle.hash(fx.seed, 3) * (double)CRIT_WORDS.length) % CRIT_WORDS.length];
        }
        List<String> list = this.pool();
        return this.words.get() == Words.ONE ? list.get(0) : list.get((int)(PowStyle.hash(fx.seed, 5) * (double)list.size()) % list.size());
    }

    @Override
    public void start(HitFx fx) {
        fx.data = this.wordOf(fx);
        Comic.word((String)fx.data);
    }

    @Override
    public int passes(HitFx fx) {
        return FxPass.TRANSLUCENT.bit();
    }

    @Override
    public void renderPass(HitFx fx, FxFrame f, FxPass pass) {
        double by;
        double bx;
        float p = fx.progress();
        float alpha = fx.alpha();
        if (alpha <= 0.003f || !(fx.data instanceof String)) {
            return;
        }
        Camera cam = Vfx.camera();
        double rx = cam.rightX;
        double ry = cam.rightY;
        double rz = cam.rightZ;
        double ux = cam.upX;
        double uy = cam.upY;
        double uz = cam.upZ;
        double s = PowStyle.scale(fx) * (double)this.size.getFloat() / 100.0 * (fx.crit ? 1.3 : 1.0);
        double nudge = 0.22 * s * (double)fx.hit.side;
        double x = f.rx(fx.ix() - fx.basis.fx * 0.3) + rx * nudge;
        double y = f.ry(fx.iy() - fx.basis.fy * 0.3) + ry * nudge + uy * 0.05 * s;
        double z = f.rz(fx.iz() - fx.basis.fz * 0.3) + rz * nudge;
        double sw = fx.hit.screenSwipeX >= 0.0f ? 1.0 : -1.0;
        float in = Easing.clamp01(p / 0.14545454f);
        if (p < 0.14545454f) {
            double e = Easing.outBack(in, 2.4f);
            bx = e * (1.0 - 0.25 * Math.sin(Math.PI * (double)in));
            by = e * (1.0 + 0.3 * Math.sin(Math.PI * (double)in));
        } else if (p < 0.7090909f) {
            double wob = 0.04 * Math.exp((double)(-(p - 0.14545454f)) * 18.0) * Math.sin((double)(p - 0.14545454f) * 60.0);
            bx = 1.0 + wob;
            by = 1.0 - wob;
        } else {
            float out = Easing.clamp01((p - 0.7090909f) / 0.2909091f);
            if (out < 0.45f) {
                double q = Easing.outCubic(out / 0.45f);
                bx = 1.0 + 0.35 * q;
                by = 1.0 - 0.55 * q;
            } else {
                double q = Easing.inCubic((out - 0.45f) / 0.55f);
                bx = 1.35 * (1.0 + 0.3 * q) * (1.0 - q);
                by = 0.45 * (1.0 - q);
            }
        }
        double w = 0.95 * s * bx;
        double h = 0.8 * s * by;
        if (w <= 0.001 || h <= 0.001) {
            return;
        }
        int burst = this.color.getColor(0.5f);
        int line = this.outline.getColor(0.5f);
        int fillCol = ColorUtil.mulAlpha(burst, alpha * this.fill.getFloat() / 100.0f);
        int dots = ColorUtil.mulAlpha(ColorUtil.shade(burst, 0.7f), alpha);
        int lineCol = ColorUtil.mulAlpha(line, alpha);
        int variant = (int)(PowStyle.hash(fx.seed, 7) * 4.0) % 4;
        double turn = sw * Math.toRadians(-6.0);
        if (this.actionLines.get() && p < 0.8090909f) {
            float la = alpha * Easing.clamp01(in * 2.0f) * (1.0f - Easing.smoothstep(0.6590909f, 0.8090909f, p));
            Comic.actionLines(x, y, z, rx, ry, rz, ux, uy, uz, 0.56 * s, 0.86 * s, 12, fx.seed, 0.018 * s, ColorUtil.mulAlpha(line, la));
        }
        if (fx.crit) {
            Comic.balloon(this.shape.get().kit, variant, x, y, z, rx, ry, rz, ux, uy, uz, w * 1.14, h * 1.14, turn, ColorUtil.mulAlpha(-1, alpha), 0, false, lineCol, 1.6f);
        }
        Comic.balloon(this.shape.get().kit, variant, x, y, z, rx, ry, rz, ux, uy, uz, w, h, turn, fillCol, dots, this.halftone.get(), lineCol, 1.4f);
        if (p >= 0.087272726f) {
            Comic.Word word = Comic.word((String)fx.data);
            float slam = Easing.clamp01((p - 0.087272726f) / 0.16727272f);
            double grow = 1.0 + 1.2 * (1.0 - (double)Easing.outCubic(slam));
            double shake = p < 0.5272727f ? 0.035 * s * Math.exp((double)(-(p - 0.25454545f)) * 9.0) * Math.max(0.0, (double)Math.signum(p - 0.25454545f)) : 0.0;
            double sx = shake * Math.sin((double)p * 210.0 + (double)fx.seed);
            double sy = shake * Math.cos((double)p * 170.0 + (double)fx.seed * 0.7);
            double wordH = 0.3 * s * grow * Math.min(bx, 1.2) * Math.min(by * 1.2, 1.0);
            double tilt = sw * Math.toRadians(-11.0) + (p < 0.5272727f ? Math.toRadians(4.0) * Math.sin((double)p * 90.0) * Math.exp((double)(-(p - 0.25454545f)) * 8.0) : 0.0);
            float wa = alpha * Easing.clamp01(slam * 3.0f);
            double wx = x + rx * sx + ux * sy;
            double wy = y + ry * sx + uy * sy;
            double wz = z + rz * sx + uz * sy;
            Comic.lettering(word, wx, wy, wz, rx, ry, rz, ux, uy, uz, wordH, tilt, ColorUtil.mulAlpha(this.lettering.getColor(0.5f), wa), ColorUtil.mulAlpha(line, wa), 1.0f);
        }
        if (fx.crit) {
            this.stars(fx, x, y, z, rx, ry, rz, ux, uy, uz, s, p, alpha, burst, line);
        }
    }

    private void stars(HitFx fx, double x, double y, double z, double rx, double ry, double rz, double ux, double uy, double uz, double s, float p, float alpha, int fillColor, int lineColor) {
        float t = Easing.clamp01((p - 0.14545454f) / 0.8545455f);
        if (t <= 0.0f) {
            return;
        }
        for (int k = 0; k < 2; ++k) {
            double side = k == 0 ? -1.0 : 1.0;
            double d = s * (0.5 + 0.45 * (double)Easing.outCubic(t));
            double up = s * (0.3 + 0.45 * (double)t - 0.6 * (double)t * (double)t);
            double px = x + rx * side * d + ux * up;
            double py = y + ry * side * d + uy * up;
            double pz = z + rz * side * d + uz * up;
            float spinA = (float)(side * (double)t * 9.0);
            double size = 0.2 * s * (1.0 - 0.4 * (double)t);
            float a = alpha * (1.0f - Easing.smoothstep(0.6f, 1.0f, t));
            Vfx.sprite(Textures.STAR, px, py, pz, size * 1.28, spinA, ColorUtil.mulAlpha(lineColor, a));
            Vfx.sprite(Textures.STAR, px, py, pz, size, spinA, ColorUtil.mulAlpha(fillColor, a));
        }
    }

    @Override
    public String stateForTest(HitFx fx) {
        float p = fx.progress();
        String phase = p < 0.14545454f ? "popping in" : (p < 0.25454545f ? "the word slams in" : (p < 0.5272727f ? "shaking" : (p < 0.7090909f ? "holding" : "popping away")));
        Comic.Word w = fx.data instanceof String ? Comic.word((String)fx.data) : null;
        return String.format(Locale.ROOT, "%s: \"%s\" (%s), %s, halftone %s, %d word(s) to pick from", phase, fx.data, w == null ? "none" : (w.ready() ? "ready" : "painting"), this.shape.get().displayName(), Halftone.usable() ? "shader" : "printed", this.pool().size());
    }

    private static double hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (double)(h >>> 8 & 0xFFFFFF) / 1.6777216E7;
    }

    public static enum Shape implements Displayable
    {
        SPIKY("Spiky", "A jagged starburst", 0),
        CLOUD("Cloud", "A puffy cloud", 1),
        ROUND("Round", "A round balloon", 2);

        private final String displayName;
        private final String description;
        final int kit;

        private Shape(String displayName, String description, int kit) {
            this.displayName = displayName;
            this.description = description;
            this.kit = kit;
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

    public static enum Word implements Displayable
    {
        POW("POW!"),
        BAM("BAM!"),
        WHAM("WHAM!"),
        SMACK("SMACK!"),
        BONK("BONK!");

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
            return "";
        }
    }

    public static enum Words implements Displayable
    {
        RANDOM("Random from the list", "A word from the list each hit"),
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


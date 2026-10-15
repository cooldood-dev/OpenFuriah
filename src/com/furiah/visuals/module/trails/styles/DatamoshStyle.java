/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.kit.Glitch;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.fx.trail.TrailShape;
import com.furiah.visuals.fx.trail.TrailStrip;
import com.furiah.visuals.module.hit.styles.CorruptStyle;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.TextSetting;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class DatamoshStyle
extends TrailStyleBase {
    private static final int MAX_BARS = 16;
    private static final float BAR_FILL = 0.8f;
    private static final float SPLIT = 0.28f;
    private static final double GLYPH_SHOWS = 0.32;
    private static final double GLYPH_HEIGHT = 0.2;
    private static final float GLYPH_BURSTS = 0.45f;
    private static final String[] ERRORS = new String[]{"ERR", "NULL", "0xDEAD", "BAD DATA", "CRC", "EOF", "404", "I/O"};
    private static final String[] BLOCKS = new String[]{"\u2588\u2593\u2592\u2591", "\u2592\u2591\u2593", "\u2593\u2588\u2591\u2592", "\u2591\u2592\u2593\u2588"};
    private static final String HEX_DIGITS = "0123456789ABCDEF";
    private static final int CHANNEL_A = 1;
    public final ColorSetting channelB;
    public final ColorSetting glyphColor;
    public final SliderSetting bars;
    public final SliderSetting bandHeight;
    public final SliderSetting jitter;
    public final SliderSetting glitchRate;
    public final BooleanSetting scanlines;
    public final BooleanSetting glyphs;
    public final ModeSetting<CorruptStyle.GlyphSet> glyphSet;
    public final TextSetting text;
    private final Glitch.Bursts bursts = new Glitch.Bursts();
    private final Glitch.Plane plane = new Glitch.Plane();
    private final StringBuilder hexText = new StringBuilder(6);
    private static final double[] PX = new double[1024];
    private static final double[] PY = new double[1024];
    private static final double[] PZ = new double[1024];
    private static final float[] PW = new float[1024];
    private static final float[] PA = new float[1024];
    private static final float[] PL = new float[1024];
    private static final int[] PC = new int[1024];
    private static final int[] CA = new int[1024];
    private static final int[] CB = new int[1024];
    public boolean glyphEveryBurstForTest;
    private int drawnBars;
    private int drawnBlocks;
    private int drawnGlyphs;
    private float lastGlitch;
    private boolean counting;

    public DatamoshStyle(TrailsModule module) {
        super(module, TrailStyle.DATAMOSH, DatamoshStyle.spec().color("Channel A", -54314).signature(-30165).taper(30.0).length(1.0).anchor(TrailAnchor.WAIST, false).animated());
        this.glyphColor = this.signatureColor("glyphColor", "Glyphs", "The error glyphs, the blocks and the scanlines.", -657931, -1);
        this.channelB = this.signatureColor("channelB", "Channel B", "The second channel's color: the bars mix toward it.", -16718337, -13893752);
        this.doesNotApply(this.size, this.glow);
        this.bars = this.setting(new SliderSetting("datamosh.bars", "Bars", "How many bars of color stretch back from you.", 4.0, 16.0, 8.0, 1.0));
        this.bandHeight = this.setting(new SliderSetting("datamosh.bandHeight", "Band Height", "How tall the band of bars is.", 0.4, 2.0, 1.2, 0.05).unit(" blocks"));
        this.jitter = this.setting(new SliderSetting("datamosh.jitter", "Jitter", "How far the bars jump and smear.", 0.0, 100.0, 50.0, 1.0).unit("%"));
        this.glitchRate = this.setting(new SliderSetting("datamosh.glitchRate", "Glitch Rate", "How often it glitches: the bars change and jump.", 0.5, 6.0, 2.0, 0.5).unit("/s"));
        this.scanlines = this.setting(new BooleanSetting("datamosh.scanlines", "Scanlines", "Thin lines drifting down through the band.", true));
        this.glyphs = this.setting(new BooleanSetting("datamosh.glyphs", "Glyphs", "Now and then an error glyph pops on the trail.", true));
        this.glyphSet = (ModeSetting)this.setting(new ModeSetting<CorruptStyle.GlyphSet>("datamosh.glyphSet", "Glyph Set", "What the glyphs say.", CorruptStyle.GlyphSet.class, CorruptStyle.GlyphSet.ERRORS).style(ModeSetting.Style.CHIPS).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return DatamoshStyle.this.glyphs.get();
            }
        }));
        this.text = (TextSetting)this.setting(new TextSetting("datamosh.text", "Custom Text", "The glyphs' text with Custom text.", "DATAMOSH", 12).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return DatamoshStyle.this.glyphs.get() && DatamoshStyle.this.glyphSet.get() == CorruptStyle.GlyphSet.CUSTOM;
            }
        }));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.jitter);
    }

    @Override
    public int passes() {
        return FxPass.TRANSLUCENT.bit();
    }

    @Override
    public void renderPass(PlayerTrail p, TrailFrame f, FxPass pass) {
        TrailShape s;
        boolean bl = this.counting = p.self && !p.ghost && !f.preview;
        if (this.counting) {
            this.drawnGlyphs = 0;
            this.drawnBlocks = 0;
            this.drawnBars = 0;
        }
        if ((s = p.shape) == null || s.runs == 0) {
            return;
        }
        boolean calm = Glitch.reduceFlashing();
        double t = f.now;
        float g = this.bursts.at(t, this.glitchRate.getFloat(), p.entityId * 977 + p.side * 31 + (p.ghost ? 7 : 0), calm);
        int seed = this.bursts.seed;
        double since = this.bursts.since;
        if (this.counting) {
            this.lastGlitch = g;
        }
        int cb = this.slotColor(this.channelB, 0.5f, f.colorTime) | 0xFF000000;
        int cg = this.slotColor(this.glyphColor, 0.5f, f.colorTime) | 0xFF000000;
        RenderState.translucent(false);
        for (int k = 0; k < s.runs; ++k) {
            int n = this.copyRun(p, f, k);
            if (n < 2) continue;
            this.bars(p, f, n, t, g, seed, calm, cb, cg);
            if (this.scanlines.get()) {
                this.scanlines(f, n, t, cg);
            }
            if (!this.glyphs.get() || p.reduced || p.ghost || k != s.runs - 1) continue;
            this.glyph(f, n, since, seed, calm, cb, cg);
        }
    }

    private int copyRun(PlayerTrail p, TrailFrame f, int k) {
        int n = this.fill(p, f, k, 1.0f, -1.0f, 0.0f);
        TrailShape s = p.shape;
        int from = s.runStart[k];
        for (int j = 0; j < n; ++j) {
            DatamoshStyle.PX[j] = Vfx.X[j];
            DatamoshStyle.PY[j] = Vfx.Y[j];
            DatamoshStyle.PZ[j] = Vfx.Z[j];
            DatamoshStyle.PW[j] = Vfx.W[j];
            DatamoshStyle.PA[j] = POINT_ALPHA[j];
            DatamoshStyle.PC[j] = Vfx.C[j] | 0xFF000000;
            DatamoshStyle.PL[j] = s.along[from + j];
        }
        return n;
    }

    private void bars(PlayerTrail p, TrailFrame f, int n, double t, float g, int seed, boolean calm, int cb, int cg) {
        int count = this.bars.getInt();
        if (p.reduced) {
            count = (count + 1) / 2;
        }
        float jit = this.jitter.getFloat() / 100.0f;
        double band = this.bandHeight.getFloat();
        double head = PL[n - 1];
        double runLen = (double)PL[0] - head;
        if (runLen < 0.05) {
            return;
        }
        double stepT = t * (double)this.glitchRate.getFloat();
        int step = (int)Math.floor(stepT);
        float ease = calm ? Easing.smoothstep(0.55f, 1.0f, (float)(stepT - Math.floor(stepT))) : 0.0f;
        double slot = band / (double)count;
        for (int i = 0; i < count; ++i) {
            double yo = (0.5 - ((double)i + 0.5) / (double)count) * band;
            float th = (float)(slot * (double)0.8f * (0.75 + 0.5 * (double)Rng.hash(i, 7)));
            float h = DatamoshStyle.stepped(i * 31, 11, step, ease);
            float back = DatamoshStyle.stepped(i * 31, 17, step, ease);
            double len = runLen * (0.22 + 0.78 * (double)h);
            double start = (double)jit * 0.45 * (double)back;
            double shift = (double)(g * jit) * ((double)Rng.hash(seed, i * 3) - 0.5) * 0.9;
            double lift = (double)(g * jit) * ((double)Rng.hash(seed, i * 3 + 1) - 0.5) * slot * 1.4;
            double s0 = head + Math.max(0.0, start + shift);
            double s1 = Math.min(head + runLen, s0 + len);
            if (s1 - s0 < 0.04) continue;
            float d = 0.28f * (1.0f + 1.5f * jit * g);
            int runs = 1 + (int)((calm ? Rng.hash(i, 19) : DatamoshStyle.stepped(i * 31, 19, step, 0.0f)) * 2.99f);
            boolean drawn = false;
            double from = s0;
            for (int r = 0; r < runs; ++r) {
                double to = s1;
                double next = s1;
                if (r < runs - 1) {
                    double cut = s0 + (s1 - s0) * ((double)r + 0.3 + 0.4 * (double)DatamoshStyle.stepped(i * 31 + r * 7, 23, step, ease)) / (double)runs;
                    double gap = 0.05 + 0.15 * (double)DatamoshStyle.stepped(i * 31 + r * 7, 29, step, ease);
                    to = cut - gap * 0.5;
                    next = cut + gap * 0.5;
                }
                if (to - from > 0.03) {
                    float mix = r == 0 ? Rng.hash(i, 13) : Rng.hash(i * 5 + r, 13);
                    drawn |= this.run(f, n, from, to, yo, lift, th, mix, cb, d);
                }
                from = next;
            }
            if (!drawn) continue;
            if (this.counting) {
                ++this.drawnBars;
            }
            this.blocks(f, n, i, s0, s1, yo, lift, th, step, t, g, calm, cb, cg);
        }
    }

    private boolean run(TrailFrame f, int n, double s0, double s1, double yo, double lift, float th, float mix, int cb, float d) {
        int m = this.strip(n, s0, s1, yo, lift, th, mix, cb, 0, 1.0f);
        if (m < 2) {
            return false;
        }
        TrailStrip.sides(0, m, 0, f.cam.posX, f.cam.posY, f.cam.posZ, 0.0f, null, 0);
        TrailStrip.draw(Textures.WHITE, 0, m, 1.0f, 0.0, 1.0f);
        System.arraycopy(CA, 0, Vfx.C, 0, m);
        TrailStrip.draw(Textures.WHITE, 0, m, d, -(0.5 + (double)d * 0.5), 1.0f);
        System.arraycopy(CB, 0, Vfx.C, 0, m);
        TrailStrip.draw(Textures.WHITE, 0, m, d, 0.5 + (double)d * 0.5, 1.0f);
        return true;
    }

    private static float stepped(int key, int salt, int step, float ease) {
        float h = Rng.hash(key ^ step * -1640531535, salt);
        return ease <= 0.0f ? h : h + (Rng.hash(key ^ (step + 1) * -1640531535, salt) - h) * ease;
    }

    private void blocks(TrailFrame f, int n, int i, double s0, double s1, double yo, double lift, float th, int step, double t, float g, boolean calm, int cb, int cg) {
        int count = 1 + Math.round(2.0f * g);
        int flick = (int)Math.floor(t * 9.0);
        for (int b = 0; b < count; ++b) {
            int core;
            double off;
            double bl;
            float vis;
            int key = i * 7 + b;
            float f2 = calm ? 0.5f + 0.5f * (float)Math.sin(t * 2.2 + (double)key * 1.7) : (vis = Rng.hash(key, flick) < 0.6f ? 1.0f : 0.0f);
            if (b > 0) {
                vis *= g;
            }
            if (vis <= 0.02f || s1 - s0 < (bl = (double)th * (2.0 + 2.0 * (double)Rng.hash(key, 9))) * 1.2) continue;
            double at = s0 + (s1 - s0 - bl) * (double)Rng.hash(key, step + 5);
            int m = this.strip(n, at, at + bl, yo, off = lift + ((double)Rng.hash(key, step + 6) - 0.5) * (double)th * 0.6, th * 1.5f, 0.0f, cb, core = (b & 1) == 0 ? cg : (Rng.hash(key, 3) < 0.5f ? 1 : cb), vis);
            if (m < 2) continue;
            TrailStrip.sides(0, m, 0, f.cam.posX, f.cam.posY, f.cam.posZ, 0.0f, null, 0);
            TrailStrip.draw(Textures.WHITE, 0, m, 1.0f, 0.0, 1.0f);
            if (!this.counting) continue;
            ++this.drawnBlocks;
        }
    }

    private int strip(int n, double s0, double s1, double yo, double lift, float th, float mix, int cb, int flat, float alpha) {
        int m = 0;
        for (int j = n - 1; j > 0 && m < 1022; --j) {
            double a = PL[j];
            double b = PL[j - 1];
            if (b <= s0) continue;
            if (a >= s1) break;
            if (m == 0) {
                m = this.point(m, j, s0 > a ? (s0 - a) / (b - a) : 0.0, s0, s1, yo, lift, th, mix, cb, flat, alpha);
            }
            if (b < s1) {
                m = this.point(m, j - 1, 0.0, s0, s1, yo, lift, th, mix, cb, flat, alpha);
                continue;
            }
            m = this.point(m, j, (s1 - a) / (b - a), s0, s1, yo, lift, th, mix, cb, flat, alpha);
            break;
        }
        return m;
    }

    private int point(int m, int j, double w, double s0, double s1, double yo, double lift, float th, float mix, int cb, int flat, float alpha) {
        int k = Math.max(0, j - 1);
        float wf = (float)w;
        float scale = PW[j] + (PW[k] - PW[j]) * wf;
        float a = (PA[j] + (PA[k] - PA[j]) * wf) * alpha;
        double along = (double)PL[j] + (double)(PL[k] - PL[j]) * w;
        Vfx.X[m] = PX[j] + (PX[k] - PX[j]) * w;
        Vfx.Y[m] = PY[j] + (PY[k] - PY[j]) * w + yo * (double)scale + lift;
        Vfx.Z[m] = PZ[j] + (PZ[k] - PZ[j]) * w;
        Vfx.W[m] = th * scale;
        int ca = ColorUtil.lerp(PC[j], PC[k], wf);
        if (flat != 0) {
            Vfx.C[m] = ColorUtil.mulAlpha(flat == 1 ? ca : flat, a);
        } else {
            float v = (float)((along - s0) / Math.max(1.0E-6, s1 - s0));
            int c = ColorUtil.lerp(ca, cb, mix);
            c = v < 0.25f ? ColorUtil.lerp(c, -1, 0.5f * (0.25f - v) / 0.25f) : ColorUtil.shade(c, 1.0f - 0.55f * (v - 0.25f) / 0.75f);
            Vfx.C[m] = ColorUtil.mulAlpha(c | 0xFF000000, a);
            DatamoshStyle.CA[m] = ColorUtil.mulAlpha(ca, a * 0.8f);
            DatamoshStyle.CB[m] = ColorUtil.mulAlpha(cb, a * 0.8f);
        }
        return m + 1;
    }

    private void scanlines(TrailFrame f, int n, double t, int cg) {
        double band = this.bandHeight.getFloat();
        double speed = this.animSpeed == null ? 1.0 : (double)this.animSpeed.getFloat() / 100.0;
        for (int l = 0; l < 2; ++l) {
            double q = t * speed / 1.6 + (double)l * 0.5;
            double pos = 0.5 - (q - Math.floor(q));
            float edge = (float)Math.sin(Math.PI * (pos + 0.5));
            for (int pass = 0; pass < 2; ++pass) {
                float w = pass == 0 ? 0.09f : 0.016f;
                float k = (pass == 0 ? 0.12f : 0.55f) * edge;
                for (int j = 0; j < n; ++j) {
                    Vfx.X[j] = PX[j];
                    Vfx.Y[j] = PY[j] + pos * band * 1.05 * (double)PW[j];
                    Vfx.Z[j] = PZ[j];
                    Vfx.W[j] = w;
                    Vfx.C[j] = ColorUtil.mulAlpha(cg, PA[j] * k);
                }
                TrailStrip.sides(0, n, 0, f.cam.posX, f.cam.posY, f.cam.posZ, 0.0f, null, 0);
                TrailStrip.draw(pass == 0 ? Textures.LINE_GLOW : Textures.WHITE, 0, n, 1.0f, 0.0, 1.0f);
            }
        }
    }

    private void glyph(TrailFrame f, int n, double since, int seed, boolean calm, int cb, int cg) {
        int j;
        block8: {
            block7: {
                if (since > 0.32) break block7;
                float f2 = Rng.hash(seed, 47);
                float f3 = this.glyphEveryBurstForTest ? 1.0f : 0.45f;
                if (!(f2 >= f3)) break block8;
            }
            return;
        }
        float a = calm ? Easing.smoothstep(0.0f, 0.06f, (float)since) * (1.0f - Easing.smoothstep(0.22f, 0.32f, (float)since)) : 1.0f;
        CharSequence str = this.glyphText(seed);
        if (str == null || str.length() == 0 || a <= 0.01f) {
            return;
        }
        double head = PL[n - 1];
        double along = head + ((double)PL[0] - head) * (0.15 + 0.55 * (double)Rng.hash(seed, 41));
        for (j = n - 1; j > 1 && (double)PL[j - 1] < along; --j) {
        }
        int k = j - 1;
        double w = (double)(PL[k] - PL[j]) > 1.0E-6 ? (along - (double)PL[j]) / (double)(PL[k] - PL[j]) : 0.0;
        float wf = (float)Math.max(0.0, Math.min(1.0, w));
        float scale = PW[j] + (PW[k] - PW[j]) * wf;
        float op = (PA[j] + (PA[k] - PA[j]) * wf) * a;
        if (op <= 0.01f) {
            return;
        }
        double gh = 0.2 * (double)scale;
        double x = PX[j] + (PX[k] - PX[j]) * (double)wf;
        double z = PZ[j] + (PZ[k] - PZ[j]) * (double)wf;
        double y = PY[j] + (PY[k] - PY[j]) * (double)wf + ((double)Rng.hash(seed, 43) - 0.5) * (double)this.bandHeight.getFloat() * 0.6 * (double)scale;
        double width = Glitch.textWidth(str) * gh;
        this.plane.set(x, y, z, f.cam.rightX, f.cam.rightY, f.cam.rightZ, f.cam.upX, f.cam.upY, f.cam.upZ);
        int ca = ColorUtil.lerp(PC[j], PC[k], wf);
        this.plane.splitText(Glitch.atlas(), str, -width * 0.5, -gh * 0.3, gh, gh * 0.08, Glitch.alphaOf(ca, 0.7f * op), Glitch.alphaOf(cb, 0.7f * op), Glitch.alphaOf(cg, 0.95f * op));
        if (this.counting) {
            ++this.drawnGlyphs;
        }
    }

    private CharSequence glyphText(int pick) {
        int q = pick & Integer.MAX_VALUE;
        switch (this.glyphSet.get()) {
            case HEX: {
                this.hexText.setLength(0);
                this.hexText.append('0').append('x').append(HEX_DIGITS.charAt(q % 16)).append(HEX_DIGITS.charAt(q / 16 % 16));
                return this.hexText;
            }
            case BLOCKS: {
                return BLOCKS[q % BLOCKS.length];
            }
            case CUSTOM: {
                return this.text.get();
            }
        }
        return ERRORS[q % ERRORS.length];
    }

    @Override
    public String stateForTest() {
        return String.format(Locale.ROOT, "%d bar(s), band %.2f, jitter %.0f%%, %.1f glitches/s, scanlines %s, glyphs %s (%s); reduce flashing %s; glitch %.2f; drawn: %d bar(s), %d block(s), %d glyph(s)", this.bars.getInt(), Float.valueOf(this.bandHeight.getFloat()), Float.valueOf(this.jitter.getFloat()), Float.valueOf(this.glitchRate.getFloat()), this.scanlines.get() ? "on" : "off", this.glyphs.get() ? "on" : "off", this.glyphSet.get().displayName(), Glitch.reduceFlashing() ? "on" : "off", Float.valueOf(this.lastGlitch), this.drawnBars, this.drawnBlocks, this.drawnGlyphs);
    }
}


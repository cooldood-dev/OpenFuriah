/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Glitch;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.PoseSnapshot;
import com.furiah.visuals.render.Silhouette;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.TextSetting;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class CorruptStyle
extends HitStyleBase {
    private static final String[] ERRORS = new String[]{"ERR", "NULL", "404", "FAULT", "NaN", "0xDEAD"};
    private static final String[] BLOCKS = new String[]{"\u2588\u2593\u2592", "\u2592\u2591\u2593", "\u2593\u2588\u2591"};
    private static final String HEX_DIGITS = "0123456789ABCDEF";
    private static final double BURST = 0.15;
    private static final double SECOND = 0.08;
    private static final double SWEEP_FROM = 0.15;
    private static final double SWEEP_TO = 0.25;
    private static final double RENOISE = 0.04;
    private static final long MIN_GAP = 500000000L;
    private static final int TARGETS = 16;
    public final ColorSetting channelB;
    public final ColorSetting glyphColor;
    public final SliderSetting intensity;
    public final SliderSetting split;
    public final SliderSetting slices;
    public final BooleanSetting pixelSort;
    public final BooleanSetting glyphs;
    public final ModeSetting<GlyphSet> glyphSet;
    public final TextSetting text;
    private final Silhouette.Look look = new Silhouette.Look();
    private final Glitch.Plane plane = new Glitch.Plane();
    private final StringBuilder hexText = new StringBuilder(6);
    private final int[] lastTarget = new int[16];
    private final long[] lastBurst = new long[16];
    private int lastNext;
    private final double[] dir = new double[2];

    public CorruptStyle(HitEffectModule module) {
        super(module, HitStyle.CORRUPT, 0.35f, new ColorSetting("corrupt.color", "Channel A", "The first channel's color.", ColorSetting.Mode.STATIC, -54314, -30165, 1.0));
        this.signature(this.color, -54314);
        this.channelB = this.setting(new ColorSetting("corrupt.channelB", "Channel B", "The second channel's color.", ColorSetting.Mode.STATIC, -16718337, -13893752, 1.0).secondary());
        this.signature(this.channelB, -16718337);
        this.glyphColor = this.setting(new ColorSetting("corrupt.glyphs", "Glyphs", "The error glyph, the scanline and the blocks' cores.", ColorSetting.Mode.STATIC, -657931, -1, 1.0).secondary());
        this.signature(this.glyphColor, -657931);
        this.intensity = this.look(this.setting(new SliderSetting("corrupt.intensity", "Intensity", "How strong the glitch is.", 0.0, 100.0, 60.0, 5.0).unit("%")));
        this.split = this.look(this.setting(new SliderSetting("corrupt.split", "Split Distance", "How far apart the two channels split.", 0.0, 100.0, 50.0, 5.0).unit("%")));
        this.slices = this.setting(new SliderSetting("corrupt.slices", "Slices", "Bands of the body that jump sideways.", 0.0, 8.0, 4.0, 1.0));
        this.pixelSort = this.setting(new BooleanSetting("corrupt.pixelSort", "Pixel Sort", "Blocky streaks dripping down from the hit.", true));
        this.glyphs = this.setting(new BooleanSetting("corrupt.glyphsOn", "Glyphs", "An error glyph pops up beside the target.", true));
        this.glyphSet = (ModeSetting)this.setting(new ModeSetting<GlyphSet>("corrupt.glyphSet", "Glyph Set", "What the glyph says.", GlyphSet.class, GlyphSet.ERRORS).style(ModeSetting.Style.CHIPS).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CorruptStyle.this.glyphs.get();
            }
        }));
        this.text = (TextSetting)this.setting(new TextSetting("corrupt.text", "Custom Text", "The glyph's text with Custom text.", "SYSTEM ERROR", 12).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CorruptStyle.this.glyphs.get() && CorruptStyle.this.glyphSet.get() == GlyphSet.CUSTOM;
            }
        }));
    }

    @Override
    public void start(HitFx fx) {
        boolean calm = Glitch.reduceFlashing() && !fx.preview && fx.entityId != -1;
        boolean burst = true;
        if (calm) {
            long now = GameClock.nanos();
            for (int i = 0; i < 16; ++i) {
                if (this.lastTarget[i] != fx.entityId || this.lastBurst[i] == 0L || now - this.lastBurst[i] >= 500000000L) continue;
                burst = false;
                break;
            }
            if (burst) {
                int slot = -1;
                for (int i = 0; i < 16; ++i) {
                    if (this.lastTarget[i] != fx.entityId || this.lastBurst[i] == 0L) continue;
                    slot = i;
                    break;
                }
                if (slot < 0) {
                    slot = this.lastNext;
                    this.lastNext = (this.lastNext + 1) % 16;
                }
                this.lastTarget[slot] = fx.entityId;
                this.lastBurst[slot] = now;
            }
        }
        fx.data = burst ? Boolean.TRUE : Boolean.FALSE;
    }

    private float envelope(HitFx fx, double t) {
        if (fx.data != Boolean.TRUE) {
            return 0.0f;
        }
        float e = CorruptStyle.burstShape(t);
        if (fx.crit && !Glitch.reduceFlashing()) {
            e = Math.max(e, 1.35f * CorruptStyle.burstShape(t - 0.08));
        }
        return e * this.intensity.getFloat() / 100.0f;
    }

    private static float burstShape(double t) {
        if (t < 0.0 || t > 0.15) {
            return 0.0f;
        }
        float in = Easing.smoothstep(0.0f, 0.01f, (float)t);
        float out = 1.0f - Easing.smoothstep(0.11f, 0.15f, (float)t);
        float flick = 0.75f + 0.25f * Glitch.hash((int)Math.floor(t / 0.04), 7);
        return in * out * flick;
    }

    private void screenDir(HitFx fx, Camera cam, double[] out) {
        double sx = fx.basis.fx * cam.rightX + fx.basis.fy * cam.rightY + fx.basis.fz * cam.rightZ;
        double sy = fx.basis.fx * cam.upX + fx.basis.fy * cam.upY + fx.basis.fz * cam.upZ;
        double l = Math.sqrt(sx * sx + sy * sy);
        if (l < 0.25) {
            sx = fx.hit.side >= 0 ? 1.0 : -1.0;
            sy = 0.0;
            l = 1.0;
        }
        out[0] = sx / l;
        out[1] = sy / l;
    }

    @Override
    public int passes(HitFx fx) {
        return FxPass.TRANSLUCENT.bit() | FxPass.GLOW.bit();
    }

    @Override
    public void renderPass(HitFx fx, FxFrame f, FxPass pass) {
        float alpha = fx.alpha();
        if (alpha <= 0.003f) {
            return;
        }
        double t = fx.styleTime();
        Camera cam = Vfx.camera();
        this.screenDir(fx, cam, this.dir);
        float env = this.envelope(fx, t);
        int seed = fx.seed + (int)Math.floor(t / 0.04) * 7919;
        if (pass == FxPass.GLOW) {
            this.channels(fx, f, cam, env, seed, alpha);
        } else {
            this.crisp(fx, f, cam, t, env, seed, alpha);
        }
    }

    private void channels(HitFx fx, FxFrame f, Camera cam, float env, int seed, float alpha) {
        PoseSnapshot pose = fx.hit.pose;
        if (!pose.valid || env <= 0.01f) {
            return;
        }
        double s = CorruptStyle.scale(fx);
        double d = (0.02 + 0.12 * (double)this.split.getFloat() / 100.0) * s * (0.4 + 0.6 * (double)env);
        double sx = (cam.rightX * this.dir[0] + cam.upX * this.dir[1]) * d;
        double sy = (cam.rightY * this.dir[0] + cam.upY * this.dir[1]) * d;
        double sz = (cam.rightZ * this.dir[0] + cam.upZ * this.dir[1]) * d;
        this.look.reset();
        this.look.fill = 0.32f;
        this.look.rim = 0.0f;
        this.look.inflate = 0.1f;
        double ex = f.rx(fx.ix()) - cam.posX;
        double ey = f.ry(fx.iy()) - cam.posY;
        double ez = f.rz(fx.iz()) - cam.posZ;
        this.look.pullDistance = Math.max(0.3, Math.sqrt(ex * ex + ey * ey + ez * ez) - 0.12);
        float soft = Glitch.reduceFlashing() ? 0.6f : 1.0f;
        Silhouette.drawGlitch(pose, f.viewX, f.viewY, f.viewZ, this.look, this.color.getColor(0.5f), this.channelB.getColor(0.5f), sx, sy, sz, this.slices.getInt(), seed, (float)(0.12 * s * (double)env), alpha * soft * Math.min(1.0f, env * 1.3f), !f.preview);
    }

    private void crisp(HitFx fx, FxFrame f, Camera cam, double t, float env, int seed, float alpha) {
        float k;
        double s = CorruptStyle.scale(fx);
        double px = f.rx(fx.ix() - fx.basis.fx * 0.15);
        double py = f.ry(fx.iy() - fx.basis.fy * 0.15);
        double pz = f.rz(fx.iz() - fx.basis.fz * 0.15);
        this.plane.set(px, py, pz, cam.rightX, cam.rightY, cam.rightZ, cam.upX, cam.upY, cam.upZ);
        int ca = this.color.getColor(0.5f);
        int cb = this.channelB.getColor(0.5f);
        int cg = this.glyphColor.getColor(0.5f);
        double d = (0.004 + 0.04 * (double)this.split.getFloat() / 100.0) * s * (0.35 + 0.65 * (double)env);
        float peak = Glitch.reduceFlashing() ? 0.6f : 0.92f;
        double w = 0.32 * s;
        double h = 0.4 * s;
        if (env > 0.01f) {
            Glitch.blocks(this.plane, seed, env, w, h, d, alpha, ca, cb, cg, peak);
        }
        float fade = 1.0f - Easing.smoothstep(0.25f, fx.life / fx.timeScale, (float)t);
        if (this.pixelSort.get()) {
            k = Math.max(env, 0.6f * fade * (float)Math.min(1.0, t / 0.05) * this.intensity.getFloat() / 100.0f);
            Glitch.streaks(this.plane, fx.seed, k, 6, w * 0.8, 0.0, 0.6 * s * (double)Easing.clamp01((float)(t / 0.2)), alpha * fade, ca, cb, cg);
        }
        if (this.glyphs.get()) {
            this.glyph(fx, t, s, d, alpha * fade, ca, cb, cg);
        }
        if (t >= 0.15 && t <= 0.25) {
            k = (float)((t - 0.15) / 0.1);
            double top = f.ry(fx.anchor.feetY() + (double)fx.hit.height + 0.1) - py;
            double bottom = f.ry(fx.anchor.feetY()) - py;
            double v = top + (bottom - top) * (double)k;
            double half = (double)fx.hit.width * 0.7 + 0.1;
            float a = alpha * (float)Math.sin(Math.PI * (double)k) * (Glitch.reduceFlashing() ? 0.5f : 0.9f);
            this.plane.splitRect(-half, v - 0.006 * s, half, v + 0.006 * s, d, Glitch.alphaOf(ca, a * 0.6f), Glitch.alphaOf(cb, a * 0.6f), Glitch.alphaOf(cg, a));
        }
    }

    private void glyph(HitFx fx, double t, double s, double d, float a, int ca, int cb, int cg) {
        CharSequence str;
        if (a <= 0.003f || t < 0.01) {
            return;
        }
        if (fx.crit) {
            str = "CRIT";
        } else {
            switch (this.glyphSet.get()) {
                case HEX: {
                    this.hexText.setLength(0);
                    this.hexText.append('0').append('x').append(HEX_DIGITS.charAt((int)(Glitch.hash(fx.seed, 1) * 16.0f))).append(HEX_DIGITS.charAt((int)(Glitch.hash(fx.seed, 2) * 16.0f)));
                    str = this.hexText;
                    break;
                }
                case BLOCKS: {
                    str = BLOCKS[(int)(Glitch.hash(fx.seed, 3) * (float)BLOCKS.length) % BLOCKS.length];
                    break;
                }
                case CUSTOM: {
                    str = this.text.get();
                    break;
                }
                default: {
                    str = ERRORS[(int)(Glitch.hash(fx.seed, 4) * (float)ERRORS.length) % ERRORS.length];
                }
            }
        }
        if (str == null || str.length() == 0) {
            return;
        }
        double gh = 0.13 * s * (fx.crit ? 1.25 : 1.0);
        float pop = Easing.outBack(Easing.clamp01((float)(t / 0.05)), 2.5f);
        double width = Glitch.textWidth(str) * gh;
        double side = fx.hit.side >= 0 ? 1.0 : -1.0;
        double u = side > 0.0 ? (double)fx.hit.width * 0.6 + 0.12 : -((double)fx.hit.width * 0.6 + 0.12) - width;
        double v = 0.18 * s;
        double jitter = this.envelope(fx, t) > 0.2f ? ((double)Glitch.hash(fx.seed + (int)(t / 0.04), 17) - 0.5) * 0.06 : 0.0;
        float ga = a * Easing.clamp01(pop);
        this.plane.splitText(Glitch.atlas(), str, u + jitter, v, gh * (double)pop, d, Glitch.alphaOf(ca, ga * 0.7f), Glitch.alphaOf(cb, ga * 0.7f), Glitch.alphaOf(cg, ga * 0.95f));
    }

    @Override
    public String stateForTest(HitFx fx) {
        double t = fx.styleTime();
        Object[] objectArray = new Object[7];
        objectArray[0] = t;
        objectArray[1] = Float.valueOf(this.envelope(fx, t));
        Object object = objectArray[2] = fx.data == Boolean.TRUE ? "" : " (held back: Reduce Flashing)";
        objectArray[3] = t < 0.15 ? "bursting" : (t < 0.25 ? "sweeping" : "fading");
        objectArray[4] = fx.hit.pose.valid ? "frozen" : "none";
        objectArray[5] = this.slices.getInt();
        objectArray[6] = Glitch.reduceFlashing() ? "on" : "off";
        return String.format(Locale.ROOT, "t %.3f s: glitch %.2f%s, %s, pose %s, slices %d, reduce flashing %s", objectArray);
    }

    public static enum GlyphSet implements Displayable
    {
        ERRORS("Errors", "ERR, NULL, 404..."),
        HEX("Hex", "0x and a byte"),
        BLOCKS("Blocks", "Shade blocks"),
        CUSTOM("Custom text", "Your own text, up to 12 characters");

        private final String displayName;
        private final String description;

        private GlyphSet(String displayName, String description) {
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


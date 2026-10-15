/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Glitch;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.look.BodyLook;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.TextSetting;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class SignalLostStyle
extends KillStyleBase {
    private static final float OFF = 0.25f;
    private static final float TEXT = 0.45f;
    private static final double BURSTS = 3.0;
    private static final double RENOISE = 0.07;
    private static final int MAX_TEXT = 12;
    private static final String[] GLYPHS = new String[]{"ERR", "0x00", "NULL", "404", "SYNC", "\u2593\u2592\u2591", "LOST", "0xFF"};
    public final ColorSetting channelB;
    public final ColorSetting glyphColor;
    public final SliderSetting glitchTime;
    public final SliderSetting intensity;
    public final SliderSetting slices;
    public final BooleanSetting pixelSort;
    public final BooleanSetting glyphs;
    public final ModeSetting<FinalText> finalText;
    public final TextSetting custom;
    private final Glitch.Plane plane = new Glitch.Plane();
    private final Glitch.Bursts bursts = new Glitch.Bursts();

    public SignalLostStyle(KillEffectsModule module) {
        super(module, KillStyle.SIGNAL_LOST, new ColorSetting("signallost.color", "Channel A", "One of the split's two channels.", ColorSetting.Mode.STATIC, -54314, -37990, 1.0));
        this.signature(this.color, -54314);
        this.channelB = this.setting(new ColorSetting("signallost.channelB", "Channel B", "The split's other channel.", ColorSetting.Mode.STATIC, -16718337, -8585269, 1.0).secondary());
        this.signature(this.channelB, -16718337);
        this.glyphColor = this.setting(new ColorSetting("signallost.glyphs", "Glyphs and Line", "The error glyphs, the switch-off's line and dot, and the words.", ColorSetting.Mode.STATIC, -657931, -1, 1.0).secondary());
        this.signature(this.glyphColor, -657931);
        this.glitchTime = this.look(this.setting(new SliderSetting("signallost.glitchTime", "Glitch Time", "How long it glitches before it switches off.", 0.2, 1.5, 0.6, 0.1).unit("s")));
        this.intensity = this.look(this.setting(new SliderSetting("signallost.intensity", "Intensity", "How hard it glitches: the split, the jumps, the blocks.", 0.0, 100.0, 60.0, 5.0).unit("%")));
        this.slices = this.setting(new SliderSetting("signallost.slices", "Slices", "How many bands the body jumps sideways in.", 0.0, 10.0, 6.0, 1.0));
        this.pixelSort = this.setting(new BooleanSetting("signallost.pixelSort", "Pixel Sort", "Blocks of the body drip downward in streaks.", true));
        this.glyphs = this.setting(new BooleanSetting("signallost.glyphsOn", "Glyphs", "Error glyphs flicker round the body.", true));
        this.finalText = this.setting(new ModeSetting<FinalText>("signallost.finalText", "Final Text", "The words left flickering in the air.", FinalText.class, FinalText.NO_SIGNAL).style(ModeSetting.Style.CHIPS));
        this.custom = (TextSetting)this.setting(new TextSetting("signallost.custom", "Custom Text", "Your own words, up to 12 characters.", "GAME OVER", 12).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return SignalLostStyle.this.finalText.get() == FinalText.CUSTOM;
            }
        }));
    }

    private float glitch() {
        return this.glitchTime.getFloat();
    }

    @Override
    public float seconds(KillFx fx) {
        return this.glitch() + 0.25f + (this.finalText.get() == FinalText.NONE ? 0.05f : 0.45f);
    }

    @Override
    public int passes(KillFx fx) {
        return FxPass.SOLID.bit() | FxPass.TRANSLUCENT.bit() | FxPass.GLOW.bit();
    }

    @Override
    public void start(KillFx fx) {
        State s = new State();
        switch (this.finalText.get()) {
            case NO_SIGNAL: {
                s.text = "NO SIGNAL";
                break;
            }
            case ERROR: {
                s.text = "ERROR";
                break;
            }
            case CUSTOM: {
                String c = this.custom.get().trim();
                s.text = c.length() > 12 ? c.substring(0, 12) : c;
                break;
            }
            default: {
                s.text = "";
            }
        }
        fx.data = s;
    }

    private static void aim(KillFx fx, State s, Camera cam) {
        double along;
        double l;
        s.aimed = true;
        double dx = fx.ctx.dirX;
        double dy = fx.ctx.dirY;
        double dz = fx.ctx.dirZ;
        if ((l = Math.sqrt((dx -= cam.forwardX * (along = dx * cam.forwardX + dy * cam.forwardY + dz * cam.forwardZ)) * dx + (dy -= cam.forwardY * along) * dy + (dz -= cam.forwardZ * along) * dz)) < 0.2) {
            dx = cam.rightX;
            dy = cam.rightY;
            dz = cam.rightZ;
            l = 1.0;
        }
        s.sx = dx / l;
        s.sy = dy / l;
        s.sz = dz / l;
    }

    private float off(KillFx fx) {
        return fx.phase(this.glitch(), this.glitch() + 0.25f);
    }

    private float envelope(KillFx fx) {
        float k = this.intensity.getFloat() / 100.0f;
        float burst = this.bursts.at(fx.t, 3.0, fx.seed, Glitch.reduceFlashing());
        float in = Easing.clamp01(fx.t / 0.08f);
        return k * in * (0.35f + 0.65f * burst);
    }

    @Override
    public void renderPass(KillFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        Camera cam = Vfx.camera();
        if (!s.aimed) {
            SignalLostStyle.aim(fx, s, cam);
        }
        if (pass == FxPass.SOLID) {
            this.body(fx, f, s);
        } else if (pass == FxPass.TRANSLUCENT) {
            this.around(fx, f, s, cam);
        } else {
            this.light(fx, f, s, cam);
        }
    }

    private void body(KillFx fx, FxFrame f, State s) {
        float out = this.off(fx);
        boolean calm = Glitch.reduceFlashing();
        float f2 = calm ? 1.0f : 0.55f;
        if (out >= f2) {
            return;
        }
        BodyProxy.Look look = fx.look;
        BodyProxy.Part[] parts = fx.parts;
        for (int i = 0; i < 6; ++i) {
            parts[i].copy(fx.rest[i]);
        }
        float before = look.alpha;
        if (out > 0.0f) {
            if (calm) {
                look.kind = BodyLook.SKIN;
                look.glowAmount = 0.0f;
                look.alpha = 1.0f - out;
            } else {
                double mid = fx.ctx.feetY + 0.95 * (double)fx.size;
                for (BodyProxy.Part p : parts) {
                    p.stretch = Math.max(0.02f, Glitch.crtHeight(out));
                    p.sx = 0.0;
                    p.sy = 1.0;
                    p.sz = 0.0;
                    p.ox = fx.ctx.feetX;
                    p.oy = mid;
                    p.oz = fx.ctx.feetZ;
                }
                look.kind = BodyLook.SKIN;
                look.glow = this.glyphColor.getColor(0.5f) | 0xFF000000;
                look.glowAmount = Math.min(1.0f, 0.3f + out * 2.0f);
            }
            look.sweepTo = null;
            look.dissolve = -1.0f;
            fx.drawBody(f);
            look.glowAmount = 0.0f;
            look.alpha = before;
            RenderState.translucent(true);
            return;
        }
        float e = this.envelope(fx);
        double d = (0.03 + 0.12 * (double)e) * (double)fx.size;
        look.kind = BodyLook.GLITCH;
        look.sweepTo = null;
        look.dissolve = -1.0f;
        look.glitchA = this.color.getColor(0.5f) | 0xFF000000;
        look.glitchB = this.channelB.getColor(0.5f) | 0xFF000000;
        look.glitchX = s.sx * d;
        look.glitchY = s.sy * d;
        look.glitchZ = s.sz * d;
        look.slices = this.slices.getInt();
        look.sliceSeed = fx.seed + (int)Math.floor((double)fx.t / 0.07) * 7919;
        look.sliceShift = (float)((0.04 + 0.16 * (double)e) * (double)fx.size);
        if (fx.crit && fx.t > this.glitch() - 0.15f) {
            double gap = 0.32 * (double)fx.size * (double)Easing.outCubic(fx.phase(this.glitch() - 0.15f, this.glitch() - 0.05f));
            for (int c = -1; c <= 1; ++c) {
                for (int i = 0; i < 6; ++i) {
                    parts[i].copy(fx.rest[i]);
                    parts[i].x += s.sx * gap * (double)c;
                    parts[i].y += s.sy * gap * (double)c;
                    parts[i].z += s.sz * gap * (double)c;
                }
                look.alpha = c == 0 ? 1.0f : 0.75f;
                fx.drawBody(f);
            }
            look.alpha = before;
        } else {
            fx.drawBody(f);
        }
        RenderState.translucent(true);
    }

    private void around(KillFx fx, FxFrame f, State s, Camera cam) {
        float k;
        float alpha = fx.alpha();
        int ca = this.color.getColor(0.5f);
        int cb = this.channelB.getColor(0.5f);
        int cg = this.glyphColor.getColor(0.5f);
        BodyProxy.Part b = fx.rest[1];
        double sc = fx.size;
        double px = f.rx(b.x) - cam.forwardX * 0.35;
        double py = f.ry(b.y + 0.05) - cam.forwardY * 0.35;
        double pz = f.rz(b.z) - cam.forwardZ * 0.35;
        this.plane.set(px, py, pz, cam.rightX, cam.rightY, cam.rightZ, cam.upX, cam.upY, cam.upZ);
        float out = this.off(fx);
        if (out <= 0.0f) {
            float e = this.envelope(fx);
            double d = (0.02 + 0.05 * (double)e) * sc;
            float peak = Glitch.reduceFlashing() ? 0.6f : 0.92f;
            Glitch.blocks(this.plane, this.bursts.seed, Easing.clamp01(e * 1.4f), 0.45 * sc, 1.0 * sc, d, alpha, ca, cb, cg, peak);
            Glitch.scanlines(this.plane, fx.t, 1.5, 0.5 * sc, 1.05 * sc, alpha, e, cg, ca, cb);
            if (this.pixelSort.get()) {
                float k2 = Easing.clamp01(fx.t / 0.25f) * (0.4f + 0.6f * e);
                Glitch.streaks(this.plane, fx.seed + (int)Math.floor((double)fx.t / 0.12), k2, 7, 0.38 * sc, 0.3 * sc, 1.1 * sc, alpha, ca, cb, cg);
            }
            if (this.glyphs.get()) {
                this.glyphs(fx, sc, d, alpha, ca, cb, cg);
            }
        }
        if (!s.text.isEmpty() && (k = fx.phase(this.glitch() + 0.25f, this.glitch() + 0.25f + 0.45f)) > 0.0f && k < 1.0f) {
            boolean on;
            boolean bl = on = Glitch.hash((int)Math.floor((double)fx.t / 0.045), fx.seed) > 0.22f || k > 0.25f && k < 0.75f;
            if (on) {
                double gh = 0.26 * sc;
                double w = Glitch.textWidth(s.text) * gh;
                float a = alpha * (1.0f - Easing.smoothstep(0.75f, 1.0f, k));
                double d = 0.012 * sc * (1.0 + 2.0 * (double)Glitch.hash((int)Math.floor((double)fx.t / 0.06), fx.seed + 3));
                this.plane.splitText(Glitch.atlas(), s.text, -w * 0.5, -gh * 0.3, gh, d, Glitch.alphaOf(ca, a * 0.7f), Glitch.alphaOf(cb, a * 0.7f), Glitch.alphaOf(cg, a));
            }
        }
    }

    private void glyphs(KillFx fx, double sc, double d, float alpha, int ca, int cb, int cg) {
        int n = fx.lod ? 1 : 3;
        int slot = (int)Math.floor((double)fx.t / 0.15);
        for (int i = 0; i < n; ++i) {
            float h = Glitch.hash(slot * 31 + i, fx.seed);
            if (h < 0.3f) continue;
            String g = GLYPHS[(int)(Glitch.hash(slot + i * 7, fx.seed + 1) * (float)GLYPHS.length) % GLYPHS.length];
            double gh = (0.1 + 0.06 * (double)Glitch.hash(i, slot)) * sc;
            double u = (double)((double)Glitch.hash(slot, i * 3 + fx.seed) < 0.5 ? -1 : 1) * (0.42 + 0.3 * (double)Glitch.hash(i, slot + 9)) * sc;
            double v = ((double)Glitch.hash(slot + 5, i) * 1.8 - 0.8) * sc;
            this.plane.splitText(Glitch.atlas(), g, u - Glitch.textWidth(g) * gh * 0.5, v, gh, d, Glitch.alphaOf(ca, alpha * 0.6f), Glitch.alphaOf(cb, alpha * 0.6f), Glitch.alphaOf(cg, alpha * 0.9f));
        }
    }

    private void light(KillFx fx, FxFrame f, State s, Camera cam) {
        float dot;
        float out = this.off(fx);
        if (out <= 0.45f || out >= 1.0f || Glitch.reduceFlashing()) {
            return;
        }
        int cg = this.glyphColor.getColor(0.5f);
        float alpha = fx.alpha();
        BodyProxy.Part b = fx.rest[1];
        double x = f.rx(fx.ctx.feetX) - cam.forwardX * 0.3;
        double y = f.ry(fx.ctx.feetY + 0.95 * (double)fx.size) - cam.forwardY * 0.3;
        double z = f.rz(fx.ctx.feetZ) - cam.forwardZ * 0.3;
        this.plane.set(x, y, z, cam.rightX, cam.rightY, cam.rightZ, cam.upX, cam.upY, cam.upZ);
        double w = 0.55 * (double)fx.size * (double)Glitch.crtWidth(out);
        double h = 0.012 * (double)fx.size;
        if (w > 0.004) {
            this.plane.rect(-w, -h, w, h, Glitch.alphaOf(cg, alpha));
            Vfx.sprite(Textures.GLOW, x, y, z, w * 2.2, 0.0f, SignalLostStyle.alpha(cg, 0.35f * alpha));
        }
        if ((dot = Glitch.crtDot(out)) > 0.01f) {
            Vfx.sprite(Textures.GLOW, x, y, z, 0.35 * (double)fx.size, 0.0f, SignalLostStyle.core(cg, dot * alpha));
            Vfx.sprite(Textures.FLARE, x, y, z, 0.5 * (double)fx.size, 0.0f, SignalLostStyle.alpha(cg, 0.6f * dot * alpha));
        }
    }

    @Override
    public String stateForTest(KillFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float out = this.off(fx);
        String phase = out <= 0.0f ? "glitching" : (out < 0.55f ? "down to a line" : (out < 1.0f ? "a dot" : "the words"));
        return String.format(Locale.ROOT, "%s; glitch %.1f s, envelope %.2f, %d slices, pixel sort %s, glyphs %s, words \"%s\"%s%s", phase, Float.valueOf(this.glitch()), Float.valueOf(this.envelope(fx)), this.slices.getInt(), this.pixelSort.get() ? "on" : "off", this.glyphs.get() ? "on" : "off", s.text, fx.crit ? ", crit copies" : "", Glitch.reduceFlashing() ? ", Reduce Flashing" : "");
    }

    private static final class State {
        String text;
        double sx;
        double sy;
        double sz;
        boolean aimed;

        private State() {
        }
    }

    public static enum FinalText implements Displayable
    {
        NO_SIGNAL("No signal", "NO SIGNAL"),
        ERROR("Error", "ERROR"),
        CUSTOM("Custom text", "Your own, up to 12 characters"),
        NONE("None", "Nothing");

        private final String displayName;
        private final String description;

        private FinalText(String displayName, String description) {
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


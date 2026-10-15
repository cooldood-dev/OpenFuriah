/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.misc;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

final class SaturationLooksWidget
extends Widget {
    private static final String LABEL = "Looks";
    private final MiscModule misc;
    private final float[] hover = new float[MiscModule.LOOK_NAMES.length];
    private final float[] chipX = new float[MiscModule.LOOK_NAMES.length];
    private final float[] chipY = new float[MiscModule.LOOK_NAMES.length];
    private final float[] chipW = new float[MiscModule.LOOK_NAMES.length];
    private float laidOutW = -1.0f;
    private float laidOutTs;
    private int lines = 1;

    SaturationLooksWidget(MiscModule misc) {
        this.misc = misc;
    }

    private static float rowH() {
        return Density.compact() ? Density.row() + 2.0f : 26.0f;
    }

    private static float chipH() {
        return Density.compact() ? Density.control() + 1.0f : 20.0f;
    }

    private static float chipText() {
        return Density.dense() ? 7.6f : (Density.compact() ? 8.0f : 9.0f);
    }

    private void layout() {
        float ts = SaturationLooksWidget.chipText();
        if (Math.abs(this.laidOutW - this.w) < 0.01f && this.laidOutW > 0.0f && this.laidOutTs == ts) {
            return;
        }
        this.laidOutW = this.w;
        this.laidOutTs = ts;
        float gap = 4.0f;
        float cx = this.x;
        float line = 0.0f;
        for (int i = 0; i < this.chipW.length; ++i) {
            this.chipW[i] = Ui.width(MiscModule.LOOK_NAMES[i], ts) + 18.0f;
            if (cx > this.x && cx + this.chipW[i] > this.x + this.w) {
                cx = this.x;
                line += 1.0f;
            }
            this.chipX[i] = cx - this.x;
            this.chipY[i] = line;
            cx += this.chipW[i] + gap;
        }
        this.lines = (int)line + 1;
    }

    @Override
    public float height() {
        this.layout();
        return SaturationLooksWidget.rowH() + (float)this.lines * (SaturationLooksWidget.chipH() + 4.0f) + 2.0f;
    }

    private int chipAt(float mx, float my) {
        this.layout();
        float ch = SaturationLooksWidget.chipH();
        for (int i = 0; i < this.chipW.length; ++i) {
            float cx = this.x + this.chipX[i];
            float cy = this.y + SaturationLooksWidget.rowH() + this.chipY[i] * (ch + 4.0f);
            if (!(mx >= cx) || !(mx < cx + this.chipW[i]) || !(my >= cy) || !(my < cy + ch)) continue;
            return i;
        }
        return -1;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.layout();
        float ts = SaturationLooksWidget.chipText();
        float ch = SaturationLooksWidget.chipH();
        int lit = this.misc.currentLook();
        Ui.textMiddle(LABEL, this.x, this.y + SaturationLooksWidget.rowH() / 2.0f, Density.text(), Theme.TEXT, false);
        if (lit < 0) {
            Ui.textMiddle("\u00b7 your own", this.x + Ui.width(LABEL, Density.text()) + 6.0f, this.y + SaturationLooksWidget.rowH() / 2.0f, Density.small(), Theme.TEXT_MUTED, false);
        }
        int over = this.chipAt(mx, my);
        for (int i = 0; i < this.chipW.length; ++i) {
            this.hover[i] = Easing.approach(this.hover[i], over == i ? 1.0f : 0.0f, 16.0f, dt);
            float cx = this.x + this.chipX[i];
            float cy = this.y + SaturationLooksWidget.rowH() + this.chipY[i] * (ch + 4.0f);
            boolean on = lit == i;
            Ui.registerControl(cx, cy, this.chipW[i], ch, "look " + MiscModule.LOOK_NAMES[i]);
            if (on) {
                Ui.roundRect(cx, cy, this.chipW[i], ch, ch / 2.0f, ColorUtil.lerp(Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, this.hover[i]));
                Ui.accentOutline(cx, cy, this.chipW[i], ch, ch / 2.0f, 1.0f, accent);
            } else {
                Ui.surface(cx, cy, this.chipW[i], ch, ch / 2.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hover[i]));
            }
            String n = MiscModule.LOOK_NAMES[i];
            Ui.textMiddle(n, cx + (this.chipW[i] - Ui.width(n, ts)) / 2.0f, cy + ch / 2.0f, ts, on ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hover[i]), false);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0) {
            return false;
        }
        int i = this.chipAt(mx, my);
        if (i < 0) {
            return false;
        }
        this.misc.applyLook(i);
        ModSounds.gui(Sfx.SELECT);
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        int i = this.chipAt(mx, my);
        if (i >= 0) {
            int[] v = MiscModule.LOOKS[i];
            return MiscModule.LOOK_NAMES[i] + ": Saturation " + v[0] + "%, Contrast " + v[1] + "%, Vibrance " + v[2] + "% (turns Saturation on)";
        }
        return this.contains(mx, my) ? "One-click starting points for the sliders below; you can fine-tune them after" : null;
    }
}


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
import java.util.Locale;

final class TimePresetsWidget
extends Widget {
    private static final String LABEL = "Presets";
    private final MiscModule misc;
    private final float[] hover = new float[MiscModule.TIME_PRESET_NAMES.length];
    private final float[] chipX = new float[this.hover.length];
    private final float[] chipY = new float[this.hover.length];
    private final float[] chipW = new float[this.hover.length];
    private float laidOutW = -1.0f;
    private float laidOutTs;
    private int lines = 1;

    TimePresetsWidget(MiscModule misc) {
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

    private static String label(int i) {
        return MiscModule.TIME_PRESET_NAMES[i] + " " + TimePresetsWidget.clock(MiscModule.TIME_PRESETS[i]);
    }

    static String clock(int minute) {
        return String.format(Locale.ROOT, "%02d:%02d", minute / 60, minute % 60);
    }

    private void layout() {
        float ts = TimePresetsWidget.chipText();
        if (Math.abs(this.laidOutW - this.w) < 0.01f && this.laidOutW > 0.0f && this.laidOutTs == ts) {
            return;
        }
        this.laidOutW = this.w;
        this.laidOutTs = ts;
        float gap = 4.0f;
        float cx = this.x;
        float line = 0.0f;
        for (int i = 0; i < this.chipW.length; ++i) {
            this.chipW[i] = Ui.width(TimePresetsWidget.label(i), ts) + 18.0f;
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
        return TimePresetsWidget.rowH() + (float)this.lines * (TimePresetsWidget.chipH() + 4.0f) + 2.0f;
    }

    private int chipAt(float mx, float my) {
        this.layout();
        float ch = TimePresetsWidget.chipH();
        for (int i = 0; i < this.chipW.length; ++i) {
            float cx = this.x + this.chipX[i];
            float cy = this.y + TimePresetsWidget.rowH() + this.chipY[i] * (ch + 4.0f);
            if (!(mx >= cx) || !(mx < cx + this.chipW[i]) || !(my >= cy) || !(my < cy + ch)) continue;
            return i;
        }
        return -1;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.layout();
        float ts = TimePresetsWidget.chipText();
        float ch = TimePresetsWidget.chipH();
        int lit = this.misc.currentTimePreset();
        Ui.textMiddle(LABEL, this.x, this.y + TimePresetsWidget.rowH() / 2.0f, Density.text(), Theme.TEXT, false);
        int over = this.chipAt(mx, my);
        for (int i = 0; i < this.chipW.length; ++i) {
            this.hover[i] = Easing.approach(this.hover[i], over == i ? 1.0f : 0.0f, 16.0f, dt);
            float cx = this.x + this.chipX[i];
            float cy = this.y + TimePresetsWidget.rowH() + this.chipY[i] * (ch + 4.0f);
            boolean on = lit == i;
            Ui.registerControl(cx, cy, this.chipW[i], ch, "time preset " + MiscModule.TIME_PRESET_NAMES[i]);
            if (on) {
                Ui.roundRect(cx, cy, this.chipW[i], ch, ch / 2.0f, ColorUtil.lerp(Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, this.hover[i]));
                Ui.accentOutline(cx, cy, this.chipW[i], ch, ch / 2.0f, 1.0f, accent);
            } else {
                Ui.surface(cx, cy, this.chipW[i], ch, ch / 2.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hover[i]));
            }
            String n = TimePresetsWidget.label(i);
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
        this.misc.applyTimePreset(i);
        ModSounds.gui(Sfx.SELECT);
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        int i = this.chipAt(mx, my);
        if (i >= 0) {
            return MiscModule.TIME_PRESET_NAMES[i] + ": sets the Time to " + TimePresetsWidget.clock(MiscModule.TIME_PRESETS[i]) + " (turns the Time Changer on)";
        }
        return this.contains(mx, my) ? "One click sets the Time; drag the slider above for any other" : null;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.ChoiceControl;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ModeSetting;

public final class ChipsWidget
extends Widget {
    private static final float CHIP_H = 20.0f;
    private static final float GAP = 5.0f;
    private static final float TEXT = 8.8f;
    private final ModeSetting<?> setting;
    private final String[] labels;
    private final float[] chipX;
    private final float[] chipY;
    private final float[] chipW;
    private final float[] chipHover;
    private float chipsH = 20.0f;
    private final ChoiceControl choice;

    public ChipsWidget(ModeSetting<?> setting) {
        this.setting = setting;
        Enum[] values = setting.getValues();
        this.labels = new String[values.length];
        for (int i = 0; i < values.length; ++i) {
            this.labels[i] = ModeSetting.displayName(values[i]);
        }
        this.chipX = new float[this.labels.length];
        this.chipY = new float[this.labels.length];
        this.chipW = new float[this.labels.length];
        this.chipHover = new float[this.labels.length];
        this.choice = new ChoiceControl(setting, this.labels);
    }

    @Override
    public float height() {
        if (Density.compact()) {
            return Density.row();
        }
        return 22.0f + this.chipsH + 6.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private void layout() {
        float cx = this.x;
        float cy = this.y + 22.0f;
        for (int i = 0; i < this.labels.length; ++i) {
            float cw = Ui.width(this.labels[i], 8.8f) + 18.0f;
            if (cx > this.x && cx + cw > this.x + this.w) {
                cx = this.x;
                cy += 25.0f;
            }
            this.chipX[i] = cx;
            this.chipY[i] = cy;
            this.chipW[i] = cw;
            cx += cw + 5.0f;
        }
        this.chipsH = cy - (this.y + 22.0f) + 20.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        if (Density.compact()) {
            this.animateHover(this.contains(mx, my), dt);
            this.choice.render(this, this.setting.getLabel(), null, this.hover, mx, my, dt, accent);
            return;
        }
        this.layout();
        Ui.text(this.setting.getLabel(), this.x, this.y + 4.0f, 10.0f, Theme.TEXT);
        int selected = this.setting.getIndex();
        for (int i = 0; i < this.labels.length; ++i) {
            boolean sel;
            boolean over = mx >= this.chipX[i] && mx < this.chipX[i] + this.chipW[i] && my >= this.chipY[i] && my < this.chipY[i] + 20.0f;
            this.chipHover[i] = Easing.approach(this.chipHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            boolean bl = sel = i == selected;
            if (sel) {
                Ui.roundRect(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, Theme.ACCENT_SOFT);
                Ui.accentOutline(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, 1.0f, accent);
            } else {
                Ui.surface(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.chipHover[i]));
            }
            int text = sel ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.chipHover[i]);
            Ui.textMiddle(this.labels[i], this.chipX[i] + 9.0f, this.chipY[i] + 10.0f, 8.8f, text, sel);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (Density.compact()) {
            return this.choice.mouseDown(this, mx, my, button);
        }
        if (!this.contains(mx, my) || button != 0) {
            return false;
        }
        for (int i = 0; i < this.labels.length; ++i) {
            if (!(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 20.0f)) continue;
            this.setting.setIndex(i);
            return true;
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (Density.compact()) {
            return this.choice.tooltip(this, mx, my);
        }
        if (!this.contains(mx, my)) {
            return null;
        }
        Enum[] values = this.setting.getValues();
        for (int i = 0; i < this.labels.length; ++i) {
            if (!(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 20.0f)) continue;
            String d = ModeSetting.description(values[i]);
            return d.isEmpty() ? this.setting.getDescription() : d;
        }
        return this.setting.getDescription();
    }
}


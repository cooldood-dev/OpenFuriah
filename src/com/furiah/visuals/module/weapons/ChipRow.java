/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;

final class ChipRow {
    static final float H = 20.0f;
    static final float GAP = 5.0f;
    static final float TEXT = 8.8f;
    private static final int MAX = 48;
    final float[] cx = new float[48];
    final float[] cy = new float[48];
    final float[] cw = new float[48];
    final float[] hover = new float[48];
    int count;
    float height = 20.0f;

    ChipRow() {
    }

    float layout(float x, float y, float w, String[] labels, boolean[] dots) {
        this.count = Math.min(48, labels.length);
        float px = x;
        float py = y;
        for (int i = 0; i < this.count; ++i) {
            float pw = Ui.width(labels[i], 8.8f) + 18.0f + (dots != null && dots[i] ? 12.0f : 0.0f);
            if (px > x && px + pw > x + w) {
                px = x;
                py += 25.0f;
            }
            this.cx[i] = px;
            this.cy[i] = py;
            this.cw[i] = pw;
            px += pw + 5.0f;
        }
        this.height = this.count == 0 ? 0.0f : py - y + 20.0f;
        return this.height;
    }

    float layoutFixed(float x, float y, int n, float pw) {
        this.count = Math.min(48, n);
        for (int i = 0; i < this.count; ++i) {
            this.cx[i] = x + (float)i * (pw + 5.0f);
            this.cy[i] = y;
            this.cw[i] = pw;
        }
        this.height = this.count == 0 ? 0.0f : 20.0f;
        return this.height;
    }

    int at(float mx, float my) {
        for (int i = 0; i < this.count; ++i) {
            if (!(mx >= this.cx[i]) || !(mx < this.cx[i] + this.cw[i]) || !(my >= this.cy[i]) || !(my < this.cy[i] + 20.0f)) continue;
            return i;
        }
        return -1;
    }

    void draw(String[] labels, boolean[] selected, boolean[] enabled, int[] dotColors, float mx, float my, float dt, int accent) {
        for (int i = 0; i < this.count; ++i) {
            boolean on = enabled == null || enabled[i];
            boolean over = on && mx >= this.cx[i] && mx < this.cx[i] + this.cw[i] && my >= this.cy[i] && my < this.cy[i] + 20.0f;
            this.hover[i] = Easing.approach(this.hover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            boolean sel = selected != null && selected[i];
            Ui.registerControl(this.cx[i], this.cy[i], this.cw[i], 20.0f, "chip " + labels[i]);
            Ui.pushAlpha(on ? 1.0f : 0.4f);
            if (sel) {
                Ui.roundRect(this.cx[i], this.cy[i], this.cw[i], 20.0f, 10.0f, ColorUtil.lerp(Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, this.hover[i]));
                Ui.accentOutline(this.cx[i], this.cy[i], this.cw[i], 20.0f, 10.0f, 1.0f, accent);
            } else {
                Ui.surface(this.cx[i], this.cy[i], this.cw[i], 20.0f, 10.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hover[i]));
            }
            float tx = this.cx[i] + 9.0f;
            if (dotColors != null && dotColors[i] != 0) {
                Ui.circle(tx + 3.5f, this.cy[i] + 10.0f, 3.6f, dotColors[i] | 0xFF000000);
                Ui.outline(tx, this.cy[i] + 10.0f - 3.6f, 7.2f, 7.2f, 3.6f, 0.6f, Theme.OUTLINE_HOVER);
                tx += 12.0f;
            }
            int text = sel ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hover[i]);
            Ui.textMiddle(labels[i], tx, this.cy[i] + 10.0f, 8.8f, text, sel);
            Ui.popAlpha();
        }
    }
}


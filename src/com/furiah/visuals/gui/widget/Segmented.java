/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;

public final class Segmented {
    private float highlight = -1.0f;
    private float shown = -1.0f;
    private float[] hover = new float[0];

    public void render(float x, float y, float w, float h, String[] labels, int selected, float mx, float my, float dt, int accent) {
        int n = labels.length;
        if (this.hover.length != n) {
            this.hover = new float[n];
        }
        if (selected >= 0) {
            float f = this.highlight = this.highlight < 0.0f ? (float)selected : Easing.approach(this.highlight, selected, 16.0f, dt);
        }
        this.shown = this.shown < 0.0f ? (selected >= 0 ? 1.0f : 0.0f) : Easing.approach(this.shown, selected >= 0 ? 1.0f : 0.0f, 16.0f, dt);
        float ow = w / (float)n;
        Ui.registerControl(x, y, w, h, "segmented " + (n > 0 ? labels[0] : ""));
        Ui.surface(x, y, w, h, 6.0f, Theme.SURFACE);
        float hx = x + Math.max(0.0f, this.highlight) * ow;
        if (this.shown > 0.01f) {
            Ui.roundRect(hx + 2.0f, y + 2.0f, ow - 4.0f, h - 4.0f, 4.5f, ColorUtil.withAlpha(Theme.ACCENT_SOFT, this.shown));
            if (this.shown > 0.99f) {
                Ui.accentOutline(hx + 2.0f, y + 2.0f, ow - 4.0f, h - 4.0f, 4.5f, 1.0f, accent);
            } else {
                Ui.outline(hx + 2.0f, y + 2.0f, ow - 4.0f, h - 4.0f, 4.5f, 1.0f, ColorUtil.withAlpha(accent, this.shown));
            }
        }
        for (int i = 0; i < n; ++i) {
            float ox = x + (float)i * ow;
            boolean over = mx >= ox && mx < ox + ow && my >= y && my < y + h;
            this.hover[i] = Easing.approach(this.hover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            float closeness = Math.max(0.0f, 1.0f - Math.abs(this.highlight - (float)i)) * this.shown;
            int color = ColorUtil.lerp(ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hover[i] * 0.6f), Theme.TEXT, closeness);
            String label = Ui.ellipsize(labels[i], 9.0f, ow - 6.0f, closeness > 0.5f);
            float tw = closeness > 0.5f ? Ui.widthBold(label, 9.0f) : Ui.width(label, 9.0f);
            Ui.textMiddle(label, ox + (ow - tw) / 2.0f, y + h / 2.0f, 9.0f, color, closeness > 0.5f);
        }
    }

    public static int hit(float x, float y, float w, float h, int count, float mx, float my) {
        if (mx < x || mx >= x + w || my < y || my >= y + h) {
            return -1;
        }
        return Math.min(count - 1, (int)((mx - x) / (w / (float)count)));
    }

    public static float preferredWidth(String[] labels) {
        float max = 0.0f;
        for (String l : labels) {
            max = Math.max(max, Ui.widthBold(l, 9.0f));
        }
        return (float)labels.length * (max + 16.0f);
    }
}


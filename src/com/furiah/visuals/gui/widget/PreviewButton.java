/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;

final class PreviewButton {
    private static final float R = 6.5f;
    private float hover;
    private float cx = -10000.0f;
    private float cy = -10000.0f;

    PreviewButton() {
    }

    void render(float x, float y, float mx, float my, float dt, int accent) {
        this.cx = x;
        this.cy = y;
        this.hover = Easing.approach(this.hover, this.contains(mx, my) ? 1.0f : 0.0f, 18.0f, dt);
        Ui.registerControl(x - 6.5f, y - 6.5f, 13.0f, 13.0f, "\u25b6");
        Ui.circle(x, y, 6.5f, ColorUtil.lerp(Theme.PILL, Theme.ACCENT_SOFT_HOVER, this.hover));
        IslandIcons.drawPlay(x + 0.7f, y, 8.45f, ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hover));
    }

    boolean contains(float mx, float my) {
        float dx = mx - this.cx;
        float dy = my - this.cy;
        return dx * dx + dy * dy <= 72.25f;
    }

    static String tooltip() {
        return "Play it";
    }
}


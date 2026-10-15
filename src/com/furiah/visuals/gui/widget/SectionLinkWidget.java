/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.PageLinkWidget;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

public final class SectionLinkWidget
extends Widget {
    private static final float H = 30.0f;
    private final String title;
    private final String where;
    private final String tooltip;
    private final Runnable go;

    public SectionLinkWidget(String title, String where, String tooltip, Runnable go) {
        this.title = title;
        this.where = where;
        this.tooltip = tooltip;
        this.go = go;
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() + 3.0f : 30.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        boolean over = this.contains(mx, my);
        this.animateHover(over, dt);
        float h = this.height();
        float cy = this.y + h / 2.0f;
        float ts = Density.text();
        Ui.roundRect(this.x - 6.0f, this.y + 2.0f, this.w + 12.0f, h - 4.0f, 8.0f, ColorUtil.lerp(ColorUtil.mulAlpha(Theme.SURFACE, 0.6f), Theme.SURFACE_HOVER, this.hover));
        Ui.registerControl(this.x - 6.0f, this.y + 2.0f, this.w + 12.0f, h - 4.0f, this.title);
        Ui.textMiddle(this.title, this.x + 4.0f, cy, ts, Theme.TEXT, false);
        float tw = Ui.width(this.title, ts);
        Ui.textMiddle(Ui.ellipsize(this.where, Density.small(), Math.max(0.0f, this.w - tw - 30.0f), false), this.x + 4.0f + tw + 10.0f, cy, Density.small(), Theme.TEXT_MUTED, false);
        float ax = this.x + this.w - 8.0f + Easing.outCubic(this.hover) * 2.0f;
        PageLinkWidget.chevron(ax, cy, ColorUtil.lerp(Theme.TEXT_MUTED, accent, 0.35f + 0.65f * this.hover));
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.contains(mx, my)) {
            ModSounds.gui(Sfx.SECTION);
            this.go.run();
            return true;
        }
        return false;
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.contains(mx, my) ? this.tooltip : null;
    }
}


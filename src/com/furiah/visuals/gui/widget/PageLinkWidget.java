/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.layout.LayoutPage;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.Setting;

public final class PageLinkWidget
extends Widget {
    private static final float H = 30.0f;
    private final LayoutPage page;
    private final Runnable open;

    public PageLinkWidget(LayoutPage page, Runnable open) {
        this.page = page;
        this.open = open;
    }

    public LayoutPage page() {
        return this.page;
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() + 3.0f : 30.0f;
    }

    @Override
    public boolean isVisible() {
        for (Setting s : this.page.settings()) {
            if (!s.isVisible()) continue;
            return true;
        }
        return false;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        boolean over = this.contains(mx, my);
        this.animateHover(over, dt);
        float h = this.height();
        float cy = this.y + h / 2.0f;
        float ts = Density.text();
        Ui.roundRect(this.x - 6.0f, this.y + 2.0f, this.w + 12.0f, h - 4.0f, 8.0f, ColorUtil.lerp(ColorUtil.mulAlpha(Theme.SURFACE, 0.6f), Theme.SURFACE_HOVER, this.hover));
        Ui.textMiddle(this.page.title, this.x + 4.0f, cy, ts, Theme.TEXT, false);
        int n = 0;
        for (Setting s : this.page.settings()) {
            if (!s.isVisible()) continue;
            ++n;
        }
        String count = n + (n == 1 ? " setting" : " settings");
        float tw = Ui.width(this.page.title, ts);
        Ui.textMiddle(count, this.x + 4.0f + tw + 10.0f, cy, Density.small(), Theme.TEXT_MUTED, false);
        float ax = this.x + this.w - 8.0f + Easing.outCubic(this.hover) * 2.0f;
        PageLinkWidget.chevron(ax, cy, ColorUtil.lerp(Theme.TEXT_MUTED, accent, 0.35f + 0.65f * this.hover));
    }

    static void chevron(float cx, float cy, int color) {
        for (int k = 0; k <= 4; ++k) {
            float f = (float)k / 4.0f;
            Ui.circle(cx - 2.6f + f * 2.6f, cy - 3.4f + f * 3.4f, 0.75f, color);
            Ui.circle(cx - 2.6f + f * 2.6f, cy + 3.4f - f * 3.4f, 0.75f, color);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.contains(mx, my)) {
            this.open.run();
            return true;
        }
        return false;
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.contains(mx, my) ? (this.page.description != null ? this.page.description : "Open " + this.page.title) : null;
    }
}


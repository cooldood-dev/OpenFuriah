/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import java.util.function.BooleanSupplier;

public final class HintWidget
extends Widget {
    private final String text;
    private final BooleanSupplier due;
    private final Runnable dismissed;
    private boolean closed;
    private float closeHover;

    public HintWidget(String text, BooleanSupplier due, Runnable dismissed) {
        this.text = text;
        this.due = due;
        this.dismissed = dismissed;
    }

    @Override
    public float height() {
        return (Density.compact() ? Density.row() + 4.0f : 28.0f) + 4.0f;
    }

    @Override
    public boolean isVisible() {
        return !this.closed && this.due.getAsBoolean();
    }

    private boolean onClose(float mx, float my) {
        float h = this.height() - 4.0f;
        float cx = this.x + this.w - h / 2.0f;
        float cy = this.y + h / 2.0f;
        return Math.abs(mx - cx) <= h / 2.0f && Math.abs(my - cy) <= h / 2.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float h = this.height() - 4.0f;
        float cy = this.y + h / 2.0f;
        this.closeHover = Easing.approach(this.closeHover, this.onClose(mx, my) ? 1.0f : 0.0f, 16.0f, dt);
        Ui.roundRect(this.x - 6.0f, this.y, this.w + 12.0f, h, h / 2.0f, Theme.ACCENT_FAINT);
        Ui.outline(this.x - 6.0f, this.y, this.w + 12.0f, h, h / 2.0f, 0.8f, Theme.ACCENT_LINE);
        float sx = this.x + 4.0f;
        Ui.line(sx, cy - 3.6f, sx, cy + 3.6f, 1.0f, true, accent);
        Ui.line(sx - 3.6f, cy, sx + 3.6f, cy, 1.0f, true, accent);
        Ui.circle(sx, cy, 1.1f, accent);
        float ts = Density.compact() ? Density.text() : 9.4f;
        Ui.textMiddle(Ui.ellipsize(this.text, ts, this.w - 34.0f, false), this.x + 14.0f, cy, ts, Theme.TEXT, false);
        float bx = this.x + this.w - h / 2.0f;
        int xc = ColorUtil.lerp(Theme.TEXT_MUTED, Theme.TEXT, this.closeHover);
        if (this.closeHover > 0.01f) {
            Ui.circle(bx, cy, h * 0.36f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, this.closeHover));
        }
        Ui.line(bx - 2.6f, cy - 2.6f, bx + 2.6f, cy + 2.6f, 1.0f, true, xc);
        Ui.line(bx - 2.6f, cy + 2.6f, bx + 2.6f, cy - 2.6f, 1.0f, true, xc);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.onClose(mx, my)) {
            this.closed = true;
            this.dismissed.run();
            return true;
        }
        return false;
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.onClose(mx, my) ? "Close this hint" : null;
    }
}


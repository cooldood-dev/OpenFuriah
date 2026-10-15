/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;

public final class ScrollBar {
    public static final float MIN_THUMB = 24.0f;
    public static final float WHEEL_STEP = 42.0f;
    private static final float THIN = 2.5f;
    private static final float WIDE = 5.0f;
    private static final float REACH = 6.0f;
    public float scroll;
    public float target;
    private float content;
    private float view;
    private float x;
    private float y;
    private float h;
    private boolean dragging;
    private float grab;
    private float hover;

    public void update(float contentHeight, float viewHeight, float dt) {
        this.content = contentHeight;
        this.view = viewHeight;
        float max = this.max();
        this.target = ScrollBar.clamp(this.target, 0.0f, max);
        this.scroll = this.dragging ? this.target : Easing.approach(this.scroll, this.target, 18.0f, dt);
        this.scroll = ScrollBar.clamp(this.scroll, 0.0f, max);
    }

    public float max() {
        return Math.max(0.0f, this.content - this.view);
    }

    public boolean isNeeded() {
        return this.max() > 0.5f;
    }

    public boolean isDragging() {
        return this.dragging;
    }

    private float thumbHeight() {
        if (this.content <= 0.0f) {
            return this.h;
        }
        return Math.min(this.h, Math.max(24.0f, this.h * this.view / this.content));
    }

    private float thumbY() {
        float max = this.max();
        return this.y + (this.h - this.thumbHeight()) * (max > 0.0f ? this.scroll / max : 0.0f);
    }

    private boolean nearLine(float mx, float my) {
        return mx >= this.x - 6.0f && mx < this.x + 2.5f + 6.0f && my >= this.y && my < this.y + this.h;
    }

    private boolean onThumb(float mx, float my) {
        float ty = this.thumbY();
        return this.nearLine(mx, my) && my >= ty && my < ty + this.thumbHeight();
    }

    public void draw(float x, float y, float h, float mx, float my, float dt, int accent) {
        this.x = x;
        this.y = y;
        this.h = h;
        if (!this.isNeeded()) {
            this.hover = 0.0f;
            return;
        }
        boolean over = this.dragging || this.nearLine(mx, my);
        this.hover = Easing.approach(this.hover, over ? 1.0f : 0.0f, 16.0f, dt);
        float w = 2.5f + 2.5f * this.hover;
        float lx = x + 1.25f - w / 2.0f;
        Ui.registerControl(lx, y, w, h, "scrollbar");
        Ui.roundRect(lx, y, w, h, w / 2.0f, Theme.SCROLL_TRACK);
        float ty = this.thumbY();
        float th = this.thumbHeight();
        if (this.hover > 0.01f) {
            Ui.glow(x + 1.25f, ty + th / 2.0f, th + 18.0f, ColorUtil.withAlpha(accent, 0.12f * this.hover));
        }
        Ui.roundRect(lx, ty, w, th, w / 2.0f, ColorUtil.lerp(Theme.ACCENT_LINE, Theme.ACCENT, this.hover));
    }

    public boolean mouseDown(float mx, float my) {
        if (!this.isNeeded() || !this.nearLine(mx, my)) {
            return false;
        }
        if (this.onThumb(mx, my)) {
            this.dragging = true;
            this.grab = my - this.thumbY();
        } else {
            float th = this.thumbHeight();
            float travel = this.h - th;
            float f = travel > 0.0f ? ScrollBar.clamp((my - th / 2.0f - this.y) / travel, 0.0f, 1.0f) : 0.0f;
            this.target = f * this.max();
        }
        return true;
    }

    public void mouseDrag(float mx, float my) {
        if (!this.dragging) {
            return;
        }
        float travel = this.h - this.thumbHeight();
        float f = travel > 0.0f ? ScrollBar.clamp((my - this.grab - this.y) / travel, 0.0f, 1.0f) : 0.0f;
        this.target = this.scroll = f * this.max();
    }

    public void mouseUp() {
        this.dragging = false;
    }

    public void wheel(int dWheel) {
        if (dWheel != 0) {
            this.target = ScrollBar.clamp(this.target - Math.signum(dWheel) * 42.0f, 0.0f, this.max());
        }
    }

    public void reveal(float top, float height) {
        if (top < this.target) {
            this.target = ScrollBar.clamp(top, 0.0f, this.max());
        } else if (top + height > this.target + this.view) {
            this.target = ScrollBar.clamp(top + height - this.view, 0.0f, this.max());
        }
    }

    public void jumpTo(float offset) {
        this.target = this.scroll = ScrollBar.clamp(offset, 0.0f, this.max());
    }

    private static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}


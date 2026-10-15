/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.UiProbe;
import com.furiah.visuals.gui.widget.ChipSlot;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class CollapsiblePreview
extends Widget {
    private static final float STRIP_H = 34.0f;
    private static final float CHIP_ROW = 17.0f;
    private static final float CHIP_H = 13.0f;
    private static final float CHIP_TEXT = 7.0f;
    private final Widget inner;
    private final Supplier<Boolean> openState;
    private final Consumer<Boolean> setOpen;
    private float open = -1.0f;
    private float chipHover;

    public CollapsiblePreview(Widget inner, Supplier<Boolean> openState, Consumer<Boolean> setOpen) {
        this.inner = inner;
        this.openState = openState;
        this.setOpen = setOpen;
    }

    public Widget inner() {
        return this.inner;
    }

    public void setOpenForCheck(boolean open) {
        if (this.folding()) {
            this.setOpen.accept(open);
            this.open = open ? 1.0f : 0.0f;
        }
    }

    private boolean folding() {
        return Density.compact();
    }

    private boolean isOpen() {
        return !this.folding() || this.openState.get() != false;
    }

    private float openness() {
        float target = this.isOpen() ? 1.0f : 0.0f;
        return this.open < 0.0f ? target : this.open;
    }

    private float chipRow() {
        return this.folding() && !(this.inner instanceof ChipSlot) ? 17.0f * Easing.outCubic(this.openness()) : 0.0f;
    }

    @Override
    public float height() {
        float full = this.inner.height();
        if (!this.folding()) {
            return full;
        }
        float t = Easing.outCubic(this.openness());
        float strip = Math.min(34.0f, full);
        return strip + (full + 17.0f * (this.inner instanceof ChipSlot ? 0.0f : 1.0f) - strip) * t;
    }

    @Override
    public boolean isVisible() {
        return this.inner.isVisible();
    }

    private static String chipLabel(boolean open) {
        return open ? "Hide" : "Show preview";
    }

    private static float chipW(boolean open) {
        return Ui.width(CollapsiblePreview.chipLabel(open), 7.0f) + 18.0f;
    }

    private float[] chip() {
        float oy;
        boolean o = this.isOpen();
        float cw = CollapsiblePreview.chipW(o);
        float t = Easing.outCubic(this.openness());
        float fx = this.x + this.w - cw - 5.0f;
        float fy = this.y + 5.0f;
        float ox = this.x + this.w - cw;
        if (this.inner instanceof ChipSlot) {
            float[] row = ((ChipSlot)((Object)this.inner)).topRow();
            oy = row[0] + (row[1] - 13.0f) / 2.0f;
        } else {
            oy = this.y + 2.0f;
        }
        return new float[]{fx + (ox - fx) * t, fy + (oy - fy) * t, cw, 13.0f};
    }

    private float innerTop() {
        return this.y + this.chipRow();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        boolean innerMouse;
        float target = this.isOpen() ? 1.0f : 0.0f;
        float f = this.open = this.open < 0.0f ? target : Easing.approach(this.open, target, 12.0f, dt);
        if (this.inner instanceof ChipSlot) {
            ((ChipSlot)((Object)this.inner)).reserveRight(this.folding() ? CollapsiblePreview.chipW(false) : 0.0f);
        }
        float h = this.height();
        float full = this.inner.height();
        float top = this.innerTop();
        float shown = this.y + h - top;
        this.inner.appear = this.appear;
        this.inner.x = this.x;
        this.inner.w = this.w;
        this.inner.y = top - (full - shown) / 2.0f;
        boolean strip = this.folding() && this.open < 0.999f;
        Ui.pushScissor(this.x - 10.0f, top, this.w + 20.0f, shown);
        boolean folded = strip && this.open < 0.5f;
        boolean bl = innerMouse = !folded && my >= top;
        if (folded) {
            UiProbe.pushInert();
        }
        this.inner.render(innerMouse ? mx : -10000.0f, innerMouse ? my : -10000.0f, dt, accent);
        if (folded) {
            UiProbe.popInert();
        }
        Ui.popScissor();
        if (this.folding()) {
            Ui.pushScissor(this.x - 10.0f, this.y, this.w + 20.0f, h);
            float[] c = this.chip();
            boolean over = mx >= c[0] && mx < c[0] + c[2] && my >= c[1] && my < c[1] + c[3];
            boolean overStrip = !this.isOpen() && mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + h;
            this.chipHover = Easing.approach(this.chipHover, over || overStrip ? 1.0f : 0.0f, 16.0f, dt);
            Ui.roundRect(c[0], c[1], c[2], c[3], c[3] / 2.0f, ColorUtil.withAlpha(-16777216, 0.55f + 0.2f * this.chipHover));
            CollapsiblePreview.arrow(c[0] + 8.0f, c[1] + c[3] / 2.0f, this.isOpen(), ColorUtil.lerp(-855638017, accent | 0xFF000000, this.chipHover));
            Ui.textMiddle(CollapsiblePreview.chipLabel(this.isOpen()), c[0] + 14.0f, c[1] + c[3] / 2.0f, 7.0f, -1, false);
            Ui.registerControl(c[0], c[1], c[2], c[3], "preview chip");
            Ui.popScissor();
        }
    }

    private static void arrow(float cx, float cy, boolean up, int color) {
        float d = up ? -1.0f : 1.0f;
        for (int k = 0; k <= 4; ++k) {
            float f = (float)k / 4.0f;
            Ui.circle(cx - 2.6f + f * 2.6f, cy - d * 1.3f + d * f * 2.6f, 0.55f, color);
            Ui.circle(cx + 2.6f - f * 2.6f, cy - d * 1.3f + d * f * 2.6f, 0.55f, color);
        }
    }

    private boolean onChip(float mx, float my) {
        float[] c = this.chip();
        return mx >= c[0] && mx < c[0] + c[2] && my >= c[1] && my < c[1] + c[3];
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            return false;
        }
        if (this.folding() && button == 0 && (!this.isOpen() || this.onChip(mx, my))) {
            boolean now = !this.isOpen();
            this.setOpen.accept(now);
            ModSounds.gui(now ? Sfx.DROPDOWN : Sfx.CLICK);
            return true;
        }
        if (this.folding() && (this.onChip(mx, my) || my < this.innerTop())) {
            return true;
        }
        return this.inner.mouseDown(mx, my, button);
    }

    @Override
    public void mouseDrag(float mx, float my) {
        this.inner.mouseDrag(mx, my);
    }

    @Override
    public void mouseUp(float mx, float my) {
        this.inner.mouseUp(mx, my);
    }

    @Override
    public boolean keyTyped(char c, int key) {
        return this.inner.keyTyped(c, key);
    }

    @Override
    public boolean mouseWheel(float mx, float my, int wheel) {
        return this.isOpen() && this.contains(mx, my) && my >= this.innerTop() && this.inner.mouseWheel(mx, my, wheel);
    }

    @Override
    public boolean isFocused() {
        return this.inner.isFocused();
    }

    @Override
    public boolean isDragging() {
        return this.inner.isDragging();
    }

    @Override
    public void unfocus() {
        this.inner.unfocus();
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        if (this.folding()) {
            if (this.onChip(mx, my)) {
                return this.isOpen() ? "Fold the preview into a strip" : "Show the whole preview";
            }
            if (!this.isOpen()) {
                return "Click to show the whole preview";
            }
            if (my < this.innerTop()) {
                return null;
            }
        }
        return this.inner.tooltip(mx, my);
    }
}


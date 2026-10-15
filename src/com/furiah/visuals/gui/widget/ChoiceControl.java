/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.ChoicePopover;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.gui.widget.PreviewButton;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

final class ChoiceControl {
    private static final int CYCLE_MAX = 6;
    private final ModeSetting<?> setting;
    private final String[] labels;
    private float leftHover;
    private float rightHover;
    private float valueHover;
    private float cx;
    private float cw;
    private float ch;
    private float cy;

    ChoiceControl(ModeSetting<?> setting, String[] labels) {
        this.setting = setting;
        this.labels = labels;
    }

    private boolean cycler() {
        return this.labels.length <= 6;
    }

    private void layout(Widget row) {
        float small = Density.small();
        float max = 0.0f;
        for (String l : this.labels) {
            max = Math.max(max, Ui.widthBold(l, small));
        }
        this.cw = Math.max(this.cycler() ? 64.0f : 72.0f, Math.min(row.w * 0.55f, max + (this.cycler() ? 32.0f : 24.0f)));
        this.cx = row.x + row.w - this.cw;
        this.ch = Density.control();
        this.cy = row.y + Density.row() / 2.0f;
    }

    void render(Widget row, String label, PreviewButton preview, float hover, float mx, float my, float dt, int accent) {
        this.layout(row);
        float h = Density.row();
        float ts = Density.text();
        float small = Density.small();
        if (hover > 0.01f) {
            Ui.roundRect(row.x - 4.0f, row.y, row.w + 8.0f, h, 5.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, hover * 0.8f));
        }
        float room = this.cx - row.x - 8.0f - (preview != null ? 16.0f : 0.0f);
        String shownLabel = Ui.ellipsize(label, ts, room, false);
        Ui.textMiddle(shownLabel, row.x, this.cy, ts, Theme.TEXT, false);
        if (preview != null) {
            preview.render(row.x + Ui.width(shownLabel, ts) + 11.0f, this.cy, mx, my, dt, accent);
        }
        boolean overBox = mx >= this.cx && mx < this.cx + this.cw && my >= this.cy - this.ch / 2.0f - 1.0f && my < this.cy + this.ch / 2.0f + 1.0f;
        boolean overLeft = overBox && this.cycler() && mx < this.cx + 14.0f;
        boolean overRight = overBox && this.cycler() && mx >= this.cx + this.cw - 14.0f;
        this.leftHover = Easing.approach(this.leftHover, overLeft ? 1.0f : 0.0f, 18.0f, dt);
        this.rightHover = Easing.approach(this.rightHover, overRight ? 1.0f : 0.0f, 18.0f, dt);
        this.valueHover = Easing.approach(this.valueHover, overBox && !overLeft && !overRight ? 1.0f : 0.0f, 18.0f, dt);
        Ui.surface(this.cx, this.cy - this.ch / 2.0f, this.cw, this.ch, Math.min(6.0f, this.ch / 2.0f), ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, Math.max(this.valueHover, 0.4f * hover)));
        String value = this.labels[this.setting.getIndex()];
        if (this.cycler()) {
            ChoiceControl.arrow(this.cx + 7.0f, this.cy, -1, ColorUtil.lerp(Theme.TEXT_MUTED, accent, this.leftHover));
            ChoiceControl.arrow(this.cx + this.cw - 7.0f, this.cy, 1, ColorUtil.lerp(Theme.TEXT_MUTED, accent, this.rightHover));
            String v = Ui.ellipsize(value, small, this.cw - 28.0f, true);
            Ui.textMiddle(v, this.cx + (this.cw - Ui.widthBold(v, small)) / 2.0f, this.cy, small, ColorUtil.lerp(Theme.TEXT, accent, this.valueHover * 0.5f), true);
        } else {
            String v = Ui.ellipsize(value, small, this.cw - 22.0f, true);
            Ui.textMiddle(v, this.cx + 7.0f, this.cy, small, ColorUtil.lerp(Theme.TEXT, accent, this.valueHover * 0.5f), true);
            ChoiceControl.down(this.cx + this.cw - 8.0f, this.cy, ColorUtil.lerp(Theme.TEXT_MUTED, accent, this.valueHover));
        }
    }

    private static void arrow(float ax, float ay, int dir, int color) {
        for (int k = 0; k <= 4; ++k) {
            float f = (float)k / 4.0f;
            Ui.circle(ax + (float)dir * (-1.4f + f * 2.8f), ay - 2.8f + f * 2.8f, 0.6f, color);
            Ui.circle(ax + (float)dir * (-1.4f + f * 2.8f), ay + 2.8f - f * 2.8f, 0.6f, color);
        }
    }

    private static void down(float ax, float ay, int color) {
        for (int k = 0; k <= 4; ++k) {
            float f = (float)k / 4.0f;
            Ui.circle(ax - 2.8f + f * 2.8f, ay - 1.4f + f * 2.8f, 0.6f, color);
            Ui.circle(ax + 2.8f - f * 2.8f, ay - 1.4f + f * 2.8f, 0.6f, color);
        }
    }

    boolean mouseDown(Widget row, float mx, float my, int button) {
        this.layout(row);
        float h = Density.row();
        if (!(mx >= row.x - 4.0f && mx < row.x + row.w + 4.0f && my >= row.y && my < row.y + h)) {
            return false;
        }
        if (button != 0) {
            return false;
        }
        boolean inBox = mx >= this.cx && mx < this.cx + this.cw;
        int n = this.labels.length;
        if (inBox && this.cycler() && mx < this.cx + 14.0f) {
            this.setting.setIndex((this.setting.getIndex() - 1 + n) % n);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (inBox && this.cycler() && mx >= this.cx + this.cw - 14.0f) {
            this.setting.setIndex((this.setting.getIndex() + 1) % n);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        ModSounds.gui(Sfx.DROPDOWN);
        Popovers.open(new ChoicePopover(this.setting, this.cw), this.cx, row.y, this.cw, h);
        return true;
    }

    String tooltip(Widget row, float mx, float my) {
        boolean inBox;
        this.layout(row);
        float h = Density.row();
        if (!(mx >= row.x && mx < row.x + row.w && my >= row.y && my < row.y + h)) {
            return null;
        }
        int n = this.labels.length;
        boolean bl = inBox = mx >= this.cx && mx < this.cx + this.cw;
        if (inBox && this.cycler() && mx < this.cx + 14.0f) {
            return "Previous: " + this.labels[(this.setting.getIndex() - 1 + n) % n];
        }
        if (inBox && this.cycler() && mx >= this.cx + this.cw - 14.0f) {
            return "Next: " + this.labels[(this.setting.getIndex() + 1) % n];
        }
        String d = ModeSetting.description(this.setting.getValues()[this.setting.getIndex()]);
        if (inBox) {
            return (d.isEmpty() ? this.labels[this.setting.getIndex()] : d) + "  (click for every choice)";
        }
        return this.setting.getDescription();
    }
}


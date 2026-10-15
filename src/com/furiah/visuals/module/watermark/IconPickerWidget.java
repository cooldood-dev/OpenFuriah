/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.IconSetting;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;

final class IconPickerWidget
extends Widget {
    private static final float BTN_W = 28.0f;
    private static final float BTN_H = 22.0f;
    private static final float GAP = 4.0f;
    private static final float ROW = 30.0f;
    private final IconSetting setting;
    private final float[] hovers;
    private final float[] bx;
    private final float[] by;
    private int hovered = -1;
    private float lastHeight = 30.0f;

    IconPickerWidget(IconSetting setting) {
        this.setting = setting;
        int n = setting.icons().length + 1;
        this.hovers = new float[n];
        this.bx = new float[n];
        this.by = new float[n];
    }

    @Override
    public float height() {
        return this.lastHeight;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private IslandIcons.Icon icon(int i) {
        return i == 0 ? null : this.setting.icons()[i - 1];
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        int n = this.hovers.length;
        float labelW = Ui.width(this.setting.getName(), 10.0f) + 16.0f;
        float room = Math.max(28.0f, this.w - labelW);
        int perRow = Math.max(1, (int)((room + 4.0f) / 32.0f));
        int rows = (n + perRow - 1) / perRow;
        this.lastHeight = 30.0f + (float)(rows - 1) * 26.0f;
        Ui.textMiddle(this.setting.getName(), this.x, this.y + 15.0f, 10.0f, Theme.TEXT, false);
        this.hovered = -1;
        IslandIcons.Icon chosen = this.setting.get();
        for (int i = 0; i < n; ++i) {
            int color;
            boolean selected;
            boolean over;
            int row = i / perRow;
            int col = i % perRow;
            int inRow = Math.min(perRow, n - row * perRow);
            float rowW = (float)inRow * 28.0f + (float)(inRow - 1) * 4.0f;
            float cx = this.x + this.w - rowW + (float)col * 32.0f;
            float cy = this.y + 4.0f + (float)row * 26.0f;
            this.bx[i] = cx;
            this.by[i] = cy;
            boolean bl = over = mx >= cx && mx < cx + 28.0f && my >= cy && my < cy + 22.0f;
            if (over) {
                this.hovered = i;
            }
            this.hovers[i] = Easing.approach(this.hovers[i], over ? 1.0f : 0.0f, 16.0f, dt);
            IslandIcons.Icon icon = this.icon(i);
            boolean bl2 = selected = icon == chosen;
            if (selected) {
                Ui.roundRect(cx, cy, 28.0f, 22.0f, 7.0f, Theme.ACCENT_SOFT);
                Ui.accentOutline(cx, cy, 28.0f, 22.0f, 7.0f, 0.9f, accent);
            } else {
                Ui.surface(cx, cy, 28.0f, 22.0f, 7.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hovers[i]));
            }
            int n2 = color = selected ? accent : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hovers[i]);
            if (icon == null) {
                String off = "Off";
                Ui.textMiddle(off, cx + (28.0f - Ui.width(off, 7.8f)) / 2.0f, cy + 11.0f, 7.8f, color, selected);
                continue;
            }
            if (IslandIcons.texture() == 0) continue;
            float s = 13.0f;
            Ui.image(IslandIcons.texture(), cx + (28.0f - s) / 2.0f, cy + (22.0f - s) / 2.0f, s, s, IslandIcons.u0(icon), IslandIcons.v0(icon), IslandIcons.u0(icon) + IslandIcons.du(), IslandIcons.v0(icon) + IslandIcons.dv(), color);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        for (int i = 0; i < this.hovers.length; ++i) {
            if (!(mx >= this.bx[i]) || !(mx < this.bx[i] + 28.0f) || !(my >= this.by[i]) || !(my < this.by[i] + 22.0f)) continue;
            this.setting.set(this.icon(i));
            return true;
        }
        return false;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.hovered >= 0) {
            return this.setting.describe(this.icon(this.hovered));
        }
        return this.contains(mx, my) ? this.setting.getDescription() : null;
    }
}


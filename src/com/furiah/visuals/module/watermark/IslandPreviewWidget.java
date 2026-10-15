/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;

final class IslandPreviewWidget
extends Widget {
    private static final float H = 78.0f;
    private final WaterMarkModule wm;

    IslandPreviewWidget(WaterMarkModule wm) {
        this.wm = wm;
    }

    @Override
    public float height() {
        return 78.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float h = 72.0f;
        float r = 10.0f;
        Ui.gradientV(this.x, this.y, this.w, h * 0.62f + r, r, -8412195, -4402962);
        Ui.pushScissor(this.x, this.y + h * 0.62f, this.w, h * 0.38f);
        Ui.gradientV(this.x, this.y + h * 0.62f - r, this.w, h * 0.38f + r, r, -9659828, -11832524);
        Ui.popScissor();
        Ui.glow(this.x + this.w * 0.78f, this.y + h * 0.2f, 90.0f, 1090516696);
        if (!Theme.LIGHT) {
            Ui.roundRect(this.x, this.y, this.w, h, r, 0x33000000);
        }
        Ui.outline(this.x, this.y, this.w, h, r, 0.8f, Theme.OUTLINE);
        this.wm.island.renderPreview(this.x, this.y, this.w, h, mx, my);
        String where = this.wm.anchor.get().displayName() + "  \u00b7  " + this.wm.scale.format();
        Ui.text(where, this.x + 9.0f, this.y + h - 13.0f, 7.4f, -855638017);
        if (!this.wm.isEnabled()) {
            String off = "The WaterMark is off";
            Ui.roundRect(this.x + this.w - Ui.width(off, 7.6f) - 20.0f, this.y + 6.0f, Ui.width(off, 7.6f) + 14.0f, 14.0f, 7.0f, ColorUtil.withAlpha(-16777216, 0.45f));
            Ui.textMiddle(off, this.x + this.w - Ui.width(off, 7.6f) - 13.0f, this.y + 13.0f, 7.6f, -1, false);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        return button == 0 && this.contains(mx, my) && this.wm.island.previewClick(mx, my);
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        String tip = this.wm.island.previewTooltip();
        return tip != null ? tip : "Live preview: hover and click it like the island with chat open";
    }
}


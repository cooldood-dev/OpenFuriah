/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;

final class PositionPickerWidget
extends Widget {
    private static final float SCREEN_W = 104.0f;
    private static final float SCREEN_H = 58.0f;
    private final WaterMarkModule wm;
    private final float[] dotHover = new float[WaterMarkModule.Anchor.values().length];
    private final float[] dotSelect = new float[WaterMarkModule.Anchor.values().length];
    private int hoverDot = -1;

    PositionPickerWidget(WaterMarkModule wm) {
        this.wm = wm;
    }

    @Override
    public float height() {
        return 70.0f;
    }

    private float screenX() {
        return this.x + this.w - 104.0f - 2.0f;
    }

    private float screenY() {
        return this.y + 6.0f;
    }

    private static float fx(WaterMarkModule.Anchor a) {
        return a.isLeft() ? 0.17f : (a.isRight() ? 0.83f : 0.5f);
    }

    private static float fy(WaterMarkModule.Anchor a) {
        return a.isBottom() ? 0.8f : 0.2f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        WaterMarkModule.Anchor current = this.wm.anchor.get();
        Ui.textMiddle("Position", this.x, this.y + 18.0f, 10.0f, Theme.TEXT, false);
        Ui.textMiddleHeavy(current.displayName(), this.x, this.y + 33.0f, 9.0f, accent | 0xFF000000);
        Ui.text("It grows away from its corner.", this.x, this.y + 44.0f, 8.0f, Theme.TEXT_MUTED);
        float sx = this.screenX();
        float sy = this.screenY();
        Ui.surface(sx, sy, 104.0f, 58.0f, 7.0f, Theme.SURFACE);
        Ui.outline(sx, sy, 104.0f, 58.0f, 7.0f, 0.9f, Theme.OUTLINE_HOVER);
        Ui.roundRect(sx + 52.0f - 18.0f, sy + 58.0f - 7.0f, 36.0f, 3.5f, 1.75f, ColorUtil.withAlpha(Theme.TEXT_MUTED, 0.5f));
        this.hoverDot = -1;
        WaterMarkModule.Anchor[] anchors = WaterMarkModule.Anchor.values();
        for (int i = 0; i < anchors.length; ++i) {
            boolean over;
            WaterMarkModule.Anchor a = anchors[i];
            float dx = sx + 104.0f * PositionPickerWidget.fx(a);
            float dy = sy + 58.0f * PositionPickerWidget.fy(a);
            boolean bl = over = Math.abs(mx - dx) < 10.0f && Math.abs(my - dy) < 9.0f;
            if (over) {
                this.hoverDot = i;
            }
            this.dotHover[i] = Easing.approach(this.dotHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            this.dotSelect[i] = Easing.approach(this.dotSelect[i], a == current ? 1.0f : 0.0f, 14.0f, dt);
            float pillW = 20.0f + 6.0f * this.dotSelect[i];
            float pillH = 6.0f + 1.5f * this.dotSelect[i];
            if (this.dotSelect[i] > 0.02f) {
                Ui.glow(dx, dy, 34.0f, ColorUtil.withAlpha(accent, 0.45f * this.dotSelect[i]));
            }
            float px = a.isLeft() ? dx - 7.0f : (a.isRight() ? dx + 7.0f - pillW : dx - pillW / 2.0f);
            int col = ColorUtil.lerp(ColorUtil.lerp(Theme.TEXT_MUTED, Theme.TEXT_DIM, this.dotHover[i]), accent, this.dotSelect[i]);
            Ui.roundRect(px, dy - pillH / 2.0f, pillW, pillH, pillH / 2.0f, col);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        WaterMarkModule.Anchor[] anchors = WaterMarkModule.Anchor.values();
        float sx = this.screenX();
        float sy = this.screenY();
        int best = -1;
        float bestD = Float.MAX_VALUE;
        for (int i = 0; i < anchors.length; ++i) {
            float dy;
            float dx = sx + 104.0f * PositionPickerWidget.fx(anchors[i]) - mx;
            float d = dx * dx + (dy = sy + 58.0f * PositionPickerWidget.fy(anchors[i]) - my) * dy;
            if (!(d < bestD)) continue;
            bestD = d;
            best = i;
        }
        if (best >= 0 && mx >= sx - 6.0f && mx <= sx + 104.0f + 6.0f && my >= sy - 6.0f && my <= sy + 58.0f + 6.0f) {
            this.wm.anchor.set(anchors[best]);
            return true;
        }
        return false;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.hoverDot >= 0) {
            return WaterMarkModule.Anchor.values()[this.hoverDot].displayName();
        }
        return this.contains(mx, my) ? "Where the island sits: click a place on the little screen" : null;
    }
}


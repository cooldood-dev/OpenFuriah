/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.crosshair.CrosshairElement;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

final class ShooterColorsWidget
extends RowWidget {
    private static final int[] COLORS = new int[]{-16711936, -256, -16711681, -65281, -65536, -1};
    private static final String[] NAMES = new String[]{"Green", "Yellow", "Cyan", "Magenta", "Red", "White"};
    private static final float H = 22.0f;
    private static final float R = 6.5f;
    private static final float STEP = 19.0f;
    private static final float LABEL = 8.5f;
    private final CrosshairElement element;
    private final float[] hovers = new float[COLORS.length];

    ShooterColorsWidget(CrosshairElement element) {
        this.element = element;
    }

    @Override
    public float height() {
        return 22.0f;
    }

    private float firstX() {
        return this.x + Ui.width("Shooter colors", 8.5f) + 14.0f + 6.5f;
    }

    private int chipAt(float mx, float my) {
        if (my < this.y || my >= this.y + 22.0f) {
            return -1;
        }
        float fx = this.firstX();
        for (int i = 0; i < COLORS.length; ++i) {
            float cx = fx + (float)i * 19.0f;
            if (!(Math.abs(mx - cx) <= 9.0f)) continue;
            return i;
        }
        return -1;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        Ui.textMiddle("Shooter colors", this.x, this.y + 11.0f, 8.5f, Theme.TEXT_MUTED, false);
        ColorSetting c = this.element.editor.color;
        int hovered = this.chipAt(mx, my);
        float fx = this.firstX();
        for (int i = 0; i < COLORS.length; ++i) {
            this.hovers[i] = Easing.approach(this.hovers[i], hovered == i ? 1.0f : 0.0f, 16.0f, dt);
            float cx = fx + (float)i * 19.0f;
            float cy = this.y + 11.0f;
            boolean picked = c.getMode() == ColorSetting.Mode.STATIC && (c.getColorA() | 0xFF000000) == COLORS[i];
            float r = 6.5f + 1.0f * this.hovers[i];
            if (picked) {
                Ui.circle(cx, cy, r + 2.6f, accent | 0xFF000000);
                Ui.circle(cx, cy, r + 1.3f, Theme.SURFACE);
            }
            Ui.circle(cx, cy, r, COLORS[i]);
            Ui.outline(cx - r, cy - r, r * 2.0f, r * 2.0f, r, 0.8f, 0x40000000);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        int i = this.chipAt(mx, my);
        if (i >= 0) {
            ColorSetting c = this.element.editor.color;
            c.setMode(ColorSetting.Mode.STATIC);
            c.setColorA(COLORS[i]);
            ModSounds.gui(Sfx.SELECT);
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        int i = this.chipAt(mx, my);
        return i < 0 ? null : NAMES[i] + String.format(" (#%06X)", COLORS[i] & 0xFFFFFF);
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;

public final class Pill {
    public static final float H = 20.0f;
    public static final float TEXT = 8.8f;
    public float x;
    public float y;
    public float w;
    float hover;

    public float layout(float x, float y, String label) {
        this.x = x;
        this.y = y;
        this.w = Ui.width(label, 8.8f) + 20.0f;
        return this.w;
    }

    public boolean contains(float mx, float my) {
        return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + 20.0f;
    }

    public void draw(String label, float mx, float my, float dt, int accent, boolean accentStyle, boolean enabled) {
        this.hover = Easing.approach(this.hover, enabled && this.contains(mx, my) ? 1.0f : 0.0f, 16.0f, dt);
        Ui.registerControl(this.x, this.y, this.w, 20.0f, "button " + label);
        if (accentStyle) {
            Ui.roundRect(this.x, this.y, this.w, 20.0f, 10.0f, ColorUtil.lerp(Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, this.hover));
            Ui.accentOutline(this.x, this.y, this.w, 20.0f, 10.0f, 1.0f, this.hover > 0.5f ? Theme.ACCENT_HOVER : Theme.ACCENT);
        } else {
            Ui.surface(this.x, this.y, this.w, 20.0f, 10.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hover));
        }
        int text = enabled ? ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.35f + 0.65f * this.hover) : Theme.TEXT_MUTED;
        Ui.textMiddle(label, this.x + 10.0f, this.y + 10.0f, 8.8f, text, false);
    }

    public static void dot(float cx, float cy, float r, int colorA, int colorB, ColorSetting.Mode mode) {
        ColorSetting.Mode m = mode;
        int a = colorA;
        int b = colorB;
        if (m == ColorSetting.Mode.GLOBAL && ColorSetting.getGlobal() != null) {
            ColorSetting g = ColorSetting.getGlobal();
            m = g.getEffectiveMode();
            a = g.getColor(0.0f);
            b = g.getColor(1.0f);
        }
        if (m == ColorSetting.Mode.CHROMA) {
            for (int i = 0; i < 12; ++i) {
                double ang = (double)i / 12.0 * Math.PI * 2.0 + ColorSetting.clock() * 1.2;
                Ui.circle(cx + (float)Math.cos(ang) * r * 0.62f, cy + (float)Math.sin(ang) * r * 0.62f, r * 0.42f, ColorUtil.hsv((float)i / 12.0f, 0.85f, 1.0f));
            }
            Ui.circle(cx, cy, r * 0.32f, -1);
            return;
        }
        if (m == ColorSetting.Mode.GRADIENT) {
            Ui.gradientH(cx - r, cy - r, r * 2.0f, r * 2.0f, r, a | 0xFF000000, b | 0xFF000000);
        } else {
            Ui.circle(cx, cy, r, a | 0xFF000000);
        }
        Ui.outline(cx - r, cy - r, r * 2.0f, r * 2.0f, r, 0.7f, Theme.OUTLINE_HOVER);
    }
}


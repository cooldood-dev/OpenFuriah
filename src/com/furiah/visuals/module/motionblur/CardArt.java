/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.motionblur;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.module.motionblur.BlurStyle;
import com.furiah.visuals.render.ColorUtil;

final class CardArt {
    private static final float PERIOD = 1.8f;
    private static final int COPIES = 5;
    private static final float COPY_GAP = 0.035f;
    private static final float STREAK = 0.1f;

    private CardArt() {
    }

    static void draw(BlurStyle style, float x, float y, float w, float h, double time, boolean selected, int accent) {
        float from;
        float r = Math.min(4.0f, h * 0.25f);
        Ui.roundRect(x, y, w, h, r, Theme.PREVIEW_STAGE);
        float phase = (float)(time % (double)1.8f / (double)1.8f);
        float barW = Math.max(2.0f, h * 0.16f);
        float barH = h * 0.62f;
        float pad = h * 0.3f;
        float travel = w - pad * 2.0f - barW;
        float by = y + (h - barH) / 2.0f;
        int bar = selected ? accent : -920584;
        Ui.pushScissor(x, y, w, h);
        float now = x + pad + travel * CardArt.ease(phase);
        if (style.trails()) {
            for (int k = 5; k >= 1; --k) {
                float p = phase - (float)k * 0.035f;
                if (p < 0.0f) continue;
                float a = (float)Math.pow(0.55, k) * (style.camera() ? 0.6f : 1.0f);
                Ui.roundRect(x + pad + travel * CardArt.ease(p), by, barW, barH, barW / 2.0f, ColorUtil.withAlpha(bar, a));
            }
        }
        if (style.camera() && now - (from = x + pad + travel * CardArt.ease(Math.max(0.0f, phase - 0.1f))) > 0.5f) {
            Ui.gradientH(from, by, now - from + barW * 0.5f, barH, barW / 2.0f, ColorUtil.withAlpha(bar, 0.0f), ColorUtil.withAlpha(bar, 0.75f));
        }
        Ui.roundRect(now, by, barW, barH, barW / 2.0f, bar);
        Ui.popScissor();
    }

    private static float ease(float t) {
        float c = t < 0.0f ? 0.0f : (t > 1.0f ? 1.0f : t);
        return c * c * (3.0f - 2.0f * c);
    }
}


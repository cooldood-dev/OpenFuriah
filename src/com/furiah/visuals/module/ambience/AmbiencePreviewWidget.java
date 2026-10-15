/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.ambience.AmbientStyleBase;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

final class AmbiencePreviewWidget
extends Widget {
    private static final String[] BUTTONS = new String[]{"Dark", "Day", "Gust"};
    private static final float RADIUS = 8.0f;
    static AmbiencePreviewWidget lastShown;
    private final AmbienceModule module;
    private final AmbientStyle type;
    private final Pill[] pills = new Pill[BUTTONS.length];
    private boolean day;
    private float buttonsH = 20.0f;

    AmbiencePreviewWidget(AmbienceModule module, AmbientStyle type) {
        this.module = module;
        this.type = type;
        for (int i = 0; i < this.pills.length; ++i) {
            this.pills[i] = new Pill();
        }
        this.day = MenuMemory.previewDay(module.getId());
    }

    private float stageH() {
        return Math.max(96.0f, Math.min(230.0f, (float)Math.round(this.w * 0.42f)));
    }

    @Override
    public float height() {
        return this.stageH() + 6.0f + this.buttonsH + 2.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        String note;
        lastShown = this;
        float sx = this.x;
        float sy = this.y;
        float sw = this.w;
        float sh = this.stageH();
        AmbientStyleBase style = this.module.style(this.type);
        if (!Ui.clippedOut(sx, sy, sw, sh)) {
            int tex = this.module.previews.drawBig(this.type, Math.max(16, Math.round(sw * Ui.px)), Math.max(16, Math.round(sh * Ui.px)), this.day);
            if (tex > 0) {
                Ui.roundedImage(tex, sx, sy, sw, sh, 8.0f, 0.0f, 1.0f, 1.0f, 0.0f, -1);
            } else {
                Ui.gradientV(sx, sy, sw, sh, 8.0f, this.day ? -13873268 : -15723493, this.day ? -12820940 : -15065305);
            }
            Ui.outline(sx, sy, sw, sh, 8.0f, 0.8f, 0x24FFFFFF);
        }
        if ((note = this.note(style)) != null) {
            float ns = 7.4f;
            float nw = Ui.width(note, ns) + 12.0f;
            Ui.roundRect(sx + 6.0f, sy + 6.0f, nw, 13.0f, 6.5f, -1610612736);
            Ui.textMiddle(note, sx + 12.0f, sy + 12.5f, ns, -251658241, false);
        }
        float tx = this.x;
        float ty = this.y + sh + 6.0f;
        for (int i = 0; i < BUTTONS.length; ++i) {
            float tw = Ui.width(BUTTONS[i], 8.8f) + 20.0f;
            if (tx > this.x && tx + tw > this.x + this.w) {
                tx = this.x;
                ty += 25.0f;
            }
            this.pills[i].layout(tx, ty, BUTTONS[i]);
            boolean on = i == 0 && !this.day || i == 1 && this.day;
            this.pills[i].draw(BUTTONS[i], mx, my, dt, accent, on, true);
            tx += tw + 5.0f;
        }
        this.buttonsH = ty - (this.y + sh + 6.0f) + 20.0f;
    }

    private String note(AmbientStyleBase style) {
        if (!style.isOn() || !this.module.isEnabled()) {
            return this.module.isEnabled() ? "Switched off: its switch is in the header" : "Ambience is off";
        }
        if (style.time.get() == AmbientStyleBase.TimeRule.NIGHT && this.day) {
            return "Night only: it hides by day";
        }
        return null;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        for (int i = 0; i < BUTTONS.length; ++i) {
            if (!this.pills[i].contains(mx, my)) continue;
            this.press(i);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        return true;
    }

    void press(int i) {
        if (i < 2) {
            this.day = i == 1;
            MenuMemory.previewDay(this.module.getId(), this.day);
        } else {
            this.module.previews.gust();
        }
    }

    boolean dayForTest() {
        return this.day;
    }

    @Override
    public String tooltip(float mx, float my) {
        for (int i = 0; i < BUTTONS.length; ++i) {
            if (!this.pills[i].contains(mx, my)) continue;
            switch (i) {
                case 0: {
                    return "A dark backdrop, so the effect shows clearly (night-only styles as at night)";
                }
                case 1: {
                    return "The preview by day, to check its colors in daylight (night-only styles hide, as by day)";
                }
            }
            return "A gust of the shared wind now: everything it carries speeds up, and Wind sends a bunch of streaks";
        }
        if (my < this.y + this.stageH()) {
            return this.type.displayName() + " as it looks with its settings now";
        }
        return null;
    }
}


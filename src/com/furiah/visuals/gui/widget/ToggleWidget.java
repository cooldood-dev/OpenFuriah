/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.LicenseLock;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.PreviewButton;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

public final class ToggleWidget
extends Widget {
    private final BooleanSetting setting;
    private float knob = -1.0f;
    private final PreviewButton preview = new PreviewButton();
    private String shownLabel = "";

    public ToggleWidget(BooleanSetting setting) {
        this.setting = setting;
    }

    public BooleanSetting getSetting() {
        return this.setting;
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() : 26.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        boolean locked = LicenseLock.locks(this.setting);
        this.animateHover(this.contains(mx, my) && !locked, dt);
        float target = this.setting.get() && !locked ? 1.0f : 0.0f;
        float f = this.knob = this.knob < 0.0f ? target : Easing.approach(this.knob, target, 18.0f, dt);
        if (Density.compact()) {
            this.renderCompact(mx, my, dt, accent, locked);
            return;
        }
        if (this.hover > 0.01f) {
            Ui.roundRect(this.x - 6.0f, this.y + 1.0f, this.w + 12.0f, this.height() - 2.0f, 6.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, this.hover));
        }
        float room = this.w - 28.0f - 10.0f - (this.setting.getPreview() != null ? 20.0f : 0.0f);
        this.shownLabel = Ui.ellipsize(this.setting.getLabel(), 10.0f, room, false);
        Ui.textMiddle(this.shownLabel, this.x, this.y + 13.0f, 10.0f, locked ? Theme.TEXT_DIM : Theme.TEXT, false);
        if (this.setting.getPreview() != null) {
            this.preview.render(this.x + Ui.width(this.shownLabel, 10.0f) + 13.0f, this.y + 13.0f, mx, my, dt, accent);
        }
        if (locked) {
            LicenseLock.lockedSwitch(this.x + this.w - 28.0f, this.y + 13.0f - 7.5f, 28.0f, 15.0f);
        } else {
            ToggleWidget.drawSwitch(this.x + this.w - 28.0f, this.y + 13.0f - 7.5f, 28.0f, 15.0f, this.knob, accent);
        }
    }

    private static float pillW() {
        return Density.dense() ? 25.0f : 28.0f;
    }

    private void renderCompact(float mx, float my, float dt, int accent, boolean locked) {
        String label;
        float h = this.height();
        float cy = this.y + h / 2.0f;
        float ts = Density.text();
        if (this.hover > 0.01f) {
            Ui.roundRect(this.x - 4.0f, this.y, this.w + 8.0f, h, 5.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, this.hover * 0.8f));
        }
        float pw = ToggleWidget.pillW();
        float room = this.w - pw - 8.0f - (this.setting.getPreview() != null ? 16.0f : 0.0f);
        this.shownLabel = label = Ui.ellipsize(this.setting.getLabel(), ts, room, false);
        Ui.textMiddle(label, this.x, cy, ts, locked ? Theme.TEXT_DIM : Theme.TEXT, false);
        if (this.setting.getPreview() != null) {
            this.preview.render(this.x + Ui.width(label, ts) + 11.0f, cy, mx, my, dt, accent);
        }
        if (locked) {
            LicenseLock.lockedPill(this.x + this.w - pw, cy, pw, Density.control());
        } else {
            ToggleWidget.drawPill(this.x + this.w - pw, cy, pw, Density.control(), this.knob, accent, this.hover);
        }
    }

    public static void drawPill(float px, float cy, float pw, float ph, float t, int accent, float hover) {
        float py = cy - ph / 2.0f;
        Ui.registerControl(px, py, pw, ph, "ON/OFF pill");
        int fill = ColorUtil.lerp(ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, hover), accent | 0xFF000000, t);
        if (t > 0.01f) {
            Ui.glow(px + pw / 2.0f, cy, pw * 1.5f, ColorUtil.withAlpha(accent, 0.18f * t));
        }
        Ui.roundRect(px, py, pw, ph, ph / 2.0f, fill);
        if (t < 0.99f) {
            Ui.outline(px, py, pw, ph, ph / 2.0f, 0.7f, ColorUtil.withAlpha(Theme.OUTLINE_HOVER, 1.0f - t));
        }
        float size = Math.max(5.6f, ph * 0.46f);
        String s = t >= 0.5f ? "ON" : "OFF";
        int color = t >= 0.5f ? ColorUtil.withAlpha(Theme.KNOB, 0.4f + 0.6f * (t - 0.5f) * 2.0f) : ColorUtil.withAlpha(Theme.TEXT_MUTED, 0.4f + 0.6f * (0.5f - t) * 2.0f);
        Ui.textMiddle(s, px + (pw - Ui.widthBold(s, size)) / 2.0f, cy, size, color, true);
    }

    public static void drawSwitch(float sx, float sy, float sw, float sh, float t, int accent) {
        Ui.registerControl(sx, sy, sw, sh, "switch");
        int track = ColorUtil.lerp(Theme.TRACK, accent | 0xFF000000, t);
        if (t > 0.01f) {
            Ui.glow(sx + sw / 2.0f, sy + sh / 2.0f, sw * 1.6f, ColorUtil.withAlpha(accent, 0.22f * t));
        }
        Ui.roundRect(sx, sy, sw, sh, sh / 2.0f, track);
        float r = sh / 2.0f - 2.0f;
        float kx = sx + 2.0f + r + (sw - 4.0f - 2.0f * r) * t;
        Ui.shadow(kx - r, sy + 2.0f, r * 2.0f, r * 2.0f, r, 1.5f, 0x55000000);
        Ui.circle(kx, sy + sh / 2.0f, r, Theme.KNOB);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.setting.getPreview() != null && this.preview.contains(mx, my)) {
            this.setting.getPreview().run();
            return true;
        }
        if (button == 0 && this.contains(mx, my)) {
            if (LicenseLock.locks(this.setting)) {
                ModSounds.gui(Sfx.ERROR);
                return true;
            }
            this.setting.toggle();
            ModSounds.toggle(this.setting.get());
            return true;
        }
        return false;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.setting.getPreview() != null && this.preview.contains(mx, my)) {
            return PreviewButton.tooltip();
        }
        if (!this.contains(mx, my)) {
            return null;
        }
        if (LicenseLock.locks(this.setting)) {
            return "Needs a license";
        }
        return this.shownLabel.equals(this.setting.getLabel()) || this.shownLabel.isEmpty() ? this.setting.getDescription() : this.setting.getLabel() + ": " + this.setting.getDescription();
    }
}


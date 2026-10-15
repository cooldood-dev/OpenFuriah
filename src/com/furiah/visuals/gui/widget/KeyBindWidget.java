/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.KeyBindSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

public final class KeyBindWidget
extends Widget {
    private final KeyBindSetting setting;
    private boolean listening;
    private float listen;
    private float pulse;
    private float buttonX;
    private float buttonY;
    private float buttonW;
    private float buttonH;

    public KeyBindWidget(KeyBindSetting setting) {
        this.setting = setting;
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() : 28.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private float textSize() {
        return Density.compact() ? Density.small() + 0.4f : 9.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        String conflict;
        float h = this.height();
        float cy = this.y + h / 2.0f;
        float ts = this.textSize();
        this.listen = Easing.approach(this.listen, this.listening ? 1.0f : 0.0f, 16.0f, dt);
        this.pulse += dt;
        String key = this.listening ? "Press a key\u2026" : this.setting.keyName();
        this.buttonH = Density.compact() ? Density.control() + 1.0f : 20.0f;
        this.buttonW = Math.max(Density.compact() ? 54.0f : 70.0f, Ui.width(key, ts) + 18.0f);
        this.buttonX = this.x + this.w - this.buttonW;
        this.buttonY = cy - this.buttonH / 2.0f;
        boolean over = mx >= this.buttonX && mx < this.buttonX + this.buttonW && my >= this.buttonY && my < this.buttonY + this.buttonH;
        this.animateHover(over, dt);
        String string = conflict = this.listening ? null : this.setting.conflict();
        String note = this.listening ? "Esc to cancel \u00b7 Backspace for none" : (conflict != null ? "Also used by " + conflict : null);
        float noteW = note == null ? 0.0f : Math.min(Ui.width(note, Density.small()), Math.max(0.0f, this.w * 0.45f));
        float room = this.w - this.buttonW - 10.0f - (note == null ? 0.0f : noteW + 8.0f);
        float ls = Density.text();
        Ui.textMiddle(Ui.ellipsize(this.setting.getLabel(), ls, room, false), this.x, cy, ls, Theme.TEXT, false);
        if (note != null) {
            String shown = Ui.ellipsize(note, Density.small(), noteW, false);
            Ui.textMiddle(shown, this.buttonX - 8.0f - Ui.width(shown, Density.small()), cy, Density.small(), conflict != null ? Theme.DANGER : Theme.TEXT_MUTED, false);
        }
        Ui.registerControl(this.buttonX, this.buttonY, this.buttonW, this.buttonH, "key " + this.setting.getLabel());
        float glow = this.listening ? 0.55f + 0.45f * (float)Math.sin((double)this.pulse * 6.0) : 0.0f;
        Ui.surface(this.buttonX, this.buttonY, this.buttonW, this.buttonH, this.buttonH / 2.0f, ColorUtil.lerp(ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hover), Theme.ACCENT_SOFT, this.listen));
        if (this.listen > 0.5f) {
            Ui.accentOutline(this.buttonX, this.buttonY, this.buttonW, this.buttonH, this.buttonH / 2.0f, 1.0f, ColorUtil.lerp(Theme.ACCENT, Theme.ACCENT_HOVER, glow));
        } else {
            Ui.outline(this.buttonX, this.buttonY, this.buttonW, this.buttonH, this.buttonH / 2.0f, 0.8f, conflict != null ? Theme.DANGER : Theme.OUTLINE);
        }
        int text = this.listening ? Theme.TEXT : (this.setting.getKeyCode() == 0 ? Theme.TEXT_MUTED : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.5f + 0.5f * this.hover));
        Ui.textMiddle(key, this.buttonX + (this.buttonW - Ui.width(key, ts)) / 2.0f, cy, ts, text, false);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            this.unfocus();
            return false;
        }
        if (this.listening) {
            this.listening = false;
            if (button >= 2) {
                this.setting.set(button - 100);
                ModSounds.gui(Sfx.SUCCESS);
            } else {
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        if (button == 1 && !Density.compact()) {
            this.setting.reset();
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (button == 0) {
            this.listening = true;
            this.pulse = 0.0f;
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        if (!this.listening) {
            return false;
        }
        this.listening = false;
        if (key == 1 || key == 0 && c == '\u0000') {
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (key == 14 || key == 211) {
            this.setting.set(0);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        this.setting.set(key == 0 ? c + 256 : key);
        ModSounds.gui(Sfx.SUCCESS);
        return true;
    }

    @Override
    public boolean isFocused() {
        return this.listening;
    }

    @Override
    public void unfocus() {
        this.listening = false;
    }

    public boolean listeningForTest() {
        return this.listening;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        if (mx >= this.buttonX) {
            return this.listening ? "Press the key (or a mouse button: middle, back, forward)" : "Click, then press a key: also in Options \u203a Controls (" + this.setting.getLabel() + ")";
        }
        return this.setting.getDescription();
    }
}


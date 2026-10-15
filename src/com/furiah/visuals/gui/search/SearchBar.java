/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.gui.search;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.TextEdit;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import net.minecraft.client.gui.GuiScreen;

public final class SearchBar {
    public static final float H = 24.0f;
    private static final float SIZE = 9.4f;
    private static final float TEXT_X = 25.0f;
    private final TextEdit edit = new TextEdit(64);
    private boolean focused;
    private float focus;
    private float hover;
    private float clearHover;
    private float caretTime;
    private float scroll;
    private float x;
    private float y;
    private float w;
    private float h = 24.0f;
    private float size = 9.4f;
    private float textX = 25.0f;
    private float textRight;
    private boolean selecting;
    private long lastClickMs;
    public static final int NONE = 0;
    public static final int FOCUSED = 1;
    public static final int CLEARED = 2;

    public String text() {
        return this.edit.text();
    }

    public void setText(String s) {
        this.edit.set(s);
        this.scroll = 0.0f;
        this.caretTime = 0.0f;
    }

    public boolean isFocused() {
        return this.focused;
    }

    public void focus() {
        this.focused = true;
        this.caretTime = 0.0f;
    }

    public void focusAll() {
        this.focus();
        this.edit.selectAll();
    }

    public void unfocus() {
        this.focused = false;
        this.selecting = false;
        this.edit.moveTo(this.edit.caret(), false);
    }

    public boolean contains(float mx, float my) {
        return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
    }

    private boolean onClear(float mx, float my) {
        float k = this.h / 24.0f;
        float cx = this.x + this.w - 12.0f * k;
        float cy = this.y + this.h / 2.0f;
        return !this.edit.text().isEmpty() && Math.abs(mx - cx) <= 9.0f * k && Math.abs(my - cy) <= 9.0f * k;
    }

    public void render(float x, float y, float w, float mx, float my, float dt, int accent, String placeholder, String count) {
        this.render(x, y, w, 24.0f, mx, my, dt, accent, placeholder, count);
    }

    public void render(float x, float y, float w, float h, float mx, float my, float dt, int accent, String placeholder, String count) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        float k = h / 24.0f;
        this.size = Math.min(9.4f, Math.max(7.2f, 9.4f * (0.35f + 0.65f * k)));
        this.textX = 25.0f * k;
        this.caretTime += dt;
        boolean over = this.contains(mx, my);
        this.hover = Easing.approach(this.hover, over ? 1.0f : 0.0f, 16.0f, dt);
        this.focus = Easing.approach(this.focus, this.focused ? 1.0f : 0.0f, 16.0f, dt);
        this.clearHover = Easing.approach(this.clearHover, this.onClear(mx, my) ? 1.0f : 0.0f, 18.0f, dt);
        float r = h / 2.0f;
        Ui.registerControl(x, y, w, h, "search box " + placeholder);
        Ui.surface(x, y, w, h, r, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, Math.max(this.hover * 0.7f, this.focus * 0.5f)));
        if (this.focus > 0.01f) {
            Ui.glow(x + w * 0.5f, y + h / 2.0f, w * 0.9f, ColorUtil.withAlpha(accent, 0.06f * this.focus));
        }
        if (this.focus > 0.99f) {
            Ui.accentOutline(x, y, w, h, r, 1.0f, accent);
        } else {
            Ui.outline(x, y, w, h, r, this.focus > 0.5f ? 1.0f : 0.9f, ColorUtil.lerp(Theme.OUTLINE, accent | 0xFF000000, this.focus));
        }
        float cx = x + 13.0f * k;
        float cy = y + h / 2.0f - 0.8f * k;
        float ring = 4.0f * k;
        int iconColor = ColorUtil.lerp(Theme.TEXT_MUTED, accent, Math.max(this.focus, this.edit.text().isEmpty() ? 0.0f : 0.6f));
        Ui.outline(cx - ring, cy - ring, ring * 2.0f, ring * 2.0f, ring, 1.3f * Math.min(1.0f, k + 0.1f), iconColor);
        for (int i = 0; i <= 4; ++i) {
            float t = (float)i / 4.0f;
            Ui.circle(cx + ring * 0.8f + t * 2.6f * k, cy + ring * 0.8f + t * 2.6f * k, 0.9f * Math.min(1.0f, k + 0.1f), iconColor);
        }
        float right = x + w - 8.0f * k;
        String text = this.edit.text();
        if (!text.isEmpty()) {
            float bx = x + w - 12.0f * k;
            float by = y + h / 2.0f;
            Ui.circle(bx, by, 6.6f * k, ColorUtil.lerp(ColorUtil.withAlpha(Theme.TEXT_MUTED, 0.25f), Theme.ACCENT_SOFT_HOVER, this.clearHover));
            int xc = ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.clearHover);
            for (int i = -3; i <= 3; ++i) {
                float d = (float)i * 0.85f * k;
                Ui.circle(bx + d, by + d, 0.62f, xc);
                Ui.circle(bx + d, by - d, 0.62f, xc);
            }
            right = bx - 11.0f * k;
        }
        if (count != null) {
            float cs = Math.min(8.0f, this.size - 1.0f);
            float cw = Ui.width(count, cs);
            Ui.textMiddle(count, right - cw, y + h / 2.0f, cs, ColorUtil.lerp(Theme.TEXT_MUTED, accent, 0.35f), false);
            right -= cw + 10.0f * k;
        }
        this.textRight = right;
        float tx = x + this.textX;
        float room = Math.max(10.0f, this.textRight - tx);
        if (text.isEmpty()) {
            this.scroll = 0.0f;
            Ui.textMiddle(Ui.ellipsize(placeholder, this.size, room, false), tx, y + h / 2.0f, this.size, ColorUtil.withAlpha(Theme.TEXT_MUTED, this.focused ? 0.75f : 1.0f), false);
        } else {
            float caretX = Ui.width(text.substring(0, this.edit.caret()), this.size);
            if (caretX - this.scroll > room - 2.0f) {
                this.scroll = caretX - room + 2.0f;
            } else if (caretX - this.scroll < 0.0f) {
                this.scroll = caretX;
            }
            this.scroll = Math.max(0.0f, Math.min(this.scroll, Math.max(0.0f, Ui.width(text, this.size) - room + 2.0f)));
        }
        Ui.pushScissor(tx - 1.0f, y, room + 2.0f, h);
        float pad = Math.max(3.0f, h * 0.21f);
        if (!text.isEmpty()) {
            if (this.focused && this.edit.hasSelection()) {
                float sa = Ui.width(text.substring(0, this.edit.selectionStart()), this.size) - this.scroll;
                float sb = Ui.width(text.substring(0, this.edit.selectionEnd()), this.size) - this.scroll;
                Ui.roundRect(tx + sa - 0.5f, y + pad, sb - sa + 1.0f, h - pad * 2.0f, 2.0f, Theme.ACCENT_SELECTION);
            }
            Ui.textMiddle(text, tx - this.scroll, y + h / 2.0f, this.size, Theme.TEXT, false);
        }
        if (this.focused && this.caretTime % 1.06f < 0.6f) {
            float caretX = text.isEmpty() ? 0.0f : Ui.width(text.substring(0, this.edit.caret()), this.size) - this.scroll;
            Ui.rect(tx + caretX, y + pad + 1.0f, 0.8f, h - pad * 2.0f - 2.0f, Theme.TEXT);
        }
        Ui.popScissor();
    }

    private int indexAt(float mx) {
        String text = this.edit.text();
        float local = mx - (this.x + this.textX) + this.scroll;
        int best = 0;
        float bestD = Math.abs(local);
        for (int i = 1; i <= text.length(); ++i) {
            float d = Math.abs(local - Ui.width(text.substring(0, i), this.size));
            if (!(d < bestD)) continue;
            bestD = d;
            best = i;
        }
        return best;
    }

    public int mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            return 0;
        }
        if (this.onClear(mx, my) && button == 0) {
            this.setText("");
            this.focus();
            return 2;
        }
        if (button == 1) {
            this.setText("");
            this.focus();
            return 2;
        }
        long now = System.currentTimeMillis();
        int index = this.indexAt(mx);
        if (this.focused && now - this.lastClickMs < 350L) {
            this.edit.selectWord(index);
            this.lastClickMs = 0L;
        } else {
            this.edit.moveTo(index, this.focused && GuiScreen.func_146272_n());
            this.lastClickMs = now;
            this.selecting = true;
        }
        this.focus();
        return 1;
    }

    public void mouseDrag(float mx, float my) {
        if (this.selecting && this.focused) {
            this.edit.moveTo(this.indexAt(mx), true);
        }
    }

    public void mouseUp() {
        this.selecting = false;
    }

    public int key(char c, int key) {
        this.caretTime = 0.0f;
        return this.edit.key(c, key);
    }

    public void type(String s) {
        this.edit.insert(s);
        this.caretTime = 0.0f;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.Popover;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.TextSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import net.minecraft.client.gui.GuiScreen;

public final class TextFieldWidget
extends Widget {
    private final TextSetting setting;
    private boolean focused;
    private boolean allSelected;
    private float caret;
    private float focus;
    private boolean fieldOnly;

    public TextFieldWidget(TextSetting setting) {
        this.setting = setting;
    }

    TextFieldWidget fieldOnly() {
        this.fieldOnly = true;
        this.focused = true;
        return this;
    }

    private float fieldH() {
        return Density.compact() ? Density.control() + 2.0f : 20.0f;
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() : 28.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private float fieldW() {
        if (this.fieldOnly) {
            return this.w;
        }
        return Density.compact() ? Math.max(90.0f, Math.min(200.0f, this.w * 0.5f)) : Math.max(120.0f, Math.min(260.0f, this.w * 0.56f));
    }

    private float fieldX() {
        return this.x + this.w - this.fieldW();
    }

    private float fieldY() {
        return this.y + (this.height() - this.fieldH()) / 2.0f;
    }

    private float textSize() {
        return Density.compact() ? Density.small() + 0.4f : 9.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.caret += dt;
        float fh = this.fieldH();
        float ts = this.textSize();
        boolean overField = mx >= this.fieldX() && mx < this.fieldX() + this.fieldW() && my >= this.fieldY() && my < this.fieldY() + fh;
        this.animateHover(overField, dt);
        this.focus = Easing.approach(this.focus, this.focused ? 1.0f : 0.0f, 16.0f, dt);
        if (!this.fieldOnly) {
            float ls = Density.text();
            Ui.textMiddle(Ui.ellipsize(this.setting.getLabel(), ls, this.w - this.fieldW() - 12.0f, false), this.x, this.y + this.height() / 2.0f, ls, Theme.TEXT, false);
        }
        float fx = this.fieldX();
        float fy = this.fieldY();
        float fw = this.fieldW();
        Ui.surface(fx, fy, fw, fh, 6.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, Math.max(this.hover, this.focus)));
        if (this.focus > 0.99f) {
            Ui.accentOutline(fx, fy, fw, fh, 6.0f, 0.9f, accent);
        } else {
            Ui.outline(fx, fy, fw, fh, 6.0f, 0.9f, ColorUtil.lerp(Theme.OUTLINE, accent | 0xFF000000, this.focus));
        }
        String text = this.setting.get();
        String counter = this.focused ? text.length() + "/" + this.setting.getMaxLength() : "";
        float counterW = counter.isEmpty() ? 0.0f : Ui.width(counter, 7.4f) + 6.0f;
        float room = fw - 16.0f - counterW;
        if (text.isEmpty() && !this.focused) {
            Ui.textMiddle("Empty", fx + 8.0f, fy + fh / 2.0f, ts, Theme.TEXT_MUTED, false);
        } else {
            String shown = TextFieldWidget.tail(text, ts, room);
            if (this.allSelected && this.focused && !text.isEmpty()) {
                Ui.roundRect(fx + 7.0f, fy + 3.0f, Ui.width(shown, ts) + 2.0f, fh - 6.0f, 2.0f, Theme.ACCENT_SELECTION);
            }
            Ui.textMiddle(shown, fx + 8.0f, fy + fh / 2.0f, ts, Theme.TEXT, false);
            if (this.focused && !this.allSelected && this.caret % 1.0f < 0.55f) {
                Ui.rect(fx + 8.0f + Ui.width(shown, ts) + 1.0f, fy + 3.5f, 0.8f, fh - 7.0f, Theme.TEXT);
            }
        }
        if (!counter.isEmpty()) {
            Ui.textMiddle(counter, fx + fw - 7.0f - Ui.width(counter, 7.4f), fy + fh / 2.0f, 7.4f, text.length() >= this.setting.getMaxLength() ? accent : Theme.TEXT_MUTED, false);
        }
    }

    private static String tail(String s, float size, float maxWidth) {
        if (Ui.width(s, size) <= maxWidth) {
            return s;
        }
        for (int i = 1; i < s.length(); ++i) {
            String t = "\u2026" + s.substring(i);
            if (!(Ui.width(t, size) <= maxWidth)) continue;
            return t;
        }
        return "\u2026";
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        boolean inField;
        boolean bl = inField = mx >= this.fieldX() && mx < this.fieldX() + this.fieldW() && my >= this.fieldY() && my < this.fieldY() + this.fieldH();
        if (!this.contains(mx, my)) {
            return false;
        }
        if (button == 1 && !Density.compact() && !this.fieldOnly) {
            this.setting.reset();
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (button == 0 && (inField || Density.compact() && !this.fieldOnly)) {
            if (Density.compact() && !this.fieldOnly && Ui.width(this.setting.get(), this.textSize()) > this.fieldW() - 20.0f) {
                ModSounds.gui(Sfx.DROPDOWN);
                Popovers.open(new TextPopover(this.setting), this.x, this.y, this.w, this.height());
                return true;
            }
            if (!this.focused) {
                ModSounds.gui(Sfx.CLICK);
            }
            this.focused = true;
            this.allSelected = false;
            this.caret = 0.0f;
            return true;
        }
        if (this.focused) {
            this.unfocus();
        }
        return false;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        String add;
        if (!this.focused) {
            return false;
        }
        this.caret = 0.0f;
        if (key == 1 || key == 28 || key == 156) {
            this.unfocus();
            return true;
        }
        String text = this.setting.get();
        if (GuiScreen.func_175278_g((int)key)) {
            this.allSelected = !text.isEmpty();
            return true;
        }
        if (key == 14) {
            this.setting.set(this.allSelected || text.isEmpty() ? "" : text.substring(0, text.length() - 1));
            this.allSelected = false;
            ModSounds.key();
            return true;
        }
        if (GuiScreen.func_175279_e((int)key)) {
            add = GuiScreen.func_146277_j();
        } else if (c >= ' ' && c != '\u007f') {
            add = String.valueOf(c);
        } else {
            return true;
        }
        this.setting.set((this.allSelected ? "" : text) + TextSetting.clean(add, this.setting.getMaxLength()));
        this.allSelected = false;
        ModSounds.key();
        return true;
    }

    @Override
    public boolean isFocused() {
        return this.focused;
    }

    @Override
    public void unfocus() {
        this.focused = false;
        this.allSelected = false;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.fieldOnly) {
            return null;
        }
        return this.contains(mx, my) && !this.focused ? this.setting.getDescription() : null;
    }

    static final class TextPopover
    extends Popover {
        private static final float PAD = 7.0f;
        private final TextSetting setting;
        private final TextFieldWidget field;

        TextPopover(TextSetting setting) {
            this.setting = setting;
            this.field = new TextFieldWidget(setting).fieldOnly();
            this.field.appear = 1.0f;
        }

        @Override
        protected float preferredW() {
            return 300.0f;
        }

        @Override
        protected float preferredH() {
            return 26.0f + this.field.height();
        }

        @Override
        protected void renderContent(float mx, float my, float dt, int accent) {
            Ui.textMiddle(Ui.ellipsize(this.setting.getLabel(), 7.4f, this.w - 14.0f, false), this.x + 7.0f, this.y + 7.0f + 4.0f, 7.4f, Theme.TEXT_MUTED, false);
            this.field.x = this.x + 7.0f;
            this.field.y = this.y + 7.0f + 12.0f;
            this.field.w = this.w - 14.0f;
            this.field.render(mx, my, dt, accent);
            if (!this.field.isFocused()) {
                Popovers.close(this);
            }
        }

        @Override
        public boolean mouseDown(float mx, float my, int button) {
            this.field.mouseDown(mx, my, button);
            return true;
        }

        @Override
        public boolean wantsKeys() {
            return true;
        }

        @Override
        public boolean keyTyped(char c, int key) {
            boolean used = this.field.keyTyped(c, key);
            if (!this.field.isFocused()) {
                Popovers.close(this);
            }
            return used;
        }

        @Override
        protected void closed() {
            this.field.unfocus();
        }
    }
}


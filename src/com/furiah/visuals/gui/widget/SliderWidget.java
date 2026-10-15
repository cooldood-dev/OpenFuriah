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
import com.furiah.visuals.gui.widget.PreviewButton;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.Locale;
import net.minecraft.client.gui.GuiScreen;

public final class SliderWidget
extends Widget {
    private final SliderSetting setting;
    private String shownLabel = "";
    private float shown = -1.0f;
    private float active;
    private boolean dragging;
    private final PreviewButton preview = new PreviewButton();
    private String typed;
    private float caret;
    private float valueHover;

    public SliderWidget(SliderSetting setting) {
        this.setting = setting;
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() : 36.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private float trackX() {
        return Density.compact() ? this.x + this.w - this.trackW() : this.x;
    }

    private float trackW() {
        return Density.compact() ? Math.max(56.0f, Math.min(150.0f, this.w * 0.38f)) : this.w;
    }

    private float trackY() {
        return Density.compact() ? this.y + this.height() / 2.0f : this.y + 25.0f;
    }

    public SliderSetting getSetting() {
        return this.setting;
    }

    public float[] fillMiddleForCheck() {
        return new float[]{this.trackX() + this.trackW() * Math.max(0.0f, this.shown) / 2.0f, this.trackY()};
    }

    private float[] valueBox() {
        String v;
        String string = v = this.typed != null ? this.typed + "  " : this.setting.format();
        if (Density.compact()) {
            float s = Density.small();
            float vw = Math.max(Ui.widthBold(v, s), Ui.width("0000", s)) + 8.0f;
            float ch = Density.control();
            return new float[]{this.trackX() - 7.0f - vw, this.y + (this.height() - ch) / 2.0f, vw, ch};
        }
        float vw = Ui.widthBold(v, 9.2f) + 8.0f;
        return new float[]{this.x + this.w - vw + 4.0f, this.y + 1.0f, vw, 14.0f};
    }

    private boolean overValue(float mx, float my) {
        float[] b = this.valueBox();
        return mx >= b[0] - 2.0f && mx < b[0] + b[2] + 2.0f && my >= b[1] - 1.0f && my < b[1] + b[3] + 1.0f;
    }

    private boolean overTrack(float mx, float my) {
        if (Density.compact()) {
            return mx >= this.trackX() - 5.0f && mx < this.x + this.w + 5.0f && my >= this.y && my < this.y + this.height();
        }
        return this.contains(mx, my) && my >= this.y + 16.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float room;
        String label;
        this.caret += dt;
        this.animateHover(this.contains(mx, my), dt);
        this.valueHover = Easing.approach(this.valueHover, this.overValue(mx, my) || this.typed != null ? 1.0f : 0.0f, 16.0f, dt);
        this.active = Easing.approach(this.active, this.dragging || this.typed != null ? 1.0f : this.hover, 16.0f, dt);
        float target = (float)this.setting.getFraction();
        float f = this.shown = this.shown < 0.0f || this.dragging ? target : Easing.approach(this.shown, target, 20.0f, dt);
        if (Density.compact()) {
            this.renderCompact(mx, my, dt, accent);
            return;
        }
        float[] vb = this.valueBox();
        this.shownLabel = label = Ui.ellipsize(this.setting.getLabel(), 10.0f, vb[0] - 8.0f - this.x - (this.setting.getPreview() != null ? 20.0f : 0.0f), false);
        Ui.text(label, this.x, this.y + 4.0f, 10.0f, Theme.TEXT);
        if (this.setting.getPreview() != null) {
            this.preview.render(this.x + Ui.width(label, 10.0f) + 13.0f, this.y + 9.5f, mx, my, dt, accent);
        }
        this.drawValue(vb, 9.2f, accent);
        String info = this.setting.getInfo();
        if (info != null && !info.isEmpty() && (room = vb[0] - 6.0f - this.x - Ui.width(label, 10.0f) - 10.0f) > 24.0f) {
            String note = Ui.ellipsize(info, 8.0f, room, false);
            Ui.text(note, vb[0] - 6.0f - Ui.width(note, 8.0f), this.y + 5.4f, 8.0f, this.setting.isInfoWarning() ? Theme.DANGER : Theme.TEXT_MUTED);
        }
        float ty = this.trackY();
        float th = 4.0f;
        float kx = this.x + this.w * this.shown;
        float r = 5.0f + 1.2f * this.active;
        if (this.active > 0.01f) {
            Ui.glow(kx, ty, 30.0f, ColorUtil.withAlpha(accent, 0.35f * this.active));
        }
        Ui.roundRect(this.x, ty - th / 2.0f, this.w, th, th / 2.0f, Theme.TRACK);
        float fillW = Math.max(th, this.w * this.shown);
        Ui.roundRect(this.x, ty - th / 2.0f, fillW, th, th / 2.0f, accent | 0xFF000000);
        Ui.shadow(kx - r, ty - r + 1.0f, r * 2.0f, r * 2.0f, r, 1.5f, 0x66000000);
        Ui.circle(kx, ty, r, Theme.KNOB);
        Ui.circle(kx, ty, r * 0.42f, ColorUtil.withAlpha(accent, this.active));
        Ui.registerControl(this.x - 5.0f, ty - 6.0f, this.w + 10.0f, 12.0f, "slider " + this.setting.getLabel());
        Ui.registerControl(vb[0], vb[1], vb[2], vb[3], "value " + this.setting.getLabel());
    }

    private void renderCompact(float mx, float my, float dt, int accent) {
        String info;
        String label;
        float h = this.height();
        float cy = this.y + h / 2.0f;
        float ts = Density.text();
        if (this.hover > 0.01f) {
            Ui.roundRect(this.x - 4.0f, this.y, this.w + 8.0f, h, 5.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, this.hover * 0.8f));
        }
        float[] vb = this.valueBox();
        float labelRoom = vb[0] - this.x - 6.0f - (this.setting.getPreview() != null ? 16.0f : 0.0f);
        this.shownLabel = label = Ui.ellipsize(this.setting.getLabel(), ts, labelRoom, false);
        Ui.textMiddle(label, this.x, cy, ts, Theme.TEXT, false);
        if (this.setting.getPreview() != null) {
            this.preview.render(this.x + Ui.width(label, ts) + 11.0f, cy, mx, my, dt, accent);
        }
        if ((info = this.setting.getInfo()) != null && !info.isEmpty() && this.setting.isInfoWarning()) {
            Ui.circle(vb[0] - 4.0f, cy, 1.8f, Theme.DANGER);
        }
        this.drawValue(vb, Density.small(), accent);
        float tx = this.trackX();
        float tw = this.trackW();
        float th = Density.dense() ? 2.2f : 2.6f;
        float kx = tx + tw * this.shown;
        float r = (Density.dense() ? 3.2f : 3.8f) + 0.9f * this.active;
        if (this.active > 0.01f) {
            Ui.glow(kx, cy, 20.0f, ColorUtil.withAlpha(accent, 0.3f * this.active));
        }
        Ui.roundRect(tx, cy - th / 2.0f, tw, th, th / 2.0f, Theme.TRACK);
        Ui.roundRect(tx, cy - th / 2.0f, Math.max(th, tw * this.shown), th, th / 2.0f, accent | 0xFF000000);
        Ui.shadow(kx - r, cy - r + 0.8f, r * 2.0f, r * 2.0f, r, 1.2f, 0x55000000);
        Ui.circle(kx, cy, r, Theme.KNOB);
        Ui.circle(kx, cy, r * 0.42f, ColorUtil.withAlpha(accent, this.active));
        Ui.registerControl(tx - 4.0f, cy - 5.0f, tw + 8.0f, 10.0f, "slider " + this.setting.getLabel());
        Ui.registerControl(vb[0], vb[1], vb[2], vb[3], "value " + this.setting.getLabel());
    }

    private void drawValue(float[] b, float size, int accent) {
        if (this.typed != null) {
            Ui.roundRect(b[0], b[1], b[2], b[3], 4.0f, Theme.SURFACE_HOVER);
            Ui.accentOutline(b[0], b[1], b[2], b[3], 4.0f, 0.9f, accent);
            Ui.textMiddle(this.typed, b[0] + 4.0f, b[1] + b[3] / 2.0f, size, Theme.TEXT, true);
            if (this.caret % 1.0f < 0.55f) {
                Ui.rect(b[0] + 4.0f + Ui.widthBold(this.typed, size) + 0.6f, b[1] + 3.0f, 0.8f, b[3] - 6.0f, Theme.TEXT);
            }
            return;
        }
        if (this.valueHover > 0.01f) {
            Ui.roundRect(b[0], b[1], b[2], b[3], 4.0f, ColorUtil.mulAlpha(Theme.SURFACE, this.valueHover * 1.6f));
        }
        String v = this.setting.format();
        Ui.textMiddle(v, b[0] + b[2] - 4.0f - Ui.widthBold(v, size), b[1] + b[3] / 2.0f, size, ColorUtil.lerp(Theme.TEXT_DIM, accent, Math.max(this.active, this.valueHover * 0.6f)), true);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.setting.getPreview() != null && this.preview.contains(mx, my)) {
            this.setting.getPreview().run();
            return true;
        }
        if (this.typed != null && !this.overValue(mx, my)) {
            this.commit();
        }
        if (!this.contains(mx, my)) {
            return false;
        }
        if (button == 1 && !Density.compact()) {
            this.setting.reset();
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (button != 0) {
            return false;
        }
        if (this.overValue(mx, my)) {
            this.typed = this.typed == null ? (this.setting.isClock() ? this.setting.format() : SliderWidget.plain(this.setting.format())) : this.typed;
            this.caret = 0.0f;
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (Density.compact() && !this.overTrack(mx, my)) {
            return true;
        }
        this.dragging = true;
        this.mouseDrag(mx, my);
        return true;
    }

    private static String plain(String formatted) {
        StringBuilder sb = new StringBuilder();
        for (char c : formatted.toCharArray()) {
            if (c >= '0' && c <= '9' || c == '.' || c == '-') {
                sb.append(c);
                continue;
            }
            if (sb.length() > 0) break;
        }
        return sb.toString();
    }

    @Override
    public void mouseDrag(float mx, float my) {
        if (this.dragging) {
            double before = this.setting.get();
            this.setting.setFraction((mx - this.trackX()) / this.trackW());
            if (this.setting.get() != before) {
                ModSounds.sliderTick(this.setting.getFraction());
            }
        }
    }

    @Override
    public void mouseUp(float mx, float my) {
        if (this.dragging) {
            ModSounds.gui(Sfx.SLIDER_RELEASE);
        }
        this.dragging = false;
    }

    @Override
    public boolean mouseWheel(float mx, float my, int wheel) {
        return false;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        boolean ok;
        if (this.typed == null) {
            return false;
        }
        this.caret = 0.0f;
        if (key == 1) {
            this.typed = null;
            return true;
        }
        if (key == 28 || key == 156) {
            this.commit();
            return true;
        }
        if (key == 14) {
            if (!this.typed.isEmpty()) {
                this.typed = this.typed.substring(0, this.typed.length() - 1);
                ModSounds.key();
            }
            return true;
        }
        if (GuiScreen.func_175278_g((int)key)) {
            this.typed = "";
            return true;
        }
        boolean clock = this.setting.isClock();
        boolean bl = clock ? c >= '0' && c <= '9' || c == ':' && this.typed.indexOf(58) < 0 : (ok = c >= '0' && c <= '9' || c == '.' || c == ',' || c == '-' && this.typed.isEmpty());
        if (ok && this.typed.length() < 12) {
            this.typed = this.typed + (c == ',' ? (char)'.' : (char)c);
            ModSounds.key();
        }
        return true;
    }

    private void commit() {
        String t = this.typed;
        this.typed = null;
        if (t == null || t.isEmpty() || t.equals("-") || t.equals(".") || t.equals(":")) {
            return;
        }
        try {
            double before = this.setting.get();
            this.setting.set(this.setting.parse(t));
            if (this.setting.get() != before) {
                ModSounds.gui(Sfx.SLIDER_RELEASE);
            }
        }
        catch (NumberFormatException e) {
            ModSounds.gui(Sfx.ERROR);
        }
    }

    @Override
    public boolean isFocused() {
        return this.typed != null;
    }

    @Override
    public void unfocus() {
        if (this.typed != null) {
            this.commit();
        }
    }

    @Override
    public boolean isDragging() {
        return this.dragging;
    }

    public void holdForTest() {
        this.dragging = true;
    }

    public void typeForTest(String text) {
        this.typed = "";
        for (char c : text.toCharArray()) {
            this.keyTyped(c, 0);
        }
        this.keyTyped('\r', 28);
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.setting.getPreview() != null && this.preview.contains(mx, my)) {
            return PreviewButton.tooltip();
        }
        if (!this.contains(mx, my) || this.dragging) {
            return null;
        }
        if (this.typed != null) {
            return String.format(Locale.ROOT, "Type a value from %s to %s, then Enter (Esc cancels)", SliderWidget.trim(this.setting.getMin()), SliderWidget.trim(this.setting.getMax()));
        }
        if (this.overValue(mx, my)) {
            return "Click to type a value";
        }
        String info = this.setting.getInfo();
        String d = this.setting.getDescription();
        if (Density.compact() && info != null && !info.isEmpty()) {
            d = d + "  (" + info + ")";
        }
        return this.shownLabel.isEmpty() || this.shownLabel.equals(this.setting.getLabel()) ? d : this.setting.getLabel() + ": " + d;
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? String.valueOf((long)v) : String.valueOf(v);
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponStyleSetting;
import com.furiah.visuals.module.weapons.WeaponViews;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;

final class StylePickerWidget
extends Widget {
    static final String SEEN = "weapons.stylePicker";
    private static final String[] TITLES = new String[]{"HD", "Pixelated"};
    private static final String[] LINES = new String[]{"Smooth, detailed models", "3D pixel art that fits Minecraft"};
    private static final String[] TIPS = new String[]{"Every weapon in its smooth, detailed HD model (a weapon's own Style still wins)", "Every weapon as 3D pixel art that fits Minecraft (a weapon's own Style still wins)"};
    private static final String HINT = "Every weapon has both styles. You can also set a style per weapon.";
    private static final float TURN_SPEED = 26.0f;
    private final WeaponsModule module;
    private final WeaponStyleSetting setting;
    private final WeaponViews.Card[] tiles = new WeaponViews.Card[]{new WeaponViews.Card(), new WeaponViews.Card()};
    private final List<WeaponViews.Card> drawn = new ArrayList<WeaponViews.Card>(2);
    private final float[] hover = new float[2];
    private final float[] uv = new float[4];
    private float angle = 24.0f;
    private float ringX = -1.0f;

    StylePickerWidget(WeaponsModule module, WeaponStyleSetting setting) {
        this.module = module;
        this.setting = setting;
        this.tiles[0].style = 0;
        this.tiles[1].style = 1;
    }

    private static float gap() {
        return Density.dense() ? 4.0f : (Density.compact() ? 5.0f : 6.0f);
    }

    private float tileW() {
        return (this.w - StylePickerWidget.gap()) / 2.0f;
    }

    private float pictureH() {
        return Math.round(this.tileW() * (Density.dense() ? 0.4f : (Density.compact() ? 0.46f : 0.5f)));
    }

    private static float titleSize() {
        return Density.dense() ? 8.0f : (Density.compact() ? 8.8f : 9.8f);
    }

    private static float lineSize() {
        return Density.compact() ? 7.0f : 7.6f;
    }

    private static float textH() {
        return StylePickerWidget.titleSize() + StylePickerWidget.lineSize() + (Density.compact() ? 11.0f : 15.0f);
    }

    private float tileH() {
        return this.pictureH() + StylePickerWidget.textH();
    }

    private static float hintSize() {
        return Density.small();
    }

    @Override
    public float height() {
        return this.tileH() + 5.0f + StylePickerWidget.hintSize() + 4.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private WeaponDef shownDef() {
        WeaponDef d = this.module.selectedDef();
        if (!d.isVanilla()) {
            return d;
        }
        for (WeaponDef x : this.module.library.all()) {
            if (x.isVanilla() || x.isImported()) continue;
            return x;
        }
        return d;
    }

    private float tileX(int i) {
        return this.x + (float)i * (this.tileW() + StylePickerWidget.gap());
    }

    private int tileAt(float mx, float my) {
        float tw = this.tileW();
        float th = this.tileH();
        for (int i = 0; i < 2; ++i) {
            float tx = this.tileX(i);
            if (!(mx >= tx) || !(mx < tx + tw) || !(my >= this.y) || !(my < this.y + th)) continue;
            return i;
        }
        return -1;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float tw = this.tileW();
        float th = this.tileH();
        float ph = this.pictureH();
        float radius = Density.dense() ? 5.0f : 7.0f;
        int active = this.setting.get() == WeaponOptions.WeaponStyle.PIXELATED ? 1 : 0;
        this.ringX = this.ringX < 0.0f ? this.tileX(active) : Easing.approach(this.ringX, this.tileX(active), 18.0f, dt);
        WeaponDef def = this.shownDef();
        this.angle = (this.angle + dt * 26.0f) % 360.0f;
        float inset = Density.dense() ? 3.0f : 4.0f;
        float pw = tw - inset * 2.0f;
        float pictureH = ph - inset;
        this.drawn.clear();
        for (int i = 0; i < 2; ++i) {
            WeaponViews.Card c = this.tiles[i];
            c.def = def;
            c.angle = this.angle;
            c.cell = -1;
            if (Ui.clippedOut(this.tileX(i) + inset, this.y + inset, pw, pictureH)) continue;
            this.drawn.add(c);
        }
        int atlas = this.drawn.isEmpty() ? -1 : this.module.views().drawTiles(this.drawn, Math.round(pw * Ui.px), Math.round(pictureH * Ui.px));
        for (int i = 0; i < 2; ++i) {
            float tx = this.tileX(i);
            boolean over = mx >= tx && mx < tx + tw && my >= this.y && my < this.y + th;
            this.hover[i] = Easing.approach(this.hover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            Ui.surface(tx, this.y, tw, th, radius, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hover[i]));
        }
        StylePickerWidget.ringFill(this.ringX, this.y, tw, th, radius, accent);
        float ts = StylePickerWidget.titleSize();
        float ls = StylePickerWidget.lineSize();
        float textX0 = Density.compact() ? 7.0f : 9.0f;
        for (int i = 0; i < 2; ++i) {
            float tx = this.tileX(i);
            float px = tx + inset;
            float py = this.y + inset;
            if (atlas > 0 && this.tiles[i].cell >= 0) {
                this.module.views().tileUv(this.tiles[i].cell, this.uv);
                Ui.roundedImage(atlas, px, py, pw, pictureH, radius - 2.0f, this.uv[0], this.uv[1], this.uv[2], this.uv[3], -1);
            } else {
                Ui.gradientV(px, py, pw, pictureH, radius - 2.0f, -13749699, -15461095);
            }
            float titleY = this.y + ph + (Density.compact() ? 4.0f : 6.0f);
            Ui.textBold(TITLES[i], tx + textX0, titleY, ts, i == active ? Theme.TEXT : Theme.TEXT_DIM);
            Ui.text(Ui.ellipsize(LINES[i], ls, tw - textX0 * 2.0f, false), tx + textX0, titleY + ts + 3.0f, ls, Theme.TEXT_MUTED);
            Ui.registerControl(tx, this.y, tw, th, TITLES[i]);
            if (i != 1 || MenuMemory.seen(SEEN)) continue;
            float ns = Density.compact() ? 5.4f : 6.0f;
            float nh = Density.compact() ? 9.5f : 11.0f;
            float nw = Ui.widthBold("NEW", ns) + 8.0f;
            float nx = px + pw - nw - 4.0f;
            float ny = py + 4.0f;
            Ui.roundRect(nx, ny, nw, nh, nh / 2.0f, ColorUtil.withAlpha(accent, 0.92f));
            Ui.textMiddle("NEW", nx + 4.0f, ny + nh / 2.0f, ns, -1, true);
        }
        StylePickerWidget.ringLine(this.ringX, this.y, tw, th, radius, accent);
        Ui.text(Ui.ellipsize(HINT, StylePickerWidget.hintSize(), this.w, false), this.x, this.y + th + 5.0f, StylePickerWidget.hintSize(), Theme.TEXT_MUTED);
    }

    private static void ringFill(float rx, float ry, float rw, float rh, float radius, int accent) {
        Ui.glow(rx + rw / 2.0f, ry + rh / 2.0f, rw * 1.15f, ColorUtil.withAlpha(accent, 0.16f));
        Ui.roundRect(rx, ry, rw, rh, radius, Theme.ACCENT_SOFT);
    }

    private static void ringLine(float rx, float ry, float rw, float rh, float radius, int accent) {
        Ui.accentOutline(rx, ry, rw, rh, radius, 1.2f, accent);
    }

    static float[] ringForColorCheck(float rx, float ry, float rw, float rh, int accent) {
        float radius = Density.dense() ? 5.0f : 7.0f;
        StylePickerWidget.ringFill(rx, ry, rw, rh, radius, accent);
        Ui.textMiddle(TITLES[1], rx + 7.0f, ry + rh / 2.0f, StylePickerWidget.titleSize(), Theme.TEXT, true);
        StylePickerWidget.ringLine(rx, ry, rw, rh, radius, accent);
        return new float[]{rx + rw / 2.0f - 2.0f, ry - 1.5f, 4.0f, 4.0f};
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        int i = this.tileAt(mx, my);
        if (i >= 0) {
            this.setting.set(i == 1 ? WeaponOptions.WeaponStyle.PIXELATED : WeaponOptions.WeaponStyle.HD);
            MenuMemory.markSeen(SEEN);
            ModSounds.gui(Sfx.SELECT);
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        int i = this.tileAt(mx, my);
        return i >= 0 ? TIPS[i] : this.setting.getDescription();
    }
}


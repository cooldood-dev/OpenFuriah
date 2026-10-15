/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.popup;

import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.Popover;
import com.furiah.visuals.gui.widget.ColorWidget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.List;

public final class ColorPopover
extends Popover {
    private static final float PAD = 8.0f;
    private static final float SW = 13.0f;
    private static final float SG = 3.0f;
    private static final float LABEL_H = 12.0f;
    private final ColorSetting setting;
    private final ColorWidget picker;
    private final int startA;
    private final int startB;
    private String hoverTip;

    public ColorPopover(ColorSetting setting, int slot) {
        this.setting = setting;
        this.picker = new ColorWidget(setting).alwaysExpanded().inPopover();
        this.picker.appear = 1.0f;
        this.picker.editSlot(slot);
        this.startA = setting.getColorA();
        this.startB = setting.getColorB();
    }

    private int perRow() {
        return Math.max(1, (int)((this.preferredW() - 16.0f + 3.0f) / 16.0f));
    }

    private float stripH(int count) {
        int rows = Math.max(1, (count + this.perRow() - 1) / this.perRow());
        return 12.0f + (float)rows * 16.0f;
    }

    @Override
    protected float preferredW() {
        return 236.0f;
    }

    @Override
    protected float preferredH() {
        this.picker.w = this.preferredW() - 16.0f;
        return 8.0f + this.stripH(MenuPrefs.favorites().size()) + 4.0f + this.stripH(MenuPrefs.recents().size()) + 6.0f + this.picker.height() + 8.0f;
    }

    @Override
    protected void renderContent(float mx, float my, float dt, int accent) {
        this.hoverTip = null;
        float cy = this.y + 8.0f;
        cy = this.strip("FAVORITES", MenuPrefs.favorites(), "\u2605 a color in its row to keep it here", cy, mx, my, true);
        cy += 4.0f;
        cy = this.strip("RECENT", MenuPrefs.recents(), "Colors you pick show up here", cy, mx, my, false);
        Ui.rect(this.x + 8.0f, cy += 2.0f, this.w - 16.0f, 0.6f, Theme.DIVIDER);
        this.picker.x = this.x + 8.0f;
        this.picker.y = cy += 4.0f;
        this.picker.w = this.w - 16.0f;
        this.picker.render(mx, my, dt, accent);
    }

    private float strip(String label, List<Integer> colors, String empty, float top, float mx, float my, boolean favorites) {
        Ui.textMiddle(label, this.x + 8.0f, top + 5.0f, 6.6f, Theme.TEXT_MUTED, true);
        float sy = top + 12.0f;
        if (colors.isEmpty()) {
            Ui.textMiddle(empty, this.x + 8.0f, sy + 6.5f, 7.4f, Theme.TEXT_MUTED, false);
            return sy + 13.0f + 3.0f;
        }
        int per = this.perRow();
        for (int i = 0; i < colors.size(); ++i) {
            float sx = this.x + 8.0f + (float)(i % per) * 16.0f;
            float yy = sy + (float)(i / per) * 16.0f;
            int c = colors.get(i);
            if (c >>> 24 < 255) {
                Ui.checker(sx, yy, 13.0f, 13.0f, 3.5f, 3.0f);
            }
            Ui.roundRect(sx, yy, 13.0f, 13.0f, 3.5f, c);
            boolean over = mx >= sx && mx < sx + 13.0f && my >= yy && my < yy + 13.0f;
            Ui.outline(sx, yy, 13.0f, 13.0f, 3.5f, over ? 1.2f : 0.8f, over ? ColorUtil.withAlpha(-1, 0.9f) : Theme.OUTLINE_HOVER);
            if (!over) continue;
            this.hoverTip = ColorUtil.toHex(c) + (favorites ? "  (click: use it, right-click: remove)" : "  (click: use it)");
        }
        int rows = (colors.size() + per - 1) / per;
        return sy + (float)rows * 16.0f;
    }

    private int swatchAt(List<Integer> colors, float top, float mx, float my) {
        float sy = top + 12.0f;
        int per = this.perRow();
        for (int i = 0; i < colors.size(); ++i) {
            float sx = this.x + 8.0f + (float)(i % per) * 16.0f;
            float yy = sy + (float)(i / per) * 16.0f;
            if (!(mx >= sx) || !(mx < sx + 13.0f) || !(my >= yy) || !(my < yy + 13.0f)) continue;
            return i;
        }
        return -1;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        float cy = this.y + 8.0f;
        List<Integer> fav = MenuPrefs.favorites();
        int f = this.swatchAt(fav, cy, mx, my);
        if (f >= 0) {
            if (button == 1) {
                MenuPrefs.toggleFavorite(fav.get(f));
                ModSounds.gui(Sfx.CLICK);
            } else {
                this.picker.applyColor(fav.get(f));
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        List<Integer> rec = MenuPrefs.recents();
        int r = this.swatchAt(rec, cy += this.stripH(fav.size()) + 4.0f, mx, my);
        if (r >= 0) {
            this.picker.applyColor(rec.get(r));
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (this.picker.contains(mx, my)) {
            this.picker.mouseDown(mx, my, button);
        }
        return true;
    }

    @Override
    public void mouseDrag(float mx, float my) {
        this.picker.mouseDrag(mx, my);
    }

    @Override
    public void mouseUp(float mx, float my) {
        this.picker.mouseUp(mx, my);
    }

    @Override
    public boolean isDragging() {
        return this.picker.isDragging();
    }

    @Override
    public boolean wheel(float mx, float my, int wheel) {
        this.picker.mouseWheel(mx, my, wheel);
        return this.contains(mx, my);
    }

    @Override
    public boolean wantsKeys() {
        return this.picker.isFocused();
    }

    @Override
    public boolean keyTyped(char c, int key) {
        return this.picker.keyTyped(c, key);
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.hoverTip != null ? this.hoverTip : this.picker.tooltip(mx, my);
    }

    @Override
    protected void closed() {
        this.picker.unfocus();
        if (this.setting.getColorA() != this.startA) {
            MenuPrefs.used(this.setting.getColorA());
        }
        if (this.setting.getColorB() != this.startB && this.setting.getMode() == ColorSetting.Mode.GRADIENT) {
            MenuPrefs.used(this.setting.getColorB());
        }
    }
}


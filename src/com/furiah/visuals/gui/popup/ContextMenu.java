/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.popup;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.Popover;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;

public final class ContextMenu
extends Popover {
    private static final float PAD = 4.0f;
    private final String title;
    private final List<Item> items = new ArrayList<Item>();

    public ContextMenu(String title) {
        this.title = title;
    }

    public ContextMenu add(String label, String hint, boolean enabled, Runnable action) {
        this.items.add(new Item(label, hint, enabled, action));
        return this;
    }

    public ContextMenu add(String label, String hint, boolean enabled, Runnable action, String tooltip) {
        Item i = new Item(label, hint, enabled, action);
        i.tooltip = tooltip;
        this.items.add(i);
        return this;
    }

    @Override
    public String tooltip(float mx, float my) {
        float ry = this.y + 4.0f + this.titleH();
        for (Item i : this.items) {
            if (mx >= this.x && mx < this.x + this.w && my >= ry && my < ry + ContextMenu.row()) {
                return i.tooltip;
            }
            ry += ContextMenu.row();
        }
        return null;
    }

    private static float row() {
        return Math.max(16.0f, Density.row() - 1.0f);
    }

    private float titleH() {
        return this.title == null ? 0.0f : 15.0f;
    }

    @Override
    protected float preferredW() {
        float ts = Density.text();
        float max = this.title == null ? 0.0f : Ui.width(this.title, 7.4f);
        for (Item i : this.items) {
            max = Math.max(max, Ui.width(i.label, ts) + (i.hint == null ? 0.0f : Ui.width(i.hint, 7.4f) + 14.0f));
        }
        return Math.max(110.0f, max + 24.0f);
    }

    @Override
    protected float preferredH() {
        return 8.0f + this.titleH() + (float)this.items.size() * ContextMenu.row();
    }

    @Override
    protected void renderContent(float mx, float my, float dt, int accent) {
        float ts = Density.text();
        if (this.title != null) {
            Ui.textMiddle(Ui.ellipsize(this.title, 7.4f, this.w - 16.0f, false), this.x + 9.0f, this.y + 4.0f + 7.5f, 7.4f, Theme.TEXT_MUTED, false);
        }
        float ry = this.y + 4.0f + this.titleH();
        for (Item i : this.items) {
            boolean over = i.enabled && mx >= this.x && mx < this.x + this.w && my >= ry && my < ry + ContextMenu.row();
            i.hover = Easing.approach(i.hover, over ? 1.0f : 0.0f, 18.0f, dt);
            if (i.hover > 0.01f) {
                Ui.roundRect(this.x + 4.0f, ry + 1.0f, this.w - 8.0f, ContextMenu.row() - 2.0f, 5.0f, ColorUtil.withAlpha(Theme.ACCENT_SOFT, i.hover));
            }
            int color = !i.enabled ? Theme.TEXT_MUTED : ColorUtil.lerp(Theme.TEXT, accent, i.hover * 0.35f);
            Ui.textMiddle(i.label, this.x + 9.0f, ry + ContextMenu.row() / 2.0f, ts, color, false);
            if (i.hint != null) {
                Ui.textMiddle(i.hint, this.x + this.w - 9.0f - Ui.width(i.hint, 7.4f), ry + ContextMenu.row() / 2.0f, 7.4f, Theme.TEXT_MUTED, false);
            }
            ry += ContextMenu.row();
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        float ry = this.y + 4.0f + this.titleH();
        for (Item i : this.items) {
            if (my >= ry && my < ry + ContextMenu.row()) {
                if (i.enabled) {
                    Popovers.close(this);
                    i.action.run();
                } else {
                    ModSounds.gui(Sfx.ERROR);
                }
                return true;
            }
            ry += ContextMenu.row();
        }
        return true;
    }

    public static final class Item {
        final String label;
        final String hint;
        final boolean enabled;
        final Runnable action;
        String tooltip;
        float hover;

        public Item(String label, String hint, boolean enabled, Runnable action) {
            this.label = label;
            this.hint = hint;
            this.enabled = enabled;
            this.action = action;
        }
    }
}


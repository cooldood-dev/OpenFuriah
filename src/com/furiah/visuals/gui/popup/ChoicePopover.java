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
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.Arrays;
import java.util.Locale;

public final class ChoicePopover
extends Popover {
    private static final float PAD = 5.0f;
    private static final int MAX_ROWS = 10;
    private static final int SEARCH_FROM = 10;
    private final ModeSetting<?> setting;
    private final String[] labels;
    private final String[] descriptions;
    private final float[] hover;
    private final float minW;
    private String query = "";
    private int[] shown;
    private int highlight = -1;
    private float scroll;
    private float scrollShown;
    private float caret;

    public ChoicePopover(ModeSetting<?> setting, float minWidth) {
        this.setting = setting;
        Enum[] values = setting.getValues();
        this.labels = new String[values.length];
        this.descriptions = new String[values.length];
        for (int i = 0; i < values.length; ++i) {
            this.labels[i] = ModeSetting.displayName(values[i]);
            this.descriptions[i] = ModeSetting.description(values[i]);
        }
        this.hover = new float[values.length];
        this.minW = minWidth;
        this.filter();
        for (int s = 0; s < this.shown.length; ++s) {
            if (this.shown[s] != setting.getIndex()) continue;
            this.highlight = s;
            this.scrollShown = this.scroll = Math.max(0.0f, (float)(s - 5) * ChoicePopover.row());
        }
    }

    private boolean searchable() {
        return this.labels.length > 10;
    }

    private static float row() {
        return Math.max(16.0f, Density.row());
    }

    private float searchH() {
        return this.searchable() ? ChoicePopover.row() + 4.0f : 0.0f;
    }

    private void filter() {
        String q = this.query.trim().toLowerCase(Locale.ROOT);
        int[] idx = new int[this.labels.length];
        int n = 0;
        for (int i = 0; i < this.labels.length; ++i) {
            if (!q.isEmpty() && !this.labels[i].toLowerCase(Locale.ROOT).contains(q)) continue;
            idx[n++] = i;
        }
        this.shown = Arrays.copyOf(idx, n);
        this.highlight = n == 0 ? -1 : Math.min(Math.max(0, this.highlight), n - 1);
    }

    @Override
    protected float preferredW() {
        float max = 0.0f;
        for (String l : this.labels) {
            max = Math.max(max, Ui.widthBold(l, Density.text()));
        }
        return Math.max(this.minW, Math.min(260.0f, max + 34.0f));
    }

    @Override
    protected float preferredH() {
        int rows = Math.max(1, Math.min(10, this.shown.length));
        return 10.0f + this.searchH() + (float)rows * ChoicePopover.row();
    }

    private float listTop() {
        return this.y + 5.0f + this.searchH();
    }

    private float listH() {
        return (float)Math.max(1, Math.min(10, this.shown.length)) * ChoicePopover.row();
    }

    private float maxScroll() {
        return Math.max(0.0f, (float)this.shown.length * ChoicePopover.row() - this.listH());
    }

    @Override
    protected void renderContent(float mx, float my, float dt, int accent) {
        this.caret += dt;
        float ts = Density.text();
        if (this.searchable()) {
            float sy = this.y + 5.0f;
            float sh = ChoicePopover.row();
            Ui.surface(this.x + 5.0f, sy, this.w - 10.0f, sh, 6.0f, Theme.SURFACE);
            String shownQuery = this.query.isEmpty() ? "Search\u2026" : this.query;
            Ui.textMiddle(Ui.ellipsize(shownQuery, ts, this.w - 10.0f - 16.0f, false), this.x + 5.0f + 7.0f, sy + sh / 2.0f, ts, this.query.isEmpty() ? Theme.TEXT_MUTED : Theme.TEXT, false);
            if (this.caret % 1.0f < 0.55f) {
                float cx = this.x + 5.0f + 7.0f + (this.query.isEmpty() ? 0.0f : Ui.width(this.query, ts)) + 0.5f;
                Ui.rect(cx, sy + 4.0f, 0.8f, sh - 8.0f, Theme.TEXT);
            }
        }
        this.scroll = Math.max(0.0f, Math.min(this.maxScroll(), this.scroll));
        this.scrollShown = Easing.approach(this.scrollShown, this.scroll, 18.0f, dt);
        float top = this.listTop();
        float lh = this.listH();
        Ui.pushScissor(this.x, top, this.w, lh);
        int selected = this.setting.getIndex();
        float r = ChoicePopover.row();
        for (int s = 0; s < this.shown.length; ++s) {
            boolean sel;
            int i = this.shown[s];
            float ry = top + (float)s * r - this.scrollShown;
            if (ry + r < top || ry > top + lh) continue;
            boolean over = mx >= this.x && mx < this.x + this.w && my >= Math.max(ry, top) && my < Math.min(ry + r, top + lh);
            this.hover[i] = Easing.approach(this.hover[i], over ? 1.0f : 0.0f, 18.0f, dt);
            if (over) {
                this.highlight = s;
            }
            boolean bl = sel = i == selected;
            if (sel) {
                Ui.roundRect(this.x + 5.0f, ry + 1.0f, this.w - 10.0f, r - 2.0f, 5.0f, Theme.ACCENT_SOFT);
            } else if (this.hover[i] > 0.01f || s == this.highlight) {
                Ui.roundRect(this.x + 5.0f, ry + 1.0f, this.w - 10.0f, r - 2.0f, 5.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, Math.max(this.hover[i], 0.7f)));
            }
            if (sel) {
                Ui.circle(this.x + 5.0f + 6.0f, ry + r / 2.0f, 2.0f, accent);
            }
            Ui.textMiddle(Ui.ellipsize(this.labels[i], ts, this.w - 10.0f - 18.0f, sel), this.x + 5.0f + 12.0f, ry + r / 2.0f, ts, sel ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hover[i]), sel);
        }
        if (this.shown.length == 0) {
            Ui.textMiddle("Nothing matches", this.x + 5.0f + 12.0f, top + r / 2.0f, ts, Theme.TEXT_MUTED, false);
        }
        Ui.popScissor();
    }

    private int rowAt(float mx, float my) {
        float top = this.listTop();
        if (mx < this.x || mx >= this.x + this.w || my < top || my >= top + this.listH()) {
            return -1;
        }
        int s = (int)((my - top + this.scrollShown) / ChoicePopover.row());
        return s >= 0 && s < this.shown.length ? s : -1;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        int s = this.rowAt(mx, my);
        if (s >= 0 && button == 0) {
            this.pick(this.shown[s]);
        }
        return true;
    }

    private void pick(int i) {
        if (i != this.setting.getIndex()) {
            this.setting.setIndex(i);
        }
        ModSounds.gui(Sfx.CLICK);
        Popovers.close(this);
    }

    @Override
    public boolean wheel(float mx, float my, int wheel) {
        this.scroll -= Math.signum(wheel) * ChoicePopover.row() * 2.0f;
        return true;
    }

    @Override
    public boolean wantsKeys() {
        return true;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        if (key == 208 || key == 200) {
            if (this.shown.length > 0) {
                this.highlight = Math.max(0, Math.min(this.shown.length - 1, this.highlight + (key == 208 ? 1 : -1)));
                float r = ChoicePopover.row();
                float top = (float)this.highlight * r;
                if (top < this.scroll) {
                    this.scroll = top;
                } else if (top + r > this.scroll + this.listH()) {
                    this.scroll = top + r - this.listH();
                }
            }
            return true;
        }
        if (key == 28 || key == 156) {
            if (this.highlight >= 0 && this.highlight < this.shown.length) {
                this.pick(this.shown[this.highlight]);
            }
            return true;
        }
        if (!this.searchable()) {
            return true;
        }
        if (key == 14) {
            if (!this.query.isEmpty()) {
                this.query = this.query.substring(0, this.query.length() - 1);
                this.filter();
                ModSounds.key();
            }
            return true;
        }
        if (c >= ' ' && c != '\u007f' && this.query.length() < 32) {
            this.query = this.query + c;
            this.filter();
            this.scroll = 0.0f;
            this.caret = 0.0f;
            ModSounds.key();
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        int s = this.rowAt(mx, my);
        if (s < 0) {
            return null;
        }
        String d = this.descriptions[this.shown[s]];
        return d == null || d.isEmpty() ? null : d;
    }
}


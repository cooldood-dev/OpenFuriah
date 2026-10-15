/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.UiProbe;
import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import java.util.ArrayList;
import java.util.List;

final class ModulesPanel {
    static final int ACT_BACK = 600;
    static final int ACT_ALL_ON = 601;
    static final int ACT_ALL_OFF = 602;
    static final int ACT_UNDO = 603;
    static final int ACT_CUSTOMIZE = 604;
    static final int ACT_SETUP = 610;
    static final int ACT_ROW = 640;
    static final int ACT_END = 700;
    private static final long UNDO_MS = 5000L;
    private static final long REFRESH_MS = 250L;
    private final WaterMarkModule wm;
    private final List<IslandItem> items = new ArrayList<IslandItem>();
    private final List<String> details = new ArrayList<String>();
    private final List<Boolean> setup = new ArrayList<Boolean>();
    private final List<float[]> rowAnim = new ArrayList<float[]>();
    private long detailsAt;
    private int columns = 1;
    private int perColumn = 1;
    private float colW;
    private float nameW;
    private float detailW;
    private float rowH;
    private float rowGap;
    private float colGap;
    private float headerH;
    private float footerH;
    private float contentH;
    private float width;
    private float height;
    private float laidFor = -1.0f;
    private int laidColumns = -1;
    private int laidCount = -1;
    private float scroll;
    private float scrollTarget;
    private float scrollMax;
    private boolean[] undo;
    private long undoUntil;
    private float px;
    private float py;
    private float pw;
    private float ph;
    private float allOnX = -1.0f;
    private float allOnW;
    private float allOffX = -1.0f;
    private float allOffW;
    private float undoX = -1.0f;
    private float undoW;
    private float backW;
    private float linkX;
    private float linkW;

    ModulesPanel(WaterMarkModule wm) {
        this.wm = wm;
    }

    private void collect() {
        this.items.clear();
        this.items.addAll(this.wm.middleItems());
        while (this.rowAnim.size() < this.items.size()) {
            this.rowAnim.add(new float[]{-1.0f, 0.0f});
        }
    }

    void reset() {
        this.scroll = 0.0f;
        this.scrollTarget = 0.0f;
        this.laidFor = -1.0f;
        this.detailsAt = 0L;
        this.undo = null;
        this.undoUntil = 0L;
        for (float[] a : this.rowAnim) {
            a[0] = -1.0f;
        }
    }

    private void refreshDetails() {
        long now = System.currentTimeMillis();
        if (now - this.detailsAt < 250L && this.details.size() == this.items.size()) {
            return;
        }
        this.detailsAt = now;
        this.details.clear();
        this.setup.clear();
        boolean live = this.wm.panelLiveValues.get();
        for (IslandItem item : this.items) {
            String needs = item.panelSetup();
            if (needs != null) {
                this.details.add(needs);
                this.setup.add(Boolean.TRUE);
                continue;
            }
            String value = live && this.wm.isShown(item) ? item.panelValue() : null;
            this.details.add(value != null && !value.isEmpty() ? value : item.panelDescription());
            this.setup.add(Boolean.FALSE);
        }
    }

    private int columnsFor(IslandDraw d, IslandStyle s, float sw, float minW, int n) {
        WaterMarkModule.PanelColumns mode = this.wm.panelColumns.get();
        if (mode != WaterMarkModule.PanelColumns.AUTO) {
            return Math.max(1, Math.min(n, mode.count));
        }
        float room = sw * 0.7f;
        float one = this.colWidth(d, s, 1.0f);
        float scale = this.wm.scale.getFloat();
        if (sw >= 2300.0f && 3.0f * one + 2.0f * s.pad * 1.6f + 2.0f * s.pad <= room) {
            return Math.min(3, n);
        }
        if (scale >= 1.6f || sw < 900.0f || 2.0f * one + s.pad * 1.6f + 2.0f * s.pad > room) {
            return 1;
        }
        return Math.min(2, n);
    }

    private float colWidth(IslandDraw d, IslandStyle s, float detailShare) {
        return s.icon + s.gap + this.nameW + s.gap * 2.0f + this.detailW * detailShare + s.gap * 2.0f + ModulesPanel.switchW(s);
    }

    private static float switchW(IslandStyle s) {
        return s.icon * 1.9f;
    }

    private static float switchH(IslandStyle s) {
        return s.icon * 1.05f;
    }

    float[] measure(IslandDraw d, IslandStyle s, float sw, float sh, float minW, float maxH) {
        this.collect();
        this.refreshDetails();
        int n = this.items.size();
        int px = d.pixels(s.small);
        if (this.laidFor != (float)px || this.laidColumns != this.wm.panelColumns.get().ordinal() || this.laidCount != n) {
            this.laidFor = px;
            this.laidColumns = this.wm.panelColumns.get().ordinal();
            this.laidCount = n;
            this.nameW = 0.0f;
            this.detailW = 0.0f;
            for (int i = 0; i < n; ++i) {
                IslandItem item = this.items.get(i);
                this.nameW = Math.max(this.nameW, d.width(true, s.small, item.name));
                this.detailW = Math.max(this.detailW, d.width(false, s.small, this.details.get(i)));
                this.detailW = Math.max(this.detailW, d.width(false, s.small, item.panelDescription()));
            }
            this.detailW = Math.min(Math.max(this.detailW, d.width(false, s.small, "000 ms  ")), s.font * 11.0f);
            this.rowH = Math.round(s.height * 0.9f);
            this.rowGap = Math.max(1.0f, s.gap * 0.4f);
            this.colGap = s.pad * 1.6f;
            this.headerH = s.height;
            this.footerH = Math.round(s.height * 0.85f);
            this.columns = this.columnsFor(d, s, sw, minW, n);
            this.perColumn = Math.max(1, (n + this.columns - 1) / this.columns);
        }
        float pad = s.pad;
        float share = 1.0f;
        float most = sw * 0.7f;
        this.colW = this.colWidth(d, s, share);
        float want = pad + (float)this.columns * this.colW + (float)(this.columns - 1) * this.colGap + pad;
        if (want > most) {
            float over = want - most;
            float cut = Math.min(over / (float)this.columns, this.detailW * 0.7f);
            this.colW -= cut;
            want = pad + (float)this.columns * this.colW + (float)(this.columns - 1) * this.colGap + pad;
        }
        this.width = Math.max(minW, Math.min(want, Math.max(minW, most)));
        if (this.width > want) {
            this.colW += (this.width - want) / (float)this.columns;
        }
        this.contentH = (float)this.perColumn * this.rowH + (float)Math.max(0, this.perColumn - 1) * this.rowGap;
        float full = this.headerH + s.gap + this.contentH + s.gap + this.footerH;
        this.height = Math.min(full, Math.max(this.headerH + this.footerH + this.rowH, maxH));
        this.scrollMax = Math.max(0.0f, full - this.height);
        this.scrollTarget = Math.max(0.0f, Math.min(this.scrollMax, this.scrollTarget));
        this.scroll = Math.max(0.0f, Math.min(this.scrollMax, this.scroll));
        return new float[]{this.width, this.height};
    }

    float scroll() {
        return this.scroll;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void draw(IslandDraw d, IslandStyle s, float x, float y, float w, float h, float headerA, float rowsT, float rowsA, IslandItem.Hit hover, float dt) {
        boolean undoing;
        this.collect();
        this.refreshDetails();
        this.px = x;
        this.py = y;
        this.pw = w;
        this.ph = h;
        float base = d.getAlpha();
        float cy = y + this.headerH / 2.0f;
        this.scroll += (this.scrollTarget - this.scroll) * Math.min(1.0f, dt * 18.0f);
        if (Math.abs(this.scrollTarget - this.scroll) < 0.05f) {
            this.scroll = this.scrollTarget;
        }
        d.setAlpha(base * headerA);
        float ch = s.height * 0.72f;
        float lx = x + s.pad * 0.6f;
        this.backW = s.gap * 1.2f + s.icon * 0.95f + s.gap * 1.2f;
        ModulesPanel.control(d, lx, cy - ch / 2.0f, this.backW, ch, "panel \u2039");
        d.roundRect(lx, cy - ch / 2.0f, this.backW, ch, ch / 2.0f, ColorUtil.withAlpha(s.text, s.light ? 0.08f : 0.1f));
        float ic = s.icon * 0.95f;
        d.icon(IslandIcons.Icon.BACK, lx + (this.backW - ic) / 2.0f, cy - ic / 2.0f, ic, s.text);
        float tx = lx + this.backW + s.pad * 0.8f;
        d.textMiddle(true, s.small, "Modules", tx, cy, s.text);
        tx += d.width(true, s.small, "Modules");
        int on = 0;
        for (IslandItem item : this.items) {
            if (!this.wm.isShown(item)) continue;
            ++on;
        }
        String count = " \u00b7 " + on + " of " + this.items.size() + " on";
        d.textMiddle(false, s.small, count, tx, cy, s.muted);
        float rx = x + w - s.pad * 0.6f;
        boolean bl = undoing = this.undo != null && ClientClock.millis() < this.undoUntil;
        if (undoing) {
            this.undoW = this.chipW(d, s, "Undo");
            this.undoX = rx - this.undoW;
            this.chip(d, s, "Undo", this.undoX, cy, this.undoW, true);
            this.allOffX = -1.0f;
            this.allOnX = -1.0f;
        } else {
            this.undo = null;
            this.undoX = -1.0f;
            this.allOffW = this.chipW(d, s, "All off");
            this.allOffX = rx - this.allOffW;
            this.allOnW = this.chipW(d, s, "All on");
            this.allOnX = this.allOffX - s.gap - this.allOnW;
            this.chip(d, s, "All on", this.allOnX, cy, this.allOnW, false);
            this.chip(d, s, "All off", this.allOffX, cy, this.allOffW, false);
        }
        float lineY = y + this.headerH;
        d.rect(x + s.pad, lineY, w - s.pad * 2.0f, 1.0f / d.pixelsPerUnit(), ColorUtil.mulAlpha(s.separator, headerA));
        float top = lineY + s.gap;
        float bottom = y + h - this.footerH;
        float rowsTop = top - this.scroll;
        d.flush();
        Ui.pushScissor(d.X(x), d.Y(top), d.L(w), Math.max(0.0f, d.L(bottom - top)));
        try {
            for (int i = 0; i < this.items.size(); ++i) {
                float t;
                float a;
                int col = i / this.perColumn;
                int row = i % this.perColumn;
                float rx0 = x + s.pad + (float)col * (this.colW + this.colGap);
                float ry = rowsTop + (float)row * (this.rowH + this.rowGap);
                if (ry + this.rowH < top - 1.0f || ry > bottom + 1.0f || (a = rowsA * Easing.outCubic(t = rowsT < 0.0f ? 1.0f : Easing.clamp01((rowsT - (float)row * 0.02f - (float)col * 0.008f) / 0.12f))) <= 0.003f) continue;
                d.setAlpha(base * a);
                this.drawRow(d, s, i, rx0, ry + (1.0f - Easing.outCubic(t)) * 4.0f, this.colW, hover, dt);
            }
            d.flush();
        }
        finally {
            Ui.popScissor();
        }
        if (this.scrollMax > 0.5f) {
            float trackH;
            float view = trackH = bottom - top - 4.0f;
            float content = view + this.scrollMax;
            float barH = Math.max(12.0f, trackH * view / content);
            float by = top + 2.0f + (trackH - barH) * (this.scroll / this.scrollMax);
            d.setAlpha(base * rowsA);
            d.roundRect(x + w - s.pad * 0.45f - 2.0f, by, 2.5f, barH, 1.25f, ColorUtil.withAlpha(s.text, 0.35f));
        }
        d.setAlpha(base * headerA);
        String link = "Customize in the mod menu \u203a";
        this.linkW = d.width(false, s.small, link);
        this.linkX = x + w - s.pad - this.linkW;
        float fy = y + h - this.footerH / 2.0f;
        boolean overLink = hover.action == 604;
        ModulesPanel.control(d, this.linkX - 3.0f, fy - this.footerH / 2.0f + 2.0f, this.linkW + 6.0f, this.footerH - 4.0f, "panel link");
        d.textMiddle(false, s.small, link, this.linkX, fy, overLink ? s.text : s.muted);
        d.setAlpha(base);
    }

    static void control(IslandDraw d, float x, float y, float w, float h, String label) {
        if (UiProbe.recording() && d.getAlpha() >= 0.5f) {
            Ui.registerControl(d.X(x), d.Y(y), d.L(w), d.L(h), label);
        }
    }

    private float chipW(IslandDraw d, IslandStyle s, String label) {
        return s.gap * 1.6f + d.width(false, s.small, label) + s.gap * 1.6f;
    }

    private void chip(IslandDraw d, IslandStyle s, String label, float x, float cy, float w, boolean accent) {
        float ch = s.height * 0.72f;
        int fill = accent ? ColorUtil.withAlpha(s.accentAt(x + w / 2.0f), s.light ? 0.16f : 0.22f) : ColorUtil.withAlpha(s.text, s.light ? 0.08f : 0.1f);
        ModulesPanel.control(d, x, cy - ch / 2.0f, w, ch, "panel " + label);
        d.roundRect(x, cy - ch / 2.0f, w, ch, ch / 2.0f, fill);
        d.textMiddle(false, s.small, label, x + s.gap * 1.6f, cy, s.text);
    }

    private void drawRow(IslandDraw d, IslandStyle s, int i, float x, float y, float w, IslandItem.Hit hover, float dt) {
        IslandItem item = this.items.get(i);
        boolean on = this.wm.isShown(item);
        float[] an = this.rowAnim.get(i);
        an[0] = an[0] < 0.0f ? (on ? 1.0f : 0.0f) : Easing.approach(an[0], on ? 1.0f : 0.0f, 16.0f, dt);
        boolean over = hover.action == 640 + i || hover.action == 610 + i;
        an[1] = Easing.approach(an[1], over ? 1.0f : 0.0f, 18.0f, dt);
        float cy = y + this.rowH / 2.0f;
        int accent = s.accentAt(x + w / 2.0f);
        ModulesPanel.control(d, x - s.gap, y, w + s.gap * 2.0f, this.rowH, "row " + item.name);
        if (an[1] > 0.01f) {
            d.roundRect(x - s.gap, y, w + s.gap * 2.0f, this.rowH, Math.min(this.rowH / 2.0f, 7.0f), ColorUtil.mulAlpha(s.hover, an[1]));
        }
        int iconC = ColorUtil.lerp(s.dim, accent, an[0]);
        int nameC = ColorUtil.lerp(s.dim, s.text, an[0]);
        float ic = s.icon;
        IslandIcons.Icon icon = ModulesPanel.iconOf(item);
        if (icon != null) {
            d.icon(icon, x, cy - ic / 2.0f, ic, iconC);
        } else {
            float tw = d.width(true, s.small, "Aa");
            d.textMiddle(true, s.small, "Aa", x + (ic - tw) / 2.0f, cy, iconC);
        }
        float nx = x + ic + s.gap;
        d.textMiddle(true, s.small, item.name, nx, cy, nameC);
        float dx = nx + this.nameW + s.gap * 2.0f;
        float sw = ModulesPanel.switchW(s);
        float sh = ModulesPanel.switchH(s);
        float room = x + w - sw - s.gap * 2.0f - dx;
        String detail = this.details.get(i);
        boolean link = this.setup.get(i);
        if (room > 4.0f) {
            String shown = ModulesPanel.ellipsize(d, s, detail, room);
            d.textMiddle(false, s.small, shown, dx, cy, link ? accent : s.muted);
        }
        float sx = x + w - sw;
        float sy = cy - sh / 2.0f;
        ModulesPanel.control(d, sx, sy, sw, sh, "switch " + item.name);
        ModulesPanel.drawSwitch(d, s, sx, sy, sw, sh, an[0], accent);
    }

    static void drawSwitch(IslandDraw d, IslandStyle s, float sx, float sy, float sw, float sh, float on, int accent) {
        int track = ColorUtil.lerp(ColorUtil.withAlpha(s.text, 0.2f), accent, on);
        d.roundRect(sx, sy, sw, sh, sh / 2.0f, track);
        float r = sh / 2.0f - 1.6f;
        float kx = sx + 1.6f + r + (sw - 3.2f - 2.0f * r) * on;
        d.circle(kx, sy + sh / 2.0f, r, -1);
    }

    private static String ellipsize(IslandDraw d, IslandStyle s, String text, float room) {
        if (d.width(false, s.small, text) <= room) {
            return text;
        }
        for (int end = text.length() - 1; end > 0; --end) {
            String t = text.substring(0, end).trim() + "\u2026";
            if (!(d.width(false, s.small, t) <= room)) continue;
            return t;
        }
        return "\u2026";
    }

    static IslandIcons.Icon iconOf(IslandItem item) {
        return item.iconChoice != null && item.iconChoice.get() != null ? item.iconChoice.get() : item.listIcon;
    }

    boolean hit(float mx, float my, IslandStyle s, IslandItem.Hit hit) {
        if (mx < this.px || mx > this.px + this.pw || my < this.py || my > this.py + this.ph) {
            return false;
        }
        float cy = this.py + this.headerH / 2.0f;
        float ch = s.height * 0.72f;
        if (my < this.py + this.headerH) {
            float lx = this.px + s.pad * 0.6f;
            if (mx >= lx && mx < lx + this.backW) {
                hit.set(null, lx, cy - ch / 2.0f, this.backW, ch, 600, "Back to the quick settings (Esc)", true);
                return true;
            }
            if (this.undoX >= 0.0f && mx >= this.undoX && mx < this.undoX + this.undoW) {
                hit.set(null, this.undoX, cy - ch / 2.0f, this.undoW, ch, 603, "Every module back as it was", true);
                return true;
            }
            if (this.allOnX >= 0.0f && mx >= this.allOnX && mx < this.allOnX + this.allOnW) {
                hit.set(null, this.allOnX, cy - ch / 2.0f, this.allOnW, ch, 601, "Turn every module on", true);
                return true;
            }
            if (this.allOffX >= 0.0f && mx >= this.allOffX && mx < this.allOffX + this.allOffW) {
                hit.set(null, this.allOffX, cy - ch / 2.0f, this.allOffW, ch, 602, "Turn every module off", true);
                return true;
            }
            hit.set(null, this.px, this.py, this.pw, this.headerH, 0, null, false);
            return true;
        }
        float fy = this.py + this.ph - this.footerH;
        if (my >= fy) {
            if (mx >= this.linkX - 2.0f && mx < this.linkX + this.linkW + 2.0f) {
                hit.set(null, this.linkX - 3.0f, fy + 2.0f, this.linkW + 6.0f, this.footerH - 4.0f, 604, "Opens the menu at WaterMark \u203a Modules (order, options, icons)", true);
                return true;
            }
            hit.set(null, this.px, fy, this.pw, this.footerH, 0, null, false);
            return true;
        }
        float top = this.py + this.headerH + s.gap;
        float rowsTop = top - this.scroll;
        for (int i = 0; i < this.items.size(); ++i) {
            float sw;
            int col = i / this.perColumn;
            int row = i % this.perColumn;
            float rx0 = this.px + s.pad + (float)col * (this.colW + this.colGap);
            float ry = rowsTop + (float)row * (this.rowH + this.rowGap);
            if (!(mx >= rx0 - s.gap) || !(mx < rx0 + this.colW + s.gap) || !(my >= Math.max(ry, top)) || !(my < Math.min(ry + this.rowH, fy))) continue;
            IslandItem item = this.items.get(i);
            boolean on = this.wm.isShown(item);
            if (this.setup.size() > i && this.setup.get(i).booleanValue() && mx < rx0 + this.colW - (sw = ModulesPanel.switchW(s)) - s.gap) {
                hit.set(null, rx0 - s.gap, ry, this.colW + s.gap * 2.0f, this.rowH, 610 + i, item.name + ": " + this.details.get(i).replace(" \u203a", "") + " (opens its page in the menu)", true);
                return true;
            }
            hit.set(null, rx0 - s.gap, ry, this.colW + s.gap * 2.0f, this.rowH, 640 + i, item.name + (on ? ": on (click to turn off)" : ": off (click to turn on)"), true);
            return true;
        }
        hit.set(null, this.px, this.py, this.pw, this.ph, 0, null, false);
        return true;
    }

    boolean wheel(int dwheel) {
        if (this.scrollMax <= 0.5f || dwheel == 0) {
            return false;
        }
        this.scrollTarget = Math.max(0.0f, Math.min(this.scrollMax, this.scrollTarget - Math.signum(dwheel) * (this.rowH + this.rowGap) * 2.0f));
        return true;
    }

    void click(int action) {
        int i;
        this.collect();
        if (action == 600) {
            this.wm.openModulesRow(false);
        } else if (action == 601 || action == 602) {
            boolean target = action == 601;
            this.undo = new boolean[this.items.size()];
            for (int i2 = 0; i2 < this.items.size(); ++i2) {
                IslandItem item = this.items.get(i2);
                this.undo[i2] = this.wm.isShown(item);
                if (item.shown == null) continue;
                item.shown.set(target);
            }
            this.undoUntil = ClientClock.millis() + 5000L;
            this.detailsAt = 0L;
            this.wm.islandToggle(target);
        } else if (action == 603 && this.undo != null) {
            for (int i3 = 0; i3 < this.items.size() && i3 < this.undo.length; ++i3) {
                IslandItem item = this.items.get(i3);
                if (item.shown == null) continue;
                item.shown.set(this.undo[i3]);
            }
            this.undo = null;
            this.undoUntil = 0L;
            this.detailsAt = 0L;
            this.wm.islandClick();
        } else if (action == 604) {
            this.wm.islandClick();
            this.wm.openMenuAtModules(null);
        } else if (action >= 610 && action < 640) {
            int i4 = action - 610;
            if (i4 < this.items.size()) {
                this.wm.islandClick();
                this.wm.openMenuAtModules(this.items.get(i4));
            }
        } else if (action >= 640 && action < 700 && (i = action - 640) < this.items.size() && this.items.get((int)i).shown != null) {
            IslandItem item = this.items.get(i);
            item.shown.set(!item.shown.get());
            this.detailsAt = 0L;
            this.wm.islandToggle(item.shown.get());
        }
    }

    float[] layoutForTest() {
        return new float[]{this.columns, this.perColumn, this.width, this.height, this.scroll, this.scrollMax};
    }

    float[] rowForTest(String id, IslandStyle s) {
        float top = this.py + this.headerH + s.gap - this.scroll;
        for (int i = 0; i < this.items.size(); ++i) {
            if (!this.items.get((int)i).id.equals(id)) continue;
            int col = i / this.perColumn;
            int row = i % this.perColumn;
            float rx0 = this.px + s.pad + (float)col * (this.colW + this.colGap);
            float ry = top + (float)row * (this.rowH + this.rowGap);
            return new float[]{rx0 + this.colW - ModulesPanel.switchW(s) / 2.0f, ry + this.rowH / 2.0f};
        }
        return null;
    }

    List<String> detailsForTest() {
        this.collect();
        this.refreshDetails();
        ArrayList<String> out = new ArrayList<String>();
        for (int i = 0; i < this.items.size(); ++i) {
            out.add(this.items.get((int)i).id + " " + this.details.get(i) + (this.setup.get(i) != false ? " [setup]" : ""));
        }
        return out;
    }

    float[] buttonsForTest(IslandStyle s) {
        float cy = this.py + this.headerH / 2.0f;
        float fy = this.py + this.ph - this.footerH / 2.0f;
        float nan = Float.NaN;
        return new float[]{this.px + s.pad * 0.6f + this.backW / 2.0f, cy, this.allOnX < 0.0f ? nan : this.allOnX + this.allOnW / 2.0f, cy, this.allOffX < 0.0f ? nan : this.allOffX + this.allOffW / 2.0f, cy, this.undoX < 0.0f ? nan : this.undoX + this.undoW / 2.0f, cy, this.linkX + this.linkW / 2.0f, fy};
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.gui.MenuNav;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.ToggleWidget;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class ModuleListWidget
extends Widget
implements SearchList {
    private static final float ROW = 30.0f;
    private static final float INDENT = 26.0f;
    private static final float GAP = 3.0f;
    private final WaterMarkModule wm;
    private final Map<IslandItem, Row> rows = new HashMap<IslandItem, Row>();
    private final List<IslandItem> view = new ArrayList<IslandItem>();
    private IslandItem dragging;
    private float dragY;
    private float grab;
    private int dragFrom = -1;
    private int dragTo = -1;
    private String hoverTip;
    private Set<Object> filter;

    private boolean shows(IslandItem item) {
        return this.filter == null || this.filter.contains(item);
    }

    ModuleListWidget(WaterMarkModule wm) {
        this.wm = wm;
    }

    private Row row(IslandItem item) {
        Row r = this.rows.get(item);
        if (r == null) {
            r = new Row();
            this.rows.put(item, r);
        }
        return r;
    }

    private static String pageKey(IslandItem item) {
        return "module:" + item.id;
    }

    private boolean hasPage(IslandItem item) {
        return MenuNav.hasPage(this.wm, ModuleListWidget.pageKey(item));
    }

    private void openPage(IslandItem item) {
        MenuNav.openPage(this.wm, ModuleListWidget.pageKey(item));
    }

    @Override
    public float height() {
        float h = this.shows(this.wm.fv) ? 33.0f : 0.0f;
        List<IslandItem> middle = this.wm.middleItems();
        for (int i = 0; i < middle.size(); ++i) {
            if (!this.shows(middle.get(i))) continue;
            h += 33.0f;
        }
        return h + (this.shows(this.wm.gear) ? 33.0f : 0.0f);
    }

    private List<IslandItem> viewOrder() {
        this.view.clear();
        List<IslandItem> middle = this.wm.middleItems();
        this.view.addAll(middle);
        if (this.dragging != null && this.dragFrom >= 0 && this.dragTo >= 0 && this.dragFrom < this.view.size() && this.dragTo < this.view.size()) {
            this.view.add(this.dragTo, this.view.remove(this.dragFrom));
        }
        return this.view;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        IslandItem item;
        this.hoverTip = null;
        String expand = this.wm.takeExpandRequest();
        if (expand != null && (item = this.wm.find(expand)) != null) {
            MenuNav.openPage(this.wm, ModuleListWidget.pageKey(item));
        }
        boolean dragActive = this.dragging != null;
        float yy = this.y;
        if (this.shows(this.wm.fv)) {
            yy = this.layoutRow(this.wm.fv, yy, dt);
        }
        List<IslandItem> order = this.viewOrder();
        for (int i = 0; i < order.size(); ++i) {
            if (!this.shows(order.get(i))) continue;
            yy = this.layoutRow(order.get(i), yy, dt);
        }
        if (this.shows(this.wm.gear)) {
            yy = this.layoutRow(this.wm.gear, yy, dt);
        }
        float lastHeight = yy - this.y;
        if (this.shows(this.wm.fv)) {
            this.drawRow(this.wm.fv, mx, my, dt, accent, false, dragActive);
        }
        for (int i = 0; i < order.size(); ++i) {
            if (order.get(i) == this.dragging || !this.shows(order.get(i))) continue;
            this.drawRow(order.get(i), mx, my, dt, accent, false, dragActive);
        }
        if (this.shows(this.wm.gear)) {
            this.drawRow(this.wm.gear, mx, my, dt, accent, false, dragActive);
        }
        if (this.dragging != null) {
            Row r = this.row(this.dragging);
            r.shownY = Math.max(this.y, Math.min(this.y + lastHeight - 30.0f, this.dragY));
            this.drawRow(this.dragging, mx, my, dt, accent, true, dragActive);
        }
    }

    private float layoutRow(IslandItem item, float top, float dt) {
        Row r = this.row(item);
        r.y = top;
        float f = r.shownY = Float.isNaN(r.shownY) ? top : Easing.approach(r.shownY, top, 18.0f, dt);
        if (Math.abs(r.shownY - top) < 0.05f) {
            r.shownY = top;
        }
        return top + 30.0f + 3.0f;
    }

    private void drawRow(IslandItem item, float mx, float my, float dt, int accent, boolean lifted, boolean dragActive) {
        IslandIcons.Icon rowIcon;
        Row r = this.row(item);
        float ry = r.shownY;
        boolean pinned = item == this.wm.fv || item == this.wm.gear;
        boolean over = !lifted && !dragActive && mx >= this.x - 6.0f && mx < this.x + this.w + 6.0f && my >= ry && my < ry + 30.0f;
        r.hover = Easing.approach(r.hover, over || lifted ? 1.0f : 0.0f, 16.0f, dt);
        if (lifted) {
            Ui.shadow(this.x - 6.0f, ry + 3.0f, this.w + 12.0f, 30.0f, 8.0f, 12.0f, Theme.LIGHT ? 0x33000000 : 0x77000000);
            Ui.roundRect(this.x - 6.0f, ry, this.w + 12.0f, 30.0f, 8.0f, Theme.LIGHT ? -1 : -14933975);
            Ui.accentOutline(this.x - 6.0f, ry, this.w + 12.0f, 30.0f, 8.0f, 0.9f, accent);
        } else if (r.hover > 0.01f) {
            Ui.roundRect(this.x - 6.0f, ry, this.w + 12.0f, 30.0f, 8.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, r.hover));
        }
        float hx = this.x + 2.0f;
        float hy = ry + 15.0f;
        if (!pinned) {
            boolean overHandle = over && mx < this.x + 16.0f;
            int hc = ColorUtil.lerp(Theme.TEXT_MUTED, Theme.TEXT, overHandle || lifted ? 1.0f : 0.0f);
            for (int col = 0; col < 2; ++col) {
                for (int k = -1; k <= 1; ++k) {
                    Ui.circle(hx + 2.0f + (float)col * 4.5f, hy + (float)k * 4.5f, 1.2f, hc);
                }
            }
            if (overHandle) {
                this.hoverTip = "Drag to move " + item.name;
            }
        }
        float ix = this.x + 18.0f;
        boolean on = this.wm.isShown(item);
        int textColor = on ? Theme.TEXT : Theme.TEXT_DIM;
        IslandIcons.Icon icon = rowIcon = item.iconChoice != null && item.iconChoice.get() != null ? item.iconChoice.get() : item.listIcon;
        if (item == this.wm.fv) {
            Ui.textMiddleHeavy("FV", ix, hy, 9.6f, accent | 0xFF000000);
        } else if (rowIcon != null) {
            float s = 12.0f;
            Ui.image(IslandIcons.texture(), ix, hy - s / 2.0f, s, s, IslandIcons.u0(rowIcon), IslandIcons.v0(rowIcon), IslandIcons.u0(rowIcon) + IslandIcons.du(), IslandIcons.v0(rowIcon) + IslandIcons.dv(), on ? accent : Theme.TEXT_MUTED);
        } else {
            Ui.textMiddle("Aa", ix - 0.5f, hy, 8.4f, on ? accent : Theme.TEXT_MUTED, true);
        }
        float nx = ix + 26.0f - 6.0f;
        String name = item == this.wm.fv ? "Furiah's Visuals" : item.name;
        Ui.textMiddle(name, nx, hy, 10.0f, textColor, false);
        String note = this.note(item);
        float noteX = nx + Ui.width(name, 10.0f) + 8.0f;
        boolean page = this.hasPage(item);
        float rightEdge = this.x + this.w - 36.0f - (page ? 16.0f : 0.0f);
        if (note != null) {
            Ui.textMiddle(Ui.ellipsize(note, 8.0f, rightEdge - noteX, false), noteX, hy, 8.0f, Theme.TEXT_MUTED, false);
        }
        if (page) {
            ModuleListWidget.chevron(this.x + this.w - 48.0f + Easing.outCubic(r.hover) * 1.5f, hy, ColorUtil.lerp(Theme.TEXT_MUTED, accent, 0.3f + 0.7f * r.hover));
        }
        if (item != this.wm.fv) {
            float target = on ? 1.0f : 0.0f;
            r.knob = r.knob < 0.0f ? target : Easing.approach(r.knob, target, 18.0f, dt);
            ToggleWidget.drawSwitch(this.x + this.w - 28.0f, hy - 7.5f, 28.0f, 15.0f, r.knob, accent);
        }
        if (over && this.hoverTip == null) {
            this.hoverTip = item.description + (page ? "  (click for its settings)" : "");
        }
    }

    private static void chevron(float cx, float cy, int color) {
        for (int k = 0; k <= 5; ++k) {
            float f = (float)k / 5.0f;
            Ui.circle(cx - 1.8f + f * 3.6f, cy - 3.6f + f * 3.6f, 0.75f, color);
            Ui.circle(cx - 1.8f + f * 3.6f, cy + 3.6f - f * 3.6f, 0.75f, color);
        }
    }

    private String note(IslandItem item) {
        String why;
        if (item == this.wm.fv) {
            return "Always first";
        }
        if (item == this.wm.gear) {
            return "Always last \u00b7 quick settings with chat open";
        }
        if (item == this.wm.ping && !item.available()) {
            return "shows in multiplayer";
        }
        if (item == this.wm.audioItem && (why = this.wm.audio().unavailable()) != null) {
            return "unavailable";
        }
        if (item == this.wm.weatherItem && this.wm.weatherSource.get() == WaterMarkModule.WeatherSource.REAL && !this.wm.city.isSet()) {
            return "choose your city on its page";
        }
        return null;
    }

    private IslandItem rowAt(float my) {
        if (this.hitRow(this.wm.fv, my)) {
            return this.wm.fv;
        }
        for (IslandItem item : this.wm.middleItems()) {
            if (!this.hitRow(item, my)) continue;
            return item;
        }
        return this.hitRow(this.wm.gear, my) ? this.wm.gear : null;
    }

    private boolean hitRow(IslandItem item, float my) {
        Row r = this.rows.get(item);
        return r != null && this.shows(item) && my >= r.shownY && my < r.shownY + 30.0f;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        boolean pinned;
        if (!this.contains(mx, my)) {
            return false;
        }
        IslandItem item = this.rowAt(my);
        if (item == null || button != 0) {
            return item != null;
        }
        Row r = this.row(item);
        boolean bl = pinned = item == this.wm.fv || item == this.wm.gear;
        if (item != this.wm.fv && mx >= this.x + this.w - 34.0f) {
            item.shown.toggle();
            ModSounds.toggle(item.shown.get());
            return true;
        }
        if (!pinned && mx < this.x + 16.0f && this.filter == null) {
            List<IslandItem> middle = this.wm.middleItems();
            this.dragging = item;
            this.dragTo = this.dragFrom = middle.indexOf(item);
            this.grab = my - r.shownY;
            this.dragY = r.shownY;
            return true;
        }
        if (this.hasPage(item)) {
            this.openPage(item);
        }
        return true;
    }

    @Override
    public void mouseDrag(float mx, float my) {
        if (this.dragging == null) {
            return;
        }
        this.dragY = my - this.grab;
        List<IslandItem> middle = this.wm.middleItems();
        float center = this.dragY + 15.0f;
        int to = 0;
        for (int i = 0; i < middle.size(); ++i) {
            Row r;
            IslandItem other = middle.get(i);
            if (other == this.dragging || (r = this.rows.get(other)) == null || !(r.y + 15.0f < center)) continue;
            ++to;
        }
        this.dragTo = Math.max(0, Math.min(middle.size() - 1, to));
    }

    @Override
    public void mouseUp(float mx, float my) {
        if (this.dragging != null) {
            if (this.dragFrom >= 0 && this.dragTo >= 0 && this.dragFrom != this.dragTo) {
                this.wm.moveItem(this.dragFrom, this.dragTo);
                ModSounds.gui(Sfx.SELECT);
            }
            this.dragging = null;
            this.dragTo = -1;
            this.dragFrom = -1;
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.contains(mx, my) ? this.hoverTip : null;
    }

    private List<IslandItem> allItems() {
        ArrayList<IslandItem> all = new ArrayList<IslandItem>();
        all.add(this.wm.fv);
        all.addAll(this.wm.middleItems());
        all.add(this.wm.gear);
        return all;
    }

    @Override
    public void searchItems(SearchList.Items out) {
        for (IslandItem item : this.allItems()) {
            if (item == this.wm.fv) {
                out.item(item, "Furiah's Visuals", item.description, "FV");
                continue;
            }
            out.item(item, item.name, item.description, new String[0]);
        }
    }

    @Override
    public void searchFilter(Set<Object> keys) {
        this.filter = keys;
    }

    @Override
    public float reveal(Object key) {
        if (!(key instanceof IslandItem)) {
            return -1.0f;
        }
        float offset = 0.0f;
        for (IslandItem item : this.allItems()) {
            if (item == key) {
                return offset;
            }
            offset += 33.0f;
        }
        return -1.0f;
    }

    @Override
    public float revealHeight(Object key) {
        return 30.0f;
    }

    @Override
    public int searchVersion() {
        return 0;
    }

    private static final class Row {
        float shownY = Float.NaN;
        float knob = -1.0f;
        float hover;
        float y;

        private Row() {
        }
    }
}


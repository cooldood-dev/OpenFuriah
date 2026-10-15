/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuIcons;
import com.furiah.visuals.gui.SectionCategories;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchEntry;
import com.furiah.visuals.gui.search.SearchIndex;
import com.furiah.visuals.gui.search.SearchIndexes;
import com.furiah.visuals.gui.search.SearchQuery;
import com.furiah.visuals.gui.search.SearchResult;
import com.furiah.visuals.gui.widget.ScrollBar;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.render.ColorUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class GlobalSearch {
    private static final int PER_SECTION = 4;
    private final Host host;
    private final List<Module> modules;
    private final ScrollBar bar = new ScrollBar();
    private String tip;
    private String query = "";
    private final List<Found> found = new ArrayList<Found>();
    private int count;
    private int selected;
    private final List<Object[]> hits = new ArrayList<Object[]>();
    private float lastX;
    private float lastY;
    private float lastW;
    private float lastH;
    private Object hovered;

    GlobalSearch(Host host, List<Module> modules) {
        this.host = host;
        this.modules = SectionCategories.ordered(modules);
    }

    boolean searching() {
        return !SearchQuery.of(this.query).isEmpty();
    }

    int resultCount() {
        return this.count;
    }

    String where() {
        String s;
        int sections = 0;
        boolean settings = false;
        for (Found f : this.found) {
            if (f.module != null) {
                ++sections;
                continue;
            }
            settings = true;
        }
        String string = sections == 0 ? "" : (s = sections + (sections == 1 ? " section" : " sections"));
        return settings ? (s.isEmpty() ? "Settings" : s + " and Settings") : s;
    }

    void search(String text) {
        if (text.equals(this.query)) {
            return;
        }
        this.query = text;
        this.found.clear();
        this.count = 0;
        this.selected = 0;
        this.bar.jumpTo(0.0f);
        SearchQuery q = SearchQuery.of(text);
        if (q.isEmpty()) {
            return;
        }
        ArrayList<SearchResult> out = new ArrayList<SearchResult>();
        for (Module m : this.modules) {
            SearchIndex index = SearchIndexes.of(m);
            index.search(q, out);
            if (out.isEmpty()) continue;
            Found f = new Found(m.getId(), m.getName(), m);
            f.total = out.size();
            f.results.addAll(out.subList(0, Math.min(4, out.size())));
            this.found.add(f);
            this.count += out.size();
        }
        SearchIndex settings = this.host.settingsIndex();
        settings.search(q, out);
        if (!out.isEmpty()) {
            Found f = new Found(settings.page, settings.title, null);
            f.total = out.size();
            f.results.addAll(out.subList(0, Math.min(4, out.size())));
            this.found.add(f);
            this.count += out.size();
        }
    }

    void render(float x, float y, float w, float h, float mx, float my, float dt, int accent) {
        this.lastX = x;
        this.lastY = y;
        this.lastW = w;
        this.lastH = h;
        this.tip = null;
        this.hits.clear();
        boolean in = mx >= x - 10.0f && mx < x + w + 10.0f && my >= y && my < y + h;
        float hmx = in ? mx : -10000.0f;
        float hmy = in ? my : -10000.0f;
        Ui.pushScissor(x - 10.0f, y, w + 20.0f, h);
        float top = y - this.bar.scroll;
        float bottom = this.searching() ? this.drawResults(x, top, w, hmx, hmy, accent) : this.drawEmpty(x, top, w);
        Ui.popScissor();
        this.bar.update(bottom - top + 8.0f, h, dt);
        this.bar.draw(x + w + 8.0f, y, h, mx, my, dt, accent);
        this.hovered = null;
        for (Object[] hit : this.hits) {
            float hx = ((Float)hit[2]).floatValue();
            float hy = ((Float)hit[3]).floatValue();
            float hw = ((Float)hit[4]).floatValue();
            float hh = ((Float)hit[5]).floatValue();
            if (!(hmx >= hx) || !(hmx < hx + hw) || !(hmy >= hy) || !(hmy < hy + hh)) continue;
            this.hovered = hit.length > 6 ? hit[6] : hit[1];
            break;
        }
    }

    Object hoverTarget() {
        return this.hovered;
    }

    ScrollBar bar() {
        return this.bar;
    }

    private float drawEmpty(float x, float y, float w) {
        float ts = Density.text();
        Ui.textMiddle(Ui.ellipsize("Type to search every section and Settings at once.", ts, w, false), x, y + 14.0f, ts, Theme.TEXT_DIM, false);
        Ui.textMiddle(Ui.ellipsize("Pick a match to open its section with the setting highlighted (\u2191/\u2193 and Enter work too).", Density.small(), w, false), x, y + 30.0f, Density.small(), Theme.TEXT_MUTED, false);
        return y + 44.0f;
    }

    private float drawResults(float x, float y, float w, float mx, float my, int accent) {
        if (this.found.isEmpty()) {
            Ui.textMiddle("No setting in any section matches \u201c" + Ui.ellipsize(this.query.trim(), 9.0f, w * 0.5f, false) + "\u201d", x, y + 14.0f, 9.0f, Theme.TEXT_DIM, false);
            return y + 30.0f;
        }
        float rh = Density.compact() ? Density.row() + 2.0f : 24.0f;
        float ts = Density.text();
        float small = Density.small();
        int index = 0;
        for (Found f : this.found) {
            float hy = y + Density.header() / 2.0f;
            if (f.module != null) {
                MenuIcons.section(f.module.getId(), x + 6.0f, hy, 10.0f, accent);
            } else {
                FuriahScreen.gear(x + 6.0f, hy, 3.6f, accent, 0.0f);
            }
            String head = f.title.toUpperCase(Locale.ROOT);
            float hs = Density.headerText();
            Ui.textMiddle(head, x + 16.0f, hy, hs, Theme.TEXT_DIM, true);
            String n = f.total + (f.total == 1 ? " match" : " matches");
            float nx = x + 16.0f + Ui.widthBold(head, hs) + 8.0f;
            Ui.textMiddle(n, nx, hy, small, Theme.TEXT_MUTED, false);
            float lx = nx + Ui.width(n, small) + 8.0f;
            Ui.rect(lx, hy, Math.max(0.0f, x + w - lx), 0.6f, Theme.DIVIDER);
            y += Density.header() + 1.0f;
            for (SearchResult r : f.results) {
                String path;
                boolean sel;
                boolean over;
                SearchEntry e = r.entry;
                boolean bl = over = mx >= x - 6.0f && mx < x + w + 6.0f && my >= y && my < y + rh;
                if (over) {
                    this.selected = index;
                }
                boolean bl2 = sel = index == this.selected;
                if (sel) {
                    Ui.roundRect(x - 6.0f, y + 1.0f, w + 12.0f, rh - 2.0f, 6.0f, over ? Theme.ACCENT_SOFT : Theme.ACCENT_FAINT);
                    Ui.roundRect(x - 6.0f, y + 5.0f, 2.2f, rh - 10.0f, 1.1f, accent);
                }
                float cy = y + rh / 2.0f;
                String label = Ui.ellipsize(e.label, ts, w * 0.45f, true);
                Ui.textMiddle(label, x + 4.0f, cy, ts, Theme.TEXT, true);
                String string = path = e.group == null || e.group.isEmpty() ? "" : e.group;
                if (e.owner != null && !e.owner.isShown() && !e.owner.isMultiple()) {
                    path = e.owner.styleName() + (path.isEmpty() ? "" : " \u203a " + path);
                }
                float px = x + 4.0f + Ui.widthBold(label, ts) + 10.0f;
                Ui.textMiddle(Ui.ellipsize(path, small, x + w - 16.0f - px, false), px, cy, small, Theme.TEXT_MUTED, false);
                MenuIcons.jump(x + w - 6.0f, cy, ColorUtil.lerp(Theme.TEXT_MUTED, accent, sel ? 1.0f : 0.3f));
                this.hits.add(new Object[]{"result", f, Float.valueOf(x - 6.0f), Float.valueOf(y), Float.valueOf(w + 12.0f), Float.valueOf(rh), r});
                if (over && this.tip == null) {
                    this.tip = "Open " + f.title + " and show it there";
                }
                y += rh;
                ++index;
            }
            if (f.total > f.results.size()) {
                String more = "+" + (f.total - f.results.size()) + " more in " + f.title;
                float my2 = y + rh / 2.0f;
                boolean over = mx >= x && mx < x + Ui.width(more, small) + 8.0f && my >= y && my < y + rh;
                Ui.textMiddle(more, x + 4.0f, my2, small, ColorUtil.lerp(Theme.TEXT_MUTED, accent, over ? 1.0f : 0.3f), false);
                this.hits.add(new Object[]{"more", f, Float.valueOf(x), Float.valueOf(y), Float.valueOf(Ui.width(more, small) + 8.0f), Float.valueOf(rh)});
                y += rh;
            }
            y += 6.0f;
        }
        return y;
    }

    boolean mouseDown(float mx, float my, int button) {
        if (!(button == 0 && mx >= this.lastX - 10.0f && mx < this.lastX + this.lastW + 10.0f && my >= this.lastY && my < this.lastY + this.lastH)) {
            return false;
        }
        for (Object[] h : this.hits) {
            float hx = ((Float)h[2]).floatValue();
            float hy = ((Float)h[3]).floatValue();
            float hw = ((Float)h[4]).floatValue();
            float hh = ((Float)h[5]).floatValue();
            if (mx < hx || mx >= hx + hw || my < hy || my >= hy + hh) continue;
            Found f = (Found)h[1];
            this.host.reveal(f.page, this.query, "result".equals(h[0]) ? (SearchResult)h[6] : null);
            return true;
        }
        return true;
    }

    void wheel(int wheel) {
        this.bar.wheel(wheel);
    }

    boolean key(int keyCode) {
        if (!this.searching()) {
            return false;
        }
        int total = 0;
        for (Found f : this.found) {
            total += f.results.size();
        }
        if (keyCode == 208 || keyCode == 200) {
            if (total > 0) {
                this.selected = Math.max(0, Math.min(total - 1, this.selected + (keyCode == 208 ? 1 : -1)));
            }
            return true;
        }
        if (keyCode == 28 || keyCode == 156) {
            int i = 0;
            for (Found f : this.found) {
                for (SearchResult r : f.results) {
                    if (i++ != this.selected) continue;
                    this.host.reveal(f.page, this.query, r);
                    return true;
                }
            }
            return true;
        }
        return false;
    }

    String tooltip() {
        return this.tip;
    }

    List<String> describeForTest() {
        ArrayList<String> out = new ArrayList<String>();
        for (Found f : this.found) {
            StringBuilder sb = new StringBuilder(f.title).append(" ").append(f.total).append(":");
            for (SearchResult r : f.results) {
                sb.append(" ").append(r.entry.label).append(";");
            }
            out.add(sb.toString());
        }
        return out;
    }

    float[] resultForTest(String page) {
        for (Object[] h : this.hits) {
            if (!"result".equals(h[0]) || !((Found)h[1]).page.equals(page)) continue;
            return new float[]{((Float)h[2]).floatValue() + ((Float)h[4]).floatValue() / 2.0f, ((Float)h[3]).floatValue() + ((Float)h[5]).floatValue() / 2.0f};
        }
        return null;
    }

    private static final class Found {
        final String page;
        final String title;
        final Module module;
        final List<SearchResult> results = new ArrayList<SearchResult>();
        int total;

        Found(String page, String title, Module module) {
            this.page = page;
            this.title = title;
            this.module = module;
        }
    }

    static interface Host {
        public void reveal(String var1, String var2, SearchResult var3);

        public SearchIndex settingsIndex();
    }
}


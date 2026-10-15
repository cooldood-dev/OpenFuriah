/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.layout.LayoutEntry;
import com.furiah.visuals.gui.layout.SectionLayouts;
import com.furiah.visuals.gui.search.SearchEntry;
import com.furiah.visuals.gui.search.SearchIndex;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.search.SearchQuery;
import com.furiah.visuals.gui.search.SearchResult;
import com.furiah.visuals.gui.widget.ScrollBar;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class SectionSearch {
    static final float JUMP_W = 20.0f;
    private static final String HIDDEN_NOTE = "Shown in the section once the option it belongs to is on";
    private static final float OFFSCREEN = -10000.0f;
    private static final int MAX_OTHERS = 5;
    private static final long OTHERS_DELAY_NANOS = 110000000L;
    private final Host host;
    private final String page;
    private final String pageTitle;
    private SearchIndex index;
    private final Map<Setting, Widget> widgets;
    private final List<SearchResult> results = new ArrayList<SearchResult>();
    private final List<Row> rows = new ArrayList<Row>();
    private final List<Other> others = new ArrayList<Other>();
    private int otherCount;
    private long othersDue;
    private boolean othersOpen;
    private String didYouMean;
    private float didHover;
    private String text = "";
    private SearchQuery query = SearchQuery.of("");
    private int stateSignature;
    final ScrollBar bar = new ScrollBar();
    private Object selectedKey;
    private Object pulseKey;
    private long pulseStart;
    Widget pressed;
    private float lastSearchMicros;
    private float lastX;
    private float lastW;
    private float viewTop;

    private static float titleH() {
        return Density.header();
    }

    private static float linkH() {
        return Density.compact() ? Density.row() + 2.0f : 22.0f;
    }

    private static float snippetH() {
        return Density.compact() ? 11.0f : 13.0f;
    }

    SectionSearch(Host host, String page, String pageTitle, SearchIndex index, Map<Setting, Widget> widgets) {
        this.host = host;
        this.page = page;
        this.pageTitle = pageTitle;
        this.index = index;
        this.widgets = widgets;
    }

    String text() {
        return this.text;
    }

    boolean isActive() {
        return !this.query.isEmpty();
    }

    int resultCount() {
        return this.results.size();
    }

    List<SearchResult> results() {
        return this.results;
    }

    boolean revealTab(String tab) {
        for (Row r : this.rows) {
            if (r.kind != 0 || r.leaving || r.title == null || !r.title.equals(tab) && !r.title.startsWith(tab + " ")) continue;
            this.bar.target = Math.max(0.0f, Math.min(this.bar.max(), r.y - this.viewTop + this.bar.scroll));
            return true;
        }
        return false;
    }

    float lastSearchMicrosForTest() {
        return this.lastSearchMicros;
    }

    int otherCountForTest() {
        return this.otherCount;
    }

    List<Other> othersForTest() {
        return this.others;
    }

    String didYouMeanForTest() {
        return this.didYouMean;
    }

    List<String> rowsForTest() {
        ArrayList<String> out = new ArrayList<String>();
        block7: for (Row r : this.rows) {
            if (r.leaving) continue;
            switch (r.kind) {
                case 0: {
                    out.add("#" + r.title);
                    continue block7;
                }
                case 1: {
                    out.add("@" + r.title);
                    continue block7;
                }
                case 2: {
                    out.add(r.result.entry.label + (r.filter != null ? " " + r.filter.size() + " shown" : ""));
                    continue block7;
                }
                case 4: {
                    out.add(">" + r.other.index.title + " \u203a " + r.other.result.entry.path());
                    continue block7;
                }
                case 5: {
                    out.add("+more");
                    continue block7;
                }
            }
            out.add("!empty");
        }
        return out;
    }

    void update(String newText, SearchIndex newIndex) {
        boolean changed;
        boolean bl = changed = !newText.equals(this.text) || newIndex != this.index;
        if (changed) {
            boolean sameQuery = newIndex != this.index && newText.equals(this.text);
            boolean hadResults = this.query != null && !this.query.isEmpty() && !this.results.isEmpty();
            this.text = newText;
            this.index = newIndex;
            this.query = SearchQuery.of(this.text);
            long t0 = System.nanoTime();
            this.index.search(this.query, this.results);
            this.lastSearchMicros = (float)(System.nanoTime() - t0) / 1000.0f;
            if (!sameQuery && hadResults && !this.query.isEmpty() && this.results.isEmpty()) {
                ModSounds.noResults();
            }
            String string = this.didYouMean = this.results.isEmpty() ? this.index.didYouMean(this.query) : null;
            if (this.didYouMean != null && SearchQuery.of(this.didYouMean).isEmpty()) {
                this.didYouMean = null;
            }
            if (!sameQuery) {
                this.bar.jumpTo(0.0f);
                this.selectedKey = null;
                this.othersOpen = false;
            }
            this.others.clear();
            this.otherCount = 0;
            this.othersDue = this.query.isEmpty() ? 0L : System.nanoTime() + 110000000L;
            this.regroup();
        } else if (this.othersDue != 0L && System.nanoTime() >= this.othersDue) {
            this.othersDue = 0L;
            this.searchOthers();
            this.regroup();
        } else if (!this.query.isEmpty() && this.signature() != this.stateSignature) {
            this.regroup();
        }
    }

    private int signature() {
        int s = 1;
        for (int i = 0; i < this.results.size(); ++i) {
            SettingStyle o = this.results.get((int)i).entry.owner;
            if (o == null) continue;
            s = s * 31 + (o.isShown() ? 1 : 0) + (o.isActive() ? 2 : 0);
        }
        return s;
    }

    private void searchOthers() {
        this.others.clear();
        this.otherCount = 0;
        ArrayList<SearchResult> found = new ArrayList<SearchResult>();
        ArrayList<Other> all = new ArrayList<Other>();
        for (SearchIndex other : this.host.otherIndexes()) {
            other.search(this.query, found);
            for (SearchResult r : found) {
                SettingStyle o = r.entry.owner;
                if (!(o == null || o.isShown() || !o.foundElsewhereByNameOnly() || r.entry.row != null && r.entry.row.isFoundAnywhere() || r.groupStart >= 0 && r.groupStart < o.styleName().length())) continue;
                ++this.otherCount;
                all.add(new Other(other, r));
            }
        }
        Collections.sort(all, new Comparator<Other>(){

            @Override
            public int compare(Other a, Other b) {
                return a.result.tier - b.result.tier;
            }
        });
        for (int i = 0; i < all.size() && i < 5; ++i) {
            this.others.add((Other)all.get(i));
        }
    }

    /*
     * WARNING - void declaration
     */
    private void regroup() {
        void var8_22;
        this.stateSignature = this.signature();
        HashMap<Object, Row> old = new HashMap<Object, Row>();
        for (Row r : this.rows) {
            if (r.leaving) continue;
            old.put(r.key, r);
        }
        ArrayList<Row> fresh = new ArrayList<Row>();
        IdentityHashMap<Widget, Row> byWidget = new IdentityHashMap<Widget, Row>();
        LinkedHashMap groups = new LinkedHashMap();
        LinkedHashMap otherStyles = new LinkedHashMap();
        HashMap<String, int[]> groupRanges = new HashMap<String, int[]>();
        if (this.widgets != null) {
            for (SearchResult searchResult : this.results) {
                SearchEntry e = searchResult.entry;
                Widget w = e.row == null ? null : this.widgets.get(e.row);
                if (w == null) continue;
                Row row = (Row)byWidget.get(w);
                if (row == null) {
                    row = new Row(2, w);
                    row.widget = w;
                    row.result = searchResult;
                    byWidget.put(w, row);
                    SettingStyle owner = e.owner;
                    if (owner != null && !owner.isMultiple() && !owner.isShown()) {
                        SectionSearch.listOf(otherStyles, owner).add(row);
                    } else {
                        String g = SectionLayouts.groupOf(e.row);
                        if (g == null) {
                            String string = g = e.row.getGroup() == null ? "" : e.row.getGroup();
                        }
                        if (owner != null && owner.isMultiple() && e.group != null) {
                            g = e.group;
                        }
                        String title = owner != null && owner.isMultiple() && !owner.isActive() ? g + " (off)" : g;
                        SectionSearch.listOf(groups, title).add(row);
                        if (searchResult.groupStart >= 0 && g.equals(e.group) && !groupRanges.containsKey(title)) {
                            groupRanges.put(title, new int[]{searchResult.groupStart, searchResult.groupEnd});
                        }
                    }
                    if (e.kind == SearchEntry.Kind.SETTING) {
                        LayoutEntry le;
                        if (searchResult.snippet != null) {
                            row.snippet = searchResult.snippet;
                            row.snipA = searchResult.snippetStart;
                            row.snipB = searchResult.snippetEnd;
                        } else if (searchResult.choice != null) {
                            row.snippet = "Choice: " + searchResult.choice;
                            row.snipA = 8 + searchResult.choiceStart;
                            row.snipB = 8 + searchResult.choiceEnd;
                        } else if (!e.row.isVisibleIgnoringStyle()) {
                            le = SectionLayouts.entryOf(e.row);
                            row.snippet = le != null && le.parent != null ? "Shown once \u201c" + le.parent.getLabel() + "\u201d is on" : HIDDEN_NOTE;
                            row.snipB = 0;
                            row.snipA = 0;
                        } else {
                            le = SectionLayouts.entryOf(e.row);
                            if (le != null && le.parent != null) {
                                row.snippet = "Under \u201c" + le.parent.getLabel() + "\u201d";
                                row.snipB = 0;
                                row.snipA = 0;
                            }
                        }
                    }
                }
                row.all.add(searchResult);
                if (e.kind == SearchEntry.Kind.SETTING) {
                    row.whole = true;
                    continue;
                }
                if (e.key == null) continue;
                if (row.filter == null) {
                    row.filter = new HashSet<Object>();
                }
                row.filter.add(e.key);
            }
        }
        for (Map.Entry entry : groups.entrySet()) {
            if (!((String)entry.getKey()).isEmpty()) {
                Row t = this.title((String)entry.getKey(), old);
                int[] range = (int[])groupRanges.get(entry.getKey());
                t.titleRanges = range;
                fresh.add(t);
            }
            fresh.addAll((Collection)entry.getValue());
        }
        if (!otherStyles.isEmpty()) {
            fresh.add(this.title("Other " + ((SettingStyle)otherStyles.keySet().iterator().next()).kinds(), old));
            for (Map.Entry entry : otherStyles.entrySet()) {
                Row h = SectionSearch.carry(new Row(1, entry.getKey()), old);
                h.style = (SettingStyle)entry.getKey();
                h.title = ((SettingStyle)entry.getKey()).styleName();
                fresh.add(h);
                fresh.addAll((Collection)entry.getValue());
            }
        }
        if (!this.query.isEmpty()) {
            if (this.results.isEmpty()) {
                fresh.add(SectionSearch.carry(new Row(3, "empty"), old));
                if (!this.others.isEmpty()) {
                    fresh.add(this.title("Found in other sections", old));
                    for (Other other : this.others) {
                        fresh.add(this.otherRow(other, old));
                    }
                }
            } else if (this.otherCount > 0) {
                fresh.add(SectionSearch.carry(new Row(5, "more"), old));
                if (this.othersOpen) {
                    for (Other other : this.others) {
                        fresh.add(this.otherRow(other, old));
                    }
                }
            }
        }
        for (Row row : fresh) {
            if (row.kind != 2) continue;
            Row prev = (Row)old.get(row.key);
            if (prev != null) {
                row.appear = prev.appear;
                row.hover = prev.hover;
                row.jump = prev.jump;
                continue;
            }
            row.appear = 0.0f;
        }
        HashSet<Object> kept = new HashSet<Object>();
        for (Row r : fresh) {
            kept.add(r.key);
        }
        boolean bl = false;
        while (var8_22 < this.rows.size()) {
            Row r;
            r = this.rows.get((int)var8_22);
            if (!kept.contains(r.key) && r.appear > 0.01f) {
                r.leaving = true;
                fresh.add(Math.min((int)var8_22, fresh.size()), r);
            }
            ++var8_22;
        }
        this.rows.clear();
        this.rows.addAll(fresh);
        this.applyFilters();
        if (this.selectedKey == null || !this.has(this.selectedKey)) {
            this.selectedKey = null;
            for (Row r : this.rows) {
                if (!r.selectable()) continue;
                this.selectedKey = r.key;
                break;
            }
        }
    }

    private static <K> List<Row> listOf(Map<K, List<Row>> map, K key) {
        List<Row> list = map.get(key);
        if (list == null) {
            list = new ArrayList<Row>();
            map.put(key, list);
        }
        return list;
    }

    private Row title(String text, Map<Object, Row> old) {
        Row t = SectionSearch.carry(new Row(0, "t:" + text), old);
        t.title = text;
        return t;
    }

    private Row otherRow(Other o, Map<Object, Row> old) {
        Row r = SectionSearch.carry(new Row(4, "o:" + o.index.page + "#" + o.result.entry.order), old);
        r.other = o;
        return r;
    }

    private static Row carry(Row r, Map<Object, Row> old) {
        Row prev = old.get(r.key);
        float f = r.appear = prev != null ? prev.appear : 0.0f;
        if (prev != null) {
            r.hover = prev.hover;
            r.use = prev.use;
        }
        return r;
    }

    private boolean has(Object key) {
        for (Row r : this.rows) {
            if (!r.key.equals(key) || !r.selectable()) continue;
            return true;
        }
        return false;
    }

    private void applyFilters() {
        for (Row r : this.rows) {
            if (r.kind != 2 || r.leaving || !(r.widget instanceof SearchList)) continue;
            ((SearchList)((Object)r.widget)).searchFilter(r.whole ? null : r.filter);
        }
    }

    void clearFilters() {
        if (this.widgets == null) {
            return;
        }
        for (Widget w : this.widgets.values()) {
            if (!(w instanceof SearchList)) continue;
            ((SearchList)((Object)w)).searchFilter(null);
        }
    }

    void drawPage(float x, float y, float w, float h, float mx, float my, boolean mouseFree, Widget active, float dt, int accent) {
        boolean mouseIn = mouseFree && mx >= x - 8.0f && mx < x + w + 8.0f && my >= y && my < y + h;
        Ui.pushScissor(x - 10.0f, y, w + 20.0f, h);
        float content = this.drawRows(x, y - this.bar.scroll, w, y, y + h, mouseIn || active != null ? mx : -10000.0f, mouseIn || active != null ? my : -10000.0f, active, dt, accent);
        Ui.popScissor();
        this.bar.update(content + 10.0f, h, dt);
        this.bar.draw(x + w + 8.0f, y, h, active == null ? mx : -10000.0f, my, dt, accent);
    }

    float drawRows(float x, float top, float w, float clipTop, float clipBottom, float mx, float my, Widget active, float dt, int accent) {
        this.lastX = x;
        this.lastW = w;
        this.viewTop = clipTop;
        float y = top;
        boolean blocked = this.host.blocked();
        long now = ClientClock.nanos();
        for (int i = 0; i < this.rows.size(); ++i) {
            Row r = this.rows.get(i);
            float target = r.leaving ? 0.0f : 1.0f;
            float f = r.appear = r.appear < 0.0f ? target : Easing.approach(r.appear, target, 14.0f, dt);
            if (r.leaving && r.appear <= 0.003f) {
                this.rows.remove(i--);
                continue;
            }
            float full = this.height(r, w);
            float h = full * Easing.outCubic(Easing.clamp01(r.appear));
            r.y = y;
            r.h = h;
            if (h > 0.5f && y + h > clipTop - 2.0f && y < clipBottom + 2.0f) {
                Ui.pushScissor(x - 10.0f, Math.max(y, clipTop), w + 20.0f, Math.min(y + h, clipBottom) - Math.max(y, clipTop));
                Ui.pushAlpha(r.appear * r.appear);
                this.drawRow(r, x + (1.0f - r.appear) * 10.0f, y, w, mx, my, active, blocked, dt, accent, now);
                Ui.popAlpha();
                Ui.popScissor();
            }
            y += h;
        }
        return y - top;
    }

    private float height(Row r, float w) {
        switch (r.kind) {
            case 0: 
            case 1: {
                return SectionSearch.titleH();
            }
            case 2: {
                r.widget.w = w - 20.0f;
                return r.widget.height() + (r.snippet != null ? SectionSearch.snippetH() : 0.0f) + 4.0f;
            }
            case 3: {
                return this.didYouMean != null ? 48.0f : 32.0f;
            }
        }
        return SectionSearch.linkH();
    }

    private void drawRow(Row r, float x, float y, float w, float mx, float my, Widget active, boolean blocked, float dt, int accent, long now) {
        boolean disabled;
        switch (r.kind) {
            case 0: {
                this.drawTitle(r, x, y, w, accent);
                return;
            }
            case 1: {
                this.drawStyle(r, x, y, w, mx, my, dt, accent);
                return;
            }
            case 3: {
                this.drawEmpty(x, y, w, mx, my, dt, accent);
                return;
            }
            case 5: {
                this.drawMore(r, x, y, w, mx, my, dt, accent);
                return;
            }
            case 4: {
                this.drawOther(r, x, y, w, mx, my, dt, accent);
                return;
            }
        }
        boolean selected = r.key.equals(this.selectedKey);
        boolean pulsing = r.key.equals(this.pulseKey) && now - this.pulseStart < 1500000000L;
        float wh = r.widget.height();
        if (selected || pulsing) {
            float a;
            float f = a = selected ? 0.1f : 0.0f;
            if (pulsing) {
                float t = (float)(now - this.pulseStart) / 1.0E9f;
                a = Math.max(a, (0.14f + 0.12f * (float)Math.sin((double)t * 9.0)) * (1.0f - Easing.smoothstep(0.9f, 1.5f, t)));
            }
            if (a > 0.001f) {
                int fill = pulsing ? ColorUtil.withAlpha(Theme.ACCENT_SOFT_HOVER, Math.min(1.0f, a / 0.26f)) : Theme.ACCENT_FAINT;
                Ui.roundRect(x - 6.0f, y, w + 12.0f, wh + (r.snippet != null ? SectionSearch.snippetH() : 0.0f) + 2.0f, 8.0f, fill);
            }
            Ui.roundRect(x - 6.0f, y + 5.0f, 2.2f, Math.max(4.0f, wh - 10.0f), 1.1f, selected ? Theme.ACCENT : Theme.ACCENT_LINE);
        }
        Widget w0 = r.widget;
        w0.x = x;
        w0.y = y;
        w0.w = w - 20.0f;
        w0.appear = 1.0f;
        boolean bl = disabled = blocked || SectionSearch.unavailable(r) != null;
        if (w0 == active) {
            Ui.pushAlpha(1.0f);
        } else {
            Ui.pushAlpha(disabled ? 0.4f : 1.0f);
        }
        w0.render(disabled ? -10000.0f : mx, disabled ? -10000.0f : my, dt, accent);
        Ui.popAlpha();
        if (r.snippet != null) {
            SectionSearch.drawSnippet(r.snippet, r.snipA, r.snipB, x, y + wh + 1.0f, w - 20.0f, accent);
        }
        float jx = x + w - 10.0f;
        float jy = y + Math.min(14.0f, wh / 2.0f);
        boolean overJump = Math.abs(mx - jx) <= 8.0f && Math.abs(my - jy) <= 8.0f;
        r.jump = Easing.approach(r.jump, overJump ? 1.0f : 0.0f, 18.0f, dt);
        boolean overRow = mx >= x - 6.0f && mx < x + w + 6.0f && my >= y && my < y + wh;
        r.hover = Easing.approach(r.hover, overRow ? 1.0f : 0.0f, 16.0f, dt);
        float strength = Math.max(0.35f, Math.max(r.hover, Math.max(selected ? 1.0f : 0.0f, r.jump)));
        if (r.jump > 0.01f) {
            Ui.circle(jx, jy, 8.0f, ColorUtil.withAlpha(accent, 0.18f * r.jump));
        }
        SectionSearch.arrow(jx, jy, ColorUtil.withAlpha(ColorUtil.lerp(Theme.TEXT_MUTED, accent, Math.max(r.jump, selected ? 0.6f : 0.0f)), strength));
    }

    private static void arrow(float cx, float cy, int color) {
        float t;
        int i;
        for (i = 0; i <= 6; ++i) {
            t = (float)i / 6.0f;
            Ui.circle(cx - 3.2f + t * 6.4f, cy + 3.2f - t * 6.4f, 0.7f, color);
        }
        for (i = 1; i <= 4; ++i) {
            t = (float)i * 0.9f;
            Ui.circle(cx + 3.2f - t, cy - 3.2f, 0.7f, color);
            Ui.circle(cx + 3.2f, cy - 3.2f + t, 0.7f, color);
        }
    }

    private static void drawSnippet(String text, int a, int b, float x, float y, float w, int accent) {
        float size = Density.compact() ? 7.2f : 7.8f;
        Ui.text(Ui.ellipsize(text, size, w, false), x, y, size, Theme.TEXT_MUTED);
    }

    private void drawTitle(Row r, float x, float y, float w, int accent) {
        float ty = y + SectionSearch.titleH() / 2.0f - 2.0f;
        float ts = Density.headerText();
        Ui.glow(x + 3.0f, ty + 0.5f, 14.0f, ColorUtil.withAlpha(accent, 0.35f));
        Ui.circle(x + 3.0f, ty + 0.5f, 2.2f * ts / 8.2f, accent | 0xFF000000);
        String title = r.title.toUpperCase(Locale.ROOT);
        Ui.textMiddle(title, x + 11.0f, ty, ts, Theme.TEXT_DIM, true);
        float tw = Ui.widthBold(title, ts);
        Ui.rect(x + 17.0f + tw, ty, Math.max(0.0f, w - 17.0f - tw), 0.6f, Theme.DIVIDER);
    }

    private static String use(Row r) {
        return "Use this " + (r.style != null ? r.style.kind() : "style");
    }

    private float useX(Row r, float x, float w) {
        return x + w - Ui.width(SectionSearch.use(r), 8.0f) - 18.0f;
    }

    private void drawStyle(Row r, float x, float y, float w, float mx, float my, float dt, int accent) {
        float ty = y + SectionSearch.titleH() / 2.0f;
        String title = r.title;
        Ui.rect(x + 2.0f, ty, 5.0f, 0.8f, Theme.ACCENT_LINE);
        Ui.textMiddle(title, x + 12.0f, ty, 9.2f, Theme.TEXT, true);
        float ux = this.useX(r, x, w);
        float uw = x + w - ux;
        float uh = Math.min(17.0f, SectionSearch.titleH() - 2.0f);
        float uy = ty - uh / 2.0f;
        boolean over = mx >= ux && mx < ux + uw && my >= uy && my < uy + uh;
        r.use = Easing.approach(r.use, over ? 1.0f : 0.0f, 16.0f, dt);
        Ui.registerControl(ux, uy, uw, uh, "use style " + title);
        Ui.roundRect(ux, uy, uw, uh, uh / 2.0f, ColorUtil.lerp(Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, r.use));
        Ui.accentOutline(ux, uy, uw, uh, uh / 2.0f, 1.0f, r.use > 0.5f ? Theme.ACCENT_HOVER : accent);
        Ui.textMiddle(SectionSearch.use(r), ux + 9.0f, ty, 8.0f, ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.4f + 0.6f * r.use), false);
        float tw = Ui.widthBold(title, 9.2f);
        Ui.rect(x + 18.0f + tw, ty, Math.max(0.0f, ux - 8.0f - (x + 18.0f + tw)), 0.6f, Theme.DIVIDER);
    }

    private void drawEmpty(float x, float y, float w, float mx, float my, float dt, int accent) {
        String q = Ui.ellipsize(this.text.trim(), 9.4f, w * 0.6f, false);
        Ui.textMiddle("No options match \u201c" + q + "\u201d", x, y + 12.0f, 9.4f, Theme.TEXT, false);
        if (this.didYouMean != null) {
            String lead = "Did you mean ";
            float lw = Ui.width(lead, 8.6f);
            float dx = x + lw;
            float dy = y + 31.0f;
            float dw = Ui.widthHeavy(this.didYouMean, 8.6f);
            boolean over = mx >= dx - 2.0f && mx < dx + dw + 2.0f && my >= dy - 8.0f && my < dy + 8.0f;
            this.didHover = Easing.approach(this.didHover, over ? 1.0f : 0.0f, 16.0f, dt);
            Ui.textMiddle(lead, x, dy, 8.6f, Theme.TEXT_DIM, false);
            Ui.textMiddleHeavy(this.didYouMean, dx, dy, 8.6f, accent | 0xFF000000);
            Ui.rect(dx, dy + 5.5f, dw, 0.7f, ColorUtil.lerp(Theme.ACCENT_LINE, Theme.ACCENT, this.didHover));
            Ui.textMiddle("?", dx + dw + 1.0f, dy, 8.6f, Theme.TEXT_DIM, false);
        }
    }

    private void drawMore(Row r, float x, float y, float w, float mx, float my, float dt, int accent) {
        boolean over = mx >= x - 6.0f && mx < x + w + 6.0f && my >= y && my < y + SectionSearch.linkH();
        r.hover = Easing.approach(r.hover, over ? 1.0f : 0.0f, 16.0f, dt);
        if (r.hover > 0.01f) {
            Ui.roundRect(x - 6.0f, y + 1.0f, w + 12.0f, SectionSearch.linkH() - 2.0f, 7.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, r.hover));
        }
        String t = "Also in other sections (" + this.otherCount + ")";
        Ui.textMiddle(t, x, y + SectionSearch.linkH() / 2.0f, 8.2f, ColorUtil.lerp(Theme.TEXT_MUTED, accent, 0.3f + 0.5f * r.hover), false);
        float cx = x + Ui.width(t, 8.2f) + 8.0f;
        float cy = y + SectionSearch.linkH() / 2.0f;
        for (int i = -2; i <= 2; ++i) {
            float k = (float)Math.abs(i) / 2.0f;
            float px = this.othersOpen ? cx + (float)i * 1.1f : cx + (1.0f - k) * 2.0f - 1.0f;
            float py = this.othersOpen ? cy + (1.0f - k) * 2.0f - 1.0f : cy + (float)i * 1.1f;
            Ui.circle(px, py, 0.65f, Theme.TEXT_MUTED);
        }
    }

    private void drawOther(Row r, float x, float y, float w, float mx, float my, float dt, int accent) {
        boolean selected = r.key.equals(this.selectedKey);
        boolean over = mx >= x - 6.0f && mx < x + w + 6.0f && my >= y && my < y + SectionSearch.linkH();
        r.hover = Easing.approach(r.hover, over ? 1.0f : 0.0f, 16.0f, dt);
        float bg = Math.max(r.hover, selected ? 0.8f : 0.0f);
        if (bg > 0.01f) {
            Ui.roundRect(x - 6.0f, y + 1.0f, w + 12.0f, SectionSearch.linkH() - 2.0f, 7.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, bg));
        }
        if (selected) {
            Ui.roundRect(x - 6.0f, y + 6.0f, 2.2f, SectionSearch.linkH() - 12.0f, 1.1f, accent);
        }
        SearchEntry e = r.other.result.entry;
        String section = r.other.index.title;
        float cy = y + SectionSearch.linkH() / 2.0f;
        Ui.textMiddle(section, x + 4.0f, cy, 8.6f, Theme.TEXT_DIM, true);
        float sx = x + 4.0f + Ui.widthBold(section, 8.6f);
        String path = " \u203a " + e.path();
        Ui.textMiddle(Ui.ellipsize(path, 8.6f, w - (sx - x) - 20.0f, false), sx, cy, 8.6f, Theme.TEXT, false);
        SectionSearch.arrow(x + w - 10.0f, cy, ColorUtil.withAlpha(ColorUtil.lerp(Theme.TEXT_MUTED, accent, bg), 0.45f + 0.55f * bg));
    }

    boolean mouseDown(float mx, float my, int button) {
        this.pressed = null;
        boolean blocked = this.host.blocked();
        for (Row r : this.rows) {
            if (r.leaving || r.appear < 0.5f || my < r.y || my >= r.y + r.h) continue;
            switch (r.kind) {
                case 2: {
                    float jx = r.widget.x + r.widget.w + 10.0f;
                    float jy = r.y + Math.min(14.0f, r.widget.height() / 2.0f);
                    if (button == 0 && Math.abs(mx - jx) <= 8.0f && Math.abs(my - jy) <= 8.0f) {
                        this.host.reveal(r.result, r.widget);
                        return true;
                    }
                    if (blocked || SectionSearch.unavailable(r) != null) {
                        if (button == 0) {
                            ModSounds.gui(Sfx.ERROR);
                        }
                        return true;
                    }
                    this.selectedKey = r.key;
                    if (r.widget.mouseDown(mx, my, button)) {
                        this.pressed = r.widget;
                        return true;
                    }
                    return false;
                }
                case 1: {
                    if (button == 0 && this.onUse(r, mx, my)) {
                        r.style.show();
                        return true;
                    }
                    return false;
                }
                case 4: {
                    if (button == 0) {
                        this.host.openOther(r.other.index.page, this.text, r.other.result.entry);
                    }
                    return true;
                }
                case 5: {
                    if (button == 0) {
                        this.othersOpen = !this.othersOpen;
                        this.regroup();
                    }
                    return true;
                }
                case 3: {
                    if (button == 0 && this.didYouMean != null && my >= r.y + 22.0f) {
                        this.host.setQuery(this.didYouMean);
                    }
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    private boolean onUse(Row r, float mx, float my) {
        float uh = Math.min(17.0f, SectionSearch.titleH() - 2.0f);
        float ux = this.useX(r, this.lastX, this.lastW);
        float uw = this.lastX + this.lastW - ux;
        float uy = r.y + SectionSearch.titleH() / 2.0f - uh / 2.0f;
        return mx >= ux && mx < ux + uw && my >= uy && my < uy + uh;
    }

    boolean key(int keyCode) {
        if (keyCode == 208 || keyCode == 200) {
            Row r2;
            ArrayList<Row> sel = new ArrayList<Row>();
            int at = -1;
            for (Row r2 : this.rows) {
                if (!r2.selectable()) continue;
                if (r2.key.equals(this.selectedKey)) {
                    at = sel.size();
                }
                sel.add(r2);
            }
            if (sel.isEmpty()) {
                return true;
            }
            int next = at < 0 ? (keyCode == 208 ? 0 : sel.size() - 1) : Math.max(0, Math.min(sel.size() - 1, at + (keyCode == 208 ? 1 : -1)));
            r2 = (Row)sel.get(next);
            this.selectedKey = r2.key;
            float top = r2.y + this.bar.scroll - this.viewTop;
            this.bar.reveal(Math.max(0.0f, top - 26.0f), r2.h + 30.0f);
            return true;
        }
        if (keyCode == 28 || keyCode == 156) {
            for (Row r : this.rows) {
                if (!r.selectable() || !r.key.equals(this.selectedKey)) continue;
                if (r.kind == 2) {
                    this.host.reveal(r.result, r.widget);
                } else {
                    this.host.openOther(r.other.index.page, this.text, r.other.result.entry);
                }
                return true;
            }
            return true;
        }
        return false;
    }

    void highlight(SearchEntry e) {
        for (Row r : this.rows) {
            if (r.kind != 2 || r.leaving) continue;
            for (SearchResult res : r.all) {
                if (res.entry != e) continue;
                this.selectedKey = r.key;
                this.pulseKey = r.key;
                this.pulseStart = ClientClock.nanos();
                return;
            }
        }
    }

    Widget widgetForTest(String label) {
        for (Row r : this.rows) {
            if (r.kind != 2 || r.leaving) continue;
            for (SearchResult res : r.all) {
                if (!res.entry.label.equalsIgnoreCase(label)) continue;
                return r.widget;
            }
        }
        return null;
    }

    Widget widgetForTest(Setting setting) {
        Widget w = this.widgets == null ? null : this.widgets.get(setting);
        for (Row r : this.rows) {
            if (r.kind != 2 || r.leaving || w == null || r.widget != w) continue;
            return w;
        }
        return null;
    }

    boolean useStyleForTest(String style) {
        for (Row r : this.rows) {
            if (r.kind != 1 || r.leaving || !r.title.equalsIgnoreCase(style)) continue;
            r.style.show();
            return true;
        }
        return false;
    }

    boolean openOtherForTest(int index) {
        int n = 0;
        for (Row r : this.rows) {
            if (r.kind != 4 || r.leaving || n++ != index) continue;
            this.host.openOther(r.other.index.page, this.text, r.other.result.entry);
            return true;
        }
        return false;
    }

    boolean openOtherForTest(String page) {
        for (Row r : this.rows) {
            if (r.kind != 4 || r.leaving || !r.other.index.page.equals(page)) continue;
            this.host.openOther(r.other.index.page, this.text, r.other.result.entry);
            return true;
        }
        return false;
    }

    private static String unavailable(Row r) {
        return r.result == null || r.result.entry.row == null ? null : r.result.entry.row.unavailableReason();
    }

    String tooltip(float mx, float my) {
        for (Row r : this.rows) {
            if (r.leaving || r.appear < 0.5f || my < r.y || my >= r.y + r.h) continue;
            switch (r.kind) {
                case 2: {
                    float jx = r.widget.x + r.widget.w + 10.0f;
                    float jy = r.y + Math.min(14.0f, r.widget.height() / 2.0f);
                    if (Math.abs(mx - jx) <= 8.0f && Math.abs(my - jy) <= 8.0f) {
                        SettingStyle o = r.result.entry.owner;
                        return o != null && !o.isShown() && !o.isMultiple() ? "Use " + o.styleName() + " and show this option in the section" : "Show in the section (Enter)";
                    }
                    String why = SectionSearch.unavailable(r);
                    return why != null ? why : r.widget.tooltip(mx, my);
                }
                case 1: {
                    return this.onUse(r, mx, my) ? "Makes " + r.style.styleName() + " the selected " + r.style.kind() : null;
                }
                case 4: {
                    return "Open " + r.other.index.title + " and show it there";
                }
                case 5: {
                    return this.othersOpen ? "Hide the matches of the other sections" : "Show the best matches of the other sections";
                }
            }
            return null;
        }
        return null;
    }

    private static final class Row {
        static final int TITLE = 0;
        static final int STYLE = 1;
        static final int WIDGET = 2;
        static final int EMPTY = 3;
        static final int OTHER = 4;
        static final int MORE = 5;
        final int kind;
        final Object key;
        String title;
        int[] titleRanges;
        SettingStyle style;
        Widget widget;
        SearchResult result;
        final List<SearchResult> all = new ArrayList<SearchResult>();
        Set<Object> filter;
        boolean whole;
        String snippet;
        int snipA;
        int snipB;
        Other other;
        float appear = -1.0f;
        float hover;
        float jump;
        float use;
        boolean leaving;
        float y;
        float h;

        Row(int kind, Object key) {
            this.kind = kind;
            this.key = key;
        }

        boolean selectable() {
            return !this.leaving && (this.kind == 2 || this.kind == 4);
        }
    }

    static final class Other {
        final SearchIndex index;
        final SearchResult result;

        Other(SearchIndex index, SearchResult result) {
            this.index = index;
            this.result = result;
        }
    }

    static interface Host {
        public void reveal(SearchResult var1, Widget var2);

        public void openOther(String var1, String var2, SearchEntry var3);

        public void setQuery(String var1);

        public boolean blocked();

        public List<SearchIndex> otherIndexes();
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.layout.LayoutPage;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.BooleanSetting;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

final class TabRow {
    static final int FULL = 0;
    static final int SHORT = 1;
    static final int ICONS = 2;
    static final int MORE = 3;
    private static final float OFFSCREEN = -10000.0f;
    float x;
    float y;
    float w;
    float h;
    int mode;
    int forcedMode = -1;
    final List<Box> boxes = new ArrayList<Box>();
    final List<LayoutPage> overflow = new ArrayList<LayoutPage>();
    float moreX = -10000.0f;
    float moreW;
    private float litX = Float.NaN;
    private float litW;
    private LayoutPage litFor;
    private float moreHover;
    private final Map<LayoutPage, float[]> anim = new IdentityHashMap<LayoutPage, float[]>();
    private static final float GAP = 4.0f;
    private static final float DIVIDER = 9.0f;
    private static final float ICON_GAP = 4.0f;
    private static final float DOT_GAP = 5.0f;

    TabRow() {
    }

    float text() {
        return Density.dense() ? 7.4f : (Density.compact() ? 8.0f : 8.6f);
    }

    private float icon() {
        return this.h * 0.48f;
    }

    private float dotR() {
        return Density.dense() ? 2.2f : 2.6f;
    }

    private float pad() {
        return Density.dense() ? 5.5f : (Density.compact() ? 6.5f : 8.0f);
    }

    static float height() {
        return Density.dense() ? 17.0f : (Density.compact() ? 20.0f : 24.0f);
    }

    private float tabW(LayoutPage p, float labelW, float countW) {
        boolean dot = p.tab.getSwitch() != null;
        float pd = labelW < 0.0f ? this.pad() * 0.75f : this.pad();
        float wd = pd + this.icon() + (labelW < 0.0f ? 0.0f : 4.0f + labelW) + countW + (dot ? 5.0f + this.dotR() * 2.0f : 0.0f) + pd;
        return Math.max(wd, this.h);
    }

    private static boolean utility(LayoutPage p, int index) {
        return p.tab.dividerBefore() && index > 0;
    }

    private float countW(int count) {
        return count < 0 ? 0.0f : 5.0f + Math.max(this.h * 0.62f, Ui.width(String.valueOf(count), 7.0f) + 7.0f);
    }

    void layout(List<LayoutPage> tabs, LayoutPage open, int[] counts, float x, float y, float w, float h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.boxes.clear();
        this.overflow.clear();
        this.moreX = -10000.0f;
        int n = tabs.size();
        if (n == 0) {
            return;
        }
        float ts = this.text();
        float[] label = new float[n];
        float[] cw = new float[n];
        for (int i = 0; i < n; ++i) {
            label[i] = Ui.width(tabs.get((int)i).tab.getName(), ts);
            cw[i] = this.countW(counts == null ? -1 : counts[i]);
        }
        float sumIcons = this.sum(tabs, label, cw, -1.0f, true);
        int want = this.forcedMode;
        float room = w;
        float minLabel = Ui.width("Abcd\u2026", ts);
        if (want == 3) {
            room = Math.min(room, sumIcons * 0.55f);
        } else if (want == 1) {
            room = Math.min(room, (this.sum(tabs, label, cw, Float.MAX_VALUE, true) + this.sum(tabs, label, cw, minLabel, true)) / 2.0f);
        }
        float maxLabel = Float.MAX_VALUE;
        boolean utilityIcon = false;
        if (want == 0 || want < 0 && this.sum(tabs, label, cw, Float.MAX_VALUE, false) <= room) {
            this.mode = 0;
        } else if (want < 0 && this.sum(tabs, label, cw, Float.MAX_VALUE, true) <= room) {
            this.mode = 0;
            utilityIcon = true;
        } else if (want == 1 || want < 0 && this.sum(tabs, label, cw, minLabel, true) <= room) {
            this.mode = 1;
            utilityIcon = true;
            maxLabel = this.shortenedLabel(tabs, label, cw, room, minLabel);
        } else {
            this.mode = want == 2 || want < 0 && sumIcons <= room ? 2 : 3;
        }
        float moreRoom = this.mode == 3 ? h + 6.0f + 4.0f : 0.0f;
        float cx = x;
        boolean openPlaced = false;
        for (int i = 0; i < n; ++i) {
            boolean last;
            LayoutPage p = tabs.get(i);
            float lw = utilityIcon && TabRow.utility(p, i) ? -1.0f : (this.mode == 0 ? label[i] : (this.mode == 1 ? Math.min(label[i], maxLabel) : -1.0f));
            float tw = this.tabW(p, lw, cw[i]);
            float div = p.tab.dividerBefore() && i > 0 ? 9.0f : 0.0f;
            boolean bl = last = i == n - 1;
            if (this.mode == 3) {
                boolean fits;
                float reserve = 0.0f;
                if (!openPlaced && open != null && p != open && tabs.indexOf(open) > i) {
                    reserve = this.tabW(open, -1.0f, cw[tabs.indexOf(open)]) + 4.0f;
                }
                boolean bl2 = fits = cx + div + tw + (last ? 0.0f : moreRoom) + reserve <= x + room + 0.01f;
                if (!fits && p != open) {
                    this.overflow.add(p);
                    continue;
                }
            }
            Box b = new Box(p);
            b.x = cx += div;
            b.w = tw;
            String string = lw < 0.0f ? null : (b.label = lw < label[i] - 0.5f ? Ui.ellipsize(p.tab.getName(), ts, lw, false) : p.tab.getName());
            if (p.tab.getSwitch() != null) {
                b.dotX = cx + tw - (lw < 0.0f ? this.pad() * 0.75f : this.pad()) - this.dotR();
            }
            this.boxes.add(b);
            if (p == open) {
                openPlaced = true;
            }
            cx += tw + 4.0f;
        }
        if (!this.overflow.isEmpty()) {
            this.moreW = h + 6.0f;
            this.moreX = cx;
        }
    }

    private float sum(List<LayoutPage> tabs, float[] label, float[] cw, float maxLabel, boolean utilityIcon) {
        float sum = 4.0f * (float)(tabs.size() - 1);
        for (int i = 0; i < tabs.size(); ++i) {
            LayoutPage p = tabs.get(i);
            if (TabRow.utility(p, i)) {
                sum += 9.0f;
            }
            float lw = maxLabel < 0.0f || utilityIcon && TabRow.utility(p, i) ? -1.0f : Math.min(label[i], maxLabel);
            sum += this.tabW(p, lw, cw[i]);
        }
        return sum;
    }

    private float shortenedLabel(List<LayoutPage> tabs, float[] label, float[] cw, float room, float minLabel) {
        float lo = minLabel;
        float hi = 0.0f;
        for (float l : label) {
            hi = Math.max(hi, l);
        }
        for (int it = 0; it < 18; ++it) {
            float mid = (lo + hi) / 2.0f;
            if (this.sum(tabs, label, cw, mid, true) <= room) {
                lo = mid;
                continue;
            }
            hi = mid;
        }
        return lo;
    }

    private float[] anim(LayoutPage p) {
        float[] a = this.anim.get(p);
        if (a == null) {
            a = new float[]{0.0f, -1.0f, 0.0f};
            this.anim.put(p, a);
        }
        return a;
    }

    void draw(LayoutPage open, int[] counts, List<LayoutPage> tabs, boolean sectionOn, float mx, float my, boolean free, float dt, int accent) {
        float ts = this.text();
        float ic = this.icon();
        float r = this.dotR();
        Box openBox = null;
        for (Box b : this.boxes) {
            if (b.page != open) continue;
            openBox = b;
        }
        if (openBox != null) {
            if (Float.isNaN(this.litX) || this.litFor == null || !tabs.contains(this.litFor)) {
                this.litX = openBox.x;
                this.litW = openBox.w;
            } else {
                float k = 1.0f - (float)Math.exp(-dt * 18.0f);
                this.litX += (openBox.x - this.litX) * k;
                this.litW += (openBox.w - this.litW) * k;
            }
            this.litFor = open;
            Ui.roundRect(this.litX, this.y, this.litW, this.h, this.h / 2.0f, Theme.ACCENT_SOFT);
            Ui.accentOutline(this.litX, this.y, this.litW, this.h, this.h / 2.0f, 1.0f, accent);
        }
        for (int k = 0; k < this.boxes.size(); ++k) {
            boolean isOpen;
            boolean on;
            Box b;
            b = this.boxes.get(k);
            LayoutPage p = b.page;
            MiniSection t = p.tab;
            int i = tabs.indexOf(p);
            int count = counts == null || i < 0 ? -1 : counts[i];
            float[] a = this.anim(p);
            boolean over = free && mx >= b.x && mx < b.x + b.w && my >= this.y && my < this.y + this.h;
            boolean overDot = over && this.onDot(b, mx, my);
            a[0] = Easing.approach(a[0], over && !overDot ? 1.0f : 0.0f, 16.0f, dt);
            BooleanSetting sw = t.getSwitch();
            boolean bl = on = sw != null && sw.get();
            a[1] = a[1] < 0.0f ? (on ? 1.0f : 0.0f) : Easing.approach(a[1], on ? 1.0f : 0.0f, 14.0f, dt);
            a[2] = Easing.approach(a[2], overDot ? 1.0f : 0.0f, 18.0f, dt);
            boolean bl2 = isOpen = p == open;
            if (t.dividerBefore() && i > 0) {
                Ui.rect(b.x - 4.5f - 0.4f, this.y + this.h * 0.2f, 0.8f, this.h * 0.6f, Theme.DIVIDER);
            }
            Ui.registerControl(b.x, this.y, b.w, this.h, "tab " + t.getName());
            Ui.pushAlpha(count == 0 ? 0.42f : 1.0f);
            if (!isOpen) {
                Ui.surface(b.x, this.y, b.w, this.h, this.h / 2.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, a[0]));
            }
            int tc = isOpen ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, a[0]);
            float pd = b.label == null ? this.pad() * 0.75f : this.pad();
            float ix = b.label == null && sw == null ? b.x + (b.w - ic) / 2.0f : b.x + pd;
            IslandIcons.draw(t.getIcon(), ix, this.y + (this.h - ic) / 2.0f, ic, isOpen ? accent : tc);
            float tx = ix + ic + 4.0f;
            if (b.label != null) {
                Ui.textMiddle(b.label, tx, this.y + this.h / 2.0f, ts, tc, isOpen);
                tx += Ui.width(b.label, ts);
            } else {
                tx -= 4.0f;
            }
            if (count >= 0) {
                String s = String.valueOf(count);
                float pw = Math.max(this.h * 0.62f, Ui.width(s, 7.0f) + 7.0f);
                float ph = this.h * 0.62f;
                float pxl = tx + 5.0f;
                Ui.roundRect(pxl, this.y + (this.h - ph) / 2.0f, pw, ph, ph / 2.0f, count > 0 ? Theme.ACCENT_SOFT : Theme.SURFACE_HOVER);
                Ui.textMiddle(s, pxl + (pw - Ui.width(s, 7.0f)) / 2.0f, this.y + this.h / 2.0f, 7.0f, count > 0 ? Theme.TEXT : Theme.TEXT_MUTED, false);
            }
            if (!Float.isNaN(b.dotX)) {
                TabRow.dot(b.dotX, this.y + this.h / 2.0f, r, a[1], a[2], accent, sectionOn);
            }
            Ui.popAlpha();
        }
        if (this.moreX > -5000.0f) {
            boolean over = free && mx >= this.moreX && mx < this.moreX + this.moreW && my >= this.y && my < this.y + this.h;
            this.moreHover = Easing.approach(this.moreHover, over ? 1.0f : 0.0f, 16.0f, dt);
            boolean anyOpen = this.overflow.contains(open);
            Ui.registerControl(this.moreX, this.y, this.moreW, this.h, "tabs \u22ef");
            if (anyOpen) {
                Ui.roundRect(this.moreX, this.y, this.moreW, this.h, this.h / 2.0f, Theme.ACCENT_SOFT);
                Ui.accentOutline(this.moreX, this.y, this.moreW, this.h, this.h / 2.0f, 1.0f, accent);
            } else {
                Ui.surface(this.moreX, this.y, this.moreW, this.h, this.h / 2.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.moreHover));
            }
            int c = ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.moreHover);
            for (int i = -1; i <= 1; ++i) {
                Ui.circle(this.moreX + this.moreW / 2.0f + (float)i * 3.6f, this.y + this.h / 2.0f, 1.2f, c);
            }
        }
    }

    static void dot(float cx, float cy, float r, float on, float hover, int accent, boolean sectionOn) {
        Ui.pushAlpha(sectionOn ? 1.0f : 0.5f);
        if (hover > 0.01f) {
            int ring = ColorUtil.lerp(Theme.TEXT_DIM, accent, on);
            Ui.circle(cx, cy, r + 3.0f * hover, ColorUtil.withAlpha(ring, 0.16f * hover));
            Ui.outline(cx - r - 3.0f, cy - r - 3.0f, (r + 3.0f) * 2.0f, (r + 3.0f) * 2.0f, r + 3.0f, 0.8f, ColorUtil.withAlpha(ring, 0.7f * hover));
        }
        if (on > 0.01f) {
            Ui.glow(cx, cy, r * 5.0f, ColorUtil.withAlpha(accent, 0.4f * on));
        }
        Ui.circle(cx, cy, r, ColorUtil.lerp(Theme.TEXT_DIM, accent, on));
        Ui.popAlpha();
    }

    boolean onDot(Box b, float mx, float my) {
        if (Float.isNaN(b.dotX)) {
            return false;
        }
        float half = Math.max(6.0f, this.dotR() + 3.5f);
        return Math.abs(mx - b.dotX) <= half && Math.abs(my - (this.y + this.h / 2.0f)) <= Math.max(half, this.h / 2.0f);
    }

    Box at(float mx, float my) {
        if (my < this.y || my >= this.y + this.h) {
            return null;
        }
        for (Box b : this.boxes) {
            if (!(mx >= b.x) || !(mx < b.x + b.w)) continue;
            return b;
        }
        return null;
    }

    boolean onMore(float mx, float my) {
        return this.moreX > -5000.0f && mx >= this.moreX && mx < this.moreX + this.moreW && my >= this.y && my < this.y + this.h;
    }

    boolean contains(float mx, float my) {
        return my >= this.y && my < this.y + this.h && mx >= this.x && mx < this.x + this.w;
    }

    String tooltip(float mx, float my, int[] counts, List<LayoutPage> tabs) {
        boolean shortened;
        String count;
        if (this.onMore(mx, my)) {
            return this.overflow.size() + " more " + (this.overflow.size() == 1 ? "tab" : "tabs");
        }
        Box b = this.at(mx, my);
        if (b == null) {
            return null;
        }
        MiniSection t = b.page.tab;
        BooleanSetting sw = t.getSwitch();
        if (this.onDot(b, mx, my)) {
            return "Turn " + t.getName() + (sw.get() ? " off" : " on");
        }
        int i = tabs.indexOf(b.page);
        String string = counts == null || i < 0 ? "" : (counts[i] == 0 ? " (no matches)" : (count = counts[i] == 1 ? " (1 match)" : " (" + counts[i] + " matches)"));
        String state = sw == null ? "" : (sw.get() ? ": on" : ": off");
        boolean bl = shortened = b.label == null || !b.label.equals(t.getName());
        if (shortened || !count.isEmpty()) {
            return t.getName() + state + count;
        }
        return null;
    }

    Object hoverTarget(float mx, float my) {
        if (this.onMore(mx, my)) {
            return "tabs \u22ef";
        }
        Box b = this.at(mx, my);
        if (b == null) {
            return null;
        }
        return this.onDot(b, mx, my) ? (Object)this.anim(b.page) : b.page;
    }

    void reset() {
        this.litX = Float.NaN;
        this.litFor = null;
        this.anim.clear();
    }

    static final class Box {
        final LayoutPage page;
        float x;
        float w;
        String label;
        float dotX = Float.NaN;

        Box(LayoutPage page) {
            this.page = page;
        }
    }
}


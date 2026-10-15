/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.gui.Ui;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class UiProbe {
    private static boolean recording;
    private static int inert;
    private static float basePx;
    private static final List<Item> ITEMS;
    public static boolean overlay;

    private UiProbe() {
    }

    public static void begin() {
        ITEMS.clear();
        inert = 0;
        basePx = Ui.px;
        recording = true;
    }

    public static void end() {
        recording = false;
        inert = 0;
    }

    public static boolean recording() {
        return recording;
    }

    public static void pushInert() {
        ++inert;
    }

    public static void popInert() {
        if (inert > 0) {
            --inert;
        }
    }

    public static List<Item> items() {
        return ITEMS;
    }

    static void add(float x, float y, float w, float h, String label, boolean text) {
        if (!recording || inert > 0 || Ui.px != basePx || w <= 0.5f || h <= 0.5f || Ui.alpha() < 0.5f) {
            return;
        }
        float[] clip = Ui.currentClip();
        if (clip != null) {
            float x1 = Math.max(x, clip[0]);
            float y1 = Math.max(y, clip[1]);
            float x2 = Math.min(x + w, clip[0] + clip[2]);
            float y2 = Math.min(y + h, clip[1] + clip[3]);
            if (x2 - x1 <= 0.5f || y2 - y1 <= 0.5f) {
                return;
            }
            x = x1;
            y = y1;
            w = x2 - x1;
            h = y2 - y1;
        }
        ITEMS.add(new Item(x, y, w, h, label == null ? "" : label, text));
    }

    public static List<Overlap> overlaps(List<Item> items) {
        ArrayList<Overlap> out = new ArrayList<Overlap>();
        for (int i = 0; i < items.size(); ++i) {
            Item a = items.get(i);
            for (int j = i + 1; j < items.size(); ++j) {
                Item control;
                Item b = items.get(j);
                float area = a.overlapArea(b);
                if (area < 1.0f) continue;
                if (a.text && b.text) {
                    if (a.label.equals(b.label) && Math.abs(a.x - b.x) < 2.0f && Math.abs(a.y - b.y) < 2.0f) continue;
                    out.add(new Overlap(a, b, area));
                    continue;
                }
                if (!a.text && !b.text) {
                    if (a.contains(b, 0.5f) || b.contains(a, 0.5f)) continue;
                    out.add(new Overlap(a, b, area));
                    continue;
                }
                Item text = a.text ? a : b;
                Item item = control = a.text ? b : a;
                if (control.contains(text, 1.0f) || text.contains(control, 0.5f)) continue;
                out.add(new Overlap(a, b, area));
            }
        }
        return out;
    }

    public static void drawOverlay() {
        List<Overlap> bad = UiProbe.overlaps(ITEMS);
        Set red = Collections.newSetFromMap(new IdentityHashMap());
        for (Overlap o : bad) {
            red.add(o.a);
            red.add(o.b);
        }
        for (Item it : ITEMS) {
            int c = red.contains(it) ? -53200 : (it.text ? 1883291903 : -1606353024);
            Ui.outline(it.x, it.y, it.w, it.h, 0.0f, red.contains(it) ? 1.0f : 0.5f, c);
        }
        if (!bad.isEmpty()) {
            Ui.textMiddle(bad.size() + (bad.size() == 1 ? " overlap" : " overlaps"), 6.0f, 8.0f, 8.0f, -44976, true);
        }
    }

    static {
        ITEMS = new ArrayList<Item>();
    }

    public static final class Overlap {
        public final Item a;
        public final Item b;
        public final float area;

        Overlap(Item a, Item b, float area) {
            this.a = a;
            this.b = b;
            this.area = area;
        }

        public String toString() {
            return String.format(Locale.ROOT, "%s overlaps %s (%.1f units\u00b2)", this.a, this.b, Float.valueOf(this.area));
        }
    }

    public static final class Item {
        public final float x;
        public final float y;
        public final float w;
        public final float h;
        public final String label;
        public final boolean text;

        Item(float x, float y, float w, float h, String label, boolean text) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.label = label;
            this.text = text;
        }

        boolean contains(Item o, float slack) {
            return o.x >= this.x - slack && o.y >= this.y - slack && o.x + o.w <= this.x + this.w + slack && o.y + o.h <= this.y + this.h + slack;
        }

        float overlapArea(Item o) {
            float ix = Math.min(this.x + this.w, o.x + o.w) - Math.max(this.x, o.x);
            float iy = Math.min(this.y + this.h, o.y + o.h) - Math.max(this.y, o.y);
            return ix > 0.0f && iy > 0.0f ? ix * iy : 0.0f;
        }

        public String toString() {
            return String.format(Locale.ROOT, "%s '%s' at %.1f,%.1f %.1fx%.1f", this.text ? "text" : "control", this.label, Float.valueOf(this.x), Float.valueOf(this.y), Float.valueOf(this.w), Float.valueOf(this.h));
        }
    }
}


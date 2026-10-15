/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.layout;

import com.furiah.visuals.gui.layout.LayoutEntry;
import com.furiah.visuals.gui.layout.LayoutGroup;
import com.furiah.visuals.gui.layout.LayoutPage;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SectionLayout {
    public final Module module;
    public final List<LayoutPage> pages = new ArrayList<LayoutPage>();
    final Map<Setting, LayoutEntry> entries = new IdentityHashMap<Setting, LayoutEntry>();
    public final Map<Setting, String> noRow = new LinkedHashMap<Setting, String>();
    public final List<Setting> unplanned = new ArrayList<Setting>();
    final Map<Setting, String> renamed = new LinkedHashMap<Setting, String>();

    SectionLayout(Module module) {
        this.module = module;
    }

    public LayoutPage sectionPage() {
        return this.pages.get(0);
    }

    public LayoutPage page(String key) {
        for (LayoutPage p : this.pages) {
            if (!p.key.equals(key)) continue;
            return p;
        }
        return null;
    }

    public LayoutPage stylePage(SettingStyle style) {
        for (LayoutPage p : this.pages) {
            if (style == null || p.style != style && p.tab != style) continue;
            return p;
        }
        return null;
    }

    public List<LayoutPage> tabPages() {
        ArrayList<LayoutPage> out = new ArrayList<LayoutPage>();
        for (LayoutPage p : this.pages) {
            if (p.tab == null) continue;
            out.add(p);
        }
        return out;
    }

    public boolean tabbed() {
        for (LayoutPage p : this.pages) {
            if (p.tab == null) continue;
            return true;
        }
        return false;
    }

    public LayoutPage firstPage() {
        for (LayoutPage p : this.pages) {
            if (p.tab == null) continue;
            return p;
        }
        return this.pages.get(0);
    }

    public LayoutEntry entry(Setting s) {
        return this.entries.get(s);
    }

    public List<LayoutEntry> allEntries() {
        ArrayList<LayoutEntry> out = new ArrayList<LayoutEntry>();
        for (LayoutPage p : this.pages) {
            for (LayoutGroup g : p.groups) {
                out.addAll(g.entries);
            }
        }
        return out;
    }

    public Map<Setting, String> renamed() {
        return this.renamed;
    }
}


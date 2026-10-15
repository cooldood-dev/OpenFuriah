/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.layout;

import com.furiah.visuals.gui.layout.LayoutEntry;
import com.furiah.visuals.gui.layout.LayoutGroup;
import com.furiah.visuals.gui.layout.LayoutPage;
import com.furiah.visuals.gui.layout.Plan;
import com.furiah.visuals.gui.layout.SectionLayout;
import com.furiah.visuals.gui.layout.SectionLayouts;
import com.furiah.visuals.gui.layout.Slot;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.NoteSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public final class SettingsMap {
    private SettingsMap() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<String> write(List<Module> modules, File out) throws IOException {
        ArrayList<String> problems = new ArrayList<String>();
        StringBuilder body = new StringBuilder();
        StringBuilder table = new StringBuilder();
        table.append("| Section | Before | Rows | In the page header | Kept by a control | After |\n");
        table.append("|---|---:|---:|---:|---:|---:|\n");
        int before = 0;
        int rows = 0;
        int header = 0;
        int data = 0;
        for (Module m : modules) {
            SectionLayout l = SectionLayouts.of(m);
            int b = m.getSettings().size();
            int r = l.entries.size();
            int h = 1;
            int d = l.noRow.size() - 1;
            before += b;
            rows += r;
            header += h;
            data += d;
            if (r + h + d != b) {
                problems.add(m.getId() + ": " + b + " settings before, " + (r + h + d) + " after");
            }
            for (Setting s : l.unplanned) {
                problems.add(m.getId() + ": " + s.getId() + " is not in the plan");
            }
            SettingsMap.checkGroups(m, l, problems);
            table.append("| ").append(m.getName()).append(" | ").append(b).append(" | ").append(r).append(" | ").append(h).append(" | ").append(d).append(" | ").append(r + h + d).append(" |\n");
            SettingsMap.section(m, l, body);
        }
        table.append("| **All** | **").append(before).append("** | ").append(rows).append(" | ").append(header).append(" | ").append(data).append(" | **").append(rows + header + data).append("** |\n");
        StringBuilder sb = new StringBuilder();
        sb.append("# Settings map\n\n");
        sb.append("How the menu shows every section's settings (since 1.25.0). Made from the menu's layout tables ").append("(`gui/layout/Plans.java`) by `gradlew runDevClient -Pselftest=layout`; do not edit by hand.\n\n");
        sb.append("Every page uses the same order: **Main** (the style picker) \u00b7 **Colors** \u00b7 **Size & strength** \u00b7 **Motion** \u00b7 ").append("**When it shows** \u00b7 **Style options** (the selected style's own) \u00b7 the section's **feature groups** \u00b7 **Extras** \u00b7 ").append("**Advanced** (folded at first, with a count). Inside a group the most used come first, and a switch's options ").append("follow it, indented (written here as `Switch (+ Option, Option)`). Big features open as their own sub-page (\u203a).\n\n");
        sb.append("Only the menu changed: setting ids, configs, presets and codes are exactly as before, and the search finds every ").append("setting (by its new name and its old one).\n\n");
        sb.append("## Counts\n\n").append((CharSequence)table).append('\n');
        sb.append("*Before*: the section's settings. *Rows*: settings with their own row in the menu. *In the page header*: the ").append("section's on/off. *Kept by a control*: data with no row of its own (the order of the WaterMark's modules, ").append("Move HUD's positions, each Ambience style's on/off on its card...).\n\n");
        sb.append((CharSequence)body);
        try (OutputStreamWriter w = new OutputStreamWriter(Files.newOutputStream(out.toPath(), new OpenOption[0]), StandardCharsets.UTF_8);){
            w.write(sb.toString());
        }
        return problems;
    }

    private static void checkGroups(Module m, SectionLayout l, List<String> problems) {
        for (LayoutPage page : l.pages) {
            LinkedHashSet<SettingStyle> styles = new LinkedHashSet<SettingStyle>();
            for (LayoutEntry e : SettingsMap.entriesOf(page)) {
                if (e.setting == null || e.setting.getOwner() == null) continue;
                styles.add(e.setting.getOwner());
            }
            if (styles.isEmpty()) {
                styles.add(null);
            }
            for (SettingStyle st : styles) {
                int groups = 0;
                for (LayoutGroup g : page.groups) {
                    if (!SettingsMap.shownWith(g, st)) continue;
                    ++groups;
                }
                if (groups <= 8) continue;
                problems.add(m.getId() + " " + page + (st != null ? " (" + st.styleName() + ")" : "") + ": " + groups + " groups");
            }
        }
    }

    private static boolean shownWith(LayoutGroup g, SettingStyle st) {
        for (LayoutEntry e : g.entries) {
            if (e.setting != null && e.setting.getOwner() != null && e.setting.getOwner() != st) continue;
            return true;
        }
        return false;
    }

    private static List<LayoutEntry> entriesOf(LayoutPage page) {
        ArrayList<LayoutEntry> out = new ArrayList<LayoutEntry>();
        for (LayoutGroup g : page.groups) {
            out.addAll(g.entries);
        }
        return out;
    }

    private static void section(Module m, SectionLayout l, StringBuilder sb) {
        int b = m.getSettings().size();
        sb.append("## ").append(m.getName()).append("\n\n");
        sb.append("**").append(b).append(" settings before, ").append(l.entries.size() + l.noRow.size()).append(" after** (").append(l.entries.size()).append(" rows, ").append(l.noRow.size()).append(" without a row of their own).\n\n");
        int styleCount = SettingsMap.styleCount(l);
        if (l.tabbed()) {
            List<LayoutPage> tabs = l.tabPages();
            sb.append("Tabs: ");
            for (int i = 0; i < tabs.size(); ++i) {
                sb.append(i == 0 ? "" : " \u00b7 ").append(((LayoutPage)tabs.get((int)i)).title).append(" (").append(((LayoutPage)tabs.get(i)).count()).append(')');
            }
            sb.append(".\n\n");
        }
        for (LayoutPage page : l.pages) {
            if (page.style != null || l.tabbed() && page.isSection()) continue;
            String heading = page.isSection() ? "Section page" : (page.isTab() ? "Tab: " + page.title + " (" + page.count() + " settings)" : (page.parent != null && page.parent.isTab() ? "Sub-page: " + page.title + " (from the " + page.parent.title + " tab)" : "Sub-page: " + page.title));
            sb.append("### ").append(heading).append("\n\n");
            if (!page.isSection() && page.description != null) {
                sb.append(page.description).append("\n\n");
            }
            SettingsMap.groups(page, styleCount, sb);
        }
        ArrayList<LayoutPage> stylePages = new ArrayList<LayoutPage>();
        for (LayoutPage page : l.pages) {
            if (page.style == null) continue;
            stylePages.add(page);
        }
        if (!stylePages.isEmpty()) {
            sb.append("### Each style's page (opened from its card)\n\n");
            LinkedHashMap<String, ArrayList<String>> byGroup = new LinkedHashMap<String, ArrayList<String>>();
            for (LayoutPage layoutPage : stylePages) {
                for (LayoutGroup g : layoutPage.groups) {
                    ArrayList<String> list = (ArrayList<String>)byGroup.get(g.title);
                    if (list == null) {
                        list = new ArrayList<String>();
                        byGroup.put(g.title, list);
                    }
                    list.add(layoutPage.title + ": " + SettingsMap.join(g.entries));
                }
            }
            for (Map.Entry entry : byGroup.entrySet()) {
                sb.append("- **").append((String)entry.getKey()).append("**\n");
                for (String line : (List)entry.getValue()) {
                    sb.append("  - ").append(line).append('\n');
                }
            }
            sb.append('\n');
        }
        SettingsMap.changes(m, l, sb);
        sb.append("**Without a row of their own**\n\n");
        LinkedHashMap why = new LinkedHashMap();
        for (Map.Entry entry : l.noRow.entrySet()) {
            ArrayList<String> list = (ArrayList<String>)why.get(entry.getValue());
            if (list == null) {
                list = new ArrayList<String>();
                why.put(entry.getValue(), list);
            }
            list.add("`" + ((Setting)entry.getKey()).getId() + "`");
        }
        for (Map.Entry entry : why.entrySet()) {
            sb.append("- ").append(SettingsMap.capitalize((String)entry.getKey())).append(": ").append(SettingsMap.joinShort((List)entry.getValue())).append('\n');
        }
        sb.append('\n');
    }

    private static int styleCount(SectionLayout l) {
        LinkedHashSet<SettingStyle> styles = new LinkedHashSet<SettingStyle>();
        for (Setting s : l.module.getSettings()) {
            if (s.getOwner() == null) continue;
            styles.add(s.getOwner());
        }
        return styles.size();
    }

    private static void groups(LayoutPage page, int styleCount, StringBuilder sb) {
        int n = 1;
        for (LayoutGroup g : page.groups) {
            int settings = 0;
            for (LayoutEntry e : g.entries) {
                if (e.setting == null) continue;
                ++settings;
            }
            sb.append(n++).append(". **").append(g.title).append("**").append(g.collapsedByDefault() ? " (folded at first)" : "").append(": ");
            ArrayList shared = new ArrayList();
            LinkedHashMap<SettingStyle, ArrayList<LayoutEntry>> own = new LinkedHashMap<SettingStyle, ArrayList<LayoutEntry>>();
            LinkedHashMap<String, Integer> knobCount = new LinkedHashMap<String, Integer>();
            for (LayoutEntry e : g.entries) {
                String k;
                if (e.setting == null || e.setting.getOwner() == null || e.depth != 0) continue;
                Integer c = (Integer)knobCount.get(k = Plan.knob(e.setting) + "|" + e.setting.getLabel());
                knobCount.put(k, c == null ? 1 : c + 1);
            }
            LinkedHashSet<String> listed = new LinkedHashSet<String>();
            ArrayList<String> parts = new ArrayList<String>();
            for (int i = 0; i < g.entries.size(); ++i) {
                boolean common;
                LayoutEntry e = g.entries.get(i);
                if (e.depth > 0) continue;
                if (e.link != null) {
                    parts.add(e.link.title + " \u203a (sub-page, " + e.link.count() + " settings)");
                    continue;
                }
                Setting s = e.setting;
                SettingStyle o = s.getOwner();
                String string = Plan.knob(s) + "|" + s.getLabel();
                int count = o == null ? 1 : (Integer)knobCount.get(string);
                boolean bl = common = o != null && count > 1 && count * 2 >= styleCount && (styleCount > 6 || !o.isMultiple());
                if (o != null && !common) {
                    ArrayList<LayoutEntry> list = (ArrayList<LayoutEntry>)own.get(o);
                    if (list == null) {
                        list = new ArrayList<LayoutEntry>();
                        own.put(o, list);
                    }
                    list.add(e);
                    continue;
                }
                if (o != null) {
                    if (!listed.add(string)) continue;
                    parts.add(SettingsMap.describe(g, i) + (count == styleCount ? " (every " + SettingsMap.kindOf(o) + ")" : " (" + count + " " + SettingsMap.kindsOf(o) + ")"));
                    continue;
                }
                parts.add(SettingsMap.describe(g, i));
            }
            int common = 0;
            LinkedHashMap<SettingStyle, Integer> perStyle = new LinkedHashMap<SettingStyle, Integer>();
            for (LayoutEntry e : g.entries) {
                if (e.setting == null) continue;
                SettingStyle settingStyle = e.setting.getOwner();
                if (settingStyle == null) {
                    ++common;
                    continue;
                }
                Integer c = (Integer)perStyle.get(settingStyle);
                perStyle.put(settingStyle, c == null ? 1 : c + 1);
            }
            int most = 0;
            Iterator<Object> iterator = perStyle.values().iterator();
            while (iterator.hasNext()) {
                int n2 = (Integer)iterator.next();
                most = Math.max(most, n2);
            }
            sb.append(settings).append(settings == 1 ? " setting" : " settings");
            if (common + most != settings) {
                sb.append(", up to ").append(common + most).append(" at a time");
            }
            sb.append("\n");
            if (!parts.isEmpty()) {
                sb.append("   - ").append(SettingsMap.joinParts(parts)).append('\n');
            }
            for (Map.Entry entry : own.entrySet()) {
                ArrayList<String> mine = new ArrayList<String>();
                for (LayoutEntry le : (List)entry.getValue()) {
                    mine.add(SettingsMap.describe(g, g.entries.indexOf(le)));
                }
                sb.append("   - ").append(((SettingStyle)entry.getKey()).styleName()).append(": ").append(SettingsMap.joinParts(mine)).append('\n');
            }
        }
        sb.append('\n');
    }

    private static String describe(LayoutGroup g, int i) {
        LayoutEntry e = g.entries.get(i);
        StringBuilder sb = new StringBuilder(SettingsMap.name(e.setting));
        ArrayList<String> options = new ArrayList<String>();
        for (int k = i + 1; k < g.entries.size() && g.entries.get((int)k).depth > e.depth; ++k) {
            if (g.entries.get((int)k).depth != e.depth + 1) continue;
            options.add(SettingsMap.describe(g, k));
        }
        if (!options.isEmpty()) {
            sb.append(" (+ ").append(SettingsMap.join(options, ", ")).append(')');
        }
        return sb.toString();
    }

    private static String name(Setting s) {
        String label = s.getLabel();
        if (label == null || label.isEmpty()) {
            String string = label = s instanceof NoteSetting ? "(a tip)" : s.getId();
        }
        if (s instanceof ModeSetting && ((ModeSetting)s).getStyle() == ModeSetting.Style.CARDS) {
            label = label + " (cards)";
        }
        return label;
    }

    private static String join(List<LayoutEntry> entries) {
        ArrayList<String> parts = new ArrayList<String>();
        LayoutGroup g = entries.isEmpty() ? null : entries.get((int)0).group;
        for (int i = 0; i < entries.size(); ++i) {
            if (entries.get((int)i).depth != 0) continue;
            parts.add(entries.get((int)i).setting != null ? SettingsMap.describe(g, i) : entries.get((int)i).link.title + " \u203a");
        }
        return SettingsMap.joinParts(parts);
    }

    private static String joinParts(List<String> parts) {
        return SettingsMap.join(parts, " \u00b7 ");
    }

    private static String join(List<String> parts, String sep) {
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (sb.length() > 0) {
                sb.append(sep);
            }
            sb.append(p);
        }
        return sb.toString();
    }

    private static String joinShort(List<String> ids) {
        if (ids.size() <= 8) {
            return SettingsMap.join(ids, ", ");
        }
        return SettingsMap.join(ids.subList(0, 6), ", ") + " and " + (ids.size() - 6) + " more";
    }

    private static String kindOf(SettingStyle o) {
        return o.kind();
    }

    private static String kindsOf(SettingStyle o) {
        return o.kinds();
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static void changes(Module m, SectionLayout l, StringBuilder sb) {
        LinkedHashMap<String, LinkedHashSet<String>> moves = new LinkedHashMap<String, LinkedHashSet<String>>();
        ArrayList<String> toAdvanced = new ArrayList<String>();
        IdentityHashMap<SettingStyle, Boolean> styleGroups = new IdentityHashMap<SettingStyle, Boolean>();
        for (Setting setting : m.getSettings()) {
            LayoutEntry layoutEntry = l.entries.get(setting);
            if (layoutEntry == null) continue;
            String old = setting.getGroup() == null || setting.getGroup().isEmpty() ? "(no group)" : setting.getGroup();
            SettingStyle o = setting.getOwner();
            if (o != null && old.equals(o.styleName())) {
                old = "Each " + o.kind() + "'s own group";
                styleGroups.put(o, Boolean.TRUE);
            }
            String now = (layoutEntry.page().isSection() || layoutEntry.page().style != null ? "" : layoutEntry.page().title + " \u203a ") + layoutEntry.group.title;
            if (!old.equalsIgnoreCase(layoutEntry.group.title)) {
                LinkedHashSet<String> to = (LinkedHashSet<String>)moves.get(old);
                if (to == null) {
                    to = new LinkedHashSet<String>();
                    moves.put(old, to);
                }
                to.add(now);
            }
            if (layoutEntry.group.slot != Slot.ADVANCED || "Advanced".equalsIgnoreCase(old) || layoutEntry.depth != 0) continue;
            toAdvanced.add(setting.getLabel());
        }
        sb.append("**Merged and moved**\n\n");
        if (moves.isEmpty()) {
            sb.append("- Nothing: the groups stayed as they were.\n");
        }
        for (Map.Entry entry : moves.entrySet()) {
            sb.append("- ").append((String)entry.getKey()).append(" \u2192 ").append(SettingsMap.join(new ArrayList<String>((Collection)entry.getValue()), ", ")).append('\n');
        }
        sb.append('\n');
        if (!toAdvanced.isEmpty()) {
            sb.append("**Moved to Advanced**: ").append(SettingsMap.join(new ArrayList<String>(new LinkedHashSet(toAdvanced)), ", ")).append("\n\n");
        }
        if (!l.renamed.isEmpty()) {
            LinkedHashSet<String> names = new LinkedHashSet<String>();
            for (Map.Entry<Setting, String> entry : l.renamed.entrySet()) {
                names.add("\u201c" + entry.getValue() + "\u201d \u2192 \u201c" + entry.getKey().getLabel() + "\u201d");
            }
            sb.append("**Renamed** (the search still finds the old name): ").append(SettingsMap.join(new ArrayList<String>(names), ", ")).append("\n\n");
        }
    }
}


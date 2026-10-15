/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.layout;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.layout.Dependencies;
import com.furiah.visuals.gui.layout.LayoutEntry;
import com.furiah.visuals.gui.layout.LayoutGroup;
import com.furiah.visuals.gui.layout.LayoutPage;
import com.furiah.visuals.gui.layout.Plan;
import com.furiah.visuals.gui.layout.Plans;
import com.furiah.visuals.gui.layout.SectionLayout;
import com.furiah.visuals.gui.layout.Slot;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class SectionLayouts {
    private static final Map<Module, SectionLayout> LAYOUTS = new IdentityHashMap<Module, SectionLayout>();
    private static final Map<Setting, LayoutEntry> ENTRIES = new IdentityHashMap<Setting, LayoutEntry>();

    private SectionLayouts() {
    }

    public static SectionLayout of(Module m) {
        SectionLayout l = LAYOUTS.get(m);
        if (l == null) {
            long t0 = System.nanoTime();
            l = SectionLayouts.build(m);
            LAYOUTS.put(m, l);
            ENTRIES.putAll(l.entries);
            if (!l.unplanned.isEmpty()) {
                FuriahsVisuals.LOG.warn("Menu layout of {}: {} settings are not in its plan (shown under Advanced)", new Object[]{m.getId(), l.unplanned.size()});
            }
            FuriahsVisuals.LOG.debug("Menu layout of {} made in {} ms", new Object[]{m.getId(), (System.nanoTime() - t0) / 1000000L});
        }
        return l;
    }

    public static SectionLayout fresh(Module m) {
        return SectionLayouts.build(m);
    }

    public static LayoutEntry entryOf(Setting s) {
        return ENTRIES.get(s);
    }

    public static String groupOf(Setting s) {
        LayoutEntry e = ENTRIES.get(s);
        return e == null ? null : e.group.path();
    }

    /*
     * WARNING - void declaration
     */
    static SectionLayout build(Module m) {
        boolean stylePages;
        Plan plan = Plans.of(m.getId());
        if (plan == null) {
            plan = SectionLayouts.declaredPlan(m);
        }
        SectionLayout layout = new SectionLayout(m);
        ArrayList<Setting> all = new ArrayList<Setting>();
        for (Setting s : m.getSettings()) {
            if (s == m.getEnabledSetting()) continue;
            all.add(s);
        }
        IdentityHashMap<Setting, Boolean> eligible = new IdentityHashMap<Setting, Boolean>();
        ArrayList<Plan.Pattern> byId = new ArrayList<Plan.Pattern>();
        SectionLayouts.collectById(plan.main, byId);
        for (Plan.PlanPage sp : plan.subs) {
            SectionLayouts.collectById(sp, byId);
        }
        block2: for (Setting s : all) {
            if (s.showInMenu()) {
                eligible.put(s, Boolean.TRUE);
                continue;
            }
            for (Plan.Pattern p : byId) {
                if (!p.matches(s)) continue;
                eligible.put(s, Boolean.TRUE);
                continue block2;
            }
        }
        final Plan thePlan = plan;
        Map<Setting, Setting> found = Dependencies.find(all, new Predicate<Setting>(){

            @Override
            public boolean test(Setting s) {
                for (Plan.Pattern p : thePlan.notSwitches) {
                    if (!p.matches(s)) continue;
                    return true;
                }
                return false;
            }
        });
        for (String[] o : plan.options) {
            Plan.Pattern option = new Plan.Pattern(o[0]);
            Setting sw = null;
            for (Setting s : all) {
                if (!s.getId().equals(o[1])) continue;
                sw = s;
            }
            for (Setting s : all) {
                if (sw == null || s == sw || !option.matches(s)) continue;
                found.put(s, sw);
            }
        }
        IdentityHashMap<Setting, Setting> parentOf = new IdentityHashMap<Setting, Setting>();
        IdentityHashMap<Setting, List<Setting>> childrenOf = new IdentityHashMap<Setting, List<Setting>>();
        for (Setting s : all) {
            Setting p = found.get(s);
            if (p == null || !eligible.containsKey(s) || !eligible.containsKey(p) || plan.stylePage != null && s.getOwner() != null && p.getOwner() == null) continue;
            parentOf.put(s, p);
            Object list = (ArrayList<Setting>)childrenOf.get(p);
            if (list == null) {
                list = new ArrayList<Setting>();
                childrenOf.put(p, (List<Setting>)list);
            }
            list.add(s);
        }
        LayoutPage section = new LayoutPage("", m.getName(), null, null, null, m.getDescription());
        section.headerless = plan.headerless;
        layout.pages.add(section);
        ArrayList<Rule> rules = new ArrayList<Rule>();
        LinkedHashMap<String, LayoutPage> byKey = new LinkedHashMap<String, LayoutPage>();
        SectionLayouts.addGroups(plan.main, section, null, false, rules);
        for (Plan.PlanPage planPage : plan.subs) {
            MiniSection tab;
            MiniSection miniSection = tab = planPage.tab && m.getTabs() != null ? m.getTabs().byId(planPage.key) : null;
            if (planPage.tab && tab == null) {
                FuriahsVisuals.LOG.warn("Menu layout of {}: no mini section '{}' for its tab", new Object[]{m.getId(), planPage.key});
            }
            LayoutPage parent = planPage.parent != null && byKey.containsKey(planPage.parent.key) ? (LayoutPage)byKey.get(planPage.parent.key) : section;
            LayoutPage page = new LayoutPage(planPage.key, planPage.title, parent, null, null, planPage.description, tab);
            page.headerless = planPage.headerless;
            layout.pages.add(page);
            byKey.put(planPage.key, page);
            LayoutPage on = page.tabPage();
            SectionLayouts.addGroups(planPage, page, on == null ? null : on.tab, on != null, rules);
        }
        boolean bl = stylePages = plan.stylePage != null;
        if (stylePages) {
            for (SettingStyle st : SectionLayouts.styles(all)) {
                Iterator<Setting> page = new LayoutPage("style:" + st.styleName(), st.styleName(), section, st, SectionLayouts.styleSwitch(m, all, st), null);
                layout.pages.add((LayoutPage)((Object)page));
                SectionLayouts.addGroups(plan.stylePage, page, st, true, rules);
            }
        }
        ArrayList<Rule> arrayList = new ArrayList<Rule>(rules);
        Collections.sort(arrayList, new Comparator<Rule>(){

            @Override
            public int compare(Rule a, Rule b) {
                if (a.pattern.catchAll() != b.pattern.catchAll()) {
                    return a.pattern.catchAll() ? 1 : -1;
                }
                return a.pattern.seq - b.pattern.seq;
            }
        });
        IdentityHashMap<Setting, Boolean> placed = new IdentityHashMap<Setting, Boolean>();
        for (Rule r : arrayList) {
            if (r.pattern.kind == Plan.Pattern.Kind.LINK) continue;
            for (Setting setting : all) {
                if (placed.containsKey(setting) || !eligible.containsKey(setting) || parentOf.containsKey(setting) || !setting.showInMenu() && !r.pattern.byId() || (!r.styleScoped ? stylePages && setting.getOwner() != null : setting.getOwner() != r.style)) continue;
                if (!r.pattern.matches(setting)) continue;
                r.matched.add(setting);
                placed.put(setting, Boolean.TRUE);
            }
        }
        for (Setting s : all) {
            if (!eligible.containsKey(s) || parentOf.containsKey(s) || placed.containsKey(s)) continue;
            layout.unplanned.add(s);
            placed.put(s, Boolean.TRUE);
        }
        for (LayoutPage page : layout.pages) {
            for (LayoutGroup layoutGroup : page.groups) {
                for (Rule r : rules) {
                    if (r.group != layoutGroup) continue;
                    if (r.pattern.kind == Plan.Pattern.Kind.LINK) {
                        LayoutPage target = (LayoutPage)byKey.get(r.pattern.a);
                        if (target == null) continue;
                        SectionLayouts.add(layoutGroup, new LayoutEntry(null, target, 0, null));
                        continue;
                    }
                    for (Setting s : r.matched) {
                        SectionLayouts.addTree(layout, layoutGroup, s, 0, null, childrenOf);
                    }
                }
            }
        }
        for (Setting s : layout.unplanned) {
            LayoutPage home = section;
            for (LayoutPage p : layout.pages) {
                if (p.tab == null || p.tab != s.getOwner()) continue;
                home = p;
            }
            SectionLayouts.addTree(layout, SectionLayouts.advancedOf(home), s, 0, null, childrenOf);
        }
        boolean changed = true;
        while (changed) {
            changed = false;
            for (LayoutPage page : layout.pages) {
                for (int i = page.groups.size() - 1; i >= 0; --i) {
                    LayoutGroup g = page.groups.get(i);
                    for (int ei = g.entries.size() - 1; ei >= 0; --ei) {
                        LayoutEntry e = g.entries.get(ei);
                        if (e.link == null || !e.link.groups.isEmpty()) continue;
                        g.entries.remove(ei);
                        changed = true;
                    }
                    if (!g.entries.isEmpty()) continue;
                    page.groups.remove(i);
                    changed = true;
                }
            }
            for (int pi = layout.pages.size() - 1; pi >= 1; --pi) {
                if (!layout.pages.get((int)pi).groups.isEmpty()) continue;
                layout.pages.remove(pi);
                changed = true;
            }
        }
        block24: for (Setting s : all) {
            for (String[] label : plan.labels) {
                if (!new Plan.Pattern(label[0]).matches(s)) continue;
                if (!label[1].equals(s.getName())) {
                    layout.renamed.put(s, s.getName());
                }
                s.setLabel(label[1]);
                continue block24;
            }
        }
        layout.noRow.put(m.getEnabledSetting(), "the section's on/off switch, in the page's header");
        for (Setting s : all) {
            void var19_36;
            if (layout.entries.containsKey(s)) continue;
            Object var19_34 = null;
            for (String[] d : plan.data) {
                if (!new Plan.Pattern(d[0]).matches(s)) continue;
                String string = d[1];
                break;
            }
            layout.noRow.put(s, (String)(var19_36 != null ? var19_36 : "kept by the section's own controls"));
        }
        return layout;
    }

    private static void collectById(Plan.PlanPage page, List<Plan.Pattern> out) {
        for (Plan.PlanGroup g : page.groups) {
            for (Plan.Pattern p : g.patterns) {
                if (!p.byId()) continue;
                out.add(p);
            }
        }
    }

    private static void addGroups(Plan.PlanPage planPage, LayoutPage page, SettingStyle style, boolean styleScoped, List<Rule> rules) {
        for (Plan.PlanGroup pg : planPage.groups) {
            LayoutGroup g = new LayoutGroup(pg.slot, pg.title);
            g.page = page;
            page.groups.add(g);
            for (Plan.Pattern p : pg.patterns) {
                rules.add(new Rule(p, g, style, styleScoped));
            }
        }
    }

    private static LayoutGroup advancedOf(LayoutPage page) {
        for (LayoutGroup g : page.groups) {
            if (g.slot != Slot.ADVANCED) continue;
            return g;
        }
        LayoutGroup g = new LayoutGroup(Slot.ADVANCED, Slot.ADVANCED.title);
        g.page = page;
        page.groups.add(g);
        return g;
    }

    private static void add(LayoutGroup g, LayoutEntry e) {
        e.group = g;
        g.entries.add(e);
    }

    private static void addTree(SectionLayout layout, LayoutGroup g, Setting s, int depth, Setting parent, Map<Setting, List<Setting>> childrenOf) {
        if (layout.entries.containsKey(s)) {
            return;
        }
        LayoutEntry e = new LayoutEntry(s, null, depth, parent);
        SectionLayouts.add(g, e);
        layout.entries.put(s, e);
        List<Setting> children = childrenOf.get(s);
        if (children != null) {
            for (Setting c : children) {
                SectionLayouts.addTree(layout, g, c, Math.min(depth + 1, 2), s, childrenOf);
            }
        }
    }

    private static List<SettingStyle> styles(List<Setting> all) {
        ArrayList<SettingStyle> out = new ArrayList<SettingStyle>();
        for (Setting s : all) {
            SettingStyle o = s.getOwner();
            if (o == null || out.contains(o)) continue;
            out.add(o);
        }
        return out;
    }

    private static BooleanSetting styleSwitch(Module m, List<Setting> all, SettingStyle st) {
        for (Setting s : all) {
            if (s.getOwner() != st) continue;
            int dot = s.getId().indexOf(46);
            if (dot > 0) {
                String id = s.getId().substring(0, dot) + ".on";
                for (Setting o : all) {
                    if (!o.getId().equals(id) || !(o instanceof BooleanSetting)) continue;
                    return (BooleanSetting)o;
                }
            }
            return null;
        }
        return null;
    }

    private static Plan declaredPlan(Module m) {
        Plan p = new Plan();
        Plan.PlanGroup none = p.main.main();
        ArrayList<String> groups = new ArrayList<String>();
        for (Setting s : m.getSettings()) {
            if (s.getGroup() == null || groups.contains(s.getGroup())) continue;
            groups.add(s.getGroup());
        }
        for (String g : groups) {
            p.main.feature(g).add("@" + g);
        }
        none.add("**");
        return p;
    }

    private static final class Rule {
        final Plan.Pattern pattern;
        final LayoutGroup group;
        final SettingStyle style;
        final boolean styleScoped;
        final List<Setting> matched = new ArrayList<Setting>();

        Rule(Plan.Pattern pattern, LayoutGroup group, SettingStyle style, boolean styleScoped) {
            this.pattern = pattern;
            this.group = group;
            this.style = style;
            this.styleScoped = styleScoped;
        }
    }
}


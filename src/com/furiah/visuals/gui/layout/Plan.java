/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.layout;

import com.furiah.visuals.gui.layout.Slot;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Setting;
import java.util.ArrayList;
import java.util.List;

final class Plan {
    final PlanPage main = new PlanPage(this, "", null, null);
    final List<PlanPage> subs = new ArrayList<PlanPage>();
    PlanPage stylePage;
    final List<String[]> labels = new ArrayList<String[]>();
    final List<String[]> data = new ArrayList<String[]>();
    final List<Pattern> notSwitches = new ArrayList<Pattern>();
    final List<String[]> options = new ArrayList<String[]>();
    boolean headerless;
    int sequence;

    Plan() {
    }

    Plan headerless() {
        this.headerless = true;
        return this;
    }

    Plan notSwitch(String pattern) {
        this.notSwitches.add(new Pattern(pattern));
        return this;
    }

    Plan option(String optionPattern, String switchId) {
        this.options.add(new String[]{optionPattern, switchId});
        return this;
    }

    PlanPage sub(String key, String title, String description) {
        PlanPage p = new PlanPage(this, key, title, description);
        this.subs.add(p);
        return p;
    }

    PlanPage sub(String key, String title, String description, PlanPage tab) {
        PlanPage p = this.sub(key, title, description);
        p.parent = tab;
        return p;
    }

    PlanPage tab(String key, String title, String description) {
        PlanPage p = this.sub(key, title, description);
        p.tab = true;
        return p;
    }

    PlanPage stylePages() {
        this.stylePage = new PlanPage(this, "style", null, null);
        return this.stylePage;
    }

    Plan label(String pattern, String label) {
        this.labels.add(new String[]{pattern, label});
        return this;
    }

    Plan data(String pattern, String reason) {
        this.data.add(new String[]{pattern, reason});
        return this;
    }

    static String knob(Setting s) {
        String id = s.getId();
        int dot = id.indexOf(46);
        return dot < 0 ? id : id.substring(dot + 1);
    }

    static final class Pattern {
        final String spec;
        final int seq;
        final PlanGroup target;
        final Kind kind;
        final String a;
        final String group;

        Pattern(String spec, int seq, PlanGroup target) {
            this.spec = spec;
            this.seq = seq;
            this.target = target;
            String b = null;
            if (spec.startsWith(">")) {
                this.kind = Kind.LINK;
                this.a = spec.substring(1);
            } else if (spec.equals("*")) {
                this.kind = Kind.REST_OF_STYLES;
                this.a = null;
            } else if (spec.equals("**")) {
                this.kind = Kind.REST;
                this.a = null;
            } else if (spec.equals("*:color")) {
                this.kind = Kind.STYLE_COLORS;
                this.a = null;
            } else if (spec.startsWith("@")) {
                this.kind = Kind.DECLARED_GROUP;
                this.a = spec.substring(1);
            } else if (spec.startsWith("*.")) {
                this.kind = Kind.KNOB;
                int at = spec.indexOf(64);
                this.a = at < 0 ? spec.substring(2) : spec.substring(2, at);
                b = at < 0 ? null : spec.substring(at + 1);
            } else if (spec.endsWith(".*")) {
                this.kind = Kind.PREFIX;
                this.a = spec.substring(0, spec.length() - 1);
            } else {
                this.kind = Kind.ID;
                this.a = spec;
            }
            this.group = b;
        }

        Pattern(String spec) {
            this(spec, 0, null);
        }

        boolean catchAll() {
            return this.kind == Kind.REST_OF_STYLES || this.kind == Kind.REST;
        }

        boolean byId() {
            return this.kind == Kind.ID || this.kind == Kind.PREFIX;
        }

        boolean matches(Setting s) {
            switch (this.kind) {
                case REST_OF_STYLES: {
                    return s.getOwner() != null;
                }
                case REST: {
                    return true;
                }
                case STYLE_COLORS: {
                    return s.getOwner() != null && s instanceof ColorSetting;
                }
                case DECLARED_GROUP: {
                    return this.a.equals(s.getGroup());
                }
                case KNOB: {
                    return s.getOwner() != null && this.a.equals(Plan.knob(s)) && (this.group == null || this.group.equals(s.getGroup()));
                }
                case PREFIX: {
                    return s.getId().startsWith(this.a);
                }
                case ID: {
                    return s.getId().equals(this.a);
                }
            }
            return false;
        }

        public String toString() {
            return this.spec;
        }

        static enum Kind {
            LINK,
            REST_OF_STYLES,
            REST,
            STYLE_COLORS,
            DECLARED_GROUP,
            KNOB,
            PREFIX,
            ID;

        }
    }

    static final class PlanGroup {
        final PlanPage page;
        final Slot slot;
        final String title;
        final List<Pattern> patterns = new ArrayList<Pattern>();

        PlanGroup(PlanPage page, Slot slot, String title) {
            this.page = page;
            this.slot = slot;
            this.title = title;
        }

        PlanGroup add(String ... specs) {
            for (String spec : specs) {
                this.patterns.add(new Pattern(spec, this.page.plan.sequence++, this));
            }
            return this;
        }
    }

    static final class PlanPage {
        final Plan plan;
        final String key;
        final String title;
        final String description;
        final List<PlanGroup> groups = new ArrayList<PlanGroup>();
        boolean tab;
        PlanPage parent;
        boolean headerless;

        PlanPage(Plan plan, String key, String title, String description) {
            this.plan = plan;
            this.key = key;
            this.title = title;
            this.description = description;
        }

        PlanPage headerless() {
            this.headerless = true;
            return this;
        }

        PlanGroup main() {
            return this.group(Slot.MAIN, null);
        }

        PlanGroup colors() {
            return this.group(Slot.COLORS, null);
        }

        PlanGroup size() {
            return this.group(Slot.SIZE, null);
        }

        PlanGroup motion() {
            return this.group(Slot.MOTION, null);
        }

        PlanGroup when() {
            return this.group(Slot.WHEN, null);
        }

        PlanGroup options() {
            return this.group(Slot.OPTIONS, null);
        }

        PlanGroup feature(String title) {
            return this.group(Slot.FEATURE, title);
        }

        PlanGroup extras() {
            return this.group(Slot.EXTRAS, null);
        }

        PlanGroup advanced() {
            return this.group(Slot.ADVANCED, null);
        }

        private PlanGroup group(Slot slot, String title) {
            String t = title != null ? title : slot.title;
            for (PlanGroup g : this.groups) {
                if (g.slot != slot || !g.title.equals(t)) continue;
                return g;
            }
            PlanGroup g = new PlanGroup(this, slot, t);
            this.groups.add(g);
            return g;
        }
    }
}


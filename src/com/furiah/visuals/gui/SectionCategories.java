/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.module.Module;
import java.util.ArrayList;
import java.util.List;

public final class SectionCategories {
    public static final String[] NAMES = new String[]{"Combat", "Items", "World", "HUD", "Other"};

    private SectionCategories() {
    }

    public static String of(Module m) {
        String id = m.getId();
        if ("target_aura".equals(id) || "hit_effect".equals(id) || "kill_effects".equals(id) || "landing_impact".equals(id) || "trails".equals(id) || "particles".equals(id)) {
            return "Combat";
        }
        if ("weapons".equals(id) || "glow".equals(id)) {
            return "Items";
        }
        if ("ambience".equals(id) || "dynamic_skies".equals(id) || "motion_blur".equals(id)) {
            return "World";
        }
        if ("watermark".equals(id) || "ui".equals(id)) {
            return "HUD";
        }
        return "Other";
    }

    public static List<Module> in(String category, List<Module> modules) {
        ArrayList<Module> out = new ArrayList<Module>();
        for (Module m : modules) {
            if (!SectionCategories.of(m).equals(category)) continue;
            out.add(m);
        }
        return out;
    }

    public static List<Module> ordered(List<Module> modules) {
        ArrayList<Module> out = new ArrayList<Module>();
        for (String c : NAMES) {
            out.addAll(SectionCategories.in(c, modules));
        }
        return out;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.layout;

import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingProbe;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

final class Dependencies {
    private static final int MAX_OPTIONS = 16;
    private static final int PAIR_REACH = 16;

    private Dependencies() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - void declaration
     */
    static Map<Setting, Setting> find(List<Setting> settings, Predicate<Setting> notSwitch) {
        IdentityHashMap<Setting, Integer> index = new IdentityHashMap<Setting, Integer>();
        ArrayList<Object> conditional = new ArrayList<Object>();
        ArrayList<Setting> switches = new ArrayList<Setting>();
        for (int i = 0; i < settings.size(); ++i) {
            Object[] objectArray;
            Setting s = settings.get(i);
            index.put(s, i);
            if (s.hasCondition()) {
                conditional.add(s);
            }
            Object[] objectArray2 = objectArray = notSwitch.test(s) ? null : SettingProbe.trials(s);
            if (objectArray == null || objectArray.length <= 0) continue;
            switches.add(s);
        }
        IdentityHashMap<Object, Object> switchesOf = new IdentityHashMap<Object, Object>();
        for (Setting setting : switches) {
            void var13_29;
            void var11_23;
            Object[] objectArray = SettingProbe.trials(setting);
            ArrayList<Setting> watch = new ArrayList<Setting>();
            for (Setting setting2 : conditional) {
                if (setting2 == setting || setting.getOwner() != null && setting.getOwner() != setting2.getOwner()) continue;
                watch.add(setting2);
            }
            if (watch.isEmpty()) continue;
            boolean[] base = new boolean[watch.size()];
            boolean bl = false;
            while (var11_23 < base.length) {
                base[var11_23] = Dependencies.visible((Setting)watch.get((int)var11_23));
                ++var11_23;
            }
            boolean[] blArray = new boolean[watch.size()];
            Object was = SettingProbe.current(setting);
            try {
                for (Object t : objectArray) {
                    SettingProbe.set(setting, t);
                    for (int i = 0; i < base.length; ++i) {
                        if (blArray[i] || Dependencies.visible((Setting)watch.get(i)) == base[i]) continue;
                        blArray[i] = true;
                    }
                }
            }
            finally {
                SettingProbe.set(setting, was);
            }
            boolean bl2 = false;
            while (var13_29 < blArray.length) {
                if (blArray[var13_29]) {
                    ArrayList<Setting> list = (ArrayList<Setting>)switchesOf.get(watch.get((int)var13_29));
                    if (list == null) {
                        list = new ArrayList<Setting>();
                        switchesOf.put(watch.get((int)var13_29), list);
                    }
                    list.add(setting);
                }
                ++var13_29;
            }
        }
        IdentityHashMap<Setting, Boolean> byPair = new IdentityHashMap<Setting, Boolean>();
        for (Setting setting : conditional) {
            Setting[] pair;
            if (switchesOf.containsKey(setting) || (pair = Dependencies.pair(setting, switches, index)) == null) continue;
            ArrayList list = new ArrayList();
            list.add(pair[0]);
            list.add(pair[1]);
            switchesOf.put(setting, list);
            byPair.put(setting, Boolean.TRUE);
        }
        IdentityHashMap<Setting, Setting> identityHashMap = new IdentityHashMap<Setting, Setting>();
        IdentityHashMap identityHashMap2 = new IdentityHashMap();
        for (int round = 0; round < 64; ++round) {
            boolean bl;
            identityHashMap.clear();
            for (Map.Entry entry : switchesOf.entrySet()) {
                Setting c = (Setting)entry.getKey();
                int n = (Integer)index.get(c);
                boolean outer = byPair.containsKey(c);
                Setting best = null;
                int bestScore = Integer.MAX_VALUE;
                for (Setting p : (List)entry.getValue()) {
                    boolean sameStyle;
                    if (identityHashMap2.containsKey(p)) continue;
                    int pi = (Integer)index.get(p);
                    boolean bl3 = sameStyle = p.getOwner() == c.getOwner();
                    if (sameStyle && pi > n) continue;
                    int distance = outer ? pi : n - pi;
                    int score = (p.showInMenu() ? 0 : 1000000) + (sameStyle ? distance : 500000 + Math.abs(n - pi));
                    if (score >= bestScore) continue;
                    bestScore = score;
                    best = p;
                }
                if (best == null) continue;
                identityHashMap.put(c, best);
            }
            IdentityHashMap<Setting, Integer> count = new IdentityHashMap<Setting, Integer>();
            boolean bl4 = false;
            Iterator<Object> iterator = identityHashMap.values().iterator();
            while (iterator.hasNext()) {
                Setting setting;
                Integer n = (Integer)count.get(setting = (Setting)iterator.next());
                count.put(setting, n == null ? 1 : n + 1);
            }
            for (Map.Entry entry : count.entrySet()) {
                if ((Integer)entry.getValue() <= 16) continue;
                identityHashMap2.put(entry.getKey(), Boolean.TRUE);
                bl = true;
            }
            if (!bl) break;
        }
        return identityHashMap;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static Setting[] pair(Setting c, List<Setting> switches, Map<Setting, Integer> index) {
        final int ci = index.get(c);
        List near = new ArrayList<Setting>();
        for (Setting p : switches) {
            if (p == c || p.getOwner() != null && p.getOwner() != c.getOwner() || p.getOwner() == c.getOwner() && index.get(p) > ci) continue;
            near.add(p);
        }
        final Map<Setting, Integer> idx = index;
        Collections.sort(near, new Comparator<Setting>(){

            @Override
            public int compare(Setting a, Setting b) {
                return Math.abs((Integer)idx.get(a) - ci) - Math.abs((Integer)idx.get(b) - ci);
            }
        });
        if (near.size() > 16) {
            near = near.subList(0, 16);
        }
        boolean base = Dependencies.visible(c);
        for (int i = 0; i < near.size(); ++i) {
            Setting a = (Setting)near.get(i);
            Object[] ta = SettingProbe.trials(a);
            Object wasA = SettingProbe.current(a);
            for (int j = i + 1; j < near.size(); ++j) {
                Setting b = (Setting)near.get(j);
                Object[] tb = SettingProbe.trials(b);
                Object wasB = SettingProbe.current(b);
                try {
                    for (Object va : ta) {
                        SettingProbe.set(a, va);
                        for (Object vb : tb) {
                            SettingProbe.set(b, vb);
                            if (Dependencies.visible(c) == base) continue;
                            Setting[] settingArray = new Setting[]{a, b};
                            return settingArray;
                        }
                        SettingProbe.set(b, wasB);
                    }
                    continue;
                }
                finally {
                    SettingProbe.set(b, wasB);
                    SettingProbe.set(a, wasA);
                }
            }
        }
        return null;
    }

    private static boolean visible(Setting s) {
        try {
            return s.isVisibleIgnoringStyle();
        }
        catch (RuntimeException e) {
            return false;
        }
    }
}


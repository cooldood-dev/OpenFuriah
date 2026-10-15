/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.search;

import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.layout.LayoutEntry;
import com.furiah.visuals.gui.layout.SectionLayouts;
import com.furiah.visuals.gui.search.SearchEntry;
import com.furiah.visuals.gui.search.SearchIndex;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.EnumSetSetting;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ItemListSetting;
import com.furiah.visuals.setting.ItemRulesSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SearchIndexes {
    private static final Map<Module, Built> MODULES = new HashMap<Module, Built>();

    private SearchIndexes() {
    }

    public static boolean isBuilt(Module m) {
        Built b = MODULES.get(m);
        return b != null && b.index != null;
    }

    public static SearchIndex of(Module m) {
        Built b = MODULES.get(m);
        if (b == null) {
            b = new Built();
            for (Setting s : m.getSettings()) {
                Widget w;
                if (s == m.getEnabledSetting() || !s.showInMenu() || !(s instanceof HasWidget) && !(s instanceof ItemListSetting) && !(s instanceof ItemRulesSetting) || !((w = FuriahScreen.createWidget(m, s)) instanceof SearchList)) continue;
                b.lists.put(s, (SearchList)((Object)w));
            }
            MODULES.put(m, b);
        }
        int version = 17;
        for (SearchList list : b.lists.values()) {
            version = version * 31 + list.searchVersion();
        }
        if (b.index == null || b.index.version != version) {
            b.index = SearchIndexes.build(m, b.lists);
            b.index.version = version;
        }
        return b.index;
    }

    private static SearchIndex build(Module m, Map<Setting, SearchList> lists) {
        final SearchIndex index = new SearchIndex(m.getId(), m.getName());
        for (LayoutEntry entry : SectionLayouts.of(m).allEntries()) {
            SearchList list;
            final Setting s = entry.setting;
            if (s == null || !s.isSearched()) continue;
            final SettingStyle owner = s.getOwner();
            String shown = entry.group().path();
            String group = owner != null ? owner.searchGroup(shown) : shown;
            boolean cards = s instanceof ModeSetting && ((ModeSetting)s).getStyle() == ModeSetting.Style.CARDS;
            index.add(SearchEntry.Kind.SETTING, s, null, s.getLabel(), group, s.getDescription(), owner, cards ? null : SearchIndexes.choices(s), SearchIndexes.keywords(s));
            if (cards) {
                for (Enum v : ((ModeSetting)s).getValues()) {
                    index.add(SearchEntry.Kind.CARD, s, v, ModeSetting.displayName(v), SearchIndexes.join(group, s.getLabel()), ModeSetting.description(v), owner, null, SearchIndexes.cardWords(v));
                }
            }
            if ((list = lists.get(s)) == null) continue;
            final String listPath = SearchIndexes.join(group, s.getLabel());
            final HashMap names = new HashMap();
            list.searchItems(new SearchList.Items(){

                @Override
                public void item(Object key, String name, String description, String ... keywords) {
                    names.put(key, name);
                    index.add(SearchEntry.Kind.ITEM, s, key, name, listPath, description, owner, null, keywords);
                }

                @Override
                public void option(Object itemKey, Setting option) {
                    String item = (String)names.get(itemKey);
                    index.add(SearchEntry.Kind.OPTION, s, option, option.getLabel(), item == null ? listPath : listPath + " \u203a " + item, option.getDescription(), owner, SearchIndexes.choices(option), SearchIndexes.keywords(option));
                }
            });
        }
        return index;
    }

    private static String[] cardWords(Enum<?> v) {
        if (!(v instanceof Displayable)) {
            return null;
        }
        Displayable d = (Displayable)((Object)v);
        String tag = d.tag();
        String[] words = d.keywords();
        if (words == null || words.length == 0) {
            String[] stringArray;
            if (tag == null) {
                stringArray = null;
            } else {
                String[] stringArray2 = new String[1];
                stringArray = stringArray2;
                stringArray2[0] = tag;
            }
            return stringArray;
        }
        if (tag == null) {
            return (String[])words.clone();
        }
        String[] out = Arrays.copyOf(words, words.length + 1);
        out[words.length] = tag;
        return out;
    }

    private static String[] keywords(Setting s) {
        String[] k = s.getKeywords();
        if (s.getLabel().equals(s.getName()) || s.getName() == null || s.getName().isEmpty()) {
            return k;
        }
        String[] out = Arrays.copyOf(k, k.length + 1);
        out[k.length] = s.getName();
        return out;
    }

    private static String join(String group, String name) {
        return group == null || group.isEmpty() || group.equalsIgnoreCase(name) ? name : group + " \u203a " + name;
    }

    static String[] choices(Setting s) {
        if (s instanceof ModeSetting || s instanceof EnumSetSetting) {
            Enum[] values = s instanceof ModeSetting ? ((ModeSetting)s).getValues() : ((EnumSetSetting)s).values();
            String[] names = new String[values.length];
            for (int i = 0; i < values.length; ++i) {
                names[i] = ModeSetting.displayName(values[i]);
            }
            return names;
        }
        if (s instanceof ColorSetting) {
            ColorSetting.Mode[] modes = ColorSetting.Mode.values();
            String[] names = new String[modes.length];
            for (int i = 0; i < modes.length; ++i) {
                names[i] = modes[i].displayName();
            }
            return names;
        }
        return null;
    }

    private static final class Built {
        SearchIndex index;
        final Map<Setting, SearchList> lists = new LinkedHashMap<Setting, SearchList>();

        private Built() {
        }
    }
}


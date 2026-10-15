/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.search;

import com.furiah.visuals.gui.search.SearchText;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;

public final class SearchEntry {
    public final Kind kind;
    public final Setting row;
    public final Object key;
    public final String label;
    public final String group;
    public final String description;
    public final SettingStyle owner;
    public final int order;
    final String[] choices;
    final String[] keywords;
    final SearchText.Folded fLabel;
    final SearchText.Folded fGroup;
    final SearchText.Folded fDesc;
    final SearchText.Folded[] fChoices;
    final SearchText.Folded[] fKeywords;

    SearchEntry(Kind kind, Setting row, Object key, String label, String group, String description, SettingStyle owner, int order, String[] choices, String[] keywords) {
        int i;
        this.kind = kind;
        this.row = row;
        this.key = key;
        this.label = label == null ? "" : label;
        this.group = group;
        this.description = description == null ? "" : description;
        this.owner = owner;
        this.order = order;
        this.choices = choices == null ? new String[]{} : choices;
        this.keywords = keywords == null ? new String[]{} : keywords;
        this.fLabel = SearchText.fold(this.label);
        this.fGroup = SearchText.fold(group);
        this.fDesc = SearchText.fold(this.description);
        this.fChoices = new SearchText.Folded[this.choices.length];
        for (i = 0; i < this.fChoices.length; ++i) {
            this.fChoices[i] = SearchText.fold(this.choices[i]);
        }
        this.fKeywords = new SearchText.Folded[this.keywords.length];
        for (i = 0; i < this.fKeywords.length; ++i) {
            this.fKeywords[i] = SearchText.fold(this.keywords[i]);
        }
    }

    public String path() {
        return this.group == null || this.group.isEmpty() ? this.label : this.group + " \u203a " + this.label;
    }

    public String toString() {
        return (Object)((Object)this.kind) + " " + this.path();
    }

    public static enum Kind {
        SETTING,
        CARD,
        ITEM,
        OPTION,
        BLOCK;

    }
}


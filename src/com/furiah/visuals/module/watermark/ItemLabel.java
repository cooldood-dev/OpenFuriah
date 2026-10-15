/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.TextSetting;
import java.util.function.BooleanSupplier;

final class ItemLabel {
    static final int MAX_LENGTH = 16;
    final BooleanSetting show;
    final TextSetting text;
    final ModeSetting<Place> place;
    private String shownText = "";
    private String measuredText;
    private Place measuredPlace;
    private int measuredPx;
    private float width;

    ItemLabel(IslandItem item, String showId, String prefix, String defaultText, boolean on, Place defaultPlace) {
        this.show = item.option(new BooleanSetting(showId, "Show Label", "Writes \"" + defaultText + "\" (or your own text) next to the value.", on));
        BooleanSupplier shown = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ItemLabel.this.show.get();
            }
        };
        this.text = (TextSetting)item.option(new TextSetting(prefix + ".labelText", "Label", "What the label says (at most 16 characters).", defaultText, 16).visibleWhen(shown));
        this.place = (ModeSetting)item.option(new ModeSetting<Place>(prefix + ".labelPlace", "Label Side", "Before or after the value.", Place.class, defaultPlace).visibleWhen(shown));
    }

    boolean visible() {
        return this.show.get() && !this.text.get().trim().isEmpty();
    }

    boolean before() {
        return this.visible() && this.place.get() == Place.BEFORE;
    }

    boolean after() {
        return this.visible() && this.place.get() == Place.AFTER;
    }

    float width(IslandDraw d, IslandStyle s) {
        if (!this.visible()) {
            return 0.0f;
        }
        String t = this.text.get();
        Place p = this.place.get();
        int px = d.pixels(s.small);
        if (px != this.measuredPx || !t.equals(this.measuredText) || p != this.measuredPlace) {
            this.measuredPx = px;
            this.measuredText = t;
            this.measuredPlace = p;
            this.shownText = p == Place.BEFORE ? t.trim() + " " : " " + t.trim();
            this.width = d.width(false, s.small, this.shownText);
        }
        return this.width;
    }

    float draw(IslandDraw d, IslandStyle s, float x, float cy) {
        float w = this.width(d, s);
        if (w <= 0.0f) {
            return x;
        }
        float y = this.measuredPlace == Place.BEFORE ? d.middleTop(false, s.small, cy) : d.sameBaseline(false, s.font, d.middleTop(false, s.font, cy), s.small);
        d.text(false, s.small, this.shownText, x, y, s.dim);
        return x + w;
    }

    static enum Place implements Displayable
    {
        BEFORE("Before", "Before the value: \"fps 144\""),
        AFTER("After", "After the value: \"144 fps\"");

        private final String displayName;
        private final String description;

        private Place(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}


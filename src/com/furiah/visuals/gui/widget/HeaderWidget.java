/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.List;
import java.util.Locale;

public final class HeaderWidget
extends Widget {
    private final String title;
    private final List<Setting> members;
    private final String key;
    private final boolean collapsible;
    private final boolean collapsedByDefault;
    private boolean countInTitle;
    private boolean styleInTitle;
    private float turn = -1.0f;

    public HeaderWidget(String title, List<Setting> members) {
        this(title, members, title, false, false);
    }

    public HeaderWidget(String title, List<Setting> members, String key, boolean collapsible, boolean collapsedByDefault) {
        this.title = title.toUpperCase(Locale.ROOT);
        this.members = members;
        this.key = key;
        this.collapsible = collapsible;
        this.collapsedByDefault = collapsedByDefault;
    }

    public HeaderWidget countInTitle() {
        this.countInTitle = true;
        return this;
    }

    public HeaderWidget styleInTitle() {
        this.styleInTitle = true;
        return this;
    }

    public String titleForTest() {
        return this.title;
    }

    private String suffix() {
        if (this.countInTitle) {
            return " (" + this.count() + ")";
        }
        if (this.styleInTitle) {
            for (Setting s : this.members) {
                if (s.getOwner() == null || !s.isVisible()) continue;
                return "  \u00b7  " + s.getOwner().styleName().toUpperCase(Locale.ROOT);
            }
        }
        return "";
    }

    public boolean isCollapsed() {
        if (!this.collapsible) {
            return false;
        }
        Boolean c = MenuMemory.folded(this.key);
        return c == null ? this.collapsedByDefault : c;
    }

    public void setCollapsed(boolean collapsed) {
        if (this.collapsible) {
            MenuMemory.folded(this.key, collapsed);
        }
    }

    @Override
    public float height() {
        return Density.header();
    }

    @Override
    public boolean isVisible() {
        for (Setting s : this.members) {
            if (!s.isVisible()) continue;
            return true;
        }
        return false;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float hh = this.height();
        float ty = this.y + hh / 2.0f - 2.0f;
        float ts = Density.headerText();
        boolean folded = this.isCollapsed();
        if (this.collapsible) {
            this.animateHover(this.contains(mx, my), dt);
            float f = this.turn < 0.0f ? (folded ? 0.0f : 1.0f) : (this.turn = Easing.approach(this.turn, folded ? 0.0f : 1.0f, 16.0f, dt));
            if (this.hover > 0.01f) {
                Ui.roundRect(this.x - 6.0f, this.y + 2.0f, this.w + 12.0f, hh - 4.0f, 6.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, this.hover));
            }
        }
        if (this.collapsible) {
            Ui.registerControl(this.x - 6.0f, this.y + 2.0f, this.w + 12.0f, hh - 4.0f, "group " + this.title);
        }
        float dot = ts / 8.2f;
        Ui.glow(this.x + 3.0f, ty + 0.5f, 14.0f * dot, ColorUtil.withAlpha(accent, 0.35f));
        Ui.circle(this.x + 3.0f, ty + 0.5f, 2.2f * dot, accent | 0xFF000000);
        int textColor = this.collapsible ? ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hover) : Theme.TEXT_DIM;
        Ui.textMiddle(this.title, this.x + 11.0f, ty, ts, textColor, true);
        float tw = Ui.widthBold(this.title, ts);
        String suffix = this.suffix();
        if (!suffix.isEmpty()) {
            Ui.textMiddle(suffix, this.x + 11.0f + tw, ty, ts, Theme.TEXT_MUTED, true);
            tw += Ui.widthBold(suffix, ts);
        }
        float lineEnd = this.x + this.w;
        if (this.collapsible) {
            HeaderWidget.chevron(this.x + this.w - 5.0f, ty + 0.5f, 3.2f, this.turn, ColorUtil.lerp(Theme.TEXT_MUTED, accent, 0.4f + 0.6f * this.hover));
            lineEnd -= 16.0f;
            if (folded && !this.countInTitle) {
                String n = this.count() + (this.count() == 1 ? " setting" : " settings");
                float nw = Ui.width(n, 7.6f);
                Ui.textMiddle(n, lineEnd - nw, ty, 7.6f, Theme.TEXT_MUTED, false);
                lineEnd -= nw + 8.0f;
            }
        }
        Ui.rect(this.x + 17.0f + tw, ty, Math.max(0.0f, lineEnd - (this.x + 17.0f + tw)), 0.6f, Theme.DIVIDER);
    }

    private int count() {
        int n = 0;
        for (Setting s : this.members) {
            if (!s.isVisible()) continue;
            ++n;
        }
        return n;
    }

    private static void chevron(float cx, float cy, float size, float t, int color) {
        double angle = (double)t * Math.PI / 2.0;
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        for (int i = 0; i <= 6; ++i) {
            float k = (float)i / 6.0f;
            double along = (double)size * 0.55 - (double)(k * size) * 1.1 * 0.7071;
            double side = (double)(k * size) * 1.1 * 0.7071;
            for (int s = -1; s <= 1; s += 2) {
                float px = (float)((double)cx + dx * along - dy * side * (double)s);
                float py = (float)((double)cy + dy * along + dx * side * (double)s);
                Ui.circle(px, py, 0.75f, color);
            }
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (this.collapsible && button == 0 && this.contains(mx, my)) {
            this.setCollapsed(!this.isCollapsed());
            ModSounds.gui(this.isCollapsed() ? Sfx.CLICK : Sfx.DROPDOWN);
            return true;
        }
        return false;
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.collapsible && this.contains(mx, my) ? (this.isCollapsed() ? "Click to show these settings" : "Click to fold these settings away") : null;
    }
}


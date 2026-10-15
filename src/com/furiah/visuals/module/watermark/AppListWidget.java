/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.AppListSetting;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.audio.AudioBridge;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.StringListSetting;
import com.furiah.visuals.setting.TextSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiScreen;

final class AppListWidget
extends Widget
implements SearchList {
    private static final float CHIP_H = 18.0f;
    private static final float CHIP_TEXT = 8.6f;
    private static final float FIELD_H = 20.0f;
    private final WaterMarkModule wm;
    private final AppListSetting setting;
    private float lastHeight = 96.0f;
    private final List<float[]> chips = new ArrayList<float[]>();
    private final List<String> suggestions = new ArrayList<String>();
    private final List<float[]> suggestionRects = new ArrayList<float[]>();
    private float fieldX;
    private float fieldY;
    private float fieldW;
    private final Pill add = new Pill();
    private int hoverChip = -1;
    private int hoverSuggestion = -1;
    private final float[] chipHover = new float[64];
    private String field = "";
    private boolean focused;
    private float caret;
    private String error;
    private long errorUntil;

    AppListWidget(WaterMarkModule wm, AppListSetting setting) {
        this.wm = wm;
        this.setting = setting;
    }

    @Override
    public float height() {
        return this.lastHeight;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.caret += dt;
        float cy = this.y + 4.0f;
        Ui.text(this.setting.getName(), this.x, cy, 10.0f, Theme.TEXT);
        String note = this.setting.isIgnoredList() ? "Minecraft is always ignored" : "Used with \"Only These Apps\"";
        Ui.text(note, this.x + this.w - Ui.width(note, 7.8f), cy + 1.5f, 7.8f, Theme.TEXT_MUTED);
        cy += 18.0f;
        List<String> list = this.setting.get();
        this.hoverChip = -1;
        float cx = this.x;
        for (int i = 0; i < list.size(); ++i) {
            String label = AppListSetting.label(list.get(i));
            float cw = Ui.width(label, 8.6f) + 28.0f;
            if (cx + cw > this.x + this.w && cx > this.x) {
                cx = this.x;
                cy += 23.0f;
            }
            float[] r = AppListWidget.rect(this.chips, i);
            r[0] = cx;
            r[1] = cy;
            r[2] = cw;
            boolean over = AppListWidget.inside(mx, my, cx, cy, cw, 18.0f);
            if (over) {
                this.hoverChip = i;
            }
            float hv = i < this.chipHover.length ? Easing.approach(this.chipHover[i], over ? 1.0f : 0.0f, 16.0f, dt) : 0.0f;
            Ui.surface(cx, cy, cw, 18.0f, 9.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, hv));
            Ui.textMiddle(label, cx + 9.0f, cy + 9.0f, 8.6f, Theme.TEXT, false);
            float xx = cx + cw - 11.0f;
            float xy = cy + 9.0f;
            int xc = ColorUtil.lerp(Theme.TEXT_MUTED, Theme.DANGER, hv);
            for (int k = -3; k <= 3; ++k) {
                Ui.rect(xx + (float)k * 0.8f - 0.5f, xy + (float)k * 0.8f - 0.5f, 1.1f, 1.1f, xc);
                Ui.rect(xx + (float)k * 0.8f - 0.5f, xy - (float)k * 0.8f - 0.5f, 1.1f, 1.1f, xc);
            }
            cx += cw + 5.0f;
        }
        if (list.isEmpty()) {
            Ui.textMiddle("None", this.x, cy + 9.0f, 8.6f, Theme.TEXT_MUTED, false);
        }
        cy += 27.0f;
        this.suggestions.clear();
        List<AudioBridge.App> apps = this.wm.audio().apps();
        for (AudioBridge.App app : apps) {
            String exe = AppListSetting.normalize(app.exe);
            if (exe.isEmpty() || AppListWidget.has(list, exe) || this.suggestions.contains(exe)) continue;
            this.suggestions.add(exe);
        }
        if (this.setting.isIgnoredList() && !list.contains("@system")) {
            this.suggestions.add("@system");
        }
        this.hoverSuggestion = -1;
        String lead = "Add:";
        Ui.textMiddle(lead, this.x, cy + 9.0f, 8.2f, Theme.TEXT_DIM, false);
        cx = this.x + Ui.width(lead, 8.2f) + 8.0f;
        if (this.suggestions.isEmpty()) {
            String hint = this.wm.audio().isRunning() ? "no other app is making sound right now" : "apps making sound show up here while the Audio module runs";
            Ui.textMiddle(Ui.ellipsize(hint, 8.2f, this.x + this.w - cx, false), cx, cy + 9.0f, 8.2f, Theme.TEXT_MUTED, false);
        }
        for (int i = 0; i < this.suggestions.size(); ++i) {
            String label = "+  " + AppListSetting.label(this.suggestions.get(i));
            float cw = Ui.width(label, 8.6f) + 18.0f;
            if (cx + cw > this.x + this.w && cx > this.x + 40.0f) {
                cx = this.x + Ui.width(lead, 8.2f) + 8.0f;
                cy += 23.0f;
            }
            float[] r = AppListWidget.rect(this.suggestionRects, i);
            r[0] = cx;
            r[1] = cy;
            r[2] = cw;
            boolean over = AppListWidget.inside(mx, my, cx, cy, cw, 18.0f);
            if (over) {
                this.hoverSuggestion = i;
            }
            Ui.roundRect(cx, cy, cw, 18.0f, 9.0f, over ? Theme.ACCENT_SOFT : Theme.ACCENT_FAINT);
            if (over) {
                Ui.accentOutline(cx, cy, cw, 18.0f, 9.0f, 0.8f, accent);
            } else {
                Ui.outline(cx, cy, cw, 18.0f, 9.0f, 0.8f, Theme.ACCENT_LINE);
            }
            Ui.textMiddle(label, cx + 9.0f, cy + 9.0f, 8.6f, over ? Theme.TEXT : Theme.TEXT_DIM, false);
            cx += cw + 5.0f;
        }
        String addLabel = "Add";
        this.add.layout(this.x + this.w - (Ui.width(addLabel, 8.8f) + 20.0f), cy += 27.0f, addLabel);
        this.fieldX = this.x;
        this.fieldY = cy;
        this.fieldW = this.add.x - 8.0f - this.x;
        boolean overField = AppListWidget.inside(mx, my, this.fieldX, this.fieldY, this.fieldW, 20.0f);
        Ui.surface(this.fieldX, this.fieldY, this.fieldW, 20.0f, 6.0f, overField || this.focused ? Theme.SURFACE_HOVER : Theme.SURFACE);
        if (this.focused) {
            Ui.accentOutline(this.fieldX, this.fieldY, this.fieldW, 20.0f, 6.0f, 0.9f, accent);
        } else {
            Ui.outline(this.fieldX, this.fieldY, this.fieldW, 20.0f, 6.0f, 0.9f, Theme.OUTLINE);
        }
        long now = ClientClock.millis();
        if (this.error != null && now < this.errorUntil) {
            Ui.textMiddle(Ui.ellipsize(this.error, 8.6f, this.fieldW - 16.0f, false), this.fieldX + 8.0f, this.fieldY + 10.0f, 8.6f, Theme.DANGER, false);
        } else if (this.field.isEmpty() && !this.focused) {
            Ui.textMiddle("Program name, e.g. Discord.exe", this.fieldX + 8.0f, this.fieldY + 10.0f, 8.6f, Theme.TEXT_MUTED, false);
        } else {
            Ui.textMiddle(this.field, this.fieldX + 8.0f, this.fieldY + 10.0f, 8.6f, Theme.TEXT, false);
            if (this.focused && this.caret % 1.0f < 0.55f) {
                Ui.rect(this.fieldX + 8.0f + Ui.width(this.field, 8.6f) + 1.0f, this.fieldY + 4.5f, 0.8f, 11.0f, Theme.TEXT);
            }
        }
        this.add.draw(addLabel, mx, my, dt, accent, true, !this.field.trim().isEmpty());
        this.lastHeight = (cy += 26.0f) - this.y;
    }

    private static boolean has(List<String> list, String exe) {
        String key = StringListSetting.appKey(exe);
        for (String s : list) {
            if (!StringListSetting.appKey(s).equals(key)) continue;
            return true;
        }
        return false;
    }

    private static float[] rect(List<float[]> list, int i) {
        while (list.size() <= i) {
            list.add(new float[3]);
        }
        return list.get(i);
    }

    private static boolean inside(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        float[] r;
        int i;
        if (!this.contains(mx, my) || button != 0) {
            if (this.focused && !AppListWidget.inside(mx, my, this.fieldX, this.fieldY, this.fieldW, 20.0f)) {
                this.focused = false;
            }
            return false;
        }
        List<String> list = this.setting.get();
        for (i = 0; i < list.size() && i < this.chips.size(); ++i) {
            r = this.chips.get(i);
            if (!AppListWidget.inside(mx, my, r[0], r[1], r[2], 18.0f)) continue;
            this.setting.remove(list.get(i));
            return true;
        }
        for (i = 0; i < this.suggestions.size() && i < this.suggestionRects.size(); ++i) {
            r = this.suggestionRects.get(i);
            if (!AppListWidget.inside(mx, my, r[0], r[1], r[2], 18.0f)) continue;
            this.setting.add(this.suggestions.get(i));
            return true;
        }
        if (AppListWidget.inside(mx, my, this.fieldX, this.fieldY, this.fieldW, 20.0f)) {
            this.focused = true;
            this.caret = 0.0f;
            return true;
        }
        if (this.add.contains(mx, my)) {
            this.commit();
            return true;
        }
        this.focused = false;
        return false;
    }

    private void commit() {
        String exe = AppListSetting.normalize(this.field);
        if (exe.isEmpty()) {
            return;
        }
        if (AppListWidget.has(this.setting.get(), exe)) {
            this.error = exe + " is already in the list";
            this.errorUntil = ClientClock.millis() + 2500L;
            return;
        }
        this.setting.add(exe);
        this.field = "";
    }

    @Override
    public boolean keyTyped(char c, int key) {
        if (!this.focused) {
            return false;
        }
        this.caret = 0.0f;
        this.error = null;
        if (key == 1) {
            this.focused = false;
        } else if (key == 28 || key == 156) {
            this.commit();
        } else if (key == 14) {
            this.field = this.field.isEmpty() ? this.field : this.field.substring(0, this.field.length() - 1);
        } else if (GuiScreen.func_175278_g((int)key)) {
            this.field = "";
        } else if (GuiScreen.func_175279_e((int)key)) {
            this.field = TextSetting.clean(this.field + GuiScreen.func_146277_j(), 64);
        } else if (c >= ' ' && c != '\u007f' && c != '/' && c != '\\') {
            this.field = TextSetting.clean(this.field + c, 64);
        }
        return true;
    }

    @Override
    public boolean isFocused() {
        return this.focused;
    }

    @Override
    public void unfocus() {
        this.focused = false;
    }

    @Override
    public String tooltip(float mx, float my) {
        List<String> list = this.setting.get();
        if (this.hoverChip >= 0 && this.hoverChip < list.size()) {
            return "Remove " + AppListSetting.label(list.get(this.hoverChip));
        }
        if (this.hoverSuggestion >= 0 && this.hoverSuggestion < this.suggestions.size()) {
            return "Add " + AppListSetting.label(this.suggestions.get(this.hoverSuggestion));
        }
        return this.contains(mx, my) ? this.setting.getDescription() : null;
    }

    @Override
    public void searchItems(SearchList.Items out) {
        for (String app : this.setting.get()) {
            out.item(app, AppListSetting.label(app), null, new String[0]);
        }
    }

    @Override
    public void searchFilter(Set<Object> keys) {
    }

    @Override
    public float reveal(Object key) {
        int i = this.setting.get().indexOf(key);
        return i >= 0 && i < this.chips.size() ? this.chips.get(i)[1] - this.y : 0.0f;
    }

    @Override
    public float revealHeight(Object key) {
        return 18.0f;
    }

    @Override
    public int searchVersion() {
        return this.setting.version();
    }
}


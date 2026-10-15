/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.module.kill;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.kill.KillPatternSetting;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.TextSetting;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiScreen;

final class KillPatternWidget
extends Widget
implements SearchList {
    private static final float ROW_H = 18.0f;
    private static final float ROW_TEXT = 8.4f;
    private static final float FIELD_H = 20.0f;
    private static final int MAX_ROWS = 64;
    private final KillPatternSetting setting;
    private float lastHeight = 120.0f;
    private final float[] rowY = new float[64];
    private final float[] rowHover = new float[64];
    private final int[] rowIndex = new int[64];
    private int rows;
    private int hoverRow = -1;
    private Set<Object> filter;
    private float fieldX;
    private float fieldY;
    private float fieldW;
    private final Pill add = new Pill();
    private final Pill defaults = new Pill();
    private String field = "";
    private boolean focused;
    private float caret;
    private String error;
    private long errorUntil;

    KillPatternWidget(KillPatternSetting setting) {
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
        int i;
        this.caret += dt;
        float cy = this.y + 4.0f;
        Ui.text(this.setting.getName(), this.x, cy, 10.0f, Theme.TEXT);
        String note = "{victim}  {me}  * = any text";
        Ui.text(note, this.x + this.w - Ui.width(note, 7.8f), cy + 1.5f, 7.8f, Theme.TEXT_MUTED);
        cy += 18.0f;
        List<String> list = this.setting.get();
        this.rows = 0;
        for (i = 0; i < list.size() && this.rows < 64; ++i) {
            if (this.filter != null && !this.filter.contains(list.get(i))) continue;
            this.rowIndex[this.rows++] = i;
        }
        this.hoverRow = -1;
        for (i = 0; i < this.rows; ++i) {
            this.rowY[i] = cy;
            boolean over = KillPatternWidget.inside(mx, my, this.x, cy, this.w, 18.0f);
            if (over) {
                this.hoverRow = i;
            }
            this.rowHover[i] = Easing.approach(this.rowHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            Ui.surface(this.x, cy, this.w, 18.0f, 6.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.rowHover[i]));
            String text = Ui.ellipsize(list.get(this.rowIndex[i]), 8.4f, this.w - 34.0f, false);
            Ui.textMiddle(text, this.x + 8.0f, cy + 9.0f, 8.4f, Theme.TEXT, false);
            float xx = this.x + this.w - 11.0f;
            float xy = cy + 9.0f;
            int xc = ColorUtil.lerp(Theme.TEXT_MUTED, Theme.DANGER, this.rowHover[i]);
            for (int k = -3; k <= 3; ++k) {
                Ui.rect(xx + (float)k * 0.8f - 0.5f, xy + (float)k * 0.8f - 0.5f, 1.1f, 1.1f, xc);
                Ui.rect(xx + (float)k * 0.8f - 0.5f, xy - (float)k * 0.8f - 0.5f, 1.1f, 1.1f, xc);
            }
            cy += 21.0f;
        }
        if (list.isEmpty()) {
            Ui.textMiddle("None: kill messages in chat are not used", this.x, cy + 9.0f, 8.6f, Theme.TEXT_MUTED, false);
            cy += 21.0f;
        }
        String addLabel = "Add";
        String defaultsLabel = "Defaults";
        float buttonsW = Ui.width(addLabel, 8.8f) + 20.0f + 6.0f + Ui.width(defaultsLabel, 8.8f) + 20.0f;
        boolean below = this.w - buttonsW - 8.0f < 110.0f;
        float by = below ? cy + 20.0f + 4.0f : (cy += 5.0f);
        this.defaults.layout(this.x + this.w - (Ui.width(defaultsLabel, 8.8f) + 20.0f), by, defaultsLabel);
        this.add.layout(this.defaults.x - 6.0f - (Ui.width(addLabel, 8.8f) + 20.0f), by, addLabel);
        this.fieldX = this.x;
        this.fieldY = cy;
        this.fieldW = below ? this.w : this.add.x - 8.0f - this.x;
        boolean overField = KillPatternWidget.inside(mx, my, this.fieldX, this.fieldY, this.fieldW, 20.0f);
        Ui.surface(this.fieldX, this.fieldY, this.fieldW, 20.0f, 6.0f, overField || this.focused ? Theme.SURFACE_HOVER : Theme.SURFACE);
        Ui.outline(this.fieldX, this.fieldY, this.fieldW, 20.0f, 6.0f, 0.9f, this.focused ? accent | 0xFF000000 : Theme.OUTLINE);
        long now = ClientClock.millis();
        if (this.error != null && now < this.errorUntil) {
            Ui.textMiddle(Ui.ellipsize(this.error, 8.4f, this.fieldW - 16.0f, false), this.fieldX + 8.0f, this.fieldY + 10.0f, 8.4f, Theme.DANGER, false);
        } else if (this.field.isEmpty() && !this.focused) {
            Ui.textMiddle(Ui.ellipsize("e.g. {victim} was eliminated by {me}", 8.4f, this.fieldW - 16.0f, false), this.fieldX + 8.0f, this.fieldY + 10.0f, 8.4f, Theme.TEXT_MUTED, false);
        } else {
            String shown = this.field;
            float room = this.fieldW - 18.0f;
            while (shown.length() > 1 && Ui.width(shown, 8.4f) > room) {
                shown = shown.substring(1);
            }
            Ui.textMiddle(shown, this.fieldX + 8.0f, this.fieldY + 10.0f, 8.4f, Theme.TEXT, false);
            if (this.focused && this.caret % 1.0f < 0.55f) {
                Ui.rect(this.fieldX + 8.0f + Ui.width(shown, 8.4f) + 1.0f, this.fieldY + 4.5f, 0.8f, 11.0f, Theme.TEXT);
            }
        }
        this.add.draw(addLabel, mx, my, dt, accent, true, !this.field.trim().isEmpty());
        this.defaults.draw(defaultsLabel, mx, my, dt, accent, false, !list.equals(this.setting.getDefaults()));
        this.lastHeight = (cy += 26.0f + (below ? 24.0f : 0.0f)) - this.y;
    }

    private static boolean inside(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            if (this.focused && !KillPatternWidget.inside(mx, my, this.fieldX, this.fieldY, this.fieldW, 20.0f)) {
                this.focused = false;
            }
            return false;
        }
        List<String> list = this.setting.get();
        for (int i = 0; i < this.rows; ++i) {
            if (this.rowIndex[i] >= list.size()) continue;
            if (KillPatternWidget.inside(mx, my, this.x + this.w - 22.0f, this.rowY[i], 22.0f, 18.0f)) {
                this.setting.remove(list.get(this.rowIndex[i]));
                return true;
            }
            if (!KillPatternWidget.inside(mx, my, this.x, this.rowY[i], this.w - 22.0f, 18.0f)) continue;
            this.field = list.get(this.rowIndex[i]);
            this.focused = true;
            this.caret = 0.0f;
            return true;
        }
        if (KillPatternWidget.inside(mx, my, this.fieldX, this.fieldY, this.fieldW, 20.0f)) {
            this.focused = true;
            this.caret = 0.0f;
            return true;
        }
        if (this.add.contains(mx, my)) {
            this.commit();
            return true;
        }
        if (this.defaults.contains(mx, my)) {
            this.setting.reset();
            return true;
        }
        this.focused = false;
        return false;
    }

    private void commit() {
        String p = this.field.trim();
        if (p.isEmpty()) {
            return;
        }
        String problem = KillPatternSetting.problem(p);
        if (problem == null && this.setting.contains(p)) {
            problem = "That pattern is already in the list";
        }
        if (problem != null) {
            this.error = problem;
            this.errorUntil = ClientClock.millis() + 3500L;
            return;
        }
        this.setting.add(p);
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
            this.field = TextSetting.clean(this.field + GuiScreen.func_146277_j(), 120);
        } else if (c >= ' ' && c != '\u007f') {
            this.field = TextSetting.clean(this.field + c, 120);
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
        if (this.hoverRow >= 0 && this.hoverRow < this.rows && this.rowIndex[this.hoverRow] < list.size()) {
            if (KillPatternWidget.inside(mx, my, this.x + this.w - 22.0f, this.rowY[this.hoverRow], 22.0f, 18.0f)) {
                return "Remove this pattern";
            }
            return list.get(this.rowIndex[this.hoverRow]) + "  (click to edit a copy)";
        }
        return this.contains(mx, my) ? this.setting.getDescription() : null;
    }

    @Override
    public void searchItems(SearchList.Items out) {
        for (String p : this.setting.get()) {
            out.item(p, p, null, new String[0]);
        }
    }

    @Override
    public void searchFilter(Set<Object> keys) {
        this.filter = keys;
    }

    @Override
    public float reveal(Object key) {
        int i = this.setting.get().indexOf(key);
        return i < 0 ? -1.0f : 22.0f + (float)i * 21.0f;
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


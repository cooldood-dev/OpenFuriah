/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.LicenseLock;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.Arrays;
import java.util.Set;

public final class CardsWidget
extends Widget
implements SearchList {
    private static final float GAP = 6.0f;
    private final Module module;
    private final ModeSetting<?> setting;
    private final Enum<?>[] values;
    private float[] cardHover;
    private float selX = -1.0f;
    private float selY = -1.0f;
    private int[] shown;

    public CardsWidget(Module module, ModeSetting<?> setting) {
        this.module = module;
        this.setting = setting;
        this.values = setting.getValues();
        this.cardHover = new float[this.values.length];
    }

    private String seenKey(Enum<?> value) {
        return "card." + this.module.getId() + "." + value.name();
    }

    private boolean isNew(Enum<?> value) {
        return value instanceof Displayable && ((Displayable)((Object)value)).isNew() && !MenuMemory.seen(this.seenKey(value));
    }

    private static float textH() {
        return Density.textCardH(38.0f);
    }

    private float artH() {
        return Density.dense() ? 0.0f : Math.max(0.0f, this.module.optionArtHeight(this.setting));
    }

    private float cardH() {
        float a = this.artH();
        return CardsWidget.textH() + (a > 0.0f ? a + 4.0f : 0.0f);
    }

    private static float gap() {
        return Density.dense() ? 3.0f : (Density.compact() ? 5.0f : 6.0f);
    }

    private int columns() {
        switch (Density.get()) {
            case COMPACT: {
                return this.w >= 420.0f ? 4 : (this.w >= 240.0f ? 3 : 2);
            }
            case DENSE: {
                return this.w >= 420.0f ? 4 : (this.w >= 280.0f ? 3 : 2);
            }
        }
        return this.w >= 330.0f ? 3 : 2;
    }

    private float cardW() {
        int cols = this.columns();
        return (this.w - CardsWidget.gap() * (float)(cols - 1)) / (float)cols;
    }

    private int count() {
        return this.shown == null ? this.values.length : this.shown.length;
    }

    private int valueAt(int slot) {
        return this.shown == null ? slot : this.shown[slot];
    }

    private int slotOf(int value) {
        if (this.shown == null) {
            return value;
        }
        for (int i = 0; i < this.shown.length; ++i) {
            if (this.shown[i] != value) continue;
            return i;
        }
        return -1;
    }

    @Override
    public float height() {
        int rows = (this.count() + this.columns() - 1) / this.columns();
        return rows == 0 ? 0.0f : (float)rows * this.cardH() + (float)(rows - 1) * CardsWidget.gap() + 4.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        int selected;
        int cols = this.columns();
        float cw = this.cardW();
        float ch = this.cardH();
        float g = CardsWidget.gap();
        int selectedSlot = this.slotOf(this.setting.getIndex());
        if (selectedSlot >= 0) {
            float targetX = this.x + (float)(selectedSlot % cols) * (cw + g);
            float targetY = (float)(selectedSlot / cols) * (ch + g);
            this.selX = this.selX < 0.0f ? targetX : Easing.approach(this.selX, targetX, 18.0f, dt);
            this.selY = this.selY < 0.0f ? targetY : Easing.approach(this.selY, targetY, 18.0f, dt);
        }
        double time = ClientClock.seconds();
        float radius = Density.dense() ? 5.0f : 7.0f;
        Enum<?> hovered = null;
        for (int s = 0; s < this.count(); ++s) {
            boolean over;
            int i = this.valueAt(s);
            float cx = this.x + (float)(s % cols) * (cw + g);
            float cy = this.y + (float)(s / cols) * (ch + g);
            boolean bl = over = mx >= cx && mx < cx + cw && my >= cy && my < cy + ch;
            if (over) {
                hovered = this.values[i];
            }
            this.cardHover[i] = Easing.approach(this.cardHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            Ui.surface(cx, cy, cw, ch, radius, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.cardHover[i]));
        }
        this.module.onOptionHover(this.setting, hovered);
        if (selectedSlot >= 0) {
            float hy = this.y + this.selY;
            Ui.glow(this.selX + cw / 2.0f, hy + ch / 2.0f, cw * 1.25f, ColorUtil.withAlpha(accent, 0.16f));
            Ui.roundRect(this.selX, hy, cw, ch, radius, Theme.ACCENT_SOFT);
            Ui.accentOutline(this.selX, hy, cw, ch, radius, 1.2f, accent);
        }
        if (this.isNew(this.values[selected = this.setting.getIndex()])) {
            MenuMemory.markSeen(this.seenKey(this.values[selected]));
        }
        boolean dense = Density.dense();
        boolean compact = Density.compact();
        float nameSize = dense ? 7.8f : (compact ? 8.6f : 9.8f);
        float descSize = compact ? 7.0f : 8.0f;
        for (int s = 0; s < this.count(); ++s) {
            float art;
            float ph;
            float pw;
            float ts;
            String tag;
            int i = this.valueAt(s);
            float cx = this.x + (float)(s % cols) * (cw + g);
            float cy = this.y + (float)(s / cols) * (ch + g);
            boolean isSelected = i == selected;
            int dot = this.module.getOptionColor(this.setting, this.values[i], time);
            String string = tag = this.values[i] instanceof Displayable ? ((Displayable)((Object)this.values[i])).tag() : null;
            float textX = cx + (dense ? 7.0f : (compact ? 8.0f : 10.0f));
            float nameY = dense ? cy + (ch - nameSize) / 2.0f - 0.5f : (compact ? cy + 4.5f : cy + 6.5f);
            float midY = nameY + nameSize / 2.0f + 0.5f;
            float right = cx + cw - (dense ? 5.0f : 7.0f);
            if (this.isNew(this.values[i])) {
                ts = dense || compact ? 5.4f : 6.0f;
                pw = Ui.widthBold("NEW", ts) + 8.0f;
                ph = dense || compact ? 9.5f : 11.0f;
                Ui.roundRect(right -= pw, midY - ph / 2.0f, pw, ph, ph / 2.0f, ColorUtil.withAlpha(accent, 0.92f));
                Ui.textMiddle("NEW", right + 4.0f, midY, ts, -1, true);
                right -= 4.0f;
            }
            if (tag != null && !dense) {
                ts = compact ? 5.4f : 6.0f;
                pw = Ui.widthBold(tag, ts) + 8.0f;
                ph = compact ? 9.5f : 11.0f;
                Ui.roundRect(right -= pw, midY - ph / 2.0f, pw, ph, ph / 2.0f, isSelected ? Theme.ACCENT_SOFT : Theme.PILL);
                Ui.textMiddle(tag, right + 4.0f, midY, ts, isSelected ? accent : Theme.TEXT_MUTED, true);
                right -= 5.0f;
            }
            if (dot != 0) {
                float dx = right - 4.0f;
                Ui.glow(dx, midY, dense ? 12.0f : 16.0f, ColorUtil.withAlpha(dot, isSelected ? 0.6f : 0.3f));
                Ui.circle(dx, midY, dense ? 2.4f : 3.0f, dot | 0xFF000000);
                right -= 10.0f;
            }
            float maxW = right - textX - 2.0f;
            Ui.textBold(Ui.ellipsize(ModeSetting.displayName(this.values[i]), nameSize, maxW, true), textX, nameY, nameSize, isSelected ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.35f + 0.65f * this.cardHover[i]));
            if (!dense) {
                float dy = compact ? cy + 15.0f : cy + 21.0f;
                Ui.text(Ui.ellipsize(ModeSetting.description(this.values[i]), descSize, cw - (textX - cx) * 2.0f, false), textX, dy, descSize, isSelected ? ColorUtil.lerp(Theme.TEXT_DIM, accent, 0.45f) : Theme.TEXT_MUTED);
            }
            if (!((art = this.artH()) > 0.0f)) continue;
            float pad = textX - cx;
            if (LicenseLock.previewsWait()) {
                LicenseLock.placeholder(textX, cy + CardsWidget.textH() - 2.0f, cw - pad * 2.0f, art, 4.0f);
                continue;
            }
            this.module.drawOptionArt(this.setting, this.values[i], textX, cy + CardsWidget.textH() - 2.0f, cw - pad * 2.0f, art, time, isSelected, accent);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        int s = this.slotAt(mx, my);
        if (s >= 0) {
            this.setting.setIndex(this.valueAt(s));
            ModSounds.gui(Sfx.SELECT);
        }
        return true;
    }

    private int slotAt(float mx, float my) {
        int cols = this.columns();
        float cw = this.cardW();
        float ch = this.cardH();
        float g = CardsWidget.gap();
        for (int s = 0; s < this.count(); ++s) {
            float cx = this.x + (float)(s % cols) * (cw + g);
            float cy = this.y + (float)(s / cols) * (ch + g);
            if (!(mx >= cx) || !(mx < cx + cw) || !(my >= cy) || !(my < cy + ch)) continue;
            return s;
        }
        return -1;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        int s = this.slotAt(mx, my);
        if (s < 0) {
            return null;
        }
        int i = this.valueAt(s);
        String tag = this.values[i] instanceof Displayable ? ((Displayable)((Object)this.values[i])).tag() : null;
        String d = ModeSetting.description(this.values[i]);
        if (Density.dense()) {
            return d.isEmpty() ? null : d + (tag != null ? "  (" + tag + ")" : "");
        }
        if ("FADE".equals(tag)) {
            return "Fade: shows at full strength, then fades quickly (Duration slider)";
        }
        if ("ANIM".equals(tag)) {
            return "Animation: always plays its whole animation (Speed slider)";
        }
        return Ui.width(d, Density.compact() ? 7.0f : 8.0f) > this.cardW() - 16.0f ? d : null;
    }

    @Override
    public void searchItems(SearchList.Items out) {
    }

    @Override
    public void searchFilter(Set<Object> keys) {
        if (keys == null) {
            this.shown = null;
            return;
        }
        int n = 0;
        int[] idx = new int[this.values.length];
        for (int i = 0; i < this.values.length; ++i) {
            if (!keys.contains(this.values[i])) continue;
            idx[n++] = i;
        }
        this.shown = Arrays.copyOf(idx, n);
    }

    @Override
    public float reveal(Object key) {
        for (int i = 0; i < this.values.length; ++i) {
            if (this.values[i] != key) continue;
            int slot = this.slotOf(i);
            return slot < 0 ? -1.0f : (float)(slot / this.columns()) * (this.cardH() + CardsWidget.gap());
        }
        return -1.0f;
    }

    @Override
    public float revealHeight(Object key) {
        return this.cardH();
    }

    @Override
    public int searchVersion() {
        return 0;
    }
}


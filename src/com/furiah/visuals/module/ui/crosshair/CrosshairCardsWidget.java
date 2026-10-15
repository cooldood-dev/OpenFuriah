/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.ScaledResolution
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.ui.crosshair.CrosshairDef;
import com.furiah.visuals.module.ui.crosshair.CrosshairElement;
import com.furiah.visuals.module.ui.crosshair.CrosshairRenderer;
import com.furiah.visuals.module.ui.crosshair.CrosshairState;
import com.furiah.visuals.module.ui.crosshair.CrosshairStyle;
import com.furiah.visuals.module.ui.crosshair.CrosshairStyleSetting;
import com.furiah.visuals.module.ui.crosshair.MenuPixels;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

final class CrosshairCardsWidget
extends Widget
implements SearchList {
    private static final float GAP = 6.0f;
    private static final float THUMB_PAD = 4.0f;
    private final CrosshairElement element;
    private final CrosshairStyleSetting setting;
    private final CrosshairStyle[] values = CrosshairStyle.values();
    private final float[] cardHover = new float[this.values.length];
    private final CrosshairState demo = new CrosshairState();
    private float selX = -1.0f;
    private float selY = -1.0f;
    private int[] shown;

    private static float cardH() {
        return Density.textCardH(42.0f);
    }

    CrosshairCardsWidget(CrosshairElement element, CrosshairStyleSetting setting) {
        this.element = element;
        this.setting = setting;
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
        return (this.w - 6.0f * (float)(cols - 1)) / (float)cols;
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
        return rows == 0 ? 0.0f : (float)rows * CrosshairCardsWidget.cardH() + (float)(rows - 1) * 6.0f + 4.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        int cols = this.columns();
        float cw = this.cardW();
        int selectedSlot = this.slotOf(this.setting.getIndex());
        if (selectedSlot >= 0) {
            float tx = this.x + (float)(selectedSlot % cols) * (cw + 6.0f);
            float ty = (float)(selectedSlot / cols) * (CrosshairCardsWidget.cardH() + 6.0f);
            this.selX = this.selX < 0.0f ? tx : Easing.approach(this.selX, tx, 18.0f, dt);
            this.selY = this.selY < 0.0f ? ty : Easing.approach(this.selY, ty, 18.0f, dt);
        }
        for (int s = 0; s < this.count(); ++s) {
            int i = this.valueAt(s);
            float cx = this.x + (float)(s % cols) * (cw + 6.0f);
            float cy = this.y + (float)(s / cols) * (CrosshairCardsWidget.cardH() + 6.0f);
            boolean over = mx >= cx && mx < cx + cw && my >= cy && my < cy + CrosshairCardsWidget.cardH();
            this.cardHover[i] = Easing.approach(this.cardHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            Ui.surface(cx, cy, cw, CrosshairCardsWidget.cardH(), 7.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.cardHover[i]));
        }
        if (selectedSlot >= 0) {
            float hy = this.y + this.selY;
            Ui.glow(this.selX + cw / 2.0f, hy + CrosshairCardsWidget.cardH() / 2.0f, cw * 1.25f, ColorUtil.withAlpha(accent, 0.16f));
            Ui.roundRect(this.selX, hy, cw, CrosshairCardsWidget.cardH(), 7.0f, Theme.ACCENT_SOFT);
            Ui.accentOutline(this.selX, hy, cw, CrosshairCardsWidget.cardH(), 7.0f, 1.1f, accent);
        }
        int selected = this.setting.getIndex();
        float thumb = CrosshairCardsWidget.cardH() - 8.0f;
        for (int s = 0; s < this.count(); ++s) {
            float ns;
            int i = this.valueAt(s);
            float cx = this.x + (float)(s % cols) * (cw + 6.0f);
            float cy = this.y + (float)(s / cols) * (CrosshairCardsWidget.cardH() + 6.0f);
            boolean isSelected = i == selected;
            float tx = cx + 4.0f;
            float ty = cy + 4.0f;
            Ui.roundRect(tx, ty, thumb, thumb, 6.0f, -15395042);
            if (!Ui.clippedOut(tx, ty, thumb, thumb)) {
                this.drawThumb(this.values[i], tx + thumb / 2.0f, ty + thumb / 2.0f, thumb);
            }
            float textX = tx + thumb + 7.0f;
            float maxW = cx + cw - textX - 6.0f;
            boolean dense = Density.dense();
            boolean compact = Density.compact();
            float f = dense ? 7.6f : (ns = compact ? 8.4f : 9.4f);
            float nameY = dense ? cy + (CrosshairCardsWidget.cardH() - ns) / 2.0f - 0.5f : (compact ? cy + 5.0f : cy + 7.0f);
            Ui.textBold(Ui.ellipsize(this.values[i].displayName(), ns, maxW, true), textX, nameY, ns, isSelected ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.35f + 0.65f * this.cardHover[i]));
            if (dense) continue;
            float ds = compact ? 6.8f : 7.4f;
            Ui.text(Ui.ellipsize(this.values[i].description(), ds, maxW, false), textX, compact ? cy + 16.0f : cy + 22.0f, ds, isSelected ? ColorUtil.lerp(Theme.TEXT_DIM, accent, 0.45f) : Theme.TEXT_MUTED);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawThumb(CrosshairStyle style, float cx, float cy, float size) {
        CrosshairDef def = this.element.editor;
        float px = Ui.px;
        float room = size * px * 0.42f;
        MenuPixels.begin(cx, cy);
        try {
            if (style == CrosshairStyle.VANILLA) {
                float sf = new ScaledResolution(Minecraft.func_71410_x()).func_78325_e();
                float s = Math.min(sf, room * 2.0f / 16.0f);
                CrosshairRenderer.drawVanilla(-s, -s, s, 1.0f);
            } else {
                this.demo.time = (float)ColorSetting.clock();
                float reach = Math.max(2.0f, CrosshairRenderer.extent(def, style) + (def.glow.get() ? 5.0f : 1.5f));
                this.demo.scale = Math.min(3.0f, room / reach);
                CrosshairRenderer.draw(def, style, this.demo, this.element.reactions(), 0.0f, 0.0f, 1.0f, 1.0f);
            }
        }
        finally {
            MenuPixels.end();
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        int cols = this.columns();
        float cw = this.cardW();
        for (int s = 0; s < this.count(); ++s) {
            float cx = this.x + (float)(s % cols) * (cw + 6.0f);
            float cy = this.y + (float)(s / cols) * (CrosshairCardsWidget.cardH() + 6.0f);
            if (!(mx >= cx) || !(mx < cx + cw) || !(my >= cy) || !(my < cy + CrosshairCardsWidget.cardH())) continue;
            this.setting.setIndex(this.valueAt(s));
            ModSounds.gui(Sfx.SELECT);
            return true;
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        int cols = this.columns();
        float cw = this.cardW();
        for (int s = 0; s < this.count(); ++s) {
            int i = this.valueAt(s);
            float cx = this.x + (float)(s % cols) * (cw + 6.0f);
            float cy = this.y + (float)(s / cols) * (CrosshairCardsWidget.cardH() + 6.0f);
            if (!(mx >= cx) || !(mx < cx + cw) || !(my >= cy) || !(my < cy + CrosshairCardsWidget.cardH())) continue;
            String d = this.values[i].description();
            return Density.dense() || Ui.width(d, 7.4f) > cw - CrosshairCardsWidget.cardH() - 10.0f ? d : null;
        }
        return null;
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
            return slot < 0 ? -1.0f : (float)(slot / this.columns()) * (CrosshairCardsWidget.cardH() + 6.0f);
        }
        return -1.0f;
    }

    @Override
    public float revealHeight(Object key) {
        return CrosshairCardsWidget.cardH();
    }

    @Override
    public int searchVersion() {
        return 0;
    }
}


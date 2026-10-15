/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.targetaura;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.LicenseLock;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

final class AuraCardsWidget
extends Widget
implements SearchList {
    private static final float GAP = 6.0f;
    private static final float TILE_W = 118.0f;
    private static final float RADIUS = 7.0f;
    private final TargetAuraModule module;
    private final EffectType[] values = EffectType.values();
    private final float[] hover = new float[this.values.length];
    private final int[] cells = new int[this.values.length];
    private final List<EffectType> onScreen = new ArrayList<EffectType>();
    private final float[] uv = new float[4];
    private float selX = -1.0f;
    private float selY = -1.0f;
    private int[] shown;

    AuraCardsWidget(TargetAuraModule module) {
        this.module = module;
    }

    static String seenKey(EffectType t) {
        return "card.target_aura." + t.name();
    }

    static boolean isNew(EffectType t) {
        return t.isNew() && !MenuMemory.seen(AuraCardsWidget.seenKey(t));
    }

    private int columns() {
        if (Density.dense()) {
            return this.w >= 420.0f ? 4 : (this.w >= 280.0f ? 3 : 2);
        }
        float min = 118.0f * Density.cardScale();
        int most = Density.compact() ? 4 : 3;
        return Math.max(2, Math.min(most, (int)((this.w + 6.0f) / (min + 6.0f))));
    }

    private float tileW() {
        int cols = this.columns();
        return (this.w - 6.0f * (float)(cols - 1)) / (float)cols;
    }

    private float tileH() {
        return Density.dense() ? Density.textCardH(44.0f) : (float)Math.round(this.tileW() * (Density.compact() ? 0.68f : 0.74f));
    }

    private static float thumbH() {
        return Density.textCardH(44.0f) - 4.0f;
    }

    private static float thumbW() {
        return Math.round(AuraCardsWidget.thumbH() * 1.4f);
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
        return rows == 0 ? 0.0f : (float)rows * this.tileH() + (float)(rows - 1) * 6.0f + 4.0f;
    }

    @Override
    public boolean isVisible() {
        return this.module.effect.isVisible();
    }

    private float tileX(int slot) {
        return this.x + (float)(slot % this.columns()) * (this.tileW() + 6.0f);
    }

    private float tileY(int slot) {
        return this.y + (float)(slot / this.columns()) * (this.tileH() + 6.0f);
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        int atlas;
        int selectedSlot;
        boolean dense = Density.dense();
        float tw = this.tileW();
        float th = this.tileH();
        EffectType picked = this.module.effect.get();
        if (picked.isNew()) {
            MenuMemory.markSeen(AuraCardsWidget.seenKey(picked));
        }
        if ((selectedSlot = this.slotOf(picked.ordinal())) >= 0) {
            float targetX = this.tileX(selectedSlot);
            float targetY = this.tileY(selectedSlot) - this.y;
            this.selX = this.selX < 0.0f ? targetX : Easing.approach(this.selX, targetX, 18.0f, dt);
            this.selY = this.selY < 0.0f ? targetY : Easing.approach(this.selY, targetY, 18.0f, dt);
        }
        float iw = dense ? AuraCardsWidget.thumbW() : tw;
        float ih = dense ? AuraCardsWidget.thumbH() : th;
        this.onScreen.clear();
        for (int s = 0; s < this.count(); ++s) {
            float iy;
            float ix = dense ? this.tileX(s) + 3.0f : this.tileX(s);
            float f = iy = dense ? this.tileY(s) + 2.0f : this.tileY(s);
            if (Ui.clippedOut(ix, iy, iw, ih)) continue;
            this.onScreen.add(this.values[this.valueAt(s)]);
        }
        int n = atlas = LicenseLock.previewsWait() ? 0 : this.module.previews().drawCards(this.onScreen, Math.max(16, Math.round(iw * Ui.px)), Math.max(16, Math.round(ih * Ui.px)), this.cells);
        if (dense) {
            this.renderList(mx, my, dt, accent, selectedSlot, atlas);
        } else {
            this.renderTiles(mx, my, dt, accent, selectedSlot, atlas);
        }
    }

    private void renderTiles(float mx, float my, float dt, int accent, int selectedSlot, int atlas) {
        boolean compact = Density.compact();
        float tw = this.tileW();
        float th = this.tileH();
        if (selectedSlot >= 0) {
            Ui.glow(this.selX + tw / 2.0f, this.y + this.selY + th / 2.0f, tw * 1.35f, ColorUtil.withAlpha(accent, 0.24f));
        }
        int picked = this.module.effect.getIndex();
        for (int s = 0; s < this.count(); ++s) {
            int i = this.valueAt(s);
            EffectType t = this.values[i];
            float tx = this.tileX(s);
            float ty = this.tileY(s);
            boolean over = mx >= tx && mx < tx + tw && my >= ty && my < ty + th;
            this.hover[i] = Easing.approach(this.hover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            if (atlas > 0 && this.cells[i] >= 0) {
                this.module.previews().cellUv(this.cells[i], this.uv);
                Ui.roundedImage(atlas, tx, ty, tw, th, 7.0f, this.uv[0], this.uv[1], this.uv[2], this.uv[3], -1);
            } else if (LicenseLock.previewsWait()) {
                LicenseLock.placeholder(tx, ty, tw, th, 7.0f);
            } else {
                Ui.gradientV(tx, ty, tw, th, 7.0f, -15394262, -14011568);
            }
            if (this.hover[i] > 0.01f) {
                Ui.roundRect(tx, ty, tw, th, 7.0f, ColorUtil.withAlpha(-1, 0.07f * this.hover[i]));
            }
            if (AuraCardsWidget.isNew(t)) {
                float ts = compact ? 5.4f : 6.0f;
                float pw = Ui.widthBold("NEW", ts) + 8.0f;
                float ph = compact ? 9.5f : 11.0f;
                Ui.roundRect(tx + 6.0f, ty + 6.0f, pw, ph, ph / 2.0f, ColorUtil.withAlpha(accent, 0.92f));
                Ui.textMiddle("NEW", tx + 10.0f, ty + 6.0f + ph / 2.0f, ts, -1, true);
            }
            float shadeTop = ty + th * 0.5f;
            Ui.gradientV(tx, shadeTop, tw, ty + th - shadeTop, 7.0f, 0, -805306368);
            int dot = this.module.getEffect((EffectType)t).color.getDisplayColor() | 0xFF000000;
            float ns = compact ? 7.8f : 9.2f;
            float ds = 7.0f;
            float nameY = compact ? ty + th - ns - 5.0f : ty + th - ns - ds - 8.0f;
            float dx = tx + 9.0f;
            float dy = nameY + ns / 2.0f + 0.5f;
            Ui.glow(dx, dy, 14.0f, ColorUtil.withAlpha(dot, i == picked ? 0.6f : 0.35f));
            Ui.circle(dx, dy, compact ? 2.4f : 2.8f, dot);
            int nameColor = i == picked ? -1 : ColorUtil.lerp(-1907990, -1, this.hover[i]);
            Ui.textBold(Ui.ellipsize(t.displayName(), ns, tw - 24.0f, true), tx + 16.0f, nameY, ns, nameColor);
            if (!compact) {
                Ui.text(Ui.ellipsize(t.description(), ds, tw - 14.0f, false), tx + 7.0f, ty + th - ds - 5.0f, ds, i == picked ? -419430401 : -1325400065);
            }
            Ui.outline(tx, ty, tw, th, 7.0f, 0.8f, i == picked ? 0 : 0x24FFFFFF);
        }
        if (selectedSlot >= 0) {
            Ui.accentOutline(this.selX - 1.5f, this.y + this.selY - 1.5f, tw + 3.0f, th + 3.0f, 8.5f, 1.4f, accent);
        }
    }

    private void renderList(float mx, float my, float dt, int accent, int selectedSlot, int atlas) {
        float tw = this.tileW();
        float th = this.tileH();
        for (int s = 0; s < this.count(); ++s) {
            int i = this.valueAt(s);
            float cx = this.tileX(s);
            float cy = this.tileY(s);
            boolean over = mx >= cx && mx < cx + tw && my >= cy && my < cy + th;
            this.hover[i] = Easing.approach(this.hover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            Ui.surface(cx, cy, tw, th, 7.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hover[i]));
        }
        if (selectedSlot >= 0) {
            float hy = this.y + this.selY;
            Ui.roundRect(this.selX, hy, tw, th, 7.0f, Theme.ACCENT_SOFT);
            Ui.accentOutline(this.selX, hy, tw, th, 7.0f, 1.1f, accent);
        }
        int picked = this.module.effect.getIndex();
        float pw = AuraCardsWidget.thumbW();
        float ph = AuraCardsWidget.thumbH();
        for (int s = 0; s < this.count(); ++s) {
            int i = this.valueAt(s);
            EffectType t = this.values[i];
            float cx = this.tileX(s);
            float cy = this.tileY(s);
            float px = cx + 3.0f;
            float py = cy + 2.0f;
            if (atlas > 0 && this.cells[i] >= 0) {
                this.module.previews().cellUv(this.cells[i], this.uv);
                Ui.roundedImage(atlas, px, py, pw, ph, 3.0f, this.uv[0], this.uv[1], this.uv[2], this.uv[3], -1);
            } else if (LicenseLock.previewsWait()) {
                LicenseLock.placeholder(px, py, pw, ph, 3.0f);
            } else {
                Ui.roundRect(px, py, pw, ph, 3.0f, -15394262);
            }
            int dot = this.module.getEffect((EffectType)t).color.getDisplayColor() | 0xFF000000;
            float dx = px + pw + 6.0f;
            float dy = cy + th / 2.0f;
            Ui.circle(dx, dy, 2.4f, dot);
            float right = cx + tw - 6.0f;
            if (AuraCardsWidget.isNew(t)) {
                float ts = 5.4f;
                float nw = Ui.widthBold("NEW", ts) + 6.0f;
                float nh = 9.0f;
                Ui.roundRect(right -= nw, dy - nh / 2.0f, nw, nh, nh / 2.0f, ColorUtil.withAlpha(accent, 0.92f));
                Ui.textMiddle("NEW", right + 3.0f, dy, ts, -1, true);
                right -= 4.0f;
            }
            float textX = dx + 5.0f;
            float ns = 7.8f;
            Ui.textBold(Ui.ellipsize(t.displayName(), ns, right - textX, true), textX, dy - ns / 2.0f - 0.5f, ns, i == picked ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.3f + 0.7f * this.hover[i]));
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        float tw = this.tileW();
        float th = this.tileH();
        for (int s = 0; s < this.count(); ++s) {
            int i = this.valueAt(s);
            float cx = this.tileX(s);
            float cy = this.tileY(s);
            if (!(mx >= cx) || !(mx < cx + tw) || !(my >= cy) || !(my < cy + th)) continue;
            this.module.effect.setIndex(i);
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
        float tw = this.tileW();
        float th = this.tileH();
        for (int s = 0; s < this.count(); ++s) {
            int i = this.valueAt(s);
            float cx = this.tileX(s);
            float cy = this.tileY(s);
            if (!(mx >= cx) || !(mx < cx + tw) || !(my >= cy) || !(my < cy + th)) continue;
            return this.values[i].description() + ". Click for its settings.";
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
        if (key instanceof EffectType) {
            int slot = this.slotOf(((EffectType)key).ordinal());
            return slot < 0 ? -1.0f : (float)(slot / this.columns()) * (this.tileH() + 6.0f);
        }
        return -1.0f;
    }

    @Override
    public float revealHeight(Object key) {
        return this.tileH();
    }

    @Override
    public int searchVersion() {
        return 0;
    }
}


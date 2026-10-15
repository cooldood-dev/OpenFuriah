/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.LicenseLock;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.ToggleWidget;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

final class TrailCardsWidget
extends Widget
implements SearchList {
    private static final float GAP = 6.0f;
    private static final float TILE_W = 126.0f;
    private static final float RADIUS = 7.0f;
    private static final int DIMMED = -6645086;
    private final TrailsModule module;
    private final TrailStyle[] values = TrailStyle.values();
    private final float[] hover = new float[this.values.length];
    private final float[] knob = new float[this.values.length];
    private final int[] cells = new int[this.values.length];
    private final List<TrailStyle> onScreen = new ArrayList<TrailStyle>();
    private final float[] uv = new float[4];
    private float selX = -1.0f;
    private float selY = -1.0f;
    private float combineShown = -1.0f;
    private int[] shown;
    private long refusedAt;

    TrailCardsWidget(TrailsModule module) {
        this.module = module;
        for (int i = 0; i < this.knob.length; ++i) {
            this.knob[i] = -1.0f;
        }
    }

    private int columns() {
        if (Density.dense()) {
            return this.w >= 420.0f ? 4 : (this.w >= 280.0f ? 3 : 2);
        }
        float min = 126.0f * Density.cardScale();
        int most = Density.compact() ? 4 : 3;
        return Math.max(2, Math.min(most, (int)((this.w + 6.0f) / (min + 6.0f))));
    }

    private float tileW() {
        int cols = this.columns();
        return (this.w - 6.0f * (float)(cols - 1)) / (float)cols;
    }

    private float tileH() {
        return Density.dense() ? Density.textCardH(44.0f) : (float)Math.round(this.tileW() * (Density.compact() ? 0.6f : 0.66f));
    }

    private static float thumbH() {
        return Density.textCardH(44.0f) - 4.0f;
    }

    private static float thumbW() {
        return Math.round(TrailCardsWidget.thumbH() * 1.8f);
    }

    private static float switchW() {
        return Density.compact() ? 20.0f : 24.0f;
    }

    private static float switchH() {
        return Density.compact() ? 11.0f : 13.0f;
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
        return this.module.style.isVisible();
    }

    private float tileX(int slot) {
        return this.x + (float)(slot % this.columns()) * (this.tileW() + 6.0f);
    }

    private float tileY(int slot) {
        return this.y + (float)(slot / this.columns()) * (this.tileH() + 6.0f);
    }

    private float switchX(int slot) {
        return this.tileX(slot) + this.tileW() - (Density.dense() ? 6.0f : 7.0f) - TrailCardsWidget.switchW();
    }

    private float switchY(int slot) {
        return Density.dense() ? this.tileY(slot) + (this.tileH() - TrailCardsWidget.switchH()) / 2.0f : this.tileY(slot) + 7.0f;
    }

    private boolean onSwitch(int slot, float mx, float my) {
        if (!this.module.combine.get()) {
            return false;
        }
        float sx = this.switchX(slot);
        float sy = this.switchY(slot);
        return mx >= sx - 4.0f && mx < sx + TrailCardsWidget.switchW() + 4.0f && my >= sy - 4.0f && my < sy + TrailCardsWidget.switchH() + 4.0f;
    }

    private boolean runs(TrailStyle t) {
        return this.module.combine.get() ? this.module.getStyle((TrailStyle)t).on.get() : this.module.style.get() == t;
    }

    private static boolean isNew(TrailStyle t) {
        return t.isNew() && !MenuMemory.seen("card.trails." + t.name());
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        int atlas;
        boolean dense = Density.dense();
        float tw = this.tileW();
        float th = this.tileH();
        boolean combine = this.module.combine.get();
        TrailStyle pickedStyle = this.module.style.get();
        if (pickedStyle.isNew()) {
            MenuMemory.markSeen("card.trails." + pickedStyle.name());
        }
        this.combineShown = this.combineShown < 0.0f ? (combine ? 1.0f : 0.0f) : Easing.approach(this.combineShown, combine ? 1.0f : 0.0f, 14.0f, dt);
        int selectedSlot = this.slotOf(this.module.style.getIndex());
        if (selectedSlot >= 0) {
            float targetX = this.tileX(selectedSlot);
            float targetY = this.tileY(selectedSlot) - this.y;
            this.selX = this.selX < 0.0f ? targetX : Easing.approach(this.selX, targetX, 18.0f, dt);
            this.selY = this.selY < 0.0f ? targetY : Easing.approach(this.selY, targetY, 18.0f, dt);
        }
        float iw = dense ? TrailCardsWidget.thumbW() : tw;
        float ih = dense ? TrailCardsWidget.thumbH() : th;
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
        int picked = this.module.style.getIndex();
        for (int s = 0; s < this.count(); ++s) {
            int tint;
            int i = this.valueAt(s);
            TrailStyle t = this.values[i];
            TrailStyleBase st = this.module.getStyle(t);
            float tx = this.tileX(s);
            float ty = this.tileY(s);
            boolean over = mx >= tx && mx < tx + tw && my >= ty && my < ty + th;
            this.hover[i] = Easing.approach(this.hover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            boolean runs = this.runs(t);
            this.knob[i] = this.knob[i] < 0.0f ? (st.on.get() ? 1.0f : 0.0f) : Easing.approach(this.knob[i], st.on.get() ? 1.0f : 0.0f, 18.0f, dt);
            int n = tint = !this.module.combine.get() || runs ? -1 : -6645086;
            if (atlas > 0 && this.cells[i] >= 0) {
                this.module.previews().cellUv(this.cells[i], this.uv);
                Ui.roundedImage(atlas, tx, ty, tw, th, 7.0f, this.uv[0], this.uv[1], this.uv[2], this.uv[3], tint);
            } else if (LicenseLock.previewsWait()) {
                LicenseLock.placeholder(tx, ty, tw, th, 7.0f);
            } else {
                Ui.gradientV(tx, ty, tw, th, 7.0f, -15723493, -15065305);
            }
            if (this.hover[i] > 0.01f) {
                Ui.roundRect(tx, ty, tw, th, 7.0f, ColorUtil.withAlpha(-1, 0.07f * this.hover[i]));
            }
            String tag = t.tag();
            float ts = compact ? 5.4f : 6.0f;
            float pw = Ui.widthBold(tag, ts) + 8.0f;
            float ph = compact ? 9.5f : 11.0f;
            Ui.roundRect(tx + 6.0f, ty + 6.0f, pw, ph, ph / 2.0f, -1728053248);
            Ui.textMiddle(tag, tx + 10.0f, ty + 6.0f + ph / 2.0f, ts, i == picked ? -1 : -788529153, true);
            if (TrailCardsWidget.isNew(t)) {
                float nw = Ui.widthBold("NEW", ts) + 8.0f;
                float nx = tx + 6.0f + pw + 4.0f;
                Ui.roundRect(nx, ty + 6.0f, nw, ph, ph / 2.0f, ColorUtil.withAlpha(accent, 0.92f));
                Ui.textMiddle("NEW", nx + 4.0f, ty + 6.0f + ph / 2.0f, ts, -1, true);
            }
            float shadeTop = ty + th * 0.48f;
            Ui.gradientV(tx, shadeTop, tw, ty + th - shadeTop, 7.0f, 0, -805306368);
            int dot = st.color.getDisplayColor() | 0xFF000000;
            float ns = compact ? 7.8f : 9.2f;
            float ds = 7.0f;
            float nameY = compact ? ty + th - ns - 5.0f : ty + th - ns - ds - 8.0f;
            float dx = tx + 9.0f;
            float dy = nameY + ns / 2.0f + 0.5f;
            if (runs) {
                Ui.glow(dx, dy, 14.0f, ColorUtil.withAlpha(dot, 0.55f));
            }
            Ui.circle(dx, dy, compact ? 2.4f : 2.8f, runs ? dot : ColorUtil.withAlpha(dot, 0.5f));
            int nameColor = i == picked ? -1 : (runs ? ColorUtil.lerp(-1907990, -1, this.hover[i]) : -4934466);
            Ui.textBold(Ui.ellipsize(t.displayName(), ns, tw - 24.0f, true), tx + 16.0f, nameY, ns, nameColor);
            if (!compact) {
                Ui.text(Ui.ellipsize(t.description(), ds, tw - 14.0f, false), tx + 7.0f, ty + th - ds - 5.0f, ds, i == picked ? -419430401 : -1325400065);
            }
            if (this.combineShown > 0.01f) {
                float sw = TrailCardsWidget.switchW();
                float sh = TrailCardsWidget.switchH();
                float sx = this.switchX(s);
                float sy = this.switchY(s);
                Ui.pushAlpha(this.combineShown);
                Ui.roundRect(sx - 3.0f, sy - 3.0f, sw + 6.0f, sh + 6.0f, (sh + 6.0f) / 2.0f, -1946157056);
                ToggleWidget.drawSwitch(sx, sy, sw, sh, this.knob[i], dot);
                Ui.popAlpha();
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
        int picked = this.module.style.getIndex();
        boolean combine = this.module.combine.get();
        float pw = TrailCardsWidget.thumbW();
        float ph = TrailCardsWidget.thumbH();
        for (int s = 0; s < this.count(); ++s) {
            float room;
            int i = this.valueAt(s);
            TrailStyle t = this.values[i];
            TrailStyleBase st = this.module.getStyle(t);
            float cx = this.tileX(s);
            float cy = this.tileY(s);
            boolean runs = this.runs(t);
            this.knob[i] = this.knob[i] < 0.0f ? (st.on.get() ? 1.0f : 0.0f) : Easing.approach(this.knob[i], st.on.get() ? 1.0f : 0.0f, 18.0f, dt);
            float px = cx + 3.0f;
            float py = cy + 2.0f;
            if (atlas > 0 && this.cells[i] >= 0) {
                this.module.previews().cellUv(this.cells[i], this.uv);
                Ui.roundedImage(atlas, px, py, pw, ph, 3.0f, this.uv[0], this.uv[1], this.uv[2], this.uv[3], !combine || runs ? -1 : -6645086);
            } else if (LicenseLock.previewsWait()) {
                LicenseLock.placeholder(px, py, pw, ph, 3.0f);
            } else {
                Ui.roundRect(px, py, pw, ph, 3.0f, -15723493);
            }
            int dot = st.color.getDisplayColor() | 0xFF000000;
            float sw = TrailCardsWidget.switchW();
            float sh = TrailCardsWidget.switchH();
            float sx = this.switchX(s);
            float sy = this.switchY(s);
            float dx = px + pw + 6.0f;
            float dy = cy + th / 2.0f;
            Ui.circle(dx, dy, 2.4f, runs ? dot : ColorUtil.withAlpha(dot, 0.45f));
            float right = combine ? sx - 5.0f : cx + tw - 6.0f;
            float ts = 5.6f;
            float tagW = Ui.widthBold(t.tag(), ts);
            Ui.textMiddle(t.tag(), right - tagW, dy, ts, Theme.TEXT_MUTED, true);
            if (combine) {
                ToggleWidget.drawSwitch(sx, sy, sw, sh, this.knob[i], dot);
            }
            float textX = dx + 5.0f;
            float ns = 7.8f;
            float nts = 5.4f;
            float nw = Ui.widthBold("NEW", nts) + 6.0f;
            float nh = 9.0f;
            if (TrailCardsWidget.isNew(t) && right - tagW - nw - 5.0f - 6.0f - textX >= Ui.widthBold("Ww\u2026", ns)) {
                float nx = right - tagW - 5.0f - nw;
                Ui.roundRect(nx, dy - nh / 2.0f, nw, nh, nh / 2.0f, ColorUtil.withAlpha(accent, 0.92f));
                Ui.textMiddle("NEW", nx + 3.0f, dy, nts, -1, true);
                tagW += nw + 5.0f;
            }
            if (!((room = right - tagW - 6.0f - textX) >= Ui.widthBold("\u2026", ns))) continue;
            Ui.textBold(Ui.ellipsize(t.displayName(), ns, room, true), textX, dy - ns / 2.0f - 0.5f, ns, i == picked ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.3f + 0.7f * this.hover[i]));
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
            if (this.onSwitch(s, mx, my)) {
                boolean was = this.module.getStyle((TrailStyle)this.values[i]).on.get();
                if (this.module.togglePill(this.values[i])) {
                    ModSounds.toggle(!was);
                } else {
                    this.refusedAt = ClientClock.millis();
                    ModSounds.gui(Sfx.ERROR);
                }
            } else {
                this.module.style.setIndex(i);
                ModSounds.gui(Sfx.SELECT);
            }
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
            TrailStyle t = this.values[i];
            float cx = this.tileX(s);
            float cy = this.tileY(s);
            if (!(mx >= cx) || !(mx < cx + tw) || !(my >= cy) || !(my < cy + th)) continue;
            if (this.onSwitch(s, mx, my)) {
                boolean on = this.module.getStyle((TrailStyle)t).on.get();
                if (this.refusedAt != 0L && ClientClock.millis() - this.refusedAt < 2500L) {
                    return on ? "At least one style runs: switch another one on first" : "Up to 3 styles at once: switch one off first";
                }
                return on ? "Stop " + t.displayName() + " (the others go on)" : "Run " + t.displayName() + " with the others (up to " + 3 + " at once)";
            }
            String type = t.isPath() ? "Path: one shape along your path" : "Emitter: drops pieces along the way";
            return t.description() + ". " + type + ". Click for its settings.";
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
        if (key instanceof TrailStyle) {
            int slot = this.slotOf(((TrailStyle)key).ordinal());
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


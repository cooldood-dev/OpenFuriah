/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.sky;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.LicenseLock;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.module.sky.SkyStyleSetting;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.Arrays;
import java.util.Set;

final class SkyCardsWidget
extends Widget
implements SearchList {
    private static final float GAP = 6.0f;
    private static final float MIN_TILE_W = 120.0f;
    private static final float ASPECT = 0.42f;
    private static final float RADIUS = 7.0f;
    private static final float NAME_SIZE = 8.6f;
    private static final float DESC_SIZE = 6.6f;
    private final SkyModule module;
    private final SkyStyleSetting setting;
    private final SkyStyle[] values = SkyStyle.values();
    private final float[] tileHover = new float[this.values.length];
    private float selX = -1.0f;
    private float selY = -1.0f;
    private int[] shown;

    SkyCardsWidget(SkyModule module, SkyStyleSetting setting) {
        this.module = module;
        this.setting = setting;
    }

    private int columns() {
        float min = 120.0f * Density.cardScale();
        int most = Density.dense() ? 6 : (Density.compact() ? 5 : 4);
        return Math.max(2, Math.min(most, (int)((this.w + 6.0f) / (min + 6.0f))));
    }

    private static boolean showsDescription() {
        return !Density.dense();
    }

    private static float nameSize() {
        return Density.dense() ? 6.8f : (Density.compact() ? 7.6f : 8.6f);
    }

    private float tileW() {
        int cols = this.columns();
        return (this.w - 6.0f * (float)(cols - 1)) / (float)cols;
    }

    private float tileH() {
        return Math.round(this.tileW() * 0.42f);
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

    private float tileX(int slot) {
        return this.x + (float)(slot % this.columns()) * (this.tileW() + 6.0f);
    }

    private float tileY(int slot) {
        return this.y + (float)(slot / this.columns()) * (this.tileH() + 6.0f);
    }

    private int slotAt(float mx, float my) {
        float tw = this.tileW();
        float th = this.tileH();
        for (int s = 0; s < this.count(); ++s) {
            float tx = this.tileX(s);
            float ty = this.tileY(s);
            if (!(mx >= tx) || !(mx < tx + tw) || !(my >= ty) || !(my < ty + th)) continue;
            return s;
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
        return this.setting.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        boolean wait;
        int atlas;
        int cols = this.columns();
        float tw = this.tileW();
        float th = this.tileH();
        int selectedSlot = this.slotOf(this.setting.getIndex());
        if (selectedSlot >= 0) {
            float targetX = this.x + (float)(selectedSlot % cols) * (tw + 6.0f);
            float targetY = (float)(selectedSlot / cols) * (th + 6.0f);
            this.selX = this.selX < 0.0f ? targetX : Easing.approach(this.selX, targetX, 18.0f, dt);
            this.selY = this.selY < 0.0f ? targetY : Easing.approach(this.selY, targetY, 18.0f, dt);
        }
        int n = atlas = (wait = LicenseLock.previewsWait()) ? 0 : this.module.drawCardViews(Math.max(8, Math.round(tw * Ui.px)), Math.max(8, Math.round(th * Ui.px)));
        if (selectedSlot >= 0) {
            Ui.glow(this.selX + tw / 2.0f, this.y + this.selY + th / 2.0f, tw * 1.35f, ColorUtil.withAlpha(accent, 0.24f));
        }
        SkyStyle hovered = null;
        int selected = this.setting.getIndex();
        for (int s = 0; s < this.count(); ++s) {
            int i = this.valueAt(s);
            SkyStyle sky = this.values[i];
            float tx = this.tileX(s);
            float ty = this.tileY(s);
            boolean over = mx >= tx && mx < tx + tw && my >= ty && my < ty + th;
            boolean usable = this.module.isUsable(sky);
            if (over && usable) {
                hovered = sky;
            }
            this.tileHover[i] = Easing.approach(this.tileHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            boolean isSelected = i == selected;
            Ui.pushAlpha(usable ? 1.0f : 0.4f);
            if (atlas > 0) {
                float[] uv = this.module.cardViewUv(sky);
                Ui.roundedImage(atlas, tx, ty, tw, th, 7.0f, uv[0], uv[1], uv[2], uv[3], -1);
            } else if (wait) {
                LicenseLock.placeholder(tx, ty, tw, th, 7.0f);
            } else {
                Ui.gradientH(tx, ty, tw, th, 7.0f, ColorUtil.shade(sky.colorA, 0.35f), ColorUtil.shade(sky.colorB, 0.35f));
            }
            if (this.tileHover[i] > 0.01f) {
                Ui.roundRect(tx, ty, tw, th, 7.0f, ColorUtil.withAlpha(-1, 0.07f * this.tileHover[i]));
            }
            float shadeTop = ty + th * 0.28f;
            Ui.gradientV(tx, shadeTop, tw, ty + th - shadeTop, 7.0f, 0, -671088640);
            int nameColor = isSelected ? -1 : ColorUtil.lerp(-1907990, -1, this.tileHover[i]);
            float ns = SkyCardsWidget.nameSize();
            if (SkyCardsWidget.showsDescription()) {
                Ui.textBold(Ui.ellipsize(sky.displayName(), ns, tw - 12.0f, true), tx + 6.0f, ty + th - ns - 6.6f - 8.0f, ns, nameColor);
                Ui.text(Ui.ellipsize(sky.description(), 6.6f, tw - 12.0f, false), tx + 6.0f, ty + th - 6.6f - 5.0f, 6.6f, isSelected ? -419430401 : -1191182337);
            } else {
                Ui.textBold(Ui.ellipsize(sky.displayName(), ns, tw - 8.0f, true), tx + 4.0f, ty + th - ns - 4.0f, ns, nameColor);
            }
            String tag = sky.tag();
            if (tag != null) {
                float pw = Ui.widthBold(tag, 5.6f) + 7.0f;
                float px = tx + tw - pw - 4.0f;
                Ui.roundRect(px, ty + 4.0f, pw, 9.5f, 4.75f, isSelected ? accent | 0xFF000000 : -1342177280);
                Ui.textMiddle(tag, px + 3.5f, ty + 8.75f, 5.6f, -1, true);
            }
            if (this.module.isModified(sky)) {
                Ui.circle(tx + 8.5f, ty + 8.5f, 3.6f, -1342177280);
                Ui.circle(tx + 8.5f, ty + 8.5f, 2.4f, ColorUtil.lerp(accent, -1, 0.15f) | 0xFF000000);
            }
            Ui.outline(tx, ty, tw, th, 7.0f, 0.8f, isSelected ? 0 : 0x24FFFFFF);
            Ui.popAlpha();
        }
        this.module.onOptionHover(this.setting, hovered);
        if (selectedSlot >= 0) {
            Ui.accentOutline(this.selX - 1.5f, this.y + this.selY - 1.5f, tw + 3.0f, th + 3.0f, 8.5f, 1.4f, accent);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        int s = this.slotAt(mx, my);
        if (s >= 0) {
            if (this.module.isUsable(this.values[this.valueAt(s)])) {
                this.setting.setIndex(this.valueAt(s));
                ModSounds.gui(Sfx.SELECT);
            } else {
                ModSounds.gui(Sfx.ERROR);
            }
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        String changed;
        if (!this.contains(mx, my)) {
            return null;
        }
        int s = this.slotAt(mx, my);
        if (s < 0) {
            return null;
        }
        SkyStyle sky = this.values[this.valueAt(s)];
        String why = this.module.unusableReason(sky);
        if (why != null) {
            return sky.displayName() + ": " + why;
        }
        String full = !SkyCardsWidget.showsDescription() || Ui.width(sky.description(), 6.6f) > this.tileW() - 12.0f ? sky.description() : null;
        String string = changed = this.module.isModified(sky) ? "Its settings differ from its defaults" : null;
        if (sky.isDynamic()) {
            return (full != null ? full + ". " : "") + (sky.tag() != null ? "New: its" : "Its") + " own options show under the skies once it is picked" + (changed != null ? ". " + changed : "");
        }
        return full != null && changed != null ? full + ". " + changed : (full != null ? full : changed);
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


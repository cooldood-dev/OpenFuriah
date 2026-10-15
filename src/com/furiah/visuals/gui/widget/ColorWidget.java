/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.MenuIcons;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.ColorPopover;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.gui.widget.Segmented;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SettingDefaults;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.Locale;
import net.minecraft.client.gui.GuiScreen;

public final class ColorWidget
extends Widget {
    public static Runnable globalEditor;
    private static final float ROW = 26.0f;
    private static final float PICKER_H = 92.0f;
    private static final float STRIP_W = 11.0f;
    private static final float GAP = 8.0f;
    private static final float SLIDER_H = 26.0f;
    private static final int DRAG_NONE = 0;
    private static final int DRAG_SV = 1;
    private static final int DRAG_HUE = 2;
    private static final int DRAG_ALPHA = 3;
    private static final int DRAG_SLIDER = 4;
    private static final int S_SCROLL = 0;
    private static final int S_SPEED = 1;
    private static final int S_SPREAD = 2;
    private static final int S_SAT = 3;
    private static final int S_BRIGHT = 4;
    private final ColorSetting setting;
    private final ColorSetting.Mode[] modes;
    private final String[] modeLabels;
    private final Segmented modeControl = new Segmented();
    private boolean expanded;
    private boolean alwaysExpanded;
    private float expand;
    private int editing;
    private float hue;
    private float sat;
    private float val;
    private float alpha = 1.0f;
    private int synced;
    private boolean hasSync;
    private int drag;
    private int dragSlider;
    private boolean hexFocused;
    private String hexText = "";
    private float caret;
    private float linkHover;
    private boolean inPopover;
    private static final float MODE_W = 11.0f;
    private static final float ICON_W = 11.0f;
    private float rowModeX;
    private float rowSwatchX;
    private float rowSwatchW;
    private float rowSwatchBX;
    private float rowHexX;
    private float rowHexW;
    private float rowStarX;
    private float rowResetX;
    private float rowCh;

    public ColorWidget(ColorSetting setting) {
        this.setting = setting;
        ColorSetting.Mode[] all = ColorSetting.Mode.values();
        int n = setting.allowsGlobal() ? all.length : all.length - 1;
        this.modes = new ColorSetting.Mode[n];
        int k = 0;
        for (ColorSetting.Mode m : all) {
            if (m == ColorSetting.Mode.GLOBAL && !setting.allowsGlobal()) continue;
            this.modes[k++] = m;
        }
        this.modeLabels = new String[n];
        for (int i = 0; i < n; ++i) {
            this.modeLabels[i] = ModeSetting.displayName(this.modes[i]);
        }
    }

    public void setExpanded(boolean expanded) {
        if (this.compactRow()) {
            if (expanded) {
                this.openPopover(0);
            }
            return;
        }
        this.expanded = expanded;
    }

    public ColorWidget alwaysExpanded() {
        this.alwaysExpanded = true;
        this.expanded = true;
        this.expand = 1.0f;
        return this;
    }

    public ColorWidget inPopover() {
        this.inPopover = true;
        return this;
    }

    public void editSlot(int slot) {
        this.editing = slot == 1 && this.gradient() ? 1 : 0;
        this.hasSync = false;
    }

    public void applyColor(int color) {
        if (this.editing == 1 && this.gradient()) {
            this.setting.setColorB(color);
        } else {
            this.setting.setColorA(color);
        }
        this.hasSync = false;
    }

    private boolean compactRow() {
        return Density.compact() && !this.alwaysExpanded && !this.inPopover;
    }

    public ColorSetting getSetting() {
        return this.setting;
    }

    private ColorSetting.Mode mode() {
        return this.setting.getMode();
    }

    private boolean gradient() {
        return this.mode() == ColorSetting.Mode.GRADIENT;
    }

    private boolean chroma() {
        return this.mode() == ColorSetting.Mode.CHROMA;
    }

    private boolean onGlobal() {
        return this.mode() == ColorSetting.Mode.GLOBAL;
    }

    private float expandedHeight() {
        float h = 34.0f;
        if (this.onGlobal()) {
            return h + 34.0f + 6.0f;
        }
        if (this.gradient()) {
            h += 28.0f;
        }
        h += 126.0f;
        if (this.gradient()) {
            h += 26.0f;
        } else if (this.chroma()) {
            h += 52.0f;
        }
        return h + 4.0f;
    }

    @Override
    public float height() {
        if (this.compactRow()) {
            return Density.row();
        }
        return 26.0f + this.expand * this.expandedHeight();
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private float modeY() {
        return this.y + 26.0f + 6.0f;
    }

    private float chipsY() {
        return this.modeY() + 28.0f;
    }

    private float pickerY() {
        return this.gradient() ? this.chipsY() + 28.0f : this.modeY() + 28.0f;
    }

    private float svW() {
        return this.w - 38.0f;
    }

    private float hueX() {
        return this.x + this.svW() + 8.0f;
    }

    private float alphaX() {
        return this.hueX() + 11.0f + 8.0f;
    }

    private float bottomY() {
        return this.pickerY() + 92.0f + 8.0f;
    }

    private float slidersY() {
        return this.bottomY() + 18.0f + 8.0f;
    }

    private void sync() {
        int c;
        int n = c = this.editing == 0 ? this.setting.getColorA() : this.setting.getColorB();
        if (this.hasSync && c == this.synced) {
            return;
        }
        float[] hsv = ColorUtil.toHsv(c, new float[3]);
        if (hsv[1] > 0.001f && hsv[2] > 0.001f) {
            this.hue = hsv[0];
        }
        this.sat = hsv[1];
        this.val = hsv[2];
        this.alpha = (float)ColorUtil.alpha(c) / 255.0f;
        this.synced = c;
        this.hasSync = true;
    }

    private void apply() {
        int c;
        this.synced = c = ColorUtil.withAlpha(ColorUtil.hsv(this.hue, this.sat, this.val), this.alpha);
        if (this.editing == 0) {
            this.setting.setColorA(c);
        } else {
            this.setting.setColorB(c);
        }
    }

    private int current() {
        return ColorUtil.withAlpha(ColorUtil.hsv(this.hue, this.sat, this.val), this.alpha);
    }

    private int modeIndex() {
        for (int i = 0; i < this.modes.length; ++i) {
            if (this.modes[i] != this.mode()) continue;
            return i;
        }
        return 0;
    }

    private void layoutRow() {
        float ch;
        this.rowCh = ch = Density.control();
        float right = this.x + this.w;
        this.rowResetX = right - 11.0f;
        right = this.rowResetX - 3.0f;
        boolean staticColor = this.mode() == ColorSetting.Mode.STATIC;
        float f = this.rowStarX = staticColor ? right - 11.0f : -1.0f;
        if (staticColor) {
            right = this.rowStarX - 3.0f;
        }
        float small = Density.small();
        float f2 = this.rowHexW = staticColor || this.gradient() || this.chroma() ? Ui.width("#FFFFFF", small) + 2.0f : 0.0f;
        if (this.gradient() || this.chroma()) {
            this.rowHexW = Ui.width("9.99\u00d7", small) + 2.0f;
        } else if (this.onGlobal()) {
            this.rowHexW = Ui.width("Global", small) + 2.0f;
        }
        this.rowHexX = right - this.rowHexW;
        right = this.rowHexX - 5.0f;
        if (this.gradient()) {
            this.rowSwatchW = ch * 1.15f;
            this.rowSwatchBX = right - this.rowSwatchW;
            this.rowSwatchX = this.rowSwatchBX - 9.0f - this.rowSwatchW;
            right = this.rowSwatchX - 5.0f;
        } else {
            this.rowSwatchW = Math.max(18.0f, ch * 1.7f);
            this.rowSwatchX = right - this.rowSwatchW;
            this.rowSwatchBX = -1.0f;
            right = this.rowSwatchX - 5.0f;
        }
        this.rowModeX = right - (float)this.modes.length * 11.0f;
    }

    private void renderRow(float mx, float my, float dt, int accent) {
        boolean overReset;
        this.layoutRow();
        float rh = Density.row();
        float cy = this.y + rh / 2.0f;
        float ch = this.rowCh;
        boolean overRow = mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + rh;
        this.animateHover(overRow, dt);
        if (this.hover > 0.01f) {
            Ui.roundRect(this.x - 4.0f, this.y, this.w + 8.0f, rh, 5.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, this.hover * 0.8f));
        }
        float ts = Density.text();
        Ui.textMiddle(Ui.ellipsize(this.setting.getLabel(), ts, this.rowModeX - this.x - 6.0f, false), this.x, cy, ts, Theme.TEXT, false);
        int current = this.modeIndex();
        for (int i = 0; i < this.modes.length; ++i) {
            boolean over;
            float bx = this.rowModeX + (float)i * 11.0f;
            boolean sel = i == current;
            boolean bl = over = mx >= bx && mx < bx + 11.0f && my >= cy - ch / 2.0f && my < cy + ch / 2.0f;
            if (sel) {
                Ui.roundRect(bx + 0.5f, cy - ch / 2.0f, 10.0f, ch, 3.5f, Theme.ACCENT_SOFT);
            } else if (over) {
                Ui.roundRect(bx + 0.5f, cy - ch / 2.0f, 10.0f, ch, 3.5f, Theme.SURFACE_HOVER);
            }
            ColorWidget.modeGlyph(this.modes[i], bx + 5.5f, cy, sel ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_MUTED, Theme.TEXT, over ? 0.7f : 0.0f), accent);
        }
        float sy = cy - ch / 2.0f;
        if (this.gradient()) {
            ColorWidget.smallSwatch(this.setting.getColorA(), this.rowSwatchX, sy, this.rowSwatchW, ch);
            for (int k = 0; k <= 4; ++k) {
                float f = (float)k / 4.0f;
                Ui.circle(this.rowSwatchX + this.rowSwatchW + 2.0f + f * 5.0f, cy, 0.55f, Theme.TEXT_MUTED);
            }
            Ui.circle(this.rowSwatchX + this.rowSwatchW + 6.0f, cy - 1.2f, 0.55f, Theme.TEXT_MUTED);
            Ui.circle(this.rowSwatchX + this.rowSwatchW + 6.0f, cy + 1.2f, 0.55f, Theme.TEXT_MUTED);
            ColorWidget.smallSwatch(this.setting.getColorB(), this.rowSwatchBX, sy, this.rowSwatchW, ch);
        } else {
            ColorWidget.drawSwatch(this.setting, this.rowSwatchX, sy, this.rowSwatchW, ch);
        }
        String side = this.gradient() ? (this.setting.getScrollSpeed() <= 0.0 ? "still" : String.format(Locale.ROOT, "%.2f\u00d7", this.setting.getScrollSpeed())) : (this.chroma() ? String.format(Locale.ROOT, "%.2f\u00d7", this.setting.getChromaSpeed()) : (this.onGlobal() ? "Global" : ColorUtil.toHex(this.setting.getColorA())));
        float small = Density.small();
        Ui.textMiddle(Ui.ellipsize(side, small, this.rowHexW + 4.0f, false), this.rowHexX, cy, small, Theme.TEXT_DIM, false);
        if (this.rowStarX >= 0.0f) {
            boolean over;
            boolean fav = MenuPrefs.isFavorite(this.setting.getColorA());
            boolean bl = over = mx >= this.rowStarX && mx < this.rowStarX + 11.0f && my >= this.y && my < this.y + rh;
            ColorWidget.star(this.rowStarX + 5.5f, cy, 3.6f, fav ? accent : ColorUtil.lerp(Theme.TEXT_MUTED, Theme.TEXT, over ? 0.8f : 0.0f), fav);
        }
        boolean changed = !SettingDefaults.isDefault(this.setting);
        boolean bl = overReset = mx >= this.rowResetX && mx < this.rowResetX + 11.0f && my >= this.y && my < this.y + rh;
        ColorWidget.resetGlyph(this.rowResetX + 5.5f, cy, 3.4f, changed ? ColorUtil.lerp(Theme.TEXT_DIM, accent, overReset ? 1.0f : 0.0f) : ColorUtil.withAlpha(Theme.TEXT_MUTED, 0.5f));
    }

    private static void smallSwatch(int c, float sx, float sy, float sw, float sh) {
        if (c >>> 24 < 255) {
            Ui.checker(sx, sy, sw, sh, 3.5f, 3.0f);
        }
        Ui.roundRect(sx, sy, sw, sh, 3.5f, c);
        Ui.outline(sx, sy, sw, sh, 3.5f, 0.8f, Theme.OUTLINE_HOVER);
    }

    private static void modeGlyph(ColorSetting.Mode m, float cx, float cy, int color, int accent) {
        switch (m) {
            case GLOBAL: {
                Ui.outline(cx - 3.2f, cy - 3.2f, 6.4f, 6.4f, 3.2f, 0.8f, color);
                Ui.rect(cx - 3.2f, cy - 0.3f, 6.4f, 0.6f, color);
                Ui.outline(cx - 1.3f, cy - 3.2f, 2.6f, 6.4f, 1.3f, 0.6f, color);
                break;
            }
            case STATIC: {
                Ui.roundRect(cx - 2.8f, cy - 2.8f, 5.6f, 5.6f, 1.4f, color);
                break;
            }
            case GRADIENT: {
                Ui.gradientH(cx - 3.4f, cy - 2.4f, 6.8f, 4.8f, 1.4f, color, ColorUtil.withAlpha(color, 0.25f));
                break;
            }
            default: {
                Ui.hueStrip(cx - 3.4f, cy - 2.4f, 6.8f, 4.8f, 1.4f, false);
            }
        }
    }

    public static void star(float cx, float cy, float r, int color, boolean filled) {
        int i;
        float[] px = new float[10];
        float[] py = new float[10];
        for (i = 0; i < 10; ++i) {
            double a = -1.5707963267948966 + (double)i * Math.PI / 5.0;
            float rr = i % 2 == 0 ? r : r * 0.45f;
            px[i] = cx + (float)Math.cos(a) * rr;
            py[i] = cy + (float)Math.sin(a) * rr;
        }
        for (i = 0; i < 10; ++i) {
            int j = (i + 1) % 10;
            Ui.line(px[i], py[i], px[j], py[j], 0.8f, true, color);
        }
        if (filled) {
            Ui.circle(cx, cy + 0.2f, r * 0.5f, color);
            for (i = 0; i < 10; i += 2) {
                Ui.line(cx, cy + 0.2f, px[i], py[i], r * 0.42f, true, color);
            }
        }
    }

    public static void resetGlyph(float cx, float cy, float r, int color) {
        MenuIcons.reset(cx, cy, r, color);
    }

    private void openPopover(int slot) {
        Popovers.open(new ColorPopover(this.setting, slot), this.x, this.y, this.w, Density.row());
    }

    private boolean rowMouseDown(float mx, float my, int button) {
        float rh = Density.row();
        if (!(mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + rh)) {
            return false;
        }
        if (button != 0) {
            return true;
        }
        float ch = this.rowCh;
        float cy = this.y + rh / 2.0f;
        for (int i = 0; i < this.modes.length; ++i) {
            float bx = this.rowModeX + (float)i * 11.0f;
            if (!(mx >= bx) || !(mx < bx + 11.0f) || !(my >= cy - ch / 2.0f - 2.0f) || !(my < cy + ch / 2.0f + 2.0f)) continue;
            if (this.modes[i] != this.mode()) {
                this.setting.setMode(this.modes[i]);
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        if (this.rowStarX >= 0.0f && mx >= this.rowStarX && mx < this.rowStarX + 11.0f) {
            MenuPrefs.toggleFavorite(this.setting.getColorA());
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (mx >= this.rowResetX && mx < this.rowResetX + 11.0f) {
            if (!SettingDefaults.isDefault(this.setting)) {
                this.setting.reset();
                this.hasSync = false;
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        if (this.onGlobal() && mx >= this.rowSwatchX && globalEditor != null) {
            globalEditor.run();
            return true;
        }
        int slot = this.rowSwatchBX >= 0.0f && mx >= this.rowSwatchBX - 2.0f && mx < this.rowSwatchBX + this.rowSwatchW + 2.0f ? 1 : 0;
        ModSounds.gui(Sfx.DROPDOWN);
        this.openPopover(slot);
        return true;
    }

    private String rowTooltip(float mx, float my) {
        float rh = Density.row();
        float ch = this.rowCh;
        float cy = this.y + rh / 2.0f;
        if (!(mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + rh)) {
            return null;
        }
        for (int i = 0; i < this.modes.length; ++i) {
            float bx = this.rowModeX + (float)i * 11.0f;
            if (!(mx >= bx) || !(mx < bx + 11.0f) || !(my >= cy - ch / 2.0f - 2.0f) || !(my < cy + ch / 2.0f + 2.0f)) continue;
            return this.modeLabels[i] + ": " + this.modes[i].description();
        }
        if (this.rowStarX >= 0.0f && mx >= this.rowStarX && mx < this.rowStarX + 11.0f) {
            return MenuPrefs.isFavorite(this.setting.getColorA()) ? "A favorite (click to remove it)" : "Add to your favorite colors (at the top of every color picker)";
        }
        if (mx >= this.rowResetX && mx < this.rowResetX + 11.0f) {
            return SettingDefaults.isDefault(this.setting) ? "At its default" : "Back to the default";
        }
        if (this.onGlobal() && mx >= this.rowSwatchX) {
            return "Follows the Global Color (click to edit it on the Settings page)";
        }
        return this.setting.getDescription() + "  (click to pick)";
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        if (!this.gradient() && this.editing == 1) {
            this.editing = 0;
            this.hasSync = false;
        }
        if (this.compactRow()) {
            this.expanded = false;
            this.expand = 0.0f;
            this.renderRow(mx, my, dt, accent);
            return;
        }
        this.sync();
        boolean overRow = mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + 26.0f;
        this.animateHover(overRow, dt);
        this.expand = this.alwaysExpanded ? 1.0f : Easing.approach(this.expand, this.expanded ? 1.0f : 0.0f, 14.0f, dt);
        this.caret += dt;
        if (this.hover > 0.01f && !this.alwaysExpanded) {
            Ui.roundRect(this.x - 6.0f, this.y + 1.0f, this.w + 12.0f, 24.0f, 6.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, this.hover));
        }
        Ui.textMiddle(this.setting.getLabel(), this.x, this.y + 13.0f, 10.0f, Theme.TEXT, false);
        float sw = 36.0f;
        float sh = 15.0f;
        float sx = this.x + this.w - sw;
        float sy = this.y + (26.0f - sh) / 2.0f;
        ColorWidget.drawSwatch(this.setting, sx, sy, sw, sh);
        String label = ModeSetting.displayName(this.mode());
        Ui.textMiddle(label, sx - 8.0f - Ui.width(label, 8.5f), this.y + 13.0f, 8.5f, Theme.TEXT_DIM, false);
        if (this.expand <= 0.01f) {
            return;
        }
        Ui.pushScissor(this.x - 8.0f, this.y + 26.0f, this.w + 16.0f, this.expand * this.expandedHeight());
        Ui.pushAlpha(this.expand);
        this.modeControl.render(this.x, this.modeY(), this.w, 20.0f, this.modeLabels, this.modeIndex(), mx, my, dt, accent);
        if (this.onGlobal()) {
            this.drawGlobalRow(mx, my, dt, accent);
        } else {
            if (this.gradient()) {
                this.drawChips(mx, my, accent);
            }
            this.drawPicker();
            this.drawBottomRow(accent);
            this.drawSliders(accent);
        }
        Ui.popAlpha();
        Ui.popScissor();
    }

    private void drawGlobalRow(float mx, float my, float dt, int accent) {
        String link;
        float lw;
        float lx;
        float gy = this.modeY() + 28.0f;
        ColorSetting g = ColorSetting.getGlobal();
        Ui.surface(this.x, gy, this.w, 34.0f, 8.0f, Theme.SURFACE);
        if (g != null) {
            ColorWidget.drawSwatch(g, this.x + 8.0f, gy + 8.0f, 54.0f, 18.0f);
            Ui.textMiddle("Global Color", this.x + 70.0f, gy + 11.0f, 9.0f, Theme.TEXT, true);
            Ui.textMiddle(ModeSetting.displayName(g.getMode()), this.x + 70.0f, gy + 24.0f, 8.0f, Theme.TEXT_DIM, false);
        }
        boolean over = mx >= (lx = this.x + this.w - 10.0f - (lw = Ui.widthHeavy(link = "Edit global color \u203a", 8.8f))) - 4.0f && mx < this.x + this.w && my >= gy && my < gy + 34.0f;
        this.linkHover = Easing.approach(this.linkHover, over ? 1.0f : 0.0f, 16.0f, dt);
        Ui.textMiddleHeavy(link, lx, gy + 17.0f, 8.8f, this.linkHover > 0.5f ? Theme.ACCENT_HOVER : Theme.ACCENT);
        Ui.rect(lx, gy + 23.0f, lw * this.linkHover, 1.0f, accent | 0xFF000000);
    }

    private void drawPicker() {
        float py = this.pickerY();
        float svw = this.svW();
        Ui.svSquare(this.x, py, svw, 92.0f, 5.0f, this.hue);
        Ui.outline(this.x, py, svw, 92.0f, 5.0f, 0.8f, Theme.OUTLINE);
        float kx = this.x + this.sat * svw;
        float ky = py + (1.0f - this.val) * 92.0f;
        Ui.shadow(kx - 5.0f, ky - 5.0f, 10.0f, 10.0f, 5.0f, 2.0f, 0x70000000);
        Ui.circle(kx, ky, 5.0f, -1);
        Ui.circle(kx, ky, 3.6f, this.current() | 0xFF000000);
        float hx = this.hueX();
        Ui.hueStrip(hx, py, 11.0f, 92.0f, 4.0f, true);
        this.marker(hx, py + this.hue * 92.0f, ColorUtil.hsv(this.hue, 1.0f, 1.0f));
        float ax = this.alphaX();
        Ui.checker(ax, py, 11.0f, 92.0f, 4.0f, 3.5f);
        int opaque = ColorUtil.hsv(this.hue, this.sat, this.val);
        Ui.gradientV(ax, py, 11.0f, 92.0f, 4.0f, opaque | 0xFF000000, opaque & 0xFFFFFF);
        this.marker(ax, py + (1.0f - this.alpha) * 92.0f, this.current());
    }

    private void marker(float sx, float my, int color) {
        Ui.shadow(sx - 1.5f, my - 3.5f, 14.0f, 7.0f, 3.5f, 1.5f, 0x70000000);
        Ui.roundRect(sx - 1.5f, my - 3.5f, 14.0f, 7.0f, 3.5f, -1);
        Ui.roundRect(sx + 0.5f, my - 1.8f, 10.0f, 3.6f, 1.8f, color | 0xFF000000);
    }

    private static void drawSwatch(ColorSetting s, float sx, float sy, float sw, float sh) {
        int c0 = s.getColor(0.0f);
        int c1 = s.getColor(1.0f);
        if (c0 >>> 24 < 255 || c1 >>> 24 < 255) {
            Ui.checker(sx, sy, sw, sh, 4.5f, 3.5f);
        }
        if (s.getEffectiveMode() == ColorSetting.Mode.STATIC) {
            Ui.roundRect(sx, sy, sw, sh, 4.5f, c0);
        } else {
            Ui.gradientH(sx, sy, sw, sh, 4.5f, c0, c1);
        }
        Ui.outline(sx, sy, sw, sh, 4.5f, 0.8f, Theme.OUTLINE_HOVER);
    }

    private void drawChips(float mx, float my, int accent) {
        float cy = this.chipsY();
        for (int i = 0; i < 2; ++i) {
            float cx = this.x + (float)i * 62.0f;
            boolean sel = this.editing == i;
            Ui.roundRect(cx, cy, 56.0f, 20.0f, 6.0f, sel ? Theme.ACCENT_SOFT : Theme.SURFACE);
            if (sel) {
                Ui.accentOutline(cx, cy, 56.0f, 20.0f, 6.0f, 1.0f, accent);
            }
            Ui.textMiddle(i == 0 ? "A" : "B", cx + 8.0f, cy + 10.0f, 9.0f, sel ? Theme.TEXT : Theme.TEXT_DIM, true);
            int c = i == 0 ? this.setting.getColorA() : this.setting.getColorB();
            Ui.checker(cx + 22.0f, cy + 4.0f, 28.0f, 12.0f, 3.5f, 3.0f);
            Ui.roundRect(cx + 22.0f, cy + 4.0f, 28.0f, 12.0f, 3.5f, c);
        }
        float bx = this.x + 124.0f;
        boolean over = mx >= bx && mx < bx + 20.0f && my >= cy && my < cy + 20.0f;
        Ui.roundRect(bx, cy, 20.0f, 20.0f, 6.0f, over ? Theme.SURFACE_HOVER : Theme.SURFACE);
        Ui.textMiddle("\u21c4", bx + 10.0f - Ui.width("\u21c4", 10.0f) / 2.0f, cy + 10.0f, 10.0f, Theme.TEXT_DIM, false);
    }

    private void drawBottomRow(int accent) {
        float pw;
        float by = this.bottomY();
        Ui.roundRect(this.x, by, 78.0f, 18.0f, 5.0f, Theme.SURFACE);
        Ui.outline(this.x, by, 78.0f, 18.0f, 5.0f, 0.9f, this.hexFocused ? accent | 0xFF000000 : Theme.OUTLINE);
        String text = this.hexFocused ? "#" + this.hexText : ColorUtil.toHex(this.current());
        Ui.textMiddle(text, this.x + 7.0f, by + 9.0f, 9.2f, this.hexFocused ? Theme.TEXT : Theme.TEXT_DIM, false);
        if (this.hexFocused && this.caret % 1.0f < 0.55f) {
            float cx = this.x + 7.0f + Ui.width(text, 9.2f) + 1.0f;
            Ui.rect(cx, by + 4.0f, 0.8f, 10.0f, Theme.TEXT);
        }
        Ui.checker(this.x + 84.0f, by, 26.0f, 18.0f, 5.0f, 3.5f);
        Ui.roundRect(this.x + 84.0f, by, 26.0f, 18.0f, 5.0f, this.current());
        Ui.outline(this.x + 84.0f, by, 26.0f, 18.0f, 5.0f, 0.8f, Theme.OUTLINE_HOVER);
        if ((this.gradient() || this.chroma()) && (pw = Math.min(90.0f, this.w - 124.0f)) > 20.0f) {
            ColorWidget.drawSwatch(this.setting, this.x + this.w - pw, by, pw, 18.0f);
        }
    }

    private int sliderCount() {
        return this.gradient() ? 1 : (this.chroma() ? 4 : 0);
    }

    private float[] sliderBox(int i) {
        float sy = this.slidersY();
        if (this.gradient()) {
            return new float[]{this.x, sy, this.w};
        }
        float half = (this.w - 14.0f) / 2.0f;
        return new float[]{this.x + (float)(i % 2) * (half + 14.0f), sy + (float)(i / 2) * 26.0f, half};
    }

    private int sliderKind(int i) {
        if (this.gradient()) {
            return 0;
        }
        return (new int[]{1, 2, 3, 4})[i];
    }

    private float sliderValue(int kind) {
        switch (kind) {
            case 0: {
                return (float)(this.setting.getScrollSpeed() / 3.0);
            }
            case 1: {
                return (float)((this.setting.getChromaSpeed() - 0.1) / 2.9);
            }
            case 2: {
                return this.setting.getChromaSpread();
            }
            case 3: {
                return this.setting.getChromaSaturation();
            }
        }
        return this.setting.getChromaBrightness();
    }

    private void setSliderValue(int kind, float f) {
        switch (kind) {
            case 0: {
                this.setting.setScrollSpeed((double)f * 3.0);
                break;
            }
            case 1: {
                this.setting.setChromaSpeed(0.1 + (double)f * 2.9);
                break;
            }
            case 2: {
                this.setting.setChromaSpread(f);
                break;
            }
            case 3: {
                this.setting.setChromaSaturation(f);
                break;
            }
            default: {
                this.setting.setChromaBrightness(f);
            }
        }
    }

    private String sliderLabel(int kind) {
        switch (kind) {
            case 0: {
                return this.setting.getScrollSpeed() <= 0.0 ? "Scroll  off" : String.format(Locale.ROOT, "Scroll  %.2fx", this.setting.getScrollSpeed());
            }
            case 1: {
                return String.format(Locale.ROOT, "Speed  %.2fx", this.setting.getChromaSpeed());
            }
            case 2: {
                return String.format(Locale.ROOT, "Spread  %d%%", Math.round(this.setting.getChromaSpread() * 100.0f));
            }
            case 3: {
                return String.format(Locale.ROOT, "Saturation  %d%%", Math.round(this.setting.getChromaSaturation() * 100.0f));
            }
        }
        return String.format(Locale.ROOT, "Brightness  %d%%", Math.round(this.setting.getChromaBrightness() * 100.0f));
    }

    private void drawSliders(int accent) {
        for (int i = 0; i < this.sliderCount(); ++i) {
            float[] b = this.sliderBox(i);
            int kind = this.sliderKind(i);
            float f = Easing.clamp01(this.sliderValue(kind));
            Ui.text(this.sliderLabel(kind), b[0], b[1] + 1.0f, 8.0f, Theme.TEXT_DIM);
            float ty = b[1] + 16.0f;
            Ui.roundRect(b[0], ty - 1.5f, b[2], 3.0f, 1.5f, Theme.TRACK);
            Ui.roundRect(b[0], ty - 1.5f, Math.max(3.0f, b[2] * f), 3.0f, 1.5f, accent);
            Ui.circle(b[0] + b[2] * f, ty, 4.0f, Theme.KNOB);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        float cy;
        if (this.compactRow()) {
            return this.rowMouseDown(mx, my, button);
        }
        if (!this.contains(mx, my)) {
            if (this.hexFocused) {
                this.commitHex();
            }
            return false;
        }
        if (my < this.y + 26.0f) {
            if (button == 0 && !this.alwaysExpanded) {
                this.expanded = !this.expanded;
                ModSounds.gui(this.expanded ? Sfx.DROPDOWN : Sfx.CLICK);
                if (this.hexFocused) {
                    this.commitHex();
                }
            } else if (button == 1) {
                this.setting.reset();
                this.hasSync = false;
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        if (this.expand < 0.95f || button != 0) {
            return true;
        }
        int m = Segmented.hit(this.x, this.modeY(), this.w, 20.0f, this.modeLabels.length, mx, my);
        if (m >= 0) {
            this.setting.setMode(this.modes[m]);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (this.onGlobal()) {
            float gy = this.modeY() + 28.0f;
            if (my >= gy && my < gy + 34.0f && globalEditor != null) {
                globalEditor.run();
            }
            return true;
        }
        if (this.gradient() && my >= (cy = this.chipsY()) && my < cy + 20.0f) {
            if (mx >= this.x && mx < this.x + 56.0f) {
                this.editing = 0;
                this.hasSync = false;
                ModSounds.gui(Sfx.CLICK);
            } else if (mx >= this.x + 62.0f && mx < this.x + 118.0f) {
                this.editing = 1;
                this.hasSync = false;
                ModSounds.gui(Sfx.CLICK);
            } else if (mx >= this.x + 124.0f && mx < this.x + 144.0f) {
                int a = this.setting.getColorA();
                this.setting.setColorA(this.setting.getColorB());
                this.setting.setColorB(a);
                this.hasSync = false;
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        float py = this.pickerY();
        if (my >= py && my < py + 92.0f) {
            if (mx >= this.x && mx < this.x + this.svW()) {
                this.drag = 1;
            } else if (mx >= this.hueX() - 2.0f && mx < this.hueX() + 11.0f + 2.0f) {
                this.drag = 2;
            } else if (mx >= this.alphaX() - 2.0f && mx < this.alphaX() + 11.0f + 2.0f) {
                this.drag = 3;
            }
            if (this.drag != 0) {
                this.mouseDrag(mx, my);
            }
            return true;
        }
        float by = this.bottomY();
        if (my >= by - 2.0f && my < by + 20.0f) {
            if (mx >= this.x && mx < this.x + 78.0f) {
                this.hexFocused = true;
                this.hexText = ColorUtil.toHex(this.current()).substring(1);
                this.caret = 0.0f;
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        for (int i = 0; i < this.sliderCount(); ++i) {
            float[] b = this.sliderBox(i);
            if (!(mx >= b[0] - 4.0f) || !(mx < b[0] + b[2] + 4.0f) || !(my >= b[1]) || !(my < b[1] + 26.0f)) continue;
            this.drag = 4;
            this.dragSlider = this.sliderKind(i);
            this.mouseDrag(mx, my);
            return true;
        }
        return true;
    }

    @Override
    public void mouseDrag(float mx, float my) {
        float py = this.pickerY();
        switch (this.drag) {
            case 1: {
                float before = this.val + this.sat;
                this.sat = Easing.clamp01((mx - this.x) / this.svW());
                this.val = 1.0f - Easing.clamp01((my - py) / 92.0f);
                this.apply();
                if (this.val + this.sat == before) break;
                ModSounds.sliderTick(this.val);
                break;
            }
            case 2: {
                float before = this.hue;
                this.hue = Math.min(0.9999f, Easing.clamp01((my - py) / 92.0f));
                this.apply();
                if (this.hue == before) break;
                ModSounds.sliderTick(1.0f - this.hue);
                break;
            }
            case 3: {
                float before = this.alpha;
                this.alpha = 1.0f - Easing.clamp01((my - py) / 92.0f);
                this.apply();
                if (this.alpha == before) break;
                ModSounds.sliderTick(this.alpha);
                break;
            }
            case 4: {
                for (int i = 0; i < this.sliderCount(); ++i) {
                    if (this.sliderKind(i) != this.dragSlider) continue;
                    float[] b = this.sliderBox(i);
                    float before = this.sliderValue(this.dragSlider);
                    this.setSliderValue(this.dragSlider, Easing.clamp01((mx - b[0]) / b[2]));
                    if (this.sliderValue(this.dragSlider) == before) continue;
                    ModSounds.sliderTick(this.sliderValue(this.dragSlider));
                }
                break;
            }
        }
    }

    @Override
    public void mouseUp(float mx, float my) {
        if (this.drag != 0) {
            ModSounds.gui(Sfx.SLIDER_RELEASE);
        }
        this.drag = 0;
    }

    @Override
    public boolean mouseWheel(float mx, float my, int wheel) {
        if (this.compactRow() || this.expand < 0.95f || this.onGlobal() || wheel == 0) {
            return false;
        }
        float py = this.pickerY();
        if (my < py || my >= py + 92.0f) {
            return false;
        }
        this.sync();
        float step = Math.signum(wheel) * (GuiScreen.func_146272_n() ? 0.25f : 1.0f) / 60.0f;
        if (mx >= this.hueX() - 2.0f && mx < this.hueX() + 11.0f + 2.0f) {
            float before = this.hue;
            this.hue = Math.min(0.9999f, Easing.clamp01(this.hue - step));
            this.apply();
            if (this.hue != before) {
                ModSounds.sliderTick(1.0f - this.hue);
            }
            return true;
        }
        if (mx >= this.alphaX() - 2.0f && mx < this.alphaX() + 11.0f + 2.0f) {
            float before = this.alpha;
            this.alpha = Easing.clamp01(this.alpha + step);
            this.apply();
            if (this.alpha != before) {
                ModSounds.sliderTick(this.alpha);
            }
            return true;
        }
        return false;
    }

    public float[] hueStripForTest() {
        if (this.compactRow() || this.expand < 0.95f || this.onGlobal()) {
            return null;
        }
        return new float[]{this.hueX() + 5.5f, this.pickerY() + 46.0f, this.hue};
    }

    @Override
    public boolean isDragging() {
        return this.drag != 0;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        if (!this.hexFocused) {
            return false;
        }
        if (key == 1) {
            this.hexFocused = false;
        } else if (key == 28 || key == 156) {
            this.commitHex();
        } else if (key == 14) {
            if (!this.hexText.isEmpty()) {
                this.hexText = this.hexText.substring(0, this.hexText.length() - 1);
            }
        } else if (GuiScreen.func_175279_e((int)key)) {
            this.append(GuiScreen.func_146277_j());
        } else if (GuiScreen.func_175278_g((int)key)) {
            this.hexText = "";
        } else {
            this.append(String.valueOf(c));
        }
        if (key != 1 && key != 28 && key != 156) {
            ModSounds.key();
        }
        this.caret = 0.0f;
        return true;
    }

    private void append(String s) {
        if (s == null) {
            return;
        }
        for (char ch : s.toCharArray()) {
            if (Character.digit(ch, 16) < 0 || this.hexText.length() >= 6) continue;
            this.hexText = this.hexText + Character.toUpperCase(ch);
        }
    }

    private void commitHex() {
        this.hexFocused = false;
        if (this.hexText.length() == 6 || this.hexText.length() == 3) {
            int parsed = ColorUtil.parseHex(this.hexText, 0);
            float[] hsv = ColorUtil.toHsv(parsed, new float[3]);
            if (hsv[1] > 0.001f && hsv[2] > 0.001f) {
                this.hue = hsv[0];
            }
            this.sat = hsv[1];
            this.val = hsv[2];
            this.apply();
        }
    }

    @Override
    public boolean isFocused() {
        return this.hexFocused;
    }

    @Override
    public void unfocus() {
        if (this.hexFocused) {
            this.commitHex();
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.compactRow()) {
            return this.rowTooltip(mx, my);
        }
        if (this.inPopover) {
            return null;
        }
        return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + 26.0f && !this.expanded ? this.setting.getDescription() + "  (click to edit, right-click for more)" : null;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Segmented;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.particles.ImageAssignmentSetting;
import com.furiah.visuals.module.particles.ImageLibrary;
import com.furiah.visuals.module.particles.ParticlesModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.ModeSetting;
import java.util.List;

final class AssignmentWidget
extends Widget {
    private static final float THUMB = 30.0f;
    private static final float GAP = 6.0f;
    private static final int MAX = 128;
    private final ParticlesModule module;
    private final ImageAssignmentSetting setting;
    private final int kind;
    private final String[] labels;
    private final Segmented control = new Segmented();
    private final float[] itemX = new float[128];
    private final float[] itemY = new float[128];
    private final float[] itemW = new float[128];
    private final String[] itemName = new String[128];
    private final boolean[] itemMissing = new boolean[128];
    private int items;
    private float gridH;

    AssignmentWidget(ParticlesModule module, ImageAssignmentSetting setting, int kind) {
        this.module = module;
        this.setting = setting;
        this.kind = kind;
        ImageAssignmentSetting.Mode[] modes = ImageAssignmentSetting.Mode.values();
        this.labels = new String[modes.length];
        for (int i = 0; i < modes.length; ++i) {
            this.labels[i] = ModeSetting.displayName(modes[i]);
        }
    }

    @Override
    public float height() {
        float h = 46.0f;
        if (this.setting.getMode() != ImageAssignmentSetting.Mode.VANILLA) {
            h += this.gridH + 8.0f;
        }
        return h;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        Ui.text(this.setting.getName(), this.x, this.y + 4.0f, 10.0f, Theme.TEXT);
        this.control.render(this.x, this.y + 20.0f, this.w, 20.0f, this.labels, this.setting.getMode().ordinal(), mx, my, dt, accent);
        if (this.setting.getMode() == ImageAssignmentSetting.Mode.VANILLA) {
            return;
        }
        this.layout();
        List<ImageLibrary.Entry> entries = this.module.library.entries();
        if (this.items == 0) {
            Ui.text(entries.isEmpty() ? "Import an image above first." : "No usable images yet.", this.x, this.y + 50.0f, 8.4f, Theme.TEXT_MUTED);
            return;
        }
        for (int i = 0; i < this.items; ++i) {
            boolean over;
            String name = this.itemName[i];
            boolean used = this.setting.uses(name);
            float ix = this.itemX[i];
            float iy = this.itemY[i];
            boolean bl = over = mx >= ix && mx < ix + this.itemW[i] && my >= iy && my < iy + 30.0f;
            if (this.itemMissing[i]) {
                Ui.roundRect(ix, iy, this.itemW[i], 30.0f, 7.0f, ColorUtil.withAlpha(Theme.DANGER, over ? 0.3f : 0.18f));
                Ui.outline(ix, iy, this.itemW[i], 30.0f, 7.0f, 0.9f, ColorUtil.withAlpha(Theme.DANGER, 0.8f));
                Ui.textMiddle(Ui.ellipsize("missing: " + name, 8.0f, this.itemW[i] - 12.0f, false), ix + 6.0f, iy + 15.0f, 8.0f, Theme.TEXT, false);
                continue;
            }
            ImageLibrary.Entry e = this.module.library.find(name);
            Ui.checker(ix, iy, 30.0f, 30.0f, 6.0f, 3.5f);
            if (e != null && e.state == ImageLibrary.State.READY) {
                Ui.image(e.texture, ix, iy, 30.0f, 30.0f, 0.0f, 0.0f, 1.0f, 1.0f, -1);
            }
            if (used) {
                Ui.glow(ix + 15.0f, iy + 15.0f, 51.0f, ColorUtil.withAlpha(accent, 0.25f));
                Ui.accentOutline(ix - 1.0f, iy - 1.0f, 32.0f, 32.0f, 7.0f, 1.4f, accent);
                continue;
            }
            Ui.outline(ix, iy, 30.0f, 30.0f, 6.0f, 0.8f, ColorUtil.mulAlpha(Theme.OUTLINE_HOVER, over ? 1.0f : 0.5f));
        }
    }

    private void layout() {
        this.items = 0;
        float cx = this.x;
        float cy = this.y + 48.0f;
        for (ImageLibrary.Entry e : this.module.library.entries()) {
            if (e.state == ImageLibrary.State.ERROR || this.items >= 128) continue;
            cx = this.place(e.name, false, 30.0f, cx, cy);
            cy = this.itemY[this.items - 1];
        }
        for (String name : this.setting.active()) {
            ImageLibrary.Entry e = this.module.library.find(name);
            if (e != null && e.state != ImageLibrary.State.ERROR || this.items >= 128 || !this.module.library.hasScanned()) continue;
            cx = this.place(name, true, Math.min(this.w, 22.0f + Ui.width("missing: " + name, 8.0f)), cx, cy);
            cy = this.itemY[this.items - 1];
        }
        this.gridH = this.items == 0 ? 16.0f : this.itemY[this.items - 1] + 30.0f - (this.y + 48.0f);
    }

    private float place(String name, boolean missing, float width, float cx, float cy) {
        if (cx > this.x && cx + width > this.x + this.w) {
            cx = this.x;
            cy += 36.0f;
        }
        this.itemX[this.items] = cx;
        this.itemY[this.items] = cy;
        this.itemW[this.items] = width;
        this.itemName[this.items] = name;
        this.itemMissing[this.items] = missing;
        ++this.items;
        return cx + width + 6.0f;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            return false;
        }
        int m = Segmented.hit(this.x, this.y + 20.0f, this.w, 20.0f, this.labels.length, mx, my);
        if (m >= 0) {
            this.setting.setMode(ImageAssignmentSetting.Mode.values()[m]);
            return true;
        }
        if (this.setting.getMode() == ImageAssignmentSetting.Mode.VANILLA) {
            return true;
        }
        for (int i = 0; i < this.items; ++i) {
            if (!(mx >= this.itemX[i]) || !(mx < this.itemX[i] + this.itemW[i]) || !(my >= this.itemY[i]) || !(my < this.itemY[i] + 30.0f)) continue;
            if (this.itemMissing[i]) {
                this.setting.remove(this.itemName[i]);
            } else {
                this.setting.click(this.itemName[i]);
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
        int m = Segmented.hit(this.x, this.y + 20.0f, this.w, 20.0f, this.labels.length, mx, my);
        if (m >= 0) {
            return ImageAssignmentSetting.Mode.values()[m].description();
        }
        for (int i = 0; i < this.items; ++i) {
            if (!(mx >= this.itemX[i]) || !(mx < this.itemX[i] + this.itemW[i]) || !(my >= this.itemY[i]) || !(my < this.itemY[i] + 30.0f)) continue;
            if (this.itemMissing[i]) {
                return this.itemName[i] + " is not in the particles folder any more (click to drop it)";
            }
            ImageLibrary.Entry e = this.module.library.find(this.itemName[i]);
            String what = this.setting.getMode() == ImageAssignmentSetting.Mode.RANDOM ? (this.setting.uses(this.itemName[i]) ? "click to take it out of the set" : "click to add it to the set") : "click to use it";
            return this.itemName[i] + (e != null && e.state == ImageLibrary.State.READY ? "  \u00b7  " + e.sizes() : "") + "  \u00b7  " + what;
        }
        return this.setting.getDescription();
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.particles.LibraryImageSetting;
import com.furiah.visuals.module.particles.ParticlesModule;
import com.furiah.visuals.render.ColorUtil;
import java.util.List;

final class LibraryImageWidget
extends Widget {
    private static final float THUMB = 30.0f;
    private static final float GAP = 6.0f;
    private static final int MAX = 128;
    private final LibraryImageSetting setting;
    private final float[] itemX = new float[128];
    private final float[] itemY = new float[128];
    private final String[] itemName = new String[128];
    private int items;
    private float gridH = 16.0f;

    LibraryImageWidget(LibraryImageSetting setting) {
        this.setting = setting;
    }

    @Override
    public float height() {
        return 24.0f + this.gridH + 8.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        Ui.text(this.setting.getName(), this.x, this.y + 4.0f, 10.0f, Theme.TEXT);
        ParticlesModule p = LibraryImageSetting.particles();
        if (p == null) {
            return;
        }
        p.ensureLibrary();
        List<String> names = p.imageNames();
        this.items = 0;
        float cx = this.x;
        float cy = this.y + 22.0f;
        for (String name : names) {
            if (this.items >= 128) break;
            if (cx > this.x && cx + 30.0f > this.x + this.w) {
                cx = this.x;
                cy += 36.0f;
            }
            this.itemX[this.items] = cx;
            this.itemY[this.items] = cy;
            this.itemName[this.items] = name;
            ++this.items;
            cx += 36.0f;
        }
        float f = this.gridH = this.items == 0 ? 16.0f : this.itemY[this.items - 1] + 30.0f - (this.y + 22.0f);
        if (this.items == 0) {
            Ui.text("No images yet: add some in Particles > Custom Images.", this.x, this.y + 24.0f, 8.4f, Theme.TEXT_MUTED);
            return;
        }
        for (int i = 0; i < this.items; ++i) {
            float ix = this.itemX[i];
            float iy = this.itemY[i];
            boolean over = mx >= ix && mx < ix + 30.0f && my >= iy && my < iy + 30.0f;
            boolean used = this.itemName[i].equals(this.setting.get());
            Ui.checker(ix, iy, 30.0f, 30.0f, 6.0f, 3.5f);
            int tex = p.imageTexture(this.itemName[i]);
            if (tex > 0) {
                Ui.image(tex, ix, iy, 30.0f, 30.0f, 0.0f, 0.0f, 1.0f, 1.0f, -1);
            }
            if (used) {
                Ui.glow(ix + 15.0f, iy + 15.0f, 51.0f, ColorUtil.withAlpha(accent, 0.25f));
                Ui.accentOutline(ix - 1.0f, iy - 1.0f, 32.0f, 32.0f, 7.0f, 1.4f, accent);
                continue;
            }
            Ui.outline(ix, iy, 30.0f, 30.0f, 6.0f, 0.8f, ColorUtil.mulAlpha(Theme.OUTLINE_HOVER, over ? 1.0f : 0.5f));
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            return false;
        }
        for (int i = 0; i < this.items; ++i) {
            if (!(mx >= this.itemX[i]) || !(mx < this.itemX[i] + 30.0f) || !(my >= this.itemY[i]) || !(my < this.itemY[i] + 30.0f)) continue;
            this.setting.set(this.itemName[i].equals(this.setting.get()) ? "" : this.itemName[i]);
            return true;
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        for (int i = 0; i < this.items; ++i) {
            if (!(mx >= this.itemX[i]) || !(mx < this.itemX[i] + 30.0f) || !(my >= this.itemY[i]) || !(my < this.itemY[i] + 30.0f)) continue;
            return this.itemName[i] + (this.itemName[i].equals(this.setting.get()) ? "  \u00b7  click to stop using it" : "  \u00b7  click to use it");
        }
        return this.setting.getDescription();
    }
}


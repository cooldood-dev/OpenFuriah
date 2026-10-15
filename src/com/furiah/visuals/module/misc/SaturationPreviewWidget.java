/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.misc;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.misc.SampleImage;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.SliderSetting;
import net.minecraft.client.Minecraft;

final class SaturationPreviewWidget
extends Widget {
    private final MiscModule misc;
    private float split = 0.5f;
    private boolean dragging;
    private boolean peeking;
    private float peekHover;
    private float ix;
    private float iy;
    private float iw;
    private float ih;
    private float px;
    private float py;
    private float pw;
    private float ph;

    SaturationPreviewWidget(MiscModule misc) {
        this.misc = misc;
    }

    private float imageH() {
        float max = Density.dense() ? 96.0f : (Density.compact() ? 118.0f : 148.0f);
        return Math.min(max, this.w * 9.0f / 16.0f);
    }

    @Override
    public float height() {
        return this.imageH() + 8.0f;
    }

    private float aspect(boolean world) {
        return world ? (float)this.misc.saturation.beforeWidth() / (float)Math.max(1, this.misc.saturation.beforeHeight()) : 1.7777778f;
    }

    private void layout(boolean world) {
        this.ih = this.imageH();
        this.iw = Math.min(this.w, this.ih * this.aspect(world));
        this.ix = this.x + (this.w - this.iw) / 2.0f;
        this.iy = this.y + 4.0f;
        float ts = Density.small();
        this.ph = Density.compact() ? 15.0f : 17.0f;
        this.pw = Ui.width("Hold to peek", ts) + 16.0f;
        this.px = this.ix + this.iw - this.pw - 6.0f;
        this.py = this.iy + this.ih - this.ph - 6.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        Minecraft mc = Minecraft.func_71410_x();
        boolean world = mc.field_71441_e != null;
        this.layout(world);
        this.misc.saturation.previewShown();
        int before = world ? this.misc.saturation.beforeTexture() : SampleImage.texture();
        int bw = world ? this.misc.saturation.beforeWidth() : 480;
        int bh = world ? this.misc.saturation.beforeHeight() : 270;
        float radius = Math.min(8.0f, this.ih * 0.06f);
        if (before <= 0) {
            Ui.roundRect(this.ix, this.iy, this.iw, this.ih, radius, Theme.PREVIEW_STAGE);
            String t = "Taking a picture of your view\u2026";
            Ui.textMiddle(t, this.ix + (this.iw - Ui.width(t, Density.small())) / 2.0f, this.iy + this.ih / 2.0f, Density.small(), -6050627, false);
            return;
        }
        SliderSetting[] set = this.misc.shownSet();
        int after = this.misc.saturation.renderAfter(before, bw, bh, set[0].getFloat() / 100.0f, set[1].getFloat() / 100.0f, set[2].getFloat() / 100.0f);
        float v0 = world ? 1.0f : 0.0f;
        float v1 = world ? 0.0f : 1.0f;
        Ui.roundedImage(before, this.ix, this.iy, this.iw, this.ih, radius, 0.0f, v0, 1.0f, v1, -1);
        float sx = this.ix + this.iw * this.split;
        if (after > 0) {
            Ui.pushScissor(sx, this.iy, this.ix + this.iw - sx, this.ih);
            Ui.roundedImage(after, this.ix, this.iy, this.iw, this.ih, radius, 0.0f, v0, 1.0f, v1, -1);
            Ui.popScissor();
        }
        Ui.rect(sx - 0.75f, this.iy, 1.5f, this.ih, -920584);
        float hr = Density.compact() ? 6.0f : 7.0f;
        Ui.circle(sx, this.iy + this.ih / 2.0f, hr + 1.0f, ColorUtil.withAlpha(Theme.PREVIEW_STAGE, 0.6f));
        Ui.circle(sx, this.iy + this.ih / 2.0f, hr, this.dragging ? accent : -920584);
        Ui.registerControl(sx - hr, this.iy + this.ih / 2.0f - hr, hr * 2.0f, hr * 2.0f, "split");
        SaturationPreviewWidget.label("Before", this.ix + 6.0f, this.iy + 6.0f);
        SaturationPreviewWidget.label("After", this.ix + this.iw - 6.0f - SaturationPreviewWidget.labelW("After"), this.iy + 6.0f);
        boolean overPeek = mx >= this.px && mx < this.px + this.pw && my >= this.py && my < this.py + this.ph;
        this.peekHover = Easing.approach(this.peekHover, overPeek || this.peeking ? 1.0f : 0.0f, 16.0f, dt);
        Ui.roundRect(this.px, this.py, this.pw, this.ph, this.ph / 2.0f, this.peeking ? accent : ColorUtil.withAlpha(Theme.PREVIEW_STAGE, 0.75f + 0.2f * this.peekHover));
        String peek = "Hold to peek";
        Ui.textMiddle(peek, this.px + (this.pw - Ui.width(peek, Density.small())) / 2.0f, this.py + this.ph / 2.0f, Density.small(), -920584, false);
        Ui.registerControl(this.px, this.py, this.pw, this.ph, peek);
    }

    private static float labelW(String s) {
        return Ui.width(s, Density.small()) + 12.0f;
    }

    private static void label(String s, float lx, float ly) {
        float h = Density.compact() ? 14.0f : 16.0f;
        Ui.roundRect(lx, ly, SaturationPreviewWidget.labelW(s), h, h / 2.0f, ColorUtil.withAlpha(Theme.PREVIEW_STAGE, 0.7f));
        Ui.textMiddle(s, lx + 6.0f, ly + h / 2.0f, Density.small(), -920584, false);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0) {
            return false;
        }
        this.layout(Minecraft.func_71410_x().field_71441_e != null);
        if (mx >= this.px && mx < this.px + this.pw && my >= this.py && my < this.py + this.ph) {
            this.peeking = true;
            FuriahScreen.peek(true);
            return true;
        }
        if (mx >= this.ix && mx < this.ix + this.iw && my >= this.iy && my < this.iy + this.ih) {
            this.dragging = true;
            this.mouseDrag(mx, my);
            return true;
        }
        return false;
    }

    @Override
    public void mouseDrag(float mx, float my) {
        if (this.dragging && this.iw > 0.0f) {
            this.split = Math.max(0.0f, Math.min(1.0f, (mx - this.ix) / this.iw));
        }
    }

    @Override
    public void mouseUp(float mx, float my) {
        this.dragging = false;
        if (this.peeking) {
            this.peeking = false;
            FuriahScreen.peek(false);
        }
    }

    @Override
    public boolean isDragging() {
        return this.dragging || this.peeking;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (mx >= this.px && mx < this.px + this.pw && my >= this.py && my < this.py + this.ph) {
            return "Hold to fade the menu out and see the whole screen";
        }
        if (mx >= this.ix && mx < this.ix + this.iw && my >= this.iy && my < this.iy + this.ih) {
            return Minecraft.func_71410_x().field_71441_e != null ? "Your view now: as it is on the left of the line, with these values on its right (drag the line)" : "A sample picture (no world is open): as it is on the left of the line, with these values on its right";
        }
        return null;
    }

    float splitForTest(float to) {
        if (to >= 0.0f) {
            this.split = to;
        }
        return this.split;
    }
}


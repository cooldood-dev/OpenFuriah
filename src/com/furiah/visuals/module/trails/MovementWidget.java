/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.ToggleWidget;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.sound.ModSounds;

final class MovementWidget
extends Widget {
    private final TrailsModule module;
    private final float[] knob;
    private final float[] glow;

    MovementWidget(TrailsModule module) {
        this.module = module;
        this.knob = new float[module.movement.length];
        this.glow = new float[module.movement.length];
        for (int i = 0; i < this.knob.length; ++i) {
            this.knob[i] = -1.0f;
        }
    }

    private static float headH() {
        return Density.dense() ? 16.0f : (Density.compact() ? 19.0f : 24.0f);
    }

    private static float rowH() {
        return Density.dense() ? 14.0f : (Density.compact() ? 16.0f : 19.0f);
    }

    private static float switchW() {
        return Density.compact() ? 20.0f : 24.0f;
    }

    private static float switchH() {
        return Density.compact() ? 11.0f : 13.0f;
    }

    private static float gap() {
        return Density.compact() ? 14.0f : 20.0f;
    }

    private int rows() {
        return (this.module.movement.length + 1) / 2;
    }

    private float columnW() {
        return (this.w - MovementWidget.gap()) / 2.0f;
    }

    private float columnX(int column) {
        return this.x + (float)column * (this.columnW() + MovementWidget.gap());
    }

    private float rowY(int row) {
        return this.y + MovementWidget.headH() + (float)row * MovementWidget.rowH();
    }

    @Override
    public float height() {
        return MovementWidget.headH() + (float)this.rows() * MovementWidget.rowH() + 3.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        Ui.textMiddle("Movement", this.x, this.y + MovementWidget.headH() / 2.0f, 10.0f, Theme.TEXT, false);
        float sw = MovementWidget.switchW();
        float sh = MovementWidget.switchH();
        float ts = Density.dense() ? 7.6f : 8.4f;
        for (int i = 0; i < this.module.movement.length; ++i) {
            BooleanSetting s = this.module.movement[i];
            int column = i % 2;
            int row = i / 2;
            float cx = this.columnX(column);
            float cy = this.rowY(row) + MovementWidget.rowH() / 2.0f;
            float sx = cx + this.columnW() - sw;
            float sy = cy - sh / 2.0f;
            boolean on = s.get();
            Ui.textMiddle(Ui.ellipsize(s.getName(), ts, Math.max(10.0f, sx - cx - 16.0f), false), cx + 10.0f, cy, ts, on ? Theme.TEXT : Theme.TEXT_DIM, false);
            this.knob[i] = this.knob[i] < 0.0f ? (on ? 1.0f : 0.0f) : Easing.approach(this.knob[i], on ? 1.0f : 0.0f, 18.0f, dt);
            boolean over = mx >= sx - 4.0f && mx < sx + sw + 4.0f && my >= sy - 3.0f && my < sy + sh + 3.0f;
            this.glow[i] = Easing.approach(this.glow[i], over ? 1.0f : 0.0f, 16.0f, dt);
            if (this.glow[i] > 0.01f) {
                Ui.roundRect(sx - 3.0f, sy - 2.0f, sw + 6.0f, sh + 4.0f, (sh + 4.0f) / 2.0f, ColorUtil.withAlpha(Theme.TEXT, 0.06f * this.glow[i]));
            }
            ToggleWidget.drawSwitch(sx, sy, sw, sh, this.knob[i], accent);
        }
    }

    private int cellAt(float mx, float my) {
        for (int i = 0; i < this.module.movement.length; ++i) {
            int column = i % 2;
            int row = i / 2;
            float cx = this.columnX(column);
            float ry = this.rowY(row);
            if (!(mx >= cx) || !(mx < cx + this.columnW()) || !(my >= ry) || !(my < ry + MovementWidget.rowH())) continue;
            return i;
        }
        return -1;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        int i = this.cellAt(mx, my);
        if (i >= 0) {
            BooleanSetting s;
            s.set(!(s = this.module.movement[i]).get());
            ModSounds.toggle(s.get());
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        int i = this.cellAt(mx, my);
        if (i < 0) {
            return this.contains(mx, my) ? "The ways of moving your trail follows" : null;
        }
        BooleanSetting s = this.module.movement[i];
        return s.getDescription() + (s.get() ? " (on)" : " (off)");
    }
}


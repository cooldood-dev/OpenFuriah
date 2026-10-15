/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.ChoiceControl;
import com.furiah.visuals.gui.widget.PreviewButton;
import com.furiah.visuals.gui.widget.Segmented;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

public final class SegmentedWidget
extends Widget {
    private static final float PREVIEW_W = 22.0f;
    private final ModeSetting<?> setting;
    private final String[] labels;
    private final Segmented control = new Segmented();
    private final ChoiceControl choice;
    private final PreviewButton preview = new PreviewButton();

    public SegmentedWidget(ModeSetting<?> setting) {
        this.setting = setting;
        Enum[] values = setting.getValues();
        this.labels = new String[values.length];
        for (int i = 0; i < values.length; ++i) {
            this.labels[i] = ModeSetting.displayName(values[i]);
        }
        this.choice = new ChoiceControl(setting, this.labels);
    }

    private boolean inline() {
        float label = Ui.width(this.setting.getLabel(), 10.0f) + (this.setting.getPreview() != null ? 22.0f : 0.0f);
        return label + 14.0f + Segmented.preferredWidth(this.labels) <= this.w;
    }

    @Override
    public float height() {
        if (Density.compact()) {
            return Density.row();
        }
        return this.inline() ? 28.0f : 46.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private float controlX() {
        return this.inline() ? this.x + this.w - this.controlW() : this.x;
    }

    private float controlY() {
        return this.inline() ? this.y + 4.0f : this.y + 22.0f;
    }

    private float controlW() {
        return this.inline() ? Math.min(this.w * 0.66f, Segmented.preferredWidth(this.labels)) : this.w;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        if (Density.compact()) {
            this.animateHover(this.contains(mx, my), dt);
            this.choice.render(this, this.setting.getLabel(), this.setting.getPreview() != null ? this.preview : null, this.hover, mx, my, dt, accent);
            return;
        }
        boolean inline = this.inline();
        if (inline) {
            Ui.textMiddle(this.setting.getLabel(), this.x, this.y + 14.0f, 10.0f, Theme.TEXT, false);
        } else {
            Ui.text(this.setting.getLabel(), this.x, this.y + 4.0f, 10.0f, Theme.TEXT);
        }
        if (this.setting.getPreview() != null) {
            this.preview.render(this.x + Ui.width(this.setting.getLabel(), 10.0f) + 13.0f, inline ? this.y + 14.0f : this.y + 9.5f, mx, my, dt, accent);
        }
        this.control.render(this.controlX(), this.controlY(), this.controlW(), 20.0f, this.labels, this.setting.getIndex(), mx, my, dt, accent);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.setting.getPreview() != null && this.preview.contains(mx, my)) {
            this.setting.getPreview().run();
            return true;
        }
        if (Density.compact()) {
            return this.choice.mouseDown(this, mx, my, button);
        }
        int i = Segmented.hit(this.controlX(), this.controlY(), this.controlW(), 20.0f, this.labels.length, mx, my);
        if (button == 0 && i >= 0) {
            if (i != this.setting.getIndex()) {
                this.setting.setIndex(i);
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        return false;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.setting.getPreview() != null && this.preview.contains(mx, my)) {
            return PreviewButton.tooltip();
        }
        if (Density.compact()) {
            return this.choice.tooltip(this, mx, my);
        }
        return this.contains(mx, my) ? this.setting.getDescription() : null;
    }
}


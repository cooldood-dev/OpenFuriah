/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.setting;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.EnumChoices;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.StringListSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

public class EnumSetSetting<E extends Enum<E>>
extends StringListSetting
implements HasWidget,
EnumChoices {
    private final E[] values;
    private final boolean atLeastOne;
    private int cachedVersion = -1;
    private final boolean[] cached;

    @SafeVarargs
    public EnumSetSetting(String id, String name, String description, Class<E> type, boolean atLeastOne, E ... defaults) {
        super(id, name, description, EnumSetSetting.names(defaults));
        this.values = (Enum[])type.getEnumConstants();
        this.atLeastOne = atLeastOne;
        this.cached = new boolean[this.values.length];
    }

    private static String[] names(Enum<?>[] defaults) {
        String[] out = new String[defaults.length];
        for (int i = 0; i < defaults.length; ++i) {
            out[i] = defaults[i].name();
        }
        return out;
    }

    public E[] values() {
        return this.values;
    }

    @Override
    public Enum<?>[] choices() {
        return this.values;
    }

    public boolean includes(E value) {
        if (this.cachedVersion != this.version()) {
            this.cachedVersion = this.version();
            for (int i = 0; i < this.values.length; ++i) {
                this.cached[i] = this.contains(((Enum)this.values[i]).name());
            }
        }
        return this.cached[((Enum)value).ordinal()];
    }

    public int count() {
        int n = 0;
        for (E v : this.values) {
            n += this.includes(v) ? 1 : 0;
        }
        return n;
    }

    public boolean toggle(E value) {
        if (this.includes(value)) {
            if (this.atLeastOne && this.count() <= 1) {
                return false;
            }
            this.remove(((Enum)value).name());
        } else {
            this.add(((Enum)value).name());
        }
        return true;
    }

    @Override
    public boolean showInMenu() {
        return true;
    }

    @Override
    public Widget createWidget() {
        return new SetWidget(this);
    }

    private static final class SetWidget<E extends Enum<E>>
    extends Widget {
        private static final float CHIP_H = 20.0f;
        private static final float GAP = 5.0f;
        private static final float TEXT = 8.8f;
        private final EnumSetSetting<E> setting;
        private final E[] values;
        private final float[] chipX;
        private final float[] chipY;
        private final float[] chipW;
        private final float[] chipHover;
        private float chipsH = 20.0f;

        SetWidget(EnumSetSetting<E> setting) {
            this.setting = setting;
            this.values = ((EnumSetSetting)setting).values;
            this.chipX = new float[this.values.length];
            this.chipY = new float[this.values.length];
            this.chipW = new float[this.values.length];
            this.chipHover = new float[this.values.length];
        }

        @Override
        public float height() {
            if (this.w > 0.0f) {
                this.layout();
            }
            return 22.0f + this.chipsH + 6.0f;
        }

        @Override
        public boolean isVisible() {
            return this.setting.isVisible();
        }

        private void layout() {
            float cx = this.x;
            float cy = this.y + 22.0f;
            for (int i = 0; i < this.values.length; ++i) {
                float cw = Ui.width(ModeSetting.displayName(this.values[i]), 8.8f) + 18.0f;
                if (cx > this.x && cx + cw > this.x + this.w) {
                    cx = this.x;
                    cy += 25.0f;
                }
                this.chipX[i] = cx;
                this.chipY[i] = cy;
                this.chipW[i] = cw;
                cx += cw + 5.0f;
            }
            this.chipsH = cy - (this.y + 22.0f) + 20.0f;
        }

        @Override
        public void render(float mx, float my, float dt, int accent) {
            this.layout();
            Ui.text(this.setting.getLabel(), this.x, this.y + 4.0f, 10.0f, Theme.TEXT);
            String note = this.setting.count() + " of " + this.values.length;
            Ui.text(note, this.x + this.w - Ui.width(note, 7.8f), this.y + 5.5f, 7.8f, Theme.TEXT_MUTED);
            for (int i = 0; i < this.values.length; ++i) {
                boolean over = mx >= this.chipX[i] && mx < this.chipX[i] + this.chipW[i] && my >= this.chipY[i] && my < this.chipY[i] + 20.0f;
                this.chipHover[i] = Easing.approach(this.chipHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
                boolean on = this.setting.includes(this.values[i]);
                if (on) {
                    Ui.roundRect(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, ColorUtil.lerp(Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, this.chipHover[i]));
                    Ui.accentOutline(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, 0.9f, accent);
                } else {
                    Ui.surface(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.chipHover[i]));
                }
                int text = on ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_MUTED, Theme.TEXT_DIM, this.chipHover[i]);
                Ui.textMiddle(ModeSetting.displayName(this.values[i]), this.chipX[i] + 9.0f, this.chipY[i] + 10.0f, 8.8f, text, on);
                Ui.registerControl(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, "chip " + ModeSetting.displayName(this.values[i]));
            }
        }

        @Override
        public boolean mouseDown(float mx, float my, int button) {
            if (!this.contains(mx, my) || button != 0) {
                return false;
            }
            for (int i = 0; i < this.values.length; ++i) {
                if (!(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 20.0f)) continue;
                if (this.setting.toggle(this.values[i])) {
                    ModSounds.toggle(this.setting.includes(this.values[i]));
                } else {
                    ModSounds.gui(Sfx.ERROR);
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
            for (int i = 0; i < this.values.length; ++i) {
                if (!(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 20.0f)) continue;
                boolean on = this.setting.includes(this.values[i]);
                String d = ModeSetting.description(this.values[i]);
                if (on && ((EnumSetSetting)this.setting).atLeastOne && this.setting.count() <= 1) {
                    return "The last one stays: pick another first";
                }
                return (on ? "In the set (click to take it out)" : "Not in the set (click to add it)") + (d.isEmpty() ? "" : ": " + d);
            }
            return this.setting.getDescription();
        }
    }
}


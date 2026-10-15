/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill;

import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.EnumChoices;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.StringListSetting;

final class StyleSetSetting
extends StringListSetting
implements HasWidget,
EnumChoices {
    StyleSetSetting(String id, String name, String description) {
        super(id, name, description, StyleSetSetting.allNames());
    }

    @Override
    public Enum<?>[] choices() {
        return KillStyle.values();
    }

    private static String[] allNames() {
        KillStyle[] all = KillStyle.values();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; ++i) {
            names[i] = all[i].name();
        }
        return names;
    }

    boolean includes(KillStyle style) {
        return this.contains(style.name());
    }

    void toggle(KillStyle style) {
        if (this.includes(style)) {
            this.remove(style.name());
        } else {
            this.add(style.name());
        }
    }

    @Override
    public boolean showInMenu() {
        return true;
    }

    @Override
    public Widget createWidget() {
        return new SetWidget(this);
    }

    private static final class SetWidget
    extends Widget {
        private static final float CHIP_H = 20.0f;
        private static final float GAP = 5.0f;
        private static final float TEXT = 8.8f;
        private static final float PILL_TEXT = 5.6f;
        private final StyleSetSetting setting;
        private final KillStyle[] styles = KillStyle.values();
        private final float[] chipX = new float[this.styles.length];
        private final float[] chipY = new float[this.styles.length];
        private final float[] chipW = new float[this.styles.length];
        private final float[] chipHover = new float[this.styles.length];
        private float chipsH = 20.0f;

        SetWidget(StyleSetSetting setting) {
            this.setting = setting;
        }

        @Override
        public float height() {
            return 22.0f + this.chipsH + 6.0f;
        }

        @Override
        public boolean isVisible() {
            return this.setting.isVisible();
        }

        private static boolean isNew(KillStyle s) {
            return s.isNew() && !MenuMemory.seen("card.kill_effects." + s.name());
        }

        private static float pillW() {
            return Ui.widthBold("NEW", 5.6f) + 8.0f;
        }

        private void layout() {
            float cx = this.x;
            float cy = this.y + 22.0f;
            for (int i = 0; i < this.styles.length; ++i) {
                float cw = Ui.width(this.styles[i].displayName(), 8.8f) + 18.0f + (SetWidget.isNew(this.styles[i]) ? SetWidget.pillW() + 4.0f : 0.0f);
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
            Ui.text(this.setting.getName(), this.x, this.y + 4.0f, 10.0f, Theme.TEXT);
            int n = 0;
            for (KillStyle s : this.styles) {
                n += this.setting.includes(s) ? 1 : 0;
            }
            String note = n == 0 ? "none: the selected style plays" : n + " of " + this.styles.length;
            Ui.text(note, this.x + this.w - Ui.width(note, 7.8f), this.y + 5.5f, 7.8f, Theme.TEXT_MUTED);
            for (int i = 0; i < this.styles.length; ++i) {
                boolean over = mx >= this.chipX[i] && mx < this.chipX[i] + this.chipW[i] && my >= this.chipY[i] && my < this.chipY[i] + 20.0f;
                this.chipHover[i] = Easing.approach(this.chipHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
                boolean on = this.setting.includes(this.styles[i]);
                if (on) {
                    Ui.roundRect(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, ColorUtil.lerp(Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, this.chipHover[i]));
                    Ui.accentOutline(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, 0.9f, accent);
                } else {
                    Ui.surface(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.chipHover[i]));
                }
                int text = on ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_MUTED, Theme.TEXT_DIM, this.chipHover[i]);
                Ui.textMiddle(this.styles[i].displayName(), this.chipX[i] + 9.0f, this.chipY[i] + 10.0f, 8.8f, text, on);
                if (!SetWidget.isNew(this.styles[i])) continue;
                float pw = SetWidget.pillW();
                float ph = 10.0f;
                float px = this.chipX[i] + this.chipW[i] - 9.0f - pw + 4.0f;
                float py = this.chipY[i] + (20.0f - ph) / 2.0f;
                Ui.roundRect(px, py, pw, ph, ph / 2.0f, ColorUtil.withAlpha(accent, 0.92f));
                Ui.textMiddle("NEW", px + 4.0f, py + ph / 2.0f, 5.6f, -1, true);
            }
        }

        @Override
        public boolean mouseDown(float mx, float my, int button) {
            if (!this.contains(mx, my) || button != 0) {
                return false;
            }
            for (int i = 0; i < this.styles.length; ++i) {
                if (!(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 20.0f)) continue;
                this.setting.toggle(this.styles[i]);
                return true;
            }
            return true;
        }

        @Override
        public String tooltip(float mx, float my) {
            if (!this.contains(mx, my)) {
                return null;
            }
            for (int i = 0; i < this.styles.length; ++i) {
                if (!(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 20.0f)) continue;
                return (this.setting.includes(this.styles[i]) ? "In the set: " : "Not in the set: ") + this.styles[i].description();
            }
            return this.setting.getDescription();
        }
    }
}


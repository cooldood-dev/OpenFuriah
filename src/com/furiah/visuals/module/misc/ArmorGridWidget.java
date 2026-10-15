/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.misc;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.ToggleWidget;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.misc.MiscHooks;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.sound.ModSounds;
import java.util.Locale;

final class ArmorGridWidget
extends Widget {
    private static final String[] COLUMNS = new String[]{"Me", "Others"};
    private final MiscModule module;
    private final float[][] knob = new float[4][2];
    private final float[][] glow = new float[4][2];

    ArmorGridWidget(MiscModule module) {
        this.module = module;
        for (float[] row : this.knob) {
            row[1] = -1.0f;
            row[0] = -1.0f;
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

    private float columnX(int who) {
        float right = this.x + this.w - ArmorGridWidget.switchW();
        return who == 1 ? right : right - (Density.compact() ? 46.0f : 56.0f);
    }

    private float rowY(int piece) {
        return this.y + ArmorGridWidget.headH() + (float)piece * ArmorGridWidget.rowH();
    }

    private float noteH() {
        return MiscHooks.armorHooked() ? 0.0f : 13.0f;
    }

    @Override
    public float height() {
        return ArmorGridWidget.headH() + 4.0f * ArmorGridWidget.rowH() + this.noteH() + 3.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float sw = ArmorGridWidget.switchW();
        float sh = ArmorGridWidget.switchH();
        float hy = this.y + ArmorGridWidget.headH() / 2.0f;
        float firstColumn = this.columnX(0) + sw / 2.0f - Ui.width(COLUMNS[0], 7.6f) / 2.0f;
        Ui.textMiddle(Ui.ellipsize("Hide Armor", 10.0f, Math.max(10.0f, firstColumn - this.x - 8.0f), false), this.x, hy, 10.0f, Theme.TEXT, false);
        for (int who = 0; who < 2; ++who) {
            float cw = Ui.width(COLUMNS[who], 7.6f);
            Ui.textMiddle(COLUMNS[who], this.columnX(who) + sw / 2.0f - cw / 2.0f, hy, 7.6f, Theme.TEXT_DIM, false);
        }
        float ts = Density.dense() ? 7.6f : 8.4f;
        for (int p = 0; p < 4; ++p) {
            float cy = this.rowY(p) + ArmorGridWidget.rowH() / 2.0f;
            boolean any = this.module.cell(p, true) || this.module.cell(p, false);
            float room = this.columnX(0) - this.x - 18.0f;
            Ui.textMiddle(Ui.ellipsize(MiscModule.PIECES[p], ts, room, false), this.x + 10.0f, cy, ts, any ? Theme.TEXT : Theme.TEXT_DIM, false);
            for (int who = 0; who < 2; ++who) {
                boolean on = this.module.cell(p, who == 0);
                this.knob[p][who] = this.knob[p][who] < 0.0f ? (on ? 1.0f : 0.0f) : Easing.approach(this.knob[p][who], on ? 1.0f : 0.0f, 18.0f, dt);
                float sx = this.columnX(who);
                float sy = cy - sh / 2.0f;
                boolean over = mx >= sx - 4.0f && mx < sx + sw + 4.0f && my >= sy - 3.0f && my < sy + sh + 3.0f;
                this.glow[p][who] = Easing.approach(this.glow[p][who], over ? 1.0f : 0.0f, 16.0f, dt);
                if (this.glow[p][who] > 0.01f) {
                    Ui.roundRect(sx - 3.0f, sy - 2.0f, sw + 6.0f, sh + 4.0f, (sh + 4.0f) / 2.0f, ColorUtil.withAlpha(Theme.TEXT, 0.06f * this.glow[p][who]));
                }
                ToggleWidget.drawSwitch(sx, sy, sw, sh, this.knob[p][who], accent);
            }
        }
        if (!MiscHooks.armorHooked()) {
            float ny = this.rowY(4) + 2.0f;
            Ui.text(Ui.ellipsize("Its game hooks could not be installed here: armor shows as usual.", 7.4f, this.w, false), this.x, ny, 7.4f, Theme.DANGER);
        }
    }

    private int[] cellAt(float mx, float my) {
        float sw = ArmorGridWidget.switchW();
        float sh = ArmorGridWidget.switchH();
        for (int p = 0; p < 4; ++p) {
            float cy = this.rowY(p) + ArmorGridWidget.rowH() / 2.0f;
            for (int who = 0; who < 2; ++who) {
                float sx = this.columnX(who);
                float sy = cy - sh / 2.0f;
                if (!(mx >= sx - 4.0f) || !(mx < sx + sw + 4.0f) || !(my >= sy - 3.0f) || !(my < sy + sh + 3.0f)) continue;
                return new int[]{p, who};
            }
        }
        return null;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        int[] c = this.cellAt(mx, my);
        if (c != null) {
            BooleanSetting cell;
            cell.set(!(cell = this.module.hide[c[0]][c[1]]).get());
            if (cell.get() && !this.module.armorOn.get()) {
                this.module.armorOn.set(true);
            }
            ModSounds.toggle(cell.get());
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        int[] c = this.cellAt(mx, my);
        if (c == null) {
            return this.contains(mx, my) ? "Hide pieces of armor: only the look, the armor still counts" : null;
        }
        String piece = MiscModule.PIECES[c[0]].toLowerCase(Locale.ROOT);
        boolean on = this.module.cell(c[0], c[1] == 0);
        if (c[1] == 0) {
            return "Your " + piece + ": " + (on ? "hidden" : "shown") + " (in third person and the inventory)";
        }
        return "Other players' " + piece + ": " + (on ? "hidden" : "shown") + " (on your screen only)";
    }
}


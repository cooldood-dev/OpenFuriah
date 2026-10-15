/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.weapons.InspectWeightsSetting;
import com.furiah.visuals.module.weapons.Inspects;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.List;

final class InspectWeightsWidget
extends Widget {
    private static final float TITLE = 22.0f;
    private static final float ROW = 24.0f;
    private static final float PILL_W = 24.0f;
    private static final float PILL_H = 15.0f;
    private final WeaponsModule module;
    private final InspectWeightsSetting setting;
    private final WeaponDef def;
    private float[] rowHover = new float[0];

    InspectWeightsWidget(WeaponsModule module, InspectWeightsSetting setting, WeaponDef def) {
        this.module = module;
        this.setting = setting;
        this.def = def;
    }

    @Override
    public float height() {
        int n = this.setting.inspects().size();
        return 22.0f + (n == 0 ? 16.0f : (float)n * 24.0f) + 4.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private float rowY(int i) {
        return this.y + 22.0f + (float)i * 24.0f;
    }

    private float pillsX() {
        return this.x + this.w - 81.0f - 26.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        List<String> inspects = this.setting.inspects();
        if (this.rowHover.length != inspects.size()) {
            this.rowHover = new float[inspects.size()];
        }
        Ui.text(this.setting.getName(), this.x, this.y + 4.0f, 10.0f, Theme.TEXT);
        String head = "How often";
        Ui.text(head, this.pillsX() + 39.0f - Ui.width(head, 7.0f) / 2.0f, this.y + 7.0f, 7.0f, Theme.TEXT_MUTED);
        if (inspects.isEmpty()) {
            Ui.text("This weapon has no inspects.", this.x, this.y + 22.0f + 2.0f, 8.4f, Theme.TEXT_MUTED);
            return;
        }
        for (int i = 0; i < inspects.size(); ++i) {
            String id = inspects.get(i);
            int weight = this.setting.weight(id);
            boolean on = weight > 0;
            float ry = this.rowY(i);
            boolean over = mx >= this.x && mx < this.x + this.w && my >= ry && my < ry + 24.0f - 3.0f;
            this.rowHover[i] = Easing.approach(this.rowHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            Ui.surface(this.x, ry, this.w, 21.0f, 6.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.rowHover[i]));
            float bx = this.x + 7.0f;
            float by = ry + 10.5f - 5.5f;
            if (on) {
                Ui.roundRect(bx, by, 11.0f, 11.0f, 3.0f, accent | 0xFF000000);
                Ui.textMiddle("\u2713", bx + 2.0f, by + 5.5f, 8.0f, -1, true);
            } else {
                Ui.outline(bx, by, 11.0f, 11.0f, 3.0f, 1.0f, Theme.OUTLINE_HOVER);
            }
            Ui.textMiddle(Inspects.displayName(id), bx + 18.0f, ry + 10.5f, 8.8f, on ? Theme.TEXT : Theme.TEXT_DIM, false);
            float px = this.pillsX();
            float py = ry + 3.0f;
            for (int k = 1; k <= 3; ++k) {
                boolean overPill;
                boolean lit = on && weight == k;
                boolean bl = overPill = mx >= px && mx < px + 24.0f && my >= py && my < py + 15.0f;
                if (lit) {
                    Ui.roundRect(px, py, 24.0f, 15.0f, 7.5f, Theme.ACCENT_SOFT);
                    Ui.accentOutline(px, py, 24.0f, 15.0f, 7.5f, 0.9f, accent);
                } else {
                    Ui.roundRect(px, py, 24.0f, 15.0f, 7.5f, overPill ? Theme.SURFACE_HOVER : Theme.PILL);
                }
                String label = k + "\u00d7";
                Ui.textMiddle(label, px + 12.0f - Ui.width(label, 7.6f) / 2.0f, py + 7.5f, 7.6f, lit ? Theme.TEXT : Theme.TEXT_MUTED, lit);
                px += 27.0f;
            }
            float playX = this.x + this.w - 20.0f;
            float pcx = playX + 9.0f;
            float pcy = ry + 10.5f;
            boolean overPlay = mx >= playX && mx < this.x + this.w && my >= ry && my < ry + 24.0f - 3.0f;
            Ui.circle(pcx, pcy, 6.5f, overPlay ? Theme.ACCENT_SOFT_HOVER : Theme.PILL);
            IslandIcons.drawPlay(pcx + 0.7f, pcy, 8.4f, overPlay ? Theme.TEXT : Theme.TEXT_DIM);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            return false;
        }
        List<String> inspects = this.setting.inspects();
        for (int i = 0; i < inspects.size(); ++i) {
            float ry = this.rowY(i);
            if (my < ry || my >= ry + 24.0f - 3.0f) continue;
            String id = inspects.get(i);
            if (mx >= this.x + this.w - 20.0f) {
                if (this.module.previewInspect(this.def, id)) {
                    ModSounds.gui(Sfx.CLICK);
                } else {
                    ModSounds.gui(Sfx.ERROR);
                }
                return true;
            }
            float px = this.pillsX();
            if (mx >= px && mx < px + 81.0f) {
                int k = 1 + (int)((mx - px) / 27.0f);
                this.setting.setWeight(id, Math.min(3, k));
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
            boolean on = this.setting.weight(id) > 0;
            this.setting.setWeight(id, on ? 0 : 1);
            ModSounds.gui(on ? Sfx.TOGGLE_OFF : Sfx.TOGGLE_ON);
            return true;
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        List<String> inspects = this.setting.inspects();
        for (int i = 0; i < inspects.size(); ++i) {
            float ry = this.rowY(i);
            if (my < ry || my >= ry + 24.0f - 3.0f) continue;
            if (mx >= this.x + this.w - 20.0f) {
                return "Plays it in the preview above";
            }
            if (mx >= this.pillsX() && mx < this.pillsX() + 81.0f) {
                return "How often it comes up next to the others (Order: Random)";
            }
            return this.setting.weight(inspects.get(i)) > 0 ? "Plays: click to leave it out" : "Left out: click to play it again";
        }
        return this.setting.getDescription();
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.sky;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

final class SkyToolsWidget
extends Widget {
    private static final float ROW = 26.0f;
    private static final float CHIP_H = 18.0f;
    private static final float CHIP_GAP = 5.0f;
    private static final float MIN_CHIP_W = 112.0f;
    private static final float LABEL = 8.8f;
    private static final long ARMED_MS = 3000L;
    private static final long MESSAGE_MS = 4000L;
    private static final int APPLY = 1;
    private static final int RESET = 2;
    private final SkyModule module;
    private final Pill copyPill = new Pill();
    private final Pill allPill = new Pill();
    private final Pill resetPill = new Pill();
    private final SkyStyle[] values = SkyStyle.values();
    private final float[] chipHover = new float[this.values.length];
    private boolean picking;
    private float pickOpen;
    private int armed;
    private long armedUntil;
    private String message;
    private long messageAt;
    private float rowH = 26.0f;

    SkyToolsWidget(SkyModule module) {
        this.module = module;
    }

    void showForTest(boolean copyList, boolean armApply) {
        this.picking = copyList;
        this.armed = armApply ? 1 : 0;
        this.armedUntil = System.currentTimeMillis() + 60000L;
    }

    private int columns() {
        return Math.max(2, Math.min(5, (int)((this.w + 5.0f) / 117.0f)));
    }

    private int chipRows() {
        int cols = this.columns();
        return (this.values.length - 1 + cols - 1) / cols;
    }

    private float chipsHeight() {
        return (float)this.chipRows() * 23.0f + 4.0f;
    }

    private boolean showsMessage() {
        return this.message != null && ClientClock.millis() - this.messageAt < 4000L;
    }

    @Override
    public float height() {
        return this.rowH + this.chipsHeight() * this.pickOpen + (this.showsMessage() ? 13.0f : 0.0f) + 4.0f;
    }

    private String copyLabel() {
        return this.picking ? "Close" : "Copy from\u2026";
    }

    private String allLabel() {
        return this.armed == 1 ? "Click again: all " + this.values.length + " skies" : "Apply to all skies";
    }

    private String resetLabel() {
        return this.armed == 2 ? "Click again to reset" : "Reset this sky";
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.module.tools = this;
        long now = System.currentTimeMillis();
        if (this.armed != 0 && now > this.armedUntil) {
            this.armed = 0;
        }
        this.pickOpen = Easing.approach(this.pickOpen, this.picking ? 1.0f : 0.0f, 14.0f, dt);
        SkyStyle sky = (SkyStyle)this.module.style.get();
        String c = this.copyLabel();
        String a = this.allLabel();
        String r = this.resetLabel();
        float cw = Ui.width(c, 8.8f) + 20.0f;
        float aw = Ui.width(a, 8.8f) + 20.0f;
        float rw = Ui.width(r, 8.8f) + 20.0f;
        float buttons = cw + aw + rw + 12.0f;
        String lead = "Settings of ";
        float labelW = Ui.width(lead, 8.8f) + Ui.widthBold(sky.displayName(), 8.8f) + 14.0f;
        boolean wrap = labelW + buttons + 10.0f > this.w;
        float by = wrap ? this.y + 26.0f : this.y + 2.0f;
        float bx = wrap ? this.x : this.x + this.w - buttons;
        Pill[] pills = new Pill[]{this.copyPill, this.allPill, this.resetPill};
        String[] labels = new String[]{c, a, r};
        float[] widths = new float[]{cw, aw, rw};
        float px = bx;
        float py = by;
        for (int i = 0; i < 3; ++i) {
            if (wrap && px > this.x && px + widths[i] > this.x + this.w) {
                px = this.x;
                py += 24.0f;
            }
            pills[i].layout(px, py, labels[i]);
            px += widths[i] + 6.0f;
        }
        this.rowH = wrap ? py + 20.0f + 6.0f - this.y : 26.0f;
        float ty = this.y + 12.0f;
        Ui.textMiddle(lead, this.x, ty, 8.8f, Theme.TEXT_DIM, false);
        float nx = this.x + Ui.width(lead, 8.8f);
        Ui.textMiddle(sky.displayName(), nx, ty, 8.8f, Theme.TEXT, true);
        if (this.module.isModified(sky)) {
            float dx = nx + Ui.widthBold(sky.displayName(), 8.8f) + 7.0f;
            Ui.circle(dx, ty, 2.6f, accent | 0xFF000000);
        }
        this.copyPill.draw(c, mx, my, dt, accent, this.picking, true);
        this.allPill.draw(a, mx, my, dt, accent, this.armed == 1, true);
        this.resetPill.draw(r, mx, my, dt, accent, this.armed == 2, true);
        float cy = this.y + this.rowH;
        if (this.showsMessage()) {
            Ui.textHeavy(Ui.ellipsizeHeavy(this.message, 8.2f, this.w), this.x, cy + 1.0f, 8.2f, accent | 0xFF000000);
            cy += 13.0f;
        }
        if (this.pickOpen > 0.01f) {
            Ui.pushAlpha(this.pickOpen);
            int cols = this.columns();
            float chipW = (this.w - 5.0f * (float)(cols - 1)) / (float)cols;
            int slot = 0;
            for (int i = 0; i < this.values.length; ++i) {
                SkyStyle s = this.values[i];
                if (s == sky) continue;
                float chx = this.x + (float)(slot % cols) * (chipW + 5.0f);
                float chy = cy + 2.0f + (float)(slot / cols) * 23.0f;
                ++slot;
                boolean over = this.picking && mx >= chx && mx < chx + chipW && my >= chy && my < chy + 18.0f;
                this.chipHover[i] = Easing.approach(this.chipHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
                Ui.surface(chx, chy, chipW, 18.0f, 9.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.chipHover[i]));
                Ui.gradientH(chx + 5.0f, chy + 5.0f, 8.0f, 8.0f, 4.0f, s.colorA | 0xFF000000, s.colorB | 0xFF000000);
                int text = ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.35f + 0.65f * this.chipHover[i]);
                Ui.textMiddle(Ui.ellipsize(s.displayName(), 8.2f, chipW - 32.0f, false), chx + 18.0f, chy + 9.0f, 8.2f, text, false);
                if (!this.module.isModified(s)) continue;
                Ui.circle(chx + chipW - 8.0f, chy + 9.0f, 2.2f, accent | 0xFF000000);
            }
            Ui.popAlpha();
        }
    }

    private SkyStyle chipAt(float mx, float my) {
        if (!this.picking || this.pickOpen < 0.9f) {
            return null;
        }
        SkyStyle sky = (SkyStyle)this.module.style.get();
        int cols = this.columns();
        float chipW = (this.w - 5.0f * (float)(cols - 1)) / (float)cols;
        float cy = this.y + this.rowH + (this.showsMessage() ? 13.0f : 0.0f);
        int slot = 0;
        for (SkyStyle s : this.values) {
            if (s == sky) continue;
            float chx = this.x + (float)(slot % cols) * (chipW + 5.0f);
            float chy = cy + 2.0f + (float)(slot / cols) * 23.0f;
            ++slot;
            if (!(mx >= chx) || !(mx < chx + chipW) || !(my >= chy) || !(my < chy + 18.0f)) continue;
            return s;
        }
        return null;
    }

    private void say(String text) {
        this.message = text;
        this.messageAt = ClientClock.millis();
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            this.armed = 0;
            return false;
        }
        if (button != 0) {
            return true;
        }
        SkyStyle sky = (SkyStyle)this.module.style.get();
        if (this.copyPill.contains(mx, my)) {
            this.picking = !this.picking;
            this.armed = 0;
            ModSounds.gui(Sfx.DROPDOWN);
            return true;
        }
        if (this.allPill.contains(mx, my)) {
            if (this.armed == 1) {
                this.armed = 0;
                this.module.applyToAll(sky);
                this.say("Every sky now has " + sky.displayName() + "'s settings (their own options stay).");
                ModSounds.gui(Sfx.SUCCESS);
            } else {
                this.armed = 1;
                this.armedUntil = System.currentTimeMillis() + 3000L;
                ModSounds.gui(Sfx.CONFIRM);
            }
            return true;
        }
        if (this.resetPill.contains(mx, my)) {
            if (this.armed == 2) {
                this.armed = 0;
                this.module.resetSky(sky);
                this.say(sky.displayName() + " is back to its defaults.");
                ModSounds.gui(Sfx.SUCCESS);
            } else {
                this.armed = 2;
                this.armedUntil = System.currentTimeMillis() + 3000L;
                ModSounds.gui(Sfx.CONFIRM);
            }
            return true;
        }
        SkyStyle from = this.chipAt(mx, my);
        if (from != null) {
            this.module.copyInto(from, sky);
            this.picking = false;
            this.armed = 0;
            this.say(sky.displayName() + " now has " + from.displayName() + "'s settings (its own options stay).");
            ModSounds.gui(Sfx.SELECT);
            return true;
        }
        this.armed = 0;
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        SkyStyle sky = (SkyStyle)this.module.style.get();
        if (this.copyPill.contains(mx, my)) {
            return this.picking ? "Closes the list of skies" : "Gives " + sky.displayName() + " another sky's settings: motion, colors, when and where, stars, clouds, music, quality (not a sky's own options)";
        }
        if (this.allPill.contains(mx, my)) {
            return this.armed == 1 ? "Every sky takes " + sky.displayName() + "'s settings (their own options stay)" : "Gives every sky " + sky.displayName() + "'s settings; click twice";
        }
        if (this.resetPill.contains(mx, my)) {
            return "Puts " + sky.displayName() + " back to its defaults, its own options too; click twice";
        }
        SkyStyle chip = this.chipAt(mx, my);
        if (chip != null) {
            return "Copy " + chip.displayName() + "'s settings into " + sky.displayName() + (this.module.isModified(chip) ? " (changed from its defaults)" : "");
        }
        if (my < this.y + 26.0f && this.module.isModified(sky)) {
            return sky.displayName() + "'s settings differ from its defaults";
        }
        return null;
    }
}


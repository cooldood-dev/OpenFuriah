/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.settings.GameSettings
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.crosshair.CrosshairElement;
import com.furiah.visuals.module.ui.crosshair.CrosshairProfiles;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;

final class CrosshairProfilesWidget
extends RowWidget {
    private static final float CHIP_H = 20.0f;
    private static final float GAP = 6.0f;
    private static final float TEXT = 8.8f;
    private static final float LINE = 13.0f;
    private final CrosshairElement element;
    private final Pill save = new Pill();
    private final Pill copy = new Pill();
    private final Pill paste = new Pill();
    private float[] hovers = new float[0];
    private float[] chipX = new float[0];
    private float[] chipY = new float[0];
    private float[] chipW = new float[0];
    private float buttonsY;
    private float messageY;

    CrosshairProfilesWidget(CrosshairElement element) {
        this.element = element;
    }

    private float layoutChips() {
        List<String> names = this.element.profiles.names();
        if (this.chipX.length != names.size()) {
            this.chipX = new float[names.size()];
            this.chipY = new float[names.size()];
            this.chipW = new float[names.size()];
            this.hovers = new float[names.size()];
        }
        float cx = this.x;
        float cy = this.y;
        for (int i = 0; i < names.size(); ++i) {
            float cw = Ui.width(names.get(i), 8.8f) + 34.0f;
            if (cx > this.x && cx + cw > this.x + this.w) {
                cx = this.x;
                cy += 25.0f;
            }
            this.chipX[i] = cx;
            this.chipY[i] = cy;
            this.chipW[i] = cw;
            cx += cw + 6.0f;
        }
        return names.isEmpty() ? 14.0f : cy - this.y + 20.0f;
    }

    @Override
    public float height() {
        return this.layoutChips() + 8.0f + 20.0f + 6.0f + 26.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float ty;
        CrosshairProfiles p = this.element.profiles;
        List<String> names = p.names();
        float chipsH = this.layoutChips();
        if (names.isEmpty()) {
            Ui.text("No profiles yet: Save keeps the whole setup, situational crosshairs included.", this.x, this.y + 2.0f, 8.0f, Theme.TEXT_MUTED);
        }
        int active = p.active();
        boolean modified = p.modified();
        for (int i = 0; i < names.size(); ++i) {
            boolean on;
            boolean over = mx >= this.chipX[i] && mx < this.chipX[i] + this.chipW[i] && my >= this.chipY[i] && my < this.chipY[i] + 20.0f;
            this.hovers[i] = Easing.approach(this.hovers[i], over ? 1.0f : 0.0f, 16.0f, dt);
            boolean bl = on = i == active;
            if (on) {
                Ui.roundRect(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, ColorUtil.lerp(Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, this.hovers[i]));
                Ui.accentOutline(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, 0.9f, accent);
            } else {
                Ui.surface(this.chipX[i], this.chipY[i], this.chipW[i], 20.0f, 10.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hovers[i]));
            }
            Ui.textMiddle(names.get(i), this.chipX[i] + 10.0f, this.chipY[i] + 10.0f, 8.8f, on ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hovers[i]), on);
            float right = this.chipX[i] + this.chipW[i] - 12.0f;
            if (this.hovers[i] > 0.05f) {
                Ui.textMiddle("\u00d7", right - 2.0f, this.chipY[i] + 10.0f - 0.5f, 10.0f, ColorUtil.withAlpha(-34182, this.hovers[i]), true);
                continue;
            }
            if (!on || !modified) continue;
            Ui.circle(right, this.chipY[i] + 10.0f, 2.6f, accent);
        }
        this.buttonsY = this.y + chipsH + 8.0f;
        float bx = this.x;
        bx += CrosshairProfilesWidget.pill(this.save, "Save", bx, this.buttonsY, mx, my, dt, accent, true) + 6.0f;
        bx += CrosshairProfilesWidget.pill(this.copy, "Copy Code", bx, this.buttonsY, mx, my, dt, accent, false) + 6.0f;
        CrosshairProfilesWidget.pill(this.paste, "Paste Code", bx, this.buttonsY, mx, my, dt, accent, false);
        this.messageY = ty = this.buttonsY + 20.0f + 6.0f;
        String msg = p.message();
        if (msg != null) {
            Ui.text(Ui.ellipsize(msg, 8.0f, this.w, false), this.x, ty, 8.0f, p.messageIsError() ? -34182 : Theme.TEXT_DIM);
        }
        int key = Keybinds.nextCrosshairProfile == null ? 0 : Keybinds.nextCrosshairProfile.func_151463_i();
        String keyName = key == 0 ? "not bound" : GameSettings.func_74298_c((int)key);
        Ui.text("Next crosshair profile: " + keyName + " (Options \u2192 Controls \u2192 Furiah's Visuals)", this.x, ty + 13.0f, 8.0f, Theme.TEXT_MUTED);
    }

    private static float pill(Pill p, String label, float px, float py, float mx, float my, float dt, int accent, boolean main) {
        float pw = p.layout(px, py, label);
        p.draw(label, mx, my, dt, accent, main, true);
        return pw;
    }

    private int chipAt(float mx, float my) {
        for (int i = 0; i < this.chipX.length; ++i) {
            if (!(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 20.0f)) continue;
            return i;
        }
        return -1;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        CrosshairProfiles p = this.element.profiles;
        int i = this.chipAt(mx, my);
        if (i >= 0) {
            if (mx >= this.chipX[i] + this.chipW[i] - 20.0f) {
                p.delete(i);
                ModSounds.gui(Sfx.TOGGLE_OFF);
            } else {
                p.load(i);
                ModSounds.gui(Sfx.SELECT);
            }
        } else if (this.save.contains(mx, my)) {
            p.save(p.nameSetting().get());
            ModSounds.gui(Sfx.SUCCESS);
        } else if (this.copy.contains(mx, my)) {
            String code = p.exportCode();
            GuiScreen.func_146275_d((String)code);
            ModSounds.gui(Sfx.CLICK);
            this.element.profiles.sayCopied(code.length());
        } else if (this.paste.contains(mx, my)) {
            String msg = p.importCode(GuiScreen.func_146277_j(), false);
            ModSounds.gui(p.messageIsError() ? Sfx.ERROR : Sfx.SUCCESS);
            if (msg == null) {
                return true;
            }
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        int i = this.chipAt(mx, my);
        if (i >= 0) {
            return mx >= this.chipX[i] + this.chipW[i] - 20.0f ? "Delete this profile" : "Load this profile";
        }
        if (this.save.contains(mx, my)) {
            return "Saves the whole setup as a profile (the name above; a profile with that name is updated)";
        }
        if (this.copy.contains(mx, my)) {
            return "Copies the whole setup as a code to share";
        }
        if (this.paste.contains(mx, my)) {
            return "Loads a crosshair code from the clipboard";
        }
        String msg = this.element.profiles.message();
        if (msg != null && my >= this.messageY - 2.0f && my < this.messageY + 13.0f - 2.0f && Ui.width(msg, 8.0f) > this.w) {
            return msg;
        }
        return null;
    }
}


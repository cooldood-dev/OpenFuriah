/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.Popover;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.ToggleWidget;
import com.furiah.visuals.module.misc.skins.SkinLibrary;
import com.furiah.visuals.module.misc.skins.Skins;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

final class AccountConfirmPopover
extends Popover {
    private static final float PAD = 10.0f;
    private static final float W = 270.0f;
    private static final String TITLE = "Set as your account skin?";
    private static final String[] LINES = new String[]{"This changes your skin for everyone. Other", "players see it after you rejoin a server."};
    private final Skins skins;
    private final SkinLibrary.Entry entry;
    private final Pill cancel = new Pill();
    private final Pill go = new Pill();
    private boolean dontAsk;
    private float knob;
    private float boxX;
    private float boxY;

    AccountConfirmPopover(Skins skins, SkinLibrary.Entry entry) {
        this.skins = skins;
        this.entry = entry;
    }

    @Override
    protected float preferredW() {
        return 270.0f;
    }

    @Override
    protected float preferredH() {
        return 34.0f + (float)LINES.length * 11.0f + 8.0f + 14.0f + 8.0f + 20.0f;
    }

    @Override
    protected void renderContent(float mx, float my, float dt, int accent) {
        float tx = this.x + 10.0f;
        float ty = this.y + 10.0f;
        Ui.textBold(Ui.ellipsize(TITLE, 9.6f, this.w - 20.0f, true), tx, ty, 9.6f, Theme.TEXT);
        ty += 14.0f;
        for (String line : LINES) {
            Ui.text(line, tx, ty, 8.2f, Theme.TEXT_DIM);
            ty += 11.0f;
        }
        this.boxX = tx;
        this.boxY = ty += 8.0f;
        this.knob = Easing.approach(this.knob, this.dontAsk ? 1.0f : 0.0f, 18.0f, dt);
        ToggleWidget.drawSwitch(this.boxX, this.boxY, 22.0f, 12.0f, this.knob, accent);
        Ui.registerControl(this.boxX, this.boxY, 22.0f, 12.0f, "don't ask again");
        Ui.textMiddle("Don't ask again", this.boxX + 28.0f, this.boxY + 6.0f, 8.2f, Theme.TEXT_DIM, false);
        float gw = Ui.width("Change my skin", 8.8f) + 20.0f;
        this.go.layout(this.x + this.w - 10.0f - gw, ty += 22.0f, "Change my skin");
        float cw = Ui.width("Cancel", 8.8f) + 20.0f;
        this.cancel.layout(this.go.x - 6.0f - cw, ty, "Cancel");
        this.cancel.draw("Cancel", mx, my, dt, accent, false, true);
        this.go.draw("Change my skin", mx, my, dt, accent, true, true);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            return false;
        }
        if (mx >= this.boxX - 2.0f && mx < this.boxX + 120.0f && my >= this.boxY - 2.0f && my < this.boxY + 14.0f) {
            this.dontAsk = !this.dontAsk;
            ModSounds.toggle(this.dontAsk);
            return true;
        }
        if (this.cancel.contains(mx, my)) {
            ModSounds.gui(Sfx.CLICK);
            Popovers.close(this);
            return true;
        }
        if (this.go.contains(mx, my)) {
            if (this.dontAsk) {
                this.skins.askBeforeAccount.set(false);
            }
            Popovers.close(this);
            ModSounds.gui(Sfx.CONFIRM);
            this.skins.uploadToAccount(this.entry);
            return true;
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.go.contains(mx, my)) {
            return "Uploads " + this.entry.name + " to your Minecraft account (Mojang's servers)";
        }
        if (mx >= this.boxX - 2.0f && mx < this.boxX + 120.0f && my >= this.boxY - 2.0f && my < this.boxY + 14.0f) {
            return "Turns Ask Before Changing My Account Skin off (Misc \u203a Skins \u203a Account)";
        }
        return null;
    }
}


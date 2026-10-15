/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.misc.skins.AccountUpload;
import com.furiah.visuals.module.misc.skins.Skins;
import net.minecraft.client.Minecraft;

final class AccountWidget
extends Widget {
    private final Skins skins;

    AccountWidget(Skins skins) {
        this.skins = skins;
    }

    @Override
    public float height() {
        return this.skins.accountMessage() != null ? 44.0f : 32.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float ts = Density.text();
        float ss = Density.small();
        String name = Minecraft.func_71410_x().func_110432_I().func_111285_a();
        Ui.text(Ui.ellipsize("Signed in as " + name, ts, this.w, false), this.x, this.y + 2.0f, ts, Theme.TEXT);
        String why = AccountUpload.unavailable();
        String line = why == null ? "Account uploads work here: \"Set as my account skin\u2026\" on a standard skin's card" : why;
        Ui.circle(this.x + 3.0f, this.y + 18.0f, 2.4f, why == null ? accent : Theme.TEXT_MUTED);
        Ui.text(Ui.ellipsize(line, ss, this.w - 10.0f, false), this.x + 10.0f, this.y + 14.0f, ss, Theme.TEXT_DIM);
        String m = this.skins.accountMessage();
        if (m != null) {
            Ui.text(Ui.ellipsize(m, ss, this.w, false), this.x, this.y + 28.0f, ss, this.skins.accountMessageIsError() ? Theme.DANGER : accent);
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        return "Your session's token is read only when you confirm an upload, and is sent only to Mojang (api.minecraftservices.com)";
    }
}


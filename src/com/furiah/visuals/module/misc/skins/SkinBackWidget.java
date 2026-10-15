/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.misc.skins.Skins;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

final class SkinBackWidget
extends Widget {
    private static final String LABEL = "Back to my account skin";
    private final Skins skins;
    private final Pill pill = new Pill();

    SkinBackWidget(Skins skins) {
        this.skins = skins;
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() + 2.0f : 28.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float py = this.y + (this.height() - 20.0f) / 2.0f;
        float pw = this.pill.layout(this.x, py, LABEL);
        this.pill.draw(LABEL, mx, my, dt, accent, false, true);
        String note = "Everyone sees your account's skin again; this one stays in the library";
        float nx = this.x + pw + 10.0f;
        if (this.w - pw - 10.0f > 60.0f) {
            Ui.textMiddle(Ui.ellipsize(note, Density.small(), this.w - pw - 10.0f, false), nx, this.y + this.height() / 2.0f, Density.small(), Theme.TEXT_MUTED, false);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.pill.contains(mx, my)) {
            this.skins.wearAccount();
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        return this.contains(mx, my);
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.pill.contains(mx, my) ? "Turns Use a Custom Skin off: your account's skin shows again" : null;
    }
}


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

final class ClearSearchesWidget
extends Widget {
    private static final String LABEL = "Clear recent searches";
    private final Skins skins;
    private final Pill pill = new Pill();

    ClearSearchesWidget(Skins skins) {
        this.skins = skins;
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() + 2.0f : 28.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        int n = this.skins.library().recent().size();
        float py = this.y + (this.height() - 20.0f) / 2.0f;
        float pw = this.pill.layout(this.x, py, LABEL);
        this.pill.draw(LABEL, mx, my, dt, accent, false, n > 0);
        String note = n == 0 ? "None kept" : (n == 1 ? "1 name kept" : n + " names kept");
        Ui.textMiddle(note, this.x + pw + 10.0f, this.y + this.height() / 2.0f, Density.small(), Theme.TEXT_MUTED, false);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.pill.contains(mx, my)) {
            if (!this.skins.library().recent().isEmpty()) {
                this.skins.library().clearRecent();
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        return this.contains(mx, my);
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.pill.contains(mx, my) ? "Forgets the names under the search field (they are kept only on this computer)" : null;
    }
}


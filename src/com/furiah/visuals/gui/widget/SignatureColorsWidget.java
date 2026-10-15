/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.fx.style.Signature;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.setting.WidgetSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.function.BooleanSupplier;

public final class SignatureColorsWidget
extends Widget {
    private static final String LABEL = "Use signature colors";
    private final Source source;
    private final Pill pill = new Pill();

    public SignatureColorsWidget(Source source) {
        this.source = source;
    }

    public static WidgetSetting setting(final Source source) {
        return (WidgetSetting)((WidgetSetting)((WidgetSetting)new WidgetSetting("signatureColors", "Use Signature Colors", "Sets the picked style's colors back to its own (as Static colors), and its material back to the one it is made of; its other settings stay as they are."){

            @Override
            public Widget createWidget() {
                return new SignatureColorsWidget(source);
            }
        }.group("Colors")).keywords("signature", "default colors", "reset colors", "original colors")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return !source.selectedSignature().isEmpty();
            }
        });
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() + 2.0f : 28.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        Signature s = this.source.selectedSignature();
        boolean has = s.inUse();
        float py = this.y + (this.height() - 20.0f) / 2.0f;
        float pw = this.pill.layout(this.x, py, LABEL);
        this.pill.draw(LABEL, mx, my, dt, accent, false, !has);
        float cx = this.x + pw + 12.0f;
        float cy = this.y + this.height() / 2.0f;
        int[] colors = s.colors();
        float room = this.x + this.w - 4.6f - cx;
        float step = 11.0f;
        if (colors.length > 1 && (float)(colors.length - 1) * step > room) {
            step = Math.max(7.0f, room / (float)(colors.length - 1));
        }
        for (int c : colors) {
            Ui.circle(cx, cy, 4.6f, Theme.OUTLINE);
            Ui.circle(cx, cy, 3.8f, c | 0xFF000000);
            cx += step;
        }
        if (has && cx + 2.0f + Ui.width("In use", Density.small()) <= this.x + this.w) {
            Ui.textMiddle("In use", cx + 2.0f, cy, Density.small(), Theme.TEXT_MUTED, false);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.pill.contains(mx, my)) {
            Signature s = this.source.selectedSignature();
            if (!s.inUse()) {
                s.use();
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        return this.contains(mx, my);
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.pill.contains(mx, my)) {
            return null;
        }
        return "Sets " + this.source.selectedStyleName() + "'s colors back to its own, as Static colors" + (this.source.selectedSignature().hasMaterial() ? ", and its material back to the one it is made of" : "") + " (its other settings stay as they are)";
    }

    public static interface Source {
        public Signature selectedSignature();

        public String selectedStyleName();
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.ToggleWidget;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.particles.ParticlesModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import net.minecraft.client.Minecraft;

final class BurstTestWidget
extends Widget {
    private final ParticlesModule module;
    private final Pill burst = new Pill();
    private float knob = -1.0f;
    private float repeatHover;

    BurstTestWidget(ParticlesModule module) {
        this.module = module;
    }

    @Override
    public float height() {
        return 36.0f;
    }

    private float switchX() {
        return this.x + this.w - 28.0f;
    }

    private boolean overRepeat(float mx, float my) {
        float lx = this.switchX() - 8.0f - Ui.width("Repeat", 8.8f);
        return mx >= lx && mx < this.x + this.w && my >= this.y + 6.0f && my < this.y + 26.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.module.pageShown();
        boolean world = Minecraft.func_71410_x().field_71441_e != null;
        Ui.textMiddle("Burst Test", this.x, this.y + 10.0f, 10.0f, Theme.TEXT, false);
        String where = !world ? "Join a world to try it" : (TestDummy.get() != null ? "On the test dummy" : "Next to you (or on /furiah dummy)");
        Ui.text(where, this.x, this.y + 20.0f, 8.2f, Theme.TEXT_DIM);
        boolean on = this.module.isRepeating();
        this.knob = this.knob < 0.0f ? (on ? 1.0f : 0.0f) : Easing.approach(this.knob, on ? 1.0f : 0.0f, 18.0f, dt);
        this.repeatHover = Easing.approach(this.repeatHover, this.overRepeat(mx, my) ? 1.0f : 0.0f, 16.0f, dt);
        ToggleWidget.drawSwitch(this.switchX(), this.y + 8.5f, 28.0f, 15.0f, this.knob, accent);
        String label = "Repeat";
        Ui.textMiddle(label, this.switchX() - 8.0f - Ui.width(label, 8.8f), this.y + 16.0f, 8.8f, ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.repeatHover), false);
        String b = "Burst";
        this.burst.layout(this.switchX() - 18.0f - Ui.width(label, 8.8f) - (Ui.width(b, 8.8f) + 20.0f), this.y + 6.0f, b);
        this.burst.draw(b, mx, my, dt, accent, true, world);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            return false;
        }
        if (this.burst.contains(mx, my)) {
            this.module.burst();
        } else if (this.overRepeat(mx, my)) {
            this.module.setRepeating(!this.module.isRepeating());
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.burst.contains(mx, my)) {
            return "A crit and a sharpness burst, on your screen only (hidden types stay hidden)";
        }
        if (this.overRepeat(mx, my)) {
            return "A burst every second while this page is open";
        }
        return null;
    }
}


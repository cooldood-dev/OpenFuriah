/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.settings.KeyBinding
 *  org.lwjgl.input.Mouse
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.Popover;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.WeaponWheel;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.module.weapons.WheelRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Mouse;

final class WheelTryWidget
extends Widget {
    private final WeaponsModule module;
    private final Pill button = new Pill();

    WheelTryWidget(WeaponsModule module) {
        this.module = module;
    }

    @Override
    public float height() {
        return Density.compact() ? Density.row() + 6.0f : 28.0f;
    }

    @Override
    public boolean isVisible() {
        return this.module.wheelSettings.tryIt.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float h = this.height();
        float cy = this.y + h / 2.0f;
        String label = "Open the Wheel";
        this.button.layout(this.x + this.w - (Ui.width(label, 8.8f) + 20.0f), cy - 10.0f, label);
        this.animateHover(this.button.contains(mx, my), dt);
        float ts = Density.text();
        String name = Ui.ellipsize(this.module.wheelSettings.tryIt.getLabel(), ts, this.button.x - this.x - 10.0f, false);
        Ui.textMiddle(name, this.x, cy, ts, Theme.TEXT, false);
        float nw = Ui.width(name, ts) + 8.0f;
        String hint = "as in game: mouse, scroll, click";
        if (nw + Ui.width(hint, Density.small()) < this.button.x - this.x - 10.0f) {
            Ui.textMiddle(hint, this.x + nw, cy, Density.small(), Theme.TEXT_MUTED, false);
        }
        this.button.draw(label, mx, my, dt, accent, true, true);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.button.contains(mx, my)) {
            this.module.wheel.openInMenu();
            Popovers.open(new TryPopover(this.module), this.x, this.y, this.w, this.height());
            return true;
        }
        return false;
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.contains(mx, my) ? this.module.wheelSettings.tryIt.getDescription() : null;
    }

    static final class TryPopover
    extends Popover {
        private final WeaponsModule module;
        private boolean closing;
        private float lastMx = Float.NaN;
        private float lastMy = Float.NaN;

        TryPopover(WeaponsModule module) {
            this.module = module;
        }

        @Override
        protected float preferredW() {
            return 10.0f;
        }

        @Override
        protected float preferredH() {
            return 10.0f;
        }

        @Override
        protected void renderContent(float mx, float my, float dt, int accent) {
        }

        @Override
        public void render(float mx, float my, float dt, int accent) {
            WeaponWheel wheel = this.module.wheel;
            Minecraft mc = Minecraft.func_71410_x();
            float menuPx = Ui.px;
            float px = (float)mc.field_71440_d / 1080.0f;
            WheelRenderer r = wheel.renderer;
            boolean moved = !Float.isNaN(this.lastMx) && (mx != this.lastMx || my != this.lastMy);
            this.lastMx = mx;
            this.lastMy = my;
            if (moved && wheel.state == WeaponWheel.State.OPEN && r.radius > 0.0f && Mouse.isInsideWindow()) {
                float wx = mx * menuPx / px;
                float wy = my * menuPx / px;
                wheel.pointSelector((wx - r.cx) / r.radius, (wy - r.cy) / r.radius);
            }
            r.drawInMenu(menuPx);
            if (wheel.state == WeaponWheel.State.CLOSED && !this.closing) {
                this.closing = true;
                Popovers.close(this);
            }
        }

        @Override
        public boolean contains(float mx, float my) {
            return true;
        }

        @Override
        public boolean mouseDown(float mx, float my, int button) {
            WeaponWheel wheel = this.module.wheel;
            if (wheel.state != WeaponWheel.State.OPEN) {
                return true;
            }
            if (button == 0) {
                wheel.pickOrCancel();
            } else {
                wheel.cancel(true);
            }
            return true;
        }

        @Override
        public boolean wheel(float mx, float my, int wheel) {
            if (this.module.wheel.state == WeaponWheel.State.OPEN && wheel != 0) {
                this.module.wheel.scroll(wheel < 0 ? 1 : -1);
            }
            return true;
        }

        @Override
        public boolean wantsKeys() {
            return true;
        }

        @Override
        public boolean keyTyped(char c, int key) {
            KeyBinding kb = this.module.wheelSettings.key.binding();
            if (kb != null && key == kb.func_151463_i() && this.module.wheel.state == WeaponWheel.State.OPEN) {
                this.module.wheel.pickOrCancel();
            }
            return true;
        }

        @Override
        protected void closed() {
            this.module.wheel.closeInMenu();
        }
    }
}


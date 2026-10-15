/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.weapons.WeaponWheel;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.module.weapons.WheelContent;

public final class RadialWheel {
    private final WeaponWheel wheel;

    private RadialWheel(WeaponWheel wheel) {
        this.wheel = wheel;
    }

    public static RadialWheel create(WheelContent content) {
        Module m = FuriahsVisuals.instance.getModules().get("weapons");
        if (!(m instanceof WeaponsModule)) {
            return null;
        }
        return new RadialWheel(new WeaponWheel(((WeaponsModule)m).wheelSettings, content));
    }

    public void tick() {
        this.wheel.tick();
    }

    public void drawBackdrop() {
        if (this.wheel.showing() && !this.wheel.inMenu) {
            this.wheel.renderer.drawBackdropHud();
        }
    }

    public void drawHud() {
        if (this.wheel.showing() && !this.wheel.inMenu) {
            this.wheel.renderer.drawHud();
        }
    }

    public boolean showing() {
        return this.wheel.showing();
    }

    public boolean isOpen() {
        return this.wheel.isOpen();
    }

    public void cancel() {
        this.wheel.cancel(false);
    }

    public void keyForTest(Boolean down) {
        this.wheel.testKey = down;
    }

    public void scrollForTest(int dir) {
        this.wheel.scroll(dir);
    }

    public String describeForTest() {
        return this.wheel.describe();
    }

    public int litForTest() {
        return this.wheel.selected;
    }
}


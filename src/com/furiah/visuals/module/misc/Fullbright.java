/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.EntityRenderer
 *  net.minecraft.client.settings.GameSettings
 */
package com.furiah.visuals.module.misc;

import com.furiah.visuals.fx.look.LightBoost;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.ui.UiHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.settings.GameSettings;

final class Fullbright {
    static final float FULL_GAMMA = 12.0f;
    private static final float FADE_SECONDS = 0.25f;
    private final MiscModule misc;
    private float fade;
    private float built = Float.NaN;
    private boolean around;
    private boolean endSeen;
    private Boolean hooked;
    private boolean rebuilding;
    private boolean known;
    private boolean redirected;
    private boolean raised;
    private float saved;
    private int rebuilds;
    private int raisedRebuilds;

    Fullbright(MiscModule misc) {
        this.misc = misc;
    }

    boolean hooked() {
        if (this.hooked == null) {
            boolean redirect = UiHooks.installed("gamma", EntityRenderer.class);
            boolean startEnd = UiHooks.installed("lightmapStart", EntityRenderer.class) && UiHooks.installed("lightmapEnd", EntityRenderer.class);
            this.around |= !redirect;
            this.hooked = redirect || startEnd;
        }
        return this.hooked;
    }

    void frame(float dt) {
        float target;
        if (this.raised) {
            Minecraft.func_71410_x().field_71474_y.field_74333_Y = this.saved;
            this.raised = false;
            this.endSeen = false;
            this.around = false;
        }
        float f = target = this.misc.fullbrightActive() ? 1.0f : 0.0f;
        if (this.fade != target) {
            float step = dt / 0.25f;
            if (dt > 0.0f) {
                this.fade = this.fade < target ? Math.min(target, this.fade + step) : Math.max(target, this.fade - step);
            } else if (Minecraft.func_71410_x().field_71441_e == null) {
                this.fade = target;
            }
        }
        LightBoost.set(this.amount());
    }

    float amount() {
        return this.fade <= 0.0f ? 0.0f : this.fade * this.misc.fullbrightStrength();
    }

    float gamma(float real) {
        float a = this.amount();
        return a <= 0.0f ? real : real + (12.0f - real) * a;
    }

    boolean lightmapStart(Boolean needed) {
        float a = this.amount();
        boolean force = this.built != a;
        this.known = needed != null;
        this.rebuilding = !this.known || needed != false || force;
        this.redirected = false;
        if (this.rebuilding && a > 0.0f && this.around && this.endSeen) {
            GameSettings gs = Minecraft.func_71410_x().field_71474_y;
            this.saved = gs.field_74333_Y;
            this.raised = true;
            gs.field_74333_Y = this.gamma(this.saved);
        }
        return force && this.known && needed == false;
    }

    float gammaRead(float value) {
        this.redirected = true;
        return this.raised ? value : this.gamma(value);
    }

    void lightmapEnd() {
        float a;
        this.endSeen = true;
        boolean wasRaised = this.raised;
        if (this.raised) {
            Minecraft.func_71410_x().field_71474_y.field_74333_Y = this.saved;
            this.raised = false;
        }
        if (!this.rebuilding) {
            return;
        }
        this.rebuilding = false;
        if (Minecraft.func_71410_x().field_71441_e == null) {
            return;
        }
        ++this.rebuilds;
        if (wasRaised) {
            ++this.raisedRebuilds;
        }
        if ((a = this.amount()) > 0.0f && this.known && !this.around && !this.redirected) {
            this.around = true;
            this.built = Float.NaN;
            return;
        }
        this.built = a;
    }

    float[] stateForTest() {
        return new float[]{this.fade, this.amount(), this.gamma(0.5f), this.rebuilds, this.raisedRebuilds, this.around ? 1.0f : 0.0f};
    }

    void aroundForTest(boolean on) {
        this.around = on || !UiHooks.installed("gamma", EntityRenderer.class);
        this.built = Float.NaN;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.targetaura.effects;

import com.furiah.visuals.module.targetaura.AuraEffect;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class NeonIconEffect
extends AuraEffect {
    private static final int POWER_ON = 873;
    public final ModeSetting<Symbol> symbol = this.setting(new ModeSetting<Symbol>("neon.symbol", "Symbol", "The neon sign.", Symbol.class, Symbol.DOLLAR));
    public final ModeSetting<Placement> placement = this.setting(new ModeSetting<Placement>("neon.placement", "Position", "Where the sign hovers.", Placement.class, Placement.ABOVE));
    public final SliderSetting flicker = this.setting(new SliderSetting("neon.flicker", "Flicker", "How much the tube flickers.", 0.0, 1.0, 0.4, 0.05));
    public final BooleanSetting footRing = this.setting(new BooleanSetting("neon.ring", "Foot Ring", "Thin neon ring around the feet.", true));

    public NeonIconEffect(TargetAuraModule module) {
        super(module, EffectType.NEON_ICON, "neon", new ColorSetting("neon.color", "Color", "Neon color.", -12976278));
    }

    @Override
    public void render(EffectContext c) {
        double y;
        float sz = this.size(c);
        float inten = this.intensity(c);
        float spd = this.speed();
        int index = this.symbol.get().ordinal();
        float grow = Easing.outBack(Easing.clamp01(c.intro / 0.7f), 1.6f);
        float lit = NeonIconEffect.flicker(c, 0, this.flicker.getFloat()) * inten;
        double x = c.x;
        double z = c.z;
        if (this.placement.get() == Placement.ABOVE) {
            y = c.y + (double)c.height + 0.62 + 0.42 * (double)sz + 0.05 * (double)sz * Math.sin(c.time * 1.8 * (double)spd);
        } else {
            double dx = c.cam.posX - c.x;
            double dz = c.cam.posZ - c.z;
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len > 1.0E-6) {
                double out = (double)c.width * 0.5 + 0.35;
                x += dx / len * out;
                z += dz / len * out;
            }
            y = c.y + (double)c.height * 0.55 + 0.03 * Math.sin(c.time * 1.8 * (double)spd);
        }
        double quad = 0.62 * (double)sz * (double)grow / (double)0.64f;
        float sway = 0.05f * (float)Math.sin(c.time * 1.3 * (double)spd);
        int col = this.color(c, 0.5f);
        if (grow > 0.001f && lit > 0.003f) {
            Vfx.sprite(Textures.GLOW, x, y, z, quad * 1.15, 0.0f, NeonIconEffect.alpha(col, 0.2f * lit));
            Vfx.sprite(Textures.NEON_GLOW[index], x, y, z, quad, sway, NeonIconEffect.alpha(col, 0.85f * lit));
            Vfx.sprite(Textures.NEON_BODY[index], x, y, z, quad, sway, NeonIconEffect.alpha(col, 0.95f * lit));
            Vfx.sprite(Textures.NEON_CORE[index], x, y, z, quad, sway, NeonIconEffect.core(col, 0.9f * lit));
        }
        if (this.footRing.get()) {
            float ringLit = NeonIconEffect.flicker(c, 1, this.flicker.getFloat() * 0.6f) * inten * c.groundAlpha;
            double r = 0.62 * (double)sz * (double)grow;
            double gy = c.groundY + 0.02;
            if (ringLit > 0.003f && r > 0.001) {
                RenderState.decal(true);
                Vfx.flatRing(Textures.LINE_GLOW, c.x, gy, c.z, r, 0.24 * (double)sz, 96, NeonIconEffect.alpha(this.color(c, 0.0f), 0.55f * ringLit));
                Vfx.flatRing(Textures.LINE_CORE, c.x, gy, c.z, r, 0.035 * (double)sz, 96, NeonIconEffect.core(this.color(c, 0.0f), 0.95f * ringLit));
                RenderState.decal(false);
            }
        }
    }

    private static float flicker(EffectContext c, int channel, float amount) {
        double t = c.time;
        if (t < 0.45) {
            int step = (int)(t / 0.045);
            boolean on = (873 >> 9 - Math.min(9, step) & 1) == 1;
            return on ? 1.0f : 0.12f;
        }
        if (amount <= 0.0f) {
            return 1.0f;
        }
        float hum = 0.93f + 0.07f * (float)Math.sin(t * 60.0 + (double)channel * 2.1);
        int slot = (int)Math.floor(t * 11.0);
        float roll = NeonIconEffect.hash(c.seed + channel * 7919, slot);
        float dip = roll > 1.0f - 0.14f * amount ? 0.2f + 0.5f * NeonIconEffect.hash(c.seed + 31 + channel, slot) : 1.0f;
        return 1.0f - amount + amount * hum * dip;
    }

    public static enum Placement implements Displayable
    {
        ABOVE("Above"),
        FRONT("In Front");

        private final String displayName;

        private Placement(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return "";
        }
    }

    public static enum Symbol implements Displayable
    {
        DOLLAR("$"),
        HEART("Heart"),
        SKULL("Skull"),
        CROSSHAIR("Crosshair"),
        STAR("Star");

        private final String displayName;

        private Symbol(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return "";
        }
    }
}


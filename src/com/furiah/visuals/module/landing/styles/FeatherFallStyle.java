/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class FeatherFallStyle
extends LandingStyleBase {
    public final ModeSetting<Piece> piece;
    public final SliderSetting count;
    private final Rng rng = new Rng();

    public FeatherFallStyle(LandingImpactModule module) {
        super(module, LandingStyle.FEATHER_FALL, 1.8f, 2.0f, new ColorSetting("feathers.color", "Color", "Color of the pieces (gradient: a random mix per piece).", -792065));
        this.piece = this.setting(new ModeSetting<Piece>("feathers.piece", "Pieces", "What flutters down.", Piece.class, Piece.FEATHERS));
        this.count = this.setting(new SliderSetting("feathers.count", "Count", "How many pieces.", 6.0, 20.0, 11.0, 1.0));
    }

    private int texture() {
        switch (this.piece.get()) {
            case PETALS: {
                return Textures.PETAL;
            }
            case LEAVES: {
                return Textures.LEAF;
            }
            case SNOWFLAKES: {
                return Textures.SNOWFLAKE;
            }
        }
        return Textures.FEATHER;
    }

    @Override
    public void start(LandingFx fx) {
        this.rng.seed(fx.seed);
        int n = fx.count(this.count.getFloat() * (fx.lod ? 0.5f : 1.0f));
        int tex = this.texture();
        for (int i = 0; i < n; ++i) {
            double ang = Math.PI * 2 * ((double)i + (double)this.rng.next() * 0.8) / (double)n;
            float out = this.rng.range(1.4f, 2.8f) * (float)Math.sqrt(fx.size);
            float s = this.rng.range(0.34f, 0.46f) * (float)Math.sqrt(fx.size);
            double ax = -Math.sin(ang);
            double az = Math.cos(ang);
            fx.particles.spawn(9, fx.x() + Math.cos(ang) * 0.2, fx.y() + (double)this.rng.range(0.15f, 0.45f), fx.z() + Math.sin(ang) * 0.2, (float)Math.cos(ang) * out, this.rng.range(2.2f, 3.6f), (float)Math.sin(ang) * out, fx.seconds(this.rng.range(1.6f, 1.9f)), s).gravity(2.6f).drag(2.9f).axis((float)ax, 0.0f, (float)az).spin(this.rng.next() * 6.28f, this.rng.signed() * 2.0f).sway(this.rng.range(0.35f, 0.6f), this.rng.next() * 6.28f).texture(tex).color(this.color, this.rng.next()).alpha(0.95f * fx.opacity).fade(0.02f, 0.72f).flags(4).ground(fx.y() + 0.02, 0, 0.0f);
        }
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
    }

    public static enum Piece implements Displayable
    {
        FEATHERS("Feathers", "Soft feathers"),
        PETALS("Petals", "Blossom petals"),
        LEAVES("Leaves", "Leaves"),
        SNOWFLAKES("Snowflakes", "Snowflakes");

        private final String displayName;
        private final String description;

        private Piece(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.module.particles.LibraryImageSetting;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.EnumSetSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class IconsStyle
extends TrailStyleBase {
    public final EnumSetSetting<Icon> icons;
    public final LibraryImageSetting image;
    public final SliderSetting floatUp;
    public final SliderSetting spin;
    public final SliderSetting bounce;
    public final BooleanSetting tintIcons;
    private final Rng rng = new Rng();
    private final int[] picked = new int[Icon.values().length];
    private int pickedCount;

    public IconsStyle(TrailsModule module) {
        super(module, TrailStyle.ICONS, IconsStyle.spec().color("Icons", -36944).size(0.1, 0.8, 0.3, 0.01).length(1.6).anchor(TrailAnchor.BACK, false).animated().windy().along(TrailStyleBase.ColorAlong.HEAD_TO_TAIL));
        this.icons = this.setting(new EnumSetSetting("icons.set", "Icon Set", "Which icons pop out (each is a random one of these).", Icon.class, true, (Enum[])new Icon[]{Icon.HEARTS}));
        this.image = this.setting(new LibraryImageSetting("icons.image", "Icon Image", "An image from the Particles section's library (a missing file is left out)."));
        this.image.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return IconsStyle.this.icons.includes(Icon.CUSTOM);
            }
        });
        this.floatUp = this.setting(new SliderSetting("icons.floatUp", "Float Up", "How fast the icons float up.", 0.0, 100.0, 50.0, 1.0).unit("%"));
        this.spin = this.setting(new SliderSetting("icons.spin", "Spin", "How much the icons turn as they float.", 0.0, 100.0, 40.0, 1.0).unit("%"));
        this.bounce = this.setting(new SliderSetting("icons.bounce", "Bounce", "How bouncy their pop-in is.", 0.0, 100.0, 60.0, 1.0).unit("%"));
        this.tintIcons = this.setting(new BooleanSetting("icons.tint", "Tint", "Tint the icons with the color; off, images keep their own colors.", true));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.floatUp);
    }

    @Override
    protected TrailStyleBase.Store newStore() {
        return new Icons();
    }

    private void pick() {
        this.pickedCount = 0;
        for (Icon i : Icon.values()) {
            int t;
            if (!this.icons.includes(i) || (t = this.texture(i)) <= 0) continue;
            this.picked[this.pickedCount++] = t;
        }
        if (this.pickedCount == 0) {
            this.picked[this.pickedCount++] = Textures.HEART;
        }
    }

    private int texture(Icon i) {
        switch (i) {
            case STARS: {
                return Textures.STAR;
            }
            case SPARKLES: {
                return Textures.SPARKLE;
            }
            case NOTES: {
                return Textures.NOTE;
            }
            case PETALS: {
                return Textures.PETAL;
            }
            case SNOWFLAKES: {
                return Textures.SNOWFLAKE;
            }
            case SKULLS: {
                return Textures.SKULL;
            }
            case CUSTOM: {
                int t = this.image.texture();
                if (t <= 0) {
                    this.image.warnIfMissing("Trails \u203a Icons", "it is left out of the icon set");
                }
                return t;
            }
        }
        return Textures.HEART;
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        if (p.ghost) {
            return;
        }
        int due = this.piecesDue(p, 1.8, 6);
        if (due == 0) {
            return;
        }
        Textures.ensureTrailsLoaded();
        this.pick();
        Icons ic = (Icons)this.store(f);
        double yaw = Math.toRadians(p.pose.bodyYaw);
        float fx = (float)(-Math.sin(yaw));
        float fz = (float)Math.cos(yaw);
        float[] w = this.wind(f, p.headX, p.headY, p.headZ);
        float windX = w[0];
        float windY = w[1];
        float windZ = w[2];
        float up = this.floatUp.getFloat() / 100.0f;
        float sp = this.spin.getFloat() / 100.0f;
        float sz = this.size.getFloat() * (float)Math.sqrt(Math.max(0.25f, 1.0f + this.speedBoost(p.speed))) * p.widthScale;
        for (int i = 0; i < due; ++i) {
            if (this.module.piecesFull(f)) {
                return;
            }
            this.rng.seed((int)(f.now * 5003.0) + i * 211 + p.entityId * 17);
            float side = this.rng.signed();
            double x = p.headX - (double)fx * 0.25 - (double)(fz * side) * 0.25;
            double y = p.headY + (double)this.rng.signed() * 0.15;
            double z = p.headZ - (double)fz * 0.25 + (double)(fx * side) * 0.25;
            if (f.nearFade(x, y, z) < 0.5f) continue;
            int k = ic.add();
            ic.x[k] = x;
            ic.y[k] = y;
            ic.z[k] = z;
            float out = 0.5f + 0.6f * this.rng.next();
            ic.vx[k] = windX - fx * out - fz * side * 0.6f;
            ic.vz[k] = windZ - fz * out + fx * side * 0.6f;
            ic.vy[k] = windY + 0.6f + 0.6f * this.rng.next();
            ic.rise[k] = windY + (0.15f + 1.1f * up) * (0.8f + 0.4f * this.rng.next());
            ic.born[k] = ic.clock;
            ic.life[k] = this.lengthNow(p.speed) * (0.8f + 0.4f * this.rng.next());
            ic.size[k] = sz * (0.8f + 0.4f * this.rng.next());
            ic.rot[k] = this.rng.signed() * 0.35f;
            ic.spin[k] = this.rng.signed() * (0.3f + 2.2f * sp) * (float)Math.sqrt(this.animSpeed.getFloat() / 100.0f);
            ic.alpha[k] = p.alpha;
            ic.spot[k] = this.rng.next();
            ic.speed[k] = p.speed;
            ic.phase[k] = this.rng.next() * 6.283f;
            ic.tex[k] = this.picked[Math.min(this.pickedCount - 1, (int)(this.rng.next() * (float)this.pickedCount))];
            ic.tint[k] = this.tint;
        }
    }

    @Override
    protected void drawStore(TrailFrame f, TrailStyleBase.Store store) {
        int c;
        float a;
        int o;
        Icons ic = (Icons)store;
        int i = 0;
        while (i < ic.n) {
            double dx = ic.x[i] - f.eyeX;
            double dy = ic.y[i] - f.eyeY;
            double dz = ic.z[i] - f.eyeZ;
            ic.dist[i] = dx * dx + dy * dy + dz * dz;
            for (int j = i; j > 0 && ic.dist[ic.order[j - 1]] < ic.dist[i]; --j) {
                ic.order[j] = ic.order[j - 1];
            }
            ic.order[j] = i++;
        }
        float op = this.opacity.getFloat() / 100.0f;
        float g = this.glow.getFloat() / 100.0f;
        float bn = this.bounce.getFloat() / 100.0f;
        boolean tinted = this.tintIcons.get();
        if (g > 0.0f) {
            RenderState.additive();
            for (o = 0; o < ic.n; ++o) {
                int i2 = ic.order[o];
                a = this.strength(ic, i2, f, op);
                if (a <= 0.004f) continue;
                c = this.iconColor(ic, i2, f, tinted);
                Vfx.sprite(Textures.GLOW, ic.x[i2] - f.viewX, ic.y[i2] - f.viewY, ic.z[i2] - f.viewZ, IconsStyle.scale(ic, i2, bn) * (1.4f + 1.2f * g), 0.0f, ColorUtil.mulAlpha(c, a * 0.35f * g));
            }
        }
        RenderState.translucent(false);
        for (o = 0; o < ic.n; ++o) {
            int i3 = ic.order[o];
            a = this.strength(ic, i3, f, op);
            if (a <= 0.004f) continue;
            c = this.iconColor(ic, i3, f, tinted);
            Vfx.sprite(ic.tex[i3], ic.x[i3] - f.viewX, ic.y[i3] - f.viewY, ic.z[i3] - f.viewZ, IconsStyle.scale(ic, i3, bn), ic.rot[i3], ColorUtil.mulAlpha(c, a));
        }
        RenderState.additive();
    }

    private int iconColor(Icons ic, int i, TrailFrame f, boolean tinted) {
        int c = !tinted ? -1 : (ic.tint[i] != 0 ? ic.tint[i] : this.colorAt(ic.spot[i], IconsStyle.age(ic, i), ic.speed[i], f.colorTime, 0.0f));
        return IconsStyle.lit(c, f, ic.x[i], ic.y[i], ic.z[i]);
    }

    private static float age(Icons ic, int i) {
        return Math.min(1.0f, (ic.clock - ic.born[i]) / Math.max(0.05f, ic.life[i]));
    }

    private float strength(Icons ic, int i, TrailFrame f, float op) {
        double wx = ic.x[i];
        double wy = ic.y[i];
        double wz = ic.z[i];
        return op * ic.alpha[i] * this.fade(IconsStyle.age(ic, i)) * f.nearFade(wx, wy, wz) * f.fog(wx, wy, wz);
    }

    private static float scale(Icons ic, int i, float bn) {
        float t = Easing.clamp01((ic.clock - ic.born[i]) / 0.28f);
        float s = bn > 0.0f ? Easing.outBack(t, 0.6f + 3.4f * bn) : Easing.outCubic(t);
        return ic.size[i] * Math.max(0.0f, s);
    }

    static final class Icons
    implements TrailStyleBase.Store {
        static final int CAP = 200;
        final double[] x = new double[200];
        final double[] y = new double[200];
        final double[] z = new double[200];
        final float[] vx = new float[200];
        final float[] vy = new float[200];
        final float[] vz = new float[200];
        final float[] rise = new float[200];
        final float[] born = new float[200];
        final float[] life = new float[200];
        final float[] size = new float[200];
        final float[] rot = new float[200];
        final float[] spin = new float[200];
        final float[] alpha = new float[200];
        final float[] spot = new float[200];
        final float[] speed = new float[200];
        final float[] phase = new float[200];
        final int[] tex = new int[200];
        final int[] order = new int[200];
        final int[] tint = new int[200];
        final double[] dist = new double[200];
        int n;
        int oldest;
        float clock;

        Icons() {
        }

        int add() {
            if (this.n < 200) {
                return this.n++;
            }
            int i = this.oldest;
            this.oldest = (this.oldest + 1) % 200;
            return i;
        }

        @Override
        public void update(float dt) {
            this.clock += dt;
            if (dt <= 0.0f) {
                return;
            }
            float damp = (float)Math.exp(-1.6 * (double)dt);
            int w = 0;
            for (int i = 0; i < this.n; ++i) {
                float age = this.clock - this.born[i];
                if (age >= this.life[i]) continue;
                int n = i;
                this.vx[n] = this.vx[n] * damp;
                int n2 = i;
                this.vz[n2] = this.vz[n2] * damp;
                this.vy[i] = this.rise[i] + (this.vy[i] - this.rise[i]) * damp;
                float sway = (float)Math.sin(age * 2.3f + this.phase[i]) * 0.12f;
                int n3 = i;
                this.x[n3] = this.x[n3] + (double)((this.vx[i] + sway * (float)Math.cos(this.phase[i])) * dt);
                int n4 = i;
                this.y[n4] = this.y[n4] + (double)(this.vy[i] * dt);
                int n5 = i;
                this.z[n5] = this.z[n5] + (double)((this.vz[i] + sway * (float)Math.sin(this.phase[i])) * dt);
                int n6 = i;
                this.rot[n6] = this.rot[n6] + this.spin[i] * dt;
                if (w != i) {
                    this.copy(i, w);
                }
                ++w;
            }
            this.n = w;
            this.oldest = 0;
        }

        private void copy(int a, int b) {
            this.x[b] = this.x[a];
            this.y[b] = this.y[a];
            this.z[b] = this.z[a];
            this.vx[b] = this.vx[a];
            this.vy[b] = this.vy[a];
            this.vz[b] = this.vz[a];
            this.rise[b] = this.rise[a];
            this.born[b] = this.born[a];
            this.life[b] = this.life[a];
            this.size[b] = this.size[a];
            this.rot[b] = this.rot[a];
            this.spin[b] = this.spin[a];
            this.alpha[b] = this.alpha[a];
            this.spot[b] = this.spot[a];
            this.speed[b] = this.speed[a];
            this.phase[b] = this.phase[a];
            this.tex[b] = this.tex[a];
            this.tint[b] = this.tint[a];
        }

        @Override
        public int size() {
            return this.n;
        }

        @Override
        public void clear() {
            this.n = 0;
            this.oldest = 0;
        }
    }

    public static enum Icon implements Displayable
    {
        HEARTS("Hearts", "Hearts"),
        STARS("Stars", "Five-point stars"),
        SPARKLES("Sparkles", "Four-point sparkles"),
        NOTES("Music notes", "Music notes"),
        PETALS("Petals", "Flower petals"),
        SNOWFLAKES("Snowflakes", "Snowflakes"),
        SKULLS("Skulls", "Skulls"),
        CUSTOM("Custom image", "An image from the Particles section's library");

        private final String name;
        private final String description;

        private Icon(String name, String description) {
            this.name = name;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.name;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}


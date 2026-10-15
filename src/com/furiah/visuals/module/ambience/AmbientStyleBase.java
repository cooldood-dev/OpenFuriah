/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbiencePreviewWidget;
import com.furiah.visuals.module.ambience.AmbientEnv;
import com.furiah.visuals.module.ambience.AmbientPool;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.ambience.Wind;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.WidgetSetting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

abstract class AmbientStyleBase
implements SettingStyle {
    protected static final double TWO_PI = Math.PI * 2;
    static final float FADE_IN = 0.9f;
    static final float FADE_OUT = 0.7f;
    static final int DYING = 1;
    protected final AmbienceModule module;
    protected final AmbientStyle type;
    protected final Spec spec;
    final BooleanSetting on;
    public final ColorSetting color;
    final SliderSetting density;
    final SliderSetting size;
    final SliderSetting speed;
    final SliderSetting opacity;
    final SliderSetting glowIntensity;
    final SliderSetting followWind;
    final SliderSetting customDistance;
    final SliderSetting heightMin;
    final SliderSetting heightMax;
    final SliderSetting cap;
    final BooleanSetting glow;
    final ModeSetting<DistanceMode> distanceMode;
    final ModeSetting<TimeRule> time;
    final BooleanSetting collides;
    final WidgetSetting preview;
    private final List<Setting> own = new ArrayList<Setting>();
    private final List<Setting> all = new ArrayList<Setting>();
    AmbientPool pool;
    float presence;
    int target;
    protected final Rng rng = new Rng();
    private int seeds = 1;
    protected double wx;
    protected double wy;
    protected double wz;
    protected double rx;
    protected double ry;
    protected double rz;
    protected float dist;
    protected float fogK;
    private int[] order = new int[0];
    private float[] keys = new float[0];
    private int orderCount = -1;

    AmbientStyleBase(final AmbienceModule module, final AmbientStyle type, Spec spec) {
        this.module = module;
        this.type = type;
        this.spec = spec;
        this.rng.seed(type.ordinal() * 7919 + 17);
        String k = type.key;
        String name = type.displayName();
        this.on = (BooleanSetting)new BooleanSetting(k + ".on", name, "Turns " + name + " on or off. Any number of styles can be on at once.", spec.onByDefault).nested();
        ColorSetting colorSetting = this.color = spec.color != null ? spec.color : new ColorSetting(k + ".color", "Color", "The style's color.", -4204033);
        if (spec.color == null) {
            // empty if block
        }
        this.density = new SliderSetting(k + ".density", "Density", spec.densityHelp, 0.0, 200.0, spec.density, 5.0).unit("%");
        this.density.info(new Supplier<String>(){

            @Override
            public String get() {
                return "\u2248 " + module.formatCount(AmbientStyleBase.this.estimate(AmbientStyleBase.this.radiusSetting())) + " particles";
            }
        }, new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return AmbientStyleBase.this.estimate(AmbientStyleBase.this.radiusSetting()) >= AmbientStyleBase.this.cap.getInt() && AmbientStyleBase.this.density.get() > 0.0;
            }
        });
        this.cap = new SliderSetting(k + ".cap", "Max Particles", "The most this style ever shows (the section also has a total cap).", 100.0, 4000.0, spec.cap, 50.0);
        this.size = new SliderSetting(k + ".size", "Size", "Scales every particle.", 0.25, 3.0, 1.0, 0.05).unit("\u00d7");
        this.speed = new SliderSetting(k + ".speed", "Speed", "How fast they move and animate.", 0.1, 3.0, 1.0, 0.05).unit("\u00d7");
        this.opacity = new SliderSetting(k + ".opacity", "Opacity", "How strong they are.", 0.0, 100.0, spec.opacity, 5.0).unit("%");
        this.glow = new BooleanSetting(k + ".glow", "Glow", "A soft glow around them.", spec.glow);
        this.glowIntensity = (SliderSetting)new SliderSetting(k + ".glowIntensity", "Glow Intensity", "How bright the glow is.", 0.0, 200.0, spec.glowIntensity, 5.0).unit("%").visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return AmbientStyleBase.this.glow.get();
            }
        });
        this.followWind = new SliderSetting(k + ".followWind", "Follow Wind", "How much the shared wind carries them.", 0.0, 100.0, spec.followWind, 5.0).unit("%");
        this.distanceMode = new ModeSetting<DistanceMode>(k + ".distanceMode", "Render Distance", "The section's distance or one of its own.", DistanceMode.class, spec.customDistance ? DistanceMode.CUSTOM : DistanceMode.SECTION);
        this.customDistance = (SliderSetting)new SliderSetting(k + ".distance", "Distance", "How far around you this style reaches.", 8.0, 96.0, spec.distance, 1.0).unit(" blocks").visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return AmbientStyleBase.this.distanceMode.get() == DistanceMode.CUSTOM;
            }
        });
        this.heightMin = new SliderSetting(k + ".heightMin", "Lowest", "Lowest height above the ground.", 0.0, spec.heightLimit, spec.heightMin, 0.5).unit(" blocks");
        this.heightMax = new SliderSetting(k + ".heightMax", "Highest", "Highest height above the ground.", 0.0, spec.heightLimit, spec.heightMax, 0.5).unit(" blocks");
        this.time = new ModeSetting<TimeRule>(k + ".time", "Time", "When it shows (where there are day and night).", TimeRule.class, spec.time);
        this.collides = spec.collides == null ? null : new BooleanSetting(k + ".collides", "Collides with Blocks", "Never passes into solid blocks.", spec.collides);
        this.preview = new WidgetSetting(k + ".preview", "Preview", "The style live, as its settings are now, on a dark backdrop or by day."){

            @Override
            public Widget createWidget() {
                return new AmbiencePreviewWidget(module, type);
            }
        };
    }

    protected final <S extends Setting> S setting(S setting) {
        this.own.add(setting);
        return setting;
    }

    final List<Setting> getSettings() {
        if (this.all.isEmpty()) {
            this.all.add(this.preview);
            this.all.add(this.color);
            this.all.addAll(this.own);
            if (this.spec.volume) {
                this.all.add(this.density);
            }
            this.all.add(this.size);
            this.all.add(this.speed);
            this.all.add(this.opacity);
            this.all.add(this.glow);
            this.all.add(this.glowIntensity);
            if (this.spec.volume) {
                this.all.add(this.followWind);
                this.all.add(this.heightMin);
                this.all.add(this.heightMax);
                this.all.add(this.distanceMode);
                this.all.add(this.customDistance);
            }
            this.all.add(this.time);
            if (this.collides != null) {
                this.all.add(this.collides);
            }
            if (this.spec.volume) {
                this.all.add(this.cap);
            }
            for (Setting s : this.all) {
                s.group(this.type.displayName());
                s.ownedBy(this);
            }
        }
        return Collections.unmodifiableList(this.all);
    }

    @Override
    public final String styleName() {
        return this.type.displayName();
    }

    @Override
    public final boolean isShown() {
        return this.module.editing.get() == this.type;
    }

    @Override
    public final boolean isActive() {
        return this.on.get();
    }

    @Override
    public final boolean isMultiple() {
        return true;
    }

    @Override
    public final void show() {
        this.module.editing.set(this.type);
    }

    public final AmbientStyle getType() {
        return this.type;
    }

    public final boolean isOn() {
        return this.on.get();
    }

    private float radiusSetting() {
        return this.distanceMode.get() == DistanceMode.CUSTOM ? this.customDistance.getFloat() : this.module.renderDistance.getFloat();
    }

    final float radius(AmbientEnv env) {
        if (env.preview) {
            return env.radius;
        }
        float r = this.distanceMode.get() == DistanceMode.CUSTOM ? this.customDistance.getFloat() : this.module.renderDistance.getFloat();
        return Math.max(4.0f, Math.min(r, this.module.minecraftDistance()));
    }

    final float lowest() {
        return Math.min(this.heightMin.getFloat(), this.heightMax.getFloat());
    }

    final float highest() {
        return Math.max(this.heightMin.getFloat(), this.heightMax.getFloat());
    }

    double volume(float r) {
        float band = Math.max(0.5f, this.highest() - this.lowest());
        return Math.PI * (double)r * (double)r * (double)Math.min(band, 2.0f * r);
    }

    int estimate(float r) {
        if (!this.spec.volume) {
            return this.fixedCount();
        }
        double n = (double)this.spec.baseDensity * this.density.get() / 100.0 * this.volume(Math.min(r, this.module.minecraftDistance()));
        return (int)Math.min((long)this.cap.getInt(), Math.round(n));
    }

    int fixedCount() {
        return 0;
    }

    final boolean timeAllows(AmbientEnv env) {
        if (!env.dayCycle) {
            return true;
        }
        switch (this.time.get()) {
            case DAY: {
                return env.daylight > 0.5f;
            }
            case NIGHT: {
                return env.daylight < 0.5f;
            }
        }
        return true;
    }

    final void ensurePool(AmbientEnv env) {
        int want;
        int n = env.preview ? Math.max(16, env.previewCap) : (want = this.spec.volume ? Math.max(this.cap.getInt(), 16) : Math.max(this.fixedCount(), 16));
        if (this.pool == null) {
            this.pool = new AmbientPool(want, this.spec.tail);
        } else {
            this.pool.ensureCapacity(want);
        }
    }

    protected final int nextSeed() {
        return Rng.mix(this.seeds++ * -1640531535 + this.type.ordinal());
    }

    final void tick(AmbientEnv env, float scale, boolean reseed, boolean refill) {
        int i;
        float dt = 0.05f;
        boolean want = env.preview ? this.timeAllows(env) : this.module.isEnabled() && this.isOn() && this.timeAllows(env) && env.globalAlpha > 0.002f;
        this.presence = Easing.approach(this.presence, want ? 1.0f : 0.0f, 1.25f, dt);
        if (!want && this.presence <= 0.001f) {
            this.presence = 0.0f;
            if (this.pool != null) {
                this.pool.clear();
            }
            return;
        }
        this.ensurePool(env);
        if (reseed) {
            this.pool.clear();
        }
        float r = this.radius(env);
        this.target = want ? Math.min(this.pool.capacity, Math.round((float)this.estimate(r) * scale)) : this.pool.count;
        int budget = Math.max(4, this.target / (reseed || refill ? 10 : 20));
        while (this.pool.count < this.target && budget-- > 0 && (i = this.pool.add(env.camX, env.camY, env.camZ, this.nextSeed())) >= 0) {
            if (!this.spawn(env, i, r, true)) {
                this.pool.remove(i);
                break;
            }
            this.pool.px[i] = this.pool.x[i];
            this.pool.py[i] = this.pool.y[i];
            this.pool.pz[i] = this.pool.z[i];
        }
        int surplus = this.pool.count - this.target;
        for (int i2 = this.pool.count - 1; i2 >= 0 && surplus > 0; --surplus, --i2) {
            if ((this.pool.flags[i2] & 1) != 0) continue;
            int n = i2;
            this.pool.flags[n] = this.pool.flags[n] | 1;
        }
        this.beforeUpdate(env, r);
        float fadeInStep = dt / 0.9f;
        float fadeOutStep = dt / 0.7f;
        boolean wake = this.spec.light && !env.preview && this.module.wakeActive();
        int i3 = 0;
        while (i3 < this.pool.count) {
            boolean alive;
            this.pool.px[i3] = this.pool.x[i3];
            this.pool.py[i3] = this.pool.y[i3];
            this.pool.pz[i3] = this.pool.z[i3];
            int n = i3;
            this.pool.age[n] = this.pool.age[n] + dt;
            if (this.pool.fadeIn[i3] < 1.0f) {
                this.pool.fadeIn[i3] = Math.min(1.0f, this.pool.fadeIn[i3] + fadeInStep);
            }
            if ((this.pool.flags[i3] & 1) != 0) {
                int n2 = i3;
                this.pool.fadeOut[n2] = this.pool.fadeOut[n2] - fadeOutStep;
                if (this.pool.fadeOut[i3] <= 0.0f) {
                    this.pool.remove(i3);
                    continue;
                }
            }
            if (wake) {
                this.module.wake(this.pool, i3, dt);
            }
            if (alive = this.step(env, i3, r, dt)) {
                if (this.pool.kx[i3] != 0.0f || this.pool.ky[i3] != 0.0f || this.pool.kz[i3] != 0.0f) {
                    int n3 = i3;
                    this.pool.x[n3] = this.pool.x[n3] + (double)(this.pool.kx[i3] * dt);
                    int n4 = i3;
                    this.pool.y[n4] = this.pool.y[n4] + (double)(this.pool.ky[i3] * dt);
                    int n5 = i3;
                    this.pool.z[n5] = this.pool.z[n5] + (double)(this.pool.kz[i3] * dt);
                    int n6 = i3;
                    this.pool.kx[n6] = this.pool.kx[n6] * 0.9f;
                    int n7 = i3;
                    this.pool.ky[n7] = this.pool.ky[n7] * 0.9f;
                    int n8 = i3;
                    this.pool.kz[n8] = this.pool.kz[n8] * 0.9f;
                    if (Math.abs(this.pool.kx[i3]) + Math.abs(this.pool.ky[i3]) + Math.abs(this.pool.kz[i3]) < 0.01f) {
                        this.pool.kz[i3] = 0.0f;
                        this.pool.ky[i3] = 0.0f;
                        this.pool.kx[i3] = 0.0f;
                    }
                }
                alive = this.wrap(env, i3, r);
            }
            if (!alive) {
                if (!this.spawn(env, i3, r, false)) {
                    this.pool.remove(i3);
                    continue;
                }
                this.pool.fadeIn[i3] = 0.0f;
                this.pool.px[i3] = this.pool.x[i3];
                this.pool.py[i3] = this.pool.y[i3];
                this.pool.pz[i3] = this.pool.z[i3];
                this.pool.filled[i3] = 0;
            }
            this.pool.record(i3);
            ++i3;
        }
    }

    protected final void windAt(AmbientEnv env, int i, float follow, float[] out) {
        AmbientPool p = this.pool;
        if (Float.isNaN(p.tx[i]) || (env.tickCount + (long)i) % 3L == 0L) {
            env.wind.swirl(p.x[i], p.y[i], p.z[i], out);
            p.tx[i] = out[0];
            p.ty[i] = out[1];
            p.tz[i] = out[2];
        }
        Wind w = env.wind;
        out[0] = (w.dirX * w.speed + p.tx[i]) * follow;
        out[1] = p.ty[i] * follow;
        out[2] = (w.dirZ * w.speed + p.tz[i]) * follow;
    }

    protected void beforeUpdate(AmbientEnv env, float r) {
    }

    protected abstract boolean spawn(AmbientEnv var1, int var2, float var3, boolean var4);

    protected abstract boolean step(AmbientEnv var1, int var2, float var3, float var4);

    protected boolean wrap(AmbientEnv env, int i, float r) {
        double dx = this.pool.x[i] - env.camX;
        double dz = this.pool.z[i] - env.camZ;
        double d2 = dx * dx + dz * dz;
        if (d2 <= (double)r * (double)r) {
            return true;
        }
        double d = Math.sqrt(d2);
        double back = (double)r * 0.96;
        if (this.spec.nearBias > 1.0f) {
            back = Math.max((double)r * 0.12, Math.sqrt(Math.pow(this.rng.next(), this.spec.nearBias)) * back);
        }
        double k = -back / d;
        double turn = (double)this.rng.signed() * 0.35;
        double cos = Math.cos(turn);
        double sin = Math.sin(turn);
        double nx = (dx * cos - dz * sin) * k;
        double nz = (dx * sin + dz * cos) * k;
        double oldGround = this.pool.ground[i];
        double x = env.camX + nx;
        double z = env.camZ + nz;
        double y = this.pool.y[i];
        if (!Double.isNaN(oldGround)) {
            double g;
            double d3 = g = env.outdoorsOnly ? env.groundAt(x, z) : env.floorBelow(x, y + 2.0, z, 24);
            if (!Double.isNaN(g)) {
                y = g + (this.pool.y[i] - oldGround);
                this.pool.ground[i] = g;
            }
        }
        if (env.solidAt(x, y, z)) {
            return false;
        }
        this.pool.teleport(i, x, y, z);
        this.pool.fadeIn[i] = 0.0f;
        return true;
    }

    protected final boolean randomPlace(AmbientEnv env, int i, float r, float minR) {
        for (int attempt = 0; attempt < 4; ++attempt) {
            double y;
            double g;
            double ang = (double)this.rng.next() * (Math.PI * 2);
            double u = this.spec.nearBias == 1.0f ? (double)this.rng.next() : Math.pow(this.rng.next(), this.spec.nearBias);
            double dist = Math.sqrt((double)(minR * minR) + (double)(r * r - minR * minR) * u);
            double x = env.camX + Math.cos(ang) * dist;
            double z = env.camZ + Math.sin(ang) * dist;
            float top = this.highest();
            if (env.outdoorsOnly) {
                g = env.groundAt(x, z);
            } else {
                double ref = env.camY + (double)(this.rng.signed() * Math.min(r * 0.5f, 12.0f));
                g = env.floorBelow(x, ref, z, 24);
                if (!Double.isNaN(g) && (top = Math.min(top, (float)env.headroom(x, g, z, (int)Math.ceil(top) + 1) - 0.3f)) < this.lowest()) continue;
            }
            if (Double.isNaN(g) || Math.abs((y = g + (double)this.lowest() + (double)((top - this.lowest()) * this.rng.next())) - env.camY) > (double)r || env.solidAt(x, y, z)) continue;
            this.pool.teleport(i, x, y, z);
            this.pool.ground[i] = g;
            return true;
        }
        return false;
    }

    protected final double bandTop(AmbientEnv env, int i) {
        double g = this.pool.ground[i];
        float top = this.highest();
        if (!env.outdoorsOnly) {
            top = Math.min(top, (float)env.headroom(this.pool.x[i], g, this.pool.z[i], (int)Math.ceil(top) + 1) - 0.3f);
        }
        return g + (double)Math.max(this.lowest(), top);
    }

    protected final int lit(AmbientEnv env, int color) {
        return env.light >= 0.999f ? color : ColorUtil.shade(color, env.light);
    }

    protected final boolean place(AmbientEnv env, int i, float cullRadius) {
        float pt = env.partialTicks;
        this.wx = this.pool.px[i] + (this.pool.x[i] - this.pool.px[i]) * (double)pt;
        this.wy = this.pool.py[i] + (this.pool.y[i] - this.pool.py[i]) * (double)pt;
        this.wz = this.pool.pz[i] + (this.pool.z[i] - this.pool.pz[i]) * (double)pt;
        this.rx = this.wx - env.viewX;
        this.ry = this.wy - env.viewY;
        this.rz = this.wz - env.viewZ;
        if (!env.frustum.sphere(this.rx, this.ry, this.rz, cullRadius)) {
            return false;
        }
        double dx = this.wx - env.eyeX;
        double dy = this.wy - env.eyeY;
        double dz = this.wz - env.eyeZ;
        this.dist = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        this.fogK = env.fog(this.dist);
        return true;
    }

    protected final float fade(AmbientEnv env, int i, float r) {
        float a = this.pool.fadeIn[i] * this.pool.fadeOut[i];
        a *= env.edgeFade(this.wx - env.eyeX, this.wz - env.eyeZ, r);
        return (a *= AmbientEnv.nearFade(this.dist)) * this.presence * env.globalAlpha * this.opacity.getFloat() / 100.0f;
    }

    protected final float fogged(float alpha) {
        return alpha * (1.0f - this.fogK);
    }

    protected final int fogColor(AmbientEnv env, int color) {
        return this.fogK <= 0.0f ? color : ColorUtil.lerp(color, env.fogColor | 0xFF000000, this.fogK) & 0xFFFFFF | color & 0xFF000000;
    }

    protected final float glowK() {
        return this.glow.get() ? this.glowIntensity.getFloat() / 100.0f : 0.0f;
    }

    abstract void draw(AmbientEnv var1);

    void drawSky(AmbientEnv env) {
    }

    protected final int[] backToFront(AmbientEnv env) {
        boolean sorted;
        int n = this.pool.count;
        if (this.order.length < n) {
            this.order = new int[this.pool.capacity];
            this.keys = new float[this.pool.capacity];
            this.orderCount = -1;
        }
        if (this.orderCount != n) {
            for (int i = 0; i < n; ++i) {
                this.order[i] = i;
            }
        }
        float pt = env.partialTicks;
        for (int k = 0; k < n; ++k) {
            int i = this.order[k];
            double x = this.pool.px[i] + (this.pool.x[i] - this.pool.px[i]) * (double)pt - env.eyeX;
            double y = this.pool.py[i] + (this.pool.y[i] - this.pool.py[i]) * (double)pt - env.eyeY;
            double z = this.pool.pz[i] + (this.pool.z[i] - this.pool.pz[i]) * (double)pt - env.eyeZ;
            this.keys[k] = (float)(-(x * x + y * y + z * z));
        }
        boolean bl = sorted = this.orderCount == n && this.insertionSort(n, 6 * n);
        if (!sorted) {
            this.shellSort(n);
        }
        this.orderCount = n;
        return this.order;
    }

    private boolean insertionSort(int n, int budget) {
        for (int k = 1; k < n; ++k) {
            float key = this.keys[k];
            int idx = this.order[k];
            for (int j = k - 1; j >= 0 && this.keys[j] > key; --j) {
                this.keys[j + 1] = this.keys[j];
                this.order[j + 1] = this.order[j];
                if (--budget >= 0) continue;
                this.keys[j + 1] = key;
                this.order[j + 1] = idx;
                return false;
            }
            this.keys[j + 1] = key;
            this.order[j + 1] = idx;
        }
        return true;
    }

    private void shellSort(int n) {
        int gap = 1;
        while (gap < n / 3) {
            gap = gap * 3 + 1;
        }
        while (gap > 0) {
            for (int k = gap; k < n; ++k) {
                float key = this.keys[k];
                int idx = this.order[k];
                for (int j = k; j >= gap && this.keys[j - gap] > key; j -= gap) {
                    this.keys[j] = this.keys[j - gap];
                    this.order[j] = this.order[j - gap];
                }
                this.keys[j] = key;
                this.order[j] = idx;
            }
            gap /= 3;
        }
    }

    protected final float hash(int i, int k) {
        return Rng.hash(this.pool.seed[i], k);
    }

    final int count() {
        return this.pool == null ? 0 : this.pool.count;
    }

    final void clear() {
        if (this.pool != null) {
            this.pool.clear();
        }
        this.presence = 0.0f;
    }

    String describe() {
        return String.format(Locale.ROOT, "%s %d", this.type.displayName(), this.count());
    }

    static final class Spec {
        float baseDensity = 0.002f;
        float density = 100.0f;
        float opacity = 80.0f;
        boolean glow = true;
        float glowIntensity = 100.0f;
        float followWind = 70.0f;
        float heightMin = 0.5f;
        float heightMax = 6.0f;
        float heightLimit = 40.0f;
        boolean customDistance;
        int distance = 32;
        TimeRule time = TimeRule.ALWAYS;
        int cap = 1500;
        Boolean collides;
        int tail;
        boolean volume = true;
        boolean light;
        ColorSetting color;
        boolean onByDefault;
        String densityHelp = "How many there are.";
        float nearBias = 1.0f;

        Spec() {
        }
    }

    public static enum TimeRule implements Displayable
    {
        ALWAYS("Always", "Day and night"),
        DAY("Day Only", "Only while the sun is up"),
        NIGHT("Night Only", "Only at night");

        private final String displayName;
        private final String description;

        private TimeRule(String displayName, String description) {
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

    public static enum DistanceMode implements Displayable
    {
        SECTION("Section Default", "The section's Render Distance"),
        CUSTOM("Custom", "Its own distance, below");

        private final String displayName;
        private final String description;

        private DistanceMode(String displayName, String description) {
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


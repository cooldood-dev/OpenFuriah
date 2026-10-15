/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.Breeze;
import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.style.Signature;
import com.furiah.visuals.fx.style.StyleMaterials;
import com.furiah.visuals.fx.trail.PathRecorder;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.fx.trail.TrailShape;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public abstract class TrailStyleBase
implements SettingStyle {
    public static final float WALK = 4.3f;
    public static final float SPRINT = 5.6f;
    protected final TrailsModule module;
    protected final TrailStyle type;
    public final ColorSetting color;
    public final ModeSetting<ColorAlong> colorAlong;
    public final SliderSetting size;
    public final SliderSetting length;
    public final SliderSetting opacity;
    public final SliderSetting glow;
    public final SliderSetting speedScaling;
    public final SliderSetting maxLength;
    public final SliderSetting taper;
    public final SliderSetting smoothing;
    public final ModeSetting<WhenStop> whenStop;
    public final ModeSetting<FadeCurve> fadeCurve;
    public final SliderSetting density;
    public final SliderSetting followWind;
    public final SliderSetting animSpeed;
    public final ModeSetting<TrailAnchor> anchor;
    public final BooleanSetting on;
    protected int tint;
    protected float light = 1.0f;
    protected float matLight = 1.0f;
    protected float night;
    boolean passFailed;
    private final TrailAnchor fixedAnchor;
    private final List<Setting> settings = new ArrayList<Setting>();
    private static final BooleanSupplier NEVER = new BooleanSupplier(){

        @Override
        public boolean getAsBoolean() {
            return false;
        }
    };
    private final Signature signature = new Signature();
    private List<SliderSetting> lookTargets;
    private static final float[] WIND = new float[3];
    private static final float[] BREEZE = new float[3];
    protected static final float[] POINT_ALPHA = new float[1024];

    protected static Spec spec() {
        return new Spec();
    }

    protected TrailStyleBase(TrailsModule module, TrailStyle type, Spec spec) {
        this.module = module;
        this.type = type;
        String id = type.name().toLowerCase(Locale.ROOT);
        String name = type.displayName();
        boolean path = type.isPath();
        String colorDescription = name + "'s color (Global follows the mod's Global Color).";
        this.color = this.own(spec.signature ? new ColorSetting(id + ".color", spec.colorName, colorDescription, ColorSetting.Mode.STATIC, spec.color, spec.gradientTo, 1.0) : new ColorSetting(id + ".color", spec.colorName, colorDescription, spec.color), "Colors");
        if (spec.signature) {
            this.signature.add(this.color, spec.color);
        }
        this.colorAlong = this.own(new ModeSetting<ColorAlong>(id + ".colorAlong", "Color Along the Trail", "How the color slot's gradient runs along the trail.", ColorAlong.class, spec.along != null ? spec.along : (path ? ColorAlong.HEAD_TO_TAIL : ColorAlong.BY_AGE)), "Colors");
        double[] sz = spec.size;
        this.size = this.own(new SliderSetting(id + ".size", "Size", path ? "How thick the trail is." : "How big its pieces are.", sz[0], sz[1], sz[2], sz[3]).unit(spec.sizeUnit), "Size & strength");
        this.length = this.own(new SliderSetting(id + ".length", "Length", path ? "How long the trail lasts behind you." : "How long each piece lasts.", 0.2, 5.0, spec.length, 0.1).unit("s"), "Size & strength");
        this.maxLength = path ? this.own(new SliderSetting(id + ".maxLength", "Max Length", "Caps the trail's length at high speed (speed potions, flying, horses).", 1.0, 30.0, 8.0, 0.5).unit(" blocks"), "Size & strength") : null;
        this.opacity = this.own(new SliderSetting(id + ".opacity", "Opacity", "How solid the trail looks.", 0.0, 100.0, 85.0, 1.0).unit("%"), "Size & strength");
        this.glow = this.own(new SliderSetting(id + ".glow", "Glow", "The soft glow around it.", 0.0, 100.0, 50.0, 1.0).unit("%"), "Size & strength");
        this.density = path ? null : this.own(new SliderSetting(id + ".density", "Density", "How many pieces it drops per block traveled.", 0.0, 200.0, 100.0, 5.0).unit("%"), "Size & strength");
        this.taper = path ? this.own(new SliderSetting(id + ".taper", "Taper", "How much the trail narrows towards its tail.", 0.0, 100.0, spec.taper, 1.0).unit("%"), "Size & strength") : null;
        this.whenStop = path ? this.own(new ModeSetting<WhenStop>(id + ".whenStop", "When I Stop", "What the trail does when you stop moving.", WhenStop.class, WhenStop.FADE), "Motion") : null;
        this.speedScaling = this.own(new SliderSetting(id + ".speedScaling", "Speed Scaling", "Faster movement makes the trail longer, thicker and brighter (walking is 4.3 blocks/s, sprinting 5.6).", 0.0, 100.0, 50.0, 1.0).unit("%"), "Motion");
        this.smoothing = path ? this.own(new SliderSetting(id + ".smoothing", "Smoothing", "How smoothly the trail curves; 0% follows every step.", 0.0, 100.0, 60.0, 1.0).unit("%"), "Motion") : null;
        this.fadeCurve = this.own(new ModeSetting<FadeCurve>(id + ".fadeCurve", "Fade Curve", "How the trail fades with age.", FadeCurve.class, spec.fade), "Motion");
        this.animSpeed = spec.animated ? this.own(new SliderSetting(id + ".animSpeed", "Animation Speed", "Twinkle, flicker, spin and pulse speed.", 25.0, 300.0, 100.0, 5.0).unit("%"), "Motion") : null;
        this.followWind = spec.windy ? this.own(new SliderSetting(id + ".followWind", "Follow Wind", "How much its floating pieces drift with Ambience's wind (with the snow and the leaves).", 0.0, 100.0, 30.0, 1.0).unit("%"), "Motion") : null;
        this.fixedAnchor = spec.anchorFixed ? spec.anchor : null;
        this.anchor = spec.anchorFixed ? null : this.own(new ModeSetting<TrailAnchor>(id + ".anchor", "Anchor", "Where the trail comes from. Both feet and Hands make two trails, one each side.", TrailAnchor.class, spec.anchor).style(ModeSetting.Style.CHIPS), "Style options");
        this.on = (BooleanSetting)((BooleanSetting)((BooleanSetting)new BooleanSetting(id + ".on", name, name + " runs with the other styles switched on (Combine Styles).", type.ordinal() == 0).group("Style")).nested()).ownedBy(this);
        this.settings.add(this.on);
    }

    protected final ColorSetting secondColor(String key, String name, String description, int argb, boolean staticWhite) {
        ColorSetting c = staticWhite ? new ColorSetting(this.type.name().toLowerCase(Locale.ROOT) + "." + key, name, description, ColorSetting.Mode.STATIC, argb, argb, 1.0).skipSetAll() : new ColorSetting(this.type.name().toLowerCase(Locale.ROOT) + "." + key, name, description, argb).secondary();
        c.group("Colors");
        c.ownedBy(this);
        this.settings.add(1, c);
        return c;
    }

    protected final ColorSetting signatureColor(String key, String name, String description, int argb, int gradientTo) {
        ColorSetting c = new ColorSetting(this.type.name().toLowerCase(Locale.ROOT) + "." + key, name, description, ColorSetting.Mode.STATIC, argb, gradientTo, 1.0).secondary();
        c.group("Colors");
        c.ownedBy(this);
        this.settings.add(1, c);
        this.signature.add(c, argb);
        return c;
    }

    private <S extends Setting> S own(S setting, String group) {
        setting.group(group);
        setting.ownedBy(this);
        this.settings.add(setting);
        return setting;
    }

    protected final void doesNotApply(Setting ... settings) {
        for (Setting s : settings) {
            if (s == null) continue;
            s.visibleWhen(NEVER);
            s.notSearched();
        }
    }

    protected final <S extends Setting> S setting(S setting) {
        return this.own(setting, "Style options");
    }

    public final Signature signature() {
        return this.signature;
    }

    protected final void signature(ColorSetting slot, int color) {
        this.signature.add(slot, color);
    }

    protected final ModeSetting<Material> materialSetting(Material made, String description) {
        ModeSetting<Material> m = this.own(StyleMaterials.material(this.type.name().toLowerCase(Locale.ROOT), made, description), "Colors");
        this.signature.material(m, made);
        return m;
    }

    protected final ModeSetting<Finish> finishSetting(Finish finish, ModeSetting<Material> material) {
        return this.own(StyleMaterials.finish(this.type.name().toLowerCase(Locale.ROOT), finish, material), "Colors");
    }

    @Override
    public final String styleName() {
        return this.type.displayName();
    }

    @Override
    public final boolean isShown() {
        return this.module.style.get() == this.type;
    }

    @Override
    public final boolean isActive() {
        return this.isShown();
    }

    @Override
    public final boolean isMultiple() {
        return false;
    }

    @Override
    public final void show() {
        this.module.style.set(this.type);
    }

    @Override
    public final String searchGroup(String group) {
        return group == null || group.equals(this.type.displayName()) ? this.type.displayName() : this.type.displayName() + " \u203a " + group;
    }

    @Override
    public final boolean foundElsewhereByNameOnly() {
        return true;
    }

    public final List<Setting> getSettings() {
        return Collections.unmodifiableList(this.settings);
    }

    public final TrailStyle getType() {
        return this.type;
    }

    public final TrailAnchor anchor() {
        return this.fixedAnchor != null ? this.fixedAnchor : this.anchor.get();
    }

    public final List<SliderSetting> lookTargets() {
        if (this.lookTargets == null) {
            ArrayList<SliderSetting> out = new ArrayList<SliderSetting>();
            out.add(this.size);
            out.add(this.length);
            out.add(this.opacity);
            out.add(this.glow);
            out.add(this.speedScaling);
            if (this.animSpeed != null) {
                out.add(this.animSpeed);
            }
            this.addLookTargets(out);
            this.lookTargets = Collections.unmodifiableList(out);
        }
        return this.lookTargets;
    }

    protected void addLookTargets(List<SliderSetting> out) {
    }

    public boolean sprintOnly() {
        return false;
    }

    public void render(PlayerTrail p, TrailFrame f) {
    }

    public int passes() {
        return 0;
    }

    public void renderPass(PlayerTrail p, TrailFrame f, FxPass pass) {
    }

    public void renderPiecesPass(TrailFrame f, FxPass pass) {
    }

    final void piecesState() {
        this.tint = 0;
        this.light = 1.0f;
        this.matLight = 1.0f;
        this.night = 0.0f;
    }

    protected final boolean spawnPass(FxPass pass) {
        return pass == null || (this.passes() & pass.bit() - 1) == 0;
    }

    protected final Material materialFor(Material chosen) {
        return this.tint != 0 ? Material.CUSTOM : chosen;
    }

    public String stateForTest() {
        return null;
    }

    protected Store newStore() {
        return null;
    }

    protected final <T extends Store> T store(TrailFrame f) {
        Store s = f.store(this.type);
        if (s == null) {
            s = this.newStore();
            f.setStore(this.type, s);
        }
        return (T)s;
    }

    protected void drawStore(TrailFrame f, Store store) {
    }

    public void update(TrailFrame f) {
        Store s;
        FxParticles p = f.piecesIfAny(this.type);
        if (p != null) {
            p.update(f.dt);
        }
        if ((s = f.store(this.type)) != null) {
            s.update(f.dt);
        }
    }

    public void renderPieces(TrailFrame f) {
        FxParticles p;
        this.tint = 0;
        this.light = 1.0f;
        Store s = f.store(this.type);
        if (s != null && s.size() > 0) {
            this.drawStore(f, s);
        }
        if ((p = f.piecesIfAny(this.type)) != null) {
            p.render(f.viewX, f.viewY, f.viewZ);
        }
    }

    protected final int piecesDue(PlayerTrail p, double perBlock, int max) {
        int n;
        if (p.path == null || !p.attached || p.ghost) {
            return 0;
        }
        double rate = perBlock * (this.density != null ? (double)this.density.getFloat() / 100.0 : 1.0) * (p.reduced ? 0.5 : 1.0);
        if (rate <= 0.0) {
            return 0;
        }
        PlayerTrail.StyleState st = p.style;
        double traveled = p.path.traveled() + p.path.sinceLast(p.headX, p.headY, p.headZ);
        double step = 1.0 / rate;
        int side = p.side;
        if (st.next[side] < traveled - 2.0 || st.next[side] > traveled + step * 2.0) {
            st.next[side] = traveled + step * 0.5;
        }
        for (n = 0; st.next[side] <= traveled && n < max; ++n) {
            int n2 = side;
            st.next[n2] = st.next[n2] + step;
        }
        if (st.next[side] <= traveled) {
            st.next[side] = traveled + step * 0.5;
        }
        return n;
    }

    protected final float[] wind(TrailFrame f, double x, double y, double z) {
        float k;
        TrailStyleBase.WIND[2] = 0.0f;
        TrailStyleBase.WIND[1] = 0.0f;
        TrailStyleBase.WIND[0] = 0.0f;
        float f2 = k = this.followWind == null ? 0.0f : this.followWind.getFloat() / 100.0f;
        if (k <= 0.0f) {
            return WIND;
        }
        if (f.preview) {
            TrailStyleBase.WIND[0] = 0.7f * k;
            TrailStyleBase.WIND[2] = 0.3f * k;
            return WIND;
        }
        AmbienceModule ambience = FuriahsVisuals.instance.getAmbience();
        if (ambience != null && ambience.windAt(x, y, z, WIND)) {
            WIND[0] = WIND[0] * k;
            WIND[1] = WIND[1] * k;
            WIND[2] = WIND[2] * k;
        } else {
            TrailStyleBase.WIND[2] = 0.0f;
            TrailStyleBase.WIND[1] = 0.0f;
            TrailStyleBase.WIND[0] = 0.0f;
        }
        return WIND;
    }

    protected final float[] breeze(TrailFrame f, double x, double y, double z, float follow) {
        float k = this.followWind != null ? this.followWind.getFloat() / 100.0f : follow;
        Breeze.at(x, y, z, f.preview, BREEZE);
        BREEZE[0] = BREEZE[0] * k;
        BREEZE[1] = BREEZE[1] * k;
        BREEZE[2] = BREEZE[2] * k;
        return BREEZE;
    }

    protected static double traveledAtHead(PlayerTrail p) {
        PathRecorder r = p.path;
        if (r == null || r.count() == 0) {
            return 0.0;
        }
        if (p.ghost && p.style != null) {
            int i;
            for (i = r.count() - 1; i > 0 && r.time(i) > p.style.ghostUntil; --i) {
            }
            return r.distance(i);
        }
        return r.traveled() + (p.attached ? r.sinceLast(p.headX, p.headY, p.headZ) : 0.0);
    }

    public int pieceCount(TrailFrame f) {
        FxParticles p = f.piecesIfAny(this.type);
        Store s = f.store(this.type);
        return (p == null ? 0 : p.size()) + (s == null ? 0 : s.size());
    }

    public final float lengthNow(float speed) {
        return this.length.getFloat() * (1.0f + this.speedBoost(speed));
    }

    public final float speedBoost(float speed) {
        float s = Math.max(-0.5f, Math.min(1.5f, (speed - 4.3f) / 4.3f));
        return s * this.speedScaling.getFloat() / 100.0f;
    }

    public final float fade(float a) {
        float x = Math.max(0.0f, Math.min(1.0f, a));
        switch (this.fadeCurve.get()) {
            case LINEAR: {
                return 1.0f - x;
            }
            case LATE: {
                return 1.0f - x * x * x;
            }
        }
        return (1.0f - x) * (1.0f - x);
    }

    public final int colorAt(float headToTail, float age, float speed, double time, float shift) {
        int c = this.gradientAt(headToTail, age, speed, time, shift);
        return this.light < 0.999f ? ColorUtil.shade(c, this.light) : c;
    }

    private int gradientAt(float headToTail, float age, float speed, double time, float shift) {
        float pos;
        if (this.tint != 0) {
            return this.tint;
        }
        switch (this.colorAlong.get()) {
            case BY_AGE: {
                pos = age;
                break;
            }
            case BY_SPEED: {
                pos = TrailStyleBase.speedPos(speed);
                break;
            }
            default: {
                pos = headToTail;
            }
        }
        pos = Math.max(0.0f, Math.min(1.0f, pos));
        if (shift != 0.0f) {
            pos += shift;
            if ((pos -= (float)Math.floor(pos / 2.0f) * 2.0f) > 1.0f) {
                pos = 2.0f - pos;
            }
        }
        return this.color.getColor(pos, time);
    }

    protected final int slotColor(ColorSetting slot, float pos, double time) {
        int c = this.tint != 0 ? this.tint : slot.getColor(pos, time);
        return this.light < 0.999f ? ColorUtil.shade(c, this.light) : c;
    }

    protected static int lit(int color, TrailFrame f, double x, double y, double z) {
        return f.lit ? ColorUtil.shade(color, f.lightAt(x, y, z)) : color;
    }

    private static float speedPos(float speed) {
        return Math.max(0.0f, Math.min(1.0f, (speed - 4.3f) / 6.8999996f));
    }

    protected final FxParticles colorPiece(FxParticles pool, float spot, float ageFrom, float speed) {
        if (this.tint != 0 || this.light < 0.999f) {
            return pool.color(this.colorAt(spot, ageFrom, speed, ColorSetting.clock(), 0.0f));
        }
        switch (this.colorAlong.get()) {
            case BY_AGE: {
                return pool.color(this.color, ageFrom).colorAge(1.0f);
            }
            case BY_SPEED: {
                return pool.color(this.color, TrailStyleBase.speedPos(speed));
            }
        }
        return pool.color(this.color, spot);
    }

    protected final int fill(PlayerTrail p, TrailFrame f, int k, float baseWidth, float taperAmount, float shift) {
        TrailShape s = p.shape;
        int from = s.runStart[k];
        int to = s.runEnd[k];
        int n = 0;
        float maxAge = Math.max(0.05f, p.maxAge);
        float tp = taperAmount >= 0.0f ? taperAmount : (this.taper == null ? 0.0f : this.taper.getFloat() / 100.0f);
        float total = Math.max(0.001f, s.length);
        float cap = this.maxLength == null ? Float.MAX_VALUE : this.maxLength.getFloat();
        float op = this.opacity.getFloat() / 100.0f * p.alpha;
        for (int i = from; i < to && n < 1024; ++n, ++i) {
            double wx = s.x[i];
            double wy = s.y[i];
            double wz = s.z[i];
            float u = Math.min(1.0f, s.along[i] / total);
            float age = s.age[i] / maxAge;
            float boost = this.speedBoost(s.speed[i]);
            float w = baseWidth * (1.0f - tp * u) * (float)Math.sqrt(Math.max(0.25f, 1.0f + boost)) * p.widthScale;
            float alpha = op * this.fade(age) * Math.min(1.3f, 1.0f + boost) * TrailStyleBase.smooth(0.0f, 0.3f, s.along[i]) * (1.0f - TrailStyleBase.smooth(cap * 0.85f, cap, s.along[i])) * f.nearFade(wx, wy, wz) * f.fog(wx, wy, wz);
            float px = f.pixels(w, wx, wy, wz);
            if (px < 1.5f && px > 0.0f) {
                alpha *= px / 1.5f;
                w *= 1.5f / px;
            }
            Vfx.X[n] = wx - f.viewX;
            Vfx.Y[n] = wy - f.viewY;
            Vfx.Z[n] = wz - f.viewZ;
            Vfx.W[n] = w;
            TrailStyleBase.POINT_ALPHA[n] = Math.min(1.0f, alpha);
            Vfx.C[n] = ColorUtil.mulAlpha(this.colorAt(u, age, s.speed[i], f.colorTime, shift), POINT_ALPHA[n]);
        }
        return n;
    }

    protected final void recolor(PlayerTrail p, TrailFrame f, int k, int n, float shift) {
        TrailShape s = p.shape;
        int from = s.runStart[k];
        float maxAge = Math.max(0.05f, p.maxAge);
        float total = Math.max(0.001f, s.length);
        for (int j = 0; j < n; ++j) {
            int i = from + j;
            Vfx.C[j] = ColorUtil.mulAlpha(this.colorAt(Math.min(1.0f, s.along[i] / total), s.age[i] / maxAge, s.speed[i], f.colorTime, shift), POINT_ALPHA[j]);
        }
    }

    protected static float smooth(float a, float b, float x) {
        float t = Math.max(0.0f, Math.min(1.0f, (x - a) / (b - a)));
        return t * t * (3.0f - 2.0f * t);
    }

    protected static int core(int color, float alpha) {
        return ColorUtil.mulAlpha(ColorUtil.core(color), alpha);
    }

    public static interface Store {
        public void update(float var1);

        public int size();

        public void clear();
    }

    protected static final class Spec {
        String colorName = "Trail";
        int color = -9447169;
        double[] size = new double[]{0.05, 1.0, 0.25, 0.01};
        String sizeUnit = " blocks";
        double length = 1.0;
        double taper = 70.0;
        TrailAnchor anchor = TrailAnchor.WAIST;
        boolean anchorFixed;
        boolean animated;
        boolean windy;
        ColorAlong along;
        FadeCurve fade = FadeCurve.EASE_OUT;
        boolean signature;
        int gradientTo;

        protected Spec() {
        }

        public Spec color(String name, int argb) {
            this.colorName = name;
            this.color = argb;
            return this;
        }

        public Spec signature(int gradientTo) {
            this.signature = true;
            this.gradientTo = gradientTo;
            return this;
        }

        public Spec size(double min, double max, double def, double step) {
            this.size = new double[]{min, max, def, step};
            return this;
        }

        public Spec sizeUnit(String unit) {
            this.sizeUnit = unit;
            return this;
        }

        public Spec length(double seconds) {
            this.length = seconds;
            return this;
        }

        public Spec taper(double percent) {
            this.taper = percent;
            return this;
        }

        public Spec anchor(TrailAnchor a, boolean fixed) {
            this.anchor = a;
            this.anchorFixed = fixed;
            return this;
        }

        public Spec animated() {
            this.animated = true;
            return this;
        }

        public Spec windy() {
            this.windy = true;
            return this;
        }

        public Spec along(ColorAlong a) {
            this.along = a;
            return this;
        }

        public Spec fade(FadeCurve curve) {
            this.fade = curve;
            return this;
        }
    }

    public static enum FadeCurve implements Displayable
    {
        LINEAR("Linear", "Fades evenly"),
        EASE_OUT("Ease out", "Fades quickly at first, then slowly"),
        LATE("Late fade", "Stays bright, then fades quickly");

        private final String name;
        private final String description;

        private FadeCurve(String name, String description) {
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

    public static enum WhenStop implements Displayable
    {
        FADE("Fade out", "The whole trail fades out"),
        RETRACT("Retract", "The tail pulls in towards you"),
        FREEZE("Freeze", "The trail stays where it is and fades over its Length");

        private final String name;
        private final String description;

        private WhenStop(String name, String description) {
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

    public static enum ColorAlong implements Displayable
    {
        HEAD_TO_TAIL("Head to tail", "The gradient from the head to the tail (pieces: along each line, up each ghost, or one spot each)"),
        BY_AGE("By age", "New parts take the start of the gradient, old ones its end"),
        BY_SPEED("By speed", "From walking speed to twice sprinting speed: speeding up shifts the color");

        private final String name;
        private final String description;

        private ColorAlong(String name, String description) {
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


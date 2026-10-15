/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.Vec3
 *  net.minecraftforge.client.event.EntityViewRenderEvent$FogColors
 *  net.minecraftforge.client.event.EntityViewRenderEvent$RenderFogEvent
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.gui.MenuNav;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbienceCardsWidget;
import com.furiah.visuals.module.ambience.AmbiencePreviewWidget;
import com.furiah.visuals.module.ambience.AmbiencePreviews;
import com.furiah.visuals.module.ambience.AmbientEnv;
import com.furiah.visuals.module.ambience.AmbientPool;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.ambience.AmbientStyleBase;
import com.furiah.visuals.module.ambience.Atmosphere;
import com.furiah.visuals.module.ambience.FogCapture;
import com.furiah.visuals.module.ambience.WindStyle;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.ViewFrustum;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.WidgetSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.EntityViewRenderEvent;

public final class AmbienceModule
extends Module {
    public final SliderSetting renderDistance;
    public final ModeSetting<WindMode> windMode;
    public final SliderSetting windDirection;
    public final SliderSetting windStrength;
    public final SliderSetting gustFrequency;
    public final SliderSetting gustStrength;
    public final SliderSetting turbulence;
    public final BooleanSetting overworld;
    public final BooleanSetting nether;
    public final BooleanSetting end;
    public final ModeSetting<Location> location;
    public final BooleanSetting hideUnderwater;
    public final BooleanSetting calmInCombat;
    public final SliderSetting calmOpacity;
    public final BooleanSetting atmosphere;
    public final ModeSetting<Dimension> atmosphereEditing;
    final ColorSetting[] tintColor = new ColorSetting[3];
    final SliderSetting[] tintStrength = new SliderSetting[3];
    final SliderSetting[] fogDistance = new SliderSetting[3];
    public final BooleanSetting wake;
    public final BooleanSetting wakeOthers;
    public final SliderSetting wakeStrength;
    public final SliderSetting totalCap;
    public final BooleanSetting adaptive;
    public final SliderSetting adaptiveFps;
    public final ModeSetting<AmbientStyle> editing;
    private final AmbientStyleBase[] styles;
    private final AmbientStyleBase[] drawOrder;
    final AmbientEnv env = new AmbientEnv();
    final AmbiencePreviews previews = new AmbiencePreviews(this);
    private final Atmosphere air = new Atmosphere();
    private final Camera camera = new Camera();
    private final ViewFrustum frustum = new ViewFrustum();
    private double lastCamX = Double.NaN;
    private double lastCamY;
    private double lastCamZ;
    private boolean reseed;
    private int refillTicks;
    private float quality = 1.0f;
    private long lastFrameNanos;
    private float renderMillis;
    private float tickMillis;
    private boolean skyDrawnThisFrame;
    private int lastDimension = Integer.MIN_VALUE;
    private static final int MAX_WAKE = 16;
    private final double[] wakeX = new double[16];
    private final double[] wakeY = new double[16];
    private final double[] wakeZ = new double[16];
    private final float[] wakeVX = new float[16];
    private final float[] wakeVZ = new float[16];
    private int wakeCount;
    private final float[] fogTint = new float[3];

    public AmbienceModule() {
        super("ambience", "Ambience", "Atmospheric effects that fill the air around you: wind, snow, crystals, fireflies and more.", true);
        BooleanSupplier fixed = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return AmbienceModule.this.windMode.get() == WindMode.FIXED;
            }
        };
        this.renderDistance = (SliderSetting)this.add(((SliderSetting)new SliderSetting("distance", "Render Distance", "Ambience only exists this far around you (never beyond Minecraft's own render distance). It fades out over the last fifth and into the fog, so there is never an edge.", 8.0, 96.0, 32.0, 1.0).unit(" blocks").group("Render Distance")).keywords("radius", "view distance"));
        this.renderDistance.info(new Supplier<String>(){

            @Override
            public String get() {
                int n = AmbienceModule.this.totalEstimate();
                return n == 0 ? "no style is on" : "\u2248 " + AmbienceModule.this.formatCount(n) + " particles";
            }
        }, new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return AmbienceModule.this.totalEstimate() >= Math.min(4000, AmbienceModule.this.totalCap.getInt());
            }
        });
        this.windMode = (ModeSetting)this.add(new ModeSetting<WindMode>("windMode", "Direction", "Where the wind blows.", WindMode.class, WindMode.AUTO).group("Wind"));
        this.windDirection = (SliderSetting)this.add(((SliderSetting)new SliderSetting("windDirection", "Blows Toward", "The compass direction the wind blows toward: 0\u00b0 north, 90\u00b0 east, 180\u00b0 south, 270\u00b0 west.", 0.0, 355.0, 90.0, 5.0).unit("\u00b0").group("Wind")).visibleWhen(fixed));
        this.windStrength = (SliderSetting)this.add(new SliderSetting("windStrength", "Strength", "How hard the wind blows.", 0.0, 100.0, 40.0, 5.0).unit("%").group("Wind"));
        this.gustFrequency = (SliderSetting)this.add(new SliderSetting("gustFrequency", "Gust Frequency", "How often gusts come.", 0.0, 100.0, 35.0, 5.0).unit("%").group("Wind"));
        this.gustStrength = (SliderSetting)this.add(new SliderSetting("gustStrength", "Gust Strength", "How much a gust speeds everything up (the Wind style sends a bunch of streaks with it).", 0.0, 100.0, 50.0, 5.0).unit("%").group("Wind"));
        this.turbulence = (SliderSetting)this.add(new SliderSetting("turbulence", "Turbulence", "Small swirls, so nothing moves in straight lines.", 0.0, 100.0, 30.0, 5.0).unit("%").group("Wind"));
        this.overworld = (BooleanSetting)this.add(new BooleanSetting("overworld", "Overworld", "Shows in the overworld.", true).group("Where & When"));
        this.nether = (BooleanSetting)this.add(new BooleanSetting("nether", "Nether", "Shows in the Nether (it has no sky: Outdoors Only is ignored there).", true).group("Where & When"));
        this.end = (BooleanSetting)this.add(new BooleanSetting("end", "End", "Shows in the End.", true).group("Where & When"));
        this.location = (ModeSetting)this.add(new ModeSetting<Location>("location", "Location", "Where it may show.", Location.class, Location.OUTDOORS).group("Where & When"));
        this.hideUnderwater = (BooleanSetting)this.add(new BooleanSetting("hideUnderwater", "Hide Underwater", "Fades away while your head is under water.", true).group("Where & When"));
        this.calmInCombat = (BooleanSetting)this.add(new BooleanSetting("calm", "Calm in Combat", "While you fight (Target Aura has a target, or you hit someone or were hit in the last 5 s), Ambience fades down so it never gets in the way.", false).group("Where & When"));
        this.calmOpacity = (SliderSetting)this.add(((SliderSetting)new SliderSetting("calmOpacity", "Opacity in Combat", "How much of it stays while you fight.", 0.0, 100.0, 25.0, 5.0).unit("%").group("Where & When")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return AmbienceModule.this.calmInCombat.get();
            }
        }));
        BooleanSupplier atmosphereOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return AmbienceModule.this.atmosphere.get();
            }
        };
        this.atmosphere = (BooleanSetting)this.add(new BooleanSetting("atmosphere", "Atmosphere", "Tints the fog, the sky and the clouds (like a red or a cyan world) and changes how far you see. Off: vanilla.", false).group("Atmosphere"));
        this.atmosphereEditing = (ModeSetting)this.add(((ModeSetting)new ModeSetting<Dimension>("atmosphereDimension", "Dimension", "Each dimension has its own tint and fog; pick the one to change.", Dimension.class, Dimension.OVERWORLD).group("Atmosphere")).visibleWhen(atmosphereOn));
        String[] dimKeys = new String[]{"overworld", "nether", "end"};
        float[] defaultTint = new float[]{45.0f, 40.0f, 40.0f};
        int[] defaultColors = new int[]{-11544321, -50373, -5219073};
        for (int d = 0; d < 3; ++d) {
            final Dimension dim = Dimension.values()[d];
            BooleanSupplier shown = new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return AmbienceModule.this.atmosphere.get() && AmbienceModule.this.atmosphereEditing.get() == dim;
                }
            };
            this.tintColor[d] = (ColorSetting)this.add(((ColorSetting)new ColorSetting("atmo." + dimKeys[d] + ".color", "Tint", "The color the air shifts toward.", ColorSetting.Mode.STATIC, defaultColors[d], defaultColors[d], 1.0).group("Atmosphere")).visibleWhen(shown));
            this.tintStrength[d] = (SliderSetting)this.add(((SliderSetting)new SliderSetting("atmo." + dimKeys[d] + ".strength", "Tint Strength", "How far fog, sky and clouds shift toward the tint (their brightness stays).", 0.0, 100.0, defaultTint[d], 5.0).unit("%").group("Atmosphere")).visibleWhen(shown));
            this.fogDistance[d] = (SliderSetting)this.add(((SliderSetting)new SliderSetting("atmo." + dimKeys[d] + ".fog", "Fog Distance", "Below 1\u00d7 the air is thicker (the fog comes closer); above, it is clearer.", 0.25, 3.0, 1.0, 0.05).unit("\u00d7").group("Atmosphere")).visibleWhen(shown));
        }
        this.wake = (BooleanSetting)this.add(new BooleanSetting("wake", "Player Wake", "Light particles (snow, fireflies, petals, sparks, mist) are pushed aside and swirl behind you when you walk or sprint through them.", true).group("Player Wake"));
        BooleanSupplier wakeOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return AmbienceModule.this.wake.get();
            }
        };
        this.wakeStrength = (SliderSetting)this.add(((SliderSetting)new SliderSetting("wakeStrength", "Strength", "How hard they are pushed.", 0.0, 100.0, 60.0, 5.0).unit("%").group("Player Wake")).visibleWhen(wakeOn));
        this.wakeOthers = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("wakeOthers", "Other Players Too", "Other players leave a wake as well.", false).group("Player Wake")).visibleWhen(wakeOn));
        this.totalCap = (SliderSetting)this.add(((SliderSetting)new SliderSetting("totalCap", "Total Cap", "The most particles all styles together ever show.", 1000.0, 12000.0, 6000.0, 250.0).group("Performance")).keywords("limit", "fps", "lag"));
        this.adaptive = (BooleanSetting)this.add(new BooleanSetting("adaptive", "Adaptive Quality", "When your FPS drops below the value below, density goes down smoothly, and comes back later.", true).group("Performance"));
        this.adaptiveFps = (SliderSetting)this.add(((SliderSetting)new SliderSetting("adaptiveFps", "Keep FPS Above", "The frame rate Adaptive Quality protects.", 20.0, 144.0, 50.0, 1.0).group("Performance")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return AmbienceModule.this.adaptive.get();
            }
        }));
        this.editing = (ModeSetting)new ModeSetting<AmbientStyle>("editing", "Open Style", "The style whose settings are shown.", AmbientStyle.class, AmbientStyle.WIND).nested();
        this.add(this.editing);
        final AmbienceModule self = this;
        this.add(new WidgetSetting("styles", "Styles", "Click a card for its settings; its switch turns it on or off. Any number can be on at once."){

            @Override
            public Widget createWidget() {
                return new AmbienceCardsWidget(self);
            }
        }.group("Styles"));
        AmbientStyle[] types = AmbientStyle.values();
        this.styles = new AmbientStyleBase[types.length];
        for (final AmbientStyle type : types) {
            AmbientStyleBase s;
            this.styles[type.ordinal()] = s = type.create(this);
            this.add(s.on);
            Runnable changed = new Runnable(){

                @Override
                public void run() {
                    AmbienceModule.this.previews.settingsChanged(type);
                }
            };
            s.on.addListener(changed);
            for (Setting setting : s.getSettings()) {
                this.add(setting);
                setting.addListener(changed);
            }
        }
        AmbientStyle[] order = new AmbientStyle[]{AmbientStyle.GROUND_MIST, AmbientStyle.BOKEH, AmbientStyle.PETALS, AmbientStyle.SNOWFALL, AmbientStyle.WIRE_CRYSTALS, AmbientStyle.PLEXUS, AmbientStyle.CIRCUIT_LINES, AmbientStyle.FIREFLIES, AmbientStyle.EMBERS, AmbientStyle.COMET_SPARKS, AmbientStyle.WIND};
        ArrayList<Object> list = new ArrayList<Object>();
        for (AmbientStyle t : order) {
            list.add(this.style(t));
        }
        for (AmbientStyleBase s : this.styles) {
            if (list.contains(s) || !s.spec.volume) continue;
            list.add(s);
        }
        this.drawOrder = list.toArray(new AmbientStyleBase[0]);
    }

    public AmbientStyleBase style(AmbientStyle type) {
        return this.styles[type.ordinal()];
    }

    AmbientStyleBase[] styles() {
        return this.styles;
    }

    float minecraftDistance() {
        return Math.max(32, Minecraft.func_71410_x().field_71474_y.field_151451_c * 16);
    }

    int totalEstimate() {
        int sum = 0;
        for (AmbientStyleBase s : this.styles) {
            if (!s.isOn() || !s.spec.volume) continue;
            sum += s.estimate(s.radius(this.env));
        }
        return Math.min(sum, this.totalCap.getInt());
    }

    String formatCount(int n) {
        if (n >= 1000) {
            return String.format(Locale.ROOT, "%.1fk", Float.valueOf((float)n / 1000.0f));
        }
        return Integer.toString(n);
    }

    @Override
    public void onTick() {
        float target;
        double dz;
        double dy;
        double dx;
        Entity view;
        long start = System.nanoTime();
        Minecraft mc = Minecraft.func_71410_x();
        Object object = view = mc.func_175606_aa() != null ? mc.func_175606_aa() : mc.field_71439_g;
        if (mc.field_71441_e == null || view == null) {
            return;
        }
        this.env.world = mc.field_71441_e;
        this.env.paused = mc.func_147113_T();
        ++this.env.tickCount;
        this.env.camX = view.field_70165_t;
        this.env.camY = view.field_70163_u + (double)view.func_70047_e();
        this.env.camZ = view.field_70161_v;
        int dim = mc.field_71441_e.field_73011_w.func_177502_q();
        if (dim != this.lastDimension) {
            this.lastDimension = dim;
            this.reseed = true;
        }
        if (!Double.isNaN(this.lastCamX) && (dx = this.env.camX - this.lastCamX) * dx + (dy = this.env.camY - this.lastCamY) * dy + (dz = this.env.camZ - this.lastCamZ) * dz > Math.pow(Math.max(12.0, this.renderDistance.get() * 0.5), 2.0)) {
            this.reseed = true;
            this.env.forgetGround();
        }
        this.lastCamX = this.env.camX;
        this.lastCamY = this.env.camY;
        this.lastCamZ = this.env.camZ;
        this.env.radius = Math.min(this.renderDistance.getFloat(), this.minecraftDistance());
        boolean sky = !mc.field_71441_e.field_73011_w.func_177495_o();
        this.env.dayCycle = dim == 0 || sky && dim != 1 && dim != -1;
        this.env.outdoorsOnly = this.location.get() == Location.OUTDOORS && sky && dim != -1;
        float sun = MathHelper.func_76134_b((float)(mc.field_71441_e.func_72826_c(1.0f) * (float)Math.PI * 2.0f));
        this.env.daylight = AmbienceModule.smooth(-0.18f, 0.18f, sun);
        this.env.light = this.env.dayCycle ? (0.36f + 0.64f * this.env.daylight) * (1.0f - 0.3f * mc.field_71441_e.func_72867_j(1.0f)) : (dim == -1 ? 0.75f : 0.6f);
        this.env.tickCache();
        boolean allowed = this.dimensionAllowed(dim);
        boolean underwater = this.hideUnderwater.get() && view.func_70055_a(Material.field_151586_h);
        float f = target = allowed && !underwater ? 1.0f : 0.0f;
        if (this.calmInCombat.get() && this.fighting(mc)) {
            target = Math.min(target, this.calmOpacity.getFloat() / 100.0f);
        }
        this.env.globalAlpha = this.env.globalAlpha + (target - this.env.globalAlpha) * (target < this.env.globalAlpha ? 0.14f : 0.07f);
        if (Math.abs(target - this.env.globalAlpha) < 0.003f) {
            this.env.globalAlpha = target;
        }
        if (!this.env.paused) {
            this.env.wind.tick(0.05f, this.windMode.get() == WindMode.FIXED ? this.windDirection.getFloat() : Float.NaN, this.windStrength.getFloat() / 100.0f, this.gustFrequency.getFloat() / 100.0f, this.gustStrength.getFloat() / 100.0f, this.turbulence.getFloat() / 100.0f);
            this.collectWake(mc);
            this.updateQuality(mc);
            float scale = this.quality * this.capScale();
            boolean again = this.reseed;
            this.reseed = false;
            this.refillTicks = again ? 10 : Math.max(0, this.refillTicks - 1);
            for (AmbientStyleBase s : this.styles) {
                s.tick(this.env, scale, again, this.refillTicks > 0);
            }
        }
        float ms = (float)(System.nanoTime() - start) / 1000000.0f;
        this.tickMillis = this.tickMillis == 0.0f ? ms : this.tickMillis + (ms - this.tickMillis) * 0.05f;
    }

    private static float smooth(float e0, float e1, float x) {
        float t = Math.max(0.0f, Math.min(1.0f, (x - e0) / (e1 - e0)));
        return t * t * (3.0f - 2.0f * t);
    }

    private boolean dimensionAllowed(int dim) {
        return dim == -1 ? this.nether.get() : (dim == 1 ? this.end.get() : this.overworld.get());
    }

    private float capScale() {
        int sum = 0;
        for (AmbientStyleBase s : this.styles) {
            if (!s.isOn() || !s.spec.volume) continue;
            sum += s.estimate(s.radius(this.env));
        }
        return sum <= this.totalCap.getInt() ? 1.0f : (float)this.totalCap.getInt() / (float)sum;
    }

    private void updateQuality(Minecraft mc) {
        if (!this.adaptive.get()) {
            this.quality = 1.0f;
            return;
        }
        int fps = Minecraft.func_175610_ah();
        float want = this.adaptiveFps.getFloat();
        if (fps > 0 && (float)fps < want) {
            this.quality = Math.max(0.3f, this.quality - 0.015f);
        } else if ((float)fps > want * 1.15f) {
            this.quality = Math.min(1.0f, this.quality + 0.004f);
        }
    }

    private boolean fighting(Minecraft mc) {
        return Combat.fighting();
    }

    private void collectWake(Minecraft mc) {
        this.wakeCount = 0;
        if (!this.wake.get() || mc.field_71441_e == null) {
            return;
        }
        List players = mc.field_71441_e.field_73010_i;
        float r = this.env.radius + 2.0f;
        for (int i = 0; i < players.size() && this.wakeCount < 16; ++i) {
            double dz;
            double dx;
            double vz;
            double vx;
            EntityPlayer p = (EntityPlayer)players.get(i);
            if (p != mc.field_71439_g && !this.wakeOthers.get() || p.func_175149_v() || p.func_82150_aj() || (vx = (p.field_70165_t - p.field_70169_q) * 20.0) * vx + (vz = (p.field_70161_v - p.field_70166_s) * 20.0) * vz < 1.2 || (dx = p.field_70165_t - this.env.camX) * dx + (dz = p.field_70161_v - this.env.camZ) * dz > (double)(r * r)) continue;
            this.wakeX[this.wakeCount] = p.field_70165_t;
            this.wakeY[this.wakeCount] = p.field_70163_u + 0.9;
            this.wakeZ[this.wakeCount] = p.field_70161_v;
            this.wakeVX[this.wakeCount] = (float)vx;
            this.wakeVZ[this.wakeCount] = (float)vz;
            ++this.wakeCount;
        }
    }

    boolean wakeActive() {
        return this.wakeCount > 0;
    }

    void wake(AmbientPool p, int i, float dt) {
        float strength = this.wakeStrength.getFloat() / 100.0f;
        for (int s = 0; s < this.wakeCount; ++s) {
            double dz;
            double dx;
            double d2;
            double dy = p.y[i] - this.wakeY[s];
            if (dy < -1.4 || dy > 1.4 || (d2 = (dx = p.x[i] - this.wakeX[s]) * dx + (dz = p.z[i] - this.wakeZ[s]) * dz) > 3.2 || d2 < 1.0E-6) continue;
            double d = Math.sqrt(d2);
            float speed = (float)Math.sqrt(this.wakeVX[s] * this.wakeVX[s] + this.wakeVZ[s] * this.wakeVZ[s]);
            float fall = (float)(1.0 - d / 1.8);
            float push = strength * fall * Math.min(1.0f, speed / 5.6f) * 9.0f;
            double nx = dx / d;
            double nz = dz / d;
            double side = nx * (double)this.wakeVZ[s] - nz * (double)this.wakeVX[s] >= 0.0 ? 1.0 : -1.0;
            float mx = this.wakeVX[s] / Math.max(0.1f, speed);
            float mz = this.wakeVZ[s] / Math.max(0.1f, speed);
            int n = i;
            p.kx[n] = p.kx[n] + (float)((nx * 0.8 + (double)mx * 0.5 - nz * side * 0.5) * (double)push * (double)dt * 4.0);
            int n2 = i;
            p.kz[n2] = p.kz[n2] + (float)((nz * 0.8 + (double)mz * 0.5 + nx * side * 0.5) * (double)push * (double)dt * 4.0);
            int n3 = i;
            p.ky[n3] = p.ky[n3] + (float)((double)(push * dt) * (0.8 - dy * 0.3));
        }
    }

    private boolean anyParticles() {
        for (AmbientStyleBase s : this.styles) {
            if (s.count() <= 0 && (!(s.presence > 0.0f) || s.spec.volume)) continue;
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void onRenderWorld(float partialTicks) {
        long now = GameClock.nanos();
        float dt = this.lastFrameNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrameNanos) / 1.0E9f);
        this.lastFrameNanos = now;
        Minecraft mc = Minecraft.func_71410_x();
        this.updateAtmosphere(dt, mc);
        if (!this.anyParticles()) {
            return;
        }
        long start = System.nanoTime();
        Textures.ensureAmbienceLoaded();
        RenderState.begin();
        try {
            this.frame(mc, partialTicks, dt);
            if (!this.skyDrawnThisFrame) {
                this.env.skyPass = false;
                for (AmbientStyleBase s : this.styles) {
                    if (s.spec.volume || !(s.presence > 0.0f)) continue;
                    s.drawSky(this.env);
                    Vfx.flush();
                }
            }
            this.skyDrawnThisFrame = false;
            for (AmbientStyleBase s : this.drawOrder) {
                if (s.count() <= 0) continue;
                s.draw(this.env);
                Vfx.flush();
                RenderState.additive();
            }
        }
        finally {
            RenderState.end();
        }
        float ms = (float)(System.nanoTime() - start) / 1000000.0f;
        this.renderMillis = this.renderMillis == 0.0f ? ms : this.renderMillis + (ms - this.renderMillis) * 0.05f;
    }

    private void frame(Minecraft mc, float partialTicks, float dt) {
        Entity v;
        this.camera.captureModelView();
        Vfx.setCamera(this.camera);
        this.frustum.capture();
        this.env.cam = this.camera;
        this.env.frustum = this.frustum;
        this.env.partialTicks = partialTicks;
        this.env.viewX = mc.func_175598_ae().field_78730_l;
        this.env.viewY = mc.func_175598_ae().field_78731_m;
        this.env.viewZ = mc.func_175598_ae().field_78728_n;
        Object object = v = mc.func_175606_aa() != null ? mc.func_175606_aa() : mc.field_71439_g;
        if (v != null) {
            this.env.eyeX = v.field_70142_S + (v.field_70165_t - v.field_70142_S) * (double)partialTicks;
            this.env.eyeY = v.field_70137_T + (v.field_70163_u - v.field_70137_T) * (double)partialTicks + (double)v.func_70047_e();
            this.env.eyeZ = v.field_70136_U + (v.field_70161_v - v.field_70136_U) * (double)partialTicks;
        }
        this.env.frameDt = this.env.paused ? 0.0f : dt;
        this.env.time += (double)this.env.frameDt;
        FogCapture.apply(this.env, this.minecraftDistance());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderSkyPass(float partialTicks) {
        if (!this.isEnabled()) {
            return;
        }
        boolean any = false;
        for (AmbientStyleBase s : this.styles) {
            any |= !s.spec.volume && s.presence > 0.0f;
        }
        if (!any) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        Textures.ensureAmbienceLoaded();
        RenderState.begin();
        try {
            this.camera.captureModelView();
            Vfx.setCamera(this.camera);
            this.env.cam = this.camera;
            this.env.partialTicks = partialTicks;
            this.env.skyPass = true;
            for (AmbientStyleBase s : this.styles) {
                if (s.spec.volume || !(s.presence > 0.0f)) continue;
                s.drawSky(this.env);
                Vfx.flush();
            }
        }
        finally {
            RenderState.end();
        }
        this.skyDrawnThisFrame = true;
    }

    private int dimensionIndex(int dim) {
        return dim == -1 ? 1 : (dim == 1 ? 2 : 0);
    }

    private void updateAtmosphere(float dt, Minecraft mc) {
        if (mc.field_71441_e == null) {
            return;
        }
        int d = this.dimensionIndex(mc.field_71441_e.field_73011_w.func_177502_q());
        boolean on = this.atmosphere.get();
        ColorSetting tint = this.tintColor[d];
        this.air.update(dt, tint.getColor(0.0f) | 0xFF000000, tint.getColor(0.5f) | 0xFF000000, tint.getColor(1.0f) | 0xFF000000, on ? this.tintStrength[d].getFloat() / 100.0f : 0.0f, on ? this.fogDistance[d].getFloat() : 1.0f);
    }

    public Vec3 tintSky(Vec3 sky) {
        return this.isEnabled() ? this.air.tint(2, sky, 1.0f) : sky;
    }

    public Vec3 tintClouds(Vec3 clouds) {
        return this.isEnabled() ? this.air.tint(1, clouds, 0.85f) : clouds;
    }

    public boolean tintsFog() {
        return this.isEnabled() && this.air.active();
    }

    @Override
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        Material m;
        if (!this.air.active()) {
            return;
        }
        if (event.block != null && ((m = event.block.func_149688_o()) == Material.field_151586_h || m == Material.field_151587_i)) {
            return;
        }
        this.air.tint(0, event.red, event.green, event.blue, this.fogTint, 1.0f);
        event.red = this.fogTint[0];
        event.green = this.fogTint[1];
        event.blue = this.fogTint[2];
    }

    @Override
    public void onRenderFog(EntityViewRenderEvent.RenderFogEvent event) {
        if (!this.air.fogChanged()) {
            return;
        }
        FogCapture.scaleFog(event, this.air.fogFactor());
    }

    public float fogFactor() {
        return this.isEnabled() && this.air.fogChanged() ? this.air.fogFactor() : 1.0f;
    }

    @Override
    public void onWorldChange() {
        for (AmbientStyleBase s : this.styles) {
            s.clear();
        }
        this.lastCamX = Double.NaN;
        this.env.world = null;
        this.env.forgetGround();
        this.wakeCount = 0;
        this.reseed = true;
    }

    @Override
    protected void onDisable() {
        this.onWorldChange();
        this.air.reset();
        this.lastFrameNanos = 0L;
    }

    @Override
    public int getAccentColor(double time) {
        return this.style((AmbientStyle)this.editing.get()).color.getDisplayColor();
    }

    @Override
    public boolean previewsInWorld() {
        return true;
    }

    @Override
    public boolean drawsWithHudHidden() {
        return true;
    }

    @Override
    public boolean isGroupCollapsible(String group) {
        return "Wind".equals(group) || "Where & When".equals(group) || "Atmosphere".equals(group) || "Player Wake".equals(group) || "Performance".equals(group);
    }

    @Override
    public boolean isGroupCollapsedByDefault(String group) {
        return "Player Wake".equals(group) || "Performance".equals(group);
    }

    @Override
    public String summary() {
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (AmbientStyleBase s : this.styles) {
            if (!s.isOn() || n++ >= 2) continue;
            sb.append(sb.length() > 0 ? ", " : "").append(s.styleName());
        }
        if (n == 0) {
            return "No style on";
        }
        return n > 2 ? sb + " +" + (n - 2) : sb.toString();
    }

    @Override
    public String getPreviewInfo() {
        int n = 0;
        for (AmbientStyleBase s : this.styles) {
            n += s.count();
        }
        if (n == 0 && this.renderMillis <= 0.0f) {
            return null;
        }
        return String.format(Locale.ROOT, "Ambience: %s particles, %.2f ms / frame", this.formatCount(n), Float.valueOf(this.renderMillis + this.tickMillis / 3.0f));
    }

    public boolean openStylePageForTest(AmbientStyle type) {
        this.editing.set(type);
        return MenuNav.openStylePage(this, this.style(type));
    }

    public int cardPreviewCountForTest(AmbientStyle type) {
        return this.previews.cardCountForTest(type);
    }

    public int bigPreviewCountForTest() {
        return this.previews.bigCountForTest();
    }

    public float bigPreviewPresenceForTest() {
        return this.previews.bigPresenceForTest();
    }

    public String previewSettingForTest(AmbientStyle type, boolean big, String id) {
        return this.previews.twinSettingForTest(type, big, id);
    }

    public float previewWindForTest() {
        return this.previews.windSpeedForTest();
    }

    public void previewPressForTest(int button) {
        AmbiencePreviewWidget w = AmbiencePreviewWidget.lastShown;
        if (w != null) {
            w.press(button);
        }
    }

    public Boolean previewDayForTest() {
        AmbiencePreviewWidget w = AmbiencePreviewWidget.lastShown;
        return w == null ? null : Boolean.valueOf(w.dayForTest());
    }

    public float[] previewDrawsForTest() {
        return new float[]{this.previews.drawsForTest(), this.previews.drawMillisForTest()};
    }

    public String countsForTest() {
        StringBuilder sb = new StringBuilder();
        for (AmbientStyleBase s : this.styles) {
            if (s.count() <= 0) continue;
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(s.describe());
        }
        return sb.length() == 0 ? "none" : sb.toString();
    }

    public int countForTest(AmbientStyle type) {
        return this.style(type).count();
    }

    public float renderMillisForTest() {
        return this.renderMillis;
    }

    public float tickMillisForTest() {
        return this.tickMillis;
    }

    public float globalAlphaForTest() {
        return this.env.globalAlpha;
    }

    public float windDegreesForTest() {
        return this.env.wind.compassDegrees();
    }

    public boolean windAt(double x, double y, double z, float[] out) {
        if (!this.isEnabled()) {
            return false;
        }
        this.env.wind.velocity(x, y, z, 1.0f, out);
        return true;
    }

    public float windSpeedForTest() {
        return this.env.wind.speed;
    }

    public double farthestForTest(AmbientStyle type) {
        AmbientStyleBase s = this.style(type);
        double far = 0.0;
        if (s.pool != null) {
            for (int i = 0; i < s.pool.count; ++i) {
                double dx = s.pool.x[i] - this.env.camX;
                double dz = s.pool.z[i] - this.env.camZ;
                far = Math.max(far, Math.sqrt(dx * dx + dz * dz));
            }
        }
        return far;
    }

    public int coveredForTest(AmbientStyle type) {
        AmbientStyleBase s = this.style(type);
        int n = 0;
        if (s.pool != null) {
            for (int i = 0; i < s.pool.count; ++i) {
                double g = this.env.groundAt(s.pool.x[i], s.pool.z[i]);
                if (Double.isNaN(g) || !(s.pool.y[i] < g - 0.05)) continue;
                ++n;
            }
        }
        return n;
    }

    public int insideBlocksForTest(AmbientStyle type) {
        AmbientStyleBase s = this.style(type);
        int n = 0;
        if (s.pool != null) {
            for (int i = 0; i < s.pool.count; ++i) {
                if (!this.env.solidAt(s.pool.x[i], s.pool.y[i], s.pool.z[i])) continue;
                ++n;
            }
        }
        return n;
    }

    public boolean atmosphereActiveForTest() {
        return this.air.active();
    }

    public int estimateForTest() {
        return this.totalEstimate();
    }

    public int windBlockedForTest() {
        return ((WindStyle)this.style(AmbientStyle.WIND)).blockedForTest();
    }

    public double checksumForTest() {
        double sum = this.env.time;
        for (AmbientStyleBase s : this.styles) {
            if (s.pool == null) continue;
            for (int i = 0; i < s.pool.count; ++i) {
                sum += s.pool.x[i] * 3.0 + s.pool.y[i] * 5.0 + s.pool.z[i] * 7.0;
            }
        }
        return sum;
    }

    public float presenceForTest(AmbientStyle type) {
        return this.style((AmbientStyle)type).presence;
    }

    public float[] fogForTest() {
        return new float[]{this.env.fogStart, this.env.fogEnd};
    }

    public int[] balanceForTest(AmbientStyle type, double dirX, double dirZ) {
        AmbientStyleBase s = this.style(type);
        int ahead = 0;
        int behind = 0;
        int kicked = 0;
        int near = 0;
        if (s.pool != null) {
            for (int i = 0; i < s.pool.count; ++i) {
                double dx = s.pool.x[i] - this.env.camX;
                double dz = s.pool.z[i] - this.env.camZ;
                if (dx * dirX + dz * dirZ >= 0.0) {
                    ++ahead;
                } else {
                    ++behind;
                }
                if (dx * dx + dz * dz < 100.0) {
                    ++near;
                }
                if (s.pool.kx[i] == 0.0f && s.pool.ky[i] == 0.0f && s.pool.kz[i] == 0.0f) continue;
                ++kicked;
            }
        }
        return new int[]{ahead, behind, kicked, near};
    }

    public int totalCountForTest() {
        int n = 0;
        for (AmbientStyleBase s : this.styles) {
            n += s.count();
        }
        return n;
    }

    public static enum Dimension implements Displayable
    {
        OVERWORLD("Overworld", "The overworld's air"),
        NETHER("Nether", "The Nether's air"),
        END("End", "The End's air");

        private final String displayName;
        private final String description;

        private Dimension(String displayName, String description) {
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

    public static enum Location implements Displayable
    {
        OUTDOORS("Outdoors Only", "Only where the sky is visible: nothing under roofs or in caves"),
        EVERYWHERE("Everywhere", "Indoors and in caves too");

        private final String displayName;
        private final String description;

        private Location(String displayName, String description) {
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

    public static enum WindMode implements Displayable
    {
        AUTO("Auto", "Turns slowly by itself"),
        FIXED("Fixed", "Always blows the same way");

        private final String displayName;
        private final String description;

        private WindMode(String displayName, String description) {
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


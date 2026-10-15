/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ServerData
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.effect.EntityLightningBolt
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 *  net.minecraft.world.WorldProvider
 *  net.minecraftforge.client.IRenderHandler
 *  net.minecraftforge.client.event.EntityViewRenderEvent$FogColors
 */
package com.furiah.visuals.module.sky;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.sky.Meteors;
import com.furiah.visuals.module.sky.SkyImage;
import com.furiah.visuals.module.sky.SkyRenderer;
import com.furiah.visuals.module.sky.SkySettings;
import com.furiah.visuals.module.sky.SkyStyle;
import com.furiah.visuals.module.sky.SkyStyleSetting;
import com.furiah.visuals.module.sky.SkyToolsWidget;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.GpuTimer;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.StringMapSetting;
import com.furiah.visuals.setting.WidgetSetting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.client.event.EntityViewRenderEvent;

public final class SkyModule
extends Module {
    private static final float HOVER_FADE_SECONDS = 0.6f;
    private static final long HOVER_DELAY_MS = 300L;
    private static final long HOVER_TIMEOUT_MS = 150L;
    public final SkyStyleSetting style;
    private final Map<SkyStyle, SkySettings> skies = new EnumMap<SkyStyle, SkySettings>(SkyStyle.class);
    public final BooleanSetting perServer;
    private final StringMapSetting serverStyles;
    public final BooleanSetting hoverPreview;
    private final Map<SkyStyle, Setting[]> options = new EnumMap<SkyStyle, Setting[]>(SkyStyle.class);
    private final Map<SkyStyle, float[]> optionValues = new EnumMap<SkyStyle, float[]>(SkyStyle.class);
    public final ModeSetting<Center> kaleidoCenter;
    public final BooleanSetting watcherInvert;
    private final SkyRenderer renderer = new SkyRenderer();
    private final SkyRenderer.Frame frame = new SkyRenderer.Frame();
    private final Meteors meteors = new Meteors();
    private final GpuTimer gpuTimer = new GpuTimer();
    private final SkyImage image;
    private final IRenderHandler skyHandler;
    private final IRenderHandler noClouds;
    private WorldProvider skyProvider;
    private IRenderHandler previousSky;
    private WorldProvider cloudProvider;
    private IRenderHandler previousClouds;
    private boolean broken;
    private String status;
    private long movedFrame;
    private long lastGameNanos;
    private long lastMenuNanos;
    private final double[] skyTimes;
    private final double[] spinAngles;
    private SkyStyle shown;
    private SkyStyle fadingFrom;
    private float fade;
    private float fadeSeconds;
    private boolean shownByHover;
    private SkyStyle hoverCandidate;
    private long hoverSince;
    private long hoverLastCall;
    private long lastMenuFrame;
    private boolean measuring;
    private int measureRepeat;
    private float flash;
    private String lastServer;
    private boolean applyingServerStyle;
    private float night;
    private float visibility;
    private float worldRain;
    private boolean inWorld;
    private double viewX;
    private double viewY;
    private double viewZ;
    private boolean forCards;
    private float bassAverage;
    private float beat;
    private float musicForTest;
    private long thumbsDrawnNanos;
    private final float[] cardViews;
    private final float[] fogIn;
    private final float[] fogOut;
    SkyToolsWidget tools;
    private boolean pickStyle;
    private float pickCustom;
    private int pickA;
    private int pickB;
    private static final float[] NO_OPTIONS = new float[8];

    public SkyModule() {
        super("dynamic_skies", "Dynamic Skies", "Living, animated skies, from liquid marble to code rain.", true);
        this.image = new SkyImage(new File(new File(Minecraft.func_71410_x().field_71412_D, "config"), "furiahsvisuals/sky.png"));
        this.skyHandler = new IRenderHandler(){

            public void render(float partialTicks, WorldClient world, Minecraft mc) {
                SkyModule.this.renderSky(partialTicks, world, mc);
            }
        };
        this.noClouds = new IRenderHandler(){

            public void render(float partialTicks, WorldClient world, Minecraft mc) {
            }
        };
        this.movedFrame = -1L;
        this.skyTimes = new double[SkyStyle.values().length];
        this.spinAngles = new double[SkyStyle.values().length];
        this.fade = 1.0f;
        this.fadeSeconds = 1.5f;
        this.measureRepeat = 1;
        this.night = 1.0f;
        this.visibility = 1.0f;
        this.musicForTest = -1.0f;
        this.cardViews = new float[SkyStyle.values().length * 2];
        this.fogIn = new float[3];
        this.fogOut = new float[3];
        Supplier<String> noMusic = new Supplier<String>(){

            @Override
            public String get() {
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                return wm == null ? "Needs the WaterMark's Audio module" : wm.musicUnavailableReason();
            }
        };
        this.style = (SkyStyleSetting)this.add(((SkyStyleSetting)new SkyStyleSetting(this).group("Sky")).keywords("animated sky", "sky", "skybox", "dynamic skies", "style", "background"));
        this.add(((WidgetSetting)new WidgetSetting("skyTools", "This Sky's Settings", "Copy another sky's settings, give every sky this one's, or put this sky back to its defaults."){

            @Override
            public Widget createWidget() {
                return new SkyToolsWidget(SkyModule.this);
            }
        }.group("Sky")).keywords("copy from", "apply to all skies", "reset this sky", "per sky"));
        this.registerOptions();
        for (SkyStyle s : SkyStyle.values()) {
            SettingStyle own = this.owner(s);
            Setting[] opts = this.options.get(s);
            if (opts != null) {
                for (Setting x : opts) {
                    this.add(((Setting)x.group(s.displayName())).ownedBy(own));
                }
            }
            SkySettings k = new SkySettings(s, own, noMusic);
            for (Setting x : k.common) {
                this.add(x);
            }
            if (opts != null) {
                k.setOwn(opts);
            }
            k.recordDefaults();
            this.skies.put(s, k);
        }
        this.kaleidoCenter = this.mode(SkyStyle.KALEIDOSCOPE, 5);
        this.watcherInvert = this.bool(SkyStyle.THE_WATCHER, 5);
        this.perServer = (BooleanSetting)this.add(new BooleanSetting("perServer", "Remember Per Server", "Each server (and singleplayer) keeps the sky you picked there.", false).group("Switching"));
        this.serverStyles = this.add(new StringMapSetting("serverStyles"));
        this.hoverPreview = (BooleanSetting)this.add(new BooleanSetting("hoverPreview", "Preview On Hover", "Hovering a card shows its sky on the real sky behind this menu.", true).group("Switching"));
        this.style.addListener(new Runnable(){

            @Override
            public void run() {
                SkyModule.this.rememberForServer();
                MenuMemory.markSeen(((SkyStyle)SkyModule.this.style.get()).seenKey());
            }
        });
        this.perServer.addListener(new Runnable(){

            @Override
            public void run() {
                SkyModule.this.rememberForServer();
            }
        });
        this.frame.options = new SkyRenderer.Options(){

            @Override
            public float[] of(SkyStyle s) {
                return SkyModule.this.optionsOf(s);
            }
        };
        this.frame.prepare = new SkyRenderer.Prepare(){

            @Override
            public void apply(SkyStyle s, SkyRenderer.Frame f) {
                SkyModule.this.applySky(s, f);
            }
        };
    }

    @Override
    public String[] getLegacyIds() {
        return new String[]{"sky"};
    }

    @Override
    public String[] getLegacyNames() {
        return new String[]{"Animated Sky"};
    }

    public SkySettings of(SkyStyle s) {
        return this.skies.get(s);
    }

    public SkySettings current() {
        return this.skies.get(this.style.get());
    }

    boolean isModified(SkyStyle s) {
        return this.skies.get(s).isModified();
    }

    void copyInto(SkyStyle from, SkyStyle to) {
        if (from != to) {
            this.skies.get(to).copyFrom(this.skies.get(from));
        }
    }

    void applyToAll(SkyStyle from) {
        for (SkyStyle s : SkyStyle.values()) {
            this.copyInto(from, s);
        }
    }

    void resetSky(SkyStyle s) {
        this.skies.get(s).reset();
    }

    @Override
    public boolean afterLoad(JsonObject json) {
        MenuMemory.markSeen(((SkyStyle)this.style.get()).seenKey());
        if (!SkySettings.hasSharedSettings(json, this.skies.get(SkyStyle.values()[0]))) {
            return false;
        }
        JsonObject when = json.has("whenPerSky") && json.get("whenPerSky").isJsonObject() ? json.getAsJsonObject("whenPerSky") : new JsonObject();
        SkyStyle[] skyStyleArray = SkyStyle.values();
        int n = skyStyleArray.length;
        for (int i = 0; i < n; ++i) {
            JsonElement w;
            SkyStyle s;
            this.skies.get(s).carryOver(json, (w = when.get((s = skyStyleArray[i]).name())) != null && w.isJsonPrimitive() ? w.getAsString() : null);
        }
        return true;
    }

    private SettingStyle owner(final SkyStyle s) {
        return new SettingStyle(){

            @Override
            public String styleName() {
                return s.displayName();
            }

            @Override
            public boolean isShown() {
                return SkyModule.this.style.get() == s;
            }

            @Override
            public boolean isActive() {
                return SkyModule.this.style.get() == s;
            }

            @Override
            public boolean isMultiple() {
                return false;
            }

            @Override
            public void show() {
                SkyModule.this.style.set(s);
            }

            @Override
            public String kind() {
                return "sky";
            }

            @Override
            public String kinds() {
                return "skies";
            }

            @Override
            public String searchGroup(String group) {
                return group == null || group.equals(s.displayName()) ? s.displayName() : s.displayName() + " \u203a " + group;
            }

            @Override
            public boolean foundElsewhereByNameOnly() {
                return true;
            }
        };
    }

    private static SliderSetting slider(String id, String name, String description, double min, double max, double def, double step, String unit) {
        SliderSetting x = new SliderSetting(id, name, description, min, max, def, step);
        if (unit != null) {
            x.unit(unit);
        }
        return x;
    }

    private void options(SkyStyle s, Setting ... settings) {
        this.options.put(s, settings);
        this.optionValues.put(s, new float[8]);
    }

    private void registerOptions() {
        this.options(SkyStyle.CIRCUIT_MAZE, SkyModule.slider("circuit.density", "Trace Density", "How tightly packed the traces are.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("circuit.pulses", "Pulses", "Bright pulses running along the traces.", 0.0, 1.0, 0.6, 0.05, null), SkyModule.slider("circuit.flicker", "Flicker", "How much the traces flicker.", 0.0, 1.0, 0.5, 0.05, null));
        final ModeSetting<Center> center = new ModeSetting<Center>("kaleido.center", "Center", "Where the tunnel opens.", Center.class, Center.ZENITH);
        this.options(SkyStyle.KALEIDOSCOPE, new Setting[]{SkyModule.slider("kaleido.petals", "Petals", "Points of each star.", 4.0, 12.0, 8.0, 1.0, null), SkyModule.slider("kaleido.spacing", "Ring Spacing", "Room between the nested rings.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("kaleido.zoom", "Zoom Speed", "How fast the rings flow outwards.", 0.0, 2.0, 1.0, 0.05, "x"), SkyModule.slider("kaleido.spin", "Rotation", "How fast the stars turn (below 0: the other way).", -1.0, 1.0, 0.2, 0.05, null), SkyModule.slider("kaleido.blur", "Outer Blur", "How soft the big outer rings get.", 0.0, 1.0, 0.6, 0.05, null), center, SkyModule.slider("kaleido.direction", "Direction", "Where on the horizon (0 north, 90 east).", 0.0, 359.0, 0.0, 1.0, "\u00b0").visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return center.get() == Center.HORIZON;
            }
        })});
        this.options(SkyStyle.THE_WATCHER, SkyModule.slider("watcher.direction", "Direction", "Where the eye is (0 north, 90 east).", 0.0, 359.0, 0.0, 1.0, "\u00b0"), SkyModule.slider("watcher.height", "Height", "How high above the horizon.", 5.0, 80.0, 28.0, 1.0, "\u00b0"), SkyModule.slider("watcher.size", "Size", "How big the eye is.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("watcher.blink", "Blink Rate", "How often it blinks.", 0.0, 1.0, 0.5, 0.05, null), new BooleanSetting("watcher.follow", "Follow Me", "The pupil follows where you look.", true), new BooleanSetting("watcher.invert", "Invert", "A black sky with white dots.", false), SkyModule.slider("watcher.dots", "Dot Size", "Size of the halftone dots.", 0.5, 2.0, 1.0, 0.05, "x"));
        this.options(SkyStyle.MEGASTRUCTURE, SkyModule.slider("mega.lights", "Light Density", "How many lights there are.", 0.0, 1.0, 0.6, 0.05, null), SkyModule.slider("mega.drift", "Drift Speed", "How fast you drift through it.", 0.0, 2.0, 1.0, 0.05, "x"), SkyModule.slider("mega.direction", "Drift Direction", "Which way you drift (0 north, 90 east).", 0.0, 359.0, 90.0, 1.0, "\u00b0"), SkyModule.slider("mega.dark", "Panel Darkness", "How dark the metal is.", 0.0, 1.0, 0.6, 0.05, null), SkyModule.slider("mega.twinkle", "Twinkle", "How much the lights twinkle.", 0.0, 1.0, 0.5, 0.05, null));
        this.options(SkyStyle.CODE_RAIN, SkyModule.slider("rain.columns", "Column Density", "How many columns fall.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("rain.speed", "Fall Speed", "How fast they fall.", 0.2, 3.0, 1.0, 0.05, "x"), SkyModule.slider("rain.tail", "Tail Length", "How long each trail is.", 0.2, 2.0, 1.0, 0.05, "x"), SkyModule.slider("rain.glyph", "Glyph Size", "How big the characters are.", 0.5, 2.0, 1.0, 0.05, "x"));
        this.options(SkyStyle.PLASMA_VEINS, SkyModule.slider("plasma.density", "Vein Density", "How many veins there are.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("plasma.thickness", "Thickness", "How thick the veins are.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("plasma.flow", "Flow Speed", "How fast they move.", 0.0, 2.0, 1.0, 0.05, "x"), SkyModule.slider("plasma.sparks", "Sparks", "Sparks running along the veins.", 0.0, 1.0, 0.5, 0.05, null));
        this.options(SkyStyle.NEON_FRACTURE, SkyModule.slider("fracture.density", "Crack Density", "How many cracks there are.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("fracture.flashes", "Flash Rate", "How often flashes run along the cracks.", 0.0, 1.0, 0.5, 0.05, null), SkyModule.slider("fracture.band", "Band Height", "Where the brightest band is, above the horizon.", 0.0, 60.0, 12.0, 1.0, "\u00b0"), SkyModule.slider("fracture.bandBright", "Band Brightness", "How bright that band is.", 0.0, 2.0, 1.0, 0.05, "x"));
        this.options(SkyStyle.VIOLET_STORM, SkyModule.slider("storm.turbulence", "Turbulence", "How wildly the clouds churn.", 0.0, 2.0, 1.0, 0.05, "x"), SkyModule.slider("storm.flow", "Flow Speed", "How fast they move.", 0.0, 2.0, 1.0, 0.05, "x"), SkyModule.slider("storm.direction", "Flow Direction", "Which way they flow (0 north, 90 east).", 0.0, 359.0, 90.0, 1.0, "\u00b0"), SkyModule.slider("storm.contrast", "Cloud Contrast", "Darker streaks and brighter hearts.", 0.0, 2.0, 1.0, 0.05, "x"));
        this.options(SkyStyle.SKY_BEAMS, SkyModule.slider("beams.count", "Beams", "How many searchlights.", 2.0, 12.0, 8.0, 1.0, null), SkyModule.slider("beams.sway", "Sway Speed", "How fast they sweep.", 0.0, 2.0, 1.0, 0.05, "x"), SkyModule.slider("beams.width", "Width", "How wide each beam is.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("beams.height", "Height", "How high they reach.", 0.2, 1.0, 0.7, 0.05, null), SkyModule.slider("beams.haze", "Haze", "The glow along the horizon.", 0.0, 1.0, 0.6, 0.05, null));
        this.options(SkyStyle.AMETHYST_CELLS, SkyModule.slider("cells.size", "Cell Size", "How big the cells are.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("cells.border", "Border Width", "How thick the walls are.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("cells.glow", "Border Glow", "How brightly the walls glow.", 0.0, 2.0, 1.0, 0.05, "x"), SkyModule.slider("cells.drift", "Drift Speed", "How fast the cells shift.", 0.0, 2.0, 1.0, 0.05, "x"), SkyModule.slider("cells.ripple", "Ripple", "Light rippling across the walls.", 0.0, 1.0, 0.5, 0.05, null));
        final ModeSetting<RiftPlacement> placement = new ModeSetting<RiftPlacement>("rift.placement", "Placement", "Where the rift hangs.", RiftPlacement.class, RiftPlacement.NORTH);
        this.options(SkyStyle.VOID_RIFT, new Setting[]{SkyModule.slider("rift.size", "Rift Size", "How big the rift is.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("rift.energy", "Energy", "The violet energy boiling round it.", 0.0, 1.0, 0.7, 0.05, null), SkyModule.slider("rift.streaks", "Streaks", "Arcs of light curving round it and drifting outward.", 0.0, 1.0, 0.6, 0.05, null), SkyModule.slider("rift.sparks", "Sparks", "Sparks flying off its edge.", 0.0, 1.0, 0.5, 0.05, null), SkyModule.slider("rift.breathing", "Breathing", "How much it slowly swells and shrinks.", 0.0, 1.0, 0.5, 0.05, null), placement, SkyModule.slider("rift.direction", "Direction", "Which way it hangs (0 north, 90 east).", 0.0, 359.0, 0.0, 1.0, "\u00b0").visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return placement.get() == RiftPlacement.DIRECTION;
            }
        })});
        this.options(SkyStyle.FROZEN_TIDE, SkyModule.slider("tide.size", "Wave Size", "How broad the wave is.", 0.5, 2.0, 1.0, 0.05, "x"), SkyModule.slider("tide.speed", "Wave Speed", "How fast it rolls along its length.", 0.0, 2.0, 1.0, 0.05, "x"), SkyModule.slider("tide.spires", "Spires", "Needles of ice round the horizon.", 0.0, 24.0, 12.0, 1.0, null), SkyModule.slider("tide.height", "Spire Height", "How tall the needles are.", 0.5, 1.5, 1.0, 0.05, "x"), SkyModule.slider("tide.sparkles", "Sparkles", "Sparkles drifting off the needles' tips.", 0.0, 1.0, 0.6, 0.05, null), new BooleanSetting("tide.stars", "Starfield", "Faint stars above the wave.", true));
        final BooleanSetting greatBlade = new BooleanSetting("firefall.greatBlade", "Great Blade", "One colossal burning blade towering into the smoke.", true);
        this.options(SkyStyle.FIREFALL, new Setting[]{SkyModule.slider("firefall.rate", "Streak Rate", "How often streaks of fire fall.", 0.0, 1.0, 0.5, 0.05, null), SkyModule.slider("firefall.angle", "Fall Angle", "How slanted they fall (0: straight down).", 0.0, 60.0, 25.0, 1.0, "\u00b0"), SkyModule.slider("firefall.blades", "Horizon Blades", "Blades of fire standing along the horizon.", 0.0, 16.0, 8.0, 1.0, null), greatBlade, SkyModule.slider("firefall.direction", "Great Blade Direction", "Where it stands (0 north, 90 east).", 0.0, 359.0, 20.0, 1.0, "\u00b0").visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return greatBlade.get();
            }
        }), SkyModule.slider("firefall.embers", "Embers", "Embers drifting upward.", 0.0, 1.0, 0.6, 0.05, null), SkyModule.slider("firefall.smoke", "Smoke", "How thick the smoke is.", 0.0, 1.0, 0.8, 0.05, null)});
        this.options(SkyStyle.GILDED_STORM, SkyModule.slider("gilded.cover", "Cloud Cover", "How much of the sky the storm clouds cover.", 0.0, 1.0, 0.6, 0.05, null), SkyModule.slider("gilded.rays", "Ray Strength", "How bright the rays of light through the gaps are.", 0.0, 1.0, 0.7, 0.05, null), new BooleanSetting("gilded.sigil", "Sigil", "A radiant golden star in a ring of light, standing on the horizon.", true), SkyModule.slider("gilded.direction", "Direction", "Where the sigil stands and the light comes from (0 north, 90 east).", 0.0, 359.0, 60.0, 1.0, "\u00b0"), SkyModule.slider("gilded.motes", "Motes", "Golden motes drifting in the light.", 0.0, 1.0, 0.5, 0.05, null), SkyModule.slider("gilded.haze", "Haze", "The warm golden haze along the horizon.", 0.0, 1.0, 0.6, 0.05, null));
    }

    private ModeSetting<Center> mode(SkyStyle s, int slot) {
        return (ModeSetting)this.options.get(s)[slot];
    }

    private BooleanSetting bool(SkyStyle s, int slot) {
        return (BooleanSetting)this.options.get(s)[slot];
    }

    float[] optionsOf(SkyStyle s) {
        float[] out = this.optionValues.get(s);
        Setting[] settings = this.options.get(s);
        if (out == null) {
            return NO_OPTIONS;
        }
        for (int i = 0; i < settings.length && i < 8; ++i) {
            Setting x = settings[i];
            if (x instanceof SliderSetting) {
                out[i] = ((SliderSetting)x).getFloat();
                continue;
            }
            if (x instanceof BooleanSetting) {
                out[i] = ((BooleanSetting)x).get() ? 1.0f : 0.0f;
                continue;
            }
            if (!(x instanceof ModeSetting)) continue;
            out[i] = ((ModeSetting)x).getIndex();
        }
        return out;
    }

    private static float night(WorldClient world, float partialTicks) {
        if (world == null || !world.field_73011_w.func_76569_d()) {
            return 1.0f;
        }
        double sun = Math.cos((double)world.func_72826_c(partialTicks) * Math.PI * 2.0);
        double k = (sun - -0.06) / 0.28;
        k = Math.max(0.0, Math.min(1.0, k));
        return (float)(1.0 - k * k * (3.0 - 2.0 * k));
    }

    private float visibilityOf(SkyStyle s) {
        return this.inWorld && this.skies.get((Object)s).show.get() == Show.NIGHT ? this.night : 1.0f;
    }

    private float alphaOf(SkyStyle s) {
        SkySettings k = this.skies.get(s);
        return (k.blend.get() == Blend.OVERLAY ? k.opacity.getFloat() : 1.0f) * this.visibilityOf(s);
    }

    private float brightnessOf(SkyStyle s) {
        SkySettings k = this.skies.get(s);
        if (this.forCards || k.show.get() != Show.ALWAYS) {
            return k.brightness.getFloat();
        }
        float day = k.dayBrightness.getFloat();
        return k.brightness.getFloat() * (day + (1.0f - day) * this.night);
    }

    @Override
    public void onTick() {
        boolean hide;
        Minecraft mc = Minecraft.func_71410_x();
        WorldClient world = mc.field_71441_e;
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        if (wm != null) {
            wm.wantLevelsForSky(this.skies.get((Object)this.activeStyle()).reactMusic.get());
        }
        if (world == null) {
            return;
        }
        this.applyServerStyle();
        WorldProvider provider = world.field_73011_w;
        boolean draw = this.shouldDraw(world);
        if (draw) {
            if (provider.getSkyRenderer() != this.skyHandler) {
                this.previousSky = provider.getSkyRenderer();
                provider.setSkyRenderer(this.skyHandler);
                this.skyProvider = provider;
            }
        } else {
            this.uninstallSky();
        }
        Clouds c = this.skies.get((Object)this.activeStyle()).clouds.get();
        boolean bl = hide = draw && (c == Clouds.HIDDEN || c == Clouds.STYLE) && this.visibility > 0.5f;
        if (hide) {
            if (provider.getCloudRenderer() != this.noClouds) {
                this.previousClouds = provider.getCloudRenderer();
                provider.setCloudRenderer(this.noClouds);
                this.cloudProvider = provider;
            }
        } else {
            this.uninstallClouds();
        }
    }

    private boolean shouldDraw(WorldClient world) {
        boolean here;
        if (this.broken) {
            this.status = "Switched off after a graphics error";
            return false;
        }
        SkyStyle s = this.activeStyle();
        SkySettings k = this.skies.get(s);
        int dim = world.field_73011_w.func_177502_q();
        boolean bl = dim == -1 ? k.nether.get() : (here = dim == 1 ? k.end.get() : k.overworld.get());
        if (!here) {
            this.status = "Off in this dimension";
            return false;
        }
        if (!this.renderer.shaders().supported()) {
            this.status = "No OpenGL 2.0 shaders here";
            return false;
        }
        if (s.isDynamic() && OptiFineCompat.shadersActive()) {
            this.status = "Skies with their own options need the shader pack off";
            return false;
        }
        if (k.offWithShaders.get() && OptiFineCompat.shadersActive()) {
            this.status = "Off while a shader pack is on";
            return false;
        }
        if (k.optifineSkies.get() == OptiFineSkies.STEP_ASIDE && OptiFineCompat.customSkyActive((World)world)) {
            this.status = "Showing the resource pack's sky";
            return false;
        }
        if (!this.renderer.shaders().isAvailable(s)) {
            this.status = "This sky could not load";
            return false;
        }
        this.status = null;
        return true;
    }

    private void uninstallSky() {
        if (this.skyProvider != null && this.skyProvider.getSkyRenderer() == this.skyHandler) {
            this.skyProvider.setSkyRenderer(this.previousSky);
        }
        this.skyProvider = null;
        this.previousSky = null;
    }

    private void uninstallClouds() {
        if (this.cloudProvider != null && this.cloudProvider.getCloudRenderer() == this.noClouds) {
            this.cloudProvider.setCloudRenderer(this.previousClouds);
        }
        this.cloudProvider = null;
        this.previousClouds = null;
    }

    private boolean isDrawing() {
        Minecraft mc = Minecraft.func_71410_x();
        return mc.field_71441_e != null && mc.field_71441_e.field_73011_w.getSkyRenderer() == this.skyHandler;
    }

    @Override
    public void onWorldChange() {
        this.skyProvider = null;
        this.previousSky = null;
        this.cloudProvider = null;
        this.previousClouds = null;
        this.meteors.clear();
        this.flash = 0.0f;
    }

    @Override
    protected void onDisable() {
        this.uninstallSky();
        this.uninstallClouds();
        this.meteors.clear();
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        if (wm != null) {
            wm.wantLevelsForSky(false);
        }
    }

    private SkyStyle activeStyle() {
        long now = ClientClock.millis();
        if (this.hoverPreview.get() && this.hoverCandidate != null && now - this.hoverLastCall < 150L && now - this.hoverSince >= 300L && this.renderer.shaders().isAvailable(this.hoverCandidate) && (!this.hoverCandidate.isDynamic() || !OptiFineCompat.shadersActive())) {
            return this.hoverCandidate;
        }
        return (SkyStyle)this.style.get();
    }

    private void prepareFrame(float partialTicks, WorldClient world, boolean menu) {
        float bass;
        long gameNow = GameClock.nanos();
        long menuNow = ClientClock.nanos();
        float dt = 0.0f;
        long frameNumber = GameClock.frame();
        if (frameNumber != this.movedFrame) {
            this.movedFrame = frameNumber;
            long now = menu ? menuNow : gameNow;
            long last = menu ? this.lastMenuNanos : this.lastGameNanos;
            dt = last == 0L ? 0.0f : Math.min(0.1f, (float)(now - last) / 1.0E9f);
        }
        this.lastGameNanos = gameNow;
        this.lastMenuNanos = menuNow;
        SkyStyle target = this.activeStyle();
        if (this.shown != target) {
            boolean hovering = target != this.style.get() || this.shownByHover;
            this.fadingFrom = this.shown;
            this.shown = target;
            this.shownByHover = target != this.style.get();
            this.fadeSeconds = hovering ? 0.6f : this.skies.get((Object)target).fadeIn.getFloat();
            float f = this.fade = this.fadingFrom == null || this.fadeSeconds <= 0.0f ? 1.0f : 0.0f;
            if (this.fade >= 1.0f) {
                this.fadingFrom = null;
            }
        }
        if (this.fade < 1.0f) {
            this.fade = Math.min(1.0f, this.fade + dt / this.fadeSeconds);
            if (this.fade >= 1.0f) {
                this.fadingFrom = null;
            }
        }
        SkySettings on = this.skies.get(this.shown);
        boolean react = on.reactMusic.get() || this.fadingFrom != null && this.skies.get((Object)this.fadingFrom).reactMusic.get();
        float f = bass = this.musicForTest >= 0.0f ? this.musicForTest : -1.0f;
        if (bass < 0.0f && react) {
            WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
            float f2 = bass = wm == null ? -1.0f : wm.musicBass();
        }
        if (dt > 0.0f) {
            if (react && bass >= 0.0f) {
                this.bassAverage += (bass - this.bassAverage) * (1.0f - (float)Math.exp(-dt / 0.6f));
                float hit = Math.max(0.0f, Math.min(1.0f, (bass - this.bassAverage * 1.08f) * 3.5f + bass * 0.25f));
                this.beat = Math.max(this.beat * (float)Math.exp(-dt / 0.18f), hit);
            } else {
                this.beat *= (float)Math.exp(-dt / 0.18f);
            }
        }
        SkyStyle[] all = SkyStyle.values();
        for (int i = 0; i < all.length; ++i) {
            SkySettings k = this.skies.get(all[i]);
            float pulse = this.pulseOf(k);
            int n = i;
            this.skyTimes[n] = this.skyTimes[n] + (double)dt * k.speed.get() * (1.0 + (double)pulse * 1.5);
            this.spinAngles[i] = (this.spinAngles[i] + (double)dt * Math.toRadians(k.rotation.get())) % (Math.PI * 2);
        }
        this.inWorld = world != null;
        this.night = SkyModule.night(world, partialTicks);
        this.visibility = this.visibilityOf(this.shown);
        this.meteors.update(dt, on.shootingStars.getFloat());
        this.frame.meteorHeads = this.meteors.heads();
        this.frame.meteorTails = this.meteors.tails();
        boolean imageShown = this.shown == SkyStyle.CUSTOM_IMAGE || this.fadingFrom == SkyStyle.CUSTOM_IMAGE;
        this.frame.image = imageShown ? this.image.texture() : -1;
        Minecraft mc = Minecraft.func_71410_x();
        Entity viewer = mc.func_175606_aa();
        if (viewer != null) {
            this.viewX = viewer.field_70142_S + (viewer.field_70165_t - viewer.field_70142_S) * (double)partialTicks;
            this.viewY = viewer.field_70137_T + (viewer.field_70163_u - viewer.field_70137_T) * (double)partialTicks;
            this.viewZ = viewer.field_70136_U + (viewer.field_70161_v - viewer.field_70136_U) * (double)partialTicks;
            Vec3 look = viewer.func_70676_i(partialTicks);
            this.frame.lookX = (float)look.field_72450_a;
            this.frame.lookY = (float)look.field_72448_b;
            this.frame.lookZ = (float)look.field_72449_c;
        }
        if (world != null) {
            this.worldRain = world.func_72867_j(partialTicks);
            int bolt = world.func_175658_ac();
            if (bolt > 0) {
                this.flash = Math.max(this.flash, Math.min(1.0f, (float)bolt - partialTicks) * 0.55f);
                this.aimFlash(world, viewer);
            }
        } else {
            this.worldRain = 0.0f;
        }
        this.flash = Math.max(0.0f, this.flash - dt * 3.0f);
    }

    private float pulseOf(SkySettings k) {
        return k.reactMusic.get() ? this.beat * k.musicAmount.getFloat() : 0.0f;
    }

    private void applySky(SkyStyle s, SkyRenderer.Frame f) {
        SkySettings k = this.skies.get(s);
        int i = s.ordinal();
        f.time = (float)(this.skyTimes[i] % 100000.0);
        f.detail = k.quality.get().detail;
        f.scale = k.scale.getFloat();
        this.pickColors(k, s);
        f.useStyleColors = this.pickStyle;
        f.custom = this.pickCustom;
        f.colA = this.pickA;
        f.colB = this.pickB;
        f.brightness = this.brightnessOf(s);
        f.saturation = k.saturation.getFloat();
        f.contrast = k.contrast.getFloat();
        f.beat = this.pulseOf(k);
        f.spin = (float)this.spinAngles[i];
        f.clouds = k.clouds.get() == Clouds.STYLE ? 1.0f : 0.0f;
        f.sunOwn = k.sunMoon.get() == Element.STYLE ? 1.0f : 0.0f;
        f.stars = k.stars.get() ? k.starDensity.getFloat() : 0.0f;
        f.twinkle = k.twinkle.getFloat();
        f.starColor = k.starColor.getColor(0.0f);
        double p = 0.01 * k.parallax.get();
        f.parallaxX = (float)(this.viewX * p);
        f.parallaxY = (float)(this.viewY * p);
        f.parallaxZ = (float)(this.viewZ * p);
        boolean weather = k.weather.get() && !this.forCards;
        f.rain = weather ? this.worldRain : 0.0f;
        f.flash = weather ? this.flash : 0.0f;
    }

    private void aimFlash(WorldClient world, Entity viewer) {
        if (viewer == null) {
            return;
        }
        for (int i = world.field_73007_j.size() - 1; i >= 0; --i) {
            Entity e = (Entity)world.field_73007_j.get(i);
            if (!(e instanceof EntityLightningBolt)) continue;
            double dx = e.field_70165_t - viewer.field_70165_t;
            double dy = e.field_70163_u + 60.0 - viewer.field_70163_u;
            double dz = e.field_70161_v - viewer.field_70161_v;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len > 0.001) {
                this.frame.flashX = (float)(dx / len);
                this.frame.flashY = (float)(dy / len);
                this.frame.flashZ = (float)(dz / len);
            }
            return;
        }
    }

    private void pickColors(SkySettings k, SkyStyle s) {
        Module m;
        this.pickStyle = false;
        if (k.colorSource.get() == ColorSource.CUSTOM) {
            this.fromSetting(k.color);
            return;
        }
        if (k.colorSource.get() == ColorSource.GLOBAL && ColorSetting.getGlobal() != null) {
            this.fromSetting(ColorSetting.getGlobal());
            return;
        }
        if (k.colorSource.get() == ColorSource.AURA && (m = FuriahsVisuals.instance.getModules().get("target_aura")) instanceof TargetAuraModule) {
            this.fromSetting(((TargetAuraModule)m).getSelectedEffect().color);
            return;
        }
        this.pickStyle = true;
        this.pickCustom = 0.0f;
        this.pickA = s.colorA;
        this.pickB = s.colorB;
    }

    private void fromSetting(ColorSetting c) {
        this.pickCustom = 1.0f;
        this.pickA = c.getColor(0.0f) | 0xFF000000;
        this.pickB = c.getEffectiveMode() == ColorSetting.Mode.STATIC ? ColorUtil.shade(this.pickA, 0.5f) : c.getColor(1.0f) | 0xFF000000;
    }

    private void renderSky(float partialTicks, WorldClient world, Minecraft mc) {
        boolean overlay;
        float total;
        if (this.broken) {
            this.drawOriginalSky(partialTicks, world, mc);
            return;
        }
        this.prepareFrame(partialTicks, world, false);
        float alphaTo = this.alphaOf(this.shown);
        float a2 = 0.0f;
        float a3 = alphaTo;
        if (this.fadingFrom != null) {
            float alphaFrom = this.alphaOf(this.fadingFrom);
            a3 = this.fade * alphaTo;
            float f = a2 = a3 >= 0.9999f ? 0.0f : Math.min(1.0f, (1.0f - this.fade) * alphaFrom / (1.0f - a3));
        }
        if ((total = a2 * (1.0f - a3) + a3) <= 0.002f) {
            this.drawOriginalSky(partialTicks, world, mc);
            return;
        }
        boolean bl = overlay = total < 0.998f;
        if (overlay) {
            this.drawOriginalSky(partialTicks, world, mc);
        }
        boolean drawn = false;
        try {
            drawn = this.drawSky(mc, world, partialTicks, a2, a3, total);
        }
        catch (LinkageError | RuntimeException e) {
            this.fail(e);
        }
        if (!drawn && !overlay) {
            this.drawOriginalSky(partialTicks, world, mc);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean drawSky(Minecraft mc, WorldClient world, float partialTicks, float alphaFrom, float alphaTo, float total) {
        boolean measure;
        boolean fading = this.fadingFrom != null && alphaFrom > 0.001f;
        boolean bl = measure = this.measuring || System.currentTimeMillis() - this.lastMenuFrame < 500L;
        if (measure) {
            this.gpuTimer.begin();
        }
        boolean drawn = false;
        this.renderer.begin(total < 1.0f || fading);
        try {
            int i;
            float res = this.resolution(this.shown, fading ? this.fadingFrom : null);
            if (res < 1.0f) {
                drawn = this.renderer.drawLowRes(fading ? this.fadingFrom : null, this.shown, fading ? alphaTo / total : 1.0f, this.frame, total, res);
                for (i = 1; i < this.measureRepeat && this.measuring && drawn && !fading && total >= 1.0f; ++i) {
                    this.renderer.drawLowRes(null, this.shown, 1.0f, this.frame, total, res);
                }
            }
            if (!drawn) {
                if (fading) {
                    SkyRenderer.blend(alphaFrom < 1.0f);
                    drawn = this.renderer.draw(this.fadingFrom, this.frame, alphaFrom);
                    SkyRenderer.blend(true);
                    drawn |= this.renderer.draw(this.shown, this.frame, alphaTo);
                } else {
                    SkyRenderer.blend(alphaTo < 1.0f);
                    drawn = this.renderer.draw(this.shown, this.frame, alphaTo);
                    for (i = 1; i < this.measureRepeat && this.measuring && drawn && alphaTo >= 1.0f; ++i) {
                        this.renderer.draw(this.shown, this.frame, alphaTo);
                    }
                }
            }
            if (drawn && this.skies.get((Object)this.shown).sunMoon.get() == Element.VANILLA) {
                this.renderer.restoreProgram();
                this.renderer.drawVanillaSunMoon(mc, world, partialTicks);
            }
        }
        finally {
            this.renderer.end();
            if (measure) {
                this.gpuTimer.end();
            }
        }
        return drawn;
    }

    private float resolution(SkyStyle a, SkyStyle b) {
        return Math.max(this.resolutionOf(a), b == null ? 0.0f : this.resolutionOf(b));
    }

    private float resolutionOf(SkyStyle s) {
        Quality q = this.skies.get((Object)s).quality.get();
        if (s.kind == SkyStyle.Kind.SOFT && q != Quality.ULTRA) {
            return Math.min(q.resolution, 0.5f);
        }
        return q.resolution;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawOriginalSky(float partialTicks, WorldClient world, Minecraft mc) {
        WorldProvider provider = world.field_73011_w;
        IRenderHandler ours = provider.getSkyRenderer();
        provider.setSkyRenderer(this.previousSky);
        try {
            mc.field_71438_f.func_174976_a(partialTicks, 2);
        }
        finally {
            provider.setSkyRenderer(ours);
        }
    }

    private void fail(Throwable e) {
        if (!this.broken) {
            this.broken = true;
            FuriahsVisuals.LOG.error("Dynamic Skies failed while drawing and is switched off for this session", e);
        }
    }

    private int horizonNow() {
        int b;
        this.pickColors(this.skies.get(this.shown), this.shown);
        int a = this.pickStyle ? this.shown.colorA : this.pickA;
        int n = b = this.pickStyle ? this.shown.colorB : this.pickB;
        if (this.shown == SkyStyle.THE_WATCHER && this.watcherInvert.get()) {
            int t = a;
            a = b;
            b = t;
        }
        return this.shown == SkyStyle.CUSTOM_IMAGE ? this.image.horizonColor() : this.shown.horizonColor(a, b, this.pickCustom > 0.5f);
    }

    @Override
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        this.fogIn[0] = event.red;
        this.fogIn[1] = event.green;
        this.fogIn[2] = event.blue;
        this.matchFog(event);
        this.fogOut[0] = event.red;
        this.fogOut[1] = event.green;
        this.fogOut[2] = event.blue;
    }

    private void matchFog(EntityViewRenderEvent.FogColors event) {
        Material m;
        if (!this.isDrawing() || this.shown == null) {
            return;
        }
        SkySettings k = this.skies.get(this.shown);
        if (!k.matchFog.get() || k.fogBlend.get() <= 0.0) {
            return;
        }
        AmbienceModule ambience = FuriahsVisuals.instance.getAmbience();
        if (ambience != null && ambience.tintsFog()) {
            return;
        }
        if (event.block != null && ((m = event.block.func_149688_o()) == Material.field_151586_h || m == Material.field_151587_i)) {
            return;
        }
        int horizon = this.horizonNow();
        float kf = k.fogBlend.getFloat() * (k.blend.get() == Blend.OVERLAY ? k.opacity.getFloat() : 1.0f) * this.visibility;
        float bright = this.brightnessOf(this.shown);
        event.red += ((float)ColorUtil.red(horizon) / 255.0f * bright - event.red) * kf;
        event.green += ((float)ColorUtil.green(horizon) / 255.0f * bright - event.green) * kf;
        event.blue += ((float)ColorUtil.blue(horizon) / 255.0f * bright - event.blue) * kf;
    }

    public float reflectionColors(float[] out) {
        if (!this.isEnabled() || this.shown == null || !this.isDrawing()) {
            return 0.0f;
        }
        this.pickColors(this.skies.get(this.shown), this.shown);
        int a = this.pickStyle ? this.shown.colorA : this.pickA;
        int horizon = this.horizonNow();
        float bright = this.brightnessOf(this.shown);
        out[0] = (float)ColorUtil.red(a) / 255.0f * bright;
        out[1] = (float)ColorUtil.green(a) / 255.0f * bright;
        out[2] = (float)ColorUtil.blue(a) / 255.0f * bright;
        out[3] = (float)ColorUtil.red(horizon) / 255.0f * bright;
        out[4] = (float)ColorUtil.green(horizon) / 255.0f * bright;
        out[5] = (float)ColorUtil.blue(horizon) / 255.0f * bright;
        SkySettings k = this.skies.get(this.shown);
        return this.visibility * (k.blend.get() == Blend.OVERLAY ? k.opacity.getFloat() : 1.0f);
    }

    public Vec3 tintClouds(Vec3 c) {
        if (!this.isEnabled() || this.shown == null || this.skies.get((Object)this.shown).clouds.get() != Clouds.TINTED || !this.isDrawing()) {
            return c;
        }
        int horizon = this.horizonNow();
        float bright = Math.max(0.35f, this.brightnessOf(this.shown));
        float k = 0.65f * this.visibility;
        double r = (double)ColorUtil.red(horizon) / 255.0 * (double)bright;
        double g = (double)ColorUtil.green(horizon) / 255.0 * (double)bright;
        double b = (double)ColorUtil.blue(horizon) / 255.0 * (double)bright;
        r = r * 0.6 + 0.4 * Math.max(r, 0.5);
        g = g * 0.6 + 0.4 * Math.max(g, 0.5);
        b = b * 0.6 + 0.4 * Math.max(b, 0.5);
        return new Vec3(c.field_72450_a + (r - c.field_72450_a) * (double)k, c.field_72448_b + (g - c.field_72448_b) * (double)k, c.field_72449_c + (b - c.field_72449_c) * (double)k);
    }

    private static String serverKey() {
        Minecraft mc = Minecraft.func_71410_x();
        ServerData data = mc.func_147104_D();
        if (data != null && data.field_78845_b != null && !data.field_78845_b.isEmpty()) {
            return data.field_78845_b.toLowerCase(Locale.ROOT);
        }
        return mc.func_71356_B() ? "singleplayer" : null;
    }

    private void rememberForServer() {
        if (!this.perServer.get() || this.applyingServerStyle) {
            return;
        }
        String key = SkyModule.serverKey();
        if (key != null && Minecraft.func_71410_x().field_71441_e != null) {
            this.serverStyles.put(key, ((SkyStyle)this.style.get()).name());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void applyServerStyle() {
        String key = SkyModule.serverKey();
        if (key == null || key.equals(this.lastServer)) {
            return;
        }
        this.lastServer = key;
        if (!this.perServer.get()) {
            return;
        }
        String saved = this.serverStyles.get(key);
        if (saved == null) {
            this.rememberForServer();
            return;
        }
        for (SkyStyle s : SkyStyle.values()) {
            if (!s.name().equals(saved)) continue;
            this.applyingServerStyle = true;
            try {
                this.style.set(s);
            }
            finally {
                this.applyingServerStyle = false;
            }
            return;
        }
    }

    @Override
    public Module.Notice getNotice() {
        if (!this.renderer.shaders().supported()) {
            return new Module.Notice("This graphics driver has no OpenGL 2.0 shaders, which the skies are drawn with, so Minecraft's own sky stays.", true);
        }
        if (OptiFineCompat.shadersActive()) {
            if (((SkyStyle)this.style.get()).isDynamic()) {
                return new Module.Notice("The skies with their own options need OptiFine's shader pack off (it draws its own sky); the classic skies still work. Turn the pack off, or pick a classic sky.", false);
            }
            return new Module.Notice("An OptiFine shader pack is on: the skies with their own options are unavailable until it is off" + (this.current().offWithShaders.get() ? ", and this sky steps aside for the pack's own (Off With Shader Packs)." : "."), false);
        }
        return null;
    }

    boolean isUsable(SkyStyle s) {
        return this.unusableReason(s) == null;
    }

    String unusableReason(SkyStyle s) {
        if (this.broken) {
            return "Dynamic Skies was switched off after a graphics error";
        }
        if (!this.renderer.shaders().supported()) {
            return "Needs OpenGL 2.0 shaders";
        }
        if (s.isDynamic() && OptiFineCompat.shadersActive()) {
            return "Needs OptiFine's shader pack off";
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int drawCardViews(int w, int h) {
        this.lastMenuFrame = System.currentTimeMillis();
        if (this.broken) {
            return -1;
        }
        long now = ClientClock.nanos();
        int tex = this.renderer.thumbTexture();
        if (tex >= 0 && now - this.thumbsDrawnNanos < 33000000L) {
            return tex;
        }
        this.thumbsDrawnNanos = now;
        try {
            this.prepareFrame(1.0f, Minecraft.func_71410_x().field_71441_e, true);
            SkyStyle[] all = SkyStyle.values();
            for (int i = 0; i < all.length; ++i) {
                this.cardViews[i * 2] = all[i].previewYaw;
                this.cardViews[i * 2 + 1] = all[i].previewPitch;
            }
            if (this.kaleidoCenter.get() == Center.HORIZON) {
                this.cardViews[SkyStyle.KALEIDOSCOPE.ordinal() * 2] = this.optionsOf(SkyStyle.KALEIDOSCOPE)[6];
                this.cardViews[SkyStyle.KALEIDOSCOPE.ordinal() * 2 + 1] = 12.0f;
            }
            float[] wt = this.optionsOf(SkyStyle.THE_WATCHER);
            this.cardViews[SkyStyle.THE_WATCHER.ordinal() * 2] = wt[0];
            this.cardViews[SkyStyle.THE_WATCHER.ordinal() * 2 + 1] = Math.max(8.0f, wt[1] - 2.0f);
            float[] vr = this.optionsOf(SkyStyle.VOID_RIFT);
            int rift = SkyStyle.VOID_RIFT.ordinal() * 2;
            this.cardViews[rift] = vr[5] > 1.5f ? vr[6] : 0.0f;
            this.cardViews[rift + 1] = vr[5] > 0.5f && vr[5] < 1.5f ? 75.0f : 40.0f;
            float[] ff = this.optionsOf(SkyStyle.FIREFALL);
            if (ff[3] > 0.5f) {
                this.cardViews[SkyStyle.FIREFALL.ordinal() * 2] = ff[4];
            }
            this.cardViews[SkyStyle.GILDED_STORM.ordinal() * 2] = this.optionsOf(SkyStyle.GILDED_STORM)[3];
            this.forCards = true;
            if (!this.renderer.drawThumbnails(all, this.cardViews, w, h, this.frame)) {
                int n = -1;
                return n;
            }
        }
        catch (LinkageError | RuntimeException e) {
            this.fail(e);
            int n = -1;
            return n;
        }
        finally {
            this.forCards = false;
        }
        return this.renderer.thumbTexture();
    }

    float[] cardViewUv(SkyStyle s) {
        return this.renderer.thumbUv(s.ordinal());
    }

    @Override
    public int getAccentColor(double time) {
        SkySettings k = this.skies.get(this.activeStyle());
        switch (k.colorSource.get()) {
            case CUSTOM: {
                return k.color.getDisplayColor();
            }
            case GLOBAL: {
                return ColorSetting.getGlobal() != null ? ColorSetting.getGlobal().getDisplayColor() : this.activeStyle().colorA;
            }
            case AURA: {
                Module m = FuriahsVisuals.instance.getModules().get("target_aura");
                return m != null ? m.getAccentColor(time) : this.activeStyle().colorA;
            }
        }
        SkyStyle s = this.activeStyle();
        float lum = ColorUtil.luminance(s.colorA);
        return lum > 0.85f || lum < 0.08f ? s.colorB : s.colorA;
    }

    @Override
    public int getOptionColor(Setting setting, Enum<?> option, double time) {
        if (setting == this.style && option instanceof SkyStyle) {
            return ((SkyStyle)option).colorA;
        }
        return 0;
    }

    @Override
    public void onOptionHover(Setting setting, Enum<?> option) {
        SkyStyle s;
        if (setting != this.style) {
            return;
        }
        this.lastMenuFrame = System.currentTimeMillis();
        long now = ClientClock.millis();
        SkyStyle skyStyle = s = option instanceof SkyStyle ? (SkyStyle)option : null;
        if (s != this.hoverCandidate) {
            this.hoverCandidate = s;
            this.hoverSince = now;
        }
        if (s != null) {
            this.hoverLastCall = now;
        }
    }

    @Override
    public boolean hasPreview() {
        return true;
    }

    @Override
    public String getPreviewLabel() {
        return this.activeStyle().displayName();
    }

    @Override
    public String getPreviewInfo() {
        if (!this.isEnabled()) {
            return "Off";
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e != null && this.status != null) {
            return this.status;
        }
        Quality q = this.skies.get((Object)this.activeStyle()).quality.get();
        float ms = this.gpuTimer.millis();
        if (ms > 0.0f && mc.field_71441_e != null) {
            return String.format(Locale.ROOT, "%.2f ms GPU  \u00b7  %s", Float.valueOf(ms), q.displayName());
        }
        return q.displayName() + " quality";
    }

    @Override
    public void renderPreviewBackdrop(float dt, float yaw, float pitch) {
        this.lastMenuFrame = System.currentTimeMillis();
        if (this.broken) {
            return;
        }
        try {
            this.prepareFrame(1.0f, Minecraft.func_71410_x().field_71441_e, true);
            float y = (float)Math.toRadians(yaw);
            float p = (float)Math.toRadians(22.0f - pitch);
            this.frame.lookX = (float)(Math.sin(y) * Math.cos(p));
            this.frame.lookY = (float)Math.sin(p);
            this.frame.lookZ = (float)(-Math.cos(y) * Math.cos(p));
            this.renderer.drawPreview(this.shown, this.frame, yaw, pitch);
        }
        catch (LinkageError | RuntimeException e) {
            this.fail(e);
        }
    }

    public void setMeasuring(boolean on) {
        this.measuring = on;
        if (on) {
            this.gpuTimer.reset();
        }
    }

    public float getGpuMillis() {
        return this.gpuTimer.millis() / (float)(this.measuring ? this.measureRepeat : 1);
    }

    public float getGpuLeastMillis() {
        return this.gpuTimer.least() / (float)(this.measuring ? this.measureRepeat : 1);
    }

    public void setMeasureRepeatForTest(int n) {
        this.measureRepeat = Math.max(1, n);
    }

    public void setSkyTimeForTest(double seconds) {
        if (this.shown != null) {
            this.skyTimes[this.shown.ordinal()] = seconds;
        }
    }

    public void musicForTest(float bass) {
        this.musicForTest = bass;
    }

    public float[] stateForTest() {
        SkyStyle s = this.shown != null ? this.shown : (SkyStyle)this.style.get();
        SkySettings k = this.skies.get(s);
        return new float[]{this.visibility, this.beat, this.fade, this.fadingFrom != null ? 1.0f : 0.0f, this.brightnessOf(s), k.weather.get() ? this.worldRain : 0.0f, (float)this.skyTimes[s.ordinal()]};
    }

    public float[] fogForTest() {
        return new float[]{this.fogIn[0], this.fogIn[1], this.fogIn[2], this.fogOut[0], this.fogOut[1], this.fogOut[2]};
    }

    public SkyStyle shownForTest() {
        return this.shown;
    }

    public SkyStyle fadingFromForTest() {
        return this.fadingFrom;
    }

    public boolean cardViewsForTest() {
        return this.renderer.thumbTexture() >= 0;
    }

    public int horizonForTest() {
        return this.shown == null ? 0 : this.horizonNow();
    }

    public String statusForTest() {
        return this.status;
    }

    public boolean modifiedForTest(SkyStyle s) {
        return this.isModified(s);
    }

    public void toolsForTest(boolean copyList, boolean armApply) {
        if (this.tools != null) {
            this.tools.showForTest(copyList, armApply);
        }
    }

    public void copyForTest(SkyStyle from, SkyStyle to) {
        this.copyInto(from, to);
    }

    public void applyToAllForTest(SkyStyle from) {
        this.applyToAll(from);
    }

    public void resetSkyForTest(SkyStyle s) {
        this.resetSky(s);
    }

    public static enum RiftPlacement implements Displayable
    {
        NORTH("High in the North", "High in the northern sky"),
        ZENITH("Zenith", "Straight overhead"),
        DIRECTION("Direction", "As high, in a compass direction");

        private final String displayName;
        private final String description;

        private RiftPlacement(String displayName, String description) {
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

    public static enum Center implements Displayable
    {
        ZENITH("Overhead", "Straight up"),
        HORIZON("Horizon", "On the horizon, in a compass direction");

        private final String displayName;
        private final String description;

        private Center(String displayName, String description) {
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

    public static enum Show implements Displayable
    {
        ALWAYS("Always", "Day and night (Day Brightness sets how bright it is by day)"),
        NIGHT("Night Only", "Minecraft's sky by day; this one fades in at dusk and out at dawn");

        private final String displayName;
        private final String description;

        private Show(String displayName, String description) {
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

    public static enum OptiFineSkies implements Displayable
    {
        OVERRIDE("Override", "Draw this sky anyway"),
        STEP_ASIDE("Step Aside", "Show the resource pack's sky");

        private final String displayName;
        private final String description;

        private OptiFineSkies(String displayName, String description) {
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

    public static enum Quality implements Displayable
    {
        LOW("Low", "Half resolution, least detail", 3.0f, 0.5f),
        MEDIUM("Medium", "Three-quarter resolution", 4.0f, 0.75f),
        HIGH("High", "Full resolution (soft skies at half, smoothly scaled)", 5.0f, 1.0f),
        ULTRA("Ultra", "Full resolution for every sky, finest detail", 6.0f, 1.0f);

        private final String displayName;
        private final String description;
        final float detail;
        final float resolution;

        private Quality(String displayName, String description, float detail, float resolution) {
            this.displayName = displayName;
            this.description = description;
            this.detail = detail;
            this.resolution = resolution;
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

    public static enum Blend implements Displayable
    {
        REPLACE("Replace", "Only this sky"),
        OVERLAY("Overlay", "Over the normal sky, see-through");

        private final String displayName;
        private final String description;

        private Blend(String displayName, String description) {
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

    public static enum Clouds implements Displayable
    {
        VANILLA("Vanilla", "Minecraft's own clouds, as they are"),
        TINTED("Tinted", "Minecraft's clouds, tinted to the sky"),
        HIDDEN("Hidden", "No clouds at all"),
        STYLE("Sky's Own", "The sky's own clouds, if it has some");

        private final String displayName;
        private final String description;

        private Clouds(String displayName, String description) {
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

    public static enum Element implements Displayable
    {
        VANILLA("Vanilla", "Minecraft's own"),
        HIDDEN("Hidden", "None at all"),
        STYLE("Sky's Own", "The sky's own, if it has one");

        private final String displayName;
        private final String description;

        private Element(String displayName, String description) {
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

    public static enum ColorSource implements Displayable
    {
        STYLE("Sky", "The sky's own colors"),
        GLOBAL("Global", "The Global Color from Settings"),
        CUSTOM("Custom", "Your colors, below (one, a gradient of two, or chroma)"),
        AURA("Target Aura", "The color of your Target Aura effect");

        private final String displayName;
        private final String description;

        private ColorSource(String displayName, String description) {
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


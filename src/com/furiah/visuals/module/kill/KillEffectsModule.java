/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.kill;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.fx.EffectEngine;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.fx.look.WorldLight;
import com.furiah.visuals.fx.pass.FxPasses;
import com.furiah.visuals.fx.style.Signature;
import com.furiah.visuals.gui.widget.SignatureColorsWidget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.hit.HitContext;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.kill.KillContext;
import com.furiah.visuals.module.kill.KillDetector;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillPatternSetting;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.module.kill.StyleSetSetting;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.particles.LibraryImageSetting;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.SkinSampler;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public final class KillEffectsModule
extends Module {
    static final String[] DEFAULT_PATTERNS = new String[]{"{victim} was slain by {me}", "{victim} was shot by {me}", "{victim} was killed by {me}", "{victim} was knocked into the void by {me}", "{victim} was thrown into the void by {me}", "{victim} was blown up by {me}", "{victim} was doomed to fall by {me}", "{victim} * by {me}. FINAL KILL!", "{victim} has been killed by {me}", "{me} killed {victim}"};
    private static final double LOD_DISTANCE = 32.0;
    private static final long STREAK_NANOS = 10000000000L;
    private static final long REPLACE_HIT_NANOS = 150000000L;
    private static final double HIDE_RADIUS = 3.0;
    private static final float MARKER_SECONDS = 1.6f;
    private static final float PULSE_SECONDS = 0.38f;
    public final ModeSetting<KillStyle> style;
    public final BooleanSetting randomStyle;
    final StyleSetSetting randomSet;
    public final ModeSetting<ShowFor> showFor;
    public final SliderSetting credit;
    public final BooleanSetting detectDeath;
    public final BooleanSetting detectChat;
    final KillPatternSetting chatPatterns;
    public final BooleanSetting detectVanish;
    public final SliderSetting vanishHealth;
    public final SliderSetting size;
    public final SliderSetting speed;
    public final SliderSetting intensity;
    public final SliderSetting opacity;
    public final BooleanSetting glow;
    public final SliderSetting glowIntensity;
    public final BooleanSetting critBoost;
    public final ModeSetting<ParticleStyle> particleStyle;
    public final BooleanSetting showArmor;
    public final BooleanSetting showItem;
    public final BooleanSetting showCape;
    public final ModeSetting<BodyEnd> bodyEnd;
    public final SliderSetting linger;
    public final BooleanSetting replaceHit;
    public final BooleanSetting marker;
    public final ModeSetting<MarkerIcon> markerIcon;
    public final LibraryImageSetting markerImage;
    public final ColorSetting markerColor;
    public final BooleanSetting islandNotice;
    public final BooleanSetting slowmo;
    public final BooleanSetting pulse;
    public final SliderSetting maxEffects;
    public final BooleanSetting testCrit;
    public final WorldLight lighting;
    private final KillStyleBase[] styles;
    private final KillDetector detector;
    private final EffectEngine<KillFx> engine = new EffectEngine("Kill Effects");
    private final FxParticles particles = new FxParticles(6144);
    private final Camera camera = new Camera();
    private final Camera previewCamera = new Camera();
    private final FxFrame frame = new FxFrame();
    private final Rng rng = new Rng();
    private int seedCounter = 1;
    private long lastFrameNanos;
    private float renderMillis;
    private final List<Hide> hidden = new ArrayList<Hide>();
    private final List<Marker> markers = new ArrayList<Marker>();
    private float pulseAge = -1.0f;
    private int pulseColor;
    private int streak;
    private long lastKillNanos;
    private final List<ResourceLocation> skinQueue = new ArrayList<ResourceLocation>();
    private long testAt;
    private long dummyKillAt;
    private boolean dummyKillCrit;
    private int kills;
    private KillContext lastKill;
    private float lastSetupMillis;
    private int hiddenFrames;
    private final EffectEngine<KillFx> previewEngine = new EffectEngine("Kill Effects preview");
    private final FxParticles previewParticles = new FxParticles(2048, true);
    private final FxFrame previewFrame = new FxFrame();
    private final BodyProxy.Snapshot previewBody = new BodyProxy.Snapshot();
    private final BodyProxy.Part[] previewParts = BodyProxy.newParts();
    private final BodyProxy.Look previewLook = new BodyProxy.Look();
    private float previewClock;
    private float previewNext = 0.8f;
    private float previewStand;
    private int previewIndex;
    private final Module.StartingLooks looks = KillEffectsModule.styleLooks(new Supplier<List<SliderSetting>>(){

        @Override
        public List<SliderSetting> get() {
            return KillEffectsModule.this.getSelectedStyle().lookTargets();
        }
    });
    private static final List<KillListener> KILL_LISTENERS = new ArrayList<KillListener>();
    private float frameDt;
    private long frameNow;
    private final FxPasses.Clock passClock = new FxPasses.Clock();
    private double costSum;
    private int costFrames;
    private float costPeak;
    private long lastPulseNanos;
    private int warmFrames;
    private int warmIndex;
    private final FxParticles warmParticles = new FxParticles(512);
    private int pulseFrames;
    private static final double[][] PREVIEW_EYES = new double[][]{{0.0, 1.62, 3.0}, {-35.0, 1.6, 2.8}, {8.0, 3.4, 2.2}, {35.0, 1.6, 2.8}};
    private double previewFocusX;
    private double previewFocusZ;
    private final double[] focus = new double[2];

    public KillEffectsModule() {
        super("kill_effects", "Kill Effects", "An effect when you kill a player, played on a copy of their body.", true);
        this.style = (ModeSetting)this.add(new ModeSetting<KillStyle>("style", "Style", "The look of the effect.", KillStyle.class, KillStyle.RAGDOLL).style(ModeSetting.Style.CARDS).group("Style"));
        KillStyle[] types = KillStyle.values();
        this.styles = new KillStyleBase[types.length];
        for (KillStyle type : types) {
            KillStyleBase s;
            this.styles[type.ordinal()] = s = type.create(this);
            for (Setting setting : s.getSettings()) {
                this.add(setting);
            }
        }
        BooleanSupplier random = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return KillEffectsModule.this.randomStyle.get();
            }
        };
        BooleanSupplier chatOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return KillEffectsModule.this.detectChat.get();
            }
        };
        BooleanSupplier vanishOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return KillEffectsModule.this.detectVanish.get();
            }
        };
        BooleanSupplier glowOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return KillEffectsModule.this.glow.get();
            }
        };
        BooleanSupplier markerOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return KillEffectsModule.this.marker.get();
            }
        };
        BooleanSupplier customMarker = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return KillEffectsModule.this.marker.get() && KillEffectsModule.this.markerIcon.get() == MarkerIcon.CUSTOM;
            }
        };
        this.randomStyle = (BooleanSetting)this.add(new BooleanSetting("randomStyle", "Random Style Each Kill", "Every kill picks one of the styles below at random.", false).group("Random Style"));
        this.randomSet = (StyleSetSetting)this.add(((StyleSetSetting)new StyleSetSetting("randomSet", "Pick From", "The styles a kill may pick. Click one to put it in or take it out.").group("Random Style")).visibleWhen(random));
        this.showFor = (ModeSetting)this.add(new ModeSetting<ShowFor>("showFor", "Show For", "Whose deaths get an effect.", ShowFor.class, ShowFor.MY_KILLS).group("Detection"));
        this.credit = (SliderSetting)this.add(new SliderSetting("credit", "Credit Window", "A death counts as your kill when you hit that player within this time before it.", 2.0, 20.0, 8.0, 1.0).unit(" s").group("Detection"));
        this.detectDeath = (BooleanSetting)this.add(new BooleanSetting("detectDeath", "Death Status", "The server marks the player dead (vanilla servers).", true).group("Detection"));
        this.detectChat = (BooleanSetting)this.add(new BooleanSetting("detectChat", "Chat Messages", "A kill message in chat names the victim and you (servers that respawn players at once).", true).group("Detection"));
        this.chatPatterns = (KillPatternSetting)this.add(((KillPatternSetting)new KillPatternSetting("chatPatterns", "Kill Messages", "Chat messages that mean you killed someone. {victim} is the player who died, {me} is you, * is any text.", DEFAULT_PATTERNS).group("Detection")).visibleWhen(chatOn));
        this.detectVanish = (BooleanSetting)this.add(new BooleanSetting("detectVanish", "Vanished At Low Health", "The player you were fighting disappears within a second of your hit while low on health.", true).group("Detection"));
        this.vanishHealth = (SliderSetting)this.add(((SliderSetting)new SliderSetting("vanishHealth", "Low Health", "At or below this many hearts, vanishing counts as a kill. At full health it is only a teleport.", 0.5, 10.0, 4.0, 0.5).unit(" hearts").group("Detection")).visibleWhen(vanishOn));
        this.size = (SliderSetting)this.add(new SliderSetting("size", "Size", "Scales the whole effect.", 0.5, 2.0, 1.0, 0.05).unit("x").group("Look"));
        this.speed = (SliderSetting)this.add(new SliderSetting("speed", "Speed", "How fast the animation plays. It always plays to the end.", 0.5, 2.0, 1.0, 0.05).unit("x").group("Look"));
        this.intensity = (SliderSetting)this.add(new SliderSetting("intensity", "Intensity", "How many particles, pieces and specks.", 0.25, 2.0, 1.0, 0.05).unit("x").group("Look"));
        this.opacity = (SliderSetting)this.add(new SliderSetting("opacity", "Opacity", "How strong the effect is.", 0.1, 1.0, 1.0, 0.05).group("Look"));
        this.glow = (BooleanSetting)this.add(new BooleanSetting("glow", "Glow", "Soft light around the bright parts.", true).group("Look"));
        this.glowIntensity = (SliderSetting)this.add(((SliderSetting)new SliderSetting("glowIntensity", "Glow Strength", "How bright the glow is.", 0.1, 2.0, 1.0, 0.05).unit("x").group("Look")).visibleWhen(glowOn));
        this.critBoost = (BooleanSetting)this.add(new BooleanSetting("critBoost", "Critical Boost", "A critical killing blow (while falling) plays a bigger, stronger version.", true).group("Look"));
        BooleanSupplier goreStyles = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return KillEffectsModule.this.randomStyle.get() || !KillEffectsModule.this.style.get().isNew();
            }
        };
        BooleanSupplier leavesBody = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return KillEffectsModule.this.randomStyle.get() || !KillEffectsModule.this.style.get().isNew() || KillEffectsModule.this.getSelectedStyle().leavesBody();
            }
        };
        this.particleStyle = (ModeSetting)this.add(((ModeSetting)new ModeSetting<ParticleStyle>("particleStyle", "Particle Style", "For the gorier styles: sparks and cubes in the effect color, or classic red.", ParticleStyle.class, ParticleStyle.STYLIZED).group("Look")).visibleWhen(goreStyles));
        this.showArmor = (BooleanSetting)this.add(new BooleanSetting("showArmor", "Armor", "The copy wears the victim's armor.", true).group("Body"));
        this.showItem = (BooleanSetting)this.add(new BooleanSetting("showItem", "Held Item", "The copy holds the victim's item.", true).group("Body"));
        this.showCape = (BooleanSetting)this.add(new BooleanSetting("showCape", "Cape", "The copy wears the victim's cape.", true).group("Body"));
        this.bodyEnd = (ModeSetting)this.add(((ModeSetting)new ModeSetting<BodyEnd>("bodyEnd", "Body End", "For styles that leave a body: how it goes after Linger.", BodyEnd.class, BodyEnd.FADE).group("Body")).visibleWhen(leavesBody));
        this.linger = (SliderSetting)this.add(((SliderSetting)new SliderSetting("linger", "Linger", "How long a body stays before it goes.", 0.0, 10.0, 3.0, 0.5).unit(" s").group("Body")).visibleWhen(leavesBody));
        this.replaceHit = (BooleanSetting)this.add(new BooleanSetting("replaceHit", "Replace Hit Effect On The Killing Blow", "When the kill follows your hit at once, that hit's effect fades out quickly so the kill plays alone.", true).group("Body"));
        this.marker = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("marker", "Kill Marker", "An icon pops up over the death spot, floats up and fades.", true).group("Add-ons")).keywords("skull", "icon", "hitmarker"));
        this.markerIcon = (ModeSetting)this.add(((ModeSetting)new ModeSetting<MarkerIcon>("markerIcon", "Marker Icon", "The marker's icon.", MarkerIcon.class, MarkerIcon.SKULL).group("Add-ons")).visibleWhen(markerOn));
        this.markerImage = (LibraryImageSetting)this.add(((LibraryImageSetting)new LibraryImageSetting("markerImage", "Marker Image", "The image (from Particles \u203a Custom Images).").group("Add-ons")).visibleWhen(customMarker));
        this.markerColor = (ColorSetting)this.add(((ColorSetting)new ColorSetting("markerColor", "Marker Color", "Color of the marker.", -45206).group("Add-ons")).visibleWhen(markerOn));
        this.islandNotice = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("islandNotice", "Island Notification", "The WaterMark island shows the name of the player you killed, with a streak (\u00d73) when kills chain within 10 s.", true).group("Add-ons")).keywords("watermark", "killstreak", "streak"));
        this.slowmo = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("slowmo", "Slow-Mo Start", "The effect's first 0.3 s plays slowed down, for impact. Only the effect slows, never the game.", true).group("Add-ons")).keywords("slow motion", "slowmotion"));
        this.pulse = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("pulse", "Screen Pulse", "A short, subtle flash at the screen's edges in the effect color. Off while Settings \u203a Reduce Flashing is on.", false).group("Add-ons")).keywords("vignette", "flash"));
        this.maxEffects = (SliderSetting)this.add(((SliderSetting)new SliderSetting("maxEffects", "Max Effects At Once", "Kill effects playing at the same time; more kills wait for none (they get no effect). Past 32 blocks a simpler version plays.", 1.0, 8.0, 4.0, 1.0).group("Performance")).keywords("limit", "fps"));
        this.testCrit = (BooleanSetting)this.add(new BooleanSetting("testCrit", "Test As Critical Hit", "Test kill plays the critical-hit version.", false).group("Testing"));
        this.lighting = new WorldLight("Solid materials, paper, drawn strokes and the body copies' looks", "Overgrowth, Ink Wash, Consumed, and Erased with Pencil");
        this.add(this.lighting.match);
        this.add(this.lighting.minimum);
        this.add(this.lighting.night);
        this.add(SignatureColorsWidget.setting(new SignatureColorsWidget.Source(){

            @Override
            public Signature selectedSignature() {
                return KillEffectsModule.this.getSelectedStyle().signature();
            }

            @Override
            public String selectedStyleName() {
                return KillEffectsModule.this.style.get().displayName();
            }
        }));
        this.style.addListener(new Runnable(){

            @Override
            public void run() {
                KillEffectsModule.this.restartPreview();
            }
        });
        this.detector = new KillDetector(this);
    }

    public KillStyleBase getStyle(KillStyle type) {
        return this.styles[type.ordinal()];
    }

    @Override
    public Module.StartingLooks startingLooks() {
        return this.looks;
    }

    public KillStyleBase getSelectedStyle() {
        return this.styles[this.style.get().ordinal()];
    }

    @Override
    public void onAttack(EntityPlayer attacker, Entity target) {
        Minecraft mc = Minecraft.func_71410_x();
        if (attacker == mc.field_71439_g && mc.field_71439_g != null && target != null) {
            this.detector.onAttack(mc, mc.field_71439_g, target);
        }
    }

    @Override
    public void onChat(String text) {
        this.detector.onChat(Minecraft.func_71410_x(), text);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.func_71410_x();
        long nowMs = GameClock.millis();
        if (this.testAt != 0L && nowMs >= this.testAt && mc.field_71462_r == null) {
            this.testAt = 0L;
            this.testKill(mc, this.testCrit.get());
        }
        if (this.dummyKillAt != 0L && nowMs >= this.dummyKillAt) {
            this.dummyKillAt = 0L;
            this.killDummy(mc, this.dummyKillCrit);
        }
        this.detector.tick(mc);
        long now = GameClock.nanos();
        for (int i = this.hidden.size() - 1; i >= 0; --i) {
            if (now <= this.hidden.get((int)i).until) continue;
            this.hidden.remove(i);
        }
    }

    public static void addKillListener(KillListener listener) {
        KILL_LISTENERS.add(listener);
    }

    void onKill(KillContext ctx, EntityPlayer victim) {
        Module hit;
        if (ctx.mine) {
            for (int i = 0; i < KILL_LISTENERS.size(); ++i) {
                try {
                    KILL_LISTENERS.get(i).onMyKill(ctx);
                    continue;
                }
                catch (LinkageError | RuntimeException e) {
                    FuriahsVisuals.LOG.error("A kill listener failed", e);
                }
            }
        }
        long start = System.nanoTime();
        Minecraft mc = Minecraft.func_71410_x();
        KillFx fx = this.startEffect(ctx, false);
        if (fx == null) {
            return;
        }
        ++this.kills;
        this.lastKill = ctx;
        if (victim != null && victim.func_110143_aJ() <= 0.0f) {
            this.hide(victim, ctx, fx);
        }
        if (this.replaceHit.get() && ctx.hitTime != 0L && ctx.time - ctx.hitTime <= 150000000L && (hit = FuriahsVisuals.instance.getModules().get("hit_effect")) instanceof HitEffectModule && hit.isEnabled()) {
            ((HitEffectModule)hit).cutShort(ctx.body.entityId);
        }
        int color = fx.style.color.getColor(0.5f) | 0xFF000000;
        if (this.marker.get()) {
            this.addMarker(ctx);
        }
        if (ctx.mine) {
            WaterMarkModule wm;
            this.streak = ctx.time - this.lastKillNanos <= 10000000000L && this.lastKillNanos != 0L ? this.streak + 1 : 1;
            this.lastKillNanos = ctx.time;
            if (this.islandNotice.get() && (wm = FuriahsVisuals.instance.getWaterMark()) != null) {
                wm.postKill(ctx.victimName + (this.streak > 1 ? "  \u00d7" + this.streak : ""), this.streak);
            }
            if (this.pulse.get() && !FuriahsVisuals.instance.isReduceFlashing() && !fx.lod) {
                this.pulseAge = 0.0f;
                this.pulseColor = color;
            }
        }
        this.lastSetupMillis = (float)(System.nanoTime() - start) / 1000000.0f;
        if (mc.field_71474_y.field_74330_P && this.lastSetupMillis > 2.0f) {
            FuriahsVisuals.LOG.debug("Kill effect setup took {} ms", new Object[]{Float.valueOf(this.lastSetupMillis)});
        }
    }

    private KillFx startEffect(KillContext ctx, boolean preview) {
        EffectEngine<KillFx> target = preview ? this.previewEngine : this.engine;
        target.setLimits(preview ? 1 : this.maxEffects.getInt(), 2);
        if (!target.hasRoom(ctx.body.entityId)) {
            this.detector.lastSkip = ctx.victimName + ": max effects at once reached";
            return null;
        }
        KillStyle type = this.style.get();
        if (this.randomStyle.get() && !preview) {
            type = this.pickRandom(type);
        }
        KillStyleBase s = this.styles[type.ordinal()];
        int seed = Rng.mix(this.seedCounter++ * -1640531535 ^ (int)ctx.time);
        KillFx fx = new KillFx(s, ctx, seed, preview ? this.previewParticles : this.particles, this, preview);
        if (!preview) {
            Entity viewer = Minecraft.func_71410_x().func_175606_aa();
            fx.lod = viewer != null && viewer.func_70092_e(ctx.feetX, ctx.feetY, ctx.feetZ) > 1024.0;
        }
        return target.add(fx) ? fx : null;
    }

    private KillStyle pickRandom(KillStyle fallback) {
        KillStyle[] all = KillStyle.values();
        int n = 0;
        for (KillStyle s : all) {
            n += this.randomSet.includes(s) ? 1 : 0;
        }
        if (n == 0) {
            return fallback;
        }
        this.rng.seed(this.seedCounter * 31, (int)System.nanoTime());
        int pick = Math.min(n - 1, (int)(this.rng.next() * (float)n));
        for (KillStyle s : all) {
            if (!this.randomSet.includes(s) || pick-- != 0) continue;
            return s;
        }
        return fallback;
    }

    private void hide(EntityPlayer victim, KillContext ctx, KillFx fx) {
        long until = GameClock.nanos() + (long)((double)(fx.realSeconds() + 0.5f) * 1.0E9);
        for (int i = this.hidden.size() - 1; i >= 0; --i) {
            if (this.hidden.get((int)i).entityId != victim.func_145782_y()) continue;
            this.hidden.remove(i);
        }
        this.hidden.add(new Hide(victim.func_145782_y(), victim.field_70165_t, victim.field_70163_u, victim.field_70161_v, until));
    }

    private Hide hideOf(int entityId) {
        for (int i = 0; i < this.hidden.size(); ++i) {
            if (this.hidden.get((int)i).entityId != entityId) continue;
            return this.hidden.get(i);
        }
        return null;
    }

    @Override
    public boolean hidesPlayer(EntityPlayer p) {
        boolean alive;
        if (this.hidden.isEmpty() || Minecraft.func_71410_x().field_71474_y.field_74319_N) {
            return false;
        }
        Hide h = this.hideOf(p.func_145782_y());
        if (h == null) {
            return false;
        }
        double dx = p.field_70165_t - h.x;
        double dy = p.field_70163_u - h.y;
        double dz = p.field_70161_v - h.z;
        boolean bl = alive = p.func_110143_aJ() > 0.0f && p.field_70725_aQ == 0;
        if (alive || dx * dx + dy * dy + dz * dz > 9.0 || GameClock.nanos() > h.until) {
            this.hidden.remove(h);
            return false;
        }
        ++this.hiddenFrames;
        return true;
    }

    public boolean skipsPoof(EntityLivingBase e) {
        if (!this.isEnabled() || this.hidden.isEmpty() || !(e instanceof EntityPlayer) || Minecraft.func_71410_x().field_71474_y.field_74319_N) {
            return false;
        }
        return this.hideOf(e.func_145782_y()) != null && e.func_110143_aJ() <= 0.0f;
    }

    @Override
    public void onPrepareWorld(float partialTicks) {
        Minecraft mc = Minecraft.func_71410_x();
        long now = GameClock.nanos();
        float dt = this.lastFrameNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrameNanos) / 1.0E9f);
        this.lastFrameNanos = now;
        this.frameDt = dt;
        this.frameNow = now;
        this.prefetchOne();
        this.warmUp(mc);
        this.engine.update(dt, partialTicks, (World)mc.field_71441_e);
        this.particles.update(dt);
        for (int i = this.markers.size() - 1; i >= 0; --i) {
            Marker m = this.markers.get(i);
            m.age += dt;
            if (!(m.age >= 1.6f)) continue;
            this.markers.remove(i);
        }
        boolean passes = false;
        for (int i = 0; i < this.engine.size() && !passes; ++i) {
            passes = this.engine.list().get(i).passes() != 0;
        }
        if (!passes) {
            return;
        }
        long start = System.nanoTime();
        this.camera.captureWorld();
        this.fillFrame(mc, partialTicks, dt, now);
        this.lighting.frame((World)mc.field_71441_e, partialTicks);
        for (int i = 0; i < this.engine.size(); ++i) {
            KillFx fx = this.engine.list().get(i);
            if (fx.passes() == 0) continue;
            fx.passFrame = this.frame;
            float level = this.lighting.level((World)mc.field_71441_e, fx.ctx.feetX, fx.ctx.feetY + 1.0, fx.ctx.feetZ);
            fx.light = this.lighting.light(level);
            fx.night = this.lighting.night(level);
            FxPasses.submit(fx, this.passClock);
        }
        this.passClock.nanos += System.nanoTime() - start;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void onRenderWorld(float partialTicks) {
        Minecraft mc = Minecraft.func_71410_x();
        long now = this.frameNow;
        float dt = this.frameDt;
        float passMillis = this.passClock.takeMillis();
        if (this.engine.isEmpty() && this.particles.isEmpty() && this.markers.isEmpty()) {
            return;
        }
        long start = System.nanoTime();
        Textures.ensureKillLoaded();
        RenderState.begin();
        try {
            this.camera.captureModelView();
            Vfx.setCamera(this.camera);
            this.fillFrame(mc, partialTicks, dt, now);
            this.engine.render(this.frame);
            this.particles.render(this.frame.viewX, this.frame.viewY, this.frame.viewZ);
            this.drawMarkers(this.frame);
        }
        finally {
            RenderState.end();
        }
        float ms = (float)(System.nanoTime() - start) / 1000000.0f + passMillis;
        float f = this.renderMillis = this.renderMillis == 0.0f ? ms : this.renderMillis + (ms - this.renderMillis) * 0.05f;
        if (!this.engine.isEmpty()) {
            this.costSum += (double)ms;
            ++this.costFrames;
            this.costPeak = Math.max(this.costPeak, this.renderMillis);
        }
    }

    public void resetCostForTest() {
        this.costSum = 0.0;
        this.costFrames = 0;
        this.costPeak = 0.0f;
    }

    public float averageCostForTest() {
        return this.costFrames == 0 ? 0.0f : (float)(this.costSum / (double)this.costFrames);
    }

    public float peakCostForTest() {
        return this.costPeak;
    }

    private void fillFrame(Minecraft mc, float pt, float dt, long now) {
        Entity v;
        FxFrame f = this.frame;
        f.cam = this.camera;
        f.viewX = mc.func_175598_ae().field_78730_l;
        f.viewY = mc.func_175598_ae().field_78731_m;
        f.viewZ = mc.func_175598_ae().field_78728_n;
        Object object = v = mc.func_175606_aa() != null ? mc.func_175606_aa() : mc.field_71439_g;
        if (v != null) {
            f.eyeX = v.field_70142_S + (v.field_70165_t - v.field_70142_S) * (double)pt;
            f.eyeY = v.field_70137_T + (v.field_70163_u - v.field_70137_T) * (double)pt + (double)v.func_70047_e();
            f.eyeZ = v.field_70136_U + (v.field_70161_v - v.field_70136_U) * (double)pt;
        }
        f.partialTicks = pt;
        f.dt = dt;
        f.now = now;
        f.frameId = FxFrame.currentFrame();
        f.preview = false;
        f.world = mc.field_71441_e;
        f.firstPerson = mc.field_71474_y.field_74320_O == 0 && v == mc.field_71439_g;
    }

    private void addMarker(KillContext ctx) {
        if (this.markers.size() >= 8) {
            this.markers.remove(0);
        }
        Marker m = new Marker();
        m.x = ctx.feetX;
        m.y = ctx.feetY + 2.35;
        m.z = ctx.feetZ;
        m.color = this.markerColor.getColor(0.5f);
        m.icon = this.markerIcon.get();
        this.markers.add(m);
    }

    private int markerTexture(MarkerIcon icon) {
        switch (icon) {
            case X: {
                return Textures.KILL_X;
            }
            case CROWN: {
                return Textures.KILL_CROWN;
            }
            case CUSTOM: {
                int tex = this.markerImage.texture();
                return tex > 0 ? tex : Textures.SKULL;
            }
        }
        return Textures.SKULL;
    }

    private void drawMarkers(FxFrame f) {
        double y;
        float a;
        float t;
        Marker m;
        int i;
        if (this.markers.isEmpty()) {
            return;
        }
        RenderState.additive();
        for (i = 0; i < this.markers.size(); ++i) {
            m = this.markers.get(i);
            t = m.age / 1.6f;
            a = Easing.smoothstep(0.0f, 0.06f, t) * (1.0f - Easing.smoothstep(0.62f, 1.0f, t)) * this.opacity.getFloat();
            y = m.y + 0.55 * (double)Easing.outCubic(t);
            Vfx.sprite(Textures.GLOW, f.rx(m.x), f.ry(y), f.rz(m.z), 1.25 * (double)this.size.getFloat(), 0.0f, ColorUtil.mulAlpha(m.color, a * 0.45f));
        }
        RenderState.translucent(false);
        for (i = 0; i < this.markers.size(); ++i) {
            m = this.markers.get(i);
            t = m.age / 1.6f;
            a = Easing.smoothstep(0.0f, 0.06f, t) * (1.0f - Easing.smoothstep(0.62f, 1.0f, t)) * this.opacity.getFloat();
            y = m.y + 0.55 * (double)Easing.outCubic(t);
            float pop = Easing.outBack(Easing.clamp01(m.age / 0.28f));
            int tex = this.markerTexture(m.icon);
            boolean custom = m.icon == MarkerIcon.CUSTOM && tex != Textures.SKULL;
            int c = custom ? ColorUtil.mulAlpha(-1, a) : ColorUtil.mulAlpha(ColorUtil.lerp(m.color, -1, 0.25f), a);
            Vfx.sprite(tex, f.rx(m.x), f.ry(y), f.rz(m.z), 0.62 * (double)this.size.getFloat() * (double)pop, 0.0f, c);
        }
        Vfx.flush();
        RenderState.additive();
    }

    @Override
    public void onRenderHud(float partialTicks) {
        if (this.pulseAge < 0.0f) {
            return;
        }
        long now = ClientClock.nanos();
        this.pulseAge += Math.min(0.1f, this.lastPulseNanos == 0L ? 0.0f : (float)(now - this.lastPulseNanos) / 1.0E9f);
        this.lastPulseNanos = now;
        if (this.pulseAge >= 0.38f || FuriahsVisuals.instance.isReduceFlashing() || !this.pulse.get()) {
            this.pulseAge = -1.0f;
            this.lastPulseNanos = 0L;
            return;
        }
        float t = this.pulseAge / 0.38f;
        float a = (t < 0.15f ? t / 0.15f : (float)Math.pow(1.0f - (t - 0.15f) / 0.85f, 2.2)) * 0.42f * this.opacity.getFloat();
        Minecraft mc = Minecraft.func_71410_x();
        ScaledResolution sr = new ScaledResolution(mc);
        double w = sr.func_78327_c();
        double h = sr.func_78324_d();
        Textures.ensureKillLoaded();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)1, (int)1, (int)771);
        GlStateManager.func_179118_c();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179098_w();
        GlStateManager.func_179144_i((int)Textures.VIGNETTE);
        Vfx.resetTextureBinding();
        int c = ColorUtil.mulAlpha(this.pulseColor, a);
        float r = (float)(c >> 16 & 0xFF) / 255.0f;
        float g = (float)(c >> 8 & 0xFF) / 255.0f;
        float b = (float)(c & 0xFF) / 255.0f;
        float al = (float)(c >>> 24) / 255.0f;
        Tessellator tes = Tessellator.func_178181_a();
        WorldRenderer wr = tes.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        wr.func_181662_b(0.0, h, 0.0).func_181673_a(0.0, 1.0).func_181666_a(r, g, b, al).func_181675_d();
        wr.func_181662_b(w, h, 0.0).func_181673_a(1.0, 1.0).func_181666_a(r, g, b, al).func_181675_d();
        wr.func_181662_b(w, 0.0, 0.0).func_181673_a(1.0, 0.0).func_181666_a(r, g, b, al).func_181675_d();
        wr.func_181662_b(0.0, 0.0, 0.0).func_181673_a(0.0, 0.0).func_181666_a(r, g, b, al).func_181675_d();
        tes.func_78381_a();
        ++this.pulseFrames;
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        GlStateManager.func_179141_d();
        GlStateManager.func_179117_G();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private void warmUp(Minecraft mc) {
        if (this.warmIndex > this.styles.length || mc.field_71439_g == null || !this.engine.isEmpty() || ++this.warmFrames < 40) {
            return;
        }
        if (this.warmIndex == 0) {
            if (Textures.warmKill()) {
                this.warmIndex = 1;
            }
            return;
        }
        KillStyleBase s = this.styles[this.warmIndex - 1];
        ++this.warmIndex;
        try {
            EntityPlayerSP me = mc.field_71439_g;
            KillContext ctx = new KillContext();
            ctx.body.capture((EntityPlayer)me, 1.0f);
            ctx.body.entityId = -7;
            ctx.feetX = me.field_70165_t;
            ctx.feetY = me.field_70163_u;
            ctx.feetZ = me.field_70161_v;
            ctx.groundY = me.field_70163_u;
            ctx.time = GameClock.nanos();
            KillDetector.fromViewer(ctx, me.field_70165_t, me.field_70163_u + 1.6, me.field_70161_v + 2.0);
            KillFx fx = new KillFx(s, ctx, 1, this.warmParticles, this, false);
            fx.lod = true;
            fx.start();
            fx.update(0.05f);
        }
        catch (LinkageError | RuntimeException throwable) {
            // empty catch block
        }
        this.warmParticles.clear();
    }

    void prefetchSkin(EntityPlayer p) {
        if (!(p instanceof AbstractClientPlayer)) {
            return;
        }
        ResourceLocation skin = ((AbstractClientPlayer)p).func_110306_p();
        if (skin != null && !this.skinQueue.contains(skin) && this.skinQueue.size() < 16) {
            this.skinQueue.add(skin);
        }
    }

    private void prefetchOne() {
        if (!this.skinQueue.isEmpty()) {
            ResourceLocation skin = this.skinQueue.remove(0);
            if (Minecraft.func_71410_x().func_110434_K().func_110581_b(skin) != null) {
                SkinSampler.image(skin);
            }
        }
    }

    @Override
    public boolean hasTestAction() {
        return true;
    }

    @Override
    public String getTestLabel() {
        return "Test kill";
    }

    @Override
    public String getTestTooltip() {
        return "Closes the menu, then kills your test dummy from where you look (singleplayer; it comes back after 3 s). On a server: a copy of you in front of you.";
    }

    @Override
    public void runTest() {
        this.testAt = GameClock.millis() + 250L;
    }

    public void testKill(Minecraft mc, boolean crit) {
        if (mc.field_71439_g == null || mc.field_71441_e == null) {
            return;
        }
        if (mc.func_71356_B()) {
            if (TestDummy.get() == null) {
                if (!TestDummy.spawnQuietly(mc)) {
                    return;
                }
                this.dummyKillAt = GameClock.millis() + 700L;
                this.dummyKillCrit = crit;
                return;
            }
            this.killDummy(mc, crit);
            return;
        }
        this.playOnCopyOfYou(mc, crit);
    }

    private void killDummy(Minecraft mc, boolean crit) {
        EntityOtherPlayerMP d = TestDummy.get();
        EntityPlayerSP me = mc.field_71439_g;
        if (d == null || me == null) {
            return;
        }
        long now = GameClock.nanos();
        HitContext hit = this.detector.measurer().measure(mc, me, (Entity)d, now);
        hit.crit = crit;
        this.detector.credit((EntityPlayer)d, hit, now);
        TestDummy.kill(mc);
    }

    private void playOnCopyOfYou(Minecraft mc, boolean crit) {
        double z;
        EntityPlayerSP me = mc.field_71439_g;
        double yaw = Math.toRadians(me.field_70177_z);
        double x = me.field_70165_t - Math.sin(yaw) * 3.0;
        double ground = Terrain.surfaceAt((World)mc.field_71441_e, x, z = me.field_70161_v + Math.cos(yaw) * 3.0, me.field_70163_u + 1.0, 1.5, 6.0);
        double y = Double.isNaN(ground) ? me.field_70163_u : ground;
        this.playOnCopyOfYou(mc, x, y, z, me.field_70177_z + 180.0f, -5, crit);
    }

    public void copyKillForTest(double x, double y, double z, float facing, int id, boolean crit) {
        this.playOnCopyOfYou(Minecraft.func_71410_x(), x, y, z, facing, id, crit);
    }

    private void playOnCopyOfYou(Minecraft mc, double x, double y, double z, float facing, int id, boolean crit) {
        EntityPlayerSP me = mc.field_71439_g;
        KillContext ctx = new KillContext();
        ctx.body.capture((EntityPlayer)me, 1.0f);
        ctx.body.entityId = id;
        ctx.body.pose.x = x;
        ctx.body.pose.y = y;
        ctx.body.pose.z = z;
        ctx.body.pose.bodyYaw = facing;
        ctx.body.pose.netHeadYaw = 0.0f;
        ctx.body.pose.headPitch = 0.0f;
        ctx.body.pose.limbSwingAmount = 0.0f;
        ctx.body.pose.swingProgress = 0.0f;
        ctx.body.pose.sneaking = false;
        ctx.body.pose.deathAngle = 0.0f;
        ctx.body.vz = 0.0;
        ctx.body.vy = 0.0;
        ctx.body.vx = 0.0;
        ctx.feetX = x;
        ctx.feetY = y;
        ctx.feetZ = z;
        ctx.groundY = y;
        ctx.victimName = me.func_70005_c_();
        ctx.method = "test";
        ctx.mine = true;
        ctx.time = GameClock.nanos();
        KillDetector.fromViewer(ctx, me.field_70165_t, me.field_70163_u + (double)me.func_70047_e(), me.field_70161_v);
        ctx.crit = crit;
        this.onKill(ctx, null);
    }

    @Override
    public void onWorldChange() {
        this.engine.clear();
        this.particles.clear();
        this.detector.clear();
        this.hidden.clear();
        this.markers.clear();
        this.skinQueue.clear();
        this.pulseAge = -1.0f;
        this.lastPulseNanos = 0L;
        this.streak = 0;
        this.lastKillNanos = 0L;
        this.lastFrameNanos = 0L;
        this.dummyKillAt = 0L;
    }

    @Override
    protected void onDisable() {
        this.onWorldChange();
    }

    public float getRenderMillis() {
        return this.renderMillis;
    }

    public int getActiveEffectCount() {
        return this.engine.size();
    }

    public int getKillCount() {
        return this.kills;
    }

    public KillContext getLastKill() {
        return this.lastKill;
    }

    public float getLastSetupMillis() {
        return this.lastSetupMillis;
    }

    public String getLastSkip() {
        return this.detector.lastSkip;
    }

    public String getLastChatMatch() {
        return this.detector.lastChatMatch;
    }

    public int getStreak() {
        return this.streak;
    }

    public int getHiddenFrames() {
        return this.hiddenFrames;
    }

    public int getMarkerCount() {
        return this.markers.size();
    }

    public boolean isPulsing() {
        return this.pulseAge >= 0.0f;
    }

    public int getPulseFrames() {
        return this.pulseFrames;
    }

    public List<KillFx> getEffectsForTest() {
        return this.engine.list();
    }

    public void creditForTest(EntityPlayer victim, HitContext hit) {
        this.detector.credit(victim, hit, GameClock.nanos());
    }

    public void chatForTest(String line) {
        this.detector.onChat(Minecraft.func_71410_x(), line);
    }

    @Override
    public int getAccentColor(double time) {
        return this.getSelectedStyle().color.getDisplayColor();
    }

    @Override
    public int getOptionColor(Setting setting, Enum<?> option, double time) {
        if (setting == this.style && option instanceof KillStyle) {
            return this.getStyle((KillStyle)((KillStyle)option)).color.getDisplayColor();
        }
        return 0;
    }

    @Override
    public boolean isGroupCollapsible(String group) {
        return "Detection".equals(group) || "Performance".equals(group) || "Testing".equals(group);
    }

    @Override
    public boolean isGroupCollapsedByDefault(String group) {
        return "Detection".equals(group);
    }

    @Override
    public boolean hasPreview() {
        return true;
    }

    @Override
    public boolean showsPreviewMannequin() {
        return false;
    }

    @Override
    public String getPreviewLabel() {
        return this.style.get().displayName();
    }

    @Override
    public String getPreviewInfo() {
        if (this.renderMillis <= 0.0f) {
            return "Kills come from changing sides";
        }
        return String.format(Locale.ROOT, "%.2f ms / frame", Float.valueOf(this.renderMillis));
    }

    @Override
    public void restartPreview() {
        this.previewEngine.clear();
        this.previewParticles.clear();
        this.previewClock = 0.0f;
        this.previewNext = 0.8f;
        this.previewStand = 1.0f;
        this.previewFocusZ = 0.0;
        this.previewFocusX = 0.0;
    }

    private void buildPreviewBody(float ageTicks) {
        Minecraft mc = Minecraft.func_71410_x();
        UUID id = mc.field_71439_g != null ? mc.field_71439_g.func_110124_au() : mc.func_110432_I().func_148256_e().getId();
        ResourceLocation skin = SkinHooks.ownSkin();
        boolean slim = SkinHooks.ownSlim();
        BodyProxy.Snapshot b = this.previewBody;
        b.pose.mannequin(ageTicks, slim, 0.0);
        b.skin = skin;
        b.cape = null;
        b.slim = slim;
        for (int i = 0; i < 4; ++i) {
            b.armor[i] = null;
        }
        b.held = null;
        b.entity = null;
        b.name = mc.func_110432_I().func_111285_a();
        b.id = id;
        b.entityId = -2;
        b.vz = 0.0;
        b.vy = 0.0;
        b.vx = 0.0;
        b.light = 0xF000F0;
        b.valid = true;
    }

    private void spawnPreviewKill() {
        int k = this.previewIndex++ % PREVIEW_EYES.length;
        this.buildPreviewBody(this.previewClock * 20.0f);
        KillContext ctx = new KillContext();
        ctx.body.copy(this.previewBody);
        ctx.feetZ = 0.0;
        ctx.feetY = 0.0;
        ctx.feetX = 0.0;
        ctx.groundY = 0.0;
        ctx.victimName = this.previewBody.name;
        ctx.method = "preview";
        ctx.mine = true;
        ctx.time = ClientClock.nanos();
        double cx = this.previewCamera.posX;
        double cz = this.previewCamera.posZ;
        double cl = Math.sqrt(cx * cx + cz * cz);
        if (cl < 0.001) {
            cx = 0.0;
            cz = 1.0;
            cl = 1.0;
        }
        double a = Math.toRadians(PREVIEW_EYES[k][0]);
        double co = Math.cos(a);
        double si = Math.sin(a);
        double ux = cx / cl;
        double uz = cz / cl;
        KillDetector.fromViewer(ctx, (ux * co - uz * si) * PREVIEW_EYES[k][2], PREVIEW_EYES[k][1], (ux * si + uz * co) * PREVIEW_EYES[k][2]);
        ctx.crit = k == 2;
        this.startEffect(ctx, true);
    }

    @Override
    public double getPreviewFocusX() {
        return this.previewFocusX;
    }

    @Override
    public double getPreviewFocusZ() {
        return this.previewFocusZ;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPreview(float dt) {
        boolean wasRunning;
        this.previewClock += dt;
        boolean bl = wasRunning = !this.previewEngine.isEmpty();
        if (!wasRunning && this.previewClock >= this.previewNext) {
            this.spawnPreviewKill();
        }
        this.previewEngine.update(dt, 1.0f, null);
        this.previewParticles.update(dt);
        double tx = 0.0;
        double tz = 0.0;
        List<KillFx> running = this.previewEngine.list();
        if (!running.isEmpty() && running.get(running.size() - 1).focus(this.focus)) {
            tx = this.focus[0] * 0.9;
            tz = this.focus[1] * 0.9;
        }
        double k = 1.0 - Math.exp((double)(-dt) * 3.0);
        this.previewFocusX += (tx - this.previewFocusX) * k;
        this.previewFocusZ += (tz - this.previewFocusZ) * k;
        if (wasRunning && this.previewEngine.isEmpty()) {
            this.previewNext = this.previewClock + 1.1f;
            this.previewStand = 0.0f;
        }
        Textures.ensureKillLoaded();
        RenderState.begin();
        try {
            this.previewCamera.captureModelView();
            Vfx.setCamera(this.previewCamera);
            FxFrame f = this.previewFrame;
            f.cam = this.previewCamera;
            f.viewZ = 0.0;
            f.viewY = 0.0;
            f.viewX = 0.0;
            f.eyeX = this.previewCamera.posX;
            f.eyeY = this.previewCamera.posY;
            f.eyeZ = this.previewCamera.posZ;
            f.partialTicks = 1.0f;
            f.dt = dt;
            f.now = ClientClock.nanos();
            f.frameId = FxFrame.currentFrame();
            f.preview = true;
            f.world = null;
            f.firstPerson = false;
            if (this.previewEngine.isEmpty()) {
                this.previewStand = Math.min(1.0f, this.previewStand + dt / 0.35f);
                this.buildPreviewBody(this.previewClock * 20.0f);
                BodyProxy.rest(this.previewBody, this.previewParts);
                this.previewLook.reset();
                this.previewLook.lightmap = false;
                this.previewLook.alpha = Easing.smoothstep(0.0f, 1.0f, this.previewStand);
                BodyProxy.draw(this.previewBody, this.previewParts, this.previewLook, 0.0, 0.0, 0.0);
                RenderState.additive();
            }
            this.previewEngine.render(f);
            for (int i = 0; i < this.previewEngine.size(); ++i) {
                KillFx fx = this.previewEngine.list().get(i);
                fx.passFrame = f;
                fx.light = 1.0f;
                fx.night = this.lighting.previewNight();
            }
            FxPasses.drawNow(this.previewEngine.list());
            this.previewParticles.render(0.0, 0.0, 0.0);
        }
        finally {
            RenderState.end();
        }
    }

    public static interface KillListener {
        public void onMyKill(KillContext var1);
    }

    private static final class Marker {
        double x;
        double y;
        double z;
        float age;
        int color;
        MarkerIcon icon;

        private Marker() {
        }
    }

    private static final class Hide {
        final int entityId;
        final double x;
        final double y;
        final double z;
        final long until;

        Hide(int entityId, double x, double y, double z, long until) {
            this.entityId = entityId;
            this.x = x;
            this.y = y;
            this.z = z;
            this.until = until;
        }
    }

    public static enum MarkerIcon implements Displayable
    {
        SKULL("Skull", "A skull"),
        X("X", "A bold X"),
        CROWN("Crown", "A crown"),
        CUSTOM("Custom", "An image from Particles \u203a Custom Images");

        private final String displayName;
        private final String description;

        private MarkerIcon(String displayName, String description) {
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

    public static enum BodyEnd implements Displayable
    {
        FADE("Fade", "The body fades away"),
        SINK("Sink", "The body sinks into the ground"),
        DUST("Dust", "The body crumbles to dust");

        private final String displayName;
        private final String description;

        private BodyEnd(String displayName, String description) {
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

    public static enum ParticleStyle implements Displayable
    {
        STYLIZED("Stylized", "Sparks and cubes in the effect color"),
        CLASSIC_RED("Classic Red", "Shades of red, for the gorier styles");

        private final String displayName;
        private final String description;

        private ParticleStyle(String displayName, String description) {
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

    public static enum ShowFor implements Displayable
    {
        MY_KILLS("My Kills", "Only players you hit before they died"),
        EVERY_DEATH("Every Death", "Every player death you can see");

        private final String displayName;
        private final String description;

        private ShowFor(String displayName, String description) {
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


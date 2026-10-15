/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.scoreboard.Team
 *  net.minecraft.scoreboard.Team$EnumVisible
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.targetaura;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.fx.look.NightVisibility;
import com.furiah.visuals.fx.look.WorldLight;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.pass.FxPasses;
import com.furiah.visuals.fx.pass.PassItem;
import com.furiah.visuals.fx.style.Signature;
import com.furiah.visuals.fx.trail.LightCache;
import com.furiah.visuals.gui.widget.SignatureColorsWidget;
import com.furiah.visuals.gui.widget.StartingLookWidget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.targetaura.AuraEffect;
import com.furiah.visuals.module.targetaura.AuraEffectSetting;
import com.furiah.visuals.module.targetaura.AuraPreviews;
import com.furiah.visuals.module.targetaura.AuraState;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetFinder;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.ParticleSystem;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.Team;
import net.minecraft.world.World;

public final class TargetAuraModule
extends Module {
    public static final float INTRO_SECONDS = 0.6f;
    public final ModeSetting<EffectType> effect;
    public final SliderSetting range;
    public final SliderSetting aimTolerance;
    public final BooleanSetting ignoreTeammates;
    public final BooleanSetting ignoreNpcs;
    public final SliderSetting linger;
    public final SliderSetting fadeIn;
    public final SliderSetting fadeOut;
    public final BooleanSetting keepVisible;
    public final SliderSetting inWayOpacity;
    public final SliderSetting darkCap;
    public final BooleanSetting matchLighting;
    public final SliderSetting minBrightness;
    public final ModeSetting<NightVisibility> nightVisibility;
    private final AuraEffect[] effects;
    private final List<AuraState> auras = new ArrayList<AuraState>();
    private final Map<Integer, AuraState> byEntity = new HashMap<Integer, AuraState>();
    private final TargetFinder finder = new TargetFinder();
    private final ParticleSystem particles = new ParticleSystem(768);
    private final Camera camera = new Camera();
    private EffectContext[] contexts = new EffectContext[]{new EffectContext(), new EffectContext(), new EffectContext(), new EffectContext()};
    private int[] order = new int[4];
    private final LightCache lights = new LightCache();
    private long lastFrameNanos;
    private float renderMillis;
    private final FxPasses.Clock passClock = new FxPasses.Clock();
    private float preparedMillis = -1.0f;
    private AuraItem[] items = new AuraItem[4];
    private final ParticlesItem particlesItem = new ParticlesItem();
    private final ParticleSystem previewParticles = new ParticleSystem(256);
    private AuraState previewState;
    private final EffectContext[] previewContext = new EffectContext[]{new EffectContext()};
    private final AuraPreviews previews = new AuraPreviews(this);
    private final Module.StartingLooks looks = new Module.StartingLooks(){

        @Override
        public List<SliderSetting> targets() {
            return TargetAuraModule.this.getSelectedEffect().lookTargets();
        }

        @Override
        public double value(SliderSetting slider, int look) {
            return StartingLookWidget.value(slider, look);
        }

        @Override
        public String tooltip(int look) {
            return look == 0 ? "Smaller, softer, calmer: the style's size, strength, density and motion a third of the way down (colors stay as they are)" : (look == 1 ? "The style's size, strength, density and motion at their defaults (colors stay as they are)" : "Bigger, stronger, livelier: the style's size, strength, density and motion a third of the way up (colors stay as they are)");
        }

        @Override
        public String after() {
            return "effect";
        }

        @Override
        public String rowTooltip() {
            return "A starting point for the picked style's size, strength, density and motion; colors, range and times are never changed";
        }
    };
    private final TargetFinder offFinder = new TargetFinder();
    private long offTick = Long.MIN_VALUE;
    private long offLastAim;

    public TargetAuraModule() {
        super("target_aura", "Target Aura", "A glowing effect around the player you are aiming at.", true);
        this.effect = (ModeSetting)this.add(new AuraEffectSetting(this).group("Effect"));
        EffectType[] types = EffectType.values();
        this.effects = new AuraEffect[types.length];
        for (EffectType type : types) {
            AuraEffect fx;
            this.effects[type.ordinal()] = fx = type.create(this);
            for (Setting s : fx.getSettings()) {
                this.add(s);
            }
        }
        this.range = (SliderSetting)this.add(new SliderSetting("range", "Range", "How far away a player can be. 3.0 is vanilla reach.", 3.0, 8.0, 3.0, 0.1).unit(" blocks").group("Targeting"));
        this.aimTolerance = (SliderSetting)this.add(new SliderSetting("aimTolerance", "Aim Tolerance", "Expands hitboxes a little so fast flicks still count.", 0.0, 0.5, 0.1, 0.01).unit(" blocks").group("Targeting"));
        this.ignoreTeammates = (BooleanSetting)this.add(new BooleanSetting("ignoreTeammates", "Ignore Teammates", "No aura on players of your scoreboard team or name color.", false).group("Targeting"));
        this.ignoreNpcs = (BooleanSetting)this.add(new BooleanSetting("ignoreNpcs", "Ignore NPCs", "No aura on server NPCs and bots.", true).group("Targeting"));
        this.linger = (SliderSetting)this.add(new SliderSetting("linger", "Linger", "How long the aura stays after you look away.", 0.0, 3.0, 1.0, 0.05).unit("s").group("Timing"));
        this.fadeIn = (SliderSetting)this.add(new SliderSetting("fadeIn", "Fade In", "Fade-in duration.", 0.05, 1.0, 0.15, 0.01).unit("s").group("Timing"));
        this.fadeOut = (SliderSetting)this.add(new SliderSetting("fadeOut", "Fade Out", "Fade-out duration.", 0.05, 1.5, 0.3, 0.01).unit("s").group("Timing"));
        this.add(SignatureColorsWidget.setting(new SignatureColorsWidget.Source(){

            @Override
            public Signature selectedSignature() {
                return TargetAuraModule.this.getSelectedEffect().signature();
            }

            @Override
            public String selectedStyleName() {
                return TargetAuraModule.this.effect.get().displayName();
            }
        }));
        this.keepVisible = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("keepVisible", "Keep the Target Visible", "The aura frames the player and never hides them: solid parts that pass between you and the target fade while they're in the way, and dark effects stay see-through in front of their body.", true).group("Advanced")).keywords("visible", "hide", "hidden", "see", "fade", "readability", "transparent", "block view"));
        this.inWayOpacity = (SliderSetting)this.add(((SliderSetting)new SliderSetting("keepVisible.opacity", "Opacity in the Way", "How much of a solid part still shows while it is between you and the target.", 0.0, 100.0, 30.0, 5.0).unit("%").group("Advanced")).visibleWhen(TargetAuraModule.on(this.keepVisible)));
        this.darkCap = (SliderSetting)this.add(((SliderSetting)new SliderSetting("keepVisible.dark", "Dark Effects in Front", "The most a darkening effect (Shadow Veil's smoke) covers the target's body.", 10.0, 100.0, 35.0, 5.0).unit("%").group("Advanced")).visibleWhen(TargetAuraModule.on(this.keepVisible)));
        this.matchLighting = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("matchLighting", "Match World Lighting", "Solid materials and drawn strokes take the light where the target stands (block light and daylight), so a gold aura doesn't glow in a dark cave. Glowing parts stay as bright as ever.", true).group("Advanced")).keywords("light", "lighting", "dark", "cave", "night", "brightness", "lit"));
        this.minBrightness = (SliderSetting)this.add(((SliderSetting)new SliderSetting("minBrightness", "Minimum Brightness", "How dark materials and strokes may get in the dark, so they always stay visible.", 0.0, 100.0, 25.0, 5.0).unit("%").group("Advanced")).visibleWhen(TargetAuraModule.on(this.matchLighting)));
        this.nightVisibility = (ModeSetting)this.add(((ModeSetting)new ModeSetting<NightVisibility>("nightVisibility", "Night Visibility for Dark Styles", "Dark styles (Ink Enso, Thorn Crown, Shadow Veil, and Doodle with Pencil) get a faint light halo or rim so they read in the dark. Auto: only while the target stands in the dark.", NightVisibility.class, NightVisibility.AUTO).group("Advanced")).keywords("night", "dark", "halo", "rim", "visible", "visibility"));
        this.effect.addListener(new Runnable(){

            @Override
            public void run() {
                TargetAuraModule.this.restartPreview();
            }
        });
    }

    public AuraEffect getEffect(EffectType type) {
        return this.effects[type.ordinal()];
    }

    public AuraEffect getSelectedEffect() {
        return this.effects[this.effect.get().ordinal()];
    }

    AuraPreviews previews() {
        return this.previews;
    }

    @Override
    public Module.StartingLooks startingLooks() {
        return this.looks;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawCard(EffectType type, EffectContext[] list, AuraState s, ParticleSystem cardParticles, Camera cardCamera, float dt, long now) {
        EffectContext c = list[0];
        c.preview = true;
        this.fill(c, s, now, dt, ClientClock.seconds());
        c.cam = cardCamera;
        c.z = 0.0;
        c.y = 0.0;
        c.x = 0.0;
        c.groundY = 0.0;
        c.groundAlpha = 1.0f;
        c.worldGroundY = 0.0;
        c.worldZ = 0.0;
        c.worldY = 0.0;
        c.worldX = 0.0;
        c.width = 0.6f;
        c.height = 1.8f;
        c.nameTop = 1.875f;
        c.nameBottom = 1.875f;
        c.headTop = 1.875f;
        c.bodyYaw = 0.0f;
        c.particles = cardParticles;
        c.light = 1.0f;
        c.lightLevel = 1.0f;
        c.night = this.nightVisibility.get() == NightVisibility.ON ? 1.0f : 0.0f;
        c.keep.set(cardCamera, 0.0, 0.0, 0.0, 0.6f, 1.8f, this.keepVisible.get(), this.inWayOpacity.getFloat() / 100.0f, this.darkCap.getFloat() / 100.0f);
        c.distanceSq = 0.0;
        Textures.ensureLoaded();
        RenderState.begin();
        try {
            Vfx.setCamera(cardCamera);
            this.drawPasses(this.getEffect(type), list, 1);
            cardParticles.render(0.0, 0.0, 0.0);
        }
        finally {
            RenderState.end();
            c.preview = false;
        }
    }

    @Override
    public void onTick() {
        int i;
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e == null || mc.field_71439_g == null) {
            return;
        }
        long now = GameClock.nanos();
        EntityOtherPlayerMP target = this.finder.find(mc, this.range.get(), this.aimTolerance.get(), this.ignoreTeammates.get(), this.ignoreNpcs.get());
        for (i = 0; i < this.auras.size(); ++i) {
            this.auras.get((int)i).aimed = false;
        }
        if (target != null) {
            AuraState s = this.byEntity.get(target.func_145782_y());
            if (s == null || s.entity != target || s.released) {
                if (s != null) {
                    s.released = true;
                }
                s = new AuraState(target, now);
                this.byEntity.put(target.func_145782_y(), s);
                this.auras.add(s);
            }
            s.aimed = true;
            s.lastAimNanos = now;
        }
        for (i = 0; i < this.auras.size(); ++i) {
            boolean hidden;
            AuraState s = this.auras.get(i);
            EntityOtherPlayerMP e = s.entity;
            boolean gone = e.field_70128_L || e.field_70170_p != mc.field_71441_e || mc.field_71441_e.func_73045_a(e.func_145782_y()) != e;
            boolean bl = hidden = e.func_82150_aj() || e.func_175149_v();
            if ((gone || hidden) && !s.released) {
                s.released = true;
                s.aimed = false;
            }
            if (s.released) continue;
            s.updateGround((World)mc.field_71441_e);
        }
    }

    @Override
    public void onPrepareWorld(float partialTicks) {
        long now = GameClock.nanos();
        float dt = this.lastFrameNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrameNanos) / 1.0E9f);
        this.lastFrameNanos = now;
        float passMillis = this.passClock.takeMillis();
        if (this.preparedMillis >= 0.0f) {
            float ms = this.preparedMillis + passMillis;
            this.renderMillis = this.renderMillis == 0.0f ? ms : this.renderMillis + (ms - this.renderMillis) * 0.05f;
            this.preparedMillis = -1.0f;
        }
        this.updateFades(now, dt);
        this.particles.update(dt);
        if (this.auras.isEmpty() && this.particles.isEmpty()) {
            return;
        }
        long start = System.nanoTime();
        Minecraft mc = Minecraft.func_71410_x();
        RenderManager rm = mc.func_175598_ae();
        double viewX = rm.field_78730_l;
        double viewY = rm.field_78731_m;
        double viewZ = rm.field_78728_n;
        this.camera.captureWorld();
        this.lights.frame((World)mc.field_71441_e, partialTicks);
        AuraEffect fx = this.getSelectedEffect();
        double globalTime = GameClock.seconds();
        int n = this.auras.size();
        this.ensureContexts(n);
        float inWay = this.inWayOpacity.getFloat() / 100.0f;
        float dark = this.darkCap.getFloat() / 100.0f;
        for (int i = 0; i < n; ++i) {
            double wz;
            double wy;
            double wx;
            AuraState s = this.auras.get(i);
            EffectContext ctx = this.contexts[i];
            EntityOtherPlayerMP e = s.entity;
            if (s.released && s.hasLastPosition) {
                wx = s.lastX;
                wy = s.lastY;
                wz = s.lastZ;
            } else {
                wx = e.field_70142_S + (e.field_70165_t - e.field_70142_S) * (double)partialTicks;
                wy = e.field_70137_T + (e.field_70163_u - e.field_70137_T) * (double)partialTicks;
                wz = e.field_70136_U + (e.field_70161_v - e.field_70136_U) * (double)partialTicks;
                s.lastX = wx;
                s.lastY = wy;
                s.lastZ = wz;
                s.hasLastPosition = true;
            }
            if (Double.isNaN(s.groundSmooth)) {
                s.groundSmooth = Double.isNaN(s.groundTarget) ? wy : s.groundTarget;
            } else if (!Double.isNaN(s.groundTarget)) {
                s.groundSmooth += (s.groundTarget - s.groundSmooth) * (1.0 - Math.exp(-14.0 * (double)dt));
            }
            double ground = Math.min(s.groundSmooth, wy);
            this.fill(ctx, s, now, dt, globalTime);
            ctx.x = wx - viewX;
            ctx.y = wy - viewY;
            ctx.z = wz - viewZ;
            ctx.groundY = ground - viewY;
            ctx.groundAlpha = 1.0f - Easing.smoothstep(0.6f, 3.0f, (float)(wy - ground));
            ctx.worldX = wx;
            ctx.worldY = wy;
            ctx.worldZ = wz;
            ctx.worldGroundY = ground;
            ctx.width = e.field_70130_N;
            ctx.height = e.field_70131_O;
            ctx.bodyYaw = e.field_70760_ar + (e.field_70761_aq - e.field_70760_ar) * partialTicks;
            TargetAuraModule.heads(ctx, s, mc, e, dt);
            ctx.particles = this.particles;
            ctx.preview = false;
            this.light(ctx, s, (World)mc.field_71441_e, wx, wy, wz, e.field_70131_O, dt);
            ctx.keep.set(this.camera, ctx.x, ctx.y, ctx.z, ctx.width, ctx.height, this.keepVisible.get(), inWay, dark);
            ctx.distanceSq = this.camera.distanceSq(ctx.x, ctx.y + (double)ctx.height * 0.5, ctx.z);
            FxPasses.submit(this.item(i, fx, ctx), this.passClock);
        }
        this.particlesItem.set(viewX, viewY, viewZ);
        FxPasses.submit(this.particlesItem, this.passClock);
        this.preparedMillis = (float)(System.nanoTime() - start) / 1000000.0f;
    }

    private AuraItem item(int i, AuraEffect fx, EffectContext ctx) {
        AuraItem it;
        if (this.items.length <= i) {
            this.items = Arrays.copyOf(this.items, Math.max(i + 1, this.items.length * 2));
        }
        if ((it = this.items[i]) == null) {
            it = this.items[i] = new AuraItem();
        }
        it.fx = fx;
        it.ctx = ctx;
        return it;
    }

    private void drawPasses(AuraEffect fx, EffectContext[] list, int n) {
        int i;
        FxPasses.state(FxPass.SOLID);
        for (i = 0; i < n; ++i) {
            fx.render(list[i], FxPass.SOLID);
            Vfx.flush();
        }
        FxPasses.state(FxPass.TRANSLUCENT);
        this.sortFarToNear(list, n);
        for (int k = 0; k < n; ++k) {
            fx.render(list[this.order[k]], FxPass.TRANSLUCENT);
            Vfx.flush();
        }
        FxPasses.state(FxPass.GLOW);
        for (i = 0; i < n; ++i) {
            fx.render(list[i], FxPass.GLOW);
            TargetAuraModule.resetBetweenAuras();
        }
    }

    private void sortFarToNear(EffectContext[] list, int n) {
        if (this.order.length < n) {
            this.order = new int[Math.max(n, this.order.length * 2)];
        }
        int i = 0;
        while (i < n) {
            for (int k = i; k > 0 && list[this.order[k - 1]].distanceSq < list[i].distanceSq; --k) {
                this.order[k] = this.order[k - 1];
            }
            this.order[k] = i++;
        }
    }

    private void ensureContexts(int n) {
        if (this.contexts.length >= n) {
            return;
        }
        EffectContext[] more = Arrays.copyOf(this.contexts, Math.max(n, this.contexts.length * 2));
        for (int i = this.contexts.length; i < more.length; ++i) {
            more[i] = new EffectContext();
        }
        this.contexts = more;
    }

    private void light(EffectContext c, AuraState s, World w, double wx, double wy, double wz, float height, float dt) {
        float level = WorldLight.levelOf(this.lights.at(w, wx, wy + (double)height * 0.6, wz));
        boolean first = Float.isNaN(s.lightLevel);
        float k = first ? 1.0f : (dt <= 0.0f ? 0.0f : 1.0f - (float)Math.exp(-dt / 0.25f));
        c.lightLevel = s.lightLevel = first ? level : s.lightLevel + (level - s.lightLevel) * k;
        c.light = WorldLight.light(s.lightLevel, this.matchLighting.get(), this.minBrightness.getFloat() / 100.0f);
        float night = WorldLight.night(s.lightLevel, this.nightVisibility.get());
        s.night += (night - s.night) * k;
        c.night = s.night;
    }

    private static void heads(EffectContext c, AuraState s, Minecraft mc, EntityOtherPlayerMP e, float dt) {
        if (!s.released || Float.isNaN(s.headTop)) {
            float head;
            boolean sneaking = e.func_70093_af();
            float bottom = head = e.field_70131_O * 1.0416667f - (sneaking ? 0.18f : 0.0f);
            float top = head;
            Entity viewer = mc.func_175606_aa();
            if (viewer != null && TargetAuraModule.nameTagShows(mc, e, viewer)) {
                float range;
                double d = e.func_70068_e(viewer);
                float f = range = sneaking ? 32.0f : 64.0f;
                if (d < (double)(range * range)) {
                    bottom = e.field_70131_O + 0.287f - (sneaking ? 0.25f : 0.0f);
                    top = bottom + 0.24f;
                    if (!sneaking && d < 100.0 && e.func_96123_co().func_96539_a(2) != null) {
                        top += 0.276f;
                    }
                }
            }
            if (Float.isNaN(s.headTop)) {
                s.headTop = head;
                s.nameBottom = bottom;
                s.nameTop = top;
            } else {
                float k = dt <= 0.0f ? 0.0f : 1.0f - (float)Math.exp(-12.0 * (double)dt);
                s.headTop += (head - s.headTop) * k;
                s.nameBottom += (bottom - s.nameBottom) * k;
                s.nameTop += (top - s.nameTop) * k;
            }
        }
        c.headTop = s.headTop;
        c.nameBottom = s.nameBottom;
        c.nameTop = s.nameTop;
    }

    private static boolean nameTagShows(Minecraft mc, EntityOtherPlayerMP e, Entity viewer) {
        Team team = e.func_96124_cp();
        if (team != null && mc.field_71439_g != null) {
            Team mine = mc.field_71439_g.func_96124_cp();
            Team.EnumVisible v = team.func_178770_i();
            if (v == Team.EnumVisible.NEVER) {
                return false;
            }
            if (v == Team.EnumVisible.HIDE_FOR_OTHER_TEAMS) {
                return mine == null || team.func_142054_a(mine);
            }
            if (v == Team.EnumVisible.HIDE_FOR_OWN_TEAM) {
                return mine == null || !team.func_142054_a(mine);
            }
            return true;
        }
        return Minecraft.func_71382_s() && e != viewer && (mc.field_71439_g == null || !e.func_98034_c((EntityPlayer)mc.field_71439_g)) && e.field_70153_n == null;
    }

    private void fill(EffectContext c, AuraState s, long now, float dt, double globalTime) {
        c.state = s;
        c.cam = this.camera;
        c.alpha = s.alpha;
        c.scale = 0.55f + 0.45f * s.alpha;
        c.time = s.age(now);
        c.intro = Easing.clamp01(c.time / (double)0.6f);
        c.globalTime = globalTime;
        c.dt = dt;
        c.seed = s.seed;
        c.spawnParticles = !s.isFadingOut() || c.preview;
        c.fadingOut = s.isFadingOut();
        c.outro = s.outroActive ? 1.0f - s.fade : 0.0f;
    }

    private static BooleanSupplier on(final BooleanSetting setting) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return setting.get();
            }
        };
    }

    private static void resetBetweenAuras() {
        Vfx.flush();
        RenderState.decal(false);
        RenderState.additive();
    }

    private void updateFades(long now, float dt) {
        long lingerNanos = (long)(this.linger.get() * 1.0E9);
        float inStep = dt / Math.max(0.01f, this.fadeIn.getFloat());
        float outStep = dt / Math.max(0.01f, this.fadeOut.getFloat());
        for (int i = this.auras.size() - 1; i >= 0; --i) {
            boolean visible;
            AuraState s = this.auras.get(i);
            s.visible = visible = !s.released && (s.aimed || now - s.lastAimNanos <= lingerNanos);
            if (visible) {
                s.fade = Math.min(1.0f, s.fade + inStep);
                if (s.fade >= 1.0f) {
                    s.outroActive = false;
                }
            } else {
                s.outroActive = true;
                s.fade = Math.max(0.0f, s.fade - outStep);
                if (s.fade <= 0.0f) {
                    this.auras.remove(i);
                    if (this.byEntity.get(s.entity.func_145782_y()) != s) continue;
                    this.byEntity.remove(s.entity.func_145782_y());
                    continue;
                }
            }
            s.alpha = Easing.outCubic(s.fade);
        }
    }

    @Override
    public void onWorldChange() {
        this.auras.clear();
        this.byEntity.clear();
        this.particles.clear();
        this.lastFrameNanos = 0L;
        this.offLastAim = 0L;
        this.offTick = Long.MIN_VALUE;
    }

    @Override
    protected void onDisable() {
        this.onWorldChange();
    }

    public boolean hasTarget() {
        if (this.isEnabled()) {
            for (int i = 0; i < this.auras.size(); ++i) {
                AuraState s = this.auras.get(i);
                if (!s.visible || s.released) continue;
                return true;
            }
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e == null || mc.field_71439_g == null) {
            return false;
        }
        long now = GameClock.nanos();
        long tick = mc.field_71441_e.func_82737_E();
        if (tick != this.offTick) {
            this.offTick = tick;
            if (this.finderFind(mc) != null) {
                this.offLastAim = now;
            }
        }
        return this.offLastAim != 0L && now - this.offLastAim <= (long)(this.linger.get() * 1.0E9) + 60000000L;
    }

    private EntityOtherPlayerMP finderFind(Minecraft mc) {
        return this.offFinder.find(mc, this.range.get(), this.aimTolerance.get(), this.ignoreTeammates.get(), this.ignoreNpcs.get());
    }

    public float getRenderMillis() {
        return this.renderMillis;
    }

    public int getActiveAuraCount() {
        return this.auras.size();
    }

    public float cardDrawMillisForTest() {
        return this.previews.drawMillisForTest();
    }

    public String lightForTest() {
        if (this.auras.isEmpty()) {
            return "no aura";
        }
        EffectContext c = this.contexts[0];
        return String.format(Locale.ROOT, "level %.2f, light %.2f, night %.2f", Float.valueOf(c.lightLevel), Float.valueOf(c.light), Float.valueOf(c.night));
    }

    public String outroForTest() {
        if (this.auras.isEmpty()) {
            return "no aura";
        }
        AuraState s = this.auras.get(0);
        return String.format(Locale.ROOT, "fade %.2f, fading out %s, outro %.2f", Float.valueOf(s.fade), s.isFadingOut(), Float.valueOf(s.outroActive ? 1.0f - s.fade : 0.0f));
    }

    public EffectContext contextForTest() {
        return this.auras.isEmpty() ? null : this.contexts[0];
    }

    @Override
    public int getAccentColor(double time) {
        return this.getSelectedEffect().color.getDisplayColor();
    }

    @Override
    public int getOptionColor(Setting setting, Enum<?> option, double time) {
        if (setting == this.effect && option instanceof EffectType) {
            return this.getEffect((EffectType)((EffectType)option)).color.getDisplayColor();
        }
        return 0;
    }

    @Override
    public boolean hasPreview() {
        return true;
    }

    @Override
    public String getPreviewLabel() {
        return this.effect.get().displayName();
    }

    @Override
    public String getPreviewInfo() {
        if (this.renderMillis <= 0.0f) {
            return null;
        }
        return String.format(Locale.ROOT, "%.2f ms / frame", Float.valueOf(this.renderMillis));
    }

    @Override
    public void restartPreview() {
        this.previewState = new AuraState(null, ClientClock.nanos());
        this.previewState.aimed = true;
        this.previewParticles.clear();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPreview(float dt) {
        if (this.previewState == null) {
            this.restartPreview();
        }
        long now = ClientClock.nanos();
        this.previewState.fade = Math.min(1.0f, this.previewState.fade + dt / Math.max(0.01f, this.fadeIn.getFloat()));
        this.previewState.alpha = Easing.outCubic(this.previewState.fade);
        this.previewParticles.update(dt);
        Textures.ensureLoaded();
        RenderState.begin();
        EffectContext ctx = this.previewContext[0];
        try {
            this.camera.captureModelView();
            Vfx.setCamera(this.camera);
            ctx.preview = true;
            this.fill(ctx, this.previewState, now, dt, ClientClock.seconds());
            ctx.z = 0.0;
            ctx.y = 0.0;
            ctx.x = 0.0;
            ctx.groundY = 0.0;
            ctx.groundAlpha = 1.0f;
            ctx.worldGroundY = 0.0;
            ctx.worldZ = 0.0;
            ctx.worldY = 0.0;
            ctx.worldX = 0.0;
            ctx.width = 0.6f;
            ctx.height = 1.8f;
            ctx.nameTop = 1.875f;
            ctx.nameBottom = 1.875f;
            ctx.headTop = 1.875f;
            ctx.bodyYaw = 0.0f;
            ctx.particles = this.previewParticles;
            ctx.light = 1.0f;
            ctx.lightLevel = 1.0f;
            ctx.night = this.nightVisibility.get() == NightVisibility.ON ? 1.0f : 0.0f;
            ctx.keep.set(this.camera, 0.0, 0.0, 0.0, 0.6f, 1.8f, this.keepVisible.get(), this.inWayOpacity.getFloat() / 100.0f, this.darkCap.getFloat() / 100.0f);
            ctx.distanceSq = 0.0;
            this.drawPasses(this.getSelectedEffect(), this.previewContext, 1);
            this.previewParticles.render(0.0, 0.0, 0.0);
        }
        finally {
            RenderState.end();
            ctx.preview = false;
        }
    }

    private final class ParticlesItem
    implements PassItem {
        double viewX;
        double viewY;
        double viewZ;

        private ParticlesItem() {
        }

        void set(double x, double y, double z) {
            this.viewX = x;
            this.viewY = y;
            this.viewZ = z;
        }

        @Override
        public int passes() {
            return FxPass.GLOW.bit();
        }

        @Override
        public void drawPass(FxPass pass) {
            TargetAuraModule.this.particles.render(this.viewX, this.viewY, this.viewZ);
        }

        @Override
        public double passDistanceSq() {
            return 0.0;
        }
    }

    private static final class AuraItem
    implements PassItem {
        AuraEffect fx;
        EffectContext ctx;

        private AuraItem() {
        }

        @Override
        public int passes() {
            return 7;
        }

        @Override
        public void drawPass(FxPass pass) {
            this.fx.render(this.ctx, pass);
        }

        @Override
        public double passDistanceSq() {
            return this.ctx.distanceSq;
        }
    }
}


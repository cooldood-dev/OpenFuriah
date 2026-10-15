/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.MovingObjectPosition$MovingObjectType
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.trails;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.PlayerFilter;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.kit.Sketch;
import com.furiah.visuals.fx.look.WorldLight;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.pass.FxPasses;
import com.furiah.visuals.fx.pass.PassItem;
import com.furiah.visuals.fx.style.Signature;
import com.furiah.visuals.fx.trail.PathRecorder;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.fx.trail.TrailShape;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.widget.SectionLinkWidget;
import com.furiah.visuals.gui.widget.SignatureColorsWidget;
import com.furiah.visuals.gui.widget.StartingLookWidget;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.trails.MovementWidget;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailPreview;
import com.furiah.visuals.module.trails.TrailPreviewWidget;
import com.furiah.visuals.module.trails.TrailPreviews;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailStyleSetting;
import com.furiah.visuals.module.trails.styles.DoodleLineStyle;
import com.furiah.visuals.module.trails.styles.SmokeStyle;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.WidgetSetting;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public final class TrailsModule
extends Module {
    private static final double REDUCED_BEYOND = 16.0;
    private static final int MAX_TRACKED = 48;
    private static final double TEST_SECONDS = 5.0;
    private static final float HEAD_IN = 0.15f;
    private static final float HEAD_OUT = 0.4f;
    private static final float FADE_OUT_TIME = 0.4f;
    private static final float RETRACT_TIME = 0.5f;
    public final ModeSetting<TrailStyle> style;
    public final BooleanSetting combine;
    private final TrailStyleBase[] styles;
    public final BooleanSetting moveWalking;
    public final BooleanSetting moveSprinting;
    public final BooleanSetting moveAir;
    public final BooleanSetting moveFlying;
    public final BooleanSetting moveRiding;
    public final BooleanSetting moveSneaking;
    public final BooleanSetting moveSwimming;
    final BooleanSetting[] movement;
    public final SliderSetting minSpeed;
    public final SliderSetting sneakDim;
    public final BooleanSetting firstPerson;
    public final BooleanSetting calm;
    public final SliderSetting calmOpacity;
    public final SliderSetting nearFade;
    public final SliderSetting sampleSpacing;
    public final SliderSetting pieceCap;
    public final ModeSetting<CurveDetail> curveDetail;
    public final ModeSetting<ShowFor> showFor;
    public final SliderSetting maxDistance;
    public final SliderSetting maxPlayers;
    public final BooleanSetting skipTeammates;
    public final BooleanSetting fairPlay;
    public final ModeSetting<OtherColor> otherColor;
    public final ModeSetting<Detail> detailOthers;
    public final BooleanSetting sprintBurst;
    public final BooleanSetting bubbles;
    public final ModeSetting<Lighting> lighting;
    public final WorldLight worldLight;
    private final FxParticles extraPieces = new FxParticles(256);
    private static final int RINGS = 32;
    private final double[] ringX = new double[32];
    private final double[] ringY = new double[32];
    private final double[] ringZ = new double[32];
    private final float[] ringAge = new float[32];
    private final int[] ringColor = new int[32];
    private int ringCount;
    private final Rng extraRng = new Rng();
    private PlayerTrail self;
    private final PlayerTrail[] others = new PlayerTrail[48];
    private int otherCount;
    private final EntityPlayer[] picked = new EntityPlayer[32];
    private final double[] pickedDistance = new double[32];
    private int pickedCount;
    private long frames;
    private World lastWorld;
    private long testAt;
    private double testUntil = Double.NEGATIVE_INFINITY;
    private final TrailPreviews previews = new TrailPreviews(this);
    private final TrailShape shape = new TrailShape();
    private final TrailFrame frame = new TrailFrame();
    private final double[] point = new double[3];
    private final boolean[] ran = new boolean[TrailStyle.values().length];
    public static final int MAX_COMBINED = 3;
    private final TrailStyleBase[] running = new TrailStyleBase[3];
    private int runningCount;
    private long updates;
    private float calmNow = 1.0f;
    private float renderMillis;
    private int drawnPoints;
    private float longestSegment;
    private float headGap;
    private final float[] longestWhere = new float[7];
    private double lowest;
    private double highest;
    private final Module.StartingLooks looks = new Module.StartingLooks(){

        @Override
        public List<SliderSetting> targets() {
            return TrailsModule.this.getSelectedStyle().lookTargets();
        }

        @Override
        public double value(SliderSetting slider, int look) {
            return StartingLookWidget.value(slider, look);
        }

        @Override
        public String tooltip(int look) {
            return look == 0 ? "Thinner, shorter, softer: the style's size, length, strength and motion a third of the way down (colors stay as they are)" : (look == 1 ? "The style's size, length, strength and motion at their defaults (colors stay as they are)" : "Bigger, longer, brighter: the style's size, length, strength and motion a third of the way up (colors stay as they are)");
        }

        @Override
        public String after() {
            return "style";
        }

        @Override
        public String rowTooltip() {
            return "A starting point for the picked style's size, length, strength and motion; colors are never changed";
        }
    };
    private boolean prepared;
    private boolean selfHidden;
    private double preparedNow;
    private float preparedMillis;
    private final FxPasses.Clock passClock = new FxPasses.Clock();
    private FxPass drawingPass;
    private TrailPassItem[] passItems = new TrailPassItem[8];
    private int passItemCount;
    private TrailPassItem shapeItem;
    private long frameNumber;

    public TrailsModule() {
        super("trails", "Trails", "Effects that follow you as you move: glowing ribbons, comets and more.", false);
        final TrailsModule self = this;
        this.add(((WidgetSetting)new WidgetSetting("preview", "Preview", "A figure running a figure-eight with the styles that run: Walk, Sprint, Jump, Sneak or Stop; the camera from the side, from behind or circling (drag it); on a dark backdrop or by day."){

            @Override
            public Widget createWidget() {
                return new TrailPreviewWidget(self);
            }
        }.keywords("preview", "walk", "sprint", "jump", "sneak", "stop", "camera", "orbit", "dark", "day", "backdrop")).group("Style"));
        this.style = (ModeSetting)this.add(new TrailStyleSetting(this).group("Style"));
        TrailStyle[] types = TrailStyle.values();
        this.styles = new TrailStyleBase[types.length];
        for (TrailStyle type : types) {
            TrailStyleBase s;
            this.styles[type.ordinal()] = s = type.create(this);
            for (Setting setting : s.getSettings()) {
                this.add(setting);
            }
        }
        this.combine = (BooleanSetting)this.add(new BooleanSetting("combine", "Combine Styles", "Run up to 3 styles at once (e.g. Ribbon and Comet): each card gets its own on/off pill. Clicking a card still picks whose settings show below.", false).group("Style"));
        this.combine.addListener(new Runnable(){

            @Override
            public void run() {
                if (TrailsModule.this.combine.get() && TrailsModule.this.combinedOn() == 0) {
                    TrailsModule.this.getSelectedStyle().on.set(true);
                }
            }
        });
        this.otherColor = (ModeSetting)this.add(((ModeSetting)new ModeSetting<OtherColor>("otherColor", "Other Players' Color", "Same as mine, or each player's scoreboard team color (Bed Wars teams, say); yours when they have no team.", OtherColor.class, OtherColor.SAME).group("Colors")).keywords("team", "teams", "bed wars", "bedwars", "others"));
        this.showFor = (ModeSetting)this.add(((ModeSetting)new ModeSetting<ShowFor>("showFor", "Show For", "Whose trails show: yours, everyone's, or only other players'.", ShowFor.class, ShowFor.ONLY_ME).group("When it shows")).keywords("others", "other players", "everyone", "all players"));
        Supplier<String> onlyMe = new Supplier<String>(){

            @Override
            public String get() {
                return TrailsModule.this.showFor.get() == ShowFor.ONLY_ME ? "Show For is Only me" : null;
            }
        };
        this.maxDistance = (SliderSetting)this.add(((SliderSetting)new SliderSetting("maxDistance", "Max Distance for Other Players", "Other players' trails show only this close to you.", 8.0, 64.0, 32.0, 1.0).unit(" blocks").group("When it shows")).unavailableWhen(onlyMe));
        this.skipTeammates = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("skipTeammates", "Skip Teammates", "No trails for your teammates (the same team rule as Target Aura's).", false).group("When it shows")).unavailableWhen(onlyMe));
        this.fairPlay = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)new BooleanSetting("fairPlay", "Fair Play", "Other players' trails grow only while you can see them: half a second after one goes behind cover, their trail stops and fades, so it never shows where they went.", true).group("When it shows")).unavailableWhen(onlyMe)).keywords("cover", "walls", "line of sight", "fair"));
        this.add(((WidgetSetting)new WidgetSetting("movement", "Movement", "The ways of moving your trail follows: Walking, Sprinting, In the air, Flying, Riding (on), Sneaking and Swimming (off)."){

            @Override
            public Widget createWidget() {
                return new MovementWidget(self);
            }
        }.keywords("walking", "sprinting", "jumping", "air", "flying", "riding", "horse", "sneaking", "swimming", "water")).group("When it shows"));
        this.moveWalking = this.add(TrailsModule.move("walking", "Walking", "The trail grows while you walk.", true));
        this.moveSprinting = this.add(TrailsModule.move("sprinting", "Sprinting", "The trail grows while you sprint.", true));
        this.moveAir = this.add(TrailsModule.move("air", "In the Air", "The trail grows while you jump or fall (it draws each jump's arc).", true));
        this.moveFlying = this.add(TrailsModule.move("flying", "Flying", "The trail grows while you fly (creative). Other players' flight counts as In the air.", true));
        this.moveRiding = this.add(TrailsModule.move("riding", "Riding", "The trail grows while you ride (horses, minecarts, boats).", true));
        this.moveSneaking = this.add(TrailsModule.move("sneaking", "Sneaking", "The trail grows while you sneak (dimmer, see Sneak Dim).", false));
        this.moveSwimming = this.add(TrailsModule.move("swimming", "Swimming", "The trail grows while you swim.", false));
        this.movement = new BooleanSetting[]{this.moveWalking, this.moveSprinting, this.moveAir, this.moveFlying, this.moveRiding, this.moveSneaking, this.moveSwimming};
        this.minSpeed = (SliderSetting)this.add(new SliderSetting("minSpeed", "Minimum Speed", "The trail grows only above this speed (walking is 4.3 blocks/s, sprinting 5.6).", 0.0, 8.0, 1.0, 0.1).unit(" blocks/s").group("When it shows"));
        this.sneakDim = (SliderSetting)this.add(((SliderSetting)new SliderSetting("sneakDim", "Sneak Dim", "While you sneak, trails get this much dimmer and thinner.", 0.0, 100.0, 50.0, 1.0).unit("%").group("When it shows")).unavailableWhen(new Supplier<String>(){

            @Override
            public String get() {
                return TrailsModule.this.moveSneaking.get() ? null : "Turn on Sneaking under Movement first";
            }
        }));
        this.firstPerson = (BooleanSetting)this.add(new BooleanSetting("firstPerson", "My Trail in First Person", "Off: your own trail is hidden in first person (it still shows in F5).", true).group("When it shows"));
        this.calm = (BooleanSetting)this.add(new BooleanSetting("calm", "Calm in Combat", "While you fight (Target Aura has a target, or you hit someone or were hit in the last 5 s), trails fade down, then come back afterwards.", false).group("When it shows"));
        this.calmOpacity = (SliderSetting)this.add(((SliderSetting)new SliderSetting("calmOpacity", "Opacity in Combat", "How much of the trails stays while you fight.", 0.0, 100.0, 25.0, 5.0).unit("%").group("When it shows")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return TrailsModule.this.calm.get();
            }
        }));
        this.sprintBurst = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("sprintBurst", "Sprint Burst", "A soft puff and a thin ring at the feet when sprinting starts (at most once a second).", false).group("Extras")).keywords("sprint", "puff", "ring", "dash"));
        this.bubbles = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("bubbles", "Bubbles Underwater", "Small bubbles rise from the trail's anchor while it is underwater.", false).group("Extras")).keywords("water", "swim", "underwater", "bubble"));
        this.add(((WidgetSetting)new WidgetSetting("swingTrails", "Weapon Swing Trails", "Swing trails live in Weapons (Motion \u203a Swing Trail), one home per setting: this goes there."){

            @Override
            public Widget createWidget() {
                return new SectionLinkWidget("Weapon Swing Trails", "in Weapons \u203a Motion", "Swing trails live in Weapons: opens Weapons with Swing Trail shown", new Runnable(){

                    @Override
                    public void run() {
                        TrailsModule.this.openSwingTrails();
                    }
                });
            }
        }.group("Extras")).keywords("weapon", "swing", "sword", "streak", "swing trail"));
        this.lighting = (ModeSetting)this.add(((ModeSetting)new ModeSetting<Lighting>("lighting", "Lighting", "Emissive: trails glow the same everywhere. Lit by the world: darker in dark places, like the blocks around them.", Lighting.class, Lighting.EMISSIVE).group("Advanced")).keywords("light", "dark", "emissive", "glow"));
        this.worldLight = new WorldLight("Lighting (above) is for the glowing parts; this is for the solid ones: materials (gold, brass, chrome), paper, glass and drawn strokes take the light where the trail is (block light and daylight), so a gold chain doesn't glow in a dark cave.", "Rose Path, Brushstroke, Wraith, and Doodle Line with Pencil", true);
        this.add(this.worldLight.match);
        this.add(this.worldLight.minimum);
        this.add(this.worldLight.night);
        this.add(SignatureColorsWidget.setting(new SignatureColorsWidget.Source(){

            @Override
            public Signature selectedSignature() {
                return TrailsModule.this.getSelectedStyle().signature();
            }

            @Override
            public String selectedStyleName() {
                return TrailsModule.this.style.get().displayName();
            }
        }));
        this.nearFade = (SliderSetting)this.add(new SliderSetting("nearFade", "Near-Camera Fade", "Anything of a trail closer to the camera than this fades out, so trails never block your view.", 0.5, 3.0, 1.2, 0.1).unit(" blocks").group("Advanced"));
        this.sampleSpacing = (SliderSetting)this.add(new SliderSetting("sampleSpacing", "Sample Spacing", "How far apart the path's points are recorded: smaller follows every turn, larger is lighter.", 0.05, 0.5, 0.15, 0.01).unit(" blocks").group("Advanced"));
        this.curveDetail = (ModeSetting)this.add(new ModeSetting<CurveDetail>("curveDetail", "Curve Detail", "How finely curves are drawn (more near the camera and in sharp turns).", CurveDetail.class, CurveDetail.MEDIUM).group("Advanced"));
        this.maxPlayers = (SliderSetting)this.add(((SliderSetting)new SliderSetting("maxPlayers", "Max Players with Trails", "The most players with trails at once, nearest first; you always count, and come first.", 1.0, 32.0, 12.0, 1.0).group("Advanced")).unavailableWhen(onlyMe));
        this.detailOthers = (ModeSetting)this.add(((ModeSetting)new ModeSetting<Detail>("detailOthers", "Detail for Others", "How much of other players' trails is drawn: far ones with fewer curve pieces, half the pieces and no distortion, without Afterimage and Speed Lines.", Detail.class, Detail.REDUCED_FAR).group("Advanced")).unavailableWhen(onlyMe));
        this.pieceCap = (SliderSetting)this.add(new SliderSetting("pieceCap", "Piece Cap", "The most pieces (sparkles, prints, puffs) alive at once, for the whole section.", 200.0, 4000.0, 1500.0, 50.0).group("Advanced"));
    }

    void openSwingTrails() {
        Module w = FuriahsVisuals.instance.getModules().get("weapons");
        String id = w instanceof WeaponsModule ? ((WeaponsModule)w).swingTrailSettingId() : null;
        FuriahScreen.goTo("weapons", id);
    }

    private static BooleanSetting move(String key, String name, String description, boolean on) {
        return (BooleanSetting)((BooleanSetting)new BooleanSetting("move." + key, name, description, on).group("When it shows")).nested();
    }

    public TrailStyleBase getStyle(TrailStyle type) {
        return this.styles[type.ordinal()];
    }

    public TrailStyleBase getSelectedStyle() {
        return this.styles[this.style.get().ordinal()];
    }

    TrailPreviews previews() {
        return this.previews;
    }

    boolean drawsDark(TrailStyleBase s) {
        if (s == null) {
            return false;
        }
        switch (s.getType()) {
            case ROSE_PATH: 
            case BRUSHSTROKE: 
            case WRAITH: {
                return true;
            }
            case DOODLE_LINE: {
                return s instanceof DoodleLineStyle && ((DoodleLineStyle)s).tool.get() == Sketch.Tool.PENCIL;
            }
            case SMOKE: {
                return s instanceof SmokeStyle && ((SmokeStyle)s).variant.get() == SmokeStyle.Variant.INK;
            }
        }
        return false;
    }

    public int combinedOn() {
        int n = 0;
        for (TrailStyleBase s : this.styles) {
            if (!s.on.get()) continue;
            ++n;
        }
        return n;
    }

    public boolean togglePill(TrailStyle type) {
        TrailStyleBase s = this.styles[type.ordinal()];
        if (s.on.get()) {
            if (this.combinedOn() <= 1) {
                return false;
            }
            s.on.set(false);
            return true;
        }
        if (this.combinedOn() >= 3) {
            return false;
        }
        s.on.set(true);
        return true;
    }

    @Override
    public int getAccentColor(double time) {
        return this.getSelectedStyle().color.getDisplayColor() | 0xFF000000;
    }

    @Override
    public Module.StartingLooks startingLooks() {
        return this.looks;
    }

    private void submitPass(PlayerTrail trail, TrailStyleBase style) {
        TrailPassItem it;
        if (this.passItemCount == this.passItems.length) {
            this.passItems = Arrays.copyOf(this.passItems, this.passItemCount * 2);
        }
        if ((it = this.passItems[this.passItemCount]) == null) {
            it = this.passItems[this.passItemCount] = new TrailPassItem();
        }
        ++this.passItemCount;
        it.trail = trail;
        it.style = style;
        FxPasses.submit(it, this.passClock);
    }

    @Override
    public void onPrepareWorld(float partialTicks) {
        PlayerTrail o;
        int i;
        ++this.frameNumber;
        this.prepared = false;
        Minecraft mc = Minecraft.func_71410_x();
        EntityPlayerSP me = mc.field_71439_g;
        if (me == null || mc.field_71441_e == null) {
            return;
        }
        long start = System.nanoTime();
        double now = GameClock.seconds();
        float dt = Math.min(0.1f, GameClock.dt());
        this.collectRunning();
        for (int i2 = 0; i2 < this.styles.length; ++i2) {
            boolean runs = this.isRunning(this.styles[i2]);
            if (this.ran[i2] && !runs) {
                this.frame.clearPieces(this.styles[i2].getType());
            }
            this.ran[i2] = runs;
        }
        float calmTarget = this.calm.get() && Combat.fighting() ? this.calmOpacity.getFloat() / 100.0f : 1.0f;
        this.calmNow = TrailsModule.approach(this.calmNow, calmTarget, dt / 0.5f);
        if (mc.field_71441_e != this.lastWorld) {
            this.lastWorld = mc.field_71441_e;
            this.otherCount = 0;
        }
        ++this.frames;
        if (dt > 0.0f) {
            ++this.updates;
        }
        this.setUpFrame(mc, partialTicks, now, dt);
        this.startTestRun(mc, now);
        ShowFor showing = this.showFor.get();
        PlayerTrail p = this.self;
        if (p == null || p.entityId != me.func_145782_y()) {
            p = this.self = new PlayerTrail(me.func_145782_y(), true);
        }
        if (dt > 0.0f) {
            this.update(p, (EntityPlayer)me, partialTicks, now, dt, showing != ShowFor.OTHERS, 0.3f);
        } else {
            p.pose.from((EntityLivingBase)me, partialTicks, false);
        }
        this.pickOthers(mc, me, showing, now);
        for (i = 0; i < this.pickedCount; ++i) {
            EntityPlayer e = this.picked[i];
            PlayerTrail o2 = this.other(e.func_145782_y(), now);
            o2.pickedFrame = this.frames;
            Detail detail = this.detailOthers.get();
            o2.reduced = detail == Detail.ALWAYS || detail == Detail.REDUCED_FAR && this.pickedDistance[i] > 256.0;
            o2.teamColor = this.otherColor.get() == OtherColor.TEAM ? PlayerFilter.teamColor(e) : 0;
            boolean inSight = this.inSight(mc, e, o2, now);
            if (dt > 0.0f) {
                this.update(o2, e, partialTicks, now, dt, inSight, inSight ? 0.3f : 0.5f);
                continue;
            }
            o2.pose.from((EntityLivingBase)e, partialTicks, true);
        }
        i = 0;
        while (i < this.otherCount) {
            o = this.others[i];
            if (o.pickedFrame != this.frames) {
                if (dt > 0.0f) {
                    o.fadeTime = 0.3f;
                    this.advance(o, false, 0.0, false, o.state, now, dt, this.running, this.runningCount, this.updates);
                }
                if (o.shown <= 0.0f) {
                    this.others[i] = this.others[--this.otherCount];
                    this.others[this.otherCount] = null;
                    continue;
                }
            }
            ++i;
        }
        this.worldLight.frame((World)mc.field_71441_e, partialTicks);
        p.light = this.frame.lightAt(p.pose.x, p.pose.y + 0.9, p.pose.z);
        this.lightOf((World)mc.field_71441_e, p);
        for (i = 0; i < this.otherCount; ++i) {
            o = this.others[i];
            o.light = this.frame.lightAt(o.pose.x, o.pose.y + 0.9, o.pose.z);
            this.lightOf((World)mc.field_71441_e, o);
        }
        boolean hidden = !this.firstPerson.get() && mc.field_71474_y.field_74320_O == 0 && mc.func_175606_aa() == me;
        this.drawnPoints = 0;
        this.longestSegment = 0.0f;
        this.headGap = 0.0f;
        this.lowest = Double.MAX_VALUE;
        this.highest = -1.7976931348623157E308;
        if (!this.hasSomething()) {
            return;
        }
        this.selfHidden = hidden;
        this.preparedNow = now;
        this.prepared = true;
        this.passItemCount = 0;
        for (int k = 0; k < this.runningCount; ++k) {
            TrailStyleBase st = this.running[k];
            if (st.passes() == 0 || st.passFailed) continue;
            st.update(this.frame);
            if (!hidden) {
                this.submitPass(p, st);
            }
            for (int i3 = 0; i3 < this.otherCount; ++i3) {
                this.submitPass(this.others[i3], st);
            }
            this.submitPass(null, st);
        }
        this.preparedMillis = (float)(System.nanoTime() - start) / 1000000.0f;
    }

    private void lightOf(World w, PlayerTrail t) {
        float level = this.worldLight.level(w, t.pose.x, t.pose.y + 0.9, t.pose.z);
        t.matLight = this.worldLight.light(level);
        t.night = this.worldLight.night(level);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void onRenderWorld(float partialTicks) {
        float passMillis = this.passClock.takeMillis();
        if (!this.prepared) {
            return;
        }
        this.prepared = false;
        long start = System.nanoTime();
        double now = this.preparedNow;
        PlayerTrail p = this.self;
        Textures.ensureLoaded();
        RenderState.begin();
        try {
            for (int k = 0; k < this.runningCount; ++k) {
                if (this.running[k].passes() != 0) continue;
                this.running[k].update(this.frame);
                if (!this.selfHidden) {
                    this.draw(this.frame, p, this.running[k], now, this.calmNow);
                }
                for (int i = 0; i < this.otherCount; ++i) {
                    this.draw(this.frame, this.others[i], this.running[k], now, this.calmNow);
                }
                this.running[k].renderPieces(this.frame);
                RenderState.additive();
            }
            this.extraPieces.update(this.frame.dt);
            this.renderExtras(this.frame);
        }
        finally {
            RenderState.end();
        }
        float ms = this.preparedMillis + (float)(System.nanoTime() - start) / 1000000.0f + passMillis;
        this.renderMillis = this.renderMillis == 0.0f ? ms : this.renderMillis + (ms - this.renderMillis) * 0.05f;
    }

    private PlayerTrail other(int entityId, double now) {
        for (int i = 0; i < this.otherCount; ++i) {
            if (this.others[i].entityId != entityId) continue;
            return this.others[i];
        }
        if (this.otherCount == this.others.length) {
            int weakest = 0;
            for (int i = 1; i < this.otherCount; ++i) {
                if (!(this.others[i].shown < this.others[weakest].shown)) continue;
                weakest = i;
            }
            this.others[weakest] = this.others[--this.otherCount];
        }
        PlayerTrail o = new PlayerTrail(entityId, false);
        o.lastSeen = now;
        this.others[this.otherCount++] = o;
        return o;
    }

    private void pickOthers(Minecraft mc, EntityPlayerSP me, ShowFor showing, double now) {
        EntityOtherPlayerMP dummy;
        this.pickedCount = 0;
        Object object = dummy = now < this.testUntil ? TestDummy.get() : null;
        if (showing == ShowFor.ONLY_ME && dummy == null) {
            return;
        }
        int slots = Math.min(this.picked.length, this.maxPlayers.getInt() - (showing != ShowFor.OTHERS ? 1 : 0));
        if (dummy != null) {
            this.picked[0] = dummy;
            this.pickedDistance[0] = dummy.func_70068_e((Entity)me);
            this.pickedCount = 1;
            slots = Math.max(1, slots);
            if (showing == ShowFor.ONLY_ME) {
                return;
            }
        }
        double max = this.maxDistance.getFloat();
        double maxSq = max * max;
        boolean skip = this.skipTeammates.get();
        List players = mc.field_71441_e.field_73010_i;
        for (int i = 0; i < players.size(); ++i) {
            int last;
            int at;
            double d;
            EntityPlayer e = (EntityPlayer)players.get(i);
            if (e == me || e == dummy || PlayerFilter.isNpc(e) || (d = e.func_70068_e((Entity)me)) > maxSq || skip && PlayerFilter.isTeammate(mc, e)) continue;
            for (at = this.pickedCount; at > 0 && this.pickedDistance[at - 1] > d && this.picked[at - 1] != dummy; --at) {
            }
            if (at >= slots) continue;
            for (int j = last = Math.min(this.pickedCount, slots - 1); j > at; --j) {
                this.picked[j] = this.picked[j - 1];
                this.pickedDistance[j] = this.pickedDistance[j - 1];
            }
            this.picked[at] = e;
            this.pickedDistance[at] = d;
            this.pickedCount = Math.min(slots, this.pickedCount + 1);
        }
    }

    private boolean inSight(Minecraft mc, EntityPlayer e, PlayerTrail o, double now) {
        if (!this.fairPlay.get()) {
            o.lastSeen = now;
            return true;
        }
        if (Double.isNaN(o.lastSeen)) {
            o.lastSeen = now;
        }
        if (now >= o.lookAgain) {
            o.lookAgain = now + 0.25 + (double)(o.entityId & 7) * 0.003;
            Vec3 eye = new Vec3(this.frame.eyeX, this.frame.eyeY, this.frame.eyeZ);
            if (TrailsModule.clear((World)mc.field_71441_e, eye, e.field_70165_t, e.field_70163_u + (double)e.func_70047_e(), e.field_70161_v) || TrailsModule.clear((World)mc.field_71441_e, eye, e.field_70165_t, e.field_70163_u + 0.1, e.field_70161_v)) {
                o.lastSeen = now;
            }
        }
        return now - o.lastSeen <= 0.5;
    }

    private static boolean clear(World w, Vec3 from, double x, double y, double z) {
        MovingObjectPosition hit = w.func_147447_a(from, new Vec3(x, y, z), false, true, false);
        return hit == null || hit.field_72313_a != MovingObjectPosition.MovingObjectType.BLOCK;
    }

    private void collectRunning() {
        this.runningCount = this.runningStyles(this.running);
    }

    private boolean isRunning(TrailStyleBase s) {
        for (int k = 0; k < this.runningCount; ++k) {
            if (this.running[k] != s) continue;
            return true;
        }
        return false;
    }

    public int runningStyles(TrailStyleBase[] out) {
        int n = 0;
        if (this.combine.get()) {
            for (TrailStyleBase s : this.styles) {
                if (!s.on.get() || n >= 3) continue;
                out[n++] = s;
            }
        }
        if (n == 0) {
            out[n++] = this.getSelectedStyle();
        }
        return n;
    }

    public int runningCount() {
        return this.runningCount;
    }

    public TrailStyleBase running(int k) {
        return this.running[k];
    }

    private boolean hasSomething() {
        if (this.extraPieces.size() > 0 || this.ringCount > 0) {
            return true;
        }
        for (int k = 0; k < this.runningCount; ++k) {
            TrailStyleBase st = this.running[k];
            if (st.pieceCount(this.frame) > 0 || TrailsModule.hasPath(this.self, st)) {
                return true;
            }
            for (int i = 0; i < this.otherCount; ++i) {
                if (!TrailsModule.hasPath(this.others[i], st)) continue;
                return true;
            }
        }
        return false;
    }

    private static boolean hasPath(PlayerTrail p, TrailStyleBase st) {
        if (p == null) {
            return false;
        }
        TrailAnchor a = st.anchor();
        for (int side = 0; side < a.sides(); ++side) {
            PathRecorder r = p.paths[a.ordinal()][side];
            if (r == null || r.count() <= 0) continue;
            return true;
        }
        return false;
    }

    private void setUpFrame(Minecraft mc, float partialTicks, double now, float dt) {
        TrailFrame f = this.frame;
        f.cam.captureWorld();
        Vfx.setCamera(f.cam);
        f.viewX = mc.func_175598_ae().field_78730_l;
        f.viewY = mc.func_175598_ae().field_78731_m;
        f.viewZ = mc.func_175598_ae().field_78728_n;
        f.eyeX = f.viewX + f.cam.posX;
        f.eyeY = f.viewY + f.cam.posY;
        f.eyeZ = f.viewZ + f.cam.posZ;
        f.partialTicks = partialTicks;
        f.dt = dt;
        f.now = now;
        f.colorTime = ColorSetting.clock();
        f.preview = false;
        f.world = mc.field_71441_e;
        f.nearOuter = this.nearFade.getFloat();
        f.nearInner = f.nearOuter * 0.4f;
        f.fog = true;
        f.lit = this.lighting.get() == Lighting.LIT;
        f.updateLight();
        double scale = f.cam.projectionScaleY > 0.0 ? f.cam.projectionScaleY : 1.0 / Math.tan(Math.toRadians(35.0));
        f.pixelsPerBlock = (float)((double)mc.field_71440_d * scale * 0.5);
    }

    private void update(PlayerTrail p, EntityPlayer e, float partialTicks, double now, float dt, boolean allowed, float fadeTime) {
        p.pose.from((EntityLivingBase)e, partialTicks, !p.self);
        p.entity = e;
        if (e instanceof AbstractClientPlayer) {
            AbstractClientPlayer a = (AbstractClientPlayer)e;
            p.skin = a.func_110306_p();
            p.slim = "slim".equals(a.func_175154_l());
        }
        boolean canShow = allowed && !e.field_70128_L && e.func_110143_aJ() > 0.0f && !e.func_82150_aj() && !e.func_175149_v();
        p.fadeTime = fadeTime;
        double tx = e.field_70165_t - e.field_70142_S;
        double ty = e.field_70163_u - e.field_70137_T;
        double tz = e.field_70161_v - e.field_70136_U;
        double horizontal = Math.sqrt(tx * tx + tz * tz);
        double perTick = Math.sqrt(horizontal * horizontal + ty * ty);
        boolean teleport = perTick > 4.0 || !p.self && horizontal > 2.0;
        boolean flying = p.self && e.field_71075_bZ.field_75100_b;
        int state = (e.field_70122_E ? 1 : 0) | (e.func_70051_ag() ? 2 : 0) | (e.func_70093_af() ? 4 : 0) | (e.func_70090_H() ? 8 : 0) | (flying ? 16 : 0) | (e.func_70115_ae() ? 32 : 0);
        this.advance(p, canShow, perTick, teleport, state, now, dt, this.running, this.runningCount, this.updates);
        this.extras(p, canShow, now, dt);
    }

    private void extras(PlayerTrail p, boolean canShow, double now, float dt) {
        boolean may;
        boolean sprinting = (p.state & 2) != 0;
        boolean bl = may = canShow && (!p.self || this.firstPerson.get() || !this.firstPersonView()) && !this.piecesFull(this.frame);
        if (this.sprintBurst.get() && may && sprinting && !p.wasSprinting && now - p.burstAt >= 1.0) {
            p.burstAt = now;
            this.burst(p);
        }
        p.wasSprinting = sprinting;
        if (this.bubbles.get() && may && (p.state & 8) != 0) {
            this.bubbles(p, dt);
        } else {
            p.bubblesDue = 0.0f;
        }
    }

    private boolean firstPersonView() {
        Minecraft mc = Minecraft.func_71410_x();
        return mc.field_71474_y.field_74320_O == 0 && mc.func_175606_aa() == mc.field_71439_g;
    }

    private int extrasColor(PlayerTrail p) {
        TrailStyleBase st = this.running[0];
        st.tint = p.teamColor;
        st.light = this.frame.lit ? p.light : 1.0f;
        int c = st.colorAt(0.0f, 0.0f, p.speed, this.frame.colorTime, 0.0f);
        st.tint = 0;
        st.light = 1.0f;
        return c;
    }

    private void burst(PlayerTrail p) {
        int n;
        int i;
        int c = this.extrasColor(p);
        double x = p.pose.x;
        double y = p.pose.y;
        double z = p.pose.z;
        Rng rng = this.extraRng;
        rng.seed(p.entityId * 31 + (int)(this.frame.now * 997.0));
        for (i = 0; i < 9; ++i) {
            double a = (double)i * Math.PI * 2.0 / 9.0 + (double)rng.next() * 0.5;
            float sp = 0.9f + rng.next() * 0.6f;
            float cos = (float)Math.cos(a);
            float sin = (float)Math.sin(a);
            this.extraPieces.spawn(8, x + (double)cos * 0.2, y + 0.08, z + (double)sin * 0.2, cos * sp, 0.2f + rng.next() * 0.3f, sin * sp, 0.5f + rng.next() * 0.25f, 0.26f + rng.next() * 0.14f).drag(3.0f).end(0.55f).color(ColorUtil.lerp(c, -1, 0.5f)).alpha(0.55f * p.shown * this.calmNow);
        }
        if (this.ringCount < 32) {
            int n2 = this.ringCount;
            n = n2;
            this.ringCount = n2 + 1;
        } else {
            n = this.oldestRing();
        }
        i = n;
        this.ringX[i] = x;
        this.ringY[i] = y + 0.03;
        this.ringZ[i] = z;
        this.ringAge[i] = 0.0f;
        this.ringColor[i] = c;
    }

    private int oldestRing() {
        int oldest = 0;
        for (int i = 1; i < this.ringCount; ++i) {
            if (!(this.ringAge[i] > this.ringAge[oldest])) continue;
            oldest = i;
        }
        return oldest;
    }

    private void bubbles(PlayerTrail p, float dt) {
        double height;
        World w = this.frame.world;
        if (w == null || this.runningCount == 0) {
            return;
        }
        this.running[0].anchor().place(p.pose, 0, this.point);
        if (!TrailsModule.water(w, this.point[0], this.point[1], this.point[2])) {
            p.bubblesDue = 0.0f;
            return;
        }
        p.bubblesDue = p.bubblesDue + dt * (p.moveSpeed > 0.5f ? 9.0f : 3.5f);
        if (p.bubblesDue < 1.0f) {
            return;
        }
        int c = ColorUtil.lerp(this.extrasColor(p), -1, 0.65f);
        double top = Math.floor(this.point[1]) + 1.0;
        for (int k = 0; k < 8 && TrailsModule.water(w, this.point[0], top + 0.5, this.point[2]); ++k) {
            top += 1.0;
        }
        if (p.self && this.firstPersonView()) {
            top = Math.min(top, this.frame.eyeY - 0.4);
        }
        if ((height = top - 0.1 - this.point[1]) < 0.2) {
            p.bubblesDue = 0.0f;
            return;
        }
        Rng rng = this.extraRng;
        while (p.bubblesDue >= 1.0f) {
            p.bubblesDue -= 1.0f;
            rng.seed(p.entityId * 17 + (int)(this.frame.now * 3001.0) + (int)(p.bubblesDue * 1000.0f));
            float rise = 0.9f + rng.next() * 0.4f;
            this.extraPieces.spawn(6, this.point[0] + (double)rng.signed() * 0.15, this.point[1], this.point[2] + (double)rng.signed() * 0.15, rng.signed() * 0.15f, rise, rng.signed() * 0.15f, (float)Math.min(2.0, height / (double)rise), 0.05f + rng.next() * 0.05f).color(c).alpha(0.8f * p.shown * this.calmNow);
        }
    }

    private static boolean water(World w, double x, double y, double z) {
        return w.func_180495_p(new BlockPos(x, y, z)).func_177230_c().func_149688_o() == Material.field_151586_h;
    }

    private void renderExtras(TrailFrame f) {
        if (this.ringCount > 0) {
            RenderState.additive();
            int i = 0;
            while (i < this.ringCount) {
                int n = i;
                this.ringAge[n] = this.ringAge[n] + f.dt;
                float t = this.ringAge[i] / 0.45f;
                if (t >= 1.0f) {
                    int last = --this.ringCount;
                    this.ringX[i] = this.ringX[last];
                    this.ringY[i] = this.ringY[last];
                    this.ringZ[i] = this.ringZ[last];
                    this.ringAge[i] = this.ringAge[last];
                    this.ringColor[i] = this.ringColor[last];
                    continue;
                }
                double r = 0.15 + 1.0 * (double)Easing.outCubic(t);
                float a = (1.0f - t) * (1.0f - t) * f.fog(this.ringX[i], this.ringY[i], this.ringZ[i]) * this.calmNow;
                double x = this.ringX[i] - f.viewX;
                double y = this.ringY[i] - f.viewY;
                double z = this.ringZ[i] - f.viewZ;
                Vfx.flatRing(Textures.LINE_GLOW, x, y, z, r, 0.08 + 0.06 * (1.0 - (double)t), 40, ColorUtil.mulAlpha(this.ringColor[i], a * 0.8f));
                Vfx.flatRing(Textures.LINE_CORE, x, y + 0.002, z, r, 0.025, 40, ColorUtil.mulAlpha(ColorUtil.core(this.ringColor[i]), a * 0.6f));
                ++i;
            }
        }
        if (this.extraPieces.size() > 0) {
            this.extraPieces.render(f.viewX, f.viewY, f.viewZ);
        }
    }

    void advance(PlayerTrail p, boolean canShow, double perTick, boolean teleport, int state, double now, float dt, TrailStyleBase[] styles, int count, long update) {
        int k;
        boolean sneaking;
        if (canShow && !p.canShow) {
            for (PlayerTrail.StyleState s : p.styles) {
                if (s == null) continue;
                s.since = now;
                s.frozenAt = Double.NaN;
                s.ghostUntil = Double.NaN;
            }
            p.shown = 1.0f;
        }
        p.canShow = canShow;
        if (!canShow) {
            p.shown = Math.max(0.0f, p.shown - dt / Math.max(0.05f, p.fadeTime));
        }
        if (p.hasLast && !teleport) {
            double dx = p.pose.x - p.lastX;
            double dy = p.pose.y - p.lastY;
            double dz = p.pose.z - p.lastZ;
            double jump = Math.sqrt(dx * dx + dy * dy + dz * dz);
            teleport = jump > Math.max(4.0, (double)(Math.max(p.speed, (float)perTick * 20.0f) * dt) * 3.0 + 1.0);
        }
        p.lastX = p.pose.x;
        p.lastY = p.pose.y;
        p.lastZ = p.pose.z;
        p.hasLast = true;
        if (!teleport) {
            float tickSpeed = (float)perTick * 20.0f;
            p.speed += (tickSpeed - p.speed) * (1.0f - (float)Math.exp(-dt / 0.25f));
            p.moveSpeed += (tickSpeed - p.moveSpeed) * (1.0f - (float)Math.exp(-dt / 0.06f));
        }
        p.state = state;
        boolean bl = sneaking = (state & 4) != 0;
        boolean allowed = (state & 0x20) != 0 ? this.moveRiding.get() : ((state & 0x10) != 0 ? this.moveFlying.get() : ((state & 8) != 0 ? this.moveSwimming.get() : (sneaking ? this.moveSneaking.get() : ((state & 1) == 0 ? this.moveAir.get() : ((state & 2) != 0 ? this.moveSprinting.get() : this.moveWalking.get())))));
        float on = Math.max(0.25f, this.minSpeed.getFloat());
        float off = on - Math.min(0.25f, on * 0.1f);
        boolean fastEnough = p.growing ? p.moveSpeed >= off : p.moveSpeed >= on;
        p.growing = canShow && allowed && fastEnough && !teleport;
        p.sneak = TrailsModule.approach(p.sneak, sneaking && this.moveSneaking.get() ? 1.0f : 0.0f, dt / 0.15f);
        double spacing = this.sampleSpacing.getFloat();
        int fedNow = 0;
        for (k = 0; k < count; ++k) {
            TrailAnchor a = styles[k].anchor();
            if ((fedNow & 1 << a.ordinal()) != 0) continue;
            fedNow |= 1 << a.ordinal();
            float maxAge = 0.0f;
            float maxLength = 0.0f;
            for (int j = 0; j < count; ++j) {
                TrailStyleBase st = styles[j];
                if (st.anchor() != a) continue;
                maxAge = Math.max(maxAge, st.length.getFloat() * (st.whenStop != null && st.whenStop.get() == TrailStyleBase.WhenStop.FREEZE ? 3.6f : 2.6f) + 0.5f);
                maxLength = Math.max(maxLength, (st.maxLength != null ? st.maxLength.getFloat() : 64.0f) + 1.0f);
            }
            for (int side = 0; side < a.sides(); ++side) {
                a.place(p.pose, side, this.point);
                PathRecorder r = p.path(a, side);
                if (p.fed[a.ordinal()] != update - 1L) {
                    r.breakRun();
                }
                if (teleport) {
                    r.breakRun();
                } else if (p.growing) {
                    r.feed(this.point[0], this.point[1], this.point[2], now, p.speed, p.pose.bodyYaw, state, spacing, true);
                } else if (r.attached()) {
                    r.finish(this.point[0], this.point[1], this.point[2], now, p.speed, p.pose.bodyYaw, state);
                }
                r.expire(now, maxAge, maxLength, r.sinceLast(this.point[0], this.point[1], this.point[2]));
            }
            p.fed[a.ordinal()] = update;
        }
        for (k = 0; k < count; ++k) {
            this.whenStopped(p, p.style(styles[k].getType()), styles[k], now, dt);
        }
    }

    private void whenStopped(PlayerTrail p, PlayerTrail.StyleState s, TrailStyleBase st, double now, float dt) {
        float length = st.length.getFloat();
        boolean grow = p.growing;
        float f = s.head = grow ? Math.min(1.0f, s.head + dt / 0.15f) : Math.max(0.0f, s.head - dt / 0.4f);
        if (st.whenStop == null) {
            s.grew = grow;
            s.alpha = 1.0f;
            if (grow) {
                s.maxAge = st.lengthNow(p.speed);
            }
            return;
        }
        TrailStyleBase.WhenStop mode = st.whenStop.get();
        if (s.hasGhost()) {
            s.ghostAlpha = Double.isNaN(s.ghostFrozenAt) ? (s.ghostAlpha -= dt / 0.4f) : st.fade((float)((now - s.ghostFrozenAt) / (double)Math.max(0.05f, length)));
            if (s.ghostAlpha <= 0.0f) {
                s.ghostUntil = Double.NaN;
            }
        }
        boolean started = grow && !s.grew;
        s.grew = grow;
        if (grow) {
            if (started) {
                boolean left;
                boolean bl = left = s.alpha > 0.01f && s.retract <= 0.0f && s.since < now;
                if (left && mode != TrailStyleBase.WhenStop.RETRACT) {
                    s.ghostSince = s.since;
                    s.ghostUntil = now;
                    s.ghostAlpha = s.alpha;
                    s.ghostFrozenAt = mode == TrailStyleBase.WhenStop.FREEZE ? s.frozenAt : Double.NaN;
                    s.ghostMaxAge = s.maxAge;
                }
                s.since = now;
                s.alpha = 1.0f;
                s.retract = 0.0f;
                s.frozenAt = Double.NaN;
            }
            s.maxAge = st.lengthNow(p.speed);
        } else {
            switch (mode) {
                case FADE: {
                    s.alpha = Math.max(0.0f, s.alpha - dt / 0.4f);
                    break;
                }
                case RETRACT: {
                    if (s.retract <= 0.0f) {
                        s.retractFrom = Math.max(s.length[0], s.length[1]);
                    }
                    s.retract = Math.min(1.0f, s.retract + dt / 0.5f);
                    if (!(s.retract >= 1.0f)) break;
                    s.alpha = 0.0f;
                    break;
                }
                default: {
                    if (Double.isNaN(s.frozenAt)) {
                        s.frozenAt = now;
                    }
                    s.alpha = st.fade((float)((now - s.frozenAt) / (double)Math.max(0.05f, length)));
                }
            }
            if (s.alpha <= 0.0f) {
                s.since = now;
            }
        }
        if (p.shown <= 0.0f) {
            s.since = now;
            s.ghostUntil = Double.NaN;
        }
    }

    void draw(TrailFrame f, PlayerTrail p, TrailStyleBase st, double now, float strength) {
        float cap;
        TrailAnchor a = st.anchor();
        PlayerTrail.StyleState s = p.style(st.getType());
        float common = p.shown * strength * (1.0f - this.sneakDim.getFloat() / 100.0f * p.sneak);
        if (common <= 0.002f) {
            return;
        }
        float smoothing = st.smoothing != null ? st.smoothing.getFloat() / 100.0f : 0.0f;
        int detail = Math.max(0, this.curveDetail.get().ordinal() - (p.reduced ? 1 : 0));
        float maxAlong = cap = st.maxLength != null ? st.maxLength.getFloat() : Float.MAX_VALUE;
        if (s.retract > 0.0f) {
            maxAlong = Math.min(maxAlong, s.retractFrom * (1.0f - Easing.inOutSine(s.retract)));
        }
        double clock = Double.isNaN(s.frozenAt) ? now : s.frozenAt;
        float alpha = s.alpha * common;
        TrailPassItem kept = this.shapeItem;
        boolean reuse = false;
        if (kept != null) {
            boolean bl = reuse = kept.shapesFrame == this.frameNumber && kept.shapesTrail == p && kept.shapesStyle == st;
            if (!reuse) {
                kept.shapesFrame = this.frameNumber;
                kept.shapesTrail = p;
                kept.shapesStyle = st;
                Arrays.fill(kept.shapeKept, false);
            }
        }
        for (int side = 0; side < a.sides(); ++side) {
            boolean attached;
            PathRecorder r = p.paths[a.ordinal()][side];
            if (r == null || r.count() == 0) continue;
            a.place(p.pose, side, this.point);
            if (st.whenStop == null) {
                boolean bl = attached = r.attached() && p.growing;
                if (!(alpha > 0.002f) || !attached && !(s.head > 0.004f)) continue;
                this.shape.runs = 0;
                this.shape.length = 0.0f;
                this.drawSide(f, p, st, s, r, side, attached, false, alpha, s.maxAge);
                continue;
            }
            if (s.hasGhost() && s.ghostAlpha * common > 0.002f) {
                int slot = side * 2 + 1;
                if (reuse && kept.shapeKept[slot]) {
                    this.shape.restore(kept.shapes[slot]);
                } else {
                    double ghostClock = Double.isNaN(s.ghostFrozenAt) ? now : s.ghostFrozenAt;
                    this.shape.build(r, this.point[0], this.point[1], this.point[2], false, p.speed, ghostClock, s.ghostSince, s.ghostUntil, s.ghostMaxAge, cap, smoothing, detail, f.eyeX, f.eyeY, f.eyeZ);
                    this.keep(kept, slot);
                }
                if (this.shape.runs > 0) {
                    this.drawSide(f, p, st, s, r, side, false, true, s.ghostAlpha * common, s.ghostMaxAge);
                }
            }
            if (alpha <= 0.002f && s.head <= 0.004f) continue;
            attached = r.attached() && p.growing;
            int slot = side * 2;
            if (reuse && kept.shapeKept[slot]) {
                this.shape.restore(kept.shapes[slot]);
            } else {
                this.shape.build(r, this.point[0], this.point[1], this.point[2], attached, p.speed, clock, s.since, Double.POSITIVE_INFINITY, s.maxAge, maxAlong, smoothing, detail, f.eyeX, f.eyeY, f.eyeZ);
                this.keep(kept, slot);
            }
            s.length[side] = this.shape.length;
            if (this.shape.runs <= 0 && !(s.head > 0.004f)) continue;
            this.drawSide(f, p, st, s, r, side, attached, false, alpha, s.maxAge);
        }
    }

    private void keep(TrailPassItem kept, int slot) {
        if (kept == null) {
            return;
        }
        if (kept.shapes[slot] == null) {
            kept.shapes[slot] = new TrailShape.Saved();
        }
        this.shape.save(kept.shapes[slot]);
        kept.shapeKept[slot] = true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawInPass(TrailFrame f, PlayerTrail trail, TrailStyleBase st, double clock, FxPass pass) {
        FxPass before = this.drawingPass;
        this.drawingPass = pass;
        try {
            if (trail == null) {
                st.piecesState();
                st.renderPiecesPass(f, pass);
            } else {
                this.draw(f, trail, st, clock, 1.0f);
            }
        }
        finally {
            this.drawingPass = before;
        }
    }

    private void drawSide(TrailFrame f, PlayerTrail p, TrailStyleBase st, PlayerTrail.StyleState s, PathRecorder r, int side, boolean attached, boolean ghost, float alpha, float maxAge) {
        boolean firstDraw;
        p.shape = this.shape;
        p.path = r;
        p.side = side;
        p.headX = this.point[0];
        p.headY = this.point[1];
        p.headZ = this.point[2];
        p.attached = attached;
        p.ghost = ghost;
        p.alpha = alpha;
        p.widthScale = 1.0f - 0.5f * this.sneakDim.getFloat() / 100.0f * p.sneak;
        p.maxAge = maxAge;
        p.style = s;
        st.tint = p.teamColor;
        st.light = f.lit ? p.light : 1.0f;
        st.matLight = f.preview ? 1.0f : p.matLight;
        st.night = f.preview ? this.worldLight.previewNight() : p.night;
        boolean bl = firstDraw = this.drawingPass == null || (st.passes() & this.drawingPass.bit() - 1) == 0;
        if (!f.preview && p.self && firstDraw) {
            this.measure(this.shape);
            if (attached && this.shape.runs > 0) {
                int last = this.shape.runEnd[this.shape.runs - 1] - 1;
                double gx = this.shape.x[last] - this.point[0];
                double gy = this.shape.y[last] - this.point[1];
                double gz = this.shape.z[last] - this.point[2];
                this.headGap = Math.max(this.headGap, (float)Math.sqrt(gx * gx + gy * gy + gz * gz));
            }
        }
        if (this.drawingPass != null) {
            st.renderPass(p, f, this.drawingPass);
        } else {
            st.render(p, f);
        }
    }

    private void measure(TrailShape s) {
        for (int k = 0; k < s.runs; ++k) {
            this.drawnPoints += s.runEnd[k] - s.runStart[k];
            for (int i = s.runStart[k]; i < s.runEnd[k]; ++i) {
                double dz;
                double dy;
                double dx;
                float d;
                this.lowest = Math.min(this.lowest, s.y[i]);
                this.highest = Math.max(this.highest, s.y[i]);
                if (i <= s.runStart[k] || !((d = (float)Math.sqrt((dx = s.x[i] - s.x[i - 1]) * dx + (dy = s.y[i] - s.y[i - 1]) * dy + (dz = s.z[i] - s.z[i - 1]) * dz)) > this.longestSegment)) continue;
                this.longestSegment = d;
                this.longestWhere[0] = k;
                this.longestWhere[1] = s.runs;
                this.longestWhere[2] = i - s.runStart[k];
                this.longestWhere[3] = s.runEnd[k] - s.runStart[k];
                this.longestWhere[4] = s.along[i];
                this.longestWhere[5] = s.age[i];
                this.longestWhere[6] = s.age[i - 1];
            }
        }
    }

    private static float approach(float v, float target, float step) {
        if (v < target) {
            return Math.min(target, v + step);
        }
        return Math.max(target, v - step);
    }

    public boolean piecesFull(TrailFrame f) {
        return f.preview ? f.allPieces() >= Math.max(60, this.pieceCap.getInt() / 10) : f.allPieces() + this.extraPieces.size() >= this.pieceCap.getInt();
    }

    public int piecesForTest(TrailStyle type) {
        return this.styles[type.ordinal()].pieceCount(this.frame);
    }

    public TrailFrame worldFrameForTest() {
        return this.frame;
    }

    @Override
    public void onWorldChange() {
        this.clearAll();
        for (TrailStyleBase st : this.styles) {
            st.passFailed = false;
        }
    }

    @Override
    protected void onDisable() {
        this.clearAll();
    }

    private void clearAll() {
        this.self = null;
        Arrays.fill(this.others, null);
        this.otherCount = 0;
        this.frame.clearPieces(null);
        this.extraPieces.clear();
        this.ringCount = 0;
        this.calmNow = 1.0f;
        this.testUntil = Double.NEGATIVE_INFINITY;
    }

    @Override
    public boolean hasTestAction() {
        return true;
    }

    @Override
    public String getTestTooltip() {
        String why = this.testUnavailable();
        return why != null ? why : "Closes the menu, then your test dummy runs a circle around you for 5 seconds with the styles that run (shown whatever Show For says)";
    }

    @Override
    public String testUnavailable() {
        Minecraft mc = Minecraft.func_71410_x();
        return mc.field_71441_e != null && !mc.func_71356_B() ? "Singleplayer only: the test dummy exists only on your screen" : null;
    }

    @Override
    public void runTest() {
        this.testAt = ClientClock.millis() + 250L;
    }

    private void startTestRun(Minecraft mc, double now) {
        if (this.testAt == 0L || ClientClock.millis() < this.testAt || mc.field_71462_r != null) {
            return;
        }
        this.testAt = 0L;
        if (TestDummy.runAround(mc, 5000L, false)) {
            this.testUntil = now + 5.0 + 1.5;
        }
    }

    public PlayerTrail selfForTest() {
        return this.self;
    }

    public float selfShownForTest() {
        return this.self == null ? 0.0f : this.self.shown;
    }

    public float selfLightForTest() {
        return this.self == null ? 1.0f : this.self.light;
    }

    public String extrasForTest() {
        return this.extraPieces.size() + " pieces, " + this.ringCount + " ring(s)";
    }

    public void openSwingTrailsForTest() {
        this.openSwingTrails();
    }

    public PlayerTrail otherForTest(int entityId) {
        for (int i = 0; i < this.otherCount; ++i) {
            if (this.others[i].entityId != entityId) continue;
            return this.others[i];
        }
        return null;
    }

    public String othersForTest() {
        return this.otherCount + " followed, " + this.pickedCount + " picked";
    }

    public String otherStateForTest(int entityId) {
        PlayerTrail o = this.otherForTest(entityId);
        if (o == null) {
            return "no trail";
        }
        return (o.pickedFrame == this.frames ? "picked" : "not picked") + ", " + (o.canShow ? "may show" : "may not show") + ", strength " + String.format(Locale.ROOT, "%.2f", Float.valueOf(o.shown)) + ", growing " + o.growing + ", reduced " + o.reduced + ", team color " + (o.teamColor == 0 ? "none" : String.format("#%06X", o.teamColor & 0xFFFFFF));
    }

    public void previewButtonForTest(boolean move, int i) {
        if (move) {
            this.previews.big().move = TrailPreview.Move.values()[i];
        } else if (i < 3) {
            this.previews.view = TrailPreviews.View.values()[i];
        } else if (i < 5) {
            this.previews.day = i == 4;
            MenuMemory.previewDay(this.getId(), this.previews.day);
        } else {
            this.previews.showOther = !this.previews.showOther;
        }
    }

    public boolean previewDayForTest() {
        return this.previews.day;
    }

    public boolean drawsDarkForTest(TrailStyle type) {
        return this.drawsDark(this.getStyle(type));
    }

    public float previewMillisForTest() {
        return this.previews.drawMillisForTest();
    }

    public int cardSamplesForTest(TrailStyle type) {
        TrailPreview sc = this.previews.cardForTest(type);
        if (sc == null) {
            return 0;
        }
        PathRecorder r = sc.trail.paths[this.getStyle(type).anchor().ordinal()][0];
        return r == null ? 0 : r.count();
    }

    public float renderMillisForTest() {
        return this.renderMillis;
    }

    public int drawnPointsForTest() {
        return this.drawnPoints;
    }

    public float longestSegmentForTest() {
        return this.longestSegment;
    }

    public String longestWhereForTest() {
        float[] w = this.longestWhere;
        return String.format(Locale.ROOT, "run %d of %d, point %d of %d, %.2f blocks from the head, ages %.2f and %.2f s", (int)w[0] + 1, (int)w[1], (int)w[2], (int)w[3], Float.valueOf(w[4]), Float.valueOf(w[5]), Float.valueOf(w[6]));
    }

    public float headGapForTest() {
        return this.headGap;
    }

    public float heightForTest() {
        return this.highest >= this.lowest ? (float)(this.highest - this.lowest) : 0.0f;
    }

    public float calmForTest() {
        return this.calmNow;
    }

    public int colorForTest() {
        return ColorUtil.withAlpha(this.getSelectedStyle().color.getDisplayColor(), 255);
    }

    private final class TrailPassItem
    implements PassItem {
        PlayerTrail trail;
        TrailStyleBase style;
        final TrailShape.Saved[] shapes = new TrailShape.Saved[4];
        final boolean[] shapeKept = new boolean[4];
        PlayerTrail shapesTrail;
        TrailStyleBase shapesStyle;
        long shapesFrame = -1L;

        private TrailPassItem() {
        }

        @Override
        public int passes() {
            return this.style.passes();
        }

        @Override
        public void drawPass(FxPass pass) {
            TrailsModule.this.drawingPass = pass;
            TrailsModule.this.shapeItem = Integer.bitCount(this.style.passes()) > 1 ? this : null;
            try {
                if (this.trail == null) {
                    this.style.piecesState();
                    this.style.renderPiecesPass(TrailsModule.this.frame, pass);
                } else {
                    TrailsModule.this.draw(TrailsModule.this.frame, this.trail, this.style, TrailsModule.this.preparedNow, TrailsModule.this.calmNow);
                }
            }
            finally {
                TrailsModule.this.drawingPass = null;
                TrailsModule.this.shapeItem = null;
            }
        }

        @Override
        public void passFailed() {
            this.style.passFailed = true;
        }

        @Override
        public double passDistanceSq() {
            if (this.trail == null) {
                return 0.0;
            }
            double dx = this.trail.pose.x - ((TrailsModule)TrailsModule.this).frame.eyeX;
            double dy = this.trail.pose.y + 0.9 - ((TrailsModule)TrailsModule.this).frame.eyeY;
            double dz = this.trail.pose.z - ((TrailsModule)TrailsModule.this).frame.eyeZ;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    public static enum Lighting implements Displayable
    {
        EMISSIVE("Emissive", "Trails glow the same everywhere"),
        LIT("Lit by the world", "Trails are darker in dark places, like the blocks around them");

        private final String name;
        private final String description;

        private Lighting(String name, String description) {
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

    public static enum Detail implements Displayable
    {
        FULL("Full", "Every trail in full detail"),
        REDUCED_FAR("Reduced beyond 16 blocks", "Far trails get fewer curve pieces, half the pieces and no distortion; Afterimage and Speed Lines are off there"),
        ALWAYS("Always reduced", "Other players' trails are always drawn with less");

        private final String name;
        private final String description;

        private Detail(String name, String description) {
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

    public static enum OtherColor implements Displayable
    {
        SAME("Same as mine", "Other players' trails look like yours"),
        TEAM("Team color", "Each player's trail takes their scoreboard team's color (yours when they have none)");

        private final String name;
        private final String description;

        private OtherColor(String name, String description) {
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

    public static enum ShowFor implements Displayable
    {
        ONLY_ME("Only me", "Only your own trail"),
        ALL("All players", "Yours and the players' around you"),
        OTHERS("Only others", "The players' around you, not yours");

        private final String name;
        private final String description;

        private ShowFor(String name, String description) {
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

    public static enum CurveDetail implements Displayable
    {
        LOW("Low", "Fewest pieces per curve"),
        MEDIUM("Medium", "Smooth curves"),
        HIGH("High", "The smoothest curves, up close");

        private final String name;
        private final String description;

        private CurveDetail(String name, String description) {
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


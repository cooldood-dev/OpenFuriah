/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.Gui
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemAxe
 *  net.minecraft.item.ItemBlock
 *  net.minecraft.item.ItemBow
 *  net.minecraft.item.ItemBucketMilk
 *  net.minecraft.item.ItemEgg
 *  net.minecraft.item.ItemEnderEye
 *  net.minecraft.item.ItemEnderPearl
 *  net.minecraft.item.ItemExpBottle
 *  net.minecraft.item.ItemFishingRod
 *  net.minecraft.item.ItemFood
 *  net.minecraft.item.ItemPotion
 *  net.minecraft.item.ItemSnowball
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemSword
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.MovingObjectPosition$MovingObjectType
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 *  org.lwjgl.input.Keyboard
 *  org.lwjgl.input.Mouse
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.HitConfirmer;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.hud.HudGl;
import com.furiah.visuals.hud.ScreenProjection;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.hit.HitMeasurer;
import com.furiah.visuals.module.kill.KillContext;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.UiElement;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.ui.crosshair.CrosshairDef;
import com.furiah.visuals.module.ui.crosshair.CrosshairPreviewWidget;
import com.furiah.visuals.module.ui.crosshair.CrosshairProfiles;
import com.furiah.visuals.module.ui.crosshair.CrosshairProfilesWidget;
import com.furiah.visuals.module.ui.crosshair.CrosshairRenderer;
import com.furiah.visuals.module.ui.crosshair.CrosshairState;
import com.furiah.visuals.module.ui.crosshair.CrosshairStyle;
import com.furiah.visuals.module.ui.crosshair.CrosshairStyleSetting;
import com.furiah.visuals.module.ui.crosshair.HitMarkers;
import com.furiah.visuals.module.ui.crosshair.ShooterColorsWidget;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.WidgetSetting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemBucketMilk;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderEye;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemExpBottle;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class CrosshairElement
extends UiElement {
    static final int MAIN = 0;
    static final int AIMING = 1 + ItemKind.values().length;
    static final int ZOOMED = AIMING + 1;
    static final int COUNT = ZOOMED + 1;
    private static final float MORPH_SECONDS = 0.12f;
    final CrosshairDef[] defs = new CrosshairDef[COUNT];
    CrosshairDef editor;
    private int editing = 0;
    private boolean loadingEditor;
    private DefStore store;
    CrosshairProfiles profiles;
    final HitMarkers markers = new HitMarkers();
    private boolean imageNoticeDue;
    private boolean imageNoticeShown;
    private boolean imageLoadedThisLoad;
    static final String IMAGE_REMOVED = "Custom image crosshairs were removed, so yours is the Classic crosshair now. Your images are still in config/furiahsvisuals/crosshairs.";
    BooleanSetting show;
    final ModeSetting<?>[] uses = new ModeSetting[ItemKind.values().length];
    BooleanSetting aiming;
    ModeSetting<ZoomUse> zoom;
    BooleanSetting hideSprinting;
    BooleanSetting hitMarker;
    BooleanSetting killMarker;
    ModeSetting<HitMarkers.HitStyle> hitStyle;
    ModeSetting<HitMarkers.KillStyle> killStyle;
    ModeSetting<HitMarkers.Position> hitPosition;
    SliderSetting hitSize;
    SliderSetting hitThickness;
    SliderSetting hitDuration;
    SliderSetting killSize;
    SliderSetting killDuration;
    ColorSetting hitColor;
    ColorSetting critColor;
    ColorSetting killColor;
    BooleanSetting rxTarget;
    BooleanSetting rxClick;
    BooleanSetting rxBow;
    BooleanSetting rxMove;
    BooleanSetting rxLow;
    BooleanSetting rxBlock;
    ColorSetting rxTargetPlayer;
    ColorSetting rxTargetMob;
    ColorSetting rxClickColor;
    ColorSetting rxBowColor;
    ColorSetting rxMoveColor;
    ColorSetting rxLowColor;
    ColorSetting rxBlockColor;
    SliderSetting rxTargetStrength;
    SliderSetting rxClickStrength;
    SliderSetting rxBowStrength;
    SliderSetting rxMoveStrength;
    SliderSetting rxLowStrength;
    SliderSetting rxBlockStrength;
    SliderSetting rxLowHearts;
    ModeSetting<ThirdPerson> thirdPerson;
    ModeSetting<F3> f3;
    private final CrosshairState state = new CrosshairState();
    private final CrosshairRenderer.Reactions rx = new CrosshairRenderer.Reactions();
    private CrosshairDef shown;
    private CrosshairDef leaving;
    private boolean shownSet;
    private float morph = 1.0f;
    private long lastFrame;
    private boolean clickWasDown;
    private long bowFullSince;
    private float savedPx;
    private boolean drewThisFrame;
    private final Map<HitConfirmer.Attack, Boolean> crits = new IdentityHashMap<HitConfirmer.Attack, Boolean>();
    private Entity lastHitTarget;
    private long lastHitNanos;
    private String warning;
    int situationForTest = -1;
    boolean zoomForTest;
    private float moveForTest = -1.0f;
    private float clickForTest = -1.0f;
    private float targetForTest = -1.0f;
    private float lowForTest = -1.0f;
    private float blockForTest = -1.0f;
    CrosshairPreviewWidget lastPreview;
    private float morphSlowForTest = 1.0f;
    private float costMs = -1.0f;

    public void morphSlowForTest(float times) {
        this.morphSlowForTest = Math.max(1.0f, times);
    }

    public CrosshairElement(UiModule module, MiniSection section) {
        super(module, section);
        for (int i = 0; i < COUNT; ++i) {
            this.defs[i] = CrosshairDef.stored(i == 0 ? CrosshairDef.Kind.MAIN : (i == AIMING ? CrosshairDef.Kind.AIMING : (i == ZOOMED ? CrosshairDef.Kind.ZOOMED : CrosshairDef.Kind.ITEM)));
        }
    }

    @Override
    public void addSettings() {
        final CrosshairElement self = this;
        String top = this.section.getName();
        this.own(new Row("crosshair.preview", "Preview", "The crosshair live, over a background; the buttons try its reactions and markers.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new CrosshairPreviewWidget(self);
            }
        }).keywords("crosshair", "reticle", "preview", "test", "situation", "editing"), top);
        this.show = (BooleanSetting)this.own(new BooleanSetting("crosshair.show", "Show Crosshair", "Off: no crosshair at all, vanilla's included (hit markers still show).", true).keywords("crosshair", "hide crosshair"), top);
        this.editor = new CrosshairDef(CrosshairDef.Kind.MAIN, "crosshair.", new CrosshairStyleSetting(this));
        List<Setting> edit = this.editor.all();
        for (int i = 0; i < edit.size(); ++i) {
            final int index = i;
            Setting s = edit.get(i);
            ((Setting)s.notSaved()).keywords(CrosshairElement.withCrosshair(s.getKeywords()));
            s.addListener(new Runnable(){

                @Override
                public void run() {
                    CrosshairElement.this.editorChanged(index);
                }
            });
            this.module.addOwned(this.section, s);
            if (s != this.editor.color) continue;
            this.own(((Row)new Row("crosshair.shooterColors", "Shooter Colors", "One click for a classic shooter color.", new Supplier<Widget>(){

                @Override
                public Widget get() {
                    return new ShooterColorsWidget(self);
                }
            }).keywords("green", "yellow", "cyan", "magenta", "red", "white", "hex")).visibleWhen(this.notVanilla()), "Color");
        }
        String sit = "Situational Crosshairs";
        for (final ItemKind k : ItemKind.values()) {
            ModeSetting use;
            this.uses[k.ordinal()] = use = (ModeSetting)this.own(new ModeSetting<Use>("crosshair.use." + k.id, k.title, k.description + ": the main crosshair, one of its own, or none.", Use.class, Use.MAIN).keywords("situational", "per item", "held item"), "Situational Crosshairs");
            use.addListener(new Runnable(){

                @Override
                public void run() {
                    CrosshairElement.this.useChanged(1 + k.ordinal());
                }
            });
        }
        this.aiming = (BooleanSetting)this.own(new BooleanSetting("crosshair.aiming", "Aiming Crosshair", "While you draw a bow: a crosshair of its own (a reticle with the charge ring at first).", true).keywords("bow", "aim", "ads", "aim down sights"), "Situational Crosshairs");
        this.aiming.addListener(new Runnable(){

            @Override
            public void run() {
                CrosshairElement.this.useChanged(AIMING);
            }
        });
        this.zoom = (ModeSetting)this.own(new ModeSetting<ZoomUse>("crosshair.zoom", "While Zoomed", "With OptiFine's zoom or any zoom mod (the view narrower than half of normal).", ZoomUse.class, ZoomUse.OWN).keywords("zoom", "optifine", "sniper", "scope"), "Situational Crosshairs");
        this.zoom.addListener(new Runnable(){

            @Override
            public void run() {
                CrosshairElement.this.useChanged(ZOOMED);
            }
        });
        this.hideSprinting = (BooleanSetting)this.own(new BooleanSetting("crosshair.hideSprinting", "Hide While Sprinting", "No crosshair while you sprint, like many shooters.", false).keywords("sprint", "run"), "Situational Crosshairs");
        String hm = "Hit Markers";
        this.hitMarker = (BooleanSetting)this.own(new BooleanSetting("crosshair.hit", "Hit Marker", "A short mark on each hit the server confirms.", true).keywords("hitmarker", "hit marker", "hit confirm"), "Hit Markers");
        BooleanSupplier hitOn = CrosshairElement.on(this.hitMarker);
        this.hitStyle = (ModeSetting)this.own(new ModeSetting<HitMarkers.HitStyle>("crosshair.hitStyle", "Hit Style", "What a hit marker looks like.", HitMarkers.HitStyle.class, HitMarkers.HitStyle.CLASSIC_X).visibleWhen(hitOn), "Hit Markers");
        this.hitSize = (SliderSetting)this.own(new SliderSetting("crosshair.hitSize", "Hit Size", "How big a hit marker is (pixels at 1080p).", 2.0, 20.0, 6.0, 0.5).unit(" px").visibleWhen(hitOn), "Hit Markers");
        this.hitThickness = (SliderSetting)this.own(new SliderSetting("crosshair.hitThickness", "Hit Thickness", "How thick its lines are.", 0.5, 5.0, 1.5, 0.5).unit(" px").visibleWhen(hitOn), "Hit Markers");
        this.hitColor = (ColorSetting)this.own(new ColorSetting("crosshair.hitColor", "Hit Color", "A normal hit's color.", ColorSetting.Mode.STATIC, -1, -1, 1.0).visibleWhen(hitOn), "Hit Markers");
        this.critColor = (ColorSetting)this.own(((ColorSetting)new ColorSetting("crosshair.critColor", "Crit Color", "A critical hit's color (crits are a bit bigger too).", ColorSetting.Mode.STATIC, -14275, -14275, 1.0).skipSetAll().visibleWhen(hitOn)).keywords("critical", "gold"), "Hit Markers");
        this.hitDuration = (SliderSetting)this.own(((SliderSetting)new SliderSetting("crosshair.hitDuration", "Hit Duration", "How long a hit marker shows; rapid hits refresh it and grow it a little (a combo).", 80.0, 400.0, 150.0, 10.0).unit(" ms").visibleWhen(hitOn)).keywords("combo"), "Hit Markers");
        this.hitPosition = (ModeSetting)this.own(new ModeSetting<HitMarkers.Position>("crosshair.hitPosition", "Hit Position", "Round the crosshair, or where the hit landed on the target.", HitMarkers.Position.class, HitMarkers.Position.ON_CROSSHAIR).visibleWhen(hitOn), "Hit Markers");
        this.killMarker = (BooleanSetting)this.own(new BooleanSetting("crosshair.kill", "Kill Marker", "A bigger mark on your kills.", true).keywords("kill marker", "kill confirm", "skull"), "Hit Markers");
        BooleanSupplier killOn = CrosshairElement.on(this.killMarker);
        this.killStyle = (ModeSetting)this.own(new ModeSetting<HitMarkers.KillStyle>("crosshair.killStyle", "Kill Style", "What a kill marker looks like.", HitMarkers.KillStyle.class, HitMarkers.KillStyle.RED_X).visibleWhen(killOn), "Hit Markers");
        this.killSize = (SliderSetting)this.own(new SliderSetting("crosshair.killSize", "Kill Size", "How big a kill marker is (pixels at 1080p).", 3.0, 24.0, 9.0, 0.5).unit(" px").visibleWhen(killOn), "Hit Markers");
        this.killColor = (ColorSetting)this.own(new ColorSetting("crosshair.killColor", "Kill Color", "A kill marker's color.", ColorSetting.Mode.STATIC, -53200, -53200, 1.0).skipSetAll().visibleWhen(killOn), "Hit Markers");
        this.killDuration = (SliderSetting)this.own(new SliderSetting("crosshair.killDuration", "Kill Duration", "How long a kill marker shows.", 150.0, 900.0, 450.0, 10.0).unit(" ms").visibleWhen(killOn), "Hit Markers");
        String re = "Reactions";
        this.rxTarget = (BooleanSetting)this.own(new BooleanSetting("crosshair.rx.target", "On Target", "With a player or mob under it, within reach: its color changes and its shape reacts (the gap closes, brackets snap in, spinners speed up).", true).keywords("target", "enemy", "aim"), "Reactions");
        BooleanSupplier targetOn = CrosshairElement.on(this.rxTarget);
        this.rxTargetPlayer = (ColorSetting)this.own(new ColorSetting("crosshair.rx.targetPlayer", "Player Color", "On a player.", ColorSetting.Mode.STATIC, -50373, -50373, 1.0).skipSetAll().visibleWhen(targetOn), "Reactions");
        this.rxTargetMob = (ColorSetting)this.own(new ColorSetting("crosshair.rx.targetMob", "Mob Color", "On a mob.", ColorSetting.Mode.STATIC, -20165, -20165, 1.0).skipSetAll().visibleWhen(targetOn), "Reactions");
        this.rxTargetStrength = this.own(CrosshairElement.strength("crosshair.rx.targetStrength", targetOn), "Reactions");
        this.rxClick = (BooleanSetting)this.own(new BooleanSetting("crosshair.rx.click", "Click Pulse", "A small pulse on every attack click (Classic uses its Click Error instead).", true).keywords("click", "fire", "attack"), "Reactions");
        BooleanSupplier clickOn = CrosshairElement.on(this.rxClick);
        this.rxClickColor = (ColorSetting)this.own(new ColorSetting("crosshair.rx.clickColor", "Click Color", "The pulse's color.", ColorSetting.Mode.STATIC, -1, -1, 1.0).skipSetAll().visibleWhen(clickOn), "Reactions");
        this.rxClickStrength = this.own(CrosshairElement.strength("crosshair.rx.clickStrength", clickOn), "Reactions");
        this.rxBow = (BooleanSetting)this.own(new BooleanSetting("crosshair.rx.bow", "Bow Charge", "While you draw a bow, a ring fills with the real draw power and flashes when it is full.", true).keywords("bow", "charge", "draw"), "Reactions");
        BooleanSupplier bowOn = CrosshairElement.on(this.rxBow);
        this.rxBowColor = (ColorSetting)this.own(new ColorSetting("crosshair.rx.bowColor", "Charge Color", "The ring's color.", ColorSetting.Mode.STATIC, -1, -1, 1.0).skipSetAll().visibleWhen(bowOn), "Reactions");
        this.rxBowStrength = this.own(CrosshairElement.strength("crosshair.rx.bowStrength", bowOn), "Reactions");
        this.rxMove = (BooleanSetting)this.own(new BooleanSetting("crosshair.rx.move", "Movement Spread", "The gap grows while you move, sprint or jump (Classic uses its Movement Error instead).", false).keywords("dynamic", "spread", "movement"), "Reactions");
        BooleanSupplier moveOn = CrosshairElement.on(this.rxMove);
        this.rxMoveColor = (ColorSetting)this.own(new ColorSetting("crosshair.rx.moveColor", "Spread Color", "A tint while it spreads.", ColorSetting.Mode.STATIC, -1, -1, 1.0).skipSetAll().visibleWhen(moveOn), "Reactions");
        this.rxMoveStrength = this.own(CrosshairElement.strength("crosshair.rx.moveStrength", moveOn), "Reactions");
        this.rxLow = (BooleanSetting)this.own(new BooleanSetting("crosshair.rx.low", "Low Health", "Tints red and pulses at low health.", false).keywords("health", "hearts", "danger"), "Reactions");
        BooleanSupplier lowOn = CrosshairElement.on(this.rxLow);
        this.rxLowHearts = (SliderSetting)this.own(new SliderSetting("crosshair.rx.lowHearts", "At Hearts", "At this many hearts or fewer.", 1.0, 5.0, 3.0, 0.5).unit(" \u2665").visibleWhen(lowOn), "Reactions");
        this.rxLowColor = (ColorSetting)this.own(new ColorSetting("crosshair.rx.lowColor", "Low Health Color", "The tint.", ColorSetting.Mode.STATIC, -57312, -57312, 1.0).skipSetAll().visibleWhen(lowOn), "Reactions");
        this.rxLowStrength = this.own(CrosshairElement.strength("crosshair.rx.lowStrength", lowOn), "Reactions");
        this.rxBlock = (BooleanSetting)this.own(new BooleanSetting("crosshair.rx.block", "Blocking", "A small shield while you block with a sword.", false).keywords("block", "shield", "sword block"), "Reactions");
        BooleanSupplier blockOn = CrosshairElement.on(this.rxBlock);
        this.rxBlockColor = (ColorSetting)this.own(new ColorSetting("crosshair.rx.blockColor", "Shield Color", "The shield's color.", ColorSetting.Mode.STATIC, -7351297, -7351297, 1.0).skipSetAll().visibleWhen(blockOn), "Reactions");
        this.rxBlockStrength = this.own(CrosshairElement.strength("crosshair.rx.blockStrength", blockOn), "Reactions");
        this.profiles = new CrosshairProfiles(this);
        this.own(this.profiles.nameSetting(), "Profiles");
        this.own(new Row("crosshair.profilesView", "Profiles", "Whole crosshair setups (situational ones included) by name, and share codes.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new CrosshairProfilesWidget(self);
            }
        }).keywords("profile", "profiles", "share code", "code", "copy", "paste", "import", "export", "next crosshair profile"), "Profiles");
        this.thirdPerson = (ModeSetting)this.own(new ModeSetting<ThirdPerson>("crosshair.thirdPerson", "Third Person", "The crosshair in third person.", ThirdPerson.class, ThirdPerson.SHOW).keywords("f5", "third person"), "More");
        this.f3 = (ModeSetting)this.own(new ModeSetting<F3>("crosshair.f3", "With F3", "With the debug screen open.", F3.class, F3.VANILLA).keywords("f3", "debug", "axes"), "More");
        this.store = this.own(new DefStore(), top);
        this.own(this.profiles.store(), top);
        this.profiles.captureDefaults();
        FuriahsVisuals.instance.getHitConfirmer().addListener(new HitConfirmer.Listener(){

            @Override
            public void onConfirmedHit(HitConfirmer.Attack attack) {
                CrosshairElement.this.confirmedHit(attack);
            }
        });
        KillEffectsModule.addKillListener(new KillEffectsModule.KillListener(){

            @Override
            public void onMyKill(KillContext ctx) {
                if (CrosshairElement.this.on()) {
                    CrosshairElement.this.markers.kill(ClientClock.nanos());
                }
            }
        });
    }

    private static String[] withCrosshair(String[] words) {
        String[] out = new String[words.length + 1];
        System.arraycopy(words, 0, out, 0, words.length);
        out[words.length] = "crosshair";
        return out;
    }

    private BooleanSupplier notVanilla() {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairElement.this.editor.style.get() != CrosshairStyle.VANILLA;
            }
        };
    }

    private static BooleanSupplier on(final BooleanSetting b) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return b.get();
            }
        };
    }

    private static SliderSetting strength(String id, BooleanSupplier visible) {
        return (SliderSetting)new SliderSetting(id, "Strength", "How strong the reaction is.", 0.1, 1.0, 1.0, 0.05).visibleWhen(visible);
    }

    List<Setting> profileSettings() {
        ArrayList<Setting> out = new ArrayList<Setting>();
        for (Setting s : this.module.getSettings()) {
            if (s.getOwner() != this.section || !s.isSaved() || s == this.store || s == this.profiles.store() || s.getId().equals(this.section.getId() + ".enabled")) continue;
            out.add(s);
        }
        return out;
    }

    int editing() {
        return this.editing;
    }

    boolean inUse(int index) {
        if (index == 0) {
            return true;
        }
        if (index == AIMING) {
            return this.aiming.get();
        }
        if (index == ZOOMED) {
            return this.zoom.get() == ZoomUse.OWN;
        }
        return this.uses[index - 1].get() == Use.OWN;
    }

    static String title(int index) {
        if (index == 0) {
            return "Main";
        }
        if (index == AIMING) {
            return "Aiming";
        }
        if (index == ZOOMED) {
            return "Zoomed";
        }
        return ItemKind.values()[index - 1].title;
    }

    void edit(int index) {
        if (index < 0 || index >= COUNT || !this.inUse(index)) {
            index = 0;
        }
        this.editing = index;
        this.loadEditor();
    }

    void loadEditor() {
        if (this.editor == null) {
            return;
        }
        this.loadingEditor = true;
        try {
            this.editor.copyFrom(this.defs[this.editing]);
        }
        finally {
            this.loadingEditor = false;
        }
    }

    private void editorChanged(int index) {
        if (this.loadingEditor || this.store == null) {
            return;
        }
        this.defs[this.editing].all().get(index).fromJson(this.editor.all().get(index).toJson());
        this.store.changed();
    }

    private void useChanged(int index) {
        if (this.store == null) {
            return;
        }
        if (this.inUse(index)) {
            if (index != 0 && index != AIMING && index != ZOOMED && this.isDefault(index)) {
                this.defs[index].copyFrom(this.defs[0]);
                this.store.changed();
            }
            if (index != 0) {
                this.edit(index);
            }
        } else if (this.editing == index) {
            this.edit(0);
        }
    }

    private boolean isDefault(int index) {
        return this.defs[index].toJson().equals((Object)CrosshairDef.stored(this.defs[index].kind).toJson());
    }

    void imageRemoved() {
        this.imageNoticeDue = true;
        this.imageNoticeShown = false;
        FuriahsVisuals.LOG.info("UI: a crosshair used the removed Custom Image style; it loads as Classic now");
    }

    @Override
    public String notice() {
        if (this.imageNoticeDue) {
            this.imageNoticeShown = true;
            return IMAGE_REMOVED;
        }
        return null;
    }

    static String key(int index) {
        if (index == 0) {
            return "main";
        }
        if (index == AIMING) {
            return "aiming";
        }
        if (index == ZOOMED) {
            return "zoomed";
        }
        return ItemKind.values()[index - 1].id;
    }

    void defsReplaced() {
        if (!this.inUse(this.editing)) {
            this.editing = 0;
        }
        this.loadEditor();
        this.store.changed();
    }

    static ItemKind kindOf(ItemStack stack) {
        if (stack == null) {
            return ItemKind.EMPTY;
        }
        Item item = stack.func_77973_b();
        if (item instanceof ItemSword || item instanceof ItemAxe) {
            return ItemKind.SWORD_AXE;
        }
        if (item instanceof ItemBow) {
            return ItemKind.BOW;
        }
        if (item instanceof ItemFishingRod) {
            return ItemKind.ROD;
        }
        if (item instanceof ItemEnderPearl || item instanceof ItemSnowball || item instanceof ItemEgg || item instanceof ItemEnderEye || item instanceof ItemExpBottle) {
            return ItemKind.THROWABLE;
        }
        if (item instanceof ItemBlock) {
            return ItemKind.BLOCK;
        }
        if (item instanceof ItemFood || item instanceof ItemPotion || item instanceof ItemBucketMilk) {
            return ItemKind.FOOD;
        }
        return ItemKind.OTHER;
    }

    CrosshairDef situational(ItemKind kind, boolean aimingNow, boolean zoomed, boolean sprinting) {
        if (sprinting && this.hideSprinting.get()) {
            return null;
        }
        if (zoomed) {
            switch (this.zoom.get()) {
                case OWN: {
                    return this.defs[ZOOMED];
                }
                case HIDDEN: {
                    return null;
                }
            }
        }
        if (aimingNow && this.aiming.get()) {
            return this.defs[AIMING];
        }
        switch ((Use)this.uses[kind.ordinal()].get()) {
            case OWN: {
                return this.defs[1 + kind.ordinal()];
            }
            case HIDDEN: {
                return null;
            }
        }
        return this.defs[0];
    }

    CrosshairRenderer.Reactions reactions() {
        double t = ColorSetting.clock();
        this.rx.target = this.rxTarget.get();
        this.rx.targetPlayerColor = this.rxTargetPlayer.getColor(0.5f, t);
        this.rx.targetMobColor = this.rxTargetMob.getColor(0.5f, t);
        this.rx.targetStrength = this.rxTargetStrength.getFloat();
        this.rx.clickPulse = this.rxClick.get();
        this.rx.clickColor = this.rxClickColor.getColor(0.5f, t);
        this.rx.clickStrength = this.rxClickStrength.getFloat();
        this.rx.bowCharge = this.rxBow.get();
        this.rx.bowColor = this.rxBowColor.getColor(0.5f, t);
        this.rx.bowStrength = this.rxBowStrength.getFloat();
        this.rx.moveSpread = this.rxMove.get();
        this.rx.moveColor = this.rxMoveColor.getColor(0.5f, t);
        this.rx.moveStrength = this.rxMoveStrength.getFloat();
        this.rx.lowHealth = this.rxLow.get();
        this.rx.lowHealthColor = this.rxLowColor.getColor(0.5f, t);
        this.rx.lowHealthStrength = this.rxLowStrength.getFloat();
        this.rx.blocking = this.rxBlock.get();
        this.rx.blockColor = this.rxBlockColor.getColor(0.5f, t);
        this.rx.blockStrength = this.rxBlockStrength.getFloat();
        return this.rx;
    }

    static float scaleOf(CrosshairDef def) {
        return def.sizeMode.get() == CrosshairDef.SizeMode.FIXED ? 1.0f : (float)Minecraft.func_71410_x().field_71440_d / 1080.0f;
    }

    @Override
    public void onRenderOverlay(float partialTicks) {
        CrosshairDef next;
        boolean down;
        Minecraft mc = Minecraft.func_71410_x();
        long now = ClientClock.nanos();
        float dt = this.lastFrame == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrame) / 1.0E9f);
        this.lastFrame = now;
        this.drewThisFrame = false;
        EntityPlayerSP p = mc.field_71439_g;
        if (p == null) {
            return;
        }
        this.state.time = (float)ColorSetting.clock();
        double dx = p.field_70165_t - p.field_70142_S;
        double dz = p.field_70161_v - p.field_70136_U;
        float speed = (float)Math.sqrt(dx * dx + dz * dz) / 0.216f;
        float moveTarget = Math.min(1.4f, speed + (p.field_70122_E ? 0.0f : 0.35f));
        this.state.move = CrosshairElement.approach(this.state.move, moveTarget, moveTarget > this.state.move ? 10.0f : 6.0f, dt);
        boolean bl = down = mc.field_71462_r == null && mc.field_71415_G && CrosshairElement.attackDown(mc);
        if (down && !this.clickWasDown) {
            this.state.click = 1.0f;
        }
        this.clickWasDown = down;
        this.state.click = Math.max(0.0f, this.state.click - dt / 0.15f);
        float target = 0.0f;
        MovingObjectPosition mop = mc.field_71476_x;
        if (mop != null && mop.field_72313_a == MovingObjectPosition.MovingObjectType.ENTITY && mop.field_72308_g instanceof EntityLivingBase && !mop.field_72308_g.func_98034_c((EntityPlayer)p)) {
            target = 1.0f;
            this.state.targetPlayer = mop.field_72308_g instanceof EntityPlayer;
        }
        this.state.target = CrosshairElement.approach(this.state.target, target, 12.0f, dt);
        ItemStack using = p.func_71011_bu();
        if (using != null && using.func_77973_b() instanceof ItemBow && p.func_71039_bw()) {
            float power;
            float f = ((float)p.func_71057_bx() + partialTicks) / 20.0f;
            this.state.bow = power = Math.min(1.0f, (f * f + f * 2.0f) / 3.0f);
            if (power >= 1.0f) {
                if (this.bowFullSince == 0L) {
                    this.bowFullSince = now;
                }
                this.state.bowFull = (float)(now - this.bowFullSince) / 1.0E9f;
            } else {
                this.bowFullSince = 0L;
                this.state.bowFull = 0.0f;
            }
        } else {
            this.state.bow = -1.0f;
            this.bowFullSince = 0L;
        }
        boolean low = p.func_110143_aJ() > 0.0f && p.func_110143_aJ() <= this.rxLowHearts.getFloat() * 2.0f;
        this.state.lowHealth = CrosshairElement.approach(this.state.lowHealth, low ? 1.0f : 0.0f, 5.0f, dt);
        this.state.blocking = CrosshairElement.approach(this.state.blocking, p.func_70632_aY() ? 1.0f : 0.0f, 14.0f, dt);
        if (this.moveForTest >= 0.0f) {
            this.state.move = this.moveForTest;
        }
        if (this.clickForTest >= 0.0f) {
            this.state.click = this.clickForTest;
        }
        if (this.targetForTest >= 0.0f) {
            this.state.target = this.targetForTest;
            this.state.targetPlayer = true;
        }
        if (this.lowForTest >= 0.0f) {
            this.state.lowHealth = this.lowForTest;
        }
        if (this.blockForTest >= 0.0f) {
            this.state.blocking = this.blockForTest;
        }
        CrosshairDef crosshairDef = next = this.visible(mc) ? this.situational(this.kind(mc), CrosshairElement.aimingNow(p), this.zoomed(mc), p.func_70051_ag()) : null;
        if (!this.shownSet) {
            this.shownSet = true;
            this.shown = next;
            this.morph = 1.0f;
        } else if (next != this.shown) {
            this.leaving = this.morph >= 1.0f ? this.shown : (this.morph >= 0.5f ? this.shown : this.leaving);
            this.shown = next;
            this.morph = 0.0f;
        }
        float speedK = this.module.speed();
        float f = this.morph = speedK <= 0.0f ? 1.0f : Math.min(1.0f, this.morph + dt * speedK / (0.12f * this.morphSlowForTest));
        if (this.morph >= 1.0f) {
            this.leaving = null;
        }
    }

    private static float approach(float v, float target, float rate, float dt) {
        return Easing.approach(v, target, rate, dt);
    }

    private static boolean attackDown(Minecraft mc) {
        int code = mc.field_71474_y.field_74312_F.func_151463_i();
        try {
            if (code < 0) {
                return Mouse.isButtonDown((int)(code + 100));
            }
            return code > 0 && Keyboard.isKeyDown((int)code);
        }
        catch (RuntimeException e) {
            return mc.field_71474_y.field_74312_F.func_151470_d();
        }
    }

    private ItemKind kind(Minecraft mc) {
        if (this.situationForTest >= 0) {
            return ItemKind.values()[this.situationForTest];
        }
        return CrosshairElement.kindOf(mc.field_71439_g.func_70694_bm());
    }

    private static boolean aimingNow(EntityPlayerSP p) {
        ItemStack using = p.func_71011_bu();
        return using != null && using.func_77973_b() instanceof ItemBow && p.func_71039_bw();
    }

    private boolean zoomed(Minecraft mc) {
        if (this.zoomForTest) {
            return true;
        }
        float fov = ScreenProjection.fieldOfView();
        return !Float.isNaN(fov) && fov < mc.field_71474_y.field_74334_X * 0.5f;
    }

    private boolean visible(Minecraft mc) {
        if (!this.show.get()) {
            return false;
        }
        if (mc.field_71474_y.field_74330_P && !mc.field_71439_g.func_175140_cp() && !mc.field_71474_y.field_178879_v && this.f3.get() == F3.VANILLA) {
            return false;
        }
        if (mc.field_71474_y.field_74320_O != 0 && this.thirdPerson.get() == ThirdPerson.HIDE) {
            return false;
        }
        if (mc.field_71442_b != null && mc.field_71442_b.func_78747_a()) {
            if (mc.field_147125_j != null) {
                return true;
            }
            MovingObjectPosition mop = mc.field_71476_x;
            return mop != null && mop.field_72313_a == MovingObjectPosition.MovingObjectType.BLOCK && mc.field_71441_e != null && mc.field_71441_e.func_175625_s(mop.func_178782_a()) instanceof IInventory;
        }
        return true;
    }

    @Override
    public boolean onOverlayElement(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        boolean anything;
        if (type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g == null) {
            return false;
        }
        if (this.shown != null && this.shown.style.get() == CrosshairStyle.VANILLA && this.morph >= 1.0f && CrosshairElement.vanillaShows(mc)) {
            return false;
        }
        this.drewThisFrame = true;
        boolean bl = anything = this.shown != null || this.leaving != null || this.markers.showing(this, ClientClock.nanos());
        if (!anything) {
            return true;
        }
        try {
            this.draw(mc, partialTicks);
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.error("UI: the crosshair failed to draw", (Throwable)e);
        }
        return true;
    }

    @Override
    public void onOverlayElementPost(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        if (type != RenderGameOverlayEvent.ElementType.CROSSHAIRS || this.drewThisFrame) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g == null) {
            return;
        }
        try {
            this.drawExtrasOnly(mc, partialTicks);
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.error("UI: the crosshair's extras failed to draw", (Throwable)e);
        }
    }

    private static boolean vanillaShows(Minecraft mc) {
        if (mc.field_71474_y.field_74330_P && !mc.field_71439_g.func_175140_cp() && !mc.field_71474_y.field_178879_v) {
            return false;
        }
        if (mc.field_71442_b != null && mc.field_71442_b.func_78747_a()) {
            if (mc.field_147125_j != null) {
                return true;
            }
            MovingObjectPosition mop = mc.field_71476_x;
            return mop != null && mop.field_72313_a == MovingObjectPosition.MovingObjectType.BLOCK && mc.field_71441_e != null && mc.field_71441_e.func_175625_s(mop.func_178782_a()) instanceof IInventory;
        }
        return true;
    }

    private float beginPixels(Minecraft mc) {
        ScaledResolution sr = new ScaledResolution(mc);
        float sf = sr.func_78325_e();
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)0.0f, (float)0.0f, (float)-90.0f);
        GlStateManager.func_179152_a((float)(1.0f / sf), (float)(1.0f / sf), (float)1.0f);
        this.savedPx = Ui.px;
        Ui.px = 1.0f;
        Ui.beginFrameQuick(HudGl.program());
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        return sf;
    }

    private void endPixels(Minecraft mc) {
        Ui.endFrame();
        Ui.px = this.savedPx;
        Ui.premultiplied(false);
        GlStateManager.func_179121_F();
        GlStateManager.func_179098_w();
        GlStateManager.func_179141_d();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        GlStateManager.func_179084_k();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        mc.func_110434_K().func_110577_a(Gui.field_110324_m);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void draw(Minecraft mc, float partialTicks) {
        long start = System.nanoTime();
        float sf = this.beginPixels(mc);
        try {
            float cx = mc.field_71443_c / 2;
            float cy = mc.field_71440_d / 2;
            CrosshairRenderer.Reactions r = this.reactions();
            float e = Easing.outCubic(this.morph);
            float keep = 1.0f - this.markers.skullCover(this, ClientClock.nanos());
            if (this.leaving != null && this.morph < 1.0f) {
                this.drawOne(mc, this.leaving, r, cx, cy, sf, (1.0f - e) * keep, 1.0f - 0.25f * e);
            }
            if (this.shown != null) {
                this.drawOne(mc, this.shown, r, cx, cy, sf, (this.morph < 1.0f ? e : 1.0f) * keep, this.morph < 1.0f ? 0.75f + 0.25f * e : 1.0f);
            }
            this.drawMarkers(mc, cx, cy, partialTicks);
        }
        finally {
            this.endPixels(mc);
        }
        float ms = (float)(System.nanoTime() - start) / 1000000.0f;
        this.costMs = this.costMs < 0.0f ? ms : this.costMs + (ms - this.costMs) * 0.05f;
    }

    private void drawOne(Minecraft mc, CrosshairDef def, CrosshairRenderer.Reactions r, float cx, float cy, float sf, float opacity, float size) {
        this.state.scale = CrosshairElement.scaleOf(def);
        if (def.style.get() == CrosshairStyle.VANILLA) {
            ScaledResolution sr = new ScaledResolution(mc);
            float vx = (float)(sr.func_78326_a() / 2) * sf;
            float vy = (float)(sr.func_78328_b() / 2) * sf;
            CrosshairRenderer.drawVanilla(vx, vy, sf * size, opacity);
        } else {
            CrosshairRenderer.draw(def, this.state, r, cx, cy, opacity, size);
        }
        CrosshairRenderer.drawExtras(def, this.state, r, cx, cy, opacity);
    }

    private void drawMarkers(Minecraft mc, float cx, float cy, float partialTicks) {
        CrosshairDef d = this.shown != null ? this.shown : this.defs[0];
        this.markers.draw(this, cx, cy, CrosshairElement.scaleOf(d), CrosshairRenderer.reachWithExtras(d, this.state, this.reactions()), partialTicks, ClientClock.nanos());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawExtrasOnly(Minecraft mc, float partialTicks) {
        boolean shield;
        boolean ring = this.rxBow.get() && this.state.bow >= 0.0f;
        boolean bl = shield = this.rxBlock.get() && this.state.blocking > 0.01f;
        if (this.shown == null || !ring && !shield && !this.markers.showing(this, ClientClock.nanos())) {
            return;
        }
        this.beginPixels(mc);
        try {
            float cx = mc.field_71443_c / 2;
            float cy = mc.field_71440_d / 2;
            this.state.scale = CrosshairElement.scaleOf(this.shown);
            CrosshairRenderer.drawExtras(this.shown, this.state, this.reactions(), cx, cy, 1.0f);
            this.drawMarkers(mc, cx, cy, partialTicks);
        }
        finally {
            this.endPixels(mc);
        }
    }

    @Override
    public void onAttack(EntityPlayer attacker, Entity target) {
        HitConfirmer.Attack attack = FuriahsVisuals.instance.getHitConfirmer().lastAttack();
        if (attack == null) {
            return;
        }
        long now = GameClock.nanos();
        Iterator<HitConfirmer.Attack> it = this.crits.keySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().nanos <= 2000000000L) continue;
            it.remove();
        }
        this.crits.put(attack, attacker instanceof EntityPlayerSP && HitMeasurer.isCrit((EntityPlayerSP)attacker, target));
    }

    private void confirmedHit(HitConfirmer.Attack attack) {
        if (!this.on()) {
            return;
        }
        Boolean crit = this.crits.remove(attack);
        this.markers.hit(attack.target, crit != null && crit != false, ClientClock.nanos());
        this.lastHitTarget = attack.target;
        this.lastHitNanos = GameClock.nanos();
    }

    @Override
    public void onTick() {
        Entity t = this.lastHitTarget;
        if (t == null) {
            return;
        }
        long now = GameClock.nanos();
        if (now - this.lastHitNanos > 2000000000L) {
            this.lastHitTarget = null;
            return;
        }
        if (t instanceof EntityLivingBase && (((EntityLivingBase)t).func_110143_aJ() <= 0.0f || t.field_70128_L)) {
            Module ke = FuriahsVisuals.instance.getModules().get("kill_effects");
            if (!(t instanceof EntityPlayer) || ke == null || !ke.isEnabled()) {
                this.markers.kill(ClientClock.nanos());
            }
            this.lastHitTarget = null;
        }
    }

    @Override
    public void onWorldChange() {
        this.markers.clear();
        this.crits.clear();
        this.lastHitTarget = null;
        this.shownSet = false;
        this.leaving = null;
        this.state.blocking = 0.0f;
        this.state.lowHealth = 0.0f;
        this.state.target = 0.0f;
        this.state.click = 0.0f;
        this.state.move = 0.0f;
        this.state.bow = -1.0f;
    }

    @Override
    public void applyTheme() {
        if (this.defs[0].style.get() == CrosshairStyle.VANILLA) {
            this.defs[0].style.set(CrosshairStyle.CLASSIC);
            if (this.editing == 0) {
                this.loadEditor();
            }
            this.store.changed();
        }
    }

    @Override
    public void afterLoad() {
        if (!this.inUse(this.editing)) {
            this.editing = 0;
        }
        this.loadEditor();
        this.warning = this.imageLoadedThisLoad ? "Crosshair: Custom image crosshairs were removed, so yours is the Classic crosshair now. Your images are still in config/furiahsvisuals/crosshairs." : null;
        this.imageLoadedThisLoad = false;
    }

    @Override
    public String loadWarning() {
        return this.warning;
    }

    @Override
    public boolean reshapedOnLoad() {
        return this.warning != null;
    }

    @Override
    public void onClientTick() {
        this.profiles.tick();
        if (this.imageNoticeShown && !(Minecraft.func_71410_x().field_71462_r instanceof FuriahScreen)) {
            this.imageNoticeDue = false;
            this.imageNoticeShown = false;
        }
    }

    public void nextProfile() {
        if (!this.on()) {
            return;
        }
        String name = this.profiles.next();
        FuriahsVisuals.instance.getWaterMark().uiNotice("crosshair-profile", name == null ? "No crosshair profiles yet" : "Crosshair: " + name, IslandIcons.Icon.CROSSHAIR);
    }

    public String legacyImageForTest() {
        JsonObject old = new JsonObject();
        old.addProperty("style", "IMAGE");
        old.addProperty("image", "fv_test_cross.png");
        old.addProperty("imageSize", (Number)32);
        old.addProperty("imageColors", "TINT");
        old.addProperty("imageSmoothing", "PIXEL");
        old.addProperty("imageX", (Number)2);
        old.addProperty("size", (Number)9);
        StringBuilder sb = new StringBuilder();
        JsonObject saved = this.store.toJson().getAsJsonObject();
        saved.add("main", (JsonElement)old);
        this.imageNoticeDue = false;
        this.store.fromJson((JsonElement)saved);
        this.afterLoad();
        sb.append("config: main ").append(this.defs[0].style.get()).append(" (size ").append(this.defs[0].size.get()).append("), editor ").append(this.editor.style.get()).append(", saved again at once ").append(this.reshapedOnLoad()).append(", notice ").append(this.imageNoticeDue ? "due" : "NOT due").append(", warning '").append(this.loadWarning()).append("'");
        JsonObject setup = new JsonObject();
        setup.add("s", (JsonElement)new JsonObject());
        JsonObject d = new JsonObject();
        d.add("main", (JsonElement)old);
        setup.add("d", (JsonElement)d);
        this.defs[0].style.set(CrosshairStyle.HEX);
        this.imageNoticeDue = false;
        String msg = this.profiles.loadOldForTest("Old image", setup);
        sb.append("; profile: main ").append(this.defs[0].style.get()).append(", notice ").append(this.imageNoticeDue ? "due" : "NOT due").append(", '").append(msg).append("'");
        this.defs[0].style.set(CrosshairStyle.HEX);
        this.loadEditor();
        this.imageNoticeDue = false;
        msg = this.profiles.importCode(CrosshairProfiles.encode(setup), false);
        sb.append("; code: main ").append(this.defs[0].style.get()).append(", notice ").append(this.imageNoticeDue ? "due" : "NOT due").append(", '").append(msg).append("'");
        String now = this.store.toJson().toString() + this.profiles.store().toJson().toString() + this.profiles.snapshot().toString();
        boolean left = Pattern.compile("\"image[A-Za-z]*\":|\"IMAGE\"").matcher(now).find();
        sb.append("; image settings left: ").append(left ? "SOME (FAIL)" : "none (OK)");
        this.profiles.delete(this.profiles.names().indexOf("Old image"));
        return sb.toString();
    }

    public void situationForTest(String id) {
        this.situationForTest = -1;
        for (ItemKind k : ItemKind.values()) {
            if (!k.id.equals(id)) continue;
            this.situationForTest = k.ordinal();
        }
    }

    public void zoomForTest(boolean on) {
        this.zoomForTest = on;
    }

    public void colorForTest(int rgb) {
        this.editor.color.setMode(ColorSetting.Mode.STATIC);
        this.editor.color.setColorA(0xFF000000 | rgb);
    }

    public void forceForTest(String what, float value) {
        if ("move".equals(what)) {
            this.moveForTest = value;
        } else if ("click".equals(what)) {
            this.clickForTest = value;
        } else if ("target".equals(what)) {
            this.targetForTest = value;
        } else if ("low".equals(what)) {
            this.lowForTest = value;
        } else if ("block".equals(what)) {
            this.blockForTest = value;
        } else {
            throw new IllegalArgumentException("no reaction " + what);
        }
    }

    public void previewTestForTest(int button) {
        if (this.lastPreview != null) {
            this.lastPreview.test(button, ClientClock.nanos());
        }
    }

    public void previewBackgroundForTest(int which) {
        CrosshairPreviewWidget.backgroundForTest(which);
    }

    public void editForTest(String key) {
        for (int i = 0; i < COUNT; ++i) {
            if (!CrosshairElement.key(i).equals(key)) continue;
            this.edit(i);
            return;
        }
        throw new IllegalArgumentException("no crosshair " + key);
    }

    public void markerForTest(String what) {
        long now = ClientClock.nanos();
        if ("kill".equals(what)) {
            this.markers.kill(now);
        } else {
            this.markers.hit(null, "crit".equals(what), now);
        }
    }

    public String stateForTest() {
        int shownIndex = -1;
        for (int i = 0; i < COUNT; ++i) {
            if (this.defs[i] != this.shown) continue;
            shownIndex = i;
        }
        return "shown " + (this.shown == null ? "none" : CrosshairElement.key(shownIndex) + " (" + this.shown.style.get().displayName() + ")") + ", editing " + CrosshairElement.key(this.editing) + ", target " + String.format("%.2f", Float.valueOf(this.state.target)) + ", bow " + String.format("%.2f", Float.valueOf(this.state.bow)) + ", move " + String.format("%.2f", Float.valueOf(this.state.move)) + ", draw " + (this.costMs < 0.0f ? "-" : String.format("%.3f ms", Float.valueOf(this.costMs))) + ", view " + String.format("%.1f", Float.valueOf(ScreenProjection.fieldOfView())) + "\u00b0 (setting " + Minecraft.func_71410_x().field_71474_y.field_74334_X + ")";
    }

    public String codeForTest() {
        return this.profiles.exportCode();
    }

    public String importCodeForTest(String code) {
        return this.profiles.importCode(code, false);
    }

    public String saveProfileForTest(String name) {
        return this.profiles.save(name);
    }

    public String nextProfileForTest() {
        return this.profiles.next();
    }

    public String profilesForTest() {
        return this.profiles.describe();
    }

    public String defValueForTest(String key, String id) {
        for (int i = 0; i < COUNT; ++i) {
            if (!CrosshairElement.key(i).equals(key)) continue;
            for (Setting s : this.defs[i].all()) {
                if (!s.getId().equals(id)) continue;
                return s.toJson().toString();
            }
        }
        return null;
    }

    static final class Row
    extends WidgetSetting {
        private final Supplier<Widget> widget;

        Row(String id, String name, String description, Supplier<Widget> widget) {
            super(id, name, description);
            this.widget = widget;
        }

        @Override
        public Widget createWidget() {
            Widget w = this.widget.get();
            if (w instanceof RowWidget) {
                ((RowWidget)w).row = this;
            }
            return w;
        }
    }

    private final class DefStore
    extends Setting {
        DefStore() {
            super("crosshair.defs", "Crosshairs", "Every crosshair's settings.");
        }

        void changed() {
            this.fireChanged();
        }

        @Override
        public boolean showInMenu() {
            return false;
        }

        @Override
        public void reset() {
            for (CrosshairDef d : CrosshairElement.this.defs) {
                d.reset();
            }
            CrosshairElement.this.loadEditor();
            this.fireChanged();
        }

        @Override
        public JsonElement toJson() {
            JsonObject o = new JsonObject();
            for (int i = 0; i < COUNT; ++i) {
                o.add(CrosshairElement.key(i), (JsonElement)CrosshairElement.this.defs[i].toJson());
            }
            return o;
        }

        @Override
        public void fromJson(JsonElement json) {
            JsonObject o = json != null && json.isJsonObject() ? json.getAsJsonObject() : new JsonObject();
            boolean image = false;
            for (int i = 0; i < COUNT; ++i) {
                JsonElement e = o.get(CrosshairElement.key(i));
                image |= CrosshairElement.this.defs[i].fromJson(e != null && e.isJsonObject() ? e.getAsJsonObject() : null);
            }
            if (image) {
                CrosshairElement.this.imageRemoved();
                CrosshairElement.this.imageLoadedThisLoad = true;
            }
            CrosshairElement.this.loadEditor();
            this.fireChanged();
        }
    }

    static enum ItemKind {
        SWORD_AXE("sword", "Sword or Axe", "Swords and axes"),
        BOW("bow", "Bow", "A bow (while not drawing it: see Aiming)"),
        ROD("rod", "Fishing Rod", "A fishing rod"),
        THROWABLE("throwable", "Throwables", "Ender pearls, snowballs, eggs, eyes of ender, bottles o' enchanting"),
        BLOCK("blocks", "Blocks", "Any block"),
        FOOD("food", "Food & Potions", "Food, potions and milk"),
        EMPTY("empty", "Empty Hand", "Nothing in your hand"),
        OTHER("other", "Everything Else", "Any other item");

        final String id;
        final String title;
        final String description;

        private ItemKind(String id, String title, String description) {
            this.id = id;
            this.title = title;
            this.description = description;
        }
    }

    public static enum F3 implements Displayable
    {
        VANILLA("Vanilla Axes", "With the debug screen (F3) open, vanilla's axes show instead, as in vanilla"),
        KEEP("Keep My Crosshair", "Your crosshair stays on screen with F3 open");

        private final String displayName;
        private final String description;

        private F3(String displayName, String description) {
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

    public static enum ThirdPerson implements Displayable
    {
        SHOW("Show", "As vanilla 1.8.9: the crosshair stays in third person"),
        HIDE("Hide", "No crosshair in third person");

        private final String displayName;
        private final String description;

        private ThirdPerson(String displayName, String description) {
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

    public static enum ZoomUse implements Displayable
    {
        OWN("Zoom Crosshair", "A crosshair of its own while zoomed (a thin reticle at first)"),
        HIDDEN("Hidden", "No crosshair while zoomed"),
        KEEP("Keep", "The same crosshair as without zoom");

        private final String displayName;
        private final String description;

        private ZoomUse(String displayName, String description) {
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

    public static enum Use implements Displayable
    {
        MAIN("Main", "The main crosshair"),
        OWN("Own", "A crosshair of its own (pick it above to edit it)"),
        HIDDEN("Hidden", "No crosshair");

        private final String displayName;
        private final String description;

        private Use(String displayName, String description) {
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


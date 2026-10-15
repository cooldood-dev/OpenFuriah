/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.FinishSetting;
import com.furiah.visuals.module.weapons.InspectWeightsSetting;
import com.furiah.visuals.module.weapons.PageRow;
import com.furiah.visuals.module.weapons.ViewModelEditorWidget;
import com.furiah.visuals.module.weapons.WeaponChoiceSetting;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import com.furiah.visuals.setting.SliderSetting;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class WeaponSettings {
    public final WeaponDef def;
    public final String prefix;
    public ModeSetting<WeaponOptions.StyleChoice> style;
    public FinishSetting finish;
    public ModeSetting<WeaponOptions.BladeMaterial> customBlade;
    public ColorSetting paint;
    public ModeSetting<WeaponOptions.HandleMaterial> handleMaterial;
    public ColorSetting handleColor;
    public ColorSetting accent;
    public SliderSetting glow;
    public SliderSetting wear;
    public SliderSetting sizeFirst;
    public SliderSetting sizeThird;
    public final ModeSetting<WeaponOptions.Placement> placement;
    public final SliderSetting offsetX;
    public final SliderSetting offsetY;
    public final SliderSetting offsetZ;
    public final SliderSetting pitch;
    public final SliderSetting yaw;
    public final SliderSetting roll;
    public final SliderSetting size;
    public final SliderSetting fov;
    public final BooleanSetting leftHanded;
    public BooleanSetting weaponMotion;
    public final SliderSetting breathing;
    public final SliderSetting walkBob;
    public final SliderSetting lookSway;
    public final SliderSetting strafeTilt;
    public final SliderSetting jumpLand;
    public final SliderSetting crouch;
    public final SliderSetting sprintPose;
    public final SliderSetting hurt;
    public final BooleanSetting hitReaction;
    public final BooleanSetting fidgets;
    public BooleanSetting vibration;
    public ModeSetting<WeaponOptions.SwingPattern> swingPattern;
    public ModeSetting<WeaponOptions.Trail> trail;
    public ColorSetting trailColor;
    public final InspectWeightsSetting inspects;
    public final ModeSetting<WeaponOptions.InspectOrder> inspectOrder;
    public final WeaponChoiceSetting leftWeapon;
    public BooleanSetting sound;
    public BooleanSetting soundIdle;
    public BooleanSetting soundBite;
    public BooleanSetting soundOthers;
    public SliderSetting soundVolume;
    public BooleanSetting heatShimmer;
    final List<Setting> all = new ArrayList<Setting>();
    private final Map<Setting, JsonElement> defaults = new IdentityHashMap<Setting, JsonElement>();
    private boolean modifiedKnown;
    private boolean modified;
    private int version;

    WeaponSettings(final WeaponsModule module, final WeaponDef def, String prefix, SettingStyle owner) {
        BooleanSupplier motionOn;
        PageRow[] editorRow;
        this.def = def;
        this.prefix = prefix;
        boolean vanilla = def.isVanilla();
        String name = def.name;
        if (!vanilla) {
            this.style = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.StyleChoice>(this.id("style"), "Style", "This weapon's own style: the section's Weapon Style, or always HD or Pixelated.", WeaponOptions.StyleChoice.class, WeaponOptions.StyleChoice.SECTION).group("Look")).keywords("pixel", "pixelated", "hd", "style", "voxel"), owner);
            final FinishSetting f = this.finish = (FinishSetting)this.add(((FinishSetting)new FinishSetting(this.id("finish"), "Finish", "The blade's material and look.", def.finishes, def.finish).group("Look")).keywords("skin", "material", "finish", "steel", "damascus", "gold", "nebula", "prism", "obsidian", "painted", "blackened"), owner);
            BooleanSupplier custom = new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return f.get() == WeaponOptions.Finish.CUSTOM;
                }
            };
            this.customBlade = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.BladeMaterial>(this.id("customBlade"), "Blade Material", "Custom finish: what the blade is.", WeaponOptions.BladeMaterial.class, WeaponSettings.bladeFor(def.finish)).style(ModeSetting.Style.CHIPS).group("Look")).visibleWhen(custom), owner);
            this.paint = (ColorSetting)this.add(((ColorSetting)new ColorSetting(this.id("paint"), "Paint Color", "The Painted finish's color (a gradient runs from the guard to the tip).", ColorSetting.Mode.STATIC, -45096, -9806593, 1.0).group("Look")).visibleWhen(new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return f.get() == WeaponOptions.Finish.PAINTED || f.get() == WeaponOptions.Finish.CUSTOM && WeaponSettings.this.customBlade.get() == WeaponOptions.BladeMaterial.PAINTED;
                }
            }), owner);
            this.handleMaterial = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.HandleMaterial>(this.id("handleMaterial"), "Handle", "What the handle is made of.", WeaponOptions.HandleMaterial.class, WeaponOptions.HandleMaterial.of(def.handleMaterial)).style(ModeSetting.Style.CHIPS).group("Look")).keywords("grip", "wrap", "leather", "wood", "rubber", "cord"), owner);
            this.handleColor = (ColorSetting)this.add(((ColorSetting)new ColorSetting(this.id("handleColor"), "Handle Color", "The handle's color.", ColorSetting.Mode.STATIC, def.handleColor, def.handleColor, 1.0).skipSetAll().group("Look")).keywords("grip color"), owner);
            this.accent = (ColorSetting)this.add(((ColorSetting)new ColorSetting(this.id("accent"), "Accent / Energy Color", "Glowing parts (energy, runes, crystals) and accents.", def.accentStatic ? ColorSetting.Mode.STATIC : ColorSetting.Mode.GLOBAL, def.accentColor, def.accentColor, 1.0).group("Look")).keywords("glow color", "energy", "accent"), owner);
            this.glow = (SliderSetting)this.add(((SliderSetting)new SliderSetting(this.id("glow"), "Glow Strength", "How brightly glowing parts glow.", 0.0, 2.0, 1.0, 0.05).unit("x").group("Look")).keywords("bloom", "emissive", "brightness"), owner);
            this.wear = (SliderSetting)this.add(((SliderSetting)new SliderSetting(this.id("wear"), "Wear", "Scratches, polished edges and dirt in the grooves.", 0.0, 100.0, 10.0, 5.0).unit("%").group("Look")).keywords("scratches", "battle worn", "dirt"), owner);
            if (def.shimmer != null) {
                this.heatShimmer = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)new BooleanSetting(this.id("heatShimmer"), "Heat Shimmer", "HD only: the air above the hot edge wavers (not with a shader pack; Pixelated flickers its edge instead).", true).group("Look")).keywords("distortion", "haze", "heat", "refraction")).visibleWhen(new BooleanSupplier(){

                    @Override
                    public boolean getAsBoolean() {
                        return !module.pixelOf(def, WeaponOptions.StyleChoice.SECTION);
                    }
                }), owner);
            }
            this.sizeFirst = (SliderSetting)this.add(((SliderSetting)new SliderSetting(this.id("sizeFirst"), "Size (First Person)", "The weapon's size in your hand.", 0.6, 1.4, 1.0, 0.05).unit("x").group("Size")).keywords("scale"), owner);
            this.sizeThird = (SliderSetting)this.add(((SliderSetting)new SliderSetting(this.id("sizeThird"), "Size (Third Person)", "Its size in F5 and in other players' hands.", 0.6, 1.4, 1.0, 0.05).unit("x").group("Size")).keywords("scale"), owner);
        }
        editorRow = new PageRow[]{(PageRow)this.add(((PageRow)new PageRow(this.id("editor"), "View Model Editor", "Move, turn and size it on your real screen.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new ViewModelEditorWidget(module, editorRow[0], def);
            }
        }).group("View Model")).keywords("view model editor", "viewmodel", "split view"), owner)};
        this.placement = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.Placement>(this.id("placement"), "Placement", "Where " + name + " sits in first person.", WeaponOptions.Placement.class, WeaponOptions.Placement.DEFAULT).group("View Model")).keywords("view model editor", "position", "viewmodel"), owner);
        BooleanSupplier customPlacement = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WeaponSettings.this.placement.get() == WeaponOptions.Placement.CUSTOM;
            }
        };
        this.offsetX = this.add(this.slider("offsetX", "X Offset", "Right (+) or left (-).", -0.3, 0.3, 0.0, 0.01, "", "View Model", customPlacement), owner);
        this.offsetY = this.add(this.slider("offsetY", "Y Offset", "Up (+) or down (-).", -0.3, 0.3, 0.0, 0.01, "", "View Model", customPlacement), owner);
        this.offsetZ = this.add(this.slider("offsetZ", "Z Offset", "Closer (+) or further (-).", -0.3, 0.3, 0.0, 0.01, "", "View Model", customPlacement), owner);
        this.pitch = this.add(this.slider("pitch", "Pitch", "Tilts the tip up (+) or down (-).", -45.0, 45.0, 0.0, 1.0, "\u00b0", "View Model", customPlacement), owner);
        this.yaw = this.add(this.slider("yaw", "Yaw", "Turns it left (+) or right (-).", -45.0, 45.0, 0.0, 1.0, "\u00b0", "View Model", customPlacement), owner);
        this.roll = this.add(this.slider("roll", "Roll", "Rolls it about its length.", -45.0, 45.0, 0.0, 1.0, "\u00b0", "View Model", customPlacement), owner);
        this.size = this.add(this.slider("size", "Size", "The whole view model's size.", 0.5, 1.5, 1.0, 0.05, "x", "View Model", customPlacement), owner);
        this.fov = (SliderSetting)this.add(((SliderSetting)new SliderSetting(this.id("fov"), "View Model FOV", "Its own field of view, apart from the game's (sprinting and potions never stretch it).", 50.0, 90.0, 70.0, 1.0).unit("\u00b0").group("View Model")).keywords("field of view", "fov"), owner);
        this.leftHanded = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(this.id("leftHanded"), "Left-Handed", "Mirrors everything to the left.", false).group("View Model")).keywords("left hand", "mirror"), owner);
        if (vanilla) {
            this.weaponMotion = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(this.id("weaponMotion"), "Weapon Motion", "Breathing, bob, sway, the sprint pose and the rest on top of vanilla's hold.", false).group("Motion")).keywords("sway", "bob", "breathing", "motion"), owner);
            motionOn = new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return WeaponSettings.this.weaponMotion.get();
                }
            };
        } else {
            motionOn = new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return true;
                }
            };
        }
        this.breathing = this.add(this.slider("breathing", "Idle Breathing", "A slow drift and tilt.", 0.0, 2.0, 1.0, 0.05, "x", "Motion", motionOn), owner);
        this.walkBob = this.add(this.slider("walkBob", "Walk Bob", "A figure-eight in step with your walking.", 0.0, 2.0, 1.0, 0.05, "x", "Motion", motionOn), owner);
        this.lookSway = this.add(this.slider("lookSway", "Look Sway", "Lags behind when you turn, then settles.", 0.0, 2.0, 0.6, 0.05, "x", "Motion", motionOn), owner);
        this.strafeTilt = this.add(this.slider("strafeTilt", "Strafe Tilt", "Rolls toward the way you strafe.", 0.0, 2.0, 1.0, 0.05, "x", "Motion", motionOn), owner);
        this.jumpLand = this.add(this.slider("jumpLand", "Jump & Land", "Dips when you jump, bounces when you land.", 0.0, 2.0, 1.0, 0.05, "x", "Motion", motionOn), owner);
        this.crouch = this.add(this.slider("crouch", "Crouch", "Lower and closer while sneaking.", 0.0, 2.0, 1.0, 0.05, "x", "Motion", motionOn), owner);
        this.sprintPose = this.add(this.slider("sprintPose", "Sprint Pose", "Tilts down and to the side while sprinting.", 0.0, 2.0, 1.0, 0.05, "x", "Motion", motionOn), owner);
        this.hurt = this.add(this.slider("hurt", "Hurt Jolt", "A small jolt when you take damage.", 0.0, 2.0, 1.0, 0.05, "x", "Motion", motionOn), owner);
        this.hitReaction = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(this.id("hitReaction"), "Hit Reaction", "A small jolt back when your hit connects.", true).group("Motion")).visibleWhen(motionOn), owner);
        this.fidgets = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(this.id("fidgets"), "Idle Fidgets", "After a while standing still, a small grip adjustment now and then.", true).group("Motion")).visibleWhen(motionOn), owner);
        if (def.engine) {
            this.vibration = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)new BooleanSetting(this.id("vibration"), "Engine Vibration", "The saw shivers with its running engine: softly at idle, hard at full throttle.", true).group("Motion")).keywords("shake", "rumble", "engine", "vibrate")).foundAnywhere(), owner);
        }
        if (!vanilla) {
            this.swingPattern = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.SwingPattern>(this.id("swingPattern"), "Swing Pattern", "Which swing plays when you attack.", WeaponOptions.SwingPattern.class, WeaponOptions.SwingPattern.ALTERNATE).group("Swings")).keywords("attack", "swing", "directional"), owner);
            this.trail = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.Trail>(this.id("trail"), "Swing Trail", "A ribbon from the tip while swinging.", WeaponOptions.Trail.class, WeaponOptions.Trail.DEFAULT).group("Swings")).keywords("streak", "ribbon"), owner);
            this.trailColor = (ColorSetting)this.add(((ColorSetting)new ColorSetting(this.id("trailColor"), "Trail Color", "The swing trail's color.", def.accentColor).group("Swings")).visibleWhen(new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return WeaponSettings.this.trail.get() != WeaponOptions.Trail.OFF;
                }
            }), owner);
        }
        this.inspects = (InspectWeightsSetting)this.add(((InspectWeightsSetting)new InspectWeightsSetting(this.id("inspects"), "Inspects", "Which inspects play, and how often.", def.inspects).group("Inspects")).keywords("inspect", "animation", "look over", "flip"), owner);
        this.inspects.module = module;
        this.inspects.def = def;
        this.inspectOrder = (ModeSetting)this.add(new ModeSetting<WeaponOptions.InspectOrder>(this.id("inspectOrder"), "Order", "Which inspect comes next.", WeaponOptions.InspectOrder.class, WeaponOptions.InspectOrder.RANDOM).group("Inspects"), owner);
        this.leftWeapon = (WeaponChoiceSetting)this.add(((WeaponChoiceSetting)new WeaponChoiceSetting(this.id("leftWeapon"), "Left-Hand Weapon", "Dual Wield: a mirrored copy, or any other one-handed weapon.", "same").group("Dual Wield")).keywords("dual wield", "off hand", "offhand"), owner);
        this.leftWeapon.module = module;
        this.leftWeapon.def = def;
        if (def.engine) {
            final WeaponSettings self = this;
            this.sound = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)((BooleanSetting)new BooleanSetting(this.id("sound"), "Engine Sound", "The engine: the only weapon that makes a sound.", true).group("Sound")).keywords("audio", "engine", "noise", "sounds", "chainsaw")).foundAnywhere()).preview(new Runnable(){

                @Override
                public void run() {
                    module.chainsawSound.preview(self);
                }
            }), owner);
            BooleanSupplier soundOn = new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return WeaponSettings.this.sound.get();
                }
            };
            this.soundVolume = (SliderSetting)this.add(((SliderSetting)this.slider("soundVolume", "Volume", "How loud it is.", 0.0, 100.0, 60.0, 5.0, "%", "Sound", soundOn).keywords("chainsaw sound", "loudness")).foundAnywhere(), owner);
            this.soundIdle = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)((BooleanSetting)new BooleanSetting(this.id("soundIdle"), "Engine Idle", "A low putter while you hold it.", true).group("Sound")).visibleWhen(soundOn)).keywords("chainsaw sound")).foundAnywhere(), owner);
            this.soundBite = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)((BooleanSetting)new BooleanSetting(this.id("soundBite"), "Bite", "A short grinding bite when your hit connects.", true).group("Sound")).visibleWhen(soundOn)).keywords("chainsaw sound", "hit sound")).foundAnywhere(), owner);
            this.soundOthers = (BooleanSetting)this.add(((BooleanSetting)((BooleanSetting)((BooleanSetting)new BooleanSetting(this.id("soundOthers"), "Other Players' Chainsaws", "Hear other players' chainsaws (needs Other Players on): up to 3, the closest first.", false).group("Sound")).visibleWhen(soundOn)).keywords("chainsaw sound", "multiplayer")).foundAnywhere(), owner);
        }
        for (Setting s : this.all) {
            this.defaults.put(s, s.toJson());
            s.addListener(new Runnable(){

                @Override
                public void run() {
                    WeaponSettings.this.modifiedKnown = false;
                    WeaponSettings.this.version++;
                }
            });
        }
    }

    int version() {
        return this.version;
    }

    private static WeaponOptions.BladeMaterial bladeFor(String finish) {
        WeaponOptions.Finish f = WeaponOptions.Finish.of(finish);
        for (WeaponOptions.BladeMaterial b : WeaponOptions.BladeMaterial.values()) {
            if (b.finish != f) continue;
            return b;
        }
        return WeaponOptions.BladeMaterial.STEEL_POLISHED;
    }

    private String id(String name) {
        return this.prefix + "." + name;
    }

    private SliderSetting slider(String name, String label, String description, double min, double max, double def, double step, String unit, String group, BooleanSupplier visible) {
        SliderSetting s = new SliderSetting(this.id(name), label, description, min, max, def, step);
        if (!unit.isEmpty()) {
            s.unit(unit);
        }
        return (SliderSetting)((SliderSetting)s.group(group)).visibleWhen(visible);
    }

    private <S extends Setting> S add(S setting, SettingStyle owner) {
        setting.ownedBy(owner);
        this.all.add(setting);
        return setting;
    }

    boolean isModified() {
        if (!this.modifiedKnown) {
            this.modified = false;
            for (Setting s : this.all) {
                JsonElement d = this.defaults.get(s);
                if (d == null || d.equals(s.toJson())) continue;
                this.modified = true;
                break;
            }
            this.modifiedKnown = true;
        }
        return this.modified;
    }

    List<Setting> placementSettings() {
        ArrayList<Setting> out = new ArrayList<Setting>();
        out.add(this.placement);
        out.add(this.offsetX);
        out.add(this.offsetY);
        out.add(this.offsetZ);
        out.add(this.pitch);
        out.add(this.yaw);
        out.add(this.roll);
        out.add(this.size);
        out.add(this.fov);
        out.add(this.leftHanded);
        return out;
    }

    void copyPlacementFrom(WeaponSettings other) {
        List<Setting> mine = this.placementSettings();
        List<Setting> theirs = other.placementSettings();
        for (int i = 0; i < mine.size(); ++i) {
            mine.get(i).fromJson(theirs.get(i).toJson());
        }
    }

    void resetPlacement() {
        for (Setting s : this.placementSettings()) {
            s.reset();
        }
    }

    WeaponOptions.Finish effectiveFinish() {
        if (this.finish == null) {
            return WeaponOptions.Finish.STEEL_POLISHED;
        }
        WeaponOptions.Finish f = this.finish.get();
        return f == WeaponOptions.Finish.CUSTOM ? this.customBlade.get().finish : f;
    }

    static String prefixOf(WeaponDef def) {
        return def.isImported() ? "imported" : def.id.toLowerCase(Locale.ROOT);
    }
}


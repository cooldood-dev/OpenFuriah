/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.ItemFishingRod
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.HitConfirmer;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.popup.Popover;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.hit.HitContext;
import com.furiah.visuals.module.hit.HitMeasurer;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.weapons.ArmRenderer;
import com.furiah.visuals.module.weapons.BowDraw;
import com.furiah.visuals.module.weapons.ChainsawSound;
import com.furiah.visuals.module.weapons.Clip;
import com.furiah.visuals.module.weapons.ClipLibrary;
import com.furiah.visuals.module.weapons.FirstPersonRenderer;
import com.furiah.visuals.module.weapons.GripSetupWidget;
import com.furiah.visuals.module.weapons.Inspects;
import com.furiah.visuals.module.weapons.PageRow;
import com.furiah.visuals.module.weapons.PixelImport;
import com.furiah.visuals.module.weapons.PixelMesh;
import com.furiah.visuals.module.weapons.Pose;
import com.furiah.visuals.module.weapons.Rig;
import com.furiah.visuals.module.weapons.StylePickerWidget;
import com.furiah.visuals.module.weapons.ThirdPerson;
import com.furiah.visuals.module.weapons.VanillaView;
import com.furiah.visuals.module.weapons.ViewModels;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponCardsWidget;
import com.furiah.visuals.module.weapons.WeaponCategoryWidget;
import com.furiah.visuals.module.weapons.WeaponCheck;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponFx;
import com.furiah.visuals.module.weapons.WeaponHooks;
import com.furiah.visuals.module.weapons.WeaponIcons;
import com.furiah.visuals.module.weapons.WeaponImport;
import com.furiah.visuals.module.weapons.WeaponImportWidget;
import com.furiah.visuals.module.weapons.WeaponLibrary;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponPreviewWidget;
import com.furiah.visuals.module.weapons.WeaponRenderer;
import com.furiah.visuals.module.weapons.WeaponRule;
import com.furiah.visuals.module.weapons.WeaponRulesSetting;
import com.furiah.visuals.module.weapons.WeaponRulesWidget;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponShader;
import com.furiah.visuals.module.weapons.WeaponStyleSetting;
import com.furiah.visuals.module.weapons.WeaponViews;
import com.furiah.visuals.module.weapons.WeaponWheel;
import com.furiah.visuals.module.weapons.WeaponWheelContent;
import com.furiah.visuals.module.weapons.WheelIcons;
import com.furiah.visuals.module.weapons.WheelSettings;
import com.furiah.visuals.module.weapons.WheelSlotsSetting;
import com.furiah.visuals.module.weapons.WheelTryWidget;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.KeyBindSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import com.furiah.visuals.setting.SliderSetting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

public final class WeaponsModule
extends Module {
    static final boolean CUSTOM_WIDGETS = true;
    final WeaponLibrary library;
    final WeaponRulesSetting rules;
    private final Map<String, WeaponSettings> settings = new LinkedHashMap<String, WeaponSettings>();
    private WeaponSettings importedSettings;
    private String selected = "vanilla";
    WeaponDef.Category category;
    final WeaponViews.Stage stage = new WeaponViews.Stage();
    private WeaponViews views;
    private boolean editing;
    private long editorSeen;
    final ModeSetting<WeaponOptions.WeaponStyle> style;
    final BooleanSetting pixelEffects;
    final ModeSetting<WeaponOptions.GlowStyle> glowStyle;
    final ModeSetting<WeaponOptions.PixelShading> pixelShading;
    final BooleanSetting switchAnimation;
    final BooleanSetting autoPixelate;
    final BooleanSetting otherPlayers;
    final SliderSetting otherDistance;
    final BooleanSetting icons;
    final BooleanSetting dropped;
    final ModeSetting<WeaponOptions.Enchant> enchant;
    final ModeSetting<WeaponOptions.AutoInspect> autoInspect;
    final SliderSetting autoEvery;
    final SliderSetting autoMin;
    final SliderSetting autoMax;
    final BooleanSetting autoNotSprinting;
    final BooleanSetting autoFirstPersonOnly;
    final BooleanSetting afterEquip;
    final SliderSetting afterEquipChance;
    final ModeSetting<WeaponOptions.KeyAgain> keyAgain;
    final SliderSetting inspectSpeed;
    final BooleanSetting cancelOnDamage;
    final BooleanSetting motionBlur;
    final BooleanSetting dualWield;
    final ModeSetting<WeaponOptions.DualSwings> dualSwings;
    final ModeSetting<WeaponOptions.Draw> draw;
    final BooleanSetting blockHit;
    final ModeSetting<WeaponOptions.EmptyHand> emptyHand;
    final BooleanSetting hideArms;
    final ModeSetting<WeaponOptions.AntiAliasing> antiAliasing;
    final ModeSetting<WeaponOptions.TextureSize> textureSize;
    final SliderSetting lodDistance;
    final WheelSettings wheelSettings;
    final WeaponWheelContent wheelContent;
    final WeaponWheel wheel;
    private WheelIcons wheelIcons;
    final ClipLibrary clips = new ClipLibrary(new File(FuriahsVisuals.instance.getDataDir(), "weapons/animations"));
    final Inspects inspects = new Inspects(this);
    final ChainsawSound chainsawSound = new ChainsawSound(this);
    private final HitMeasurer measurer = new HitMeasurer();
    private HitContext lastHit;
    private int lastHitTick = -1;
    private WeaponShader shaders;
    private WeaponRenderer renderer;
    private FirstPersonRenderer firstPerson;
    private ViewModels viewModels;
    private VanillaView vanillaView;
    private ThirdPerson thirdPerson;
    private WeaponIcons weaponIcons;
    private int ticks;
    private boolean pixelatedOnce;
    static boolean maskPass;
    private final Map<WeaponDef, boolean[]> importFiles = new WeakHashMap<WeaponDef, boolean[]>();
    static boolean itemsAsThemselves;
    private int vanillaDepth;
    private volatile String importMessage;
    private volatile boolean importError;
    static boolean forceSimpleForTest;
    static boolean timingForTest;
    private static long fpNanos;
    private static long fpMax;
    private static long tpNanos;
    private static long tpMax;
    private static int fpFrames;
    private static int tpDraws;
    static String tagHoverForTest;
    private String compareFrom;

    public WeaponsModule() {
        super("weapons", "Weapons", "High-quality 3D weapons in place of swords (or any item), with inspects and dual wield.", true);
        this.library = new WeaponLibrary(new File(FuriahsVisuals.instance.getDataDir(), "weapons"));
        AssetSource.addListener(new Runnable(){

            @Override
            public void run() {
                WeaponsModule.this.clips.reload();
                WeaponAssets.releaseAll();
            }
        });
        final WeaponsModule self = this;
        this.style = (ModeSetting)this.add(new WeaponStyleSetting(this, "style", "Weapon Style", "Every weapon in its smooth HD model or as 3D pixel art that fits Minecraft (a weapon can also have its own Style).").keywords("pixel", "pixelated", "voxel", "8-bit", "retro", "minecraft style", "hd", "pixel art", "style"));
        this.add(new PageRow("categories", "Categories", "Shows the weapons of one kind.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new WeaponCategoryWidget(self);
            }
        }).keywords("category", "knives", "swords", "polearms", "axes", "hammers", "bows", "modern", "magic", "imported"));
        this.rules = (WeaponRulesSetting)this.add(new WeaponRulesSetting(this).keywords("replace", "rules", "swords", "axes", "item", "name contains", "equip"));
        this.add(new PageRow("cards", "Weapons", "Every weapon: click one to see it and its settings, Equip to use it.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new WeaponCardsWidget(self);
            }
        }).keywords("weapon", "cards", "equip", "pick"));
        this.add(new PageRow("preview", "Preview", "The selected weapon in first person, third person, or alone.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new WeaponPreviewWidget(self);
            }
        }).keywords("preview", "first person", "third person", "model", "orbit", "zoom"));
        this.add(((PageRow)new PageRow("gripSetup", "Grip Setup", "Your imported weapon: where the fist holds it, how it is turned, its size, one or two hands, its animations.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new GripSetupWidget(self);
            }
        }).keywords("grip", "import", "imported", "obj", "custom weapon", "hands", "animations")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WeaponsModule.this.selectedDef().isImported();
            }
        }));
        for (WeaponDef weaponDef : this.library.all()) {
            if (weaponDef.isImported()) continue;
            WeaponSettings s = new WeaponSettings(this, weaponDef, WeaponSettings.prefixOf(weaponDef), this.owner(weaponDef.id, weaponDef.name));
            for (Setting x : s.all) {
                this.add(x);
            }
            this.settings.put(weaponDef.id, s);
        }
        this.importedSettings = new WeaponSettings(this, WeaponsModule.importedStandIn(), "imported", this.owner("imported", "Imported weapons"));
        for (Setting setting : this.importedSettings.all) {
            this.add(setting);
        }
        this.pixelEffects = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("pixel.effects", "Pixel Effects", "Pixelated weapons' own effects (swing trails, sparks, smoke, motes, glows) turn to pixel art too.", true).group("Pixelated")).keywords("pixel", "effects", "particles", "trail"));
        this.glowStyle = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.GlowStyle>("pixel.glowStyle", "Glow Style", "How a Pixelated weapon's glowing pixels glow.", WeaponOptions.GlowStyle.class, WeaponOptions.GlowStyle.PIXEL_HALO).group("Pixelated")).keywords("pixel", "glow", "halo", "bloom"));
        this.pixelShading = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.PixelShading>("pixel.shading", "Shading", "How light falls on a Pixelated weapon's faces.", WeaponOptions.PixelShading.class, WeaponOptions.PixelShading.VANILLA).group("Pixelated")).keywords("pixel", "lighting", "flat", "shading"));
        this.switchAnimation = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("pixel.switchAnimation", "Switch Animation", "In first person, a quick mosaic as the weapon changes style: its pixels grow, then the new style resolves.", true).group("Pixelated")).keywords("pixel", "mosaic", "transition", "switch"));
        this.add(((KeyBindSetting)new KeyBindSetting("pixel.key", "Toggle Weapon Style", "A key that switches Weapon Style between HD and Pixelated, with the island's notice (also in Options \u203a Controls).", new Supplier<KeyBinding>(){

            @Override
            public KeyBinding get() {
                return Keybinds.toggleWeaponStyle;
            }
        }).group("Pixelated")).keywords("pixel", "keybind", "hd", "style", "toggle"));
        this.autoPixelate = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("pixel.autoPixelate", "Auto-Pixelate Imported Models", "An imported OBJ model gets a Pixelated version of its own: voxels a thirty-second of a block, up to 32 colors in ramps, made once at import and kept in its folder (made again on Reload if the model or its size changed). Off: it stays HD in Pixelated (\"HD only\" on its card).", true).group("Pixelated")).keywords("pixel", "pixelate", "import", "obj", "voxel", "voxelize", "auto"));
        this.autoPixelate.addListener(new Runnable(){

            @Override
            public void run() {
                WeaponsModule.this.pixelatedOnce = false;
            }
        });
        this.otherPlayers = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("otherPlayers", "Other Players", "Shows weapons in other players' hands too, by your rules (only on your screen).", false).group("Show")).keywords("others", "players", "multiplayer"));
        this.otherDistance = (SliderSetting)this.add(((SliderSetting)new SliderSetting("otherDistance", "Other Players' Distance", "Up to how far away.", 8.0, 64.0, 32.0, 1.0).unit(" blocks").group("Show")).visibleWhen(WeaponsModule.on(this.otherPlayers)));
        this.icons = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("icons", "Hotbar & Inventory Icons", "Items that turn into a 3D weapon show an icon of it (the count and durability bar stay).", true).group("Show")).keywords("hotbar", "inventory", "icon"));
        this.dropped = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("dropped", "Dropped Items & Item Frames", "The 3D weapon on the ground and in item frames too.", false).group("Show")).keywords("item frame", "ground"));
        this.enchant = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.Enchant>("enchant", "Enchanted Weapons", "How an enchanted 3D weapon shimmers.", WeaponOptions.Enchant.class, WeaponOptions.Enchant.SHEEN).group("Show")).keywords("glint", "enchantment"));
        this.autoInspect = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.AutoInspect>("autoInspect", "Auto Inspect", "Inspects on their own now and then, when you're idle.", WeaponOptions.AutoInspect.class, WeaponOptions.AutoInspect.OFF).group("Inspect")).keywords("automatic", "idle"));
        this.autoEvery = (SliderSetting)this.add(((SliderSetting)new SliderSetting("autoEvery", "Every", "How often.", 5.0, 300.0, 45.0, 5.0).unit(" s").group("Inspect")).visibleWhen(WeaponsModule.is(this.autoInspect, WeaponOptions.AutoInspect.EVERY)));
        this.autoMin = (SliderSetting)this.add(((SliderSetting)new SliderSetting("autoMin", "At Least", "The shortest wait.", 20.0, 90.0, 20.0, 1.0).unit(" s").group("Inspect")).visibleWhen(WeaponsModule.is(this.autoInspect, WeaponOptions.AutoInspect.RANDOM)));
        this.autoMax = (SliderSetting)this.add(((SliderSetting)new SliderSetting("autoMax", "At Most", "The longest wait.", 20.0, 90.0, 90.0, 1.0).unit(" s").group("Inspect")).visibleWhen(WeaponsModule.is(this.autoInspect, WeaponOptions.AutoInspect.RANDOM)));
        BooleanSupplier auto = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WeaponsModule.this.autoInspect.get() != WeaponOptions.AutoInspect.OFF;
            }
        };
        this.autoNotSprinting = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("autoNotSprinting", "Not While Sprinting", "Auto inspects wait until you stop sprinting.", true).group("Inspect")).visibleWhen(auto));
        this.autoFirstPersonOnly = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("autoFirstPersonOnly", "Only In First Person", "Auto inspects only in first person.", true).group("Inspect")).visibleWhen(auto));
        this.afterEquip = (BooleanSetting)this.add(new BooleanSetting("afterEquip", "After Equipping", "A chance to inspect right after drawing a weapon.", false).group("Inspect"));
        this.afterEquipChance = (SliderSetting)this.add(((SliderSetting)new SliderSetting("afterEquipChance", "Chance", "How likely.", 0.0, 100.0, 30.0, 5.0).unit("%").group("Inspect")).visibleWhen(WeaponsModule.on(this.afterEquip)));
        this.keyAgain = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.KeyAgain>("keyAgain", "Key During An Inspect", "Pressing the inspect key while one plays.", WeaponOptions.KeyAgain.class, WeaponOptions.KeyAgain.RESTART).group("Inspect")).keywords("inspect key", "keybind", "f"));
        this.inspectSpeed = (SliderSetting)this.add(new SliderSetting("inspectSpeed", "Inspect Speed", "How fast inspects play.", 0.5, 1.5, 1.0, 0.05).unit("x").group("Inspect"));
        this.cancelOnDamage = (BooleanSetting)this.add(new BooleanSetting("cancelOnDamage", "Cancel When Hurt", "Taking damage stops an inspect.", true).group("Inspect"));
        this.motionBlur = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("motionBlur", "Motion Blur", "A soft afterimage on fast spins and flips.", true).group("Inspect")).keywords("afterimage", "blur"));
        this.dualWield = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("dualWield", "Dual Wield", "One-handed weapons in both hands (the left one is only for show: 1.8.9 has no off-hand).", false).group("Hands")).keywords("dual", "two weapons", "off hand", "akimbo"));
        this.dualSwings = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.DualSwings>("dualSwings", "Dual Swings", "Which hand swings.", WeaponOptions.DualSwings.class, WeaponOptions.DualSwings.ALTERNATE).group("Hands")).visibleWhen(WeaponsModule.on(this.dualWield)));
        this.draw = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.Draw>("draw", "Draw", "The draw when you switch to a weapon.", WeaponOptions.Draw.class, WeaponOptions.Draw.FULL).group("Hands")).keywords("equip", "switch"));
        this.blockHit = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("blockHit", "1.7-Style Block-Hit", "Swings still play over the guard while you block.", true).group("Hands")).keywords("block hit", "blockhit", "1.7", "old animations"));
        this.emptyHand = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.EmptyHand>("emptyHand", "Empty Left Hand", "The free left fist with one-handed weapons.", WeaponOptions.EmptyHand.class, WeaponOptions.EmptyHand.SPRINT_INSPECT).group("Hands")).keywords("left hand", "fist"));
        this.hideArms = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting("hideArms", "Hide Arms", "Only the weapons, floating.", false).group("Hands")).keywords("arms", "hands", "floating"));
        this.antiAliasing = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.AntiAliasing>("antiAliasing", "Anti-Aliasing", "First-person weapons are drawn at a higher resolution and smoothed down, so thin blades never shimmer.", WeaponOptions.AntiAliasing.class, WeaponOptions.AntiAliasing.X2).group("Quality")).keywords("aa", "smooth", "jagged"));
        this.textureSize = (ModeSetting)this.add(((ModeSetting)new ModeSetting<WeaponOptions.TextureSize>("textureSize", "Texture Size", "HD weapons' texture resolution (Pixelated ones have none).", WeaponOptions.TextureSize.class, WeaponOptions.TextureSize.K1).group("Quality")).keywords("resolution", "textures"));
        this.lodDistance = (SliderSetting)this.add(((SliderSetting)new SliderSetting("lodDistance", "Full Detail Within", "Past this distance, lighter models are used.", 4.0, 24.0, 8.0, 1.0).unit(" blocks").group("Quality")).keywords("lod", "level of detail"));
        this.add(((PageRow)new PageRow("import", "Import Your Own", "A model of your own: an OBJ (up to 150,000 triangles, textures up to 4096 pixels), or pixel art from Blockbench, a Java item model or MagicaVoxel: Import, Open Folder, Reload.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new WeaponImportWidget(self);
            }
        }).group("Import")).keywords("import", "obj", "model", "custom weapon", "folder", "reload", "own weapon", "blockbench", "bbmodel", "item model", "magicavoxel", "vox", "voxel", "pixel art"));
        this.wheelSettings = new WheelSettings(this);
        for (Setting x : this.wheelSettings.all) {
            this.add(x);
        }
        this.wheelContent = new WeaponWheelContent(this, this.wheelSettings);
        this.wheel = new WeaponWheel(this.wheelSettings, this.wheelContent);
        this.wheelSettings.freezeCamera.unavailableWhen(new Supplier<String>(){

            @Override
            public String get() {
                return WeaponHooks.turnHooked() ? null : "Another mod changes how the camera turns, so the mouse can't move the wheel's selector here: the scroll wheel picks";
            }
        });
        BooleanSupplier booleanSupplier = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return !WeaponsModule.this.editing();
            }
        };
        for (Setting s : this.getSettings()) {
            if (s == this.getEnabledSetting() || "View Model".equals(s.getGroup())) continue;
            s.visibleWhen(booleanSupplier);
        }
    }

    private static BooleanSupplier on(final BooleanSetting b) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return b.get();
            }
        };
    }

    private static <E extends Enum<E>> BooleanSupplier is(final ModeSetting<E> m, final E value) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return m.get() == value;
            }
        };
    }

    private static WeaponDef importedStandIn() {
        JsonObject o = new JsonObject();
        o.addProperty("id", "imported");
        o.addProperty("name", "Imported");
        return WeaponDef.bundled(o, "weapons/imported/");
    }

    private SettingStyle owner(final String id, final String name) {
        return new SettingStyle(){

            @Override
            public String styleName() {
                return name;
            }

            @Override
            public boolean isShown() {
                return id.equals(WeaponsModule.this.selectedSettingsId());
            }

            @Override
            public boolean isActive() {
                return this.isShown();
            }

            @Override
            public boolean isMultiple() {
                return false;
            }

            @Override
            public void show() {
                WeaponsModule.this.select(id.equals("imported") ? WeaponsModule.this.firstImportedId() : id);
            }

            @Override
            public String kind() {
                return "weapon";
            }

            @Override
            public String kinds() {
                return "weapons";
            }

            @Override
            public String searchGroup(String group) {
                return group == null ? name : name + " \u203a " + group;
            }

            @Override
            public boolean foundElsewhereByNameOnly() {
                return true;
            }
        };
    }

    private String firstImportedId() {
        List<WeaponDef> imported = this.library.imported();
        return imported.isEmpty() ? this.selected : imported.get((int)0).id;
    }

    private String selectedSettingsId() {
        WeaponDef d = this.library.get(this.selected);
        return d != null && d.isImported() ? "imported" : this.selected;
    }

    void select(String id) {
        if (this.library.get(id) != null) {
            this.selected = id;
        }
    }

    String selected() {
        return this.selected;
    }

    public String swingTrailSettingId() {
        WeaponSettings shown;
        WeaponDef def = this.library.get(this.selected);
        WeaponSettings weaponSettings = shown = def == null ? null : this.settingsOf(def);
        if (shown != null && shown.trail != null) {
            return shown.trail.getId();
        }
        for (Map.Entry<String, WeaponSettings> e : this.settings.entrySet()) {
            if (e.getValue().trail == null || this.library.get(e.getKey()) == null) continue;
            this.select(e.getKey());
            return e.getValue().trail.getId();
        }
        return null;
    }

    WeaponDef selectedDef() {
        WeaponDef d = this.library.get(this.selected);
        return d != null ? d : this.library.vanilla();
    }

    boolean equip(String id) {
        WeaponRule r = this.rules.selectedRule();
        boolean bow = this.isBowWeapon(id);
        if (r == null) {
            this.rules.add(WeaponRule.group(bow ? WeaponRule.Group.BOWS : WeaponRule.Group.SWORDS, id));
        } else {
            if (bow && !r.takesBows()) {
                return false;
            }
            if (!id.equals(r.weapon)) {
                this.wheelContent.remember(r);
            }
            this.rules.setWeapon(r, id);
        }
        this.select(id);
        return true;
    }

    boolean bowBlocked(String id) {
        WeaponRule r = this.rules.selectedRule();
        return r != null && this.isBowWeapon(id) && !r.takesBows();
    }

    static String seenKey(WeaponDef def) {
        return "card.weapon." + def.id;
    }

    static boolean showsNew(WeaponDef def) {
        return def.isNew && !MenuMemory.seen(WeaponsModule.seenKey(def));
    }

    void playDraw(WeaponDef def) {
        if (def == null) {
            return;
        }
        if (def.isVanilla()) {
            Minecraft.func_71410_x().func_175597_ag().func_78444_b();
            if (this.vanillaView != null) {
                this.vanillaView.reset();
            }
        } else if (this.viewModels != null) {
            this.viewModels.forceDraw();
        }
    }

    void preloadWheel() {
        for (WheelSlotsSetting.Slot slot : this.wheelSettings.slots.get()) {
            WeaponDef d = this.library.get(slot.weapon);
            if (d == null || d.isVanilla()) continue;
            WeaponAssets.of(d, WeaponAssets.Tier.CARD).request(256);
        }
    }

    WheelIcons wheelIcons() {
        this.ensureRenderers();
        if (this.wheelIcons == null) {
            this.wheelIcons = new WheelIcons(this, this.renderer);
        }
        return this.wheelIcons;
    }

    @Override
    public void onRenderOverlay(float partialTicks) {
        if (this.wheel.showing() && !this.wheel.inMenu) {
            this.wheel.renderer.drawBackdropHud();
        }
    }

    @Override
    public boolean onOverlayElement(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        return type == RenderGameOverlayEvent.ElementType.CROSSHAIRS && this.wheel.showing() && !this.wheel.inMenu;
    }

    @Override
    public void onRenderHud(float partialTicks) {
        if (this.wheel.showing() && !this.wheel.inMenu) {
            this.wheel.renderer.drawHud();
        }
    }

    String equippedId() {
        WeaponRule r = this.rules.selectedRule();
        return r == null ? null : r.weapon;
    }

    @Override
    public String summary() {
        String id = this.equippedId();
        WeaponDef d = id == null ? null : this.library.get(id);
        return d != null ? d.name : this.selectedDef().name;
    }

    String selectedRuleLabel(WeaponDef def) {
        WeaponRule r = this.rules.selectedRule();
        return r != null ? r.targetLabel() : (def.isBow() ? "a new rule for all bows" : "a new rule for all swords");
    }

    public List<WeaponDef> cardWeapons() {
        ArrayList<WeaponDef> out = new ArrayList<WeaponDef>();
        out.add(this.library.vanilla());
        out.addAll(this.bundledWeapons());
        return out;
    }

    int countIn(WeaponDef.Category c) {
        int n = 0;
        for (WeaponDef d : this.library.all()) {
            if (d.category != c) continue;
            ++n;
        }
        return n;
    }

    WeaponViews views() {
        this.ensureRenderers();
        if (this.views == null) {
            this.views = new WeaponViews(this, this.renderer);
        }
        return this.views;
    }

    float[] iconOf(WeaponDef def) {
        this.ensureRenderers();
        return this.weaponIcons.iconOf(def);
    }

    float[] iconOf(WeaponDef def, WeaponOptions.Finish finish) {
        this.ensureRenderers();
        return this.weaponIcons.iconOf(def, finish);
    }

    String previewProblem(WeaponDef def) {
        WeaponAssets a;
        if (!def.isVanilla() && (a = WeaponAssets.of(def, WeaponAssets.Tier.FULL)).state() == WeaponAssets.State.FAILED) {
            return def.name + " could not be loaded: " + a.error();
        }
        return "The preview can't be drawn here";
    }

    boolean previewInspect(WeaponDef def, String inspect) {
        this.stage.tab = WeaponViews.Tab.FIRST_PERSON;
        return this.views().previewInspect(this.stage, def, inspect);
    }

    boolean editing() {
        return this.editing && System.nanoTime() - this.editorSeen < 500000000L;
    }

    void setEditing(boolean on) {
        this.editing = on;
        this.editorSeen = System.nanoTime();
    }

    void editorShown() {
        long now = System.nanoTime();
        if (this.editing && now - this.editorSeen > 500000000L) {
            this.editing = false;
        }
        this.editorSeen = now;
    }

    WeaponDef shownWeapon(ItemStack held) {
        WeaponDef d;
        if (this.editing() && !(d = this.selectedDef()).isVanilla()) {
            return d;
        }
        return this.weaponFor(held);
    }

    boolean editorShowsOnScreen(WeaponDef def) {
        if (!def.isVanilla()) {
            return true;
        }
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        return p != null && p.func_70694_bm() != null && this.weaponFor(p.func_70694_bm()) == def;
    }

    void editorSwing() {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        if (p != null) {
            p.field_110158_av = -1;
            p.field_82175_bq = true;
        }
    }

    void editorBlock() {
        if (this.viewModels != null) {
            this.viewModels.guardUntil = this.viewModels.nanos() + 1200000000L;
        }
    }

    void editorDraw(WeaponDef def) {
        if (def.isVanilla()) {
            Minecraft.func_71410_x().func_175597_ag().func_78444_b();
        } else if (this.viewModels != null) {
            this.viewModels.forceDraw();
        }
    }

    boolean editorInspect(String inspect) {
        ViewModels.Hand hand = this.activeHand();
        return hand != null && this.inspects.play(hand, inspect);
    }

    int copyPlacementToAll(WeaponDef def) {
        WeaponSettings from = this.settingsOf(def);
        int n = 0;
        for (WeaponSettings s : this.settings.values()) {
            if (s == from) continue;
            s.copyPlacementFrom(from);
            ++n;
        }
        if (this.importedSettings != from && !this.library.imported().isEmpty()) {
            this.importedSettings.copyPlacementFrom(from);
            n += this.library.imported().size();
        }
        return n;
    }

    @Override
    public boolean previewsInWorld() {
        return true;
    }

    @Override
    public String getLoadWarning() {
        for (WeaponRule r : this.rules.get()) {
            if (this.library.get(r.weapon) != null) continue;
            String folder = r.weapon.startsWith("import:") ? r.weapon.substring("import:".length()) : r.weapon;
            return "Weapons: the preset uses an imported weapon you don't have (\"" + folder + "\" in config/furiahsvisuals/weapons), so its rule shows Vanilla";
        }
        return null;
    }

    WeaponSettings settingsOf(WeaponDef def) {
        if (def.isImported()) {
            return this.importedSettings;
        }
        WeaponSettings s = this.settings.get(def.id);
        return s != null ? s : this.settings.get("vanilla");
    }

    int textureSize() {
        return this.textureSize.get().pixels();
    }

    float time() {
        return (float)(GameClock.seconds() % 3600.0);
    }

    float clientTime() {
        return (float)(ClientClock.seconds() % 3600.0);
    }

    WeaponDef weaponFor(ItemStack stack) {
        WeaponRule r = this.rules.match(stack);
        if (r == null) {
            return null;
        }
        WeaponDef d = this.library.get(r.weapon);
        return d != null ? d : this.library.vanilla();
    }

    WeaponOptions.Finish ruleFinish(ItemStack stack, WeaponDef def) {
        WeaponRule r = this.rules.match(stack);
        if (r == null || r.finish == null || def == null || !def.id.equals(r.weapon)) {
            return null;
        }
        return WeaponOptions.Finish.of(r.finish);
    }

    boolean softGlow(WeaponRenderer.Look look) {
        if (!look.pixel || this.glowStyle.get() == WeaponOptions.GlowStyle.SOFT) {
            return true;
        }
        return look.settings == null || this.drawnAsHd(look.settings.def);
    }

    boolean drawnAsHd(WeaponDef def) {
        WeaponAssets px = WeaponAssets.of(def, WeaponAssets.Tier.PIXEL);
        return !px.ready() || px.pixelModel == null;
    }

    int importStyles(WeaponDef d) {
        boolean pixel;
        if (d == null || !d.isImported() || d.folder == null) {
            return 0;
        }
        boolean[] f = this.importFiles.get(d);
        if (f == null) {
            File px = new File(d.folder, "pixel" + File.separator + "pixel.json");
            String made = px.isFile() ? PixelImport.madeFrom(px) : null;
            f = new boolean[]{new File(d.folder, "model.obj").isFile(), px.isFile(), made != null && made.startsWith("model.obj ")};
            this.importFiles.put(d, f);
        }
        boolean bl = pixel = f[1] && (!f[2] || this.autoPixelate.get());
        return f[0] && !pixel ? 2 : (!f[0] && pixel ? 1 : 0);
    }

    String styleTag(WeaponDef d) {
        int only = this.importStyles(d);
        return only == 1 ? "Pixel only" : (only == 2 ? "HD only" : (this.pixelOf(d, WeaponOptions.StyleChoice.SECTION) ? "PX" : "HD"));
    }

    public void toggleStyle() {
        WeaponOptions.WeaponStyle next = this.style.get() == WeaponOptions.WeaponStyle.HD ? WeaponOptions.WeaponStyle.PIXELATED : WeaponOptions.WeaponStyle.HD;
        this.style.set(next);
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        if (wm != null) {
            wm.settingNotice("weapons.style", "Weapons: " + next.displayName);
        }
    }

    boolean pixelFor(ItemStack stack, WeaponDef def) {
        if (def == null || def.isVanilla()) {
            return false;
        }
        WeaponRule r = this.rules.match(stack);
        String own = r != null && def.id.equals(r.weapon) ? r.style : null;
        return this.pixelOf(def, WeaponOptions.StyleChoice.of(own));
    }

    boolean pixelOf(WeaponDef def, Boolean forced) {
        return this.pixelOf(def, forced == null ? WeaponOptions.StyleChoice.SECTION : (forced != false ? WeaponOptions.StyleChoice.PIXELATED : WeaponOptions.StyleChoice.HD));
    }

    boolean pixelOf(WeaponDef def, WeaponOptions.StyleChoice own) {
        WeaponOptions.StyleChoice mine;
        if (def == null || def.isVanilla()) {
            return false;
        }
        int only = this.importStyles(def);
        if (only != 0) {
            return only == 1;
        }
        if (own == WeaponOptions.StyleChoice.HD) {
            return false;
        }
        if (own == WeaponOptions.StyleChoice.PIXELATED) {
            return true;
        }
        WeaponSettings s = this.settingsOf(def);
        WeaponOptions.StyleChoice styleChoice = mine = s.style != null ? s.style.get() : WeaponOptions.StyleChoice.SECTION;
        if (mine != WeaponOptions.StyleChoice.SECTION) {
            return mine == WeaponOptions.StyleChoice.PIXELATED;
        }
        return this.style.get() == WeaponOptions.WeaponStyle.PIXELATED;
    }

    static boolean ownUseAnimation(ItemStack stack, WeaponDef def) {
        EnumAction a = stack.func_77975_n();
        return a == EnumAction.EAT || a == EnumAction.DRINK || a == EnumAction.BOW && (def == null || !def.isBow());
    }

    WeaponDef leftWeaponOf(WeaponDef def) {
        String id = this.settingsOf((WeaponDef)def).leftWeapon.get();
        if ("same".equals(id)) {
            return def;
        }
        WeaponDef d = this.library.get(id);
        return d == null || d.twoHanded ? def : d;
    }

    public String command(String[] args) {
        String action;
        String string = action = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : "";
        if (action.equals("reload")) {
            int n = this.clips.reload();
            WeaponImport.reload(this);
            String problems = this.clips.problems().isEmpty() ? "" : " Problems: " + String.join((CharSequence)"; ", this.clips.problems());
            return "Weapons: " + n + " animation clips read; reading the weapons folder again." + problems;
        }
        if (action.equals("play") && args.length > 1) {
            ViewModels.Hand hand = this.activeHand();
            if (hand == null) {
                return "Hold an item that a Weapons rule covers first.";
            }
            return this.inspects.playClip(hand, args[1]) ? "Playing " + args[1] + "." : "There is no clip called " + args[1] + ".";
        }
        if (action.equals("check")) {
            final List<WeaponDef> defs = this.bundledWeapons();
            WeaponAssets.runOnLoader(new Runnable(){

                @Override
                public void run() {
                    final List<String> lines = WeaponsModule.checkReport(defs);
                    Minecraft.func_71410_x().func_152344_a(new Runnable(){

                        @Override
                        public void run() {
                            for (String l : lines) {
                                FuriahsVisuals.chat(l);
                            }
                        }
                    });
                }
            });
            return "Weapons: checking " + defs.size() + " weapons in both styles...";
        }
        return "Usage: /furiah weapon reload | /furiah weapon play <clip> | /furiah weapon check";
    }

    List<WeaponDef> bundledWeapons() {
        ArrayList<WeaponDef> out = new ArrayList<WeaponDef>();
        for (WeaponDef d : this.library.all()) {
            if (d.isVanilla() || d.isImported()) continue;
            out.add(d);
        }
        return out;
    }

    static List<String> checkReport(List<WeaponDef> defs) {
        ArrayList<String> lines = new ArrayList<String>();
        int ok = 0;
        int noPixel = 0;
        for (WeaponDef d : defs) {
            WeaponCheck.Result r = WeaponCheck.check(d);
            if (r.problems.isEmpty()) {
                ++ok;
                lines.add(String.format(Locale.ROOT, "\u00a7a\u2714 \u00a7f%s\u00a77: HD and Pixelated OK (%d / %d triangles, built in %.1f ms)", d.name, r.triangles, r.farTriangles, Float.valueOf(r.buildMs)));
                continue;
            }
            if (!r.hasPixel) {
                ++noPixel;
            }
            lines.add("\u00a7c\u2718 \u00a7f" + d.name + "\u00a77: " + String.join((CharSequence)"; ", r.problems));
        }
        lines.add(ok == defs.size() ? "\u00a7aWeapons: " + ok + " weapons x 2 styles OK" : "\u00a7eWeapons: " + ok + " of " + defs.size() + " weapons OK in both styles" + (noPixel > 0 ? " (" + noPixel + " without a Pixelated variant)" : ""));
        return lines;
    }

    public List<String> clipNames() {
        return this.clips.names();
    }

    ViewModels.Hand dualLeftHand() {
        return this.viewModels == null ? null : this.viewModels.dualLeft();
    }

    boolean inspecting3p() {
        ViewModels.Hand h = this.activeHand();
        return h != null && h.anim.inspectWeight() > 0.0f;
    }

    float inspectWeight3p() {
        ViewModels.Hand h = this.activeHand();
        return h == null ? 0.0f : Clip.Ease.apply(3, h.anim.inspectWeight());
    }

    Pose inspectPose3p() {
        ViewModels.Hand h = this.activeHand();
        if (h == null) {
            return null;
        }
        return h.def != null && h.def.isVanilla() ? this.vanillaView.pose() : h.pose;
    }

    ThirdPerson thirdPerson() {
        this.ensureRenderers();
        return this.thirdPerson;
    }

    boolean icon(ItemStack stack, int x, int y, float zLevel) {
        if (!this.icons.get() || itemsAsThemselves) {
            return false;
        }
        this.ensureRenderers();
        return this.weaponIcons.draw(stack, x, y, zLevel);
    }

    static boolean usingOwnAnimation(EntityPlayerSP p, ItemStack stack, WeaponDef def) {
        if (stack == null) {
            return false;
        }
        if (stack.func_77973_b() instanceof ItemFishingRod && p.field_71104_cf != null) {
            return true;
        }
        if (p.func_71052_bv() > 0) {
            EnumAction a = stack.func_77975_n();
            return a == EnumAction.EAT || a == EnumAction.DRINK || a == EnumAction.BOW && (def == null || !def.isBow());
        }
        return false;
    }

    boolean isBowWeapon(String id) {
        WeaponDef d = this.library.get(id);
        return d != null && d.isBow();
    }

    private void ensureRenderers() {
        if (this.renderer == null) {
            this.shaders = new WeaponShader();
            this.renderer = new WeaponRenderer(this.shaders);
            this.renderer.module = this;
            this.firstPerson = new FirstPersonRenderer(this.renderer);
            this.viewModels = new ViewModels(this, this.firstPerson);
            this.viewModels.game = true;
            this.vanillaView = new VanillaView(this, this.viewModels);
            this.thirdPerson = new ThirdPerson(this, this.renderer);
            this.weaponIcons = new WeaponIcons(this, this.renderer);
            HitConfirmer confirmer = FuriahsVisuals.instance.getHitConfirmer();
            confirmer.addListener(new HitConfirmer.Listener(){

                @Override
                public void onConfirmedHit(HitConfirmer.Attack attack) {
                    WeaponsModule.this.confirmedHit();
                }
            });
        }
    }

    boolean firstPerson(ItemStack itemToRender, float pt) {
        Minecraft mc = Minecraft.func_71410_x();
        EntityPlayerSP p = mc.field_71439_g;
        if (p == null) {
            return false;
        }
        this.ensureRenderers();
        ItemStack held = p.func_70694_bm();
        WeaponDef def = this.shownWeapon(held);
        if (this.vanillaView.drawingCopy()) {
            this.vanillaView.head(mc, held, this.library.vanilla(), this.settingsOf(this.library.vanilla()), pt);
            ++this.vanillaDepth;
            return false;
        }
        if (def != null && def.isVanilla() && itemToRender != null && this.weaponFor(itemToRender) == def) {
            this.vanillaView.head(mc, held, def, this.settingsOf(def), pt);
            ++this.vanillaDepth;
            return false;
        }
        if (def != null && !def.isVanilla()) {
            if (WeaponsModule.usingOwnAnimation(p, held, def)) {
                return false;
            }
            return this.viewModels.render(mc, held, def, this.settingsOf(def), pt, maskPass, false);
        }
        WeaponDef leaving = this.weaponFor(itemToRender);
        if (leaving != null && !leaving.isVanilla()) {
            return this.viewModels.render(mc, held, leaving, this.settingsOf(leaving), pt, maskPass, true);
        }
        this.viewModels.reset();
        this.vanillaView.reset();
        return false;
    }

    void firstPersonEnd(float pt) {
        if (this.vanillaDepth > 0 && this.vanillaView != null) {
            --this.vanillaDepth;
            this.vanillaView.tail(Minecraft.func_71410_x(), this.settingsOf(this.library.vanilla()), pt);
        }
    }

    ViewModels.Hand activeHand() {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        if (p == null || this.viewModels == null) {
            return null;
        }
        WeaponDef def = this.shownWeapon(p.func_70694_bm());
        if (def == null) {
            return null;
        }
        if (def.isVanilla()) {
            return this.vanillaView.hand.def == def ? this.vanillaView.hand : null;
        }
        return this.viewModels.right.def == def ? this.viewModels.right : null;
    }

    @Override
    public void onAttack(EntityPlayer attacker, Entity target) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g == null) {
            return;
        }
        this.lastHit = this.measurer.measure(mc, mc.field_71439_g, target, GameClock.nanos());
        this.lastHitTick = mc.field_71439_g.field_70173_aa;
    }

    boolean swipeFromHit(float[] out) {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        if (this.lastHit == null || p == null || p.field_70173_aa != this.lastHitTick) {
            return false;
        }
        out[0] = this.lastHit.screenSwipeX;
        out[1] = this.lastHit.screenSwipeY;
        return true;
    }

    HitMeasurer measurer() {
        return this.measurer;
    }

    private void confirmedHit() {
        if (!this.isEnabled() || this.viewModels == null) {
            return;
        }
        this.chainsawSound.bite();
        ViewModels.Hand hand = this.activeHand();
        if (hand != null) {
            hand.hit();
        }
        if (hand != null && hand.settings != null && hand.settings.hitReaction.get()) {
            hand.motion.hit();
        }
    }

    int enchantMode(ItemStack stack) {
        if (stack == null || !stack.func_77962_s()) {
            return 0;
        }
        switch (this.enchant.get()) {
            case SHEEN: {
                return 1;
            }
            case VANILLA: {
                return 2;
            }
        }
        return 0;
    }

    @Override
    public void onWorldChange() {
        if (this.viewModels != null) {
            this.viewModels.reset();
        }
        this.chainsawSound.stopAll();
        this.lastHit = null;
    }

    @Override
    public void onClientTick() {
        if (!this.pixelatedOnce && this.autoPixelate.get()) {
            this.pixelatedOnce = true;
            WeaponImport.pixelateMissing(this);
        }
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g != null) {
            this.measurer.recordLook(mc.field_71439_g, GameClock.nanos());
            this.inspects.tick(mc);
        }
        this.chainsawSound.tick(mc);
        this.wheel.tick();
        if (++this.ticks % 20 == 0) {
            WeaponAssets.unpinAll();
            for (WeaponRule r : this.rules.get()) {
                WeaponDef d = this.library.get(r.weapon);
                if (d == null || d.isVanilla()) continue;
                WeaponAssets a = WeaponAssets.of(d, WeaponAssets.Tier.FULL);
                a.pinned = true;
                a.request(this.textureSize());
            }
            if (this.wheel.recentlyUsed()) {
                this.preloadWheel();
            }
        }
        if (this.ticks % 100 == 0) {
            WeaponAssets.collect();
        }
    }

    @Override
    public void onRenderWorld(float partialTicks) {
        Minecraft mc = Minecraft.func_71410_x();
        EntityPlayerSP p = mc.field_71439_g;
        if (p != null) {
            this.measurer.recordLook(p, GameClock.nanos());
            if (mc.field_71474_y.field_74320_O != 0) {
                this.ensureRenderers();
                ItemStack held = p.func_70694_bm();
                WeaponDef def = this.shownWeapon(held);
                if (def != null && def.isVanilla()) {
                    this.vanillaView.updateOnly(mc, held, def, this.settingsOf(def), partialTicks);
                } else if (def != null) {
                    this.viewModels.updateOnly(mc, held, def, this.settingsOf(def), partialTicks);
                }
            }
        }
        WeaponAssets.pump();
    }

    @Override
    public boolean drawsWithHudHidden() {
        return true;
    }

    @Override
    public Module.Notice getNotice() {
        if (WeaponHooks.broken()) {
            return new Module.Notice(WeaponHooks.brokenReason(), true);
        }
        if (!WeaponHooks.hooksIn()) {
            return new Module.Notice("Weapons can't hook into how Minecraft draws held items here (another mod changed it: " + WeaponHooks.missingHooks() + "), so it stays off and every item looks vanilla.", true);
        }
        if (this.firstPerson != null && this.firstPerson.failure() != null) {
            return new Module.Notice(this.firstPerson.failure(), false);
        }
        return null;
    }

    @Override
    protected void onDisable() {
        this.wheel.cancel(false);
        this.chainsawSound.stopAll();
        if (this.firstPerson != null) {
            this.firstPerson.release();
        }
    }

    float myChainPhase() {
        ViewModels.Hand h = this.activeHand();
        return h != null ? h.engine.phase : this.time() * 0.12f;
    }

    public void ruleWeaponForTest(String weapon) {
        this.rules.setWeapon(this.rules.get().get(0), weapon);
    }

    public void bowRuleForTest(String weapon) {
        for (WeaponRule r : this.rules.get()) {
            if (r.kind != WeaponRule.Kind.GROUP || r.group != WeaponRule.Group.BOWS) continue;
            this.rules.setWeapon(r, weapon);
            return;
        }
        this.rules.add(WeaponRule.group(WeaponRule.Group.BOWS, weapon));
    }

    public String bowForTest() {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        if (this.viewModels == null || p == null) {
            return "no view model";
        }
        BowDraw d = this.viewModels.right.bow;
        boolean using = p.func_71039_bw();
        int count = p.func_71052_bv();
        Object[] objectArray = new Object[8];
        objectArray[0] = using ? "using" : "not using";
        objectArray[1] = count;
        objectArray[2] = Float.valueOf(using ? BowDraw.charge(72000 - count) : 0.0f);
        objectArray[3] = Float.valueOf(d.pull());
        objectArray[4] = Float.valueOf(d.bend());
        objectArray[5] = d.nocked() ? "nocked" : "no arrow";
        objectArray[6] = Float.valueOf(d.handOn());
        objectArray[7] = d.releaseT >= 0.0f ? (d.fired ? ", shot" : ", let down") : "";
        return String.format(Locale.ROOT, "%s, use count %d (vanilla's charge %.2f), pull %.2f, bend %.2f, %s, hand on %.2f%s", objectArray);
    }

    public String otherBowForTest(EntityPlayer other) {
        WeaponDef def = this.weaponFor(other.func_70694_bm());
        float pull = ThirdPerson.bowPull(other, 0.0f);
        return String.format(Locale.ROOT, "%s, %s, use count %d, pull %.2f", def == null ? "no weapon" : def.id, other.func_71039_bw() ? "using" : "not using", other.func_71052_bv(), Float.valueOf(pull));
    }

    public void wheelKeyForTest(Boolean down) {
        this.wheel.testKey = down;
    }

    public String wheelForTest() {
        return this.wheel.describe();
    }

    public boolean wheelOpenForTest() {
        return this.wheel.isOpen();
    }

    public boolean wheelShowingForTest() {
        return this.wheel.showing();
    }

    public int wheelLitForTest() {
        return this.wheel.selected;
    }

    public int wheelPageForTest() {
        return this.wheel.page;
    }

    public String wheelRuleForTest() {
        WeaponRule r = this.wheelContent.targetRule();
        return r == null ? "none" : r.targetLabel() + " -> " + r.weapon + (r.finish != null ? " (" + r.finish + ")" : "");
    }

    public String wheelTargetForTest() {
        return this.wheelContent.target();
    }

    public String rulesForTest() {
        StringBuilder b = new StringBuilder();
        for (WeaponRule r : this.rules.get()) {
            b.append(b.length() == 0 ? "" : "; ").append(r.targetLabel()).append(" -> ").append(r.weapon);
        }
        return b.toString();
    }

    public boolean wheelMouseForTest(int button, boolean down, int wheelTurn) {
        return WeaponHooks.wheelMouse(button, down, wheelTurn);
    }

    public void wheelKeyInputForTest() {
        WeaponHooks.wheelKeyInput();
    }

    public boolean wheelTurnHookedForTest() {
        return WeaponHooks.turnHooked();
    }

    public void wheelSlotsForTest(String spec) {
        ArrayList<WheelSlotsSetting.Slot> list = new ArrayList<WheelSlotsSetting.Slot>();
        for (String part : spec.split(",")) {
            String[] p = part.trim().split(":");
            list.add(new WheelSlotsSetting.Slot(p[0], p.length > 1 ? p[1] : null));
        }
        this.wheelSettings.slots.setAll(list);
    }

    public String wheelSlotsJsonForTest() {
        return this.wheelSettings.slots.toJson().toString();
    }

    public String wheelLayoutForTest() {
        return this.wheel.renderer.layoutForTest();
    }

    public String wheelCostForTest() {
        return this.wheel.renderer.costForTest();
    }

    public String wheelPicturesForTest() {
        WheelIcons ic = this.wheelIcons();
        return String.format(Locale.ROOT, "%d drawn, %.3f ms", ic.lastDrawn, (double)ic.lastNanos / 1000000.0);
    }

    public boolean drawingForTest() {
        ViewModels.Hand h = this.activeHand();
        return h != null && h.anim.drawing();
    }

    public void wheelForgetForTest() {
        this.wheelContent.forgetForTest();
    }

    public void tryWheelForTest() {
        this.wheel.openInMenu();
        Popovers.open(new WheelTryWidget.TryPopover(this), 0.0f, 0.0f, 10.0f, 10.0f);
    }

    public void tryWheelPointForTest(float x, float y) {
        this.wheel.pointSelector(x, y);
    }

    public void tryWheelClickForTest(int button) {
        Popover p = Popovers.current();
        if (p != null) {
            p.mouseDown(0.0f, 0.0f, button);
        }
    }

    public KeyBindSetting wheelKeySettingForTest() {
        return this.wheelSettings.key;
    }

    public boolean readyForTest(String weapon) {
        WeaponDef d = this.library.get(weapon);
        if (d == null || d.isVanilla()) {
            return true;
        }
        WeaponAssets a = WeaponAssets.of(d, WeaponAssets.Tier.FULL);
        a.request(this.textureSize());
        if (a.state() == WeaponAssets.State.FAILED) {
            throw new IllegalStateException("weapon " + weapon + " failed to load: " + a.error());
        }
        return a.ready();
    }

    public boolean pixelReadyForTest(String weapon) {
        WeaponDef d = this.library.get(weapon);
        if (d == null || d.isVanilla()) {
            return true;
        }
        WeaponAssets a = WeaponAssets.of(d, WeaponAssets.Tier.PIXEL);
        a.request(0, true);
        if (a.state() == WeaponAssets.State.FAILED) {
            if (!"it has no Pixelated variant".equals(a.error())) {
                throw new IllegalStateException("weapon " + weapon + "'s Pixelated variant failed to load: " + a.error());
            }
            return true;
        }
        return a.ready();
    }

    public String pixelStatsForTest(String weapon) {
        WeaponAssets a;
        WeaponDef d = this.library.get(weapon);
        WeaponAssets weaponAssets = a = d == null ? null : WeaponAssets.of(d, WeaponAssets.Tier.PIXEL);
        if (a == null || !a.ready() || a.pixelLods[0] == null) {
            return weapon + ": no pixel model" + (a == null || a.error() == null ? "" : " (" + a.error() + ")");
        }
        PixelMesh near = a.pixelLods[0];
        PixelMesh far = a.pixelLods[1];
        float px = near.pixel;
        return String.format(Locale.ROOT, "%s: %d / %d triangles (%d without the shader), built in %.2f + %.2f ms, %.0f x %.0f x %.0f pixels, %d parts, icons %s/%s, %d KB on the graphics card", weapon, near.triangles, far == null ? 0 : far.triangles, near.bakedTriangles, (double)near.buildNanos / 1000000.0, far == null ? 0.0 : (double)far.buildNanos / 1000000.0, Float.valueOf((near.max[0] - near.min[0]) / px), Float.valueOf((near.max[1] - near.min[1]) / px), Float.valueOf((near.max[2] - near.min[2]) / px), near.parts.size(), a.pixelModel.icon != null ? "32" : "-", a.pixelModel.icon16 != null ? "16" : "-", a.gpuBytes() / 1024L);
    }

    public List<String> weaponCheckForTest() {
        return WeaponsModule.checkReport(this.bundledWeapons());
    }

    public List<String> finishesForTest(String id) {
        WeaponDef d = this.library.get(id);
        ArrayList<String> out = new ArrayList<String>();
        if (d != null) {
            for (String f : d.finishes) {
                WeaponOptions.Finish x = WeaponOptions.Finish.of(f);
                if (x == null) continue;
                out.add(x.name());
            }
        }
        return out;
    }

    public void resetSettingForTest(String id) {
        for (Setting s : this.getSettings()) {
            if (!s.getId().equals(id)) continue;
            s.reset();
            return;
        }
        throw new IllegalArgumentException("no setting " + id);
    }

    public String heldWeaponForTest() {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        WeaponDef d = p == null ? null : this.weaponFor(p.func_70694_bm());
        return d == null ? "none" : d.id;
    }

    public void setForTest(String id, String value) {
        JsonPrimitive v = value.equals("true") || value.equals("false") ? new JsonPrimitive(Boolean.valueOf(Boolean.parseBoolean(value))) : (value.matches("-?[0-9.]+") ? new JsonPrimitive((Number)Double.parseDouble(value)) : new JsonPrimitive(value));
        for (Setting s : this.getSettings()) {
            if (!s.getId().equals(id)) continue;
            s.fromJson((JsonElement)v);
            return;
        }
        throw new IllegalArgumentException("no setting " + id);
    }

    public void holdForTest(float[] pos, float[] tip, float[] edge, float[] shoulder, float[] scale) {
        this.holdForTest(pos, tip, edge, shoulder, scale, null);
    }

    public void holdForTest(float[] pos, float[] tip, float[] edge, float[] shoulder, float[] scale, float[] leftShoulder) {
        ViewModels.testHold = pos == null ? null : new WeaponDef.Hold(pos, tip, edge, scale == null ? 1.0f : scale[0], null, leftShoulder, 18.0f, false);
        ViewModels.testShoulder = shoulder;
        if (scale != null && scale.length > 2) {
            Rig.maxLean = -scale[1];
            ArmRenderer.FIST_Y = scale[2];
        }
    }

    public void resetForTest() {
        this.resetToDefaults();
    }

    public boolean inspectForTest(String inspect) {
        ViewModels.Hand hand = this.activeHand();
        if (hand != null && inspect.startsWith("#") && hand.def != null) {
            int i = Integer.parseInt(inspect.substring(1));
            if (i >= hand.def.inspects.size()) {
                return false;
            }
            inspect = hand.def.inspects.get(i);
        }
        return hand != null && this.inspects.play(hand, inspect);
    }

    public void swingForTest() {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        p.field_110158_av = -1;
        p.field_82175_bq = true;
    }

    public void blockForTest(boolean on) {
        ViewModels.testBlocking = on;
    }

    public boolean inspectingForTest() {
        ViewModels.Hand hand = this.activeHand();
        return hand != null && hand.anim.inspecting();
    }

    public void saveIconsForTest(File file) {
        try {
            if (this.weaponIcons != null) {
                this.weaponIcons.saveForTest(file);
            }
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.warn("Could not save the icon atlas", (Throwable)e);
        }
    }

    public List<String> inspectsForTest(String id) {
        WeaponDef d = this.library.get(id);
        return d == null ? Collections.emptyList() : d.inspects;
    }

    public void selectForTest(String id) {
        this.select(id);
    }

    public void selectRuleForTest(int index) {
        this.rules.select(index);
    }

    public void previewBlockForTest(boolean on) {
        this.stage.blocking = on;
    }

    public boolean equipForTest(String id) {
        return this.equip(id);
    }

    public void previewForTest(String tab, String stance, float zoom) {
        if (tab != null) {
            this.stage.tab = WeaponViews.Tab.valueOf(tab);
        }
        if (stance != null) {
            this.stage.stance = WeaponViews.Stance.valueOf(stance);
        }
        if (zoom > 0.0f) {
            this.stage.zoom = zoom;
        }
    }

    public boolean previewInspectForTest(String inspect) {
        return this.previewInspect(this.selectedDef(), inspect);
    }

    public void editorForTest(boolean on) {
        this.setEditing(on);
    }

    public void categoryForTest(String name) {
        this.category = "ALL".equals(name) ? null : WeaponDef.Category.valueOf(name);
    }

    public void ruleEditorForTest(String kind) {
        WeaponRulesWidget.testEditor = kind;
    }

    public String clipsForTest() {
        return this.clips.names().size() + " clips" + (this.clips.problems().isEmpty() ? "" : ", problems: " + this.clips.problems());
    }

    public int fxCountForTest() {
        return this.firstPerson == null ? -1 : this.firstPerson.fx.count();
    }

    public int chainsawPlayingForTest() {
        return this.chainsawSound.playingForTest();
    }

    public String fxForTest() {
        return this.firstPerson == null ? "" : this.firstPerson.fx.describe();
    }

    public void smokeForTest() {
        if (this.firstPerson != null) {
            for (int i = 0; i < 4; ++i) {
                this.firstPerson.fx.smoke(new float[]{0.0f, 0.0f, -1.2f}, new float[]{0.0f, 0.2f, 0.0f}, 1.0f, 2.5f);
            }
        }
    }

    void sayImport(String message, boolean error) {
        this.importError = error;
        this.importMessage = message;
    }

    String importMessage() {
        return this.importMessage;
    }

    boolean importError() {
        return this.importError;
    }

    static void noteFirstPerson(long nanos) {
        fpNanos += nanos;
        fpMax = Math.max(fpMax, nanos);
        ++fpFrames;
    }

    static void noteThirdPerson(long nanos) {
        tpNanos += nanos;
        tpMax = Math.max(tpMax, nanos);
        ++tpDraws;
    }

    public void timingForTest(boolean on) {
        timingForTest = on;
        tpMax = 0L;
        tpNanos = 0L;
        fpMax = 0L;
        fpNanos = 0L;
        tpDraws = 0;
        fpFrames = 0;
    }

    public String timingReportForTest() {
        return String.format(Locale.ROOT, "first person %.3f ms a frame (max %.3f, %d frames); third person %.3f ms a weapon (max %.3f, %d)", fpFrames == 0 ? 0.0 : (double)fpNanos / 1000000.0 / (double)fpFrames, (double)fpMax / 1000000.0, fpFrames, tpDraws == 0 ? 0.0 : (double)tpNanos / 1000000.0 / (double)tpDraws, (double)tpMax / 1000000.0, tpDraws);
    }

    static boolean simpleShading() {
        return OptiFineCompat.shadersActive() || forceSimpleForTest;
    }

    public void simpleForTest(boolean on) {
        forceSimpleForTest = on;
    }

    public void arcsForTest(boolean on) {
        ViewModels.testArcs = on;
    }

    public void tagHoverForTest(String id) {
        tagHoverForTest = id == null || id.isEmpty() ? null : id;
    }

    public void compareForTest(boolean on, float split) {
        if (on && this.selectedDef().isVanilla()) {
            for (WeaponDef d : this.library.all()) {
                if (d.isVanilla() || d.isImported()) continue;
                this.compareFrom = this.selected;
                this.select(d.id);
                break;
            }
        } else if (!on && this.compareFrom != null) {
            this.select(this.compareFrom);
            this.compareFrom = null;
        }
        this.stage.compare = on;
        if (split >= 0.0f) {
            this.stage.split(split);
        }
    }

    public float[] drawCompareHandleForColorCheck(float x, float y, float h, int accent) {
        return WeaponPreviewWidget.handleForColorCheck(x, y, h, accent);
    }

    public float[] drawStyleRingForColorCheck(float x, float y, float w, float h, int accent) {
        return StylePickerWidget.ringForColorCheck(x, y, w, h, accent);
    }

    public float[] drawStyleTagForColorCheck(float x, float y, int accent) {
        return WeaponCardsWidget.tagForColorCheck(x, y, accent);
    }

    public float[] drawNewPillForColorCheck(float x, float y, int accent) {
        return WeaponCardsWidget.newForColorCheck(x, y, accent);
    }

    public void importFileForTest(String path) {
        this.importMessage = null;
        String[] names = path.split("\\|");
        File[] files = new File[names.length];
        for (int i = 0; i < names.length; ++i) {
            files[i] = new File(names[i]);
        }
        WeaponImport.importFiles(this, files);
    }

    public void importReloadForTest() {
        this.importMessage = null;
        WeaponImport.reload(this);
    }

    public String lastImportForTest() {
        return WeaponImport.lastId;
    }

    public String importStylesForTest(String id) {
        WeaponDef d = this.library.get(id);
        return d == null ? "no weapon " + id : d.name + ": " + this.styleTag(d);
    }

    public String touchImportForTest(String id) {
        WeaponDef d = this.library.get(id);
        if (d == null || d.folder == null) {
            return "no weapon " + id;
        }
        for (String k : new String[]{"bbmodel", "json", "vox", "obj"}) {
            File f = new File(d.folder, k.equals("obj") ? "model.obj" : "pixel." + k);
            if (!f.isFile()) continue;
            f.setLastModified(System.currentTimeMillis());
            return "touched " + f.getName();
        }
        return "nothing to touch in " + d.folder.getName();
    }

    public String nameForTest(String id) {
        WeaponDef d = this.library.get(id);
        return d == null ? id : d.name;
    }

    public String categoryNameForTest(String id) {
        WeaponDef d = this.library.get(id);
        return d == null ? "" : d.categoryName();
    }

    public void hitForTest() {
        ViewModels.Hand h = this.activeHand();
        if (h != null) {
            h.hit();
        }
    }

    public float flareForTest() {
        return ViewModels.lastFlareForTest;
    }

    public String importPartsForTest(String id) {
        WeaponDef d = this.library.get(id);
        if (d == null || d.folder == null) {
            return "no weapon " + id;
        }
        try {
            JsonObject o = new JsonParser().parse(new String(Files.readAllBytes(new File(d.folder, "weapon.json").toPath()), StandardCharsets.UTF_8)).getAsJsonObject();
            StringBuilder sb = new StringBuilder("parts");
            for (String key : new String[]{"parts", "pivots"}) {
                JsonElement e;
                if (key.equals("pivots")) {
                    sb.append("; pivots");
                }
                if ((e = o.get(key)) == null || !e.isJsonObject()) continue;
                for (Map.Entry p : e.getAsJsonObject().entrySet()) {
                    sb.append(' ').append((String)p.getKey());
                    if (!key.equals("pivots") || !((JsonElement)p.getValue()).isJsonObject() || !((JsonElement)p.getValue()).getAsJsonObject().has("origin")) continue;
                    sb.append(((JsonElement)p.getValue()).getAsJsonObject().get("origin"));
                }
            }
            return sb.toString();
        }
        catch (IOException | RuntimeException e) {
            return "can't read its weapon.json: " + e;
        }
    }

    public String replaceImportForTest(String id, String path) {
        WeaponDef d = this.library.get(id);
        File from = new File(path);
        String kind = WeaponImport.kind(from.getName());
        if (d == null || d.folder == null || kind == null || !from.isFile()) {
            return "can't replace " + id + " with " + path;
        }
        try {
            File to = new File(d.folder, "pixel." + kind);
            Files.copy(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
            to.setLastModified(System.currentTimeMillis());
            return "replaced " + to.getName() + " of " + d.folder.getName() + " with " + from.getName();
        }
        catch (IOException e) {
            return "could not replace: " + e;
        }
    }

    public String importMessageForTest() {
        return (this.importError ? "[error] " : "[ok] ") + this.importMessage;
    }

    public void importGripForTest(String id, String spec) {
        WeaponDef def = this.library.get(id);
        if (def == null || def.folder == null) {
            this.sayImport("No imported weapon " + id, true);
            return;
        }
        try {
            JsonObject o;
            File f = new File(def.folder, "weapon.json");
            try (InputStreamReader r = new InputStreamReader((InputStream)new FileInputStream(f), StandardCharsets.UTF_8);){
                o = new JsonParser().parse((Reader)r).getAsJsonObject();
            }
            JsonObject g = o.getAsJsonObject("import");
            float[] turn = WeaponImport.floats(g, "turn", 3);
            block28: for (String kv : spec.split(",")) {
                String[] p = kv.split("=", 2);
                switch (p[0]) {
                    case "along": 
                    case "size": {
                        g.addProperty(p[0], (Number)Float.valueOf(Float.parseFloat(p[1])));
                        continue block28;
                    }
                    case "pitch": {
                        turn[0] = Float.parseFloat(p[1]);
                        continue block28;
                    }
                    case "spin": {
                        turn[1] = Float.parseFloat(p[1]);
                        continue block28;
                    }
                    case "roll": {
                        turn[2] = Float.parseFloat(p[1]);
                        continue block28;
                    }
                    case "hands": {
                        g.addProperty("hands", (Number)Integer.parseInt(p[1]));
                        continue block28;
                    }
                    case "set": {
                        g.addProperty("set", p[1]);
                        continue block28;
                    }
                }
            }
            g.add("turn", (JsonElement)WeaponImport.array(turn));
            WeaponImport.applyGrip(o);
            WeaponImport.write(f, o);
            this.library.reloadImported();
            this.sayImport("Saved the grip of " + def.name + " (" + spec + ")", false);
        }
        catch (IOException | RuntimeException e) {
            this.sayImport("Could not set the grip: " + e, true);
        }
    }

    public void shimmerForTest(float k) {
        WeaponFx.testShimmer = k;
    }

    public String memoryForTest() {
        return String.format(Locale.ROOT, "%d weapon asset set(s) loaded, %.1f MB on the graphics card", WeaponAssets.loadedCount(), (double)WeaponAssets.totalGpuBytes() / 1048576.0);
    }
}


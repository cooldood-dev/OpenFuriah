/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.command.ICommand
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 *  net.minecraftforge.client.ClientCommandHandler
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.FMLCommonHandler
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.common.Mod$EventHandler
 *  net.minecraftforge.fml.common.Mod$Instance
 *  net.minecraftforge.fml.common.event.FMLInitializationEvent
 *  net.minecraftforge.fml.common.event.FMLPreInitializationEvent
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.ConfigManager;
import com.furiah.visuals.core.EventHandler;
import com.furiah.visuals.core.FuriahCommand;
import com.furiah.visuals.core.HitConfirmer;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.core.ModuleManager;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.fx.kit.Comic;
import com.furiah.visuals.fx.kit.KitTextures;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.license.License;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.glow.GlowModule;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.motionblur.MotionBlurModule;
import com.furiah.visuals.module.particles.ParticlesModule;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.material.Matcaps;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingDefaults;
import com.furiah.visuals.setting.StringMapSetting;
import com.furiah.visuals.setting.TextSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.SoundSettings;
import java.io.File;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.command.ICommand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid="furiahsvisuals", name="Furiah's Visuals", version="1.3.0", clientSideOnly=true, acceptedMinecraftVersions="[1.8.9]", acceptableRemoteVersions="*", guiFactory="com.furiah.visuals.gui.FuriahGuiFactory")
public final class FuriahsVisuals {
    public static final String MODID = "furiahsvisuals";
    public static final String NAME = "Furiah's Visuals";
    public static final String VERSION = "1.3.0";
    public static final Logger LOG = LogManager.getLogger((String)"Furiah's Visuals");
    @Mod.Instance(value="furiahsvisuals")
    public static FuriahsVisuals instance;
    private final ModuleManager modules = new ModuleManager();
    private final HitConfirmer hitConfirmer = new HitConfirmer();
    private ConfigManager config;
    private final ModeSetting<Theme.Style> theme = new ModeSetting<Theme.Style>("theme", "Theme", "Look of this menu.", Theme.Style.class, Theme.Style.DARK);
    private final ColorSetting globalColor = ColorSetting.global("globalColor", "Global Color", "The color every effect set to Global uses.", ColorSetting.Mode.GRADIENT, -45096, -9806593, 1.0);
    private final BooleanSetting reduceFlashing = (BooleanSetting)new BooleanSetting("reduceFlashing", "Reduce Flashing", "No effect flashes the screen (Kill Effects' screen pulse stays off).", false).personal();
    private final SoundSettings sounds = new SoundSettings();
    private final TextSetting activePreset = new TextSetting("activePreset", "Active preset", "", "", 32);
    private final StringMapSetting menuMemory = new StringMapSetting("menu");
    private PresetManager presets;
    private WaterMarkModule watermark;
    private AmbienceModule ambience;
    private SkyModule sky;
    private KillEffectsModule killEffects;
    private UiModule ui;
    private File configDir;
    private boolean openMenuPending;
    private boolean openMoveHudPending;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        this.configDir = event.getModConfigurationDirectory();
        this.config = new ConfigManager(new File(this.configDir, "furiahsvisuals.json"), this.modules);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ColorSetting.setGlobal(this.globalColor);
        this.registerModules();
        this.config.addGeneral(this.theme);
        this.config.addGeneral(this.globalColor);
        this.config.addGeneral(this.reduceFlashing);
        for (Setting s : this.sounds.all()) {
            if (!s.isSaved()) continue;
            this.config.addGeneral(s);
        }
        ModSounds.init(this.sounds);
        this.config.addGeneralNotInPresets(this.activePreset);
        this.config.addGeneralNotInPresets(this.menuMemory);
        MenuMemory.attach(this.menuMemory);
        for (Setting s : MenuPrefs.all()) {
            this.config.addGeneralNotInPresets(s);
        }
        this.presets = new PresetManager(new File(this.configDir, "furiahsvisuals/presets"), this.config, this.modules, this.activePreset);
        for (Module m : this.modules.getModules()) {
            SettingDefaults.capture(m.getSettings());
        }
        SettingDefaults.capture(Arrays.asList(this.theme, this.globalColor, this.reduceFlashing));
        SettingDefaults.capture(Arrays.asList(this.sounds.all()));
        SettingDefaults.capture(MenuPrefs.all());
        this.config.onFirstStart(new Runnable(){

            @Override
            public void run() {
                for (Module m : FuriahsVisuals.this.modules.getModules()) {
                    if (m == FuriahsVisuals.this.watermark) continue;
                    m.setEnabled(false);
                }
                LOG.info("First start: every section is off but the WaterMark");
            }
        });
        this.config.load();
        this.config.attachListeners();
        this.watermark.connect(this.config, this.presets);
        Keybinds.register(this.modules);
        EventHandler handler = new EventHandler();
        MinecraftForge.EVENT_BUS.register((Object)handler);
        FMLCommonHandler.instance().bus().register((Object)handler);
        ClientCommandHandler.instance.func_71560_a((ICommand)new FuriahCommand());
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable(){

            @Override
            public void run() {
                FuriahsVisuals.this.config.saveIfDirty();
                FuriahsVisuals.this.watermark.shutdown();
            }
        }, "Furiah's Visuals config save"));
        Matcaps.prefetch();
        Comic.warmUp();
        KitTextures.warmUp();
        if (SelfTest.isRequested()) {
            SelfTest.start();
        }
        License.setListener(new License.Listener(){

            @Override
            public void packProgress(int percent) {
                if (FuriahsVisuals.this.watermark != null) {
                    FuriahsVisuals.this.watermark.licenseNotice("Downloading visuals " + percent + "%", false);
                }
            }

            @Override
            public void packReady() {
                if (FuriahsVisuals.this.watermark != null) {
                    FuriahsVisuals.this.watermark.licenseNotice("Visuals ready", true);
                }
            }
        });
        License.start(this.getDataDir());
    }

    private void registerModules() {
        this.modules.register(new TargetAuraModule());
        this.modules.register(new HitEffectModule());
        this.killEffects = new KillEffectsModule();
        this.modules.register(this.killEffects);
        this.modules.register(new LandingImpactModule());
        this.modules.register(new TrailsModule());
        this.modules.register(new WeaponsModule());
        this.modules.register(new GlowModule());
        this.modules.register(new ParticlesModule());
        this.ambience = new AmbienceModule();
        this.modules.register(this.ambience);
        this.sky = new SkyModule();
        this.modules.register(this.sky);
        this.modules.register(new MotionBlurModule());
        this.watermark = new WaterMarkModule();
        this.modules.register(this.watermark);
        this.ui = new UiModule();
        this.modules.register(this.ui);
        this.modules.register(new MiscModule());
    }

    public WaterMarkModule getWaterMark() {
        return this.watermark;
    }

    public UiModule getUi() {
        return this.ui;
    }

    public AmbienceModule getAmbience() {
        return this.ambience;
    }

    public SkyModule getSky() {
        return this.sky;
    }

    public KillEffectsModule getKillEffects() {
        return this.killEffects;
    }

    public BooleanSetting getReduceFlashing() {
        return this.reduceFlashing;
    }

    public boolean isReduceFlashing() {
        return this.reduceFlashing.get();
    }

    public SoundSettings getSounds() {
        return this.sounds;
    }

    public void toggleSoundMute() {
        this.sounds.mute.set(!this.sounds.mute.get());
        if (this.watermark != null) {
            this.watermark.soundMuteChanged(this.sounds.mute.get());
        }
    }

    public ModuleManager getModules() {
        return this.modules;
    }

    public HitConfirmer getHitConfirmer() {
        return this.hitConfirmer;
    }

    void onLocalAttack(EntityPlayer attacker, Entity target) {
        this.hitConfirmer.attack(target);
        Combat.attacked();
        this.modules.attack(attacker, target);
    }

    public ConfigManager getConfig() {
        return this.config;
    }

    public PresetManager getPresets() {
        return this.presets;
    }

    public File getDataDir() {
        return new File(this.configDir, MODID);
    }

    public ModeSetting<Theme.Style> getTheme() {
        return this.theme;
    }

    public ColorSetting getGlobalColor() {
        return this.globalColor;
    }

    public int setAllEffectsToGlobal() {
        int changed = 0;
        for (Module m : this.modules.getModules()) {
            for (Setting s : m.getSettings()) {
                ColorSetting c;
                if (!(s instanceof ColorSetting) || !(c = (ColorSetting)s).followsSetAll() || c.getMode() == ColorSetting.Mode.GLOBAL) continue;
                c.setMode(ColorSetting.Mode.GLOBAL);
                ++changed;
            }
        }
        return changed;
    }

    public void openMenu() {
        Minecraft.func_71410_x().func_147108_a((GuiScreen)new FuriahScreen(null));
    }

    public static void chat(String message) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g != null) {
            mc.field_71439_g.func_145747_a((IChatComponent)new ChatComponentText("\u00a7d[Furiah's Visuals] \u00a77" + message));
        }
    }

    public void openMenuNextTick() {
        this.openMenuPending = true;
    }

    void openMoveHudNextTick() {
        this.openMoveHudPending = true;
    }

    void tick() {
        if (this.openMenuPending) {
            this.openMenuPending = false;
            this.openMenu();
        }
        if (this.openMoveHudPending) {
            this.openMoveHudPending = false;
            this.ui.openMoveHud();
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraftforge.fml.client.registry.ClientRegistry
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.ModuleManager;
import com.furiah.visuals.license.License;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.weapons.WeaponsModule;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public final class Keybinds {
    public static final String CATEGORY = "key.categories.furiahsvisuals";
    public static KeyBinding openMenu;
    public static KeyBinding muteSounds;
    public static KeyBinding inspectWeapon;
    public static KeyBinding nextCrosshairProfile;
    public static KeyBinding weaponWheel;
    public static KeyBinding toggleSaturation;
    public static KeyBinding skinWheel;
    public static KeyBinding nextSkin;
    public static KeyBinding previousSkin;
    public static KeyBinding toggleWeaponStyle;
    public static KeyBinding toggleFullbright;
    private static final Map<Module, KeyBinding> TOGGLES;

    private Keybinds() {
    }

    static void register(ModuleManager modules) {
        openMenu = new KeyBinding("key.furiahsvisuals.menu", 54, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)openMenu);
        muteSounds = new KeyBinding("key.furiahsvisuals.mute", 0, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)muteSounds);
        inspectWeapon = new KeyBinding("key.furiahsvisuals.inspect", 33, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)inspectWeapon);
        nextCrosshairProfile = new KeyBinding("key.furiahsvisuals.crosshairProfile", 0, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)nextCrosshairProfile);
        weaponWheel = new KeyBinding("key.furiahsvisuals.wheel", 48, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)weaponWheel);
        toggleSaturation = new KeyBinding("key.furiahsvisuals.saturation", 0, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)toggleSaturation);
        skinWheel = new KeyBinding("key.furiahsvisuals.skinWheel", 0, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)skinWheel);
        nextSkin = new KeyBinding("key.furiahsvisuals.nextSkin", 0, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)nextSkin);
        previousSkin = new KeyBinding("key.furiahsvisuals.previousSkin", 0, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)previousSkin);
        toggleWeaponStyle = new KeyBinding("key.furiahsvisuals.weaponStyle", 0, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)toggleWeaponStyle);
        toggleFullbright = new KeyBinding("key.furiahsvisuals.fullbright", 0, CATEGORY);
        ClientRegistry.registerKeyBinding((KeyBinding)toggleFullbright);
        Map<String, Integer> saved = null;
        for (Module m : modules.getModules()) {
            KeyBinding toggle = new KeyBinding("Toggle " + m.getName(), 0, CATEGORY);
            ClientRegistry.registerKeyBinding((KeyBinding)toggle);
            TOGGLES.put(m, toggle);
            if (m.getLegacyNames().length <= 0) continue;
            if (saved == null) {
                saved = Keybinds.savedKeys();
            }
            Keybinds.carryOver(m, toggle, saved);
        }
        KeyBinding.func_74508_b();
    }

    private static void carryOver(Module m, KeyBinding toggle, Map<String, Integer> saved) {
        if (saved.containsKey("key_" + toggle.func_151464_g())) {
            return;
        }
        for (String old : m.getLegacyNames()) {
            Integer code = saved.get("key_Toggle " + old);
            if (code == null || code == 0) continue;
            toggle.func_151462_b(code.intValue());
            FuriahsVisuals.LOG.info("Key binding 'Toggle {}' carried over to 'Toggle {}'", new Object[]{old, m.getName()});
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static int carryOverForTest(Module m, Map<String, Integer> saved) {
        KeyBinding toggle = TOGGLES.get(m);
        int before = toggle.func_151463_i();
        try {
            toggle.func_151462_b(0);
            Keybinds.carryOver(m, toggle, saved);
            int n = toggle.func_151463_i();
            return n;
        }
        finally {
            toggle.func_151462_b(before);
        }
    }

    public static KeyBinding toggleOf(Module m) {
        return TOGGLES.get(m);
    }

    static String toggleNameForTest(Module m) {
        return TOGGLES.get(m).func_151464_g();
    }

    private static Map<String, Integer> savedKeys() {
        HashMap<String, Integer> out = new HashMap<String, Integer>();
        File file = new File(Minecraft.func_71410_x().field_71412_D, "options.txt");
        if (!file.isFile()) {
            return out;
        }
        try {
            for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                int colon = line.lastIndexOf(58);
                if (!line.startsWith("key_") || colon <= 4) continue;
                try {
                    out.put(line.substring(0, colon), Integer.parseInt(line.substring(colon + 1).trim()));
                }
                catch (NumberFormatException numberFormatException) {}
            }
        }
        catch (IOException | RuntimeException e) {
            FuriahsVisuals.LOG.debug("Could not read options.txt for the renamed key bindings", (Throwable)e);
        }
        return out;
    }

    private static void cycleSkin(int dir) {
        Module misc = FuriahsVisuals.instance.getModules().get("misc");
        if (misc instanceof MiscModule && misc.isEnabled()) {
            ((MiscModule)misc).skins.cycle(dir);
        }
    }

    static void handle(Minecraft mc) {
        Module misc;
        if (openMenu == null) {
            return;
        }
        while (openMenu.func_151468_f()) {
            if (mc.field_71462_r != null) continue;
            FuriahsVisuals.instance.openMenu();
        }
        while (muteSounds.func_151468_f()) {
            FuriahsVisuals.instance.toggleSoundMute();
        }
        if (!License.allowed()) {
            for (KeyBinding k : new KeyBinding[]{nextCrosshairProfile, toggleSaturation, nextSkin, previousSkin, toggleWeaponStyle, toggleFullbright}) {
                while (k.func_151468_f()) {
                }
            }
            for (KeyBinding k : TOGGLES.values()) {
                while (k.func_151468_f()) {
                }
            }
            return;
        }
        while (nextCrosshairProfile.func_151468_f()) {
            Module ui = FuriahsVisuals.instance.getModules().get("ui");
            if (!(ui instanceof UiModule) || !ui.isEnabled()) continue;
            ((UiModule)ui).nextCrosshairProfile();
        }
        while (toggleSaturation.func_151468_f()) {
            WaterMarkModule wm;
            misc = FuriahsVisuals.instance.getModules().get("misc");
            if (!(misc instanceof MiscModule)) continue;
            boolean on = ((MiscModule)misc).toggleSaturation();
            if (mc.field_71456_v != null) {
                mc.field_71456_v.func_110326_a("\u00a7dFuriah's Visuals \u00a78\u00bb \u00a7fSaturation " + (on ? "\u00a7aON" : "\u00a7cOFF"), false);
            }
            if ((wm = FuriahsVisuals.instance.getWaterMark()) == null) continue;
            wm.partSwitched("saturation", "Saturation", on);
        }
        while (nextSkin.func_151468_f()) {
            Keybinds.cycleSkin(1);
        }
        while (previousSkin.func_151468_f()) {
            Keybinds.cycleSkin(-1);
        }
        while (toggleWeaponStyle.func_151468_f()) {
            Module weapons = FuriahsVisuals.instance.getModules().get("weapons");
            if (!(weapons instanceof WeaponsModule)) continue;
            ((WeaponsModule)weapons).toggleStyle();
        }
        while (toggleFullbright.func_151468_f()) {
            misc = FuriahsVisuals.instance.getModules().get("misc");
            if (!(misc instanceof MiscModule)) continue;
            ((MiscModule)misc).fullbrightKey();
        }
        for (Map.Entry<Module, KeyBinding> e : TOGGLES.entrySet()) {
            while (e.getValue().func_151468_f()) {
                Module m;
                m.setEnabled(!(m = e.getKey()).isEnabled());
                if (mc.field_71456_v == null) continue;
                mc.field_71456_v.func_110326_a("\u00a7dFuriah's Visuals \u00a78\u00bb \u00a7f" + m.getName() + " " + (m.isEnabled() ? "\u00a7aON" : "\u00a7cOFF"), false);
            }
        }
    }

    static {
        TOGGLES = new LinkedHashMap<Module, KeyBinding>();
    }
}


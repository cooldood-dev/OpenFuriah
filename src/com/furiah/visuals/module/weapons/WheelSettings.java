/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.settings.KeyBinding
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.PageRow;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.module.weapons.WheelSlotsSetting;
import com.furiah.visuals.module.weapons.WheelTryWidget;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.KeyBindSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.settings.KeyBinding;

final class WheelSettings {
    static final String GROUP = "Weapon Wheel";
    final KeyBindSetting key = (KeyBindSetting)((Setting)new KeyBindSetting("wheel.key", "Weapon Wheel Key", "The key that opens the wheel (in Options \u203a Controls too).", new Supplier<KeyBinding>(){

        @Override
        public KeyBinding get() {
            return Keybinds.weaponWheel;
        }
    }).group("Weapon Wheel")).keywords("keybind", "hotkey", "bind", "key", "wheel", "weapon wheel", "open");
    final PageRow tryIt;
    final WheelSlotsSetting slots;
    final SliderSetting perPage;
    final ModeSetting<WeaponOptions.WheelMode> mode;
    final BooleanSetting quickSwap;
    final BooleanSetting freezeCamera;
    final BooleanSetting closeOnDamage;
    final ModeSetting<WeaponOptions.WheelTheme> theme;
    final ColorSetting background;
    final SliderSetting backgroundOpacity;
    final ColorSetting slotColor;
    final ColorSetting highlight;
    final BooleanSetting border;
    final BooleanSetting glass;
    final SliderSetting size;
    final SliderSetting hole;
    final SliderSetting gap;
    final ModeSetting<WeaponOptions.WheelIcons> icons;
    final ModeSetting<WeaponOptions.WheelLabels> labels;
    final BooleanSetting blur;
    final SliderSetting blurStrength;
    final List<Setting> all;

    WheelSettings(final WeaponsModule module) {
        this.tryIt = (PageRow)((PageRow)new PageRow("wheel.try", "Try It", "Opens the wheel here in the menu: move the mouse or scroll to light a weapon, click to pick it, right-click or Esc to close.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new WheelTryWidget(module);
            }
        }).group(GROUP)).keywords("preview", "test", "try", "weapon wheel");
        this.slots = (WheelSlotsSetting)((Setting)new WheelSlotsSetting(module).group(GROUP)).keywords("slots", "weapons", "finish", "add", "order", "reorder", "weapon wheel");
        this.perPage = (SliderSetting)((SliderSetting)new SliderSetting("wheel.perPage", "Slots Per Page", "With more slots than this, the wheel gets pages (dots under it); scrolling past the last slot turns the page.", 2.0, 12.0, 8.0, 1.0).group(GROUP)).keywords("pages", "page", "slots");
        this.mode = (ModeSetting)((ModeSetting)new ModeSetting<WeaponOptions.WheelMode>("wheel.mode", "Opens With", "Hold the key, or press it once.", WeaponOptions.WheelMode.class, WeaponOptions.WheelMode.HOLD).group(GROUP)).keywords("hold", "toggle", "press");
        this.quickSwap = (BooleanSetting)((BooleanSetting)((BooleanSetting)new BooleanSetting("wheel.quickSwap", "Quick Swap", "A short tap of the key (under 200 ms) goes straight back to your previous weapon, without the wheel.", true).group(GROUP)).keywords("tap", "previous", "last weapon", "swap back", "quick switch")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WheelSettings.this.mode.get() == WeaponOptions.WheelMode.HOLD;
            }
        });
        this.freezeCamera = (BooleanSetting)((BooleanSetting)new BooleanSetting("wheel.freezeCamera", "Freeze Camera While Open", "The mouse moves the wheel's selector instead of the camera. Off: the camera keeps turning and only the scroll wheel picks.", true).group(GROUP)).keywords("camera", "mouse", "look", "freeze", "selector");
        this.closeOnDamage = (BooleanSetting)((BooleanSetting)new BooleanSetting("wheel.closeOnDamage", "Close When Hurt", "Taking damage closes the wheel without changing anything.", false).group(GROUP)).keywords("damage", "hurt", "hit");
        this.theme = (ModeSetting)((ModeSetting)new ModeSetting<WeaponOptions.WheelTheme>("wheel.theme", "Look", "How the wheel looks.", WeaponOptions.WheelTheme.class, WeaponOptions.WheelTheme.MATCH).group(GROUP)).keywords("theme", "style", "glass", "minimal", "custom");
        BooleanSupplier custom = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WheelSettings.this.theme.get() == WeaponOptions.WheelTheme.CUSTOM;
            }
        };
        this.background = (ColorSetting)((ColorSetting)((ColorSetting)new ColorSetting("wheel.background", "Background", "The wheel's middle and the ring behind its slots.", ColorSetting.Mode.STATIC, -15395300, -14408146, 1.0).skipSetAll().group(GROUP)).keywords("background", "fill")).visibleWhen(custom);
        this.backgroundOpacity = (SliderSetting)((SliderSetting)((SliderSetting)new SliderSetting("wheel.backgroundOpacity", "Background Opacity", "How solid the background is.", 0.0, 100.0, 72.0, 1.0).unit("%").group(GROUP)).keywords("transparency", "alpha")).visibleWhen(custom);
        this.slotColor = (ColorSetting)((ColorSetting)((ColorSetting)new ColorSetting("wheel.slotColor", "Slots", "Each slot's fill.", ColorSetting.Mode.STATIC, -14013128, -12960180, 1.0).skipSetAll().group(GROUP)).keywords("slot color", "fill")).visibleWhen(custom);
        this.highlight = (ColorSetting)((ColorSetting)((ColorSetting)new ColorSetting("wheel.highlight", "Highlight", "The lit slot's glow and edge.", -45096).group(GROUP)).keywords("highlight", "accent", "selected", "glow")).visibleWhen(custom);
        this.border = (BooleanSetting)((BooleanSetting)((BooleanSetting)new BooleanSetting("wheel.border", "Border", "A thin edge around the wheel and its slots.", true).group(GROUP)).keywords("outline", "edge")).visibleWhen(custom);
        this.glass = (BooleanSetting)((BooleanSetting)((BooleanSetting)new BooleanSetting("wheel.glass", "Glass", "Frosted glass: the world shows through it, blurred (the island's glass).", false).group(GROUP)).keywords("frosted", "blur", "transparent")).visibleWhen(custom);
        this.size = (SliderSetting)((SliderSetting)new SliderSetting("wheel.size", "Size", "How tall the wheel is, against the screen's height (it shrinks to keep clear of the hotbar and the island).", 20.0, 60.0, 36.0, 1.0).unit("%").group(GROUP)).keywords("scale", "big", "small", "radius");
        this.hole = (SliderSetting)((SliderSetting)new SliderSetting("wheel.hole", "Inner Hole", "How big its middle is, against the whole wheel.", 25.0, 65.0, 44.0, 1.0).unit("%").group(GROUP)).keywords("center", "middle", "inner");
        this.gap = (SliderSetting)((SliderSetting)new SliderSetting("wheel.gap", "Gap Between Slots", "The space between two slots (pixels at 1080p).", 0.0, 16.0, 5.0, 1.0).unit(" px").group(GROUP)).keywords("spacing", "gap", "space");
        this.icons = (ModeSetting)((ModeSetting)new ModeSetting<WeaponOptions.WheelIcons>("wheel.icons", "Pictures", "How the wheel shows its weapons.", WeaponOptions.WheelIcons.class, WeaponOptions.WheelIcons.LIVE).group(GROUP)).keywords("icons", "3d", "models", "static", "live");
        this.labels = (ModeSetting)((ModeSetting)new ModeSetting<WeaponOptions.WheelLabels>("wheel.labels", "Names", "Where the weapons' names show.", WeaponOptions.WheelLabels.class, WeaponOptions.WheelLabels.CENTER).group(GROUP)).keywords("labels", "names", "text", "center");
        this.blur = (BooleanSetting)((BooleanSetting)new BooleanSetting("wheel.blur", "Blur Behind", "Blurs and dims the world behind the wheel (the island's glass blur).", true).group(GROUP)).keywords("blur", "dim", "background", "darken");
        this.blurStrength = (SliderSetting)((SliderSetting)((SliderSetting)new SliderSetting("wheel.blurStrength", "Blur Strength", "How much the world behind is blurred and dimmed.", 5.0, 100.0, 60.0, 5.0).unit("%").group(GROUP)).keywords("blur", "dim", "strength")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WheelSettings.this.blur.get();
            }
        });
        ArrayList list = new ArrayList();
        Collections.addAll(list, this.key, this.tryIt, this.slots, this.perPage, this.mode, this.quickSwap, this.freezeCamera, this.closeOnDamage, this.theme, this.background, this.backgroundOpacity, this.slotColor, this.highlight, this.border, this.glass, this.size, this.hole, this.gap, this.icons, this.labels, this.blur, this.blurStrength);
        this.all = Collections.unmodifiableList(list);
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.sound;

import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.NoteSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import com.furiah.visuals.sound.SoundTheme;
import java.util.function.BooleanSupplier;

public final class SoundSettings {
    private static final String[] KEYWORDS = new String[]{"sound", "sounds", "audio", "volume", "mute", "sfx"};
    public final BooleanSetting mute = (BooleanSetting)new BooleanSetting("soundMute", "Mute Mod Sounds", "Silences every sound of this mod, the menu's and the island's (Minecraft's own sounds stay). Also on a key (Options > Controls) and on the island's quick settings.", false).keywords(KEYWORDS);
    public final SliderSetting volume = (SliderSetting)new SliderSetting("soundVolume", "Volume", "How loud all of the mod's sounds are (Minecraft's Master volume applies on top).", 0.0, 100.0, 60.0, 1.0).unit("%").keywords(KEYWORDS);
    public final ModeSetting<SoundTheme> theme = (ModeSetting)new ModeSetting<SoundTheme>("soundTheme", "Sound Theme", "The same sounds in four voices: Soft (warm plops and chimes), Glass (bright pings and bells), Minimal (tiny dry clicks) or Creamy (deep, soft keystrokes, like creamy mechanical keyboard switches).", SoundTheme.class, SoundTheme.SOFT).keywords(KEYWORDS);
    public final NoteSetting creamyTip = new NoteSetting("soundCreamyTip", "Tip: try Typing sounds with this theme.");
    public final BooleanSetting gui = (BooleanSetting)new BooleanSetting("guiSounds", "Menu Sounds", "Sounds for this menu: opening it, pages, switches, sliders, picks, saving and errors.", true).keywords(KEYWORDS);
    public final SliderSetting guiVolume = (SliderSetting)new SliderSetting("guiVolume", "Menu Volume", "How loud the menu's sounds are.", 0.0, 100.0, 100.0, 1.0).unit("%").keywords(KEYWORDS);
    public final BooleanSetting sliderTicks = (BooleanSetting)new BooleanSetting("sliderTicks", "Slider Ticks", "Soft ticks while a slider or color moves, higher as its value rises.", true).keywords(KEYWORDS);
    public final BooleanSetting noResults = (BooleanSetting)new BooleanSetting("noResultsSound", "No-Results Sound", "A soft low tone when a search stops finding anything.", true).keywords(KEYWORDS);
    public final BooleanSetting hover = (BooleanSetting)new BooleanSetting("hoverSounds", "Hover Sounds", "A very faint tick when the mouse comes onto something you can click.", false).keywords(KEYWORDS);
    public final BooleanSetting typing = (BooleanSetting)new BooleanSetting("typingSounds", "Typing Sounds", "A soft tick for each key typed into a text field or the search (Creamy: a keystroke, never the same twice, Space, Enter and Backspace their own, and the key coming back up).", false).keywords("sound", "sounds", "audio", "keyboard", "keystroke", "typing");

    public SoundSettings() {
        BooleanSupplier menuOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return SoundSettings.this.gui.get();
            }
        };
        this.creamyTip.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return SoundSettings.this.theme.get() == SoundTheme.CREAMY;
            }
        });
        this.guiVolume.visibleWhen(menuOn);
        this.sliderTicks.visibleWhen(menuOn);
        this.noResults.visibleWhen(menuOn);
        this.hover.visibleWhen(menuOn);
        this.typing.visibleWhen(menuOn);
        this.volume.preview(SoundSettings.previewOf(Sfx.SELECT));
        this.theme.preview(new Runnable(){

            @Override
            public void run() {
                ModSounds.previewTheme();
            }
        });
        this.gui.preview(SoundSettings.previewOf(Sfx.CLICK));
        this.guiVolume.preview(SoundSettings.previewOf(Sfx.CLICK));
        this.sliderTicks.preview(SoundSettings.previewOf(Sfx.SLIDER_TICK));
        this.noResults.preview(SoundSettings.previewOf(Sfx.EMPTY));
        this.hover.preview(SoundSettings.previewOf(Sfx.HOVER));
        this.typing.preview(SoundSettings.previewOf(Sfx.KEY));
    }

    private static Runnable previewOf(final Sfx sfx) {
        return new Runnable(){

            @Override
            public void run() {
                ModSounds.previewGui(sfx);
            }
        };
    }

    public Setting[] all() {
        return new Setting[]{this.mute, this.volume, this.theme, this.creamyTip, this.gui, this.guiVolume, this.sliderTicks, this.noResults, this.hover, this.typing};
    }
}


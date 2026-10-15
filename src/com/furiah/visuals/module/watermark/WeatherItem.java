/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.BiomeGenBase
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.misc.MiscHooks;
import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.RollingText;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.data.WeatherService;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

final class WeatherItem
extends IslandItem {
    final ModeSetting<WeatherTint> tint;
    final ModeSetting<UnitText> unitText;
    private final RollingText temp = new RollingText();
    private IslandIcons.Icon icon = IslandIcons.Icon.CLOUD;
    private WeatherService.Kind kind = WeatherService.Kind.CLOUDS;
    private float celsius;
    private int shownTemp = Integer.MIN_VALUE;
    private boolean hasValue;
    private String condition = "";
    private float unitW;
    private int measuredPx;
    private String unitShown = "";
    private String measuredUnit = "";

    WeatherItem(WaterMarkModule wm) {
        super(wm, "weather", "Local Weather", "The weather: your city's real weather, or the world's.", IslandIcons.Icon.PARTLY);
        this.iconChoice(IslandIcons.Icon.PARTLY, IslandIcons.Icon.PARTLY, IslandIcons.Icon.THERMO).tip(IslandIcons.Icon.PARTLY, "The weather's own icon: sun or moon, clouds, rain, snow or storm").tip(IslandIcons.Icon.THERMO, "A thermometer");
        this.tint = (ModeSetting)this.option(new ModeSetting<WeatherTint>("weather.iconColor", "Icon Color", "The icon's color.", WeatherTint.class, WeatherTint.ACCENT).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WeatherItem.this.iconChoice.get() != null;
            }
        }));
        this.unitText = this.option(new ModeSetting<UnitText>("weather.unitText", "Unit Text", "What follows the temperature.", UnitText.class, UnitText.FULL));
        this.shared(wm.weatherSource);
        this.shared(wm.weatherUnits);
    }

    @Override
    void tick() {
        if (this.wm.weatherSource.get() == WaterMarkModule.WeatherSource.REAL) {
            WeatherService.Reading r = this.wm.weather().reading();
            if (r == null) {
                this.hasValue = false;
                this.icon = IslandIcons.Icon.CLOUD;
                this.kind = WeatherService.Kind.CLOUDS;
                this.condition = this.wm.city.isSet() ? this.wm.weather().status() : "Choose your city in WaterMark > Weather";
                this.setTemp(Integer.MIN_VALUE);
                return;
            }
            this.celsius = r.temperatureC;
            this.kind = r.kind();
            this.condition = WeatherItem.describe(this.kind) + " in " + (this.wm.city.getCity().isEmpty() ? "your city" : this.wm.city.getCity()) + "  \u00b7  " + this.wm.weather().status();
        } else {
            Minecraft mc = Minecraft.func_71410_x();
            WorldClient w = mc.field_71441_e;
            if (w == null || mc.field_71439_g == null) {
                this.hasValue = false;
                this.setTemp(Integer.MIN_VALUE);
                return;
            }
            BlockPos pos = new BlockPos((Entity)mc.field_71439_g);
            BiomeGenBase biome = w.func_180494_b(pos);
            float t = biome.func_180626_a(pos);
            this.celsius = t * 25.0f - 5.0f;
            boolean cold = t < 0.15f;
            WorldClient world = w;
            MiscHooks.real(new Runnable((World)world, cold){
                final /* synthetic */ World val$world;
                final /* synthetic */ boolean val$cold;
                {
                    this.val$world = world;
                    this.val$cold = bl;
                }

                @Override
                public void run() {
                    boolean day;
                    float angle = this.val$world.func_72826_c(1.0f);
                    boolean bl = day = angle < 0.26f || angle > 0.74f;
                    if (this.val$world.func_72911_I()) {
                        WeatherItem.this.kind = WeatherService.Kind.STORM;
                    } else if (this.val$world.func_72896_J()) {
                        WeatherItem.this.kind = this.val$cold ? WeatherService.Kind.SNOW : WeatherService.Kind.RAIN;
                    } else {
                        WeatherItem.this.kind = day ? WeatherService.Kind.SUN : WeatherService.Kind.MOON;
                    }
                }
            });
            this.condition = WeatherItem.describe(this.kind) + " in this world (" + biome.field_76791_y + ")";
        }
        this.hasValue = true;
        this.icon = WeatherItem.iconOf(this.kind);
        int shown = Math.round(this.wm.weatherUnits.get() == WaterMarkModule.Units.FAHRENHEIT ? this.celsius * 9.0f / 5.0f + 32.0f : this.celsius);
        this.setTemp(shown);
    }

    @Override
    String panelValue() {
        if (!this.hasValue) {
            return this.wm.weatherSource.get() == WaterMarkModule.WeatherSource.REAL && !this.wm.city.isSet() ? "Choose your city" : "No weather yet";
        }
        return this.shownTemp + (this.wm.weatherUnits.get() == WaterMarkModule.Units.FAHRENHEIT ? "\u00b0F " : "\u00b0C ") + WeatherItem.describe(this.kind);
    }

    @Override
    String panelDescription() {
        return "Local weather";
    }

    private void setTemp(int t) {
        if (t != this.shownTemp || this.temp.get().isEmpty()) {
            this.shownTemp = t;
            this.temp.set(t == Integer.MIN_VALUE ? "\u2014" : Integer.toString(t), t, this.wm.rolling());
        }
    }

    static IslandIcons.Icon iconOf(WeatherService.Kind kind) {
        switch (kind) {
            case SUN: {
                return IslandIcons.Icon.SUN;
            }
            case MOON: {
                return IslandIcons.Icon.MOON;
            }
            case RAIN: {
                return IslandIcons.Icon.RAIN;
            }
            case SNOW: {
                return IslandIcons.Icon.SNOW;
            }
            case STORM: {
                return IslandIcons.Icon.STORM;
            }
        }
        return IslandIcons.Icon.CLOUD;
    }

    private static String describe(WeatherService.Kind kind) {
        switch (kind) {
            case SUN: {
                return "Clear";
            }
            case MOON: {
                return "Clear night";
            }
            case RAIN: {
                return "Rain";
            }
            case SNOW: {
                return "Snow";
            }
            case STORM: {
                return "Thunderstorm";
            }
        }
        return "Clouds";
    }

    private int weatherColor(IslandStyle s) {
        int c;
        if (this.iconChoice.get() == IslandIcons.Icon.THERMO) {
            c = !this.hasValue ? -3550240 : (this.celsius < 0.0f ? -8402689 : (this.celsius < 15.0f ? -7347264 : (this.celsius < 26.0f ? -15043 : -38070)));
        } else {
            switch (this.kind) {
                case SUN: {
                    c = -15043;
                    break;
                }
                case MOON: {
                    c = -2695425;
                    break;
                }
                case RAIN: {
                    c = -10833665;
                    break;
                }
                case SNOW: {
                    c = -1838337;
                    break;
                }
                case STORM: {
                    c = -5010177;
                    break;
                }
                default: {
                    c = -3550240;
                }
            }
        }
        return IslandStyle.readable(c, s.light, s.glass);
    }

    private int color(IslandStyle s, float x) {
        switch (this.tint.get()) {
            case WEATHER: {
                return this.weatherColor(s);
            }
            case SOFT: {
                return s.paint(IslandStyle.Paint.SOFT, x);
            }
            case TEXT: {
                return s.paint(IslandStyle.Paint.TEXT, x);
            }
            case GLOBAL: {
                return s.paint(IslandStyle.Paint.GLOBAL, x);
            }
        }
        return s.paint(IslandStyle.Paint.ACCENT, x);
    }

    @Override
    void frame(float dt, IslandDraw d, IslandStyle s) {
        this.temp.update(dt);
    }

    private float iconSize(IslandStyle s) {
        return s.icon * 1.15f;
    }

    @Override
    float iconSpace(IslandStyle s) {
        return this.showsIcon() ? this.iconSize(s) + s.gap : 0.0f;
    }

    @Override
    float measure(IslandDraw d, IslandStyle s) {
        boolean f;
        boolean bl = f = this.wm.weatherUnits.get() == WaterMarkModule.Units.FAHRENHEIT;
        String unit = this.unitText.get() == UnitText.OFF ? "" : (this.unitText.get() == UnitText.DEGREE ? "\u00b0" : (f ? "\u00b0F" : "\u00b0C"));
        int px = d.pixels(s.small);
        if (px != this.measuredPx || !unit.equals(this.measuredUnit)) {
            this.measuredPx = px;
            this.measuredUnit = unit;
            this.unitShown = unit;
            this.unitW = unit.isEmpty() ? 0.0f : d.width(false, s.small, unit);
        }
        return this.iconSpace(s) + this.temp.width(d, false, s.font) + (this.hasValue ? this.unitW : 0.0f);
    }

    @Override
    void draw(IslandDraw d, IslandStyle s, float x, float cy) {
        if (this.showsIcon()) {
            float size = this.iconSize(s);
            IslandIcons.Icon shown = this.iconChoice.get() == IslandIcons.Icon.PARTLY ? this.icon : this.iconChoice.get();
            this.lastIconColor = this.color(s, x + size / 2.0f);
            d.icon(shown, x, cy - size / 2.0f, size, this.lastIconColor);
            x += size + s.gap;
        }
        this.temp.draw(d, false, s.font, x, cy, this.hasValue ? s.text : s.muted);
        if (this.hasValue && this.unitW > 0.0f) {
            d.text(false, s.small, this.unitShown, x + this.temp.width(d, false, s.font), d.middleTop(false, s.font, cy) + 1.0f, s.dim);
        }
    }

    @Override
    boolean hit(float mx, float my, float x, float cy, IslandStyle s, IslandItem.Hit hit) {
        hit.set(this, x - s.pad, cy - s.height / 2.0f, this.measure(this.wm.draw(), s) + s.pad * 2.0f, s.height, 0, this.condition, false);
        return true;
    }

    static enum UnitText implements Displayable
    {
        FULL("\u00b0C / \u00b0F", "The degree sign and the unit: 21\u00b0C"),
        DEGREE("\u00b0 only", "Only the degree sign: 21\u00b0"),
        OFF("Off", "Only the number: 21");

        private final String displayName;
        private final String description;

        private UnitText(String displayName, String description) {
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

    static enum WeatherTint implements Displayable
    {
        WEATHER("Weather", "Sun yellow, rain blue, snow white... (a thermometer shows how warm it is)"),
        ACCENT("Accent", "The island's accent"),
        SOFT("Soft", "The text color with a touch of the accent"),
        TEXT("Text", "The text color"),
        GLOBAL("Global", "The Global Color");

        private final String displayName;
        private final String description;

        private WeatherTint(String displayName, String description) {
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


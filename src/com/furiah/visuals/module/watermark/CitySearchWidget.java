/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.CitySetting;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.data.WeatherService;
import com.furiah.visuals.setting.TextSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

final class CitySearchWidget
extends Widget {
    private static final float FIELD_H = 20.0f;
    private static final float ROW = 20.0f;
    private final WaterMarkModule wm;
    private final CitySetting city;
    private float lastHeight = 76.0f;
    private String field = "";
    private boolean focused;
    private float caret;
    private boolean searching;
    private String message;
    private boolean messageError;
    private final List<WeatherService.Place> results = new ArrayList<WeatherService.Place>();
    private int hoverResult = -1;
    private long locateArmedUntil;
    private final Pill search = new Pill();
    private final Pill locate = new Pill();
    private final Pill clear = new Pill();
    private float fieldX;
    private float fieldY;
    private float fieldW;
    private float resultsY;

    CitySearchWidget(WaterMarkModule wm, CitySetting city) {
        this.wm = wm;
        this.city = city;
    }

    @Override
    public float height() {
        return this.lastHeight;
    }

    @Override
    public boolean isVisible() {
        return this.city.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        String status;
        this.caret += dt;
        this.wm.weather().pollCallbacks();
        long now = System.currentTimeMillis();
        boolean armed = now < this.locateArmedUntil;
        float cy = this.y + 4.0f;
        Ui.text("City", this.x, cy, 10.0f, Theme.TEXT);
        String current = this.city.isSet() ? this.city.getCity() : "Not set";
        String locLabel = armed ? "Click again to locate" : "Use my location";
        this.locate.layout(this.x + this.w - (Ui.width(locLabel, 8.8f) + 20.0f), cy - 3.0f, locLabel);
        float right = this.locate.x - 8.0f;
        if (this.city.isSet()) {
            this.clear.layout(right - (Ui.width("Clear", 8.8f) + 20.0f), cy - 3.0f, "Clear");
            right = this.clear.x - 8.0f;
        } else {
            this.clear.w = 0.0f;
        }
        float nameX = this.x + Ui.width("City", 10.0f) + 12.0f;
        Ui.text(Ui.ellipsize(current, 9.0f, right - nameX, this.city.isSet()), nameX, cy + 0.5f, 9.0f, this.city.isSet() ? accent : Theme.TEXT_MUTED);
        if (this.city.isSet()) {
            this.clear.draw("Clear", mx, my, dt, accent, false, true);
        }
        this.locate.draw(locLabel, mx, my, dt, accent, armed, true);
        String searchLabel = this.searching ? "Searching\u2026" : "Search";
        this.search.layout(this.x + this.w - (Ui.width(searchLabel, 8.8f) + 20.0f), cy += 22.0f, searchLabel);
        this.fieldX = this.x;
        this.fieldY = cy;
        this.fieldW = this.search.x - 8.0f - this.x;
        boolean overField = mx >= this.fieldX && mx < this.fieldX + this.fieldW && my >= this.fieldY && my < this.fieldY + 20.0f;
        Ui.surface(this.fieldX, this.fieldY, this.fieldW, 20.0f, 6.0f, overField || this.focused ? Theme.SURFACE_HOVER : Theme.SURFACE);
        if (this.focused) {
            Ui.accentOutline(this.fieldX, this.fieldY, this.fieldW, 20.0f, 6.0f, 0.9f, accent);
        } else {
            Ui.outline(this.fieldX, this.fieldY, this.fieldW, 20.0f, 6.0f, 0.9f, Theme.OUTLINE);
        }
        if (this.field.isEmpty() && !this.focused) {
            Ui.textMiddle("Search a city\u2026", this.fieldX + 8.0f, this.fieldY + 10.0f, 8.8f, Theme.TEXT_MUTED, false);
        } else {
            Ui.textMiddle(this.field, this.fieldX + 8.0f, this.fieldY + 10.0f, 8.8f, Theme.TEXT, false);
            if (this.focused && this.caret % 1.0f < 0.55f) {
                Ui.rect(this.fieldX + 8.0f + Ui.width(this.field, 8.8f) + 1.0f, this.fieldY + 4.5f, 0.8f, 11.0f, Theme.TEXT);
            }
        }
        this.search.draw(searchLabel, mx, my, dt, accent, true, !this.searching && this.field.trim().length() >= 2);
        this.resultsY = cy += 25.0f;
        this.hoverResult = -1;
        for (int i = 0; i < this.results.size(); ++i) {
            boolean over;
            WeatherService.Place pl = this.results.get(i);
            float ry = cy + (float)i * 20.0f;
            boolean bl = over = mx >= this.x - 4.0f && mx < this.x + this.w + 4.0f && my >= ry && my < ry + 20.0f - 2.0f;
            if (over) {
                this.hoverResult = i;
                Ui.roundRect(this.x - 4.0f, ry, this.w + 8.0f, 18.0f, 6.0f, Theme.SURFACE_HOVER);
            }
            Ui.textMiddle(Ui.ellipsize(pl.label(), 9.0f, this.w - 90.0f, false), this.x + 2.0f, ry + 9.0f, 9.0f, over ? Theme.TEXT : Theme.TEXT_DIM, false);
            String coords = String.format(Locale.ROOT, "%.2f, %.2f", pl.latitude, pl.longitude);
            Ui.textMiddle(coords, this.x + this.w - Ui.width(coords, 7.6f) - 2.0f, ry + 9.0f, 7.6f, Theme.TEXT_MUTED, false);
        }
        cy += (float)this.results.size() * 20.0f;
        int statusColor = Theme.TEXT_MUTED;
        if (this.message != null) {
            status = this.message;
            if (this.messageError) {
                statusColor = Theme.DANGER;
            }
        } else {
            status = armed ? "Asks geojs.io for your approximate location (from your IP address), once." : (this.city.isSet() ? "Weather: " + this.wm.weather().status() : "Only the city's coordinates are sent to Open-Meteo, every 15 minutes.");
        }
        Ui.text(Ui.ellipsize(status, 8.0f, this.w, false), this.x, cy + 1.0f, 8.0f, statusColor);
        this.lastHeight = (cy += 14.0f) - this.y;
    }

    private static String language() {
        String lang = Minecraft.func_71410_x().field_71474_y.field_74363_ab;
        return lang != null && lang.length() >= 2 ? lang.substring(0, 2).toLowerCase(Locale.ROOT) : "en";
    }

    private void startSearch() {
        final String query = this.field.trim();
        if (query.length() < 2 || this.searching) {
            return;
        }
        this.searching = true;
        this.message = null;
        this.wm.weather().search(query, CitySearchWidget.language(), new WeatherService.SearchCallback(){

            @Override
            public void done(List<WeatherService.Place> places, String error) {
                CitySearchWidget.this.searching = false;
                CitySearchWidget.this.results.clear();
                if (error != null) {
                    CitySearchWidget.this.message = error;
                    CitySearchWidget.this.messageError = true;
                } else if (places.isEmpty()) {
                    CitySearchWidget.this.message = "No city called \"" + query + "\" found";
                    CitySearchWidget.this.messageError = true;
                } else {
                    CitySearchWidget.this.results.addAll(places.subList(0, Math.min(6, places.size())));
                    CitySearchWidget.this.message = "Pick your city:";
                    CitySearchWidget.this.messageError = false;
                }
            }
        });
    }

    private void locate() {
        this.locateArmedUntil = 0L;
        this.message = "Locating\u2026";
        this.messageError = false;
        this.wm.weather().locateByIp(new WeatherService.SearchCallback(){

            @Override
            public void done(List<WeatherService.Place> places, String error) {
                if (error != null || places.isEmpty()) {
                    CitySearchWidget.this.message = error != null ? error : "Could not find your location";
                    CitySearchWidget.this.messageError = true;
                    return;
                }
                CitySearchWidget.this.choose(places.get(0));
            }
        });
    }

    private void choose(WeatherService.Place place) {
        this.city.set(place.label(), place.latitude, place.longitude);
        this.results.clear();
        this.field = "";
        this.message = "City set to " + place.label();
        this.messageError = false;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            if (!(!this.focused || mx >= this.fieldX && mx < this.fieldX + this.fieldW && my >= this.fieldY && my < this.fieldY + 20.0f)) {
                this.focused = false;
            }
            return false;
        }
        if (this.locate.contains(mx, my)) {
            if (System.currentTimeMillis() < this.locateArmedUntil) {
                this.locate();
            } else {
                this.locateArmedUntil = System.currentTimeMillis() + 4000L;
            }
            return true;
        }
        if (this.clear.w > 0.0f && this.clear.contains(mx, my)) {
            this.city.reset();
            this.message = null;
            return true;
        }
        if (this.search.contains(mx, my)) {
            this.startSearch();
            return true;
        }
        if (mx >= this.fieldX && mx < this.fieldX + this.fieldW && my >= this.fieldY && my < this.fieldY + 20.0f) {
            this.focused = true;
            this.caret = 0.0f;
            return true;
        }
        if (this.hoverResult >= 0 && this.hoverResult < this.results.size()) {
            this.choose(this.results.get(this.hoverResult));
            return true;
        }
        for (int i = 0; i < this.results.size(); ++i) {
            float ry = this.resultsY + (float)i * 20.0f;
            if (!(my >= ry) || !(my < ry + 20.0f - 2.0f)) continue;
            this.choose(this.results.get(i));
            return true;
        }
        this.focused = false;
        return false;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        if (!this.focused) {
            return false;
        }
        this.caret = 0.0f;
        if (key == 1) {
            this.focused = false;
        } else if (key == 28 || key == 156) {
            this.startSearch();
        } else if (key == 14) {
            this.field = this.field.isEmpty() ? this.field : this.field.substring(0, this.field.length() - 1);
        } else if (GuiScreen.func_175278_g((int)key)) {
            this.field = "";
        } else if (GuiScreen.func_175279_e((int)key)) {
            this.field = TextSetting.clean(this.field + GuiScreen.func_146277_j(), 64);
        } else if (c >= ' ' && c != '\u007f') {
            this.field = TextSetting.clean(this.field + c, 64);
        }
        return true;
    }

    @Override
    public boolean isFocused() {
        return this.focused;
    }

    @Override
    public void unfocus() {
        this.focused = false;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.locate.contains(mx, my)) {
            return "Finds your city from your IP address (geojs.io), after a second click";
        }
        if (this.hoverResult >= 0) {
            return "Use this city";
        }
        return this.contains(mx, my) ? this.city.getDescription() : null;
    }
}


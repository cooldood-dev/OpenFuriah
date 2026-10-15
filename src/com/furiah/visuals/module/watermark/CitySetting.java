/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.CitySearchWidget;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

final class CitySetting
extends Setting
implements HasWidget {
    private final WaterMarkModule wm;
    private String name = "";
    private double latitude = Double.NaN;
    private double longitude = Double.NaN;

    CitySetting(WaterMarkModule wm, String id, String name, String description) {
        super(id, name, description);
        this.wm = wm;
        this.personal();
    }

    @Override
    public Widget createWidget() {
        return new CitySearchWidget(this.wm, this);
    }

    String getCity() {
        return this.name;
    }

    double getLatitude() {
        return this.latitude;
    }

    double getLongitude() {
        return this.longitude;
    }

    boolean isSet() {
        return !Double.isNaN(this.latitude) && !Double.isNaN(this.longitude);
    }

    void set(String name, double latitude, double longitude) {
        if (!name.equals(this.name) || Double.compare(latitude, this.latitude) != 0 || Double.compare(longitude, this.longitude) != 0) {
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
            this.fireChanged();
        }
    }

    @Override
    public void reset() {
        this.set("", Double.NaN, Double.NaN);
    }

    @Override
    public JsonElement toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("name", this.name);
        if (this.isSet()) {
            o.addProperty("latitude", (Number)this.latitude);
            o.addProperty("longitude", (Number)this.longitude);
        }
        return o;
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json == null || !json.isJsonObject()) {
            return;
        }
        JsonObject o = json.getAsJsonObject();
        try {
            double lo;
            String n = o.has("name") ? o.get("name").getAsString() : "";
            double la = o.has("latitude") ? o.get("latitude").getAsDouble() : Double.NaN;
            double d = lo = o.has("longitude") ? o.get("longitude").getAsDouble() : Double.NaN;
            if (Double.isNaN(la) || Double.isNaN(lo) || Math.abs(la) > 90.0 || Math.abs(lo) > 180.0) {
                lo = Double.NaN;
                la = Double.NaN;
            }
            this.set(n, la, lo);
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }
}


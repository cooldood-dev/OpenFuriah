/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.furiah.visuals.hud;

import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;

public final class HudPosition
extends Setting {
    private boolean moved;
    private float anchorX;
    private float anchorY;
    private float offsetX;
    private float offsetY;

    public HudPosition(String id, String name) {
        super(id, name, "Where it sits (set in Move HUD).");
    }

    public boolean moved() {
        return this.moved;
    }

    public float x(float screenW, float w) {
        return HudPosition.inside(this.anchorX * screenW + this.offsetX - this.anchorX * w, screenW, w);
    }

    public float y(float screenH, float h) {
        return HudPosition.inside(this.anchorY * screenH + this.offsetY - this.anchorY * h, screenH, h);
    }

    private static float inside(float v, float screen, float size) {
        return size < screen ? Math.max(0.0f, Math.min(screen - size, v)) : v;
    }

    public String describe() {
        return this.moved ? String.format(Locale.ROOT, "anchor %.1f, %.1f, offset %.1f, %.1f", Float.valueOf(this.anchorX), Float.valueOf(this.anchorY), Float.valueOf(this.offsetX), Float.valueOf(this.offsetY)) : "not moved";
    }

    public void place(float left, float top, float w, float h, float screenW, float screenH) {
        float cx = (left + w / 2.0f) / Math.max(1.0f, screenW);
        float cy = (top + h / 2.0f) / Math.max(1.0f, screenH);
        float f = cx < 0.33333334f ? 0.0f : (this.anchorX = cx > 0.6666667f ? 1.0f : 0.5f);
        this.anchorY = cy < 0.33333334f ? 0.0f : (cy > 0.6666667f ? 1.0f : 0.5f);
        this.offsetX = left + this.anchorX * w - this.anchorX * screenW;
        this.offsetY = top + this.anchorY * h - this.anchorY * screenH;
        this.moved = true;
        this.fireChanged();
    }

    @Override
    public boolean showInMenu() {
        return false;
    }

    @Override
    public void reset() {
        if (this.moved) {
            this.moved = false;
            this.offsetY = 0.0f;
            this.offsetX = 0.0f;
            this.anchorY = 0.0f;
            this.anchorX = 0.0f;
            this.fireChanged();
        }
    }

    @Override
    public JsonElement toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("moved", Boolean.valueOf(this.moved));
        if (this.moved) {
            o.addProperty("anchorX", (Number)Float.valueOf(this.anchorX));
            o.addProperty("anchorY", (Number)Float.valueOf(this.anchorY));
            o.addProperty("offsetX", (Number)Float.valueOf(this.offsetX));
            o.addProperty("offsetY", (Number)Float.valueOf(this.offsetY));
        }
        return o;
    }

    @Override
    public void fromJson(JsonElement json) {
        this.moved = false;
        this.offsetY = 0.0f;
        this.offsetX = 0.0f;
        this.anchorY = 0.0f;
        this.anchorX = 0.0f;
        if (json == null || !json.isJsonObject()) {
            return;
        }
        JsonObject o = json.getAsJsonObject();
        try {
            if (o.has("moved") && o.get("moved").getAsBoolean()) {
                this.anchorX = HudPosition.clamp01(o.get("anchorX").getAsFloat());
                this.anchorY = HudPosition.clamp01(o.get("anchorY").getAsFloat());
                this.offsetX = o.get("offsetX").getAsFloat();
                this.offsetY = o.get("offsetY").getAsFloat();
                this.moved = true;
            }
        }
        catch (RuntimeException e) {
            this.moved = false;
        }
    }

    private static float clamp01(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }
}


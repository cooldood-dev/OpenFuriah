/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.particles.LibraryImageWidget;
import com.furiah.visuals.module.particles.ParticlesModule;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class LibraryImageSetting
extends Setting
implements HasWidget {
    private String name = "";
    private String checkedName;
    private String warnedName;
    private int checkedVersion = -1;

    public LibraryImageSetting(String id, String name, String description) {
        super(id, name, description);
    }

    public String get() {
        return this.name;
    }

    public void set(String image) {
        String v;
        String string = v = image == null ? "" : image;
        if (!v.equals(this.name)) {
            this.name = v;
            this.fireChanged();
        }
    }

    static ParticlesModule particles() {
        Module m = FuriahsVisuals.instance == null ? null : FuriahsVisuals.instance.getModules().get("particles");
        return m instanceof ParticlesModule ? (ParticlesModule)m : null;
    }

    public int texture() {
        ParticlesModule p = LibraryImageSetting.particles();
        if (p == null || this.name.isEmpty()) {
            return -1;
        }
        p.ensureLibrary();
        return p.imageTexture(this.name);
    }

    public String warnedForTest() {
        return this.warnedName;
    }

    public void warnIfMissing(String where, String instead) {
        ParticlesModule p = LibraryImageSetting.particles();
        if (p == null || this.name.isEmpty() || this.name.equals(this.warnedName)) {
            return;
        }
        int version = p.libraryVersion();
        if (this.name.equals(this.checkedName) && version == this.checkedVersion) {
            return;
        }
        this.checkedName = this.name;
        this.checkedVersion = version;
        p.ensureLibrary();
        if (!p.imageNames().contains(this.name)) {
            this.warnedName = this.name;
            FuriahsVisuals.chat(where + ": the image \u00a7f" + this.name + "\u00a77 isn't in the Particles section's image library any more; " + instead + ".");
        }
    }

    @Override
    public Widget createWidget() {
        return new LibraryImageWidget(this);
    }

    @Override
    public void reset() {
        this.set("");
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.name);
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            this.set(json.getAsString());
        }
    }
}


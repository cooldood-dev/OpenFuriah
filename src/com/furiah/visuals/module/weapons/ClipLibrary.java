/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.weapons.Clip;
import com.furiah.visuals.module.weapons.WeaponLibrary;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class ClipLibrary {
    static final String ROOT = "weapons/animations/";
    private final Map<String, Clip> clips = new LinkedHashMap<String, Clip>();
    private final List<String> problems = new ArrayList<String>();
    private final File overrides;

    ClipLibrary(File overrides) {
        this.overrides = overrides;
        this.reload();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int reload() {
        Object[] own;
        this.clips.clear();
        this.problems.clear();
        JsonObject index = WeaponLibrary.readJson("weapons/animations/index.json");
        if (index == null || !index.has("files")) {
            this.problems.add("animations/index.json is missing");
            if (AssetSource.ready()) {
                FuriahsVisuals.LOG.warn("Weapon animations: the index is missing from the mod's files");
            }
            return 0;
        }
        for (JsonElement f : index.getAsJsonArray("files")) {
            String file = f.getAsString();
            this.read(file, WeaponLibrary.readJson(ROOT + file));
        }
        Object[] objectArray = own = this.overrides == null ? null : this.overrides.listFiles();
        if (own != null) {
            Arrays.sort(own);
            for (Object f : own) {
                if (!((File)f).isFile() || !((File)f).getName().toLowerCase(Locale.ROOT).endsWith(".json")) continue;
                try (InputStreamReader r = new InputStreamReader((InputStream)new FileInputStream((File)f), StandardCharsets.UTF_8);){
                    JsonElement e = new JsonParser().parse((Reader)r);
                    this.read(((File)f).getName(), e != null && e.isJsonObject() ? e.getAsJsonObject() : null);
                }
                catch (IOException | RuntimeException ex) {
                    this.problems.add(((File)f).getName() + " can't be read (" + ex.getMessage() + ")");
                }
            }
        }
        return this.clips.size();
    }

    private void read(String file, JsonObject o) {
        if (o == null || !o.has("clips") || !o.get("clips").isJsonObject()) {
            this.problems.add(file + " is missing or not a clip file");
            return;
        }
        for (Map.Entry e : o.getAsJsonObject("clips").entrySet()) {
            try {
                Clip.Ease.takeUnknown();
                this.clips.put((String)e.getKey(), new Clip((String)e.getKey(), ((JsonElement)e.getValue()).getAsJsonObject()));
                List<String> eases = Clip.Ease.takeUnknown();
                if (eases.isEmpty()) continue;
                this.problems.add(file + ": clip " + (String)e.getKey() + " names easings that don't exist " + eases + " (inOutSine used)");
            }
            catch (RuntimeException ex) {
                this.problems.add(file + ": clip " + (String)e.getKey() + " (" + ex.getMessage() + ")");
                FuriahsVisuals.LOG.warn("Weapon animation {} in {} is invalid", new Object[]{e.getKey(), file, ex});
            }
        }
    }

    Clip get(String name) {
        return name == null ? null : this.clips.get(name);
    }

    boolean has(String name) {
        return this.clips.containsKey(name);
    }

    List<String> names() {
        return new ArrayList<String>(this.clips.keySet());
    }

    List<String> problems() {
        return Collections.unmodifiableList(this.problems);
    }

    Clip find(String suffix, String ... prefixes) {
        for (String p : prefixes) {
            Clip c;
            if (p == null || (c = this.clips.get(p + "_" + suffix)) == null) continue;
            return c;
        }
        return null;
    }

    List<Clip> swings(String prefix) {
        ArrayList<Clip> out = new ArrayList<Clip>();
        for (Map.Entry<String, Clip> e : this.clips.entrySet()) {
            if (!e.getKey().startsWith(prefix + "_swing_")) continue;
            out.add(e.getValue());
        }
        return out;
    }
}


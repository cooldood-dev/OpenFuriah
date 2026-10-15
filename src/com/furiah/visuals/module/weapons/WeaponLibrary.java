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
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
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
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class WeaponLibrary {
    static final String ROOT = "weapons/";
    static final String IMPORT_PREFIX = "import:";
    private final Map<String, WeaponDef> bundled = new LinkedHashMap<String, WeaponDef>();
    private final Map<String, WeaponDef> imported = new LinkedHashMap<String, WeaponDef>();
    private final WeaponDef vanilla = WeaponDef.vanilla();
    private final File importFolder;
    private final Map<String, String> importProblems = new LinkedHashMap<String, String>();
    private int version;

    WeaponLibrary(File importFolder) {
        this.importFolder = importFolder;
        this.loadBundled();
        this.reloadImported();
    }

    private void loadBundled() {
        JsonObject index = WeaponLibrary.readJson("weapons/index.json");
        if (index == null || !index.has("weapons") || !index.get("weapons").isJsonArray()) {
            if (AssetSource.ready()) {
                FuriahsVisuals.LOG.warn("The weapon index is missing from the mod's files; only Vanilla is available");
            }
            return;
        }
        for (JsonElement e : index.getAsJsonArray("weapons")) {
            String id = e.getAsString();
            JsonObject json = WeaponLibrary.readJson(ROOT + id + "/weapon.json");
            if (json == null) {
                FuriahsVisuals.LOG.warn("Weapon {} has no weapon.json in the mod's files", new Object[]{id});
                continue;
            }
            try {
                WeaponDef def = WeaponDef.bundled(json, ROOT + id + "/");
                this.bundled.put(def.id, def);
            }
            catch (RuntimeException ex) {
                FuriahsVisuals.LOG.warn("Weapon {} has an invalid weapon.json", new Object[]{id, ex});
            }
        }
    }

    void reloadBundled() {
        this.bundled.clear();
        this.loadBundled();
        ++this.version;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void reloadImported() {
        this.imported.clear();
        this.importProblems.clear();
        File[] dirs = this.importFolder.listFiles();
        if (dirs != null) {
            Arrays.sort(dirs, new Comparator<File>(){

                @Override
                public int compare(File a, File b) {
                    return a.getName().compareToIgnoreCase(b.getName());
                }
            });
            for (File dir : dirs) {
                File json;
                if (!dir.isDirectory() || !(json = new File(dir, "weapon.json")).isFile()) continue;
                try {
                    JsonObject o;
                    try (InputStreamReader r = new InputStreamReader((InputStream)new FileInputStream(json), StandardCharsets.UTF_8);){
                        o = new JsonParser().parse((Reader)r).getAsJsonObject();
                    }
                    o.addProperty("id", WeaponLibrary.importId(dir));
                    WeaponDef def = WeaponDef.imported(o, dir);
                    this.imported.put(def.id, def);
                }
                catch (IOException | RuntimeException e) {
                    this.importProblems.put(dir.getName(), "its weapon.json can't be read (" + e.getMessage() + ")");
                    FuriahsVisuals.LOG.warn("Imported weapon {} not loaded: {}", new Object[]{dir.getName(), e.toString()});
                }
            }
        }
        WeaponAssets.dropChanged(this.imported);
        ++this.version;
    }

    void replaceImported(WeaponDef def) {
        if (this.imported.containsKey(def.id)) {
            this.imported.put(def.id, def);
        }
    }

    static String importId(File dir) {
        return IMPORT_PREFIX + dir.getName().toLowerCase(Locale.ROOT);
    }

    File importFolder() {
        return this.importFolder;
    }

    Map<String, String> importProblems() {
        return Collections.unmodifiableMap(this.importProblems);
    }

    int version() {
        return this.version;
    }

    WeaponDef vanilla() {
        return this.vanilla;
    }

    WeaponDef get(String id) {
        if (id == null) {
            return null;
        }
        if ("vanilla".equals(id)) {
            return this.vanilla;
        }
        WeaponDef d = this.bundled.get(id);
        return d != null ? d : this.imported.get(id);
    }

    List<WeaponDef> all() {
        ArrayList<WeaponDef> out = new ArrayList<WeaponDef>(1 + this.bundled.size() + this.imported.size());
        out.add(this.vanilla);
        out.addAll(this.bundled.values());
        out.addAll(this.imported.values());
        return out;
    }

    List<WeaponDef> bundled() {
        return new ArrayList<WeaponDef>(this.bundled.values());
    }

    List<WeaponDef> imported() {
        return new ArrayList<WeaponDef>(this.imported.values());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static JsonObject readJson(String resource) {
        InputStream in = AssetSource.open(resource);
        if (in == null) {
            return null;
        }
        try {
            InputStreamReader r = new InputStreamReader(in, StandardCharsets.UTF_8);
            JsonElement e = new JsonParser().parse((Reader)r);
            JsonObject jsonObject = e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
            return jsonObject;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Could not read {}", new Object[]{resource, e});
            JsonObject jsonObject = null;
            return jsonObject;
        }
        finally {
            try {
                in.close();
            }
            catch (IOException iOException) {}
        }
    }
}


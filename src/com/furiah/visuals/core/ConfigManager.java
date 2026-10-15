/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.ModuleManager;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class ConfigManager {
    private static final int VERSION = 2;
    private static final long SAVE_DELAY_MS = 500L;
    private final File file;
    private final ModuleManager modules;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private boolean loading;
    private boolean dirty;
    private long lastChange;
    private int changeCount;
    private int migrateFrom;
    private boolean renamed;
    private boolean reshaped;
    private final List<Setting> general = new ArrayList<Setting>();
    private final List<Setting> notInPresets = new ArrayList<Setting>();
    private Runnable firstStart;
    private static int reading;

    public ConfigManager(File file, ModuleManager modules) {
        this.file = file;
        this.modules = modules;
    }

    public void addGeneral(Setting setting) {
        this.general.add(setting);
    }

    public void addGeneralNotInPresets(Setting setting) {
        this.general.add(setting);
        this.notInPresets.add(setting);
    }

    public void onFirstStart(Runnable firstStart) {
        this.firstStart = firstStart;
    }

    public List<Setting> presetGeneral() {
        ArrayList<Setting> out = new ArrayList<Setting>();
        for (Setting s : this.general) {
            if (this.notInPresets.contains(s)) continue;
            out.add(s);
        }
        return out;
    }

    public void attachListeners() {
        Runnable listener = new Runnable(){

            @Override
            public void run() {
                ConfigManager.this.markDirty();
            }
        };
        for (Module m : this.modules.getModules()) {
            for (Setting s : m.getSettings()) {
                s.addListener(listener);
            }
        }
        for (Setting s : this.general) {
            s.addListener(listener);
        }
    }

    public void markDirty() {
        ++this.changeCount;
        if (!this.loading) {
            this.dirty = true;
            this.lastChange = System.currentTimeMillis();
        }
    }

    public int changeCount() {
        return this.changeCount;
    }

    public boolean isLoading() {
        return this.loading;
    }

    public static boolean isReadingSettings() {
        return reading > 0;
    }

    public void tick() {
        if (this.dirty && System.currentTimeMillis() - this.lastChange >= 500L) {
            this.save();
        }
    }

    public void saveIfDirty() {
        if (this.dirty) {
            this.save();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void load() {
        File backup;
        File backup2;
        if (!this.file.isFile()) {
            FuriahsVisuals.LOG.info("No config at {}, using defaults", new Object[]{this.file});
            if (this.firstStart != null) {
                this.loading = true;
                ++reading;
                try {
                    this.firstStart.run();
                }
                finally {
                    this.loading = false;
                    --reading;
                }
            }
            this.save();
            return;
        }
        this.loading = true;
        ++reading;
        try (InputStreamReader reader = new InputStreamReader(Files.newInputStream(this.file.toPath(), new OpenOption[0]), StandardCharsets.UTF_8);){
            int version;
            JsonElement root = new JsonParser().parse((Reader)reader);
            if (root == null || !root.isJsonObject()) {
                throw new IOException("root is not a JSON object");
            }
            int n = version = root.getAsJsonObject().has("version") && root.getAsJsonObject().get("version").isJsonPrimitive() ? root.getAsJsonObject().get("version").getAsInt() : 1;
            if (version < 2) {
                this.migrateFrom = version;
            }
            JsonObject generalJson = root.getAsJsonObject().has("general") && root.getAsJsonObject().get("general").isJsonObject() ? root.getAsJsonObject().getAsJsonObject("general") : new JsonObject();
            for (Setting s : this.general) {
                if (!generalJson.has(s.getId())) continue;
                try {
                    s.fromJson(generalJson.get(s.getId()));
                }
                catch (RuntimeException e) {
                    FuriahsVisuals.LOG.warn("Ignoring invalid value for general.{}", new Object[]{s.getId()});
                }
            }
            JsonObject modulesJson = root.getAsJsonObject().has("modules") && root.getAsJsonObject().get("modules").isJsonObject() ? root.getAsJsonObject().getAsJsonObject("modules") : new JsonObject();
            for (Module m : this.modules.getModules()) {
                JsonObject moduleJson = ConfigManager.section(modulesJson, m);
                if (moduleJson == null) continue;
                if (!modulesJson.has(m.getId())) {
                    this.renamed = true;
                    FuriahsVisuals.LOG.info("Config: the section saved as '{}' is now '{}' ({})", new Object[]{ConfigManager.legacyKey(modulesJson, m), m.getId(), m.getName()});
                }
                for (Setting s : m.getSettings()) {
                    if (!s.isSaved() || !moduleJson.has(s.getId())) continue;
                    try {
                        s.fromJson(moduleJson.get(s.getId()));
                    }
                    catch (RuntimeException e) {
                        FuriahsVisuals.LOG.warn("Ignoring invalid value for {}.{}", new Object[]{m.getId(), s.getId()});
                    }
                }
                if (!ConfigManager.carryOver(m, moduleJson)) continue;
                this.reshaped = true;
                FuriahsVisuals.LOG.info("Config: carried the old settings of {} over to their new places", new Object[]{m.getName()});
            }
            FuriahsVisuals.LOG.info("Loaded config from {}", new Object[]{this.file});
        }
        catch (Exception e) {
            this.migrateFrom = 0;
            backup2 = new File(this.file.getParentFile(), this.file.getName() + ".broken");
            FuriahsVisuals.LOG.error("Could not read {}, keeping it as {} and using defaults", new Object[]{this.file, backup2.getName(), e});
            try {
                Files.copy(this.file.toPath(), backup2.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            catch (IOException root) {
                // empty catch block
            }
        }
        finally {
            this.loading = false;
            --reading;
        }
        boolean wasReshaped = this.reshaped;
        this.reshaped = false;
        if (wasReshaped && this.migrateFrom == 0 && !this.renamed) {
            backup2 = new File(this.file.getParentFile(), this.file.getName() + ".before-reshape");
            try {
                Files.copy(this.file.toPath(), backup2.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            catch (IOException e) {
                FuriahsVisuals.LOG.warn("Could not keep a copy of the old config as {}", new Object[]{backup2.getName()});
            }
            this.save();
        }
        boolean wasRenamed = this.renamed;
        this.renamed = false;
        if (wasRenamed && this.migrateFrom == 0) {
            backup = new File(this.file.getParentFile(), this.file.getName() + ".before-rename");
            try {
                Files.copy(this.file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            catch (IOException e) {
                FuriahsVisuals.LOG.warn("Could not keep a copy of the old config as {}", new Object[]{backup.getName()});
            }
            this.save();
        }
        if (this.migrateFrom > 0) {
            backup = new File(this.file.getParentFile(), this.file.getName() + ".v" + this.migrateFrom);
            try {
                Files.copy(this.file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            catch (IOException e) {
                FuriahsVisuals.LOG.warn("Could not keep a copy of the old config as {}", new Object[]{backup.getName()});
            }
            FuriahsVisuals.LOG.info("Migrated config from version {} to {} (old file kept as {})", new Object[]{this.migrateFrom, 2, backup.getName()});
            this.migrateFrom = 0;
            this.save();
        }
    }

    private JsonObject build(boolean forPreset) {
        JsonObject root = new JsonObject();
        JsonObject generalJson = new JsonObject();
        for (Setting s : this.general) {
            if (forPreset && this.notInPresets.contains(s)) continue;
            generalJson.add(s.getId(), s.toJson());
        }
        root.add("general", (JsonElement)generalJson);
        JsonObject modulesJson = new JsonObject();
        for (Module m : this.modules.getModules()) {
            JsonObject moduleJson = new JsonObject();
            for (Setting s : m.getSettings()) {
                if (!s.isSaved()) continue;
                moduleJson.add(s.getId(), s.toJson());
            }
            modulesJson.add(m.getId(), (JsonElement)moduleJson);
        }
        root.add("modules", (JsonElement)modulesJson);
        return root;
    }

    public JsonObject snapshot() {
        return this.build(true);
    }

    public static int version() {
        return 2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void apply(JsonObject preset) {
        ++reading;
        try {
            JsonObject generalJson = preset.has("general") && preset.get("general").isJsonObject() ? preset.getAsJsonObject("general") : new JsonObject();
            for (Setting s : this.general) {
                if (this.notInPresets.contains(s)) continue;
                ConfigManager.applyOne(s, generalJson, "general");
            }
            JsonObject modulesJson = preset.has("modules") && preset.get("modules").isJsonObject() ? preset.getAsJsonObject("modules") : new JsonObject();
            for (Module m : this.modules.getModules()) {
                JsonObject found = ConfigManager.section(modulesJson, m);
                JsonObject moduleJson = found != null ? found : new JsonObject();
                for (Setting s : m.getSettings()) {
                    if (!s.isSaved()) continue;
                    ConfigManager.applyOne(s, moduleJson, m.getId());
                }
                ConfigManager.carryOver(m, moduleJson);
            }
        }
        finally {
            --reading;
        }
        this.markDirty();
    }

    private static boolean carryOver(Module m, JsonObject moduleJson) {
        try {
            return m.afterLoad(moduleJson);
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Could not carry the old settings of {} over", new Object[]{m.getName(), e});
            return false;
        }
    }

    public static JsonObject section(JsonObject modulesJson, Module m) {
        if (modulesJson.has(m.getId()) && modulesJson.get(m.getId()).isJsonObject()) {
            return modulesJson.getAsJsonObject(m.getId());
        }
        String old = ConfigManager.legacyKey(modulesJson, m);
        return old == null ? null : modulesJson.getAsJsonObject(old);
    }

    private static String legacyKey(JsonObject modulesJson, Module m) {
        for (String old : m.getLegacyIds()) {
            if (!modulesJson.has(old) || !modulesJson.get(old).isJsonObject()) continue;
            return old;
        }
        return null;
    }

    private static void applyOne(Setting s, JsonObject json, String where) {
        if (json.has(s.getId())) {
            try {
                s.fromJson(json.get(s.getId()));
            }
            catch (RuntimeException e) {
                FuriahsVisuals.LOG.warn("Preset: ignoring invalid value for {}.{}", new Object[]{where, s.getId()});
            }
        } else if (!s.isPersonal()) {
            s.reset();
        }
    }

    public void save() {
        this.dirty = false;
        JsonObject root = new JsonObject();
        root.addProperty("version", (Number)2);
        JsonObject body = this.build(false);
        root.add("general", body.get("general"));
        root.add("modules", body.get("modules"));
        try {
            File dir = this.file.getAbsoluteFile().getParentFile();
            if (dir != null && !dir.isDirectory() && !dir.mkdirs()) {
                throw new IOException("cannot create " + dir);
            }
            File tmp = new File(dir, this.file.getName() + ".tmp");
            Files.write(tmp.toPath(), this.gson.toJson((JsonElement)root).getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
            try {
                Files.move(tmp.toPath(), this.file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp.toPath(), this.file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.error("Could not save {}", new Object[]{this.file, e});
        }
    }

    public File getFile() {
        return this.file;
    }
}


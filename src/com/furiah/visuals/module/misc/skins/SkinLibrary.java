/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.ITextureObject
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.image.ImageLoader;
import com.furiah.visuals.module.misc.skins.SkinImage;
import com.furiah.visuals.module.misc.skins.SkinSearch;
import com.furiah.visuals.module.misc.skins.SkinTexture;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.TextSetting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.ResourceLocation;

public final class SkinLibrary {
    private static final long KEEP_TEXTURE = 4000L;
    public static final long UNDO_MS = 5000L;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final File dir;
    private final Map<String, Entry> entries = new LinkedHashMap<String, Entry>();
    private final Map<String, String> hashes = new ConcurrentHashMap<String, String>();
    private final ConcurrentLinkedQueue<Runnable> clientTasks = new ConcurrentLinkedQueue();
    private final Map<String, String> duplicates = new HashMap<String, String>();
    private ExecutorService worker;
    private boolean loaded;
    private boolean scanned;
    private int version;
    private String message;
    private boolean messageError;
    private long messageAt;
    private String highlight;
    private long highlightAt;
    private Entry undoEntry;
    private boolean undoWasWorn;
    private Runnable onTexture;
    volatile boolean autoModel = true;
    private List<String> said;
    private volatile long saveStamp;
    static final int RECENT = 10;
    private final List<String> recent = new ArrayList<String>();

    public SkinLibrary(File dir) {
        this.dir = dir;
    }

    public File getDir() {
        return this.dir;
    }

    public int version() {
        return this.version;
    }

    void onTexture(Runnable r) {
        this.onTexture = r;
    }

    public List<Entry> entries() {
        ArrayList<Entry> out = new ArrayList<Entry>(this.entries.size());
        for (Entry e : this.entries.values()) {
            if (e.deleting()) continue;
            out.add(e);
        }
        return out;
    }

    public List<Entry> sorted(final Sort sort, final boolean favoritesFirst, String filter) {
        ArrayList<Entry> out = new ArrayList<Entry>();
        String f = filter == null ? "" : filter.trim().toLowerCase(Locale.ROOT);
        for (Entry e : this.entries()) {
            if (!f.isEmpty() && !e.name.toLowerCase(Locale.ROOT).contains(f)) continue;
            out.add(e);
        }
        Collections.sort(out, new Comparator<Entry>(){

            @Override
            public int compare(Entry a, Entry b) {
                int c;
                if (favoritesFirst && a.favorite != b.favorite) {
                    return a.favorite ? -1 : 1;
                }
                switch (sort) {
                    case NAME: {
                        c = a.name.compareToIgnoreCase(b.name);
                        break;
                    }
                    case ADDED: {
                        c = Long.compare(b.added, a.added);
                        break;
                    }
                    default: {
                        c = Long.compare(b.lastWorn, a.lastWorn);
                        if (c != 0) break;
                        c = Long.compare(b.added, a.added);
                    }
                }
                return c != 0 ? c : a.name.compareToIgnoreCase(b.name);
            }
        });
        return out;
    }

    public boolean contains(Entry e) {
        return e != null && this.entries.get(e.file) == e && !e.deleting();
    }

    public Entry byHash(String hash) {
        if (hash == null || hash.isEmpty()) {
            return null;
        }
        for (Entry e : this.entries.values()) {
            if (e.deleting() || !hash.equals(e.hash)) continue;
            return e;
        }
        return null;
    }

    public Entry byName(String name) {
        if (name == null) {
            return null;
        }
        for (Entry e : this.entries.values()) {
            if (e.deleting() || !e.name.equalsIgnoreCase(name)) continue;
            return e;
        }
        return null;
    }

    public void say(String text, boolean error) {
        this.message = text;
        this.messageError = error;
        this.messageAt = ClientClock.millis();
        if (this.said != null) {
            this.said.add(text);
        }
    }

    public List<String> messagesForTest(boolean keep) {
        ArrayList<String> out = this.said == null ? new ArrayList() : this.said;
        this.said = keep ? new ArrayList() : null;
        return out;
    }

    public String message() {
        return this.message != null && ClientClock.millis() - this.messageAt < (this.messageError ? 12000L : 6000L) ? this.message : null;
    }

    public boolean messageIsError() {
        return this.messageError;
    }

    public String highlight() {
        return this.highlight != null && ClientClock.millis() - this.highlightAt < 2000L ? this.highlight : null;
    }

    public long highlightAt() {
        return this.highlightAt;
    }

    private void point(String hash) {
        this.highlight = hash;
        this.highlightAt = ClientClock.millis();
    }

    void post(Runnable task) {
        this.clientTasks.add(task);
    }

    private File jsonFile() {
        return new File(this.dir, "library.json");
    }

    public void load() {
        if (this.loaded) {
            return;
        }
        this.loaded = true;
        File f = this.jsonFile();
        if (!f.isFile()) {
            return;
        }
        try {
            JsonElement root = new JsonParser().parse(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
            if (!root.isJsonObject() || !root.getAsJsonObject().has("skins")) {
                return;
            }
            if (root.getAsJsonObject().has("recent") && root.getAsJsonObject().get("recent").isJsonArray()) {
                for (JsonElement el : root.getAsJsonObject().getAsJsonArray("recent")) {
                    if (!el.isJsonPrimitive() || this.recent.size() >= 10 || SkinSearch.invalid(el.getAsString()) != null) continue;
                    this.recent.add(el.getAsString());
                }
            }
            for (JsonElement el : root.getAsJsonObject().getAsJsonArray("skins")) {
                JsonObject o;
                String file;
                if (!el.isJsonObject() || (file = SkinLibrary.str(o = el.getAsJsonObject(), "file", "")).isEmpty() || file.contains("/") || file.contains("\\") || this.entries.containsKey(file)) continue;
                Entry e = new Entry();
                e.file = file;
                e.name = SkinLibrary.cleanName(SkinLibrary.str(o, "name", SkinLibrary.baseName(file)), SkinLibrary.baseName(file));
                e.slim = "slim".equals(SkinLibrary.str(o, "model", "classic"));
                e.source = Source.of(SkinLibrary.str(o, "source", "folder"));
                e.added = SkinLibrary.num(o, "added");
                e.lastWorn = SkinLibrary.num(o, "lastWorn");
                e.favorite = o.has("favorite") && o.get("favorite").getAsBoolean();
                e.hash = SkinLibrary.str(o, "hash", "");
                e.size = (int)Math.max(64L, Math.min(1024L, SkinLibrary.num(o, "size") == 0L ? 64L : SkinLibrary.num(o, "size")));
                e.account = o.has("account") && o.get("account").getAsBoolean();
                this.entries.put(file, e);
                if (e.hash.isEmpty()) continue;
                this.hashes.put(e.hash, file);
            }
            ++this.version;
        }
        catch (IOException | RuntimeException ex) {
            FuriahsVisuals.LOG.warn("Skins: could not read {}; the folder's skins are listed again", new Object[]{f, ex});
        }
    }

    private static String str(JsonObject o, String key, String fallback) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : fallback;
    }

    private static long num(JsonObject o, String key) {
        try {
            JsonElement e = o.get(key);
            return e != null && e.isJsonPrimitive() ? e.getAsLong() : 0L;
        }
        catch (RuntimeException ex) {
            return 0L;
        }
    }

    public void save() {
        JsonObject root = new JsonObject();
        root.addProperty("version", (Number)1);
        JsonArray list = new JsonArray();
        for (Entry entry : this.entries.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("name", entry.name);
            o.addProperty("file", entry.file);
            o.addProperty("model", entry.slim ? "slim" : "classic");
            o.addProperty("source", entry.source.key);
            o.addProperty("added", (Number)entry.added);
            o.addProperty("lastWorn", (Number)entry.lastWorn);
            o.addProperty("favorite", Boolean.valueOf(entry.favorite));
            o.addProperty("hash", entry.hash);
            o.addProperty("size", (Number)entry.size);
            o.addProperty("hd", Boolean.valueOf(entry.hd()));
            o.addProperty("account", Boolean.valueOf(entry.account));
            list.add((JsonElement)o);
        }
        root.add("skins", (JsonElement)list);
        JsonArray searches = new JsonArray();
        for (String s : this.recent) {
            searches.add((JsonElement)new JsonPrimitive(s));
        }
        root.add("recent", (JsonElement)searches);
        final String string = GSON.toJson((JsonElement)root);
        final long stamp = ++this.saveStamp;
        this.worker().submit(new Runnable(){

            @Override
            public void run() {
                if (stamp != SkinLibrary.this.saveStamp) {
                    return;
                }
                SkinLibrary.this.writeJson(string);
            }
        });
    }

    private void writeJson(String text) {
        File f = this.jsonFile();
        try {
            if (!this.dir.isDirectory() && !this.dir.mkdirs()) {
                throw new IOException("cannot create " + this.dir);
            }
            File tmp = new File(this.dir, "library.json.tmp");
            Files.write(tmp.toPath(), text.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
            try {
                Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (IOException e) {
                Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Skins: could not write {}", new Object[]{f, e});
        }
    }

    public boolean hasScanned() {
        return this.scanned;
    }

    public void refresh() {
        this.load();
        this.scanned = true;
        if (!this.dir.isDirectory() && !this.dir.mkdirs()) {
            this.say("Could not create " + this.dir.getPath(), true);
            return;
        }
        File[] files = this.dir.listFiles();
        if (files == null) {
            return;
        }
        HashSet<String> seen = new HashSet<String>();
        boolean changed = false;
        long now = System.currentTimeMillis();
        for (File f : files) {
            String name = f.getName();
            if (!f.isFile() || !name.toLowerCase(Locale.ROOT).endsWith(".png")) continue;
            seen.add(name);
            String stamp = f.length() + ":" + f.lastModified();
            if (stamp.equals(this.duplicates.get(name))) continue;
            Entry e = this.entries.get(name);
            if (e == null) {
                e = new Entry();
                e.file = name;
                e.name = SkinLibrary.cleanName(SkinLibrary.baseName(name), "Skin");
                e.added = now;
                e.source = Source.FOLDER;
                e.slim = false;
                this.entries.put(name, e);
                changed = true;
                e.length = -2L;
            }
            if (e.length == f.length() && e.modified == f.lastModified()) continue;
            this.queue(e, f.length(), f.lastModified());
        }
        Iterator<Entry> it = this.entries.values().iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            if (seen.contains(e.file) || e.deleting()) continue;
            this.free(e);
            this.hashes.remove(e.hash);
            it.remove();
            changed = true;
        }
        if (changed) {
            ++this.version;
            this.save();
        }
    }

    private void queue(final Entry e, long length, long modified) {
        final boolean fresh = e.length == -2L;
        e.length = length;
        e.modified = modified;
        e.queued = true;
        if (e.state != State.READY) {
            e.state = State.WAITING;
        }
        final File file = new File(this.dir, e.file);
        this.worker().submit(new Runnable(){

            @Override
            public void run() {
                try {
                    final SkinImage img = SkinImage.read(ImageLoader.readBytes(file), file.getName());
                    SkinLibrary.this.post(new Runnable(){

                        @Override
                        public void run() {
                            SkinLibrary.this.ready(e, img, fresh);
                        }
                    });
                }
                catch (ImageLoader.LoadException ex) {
                    SkinLibrary.this.post(new Runnable(){

                        @Override
                        public void run() {
                            SkinLibrary.this.failed(e, ex.getMessage());
                        }
                    });
                }
                catch (Throwable t) {
                    FuriahsVisuals.LOG.warn("Skins: could not read {}", new Object[]{file, t});
                    SkinLibrary.this.post(new Runnable(){

                        @Override
                        public void run() {
                            SkinLibrary.this.failed(e, "Could not read this file.");
                        }
                    });
                }
            }
        });
    }

    private void ready(Entry e, SkinImage img, boolean fresh) {
        boolean pixelsChanged;
        e.queued = false;
        if (this.entries.get(e.file) != e) {
            return;
        }
        Entry same = this.byHash(img.hash);
        if (same != null && same != e) {
            this.duplicates.put(e.file, e.length + ":" + e.modified);
            this.entries.remove(e.file);
            ++this.version;
            this.say(e.file + " is already in your library as " + same.name + ".", false);
            this.point(same.hash);
            this.save();
            return;
        }
        boolean bl = pixelsChanged = !img.hash.equals(e.hash);
        if (pixelsChanged && !e.hash.isEmpty()) {
            this.hashes.remove(e.hash);
            this.free(e);
        }
        e.hash = img.hash;
        e.size = img.size;
        this.hashes.put(e.hash, e.file);
        if (fresh) {
            e.slim = this.autoModel && img.slim;
        }
        int[] side = new int[1];
        int[] face = img.face(side);
        e.face = face;
        e.faceSide = side[0];
        if (e.faceTexture > 0) {
            TextureUtil.func_147942_a((int)e.faceTexture);
        }
        e.faceTexture = SkinLibrary.uploadFace(face, side[0]);
        e.state = State.READY;
        e.error = null;
        ++e.version;
        if (System.currentTimeMillis() - e.wantedAt < 1500L && e.texture == null) {
            this.upload(e, img);
        }
        ++this.version;
        if (pixelsChanged || fresh) {
            this.save();
        }
    }

    private void failed(Entry e, String error) {
        e.queued = false;
        if (this.entries.get(e.file) != e) {
            return;
        }
        this.free(e);
        e.state = State.ERROR;
        e.error = error;
        ++this.version;
    }

    private static int uploadFace(int[] face, int side) {
        int id = TextureUtil.func_110996_a();
        TextureUtil.func_110991_a((int)id, (int)side, (int)side);
        TextureUtil.func_110988_a((int)id, (int[])face, (int)side, (int)side);
        return id;
    }

    private ExecutorService worker() {
        if (this.worker == null) {
            this.worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "Furiah's Visuals skins");
                    t.setDaemon(true);
                    t.setPriority(1);
                    return t;
                }
            });
        }
        return this.worker;
    }

    public boolean want(Entry e) {
        if (e == null || e.state == State.ERROR) {
            return false;
        }
        e.wantedAt = System.currentTimeMillis();
        if (e.texture != null) {
            return true;
        }
        if (!e.queued) {
            File f = new File(this.dir, e.file);
            e.length = -1L;
            this.queue(e, f.length(), f.lastModified());
        }
        return false;
    }

    public void ensureFace(Entry e) {
        if (e != null && e.face == null && !e.queued && e.state != State.ERROR) {
            File f = new File(this.dir, e.file);
            e.length = -1L;
            this.queue(e, f.length(), f.lastModified());
        }
    }

    private void upload(Entry e, SkinImage img) {
        SkinTexture t = new SkinTexture(img.argb, img.size);
        Minecraft.func_71410_x().func_110434_K().func_110579_a(e.location(), (ITextureObject)t);
        e.texture = t;
        if (this.onTexture != null) {
            this.onTexture.run();
        }
    }

    private void free(Entry e) {
        if (e.texture != null) {
            e.texture.func_147631_c();
            e.texture = null;
        }
    }

    public void update(Entry keep) {
        Runnable task;
        for (int n = 0; n < 3 && (task = this.clientTasks.poll()) != null; ++n) {
            try {
                task.run();
                continue;
            }
            catch (LinkageError | RuntimeException ex) {
                FuriahsVisuals.LOG.warn("Skins: a task failed", ex);
            }
        }
        long now = System.currentTimeMillis();
        if (this.undoEntry != null && now >= this.undoEntry.deleteAt) {
            this.finishDelete();
        }
        for (Entry e : this.entries.values()) {
            if (e.texture == null || e == keep || now - e.wantedAt <= 4000L) continue;
            this.free(e);
        }
    }

    public String importFile(File source) {
        final String picked = source.getName();
        try {
            if (source.length() > 0x800000L) {
                throw new ImageLoader.LoadException(String.format(Locale.ROOT, "This file is %.1f MB; skins can be up to 8 MB.", (double)source.length() / 1048576.0));
            }
            byte[] bytes = ImageLoader.readBytes(source);
            final SkinImage img = SkinImage.read(bytes, picked);
            if (this.hashes.containsKey(img.hash)) {
                this.post(new Runnable(){

                    @Override
                    public void run() {
                        Entry same = SkinLibrary.this.byHash(img.hash);
                        SkinLibrary.this.say("Already in your library" + (same != null ? ": " + same.name : "") + ".", false);
                        SkinLibrary.this.point(img.hash);
                    }
                });
                return null;
            }
            File target = this.copyInto(bytes, SkinLibrary.baseName(picked));
            final String file = target.getName();
            this.hashes.put(img.hash, file);
            final boolean slim = this.autoModel && img.slim;
            final String name = SkinLibrary.cleanName(SkinLibrary.baseName(picked), "Skin");
            this.post(new Runnable(){

                @Override
                public void run() {
                    SkinLibrary.this.add(file, name, slim, Source.UPLOAD, img);
                    SkinLibrary.this.say("Added " + name + (img.legacy ? " (an old 64\u00d732 skin, brought up to date)" : "") + ".", false);
                }
            });
            return file;
        }
        catch (ImageLoader.LoadException e) {
            this.post(new Runnable(){

                @Override
                public void run() {
                    SkinLibrary.this.say(picked + ": " + e.getMessage(), true);
                }
            });
        }
        catch (IOException | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Skins: could not add {}", new Object[]{source, e});
            this.post(new Runnable(){

                @Override
                public void run() {
                    SkinLibrary.this.say("Could not copy the skin into the skins folder.", true);
                }
            });
        }
        return null;
    }

    public List<String> recent() {
        return Collections.unmodifiableList(this.recent);
    }

    void searched(String name) {
        Iterator<String> it = this.recent.iterator();
        while (it.hasNext()) {
            if (!it.next().equalsIgnoreCase(name)) continue;
            it.remove();
        }
        this.recent.add(0, name);
        while (this.recent.size() > 10) {
            this.recent.remove(this.recent.size() - 1);
        }
        this.save();
    }

    public void clearRecent() {
        if (!this.recent.isEmpty()) {
            this.recent.clear();
            this.save();
        }
    }

    public void recentForTest(List<String> names) {
        this.recent.clear();
        this.recent.addAll(names);
        this.save();
    }

    void saveDownloaded(final byte[] png, final String name, final boolean slim, final SkinImage img, final Source source, final Consumer<Entry> then) {
        Entry same = this.byHash(img.hash);
        if (same != null || this.hashes.containsKey(img.hash)) {
            this.say("Already in your library" + (same != null ? ": " + same.name : "") + ".", false);
            this.point(img.hash);
            if (same != null && then != null) {
                then.accept(same);
            }
            return;
        }
        this.hashes.put(img.hash, "");
        this.worker().submit(new Runnable(){

            @Override
            public void run() {
                try {
                    final File target = SkinLibrary.this.copyInto(png, name);
                    SkinLibrary.this.post(new Runnable(){

                        @Override
                        public void run() {
                            Entry e = SkinLibrary.this.add(target.getName(), SkinLibrary.cleanName(name, "Skin"), slim, source, img);
                            SkinLibrary.this.say("Saved " + e.name + " to your library.", false);
                            if (then != null) {
                                then.accept(e);
                            }
                        }
                    });
                }
                catch (IOException | RuntimeException ex) {
                    FuriahsVisuals.LOG.warn("Skins: could not save {}", new Object[]{name, ex});
                    SkinLibrary.this.hashes.remove(img.hash);
                    SkinLibrary.this.post(new Runnable(){

                        @Override
                        public void run() {
                            SkinLibrary.this.say("Could not save the skin into the skins folder.", true);
                        }
                    });
                }
            }
        });
    }

    File copyInto(byte[] bytes, String base) throws IOException {
        if (!this.dir.isDirectory() && !this.dir.mkdirs()) {
            throw new IOException("cannot create " + this.dir);
        }
        String safe = base.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (safe.isEmpty() || safe.startsWith(".")) {
            safe = "skin";
        }
        File target = new File(this.dir, safe + ".png");
        int n = 2;
        while (target.exists()) {
            target = new File(this.dir, safe + " (" + n + ").png");
            ++n;
        }
        Files.write(target.toPath(), bytes, new OpenOption[0]);
        return target;
    }

    Entry add(String file, String name, boolean slim, Source source, SkinImage img) {
        Entry e = new Entry();
        e.file = file;
        e.name = name;
        e.slim = slim;
        e.source = source;
        e.added = System.currentTimeMillis();
        File f = new File(this.dir, file);
        e.length = f.length();
        e.modified = f.lastModified();
        this.entries.put(file, e);
        e.wantedAt = System.currentTimeMillis();
        this.ready(e, img, false);
        e.slim = slim;
        ++this.version;
        this.save();
        return e;
    }

    public boolean rename(Entry e, String wanted) {
        String clean = SkinLibrary.cleanName(wanted, null);
        if (clean == null) {
            this.say("Names are 1 to 32 letters long.", true);
            return false;
        }
        if (!clean.equals(e.name)) {
            e.name = clean;
            ++this.version;
            this.save();
        }
        return true;
    }

    public void setSlim(Entry e, boolean slim) {
        if (e.slim != slim) {
            e.slim = slim;
            ++e.version;
            ++this.version;
            this.save();
        }
    }

    public void setFavorite(Entry e, boolean favorite) {
        if (e.favorite != favorite) {
            e.favorite = favorite;
            ++this.version;
            this.save();
        }
    }

    void markAccount(Entry e) {
        for (Entry x : this.entries.values()) {
            x.account = x == e;
        }
        ++this.version;
        this.save();
    }

    void worn(Entry e) {
        e.lastWorn = System.currentTimeMillis();
        ++this.version;
        this.save();
    }

    public void delete(Entry e, boolean wasWorn) {
        if (this.undoEntry != null) {
            this.finishDelete();
        }
        e.deleteAt = System.currentTimeMillis() + 5000L;
        this.undoEntry = e;
        this.undoWasWorn = wasWorn;
        ++this.version;
    }

    public Entry undoEntry() {
        return this.undoEntry;
    }

    public Entry undo(boolean[] wornOut) {
        Entry e = this.undoEntry;
        if (e == null) {
            return null;
        }
        this.undoEntry = null;
        e.deleteAt = 0L;
        wornOut[0] = this.undoWasWorn;
        ++this.version;
        return e;
    }

    public void finishDelete() {
        Entry e = this.undoEntry;
        if (e == null) {
            return;
        }
        this.undoEntry = null;
        try {
            Files.deleteIfExists(new File(this.dir, e.file).toPath());
        }
        catch (IOException ex) {
            FuriahsVisuals.LOG.warn("Skins: could not delete {}", new Object[]{e.file, ex});
            e.deleteAt = 0L;
            this.say("Could not delete " + e.name + " (is the file open somewhere?).", true);
            ++this.version;
            return;
        }
        this.free(e);
        if (e.faceTexture > 0) {
            TextureUtil.func_147942_a((int)e.faceTexture);
            e.faceTexture = -1;
        }
        this.hashes.remove(e.hash);
        this.entries.remove(e.file);
        ++this.version;
        this.save();
    }

    static String baseName(String file) {
        int dot = file.lastIndexOf(46);
        return dot > 0 ? file.substring(0, dot) : file;
    }

    static String cleanName(String name, String fallback) {
        String clean = TextSetting.clean(name == null ? "" : name.trim(), 32).trim();
        return clean.isEmpty() ? fallback : clean;
    }

    public static final class Entry {
        public String name;
        String file;
        public boolean slim;
        public Source source = Source.FOLDER;
        public long added;
        public long lastWorn;
        public boolean favorite;
        public String hash = "";
        public int size = 64;
        public boolean account;
        long length = -1L;
        long modified = -1L;
        public State state = State.WAITING;
        public String error;
        boolean queued;
        int[] face;
        int faceSide;
        int faceTexture = -1;
        SkinTexture texture;
        long wantedAt;
        private ResourceLocation location;
        long deleteAt;
        public int version;

        public ResourceLocation location() {
            if (this.location == null || !this.location.func_110623_a().endsWith(this.hash)) {
                this.location = new ResourceLocation("furiahsvisuals", "skins/" + this.hash);
            }
            return this.location;
        }

        public boolean hd() {
            return this.size > 64;
        }

        public boolean textureReady() {
            return this.texture != null;
        }

        public int faceTexture() {
            return this.faceTexture;
        }

        public String fileName() {
            return this.file;
        }

        boolean deleting() {
            return this.deleteAt != 0L;
        }
    }

    public static enum Sort implements Displayable
    {
        RECENT("Recently used", "The skins you wore last come first"),
        NAME("Name", "A to Z"),
        ADDED("Date added", "The newest come first");

        private final String name;
        private final String description;

        private Sort(String name, String description) {
            this.name = name;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.name;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum Source {
        UPLOAD("upload"),
        FOLDER("folder"),
        SEARCH("search"),
        ACCOUNT("account");

        final String key;

        private Source(String key) {
            this.key = key;
        }

        static Source of(String key) {
            for (Source s : Source.values()) {
                if (!s.key.equals(key)) continue;
                return s;
            }
            return FOLDER;
        }
    }

    public static enum State {
        WAITING,
        READY,
        ERROR;

    }
}


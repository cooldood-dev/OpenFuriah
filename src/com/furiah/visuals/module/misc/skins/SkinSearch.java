/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.client.resources.DefaultPlayerSkin
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.image.ImageLoader;
import com.furiah.visuals.module.misc.skins.SkinImage;
import com.furiah.visuals.module.misc.skins.SkinTexture;
import com.furiah.visuals.module.watermark.data.TrustedHttp;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Pattern;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.ResourceLocation;

final class SkinSearch {
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private static final Pattern UUID_PLAIN = Pattern.compile("[0-9a-fA-F]{32}");
    private static final Pattern UUID_DASHED = Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
    private static final long KEEP_MS = 600000L;
    private static final long ONCE_A_MINUTE = 60000L;
    private static final int CONNECT_MS = 5000;
    private static final int READ_MS = 10000;
    private static final String CANT_REACH = "Can't reach Mojang right now.";
    private final Map<String, Result> results = new HashMap<String, Result>();
    private ExecutorService worker;
    private volatile long busyUntil;
    static final Fetch MOJANG;
    static volatile Fetch fetch;

    SkinSearch() {
    }

    static String invalid(String q) {
        String t;
        String string = t = q == null ? "" : q.trim();
        if (t.isEmpty()) {
            return "Type a player's name.";
        }
        if (NAME.matcher(t).matches() || UUID_PLAIN.matcher(t).matches() || UUID_DASHED.matcher(t).matches()) {
            return null;
        }
        if (t.length() < 3) {
            return "Names are at least 3 letters long.";
        }
        if (t.length() > 16 && t.indexOf(45) < 0) {
            return "Names are at most 16 letters long.";
        }
        return "Names use only letters, digits and underscores.";
    }

    Result search(String q) {
        String query = q.trim();
        String key = query.toLowerCase(Locale.ROOT).replace("-", "");
        long now = System.currentTimeMillis();
        Result kept = this.results.get(key);
        if (kept != null) {
            boolean answered;
            boolean bl = answered = kept.status == Status.FOUND || kept.status == Status.DEFAULT_SKIN || kept.status == Status.NO_PLAYER;
            if (!kept.done() || now - kept.at < 60000L || answered && now - kept.at < 600000L) {
                return kept;
            }
        }
        final Result r = new Result(query);
        r.at = now;
        this.results.put(key, r);
        if (now < this.busyUntil) {
            r.message = this.busyMessage();
            r.status = Status.BUSY;
            return r;
        }
        this.worker().submit(new Runnable(){

            @Override
            public void run() {
                SkinSearch.this.lookUp(r);
            }
        });
        return r;
    }

    void forget(String q) {
        this.results.remove(q.trim().toLowerCase(Locale.ROOT).replace("-", ""));
    }

    void forgetAllForTest() {
        this.results.clear();
        this.busyUntil = 0L;
    }

    private String busyMessage() {
        long s = Math.max(1L, (this.busyUntil - System.currentTimeMillis() + 999L) / 1000L);
        return "Mojang is busy, try again in " + s + (s == 1L ? " second." : " seconds.");
    }

    private void lookUp(Result r) {
        String q = r.query;
        try {
            UUID id;
            String name = null;
            if (UUID_PLAIN.matcher(q).matches() || UUID_DASHED.matcher(q).matches()) {
                id = SkinSearch.uuid(q.replace("-", ""));
            } else {
                TrustedHttp.Answer a = SkinSearch.get("https://api.mojang.com/users/profiles/minecraft/" + q, 4096);
                if (a == null || a.status != 200 && a.status != 204 && a.status != 404 && a.status != 429) {
                    a = SkinSearch.get("https://api.minecraftservices.com/minecraft/profile/lookup/name/" + q, 4096);
                }
                if (a == null) {
                    SkinSearch.finish(r, Status.OFFLINE, CANT_REACH);
                    return;
                }
                if (a.status == 429) {
                    this.busy(r, a.retryAfter);
                    return;
                }
                if (a.status == 204 || a.status == 404) {
                    SkinSearch.finish(r, Status.NO_PLAYER, "No player called " + q + ".");
                    return;
                }
                if (a.status != 200) {
                    SkinSearch.finish(r, Status.OFFLINE, CANT_REACH);
                    return;
                }
                JsonObject o = new JsonParser().parse(new String(a.body, StandardCharsets.UTF_8)).getAsJsonObject();
                id = SkinSearch.uuid(o.get("id").getAsString());
                name = o.has("name") ? o.get("name").getAsString() : q;
            }
            TrustedHttp.Answer p = SkinSearch.get("https://sessionserver.mojang.com/session/minecraft/profile/" + id.toString().replace("-", ""), 65536);
            if (p == null) {
                SkinSearch.finish(r, Status.OFFLINE, CANT_REACH);
                return;
            }
            if (p.status == 429) {
                this.busy(r, p.retryAfter);
                return;
            }
            if (p.status == 204 || p.status == 404) {
                SkinSearch.finish(r, Status.NO_PLAYER, "No player called " + q + ".");
                return;
            }
            if (p.status != 200) {
                SkinSearch.finish(r, Status.OFFLINE, CANT_REACH);
                return;
            }
            JsonObject profile = new JsonParser().parse(new String(p.body, StandardCharsets.UTF_8)).getAsJsonObject();
            r.id = id;
            r.name = profile.has("name") ? profile.get("name").getAsString() : (name != null ? name : q);
            String url = null;
            boolean slim = false;
            if (profile.has("properties")) {
                for (JsonElement el : profile.getAsJsonArray("properties")) {
                    String json;
                    JsonObject textures;
                    JsonObject prop = el.getAsJsonObject();
                    if (!prop.has("name") || !"textures".equals(prop.get("name").getAsString()) || (textures = new JsonParser().parse(json = new String(Base64.getDecoder().decode(prop.get("value").getAsString()), StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("textures")) == null || !textures.has("SKIN")) continue;
                    JsonObject skin = textures.getAsJsonObject("SKIN");
                    url = skin.get("url").getAsString();
                    JsonObject meta = skin.has("metadata") ? skin.getAsJsonObject("metadata") : null;
                    slim = meta != null && meta.has("model") && "slim".equals(meta.get("model").getAsString());
                }
            }
            if (url == null) {
                r.slim = "slim".equals(DefaultPlayerSkin.func_177332_b((UUID)id));
                SkinSearch.finish(r, Status.DEFAULT_SKIN, "This player uses a default skin (" + (r.slim ? "Alex" : "Steve") + ").");
                return;
            }
            r.slim = slim;
            URL u = new URL(url);
            if (!"textures.minecraft.net".equalsIgnoreCase(u.getHost())) {
                SkinSearch.finish(r, Status.ERROR, "This player's skin isn't on Mojang's skin server.");
                return;
            }
            TrustedHttp.Answer png = SkinSearch.get("https://textures.minecraft.net" + u.getPath(), 0x800001);
            if (png == null || png.status != 200) {
                if (png != null && png.status == 429) {
                    this.busy(r, png.retryAfter);
                } else {
                    SkinSearch.finish(r, Status.OFFLINE, CANT_REACH);
                }
                return;
            }
            r.png = png.body;
            r.image = SkinImage.read(png.body, r.name + ".png");
            SkinSearch.finish(r, Status.FOUND, null);
        }
        catch (ImageLoader.LoadException e) {
            SkinSearch.finish(r, Status.ERROR, "This player's skin can't be used: " + e.getMessage());
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Skins: Mojang's answer for {} couldn't be read", new Object[]{q, e});
            SkinSearch.finish(r, Status.ERROR, "Mojang's answer couldn't be read.");
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.info("Skins: looking up {} failed: {}", new Object[]{q, e.toString()});
            SkinSearch.finish(r, Status.OFFLINE, CANT_REACH);
        }
    }

    private static TrustedHttp.Answer get(String url, int maxBytes) {
        try {
            return fetch.get(url, maxBytes);
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.info("Skins: {} failed: {}", new Object[]{url.replaceAll("/[^/]*$", "/\u2026"), e.toString()});
            return null;
        }
    }

    private void busy(Result r, int retryAfter) {
        this.busyUntil = System.currentTimeMillis() + (long)Math.max(2, Math.min(120, retryAfter > 0 ? retryAfter : 5)) * 1000L;
        SkinSearch.finish(r, Status.BUSY, this.busyMessage());
    }

    private static void finish(Result r, Status s, String message) {
        r.message = message;
        r.at = System.currentTimeMillis();
        r.status = s;
    }

    static UUID uuid(String plain) {
        String p = plain.toLowerCase(Locale.ROOT);
        return UUID.fromString(p.substring(0, 8) + "-" + p.substring(8, 12) + "-" + p.substring(12, 16) + "-" + p.substring(16, 20) + "-" + p.substring(20));
    }

    private ExecutorService worker() {
        if (this.worker == null) {
            this.worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "Furiah's Visuals skin search");
                    t.setDaemon(true);
                    return t;
                }
            });
        }
        return this.worker;
    }

    static {
        fetch = MOJANG = new Fetch(){

            @Override
            public TrustedHttp.Answer get(String url, int maxBytes) throws IOException {
                return TrustedHttp.request(url, 5000, 10000, maxBytes);
            }
        };
    }

    static interface Fetch {
        public TrustedHttp.Answer get(String var1, int var2) throws IOException;
    }

    static final class Result {
        final String query;
        volatile Status status = Status.SEARCHING;
        String name;
        UUID id;
        boolean slim;
        byte[] png;
        SkinImage image;
        String message;
        long at;
        SkinTexture texture;
        private ResourceLocation location;

        Result(String query) {
            this.query = query;
        }

        boolean done() {
            return this.status != Status.SEARCHING;
        }

        ResourceLocation location() {
            if (this.location == null && this.image != null) {
                this.location = new ResourceLocation("furiahsvisuals", "skins/search_" + this.image.hash);
            }
            return this.location;
        }

        ResourceLocation shown() {
            if (this.status == Status.FOUND) {
                return this.texture != null ? this.location() : null;
            }
            return this.status == Status.DEFAULT_SKIN && this.id != null ? DefaultPlayerSkin.func_177334_a((UUID)this.id) : null;
        }
    }

    static enum Status {
        SEARCHING,
        FOUND,
        DEFAULT_SKIN,
        NO_PLAYER,
        BUSY,
        OFFLINE,
        ERROR;

    }
}


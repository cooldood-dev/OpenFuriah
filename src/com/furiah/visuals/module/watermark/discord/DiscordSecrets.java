/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.module.watermark.discord;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.watermark.discord.DiscordClient;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Arrays;
import java.util.EnumSet;

public final class DiscordSecrets {
    public final String clientId;
    public final String clientSecret;
    public final String accessToken;
    public final String refreshToken;
    public final long expiresAt;
    public final String userName;
    public final String scopes;
    static final String SCOPES_BEFORE_1_30 = "identify rpc rpc.notifications.read rpc.voice.read rpc.voice.write";
    public static final DiscordSecrets NONE = new DiscordSecrets("", "", "", "", 0L, "", "");

    public DiscordSecrets(String clientId, String clientSecret, String accessToken, String refreshToken, long expiresAt, String userName, String scopes) {
        this.clientId = DiscordSecrets.clean(clientId);
        this.clientSecret = DiscordSecrets.clean(clientSecret);
        this.accessToken = DiscordSecrets.clean(accessToken);
        this.refreshToken = DiscordSecrets.clean(refreshToken);
        this.expiresAt = expiresAt;
        this.userName = userName == null ? "" : userName;
        this.scopes = DiscordSecrets.clean(scopes);
    }

    public static String currentScopes() {
        Object[] s = (String[])DiscordClient.SCOPES.clone();
        Arrays.sort(s);
        StringBuilder sb = new StringBuilder();
        for (Object x : s) {
            sb.append(sb.length() == 0 ? "" : " ").append((String)x);
        }
        return sb.toString();
    }

    public boolean scopesCurrent() {
        return this.scopes.equals(DiscordSecrets.currentScopes());
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    public boolean hasApp() {
        return !this.clientId.isEmpty() && !this.clientSecret.isEmpty();
    }

    public boolean hasToken() {
        return !this.accessToken.isEmpty();
    }

    public DiscordSecrets withApp(String id, String secret) {
        boolean same = DiscordSecrets.clean(id).equals(this.clientId) && DiscordSecrets.clean(secret).equals(this.clientSecret);
        return same ? this : new DiscordSecrets(id, secret, "", "", 0L, "", "");
    }

    public DiscordSecrets withTokens(String access, String refresh, long expires) {
        return new DiscordSecrets(this.clientId, this.clientSecret, access, refresh.isEmpty() ? this.refreshToken : refresh, expires, this.userName, DiscordSecrets.currentScopes());
    }

    public DiscordSecrets withoutTokens() {
        return new DiscordSecrets(this.clientId, this.clientSecret, "", "", 0L, "", "");
    }

    public DiscordSecrets withUser(String name) {
        return new DiscordSecrets(this.clientId, this.clientSecret, this.accessToken, this.refreshToken, this.expiresAt, name, this.scopes);
    }

    public static File file() {
        return new File(FuriahsVisuals.instance.getDataDir(), "discord.json");
    }

    public static DiscordSecrets load(File f) {
        if (f == null || !f.isFile()) {
            return NONE;
        }
        try {
            String text = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
            JsonElement e = new JsonParser().parse(text);
            if (!e.isJsonObject()) {
                return NONE;
            }
            JsonObject o = e.getAsJsonObject();
            return new DiscordSecrets(DiscordSecrets.str(o, "client_id"), DiscordSecrets.str(o, "client_secret"), DiscordSecrets.str(o, "access_token"), DiscordSecrets.str(o, "refresh_token"), o.has("expires_at") ? o.get("expires_at").getAsLong() : 0L, DiscordSecrets.str(o, "user"), o.has("scopes") ? DiscordSecrets.str(o, "scopes") : SCOPES_BEFORE_1_30);
        }
        catch (Exception ex) {
            FuriahsVisuals.LOG.warn("Discord: could not read {}", new Object[]{f.getName()});
            return NONE;
        }
    }

    private static String str(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e == null || e.isJsonNull() ? "" : e.getAsString();
    }

    public void save(File f) throws IOException {
        JsonObject o = new JsonObject();
        o.addProperty("_note", "Furiah's Visuals: your Discord app and sign-in. Private: never share this file. \"Disconnect Discord\" in the menu deletes it.");
        o.addProperty("client_id", this.clientId);
        o.addProperty("client_secret", this.clientSecret);
        o.addProperty("access_token", this.accessToken);
        o.addProperty("refresh_token", this.refreshToken);
        o.addProperty("expires_at", (Number)this.expiresAt);
        o.addProperty("user", this.userName);
        o.addProperty("scopes", this.scopes);
        File dir = f.getParentFile();
        if (dir != null && !dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("cannot create " + dir);
        }
        File tmp = new File(dir, f.getName() + ".tmp");
        Files.write(tmp.toPath(), o.toString().getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        DiscordSecrets.ownerOnly(tmp);
        try {
            Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (IOException e) {
            Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static boolean delete(File f) {
        return f == null || !f.exists() || f.delete();
    }

    private static void ownerOnly(File f) {
        try {
            Files.setPosixFilePermissions(f.toPath(), EnumSet.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE));
        }
        catch (IOException | UnsupportedOperationException exception) {
            // empty catch block
        }
    }
}


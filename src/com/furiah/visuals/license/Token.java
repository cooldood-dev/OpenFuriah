/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.furiah.visuals.license;

import com.furiah.visuals.license.Jws;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Map;

final class Token {
    final String raw;
    final String sub;
    final String status;
    final String plan;
    final String modVersion;
    final String packVersion;
    final String packSha256;
    final String overlaySha256;
    final int packFormat;
    final byte[] packKey;
    final byte[] overlayKey;
    final long issuedAt;
    final long expiresAt;

    private Token(String raw, JsonObject p) {
        this.raw = raw;
        this.sub = Jws.str(p, "sub");
        this.status = Jws.str(p, "status");
        this.plan = Jws.str(p, "plan");
        this.modVersion = Jws.str(p, "mv");
        this.packVersion = Jws.str(p, "pv");
        this.packSha256 = Jws.str(p, "ps");
        this.packFormat = (int)Token.num(p, "pf");
        this.packKey = Token.key(Jws.str(p, "pk"));
        this.overlaySha256 = Jws.str(p, "os");
        this.overlayKey = Token.key(Jws.str(p, "ok"));
        this.issuedAt = Token.num(p, "iat");
        this.expiresAt = Token.num(p, "exp");
    }

    private static byte[] key(String b64) {
        if (b64 == null) {
            return null;
        }
        try {
            byte[] k = Base64.getUrlDecoder().decode(b64);
            return (byte[])(k.length == 24 ? k : null);
        }
        catch (IllegalArgumentException e) {
            return null;
        }
    }

    static Token parse(String raw, Map<String, String> keys) {
        JsonObject payload = Jws.verify(raw, keys);
        return payload == null ? null : new Token(raw.trim(), payload);
    }

    boolean validFor(String uuid, String version, long nowSeconds) {
        return uuid.equals(this.sub) && version.equals(this.modVersion) && "active".equals(this.status) && this.expiresAt > nowSeconds;
    }

    private static long num(JsonObject o, String key) {
        JsonElement e = o.get(key);
        try {
            return e == null || e.isJsonNull() ? 0L : e.getAsLong();
        }
        catch (RuntimeException ex) {
            return 0L;
        }
    }

    static File file(File dir, String uuid) {
        return uuid != null && uuid.matches("[0-9a-f]{32}") ? new File(dir, uuid + ".token") : null;
    }

    static String load(File dir, String uuid) {
        File f = Token.file(dir, uuid);
        if (f == null || !f.isFile() || f.length() > 16384L) {
            return null;
        }
        try {
            return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim();
        }
        catch (IOException e) {
            return null;
        }
    }

    static void save(File dir, String uuid, String raw) throws IOException {
        File f = Token.file(dir, uuid);
        if (f == null) {
            throw new IOException("not a UUID");
        }
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("can't make " + dir);
        }
        File tmp = new File(dir, uuid + ".token.tmp");
        Files.write(tmp.toPath(), raw.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        try {
            Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (IOException e) {
            Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    static void delete(File dir, String uuid) {
        File f = Token.file(dir, uuid);
        if (f != null && f.isFile() && !f.delete()) {
            f.deleteOnExit();
        }
    }
}


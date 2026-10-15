/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.license;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.interfaces.ECPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;

final class Jws {
    private static final byte[] P256_SPKI_HEAD = new byte[]{48, 89, 48, 19, 6, 7, 42, -122, 72, -50, 61, 2, 1, 6, 8, 42, -122, 72, -50, 61, 3, 1, 7, 3, 66, 0};

    private Jws() {
    }

    static JsonObject verify(String token, Map<String, String> keys) {
        if (token == null) {
            return null;
        }
        String[] parts = token.trim().split("\\.", -1);
        if (parts.length != 3 || parts[0].isEmpty() || parts[1].isEmpty() || parts[2].isEmpty()) {
            return null;
        }
        try {
            String key;
            JsonObject header = Jws.json(parts[0]);
            if (header == null || !"ES256".equals(Jws.str(header, "alg")) || header.has("crit")) {
                return null;
            }
            String kid = Jws.str(header, "kid");
            String string = key = kid == null ? null : keys.get(kid);
            if (key == null) {
                return null;
            }
            byte[] raw = Base64.getUrlDecoder().decode(parts[2]);
            if (raw.length != 64) {
                return null;
            }
            PublicKey pk = Jws.publicKey(key);
            if (!(pk instanceof ECPublicKey) || ((ECPublicKey)pk).getParams().getCurve().getField().getFieldSize() != 256) {
                return null;
            }
            Signature s = Signature.getInstance("SHA256withECDSA");
            s.initVerify(pk);
            s.update((parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII));
            if (!s.verify(Jws.der(raw))) {
                return null;
            }
            return Jws.json(parts[1]);
        }
        catch (RuntimeException | GeneralSecurityException e) {
            return null;
        }
    }

    static PublicKey publicKey(String base64) throws GeneralSecurityException {
        String b = base64.trim().replace('-', '+').replace('_', '/');
        byte[] key = Base64.getMimeDecoder().decode(b);
        if (key.length == 65 && key[0] == 4) {
            byte[] spki = new byte[P256_SPKI_HEAD.length + 65];
            System.arraycopy(P256_SPKI_HEAD, 0, spki, 0, P256_SPKI_HEAD.length);
            System.arraycopy(key, 0, spki, P256_SPKI_HEAD.length, 65);
            key = spki;
        }
        return KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(key));
    }

    static byte[] der(byte[] raw) {
        byte[] r = Jws.integer(raw, 0);
        byte[] s = Jws.integer(raw, 32);
        ByteArrayOutputStream out = new ByteArrayOutputStream(72);
        out.write(48);
        Jws.length(out, r.length + s.length);
        out.write(r, 0, r.length);
        out.write(s, 0, s.length);
        return out.toByteArray();
    }

    private static byte[] integer(byte[] raw, int at) {
        byte[] v = new BigInteger(1, Arrays.copyOfRange(raw, at, at + 32)).toByteArray();
        ByteArrayOutputStream out = new ByteArrayOutputStream(35);
        out.write(2);
        Jws.length(out, v.length);
        out.write(v, 0, v.length);
        return out.toByteArray();
    }

    private static void length(ByteArrayOutputStream out, int n) {
        if (n < 128) {
            out.write(n);
        } else {
            out.write(129);
            out.write(n);
        }
    }

    private static JsonObject json(String part) {
        String text = new String(Base64.getUrlDecoder().decode(part), StandardCharsets.UTF_8);
        JsonElement e = new JsonParser().parse(text);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
    }

    static String str(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e == null || e.isJsonNull() || !e.isJsonPrimitive() ? null : e.getAsString();
    }
}


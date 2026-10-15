/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.web;

import com.furiah.visuals.web.JsJson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public final class WebCodes {
    public static final String PREFIX = "FVP2-";
    private static final int MAX_JSON = 0x400000;

    private WebCodes() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static String encode(JsonObject values) {
        byte[] json = JsJson.stringify((JsonElement)values).getBytes(StandardCharsets.UTF_8);
        Deflater deflater = new Deflater(-1);
        try {
            deflater.setInput(json);
            deflater.finish();
            ByteArrayOutputStream out = new ByteArrayOutputStream(json.length / 3 + 64);
            byte[] buf = new byte[8192];
            while (!deflater.finished()) {
                out.write(buf, 0, deflater.deflate(buf));
            }
            String string = PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
            return string;
        }
        finally {
            deflater.end();
        }
    }

    public static boolean isCode(String code) {
        return code != null && code.trim().startsWith(PREFIX);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static JsonObject decode(String code) {
        if (!WebCodes.isCode(code)) {
            return null;
        }
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(Base64.getUrlDecoder().decode(code.trim().substring(PREFIX.length())));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            while (!inflater.finished()) {
                int n = inflater.inflate(buf);
                if (n == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                    JsonObject jsonObject = null;
                    return jsonObject;
                }
                out.write(buf, 0, n);
                if (out.size() <= 0x400000) continue;
                JsonObject jsonObject = null;
                return jsonObject;
            }
            JsonElement json = new JsonParser().parse(new String(out.toByteArray(), StandardCharsets.UTF_8));
            JsonObject jsonObject = json.isJsonObject() ? json.getAsJsonObject() : null;
            return jsonObject;
        }
        catch (JsonParseException | IllegalArgumentException | IllegalStateException | DataFormatException e) {
            JsonObject jsonObject = null;
            return jsonObject;
        }
        finally {
            inflater.end();
        }
    }
}


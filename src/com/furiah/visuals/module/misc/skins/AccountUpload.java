/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.Session$Type
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.misc.skins.SkinLibrary;
import com.furiah.visuals.module.watermark.data.TrustedHttp;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;

final class AccountUpload {
    static final String HOST = "api.minecraftservices.com";
    static final String URL = "https://api.minecraftservices.com/minecraft/profile/skins";
    private static final int CONNECT_MS = 5000;
    private static final int READ_MS = 20000;
    static final Sender MOJANG = new Sender(){

        @Override
        public TrustedHttp.Answer send(byte[] png, boolean slim, String authorization) throws IOException {
            LinkedHashMap<String, String> fields = new LinkedHashMap<String, String>();
            fields.put("variant", slim ? "slim" : "classic");
            return TrustedHttp.postMultipart(AccountUpload.URL, AccountUpload.HOST, authorization, fields, "file", "skin.png", "image/png", png, 5000, 20000, 65536);
        }
    };
    static final Tokens SESSION = new Tokens(){

        @Override
        public String token() {
            return Minecraft.func_71410_x().func_110432_I().func_148254_d();
        }
    };
    static Sender sender = MOJANG;
    static Tokens tokens = SESSION;

    AccountUpload() {
    }

    static String unavailable() {
        UUID id = SkinHooks.sessionId();
        if (id == null || id.version() != 4) {
            return "Needs a Microsoft account session (this one is offline)";
        }
        Session.Type type = Minecraft.func_71410_x().func_110432_I().func_152428_f();
        if (type == Session.Type.LEGACY) {
            return "Needs a Microsoft account session";
        }
        return null;
    }

    static String refused(SkinLibrary.Entry e) {
        if (e == null || e.state != SkinLibrary.State.READY) {
            return "The skin isn't ready yet";
        }
        if (e.hd()) {
            return "HD skins can only be worn in the mod";
        }
        return AccountUpload.unavailable();
    }

    static Outcome run(byte[] png, boolean slim) {
        TrustedHttp.Answer a;
        block9: {
            int wait;
            boolean retried = false;
            while (true) {
                try {
                    String token = tokens.token();
                    if (token == null || token.isEmpty()) {
                        return new Outcome(false, "Needs a Microsoft account session");
                    }
                    a = sender.send(png, slim, "Bearer " + token);
                }
                catch (IOException e) {
                    FuriahsVisuals.LOG.info("Skins: the account upload failed: {}", new Object[]{e.getClass().getSimpleName()});
                    return new Outcome(false, "Can't reach Mojang right now.");
                }
                if (a.status == 200 || a.status == 204) {
                    return new Outcome(true, "Account skin updated");
                }
                if (a.status == 401 || a.status == 403) {
                    return new Outcome(false, "Your session expired. Restart the game from the launcher.");
                }
                if (a.status != 429) break block9;
                int n = wait = a.retryAfter > 0 ? a.retryAfter : 5;
                if (retried || wait > 30) break;
                retried = true;
                try {
                    Thread.sleep((long)wait * 1000L);
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return new Outcome(false, "Try again in " + wait + " seconds.");
                }
            }
            return new Outcome(false, "Try again in " + wait + " seconds.");
        }
        if (a.status == 400) {
            return new Outcome(false, "Mojang refused it: " + AccountUpload.reason(a.body));
        }
        return new Outcome(false, "Mojang refused it (HTTP " + a.status + ").");
    }

    static String reason(byte[] body) {
        try {
            JsonElement root = new JsonParser().parse(new String(body, StandardCharsets.UTF_8));
            if (root.isJsonObject()) {
                JsonObject o = root.getAsJsonObject();
                for (String k : new String[]{"errorMessage", "error_description", "error"}) {
                    if (!o.has(k) || !o.get(k).isJsonPrimitive()) continue;
                    return o.get(k).getAsString();
                }
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        return "the skin was not accepted";
    }

    static final class Outcome {
        final boolean ok;
        final String message;

        Outcome(boolean ok, String message) {
            this.ok = ok;
            this.message = message;
        }
    }

    static interface Tokens {
        public String token();
    }

    static interface Sender {
        public TrustedHttp.Answer send(byte[] var1, boolean var2, String var3) throws IOException;
    }
}


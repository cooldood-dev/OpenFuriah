/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.module.watermark.discord;

import com.furiah.visuals.module.watermark.data.TrustedHttp;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public interface DiscordOAuth {
    public static final String REDIRECT_URI = "http://127.0.0.1";
    public static final DiscordOAuth HTTPS = new DiscordOAuth(){
        private static final String URL = "https://discord.com/api/v10/oauth2/token";

        @Override
        public Tokens exchange(String clientId, String clientSecret, String code) throws IOException, Refused {
            LinkedHashMap<String, String> form = new LinkedHashMap<String, String>();
            form.put("client_id", clientId);
            form.put("client_secret", clientSecret);
            form.put("grant_type", "authorization_code");
            form.put("code", code);
            form.put("redirect_uri", DiscordOAuth.REDIRECT_URI);
            return this.post(form, false);
        }

        @Override
        public Tokens refresh(String clientId, String clientSecret, String refreshToken) throws IOException, Refused {
            LinkedHashMap<String, String> form = new LinkedHashMap<String, String>();
            form.put("client_id", clientId);
            form.put("client_secret", clientSecret);
            form.put("grant_type", "refresh_token");
            form.put("refresh_token", refreshToken);
            return this.post(form, true);
        }

        private Tokens post(Map<String, String> form, boolean refreshing) throws IOException, Refused {
            String detail;
            TrustedHttp.Response r = TrustedHttp.postForm(URL, form);
            JsonObject body = null;
            try {
                JsonElement e = new JsonParser().parse(r.body);
                body = e.isJsonObject() ? e.getAsJsonObject() : null;
            }
            catch (RuntimeException e) {
                // empty catch block
            }
            if (r.status == 200 && body != null && body.has("access_token")) {
                return new Tokens(body.get("access_token").getAsString(), body.has("refresh_token") ? body.get("refresh_token").getAsString() : "", body.has("expires_in") ? body.get("expires_in").getAsLong() : 604800L);
            }
            String error = body != null && body.has("error") ? body.get("error").getAsString() : "";
            String string = detail = body != null && body.has("error_description") ? body.get("error_description").getAsString() : "";
            if (r.status == 429) {
                throw new IOException("rate limited");
            }
            if ("invalid_client".equals(error) || r.status == 401) {
                throw new Refused("Discord refused the Client Secret: copy it again from your app's OAuth2 page", false);
            }
            if (detail.toLowerCase().contains("redirect")) {
                throw new Refused("Add http://127.0.0.1 as a Redirect on your app's OAuth2 page, then Connect again", false);
            }
            if ("invalid_grant".equals(error)) {
                throw new Refused(refreshing ? "Your Discord sign-in expired: press Connect again" : "The approval expired: press Connect again", refreshing);
            }
            if (r.status >= 500) {
                throw new IOException("HTTP " + r.status);
            }
            throw new Refused("Discord said no (" + (error.isEmpty() ? "HTTP " + r.status : error) + ")", refreshing);
        }
    };

    public Tokens exchange(String var1, String var2, String var3) throws IOException, Refused;

    public Tokens refresh(String var1, String var2, String var3) throws IOException, Refused;

    public static final class Refused
    extends Exception {
        public final boolean signInAgain;

        public Refused(String message, boolean signInAgain) {
            super(message);
            this.signInAgain = signInAgain;
        }
    }

    public static final class Tokens {
        public final String access;
        public final String refresh;
        public final long expiresInSeconds;

        public Tokens(String access, String refresh, long expiresInSeconds) {
            this.access = access;
            this.refresh = refresh;
            this.expiresInSeconds = expiresInSeconds;
        }
    }
}


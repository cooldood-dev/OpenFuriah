/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonNull
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.core;

import com.furiah.visuals.module.watermark.discord.DiscordOAuth;
import com.furiah.visuals.module.watermark.discord.DiscordTransport;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class FakeDiscord
implements DiscordTransport.Factory,
DiscordOAuth {
    static final String APP_ID = "123456789012345678";
    static final String APP_SECRET = "fake-secret-abcdefghijklmnop";
    static final String ME = "100000000000000001";
    static final String VOICE = "900000000000000001";
    static final String OTHER_VOICE = "900000000000000002";
    static final String GUILD = "800000000000000001";
    static final String DM_CHANNEL = "700000000000000001";
    static final String TEXT_CHANNEL = "600000000000000001";
    volatile boolean running = true;
    volatile boolean approve = true;
    volatile long approveDelayMs = 700L;
    private boolean mute;
    private boolean deaf;
    private String voiceChannel = "900000000000000001";
    private final Map<String, String[]> members = new LinkedHashMap<String, String[]>();
    private final Set<String> subscriptions = new HashSet<String>();
    private String accessToken = "fake-access-1";
    private String refreshToken = "fake-refresh-1";
    private int tokenGen = 1;
    private Link link;
    volatile int handshakes;
    volatile int authorizes;
    volatile int authenticates;
    volatile int exchanges;
    volatile int refreshes;
    volatile String lastTextChannel;
    final List<String> commands = Collections.synchronizedList(new ArrayList());

    FakeDiscord() {
        this.members.put(ME, new String[]{"Furiah", ""});
        this.members.put("100000000000000002", new String[]{"Alex", "a1b2"});
        this.members.put("100000000000000003", new String[]{"Sam", "c3d4"});
    }

    @Override
    public synchronized DiscordOAuth.Tokens exchange(String clientId, String clientSecret, String code) throws DiscordOAuth.Refused {
        if (!APP_SECRET.equals(clientSecret)) {
            throw new DiscordOAuth.Refused("Discord refused the Client Secret: copy it again from your app's OAuth2 page", false);
        }
        if (!"fake-code".equals(code)) {
            throw new DiscordOAuth.Refused("The approval expired: press Connect again", false);
        }
        ++this.exchanges;
        return new DiscordOAuth.Tokens(this.accessToken, this.refreshToken, 604800L);
    }

    @Override
    public synchronized DiscordOAuth.Tokens refresh(String clientId, String clientSecret, String token) throws DiscordOAuth.Refused {
        if (!this.refreshToken.equals(token)) {
            throw new DiscordOAuth.Refused("Your Discord sign-in expired: press Connect again", true);
        }
        ++this.refreshes;
        ++this.tokenGen;
        this.accessToken = "fake-access-" + this.tokenGen;
        this.refreshToken = "fake-refresh-" + this.tokenGen;
        return new DiscordOAuth.Tokens(this.accessToken, this.refreshToken, 604800L);
    }

    synchronized void expireToken() {
        this.accessToken = "fake-access-expired-" + this.tokenGen;
    }

    synchronized String accessTokenForTest() {
        return this.accessToken;
    }

    @Override
    public DiscordTransport create() {
        return new Link();
    }

    void quit() {
        this.running = false;
    }

    void start() {
        this.running = true;
    }

    private static JsonObject dispatch(String evt, JsonObject data) {
        JsonObject o = new JsonObject();
        o.addProperty("cmd", "DISPATCH");
        o.addProperty("evt", evt);
        o.add("data", (JsonElement)data);
        return o;
    }

    private JsonObject user(String id) {
        String[] m = this.members.get(id);
        JsonObject u = new JsonObject();
        u.addProperty("id", id);
        u.addProperty("username", m == null ? "someone" : m[0].toLowerCase());
        u.addProperty("global_name", m == null ? "Someone" : m[0]);
        if (m == null || m[1].isEmpty()) {
            u.add("avatar", (JsonElement)JsonNull.INSTANCE);
        } else {
            u.addProperty("avatar", m[1]);
        }
        return u;
    }

    private JsonObject voiceState(String id, boolean selfMute, boolean selfDeaf) {
        JsonObject o = new JsonObject();
        JsonObject vs = new JsonObject();
        vs.addProperty("mute", Boolean.valueOf(false));
        vs.addProperty("deaf", Boolean.valueOf(false));
        vs.addProperty("self_mute", Boolean.valueOf(selfMute));
        vs.addProperty("self_deaf", Boolean.valueOf(selfDeaf));
        vs.addProperty("suppress", Boolean.valueOf(false));
        o.add("voice_state", (JsonElement)vs);
        o.add("user", (JsonElement)this.user(id));
        o.addProperty("nick", "");
        return o;
    }

    private JsonObject voiceSettings() {
        JsonObject o = new JsonObject();
        o.addProperty("mute", Boolean.valueOf(this.mute));
        o.addProperty("deaf", Boolean.valueOf(this.deaf));
        return o;
    }

    private JsonObject channel(String id) {
        JsonObject c = new JsonObject();
        c.addProperty("id", id);
        if (DM_CHANNEL.equals(id)) {
            c.addProperty("type", (Number)1);
            c.addProperty("name", "");
            return c;
        }
        if (TEXT_CHANNEL.equals(id)) {
            c.addProperty("type", (Number)0);
            c.addProperty("name", "general");
            c.addProperty("guild_id", GUILD);
            return c;
        }
        c.addProperty("type", (Number)2);
        c.addProperty("name", VOICE.equals(id) ? "General" : "Squad Room");
        c.addProperty("guild_id", GUILD);
        JsonArray states = new JsonArray();
        if (VOICE.equals(id)) {
            for (String m : this.members.keySet()) {
                states.add((JsonElement)this.voiceState(m, ME.equals(m) && this.mute, ME.equals(m) && this.deaf));
            }
        }
        c.add("voice_states", (JsonElement)states);
        return c;
    }

    private void event(String evt, String channel, JsonObject data) {
        if (this.link != null && this.subscriptions.contains(evt + (channel == null ? "" : ":" + channel))) {
            this.link.send(1, FakeDiscord.dispatch(evt, data), 0L);
        }
    }

    synchronized void join(String id, String name) {
        this.members.put(id, new String[]{name, ""});
        this.event("VOICE_STATE_CREATE", VOICE, this.voiceState(id, false, false));
    }

    synchronized void leave(String id) {
        JsonObject vs = this.voiceState(id, false, false);
        this.members.remove(id);
        this.event("VOICE_STATE_DELETE", VOICE, vs);
    }

    synchronized void speaking(String id, boolean on) {
        JsonObject d = new JsonObject();
        d.addProperty("user_id", id);
        d.addProperty("channel_id", VOICE);
        this.event(on ? "SPEAKING_START" : "SPEAKING_STOP", VOICE, d);
    }

    synchronized void setVoice(boolean mute, boolean deaf) {
        this.mute = mute;
        this.deaf = deaf;
        this.event("VOICE_SETTINGS_UPDATE", null, this.voiceSettings());
        this.event("VOICE_STATE_UPDATE", VOICE, this.voiceState(ME, mute, deaf));
    }

    synchronized void message(String fromId, String fromName, String text, boolean dm) {
        JsonObject author = new JsonObject();
        author.addProperty("id", fromId);
        author.addProperty("username", fromName.toLowerCase());
        author.addProperty("global_name", fromName);
        JsonObject msg = new JsonObject();
        msg.addProperty("content", text);
        msg.add("author", (JsonElement)author);
        JsonObject d = new JsonObject();
        d.addProperty("channel_id", dm ? DM_CHANNEL : TEXT_CHANNEL);
        d.add("message", (JsonElement)msg);
        d.addProperty("title", dm ? fromName : fromName + " (#general, Furiah's Test Server)");
        d.addProperty("body", text);
        this.event("NOTIFICATION_CREATE", null, d);
    }

    synchronized boolean inVoice() {
        return this.voiceChannel != null;
    }

    synchronized boolean[] voiceForTest() {
        return new boolean[]{this.mute, this.deaf};
    }

    synchronized int subscriptionsForTest() {
        return this.subscriptions.size();
    }

    final class Link
    implements DiscordTransport {
        private final List<Object[]> out = new ArrayList<Object[]>();
        private boolean open;
        private String clientId = "";

        Link() {
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public boolean open() {
            if (!FakeDiscord.this.running) {
                return false;
            }
            this.open = true;
            FakeDiscord fakeDiscord = FakeDiscord.this;
            synchronized (fakeDiscord) {
                FakeDiscord.this.link = this;
                FakeDiscord.this.subscriptions.clear();
            }
            return true;
        }

        @Override
        public void write(int opcode, String json) throws IOException {
            if (!this.open || !FakeDiscord.this.running) {
                this.open = false;
                throw new IOException("Discord quit");
            }
            JsonObject o = new JsonParser().parse(json).getAsJsonObject();
            if (opcode == 0) {
                ++FakeDiscord.this.handshakes;
                this.clientId = o.get("client_id").getAsString();
                if (!FakeDiscord.APP_ID.equals(this.clientId)) {
                    JsonObject c = new JsonObject();
                    c.addProperty("code", (Number)4000);
                    c.addProperty("message", "Invalid Client ID");
                    this.send(2, c, 0L);
                    return;
                }
                JsonObject d = new JsonObject();
                d.addProperty("v", (Number)1);
                d.add("user", (JsonElement)FakeDiscord.this.user(FakeDiscord.ME));
                this.send(1, FakeDiscord.dispatch("READY", d), 0L);
                return;
            }
            this.command(o);
        }

        @Override
        public synchronized DiscordTransport.Frame poll() throws IOException {
            if (!this.open) {
                throw new IOException("closed");
            }
            if (!FakeDiscord.this.running) {
                this.open = false;
                throw new IOException("Discord quit");
            }
            long now = System.currentTimeMillis();
            for (int i = 0; i < this.out.size(); ++i) {
                Object[] f = this.out.get(i);
                if ((Long)f[2] > now) continue;
                this.out.remove(i);
                return new DiscordTransport.Frame((Integer)f[0], (String)f[1]);
            }
            return null;
        }

        @Override
        public void close() {
            this.open = false;
        }

        synchronized void send(int opcode, JsonObject o, long delayMs) {
            this.out.add(new Object[]{opcode, o.toString(), System.currentTimeMillis() + delayMs});
        }

        private void answer(JsonObject cmd, JsonElement data) {
            JsonObject r = new JsonObject();
            r.addProperty("cmd", cmd.get("cmd").getAsString());
            r.add("data", (JsonElement)(data == null ? JsonNull.INSTANCE : data));
            if (cmd.has("evt")) {
                r.add("evt", cmd.get("evt"));
            }
            r.add("nonce", cmd.get("nonce"));
            this.send(1, r, 0L);
        }

        private void error(JsonObject cmd, int code, String message, long delayMs) {
            JsonObject r = new JsonObject();
            r.addProperty("cmd", cmd.get("cmd").getAsString());
            JsonObject d = new JsonObject();
            d.addProperty("code", (Number)code);
            d.addProperty("message", message);
            r.add("data", (JsonElement)d);
            r.addProperty("evt", "ERROR");
            r.add("nonce", cmd.get("nonce"));
            this.send(1, r, delayMs);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        private void command(JsonObject cmd) {
            String name = cmd.get("cmd").getAsString();
            JsonObject args = cmd.has("args") && cmd.get("args").isJsonObject() ? cmd.getAsJsonObject("args") : new JsonObject();
            FakeDiscord.this.commands.add(name + (cmd.has("evt") ? " " + cmd.get("evt").getAsString() : ""));
            FakeDiscord fakeDiscord = FakeDiscord.this;
            synchronized (fakeDiscord) {
                if ("AUTHORIZE".equals(name)) {
                    ++FakeDiscord.this.authorizes;
                    if (FakeDiscord.this.approve) {
                        JsonObject r = new JsonObject();
                        r.addProperty("cmd", "AUTHORIZE");
                        JsonObject d = new JsonObject();
                        d.addProperty("code", "fake-code");
                        r.add("data", (JsonElement)d);
                        r.add("nonce", cmd.get("nonce"));
                        this.send(1, r, FakeDiscord.this.approveDelayMs);
                    } else {
                        this.error(cmd, 5000, "OAuth2 Error: User cancelled the authorization", FakeDiscord.this.approveDelayMs);
                    }
                } else if ("AUTHENTICATE".equals(name)) {
                    String token;
                    ++FakeDiscord.this.authenticates;
                    String string = token = args.has("access_token") ? args.get("access_token").getAsString() : "";
                    if (!FakeDiscord.this.accessToken.equals(token)) {
                        this.error(cmd, 4009, "Invalid access token", 0L);
                        return;
                    }
                    JsonObject d = new JsonObject();
                    d.add("user", (JsonElement)FakeDiscord.this.user(FakeDiscord.ME));
                    JsonArray scopes = new JsonArray();
                    scopes.add((JsonElement)new JsonPrimitive("rpc"));
                    d.add("scopes", (JsonElement)scopes);
                    this.answer(cmd, (JsonElement)d);
                } else if ("GET_VOICE_SETTINGS".equals(name) || "SET_VOICE_SETTINGS".equals(name)) {
                    if ("SET_VOICE_SETTINGS".equals(name)) {
                        if (args.has("mute")) {
                            FakeDiscord.this.mute = args.get("mute").getAsBoolean();
                        }
                        if (args.has("deaf")) {
                            FakeDiscord.this.deaf = args.get("deaf").getAsBoolean();
                        }
                    }
                    this.answer(cmd, (JsonElement)FakeDiscord.this.voiceSettings());
                    if ("SET_VOICE_SETTINGS".equals(name)) {
                        FakeDiscord.this.event("VOICE_SETTINGS_UPDATE", null, FakeDiscord.this.voiceSettings());
                        if (FakeDiscord.this.voiceChannel != null) {
                            FakeDiscord.this.event("VOICE_STATE_UPDATE", FakeDiscord.VOICE, FakeDiscord.this.voiceState(FakeDiscord.ME, FakeDiscord.this.mute, FakeDiscord.this.deaf));
                        }
                    }
                } else if ("SUBSCRIBE".equals(name) || "UNSUBSCRIBE".equals(name)) {
                    String key = cmd.get("evt").getAsString() + (args.has("channel_id") ? ":" + args.get("channel_id").getAsString() : "");
                    if ("SUBSCRIBE".equals(name)) {
                        FakeDiscord.this.subscriptions.add(key);
                    } else {
                        FakeDiscord.this.subscriptions.remove(key);
                    }
                    JsonObject d = new JsonObject();
                    d.add("evt", cmd.get("evt"));
                    this.answer(cmd, (JsonElement)d);
                } else if ("GET_SELECTED_VOICE_CHANNEL".equals(name)) {
                    this.answer(cmd, (JsonElement)(FakeDiscord.this.voiceChannel == null ? null : FakeDiscord.this.channel(FakeDiscord.this.voiceChannel)));
                } else if ("GET_CHANNEL".equals(name)) {
                    this.answer(cmd, (JsonElement)FakeDiscord.this.channel(args.get("channel_id").getAsString()));
                } else if ("GET_GUILD".equals(name)) {
                    JsonObject g = new JsonObject();
                    g.addProperty("id", FakeDiscord.GUILD);
                    g.addProperty("name", "Furiah's Test Server");
                    this.answer(cmd, (JsonElement)g);
                } else if ("SELECT_VOICE_CHANNEL".equals(name)) {
                    JsonElement id = args.get("channel_id");
                    FakeDiscord.this.voiceChannel = id == null || id.isJsonNull() ? null : id.getAsString();
                    this.answer(cmd, (JsonElement)(FakeDiscord.this.voiceChannel == null ? null : FakeDiscord.this.channel(FakeDiscord.this.voiceChannel)));
                    JsonObject d = new JsonObject();
                    d.add("channel_id", (JsonElement)(FakeDiscord.this.voiceChannel == null ? JsonNull.INSTANCE : new JsonPrimitive(FakeDiscord.this.voiceChannel)));
                    d.add("guild_id", (JsonElement)(FakeDiscord.this.voiceChannel == null ? JsonNull.INSTANCE : new JsonPrimitive(FakeDiscord.GUILD)));
                    FakeDiscord.this.event("VOICE_CHANNEL_SELECT", null, d);
                } else if ("SELECT_TEXT_CHANNEL".equals(name)) {
                    FakeDiscord.this.lastTextChannel = args.get("channel_id").getAsString();
                    this.answer(cmd, (JsonElement)FakeDiscord.this.channel(FakeDiscord.this.lastTextChannel));
                } else {
                    this.error(cmd, 4000, "Unknown command " + name, 0L);
                }
            }
        }
    }
}


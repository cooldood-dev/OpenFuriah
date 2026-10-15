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
package com.furiah.visuals.module.watermark.discord;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.watermark.discord.DiscordEvent;
import com.furiah.visuals.module.watermark.discord.DiscordOAuth;
import com.furiah.visuals.module.watermark.discord.DiscordSecrets;
import com.furiah.visuals.module.watermark.discord.DiscordState;
import com.furiah.visuals.module.watermark.discord.DiscordTransport;
import com.furiah.visuals.module.watermark.discord.UnixSocketTransport;
import com.furiah.visuals.module.watermark.discord.WindowsPipeTransport;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class DiscordClient {
    static final String[] SCOPES = new String[]{"rpc", "rpc.voice.read", "rpc.voice.write", "rpc.notifications.read", "identify"};
    private static final String[] GLOBAL_EVENTS = new String[]{"VOICE_CHANNEL_SELECT", "VOICE_SETTINGS_UPDATE", "VOICE_CONNECTION_STATUS", "NOTIFICATION_CREATE"};
    private static final String[] CHANNEL_EVENTS = new String[]{"VOICE_STATE_CREATE", "VOICE_STATE_UPDATE", "VOICE_STATE_DELETE", "SPEAKING_START", "SPEAKING_STOP"};
    private static final long FIRST_RETRY_MS = 5000L;
    private static final long MAX_RETRY_MS = 30000L;
    private static final long CALL_TIMEOUT_MS = 8000L;
    private static final long READY_TIMEOUT_MS = 10000L;
    private static final long APPROVAL_TIMEOUT_MS = 600000L;
    private static final long REFRESH_BEFORE_MS = 86400000L;
    private static final long JOIN_QUIET_MS = 1500L;
    private static final long IDLE_SLEEP_MS = 12L;
    private static final int MAX_EVENTS = 32;
    private final Object lock = new Object();
    private final File file;
    private volatile DiscordTransport.Factory factory;
    private volatile DiscordOAuth oauth;
    private volatile boolean wanted;
    private volatile boolean connectRequested;
    private volatile String[] pendingApp;
    private volatile boolean forgetRequested;
    private volatile DiscordSecrets secrets;
    private volatile DiscordState state = DiscordState.OFF;
    private final ConcurrentLinkedQueue<Command> commands = new ConcurrentLinkedQueue();
    private final ConcurrentLinkedQueue<DiscordEvent> events = new ConcurrentLinkedQueue();
    private Thread worker;
    private volatile boolean stopped;
    private DiscordTransport transport;
    private final Map<String, JsonObject> early = new HashMap<String, JsonObject>();
    private final ConcurrentLinkedQueue<Step> followUps = new ConcurrentLinkedQueue();
    private DiscordState.Status status = DiscordState.Status.OFF;
    private String message = "";
    private long nextAttemptMs;
    private long retryDelayMs = 5000L;
    private boolean wasConnected;
    private boolean reapprove;
    private boolean sessionConnected;
    private String userId = "";
    private String userName = "";
    private String userAvatar = "";
    private boolean mute;
    private boolean deaf;
    private String channelId;
    private String channelName;
    private String guildId;
    private String guildName = "";
    private String voiceState = "";
    private final LinkedHashMap<String, MemberInfo> members = new LinkedHashMap();
    private final Set<String> speakingIds = new HashSet<String>();
    private final Map<String, Integer> channelTypes = new HashMap<String, Integer>();
    private final Map<String, String> channelNames = new HashMap<String, String>();
    private final Map<String, String> guildNames = new HashMap<String, String>();
    private long quietUntilMs;
    private long nextRefreshCheckMs;
    private int version;
    private final Set<String> logged = new HashSet<String>();

    public DiscordClient(File file) {
        this.file = file;
        this.factory = DiscordClient.platformTransport();
        this.oauth = DiscordOAuth.HTTPS;
        this.secrets = DiscordSecrets.load(file);
    }

    public static DiscordTransport.Factory platformTransport() {
        if (WindowsPipeTransport.supported()) {
            return new DiscordTransport.Factory(){

                @Override
                public DiscordTransport create() {
                    return new WindowsPipeTransport();
                }
            };
        }
        if (UnixSocketTransport.supported()) {
            return new DiscordTransport.Factory(){

                @Override
                public DiscordTransport create() {
                    return new UnixSocketTransport();
                }
            };
        }
        return null;
    }

    public void setWanted(boolean on) {
        if (on != this.wanted) {
            this.wanted = on;
            if (on) {
                this.ensureWorker();
            }
            this.wake();
        }
    }

    public DiscordState state() {
        return this.state;
    }

    public DiscordEvent pollEvent() {
        return this.events.poll();
    }

    public DiscordSecrets secrets() {
        return this.secrets;
    }

    public void connect(String clientId, String clientSecret) {
        this.pendingApp = new String[]{clientId == null ? "" : clientId.trim(), clientSecret == null ? "" : clientSecret.trim()};
        this.connectRequested = true;
        this.ensureWorker();
        this.wake();
    }

    public void forget() {
        this.forgetRequested = true;
        this.connectRequested = false;
        this.pendingApp = null;
        this.ensureWorker();
        this.wake();
    }

    public void setMute(final boolean on) {
        JsonObject a = new JsonObject();
        a.addProperty("mute", Boolean.valueOf(on));
        this.send("SET_VOICE_SETTINGS", a, new Step(){

            @Override
            public void run() {
                DiscordClient.this.mute = on;
                DiscordClient.this.publish();
            }
        });
    }

    public void setDeaf(final boolean on) {
        JsonObject a = new JsonObject();
        a.addProperty("deaf", Boolean.valueOf(on));
        this.send("SET_VOICE_SETTINGS", a, new Step(){

            @Override
            public void run() {
                DiscordClient.this.deaf = on;
                DiscordClient.this.publish();
            }
        });
    }

    public void leaveVoice() {
        JsonObject a = new JsonObject();
        a.add("channel_id", (JsonElement)JsonNull.INSTANCE);
        this.send("SELECT_VOICE_CHANNEL", a, null);
    }

    public void openChannel(String id) {
        if (id == null || id.isEmpty()) {
            return;
        }
        JsonObject a = new JsonObject();
        a.addProperty("channel_id", id);
        this.send("SELECT_TEXT_CHANNEL", a, null);
    }

    private void send(String cmd, JsonObject args, Step before) {
        if (this.state.status != DiscordState.Status.CONNECTED) {
            return;
        }
        this.commands.add(new Command(cmd, args, before));
        this.wake();
    }

    public void shutdown() {
        this.stopped = true;
        this.wanted = false;
        this.wake();
    }

    public void useForTest(DiscordTransport.Factory testFactory, DiscordOAuth testOAuth) {
        this.factory = testFactory != null ? testFactory : DiscordClient.platformTransport();
        this.oauth = testOAuth != null ? testOAuth : DiscordOAuth.HTTPS;
        this.nextAttemptMs = 0L;
        this.retryDelayMs = 5000L;
        this.wanted = false;
        this.wake();
    }

    public void retryNowForTest() {
        this.nextAttemptMs = 0L;
        this.wake();
    }

    public void reloadForTest() {
        this.secrets = DiscordSecrets.load(this.file);
        this.nextAttemptMs = 0L;
        this.wake();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void ensureWorker() {
        Object object = this.lock;
        synchronized (object) {
            if (this.worker == null || !this.worker.isAlive()) {
                this.worker = new Thread(new Runnable(){

                    @Override
                    public void run() {
                        DiscordClient.this.loop();
                    }
                }, "Furiah's Visuals Discord");
                this.worker.setDaemon(true);
                this.worker.start();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void wake() {
        Object object = this.lock;
        synchronized (object) {
            this.lock.notifyAll();
        }
    }

    private void loop() {
        while (!this.stopped) {
            try {
                this.step();
            }
            catch (Throwable t) {
                this.logOnce("crash:" + t.getClass().getName(), "Discord: unexpected error", t);
                DiscordClient.sleep(1000L);
            }
        }
        this.closeTransport();
    }

    private void step() {
        boolean authorize;
        DiscordSecrets s;
        String[] app;
        if (this.forgetRequested) {
            this.forgetNow();
        }
        if ((app = this.pendingApp) != null) {
            this.pendingApp = null;
            this.secrets = s = this.secrets.withApp(app[0], app[1]);
            this.save(s);
        }
        if (!this.wanted) {
            this.setStatus(DiscordState.Status.OFF, "");
            this.waitForChange(0L);
            return;
        }
        if (this.factory == null) {
            this.setStatus(DiscordState.Status.UNSUPPORTED, "Discord's local connection needs Java 16 or newer on Linux and macOS");
            this.waitForChange(0L);
            return;
        }
        s = this.secrets;
        if (!s.hasApp()) {
            this.connectRequested = false;
            this.setStatus(DiscordState.Status.NOT_SET_UP, "");
            this.waitForChange(0L);
            return;
        }
        if (s.hasToken() && !s.scopesCurrent()) {
            this.secrets = s = s.withoutTokens();
            this.save(s);
            FuriahsVisuals.LOG.info("Discord: the module asks for different permissions now ({}); press Connect to approve them", new Object[]{DiscordSecrets.currentScopes()});
            this.reapprove = true;
        }
        if (authorize = this.connectRequested) {
            this.reapprove = false;
        }
        if (!authorize && !s.hasToken()) {
            if (this.status != DiscordState.Status.FAILED) {
                this.setStatus(DiscordState.Status.NEEDS_CONNECT, this.reapprove ? "The Discord module asks for different permissions now: press Connect to approve them" : "");
            }
            this.waitForChange(0L);
            return;
        }
        long wait = this.nextAttemptMs - System.currentTimeMillis();
        if (wait > 0L && !authorize) {
            this.waitForChange(Math.min(wait, 1000L));
            return;
        }
        this.sessionConnected = false;
        try {
            this.session(s, authorize);
        }
        catch (Aborted aborted) {
        }
        catch (NotRunning e) {
            if (authorize) {
                this.connectRequested = false;
                this.fail("Discord isn't running: start it, then press Connect", false);
            } else {
                this.setStatus(DiscordState.Status.NOT_RUNNING, "Discord isn't running");
                this.retryLater();
            }
        }
        catch (Failure f) {
            if (authorize) {
                this.connectRequested = false;
            }
            this.fail(f.getMessage(), f.clearTokens);
        }
        catch (RpcError e) {
            if (authorize) {
                this.connectRequested = false;
            }
            this.fail("Discord: " + e.getMessage(), false);
        }
        catch (Offline e) {
            this.setStatus(DiscordState.Status.CONNECTING, "Couldn't reach discord.com to renew your sign-in: trying again\u2026");
            this.retryLater();
        }
        catch (Closed e) {
            if (e.code == 4000) {
                if (authorize) {
                    this.connectRequested = false;
                }
                this.fail("Discord doesn't know this Client ID: copy it from your app's page again", false);
            } else {
                this.lostConnection(authorize, e);
            }
        }
        catch (IOException e) {
            this.lostConnection(authorize, e);
        }
    }

    private void lostConnection(boolean authorize, IOException e) {
        this.logOnce("io:" + e.getMessage(), "Discord: connection ended (" + e.getMessage() + ")", null);
        if (authorize && !this.sessionConnected) {
            this.connectRequested = false;
            this.fail("Lost the connection to Discord: press Connect again", false);
            return;
        }
        this.setStatus(DiscordState.Status.NOT_RUNNING, "Discord isn't running");
        if (this.wasConnected) {
            this.wasConnected = false;
            this.retryDelayMs = 5000L;
        }
        this.retryLater();
    }

    private void retryLater() {
        this.nextAttemptMs = System.currentTimeMillis() + this.retryDelayMs;
        this.retryDelayMs = Math.min(30000L, this.retryDelayMs * 3L / 2L);
    }

    private void fail(String why, boolean clearTokens) {
        if (clearTokens && this.secrets.hasToken()) {
            DiscordSecrets s;
            this.secrets = s = this.secrets.withoutTokens();
            this.save(s);
        }
        this.nextAttemptMs = System.currentTimeMillis() + 30000L;
        this.setStatus(DiscordState.Status.FAILED, why);
        this.events.add(new DiscordEvent(DiscordEvent.Kind.FAILED, "", why, null, ""));
        this.trimEvents();
        this.logOnce("fail:" + why, "Discord: " + why, null);
    }

    private void forgetNow() {
        this.forgetRequested = false;
        this.closeTransport();
        this.resetVoice();
        this.secrets = DiscordSecrets.NONE;
        if (!DiscordSecrets.delete(this.file)) {
            this.logOnce("delete", "Discord: could not delete " + this.file, null);
        }
        this.userAvatar = "";
        this.userName = "";
        this.userId = "";
        this.setStatus(DiscordState.Status.NOT_SET_UP, "");
    }

    private void save(DiscordSecrets s) {
        try {
            s.save(this.file);
        }
        catch (IOException e) {
            this.logOnce("save", "Discord: could not save " + this.file.getName(), e);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void waitForChange(long ms) {
        Object object = this.lock;
        synchronized (object) {
            try {
                this.lock.wait(ms <= 0L ? 2000L : ms);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void session(DiscordSecrets s, boolean authorize) throws IOException, RpcError, Aborted, Failure, NotRunning {
        DiscordTransport t = this.factory.create();
        if (authorize || this.status == DiscordState.Status.OFF) {
            this.setStatus(DiscordState.Status.CONNECTING, "Connecting to Discord\u2026");
        }
        if (!t.open()) {
            throw new NotRunning();
        }
        this.transport = t;
        this.early.clear();
        this.followUps.clear();
        try {
            JsonObject auth;
            JsonObject hs = new JsonObject();
            hs.addProperty("v", (Number)1);
            hs.addProperty("client_id", s.clientId);
            t.write(0, hs.toString());
            this.awaitReady();
            this.retryDelayMs = 5000L;
            if (authorize) {
                s = this.authorize(s);
            } else if (s.expiresAt > 0L && s.expiresAt - System.currentTimeMillis() < 86400000L && !s.refreshToken.isEmpty()) {
                try {
                    s = this.refresh(s);
                }
                catch (Offline offline) {
                    // empty catch block
                }
            }
            try {
                auth = this.call("AUTHENTICATE", DiscordClient.token(s), null, 8000L);
            }
            catch (RpcError e) {
                if (authorize || s.refreshToken.isEmpty()) {
                    throw new Failure("Discord refused the sign-in: press Connect again", true);
                }
                s = this.refresh(s);
                try {
                    auth = this.call("AUTHENTICATE", DiscordClient.token(s), null, 8000L);
                }
                catch (RpcError e2) {
                    throw new Failure("Your Discord sign-in expired: press Connect again", true);
                }
            }
            JsonObject user = DiscordClient.obj(auth, "user");
            this.userId = DiscordClient.str(user, "id");
            this.userName = DiscordClient.displayName(null, user);
            this.userAvatar = DiscordClient.str(user, "avatar");
            if (!this.userName.equals(s.userName)) {
                this.secrets = s = s.withUser(this.userName);
                this.save(s);
            }
            if (authorize) {
                this.connectRequested = false;
            }
            this.wasConnected = true;
            try {
                JsonObject vs = this.call("GET_VOICE_SETTINGS", null, null, 8000L);
                this.mute = DiscordClient.bool(vs, "mute");
                this.deaf = DiscordClient.bool(vs, "deaf");
            }
            catch (RpcError e) {
                this.logOnce("voice-settings", "Discord: GET_VOICE_SETTINGS failed (" + e.getMessage() + ")", null);
            }
            for (String evt : GLOBAL_EVENTS) {
                this.subscribe(evt, null, true);
            }
            try {
                JsonObject ch = this.call("GET_SELECTED_VOICE_CHANNEL", null, null, 8000L);
                if (ch != null && ch.has("id")) {
                    this.enterChannel(ch);
                }
            }
            catch (RpcError e) {
                this.logOnce("voice-channel", "Discord: GET_SELECTED_VOICE_CHANNEL failed (" + e.getMessage() + ")", null);
            }
            this.sessionConnected = true;
            this.setStatus(DiscordState.Status.CONNECTED, "");
            this.events.add(new DiscordEvent(DiscordEvent.Kind.CONNECTED, this.userName, authorize ? "signed in" : "connected", null, ""));
            this.trimEvents();
            FuriahsVisuals.LOG.info("Discord: connected as {}", new Object[]{this.userName});
            this.pump();
        }
        finally {
            this.closeTransport();
            this.resetVoice();
        }
    }

    private static JsonObject token(DiscordSecrets s) {
        JsonObject a = new JsonObject();
        a.addProperty("access_token", s.accessToken);
        return a;
    }

    private void awaitReady() throws IOException, Aborted {
        long until = System.currentTimeMillis() + 10000L;
        while (true) {
            DiscordTransport.Frame f;
            if ((f = this.transport.poll()) == null) {
                if (System.currentTimeMillis() > until) {
                    throw new IOException("no answer to the handshake");
                }
                this.checkAbort(false);
                DiscordClient.sleep(12L);
                continue;
            }
            if (f.opcode == 2) {
                throw DiscordClient.closed(f.json);
            }
            if (f.opcode == 3) {
                this.transport.write(4, f.json);
                continue;
            }
            JsonObject o = DiscordClient.parse(f.json);
            if (o != null && "READY".equals(DiscordClient.str(o, "evt"))) break;
        }
    }

    private DiscordSecrets authorize(DiscordSecrets s) throws IOException, RpcError, Aborted, Failure {
        DiscordSecrets signed;
        DiscordOAuth.Tokens tk;
        JsonObject r;
        JsonObject args = new JsonObject();
        args.addProperty("client_id", s.clientId);
        JsonArray scopes = new JsonArray();
        for (String scope : SCOPES) {
            scopes.add((JsonElement)new JsonPrimitive(scope));
        }
        args.add("scopes", (JsonElement)scopes);
        this.setStatus(DiscordState.Status.WAITING_APPROVAL, "Approve Furiah's Visuals in the Discord app\u2026");
        try {
            r = this.call("AUTHORIZE", args, null, 600000L);
        }
        catch (RpcError e) {
            String m;
            String string = m = e.getMessage() == null ? "" : e.getMessage();
            if (m.toLowerCase().contains("cancel") || m.toLowerCase().contains("denied") || m.toLowerCase().contains("closed")) {
                throw new Failure("Not approved in Discord: press Connect to try again", false);
            }
            throw new Failure("Discord: " + m + " (is this your own app, and is " + "http://127.0.0.1" + " added as a Redirect?)", false);
        }
        catch (IOException e) {
            if (e instanceof Closed) {
                throw e;
            }
            throw new Failure("Nothing was approved in Discord: press Connect to try again", false);
        }
        String code = DiscordClient.str(r, "code");
        if (code.isEmpty()) {
            throw new Failure("Discord gave no approval code: press Connect to try again", false);
        }
        this.setStatus(DiscordState.Status.CONNECTING, "Signing in\u2026");
        try {
            tk = this.oauth.exchange(s.clientId, s.clientSecret, code);
        }
        catch (DiscordOAuth.Refused e) {
            throw new Failure(e.getMessage(), false);
        }
        catch (IOException e) {
            throw new Failure("Couldn't reach discord.com: check your internet connection", false);
        }
        this.secrets = signed = s.withTokens(tk.access, tk.refresh, System.currentTimeMillis() + tk.expiresInSeconds * 1000L);
        this.save(signed);
        return signed;
    }

    private DiscordSecrets refresh(DiscordSecrets s) throws Failure, Offline {
        DiscordSecrets fresh;
        DiscordOAuth.Tokens tk;
        try {
            tk = this.oauth.refresh(s.clientId, s.clientSecret, s.refreshToken);
        }
        catch (DiscordOAuth.Refused e) {
            throw new Failure(e.getMessage(), e.signInAgain);
        }
        catch (IOException e) {
            throw new Offline(e);
        }
        this.secrets = fresh = s.withTokens(tk.access, tk.refresh, System.currentTimeMillis() + tk.expiresInSeconds * 1000L);
        this.save(fresh);
        return fresh;
    }

    private void pump() throws IOException, Aborted {
        this.nextRefreshCheckMs = System.currentTimeMillis() + 60000L;
        while (true) {
            long now;
            Command c;
            Step step;
            this.checkAbort(true);
            while ((step = this.followUps.poll()) != null) {
                this.runQuietly(step);
            }
            while ((c = this.commands.poll()) != null) {
                final Command cmd = c;
                if (cmd.before != null) {
                    this.runQuietly(cmd.before);
                }
                this.runQuietly(new Step(){

                    @Override
                    public void run() throws IOException, RpcError, Aborted {
                        try {
                            DiscordClient.this.call(cmd.cmd, cmd.args, null, 8000L);
                        }
                        catch (RpcError e) {
                            if ("SET_VOICE_SETTINGS".equals(cmd.cmd)) {
                                JsonObject vs = DiscordClient.this.call("GET_VOICE_SETTINGS", null, null, 8000L);
                                DiscordClient.this.mute = DiscordClient.bool(vs, "mute");
                                DiscordClient.this.deaf = DiscordClient.bool(vs, "deaf");
                                DiscordClient.this.publish();
                            }
                            throw e;
                        }
                    }
                });
            }
            if (!this.pumpOnce(null)) {
                DiscordClient.sleep(12L);
            }
            if ((now = System.currentTimeMillis()) < this.nextRefreshCheckMs) continue;
            this.nextRefreshCheckMs = now + 60000L;
            this.refreshIfDue();
        }
    }

    private void refreshIfDue() {
        DiscordSecrets s = this.secrets;
        if (s.expiresAt <= 0L || s.refreshToken.isEmpty() || s.expiresAt - System.currentTimeMillis() > 86400000L) {
            return;
        }
        try {
            this.refresh(s);
        }
        catch (Failure f) {
            if (f.clearTokens) {
                DiscordSecrets cleared;
                this.secrets = cleared = this.secrets.withoutTokens();
                this.save(cleared);
            }
            this.logOnce("refresh:" + f.getMessage(), "Discord: " + f.getMessage(), null);
        }
        catch (IOException e) {
            this.nextRefreshCheckMs = System.currentTimeMillis() + 600000L;
        }
    }

    private void runQuietly(Step step) throws IOException, Aborted {
        try {
            step.run();
        }
        catch (RpcError e) {
            this.logOnce("rpc:" + e.code, "Discord: " + e.getMessage() + " (" + e.code + ")", null);
        }
    }

    private void checkAbort(boolean connected) throws Aborted {
        if (!this.wanted || this.forgetRequested || this.stopped || connected && this.connectRequested || this.factory == null) {
            throw new Aborted();
        }
    }

    private JsonObject call(String cmd, JsonObject args, String evt, long timeoutMs) throws IOException, RpcError, Aborted {
        String nonce = UUID.randomUUID().toString();
        JsonObject o = new JsonObject();
        o.addProperty("cmd", cmd);
        o.add("args", (JsonElement)(args != null ? args : new JsonObject()));
        if (evt != null) {
            o.addProperty("evt", evt);
        }
        o.addProperty("nonce", nonce);
        this.transport.write(1, o.toString());
        long until = System.currentTimeMillis() + timeoutMs;
        while (true) {
            JsonObject r;
            if ((r = this.early.remove(nonce)) == null && this.pumpOnce(nonce)) {
                r = this.early.remove(nonce);
            }
            if (r != null) {
                if ("ERROR".equals(DiscordClient.str(r, "evt"))) {
                    JsonObject d = DiscordClient.obj(r, "data");
                    throw new RpcError(d.has("code") ? d.get("code").getAsInt() : 0, DiscordClient.str(d, "message"));
                }
                JsonElement data = r.get("data");
                return data != null && data.isJsonObject() ? data.getAsJsonObject() : null;
            }
            if (System.currentTimeMillis() > until) {
                throw new IOException(cmd + " got no answer");
            }
            this.checkAbort(!"AUTHORIZE".equals(cmd) && this.status == DiscordState.Status.CONNECTED);
            DiscordClient.sleep(12L);
        }
    }

    private void subscribe(String evt, String channel, boolean on) throws IOException, Aborted {
        JsonObject args = new JsonObject();
        if (channel != null) {
            args.addProperty("channel_id", channel);
        }
        try {
            this.call(on ? "SUBSCRIBE" : "UNSUBSCRIBE", args, evt, 8000L);
        }
        catch (RpcError e) {
            this.logOnce("sub:" + evt, "Discord: " + (on ? "SUBSCRIBE " : "UNSUBSCRIBE ") + evt + " failed (" + e.getMessage() + ")", null);
        }
    }

    private boolean pumpOnce(String waitingFor) throws IOException {
        DiscordTransport.Frame f = this.transport.poll();
        if (f == null) {
            return false;
        }
        switch (f.opcode) {
            case 3: {
                this.transport.write(4, f.json);
                return true;
            }
            case 2: {
                throw DiscordClient.closed(f.json);
            }
            case 1: {
                break;
            }
            default: {
                return true;
            }
        }
        JsonObject o = DiscordClient.parse(f.json);
        if (o == null) {
            return true;
        }
        String nonce = DiscordClient.str(o, "nonce");
        if (!nonce.isEmpty()) {
            this.early.put(nonce, o);
            if (this.early.size() > 64) {
                this.early.clear();
                if (waitingFor != null) {
                    this.early.put(nonce, o);
                }
            }
            return true;
        }
        if ("DISPATCH".equals(DiscordClient.str(o, "cmd"))) {
            JsonElement d = o.get("data");
            this.dispatch(DiscordClient.str(o, "evt"), d != null && d.isJsonObject() ? d.getAsJsonObject() : new JsonObject());
        }
        return true;
    }

    private static Closed closed(String json) {
        JsonObject o = DiscordClient.parse(json);
        int code = o != null && o.has("code") ? o.get("code").getAsInt() : 0;
        return new Closed(code, o != null ? DiscordClient.str(o, "message") : "closed");
    }

    private void dispatch(String evt, final JsonObject data) {
        long now = System.currentTimeMillis();
        if ("VOICE_CHANNEL_SELECT".equals(evt)) {
            final String id = DiscordClient.strOrNull(data, "channel_id");
            if (id == null ? this.channelId != null : !id.equals(this.channelId)) {
                this.followUps.add(new Step(){

                    @Override
                    public void run() throws IOException, RpcError, Aborted {
                        DiscordClient.this.switchChannel(id);
                    }
                });
            }
        } else if ("VOICE_SETTINGS_UPDATE".equals(evt)) {
            MemberInfo me;
            if (data.has("mute")) {
                this.mute = DiscordClient.bool(data, "mute");
            }
            if (data.has("deaf")) {
                this.deaf = DiscordClient.bool(data, "deaf");
            }
            if ((me = this.members.get(this.userId)) != null) {
                me.mute = this.mute || this.deaf;
                me.deaf = this.deaf;
            }
            this.publish();
        } else if ("VOICE_CONNECTION_STATUS".equals(evt)) {
            this.voiceState = DiscordClient.str(data, "state");
            this.publish();
        } else if ("VOICE_STATE_CREATE".equals(evt) || "VOICE_STATE_UPDATE".equals(evt)) {
            if (this.channelId == null) {
                return;
            }
            MemberInfo m = this.member(data);
            if (m == null) {
                return;
            }
            boolean isNew = !this.members.containsKey(m.id);
            this.members.put(m.id, m);
            if (isNew && "VOICE_STATE_CREATE".equals(evt) && !m.id.equals(this.userId) && now >= this.quietUntilMs) {
                this.event(new DiscordEvent(DiscordEvent.Kind.JOIN, m.name, "joined", null, ""));
            }
            this.publish();
        } else if ("VOICE_STATE_DELETE".equals(evt)) {
            MemberInfo m = this.member(data);
            if (m == null) {
                return;
            }
            MemberInfo gone = (MemberInfo)this.members.remove(m.id);
            this.speakingIds.remove(m.id);
            if (gone != null && !m.id.equals(this.userId)) {
                this.event(new DiscordEvent(DiscordEvent.Kind.LEAVE, gone.name, "left", null, ""));
            }
            this.publish();
        } else if ("SPEAKING_START".equals(evt) || "SPEAKING_STOP".equals(evt)) {
            String id = DiscordClient.str(data, "user_id");
            if (!id.isEmpty()) {
                if ("SPEAKING_START".equals(evt)) {
                    this.speakingIds.add(id);
                } else {
                    this.speakingIds.remove(id);
                }
                this.publish();
            }
        } else if ("NOTIFICATION_CREATE".equals(evt)) {
            this.followUps.add(new Step(){

                @Override
                public void run() throws IOException, RpcError, Aborted {
                    DiscordClient.this.notification(data);
                }
            });
        }
    }

    private void event(DiscordEvent e) {
        this.events.add(e);
        this.trimEvents();
    }

    private void trimEvents() {
        while (this.events.size() > 32) {
            this.events.poll();
        }
    }

    private void switchChannel(String id) throws IOException, RpcError, Aborted {
        JsonObject ch;
        if (id == null ? this.channelId == null : id.equals(this.channelId)) {
            return;
        }
        if (this.channelId != null) {
            for (String evt : CHANNEL_EVENTS) {
                this.subscribe(evt, this.channelId, false);
            }
        }
        this.resetVoice();
        this.publish();
        if (id != null && (ch = this.call("GET_CHANNEL", DiscordClient.channelArgs(id), null, 8000L)) != null) {
            this.enterChannel(ch);
        }
    }

    private static JsonObject channelArgs(String id) {
        JsonObject a = new JsonObject();
        a.addProperty("channel_id", id);
        return a;
    }

    private void enterChannel(JsonObject ch) throws IOException, Aborted {
        this.channelId = DiscordClient.str(ch, "id");
        this.channelName = DiscordClient.str(ch, "name");
        this.guildId = DiscordClient.strOrNull(ch, "guild_id");
        this.members.clear();
        this.speakingIds.clear();
        JsonElement states = ch.get("voice_states");
        if (states != null && states.isJsonArray()) {
            for (JsonElement e : states.getAsJsonArray()) {
                MemberInfo m;
                if (!e.isJsonObject() || (m = this.member(e.getAsJsonObject())) == null) continue;
                this.members.put(m.id, m);
            }
        }
        this.quietUntilMs = System.currentTimeMillis() + 1500L;
        this.publish();
        for (String evt : CHANNEL_EVENTS) {
            this.subscribe(evt, this.channelId, true);
        }
        this.guildName = "";
        if (this.guildId != null) {
            String known = this.guildNames.get(this.guildId);
            if (known == null) {
                try {
                    JsonObject a = new JsonObject();
                    a.addProperty("guild_id", this.guildId);
                    JsonObject g = this.call("GET_GUILD", a, null, 8000L);
                    known = g == null ? "" : DiscordClient.str(g, "name");
                }
                catch (RpcError e) {
                    known = "";
                }
                this.guildNames.put(this.guildId, known);
            }
            this.guildName = known;
        }
        this.publish();
    }

    private void notification(JsonObject data) throws IOException, Aborted {
        String channel = DiscordClient.str(data, "channel_id");
        JsonObject msg = DiscordClient.obj(data, "message");
        JsonObject author = DiscordClient.obj(msg, "author");
        String title = DiscordClient.str(data, "title");
        String name = DiscordClient.first(DiscordClient.str(author, "global_name"), DiscordClient.str(author, "username"), title);
        String text = DiscordClient.first(DiscordClient.str(data, "body"), DiscordClient.str(msg, "content"));
        Integer type = this.channelTypes.get(channel);
        if (type == null && !channel.isEmpty()) {
            try {
                JsonObject ch = this.call("GET_CHANNEL", DiscordClient.channelArgs(channel), null, 8000L);
                type = ch != null && ch.has("type") ? ch.get("type").getAsInt() : -1;
                if (ch != null) {
                    this.channelNames.put(channel, DiscordClient.str(ch, "name"));
                }
            }
            catch (RpcError e) {
                type = -1;
            }
            this.channelTypes.put(channel, type);
        }
        int t = type == null ? -1 : type;
        boolean dm = t == 1 || t == 3 || t < 0 && !title.contains("#");
        String where = "";
        if (!dm) {
            String cn = this.channelNames.get(channel);
            where = cn != null && !cn.isEmpty() ? "#" + cn : DiscordClient.whereFromTitle(title);
        }
        this.event(new DiscordEvent(dm ? DiscordEvent.Kind.DM : DiscordEvent.Kind.MENTION, name, text, channel.isEmpty() ? null : channel, where));
    }

    private static String whereFromTitle(String title) {
        int a = title.indexOf("(#");
        if (a < 0) {
            return "";
        }
        int b = title.indexOf(44, a);
        int c = title.indexOf(41, a);
        int end = b > 0 ? b : c;
        return end > a ? title.substring(a + 1, end) : "";
    }

    private MemberInfo member(JsonObject data) {
        JsonObject vs;
        JsonObject user = DiscordClient.obj(data, "user");
        String id = DiscordClient.str(user, "id");
        if (id.isEmpty()) {
            id = DiscordClient.str(data, "user_id");
        }
        if (id.isEmpty()) {
            return null;
        }
        MemberInfo m = new MemberInfo(id);
        MemberInfo known = this.members.get(id);
        m.name = DiscordClient.displayName(data, user);
        if (m.name.isEmpty() && known != null) {
            m.name = known.name;
        }
        m.avatar = DiscordClient.str(user, "avatar");
        if (m.avatar.isEmpty() && known != null && !user.has("avatar")) {
            m.avatar = known.avatar;
        }
        m.mute = DiscordClient.bool(vs = DiscordClient.obj(data, "voice_state"), "mute") || DiscordClient.bool(vs, "self_mute") || DiscordClient.bool(vs, "suppress");
        m.deaf = DiscordClient.bool(vs, "deaf") || DiscordClient.bool(vs, "self_deaf");
        return m;
    }

    private static String displayName(JsonObject voiceState, JsonObject user) {
        return DiscordClient.first(voiceState != null ? DiscordClient.str(voiceState, "nick") : "", DiscordClient.str(user, "global_name"), DiscordClient.str(user, "username"));
    }

    private void resetVoice() {
        this.channelId = null;
        this.channelName = null;
        this.guildId = null;
        this.guildName = "";
        this.voiceState = "";
        this.members.clear();
        this.speakingIds.clear();
    }

    private void closeTransport() {
        if (this.transport != null) {
            this.transport.close();
            this.transport = null;
        }
    }

    private void setStatus(DiscordState.Status s, String why) {
        if (s != this.status || !why.equals(this.message)) {
            this.status = s;
            this.message = why;
            if (s != DiscordState.Status.CONNECTED) {
                this.resetVoice();
            }
            this.publish();
        }
    }

    private void publish() {
        ArrayList<DiscordState.Member> list = new ArrayList<DiscordState.Member>(this.members.size());
        for (MemberInfo m : this.members.values()) {
            list.add(new DiscordState.Member(m.id, m.name, m.avatar, m.mute, m.deaf, this.speakingIds.contains(m.id)));
        }
        boolean connected = this.status == DiscordState.Status.CONNECTED;
        this.state = new DiscordState(this.status, this.message, this.userId, connected || !this.userName.isEmpty() ? this.userName : this.secrets.userName, this.userAvatar, connected && this.mute, connected && this.deaf, connected && this.speakingIds.contains(this.userId), connected ? this.channelId : null, connected ? this.channelName : null, this.guildName, this.voiceState, list, ++this.version);
    }

    private void logOnce(String key, String text, Throwable t) {
        if (this.logged.add(key)) {
            if (t != null) {
                FuriahsVisuals.LOG.warn(text, t);
            } else {
                FuriahsVisuals.LOG.info(text);
            }
        } else {
            FuriahsVisuals.LOG.debug(text);
        }
    }

    static JsonObject parse(String json) {
        try {
            JsonElement e = new JsonParser().parse(json);
            return e.isJsonObject() ? e.getAsJsonObject() : null;
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    static JsonObject obj(JsonObject o, String key) {
        JsonElement e = o == null ? null : o.get(key);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : new JsonObject();
    }

    static String str(JsonObject o, String key) {
        JsonElement e = o == null ? null : o.get(key);
        return e == null || e.isJsonNull() || !e.isJsonPrimitive() ? "" : e.getAsString();
    }

    private static String strOrNull(JsonObject o, String key) {
        String s = DiscordClient.str(o, key);
        return s.isEmpty() ? null : s;
    }

    static boolean bool(JsonObject o, String key) {
        JsonElement e = o == null ? null : o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() && e.getAsBoolean();
    }

    private static String first(String ... options) {
        for (String s : options) {
            if (s == null || s.isEmpty()) continue;
            return s;
        }
        return "";
    }

    private static final class Offline
    extends IOException {
        Offline(IOException cause) {
            super("discord.com unreachable", cause);
        }
    }

    private static final class NotRunning
    extends Exception {
        private NotRunning() {
        }
    }

    static final class Failure
    extends Exception {
        final boolean clearTokens;

        Failure(String message, boolean clearTokens) {
            super(message);
            this.clearTokens = clearTokens;
        }
    }

    static final class Aborted
    extends Exception {
        Aborted() {
        }
    }

    static final class Closed
    extends IOException {
        final int code;

        Closed(int code, String message) {
            super(message);
            this.code = code;
        }
    }

    static final class RpcError
    extends Exception {
        final int code;

        RpcError(int code, String message) {
            super(message);
            this.code = code;
        }
    }

    private static interface Step {
        public void run() throws IOException, RpcError, Aborted;
    }

    private static final class Command {
        final String cmd;
        final JsonObject args;
        final Step before;

        Command(String cmd, JsonObject args, Step before) {
            this.cmd = cmd;
            this.args = args;
            this.before = before;
        }
    }

    private static final class MemberInfo {
        final String id;
        String name;
        String avatar;
        boolean mute;
        boolean deaf;

        MemberInfo(String id) {
            this.id = id;
        }
    }
}


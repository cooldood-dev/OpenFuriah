/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.util.Session
 */
package com.furiah.visuals.license;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.BuildInfo;
import com.furiah.visuals.asset.Pack;
import com.furiah.visuals.asset.PackVerifier;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.license.Jws;
import com.furiah.visuals.license.ModApi;
import com.furiah.visuals.license.PackStore;
import com.furiah.visuals.license.SessionJoin;
import com.furiah.visuals.license.Token;
import com.furiah.visuals.module.Module;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Session;

public final class License {
    static final long HOUR = 3600000L;
    static final long[] RETRY_MINUTES = new long[]{1L, 5L, 15L, 30L};
    static final long RECHECK_AFTER = 86400000L;
    private static final String SHA256 = "[0-9a-fA-F]{64}";
    private static final BuildInfo BUILD = BuildInfo.get();
    private static ExecutorService worker;
    private static final AtomicInteger queued;
    private static ModApi api;
    private static File licenseDir;
    private static PackStore store;
    static volatile SessionJoin joiner;
    private static volatile long clockAhead;
    private static Flow flow;
    private static boolean allowedNow;
    private static long allowedUntil;
    private static String lockReason;
    private static boolean lockSettled;
    private static boolean chatSaid;
    private static int ticks;
    private static volatile Listener listener;
    private static int progressNotices;
    private static int readyNotices;
    private static volatile Kind kind;
    private static volatile String reason;
    private static volatile String message;
    private static volatile String plan;
    private static volatile String licenseExpires;
    private static volatile String packError;
    private static volatile String linkResult;
    private static volatile long lastCheck;
    private static volatile long worksUntil;
    private static volatile int downloadPercent;
    private static volatile boolean canCheck;
    private static volatile long checkDueAt;
    private static volatile long packDueAt;

    private License() {
    }

    public static boolean allowed() {
        return License.BUILD.build == BuildInfo.Build.FULL || allowedNow;
    }

    public static String lockReason() {
        return License.allowed() ? null : lockReason;
    }

    public static Kind kind() {
        return kind;
    }

    public static void setListener(Listener l) {
        listener = l;
    }

    public static void start(File dataDir) {
        if (License.BUILD.build != BuildInfo.Build.THIN || worker != null) {
            return;
        }
        File config = dataDir;
        licenseDir = new File(config, "license");
        store = new PackStore(new File(config, "packs"));
        api = new ModApi(License.BUILD.apiBase);
        worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "Furiah's Visuals license");
                t.setDaemon(true);
                t.setPriority(1);
                return t;
            }
        });
        License.restart();
    }

    public static void tick() {
        Flow f;
        String name;
        if (worker == null) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        Session s = mc.func_110432_I();
        String uuid = License.uuidOf(s);
        String string = name = s == null ? null : s.func_111285_a();
        if (flow == null || !License.same(uuid, License.flow.uuid) || !License.same(name, License.flow.username)) {
            License.restart();
        }
        long now = License.now();
        if (allowedNow && now >= allowedUntil) {
            License.lock("offline for more than 72 hours", true);
            f = flow;
            License.submit(new Runnable(){

                @Override
                public void run() {
                    f.expired();
                }
            });
        }
        if (++ticks % 20 == 0 && queued.get() == 0) {
            if (now >= checkDueAt) {
                checkDueAt = Long.MAX_VALUE;
                f = flow;
                License.submit(new Runnable(){

                    @Override
                    public void run() {
                        f.check();
                    }
                });
            } else if (now >= packDueAt) {
                packDueAt = Long.MAX_VALUE;
                f = flow;
                License.submit(new Runnable(){

                    @Override
                    public void run() {
                        f.ensurePack();
                    }
                });
            }
        }
        if (!allowedNow && lockSettled && !chatSaid && mc.field_71439_g != null && mc.field_71456_v != null) {
            chatSaid = true;
            mc.field_71439_g.func_145747_a((IChatComponent)new ChatComponentText("Furiah's Visuals: visuals locked (" + lockReason + "). Open the menu for details."));
        }
    }

    public static void checkAgain() {
        if (worker == null || flow == null) {
            return;
        }
        final Flow f = flow;
        checkDueAt = Long.MAX_VALUE;
        License.submit(new Runnable(){

            @Override
            public void run() {
                f.retries = 0;
                f.downloadRetried = false;
                f.tokenRetried = false;
                f.check();
            }
        });
    }

    public static boolean link(final String code) {
        if (worker == null || flow == null || code == null || !code.trim().matches("[A-Za-z0-9]{8}")) {
            return false;
        }
        final Flow f = flow;
        linkResult = "Linking\u2026";
        License.submit(new Runnable(){

            @Override
            public void run() {
                f.link(code.trim());
            }
        });
        return true;
    }

    public static String website() {
        String base = License.BUILD.apiBase;
        int slash = base.indexOf(47, base.indexOf("://") + 3);
        return base.startsWith("https://") ? (slash < 0 ? base : base.substring(0, slash)) + "/" : null;
    }

    public static String reason() {
        return reason;
    }

    public static String message() {
        return message;
    }

    public static String plan() {
        return plan;
    }

    public static String licenseExpires() {
        return licenseExpires;
    }

    public static long lastCheck() {
        return lastCheck;
    }

    public static long worksUntil() {
        return worksUntil;
    }

    public static int downloadPercent() {
        return downloadPercent;
    }

    public static String packError() {
        return packError;
    }

    public static String linkResult() {
        return linkResult;
    }

    public static boolean canCheck() {
        return canCheck;
    }

    public static boolean busy() {
        return queued.get() > 0;
    }

    public static String packVersion() {
        Pack p = AssetSource.pack();
        return p == null ? null : p.version;
    }

    static long now() {
        return System.currentTimeMillis() + clockAhead;
    }

    private static void restart() {
        if (flow != null) {
            License.flow.cancelled = true;
        }
        Session s = Minecraft.func_71410_x().func_110432_I();
        flow = new Flow(License.uuidOf(s), s == null ? null : s.func_111285_a());
        checkDueAt = Long.MAX_VALUE;
        packDueAt = Long.MAX_VALUE;
        kind = Kind.CHECKING;
        reason = null;
        message = null;
        License.lock("checking your license", false);
        final Flow f = flow;
        License.submit(new Runnable(){

            @Override
            public void run() {
                f.begin();
            }
        });
    }

    private static void submit(final Runnable r) {
        queued.incrementAndGet();
        worker.execute(new Runnable(){

            @Override
            public void run() {
                try {
                    r.run();
                }
                catch (LinkageError | RuntimeException e) {
                    FuriahsVisuals.LOG.warn("License check failed", e);
                    message = "The license check failed (" + e + ").";
                }
                finally {
                    queued.decrementAndGet();
                }
            }
        });
    }

    private static void onClient(final Flow f, final Runnable r) {
        Minecraft.func_71410_x().func_152344_a(new Runnable(){

            @Override
            public void run() {
                if (f == flow && !f.cancelled) {
                    r.run();
                }
            }
        });
    }

    private static void lock(String why, boolean settled) {
        boolean was = allowedNow;
        allowedNow = false;
        lockReason = why;
        lockSettled = settled;
        if (was) {
            License.sectionsFollow(false);
        }
        if (settled && AssetSource.pack() != null) {
            AssetSource.usePack(null);
        }
    }

    private static void allow(long until) {
        boolean was = allowedNow;
        allowedNow = true;
        allowedUntil = until;
        lockReason = null;
        lockSettled = true;
        if (!was) {
            License.sectionsFollow(true);
        }
    }

    private static void sectionsFollow(boolean allowed) {
        FuriahsVisuals mod = FuriahsVisuals.instance;
        if (mod == null) {
            return;
        }
        for (Module m : mod.getModules().getModules()) {
            m.licenseChanged(allowed);
        }
    }

    static String uuidOf(Session s) {
        String id;
        String string = id = s == null ? null : s.func_148255_b();
        if (id == null) {
            return null;
        }
        return (id = id.replace("-", "").toLowerCase(Locale.ROOT)).matches("[0-9a-f]{32}") ? id : null;
    }

    private static boolean same(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private static String time(long ms) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(new Date(ms));
    }

    private static long size(JsonObject part) {
        JsonElement e = part == null ? null : part.get("size");
        try {
            return e == null || !e.isJsonPrimitive() ? -1L : e.getAsLong();
        }
        catch (RuntimeException ex) {
            return -1L;
        }
    }

    public static void joinerForTest(SessionJoin j) {
        joiner = j == null ? SessionJoin.GAME : j;
    }

    public static void clockAheadForTest(long ms) {
        clockAhead = Math.max(0L, ms);
    }

    public static void restartForTest() {
        chatSaid = false;
        License.restart();
    }

    public static void checkNowForTest() {
        if (checkDueAt != Long.MAX_VALUE) {
            checkDueAt = License.now();
        }
    }

    public static void packNowForTest() {
        if (packDueAt != Long.MAX_VALUE) {
            packDueAt = License.now();
        }
    }

    public static long nextCheckInForTest() {
        long d = checkDueAt;
        return d == Long.MAX_VALUE ? -1L : d - License.now();
    }

    public static boolean chatSaidForTest() {
        return chatSaid;
    }

    public static int[] noticesForTest() {
        return new int[]{progressNotices, readyNotices};
    }

    public static File[] dirsForTest() {
        return new File[]{licenseDir, store == null ? null : store.dir()};
    }

    static {
        queued = new AtomicInteger();
        joiner = SessionJoin.GAME;
        lockReason = "checking your license";
        kind = License.BUILD.build == BuildInfo.Build.THIN ? Kind.CHECKING : Kind.FULL;
        downloadPercent = -1;
        canCheck = true;
        checkDueAt = Long.MAX_VALUE;
        packDueAt = Long.MAX_VALUE;
    }

    private static final class Flow {
        final String uuid;
        final String username;
        volatile boolean cancelled;
        Token token;
        int retries;
        boolean downloadRetried;
        boolean tokenRetried;
        boolean hadToken;
        long packSize = -1L;
        long overlaySize = -1L;
        int lastPercent = -1;

        Flow(String uuid, String username) {
            this.uuid = uuid;
            this.username = username;
        }

        void begin() {
            if (this.cancelled) {
                return;
            }
            if (this.uuid == null || this.username == null || this.uuid.charAt(12) != '4') {
                this.cantCheck();
                return;
            }
            Token t = Token.parse(Token.load(licenseDir, this.uuid), BUILD.publicKeys);
            if (t != null && t.validFor(this.uuid, "1.3.0", License.now() / 1000L)) {
                this.use(t, null);
                kind = Kind.ACTIVE;
            } else if (t != null && this.uuid.equals(t.sub) && "1.3.0".equals(t.modVersion)) {
                this.hadToken = true;
            }
            if (this.token != null) {
                this.ensurePack();
            }
            if (this.cancelled) {
                return;
            }
            if (this.token == null || this.due(this.token)) {
                this.check();
            } else {
                checkDueAt = this.token.issuedAt * 1000L + 86400000L;
            }
        }

        boolean due(Token t) {
            long now = License.now();
            return now - t.issuedAt * 1000L >= 86400000L || t.expiresAt * 1000L - now <= 86400000L;
        }

        void use(Token t, String licenseEnd) {
            this.token = t;
            plan = t.plan;
            lastCheck = t.issuedAt * 1000L;
            worksUntil = t.expiresAt * 1000L;
            if (licenseEnd != null) {
                licenseExpires = licenseEnd;
            }
            final long until = worksUntil;
            License.onClient(this, new Runnable(){

                @Override
                public void run() {
                    License.allow(until);
                }
            });
        }

        void lockNow(final String why, Kind k, String text) {
            kind = k;
            reason = why;
            message = text;
            License.onClient(this, new Runnable(){

                @Override
                public void run() {
                    License.lock(why, true);
                }
            });
        }

        void cantCheck() {
            canCheck = false;
            this.lockNow("sign in with a Microsoft account", Kind.LOCKED, "Sign in with a Microsoft account to check your license.");
        }

        void expired() {
            if (this.cancelled) {
                return;
            }
            this.token = null;
            this.hadToken = true;
            kind = Kind.LOCKED;
            reason = "offline for more than 72 hours";
            message = "The license couldn't be checked for three days. Connect to the internet and check again.";
            if (checkDueAt == Long.MAX_VALUE) {
                checkDueAt = License.now();
            }
        }

        void check() {
            if (this.cancelled || this.uuid == null) {
                return;
            }
            kind = Kind.CHECKING;
            try {
                ModApi.Answer c = api.post("/challenge", new JsonObject());
                if (this.cancelled) {
                    return;
                }
                if (!c.ok()) {
                    this.failed(c);
                    return;
                }
                String serverId = Jws.str(c.body, "serverId");
                if (serverId == null || !serverId.matches("[0-9a-f]{40}")) {
                    this.failed(new ModApi.Answer(502, null, -1L));
                    return;
                }
                SessionJoin.Result joined = joiner.join(serverId);
                if (joined == SessionJoin.Result.CANT) {
                    if (this.token != null) {
                        this.offline("Restart the game from your launcher to check your license.", -1L);
                    } else {
                        this.cantCheck();
                    }
                    return;
                }
                if (joined == SessionJoin.Result.UNAVAILABLE) {
                    this.offline("Mojang's session server didn't answer.", -1L);
                    return;
                }
                JsonObject req = new JsonObject();
                req.addProperty("username", this.username);
                req.addProperty("serverId", serverId);
                req.addProperty("modVersion", "1.3.0");
                ModApi.Answer v = api.post("/verify", req);
                if (this.cancelled) {
                    return;
                }
                if (!v.ok()) {
                    this.failed(v);
                    return;
                }
                this.verified(v.body);
            }
            catch (IOException e) {
                this.offline("The website can't be reached (" + e.getMessage() + ").", -1L);
            }
        }

        void verified(JsonObject body) {
            JsonElement p;
            Token t = Token.parse(Jws.str(body, "token"), BUILD.publicKeys);
            if (t == null || !this.uuid.equals(Jws.str(body, "uuid")) || !t.validFor(this.uuid, "1.3.0", License.now() / 1000L)) {
                this.offline("The website's answer didn't check out.", -1L);
                return;
            }
            try {
                Token.save(licenseDir, this.uuid, t.raw);
            }
            catch (IOException e) {
                FuriahsVisuals.LOG.warn("Could not save the license token: {}", new Object[]{e.toString()});
            }
            String end = "lifetime";
            JsonElement lic = body.get("license");
            if (lic != null && lic.isJsonObject()) {
                String e = Jws.str(lic.getAsJsonObject(), "expiresAt");
                end = e == null ? "lifetime" : e;
            }
            JsonObject pack = (p = body.get("pack")) != null && p.isJsonObject() ? p.getAsJsonObject() : null;
            JsonElement o = pack == null ? null : pack.get("overlay");
            this.packSize = License.size(pack);
            this.overlaySize = License.size(o != null && o.isJsonObject() ? o.getAsJsonObject() : null);
            this.retries = 0;
            this.downloadRetried = false;
            this.use(t, end);
            kind = Kind.ACTIVE;
            reason = null;
            message = null;
            canCheck = true;
            checkDueAt = t.issuedAt * 1000L + 86400000L;
            this.ensurePack();
        }

        void failed(ModApi.Answer a) {
            String text;
            String code = a.error == null ? "" : a.error;
            String string = text = a.message != null ? a.message : "The website answered " + a.status + ".";
            if (code.equals("NOT_LICENSED") || code.equals("UUID_BLOCKED")) {
                this.token = null;
                Token.delete(licenseDir, this.uuid);
                this.lockNow(code.equals("NOT_LICENSED") ? "no license for this account" : "this account is blocked", code.equals("NOT_LICENSED") ? Kind.NOT_LICENSED : Kind.LOCKED, text);
                return;
            }
            if (code.equals("RATE_LIMITED") || code.equals("MOJANG_UNAVAILABLE") || code.equals("CHALLENGE_EXPIRED") || code.equals("NOT_PROVEN") || code.equals("TOKEN_INVALID") || a.status >= 500 || a.status == 408) {
                this.offline(text, a.retryAfter);
                return;
            }
            message = text;
            if (this.token != null) {
                kind = Kind.OFFLINE;
                checkDueAt = this.token.issuedAt * 1000L + 86400000L;
            } else {
                this.lockNow(code.equals("MOD_VERSION_UNKNOWN") ? "this version isn't on the website" : "the license check failed", Kind.LOCKED, text);
            }
        }

        void offline(String text, long retryAfterSeconds) {
            message = text;
            long wait = retryAfterSeconds > 0L ? Math.min(retryAfterSeconds * 1000L, 86400000L) : RETRY_MINUTES[Math.min(this.retries, RETRY_MINUTES.length - 1)] * 60000L;
            ++this.retries;
            checkDueAt = License.now() + wait;
            if (this.token != null && this.token.expiresAt * 1000L > License.now()) {
                kind = Kind.OFFLINE;
                reason = null;
            } else {
                boolean ranOut = this.token != null || this.hadToken;
                this.token = null;
                this.lockNow(ranOut ? "offline for more than 72 hours" : "the license server can't be reached", Kind.LOCKED, text);
            }
        }

        void ensurePack() {
            if (this.cancelled || this.token == null) {
                return;
            }
            String pv = this.token.packVersion;
            String ps = this.token.packSha256;
            String os = this.token.overlaySha256;
            if (pv == null || ps == null || !PackStore.safeVersion(pv) || !ps.matches(License.SHA256)) {
                packError = "The website doesn't deliver this version's visuals yet.";
                return;
            }
            if (this.token.packFormat != BUILD.packFormat || os == null || !os.matches(License.SHA256) || this.token.packKey == null || this.token.overlayKey == null) {
                packError = "The website delivers this version's visuals in a form this mod can't read (pack format " + this.token.packFormat + ", this mod reads " + BUILD.packFormat + ").";
                return;
            }
            Pack inUse = AssetSource.pack();
            if (inUse != null && inUse.is(ps, os)) {
                packError = null;
                return;
            }
            File shared = PackStore.ifThere(store.packFile(pv, ps));
            File overlay = PackStore.ifThere(store.overlayFile(pv, os));
            if (shared != null && overlay != null) {
                PackVerifier.Result r = PackVerifier.verify(this.parts(shared, overlay), "1.3.0");
                if (r.ok()) {
                    store.touch(shared);
                    store.touch(overlay);
                    this.put(r.pack, false);
                    return;
                }
                FuriahsVisuals.LOG.warn("The saved visuals pack {} failed its check ({}); downloading it again", new Object[]{shared.getName(), r.error});
                if (r.sharedBad) {
                    shared.delete();
                }
                if (r.overlayBad) {
                    overlay.delete();
                }
            }
            this.download(pv, ps, os);
        }

        PackVerifier.Parts parts(File shared, File overlay) {
            return new PackVerifier.Parts(shared, this.token.packSha256, this.token.packKey, overlay, this.token.overlaySha256, this.token.overlayKey);
        }

        void download(String pv, String ps, String os) {
            store.dir().mkdirs();
            packDueAt = Long.MAX_VALUE;
            File shared = PackStore.ifThere(store.packFile(pv, ps));
            File overlay = PackStore.ifThere(store.overlayFile(pv, os));
            long overlayNeed = overlay == null ? this.overlaySize : 0L;
            long sharedNeed = shared == null ? this.packSize : 0L;
            long whole = overlayNeed < 0L || sharedNeed < 0L ? -1L : overlayNeed + sharedNeed;
            this.lastPercent = -1;
            downloadPercent = 0;
            this.progress(0);
            File part = null;
            try {
                ModApi.Answer a;
                if (overlay == null) {
                    part = store.overlayPart(pv, os);
                    part.delete();
                    a = api.download(ModApi.overlayPath(pv), this.token.raw, part, this.overlaySize, 0x4000000L, this.percent(0L, whole));
                    if (this.cancelled || a != null) {
                        downloadPercent = -1;
                        if (a != null && !this.cancelled) {
                            this.downloadFailed(a);
                        }
                        return;
                    }
                    if (!os.equalsIgnoreCase(PackVerifier.sha256(part))) {
                        part.delete();
                        downloadPercent = -1;
                        if (!this.tokenRetried) {
                            this.tokenRetried = true;
                            FuriahsVisuals.LOG.warn("The visuals' overlay isn't the one the license token names; checking the license again");
                            this.check();
                            return;
                        }
                        this.badPack(pv, ps, os, null, "its overlay isn't the one the license names");
                        return;
                    }
                    overlay = this.place(part, store.overlayFile(pv, os), pv, ps, os);
                    if (overlay == null) {
                        return;
                    }
                }
                if (shared == null) {
                    part = store.part(pv, ps);
                    a = api.download(ModApi.packPath(pv), this.token.raw, part, this.packSize, 0x44000000L, this.percent(Math.max(0L, overlayNeed), whole));
                    if (this.cancelled || a != null) {
                        downloadPercent = -1;
                        if (a != null && !this.cancelled) {
                            this.downloadFailed(a);
                        }
                        return;
                    }
                    if (!ps.equalsIgnoreCase(PackVerifier.sha256(part))) {
                        downloadPercent = -1;
                        this.badPack(pv, ps, os, part, "it isn't the one expected (its SHA-256 differs)");
                        return;
                    }
                    shared = this.place(part, store.packFile(pv, ps), pv, ps, os);
                    if (shared == null) {
                        return;
                    }
                }
            }
            catch (ModApi.TooBig e) {
                downloadPercent = -1;
                this.badPack(pv, ps, os, part, e.getMessage());
                return;
            }
            catch (IOException e) {
                downloadPercent = -1;
                long wait = RETRY_MINUTES[Math.min(this.retries, RETRY_MINUTES.length - 1)] * 60000L;
                ++this.retries;
                packError = "The download stopped (" + e.getMessage() + "). It goes on at " + License.time(License.now() + wait) + ".";
                packDueAt = License.now() + wait;
                return;
            }
            downloadPercent = -1;
            if (this.cancelled) {
                return;
            }
            PackVerifier.Result r = PackVerifier.verify(this.parts(shared, overlay), "1.3.0");
            if (!r.ok()) {
                if (r.sharedBad) {
                    shared.delete();
                }
                if (r.overlayBad) {
                    overlay.delete();
                }
                this.badPack(pv, ps, os, null, r.error);
                return;
            }
            this.downloadRetried = false;
            this.tokenRetried = false;
            this.retries = 0;
            this.put(r.pack, true);
        }

        File place(File part, File dest, String pv, String ps, String os) {
            try {
                return store.place(part, dest);
            }
            catch (IOException e) {
                downloadPercent = -1;
                this.badPack(pv, ps, os, part, "it couldn't be moved into place (" + e.getMessage() + ")");
                return null;
            }
        }

        ModApi.Progress percent(final long before, final long whole) {
            return new ModApi.Progress(){

                @Override
                public void at(long have, long total) {
                    int pct;
                    long all = whole > 0L ? whole : before + total;
                    int n = pct = all > 0L ? (int)Math.min(99L, (before + have) * 100L / all) : 0;
                    if (pct != lastPercent) {
                        lastPercent = pct;
                        downloadPercent = pct;
                        this.progress(pct);
                    }
                }
            };
        }

        void badPack(String pv, String ps, String os, File part, String error) {
            if (part != null) {
                part.delete();
            }
            if (!this.downloadRetried) {
                this.downloadRetried = true;
                FuriahsVisuals.LOG.warn("The visuals pack failed its check ({}); downloading it once more", new Object[]{error});
                this.download(pv, ps, os);
                return;
            }
            packError = "The visuals couldn't be loaded: " + error + ".";
            FuriahsVisuals.LOG.warn("The visuals pack failed its check again ({})", new Object[]{error});
        }

        void downloadFailed(ModApi.Answer a) {
            String code;
            String string = code = a.error == null ? "" : a.error;
            if (code.equals("NOT_LICENSED") || code.equals("UUID_BLOCKED")) {
                this.failed(a);
            } else if (code.equals("TOKEN_INVALID") && !this.tokenRetried) {
                this.tokenRetried = true;
                this.check();
            } else if (code.equals("RATE_LIMITED") || a.status >= 500) {
                long wait = a.retryAfter > 0L ? a.retryAfter * 1000L : RETRY_MINUTES[Math.min(this.retries, RETRY_MINUTES.length - 1)] * 60000L;
                ++this.retries;
                packError = (a.message != null ? a.message : "The website is busy.") + " The download goes on at " + License.time(License.now() + wait) + ".";
                packDueAt = License.now() + wait;
            } else {
                packError = a.message != null ? a.message : "The download failed (the website answered " + a.status + ").";
            }
        }

        void put(final Pack pack, final boolean downloaded) {
            packError = null;
            final Flow self = this;
            Minecraft.func_71410_x().func_152344_a(new Runnable(){

                @Override
                public void run() {
                    if (self != flow || self.cancelled || !allowedNow) {
                        pack.close();
                        return;
                    }
                    AssetSource.usePack(pack);
                    Listener l = listener;
                    if (downloaded) {
                        readyNotices++;
                        if (l != null) {
                            l.packReady();
                        }
                    }
                }
            });
            store.clean(pack);
        }

        void progress(final int pct) {
            License.onClient(this, new Runnable(){

                @Override
                public void run() {
                    progressNotices++;
                    Listener l = listener;
                    if (l != null) {
                        l.packProgress(pct);
                    }
                }
            });
        }

        void link(String code) {
            if (this.cancelled) {
                return;
            }
            if (this.uuid == null || this.username == null || this.uuid.charAt(12) != '4') {
                linkResult = "Sign in with a Microsoft account to link it.";
                return;
            }
            try {
                String serverId;
                ModApi.Answer c = api.post("/challenge", new JsonObject());
                String string = serverId = c.ok() ? Jws.str(c.body, "serverId") : null;
                if (serverId == null || !serverId.matches("[0-9a-f]{40}")) {
                    linkResult = c.message != null ? c.message : "The website didn't answer as it should.";
                    return;
                }
                SessionJoin.Result joined = joiner.join(serverId);
                if (joined != SessionJoin.Result.OK) {
                    linkResult = joined == SessionJoin.Result.CANT ? "Sign in with a Microsoft account (or restart the game from your launcher) to link it." : "Mojang's session server didn't answer. Try again later.";
                    return;
                }
                JsonObject req = new JsonObject();
                req.addProperty("username", this.username);
                req.addProperty("serverId", serverId);
                req.addProperty("code", code);
                ModApi.Answer l = api.post("/link", req);
                if (!l.ok() || !this.uuid.equals(Jws.str(l.body, "uuid"))) {
                    linkResult = l.message != null ? l.message : "The link failed (the website answered " + l.status + ").";
                    return;
                }
                linkResult = "Linked: this account is now on your website account.";
            }
            catch (IOException e) {
                linkResult = "The website can't be reached (" + e.getMessage() + ").";
                return;
            }
            this.retries = 0;
            this.check();
        }
    }

    public static interface Listener {
        public void packProgress(int var1);

        public void packReady();
    }

    public static enum Kind {
        FULL,
        CHECKING,
        ACTIVE,
        OFFLINE,
        NOT_LICENSED,
        LOCKED;

    }
}


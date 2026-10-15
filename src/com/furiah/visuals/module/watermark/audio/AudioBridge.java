/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.module.watermark.audio;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.watermark.audio.MediaState;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.management.ManagementFactory;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;

public final class AudioBridge {
    public static final String HELPER = "furiah-audio.exe";
    public static final int BANDS = 16;
    private static final String OS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
    public static final boolean WINDOWS = OS.contains("win");
    public static final boolean MAC = OS.contains("mac");
    public static final boolean LINUX = OS.contains("nux") || OS.contains("nix");
    private final File dir;
    private volatile MediaState media = MediaState.NONE;
    private final float[] levels = new float[17];
    private volatile long levelsAtNanos;
    private volatile List<App> apps = Collections.emptyList();
    private volatile List<String> listening = Collections.emptyList();
    private volatile boolean listeningAll;
    private volatile boolean processLoopback = true;
    private volatile String status = "Off";
    private volatile String unavailable;
    private volatile boolean running;
    private volatile Cover pendingCover;
    private String coverKeyWanted = "";
    private Process process;
    private Thread reader;
    private Thread writer;
    private Thread errors;
    private final LinkedBlockingQueue<String> outbox = new LinkedBlockingQueue();
    private String config = "";
    private boolean configSent;
    private long nextStartMs;
    private long startedMs;
    private int failures;
    private boolean fatal;
    private boolean wanted;
    private Process playerctl;
    private static Boolean included;

    public AudioBridge(File dataDir) {
        this.dir = new File(dataDir, "native");
    }

    public MediaState media() {
        return this.media;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean levels(float[] out) {
        if (System.nanoTime() - this.levelsAtNanos > 400000000L) {
            return false;
        }
        float[] fArray = this.levels;
        synchronized (this.levels) {
            System.arraycopy(this.levels, 0, out, 0, Math.min(out.length, this.levels.length));
            // ** MonitorExit[var2_2] (shouldn't be in output)
            return true;
        }
    }

    public boolean processLoopback() {
        return this.processLoopback;
    }

    public List<App> apps() {
        return this.apps;
    }

    public List<String> listening() {
        return this.listening;
    }

    public boolean listeningAll() {
        return this.listeningAll;
    }

    public String status() {
        return this.status;
    }

    public String unavailable() {
        return this.unavailable;
    }

    public boolean isRunning() {
        return this.running;
    }

    public Cover takeCover() {
        Cover c = this.pendingCover;
        this.pendingCover = null;
        return c;
    }

    public void tick(boolean want, String configJson) {
        this.wanted = want;
        if (!want) {
            this.stop();
            return;
        }
        if (MAC) {
            this.unavailable = "Not supported on macOS (Apple restricts the system's Now Playing information)";
            this.status = "Audio unavailable: " + this.unavailable;
            return;
        }
        if (!configJson.equals(this.config)) {
            this.config = configJson;
            this.configSent = false;
        }
        if (LINUX) {
            this.tickLinux();
            return;
        }
        if (!WINDOWS) {
            this.unavailable = "Not supported on this system";
            this.status = "Audio unavailable: " + this.unavailable;
            return;
        }
        if (this.process != null && !this.process.isAlive()) {
            this.onExit();
        }
        if (this.process == null && !this.fatal && System.currentTimeMillis() >= this.nextStartMs) {
            this.start();
        }
        if (this.process != null && !this.configSent) {
            this.send(this.config);
            this.configSent = true;
        }
        if (this.process != null && this.failures > 0 && System.currentTimeMillis() - this.startedMs > 60000L) {
            this.failures = 0;
        }
    }

    public void stop() {
        this.running = false;
        if (this.process != null) {
            final Process p = this.process;
            this.process = null;
            try {
                p.getOutputStream().close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
            AudioBridge.daemon(new Runnable(){

                @Override
                public void run() {
                    try {
                        if (!p.waitFor(300L, TimeUnit.MILLISECONDS)) {
                            p.destroy();
                        }
                    }
                    catch (InterruptedException e) {
                        p.destroy();
                    }
                }
            }, "Furiah's Visuals audio stop");
        }
        if (this.playerctl != null) {
            this.playerctl.destroy();
            this.playerctl = null;
        }
        this.outbox.clear();
        this.media = MediaState.NONE;
        this.levelsAtNanos = 0L;
        this.apps = Collections.emptyList();
        this.listening = Collections.emptyList();
        this.listeningAll = false;
        if (this.unavailable == null) {
            this.status = "Off (the Audio module is not shown)";
        }
    }

    private void start() {
        try {
            Process p;
            File exe = this.extract();
            if (exe == null) {
                return;
            }
            ProcessBuilder pb = new ProcessBuilder(exe.getAbsolutePath(), "--pid", Long.toString(AudioBridge.pid()));
            pb.directory(this.dir);
            this.process = p = pb.start();
            this.startedMs = System.currentTimeMillis();
            this.configSent = false;
            this.status = "Starting\u2026";
            final InputStream stdout = p.getInputStream();
            final InputStream stderr = p.getErrorStream();
            final OutputStream stdin = p.getOutputStream();
            this.reader = AudioBridge.daemon(new Runnable(){

                @Override
                public void run() {
                    AudioBridge.this.readLoop(stdout);
                }
            }, "Furiah's Visuals audio reader");
            this.writer = AudioBridge.daemon(new Runnable(){

                @Override
                public void run() {
                    AudioBridge.this.writeLoop(stdin);
                }
            }, "Furiah's Visuals audio writer");
            this.errors = AudioBridge.daemon(new Runnable(){

                @Override
                public void run() {
                    AudioBridge.this.errorLoop(stderr);
                }
            }, "Furiah's Visuals audio log");
        }
        catch (IOException e) {
            this.process = null;
            ++this.failures;
            this.nextStartMs = System.currentTimeMillis() + this.backoff();
            this.status = "Audio unavailable: the helper could not start (blocked by an antivirus?)";
            if (this.failures >= 5) {
                this.fatal = true;
                this.unavailable = "The helper could not start (blocked by an antivirus?)";
            }
            FuriahsVisuals.LOG.warn("WaterMark: could not start the audio helper: {}", new Object[]{e.toString()});
        }
    }

    private void onExit() {
        int code;
        try {
            code = this.process.exitValue();
        }
        catch (IllegalThreadStateException e) {
            return;
        }
        this.process = null;
        this.running = false;
        this.media = MediaState.NONE;
        if (this.fatal) {
            return;
        }
        ++this.failures;
        this.nextStartMs = System.currentTimeMillis() + this.backoff();
        this.status = "The helper stopped (code " + code + "), restarting\u2026";
        FuriahsVisuals.LOG.warn("WaterMark: audio helper exited with {}, restarting in {} ms", new Object[]{code, this.backoff()});
    }

    private long backoff() {
        return Math.min(30000L, 1000L << Math.min(5, Math.max(0, this.failures - 1)));
    }

    private static long pid() {
        String name = ManagementFactory.getRuntimeMXBean().getName();
        int at = name.indexOf(64);
        try {
            return Long.parseLong(at > 0 ? name.substring(0, at) : name);
        }
        catch (NumberFormatException e) {
            return 0L;
        }
    }

    private static Thread daemon(Runnable r, String name) {
        Thread t = new Thread(r, name);
        t.setDaemon(true);
        t.start();
        return t;
    }

    private File extract() throws IOException {
        String expected = AudioBridge.expectedHash();
        byte[] embedded = AudioBridge.readResource("/assets/furiahsvisuals/native/furiah-audio.exe");
        if (expected == null || embedded == null) {
            this.fatal = true;
            this.unavailable = "This build of the mod does not include the audio helper (see the README to build it)";
            this.status = "Audio unavailable: " + this.unavailable;
            return null;
        }
        if (!expected.equalsIgnoreCase(AudioBridge.sha256(embedded))) {
            this.fatal = true;
            this.unavailable = "The audio helper inside the mod's jar is damaged";
            this.status = "Audio unavailable: " + this.unavailable;
            return null;
        }
        File exe = new File(this.dir, HELPER);
        if (!exe.isFile() || !expected.equalsIgnoreCase(AudioBridge.sha256(Files.readAllBytes(exe.toPath())))) {
            if (!this.dir.isDirectory() && !this.dir.mkdirs()) {
                throw new IOException("cannot create " + this.dir);
            }
            File tmp = new File(this.dir, "furiah-audio.exe.tmp");
            Files.write(tmp.toPath(), embedded, new OpenOption[0]);
            Files.move(tmp.toPath(), exe.toPath(), StandardCopyOption.REPLACE_EXISTING);
            if (!expected.equalsIgnoreCase(AudioBridge.sha256(Files.readAllBytes(exe.toPath())))) {
                this.fatal = true;
                this.unavailable = "The audio helper could not be written correctly";
                this.status = "Audio unavailable: " + this.unavailable;
                return null;
            }
        }
        return exe;
    }

    public static String expectedHash() {
        byte[] b = AudioBridge.readResource("/assets/furiahsvisuals/native/furiah-audio.exe.sha256");
        return b == null ? null : new String(b, StandardCharsets.US_ASCII).trim();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static byte[] readResource(String path) {
        InputStream in = AudioBridge.class.getResourceAsStream(path);
        if (in == null) {
            return null;
        }
        try {
            int n;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
        catch (IOException e) {
            byte[] byArray = null;
            return byArray;
        }
        finally {
            try {
                in.close();
            }
            catch (IOException iOException) {}
        }
    }

    static String sha256(byte[] data) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(data);
            StringBuilder sb = new StringBuilder(64);
            for (byte b : d) {
                sb.append(String.format(Locale.ROOT, "%02x", b & 0xFF));
            }
            return sb.toString();
        }
        catch (Exception e) {
            return "";
        }
    }

    public void send(String json) {
        if (LINUX) {
            this.linuxCommand(json);
            return;
        }
        if (this.process != null) {
            this.outbox.offer(json);
        }
    }

    public void command(String name) {
        this.send("{\"c\":\"" + name + "\"}");
    }

    public void seek(long ms) {
        this.send("{\"c\":\"seek\",\"ms\":" + ms + "}");
        this.media = this.media.withPosition(ms);
    }

    public void select(String sessionId) {
        JsonObject o = new JsonObject();
        o.addProperty("c", "select");
        o.addProperty("id", sessionId);
        this.send(o.toString());
    }

    public void assume(String status) {
        this.media = this.media.withStatus(status);
    }

    private void writeLoop(OutputStream stdin) {
        try {
            while (true) {
                String line = this.outbox.poll(500L, TimeUnit.MILLISECONDS);
                Process p = this.process;
                if (p == null || !p.isAlive()) {
                    return;
                }
                if (line == null) continue;
                stdin.write((line + "\n").getBytes(StandardCharsets.UTF_8));
                stdin.flush();
            }
        }
        catch (IOException | InterruptedException exception) {
            return;
        }
    }

    private void errorLoop(InputStream stderr) {
        int logged = 0;
        try {
            String line;
            BufferedReader in = new BufferedReader(new InputStreamReader(stderr, StandardCharsets.UTF_8));
            while ((line = in.readLine()) != null) {
                if (logged >= 20) continue;
                ++logged;
                FuriahsVisuals.LOG.info("[audio helper] {}", new Object[]{line});
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private void readLoop(InputStream stdout) {
        JsonParser parser = new JsonParser();
        try {
            String line;
            BufferedReader in = new BufferedReader(new InputStreamReader(stdout, StandardCharsets.UTF_8));
            while ((line = in.readLine()) != null) {
                if (line.isEmpty() || line.charAt(0) != '{') continue;
                try {
                    this.handle(parser.parse(line).getAsJsonObject());
                }
                catch (RuntimeException e) {
                    FuriahsVisuals.LOG.debug("WaterMark: bad helper line: {}", new Object[]{line});
                }
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
        this.running = false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void handle(JsonObject o) {
        String t = AudioBridge.str(o, "t");
        if ("lv".equals(t)) {
            JsonArray b = o.getAsJsonArray("b");
            float[] fArray = this.levels;
            synchronized (this.levels) {
                for (int i = 0; i < 16 && i < b.size(); ++i) {
                    this.levels[i] = b.get(i).getAsFloat();
                }
                this.levels[16] = o.has("bass") ? o.get("bass").getAsFloat() : 0.0f;
                // ** MonitorExit[var4_7] (shouldn't be in output)
                this.levelsAtNanos = System.nanoTime();
            }
        } else if ("media".equals(t)) {
            this.media = AudioBridge.parseMedia(o);
        } else if ("none".equals(t)) {
            this.media = MediaState.NONE;
        } else if ("thumb".equals(t)) {
            this.decodeCover(AudioBridge.str(o, "key"), AudioBridge.str(o, "data"));
        } else if ("apps".equals(t)) {
            ArrayList<App> list = new ArrayList<App>();
            for (JsonElement e : o.getAsJsonArray("list")) {
                JsonObject a = e.getAsJsonObject();
                list.add(new App(AudioBridge.str(a, "exe"), AudioBridge.str(a, "name")));
            }
            this.apps = Collections.unmodifiableList(list);
        } else if ("listening".equals(t)) {
            ArrayList<String> list = new ArrayList<String>();
            for (JsonElement e : o.getAsJsonArray("apps")) {
                list.add(e.getAsString());
            }
            this.listening = Collections.unmodifiableList(list);
            this.listeningAll = o.has("all") && o.get("all").getAsBoolean();
        } else if ("hello".equals(t)) {
            this.running = true;
            this.processLoopback = !o.has("loopback") || o.get("loopback").getAsBoolean();
            this.status = "Running" + (this.processLoopback ? "" : " (per-app capture needs Windows 10 2004 or newer)");
            this.unavailable = null;
        } else if ("error".equals(t)) {
            String msg = AudioBridge.str(o, "msg");
            if (o.has("fatal") && o.get("fatal").getAsBoolean()) {
                this.fatal = true;
                this.unavailable = msg;
                this.status = "Audio unavailable: " + msg;
            }
            FuriahsVisuals.LOG.warn("WaterMark: audio helper: {}", new Object[]{msg});
        }
    }

    private static MediaState parseMedia(JsonObject o) {
        ArrayList<MediaState.Session> sessions = new ArrayList<MediaState.Session>();
        if (o.has("sessions") && o.get("sessions").isJsonArray()) {
            for (JsonElement e : o.getAsJsonArray("sessions")) {
                JsonObject s = e.getAsJsonObject();
                sessions.add(new MediaState.Session(AudioBridge.str(s, "id"), AudioBridge.str(s, "app"), AudioBridge.str(s, "title"), s.has("playing") && s.get("playing").getAsBoolean()));
            }
        }
        JsonObject c = o.has("ctl") && o.get("ctl").isJsonObject() ? o.getAsJsonObject("ctl") : new JsonObject();
        return new MediaState(true, AudioBridge.str(o, "id"), AudioBridge.str(o, "app"), AudioBridge.str(o, "aumid"), AudioBridge.str(o, "title"), AudioBridge.str(o, "artist"), AudioBridge.str(o, "album"), AudioBridge.str(o, "status"), AudioBridge.bool(c, "play"), AudioBridge.bool(c, "pause"), AudioBridge.bool(c, "next"), AudioBridge.bool(c, "prev"), AudioBridge.bool(c, "seek"), AudioBridge.num(o, "pos"), AudioBridge.num(o, "dur"), AudioBridge.num(o, "at"), AudioBridge.str(o, "thumb"), sessions);
    }

    private static String str(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : "";
    }

    private static boolean bool(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && (e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : e.getAsInt() != 0);
    }

    private static long num(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() ? e.getAsLong() : 0L;
    }

    private void decodeCover(String key, String base64) {
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(base64)));
            if (img == null) {
                return;
            }
            this.pendingCover = AudioBridge.square(key, img);
        }
        catch (Exception e) {
            FuriahsVisuals.LOG.debug("WaterMark: cover could not be read: {}", new Object[]{e.toString()});
        }
    }

    static Cover square(String key, BufferedImage img) {
        int side = Math.min(img.getWidth(), img.getHeight());
        int x0 = (img.getWidth() - side) / 2;
        int y0 = (img.getHeight() - side) / 2;
        int size = 128;
        BufferedImage out = new BufferedImage(size, size, 2);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(img, 0, 0, size, size, x0, y0, x0 + side, y0 + side, null);
        g.dispose();
        return new Cover(key, out.getRGB(0, 0, size, size, null, 0, size), size);
    }

    private void tickLinux() {
        if (this.playerctl != null && !this.playerctl.isAlive()) {
            this.playerctl = null;
            this.nextStartMs = System.currentTimeMillis() + 5000L;
        }
        if (this.playerctl != null || System.currentTimeMillis() < this.nextStartMs) {
            return;
        }
        try {
            Process p;
            ProcessBuilder pb = new ProcessBuilder("playerctl", "--follow", "metadata", "--format", "{{status}}\t{{playerName}}\t{{title}}\t{{artist}}\t{{album}}\t{{mpris:length}}\t{{position}}\t{{mpris:artUrl}}");
            pb.redirectErrorStream(true);
            this.playerctl = p = pb.start();
            this.running = true;
            this.processLoopback = false;
            this.status = "Running (playerctl; the visualizer is animated)";
            AudioBridge.daemon(new Runnable(){

                @Override
                public void run() {
                    AudioBridge.this.linuxRead(p.getInputStream());
                }
            }, "Furiah's Visuals playerctl");
        }
        catch (IOException e) {
            this.unavailable = "Install playerctl to show and control music on Linux";
            this.status = "Audio unavailable: " + this.unavailable;
            this.nextStartMs = System.currentTimeMillis() + 30000L;
        }
    }

    private void linuxRead(InputStream in) {
        try {
            String line;
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            while ((line = r.readLine()) != null) {
                String[] f = line.split("\t", -1);
                if (f.length < 8) {
                    if (!line.contains("No players found")) continue;
                    this.media = MediaState.NONE;
                    continue;
                }
                String st = f[0].trim().toLowerCase(Locale.ROOT);
                long len = AudioBridge.parseLong(f[5]) / 1000L;
                long pos = AudioBridge.parseLong(f[6]) / 1000L;
                String art = f[7].trim();
                this.media = new MediaState(true, f[1], AudioBridge.prettyApp(f[1]), f[1], f[2], f[3], f[4], st, true, true, true, true, len > 0L, pos, len, System.currentTimeMillis(), art, Collections.emptyList());
                if (art.equals(this.coverKeyWanted)) continue;
                this.coverKeyWanted = art;
                if (!art.startsWith("file://")) continue;
                try {
                    BufferedImage img = ImageIO.read(new File(new URI(art)));
                    if (img == null) continue;
                    this.pendingCover = AudioBridge.square(art, img);
                }
                catch (Exception exception) {}
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private void linuxCommand(String json) {
        try {
            String[] cmd;
            JsonObject o = new JsonParser().parse(json).getAsJsonObject();
            String c = AudioBridge.str(o, "c");
            if ("toggle".equals(c) || "play".equals(c) || "pause".equals(c)) {
                cmd = new String[]{"playerctl", "toggle".equals(c) ? "play-pause" : c};
            } else if ("next".equals(c) || "previous".equals(c)) {
                cmd = new String[]{"playerctl", c};
            } else if ("seek".equals(c)) {
                cmd = new String[]{"playerctl", "position", String.format(Locale.ROOT, "%.3f", (double)AudioBridge.num(o, "ms") / 1000.0)};
            } else {
                return;
            }
            new ProcessBuilder(cmd).start();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private static long parseLong(String s) {
        try {
            return (long)Double.parseDouble(s.trim());
        }
        catch (NumberFormatException e) {
            return 0L;
        }
    }

    private static String prettyApp(String name) {
        if (name == null || name.isEmpty()) {
            return "Player";
        }
        String n = name.contains(".") ? name.substring(0, name.indexOf(46)) : name;
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    public static String configJson(String preference, List<String> only, List<String> ignored, String listen, boolean levels) {
        JsonObject o = new JsonObject();
        o.addProperty("c", "config");
        o.addProperty("pref", preference);
        JsonArray a = new JsonArray();
        for (String s : only) {
            a.add((JsonElement)new JsonPrimitive(s));
        }
        o.add("only", (JsonElement)a);
        JsonArray ig = new JsonArray();
        for (String s : ignored) {
            ig.add((JsonElement)new JsonPrimitive(s));
        }
        o.add("ignored", (JsonElement)ig);
        o.addProperty("listen", listen);
        o.addProperty("levels", Boolean.valueOf(levels));
        return o.toString();
    }

    public static boolean included() {
        if (included == null) {
            included = AudioBridge.expectedHash() != null && AudioBridge.class.getResource("/assets/furiahsvisuals/native/furiah-audio.exe") != null;
        }
        return included;
    }

    public void sendForTest(String line) {
        this.send(line);
    }

    public boolean isWanted() {
        return this.wanted;
    }

    public static final class App {
        public final String exe;
        public final String name;

        public App(String exe, String name) {
            this.exe = exe;
            this.name = name;
        }
    }

    public static final class Cover {
        public final String key;
        public final int[] argb;
        public final int size;

        Cover(String key, int[] argb, int size) {
            this.key = key;
            this.argb = argb;
            this.size = size;
        }
    }
}


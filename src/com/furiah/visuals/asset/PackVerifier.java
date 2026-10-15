/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.asset;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.BuildInfo;
import com.furiah.visuals.asset.Ctr;
import com.furiah.visuals.asset.Pack;
import com.furiah.visuals.asset.SealedZip;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class PackVerifier {
    public static final long MAX_TOTAL = 0x40000000L;
    static final int MAX_FILES = 100000;
    static final long MAX_OVERLAY = 0x4000000L;
    static final String MANIFEST = "manifest.json";
    private static final long MAX_MANIFEST = 0x1000000L;

    private PackVerifier() {
    }

    public static String sha256(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file);){
            String string = PackVerifier.hex(PackVerifier.digest(in, Long.MAX_VALUE, null));
            return string;
        }
    }

    static byte[] digest(InputStream in, long limit, long[] count) throws IOException {
        int n;
        MessageDigest md = PackVerifier.sha256();
        byte[] buf = new byte[65536];
        long total = 0L;
        while ((n = in.read(buf)) > 0) {
            if ((total += (long)n) > limit) {
                throw new IOException("longer than it should be");
            }
            md.update(buf, 0, n);
        }
        if (count != null) {
            count[0] = total;
        }
        return md.digest();
    }

    static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) {
            sb.append(Character.forDigit(x >> 4 & 0xF, 16)).append(Character.forDigit(x & 0xF, 16));
        }
        return sb.toString();
    }

    public static Result verify(Parts parts, String modVersion) {
        final BuildInfo b = BuildInfo.get();
        return PackVerifier.verify(parts, modVersion, b.packFormat, new Paths(){

            @Override
            public boolean inPack(String path) {
                return b.inPack(path);
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Result verify(Parts p, String modVersion, int packFormat, Paths paths) {
        byte[] overlayBytes;
        String sha;
        if (p.sharedKey == null || p.sharedKey.length != 24 || p.overlayKey == null || p.overlayKey.length != 24) {
            return PackVerifier.fail("the license token has no keys for it", true, true);
        }
        try {
            sha = PackVerifier.sha256(p.shared);
        }
        catch (IOException e) {
            return PackVerifier.fail("the pack can't be read (" + e.getMessage() + ")", true, false);
        }
        if (p.sharedSha256 != null && !sha.equalsIgnoreCase(p.sharedSha256)) {
            return PackVerifier.fail("the pack isn't the one expected (its SHA-256 differs)", true, false);
        }
        try {
            if (p.overlay.length() > 0x4000000L) {
                return PackVerifier.fail("the pack's overlay is too big", false, true);
            }
            overlayBytes = Files.readAllBytes(p.overlay.toPath());
        }
        catch (IOException e) {
            return PackVerifier.fail("the pack's overlay can't be read (" + e.getMessage() + ")", false, true);
        }
        String overlaySha = PackVerifier.hex(PackVerifier.sha256().digest(overlayBytes));
        if (p.overlaySha256 != null && !overlaySha.equalsIgnoreCase(p.overlaySha256)) {
            return PackVerifier.fail("the pack's overlay isn't the one expected (its SHA-256 differs)", false, true);
        }
        SealedZip shared = null;
        SealedZip overlay = null;
        try {
            try {
                shared = SealedZip.open(new SealedZip.EncryptedFile(p.shared, p.sharedKey));
            }
            catch (IOException e) {
                Result result = PackVerifier.fail("the pack isn't a valid zip (" + e.getMessage() + ")", true, false);
                if (shared != null) {
                    shared.close();
                }
                if (overlay != null) {
                    overlay.close();
                }
                return result;
            }
            try {
                overlay = SealedZip.open(new SealedZip.Bytes(Ctr.crypt(p.overlayKey, overlayBytes)));
            }
            catch (IOException e) {
                Result result = PackVerifier.fail("the pack's overlay isn't a valid zip (" + e.getMessage() + ")", false, true);
                if (shared != null) {
                    shared.close();
                }
                if (overlay != null) {
                    overlay.close();
                }
                return result;
            }
            HashSet<String> taken = new HashSet<String>();
            long[] total = new long[1];
            String error = PackVerifier.check(shared, false, modVersion, packFormat, paths, taken, total);
            if (error != null) {
                Result result = PackVerifier.fail(error, true, false);
                return result;
            }
            error = PackVerifier.check(overlay, true, modVersion, packFormat, paths, taken, total);
            if (error != null) {
                Result result = PackVerifier.fail(error, false, true);
                return result;
            }
            Pack pack = new Pack(p.shared, shared, sha, p.overlay, overlay, overlaySha, modVersion);
            shared = null;
            overlay = null;
            Result result = new Result(pack, null, false, false);
            return result;
        }
        catch (IOException | RuntimeException e) {
            Result result = PackVerifier.fail("the pack can't be read (" + e + ")", true, true);
            return result;
        }
        finally {
            if (shared != null) {
                shared.close();
            }
            if (overlay != null) {
                overlay.close();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static String check(SealedZip zip, boolean isOverlay, String modVersion, int packFormat, Paths paths, Set<String> taken, long[] total) throws IOException {
        String sha;
        long size;
        String path;
        boolean saysOverlay;
        String part = isOverlay ? "the pack's overlay" : "the pack";
        HashSet<String> inZip = new HashSet<String>();
        HashSet<String> lowerCase = new HashSet<String>();
        for (SealedZip.Entry e : zip.entries()) {
            String name = e.name;
            if (e.isDirectory()) {
                if (AssetSource.safe(name.substring(0, Math.max(0, name.length() - 1)))) continue;
                return part + " has an unsafe path (" + name + ")";
            }
            if (!MANIFEST.equals(name) && !AssetSource.safe(name)) {
                return part + " has an unsafe path (" + name + ")";
            }
            if (!inZip.add(name) || !lowerCase.add(name.toLowerCase(Locale.ROOT))) {
                return part + " has a file twice (" + name + ")";
            }
            if (inZip.size() <= 100001) continue;
            return part + " has too many files";
        }
        JsonObject manifest = PackVerifier.manifest(zip);
        if (manifest == null) {
            return part + " has no readable manifest.json";
        }
        int format = PackVerifier.intOf(manifest, "packFormat");
        String version = PackVerifier.stringOf(manifest, "modVersion");
        if (format != packFormat) {
            return part + "'s format is " + format + ", this mod reads " + packFormat;
        }
        JsonElement flag = manifest.get("overlay");
        boolean bl = saysOverlay = flag != null && flag.isJsonPrimitive() && flag.getAsJsonPrimitive().isBoolean() && flag.getAsBoolean();
        if (saysOverlay != isOverlay) {
            return isOverlay ? "the pack's overlay isn't one (its manifest doesn't say so)" : "the pack is an overlay, not the shared part";
        }
        if (version == null || !version.equals(modVersion)) {
            return part + " is for version " + version + ", this is " + modVersion;
        }
        JsonElement filesElement = manifest.get("files");
        if (filesElement == null || !filesElement.isJsonArray()) {
            return part + "'s manifest lists no files";
        }
        JsonArray files = filesElement.getAsJsonArray();
        LinkedHashMap<String, Object[]> listed = new LinkedHashMap<String, Object[]>();
        HashSet<String> listedLower = new HashSet<String>();
        for (JsonElement el : files) {
            if (!el.isJsonObject()) {
                return part + "'s manifest has an entry that isn't a file";
            }
            JsonObject f = el.getAsJsonObject();
            path = PackVerifier.stringOf(f, "path");
            size = PackVerifier.longOf(f, "size");
            sha = PackVerifier.stringOf(f, "sha256");
            if (path == null || !AssetSource.safe(path) || MANIFEST.equals(path)) {
                return part + "'s manifest has an unsafe path (" + path + ")";
            }
            if (!paths.inPack(path)) {
                return part + "'s manifest lists a file that isn't the pack's (" + path + ")";
            }
            if (listed.containsKey(path) || !listedLower.add(path.toLowerCase(Locale.ROOT))) {
                return part + "'s manifest lists a file twice (" + path + ")";
            }
            if (!taken.add(path.toLowerCase(Locale.ROOT))) {
                return "the pack has a file twice, in its shared part and its overlay (" + path + ")";
            }
            if (size < 0L) {
                return part + "'s manifest has no size for " + path;
            }
            if (sha == null || !sha.matches("[0-9a-fA-F]{64}")) {
                return part + "'s manifest has no SHA-256 for " + path;
            }
            total[0] = total[0] + size;
            if (total[0] > 0x40000000L) {
                return "the pack's files add up to more than 1 GB";
            }
            listed.put(path, new Object[]{size, sha});
        }
        for (String name : inZip) {
            if (MANIFEST.equals(name) || listed.containsKey(name)) continue;
            return part + " holds a file its manifest doesn't list (" + name + ")";
        }
        long[] count = new long[1];
        for (Map.Entry e : listed.entrySet()) {
            byte[] got;
            path = (String)e.getKey();
            size = (Long)((Object[])e.getValue())[0];
            sha = (String)((Object[])e.getValue())[1];
            SealedZip.Entry z = zip.entry(path);
            if (z == null || z.isDirectory() || !inZip.contains(path)) {
                return part + " misses " + path;
            }
            if (z.size != size) {
                return "the size of " + path + " isn't the one listed";
            }
            try (InputStream in = zip.open(z);){
                got = PackVerifier.digest(in, size, count);
            }
            if (count[0] != size) {
                return "the size of " + path + " isn't the one listed";
            }
            if (PackVerifier.hex(got).equalsIgnoreCase(sha)) continue;
            return path + " isn't the file the manifest lists (its SHA-256 differs)";
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static JsonObject manifest(SealedZip zip) throws IOException {
        SealedZip.Entry m = zip.entry(MANIFEST);
        if (m == null || m.isDirectory() || m.size > 0x1000000L) {
            return null;
        }
        try (InputStream in = zip.open(m);){
            JsonElement e = new JsonParser().parse((Reader)new InputStreamReader((InputStream)new Limited(in, 0x1000000L), StandardCharsets.UTF_8));
            JsonObject jsonObject = e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
            return jsonObject;
        }
    }

    private static String stringOf(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isString() ? null : e.getAsString();
    }

    private static long longOf(JsonObject o, String key) {
        JsonElement e = o.get(key);
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
            return -1L;
        }
        try {
            double d = e.getAsDouble();
            long l = e.getAsLong();
            return d == (double)l ? l : -1L;
        }
        catch (RuntimeException ex) {
            return -1L;
        }
    }

    private static int intOf(JsonObject o, String key) {
        long l = PackVerifier.longOf(o, key);
        return l < 0L || l > Integer.MAX_VALUE ? -1 : (int)l;
    }

    private static Result fail(String why, boolean sharedBad, boolean overlayBad) {
        return new Result(null, why, sharedBad, overlayBad);
    }

    private static final class Limited
    extends FilterInputStream {
        private long left;

        Limited(InputStream in, long max) {
            super(in);
            this.left = max;
        }

        @Override
        public int read() throws IOException {
            int b = super.read();
            if (b >= 0 && --this.left < 0L) {
                throw new IOException("too long");
            }
            return b;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int n = super.read(b, off, len);
            if (n > 0) {
                this.left -= (long)n;
                if (this.left < 0L) {
                    throw new IOException("too long");
                }
            }
            return n;
        }
    }

    public static final class Parts {
        public final File shared;
        public final File overlay;
        public final String sharedSha256;
        public final String overlaySha256;
        final byte[] sharedKey;
        final byte[] overlayKey;

        public Parts(File shared, String sharedSha256, byte[] sharedKey, File overlay, String overlaySha256, byte[] overlayKey) {
            this.shared = shared;
            this.sharedSha256 = sharedSha256;
            this.sharedKey = sharedKey == null ? null : (byte[])sharedKey.clone();
            this.overlay = overlay;
            this.overlaySha256 = overlaySha256;
            this.overlayKey = overlayKey == null ? null : (byte[])overlayKey.clone();
        }
    }

    public static interface Paths {
        public boolean inPack(String var1);
    }

    public static final class Result {
        public final Pack pack;
        public final String error;
        public final boolean sharedBad;
        public final boolean overlayBad;

        Result(Pack pack, String error, boolean sharedBad, boolean overlayBad) {
            this.pack = pack;
            this.error = error;
            this.sharedBad = sharedBad;
            this.overlayBad = overlayBad;
        }

        public boolean ok() {
            return this.pack != null;
        }
    }
}


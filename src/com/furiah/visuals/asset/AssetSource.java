/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.asset;

import com.furiah.visuals.asset.BuildInfo;
import com.furiah.visuals.asset.Pack;
import com.furiah.visuals.core.FuriahsVisuals;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class AssetSource {
    private static final String JAR_ROOT = "/assets/furiahsvisuals/";
    private static volatile Pack pack;
    private static Pack previous;
    private static volatile int generation;
    private static final List<Runnable> LISTENERS;

    private AssetSource() {
    }

    public static InputStream open(String path) {
        if (!AssetSource.safe(path)) {
            FuriahsVisuals.LOG.warn("Refused to open asset path {}", new Object[]{path});
            return null;
        }
        BuildInfo b = BuildInfo.get();
        if (b.build == BuildInfo.Build.THIN && b.inPack(path)) {
            Pack p = pack;
            return p == null ? null : p.open(path);
        }
        return AssetSource.class.getResourceAsStream(JAR_ROOT + path);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static byte[] bytes(String path) {
        InputStream in = AssetSource.open(path);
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
            FuriahsVisuals.LOG.warn("Could not read asset {}: {}", new Object[]{path, e.toString()});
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

    public static String text(String path) {
        byte[] b = AssetSource.bytes(path);
        return b == null ? null : new String(b, StandardCharsets.UTF_8);
    }

    public static boolean ready() {
        return BuildInfo.get().build == BuildInfo.Build.FULL || pack != null;
    }

    public static int generation() {
        return generation;
    }

    public static Pack pack() {
        return pack;
    }

    public static void addListener(Runnable r) {
        LISTENERS.add(r);
    }

    public static void usePack(Pack p) {
        if (p == pack) {
            return;
        }
        if (previous != null && previous != p) {
            previous.close();
        }
        previous = pack;
        pack = p;
        ++generation;
        for (Runnable r : LISTENERS) {
            try {
                r.run();
            }
            catch (LinkageError | RuntimeException e) {
                FuriahsVisuals.LOG.warn("An asset listener failed", e);
            }
        }
    }

    public static boolean safe(String path) {
        if (path == null || path.isEmpty() || path.startsWith("/") || path.indexOf(92) >= 0 || path.indexOf(58) >= 0 || path.indexOf(0) >= 0) {
            return false;
        }
        for (String part : path.split("/", -1)) {
            if (!part.isEmpty() && !part.equals(".") && !part.equals("..")) continue;
            return false;
        }
        return true;
    }

    static {
        LISTENERS = new CopyOnWriteArrayList<Runnable>();
    }
}


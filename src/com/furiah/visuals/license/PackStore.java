/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.license;

import com.furiah.visuals.asset.Pack;
import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

final class PackStore {
    static final String PACK = ".fvpack";
    static final String OVERLAY = ".fvoverlay";
    static final String PART = ".part";
    private final File dir;

    PackStore(File dir) {
        this.dir = dir;
    }

    File dir() {
        return this.dir;
    }

    static boolean safeVersion(String version) {
        return version != null && version.matches("[A-Za-z0-9][A-Za-z0-9._+-]{0,63}") && !version.contains("..");
    }

    private File named(String version, String sha256, String kind) {
        return new File(this.dir, version + "-" + sha256.substring(0, 16).toLowerCase(Locale.ROOT) + kind);
    }

    File packFile(String version, String sha256) {
        return this.named(version, sha256, PACK);
    }

    File overlayFile(String version, String sha256) {
        return this.named(version, sha256, OVERLAY);
    }

    File part(String version, String sha256) {
        return this.named(version, sha256, ".fvpack.part");
    }

    File overlayPart(String version, String sha256) {
        return this.named(version, sha256, ".fvoverlay.part");
    }

    static File ifThere(File f) {
        return f.isFile() ? f : null;
    }

    File place(File part, File dest) throws IOException {
        try {
            Files.move(part.toPath(), dest.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (AtomicMoveNotSupportedException e) {
            Files.move(part.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        dest.setLastModified(System.currentTimeMillis());
        return dest;
    }

    void touch(File f) {
        f.setLastModified(System.currentTimeMillis());
    }

    void clean(Pack current) {
        File[] all = this.dir.listFiles();
        if (all == null) {
            return;
        }
        ArrayList<File> packs = new ArrayList<File>();
        ArrayList<File> overlays = new ArrayList<File>();
        for (File f : all) {
            String n = f.getName();
            if (n.endsWith(PACK)) {
                packs.add(f);
                continue;
            }
            if (n.endsWith(OVERLAY)) {
                overlays.add(f);
                continue;
            }
            if (!n.endsWith(PART)) continue;
            f.delete();
        }
        PackStore.keepNewest(packs, current == null ? null : current.file());
        PackStore.keepNewest(overlays, current == null ? null : current.overlayFile());
    }

    private static void keepNewest(List<File> files, File current) {
        Collections.sort(files, new Comparator<File>(){

            @Override
            public int compare(File a, File b) {
                return Long.compare(b.lastModified(), a.lastModified());
            }
        });
        int others = current == null ? 2 : 1;
        for (File f : files) {
            if (f.equals(current)) continue;
            if (others > 0) {
                --others;
                continue;
            }
            f.delete();
        }
    }

    public String toString() {
        Object[] names = this.dir.list();
        return this.dir + " " + (names == null ? "[]" : Arrays.toString(names));
    }
}


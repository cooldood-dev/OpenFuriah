/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.asset;

import com.furiah.visuals.asset.SealedZip;
import com.furiah.visuals.core.FuriahsVisuals;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public final class Pack {
    private final File file;
    private final File overlayFile;
    private final SealedZip shared;
    private final SealedZip overlay;
    public final String sha256;
    public final String overlaySha256;
    public final String version;

    Pack(File file, SealedZip shared, String sha256, File overlayFile, SealedZip overlay, String overlaySha256, String version) {
        this.file = file;
        this.shared = shared;
        this.sha256 = sha256;
        this.overlayFile = overlayFile;
        this.overlay = overlay;
        this.overlaySha256 = overlaySha256;
        this.version = version;
    }

    public File file() {
        return this.file;
    }

    public File overlayFile() {
        return this.overlayFile;
    }

    public boolean is(String sharedSha256, String overlaySha256) {
        return this.sha256.equalsIgnoreCase(sharedSha256) && this.overlaySha256.equalsIgnoreCase(overlaySha256);
    }

    InputStream open(String path) {
        try {
            SealedZip.Entry e = this.overlay.entry(path);
            if (e != null && !e.isDirectory()) {
                return this.overlay.open(e);
            }
            e = this.shared.entry(path);
            return e == null || e.isDirectory() ? null : this.shared.open(e);
        }
        catch (IOException | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Could not read {} from the asset pack: {}", new Object[]{path, e.toString()});
            return null;
        }
    }

    public void close() {
        this.shared.close();
        this.overlay.close();
    }
}


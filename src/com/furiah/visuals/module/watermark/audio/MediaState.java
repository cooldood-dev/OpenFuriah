/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark.audio;

import java.util.Collections;
import java.util.List;

public final class MediaState {
    public static final MediaState NONE = new MediaState(false, "", "", "", "", "", "", "none", false, false, false, false, false, 0L, 0L, 0L, "", Collections.emptyList());
    public final boolean active;
    public final String sessionId;
    public final String app;
    public final String appId;
    public final String title;
    public final String artist;
    public final String album;
    public final String status;
    public final boolean canPlay;
    public final boolean canPause;
    public final boolean canNext;
    public final boolean canPrevious;
    public final boolean canSeek;
    public final long positionMs;
    public final long durationMs;
    public final long positionAtMs;
    public final String thumbKey;
    public final List<Session> sessions;

    public MediaState(boolean active, String sessionId, String app, String appId, String title, String artist, String album, String status, boolean canPlay, boolean canPause, boolean canNext, boolean canPrevious, boolean canSeek, long positionMs, long durationMs, long positionAtMs, String thumbKey, List<Session> sessions) {
        this.active = active;
        this.sessionId = sessionId;
        this.app = app;
        this.appId = appId;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.status = status;
        this.canPlay = canPlay;
        this.canPause = canPause;
        this.canNext = canNext;
        this.canPrevious = canPrevious;
        this.canSeek = canSeek;
        this.positionMs = positionMs;
        this.durationMs = durationMs;
        this.positionAtMs = positionAtMs;
        this.thumbKey = thumbKey;
        this.sessions = Collections.unmodifiableList(sessions);
    }

    public boolean isPlaying() {
        return this.active && "playing".equals(this.status);
    }

    public long positionNow() {
        long p = this.positionMs;
        if (this.isPlaying() && this.positionAtMs > 0L) {
            p += Math.max(0L, System.currentTimeMillis() - this.positionAtMs);
        }
        return this.durationMs > 0L ? Math.min(p, this.durationMs) : Math.max(0L, p);
    }

    public MediaState withStatus(String newStatus) {
        long now = System.currentTimeMillis();
        return new MediaState(this.active, this.sessionId, this.app, this.appId, this.title, this.artist, this.album, newStatus, this.canPlay, this.canPause, this.canNext, this.canPrevious, this.canSeek, this.positionNow(), this.durationMs, now, this.thumbKey, this.sessions);
    }

    public MediaState withPosition(long ms) {
        return new MediaState(this.active, this.sessionId, this.app, this.appId, this.title, this.artist, this.album, this.status, this.canPlay, this.canPause, this.canNext, this.canPrevious, this.canSeek, ms, this.durationMs, System.currentTimeMillis(), this.thumbKey, this.sessions);
    }

    public static final class Session {
        public final String id;
        public final String app;
        public final String title;
        public final boolean playing;

        public Session(String id, String app, String title, boolean playing) {
            this.id = id;
            this.app = app;
            this.title = title;
            this.playing = playing;
        }
    }
}


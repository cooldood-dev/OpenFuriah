/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark.discord;

import java.util.Collections;
import java.util.List;

public final class DiscordState {
    public final Status status;
    public final String message;
    public final String userId;
    public final String userName;
    public final String userAvatar;
    public final boolean mute;
    public final boolean deaf;
    public final boolean speaking;
    public final String channelId;
    public final String channelName;
    public final String guildName;
    public final String voiceState;
    public final List<Member> members;
    public final int version;
    public static final DiscordState OFF = new DiscordState(Status.OFF, "", "", "", "", false, false, false, null, null, "", "", Collections.emptyList(), 0);

    public DiscordState(Status status, String message, String userId, String userName, String userAvatar, boolean mute, boolean deaf, boolean speaking, String channelId, String channelName, String guildName, String voiceState, List<Member> members, int version) {
        this.status = status;
        this.message = message == null ? "" : message;
        this.userId = userId == null ? "" : userId;
        this.userName = userName == null ? "" : userName;
        this.userAvatar = userAvatar == null ? "" : userAvatar;
        this.mute = mute;
        this.deaf = deaf;
        this.speaking = speaking;
        this.channelId = channelId;
        this.channelName = channelName;
        this.guildName = guildName == null ? "" : guildName;
        this.voiceState = voiceState == null ? "" : voiceState;
        this.members = Collections.unmodifiableList(members);
        this.version = version;
    }

    public boolean connected() {
        return this.status == Status.CONNECTED;
    }

    public boolean inVoice() {
        return this.status == Status.CONNECTED && this.channelId != null;
    }

    public boolean voiceUp() {
        return this.voiceState.isEmpty() || "VOICE_CONNECTED".equals(this.voiceState) || "CONNECTED".equals(this.voiceState);
    }

    public static final class Member {
        public final String id;
        public final String name;
        public final String avatar;
        public final boolean mute;
        public final boolean deaf;
        public final boolean speaking;

        public Member(String id, String name, String avatar, boolean mute, boolean deaf, boolean speaking) {
            this.id = id;
            this.name = name;
            this.avatar = avatar == null ? "" : avatar;
            this.mute = mute;
            this.deaf = deaf;
            this.speaking = speaking;
        }
    }

    public static enum Status {
        OFF,
        UNSUPPORTED,
        NOT_SET_UP,
        NEEDS_CONNECT,
        NOT_RUNNING,
        CONNECTING,
        WAITING_APPROVAL,
        CONNECTED,
        FAILED;

    }
}


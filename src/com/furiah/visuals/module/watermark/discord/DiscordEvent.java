/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark.discord;

public final class DiscordEvent {
    public final Kind kind;
    public final String name;
    public final String text;
    public final String channelId;
    public final String where;

    public DiscordEvent(Kind kind, String name, String text, String channelId, String where) {
        this.kind = kind;
        this.name = name == null ? "" : name;
        this.text = text == null ? "" : text;
        this.channelId = channelId;
        this.where = where == null ? "" : where;
    }

    public static enum Kind {
        DM,
        MENTION,
        JOIN,
        LEAVE,
        CONNECTED,
        FAILED;

    }
}


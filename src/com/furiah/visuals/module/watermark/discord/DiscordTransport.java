/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark.discord;

import java.io.IOException;

public interface DiscordTransport {
    public static final int OP_HANDSHAKE = 0;
    public static final int OP_FRAME = 1;
    public static final int OP_CLOSE = 2;
    public static final int OP_PING = 3;
    public static final int OP_PONG = 4;
    public static final int MAX_FRAME = 0x100000;

    public boolean open() throws IOException;

    public void write(int var1, String var2) throws IOException;

    public Frame poll() throws IOException;

    public void close();

    public static interface Factory {
        public DiscordTransport create();
    }

    public static final class Frame {
        public final int opcode;
        public final String json;

        public Frame(int opcode, String json) {
            this.opcode = opcode;
            this.json = json;
        }
    }
}


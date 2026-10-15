/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark.discord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

final class FrameCodec {
    private FrameCodec() {
    }

    static byte[] encode(int opcode, String json) {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        byte[] frame = new byte[8 + body.length];
        FrameCodec.putInt(frame, 0, opcode);
        FrameCodec.putInt(frame, 4, body.length);
        System.arraycopy(body, 0, frame, 8, body.length);
        return frame;
    }

    static void putInt(byte[] b, int at, int v) {
        b[at] = (byte)v;
        b[at + 1] = (byte)(v >> 8);
        b[at + 2] = (byte)(v >> 16);
        b[at + 3] = (byte)(v >> 24);
    }

    static int getInt(byte[] b, int at) {
        return b[at] & 0xFF | (b[at + 1] & 0xFF) << 8 | (b[at + 2] & 0xFF) << 16 | (b[at + 3] & 0xFF) << 24;
    }

    static int checkLength(int length) throws IOException {
        if (length < 0 || length > 0x100000) {
            throw new IOException("bad frame length " + length);
        }
        return length;
    }
}


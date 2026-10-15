/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark.discord;

import com.furiah.visuals.module.watermark.discord.DiscordTransport;
import com.furiah.visuals.module.watermark.discord.FrameCodec;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

final class WindowsPipeTransport
implements DiscordTransport {
    private RandomAccessFile pipe;

    WindowsPipeTransport() {
    }

    static boolean supported() {
        return System.getProperty("os.name", "").toLowerCase().startsWith("windows");
    }

    @Override
    public boolean open() throws IOException {
        for (int i = 0; i < 10; ++i) {
            try {
                this.pipe = new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + i, "rw");
                return true;
            }
            catch (FileNotFoundException fileNotFoundException) {
                continue;
            }
        }
        return false;
    }

    @Override
    public void write(int opcode, String json) throws IOException {
        if (this.pipe == null) {
            throw new IOException("closed");
        }
        this.pipe.write(FrameCodec.encode(opcode, json));
    }

    @Override
    public DiscordTransport.Frame poll() throws IOException {
        if (this.pipe == null) {
            throw new IOException("closed");
        }
        if (this.pipe.length() < 8L) {
            return null;
        }
        byte[] head = new byte[8];
        this.pipe.readFully(head);
        int opcode = FrameCodec.getInt(head, 0);
        byte[] body = new byte[FrameCodec.checkLength(FrameCodec.getInt(head, 4))];
        this.pipe.readFully(body);
        return new DiscordTransport.Frame(opcode, new String(body, StandardCharsets.UTF_8));
    }

    @Override
    public void close() {
        if (this.pipe != null) {
            try {
                this.pipe.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
            this.pipe = null;
        }
    }
}


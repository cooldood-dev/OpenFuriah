/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark.discord;

import com.furiah.visuals.module.watermark.discord.DiscordTransport;
import com.furiah.visuals.module.watermark.discord.FrameCodec;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.ProtocolFamily;
import java.net.SocketAddress;
import java.net.StandardProtocolFamily;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

final class UnixSocketTransport
implements DiscordTransport {
    private SocketChannel channel;
    private ByteBuffer buffer = ByteBuffer.allocate(16384);

    UnixSocketTransport() {
    }

    static boolean supported() {
        try {
            Class.forName("java.net.UnixDomainSocketAddress");
            return true;
        }
        catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static List<File> candidates() {
        ArrayList<String> roots = new ArrayList<String>();
        for (String env : new String[]{"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"}) {
            String v = System.getenv(env);
            if (v == null || v.isEmpty() || roots.contains(v)) continue;
            roots.add(v);
        }
        if (!roots.contains("/tmp")) {
            roots.add("/tmp");
        }
        ArrayList<File> out = new ArrayList<File>();
        for (int i = 0; i < 10; ++i) {
            for (String root : roots) {
                for (String sub : new String[]{"", "app/com.discordapp.Discord/", "snap.discord/", ".flatpak/com.discordapp.Discord/xdg-run/"}) {
                    out.add(new File(root, sub + "discord-ipc-" + i));
                }
            }
        }
        return out;
    }

    @Override
    public boolean open() throws IOException {
        for (File f : UnixSocketTransport.candidates()) {
            if (!f.exists()) continue;
            try {
                this.channel = UnixSocketTransport.connect(f.getAbsolutePath());
                this.channel.configureBlocking(false);
                return true;
            }
            catch (IOException iOException) {
            }
        }
        return false;
    }

    private static SocketChannel connect(String path) throws IOException {
        try {
            ProtocolFamily unix = Enum.valueOf(StandardProtocolFamily.class, "UNIX");
            Method open = SocketChannel.class.getMethod("open", ProtocolFamily.class);
            SocketChannel ch = (SocketChannel)open.invoke(null, unix);
            Class<?> address = Class.forName("java.net.UnixDomainSocketAddress");
            SocketAddress to = (SocketAddress)address.getMethod("of", String.class).invoke(null, path);
            try {
                ch.connect(to);
            }
            catch (IOException e) {
                ch.close();
                throw e;
            }
            return ch;
        }
        catch (IOException e) {
            throw e;
        }
        catch (Exception e) {
            throw new IOException("Unix sockets need Java 16 or newer", e);
        }
    }

    @Override
    public void write(int opcode, String json) throws IOException {
        if (this.channel == null) {
            throw new IOException("closed");
        }
        ByteBuffer out = ByteBuffer.wrap(FrameCodec.encode(opcode, json));
        long until = System.currentTimeMillis() + 2000L;
        while (out.hasRemaining()) {
            if (this.channel.write(out) != 0) continue;
            if (System.currentTimeMillis() > until) {
                throw new IOException("write timed out");
            }
            try {
                Thread.sleep(2L);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("interrupted");
            }
        }
    }

    @Override
    public DiscordTransport.Frame poll() throws IOException {
        if (this.channel == null) {
            throw new IOException("closed");
        }
        if (this.channel.read(this.buffer) < 0) {
            throw new IOException("Discord closed the connection");
        }
        if (this.buffer.position() < 8) {
            return null;
        }
        byte[] head = new byte[8];
        this.buffer.flip();
        this.buffer.get(head);
        int length = FrameCodec.checkLength(FrameCodec.getInt(head, 4));
        if (this.buffer.remaining() < length) {
            this.buffer.position(0);
            this.buffer.compact();
            if (this.buffer.capacity() < 8 + length) {
                ByteBuffer bigger = ByteBuffer.allocate(8 + length);
                this.buffer.flip();
                bigger.put(this.buffer);
                this.buffer = bigger;
            }
            return null;
        }
        byte[] body = new byte[length];
        this.buffer.get(body);
        this.buffer.compact();
        return new DiscordTransport.Frame(FrameCodec.getInt(head, 0), new String(body, StandardCharsets.UTF_8));
    }

    @Override
    public void close() {
        if (this.channel != null) {
            try {
                this.channel.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
            this.channel = null;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.shader.Framebuffer
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL15
 */
package com.furiah.visuals.web;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

public final class ClipCapture {
    public static final int FPS = 30;
    private static final long SLOT_NANOS = 33333333L;
    private static final int BUFFERS = 6;
    private static final Object END = new Object();
    private final File raw;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final int size;
    private final int frames;
    private final Process ffmpeg;
    private final Thread writer;
    private final BlockingQueue<byte[]> free = new ArrayBlockingQueue<byte[]>(6);
    private int allocated;
    private final BlockingQueue<Object> queue = new LinkedBlockingQueue<Object>();
    private final int[] pbo = new int[2];
    private final int[] pending = new int[2];
    private int cur;
    private long startNanos = -1L;
    private long frameNanos;
    private int slot;
    private int repeated;
    private boolean closed;
    private volatile IOException failed;

    public ClipCapture(String ffmpegExe, File raw, File log, int fbWidth, int fbHeight, int outWidth, int outHeight, double seconds) throws IOException {
        this.raw = raw;
        double aspect = (double)outWidth / (double)outHeight;
        int w = fbWidth;
        int h = fbHeight;
        if ((double)w / (double)h > aspect) {
            w = (int)Math.round((double)h * aspect);
        } else {
            h = (int)Math.round((double)w / aspect);
        }
        this.width = w & 0xFFFFFFFE;
        this.height = h & 0xFFFFFFFE;
        this.x = (fbWidth - this.width) / 2;
        this.y = (fbHeight - this.height) / 2;
        this.size = this.width * this.height * 4;
        this.frames = (int)Math.round(seconds * 30.0);
        raw.getParentFile().mkdirs();
        log.getParentFile().mkdirs();
        ArrayList<String> cmd = new ArrayList<String>();
        ClipCapture.add(cmd, ffmpegExe, "-hide_banner", "-loglevel", "error", "-y", "-f", "rawvideo", "-pix_fmt", "bgra", "-s", this.width + "x" + this.height, "-framerate", String.valueOf(30), "-i", "pipe:0", "-vf", "vflip,scale=" + outWidth + ":" + outHeight + ":flags=lanczos", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "6", "-pix_fmt", "yuv444p", raw.getAbsolutePath());
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        pb.redirectOutput(ProcessBuilder.Redirect.to(log));
        this.ffmpeg = pb.start();
        final BufferedOutputStream pipe = new BufferedOutputStream(this.ffmpeg.getOutputStream(), 0x100000);
        for (int i = 0; i < 2; ++i) {
            this.pbo[i] = GL15.glGenBuffers();
            GL15.glBindBuffer((int)35051, (int)this.pbo[i]);
            GL15.glBufferData((int)35051, (long)this.size, (int)35041);
        }
        GL15.glBindBuffer((int)35051, (int)0);
        this.writer = new Thread(new Runnable(){

            @Override
            public void run() {
                ClipCapture.this.write(pipe);
            }
        }, "Furiah clip writer");
        this.writer.setDaemon(true);
        this.writer.start();
    }

    private static void add(List<String> cmd, String ... args) {
        for (String a : args) {
            cmd.add(a);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
    private void write(OutputStream pipe) {
        block19: {
            try {
                while (true) lbl-1000:
                // 5 sources

                {
                    if ((item = this.queue.take()) == ClipCapture.END) {
                        break block19;
                    }
                    frame = (Object[])item;
                    pixels = (byte[])frame[0];
                    times = (Integer)frame[1];
                    try {
                        if (this.failed != null) ** GOTO lbl-1000
                        i = 0;
                        while (true) {
                            if (i >= times) ** GOTO lbl-1000
                            pipe.write(pixels, 0, this.size);
                            ++i;
                        }
                    }
                    catch (IOException e) {
                        this.failed = e;
                    }
                    finally {
                        this.free.offer(pixels);
                        continue;
                    }
                    break;
                }
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break block19;
            }
            finally {
                block20: {
                    try {
                        pipe.close();
                    }
                    catch (IOException e) {
                        if (this.failed != null) break block20;
                        this.failed = e;
                    }
                }
            }
            ** GOTO lbl-1000
        }
    }

    public void frameStart(long nanos) {
        this.frameNanos = nanos;
        if (this.startNanos < 0L) {
            this.startNanos = nanos;
        }
    }

    public boolean frameEnd() {
        if (this.closed || this.startNanos < 0L || this.slot >= this.frames) {
            return this.failed == null;
        }
        long due = this.startNanos + (long)this.slot * 33333333L;
        if (this.frameNanos < due) {
            return true;
        }
        int count = (int)Math.min((long)(this.frames - this.slot), 1L + (this.frameNanos - due) / 33333333L);
        this.repeated += count - 1;
        this.slot += count;
        if (this.pending[this.cur] > 0 && !this.send(this.cur)) {
            return false;
        }
        Framebuffer fb = Minecraft.func_71410_x().func_147110_a();
        if (fb != null) {
            fb.func_147610_a(false);
        }
        GL15.glBindBuffer((int)35051, (int)this.pbo[this.cur]);
        GL11.glReadPixels((int)this.x, (int)this.y, (int)this.width, (int)this.height, (int)32993, (int)5121, (long)0L);
        GL15.glBindBuffer((int)35051, (int)0);
        this.pending[this.cur] = count;
        this.cur ^= 1;
        return this.failed == null;
    }

    private boolean send(int which) {
        byte[] pixels = (byte[])this.free.poll();
        if (pixels == null && this.allocated < 6) {
            pixels = new byte[this.size];
            ++this.allocated;
        }
        try {
            if (pixels == null) {
                pixels = this.free.poll(5L, TimeUnit.SECONDS);
            }
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (pixels == null) {
            this.failed = new IOException("ffmpeg stopped taking frames");
            return false;
        }
        GL15.glBindBuffer((int)35051, (int)this.pbo[which]);
        ByteBuffer mapped = GL15.glMapBuffer((int)35051, (int)35000, (long)this.size, null);
        if (mapped == null) {
            GL15.glBindBuffer((int)35051, (int)0);
            this.free.offer(pixels);
            this.failed = new IOException("could not map a pixel buffer (OpenGL error " + GL11.glGetError() + ")");
            return false;
        }
        mapped.get(pixels, 0, this.size);
        GL15.glUnmapBuffer((int)35051);
        GL15.glBindBuffer((int)35051, (int)0);
        this.queue.add(new Object[]{pixels, this.pending[which]});
        this.pending[which] = 0;
        return true;
    }

    public boolean done() {
        return this.slot >= this.frames;
    }

    public boolean started() {
        return this.startNanos >= 0L;
    }

    public int repeated() {
        return this.repeated;
    }

    public int frames() {
        return this.frames;
    }

    public String readSize() {
        return String.format(Locale.ROOT, "%dx%d", this.width, this.height);
    }

    public String problem() {
        return this.failed == null ? null : this.failed.getMessage();
    }

    public void close() {
        int i;
        if (this.closed) {
            return;
        }
        this.closed = true;
        for (i = 0; i < 2; ++i) {
            int which = this.cur + i & 1;
            if (this.pending[which] > 0 && this.failed == null) {
                this.send(which);
            }
            this.pending[which] = 0;
        }
        for (i = 0; i < 2; ++i) {
            GL15.glDeleteBuffers((int)this.pbo[i]);
            this.pbo[i] = 0;
        }
        this.queue.add(END);
    }

    public void abort() {
        if (!this.closed) {
            this.closed = true;
            for (int i = 0; i < 2; ++i) {
                GL15.glDeleteBuffers((int)this.pbo[i]);
                this.pbo[i] = 0;
            }
            this.queue.add(END);
        }
        this.ffmpeg.destroy();
        try {
            this.ffmpeg.waitFor(5L, TimeUnit.SECONDS);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        this.raw.delete();
    }

    public void waitDone() throws IOException {
        try {
            this.writer.join(60000L);
            if (!this.ffmpeg.waitFor(60L, TimeUnit.SECONDS)) {
                this.ffmpeg.destroy();
                throw new IOException("ffmpeg did not finish the raw clip");
            }
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted", e);
        }
        if (this.failed != null) {
            throw this.failed;
        }
        if (this.ffmpeg.exitValue() != 0) {
            throw new IOException("ffmpeg ended with " + this.ffmpeg.exitValue() + " (see its log)");
        }
        if (!this.raw.isFile() || this.raw.length() == 0L) {
            throw new IOException("no raw clip was written");
        }
    }
}


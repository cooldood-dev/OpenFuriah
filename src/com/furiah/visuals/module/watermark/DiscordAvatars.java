/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.watermark.data.TrustedHttp;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

final class DiscordAvatars {
    private static final int SIZE = 64;
    private static final int MAX_BYTES = 262144;
    private static final long KEEP_MS = 60000L;
    private final Map<String, Entry> cache = new HashMap<String, Entry>();
    private ExecutorService pool;
    private long sweptMs;
    static volatile boolean syntheticForTest;

    DiscordAvatars() {
    }

    int texture(String userId, String avatarHash) {
        if (userId == null || userId.isEmpty()) {
            return 0;
        }
        String key = userId + ":" + avatarHash;
        Entry e = this.cache.get(key);
        long now = System.currentTimeMillis();
        if (e == null) {
            e = new Entry();
            this.cache.put(key, e);
            final Entry entry = e;
            final String url = DiscordAvatars.url(userId, avatarHash);
            this.pool().execute(new Runnable(){

                @Override
                public void run() {
                    DiscordAvatars.load(entry, url);
                }
            });
        }
        e.usedMs = now;
        if (e.texture == 0 && e.argb != null) {
            e.texture = DiscordAvatars.upload(e.argb);
            e.argb = null;
        }
        if (now - this.sweptMs > 5000L) {
            this.sweptMs = now;
            this.sweep(now);
        }
        return e.texture;
    }

    static String url(String userId, String hash) {
        long index;
        if (hash != null && !hash.isEmpty()) {
            return "https://cdn.discordapp.com/avatars/" + userId + "/" + hash + ".png?size=" + 64;
        }
        try {
            index = (Long.parseLong(userId) >>> 22) % 6L;
        }
        catch (NumberFormatException e) {
            index = 0L;
        }
        return "https://cdn.discordapp.com/embed/avatars/" + index + ".png";
    }

    private synchronized ExecutorService pool() {
        if (this.pool == null) {
            this.pool = Executors.newSingleThreadExecutor(new ThreadFactory(){

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "Furiah's Visuals Discord avatars");
                    t.setDaemon(true);
                    return t;
                }
            });
        }
        return this.pool;
    }

    private static void load(Entry e, String url) {
        if (syntheticForTest) {
            e.argb = DiscordAvatars.synthetic(url.hashCode());
            return;
        }
        try {
            byte[] data = TrustedHttp.getBytes(url, "image/png,image/*", 262144);
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
            if (img == null) {
                e.failed = true;
                return;
            }
            BufferedImage out = new BufferedImage(64, 64, 2);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(img, 0, 0, 64, 64, null);
            g.dispose();
            e.argb = out.getRGB(0, 0, 64, 64, null, 0, 64);
        }
        catch (Exception ex) {
            e.failed = true;
        }
    }

    private static int[] synthetic(int seed) {
        float h1 = (float)(seed >>> 8 & 0xFF) / 255.0f;
        float h2 = (h1 + 0.18f) % 1.0f;
        int c1 = Color.HSBtoRGB(h1, 0.55f, 0.95f);
        int c2 = Color.HSBtoRGB(h2, 0.7f, 0.55f);
        int[] out = new int[4096];
        for (int y = 0; y < 64; ++y) {
            for (int x = 0; x < 64; ++x) {
                float dx = ((float)x - 22.4f) / 64.0f;
                float dy = ((float)y - 19.2f) / 64.0f;
                float t = Math.min(1.0f, (float)Math.sqrt(dx * dx + dy * dy) * 1.6f);
                int r = (int)((float)(c1 >> 16 & 0xFF) * (1.0f - t) + (float)(c2 >> 16 & 0xFF) * t);
                int g = (int)((float)(c1 >> 8 & 0xFF) * (1.0f - t) + (float)(c2 >> 8 & 0xFF) * t);
                int b = (int)((float)(c1 & 0xFF) * (1.0f - t) + (float)(c2 & 0xFF) * t);
                out[y * 64 + x] = 0xFF000000 | r << 16 | g << 8 | b;
            }
        }
        return out;
    }

    private static int upload(int[] argb) {
        int id = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)id);
        int levels = 4;
        GL11.glTexParameteri((int)3553, (int)33085, (int)(levels - 1));
        GL11.glTexParameteri((int)3553, (int)10241, (int)9987);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        int[] level = argb;
        int w = 64;
        for (int l = 0; l < levels; ++l) {
            IntBuffer buffer = BufferUtils.createIntBuffer((int)(w * w));
            buffer.put(level, 0, w * w).flip();
            GL11.glTexImage2D((int)3553, (int)l, (int)32856, (int)w, (int)w, (int)0, (int)32993, (int)33639, (IntBuffer)buffer);
            if (l + 1 >= levels) continue;
            level = DiscordAvatars.halve(level, w);
            w /= 2;
        }
        return id;
    }

    private static int[] halve(int[] src, int w) {
        int nw = w / 2;
        int[] dst = new int[nw * nw];
        for (int y = 0; y < nw; ++y) {
            for (int x = 0; x < nw; ++x) {
                int i = y * 2 * w + x * 2;
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                for (int k = 0; k < 4; ++k) {
                    int c = src[i + (k & 1) + (k >> 1) * w];
                    int ca = c >>> 24;
                    a += ca;
                    r += (c >> 16 & 0xFF) * ca;
                    g += (c >> 8 & 0xFF) * ca;
                    b += (c & 0xFF) * ca;
                }
                dst[y * nw + x] = a == 0 ? 0 : (a + 2) / 4 << 24 | r / a << 16 | g / a << 8 | b / a;
            }
        }
        return dst;
    }

    private void sweep(long now) {
        Iterator<Map.Entry<String, Entry>> it = this.cache.entrySet().iterator();
        while (it.hasNext()) {
            Entry e = it.next().getValue();
            if (now - e.usedMs <= 60000L) continue;
            if (e.texture != 0) {
                TextureUtil.func_147942_a((int)e.texture);
            }
            it.remove();
        }
    }

    void release() {
        for (Entry e : this.cache.values()) {
            if (e.texture == 0) continue;
            TextureUtil.func_147942_a((int)e.texture);
        }
        this.cache.clear();
    }

    int[] countsForTest() {
        int textures = 0;
        for (Entry e : this.cache.values()) {
            if (e.texture == 0) continue;
            ++textures;
        }
        return new int[]{this.cache.size(), textures};
    }

    private static final class Entry {
        volatile int[] argb;
        volatile boolean failed;
        int texture;
        long usedMs;

        private Entry() {
        }
    }
}


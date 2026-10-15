/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.render.material;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.MatcapPainter;
import com.furiah.visuals.render.material.Material;
import java.nio.IntBuffer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

public final class Matcaps {
    private static final int PRESETS = Material.values().length - 1;
    private static final int FINISHES = Finish.values().length;
    private static final int SLOTS = PRESETS + FINISHES * 2;
    private static final int[] TEXTURES = new int[SLOTS];
    private static final boolean[] REQUESTED = new boolean[SLOTS];
    private static final int[][] PAINTED = new int[SLOTS][];
    private static int standIn;
    private static float maxAnisotropy;
    private static final ExecutorService PAINTER;

    private Matcaps() {
    }

    public static void prefetch() {
        Matcaps.request(Matcaps.slot(Material.CUSTOM, Finish.METALLIC, true));
        Matcaps.request(Matcaps.slot(Material.CUSTOM, Finish.METALLIC, false));
    }

    private static int slot(Material m, Finish f, boolean shader) {
        if (m != Material.CUSTOM) {
            return m.ordinal();
        }
        return PRESETS + (shader ? 0 : FINISHES) + f.ordinal();
    }

    public static boolean ready(Material m, Finish f, boolean shader) {
        int s = Matcaps.slot(m, f, shader);
        Matcaps.pollUpload(s);
        return TEXTURES[s] != 0;
    }

    public static int texture(Material m, Finish f, boolean shader) {
        int s = Matcaps.slot(m, f, shader);
        Matcaps.pollUpload(s);
        if (TEXTURES[s] != 0) {
            return TEXTURES[s];
        }
        Matcaps.request(s);
        return Matcaps.standIn();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void pollUpload(int s) {
        if (TEXTURES[s] != 0) {
            return;
        }
        int[][] nArray = PAINTED;
        synchronized (PAINTED) {
            int[] px = PAINTED[s];
            Matcaps.PAINTED[s] = null;
            // ** MonitorExit[var2_1] (shouldn't be in output)
            if (px != null) {
                Matcaps.TEXTURES[s] = Matcaps.upload(px, 512);
            }
            return;
        }
    }

    private static void request(final int s) {
        if (REQUESTED[s]) {
            return;
        }
        Matcaps.REQUESTED[s] = true;
        PAINTER.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                try {
                    long start = System.nanoTime();
                    int[] px = MatcapPainter.paint(Matcaps.lookOf(s), 512, Matcaps.tintable(s));
                    int[][] nArray = PAINTED;
                    synchronized (nArray) {
                        PAINTED[s] = px;
                    }
                    FuriahsVisuals.LOG.debug("Matcap {} painted in {} ms", new Object[]{s, (System.nanoTime() - start) / 1000000L});
                }
                catch (RuntimeException e) {
                    FuriahsVisuals.LOG.warn("Painting a material failed; it keeps its stand-in", (Throwable)e);
                }
            }
        });
    }

    private static MatcapPainter.Look lookOf(int s) {
        if (s < PRESETS) {
            return MatcapPainter.look(Material.values()[s]);
        }
        return MatcapPainter.look(Finish.values()[(s - PRESETS) % FINISHES]);
    }

    private static boolean tintable(int s) {
        return s >= PRESETS && s < PRESETS + FINISHES;
    }

    private static int standIn() {
        if (standIn == 0) {
            standIn = Matcaps.upload(MatcapPainter.paint(MatcapPainter.look(Finish.SATIN), 32, false), 32);
        }
        return standIn;
    }

    public static void paintAllForTest() {
        for (int s = 0; s < SLOTS; ++s) {
            if (TEXTURES[s] != 0) continue;
            Matcaps.REQUESTED[s] = true;
            Matcaps.TEXTURES[s] = Matcaps.upload(MatcapPainter.paint(Matcaps.lookOf(s), 512, Matcaps.tintable(s)), 512);
        }
    }

    public static String stateForTest() {
        int n = 0;
        for (int t : TEXTURES) {
            if (t == 0) continue;
            ++n;
        }
        return n + " of " + SLOTS;
    }

    private static int upload(int[] argb, int size) {
        int id = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)id);
        int levels = Integer.numberOfTrailingZeros(size);
        GL11.glTexParameteri((int)3553, (int)33085, (int)levels);
        GL11.glTexParameteri((int)3553, (int)10241, (int)9987);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        if (Matcaps.anisotropy() > 1.0f) {
            GL11.glTexParameterf((int)3553, (int)34046, (float)Math.min(4.0f, Matcaps.anisotropy()));
        }
        int[] level = argb;
        int s = size;
        for (int l = 0; l <= levels; ++l) {
            IntBuffer buffer = BufferUtils.createIntBuffer((int)(s * s));
            buffer.put(level, 0, s * s);
            buffer.flip();
            GL11.glTexImage2D((int)3553, (int)l, (int)32856, (int)s, (int)s, (int)0, (int)32993, (int)33639, (IntBuffer)buffer);
            if (l >= levels) continue;
            level = Matcaps.half(level, s);
            s /= 2;
        }
        return id;
    }

    private static int[] half(int[] src, int s) {
        int h = s / 2;
        int[] dst = new int[h * h];
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < h; ++x) {
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                for (int k = 0; k < 4; ++k) {
                    int c = src[(y * 2 + (k >> 1)) * s + x * 2 + (k & 1)];
                    a += c >>> 24;
                    r += c >> 16 & 0xFF;
                    g += c >> 8 & 0xFF;
                    b += c & 0xFF;
                }
                dst[y * h + x] = (a + 2) / 4 << 24 | (r + 2) / 4 << 16 | (g + 2) / 4 << 8 | (b + 2) / 4;
            }
        }
        return dst;
    }

    private static float anisotropy() {
        if (maxAnisotropy < 0.0f) {
            try {
                maxAnisotropy = GLContext.getCapabilities().GL_EXT_texture_filter_anisotropic ? GL11.glGetFloat((int)34047) : 1.0f;
            }
            catch (LinkageError | RuntimeException e) {
                maxAnisotropy = 1.0f;
            }
        }
        return maxAnisotropy;
    }

    static {
        maxAnisotropy = -1.0f;
        PAINTER = Executors.newSingleThreadExecutor(new ThreadFactory(){

            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "Furiah's Visuals matcaps");
                t.setDaemon(true);
                t.setPriority(1);
                return t;
            }
        });
    }
}


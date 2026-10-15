/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.ui.nametag;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudGl;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

final class NameGlow {
    private static final int PX = 3;
    static final float PAD = 5.0f;
    private static final int MAX = 96;
    private final Map<String, Entry> cache = new LinkedHashMap<String, Entry>(64, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Entry> eldest) {
            if (this.size() > 96) {
                NameGlow.release(eldest.getValue());
                return true;
            }
            return false;
        }
    };
    private ExecutorService worker;

    NameGlow() {
    }

    Entry get(String plain, boolean bold) {
        if (plain.isEmpty()) {
            return null;
        }
        String key = (bold ? (char)'1' : '0') + plain;
        Entry e = this.cache.get(key);
        if (e == null) {
            final Entry made = new Entry();
            this.cache.put(key, made);
            final String text = plain;
            Ui.ensureFonts();
            final Font font = (bold ? Ui.bold : Ui.font).awt(30.0f);
            this.worker().execute(new Runnable(){

                @Override
                public void run() {
                    NameGlow.build(made, text, font);
                }
            });
            return null;
        }
        if (e.failed) {
            return null;
        }
        if (e.texture == null && e.pixels != null) {
            NameGlow.upload(e);
        }
        return e.texture != null ? e : null;
    }

    private ExecutorService worker() {
        if (this.worker == null) {
            this.worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "Furiah's Visuals name glow");
                    t.setDaemon(true);
                    t.setPriority(1);
                    return t;
                }
            });
        }
        return this.worker;
    }

    private static void build(Entry e, String text, Font face) {
        try {
            BufferedImage probe = new BufferedImage(1, 1, 2);
            Graphics2D pg = probe.createGraphics();
            Rectangle caps = face.createGlyphVector(pg.getFontRenderContext(), "H").getPixelBounds(pg.getFontRenderContext(), 0.0f, 0.0f);
            Font font = caps.height > 0 ? face.deriveFont(face.getSize2D() * 7.0f * 3.0f / (float)caps.height) : face;
            pg.setFont(font);
            FontMetrics fm = pg.getFontMetrics();
            int textPx = Math.max(1, fm.stringWidth(text));
            pg.dispose();
            int pad = Math.round(15.0f);
            int w = textPx + pad * 2;
            int h = 27 + pad * 2;
            BufferedImage img = new BufferedImage(w, h, 2);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setFont(font);
            g.setColor(Color.WHITE);
            g.drawString(text, pad, pad + 21);
            g.dispose();
            int[] argb = img.getRGB(0, 0, w, h, null, 0, w);
            float[] a = new float[w * h];
            for (int i = 0; i < a.length; ++i) {
                a[i] = (float)(argb[i] >>> 24) / 255.0f;
            }
            int r = Math.max(1, Math.round(3.6000001f));
            float[] tmp = new float[a.length];
            for (int pass = 0; pass < 3; ++pass) {
                NameGlow.boxH(a, tmp, w, h, r);
                NameGlow.boxV(tmp, a, w, h, r);
            }
            int[] out = new int[w * h];
            for (int i = 0; i < out.length; ++i) {
                int alpha = Math.min(255, Math.round(a[i] * 255.0f * 1.7f));
                out[i] = alpha << 24 | 0xFFFFFF;
            }
            e.w = w;
            e.h = h;
            e.textW = (float)textPx / 3.0f;
            e.pixels = out;
        }
        catch (Throwable t) {
            FuriahsVisuals.LOG.warn("UI: a name's glow could not be made", t);
            e.failed = true;
        }
    }

    private static void boxH(float[] src, float[] dst, int w, int h, int r) {
        float k = 1.0f / (float)(2 * r + 1);
        for (int y = 0; y < h; ++y) {
            int x;
            int row = y * w;
            float sum = 0.0f;
            for (x = -r; x <= r; ++x) {
                sum += src[row + Math.max(0, Math.min(w - 1, x))];
            }
            for (x = 0; x < w; ++x) {
                dst[row + x] = sum * k;
                sum += src[row + Math.min(w - 1, x + r + 1)] - src[row + Math.max(0, x - r)];
            }
        }
    }

    private static void boxV(float[] src, float[] dst, int w, int h, int r) {
        float k = 1.0f / (float)(2 * r + 1);
        for (int x = 0; x < w; ++x) {
            int y;
            float sum = 0.0f;
            for (y = -r; y <= r; ++y) {
                sum += src[Math.max(0, Math.min(h - 1, y)) * w + x];
            }
            for (y = 0; y < h; ++y) {
                dst[y * w + x] = sum * k;
                sum += src[Math.min(h - 1, y + r + 1) * w + x] - src[Math.max(0, y - r) * w + x];
            }
        }
    }

    private static void upload(Entry e) {
        DynamicTexture t = new DynamicTexture(e.w, e.h);
        System.arraycopy(e.pixels, 0, t.func_110565_c(), 0, e.pixels.length);
        t.func_110564_a();
        GlStateManager.func_179144_i((int)t.func_110552_b());
        GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        e.texture = t;
        e.pixels = null;
    }

    private static void release(Entry e) {
        if (e.texture != null) {
            e.texture.func_147631_c();
            e.texture = null;
        }
    }

    static void draw(Entry e, float left, float top, float width, Colors colors, float alpha) {
        float scale = e.textW > 0.0f ? width / e.textW : 1.0f;
        float x0 = left - 5.0f * scale;
        float x1 = left + width + 5.0f * scale;
        float y0 = top - 5.0f;
        float y1 = top + 9.0f + 5.0f;
        HudGl.set(3553, true);
        HudGl.bindTexture(e.texture.func_110552_b());
        HudGl.blendFunc(770, 1, 770, 1);
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        int segments = 12;
        for (int i = 0; i < segments; ++i) {
            int aa;
            float ua = (float)i / (float)segments;
            float ub = (float)(i + 1) / (float)segments;
            float xa = x0 + (x1 - x0) * ua;
            float xb = x0 + (x1 - x0) * ub;
            int ca = colors.at(Math.max(0.0f, Math.min(1.0f, (xa - left) / width)));
            int cb = colors.at(Math.max(0.0f, Math.min(1.0f, (xb - left) / width)));
            int ab = aa = Math.round(255.0f * alpha);
            wr.func_181662_b((double)xa, (double)y1, 0.0).func_181673_a((double)ua, 1.0).func_181669_b(ca >> 16 & 0xFF, ca >> 8 & 0xFF, ca & 0xFF, aa).func_181675_d();
            wr.func_181662_b((double)xb, (double)y1, 0.0).func_181673_a((double)ub, 1.0).func_181669_b(cb >> 16 & 0xFF, cb >> 8 & 0xFF, cb & 0xFF, ab).func_181675_d();
            wr.func_181662_b((double)xb, (double)y0, 0.0).func_181673_a((double)ub, 0.0).func_181669_b(cb >> 16 & 0xFF, cb >> 8 & 0xFF, cb & 0xFF, ab).func_181675_d();
            wr.func_181662_b((double)xa, (double)y0, 0.0).func_181673_a((double)ua, 0.0).func_181669_b(ca >> 16 & 0xFF, ca >> 8 & 0xFF, ca & 0xFF, aa).func_181675_d();
        }
        tess.func_78381_a();
        HudGl.blendFunc(770, 771, 1, 0);
    }

    void clear() {
        Iterator<Entry> it = this.cache.values().iterator();
        while (it.hasNext()) {
            NameGlow.release(it.next());
            it.remove();
        }
    }

    int size() {
        return this.cache.size();
    }

    static interface Colors {
        public int at(float var1);
    }

    static final class Entry {
        volatile int[] pixels;
        volatile boolean failed;
        int w;
        int h;
        float textW;
        DynamicTexture texture;

        Entry() {
        }
    }
}


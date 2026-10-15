/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.WorldVertexBufferUploader
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 */
package com.furiah.visuals.hud;

import com.furiah.visuals.gui.SmoothFont;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudGl;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.WorldVertexBufferUploader;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

public final class HudFont {
    public static final float LINE_HEIGHT = 9.0f;
    public static final float BASELINE = 7.0f;
    private static final float CAP_HEIGHT = 7.0f;
    public static final int[] COLORS = new int[]{0, 170, 43520, 43690, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
    private static final int[] COLORS_ON_LIGHT = new int[]{0, 170, 35328, 35471, 0xAA0000, 0xA000A0, 13072384, 7040629, 0x4A4A4A, 4013536, 1874460, 691866, 14235190, 0xC22FC2, 10519552, 1711397};
    private static boolean onLight;
    private static final String CODES = "0123456789abcdefklmnor";
    private static final int FLAG_ITALIC = 1;
    private static final int FLAG_UNDERLINE = 2;
    private static final int FLAG_STRIKE = 4;
    private static final int FLAG_OBFUSCATED = 8;
    private static final byte FACE_REGULAR = 0;
    private static final byte FACE_BOLD = 1;
    private static final byte FACE_MC = 2;
    private static final byte FACE_MC_BOLD = 3;
    private static final float ITALIC = 0.2f;
    private static final String OBFUSCATED_POOL = "abcdefghijkmnopqrstuvwxyzABCDEFGHJKLMNOPQRSTUVWXYZ0123456789#$%&?";
    private static final int CACHE_SIZE = 2048;
    private static final Map<Integer, Map<String, Layout>> CACHES;
    private static int[] tint;
    private static int cachePxBits;
    private static Map<String, Layout> cache;
    private static float sizedFor;
    private static int sizedPixels;
    private static boolean batching;
    private static final int BATCH_INTS = 262144;
    private static final WorldRenderer[] BATCH;
    private static final int[] BATCH_TEX;
    private static final boolean[] BATCH_OPEN;
    private static final WorldVertexBufferUploader UPLOADER;

    public static void setOnLight(boolean light) {
        onLight = light;
    }

    public static void setTint(int[] colors) {
        tint = colors;
    }

    public static String plain(Layout l) {
        return new String(l.chars, 0, l.n);
    }

    private static Map<String, Layout> newCache() {
        return new LinkedHashMap<String, Layout>(256, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Layout> eldest) {
                return this.size() > 2048;
            }
        };
    }

    private HudFont() {
    }

    public static int pixelSize(float px) {
        if (px == sizedFor) {
            return sizedPixels;
        }
        Ui.ensureFonts();
        float want = 7.0f * px;
        int best = Math.max(6, Math.round(px * 10.0f));
        float bestErr = Float.MAX_VALUE;
        for (int p = Math.max(6, best - 4); p <= best + 4; ++p) {
            float err = Math.abs((float)Ui.font.capHeightPixels(p) - want);
            if (!(err < bestErr)) continue;
            bestErr = err;
            best = p;
        }
        sizedFor = px;
        sizedPixels = best;
        return best;
    }

    public static Layout layout(String text) {
        Layout l;
        float px = Ui.px;
        int bits = Float.floatToIntBits(px);
        if (cache == null || bits != cachePxBits) {
            cache = CACHES.get(bits);
            if (cache == null) {
                cache = HudFont.newCache();
                CACHES.put(bits, cache);
            }
            cachePxBits = bits;
        }
        if ((l = cache.get(text)) == null) {
            l = HudFont.build(text, px);
            cache.put(text, l);
        }
        return l;
    }

    public static float width(String text) {
        return text == null || text.isEmpty() ? 0.0f : HudFont.layout(text).width();
    }

    public static String trimToWidth(String text, float maxWidth) {
        if (HudFont.width(text) <= maxWidth) {
            return text;
        }
        Layout l = HudFont.layout(text);
        float limitPx = maxWidth * l.px;
        int keep = 0;
        for (int i = 0; i < l.n && !(l.pen[i] + l.advance[i] > limitPx + 0.01f); ++i) {
            keep = i + 1;
        }
        int seen = 0;
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < text.length()) {
                ++i;
                continue;
            }
            if (seen == keep) {
                return text.substring(0, i);
            }
            ++seen;
        }
        return text;
    }

    private static Layout build(String text, float px) {
        Ui.ensureFonts();
        int pixelSize = HudFont.pixelSize(px);
        Layout l = new Layout(px, pixelSize);
        FontRenderer mcFont = Minecraft.func_71410_x().field_71466_p;
        int color = -1;
        boolean bold = false;
        int flags = 0;
        float pen = 0.0f;
        for (int i = 0; i < text.length(); ++i) {
            float adv;
            byte face;
            SmoothFont f;
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < text.length()) {
                int code = CODES.indexOf(Character.toLowerCase(text.charAt(i + 1)));
                ++i;
                if (code < 0) continue;
                if (code < 16) {
                    color = code;
                    bold = false;
                    flags = 0;
                    continue;
                }
                if (code == 16) {
                    flags |= 8;
                    continue;
                }
                if (code == 17) {
                    bold = true;
                    continue;
                }
                if (code == 18) {
                    flags |= 4;
                    continue;
                }
                if (code == 19) {
                    flags |= 2;
                    continue;
                }
                if (code == 20) {
                    flags |= 1;
                    continue;
                }
                color = -1;
                bold = false;
                flags = 0;
                continue;
            }
            SmoothFont smoothFont = f = bold ? Ui.bold : Ui.font;
            if (c != ' ' && !f.canDisplay(c)) {
                face = bold ? (byte)3 : 2;
                adv = (float)(mcFont.func_78263_a(c) + (bold ? 1 : 0)) * px;
                l.fallback = true;
            } else {
                SmoothFont.Glyph g = f.glyph(c, pixelSize);
                if (g == null) continue;
                face = bold ? (byte)1 : 0;
                adv = g.advance;
            }
            l.add(c, pen, adv, face, (byte)color, (byte)flags);
            if ((flags & 6) != 0) {
                l.decorated = true;
            }
            if ((flags & 8) != 0) {
                l.obfuscated = true;
            }
            if (bold) {
                l.bold = true;
            }
            pen += adv;
        }
        l.widthPx = pen;
        return l;
    }

    public static void draw(String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty() || color >>> 24 < 4) {
            return;
        }
        HudFont.draw(HudFont.layout(text), x, y, color, shadow);
    }

    public static void drawCentered(String text, float cx, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        Layout l = HudFont.layout(text);
        HudFont.draw(l, cx - l.width() / 2.0f, y, color, shadow);
    }

    static float shadowPixels(float px) {
        return Math.max(1.0f, Math.min(2.0f, (float)Math.round(px * 0.6f)));
    }

    static int shadowOf(int argb) {
        return argb & 0xFF000000 | (argb & 0xFCFCFC) >> 2;
    }

    public static void draw(Layout l, float x, float y, int color, boolean shadow) {
        if (l.n == 0 || color >>> 24 < 4) {
            return;
        }
        float px = Ui.px;
        if (px != l.px) {
            return;
        }
        if (shadow) {
            float s = HudFont.shadowPixels(px) / px;
            HudFont.pass(l, x + s, y + s, color, true);
        }
        HudFont.pass(l, x, y, color, false);
    }

    private static void pass(Layout l, float x, float y, int base, boolean shadow) {
        float px = l.px;
        int alpha = base >>> 24;
        float originPx = x * px;
        float baselinePx = Math.round((y + 7.0f) * px);
        Tessellator tess = Tessellator.func_178181_a();
        for (int pass = 0; pass < 2; ++pass) {
            WorldRenderer wr;
            int i;
            byte want;
            byte by = want = pass == 0 ? (byte)0 : 1;
            if (pass == 1 && !l.bold) break;
            SmoothFont f = pass == 0 ? Ui.font : Ui.bold;
            boolean allKnown = true;
            if (batching) {
                for (i = 0; i < l.n; ++i) {
                    if (l.face[i] != want || f.known(HudFont.glyphChar(l, i), l.pixelSize)) continue;
                    HudFont.flushBatch();
                    allKnown = false;
                    break;
                }
            }
            if (!batching || !allKnown) {
                for (i = 0; i < l.n; ++i) {
                    if (l.face[i] != want) continue;
                    f.glyph(HudFont.glyphChar(l, i), l.pixelSize);
                }
            }
            int tex = f.atlasTexture(l.pixelSize);
            float iw = 1.0f / (float)f.atlasWidth(l.pixelSize);
            float ih = 1.0f / (float)f.atlasHeight(l.pixelSize);
            if (batching) {
                if (BATCH_OPEN[pass] && BATCH_TEX[pass] != tex) {
                    HudFont.flushBatch();
                }
                if (BATCH[pass] == null) {
                    HudFont.BATCH[pass] = new WorldRenderer(262144);
                }
                wr = BATCH[pass];
            } else {
                wr = tess.func_178180_c();
            }
            boolean open = false;
            for (int i2 = 0; i2 < l.n; ++i2) {
                char c;
                SmoothFont.Glyph g;
                if (l.face[i2] != want || (g = f.glyph(c = HudFont.glyphChar(l, i2), l.pixelSize)) == null || g.w <= 4) continue;
                if (batching && BATCH_OPEN[pass] && (wr.func_178989_h() + 4) * 24 > wr.func_178966_f().capacity()) {
                    HudFont.flushBatch();
                }
                if (!open || batching && !BATCH_OPEN[pass]) {
                    if (batching) {
                        if (!BATCH_OPEN[pass]) {
                            wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
                            HudFont.BATCH_OPEN[pass] = true;
                            HudFont.BATCH_TEX[pass] = tex;
                        }
                    } else {
                        HudGl.bindTexture(tex);
                        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
                    }
                    open = true;
                }
                int col = HudFont.colorOf(l, i2, base, alpha, shadow);
                float centering = c != l.chars[i2] ? (l.advance[i2] - g.advance) / 2.0f : 0.0f;
                float gx = Math.round(originPx + l.pen[i2] + centering) + g.offX;
                float gy = baselinePx + (float)g.offY;
                float x0 = gx / px;
                float y0 = gy / px;
                float x1 = (gx + (float)g.w) / px;
                float y1 = (gy + (float)g.h) / px;
                float lean0 = 0.0f;
                float lean1 = 0.0f;
                if ((l.flags[i2] & 1) != 0) {
                    lean0 = (baselinePx - gy) / px * 0.2f;
                    lean1 = (baselinePx - gy - (float)g.h) / px * 0.2f;
                }
                float u0 = (float)g.x * iw;
                float v0 = (float)g.y * ih;
                float u1 = (float)(g.x + g.w) * iw;
                float v1 = (float)(g.y + g.h) * ih;
                int r = col >> 16 & 0xFF;
                int gr = col >> 8 & 0xFF;
                int b = col & 0xFF;
                int a = col >>> 24;
                wr.func_181662_b((double)(x0 + lean1), (double)y1, 0.0).func_181673_a((double)u0, (double)v1).func_181669_b(r, gr, b, a).func_181675_d();
                wr.func_181662_b((double)(x1 + lean1), (double)y1, 0.0).func_181673_a((double)u1, (double)v1).func_181669_b(r, gr, b, a).func_181675_d();
                wr.func_181662_b((double)(x1 + lean0), (double)y0, 0.0).func_181673_a((double)u1, (double)v0).func_181669_b(r, gr, b, a).func_181675_d();
                wr.func_181662_b((double)(x0 + lean0), (double)y0, 0.0).func_181673_a((double)u0, (double)v0).func_181669_b(r, gr, b, a).func_181675_d();
            }
            if (!open || batching) continue;
            tess.func_78381_a();
        }
        if (l.fallback) {
            HudFont.drawFallback(l, x, baselinePx, base, alpha, shadow);
        }
        if (l.decorated) {
            HudFont.drawLines(l, x, y, base, alpha, shadow);
        }
    }

    private static char glyphChar(Layout l, int i) {
        if ((l.flags[i] & 8) == 0 || l.chars[i] == ' ') {
            return l.chars[i];
        }
        return OBFUSCATED_POOL.charAt(ThreadLocalRandom.current().nextInt(OBFUSCATED_POOL.length()));
    }

    private static int colorOf(Layout l, int i, int base, int alpha, boolean shadow) {
        int rgb = tint != null && i < tint.length && tint[i] != 0 ? tint[i] & 0xFFFFFF : (l.color[i] < 0 ? base & 0xFFFFFF : (onLight ? COLORS_ON_LIGHT : COLORS)[l.color[i]]);
        int c = alpha << 24 | rgb;
        return shadow ? HudFont.shadowOf(c) : c;
    }

    private static void drawFallback(Layout l, float x, float baselinePx, int base, int alpha, boolean shadow) {
        FontRenderer mcFont = Minecraft.func_71410_x().field_71466_p;
        float px = l.px;
        float top = baselinePx / px - 7.0f;
        for (int i = 0; i < l.n; ++i) {
            if (l.face[i] != 2 && l.face[i] != 3) continue;
            int col = HudFont.colorOf(l, i, base, alpha, shadow);
            String s = (l.face[i] == 3 ? "\u00a7l" : "") + ((l.flags[i] & 1) != 0 ? "\u00a7o" : "") + l.chars[i];
            mcFont.func_175065_a(s, x + l.pen[i] / px, top, col, false);
        }
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.func_179147_l();
    }

    private static void drawLines(Layout l, float x, float y, int base, int alpha, boolean shadow) {
        float px = l.px;
        float thick = Math.max(1.0f, (float)Math.round(px * 0.75f)) / px;
        float underY = ((float)Math.round((y + 7.0f) * px) + Math.max(1.0f, (float)Math.round(px * 0.8f))) / px;
        float strikeY = (float)Math.round((y + 7.0f - 2.9399998f) * px) / px;
        GlStateManager.func_179090_x();
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        for (int i = 0; i < l.n; ++i) {
            byte fl = l.flags[i];
            if ((fl & 6) == 0) continue;
            int col = HudFont.colorOf(l, i, base, alpha, shadow);
            float x0 = x + l.pen[i] / px;
            float x1 = x + (l.pen[i] + l.advance[i]) / px;
            if ((fl & 2) != 0) {
                HudFont.quad(wr, x0, underY, x1, underY + thick, col);
            }
            if ((fl & 4) == 0) continue;
            HudFont.quad(wr, x0, strikeY, x1, strikeY + thick, col);
        }
        tess.func_78381_a();
        GlStateManager.func_179098_w();
    }

    private static void quad(WorldRenderer wr, float x0, float y0, float x1, float y1, int c) {
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int b = c & 0xFF;
        int a = c >>> 24;
        wr.func_181662_b((double)x0, (double)y1, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)x1, (double)y1, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)x1, (double)y0, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)x0, (double)y0, 0.0).func_181669_b(r, g, b, a).func_181675_d();
    }

    public static void beginBatch() {
        batching = true;
    }

    public static void endBatch() {
        HudFont.flushBatch();
        batching = false;
    }

    private static void flushBatch() {
        for (int f = 0; f < 2; ++f) {
            if (!BATCH_OPEN[f]) continue;
            BATCH[f].func_178977_d();
            GlStateManager.func_179098_w();
            HudGl.bindTexture(BATCH_TEX[f]);
            UPLOADER.func_181679_a(BATCH[f]);
            HudFont.BATCH_OPEN[f] = false;
        }
    }

    public static void clearCache() {
        CACHES.clear();
        cache = null;
        sizedFor = -1.0f;
    }

    static {
        CACHES = new LinkedHashMap<Integer, Map<String, Layout>>(16, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<Integer, Map<String, Layout>> eldest) {
                return this.size() > 12;
            }
        };
        sizedFor = -1.0f;
        BATCH = new WorldRenderer[2];
        BATCH_TEX = new int[2];
        BATCH_OPEN = new boolean[2];
        UPLOADER = new WorldVertexBufferUploader();
    }

    public static final class Layout {
        final float px;
        final int pixelSize;
        int n;
        char[] chars = new char[16];
        float[] pen = new float[16];
        float[] advance = new float[16];
        byte[] face = new byte[16];
        byte[] color = new byte[16];
        byte[] flags = new byte[16];
        float widthPx;
        boolean decorated;
        boolean fallback;
        boolean obfuscated;
        boolean bold;

        Layout(float px, int pixelSize) {
            this.px = px;
            this.pixelSize = pixelSize;
        }

        public float width() {
            return this.widthPx / this.px;
        }

        void add(char c, float penPx, float adv, byte f, byte col, byte fl) {
            if (this.n == this.chars.length) {
                int m = this.n * 2;
                this.chars = Arrays.copyOf(this.chars, m);
                this.pen = Arrays.copyOf(this.pen, m);
                this.advance = Arrays.copyOf(this.advance, m);
                this.face = Arrays.copyOf(this.face, m);
                this.color = Arrays.copyOf(this.color, m);
                this.flags = Arrays.copyOf(this.flags, m);
            }
            this.chars[this.n] = c;
            this.pen[this.n] = penPx;
            this.advance[this.n] = adv;
            this.face[this.n] = f;
            this.color[this.n] = col;
            this.flags[this.n] = fl;
            ++this.n;
        }
    }
}


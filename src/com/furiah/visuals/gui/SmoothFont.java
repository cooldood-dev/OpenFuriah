/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.core.FuriahsVisuals;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class SmoothFont {
    private static final String CHARSET;
    private static final String[] PREFERRED;
    private static final String[] FALLBACKS;
    private static final int MAX_HEIGHT = 4096;
    private static final Glyph MISSING;
    private final Font baseFont;
    private final Map<Integer, Atlas> atlases = new HashMap<Integer, Atlas>();
    private static List<Font> fallbackFonts;

    private SmoothFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    public Font awt(float pixelSize) {
        return this.baseFont.deriveFont(pixelSize);
    }

    static SmoothFont[] createDefaults() {
        HashSet<String> available = new HashSet<String>();
        try {
            available.addAll(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        }
        catch (Throwable t) {
            FuriahsVisuals.LOG.warn("Could not list system fonts, using SansSerif", t);
        }
        String family = "SansSerif";
        for (String name : PREFERRED) {
            if (!available.contains(name)) continue;
            family = name;
            break;
        }
        Font regular = new Font(family, 0, 12);
        Font bold = available.contains(family + " Semibold") ? new Font(family + " Semibold", 0, 12) : new Font(family, 1, 12);
        Font heavy = new Font(family, 1, 12);
        FuriahsVisuals.LOG.info("GUI font: {}", new Object[]{family});
        return new SmoothFont[]{new SmoothFont(regular), new SmoothFont(bold), new SmoothFont(heavy)};
    }

    private Atlas atlas(int pixelSize) {
        Atlas atlas = this.atlases.get(pixelSize);
        if (atlas == null) {
            atlas = this.build(pixelSize);
            this.atlases.put(pixelSize, atlas);
        }
        return atlas;
    }

    private Glyph lookup(Atlas atlas, char c) {
        if (c < '\u0080') {
            return atlas.ascii[c];
        }
        Glyph g = atlas.other.get(c);
        if (g == null) {
            g = this.add(atlas, c);
            atlas.other.put(c, g == null ? MISSING : g);
        }
        return g == MISSING ? null : g;
    }

    private Atlas build(int pixelSize) {
        int height;
        Font font = this.baseFont.deriveFont((float)pixelSize);
        BufferedImage scratch = new BufferedImage(1, 1, 2);
        Graphics2D sg = scratch.createGraphics();
        SmoothFont.hints(sg);
        sg.setFont(font);
        FontRenderContext frc = sg.getFontRenderContext();
        Atlas atlas = new Atlas();
        atlas.pixelSize = pixelSize;
        atlas.font = font;
        atlas.frc = frc;
        atlas.ascent = sg.getFontMetrics().getAscent();
        atlas.descent = sg.getFontMetrics().getDescent();
        sg.dispose();
        Rectangle caps = font.createGlyphVector(frc, "H").getPixelBounds(frc, 0.0f, 0.0f);
        if (caps.height > 0) {
            atlas.capTop = caps.y;
            atlas.capBottom = caps.y + caps.height;
        } else {
            atlas.capTop = -Math.round((float)pixelSize * 0.7f);
            atlas.capBottom = 0;
        }
        int pad = 2;
        int width = pixelSize > 40 ? 1024 : 512;
        int penX = 0;
        int penY = 0;
        int rowHeight = 0;
        HashMap<Character, Glyph> glyphs = new HashMap<Character, Glyph>();
        for (int i = 0; i < CHARSET.length(); ++i) {
            char ch = CHARSET.charAt(i);
            if (!font.canDisplay(ch)) continue;
            GlyphVector gv = font.createGlyphVector(frc, String.valueOf(ch));
            Rectangle bounds = gv.getPixelBounds(frc, 0.0f, 0.0f);
            Glyph glyph = new Glyph();
            glyph.advance = gv.getGlyphMetrics(0).getAdvanceX();
            glyph.w = Math.max(1, bounds.width) + pad * 2;
            glyph.h = Math.max(1, bounds.height) + pad * 2;
            glyph.offX = bounds.x - pad;
            glyph.offY = bounds.y - pad;
            if (penX + glyph.w > width) {
                penX = 0;
                penY += rowHeight;
                rowHeight = 0;
            }
            glyph.x = penX;
            glyph.y = penY;
            penX += glyph.w;
            rowHeight = Math.max(rowHeight, glyph.h);
            glyphs.put(Character.valueOf(ch), glyph);
        }
        for (height = 1; height < penY + rowHeight + Math.max(rowHeight * 2, (penY + rowHeight) / 4); height <<= 1) {
        }
        atlas.penX = penX;
        atlas.penY = penY;
        atlas.rowHeight = rowHeight;
        BufferedImage image = new BufferedImage(width, height, 2);
        Graphics2D g2 = image.createGraphics();
        SmoothFont.hints(g2);
        g2.setFont(font);
        g2.setColor(Color.WHITE);
        for (Map.Entry entry : glyphs.entrySet()) {
            char ch;
            Glyph g = (Glyph)entry.getValue();
            if (((Character)entry.getKey()).charValue() != ' ') {
                g2.drawString(String.valueOf(entry.getKey()), g.x - g.offX, g.y - g.offY);
            }
            if ((ch = ((Character)entry.getKey()).charValue()) < '\u0080') {
                atlas.ascii[ch] = g;
                continue;
            }
            atlas.other.put(ch, g);
        }
        g2.dispose();
        int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
        SmoothFont.whiten(pixels);
        IntBuffer intBuffer = BufferUtils.createIntBuffer((int)pixels.length);
        intBuffer.put(pixels).flip();
        atlas.texture = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)atlas.texture);
        GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        GL11.glTexParameteri((int)3553, (int)33085, (int)0);
        GL11.glTexImage2D((int)3553, (int)0, (int)32856, (int)width, (int)height, (int)0, (int)32993, (int)33639, (IntBuffer)intBuffer);
        atlas.width = width;
        atlas.height = height;
        return atlas;
    }

    private static void whiten(int[] pixels) {
        for (int i = 0; i < pixels.length; ++i) {
            float a = (float)(pixels[i] >>> 24) / 255.0f;
            int boosted = Math.round((float)Math.pow(a, 0.85) * 255.0f);
            pixels[i] = boosted << 24 | 0xFFFFFF;
        }
    }

    private Glyph add(Atlas atlas, char c) {
        Font font;
        if (c < ' ' || Character.isSurrogate(c) || Character.isISOControl(c)) {
            return null;
        }
        Font font2 = font = atlas.font.canDisplay(c) ? atlas.font : SmoothFont.fallback(c, atlas.pixelSize);
        if (font == null) {
            return null;
        }
        try {
            GlyphVector gv = font.createGlyphVector(atlas.frc, String.valueOf(c));
            Rectangle bounds = gv.getPixelBounds(atlas.frc, 0.0f, 0.0f);
            int pad = 2;
            Glyph g = new Glyph();
            g.advance = gv.getGlyphMetrics(0).getAdvanceX();
            g.w = Math.max(1, bounds.width) + pad * 2;
            g.h = Math.max(1, bounds.height) + pad * 2;
            g.offX = bounds.x - pad;
            g.offY = bounds.y - pad;
            if (g.w > atlas.width) {
                return null;
            }
            if (atlas.penX + g.w > atlas.width) {
                atlas.penX = 0;
                atlas.penY += atlas.rowHeight;
                atlas.rowHeight = 0;
            }
            while (atlas.penY + g.h > atlas.height) {
                if (atlas.height * 2 <= 4096 && SmoothFont.grow(atlas)) continue;
                return null;
            }
            g.x = atlas.penX;
            g.y = atlas.penY;
            atlas.penX += g.w;
            atlas.rowHeight = Math.max(atlas.rowHeight, g.h);
            BufferedImage image = new BufferedImage(g.w, g.h, 2);
            Graphics2D g2 = image.createGraphics();
            SmoothFont.hints(g2);
            g2.setFont(font);
            g2.setColor(Color.WHITE);
            if (!Character.isWhitespace(c)) {
                g2.drawString(String.valueOf(c), -g.offX, -g.offY);
            }
            g2.dispose();
            int[] pixels = image.getRGB(0, 0, g.w, g.h, null, 0, g.w);
            SmoothFont.whiten(pixels);
            IntBuffer buffer = BufferUtils.createIntBuffer((int)pixels.length);
            buffer.put(pixels).flip();
            GlStateManager.func_179144_i((int)atlas.texture);
            GL11.glTexSubImage2D((int)3553, (int)0, (int)g.x, (int)g.y, (int)g.w, (int)g.h, (int)32993, (int)33639, (IntBuffer)buffer);
            return g;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.debug("Could not add glyph U+{}", new Object[]{Integer.toHexString(c), e});
            return null;
        }
    }

    private static boolean grow(Atlas atlas) {
        int newHeight = atlas.height * 2;
        IntBuffer old = BufferUtils.createIntBuffer((int)(atlas.width * atlas.height));
        GlStateManager.func_179144_i((int)atlas.texture);
        GL11.glGetTexImage((int)3553, (int)0, (int)32993, (int)33639, (IntBuffer)old);
        IntBuffer grown = BufferUtils.createIntBuffer((int)(atlas.width * newHeight));
        grown.put(old);
        grown.position(0);
        GL11.glTexImage2D((int)3553, (int)0, (int)32856, (int)atlas.width, (int)newHeight, (int)0, (int)32993, (int)33639, (IntBuffer)grown);
        atlas.height = newHeight;
        return true;
    }

    private static Font fallback(char c, int pixelSize) {
        if (fallbackFonts == null) {
            HashSet<String> available = new HashSet<String>();
            try {
                available.addAll(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            ArrayList<Font> list = new ArrayList<Font>();
            for (String name : FALLBACKS) {
                if (!"Dialog".equals(name) && !available.contains(name)) continue;
                list.add(new Font(name, 0, 12));
            }
            fallbackFonts = list;
        }
        for (Font f : fallbackFonts) {
            if (!f.canDisplay(c)) continue;
            return f.deriveFont((float)pixelSize);
        }
        return null;
    }

    private static void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static int pixelSize(float size, float px) {
        return Math.max(6, Math.round(size * px));
    }

    public Glyph glyph(char c, int pixelSize) {
        return this.lookup(this.atlas(pixelSize), c);
    }

    public boolean known(char c, int pixelSize) {
        Atlas atlas = this.atlases.get(pixelSize);
        return atlas != null && (c < '\u0080' || atlas.other.get(c) != null);
    }

    public int atlasTexture(int pixelSize) {
        return this.atlas((int)pixelSize).texture;
    }

    public int atlasWidth(int pixelSize) {
        return this.atlas((int)pixelSize).width;
    }

    public int atlasHeight(int pixelSize) {
        return this.atlas((int)pixelSize).height;
    }

    public int ascentPixels(int pixelSize) {
        return this.atlas((int)pixelSize).ascent;
    }

    public float capMiddlePixels(int pixelSize) {
        Atlas a = this.atlas(pixelSize);
        return (float)a.ascent + (float)(a.capTop + a.capBottom) / 2.0f;
    }

    public boolean canDisplay(char c) {
        return this.baseFont.canDisplay(c);
    }

    public int capHeightPixels(int pixelSize) {
        Atlas a = this.atlas(pixelSize);
        return a.capBottom - a.capTop;
    }

    public int linePixels(int pixelSize) {
        Atlas a = this.atlas(pixelSize);
        return a.ascent + a.descent;
    }

    public float width(String text, float size, float px) {
        Atlas atlas = this.atlas(SmoothFont.pixelSize(size, px));
        float w = 0.0f;
        for (int i = 0; i < text.length(); ++i) {
            Glyph g = this.lookup(atlas, text.charAt(i));
            if (g == null) continue;
            w += g.advance;
        }
        return w / px;
    }

    public float lineHeight(float size, float px) {
        Atlas atlas = this.atlas(SmoothFont.pixelSize(size, px));
        return (float)(atlas.ascent + atlas.descent) / px;
    }

    public float ascent(float size, float px) {
        return (float)this.atlas((int)SmoothFont.pixelSize((float)size, (float)px)).ascent / px;
    }

    public void draw(String text, float x, float y, float size, float px, int color) {
        if (color >>> 24 == 0 || text.isEmpty()) {
            return;
        }
        Atlas atlas = this.atlas(SmoothFont.pixelSize(size, px));
        for (int i = 0; i < text.length(); ++i) {
            this.lookup(atlas, text.charAt(i));
        }
        GlStateManager.func_179144_i((int)atlas.texture);
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        int a = color >>> 24;
        int r = color >> 16 & 0xFF;
        int gC = color >> 8 & 0xFF;
        int b = color & 0xFF;
        float penPx = x * px;
        float baselinePx = Math.round(y * px) + atlas.ascent;
        float iw = 1.0f / (float)atlas.width;
        float ih = 1.0f / (float)atlas.height;
        for (int i = 0; i < text.length(); ++i) {
            Glyph g = this.lookup(atlas, text.charAt(i));
            if (g == null) continue;
            if (g.w > 4) {
                float gx = Math.round(penPx) + g.offX;
                float gy = baselinePx + (float)g.offY;
                float x0 = gx / px;
                float y0 = gy / px;
                float x1 = (gx + (float)g.w) / px;
                float y1 = (gy + (float)g.h) / px;
                float u0 = (float)g.x * iw;
                float v0 = (float)g.y * ih;
                float u1 = (float)(g.x + g.w) * iw;
                float v1 = (float)(g.y + g.h) * ih;
                wr.func_181662_b((double)x0, (double)y1, 0.0).func_181673_a((double)u0, (double)v1).func_181669_b(r, gC, b, a).func_181675_d();
                wr.func_181662_b((double)x1, (double)y1, 0.0).func_181673_a((double)u1, (double)v1).func_181669_b(r, gC, b, a).func_181675_d();
                wr.func_181662_b((double)x1, (double)y0, 0.0).func_181673_a((double)u1, (double)v0).func_181669_b(r, gC, b, a).func_181675_d();
                wr.func_181662_b((double)x0, (double)y0, 0.0).func_181673_a((double)u0, (double)v0).func_181669_b(r, gC, b, a).func_181675_d();
            }
            penPx += g.advance;
        }
        tess.func_78381_a();
    }

    public void clear() {
        for (Atlas atlas : this.atlases.values()) {
            TextureUtil.func_147942_a((int)atlas.texture);
        }
        this.atlases.clear();
    }

    public boolean has(int pixelSize) {
        return this.atlases.containsKey(pixelSize);
    }

    public void warm(int pixelSize) {
        this.atlas(pixelSize);
    }

    public void retain(Set<Integer> keep) {
        Iterator<Map.Entry<Integer, Atlas>> it = this.atlases.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Atlas> e = it.next();
            if (keep.contains(e.getKey())) continue;
            TextureUtil.func_147942_a((int)e.getValue().texture);
            it.remove();
        }
    }

    public int cachedSizes() {
        return this.atlases.size();
    }

    static {
        StringBuilder sb = new StringBuilder();
        for (char c = ' '; c < '\u007f'; c = (char)(c + '\u0001')) {
            sb.append(c);
        }
        sb.append("\u00b0\u00b7\u00d7\u2022\u2013\u2014\u2026\u2190\u2192\u2191\u2193\u2713\u21c4");
        CHARSET = sb.toString();
        PREFERRED = new String[]{"Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", "Roboto", "Noto Sans", "Ubuntu", "DejaVu Sans", "Arial"};
        FALLBACKS = new String[]{"Segoe UI Symbol", "Segoe UI Historic", "Nirmala UI", "Microsoft YaHei UI", "Microsoft YaHei", "Yu Gothic UI", "Meiryo", "Malgun Gothic", "Microsoft JhengHei UI", "Noto Sans CJK JP", "Noto Sans", "Arial Unicode MS", "Apple SD Gothic Neo", "PingFang SC", "Hiragino Sans", "Dialog"};
        MISSING = new Glyph();
    }

    private static final class CharMap {
        private char[] keys = new char[64];
        private Glyph[] values = new Glyph[64];
        private int size;

        private CharMap() {
        }

        Glyph get(char c) {
            int mask = this.keys.length - 1;
            int i = c * 40503 & mask;
            Glyph v;
            while ((v = this.values[i]) != null) {
                if (this.keys[i] == c) {
                    return v;
                }
                i = i + 1 & mask;
            }
            return null;
        }

        void put(char c, Glyph g) {
            if ((this.size + 1) * 2 > this.keys.length) {
                char[] ok = this.keys;
                Glyph[] ov = this.values;
                this.keys = new char[ok.length * 2];
                this.values = new Glyph[ov.length * 2];
                this.size = 0;
                for (int i = 0; i < ok.length; ++i) {
                    if (ov[i] == null) continue;
                    this.put(ok[i], ov[i]);
                }
            }
            int mask = this.keys.length - 1;
            int i = c * 40503 & mask;
            while (true) {
                if (this.values[i] == null) {
                    this.keys[i] = c;
                    this.values[i] = g;
                    ++this.size;
                    return;
                }
                if (this.keys[i] == c) {
                    this.values[i] = g;
                    return;
                }
                i = i + 1 & mask;
            }
        }
    }

    private static final class Atlas {
        int texture;
        int width;
        int height;
        int ascent;
        int descent;
        int capTop;
        int capBottom;
        int pixelSize;
        Font font;
        FontRenderContext frc;
        int penX;
        int penY;
        int rowHeight;
        final Glyph[] ascii = new Glyph[128];
        final CharMap other = new CharMap();

        private Atlas() {
        }
    }

    public static final class Glyph {
        public float advance;
        public int x;
        public int y;
        public int w;
        public int h;
        public int offX;
        public int offY;
    }
}


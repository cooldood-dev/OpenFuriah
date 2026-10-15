/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.fx.kit;

import com.furiah.visuals.core.FuriahsVisuals;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.nio.IntBuffer;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class CardArt {
    public static final int W = 1024;
    public static final int H = 1536;
    public static final int CELL = 512;
    static final int ATLAS_W = 1536;
    static final int ATLAS_H = 1024;
    public static final int SUN = 0;
    public static final int MOON = 1;
    public static final int STAR = 2;
    public static final int EYE = 3;
    public static final int TOWER = 4;
    public static final int WHEEL = 5;
    public static final int CELESTIAL = 0;
    public static final int FLORAL = 1;
    public static final int MINIMAL = 2;
    private static final int DESIGNS = 3;
    private static final int SYMBOLS_SLOT = 6;
    private static final int PORTRAIT_SLOT = 7;
    private static final int SLOTS = 10;
    private static final double PICTURE_TOP = 205.0;
    private static final double PICTURE_BOTTOM = 1225.0;
    private static final double TITLE_TOP = 1236.0;
    private static final double TITLE_BOTTOM = 1372.0;
    public static final double PICTURE_Y = 0.0517578125;
    public static final double PICTURE_H = 0.99609375;
    public static final double PICTURE_W = 0.6640625;
    public static final double TITLE_Y = -0.5234375;
    public static final double TITLE_W = 0.5859375;
    public static final double TITLE_H = 0.1328125;
    private static final int[] TEXTURES = new int[10];
    private static final boolean[] REQUESTED = new boolean[10];
    private static final int[][][] PAINTED = new int[10][][];
    private static final ExecutorService PAINTER = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "Furiah's Visuals card art");
            t.setDaemon(true);
            t.setPriority(1);
            return t;
        }
    });
    private static boolean uploadedThisFrame;
    private static long frameMark;

    private CardArt() {
    }

    public static int face(int d) {
        return CardArt.get(d * 2);
    }

    public static int back(int d) {
        return CardArt.get(d * 2 + 1);
    }

    public static int symbols() {
        return CardArt.get(6);
    }

    public static int portraitFace(int d) {
        return CardArt.get(7 + d);
    }

    public static void cell(int symbol, float[] out) {
        int cx = symbol % 3;
        int cy = symbol / 3;
        out[0] = (float)cx / 3.0f;
        out[1] = (float)cy / 2.0f;
        out[2] = (float)(cx + 1) / 3.0f;
        out[3] = (float)(cy + 1) / 2.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static int get(int slot) {
        if (TEXTURES[slot] != 0) {
            return TEXTURES[slot];
        }
        if (!REQUESTED[slot]) {
            CardArt.request(slot);
            return 0;
        }
        long now = System.nanoTime();
        if (now - frameMark > 4000000L) {
            frameMark = now;
            uploadedThisFrame = false;
        }
        if (uploadedThisFrame) {
            return 0;
        }
        int[][][] nArray = PAINTED;
        synchronized (PAINTED) {
            int[][] levels = PAINTED[slot];
            CardArt.PAINTED[slot] = null;
            // ** MonitorExit[var4_2] (shouldn't be in output)
            if (levels != null) {
                CardArt.TEXTURES[slot] = CardArt.upload(levels, slot == 6 ? 1536 : 1024, slot == 6 ? 1024 : 1536);
                uploadedThisFrame = true;
                return TEXTURES[slot];
            }
            return 0;
        }
    }

    private static void request(final int slot) {
        CardArt.REQUESTED[slot] = true;
        PAINTER.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                try {
                    int[] px;
                    long start = System.nanoTime();
                    int w = 1024;
                    int h = 1536;
                    if (slot == 6) {
                        px = CardArt.symbolAtlas();
                        w = 1536;
                        h = 1024;
                    } else {
                        px = slot >= 7 ? CardArt.faceFrame(slot - 7, true) : ((slot & 1) == 0 ? CardArt.faceFrame(slot / 2, false) : CardArt.cardBack(slot / 2));
                    }
                    int[][] levels = CardArt.mipmaps(px, w, h);
                    int[][][] nArray = PAINTED;
                    synchronized (nArray) {
                        PAINTED[slot] = levels;
                    }
                    FuriahsVisuals.LOG.debug("Card art {} painted in {} ms", new Object[]{slot, (System.nanoTime() - start) / 1000000L});
                }
                catch (RuntimeException e) {
                    FuriahsVisuals.LOG.warn("Painting the card art failed; the cards show without it", (Throwable)e);
                }
            }
        });
    }

    public static void paintAllForTest() {
        for (int s = 0; s < 10; ++s) {
            if (TEXTURES[s] != 0) continue;
            CardArt.REQUESTED[s] = true;
            int[] px = s == 6 ? CardArt.symbolAtlas() : (s >= 7 ? CardArt.faceFrame(s - 7, true) : ((s & 1) == 0 ? CardArt.faceFrame(s / 2, false) : CardArt.cardBack(s / 2)));
            int w = s == 6 ? 1536 : 1024;
            int h = s == 6 ? 1024 : 1536;
            CardArt.TEXTURES[s] = CardArt.upload(CardArt.mipmaps(px, w, h), w, h);
        }
    }

    public static String stateForTest() {
        int n = 0;
        for (int t : TEXTURES) {
            if (t == 0) continue;
            ++n;
        }
        return n + " of " + 10;
    }

    private static Graphics2D pen(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(Color.WHITE);
        return g;
    }

    private static void width(Graphics2D g, double w) {
        g.setStroke(new BasicStroke((float)w, 1, 1));
    }

    private static int[] pixels(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int[] px = img.getRGB(0, 0, w, h, null, 0, w);
        for (int i = 0; i < px.length; ++i) {
            px[i] = px[i] & 0xFF000000 | 0xFFFFFF;
        }
        return px;
    }

    static int[] faceFrame(int design, boolean portrait) {
        BufferedImage img = new BufferedImage(1024, 1536, 2);
        Graphics2D g = CardArt.pen(img);
        double sx = 512.0;
        double sy = 600.0;
        if (design == 0) {
            double[][] corners;
            CardArt.width(g, 7.0);
            g.draw(new RoundRectangle2D.Double(64.0, 64.0, 896.0, 1408.0, 96.0, 96.0));
            CardArt.width(g, 2.5);
            g.draw(new RoundRectangle2D.Double(90.0, 90.0, 844.0, 1356.0, 70.0, 70.0));
            for (double[] c : corners = new double[][]{{150.0, 150.0}, {874.0, 150.0}, {150.0, 1386.0}, {874.0, 1386.0}}) {
                CardArt.width(g, 4.0);
                CardArt.star(g, c[0], c[1], 4, 40.0, 10.0, 0.0);
                CardArt.width(g, 2.5);
                g.draw(new Ellipse2D.Double(c[0] - 16.0, c[1] - 16.0, 32.0, 32.0));
            }
            for (double x = 230.0; x <= 794.0; x += 56.0) {
                CardArt.dot(g, x, 120.0, 4.0);
                CardArt.dot(g, x, 1416.0, 4.0);
            }
            if (!portrait) {
                CardArt.width(g, 3.0);
                g.draw(new Ellipse2D.Double(sx - 330.0, sy - 330.0, 660.0, 660.0));
                CardArt.width(g, 1.8);
                g.draw(new Ellipse2D.Double(sx - 350.0, sy - 350.0, 700.0, 700.0));
                for (int i = 0; i < 48; ++i) {
                    double a = (double)i * Math.PI * 2.0 / 48.0;
                    double in = i % 4 == 0 ? 300.0 : 316.0;
                    g.draw(new Line2D.Double(sx + Math.cos(a) * in, sy + Math.sin(a) * in, sx + Math.cos(a) * 330.0, sy + Math.sin(a) * 330.0));
                }
            }
            CardArt.width(g, 4.0);
            CardArt.crescent(g, sx, 205.0, 44.0, 0.55);
            CardArt.width(g, 3.0);
            CardArt.star(g, sx - 120.0, 215.0, 4, 16.0, 5.0, 0.0);
            CardArt.star(g, sx + 120.0, 215.0, 4, 16.0, 5.0, 0.0);
            CardArt.plate(g, 1, portrait);
        } else if (design == 1) {
            double[][] corners;
            CardArt.width(g, 6.0);
            g.draw(new RoundRectangle2D.Double(64.0, 64.0, 896.0, 1408.0, 120.0, 120.0));
            CardArt.width(g, 3.0);
            CardArt.vine(g, 120.0, 260.0, 120.0, 1276.0, 1);
            CardArt.vine(g, 904.0, 260.0, 904.0, 1276.0, -1);
            for (double[] c : corners = new double[][]{{150.0, 150.0}, {874.0, 150.0}, {150.0, 1386.0}, {874.0, 1386.0}}) {
                CardArt.rosette(g, c[0], c[1], 44.0, 6);
            }
            if (!portrait) {
                CardArt.width(g, 3.0);
                for (int i = 0; i < 22; ++i) {
                    double a = (double)i * Math.PI * 2.0 / 22.0;
                    CardArt.leaf(g, sx + Math.cos(a) * 330.0, sy + Math.sin(a) * 330.0, a + 1.5707963267948966, 46.0, 18.0);
                }
                CardArt.width(g, 2.0);
                g.draw(new Ellipse2D.Double(sx - 300.0, sy - 300.0, 600.0, 600.0));
            }
            CardArt.plate(g, 2, portrait);
        } else {
            double[][] corners;
            CardArt.width(g, 4.0);
            g.draw(new RoundRectangle2D.Double(72.0, 72.0, 880.0, 1392.0, 64.0, 64.0));
            CardArt.width(g, 3.0);
            for (double[] c : corners = new double[][]{{120.0, 120.0, 1.0, 1.0}, {904.0, 120.0, -1.0, 1.0}, {120.0, 1416.0, 1.0, -1.0}, {904.0, 1416.0, -1.0, -1.0}}) {
                g.draw(new Line2D.Double(c[0], c[1], c[0] + 60.0 * c[2], c[1]));
                g.draw(new Line2D.Double(c[0], c[1], c[0], c[1] + 60.0 * c[3]));
            }
            if (!portrait) {
                CardArt.width(g, 2.5);
                g.draw(new Ellipse2D.Double(sx - 320.0, sy - 320.0, 640.0, 640.0));
            }
            CardArt.plate(g, 0, portrait);
        }
        g.dispose();
        return CardArt.pixels(img);
    }

    private static void plate(Graphics2D g, int style, boolean portrait) {
        double y = 1236.0;
        CardArt.width(g, 3.0);
        g.draw(new Line2D.Double(180.0, y, 452.0, y));
        g.draw(new Line2D.Double(572.0, y, 844.0, y));
        if (style == 0) {
            CardArt.dot(g, 512.0, y, 7.0);
        } else if (style == 1) {
            CardArt.width(g, 3.5);
            CardArt.diamond(g, 512.0, y, 34.0, 18.0);
            CardArt.dot(g, 512.0, y, 5.0);
        } else {
            CardArt.rosette(g, 512.0, y, 28.0, 5);
        }
        CardArt.width(g, 2.0);
        if (!portrait) {
            g.draw(new Line2D.Double(240.0, y + 46.0, 784.0, y + 46.0));
            return;
        }
        g.draw(new Line2D.Double(250.0, 1372.0, 774.0, 1372.0));
        CardArt.width(g, 2.5);
        CardArt.diamond(g, 236.0, 1372.0, 12.0, 8.0);
        CardArt.diamond(g, 788.0, 1372.0, 12.0, 8.0);
    }

    static int[] cardBack(int design) {
        BufferedImage img = new BufferedImage(1024, 1536, 2);
        Graphics2D g = CardArt.pen(img);
        double cx = 512.0;
        double cy = 768.0;
        CardArt.width(g, 7.0);
        g.draw(new RoundRectangle2D.Double(64.0, 64.0, 896.0, 1408.0, 96.0, 96.0));
        CardArt.width(g, 2.5);
        g.draw(new RoundRectangle2D.Double(92.0, 92.0, 840.0, 1352.0, 70.0, 70.0));
        if (design == 0) {
            int i;
            Random r = new Random(500231L);
            for (i = 0; i < 140; ++i) {
                double y;
                double dy;
                double x = 130.0 + r.nextDouble() * 764.0;
                double dx = x - cx;
                if (dx * dx + (dy = (y = 130.0 + r.nextDouble() * 1276.0) - cy) * dy < 90000.0) continue;
                double s = r.nextDouble();
                if (s < 0.75) {
                    CardArt.dot(g, x, y, 2.0 + s * 4.0);
                    continue;
                }
                CardArt.width(g, 2.5);
                CardArt.star(g, x, y, 4, 10.0 + s * 14.0, 3.0, r.nextDouble());
            }
            CardArt.width(g, 5.0);
            CardArt.star(g, cx, cy, 8, 200.0, 70.0, 0.0);
            CardArt.width(g, 3.0);
            g.draw(new Ellipse2D.Double(cx - 240.0, cy - 240.0, 480.0, 480.0));
            g.draw(new Ellipse2D.Double(cx - 260.0, cy - 260.0, 520.0, 520.0));
            CardArt.width(g, 4.0);
            for (i = 0; i < 4; ++i) {
                double a = (double)i * Math.PI / 2.0 + 0.7853981633974483;
                CardArt.crescent(g, cx + Math.cos(a) * 330.0, cy + Math.sin(a) * 330.0, 30.0, 0.55);
            }
        } else if (design == 1) {
            double[][] corners;
            CardArt.width(g, 3.5);
            CardArt.petals(g, cx, cy, 12, 90.0, 250.0, 60.0);
            CardArt.petals(g, cx, cy, 8, 50.0, 150.0, 44.0);
            CardArt.petals(g, cx, cy, 6, 18.0, 80.0, 30.0);
            g.draw(new Ellipse2D.Double(cx - 280.0, cy - 280.0, 560.0, 560.0));
            CardArt.dot(g, cx, cy, 12.0);
            for (double[] c : corners = new double[][]{{170.0, 170.0, 0.7853981633974483}, {854.0, 170.0, 2.356194490192345}, {170.0, 1366.0, -0.7853981633974483}, {854.0, 1366.0, -2.356194490192345}}) {
                for (int k = -1; k <= 1; ++k) {
                    CardArt.leaf(g, c[0], c[1], c[2] + (double)k * 0.5, 70.0, 24.0);
                }
            }
            CardArt.width(g, 3.0);
            CardArt.vine(g, cx - 300.0, 200.0, cx + 300.0, 200.0, 1);
            CardArt.vine(g, cx - 300.0, 1336.0, cx + 300.0, 1336.0, -1);
        } else {
            CardArt.width(g, 2.0);
            for (double y = 170.0; y <= 1366.0; y += 80.0) {
                for (double x = (double)(170 + (int)((y - 170.0) / 80.0) % 2 * 40); x <= 854.0; x += 80.0) {
                    double dx = x - cx;
                    double dy = y - cy;
                    if (dx * dx + dy * dy < 48400.0) continue;
                    CardArt.diamond(g, x, y, 12.0, 12.0);
                }
            }
            CardArt.width(g, 4.0);
            g.draw(new Ellipse2D.Double(cx - 170.0, cy - 170.0, 340.0, 340.0));
            CardArt.width(g, 3.0);
            CardArt.diamond(g, cx, cy, 70.0, 70.0);
            CardArt.dot(g, cx, cy, 10.0);
        }
        g.dispose();
        return CardArt.pixels(img);
    }

    static int[] symbolAtlas() {
        BufferedImage img = new BufferedImage(1536, 1024, 2);
        Graphics2D g = CardArt.pen(img);
        block7: for (int s = 0; s < 6; ++s) {
            double cx = (double)(s % 3 * 512) + 256.0;
            double cy = (double)(s / 3 * 512) + 256.0;
            switch (s) {
                case 0: {
                    int i;
                    CardArt.width(g, 12.0);
                    g.draw(new Ellipse2D.Double(cx - 110.0, cy - 110.0, 220.0, 220.0));
                    CardArt.width(g, 5.0);
                    g.draw(new Ellipse2D.Double(cx - 72.0, cy - 72.0, 144.0, 144.0));
                    for (i = 0; i < 16; ++i) {
                        double a = (double)i * Math.PI * 2.0 / 16.0;
                        double ca = Math.cos(a);
                        double sa = Math.sin(a);
                        if (i % 2 == 0) {
                            CardArt.width(g, 10.0);
                            g.draw(new Line2D.Double(cx + ca * 138.0, cy + sa * 138.0, cx + ca * 222.0, cy + sa * 222.0));
                            continue;
                        }
                        CardArt.width(g, 7.0);
                        Path2D.Double p = new Path2D.Double();
                        double px = -sa;
                        double py = ca;
                        ((Path2D)p).moveTo(cx + ca * 138.0, cy + sa * 138.0);
                        ((Path2D)p).curveTo(cx + ca * 160.0 + px * 14.0, cy + sa * 160.0 + py * 14.0, cx + ca * 175.0 - px * 14.0, cy + sa * 175.0 - py * 14.0, cx + ca * 196.0, cy + sa * 196.0);
                        g.draw(p);
                    }
                    CardArt.dot(g, cx, cy, 14.0);
                    continue block7;
                }
                case 1: {
                    CardArt.width(g, 12.0);
                    CardArt.crescent(g, cx - 20.0, cy, 150.0, 0.62);
                    CardArt.width(g, 6.0);
                    CardArt.star(g, cx + 120.0, cy - 120.0, 4, 34.0, 9.0, 0.0);
                    CardArt.star(g, cx + 150.0, cy + 40.0, 4, 22.0, 6.0, 0.0);
                    CardArt.star(g, cx + 70.0, cy + 150.0, 4, 16.0, 5.0, 0.0);
                    continue block7;
                }
                case 2: {
                    CardArt.width(g, 11.0);
                    CardArt.star(g, cx, cy, 8, 200.0, 80.0, 0.0);
                    CardArt.width(g, 6.0);
                    g.draw(new Ellipse2D.Double(cx - 56.0, cy - 56.0, 112.0, 112.0));
                    CardArt.dot(g, cx, cy, 16.0);
                    CardArt.width(g, 5.0);
                    CardArt.star(g, cx - 175.0, cy - 175.0, 4, 26.0, 6.0, 0.0);
                    CardArt.star(g, cx + 175.0, cy + 175.0, 4, 26.0, 6.0, 0.0);
                    continue block7;
                }
                case 3: {
                    CardArt.width(g, 11.0);
                    Path2D.Double p = new Path2D.Double();
                    ((Path2D)p).moveTo(cx - 200.0, cy + 20.0);
                    ((Path2D)p).quadTo(cx, cy - 170.0, cx + 200.0, cy + 20.0);
                    ((Path2D)p).quadTo(cx, cy + 190.0, cx - 200.0, cy + 20.0);
                    p.closePath();
                    g.draw(p);
                    CardArt.width(g, 8.0);
                    g.draw(new Ellipse2D.Double(cx - 66.0, cy - 46.0, 132.0, 132.0));
                    CardArt.dot(g, cx, cy + 20.0, 30.0);
                    CardArt.width(g, 7.0);
                    for (int i = 0; i < 9; ++i) {
                        double a = Math.PI + Math.PI * (double)(i + 1) / 10.0;
                        g.draw(new Line2D.Double(cx + Math.cos(a) * 140.0, cy - 30.0 + Math.sin(a) * 110.0, cx + Math.cos(a) * 205.0, cy - 30.0 + Math.sin(a) * 170.0));
                    }
                    continue block7;
                }
                case 4: {
                    CardArt.width(g, 10.0);
                    double l = cx - 72.0;
                    double r = cx + 72.0;
                    double top = cy - 120.0;
                    double bottom = cy + 190.0;
                    Path2D.Double p = new Path2D.Double();
                    ((Path2D)p).moveTo(l - 12.0, bottom);
                    ((Path2D)p).lineTo(l, top);
                    double step = (r - l) / 5.0;
                    ((Path2D)p).lineTo(l, top - 40.0);
                    for (int i = 0; i < 5; ++i) {
                        double x0 = l + (double)i * step;
                        ((Path2D)p).lineTo(x0 + step, i % 2 == 0 ? top - 40.0 : top);
                        if (i >= 4) continue;
                        ((Path2D)p).lineTo(x0 + step, i % 2 == 0 ? top : top - 40.0);
                    }
                    ((Path2D)p).lineTo(r, top);
                    ((Path2D)p).lineTo(r + 12.0, bottom);
                    g.draw(p);
                    g.draw(new Line2D.Double(l - 40.0, bottom, r + 40.0, bottom));
                    CardArt.width(g, 7.0);
                    g.draw(new Arc2D.Double(cx - 28.0, bottom - 100.0, 56.0, 70.0, 0.0, 180.0, 0));
                    g.draw(new Line2D.Double(cx - 28.0, bottom - 65.0, cx - 28.0, bottom));
                    g.draw(new Line2D.Double(cx + 28.0, bottom - 65.0, cx + 28.0, bottom));
                    g.draw(new Line2D.Double(cx - 30.0, cy - 50.0, cx - 30.0, cy - 10.0));
                    g.draw(new Line2D.Double(cx + 30.0, cy - 50.0, cx + 30.0, cy - 10.0));
                    CardArt.width(g, 9.0);
                    Path2D.Double bolt = new Path2D.Double();
                    ((Path2D)bolt).moveTo(cx - 210.0, cy - 220.0);
                    ((Path2D)bolt).lineTo(cx - 120.0, cy - 150.0);
                    ((Path2D)bolt).lineTo(cx - 150.0, cy - 140.0);
                    ((Path2D)bolt).lineTo(cx - 60.0, cy - 170.0);
                    g.draw(bolt);
                    continue block7;
                }
                default: {
                    int i;
                    CardArt.width(g, 12.0);
                    g.draw(new Ellipse2D.Double(cx - 195.0, cy - 195.0, 390.0, 390.0));
                    CardArt.width(g, 5.0);
                    g.draw(new Ellipse2D.Double(cx - 152.0, cy - 152.0, 304.0, 304.0));
                    CardArt.width(g, 9.0);
                    g.draw(new Ellipse2D.Double(cx - 36.0, cy - 36.0, 72.0, 72.0));
                    for (i = 0; i < 8; ++i) {
                        double a = (double)i * Math.PI / 4.0;
                        CardArt.width(g, 8.0);
                        g.draw(new Line2D.Double(cx + Math.cos(a) * 36.0, cy + Math.sin(a) * 36.0, cx + Math.cos(a) * 152.0, cy + Math.sin(a) * 152.0));
                        CardArt.width(g, 5.0);
                        double b = a + 0.39269908169872414;
                        CardArt.diamond(g, cx + Math.cos(b) * 174.0, cy + Math.sin(b) * 174.0, 12.0, 12.0);
                    }
                }
            }
        }
        g.dispose();
        return CardArt.pixels(img);
    }

    private static void dot(Graphics2D g, double x, double y, double r) {
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2.0, r * 2.0));
    }

    private static void star(Graphics2D g, double cx, double cy, int points, double outer, double inner, double turn) {
        GeneralPath p = new GeneralPath();
        for (int i = 0; i < points * 2; ++i) {
            double a = -1.5707963267948966 + ((double)i + turn * 2.0) * Math.PI / (double)points;
            double r = (i & 1) == 0 ? outer : inner;
            double x = cx + Math.cos(a) * r;
            double y = cy + Math.sin(a) * r;
            if (i == 0) {
                p.moveTo(x, y);
                continue;
            }
            p.lineTo(x, y);
        }
        p.closePath();
        g.draw(p);
    }

    private static void crescent(Graphics2D g, double cx, double cy, double r, double bite) {
        Area moon = new Area(new Ellipse2D.Double(cx - r, cy - r, r * 2.0, r * 2.0));
        double off = r * bite;
        moon.subtract(new Area(new Ellipse2D.Double(cx - r + off, cy - r - off * 0.4, r * 2.0, r * 2.0)));
        g.draw(moon);
    }

    private static void diamond(Graphics2D g, double cx, double cy, double rx, double ry) {
        GeneralPath p = new GeneralPath();
        p.moveTo(cx, cy - ry);
        p.lineTo(cx + rx, cy);
        p.lineTo(cx, cy + ry);
        p.lineTo(cx - rx, cy);
        p.closePath();
        g.draw(p);
    }

    private static void leaf(Graphics2D g, double x, double y, double a, double len, double wid) {
        double ca = Math.cos(a);
        double sa = Math.sin(a);
        double nx = -sa;
        double ny = ca;
        double tx = x + ca * len;
        double ty = y + sa * len;
        Path2D.Double p = new Path2D.Double();
        ((Path2D)p).moveTo(x, y);
        ((Path2D)p).quadTo(x + ca * len * 0.5 + nx * wid, y + sa * len * 0.5 + ny * wid, tx, ty);
        ((Path2D)p).quadTo(x + ca * len * 0.5 - nx * wid, y + sa * len * 0.5 - ny * wid, x, y);
        g.draw(p);
        g.draw(new Line2D.Double(x, y, x + ca * len * 0.8, y + sa * len * 0.8));
    }

    private static void rosette(Graphics2D g, double cx, double cy, double r, int n) {
        CardArt.width(g, 3.0);
        for (int i = 0; i < n; ++i) {
            double a = -1.5707963267948966 + (double)i * Math.PI * 2.0 / (double)n;
            CardArt.leaf(g, cx, cy, a, r, r * 0.42);
        }
        CardArt.dot(g, cx, cy, r * 0.16);
    }

    private static void petals(Graphics2D g, double cx, double cy, int n, double from, double to, double wid) {
        for (int i = 0; i < n; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)n;
            CardArt.leaf(g, cx + Math.cos(a) * from, cy + Math.sin(a) * from, a, to - from, wid);
        }
    }

    private static void vine(Graphics2D g, double x0, double y0, double x1, double y1, int side) {
        double w;
        double t;
        int i;
        double dx = x1 - x0;
        double dy = y1 - y0;
        double len = Math.sqrt(dx * dx + dy * dy);
        double ux = dx / len;
        double uy = dy / len;
        double nx = -uy * (double)side;
        double ny = ux * (double)side;
        int waves = (int)Math.max(2L, Math.round(len / 160.0));
        Path2D.Double p = new Path2D.Double();
        ((Path2D)p).moveTo(x0, y0);
        int steps = waves * 16;
        for (i = 1; i <= steps; ++i) {
            t = (double)i / (double)steps;
            w = Math.sin(t * Math.PI * 2.0 * (double)waves) * 14.0;
            ((Path2D)p).lineTo(x0 + dx * t + nx * w, y0 + dy * t + ny * w);
        }
        g.draw(p);
        for (i = 0; i < waves * 2; ++i) {
            t = ((double)i + 0.5) / ((double)waves * 2.0);
            w = Math.sin(t * Math.PI * 2.0 * (double)waves) * 14.0;
            double bx = x0 + dx * t + nx * w;
            double by = y0 + dy * t + ny * w;
            double s = (i & 1) == 0 ? 1.0 : -1.0;
            CardArt.leaf(g, bx, by, Math.atan2(uy + ny * s * 1.4, ux + nx * s * 1.4), 34.0, 12.0);
        }
    }

    static int[][] mipmaps(int[] px, int w, int h) {
        int levels = 1;
        for (int m = Math.max(w, h); m > 1; m >>= 1) {
            ++levels;
        }
        int[][] out = new int[levels][];
        out[0] = px;
        int lw = w;
        int lh = h;
        for (int l = 1; l < levels; ++l) {
            int nw = Math.max(1, lw / 2);
            int nh = Math.max(1, lh / 2);
            int[] src = out[l - 1];
            int[] dst = new int[nw * nh];
            for (int y = 0; y < nh; ++y) {
                for (int x = 0; x < nw; ++x) {
                    long a = 0L;
                    long r = 0L;
                    long gg = 0L;
                    long b = 0L;
                    int n = 0;
                    for (int k = 0; k < 4; ++k) {
                        int sx = Math.min(lw - 1, x * 2 + (k & 1));
                        int sy = Math.min(lh - 1, y * 2 + (k >> 1));
                        int c = src[sy * lw + sx];
                        int ca = c >>> 24;
                        a += (long)ca;
                        r += (long)((c >> 16 & 0xFF) * ca);
                        gg += (long)((c >> 8 & 0xFF) * ca);
                        b += (long)((c & 0xFF) * ca);
                        ++n;
                    }
                    int aa = (int)((a + (long)(n / 2)) / (long)n);
                    int rr = a == 0L ? 255 : (int)(r / a);
                    int g2 = a == 0L ? 255 : (int)(gg / a);
                    int bb = a == 0L ? 255 : (int)(b / a);
                    dst[y * nw + x] = aa << 24 | rr << 16 | g2 << 8 | bb;
                }
            }
            out[l] = dst;
            lw = nw;
            lh = nh;
        }
        return out;
    }

    private static int upload(int[][] levels, int w, int h) {
        int id = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)id);
        GL11.glTexParameteri((int)3553, (int)33085, (int)(levels.length - 1));
        GL11.glTexParameteri((int)3553, (int)10241, (int)9987);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        int lw = w;
        int lh = h;
        for (int l = 0; l < levels.length; ++l) {
            IntBuffer buffer = BufferUtils.createIntBuffer((int)(lw * lh));
            buffer.put(levels[l], 0, lw * lh);
            buffer.flip();
            GL11.glTexImage2D((int)3553, (int)l, (int)32856, (int)lw, (int)lh, (int)0, (int)32993, (int)33639, (IntBuffer)buffer);
            lw = Math.max(1, lw / 2);
            lh = Math.max(1, lh / 2);
        }
        return id;
    }
}


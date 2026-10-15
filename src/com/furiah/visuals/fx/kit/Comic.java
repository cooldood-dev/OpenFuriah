/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.fx.kit;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Halftone;
import com.furiah.visuals.fx.kit.KitTextures;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.minecraft.client.Minecraft;

public final class Comic {
    public static final int SPIKY = 0;
    public static final int CLOUD = 1;
    public static final int ROUND = 2;
    public static final int VARIANTS = 4;
    public static final int PUFFS = 4;
    private static final int CELL = 256;
    private static final float STROKE = 0.035f;
    private static final KitTextures.Painted BALLOONS = new KitTextures.Painted("comic balloons", Comic::paintBalloons);
    private static final KitTextures.Painted PUFF_SHEET = new KitTextures.Painted("comic puffs", Comic::paintPuffs);
    private static final float[] UV = new float[4];
    public static final String[] BUILT_IN = new String[]{"POW!", "BAM!", "WHAM!", "SMACK!", "BONK!", "KAPOW!", "KRAK!", "K.O.!", "THUD!", "WHUMP!", "BOOM!", "HOP!"};
    private static final Map<String, Word> WORDS = new HashMap<String, Word>();
    private static ExecutorService painter;
    private static long uploadFrame;

    private Comic() {
    }

    public static int balloonFill() {
        return BALLOONS.texture(0);
    }

    public static int balloonShade() {
        return BALLOONS.texture(1);
    }

    public static int balloonOutline() {
        return BALLOONS.texture(2);
    }

    static void warmUpTextures() {
        BALLOONS.warm();
        PUFF_SHEET.warm();
    }

    public static float[] balloonCell(int shape, int variant, float[] out) {
        int v = Math.floorMod(variant, 4);
        out[0] = (float)v / 4.0f;
        out[2] = (float)(v + 1) / 4.0f;
        out[1] = (float)shape / 3.0f;
        out[3] = (float)(shape + 1) / 3.0f;
        return out;
    }

    public static void balloon(int shape, int variant, double x, double y, double z, double rx, double ry, double rz, double ux, double uy, double uz, double w, double h, double turn, int fill, int dots, boolean halftone, int outline, float outlineWidth) {
        Comic.balloonCell(shape, variant, UV);
        Comic.fill(halftone, Comic.balloonShade(), Comic.balloonFill(), UV[0], UV[1], UV[2], UV[3], x, y, z, rx, ry, rz, ux, uy, uz, w, h, turn, fill, dots);
        Comic.outline(Comic.balloonOutline(), UV[0], UV[1], UV[2], UV[3], x, y, z, rx, ry, rz, ux, uy, uz, w, h, turn, outline, outlineWidth);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void fill(boolean halftone, int shadeTex, int printedTex, float u0, float v0, float u1, float v1, double x, double y, double z, double rx, double ry, double rz, double ux, double uy, double uz, double w, double h, double turn, int fill, int dots) {
        if (Halftone.usable()) {
            Vfx.flush();
            float period = Math.max(3.0f, (float)Minecraft.func_71410_x().field_71440_d / 180.0f);
            Halftone.begin(period, halftone ? dots : 0, 1.0f);
            try {
                Comic.quad(shadeTex, u0, v0, u1, v1, x, y, z, rx, ry, rz, ux, uy, uz, w, h, turn, fill);
                Vfx.flush();
            }
            finally {
                Halftone.end();
            }
        } else {
            Comic.quad(halftone ? printedTex : shadeTex, u0, v0, u1, v1, x, y, z, rx, ry, rz, ux, uy, uz, w, h, turn, fill);
        }
    }

    private static void outline(int tex, float u0, float v0, float u1, float v1, double x, double y, double z, double rx, double ry, double rz, double ux, double uy, double uz, double w, double h, double turn, int color, float width) {
        if ((width = Math.max(0.5f, Math.min(2.0f, width))) < 1.0f) {
            int a = Math.round((float)(color >>> 24) * (0.55f + 0.45f * (width - 0.5f) / 0.5f));
            Comic.quad(tex, u0, v0, u1, v1, x, y, z, rx, ry, rz, ux, uy, uz, w, h, turn, a << 24 | color & 0xFFFFFF);
            return;
        }
        Comic.quad(tex, u0, v0, u1, v1, x, y, z, rx, ry, rz, ux, uy, uz, w, h, turn, color);
        if (width > 1.05f) {
            double extra = (double)((width - 1.0f) * 0.035f) * 0.5 * Math.max(w, h);
            for (int k = 0; k < 8; ++k) {
                double a = Math.PI * 2 * (double)k / 8.0;
                double ox = (rx * Math.cos(a) + ux * Math.sin(a)) * extra;
                double oy = (ry * Math.cos(a) + uy * Math.sin(a)) * extra;
                double oz = (rz * Math.cos(a) + uz * Math.sin(a)) * extra;
                Comic.quad(tex, u0, v0, u1, v1, x + ox, y + oy, z + oz, rx, ry, rz, ux, uy, uz, w, h, turn, color);
            }
        }
    }

    private static KitTextures.Image[] paintBalloons() {
        int w = 1024;
        int h = 768;
        BufferedImage fill = new BufferedImage(w, h, 2);
        BufferedImage line = new BufferedImage(w, h, 2);
        Graphics2D gf = fill.createGraphics();
        Graphics2D gl = line.createGraphics();
        Comic.smooth(gf);
        Comic.smooth(gl);
        gf.setColor(Color.WHITE);
        gl.setColor(Color.WHITE);
        gl.setStroke(new BasicStroke(8.96f, 1, 1));
        for (int shape = 0; shape < 3; ++shape) {
            for (int v = 0; v < 4; ++v) {
                Shape s = Comic.balloon(shape, v, (double)(v * 256) + 128.0, (double)(shape * 256) + 128.0, 102.4);
                gf.fill(s);
                gl.draw(s);
            }
        }
        gf.dispose();
        gl.dispose();
        int[] f = fill.getRGB(0, 0, w, h, null, 0, w);
        byte[] printed = new byte[w * h * 2];
        byte[] shade = new byte[w * h * 2];
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                int i = y * w + x;
                int a = f[i] >>> 24;
                double lx = (double)(x % 256) / 256.0 - 0.5;
                double ly = (double)(y % 256) / 256.0 - 0.5;
                double s = Math.max(0.0, Math.min(1.0, (lx + ly) * 1.4 + 0.15));
                double dot = Comic.halftone(x, y, 9.0, s * 0.75);
                printed[i * 2] = (byte)Math.round(255.0 - dot * 95.0);
                printed[i * 2 + 1] = (byte)a;
                shade[i * 2] = (byte)Math.round(255.0 - s * 0.75 * 255.0);
                shade[i * 2 + 1] = (byte)a;
            }
        }
        return new KitTextures.Image[]{KitTextures.Image.la(printed, w, h, false), KitTextures.Image.la(shade, w, h, false), KitTextures.Image.la(Comic.mask(line, w, h), w, h, false)};
    }

    private static double halftone(int x, int y, double period, double amount) {
        double u = (double)(x + y) / Math.sqrt(2.0) / period;
        double v = (double)(x - y) / Math.sqrt(2.0) / period;
        double du = u - Math.floor(u) - 0.5;
        double dv = v - Math.floor(v) - 0.5;
        double d = Math.sqrt(du * du + dv * dv);
        double r = Math.sqrt(Math.max(0.0, amount)) * 0.62;
        return Math.max(0.0, Math.min(1.0, (r - d) * period + 0.5));
    }

    private static Shape balloon(int shape, int seed, double cx, double cy, double r) {
        Random rnd = new Random(2827 + seed * 131 + shape * 7);
        if (shape == 2) {
            Path2D.Double p = new Path2D.Double();
            int n = 48;
            double sq = 0.85 + 0.1 * rnd.nextDouble();
            for (int i = 0; i <= n; ++i) {
                double a = Math.PI * 2 * (double)i / (double)n;
                double rr = r * (1.0 + 0.03 * Math.sin(a * 3.0 + (double)seed));
                double x = cx + Math.cos(a) * rr;
                double y = cy + Math.sin(a) * rr * sq;
                if (i == 0) {
                    ((Path2D)p).moveTo(x, y);
                    continue;
                }
                ((Path2D)p).lineTo(x, y);
            }
            p.closePath();
            return p;
        }
        if (shape == 1) {
            Area a = new Area();
            int bumps = 8 + rnd.nextInt(3);
            for (int i = 0; i < bumps; ++i) {
                double ang = Math.PI * 2 * (double)i / (double)bumps + rnd.nextDouble() * 0.2;
                double br = r * (0.36 + 0.1 * rnd.nextDouble());
                double d = r - br * 0.8;
                a.add(new Area(new Ellipse2D.Double(cx + Math.cos(ang) * d - br, cy + Math.sin(ang) * d * 0.85 - br, br * 2.0, br * 2.0)));
            }
            a.add(new Area(new Ellipse2D.Double(cx - r * 0.72, cy - r * 0.62, r * 1.44, r * 1.24)));
            return a;
        }
        Path2D.Double p = new Path2D.Double();
        int spikes = 12 + rnd.nextInt(5);
        for (int i = 0; i < spikes * 2; ++i) {
            double ang = Math.PI * (double)i / (double)spikes + (rnd.nextDouble() - 0.5) * 0.12;
            double rr = (i & 1) == 0 ? r * (0.86 + 0.18 * rnd.nextDouble()) : r * (0.55 + 0.1 * rnd.nextDouble());
            double x = cx + Math.cos(ang) * rr;
            double y = cy + Math.sin(ang) * rr;
            if (i == 0) {
                ((Path2D)p).moveTo(x, y);
                continue;
            }
            ((Path2D)p).lineTo(x, y);
        }
        p.closePath();
        return p;
    }

    public static int puffFill() {
        return PUFF_SHEET.texture(0);
    }

    public static int puffOutline() {
        return PUFF_SHEET.texture(1);
    }

    public static void puff(int k, double x, double y, double z, double rx, double ry, double rz, double ux, double uy, double uz, double w, double h, double turn, int fill, int outline, float outlineWidth) {
        int c = Math.floorMod(k, 4);
        float u0 = (float)c / 4.0f;
        float u1 = (float)(c + 1) / 4.0f;
        Comic.quad(Comic.puffFill(), u0, 0.0f, u1, 1.0f, x, y, z, rx, ry, rz, ux, uy, uz, w, h, turn, fill);
        Comic.outline(Comic.puffOutline(), u0, 0.0f, u1, 1.0f, x, y, z, rx, ry, rz, ux, uy, uz, w, h, turn, outline, outlineWidth);
    }

    private static KitTextures.Image[] paintPuffs() {
        int w = 1024;
        int h = 256;
        BufferedImage fill = new BufferedImage(w, h, 2);
        BufferedImage line = new BufferedImage(w, h, 2);
        Graphics2D gf = fill.createGraphics();
        Graphics2D gl = line.createGraphics();
        Comic.smooth(gf);
        Comic.smooth(gl);
        gf.setColor(Color.WHITE);
        gl.setColor(Color.WHITE);
        gl.setStroke(new BasicStroke(10.304f, 1, 1));
        Rectangle2D[] bounds = new Rectangle2D[4];
        for (int k = 0; k < 4; ++k) {
            Random rnd = new Random(159 + k * 17);
            Area a = new Area();
            double cx = (double)(k * 256) + 128.0;
            double cy = 140.8;
            int n = 3 + rnd.nextInt(3);
            for (int i = 0; i < n; ++i) {
                double ang = Math.PI * (0.9 + 1.2 * (double)i / (double)Math.max(1, n - 1));
                double br = 256.0 * (0.17 + 0.07 * rnd.nextDouble());
                double d = 33.28;
                a.add(new Area(new Ellipse2D.Double(cx + Math.cos(ang) * d - br, cy + Math.sin(ang) * d - br, br * 2.0, br * 2.0)));
            }
            a.add(new Area(new Ellipse2D.Double(cx - 76.8, cy - 30.72, 153.6, 76.8)));
            bounds[k] = a.getBounds2D();
            gf.fill(a);
            gl.draw(a);
        }
        gf.dispose();
        gl.dispose();
        int[] f = fill.getRGB(0, 0, w, h, null, 0, w);
        byte[] la = new byte[w * h * 2];
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                double wave;
                int i = y * w + x;
                int k = x / 256;
                double t = ((double)y - bounds[k].getMinY()) / Math.max(1.0, bounds[k].getHeight());
                la[i * 2] = (byte)(t > 0.68 + (wave = 0.04 * Math.sin((double)(x % 256) / 256.0 * 9.0 + (double)k)) ? 200 : 255);
                la[i * 2 + 1] = (byte)(f[i] >>> 24);
            }
        }
        return new KitTextures.Image[]{KitTextures.Image.la(la, w, h, false), KitTextures.Image.la(Comic.mask(line, w, h), w, h, false)};
    }

    public static void warmUp() {
        Ui.ensureFonts();
        for (String w : BUILT_IN) {
            Comic.word(w);
        }
    }

    public static Word word(String text) {
        long frame;
        String key = text == null ? "" : text.trim();
        Word w = WORDS.get(key);
        if (w == null) {
            Ui.ensureFonts();
            final Word made = new Word(key);
            final Font font = Ui.bold.awt(220.0f);
            WORDS.put(key, made);
            Comic.painter().execute(new Runnable(){

                @Override
                public void run() {
                    try {
                        Comic.paint(made, font);
                    }
                    catch (LinkageError | RuntimeException e) {
                        made.failed = true;
                        FuriahsVisuals.LOG.warn("A comic word could not be drawn ({})", new Object[]{made.text, e});
                    }
                }
            });
            return made;
        }
        if (w.fillTexture == 0 && w.fillChain != null && (frame = FxFrame.currentFrame()) != uploadFrame) {
            uploadFrame = frame;
            w.fillTexture = Textures.uploadLAChain(w.fillChain, w.width, w.height, false);
            w.lineTexture = Textures.uploadLAChain(w.lineChain, w.width, w.height, false);
            w.fillChain = null;
            w.lineChain = null;
        }
        return w;
    }

    public static void lettering(Word w, double x, double y, double z, double rx, double ry, double rz, double ux, double uy, double uz, double height, double turn, int fill, int outline, float outlineWidth) {
        if (w == null || !w.ready()) {
            return;
        }
        double width = height * (double)w.aspect;
        Comic.outline(w.lineTexture, 0.0f, 0.0f, 1.0f, 1.0f, x, y, z, rx, ry, rz, ux, uy, uz, width, height, turn, outline, outlineWidth);
        Comic.quad(w.fillTexture, 0.0f, 0.0f, 1.0f, 1.0f, x, y, z, rx, ry, rz, ux, uy, uz, width, height, turn, fill);
    }

    private static void paint(Word w, Font font) {
        FontRenderContext frc = new FontRenderContext(null, true, true);
        GlyphVector gv = font.createGlyphVector(frc, w.text.isEmpty() ? " " : w.text);
        Shape glyphs = gv.getOutline();
        Rectangle2D b = glyphs.getBounds2D();
        double stroke = 34.0;
        double shadow = 22.0;
        double pad = stroke + shadow + 12.0;
        int width = Math.max(1024, (int)Math.ceil(b.getWidth() + pad * 2.0));
        int height = (int)Math.ceil(b.getHeight() + pad * 2.0);
        double scale = 1.0;
        if (width > 2048) {
            scale = 2048.0 / (double)width;
            width = 2048;
            height = (int)Math.ceil((double)height * scale);
        }
        AffineTransform at = new AffineTransform();
        at.scale(scale, scale);
        at.translate(((double)width / scale - b.getWidth()) / 2.0 - b.getX(), ((double)height / scale - b.getHeight()) / 2.0 - b.getY());
        Shape placed = at.createTransformedShape(glyphs);
        BufferedImage fill = new BufferedImage(width, height, 2);
        BufferedImage line = new BufferedImage(width, height, 2);
        Graphics2D gf = fill.createGraphics();
        Graphics2D gl = line.createGraphics();
        Comic.smooth(gf);
        Comic.smooth(gl);
        gl.setColor(Color.WHITE);
        BasicStroke heavy = new BasicStroke((float)(stroke * scale), 1, 1);
        Shape shadowShape = AffineTransform.getTranslateInstance(shadow * scale, shadow * scale).createTransformedShape(placed);
        gl.fill(heavy.createStrokedShape(shadowShape));
        gl.fill(shadowShape);
        gl.fill(heavy.createStrokedShape(placed));
        gl.fill(placed);
        gf.setColor(Color.WHITE);
        gf.fill(placed);
        gf.dispose();
        gl.dispose();
        w.width = width;
        w.height = height;
        w.aspect = (float)width / (float)height;
        w.lineChain = Textures.laMipChain(Comic.mask(line, width, height), width, height);
        w.fillChain = Textures.laMipChain(Comic.mask(fill, width, height), width, height);
    }

    private static ExecutorService painter() {
        if (painter == null) {
            painter = Executors.newSingleThreadExecutor(new ThreadFactory(){

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "Furiah's Visuals comic words");
                    t.setDaemon(true);
                    t.setPriority(2);
                    return t;
                }
            });
        }
        return painter;
    }

    public static String stateForTest() {
        int painted = 0;
        int uploaded = 0;
        int failed = 0;
        for (Word w : WORDS.values()) {
            if (w.ready()) {
                ++uploaded;
            } else if (w.fillChain != null) {
                ++painted;
            }
            if (!w.failed) continue;
            ++failed;
        }
        return WORDS.size() + " words: " + uploaded + " uploaded, " + painted + " painted and waiting, " + failed + " failed";
    }

    public static void quad(int tex, float u0, float v0, float u1, float v1, double x, double y, double z, double rx, double ry, double rz, double ux, double uy, double uz, double w, double h, double turn, int color) {
        if (color >>> 24 == 0) {
            return;
        }
        double ct = Math.cos(turn);
        double st = Math.sin(turn);
        double ax = (rx * ct + ux * st) * w * 0.5;
        double ay = (ry * ct + uy * st) * w * 0.5;
        double az = (rz * ct + uz * st) * w * 0.5;
        double bx = (ux * ct - rx * st) * h * 0.5;
        double by = (uy * ct - ry * st) * h * 0.5;
        double bz = (uz * ct - rz * st) * h * 0.5;
        Vfx.quadUV(tex, x - ax - bx, y - ay - by, z - az - bz, u0, v1, color, x + ax - bx, y + ay - by, z + az - bz, u1, v1, color, x + ax + bx, y + ay + by, z + az + bz, u1, v0, color, x - ax + bx, y - ay + by, z - az + bz, u0, v0, color);
    }

    public static void actionLines(double x, double y, double z, double rx, double ry, double rz, double ux, double uy, double uz, double inner, double outer, int count, int seed, double width, int color) {
        if (color >>> 24 == 0) {
            return;
        }
        for (int i = 0; i < count; ++i) {
            double a = Math.PI * 2 * ((double)i + 0.5 * (double)Comic.hash(seed, i)) / (double)count;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double r0 = inner * (0.9 + 0.25 * (double)Comic.hash(seed, i + 50));
            double r1 = outer * (0.75 + 0.3 * (double)Comic.hash(seed, i + 90));
            double dx = rx * ca + ux * sa;
            double dy = ry * ca + uy * sa;
            double dz = rz * ca + uz * sa;
            double w = width * (0.6 + 0.6 * (double)Comic.hash(seed, i + 130));
            for (int k = 0; k < 3; ++k) {
                double r = r0 + (r1 - r0) * (double)k / 2.0;
                Vfx.X[k] = x + dx * r;
                Vfx.Y[k] = y + dy * r;
                Vfx.Z[k] = z + dz * r;
                Vfx.W[k] = (float)(w * (k == 0 ? 0.05 : (k == 1 ? 0.6 : 1.0)));
                Vfx.C[k] = color;
            }
            Vfx.ribbon(Textures.LINE_CORE, 3, false);
        }
    }

    private static float hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (float)(h >>> 8) / 1.6777216E7f;
    }

    private static byte[] mask(BufferedImage img, int w, int h) {
        int[] px = img.getRGB(0, 0, w, h, null, 0, w);
        byte[] la = new byte[w * h * 2];
        for (int i = 0; i < px.length; ++i) {
            la[i * 2] = -1;
            la[i * 2 + 1] = (byte)(px[i] >>> 24);
        }
        return la;
    }

    private static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    static {
        uploadFrame = -1L;
    }

    public static final class Word {
        final String text;
        volatile byte[][] fillChain;
        volatile byte[][] lineChain;
        volatile boolean failed;
        int width;
        int height;
        int fillTexture;
        int lineTexture;
        public volatile float aspect = 3.0f;

        Word(String text) {
            this.text = text;
        }

        public boolean ready() {
            return this.fillTexture != 0;
        }

        public boolean failed() {
            return this.failed;
        }
    }
}


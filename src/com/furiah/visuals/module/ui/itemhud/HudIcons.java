/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.ui.itemhud;

import com.furiah.visuals.core.FuriahsVisuals;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.lwjgl.opengl.GL11;

final class HudIcons {
    static final float GLOW = 1.6f;
    private static final int COLUMNS = Icon.values().length;
    private static final int ROWS = Layer.values().length;
    private static DynamicTexture texture;
    private static int builtPx;
    private static int builtPad;
    private static int wantedPx;
    private static volatile int[] pending;
    private static volatile int pendingPx;
    private static volatile int pendingW;
    private static volatile int pendingH;
    private static int atlasW;
    private static int atlasH;
    private static ExecutorService worker;

    private HudIcons() {
    }

    static int pad(int px) {
        return 2 + (int)Math.ceil((float)px * 1.6f / 9.0f);
    }

    static boolean ready(int px) {
        px = Math.max(9, Math.min(160, px));
        int[] made = pending;
        if (made != null && pendingPx == px) {
            HudIcons.upload(made, pendingW, pendingH, px);
            pending = null;
        }
        if (texture != null && builtPx == px) {
            return true;
        }
        if (wantedPx != px) {
            wantedPx = px;
            final int size = px;
            HudIcons.worker().execute(new Runnable(){

                @Override
                public void run() {
                    HudIcons.build(size);
                }
            });
        }
        return texture != null;
    }

    private static ExecutorService worker() {
        if (worker == null) {
            worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "Furiah's Visuals HUD icons");
                    t.setDaemon(true);
                    return t;
                }
            });
        }
        return worker;
    }

    static int texture() {
        return texture.func_110552_b();
    }

    static boolean hasDetail(Icon icon) {
        return icon == Icon.FOOD_DRUMSTICK || icon == Icon.ARMOR_CHEST;
    }

    static void quad(WorldRenderer wr, Icon icon, Layer layer, float x, float y, float size, float from, float to, int top, int bottom) {
        int cell = builtPx + builtPad * 2;
        float m = layer == Layer.GLOW ? 1.6f : 0.0f;
        float l = from <= 0.0f ? -m : 9.0f * from;
        float r = to >= 1.0f ? 9.0f + m : 9.0f * to;
        float pu = (float)builtPx / 9.0f;
        float sc = size / 9.0f;
        float ox = icon.ordinal() * cell + builtPad;
        float oy = layer.ordinal() * cell + builtPad;
        float u0 = (ox + l * pu) / (float)atlasW;
        float u1 = (ox + r * pu) / (float)atlasW;
        float v0 = (oy - m * pu) / (float)atlasH;
        float v1 = (oy + (9.0f + m) * pu) / (float)atlasH;
        float x0 = x + l * sc;
        float x1 = x + r * sc;
        float y0 = y - m * sc;
        float y1 = y + (9.0f + m) * sc;
        int tr = top >> 16 & 0xFF;
        int tg = top >> 8 & 0xFF;
        int tb = top & 0xFF;
        int ta = top >>> 24;
        int br = bottom >> 16 & 0xFF;
        int bg = bottom >> 8 & 0xFF;
        int bb = bottom & 0xFF;
        int ba = bottom >>> 24;
        wr.func_181662_b((double)x0, (double)y1, 0.0).func_181673_a((double)u0, (double)v1).func_181669_b(br, bg, bb, ba).func_181675_d();
        wr.func_181662_b((double)x1, (double)y1, 0.0).func_181673_a((double)u1, (double)v1).func_181669_b(br, bg, bb, ba).func_181675_d();
        wr.func_181662_b((double)x1, (double)y0, 0.0).func_181673_a((double)u1, (double)v0).func_181669_b(tr, tg, tb, ta).func_181675_d();
        wr.func_181662_b((double)x0, (double)y0, 0.0).func_181673_a((double)u0, (double)v0).func_181669_b(tr, tg, tb, ta).func_181675_d();
    }

    static void quad(WorldRenderer wr, Icon icon, Layer layer, float x, float y, float size, float from, float to, int color) {
        HudIcons.quad(wr, icon, layer, x, y, size, from, to, color, color);
    }

    private static void upload(int[] argb, int w, int h, int px) {
        if (texture != null) {
            texture.func_147631_c();
        }
        DynamicTexture t = new DynamicTexture(w, h);
        System.arraycopy(argb, 0, t.func_110565_c(), 0, argb.length);
        t.func_110564_a();
        GlStateManager.func_179144_i((int)t.func_110552_b());
        GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        texture = t;
        builtPx = px;
        builtPad = HudIcons.pad(px);
        atlasW = w;
        atlasH = h;
    }

    private static BasicStroke round(float width) {
        return new BasicStroke(width, 1, 1);
    }

    private static Shape rounded(Shape sharp, float r) {
        Area a = new Area(sharp);
        a.add(new Area(HudIcons.round(r * 2.0f).createStrokedShape(sharp)));
        return a;
    }

    private static Path2D polygon(double ... xy) {
        Path2D.Double p = new Path2D.Double();
        ((Path2D)p).moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) {
            ((Path2D)p).lineTo(xy[i], xy[i + 1]);
        }
        p.closePath();
        return p;
    }

    private static Shape scaled(Shape s, double k, double cx, double cy) {
        AffineTransform t = new AffineTransform();
        t.translate(cx, cy);
        t.scale(k, k);
        t.translate(-cx, -cy);
        return t.createTransformedShape(s);
    }

    private static Shape meat() {
        return AffineTransform.getRotateInstance(0.7853981633974483, 3.5, 3.5).createTransformedShape(new Ellipse2D.Double(0.45, 1.15, 6.1, 4.7));
    }

    private static Shape bone() {
        Area a = new Area(new BasicStroke(1.4f, 0, 1).createStrokedShape(new Line2D.Double(5.0, 5.0, 6.85, 6.85)));
        a.add(new Area(new Ellipse2D.Double(6.5, 5.45, 1.7, 1.7)));
        a.add(new Area(new Ellipse2D.Double(5.45, 6.5, 1.7, 1.7)));
        return a;
    }

    static Shape shape(Icon icon) {
        switch (icon) {
            case HEART: {
                Path2D.Double p = new Path2D.Double();
                ((Path2D)p).moveTo(4.5, 8.25);
                ((Path2D)p).curveTo(3.2, 7.2, 0.55, 5.4, 0.55, 3.15);
                ((Path2D)p).curveTo(0.55, 1.65, 1.65, 0.75, 2.85, 0.75);
                ((Path2D)p).curveTo(3.65, 0.75, 4.2, 1.2, 4.5, 1.85);
                ((Path2D)p).curveTo(4.8, 1.2, 5.35, 0.75, 6.15, 0.75);
                ((Path2D)p).curveTo(7.35, 0.75, 8.45, 1.65, 8.45, 3.15);
                ((Path2D)p).curveTo(8.45, 5.4, 5.8, 7.2, 4.5, 8.25);
                p.closePath();
                return HudIcons.scaled(p, 0.9, 4.5, 4.5);
            }
            case HEART_SQUARE: {
                return new RoundRectangle2D.Double(1.1, 1.1, 6.8, 6.8, 3.2, 3.2);
            }
            case HEART_HEX: {
                Path2D.Double p = new Path2D.Double();
                for (int i = 0; i < 6; ++i) {
                    double a = Math.toRadians(90 + 60 * i);
                    double x = 4.5 + Math.cos(a) * 3.4;
                    double y = 4.5 - Math.sin(a) * 3.4;
                    if (i == 0) {
                        ((Path2D)p).moveTo(x, y);
                        continue;
                    }
                    ((Path2D)p).lineTo(x, y);
                }
                p.closePath();
                return HudIcons.rounded(p, 0.45f);
            }
            case HEART_CIRCLE: {
                return new Ellipse2D.Double(1.0, 1.0, 7.0, 7.0);
            }
            case FOOD_DRUMSTICK: {
                Area a = new Area(HudIcons.meat());
                a.add(new Area(HudIcons.bone()));
                return a;
            }
            case FOOD_BOLT: {
                return HudIcons.rounded(HudIcons.polygon(5.55, 0.85, 1.95, 5.0, 4.25, 5.0, 3.45, 8.15, 7.05, 3.85, 4.75, 3.85), 0.3f);
            }
            case FOOD_CIRCLE: {
                return new Ellipse2D.Double(1.0, 1.0, 7.0, 7.0);
            }
            case ARMOR_SHIELD: {
                Path2D.Double p = new Path2D.Double();
                ((Path2D)p).moveTo(4.5, 0.8);
                ((Path2D)p).curveTo(5.55, 1.4, 6.75, 1.7, 7.9, 1.75);
                ((Path2D)p).curveTo(7.9, 5.2, 6.5, 7.3, 4.5, 8.3);
                ((Path2D)p).curveTo(2.5, 7.3, 1.1, 5.2, 1.1, 1.75);
                ((Path2D)p).curveTo(2.25, 1.7, 3.45, 1.4, 4.5, 0.8);
                p.closePath();
                return p;
            }
            case ARMOR_CHEST: {
                Path2D.Double p = new Path2D.Double();
                ((Path2D)p).moveTo(3.15, 0.95);
                ((Path2D)p).curveTo(3.45, 2.25, 5.55, 2.25, 5.85, 0.95);
                ((Path2D)p).lineTo(7.3, 1.45);
                ((Path2D)p).curveTo(8.2, 1.75, 8.35, 2.85, 7.7, 3.45);
                ((Path2D)p).curveTo(6.95, 4.15, 6.75, 5.2, 6.8, 6.55);
                ((Path2D)p).lineTo(6.75, 7.5);
                ((Path2D)p).curveTo(5.6, 8.3, 3.4, 8.3, 2.25, 7.5);
                ((Path2D)p).lineTo(2.2, 6.55);
                ((Path2D)p).curveTo(2.25, 5.2, 2.05, 4.15, 1.3, 3.45);
                ((Path2D)p).curveTo(0.65, 2.85, 0.8, 1.75, 1.7, 1.45);
                p.closePath();
                return p;
            }
            case BUBBLE: {
                return new Ellipse2D.Double(1.3, 1.3, 6.4, 6.4);
            }
        }
        Area a = new Area();
        for (int i = 0; i < 4; ++i) {
            Arc2D.Double arc = new Arc2D.Double(1.1, 1.1, 6.8, 6.8, 20 + 90 * i, 50.0, 0);
            a.add(new Area(HudIcons.round(1.1f).createStrokedShape(arc)));
        }
        return a;
    }

    private static Shape spot(Icon icon, Shape s) {
        switch (icon) {
            case HEART: {
                return AffineTransform.getRotateInstance(Math.toRadians(-38.0), 2.75, 2.85).createTransformedShape(new Ellipse2D.Double(1.8, 2.3, 1.9, 1.1));
            }
            case FOOD_DRUMSTICK: {
                return AffineTransform.getRotateInstance(Math.toRadians(-45.0), 2.6, 2.6).createTransformedShape(new Ellipse2D.Double(1.5, 2.05, 2.2, 1.1));
            }
        }
        Rectangle2D b = s.getBounds2D();
        double w = b.getWidth() * 0.34;
        double h = b.getHeight() * 0.17;
        double cx = b.getX() + b.getWidth() * 0.34;
        double cy = b.getY() + b.getHeight() * 0.24;
        return new Ellipse2D.Double(cx - w / 2.0, cy - h / 2.0, w, h);
    }

    private static void build(int px) {
        try {
            int pad = HudIcons.pad(px);
            int cell = px + pad * 2;
            int w = cell * COLUMNS;
            int h = cell * ROWS;
            int[] argb = new int[w * h];
            for (Icon icon : Icon.values()) {
                for (Layer layer : Layer.values()) {
                    float[] m = HudIcons.mask(icon, layer, px);
                    int ox = icon.ordinal() * cell;
                    int oy = layer.ordinal() * cell;
                    for (int y = 0; y < cell; ++y) {
                        for (int x = 0; x < cell; ++x) {
                            int a = Math.round(Math.max(0.0f, Math.min(1.0f, m[y * cell + x])) * 255.0f);
                            argb[(oy + y) * w + ox + x] = a << 24 | 0xFFFFFF;
                        }
                    }
                }
            }
            pendingW = w;
            pendingH = h;
            pendingPx = px;
            pending = argb;
        }
        catch (Throwable t) {
            FuriahsVisuals.LOG.warn("UI: the HUD icons could not be drawn", t);
        }
    }

    static float[] mask(Icon icon, Layer layer, int px) {
        int pad = HudIcons.pad(px);
        int n = px + pad * 2;
        BufferedImage img = new BufferedImage(n, n, 2);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.translate(pad, pad);
        g.scale((double)px / 9.0, (double)px / 9.0);
        Shape s = HudIcons.shape(icon);
        HudIcons.draw(g, icon, s, layer);
        g.dispose();
        float[] a = new float[n * n];
        int[] row = img.getRGB(0, 0, n, n, null, 0, n);
        for (int i = 0; i < a.length; ++i) {
            a[i] = (float)(row[i] >>> 24) / 255.0f;
        }
        if (layer == Layer.GLOW && icon != Icon.BUBBLE_POP) {
            float[] blur = HudIcons.blur(a, n, 0.8f * (float)px / 9.0f);
            for (int i = 0; i < a.length; ++i) {
                a[i] = Math.min(1.0f, blur[i] * 1.6f) * (1.0f - a[i]);
            }
        }
        return a;
    }

    private static void draw(Graphics2D g, Icon icon, Shape s, Layer layer) {
        boolean bubble = icon == Icon.BUBBLE;
        boolean pop = icon == Icon.BUBBLE_POP;
        switch (layer) {
            case FILL: {
                if (bubble) {
                    g.setColor(new Color(255, 255, 255, 80));
                    g.fill(s);
                    g.setStroke(HudIcons.round(0.9f));
                    g.setColor(Color.WHITE);
                    g.draw(s);
                    break;
                }
                g.setColor(Color.WHITE);
                g.fill(s);
                break;
            }
            case GLOSS: {
                if (pop) break;
                if (bubble) {
                    g.setColor(new Color(255, 255, 255, 240));
                    g.fill(new Ellipse2D.Double(2.55, 2.45, 1.9, 1.3));
                    break;
                }
                Rectangle2D b = s.getBounds2D();
                Area inset = new Area(s);
                inset.subtract(new Area(HudIcons.round(1.3f).createStrokedShape(s)));
                g.clip(inset);
                g.setPaint(new GradientPaint(0.0f, (float)b.getY(), new Color(255, 255, 255, 150), 0.0f, (float)(b.getY() + b.getHeight() * 0.55), new Color(255, 255, 255, 0)));
                g.fill(b);
                g.setClip(null);
                Area spot = new Area(HudIcons.spot(icon, s));
                spot.intersect(new Area(s));
                g.setColor(Color.WHITE);
                g.fill(spot);
                break;
            }
            case RIM: {
                if (bubble || pop) break;
                Rectangle2D b = s.getBounds2D();
                g.clip(s);
                g.setStroke(HudIcons.round(1.0f));
                g.setPaint(new GradientPaint(0.0f, (float)b.getY(), new Color(255, 255, 255, 255), 0.0f, (float)(b.getY() + b.getHeight()), new Color(255, 255, 255, 70)));
                g.draw(s);
                break;
            }
            case DETAIL: {
                Shape detail = HudIcons.detailShape(icon);
                if (detail == null) break;
                g.setColor(Color.WHITE);
                g.fill(detail);
                break;
            }
            default: {
                if (pop) break;
                g.setColor(Color.WHITE);
                g.fill(s);
            }
        }
    }

    private static float[] blur(float[] a, int n, float sigma) {
        int i;
        float v;
        int x;
        int y;
        int i2;
        int r = (int)Math.ceil(sigma * 3.0f);
        float[] k = new float[r * 2 + 1];
        float sum = 0.0f;
        for (i2 = -r; i2 <= r; ++i2) {
            k[i2 + r] = (float)Math.exp((float)(-i2 * i2) / (2.0f * sigma * sigma));
            sum += k[i2 + r];
        }
        i2 = 0;
        while (i2 < k.length) {
            int n2 = i2++;
            k[n2] = k[n2] / sum;
        }
        float[] t = new float[n * n];
        float[] o = new float[n * n];
        for (y = 0; y < n; ++y) {
            for (x = 0; x < n; ++x) {
                v = 0.0f;
                for (i = -r; i <= r; ++i) {
                    int xx = x + i;
                    if (xx < 0 || xx >= n) continue;
                    v += a[y * n + xx] * k[i + r];
                }
                t[y * n + x] = v;
            }
        }
        for (y = 0; y < n; ++y) {
            for (x = 0; x < n; ++x) {
                v = 0.0f;
                for (i = -r; i <= r; ++i) {
                    int yy = y + i;
                    if (yy < 0 || yy >= n) continue;
                    v += t[yy * n + x] * k[i + r];
                }
                o[y * n + x] = v;
            }
        }
        return o;
    }

    static Shape detailShape(Icon icon) {
        if (icon == Icon.FOOD_DRUMSTICK) {
            Area bone = new Area(HudIcons.bone());
            bone.subtract(new Area(HudIcons.meat()));
            return bone;
        }
        if (icon == Icon.ARMOR_CHEST) {
            Area ridge = new Area(HudIcons.round(0.5f).createStrokedShape(new Line2D.Double(4.5, 2.6, 4.5, 7.7)));
            ridge.intersect(new Area(HudIcons.shape(icon)));
            return ridge;
        }
        return null;
    }

    static Shape spotShape(Icon icon) {
        Shape s = HudIcons.shape(icon);
        Area spot = new Area(HudIcons.spot(icon, s));
        spot.intersect(new Area(s));
        return spot;
    }

    static {
        builtPx = -1;
        wantedPx = -1;
        pendingPx = -1;
    }

    static enum Layer {
        FILL,
        GLOSS,
        RIM,
        GLOW,
        DETAIL;

    }

    static enum Icon {
        HEART,
        HEART_SQUARE,
        HEART_HEX,
        HEART_CIRCLE,
        FOOD_DRUMSTICK,
        FOOD_BOLT,
        FOOD_CIRCLE,
        ARMOR_SHIELD,
        ARMOR_CHEST,
        BUBBLE,
        BUBBLE_POP;

    }
}


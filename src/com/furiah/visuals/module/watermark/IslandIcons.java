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

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.module.watermark.SvgPath;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.IntBuffer;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class IslandIcons {
    static final String DISCORD_SVG = "/assets/furiahsvisuals/discord/Discord-Symbol-Blurple.svg";
    static final int DISCORD_WHITE = -1;
    static final int DISCORD_BLURPLE = -10983950;
    static final int CELL = 128;
    static final int COLS = 8;
    static final int ROWS = 10;
    private static final int W = 1024;
    private static final int H = 1280;
    private static int texture;
    private static boolean failed;

    private IslandIcons() {
    }

    public static int texture() {
        if (texture == 0 && !failed) {
            try {
                texture = IslandIcons.build();
            }
            catch (Throwable t) {
                failed = true;
                FuriahsVisuals.LOG.warn("WaterMark icons could not be made", t);
            }
        }
        return texture;
    }

    public static float u0(Icon icon) {
        return (float)(icon.ordinal() % 8 * 128) / 1024.0f;
    }

    public static float v0(Icon icon) {
        return (float)(icon.ordinal() / 8 * 128) / 1280.0f;
    }

    public static float du() {
        return 0.125f;
    }

    public static float dv() {
        return 0.1f;
    }

    public static void draw(Icon icon, float x, float y, float size, int color) {
        int tex = IslandIcons.texture();
        if (tex != 0) {
            Ui.image(tex, x, y, size, size, IslandIcons.u0(icon), IslandIcons.v0(icon), IslandIcons.u0(icon) + IslandIcons.du(), IslandIcons.v0(icon) + IslandIcons.dv(), color);
        }
    }

    public static void drawPlay(float cx, float cy, float size, int color) {
        int tex = IslandIcons.texture();
        if (tex != 0) {
            Ui.image(tex, cx - size / 2.0f, cy - size / 2.0f, size, size, IslandIcons.u0(Icon.PLAY), IslandIcons.v0(Icon.PLAY), IslandIcons.u0(Icon.PLAY) + IslandIcons.du(), IslandIcons.v0(Icon.PLAY) + IslandIcons.dv(), color);
        }
    }

    public static Map<Icon, BufferedImage> images() {
        BufferedImage all = IslandIcons.paint();
        EnumMap<Icon, BufferedImage> out = new EnumMap<Icon, BufferedImage>(Icon.class);
        for (Icon icon : Icon.values()) {
            out.put(icon, all.getSubimage(icon.ordinal() % 8 * 128, icon.ordinal() / 8 * 128, 128, 128));
        }
        return out;
    }

    static BufferedImage paint() {
        BufferedImage img = new BufferedImage(1024, 1280, 2);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(Color.WHITE);
        for (Icon icon : Icon.values()) {
            AffineTransform saved = g.getTransform();
            g.translate(icon.ordinal() % 8 * 128, icon.ordinal() / 8 * 128);
            g.setClip(0, 0, 128, 128);
            IslandIcons.draw(g, icon);
            g.setClip(null);
            g.setTransform(saved);
        }
        g.dispose();
        return img;
    }

    private static int build() {
        BufferedImage img = IslandIcons.paint();
        int levels = 5;
        int[][] data = new int[levels][];
        int[] alpha = new int[0x140000];
        int[] argb = img.getRGB(0, 0, 1024, 1280, null, 0, 1024);
        for (int i = 0; i < argb.length; ++i) {
            alpha[i] = argb[i] >>> 24;
        }
        int w = 1024;
        int h = 1280;
        for (int l = 0; l < levels; ++l) {
            int[] level = new int[w * h];
            for (int i = 0; i < level.length; ++i) {
                level[i] = alpha[i] << 24 | 0xFFFFFF;
            }
            data[l] = level;
            if (l + 1 >= levels) continue;
            int nw = w / 2;
            int nh = h / 2;
            int[] next = new int[nw * nh];
            for (int y = 0; y < nh; ++y) {
                for (int x = 0; x < nw; ++x) {
                    int i = y * 2 * w + x * 2;
                    next[y * nw + x] = (alpha[i] + alpha[i + 1] + alpha[i + w] + alpha[i + w + 1] + 2) / 4;
                }
            }
            alpha = next;
            w = nw;
            h = nh;
        }
        int id = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)id);
        GL11.glTexParameteri((int)3553, (int)33085, (int)(levels - 1));
        GL11.glTexParameteri((int)3553, (int)10241, (int)9987);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        w = 1024;
        h = 1280;
        for (int l = 0; l < levels; ++l) {
            IntBuffer buffer = BufferUtils.createIntBuffer((int)(w * h));
            buffer.put(data[l]).flip();
            GL11.glTexImage2D((int)3553, (int)l, (int)32856, (int)w, (int)h, (int)0, (int)32993, (int)33639, (IntBuffer)buffer);
            w /= 2;
            h /= 2;
        }
        return id;
    }

    private static BasicStroke stroke(float width) {
        return new BasicStroke(width, 1, 1);
    }

    private static void draw(Graphics2D g, Icon icon) {
        switch (icon) {
            case GLOBE: {
                g.setStroke(IslandIcons.stroke(11.0f));
                g.draw(new Ellipse2D.Float(18.0f, 18.0f, 92.0f, 92.0f));
                g.draw(new Ellipse2D.Float(44.0f, 18.0f, 40.0f, 92.0f));
                g.draw(new Line2D.Float(20.0f, 64.0f, 108.0f, 64.0f));
                break;
            }
            case MONITOR: {
                g.setStroke(IslandIcons.stroke(11.0f));
                g.draw(new RoundRectangle2D.Float(16.0f, 22.0f, 96.0f, 66.0f, 22.0f, 22.0f));
                g.draw(new Line2D.Float(64.0f, 90.0f, 64.0f, 104.0f));
                g.draw(new Line2D.Float(42.0f, 106.0f, 86.0f, 106.0f));
                break;
            }
            case CLOCK: {
                g.setStroke(IslandIcons.stroke(11.0f));
                g.draw(new Ellipse2D.Float(16.0f, 16.0f, 96.0f, 96.0f));
                g.draw(new Line2D.Float(64.0f, 64.0f, 64.0f, 34.0f));
                g.draw(new Line2D.Float(64.0f, 64.0f, 86.0f, 76.0f));
                break;
            }
            case SPEED: {
                g.setStroke(IslandIcons.stroke(11.0f));
                g.draw(new Arc2D.Float(18.0f, 26.0f, 92.0f, 92.0f, -25.0f, 230.0f, 0));
                g.draw(new Line2D.Float(64.0f, 72.0f, 90.0f, 46.0f));
                g.fill(new Ellipse2D.Float(55.0f, 63.0f, 18.0f, 18.0f));
                break;
            }
            case CHIP: {
                g.setStroke(IslandIcons.stroke(10.0f));
                g.draw(new RoundRectangle2D.Float(32.0f, 32.0f, 64.0f, 64.0f, 18.0f, 18.0f));
                g.fill(new RoundRectangle2D.Float(50.0f, 50.0f, 28.0f, 28.0f, 8.0f, 8.0f));
                for (int i = 0; i < 3; ++i) {
                    float p = 46 + i * 18;
                    g.draw(new Line2D.Float(p, 16.0f, p, 28.0f));
                    g.draw(new Line2D.Float(p, 100.0f, p, 112.0f));
                    g.draw(new Line2D.Float(16.0f, p, 28.0f, p));
                    g.draw(new Line2D.Float(100.0f, p, 112.0f, p));
                }
                break;
            }
            case SUN: {
                g.fill(new Ellipse2D.Float(40.0f, 40.0f, 48.0f, 48.0f));
                g.setStroke(IslandIcons.stroke(9.0f));
                for (int i = 0; i < 8; ++i) {
                    double a = (double)i * Math.PI / 4.0;
                    g.draw(new Line2D.Double(64.0 + Math.cos(a) * 36.0, 64.0 + Math.sin(a) * 36.0, 64.0 + Math.cos(a) * 50.0, 64.0 + Math.sin(a) * 50.0));
                }
                break;
            }
            case MOON: {
                Area moon = new Area(new Ellipse2D.Float(18.0f, 18.0f, 90.0f, 90.0f));
                moon.subtract(new Area(new Ellipse2D.Float(44.0f, 8.0f, 82.0f, 82.0f)));
                g.fill(moon);
                break;
            }
            case CLOUD: {
                g.fill(IslandIcons.cloud(0.0f, 0.0f, 1.0f));
                break;
            }
            case RAIN: {
                g.fill(IslandIcons.cloud(0.0f, -16.0f, 0.9f));
                g.setStroke(IslandIcons.stroke(8.0f));
                for (int i = 0; i < 3; ++i) {
                    float x = 40 + i * 22;
                    g.draw(new Line2D.Float(x + 6.0f, 90.0f, x - 2.0f, 110.0f));
                }
                break;
            }
            case SNOW: {
                g.fill(IslandIcons.cloud(0.0f, -16.0f, 0.9f));
                for (int i = 0; i < 3; ++i) {
                    float x = 38 + i * 24;
                    g.fill(new Ellipse2D.Float(x - 6.0f, 92 + i % 2 * 8, 12.0f, 12.0f));
                }
                break;
            }
            case STORM: {
                Area a = new Area(IslandIcons.cloud(0.0f, -18.0f, 0.9f));
                Path2D.Float bolt = new Path2D.Float();
                ((Path2D)bolt).moveTo(66.0, 56.0);
                ((Path2D)bolt).lineTo(46.0, 90.0);
                ((Path2D)bolt).lineTo(62.0, 90.0);
                ((Path2D)bolt).lineTo(54.0, 116.0);
                ((Path2D)bolt).lineTo(84.0, 78.0);
                ((Path2D)bolt).lineTo(68.0, 78.0);
                ((Path2D)bolt).lineTo(78.0, 56.0);
                bolt.closePath();
                Area gap = new Area(new BasicStroke(10.0f, 1, 1).createStrokedShape(bolt));
                a.subtract(gap);
                g.fill(a);
                g.fill(bolt);
                break;
            }
            case NOTE: {
                AffineTransform at = AffineTransform.getRotateInstance(Math.toRadians(-20.0), 46.0, 92.0);
                g.fill(at.createTransformedShape(new Ellipse2D.Float(26.0f, 78.0f, 40.0f, 28.0f)));
                g.setStroke(IslandIcons.stroke(10.0f));
                g.draw(new Line2D.Float(63.0f, 88.0f, 63.0f, 20.0f));
                g.draw(new QuadCurve2D.Float(63.0f, 20.0f, 100.0f, 30.0f, 92.0f, 64.0f));
                break;
            }
            case PLAY: {
                Path2D.Float p = new Path2D.Float();
                ((Path2D)p).moveTo(40.0, 26.0);
                ((Path2D)p).lineTo(102.0, 64.0);
                ((Path2D)p).lineTo(40.0, 102.0);
                p.closePath();
                g.setStroke(IslandIcons.stroke(10.0f));
                g.draw(p);
                g.fill(p);
                break;
            }
            case PAUSE: {
                g.fill(new RoundRectangle2D.Float(32.0f, 24.0f, 22.0f, 80.0f, 12.0f, 12.0f));
                g.fill(new RoundRectangle2D.Float(74.0f, 24.0f, 22.0f, 80.0f, 12.0f, 12.0f));
                break;
            }
            case PREV: 
            case NEXT: {
                Path2D.Float p = new Path2D.Float();
                ((Path2D)p).moveTo(100.0, 30.0);
                ((Path2D)p).lineTo(46.0, 64.0);
                ((Path2D)p).lineTo(100.0, 98.0);
                p.closePath();
                Area a = new Area(p);
                a.add(new Area(new RoundRectangle2D.Float(26.0f, 28.0f, 16.0f, 72.0f, 10.0f, 10.0f)));
                Shape s = a;
                if (icon == Icon.NEXT) {
                    s = new AffineTransform(-1.0f, 0.0f, 0.0f, 1.0f, 128.0f, 0.0f).createTransformedShape(a);
                }
                g.setStroke(IslandIcons.stroke(6.0f));
                g.draw(s);
                g.fill(s);
                break;
            }
            case APP: {
                g.setStroke(IslandIcons.stroke(11.0f));
                g.draw(new RoundRectangle2D.Float(18.0f, 24.0f, 92.0f, 80.0f, 22.0f, 22.0f));
                g.draw(new Line2D.Float(20.0f, 48.0f, 108.0f, 48.0f));
                g.fill(new Ellipse2D.Float(30.0f, 32.0f, 8.0f, 8.0f));
                g.fill(new Ellipse2D.Float(42.0f, 32.0f, 8.0f, 8.0f));
                break;
            }
            case AURA: {
                g.setStroke(IslandIcons.stroke(8.0f));
                g.draw(new Ellipse2D.Float(22.0f, 22.0f, 84.0f, 84.0f));
                g.fill(new Ellipse2D.Float(50.0f, 50.0f, 28.0f, 28.0f));
                g.draw(new Line2D.Float(64.0f, 10.0f, 64.0f, 22.0f));
                g.draw(new Line2D.Float(64.0f, 106.0f, 64.0f, 118.0f));
                g.draw(new Line2D.Float(10.0f, 64.0f, 22.0f, 64.0f));
                g.draw(new Line2D.Float(106.0f, 64.0f, 118.0f, 64.0f));
                break;
            }
            case HIT: {
                GeneralPath p = new GeneralPath();
                for (int i = 0; i < 16; ++i) {
                    double a = (double)i * Math.PI / 8.0 - 1.5707963267948966;
                    double r = i % 2 == 0 ? 52.0 : 24.0;
                    double x = 64.0 + Math.cos(a) * r;
                    double y = 64.0 + Math.sin(a) * r;
                    if (i == 0) {
                        p.moveTo(x, y);
                        continue;
                    }
                    p.lineTo(x, y);
                }
                p.closePath();
                g.fill(p);
                break;
            }
            case LANDING: {
                g.setStroke(IslandIcons.stroke(9.0f));
                g.draw(new Line2D.Float(64.0f, 16.0f, 64.0f, 70.0f));
                Path2D.Float head = new Path2D.Float();
                ((Path2D)head).moveTo(44.0, 54.0);
                ((Path2D)head).lineTo(64.0, 76.0);
                ((Path2D)head).lineTo(84.0, 54.0);
                g.draw(head);
                g.draw(new Arc2D.Float(18.0f, 80.0f, 92.0f, 34.0f, 0.0f, -180.0f, 0));
                g.draw(new Line2D.Float(26.0f, 88.0f, 16.0f, 80.0f));
                g.draw(new Line2D.Float(102.0f, 88.0f, 112.0f, 80.0f));
                break;
            }
            case GLOW: {
                g.fill(IslandIcons.sparkle(58.0f, 66.0f, 46.0f, 12.0f));
                g.fill(IslandIcons.sparkle(96.0f, 30.0f, 18.0f, 5.0f));
                break;
            }
            case PARTICLES: {
                g.fill(new Ellipse2D.Float(24.0f, 60.0f, 26.0f, 26.0f));
                g.fill(new Ellipse2D.Float(60.0f, 28.0f, 20.0f, 20.0f));
                g.fill(new Ellipse2D.Float(78.0f, 70.0f, 30.0f, 30.0f));
                g.fill(new Ellipse2D.Float(40.0f, 96.0f, 14.0f, 14.0f));
                g.fill(new Ellipse2D.Float(92.0f, 34.0f, 12.0f, 12.0f));
                break;
            }
            case SKY: {
                Area moon = new Area(new Ellipse2D.Float(18.0f, 34.0f, 70.0f, 70.0f));
                moon.subtract(new Area(new Ellipse2D.Float(40.0f, 26.0f, 64.0f, 64.0f)));
                g.fill(moon);
                g.fill(IslandIcons.sparkle(92.0f, 36.0f, 20.0f, 5.0f));
                g.fill(IslandIcons.sparkle(104.0f, 80.0f, 13.0f, 3.5f));
                break;
            }
            case GEAR: {
                Area gear = new Area(new Ellipse2D.Float(28.0f, 28.0f, 72.0f, 72.0f));
                for (int i = 0; i < 8; ++i) {
                    AffineTransform at = AffineTransform.getRotateInstance((double)i * Math.PI / 4.0, 64.0, 64.0);
                    gear.add(new Area(at.createTransformedShape(new RoundRectangle2D.Float(55.0f, 12.0f, 18.0f, 30.0f, 8.0f, 8.0f))));
                }
                gear.subtract(new Area(new Ellipse2D.Float(47.0f, 47.0f, 34.0f, 34.0f)));
                g.fill(gear);
                break;
            }
            case LAYERS: {
                g.fill(new RoundRectangle2D.Float(22.0f, 22.0f, 84.0f, 22.0f, 20.0f, 20.0f));
                g.setStroke(IslandIcons.stroke(8.0f));
                g.draw(new RoundRectangle2D.Float(26.0f, 58.0f, 76.0f, 16.0f, 16.0f, 16.0f));
                g.draw(new RoundRectangle2D.Float(32.0f, 90.0f, 64.0f, 14.0f, 14.0f, 14.0f));
                break;
            }
            case COMPASS: {
                g.setStroke(IslandIcons.stroke(10.0f));
                g.draw(new Ellipse2D.Float(18.0f, 18.0f, 92.0f, 92.0f));
                Path2D.Float n = new Path2D.Float();
                ((Path2D)n).moveTo(64.0, 30.0);
                ((Path2D)n).lineTo(78.0, 64.0);
                ((Path2D)n).lineTo(50.0, 64.0);
                n.closePath();
                g.fill(n);
                Path2D.Float s = new Path2D.Float();
                ((Path2D)s).moveTo(64.0, 98.0);
                ((Path2D)s).lineTo(78.0, 64.0);
                ((Path2D)s).lineTo(50.0, 64.0);
                s.closePath();
                g.draw(s);
                break;
            }
            case SIGNAL: {
                for (int i = 0; i < 4; ++i) {
                    float h = 26 + i * 22;
                    g.fill(new RoundRectangle2D.Float(20 + i * 26, 110.0f - h, 18.0f, h, 8.0f, 8.0f));
                }
                break;
            }
            case WIFI: {
                g.fill(new Ellipse2D.Float(54.0f, 90.0f, 20.0f, 20.0f));
                g.setStroke(IslandIcons.stroke(11.0f));
                for (int i = 0; i < 3; ++i) {
                    float r = 30 + i * 24;
                    g.draw(new Arc2D.Float(64.0f - r, 100.0f - r, 2.0f * r, 2.0f * r, 45.0f, 90.0f, 0));
                }
                break;
            }
            case CHART: {
                g.fill(new RoundRectangle2D.Float(20.0f, 66.0f, 24.0f, 44.0f, 9.0f, 9.0f));
                g.fill(new RoundRectangle2D.Float(52.0f, 42.0f, 24.0f, 68.0f, 9.0f, 9.0f));
                g.fill(new RoundRectangle2D.Float(84.0f, 18.0f, 24.0f, 92.0f, 9.0f, 9.0f));
                break;
            }
            case BOLT: {
                Path2D.Float b = new Path2D.Float();
                ((Path2D)b).moveTo(72.0, 10.0);
                ((Path2D)b).lineTo(32.0, 70.0);
                ((Path2D)b).lineTo(60.0, 70.0);
                ((Path2D)b).lineTo(50.0, 118.0);
                ((Path2D)b).lineTo(96.0, 54.0);
                ((Path2D)b).lineTo(68.0, 54.0);
                ((Path2D)b).lineTo(84.0, 10.0);
                b.closePath();
                g.setStroke(IslandIcons.stroke(5.0f));
                g.draw(b);
                g.fill(b);
                break;
            }
            case SERVER: {
                g.setStroke(IslandIcons.stroke(10.0f));
                g.draw(new RoundRectangle2D.Float(20.0f, 20.0f, 88.0f, 38.0f, 16.0f, 16.0f));
                g.draw(new RoundRectangle2D.Float(20.0f, 70.0f, 88.0f, 38.0f, 16.0f, 16.0f));
                g.fill(new Ellipse2D.Float(32.0f, 33.0f, 13.0f, 13.0f));
                g.fill(new Ellipse2D.Float(32.0f, 83.0f, 13.0f, 13.0f));
                g.draw(new Line2D.Float(60.0f, 39.0f, 92.0f, 39.0f));
                g.draw(new Line2D.Float(60.0f, 89.0f, 92.0f, 89.0f));
                break;
            }
            case HOURGLASS: {
                g.setStroke(IslandIcons.stroke(10.0f));
                g.draw(new Line2D.Float(28.0f, 16.0f, 100.0f, 16.0f));
                g.draw(new Line2D.Float(28.0f, 112.0f, 100.0f, 112.0f));
                Path2D.Float glass = new Path2D.Float();
                ((Path2D)glass).moveTo(38.0, 18.0);
                ((Path2D)glass).lineTo(90.0, 18.0);
                ((Path2D)glass).lineTo(69.0, 64.0);
                ((Path2D)glass).lineTo(90.0, 110.0);
                ((Path2D)glass).lineTo(38.0, 110.0);
                ((Path2D)glass).lineTo(59.0, 64.0);
                glass.closePath();
                g.setStroke(IslandIcons.stroke(8.0f));
                g.draw(glass);
                Path2D.Float sand = new Path2D.Float();
                ((Path2D)sand).moveTo(47.0, 104.0);
                ((Path2D)sand).lineTo(81.0, 104.0);
                ((Path2D)sand).lineTo(64.0, 80.0);
                sand.closePath();
                g.fill(sand);
                break;
            }
            case THERMO: {
                Area t = new Area(new RoundRectangle2D.Float(50.0f, 12.0f, 28.0f, 72.0f, 28.0f, 28.0f));
                t.add(new Area(new Ellipse2D.Float(40.0f, 66.0f, 48.0f, 48.0f)));
                g.setStroke(IslandIcons.stroke(9.0f));
                g.draw(t);
                g.fill(new Ellipse2D.Float(52.0f, 78.0f, 24.0f, 24.0f));
                g.fill(new RoundRectangle2D.Float(60.0f, 36.0f, 8.0f, 50.0f, 8.0f, 8.0f));
                break;
            }
            case PIN: {
                Area pin = new Area(new Ellipse2D.Float(28.0f, 12.0f, 72.0f, 72.0f));
                Path2D.Float tip = new Path2D.Float();
                ((Path2D)tip).moveTo(32.0, 60.0);
                ((Path2D)tip).lineTo(64.0, 118.0);
                ((Path2D)tip).lineTo(96.0, 60.0);
                tip.closePath();
                pin.add(new Area(tip));
                pin.subtract(new Area(new Ellipse2D.Float(49.0f, 33.0f, 30.0f, 30.0f)));
                g.fill(pin);
                break;
            }
            case HEART: {
                Path2D.Float h = new Path2D.Float();
                ((Path2D)h).moveTo(64.0, 112.0);
                ((Path2D)h).curveTo(22.0, 82.0, 10.0, 56.0, 24.0, 34.0);
                ((Path2D)h).curveTo(38.0, 14.0, 58.0, 18.0, 64.0, 38.0);
                ((Path2D)h).curveTo(70.0, 18.0, 90.0, 14.0, 104.0, 34.0);
                ((Path2D)h).curveTo(118.0, 56.0, 106.0, 82.0, 64.0, 112.0);
                h.closePath();
                g.fill(h);
                break;
            }
            case STAR: {
                GeneralPath p = new GeneralPath();
                for (int i = 0; i < 10; ++i) {
                    double a = -1.5707963267948966 + (double)i * Math.PI / 5.0;
                    double r = i % 2 == 0 ? 56.0 : 23.0;
                    double x = 64.0 + Math.cos(a) * r;
                    double y = 68.0 + Math.sin(a) * r;
                    if (i == 0) {
                        p.moveTo(x, y);
                        continue;
                    }
                    p.lineTo(x, y);
                }
                p.closePath();
                g.setStroke(IslandIcons.stroke(6.0f));
                g.draw(p);
                g.fill(p);
                break;
            }
            case CROWN: {
                Path2D.Float c = new Path2D.Float();
                ((Path2D)c).moveTo(20.0, 94.0);
                ((Path2D)c).lineTo(22.0, 40.0);
                ((Path2D)c).lineTo(45.0, 66.0);
                ((Path2D)c).lineTo(64.0, 30.0);
                ((Path2D)c).lineTo(83.0, 66.0);
                ((Path2D)c).lineTo(106.0, 40.0);
                ((Path2D)c).lineTo(108.0, 94.0);
                c.closePath();
                g.setStroke(IslandIcons.stroke(6.0f));
                g.draw(c);
                g.fill(c);
                g.fill(new RoundRectangle2D.Float(20.0f, 102.0f, 88.0f, 12.0f, 6.0f, 6.0f));
                g.fill(new Ellipse2D.Float(15.0f, 31.0f, 14.0f, 14.0f));
                g.fill(new Ellipse2D.Float(57.0f, 20.0f, 14.0f, 14.0f));
                g.fill(new Ellipse2D.Float(99.0f, 31.0f, 14.0f, 14.0f));
                break;
            }
            case FLAME: {
                Path2D.Float f = new Path2D.Float();
                ((Path2D)f).moveTo(64.0, 10.0);
                ((Path2D)f).curveTo(100.0, 44.0, 108.0, 68.0, 101.0, 88.0);
                ((Path2D)f).curveTo(95.0, 108.0, 80.0, 118.0, 64.0, 118.0);
                ((Path2D)f).curveTo(46.0, 118.0, 32.0, 106.0, 27.0, 88.0);
                ((Path2D)f).curveTo(22.0, 70.0, 34.0, 56.0, 45.0, 40.0);
                ((Path2D)f).curveTo(47.0, 56.0, 53.0, 62.0, 59.0, 64.0);
                ((Path2D)f).curveTo(57.0, 44.0, 58.0, 24.0, 64.0, 10.0);
                f.closePath();
                Area flame = new Area(f);
                Path2D.Float core = new Path2D.Float();
                ((Path2D)core).moveTo(64.0, 72.0);
                ((Path2D)core).curveTo(80.0, 88.0, 82.0, 98.0, 76.0, 106.0);
                ((Path2D)core).curveTo(71.0, 112.0, 57.0, 112.0, 52.0, 106.0);
                ((Path2D)core).curveTo(46.0, 98.0, 50.0, 86.0, 64.0, 72.0);
                core.closePath();
                flame.subtract(new Area(core));
                g.fill(flame);
                break;
            }
            case SWORD: {
                Area s = new Area();
                Path2D.Float blade = new Path2D.Float();
                ((Path2D)blade).moveTo(64.0, 8.0);
                ((Path2D)blade).lineTo(73.0, 20.0);
                ((Path2D)blade).lineTo(73.0, 80.0);
                ((Path2D)blade).lineTo(55.0, 80.0);
                ((Path2D)blade).lineTo(55.0, 20.0);
                blade.closePath();
                s.add(new Area(blade));
                s.add(new Area(new RoundRectangle2D.Float(38.0f, 80.0f, 52.0f, 11.0f, 6.0f, 6.0f)));
                s.add(new Area(new RoundRectangle2D.Float(58.0f, 90.0f, 12.0f, 18.0f, 4.0f, 4.0f)));
                s.add(new Area(new Ellipse2D.Float(56.0f, 104.0f, 16.0f, 16.0f)));
                g.fill(AffineTransform.getRotateInstance(Math.toRadians(45.0), 64.0, 64.0).createTransformedShape(s));
                break;
            }
            case GEM: {
                Path2D.Float d = new Path2D.Float();
                ((Path2D)d).moveTo(36.0, 22.0);
                ((Path2D)d).lineTo(92.0, 22.0);
                ((Path2D)d).lineTo(114.0, 48.0);
                ((Path2D)d).lineTo(64.0, 112.0);
                ((Path2D)d).lineTo(14.0, 48.0);
                d.closePath();
                Area gem = new Area(d);
                Path2D.Float facets = new Path2D.Float();
                ((Path2D)facets).moveTo(14.0, 48.0);
                ((Path2D)facets).lineTo(114.0, 48.0);
                ((Path2D)facets).moveTo(48.0, 24.0);
                ((Path2D)facets).lineTo(40.0, 48.0);
                ((Path2D)facets).lineTo(64.0, 110.0);
                ((Path2D)facets).moveTo(80.0, 24.0);
                ((Path2D)facets).lineTo(88.0, 48.0);
                ((Path2D)facets).lineTo(64.0, 110.0);
                gem.subtract(new Area(new BasicStroke(5.0f, 0, 1).createStrokedShape(facets)));
                g.fill(gem);
                break;
            }
            case ARROWS: {
                g.setStroke(IslandIcons.stroke(14.0f));
                Path2D.Float a = new Path2D.Float();
                ((Path2D)a).moveTo(24.0, 30.0);
                ((Path2D)a).lineTo(56.0, 64.0);
                ((Path2D)a).lineTo(24.0, 98.0);
                ((Path2D)a).moveTo(66.0, 30.0);
                ((Path2D)a).lineTo(98.0, 64.0);
                ((Path2D)a).lineTo(66.0, 98.0);
                g.draw(a);
                break;
            }
            case PARTLY: {
                Shape cloud = IslandIcons.cloud(12.0f, 18.0f, 0.8f);
                Area sun = new Area(new Ellipse2D.Float(16.0f, 16.0f, 52.0f, 52.0f));
                sun.subtract(new Area(new BasicStroke(12.0f, 1, 1).createStrokedShape(cloud)));
                sun.subtract(new Area(cloud));
                g.fill(sun);
                g.fill(cloud);
                break;
            }
            case WIND: {
                g.setStroke(IslandIcons.stroke(10.0f));
                Path2D.Float top = new Path2D.Float();
                ((Path2D)top).moveTo(18.0, 50.0);
                ((Path2D)top).lineTo(78.0, 50.0);
                ((Path2D)top).curveTo(96.0, 50.0, 102.0, 28.0, 86.0, 22.0);
                ((Path2D)top).curveTo(76.0, 18.0, 68.0, 26.0, 72.0, 34.0);
                g.draw(top);
                Path2D.Float middle = new Path2D.Float();
                ((Path2D)middle).moveTo(18.0, 72.0);
                ((Path2D)middle).lineTo(94.0, 72.0);
                ((Path2D)middle).curveTo(110.0, 72.0, 114.0, 94.0, 100.0, 100.0);
                ((Path2D)middle).curveTo(90.0, 104.0, 82.0, 96.0, 86.0, 88.0);
                g.draw(middle);
                g.draw(new Line2D.Float(30.0f, 94.0f, 64.0f, 94.0f));
                break;
            }
            case SKULL: {
                Area skull = new Area(new Ellipse2D.Float(20.0f, 14.0f, 88.0f, 80.0f));
                skull.add(new Area(new RoundRectangle2D.Float(38.0f, 70.0f, 52.0f, 40.0f, 18.0f, 18.0f)));
                skull.subtract(new Area(new Ellipse2D.Float(34.0f, 44.0f, 24.0f, 26.0f)));
                skull.subtract(new Area(new Ellipse2D.Float(70.0f, 44.0f, 24.0f, 26.0f)));
                Path2D.Float nose = new Path2D.Float();
                ((Path2D)nose).moveTo(64.0, 70.0);
                ((Path2D)nose).lineTo(56.0, 84.0);
                ((Path2D)nose).lineTo(72.0, 84.0);
                nose.closePath();
                skull.subtract(new Area(nose));
                for (int i = 0; i < 2; ++i) {
                    float x = 54 + i * 14;
                    skull.subtract(new Area(new RoundRectangle2D.Float(x, 94.0f, 6.0f, 18.0f, 4.0f, 4.0f)));
                }
                g.fill(skull);
                break;
            }
            case DISCORD: {
                g.fill(IslandIcons.discordLogo());
                break;
            }
            case MIC: {
                g.fill(IslandIcons.mic());
                break;
            }
            case MIC_OFF: {
                g.fill(IslandIcons.slashed(IslandIcons.mic()));
                break;
            }
            case HEADSET: {
                g.fill(IslandIcons.headset());
                break;
            }
            case HEADSET_OFF: {
                g.fill(IslandIcons.slashed(IslandIcons.headset()));
                break;
            }
            case HANGUP: {
                Area h = new Area(IslandIcons.stroke(20.0f).createStrokedShape(new Arc2D.Float(18.0f, 38.0f, 92.0f, 64.0f, 28.0f, 124.0f, 0)));
                h.add(new Area(AffineTransform.getRotateInstance(Math.toRadians(-28.0), 28.0, 76.0).createTransformedShape(new RoundRectangle2D.Float(12.0f, 64.0f, 32.0f, 26.0f, 12.0f, 12.0f))));
                h.add(new Area(AffineTransform.getRotateInstance(Math.toRadians(28.0), 100.0, 76.0).createTransformedShape(new RoundRectangle2D.Float(84.0f, 64.0f, 32.0f, 26.0f, 12.0f, 12.0f))));
                g.fill(h);
                break;
            }
            case CHAT: {
                Area b = new Area(new RoundRectangle2D.Float(14.0f, 18.0f, 100.0f, 74.0f, 40.0f, 40.0f));
                Path2D.Float tail = new Path2D.Float();
                ((Path2D)tail).moveTo(30.0, 80.0);
                ((Path2D)tail).lineTo(22.0, 114.0);
                ((Path2D)tail).lineTo(60.0, 88.0);
                tail.closePath();
                b.add(new Area(tail));
                for (int i = 0; i < 3; ++i) {
                    b.subtract(new Area(new Ellipse2D.Float(35 + i * 23, 46.0f, 14.0f, 14.0f)));
                }
                g.fill(b);
                break;
            }
            case AT: {
                Area a = new Area(IslandIcons.stroke(11.0f).createStrokedShape(new Arc2D.Float(16.0f, 16.0f, 96.0f, 96.0f, -38.0f, 318.0f, 0)));
                a.add(new Area(IslandIcons.stroke(11.0f).createStrokedShape(new Ellipse2D.Float(44.0f, 42.0f, 40.0f, 44.0f))));
                a.add(new Area(IslandIcons.stroke(11.0f).createStrokedShape(new Line2D.Float(84.0f, 46.0f, 84.0f, 76.0f))));
                a.add(new Area(IslandIcons.stroke(11.0f).createStrokedShape(new Arc2D.Float(84.0f, 58.0f, 24.0f, 36.0f, 180.0f, 150.0f, 0))));
                g.fill(a);
                break;
            }
            case SPEAKER: {
                g.fill(IslandIcons.speaker(true));
                break;
            }
            case SPEAKER_OFF: {
                g.fill(IslandIcons.slashed(new Area(AffineTransform.getTranslateInstance(20.0, 0.0).createTransformedShape(IslandIcons.speaker(false)))));
                break;
            }
            case UI: {
                Area a = new Area(IslandIcons.stroke(10.0f).createStrokedShape(new RoundRectangle2D.Float(16.0f, 22.0f, 96.0f, 84.0f, 24.0f, 24.0f)));
                a.add(new Area(new RoundRectangle2D.Float(32.0f, 84.0f, 64.0f, 10.0f, 10.0f, 10.0f)));
                a.add(new Area(new RoundRectangle2D.Float(72.0f, 36.0f, 26.0f, 30.0f, 10.0f, 10.0f)));
                g.fill(a);
                break;
            }
            case CROSSHAIR: {
                g.setStroke(IslandIcons.stroke(12.0f));
                g.draw(new Line2D.Float(64.0f, 16.0f, 64.0f, 44.0f));
                g.draw(new Line2D.Float(64.0f, 84.0f, 64.0f, 112.0f));
                g.draw(new Line2D.Float(16.0f, 64.0f, 44.0f, 64.0f));
                g.draw(new Line2D.Float(84.0f, 64.0f, 112.0f, 64.0f));
                g.fill(new Ellipse2D.Float(56.0f, 56.0f, 16.0f, 16.0f));
                break;
            }
            case SCOREBOARD: {
                Area a = new Area(IslandIcons.stroke(9.0f).createStrokedShape(new RoundRectangle2D.Float(22.0f, 16.0f, 84.0f, 96.0f, 20.0f, 20.0f)));
                a.add(new Area(new RoundRectangle2D.Float(22.0f, 16.0f, 84.0f, 24.0f, 20.0f, 20.0f)));
                for (int i = 0; i < 3; ++i) {
                    float y = 54 + i * 18;
                    a.add(new Area(new RoundRectangle2D.Float(36.0f, y, 40.0f, 9.0f, 9.0f, 9.0f)));
                    a.add(new Area(new RoundRectangle2D.Float(82.0f, y, 12.0f, 9.0f, 9.0f, 9.0f)));
                }
                g.fill(a);
                break;
            }
            case TABLIST: {
                Area back = new Area(new Ellipse2D.Float(70.0f, 28.0f, 30.0f, 30.0f));
                back.add(new Area(new Arc2D.Float(58.0f, 64.0f, 54.0f, 56.0f, 0.0f, 180.0f, 2)));
                Area front = new Area(new Ellipse2D.Float(26.0f, 22.0f, 36.0f, 36.0f));
                front.add(new Area(new Arc2D.Float(14.0f, 64.0f, 60.0f, 64.0f, 0.0f, 180.0f, 2)));
                back.subtract(new Area(IslandIcons.stroke(12.0f).createStrokedShape(front)));
                back.add(front);
                g.fill(back);
                break;
            }
            case NAMETAG: {
                Path2D.Float tag = new Path2D.Float();
                ((Path2D)tag).moveTo(18.0, 40.0);
                ((Path2D)tag).lineTo(78.0, 40.0);
                ((Path2D)tag).lineTo(112.0, 64.0);
                ((Path2D)tag).lineTo(78.0, 88.0);
                ((Path2D)tag).lineTo(18.0, 88.0);
                tag.closePath();
                Area a = new Area(IslandIcons.stroke(10.0f).createStrokedShape(tag));
                a.add(new Area(tag));
                a.subtract(new Area(new Ellipse2D.Float(76.0f, 56.0f, 16.0f, 16.0f)));
                a.subtract(new Area(new RoundRectangle2D.Float(30.0f, 58.0f, 34.0f, 12.0f, 12.0f, 12.0f)));
                g.fill(a);
                break;
            }
            case HOTBAR: {
                int i;
                Area a = new Area();
                for (i = 0; i < 4; ++i) {
                    float x = 14 + i * 26;
                    if (i == 1) {
                        a.add(new Area(new RoundRectangle2D.Float(x - 3.0f, 61.0f, 30.0f, 44.0f, 12.0f, 12.0f)));
                        continue;
                    }
                    a.add(new Area(IslandIcons.stroke(7.0f).createStrokedShape(new RoundRectangle2D.Float(x, 64.0f, 24.0f, 38.0f, 10.0f, 10.0f))));
                }
                for (i = 0; i < 3; ++i) {
                    a.add(new Area(IslandIcons.heart(30 + i * 34, 34.0f, 14.0f)));
                }
                g.fill(a);
                break;
            }
            case BACK: 
            case FORWARD: {
                Path2D.Float p = new Path2D.Float();
                ((Path2D)p).moveTo(80.0, 26.0);
                ((Path2D)p).lineTo(42.0, 64.0);
                ((Path2D)p).lineTo(80.0, 102.0);
                Path2D.Float s = icon == Icon.FORWARD ? new AffineTransform(-1.0f, 0.0f, 0.0f, 1.0f, 128.0f, 0.0f).createTransformedShape(p) : p;
                g.setStroke(IslandIcons.stroke(14.0f));
                g.draw(s);
                break;
            }
            case ARMOR: {
                Path2D.Float p = new Path2D.Float();
                ((Path2D)p).moveTo(32.0, 20.0);
                ((Path2D)p).lineTo(48.0, 20.0);
                ((Path2D)p).curveTo(50.0, 34.0, 78.0, 34.0, 80.0, 20.0);
                ((Path2D)p).lineTo(96.0, 20.0);
                ((Path2D)p).lineTo(116.0, 44.0);
                ((Path2D)p).lineTo(98.0, 58.0);
                ((Path2D)p).lineTo(94.0, 52.0);
                ((Path2D)p).lineTo(94.0, 104.0);
                ((Path2D)p).quadTo(94.0, 110.0, 88.0, 110.0);
                ((Path2D)p).lineTo(40.0, 110.0);
                ((Path2D)p).quadTo(34.0, 110.0, 34.0, 104.0);
                ((Path2D)p).lineTo(34.0, 52.0);
                ((Path2D)p).lineTo(30.0, 58.0);
                ((Path2D)p).lineTo(12.0, 44.0);
                p.closePath();
                Area a = new Area(p);
                a.subtract(new Area(new RoundRectangle2D.Float(60.0f, 46.0f, 8.0f, 52.0f, 8.0f, 8.0f)));
                g.fill(a);
                break;
            }
            case SHAKE: {
                Area a = new Area(IslandIcons.stroke(9.0f).createStrokedShape(new RoundRectangle2D.Float(32.0f, 40.0f, 64.0f, 52.0f, 16.0f, 16.0f)));
                a.add(new Area(IslandIcons.stroke(9.0f).createStrokedShape(new Ellipse2D.Float(53.0f, 55.0f, 22.0f, 22.0f))));
                a.add(new Area(new RoundRectangle2D.Float(44.0f, 30.0f, 20.0f, 14.0f, 6.0f, 6.0f)));
                a.add(new Area(IslandIcons.stroke(8.0f).createStrokedShape(new Arc2D.Float(6.0f, 42.0f, 26.0f, 48.0f, 120.0f, 120.0f, 0))));
                a.add(new Area(IslandIcons.stroke(8.0f).createStrokedShape(new Arc2D.Float(96.0f, 42.0f, 26.0f, 48.0f, -60.0f, 120.0f, 0))));
                g.fill(a);
                break;
            }
            case SKIN: {
                Area a = new Area(new RoundRectangle2D.Float(42.0f, 12.0f, 44.0f, 44.0f, 10.0f, 10.0f));
                a.subtract(new Area(new RoundRectangle2D.Float(50.0f, 30.0f, 9.0f, 9.0f, 2.0f, 2.0f)));
                a.subtract(new Area(new RoundRectangle2D.Float(69.0f, 30.0f, 9.0f, 9.0f, 2.0f, 2.0f)));
                a.add(new Area(new RoundRectangle2D.Float(22.0f, 62.0f, 84.0f, 50.0f, 24.0f, 24.0f)));
                g.fill(a);
                break;
            }
            case PALETTE: {
                Path2D.Float drop = new Path2D.Float();
                ((Path2D)drop).moveTo(64.0, 12.0);
                ((Path2D)drop).curveTo(64.0, 12.0, 100.0, 52.0, 100.0, 78.0);
                ((Path2D)drop).curveTo(100.0, 98.0, 84.0, 114.0, 64.0, 114.0);
                ((Path2D)drop).curveTo(44.0, 114.0, 28.0, 98.0, 28.0, 78.0);
                ((Path2D)drop).curveTo(28.0, 52.0, 64.0, 12.0, 64.0, 12.0);
                drop.closePath();
                Area a = new Area(IslandIcons.stroke(9.0f).createStrokedShape(drop));
                Area half = new Area(drop);
                half.intersect(new Area(new RoundRectangle2D.Float(0.0f, 0.0f, 64.0f, 128.0f, 0.0f, 0.0f)));
                a.add(half);
                g.fill(a);
                break;
            }
            case LIST: {
                g.setStroke(IslandIcons.stroke(12.0f));
                for (int i = 0; i < 3; ++i) {
                    float y = 34 + i * 30;
                    g.fill(new Ellipse2D.Float(16.0f, y - 9.0f, 18.0f, 18.0f));
                    g.draw(new Line2D.Float(50.0f, y, 110.0f, y));
                }
                break;
            }
            case MOTION: {
                g.fill(new Ellipse2D.Float(66.0f, 38.0f, 50.0f, 50.0f));
                g.setStroke(IslandIcons.stroke(10.0f));
                g.draw(new Line2D.Float(14.0f, 46.0f, 50.0f, 46.0f));
                g.draw(new Line2D.Float(26.0f, 63.0f, 56.0f, 63.0f));
                g.draw(new Line2D.Float(14.0f, 80.0f, 50.0f, 80.0f));
                break;
            }
            case TRAIL: {
                Path2D.Float band = new Path2D.Float();
                ((Path2D)band).moveTo(12.0, 112.0);
                ((Path2D)band).curveTo(40.0, 108.0, 66.0, 86.0, 84.0, 50.0);
                ((Path2D)band).lineTo(96.0, 58.0);
                ((Path2D)band).curveTo(76.0, 96.0, 46.0, 114.0, 12.0, 112.0);
                band.closePath();
                Area a = new Area(band);
                a.add(new Area(new Ellipse2D.Float(78.0f, 18.0f, 34.0f, 34.0f)));
                a.add(new Area(IslandIcons.stroke(7.0f).createStrokedShape(new QuadCurve2D.Float(18.0f, 88.0f, 44.0f, 80.0f, 62.0f, 54.0f))));
                g.fill(a);
                break;
            }
        }
    }

    private static Shape heart(float cx, float cy, float r) {
        Path2D.Float p = new Path2D.Float();
        ((Path2D)p).moveTo(cx, cy + r);
        ((Path2D)p).curveTo(cx - r * 1.6f, cy - r * 0.1f, cx - r * 0.9f, cy - r * 1.3f, cx, cy - r * 0.45f);
        ((Path2D)p).curveTo(cx + r * 0.9f, cy - r * 1.3f, cx + r * 1.6f, cy - r * 0.1f, cx, cy + r);
        p.closePath();
        return p;
    }

    private static Shape discordLogo() {
        try {
            SvgPath svg = SvgPath.resource(DISCORD_SVG);
            double[] box = svg.viewBox;
            double scale = Math.min(100.0 / box[2], 100.0 / box[3]);
            AffineTransform at = new AffineTransform();
            at.translate(64.0 - box[2] * scale / 2.0, 64.0 - box[3] * scale / 2.0);
            at.scale(scale, scale);
            at.translate(-box[0], -box[1]);
            return at.createTransformedShape(svg.path);
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.warn("WaterMark: Discord's logo could not be read", (Throwable)e);
            return new RoundRectangle2D.Float(24.0f, 34.0f, 80.0f, 60.0f, 24.0f, 24.0f);
        }
    }

    private static Area mic() {
        Area a = new Area(new RoundRectangle2D.Float(45.0f, 12.0f, 38.0f, 68.0f, 38.0f, 38.0f));
        a.add(new Area(IslandIcons.stroke(10.0f).createStrokedShape(new Arc2D.Float(29.0f, 30.0f, 70.0f, 68.0f, 180.0f, 180.0f, 0))));
        a.add(new Area(IslandIcons.stroke(10.0f).createStrokedShape(new Line2D.Float(64.0f, 98.0f, 64.0f, 112.0f))));
        a.add(new Area(IslandIcons.stroke(10.0f).createStrokedShape(new Line2D.Float(46.0f, 114.0f, 82.0f, 114.0f))));
        return a;
    }

    private static Area headset() {
        Area a = new Area(IslandIcons.stroke(11.0f).createStrokedShape(new Arc2D.Float(20.0f, 20.0f, 88.0f, 88.0f, 0.0f, 180.0f, 0)));
        a.add(new Area(new RoundRectangle2D.Float(14.0f, 62.0f, 28.0f, 46.0f, 14.0f, 14.0f)));
        a.add(new Area(new RoundRectangle2D.Float(86.0f, 62.0f, 28.0f, 46.0f, 14.0f, 14.0f)));
        return a;
    }

    private static Area speaker(boolean waves) {
        Path2D.Float cone = new Path2D.Float();
        ((Path2D)cone).moveTo(18.0, 48.0);
        ((Path2D)cone).lineTo(40.0, 48.0);
        ((Path2D)cone).lineTo(66.0, 22.0);
        ((Path2D)cone).lineTo(66.0, 106.0);
        ((Path2D)cone).lineTo(40.0, 80.0);
        ((Path2D)cone).lineTo(18.0, 80.0);
        cone.closePath();
        Area a = new Area(IslandIcons.stroke(6.0f).createStrokedShape(cone));
        a.add(new Area(cone));
        if (waves) {
            a.add(new Area(IslandIcons.stroke(9.0f).createStrokedShape(new Arc2D.Float(58.0f, 42.0f, 32.0f, 44.0f, -55.0f, 110.0f, 0))));
            a.add(new Area(IslandIcons.stroke(9.0f).createStrokedShape(new Arc2D.Float(56.0f, 24.0f, 58.0f, 80.0f, -55.0f, 110.0f, 0))));
        }
        return a;
    }

    private static Area slashed(Area icon) {
        Line2D.Float line = new Line2D.Float(22.0f, 16.0f, 106.0f, 112.0f);
        Area a = new Area(icon);
        a.subtract(new Area(IslandIcons.stroke(26.0f).createStrokedShape(line)));
        a.add(new Area(IslandIcons.stroke(11.0f).createStrokedShape(line)));
        return a;
    }

    private static Shape cloud(float dx, float dy, float s) {
        Area a = new Area(new Ellipse2D.Float(20.0f, 58.0f, 40.0f, 40.0f));
        a.add(new Area(new Ellipse2D.Float(38.0f, 34.0f, 54.0f, 54.0f)));
        a.add(new Area(new Ellipse2D.Float(70.0f, 52.0f, 40.0f, 40.0f)));
        a.add(new Area(new RoundRectangle2D.Float(24.0f, 66.0f, 82.0f, 32.0f, 30.0f, 30.0f)));
        AffineTransform at = new AffineTransform();
        at.translate(64.0f + dx, 66.0f + dy);
        at.scale(s, s);
        at.translate(-64.0, -66.0);
        return at.createTransformedShape(a);
    }

    private static Shape sparkle(float cx, float cy, float outer, float inner) {
        GeneralPath p = new GeneralPath();
        for (int i = 0; i < 8; ++i) {
            double a = (double)i * Math.PI / 4.0 - 1.5707963267948966;
            double r = i % 2 == 0 ? (double)outer : (double)inner;
            double x = (double)cx + Math.cos(a) * r;
            double y = (double)cy + Math.sin(a) * r;
            if (i == 0) {
                p.moveTo(x, y);
                continue;
            }
            p.lineTo(x, y);
        }
        p.closePath();
        return p;
    }

    public static enum Icon {
        GLOBE,
        MONITOR,
        CLOCK,
        SPEED,
        CHIP,
        SUN,
        MOON,
        CLOUD,
        RAIN,
        SNOW,
        STORM,
        NOTE,
        PLAY,
        PAUSE,
        PREV,
        NEXT,
        APP,
        AURA,
        HIT,
        LANDING,
        GLOW,
        PARTICLES,
        SKY,
        GEAR,
        LAYERS,
        COMPASS,
        SIGNAL,
        WIFI,
        CHART,
        BOLT,
        SERVER,
        HOURGLASS,
        THERMO,
        PIN,
        HEART,
        STAR,
        CROWN,
        FLAME,
        SWORD,
        GEM,
        ARROWS,
        PARTLY,
        WIND,
        SKULL,
        DISCORD,
        MIC,
        MIC_OFF,
        HEADSET,
        HEADSET_OFF,
        HANGUP,
        CHAT,
        AT,
        SPEAKER,
        SPEAKER_OFF,
        UI,
        CROSSHAIR,
        SCOREBOARD,
        TABLIST,
        NAMETAG,
        HOTBAR,
        BACK,
        FORWARD,
        ARMOR,
        SHAKE,
        SKIN,
        PALETTE,
        LIST,
        MOTION,
        TRAIL;

    }
}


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
package com.furiah.visuals.render;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Vfx;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

public final class Textures {
    public static int WHITE;
    public static int GLOW;
    public static int SPARK;
    public static int FLARE;
    public static int LINE_GLOW;
    public static int LINE_CORE;
    public static int WAVE;
    public static int GROUND_GLOW;
    public static int HEART;
    public static int STAR;
    public static int RUNES;
    public static int STREAKS;
    public static int RAY;
    public static int STREAK;
    public static int SMOKE;
    public static int BROKEN_HEART;
    public static int SPARKLE;
    public static int SKULL;
    public static int FEATHER;
    public static int PETAL;
    public static int LEAF;
    public static int SNOWFLAKE;
    public static int RADIAL_FILL;
    public static int HEX_FILL;
    public static int BUBBLE;
    public static int SNOW_ATLAS;
    public static final int SNOW_SOFT_CELL = 0;
    public static final int SNOW_CRYSTAL_CELL = 1;
    public static final int SNOW_BLUR_CELL = 2;
    public static final int SNOW_CELLS = 3;
    public static int FOLIAGE_ATLAS;
    public static final int FOLIAGE_PETAL = 0;
    public static final int FOLIAGE_LEAF = 1;
    public static final int FOLIAGE_MAPLE = 2;
    public static final int FOLIAGE_CELLS = 3;
    public static int BOKEH_CIRCLE;
    public static int BOKEH_CIRCLE_SOFT;
    public static int BOKEH_HEX;
    public static int BOKEH_HEX_SOFT;
    public static int MIST_ATLAS;
    public static final int MIST_CELLS = 4;
    public static int KILL_X;
    public static int KILL_CROWN;
    public static int STONE;
    public static int VIGNETTE;
    public static final int RUNE_COUNT = 8;
    public static final int NEON_COUNT = 5;
    public static final int[] NEON_BODY;
    public static final int[] NEON_CORE;
    public static final int[] NEON_GLOW;
    public static final float NEON_SYMBOL_FRACTION = 0.64f;
    private static final int PROFILE = 256;
    private static boolean loaded;
    private static float maxAnisotropy;
    public static int SHOE_PRINT;
    public static int BARE_PRINT;
    public static int PAW_PRINT;
    public static int NOTE;
    public static int FLAME;
    public static final int FLAME_FRAMES = 4;
    private static boolean trailsLoaded;
    private static int killStep;
    private static boolean ambienceLoaded;

    private Textures() {
    }

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        long start = System.nanoTime();
        WHITE = Textures.upload(Textures.filled(4, 4), 4, 4, false, false);
        GLOW = Textures.upload(Textures.radial(256, new Profile(){

            @Override
            public float at(float r) {
                float s = 1.0f - Easing.smoothstep(0.0f, 1.0f, r);
                return 0.75f * s * s + 0.25f * (float)Math.exp(-r * r / 0.02f);
            }
        }), 256, 256, true, false);
        SPARK = Textures.upload(Textures.radial(256, new Profile(){

            @Override
            public float at(float r) {
                float s = 1.0f - Easing.smoothstep(0.0f, 1.0f, r);
                return (float)Math.exp(-r * r / 0.012f) + 0.35f * s * s * s;
            }
        }), 256, 256, true, false);
        FLARE = Textures.upload(Textures.flare(256), 256, 256, true, false);
        LINE_GLOW = Textures.upload(Textures.lineProfile(new Profile(){

            @Override
            public float at(float d) {
                float s = 1.0f - Easing.smoothstep(0.0f, 1.0f, d);
                return 0.8f * s * s + 0.2f * (float)Math.exp(-d * d / 0.02f);
            }
        }), 4, 256, true, false);
        LINE_CORE = Textures.upload(Textures.lineProfile(new Profile(){

            @Override
            public float at(float d) {
                return 1.0f - Easing.smoothstep(0.55f, 1.0f, d);
            }
        }), 4, 256, true, false);
        WAVE = Textures.upload(Textures.waveProfile(), 4, 256, true, false);
        GROUND_GLOW = Textures.upload(Textures.radial(256, new Profile(){

            @Override
            public float at(float r) {
                float fill = 0.3f * (1.0f - Easing.smoothstep(0.0f, 0.92f, r));
                float d = (r - 0.8f) / 0.075f;
                float rim = 0.9f * (float)Math.exp(-d * d);
                return (fill + rim) * (1.0f - Easing.smoothstep(0.9f, 1.0f, r));
            }
        }), 256, 256, true, false);
        HEART = Textures.upload(Textures.icon(Textures.heartShape(), 256), 256, 256, true, false);
        STAR = Textures.upload(Textures.icon(Textures.starShape(0.5f, 0.52f, 0.44f, 0.2f), 256), 256, 256, true, false);
        RUNES = Textures.upload(Textures.runes(128), 1024, 128, true, false);
        STREAKS = Textures.upload(Textures.streaks(256), 256, 256, true, true);
        for (int i = 0; i < 5; ++i) {
            Textures.generateNeon(i);
        }
        Textures.generateEffectTextures();
        FuriahsVisuals.LOG.info("Generated effect textures in {} ms", new Object[]{(System.nanoTime() - start) / 1000000L});
    }

    public static void ensureTrailsLoaded() {
        Textures.ensureLoaded();
        if (trailsLoaded) {
            return;
        }
        trailsLoaded = true;
        SHOE_PRINT = Textures.upload(Textures.icon(Textures.shoeShape(), 128), 128, 128, true, false);
        BARE_PRINT = Textures.upload(Textures.icon(Textures.bareFootShape(), 128), 128, 128, true, false);
        PAW_PRINT = Textures.upload(Textures.icon(Textures.pawShape(), 128), 128, 128, true, false);
        NOTE = Textures.upload(Textures.icon(Textures.noteShape(), 128), 128, 128, true, false);
        FLAME = Textures.upload(Textures.flames(64, 128, 4), 256, 128, true, false);
    }

    private static int[] flames(int fw, int fh, int frames) {
        int w = fw * frames;
        int[] px = new int[w * fh];
        for (int f = 0; f < frames; ++f) {
            float scroll = (float)f / (float)frames;
            for (int y = 0; y < fh; ++y) {
                float v = 1.0f - ((float)y + 0.5f) / (float)fh;
                for (int x = 0; x < fw; ++x) {
                    float u = ((float)x + 0.5f) / (float)fw;
                    float n = 0.6f * Textures.valueNoise(u * 3.0f, (v - scroll) * 4.0f, 4, 41) + 0.4f * Textures.valueNoise(u * 6.0f, (v - scroll) * 8.0f, 8, 53);
                    float sway = (n - 0.5f) * 0.34f * v;
                    float hw = 0.4f * (float)Math.pow(1.0f - v, 0.7) * Easing.smoothstep(0.0f, 0.24f, v + 0.05f);
                    float d = Math.abs(u - 0.5f + sway);
                    float body = 1.0f - Easing.smoothstep(hw * 0.5f, hw + 0.025f, d);
                    float tip = 1.0f - Easing.smoothstep(0.72f, 1.0f, v + (n - 0.5f) * 0.3f);
                    px[y * w + f * fw + x] = Textures.white(Easing.clamp01(body * tip * (0.7f + 0.3f * n)));
                }
            }
        }
        return px;
    }

    private static Shape shoeShape() {
        Area a = new Area(new Ellipse2D.Float(0.22f, 0.0f, 0.56f, 0.56f));
        a.add(new Area(new RoundRectangle2D.Float(0.3f, 0.3f, 0.4f, 0.34f, 0.18f, 0.18f)));
        a.add(new Area(new Ellipse2D.Float(0.28f, 0.6f, 0.44f, 0.4f)));
        return a;
    }

    private static Shape bareFootShape() {
        float[][] toes;
        Area a = new Area(new Ellipse2D.Float(0.27f, 0.22f, 0.46f, 0.5f));
        a.add(new Area(new Ellipse2D.Float(0.31f, 0.58f, 0.36f, 0.42f)));
        for (float[] t : toes = new float[][]{{0.25f, 0.08f, 0.17f}, {0.42f, 0.02f, 0.13f}, {0.55f, 0.03f, 0.11f}, {0.66f, 0.08f, 0.1f}, {0.74f, 0.16f, 0.09f}}) {
            a.add(new Area(new Ellipse2D.Float(t[0], t[1], t[2], t[2] * 1.15f)));
        }
        return a;
    }

    private static Shape pawShape() {
        float[][] beans;
        Path2D.Float pad = new Path2D.Float();
        pad.moveTo(0.5f, 0.42f);
        pad.curveTo(0.72f, 0.42f, 0.86f, 0.62f, 0.82f, 0.8f);
        pad.curveTo(0.78f, 0.98f, 0.6f, 0.92f, 0.5f, 0.9f);
        pad.curveTo(0.4f, 0.92f, 0.22f, 0.98f, 0.18f, 0.8f);
        pad.curveTo(0.14f, 0.62f, 0.28f, 0.42f, 0.5f, 0.42f);
        pad.closePath();
        Area a = new Area(pad);
        for (float[] b : beans = new float[][]{{0.08f, 0.32f}, {0.28f, 0.1f}, {0.52f, 0.1f}, {0.72f, 0.32f}}) {
            a.add(new Area(new Ellipse2D.Float(b[0], b[1], 0.2f, 0.24f)));
        }
        return a;
    }

    private static Shape noteShape() {
        Area a = new Area(new Ellipse2D.Float(0.12f, 0.66f, 0.42f, 0.3f));
        a.transform(AffineTransform.getRotateInstance(-0.35, 0.33, 0.81));
        a.add(new Area(new Rectangle2D.Float(0.45f, 0.06f, 0.09f, 0.78f)));
        Path2D.Float flag = new Path2D.Float();
        flag.moveTo(0.54f, 0.06f);
        flag.curveTo(0.66f, 0.18f, 0.9f, 0.24f, 0.84f, 0.5f);
        flag.curveTo(0.8f, 0.36f, 0.66f, 0.3f, 0.54f, 0.28f);
        flag.closePath();
        a.add(new Area(flag));
        return a;
    }

    public static void ensureKillLoaded() {
        while (!Textures.warmKill()) {
        }
    }

    public static boolean warmKill() {
        Textures.ensureLoaded();
        switch (killStep) {
            case 0: {
                KILL_X = Textures.upload(Textures.icon(Textures.crossShape(), 256), 256, 256, true, false);
                break;
            }
            case 1: {
                KILL_CROWN = Textures.upload(Textures.icon(Textures.crownShape(), 256), 256, 256, true, false);
                break;
            }
            case 2: {
                STONE = Textures.upload(Textures.stone(128), 128, 128, true, true);
                break;
            }
            case 3: {
                VIGNETTE = Textures.upload(Textures.vignette(256), 256, 256, false, false);
                break;
            }
            default: {
                return true;
            }
        }
        return ++killStep >= 4;
    }

    private static int[] vignette(int size) {
        int[] px = new int[size * size];
        float half = (float)size / 2.0f;
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float dx = Math.abs(((float)x + 0.5f - half) / half);
                float dy = Math.abs(((float)y + 0.5f - half) / half);
                float r = (float)Math.pow(Math.pow(dx, 4.0) + Math.pow(dy, 4.0), 0.25);
                float a = Easing.smoothstep(0.55f, 1.02f, r);
                px[y * size + x] = Textures.white(a * a);
            }
        }
        return px;
    }

    private static Shape crossShape() {
        RoundRectangle2D.Float bar = new RoundRectangle2D.Float(0.06f, 0.4f, 0.88f, 0.2f, 0.2f, 0.2f);
        Area a = new Area(AffineTransform.getRotateInstance(0.7853981633974483, 0.5, 0.5).createTransformedShape(bar));
        a.add(new Area(AffineTransform.getRotateInstance(-0.7853981633974483, 0.5, 0.5).createTransformedShape(bar)));
        return a;
    }

    private static Shape crownShape() {
        Path2D.Float p = new Path2D.Float();
        p.moveTo(0.1f, 0.78f);
        p.lineTo(0.1f, 0.3f);
        p.lineTo(0.3f, 0.52f);
        p.lineTo(0.5f, 0.2f);
        p.lineTo(0.7f, 0.52f);
        p.lineTo(0.9f, 0.3f);
        p.lineTo(0.9f, 0.78f);
        p.closePath();
        Area a = new Area(p);
        a.add(new Area(new RoundRectangle2D.Float(0.08f, 0.76f, 0.84f, 0.12f, 0.06f, 0.06f)));
        for (float[] c : new float[][]{{0.1f, 0.26f}, {0.5f, 0.15f}, {0.9f, 0.26f}}) {
            a.add(new Area(new Ellipse2D.Float(c[0] - 0.065f, c[1] - 0.065f, 0.13f, 0.13f)));
        }
        return a;
    }

    private static int[] stone(int size) {
        int[] px = new int[size * size];
        Random rnd = new Random(4711L);
        float[] grid = new float[256];
        for (int i = 0; i < grid.length; ++i) {
            grid[i] = rnd.nextFloat();
        }
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float v = 0.0f;
                float amp = 0.5f;
                float total = 0.0f;
                for (int o = 0; o < 3; ++o) {
                    int cells = 4 << o;
                    float fx = (float)x / (float)size * (float)cells;
                    float fy = (float)y / (float)size * (float)cells;
                    int ix = (int)fx;
                    int iy = (int)fy;
                    float tx = fx - (float)ix;
                    float ty = fy - (float)iy;
                    tx = tx * tx * (3.0f - 2.0f * tx);
                    ty = ty * ty * (3.0f - 2.0f * ty);
                    float a = grid[(iy % cells * 16 + ix % cells) % grid.length];
                    float b = grid[(iy % cells * 16 + (ix + 1) % cells) % grid.length];
                    float c = grid[((iy + 1) % cells * 16 + ix % cells) % grid.length];
                    float d = grid[((iy + 1) % cells * 16 + (ix + 1) % cells) % grid.length];
                    v += amp * (a + (b - a) * tx + (c - a) * ty + (a - b - c + d) * tx * ty);
                    total += amp;
                    amp *= 0.5f;
                }
                float speck = rnd.nextFloat();
                float g = 0.58f + ((v /= total) - 0.5f) * 0.35f + (speck > 0.97f ? 0.12f : (speck < 0.03f ? -0.12f : 0.0f));
                int gi = Math.max(0, Math.min(255, Math.round(g * 255.0f)));
                px[y * size + x] = 0xFF000000 | gi << 16 | gi << 8 | gi;
            }
        }
        return px;
    }

    public static void ensureAmbienceLoaded() {
        Textures.ensureLoaded();
        if (ambienceLoaded) {
            return;
        }
        ambienceLoaded = true;
        long start = System.nanoTime();
        int[] soft = Textures.radial(256, new Profile(){

            @Override
            public float at(float r) {
                return 0.95f * (1.0f - Easing.smoothstep(0.35f, 0.62f, r)) + 0.05f * (1.0f - Easing.smoothstep(0.0f, 0.5f, r));
            }
        });
        int[] blur = Textures.radial(256, new Profile(){

            @Override
            public float at(float r) {
                return 0.8f * (float)Math.exp(-r * r / 0.22f) * (1.0f - Easing.smoothstep(0.85f, 1.0f, r));
            }
        });
        SNOW_ATLAS = Textures.upload(Textures.row(256, soft, Textures.snowCrystal(256), blur), 768, 256, true, false);
        FOLIAGE_ATLAS = Textures.upload(Textures.row(256, Textures.petal(256), Textures.leaf(256), Textures.maple(256)), 768, 256, true, false);
        BOKEH_CIRCLE = Textures.upload(Textures.bokeh(256, false, false), 256, 256, true, false);
        BOKEH_CIRCLE_SOFT = Textures.upload(Textures.bokeh(256, false, true), 256, 256, true, false);
        BOKEH_HEX = Textures.upload(Textures.bokeh(256, true, false), 256, 256, true, false);
        BOKEH_HEX_SOFT = Textures.upload(Textures.bokeh(256, true, true), 256, 256, true, false);
        MIST_ATLAS = Textures.upload(Textures.row(256, Textures.mist(256, 101), Textures.mist(256, 138), Textures.mist(256, 175), Textures.mist(256, 212)), 1024, 256, true, false);
        FuriahsVisuals.LOG.info("Generated ambience textures in {} ms", new Object[]{(System.nanoTime() - start) / 1000000L});
    }

    private static int[] row(int size, int[] ... cells) {
        int w = size * cells.length;
        int[] px = new int[w * size];
        for (int c = 0; c < cells.length; ++c) {
            for (int y = 0; y < size; ++y) {
                System.arraycopy(cells[c], y * size, px, y * w + c * size, size);
            }
        }
        return px;
    }

    private static int[] snowCrystal(int size) {
        return Textures.painted(size, 0.025f, 0.35f, new Painter(){

            @Override
            public void paint(Graphics2D g, float s) {
                g.scale(s, s);
                g.setColor(Color.WHITE);
                BasicStroke arm = new BasicStroke(0.018f, 1, 1);
                BasicStroke twig = new BasicStroke(0.012f, 1, 1);
                for (int i = 0; i < 6; ++i) {
                    float[][] branches;
                    double a = (double)i * Math.PI / 3.0 - 1.5707963267948966;
                    float cx = (float)Math.cos(a);
                    float cy = (float)Math.sin(a);
                    g.setStroke(arm);
                    g.draw(new Line2D.Float(0.5f + cx * 0.06f, 0.5f + cy * 0.06f, 0.5f + cx * 0.44f, 0.5f + cy * 0.44f));
                    g.setStroke(twig);
                    for (float[] b : branches = new float[][]{{0.16f, 0.1f}, {0.26f, 0.12f}, {0.35f, 0.075f}}) {
                        float bx = 0.5f + cx * b[0];
                        float by = 0.5f + cy * b[0];
                        for (int side = -1; side <= 1; side += 2) {
                            double t = a + (double)side * Math.PI / 3.0;
                            float ex = bx + (float)Math.cos(t) * b[1];
                            float ey = by + (float)Math.sin(t) * b[1];
                            g.draw(new Line2D.Float(bx, by, ex, ey));
                            if (!(b[1] >= 0.1f)) continue;
                            float mx = (bx + ex) / 2.0f;
                            float my = (by + ey) / 2.0f;
                            g.draw(new Line2D.Float(mx, my, mx + (float)Math.cos(a) * 0.035f, my + (float)Math.sin(a) * 0.035f));
                        }
                    }
                    Path2D.Float tip = new Path2D.Float();
                    float tx = 0.5f + cx * 0.44f;
                    float ty = 0.5f + cy * 0.44f;
                    float px = -cy * 0.018f;
                    float py = cx * 0.018f;
                    tip.moveTo(tx + cx * 0.03f, ty + cy * 0.03f);
                    tip.lineTo(tx + px, ty + py);
                    tip.lineTo(tx - cx * 0.03f, ty - cy * 0.03f);
                    tip.lineTo(tx - px, ty - py);
                    tip.closePath();
                    g.fill(tip);
                }
                Path2D.Float hex = new Path2D.Float();
                for (int i = 0; i < 6; ++i) {
                    double a = (double)i * Math.PI / 3.0 - 1.5707963267948966 + 0.5235987755982988;
                    float px = 0.5f + (float)Math.cos(a) * 0.07f;
                    float py = 0.5f + (float)Math.sin(a) * 0.07f;
                    if (i == 0) {
                        hex.moveTo(px, py);
                        continue;
                    }
                    hex.lineTo(px, py);
                }
                hex.closePath();
                g.setStroke(new BasicStroke(0.014f, 1, 1));
                g.draw(hex);
                g.setColor(new Color(1.0f, 1.0f, 1.0f, 0.45f));
                g.fill(hex);
            }
        });
    }

    private static int[] bokeh(int size, boolean hex, boolean soft) {
        int[] px = new int[size * size];
        float half = (float)size / 2.0f;
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float a;
                float d;
                float dx = ((float)x + 0.5f - half) / half;
                float dy = ((float)y + 0.5f - half) / half;
                float f = d = hex ? Textures.hexNorm(dx, dy) * 0.94f : (float)Math.sqrt(dx * dx + dy * dy);
                if (soft) {
                    a = (float)Math.exp(-d * d / 0.3f) * (1.0f - Easing.smoothstep(0.8f, 1.0f, d));
                } else {
                    float body = 0.62f + 0.16f * d * d;
                    float rim = 0.3f * (float)Math.exp(-((d - 0.88f) / 0.05f) * ((d - 0.88f) / 0.05f));
                    a = (body + rim) * (1.0f - Easing.smoothstep(0.9f, 0.95f, d));
                }
                px[y * size + x] = Textures.white(a);
            }
        }
        return px;
    }

    private static int[] mist(int size, int seed) {
        int[] px = new int[size * size];
        float half = (float)size / 2.0f;
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float dx = ((float)x + 0.5f - half) / half;
                float dy = ((float)y + 0.5f - half) / half;
                float r = (float)Math.sqrt(dx * dx + dy * dy);
                float u = ((float)x + 0.5f) / (float)size;
                float v = ((float)y + 0.5f) / (float)size;
                float n = 0.5f * Textures.valueNoise(u * 3.0f, v * 3.0f, 3, seed) + 0.3f * Textures.valueNoise(u * 6.0f, v * 6.0f, 6, seed + 13) + 0.2f * Textures.valueNoise(u * 12.0f, v * 12.0f, 12, seed + 29);
                float edge = r + (n - 0.5f) * 0.55f;
                float a = (1.0f - Easing.smoothstep(0.05f, 0.95f, edge)) * (0.45f + 0.55f * n);
                a *= a * 0.9f + 0.1f;
                int shade = Math.round((0.8f + 0.2f * Easing.clamp01(n * 1.3f)) * 255.0f);
                int alpha = Math.round(Easing.clamp01(a) * 255.0f);
                px[y * size + x] = alpha << 24 | shade << 16 | shade << 8 | shade;
            }
        }
        return px;
    }

    private static int[] maple(int size) {
        return Textures.painted(size, 0.02f, 0.3f, new Painter(){

            @Override
            public void paint(Graphics2D g, float s) {
                double a;
                int i;
                g.scale(s, s);
                Area leaf = new Area();
                double[] angles = new double[]{-90.0, -40.0, -140.0, 10.0, 190.0};
                double[] lengths = new double[]{0.42, 0.34, 0.34, 0.24, 0.24};
                for (i = 0; i < angles.length; ++i) {
                    a = Math.toRadians(angles[i]);
                    double l = lengths[i];
                    double cx = 0.5;
                    double cy = 0.56;
                    double tx = cx + Math.cos(a) * l;
                    double ty = cy + Math.sin(a) * l;
                    double nx = -Math.sin(a);
                    double ny = Math.cos(a);
                    Path2D.Double lobe = new Path2D.Double();
                    lobe.moveTo(cx, cy);
                    lobe.lineTo(cx + Math.cos(a) * l * 0.45 + nx * l * 0.28, cy + Math.sin(a) * l * 0.45 + ny * l * 0.28);
                    lobe.lineTo(cx + Math.cos(a) * l * 0.62 + nx * l * 0.16, cy + Math.sin(a) * l * 0.62 + ny * l * 0.16);
                    lobe.lineTo(tx, ty);
                    lobe.lineTo(cx + Math.cos(a) * l * 0.62 - nx * l * 0.16, cy + Math.sin(a) * l * 0.62 - ny * l * 0.16);
                    lobe.lineTo(cx + Math.cos(a) * l * 0.45 - nx * l * 0.28, cy + Math.sin(a) * l * 0.45 - ny * l * 0.28);
                    lobe.closePath();
                    leaf.add(new Area(lobe));
                }
                g.setColor(new Color(1.0f, 1.0f, 1.0f, 0.9f));
                g.fill(leaf);
                g.setClip(leaf);
                g.setComposite(AlphaComposite.getInstance(8, 0.4f));
                g.setStroke(new BasicStroke(0.012f, 1, 1));
                for (i = 0; i < angles.length; ++i) {
                    a = Math.toRadians(angles[i]);
                    g.draw(new Line2D.Double(0.5, 0.56, 0.5 + Math.cos(a) * lengths[i] * 0.9, 0.56 + Math.sin(a) * lengths[i] * 0.9));
                }
                g.setComposite(AlphaComposite.SrcOver);
                g.setClip(null);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(0.02f, 1, 1));
                g.draw(new Line2D.Float(0.5f, 0.56f, 0.52f, 0.95f));
            }
        });
    }

    private static void generateEffectTextures() {
        RAY = Textures.upload(Textures.ray(64, 256), 64, 256, true, false);
        STREAK = Textures.upload(Textures.streak(256, 64), 256, 64, true, false);
        SMOKE = Textures.upload(Textures.smoke(128), 128, 128, true, false);
        BROKEN_HEART = Textures.upload(Textures.icon(Textures.brokenHeartShape(), 256), 256, 256, true, false);
        SPARKLE = Textures.upload(Textures.icon(Textures.sparkleShape(), 256), 256, 256, true, false);
        SKULL = Textures.upload(Textures.icon(Textures.skullShape(), 256), 256, 256, true, false);
        FEATHER = Textures.upload(Textures.feather(256), 256, 256, true, false);
        PETAL = Textures.upload(Textures.petal(256), 256, 256, true, false);
        LEAF = Textures.upload(Textures.leaf(256), 256, 256, true, false);
        SNOWFLAKE = Textures.upload(Textures.snowflake(256), 256, 256, true, false);
        RADIAL_FILL = Textures.upload(Textures.radial(256, new Profile(){

            @Override
            public float at(float r) {
                return (float)Math.pow(r, 1.8) * (1.0f - Easing.smoothstep(0.88f, 1.0f, r));
            }
        }), 256, 256, true, false);
        HEX_FILL = Textures.upload(Textures.hexFill(256), 256, 256, true, false);
        BUBBLE = Textures.upload(Textures.bubble(128), 128, 128, true, false);
    }

    private static int[] ray(int w, int h) {
        int[] px = new int[w * h];
        for (int y = 0; y < h; ++y) {
            float v = ((float)y + 0.5f) / (float)h;
            float along = (float)Math.pow(1.0f - v, 1.7) * Easing.smoothstep(0.0f, 0.05f, v);
            for (int x = 0; x < w; ++x) {
                float d = Math.abs(((float)x + 0.5f) / (float)w * 2.0f - 1.0f);
                float across = 1.0f - Easing.smoothstep(0.0f, 1.0f, d);
                px[y * w + x] = Textures.white(along * across * across);
            }
        }
        return px;
    }

    private static int[] streak(int w, int h) {
        int[] px = new int[w * h];
        for (int y = 0; y < h; ++y) {
            float dy = ((float)y + 0.5f) / (float)h * 2.0f - 1.0f;
            float across = (float)(Math.exp((double)(-dy * dy) / 0.006) + 0.25 * Math.exp((double)(-dy * dy) / 0.08));
            for (int x = 0; x < w; ++x) {
                float dx = Math.abs(((float)x + 0.5f) / (float)w * 2.0f - 1.0f);
                float along = (float)Math.pow(1.0f - dx, 2.6);
                px[y * w + x] = Textures.white(across * along * (1.0f - Easing.smoothstep(0.7f, 1.0f, Math.abs(dy))));
            }
        }
        return px;
    }

    private static float valueNoise(float x, float y, int cells, int seed) {
        int x0 = (int)Math.floor(x);
        int y0 = (int)Math.floor(y);
        float fx = x - (float)x0;
        float fy = y - (float)y0;
        float sx = fx * fx * (3.0f - 2.0f * fx);
        float sy = fy * fy * (3.0f - 2.0f * fy);
        float a = Textures.lattice(x0, y0, cells, seed);
        float b = Textures.lattice(x0 + 1, y0, cells, seed);
        float c = Textures.lattice(x0, y0 + 1, cells, seed);
        float d = Textures.lattice(x0 + 1, y0 + 1, cells, seed);
        return a + (b - a) * sx + (c + (d - c) * sx - (a + (b - a) * sx)) * sy;
    }

    private static float lattice(int x, int y, int cells, int seed) {
        int h = Math.floorMod(x, cells) * 374761393 + Math.floorMod(y, cells) * 668265263 + seed * 144665;
        h = (h ^ h >>> 13) * 1274126177;
        return (float)((h ^ h >>> 16) & 0xFFFF) / 65535.0f;
    }

    private static int[] smoke(int size) {
        int[] px = new int[size * size];
        float half = (float)size / 2.0f;
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float dx = ((float)x + 0.5f - half) / half;
                float dy = ((float)y + 0.5f - half) / half;
                float r = (float)Math.sqrt(dx * dx + dy * dy);
                float u = ((float)x + 0.5f) / (float)size;
                float v = ((float)y + 0.5f) / (float)size;
                float n = 0.5f * Textures.valueNoise(u * 4.0f, v * 4.0f, 4, 11) + 0.3f * Textures.valueNoise(u * 8.0f, v * 8.0f, 8, 23) + 0.2f * Textures.valueNoise(u * 16.0f, v * 16.0f, 16, 37);
                float edge = r + (n - 0.5f) * 0.45f;
                float a = (1.0f - Easing.smoothstep(0.2f, 0.95f, edge)) * (0.55f + 0.45f * n);
                int shade = Math.round((0.72f + 0.28f * Easing.clamp01(n * 1.2f)) * 255.0f);
                int alpha = Math.round(Easing.clamp01(a) * 255.0f);
                px[y * size + x] = alpha << 24 | shade << 16 | shade << 8 | shade;
            }
        }
        return px;
    }

    private static Shape brokenHeartShape() {
        Path2D.Float zig = new Path2D.Float();
        zig.moveTo(0.5f, -0.1f);
        zig.lineTo(0.5f, 0.18f);
        zig.lineTo(0.43f, 0.34f);
        zig.lineTo(0.56f, 0.5f);
        zig.lineTo(0.45f, 0.66f);
        zig.lineTo(0.52f, 1.1f);
        Path2D.Float leftRegion = new Path2D.Float(zig);
        leftRegion.lineTo(-0.2f, 1.1f);
        leftRegion.lineTo(-0.2f, -0.1f);
        leftRegion.closePath();
        Area heart = new Area(Textures.heartShape());
        Area left = new Area(heart);
        left.intersect(new Area(leftRegion));
        Area right = new Area(heart);
        right.subtract(new Area(leftRegion));
        AffineTransform tl = new AffineTransform();
        tl.translate(-0.05f, 0.015f);
        tl.rotate(-0.12, 0.5, 0.8);
        AffineTransform tr = new AffineTransform();
        tr.translate(0.05f, 0.015f);
        tr.rotate(0.12, 0.5, 0.8);
        Area out = left.createTransformedArea(tl);
        out.add(right.createTransformedArea(tr));
        AffineTransform fit = new AffineTransform();
        fit.translate(0.06, 0.03);
        fit.scale(0.88, 0.88);
        return out.createTransformedArea(fit);
    }

    private static Shape sparkleShape() {
        Path2D.Float p = new Path2D.Float();
        p.moveTo(0.5f, 0.0f);
        p.quadTo(0.53f, 0.47f, 1.0f, 0.5f);
        p.quadTo(0.53f, 0.53f, 0.5f, 1.0f);
        p.quadTo(0.47f, 0.53f, 0.0f, 0.5f);
        p.quadTo(0.47f, 0.47f, 0.5f, 0.0f);
        p.closePath();
        return p;
    }

    private static Shape skullShape() {
        Area skull = new Area(new Ellipse2D.Float(0.12f, 0.04f, 0.76f, 0.7f));
        skull.add(new Area(new RoundRectangle2D.Float(0.27f, 0.5f, 0.46f, 0.42f, 0.12f, 0.12f)));
        skull.subtract(new Area(new Ellipse2D.Float(0.24f, 0.33f, 0.2f, 0.22f)));
        skull.subtract(new Area(new Ellipse2D.Float(0.56f, 0.33f, 0.2f, 0.22f)));
        Path2D.Float nose = new Path2D.Float();
        nose.moveTo(0.5f, 0.57f);
        nose.lineTo(0.44f, 0.69f);
        nose.lineTo(0.56f, 0.69f);
        nose.closePath();
        skull.subtract(new Area(nose));
        for (float tx : new float[]{0.39f, 0.47f, 0.55f}) {
            skull.subtract(new Area(new Rectangle2D.Float(tx, 0.79f, 0.035f, 0.14f)));
        }
        return skull;
    }

    private static int[] painted(int size, float glowRadius, float glowStrength, Painter painter) {
        BufferedImage img = new BufferedImage(size, size, 2);
        Graphics2D g = Textures.graphics(img);
        painter.paint(g, size);
        g.dispose();
        float[] shape = Textures.alphaOf(img);
        float[] glow = glowRadius > 0.0f ? Textures.blur(shape, size, size, Math.round((float)size * glowRadius)) : null;
        int[] px = new int[size * size];
        for (int i = 0; i < px.length; ++i) {
            px[i] = Textures.white(glow == null ? shape[i] : Math.max(shape[i], glow[i] * glowStrength));
        }
        return px;
    }

    private static int[] feather(int size) {
        return Textures.painted(size, 0.02f, 0.35f, new Painter(){

            @Override
            public void paint(Graphics2D g, float s) {
                g.scale(s, s);
                Path2D.Float vane = new Path2D.Float();
                vane.moveTo(0.52f, 0.06f);
                vane.curveTo(0.72f, 0.2f, 0.74f, 0.52f, 0.56f, 0.84f);
                vane.lineTo(0.5f, 0.84f);
                vane.curveTo(0.28f, 0.6f, 0.3f, 0.26f, 0.52f, 0.06f);
                vane.closePath();
                Area area = new Area(vane);
                for (float[] cut : new float[][]{{0.66f, 0.36f, 0.56f, 0.44f}, {0.36f, 0.5f, 0.47f, 0.56f}, {0.65f, 0.6f, 0.55f, 0.66f}}) {
                    Path2D.Float slit = new Path2D.Float();
                    slit.moveTo(cut[0], cut[1] - 0.012f);
                    slit.lineTo(cut[2], cut[3]);
                    slit.lineTo(cut[0], cut[1] + 0.012f);
                    slit.closePath();
                    area.subtract(new Area(slit));
                }
                g.setColor(new Color(1.0f, 1.0f, 1.0f, 0.78f));
                g.fill(area);
                g.setClip(area);
                g.setColor(new Color(1.0f, 1.0f, 1.0f, 0.28f));
                g.setStroke(new BasicStroke(0.006f));
                for (int i = 0; i < 26; ++i) {
                    float y0 = 0.1f + (float)i * 0.03f;
                    g.draw(new Line2D.Float(0.52f, y0, 0.78f, y0 - 0.1f));
                    g.draw(new Line2D.Float(0.52f, y0, 0.26f, y0 - 0.1f));
                }
                g.setClip(null);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(0.018f, 1, 1));
                Path2D.Float shaft = new Path2D.Float();
                shaft.moveTo(0.52f, 0.08f);
                shaft.curveTo(0.56f, 0.4f, 0.54f, 0.7f, 0.5f, 0.96f);
                g.draw(shaft);
            }
        });
    }

    private static int[] petal(int size) {
        return Textures.painted(size, 0.03f, 0.3f, new Painter(){

            @Override
            public void paint(Graphics2D g, float s) {
                g.scale(s, s);
                Path2D.Float p = new Path2D.Float();
                p.moveTo(0.5f, 0.94f);
                p.curveTo(0.2f, 0.78f, 0.1f, 0.4f, 0.26f, 0.14f);
                p.curveTo(0.34f, 0.04f, 0.46f, 0.08f, 0.5f, 0.18f);
                p.curveTo(0.54f, 0.08f, 0.66f, 0.04f, 0.74f, 0.14f);
                p.curveTo(0.9f, 0.4f, 0.8f, 0.78f, 0.5f, 0.94f);
                p.closePath();
                g.setColor(new Color(1.0f, 1.0f, 1.0f, 0.86f));
                g.fill(p);
                g.setClip(p);
                g.setColor(new Color(1.0f, 1.0f, 1.0f, 0.35f));
                g.setStroke(new BasicStroke(0.012f, 1, 1));
                g.draw(new Line2D.Float(0.5f, 0.9f, 0.5f, 0.3f));
                g.draw(new Line2D.Float(0.5f, 0.8f, 0.36f, 0.36f));
                g.draw(new Line2D.Float(0.5f, 0.8f, 0.64f, 0.36f));
                g.setClip(null);
            }
        });
    }

    private static int[] leaf(int size) {
        return Textures.painted(size, 0.02f, 0.3f, new Painter(){

            @Override
            public void paint(Graphics2D g, float s) {
                g.scale(s, s);
                Path2D.Float p = new Path2D.Float();
                p.moveTo(0.5f, 0.82f);
                p.curveTo(0.16f, 0.68f, 0.18f, 0.28f, 0.5f, 0.04f);
                p.curveTo(0.82f, 0.28f, 0.84f, 0.68f, 0.5f, 0.82f);
                p.closePath();
                Area area = new Area(p);
                g.setColor(new Color(1.0f, 1.0f, 1.0f, 0.9f));
                g.fill(area);
                g.setClip(area);
                g.setComposite(AlphaComposite.getInstance(8, 0.45f));
                g.setStroke(new BasicStroke(0.014f, 1, 1));
                g.draw(new Line2D.Float(0.5f, 0.8f, 0.5f, 0.1f));
                for (int i = 0; i < 5; ++i) {
                    float y0 = 0.7f - (float)i * 0.12f;
                    g.draw(new Line2D.Float(0.5f, y0, 0.3f, y0 - 0.12f));
                    g.draw(new Line2D.Float(0.5f, y0, 0.7f, y0 - 0.12f));
                }
                g.setComposite(AlphaComposite.SrcOver);
                g.setClip(null);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(0.02f, 1, 1));
                g.draw(new Line2D.Float(0.5f, 0.8f, 0.52f, 0.96f));
            }
        });
    }

    private static int[] snowflake(int size) {
        return Textures.painted(size, 0.035f, 0.45f, new Painter(){

            @Override
            public void paint(Graphics2D g, float s) {
                g.scale(s, s);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(0.034f, 1, 1));
                for (int i = 0; i < 6; ++i) {
                    double a = (double)i * Math.PI / 3.0;
                    float cx = (float)Math.cos(a);
                    float cy = (float)Math.sin(a);
                    g.draw(new Line2D.Float(0.5f, 0.5f, 0.5f + cx * 0.4f, 0.5f + cy * 0.4f));
                    for (float d : new float[]{0.2f, 0.3f}) {
                        float bx = 0.5f + cx * d;
                        float by = 0.5f + cy * d;
                        float len = d == 0.2f ? 0.1f : 0.07f;
                        for (int side = -1; side <= 1; side += 2) {
                            double b = a + (double)side * Math.PI / 3.0;
                            g.draw(new Line2D.Float(bx, by, bx + (float)Math.cos(b) * len, by + (float)Math.sin(b) * len));
                        }
                    }
                }
                Path2D.Float hex = new Path2D.Float();
                for (int i = 0; i < 6; ++i) {
                    double a = (double)i * Math.PI / 3.0 + 0.5235987755982988;
                    float px = 0.5f + (float)Math.cos(a) * 0.07f;
                    float py = 0.5f + (float)Math.sin(a) * 0.07f;
                    if (i == 0) {
                        hex.moveTo(px, py);
                        continue;
                    }
                    hex.lineTo(px, py);
                }
                hex.closePath();
                g.fill(hex);
            }
        });
    }

    public static float hexNorm(float x, float y) {
        float ax = Math.abs(x);
        float ay = Math.abs(y);
        return Math.max(ay, 0.8660254f * ax + 0.5f * ay) / 0.8660254f;
    }

    private static int[] hexFill(int size) {
        int[] px = new int[size * size];
        float half = (float)size / 2.0f;
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float dx = ((float)x + 0.5f - half) / half;
                float dy = ((float)y + 0.5f - half) / half;
                float d = Textures.hexNorm(dx, dy);
                if (d >= 1.0f) continue;
                float fill = 0.15f + 0.55f * d * d;
                float rim = (float)Math.exp(-((d - 0.93f) / 0.035f) * ((d - 0.93f) / 0.035f));
                px[y * size + x] = Textures.white((fill + rim) * (1.0f - Easing.smoothstep(0.96f, 1.0f, d)));
            }
        }
        return px;
    }

    private static int[] bubble(int size) {
        int[] px = new int[size * size];
        float half = (float)size / 2.0f;
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float dx = ((float)x + 0.5f - half) / half;
                float dy = ((float)y + 0.5f - half) / half;
                float r = (float)Math.sqrt(dx * dx + dy * dy);
                if (r >= 1.0f) continue;
                float rim = (float)Math.exp(-((r - 0.72f) / 0.12f) * ((r - 0.72f) / 0.12f));
                float body = 0.22f * (1.0f - Easing.smoothstep(0.6f, 0.85f, r));
                float hx = dx + 0.3f;
                float hy = dy + 0.3f;
                float highlight = (float)Math.exp(-(hx * hx + hy * hy) / 0.018f);
                float a = (rim * 0.9f + body + highlight) * (1.0f - Easing.smoothstep(0.86f, 1.0f, r));
                px[y * size + x] = Textures.white(a);
            }
        }
        return px;
    }

    private static int[] filled(int w, int h) {
        int[] px = new int[w * h];
        Arrays.fill(px, -1);
        return px;
    }

    private static int[] radial(int size, Profile profile) {
        int[] px = new int[size * size];
        float half = (float)size / 2.0f;
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float dx = ((float)x + 0.5f - half) / half;
                float dy = ((float)y + 0.5f - half) / half;
                float r = (float)Math.sqrt(dx * dx + dy * dy);
                float a = r >= 1.0f ? 0.0f : profile.at(r);
                px[y * size + x] = Textures.white(a);
            }
        }
        return px;
    }

    private static int[] lineProfile(Profile profile) {
        int w = 4;
        int h = 256;
        int[] px = new int[w * h];
        for (int y = 0; y < h; ++y) {
            float d = Math.abs(((float)y + 0.5f) / (float)h * 2.0f - 1.0f);
            int c = Textures.white(profile.at(d));
            for (int x = 0; x < w; ++x) {
                px[y * w + x] = c;
            }
        }
        return px;
    }

    private static int[] waveProfile() {
        int w = 4;
        int h = 256;
        int[] px = new int[w * h];
        for (int y = 0; y < h; ++y) {
            float v = ((float)y + 0.5f) / (float)h;
            float body = (float)Math.pow(v, 2.4);
            float front = 1.0f - Easing.smoothstep(0.88f, 1.0f, v);
            float inner = Easing.smoothstep(0.0f, 0.08f, v);
            int c = Textures.white(body * front * inner * 1.15f);
            for (int x = 0; x < w; ++x) {
                px[y * w + x] = c;
            }
        }
        return px;
    }

    private static int[] flare(int size) {
        int[] px = new int[size * size];
        float half = (float)size / 2.0f;
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float dx = ((float)x + 0.5f - half) / half;
                float dy = ((float)y + 0.5f - half) / half;
                float r2 = dx * dx + dy * dy;
                if (r2 >= 1.0f) continue;
                float window = (1.0f - r2) * (1.0f - r2);
                float h = (float)Math.exp(-dy * dy / 9.0E-4f) * (1.0f - Math.abs(dx));
                float v = (float)Math.exp(-dx * dx / 9.0E-4f) * (1.0f - Math.abs(dy));
                float d1 = (dx - dy) * 0.7071f;
                float d2 = (dx + dy) * 0.7071f;
                float diag = 0.35f * ((float)Math.exp(-d1 * d1 / 6.0E-4f) + (float)Math.exp(-d2 * d2 / 6.0E-4f)) * (1.0f - (float)Math.sqrt(r2));
                float centre = (float)Math.exp(-r2 / 0.012f);
                px[y * size + x] = Textures.white((h * h + v * v + diag + centre) * window);
            }
        }
        return px;
    }

    private static int[] streaks(int size) {
        int[] px = new int[size * size];
        for (int x = 0; x < size; ++x) {
            double u = (double)x / (double)size * Math.PI * 2.0;
            double col = 0.5 + 0.22 * Math.sin(u * 3.0 + 0.7) + 0.16 * Math.sin(u * 7.0 + 2.1) + 0.12 * Math.sin(u * 13.0 + 4.4);
            col = Math.max(0.0, Math.min(1.0, col));
            col = col * col * 1.3;
            double phase = Math.sin(u * 5.0 + 1.3) * 2.0;
            for (int y = 0; y < size; ++y) {
                double v = (double)y / (double)size * Math.PI * 2.0;
                double along = 0.55 + 0.45 * Math.sin(v * 2.0 + phase) * Math.sin(v + phase * 0.5 + u);
                px[y * size + x] = Textures.white((float)(col * along));
            }
        }
        return px;
    }

    private static Shape heartShape() {
        Path2D.Float p = new Path2D.Float();
        int n = 200;
        for (int i = 0; i <= n; ++i) {
            double t = (double)i / (double)n * Math.PI * 2.0;
            double x = 16.0 * Math.pow(Math.sin(t), 3.0);
            double y = 13.0 * Math.cos(t) - 5.0 * Math.cos(2.0 * t) - 2.0 * Math.cos(3.0 * t) - Math.cos(4.0 * t);
            float px = (float)(0.5 + x / 36.0);
            float py = (float)(0.46 - y / 36.0);
            if (i == 0) {
                p.moveTo(px, py);
                continue;
            }
            p.lineTo(px, py);
        }
        p.closePath();
        return p;
    }

    private static Shape starShape(float cx, float cy, float outer, float inner) {
        Path2D.Float p = new Path2D.Float();
        for (int i = 0; i < 10; ++i) {
            double a = -1.5707963267948966 + (double)i * Math.PI / 5.0;
            float r = i % 2 == 0 ? outer : inner;
            float x = cx + (float)Math.cos(a) * r;
            float y = cy + (float)Math.sin(a) * r;
            if (i == 0) {
                p.moveTo(x, y);
                continue;
            }
            p.lineTo(x, y);
        }
        p.closePath();
        return p;
    }

    private static int[] icon(Shape unitShape, int size) {
        BufferedImage img = new BufferedImage(size, size, 2);
        Graphics2D g = Textures.graphics(img);
        float inset = (float)size * 0.16f;
        AffineTransform tx = new AffineTransform();
        tx.translate(inset, inset);
        tx.scale((float)size - inset * 2.0f, (float)size - inset * 2.0f);
        Shape s = tx.createTransformedShape(unitShape);
        g.setColor(Color.WHITE);
        g.fill(s);
        g.setStroke(new BasicStroke((float)size * 0.02f, 1, 1));
        g.draw(s);
        g.dispose();
        float[] shape = Textures.alphaOf(img);
        float[] glow = Textures.blur(shape, size, size, Math.round((float)size * 0.05f));
        int[] px = new int[size * size];
        for (int i = 0; i < px.length; ++i) {
            px[i] = Textures.white(Math.max(shape[i], glow[i] * 0.55f));
        }
        return px;
    }

    private static int[] runes(int cell) {
        float[][][] glyphs = new float[][][]{new float[][]{{0.35f, 0.1f, 0.35f, 0.9f}, {0.35f, 0.28f, 0.7f, 0.1f}, {0.35f, 0.5f, 0.7f, 0.32f}}, new float[][]{{0.3f, 0.9f, 0.3f, 0.12f, 0.7f, 0.34f, 0.7f, 0.9f}}, new float[][]{{0.35f, 0.1f, 0.35f, 0.9f}, {0.35f, 0.3f, 0.68f, 0.5f, 0.35f, 0.7f}}, new float[][]{{0.35f, 0.1f, 0.35f, 0.9f}, {0.35f, 0.12f, 0.7f, 0.32f}, {0.35f, 0.38f, 0.7f, 0.58f}}, new float[][]{{0.35f, 0.9f, 0.35f, 0.1f, 0.68f, 0.3f, 0.35f, 0.5f, 0.7f, 0.9f}}, new float[][]{{0.68f, 0.18f, 0.32f, 0.5f, 0.68f, 0.82f}}, new float[][]{{0.25f, 0.15f, 0.75f, 0.85f}, {0.75f, 0.15f, 0.25f, 0.85f}}, new float[][]{{0.5f, 0.1f, 0.5f, 0.9f}, {0.5f, 0.45f, 0.24f, 0.14f}, {0.5f, 0.45f, 0.76f, 0.14f}}};
        int w = cell * 8;
        BufferedImage img = new BufferedImage(w, cell, 2);
        Graphics2D g = Textures.graphics(img);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke((float)cell * 0.075f, 1, 1));
        for (int i = 0; i < 8; ++i) {
            float ox = i * cell;
            for (float[] line : glyphs[i]) {
                Path2D.Float p = new Path2D.Float();
                p.moveTo(ox + line[0] * (float)cell, line[1] * (float)cell);
                for (int k = 2; k < line.length; k += 2) {
                    p.lineTo(ox + line[k] * (float)cell, line[k + 1] * (float)cell);
                }
                g.draw(p);
            }
        }
        g.dispose();
        float[] shape = Textures.alphaOf(img);
        float[] glow = Textures.blur(shape, w, cell, Math.round((float)cell * 0.06f));
        int[] px = new int[w * cell];
        for (int i = 0; i < px.length; ++i) {
            px[i] = Textures.white(Math.max(shape[i], glow[i] * 0.6f));
        }
        return px;
    }

    private static void generateNeon(int index) {
        int size = 256;
        float box = (float)size * 0.64f;
        float offset = ((float)size - box) / 2.0f;
        AffineTransform tx = new AffineTransform();
        tx.translate(offset, offset);
        tx.scale(box, box);
        Shape[] strokes = Textures.neonShapes(index);
        float bodyWidth = box * 0.075f;
        int[] body = Textures.strokeImage(strokes, tx, size, bodyWidth, index == 3);
        int[] core = Textures.strokeImage(strokes, tx, size, bodyWidth * 0.38f, index == 3);
        int small = size / 2;
        float[] a = new float[small * small];
        for (int y = 0; y < small; ++y) {
            for (int x = 0; x < small; ++x) {
                float sum = 0.0f;
                for (int yy = 0; yy < 2; ++yy) {
                    for (int xx = 0; xx < 2; ++xx) {
                        sum += (float)(body[(y * 2 + yy) * size + x * 2 + xx] >>> 24) / 255.0f;
                    }
                }
                a[y * small + x] = sum / 4.0f;
            }
        }
        float[] blurred = Textures.blur(a, small, small, 8);
        float max = 1.0E-4f;
        for (float v : blurred) {
            max = Math.max(max, v);
        }
        int[] glow = new int[small * small];
        for (int i = 0; i < glow.length; ++i) {
            glow[i] = Textures.white(Math.min(1.0f, blurred[i] / max * 1.1f));
        }
        Textures.NEON_BODY[index] = Textures.upload(body, size, size, true, false);
        Textures.NEON_CORE[index] = Textures.upload(core, size, size, true, false);
        Textures.NEON_GLOW[index] = Textures.upload(glow, small, small, true, false);
    }

    private static int[] strokeImage(Shape[] shapes, AffineTransform tx, int size, float width, boolean fillLastAsDot) {
        BufferedImage img = new BufferedImage(size, size, 2);
        Graphics2D g = Textures.graphics(img);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(width, 1, 1));
        for (int i = 0; i < shapes.length; ++i) {
            Shape s = tx.createTransformedShape(shapes[i]);
            if (fillLastAsDot && i == shapes.length - 1) {
                g.fill(s);
                continue;
            }
            g.draw(s);
        }
        g.dispose();
        return img.getRGB(0, 0, size, size, null, 0, size);
    }

    private static Shape[] neonShapes(int index) {
        switch (index) {
            case 0: {
                Path2D.Float s = new Path2D.Float();
                s.moveTo(0.73f, 0.27f);
                s.curveTo(0.67f, 0.16f, 0.58f, 0.13f, 0.49f, 0.13f);
                s.curveTo(0.35f, 0.13f, 0.27f, 0.21f, 0.27f, 0.31f);
                s.curveTo(0.27f, 0.43f, 0.38f, 0.47f, 0.5f, 0.5f);
                s.curveTo(0.63f, 0.53f, 0.74f, 0.58f, 0.74f, 0.7f);
                s.curveTo(0.74f, 0.81f, 0.65f, 0.88f, 0.51f, 0.88f);
                s.curveTo(0.41f, 0.88f, 0.31f, 0.84f, 0.26f, 0.73f);
                return new Shape[]{s, new Line2D.Float(0.5f, 0.02f, 0.5f, 0.98f)};
            }
            case 1: {
                return new Shape[]{Textures.heartShape()};
            }
            case 2: {
                Path2D.Float head = new Path2D.Float();
                head.moveTo(0.29f, 0.67f);
                head.curveTo(0.14f, 0.57f, 0.12f, 0.4f, 0.18f, 0.27f);
                head.curveTo(0.26f, 0.12f, 0.4f, 0.06f, 0.5f, 0.06f);
                head.curveTo(0.6f, 0.06f, 0.74f, 0.12f, 0.82f, 0.27f);
                head.curveTo(0.88f, 0.4f, 0.86f, 0.57f, 0.71f, 0.67f);
                head.lineTo(0.7f, 0.86f);
                head.lineTo(0.3f, 0.86f);
                head.closePath();
                Path2D.Float nose = new Path2D.Float();
                nose.moveTo(0.5f, 0.55f);
                nose.lineTo(0.455f, 0.635f);
                nose.lineTo(0.545f, 0.635f);
                nose.closePath();
                return new Shape[]{head, new Ellipse2D.Float(0.27f, 0.34f, 0.17f, 0.17f), new Ellipse2D.Float(0.56f, 0.34f, 0.17f, 0.17f), nose, new Line2D.Float(0.4f, 0.74f, 0.4f, 0.86f), new Line2D.Float(0.5f, 0.74f, 0.5f, 0.86f), new Line2D.Float(0.6f, 0.74f, 0.6f, 0.86f)};
            }
            case 3: {
                return new Shape[]{new Ellipse2D.Float(0.17f, 0.17f, 0.66f, 0.66f), new Line2D.Float(0.5f, 0.02f, 0.5f, 0.33f), new Line2D.Float(0.5f, 0.67f, 0.5f, 0.98f), new Line2D.Float(0.02f, 0.5f, 0.33f, 0.5f), new Line2D.Float(0.67f, 0.5f, 0.98f, 0.5f), new Ellipse2D.Float(0.47f, 0.47f, 0.06f, 0.06f)};
            }
        }
        return new Shape[]{Textures.starShape(0.5f, 0.53f, 0.47f, 0.2f)};
    }

    private static Graphics2D graphics(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }

    private static float[] alphaOf(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int[] px = img.getRGB(0, 0, w, h, null, 0, w);
        float[] a = new float[px.length];
        for (int i = 0; i < px.length; ++i) {
            a[i] = (float)(px[i] >>> 24) / 255.0f;
        }
        return a;
    }

    private static float[] blur(float[] src, int w, int h, int radius) {
        float[] a = (float[])src.clone();
        float[] tmp = new float[a.length];
        for (int pass = 0; pass < 3; ++pass) {
            Textures.boxBlur(a, tmp, w, h, radius, true);
            Textures.boxBlur(tmp, a, w, h, radius, false);
        }
        return a;
    }

    private static void boxBlur(float[] in, float[] out, int w, int h, int r, boolean horizontal) {
        float norm = 1.0f / (float)(2 * r + 1);
        int lines = horizontal ? h : w;
        int len = horizontal ? w : h;
        for (int line = 0; line < lines; ++line) {
            int i;
            float sum = 0.0f;
            for (i = -r; i <= r; ++i) {
                sum += Textures.sample(in, w, horizontal, line, i, len);
            }
            for (i = 0; i < len; ++i) {
                int idx = horizontal ? line * w + i : i * w + line;
                out[idx] = sum * norm;
                sum += Textures.sample(in, w, horizontal, line, i + r + 1, len) - Textures.sample(in, w, horizontal, line, i - r, len);
            }
        }
    }

    private static float sample(float[] a, int w, boolean horizontal, int line, int i, int len) {
        if (i < 0 || i >= len) {
            return 0.0f;
        }
        return horizontal ? a[line * w + i] : a[i * w + line];
    }

    private static int white(float alpha) {
        int a = Math.round(Math.max(0.0f, Math.min(1.0f, alpha)) * 255.0f);
        return a << 24 | 0xFFFFFF;
    }

    public static int uploadImage(int[] argb, int w, int h, boolean mipmap, boolean repeat) {
        return Textures.upload(argb, w, h, mipmap, repeat);
    }

    public static int[][] mipChain(int[] argb, int w, int h) {
        int levels = 0;
        int m = Math.max(w, h);
        while (m > 1) {
            m >>= 1;
            ++levels;
        }
        int[][] chain = new int[levels + 1][];
        chain[0] = argb;
        int lw = w;
        int lh = h;
        for (int l = 1; l <= levels; ++l) {
            int nw = Math.max(1, lw / 2);
            int nh = Math.max(1, lh / 2);
            chain[l] = Textures.downsample(chain[l - 1], lw, lh, nw, nh);
            lw = nw;
            lh = nh;
        }
        return chain;
    }

    public static int uploadChain(int[][] chain, int w, int h, boolean repeat) {
        int id = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)id);
        int levels = chain.length - 1;
        GL11.glTexParameteri((int)3553, (int)33085, (int)levels);
        GL11.glTexParameteri((int)3553, (int)10241, (int)(levels > 0 ? 9987 : 9729));
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        int wrap = repeat ? 10497 : 33071;
        GL11.glTexParameteri((int)3553, (int)10242, (int)wrap);
        GL11.glTexParameteri((int)3553, (int)10243, (int)wrap);
        if (levels > 0 && Textures.anisotropy() > 1.0f) {
            GL11.glTexParameterf((int)3553, (int)34046, (float)Textures.anisotropy());
        }
        int lw = w;
        int lh = h;
        for (int l = 0; l <= levels; ++l) {
            IntBuffer buffer = BufferUtils.createIntBuffer((int)(lw * lh));
            buffer.put(chain[l], 0, lw * lh);
            buffer.flip();
            GL11.glTexImage2D((int)3553, (int)l, (int)32856, (int)lw, (int)lh, (int)0, (int)32993, (int)33639, (IntBuffer)buffer);
            lw = Math.max(1, lw / 2);
            lh = Math.max(1, lh / 2);
        }
        Vfx.resetTextureBinding();
        return id;
    }

    private static int upload(int[] argb, int w, int h, boolean mipmap, boolean repeat) {
        int id = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)id);
        int levels = 0;
        if (mipmap) {
            int m = Math.max(w, h);
            while (m > 1) {
                m >>= 1;
                ++levels;
            }
        }
        GL11.glTexParameteri((int)3553, (int)33085, (int)levels);
        GL11.glTexParameteri((int)3553, (int)10241, (int)(mipmap ? 9987 : 9729));
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        int wrap = repeat ? 10497 : 33071;
        GL11.glTexParameteri((int)3553, (int)10242, (int)wrap);
        GL11.glTexParameteri((int)3553, (int)10243, (int)wrap);
        if (mipmap && Textures.anisotropy() > 1.0f) {
            GL11.glTexParameterf((int)3553, (int)34046, (float)Textures.anisotropy());
        }
        int[] level = argb;
        int lw = w;
        int lh = h;
        for (int l = 0; l <= levels; ++l) {
            IntBuffer buffer = BufferUtils.createIntBuffer((int)(lw * lh));
            buffer.put(level, 0, lw * lh);
            buffer.flip();
            GL11.glTexImage2D((int)3553, (int)l, (int)32856, (int)lw, (int)lh, (int)0, (int)32993, (int)33639, (IntBuffer)buffer);
            if (l >= levels) continue;
            int nw = Math.max(1, lw / 2);
            int nh = Math.max(1, lh / 2);
            level = Textures.downsample(level, lw, lh, nw, nh);
            lw = nw;
            lh = nh;
        }
        return id;
    }

    public static byte[][] laMipChain(byte[] la, int w, int h) {
        int levels = 0;
        for (int m = Math.max(w, h); m > 1; m >>= 1) {
            ++levels;
        }
        byte[][] chain = new byte[levels + 1][];
        chain[0] = la;
        int lw = w;
        int lh = h;
        for (int l = 1; l <= levels; ++l) {
            int nw = Math.max(1, lw / 2);
            int nh = Math.max(1, lh / 2);
            byte[] src = chain[l - 1];
            byte[] dst = new byte[nw * nh * 2];
            int fx = lw / nw;
            int fy = lh / nh;
            for (int y = 0; y < nh; ++y) {
                for (int x = 0; x < nw; ++x) {
                    int a = 0;
                    int lum = 0;
                    int n = 0;
                    for (int yy = 0; yy < fy; ++yy) {
                        for (int xx = 0; xx < fx; ++xx) {
                            int i = ((y * fy + yy) * lw + x * fx + xx) * 2;
                            int ca = src[i + 1] & 0xFF;
                            a += ca;
                            lum += (src[i] & 0xFF) * ca;
                            ++n;
                        }
                    }
                    int o = (y * nw + x) * 2;
                    dst[o] = (byte)(a > 0 ? lum / a : 255);
                    dst[o + 1] = (byte)(a / n);
                }
            }
            chain[l] = dst;
            lw = nw;
            lh = nh;
        }
        return chain;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static int uploadLAChain(byte[][] chain, int w, int h, boolean repeat) {
        int alignment;
        int id = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)id);
        int levels = chain.length - 1;
        GL11.glTexParameteri((int)3553, (int)33085, (int)levels);
        GL11.glTexParameteri((int)3553, (int)10241, (int)(levels > 0 ? 9987 : 9729));
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        int wrap = repeat ? 10497 : 33071;
        GL11.glTexParameteri((int)3553, (int)10242, (int)wrap);
        GL11.glTexParameteri((int)3553, (int)10243, (int)wrap);
        if (levels > 0 && Textures.anisotropy() > 1.0f) {
            GL11.glTexParameterf((int)3553, (int)34046, (float)Textures.anisotropy());
        }
        if ((alignment = GL11.glGetInteger((int)3317)) > 2) {
            GL11.glPixelStorei((int)3317, (int)2);
        }
        try {
            int lw = w;
            int lh = h;
            for (int l = 0; l <= levels; ++l) {
                ByteBuffer buffer = BufferUtils.createByteBuffer((int)(lw * lh * 2));
                buffer.put(chain[l], 0, lw * lh * 2);
                buffer.flip();
                GL11.glTexImage2D((int)3553, (int)l, (int)32837, (int)lw, (int)lh, (int)0, (int)6410, (int)5121, (ByteBuffer)buffer);
                lw = Math.max(1, lw / 2);
                lh = Math.max(1, lh / 2);
            }
        }
        finally {
            if (alignment > 2) {
                GL11.glPixelStorei((int)3317, (int)alignment);
            }
        }
        Vfx.resetTextureBinding();
        return id;
    }

    private static int[] downsample(int[] src, int w, int h, int nw, int nh) {
        int[] dst = new int[nw * nh];
        int fx = w / nw;
        int fy = h / nh;
        for (int y = 0; y < nh; ++y) {
            for (int x = 0; x < nw; ++x) {
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                int n = 0;
                for (int yy = 0; yy < fy; ++yy) {
                    for (int xx = 0; xx < fx; ++xx) {
                        int c = src[(y * fy + yy) * w + x * fx + xx];
                        int ca = c >>> 24;
                        a += ca;
                        r += (c >> 16 & 0xFF) * ca;
                        g += (c >> 8 & 0xFF) * ca;
                        b += (c & 0xFF) * ca;
                        ++n;
                    }
                }
                int outA = a / n;
                dst[y * nw + x] = a > 0 ? outA << 24 | r / a << 16 | g / a << 8 | b / a : 0xFFFFFF;
            }
        }
        return dst;
    }

    private static float anisotropy() {
        if (maxAnisotropy < 0.0f) {
            maxAnisotropy = 1.0f;
            try {
                if (GLContext.getCapabilities().GL_EXT_texture_filter_anisotropic) {
                    maxAnisotropy = Math.min(8.0f, GL11.glGetFloat((int)34047));
                }
            }
            catch (RuntimeException ignored) {
                maxAnisotropy = 1.0f;
            }
        }
        return maxAnisotropy;
    }

    public static boolean isLoaded() {
        return loaded;
    }

    static {
        NEON_BODY = new int[5];
        NEON_CORE = new int[5];
        NEON_GLOW = new int[5];
        maxAnisotropy = -1.0f;
    }

    private static interface Painter {
        public void paint(Graphics2D var1, float var2);
    }

    private static interface Profile {
        public float at(float var1);
    }
}


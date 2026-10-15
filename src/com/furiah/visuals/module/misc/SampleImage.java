/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.misc;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.lwjgl.opengl.GL11;

final class SampleImage {
    static final int W = 480;
    static final int H = 270;
    private static DynamicTexture texture;

    private SampleImage() {
    }

    static int texture() {
        if (texture == null) {
            texture = new DynamicTexture(SampleImage.draw());
            GlStateManager.func_179144_i((int)texture.func_110552_b());
            GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
            GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        }
        return texture.func_110552_b();
    }

    private static BufferedImage draw() {
        BufferedImage img = new BufferedImage(480, 270, 2);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setPaint(new GradientPaint(0.0f, 0.0f, new Color(3105736), 0.0f, 140.0f, new Color(11064575)));
        g.fillRect(0, 0, 480, 150);
        g.setPaint(new RadialGradientPaint(372.0f, 52.0f, 60.0f, new float[]{0.0f, 0.35f, 1.0f}, new Color[]{new Color(255, 236, 160, 255), new Color(255, 214, 120, 130), new Color(255, 214, 120, 0)}));
        g.fill(new Ellipse2D.Float(312.0f, -8.0f, 120.0f, 120.0f));
        g.setColor(new Color(16773816));
        g.fill(new Ellipse2D.Float(354.0f, 34.0f, 36.0f, 36.0f));
        g.setColor(new Color(255, 255, 255, 225));
        SampleImage.cloud(g, 70.0f, 46.0f, 1.0f);
        SampleImage.cloud(g, 210.0f, 70.0f, 0.75f);
        SampleImage.hills(g, 118, 16, 0.021, new Color(7248816), new Color(8366524));
        SampleImage.hills(g, 140, 22, 0.013, new Color(4098613), new Color(5810502));
        g.setPaint(new GradientPaint(0.0f, 150.0f, new Color(5216826), 0.0f, 270.0f, new Color(3108390)));
        g.fillRect(0, 168, 480, 102);
        g.setPaint(new GradientPaint(0.0f, 190.0f, new Color(3049176), 0.0f, 250.0f, new Color(1789845)));
        g.fill(new Ellipse2D.Float(-40.0f, 188.0f, 220.0f, 70.0f));
        g.setColor(new Color(255, 255, 255, 70));
        g.setStroke(new BasicStroke(2.0f));
        g.drawLine(20, 214, 60, 214);
        g.drawLine(70, 226, 120, 226);
        Path2D.Float path = new Path2D.Float();
        ((Path2D)path).moveTo(300.0, 270.0);
        ((Path2D)path).curveTo(300.0, 230.0, 255.0, 205.0, 262.0, 172.0);
        ((Path2D)path).lineTo(276.0, 172.0);
        ((Path2D)path).curveTo(282.0, 205.0, 350.0, 230.0, 372.0, 270.0);
        path.closePath();
        g.setColor(new Color(10262672));
        g.fill(path);
        g.setColor(new Color(9067058));
        g.fillRect(330, 140, 70, 46);
        g.setColor(new Color(7029283));
        for (int y = 148; y < 186; y += 8) {
            g.drawLine(330, y, 400, y);
        }
        g.setColor(new Color(11740702));
        Path2D.Float roof = new Path2D.Float();
        ((Path2D)roof).moveTo(322.0, 142.0);
        ((Path2D)roof).lineTo(365.0, 112.0);
        ((Path2D)roof).lineTo(408.0, 142.0);
        roof.closePath();
        g.fill(roof);
        g.setColor(new Color(3810322));
        g.fillRect(358, 160, 14, 26);
        g.setColor(new Color(16767352));
        g.fillRect(338, 152, 12, 10);
        g.setColor(new Color(5978654));
        g.fillRect(438, 128, 8, 50);
        g.setColor(new Color(2914858));
        g.fill(new Ellipse2D.Float(414.0f, 92.0f, 56.0f, 52.0f));
        g.setColor(new Color(4036152));
        g.fill(new Ellipse2D.Float(422.0f, 98.0f, 34.0f, 30.0f));
        int[] colors = new int[]{15020075, 16041008, 9323721, 0xFFFFFF, 16743080};
        Random r = new Random(7L);
        for (int i = 0; i < 46; ++i) {
            int x = 190 + r.nextInt(280);
            int y = 196 + r.nextInt(70);
            if (x > 286 && x < 352 && y > 200) continue;
            g.setColor(new Color(colors[i % colors.length]));
            g.fill(new Ellipse2D.Float(x, y, 5.0f, 5.0f));
        }
        g.dispose();
        return img;
    }

    private static void cloud(Graphics2D g, float x, float y, float s) {
        g.fill(new Ellipse2D.Float(x, y, 46.0f * s, 22.0f * s));
        g.fill(new Ellipse2D.Float(x + 22.0f * s, y - 10.0f * s, 40.0f * s, 28.0f * s));
        g.fill(new Ellipse2D.Float(x + 48.0f * s, y, 40.0f * s, 20.0f * s));
    }

    private static void hills(Graphics2D g, int base, int height, double freq, Color dark, Color light) {
        Path2D.Float p = new Path2D.Float();
        ((Path2D)p).moveTo(0.0, 270.0);
        for (int x = 0; x <= 480; x += 4) {
            double y = (double)base - (double)height * (0.6 * Math.sin((double)x * freq) + 0.4 * Math.sin((double)x * freq * 2.7 + 1.3));
            ((Path2D)p).lineTo(x, y);
        }
        ((Path2D)p).lineTo(480.0, 270.0);
        p.closePath();
        g.setPaint(new GradientPaint(0.0f, base - height, light, 0.0f, base + height, dark));
        g.fill(p);
    }
}


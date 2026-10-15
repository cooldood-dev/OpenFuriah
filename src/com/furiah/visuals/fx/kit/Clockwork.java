/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx.kit;

import com.furiah.visuals.fx.kit.Chains;
import com.furiah.visuals.fx.kit.KitTextures;
import com.furiah.visuals.fx.look.KeepVisible;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.MeshBatch;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;

public final class Clockwork {
    private static final double TWO_PI = Math.PI * 2;
    public static final int SEGMENTS = 48;
    public static final double[] COS;
    public static final double[] SIN;
    private static final int KITE_POINTS = 16;
    private static final double[] KITE_COS;
    private static final double[] KITE_SIN;
    private static final double RING_OUT;
    private static final double RING_ACROSS;
    private static final double GEAR_OUT;
    private static final double GEAR_ALONG;
    public static final double BETWEEN_TICKS = 0.06544984694978735;
    private static final double[] HAND_ALONG;
    private static final double[] HAND_ACROSS;
    private static final double[] E;
    private static final double[] TOOTH;
    private static final double TOOTH_MID;
    private static final KitTextures.Painted NUMERALS;

    private Clockwork() {
    }

    public static double ratchet(double t, double period, double step, boolean smooth) {
        if (smooth) {
            return t / period * step;
        }
        double n = Math.floor(t / period);
        double f = (t - n * period) / period;
        double e = f < 0.2 ? (double)Easing.outBack((float)(f / 0.2), 2.2f) : 1.0;
        return (n + e) * step;
    }

    public static double meshed(double driverTurn, int driverTeeth, int teeth, double towards) {
        double pitch = Math.PI * 2 / (double)teeth;
        return -driverTurn * (double)driverTeeth / (double)teeth + towards * (1.0 + (double)driverTeeth / (double)teeth) + Math.PI - (2.0 * TOOTH_MID + 0.5) * pitch;
    }

    public static double angleOf(double ax, double ay, double az, double dx, double dy, double dz) {
        Clockwork.across(ax, ay, az, E);
        return Math.atan2(dx * E[3] + dy * E[4] + dz * E[5], dx * E[0] + dy * E[1] + dz * E[2]);
    }

    public static double module(double r, int teeth) {
        return r / ((double)teeth * 0.5 + 1.0);
    }

    public static double tipRadius(double m, int teeth) {
        return m * ((double)teeth * 0.5 + 1.0);
    }

    public static double meshDistance(double m, int teeth1, int teeth2) {
        return m * ((double)(teeth1 + teeth2) * 0.5 + 0.3);
    }

    public static void band(double cx, double cy, double cz, double ux, double uy, double uz, double vx, double vy, double vz, double nx, double ny, double nz, double r, double width, double thick, int[] colors, int face) {
        double hw = width * 0.5;
        double ht = thick * 0.5;
        double qx = nx * ht;
        double qy = ny * ht;
        double qz = nz * ht;
        double mx = nx * RING_ACROSS;
        double my = ny * RING_ACROSS;
        double mz = nz * RING_ACROSS;
        int base = MeshBatch.stage(192);
        for (int i = 0; i < 48; ++i) {
            double rx = ux * COS[i] + vx * SIN[i];
            double ry = uy * COS[i] + vy * SIN[i];
            double rz = uz * COS[i] + vz * SIN[i];
            double px = cx + rx * r;
            double py = cy + ry * r;
            double pz = cz + rz * r;
            int col = colors[i];
            double ox = rx * hw;
            double oy = ry * hw;
            double oz = rz * hw;
            double sx = rx * RING_OUT;
            double sy = ry * RING_OUT;
            double sz = rz * RING_OUT;
            int o = base + i * 4;
            MeshBatch.vertex(o, px + ox + qx, py + oy + qy, pz + oz + qz, sx + mx, sy + my, sz + mz, col, 0.0f);
            MeshBatch.vertex(o + 1, px + ox - qx, py + oy - qy, pz + oz - qz, sx - mx, sy - my, sz - mz, col, 0.0f);
            MeshBatch.vertex(o + 2, px - ox - qx, py - oy - qy, pz - oz - qz, -sx - mx, -sy - my, -sz - mz, col, 0.0f);
            MeshBatch.vertex(o + 3, px - ox + qx, py - oy + qy, pz - oz + qz, -sx + mx, -sy + my, -sz + mz, col, 0.0f);
        }
        boolean front = face > 0;
        for (int i = 0; i < 48; ++i) {
            int a = base + i * 4;
            int b = base + (i + 1) % 48 * 4;
            MeshBatch.quad(a, b, b + 1, a + 1);
            MeshBatch.quad(a + 2, b + 2, b + 3, a + 3);
            if (front) {
                MeshBatch.quad(a + 3, b + 3, b, a);
                continue;
            }
            MeshBatch.quad(a + 1, b + 1, b + 2, a + 2);
        }
    }

    public static void ticks(double cx, double cy, double cz, double ux, double uy, double uz, double vx, double vy, double vz, double ox, double oy, double oz, double r, double width, double spin, int color, KeepVisible keep) {
        double cs = Math.cos(spin);
        double ss = Math.sin(spin);
        double out = width * 0.48;
        for (int i = 0; i < 48; ++i) {
            double cos = cs * COS[i] - ss * SIN[i];
            double sin = ss * COS[i] + cs * SIN[i];
            double rx = ux * cos + vx * sin;
            double ry = uy * cos + vy * sin;
            double rz = uz * cos + vz * sin;
            double tx = -ux * sin + vx * cos;
            double ty = -uy * sin + vy * cos;
            double tz = -uz * sin + vz * cos;
            boolean major = (i & 3) == 0;
            double in = width * (major ? 0.42 : 0.15);
            double hw = width * (major ? 0.035 : 0.0225);
            double mx = cx + rx * r + ox;
            double my = cy + ry * r + oy;
            double mz = cz + rz * r + oz;
            int col = keep == null ? color : Clockwork.faded(color, keep.solid(mx, my, mz));
            double x0 = mx - rx * in;
            double y0 = my - ry * in;
            double z0 = mz - rz * in;
            double x1 = mx + rx * out;
            double y1 = my + ry * out;
            double z1 = mz + rz * out;
            Vfx.quadUV(Textures.WHITE, x0 - (tx *= hw), y0 - (ty *= hw), z0 - (tz *= hw), 0.5, 0.5, col, x1 - tx, y1 - ty, z1 - tz, 0.5, 0.5, col, x1 + tx, y1 + ty, z1 + tz, 0.5, 0.5, col, x0 + tx, y0 + ty, z0 + tz, 0.5, 0.5, col);
        }
    }

    public static void glyphs(double cx, double cy, double cz, double ux, double uy, double uz, double vx, double vy, double vz, double ox, double oy, double oz, double r, double width, double spin, double offset, int face, boolean roman, int color, KeepVisible keep) {
        int tex = roman ? Clockwork.numerals() : Textures.STAR;
        double cs = Math.cos(spin + offset);
        double ss = Math.sin(spin + offset);
        double s = width * 0.42;
        double w = roman ? s * 1.6 : s;
        for (int i = 0; i < 48; i += 4) {
            double cos = cs * COS[i] - ss * SIN[i];
            double sin = ss * COS[i] + cs * SIN[i];
            double rx = ux * cos + vx * sin;
            double ry = uy * cos + vy * sin;
            double rz = uz * cos + vz * sin;
            double tx = -ux * sin + vx * cos;
            double ty = -uy * sin + vy * cos;
            double tz = -uz * sin + vz * cos;
            double px = cx + rx * r + ox;
            double py = cy + ry * r + oy;
            double pz = cz + rz * r + oz;
            int col = keep == null ? color : Clockwork.faded(color, keep.solid(px, py, pz));
            int numeral = i / 4;
            float u0 = roman ? (float)numeral / 12.0f : 0.0f;
            float u1 = roman ? (float)(numeral + 1) / 12.0f : 1.0f;
            double ax = tx * w * (double)face;
            double ay = ty * w * (double)face;
            double az = tz * w * (double)face;
            double bx = rx * s;
            double by = ry * s;
            double bz = rz * s;
            Vfx.quadUV(tex, px - ax - bx, py - ay - by, pz - az - bz, u0, 1.0, col, px + ax - bx, py + ay - by, pz + az - bz, u1, 1.0, col, px + ax + bx, py + ay + by, pz + az + bz, u1, 0.0, col, px - ax + bx, py - ay + by, pz - az + bz, u0, 0.0, col);
        }
    }

    private static int faded(int color, float k) {
        return k >= 0.999f ? color : Math.round((float)(color >>> 24) * k) << 24 | color & 0xFFFFFF;
    }

    public static int numerals() {
        return NUMERALS.texture();
    }

    private static KitTextures.Image[] paintNumerals() {
        int cell = 128;
        int w = cell * 12;
        BufferedImage img = new BufferedImage(w, cell, 2);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Color.WHITE);
        String[] numerals = new String[]{"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"};
        for (int i = 0; i < 12; ++i) {
            Clockwork.drawNumeral(g, numerals[i], i * cell, cell);
        }
        g.dispose();
        int[] px = img.getRGB(0, 0, w, cell, null, 0, w);
        for (int i = 0; i < px.length; ++i) {
            px[i] = px[i] & 0xFF000000 | 0xFFFFFF;
        }
        return new KitTextures.Image[]{KitTextures.Image.argb(px, w, cell, true, false)};
    }

    private static void drawNumeral(Graphics2D g, String s, int x0, int cell) {
        double letterW = 0.0;
        double gap = (double)cell * 0.05;
        double iW = (double)cell * 0.13;
        double vW = (double)cell * 0.3;
        double xW = (double)cell * 0.3;
        for (char ch : s.toCharArray()) {
            letterW += (ch == 'I' ? iW : (ch == 'V' ? vW : xW)) + gap;
        }
        double scale = Math.min(1.0, (double)cell * 0.9 / (letterW -= gap));
        double x = (double)x0 + ((double)cell - letterW * scale) / 2.0;
        double top = (double)cell * 0.2;
        double bottom = (double)cell * 0.8;
        g.setStroke(new BasicStroke((float)((double)cell * 0.075 * scale), 1, 1));
        for (char ch : s.toCharArray()) {
            double w = (ch == 'I' ? iW : (ch == 'V' ? vW : xW)) * scale;
            double mid = x + w / 2.0;
            if (ch == 'I') {
                g.draw(new Line2D.Double(mid, top, mid, bottom));
                g.draw(new Line2D.Double(mid - w * 0.5, top, mid + w * 0.5, top));
                g.draw(new Line2D.Double(mid - w * 0.5, bottom, mid + w * 0.5, bottom));
            } else if (ch == 'V') {
                g.draw(new Line2D.Double(x, top, mid, bottom));
                g.draw(new Line2D.Double(x + w, top, mid, bottom));
            } else {
                g.draw(new Line2D.Double(x, top, x + w, bottom));
                g.draw(new Line2D.Double(x + w, top, x, bottom));
            }
            x += w + gap * scale;
        }
    }

    public static void hand(double px, double py, double pz, double nx, double ny, double nz, double dx, double dy, double dz, double length, double width, double thick, int col, float glint) {
        int i;
        Clockwork.across(nx, ny, nz, E);
        double ex = E[0];
        double ey = E[1];
        double ez = E[2];
        double fx = E[3];
        double fy = E[4];
        double fz = E[5];
        double wx = ny * dz - nz * dy;
        double wy = nz * dx - nx * dz;
        double wz = nx * dy - ny * dx;
        int n = HAND_ALONG.length;
        double ht = thick * 0.5;
        double hw = width * 0.5;
        int base = MeshBatch.stage(n * 2 + n * 4);
        for (i = 0; i < n; ++i) {
            double a = HAND_ALONG[i] * length;
            double b = HAND_ACROSS[i] * hw;
            double x = px + dx * a + wx * b;
            double y = py + dy * a + wy * b;
            double z = pz + dz * a + wz * b;
            MeshBatch.vertex(base + i, x + nx * ht, y + ny * ht, z + nz * ht, nx, ny, nz, col, glint);
            MeshBatch.vertex(base + n + i, x - nx * ht, y - ny * ht, z - nz * ht, -nx, -ny, -nz, col, glint);
        }
        for (i = 1; i < n - 1; ++i) {
            MeshBatch.tri(base, base + i, base + i + 1);
            MeshBatch.tri(base + n, base + n + i, base + n + i + 1);
        }
        int side = base + n * 2;
        for (int i2 = 0; i2 < n; ++i2) {
            int j = (i2 + 1) % n;
            double b1 = HAND_ACROSS[j] * hw;
            double b0 = HAND_ACROSS[i2] * hw;
            double eb = b1 - b0;
            double oa = -eb;
            double a1 = HAND_ALONG[j] * length;
            double a0 = HAND_ALONG[i2] * length;
            double ea = a1 - a0;
            double ob = ea;
            double ol = Math.sqrt(oa * oa + ob * ob);
            if (ol < 1.0E-9) {
                ol = 1.0;
            }
            double onx = (dx * oa + wx * ob) / ol;
            double ony = (dy * oa + wy * ob) / ol;
            double onz = (dz * oa + wz * ob) / ol;
            double x0 = px + dx * a0 + wx * b0;
            double y0 = py + dy * a0 + wy * b0;
            double z0 = pz + dz * a0 + wz * b0;
            double x1 = px + dx * a1 + wx * b1;
            double y1 = py + dy * a1 + wy * b1;
            double z1 = pz + dz * a1 + wz * b1;
            int o = side + i2 * 4;
            MeshBatch.vertex(o, x0 + nx * ht, y0 + ny * ht, z0 + nz * ht, onx, ony, onz, col, glint);
            MeshBatch.vertex(o + 1, x1 + nx * ht, y1 + ny * ht, z1 + nz * ht, onx, ony, onz, col, glint);
            MeshBatch.vertex(o + 2, x1 - nx * ht, y1 - ny * ht, z1 - nz * ht, onx, ony, onz, col, glint);
            MeshBatch.vertex(o + 3, x0 - nx * ht, y0 - ny * ht, z0 - nz * ht, onx, ony, onz, col, glint);
            MeshBatch.quad(o, o + 1, o + 2, o + 3);
        }
        Clockwork.ring(px + nx * ht, py + ny * ht, pz + nz * ht, nx, ny, nz, ex, ey, ez, fx, fy, fz, 0.0, width * 0.62, thick * 1.2, 12, col, glint);
    }

    public static void across(double ax, double ay, double az, double[] out) {
        double ez;
        double ey;
        double ex;
        if (Math.abs(ay) < 0.9) {
            ex = -az;
            ey = 0.0;
            ez = ax;
        } else {
            ex = 0.0;
            ey = az;
            ez = -ay;
        }
        double el = Math.sqrt(ex * ex + ey * ey + ez * ez);
        out[0] = ex /= el;
        out[1] = ey /= el;
        out[2] = ez /= el;
        out[3] = ay * ez - az * ey;
        out[4] = az * ex - ax * ez;
        out[5] = ax * ey - ay * ex;
    }

    static void warmUp() {
        NUMERALS.warm();
    }

    public static void kiteGear(double px, double py, double pz, double ax, double ay, double az, double r, double t, double turn, int col) {
        int i;
        Clockwork.across(ax, ay, az, E);
        double ex = E[0];
        double ey = E[1];
        double ez = E[2];
        double fx = E[3];
        double fy = E[4];
        double fz = E[5];
        int n = 16;
        int base = MeshBatch.stage(n * 2 + 2);
        double ht = t * 0.5;
        double hx = ax * ht;
        double hy = ay * ht;
        double hz = az * ht;
        double lx = ax * GEAR_ALONG;
        double ly = ay * GEAR_ALONG;
        double lz = az * GEAR_ALONG;
        double ct = Math.cos(turn);
        double st = Math.sin(turn);
        for (int i2 = 0; i2 < n; ++i2) {
            double cos = ct * KITE_COS[i2] - st * KITE_SIN[i2];
            double sin = st * KITE_COS[i2] + ct * KITE_SIN[i2];
            double rr = (i2 & 1) == 0 ? r : r * 0.78;
            double dx = ex * cos + fx * sin;
            double dy = ey * cos + fy * sin;
            double dz = ez * cos + fz * sin;
            double qx = px + dx * rr;
            double qy = py + dy * rr;
            double qz = pz + dz * rr;
            double sx = dx * GEAR_OUT;
            double sy = dy * GEAR_OUT;
            double sz = dz * GEAR_OUT;
            MeshBatch.vertex(base + i2, qx + hx, qy + hy, qz + hz, sx + lx, sy + ly, sz + lz, col, 0.0f);
            MeshBatch.vertex(base + n + i2, qx - hx, qy - hy, qz - hz, sx - lx, sy - ly, sz - lz, col, 0.0f);
        }
        int top = base + n * 2;
        int bottom = top + 1;
        MeshBatch.vertex(top, px + hx, py + hy, pz + hz, ax, ay, az, col, 0.0f);
        MeshBatch.vertex(bottom, px - hx, py - hy, pz - hz, -ax, -ay, -az, col, 0.0f);
        for (i = 0; i < n; i += 2) {
            int before = base + (i + n - 1) % n;
            int tip = base + i;
            int after = base + i + 1;
            MeshBatch.quad(top, before, tip, after);
            MeshBatch.quad(bottom, before + n, tip + n, after + n);
        }
        for (i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            MeshBatch.quad(base + i, base + j, base + n + j, base + n + i);
        }
    }

    public static void gear(double px, double py, double pz, double ax, double ay, double az, double r, double t, double turn, int teeth, int spokes, int col, float glint) {
        int i;
        teeth = Math.max(6, Math.min(32, teeth));
        Clockwork.across(ax, ay, az, E);
        double ex = E[0];
        double ey = E[1];
        double ez = E[2];
        double fx = E[3];
        double fy = E[4];
        double fz = E[5];
        double ht = t * 0.5;
        double depth = 2.2 * Clockwork.module(r, teeth);
        double root = r - depth;
        double hub = r * 0.22;
        double bore = r * 0.08;
        double rim = Math.max(hub, root - Math.max(r * 0.1, depth * 0.6));
        int pts = teeth * 4;
        int base = MeshBatch.stage(pts * 2 * 2);
        double ct = Math.cos(turn);
        double st = Math.sin(turn);
        for (i = 0; i < teeth; ++i) {
            double a0 = Math.PI * 2 * (double)i / (double)teeth;
            for (int k = 0; k < 4; ++k) {
                double a = a0 + Math.PI * 2 / (double)teeth * TOOTH[k];
                double c = Math.cos(a);
                double s = Math.sin(a);
                double cos = ct * c - st * s;
                double sin = st * c + ct * s;
                double dx = ex * cos + fx * sin;
                double dy = ey * cos + fy * sin;
                double dz = ez * cos + fz * sin;
                double rr = k == 1 || k == 2 ? r : root;
                int o = base + (i * 4 + k);
                MeshBatch.vertex(o, px + dx * rr + ax * ht, py + dy * rr + ay * ht, pz + dz * rr + az * ht, dx * 0.6 + ax * 0.8, dy * 0.6 + ay * 0.8, dz * 0.6 + az * 0.8, col, glint);
                MeshBatch.vertex(o + pts, px + dx * rr - ax * ht, py + dy * rr - ay * ht, pz + dz * rr - az * ht, dx * 0.6 - ax * 0.8, dy * 0.6 - ay * 0.8, dz * 0.6 - az * 0.8, col, glint);
                MeshBatch.vertex(o + pts * 2, px + dx * rim + ax * ht, py + dy * rim + ay * ht, pz + dz * rim + az * ht, ax, ay, az, col, glint);
                MeshBatch.vertex(o + pts * 3, px + dx * rim - ax * ht, py + dy * rim - ay * ht, pz + dz * rim - az * ht, -ax, -ay, -az, col, glint);
            }
        }
        for (i = 0; i < pts; ++i) {
            int j = (i + 1) % pts;
            MeshBatch.quad(base + i, base + j, base + pts + j, base + pts + i);
            MeshBatch.quad(base + i, base + j, base + pts * 2 + j, base + pts * 2 + i);
            MeshBatch.quad(base + pts + i, base + pts + j, base + pts * 3 + j, base + pts * 3 + i);
            MeshBatch.quad(base + pts * 2 + i, base + pts * 2 + j, base + pts * 3 + j, base + pts * 3 + i);
        }
        Clockwork.ring(px, py, pz, ax, ay, az, ex, ey, ez, fx, fy, fz, bore, hub, t * 1.25, 12, col, glint);
        if (rim <= hub * 1.05) {
            return;
        }
        if (spokes <= 0) {
            Clockwork.ring(px, py, pz, ax, ay, az, ex, ey, ez, fx, fy, fz, hub * 0.95, rim * 1.02, t * 0.55, 24, col, glint);
            return;
        }
        double sw = r * 0.09;
        for (int k = 0; k < spokes; ++k) {
            double a = turn + Math.PI * 2 * (double)k / (double)spokes;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double dx = ex * c + fx * s;
            double dy = ey * c + fy * s;
            double dz = ez * c + fz * s;
            double wx = ex * -s + fx * c;
            double wy = ey * -s + fy * c;
            double wz = ez * -s + fz * c;
            double mid = (hub + rim) * 0.5;
            double half = (rim - hub) * 0.5 + sw * 0.4;
            Chains.box(px + dx * mid, py + dy * mid, pz + dz * mid, dx, dy, dz, wx, wy, wz, ax, ay, az, half, sw * 0.5, ht * 0.7, col, glint);
        }
    }

    public static void ring(double px, double py, double pz, double ax, double ay, double az, double ex, double ey, double ez, double fx, double fy, double fz, double inner, double outer, double t, int segs, int col, float glint) {
        int i;
        double ht = t * 0.5;
        int base = MeshBatch.stage(segs * 4);
        for (i = 0; i < segs; ++i) {
            double a = Math.PI * 2 * (double)i / (double)segs;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double dx = ex * c + fx * s;
            double dy = ey * c + fy * s;
            double dz = ez * c + fz * s;
            int o = base + i * 4;
            MeshBatch.vertex(o, px + dx * outer + ax * ht, py + dy * outer + ay * ht, pz + dz * outer + az * ht, dx * 0.5 + ax * 0.85, dy * 0.5 + ay * 0.85, dz * 0.5 + az * 0.85, col, glint);
            MeshBatch.vertex(o + 1, px + dx * outer - ax * ht, py + dy * outer - ay * ht, pz + dz * outer - az * ht, dx * 0.5 - ax * 0.85, dy * 0.5 - ay * 0.85, dz * 0.5 - az * 0.85, col, glint);
            MeshBatch.vertex(o + 2, px + dx * inner - ax * ht, py + dy * inner - ay * ht, pz + dz * inner - az * ht, -dx * 0.5 - ax * 0.85, -dy * 0.5 - ay * 0.85, -dz * 0.5 - az * 0.85, col, glint);
            MeshBatch.vertex(o + 3, px + dx * inner + ax * ht, py + dy * inner + ay * ht, pz + dz * inner + az * ht, -dx * 0.5 + ax * 0.85, -dy * 0.5 + ay * 0.85, -dz * 0.5 + az * 0.85, col, glint);
        }
        for (i = 0; i < segs; ++i) {
            int a = base + i * 4;
            int b = base + (i + 1) % segs * 4;
            MeshBatch.quad(a, b, b + 1, a + 1);
            MeshBatch.quad(a + 1, b + 1, b + 2, a + 2);
            MeshBatch.quad(a + 2, b + 2, b + 3, a + 3);
            MeshBatch.quad(a + 3, b + 3, b, a);
        }
    }

    public static void spring(double x0, double y0, double z0, double x1, double y1, double z1, double radius, double wire, int coils, int col, float glint) {
        int i;
        double ax = x1 - x0;
        double ay = y1 - y0;
        double az = z1 - z0;
        double len = Math.sqrt(ax * ax + ay * ay + az * az);
        if (len < 1.0E-6) {
            return;
        }
        Clockwork.across(ax /= len, ay /= len, az /= len, E);
        double ex = E[0];
        double ey = E[1];
        double ez = E[2];
        double fx = E[3];
        double fy = E[4];
        double fz = E[5];
        int steps = Math.max(8, coils * 10);
        int sides = 5;
        int base = MeshBatch.stage((steps + 1) * sides);
        for (i = 0; i <= steps; ++i) {
            double u = (double)i / (double)steps;
            double a = u * (double)coils * (Math.PI * 2);
            double c = Math.cos(a);
            double s = Math.sin(a);
            double ox = ex * c + fx * s;
            double oy = ey * c + fy * s;
            double oz = ez * c + fz * s;
            double cx = x0 + ax * len * u + ox * radius;
            double cy = y0 + ay * len * u + oy * radius;
            double cz = z0 + az * len * u + oz * radius;
            for (int j = 0; j < sides; ++j) {
                double p = Math.PI * 2 * (double)j / (double)sides;
                double cp = Math.cos(p);
                double sp = Math.sin(p);
                double nx = ox * cp + ax * sp;
                double ny = oy * cp + ay * sp;
                double nz = oz * cp + az * sp;
                MeshBatch.vertex(base + i * sides + j, cx + nx * wire, cy + ny * wire, cz + nz * wire, nx, ny, nz, col, glint);
            }
        }
        for (i = 0; i < steps; ++i) {
            for (int j = 0; j < sides; ++j) {
                int j2 = (j + 1) % sides;
                MeshBatch.quad(base + i * sides + j, base + (i + 1) * sides + j, base + (i + 1) * sides + j2, base + i * sides + j2);
            }
        }
    }

    static {
        int i;
        COS = new double[48];
        SIN = new double[48];
        KITE_COS = new double[16];
        KITE_SIN = new double[16];
        RING_OUT = 1.0 / Math.sqrt(1.36);
        RING_ACROSS = 0.6 / Math.sqrt(1.36);
        GEAR_OUT = 1.0 / Math.sqrt(1.25);
        GEAR_ALONG = 0.5 / Math.sqrt(1.25);
        for (i = 0; i < 48; ++i) {
            Clockwork.COS[i] = Math.cos((double)i * (Math.PI * 2) / 48.0);
            Clockwork.SIN[i] = Math.sin((double)i * (Math.PI * 2) / 48.0);
        }
        for (i = 0; i < 16; ++i) {
            Clockwork.KITE_COS[i] = Math.cos((double)i * (Math.PI * 2) / 16.0);
            Clockwork.KITE_SIN[i] = Math.sin((double)i * (Math.PI * 2) / 16.0);
        }
        HAND_ALONG = new double[]{1.0, 0.12, -0.22, -0.22, 0.12};
        HAND_ACROSS = new double[]{0.0, -1.0, -0.7, 0.7, 1.0};
        E = new double[6];
        TOOTH = new double[]{0.0, 0.18, 0.47, 0.65};
        TOOTH_MID = (TOOTH[1] + TOOTH[2]) * 0.5;
        NUMERALS = new KitTextures.Painted("clock numerals", Clockwork::paintNumerals);
    }
}


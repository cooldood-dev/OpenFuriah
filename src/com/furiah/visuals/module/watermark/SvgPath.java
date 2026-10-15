/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SvgPath {
    private static final Pattern VIEW_BOX = Pattern.compile("viewBox\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern D = Pattern.compile("\\sd\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern NUMBER = Pattern.compile("[-+]?(?:\\d+\\.?\\d*|\\.\\d+)(?:[eE][-+]?\\d+)?");
    final Path2D.Double path;
    final double[] viewBox;

    private SvgPath(Path2D.Double path, double[] viewBox) {
        this.path = path;
        this.viewBox = viewBox;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static SvgPath resource(String name) throws IOException {
        InputStream in = SvgPath.class.getResourceAsStream(name);
        if (in == null) {
            throw new IOException("missing " + name);
        }
        try {
            int r;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            while ((r = in.read(buf)) > 0) {
                out.write(buf, 0, r);
            }
            SvgPath svgPath = SvgPath.of(new String(out.toByteArray(), StandardCharsets.UTF_8));
            return svgPath;
        }
        finally {
            in.close();
        }
    }

    static SvgPath of(String svg) throws IOException {
        double[] n;
        Matcher d = D.matcher(svg);
        if (!d.find()) {
            throw new IOException("no path");
        }
        double[] box = null;
        Matcher v = VIEW_BOX.matcher(svg);
        if (v.find() && (n = SvgPath.numbers(v.group(1))).length == 4) {
            box = n;
        }
        Path2D.Double p = SvgPath.parse(d.group(1));
        if (box == null) {
            Rectangle2D b = p.getBounds2D();
            box = new double[]{b.getX(), b.getY(), b.getWidth(), b.getHeight()};
        }
        return new SvgPath(p, box);
    }

    private static double[] numbers(String s) {
        Matcher m = NUMBER.matcher(s);
        double[] out = new double[16];
        int n = 0;
        while (m.find()) {
            if (n == out.length) {
                out = Arrays.copyOf(out, n * 2);
            }
            out[n++] = Double.parseDouble(m.group());
        }
        return Arrays.copyOf(out, n);
    }

    static Path2D.Double parse(String data) throws IOException {
        Path2D.Double p = new Path2D.Double(1);
        int i = 0;
        int len = data.length();
        int cmd = 0;
        double x = 0.0;
        double y = 0.0;
        double startX = 0.0;
        double startY = 0.0;
        double lastCx = 0.0;
        double lastCy = 0.0;
        int lastCmd = 0;
        Matcher m = NUMBER.matcher(data);
        int[] at = new int[1];
        while (true) {
            boolean rel;
            if (i < len && (Character.isWhitespace(data.charAt(i)) || data.charAt(i) == ',')) {
                ++i;
                continue;
            }
            if (i >= len) break;
            int c = data.charAt(i);
            if (Character.isLetter((char)c) && c != 101 && c != 69) {
                cmd = c;
                ++i;
                if (cmd == 90 || cmd == 122) {
                    p.closePath();
                    x = startX;
                    y = startY;
                    lastCmd = cmd;
                    continue;
                }
            } else if (cmd == 0) {
                throw new IOException("path data starts without a command");
            }
            double ox = (rel = Character.isLowerCase((char)cmd)) ? x : 0.0;
            double oy = rel ? y : 0.0;
            switch (Character.toUpperCase((char)cmd)) {
                case 'M': {
                    double[] a = SvgPath.read(m, data, i, at, 2);
                    i = at[0];
                    x = ox + a[0];
                    y = oy + a[1];
                    p.moveTo(x, y);
                    startX = x;
                    startY = y;
                    cmd = rel ? 108 : 76;
                    break;
                }
                case 'L': {
                    double[] a = SvgPath.read(m, data, i, at, 2);
                    i = at[0];
                    x = ox + a[0];
                    y = oy + a[1];
                    p.lineTo(x, y);
                    break;
                }
                case 'H': {
                    double[] a = SvgPath.read(m, data, i, at, 1);
                    i = at[0];
                    x = ox + a[0];
                    p.lineTo(x, y);
                    break;
                }
                case 'V': {
                    double[] a = SvgPath.read(m, data, i, at, 1);
                    i = at[0];
                    y = oy + a[0];
                    p.lineTo(x, y);
                    break;
                }
                case 'C': {
                    double[] a = SvgPath.read(m, data, i, at, 6);
                    i = at[0];
                    p.curveTo(ox + a[0], oy + a[1], ox + a[2], oy + a[3], ox + a[4], oy + a[5]);
                    lastCx = ox + a[2];
                    lastCy = oy + a[3];
                    x = ox + a[4];
                    y = oy + a[5];
                    break;
                }
                case 'S': {
                    double[] a = SvgPath.read(m, data, i, at, 4);
                    i = at[0];
                    boolean smooth = "CcSs".indexOf(lastCmd) >= 0;
                    double c1x = smooth ? 2.0 * x - lastCx : x;
                    double c1y = smooth ? 2.0 * y - lastCy : y;
                    p.curveTo(c1x, c1y, ox + a[0], oy + a[1], ox + a[2], oy + a[3]);
                    lastCx = ox + a[0];
                    lastCy = oy + a[1];
                    x = ox + a[2];
                    y = oy + a[3];
                    break;
                }
                case 'Q': {
                    double[] a = SvgPath.read(m, data, i, at, 4);
                    i = at[0];
                    p.quadTo(ox + a[0], oy + a[1], ox + a[2], oy + a[3]);
                    lastCx = ox + a[0];
                    lastCy = oy + a[1];
                    x = ox + a[2];
                    y = oy + a[3];
                    break;
                }
                case 'T': {
                    double[] a = SvgPath.read(m, data, i, at, 2);
                    i = at[0];
                    boolean smooth = "QqTt".indexOf(lastCmd) >= 0;
                    double cx = smooth ? 2.0 * x - lastCx : x;
                    double cy = smooth ? 2.0 * y - lastCy : y;
                    p.quadTo(cx, cy, ox + a[0], oy + a[1]);
                    lastCx = cx;
                    lastCy = cy;
                    x = ox + a[0];
                    y = oy + a[1];
                    break;
                }
                default: {
                    throw new IOException("unsupported path command " + (char)cmd);
                }
            }
            lastCmd = cmd;
        }
        return p;
    }

    private static double[] read(Matcher m, String data, int from, int[] endAt, int n) throws IOException {
        double[] out = new double[n];
        int at = from;
        for (int k = 0; k < n; ++k) {
            while (at < data.length() && (Character.isWhitespace(data.charAt(at)) || data.charAt(at) == ',')) {
                ++at;
            }
            if (!m.find(at) || m.start() != at) {
                throw new IOException("expected a number at " + at);
            }
            out[k] = Double.parseDouble(m.group());
            at = m.end();
        }
        endAt[0] = at;
        return out;
    }
}


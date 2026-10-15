/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.render;

import java.util.Locale;

public final class ColorUtil {
    private ColorUtil() {
    }

    public static int alpha(int c) {
        return c >>> 24;
    }

    public static int red(int c) {
        return c >> 16 & 0xFF;
    }

    public static int green(int c) {
        return c >> 8 & 0xFF;
    }

    public static int blue(int c) {
        return c & 0xFF;
    }

    public static int argb(int a, int r, int g, int b) {
        return ColorUtil.clamp255(a) << 24 | ColorUtil.clamp255(r) << 16 | ColorUtil.clamp255(g) << 8 | ColorUtil.clamp255(b);
    }

    public static int argb(float a, float r, float g, float b) {
        return ColorUtil.argb(Math.round(a * 255.0f), Math.round(r * 255.0f), Math.round(g * 255.0f), Math.round(b * 255.0f));
    }

    public static int withAlpha(int c, int alpha) {
        return ColorUtil.clamp255(alpha) << 24 | c & 0xFFFFFF;
    }

    public static int withAlpha(int c, float alpha) {
        return ColorUtil.withAlpha(c, Math.round(alpha * 255.0f));
    }

    public static int mulAlpha(int c, float factor) {
        if (factor >= 1.0f) {
            return c;
        }
        if (factor <= 0.0f) {
            return c & 0xFFFFFF;
        }
        return ColorUtil.withAlpha(c, (int)((float)ColorUtil.alpha(c) * factor + 0.5f));
    }

    public static int lerp(int c1, int c2, float t) {
        if (t <= 0.0f) {
            return c1;
        }
        if (t >= 1.0f) {
            return c2;
        }
        int a = (int)((float)ColorUtil.alpha(c1) + (float)(ColorUtil.alpha(c2) - ColorUtil.alpha(c1)) * t + 0.5f);
        int r = (int)((float)ColorUtil.red(c1) + (float)(ColorUtil.red(c2) - ColorUtil.red(c1)) * t + 0.5f);
        int g = (int)((float)ColorUtil.green(c1) + (float)(ColorUtil.green(c2) - ColorUtil.green(c1)) * t + 0.5f);
        int b = (int)((float)ColorUtil.blue(c1) + (float)(ColorUtil.blue(c2) - ColorUtil.blue(c1)) * t + 0.5f);
        return ColorUtil.argb(a, r, g, b);
    }

    public static int lerpOklab(int c1, int c2, float t) {
        if (t <= 0.0f) {
            return c1;
        }
        if (t >= 1.0f) {
            return c2;
        }
        double[] a = ColorUtil.toOklab(c1);
        double[] b = ColorUtil.toOklab(c2);
        double l = a[0] + (b[0] - a[0]) * (double)t;
        double ca = a[1] + (b[1] - a[1]) * (double)t;
        double cb = a[2] + (b[2] - a[2]) * (double)t;
        int alpha = (int)((float)ColorUtil.alpha(c1) + (float)(ColorUtil.alpha(c2) - ColorUtil.alpha(c1)) * t + 0.5f);
        return ColorUtil.fromOklab(l, ca, cb, alpha);
    }

    private static double[] toOklab(int c) {
        double r = ColorUtil.toLinear((double)ColorUtil.red(c) / 255.0);
        double g = ColorUtil.toLinear((double)ColorUtil.green(c) / 255.0);
        double b = ColorUtil.toLinear((double)ColorUtil.blue(c) / 255.0);
        double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
        double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
        double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
        return new double[]{0.2104542553 * l + 0.793617785 * m - 0.0040720468 * s, 1.9779984951 * l - 2.428592205 * m + 0.4505937099 * s, 0.0259040371 * l + 0.7827717662 * m - 0.808675766 * s};
    }

    private static int fromOklab(double L, double A, double B, int alpha) {
        double l = L + 0.3963377774 * A + 0.2158037573 * B;
        double m = L - 0.1055613458 * A - 0.0638541728 * B;
        double s = L - 0.0894841775 * A - 1.291485548 * B;
        l = l * l * l;
        m = m * m * m;
        s = s * s * s;
        double r = 4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s;
        double g = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s;
        double b = -0.0041960863 * l - 0.7034186147 * m + 1.707614701 * s;
        return ColorUtil.argb(alpha, (int)Math.round(ColorUtil.toSrgb(r) * 255.0), (int)Math.round(ColorUtil.toSrgb(g) * 255.0), (int)Math.round(ColorUtil.toSrgb(b) * 255.0));
    }

    private static double toLinear(double v) {
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    private static double toSrgb(double v) {
        return (v = Math.max(0.0, Math.min(1.0, v))) <= 0.0031308 ? 12.92 * v : 1.055 * Math.pow(v, 0.4166666666666667) - 0.055;
    }

    public static int hsv(float h, float s, float v) {
        float b;
        float g;
        float r;
        h -= (float)Math.floor(h);
        s = Math.max(0.0f, Math.min(1.0f, s));
        v = Math.max(0.0f, Math.min(1.0f, v));
        float h6 = h * 6.0f;
        int sector = (int)h6;
        float f = h6 - (float)sector;
        float p = v * (1.0f - s);
        float q = v * (1.0f - s * f);
        float t = v * (1.0f - s * (1.0f - f));
        switch (sector) {
            case 0: {
                r = v;
                g = t;
                b = p;
                break;
            }
            case 1: {
                r = q;
                g = v;
                b = p;
                break;
            }
            case 2: {
                r = p;
                g = v;
                b = t;
                break;
            }
            case 3: {
                r = p;
                g = q;
                b = v;
                break;
            }
            case 4: {
                r = t;
                g = p;
                b = v;
                break;
            }
            default: {
                r = v;
                g = p;
                b = q;
            }
        }
        return ColorUtil.argb(1.0f, r, g, b);
    }

    public static float[] toHsv(int c, float[] out) {
        float min;
        float b;
        float g;
        float r = (float)ColorUtil.red(c) / 255.0f;
        float max = Math.max(r, Math.max(g = (float)ColorUtil.green(c) / 255.0f, b = (float)ColorUtil.blue(c) / 255.0f));
        float d = max - (min = Math.min(r, Math.min(g, b)));
        float h = d <= 0.0f ? 0.0f : (max == r ? (g - b) / d / 6.0f : (max == g ? ((b - r) / d + 2.0f) / 6.0f : ((r - g) / d + 4.0f) / 6.0f));
        if (h < 0.0f) {
            h += 1.0f;
        }
        out[0] = h;
        out[1] = max <= 0.0f ? 0.0f : d / max;
        out[2] = max;
        return out;
    }

    public static int core(int c) {
        int r = ColorUtil.red(c);
        int g = ColorUtil.green(c);
        int b = ColorUtil.blue(c);
        return ColorUtil.argb(ColorUtil.alpha(c), r + (int)((float)(255 - r) * 0.62f), g + (int)((float)(255 - g) * 0.62f), b + (int)((float)(255 - b) * 0.62f));
    }

    public static int brighten(int c, float amount) {
        return ColorUtil.lerp(c, c | 0xFFFFFF, amount);
    }

    public static int shade(int c, float factor) {
        return ColorUtil.argb(ColorUtil.alpha(c), (int)((float)ColorUtil.red(c) * factor), (int)((float)ColorUtil.green(c) * factor), (int)((float)ColorUtil.blue(c) * factor));
    }

    public static int multiply(int a, int b) {
        return ColorUtil.argb(ColorUtil.alpha(a) * ColorUtil.alpha(b) / 255, ColorUtil.red(a) * ColorUtil.red(b) / 255, ColorUtil.green(a) * ColorUtil.green(b) / 255, ColorUtil.blue(a) * ColorUtil.blue(b) / 255);
    }

    public static float luminance(int c) {
        return (0.2126f * (float)ColorUtil.red(c) + 0.7152f * (float)ColorUtil.green(c) + 0.0722f * (float)ColorUtil.blue(c)) / 255.0f;
    }

    public static String toHex(int c) {
        return String.format(Locale.ROOT, "#%06X", c & 0xFFFFFF);
    }

    public static String toHexArgb(int c) {
        return String.format(Locale.ROOT, "#%08X", c);
    }

    public static int parseHex(String text, int fallback) {
        if (text == null) {
            return fallback;
        }
        String s = text.trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        } else if (s.startsWith("0x") || s.startsWith("0X")) {
            s = s.substring(2);
        }
        try {
            if (s.length() == 3) {
                int r = Integer.parseInt(s.substring(0, 1), 16);
                int g = Integer.parseInt(s.substring(1, 2), 16);
                int b = Integer.parseInt(s.substring(2, 3), 16);
                return ColorUtil.argb(255, r * 17, g * 17, b * 17);
            }
            if (s.length() == 6) {
                return 0xFF000000 | Integer.parseInt(s, 16);
            }
            if (s.length() == 8) {
                return (int)Long.parseLong(s, 16);
            }
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        return fallback;
    }

    private static int clamp255(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }
}


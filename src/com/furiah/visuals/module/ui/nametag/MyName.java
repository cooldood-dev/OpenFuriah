/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.FontRenderer
 */
package com.furiah.visuals.module.ui.nametag;

import com.furiah.visuals.hud.HudFont;
import com.furiah.visuals.module.ui.nametag.NametagElement;
import com.furiah.visuals.render.ColorUtil;
import java.util.Arrays;
import net.minecraft.client.gui.FontRenderer;

public final class MyName {
    private MyName() {
    }

    public static String plain(String formatted) {
        StringBuilder sb = new StringBuilder(formatted.length());
        for (int i = 0; i < formatted.length(); ++i) {
            char c = formatted.charAt(i);
            if (c == '\u00a7' && i + 1 < formatted.length()) {
                ++i;
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    static int[] ownColors(String formatted, int base) {
        int[] out = new int[formatted.length()];
        int n = 0;
        int color = base & 0xFFFFFF;
        for (int i = 0; i < formatted.length(); ++i) {
            char c = formatted.charAt(i);
            if (c == '\u00a7' && i + 1 < formatted.length()) {
                int code = "0123456789abcdef".indexOf(Character.toLowerCase(formatted.charAt(i + 1)));
                if (code >= 0) {
                    color = HudFont.COLORS[code];
                } else if (Character.toLowerCase(formatted.charAt(i + 1)) == 'r') {
                    color = base & 0xFFFFFF;
                }
                ++i;
                continue;
            }
            out[n++] = color;
        }
        return Arrays.copyOf(out, n);
    }

    static int[] tint(NametagElement e, String plain, String name, double time, int[] own) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        int at = plain.indexOf(name);
        if (at < 0) {
            return null;
        }
        int[] out = new int[plain.length()];
        int n = name.length();
        boolean any = false;
        while (at >= 0) {
            for (int k = 0; k < n; ++k) {
                float t = n == 1 ? 0.5f : (float)k / (float)(n - 1);
                int c = e.nameColorAt(t, time);
                float shine = e.shimmerAt(t, time);
                if (c == 0) {
                    if (shine <= 0.0f) continue;
                    int n2 = c = own != null && at + k < own.length ? own[at + k] | 0xFF000000 : -1;
                }
                if (shine > 0.0f) {
                    c = ColorUtil.lerp(c | 0xFF000000, -1, shine);
                }
                out[at + k] = c | 0xFF000000;
                any = true;
            }
            at = plain.indexOf(name, at + n);
        }
        return (int[])(any ? out : null);
    }

    static int[] tintFormatted(NametagElement e, String formatted, String name, double time, int base) {
        String plain = MyName.plain(formatted);
        if (name == null || plain.indexOf(name) < 0) {
            return null;
        }
        return MyName.tint(e, plain, name, time, e.shimmer.get() ? MyName.ownColors(formatted, base) : null);
    }

    public static void drawVanilla(FontRenderer fr, String formatted, float x, float y, int color, boolean shadow, int[] tint) {
        if (tint == null) {
            fr.func_175065_a(formatted, x, y, color, shadow);
            return;
        }
        int alpha = color & 0xFF000000;
        StringBuilder run = new StringBuilder();
        float runX = x;
        char activeColor = '\u0000';
        StringBuilder styles = new StringBuilder();
        int glyph = 0;
        for (int i = 0; i < formatted.length(); ++i) {
            char c = formatted.charAt(i);
            if (c == '\u00a7' && i + 1 < formatted.length()) {
                char code = Character.toLowerCase(formatted.charAt(i + 1));
                if ("0123456789abcdef".indexOf(code) >= 0) {
                    activeColor = code;
                    styles.setLength(0);
                } else if (code == 'r') {
                    activeColor = '\u0000';
                    styles.setLength(0);
                } else if ("klmno".indexOf(code) >= 0) {
                    styles.append('\u00a7').append(code);
                }
                run.append(c).append(formatted.charAt(i + 1));
                ++i;
                continue;
            }
            if (glyph < tint.length && tint[glyph] != 0) {
                if (run.length() > 0) {
                    String s = run.toString();
                    fr.func_175065_a(s, runX, y, color, shadow);
                    runX += (float)fr.func_78256_a(s);
                    run.setLength(0);
                }
                String s = styles + String.valueOf(c);
                fr.func_175065_a(s, runX, y, alpha | tint[glyph] & 0xFFFFFF, shadow);
                runX += (float)fr.func_78256_a(s);
                if (activeColor != '\u0000') {
                    run.append('\u00a7').append(activeColor);
                }
                run.append((CharSequence)styles);
            } else {
                run.append(c);
            }
            ++glyph;
        }
        if (run.length() > 0) {
            fr.func_175065_a(run.toString(), runX, y, color, shadow);
        }
    }
}


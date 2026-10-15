/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.gui.Ui;

public final class MenuIcons {
    private MenuIcons() {
    }

    public static void section(String id, float cx, float cy, float s, int c) {
        float r = s / 2.0f;
        float t = Math.max(0.9f, s * 0.1f);
        if ("target_aura".equals(id)) {
            Ui.arc(cx, cy, r * 0.62f, t, 0.0f, 360.0f, false, c);
            Ui.circle(cx, cy, r * 0.2f, c);
            Ui.line(cx, cy - r, cx, cy - r * 0.78f, t, true, c);
            Ui.line(cx, cy + r * 0.78f, cx, cy + r, t, true, c);
            Ui.line(cx - r, cy, cx - r * 0.78f, cy, t, true, c);
            Ui.line(cx + r * 0.78f, cy, cx + r, cy, t, true, c);
        } else if ("hit_effect".equals(id)) {
            for (int i = 0; i < 8; ++i) {
                double a = (double)i * Math.PI / 4.0 + 0.39269908169872414;
                float in = r * 0.32f;
                float out = i % 2 == 0 ? r : r * 0.68f;
                Ui.line(cx + (float)Math.cos(a) * in, cy + (float)Math.sin(a) * in, cx + (float)Math.cos(a) * out, cy + (float)Math.sin(a) * out, t, true, c);
            }
            Ui.circle(cx, cy, r * 0.16f, c);
        } else if ("kill_effects".equals(id)) {
            Ui.arc(cx, cy - r * 0.12f, r * 0.62f, t, 0.0f, 360.0f, false, c);
            Ui.circle(cx - r * 0.25f, cy - r * 0.12f, r * 0.15f, c);
            Ui.circle(cx + r * 0.25f, cy - r * 0.12f, r * 0.15f, c);
            Ui.line(cx - r * 0.3f, cy + r * 0.5f, cx - r * 0.3f, cy + r * 0.9f, t, true, c);
            Ui.line(cx, cy + r * 0.52f, cx, cy + r * 0.9f, t, true, c);
            Ui.line(cx + r * 0.3f, cy + r * 0.5f, cx + r * 0.3f, cy + r * 0.9f, t, true, c);
        } else if ("landing_impact".equals(id)) {
            Ui.line(cx, cy - r, cx, cy + r * 0.25f, t, true, c);
            Ui.line(cx, cy + r * 0.3f, cx - r * 0.38f, cy - r * 0.08f, t, true, c);
            Ui.line(cx, cy + r * 0.3f, cx + r * 0.38f, cy - r * 0.08f, t, true, c);
            Ui.line(cx - r, cy + r * 0.82f, cx + r, cy + r * 0.82f, t, true, c);
        } else if ("trails".equals(id)) {
            Ui.arc(cx + r * 0.45f, cy + r * 0.45f, r * 1.05f, t, 270.0f, 90.0f, true, c);
            Ui.arc(cx + r * 0.45f, cy + r * 0.45f, r * 0.6f, t * 0.85f, 285.0f, 70.0f, true, c);
            Ui.circle(cx + r * 0.45f, cy - r * 0.6f, r * 0.26f, c);
        } else if ("particles".equals(id)) {
            MenuIcons.sparkle(cx - r * 0.3f, cy + r * 0.2f, r * 0.62f, t, c);
            MenuIcons.sparkle(cx + r * 0.5f, cy - r * 0.45f, r * 0.38f, t * 0.85f, c);
            MenuIcons.sparkle(cx + r * 0.55f, cy + r * 0.6f, r * 0.26f, t * 0.8f, c);
        } else if ("weapons".equals(id)) {
            Ui.line(cx - r * 0.55f, cy + r * 0.55f, cx + r * 0.9f, cy - r * 0.9f, t * 1.15f, true, c);
            Ui.line(cx - r * 0.75f, cy + r * 0.05f, cx - r * 0.05f, cy + r * 0.75f, t, true, c);
            Ui.circle(cx - r * 0.8f, cy + r * 0.8f, r * 0.17f, c);
        } else if ("glow".equals(id)) {
            Ui.circle(cx, cy, r * 0.36f, c);
            for (int i = 0; i < 8; ++i) {
                double a = (double)i * Math.PI / 4.0;
                Ui.line(cx + (float)Math.cos(a) * r * 0.6f, cy + (float)Math.sin(a) * r * 0.6f, cx + (float)Math.cos(a) * r * 0.92f, cy + (float)Math.sin(a) * r * 0.92f, t, true, c);
            }
        } else if ("ambience".equals(id)) {
            float[] ys = new float[]{-0.5f, 0.05f, 0.6f};
            float[] ends = new float[]{0.55f, 0.85f, 0.35f};
            for (int i = 0; i < 3; ++i) {
                float y = cy + r * ys[i];
                float end = cx + r * ends[i];
                Ui.line(cx - r, y, end, y, t, true, c);
                Ui.arc(end, y - r * 0.2f, r * 0.2f, t, 90.0f, 180.0f, true, c);
            }
        } else if ("dynamic_skies".equals(id)) {
            Ui.arc(cx - r * 0.12f, cy + r * 0.05f, r * 0.62f, t * 1.9f, 180.0f, 230.0f, true, c);
            MenuIcons.sparkle(cx + r * 0.55f, cy - r * 0.55f, r * 0.32f, t * 0.8f, c);
        } else if ("motion_blur".equals(id)) {
            Ui.circle(cx + r * 0.45f, cy, r * 0.42f, c);
            Ui.line(cx - r, cy - r * 0.42f, cx - r * 0.1f, cy - r * 0.42f, t, true, c);
            Ui.line(cx - r * 0.7f, cy, cx - r * 0.1f, cy, t, true, c);
            Ui.line(cx - r, cy + r * 0.42f, cx - r * 0.1f, cy + r * 0.42f, t, true, c);
        } else if ("watermark".equals(id)) {
            Ui.outline(cx - r, cy - r * 0.42f, s, r * 0.84f, r * 0.42f, t, c);
            Ui.circle(cx - r * 0.5f, cy, r * 0.16f, c);
            Ui.line(cx - r * 0.15f, cy, cx + r * 0.55f, cy, t, true, c);
        } else if ("ui".equals(id)) {
            Ui.outline(cx - r, cy - r * 0.75f, s, r * 1.5f, r * 0.25f, t, c);
            Ui.line(cx, cy - r * 0.35f, cx, cy + r * 0.05f, t * 0.9f, true, c);
            Ui.line(cx - r * 0.2f, cy - r * 0.15f, cx + r * 0.2f, cy - r * 0.15f, t * 0.9f, true, c);
            Ui.line(cx - r * 0.55f, cy + r * 0.42f, cx + r * 0.55f, cy + r * 0.42f, t, true, c);
        } else if ("misc".equals(id)) {
            float[] ys = new float[]{-0.55f, 0.0f, 0.55f};
            float[] knobs = new float[]{-0.35f, 0.4f, -0.05f};
            for (int i = 0; i < 3; ++i) {
                float y = cy + r * ys[i];
                Ui.line(cx - r, y, cx + r, y, t, true, c);
                Ui.circle(cx + r * knobs[i], y, t * 1.7f, c);
            }
        } else {
            Ui.circle(cx, cy, r * 0.45f, c);
        }
    }

    private static void sparkle(float cx, float cy, float r, float t, int c) {
        Ui.line(cx, cy - r, cx, cy + r, t, true, c);
        Ui.line(cx - r, cy, cx + r, cy, t, true, c);
        Ui.circle(cx, cy, t * 0.9f, c);
    }

    public static void search(float cx, float cy, float s, int c) {
        float r = s * 0.3f;
        float t = Math.max(0.9f, s * 0.11f);
        float ox = cx - s * 0.08f;
        float oy = cy - s * 0.08f;
        Ui.outline(ox - r, oy - r, r * 2.0f, r * 2.0f, r, t, c);
        float k = 0.7071f;
        Ui.line(ox + r * k + t * 0.3f, oy + r * k + t * 0.3f, cx + s * 0.42f, cy + s * 0.42f, t * 1.15f, true, c);
    }

    public static void sections(float cx, float cy, float s, int c) {
        float t = Math.max(0.9f, s * 0.11f);
        float x = cx - s / 2.0f;
        for (int i = -1; i <= 1; ++i) {
            float y = cy + (float)i * s * 0.32f;
            Ui.circle(x + t, y, t * 0.95f, c);
            Ui.line(x + s * 0.3f, y, x + s, y, t, true, c);
        }
    }

    public static void reset(float cx, float cy, float r, int c) {
        float t = Math.max(0.8f, r * 0.26f);
        Ui.arc(cx, cy, r, t, 70.0f, 310.0f, true, c);
        double end = Math.toRadians(20.0);
        float ex = cx + (float)Math.sin(end) * r;
        float ey = cy - (float)Math.cos(end) * r;
        double dir = Math.atan2(Math.sin(end), Math.cos(end));
        for (int k = -1; k <= 1; k += 2) {
            double a = dir + Math.PI + (double)k * Math.toRadians(40.0);
            Ui.line(ex, ey, ex + (float)Math.cos(a) * r * 0.75f, ey + (float)Math.sin(a) * r * 0.75f, t, true, c);
        }
    }

    public static void jump(float cx, float cy, int c) {
        float t;
        int i;
        for (i = 0; i <= 6; ++i) {
            t = (float)i / 6.0f;
            Ui.circle(cx - 3.2f + t * 6.4f, cy + 3.2f - t * 6.4f, 0.7f, c);
        }
        for (i = 1; i <= 4; ++i) {
            t = (float)i * 0.9f;
            Ui.circle(cx + 3.2f - t, cy - 3.2f, 0.7f, c);
            Ui.circle(cx + 3.2f, cy - 3.2f + t, 0.7f, c);
        }
    }

    public static void back(float cx, float cy, float s, int c) {
        float r = s / 2.0f;
        float t = Math.max(0.8f, s * 0.12f);
        Ui.line(cx - r, cy, cx + r, cy, t, true, c);
        Ui.line(cx - r, cy, cx - r * 0.35f, cy - r * 0.62f, t, true, c);
        Ui.line(cx - r, cy, cx - r * 0.35f, cy + r * 0.62f, t, true, c);
    }

    public static void chevron(float cx, float cy, float size, float t, int c) {
        double angle = (double)t * Math.PI / 2.0;
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        float th = Math.max(0.9f, size * 0.42f);
        float tipX = (float)((double)cx + dx * (double)size * 0.5);
        float tipY = (float)((double)cy + dy * (double)size * 0.5);
        for (int s = -1; s <= 1; s += 2) {
            float ex = (float)((double)cx - dx * (double)size * 0.5 - dy * (double)size * (double)s);
            float ey = (float)((double)cy - dy * (double)size * 0.5 + dx * (double)size * (double)s);
            Ui.line(tipX, tipY, ex, ey, th, true, c);
        }
    }

    public static void move(float cx, float cy, float s, int c) {
        float r = s / 2.0f;
        float t = Math.max(0.8f, s * 0.11f);
        float h = r * 0.34f;
        Ui.line(cx - r, cy, cx + r, cy, t, true, c);
        Ui.line(cx, cy - r, cx, cy + r, t, true, c);
        for (int k = -1; k <= 1; k += 2) {
            float ex = cx + (float)k * r;
            float ey = cy + (float)k * r;
            Ui.line(ex, cy, ex - (float)k * h, cy - h, t, true, c);
            Ui.line(ex, cy, ex - (float)k * h, cy + h, t, true, c);
            Ui.line(cx, ey, cx - h, ey - (float)k * h, t, true, c);
            Ui.line(cx, ey, cx + h, ey - (float)k * h, t, true, c);
        }
    }

    public static void play(float cx, float cy, float s, int c) {
        int steps = 8;
        float w = s * 0.85f;
        float x0 = cx - w * 0.4f;
        float step = w / (float)steps;
        for (int i = 0; i < steps; ++i) {
            float h = s / 2.0f * (1.0f - (float)i / (float)steps);
            Ui.rect(x0 + (float)i * step, cy - h, step + 0.05f, h * 2.0f, c);
        }
    }
}


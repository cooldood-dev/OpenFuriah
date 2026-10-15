/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.render;

import com.furiah.visuals.render.ColorUtil;

public final class PreviewBackdrop {
    public static final int SLATE_TOP = -12959412;
    public static final int SLATE_BOTTOM = -14012360;
    public static final int GRID = 8;
    private static final int BOTTOM = ColorUtil.shade(-15723493, 0.44f);
    private static final int EDGE = ColorUtil.lerp(-15065305, -1, 0.1f);
    private static final float[] LIFT = new float[]{9.0f, 11.0f, 14.0f};
    private static final float[] SLATE_LIFT = new float[]{12.0f, 13.0f, 15.0f};
    private static final int[][] CORNERS = new int[2][];

    private PreviewBackdrop() {
    }

    public static int[] corners(boolean slate) {
        int k = slate ? 1 : 0;
        int[] c = CORNERS[k];
        if (c == null) {
            c = new int[81];
            for (int j = 0; j <= 8; ++j) {
                for (int i = 0; i <= 8; ++i) {
                    c[j * 9 + i] = PreviewBackdrop.color(-1.0f + 2.0f * (float)i / 8.0f, -1.0f + 2.0f * (float)j / 8.0f, slate);
                }
            }
            PreviewBackdrop.CORNERS[k] = c;
        }
        return c;
    }

    public static int color(float x, float y, boolean slate) {
        int top = slate ? -12959412 : -15723493;
        int bottom = slate ? -14012360 : BOTTOM;
        int c = ColorUtil.lerp(bottom, top, Math.max(0.0f, Math.min(1.0f, (y + 1.0f) * 0.5f)));
        float r = (float)Math.sqrt(x * x + (y - 0.1f) * (y - 0.1f) * 0.9f);
        float k = 1.0f - PreviewBackdrop.smooth(0.05f, 1.25f, r);
        float[] lift = slate ? SLATE_LIFT : LIFT;
        int red = Math.min(255, (c >> 16 & 0xFF) + Math.round(lift[0] * k));
        int green = Math.min(255, (c >> 8 & 0xFF) + Math.round(lift[1] * k));
        int blue = Math.min(255, (c & 0xFF) + Math.round(lift[2] * k));
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    public static int groundEdge() {
        return EDGE;
    }

    private static float smooth(float a, float b, float x) {
        float t = Math.max(0.0f, Math.min(1.0f, (x - a) / (b - a)));
        return t * t * (3.0f - 2.0f * t);
    }
}


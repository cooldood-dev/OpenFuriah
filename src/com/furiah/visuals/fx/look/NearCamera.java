/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx.look;

import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;

public final class NearCamera {
    public static final float OUTER = 1.2f;
    public static final float INNER = 0.48f;
    public static final float DARK_WITHIN = 1.5f;
    public static final float DARK_CAP = 0.35f;

    private NearCamera() {
    }

    public static float fade(Camera cam, double x, double y, double z) {
        if (cam == null) {
            return 1.0f;
        }
        float d = (float)Math.sqrt(cam.distanceSq(x, y, z));
        return Easing.smoothstep(0.48f, 1.2f, d);
    }

    public static float dark(Camera cam, double x, double y, double z, float alpha) {
        if (cam == null || alpha <= 0.35f) {
            return alpha;
        }
        float d = (float)Math.sqrt(cam.distanceSq(x, y, z));
        float k = Easing.smoothstep(1.5f, 2.0f, d);
        return 0.35f + (alpha - 0.35f) * k;
    }
}


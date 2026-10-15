/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.module.ambience.AmbienceModule;

public final class Breeze {
    public static final float GENTLE = 0.55f;

    private Breeze() {
    }

    public static float[] at(double x, double y, double z, boolean preview, float[] out) {
        if (!preview) {
            AmbienceModule ambience;
            AmbienceModule ambienceModule = ambience = FuriahsVisuals.instance == null ? null : FuriahsVisuals.instance.getAmbience();
            if (ambience != null && ambience.windAt(x, y, z, out)) {
                return out;
            }
        }
        Breeze.gentle(preview ? ClientClock.seconds() : GameClock.seconds(), out);
        return out;
    }

    public static void gentle(float[] out) {
        Breeze.gentle(GameClock.seconds(), out);
    }

    private static void gentle(double t, float[] out) {
        double heading = 0.6 + 0.5 * Math.sin(t * 0.019) + 0.25 * Math.sin(t * 0.053 + 1.3);
        double gust = 1.0 + 0.25 * Math.sin(t * 0.41) * Math.sin(t * 0.17 + 0.7);
        out[0] = (float)(Math.cos(heading) * (double)0.55f * gust);
        out[1] = 0.0f;
        out[2] = (float)(Math.sin(heading) * (double)0.55f * gust);
    }
}


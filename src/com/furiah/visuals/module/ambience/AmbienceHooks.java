/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Vec3
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.sky.SkyModule;
import net.minecraft.util.Vec3;

public final class AmbienceHooks {
    private static boolean failed;

    private AmbienceHooks() {
    }

    private static AmbienceModule module() {
        FuriahsVisuals mod = FuriahsVisuals.instance;
        return mod == null ? null : mod.getAmbience();
    }

    public static Vec3 skyColor(Vec3 sky) {
        if (failed) {
            return sky;
        }
        try {
            AmbienceModule m = AmbienceHooks.module();
            return m == null ? sky : m.tintSky(sky);
        }
        catch (Throwable t) {
            AmbienceHooks.fail(t);
            return sky;
        }
    }

    public static Vec3 cloudColor(Vec3 clouds) {
        if (failed) {
            return clouds;
        }
        try {
            FuriahsVisuals mod = FuriahsVisuals.instance;
            SkyModule sky = mod == null ? null : mod.getSky();
            Vec3 c = sky == null ? clouds : sky.tintClouds(clouds);
            AmbienceModule m = AmbienceHooks.module();
            return m == null ? c : m.tintClouds(c);
        }
        catch (Throwable t) {
            AmbienceHooks.fail(t);
            return clouds;
        }
    }

    public static void afterSky(float partialTicks) {
        if (failed) {
            return;
        }
        try {
            AmbienceModule m = AmbienceHooks.module();
            if (m != null) {
                m.renderSkyPass(partialTicks);
            }
        }
        catch (Throwable t) {
            AmbienceHooks.fail(t);
        }
    }

    private static void fail(Throwable t) {
        if (!failed) {
            failed = true;
            FuriahsVisuals.LOG.error("Ambience's sky hooks failed and are switched off for this session", t);
        }
    }
}


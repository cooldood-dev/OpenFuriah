/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbientEnv;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.ambience.AmbientStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Procedural;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import net.minecraft.client.Minecraft;

final class AuroraStyle
extends AmbientStyleBase {
    private static final int COLUMNS = 56;
    final SliderSetting brightness;
    final SliderSetting altitude;
    final SliderSetting curtains;
    final BooleanSetting overworldOnly;
    private final Rng rng2 = new Rng();

    AuroraStyle(AmbienceModule module) {
        super(module, AmbientStyle.AURORA, AuroraStyle.spec());
        this.brightness = this.setting(new SliderSetting("aurora.brightness", "Brightness", "How bright the curtains are.", 10.0, 200.0, 100.0, 5.0).unit("%"));
        this.altitude = this.setting(new SliderSetting("aurora.height", "Height", "How high in the sky, and how tall, the curtains are.", 0.5, 2.0, 1.0, 0.05).unit("\u00d7"));
        this.curtains = this.setting(new SliderSetting("aurora.curtains", "Curtains", "How many curtains there are.", 1.0, 6.0, 3.0, 1.0));
        this.overworldOnly = this.setting(new BooleanSetting("aurora.overworldOnly", "Overworld Only", "Only in the overworld's sky.", true));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.volume = false;
        s.opacity = 85.0f;
        s.time = AmbientStyleBase.TimeRule.NIGHT;
        s.color = new ColorSetting("aurora.color", "Color", "The curtains' colors; a gradient runs along each curtain.", ColorSetting.Mode.GRADIENT, -13176165, -6267649, 1.0);
        return s;
    }

    @Override
    int fixedCount() {
        return 0;
    }

    @Override
    protected boolean spawn(AmbientEnv env, int i, float r, boolean fresh) {
        return false;
    }

    @Override
    protected boolean step(AmbientEnv env, int i, float r, float dt) {
        return false;
    }

    @Override
    void draw(AmbientEnv env) {
    }

    @Override
    void drawSky(AmbientEnv env) {
        int k;
        if (this.presence <= 0.0f || !env.preview && env.world == null) {
            return;
        }
        if (!env.preview && this.overworldOnly.get() && env.world.field_73011_w.func_177502_q() != 0) {
            return;
        }
        float night = this.time.get() == AmbientStyleBase.TimeRule.NIGHT ? 1.0f - Easing.smoothstep(0.1f, 0.6f, env.daylight) : (this.time.get() == AmbientStyleBase.TimeRule.DAY ? Easing.smoothstep(0.4f, 0.9f, env.daylight) : 1.0f);
        float rain = env.preview ? 1.0f : 1.0f - env.world.func_72867_j(env.partialTicks) * 0.85f;
        float a = this.presence * env.globalAlpha * this.opacity.getFloat() / 100.0f * this.brightness.getFloat() / 100.0f * night * rain;
        if (a <= 0.003f) {
            return;
        }
        float far = env.preview ? env.previewFar : Math.max(64.0f, (float)Minecraft.func_71410_x().field_71474_y.field_151451_c * 16.0f);
        float clip = env.skyPass ? far * 2.0f : far * 1.41f;
        double topMax = 1.4 * (double)this.altitude.getFloat();
        double dist = Math.min((double)far * 1.1, (double)clip * 0.9 / Math.sqrt(1.0 + topMax * topMax));
        double t = env.time * (double)this.speed.getFloat();
        float glowK = this.glowK();
        RenderState.additive();
        int n = this.curtains.getInt();
        for (k = 0; k < n; ++k) {
            this.curtain(k, dist, t, a, glowK, false);
        }
        Vfx.flush();
        if (glowK > 0.0f) {
            for (k = 0; k < n; ++k) {
                this.curtain(k, dist, t, a, glowK, true);
            }
            Vfx.flush();
        }
    }

    private void curtain(int k, double dist, double t, float a, float glowK, boolean edge) {
        this.rng2.seed(k * 7919 + 13, 5);
        int n = this.curtains.getInt();
        double center = -1.5707963267948966 + ((double)k - (double)(n - 1) / 2.0) * 0.85 + ((double)this.rng2.next() - 0.5) * 0.4 + t * 0.004 * (double)((double)this.rng2.next() < 0.5 ? -1 : 1);
        double span = Math.toRadians(this.rng2.range(95.0f, 150.0f));
        float alt = this.altitude.getFloat();
        double bottom = dist * (0.36 + 0.06 * (double)k + 0.06 * (double)this.rng2.next()) * (double)alt;
        double height = dist * (0.6 + 0.25 * (double)this.rng2.next()) * (double)alt;
        int seed = k * 131 + 7;
        float scroll = (float)(t * 0.012 + (double)this.rng2.next());
        double prevX = 0.0;
        double prevZ = 0.0;
        double prevTop = 0.0;
        double prevBottom = 0.0;
        int prevC = 0;
        int prevCTop = 0;
        float prevU = 0.0f;
        for (int j = 0; j <= 56; ++j) {
            float s = (float)j / 56.0f;
            double phi = center - span / 2.0 + span * (double)s;
            double wave = dist * (0.07 * (double)Procedural.fbm((float)(phi * 1.7 + t * 0.03), seed) + 0.03 * Math.sin(phi * 5.0 + t * 0.2));
            double rad = dist + wave;
            double x = Math.cos(phi) * rad;
            double z = Math.sin(phi) * rad;
            float ripple = 0.55f + 0.45f * (float)Math.sin(phi * 9.0 - t * 0.6 + (double)k);
            float ends = Easing.smoothstep(0.0f, 0.18f, s) * Easing.smoothstep(0.0f, 0.18f, 1.0f - s);
            float lift = (float)((double)Procedural.fbm((float)(phi * 2.3 - t * 0.02), seed + 5) * height * 0.18);
            double b = bottom + (double)lift;
            double top = b + height * (0.8 + 0.2 * (double)Procedural.noise((float)(phi * 3.0 + t * 0.05), seed + 9));
            int c = this.color.getColor(s);
            float edgeA = a * ends * ripple;
            int cBottom = ColorUtil.mulAlpha(c, Math.min(1.0f, edgeA * 0.9f));
            int cTop = ColorUtil.mulAlpha(ColorUtil.lerp(c, -1, 0.1f), 0.0f);
            float u = s * 7.0f + scroll;
            if (j > 0 && !edge) {
                Vfx.quadUV(Textures.STREAKS, prevX, prevBottom, prevZ, prevU, 0.0, prevC, x, b, z, u, 0.0, cBottom, x, top, z, u, 1.0, cTop, prevX, prevTop, prevZ, prevU, 1.0, prevCTop);
            } else if (j > 0) {
                double eh = height * 0.07;
                float pa = (float)(prevC >>> 24) / 255.0f;
                int e0 = ColorUtil.mulAlpha(ColorUtil.lerp(prevC | 0xFF000000, -1, 0.25f), pa * 0.85f * glowK);
                int e1 = ColorUtil.mulAlpha(ColorUtil.lerp(c, -1, 0.25f), edgeA * 0.8f * glowK);
                Vfx.quadUV(Textures.WHITE, prevX, prevBottom - eh * 0.25, prevZ, 0.5, 0.5, e0 & 0xFFFFFF, x, b - eh * 0.25, z, 0.5, 0.5, e1 & 0xFFFFFF, x, b, z, 0.5, 0.5, e1, prevX, prevBottom, prevZ, 0.5, 0.5, e0);
                Vfx.quadUV(Textures.WHITE, prevX, prevBottom, prevZ, 0.5, 0.5, e0, x, b, z, 0.5, 0.5, e1, x, b + eh, z, 0.5, 0.5, e1 & 0xFFFFFF, prevX, prevBottom + eh, prevZ, 0.5, 0.5, e0 & 0xFFFFFF);
            }
            prevX = x;
            prevZ = z;
            prevBottom = b;
            prevTop = top;
            prevC = cBottom;
            prevCTop = cTop;
            prevU = u;
        }
    }
}


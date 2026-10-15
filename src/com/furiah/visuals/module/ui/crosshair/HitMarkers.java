/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.entity.Entity
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.ScreenProjection;
import com.furiah.visuals.module.ui.crosshair.CrosshairElement;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.Displayable;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;

final class HitMarkers {
    private static final long COMBO_NANOS = 650000000L;
    private static final int MAX_COMBO = 5;
    private long hitNanos = -1L;
    private long killNanos = -1L;
    private boolean crit;
    private int combo;
    private Entity target;
    private double hitDx;
    private double hitDy;
    private double hitDz;
    private final float[] screen = new float[2];

    HitMarkers() {
    }

    void hit(Entity target, boolean crit, long now) {
        this.combo = this.hitNanos >= 0L && now - this.hitNanos < 650000000L ? Math.min(5, this.combo + 1) : 0;
        this.hitNanos = now;
        this.crit = crit;
        this.target = target;
        if (target != null) {
            this.hitDx = 0.0;
            this.hitDy = (double)target.field_70131_O * 0.62;
            this.hitDz = 0.0;
        }
    }

    void kill(long now) {
        this.killNanos = now;
    }

    void clear() {
        this.killNanos = -1L;
        this.hitNanos = -1L;
        this.combo = 0;
        this.target = null;
    }

    float skullCover(CrosshairElement e, long now) {
        if (!e.killMarker.get() || e.killStyle.get() != KillStyle.SKULL || this.killNanos < 0L) {
            return 0.0f;
        }
        float age = (float)(now - this.killNanos) / 1.0E9f;
        float dur = e.killDuration.getFloat() / 1000.0f;
        return age >= dur ? 0.0f : HitMarkers.fade(age / dur, false);
    }

    boolean showing(CrosshairElement e, long now) {
        return e.hitMarker.get() && this.hitNanos >= 0L && now - this.hitNanos < (long)(e.hitDuration.get() * 1000000.0) || e.killMarker.get() && this.killNanos >= 0L && now - this.killNanos < (long)(e.killDuration.get() * 1000000.0);
    }

    void draw(CrosshairElement e, float cx, float cy, float k, float reach, float partialTicks, long now) {
        float dur;
        float age;
        float clear = (reach + 2.0f) * k;
        boolean calm = FuriahsVisuals.instance.isReduceFlashing();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        Ui.premultiplied(false);
        if (e.hitMarker.get() && this.hitNanos >= 0L) {
            age = (float)(now - this.hitNanos) / 1.0E9f;
            dur = e.hitDuration.getFloat() / 1000.0f;
            if (age < dur) {
                double tz;
                double ty;
                double tx;
                float x = cx;
                float y = cy;
                float around = clear;
                if (e.hitPosition.get() == Position.ON_TARGET && this.target != null && !this.target.field_70128_L && ScreenProjection.project(tx = this.target.field_70142_S + (this.target.field_70165_t - this.target.field_70142_S) * (double)partialTicks + this.hitDx, ty = this.target.field_70137_T + (this.target.field_70163_u - this.target.field_70137_T) * (double)partialTicks + this.hitDy, tz = this.target.field_70136_U + (this.target.field_70161_v - this.target.field_70136_U) * (double)partialTicks + this.hitDz, this.screen)) {
                    x = this.screen[0];
                    y = this.screen[1];
                    around = 0.0f;
                }
                float p = age / dur;
                float size = e.hitSize.getFloat() * k * (this.crit ? 1.25f : 1.0f) * (1.0f + 0.1f * (float)this.combo);
                int color = this.crit ? e.critColor.getColor(0.5f) : e.hitColor.getColor(0.5f);
                HitMarkers.drawHit(e.hitStyle.get(), x, y, size, e.hitThickness.getFloat() * k, color, p, calm, around);
            } else {
                this.combo = 0;
            }
        }
        if (e.killMarker.get() && this.killNanos >= 0L && (age = (float)(now - this.killNanos) / 1.0E9f) < (dur = e.killDuration.getFloat() / 1000.0f)) {
            HitMarkers.drawKill(e.killStyle.get(), cx, cy, e.killSize.getFloat() * k, e.hitThickness.getFloat() * k * 1.3f, e.killColor.getColor(0.5f), age / dur, calm, clear);
        }
    }

    private static float fade(float p, boolean calm) {
        float a = p < 0.55f ? 1.0f : 1.0f - (p - 0.55f) / 0.45f;
        return Math.max(0.0f, a) * (calm ? 0.65f : 1.0f);
    }

    private static void drawHit(HitStyle style, float x, float y, float size, float th, int color, float p, boolean calm, float clear) {
        float a = HitMarkers.fade(p, calm);
        float pop = calm ? 1.0f : 1.0f + 0.18f * Math.max(0.0f, 1.0f - p * 5.0f);
        block5: for (int pass = 0; pass < 2; ++pass) {
            int col = pass == 0 ? ColorUtil.mulAlpha(-16777216, 0.45f * a) : ColorUtil.mulAlpha(color | 0xFF000000, a);
            float t = pass == 0 ? th + 1.5f : th;
            switch (style) {
                case BURST: {
                    float sn;
                    float cs;
                    double ang;
                    int i;
                    float r0 = Math.max(clear, 3.0f * size / 6.0f) + 9.0f * HitMarkers.easeOut(p) * size / 6.0f;
                    float r1 = r0 + size * 0.5f;
                    for (i = 0; i < 4; ++i) {
                        ang = Math.toRadians(45 + i * 90);
                        cs = (float)Math.cos(ang);
                        sn = (float)Math.sin(ang);
                        Ui.line(x + cs * r0, y + sn * r0, x + cs * r1, y + sn * r1, t, true, col);
                    }
                    continue block5;
                }
                case RING: {
                    Ui.arc(x, y, Math.max(clear, size * 0.5f) + size * 0.9f * HitMarkers.easeOut(p), t, 0.0f, 360.0f, false, col);
                    continue block5;
                }
                case DOT: {
                    float r = size * 0.35f * pop + (pass == 0 ? 0.75f : 0.0f);
                    Ui.roundRect(x - r, y - r, r * 2.0f, r * 2.0f, r, col);
                    continue block5;
                }
                default: {
                    float sn;
                    float cs;
                    double ang;
                    int i;
                    float r0 = Math.max(size * 0.45f * pop, clear);
                    float r1 = r0 + size * pop;
                    for (i = 0; i < 4; ++i) {
                        ang = Math.toRadians(45 + i * 90);
                        cs = (float)Math.cos(ang);
                        sn = (float)Math.sin(ang);
                        float e = pass == 0 ? 0.75f : 0.0f;
                        Ui.line(x + cs * (r0 - e), y + sn * (r0 - e), x + cs * (r1 + e), y + sn * (r1 + e), t, false, col);
                    }
                }
            }
        }
    }

    private static void drawKill(KillStyle style, float x, float y, float size, float th, int color, float p, boolean calm, float clear) {
        float a = HitMarkers.fade(p, calm);
        float pop = calm ? 1.0f : 1.0f + 0.25f * Math.max(0.0f, 1.0f - p * 4.0f);
        block4: for (int pass = 0; pass < 2; ++pass) {
            int col = pass == 0 ? ColorUtil.mulAlpha(-16777216, 0.45f * a) : ColorUtil.mulAlpha(color | 0xFF000000, a);
            float t = pass == 0 ? th + 1.5f : th;
            switch (style) {
                case SKULL: {
                    float s = size * 2.6f * pop + (pass == 0 ? 2.0f : 0.0f);
                    IslandIcons.draw(IslandIcons.Icon.SKULL, x - s / 2.0f, y - s / 2.0f, s, col);
                    continue block4;
                }
                case RING_BURST: {
                    float base = Math.max(clear, size * 0.6f);
                    Ui.arc(x, y, base + size * 1.2f * HitMarkers.easeOut(p), t, 0.0f, 360.0f, false, col);
                    float r0 = base + size * (0.3f + 1.4f * HitMarkers.easeOut(p));
                    float r1 = r0 + size * 0.45f;
                    for (int i = 0; i < 8; ++i) {
                        double ang = Math.toRadians(22.5 + (double)(i * 45));
                        float cs = (float)Math.cos(ang);
                        float sn = (float)Math.sin(ang);
                        Ui.line(x + cs * r0, y + sn * r0, x + cs * r1, y + sn * r1, t * 0.8f, true, col);
                    }
                    continue block4;
                }
                default: {
                    float r0 = Math.max(size * 0.4f * pop, clear);
                    float r1 = r0 + size * pop;
                    for (int i = 0; i < 4; ++i) {
                        double ang = Math.toRadians(45 + i * 90);
                        float cs = (float)Math.cos(ang);
                        float sn = (float)Math.sin(ang);
                        float e = pass == 0 ? 0.75f : 0.0f;
                        Ui.line(x + cs * (r0 - e), y + sn * (r0 - e), x + cs * (r1 + e), y + sn * (r1 + e), t, false, col);
                    }
                }
            }
        }
    }

    private static float easeOut(float p) {
        float q = 1.0f - Math.min(1.0f, Math.max(0.0f, p));
        return 1.0f - q * q * q;
    }

    static enum Position implements Displayable
    {
        ON_CROSSHAIR("On Crosshair", "Round the crosshair"),
        ON_TARGET("On Target", "Where the hit landed on the target, facing you");

        private final String displayName;
        private final String description;

        private Position(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    static enum KillStyle implements Displayable
    {
        RED_X("Red X", "A bigger, red hit marker"),
        SKULL("Skull", "A skull that pops in"),
        RING_BURST("Ring Burst", "A ring bursting out with sparks");

        private final String displayName;
        private final String description;

        private KillStyle(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    static enum HitStyle implements Displayable
    {
        CLASSIC_X("Classic X", "Four short diagonal lines round the center"),
        BURST("Burst", "Four short ticks that fly outward"),
        RING("Ring", "A ring that opens out"),
        DOT("Dot", "A dot that pops");

        private final String displayName;
        private final String description;

        private HitStyle(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}


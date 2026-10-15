/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.DepthPull;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.PoseSnapshot;
import com.furiah.visuals.render.Silhouette;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class SoulKnockStyle
extends HitStyleBase {
    public final SliderSetting distance;
    public final BooleanSetting motes;
    private final Silhouette.Look look = new Silhouette.Look();
    private final double[] point = new double[3];

    public SoulKnockStyle(HitEffectModule module) {
        super(module, HitStyle.SOUL_KNOCK, 0.5f, new ColorSetting("soul.color", "Color", "Ghost color (gradient: feet to head).", -7347201));
        this.distance = this.setting(new SliderSetting("soul.distance", "Distance", "How far the ghost is knocked.", 0.4, 1.5, 0.8, 0.05).unit(" blocks"));
        this.motes = this.setting(new BooleanSetting("soul.motes", "Motes", "The ghost dissolves into small motes.", true));
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        PoseSnapshot pose = fx.hit.pose;
        if (!pose.valid) {
            return;
        }
        float p = fx.progress();
        Basis b = fx.basis;
        float slide = Easing.outCubic(Easing.clamp01(p / 0.75f));
        double d = this.distance.get() * (double)fx.size * (fx.crit ? 1.25 : 1.0) * (double)slide;
        float a = fx.alpha() * Easing.smoothstep(0.0f, 0.05f, p) * (1.0f - Easing.smoothstep(0.82f, 1.0f, p));
        if (a <= 0.003f) {
            return;
        }
        this.look.reset();
        this.look.color = this.color;
        this.look.alpha = a;
        this.look.fill = 0.8f;
        this.look.rim = 0.9f;
        this.look.inflate = 0.3f;
        this.look.rimWidth = 0.8f;
        Camera cam = Vfx.camera();
        double ex = f.rx(fx.ix()) - cam.posX;
        double ey = f.ry(fx.iy()) - cam.posY;
        double ez = f.rz(fx.iz()) - cam.posZ;
        this.look.pullDistance = Math.max(0.3, Math.sqrt(ex * ex + ey * ey + ez * ez) - 0.12);
        this.look.stretchX = b.fx;
        this.look.stretchY = b.fy;
        this.look.stretchZ = b.fz;
        this.look.stretch = 1.0f + 0.2f * (float)Math.sin(Math.PI * (double)Easing.clamp01(p / 0.7f));
        this.look.shiftX = b.fx * d;
        this.look.shiftY = b.fy * d;
        this.look.shiftZ = b.fz * d;
        this.look.dissolve = Easing.smoothstep(0.42f, 1.0f, p) * 1.15f - 0.05f;
        if (this.look.dissolve < 0.0f) {
            this.look.dissolve = -1.0f;
        }
        Silhouette.draw(pose, f.viewX, f.viewY, f.viewZ, this.look);
        double gx = f.rx(pose.x + this.look.shiftX);
        double gy = f.ry(pose.y + 1.1 + this.look.shiftY);
        double gz = f.rz(pose.z + this.look.shiftZ);
        double k = DepthPull.factor(gx, gy, gz, this.look.pullDistance);
        gx = cam.posX + (gx - cam.posX) * k;
        gy = cam.posY + (gy - cam.posY) * k;
        gz = cam.posZ + (gz - cam.posZ) * k;
        Vfx.sprite(Textures.GLOW, gx, gy, gz, 2.2 * (double)fx.size * k, 0.0f, SoulKnockStyle.alpha(this.color.getColor(0.6f), 0.2f * a));
        if (this.motes.get() && !fx.lod && this.look.dissolve > 0.0f && f.dt > 0.0f) {
            int spawn = Math.min(6, Math.round(f.dt * 90.0f * fx.density));
            for (int i = 0; i < spawn; ++i) {
                float r3;
                float r2;
                float r1 = (float)Math.random();
                float h = Silhouette.randomPointHeight(r1, r2 = (float)Math.random(), r3 = (float)Math.random());
                if (Math.abs(h - this.look.dissolve) > 0.18f) continue;
                Silhouette.randomPoint(r1, r2, r3, this.point);
                fx.particles.spawn(3, this.point[0], this.point[1], this.point[2], (float)(b.fx * 0.4 + (Math.random() - 0.5) * 0.3), 0.5f + (float)Math.random() * 0.5f, (float)(b.fz * 0.4 + (Math.random() - 0.5) * 0.3), fx.seconds(0.35f + (float)Math.random() * 0.25f), 0.05f * fx.size).end(0.01f).drag(1.5f).color(this.color, h).alpha(fx.opacity).flags(2).sway(0.0f, (float)Math.random());
            }
        }
    }
}


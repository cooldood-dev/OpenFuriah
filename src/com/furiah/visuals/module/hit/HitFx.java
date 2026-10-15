/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit;

import com.furiah.visuals.fx.Anchor;
import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.EffectInstance;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.look.KeepVisible;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.pass.PassItem;
import com.furiah.visuals.module.hit.HitContext;
import com.furiah.visuals.module.hit.HitStyleBase;

public final class HitFx
extends EffectInstance
implements PassItem {
    public final HitStyleBase style;
    public final HitContext hit;
    public final Basis basis = new Basis();
    public final FxParticles particles;
    public final float size;
    public final float opacity;
    public final float density;
    public final boolean crit;
    public final boolean preview;
    public float fade = 1.0f;
    public Object data;
    float cut = -1.0f;
    static final float CUT_SECONDS = 0.12f;
    FxFrame passFrame;
    public float light = 1.0f;
    public float night;
    public final KeepVisible keep = new KeepVisible();

    HitFx(HitStyleBase style, HitContext hit, Anchor anchor, float life, float timeScale, int seed, FxParticles particles, float size, float opacity, float density, boolean crit, boolean preview) {
        super(anchor, style.lifecycle(), life, timeScale, seed, hit.targetId);
        this.style = style;
        this.hit = hit;
        this.particles = particles;
        this.size = size;
        this.opacity = opacity;
        this.density = density;
        this.crit = crit;
        this.preview = preview;
        this.basis.set(hit.dirX, hit.dirY, hit.dirZ);
    }

    @Override
    public void start() {
        this.style.start(this);
    }

    @Override
    public void render(FxFrame f) {
        this.style.render(this, f);
    }

    @Override
    public void finished() {
        this.style.finish(this);
    }

    @Override
    public int passes() {
        return this.style.passes(this);
    }

    @Override
    public void drawPass(FxPass pass) {
        if (this.passFrame != null) {
            this.style.renderPass(this, this.passFrame, pass);
        }
    }

    @Override
    public double passDistanceSq() {
        return this.passFrame == null ? 0.0 : this.passFrame.distanceSqToEye(this.cx(), this.cy(), this.cz());
    }

    @Override
    public void passFailed() {
        this.age = this.life;
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        if (this.cut >= 0.0f) {
            this.cut += dt;
            if (this.cut >= 0.12f) {
                this.age = this.life;
            }
        }
    }

    public double ix() {
        return this.anchor.x;
    }

    public double iy() {
        return this.anchor.y;
    }

    public double iz() {
        return this.anchor.z;
    }

    public double cx() {
        return this.anchor.feetX();
    }

    public double cy() {
        return this.anchor.feetY() + (double)this.hit.height * 0.5;
    }

    public double cz() {
        return this.anchor.feetZ();
    }

    public float alpha() {
        float a = this.opacity * this.fade;
        return this.cut < 0.0f ? a : a * Math.max(0.0f, 1.0f - this.cut / 0.12f);
    }

    public int count(float base, boolean critDoubles) {
        float n = base * this.density * (critDoubles && this.crit ? 2.0f : 1.0f);
        return Math.max(1, Math.round(n));
    }

    public float seconds(float base) {
        return base * this.timeScale;
    }
}


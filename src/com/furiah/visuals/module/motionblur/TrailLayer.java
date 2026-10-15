/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 */
package com.furiah.visuals.module.motionblur;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.GlTarget;
import com.furiah.visuals.render.post.PostFrame;
import com.furiah.visuals.render.post.PostProgram;
import net.minecraft.client.renderer.GlStateManager;

final class TrailLayer {
    private static final String BLEND = "motionblur/trail_blend.fsh";
    private static final String OUT = "motionblur/trail_out.fsh";
    private static final int RGBA16F = 34842;
    private PostProgram blend;
    private PostProgram out;
    private int uBlendSize;
    private int uParams;
    private int uStep;
    private int uOutSize;
    private int uLinear;
    private GlTarget a;
    private GlTarget b;
    private int sizeVersion = -1;
    private boolean high;
    private boolean storedLinear;
    private boolean empty = true;
    private boolean highRefused;
    private boolean triedHigh;

    TrailLayer() {
    }

    void run(PostFrame frame, float keep, boolean phosphor, boolean naturalLight, boolean wantHigh, boolean hold) {
        boolean linear;
        this.prepare(frame, wantHigh);
        boolean bl = linear = naturalLight && this.high;
        if (linear != this.storedLinear) {
            this.storedLinear = linear;
            this.empty = true;
        }
        if (this.empty) {
            hold = false;
        }
        if (!hold) {
            int scene = frame.scene();
            this.b.bind();
            this.blend.use();
            PostProgram.set(this.uBlendSize, frame.width(), frame.height());
            PostProgram.set(this.uParams, this.empty ? 0.0f : keep, phosphor ? 1.0f : 0.0f, linear ? 1.0f : 0.0f, this.empty ? 1.0f : 0.0f);
            PostProgram.set(this.uStep, this.high ? 0.0f : 0.003921569f, this.high ? 9.765625E-4f : 0.0f);
            PostFrame.bind(1, this.a.texture);
            PostFrame.bind(0, scene);
            PostFrame.quad();
            GlTarget t = this.a;
            this.a = this.b;
            this.b = t;
            this.empty = false;
        }
        frame.bindTarget();
        GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)false);
        this.out.use();
        PostProgram.set(this.uOutSize, frame.width(), frame.height());
        PostProgram.set(this.uLinear, linear ? 1.0f : 0.0f);
        PostFrame.bind(0, this.a.texture);
        PostFrame.quad();
        GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)true);
    }

    private void prepare(PostFrame frame, boolean wantHigh) {
        boolean wantNow;
        if (this.blend == null) {
            this.blend = PostProgram.linkFile("motion blur trail", BLEND, "uCur", "uHist");
            this.uBlendSize = this.blend.uniform("uSize");
            this.uParams = this.blend.uniform("uParams");
            this.uStep = this.blend.uniform("uStep");
            this.out = PostProgram.linkFile("motion blur output", OUT, "uHist");
            this.uOutSize = this.out.uniform("uSize");
            this.uLinear = this.out.uniform("uLinear");
        }
        boolean bl = wantNow = wantHigh && !this.highRefused;
        if (this.a != null && (frame.sizeVersion() != this.sizeVersion || wantNow != this.high)) {
            this.deleteTargets();
        }
        if (this.a == null) {
            this.sizeVersion = frame.sizeVersion();
            this.high = false;
            if (wantNow) {
                this.a = TrailLayer.target(frame, true);
                GlTarget glTarget = this.b = this.a == null ? null : TrailLayer.target(frame, true);
                if (this.a == null || this.b == null) {
                    GlTarget.delete(this.a);
                    GlTarget.delete(this.b);
                    this.a = null;
                    this.b = null;
                    this.highRefused = true;
                    FuriahsVisuals.LOG.info("Motion Blur: high-precision (16-bit float) history refused by the driver; Standard is used");
                } else {
                    this.high = true;
                }
                this.triedHigh = true;
            }
            if (this.a == null) {
                this.a = TrailLayer.target(frame, false);
                GlTarget glTarget = this.b = this.a == null ? null : TrailLayer.target(frame, false);
                if (this.a == null || this.b == null) {
                    GlTarget.delete(this.a);
                    GlTarget.delete(this.b);
                    this.a = null;
                    this.b = null;
                    throw new IllegalStateException("the history framebuffer is incomplete");
                }
            }
            this.empty = true;
        }
    }

    private static GlTarget target(PostFrame frame, boolean high) {
        if (high && !PostFrame.floatTextures()) {
            return null;
        }
        return GlTarget.create(frame.width(), frame.height(), high ? 34842 : 32856, 6408, false, false);
    }

    void reset() {
        this.empty = true;
    }

    boolean high() {
        return this.high;
    }

    boolean highRefused() {
        return this.highRefused && this.triedHigh;
    }

    private void deleteTargets() {
        GlTarget.delete(this.a);
        GlTarget.delete(this.b);
        this.a = null;
        this.b = null;
        this.empty = true;
    }

    void release() {
        this.deleteTargets();
    }

    boolean allocated() {
        return this.a != null;
    }
}


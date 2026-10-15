/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails;

import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.pass.FxPasses;
import com.furiah.visuals.fx.pass.PassItem;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TrailPreview {
    private final TrailsModule module;
    private final Path path;
    private final float size;
    private final double startAt;
    public final PlayerTrail trail;
    public final TrailFrame frame = new TrailFrame();
    public Move move = Move.WALK;
    private double clock;
    private double t;
    private float speed;
    private double jumpStart = -1.0;
    private double nextJump = 0.6;
    private long updates;
    public double x;
    public double y;
    public double z;
    public float bodyYaw;
    public float limbSwing;
    public float limbAmount;
    public boolean sneaking;
    private final List<PreviewItem> items = new ArrayList<PreviewItem>();
    private PreviewItem[] itemPool = new PreviewItem[0];

    public TrailPreview(TrailsModule module, Path path, float size) {
        this(module, path, size, false, 0.0);
    }

    TrailPreview(TrailsModule module, Path path, float size, boolean other, double startAt) {
        this.module = module;
        this.path = path;
        this.size = size;
        this.startAt = startAt;
        this.trail = new PlayerTrail(other ? -2 : -1, !other);
        this.frame.preview = true;
        this.frame.fog = false;
        this.frame.pieceCapacity = 160;
        this.t = startAt;
        this.place();
    }

    public void restart() {
        this.trail.reset();
        this.frame.clearPieces(null);
        this.clock = 0.0;
        this.t = this.startAt;
        this.speed = 0.0f;
        this.jumpStart = -1.0;
        this.nextJump = 0.6;
        this.place();
    }

    public double clock() {
        return this.clock;
    }

    public float pathSize() {
        return this.size;
    }

    public boolean figureEight() {
        return this.path == Path.FIGURE_EIGHT;
    }

    public void step(float dt, TrailStyleBase[] styles, int count) {
        if (dt <= 0.0f) {
            return;
        }
        dt = Math.min(dt, 0.1f);
        this.clock += (double)dt;
        float target = this.move.speed;
        float rate = 14.0f * dt;
        this.speed += Math.max(-rate, Math.min(rate, target - this.speed));
        double ds = this.speed * dt;
        this.advancePath(ds);
        double jy = 0.0;
        if (this.move == Move.JUMP && this.speed > 1.0f && this.jumpStart < 0.0 && this.clock >= this.nextJump) {
            this.jumpStart = this.clock;
        }
        if (this.jumpStart >= 0.0) {
            double u = (this.clock - this.jumpStart) / 0.6;
            if (u >= 1.0) {
                this.jumpStart = -1.0;
                this.nextJump = this.clock + 0.4;
            } else {
                jy = 5.0 * u * (1.0 - u);
            }
        }
        double oldX = this.x;
        double oldY = this.y;
        double oldZ = this.z;
        this.place();
        this.y = jy;
        this.sneaking = this.move == Move.SNEAK;
        float amount = Math.min(1.0f, 4.0f * this.speed / 20.0f);
        this.limbAmount += (amount - this.limbAmount) * Math.min(1.0f, dt * 8.0f);
        this.limbSwing += this.limbAmount * dt * 20.0f;
        PlayerTrail p = this.trail;
        p.pose.x = this.x;
        p.pose.y = this.y;
        p.pose.z = this.z;
        p.pose.bodyYaw = this.bodyYaw;
        p.pose.sneaking = this.sneaking;
        p.pose.riding = false;
        p.pose.other = false;
        p.pose.limbSwing = this.limbSwing;
        p.pose.limbAmount = this.limbAmount;
        p.pose.swing = 0.0f;
        p.pose.pitch = 0.0f;
        p.pose.age = (float)(this.clock * 20.0);
        p.pose.held = 0;
        double dx = this.x - oldX;
        double dy = this.y - oldY;
        double dz = this.z - oldZ;
        double perTick = Math.sqrt(dx * dx + dy * dy + dz * dz) / (double)dt * 0.05;
        int state = (this.jumpStart >= 0.0 ? 0 : 1) | (this.move == Move.SPRINT ? 2 : 0) | (this.sneaking ? 4 : 0);
        this.module.advance(p, true, perTick, false, state, this.clock, dt, styles, count, ++this.updates);
        this.frame.dt = dt;
        this.frame.now = this.clock;
        for (int k = 0; k < count; ++k) {
            styles[k].update(this.frame);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(TrailStyleBase[] styles, int count, float viewportHeight, double projectionScaleY) {
        TrailFrame f = this.frame;
        RenderState.begin();
        try {
            int k;
            f.cam.captureModelView();
            Vfx.setCamera(f.cam);
            f.viewZ = 0.0;
            f.viewY = 0.0;
            f.viewX = 0.0;
            f.eyeX = f.cam.posX;
            f.eyeY = f.cam.posY;
            f.eyeZ = f.cam.posZ;
            f.colorTime = ColorSetting.clock();
            f.nearOuter = 0.0f;
            f.pixelsPerBlock = (float)((double)viewportHeight * projectionScaleY * 0.5);
            int passStyles = 0;
            for (k = 0; k < count; ++k) {
                if (styles[k].passes() != 0) {
                    ++passStyles;
                    continue;
                }
                this.module.draw(f, this.trail, styles[k], this.clock, 1.0f);
                styles[k].renderPieces(f);
                RenderState.additive();
            }
            if (passStyles > 0) {
                this.items.clear();
                for (k = 0; k < count; ++k) {
                    if (styles[k].passes() == 0) continue;
                    this.items.add(this.item(this.items.size(), styles[k], this.trail));
                    this.items.add(this.item(this.items.size(), styles[k], null));
                }
                FxPasses.drawNow(this.items);
            }
        }
        finally {
            RenderState.end();
        }
    }

    private PreviewItem item(int i, TrailStyleBase style, PlayerTrail of) {
        if (i >= this.itemPool.length) {
            this.itemPool = Arrays.copyOf(this.itemPool, i + 4);
        }
        if (this.itemPool[i] == null) {
            this.itemPool[i] = new PreviewItem();
        }
        PreviewItem it = this.itemPool[i];
        it.style = style;
        it.trail = of;
        return it;
    }

    private void advancePath(double ds) {
        if (this.path == Path.LOOP) {
            this.t += ds / (double)this.size;
            return;
        }
        double sub = ds / 4.0;
        for (int i = 0; i < 4; ++i) {
            double vx = (double)this.size * Math.cos(this.t);
            double vz = (double)this.size * Math.cos(2.0 * this.t);
            this.t += sub / Math.max(0.2, Math.sqrt(vx * vx + vz * vz));
        }
    }

    private void place() {
        double tz;
        double tx;
        if (this.path == Path.LOOP) {
            this.x = (double)this.size * Math.sin(this.t);
            this.z = (double)this.size * Math.cos(this.t);
            tx = Math.cos(this.t);
            tz = -Math.sin(this.t);
        } else {
            this.x = (double)this.size * Math.sin(this.t);
            this.z = (double)this.size * Math.sin(this.t) * Math.cos(this.t);
            tx = Math.cos(this.t);
            tz = Math.cos(2.0 * this.t);
        }
        this.bodyYaw = (float)Math.toDegrees(Math.atan2(-tx, tz));
    }

    private final class PreviewItem
    implements PassItem {
        TrailStyleBase style;
        PlayerTrail trail;

        private PreviewItem() {
        }

        @Override
        public int passes() {
            return this.style.passes();
        }

        @Override
        public void drawPass(FxPass pass) {
            TrailPreview.this.module.drawInPass(TrailPreview.this.frame, this.trail, this.style, TrailPreview.this.clock, pass);
        }

        @Override
        public double passDistanceSq() {
            return 0.0;
        }
    }

    public static enum Move {
        WALK(4.3f),
        SPRINT(5.6f),
        JUMP(4.3f),
        SNEAK(1.3f),
        STOP(0.0f);

        final float speed;

        private Move(float speed) {
            this.speed = speed;
        }
    }

    public static enum Path {
        LOOP,
        FIGURE_EIGHT;

    }
}


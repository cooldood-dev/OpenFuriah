/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.FxParticles;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.List;

public final class EmbersStyle
extends TrailStyleBase {
    public final ModeSetting<Variant> variant;
    public final SliderSetting gravity;
    public final SliderSetting flicker;
    public final BooleanSetting bounce;
    private final Rng rng = new Rng();
    private int bursts;

    public EmbersStyle(TrailsModule module) {
        super(module, TrailStyle.EMBERS, EmbersStyle.spec().color("Embers", -30147).size(0.02, 0.3, 0.12, 0.01).length(1.0).anchor(TrailAnchor.FEET, false).animated().windy());
        this.variant = this.setting(new ModeSetting<Variant>("embers.variant", "Variant", "Sparks, embers or flames.", Variant.class, Variant.SPARKS));
        this.gravity = this.setting(new SliderSetting("embers.gravity", "Gravity or Rise", "How fast sparks fall, or (Embers, Flames) how fast they rise.", 0.0, 200.0, 100.0, 5.0).unit("%"));
        this.bounce = this.setting(new BooleanSetting("embers.bounce", "Bounce", "Sparks bounce once on the ground.", true));
        this.flicker = this.setting(new SliderSetting("embers.flicker", "Flicker", "How much they flicker.", 0.0, 100.0, 50.0, 1.0).unit("%"));
    }

    @Override
    protected void addLookTargets(List<SliderSetting> out) {
        out.add(this.flicker);
    }

    @Override
    protected TrailStyleBase.Store newStore() {
        return new Wisps();
    }

    public int burstsForTest() {
        return this.bursts;
    }

    @Override
    protected void drawStore(TrailFrame f, TrailStyleBase.Store store) {
        Wisps ws = (Wisps)store;
        Textures.ensureTrailsLoaded();
        int i = 0;
        while (i < ws.n) {
            double dx = ws.x[i] - f.eyeX;
            double dy = ws.y[i] - f.eyeY;
            double dz = ws.z[i] - f.eyeZ;
            ws.dist[i] = dx * dx + dy * dy + dz * dz;
            for (int j = i; j > 0 && ws.dist[ws.order[j - 1]] < ws.dist[i]; --j) {
                ws.order[j] = ws.order[j - 1];
            }
            ws.order[j] = i++;
        }
        float glowAmount = this.glow.getFloat() / 100.0f;
        float flick = this.flicker.getFloat() / 100.0f;
        float rate = 14.0f * this.animSpeed.getFloat() / 100.0f;
        for (int pass = 0; pass < 2; ++pass) {
            if (pass == 0) {
                RenderState.translucent(false);
            } else {
                RenderState.additive();
            }
            for (int o = 0; o < ws.n; ++o) {
                int i2 = ws.order[o];
                float age = ws.clock - ws.born[i2];
                float u = Math.min(1.0f, age / Math.max(0.05f, ws.life[i2]));
                double wx = ws.x[i2];
                double wy = ws.y[i2];
                double wz = ws.z[i2];
                float a = ws.alpha[i2] * Easing.smoothstep(0.0f, 0.12f, u) * (1.0f - Easing.smoothstep(0.35f, 1.0f, u)) * (1.0f - flick * 0.35f * (0.5f + 0.5f * (float)Math.sin(age * 23.0f + ws.phase[i2] * 40.0f))) * f.nearFade(wx, wy, wz) * f.fog(wx, wy, wz);
                if (a <= 0.004f) continue;
                float h = ws.size[i2] * (1.0f - 0.55f * u);
                float half = h * 0.5f;
                int frame = (int)(age * rate + ws.phase[i2] * 4.0f) % 4;
                float u0 = (float)frame / 4.0f;
                float u1 = (float)(frame + 1) / 4.0f;
                int c = EmbersStyle.lit(ws.tint[i2] != 0 ? ws.tint[i2] : this.colorAt(ws.spot[i2], u, ws.speed[i2], f.colorTime, 0.0f), f, wx, wy, wz);
                double x = wx - f.viewX;
                double y = wy - f.viewY + (double)half * 0.9;
                double z = wz - f.viewZ;
                if (pass == 0) {
                    Vfx.sprite(Textures.FLAME, x, y, z, (double)half * 0.8, half, ws.lean[i2], u0, 0.0f, u1, 1.0f, ColorUtil.mulAlpha(c, a * 0.65f));
                    continue;
                }
                Vfx.sprite(Textures.FLAME, x, y, z, (double)half * 0.8, half, ws.lean[i2], u0, 0.0f, u1, 1.0f, ColorUtil.mulAlpha(c, a * (0.35f + 0.4f * glowAmount)));
                Vfx.sprite(Textures.FLAME, x, y - (double)half * 0.25, z, (double)half * 0.45, (double)half * 0.6, ws.lean[i2], u0, 0.0f, u1, 1.0f, ColorUtil.mulAlpha(ColorUtil.core(c), a * 0.6f));
            }
        }
        RenderState.additive();
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        int due;
        if (p.ghost) {
            return;
        }
        Variant v = this.variant.get();
        PlayerTrail.StyleState st = p.style;
        int extra = 0;
        if (v == Variant.SPARKS && f.dt > 0.0f) {
            float yaw = p.pose.bodyYaw;
            float last = (float)st.vars[2];
            float turn = Math.abs(((yaw - last) % 360.0f + 540.0f) % 360.0f - 180.0f) / f.dt;
            if (st.vars[3] != 0.0 && turn > 240.0f && p.growing) {
                extra += 2;
            }
            if (p.growing) {
                st.vars[0] = 0.0;
                st.vars[1] = Math.max((double)p.speed, st.vars[1] - 2.0 * (double)f.dt);
            } else if (st.vars[0] == 0.0) {
                st.vars[0] = 1.0;
                if (st.vars[3] != 0.0 && st.vars[1] > 4.8) {
                    extra += 10;
                    ++this.bursts;
                }
                st.vars[1] = 0.0;
            }
            st.vars[2] = yaw;
            st.vars[3] = 1.0;
        }
        if ((due = this.piecesDue(p, v == Variant.FLAMES ? 5.0 : (v == Variant.EMBERS ? 4.0 : 6.0), 14) + extra) == 0) {
            return;
        }
        double yawR = Math.toRadians(p.pose.bodyYaw);
        float fx = (float)(-Math.sin(yawR));
        float fz = (float)Math.cos(yawR);
        float[] w = this.wind(f, p.headX, p.headY, p.headZ);
        float windX = w[0];
        float windY = w[1];
        float windZ = w[2];
        float g = this.gravity.getFloat() / 100.0f;
        float sz = this.size.getFloat() * (float)Math.sqrt(Math.max(0.25f, 1.0f + this.speedBoost(p.speed))) * p.widthScale;
        float life = this.lengthNow(p.speed);
        float op = this.opacity.getFloat() / 100.0f * p.alpha;
        boolean twinkle = this.flicker.getFloat() >= 25.0f;
        FxParticles pool = f.pieces(this.type);
        block4: for (int i = 0; i < due; ++i) {
            if (this.module.piecesFull(f)) {
                return;
            }
            this.rng.seed((int)(f.now * 4099.0) + i * 131 + p.entityId * 7);
            double x = p.headX - (double)fx * 0.15 + (double)this.rng.signed() * 0.18;
            double y = p.headY + (double)this.rng.next() * 0.06;
            double z = p.headZ - (double)fz * 0.15 + (double)this.rng.signed() * 0.18;
            if (f.nearFade(x, y, z) < 0.4f) continue;
            float side = this.rng.signed();
            switch (v) {
                case EMBERS: {
                    pool.spawn(7, x, y, z, windX + this.rng.signed() * 0.35f, (0.4f + this.rng.next() * 0.8f) * g + windY, windZ + this.rng.signed() * 0.35f, life * (0.8f + this.rng.next() * 0.8f), sz * (0.6f + this.rng.next() * 0.6f)).gravity(-0.5f * g).drag(0.7f).alpha(op).sway(0.0f, this.rng.next() * 10.0f).flags(twinkle ? 2 : 0);
                    this.colorPiece(pool, this.rng.next(), 0.0f, p.speed);
                    continue block4;
                }
                case FLAMES: {
                    Wisps ws = (Wisps)this.store(f);
                    int k = ws.add();
                    ws.x[k] = x;
                    ws.y[k] = p.pose.y + 0.02;
                    ws.z[k] = z;
                    ws.vx[k] = windX * 0.6f + this.rng.signed() * 0.12f;
                    ws.vz[k] = windZ * 0.6f + this.rng.signed() * 0.12f;
                    ws.vy[k] = 0.2f * g;
                    ws.rise[k] = (0.7f + this.rng.next() * 0.6f) * g + windY;
                    ws.born[k] = ws.clock;
                    ws.life[k] = Math.min(0.95f, life * (0.45f + this.rng.next() * 0.3f));
                    ws.size[k] = sz * (4.5f + this.rng.next() * 2.0f);
                    ws.alpha[k] = op;
                    ws.spot[k] = this.rng.next();
                    ws.speed[k] = p.speed;
                    ws.phase[k] = this.rng.next();
                    ws.lean[k] = this.rng.signed() * 0.18f;
                    ws.tint[k] = this.tint;
                    if (!(this.rng.next() < 0.25f)) continue block4;
                    pool.spawn(7, x, y + 0.1, z, windX + this.rng.signed() * 0.4f, (1.0f + this.rng.next()) * g + windY, windZ + this.rng.signed() * 0.4f, life * (0.8f + this.rng.next() * 0.5f), sz * 0.6f).gravity(-0.6f * g).drag(0.8f).alpha(op).sway(0.0f, this.rng.next() * 10.0f).flags(2);
                    this.colorPiece(pool, this.rng.next(), 0.0f, p.speed);
                    continue block4;
                }
                default: {
                    float back = 1.5f + this.rng.next() * 2.2f;
                    float up = 1.4f + this.rng.next() * 1.8f;
                    float vx = -fx * back + -fz * side * 1.3f;
                    float vz = -fz * back + fx * side * 1.3f;
                    pool.spawn(2, x, p.pose.y + 0.05, z, vx, up, vz, Math.min(1.2f, life * (0.35f + this.rng.next() * 0.35f)), sz * (0.5f + this.rng.next() * 0.6f)).gravity(13.0f * g).drag(0.4f).ground(p.pose.y, this.bounce.get() ? 1 : 0, 0.35f).alpha(op).hot(0.8f).sway(0.0f, this.rng.next() * 10.0f).flags(twinkle ? 2 : 0);
                    float spot = this.rng.next();
                    if (this.colorAlong.get() == TrailStyleBase.ColorAlong.BY_SPEED || this.tint != 0) {
                        this.colorPiece(pool, spot, 0.0f, p.speed);
                        continue block4;
                    }
                    pool.color(this.color, spot);
                    continue block4;
                }
            }
        }
    }

    static final class Wisps
    implements TrailStyleBase.Store {
        static final int CAP = 160;
        final double[] x = new double[160];
        final double[] y = new double[160];
        final double[] z = new double[160];
        final float[] vx = new float[160];
        final float[] vy = new float[160];
        final float[] vz = new float[160];
        final float[] rise = new float[160];
        final float[] born = new float[160];
        final float[] life = new float[160];
        final float[] size = new float[160];
        final float[] alpha = new float[160];
        final float[] spot = new float[160];
        final float[] speed = new float[160];
        final float[] phase = new float[160];
        final float[] lean = new float[160];
        final int[] order = new int[160];
        final int[] tint = new int[160];
        final double[] dist = new double[160];
        int n;
        int oldest;
        float clock;

        Wisps() {
        }

        int add() {
            if (this.n < 160) {
                return this.n++;
            }
            int i = this.oldest;
            this.oldest = (this.oldest + 1) % 160;
            return i;
        }

        @Override
        public void update(float dt) {
            this.clock += dt;
            if (dt <= 0.0f) {
                return;
            }
            float damp = (float)Math.exp(-2.0 * (double)dt);
            float toRise = (float)Math.exp(-4.0 * (double)dt);
            int w = 0;
            for (int i = 0; i < this.n; ++i) {
                if (this.clock - this.born[i] >= this.life[i]) continue;
                int n = i;
                this.vx[n] = this.vx[n] * damp;
                int n2 = i;
                this.vz[n2] = this.vz[n2] * damp;
                this.vy[i] = this.rise[i] + (this.vy[i] - this.rise[i]) * toRise;
                int n3 = i;
                this.x[n3] = this.x[n3] + (double)(this.vx[i] * dt);
                int n4 = i;
                this.y[n4] = this.y[n4] + (double)(this.vy[i] * dt);
                int n5 = i;
                this.z[n5] = this.z[n5] + (double)(this.vz[i] * dt);
                if (w != i) {
                    this.copy(i, w);
                }
                ++w;
            }
            this.n = w;
            this.oldest = 0;
        }

        private void copy(int a, int b) {
            this.x[b] = this.x[a];
            this.y[b] = this.y[a];
            this.z[b] = this.z[a];
            this.vx[b] = this.vx[a];
            this.vy[b] = this.vy[a];
            this.vz[b] = this.vz[a];
            this.rise[b] = this.rise[a];
            this.born[b] = this.born[a];
            this.life[b] = this.life[a];
            this.size[b] = this.size[a];
            this.alpha[b] = this.alpha[a];
            this.spot[b] = this.spot[a];
            this.speed[b] = this.speed[a];
            this.phase[b] = this.phase[a];
            this.lean[b] = this.lean[a];
            this.tint[b] = this.tint[a];
        }

        @Override
        public int size() {
            return this.n;
        }

        @Override
        public void clear() {
            this.n = 0;
            this.oldest = 0;
        }
    }

    public static enum Variant implements Displayable
    {
        SPARKS("Sparks", "Fast sparks scraped off behind your feet, bouncing once"),
        EMBERS("Embers", "Glowing specks floating up, flickering and cooling"),
        FLAMES("Flames", "Soft flame wisps licking up from the path");

        private final String name;
        private final String description;

        private Variant(String name, String description) {
            this.name = name;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.name;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}


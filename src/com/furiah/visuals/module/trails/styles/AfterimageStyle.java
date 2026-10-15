/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.module.trails.styles;

import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.fx.trail.TrailPose;
import com.furiah.visuals.module.misc.MiscHooks;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailFrame;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.PoseSnapshot;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Silhouette;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public final class AfterimageStyle
extends TrailStyleBase {
    public final SliderSetting spacing;
    public final SliderSetting maxGhosts;
    public final BooleanSetting onlySprinting;
    public final BooleanSetting drift;
    public final ModeSetting<Mode> mode;
    private final Silhouette.Look look = new Silhouette.Look();
    private float fillMillis;
    private float rimMillis;

    public AfterimageStyle(TrailsModule module) {
        super(module, TrailStyle.AFTERIMAGE, AfterimageStyle.spec().color("Ghost", -7362305).size(0.8, 1.2, 1.0, 0.05).sizeUnit("x").length(0.6).anchor(TrailAnchor.WAIST, true).along(TrailStyleBase.ColorAlong.HEAD_TO_TAIL));
        this.mode = this.setting(new ModeSetting<Mode>("afterimage.mode", "Mode", "How the ghosts look.", Mode.class, Mode.SOLID));
        this.spacing = this.setting(new SliderSetting("afterimage.spacing", "Spacing", "How far apart the ghosts are left.", 0.4, 3.0, 1.0, 0.1).unit(" blocks"));
        this.maxGhosts = this.setting(new SliderSetting("afterimage.max", "Max Ghosts per Player", "The most ghosts one player leaves at once.", 1.0, 8.0, 4.0, 1.0));
        this.onlySprinting = this.setting(new BooleanSetting("afterimage.sprintOnly", "Only While Sprinting", "Ghosts only while sprinting.", true));
        this.drift = this.setting(new BooleanSetting("afterimage.drift", "Drift", "Ghosts drift a little up and back as they fade.", false));
    }

    @Override
    protected TrailStyleBase.Store newStore() {
        return new Ghosts();
    }

    @Override
    public boolean sprintOnly() {
        return this.onlySprinting.get();
    }

    @Override
    public void render(PlayerTrail p, TrailFrame f) {
        if (p.ghost || p.reduced || this.onlySprinting.get() && (p.state & 2) == 0) {
            return;
        }
        int due = this.piecesDue(p, 1.0 / (double)this.spacing.getFloat(), 1);
        if (due == 0 || this.module.piecesFull(f)) {
            return;
        }
        Ghosts g = (Ghosts)this.store(f);
        int i = g.slot(p.entityId, this.maxGhosts.getInt());
        PoseSnapshot pose = g.pose[i];
        if (p.entity != null) {
            pose.capture((EntityLivingBase)p.entity, f.partialTicks);
        } else {
            AfterimageStyle.fromPose(p.pose, p.slim, pose);
        }
        pose.scale *= this.size.getFloat();
        g.born[i] = g.clock;
        g.life[i] = this.lengthNow(p.speed);
        g.alpha[i] = p.alpha;
        g.speed[i] = p.speed;
        double yaw = Math.toRadians(p.pose.bodyYaw);
        g.fx[i] = (float)(-Math.sin(yaw));
        g.fz[i] = (float)Math.cos(yaw);
        g.owner[i] = p.entityId;
        g.seed[i] = (int)(f.now * 1000.0) + p.entityId * 31;
        g.armored[i] = AfterimageStyle.wearsArmor(p);
        g.self[i] = p.self;
        g.tint[i] = this.tint;
        g.live[i] = true;
    }

    public String passMillisForTest() {
        return String.format(Locale.ROOT, "fills %.3f ms, rims %.3f ms", Float.valueOf(this.fillMillis), Float.valueOf(this.rimMillis));
    }

    public String ghostsForTest(TrailFrame f, int owner) {
        Ghosts g = (Ghosts)f.store(this.type);
        if (g == null) {
            return "no ghosts";
        }
        int all = 0;
        int mine = 0;
        int armored = 0;
        for (int i = 0; i < 24; ++i) {
            if (!g.live[i]) continue;
            ++all;
            if (g.owner[i] != owner) continue;
            ++mine;
            armored += g.armored[i] ? 1 : 0;
        }
        return all + " ghosts, " + mine + " of them yours, " + armored + " of those shaped over armor";
    }

    private static boolean wearsArmor(PlayerTrail p) {
        if (p.entity == null) {
            return false;
        }
        for (int slot = 0; slot < 4; ++slot) {
            ItemStack s = p.entity.func_82169_q(slot);
            if (s == null || MiscHooks.hideArmor((EntityLivingBase)p.entity, slot + 1)) continue;
            return true;
        }
        return false;
    }

    private static void fromPose(TrailPose t, boolean slim, PoseSnapshot out) {
        out.mannequin(t.age, slim, t.y);
        out.x = t.x;
        out.z = t.z;
        out.bodyYaw = t.bodyYaw;
        out.limbSwing = t.limbSwing;
        out.limbSwingAmount = t.limbAmount;
        out.swingProgress = t.swing;
        out.sneaking = t.sneaking;
        out.heldItemRight = t.held;
    }

    @Override
    protected void drawStore(TrailFrame f, TrailStyleBase.Store store) {
        Ghosts g = (Ghosts)store;
        Textures.ensureLoaded();
        int n = 0;
        for (int i = 0; i < 24; ++i) {
            if (!g.live[i]) continue;
            PoseSnapshot ps = g.pose[i];
            double dx = ps.x - f.eyeX;
            double dy = ps.y + 0.9 - f.eyeY;
            double dz = ps.z - f.eyeZ;
            g.dist[i] = dx * dx + dy * dy + dz * dz;
            for (int j = n++; j > 0 && g.dist[g.order[j - 1]] < g.dist[i]; --j) {
                g.order[j] = g.order[j - 1];
            }
            g.order[j] = i;
        }
        Mode m = this.mode.get();
        float glowAmount = this.glow.getFloat() / 100.0f;
        Camera cam = Vfx.camera();
        long t0 = System.nanoTime();
        if (m != Mode.OUTLINE) {
            if (m == Mode.HOLOGRAM) {
                RenderState.additive();
            } else {
                RenderState.translucent(false);
            }
            for (int o = 0; o < n; ++o) {
                int i = g.order[o];
                if (!this.prepare(g, i, f, m, cam, 0)) continue;
                Silhouette.drawPass(g.pose[i], f.viewX, f.viewY, f.viewZ, this.look, 1);
            }
        }
        RenderState.additive();
        long t1 = System.nanoTime();
        for (int o = 0; o < n; ++o) {
            int i = g.order[o];
            for (int copy = 0; copy < (m == Mode.GLITCH ? 3 : 1); ++copy) {
                if (!this.prepare(g, i, f, m, cam, copy)) continue;
                Silhouette.drawPass(g.pose[i], f.viewX, f.viewY, f.viewZ, this.look, 2);
            }
        }
        Vfx.flush();
        long t2 = System.nanoTime();
        this.fillMillis += ((float)(t1 - t0) / 1000000.0f - this.fillMillis) * 0.05f;
        this.rimMillis += ((float)(t2 - t1) / 1000000.0f - this.rimMillis) * 0.05f;
        if (m == Mode.HOLOGRAM || m == Mode.GLITCH) {
            for (int o = 0; o < n; ++o) {
                int i = g.order[o];
                if (!this.prepare(g, i, f, m, cam, 0)) continue;
                if (m == Mode.HOLOGRAM) {
                    this.scanLines(f, cam, g.pose[i], this.look, this.look.alpha, this.look.color != null ? 0 : this.look.staticColor, g.seed[i], glowAmount);
                    continue;
                }
                this.glitchBars(f, cam, g.pose[i], this.look, this.look.alpha, this.look.color != null ? 0 : this.look.staticColor, g.seed[i], (int)Math.floor(f.now * 14.0));
            }
        }
        RenderState.additive();
    }

    private boolean prepare(Ghosts g, int i, TrailFrame f, Mode m, Camera cam, int copy) {
        int whole;
        boolean up;
        PoseSnapshot ps = g.pose[i];
        float age = g.clock - g.born[i];
        float u = Math.min(1.0f, age / Math.max(0.05f, g.life[i]));
        float a = this.opacity.getFloat() / 100.0f * g.alpha[i] * Easing.smoothstep(0.0f, 0.1f, age) * this.fade(u) * f.fog(ps.x, ps.y + 0.9, ps.z);
        if (a <= 0.004f) {
            return false;
        }
        boolean bl = up = this.colorAlong.get() == TrailStyleBase.ColorAlong.HEAD_TO_TAIL && g.tint[i] == 0 && !f.lit;
        int n = g.tint[i] != 0 ? g.tint[i] : (whole = up ? 0 : this.colorAt(0.0f, u, g.speed[i], f.colorTime, 0.0f));
        if (f.lit) {
            whole = AfterimageStyle.lit(whole, f, ps.x, ps.y + 1.0, ps.z);
        }
        this.look.reset();
        this.look.color = up ? this.color : null;
        this.look.staticColor = whole;
        this.look.levels = up ? 2 : 1;
        this.look.inflate = g.armored[i] ? 1.1f : 0.35f;
        this.look.rimWidth = 0.9f;
        this.look.nearInner = f.nearInner;
        this.look.nearOuter = f.nearOuter * 1.4f;
        if (this.drift.get()) {
            this.look.shiftX = (double)(-g.fx[i]) * 0.35 * (double)u;
            this.look.shiftY = 0.25 * (double)u;
            this.look.shiftZ = (double)(-g.fz[i]) * 0.35 * (double)u;
        }
        switch (m) {
            case OUTLINE: {
                this.look.fill = 0.0f;
                this.look.rim = 1.2f;
                this.look.alpha = a;
                break;
            }
            case HOLOGRAM: {
                this.look.fill = 0.32f;
                this.look.rim = 0.85f;
                this.look.alpha = a * (0.72f + 0.28f * (float)Math.sin(f.now * 41.0 + (double)g.seed[i]));
                break;
            }
            case GLITCH: {
                int slot = (int)Math.floor(f.now * 14.0);
                float jump = Rng.hash(slot, g.seed[i]) > 0.7f ? (Rng.hash(slot + 7, g.seed[i]) * 2.0f - 1.0f) * 0.12f : 0.0f;
                double split = 0.05 + 0.04 * (double)Rng.hash(slot + 3, g.seed[i]);
                this.look.fill = 0.4f;
                this.look.rim = 0.9f;
                this.look.alpha = a;
                double shift = jump;
                if (copy > 0) {
                    this.look.fill = 0.0f;
                    this.look.color = null;
                    this.look.staticColor = copy == 1 ? -49810 : -12720385;
                    this.look.alpha = a * 0.6f;
                    shift = copy == 1 ? (double)jump - split : (double)jump + split;
                }
                this.look.shiftX += cam.rightX * shift;
                this.look.shiftZ += cam.rightZ * shift;
                break;
            }
            default: {
                this.look.fill = 0.5f;
                this.look.rim = 1.0f;
                this.look.alpha = a;
            }
        }
        return true;
    }

    private void glitchBars(TrailFrame f, Camera cam, PoseSnapshot ps, Silhouette.Look l, float a, int whole, int seed, int slot) {
        if (Rng.hash(slot + 11, seed) < 0.45f) {
            return;
        }
        double h = 1.85 * (double)ps.scale / 0.9375 * (ps.sneaking ? 0.88 : 1.0);
        double cx = ps.x + l.shiftX - f.viewX;
        double cz = ps.z + l.shiftZ - f.viewZ;
        double base = ps.y + l.shiftY - f.viewY;
        double half = 0.42 * (double)ps.scale / 0.9375;
        for (int k = 0; k < 3; ++k) {
            float t = 0.08f + 0.84f * Rng.hash(slot * 3 + k, seed);
            double shift = (double)(Rng.hash(slot * 5 + k, seed + 1) * 2.0f - 1.0f) * 0.22;
            double y = base + (double)t * h;
            double x0 = cx + cam.rightX * (shift - half);
            double z0 = cz + cam.rightZ * (shift - half);
            double x1 = cx + cam.rightX * (shift + half);
            double z1 = cz + cam.rightZ * (shift + half);
            int c = ColorUtil.mulAlpha(whole != 0 ? whole : this.color.getColor(t, f.colorTime), a * 0.7f);
            Vfx.line(Textures.LINE_GLOW, x0, y, z0, x1, y, z1, 0.05 + 0.05 * (double)Rng.hash(slot + k, seed + 2), c, c);
        }
    }

    private void scanLines(TrailFrame f, Camera cam, PoseSnapshot ps, Silhouette.Look l, float a, int whole, int seed, float glowAmount) {
        double h = 1.85 * (double)ps.scale / 0.9375 * (ps.sneaking ? 0.88 : 1.0);
        double cx = ps.x + l.shiftX - f.viewX;
        double cz = ps.z + l.shiftZ - f.viewZ;
        double base = ps.y + l.shiftY - f.viewY;
        double half = 0.38 * (double)ps.scale / 0.9375;
        for (int k = 0; k < 6; ++k) {
            double t = (f.now * 0.6 + (double)k / 6.0 + (double)Rng.hash(seed, k) * 0.05) % 1.0;
            double y = base + t * h;
            int c = ColorUtil.mulAlpha(whole != 0 ? whole : this.color.getColor((float)t, f.colorTime), a * 0.55f * (0.5f + 0.5f * glowAmount));
            Vfx.line(Textures.LINE_GLOW, cx - cam.rightX * half, y, cz - cam.rightZ * half, cx + cam.rightX * half, y, cz + cam.rightZ * half, 0.035, c, c);
        }
    }

    static final class Ghosts
    implements TrailStyleBase.Store {
        static final int CAP = 24;
        final PoseSnapshot[] pose = new PoseSnapshot[24];
        final float[] born = new float[24];
        final float[] life = new float[24];
        final float[] alpha = new float[24];
        final float[] fx = new float[24];
        final float[] fz = new float[24];
        final float[] speed = new float[24];
        final int[] owner = new int[24];
        final int[] seed = new int[24];
        final int[] tint = new int[24];
        final boolean[] armored = new boolean[24];
        final boolean[] self = new boolean[24];
        final boolean[] live = new boolean[24];
        final int[] order = new int[24];
        final double[] dist = new double[24];
        float clock;
        int count;

        Ghosts() {
            for (int i = 0; i < 24; ++i) {
                this.pose[i] = new PoseSnapshot();
            }
        }

        int slot(int ownerId, int max) {
            int mine = 0;
            int oldestMine = -1;
            int oldest = -1;
            int free = -1;
            for (int i = 0; i < 24; ++i) {
                if (!this.live[i]) {
                    if (free >= 0) continue;
                    free = i;
                    continue;
                }
                if (this.owner[i] == ownerId) {
                    ++mine;
                    if (oldestMine < 0 || this.born[i] < this.born[oldestMine]) {
                        oldestMine = i;
                    }
                }
                if (oldest >= 0 && !(this.born[i] < this.born[oldest])) continue;
                oldest = i;
            }
            if (mine >= max && oldestMine >= 0) {
                return oldestMine;
            }
            return free >= 0 ? free : oldest;
        }

        @Override
        public void update(float dt) {
            this.clock += dt;
            this.count = 0;
            for (int i = 0; i < 24; ++i) {
                if (this.live[i] && this.clock - this.born[i] >= this.life[i]) {
                    this.live[i] = false;
                }
                if (!this.live[i]) continue;
                ++this.count;
            }
        }

        @Override
        public int size() {
            return this.count;
        }

        @Override
        public void clear() {
            Arrays.fill(this.live, false);
            this.count = 0;
        }
    }

    public static enum Mode implements Displayable
    {
        SOLID("Solid", "A flat color with a brighter rim"),
        OUTLINE("Outline", "The rim only"),
        HOLOGRAM("Hologram", "Scan lines and a light flicker"),
        GLITCH("Glitch", "Split red and cyan copies that jump sideways");

        private final String name;
        private final String description;

        private Mode(String name, String description) {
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


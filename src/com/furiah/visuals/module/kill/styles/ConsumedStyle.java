/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.Breeze;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.fx.kit.Smoke;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.DissolveShader;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.SkinSampler;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.look.BodyLook;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

public final class ConsumedStyle
extends KillStyleBase {
    private static final float RISEN = 0.4f;
    private static final float CHARRED = 0.8f;
    private static final float CRUMBLE = 0.7f;
    private static final float MIST = 0.5f;
    private static final int SWIRL = 30;
    private static final int BITS = 26;
    private static final int POOL = 56;
    private static final float NOISE = 0.5f;
    private static final float EDGE = 0.1f;
    private static final float SMOKE_WIND = 0.4f;
    private static final float EMBER_WIND = 0.5f;
    public final ColorSetting embers;
    public final ColorSetting edge;
    public final SliderSetting density;
    public final SliderSetting emberAmount;
    public final SliderSetting crumbleSpeed;
    public final BooleanSetting groundMist;
    public final ModeSetting<Smoke.EdgeLight> edgeLight;
    private static final float[] SX = new float[26];
    private static final float[] SY = new float[26];
    private static final float[] SZ = new float[26];
    private static final int[] SC = new int[26];
    private static final double[] FLOW = new double[3];

    public ConsumedStyle(KillEffectsModule module) {
        super(module, KillStyle.CONSUMED, new ColorSetting("consumed.color", "Smoke", "The smoke, the mist and the charred body.", ColorSetting.Mode.STATIC, -15593964, -14017490, 1.0));
        this.signature(this.color, -15593964);
        this.embers = this.setting(new ColorSetting("consumed.embers", "Embers", "The cracks glowing across the body, the crumbling edge and the sparks.", ColorSetting.Mode.STATIC, -45778, -19641, 1.0).secondary());
        this.signature(this.embers, -45778);
        this.edge = this.setting(new ColorSetting("consumed.edge", "Edge Light", "The thin light round the smoke.", ColorSetting.Mode.STATIC, -4124129, -50373, 1.0).secondary());
        this.signature(this.edge, -4124129);
        this.density = this.look(this.setting(new SliderSetting("consumed.density", "Smoke Density", "How thick the smoke is.", 0.0, 100.0, 60.0, 5.0).unit("%")));
        this.emberAmount = this.look(this.setting(new SliderSetting("consumed.emberAmount", "Embers", "How bright the ember cracks are, and how many sparks fly.", 0.0, 100.0, 50.0, 5.0).unit("%")));
        this.crumbleSpeed = this.look(this.setting(new SliderSetting("consumed.crumbleSpeed", "Crumble Speed", "How fast the body crumbles away.", 50.0, 200.0, 100.0, 5.0).unit("%")));
        this.groundMist = this.setting(new BooleanSetting("consumed.groundMist", "Ground Mist", "Dark mist pools on the ground, then thins away.", true));
        this.edgeLight = this.setting(new ModeSetting<Smoke.EdgeLight>("consumed.edgeLight", "Edge Light", "A thin red light round the smoke: where it is dark (Auto), always, or never.", Smoke.EdgeLight.class, Smoke.EdgeLight.AUTO).style(ModeSetting.Style.CHIPS));
    }

    private float crumble() {
        return 70.0f / this.crumbleSpeed.getFloat();
    }

    @Override
    public float seconds(KillFx fx) {
        return 0.8f + this.crumble() + 0.5f;
    }

    @Override
    public int passes(KillFx fx) {
        return FxPass.SOLID.bit() | FxPass.TRANSLUCENT.bit() | FxPass.GLOW.bit();
    }

    @Override
    public void start(KillFx fx) {
        int got;
        State s = new State();
        float d = this.density.getFloat() / 100.0f;
        s.swirl = Math.min(30, Math.max(4, Math.round(30.0f * (0.35f + 0.65f * d) * (fx.lod ? 0.5f : 1.0f))));
        for (int i = 0; i < s.swirl; ++i) {
            s.born[i] = (float)(0.28 * ConsumedStyle.hash(fx.seed, i * 4 + 1));
            s.angle[i] = (float)(Math.PI * 2 * ConsumedStyle.hash(fx.seed, i * 4 + 2));
            s.radius[i] = (float)(0.42 + 0.25 * ConsumedStyle.hash(fx.seed, i * 4 + 3));
            s.climb[i] = (float)(2.0 + 1.2 * ConsumedStyle.hash(fx.seed, i * 4 + 4));
        }
        int wanted = Math.min(26, fx.count(20.800001f, false));
        int per = Math.max(1, wanted / 6);
        int n = 0;
        for (int part = 0; part < 6 && n < 26; n += got, ++part) {
            got = SkinSampler.sample(fx.ctx.body, part, Math.min(per + (part == 1 ? 2 : 0), 26 - n), fx.rng, SX, SY, SZ, SC, n, -16777216);
            BodyProxy.Part q = fx.rest[part];
            for (int i = n; i < n + got; ++i) {
                s.bx[i] = q.x + q.r[0] * (double)SX[i] + q.r[1] * (double)SY[i] + q.r[2] * (double)SZ[i];
                s.by[i] = q.y + q.r[3] * (double)SX[i] + q.r[4] * (double)SY[i] + q.r[5] * (double)SZ[i];
                s.bz[i] = q.z + q.r[6] * (double)SX[i] + q.r[7] * (double)SY[i] + q.r[8] * (double)SZ[i];
                float sweep = Easing.clamp01((fx.ctx.feetY + 2.0 - s.by[i]) / 2.0);
                float noise = DissolveShader.noiseAt(s.bx[i] - fx.ctx.feetX, s.by[i] - fx.ctx.feetY, s.bz[i] - fx.ctx.feetZ);
                s.at[i] = DissolveShader.thresholdAt(sweep, noise, 0.5f, 0.1f);
            }
        }
        s.bits = n;
        s.ground = fx.preview ? Terrain.HeightField.flat(fx.ctx.groundY) : Terrain.HeightField.sample((World)Minecraft.func_71410_x().field_71441_e, fx.ctx.feetX, fx.ctx.groundY, fx.ctx.feetZ, 1.6, 2);
        Breeze.at(fx.ctx.feetX, fx.ctx.feetY + 1.0, fx.ctx.feetZ, fx.preview, s.wind);
        int k = 0;
        while (k < 3) {
            int n2 = k++;
            s.wind[n2] = s.wind[n2] * 0.4f;
        }
        fx.data = s;
    }

    private float crumbled(KillFx fx) {
        return fx.phase(0.8f, 0.8f + this.crumble());
    }

    private static float flare(KillFx fx) {
        return fx.crit ? (float)Math.exp((double)(-Math.abs(fx.t - 0.75f)) * 14.0) : 0.0f;
    }

    @Override
    public void update(KillFx fx, float dt) {
        State s = (State)fx.data;
        if (s == null || fx.lod) {
            return;
        }
        float c = this.crumbled(fx);
        float amount = this.emberAmount.getFloat() / 100.0f;
        if (c <= 0.0f || amount <= 0.0f) {
            return;
        }
        int col = this.embers.getColor(0.5f);
        for (int i = 0; i < s.bits; ++i) {
            if (s.sparked[i] || c < s.at[i]) continue;
            s.sparked[i] = true;
            int n = 1 + Math.round(2.0f * amount);
            for (int k = 0; k < n; ++k) {
                float vx = (float)(fx.ctx.dirX * 0.4) + fx.rng.signed() * 0.5f;
                float vz = (float)(fx.ctx.dirZ * 0.4) + fx.rng.signed() * 0.5f;
                fx.particles.spawn(7, s.bx[i], s.by[i], s.bz[i], vx, 0.8f + fx.rng.next() * 1.2f, vz, 0.7f + fx.rng.next() * 0.6f, (0.035f + fx.rng.next() * 0.03f) * fx.size).gravity(-0.6f).drag(1.6f).color(col).alpha(fx.alpha()).end(0.005f).wind(0.5f);
            }
        }
    }

    @Override
    public void renderPass(KillFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        float alpha = fx.alpha();
        if (pass == FxPass.SOLID) {
            this.body(fx, f);
        } else if (pass == FxPass.TRANSLUCENT) {
            Camera cam = Vfx.camera();
            if (this.groundMist.get()) {
                this.mist(fx, f, s, alpha);
            }
            this.smoke(fx, f, s, cam, alpha);
        } else if (pass == FxPass.GLOW) {
            this.light(fx, f, s, alpha);
        }
    }

    private void body(KillFx fx, FxFrame f) {
        float c = this.crumbled(fx);
        if (c >= 1.0f) {
            return;
        }
        BodyProxy.Look look = fx.look;
        float t = fx.t;
        int ember = this.embers.getColor(0.5f) | 0xFF000000;
        float flare = ConsumedStyle.flare(fx);
        look.emberColor = ColorUtil.lerp(ember, ColorUtil.core(ember), 0.85f * flare);
        look.embers = Math.min(1.0f, this.emberAmount.getFloat() / 100.0f * 1.4f + 1.6f * flare);
        look.worldLight = fx.light;
        if (t < 0.4f) {
            look.kind = BodyLook.SKIN;
            look.sweepTo = null;
        } else if (t < 0.8f) {
            look.kind = BodyLook.SKIN;
            look.sweepTo = BodyLook.SHADOW;
            look.sweep = Easing.inOutCubic(fx.phase(0.4f, 0.8f));
            look.sweepMode = 0;
            look.sweepOX = fx.ctx.feetX;
            look.sweepOY = fx.ctx.feetY;
            look.sweepOZ = fx.ctx.feetZ;
            look.sweepSpan = 1.95f;
            look.sweepEdgeColor = ember;
        } else {
            look.kind = BodyLook.SHADOW;
            look.sweepTo = null;
        }
        if (c > 0.0f) {
            look.dissolve = c;
            look.dissolveNoise = 0.5f;
            look.sweepX = 0.0;
            look.sweepY = -1.0;
            look.sweepZ = 0.0;
            look.sweepFrom = -(fx.ctx.feetY + 2.0);
            look.sweepLength = 2.0;
            look.edgeColor = ember;
            look.edgeWidth = 0.1f;
        } else {
            look.dissolve = -1.0f;
        }
        fx.drawBody(f);
        RenderState.translucent(true);
    }

    private void smoke(KillFx fx, FxFrame f, State s, Camera cam, float alpha) {
        Smoke.Puffs puffs = s.puffs;
        puffs.count = 0;
        float t = fx.t;
        float end = this.seconds(fx);
        float fadeAll = 1.0f - Easing.smoothstep(end - 0.5f, end, t);
        double bx = f.rx(fx.ctx.feetX);
        double bz = f.rz(fx.ctx.feetZ);
        double tx = cam.posX - bx;
        double tz = cam.posZ - bz;
        double tl = Math.max(1.0E-4, Math.sqrt(tx * tx + tz * tz));
        tx /= tl;
        tz /= tl;
        double[] flow = FLOW;
        for (int i = 0; i < s.swirl; ++i) {
            float age = t - s.born[i];
            if (age <= 0.0f) continue;
            double a = (double)s.angle[i] + (double)age * 2.6;
            double rise = Math.min(2.4, (double)(s.climb[i] * age) * (1.0 - 0.2 * (double)age));
            double r = (double)(s.radius[i] * fx.size) * (1.0 + 0.25 * (double)age);
            Smoke.curl(fx.ctx.feetX + Math.cos(a) * r, fx.ctx.feetY + rise, fx.ctx.feetZ + Math.sin(a) * r, age, 1.4, flow);
            double drift = Math.max(0.0, (double)(t - 0.8f)) * 0.5;
            double x = fx.ctx.feetX + Math.cos(a) * r + flow[0] * 0.15 + fx.ctx.dirX * drift + (double)(s.wind[0] * age);
            double y = fx.ctx.feetY + rise + flow[1] * 0.1 + (double)(s.wind[1] * age);
            double z = fx.ctx.feetZ + Math.sin(a) * r + flow[2] * 0.15 + fx.ctx.dirZ * drift + (double)(s.wind[2] * age);
            float k = Easing.smoothstep(0.0f, 0.12f, age) * (1.0f - Easing.smoothstep(1.3f, 1.9f, age));
            ConsumedStyle.add(puffs, f, cam, x, y, z, (float)((0.6 + 0.4 * (double)age) * (double)fx.size), 0.52f * k * fadeAll, (float)(a * 0.5), i, bx, bz, tx, tz);
        }
        float span = this.crumble();
        for (int i = 0; i < s.bits; ++i) {
            float age = t - (0.8f + s.at[i] * span);
            if (age <= 0.0f) continue;
            Smoke.curl(s.bx[i], s.by[i] + (double)age * 0.4, s.bz[i], age, 1.7, flow);
            double x = s.bx[i] + fx.ctx.dirX * 0.45 * (double)age + flow[0] * 0.25 * (double)age + (double)(s.wind[0] * age);
            double y = s.by[i] + 0.7 * (double)age + 0.2 * (double)age * (double)age + (double)(s.wind[1] * age);
            double z = s.bz[i] + fx.ctx.dirZ * 0.45 * (double)age + flow[2] * 0.25 * (double)age + (double)(s.wind[2] * age);
            float k = Easing.smoothstep(0.0f, 0.1f, age) * (1.0f - Easing.smoothstep(0.4f, 1.1f, age));
            ConsumedStyle.add(puffs, f, cam, x, y, z, (float)((0.35 + 0.6 * (double)age) * (double)fx.size), 0.5f * k, (float)((double)age * 1.3 + (double)i), i, bx, bz, tx, tz);
        }
        if (puffs.count == 0) {
            return;
        }
        puffs.sort(cam);
        puffs.draw(this.color.getColor(0.5f), alpha, null, cam, bx, bz, 1.0);
    }

    private static void add(Smoke.Puffs puffs, FxFrame f, Camera cam, double x, double y, double z, float size, float a, float turn, int cell, double bx, double bz, double tx, double tz) {
        if (a <= 0.004f || puffs.count >= puffs.capacity()) {
            return;
        }
        int j = puffs.count++;
        puffs.x[j] = f.rx(x);
        puffs.y[j] = f.ry(y);
        puffs.z[j] = f.rz(z);
        puffs.size[j] = size;
        double front = Easing.clamp01(((puffs.x[j] - bx) * tx + (puffs.z[j] - bz) * tz) / 0.6);
        puffs.alpha[j] = NearCamera.dark(cam, puffs.x[j], puffs.y[j], puffs.z[j], a * (1.0f - 0.35f * (float)front));
        puffs.turn[j] = turn;
        puffs.cell[j] = cell % 4;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void mist(KillFx fx, FxFrame f, State s, float alpha) {
        float t = fx.t;
        float end = this.seconds(fx);
        float k = Easing.smoothstep(0.8f, 1.2f, t) * (1.0f - Easing.smoothstep(end - 0.5f, end, t));
        if (k <= 0.003f) {
            return;
        }
        int col = this.color.getColor(0.5f);
        int tex = Smoke.sheet();
        RenderState.decal(true);
        try {
            for (int i = 0; i < 4; ++i) {
                double a = Math.PI * 2 * (double)i / 4.0 + (double)fx.seed;
                double r = 0.35 * (double)fx.size;
                double half = (0.55 + 0.25 * (double)k) * (double)fx.size;
                Ground.decal(f, s.ground, tex, (float)i / 4.0f, 0.0f, (float)(i + 1) / 4.0f, 1.0f, fx.ctx.feetX + Math.cos(a) * r, fx.ctx.feetZ + Math.sin(a) * r, half, a + (double)t * 0.3, Smoke.alphaOf(col, 0.4f * k * alpha), 4);
            }
        }
        finally {
            RenderState.decal(false);
        }
    }

    private void light(KillFx fx, FxFrame f, State s, float alpha) {
        float on;
        Smoke.EdgeLight mode;
        int ember = this.embers.getColor(0.5f);
        boolean calm = FuriahsVisuals.instance.isReduceFlashing();
        float flare = ConsumedStyle.flare(fx);
        if (flare > 0.02f) {
            Camera cam = Vfx.camera();
            BodyProxy.Part b = fx.parts[1];
            float k = (calm ? 0.25f : 0.7f) * flare * alpha;
            double bx = f.rx(b.x);
            double by = f.ry(b.y + 0.2);
            double bz = f.rz(b.z);
            double tx = cam.posX - bx;
            double ty = cam.posY - by;
            double tz = cam.posZ - bz;
            double tl = Math.max(0.001, Math.sqrt(tx * tx + ty * ty + tz * tz));
            double pull = Math.min(0.45, tl * 0.5) / tl;
            Vfx.sprite(Textures.GLOW, bx + tx * pull, by + ty * pull, bz + tz * pull, 2.4 * (double)fx.size, 0.0f, ConsumedStyle.alpha(ember, k));
            for (int i = 0; i < 6; ++i) {
                BodyProxy.Part p = fx.parts[i];
                Vfx.sprite(Textures.GLOW, f.rx(p.x) + tx * pull, f.ry(p.y) + ty * pull, f.rz(p.z) + tz * pull, 0.9 * (double)fx.size, 0.0f, ConsumedStyle.core(ember, 0.6f * k));
            }
        }
        float f2 = (mode = this.edgeLight.get()) == Smoke.EdgeLight.ON ? 1.0f : (on = mode == Smoke.EdgeLight.AUTO ? fx.night : 0.0f);
        if (on <= 0.01f) {
            return;
        }
        int col = this.edge.getColor(0.5f);
        Smoke.Puffs puffs = s.puffs;
        for (int i = 0; i < puffs.count; i += 2) {
            int k = puffs.order(i);
            Vfx.sprite(Textures.GLOW, puffs.x[k], puffs.y[k], puffs.z[k], (double)puffs.size[k] * 1.1, 0.0f, ConsumedStyle.alpha(col, 0.12f * on * puffs.alpha[k] * alpha));
        }
    }

    @Override
    public String stateForTest(KillFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.t;
        String phase = t < 0.4f ? "the smoke rises" : (t < 0.8f ? "charring" : (this.crumbled(fx) < 1.0f ? "crumbling" : "the mist thins"));
        int sparked = 0;
        for (int i = 0; i < s.bits; ++i) {
            sparked += s.sparked[i] ? 1 : 0;
        }
        return String.format(Locale.ROOT, "%s; %d swirl puffs, %d of %d places on the skin gone, %d puffs drawn, crumbled %.2f (%s), embers %.2f%s; light %.2f, night %.2f", phase, s.swirl, sparked, s.bits, s.puffs.count, Float.valueOf(this.crumbled(fx)), DissolveShader.available() ? "shader" : "fade", Float.valueOf(fx.look.embers), ConsumedStyle.flare(fx) > 0.05f ? " (crit flare)" : "", Float.valueOf(fx.light), Float.valueOf(fx.night));
    }

    private static double hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (double)(h >>> 8 & 0xFFFFFF) / 1.6777216E7;
    }

    private static final class State {
        final Smoke.Puffs puffs = new Smoke.Puffs(56);
        int swirl;
        int bits;
        final float[] born = new float[30];
        final float[] angle = new float[30];
        final float[] radius = new float[30];
        final float[] climb = new float[30];
        final double[] bx = new double[26];
        final double[] by = new double[26];
        final double[] bz = new double[26];
        final float[] at = new float[26];
        final boolean[] sparked = new boolean[26];
        Terrain.HeightField ground;
        final float[] wind = new float[3];

        private State() {
        }
    }
}


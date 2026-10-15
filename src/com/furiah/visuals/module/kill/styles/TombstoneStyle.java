/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.util.BlockPos
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.look.LightBoost;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.BlockPos;

public final class TombstoneStyle
extends KillStyleBase {
    private static final float RISE = 1.1f;
    private static final float SINK = 1.0f;
    private final ModeSetting<Stone> stone = this.setting(new ModeSetting<Stone>("tomb.stone", "Stone", "The gravestone's shape.", Stone.class, Stone.ROUNDED));
    private final BooleanSetting showName = this.setting(new BooleanSetting("tomb.name", "Show Name", "The victim's name engraved on the front.", true));
    private final SliderSetting stay = this.setting(new SliderSetting("tomb.stay", "Stay Time", "How long the stone stays before it sinks back.", 1.0, 10.0, 4.0, 0.5).unit(" s"));
    private double ox;
    private double oy;
    private double oz;
    private double ground;
    private State st;
    private float alpha;
    private FxFrame frame;

    public TombstoneStyle(KillEffectsModule module) {
        super(module, KillStyle.TOMBSTONE, new ColorSetting("tomb.color", "Glow", "Color of the soft glow around the stone.", -4205569));
    }

    @Override
    public float seconds(KillFx fx) {
        return 1.1f + this.stayTime(fx) + 1.0f;
    }

    private float stayTime(KillFx fx) {
        return fx.preview ? Math.min(1.5f, this.stay.getFloat()) : this.stay.getFloat();
    }

    @Override
    public void start(KillFx fx) {
        State s = new State();
        fx.data = s;
        double fx0 = -fx.ctx.dirX;
        double fz0 = -fx.ctx.dirZ;
        double l = Math.sqrt(fx0 * fx0 + fz0 * fz0);
        if (l < 1.0E-4) {
            fx0 = 0.0;
            fz0 = 1.0;
            l = 1.0;
        }
        s.fx = fx0 / l;
        s.rx = s.fz = fz0 / l;
        s.rz = -s.fx;
        if (!fx.preview && Minecraft.func_71410_x().field_71441_e != null) {
            BlockPos pos = new BlockPos(fx.ctx.feetX, fx.ctx.groundY + 0.5, fx.ctx.feetZ);
            s.brightness = Math.max(0.25f, LightBoost.lift(Minecraft.func_71410_x().field_71441_e.func_175724_o(pos)));
        }
    }

    private float out(KillFx fx) {
        float t = fx.t;
        float up = Easing.outBack(Easing.clamp01((t - 0.2f) / 0.90000004f), 1.2f);
        float down = Easing.inCubic(Easing.clamp01((t - 1.1f - this.stayTime(fx)) / 1.0f));
        return Math.max(0.0f, Math.min(1.05f, up)) * (1.0f - down);
    }

    private double stoneHeight() {
        switch (this.stone.get()) {
            case CROSS: {
                return 1.55;
            }
            case OBELISK: {
                return 1.9;
            }
        }
        return 1.05;
    }

    @Override
    public void update(KillFx fx, float dt) {
        boolean moving;
        State s = (State)fx.data;
        float t = fx.t;
        boolean bl = moving = t > 0.15f && t < 1.1f || t > 1.1f + this.stayTime(fx) && t < 1.1f + this.stayTime(fx) + 0.9f;
        if (moving && !fx.lod) {
            s.puffed += dt * 26.0f;
            while (s.puffed >= 1.0f) {
                s.puffed -= 1.0f;
                double a = (double)fx.rng.next() * 6.2832;
                double r = 0.35 + (double)fx.rng.next() * 0.3;
                fx.particles.spawn(8, fx.ctx.feetX + Math.cos(a) * r, fx.ctx.groundY + 0.05, fx.ctx.feetZ + Math.sin(a) * r, (float)Math.cos(a) * 0.8f, 0.35f + fx.rng.next() * 0.3f, (float)Math.sin(a) * 0.8f, 0.9f + fx.rng.next() * 0.5f, (0.25f + fx.rng.next() * 0.2f) * fx.size).end(0.6f * fx.size).drag(1.6f).color(-7569556).alpha(0.55f * fx.opacity);
            }
        }
    }

    @Override
    public void render(KillFx fx, FxFrame f) {
        float o;
        State s = (State)fx.data;
        float t = fx.t;
        float a = fx.alpha();
        float sink = Easing.inCubic(Easing.clamp01(t / 0.95f));
        if (sink < 1.0f) {
            double down = (double)sink * 2.1;
            for (int i = 0; i < 6; ++i) {
                BodyProxy.Part p = fx.parts[i];
                p.copy(fx.rest[i]);
                p.y -= down;
                p.clip = true;
                p.cnx = 0.0;
                p.cny = 1.0;
                p.cnz = 0.0;
                p.cd = fx.ctx.groundY + 0.002;
                p.capColor = 0;
            }
            fx.drawBody(f);
        }
        if ((o = this.out(fx)) <= 0.002f) {
            return;
        }
        double lift = ((double)o - 1.0) * (this.stoneHeight() + 0.2);
        this.drawStone(fx, f, s, lift, a);
        RenderState.additive();
        float glow = a * Math.max(0.3f, fx.glow) * Easing.smoothstep(0.4f, 1.2f, t) * o;
        Vfx.sprite(Textures.GLOW, f.rx(fx.ctx.feetX), f.ry(fx.ctx.groundY + lift + this.stoneHeight() * 0.55), f.rz(fx.ctx.feetZ), this.stoneHeight() * 1.6 * (double)fx.size, 0.0f, TombstoneStyle.alpha(this.color.getColor(0.5f), 0.14f * glow));
        if (this.showName.get()) {
            this.engrave(fx, f, s, lift, a);
        }
    }

    private void drawStone(KillFx fx, FxFrame f, State s, double lift, float a) {
        this.st = s;
        this.frame = f;
        this.alpha = a;
        this.ox = fx.ctx.feetX;
        this.oy = fx.ctx.groundY + lift;
        this.oz = fx.ctx.feetZ;
        this.ground = fx.ctx.groundY;
        double k = fx.size;
        RenderState.translucent(true);
        switch (this.stone.get()) {
            case CROSS: {
                this.box(-0.3 * k, 0.0, -0.2 * k, 0.3 * k, 0.18 * k, 0.2 * k);
                this.box(-0.11 * k, 0.18 * k, -0.09 * k, 0.11 * k, 1.55 * k, 0.09 * k);
                this.box(-0.42 * k, 0.95 * k, -0.09 * k, 0.42 * k, 1.17 * k, 0.09 * k);
                break;
            }
            case OBELISK: {
                this.box(-0.36 * k, 0.0, -0.36 * k, 0.36 * k, 0.16 * k, 0.36 * k);
                this.taper(0.16 * k, 1.55 * k, 0.23 * k, 0.14 * k);
                this.pyramid(1.55 * k, 1.9 * k, 0.14 * k);
                break;
            }
            default: {
                this.box(-0.5 * k, 0.0, -0.22 * k, 0.5 * k, 0.14 * k, 0.22 * k);
                this.rounded(0.14 * k, 0.62 * k, 0.4 * k, 0.1 * k);
            }
        }
        Vfx.flush();
    }

    private double wx(double x, double z) {
        return this.ox + this.st.rx * x + this.st.fx * z;
    }

    private double wz(double x, double z) {
        return this.oz + this.st.rz * x + this.st.fz * z;
    }

    private void face(double x0, double y0, double z0, double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double nx, double ny, double nz) {
        double l = 0.35 * nx + 0.8 * ny + 0.45 * nz;
        float shade = (float)(0.55 + 0.45 * Math.max(0.0, l)) * this.st.brightness;
        int g = Math.min(255, Math.round(255.0f * shade));
        int c = Math.max(0, Math.min(255, Math.round(this.alpha * 255.0f))) << 24 | g << 16 | g << 8 | g;
        double ax = Math.abs(nx);
        double ay = Math.abs(ny);
        Vfx.quadUV(Textures.STONE, this.frame.rx(this.wx(x0, z0)), this.frame.ry(Math.max(this.ground, this.oy + y0)), this.frame.rz(this.wz(x0, z0)), TombstoneStyle.uv(ax, ay, x0, y0, z0, true), TombstoneStyle.uv(ax, ay, x0, y0, z0, false), c, this.frame.rx(this.wx(x1, z1)), this.frame.ry(Math.max(this.ground, this.oy + y1)), this.frame.rz(this.wz(x1, z1)), TombstoneStyle.uv(ax, ay, x1, y1, z1, true), TombstoneStyle.uv(ax, ay, x1, y1, z1, false), c, this.frame.rx(this.wx(x2, z2)), this.frame.ry(Math.max(this.ground, this.oy + y2)), this.frame.rz(this.wz(x2, z2)), TombstoneStyle.uv(ax, ay, x2, y2, z2, true), TombstoneStyle.uv(ax, ay, x2, y2, z2, false), c, this.frame.rx(this.wx(x3, z3)), this.frame.ry(Math.max(this.ground, this.oy + y3)), this.frame.rz(this.wz(x3, z3)), TombstoneStyle.uv(ax, ay, x3, y3, z3, true), TombstoneStyle.uv(ax, ay, x3, y3, z3, false), c);
    }

    private static double uv(double ax, double ay, double x, double y, double z, boolean u) {
        if (ay > 0.7) {
            return (u ? x : z) * 0.9;
        }
        if (ax > 0.7) {
            return (u ? z : -y) * 0.9;
        }
        return (u ? x : -y) * 0.9;
    }

    private void box(double x0, double y0, double z0, double x1, double y1, double z1) {
        this.face(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0.0, 0.0, 1.0);
        this.face(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0.0, 0.0, -1.0);
        this.face(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0.0, 1.0, 0.0);
        this.face(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1.0, 0.0, 0.0);
        this.face(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1.0, 0.0, 0.0);
    }

    private void taper(double y0, double y1, double b, double t) {
        double slope = (b - t) / (y1 - y0);
        this.face(-b, y0, b, b, y0, b, t, y1, t, -t, y1, t, 0.0, slope, 1.0);
        this.face(b, y0, -b, -b, y0, -b, -t, y1, -t, t, y1, -t, 0.0, slope, -1.0);
        this.face(b, y0, b, b, y0, -b, t, y1, -t, t, y1, t, 1.0, slope, 0.0);
        this.face(-b, y0, -b, -b, y0, b, -t, y1, t, -t, y1, -t, -1.0, slope, 0.0);
    }

    private void pyramid(double y0, double y1, double h) {
        this.face(-h, y0, h, h, y0, h, 0.0, y1, 0.0, 0.0, y1, 0.0, 0.0, 0.6, 1.0);
        this.face(h, y0, -h, -h, y0, -h, 0.0, y1, 0.0, 0.0, y1, 0.0, 0.0, 0.6, -1.0);
        this.face(h, y0, h, h, y0, -h, 0.0, y1, 0.0, 0.0, y1, 0.0, 1.0, 0.6, 0.0);
        this.face(-h, y0, -h, -h, y0, h, 0.0, y1, 0.0, 0.0, y1, 0.0, -1.0, 0.6, 0.0);
    }

    private void rounded(double y0, double y1, double r, double d) {
        int n = 12;
        this.face(-r, y0, d, r, y0, d, r, y1, d, -r, y1, d, 0.0, 0.0, 1.0);
        this.face(r, y0, -d, -r, y0, -d, -r, y1, -d, r, y1, -d, 0.0, 0.0, -1.0);
        this.face(r, y0, d, r, y0, -d, r, y1, -d, r, y1, d, 1.0, 0.0, 0.0);
        this.face(-r, y0, -d, -r, y0, d, -r, y1, d, -r, y1, -d, -1.0, 0.0, 0.0);
        for (int i = 0; i < n; ++i) {
            double a0 = Math.PI * (double)i / (double)n;
            double a1 = Math.PI * (double)(i + 1) / (double)n;
            double x0 = Math.cos(a0) * r;
            double h0 = Math.sin(a0) * r;
            double x1 = Math.cos(a1) * r;
            double h1 = Math.sin(a1) * r;
            this.face(0.0, y1, d, x0, y1 + h0, d, x1, y1 + h1, d, x1, y1 + h1, d, 0.0, 0.0, 1.0);
            this.face(0.0, y1, -d, x1, y1 + h1, -d, x0, y1 + h0, -d, x0, y1 + h0, -d, 0.0, 0.0, -1.0);
            double nx = Math.cos((a0 + a1) / 2.0);
            double ny = Math.sin((a0 + a1) / 2.0);
            this.face(x0, y1 + h0, -d, x0, y1 + h0, d, x1, y1 + h1, d, x1, y1 + h1, -d, nx, ny, 0.0);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void engrave(KillFx fx, FxFrame f, State s, double lift, float a) {
        double room;
        double textY;
        double faceZ;
        if (a <= 0.05f) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        FontRenderer font = mc.field_71466_p;
        if (font == null) {
            return;
        }
        double k = fx.size;
        switch (this.stone.get()) {
            case CROSS: {
                faceZ = 0.09 * k;
                textY = 1.06 * k;
                room = 0.78 * k;
                break;
            }
            case OBELISK: {
                faceZ = 0.2 * k;
                textY = 0.7 * k;
                room = 0.36 * k;
                break;
            }
            default: {
                faceZ = 0.1 * k;
                textY = 0.58 * k;
                room = 0.7 * k;
            }
        }
        String name = fx.ctx.victimName == null || fx.ctx.victimName.isEmpty() ? "?" : fx.ctx.victimName;
        int w = font.func_78256_a(name);
        double scale = Math.min(0.0125 * k, room / (double)Math.max(1, w));
        double yaw = Math.toDegrees(Math.atan2(s.fx, -s.fz));
        float bright = s.brightness;
        int dark = TombstoneStyle.shade(2894376, bright, a);
        int light = TombstoneStyle.shade(12170412, bright, a);
        Vfx.flush();
        RenderState.suspend();
        GlStateManager.func_179094_E();
        try {
            GlStateManager.func_179126_j();
            GlStateManager.func_179132_a((boolean)true);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
            GlStateManager.func_179140_f();
            double y = f.ry(fx.ctx.groundY + lift + textY);
            if (fx.ctx.groundY + lift + textY - 0.06 > fx.ctx.groundY) {
                this.line(font, f, s, faceZ + 0.004, y, yaw, scale, name, dark, light);
                if (this.stone.get() != Stone.CROSS) {
                    double ry = f.ry(fx.ctx.groundY + lift + textY + (this.stone.get() == Stone.OBELISK ? 0.28 : 0.2) * k);
                    if (fx.ctx.groundY + lift + textY + 0.14 > fx.ctx.groundY) {
                        this.line(font, f, s, faceZ + 0.004, ry, yaw, Math.min(scale * 1.1, 0.012 * k), "R.I.P.", dark, light);
                    }
                }
            }
        }
        finally {
            GlStateManager.func_179121_F();
            GlStateManager.func_179084_k();
            RenderState.resume();
        }
    }

    private void line(FontRenderer font, FxFrame f, State s, double faceZ, double y, double yaw, double scale, String text, int dark, int light) {
        GlStateManager.func_179094_E();
        GlStateManager.func_179137_b((double)f.rx(this.ox + s.fx * faceZ), (double)y, (double)f.rz(this.oz + s.fz * faceZ));
        GlStateManager.func_179114_b((float)((float)(-yaw)), (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.func_179152_a((float)((float)(-scale)), (float)((float)(-scale)), (float)((float)scale));
        int w = font.func_78256_a(text);
        font.func_175065_a(text, (float)(-w / 2) + 0.6f, -3.4f, light, false);
        GlStateManager.func_179109_b((float)0.0f, (float)0.0f, (float)(-0.002f / (float)scale));
        font.func_175065_a(text, (float)(-w / 2), -4.0f, dark, false);
        GlStateManager.func_179121_F();
    }

    private static int shade(int rgb, float bright, float a) {
        int r = Math.round((float)(rgb >> 16 & 0xFF) * bright);
        int g = Math.round((float)(rgb >> 8 & 0xFF) * bright);
        int b = Math.round((float)(rgb & 0xFF) * bright);
        int al = Math.max(8, Math.min(255, Math.round(a * 255.0f)));
        return al << 24 | r << 16 | g << 8 | b;
    }

    private static final class State {
        double rx;
        double rz;
        double fx;
        double fz;
        float brightness = 1.0f;
        float puffed;

        private State() {
        }
    }

    static enum Stone implements Displayable
    {
        ROUNDED("Rounded", "A classic headstone"),
        CROSS("Cross", "A stone cross"),
        OBELISK("Obelisk", "A tall, tapering pillar");

        private final String displayName;
        private final String description;

        private Stone(String displayName, String description) {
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


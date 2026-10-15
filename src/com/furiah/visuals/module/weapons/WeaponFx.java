/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.MathHelper
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.ViewModels;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponShader;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Distortion;
import com.furiah.visuals.render.Procedural;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import java.nio.FloatBuffer;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class WeaponFx {
    static final int MAX = 160;
    private static final int ATLAS = 128;
    private static final int ATLAS_H = 256;
    private final Particle[] live = new Particle[160];
    private int count;
    private final float[][] beams = new float[8][10];
    private int beamCount;
    private final float[][] arcs = new float[6][14];
    private int arcCount;
    static final int BOTH = 0;
    static final int HD = 1;
    static final int PIXEL = 2;
    int side;
    int drawSide;
    private final int[] beamSide = new int[8];
    private final int[] arcSide = new int[6];
    private final float[][] shownArcs = new float[6][];
    private final float[][] heats = new float[2][8];
    private int heatCount;
    private final Trail[] trails = new Trail[]{new Trail(), new Trail()};
    private long now;
    private final Random random = new Random();
    private double ex;
    private double ey;
    private double ez;
    private final Mat4 turn = new Mat4();
    private final float[] v = new float[4];
    private DynamicTexture atlas;
    private final float[] clip = new float[4];
    private static final Rng RNG = new Rng();
    private static final double[] CX = new double[3];
    private static final double[] CY = new double[3];
    private static final double[] CZ = new double[3];
    private static final int ARC_POINTS = 40;
    private static final int[] MAIN = new int[6];
    private static final int[] FORK = new int[6];
    private static final float[] BASE_W = new float[240];
    private static final Camera EYE = new Camera();
    private static final float[][] HERE;
    private static final int SHIMMER_ALONG = 16;
    private static final int SHIMMER_UP = 6;
    private static long shimmerFrame;
    static float testShimmer;
    private float clock;
    private static final float[] ACROSS;
    private static final float[] WEIGHT;
    private static final FloatBuffer MODELVIEW;
    private static final Mat4 MV;
    private static final float[] ALONG;
    private static final float[] ALONG_WEIGHT;
    private static final float[][] ALONG_POINTS;

    WeaponFx() {
        for (int i = 0; i < 160; ++i) {
            this.live[i] = new Particle();
        }
    }

    void frame(Entity e, float pt, long now) {
        this.now = now;
        this.beamCount = 0;
        this.arcCount = 0;
        this.heatCount = 0;
        this.ex = e.field_70169_q + (e.field_70165_t - e.field_70169_q) * (double)pt;
        this.ey = e.field_70167_r + (e.field_70163_u - e.field_70167_r) * (double)pt + (double)e.func_70047_e();
        this.ez = e.field_70166_s + (e.field_70161_v - e.field_70166_s) * (double)pt;
        float pitch = e.field_70127_C + (e.field_70125_A - e.field_70127_C) * pt;
        float yaw = e.field_70126_B + (e.field_70177_z - e.field_70126_B) * pt;
        this.turn.identity().rotate(pitch, 1.0f, 0.0f, 0.0f).rotate(yaw + 180.0f, 0.0f, 1.0f, 0.0f);
    }

    void frameStill(long now) {
        this.now = now;
        this.beamCount = 0;
        this.arcCount = 0;
        this.heatCount = 0;
        this.ez = 0.0;
        this.ey = 0.0;
        this.ex = 0.0;
        this.turn.identity();
    }

    void smoke(float[] at, float[] dir, float amount, float scale) {
        int n = 1 + Math.round(3.0f * Math.min(1.0f, amount));
        for (int i = 0; i < n; ++i) {
            Particle p = this.next();
            float speed = (0.45f + 0.45f * this.random.nextFloat()) * (0.4f + 0.6f * Math.min(1.0f, amount)) * scale * 0.5f;
            float jx = (this.random.nextFloat() - 0.5f) * 0.35f;
            float jy = (this.random.nextFloat() - 0.5f) * 0.35f;
            float jz = (this.random.nextFloat() - 0.5f) * 0.35f;
            this.place(p, at[0] + jx * 0.04f * scale, at[1] + jy * 0.04f * scale, at[2] + jz * 0.04f * scale, (dir[0] + jx) * speed, (dir[1] + jy) * speed, (dir[2] + jz) * speed);
            p.kind = Kind.SMOKE;
            p.variant = this.random.nextInt(4);
            p.age = 0.0f;
            p.life = 1.2f + 0.8f * this.random.nextFloat();
            p.size = (0.03f + 0.02f * this.random.nextFloat()) * scale;
            p.grow = (0.1f + 0.07f * this.random.nextFloat()) * scale;
            p.angle = this.random.nextFloat() * 6.2832f;
            p.spin = (this.random.nextFloat() - 0.5f) * 1.2f;
            float grey = 0.42f + 0.1f * this.random.nextFloat();
            p.r = grey * 0.95f;
            p.g = grey;
            p.b = grey * 1.08f;
            p.a = (0.45f + 0.2f * this.random.nextFloat()) * (0.25f + 0.75f * Math.min(1.0f, amount));
        }
    }

    void mote(float[] at, float scale, int rgb, float rise, String kind) {
        this.emitMote(at, scale, rgb, rise, kind);
    }

    void mote(float[] at, float scale, int rgb, float rise, String kind, float[] push) {
        Particle p = this.emitMote(at, scale, rgb, rise, kind);
        float k = 0.6f + 0.8f * this.random.nextFloat();
        float spread = 0.35f * (Math.abs(push[0]) + Math.abs(push[1]) + Math.abs(push[2]));
        float vx = push[0] * k + (this.random.nextFloat() - 0.5f) * spread;
        float vy = push[1] * k + (this.random.nextFloat() - 0.5f) * spread;
        float vz = push[2] * k + (this.random.nextFloat() - 0.5f) * spread;
        float[] m = this.turn.m;
        p.px = m[0] * vx + m[1] * vy + m[2] * vz;
        p.py = m[4] * vx + m[5] * vy + m[6] * vz;
        p.pz = m[8] * vx + m[9] * vy + m[10] * vz;
    }

    private Particle emitMote(float[] at, float scale, int rgb, float rise, String kind) {
        Particle p = this.next();
        this.place(p, at[0], at[1], at[2], 0.0f, 0.0f, 0.0f);
        float r = (float)(rgb >> 16 & 0xFF) / 255.0f;
        float g = (float)(rgb >> 8 & 0xFF) / 255.0f;
        float b = (float)(rgb & 0xFF) / 255.0f;
        p.angle = this.random.nextFloat() * 6.2832f;
        p.spin = (this.random.nextFloat() - 0.5f) * 0.8f;
        p.age = 0.0f;
        p.variant = this.random.nextInt(4);
        if ("glint".equals(kind)) {
            p.kind = Kind.GLINT;
            p.variant = 4;
            p.life = 0.3f + 0.3f * this.random.nextFloat();
            p.size = 0.0042f * scale * (0.6f + 0.8f * this.random.nextFloat());
            p.grow = 0.0f;
            p.r = 0.7f + 0.3f * r;
            p.g = 0.7f + 0.3f * g;
            p.b = 0.7f + 0.3f * b;
            p.a = 1.0f;
            p.vx = (this.random.nextFloat() - 0.5f) * 0.02f * scale;
            p.vy = -0.01f * scale;
            p.vz = (this.random.nextFloat() - 0.5f) * 0.02f * scale;
            return p;
        }
        if ("mist".equals(kind)) {
            p.kind = Kind.MIST;
            p.life = 1.6f + 1.0f * this.random.nextFloat();
            p.size = (0.012f + 0.01f * this.random.nextFloat()) * scale;
            p.grow = (0.05f + 0.03f * this.random.nextFloat()) * scale;
            p.r = 0.82f + 0.12f * r;
            p.g = 0.88f + 0.1f * g;
            p.b = 0.95f + 0.05f * b;
            p.a = 0.16f + 0.08f * this.random.nextFloat();
        } else {
            boolean ember = "ember".equals(kind);
            p.kind = ember ? Kind.EMBER : Kind.MOTE;
            p.life = ember ? 0.7f + 0.6f * this.random.nextFloat() : 1.4f + 1.1f * this.random.nextFloat();
            p.size = (ember ? 0.0045f : 0.004f) * scale * (0.7f + 0.6f * this.random.nextFloat());
            p.grow = 0.0f;
            p.r = ember ? 1.0f : 0.35f + 0.65f * r;
            p.g = ember ? 0.42f + 0.25f * this.random.nextFloat() : 0.35f + 0.65f * g;
            p.b = ember ? 0.08f : 0.35f + 0.65f * b;
            p.a = 1.0f;
        }
        p.vx = (this.random.nextFloat() - 0.5f) * 0.04f * scale;
        p.vy = rise * scale * (0.7f + 0.6f * this.random.nextFloat());
        p.vz = (this.random.nextFloat() - 0.5f) * 0.04f * scale;
        return p;
    }

    void dust(float[] at, float scale, boolean calm) {
        int n = calm ? 5 : 11;
        for (int i = 0; i < n; ++i) {
            Particle p = this.next();
            this.place(p, at[0], at[1], at[2], 0.0f, 0.0f, 0.0f);
            double a = ((double)i + 0.7 * this.random.nextDouble()) / (double)n * Math.PI * 2.0;
            float speed = (0.22f + 0.22f * this.random.nextFloat()) * scale;
            p.vx = (float)Math.cos(a) * speed;
            p.vz = (float)Math.sin(a) * speed;
            p.vy = (0.04f + 0.06f * this.random.nextFloat()) * scale;
            p.kind = Kind.DUST;
            p.variant = this.random.nextInt(4);
            p.age = 0.0f;
            p.life = 0.9f + 0.5f * this.random.nextFloat();
            p.size = (0.026f + 0.016f * this.random.nextFloat()) * scale;
            p.grow = (0.07f + 0.05f * this.random.nextFloat()) * scale;
            p.angle = this.random.nextFloat() * 6.2832f;
            p.spin = (this.random.nextFloat() - 0.5f) * 1.0f;
            float tone = 0.62f + 0.1f * this.random.nextFloat();
            p.r = tone * 1.06f;
            p.g = tone;
            p.b = tone * 0.86f;
            p.a = 0.56f + 0.16f * this.random.nextFloat();
        }
    }

    void leaves(float[] a, float[] b, int n, float scale) {
        for (int i = 0; i < n; ++i) {
            Particle p = this.next();
            float t = this.random.nextFloat();
            float dir = this.random.nextFloat() * 6.2832f;
            float speed = (0.2f + 0.25f * this.random.nextFloat()) * scale;
            this.place(p, a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t, (float)Math.cos(dir) * speed, (0.12f + 0.2f * this.random.nextFloat()) * scale, (float)Math.sin(dir) * speed);
            p.kind = Kind.LEAF;
            p.variant = 6 + this.random.nextInt(2);
            p.age = 0.0f;
            p.life = 1.6f + 0.9f * this.random.nextFloat();
            p.size = (0.022f + 0.01f * this.random.nextFloat()) * scale;
            p.grow = 0.0f;
            p.angle = this.random.nextFloat() * 6.2832f;
            p.spin = (this.random.nextFloat() - 0.5f) * 7.0f;
            float g = this.random.nextFloat();
            boolean yellow = this.random.nextFloat() < 0.2f;
            p.r = yellow ? 0.62f : 0.22f + 0.12f * g;
            p.g = yellow ? 0.66f : 0.48f + 0.16f * g;
            p.b = yellow ? 0.16f : 0.12f + 0.06f * g;
            p.a = 0.95f;
        }
    }

    void sparks(float[] at, float[] dir, int n, float scale, int rgb) {
        for (int i = 0; i < n; ++i) {
            Particle p = this.next();
            float speed = 0.8f + 1.4f * this.random.nextFloat();
            float jx = (this.random.nextFloat() - 0.5f) * 0.9f;
            float jy = (this.random.nextFloat() - 0.5f) * 0.9f;
            float jz = (this.random.nextFloat() - 0.5f) * 0.9f;
            this.place(p, at[0], at[1], at[2], (dir[0] + jx) * speed, (dir[1] + jy) * speed, (dir[2] + jz) * speed);
            p.kind = Kind.SPARK;
            p.variant = 4;
            p.age = 0.0f;
            p.life = 0.25f + 0.3f * this.random.nextFloat();
            p.size = (0.006f + 0.004f * this.random.nextFloat()) * scale;
            p.grow = -p.size * 0.8f;
            p.angle = 0.0f;
            p.spin = 0.0f;
            p.r = (float)(rgb >> 16 & 0xFF) / 255.0f;
            p.g = (float)(rgb >> 8 & 0xFF) / 255.0f;
            p.b = (float)(rgb & 0xFF) / 255.0f;
            p.a = 1.0f;
        }
    }

    void beam(float[] a, float[] b, float width, int rgb, float intensity) {
        if (this.beamCount >= this.beams.length || intensity <= 0.0f) {
            return;
        }
        this.beamSide[this.beamCount] = this.side;
        float[] x = this.beams[this.beamCount++];
        x[0] = a[0];
        x[1] = a[1];
        x[2] = a[2];
        x[3] = b[0];
        x[4] = b[1];
        x[5] = b[2];
        x[6] = width;
        x[7] = (float)(rgb >> 16 & 0xFF) / 255.0f * intensity;
        x[8] = (float)(rgb >> 8 & 0xFF) / 255.0f * intensity;
        x[9] = (float)(rgb & 0xFF) / 255.0f * intensity;
    }

    void arc(float[] a, float[] b, float[] bow, float width, int rgb, float strength, int seed, float jag) {
        if (this.arcCount >= this.arcs.length || strength <= 0.01f) {
            return;
        }
        this.arcSide[this.arcCount] = this.side;
        float[] x = this.arcs[this.arcCount++];
        System.arraycopy(a, 0, x, 0, 3);
        System.arraycopy(b, 0, x, 3, 3);
        System.arraycopy(bow, 0, x, 6, 3);
        x[9] = width;
        x[10] = Float.intBitsToFloat(rgb);
        x[11] = Math.min(1.0f, strength);
        x[12] = Float.intBitsToFloat(seed);
        x[13] = jag;
    }

    void shimmer(float[] a, float[] b, float height, float heat) {
        if (this.heatCount >= this.heats.length || heat <= 0.01f) {
            return;
        }
        float[] x = this.heats[this.heatCount++];
        System.arraycopy(a, 0, x, 0, 3);
        System.arraycopy(b, 0, x, 3, 3);
        x[6] = height;
        x[7] = Math.min(1.0f, heat);
    }

    boolean hasShimmer() {
        return this.heatCount > 0;
    }

    void trail(int hand, float[] tip, float[] base, int rgb, float strength, float life) {
        Trail t = this.trails[hand];
        if (t.size == 0 || t.time[t.head] != this.now) {
            t.head = (t.head + 1) % 64;
            t.size = Math.min(64, t.size + 1);
        }
        System.arraycopy(tip, 0, t.tip[t.head], 0, 3);
        System.arraycopy(base, 0, t.base[t.head], 0, 3);
        t.time[t.head] = this.now;
        t.r = (float)(rgb >> 16 & 0xFF) / 255.0f;
        t.g = (float)(rgb >> 8 & 0xFF) / 255.0f;
        t.b = (float)(rgb & 0xFF) / 255.0f;
        t.strength = strength;
        t.life = life;
    }

    void cutTrail(int hand) {
        this.trails[hand].size = 0;
    }

    boolean hasAnything() {
        if (this.count > 0 || this.beamCount > 0 || this.arcCount > 0) {
            return true;
        }
        for (Trail t : this.trails) {
            if (t.size <= 1 || !((float)(this.now - t.time[t.head]) / 1.0E9f < t.life)) continue;
            return true;
        }
        return false;
    }

    private Particle next() {
        if (this.count < 160) {
            return this.live[this.count++];
        }
        int oldest = 0;
        float most = -1.0f;
        for (int i = 0; i < this.count; ++i) {
            float k = this.live[i].age / this.live[i].life;
            if (!(k > most)) continue;
            most = k;
            oldest = i;
        }
        return this.live[oldest];
    }

    private void place(Particle p, float x, float y, float z, float vx, float vy, float vz) {
        p.pz = 0.0f;
        p.py = 0.0f;
        p.px = 0.0f;
        float[] m = this.turn.m;
        p.x = this.ex + (double)(m[0] * x) + (double)(m[1] * y) + (double)(m[2] * z);
        p.y = this.ey + (double)(m[4] * x) + (double)(m[5] * y) + (double)(m[6] * z);
        p.z = this.ez + (double)(m[8] * x) + (double)(m[9] * y) + (double)(m[10] * z);
        p.vx = m[0] * vx + m[1] * vy + m[2] * vz;
        p.vy = m[4] * vx + m[5] * vy + m[6] * vz;
        p.vz = m[8] * vx + m[9] * vy + m[10] * vz;
    }

    void update(float dt) {
        if (dt <= 0.0f) {
            return;
        }
        this.clock = (this.clock + dt) % 1000.0f;
        int i = 0;
        while (i < this.count) {
            float drag;
            Particle p = this.live[i];
            p.age += dt;
            if (p.age >= p.life) {
                this.live[i] = this.live[--this.count];
                this.live[this.count] = p;
                continue;
            }
            if (p.kind == Kind.SMOKE) {
                drag = (float)Math.exp(-2.2f * dt);
                p.vx *= drag;
                p.vy = p.vy * drag + 0.22f * dt;
                p.vz *= drag;
            } else if (p.kind == Kind.SPARK) {
                p.vy -= 3.5f * dt;
            } else if (p.kind == Kind.MIST) {
                drag = (float)Math.exp(-0.8f * dt);
                p.vx *= drag;
                p.vz *= drag;
            } else if (p.kind == Kind.DUST) {
                drag = (float)Math.exp(-3.2f * dt);
                p.vx *= drag;
                p.vz *= drag;
                p.vy = p.vy * drag - 0.015f * dt;
            } else if (p.kind == Kind.LEAF) {
                drag = (float)Math.exp(-2.6f * dt);
                p.vx = p.vx * drag + MathHelper.func_76134_b((float)(p.age * 5.5f + p.angle)) * 0.3f * dt;
                p.vz = p.vz * drag + MathHelper.func_76126_a((float)(p.age * 4.7f + p.angle)) * 0.3f * dt;
                p.vy += (-0.16f - p.vy) * (1.0f - (float)Math.exp(-3.0f * dt));
            } else {
                p.vx += (this.random.nextFloat() - 0.5f) * 0.06f * dt;
                p.vz += (this.random.nextFloat() - 0.5f) * 0.06f * dt;
            }
            p.x += (double)(p.vx * dt);
            p.y += (double)(p.vy * dt);
            p.z += (double)(p.vz * dt);
            if (p.px != 0.0f || p.py != 0.0f || p.pz != 0.0f) {
                float fade = (float)Math.exp(-4.0f * dt);
                p.x += (double)(p.px * dt);
                p.y += (double)(p.py * dt);
                p.z += (double)(p.pz * dt);
                p.px *= fade;
                p.py *= fade;
                p.pz *= fade;
                if (Math.abs(p.px) + Math.abs(p.py) + Math.abs(p.pz) < 1.0E-4f) {
                    p.pz = 0.0f;
                    p.py = 0.0f;
                    p.px = 0.0f;
                }
            }
            p.size = Math.max(0.001f, p.size + p.grow * dt);
            p.angle += p.spin * dt;
            ++i;
        }
    }

    boolean isEmpty() {
        return this.count == 0;
    }

    int count() {
        return this.count;
    }

    String describe() {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < this.count && i < 6; ++i) {
            Particle p = this.live[i];
            boolean front = this.toView(p);
            b.append(String.format(Locale.ROOT, "[%s view (%.2f, %.2f, %.2f)%s size %.3f age %.2f/%.2f a %.2f] ", new Object[]{p.kind, Float.valueOf(this.v[0]), Float.valueOf(this.v[1]), Float.valueOf(this.v[2]), front ? "" : " behind", Float.valueOf(p.size), Float.valueOf(p.age), Float.valueOf(p.life), Float.valueOf(p.a)}));
        }
        return b.toString();
    }

    void clear() {
        this.count = 0;
    }

    void bounds(Mat4 projection, float[] box) {
        float w;
        float[] x;
        int k;
        int i;
        for (i = 0; i < this.count; ++i) {
            Particle p = this.live[i];
            if (!this.toView(p)) continue;
            float s = p.size * (p.kind == Kind.GLINT ? 3.2f : 1.0f);
            for (k = 0; k < 4; ++k) {
                this.grow(projection, this.v[0] + ((k & 1) == 0 ? -s : s), this.v[1] + ((k & 2) == 0 ? -s : s), this.v[2], box);
            }
        }
        for (i = 0; i < this.beamCount; ++i) {
            x = this.beams[i];
            w = x[6];
            for (k = 0; k < 4; ++k) {
                int end = (k & 1) * 3;
                this.grow(projection, x[end] + ((k & 2) == 0 ? -w : w), x[end + 1] + ((k & 2) == 0 ? -w : w), x[end + 2], box);
            }
        }
        for (i = 0; i < this.arcCount; ++i) {
            x = this.arcs[i];
            w = x[9] * 3.0f + x[13] * 0.5f * (float)Math.sqrt((x[3] - x[0]) * (x[3] - x[0]) + (x[4] - x[1]) * (x[4] - x[1]) + (x[5] - x[2]) * (x[5] - x[2]));
            for (int end = 0; end <= 6; end += 3) {
                for (int k2 = 0; k2 < 4; ++k2) {
                    this.grow(projection, x[end] + ((k2 & 1) == 0 ? -w : w), x[end + 1] + ((k2 & 2) == 0 ? -w : w), x[end + 2], box);
                }
            }
        }
        for (Trail t : this.trails) {
            int i2;
            for (int j = 0; j < t.size && !((float)(this.now - t.time[i2 = (t.head - j + 64) % 64]) / 1.0E9f >= t.life); ++j) {
                this.grow(projection, t.tip[i2][0], t.tip[i2][1], t.tip[i2][2], box);
                this.grow(projection, t.base[i2][0], t.base[i2][1], t.base[i2][2], box);
            }
        }
    }

    private void grow(Mat4 projection, float x, float y, float z, float[] box) {
        projection.transform(x, y, z, this.clip);
        if (this.clip[3] <= 1.0E-4f) {
            return;
        }
        box[0] = Math.min(box[0], this.clip[0] / this.clip[3]);
        box[1] = Math.min(box[1], this.clip[1] / this.clip[3]);
        box[2] = Math.max(box[2], this.clip[0] / this.clip[3]);
        box[3] = Math.max(box[3], this.clip[1] / this.clip[3]);
    }

    private boolean toView(Particle p) {
        float dx = (float)(p.x - this.ex);
        float dy = (float)(p.y - this.ey);
        float dz = (float)(p.z - this.ez);
        this.turn.direction(dx, dy, dz, this.v);
        return this.v[2] < -0.03f;
    }

    void draw(float[] light) {
        int i;
        if (!this.hasAnything()) {
            return;
        }
        if (this.atlas == null) {
            this.atlas = WeaponFx.makeAtlas();
        }
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179098_w();
        GlStateManager.func_179144_i((int)this.atlas.func_110552_b());
        GlStateManager.func_179106_n();
        GlStateManager.func_179140_f();
        GlStateManager.func_179118_c();
        GlStateManager.func_179129_p();
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        this.sortByDepth();
        for (i = 0; i < this.count; ++i) {
            float alpha;
            boolean additive;
            Particle p = this.live[i];
            if (!this.toView(p)) continue;
            float k = p.age / p.life;
            float cr = p.r;
            float cg = p.g;
            float cb = p.b;
            boolean bl = additive = p.kind == Kind.SPARK || p.kind == Kind.MOTE || p.kind == Kind.EMBER || p.kind == Kind.GLINT;
            if (p.kind == Kind.SPARK) {
                alpha = (1.0f - k) * (1.0f - k);
            } else if (p.kind == Kind.GLINT) {
                alpha = (float)Math.pow(1.0f - k, 1.5) * (0.6f + 0.4f * (float)Math.sin(p.age * 38.0f + p.angle * 7.0f));
            } else if (p.kind == Kind.MOTE) {
                alpha = (float)Math.sin(Math.PI * (double)k) * (0.7f + 0.3f * (float)Math.sin(p.age * 11.0f + p.angle * 3.0f));
            } else if (p.kind == Kind.EMBER) {
                alpha = (1.0f - k) * (0.65f + 0.35f * (float)Math.sin(p.age * 27.0f + p.angle * 5.0f));
            } else if (p.kind == Kind.LEAF) {
                alpha = p.a * Math.min(1.0f, k / 0.04f) * Math.min(1.0f, (1.0f - k) / 0.3f);
                cr *= light[0];
                cg *= light[1];
                cb *= light[2];
            } else {
                float in = p.kind == Kind.MIST ? 0.2f : 0.1f;
                alpha = p.a * Math.min(1.0f, k / in) * (float)Math.pow(1.0f - k, 1.3f);
                cr *= light[0];
                cg *= light[1];
                cb *= light[2];
            }
            float ca = additive ? 0.0f : alpha;
            float rr = cr * alpha;
            float gg = cg * alpha;
            float bb = cb * alpha;
            int cell = p.variant;
            float u0 = (float)(cell % 2) * 0.5f;
            float v0 = (float)(cell / 2) * 0.25f;
            if (cell == 4) {
                u0 = 0.0f;
                v0 = 0.0f;
            }
            float u1 = u0 + 0.5f;
            float v1 = v0 + 0.25f;
            float s = p.size;
            float c = (float)Math.cos(p.angle) * s;
            float sn = (float)Math.sin(p.angle) * s;
            float x = this.v[0];
            float y = this.v[1];
            float z = this.v[2];
            wr.func_181662_b((double)(x - c + sn), (double)(y - sn - c), (double)z).func_181673_a((double)u0, (double)v1).func_181666_a(rr, gg, bb, ca).func_181675_d();
            wr.func_181662_b((double)(x + c + sn), (double)(y + sn - c), (double)z).func_181673_a((double)u1, (double)v1).func_181666_a(rr, gg, bb, ca).func_181675_d();
            wr.func_181662_b((double)(x + c - sn), (double)(y + sn + c), (double)z).func_181673_a((double)u1, (double)v0).func_181666_a(rr, gg, bb, ca).func_181675_d();
            wr.func_181662_b((double)(x - c - sn), (double)(y - sn + c), (double)z).func_181673_a((double)u0, (double)v0).func_181666_a(rr, gg, bb, ca).func_181675_d();
            if (p.kind != Kind.GLINT) continue;
            for (int arm = 0; arm < 2; ++arm) {
                float hw = arm == 0 ? s * 3.2f : s * 0.3f;
                float hh = arm == 0 ? s * 0.3f : s * 3.2f;
                wr.func_181662_b((double)(x - hw), (double)(y - hh), (double)z).func_181673_a((double)u0, (double)v1).func_181666_a(rr * 0.8f, gg * 0.8f, bb * 0.8f, 0.0f).func_181675_d();
                wr.func_181662_b((double)(x + hw), (double)(y - hh), (double)z).func_181673_a((double)u1, (double)v1).func_181666_a(rr * 0.8f, gg * 0.8f, bb * 0.8f, 0.0f).func_181675_d();
                wr.func_181662_b((double)(x + hw), (double)(y + hh), (double)z).func_181673_a((double)u1, (double)v0).func_181666_a(rr * 0.8f, gg * 0.8f, bb * 0.8f, 0.0f).func_181675_d();
                wr.func_181662_b((double)(x - hw), (double)(y + hh), (double)z).func_181673_a((double)u0, (double)v0).func_181666_a(rr * 0.8f, gg * 0.8f, bb * 0.8f, 0.0f).func_181675_d();
            }
        }
        t.func_78381_a();
        GlStateManager.func_179090_x();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        for (i = 0; i < this.beamCount; ++i) {
            if (!this.shows(this.beamSide[i])) continue;
            WeaponFx.drawBeam(wr, this.beams[i]);
        }
        for (Trail tr : this.trails) {
            this.drawTrail(wr, tr, this.now);
        }
        t.func_78381_a();
        GlStateManager.func_179098_w();
        if (this.drawSide == 0) {
            WeaponFx.drawArcs(this.arcs, this.arcCount);
        } else {
            int n = 0;
            for (int i2 = 0; i2 < this.arcCount; ++i2) {
                if (!this.shows(this.arcSide[i2])) continue;
                this.shownArcs[n++] = this.arcs[i2];
            }
            WeaponFx.drawArcs(this.shownArcs, n);
        }
        GlStateManager.func_179132_a((boolean)true);
    }

    private boolean shows(int s) {
        return this.drawSide == 0 || s == 0 || s == this.drawSide;
    }

    static void drawArcs(float[][] list, int n) {
        if (n <= 0) {
            return;
        }
        Textures.ensureLoaded();
        for (int i = 0; i < n; ++i) {
            WeaponFx.shape(list[i], i);
        }
        Camera before = Vfx.camera();
        Vfx.setCamera(EYE);
        Vfx.resetTextureBinding();
        GlStateManager.func_179147_l();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        for (int layer = 0; layer < 3; ++layer) {
            if (layer == 0) {
                GlStateManager.func_179120_a((int)770, (int)1, (int)0, (int)1);
            } else if (layer == 1) {
                GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            }
            float width = layer == 0 ? 4.2f : (layer == 1 ? 1.0f : 0.42f);
            for (int i = 0; i < n; ++i) {
                int off;
                float[] x = list[i];
                int rgb = Float.floatToRawIntBits(x[10]);
                float alpha = x[11] * (layer == 0 ? 0.5f : (layer == 1 ? 0.8f : 1.0f));
                int c = layer == 0 ? rgb : WeaponFx.mixWhite(rgb, layer == 1 ? 0.3f : 0.85f);
                int argb = Math.round(Math.min(1.0f, alpha) * 255.0f) << 24 | c & 0xFFFFFF;
                for (int k = off = i * 40; k < off + MAIN[i] + FORK[i]; ++k) {
                    Vfx.W[k] = BASE_W[k] * width;
                    Vfx.C[k] = argb;
                }
                int tex = layer == 2 ? Textures.LINE_CORE : Textures.LINE_GLOW;
                Vfx.ribbon(tex, off, MAIN[i], false);
                if (FORK[i] <= 1) continue;
                Vfx.ribbon(tex, off + MAIN[i], FORK[i], false);
            }
            Vfx.flush();
        }
        Vfx.setCamera(before);
        Vfx.resetTextureBinding();
    }

    private static void shape(float[] x, int i) {
        int off = i * 40;
        RNG.seed(Float.floatToRawIntBits(x[12]), 7);
        WeaponFx.CX[0] = x[0];
        WeaponFx.CY[0] = x[1];
        WeaponFx.CZ[0] = x[2];
        WeaponFx.CX[1] = x[6];
        WeaponFx.CY[1] = x[7];
        WeaponFx.CZ[1] = x[8];
        WeaponFx.CX[2] = x[3];
        WeaponFx.CY[2] = x[4];
        WeaponFx.CZ[2] = x[5];
        int m = Procedural.jagged(RNG, off, CX, CY, CZ, 3, 3, x[13], false);
        for (int k = 0; k < m; ++k) {
            WeaponFx.BASE_W[off + k] = x[9] * (0.6f + 0.4f * (float)Math.sin(Math.PI * (double)k / (double)(m - 1)));
        }
        WeaponFx.MAIN[i] = m;
        WeaponFx.FORK[i] = 0;
        if (m > 6 && RNG.next() < 0.5f) {
            int from = off + m / 4 + RNG.nextInt(m / 2);
            double span = Math.sqrt((x[3] - x[0]) * (x[3] - x[0]) + (x[4] - x[1]) * (x[4] - x[1]) + (x[5] - x[2]) * (x[5] - x[2]));
            double ox = Vfx.X[from] - (double)(x[0] + x[3]) * 0.5;
            double oy = Vfx.Y[from] - (double)(x[1] + x[4]) * 0.5;
            double oz = Vfx.Z[from] - (double)(x[2] + x[5]) * 0.5;
            double ol = Math.sqrt(ox * ox + oy * oy + oz * oz);
            double k = ol < 1.0E-9 ? 0.0 : span * 0.45 / ol;
            double ex = Vfx.X[from] + ox * k + (double)RNG.signed() * span * 0.25;
            double ey = Vfx.Y[from] + oy * k + (double)RNG.signed() * span * 0.25;
            double ez = Vfx.Z[from] + oz * k + (double)RNG.signed() * span * 0.25;
            int b = Procedural.bolt(RNG, off + m, Vfx.X[from], Vfx.Y[from], Vfx.Z[from], ex, ey, ez, 2, 0.4);
            for (int j = 0; j < b; ++j) {
                WeaponFx.BASE_W[off + m + j] = x[9] * 0.55f * (1.0f - 0.8f * (float)j / (float)Math.max(1, b - 1));
            }
            WeaponFx.FORK[i] = b;
        }
    }

    static void drawArcsHere(float[] arcs, int rgb, float strength, int salt, long ms) {
        WeaponFx.drawArcsHere(arcs, rgb, strength, salt, null, ms);
    }

    static void drawArcsHere(float[] arcs, int rgb, float strength, int salt, WeaponShader.Program beam, long ms) {
        float[] g = arcs;
        if (g == null || strength <= 0.0f) {
            return;
        }
        boolean calm = FuriahsVisuals.instance != null && FuriahsVisuals.instance.isReduceFlashing();
        float on = WeaponFx.crackle(ms, salt, g[7]);
        if (on <= 0.0f) {
            return;
        }
        if (calm) {
            on = 0.55f;
        }
        float span = (float)Math.sqrt((g[3] - g[0]) * (g[3] - g[0]) + (g[4] - g[1]) * (g[4] - g[1]) + (g[5] - g[2]) * (g[5] - g[2]));
        float[] x = HERE[0];
        float bowX = (g[0] + g[3]) * 0.5f;
        float bowY = (g[1] + g[4]) * 0.5f + span * 0.35f;
        float bowZ = (g[2] + g[5]) * 0.5f;
        if (beam != null) {
            System.arraycopy(g, 0, x, 0, 6);
            x[6] = bowX;
            x[7] = bowY;
            x[8] = bowZ;
            x[9] = g[6];
        } else {
            MODELVIEW.clear();
            GL11.glGetFloat((int)2982, (FloatBuffer)MODELVIEW);
            MODELVIEW.get(WeaponFx.MV.m);
            float[] a = new float[4];
            float[] b = new float[4];
            float[] bow = new float[4];
            MV.transform(g[0], g[1], g[2], a);
            MV.transform(g[3], g[4], g[5], b);
            MV.transform(bowX, bowY, bowZ, bow);
            float scale = (float)Math.sqrt(WeaponFx.MV.m[0] * WeaponFx.MV.m[0] + WeaponFx.MV.m[1] * WeaponFx.MV.m[1] + WeaponFx.MV.m[2] * WeaponFx.MV.m[2]);
            System.arraycopy(a, 0, x, 0, 3);
            System.arraycopy(b, 0, x, 3, 3);
            System.arraycopy(bow, 0, x, 6, 3);
            x[9] = g[6] * scale;
        }
        x[10] = Float.intBitsToFloat(rgb);
        x[11] = Math.min(1.0f, strength * on);
        x[12] = Float.intBitsToFloat((int)(ms / (calm ? 120L : 45L)) * 31 + salt);
        x[13] = 0.32f;
        GlStateManager.func_179094_E();
        if (beam == null) {
            GlStateManager.func_179096_D();
        }
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179098_w();
        GlStateManager.func_179140_f();
        GlStateManager.func_179118_c();
        GlStateManager.func_179129_p();
        GlStateManager.func_179106_n();
        GlStateManager.func_179126_j();
        if (beam != null) {
            WeaponFx.drawArcsTurned(HERE, 1, beam);
        } else {
            WeaponFx.drawArcs(HERE, 1);
        }
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179121_F();
    }

    private static void drawArcsTurned(float[][] list, int n, WeaponShader.Program beam) {
        Textures.ensureLoaded();
        for (int i = 0; i < n; ++i) {
            WeaponFx.shape(list[i], i);
        }
        GlStateManager.func_179147_l();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        beam.use();
        beam.set1f("uTextured", 1.0f);
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        for (int layer = 0; layer < 3; ++layer) {
            if (layer == 0) {
                GlStateManager.func_179120_a((int)770, (int)1, (int)0, (int)1);
            } else if (layer == 1) {
                GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            }
            float width = layer == 0 ? 4.2f : (layer == 1 ? 1.0f : 0.42f);
            GlStateManager.func_179144_i((int)(layer == 2 ? Textures.LINE_CORE : Textures.LINE_GLOW));
            wr.func_181668_a(7, DefaultVertexFormats.field_181712_l);
            for (int i = 0; i < n; ++i) {
                int off;
                float[] x = list[i];
                int rgb = Float.floatToRawIntBits(x[10]);
                float alpha = x[11] * (layer == 0 ? 0.5f : (layer == 1 ? 0.8f : 1.0f));
                int c = layer == 0 ? rgb : WeaponFx.mixWhite(rgb, layer == 1 ? 0.3f : 0.85f);
                int argb = Math.round(Math.min(1.0f, alpha) * 255.0f) << 24 | c & 0xFFFFFF;
                for (int k = off = i * 40; k < off + MAIN[i] + FORK[i]; ++k) {
                    Vfx.W[k] = BASE_W[k] * width;
                    Vfx.C[k] = argb;
                }
                WeaponFx.turnedRibbon(wr, off, MAIN[i]);
                if (FORK[i] <= 1) continue;
                WeaponFx.turnedRibbon(wr, off + MAIN[i], FORK[i]);
            }
            t.func_78381_a();
        }
        GL20.glUseProgram((int)0);
        Vfx.resetTextureBinding();
    }

    private static void turnedRibbon(WorldRenderer wr, int offset, int n) {
        int end = offset + n - 1;
        for (int i = offset + 1; i <= end; ++i) {
            if ((Vfx.C[i - 1] | Vfx.C[i]) >>> 24 == 0) continue;
            WeaponFx.turnedVertex(wr, i - 1, offset, end, -1.0f);
            WeaponFx.turnedVertex(wr, i - 1, offset, end, 1.0f);
            WeaponFx.turnedVertex(wr, i, offset, end, 1.0f);
            WeaponFx.turnedVertex(wr, i, offset, end, -1.0f);
        }
    }

    private static void turnedVertex(WorldRenderer wr, int i, int offset, int end, float side) {
        float tz;
        float ty;
        int ip = Math.max(offset, i - 1);
        int in = Math.min(end, i + 1);
        float tx = (float)(Vfx.X[in] - Vfx.X[ip]);
        float l = (float)Math.sqrt(tx * tx + (ty = (float)(Vfx.Y[in] - Vfx.Y[ip])) * ty + (tz = (float)(Vfx.Z[in] - Vfx.Z[ip])) * tz);
        if (l < 1.0E-9f) {
            tx = 0.0f;
            ty = 1.0f;
            tz = 0.0f;
        } else {
            tx /= l;
            ty /= l;
            tz /= l;
        }
        int c = Vfx.C[i];
        wr.func_181662_b(Vfx.X[i], Vfx.Y[i], Vfx.Z[i]).func_181673_a((double)(side * Vfx.W[i] * 0.5f), 0.0).func_181666_a((float)(c >> 16 & 0xFF) / 255.0f, (float)(c >> 8 & 0xFF) / 255.0f, (float)(c & 0xFF) / 255.0f, (float)(c >>> 24) / 255.0f).func_181663_c(tx, ty, tz).func_181675_d();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawShimmer() {
        if (this.heatCount == 0 || !Distortion.refracts()) {
            return;
        }
        long frameId = ++shimmerFrame;
        Camera before = Vfx.camera();
        Vfx.setCamera(EYE);
        try {
            for (int i = 0; i < this.heatCount; ++i) {
                float[] x = this.heats[i];
                Distortion.begin(frameId, 0.009f * x[7] * testShimmer, 0xFFFFFF, 0.0f, 1.0f, true);
                for (int iu = 0; iu < 16; ++iu) {
                    for (int iv = 0; iv < 6; ++iv) {
                        this.shimmerCorner(x, iu, iv);
                        this.shimmerCorner(x, iu + 1, iv);
                        this.shimmerCorner(x, iu + 1, iv + 1);
                        this.shimmerCorner(x, iu, iv + 1);
                    }
                }
                Distortion.end();
            }
        }
        finally {
            Vfx.setCamera(before);
        }
    }

    private void shimmerCorner(float[] x, int iu, int iv) {
        float u = (float)iu / 16.0f;
        float v = (float)iv / 6.0f;
        float px = x[0] + (x[3] - x[0]) * u;
        float py = x[1] + (x[4] - x[1]) * u + x[6] * (v - 0.15f);
        float pz = x[2] + (x[5] - x[2]) * u;
        float l = (float)Math.sqrt(px * px + py * py + pz * pz);
        float t = this.clock;
        float amp = (float)Math.pow(Math.sin(Math.PI * (double)u), 0.6) * WeaponFx.smooth(0.0f, 0.15f, v) * WeaponFx.smooth(1.0f, 0.7f, v);
        float wx = (float)(Math.sin((double)(u * 21.0f + t * 5.3f) + Math.sin(v * 7.0f - t * 3.1f) * (double)1.7f) * (double)0.6f + Math.sin(u * 9.0f - t * 2.2f + v * 5.0f) * (double)0.4f);
        float wy = (float)(Math.sin((double)(v * 13.0f - t * 7.9f) + Math.sin(u * 11.0f + t * 2.4f) * (double)1.3f) * (double)0.7f + Math.sin(u * 17.0f + t * 4.1f) * (double)0.3f);
        float nx = -px / l + wx * amp * 0.9f;
        float ny = -py / l + wy * amp * 0.9f;
        float nz = -pz / l;
        float nl = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
        Distortion.vertex(px, py, pz, nx / nl, ny / nl, nz / nl);
    }

    static float crackle(long ms, int salt, float rate) {
        if (ViewModels.testArcs) {
            return 1.0f;
        }
        long slot = ms / 70L;
        float chance = Math.min(0.9f, rate * 0.11f);
        if (Rng.hash((int)slot, salt) >= chance) {
            return 0.0f;
        }
        return 0.55f + 0.45f * Rng.hash((int)(ms / 35L), salt + 1);
    }

    static void drawGlowHere(WeaponDef def, int rgb, float strength) {
        float[] g = def.glow;
        if (g == null || strength <= 0.0f) {
            return;
        }
        MODELVIEW.clear();
        GL11.glGetFloat((int)2982, (FloatBuffer)MODELVIEW);
        MODELVIEW.get(WeaponFx.MV.m);
        float[] a = new float[4];
        float[] b = new float[4];
        MV.transform(g[0], g[1], g[2], a);
        MV.transform(g[3], g[4], g[5], b);
        float scale = (float)Math.sqrt(WeaponFx.MV.m[0] * WeaponFx.MV.m[0] + WeaponFx.MV.m[1] * WeaponFx.MV.m[1] + WeaponFx.MV.m[2] * WeaponFx.MV.m[2]);
        float[] wide = WeaponFx.beamOf(a, b, g[6] * scale, rgb, 0.42f * strength);
        float[] core = WeaponFx.beamOf(a, b, g[6] * scale * 0.38f, WeaponFx.mixWhite(rgb, 0.45f), 0.38f * strength);
        GlStateManager.func_179094_E();
        GlStateManager.func_179096_D();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179090_x();
        GlStateManager.func_179140_f();
        GlStateManager.func_179118_c();
        GlStateManager.func_179129_p();
        GlStateManager.func_179106_n();
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        WeaponFx.drawBeam(wr, wide);
        WeaponFx.drawBeam(wr, core);
        t.func_78381_a();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179098_w();
        GlStateManager.func_179121_F();
    }

    static void drawGlowHere(WeaponDef def, int rgb, float strength, WeaponShader.Program beam) {
        float[] g = def.glow;
        if (beam == null) {
            WeaponFx.drawGlowHere(def, rgb, strength);
            return;
        }
        if (g == null || strength <= 0.0f) {
            return;
        }
        float dx = g[3] - g[0];
        float dy = g[4] - g[1];
        float dz = g[5] - g[2];
        float len = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-6f) {
            return;
        }
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179090_x();
        GlStateManager.func_179140_f();
        GlStateManager.func_179118_c();
        GlStateManager.func_179129_p();
        GlStateManager.func_179106_n();
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        beam.use();
        beam.set1f("uTextured", 0.0f);
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181712_l);
        float[] dir = new float[]{dx / len, dy / len, dz / len};
        WeaponFx.beamQuads(wr, g, dir, g[6] * 0.5f, rgb, 0.42f * strength);
        WeaponFx.beamQuads(wr, g, dir, g[6] * 0.19f, WeaponFx.mixWhite(rgb, 0.45f), 0.38f * strength);
        t.func_78381_a();
        GL20.glUseProgram((int)0);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179098_w();
    }

    private static void beamQuads(WorldRenderer wr, float[] g, float[] dir, float half, int rgb, float intensity) {
        float r = (float)(rgb >> 16 & 0xFF) / 255.0f * intensity;
        float gr = (float)(rgb >> 8 & 0xFF) / 255.0f * intensity;
        float b = (float)(rgb & 0xFF) / 255.0f * intensity;
        for (int j = 0; j < ALONG.length - 1; ++j) {
            float g0 = ALONG_WEIGHT[j];
            float g1 = ALONG_WEIGHT[j + 1];
            for (int k = 0; k < ACROSS.length - 1; ++k) {
                float a0 = ACROSS[k] * half;
                float a1 = ACROSS[k + 1] * half;
                float w0 = WEIGHT[k];
                float w1 = WEIGHT[k + 1];
                WeaponFx.beamVertex(wr, g, dir, j, a0, half, r * w0 * g0, gr * w0 * g0, b * w0 * g0);
                WeaponFx.beamVertex(wr, g, dir, j + 1, a0, half, r * w0 * g1, gr * w0 * g1, b * w0 * g1);
                WeaponFx.beamVertex(wr, g, dir, j + 1, a1, half, r * w1 * g1, gr * w1 * g1, b * w1 * g1);
                WeaponFx.beamVertex(wr, g, dir, j, a1, half, r * w1 * g0, gr * w1 * g0, b * w1 * g0);
            }
        }
    }

    private static void beamVertex(WorldRenderer wr, float[] g, float[] dir, int j, float across, float half, float r, float gr, float b) {
        int o;
        int n = o = j <= 1 ? 0 : 3;
        float past = j == 0 ? -half : (j == 3 ? half : 0.0f);
        wr.func_181662_b((double)g[o], (double)g[o + 1], (double)g[o + 2]).func_181673_a((double)across, (double)past).func_181666_a(r, gr, b, 0.0f).func_181663_c(dir[0], dir[1], dir[2]).func_181675_d();
    }

    private static float[] beamOf(float[] a, float[] b, float width, int rgb, float intensity) {
        return new float[]{a[0], a[1], a[2], b[0], b[1], b[2], width, (float)(rgb >> 16 & 0xFF) / 255.0f * intensity, (float)(rgb >> 8 & 0xFF) / 255.0f * intensity, (float)(rgb & 0xFF) / 255.0f * intensity};
    }

    static int mixWhite(int rgb, float k) {
        int r = Math.round((float)(rgb >> 16 & 0xFF) + (float)(255 - (rgb >> 16 & 0xFF)) * k);
        int g = Math.round((float)(rgb >> 8 & 0xFF) + (float)(255 - (rgb >> 8 & 0xFF)) * k);
        int b = Math.round((float)(rgb & 0xFF) + (float)(255 - (rgb & 0xFF)) * k);
        return r << 16 | g << 8 | b;
    }

    private static void drawBeam(WorldRenderer wr, float[] x) {
        float dx = x[3] - x[0];
        float dy = x[4] - x[1];
        float dz = x[5] - x[2];
        float len = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        float mz = (x[2] + x[5]) * 0.5f;
        float my = (x[1] + x[4]) * 0.5f;
        float sx = dy * mz - dz * my;
        float mx = (x[0] + x[3]) * 0.5f;
        float sy = dz * mx - dx * mz;
        float sz = dx * my - dy * mx;
        float l = (float)Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (l < 1.0E-6f || len < 1.0E-6f) {
            return;
        }
        float h = x[6] * 0.5f / l;
        sx *= h;
        sy *= h;
        sz *= h;
        float e = x[6] * 0.5f / len;
        float ex = dx * e;
        float ey = dy * e;
        float ez = dz * e;
        for (int j = 0; j < ALONG.length - 1; ++j) {
            float[] p0 = WeaponFx.alongPoint(x, j, ex, ey, ez);
            float[] p1 = WeaponFx.alongPoint(x, j + 1, ex, ey, ez);
            float g0 = ALONG_WEIGHT[j];
            float g1 = ALONG_WEIGHT[j + 1];
            for (int k = 0; k < ACROSS.length - 1; ++k) {
                float a0 = ACROSS[k];
                float a1 = ACROSS[k + 1];
                float w0 = WEIGHT[k];
                float w1 = WEIGHT[k + 1];
                wr.func_181662_b((double)(p0[0] + sx * a0), (double)(p0[1] + sy * a0), (double)(p0[2] + sz * a0)).func_181666_a(x[7] * w0 * g0, x[8] * w0 * g0, x[9] * w0 * g0, 0.0f).func_181675_d();
                wr.func_181662_b((double)(p1[0] + sx * a0), (double)(p1[1] + sy * a0), (double)(p1[2] + sz * a0)).func_181666_a(x[7] * w0 * g1, x[8] * w0 * g1, x[9] * w0 * g1, 0.0f).func_181675_d();
                wr.func_181662_b((double)(p1[0] + sx * a1), (double)(p1[1] + sy * a1), (double)(p1[2] + sz * a1)).func_181666_a(x[7] * w1 * g1, x[8] * w1 * g1, x[9] * w1 * g1, 0.0f).func_181675_d();
                wr.func_181662_b((double)(p0[0] + sx * a1), (double)(p0[1] + sy * a1), (double)(p0[2] + sz * a1)).func_181666_a(x[7] * w1 * g0, x[8] * w1 * g0, x[9] * w1 * g0, 0.0f).func_181675_d();
            }
        }
    }

    private static float[] alongPoint(float[] x, int j, float ex, float ey, float ez) {
        float[] p = ALONG_POINTS[j];
        if (j == 0) {
            p[0] = x[0] - ex;
            p[1] = x[1] - ey;
            p[2] = x[2] - ez;
        } else if (j == 1) {
            p[0] = x[0];
            p[1] = x[1];
            p[2] = x[2];
        } else if (j == 2) {
            p[0] = x[3];
            p[1] = x[4];
            p[2] = x[5];
        } else {
            p[0] = x[3] + ex;
            p[1] = x[4] + ey;
            p[2] = x[5] + ez;
        }
        return p;
    }

    private void drawTrail(WorldRenderer wr, Trail t, long now) {
        if (t.size < 2) {
            return;
        }
        int prev = t.head;
        float prevFade = WeaponFx.fade(t, prev, now);
        for (int j = 1; j < t.size; ++j) {
            int i = (t.head - j + 64) % 64;
            float f = WeaponFx.fade(t, i, now);
            if (prevFade <= 0.0f) break;
            float r0 = t.r * prevFade;
            float g0 = t.g * prevFade;
            float b0 = t.b * prevFade;
            float r1 = t.r * f;
            float g1 = t.g * f;
            float b1 = t.b * f;
            float[] tp = t.tip[prev];
            float[] bp = t.base[prev];
            float[] ti = t.tip[i];
            float[] bi = t.base[i];
            wr.func_181662_b((double)bp[0], (double)bp[1], (double)bp[2]).func_181666_a(0.0f, 0.0f, 0.0f, 0.0f).func_181675_d();
            wr.func_181662_b((double)tp[0], (double)tp[1], (double)tp[2]).func_181666_a(r0, g0, b0, 0.0f).func_181675_d();
            wr.func_181662_b((double)ti[0], (double)ti[1], (double)ti[2]).func_181666_a(r1, g1, b1, 0.0f).func_181675_d();
            wr.func_181662_b((double)bi[0], (double)bi[1], (double)bi[2]).func_181666_a(0.0f, 0.0f, 0.0f, 0.0f).func_181675_d();
            prev = i;
            prevFade = f;
        }
    }

    private static float fade(Trail t, int i, long now) {
        float age = (float)(now - t.time[i]) / 1.0E9f;
        float k = 1.0f - age / t.life;
        return k <= 0.0f ? 0.0f : k * k * t.strength;
    }

    private void sortByDepth() {
        for (int i = 1; i < this.count; ++i) {
            Particle p = this.live[i];
            float d = this.depth(p);
            for (int j = i - 1; j >= 0 && this.depth(this.live[j]) > d; --j) {
                this.live[j + 1] = this.live[j];
            }
            this.live[j + 1] = p;
        }
    }

    private float depth(Particle p) {
        float dx = (float)(p.x - this.ex);
        float dy = (float)(p.y - this.ey);
        float dz = (float)(p.z - this.ez);
        float[] m = this.turn.m;
        return m[2] * dx + m[6] * dy + m[10] * dz;
    }

    private static DynamicTexture makeAtlas() {
        int cell;
        DynamicTexture tex = new DynamicTexture(128, 256);
        int[] data = tex.func_110565_c();
        int cellSize = 64;
        for (cell = 6; cell < 8; ++cell) {
            int ox = cell % 2 * cellSize;
            int oy = cell / 2 * cellSize;
            float bend = cell == 7 ? 0.22f : 0.0f;
            for (int y = 0; y < cellSize; ++y) {
                for (int x = 0; x < cellSize; ++x) {
                    float px = ((float)x + 0.5f) / (float)cellSize * 2.0f - 1.0f;
                    float py = ((float)y + 0.5f) / (float)cellSize * 2.0f - 1.0f;
                    float mid = bend * (1.0f - py * py);
                    float along = (py + 0.9f) / 1.8f;
                    float w = along <= 0.0f || along >= 1.0f ? 0.0f : 0.46f * (float)Math.pow(Math.sin(Math.PI * Math.pow(along, 0.8)), 0.85);
                    float d = Math.abs(px - mid);
                    float a = w <= 0.0f ? 0.0f : 1.0f - WeaponFx.smooth(w - 0.06f, w + 0.02f, d);
                    float rib = 1.0f - WeaponFx.smooth(0.0f, 0.05f, d);
                    float vein = (float)Math.pow(Math.abs(Math.sin((double)(d * 1.4f + py) * 9.0)), 14.0) * 0.5f;
                    float lum = 0.95f - 0.25f * rib - 0.15f * vein;
                    int av = Math.round(Math.max(0.0f, Math.min(1.0f, a)) * 255.0f);
                    int lv = Math.round(Math.max(0.0f, Math.min(1.0f, a * lum)) * 255.0f);
                    data[(oy + y) * 128 + ox + x] = av << 24 | lv << 16 | lv << 8 | lv;
                }
            }
        }
        for (cell = 0; cell < 4; ++cell) {
            Random r = new Random(4410L + (long)cell * 7919L);
            float[] lobes = new float[12];
            for (int i = 0; i < lobes.length; ++i) {
                lobes[i] = r.nextFloat();
            }
            int ox = cell % 2 * cellSize;
            int oy = cell / 2 * cellSize;
            for (int y = 0; y < cellSize; ++y) {
                for (int x = 0; x < cellSize; ++x) {
                    float px = ((float)x + 0.5f) / (float)cellSize * 2.0f - 1.0f;
                    float py = ((float)y + 0.5f) / (float)cellSize * 2.0f - 1.0f;
                    float d = (float)Math.sqrt(px * px + py * py);
                    float ang = (float)Math.atan2(py, px);
                    float edge = 0.78f;
                    for (int k = 0; k < 4; ++k) {
                        edge += 0.07f * (float)Math.sin(ang * (float)(k + 2) + lobes[k] * 6.28f) * lobes[4 + k];
                    }
                    float f = 1.0f - WeaponFx.smooth(0.15f * edge, edge, d);
                    float n = 0.65f + 0.35f * (float)(Math.sin((double)px * 7.1 + (double)lobes[8] * 6.0) * Math.sin((double)py * 6.3 + (double)lobes[9] * 6.0) + 0.5 * Math.sin((double)(px + py) * 11.0 + (double)lobes[10] * 6.0)) / 1.5f;
                    float a = Math.max(0.0f, Math.min(1.0f, f * n));
                    int av = Math.round(a * 255.0f);
                    data[(oy + y) * 128 + ox + x] = av << 24 | av << 16 | av << 8 | av;
                }
            }
        }
        tex.func_110564_a();
        GlStateManager.func_179144_i((int)tex.func_110552_b());
        GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)10496);
        GL11.glTexParameteri((int)3553, (int)10243, (int)10496);
        return tex;
    }

    private static float smooth(float a, float b, float x) {
        float t = Math.max(0.0f, Math.min(1.0f, (x - a) / (b - a)));
        return t * t * (3.0f - 2.0f * t);
    }

    void release() {
        if (this.atlas != null) {
            this.atlas.func_147631_c();
            this.atlas = null;
        }
    }

    static {
        WeaponFx.EYE.rightX = 1.0;
        WeaponFx.EYE.upY = 1.0;
        WeaponFx.EYE.forwardZ = -1.0;
        HERE = new float[1][14];
        shimmerFrame = -2305843009213693952L;
        testShimmer = 1.0f;
        ACROSS = new float[]{-1.0f, -0.42f, 0.0f, 0.42f, 1.0f};
        WEIGHT = new float[]{0.0f, 0.42f, 1.0f, 0.42f, 0.0f};
        MODELVIEW = BufferUtils.createFloatBuffer((int)16);
        MV = new Mat4();
        ALONG = new float[]{-1.0f, 0.0f, 1.0f, 2.0f};
        ALONG_WEIGHT = new float[]{0.0f, 1.0f, 1.0f, 0.0f};
        ALONG_POINTS = new float[4][3];
    }

    private static final class Trail {
        static final int SAMPLES = 64;
        final float[][] tip = new float[64][3];
        final float[][] base = new float[64][3];
        final long[] time = new long[64];
        int head;
        int size;
        float r;
        float g;
        float b;
        float strength;
        float life;

        private Trail() {
        }
    }

    private static final class Particle {
        double x;
        double y;
        double z;
        float vx;
        float vy;
        float vz;
        float px;
        float py;
        float pz;
        float age;
        float life;
        float size;
        float grow;
        float angle;
        float spin;
        float r;
        float g;
        float b;
        float a;
        Kind kind;
        int variant;

        private Particle() {
        }
    }

    static enum Kind {
        SMOKE,
        SPARK,
        MOTE,
        EMBER,
        MIST,
        GLINT,
        DUST,
        LEAF;

    }
}


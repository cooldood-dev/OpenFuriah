/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.client.renderer.EntityRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.EnumSkyBlock
 *  net.minecraft.world.World
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.module.ambience.FogCapture;
import com.furiah.visuals.module.sky.SkyModule;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.WeaponShader;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

final class WeaponLight {
    private static Field lightmapField;
    private static boolean looked;
    final float[] light = new float[]{1.0f, 1.0f, 1.0f};
    final float[] up = new float[]{0.0f, 1.0f, 0.0f};
    final float[] sunDir = new float[]{0.0f, 1.0f, 0.0f};
    float sun;
    final float[] sky = new float[3];
    final float[] horizon = new float[3];
    final float[] ground = new float[3];
    private final float[] target = new float[3];
    private final float[] skyColors = new float[6];
    private boolean started;
    private final Mat4 view = new Mat4();
    private final float[] tmp = new float[4];
    final float[] item0 = new float[]{0.0f, 1.0f, 0.0f};
    final float[] item1 = new float[]{0.0f, 1.0f, 0.0f};
    private static final float[] L0;
    private static final float[] L1;
    private final Mat4 itemTurn = new Mat4();
    private long envFrame = Long.MIN_VALUE;
    private float envPt;
    private float envPitch;
    private float envYaw;
    private World envWorld;
    private float sunOpen;
    private static final long SKY_MS = 500L;
    private static final float[] SKY_COLOR;
    private static long skyAt;
    private static World skyWorld;
    private static boolean skyFlash;

    WeaponLight() {
    }

    private static float[] unit(float x, float y, float z) {
        float l = (float)Math.sqrt(x * x + y * y + z * z);
        return new float[]{x / l, y / l, z / l};
    }

    private void itemLights() {
        this.itemTurn.direction(L0[0], L0[1], L0[2], this.item0);
        this.itemTurn.direction(L1[0], L1[1], L1[2], this.item1);
        Mat4.normalize(this.item0);
        Mat4.normalize(this.item1);
    }

    void updateFirstPerson(Minecraft mc, float pt, float dt) {
        Entity e = mc.func_175606_aa();
        if (e == null || mc.field_71441_e == null) {
            this.defaults();
            return;
        }
        BlockPos pos = new BlockPos(e.field_70165_t, e.field_70163_u + (double)e.func_70047_e(), e.field_70161_v);
        int combined = mc.field_71441_e.func_175626_b(pos, 0);
        WeaponLight.lightColor(mc, combined, this.target);
        this.smooth(dt);
        float pitch = e.field_70127_C + (e.field_70125_A - e.field_70127_C) * pt;
        float yaw = e.field_70126_B + (e.field_70177_z - e.field_70126_B) * pt;
        this.environment(mc, e, pt, pitch, yaw);
        this.itemTurn.identity().rotate(pitch, 1.0f, 0.0f, 0.0f).rotate(yaw, 0.0f, 1.0f, 0.0f);
        this.itemLights();
    }

    void updateEntity(Minecraft mc, Entity holder, float pt, float viewPitch, float viewYaw) {
        if (mc.field_71441_e == null) {
            this.defaults();
            return;
        }
        WeaponLight.lightColor(mc, holder.func_70070_b(pt), this.light);
        this.started = true;
        long frame = FxFrame.currentFrame();
        if (frame != this.envFrame || pt != this.envPt || viewPitch != this.envPitch || viewYaw != this.envYaw || mc.field_71441_e != this.envWorld) {
            Entity viewer = mc.func_175606_aa();
            this.environment(mc, viewer != null ? viewer : holder, pt, viewPitch, viewYaw);
            this.itemTurn.set(this.view);
            this.itemLights();
            this.envFrame = frame;
            this.envPt = pt;
            this.envPitch = viewPitch;
            this.envYaw = viewYaw;
            this.envWorld = mc.field_71441_e;
        }
        this.sun = this.sunUnder((World)mc.field_71441_e, holder);
    }

    void studio(float pitch, float yaw) {
        this.light[2] = 1.0f;
        this.light[1] = 1.0f;
        this.light[0] = 1.0f;
        this.started = true;
        this.envFrame = Long.MIN_VALUE;
        this.view.identity().rotate(pitch, 1.0f, 0.0f, 0.0f).rotate(yaw + 180.0f, 0.0f, 1.0f, 0.0f);
        this.view.direction(0.0f, 1.0f, 0.0f, this.up);
        Mat4.set(this.sky, 0.62f, 0.66f, 0.78f);
        Mat4.set(this.horizon, 0.42f, 0.4f, 0.48f);
        Mat4.set(this.ground, 0.12f, 0.11f, 0.13f);
        this.view.direction(-0.4f, 0.8f, 0.45f, this.sunDir);
        Mat4.normalize(this.sunDir);
        this.sun = 0.35f;
        this.itemTurn.identity().rotate(-30.0f, 0.0f, 1.0f, 0.0f).rotate(165.0f, 1.0f, 0.0f, 0.0f);
        this.itemLights();
    }

    private void defaults() {
        this.envFrame = Long.MIN_VALUE;
        this.light[2] = 1.0f;
        this.light[1] = 1.0f;
        this.light[0] = 1.0f;
        Mat4.set(this.up, 0.0f, 1.0f, 0.0f);
        Mat4.set(this.sky, 0.55f, 0.65f, 0.85f);
        Mat4.set(this.horizon, 0.7f, 0.78f, 0.9f);
        Mat4.set(this.ground, 0.2f, 0.18f, 0.16f);
        this.sun = 0.0f;
    }

    private void smooth(float dt) {
        if (!this.started) {
            System.arraycopy(this.target, 0, this.light, 0, 3);
            this.started = true;
            return;
        }
        if (dt <= 0.0f) {
            return;
        }
        float k = 1.0f - (float)Math.exp(-dt / 0.12f);
        for (int i = 0; i < 3; ++i) {
            int n = i;
            this.light[n] = this.light[n] + (this.target[i] - this.light[i]) * k;
        }
    }

    private static void lightColor(Minecraft mc, int combined, float[] out) {
        int sky = combined >> 20 & 0xF;
        int block = combined >> 4 & 0xF;
        int[] map = WeaponLight.lightmap(mc.field_71460_t);
        if (map != null && map.length >= 256) {
            int c = map[sky * 16 + block];
            out[0] = (float)(c >> 16 & 0xFF) / 255.0f;
            out[1] = (float)(c >> 8 & 0xFF) / 255.0f;
            out[2] = (float)(c & 0xFF) / 255.0f;
        } else {
            float v = (float)Math.max(sky, block) / 15.0f;
            out[1] = out[2] = 0.05f + 0.95f * v * v;
            out[0] = out[2];
        }
    }

    private static int[] lightmap(EntityRenderer r) {
        if (!looked) {
            looked = true;
            try {
                lightmapField = ReflectionHelper.findField(EntityRenderer.class, (String[])new String[]{"lightmapColors", "field_78504_Q"});
            }
            catch (RuntimeException e) {
                lightmapField = null;
                FuriahsVisuals.LOG.warn("The lightmap could not be read; weapons are lit by the light level instead");
            }
        }
        if (lightmapField == null) {
            return null;
        }
        try {
            return (int[])lightmapField.get(r);
        }
        catch (IllegalAccessException | RuntimeException e) {
            return null;
        }
    }

    private void environment(Minecraft mc, Entity e, float pt, float pitch, float yaw) {
        int i;
        float k;
        boolean hasSky;
        WorldClient w = mc.field_71441_e;
        this.view.identity().rotate(pitch, 1.0f, 0.0f, 0.0f).rotate(yaw + 180.0f, 0.0f, 1.0f, 0.0f);
        this.view.direction(0.0f, 1.0f, 0.0f, this.up);
        FogCapture.color(this.horizon);
        boolean bl = hasSky = !w.field_73011_w.func_177495_o();
        if (hasSky) {
            WeaponLight.skyColor((World)w, e, pt, this.sky);
        } else {
            System.arraycopy(this.horizon, 0, this.sky, 0, 3);
        }
        SkyModule skies = FuriahsVisuals.instance.getSky();
        float f = k = skies == null ? 0.0f : skies.reflectionColors(this.skyColors);
        if (k > 0.0f) {
            for (i = 0; i < 3; ++i) {
                int n = i;
                this.sky[n] = this.sky[n] + (this.skyColors[i] - this.sky[i]) * k;
                int n2 = i;
                this.horizon[n2] = this.horizon[n2] + (this.skyColors[3 + i] - this.horizon[i]) * k * 0.6f;
            }
        }
        for (i = 0; i < 3; ++i) {
            this.ground[i] = this.horizon[i] * 0.28f + 0.035f;
        }
        float angle = w.func_72826_c(pt) * (float)Math.PI * 2.0f;
        float sx = -MathHelper.func_76126_a((float)angle);
        float sy = MathHelper.func_76134_b((float)angle);
        this.view.direction(sx, sy, 0.0f, this.sunDir);
        Mat4.normalize(this.sunDir);
        float day = hasSky ? MathHelper.func_76131_a((float)(sy * 2.5f + 0.25f), (float)0.0f, (float)1.0f) : 0.0f;
        float rain = w.func_72867_j(pt);
        this.sunOpen = day * (1.0f - rain * 0.9f);
        this.sun = this.sunUnder((World)w, e);
    }

    private static void skyColor(World w, Entity e, float pt, float[] out) {
        boolean flash;
        long now = System.currentTimeMillis();
        boolean bl = flash = w.func_175658_ac() > 0;
        if (w != skyWorld || now - skyAt >= 500L || flash || skyFlash) {
            Vec3 s = w.func_72833_a(e, pt);
            WeaponLight.SKY_COLOR[0] = (float)s.field_72450_a;
            WeaponLight.SKY_COLOR[1] = (float)s.field_72448_b;
            WeaponLight.SKY_COLOR[2] = (float)s.field_72449_c;
            skyAt = now;
            skyWorld = w;
            skyFlash = flash;
        }
        System.arraycopy(SKY_COLOR, 0, out, 0, 3);
    }

    private float sunUnder(World w, Entity e) {
        if (this.sunOpen <= 0.0f) {
            return 0.0f;
        }
        int skyLight = w.func_175642_b(EnumSkyBlock.SKY, new BlockPos(e.field_70165_t, e.field_70163_u + (double)e.func_70047_e(), e.field_70161_v));
        return this.sunOpen * ((float)skyLight / 15.0f);
    }

    void apply(WeaponShader.Program p) {
        p.set3f("uLight", this.light[0], this.light[1], this.light[2]);
        p.set3f("uUp", this.up[0], this.up[1], this.up[2]);
        p.set3f("uSunDir", this.sunDir[0], this.sunDir[1], this.sunDir[2]);
        p.set1f("uSun", this.sun);
        p.set3f("uSky", this.sky[0], this.sky[1], this.sky[2]);
        p.set3f("uHorizon", this.horizon[0], this.horizon[1], this.horizon[2]);
        p.set3f("uGround", this.ground[0], this.ground[1], this.ground[2]);
    }

    void applyPixel(WeaponShader.Program p) {
        p.set3f("uLight", this.light[0], this.light[1], this.light[2]);
        p.set3f("uL0", this.item0[0], this.item0[1], this.item0[2]);
        p.set3f("uL1", this.item1[0], this.item1[1], this.item1[2]);
    }

    float brightness() {
        return (this.light[0] + this.light[1] + this.light[2]) / 3.0f;
    }

    static {
        L0 = WeaponLight.unit(0.2f, 1.0f, -0.7f);
        L1 = WeaponLight.unit(-0.2f, 1.0f, 0.7f);
        SKY_COLOR = new float[3];
    }
}


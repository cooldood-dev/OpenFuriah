/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.ActiveRenderInfo
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 */
package com.furiah.visuals.hud;

import java.lang.reflect.Field;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public final class ScreenProjection {
    private static boolean looked;
    private static boolean ok;
    private static Field modelview;
    private static Field projection;
    private static Field viewport;
    private static final float[] MV;
    private static final float[] P;

    private ScreenProjection() {
    }

    private static boolean lookUp() {
        if (!looked) {
            looked = true;
            try {
                modelview = ReflectionHelper.findField(ActiveRenderInfo.class, (String[])new String[]{"MODELVIEW", "field_178812_b"});
                projection = ReflectionHelper.findField(ActiveRenderInfo.class, (String[])new String[]{"PROJECTION", "field_178813_c"});
                viewport = ReflectionHelper.findField(ActiveRenderInfo.class, (String[])new String[]{"VIEWPORT", "field_178814_a"});
                ok = true;
            }
            catch (RuntimeException e) {
                ok = false;
            }
        }
        return ok;
    }

    public static boolean project(double x, double y, double z, float[] out) {
        if (!ScreenProjection.lookUp()) {
            return false;
        }
        try {
            FloatBuffer mv = (FloatBuffer)modelview.get(null);
            FloatBuffer pr = (FloatBuffer)projection.get(null);
            IntBuffer vp = (IntBuffer)viewport.get(null);
            for (int i = 0; i < 16; ++i) {
                ScreenProjection.MV[i] = mv.get(i);
                ScreenProjection.P[i] = pr.get(i);
            }
            RenderManager rm = Minecraft.func_71410_x().func_175598_ae();
            float rx = (float)(x - rm.field_78730_l);
            float ry = (float)(y - rm.field_78731_m);
            float rz = (float)(z - rm.field_78728_n);
            float ex = MV[0] * rx + MV[4] * ry + MV[8] * rz + MV[12];
            float ey = MV[1] * rx + MV[5] * ry + MV[9] * rz + MV[13];
            float ez = MV[2] * rx + MV[6] * ry + MV[10] * rz + MV[14];
            float ew = MV[3] * rx + MV[7] * ry + MV[11] * rz + MV[15];
            float cx = P[0] * ex + P[4] * ey + P[8] * ez + P[12] * ew;
            float cy = P[1] * ex + P[5] * ey + P[9] * ez + P[13] * ew;
            float cw = P[3] * ex + P[7] * ey + P[11] * ez + P[15] * ew;
            if (cw <= 1.0E-4f) {
                return false;
            }
            float nx = cx / cw;
            float ny = cy / cw;
            int vx = vp.get(0);
            int vy = vp.get(1);
            int vw = vp.get(2);
            int vh = vp.get(3);
            int height = Minecraft.func_71410_x().field_71440_d;
            out[0] = (float)vx + (nx + 1.0f) / 2.0f * (float)vw;
            out[1] = (float)height - ((float)vy + (ny + 1.0f) / 2.0f * (float)vh);
            return true;
        }
        catch (IllegalAccessException | RuntimeException e) {
            ok = false;
            return false;
        }
    }

    public static float fieldOfView() {
        if (!ScreenProjection.lookUp()) {
            return Float.NaN;
        }
        try {
            FloatBuffer pr = (FloatBuffer)projection.get(null);
            float p5 = pr.get(5);
            return p5 <= 1.0E-6f ? Float.NaN : (float)Math.toDegrees(2.0 * Math.atan(1.0 / (double)p5));
        }
        catch (IllegalAccessException | RuntimeException e) {
            return Float.NaN;
        }
    }

    static {
        MV = new float[16];
        P = new float[16];
    }
}


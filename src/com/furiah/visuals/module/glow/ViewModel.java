/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.renderer.EntityRenderer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.ItemRenderer
 *  net.minecraft.item.ItemMap
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.MathHelper
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 *  org.lwjgl.BufferUtils
 */
package com.furiah.visuals.module.glow;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.BufferUtils;

final class ViewModel {
    private static Field itemToRender;
    private static Field equipped;
    private static Field prevEquipped;
    private static boolean looked;
    private static boolean available;
    private static final double[] POINT;
    private static Method fovModifier;
    private static Method hurtCamera;
    private static Method viewBobbing;
    private static Field farPlane;
    private static Field renderHandFlag;
    private static Field debugView;
    private static boolean cameraLooked;
    private static boolean cameraAvailable;
    private static final FloatBuffer MATRIX;

    private ViewModel() {
    }

    private static void lookUpCamera(Minecraft mc) {
        if (cameraLooked) {
            return;
        }
        cameraLooked = true;
        try {
            EntityRenderer er = mc.field_71460_t;
            fovModifier = ReflectionHelper.findMethod(EntityRenderer.class, (Object)er, (String[])new String[]{"getFOVModifier", "func_78481_a"}, (Class[])new Class[]{Float.TYPE, Boolean.TYPE});
            hurtCamera = ReflectionHelper.findMethod(EntityRenderer.class, (Object)er, (String[])new String[]{"hurtCameraEffect", "func_78482_e"}, (Class[])new Class[]{Float.TYPE});
            viewBobbing = ReflectionHelper.findMethod(EntityRenderer.class, (Object)er, (String[])new String[]{"setupViewBobbing", "func_78475_f"}, (Class[])new Class[]{Float.TYPE});
            farPlane = ReflectionHelper.findField(EntityRenderer.class, (String[])new String[]{"farPlaneDistance", "field_78530_s"});
            renderHandFlag = ReflectionHelper.findField(EntityRenderer.class, (String[])new String[]{"renderHand", "field_175074_C"});
            debugView = ReflectionHelper.findField(EntityRenderer.class, (String[])new String[]{"debugView", "field_175078_W"});
            cameraAvailable = true;
        }
        catch (RuntimeException e) {
            cameraAvailable = false;
        }
    }

    static boolean handEnabled(Minecraft mc) {
        ViewModel.lookUpCamera(mc);
        if (!cameraAvailable) {
            return false;
        }
        try {
            return renderHandFlag.getBoolean(mc.field_71460_t) && !debugView.getBoolean(mc.field_71460_t);
        }
        catch (IllegalAccessException | RuntimeException e) {
            return false;
        }
    }

    static boolean pushHandCamera(Minecraft mc, float partialTicks) {
        float far;
        float fov;
        ViewModel.lookUpCamera(mc);
        if (!cameraAvailable) {
            return false;
        }
        EntityRenderer er = mc.field_71460_t;
        try {
            fov = ((Float)fovModifier.invoke(er, Float.valueOf(partialTicks), false)).floatValue();
            far = farPlane.getFloat(er) * 2.0f;
        }
        catch (ReflectiveOperationException | RuntimeException e) {
            cameraAvailable = false;
            return false;
        }
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179096_D();
        ViewModel.perspective(fov, (float)mc.field_71443_c / (float)Math.max(1, mc.field_71440_d), 0.05f, far);
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        GlStateManager.func_179096_D();
        try {
            hurtCamera.invoke(er, Float.valueOf(partialTicks));
            if (mc.field_71474_y.field_74336_f) {
                viewBobbing.invoke(er, Float.valueOf(partialTicks));
            }
        }
        catch (ReflectiveOperationException | RuntimeException e) {
            cameraAvailable = false;
        }
        return true;
    }

    static void popHandCamera() {
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179121_F();
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179121_F();
        GlStateManager.func_179128_n((int)5888);
    }

    private static void perspective(float fovY, float aspect, float near, float far) {
        float f = (float)(1.0 / Math.tan(Math.toRadians(fovY) / 2.0));
        MATRIX.clear();
        MATRIX.put(f / aspect).put(0.0f).put(0.0f).put(0.0f);
        MATRIX.put(0.0f).put(f).put(0.0f).put(0.0f);
        MATRIX.put(0.0f).put(0.0f).put((far + near) / (near - far)).put(-1.0f);
        MATRIX.put(0.0f).put(0.0f).put(2.0f * far * near / (near - far)).put(0.0f);
        MATRIX.flip();
        GlStateManager.func_179110_a((FloatBuffer)MATRIX);
    }

    private static void lookUp() {
        if (looked) {
            return;
        }
        looked = true;
        try {
            itemToRender = ReflectionHelper.findField(ItemRenderer.class, (String[])new String[]{"itemToRender", "field_78453_b"});
            equipped = ReflectionHelper.findField(ItemRenderer.class, (String[])new String[]{"equippedProgress", "field_78454_c"});
            prevEquipped = ReflectionHelper.findField(ItemRenderer.class, (String[])new String[]{"prevEquippedProgress", "field_78451_d"});
            available = true;
        }
        catch (RuntimeException e) {
            available = false;
        }
    }

    static ItemStack stack(Minecraft mc) {
        ViewModel.lookUp();
        if (available) {
            try {
                return (ItemStack)itemToRender.get(mc.func_175597_ag());
            }
            catch (IllegalAccessException | RuntimeException exception) {
                // empty catch block
            }
        }
        return mc.field_71439_g == null ? null : mc.field_71439_g.func_70694_bm();
    }

    static float lowered(Minecraft mc, float partialTicks) {
        ViewModel.lookUp();
        if (!available) {
            return 0.0f;
        }
        try {
            ItemRenderer r = mc.func_175597_ag();
            float prev = prevEquipped.getFloat(r);
            float now = equipped.getFloat(r);
            return 1.0f - (prev + (now - prev) * partialTicks);
        }
        catch (IllegalAccessException | RuntimeException e) {
            return 0.0f;
        }
    }

    static boolean switching(Minecraft mc) {
        ViewModel.lookUp();
        if (!available) {
            return false;
        }
        try {
            ItemRenderer r = mc.func_175597_ag();
            return equipped.getFloat(r) < 1.0f || prevEquipped.getFloat(r) < 1.0f;
        }
        catch (IllegalAccessException | RuntimeException e) {
            return false;
        }
    }

    static double[] center(Minecraft mc, float pt) {
        double z;
        double y;
        double x;
        EntityPlayerSP p = mc.field_71439_g;
        double[] out = POINT;
        if (p == null) {
            out[0] = 0.5;
            out[1] = -0.5;
            out[2] = -0.75;
            return out;
        }
        ItemStack held = ViewModel.stack(mc);
        float down = ViewModel.lowered(mc, pt);
        float swing = p.func_70678_g(pt);
        float root = MathHelper.func_76129_c((float)swing);
        float pi = (float)Math.PI;
        if (held == null) {
            x = 0.58 - 0.3 * (double)MathHelper.func_76126_a((float)(root * pi));
            y = -0.6 + 0.4 * (double)MathHelper.func_76126_a((float)(root * pi * 2.0f)) - 0.6 * (double)down;
            z = -0.72 - 0.4 * (double)MathHelper.func_76126_a((float)(swing * pi));
        } else if (held.func_77973_b() instanceof ItemMap) {
            x = 0.0;
            y = -0.34 - 0.5 * (double)down;
            z = -0.7;
        } else if (p.func_71052_bv() > 0) {
            switch (held.func_77975_n()) {
                case EAT: 
                case DRINK: {
                    x = 0.3;
                    y = -0.4;
                    break;
                }
                case BOW: {
                    x = 0.32;
                    y = -0.34;
                    break;
                }
                case BLOCK: {
                    x = 0.4;
                    y = -0.44;
                    break;
                }
                default: {
                    x = 0.46;
                    y = -0.44;
                }
            }
            z = -0.74;
        } else {
            x = 0.6 - 0.4 * (double)MathHelper.func_76126_a((float)(root * pi));
            y = -0.22 + 0.2 * (double)MathHelper.func_76126_a((float)(root * pi * 2.0f)) - 0.6 * (double)down;
            z = -0.84 - 0.2 * (double)MathHelper.func_76126_a((float)(swing * pi));
        }
        float armPitch = p.field_71164_i + (p.field_71155_g - p.field_71164_i) * pt;
        float armYaw = p.field_71163_h + (p.field_71154_f - p.field_71163_h) * pt;
        float pitch = p.field_70127_C + (p.field_70125_A - p.field_70127_C) * pt;
        float yaw = p.field_70126_B + (p.field_70177_z - p.field_70126_B) * pt;
        double ax = Math.toRadians((pitch - armPitch) * 0.1f);
        double ay = Math.toRadians((yaw - armYaw) * 0.1f);
        double cy = Math.cos(ay);
        double sy = Math.sin(ay);
        double x1 = x * cy + z * sy;
        double z1 = -x * sy + z * cy;
        double cx = Math.cos(ax);
        double sx = Math.sin(ax);
        double y2 = y * cx - z1 * sx;
        double z2 = y * sx + z1 * cx;
        out[0] = x1;
        out[1] = y2;
        out[2] = z2;
        return out;
    }

    static {
        POINT = new double[3];
        MATRIX = BufferUtils.createFloatBuffer((int)16);
    }
}


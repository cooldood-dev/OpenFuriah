/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL14
 */
package com.furiah.visuals.hud;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.OptiFineCompat;
import java.lang.reflect.Field;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

public final class HudGl {
    private static final int FIRST_CHECKS = 30;
    private static final long CHECK_MS = 2000L;
    private static boolean looked;
    private static Field tracker;
    private static int checks;
    private static long nextCheck;
    private static boolean askDriver;
    private static Field shadeRecord;
    private static boolean shadeLooked;

    private HudGl() {
    }

    public static int program() {
        if (askDriver || OptiFineCompat.shadersActive()) {
            return GL11.glGetInteger((int)35725);
        }
        int known = HudGl.known();
        long now = System.currentTimeMillis();
        if (checks < 30 || now >= nextCheck) {
            ++checks;
            nextCheck = now + 2000L;
            int real = GL11.glGetInteger((int)35725);
            if (real != known) {
                askDriver = true;
                FuriahsVisuals.LOG.info("UI: the HUD's shader program is asked from the driver from now on (expected {}, found {})", new Object[]{known, real});
                return real;
            }
        }
        return known;
    }

    public static void bindTexture(int id) {
        GL11.glBindTexture((int)3553, (int)id);
        GlStateManager.func_179144_i((int)id);
    }

    public static void set(int cap, boolean on) {
        if (on) {
            GL11.glEnable((int)cap);
        } else {
            GL11.glDisable((int)cap);
        }
        switch (cap) {
            case 3042: {
                if (on) {
                    GlStateManager.func_179147_l();
                    break;
                }
                GlStateManager.func_179084_k();
                break;
            }
            case 2929: {
                if (on) {
                    GlStateManager.func_179126_j();
                    break;
                }
                GlStateManager.func_179097_i();
                break;
            }
            case 3008: {
                if (on) {
                    GlStateManager.func_179141_d();
                    break;
                }
                GlStateManager.func_179118_c();
                break;
            }
            case 3553: {
                if (on) {
                    GlStateManager.func_179098_w();
                    break;
                }
                GlStateManager.func_179090_x();
                break;
            }
            case 2896: {
                if (on) {
                    GlStateManager.func_179145_e();
                    break;
                }
                GlStateManager.func_179140_f();
                break;
            }
        }
    }

    public static int recordedShadeModel() {
        if (!shadeLooked) {
            shadeLooked = true;
            for (String name : new String[]{"activeShadeModel", "field_179173_q"}) {
                try {
                    Field f = GlStateManager.class.getDeclaredField(name);
                    f.setAccessible(true);
                    f.getInt(null);
                    shadeRecord = f;
                    break;
                }
                catch (ReflectiveOperationException | RuntimeException exception) {
                }
            }
        }
        if (shadeRecord != null) {
            try {
                return shadeRecord.getInt(null);
            }
            catch (IllegalAccessException | RuntimeException e) {
                shadeRecord = null;
            }
        }
        return 7424;
    }

    public static void colorMask(boolean on) {
        GL11.glColorMask((boolean)on, (boolean)on, (boolean)on, (boolean)on);
        GlStateManager.func_179135_a((boolean)on, (boolean)on, (boolean)on, (boolean)on);
    }

    public static void depthMask(boolean on) {
        GL11.glDepthMask((boolean)on);
        GlStateManager.func_179132_a((boolean)on);
    }

    public static void blendFunc(int src, int dst, int srcAlpha, int dstAlpha) {
        GL14.glBlendFuncSeparate((int)src, (int)dst, (int)srcAlpha, (int)dstAlpha);
        GlStateManager.func_179120_a((int)src, (int)dst, (int)srcAlpha, (int)dstAlpha);
    }

    public static String describeState() {
        try {
            return "program " + GL11.glGetInteger((int)35725) + " (known " + HudGl.known() + "), blend " + GL11.glIsEnabled((int)3042) + " " + GL11.glGetInteger((int)32969) + "/" + GL11.glGetInteger((int)32968) + ", depth test " + GL11.glIsEnabled((int)2929) + " mask " + GL11.glGetBoolean((int)2930) + " func " + GL11.glGetInteger((int)2932) + ", alpha test " + GL11.glIsEnabled((int)3008) + ", texture unit " + (GL11.glGetInteger((int)34016) - 33984) + " 2D " + GL11.glIsEnabled((int)3553) + " bound " + GL11.glGetInteger((int)32873);
        }
        catch (LinkageError | RuntimeException e) {
            return "unknown (" + e + ")";
        }
    }

    private static int known() {
        if (!looked) {
            looked = true;
            try {
                Class<?> c = Class.forName("net.labymod.core.laby3d.opengl.GlStateTracker", false, HudGl.class.getClassLoader());
                Field f = c.getDeclaredField("currentProgram");
                f.setAccessible(true);
                f.getInt(null);
                tracker = f;
            }
            catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                tracker = null;
            }
        }
        if (tracker != null) {
            try {
                return tracker.getInt(null);
            }
            catch (IllegalAccessException | RuntimeException e) {
                tracker = null;
            }
        }
        return 0;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.render.look;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.GlTarget;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import java.awt.image.BufferedImage;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public final class Portrait {
    public static final int W = 512;
    public static final int H = 768;
    public static final float VIEW_W = 1.4f;
    public static final float VIEW_H = 2.1f;
    public static final float FEET_AT = 0.08f;
    private static final int POOL = 4;
    private static final GlTarget[] TARGETS = new GlTarget[4];
    private static int next;
    private static boolean failed;
    private static final GlSave SAVE;
    private static final Camera CAM;
    private static float lastMillis;

    private Portrait() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static int capture(BodyProxy.Snapshot s, BodyProxy.Part[] parts, BodyProxy.Look look, double feetX, double feetY, double feetZ, float yaw) {
        if (failed || !OpenGlHelper.field_148823_f) {
            return -1;
        }
        long start = System.nanoTime();
        Vfx.flush();
        Camera before = Vfx.camera();
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        SAVE.save();
        try {
            GlTarget t = TARGETS[next];
            if (t == null && (t = (Portrait.TARGETS[Portrait.next] = GlTarget.create(512, 768, 32856, 6408, true, true))) == null) {
                failed = true;
                FuriahsVisuals.LOG.warn("Portraits are off: no offscreen target could be made here");
                int n = -1;
                return n;
            }
            next = (next + 1) % 4;
            t.bind();
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
            Vfx.resetTextureBinding();
            GL20.glUseProgram((int)0);
            GL11.glDisable((int)3089);
            GlStateManager.func_179082_a((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
            GlStateManager.func_179086_m((int)16640);
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179096_D();
            GlStateManager.func_179130_a((double)-0.7f, (double)0.7f, (double)-0.08f, (double)2.02f, (double)-20.0, (double)20.0);
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179096_D();
            GlStateManager.func_179114_b((float)yaw, (float)0.0f, (float)1.0f, (float)0.0f);
            double rad = Math.toRadians(yaw);
            double fx = -Math.sin(rad);
            double fz = Math.cos(rad);
            Portrait.CAM.posX = fx * 12.0;
            Portrait.CAM.posY = 0.95;
            Portrait.CAM.posZ = fz * 12.0;
            Portrait.CAM.forwardX = -fx;
            Portrait.CAM.forwardY = 0.0;
            Portrait.CAM.forwardZ = -fz;
            Portrait.CAM.rightX = -fz;
            Portrait.CAM.rightY = 0.0;
            Portrait.CAM.rightZ = fx;
            Portrait.CAM.upX = 0.0;
            Portrait.CAM.upY = 1.0;
            Portrait.CAM.upZ = 0.0;
            Vfx.setCamera(CAM);
            Textures.ensureLoaded();
            RenderState.begin();
            try {
                GlStateManager.func_179126_j();
                boolean lit = look.lit;
                boolean lightmap = look.lightmap;
                look.lit = false;
                look.lightmap = false;
                BodyProxy.draw(s, parts, look, feetX, feetY, feetZ);
                look.lit = lit;
                look.lightmap = lightmap;
                Vfx.flush();
            }
            finally {
                RenderState.end();
            }
            int n = t.texture;
            return n;
        }
        catch (LinkageError | RuntimeException e) {
            failed = true;
            FuriahsVisuals.LOG.warn("Portraits are off: drawing one failed", e);
            int n = -1;
            return n;
        }
        finally {
            SAVE.restore();
            Vfx.resetTextureBinding();
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
            Vfx.setCamera(before);
            lastMillis = (float)(System.nanoTime() - start) / 1000000.0f;
        }
    }

    public static BufferedImage readForTest(int texture) {
        if (texture < 0) {
            return null;
        }
        GlStateManager.func_179144_i((int)texture);
        Vfx.resetTextureBinding();
        IntBuffer buf = BufferUtils.createIntBuffer((int)393216);
        GL11.glGetTexImage((int)3553, (int)0, (int)32993, (int)33639, (IntBuffer)buf);
        int[] px = new int[393216];
        buf.get(px);
        BufferedImage img = new BufferedImage(512, 768, 2);
        for (int y = 0; y < 768; ++y) {
            img.setRGB(0, 767 - y, 512, 1, px, y * 512, 512);
        }
        return img;
    }

    public static float lastMillisForTest() {
        return lastMillis;
    }

    public static boolean available() {
        return !failed && OpenGlHelper.field_148823_f;
    }

    public static void failForTest(boolean on) {
        failed = on;
    }

    static {
        SAVE = new GlSave();
        CAM = new Camera();
    }
}


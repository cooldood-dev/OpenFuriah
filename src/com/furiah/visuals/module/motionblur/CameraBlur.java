/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.ActiveRenderInfo
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.motionblur;

import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.post.Mat4f;
import com.furiah.visuals.render.post.PostFrame;
import com.furiah.visuals.render.post.PostProgram;
import java.lang.reflect.Field;
import java.nio.FloatBuffer;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

final class CameraBlur {
    static final int[] SAMPLES = new int[]{6, 10, 16, 24};
    static final double WINDOW = 0.01;
    private static final int KEPT = 64;
    private static final String FRAGMENT = "motionblur/camera.fsh";
    private final PostProgram[] programs = new PostProgram[SAMPLES.length];
    private final int[][] uniforms = new int[SAMPLES.length][];
    private final float[] proj = new float[16];
    private final float[] view = new float[16];
    private final float[] vp = new float[16];
    private final float[] inv = new float[16];
    private final float[] tmp = new float[16];
    private final float[] prevVp = new float[16];
    private final float[] reproj = new float[16];
    private final float[] v4 = new float[4];
    private final float[][] keptProj = new float[64][16];
    private final float[][] keptView = new float[64][16];
    private final double[] keptX = new double[64];
    private final double[] keptY = new double[64];
    private final double[] keptZ = new double[64];
    private final double[] keptTime = new double[64];
    private int keptHead;
    private int keptCount;
    private float span;
    private int frameNumber;
    private boolean still = true;
    private float fallbackX;
    private float fallbackY;
    private static boolean looked;
    private static Field modelview;
    private static Field projection;
    private static final FloatBuffer READ;
    private static boolean toldDriver;

    CameraBlur() {
    }

    boolean prepare(double x, double y, double z, double time, float movement, boolean skip, double window) {
        int from;
        boolean ok;
        this.readMatrices();
        if (skip) {
            this.keptCount = 0;
        }
        boolean bl = ok = (from = this.earlier(time, window)) >= 0;
        if (ok) {
            this.span = (float)(time - this.keptTime[from]);
            boolean bl2 = ok = window <= 0.0 || this.span > 0.0f;
        }
        if (ok) {
            Mat4f.mul(this.proj, this.view, this.vp);
            ok = Mat4f.invert(this.vp, this.inv, this.tmp);
        }
        if (ok) {
            Mat4f.mul(this.keptProj[from], this.keptView[from], this.prevVp);
            Mat4f.translate(this.prevVp, (float)((x - this.keptX[from]) * (double)movement), (float)((y - this.keptY[from]) * (double)movement), (float)((z - this.keptZ[from]) * (double)movement));
            Mat4f.mul(this.prevVp, this.inv, this.reproj);
            this.still = Mat4f.offIdentity(this.reproj) < 1.0E-5f;
            Mat4f.transform(this.reproj, 0.0f, 0.0f, 1.0f, 1.0f, this.v4);
            if (this.v4[3] > 1.0E-6f) {
                this.fallbackX = 0.5f - (this.v4[0] / this.v4[3] * 0.5f + 0.5f);
                this.fallbackY = 0.5f - (this.v4[1] / this.v4[3] * 0.5f + 0.5f);
                if (!(Math.abs(this.fallbackX) < 4.0f) || !(Math.abs(this.fallbackY) < 4.0f)) {
                    this.fallbackX = 0.0f;
                    this.fallbackY = 0.0f;
                }
            } else {
                this.fallbackX = 0.0f;
                this.fallbackY = 0.0f;
            }
        } else {
            this.still = true;
        }
        this.keep(x, y, z, time);
        return ok && !this.still;
    }

    private int earlier(double time, double window) {
        int found = -1;
        for (int i = 0; i < this.keptCount; ++i) {
            int at;
            found = at = (this.keptHead - i + 64) % 64;
            if (time - this.keptTime[at] >= window) break;
        }
        return found;
    }

    private void keep(double x, double y, double z, double time) {
        if (this.keptCount == 0 || this.keptTime[this.keptHead] != time) {
            this.keptHead = (this.keptHead + 1) % 64;
            this.keptCount = Math.min(64, this.keptCount + 1);
        }
        System.arraycopy(this.proj, 0, this.keptProj[this.keptHead], 0, 16);
        System.arraycopy(this.view, 0, this.keptView[this.keptHead], 0, 16);
        this.keptX[this.keptHead] = x;
        this.keptY[this.keptHead] = y;
        this.keptZ[this.keptHead] = z;
        this.keptTime[this.keptHead] = time;
    }

    float span() {
        return this.span;
    }

    void reset() {
        this.keptCount = 0;
    }

    void run(PostFrame frame, float scale, float maxLength, int quality, boolean linear) {
        int q = Math.max(0, Math.min(SAMPLES.length - 1, quality));
        if (this.programs[q] == null) {
            PostProgram p;
            String source = ShaderFiles.require(FRAGMENT).replace("SAMPLES", String.valueOf(SAMPLES[q]));
            this.programs[q] = p = PostProgram.link("motion blur camera (" + SAMPLES[q] + " samples)", source, "uColor", "uDepth");
            this.uniforms[q] = new int[]{p.uniform("uSize"), p.uniform("uR0"), p.uniform("uR1"), p.uniform("uR2"), p.uniform("uR3"), p.uniform("uBlur"), p.uniform("uFallback"), p.uniform("uLinear")};
        }
        int depth = frame.depth();
        int color = frame.color();
        frame.bindTarget();
        PostProgram p = this.programs[q];
        int[] u = this.uniforms[q];
        p.use();
        PostProgram.set(u[0], frame.width(), frame.height());
        for (int c = 0; c < 4; ++c) {
            PostProgram.set(u[1 + c], this.reproj[c * 4], this.reproj[c * 4 + 1], this.reproj[c * 4 + 2], this.reproj[c * 4 + 3]);
        }
        this.frameNumber = this.frameNumber + 1 & 0x3F;
        PostProgram.set(u[5], scale, maxLength, (float)frame.width() / (float)Math.max(1, frame.height()), this.frameNumber);
        PostProgram.set(u[6], this.fallbackX * scale, this.fallbackY * scale);
        PostProgram.set(u[7], linear ? 1.0f : 0.0f);
        PostFrame.bind(1, depth);
        PostFrame.bind(0, color);
        GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)false);
        PostFrame.quad();
        GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)true);
    }

    private void readMatrices() {
        if (!looked) {
            looked = true;
            try {
                modelview = ReflectionHelper.findField(ActiveRenderInfo.class, (String[])new String[]{"MODELVIEW", "field_178812_b"});
                projection = ReflectionHelper.findField(ActiveRenderInfo.class, (String[])new String[]{"PROJECTION", "field_178813_c"});
            }
            catch (RuntimeException e) {
                modelview = null;
                projection = null;
            }
        }
        if (modelview != null && projection != null) {
            try {
                CameraBlur.copy((FloatBuffer)modelview.get(null), this.view);
                CameraBlur.copy((FloatBuffer)projection.get(null), this.proj);
                return;
            }
            catch (IllegalAccessException | RuntimeException e) {
                modelview = null;
                projection = null;
            }
        }
        if (!toldDriver) {
            toldDriver = true;
            FuriahsVisuals.LOG.info("Motion Blur: ActiveRenderInfo's matrices can't be read here; the driver's are used");
        }
        READ.clear();
        GL11.glGetFloat((int)2982, (FloatBuffer)READ);
        CameraBlur.copy(READ, this.view);
        READ.clear();
        GL11.glGetFloat((int)2983, (FloatBuffer)READ);
        CameraBlur.copy(READ, this.proj);
    }

    private static void copy(FloatBuffer from, float[] to) {
        for (int i = 0; i < 16; ++i) {
            to[i] = from.get(i);
        }
    }

    boolean allocated() {
        for (PostProgram p : this.programs) {
            if (p == null) continue;
            return true;
        }
        return false;
    }

    float farMotionForTest(float aspect) {
        return this.still ? 0.0f : (float)Math.sqrt(this.fallbackX * aspect * this.fallbackX * aspect + this.fallbackY * this.fallbackY);
    }

    static {
        READ = BufferUtils.createFloatBuffer((int)16);
    }
}


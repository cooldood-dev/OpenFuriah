/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.render;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.PlayerModel;
import com.furiah.visuals.render.Vfx;
import java.nio.IntBuffer;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class SkinSampler {
    private static final int MAX_CACHED = 24;
    private static final Map<ResourceLocation, Image> CACHE = new LinkedHashMap<ResourceLocation, Image>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<ResourceLocation, Image> eldest) {
            return this.size() > 24;
        }
    };
    private static boolean failed;
    private static final float[] C0;
    private static final float[] C1;
    private static final float[] C2;
    private static final float[] C3;
    private static final float[] UV;

    private SkinSampler() {
    }

    public static Image image(ResourceLocation r) {
        if (r == null || failed) {
            return null;
        }
        Image img = CACHE.get(r);
        if (img != null) {
            return img;
        }
        try {
            int id = BodyProxy.texture(r);
            GlStateManager.func_179144_i((int)id);
            Vfx.resetTextureBinding();
            int w = GL11.glGetTexLevelParameteri((int)3553, (int)0, (int)4096);
            int h = GL11.glGetTexLevelParameteri((int)3553, (int)0, (int)4097);
            if (w <= 0 || h <= 0 || w > 1024 || h > 1024) {
                return null;
            }
            IntBuffer buf = BufferUtils.createIntBuffer((int)(w * h));
            GL11.glGetTexImage((int)3553, (int)0, (int)32993, (int)33639, (IntBuffer)buf);
            int[] argb = new int[w * h];
            buf.get(argb);
            img = new Image(w, h, argb);
            CACHE.put(r, img);
            return img;
        }
        catch (LinkageError | RuntimeException e) {
            failed = true;
            FuriahsVisuals.LOG.warn("Skin colors could not be read; kill effects use plain colors instead", e);
            return null;
        }
    }

    public static int sample(BodyProxy.Snapshot s, int part, int count, Rng rng, float[] lx, float[] ly, float[] lz, int[] color, int offset, int fallback) {
        Image img = SkinSampler.image(s.skin);
        PlayerModel.Box base = PlayerModel.base(part, s.slim);
        PlayerModel.Box wear = PlayerModel.wear(part, s.slim);
        float aw = base.w * base.h;
        float ad = base.d * base.h;
        float at = base.w * base.d;
        float total = 2.0f * (aw + ad + at);
        int n = 0;
        for (int k = 0; k < count && offset + n < color.length; ++k) {
            float pick = rng.next() * total;
            int face = pick < aw ? 4 : (pick < 2.0f * aw ? 5 : (pick < 2.0f * aw + ad ? 0 : (pick < 2.0f * aw + 2.0f * ad ? 1 : (pick < 2.0f * aw + 2.0f * ad + at ? 2 : 3))));
            float a = rng.next();
            float b = rng.next();
            int[] fc = PlayerModel.FACE_CORNERS[face];
            PlayerModel.corner(base, fc[0], C0);
            PlayerModel.corner(base, fc[1], C1);
            PlayerModel.corner(base, fc[2], C2);
            PlayerModel.corner(base, fc[3], C3);
            float px = C0[0] + (C1[0] - C0[0]) * a + (C3[0] - C0[0]) * b;
            float py = C0[1] + (C1[1] - C0[1]) * a + (C3[1] - C0[1]) * b;
            float pz = C0[2] + (C1[2] - C0[2]) * a + (C3[2] - C0[2]) * b;
            int i = offset + n;
            lx[i] = (float)((double)(px - base.cx()) * 0.05859375);
            ly[i] = (float)((double)(py - base.cy()) * 0.05859375);
            lz[i] = (float)((double)(pz - base.cz()) * 0.05859375);
            int c = fallback;
            if (img != null) {
                PlayerModel.faceUV(wear, face, UV);
                double wu = (UV[2] + (UV[0] - UV[2]) * a) / (float)wear.texW;
                double wv = (UV[1] + (UV[3] - UV[1]) * b) / (float)wear.texH;
                int over = img.at(wu, wv);
                if (over >>> 24 > 128) {
                    c = over | 0xFF000000;
                } else {
                    PlayerModel.faceUV(base, face, UV);
                    double u = (UV[2] + (UV[0] - UV[2]) * a) / (float)base.texW;
                    double v = (UV[1] + (UV[3] - UV[1]) * b) / (float)base.texH;
                    c = img.at(u, v) | 0xFF000000;
                }
            }
            color[i] = c;
            ++n;
        }
        return n;
    }

    public static int average(BodyProxy.Snapshot s, int part, int fallback) {
        Image img = SkinSampler.image(s.skin);
        if (img == null) {
            return fallback;
        }
        PlayerModel.Box base = PlayerModel.base(part, s.slim);
        PlayerModel.faceUV(base, 4, UV);
        long r = 0L;
        long g = 0L;
        long b = 0L;
        int n = 0;
        for (int k = 0; k < 16; ++k) {
            double u = ((double)UV[0] + (double)(UV[2] - UV[0]) * ((double)(k % 4) + 0.5) / 4.0) / (double)base.texW;
            double v = ((double)UV[1] + (double)(UV[3] - UV[1]) * ((double)(k / 4) + 0.5) / 4.0) / (double)base.texH;
            int c = img.at(u, v);
            r += (long)(c >> 16 & 0xFF);
            g += (long)(c >> 8 & 0xFF);
            b += (long)(c & 0xFF);
            ++n;
        }
        return 0xFF000000 | (int)(r / (long)n) << 16 | (int)(g / (long)n) << 8 | (int)(b / (long)n);
    }

    static {
        C0 = new float[3];
        C1 = new float[3];
        C2 = new float[3];
        C3 = new float[3];
        UV = new float[4];
    }

    public static final class Image {
        public final int width;
        public final int height;
        final int[] argb;

        Image(int width, int height, int[] argb) {
            this.width = width;
            this.height = height;
            this.argb = argb;
        }

        public int[] pixels() {
            return this.argb;
        }

        public int at(double u, double v) {
            int x = Math.max(0, Math.min(this.width - 1, (int)(u * (double)this.width)));
            int y = Math.max(0, Math.min(this.height - 1, (int)(v * (double)this.height)));
            return this.argb[y * this.width + x];
        }
    }
}


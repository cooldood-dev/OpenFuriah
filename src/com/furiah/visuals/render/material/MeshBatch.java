/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.client.renderer.vertex.VertexFormat
 */
package com.furiah.visuals.render.material;

import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Matcaps;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MaterialShader;
import java.util.Arrays;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;

public final class MeshBatch {
    public static final int MAX_STAGED = 24576;
    private static final int MAX_QUAD_INDICES = 98304;
    private static final int MAX_TRI_INDICES = 49152;
    public static final float[] X = new float[24576];
    public static final float[] Y = new float[24576];
    public static final float[] Z = new float[24576];
    public static final float[] NX = new float[24576];
    public static final float[] NY = new float[24576];
    public static final float[] NZ = new float[24576];
    public static final int[] C = new int[24576];
    public static final float[] G = new float[24576];
    private static final float[] SU = new float[24576];
    private static final float[] SV = new float[24576];
    private static final int[] SC = new int[24576];
    private static final int[] SHEEN = new int[24576];
    private static final int[] QUADS = new int[98304];
    private static final int[] TRIS = new int[49152];
    private static int staged;
    private static int quads;
    private static int tris;
    private static Material material;
    private static Finish finish;
    private static float light;
    private static float rim;
    private static int rimColor;
    private static boolean cull;
    private static boolean depthWrite;
    private static boolean open;
    private static final int[] DATA;
    private static final int[][] CHUNKS6;
    private static final int[][] CHUNKS7;
    private static boolean outline;
    private static int outlineColor;
    private static float outlineWidth;
    private static float outlineBoil;
    private static long outlineBoilStep;
    private static final float REFERENCE_HEIGHT = 1080.0f;
    private static final int HASH = 65536;
    private static int[] hashKeyX;
    private static int[] hashKeyY;
    private static int[] hashKeyZ;
    private static int[] hashUsed;
    private static int[] vertexSlot;
    private static float[] hashNX;
    private static float[] hashNY;
    private static float[] hashNZ;
    private static int hashUsedCount;
    private static final float[] HX;
    private static final float[] HY;
    private static final float[] HZ;
    private static final int[] PACKED;

    private MeshBatch() {
    }

    public static void begin(Material m, Finish f, float light, float rim, int rimColor, boolean cull, boolean depthWrite) {
        material = m == null ? Material.CUSTOM : m;
        finish = f == null ? Finish.METALLIC : f;
        MeshBatch.light = Math.max(0.0f, Math.min(1.0f, light));
        MeshBatch.rim = Math.max(0.0f, rim);
        MeshBatch.rimColor = rimColor;
        MeshBatch.cull = cull;
        MeshBatch.depthWrite = depthWrite;
        staged = 0;
        quads = 0;
        tris = 0;
        open = true;
        outline = false;
    }

    public static void outline(int color, float widthPx, float boil, float boilRate) {
        MeshBatch.outline(color, widthPx, boil, boilRate, GameClock.nanos());
    }

    public static void outline(int color, float widthPx, float boil, float boilRate, long now) {
        outline = widthPx > 0.0f && color >>> 24 > 0;
        outlineColor = color;
        outlineWidth = widthPx;
        outlineBoil = Math.max(0.0f, Math.min(1.0f, boil));
        outlineBoilStep = boilRate > 0.0f ? (long)Math.floor((double)now / 1.0E9 * (double)boilRate) : 0L;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void drawHull() {
        if (hashKeyX == null) {
            hashKeyX = new int[65536];
            hashKeyY = new int[65536];
            hashKeyZ = new int[65536];
            hashNX = new float[65536];
            hashNY = new float[65536];
            hashNZ = new float[65536];
            hashUsed = new int[65536];
            vertexSlot = new int[24576];
            Arrays.fill(hashKeyX, Integer.MIN_VALUE);
        }
        for (int i = 0; i < staged; ++i) {
            int qx = Math.round(X[i] * 512.0f);
            int qy = Math.round(Y[i] * 512.0f);
            int qz = Math.round(Z[i] * 512.0f);
            int h = (qx * 73856093 ^ qy * 19349663 ^ qz * 83492791) & 0xFFFF;
            while (true) {
                if (hashKeyX[h] == Integer.MIN_VALUE) {
                    MeshBatch.hashKeyX[h] = qx;
                    MeshBatch.hashKeyY[h] = qy;
                    MeshBatch.hashKeyZ[h] = qz;
                    MeshBatch.hashNX[h] = NX[i];
                    MeshBatch.hashNY[h] = NY[i];
                    MeshBatch.hashNZ[h] = NZ[i];
                    MeshBatch.hashUsed[MeshBatch.hashUsedCount++] = h;
                    break;
                }
                if (hashKeyX[h] == qx && hashKeyY[h] == qy && hashKeyZ[h] == qz) {
                    int n = h;
                    hashNX[n] = hashNX[n] + NX[i];
                    int n2 = h;
                    hashNY[n2] = hashNY[n2] + NY[i];
                    int n3 = h;
                    hashNZ[n3] = hashNZ[n3] + NZ[i];
                    break;
                }
                h = h + 1 & 0xFFFF;
            }
            MeshBatch.vertexSlot[i] = h;
        }
        Camera cam = Vfx.camera();
        double scaleY = cam.projectionScaleY > 0.1 ? cam.projectionScaleY : 1.428;
        double perDepth = (double)(outlineWidth / 1080.0f) * 2.0 / scaleY;
        for (int i = 0; i < staged; ++i) {
            float dz;
            float dy;
            float dx;
            int h = vertexSlot[i];
            float mx = hashNX[h];
            float my = hashNY[h];
            float mz = hashNZ[h];
            float ml = (float)Math.sqrt(mx * mx + my * my + mz * mz);
            if (ml < 1.0E-4f) {
                dx = NX[i];
                dy = NY[i];
                dz = NZ[i];
            } else {
                float own = Math.max(0.3f, (mx /= ml) * NX[i] + (my /= ml) * NY[i] + (mz /= ml) * NZ[i]);
                dx = mx / own;
                dy = my / own;
                dz = mz / own;
            }
            double depth = ((double)X[i] - cam.posX) * cam.forwardX + ((double)Y[i] - cam.posY) * cam.forwardY + ((double)Z[i] - cam.posZ) * cam.forwardZ;
            double w = perDepth * Math.max(0.05, depth);
            if (outlineBoil > 0.0f) {
                int k = h * 31 + (int)outlineBoilStep * -1640531535;
                k ^= k >>> 15;
                k *= -2048144789;
                k ^= k >>> 13;
                w *= 1.0 + (double)outlineBoil * ((double)(k >>> 8 & 0xFFFF) / 65535.0 - 0.5) * 1.1;
            }
            MeshBatch.HX[i] = (float)((double)X[i] + (double)dx * w);
            MeshBatch.HY[i] = (float)((double)Y[i] + (double)dy * w);
            MeshBatch.HZ[i] = (float)((double)Z[i] + (double)dz * w);
        }
        for (int k = 0; k < hashUsedCount; ++k) {
            MeshBatch.hashKeyX[MeshBatch.hashUsed[k]] = Integer.MIN_VALUE;
        }
        hashUsedCount = 0;
        GlStateManager.func_179144_i((int)Textures.WHITE);
        Vfx.resetTextureBinding();
        GlStateManager.func_179089_o();
        GlStateManager.func_179107_e((int)1028);
        try {
            MeshBatch.submit(7, DefaultVertexFormats.field_181709_i, MeshBatch.packHull(QUADS, quads), 6);
            MeshBatch.submit(4, DefaultVertexFormats.field_181709_i, MeshBatch.packHull(TRIS, tris), 6);
        }
        finally {
            GlStateManager.func_179107_e((int)1029);
            if (!cull) {
                GlStateManager.func_179129_p();
            }
        }
    }

    private static int packHull(int[] idx, int count) {
        int oa = outlineColor >>> 24;
        for (int k = 0; k < count; ++k) {
            int i = idx[k];
            int o = k * 6;
            MeshBatch.DATA[o] = Float.floatToRawIntBits(HX[i]);
            MeshBatch.DATA[o + 1] = Float.floatToRawIntBits(HY[i]);
            MeshBatch.DATA[o + 2] = Float.floatToRawIntBits(HZ[i]);
            MeshBatch.DATA[o + 3] = Float.floatToRawIntBits(0.5f);
            MeshBatch.DATA[o + 4] = Float.floatToRawIntBits(0.5f);
            int a = (C[i] >>> 24) * oa / 255;
            MeshBatch.DATA[o + 5] = MeshBatch.abgr(a << 24 | outlineColor & 0xFFFFFF);
        }
        return count;
    }

    public static int stage(int n) {
        if (staged + n > 24576) {
            MeshBatch.flush();
        }
        int at = staged;
        staged += Math.min(n, 24576 - staged);
        return at;
    }

    public static int room() {
        return 24576 - staged;
    }

    public static void vertex(int i, double x, double y, double z, double nx, double ny, double nz, int color, float glint) {
        MeshBatch.X[i] = (float)x;
        MeshBatch.Y[i] = (float)y;
        MeshBatch.Z[i] = (float)z;
        MeshBatch.NX[i] = (float)nx;
        MeshBatch.NY[i] = (float)ny;
        MeshBatch.NZ[i] = (float)nz;
        MeshBatch.C[i] = color;
        MeshBatch.G[i] = glint;
    }

    public static void fade(int from, int n, float k) {
        if (k >= 0.999f) {
            return;
        }
        for (int i = from; i < from + n; ++i) {
            int a = Math.round((float)(C[i] >>> 24) * Math.max(0.0f, k));
            MeshBatch.C[i] = a << 24 | C[i] & 0xFFFFFF;
        }
    }

    private static boolean facesOut(int a, int b, int c) {
        float uy = Y[b] - Y[a];
        float vz = Z[c] - Z[a];
        float uz = Z[b] - Z[a];
        float vy = Y[c] - Y[a];
        float cx = uy * vz - uz * vy;
        float vx = X[c] - X[a];
        float ux = X[b] - X[a];
        float cy = uz * vx - ux * vz;
        float cz = ux * vy - uy * vx;
        return cx * (NX[a] + NX[b] + NX[c]) + cy * (NY[a] + NY[b] + NY[c]) + cz * (NZ[a] + NZ[b] + NZ[c]) >= 0.0f;
    }

    public static void tri(int a, int b, int c) {
        if (tris + 3 > 49152) {
            return;
        }
        MeshBatch.TRIS[MeshBatch.tris++] = a;
        if (MeshBatch.facesOut(a, b, c)) {
            MeshBatch.TRIS[MeshBatch.tris++] = b;
            MeshBatch.TRIS[MeshBatch.tris++] = c;
        } else {
            MeshBatch.TRIS[MeshBatch.tris++] = c;
            MeshBatch.TRIS[MeshBatch.tris++] = b;
        }
    }

    public static boolean facingOut(int a, int b, int c) {
        return MeshBatch.facesOut(a, b, c);
    }

    public static void quad(int a, int b, int c, int d, boolean asGiven) {
        if (quads + 4 > 98304) {
            return;
        }
        MeshBatch.QUADS[MeshBatch.quads++] = a;
        if (asGiven) {
            MeshBatch.QUADS[MeshBatch.quads++] = b;
            MeshBatch.QUADS[MeshBatch.quads++] = c;
            MeshBatch.QUADS[MeshBatch.quads++] = d;
        } else {
            MeshBatch.QUADS[MeshBatch.quads++] = d;
            MeshBatch.QUADS[MeshBatch.quads++] = c;
            MeshBatch.QUADS[MeshBatch.quads++] = b;
        }
    }

    public static void quad(int a, int b, int c, int d) {
        if (quads + 4 > 98304) {
            return;
        }
        MeshBatch.QUADS[MeshBatch.quads++] = a;
        if (MeshBatch.facesOut(a, b, c)) {
            MeshBatch.QUADS[MeshBatch.quads++] = b;
            MeshBatch.QUADS[MeshBatch.quads++] = c;
            MeshBatch.QUADS[MeshBatch.quads++] = d;
        } else {
            MeshBatch.QUADS[MeshBatch.quads++] = d;
            MeshBatch.QUADS[MeshBatch.quads++] = c;
            MeshBatch.QUADS[MeshBatch.quads++] = b;
        }
    }

    public static void end() {
        MeshBatch.flush();
        open = false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void flush() {
        if (!open || quads + tris == 0) {
            staged = 0;
            quads = 0;
            tris = 0;
            return;
        }
        Vfx.flush();
        boolean shader = MaterialShader.usable();
        boolean tintable = material == Material.CUSTOM;
        boolean glass = material.translucent(finish);
        int texture = Matcaps.texture(material, finish, shader);
        int standInTint = Matcaps.ready(material, finish, shader) || tintable ? 0 : material.swatch();
        GlStateManager.func_179144_i((int)texture);
        Vfx.resetTextureBinding();
        if (cull) {
            GlStateManager.func_179089_o();
        }
        try {
            if (shader) {
                MeshBatch.drawShaded(tintable, glass, standInTint);
            } else {
                MeshBatch.drawFallback(tintable, glass, standInTint);
            }
            if (outline) {
                MeshBatch.drawHull();
            }
        }
        finally {
            if (cull) {
                GlStateManager.func_179129_p();
            }
            Vfx.resetTextureBinding();
            staged = 0;
            quads = 0;
            tris = 0;
        }
    }

    private static void drawShaded(boolean tintable, boolean glass, int standInTint) {
        MaterialShader.begin(tintable || standInTint != 0, light, rimColor, rim, glass);
        try {
            MeshBatch.packStaged(standInTint);
            MeshBatch.submitCorners(7, QUADS, quads);
            MeshBatch.submitCorners(4, TRIS, tris);
        }
        finally {
            MaterialShader.end();
        }
    }

    private static void packStaged(int standInTint) {
        boolean noGlint = MeshBatch.toon();
        for (int i = 0; i < staged; ++i) {
            int o = i * 7;
            MeshBatch.PACKED[o] = Float.floatToRawIntBits(X[i]);
            MeshBatch.PACKED[o + 1] = Float.floatToRawIntBits(Y[i]);
            MeshBatch.PACKED[o + 2] = Float.floatToRawIntBits(Z[i]);
            MeshBatch.PACKED[o + 3] = Float.floatToRawIntBits(noGlint ? 0.0f : G[i]);
            MeshBatch.PACKED[o + 4] = 0;
            MeshBatch.PACKED[o + 5] = MeshBatch.abgr(standInTint != 0 ? MeshBatch.withAlpha(standInTint, C[i] >>> 24) : C[i]);
            MeshBatch.PACKED[o + 6] = (int)(NX[i] * 127.0f) & 0xFF | ((int)(NY[i] * 127.0f) & 0xFF) << 8 | ((int)(NZ[i] * 127.0f) & 0xFF) << 16;
        }
    }

    private static void submitCorners(int mode, int[] idx, int count) {
        if (count == 0) {
            return;
        }
        Tessellator tessellator = Tessellator.func_178181_a();
        WorldRenderer wr = tessellator.func_178180_c();
        wr.func_181668_a(mode, DefaultVertexFormats.field_181712_l);
        int at = 0;
        for (int k = CHUNKS7.length - 1; k >= 0; --k) {
            int n = 1 << k;
            if ((count & n) == 0) continue;
            int[] chunk = CHUNKS7[k];
            if (chunk == null) {
                MeshBatch.CHUNKS7[k] = new int[n * 7];
                chunk = MeshBatch.CHUNKS7[k];
            }
            for (int c = 0; c < n; ++c) {
                int s = idx[at + c] * 7;
                int o = c * 7;
                chunk[o] = PACKED[s];
                chunk[o + 1] = PACKED[s + 1];
                chunk[o + 2] = PACKED[s + 2];
                chunk[o + 3] = PACKED[s + 3];
                chunk[o + 4] = PACKED[s + 4];
                chunk[o + 5] = PACKED[s + 5];
                chunk[o + 6] = PACKED[s + 6];
            }
            wr.func_178981_a(chunk);
            at += n;
        }
        tessellator.func_78381_a();
    }

    private static void drawFallback(boolean tintable, boolean glass, int standInTint) {
        Camera cam = Vfx.camera();
        boolean anySheen = false;
        for (int i = 0; i < staged; ++i) {
            float sb;
            float sg;
            double uz;
            double nz;
            double uy;
            double ny;
            double ux;
            double nx;
            double nu;
            double dx = (double)X[i] - cam.posX;
            double dy = (double)Y[i] - cam.posY;
            double dz = (double)Z[i] - cam.posZ;
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dl < 1.0E-9) {
                dl = 1.0E-9;
            }
            if ((nu = (nx = (double)NX[i] * cam.rightX + (double)NY[i] * cam.rightY + (double)NZ[i] * cam.rightZ) * (ux = (dx * cam.rightX + dy * cam.rightY + dz * cam.rightZ) / dl) + (ny = (double)NX[i] * cam.upX + (double)NY[i] * cam.upY + (double)NZ[i] * cam.upZ) * (uy = (dx * cam.upX + dy * cam.upY + dz * cam.upZ) / dl) + (nz = -((double)NX[i] * cam.forwardX + (double)NY[i] * cam.forwardY + (double)NZ[i] * cam.forwardZ)) * (uz = -(dx * cam.forwardX + dy * cam.forwardY + dz * cam.forwardZ) / dl)) > 0.0) {
                nx = -nx;
                ny = -ny;
                nz = -nz;
                nu = -nu;
            }
            double rx = ux - 2.0 * nu * nx;
            double ry = uy - 2.0 * nu * ny;
            double rz = uz - 2.0 * nu * nz;
            double m = 2.0 * Math.sqrt(rx * rx + ry * ry + (rz + 1.0) * (rz + 1.0));
            MeshBatch.SU[i] = (float)(rx / m + 0.5);
            MeshBatch.SV[i] = (float)(ry / m + 0.5);
            float facing = (float)Math.min(1.0, -nu);
            float edge = 1.0f - facing;
            int c = C[i];
            int alpha = c >>> 24;
            if (glass) {
                alpha = Math.round((float)alpha * (0.3f + 0.65f * edge * edge));
            }
            int base = standInTint != 0 ? standInTint : (tintable ? c : -1);
            float r = (float)(base >> 16 & 0xFF) / 255.0f * light;
            float g = (float)(base >> 8 & 0xFF) / 255.0f * light;
            float b = (float)(base & 0xFF) / 255.0f * light;
            MeshBatch.SC[i] = alpha << 24 | Math.round(Math.min(1.0f, r) * 255.0f) << 16 | Math.round(Math.min(1.0f, g) * 255.0f) << 8 | Math.round(Math.min(1.0f, b) * 255.0f);
            float rimA = rim * edge * edge * edge;
            float glint = MeshBatch.toon() ? 0.0f : G[i] * (0.35f + 0.65f * facing) * Math.max(light, 0.35f);
            float sr = (float)(rimColor >> 16 & 0xFF) / 255.0f * rimA + glint;
            float s = Math.max(sr, Math.max(sg = (float)(rimColor >> 8 & 0xFF) / 255.0f * rimA + glint, sb = (float)(rimColor & 0xFF) / 255.0f * rimA + glint));
            if (s > 0.004f && alpha > 0) {
                anySheen = true;
                MeshBatch.SHEEN[i] = alpha << 24 | Math.round(Math.min(1.0f, sr) * 255.0f) << 16 | Math.round(Math.min(1.0f, sg) * 255.0f) << 8 | Math.round(Math.min(1.0f, sb) * 255.0f);
                continue;
            }
            MeshBatch.SHEEN[i] = 0;
        }
        MeshBatch.submit(7, DefaultVertexFormats.field_181709_i, MeshBatch.packMapped(QUADS, quads), 6);
        MeshBatch.submit(4, DefaultVertexFormats.field_181709_i, MeshBatch.packMapped(TRIS, tris), 6);
        if (!anySheen) {
            return;
        }
        GlStateManager.func_179144_i((int)Textures.WHITE);
        Vfx.resetTextureBinding();
        GlStateManager.func_179120_a((int)770, (int)1, (int)1, (int)771);
        GlStateManager.func_179132_a((boolean)false);
        MeshBatch.submit(7, DefaultVertexFormats.field_181709_i, MeshBatch.packSheen(QUADS, quads, 4), 6);
        MeshBatch.submit(4, DefaultVertexFormats.field_181709_i, MeshBatch.packSheen(TRIS, tris, 3), 6);
        RenderState.translucent(depthWrite);
    }

    private static int packMapped(int[] idx, int count) {
        for (int k = 0; k < count; ++k) {
            int i = idx[k];
            int o = k * 6;
            MeshBatch.DATA[o] = Float.floatToRawIntBits(X[i]);
            MeshBatch.DATA[o + 1] = Float.floatToRawIntBits(Y[i]);
            MeshBatch.DATA[o + 2] = Float.floatToRawIntBits(Z[i]);
            MeshBatch.DATA[o + 3] = Float.floatToRawIntBits(SU[i]);
            MeshBatch.DATA[o + 4] = Float.floatToRawIntBits(SV[i]);
            MeshBatch.DATA[o + 5] = MeshBatch.abgr(SC[i]);
        }
        return count;
    }

    private static int packSheen(int[] idx, int count, int corners) {
        int n = 0;
        int k = 0;
        while (k + corners <= count) {
            int j;
            int any = 0;
            for (j = 0; j < corners; ++j) {
                any |= SHEEN[idx[k + j]];
            }
            if (any != 0) {
                for (j = 0; j < corners; ++j) {
                    int i = idx[k + j];
                    int o = n * 6;
                    MeshBatch.DATA[o] = Float.floatToRawIntBits(X[i]);
                    MeshBatch.DATA[o + 1] = Float.floatToRawIntBits(Y[i]);
                    MeshBatch.DATA[o + 2] = Float.floatToRawIntBits(Z[i]);
                    MeshBatch.DATA[o + 3] = Float.floatToRawIntBits(0.5f);
                    MeshBatch.DATA[o + 4] = Float.floatToRawIntBits(0.5f);
                    MeshBatch.DATA[o + 5] = MeshBatch.abgr(SHEEN[i]);
                    ++n;
                }
            }
            k += corners;
        }
        return n;
    }

    private static void submit(int mode, VertexFormat format, int vertices, int intsPerVertex) {
        if (vertices == 0) {
            return;
        }
        Tessellator tessellator = Tessellator.func_178181_a();
        WorldRenderer wr = tessellator.func_178180_c();
        wr.func_181668_a(mode, format);
        int[][] chunks = intsPerVertex == 7 ? CHUNKS7 : CHUNKS6;
        int offset = 0;
        for (int k = chunks.length - 1; k >= 0; --k) {
            int n = 1 << k;
            if ((vertices & n) == 0) continue;
            int[] chunk = chunks[k];
            if (chunk == null) {
                chunks[k] = new int[n * intsPerVertex];
                chunk = chunks[k];
            }
            System.arraycopy(DATA, offset, chunk, 0, n * intsPerVertex);
            wr.func_178981_a(chunk);
            offset += n * intsPerVertex;
        }
        tessellator.func_78381_a();
    }

    private static boolean toon() {
        return finish == Finish.TOON && material == Material.CUSTOM;
    }

    private static int abgr(int c) {
        return c & 0xFF00FF00 | c >> 16 & 0xFF | (c & 0xFF) << 16;
    }

    private static int withAlpha(int rgb, int alpha) {
        return alpha << 24 | rgb & 0xFFFFFF;
    }

    public static String stateForTest() {
        return MaterialShader.stateForTest() + ", matcaps " + Matcaps.stateForTest();
    }

    public static void forceFallbackForTest(Boolean on) {
        MaterialShader.forceFallbackForTest(on);
    }

    static {
        material = Material.CUSTOM;
        finish = Finish.METALLIC;
        light = 1.0f;
        rimColor = -1;
        DATA = new int[688128];
        CHUNKS6 = new int[18][];
        CHUNKS7 = new int[18][];
        HX = new float[24576];
        HY = new float[24576];
        HZ = new float[24576];
        PACKED = new int[172032];
    }
}


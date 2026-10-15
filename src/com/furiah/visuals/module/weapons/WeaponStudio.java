/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponFx;
import com.furiah.visuals.module.weapons.WeaponLight;
import com.furiah.visuals.module.weapons.WeaponMesh;
import com.furiah.visuals.module.weapons.WeaponRenderer;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponShader;
import com.furiah.visuals.render.GlTarget;
import java.nio.FloatBuffer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL20;

final class WeaponStudio {
    private final WeaponRenderer renderer;
    private GlTarget work;
    final WeaponLight light = new WeaponLight();
    private final Mat4 proj = new Mat4();
    private final float[] c = new float[4];

    WeaponStudio(WeaponRenderer renderer) {
        this.renderer = renderer;
    }

    boolean begin(int w, int h) {
        if (this.work != null && (this.work.width < w || this.work.height < h)) {
            GlTarget.delete(this.work);
            this.work = null;
        }
        if (this.work == null) {
            this.work = GlTarget.create(Math.max(w, 256), Math.max(h, 256), 32856, 6408, true, true);
            if (this.work == null) {
                return false;
            }
        }
        this.work.bind();
        GlStateManager.func_179083_b((int)0, (int)0, (int)w, (int)h);
        GlStateManager.func_179082_a((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179086_m((int)16640);
        return true;
    }

    void draw(WeaponAssets a, WeaponRenderer.Look look, int lod, Mat4 model, float fov, int w, int h, float time) {
        WeaponSettings s;
        this.proj.perspective(fov, (float)w / (float)Math.max(1, h), 0.05f, 50.0f);
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)this.proj.buffer());
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)model.buffer());
        GlStateManager.func_179126_j();
        GlStateManager.func_179143_c((int)515);
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179129_p();
        GlStateManager.func_179118_c();
        GlStateManager.func_179140_f();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        if (this.renderer.beginShaded(this.light, false, time)) {
            this.renderer.draw(a, lod, look, WeaponRenderer.Mode.SHADED, model.mirrored());
            this.renderer.endShaded();
        }
        if (a.def.glow != null && (this.renderer.module == null || this.renderer.module.softGlow(look))) {
            GL20.glUseProgram((int)0);
            s = look.settings;
            WeaponFx.drawGlowHere(a.def, s != null && s.accent != null ? s.accent.getColor(0.5f) : a.def.accentColor, s != null && s.glow != null ? s.glow.getFloat() : 1.0f);
        }
        if (a.def.arcs != null && time > 0.0f) {
            GL20.glUseProgram((int)0);
            s = look.settings;
            WeaponFx.drawArcsHere(a.arcs(look.pixel), s != null && s.accent != null ? s.accent.getColor(0.5f) : a.def.accentColor, s != null && s.glow != null ? s.glow.getFloat() : 1.0f, 2, (long)((double)time * 1000.0));
        }
    }

    void finish(GlTarget dest, int x, int y, int w, int h, int workW, int workH) {
        this.finish(dest, x, y, w, h, workW, workH, 0.0f);
    }

    void finish(GlTarget dest, int x, int y, int w, int h, int workW, int workH, float outline) {
        WeaponShader.Program p = this.renderer.shaders().composite();
        if (p == null || dest == null) {
            return;
        }
        dest.bind();
        GlStateManager.func_179083_b((int)x, (int)y, (int)w, (int)h);
        p.use();
        p.set2f("uTexel", 1.0f / (float)this.work.width, 1.0f / (float)this.work.height);
        p.set1f("uTaps", 1.0f);
        p.set1f("uBloom", 0.0f);
        p.set1f("uOutline", outline);
        p.set1f("uMosaic", 0.0f);
        GlStateManager.func_179144_i((int)this.work.texture);
        GlStateManager.func_179097_i();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179084_k();
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        float u1 = (float)workW / (float)this.work.width;
        float v1 = (float)workH / (float)this.work.height;
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b(-1.0, -1.0, 0.0).func_181673_a(0.0, 0.0).func_181675_d();
        wr.func_181662_b(1.0, -1.0, 0.0).func_181673_a((double)u1, 0.0).func_181675_d();
        wr.func_181662_b(1.0, 1.0, 0.0).func_181673_a((double)u1, (double)v1).func_181675_d();
        wr.func_181662_b(-1.0, 1.0, 0.0).func_181673_a(0.0, (double)v1).func_181675_d();
        t.func_78381_a();
    }

    Mat4 fit(WeaponDef def, WeaponMesh mesh, Mat4 turn, float fov, float fill, Mat4 out) {
        float[] fArray;
        if (mesh != null) {
            float[] fArray2 = new float[6];
            fArray2[0] = mesh.min[0];
            fArray2[1] = mesh.min[1];
            fArray2[2] = mesh.min[2];
            fArray2[3] = mesh.max[0];
            fArray2[4] = mesh.max[1];
            fArray = fArray2;
            fArray2[5] = mesh.max[2];
        } else {
            fArray = def.bounds;
        }
        float[] b = fArray;
        return this.fit(b, turn, fov, 1.0f, fill, out);
    }

    Mat4 fit(float[] b, Mat4 turn, float fov, float aspect, float fill, Mat4 out) {
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -3.4028235E38f;
        float maxY = -3.4028235E38f;
        float minZ = Float.MAX_VALUE;
        float maxZ = -3.4028235E38f;
        for (int k = 0; k < 8; ++k) {
            float x = (k & 1) == 0 ? b[0] : b[3];
            float y = (k & 2) == 0 ? b[1] : b[4];
            float z = (k & 4) == 0 ? b[2] : b[5];
            turn.transform(x, y, z, this.c);
            minX = Math.min(minX, this.c[0]);
            maxX = Math.max(maxX, this.c[0]);
            minY = Math.min(minY, this.c[1]);
            maxY = Math.max(maxY, this.c[1]);
            minZ = Math.min(minZ, this.c[2]);
            maxZ = Math.max(maxZ, this.c[2]);
        }
        float half = Math.max((maxX - minX) / Math.max(0.1f, aspect), maxY - minY) / 2.0f / fill;
        float dist = half / (float)Math.tan(Math.toRadians(fov) / 2.0) + (maxZ - minZ) / 2.0f;
        out.identity();
        out.translate(-(minX + maxX) / 2.0f, -(minY + maxY) / 2.0f, -dist - (minZ + maxZ) / 2.0f);
        out.mul(turn);
        return out;
    }

    void release() {
        GlTarget.delete(this.work);
        this.work = null;
    }
}


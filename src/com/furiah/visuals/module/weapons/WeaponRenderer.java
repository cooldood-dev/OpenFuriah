/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.module.weapons.PixelMesh;
import com.furiah.visuals.module.weapons.PixelPalette;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponLight;
import com.furiah.visuals.module.weapons.WeaponMesh;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponShader;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.setting.ColorSetting;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class WeaponRenderer {
    private final WeaponShader shaders;
    private WeaponShader.Program program;
    private int white = -1;
    private final float[] rgb = new float[3];
    private WeaponLight light;
    private boolean fog;
    private float time;
    private boolean baseBlend = true;
    WeaponsModule module;
    private boolean clearStrings;
    private final Map<String, float[]> bowPoses = new HashMap<String, float[]>();
    private final Map<String, float[]> bowPoseArrays = new HashMap<String, float[]>();
    private final float[] tipPoint = new float[3];
    private static final FloatBuffer STRETCH = BufferUtils.createFloatBuffer((int)16);
    private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final float[] EYE_REST = new float[]{0.0f, 0.0f, 0.0f, 1.0f};
    private final Map<String, float[]> eyelessPoses = new HashMap<String, float[]>();

    private boolean flatShading() {
        return this.module != null && this.module.pixelShading.get() == WeaponOptions.PixelShading.FLAT;
    }

    private boolean pixelHalos() {
        return this.module == null || this.module.glowStyle.get() == WeaponOptions.GlowStyle.PIXEL_HALO;
    }

    private static boolean calm() {
        return FuriahsVisuals.instance != null && FuriahsVisuals.instance.isReduceFlashing();
    }

    WeaponRenderer(WeaponShader shaders) {
        this.shaders = shaders;
    }

    WeaponShader shaders() {
        return this.shaders;
    }

    boolean beginShaded(WeaponLight light, boolean fog, float time) {
        WeaponShader.Program p = this.shaders.weapon();
        if (p == null) {
            return false;
        }
        p.use();
        light.apply(p);
        p.set1f("uFog", fog ? 1.0f : 0.0f);
        p.set1f("uTime", time);
        p.set1f("uAlpha", 1.0f);
        this.program = p;
        this.light = light;
        this.fog = fog;
        this.time = time;
        return true;
    }

    WeaponShader.Program program() {
        return this.program;
    }

    void setTime(float time) {
        this.time = time;
    }

    void endShaded() {
        this.program = null;
        this.baseBlend = true;
    }

    void setBaseBlend(boolean on) {
        this.baseBlend = on;
    }

    void setClearStrings(boolean on) {
        this.clearStrings = on;
    }

    void draw(WeaponAssets a, int lod, Look look, Mode mode, boolean mirrored) {
        if (a.def.bow != null) {
            this.drawBow(a, lod, look, mode, mirrored);
            return;
        }
        this.drawModel(a, lod, look, mode, mirrored);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private void drawModel(WeaponAssets a, int lod, Look look, Mode mode, boolean mirrored) {
        if (look.pixel && this.drawPixel(a, lod, look, mode, mirrored)) {
            return;
        }
        WeaponMesh mesh = a.mesh(lod);
        if (mesh == null) {
            return;
        }
        if (mirrored) {
            GL11.glFrontFace((int)2304);
        }
        try {
            switch (mode) {
                case SHADED: {
                    this.drawShaded(a, mesh, look);
                    return;
                }
                case MASK: {
                    this.drawMask(a, mesh, look);
                    return;
                }
                default: {
                    this.drawSimple(a, mesh, look);
                    return;
                }
            }
        }
        finally {
            if (mirrored) {
                GL11.glFrontFace((int)2305);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawBow(WeaponAssets a, int lod, Look look, Mode mode, boolean mirrored) {
        WeaponDef def = a.def;
        Map<String, float[]> own = look.poses;
        boolean pixel = look.pixel && a.pixelTwin().pixelMesh(0) != null;
        boolean rigid = pixel || mode != Mode.SHADED || this.program == null;
        look.poses = this.bowPoses(def, look, own, rigid);
        try {
            this.drawModel(a, lod, look, mode, mirrored);
            this.drawString(def, look, pixel, rigid, pixel ? a.pixelTwin().pixelMesh((int)0).pixel : 0.0f, mode == Mode.MASK);
        }
        finally {
            look.poses = own;
        }
    }

    private float[] poseArray(String part, float angle, float slide, float shown) {
        float[] p = this.bowPoseArrays.get(part);
        if (p == null) {
            p = new float[4];
            this.bowPoseArrays.put(part, p);
        }
        p[0] = angle;
        p[1] = slide;
        p[2] = 1.0f;
        p[3] = shown;
        return p;
    }

    private Map<String, float[]> bowPoses(WeaponDef def, Look look, Map<String, float[]> own, boolean rigid) {
        WeaponDef.Bow b = def.bow;
        this.bowPoses.clear();
        if (own != null) {
            this.bowPoses.putAll(own);
        }
        if (b.arrow != null) {
            for (String string : def.pivots.keySet()) {
                if (!WeaponRenderer.ridesOn(def, string, b.arrow)) continue;
                float slide = string.equals(b.arrow) ? b.draw * Math.max(0.0f, look.bowPull) : 0.0f;
                this.bowPoses.put(string, this.poseArray(string, 0.0f, slide, look.bowNocked ? 1.0f : 0.0f));
            }
            if (!def.pivots.containsKey(b.arrow)) {
                this.bowPoses.put(b.arrow, this.poseArray(b.arrow, 0.0f, 0.0f, look.bowNocked ? 1.0f : 0.0f));
            }
        }
        for (Map.Entry entry : b.fan.entrySet()) {
            float[] mine = own != null ? own.get(entry.getKey()) : null;
            float angle = ((Float)entry.getValue()).floatValue() * look.bowBend + (mine != null ? mine[0] : 0.0f);
            if (angle == 0.0f && mine == null) continue;
            this.bowPoses.put((String)entry.getKey(), this.poseArray((String)entry.getKey(), angle, mine != null ? mine[1] : 0.0f, mine != null ? mine[3] : 1.0f));
        }
        float k = b.bend * look.bowBend;
        if (rigid && k != 0.0f) {
            for (String[] limb : b.limbs) {
                double before = 0.0;
                for (int i = 0; i < limb.length; ++i) {
                    WeaponDef.Pivot pv = def.pivots.get(limb[i]);
                    if (pv == null) continue;
                    WeaponDef.Pivot next = i + 1 < limb.length ? def.pivots.get(limb[i + 1]) : null;
                    float d0 = Math.max(0.0f, Math.abs(pv.origin[1]) - b.from);
                    float d1 = Math.max(0.0f, (next != null ? Math.abs(next.origin[1]) : Math.abs(b.tips[1])) - b.from);
                    double turn = Math.atan(k * (d0 + d1));
                    float[] mine = own != null ? own.get(limb[i]) : null;
                    float[] p = this.poseArray(limb[i], (float)Math.toDegrees(turn - before) + (mine != null ? mine[0] : 0.0f), mine != null ? mine[1] : 0.0f, mine != null ? mine[3] : 1.0f);
                    this.bowPoses.put(limb[i], p);
                    before = turn;
                }
            }
        }
        return this.bowPoses;
    }

    private static void followBend(WeaponDef def, String part, float k) {
        WeaponDef.Pivot pv = def.pivots.get(part);
        if (pv == null) {
            return;
        }
        WeaponDef.Bow b = def.bow;
        float y = pv.origin[1];
        float s = y < 0.0f ? -1.0f : 1.0f;
        float d = Math.max(0.0f, Math.abs(y) - b.from);
        float dx = -k * d * d;
        float dy = -s * 0.6667f * k * k * d * d * d;
        float turn = s * (float)Math.toDegrees(Math.atan(2.0f * k * d));
        GlStateManager.func_179109_b((float)(pv.origin[0] + dx), (float)(pv.origin[1] + dy), (float)pv.origin[2]);
        GlStateManager.func_179114_b((float)turn, (float)0.0f, (float)0.0f, (float)1.0f);
        GlStateManager.func_179109_b((float)(-pv.origin[0]), (float)(-pv.origin[1]), (float)(-pv.origin[2]));
    }

    private static boolean ridesOn(WeaponDef def, String part, String root) {
        String name = part;
        for (int depth = 0; name != null && depth < 8; ++depth) {
            if (name.equals(root)) {
                return true;
            }
            WeaponDef.Pivot pv = def.pivots.get(name);
            name = pv != null ? pv.parent : null;
        }
        return false;
    }

    private float[] stringTip(WeaponDef def, Look look, int i, boolean rigid, float[] out) {
        WeaponDef.Bow b = def.bow;
        out[0] = b.tips[i * 3];
        out[1] = b.tips[i * 3 + 1];
        out[2] = b.tips[i * 3 + 2];
        float k = b.bend * look.bowBend;
        if (k == 0.0f) {
            return out;
        }
        String[] limb = b.limbs[i];
        if (rigid && limb.length > 0) {
            WeaponRenderer.posedPoint(def, look.poses, limb[limb.length - 1], out);
            return out;
        }
        float s = out[1] < 0.0f ? -1.0f : 1.0f;
        float d = Math.max(0.0f, Math.abs(out[1]) - b.from);
        out[0] = out[0] - k * d * d;
        out[1] = out[1] - s * 0.6667f * k * k * d * d * d;
        return out;
    }

    private void drawString(WeaponDef def, Look look, boolean pixel, boolean rigid, float pixelSize, boolean mask) {
        WeaponDef.Bow b = def.bow;
        float[] up = this.stringTip(def, look, 0, rigid, new float[3]);
        float[] down = this.stringTip(def, look, 1, rigid, this.tipPoint);
        float[] nock = new float[]{b.nock[0] - b.draw * look.bowPull, b.nock[1], look.bowNocked ? b.nock[2] : 0.0f};
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        if (mask) {
            WeaponRenderer.bind(0, this.whiteTexture());
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
            WeaponRenderer.stringShape(wr, true, up, down, nock, pixel, pixelSize, 1.0f, 1.0f, 1.0f, 1.0f);
            t.func_78381_a();
            return;
        }
        float[] lit = this.light != null && !b.stringGlow ? this.light.light : null;
        float lr = lit != null ? lit[0] : 1.0f;
        float lg = lit != null ? lit[1] : 1.0f;
        float lb = lit != null ? lit[2] : 1.0f;
        float glow = b.stringGlow ? b.glow(look.bowPull, look.flare) : 1.0f;
        boolean clear = this.clearStrings && b.stringAlpha < 0.999f;
        float alpha = look.alpha * b.stringAlpha;
        float pre = clear ? alpha : 1.0f;
        int c = b.stringColor;
        float r = (float)(c >> 16 & 0xFF) / 255.0f * lr * glow * pre;
        float g = (float)(c >> 8 & 0xFF) / 255.0f * lg * glow * pre;
        float bl = (float)(c & 0xFF) / 255.0f * lb * glow * pre;
        GL20.glUseProgram((int)0);
        boolean lightmapOn = GlSave.texture2dOn(1);
        boolean blendWas = GlSave.blendOn();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179090_x();
        GlStateManager.func_179140_f();
        if (clear) {
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        } else {
            GlStateManager.func_179084_k();
        }
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        WeaponRenderer.stringShape(wr, false, up, down, nock, pixel, pixelSize, r, g, bl, clear ? alpha : look.alpha);
        t.func_78381_a();
        GlStateManager.func_179098_w();
        if (lightmapOn) {
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
            GlStateManager.func_179098_w();
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        }
        if (blendWas) {
            GlStateManager.func_179147_l();
        } else if (clear) {
            GlStateManager.func_179084_k();
        }
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        if (this.program != null) {
            this.program.use();
        }
    }

    private static void stringShape(WorldRenderer wr, boolean mask, float[] up, float[] down, float[] nock, boolean pixel, float pixelSize, float r, float g, float bl, float alpha) {
        if (pixel && pixelSize > 0.0f) {
            WeaponRenderer.pixelString(wr, mask, up, nock, pixelSize, r, g, bl, alpha);
            WeaponRenderer.pixelString(wr, mask, down, nock, pixelSize, r, g, bl, alpha);
        } else {
            WeaponRenderer.cord(wr, mask, up, nock, 0.0021f, r, g, bl, alpha);
            WeaponRenderer.cord(wr, mask, nock, down, 0.0021f, r, g, bl, alpha);
        }
    }

    private static void vertex(WorldRenderer wr, boolean mask, float x, float y, float z, float r, float g, float b, float a) {
        if (mask) {
            wr.func_181662_b((double)x, (double)y, (double)z).func_181673_a(0.5, 0.5).func_181675_d();
        } else {
            wr.func_181662_b((double)x, (double)y, (double)z).func_181666_a(r, g, b, a).func_181675_d();
        }
    }

    private static void cord(WorldRenderer wr, boolean mask, float[] a, float[] b, float radius, float r, float g, float bl, float alpha) {
        float dx = b[0] - a[0];
        float dy = b[1] - a[1];
        float dz = b[2] - a[2];
        float len = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-5f) {
            return;
        }
        float ux = 0.0f;
        float uy = 0.0f;
        float uz = 1.0f;
        float vx = (dy /= len) * uz - (dz /= len) * uy;
        float vy = dz * ux - (dx /= len) * uz;
        float vz = dx * uy - dy * ux;
        float vl = (float)Math.sqrt(vx * vx + vy * vy + vz * vz);
        ux = (vy /= vl) * dz - (vz /= vl) * dy;
        uy = vz * dx - (vx /= vl) * dz;
        uz = vx * dy - vy * dx;
        float[] shade = new float[]{1.0f, 0.78f, 0.6f, 0.78f};
        float[][] side = new float[][]{{ux, uy, uz}, {vx, vy, vz}, {-ux, -uy, -uz}, {-vx, -vy, -vz}};
        for (int k = 0; k < 4; ++k) {
            float[] s0 = side[k];
            float[] s1 = side[(k + 1) % 4];
            float k0x = (s0[0] + s1[0]) * radius;
            float k0y = (s0[1] + s1[1]) * radius;
            float k0z = (s0[2] + s1[2]) * radius;
            float[] s2 = side[(k + 3) % 4];
            float k1x = (s2[0] + s0[0]) * radius;
            float k1y = (s2[1] + s0[1]) * radius;
            float k1z = (s2[2] + s0[2]) * radius;
            float f = shade[k];
            WeaponRenderer.vertex(wr, mask, a[0] + k1x, a[1] + k1y, a[2] + k1z, r * f, g * f, bl * f, alpha);
            WeaponRenderer.vertex(wr, mask, a[0] + k0x, a[1] + k0y, a[2] + k0z, r * f, g * f, bl * f, alpha);
            WeaponRenderer.vertex(wr, mask, b[0] + k0x, b[1] + k0y, b[2] + k0z, r * f, g * f, bl * f, alpha);
            WeaponRenderer.vertex(wr, mask, b[0] + k1x, b[1] + k1y, b[2] + k1z, r * f, g * f, bl * f, alpha);
        }
    }

    private static void pixelString(WorldRenderer wr, boolean mask, float[] a, float[] b, float px, float r, float g, float bl, float alpha) {
        int steps = Math.max(1, Math.round(Math.abs(b[1] - a[1]) / px));
        float h = px / 2.0f;
        for (int i = 0; i <= steps; ++i) {
            float t = (float)i / (float)steps;
            float x = (float)Math.round((a[0] + (b[0] - a[0]) * t) / px) * px;
            float y = (float)Math.round((a[1] + (b[1] - a[1]) * t) / px) * px;
            float z = (float)Math.round((a[2] + (b[2] - a[2]) * t) / px) * px;
            WeaponRenderer.box(wr, mask, x - h, y - h, z - h, x + h, y + h, z + h, r, g, bl, alpha);
        }
    }

    private static void box(WorldRenderer wr, boolean mask, float x0, float y0, float z0, float x1, float y1, float z1, float r, float g, float b, float a) {
        float s = 0.8f;
        float t = 0.9f;
        WeaponRenderer.vertex(wr, mask, x0, y0, z1, r, g, b, a);
        WeaponRenderer.vertex(wr, mask, x1, y0, z1, r, g, b, a);
        WeaponRenderer.vertex(wr, mask, x1, y1, z1, r, g, b, a);
        WeaponRenderer.vertex(wr, mask, x0, y1, z1, r, g, b, a);
        WeaponRenderer.vertex(wr, mask, x0, y0, z0, r, g, b, a);
        WeaponRenderer.vertex(wr, mask, x0, y1, z0, r, g, b, a);
        WeaponRenderer.vertex(wr, mask, x1, y1, z0, r, g, b, a);
        WeaponRenderer.vertex(wr, mask, x1, y0, z0, r, g, b, a);
        WeaponRenderer.vertex(wr, mask, x1, y0, z0, r * s, g * s, b * s, a);
        WeaponRenderer.vertex(wr, mask, x1, y1, z0, r * s, g * s, b * s, a);
        WeaponRenderer.vertex(wr, mask, x1, y1, z1, r * s, g * s, b * s, a);
        WeaponRenderer.vertex(wr, mask, x1, y0, z1, r * s, g * s, b * s, a);
        WeaponRenderer.vertex(wr, mask, x0, y0, z0, r * s, g * s, b * s, a);
        WeaponRenderer.vertex(wr, mask, x0, y0, z1, r * s, g * s, b * s, a);
        WeaponRenderer.vertex(wr, mask, x0, y1, z1, r * s, g * s, b * s, a);
        WeaponRenderer.vertex(wr, mask, x0, y1, z0, r * s, g * s, b * s, a);
        WeaponRenderer.vertex(wr, mask, x0, y1, z0, r * t, g * t, b * t, a);
        WeaponRenderer.vertex(wr, mask, x0, y1, z1, r * t, g * t, b * t, a);
        WeaponRenderer.vertex(wr, mask, x1, y1, z1, r * t, g * t, b * t, a);
        WeaponRenderer.vertex(wr, mask, x1, y1, z0, r * t, g * t, b * t, a);
        WeaponRenderer.vertex(wr, mask, x0, y0, z0, r * t, g * t, b * t, a);
        WeaponRenderer.vertex(wr, mask, x1, y0, z0, r * t, g * t, b * t, a);
        WeaponRenderer.vertex(wr, mask, x1, y0, z1, r * t, g * t, b * t, a);
        WeaponRenderer.vertex(wr, mask, x0, y0, z1, r * t, g * t, b * t, a);
    }

    private static void setCore(WeaponShader.Program p, WeaponDef def) {
        float[] c = def.core;
        if (c == null) {
            p.set4f("uCore", 0.0f, 0.0f, 0.0f, 0.0f);
        } else {
            p.set4f("uCore", c[0], c[1], c[2], c[3]);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawShaded(WeaponAssets a, WeaponMesh mesh, Look look) {
        float bowK;
        WeaponShader.Program p = this.program;
        if (p == null) {
            return;
        }
        WeaponSettings s = look.settings;
        WeaponDef def = a.def;
        WeaponRenderer.bind(1, a.material >= 0 ? a.material : this.whiteTexture());
        WeaponRenderer.bind(2, a.normal >= 0 ? a.normal : this.whiteTexture());
        WeaponRenderer.bind(0, a.albedo >= 0 ? a.albedo : this.whiteTexture());
        p.set1f("uHasMaps", a.albedo >= 0 && a.material >= 0 ? 1.0f : 0.0f);
        p.set1f("uHasNormalMap", a.normal >= 0 ? 1.0f : 0.0f);
        p.set1f("uAlpha", look.alpha);
        p.set1f("uWear", s != null && s.wear != null ? s.wear.getFloat() / 100.0f : 0.0f);
        p.set1f("uGlow", s != null && s.glow != null ? s.glow.getFloat() : 1.0f);
        p.set1f("uSeed", look.seed);
        p.set1f("uHeat", look.heat < 0.0f ? def.heatIdle : look.heat);
        p.set1f("uHeatIdle", def.heatIdle);
        WeaponRenderer.setCore(p, def);
        p.set1f("uSheen", look.enchant);
        p.set3f("uSheenColor", 0.55f, 0.32f, 1.0f);
        p.set1f("uGlint", look.glint);
        p.set1f("uReveal", look.reveal);
        p.set1f("uFlare", look.flare);
        WeaponOptions.Finish finish = look.finish(def);
        p.set1f("uBendFrom", def.bendFrom);
        WeaponDef.Bow bow = def.bow;
        float f = bowK = bow != null ? bow.bend * look.bowBend : 0.0f;
        if (bowK != 0.0f) {
            p.set1f("uBowFrom", bow.from);
        }
        mesh.begin();
        boolean chainOn = false;
        boolean bendOn = false;
        boolean bowOn = false;
        try {
            for (WeaponMesh.Part part : mesh.parts) {
                boolean chain;
                boolean bend;
                boolean bowBent;
                float[] pose;
                float[] fArray = pose = look.poses != null ? look.poses.get(part.name) : null;
                if (pose != null && pose[3] < 0.5f || part.name.endsWith("#static")) continue;
                boolean fans = bowK != 0.0f && bow.fan.containsKey(part.name);
                boolean bl = bowBent = bowK != 0.0f && !fans && (bow.arrow == null || !WeaponRenderer.ridesOn(def, part.name, bow.arrow));
                if (bowBent != bowOn) {
                    p.set1f("uBowBend", bowBent ? bowK : 0.0f);
                    bowOn = bowBent;
                }
                this.material(p, def, s, part, finish);
                boolean bl2 = bend = look.bend != 0.0f && def.roleOf(part.name) == WeaponDef.Role.BLADE;
                if (bend || bendOn) {
                    p.set1f("uBend", bend ? look.bend : 0.0f);
                    bendOn = bend;
                }
                boolean bl3 = chain = def.roleOf(part.name) == WeaponDef.Role.CHAIN && def.chainPath != null;
                if (chain) {
                    float[] c = def.chainPath;
                    p.set4f("uChainPath", c[0], c[1], c[2], c[3]);
                    p.set1f("uChainPhase", look.chainPhase);
                }
                if (chain != chainOn) {
                    p.set1f("uChain", chain ? 1.0f : 0.0f);
                    chainOn = chain;
                }
                if (fans) {
                    GlStateManager.func_179094_E();
                    WeaponRenderer.followBend(def, part.name, bowK);
                    this.drawPosed(def, mesh, part, look.poses);
                    GlStateManager.func_179121_F();
                    continue;
                }
                this.drawPosed(def, mesh, part, look.poses);
            }
        }
        finally {
            if (chainOn) {
                p.set1f("uChain", 0.0f);
            }
            if (bendOn) {
                p.set1f("uBend", 0.0f);
            }
            if (bowOn) {
                p.set1f("uBowBend", 0.0f);
            }
            WeaponMesh.end();
        }
    }

    private void material(WeaponShader.Program p, WeaponDef def, WeaponSettings s, WeaponMesh.Part part, WeaponOptions.Finish finish) {
        p.set4f("uRect", part.uvRect[0], part.uvRect[1], part.uvRect[2], part.uvRect[3]);
        switch (def.roleOf(part.name)) {
            case BLADE: {
                p.set1f("uMat", finish.code);
                if (finish == WeaponOptions.Finish.PAINTED && s != null && s.paint != null) {
                    this.color(s.paint, 0.0f);
                    p.set3f("uColA", this.rgb[0], this.rgb[1], this.rgb[2]);
                    this.color(s.paint, 1.0f);
                    p.set3f("uColB", this.rgb[0], this.rgb[1], this.rgb[2]);
                    break;
                }
                this.accentColor(s, def);
                p.set3f("uColA", this.rgb[0], this.rgb[1], this.rgb[2]);
                p.set3f("uColB", this.rgb[0], this.rgb[1], this.rgb[2]);
                break;
            }
            case METAL: {
                p.set1f("uMat", 20.0f);
                p.setColor("uColA", def.metalColor);
                p.set1f("uRough", def.metalRoughness);
                break;
            }
            case HANDLE: {
                p.set1f("uMat", 21.0f);
                if (s != null && s.handleColor != null) {
                    this.color(s.handleColor, 0.5f);
                    p.set3f("uColA", this.rgb[0], this.rgb[1], this.rgb[2]);
                } else {
                    p.setColor("uColA", def.handleColor);
                }
                WeaponOptions.HandleMaterial own = WeaponOptions.HandleMaterial.of(def.handleMaterial);
                WeaponOptions.HandleMaterial chosen = s != null && s.handleMaterial != null ? s.handleMaterial.get() : own;
                p.set1f("uHandle", chosen == own ? 0.0f : (float)chosen.code);
                p.set1f("uRough", chosen == WeaponOptions.HandleMaterial.RUBBER ? 0.8f : 0.6f);
                break;
            }
            case ACCENT: {
                p.set1f("uMat", 22.0f);
                this.accentColor(s, def);
                p.set3f("uColA", this.rgb[0], this.rgb[1], this.rgb[2]);
                break;
            }
            case ENERGY: {
                p.set1f("uMat", 23.0f);
                this.accentColor(s, def);
                p.set3f("uColA", this.rgb[0], this.rgb[1], this.rgb[2]);
                break;
            }
            case PAINT: {
                p.set1f("uMat", 24.0f);
                this.accentColor(s, def);
                p.set3f("uColA", this.rgb[0], this.rgb[1], this.rgb[2]);
                break;
            }
            case CHAIN: {
                p.set1f("uMat", 25.0f);
                p.set1f("uRough", 0.38f);
                break;
            }
            default: {
                p.set1f("uMat", 0.0f);
            }
        }
    }

    private void accentColor(WeaponSettings s, WeaponDef def) {
        if (s != null && s.accent != null) {
            this.color(s.accent, 0.5f);
        } else {
            int c = def.accentColor;
            this.rgb[0] = (float)(c >> 16 & 0xFF) / 255.0f;
            this.rgb[1] = (float)(c >> 8 & 0xFF) / 255.0f;
            this.rgb[2] = (float)(c & 0xFF) / 255.0f;
        }
    }

    private void color(ColorSetting c, float position) {
        int v = c.getColor(position);
        this.rgb[0] = (float)(v >> 16 & 0xFF) / 255.0f;
        this.rgb[1] = (float)(v >> 8 & 0xFF) / 255.0f;
        this.rgb[2] = (float)(v & 0xFF) / 255.0f;
    }

    private void drawPosed(WeaponDef def, WeaponMesh mesh, WeaponMesh.Part part, Map<String, float[]> poses) {
        if (!WeaponRenderer.moves(def, part.name, poses, 0)) {
            mesh.draw(part);
            return;
        }
        GlStateManager.func_179094_E();
        this.applyPose(def, part.name, poses, 0, null, null);
        mesh.draw(part);
        GlStateManager.func_179121_F();
    }

    private static boolean moves(WeaponDef def, String name, Map<String, float[]> poses, int depth) {
        if (poses != null && poses.containsKey(name) || def.idle.containsKey(name)) {
            return true;
        }
        WeaponDef.Pivot pv = def.pivots.get(name);
        return pv != null && pv.parent != null && depth < 8 && WeaponRenderer.moves(def, pv.parent, poses, depth + 1);
    }

    private void idleMotion(WeaponDef def, String name, float[] idle) {
        WeaponDef.Pivot pv = def.pivots.get(name);
        if (pv == null) {
            return;
        }
        double t = this.time;
        float l = (float)Math.sqrt(pv.axis[0] * pv.axis[0] + pv.axis[1] * pv.axis[1] + pv.axis[2] * pv.axis[2]);
        if (l < 1.0E-6f) {
            return;
        }
        float ax = pv.axis[0] / l;
        float ay = pv.axis[1] / l;
        float az = pv.axis[2] / l;
        float bob = idle[2] > 0.0f ? idle[1] * (float)Math.sin(Math.PI * 2 * t / (double)idle[2]) : 0.0f;
        GlStateManager.func_179109_b((float)(pv.origin[0] + ax * bob), (float)(pv.origin[1] + ay * bob), (float)(pv.origin[2] + az * bob));
        GlStateManager.func_179114_b((float)((float)(t * (double)idle[0] % 360.0)), (float)ax, (float)ay, (float)az);
        GlStateManager.func_179109_b((float)(-pv.origin[0]), (float)(-pv.origin[1]), (float)(-pv.origin[2]));
    }

    static void growForPoses(WeaponDef def, WeaponMesh mesh, Map<String, float[]> poses, float[] bounds) {
        if (mesh == null || poses == null && def.idle.isEmpty()) {
            return;
        }
        for (WeaponMesh.Part part : mesh.parts) {
            WeaponDef.Pivot pp;
            float dz;
            float dy;
            float dx;
            WeaponDef.Pivot pv = def.pivots.get(part.name);
            if (pv == null || !WeaponRenderer.moves(def, part.name, poses, 0)) continue;
            float[] pose = poses != null ? poses.get(part.name) : null;
            float reach = 0.0f;
            for (int k = 0; k < 8; ++k) {
                float x = (k & 1) == 0 ? part.min[0] : part.max[0];
                float y = (k & 2) == 0 ? part.min[1] : part.max[1];
                float z = (k & 4) == 0 ? part.min[2] : part.max[2];
                dx = x - pv.origin[0];
                dy = y - pv.origin[1];
                dz = z - pv.origin[2];
                reach = Math.max(reach, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
            if (pose != null) {
                reach = reach * Math.max(1.0f, pose[2]) + Math.abs(pose[1]);
            }
            float[] center = pv.origin;
            String parent = pv.parent;
            for (int depth = 0; parent != null && depth < 8 && (pp = def.pivots.get(parent)) != null; ++depth) {
                dx = center[0] - pp.origin[0];
                dy = center[1] - pp.origin[1];
                dz = center[2] - pp.origin[2];
                reach += (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
                center = pp.origin;
                parent = pp.parent;
            }
            for (int i = 0; i < 3; ++i) {
                bounds[i] = Math.min(bounds[i], center[i] - reach);
                bounds[3 + i] = Math.max(bounds[3 + i], center[i] + reach);
            }
        }
    }

    static void growForFan(WeaponDef def, WeaponMesh mesh, float[] bounds) {
        if (mesh == null || def.bow == null || def.bow.fan.isEmpty()) {
            return;
        }
        for (WeaponMesh.Part part : mesh.parts) {
            WeaponRenderer.growForFan(def, part.name, part.min, part.max, bounds);
        }
    }

    static void growForFan(WeaponDef def, PixelMesh mesh, float[] bounds) {
        if (mesh == null || def.bow == null || def.bow.fan.isEmpty()) {
            return;
        }
        for (PixelMesh.Part part : mesh.parts) {
            WeaponRenderer.growForFan(def, part.name, part.min, part.max, bounds);
        }
    }

    private static void growForFan(WeaponDef def, String name, float[] min, float[] max, float[] bounds) {
        WeaponDef.Pivot pv;
        WeaponDef.Pivot pivot = pv = def.bow.fan.containsKey(name) ? def.pivots.get(name) : null;
        if (pv == null) {
            return;
        }
        float reach = 0.0f;
        for (int k = 0; k < 8; ++k) {
            float x = (k & 1) == 0 ? min[0] : max[0];
            float y = (k & 2) == 0 ? min[1] : max[1];
            float z = (k & 4) == 0 ? min[2] : max[2];
            float dx = x - pv.origin[0];
            float dy = y - pv.origin[1];
            float dz = z - pv.origin[2];
            reach = Math.max(reach, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
        }
        for (int i = 0; i < 3; ++i) {
            bounds[i] = Math.min(bounds[i], pv.origin[i] - reach);
            bounds[3 + i] = Math.max(bounds[3 + i], pv.origin[i] + reach);
        }
    }

    static void posedPoint(WeaponDef def, Map<String, float[]> poses, String part, float[] p) {
        String name = part;
        for (int depth = 0; name != null && depth < 8; ++depth) {
            float[] pose;
            WeaponDef.Pivot pv = def.pivots.get(name);
            float[] fArray = pose = poses != null ? poses.get(name) : null;
            if (pv != null && pose != null) {
                float l = (float)Math.sqrt(pv.axis[0] * pv.axis[0] + pv.axis[1] * pv.axis[1] + pv.axis[2] * pv.axis[2]);
                float ax = l > 1.0E-6f ? pv.axis[0] / l : 0.0f;
                float ay = l > 1.0E-6f ? pv.axis[1] / l : 1.0f;
                float az = l > 1.0E-6f ? pv.axis[2] / l : 0.0f;
                float x = p[0] - pv.origin[0];
                float y = p[1] - pv.origin[1];
                float z = p[2] - pv.origin[2];
                float along = (x * ax + y * ay + z * az) * (Math.max(0.001f, pose[2]) - 1.0f);
                x += ax * along;
                y += ay * along;
                z += az * along;
                if (pose[0] != 0.0f) {
                    double a = Math.toRadians(pose[0]);
                    float c = (float)Math.cos(a);
                    float s = (float)Math.sin(a);
                    float d = (x * ax + y * ay + z * az) * (1.0f - c);
                    float rx = x * c + (ay * z - az * y) * s + ax * d;
                    float ry = y * c + (az * x - ax * z) * s + ay * d;
                    float rz = z * c + (ax * y - ay * x) * s + az * d;
                    x = rx;
                    y = ry;
                    z = rz;
                }
                p[0] = x + pv.origin[0] + ax * pose[1];
                p[1] = y + pv.origin[1] + ay * pose[1];
                p[2] = z + pv.origin[2] + az * pose[1];
            }
            name = pv != null ? pv.parent : null;
        }
    }

    private void applyPose(WeaponDef def, String name, Map<String, float[]> poses, int depth, Map<String, Float> stretch, String rigid) {
        float[] pose;
        float[] idle;
        WeaponDef.Pivot pv = def.pivots.get(name);
        if (pv != null && pv.parent != null && depth < 8) {
            this.applyPose(def, pv.parent, poses, depth + 1, stretch, rigid);
        }
        if ((idle = def.idle.get(name)) != null) {
            this.idleMotion(def, name, idle);
        }
        float[] fArray = pose = poses != null ? poses.get(name) : null;
        if (pose != null) {
            Float f;
            Float f2 = f = stretch != null ? stretch.get(name) : null;
            WeaponRenderer.posePart(def, name, pose, name.equals(rigid) ? 0.0f : (f != null ? f.floatValue() : 1.0f));
        }
    }

    private static void posePart(WeaponDef def, String name, float[] pose, float stretchFactor) {
        WeaponDef.Pivot pv = def.pivots.get(name);
        float ox = 0.0f;
        float oy = 0.0f;
        float oz = 0.0f;
        float ax = 0.0f;
        float ay = 1.0f;
        float az = 0.0f;
        if (pv != null) {
            ox = pv.origin[0];
            oy = pv.origin[1];
            oz = pv.origin[2];
            float l = (float)Math.sqrt(pv.axis[0] * pv.axis[0] + pv.axis[1] * pv.axis[1] + pv.axis[2] * pv.axis[2]);
            if (l > 1.0E-6f) {
                ax = pv.axis[0] / l;
                ay = pv.axis[1] / l;
                az = pv.axis[2] / l;
            }
        }
        GlStateManager.func_179109_b((float)(ox + ax * pose[1]), (float)(oy + ay * pose[1]), (float)(oz + az * pose[1]));
        if (pose[0] != 0.0f) {
            GlStateManager.func_179114_b((float)pose[0], (float)ax, (float)ay, (float)az);
        }
        if (pose[2] != 1.0f) {
            float k = (Math.max(0.001f, pose[2]) - 1.0f) * stretchFactor;
            STRETCH.clear();
            STRETCH.put(new float[]{1.0f + k * ax * ax, k * ax * ay, k * ax * az, 0.0f, k * ay * ax, 1.0f + k * ay * ay, k * ay * az, 0.0f, k * az * ax, k * az * ay, 1.0f + k * az * az, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f});
            STRETCH.flip();
            GlStateManager.func_179110_a((FloatBuffer)STRETCH);
        }
        GlStateManager.func_179109_b((float)(-ox), (float)(-oy), (float)(-oz));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private boolean drawPixel(WeaponAssets a, int lod, Look look, Mode mode, boolean mirrored) {
        WeaponAssets px = a.pixelTwin();
        px.request(0, a.tier == WeaponAssets.Tier.FULL);
        PixelMesh pm = px.pixelMesh(a.tier == WeaponAssets.Tier.CARD ? 0 : lod);
        if (pm == null || px.pixelModel == null) {
            return false;
        }
        if (mirrored) {
            GL11.glFrontFace((int)2304);
        }
        try {
            switch (mode) {
                case SHADED: {
                    this.drawPixelShaded(px, pm, look);
                    return true;
                }
                case MASK: {
                    this.drawPixelMask(px, pm, look);
                    return true;
                }
                default: {
                    this.drawPixelBaked(px, look);
                    return true;
                }
            }
        }
        finally {
            if (mirrored) {
                GL11.glFrontFace((int)2305);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawPixelShaded(WeaponAssets px, PixelMesh pm, Look look) {
        WeaponShader.Program pp = this.shaders.pixel();
        if (pp == null || this.light == null) {
            this.drawPixelBaked(px, look);
            return;
        }
        WeaponDef def = px.def;
        WeaponSettings s = look.settings;
        WeaponOptions.Finish finish = look.finish(def);
        PixelPalette pal = px.palette(finish);
        pal.update(def, px.pixelModel, s, finish, FxFrame.currentFrame());
        pp.use();
        this.light.applyPixel(pp);
        pp.set1f("uFog", this.fog ? 1.0f : 0.0f);
        pp.set1f("uTime", this.time);
        pp.set1f("uFlat", this.flatShading() ? 1.0f : 0.0f);
        pp.set1f("uCalm", WeaponRenderer.calm() ? 1.0f : 0.0f);
        pp.set1f("uFinish", pal.pattern);
        pp.set1f("uHandle", pal.handle);
        pp.set2f("uAlong", pm.alongMin, pm.alongMax);
        pp.set1f("uPixel", pm.pixel);
        pp.set1f("uWear", s != null && s.wear != null ? s.wear.getFloat() / 100.0f : 0.0f);
        pp.set1f("uSeed", def.id.hashCode() & 0x3FF);
        pp.set1f("uSheen", look.enchant);
        pp.set1f("uGlint", look.glint);
        pp.set1f("uReveal", look.reveal);
        pp.set1f("uFlare", look.flare);
        pp.set1f("uGlow", s != null && s.glow != null ? s.glow.getFloat() : 1.0f);
        pp.set1f("uAlpha", look.alpha);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        if (look.enchant == 2) {
            GlStateManager.func_179138_g((int)(OpenGlHelper.field_77478_a + 2));
            Minecraft.func_71410_x().func_110434_K().func_110577_a(GLINT);
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        }
        WeaponRenderer.bind(0, pal.texture());
        boolean clearBlade = finish == WeaponOptions.Finish.ICE;
        boolean halos = this.pixelHalos();
        boolean ghost = look.alpha < 0.999f;
        float heat = look.heat < 0.0f ? def.heatIdle : look.heat;
        pp.set1f("uHeat", heat);
        pp.set1f("uHeatIdle", def.heatIdle);
        WeaponRenderer.setCore(pp, def);
        boolean edgeHalos = pal.edgeGlows || heat > 0.0f;
        pp.set1f("uBendFrom", def.bendFrom);
        float bendSet = 0.0f;
        boolean chainSet = false;
        if (def.chainPath != null) {
            float[] c = def.chainPath;
            pp.set4f("uChainPath", c[0], c[1], c[2], c[3]);
            pp.set1f("uChainPhase", look.chainPhase);
        }
        float[] cut = WeaponRenderer.extendCut(def, look, pm);
        float[] cutSet = null;
        pp.set4f("uClip", 0.0f, 0.0f, 0.0f, 1.0E9f);
        Map<String, float[]> poses = this.pixelPoses(def, look.poses);
        pm.begin();
        try {
            pp.set1f("uPass", 0.0f);
            for (PixelMesh.Part part : pm.parts) {
                if (WeaponRenderer.hidden(look, part.name) || WeaponRenderer.eyeHidden(def, look, part.name, true)) continue;
                bendSet = WeaponRenderer.pixelBend(pp, def, look, part.name, bendSet);
                chainSet = WeaponRenderer.pixelChain(pp, def, part.name, chainSet);
                cutSet = WeaponRenderer.pixelCut(pp, part.name.equals(def.extend) ? cut : WeaponRenderer.eyeCut(def, look, pm, part.name), cutSet);
                boolean pushed = WeaponRenderer.pushEye(def, look, pm, part, this.pushPose(def, part.name, poses, pm, cut != null));
                PixelMesh.draw(part.first, part.count);
                if (!clearBlade) {
                    PixelMesh.draw(part.bladeFirst, part.bladeCount);
                }
                WeaponRenderer.popPose(pushed);
            }
            boolean anyClear = clearBlade;
            boolean anyHalo = false;
            for (PixelMesh.Part part : pm.parts) {
                anyClear |= part.clearCount > 0;
                anyHalo |= part.haloCount > 0 || edgeHalos && part.edgeHaloCount > 0;
            }
            if (anyClear || (halos &= anyHalo)) {
                boolean pushed;
                GlStateManager.func_179147_l();
                GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
                GlStateManager.func_179132_a((boolean)false);
                if (anyClear) {
                    pp.set1f("uPass", 1.0f);
                    for (PixelMesh.Part part : pm.parts) {
                        if (WeaponRenderer.hidden(look, part.name) || WeaponRenderer.eyeHidden(def, look, part.name, true)) continue;
                        bendSet = WeaponRenderer.pixelBend(pp, def, look, part.name, bendSet);
                        chainSet = WeaponRenderer.pixelChain(pp, def, part.name, chainSet);
                        cutSet = WeaponRenderer.pixelCut(pp, part.name.equals(def.extend) ? cut : WeaponRenderer.eyeCut(def, look, pm, part.name), cutSet);
                        pushed = WeaponRenderer.pushEye(def, look, pm, part, this.pushPose(def, part.name, poses, pm, cut != null));
                        PixelMesh.draw(part.clearFirst, part.clearCount);
                        if (clearBlade) {
                            PixelMesh.draw(part.bladeFirst, part.bladeCount);
                        }
                        WeaponRenderer.popPose(pushed);
                    }
                }
                if (halos) {
                    pp.set1f("uPass", 2.0f);
                    for (PixelMesh.Part part : pm.parts) {
                        if (WeaponRenderer.hidden(look, part.name) || WeaponRenderer.eyeHidden(def, look, part.name, true)) continue;
                        bendSet = WeaponRenderer.pixelBend(pp, def, look, part.name, bendSet);
                        chainSet = WeaponRenderer.pixelChain(pp, def, part.name, chainSet);
                        cutSet = WeaponRenderer.pixelCut(pp, part.name.equals(def.extend) ? cut : WeaponRenderer.eyeCut(def, look, pm, part.name), cutSet);
                        pushed = WeaponRenderer.pushEye(def, look, pm, part, this.pushPose(def, part.name, poses, pm, cut != null));
                        PixelMesh.draw(part.haloFirst, part.haloCount);
                        if (edgeHalos) {
                            PixelMesh.draw(part.edgeHaloFirst, part.edgeHaloCount);
                        }
                        WeaponRenderer.popPose(pushed);
                    }
                }
                if (!ghost) {
                    GlStateManager.func_179132_a((boolean)true);
                }
                if (!this.baseBlend) {
                    GlStateManager.func_179084_k();
                }
            }
        }
        finally {
            PixelMesh.end();
            if (bendSet != 0.0f) {
                pp.set1f("uBend", 0.0f);
            }
            if (chainSet) {
                pp.set1f("uChain", 0.0f);
            }
            if (cutSet != null) {
                pp.set4f("uClip", 0.0f, 0.0f, 0.0f, 1.0E9f);
            }
            if (this.program != null) {
                this.program.use();
            } else {
                GL20.glUseProgram((int)0);
            }
        }
    }

    private static float[] extendCut(WeaponDef def, Look look, PixelMesh pm) {
        float l;
        float[] pose = def.extend != null && look.poses != null ? look.poses.get(def.extend) : null;
        WeaponDef.Pivot pv = pose != null && pose[2] < 0.999f ? def.pivots.get(def.extend) : null;
        PixelMesh.Part part = pv != null ? pm.part(def.extend) : null;
        float f = l = pv != null ? (float)Math.sqrt(pv.axis[0] * pv.axis[0] + pv.axis[1] * pv.axis[1] + pv.axis[2] * pv.axis[2]) : 0.0f;
        if (part == null || l < 1.0E-6f) {
            return null;
        }
        float ax = pv.axis[0] / l;
        float ay = pv.axis[1] / l;
        float az = pv.axis[2] / l;
        float lo = Float.MAX_VALUE;
        float hi = -3.4028235E38f;
        for (int k = 0; k < 8; ++k) {
            float d = ((k & 1) == 0 ? part.min[0] : part.max[0]) * ax + ((k & 2) == 0 ? part.min[1] : part.max[1]) * ay + ((k & 4) == 0 ? part.min[2] : part.max[2]) * az;
            lo = Math.min(lo, d);
            hi = Math.max(hi, d);
        }
        float origin = pv.origin[0] * ax + pv.origin[1] * ay + pv.origin[2] * az;
        float end = origin + Math.max(0.0f, pose[2]) * (hi - origin);
        return new float[]{ax, ay, az, lo + (float)Math.round((end - lo) / pm.pixel) * pm.pixel};
    }

    private static float[] pixelCut(WeaponShader.Program pp, float[] want, float[] set) {
        if (want == null ? set != null : !Arrays.equals(want, set)) {
            if (want != null) {
                pp.set4f("uClip", want[0], want[1], want[2], want[3]);
            } else {
                pp.set4f("uClip", 0.0f, 0.0f, 0.0f, 1.0E9f);
            }
        }
        return want;
    }

    private Map<String, float[]> pixelPoses(WeaponDef def, Map<String, float[]> poses) {
        if (def.eye == null || poses == null) {
            return poses;
        }
        this.eyelessPoses.clear();
        for (Map.Entry<String, float[]> e : poses.entrySet()) {
            if (def.eye.owns(e.getKey())) continue;
            this.eyelessPoses.put(e.getKey(), e.getValue());
        }
        return this.eyelessPoses.isEmpty() ? null : this.eyelessPoses;
    }

    private static boolean pushEye(WeaponDef def, Look look, PixelMesh pm, PixelMesh.Part part, boolean pushed) {
        WeaponDef.Eye e = def.eye;
        if (e == null) {
            return pushed;
        }
        float[] s = look.eye != null ? look.eye : EYE_REST;
        float dx = 0.0f;
        float dy = 0.0f;
        float dz = 0.0f;
        if (part.name.equals(e.pupil)) {
            float reach = Math.max(0.0f, (float)e.pixels[1] - s[2]);
            dx = s[0] * pm.pixel;
            dy = Math.max(-reach, Math.min(reach, s[1])) * pm.pixel;
            dz = s[3] < 0.0f ? -(part.min[2] + part.max[2]) : 0.0f;
        } else if (part.name.equals(e.upper)) {
            dy = -s[2] * pm.pixel;
        } else if (part.name.equals(e.lower)) {
            dy = s[2] * pm.pixel;
        }
        if (dx == 0.0f && dy == 0.0f && dz == 0.0f) {
            return pushed;
        }
        if (!pushed) {
            GlStateManager.func_179094_E();
        }
        GlStateManager.func_179109_b((float)dx, (float)dy, (float)dz);
        return true;
    }

    private static float[] eyeCut(WeaponDef def, Look look, PixelMesh pm, String part) {
        float[] fArray;
        boolean upper;
        WeaponDef.Eye e = def.eye;
        boolean bl = upper = e != null && part.equals(e.upper);
        if (e == null || !upper && !part.equals(e.lower)) {
            return null;
        }
        PixelMesh.Part gem = pm.part(e.gem);
        if (gem == null) {
            return null;
        }
        float frame = (look.eye != null ? look.eye : EYE_REST)[2] * pm.pixel;
        if (upper) {
            float[] fArray2 = new float[4];
            fArray2[0] = 0.0f;
            fArray2[1] = 1.0f;
            fArray2[2] = 0.0f;
            fArray = fArray2;
            fArray2[3] = gem.max[1] + frame;
        } else {
            float[] fArray3 = new float[4];
            fArray3[0] = 0.0f;
            fArray3[1] = -1.0f;
            fArray3[2] = 0.0f;
            fArray = fArray3;
            fArray3[3] = -(gem.min[1] - frame);
        }
        return fArray;
    }

    private static boolean eyeHidden(WeaponDef def, Look look, String part, boolean cut) {
        WeaponDef.Eye e = def.eye;
        if (e == null) {
            return false;
        }
        float frame = (look.eye != null ? look.eye : EYE_REST)[2];
        if (part.equals(e.pupil)) {
            return frame >= (float)e.pixels[2];
        }
        return !cut && (part.equals(e.upper) || part.equals(e.lower)) && frame < (float)e.pixels[2];
    }

    private static boolean pixelChain(WeaponShader.Program pp, WeaponDef def, String part, boolean set) {
        boolean on;
        boolean bl = on = def.chainPath != null && def.roleOf(part) == WeaponDef.Role.CHAIN;
        if (on != set) {
            pp.set1f("uChain", on ? 1.0f : 0.0f);
        }
        return on;
    }

    private static float pixelBend(WeaponShader.Program pp, WeaponDef def, Look look, String part, float set) {
        float b;
        float f = b = look.bend != 0.0f && def.roleOf(part) == WeaponDef.Role.BLADE ? look.bend : 0.0f;
        if (b != set) {
            pp.set1f("uBend", b);
        }
        return b;
    }

    private static boolean hidden(Look look, String part) {
        float[] pose = look.poses != null ? look.poses.get(part) : null;
        return pose != null && pose[3] < 0.5f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawPixelMask(WeaponAssets px, PixelMesh pm, Look look) {
        WeaponRenderer.bind(0, this.whiteTexture());
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        Map<String, float[]> poses = this.pixelPoses(px.def, look.poses);
        pm.beginShape();
        try {
            for (PixelMesh.Part part : pm.parts) {
                if (WeaponRenderer.hidden(look, part.name) || WeaponRenderer.eyeHidden(px.def, look, part.name, false)) continue;
                boolean pushed = WeaponRenderer.pushEye(px.def, look, pm, part, this.pushPose(px.def, part.name, poses, pm, false));
                PixelMesh.draw(part.first, part.count);
                PixelMesh.draw(part.bladeFirst, part.bladeCount);
                PixelMesh.draw(part.clearFirst, part.clearCount);
                WeaponRenderer.popPose(pushed);
            }
        }
        finally {
            PixelMesh.end();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawPixelBaked(WeaponAssets px, Look look) {
        PixelMesh pm = px.pixelMesh(0);
        if (pm == null || !pm.hasBaked() || px.pixelModel == null) {
            return;
        }
        WeaponDef def = px.def;
        WeaponSettings s = look.settings;
        WeaponOptions.Finish finish = look.finish(def);
        PixelPalette pal = px.palette(finish);
        pal.update(def, px.pixelModel, s, finish, FxFrame.currentFrame());
        long key = (long)(s != null ? s.version() : 0) * 1000003L + (long)finish.ordinal() * 7919L + (pal.animated ? ClientClock.millis() / 100L : 0L);
        if (pm.bakedKey != key) {
            px.bakeColors(pm, pal, s, key);
        }
        WeaponRenderer.bind(0, this.whiteTexture());
        RenderHelper.func_74519_b();
        GlStateManager.func_179091_B();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)look.alpha);
        Map<String, float[]> poses = this.pixelPoses(def, look.poses);
        pm.beginBaked();
        try {
            for (PixelMesh.Part part : pm.parts) {
                if (WeaponRenderer.hidden(look, part.name) || WeaponRenderer.eyeHidden(def, look, part.name, false)) continue;
                boolean pushed = WeaponRenderer.pushEye(def, look, pm, part, this.pushPose(def, part.name, poses, pm, false));
                PixelMesh.draw(part.bFirst, part.bCount);
                WeaponRenderer.popPose(pushed);
            }
            RenderHelper.func_74518_a();
            float bx = OpenGlHelper.lastBrightnessX;
            float by = OpenGlHelper.lastBrightnessY;
            OpenGlHelper.func_77475_a((int)OpenGlHelper.field_77476_b, (float)240.0f, (float)240.0f);
            for (PixelMesh.Part part : pm.parts) {
                if (WeaponRenderer.hidden(look, part.name) || WeaponRenderer.eyeHidden(def, look, part.name, false)) continue;
                boolean pushed = WeaponRenderer.pushEye(def, look, pm, part, this.pushPose(def, part.name, poses, pm, false));
                PixelMesh.draw(part.bGlowFirst, part.bGlowCount);
                PixelMesh.draw(part.bClearFirst, part.bClearCount);
                WeaponRenderer.popPose(pushed);
            }
            OpenGlHelper.func_77475_a((int)OpenGlHelper.field_77476_b, (float)bx, (float)by);
        }
        finally {
            PixelMesh.end();
            GlStateManager.func_179117_G();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            RenderHelper.func_74518_a();
        }
    }

    private boolean pushPose(WeaponDef def, String name, Map<String, float[]> poses, PixelMesh pm, boolean cutExtend) {
        if (!WeaponRenderer.moves(def, name, poses, 0)) {
            return false;
        }
        GlStateManager.func_179094_E();
        this.applyPose(def, name, poses, 0, pm.stretch, cutExtend ? def.extend : null);
        return true;
    }

    private static void popPose(boolean pushed) {
        if (pushed) {
            GlStateManager.func_179121_F();
        }
    }

    static void growForPoses(WeaponDef def, PixelMesh mesh, Map<String, float[]> poses, float[] bounds) {
        if (mesh == null) {
            return;
        }
        for (int i = 0; i < 3; ++i) {
            bounds[i] = Math.min(bounds[i], mesh.min[i]);
            bounds[3 + i] = Math.max(bounds[3 + i], mesh.max[i]);
        }
        if (poses == null && def.idle.isEmpty()) {
            return;
        }
        for (PixelMesh.Part part : mesh.parts) {
            WeaponDef.Pivot pp;
            float dz;
            float dy;
            float dx;
            WeaponDef.Pivot pv = def.pivots.get(part.name);
            if (pv == null || !WeaponRenderer.moves(def, part.name, poses, 0)) continue;
            float[] pose = poses != null ? poses.get(part.name) : null;
            float reach = 0.0f;
            for (int k = 0; k < 8; ++k) {
                float x = (k & 1) == 0 ? part.min[0] : part.max[0];
                float y = (k & 2) == 0 ? part.min[1] : part.max[1];
                float z = (k & 4) == 0 ? part.min[2] : part.max[2];
                dx = x - pv.origin[0];
                dy = y - pv.origin[1];
                dz = z - pv.origin[2];
                reach = Math.max(reach, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
            if (pose != null) {
                reach = reach * Math.max(1.0f, pose[2]) + Math.abs(pose[1]);
            }
            float[] center = pv.origin;
            String parent = pv.parent;
            for (int depth = 0; parent != null && depth < 8 && (pp = def.pivots.get(parent)) != null; ++depth) {
                dx = center[0] - pp.origin[0];
                dy = center[1] - pp.origin[1];
                dz = center[2] - pp.origin[2];
                reach += (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
                center = pp.origin;
                parent = pp.parent;
            }
            for (int i = 0; i < 3; ++i) {
                bounds[i] = Math.min(bounds[i], center[i] - reach);
                bounds[3 + i] = Math.max(bounds[3 + i], center[i] + reach);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawMask(WeaponAssets a, WeaponMesh mesh, Look look) {
        WeaponRenderer.bind(0, a.albedo >= 0 ? a.albedo : this.whiteTexture());
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        mesh.begin();
        try {
            for (WeaponMesh.Part part : mesh.parts) {
                float[] pose;
                float[] fArray = pose = look.poses != null ? look.poses.get(part.name) : null;
                if (pose != null && pose[3] < 0.5f || a.def.roleOf(part.name) == WeaponDef.Role.CHAIN) continue;
                this.drawPosed(a.def, mesh, part, look.poses);
            }
        }
        finally {
            WeaponMesh.end();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawSimple(WeaponAssets a, WeaponMesh mesh, Look look) {
        WeaponSettings s = look.settings;
        WeaponDef def = a.def;
        WeaponOptions.Finish finish = look.finish(def);
        RenderHelper.func_74519_b();
        GlStateManager.func_179091_B();
        mesh.begin();
        try {
            for (WeaponMesh.Part part : mesh.parts) {
                int c;
                float[] pose;
                float[] fArray = pose = look.poses != null ? look.poses.get(part.name) : null;
                if (pose != null && pose[3] < 0.5f || def.roleOf(part.name) == WeaponDef.Role.CHAIN) continue;
                boolean painted = false;
                if (part.name.endsWith("#static")) {
                    WeaponRenderer.bind(0, this.whiteTexture());
                    GlStateManager.func_179131_c((float)0.34f, (float)0.35f, (float)0.37f, (float)look.alpha);
                    this.drawPosed(def, mesh, part, look.poses);
                    continue;
                }
                switch (def.roleOf(part.name)) {
                    case BLADE: {
                        c = finish == WeaponOptions.Finish.PAINTED && s != null && s.paint != null ? s.paint.getColor(0.5f) : finish.swatch;
                        break;
                    }
                    case METAL: {
                        c = def.metalColor;
                        break;
                    }
                    case HANDLE: {
                        c = s != null && s.handleColor != null ? s.handleColor.getColor(0.5f) : def.handleColor;
                        break;
                    }
                    case ACCENT: 
                    case ENERGY: 
                    case PAINT: {
                        c = s != null && s.accent != null ? s.accent.getColor(0.5f) : def.accentColor;
                        break;
                    }
                    default: {
                        c = -1;
                        painted = true;
                    }
                }
                WeaponRenderer.bind(0, painted && a.albedo >= 0 ? a.albedo : this.whiteTexture());
                GlStateManager.func_179131_c((float)((float)(c >> 16 & 0xFF) / 255.0f), (float)((float)(c >> 8 & 0xFF) / 255.0f), (float)((float)(c & 0xFF) / 255.0f), (float)look.alpha);
                this.drawPosed(def, mesh, part, look.poses);
            }
        }
        finally {
            WeaponMesh.end();
            RenderHelper.func_74518_a();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
    }

    private static void bind(int unit, int texture) {
        GlStateManager.func_179138_g((int)(OpenGlHelper.field_77478_a + unit));
        GlStateManager.func_179144_i((int)texture);
        if (unit != 0) {
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        }
    }

    int whiteTexture() {
        if (this.white < 0) {
            this.white = TextureUtil.func_110996_a();
            GlStateManager.func_179144_i((int)this.white);
            ByteBuffer px = BufferUtils.createByteBuffer((int)4);
            px.put((byte)-1).put((byte)-1).put((byte)-1).put((byte)-1).flip();
            GL11.glTexParameteri((int)3553, (int)10241, (int)9728);
            GL11.glTexParameteri((int)3553, (int)10240, (int)9728);
            GL11.glTexImage2D((int)3553, (int)0, (int)32856, (int)1, (int)1, (int)0, (int)6408, (int)5121, (ByteBuffer)px);
        }
        return this.white;
    }

    static final class Look {
        WeaponSettings settings;
        float alpha = 1.0f;
        int enchant;
        float heat = -1.0f;
        float seed;
        float glint = -1.0f;
        Map<String, float[]> poses;
        WeaponOptions.Finish finish;
        float chainPhase;
        float reveal = 10000.0f;
        float flare;
        float bend;
        boolean pixel;
        float bowBend;
        float bowPull;
        boolean bowNocked;
        float[] eye;

        Look() {
        }

        Look set(WeaponSettings s) {
            this.settings = s;
            this.alpha = 1.0f;
            this.enchant = 0;
            this.heat = -1.0f;
            this.seed = 0.0f;
            this.glint = -1.0f;
            this.poses = null;
            this.finish = null;
            this.chainPhase = 0.0f;
            this.reveal = 10000.0f;
            this.flare = 0.0f;
            this.bend = 0.0f;
            this.pixel = false;
            this.bowBend = 0.0f;
            this.bowPull = 0.0f;
            this.bowNocked = false;
            this.eye = null;
            return this;
        }

        Look copy(Look o) {
            this.settings = o.settings;
            this.alpha = o.alpha;
            this.enchant = o.enchant;
            this.heat = o.heat;
            this.seed = o.seed;
            this.glint = o.glint;
            this.poses = o.poses;
            this.finish = o.finish;
            this.chainPhase = o.chainPhase;
            this.reveal = o.reveal;
            this.flare = o.flare;
            this.bend = o.bend;
            this.pixel = o.pixel;
            this.bowBend = o.bowBend;
            this.bowPull = o.bowPull;
            this.bowNocked = o.bowNocked;
            this.eye = o.eye;
            return this;
        }

        WeaponOptions.Finish finish(WeaponDef def) {
            if (this.finish != null) {
                return this.finish;
            }
            WeaponOptions.Finish f = this.settings != null ? this.settings.effectiveFinish() : WeaponOptions.Finish.of(def.finish);
            return f != null ? f : WeaponOptions.Finish.STEEL_POLISHED;
        }
    }

    static enum Mode {
        SHADED,
        MASK,
        SIMPLE;

    }
}


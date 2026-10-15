/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.entity.Entity
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.ui.nametag;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudFont;
import com.furiah.visuals.hud.HudGl;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPanel;
import com.furiah.visuals.hud.ScreenProjection;
import com.furiah.visuals.module.ui.LabyCompat;
import com.furiah.visuals.module.ui.nametag.MyName;
import com.furiah.visuals.module.ui.nametag.NameGlow;
import com.furiah.visuals.module.ui.nametag.NametagElement;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.setting.ColorSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class NametagRenderer {
    static final float UNIT = 0.02666667f;
    private static final int FAINT = 32;
    private final NametagElement e;
    final NameGlow glow = new NameGlow();
    private float fov = Float.NaN;
    private int glows;
    private HudLook look;
    private static boolean reported;
    private static final float SEE_THROUGH = 0.25f;
    private static final int ARC = 6;

    NametagRenderer(NametagElement e) {
        this.e = e;
    }

    void newFrame() {
        this.fov = ScreenProjection.fieldOfView();
        this.glows = 0;
        this.look = this.e.look(Ui.px);
    }

    private static void faceCamera(RenderManager rm) {
        boolean front = Minecraft.func_71410_x().field_71474_y.field_74320_O == 2;
        float yaw = rm.field_78735_i;
        float pitch = rm.field_78732_j;
        float[] laby = LabyCompat.cameraAngles();
        if (laby != null) {
            yaw = laby[0] + (front ? 180.0f : 0.0f);
            pitch = laby[1];
        }
        GlStateManager.func_179114_b((float)(-yaw), (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.func_179114_b((float)(front ? -pitch : pitch), (float)1.0f, (float)0.0f, (float)0.0f);
    }

    private float pixelsPerBlock(double distance) {
        float f = Float.isNaN(this.fov) ? 70.0f : this.fov;
        double half = Math.tan(Math.toRadians(f) / 2.0);
        return (float)((double)Minecraft.func_71410_x().field_71440_d / 2.0 / (Math.max(0.05, distance) * half));
    }

    static float quantize(float px) {
        float p = Math.max(0.7f, Math.min(8.0f, px));
        long k = Math.round(Math.log(p) / Math.log(Math.sqrt(2.0)));
        return (float)Math.pow(Math.sqrt(2.0), k);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawWorld(Entity entity, String str, double x, double y, double z, NametagElement.Who who, boolean sneaking, RenderManager rm) {
        int outerProgram;
        float size = this.e.size.getFloat() / 100.0f;
        double ay = y + (double)entity.field_70131_O + 0.5;
        double dist = Math.sqrt(x * x + ay * ay + z * z);
        float px = NametagRenderer.quantize(this.pixelsPerBlock(dist) * 0.02666667f * size);
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        GlStateManager.func_179094_E();
        boolean shaders = OptiFineCompat.shadersActive();
        if (!reported && LabyCompat.present()) {
            reported = true;
            FuriahsVisuals.LOG.info("UI: GL state before the first restyled name (LabyMod): {}", new Object[]{HudGl.describeState()});
        }
        int n = outerProgram = shaders ? 0 : HudGl.program();
        if (outerProgram != 0) {
            GL20.glUseProgram((int)0);
        }
        if (!shaders) {
            Ui.beginFrameQuick(0);
        }
        try {
            GlStateManager.func_179109_b((float)((float)x), (float)((float)ay), (float)((float)z));
            GL11.glNormal3f((float)0.0f, (float)1.0f, (float)0.0f);
            NametagRenderer.faceCamera(rm);
            GlStateManager.func_179152_a((float)-0.02666667f, (float)-0.02666667f, (float)0.02666667f);
            if (sneaking) {
                GlStateManager.func_179109_b((float)0.0f, (float)9.374999f, (float)0.0f);
            }
            float dy = "deadmau5".equals(str) ? -10.0f : 0.0f;
            GlStateManager.func_179109_b((float)0.0f, (float)(8.0f + dy), (float)0.0f);
            GlStateManager.func_179152_a((float)size, (float)size, (float)1.0f);
            GlStateManager.func_179109_b((float)0.0f, (float)(-8.0f - dy), (float)0.0f);
            Ui.px = px;
            Ui.offsetY = 0.0f;
            if (this.look == null) {
                this.look = this.e.look(px);
            }
            HudGl.set(2896, false);
            HudGl.set(3008, false);
            HudGl.set(3042, true);
            HudGl.blendFunc(770, 771, 1, 0);
            HudGl.set(3553, true);
            if (sneaking) {
                HudGl.set(2929, true);
                HudGl.depthMask(false);
                this.background(str, who, dy, shaders, 1.0f, Part.FULL);
                this.text(str, who, dy, 32);
                this.depthOnly(str, dy);
            } else {
                HudGl.set(2929, false);
                HudGl.depthMask(false);
                this.background(str, who, dy, shaders, 1.0f, Part.BEHIND);
                this.text(str, who, dy, 32);
                HudGl.set(2929, true);
                this.background(str, who, dy, shaders, 1.0f, Part.FRONT);
                this.drawGlow(str, who, dy);
                this.text(str, who, dy, 255);
                this.depthOnly(str, dy);
            }
        }
        finally {
            if (!shaders) {
                Ui.endFrame();
            }
            if (outerProgram != 0) {
                GL20.glUseProgram((int)outerProgram);
            }
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
            HudFont.setOnLight(false);
            HudFont.setTint(null);
            GlStateManager.func_179126_j();
            GlStateManager.func_179132_a((boolean)true);
            GlStateManager.func_179098_w();
            GlStateManager.func_179141_d();
            GlStateManager.func_179145_e();
            GlStateManager.func_179084_k();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            GlStateManager.func_179121_F();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void depthOnly(String str, float dy) {
        HudGl.colorMask(false);
        HudGl.set(3008, true);
        GlStateManager.func_179092_a((int)516, (float)0.5f);
        HudGl.depthMask(true);
        try {
            boolean shadow = this.e.shadow.get();
            if (this.modFont()) {
                HudFont.draw(str, -HudFont.width(str) / 2.0f, dy, -1, shadow);
            } else {
                FontRenderer fr = NametagRenderer.font();
                MyName.drawVanilla(fr, str, -fr.func_78256_a(str) / 2, dy, -1, shadow, null);
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                GlStateManager.func_179147_l();
                GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
            }
        }
        finally {
            GlStateManager.func_179092_a((int)516, (float)0.1f);
            HudGl.set(3008, false);
            HudGl.colorMask(true);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawFlat(String str, NametagElement.Who who, boolean sneaking, boolean behind) {
        this.look = this.e.look(Ui.px);
        try {
            if (sneaking || behind) {
                this.background(str, who, 0.0f, false, 1.0f, behind ? Part.BEHIND : Part.FULL);
                this.text(str, who, 0.0f, 32);
            } else {
                this.background(str, who, 0.0f, false, 1.0f, Part.FULL);
                this.drawGlow(str, who, 0.0f);
                this.text(str, who, 0.0f, 255);
            }
        }
        finally {
            HudFont.setOnLight(false);
            HudFont.setTint(null);
        }
    }

    private boolean modFont() {
        return this.e.font.get() == ScoreboardElement.Font.MOD;
    }

    private static FontRenderer font() {
        return Minecraft.func_71410_x().field_71466_p;
    }

    private float width(String str) {
        return this.modFont() ? HudFont.width(str) : (float)NametagRenderer.font().func_78256_a(str);
    }

    private boolean hasBackground(NametagElement.Who who) {
        return who == NametagElement.Who.ME ? this.e.myBackground.get() : this.e.othersBackground.get();
    }

    private boolean rounded() {
        return this.e.shape.get() == NametagElement.Shape.ROUNDED;
    }

    private void background(String str, NametagElement.Who who, float dy, boolean shaders, float alpha, Part part) {
        int edge;
        float fa;
        if (!this.hasBackground(who)) {
            return;
        }
        float w = this.width(str);
        if (!this.rounded()) {
            if (part != Part.FRONT) {
                int j = (int)Math.ceil(w) / 2;
                NametagRenderer.fillRect(-j - 1, -1.0f + dy, j + 1, 8.0f + dy, ColorUtil.mulAlpha(0x40000000, alpha));
            }
            return;
        }
        float x0 = -w / 2.0f - 2.5f;
        float y0 = -1.5f + dy;
        float bw = w + 5.0f;
        float bh = 10.0f;
        float r = Math.min(this.look.radius, bh / 2.0f);
        int full = this.look.bg(alpha);
        float a = (float)(full >>> 24) / 255.0f;
        float seen = Math.min(a, 0.25f * alpha);
        float f = part == Part.BEHIND ? seen : (part == Part.FRONT ? (seen >= 1.0f ? 0.0f : (a - seen) / (1.0f - seen)) : (fa = a));
        if (fa > 0.002f) {
            int fill = ColorUtil.withAlpha(full, fa);
            if (shaders) {
                NametagRenderer.roundMesh(x0, y0, bw, bh, r, fill);
            } else {
                Ui.roundRect(x0, y0, bw, bh, r, fill);
            }
        }
        if (part == Part.BEHIND) {
            return;
        }
        int n = this.e.outline.get() ? ColorUtil.mulAlpha(this.look.colors.accent | 0xFF000000, 0.95f * alpha) : (edge = this.look.outline ? ColorUtil.mulAlpha(this.look.colors.outline, alpha) : 0);
        if (edge != 0) {
            if (shaders) {
                NametagRenderer.roundMeshOutline(x0, y0, bw, bh, r, Math.max(0.6f, 1.0f / Ui.px), edge);
            } else {
                Ui.outline(x0, y0, bw, bh, r, Math.max(1.0f, (float)Math.round(Ui.px * 0.6f)) / Ui.px, edge);
            }
        }
        if (this.look.glint && !shaders) {
            HudPanel.glint(x0, y0, bw, bh, r, this.look.colors.accent, this.look.global, this.look.colors.light, alpha);
        }
    }

    private void text(String str, NametagElement.Who who, float dy, int alpha) {
        boolean light = this.rounded() && this.hasBackground(who) && this.look.colors.light;
        int base = light ? this.look.colors.text & 0xFFFFFF : 0xFFFFFF;
        int color = alpha << 24 | base;
        int[] tint = who == NametagElement.Who.ME && this.e.customName() ? MyName.tintFormatted(this.e, str, NametagElement.myName(), ColorSetting.clock(), base) : null;
        boolean shadow = this.e.shadow.get();
        if (this.modFont()) {
            HudFont.setOnLight(light);
            HudFont.setTint(tint);
            float w = HudFont.width(str);
            HudFont.draw(str, -w / 2.0f, dy, color, shadow);
            HudFont.setTint(null);
            HudFont.setOnLight(false);
        } else {
            FontRenderer fr = NametagRenderer.font();
            MyName.drawVanilla(fr, str, -fr.func_78256_a(str) / 2, dy, color, shadow, tint);
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        }
    }

    private void drawGlow(String str, NametagElement.Who who, float dy) {
        NametagElement.Glow mode = this.e.glow.get();
        if (mode == NametagElement.Glow.OFF || who == NametagElement.Who.THING || mode == NametagElement.Glow.MINE && who != NametagElement.Who.ME) {
            return;
        }
        String plain = MyName.plain(str);
        NameGlow.Entry g = this.glow.get(plain, false);
        if (g == null) {
            return;
        }
        ++this.glows;
        float w = this.width(str);
        final double time = ColorSetting.clock();
        String name = NametagElement.myName();
        int nameAt = plain.indexOf(who == NametagElement.Who.ME ? name : NametagRenderer.stripRank(plain));
        int[] own = MyName.ownColors(str, 0xFFFFFF);
        final int single = nameAt >= 0 && nameAt < own.length ? own[nameAt] : (own.length > 0 ? own[own.length - 1] : 0xFFFFFF);
        final boolean custom = who == NametagElement.Who.ME && this.e.nameColor.get() != NametagElement.NameColor.VANILLA;
        NameGlow.Colors colors = new NameGlow.Colors(){

            @Override
            public int at(float t) {
                return custom ? NametagRenderer.this.e.nameColorAt(t, time) : single;
            }
        };
        NameGlow.draw(g, -w / 2.0f, dy, w, colors, Math.min(1.0f, this.e.glowStrength.getFloat() * 0.95f));
    }

    private static String stripRank(String plain) {
        int space = plain.lastIndexOf(32);
        return space >= 0 && space + 1 < plain.length() ? plain.substring(space + 1) : plain;
    }

    private static void fillRect(float x0, float y0, float x1, float y1, int c) {
        GlStateManager.func_179090_x();
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int b = c & 0xFF;
        int a = c >>> 24;
        wr.func_181662_b((double)x0, (double)y0, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)x0, (double)y1, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)x1, (double)y1, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        wr.func_181662_b((double)x1, (double)y0, 0.0).func_181669_b(r, g, b, a).func_181675_d();
        tess.func_78381_a();
        GlStateManager.func_179098_w();
    }

    private static float[] edge(float x, float y, float w, float h, float r, float inset) {
        float[] out = new float[56];
        float[][] corners = new float[][]{{x + r, y + r, 270.0f}, {x + r, y + h - r, 180.0f}, {x + w - r, y + h - r, 90.0f}, {x + w - r, y + r, 0.0f}};
        float rr = Math.max(0.0f, r - inset);
        int n = 0;
        for (float[] k : corners) {
            for (int i = 0; i <= 6; ++i) {
                double a = Math.toRadians(k[2] - 90.0f * (float)i / 6.0f);
                out[n++] = k[0] + (float)Math.cos(a) * rr;
                out[n++] = k[1] + (float)Math.sin(a) * rr;
            }
        }
        return out;
    }

    private static void roundMesh(float x, float y, float w, float h, float r, int c) {
        float[] p = NametagRenderer.edge(x, y, w, h, r, 0.0f);
        GlStateManager.func_179090_x();
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(6, DefaultVertexFormats.field_181706_f);
        int cr = c >> 16 & 0xFF;
        int cg = c >> 8 & 0xFF;
        int cb = c & 0xFF;
        int ca = c >>> 24;
        wr.func_181662_b((double)(x + w / 2.0f), (double)(y + h / 2.0f), 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
        for (int i = 0; i < p.length; i += 2) {
            wr.func_181662_b((double)p[i], (double)p[i + 1], 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
        }
        wr.func_181662_b((double)p[0], (double)p[1], 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
        tess.func_78381_a();
        GlStateManager.func_179098_w();
    }

    private static void roundMeshOutline(float x, float y, float w, float h, float r, float t, int c) {
        float[] o = NametagRenderer.edge(x, y, w, h, r, 0.0f);
        float[] in = NametagRenderer.edge(x + t, y + t, w - 2.0f * t, h - 2.0f * t, Math.max(0.0f, r - t), 0.0f);
        GlStateManager.func_179090_x();
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        int cr = c >> 16 & 0xFF;
        int cg = c >> 8 & 0xFF;
        int cb = c & 0xFF;
        int ca = c >>> 24;
        int n = o.length / 2;
        for (int i = 0; i < n; ++i) {
            int a = i * 2;
            int b = (i + 1) % n * 2;
            wr.func_181662_b((double)o[a], (double)o[a + 1], 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
            wr.func_181662_b((double)o[b], (double)o[b + 1], 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
            wr.func_181662_b((double)in[b], (double)in[b + 1], 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
            wr.func_181662_b((double)in[a], (double)in[a + 1], 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
        }
        tess.func_78381_a();
        GlStateManager.func_179098_w();
    }

    void forget() {
        this.glow.clear();
    }

    String describeForTest() {
        return this.glow.size() + " glows kept, " + this.glows + " drawn last frame";
    }

    String frameCostForTest() {
        return "";
    }

    static enum Part {
        BEHIND,
        FRONT,
        FULL;

    }
}


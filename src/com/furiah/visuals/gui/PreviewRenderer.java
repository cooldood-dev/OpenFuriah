/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelPlayer
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.util.glu.Project
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.PoseSnapshot;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import java.nio.IntBuffer;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

final class PreviewRenderer {
    private static final float DISTANCE = 7.2f;
    private static final float FOV = 30.0f;
    private static final float FOCUS_Y = 1.3f;
    private static final IntBuffer VIEWPORT = BufferUtils.createIntBuffer((int)16);
    private float yaw = 28.0f;
    private float pitch = 12.0f;
    private float idle = 10.0f;
    private float time;
    private boolean dragging;
    private boolean moved;
    private float lastX;
    private float lastY;
    private final Camera camera = new Camera();
    private final Set<String> reported = new HashSet<String>();
    private ModelPlayer wideModel;
    private ModelPlayer slimModel;

    PreviewRenderer() {
    }

    void startDrag(float mx, float my) {
        this.dragging = true;
        this.moved = false;
        this.lastX = mx;
        this.lastY = my;
    }

    void drag(float mx, float my) {
        if (!this.dragging) {
            return;
        }
        float dx = mx - this.lastX;
        float dy = my - this.lastY;
        if (Math.abs(dx) + Math.abs(dy) > 0.5f) {
            this.moved = true;
        }
        this.yaw += dx * 1.1f;
        this.pitch = Math.max(-10.0f, Math.min(55.0f, this.pitch + dy * 0.6f));
        this.lastX = mx;
        this.lastY = my;
        this.idle = 0.0f;
    }

    boolean endDrag() {
        boolean click = this.dragging && !this.moved;
        this.dragging = false;
        return click;
    }

    boolean isDragging() {
        return this.dragging;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void render(Module module, float x, float y, float w, float h, float dt) {
        Minecraft mc = Minecraft.func_71410_x();
        this.time += dt;
        if (!this.dragging) {
            this.idle += dt;
            this.yaw += dt * 14.0f * Easing.smoothstep(1.5f, 3.5f, this.idle);
        }
        int vx = Math.round(x * Ui.px);
        int vw = Math.round(w * Ui.px);
        int vh = Math.round(h * Ui.px);
        int vy = mc.field_71440_d - Math.round((y + h + Ui.offsetY) * Ui.px);
        if (vw < 8 || vh < 8) {
            return;
        }
        VIEWPORT.clear();
        GL11.glGetInteger((int)2978, (IntBuffer)VIEWPORT);
        int oldX = VIEWPORT.get(0);
        int oldY = VIEWPORT.get(1);
        int oldW = VIEWPORT.get(2);
        int oldH = VIEWPORT.get(3);
        Ui.pushScissor(x, y, w, h);
        GlStateManager.func_179086_m((int)256);
        GlStateManager.func_179083_b((int)vx, (int)vy, (int)vw, (int)vh);
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179096_D();
        Project.gluPerspective((float)30.0f, (float)((float)vw / (float)vh), (float)0.05f, (float)100.0f);
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        GlStateManager.func_179096_D();
        GlStateManager.func_179109_b((float)0.0f, (float)0.0f, (float)-7.2f);
        GlStateManager.func_179114_b((float)this.pitch, (float)1.0f, (float)0.0f, (float)0.0f);
        GlStateManager.func_179114_b((float)this.yaw, (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.func_179109_b((float)((float)(-module.getPreviewFocusX())), (float)-1.3f, (float)((float)(-module.getPreviewFocusZ())));
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179143_c((int)515);
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        try {
            FxFrame.nextFrame();
            try {
                module.renderPreviewBackdrop(dt, this.yaw, this.pitch);
            }
            catch (LinkageError | RuntimeException e) {
                this.reportOnce(module, e);
            }
            this.drawFloor();
            double lift = module.getPreviewModelOffsetY();
            if (module.showsPreviewMannequin()) {
                this.drawMannequin(mc, this.time, lift);
            }
            try {
                module.renderPreview(dt);
            }
            catch (LinkageError | RuntimeException e) {
                this.reportOnce(module, e);
            }
        }
        finally {
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
            GlStateManager.func_179083_b((int)oldX, (int)oldY, (int)oldW, (int)oldH);
            GlStateManager.func_179086_m((int)256);
            Ui.popScissor();
        }
    }

    private void reportOnce(Module module, Throwable e) {
        if (this.reported.add(module.getId())) {
            FuriahsVisuals.LOG.error("Preview of '{}' failed (further errors are not logged)", new Object[]{module.getName(), e});
        }
    }

    private void drawFloor() {
        Textures.ensureLoaded();
        RenderState.begin();
        try {
            this.camera.captureModelView();
            Vfx.setCamera(this.camera);
            Vfx.flatSprite(Textures.GLOW, 0.0, 0.0, 0.0, 1.9, 0.0, 0x2EFFFFFF);
            Vfx.flatRing(Textures.LINE_CORE, 0.0, 0.0, 0.0, 1.45, 0.015, 96, 0x1CFFFFFF);
            Vfx.flatRing(Textures.LINE_CORE, 0.0, 0.0, 0.0, 2.2, 0.012, 96, 0x10FFFFFF);
        }
        finally {
            RenderState.end();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawMannequin(Minecraft mc, float time, double lift) {
        ResourceLocation skin = SkinHooks.ownSkin();
        boolean slim = SkinHooks.ownSlim();
        ModelPlayer model = slim ? this.slimModel() : this.wideModel();
        PreviewRenderer.pose(model, time * 20.0f);
        PoseSnapshot.PREVIEW_MANNEQUIN.mannequin(time * 20.0f, slim, lift);
        GlStateManager.func_179094_E();
        GlStateManager.func_179137_b((double)0.0, (double)lift, (double)0.0);
        GlStateManager.func_179098_w();
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179084_k();
        GlStateManager.func_179141_d();
        GlStateManager.func_179092_a((int)516, (float)0.1f);
        GlStateManager.func_179129_p();
        GlStateManager.func_179091_B();
        GlStateManager.func_179142_g();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        RenderHelper.func_74519_b();
        try {
            mc.func_110434_K().func_110577_a(skin);
            GlStateManager.func_179114_b((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            GlStateManager.func_179152_a((float)-1.0f, (float)-1.0f, (float)1.0f);
            GlStateManager.func_179152_a((float)0.9375f, (float)0.9375f, (float)0.9375f);
            GlStateManager.func_179109_b((float)0.0f, (float)-1.5078125f, (float)0.0f);
            float s = 0.0625f;
            model.field_78116_c.func_78785_a(s);
            model.field_78115_e.func_78785_a(s);
            model.field_178723_h.func_78785_a(s);
            model.field_178724_i.func_78785_a(s);
            model.field_178721_j.func_78785_a(s);
            model.field_178722_k.func_78785_a(s);
            model.field_178720_f.func_78785_a(s);
            model.field_178730_v.func_78785_a(s);
            model.field_178732_b.func_78785_a(s);
            model.field_178734_a.func_78785_a(s);
            model.field_178731_d.func_78785_a(s);
            model.field_178733_c.func_78785_a(s);
        }
        finally {
            RenderHelper.func_74518_a();
            GlStateManager.func_179101_C();
            GlStateManager.func_179119_h();
            GlStateManager.func_179147_l();
            GlStateManager.func_179121_F();
        }
    }

    private static void pose(ModelPlayer m, float ageInTicks) {
        ModelRenderer[] parts;
        for (ModelRenderer part : parts = new ModelRenderer[]{m.field_78116_c, m.field_178720_f, m.field_78115_e, m.field_178723_h, m.field_178724_i, m.field_178721_j, m.field_178722_k}) {
            part.field_78795_f = 0.0f;
            part.field_78796_g = 0.0f;
            part.field_78808_h = 0.0f;
        }
        float sway = (float)Math.cos(ageInTicks * 0.09f) * 0.05f + 0.05f;
        float swing = (float)Math.sin(ageInTicks * 0.067f) * 0.05f;
        m.field_178723_h.field_78808_h = sway;
        m.field_178724_i.field_78808_h = -sway;
        m.field_178723_h.field_78795_f = swing;
        m.field_178724_i.field_78795_f = -swing;
        ModelBase.func_178685_a((ModelRenderer)m.field_178723_h, (ModelRenderer)m.field_178732_b);
        ModelBase.func_178685_a((ModelRenderer)m.field_178724_i, (ModelRenderer)m.field_178734_a);
        ModelBase.func_178685_a((ModelRenderer)m.field_178721_j, (ModelRenderer)m.field_178731_d);
        ModelBase.func_178685_a((ModelRenderer)m.field_178722_k, (ModelRenderer)m.field_178733_c);
        ModelBase.func_178685_a((ModelRenderer)m.field_78115_e, (ModelRenderer)m.field_178730_v);
        ModelBase.func_178685_a((ModelRenderer)m.field_78116_c, (ModelRenderer)m.field_178720_f);
    }

    private ModelPlayer wideModel() {
        if (this.wideModel == null) {
            this.wideModel = new ModelPlayer(0.0f, false);
        }
        return this.wideModel;
    }

    private ModelPlayer slimModel() {
        if (this.slimModel == null) {
            this.slimModel = new ModelPlayer(0.0f, true);
        }
        return this.slimModel;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.client.shader.Framebuffer
 *  org.lwjgl.opengl.ContextCapabilities
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.render.post;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.post.PostChain;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

public final class PostFrame {
    private static final long CHECK_MS = 2000L;
    private static final int FIRST_CHECKS = 20;
    private final GlSave save = new GlSave();
    private int fbo;
    private int width;
    private int height;
    private int vanillaTexture;
    private boolean running;
    private int colorTex;
    private int depthTex;
    private int texW;
    private int texH;
    private boolean colorValid;
    private boolean depthValid;
    private final int[] checks = new int[PostChain.Point.values().length];
    private final long[] nextCheck = new long[PostChain.Point.values().length];
    private final boolean[] askDriver = new boolean[PostChain.Point.values().length];
    private int point;
    private int sizeVersion;
    private int lastW = -1;
    private int lastH = -1;
    private static Boolean floatTextures;

    boolean begin(Minecraft mc, PostChain.Point at) {
        int w = mc.field_71443_c;
        int h = mc.field_71440_d;
        if (w <= 0 || h <= 0) {
            return false;
        }
        this.point = at.ordinal();
        Framebuffer main = mc.func_147110_a();
        boolean vanilla = OpenGlHelper.func_148822_b() && main != null && main.field_147616_f >= 0;
        int expectFbo = vanilla ? main.field_147616_f : 0;
        int expectW = vanilla ? main.field_147621_c : w;
        int expectH = vanilla ? main.field_147618_d : h;
        long now = System.currentTimeMillis();
        if (this.askDriver[this.point] || this.checks[this.point] < 20 || now >= this.nextCheck[this.point]) {
            this.save.save();
            int bound = this.save.drawFramebuffer();
            int[] vp = this.save.viewport();
            if (!(this.askDriver[this.point] || bound == expectFbo && vp[0] == 0 && vp[1] == 0 && vp[2] == expectW && vp[3] == expectH)) {
                this.askDriver[this.point] = true;
                FuriahsVisuals.LOG.info("Post passes: the framebuffer {} is {} ({}x{} at {},{}), not the expected {} ({}x{}): asking the driver there from now on", new Object[]{at, bound, vp[2], vp[3], vp[0], vp[1], expectFbo, expectW, expectH});
            }
            this.fbo = bound;
            this.width = Math.max(1, vp[2]);
            this.height = Math.max(1, vp[3]);
            int n = this.point;
            this.checks[n] = this.checks[n] + 1;
            this.nextCheck[this.point] = now + 2000L;
        } else {
            this.save.saveQuick();
            this.fbo = expectFbo;
            this.width = expectW;
            this.height = expectH;
        }
        int n = this.vanillaTexture = vanilla && this.fbo == main.field_147616_f && main.field_147617_g > 0 && main.field_147622_a == this.width && main.field_147620_b == this.height ? main.field_147617_g : 0;
        if (this.width != this.lastW || this.height != this.lastH) {
            this.lastW = this.width;
            this.lastH = this.height;
            this.releaseCopies();
            ++this.sizeVersion;
        }
        this.colorValid = false;
        this.depthValid = false;
        this.running = true;
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179097_i();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179084_k();
        GlStateManager.func_179118_c();
        GlStateManager.func_179129_p();
        GlStateManager.func_179106_n();
        GlStateManager.func_179140_f();
        GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        return true;
    }

    void end() {
        this.running = false;
        this.bindTarget();
        this.save.restore();
    }

    public void frameWritten() {
        this.colorValid = false;
    }

    void passDone() {
        this.colorValid = false;
        this.bindTarget();
        GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
    }

    public int framebuffer() {
        return this.fbo;
    }

    public int width() {
        return this.width;
    }

    public int height() {
        return this.height;
    }

    public int sizeVersion() {
        return this.sizeVersion;
    }

    public void bindTarget() {
        OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)this.fbo);
        GlStateManager.func_179083_b((int)0, (int)0, (int)this.width, (int)this.height);
    }

    public int scene() {
        return this.vanillaTexture != 0 ? this.vanillaTexture : this.color();
    }

    public int color() {
        if (!this.colorValid) {
            if (this.colorTex == 0) {
                this.colorTex = this.texture(32856, 6408, 5121, true);
            }
            this.bindTarget();
            GlStateManager.func_179144_i((int)this.colorTex);
            GL11.glCopyTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)0, (int)0, (int)this.width, (int)this.height);
            this.colorValid = true;
        }
        return this.colorTex;
    }

    public int depth() {
        if (!this.depthValid) {
            if (this.depthTex == 0) {
                this.depthTex = this.texture(33190, 6402, 5125, false);
                GL11.glTexParameteri((int)3553, (int)34892, (int)0);
            }
            this.bindTarget();
            GlStateManager.func_179144_i((int)this.depthTex);
            GL11.glCopyTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)0, (int)0, (int)this.width, (int)this.height);
            this.depthValid = true;
        }
        return this.depthTex;
    }

    private int texture(int internalFormat, int format, int type, boolean linear) {
        int tex = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)tex);
        int filter = linear ? 9729 : 9728;
        GL11.glTexParameteri((int)3553, (int)10241, (int)filter);
        GL11.glTexParameteri((int)3553, (int)10240, (int)filter);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        GL11.glTexImage2D((int)3553, (int)0, (int)internalFormat, (int)this.width, (int)this.height, (int)0, (int)format, (int)type, (ByteBuffer)null);
        this.texW = this.width;
        this.texH = this.height;
        return tex;
    }

    public static void bind(int unit, int texture) {
        GlStateManager.func_179138_g((int)(OpenGlHelper.field_77478_a + unit));
        GlStateManager.func_179144_i((int)texture);
        if (unit != 0) {
            GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        }
    }

    public static void quad() {
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181705_e);
        wr.func_181662_b(-1.0, -1.0, 0.0).func_181675_d();
        wr.func_181662_b(1.0, -1.0, 0.0).func_181675_d();
        wr.func_181662_b(1.0, 1.0, 0.0).func_181675_d();
        wr.func_181662_b(-1.0, 1.0, 0.0).func_181675_d();
        t.func_78381_a();
    }

    boolean allocated() {
        return this.colorTex != 0 || this.depthTex != 0;
    }

    private void releaseCopies() {
        if (this.colorTex != 0) {
            TextureUtil.func_147942_a((int)this.colorTex);
            this.colorTex = 0;
        }
        if (this.depthTex != 0) {
            TextureUtil.func_147942_a((int)this.depthTex);
            this.depthTex = 0;
        }
        this.colorValid = false;
        this.depthValid = false;
    }

    void release() {
        if (!this.running) {
            this.releaseCopies();
        }
    }

    int[] copiesSize() {
        return new int[]{this.colorTex != 0 || this.depthTex != 0 ? this.texW : 0, this.colorTex != 0 || this.depthTex != 0 ? this.texH : 0};
    }

    public boolean direct() {
        return this.vanillaTexture != 0;
    }

    public boolean asksDriver(PostChain.Point at) {
        return this.askDriver[at.ordinal()];
    }

    public static boolean floatTextures() {
        if (floatTextures == null) {
            try {
                ContextCapabilities caps = GLContext.getCapabilities();
                floatTextures = caps.OpenGL30 || caps.GL_ARB_texture_float;
            }
            catch (LinkageError | RuntimeException e) {
                floatTextures = false;
            }
        }
        return floatTextures;
    }
}


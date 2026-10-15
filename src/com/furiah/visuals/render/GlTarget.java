/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.render;

import java.nio.ByteBuffer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.opengl.GL11;

public final class GlTarget {
    public final int width;
    public final int height;
    public final int texture;
    private final int fbo;
    private final int depth;

    private GlTarget(int width, int height, int texture, int fbo, int depth) {
        this.width = width;
        this.height = height;
        this.texture = texture;
        this.fbo = fbo;
        this.depth = depth;
    }

    public static GlTarget create(int width, int height, int internalFormat, int format, boolean linear, boolean withDepth) {
        int tex = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)tex);
        int filter = linear ? 9729 : 9728;
        GL11.glTexParameteri((int)3553, (int)10241, (int)filter);
        GL11.glTexParameteri((int)3553, (int)10240, (int)filter);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        GL11.glTexImage2D((int)3553, (int)0, (int)internalFormat, (int)width, (int)height, (int)0, (int)format, (int)5121, (ByteBuffer)null);
        int fb = OpenGlHelper.func_153165_e();
        OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)fb);
        OpenGlHelper.func_153188_a((int)OpenGlHelper.field_153198_e, (int)OpenGlHelper.field_153200_g, (int)3553, (int)tex, (int)0);
        int rb = -1;
        if (withDepth) {
            rb = OpenGlHelper.func_153185_f();
            OpenGlHelper.func_153176_h((int)OpenGlHelper.field_153199_f, (int)rb);
            OpenGlHelper.func_153186_a((int)OpenGlHelper.field_153199_f, (int)33190, (int)width, (int)height);
            OpenGlHelper.func_153190_b((int)OpenGlHelper.field_153198_e, (int)OpenGlHelper.field_153201_h, (int)OpenGlHelper.field_153199_f, (int)rb);
        }
        GlTarget target = new GlTarget(width, height, tex, fb, rb);
        if (OpenGlHelper.func_153167_i((int)OpenGlHelper.field_153198_e) != OpenGlHelper.field_153202_i) {
            target.delete();
            return null;
        }
        return target;
    }

    public void bind() {
        OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)this.fbo);
        GlStateManager.func_179083_b((int)0, (int)0, (int)this.width, (int)this.height);
    }

    public void delete() {
        if (this.depth >= 0) {
            OpenGlHelper.func_153184_g((int)this.depth);
        }
        OpenGlHelper.func_153174_h((int)this.fbo);
        TextureUtil.func_147942_a((int)this.texture);
    }

    public static void delete(GlTarget target) {
        if (target != null) {
            target.delete();
        }
    }
}


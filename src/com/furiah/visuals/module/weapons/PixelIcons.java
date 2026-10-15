/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.TextureMap
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.module.weapons.PixelModel;
import com.furiah.visuals.module.weapons.PixelPalette;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponShader;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class PixelIcons {
    private static final int CELL = 32;
    private static final int COLS = 16;
    private static final int CELLS = 256;
    private static final int SIZE = 512;
    private int texture = -1;
    private final Map<String, Integer> cells = new LinkedHashMap<String, Integer>(16, 0.75f, true);
    private final ByteBuffer upload = BufferUtils.createByteBuffer((int)4096);

    PixelIcons() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean draw(WeaponShader.Program p, WeaponDef def, WeaponSettings s, WeaponOptions.Finish ruleFinish, int x, int y, float zLevel, int enchant, float time) {
        Minecraft mc = Minecraft.func_71410_x();
        int scale = PixelIcons.guiScale(mc);
        int slotPx = 16 * scale;
        boolean small = slotPx % 32 != 0;
        int n = small ? 16 : 32;
        int k = Math.max(1, slotPx / n);
        int cell = this.cellOf(def, s, ruleFinish, small);
        if (cell < 0) {
            return false;
        }
        float size = (float)(n * k) / (float)scale;
        float x0 = (float)x + (16.0f - size) / 2.0f;
        float y0 = (float)y + (16.0f - size) / 2.0f;
        int cx = cell % 16 * 32;
        int cy = cell / 16 * 32;
        float u0 = (float)cx / 512.0f;
        float v0 = (float)cy / 512.0f;
        float u1 = (float)(cx + n) / 512.0f;
        float v1 = (float)(cy + n) / 512.0f;
        int previous = GL11.glGetInteger((int)35725);
        GlStateManager.func_179144_i((int)this.texture);
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        GlStateManager.func_179140_f();
        GlStateManager.func_179118_c();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        p.use();
        p.set4f("uCell", u0, v0, u1, v1);
        p.set1f("uSheen", enchant);
        p.set1f("uTime", time);
        p.set3f("uSheenColor", 0.55f, 0.32f, 1.0f);
        p.set1f("uPixels", n);
        try {
            Tessellator t = Tessellator.func_178181_a();
            WorldRenderer wr = t.func_178180_c();
            float z = zLevel + 50.0f;
            wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
            wr.func_181662_b((double)x0, (double)(y0 + size), (double)z).func_181673_a((double)u0, (double)v1).func_181675_d();
            wr.func_181662_b((double)(x0 + size), (double)(y0 + size), (double)z).func_181673_a((double)u1, (double)v1).func_181675_d();
            wr.func_181662_b((double)(x0 + size), (double)y0, (double)z).func_181673_a((double)u1, (double)v0).func_181675_d();
            wr.func_181662_b((double)x0, (double)y0, (double)z).func_181673_a((double)u0, (double)v0).func_181675_d();
            t.func_78381_a();
        }
        finally {
            p.set1f("uPixels", 0.0f);
            GL20.glUseProgram((int)previous);
            GlStateManager.func_179112_b((int)770, (int)771);
            mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
        }
        return true;
    }

    float[] iconOf(WeaponDef def, WeaponSettings s, WeaponOptions.Finish finish) {
        int cell = this.cellOf(def, s, finish, false);
        if (cell < 0) {
            return null;
        }
        int cx = cell % 16 * 32;
        int cy = cell / 16 * 32;
        return new float[]{this.texture, (float)cx / 512.0f, (float)cy / 512.0f, (float)(cx + 32) / 512.0f, (float)(cy + 32) / 512.0f};
    }

    private int cellOf(WeaponDef def, WeaponSettings s, WeaponOptions.Finish ruleFinish, boolean small) {
        int c;
        String key;
        Integer cell;
        WeaponOptions.Finish finish;
        byte[] icon;
        WeaponAssets px = WeaponAssets.of(def, WeaponAssets.Tier.PIXEL);
        px.request(0, true);
        PixelModel m = px.pixelModel;
        if (!px.ready() || m == null) {
            return -1;
        }
        byte[] byArray = icon = small ? m.icon16 : m.icon;
        if (icon == null) {
            return -1;
        }
        WeaponOptions.Finish finish2 = ruleFinish != null ? ruleFinish : (finish = s != null ? s.effectiveFinish() : WeaponOptions.Finish.of(def.finish));
        if (finish == null) {
            finish = WeaponOptions.Finish.STEEL_POLISHED;
        }
        if ((cell = this.cells.get(key = def.id + "|" + System.identityHashCode(m) + "|" + (s != null ? s.version() : 0) + "|" + finish + "|" + small)) != null) {
            return cell;
        }
        if (this.cells.size() >= 256) {
            Iterator<Map.Entry<String, Integer>> it = this.cells.entrySet().iterator();
            c = it.next().getValue();
            it.remove();
        } else {
            c = this.cells.size();
        }
        PixelPalette pal = px.palette(finish);
        pal.update(def, m, s, finish, FxFrame.currentFrame());
        int n = small ? 16 : 32;
        float wear = s != null && s.wear != null ? s.wear.getFloat() / 100.0f : 0.0f;
        int seed = def.id.hashCode() & 0x3FF;
        this.upload.clear();
        for (int y = 0; y < 32; ++y) {
            for (int x = 0; x < 32; ++x) {
                int slot;
                int argb = 0;
                if (x < n && y < n && (slot = icon[y * n + x] & 0xFF) != 0) {
                    boolean edge = PixelIcons.empty(icon, n, x - 1, y) || PixelIcons.empty(icon, n, x + 1, y) || PixelIcons.empty(icon, n, x, y - 1) || PixelIcons.empty(icon, n, x, y + 1);
                    float along = Math.max(0.0f, Math.min(0.999f, (float)(x + (n - 1 - y)) / (2.0f * (float)(n - 1))));
                    argb = 0xFF000000 | pal.color(slot, x, n - 1 - y, 0, 2, edge, true, along, wear, seed);
                }
                this.upload.put((byte)(argb >> 16)).put((byte)(argb >> 8)).put((byte)argb).put((byte)(argb >>> 24));
            }
        }
        this.upload.flip();
        if (this.texture < 0) {
            this.texture = TextureUtil.func_110996_a();
            GlStateManager.func_179144_i((int)this.texture);
            GL11.glTexParameteri((int)3553, (int)10241, (int)9728);
            GL11.glTexParameteri((int)3553, (int)10240, (int)9728);
            GL11.glTexParameteri((int)3553, (int)10242, (int)10496);
            GL11.glTexParameteri((int)3553, (int)10243, (int)10496);
            GL11.glTexImage2D((int)3553, (int)0, (int)32856, (int)512, (int)512, (int)0, (int)6408, (int)5121, (ByteBuffer)null);
        }
        GlStateManager.func_179144_i((int)this.texture);
        GL11.glTexSubImage2D((int)3553, (int)0, (int)(c % 16 * 32), (int)(c / 16 * 32), (int)32, (int)32, (int)6408, (int)5121, (ByteBuffer)this.upload);
        this.cells.put(key, c);
        return c;
    }

    private static boolean empty(byte[] icon, int n, int x, int y) {
        return x < 0 || y < 0 || x >= n || y >= n || icon[y * n + x] == 0;
    }

    static int guiScale(Minecraft mc) {
        int scale;
        int want = mc.field_71474_y.field_74335_Z == 0 ? 1000 : mc.field_71474_y.field_74335_Z;
        for (scale = 1; scale < want && mc.field_71443_c / (scale + 1) >= 320 && mc.field_71440_d / (scale + 1) >= 240; ++scale) {
        }
        if (mc.func_152349_b() && scale % 2 != 0 && scale != 1) {
            --scale;
        }
        return scale;
    }

    void clear() {
        this.cells.clear();
    }

    void release() {
        if (this.texture >= 0) {
            TextureUtil.func_147942_a((int)this.texture);
            this.texture = -1;
        }
        this.cells.clear();
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.TextureMap
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.item.ItemStack
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.PixelIcons;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponRenderer;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponShader;
import com.furiah.visuals.module.weapons.WeaponStudio;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.GlTarget;
import com.furiah.visuals.setting.Setting;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class WeaponIcons {
    private static final int CELL = 128;
    private static final int COLS = 8;
    private static final int CELLS = 64;
    private final WeaponsModule module;
    private final WeaponRenderer renderer;
    private final WeaponStudio studio;
    private final GlSave save = new GlSave();
    private GlTarget atlas;
    private final Map<String, Integer> cells = new LinkedHashMap<String, Integer>(16, 0.75f, true);
    private final Mat4 turn = new Mat4();
    private final Mat4 model = new Mat4();
    private boolean failed;
    private final PixelIcons pixels = new PixelIcons();

    WeaponIcons(WeaponsModule module, WeaponRenderer renderer) {
        this.module = module;
        this.renderer = renderer;
        this.studio = new WeaponStudio(renderer);
    }

    boolean draw(ItemStack stack, int x, int y, float zLevel) {
        if (this.failed || !this.module.icons.get()) {
            return false;
        }
        WeaponDef def = this.module.weaponFor(stack);
        if (def == null || def.isVanilla()) {
            return false;
        }
        WeaponShader.Program icon = this.renderer.shaders().icon();
        if (icon == null || this.renderer.shaders().composite() == null) {
            return false;
        }
        if (this.module.pixelFor(stack, def) && this.pixels.draw(icon, def, this.module.settingsOf(def), this.module.ruleFinish(stack, def), x, y, zLevel, this.module.enchantMode(stack), this.module.clientTime())) {
            return true;
        }
        WeaponAssets a = WeaponAssets.of(def, WeaponAssets.Tier.CARD);
        a.request(256);
        if (!a.ready()) {
            WeaponAssets.pump();
            if (!a.ready()) {
                return false;
            }
        }
        if (a.pixelImport()) {
            return false;
        }
        WeaponSettings s = this.module.settingsOf(def);
        WeaponOptions.Finish finish = this.module.ruleFinish(stack, def);
        String key = def.id + "|" + System.identityHashCode(a) + "|" + WeaponIcons.lookKey(s) + "|" + finish;
        Integer cell = this.cells.get(key);
        if (cell == null && (cell = this.render(a, s, finish, key)) == null) {
            return false;
        }
        this.drawCell(icon, cell, x, y, zLevel, this.module.enchantMode(stack));
        return true;
    }

    float[] iconOf(WeaponDef def) {
        return this.iconOf(def, null);
    }

    float[] iconOf(WeaponDef def, WeaponOptions.Finish finish) {
        float[] uv;
        if (this.failed || def.isVanilla() || this.renderer.shaders().composite() == null) {
            return null;
        }
        if (this.module.pixelOf(def, WeaponOptions.StyleChoice.SECTION) && (uv = this.pixels.iconOf(def, this.module.settingsOf(def), finish)) != null) {
            return uv;
        }
        WeaponAssets a = WeaponAssets.of(def, WeaponAssets.Tier.CARD);
        a.request(256);
        if (!a.ready()) {
            WeaponAssets.pump();
            if (!a.ready()) {
                return null;
            }
        }
        if (a.pixelImport()) {
            return null;
        }
        WeaponSettings s = this.module.settingsOf(def);
        String key = def.id + "|" + System.identityHashCode(a) + "|" + WeaponIcons.lookKey(s) + "|" + finish;
        Integer cell = this.cells.get(key);
        if (cell == null && (cell = this.render(a, s, finish, key)) == null) {
            return null;
        }
        int cx = cell % 8 * 128;
        int cy = cell / 8 * 128;
        float size = 1024.0f;
        return new float[]{this.atlas.texture, (float)cx / size, (float)(cy + 128) / size, (float)(cx + 128) / size, (float)cy / size};
    }

    private static String lookKey(WeaponSettings s) {
        StringBuilder sb = new StringBuilder();
        for (Setting x : s.all) {
            String g = x.getGroup();
            if (!"Look".equals(g)) continue;
            sb.append(x.toJson()).append(';');
        }
        return Integer.toHexString(sb.toString().hashCode());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Integer render(WeaponAssets a, WeaponSettings s, WeaponOptions.Finish finish, String key) {
        int cell;
        Map.Entry<String, Integer> oldest;
        Iterator<Map.Entry<String, Integer>> it;
        if (this.cells.size() >= 64) {
            it = this.cells.entrySet().iterator();
            oldest = it.next();
            cell = oldest.getValue();
            it.remove();
        } else {
            cell = this.cells.size();
        }
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        this.save.save();
        try {
            int w;
            GL11.glDisable((int)3089);
            if (this.atlas == null) {
                this.atlas = GlTarget.create(1024, 1024, 32856, 6408, true, false);
                if (this.atlas == null) {
                    this.failed = true;
                    it = null;
                    return it;
                }
                this.atlas.bind();
                GlStateManager.func_179082_a((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
                GlStateManager.func_179086_m((int)16384);
            }
            if (!this.studio.begin(w = 256, w)) {
                this.failed = true;
                oldest = null;
                return oldest;
            }
            this.turn.identity();
            this.turn.rotate(-45.0f, 0.0f, 0.0f, 1.0f);
            this.turn.rotate(18.0f, 0.0f, 1.0f, 0.0f);
            this.turn.rotate(-8.0f, 1.0f, 0.0f, 0.0f);
            this.studio.fit(a.def, a.mesh(1), this.turn, 12.0f, 0.92f, this.model);
            this.studio.light.studio(0.0f, 0.0f);
            WeaponRenderer.Look look = new WeaponRenderer.Look().set(s);
            look.finish = finish;
            this.studio.draw(a, look, 1, this.model, 12.0f, w, w, 0.0f);
            int cx = cell % 8 * 128;
            int cy = cell / 8 * 128;
            this.studio.finish(this.atlas, cx, cy, 128, 128, w, w, 6.0f);
            this.cells.put(key, cell);
            Integer n = cell;
            return n;
        }
        catch (LinkageError | RuntimeException e) {
            this.failed = true;
            FuriahsVisuals.LOG.warn("Weapon icons are off: they could not be drawn", e);
            Integer n = null;
            return n;
        }
        finally {
            this.save.restore();
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawCell(WeaponShader.Program p, int cell, int x, int y, float zLevel, int enchant) {
        int cx = cell % 8 * 128;
        int cy = cell / 8 * 128;
        float size = 1024.0f;
        float u0 = (float)cx / size;
        float u1 = (float)(cx + 128) / size;
        float v0 = (float)(cy + 128) / size;
        float v1 = (float)cy / size;
        int previous = GL11.glGetInteger((int)35725);
        GlStateManager.func_179144_i((int)this.atlas.texture);
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        GlStateManager.func_179140_f();
        GlStateManager.func_179118_c();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        p.use();
        p.set4f("uCell", u0, v1, u1, v0);
        p.set1f("uSheen", enchant);
        p.set1f("uTime", this.module.clientTime());
        p.set3f("uSheenColor", 0.55f, 0.32f, 1.0f);
        try {
            Tessellator t = Tessellator.func_178181_a();
            WorldRenderer wr = t.func_178180_c();
            float z = zLevel + 50.0f;
            wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
            wr.func_181662_b((double)x, (double)(y + 16), (double)z).func_181673_a((double)u0, (double)v1).func_181675_d();
            wr.func_181662_b((double)(x + 16), (double)(y + 16), (double)z).func_181673_a((double)u1, (double)v1).func_181675_d();
            wr.func_181662_b((double)(x + 16), (double)y, (double)z).func_181673_a((double)u1, (double)v0).func_181675_d();
            wr.func_181662_b((double)x, (double)y, (double)z).func_181673_a((double)u0, (double)v0).func_181675_d();
            t.func_78381_a();
        }
        finally {
            GL20.glUseProgram((int)previous);
            GlStateManager.func_179112_b((int)770, (int)771);
            Minecraft.func_71410_x().func_110434_K().func_110577_a(TextureMap.field_110575_b);
        }
    }

    void clear() {
        this.cells.clear();
        this.pixels.clear();
    }

    void saveForTest(File file) throws IOException {
        if (this.atlas == null) {
            return;
        }
        int n = 1024;
        ByteBuffer px = BufferUtils.createByteBuffer((int)(n * n * 4));
        GlStateManager.func_179144_i((int)this.atlas.texture);
        GL11.glGetTexImage((int)3553, (int)0, (int)6408, (int)5121, (ByteBuffer)px);
        BufferedImage img = new BufferedImage(n, n, 2);
        for (int y = 0; y < n; ++y) {
            for (int x = 0; x < n; ++x) {
                int i = ((n - 1 - y) * n + x) * 4;
                int r = px.get(i) & 0xFF;
                int g = px.get(i + 1) & 0xFF;
                int b = px.get(i + 2) & 0xFF;
                int a = px.get(i + 3) & 0xFF;
                img.setRGB(x, y, a << 24 | r << 16 | g << 8 | b);
            }
        }
        ImageIO.write((RenderedImage)img, "png", file);
    }

    void release() {
        GlTarget.delete(this.atlas);
        this.atlas = null;
        this.studio.release();
        this.cells.clear();
        this.pixels.release();
    }
}


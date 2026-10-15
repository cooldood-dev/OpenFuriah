/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponRenderer;
import com.furiah.visuals.module.weapons.WeaponRule;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponStudio;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.GlTarget;
import com.furiah.visuals.setting.Setting;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class WheelIcons {
    static final int COLS = 8;
    static final int ROWS = 4;
    static final int CELLS = 32;
    static final float LIVE_FPS = 12.0f;
    static final float LIT_FPS = 30.0f;
    private static final int PER_FRAME = 2;
    private static final float FOV = 18.0f;
    private static final float[] ITEM_BOX = new float[]{-0.12f, -0.62f, -0.12f, 0.12f, 0.62f, 0.12f};
    private final WeaponsModule module;
    private final WeaponStudio studio;
    private final GlSave save = new GlSave();
    private GlTarget atlas;
    private GlTarget big;
    private int cell;
    private int bigSize;
    private final WeaponDef[] cellDef = new WeaponDef[32];
    private final WeaponOptions.Finish[] cellFinish = new WeaponOptions.Finish[32];
    private final boolean[] cellPixel = new boolean[32];
    private final int[] cellLook = new int[32];
    private final long[] cellDrawn = new long[32];
    private WeaponDef bigDef;
    private WeaponOptions.Finish bigFinish;
    private boolean bigPixel;
    private int bigLook;
    private long bigDrawn;
    private boolean failed;
    private final Mat4 turn = new Mat4();
    private final Mat4 model = new Mat4();
    private final Mat4 proj = new Mat4();
    private final float[] box = new float[6];
    private final float[] frame = new float[6];
    private final boolean[] due = new boolean[32];
    private final Map<WeaponSettings, int[]> looks = new IdentityHashMap<WeaponSettings, int[]>();
    long lastNanos;
    long lastSaveNanos;
    int lastDrawn;
    private static final ItemStack DIAMOND_SWORD = new ItemStack(Items.field_151048_u);

    WheelIcons(WeaponsModule module, WeaponRenderer renderer) {
        this.module = module;
        this.studio = new WeaponStudio(renderer);
    }

    boolean failed() {
        return this.failed;
    }

    int atlasTexture() {
        return this.atlas == null ? -1 : this.atlas.texture;
    }

    int bigTexture() {
        return this.big == null ? -1 : this.big.texture;
    }

    float[] cellUv(int c, float[] out) {
        float aw = this.cell * 8;
        float ah = this.cell * 4;
        int cx = c % 8 * this.cell;
        int cy = c / 8 * this.cell;
        out[0] = (float)cx / aw;
        out[2] = (float)(cx + this.cell) / aw;
        out[1] = (float)(cy + this.cell) / ah;
        out[3] = (float)cy / ah;
        return out;
    }

    private int look(WeaponDef def) {
        WeaponSettings s = this.module.settingsOf(def);
        int[] v = this.looks.get(s);
        if (v != null && def.isVanilla()) {
            return v[0] * 31 + System.identityHashCode(this.vanillaStack().func_77973_b());
        }
        if (v == null) {
            final int[] counter = new int[]{0};
            for (Setting x : s.all) {
                if (!"Look".equals(x.getGroup())) continue;
                x.addListener(new Runnable(){

                    @Override
                    public void run() {
                        counter[0] = counter[0] + 1;
                    }
                });
            }
            this.looks.put(s, counter);
            v = counter;
        }
        return v[0];
    }

    private boolean holds(int c, Request r, int look) {
        return this.cellDef[c] == r.def && this.cellFinish[c] == r.finish && this.cellPixel[c] == r.pixel && this.cellLook[c] == look;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void prepare(Request[] slots, int count, Request center, int cellPx, int bigPx, boolean live) {
        long start = System.nanoTime();
        this.lastDrawn = 0;
        this.lastSaveNanos = 0L;
        if (this.failed) {
            return;
        }
        cellPx = Math.max(48, Math.min(256, (cellPx + 15) / 16 * 16));
        bigPx = Math.max(64, Math.min(512, (bigPx + 15) / 16 * 16));
        long now = ClientClock.nanos();
        long unlit = 83333333L;
        long lit = 33333333L;
        boolean resized = this.atlas != null && this.cell != cellPx;
        boolean any = false;
        int fresh = 4;
        for (int i = 0; i < count; ++i) {
            boolean same;
            Request r = slots[i];
            this.due[i] = false;
            if (r.def == null) {
                r.ready = false;
                continue;
            }
            int look = this.look(r.def);
            r.ready = same = !resized && this.atlas != null && this.holds(r.cell, r, look);
            if (!same && fresh > 0) {
                this.due[i] = true;
                --fresh;
                any = true;
                continue;
            }
            if (!same || !live || !r.lit || now - this.cellDrawn[r.cell] < lit) continue;
            this.due[i] = true;
            any = true;
        }
        if (live) {
            for (int budget = 2; budget > 0; --budget) {
                int oldest = -1;
                long age = unlit;
                for (int i = 0; i < count; ++i) {
                    Request r = slots[i];
                    if (this.due[i] || !r.ready || r.lit || now - this.cellDrawn[r.cell] < age) continue;
                    age = now - this.cellDrawn[r.cell];
                    oldest = i;
                }
                if (oldest < 0) break;
                this.due[oldest] = true;
                any = true;
            }
        }
        boolean centerDue = false;
        if (center != null && center.def != null) {
            boolean same;
            int look = this.look(center.def);
            center.ready = same = this.big != null && this.bigSize == bigPx && this.bigDef == center.def && this.bigFinish == center.finish && this.bigPixel == center.pixel && this.bigLook == look;
            boolean bl = centerDue = !same || now - this.bigDrawn >= lit;
        }
        if (!any && !centerDue) {
            this.lastNanos = System.nanoTime() - start;
            return;
        }
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        long saving = System.nanoTime();
        this.save.save();
        this.lastSaveNanos += System.nanoTime() - saving;
        try {
            GL20.glUseProgram((int)0);
            GL11.glDisable((int)3089);
            if (resized) {
                GlTarget.delete(this.atlas);
                this.atlas = null;
            }
            if (this.atlas == null) {
                this.atlas = GlTarget.create(cellPx * 8, cellPx * 4, 32856, 6408, true, false);
                if (this.atlas == null) {
                    this.failed = true;
                    return;
                }
                this.cell = cellPx;
                Arrays.fill(this.cellDef, null);
                this.atlas.bind();
                GlStateManager.func_179082_a((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
                GlStateManager.func_179086_m((int)16384);
            }
            for (int i = 0; i < count; ++i) {
                if (!this.due[i]) continue;
                Request r = slots[i];
                if (!this.drawOne(r, live ? r.angle : 28.0f, cellPx, this.atlas, r.cell % 8 * cellPx, r.cell / 8 * cellPx)) continue;
                this.cellDef[r.cell] = r.def;
                this.cellFinish[r.cell] = r.finish;
                this.cellPixel[r.cell] = r.pixel;
                this.cellLook[r.cell] = this.look(r.def);
                this.cellDrawn[r.cell] = now;
                r.ready = true;
                ++this.lastDrawn;
            }
            if (centerDue) {
                if (this.big != null && this.bigSize != bigPx) {
                    GlTarget.delete(this.big);
                    this.big = null;
                }
                if (this.big == null) {
                    this.big = GlTarget.create(bigPx, bigPx, 32856, 6408, true, false);
                    this.bigSize = bigPx;
                    this.bigDef = null;
                }
                if (this.big != null && this.drawOne(center, center.angle, bigPx, this.big, 0, 0)) {
                    this.bigDef = center.def;
                    this.bigFinish = center.finish;
                    this.bigPixel = center.pixel;
                    this.bigLook = this.look(center.def);
                    this.bigDrawn = now;
                    center.ready = true;
                    ++this.lastDrawn;
                }
            }
        }
        catch (LinkageError | RuntimeException e) {
            this.failed = true;
            FuriahsVisuals.LOG.warn("The weapon wheel's pictures are off: they could not be drawn", e);
        }
        finally {
            saving = System.nanoTime();
            this.save.restore();
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
            this.lastSaveNanos += System.nanoTime() - saving;
            this.lastNanos = System.nanoTime() - start;
        }
    }

    private boolean drawOne(Request r, float angle, int px, GlTarget dest, int x, int y) {
        int w = px * 2;
        if (r.def.isVanilla()) {
            if (!this.studio.begin(w, w)) {
                return false;
            }
            float rock = (float)Math.sin(Math.toRadians(angle)) * 38.0f;
            this.turn.identity().rotate(-45.0f, 0.0f, 0.0f, 1.0f);
            this.studio.fit(ITEM_BOX, this.turn, 18.0f, 1.0f, 0.95f, this.model);
            this.model.rotate(rock, 0.0f, 1.0f, 0.0f);
            this.model.rotate(45.0f, 0.0f, 0.0f, 1.0f);
            this.drawItem(this.vanillaStack(), 18.0f);
            this.studio.finish(dest, x, y, px, px, w, w);
            return true;
        }
        WeaponAssets a = WeaponAssets.of(r.def, WeaponAssets.Tier.CARD);
        a.request(256);
        if (!a.ready()) {
            return false;
        }
        if (r.pixel && a.pixelTwin().loading()) {
            a.pixelTwin().request(0);
            return false;
        }
        if (!a.frame(1, this.frame) || !this.studio.begin(w, w)) {
            return false;
        }
        float cx = (this.frame[0] + this.frame[3]) / 2.0f;
        float cy = (this.frame[1] + this.frame[4]) / 2.0f;
        float cz = (this.frame[2] + this.frame[5]) / 2.0f;
        float rx = (this.frame[3] - this.frame[0]) / 2.0f;
        float rz = (this.frame[5] - this.frame[2]) / 2.0f;
        float rad = (float)Math.sqrt(rx * rx + rz * rz);
        this.box[0] = -rad;
        this.box[1] = this.frame[1] - cy;
        this.box[2] = -rad;
        this.box[3] = rad;
        this.box[4] = this.frame[4] - cy;
        this.box[5] = rad;
        this.turn.identity().rotate(-45.0f, 0.0f, 0.0f, 1.0f);
        this.studio.fit(this.box, this.turn, 18.0f, 1.0f, 0.97f, this.model);
        this.model.rotate(angle, 0.0f, 1.0f, 0.0f);
        this.model.translate(-cx, -cy, -cz);
        this.studio.light.studio(0.0f, 180.0f);
        WeaponRenderer.Look look = new WeaponRenderer.Look().set(this.module.settingsOf(r.def));
        look.finish = r.finish;
        look.pixel = r.pixel;
        look.chainPhase = this.module.clientTime() * 0.12f;
        this.studio.draw(a, look, 1, this.model, 18.0f, w, w, this.module.clientTime());
        this.studio.finish(dest, x, y, px, px, w, w);
        return true;
    }

    private ItemStack vanillaStack() {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        ItemStack held = p == null ? null : p.func_70694_bm();
        WeaponRule r = this.module.wheelContent.targetRule();
        if (held != null && r != null && r.matches(held)) {
            return held;
        }
        return DIAMOND_SWORD;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawItem(ItemStack stack, float fov) {
        Minecraft mc = Minecraft.func_71410_x();
        GL20.glUseProgram((int)0);
        this.proj.perspective(fov, 1.0f, 0.05f, 50.0f);
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)this.proj.buffer());
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        RenderHelper.func_74520_c();
        GlStateManager.func_179110_a((FloatBuffer)this.model.buffer());
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
        GlStateManager.func_179091_B();
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179141_d();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        boolean before = WeaponsModule.itemsAsThemselves;
        WeaponsModule.itemsAsThemselves = true;
        try {
            mc.func_175599_af().func_181564_a(stack, ItemCameraTransforms.TransformType.NONE);
        }
        finally {
            WeaponsModule.itemsAsThemselves = before;
            RenderHelper.func_74518_a();
        }
    }

    void idle() {
    }

    void release() {
        GlTarget.delete(this.atlas);
        GlTarget.delete(this.big);
        this.atlas = null;
        this.big = null;
        Arrays.fill(this.cellDef, null);
        this.bigDef = null;
        this.studio.release();
    }

    static final class Request {
        WeaponDef def;
        WeaponOptions.Finish finish;
        boolean pixel;
        float angle;
        boolean lit;
        int cell;
        boolean ready;

        Request() {
        }
    }
}


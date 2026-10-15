/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.Motion;
import com.furiah.visuals.module.weapons.Pose;
import com.furiah.visuals.module.weapons.ViewModels;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponsModule;
import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

final class VanillaView {
    static final float PIVOT_X = 0.5f;
    static final float PIVOT_Y = -0.38f;
    static final float PIVOT_Z = -0.72f;
    private final WeaponsModule module;
    private final ViewModels views;
    final ViewModels.Hand hand;
    private final Pose pose = new Pose();
    private long frame = -1L;
    private long lastNanos;
    private int lastSlot = -1;
    private Item lastItem;
    private boolean lastSwinging;
    private int lastSwingInt;
    private int depth;
    private final boolean[] pushedProjection = new boolean[4];
    private final boolean[] pushedModelview = new boolean[4];
    private boolean copy;
    private final Mat4 m = new Mat4();
    private final Mat4 proj = new Mat4();
    private final float[] q = new float[4];

    VanillaView(WeaponsModule module, ViewModels views) {
        this.module = module;
        this.views = views;
        this.hand = views.new ViewModels.Hand();
    }

    private boolean active(WeaponSettings s) {
        return this.hand.anim.inspecting() || this.hand.anim.inspectClip() != null || s.placement.get() != WeaponOptions.Placement.DEFAULT || s.fov.getFloat() != 70.0f || s.leftHanded.get() || s.weaponMotion != null && s.weaponMotion.get() || this.module.dualWield.get();
    }

    void head(Minecraft mc, ItemStack held, WeaponDef def, WeaponSettings s, float pt) {
        long id;
        int level;
        EntityPlayerSP p = mc.field_71439_g;
        if ((level = this.depth++) >= this.pushedProjection.length) {
            return;
        }
        this.pushedProjection[level] = false;
        this.pushedModelview[level] = false;
        if (!this.copy && (id = FxFrame.currentFrame()) != this.frame) {
            this.frame = id;
            long now = this.views.nanos();
            float dt = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastNanos) / 1.0E9f);
            this.lastNanos = now;
            this.update(p, held, def, s, pt, dt);
        }
        if (!this.active(s)) {
            return;
        }
        if (s.fov.getFloat() != 70.0f) {
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179094_E();
            GlStateManager.func_179096_D();
            this.proj.perspective(s.fov.getFloat(), (float)mc.field_71443_c / (float)Math.max(1, mc.field_71440_d), 0.05f, 400.0f);
            GlStateManager.func_179110_a((FloatBuffer)this.proj.buffer());
            GlStateManager.func_179128_n((int)5888);
            this.pushedProjection[level] = true;
        }
        GlStateManager.func_179094_E();
        this.pushedModelview[level] = true;
        this.transform(s, this.copy, this.m);
        GlStateManager.func_179110_a((FloatBuffer)this.m.buffer());
        if (this.m.mirrored()) {
            GL11.glFrontFace((int)2304);
        }
    }

    void transform(WeaponSettings s, boolean copy, Mat4 out) {
        float[] o = ViewModels.placement(s);
        Motion mo = this.hand.motion;
        boolean motion = s.weaponMotion != null && s.weaponMotion.get();
        out.identity();
        if (s.leftHanded.get() != copy) {
            out.scale(-1.0f, 1.0f, 1.0f);
        }
        if (copy) {
            out.translate(0.06f, -0.03f, 0.0f);
        }
        float dx = o[0] + this.pose.rPos[0] + this.pose.wPos[0] + (motion ? mo.offset[0] : 0.0f);
        float dy = o[1] + this.pose.rPos[1] + this.pose.wPos[1] + (motion ? mo.offset[1] : 0.0f);
        float dz = o[2] + this.pose.rPos[2] + this.pose.wPos[2] + (motion ? mo.offset[2] : 0.0f);
        out.translate(0.5f + dx, -0.38f + dy, -0.72f + dz);
        out.rotate(this.pose.rRot);
        if (motion) {
            Mat4.euler(mo.pitch, mo.yaw, mo.roll, this.q);
            out.rotate(this.q);
        }
        out.rotate(o[4], 0.0f, 1.0f, 0.0f).rotate(o[3], 1.0f, 0.0f, 0.0f).rotate(o[5], 0.0f, 0.0f, 1.0f);
        out.rotate(this.pose.wRot);
        out.scale(o[6], o[6], o[6]);
        out.translate(-0.5f, 0.38f, 0.72f);
    }

    void previewStep(WeaponDef def, WeaponSettings s, float dt) {
        this.hand.set(def, s);
        if (s.weaponMotion != null && s.weaponMotion.get()) {
            this.hand.motion.update(null, 1.0f, dt, s, def.mass, false);
        }
        this.hand.anim.setHold(new float[]{0.5f, -0.38f, -0.72f}, new float[]{0.0f, 0.0f, 0.0f, 1.0f});
        this.hand.anim.update(dt, false, true, this.pose);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void tail(Minecraft mc, WeaponSettings s, float pt) {
        int level;
        if (this.depth <= 0) {
            return;
        }
        if ((level = --this.depth) >= this.pushedProjection.length) {
            return;
        }
        if (this.pushedModelview[level]) {
            GL11.glFrontFace((int)2305);
            GlStateManager.func_179121_F();
            this.pushedModelview[level] = false;
        }
        if (this.pushedProjection[level]) {
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            this.pushedProjection[level] = false;
        }
        if (level == 0 && !this.copy && this.module.dualWield.get() && s.leftWeapon.get().equals("same")) {
            this.copy = true;
            try {
                GlStateManager.func_179094_E();
                mc.func_175597_ag().func_78440_a(pt);
            }
            finally {
                GlStateManager.func_179121_F();
                this.copy = false;
            }
        }
    }

    boolean drawingCopy() {
        return this.copy;
    }

    void updateOnly(Minecraft mc, ItemStack held, WeaponDef def, WeaponSettings s, float pt) {
        long id = FxFrame.currentFrame();
        if (id == this.frame || mc.field_71439_g == null) {
            return;
        }
        this.frame = id;
        long now = this.views.nanos();
        float dt = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastNanos) / 1.0E9f);
        this.lastNanos = now;
        this.update(mc.field_71439_g, held, def, s, pt, dt);
    }

    Pose pose() {
        return this.pose;
    }

    private void update(EntityPlayerSP p, ItemStack held, WeaponDef def, WeaponSettings s, float pt, float dt) {
        Item item;
        this.hand.set(def, s);
        int slot = p.field_71071_by.field_70461_c;
        Item item2 = item = held == null ? null : held.func_77973_b();
        if (slot != this.lastSlot || item != this.lastItem) {
            this.hand.anim.reset();
            this.module.inspects.cancel(this.hand);
        }
        this.lastSlot = slot;
        this.lastItem = item;
        boolean swinging = p.field_82175_bq;
        int si = p.field_110158_av;
        if (swinging && (!this.lastSwinging || si < this.lastSwingInt)) {
            this.module.inspects.cancel(this.hand);
            this.hand.motion.attacked();
        }
        this.lastSwinging = swinging;
        this.lastSwingInt = si;
        if (p.func_71039_bw()) {
            this.module.inspects.cancel(this.hand);
        }
        if (s.weaponMotion != null && s.weaponMotion.get()) {
            this.hand.motion.update(p, pt, dt, s, def.mass, false);
        }
        this.hand.anim.setHold(new float[]{0.5f, -0.38f, -0.72f}, new float[]{0.0f, 0.0f, 0.0f, 1.0f});
        this.hand.anim.update(dt, false, true, this.pose);
    }

    void reset() {
        this.hand.anim.reset();
        this.hand.motion.reset();
        this.lastItem = null;
        this.lastSlot = -1;
    }
}


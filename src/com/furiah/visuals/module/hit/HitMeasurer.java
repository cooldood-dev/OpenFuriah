/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.potion.Potion
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.hit;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.module.hit.HitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public final class HitMeasurer {
    private static final long SWIPE_NANOS = 60000000L;
    private static final int SAMPLES = 32;
    private final long[] lookTime = new long[32];
    private final float[] lookYaw = new float[32];
    private final float[] lookPitch = new float[32];
    private int head;
    private final Basis basis = new Basis();
    private final Rng rng = new Rng();
    public static final double MIN_SWIPE = 0.35;
    private final float[] swipe = new float[2];

    public void recordLook(EntityPlayerSP me, long now) {
        if (now - this.lookTime[this.head] < 4000000L) {
            this.lookYaw[this.head] = me.field_70177_z;
            this.lookPitch[this.head] = me.field_70125_A;
            return;
        }
        this.head = (this.head + 1) % 32;
        this.lookTime[this.head] = now;
        this.lookYaw[this.head] = me.field_70177_z;
        this.lookPitch[this.head] = me.field_70125_A;
    }

    public HitContext measure(Minecraft mc, EntityPlayerSP me, Entity target, long now) {
        this.recordLook(me, now);
        HitContext hit = new HitContext();
        hit.target = target;
        hit.targetId = target.func_145782_y();
        hit.time = now;
        hit.feetX = target.field_70165_t;
        hit.feetY = target.field_70163_u;
        hit.feetZ = target.field_70161_v;
        hit.width = target.field_70130_N;
        hit.height = target.field_70131_O;
        Vec3 eye = me.func_174824_e(1.0f);
        Vec3 look = me.func_70676_i(1.0f);
        double border = target.func_70111_Y();
        AxisAlignedBB box = target.func_174813_aQ().func_72314_b(border, border, border);
        Vec3 impact = null;
        MovingObjectPosition over = mc.field_71476_x;
        if (over != null && over.field_72308_g == target && over.field_72307_f != null && !box.func_72318_a(eye)) {
            impact = over.field_72307_f;
        }
        if (impact == null) {
            MovingObjectPosition m = box.func_72327_a(eye, eye.func_72441_c(look.field_72450_a * 8.0, look.field_72448_b * 8.0, look.field_72449_c * 8.0));
            impact = m != null && m.field_72307_f != null ? m.field_72307_f : HitMeasurer.closestPointOnBox(box, eye, look);
        }
        hit.offX = impact.field_72450_a - hit.feetX;
        hit.offY = impact.field_72448_b - hit.feetY;
        hit.offZ = impact.field_72449_c - hit.feetZ;
        double dx = impact.field_72450_a - eye.field_72450_a;
        double dy = impact.field_72448_b - eye.field_72448_b;
        double dz = impact.field_72449_c - eye.field_72449_c;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4) {
            dx = look.field_72450_a;
            dy = look.field_72448_b;
            dz = look.field_72449_c;
            len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
        hit.dirX = dx / len;
        hit.dirY = dy / len;
        hit.dirZ = dz / len;
        Basis b = this.basis.set(hit.dirX, hit.dirY, hit.dirZ);
        hit.side = hit.offX * b.rx + hit.offZ * b.rz >= 0.0 ? 1 : -1;
        this.swipe(hit, now, me.field_70173_aa);
        hit.crit = HitMeasurer.isCrit(me, target);
        double ground = Terrain.surfaceAt((World)mc.field_71441_e, target.field_70165_t, target.field_70161_v, target.field_70163_u, 0.3, 6.0);
        hit.groundY = Double.isNaN(ground) ? target.field_70163_u - 6.0 : ground;
        return hit;
    }

    private static Vec3 closestPointOnBox(AxisAlignedBB box, Vec3 eye, Vec3 look) {
        double cx = (box.field_72340_a + box.field_72336_d) / 2.0;
        double cy = (box.field_72338_b + box.field_72337_e) / 2.0;
        double cz = (box.field_72339_c + box.field_72334_f) / 2.0;
        double t = Math.max(0.0, (cx - eye.field_72450_a) * look.field_72450_a + (cy - eye.field_72448_b) * look.field_72448_b + (cz - eye.field_72449_c) * look.field_72449_c);
        double px = eye.field_72450_a + look.field_72450_a * t;
        double py = eye.field_72448_b + look.field_72448_b * t;
        double pz = eye.field_72449_c + look.field_72449_c * t;
        return new Vec3(Math.max(box.field_72340_a, Math.min(box.field_72336_d, px)), Math.max(box.field_72338_b, Math.min(box.field_72337_e, py)), Math.max(box.field_72339_c, Math.min(box.field_72334_f, pz)));
    }

    public static boolean isCrit(EntityPlayerSP me, Entity target) {
        return me.field_70143_R > 0.0f && !me.field_70122_E && !me.func_70617_f_() && !me.func_70090_H() && !me.func_70644_a(Potion.field_76440_q) && me.field_70154_o == null && target instanceof EntityLivingBase;
    }

    public void screenSwipe(long now, float[] out) {
        int j;
        float yawNow = this.lookYaw[this.head];
        float pitchNow = this.lookPitch[this.head];
        float dYaw = 0.0f;
        float dPitch = 0.0f;
        for (int k = 1; k < 32 && this.lookTime[j = (this.head - k + 32) % 32] != 0L; ++k) {
            dYaw = MathHelper.func_76142_g((float)(yawNow - this.lookYaw[j]));
            dPitch = pitchNow - this.lookPitch[j];
            if (now - this.lookTime[j] >= 60000000L) break;
        }
        out[0] = dYaw;
        out[1] = -dPitch;
    }

    private void swipe(HitContext hit, long now, int tick) {
        this.screenSwipe(now, this.swipe);
        double sx = this.swipe[0];
        double sy = this.swipe[1];
        double len = Math.sqrt(sx * sx + sy * sy);
        if (len < 0.35) {
            this.rng.seed(tick, hit.targetId);
            sx = this.rng.next() < 0.5f ? 1.0 : -1.0;
            sy = this.rng.next() < 0.5f ? 0.75 : -0.75;
            len = Math.sqrt(sx * sx + sy * sy);
        }
        hit.screenSwipeX = (float)(sx /= len);
        hit.screenSwipeY = (float)(sy /= len);
        Basis b = this.basis.set(hit.dirX, hit.dirY, hit.dirZ);
        hit.swipeX = b.rx * sx + b.ux * sy;
        hit.swipeY = b.ry * sx + b.uy * sy;
        hit.swipeZ = b.rz * sx + b.uz * sy;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.Vec3
 */
package com.furiah.visuals.module.targetaura;

import com.furiah.visuals.core.PlayerFilter;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

final class TargetFinder {
    TargetFinder() {
    }

    EntityOtherPlayerMP find(Minecraft mc, double range, double tolerance, boolean ignoreTeammates, boolean ignoreNpcs) {
        Entity viewer;
        WorldClient world = mc.field_71441_e;
        Object object = viewer = mc.func_175606_aa() != null ? mc.func_175606_aa() : mc.field_71439_g;
        if (world == null || viewer == null || mc.field_71439_g == null) {
            return null;
        }
        Vec3 eye = viewer.func_174824_e(1.0f);
        Vec3 look = viewer.func_70676_i(1.0f);
        Vec3 end = eye.func_72441_c(look.field_72450_a * range, look.field_72448_b * range, look.field_72449_c * range);
        double maxDistance = range;
        MovingObjectPosition block = world.func_147447_a(eye, end, false, true, false);
        if (block != null && block.field_72307_f != null) {
            maxDistance = Math.min(maxDistance, eye.func_72438_d(block.field_72307_f));
        }
        EntityOtherPlayerMP best = null;
        double bestDistance = maxDistance;
        List players = world.field_73010_i;
        for (int i = 0; i < players.size(); ++i) {
            double distance;
            EntityOtherPlayerMP other;
            EntityPlayer p = (EntityPlayer)players.get(i);
            if (!(p instanceof EntityOtherPlayerMP) || p == viewer || !TargetFinder.isValidTarget(mc, other = (EntityOtherPlayerMP)p, ignoreTeammates, ignoreNpcs) || other.func_70092_e(eye.field_72450_a, eye.field_72448_b, eye.field_72449_c) > (range + 4.0) * (range + 4.0)) continue;
            AxisAlignedBB box = other.func_174813_aQ().func_72314_b(tolerance, tolerance, tolerance);
            if (box.func_72318_a(eye)) {
                return other;
            }
            MovingObjectPosition hit = box.func_72327_a(eye, end);
            if (hit == null || hit.field_72307_f == null || !((distance = eye.func_72438_d(hit.field_72307_f)) <= bestDistance)) continue;
            best = other;
            bestDistance = distance;
        }
        return best;
    }

    static boolean isValidTarget(Minecraft mc, EntityOtherPlayerMP p, boolean ignoreTeammates, boolean ignoreNpcs) {
        if (p.field_70128_L || p.func_110143_aJ() <= 0.0f || p.func_82150_aj() || p.func_175149_v()) {
            return false;
        }
        if (ignoreNpcs && TargetFinder.isNpc((EntityPlayer)p)) {
            return false;
        }
        return !ignoreTeammates || !TargetFinder.isTeammate(mc, (EntityPlayer)p);
    }

    static boolean isNpc(EntityPlayer p) {
        return PlayerFilter.isNpc(p);
    }

    static boolean isTeammate(Minecraft mc, EntityPlayer other) {
        return PlayerFilter.isTeammate(mc, other);
    }
}


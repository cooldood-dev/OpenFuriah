/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 */
package com.furiah.visuals.module.kill;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.kill.KillEffectsModule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public final class KillHooks {
    private static boolean failed;
    private static int poofsSkipped;

    private KillHooks() {
    }

    public static int poofsSkipped() {
        return poofsSkipped;
    }

    private static KillEffectsModule module() {
        FuriahsVisuals mod = FuriahsVisuals.instance;
        return mod == null ? null : mod.getKillEffects();
    }

    public static boolean skipPoof(EntityLivingBase entity) {
        if (failed || !(entity instanceof EntityPlayer) || entity.field_70170_p == null || !entity.field_70170_p.field_72995_K) {
            return false;
        }
        try {
            KillEffectsModule m = KillHooks.module();
            if (m != null && m.skipsPoof(entity)) {
                ++poofsSkipped;
                return true;
            }
            return false;
        }
        catch (Throwable t) {
            KillHooks.fail(t);
            return false;
        }
    }

    public static boolean hideShadow(Entity entity) {
        if (failed || !(entity instanceof EntityPlayer)) {
            return false;
        }
        try {
            KillEffectsModule m = KillHooks.module();
            return m != null && m.isEnabled() && m.hidesPlayer((EntityPlayer)entity);
        }
        catch (Throwable t) {
            KillHooks.fail(t);
            return false;
        }
    }

    private static void fail(Throwable t) {
        if (!failed) {
            failed = true;
            FuriahsVisuals.LOG.error("Kill Effects' death hooks failed and are switched off for this session", t);
        }
    }
}


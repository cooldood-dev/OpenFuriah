/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.EnumAction
 *  net.minecraft.util.MathHelper
 */
package com.furiah.visuals.fx.trail;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.util.MathHelper;

public final class TrailPose {
    public double x;
    public double y;
    public double z;
    public float bodyYaw;
    public boolean sneaking;
    public boolean riding;
    public boolean other;
    public float limbSwing;
    public float limbAmount;
    public float swing;
    public float pitch;
    public float age;
    public int held;

    public TrailPose from(EntityLivingBase e, float partialTicks, boolean other) {
        this.x = e.field_70142_S + (e.field_70165_t - e.field_70142_S) * (double)partialTicks;
        this.y = e.field_70137_T + (e.field_70163_u - e.field_70137_T) * (double)partialTicks;
        this.z = e.field_70136_U + (e.field_70161_v - e.field_70136_U) * (double)partialTicks;
        this.bodyYaw = TrailPose.lerpAngle(e.field_70760_ar, e.field_70761_aq, partialTicks);
        this.sneaking = e.func_70093_af();
        this.riding = e.func_70115_ae();
        this.other = other;
        this.limbAmount = e.field_70722_aY + (e.field_70721_aZ - e.field_70722_aY) * partialTicks;
        this.limbSwing = e.field_70754_ba - e.field_70721_aZ * (1.0f - partialTicks);
        if (this.limbAmount > 1.0f) {
            this.limbAmount = 1.0f;
        }
        this.swing = e.func_70678_g(partialTicks);
        this.pitch = e.field_70127_C + (e.field_70125_A - e.field_70127_C) * partialTicks;
        this.age = (float)e.field_70173_aa + partialTicks;
        this.held = 0;
        if (e.func_70694_bm() != null) {
            this.held = 1;
            if (e instanceof EntityPlayer && ((EntityPlayer)e).func_71052_bv() > 0 && e.func_70694_bm().func_77975_n() == EnumAction.BLOCK) {
                this.held = 3;
            }
        }
        return this;
    }

    private static float lerpAngle(float from, float to, float t) {
        float d = MathHelper.func_76142_g((float)(to - from));
        return from + d * t;
    }

    public float armAngle(boolean right) {
        float a = MathHelper.func_76134_b((float)(this.limbSwing * 0.6662f + (right ? (float)Math.PI : 0.0f))) * this.limbAmount;
        if (this.riding) {
            a -= 0.62831855f;
        }
        if (right && this.held != 0) {
            a = a * 0.5f - 0.31415927f * (float)this.held;
        }
        if (right && this.swing > 0.0f) {
            float f = 1.0f - this.swing;
            f *= f;
            f *= f;
            f = 1.0f - f;
            float f2 = MathHelper.func_76126_a((float)(f * (float)Math.PI));
            float f3 = MathHelper.func_76126_a((float)(this.swing * (float)Math.PI)) * -((float)Math.toRadians(this.pitch) - 0.7f) * 0.75f;
            a -= f2 * 1.2f + f3;
        }
        if (this.sneaking) {
            a += 0.4f;
        }
        float idle = MathHelper.func_76126_a((float)(this.age * 0.067f)) * 0.05f;
        return right ? a + idle : a - idle;
    }

    public float legAngle(boolean right) {
        if (this.riding) {
            return -1.2566371f;
        }
        return MathHelper.func_76134_b((float)(this.limbSwing * 0.6662f + (right ? 0.0f : (float)Math.PI))) * 1.4f * this.limbAmount;
    }
}


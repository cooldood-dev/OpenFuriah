/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.MovingObjectPosition$MovingObjectType
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.targetaura;

import java.util.Random;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public final class AuraState {
    public final EntityOtherPlayerMP entity;
    public final long startNanos;
    public final int seed;
    public final Random random;
    public float emitAccumulator;
    boolean aimed;
    long lastAimNanos;
    boolean released;
    boolean visible = true;
    float fade;
    float alpha;
    boolean outroActive;
    double lastX;
    double lastY;
    double lastZ;
    boolean hasLastPosition;
    double groundTarget = Double.NaN;
    double groundSmooth = Double.NaN;
    float lightLevel = Float.NaN;
    float night;
    float headTop = Float.NaN;
    float nameBottom;
    float nameTop;

    AuraState(EntityOtherPlayerMP entity, long now) {
        this.entity = entity;
        this.startNanos = now;
        this.lastAimNanos = now;
        long noise = System.nanoTime();
        this.seed = (int)(noise ^ noise >>> 32) * -1640531535 + (entity == null ? 0 : entity.func_145782_y());
        this.random = new Random(this.seed);
    }

    public double age(long now) {
        return (double)(now - this.startNanos) / 1.0E9;
    }

    public boolean isFadingOut() {
        return !this.visible;
    }

    void updateGround(World world) {
        if (this.entity == null) {
            return;
        }
        Vec3 from = new Vec3(this.entity.field_70165_t, this.entity.field_70163_u + 0.05, this.entity.field_70161_v);
        Vec3 to = new Vec3(this.entity.field_70165_t, this.entity.field_70163_u - 4.0, this.entity.field_70161_v);
        MovingObjectPosition hit = world.func_147447_a(from, to, false, true, false);
        this.groundTarget = hit != null && hit.field_72313_a == MovingObjectPosition.MovingObjectType.BLOCK && hit.field_72307_f != null ? hit.field_72307_f.field_72448_b : this.entity.field_70163_u - 4.0;
    }
}


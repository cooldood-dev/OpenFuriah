/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.particle.EntityFX
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.particles.ParticleTag;
import net.minecraft.client.particle.EntityFX;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value={EntityFX.class})
public abstract class MixinEntityFX
implements ParticleTag {
    @Shadow
    protected int field_70546_d;
    @Shadow
    protected int field_70547_e;
    private int fv$tag;
    private int fv$seed;
    private long fv$born;

    @Override
    public int getFvTag() {
        return this.fv$tag;
    }

    @Override
    public void setFvTag(int tag) {
        this.fv$tag = tag;
    }

    @Override
    public int getFvSeed() {
        return this.fv$seed;
    }

    @Override
    public void setFvSeed(int seed) {
        this.fv$seed = seed;
    }

    @Override
    public long getFvBorn() {
        return this.fv$born;
    }

    @Override
    public void setFvBorn(long nanos) {
        this.fv$born = nanos;
    }

    @Override
    public int getFvAge() {
        return this.field_70546_d;
    }

    @Override
    public int getFvMaxAge() {
        return this.field_70547_e;
    }
}


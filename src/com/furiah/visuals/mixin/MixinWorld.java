/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.module.ambience.AmbienceHooks;
import com.furiah.visuals.module.misc.MiscHooks;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={World.class})
public abstract class MixinWorld {
    @Inject(method={"getSkyColor"}, at={@At(value="RETURN")}, cancellable=true)
    private void fv$skyColor(Entity entity, float partialTicks, CallbackInfoReturnable<Vec3> cir) {
        Vec3 v = cir.getReturnValue();
        Vec3 tinted = AmbienceHooks.skyColor(v);
        if (tinted != v) {
            cir.setReturnValue(tinted);
        }
    }

    @Inject(method={"getCloudColour"}, at={@At(value="RETURN")}, cancellable=true)
    private void fv$cloudColor(float partialTicks, CallbackInfoReturnable<Vec3> cir) {
        Vec3 v = cir.getReturnValue();
        Vec3 tinted = AmbienceHooks.cloudColor(v);
        if (tinted != v) {
            cir.setReturnValue(tinted);
        }
    }

    @Inject(method={"getCelestialAngle"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$celestialAngle(float partialTicks, CallbackInfoReturnable<Float> cir) {
        float a;
        World self = (World)this;
        if (self.field_72995_K && (a = MiscHooks.celestialAngle(self)) == a) {
            cir.setReturnValue(Float.valueOf(a));
        }
    }

    @Inject(method={"getRainStrength"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$rainStrength(float delta, CallbackInfoReturnable<Float> cir) {
        float r;
        World self = (World)this;
        if (self.field_72995_K && (r = MiscHooks.rain(self)) == r) {
            cir.setReturnValue(Float.valueOf(r));
        }
    }

    @Inject(method={"getThunderStrength"}, at={@At(value="HEAD")}, cancellable=true)
    private void fv$thunderStrength(float delta, CallbackInfoReturnable<Float> cir) {
        float t;
        World self = (World)this;
        if (self.field_72995_K && (t = MiscHooks.thunder(self)) == t) {
            cir.setReturnValue(Float.valueOf(t));
        }
    }
}


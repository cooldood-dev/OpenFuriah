/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.audio.SoundManager
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.asset.AssetSounds;
import java.net.URL;
import net.minecraft.client.audio.SoundManager;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={SoundManager.class})
public abstract class MixinSoundManager {
    @Inject(method={"getURLForSoundResource"}, at={@At(value="HEAD")}, cancellable=true)
    private static void fv$soundUrl(ResourceLocation location, CallbackInfoReturnable<URL> cir) {
        try {
            URL url = AssetSounds.url(location);
            if (url != null) {
                cir.setReturnValue(url);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}


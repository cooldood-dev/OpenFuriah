/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx.style;

import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.setting.ModeSetting;
import java.util.function.BooleanSupplier;

public final class StyleMaterials {
    private StyleMaterials() {
    }

    public static ModeSetting<Material> material(String key, Material defaultMaterial, String description) {
        return (ModeSetting)new ModeSetting<Material>(key + ".material", "Material", description, Material.class, defaultMaterial).style(ModeSetting.Style.CHIPS).keywords("material", "metal", "gold", "silver", "chrome", "brass", "bronze", "iron", "obsidian", "pearl", "jade", "custom");
    }

    public static ModeSetting<Finish> finish(String key, Finish defaultFinish, final ModeSetting<Material> material) {
        return (ModeSetting)((ModeSetting)new ModeSetting<Finish>(key + ".finish", "Finish", "How a Custom material takes the light: Metallic, Satin, Matte, Glass, Pearlescent or Toon (flat bands, like a comic).", Finish.class, defaultFinish).keywords("shine", "gloss", "matte", "glass", "pearl", "metallic", "satin", "toon", "cartoon", "cel")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return material.get() == Material.CUSTOM;
            }
        });
    }
}


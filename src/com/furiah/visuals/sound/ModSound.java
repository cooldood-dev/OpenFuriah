/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.audio.ISound$AttenuationType
 *  net.minecraft.client.audio.PositionedSound
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

final class ModSound
extends PositionedSound {
    final boolean menu;

    ModSound(ResourceLocation location, float volume, float pitch, boolean menu) {
        super(location);
        this.menu = menu;
        this.field_147662_b = volume;
        this.field_147663_c = pitch;
        this.field_147659_g = false;
        this.field_147665_h = 0;
        this.field_147666_i = ISound.AttenuationType.NONE;
        Entity view = Minecraft.func_71410_x().func_175606_aa();
        if (view != null) {
            this.field_147660_d = (float)view.field_70165_t;
            this.field_147661_e = (float)(view.field_70163_u + (double)view.func_70047_e());
            this.field_147658_f = (float)view.field_70161_v;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraftforge.common.ForgeHooks
 */
package com.furiah.visuals.module.ui.itemhud;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraftforge.common.ForgeHooks;

final class ItemHudState {
    final ItemStack[] slots = new ItemStack[9];
    int selected;
    int ticks;
    float partial;
    boolean survival;
    boolean spectator;
    float health;
    float maxHealth;
    float absorption;
    boolean poison;
    boolean wither;
    boolean hardcore;
    boolean regen;
    boolean hurtTime;
    int food;
    float saturation;
    boolean hungerEffect;
    int armor;
    boolean underwater;
    int air;
    int level;
    float xp;
    boolean xpShown;
    boolean mounted;
    boolean horse;
    float mountHealth;
    float mountMax;
    float jump;

    ItemHudState() {
    }

    void read(Minecraft mc, int updateCounter, float partialTicks) {
        EntityPlayerSP p = mc.func_175606_aa() instanceof EntityPlayer ? (EntityPlayer)mc.func_175606_aa() : mc.field_71439_g;
        this.ticks = updateCounter;
        this.partial = partialTicks;
        this.survival = mc.field_71442_b.func_78755_b() && mc.func_175606_aa() instanceof EntityPlayer;
        this.spectator = mc.field_71442_b.func_78747_a();
        for (int i = 0; i < 9; ++i) {
            this.slots[i] = mc.field_71439_g.field_71071_by.field_70462_a[i];
        }
        this.selected = mc.field_71439_g.field_71071_by.field_70461_c;
        this.health = p.func_110143_aJ();
        this.maxHealth = (float)p.func_110148_a(SharedMonsterAttributes.field_111267_a).func_111126_e();
        this.absorption = p.func_110139_bj();
        this.poison = p.func_70644_a(Potion.field_76436_u);
        this.wither = !this.poison && p.func_70644_a(Potion.field_82731_v);
        this.regen = p.func_70644_a(Potion.field_76428_l);
        this.hardcore = mc.field_71441_e.func_72912_H().func_76093_s();
        this.hurtTime = p.field_70172_ad > 0;
        this.food = mc.field_71439_g.func_71024_bL().func_75116_a();
        this.saturation = p.func_71024_bL().func_75115_e();
        this.hungerEffect = mc.field_71439_g.func_70644_a(Potion.field_76438_s);
        this.armor = ForgeHooks.getTotalArmorValue((EntityPlayer)mc.field_71439_g);
        this.underwater = p.func_70055_a(Material.field_151586_h);
        this.air = p.func_70086_ai();
        this.level = mc.field_71439_g.field_71068_ca;
        this.xp = mc.field_71439_g.field_71106_cc;
        this.xpShown = mc.field_71442_b.func_78763_f();
        this.mounted = mc.field_71439_g.field_70154_o instanceof EntityLivingBase;
        this.horse = mc.field_71439_g.func_110317_t();
        if (this.mounted) {
            EntityLivingBase m = (EntityLivingBase)mc.field_71439_g.field_70154_o;
            this.mountHealth = m.func_110143_aJ();
            this.mountMax = m.func_110138_aP();
        }
        this.jump = this.horse ? mc.field_71439_g.func_110319_bJ() : 0.0f;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.EntityRenderer
 *  net.minecraft.client.renderer.entity.layers.LayerArmorBase
 *  net.minecraft.client.renderer.entity.layers.LayerCustomHead
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 */
package com.furiah.visuals.module.misc;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.mixin.AccessorEntityRenderer;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.ui.UiHooks;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public final class MiscHooks {
    static MiscModule module;
    static float lastTilt;
    private static boolean real;
    static boolean fullbrightBroken;
    static boolean timeBroken;
    static boolean weatherBroken;
    private static long lastFrame;

    private MiscHooks() {
    }

    private static void broke(String what, Throwable e) {
        FuriahsVisuals.LOG.warn("Misc: {} failed and is off until the game restarts", new Object[]{what, e});
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void frame(Minecraft mc, float partialTicks) {
        MiscModule m = module;
        long now = GameClock.nanos();
        float dt = lastFrame == 0L ? 0.0f : Math.min(0.25f, (float)(now - lastFrame) / 1.0E9f);
        lastFrame = now;
        if (m == null) {
            return;
        }
        if (!fullbrightBroken) {
            try {
                m.fullbright.frame(dt);
            }
            catch (RuntimeException e) {
                fullbrightBroken = true;
                MiscHooks.broke("Fullbright", e);
            }
        }
        boolean was = real;
        real = true;
        try {
            if (!timeBroken) {
                try {
                    m.timeChanger.frame(mc, partialTicks);
                }
                catch (RuntimeException e) {
                    timeBroken = true;
                    MiscHooks.broke("The Time Changer", e);
                }
            }
            if (!weatherBroken) {
                try {
                    m.weatherChanger.frame(mc, partialTicks, dt);
                }
                catch (RuntimeException e) {
                    weatherBroken = true;
                    MiscHooks.broke("The Weather Changer", e);
                }
            }
        }
        finally {
            real = was;
        }
    }

    public static void real(Runnable read) {
        boolean was = real;
        real = true;
        try {
            read.run();
        }
        finally {
            real = was;
        }
    }

    public static void lightmapStart(EntityRenderer r) {
        MiscModule m = module;
        if (m == null || fullbrightBroken) {
            return;
        }
        try {
            Boolean needed;
            AccessorEntityRenderer a = r instanceof AccessorEntityRenderer ? (AccessorEntityRenderer)r : null;
            Boolean bl = needed = a == null ? null : Boolean.valueOf(a.getFvLightmapUpdateNeeded());
            if (m.fullbright.lightmapStart(needed) && a != null) {
                a.setFvLightmapUpdateNeeded(true);
            }
        }
        catch (LinkageError | RuntimeException e) {
            fullbrightBroken = true;
            MiscHooks.broke("Fullbright", e);
        }
    }

    public static float gamma(float value) {
        MiscModule m = module;
        if (m == null || fullbrightBroken) {
            return value;
        }
        try {
            return m.fullbright.gammaRead(value);
        }
        catch (RuntimeException e) {
            fullbrightBroken = true;
            MiscHooks.broke("Fullbright", e);
            return value;
        }
    }

    public static void lightmapEnd() {
        MiscModule m = module;
        if (m != null) {
            try {
                m.fullbright.lightmapEnd();
            }
            catch (RuntimeException e) {
                fullbrightBroken = true;
                MiscHooks.broke("Fullbright", e);
            }
        }
    }

    public static float celestialAngle(World w) {
        MiscModule m = module;
        if (m == null || real || timeBroken) {
            return Float.NaN;
        }
        try {
            return m.timeChanger.angle(w);
        }
        catch (RuntimeException e) {
            timeBroken = true;
            MiscHooks.broke("The Time Changer", e);
            return Float.NaN;
        }
    }

    public static float rain(World w) {
        MiscModule m = module;
        if (m == null || real || weatherBroken) {
            return Float.NaN;
        }
        try {
            return m.weatherChanger.rain(w);
        }
        catch (RuntimeException e) {
            weatherBroken = true;
            MiscHooks.broke("The Weather Changer", e);
            return Float.NaN;
        }
    }

    public static float thunder(World w) {
        MiscModule m = module;
        if (m == null || real || weatherBroken) {
            return Float.NaN;
        }
        try {
            return m.weatherChanger.thunder(w);
        }
        catch (RuntimeException e) {
            weatherBroken = true;
            MiscHooks.broke("The Weather Changer", e);
            return Float.NaN;
        }
    }

    public static float temperature(BiomeGenBase biome, BlockPos pos) {
        MiscModule m = module;
        if (m != null && !weatherBroken) {
            try {
                return m.weatherChanger.temperature(biome, pos);
            }
            catch (RuntimeException e) {
                weatherBroken = true;
                MiscHooks.broke("The Weather Changer", e);
            }
        }
        return biome.func_180626_a(pos);
    }

    public static boolean hideArmor(EntityLivingBase entity, int armorSlot) {
        MiscModule m = module;
        if (m == null || !m.isEnabled() || !(entity instanceof EntityPlayer) || armorSlot < 1 || armorSlot > 4) {
            return false;
        }
        return m.hidden(4 - armorSlot, entity == Minecraft.func_71410_x().field_71439_g);
    }

    public static boolean hideHead(EntityLivingBase entity) {
        MiscModule m = module;
        return m != null && m.heads.get() && MiscHooks.hideArmor(entity, 4);
    }

    public static float hurtShake(float tilt) {
        float t;
        MiscModule m = module;
        lastTilt = t = m == null || !m.hurtActive() ? tilt : tilt * m.hurtShake.getFloat() / 100.0f;
        return t;
    }

    static boolean armorHooked() {
        return UiHooks.installed("hideArmor", LayerArmorBase.class) && UiHooks.installed("hideHead", LayerCustomHead.class);
    }

    static boolean hurtHooked() {
        return UiHooks.installed("hurtShake", EntityRenderer.class);
    }

    static int lightmapColor(int index) {
        try {
            Field f = ReflectionHelper.findField(EntityRenderer.class, (String[])new String[]{"lightmapColors", "field_78504_Q"});
            return ((int[])f.get(Minecraft.func_71410_x().field_71460_t))[index];
        }
        catch (Exception | LinkageError e) {
            return -1;
        }
    }

    static {
        lastTilt = Float.NaN;
    }
}


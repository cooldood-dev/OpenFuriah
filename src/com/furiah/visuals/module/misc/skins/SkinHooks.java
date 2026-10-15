/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.client.renderer.texture.ITextureObject
 *  net.minecraft.client.resources.DefaultPlayerSkin
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.misc.skins;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.ResourceLocation;

public final class SkinHooks {
    private static ResourceLocation worn;
    private static String wornType;
    private static int bypass;
    private static UUID alsoWornBy;
    private static ResourceLocation fetched;
    private static boolean fetchedSlim;

    private SkinHooks() {
    }

    public static void alsoForTest(UUID id) {
        alsoWornBy = id;
    }

    private static boolean wears(UUID id) {
        return SkinHooks.isMe(id) || id != null && id.equals(alsoWornBy);
    }

    static void wear(ResourceLocation skin, boolean slim) {
        worn = skin;
        wornType = slim ? "slim" : "default";
    }

    public static ResourceLocation worn() {
        return worn;
    }

    public static boolean wornSlim() {
        return worn != null && "slim".equals(wornType);
    }

    public static ResourceLocation skinFor(GameProfile profile) {
        ResourceLocation w = worn;
        return w != null && bypass == 0 && profile != null && SkinHooks.wears(profile.getId()) ? w : null;
    }

    public static String typeFor(GameProfile profile) {
        return worn != null && bypass == 0 && profile != null && SkinHooks.wears(profile.getId()) ? wornType : null;
    }

    public static ResourceLocation skinFor(UUID id) {
        ResourceLocation w = worn;
        return w != null && bypass == 0 && SkinHooks.wears(id) ? w : null;
    }

    public static String typeFor(UUID id) {
        return worn != null && bypass == 0 && SkinHooks.wears(id) ? wornType : null;
    }

    static boolean isMe(UUID id) {
        if (id == null) {
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g != null) {
            return id.equals(mc.field_71439_g.func_110124_au());
        }
        UUID own = SkinHooks.sessionId();
        return own != null && id.equals(own);
    }

    static UUID sessionId() {
        try {
            GameProfile p = Minecraft.func_71410_x().func_110432_I().func_148256_e();
            return p == null ? null : p.getId();
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    public static ResourceLocation ownSkin() {
        ResourceLocation own;
        if (worn != null) {
            return worn;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g instanceof AbstractClientPlayer && (own = mc.field_71439_g.func_110306_p()) != null && mc.func_110434_K().func_110581_b(own) != null) {
            return own;
        }
        if (fetched != null) {
            return fetched;
        }
        UUID id = mc.field_71439_g != null ? mc.field_71439_g.func_110124_au() : SkinHooks.sessionId();
        return id != null ? DefaultPlayerSkin.func_177334_a((UUID)id) : DefaultPlayerSkin.func_177335_a();
    }

    public static boolean ownSlim() {
        ResourceLocation own;
        if (worn != null) {
            return "slim".equals(wornType);
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g instanceof AbstractClientPlayer && (own = mc.field_71439_g.func_110306_p()) != null && mc.func_110434_K().func_110581_b(own) != null) {
            return "slim".equals(mc.field_71439_g.func_175154_l());
        }
        if (fetched != null) {
            return fetchedSlim;
        }
        UUID id = mc.field_71439_g != null ? mc.field_71439_g.func_110124_au() : SkinHooks.sessionId();
        return id != null && "slim".equals(DefaultPlayerSkin.func_177332_b((UUID)id));
    }

    static void fetchedAccount(ResourceLocation skin, boolean slim) {
        fetched = skin;
        fetchedSlim = slim;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static ResourceLocation accountSkin(boolean[] slimOut) {
        if (fetched != null) {
            slimOut[0] = fetchedSlim;
            return fetched;
        }
        ++bypass;
        try {
            Minecraft mc = Minecraft.func_71410_x();
            if (mc.field_71439_g instanceof AbstractClientPlayer) {
                ITextureObject t;
                ResourceLocation own = mc.field_71439_g.func_110306_p();
                ITextureObject iTextureObject = t = own == null ? null : mc.func_110434_K().func_110581_b(own);
                if (t != null) {
                    slimOut[0] = "slim".equals(mc.field_71439_g.func_175154_l());
                    ResourceLocation resourceLocation = own;
                    return resourceLocation;
                }
            }
            UUID id = mc.field_71439_g != null ? mc.field_71439_g.func_110124_au() : SkinHooks.sessionId();
            slimOut[0] = id != null && "slim".equals(DefaultPlayerSkin.func_177332_b((UUID)id));
            ResourceLocation resourceLocation = id != null ? DefaultPlayerSkin.func_177334_a((UUID)id) : DefaultPlayerSkin.func_177335_a();
            return resourceLocation;
        }
        finally {
            --bypass;
        }
    }

    static {
        wornType = "default";
    }
}


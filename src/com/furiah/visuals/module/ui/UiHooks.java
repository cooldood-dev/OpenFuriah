/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiNewChat
 *  net.minecraft.client.gui.GuiTextField
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.client.renderer.entity.RendererLivingEntity
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.scoreboard.ScoreObjective
 *  net.minecraft.util.IChatComponent
 */
package com.furiah.visuals.module.ui;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.ui.UiModule;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.util.IChatComponent;

public final class UiHooks {
    private static Set<String> installed;
    private static boolean pluginLoaded;
    private static boolean looked;

    private UiHooks() {
    }

    private static UiModule ui() {
        return FuriahsVisuals.instance == null ? null : FuriahsVisuals.instance.getUi();
    }

    public static boolean scoreboard(ScoreObjective objective, ScaledResolution resolution) {
        UiModule u = UiHooks.ui();
        if (u == null) {
            return false;
        }
        return u.scoreboardHook(objective, resolution);
    }

    public static boolean itemName(ScaledResolution res) {
        UiModule u = UiHooks.ui();
        return u != null && u.itemNameHook(res);
    }

    public static int actionBarHeight(int height) {
        return height - Math.round(UiHooks.itemHudLift());
    }

    public static float itemHudLift() {
        UiModule u = UiHooks.ui();
        return u == null ? 0.0f : u.itemHudLift();
    }

    public static boolean nametag(Render<?> render, Entity entity, String str, double x, double y, double z, int maxDistance) {
        UiModule u = UiHooks.ui();
        return u != null && u.nametagHook(render, entity, str, x, y, z, maxDistance);
    }

    public static boolean nametagSneaking(RendererLivingEntity<?> render, EntityLivingBase entity, double x, double y, double z) {
        UiModule u = UiHooks.ui();
        return u != null && u.nametagSneakingHook(render, entity, x, y, z);
    }

    public static Boolean nametagOwn(EntityLivingBase entity) {
        UiModule u = UiHooks.ui();
        return u == null ? null : u.nametagOwnHook(entity);
    }

    public static boolean chatDraw(GuiNewChat chat, int updateCounter) {
        UiModule u = UiHooks.ui();
        return u != null && u.chatDrawHook(chat, updateCounter);
    }

    public static boolean chatAnswersHits() {
        UiModule u = UiHooks.ui();
        return u != null && u.chatAnswersHits();
    }

    public static IChatComponent chatHit(GuiNewChat chat, int mouseX, int mouseY) {
        UiModule u = UiHooks.ui();
        return u == null ? null : u.chatHitHook(chat, mouseX, mouseY);
    }

    public static void chatScroll(int amount) {
        UiModule u = UiHooks.ui();
        if (u != null) {
            u.chatScrollHook(amount, false);
        }
    }

    public static void chatResetScroll() {
        UiModule u = UiHooks.ui();
        if (u != null) {
            u.chatScrollHook(0, true);
        }
    }

    public static void chatSettingLine(boolean inside) {
        UiModule u = UiHooks.ui();
        if (u != null) {
            u.chat().settingChatLine(inside);
        }
    }

    public static GuiTextField chatInit(GuiChat screen, GuiTextField field, int width, int height) {
        UiModule u = UiHooks.ui();
        return u == null ? null : u.chatInitHook(screen, field, width, height);
    }

    public static GuiTextField chatInput(GuiChat screen, GuiTextField field, int width, int height, List<GuiButton> buttons) {
        UiModule u = UiHooks.ui();
        return u == null ? null : u.chatInputHook(screen, field, width, height, buttons);
    }

    public static int chatInputBackground(GuiChat screen, GuiTextField field, int color) {
        UiModule u = UiHooks.ui();
        return u == null ? color : u.chatInputBackgroundHook(screen, field, color);
    }

    public static void chatText(GuiChat screen, GuiTextField field, boolean before) {
        UiModule u = UiHooks.ui();
        if (u != null) {
            u.chatTextHook(screen, field, before);
        }
    }

    public static void chatPosition(int x, int y) {
        UiModule u = UiHooks.ui();
        if (u != null) {
            u.chat().eventPosition(x, y);
        }
    }

    public static float chatInputClearance() {
        UiModule u = UiHooks.ui();
        return u == null ? 17.0f : u.chat().inputClearance();
    }

    public static float[] chatTypingRow() {
        UiModule u = UiHooks.ui();
        return u == null || !u.chatMovable() ? null : u.chat().typingRow();
    }

    public static boolean installed(String hook, Class<?> target) {
        if (!looked) {
            looked = true;
            try {
                Set set;
                Class<?> plugin = Class.forName("com.furiah.visuals.mixin.FuriahMixinPlugin", false, UiHooks.class.getClassLoader());
                Field loaded = plugin.getField("loaded");
                Field hooks = plugin.getField("INSTALLED");
                pluginLoaded = loaded.getBoolean(null);
                installed = set = (Set)hooks.get(null);
            }
            catch (Throwable e) {
                pluginLoaded = false;
                installed = null;
            }
        }
        if (pluginLoaded && installed != null) {
            return installed.contains(hook);
        }
        try {
            for (Method m : target.getDeclaredMethods()) {
                String name = m.getName();
                int at = name.indexOf("fv$" + hook);
                int end = at + 3 + hook.length();
                if (at < 0 || name.length() != end && name.charAt(end) != '$') continue;
                return true;
            }
        }
        catch (Throwable e) {
            FuriahsVisuals.LOG.warn("UI: could not look for the {} hook in {}", new Object[]{hook, target.getName(), e});
        }
        return false;
    }
}


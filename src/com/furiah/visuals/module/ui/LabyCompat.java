/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.EntityRenderer
 */
package com.furiah.visuals.module.ui;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;

public final class LabyCompat {
    private static boolean looked;
    private static boolean present;
    private static Method labyApi;
    private static final Check ADVANCED_CHAT;
    private static final Check TAB_LIST;
    private static final Check SCOREBOARD;
    private static Boolean testChat;
    private static Boolean testTab;
    private static Boolean testScoreboard;
    private static boolean cameraLooked;
    private static Method cameraYaw;
    private static Method cameraPitch;
    private static final float[] CAMERA;

    private LabyCompat() {
    }

    public static boolean present() {
        LabyCompat.look();
        return present;
    }

    public static boolean advancedChat() {
        if (testChat != null) {
            return testChat;
        }
        return LabyCompat.ask(ADVANCED_CHAT, "config", "ingame", "advancedChat", "enabled", "get");
    }

    public static boolean customTabList() {
        if (testTab != null) {
            return testTab;
        }
        return LabyCompat.ask(TAB_LIST, "config", "multiplayer", "customPlayerList", "get");
    }

    public static boolean scoreboardWidget() {
        if (testScoreboard != null) {
            return testScoreboard;
        }
        LabyCompat.look();
        if (!present) {
            return false;
        }
        Check c = SCOREBOARD;
        long now = System.nanoTime();
        if (c.at != 0L && now - c.at < 1000000000L) {
            return c.value;
        }
        c.at = now;
        try {
            Object registry = LabyCompat.call(labyApi.invoke(null, new Object[0]), "hudWidgetRegistry");
            Method byId = registry.getClass().getMethod("getById", String.class);
            byId.setAccessible(true);
            Object widget = byId.invoke(registry, "scoreboard");
            c.value = widget != null && Boolean.TRUE.equals(LabyCompat.call(widget, "isEnabled"));
        }
        catch (Throwable e) {
            c.value = false;
        }
        return c.value;
    }

    public static float[] cameraAngles() {
        if (!cameraLooked) {
            cameraLooked = true;
            LabyCompat.look();
            if (present) {
                try {
                    Class<?> accessor = Class.forName("net.labymod.v1_8_9.client.renderer.EntityRendererAccessor", false, LabyCompat.class.getClassLoader());
                    cameraYaw = accessor.getMethod("getCameraYaw", new Class[0]);
                    cameraPitch = accessor.getMethod("getCameraPitch", new Class[0]);
                }
                catch (Throwable e) {
                    cameraPitch = null;
                    cameraYaw = null;
                }
            }
        }
        if (cameraYaw == null) {
            return null;
        }
        EntityRenderer renderer = Minecraft.func_71410_x().field_71460_t;
        if (!cameraYaw.getDeclaringClass().isInstance(renderer)) {
            return null;
        }
        try {
            LabyCompat.CAMERA[0] = ((Number)cameraYaw.invoke(renderer, new Object[0])).floatValue();
            LabyCompat.CAMERA[1] = ((Number)cameraPitch.invoke(renderer, new Object[0])).floatValue();
            return CAMERA;
        }
        catch (Throwable e) {
            cameraPitch = null;
            cameraYaw = null;
            return null;
        }
    }

    public static void overrideForTest(Boolean chat, Boolean tab, Boolean scoreboard) {
        testChat = chat;
        testTab = tab;
        testScoreboard = scoreboard;
    }

    private static boolean ask(Check c, String ... steps) {
        LabyCompat.look();
        if (!present) {
            return false;
        }
        long now = System.nanoTime();
        if (c.at != 0L && now - c.at < 1000000000L) {
            return c.value;
        }
        c.at = now;
        try {
            Object o = labyApi.invoke(null, new Object[0]);
            for (String step : steps) {
                o = LabyCompat.call(o, step);
            }
            c.value = Boolean.TRUE.equals(o);
        }
        catch (Throwable e) {
            c.value = false;
        }
        return c.value;
    }

    private static void look() {
        if (looked) {
            return;
        }
        looked = true;
        try {
            Class<?> laby = Class.forName("net.labymod.api.Laby", false, LabyCompat.class.getClassLoader());
            labyApi = laby.getMethod("labyAPI", new Class[0]);
            present = true;
        }
        catch (Throwable e) {
            present = false;
        }
    }

    private static Object call(Object target, String name) throws Exception {
        Method m = target.getClass().getMethod(name, new Class[0]);
        m.setAccessible(true);
        return m.invoke(target, new Object[0]);
    }

    static {
        ADVANCED_CHAT = new Check();
        TAB_LIST = new Check();
        SCOREBOARD = new Check();
        CAMERA = new float[2];
    }

    private static final class Check {
        long at;
        boolean value;

        private Check() {
        }
    }
}


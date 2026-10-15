/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.module.watermark;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;

final class ChatDetect {
    private static final Map<Class<?>, Method> LABY_SCREEN = new HashMap();
    private static GuiScreen lastScreen;
    private static boolean lastResult;
    private static long lastCheckNanos;

    private ChatDetect() {
    }

    static boolean isChat(GuiScreen screen) {
        Class<?> c;
        if (screen == null) {
            return false;
        }
        if (screen instanceof GuiChat) {
            return true;
        }
        long now = System.nanoTime();
        if (screen == lastScreen && now - lastCheckNanos < 50000000L) {
            return lastResult;
        }
        boolean result = false;
        Object inner = ChatDetect.labyScreen(screen);
        Class<?> clazz = c = inner == null ? null : inner.getClass();
        while (c != null) {
            if (c.getSimpleName().contains("ChatInput")) {
                result = true;
                break;
            }
            c = c.getSuperclass();
        }
        lastScreen = screen;
        lastResult = result;
        lastCheckNanos = now;
        return result;
    }

    private static Object labyScreen(GuiScreen screen) {
        Method method;
        Class<?> type = screen.getClass();
        if (LABY_SCREEN.containsKey(type)) {
            method = LABY_SCREEN.get(type);
        } else {
            method = null;
            if ("LabyScreenRenderer".equals(type.getSimpleName())) {
                try {
                    method = type.getMethod("screen", new Class[0]);
                    method.setAccessible(true);
                }
                catch (Exception e) {
                    method = null;
                }
            }
            LABY_SCREEN.put(type, method);
        }
        if (method == null) {
            return null;
        }
        try {
            return method.invoke(screen, new Object[0]);
        }
        catch (Exception e) {
            return null;
        }
    }
}


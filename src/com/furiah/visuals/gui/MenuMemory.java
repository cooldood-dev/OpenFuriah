/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.setting.StringMapSetting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MenuMemory {
    public static final String SETTINGS = "#settings";
    public static final String PRESETS = "#presets";
    public static final String OVERVIEW = "#overview";
    private static StringMapSetting store;
    private static final Map<String, String> LOCAL;

    private MenuMemory() {
    }

    public static void attach(StringMapSetting setting) {
        store = setting;
    }

    private static String get(String key) {
        return store != null ? store.get(key) : LOCAL.get(key);
    }

    private static void put(String key, String value) {
        if (value.equals(MenuMemory.get(key))) {
            return;
        }
        if (store != null) {
            store.put(key, value);
        } else {
            LOCAL.put(key, value);
        }
    }

    static String page() {
        return MenuMemory.get("page");
    }

    static void page(String key) {
        MenuMemory.put("page", key);
    }

    public static void pageForTest(String key) {
        MenuMemory.page(key);
    }

    static float scroll(String page) {
        String v = MenuMemory.get("scroll." + page);
        if (v == null) {
            return -1.0f;
        }
        try {
            float f = Float.parseFloat(v);
            return f >= 0.0f && !Float.isInfinite(f) ? f : -1.0f;
        }
        catch (NumberFormatException e) {
            return -1.0f;
        }
    }

    static void scroll(String page, float units) {
        MenuMemory.put("scroll." + page, String.format(Locale.ROOT, "%.1f", Float.valueOf(Math.max(0.0f, units))));
    }

    public static Boolean folded(String key) {
        String v = MenuMemory.get("fold." + key);
        return v == null ? null : Boolean.valueOf("1".equals(v));
    }

    public static void folded(String key, boolean folded) {
        MenuMemory.put("fold." + key, folded ? "1" : "0");
    }

    static String subPage(String module) {
        return MenuMemory.get("sub." + module);
    }

    static void subPage(String module, String page) {
        MenuMemory.put("sub." + module, page);
    }

    static List<String> pins(String module) {
        String v = MenuMemory.get("pin." + module);
        ArrayList<String> out = new ArrayList<String>();
        if (v != null) {
            for (String id : v.split("\n")) {
                if (id.isEmpty()) continue;
                out.add(id);
            }
        }
        return out;
    }

    static void pins(String module, List<String> ids) {
        StringBuilder sb = new StringBuilder();
        for (String id : ids) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(id);
        }
        MenuMemory.put("pin." + module, sb.toString());
    }

    static boolean optionsOpen(String key) {
        return "1".equals(MenuMemory.get("opt." + key));
    }

    static void optionsOpen(String key, boolean open) {
        MenuMemory.put("opt." + key, open ? "1" : "0");
    }

    public static boolean rowOpen(String key) {
        return "1".equals(MenuMemory.get("row." + key));
    }

    public static void rowOpen(String key, boolean open) {
        MenuMemory.put("row." + key, open ? "1" : "0");
    }

    public static boolean opened(String module) {
        return MenuMemory.get("opened." + module) != null || MenuMemory.get("scroll." + module) != null;
    }

    static void markOpened(String module) {
        MenuMemory.put("opened." + module, "1");
    }

    public static boolean previewDay(String module) {
        return "day".equals(MenuMemory.get("backdrop." + module));
    }

    public static void previewDay(String module, boolean day) {
        MenuMemory.put("backdrop." + module, day ? "day" : "dark");
    }

    public static boolean seen(String key) {
        return MenuMemory.get("seen." + key) != null;
    }

    public static void markSeen(String key) {
        MenuMemory.put("seen." + key, "1");
    }

    public static void forgetSeenForTest(String key) {
        if (store != null) {
            store.remove("seen." + key);
        } else {
            LOCAL.remove("seen." + key);
        }
    }

    static boolean hintDue(String module) {
        return MenuMemory.get("hint." + module) == null && MenuMemory.get("scroll." + module) == null;
    }

    static void hintDone(String module) {
        MenuMemory.put("hint." + module, "1");
    }

    static boolean guideDone() {
        return "1".equals(MenuMemory.get("guide"));
    }

    static void guideDone(boolean done) {
        MenuMemory.put("guide", done ? "1" : "0");
    }

    static JsonElement snapshot() {
        if (store != null) {
            return store.toJson();
        }
        JsonObject o = new JsonObject();
        for (Map.Entry<String, String> e : LOCAL.entrySet()) {
            o.addProperty(e.getKey(), e.getValue());
        }
        return o;
    }

    static void restore(JsonElement saved) {
        if (saved == null) {
            return;
        }
        if (store != null) {
            store.fromJson(saved);
        } else if (saved.isJsonObject()) {
            LOCAL.clear();
            for (Map.Entry e : saved.getAsJsonObject().entrySet()) {
                LOCAL.put((String)e.getKey(), ((JsonElement)e.getValue()).getAsString());
            }
        }
    }

    public static void forget() {
        LOCAL.clear();
        if (store != null) {
            store.reset();
        }
    }

    public static String describe() {
        return store != null ? store.toJson().toString() : LOCAL.toString();
    }

    static {
        LOCAL = new HashMap<String, String>();
    }
}


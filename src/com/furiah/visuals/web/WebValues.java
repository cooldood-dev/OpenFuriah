/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.web;

import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Choices;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.EnumChoices;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.PresetSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.TextSetting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class WebValues {
    public static final String TOGGLE = "toggle";
    public static final String SLIDER = "slider";
    public static final String CHOICE = "choice";
    public static final String MULTI_CHOICE = "multiChoice";
    public static final String COLOR = "color";
    public static final String TEXT = "text";

    private WebValues() {
    }

    public static String type(Setting s) {
        if (s instanceof BooleanSetting) {
            return TOGGLE;
        }
        if (s instanceof SliderSetting) {
            return SLIDER;
        }
        if (s instanceof ModeSetting) {
            return CHOICE;
        }
        if (s instanceof ColorSetting) {
            return COLOR;
        }
        if (s instanceof EnumChoices) {
            return MULTI_CHOICE;
        }
        if (s instanceof TextSetting) {
            return TEXT;
        }
        if (s instanceof PresetSetting || s instanceof Choices) {
            return CHOICE;
        }
        String name = s.getClass().getSimpleName();
        if (name.isEmpty()) {
            name = s.getClass().getSuperclass().getSimpleName();
        }
        name = name.endsWith("Setting") && name.length() > 7 ? name.substring(0, name.length() - 7) : name;
        return Character.toLowerCase(name.charAt(0)) + name.substring(1);
    }

    public static String id(String name) {
        return name.trim().toLowerCase(Locale.ROOT).replace('_', '-').replace(' ', '-');
    }

    public static JsonElement toWeb(Setting s, JsonElement mod) {
        if (mod == null || mod.isJsonNull()) {
            return null;
        }
        try {
            if (s instanceof BooleanSetting) {
                return new JsonPrimitive(Boolean.valueOf(mod.getAsBoolean()));
            }
            if (s instanceof SliderSetting) {
                return new JsonPrimitive((Number)WebValues.number(mod.getAsDouble()));
            }
            if (s instanceof ModeSetting) {
                Enum<?> c = WebValues.constant((ModeSetting)s, mod.getAsString());
                return c == null ? null : new JsonPrimitive(WebValues.id(c.name()));
            }
            if (s instanceof ColorSetting) {
                return WebValues.color(mod.getAsJsonObject());
            }
            if (s instanceof EnumChoices) {
                JsonArray out = new JsonArray();
                for (JsonElement e : mod.getAsJsonArray()) {
                    Enum<?> c = WebValues.constant(((EnumChoices)((Object)s)).choices(), e.getAsString());
                    if (c == null) continue;
                    out.add((JsonElement)new JsonPrimitive(WebValues.id(c.name())));
                }
                return out;
            }
            if (s instanceof TextSetting) {
                return new JsonPrimitive(mod.getAsString());
            }
            if (s instanceof PresetSetting) {
                String selected = mod.getAsJsonObject().has("selected") ? mod.getAsJsonObject().get("selected").getAsString() : "";
                for (PresetSetting.Chip chip : WebValues.builtIn((PresetSetting)s)) {
                    if (!chip.id.equals(selected)) continue;
                    return new JsonPrimitive(WebValues.id(chip.id));
                }
                return new JsonPrimitive("custom");
            }
        }
        catch (RuntimeException e) {
            return null;
        }
        return WebValues.copy(mod);
    }

    public static List<PresetSetting.Chip> builtIn(PresetSetting s) {
        ArrayList<PresetSetting.Chip> out = new ArrayList<PresetSetting.Chip>();
        for (PresetSetting.Chip chip : s.chips()) {
            if (chip.removable || "custom".equals(chip.id)) continue;
            out.add(chip);
        }
        return out;
    }

    private static JsonObject color(JsonObject o) {
        String mode = o.has("mode") ? o.get("mode").getAsString().toLowerCase(Locale.ROOT) : "static";
        String a = WebValues.rgba(o.has("a") ? o.get("a").getAsString() : "#FFFFFFFF");
        String b = WebValues.rgba(o.has("b") ? o.get("b").getAsString() : "#FFFFFFFF");
        double chroma = o.has("chromaSpeed") ? o.get("chromaSpeed").getAsDouble() : 1.0;
        double scroll = o.has("scrollSpeed") ? o.get("scrollSpeed").getAsDouble() : 0.0;
        JsonObject web = new JsonObject();
        web.addProperty("mode", mode);
        web.addProperty(COLOR, a);
        JsonArray stops = new JsonArray();
        stops.add((JsonElement)new JsonPrimitive(a));
        stops.add((JsonElement)new JsonPrimitive(b));
        web.add("stops", (JsonElement)stops);
        web.addProperty("speed", (Number)WebValues.number("gradient".equals(mode) ? scroll : chroma));
        JsonObject extra = new JsonObject();
        extra.addProperty("chromaSpeed", (Number)WebValues.number(chroma));
        extra.addProperty("scrollSpeed", (Number)WebValues.number(scroll));
        extra.addProperty("saturation", (Number)WebValues.number(o.has("chromaSaturation") ? o.get("chromaSaturation").getAsDouble() : 0.85));
        extra.addProperty("brightness", (Number)WebValues.number(o.has("chromaBrightness") ? o.get("chromaBrightness").getAsDouble() : 1.0));
        extra.addProperty("spread", (Number)WebValues.number(o.has("chromaSpread") ? o.get("chromaSpread").getAsDouble() : 0.25));
        web.add("extra", (JsonElement)extra);
        return web;
    }

    public static JsonElement toMod(Setting s, JsonElement web) {
        if (web == null || web.isJsonNull()) {
            return null;
        }
        try {
            if (s instanceof BooleanSetting) {
                return web.isJsonPrimitive() && web.getAsJsonPrimitive().isBoolean() ? new JsonPrimitive(Boolean.valueOf(web.getAsBoolean())) : null;
            }
            if (s instanceof SliderSetting) {
                if (!web.isJsonPrimitive() || !web.getAsJsonPrimitive().isNumber()) {
                    return null;
                }
                SliderSetting sl = (SliderSetting)s;
                return new JsonPrimitive((Number)Math.max(sl.getMin(), Math.min(sl.getMax(), web.getAsDouble())));
            }
            if (s instanceof ModeSetting) {
                Enum<?> c = WebValues.constant((ModeSetting)s, web.getAsString());
                return c == null ? null : new JsonPrimitive(c.name());
            }
            if (s instanceof ColorSetting) {
                return web.isJsonObject() ? WebValues.modColor((ColorSetting)s, web.getAsJsonObject()) : null;
            }
            if (s instanceof EnumChoices) {
                JsonArray out = new JsonArray();
                for (JsonElement e : web.getAsJsonArray()) {
                    Enum<?> c = WebValues.constant(((EnumChoices)((Object)s)).choices(), e.getAsString());
                    if (c == null) continue;
                    out.add((JsonElement)new JsonPrimitive(c.name()));
                }
                return out;
            }
            if (s instanceof TextSetting) {
                return web.isJsonPrimitive() ? new JsonPrimitive(web.getAsString()) : null;
            }
            if (s instanceof Choices) {
                String value = web.getAsString();
                for (String[] c : ((Choices)((Object)s)).choices()) {
                    if (!c[0].equals(value)) continue;
                    return new JsonPrimitive(value);
                }
                return null;
            }
            if (s instanceof PresetSetting) {
                String value = web.getAsString();
                JsonObject o = new JsonObject();
                o.addProperty("selected", "custom");
                for (PresetSetting.Chip chip : WebValues.builtIn((PresetSetting)s)) {
                    if (!WebValues.id(chip.id).equals(value) && !chip.id.equals(value)) continue;
                    o.addProperty("selected", chip.id);
                }
                return o;
            }
        }
        catch (RuntimeException e) {
            return null;
        }
        return WebValues.copy(web);
    }

    private static JsonObject modColor(ColorSetting s, JsonObject web) {
        Double spread;
        Double saturation;
        Double scroll;
        String b;
        String mode = web.has("mode") ? web.get("mode").getAsString().toUpperCase(Locale.ROOT) : "STATIC";
        ColorSetting.Mode m = null;
        for (ColorSetting.Mode each : ColorSetting.Mode.values()) {
            if (!each.name().equals(mode)) continue;
            m = each;
        }
        if (m == null || m == ColorSetting.Mode.GLOBAL && !s.allowsGlobal()) {
            return null;
        }
        JsonArray stops = web.has("stops") && web.get("stops").isJsonArray() ? web.getAsJsonArray("stops") : new JsonArray();
        String a = web.has(COLOR) ? web.get(COLOR).getAsString() : null;
        String string = b = stops.size() >= 2 ? stops.get(stops.size() - 1).getAsString() : null;
        if (m == ColorSetting.Mode.GRADIENT && stops.size() >= 2) {
            a = stops.get(0).getAsString();
        }
        JsonObject extra = web.has("extra") && web.get("extra").isJsonObject() ? web.getAsJsonObject("extra") : new JsonObject();
        JsonObject o = new JsonObject();
        o.addProperty("mode", m.name());
        if (a != null) {
            o.addProperty("a", WebValues.argb(a));
        }
        if (b != null) {
            o.addProperty("b", WebValues.argb(b));
        }
        Double speed = web.has("speed") && web.get("speed").isJsonPrimitive() ? Double.valueOf(web.get("speed").getAsDouble()) : null;
        Double chroma = m == ColorSetting.Mode.CHROMA && speed != null ? speed : WebValues.num(extra, "chromaSpeed");
        Double d = scroll = m == ColorSetting.Mode.GRADIENT && speed != null ? speed : WebValues.num(extra, "scrollSpeed");
        if (chroma != null) {
            o.addProperty("chromaSpeed", (Number)chroma);
        }
        if (scroll != null) {
            o.addProperty("scrollSpeed", (Number)scroll);
        }
        if ((saturation = WebValues.num(extra, "saturation")) != null) {
            o.addProperty("chromaSaturation", (Number)saturation);
            Double brightness = WebValues.num(extra, "brightness");
            o.addProperty("chromaBrightness", (Number)(brightness != null ? brightness : 1.0));
        }
        if ((spread = WebValues.num(extra, "spread")) != null) {
            o.addProperty("chromaSpread", (Number)spread);
        }
        return o;
    }

    private static Enum<?> constant(ModeSetting<?> s, String value) {
        return WebValues.constant(s.getValues(), value);
    }

    private static Enum<?> constant(Enum<?>[] constants, String value) {
        for (Enum<?> c : constants) {
            if (!c.name().equals(value)) continue;
            return c;
        }
        for (Enum<?> c : constants) {
            if (!WebValues.id(c.name()).equals(value) && !c.name().equalsIgnoreCase(value)) continue;
            return c;
        }
        return null;
    }

    private static Double num(JsonObject o, String key) {
        return o.has(key) && o.get(key).isJsonPrimitive() && o.get(key).getAsJsonPrimitive().isNumber() ? Double.valueOf(o.get(key).getAsDouble()) : null;
    }

    public static String rgba(String argb) {
        int c = ColorUtil.parseHex(argb, -1);
        return String.format(Locale.ROOT, "#%06X%02X", c & 0xFFFFFF, c >>> 24 & 0xFF);
    }

    public static String rgba(int c) {
        return String.format(Locale.ROOT, "#%06X%02X", c & 0xFFFFFF, c >>> 24 & 0xFF);
    }

    private static String argb(String rgba) {
        String s;
        String string = s = rgba.trim().startsWith("#") ? rgba.trim().substring(1) : rgba.trim();
        if (s.length() == 6) {
            s = s + "FF";
        }
        if (s.length() != 8) {
            throw new IllegalArgumentException(rgba);
        }
        long v = Long.parseLong(s, 16);
        int c = (int)((v & 0xFFL) << 24 | v >>> 8);
        return ColorUtil.toHexArgb(c);
    }

    public static double number(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            return 0.0;
        }
        double f = (float)v;
        if (f == v) {
            return Double.parseDouble(Float.toString((float)v));
        }
        return new BigDecimal(Double.toString(v)).doubleValue();
    }

    private static JsonElement copy(JsonElement e) {
        return new JsonParser().parse(e.toString());
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ServerData
 *  net.minecraft.util.EnumChatFormatting
 */
package com.furiah.visuals.module.ui.scoreboard;

import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.EnumChatFormatting;

public final class ScoreboardRules
extends Setting {
    public static final String ALL = "*";
    private static final Pattern NUMBERS = Pattern.compile("[0-9]+");
    private static final Pattern SPACES = Pattern.compile("\\s+");
    private static final Pattern ADDRESS = Pattern.compile("(?i)^[^a-z0-9]*([a-z0-9-]+\\.)+(net|com|org|gg|io|me|co|eu|us|uk|de|fr|pl|ru|br|nl|es|it|xyz|club|tv|cc|pro|fun|world|network|games?|live|land|host|mc|online|cloud|biz|info|to)[^a-z0-9]*$");
    private final Map<String, LinkedHashSet<String>> rules = new LinkedHashMap<String, LinkedHashSet<String>>();

    public ScoreboardRules(String id) {
        super(id, "Hidden Lines", "The scoreboard lines you hid.");
    }

    public static String normalize(String text) {
        String plain = EnumChatFormatting.func_110646_a((String)(text == null ? "" : text));
        if (plain == null) {
            plain = "";
        }
        plain = NUMBERS.matcher(plain).replaceAll("#");
        return SPACES.matcher(plain).replaceAll(" ").trim();
    }

    public static boolean isAddress(String normalized) {
        return normalized.length() >= 4 && normalized.length() <= 48 && ADDRESS.matcher(normalized).matches();
    }

    public static String scope(String title) {
        Minecraft mc = Minecraft.func_71410_x();
        ServerData server = mc.func_147104_D();
        String host = server == null || server.field_78845_b == null ? "singleplayer" : server.field_78845_b.toLowerCase(Locale.ROOT).trim();
        int colon = host.lastIndexOf(58);
        if (colon > 0 && host.indexOf(58) == colon) {
            host = host.substring(0, colon);
        }
        return host + "|" + ScoreboardRules.normalize(title).toUpperCase(Locale.ROOT);
    }

    public boolean hidden(String scope, String normalized) {
        Set all = this.rules.get(ALL);
        if (all != null && all.contains(normalized)) {
            return true;
        }
        Set here = this.rules.get(scope);
        return here != null && here.contains(normalized);
    }

    public void set(String scope, String normalized, boolean hide) {
        if (hide) {
            LinkedHashSet<String> s = this.rules.get(scope);
            if (s == null) {
                s = new LinkedHashSet();
                this.rules.put(scope, s);
            }
            if (s.add(normalized)) {
                this.fireChanged();
            }
        } else {
            boolean changed = false;
            for (Set set : this.rules.values()) {
                changed |= set.remove(normalized);
            }
            if (changed) {
                this.fireChanged();
            }
        }
    }

    public int count(String scope) {
        Set all = this.rules.get(ALL);
        Set here = this.rules.get(scope);
        return (all == null ? 0 : all.size()) + (here == null || ALL.equals(scope) ? 0 : here.size());
    }

    @Override
    public boolean showInMenu() {
        return false;
    }

    @Override
    public void reset() {
        if (!this.rules.isEmpty()) {
            this.rules.clear();
            this.fireChanged();
        }
    }

    @Override
    public JsonElement toJson() {
        JsonObject o = new JsonObject();
        for (Map.Entry<String, LinkedHashSet<String>> e : this.rules.entrySet()) {
            if (e.getValue().isEmpty()) continue;
            JsonArray a = new JsonArray();
            for (String s : e.getValue()) {
                a.add((JsonElement)new JsonPrimitive(s));
            }
            o.add(e.getKey(), (JsonElement)a);
        }
        return o;
    }

    @Override
    public void fromJson(JsonElement json) {
        this.rules.clear();
        if (json == null || !json.isJsonObject()) {
            return;
        }
        for (Map.Entry e : json.getAsJsonObject().entrySet()) {
            if (!((JsonElement)e.getValue()).isJsonArray()) continue;
            LinkedHashSet<String> s = new LinkedHashSet<String>();
            for (JsonElement v : ((JsonElement)e.getValue()).getAsJsonArray()) {
                if (!v.isJsonPrimitive()) continue;
                s.add(v.getAsString());
            }
            if (s.isEmpty()) continue;
            this.rules.put((String)e.getKey(), s);
        }
    }
}


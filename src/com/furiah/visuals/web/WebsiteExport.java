/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.event.ClickEvent
 *  net.minecraft.event.ClickEvent$Action
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.ChatStyle
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.IChatComponent
 */
package com.furiah.visuals.web;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingDefaults;
import com.furiah.visuals.setting.SettingProbe;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.sound.Sfx;
import com.furiah.visuals.sound.SoundTheme;
import com.furiah.visuals.web.IconExport;
import com.furiah.visuals.web.WebCodes;
import com.furiah.visuals.web.WebPresets;
import com.furiah.visuals.web.WebSchema;
import com.furiah.visuals.web.WebValues;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.Deflater;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.event.ClickEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public final class WebsiteExport {
    public static final String FOLDER = "furiahsvisuals-website";

    private WebsiteExport() {
    }

    public static void fromCommand() {
        Minecraft mc = Minecraft.func_71410_x();
        Result r = WebsiteExport.write(new File(mc.field_71412_D, FOLDER));
        if (mc.field_71439_g == null) {
            return;
        }
        if (!r.ok) {
            FuriahsVisuals.chat("The website export failed: " + (r.problems.isEmpty() ? "see the log." : r.problems.get(r.problems.size() - 1)));
            return;
        }
        ChatComponentText msg = new ChatComponentText("\u00a7d[Furiah's Visuals] \u00a77Website export: " + r.sections + " sections, " + r.styles + " styles, " + r.settings + " settings, " + r.icons + " icons" + (r.problems.isEmpty() ? "" : " (" + r.problems.size() + " notes in the log)") + ". Copy its folder over the website's project: ");
        ChatComponentText link = new ChatComponentText(FOLDER);
        link.func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.WHITE).func_150228_d(Boolean.valueOf(true)).func_150241_a(new ClickEvent(ClickEvent.Action.OPEN_FILE, r.dir.getAbsolutePath())));
        msg.func_150257_a((IChatComponent)link);
        mc.field_71439_g.func_145747_a((IChatComponent)msg);
        for (String p : r.problems) {
            FuriahsVisuals.LOG.info("Website export: {}", new Object[]{p});
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Result write(File dir) {
        Result r = new Result(dir);
        long t0 = System.nanoTime();
        try {
            JsonObject root;
            File schemaFile = new File(dir, "content/mod/schema.json");
            File iconDir = new File(dir, "public/mod-icons");
            WebsiteExport.clear(iconDir);
            Files.createDirectories(schemaFile.getParentFile().toPath(), new FileAttribute[0]);
            Files.createDirectories(iconDir.toPath(), new FileAttribute[0]);
            WebSchema schema = new WebSchema();
            List<Object[]> was = WebsiteExport.atDefaults(WebsiteExport.everySetting());
            try {
                root = schema.build();
            }
            finally {
                WebsiteExport.putBack(was);
            }
            root.add("presetCodec", (JsonElement)WebsiteExport.codec(root, r.problems));
            root.add("sounds", (JsonElement)WebsiteExport.sounds(new File(dir, "public/sounds"), r));
            try (OutputStreamWriter w = new OutputStreamWriter(Files.newOutputStream(schemaFile.toPath(), new OpenOption[0]), StandardCharsets.UTF_8);){
                w.write(new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson((JsonElement)root));
                ((Writer)w).write(10);
            }
            r.problems.addAll(schema.problems);
            r.sections = schema.sectionCount;
            r.styles = schema.styleCount;
            r.settings = schema.settingCount;
            r.rules = schema.ruleCount;
            for (Map.Entry<String, Object> e : schema.icons.entrySet()) {
                BufferedImage img;
                BufferedImage bufferedImage = img = e.getValue() instanceof BufferedImage ? (BufferedImage)e.getValue() : IconExport.render(128, (IconExport.Painter)e.getValue());
                if (img == null) {
                    r.problems.add("Icon " + e.getKey() + ": not drawn (no framebuffers here)");
                    continue;
                }
                ImageIO.write((RenderedImage)img, "png", new File(iconDir, e.getKey()));
                ++r.icons;
            }
            r.ok = true;
        }
        catch (IOException | RuntimeException e) {
            r.problems.add(e.toString());
            FuriahsVisuals.LOG.error("Website export failed", (Throwable)e);
        }
        FuriahsVisuals.LOG.info("Website export {} ms: {}", new Object[]{(System.nanoTime() - t0) / 1000000L, r.summary()});
        return r;
    }

    public static List<String> checkCodes(JsonObject schema) {
        PresetManager.Preset q;
        String error;
        String name;
        ArrayList<String> out = new ArrayList<String>();
        PresetManager pm = FuriahsVisuals.instance.getPresets();
        PresetManager.Preset old = pm.find(name = "Website check");
        if (old != null) {
            pm.delete(old);
        }
        if ((error = pm.create(name)) != null) {
            out.add("could not save the check's preset: " + error);
            return out;
        }
        PresetManager.Preset p = pm.find(name);
        String code = pm.exportCode(p);
        if (code == null || !WebCodes.isCode(code)) {
            out.add("the export made no FVP2 code: " + code);
            return out;
        }
        String imported = pm.importCode(code);
        PresetManager.Preset preset = q = imported.startsWith("!") ? null : pm.find(imported);
        if (q == null) {
            out.add("the code did not import: " + imported);
        } else {
            PresetManager.Preset r;
            JsonObject a = WebPresets.values(p.settings(), null);
            JsonObject b = WebPresets.values(q.settings(), null);
            for (Map.Entry e : a.entrySet()) {
                if (((JsonElement)e.getValue()).equals(b.get((String)e.getKey()))) continue;
                out.add((String)e.getKey() + ": " + e.getValue() + " came back as " + b.get((String)e.getKey()));
            }
            for (Map.Entry e : b.entrySet()) {
                if (a.has((String)e.getKey())) continue;
                out.add((String)e.getKey() + ": came back as " + e.getValue() + " without being in the code");
            }
            FuriahsVisuals.LOG.info("Website check: a code of {} values, {} characters, imported as \"{}\"", new Object[]{a.entrySet().size(), code.length(), imported});
            pm.delete(q);
            String v1 = pm.importCode(WebsiteExport.fvp1(name, p.settings()));
            PresetManager.Preset preset2 = r = v1.startsWith("!") ? null : pm.find(v1);
            if (r == null) {
                out.add("an FVP1 code did not import: " + v1);
            } else {
                if (!WebPresets.values(r.settings(), null).equals((Object)a)) {
                    out.add("an FVP1 code of the same preset imports to other values");
                }
                pm.delete(r);
            }
        }
        pm.delete(pm.find(name));
        HashSet<String> keys = new HashSet<String>();
        WebsiteExport.collectKeys((JsonElement)schema, keys);
        ArrayList<String> missing = new ArrayList<String>();
        for (WebPresets.Binding b : WebPresets.bindings()) {
            if (keys.contains(b.key) || b.key.endsWith(".user") || b.key.endsWith(".defs")) continue;
            missing.add(b.key);
        }
        if (!missing.isEmpty()) {
            out.add(missing.size() + " keys codes carry are not in the schema (the website drops them): " + missing.subList(0, Math.min(40, missing.size())) + (missing.size() > 40 ? "\u2026" : ""));
        }
        return out;
    }

    private static String fvp1(String name, JsonObject config) {
        JsonObject body = new JsonObject();
        body.addProperty("name", name);
        body.add("config", (JsonElement)config);
        Deflater deflater = new Deflater(9);
        deflater.setInput(body.toString().getBytes(StandardCharsets.UTF_8));
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        while (!deflater.finished()) {
            out.write(buf, 0, deflater.deflate(buf));
        }
        deflater.end();
        return "FVP1-" + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    private static void collectKeys(JsonElement e, Set<String> out) {
        block5: {
            block4: {
                if (!e.isJsonArray()) break block4;
                for (JsonElement x : e.getAsJsonArray()) {
                    WebsiteExport.collectKeys(x, out);
                }
                break block5;
            }
            if (!e.isJsonObject()) break block5;
            JsonObject o = e.getAsJsonObject();
            for (String k : new String[]{"enabledKey", "activeKey"}) {
                if (!o.has(k) || !o.get(k).isJsonPrimitive()) continue;
                out.add(o.get(k).getAsString());
            }
            if (o.has("key") && o.get("key").isJsonPrimitive() && (o.has("type") || o.has("default") || o.has("combinable"))) {
                out.add(o.get("key").getAsString());
            }
            for (Map.Entry m : o.entrySet()) {
                if ("presetCodec".equals(m.getKey())) continue;
                WebsiteExport.collectKeys((JsonElement)m.getValue(), out);
            }
        }
    }

    private static JsonObject codec(JsonObject root, List<String> problems) {
        HashSet<String> bound = new HashSet<String>();
        for (WebPresets.Binding b : WebPresets.bindings()) {
            bound.add(b.key);
        }
        ArrayList<JsonObject> rows = new ArrayList<JsonObject>();
        JsonObject small = new JsonObject();
        JsonObject big = new JsonObject();
        for (Object s : root.getAsJsonArray("sections")) {
            JsonObject section = s.getAsJsonObject();
            String enabled = section.get("enabledKey").getAsString();
            if (big.entrySet().isEmpty() && bound.contains(enabled)) {
                big.addProperty(enabled, Boolean.valueOf(!section.get("enabledByDefault").getAsBoolean()));
            }
            if (section.has("stylePicker") && bound.contains(section.getAsJsonObject("stylePicker").get("key").getAsString())) {
                JsonObject picker = section.getAsJsonObject("stylePicker");
                String def = picker.has("default") ? picker.get("default").getAsString() : null;
                for (JsonElement st : section.getAsJsonArray("styles")) {
                    String id = st.getAsJsonObject().get("id").getAsString();
                    if (id.equals(def)) continue;
                    if (small.entrySet().isEmpty()) {
                        small.addProperty(picker.get("key").getAsString(), id);
                        break;
                    }
                    if (!picker.has("combinable") || big.has(picker.getAsJsonObject("combinable").get("activeKey").getAsString())) break;
                    JsonArray active = new JsonArray();
                    for (JsonElement a : picker.getAsJsonObject("combinable").getAsJsonArray("defaultActive")) {
                        active.add(a);
                    }
                    active.add((JsonElement)new JsonPrimitive(id));
                    big.add(picker.getAsJsonObject("combinable").get("activeKey").getAsString(), (JsonElement)active);
                    break;
                }
            }
            WebsiteExport.collect(section, rows);
        }
        HashSet<String> kinds = new HashSet<String>();
        for (JsonObject row : rows) {
            String type = row.get("type").getAsString();
            String key = row.get("key").getAsString();
            if (!bound.contains(key) || big.has(key) || !kinds.add(type)) continue;
            JsonElement changed = WebsiteExport.changed(row);
            if (changed == null) {
                kinds.remove(type);
                continue;
            }
            big.add(key, changed);
        }
        JsonObject codec = new JsonObject();
        codec.addProperty("version", (Number)2);
        codec.addProperty("description", "Furiah's Visuals preset codes (FVP2-): a whole-mod preset as the values it changes. The mod makes them (from 1.1.0) and reads them, and still reads its older FVP1- codes.");
        codec.addProperty("format", "The changed values as one JSON object of the schema's keys (\"Values and keys\": a value equal to its default is left out), as JSON.stringify writes it, deflated with zlib (pako.deflate's defaults, level 6), in base64url without padding, after the prefix FVP2-. A code the mod makes also holds \"$name\", its preset's name. Reading a code, the mod takes what it keeps in its presets and leaves out the rest (the menu's own view settings, key bindings, personal settings, unknown keys); a value a code lacks is its default.");
        ArrayList<JsonObject> tests = new ArrayList<JsonObject>();
        tests.add(small);
        JsonObject pair = new JsonObject();
        for (Object e : big.entrySet()) {
            pair.add((String)e.getKey(), (JsonElement)e.getValue());
            if (pair.entrySet().size() != 2 && !((JsonElement)e.getValue()).isJsonObject()) continue;
            tests.add(pair);
            pair = new JsonObject();
        }
        tests.add(pair);
        JsonArray vectors = new JsonArray();
        for (JsonObject jsonObject : tests) {
            JsonObject again;
            if (jsonObject.entrySet().isEmpty()) continue;
            String code = WebCodes.encode(jsonObject);
            JsonObject back = WebCodes.decode(code);
            if (back == null || !back.equals((Object)jsonObject)) {
                problems.add("Preset code test: " + code + " does not decode to its values");
            }
            if (!(again = WebPresets.values(WebPresets.config(jsonObject), null)).equals((Object)jsonObject)) {
                problems.add("Preset code test: the mod reads " + jsonObject + " back as " + again);
            }
            JsonObject v = new JsonObject();
            v.addProperty("code", code);
            v.add("values", (JsonElement)jsonObject);
            vectors.add((JsonElement)v);
        }
        if (vectors.size() > 0) {
            String common = vectors.get(0).getAsJsonObject().get("code").getAsString();
            for (JsonElement v : vectors) {
                String c = v.getAsJsonObject().get("code").getAsString();
                while (!c.startsWith(common)) {
                    common = common.substring(0, common.length() - 1);
                }
            }
            String string = common.substring(0, Math.max(common.lastIndexOf(45), 0) + 1);
            if (vectors.size() < 2 || !string.equals("FVP2-")) {
                problems.add("Preset code test: the website would take \"" + string + "\" for the codes' prefix");
            }
        }
        codec.add("testVectors", (JsonElement)vectors);
        return codec;
    }

    private static void collect(JsonObject owner, List<JsonObject> out) {
        if (owner.has("groups")) {
            for (JsonElement g : owner.getAsJsonArray("groups")) {
                WebsiteExport.collectRows(g.getAsJsonObject().getAsJsonArray("settings"), out);
            }
        }
        if (owner.has("tabs")) {
            for (JsonElement t : owner.getAsJsonArray("tabs")) {
                WebsiteExport.collect(t.getAsJsonObject(), out);
            }
        }
    }

    private static void collectRows(JsonArray rows, List<JsonObject> out) {
        for (JsonElement e : rows) {
            out.add(e.getAsJsonObject());
            if (!e.getAsJsonObject().has("children")) continue;
            WebsiteExport.collectRows(e.getAsJsonObject().getAsJsonArray("children"), out);
        }
    }

    private static JsonElement changed(JsonObject row) {
        String type = row.get("type").getAsString();
        JsonElement def = row.get("default");
        if ("toggle".equals(type)) {
            return new JsonPrimitive(Boolean.valueOf(!def.getAsBoolean()));
        }
        if ("slider".equals(type)) {
            double min = row.get("min").getAsDouble();
            double max = row.get("max").getAsDouble();
            double step = row.get("step").getAsDouble();
            double v = def.getAsDouble() + step <= max ? def.getAsDouble() + step : def.getAsDouble() - step;
            return v < min || v > max ? null : new JsonPrimitive((Number)WebValues.number(new BigDecimal(Double.toString(v)).setScale(6, RoundingMode.HALF_UP).doubleValue()));
        }
        if ("choice".equals(type)) {
            for (JsonElement o : row.getAsJsonArray("options")) {
                String value = o.getAsJsonObject().get("value").getAsString();
                if (value.equals(def.getAsString())) continue;
                return new JsonPrimitive(value);
            }
            return null;
        }
        if ("multiChoice".equals(type)) {
            JsonArray options = row.getAsJsonArray("options");
            JsonArray v = new JsonArray();
            if (options.size() < 2) {
                return null;
            }
            v.add(options.get(1).getAsJsonObject().get("value"));
            return v.equals((Object)def) ? null : v;
        }
        if ("color".equals(type)) {
            JsonObject c = new JsonParser().parse(def.toString()).getAsJsonObject();
            c.addProperty("mode", "static");
            c.addProperty("color", "#33CCFFFF");
            if (c.has("stops") && c.getAsJsonArray("stops").size() > 0) {
                JsonArray stops = new JsonArray();
                stops.add((JsonElement)new JsonPrimitive("#33CCFFFF"));
                for (int i = 1; i < c.getAsJsonArray("stops").size(); ++i) {
                    stops.add(c.getAsJsonArray("stops").get(i));
                }
                c.add("stops", (JsonElement)stops);
            }
            return c.equals((Object)def) ? null : c;
        }
        return null;
    }

    private static JsonObject sounds(File dir, Result r) throws IOException {
        JsonObject themes = new JsonObject();
        WebsiteExport.clear(dir);
        for (SoundTheme t : SoundTheme.values()) {
            JsonObject ids = new JsonObject();
            String folder = t.name().toLowerCase(Locale.ROOT);
            for (Sfx sfx : Sfx.values()) {
                if (sfx.ordinal() > Sfx.KEY_UP.ordinal()) continue;
                byte[] ogg = AssetSource.bytes("sounds/" + folder + "/" + sfx.file() + ".ogg");
                if (ogg == null) {
                    ogg = AssetSource.bytes("sounds/" + folder + "/" + sfx.file() + "_1.ogg");
                }
                if (ogg == null) continue;
                File out = new File(dir, folder + "/" + sfx.file() + ".ogg");
                Files.createDirectories(out.getParentFile().toPath(), new FileAttribute[0]);
                Files.write(out.toPath(), ogg, new OpenOption[0]);
                String file = folder + "/" + sfx.file() + ".ogg";
                ids.addProperty(sfx.file(), file);
                if (sfx == Sfx.GUI_OPEN) {
                    ids.addProperty("open", file);
                } else if (sfx == Sfx.GUI_CLOSE) {
                    ids.addProperty("close", file);
                }
                ++r.sounds;
            }
            themes.add(WebValues.id(t.name()), (JsonElement)ids);
        }
        return themes;
    }

    private static List<Setting> everySetting() {
        ArrayList<Setting> all = new ArrayList<Setting>();
        for (Module m : FuriahsVisuals.instance.getModules().getModules()) {
            all.addAll(m.getSettings());
        }
        FuriahsVisuals fv = FuriahsVisuals.instance;
        all.add(fv.getTheme());
        all.add(fv.getGlobalColor());
        all.add(fv.getReduceFlashing());
        all.addAll(Arrays.asList(fv.getSounds().all()));
        all.addAll(MenuPrefs.all());
        return all;
    }

    private static List<Object[]> atDefaults(List<Setting> settings) {
        ArrayList<Object[]> was = new ArrayList<Object[]>();
        for (Setting s : settings) {
            Object def = WebsiteExport.defaultOf(s);
            Object now = SettingProbe.current(s);
            if (def == null || now == null || def.equals(now)) continue;
            was.add(new Object[]{s, now});
            SettingProbe.set(s, def);
        }
        return was;
    }

    private static void putBack(List<Object[]> was) {
        for (int i = was.size() - 1; i >= 0; --i) {
            SettingProbe.set((Setting)was.get(i)[0], was.get(i)[1]);
        }
    }

    private static Object defaultOf(Setting s) {
        JsonElement d;
        if (s instanceof BooleanSetting) {
            return ((BooleanSetting)s).getDefault();
        }
        if (s instanceof ModeSetting) {
            return ((ModeSetting)s).getDefault();
        }
        if (s instanceof SliderSetting) {
            return ((SliderSetting)s).getDefault();
        }
        if (s instanceof ColorSetting && (d = SettingDefaults.get(s)) != null && d.isJsonObject() && d.getAsJsonObject().has("mode")) {
            String mode = d.getAsJsonObject().get("mode").getAsString().toUpperCase(Locale.ROOT);
            for (ColorSetting.Mode m : ColorSetting.Mode.values()) {
                if (!m.name().equals(mode)) continue;
                return m;
            }
        }
        return null;
    }

    private static void clear(File dir) throws IOException {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                WebsiteExport.clear(f);
            }
            Files.deleteIfExists(f.toPath());
        }
    }

    public static final class Result {
        public final File dir;
        public final List<String> problems = new ArrayList<String>();
        boolean ok;
        int sections;
        int styles;
        int settings;
        int rules;
        int icons;
        int sounds;

        Result(File dir) {
            this.dir = dir;
        }

        public boolean ok() {
            return this.ok;
        }

        public String summary() {
            if (!this.ok) {
                return "failed: " + (this.problems.isEmpty() ? "see the log" : this.problems.get(this.problems.size() - 1));
            }
            return this.sections + " sections, " + this.styles + " styles, " + this.settings + " settings (" + this.rules + " show/hide rules), " + this.icons + " icons, " + this.sounds + " sounds, " + this.problems.size() + " notes, in " + this.dir;
        }
    }
}


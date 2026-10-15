/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.ui.crosshair.CrosshairDef;
import com.furiah.visuals.module.ui.crosshair.CrosshairElement;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.TextSetting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

final class CrosshairProfiles {
    static final String PREFIX = "FVX1:";
    private static final int MAX_JSON = 262144;
    private static final String ID_PREFIX = "crosshair.";
    private final CrosshairElement e;
    private final TextSetting name;
    private final Store store = new Store();
    private final List<String> names = new ArrayList<String>();
    private final List<JsonObject> data = new ArrayList<JsonObject>();
    private int active = -1;
    private final Map<String, JsonElement> defaults = new HashMap<String, JsonElement>();
    private final Map<CrosshairDef.Kind, JsonObject> defDefaults = new HashMap<CrosshairDef.Kind, JsonObject>();
    private String message;
    private boolean messageError;
    private long messageAt;
    private int checkedAt = -1;
    private boolean modified;
    private static final String NOW_CLASSIC = " (custom image crosshairs were removed: its image is the Classic crosshair now)";

    CrosshairProfiles(CrosshairElement e) {
        this.e = e;
        this.name = (TextSetting)((TextSetting)new TextSetting("crosshair.profileName", "Profile Name", "The name for Save (empty: \"Profile 1\", \"Profile 2\"...).", "", 24).notSaved()).keywords("profile", "name");
    }

    TextSetting nameSetting() {
        return this.name;
    }

    Setting store() {
        return this.store;
    }

    void captureDefaults() {
        for (Setting s : this.e.profileSettings()) {
            this.defaults.put(s.getId(), s.toJson());
        }
    }

    JsonObject snapshot() {
        JsonObject o = new JsonObject();
        JsonObject set = new JsonObject();
        for (Setting s : this.e.profileSettings()) {
            JsonElement v = s.toJson();
            if (v.equals(this.defaults.get(s.getId()))) continue;
            set.add(CrosshairProfiles.shortId(s.getId()), v);
        }
        o.add("s", (JsonElement)set);
        JsonObject defs = new JsonObject();
        for (int i = 0; i < CrosshairElement.COUNT; ++i) {
            if (!this.e.inUse(i)) continue;
            JsonObject all = this.e.defs[i].toJson();
            JsonObject def = this.defaultsOf(this.e.defs[i].kind);
            JsonObject diff = new JsonObject();
            for (Map.Entry en : all.entrySet()) {
                if (((JsonElement)en.getValue()).equals(def.get((String)en.getKey()))) continue;
                diff.add((String)en.getKey(), (JsonElement)en.getValue());
            }
            defs.add(CrosshairElement.key(i), (JsonElement)diff);
        }
        o.add("d", (JsonElement)defs);
        return o;
    }

    private JsonObject defaultsOf(CrosshairDef.Kind kind) {
        JsonObject d = this.defDefaults.get((Object)kind);
        if (d == null) {
            d = CrosshairDef.stored(kind).toJson();
            this.defDefaults.put(kind, d);
        }
        return d;
    }

    private static String shortId(String id) {
        return id.startsWith(ID_PREFIX) ? id.substring(ID_PREFIX.length()) : id;
    }

    boolean apply(JsonObject o) {
        boolean image = false;
        JsonObject set = o.has("s") && o.get("s").isJsonObject() ? o.getAsJsonObject("s") : new JsonObject();
        for (Setting s : this.e.profileSettings()) {
            JsonElement v = set.get(CrosshairProfiles.shortId(s.getId()));
            try {
                if (v != null) {
                    s.fromJson(v);
                    continue;
                }
                s.reset();
            }
            catch (RuntimeException ex) {
                s.reset();
            }
        }
        JsonObject defs = o.has("d") && o.get("d").isJsonObject() ? o.getAsJsonObject("d") : new JsonObject();
        for (int i = 0; i < CrosshairElement.COUNT; ++i) {
            JsonElement d = defs.get(CrosshairElement.key(i));
            try {
                image |= this.e.defs[i].fromJson(d != null && d.isJsonObject() ? d.getAsJsonObject() : null);
                continue;
            }
            catch (RuntimeException ex) {
                this.e.defs[i].reset();
            }
        }
        this.e.defsReplaced();
        if (image) {
            this.e.imageRemoved();
        }
        return image;
    }

    List<String> names() {
        return this.names;
    }

    int active() {
        return this.active;
    }

    boolean modified() {
        if (this.active < 0) {
            return false;
        }
        int changes = FuriahsVisuals.instance.getConfig().changeCount();
        if (changes != this.checkedAt) {
            this.checkedAt = changes;
            this.modified = !this.snapshot().equals((Object)this.data.get(this.active));
        }
        return this.modified;
    }

    String save(String wanted) {
        String n;
        String string = n = wanted == null ? "" : wanted.trim();
        if (n.isEmpty()) {
            int k = this.names.size() + 1;
            while (this.names.contains("Profile " + k)) {
                ++k;
            }
            n = "Profile " + k;
        }
        JsonObject snap = this.snapshot();
        int at = this.names.indexOf(n);
        if (at >= 0) {
            this.data.set(at, snap);
            this.active = at;
            this.say("Updated \"" + n + "\"", false);
        } else {
            this.names.add(n);
            this.data.add(snap);
            this.active = this.names.size() - 1;
            this.say("Saved \"" + n + "\"", false);
        }
        this.checkedAt = -1;
        this.name.set("");
        this.store.changed();
        return this.message;
    }

    void load(int index) {
        if (index < 0 || index >= this.names.size()) {
            return;
        }
        boolean image = this.apply(this.data.get(index));
        if (image) {
            this.data.set(index, this.snapshot());
        }
        this.active = index;
        this.checkedAt = -1;
        this.say("Loaded \"" + this.names.get(index) + "\"" + (image ? NOW_CLASSIC : ""), false);
        this.store.changed();
    }

    void delete(int index) {
        if (index < 0 || index >= this.names.size()) {
            return;
        }
        String n = this.names.remove(index);
        this.data.remove(index);
        if (this.active == index) {
            this.active = -1;
        } else if (this.active > index) {
            --this.active;
        }
        this.say("Deleted \"" + n + "\"", false);
        this.store.changed();
    }

    String next() {
        if (this.names.isEmpty()) {
            return null;
        }
        this.load((this.active + 1) % this.names.size());
        return this.names.get(this.active);
    }

    void tick() {
        if (this.message != null && ClientClock.millis() - this.messageAt > 8000L) {
            this.message = null;
        }
    }

    String message() {
        return this.message;
    }

    boolean messageIsError() {
        return this.messageError;
    }

    void sayCopied(int length) {
        this.say("Code copied (" + length + " characters): paste it anywhere to share", false);
    }

    private void say(String text, boolean error) {
        this.message = text;
        this.messageError = error;
        this.messageAt = ClientClock.millis();
    }

    String describe() {
        return this.names + (this.active >= 0 ? " active " + this.names.get(this.active) : " none active");
    }

    String loadOldForTest(String profileName, JsonObject setup) {
        int at = this.names.indexOf(profileName);
        if (at >= 0) {
            this.names.remove(at);
            this.data.remove(at);
        }
        this.names.add(profileName);
        this.data.add(setup);
        this.load(this.names.size() - 1);
        return this.message + (this.modified() ? ", counts as changed (FAIL)" : ", not changed since loaded (OK)");
    }

    String exportCode() {
        return CrosshairProfiles.encode(this.snapshot());
    }

    static String encode(JsonObject setup) {
        byte[] json = setup.toString().getBytes(StandardCharsets.UTF_8);
        Deflater d = new Deflater(9);
        d.setInput(json);
        d.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        while (!d.finished()) {
            out.write(buf, 0, d.deflate(buf));
        }
        d.end();
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    String importCode(String text, boolean unused) {
        JsonObject o;
        String code;
        String string = code = text == null ? "" : text.replaceAll("\\s+", "");
        if (!code.regionMatches(true, 0, PREFIX, 0, PREFIX.length())) {
            this.say(code.isEmpty() ? "The clipboard is empty: copy a crosshair code first" : "That is not a crosshair code (they start with FVX1:)", true);
            return this.message;
        }
        code = code.substring(PREFIX.length());
        try {
            int n;
            byte[] packed = Base64.getUrlDecoder().decode(code);
            Inflater inf = new Inflater();
            inf.setInput(packed);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            while (!(inf.finished() || (n = inf.inflate(buf)) == 0 && (inf.needsInput() || inf.needsDictionary()))) {
                out.write(buf, 0, n);
                if (out.size() <= 262144) continue;
                throw new DataFormatException("too long");
            }
            inf.end();
            JsonElement root = new JsonParser().parse(new String(out.toByteArray(), StandardCharsets.UTF_8));
            if (!root.isJsonObject() || !root.getAsJsonObject().has("d")) {
                throw new DataFormatException("not a crosshair setup");
            }
            o = root.getAsJsonObject();
        }
        catch (JsonParseException | IllegalArgumentException | IllegalStateException | DataFormatException ex) {
            this.say("That code is broken or cut short (copy all of it)", true);
            return this.message;
        }
        boolean image = this.apply(o);
        this.active = -1;
        this.checkedAt = -1;
        this.say(image ? "Code loaded (custom image crosshairs were removed: its image is the Classic crosshair now): Save keeps it as a profile" : "Code loaded: Save keeps it as a profile", false);
        this.store.changed();
        return this.message;
    }

    private final class Store
    extends Setting {
        Store() {
            super("crosshair.profiles", "Crosshair Profiles", "Your crosshair profiles.");
        }

        void changed() {
            this.fireChanged();
        }

        @Override
        public boolean showInMenu() {
            return false;
        }

        @Override
        public void reset() {
            CrosshairProfiles.this.names.clear();
            CrosshairProfiles.this.data.clear();
            CrosshairProfiles.this.active = -1;
            this.fireChanged();
        }

        @Override
        public JsonElement toJson() {
            JsonObject o = new JsonObject();
            o.addProperty("active", (Number)CrosshairProfiles.this.active);
            JsonArray list = new JsonArray();
            for (int i = 0; i < CrosshairProfiles.this.names.size(); ++i) {
                JsonObject p = new JsonObject();
                p.addProperty("name", (String)CrosshairProfiles.this.names.get(i));
                p.add("data", (JsonElement)CrosshairProfiles.this.data.get(i));
                list.add((JsonElement)p);
            }
            o.add("list", (JsonElement)list);
            return o;
        }

        @Override
        public void fromJson(JsonElement json) {
            CrosshairProfiles.this.names.clear();
            CrosshairProfiles.this.data.clear();
            CrosshairProfiles.this.active = -1;
            if (json == null || !json.isJsonObject()) {
                return;
            }
            JsonObject o = json.getAsJsonObject();
            try {
                if (o.has("list") && o.get("list").isJsonArray()) {
                    for (JsonElement el : o.getAsJsonArray("list")) {
                        String n;
                        if (!el.isJsonObject() || !el.getAsJsonObject().has("name") || !el.getAsJsonObject().has("data") || !el.getAsJsonObject().get("data").isJsonObject() || (n = el.getAsJsonObject().get("name").getAsString().trim()).isEmpty() || CrosshairProfiles.this.names.contains(n)) continue;
                        CrosshairProfiles.this.names.add(n);
                        CrosshairProfiles.this.data.add(el.getAsJsonObject().getAsJsonObject("data"));
                    }
                }
                int a = o.has("active") ? o.get("active").getAsInt() : -1;
                CrosshairProfiles.this.active = a >= 0 && a < CrosshairProfiles.this.names.size() ? a : -1;
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            CrosshairProfiles.this.checkedAt = -1;
        }
    }
}


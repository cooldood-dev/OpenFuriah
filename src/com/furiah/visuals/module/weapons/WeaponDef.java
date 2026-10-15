/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class WeaponDef {
    public final String id;
    public final String name;
    public final String description;
    public final Category category;
    public final List<String> tags;
    public final boolean twoHanded;
    public final Grip grip;
    public final boolean dualWield;
    public final float mass;
    public final float[] bounds;
    public final GripPoint right;
    public final GripPoint left;
    public final Map<String, Role> parts;
    public final String finish;
    public final List<String> finishes;
    public final String handleMaterial;
    public final int handleColor;
    public final int metalColor;
    public final float metalRoughness;
    public final String animations;
    public final List<String> inspects;
    public final String trail;
    public final int accentColor;
    public final boolean accentStatic;
    public final String draw;
    public final Hold firstPerson;
    public final Hold thirdPerson;
    public final Map<String, Pivot> pivots;
    public final Map<String, Float> dangle;
    public final float[] chainPath;
    public final boolean engine;
    public final float[] exhaust;
    public final float[] glow;
    public final String glowPart;
    public final float[] trailSpan;
    public final String extend;
    public final Map<String, float[]> idle;
    public final float[] runes;
    public final float[] motes;
    public final String moteKind;
    public final float[] moteBurst;
    public final float[] dust;
    public final float bendFrom;
    public final float[] arcs;
    public final String arcPart;
    public final float heatIdle;
    public final float heatSwing;
    public final float[] core;
    public final boolean flareOnHit;
    public final float[] shimmer;
    public final Bow bow;
    public final Eye eye;
    public final boolean isNew;
    private final Map<String, String> textures;
    final String resourceRoot;
    final File folder;
    static final Hold DEFAULT_FP = new Hold(new float[]{0.38f, -0.42f, -0.72f}, new float[]{-0.5f, 0.3f, -0.8f}, new float[]{0.0f, -1.0f, -0.2f}, 1.0f);
    static final Hold DEFAULT_FP_2H = new Hold(new float[]{0.3f, -0.5f, -0.7f}, new float[]{-0.75f, 0.35f, -0.55f}, new float[]{0.0f, -1.0f, -0.3f}, 1.0f);
    static final Hold TP_HAMMER = new Hold(new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, -0.72f, -0.7f}, new float[]{0.0f, 0.7f, -0.72f}, 1.0f);
    static final Hold TP_REVERSE = new Hold(new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, -0.92f, 0.4f}, new float[]{0.0f, -0.4f, -0.92f}, 1.0f);
    static final Hold TP_TWO_HANDED = new Hold(new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.12f, -0.75f, -0.65f}, new float[]{-0.02f, 0.67f, -0.74f}, 1.0f);
    public final Hold dualHold;

    private WeaponDef(JsonObject o, String resourceRoot, File folder) {
        float[] fArray;
        float[] sTo;
        float[] fArray2;
        float[] coreAt;
        float[] fArray3;
        float[] aTo;
        float[] fArray4;
        float[] mVia;
        float[] fArray5;
        float[] fArray6;
        float[] tTo;
        float[] fArray7;
        float[] gTo;
        float[] fArray8;
        float[] exDir;
        float[] fArray9;
        this.resourceRoot = resourceRoot;
        this.folder = folder;
        this.id = WeaponDef.str(o, "id", folder != null ? folder.getName() : "weapon").toLowerCase(Locale.ROOT);
        this.name = WeaponDef.str(o, "name", this.id);
        this.description = WeaponDef.str(o, "description", "");
        this.category = folder != null ? Category.IMPORTED : Category.of(WeaponDef.str(o, "category", "imported"));
        this.tags = WeaponDef.strings(o, "tags");
        this.twoHanded = WeaponDef.num(o, "hands", 1.0) >= 2.0;
        this.grip = this.twoHanded ? Grip.TWO_HANDED : Grip.of(WeaponDef.str(o, "grip", "hammer"));
        this.dualWield = !this.twoHanded && WeaponDef.bool(o, "dualWield", true);
        this.mass = (float)WeaponDef.num(o, "mass", 0.6);
        float[] b = WeaponDef.floats(o, "bounds", 6);
        if (b != null) {
            fArray9 = b;
        } else {
            float[] fArray10 = new float[6];
            fArray10[0] = -0.1f;
            fArray10[1] = -0.2f;
            fArray10[2] = -0.05f;
            fArray10[3] = 0.1f;
            fArray10[4] = 0.6f;
            fArray9 = fArray10;
            fArray10[5] = 0.05f;
        }
        this.bounds = fArray9;
        JsonObject grips = o.has("grips") && o.get("grips").isJsonObject() ? o.getAsJsonObject("grips") : new JsonObject();
        this.right = WeaponDef.gripPoint(grips, "right", new float[]{0.0f, 0.0f, 0.0f});
        this.left = grips.has("left") ? WeaponDef.gripPoint(grips, "left", new float[]{0.0f, -0.3f, 0.0f}) : null;
        LinkedHashMap p = new LinkedHashMap();
        if (o.has("parts") && o.get("parts").isJsonObject()) {
            for (Map.Entry e : o.getAsJsonObject("parts").entrySet()) {
                p.put(e.getKey(), Role.of(((JsonElement)e.getValue()).getAsString()));
            }
        }
        this.parts = Collections.unmodifiableMap(p);
        List<String> f = WeaponDef.strings(o, "finishes");
        this.finish = WeaponDef.str(o, "finish", f.isEmpty() ? "steel_polished" : f.get(0));
        ArrayList<String> offered = new ArrayList<String>(f.isEmpty() ? Collections.singletonList(this.finish) : f);
        if (!"vanilla".equals(this.id)) {
            for (String every : new String[]{"bone", "crimson", "sapphire"}) {
                if (offered.contains(every)) continue;
                offered.add(every);
            }
        }
        this.finishes = Collections.unmodifiableList(offered);
        JsonObject handle = o.has("handle") && o.get("handle").isJsonObject() ? o.getAsJsonObject("handle") : new JsonObject();
        this.handleMaterial = WeaponDef.str(handle, "material", "rubber");
        this.handleColor = WeaponDef.color(WeaponDef.str(handle, "color", "#202022"));
        JsonObject metal = o.has("metal") && o.get("metal").isJsonObject() ? o.getAsJsonObject("metal") : new JsonObject();
        this.metalColor = WeaponDef.color(WeaponDef.str(metal, "color", "#8A8C90"));
        this.metalRoughness = (float)WeaponDef.num(metal, "roughness", 0.35);
        this.animations = WeaponDef.str(o, "animations", this.twoHanded ? "heavy" : "sword");
        this.inspects = WeaponDef.strings(o, "inspects");
        this.trail = WeaponDef.str(o, "trail", "none");
        this.accentColor = WeaponDef.color(WeaponDef.str(o, "accent", "#B45CFF"));
        this.accentStatic = WeaponDef.bool(o, "accentStatic", false);
        this.draw = WeaponDef.str(o, "draw", null);
        this.firstPerson = Hold.read(WeaponDef.obj(o, "firstPerson"), this.twoHanded ? DEFAULT_FP_2H : DEFAULT_FP);
        this.thirdPerson = Hold.read(WeaponDef.obj(o, "thirdPerson"), this.twoHanded ? TP_TWO_HANDED : (this.grip == Grip.REVERSE ? TP_REVERSE : TP_HAMMER));
        this.dualHold = WeaponDef.obj(o, "dualHold") == null ? null : Hold.read(WeaponDef.obj(o, "dualHold"), DEFAULT_FP);
        LinkedHashMap<String, Pivot> pv = new LinkedHashMap<String, Pivot>();
        JsonObject pivotJson = WeaponDef.obj(o, "pivots");
        if (pivotJson != null) {
            for (Map.Entry entry : pivotJson.entrySet()) {
                float[] fArray11;
                if (!((JsonElement)entry.getValue()).isJsonObject()) continue;
                float[] origin = WeaponDef.floats(((JsonElement)entry.getValue()).getAsJsonObject(), "origin", 3);
                float[] axis = WeaponDef.floats(((JsonElement)entry.getValue()).getAsJsonObject(), "axis", 3);
                String parent = WeaponDef.str(((JsonElement)entry.getValue()).getAsJsonObject(), "parent", null);
                Object k = entry.getKey();
                float[] fArray12 = origin != null ? origin : new float[3];
                if (axis != null) {
                    fArray11 = axis;
                } else {
                    float[] fArray13 = new float[3];
                    fArray13[0] = 0.0f;
                    fArray13[1] = 0.0f;
                    fArray11 = fArray13;
                    fArray13[2] = 1.0f;
                }
                pv.put((String)k, new Pivot(fArray12, fArray11, parent != null && !parent.equals(entry.getKey()) ? parent : null));
            }
        }
        for (Map.Entry entry : new ArrayList(pv.entrySet())) {
            int depth;
            Object up = ((Pivot)entry.getValue()).parent;
            for (depth = 0; up != null && pv.containsKey(up) && depth < 8; ++depth) {
                up = ((Pivot)pv.get((Object)up)).parent;
            }
            if (((Pivot)entry.getValue()).parent == null || pv.containsKey(((Pivot)entry.getValue()).parent) && depth < 8) continue;
            pv.put((String)entry.getKey(), new Pivot(((Pivot)entry.getValue()).origin, ((Pivot)entry.getValue()).axis, null));
        }
        this.pivots = Collections.unmodifiableMap(pv);
        LinkedHashMap dg = new LinkedHashMap();
        JsonObject jsonObject = WeaponDef.obj(o, "dangle");
        if (jsonObject != null) {
            for (Map.Entry e : jsonObject.entrySet()) {
                if (!((JsonElement)e.getValue()).isJsonPrimitive() || !pv.containsKey(e.getKey())) continue;
                dg.put(e.getKey(), Float.valueOf(Math.max(0.0f, Math.min(1.0f, ((JsonElement)e.getValue()).getAsFloat()))));
            }
        }
        this.dangle = Collections.unmodifiableMap(dg);
        JsonObject chainJson = WeaponDef.obj(o, "chain");
        this.chainPath = chainJson == null ? null : WeaponDef.floats(chainJson, "path", 4);
        this.engine = WeaponDef.bool(o, "engine", false);
        JsonObject exhaustJson = WeaponDef.obj(o, "exhaust");
        float[] exPos = exhaustJson == null ? null : WeaponDef.floats(exhaustJson, "pos", 3);
        float[] fArray14 = exDir = exhaustJson == null ? null : WeaponDef.floats(exhaustJson, "dir", 3);
        if (exPos == null) {
            fArray8 = null;
        } else {
            float[] fArray15 = new float[6];
            fArray15[0] = exPos[0];
            fArray15[1] = exPos[1];
            fArray15[2] = exPos[2];
            fArray15[3] = exDir != null ? exDir[0] : 0.0f;
            fArray15[4] = exDir != null ? exDir[1] : 1.0f;
            fArray8 = fArray15;
            fArray15[5] = exDir != null ? exDir[2] : 0.0f;
        }
        this.exhaust = fArray8;
        JsonObject glowJson = WeaponDef.obj(o, "glow");
        float[] gFrom = glowJson == null ? null : WeaponDef.floats(glowJson, "from", 3);
        float[] fArray16 = gTo = glowJson == null ? null : WeaponDef.floats(glowJson, "to", 3);
        if (gFrom == null || gTo == null) {
            fArray7 = null;
        } else {
            float[] fArray17 = new float[7];
            fArray17[0] = gFrom[0];
            fArray17[1] = gFrom[1];
            fArray17[2] = gFrom[2];
            fArray17[3] = gTo[0];
            fArray17[4] = gTo[1];
            fArray17[5] = gTo[2];
            fArray7 = fArray17;
            fArray17[6] = (float)WeaponDef.num(glowJson, "width", 0.06);
        }
        this.glow = fArray7;
        this.glowPart = glowJson == null ? null : WeaponDef.str(glowJson, "part", null);
        JsonObject trailJson = WeaponDef.obj(o, "trailSpan");
        float[] tFrom = trailJson == null ? null : WeaponDef.floats(trailJson, "from", 3);
        float[] fArray18 = tTo = trailJson == null ? null : WeaponDef.floats(trailJson, "to", 3);
        if (tFrom == null || tTo == null) {
            fArray6 = null;
        } else {
            float[] fArray19 = new float[6];
            fArray19[0] = tFrom[0];
            fArray19[1] = tFrom[1];
            fArray19[2] = tFrom[2];
            fArray19[3] = tTo[0];
            fArray19[4] = tTo[1];
            fArray6 = fArray19;
            fArray19[5] = tTo[2];
        }
        this.trailSpan = fArray6;
        this.extend = WeaponDef.str(o, "extend", null);
        LinkedHashMap id = new LinkedHashMap();
        JsonObject idleJson = WeaponDef.obj(o, "idle");
        if (idleJson != null) {
            for (Map.Entry e : idleJson.entrySet()) {
                if (!((JsonElement)e.getValue()).isJsonObject() || !pv.containsKey(e.getKey())) continue;
                JsonObject m = ((JsonElement)e.getValue()).getAsJsonObject();
                float[] bob = WeaponDef.floats(m, "bob", 2);
                id.put(e.getKey(), new float[]{(float)WeaponDef.num(m, "spin", 0.0), bob != null ? bob[0] : 0.0f, bob != null ? bob[1] : 0.0f});
            }
        }
        this.idle = Collections.unmodifiableMap(id);
        JsonObject runesJson = WeaponDef.obj(o, "runes");
        if (runesJson == null) {
            fArray5 = null;
        } else {
            float[] fArray20 = new float[2];
            fArray20[0] = (float)WeaponDef.num(runesJson, "from", 0.0);
            fArray5 = fArray20;
            fArray20[1] = (float)WeaponDef.num(runesJson, "to", 1.0);
        }
        this.runes = fArray5;
        JsonObject motesJson = WeaponDef.obj(o, "motes");
        float[] mFrom = motesJson == null ? null : WeaponDef.floats(motesJson, "from", 3);
        float[] mTo = motesJson == null ? null : WeaponDef.floats(motesJson, "to", 3);
        float[] fArray21 = mVia = motesJson == null ? null : WeaponDef.floats(motesJson, "via", 3);
        if (mFrom == null || mTo == null) {
            fArray4 = null;
        } else if (mVia == null) {
            float[] fArray22 = new float[8];
            fArray22[0] = mFrom[0];
            fArray22[1] = mFrom[1];
            fArray22[2] = mFrom[2];
            fArray22[3] = mTo[0];
            fArray22[4] = mTo[1];
            fArray22[5] = mTo[2];
            fArray22[6] = (float)WeaponDef.num(motesJson, "rate", 2.0);
            fArray4 = fArray22;
            fArray22[7] = (float)WeaponDef.num(motesJson, "rise", 0.05);
        } else {
            float[] fArray23 = new float[11];
            fArray23[0] = mFrom[0];
            fArray23[1] = mFrom[1];
            fArray23[2] = mFrom[2];
            fArray23[3] = mTo[0];
            fArray23[4] = mTo[1];
            fArray23[5] = mTo[2];
            fArray23[6] = (float)WeaponDef.num(motesJson, "rate", 2.0);
            fArray23[7] = (float)WeaponDef.num(motesJson, "rise", 0.05);
            fArray23[8] = mVia[0];
            fArray23[9] = mVia[1];
            fArray4 = fArray23;
            fArray23[10] = mVia[2];
        }
        this.motes = fArray4;
        this.moteKind = motesJson == null ? null : WeaponDef.str(motesJson, "kind", "mote");
        this.moteBurst = this.motes == null ? null : WeaponDef.floats(motesJson, "burst", 3);
        JsonObject dustJson = WeaponDef.obj(o, "dust");
        this.dust = dustJson == null ? null : WeaponDef.floats(dustJson, "at", 3);
        JsonObject bendJson = WeaponDef.obj(o, "bend");
        this.bendFrom = bendJson == null ? 0.0f : (float)WeaponDef.num(bendJson, "from", 0.0);
        JsonObject arcJson = WeaponDef.obj(o, "arcs");
        float[] aFrom = arcJson == null ? null : WeaponDef.floats(arcJson, "from", 3);
        float[] fArray24 = aTo = arcJson == null ? null : WeaponDef.floats(arcJson, "to", 3);
        if (aFrom == null || aTo == null) {
            fArray3 = null;
        } else {
            float[] fArray25 = new float[8];
            fArray25[0] = aFrom[0];
            fArray25[1] = aFrom[1];
            fArray25[2] = aFrom[2];
            fArray25[3] = aTo[0];
            fArray25[4] = aTo[1];
            fArray25[5] = aTo[2];
            fArray25[6] = (float)WeaponDef.num(arcJson, "width", 0.004);
            fArray3 = fArray25;
            fArray25[7] = (float)WeaponDef.num(arcJson, "rate", 1.0);
        }
        this.arcs = fArray3;
        this.arcPart = arcJson == null ? null : WeaponDef.str(arcJson, "part", null);
        JsonObject heatJson = WeaponDef.obj(o, "heat");
        this.heatIdle = heatJson == null ? 0.0f : Math.max(0.0f, Math.min(1.0f, (float)WeaponDef.num(heatJson, "idle", 0.5)));
        this.heatSwing = heatJson == null ? 0.0f : Math.max(0.0f, Math.min(1.0f, (float)WeaponDef.num(heatJson, "swing", 0.3)));
        JsonObject coreJson = WeaponDef.obj(o, "core");
        float[] fArray26 = coreAt = coreJson == null ? null : WeaponDef.floats(coreJson, "at", 3);
        if (coreAt == null) {
            fArray2 = null;
        } else {
            float[] fArray27 = new float[4];
            fArray27[0] = coreAt[0];
            fArray27[1] = coreAt[1];
            fArray27[2] = coreAt[2];
            fArray2 = fArray27;
            fArray27[3] = Math.max(0.01f, (float)WeaponDef.num(coreJson, "reach", 1.0));
        }
        this.core = fArray2;
        this.flareOnHit = WeaponDef.bool(o, "flareOnHit", false);
        JsonObject shimmerJson = WeaponDef.obj(o, "shimmer");
        float[] sFrom = shimmerJson == null ? null : WeaponDef.floats(shimmerJson, "from", 3);
        float[] fArray28 = sTo = shimmerJson == null ? null : WeaponDef.floats(shimmerJson, "to", 3);
        if (sFrom == null || sTo == null) {
            fArray = null;
        } else {
            float[] fArray29 = new float[7];
            fArray29[0] = sFrom[0];
            fArray29[1] = sFrom[1];
            fArray29[2] = sFrom[2];
            fArray29[3] = sTo[0];
            fArray29[4] = sTo[1];
            fArray29[5] = sTo[2];
            fArray = fArray29;
            fArray29[6] = (float)WeaponDef.num(shimmerJson, "height", 0.08);
        }
        this.shimmer = fArray;
        this.bow = Bow.read(WeaponDef.obj(o, "bow"));
        this.eye = Eye.read(WeaponDef.obj(o, "eye"), pv);
        this.isNew = folder == null && WeaponDef.bool(o, "new", false);
        LinkedHashMap<String, String> tx = new LinkedHashMap<String, String>();
        JsonObject texJson = WeaponDef.obj(o, "textures");
        for (String kind : new String[]{"albedo", "material", "normal"}) {
            tx.put(kind, texJson != null ? WeaponDef.str(texJson, kind, kind + ".png") : kind + ".png");
        }
        this.textures = Collections.unmodifiableMap(tx);
    }

    private static JsonObject obj(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
    }

    String texture(String kind) {
        return this.textures.get(kind);
    }

    InputStream open(String name) throws IOException {
        if (this.folder != null) {
            return WeaponAssets.openFile(this.folder, name);
        }
        return this.resourceRoot == null ? null : AssetSource.open(this.resourceRoot + name);
    }

    static WeaponDef bundled(JsonObject json, String root) {
        return new WeaponDef(json, root, null);
    }

    static WeaponDef imported(JsonObject json, File folder) {
        return new WeaponDef(json, null, folder);
    }

    static WeaponDef vanilla() {
        JsonObject o = new JsonObject();
        o.addProperty("id", "vanilla");
        o.addProperty("name", "Vanilla");
        o.addProperty("category", "vanilla");
        o.addProperty("description", "Your resource pack's own item, exactly as it draws it");
        o.addProperty("hands", (Number)1);
        o.addProperty("mass", (Number)0.5);
        JsonArray tags = new JsonArray();
        for (String t : new String[]{"vanilla", "default", "resource pack", "texture pack", "item"}) {
            tags.add((JsonElement)new JsonPrimitive(t));
        }
        o.add("tags", (JsonElement)tags);
        JsonArray inspects = new JsonArray();
        for (String t : new String[]{"flip_present", "look_over", "twirl", "toss_catch"}) {
            inspects.add((JsonElement)new JsonPrimitive(t));
        }
        o.add("inspects", (JsonElement)inspects);
        o.addProperty("animations", "vanilla");
        return new WeaponDef(o, null, null);
    }

    public boolean isVanilla() {
        return "vanilla".equals(this.id);
    }

    public boolean isImported() {
        return this.folder != null;
    }

    public boolean isBow() {
        return this.bow != null;
    }

    public float length() {
        return this.bounds[4] - this.bounds[1];
    }

    public String categoryName() {
        return this.category.displayName;
    }

    public Role roleOf(String group) {
        Role r = this.parts.get(group);
        return r != null ? r : Role.FIXED;
    }

    private static GripPoint gripPoint(JsonObject grips, String key, float[] fallbackPos) {
        float[] fArray;
        float[] fArray2;
        JsonObject g = grips.has(key) && grips.get(key).isJsonObject() ? grips.getAsJsonObject(key) : new JsonObject();
        float[] pos = WeaponDef.floats(g, "pos", 3);
        float[] axis = WeaponDef.floats(g, "axis", 3);
        float[] edge = WeaponDef.floats(g, "edge", 3);
        float[] reach = WeaponDef.floats(g, "reach", 3);
        float[] fArray3 = pos != null ? pos : fallbackPos;
        if (axis != null) {
            fArray2 = axis;
        } else {
            float[] fArray4 = new float[3];
            fArray4[0] = 0.0f;
            fArray4[1] = 1.0f;
            fArray2 = fArray4;
            fArray4[2] = 0.0f;
        }
        if (edge != null) {
            fArray = edge;
        } else {
            float[] fArray5 = new float[3];
            fArray5[0] = 1.0f;
            fArray5[1] = 0.0f;
            fArray = fArray5;
            fArray5[2] = 0.0f;
        }
        return new GripPoint(fArray3, fArray2, fArray, reach);
    }

    static String str(JsonObject o, String key, String fallback) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : fallback;
    }

    static double num(JsonObject o, String key, double fallback) {
        JsonElement e = o.get(key);
        try {
            return e != null && e.isJsonPrimitive() ? e.getAsDouble() : fallback;
        }
        catch (RuntimeException ex) {
            return fallback;
        }
    }

    static boolean bool(JsonObject o, String key, boolean fallback) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() ? e.getAsBoolean() : fallback;
    }

    static List<String> strings(JsonObject o, String key) {
        ArrayList<String> out = new ArrayList<String>();
        JsonElement e = o.get(key);
        if (e != null && e.isJsonArray()) {
            for (JsonElement x : e.getAsJsonArray()) {
                if (!x.isJsonPrimitive()) continue;
                out.add(x.getAsString());
            }
        }
        return Collections.unmodifiableList(out);
    }

    static float[] floats(JsonObject o, String key, int n) {
        JsonElement e = o.get(key);
        if (e == null || !e.isJsonArray()) {
            return null;
        }
        JsonArray a = e.getAsJsonArray();
        if (a.size() < n) {
            return null;
        }
        float[] out = new float[n];
        for (int i = 0; i < n; ++i) {
            out[i] = a.get(i).getAsFloat();
        }
        return out;
    }

    static int color(String hex) {
        String h = hex.startsWith("#") ? hex.substring(1) : hex;
        try {
            long v = Long.parseLong(h, 16);
            return h.length() <= 6 ? (int)(0xFF000000L | v) : (int)v;
        }
        catch (NumberFormatException e) {
            return -8355712;
        }
    }

    public static final class GripPoint {
        public final float x;
        public final float y;
        public final float z;
        public final float ax;
        public final float ay;
        public final float az;
        public final float ex;
        public final float ey;
        public final float ez;
        public final float[] reach;

        GripPoint(float[] pos, float[] axis, float[] edge) {
            this(pos, axis, edge, null);
        }

        GripPoint(float[] pos, float[] axis, float[] edge, float[] reach) {
            this.x = pos[0];
            this.y = pos[1];
            this.z = pos[2];
            this.ax = axis[0];
            this.ay = axis[1];
            this.az = axis[2];
            this.ex = edge[0];
            this.ey = edge[1];
            this.ez = edge[2];
            this.reach = reach;
        }
    }

    public static final class Eye {
        public final float[] at;
        public final String gem;
        public final String iris;
        public final String pupil;
        public final String upper;
        public final String lower;
        public final float close;
        public final int[] pixels;

        Eye(float[] at, String gem, String iris, String pupil, String upper, String lower, float close, int[] pixels) {
            this.at = at;
            this.gem = gem;
            this.iris = iris;
            this.pupil = pupil;
            this.upper = upper;
            this.lower = lower;
            this.close = close;
            this.pixels = pixels;
        }

        boolean owns(String part) {
            return part.equals(this.gem) || part.equals(this.iris) || part.equals(this.pupil) || part.equals(this.upper) || part.equals(this.lower);
        }

        static Eye read(JsonObject o, Map<String, Pivot> pivots) {
            String gem;
            float[] at = o == null ? null : WeaponDef.floats(o, "at", 3);
            String string = gem = o == null ? null : WeaponDef.str(o, "gem", null);
            if (at == null || gem == null || !pivots.containsKey(gem)) {
                return null;
            }
            List<String> lids = WeaponDef.strings(o, "lids");
            int[] px = new int[]{1, 1, 2};
            JsonElement p = o.get("pixels");
            if (p != null && p.isJsonArray() && p.getAsJsonArray().size() == 3) {
                for (int i = 0; i < 3; ++i) {
                    px[i] = Math.max(0, Math.min(4, p.getAsJsonArray().get(i).getAsInt()));
                }
            }
            return new Eye(at, gem, WeaponDef.str(o, "iris", null), WeaponDef.str(o, "pupil", null), lids.size() > 0 ? lids.get(0) : null, lids.size() > 1 ? lids.get(1) : null, Math.max(0.0f, Math.min(90.0f, (float)WeaponDef.num(o, "close", 38.0))), px);
        }
    }

    public static final class Bow {
        public final float[] tips;
        public final float[] nock;
        public final float draw;
        public final float from;
        public final float bend;
        public final String[][] limbs;
        public final String arrow;
        public final int stringColor;
        public final Hold aim;
        public final float[] rest;
        public final Map<String, Float> fan;
        public final boolean stringGlow;
        public final float glowRest;
        public final float stringAlpha;
        static final Hold AIM = new Hold(new float[]{0.06f, -0.2f, -0.78f}, new float[]{-0.12f, 1.0f, 0.02f}, new float[]{0.0f, 0.0f, -1.0f}, 1.0f);

        Bow(float[] tips, float[] nock, float draw, float from, float bend, String[][] limbs, String arrow, int stringColor, Hold aim, float[] rest, Map<String, Float> fan, boolean stringGlow, float glowRest, float stringAlpha) {
            this.tips = tips;
            this.nock = nock;
            this.draw = draw;
            this.from = from;
            this.bend = bend;
            this.limbs = limbs;
            this.arrow = arrow;
            this.stringColor = stringColor;
            this.aim = aim;
            this.rest = rest;
            this.fan = fan;
            this.stringGlow = stringGlow;
            this.glowRest = glowRest;
            this.stringAlpha = stringAlpha;
        }

        public float glow(float pull, float flare) {
            return this.glowRest + (1.0f - this.glowRest) * Math.max(0.0f, Math.min(1.0f, Math.max(pull, flare)));
        }

        static Bow read(JsonObject o) {
            float[] fArray;
            float[] fArray2;
            if (o == null || !o.has("tips") || !o.get("tips").isJsonArray() || o.getAsJsonArray("tips").size() != 2) {
                return null;
            }
            float[] tips = new float[6];
            for (int i = 0; i < 2; ++i) {
                JsonElement t = o.getAsJsonArray("tips").get(i);
                if (!t.isJsonArray() || t.getAsJsonArray().size() != 3) {
                    return null;
                }
                for (int k = 0; k < 3; ++k) {
                    tips[i * 3 + k] = t.getAsJsonArray().get(k).getAsFloat();
                }
            }
            float[] nock = WeaponDef.floats(o, "nock", 3);
            String[][] limbs = new String[2][];
            JsonElement l = o.get("limbs");
            for (int i = 0; i < 2; ++i) {
                ArrayList<String> names = new ArrayList<String>();
                if (l != null && l.isJsonArray() && l.getAsJsonArray().size() > i && l.getAsJsonArray().get(i).isJsonArray()) {
                    for (JsonElement n : l.getAsJsonArray().get(i).getAsJsonArray()) {
                        names.add(n.getAsString());
                    }
                }
                limbs[i] = names.toArray(new String[0]);
            }
            float[] rest = WeaponDef.floats(o, "rest", 3);
            LinkedHashMap fan = new LinkedHashMap();
            JsonObject fanJson = WeaponDef.obj(o, "fan");
            if (fanJson != null) {
                for (Map.Entry e : fanJson.entrySet()) {
                    if (!((JsonElement)e.getValue()).isJsonPrimitive() || !((JsonElement)e.getValue()).getAsJsonPrimitive().isNumber()) continue;
                    fan.put(e.getKey(), Float.valueOf(((JsonElement)e.getValue()).getAsFloat()));
                }
            }
            if (nock != null) {
                fArray2 = nock;
            } else {
                float[] fArray3 = new float[3];
                fArray3[0] = tips[0];
                fArray3[1] = 0.0f;
                fArray2 = fArray3;
                fArray3[2] = 0.0f;
            }
            float f = Math.max(0.0f, (float)WeaponDef.num(o, "draw", 0.5));
            float f2 = Math.max(0.0f, (float)WeaponDef.num(o, "from", 0.1));
            float f3 = (float)WeaponDef.num(o, "bend", 0.15);
            String string = WeaponDef.str(o, "arrow", null);
            int n = WeaponDef.color(WeaponDef.str(o, "string", "#2E2A24"));
            Hold hold = Hold.read(WeaponDef.obj(o, "aim"), AIM);
            if (rest != null) {
                fArray = rest;
            } else {
                float[] fArray4 = new float[3];
                fArray4[0] = 0.08f;
                fArray4[1] = -0.32f;
                fArray = fArray4;
                fArray4[2] = 0.1f;
            }
            return new Bow(tips, fArray2, f, f2, f3, limbs, string, n, hold, fArray, Collections.unmodifiableMap(fan), WeaponDef.bool(o, "stringGlow", false), Math.max(0.0f, Math.min(1.0f, (float)WeaponDef.num(o, "glowRest", 1.0))), Math.max(0.1f, Math.min(1.0f, (float)WeaponDef.num(o, "stringAlpha", 1.0))));
        }
    }

    public static final class Pivot {
        public final float[] origin;
        public final float[] axis;
        public final String parent;

        Pivot(float[] origin, float[] axis, String parent) {
            this.origin = origin;
            this.axis = axis;
            this.parent = parent;
        }
    }

    public static final class Hold {
        public final float[] pos;
        public final float[] tip;
        public final float[] edge;
        public final float scale;
        public final float[] shoulder;
        public final float[] leftShoulder;
        public final float twist;
        public final boolean shoulderRest;

        Hold(float[] pos, float[] tip, float[] edge, float scale) {
            this(pos, tip, edge, scale, null, null, 18.0f, false);
        }

        Hold(float[] pos, float[] tip, float[] edge, float scale, float[] shoulder, float[] leftShoulder, float twist, boolean shoulderRest) {
            this.pos = pos;
            this.tip = tip;
            this.edge = edge;
            this.scale = scale;
            this.shoulder = shoulder;
            this.leftShoulder = leftShoulder;
            this.twist = twist;
            this.shoulderRest = shoulderRest;
        }

        static Hold read(JsonObject o, Hold fallback) {
            if (o == null) {
                return fallback;
            }
            float[] pos = WeaponDef.floats(o, "pos", 3);
            float[] tip = WeaponDef.floats(o, "tip", 3);
            float[] edge = WeaponDef.floats(o, "edge", 3);
            float[] sh = WeaponDef.floats(o, "shoulder", 3);
            float[] lsh = WeaponDef.floats(o, "leftShoulder", 3);
            String rest = WeaponDef.str(o, "rest", "");
            return new Hold(pos != null ? pos : fallback.pos, tip != null ? tip : fallback.tip, edge != null ? edge : fallback.edge, (float)WeaponDef.num(o, "scale", fallback.scale), sh != null ? sh : fallback.shoulder, lsh != null ? lsh : fallback.leftShoulder, (float)WeaponDef.num(o, "twist", fallback.twist), "shoulder".equals(rest) || "side".equals(rest) || fallback.shoulderRest && !o.has("rest"));
        }
    }

    public static enum Role {
        BLADE,
        METAL,
        HANDLE,
        ACCENT,
        ENERGY,
        FIXED,
        PAINT,
        CHAIN;


        static Role of(String s) {
            for (Role r : Role.values()) {
                if (!r.name().equalsIgnoreCase(s)) continue;
                return r;
            }
            return FIXED;
        }
    }

    public static enum Grip {
        HAMMER,
        REVERSE,
        TWO_HANDED;


        static Grip of(String s) {
            if ("reverse".equalsIgnoreCase(s)) {
                return REVERSE;
            }
            if ("two_handed".equalsIgnoreCase(s) || "two-handed".equalsIgnoreCase(s)) {
                return TWO_HANDED;
            }
            return HAMMER;
        }
    }

    public static enum Category {
        VANILLA("Vanilla"),
        KNIVES("Knives"),
        SWORDS("Swords"),
        POLEARMS("Polearms"),
        AXES_HAMMERS("Axes & Hammers"),
        BOWS("Bows"),
        MODERN("Modern"),
        MAGIC("Magic"),
        IMPORTED("Imported");

        public final String displayName;

        private Category(String displayName) {
            this.displayName = displayName;
        }

        static Category of(String s) {
            for (Category c : Category.values()) {
                if (!c.name().equalsIgnoreCase(s)) continue;
                return c;
            }
            return IMPORTED;
        }
    }
}


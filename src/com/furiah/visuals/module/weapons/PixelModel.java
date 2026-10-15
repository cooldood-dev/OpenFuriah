/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.WeaponDef;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.awt.image.WritableRaster;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;

final class PixelModel {
    static final int BLADE = 0;
    static final int EDGE = 1;
    static final int METAL = 2;
    static final int HANDLE = 3;
    static final int ACCENT = 4;
    static final int ENERGY = 5;
    static final int PAINT = 6;
    static final int CHAIN = 7;
    static final String[] MATERIAL_NAMES = new String[]{"blade", "edge", "metal", "handle", "accent", "energy", "paint", "chain"};
    static final int MAX_FIXED = 16;
    static final int MATERIALS = MATERIAL_NAMES.length + 16;
    static final int SLOTS = 1 + MATERIALS * 5;
    static final int MAX_SIDE = 1024;
    static final long MAX_PIXELS = 0x100000L;
    private static final int MAX_FILE = 0x400000;
    float pixel = 0.03125f;
    final List<Layer> layers = new ArrayList<Layer>();
    final Fixed[] fixed = new Fixed[16];
    byte[] icon;
    byte[] icon16;
    Map<String, Float> stretch = Collections.emptyMap();
    float[] arcs;

    PixelModel() {
    }

    static int slot(int material, int shade) {
        return 1 + material * 5 + shade;
    }

    static int material(int slot) {
        return (slot - 1) / 5;
    }

    static int shade(int slot) {
        return (slot - 1) % 5;
    }

    static PixelModel read(WeaponDef def) throws IOException {
        JsonObject o;
        byte[] json = PixelModel.bytes(def, "pixel/pixel.json", 262144);
        if (json == null) {
            return null;
        }
        try {
            JsonElement e = new JsonParser().parse(new String(json, StandardCharsets.UTF_8));
            if (!e.isJsonObject()) {
                throw new IOException("pixel/pixel.json is not a JSON object");
            }
            o = e.getAsJsonObject();
        }
        catch (RuntimeException e) {
            throw new IOException("pixel/pixel.json is not valid JSON: " + e.getMessage());
        }
        PixelModel m = new PixelModel();
        m.pixel = (float)WeaponDef.num(o, "pixel", 0.03125);
        if (!(m.pixel > 1.0E-5f) || !(m.pixel < 10000.0f)) {
            throw new IOException("pixel/pixel.json: \"pixel\" must be between 0.00001 and 10000 model units");
        }
        int[] map = new int[256];
        Arrays.fill(map, -1);
        map[0] = 0;
        if (o.has("materials") && o.get("materials").isJsonObject()) {
            JsonObject mats = o.getAsJsonObject("materials");
            for (int mi = 0; mi < MATERIAL_NAMES.length; ++mi) {
                if (!mats.has(MATERIAL_NAMES[mi])) continue;
                PixelModel.mapRamp(map, mats.get(MATERIAL_NAMES[mi]), mi, MATERIAL_NAMES[mi]);
            }
            for (Map.Entry e : mats.entrySet()) {
                if (PixelModel.indexOf(MATERIAL_NAMES, (String)e.getKey()) >= 0) continue;
                throw new IOException("pixel/pixel.json: unknown material \"" + (String)e.getKey() + "\"");
            }
        }
        if (o.has("fixed") && o.get("fixed").isJsonArray()) {
            JsonArray fx = o.getAsJsonArray("fixed");
            if (fx.size() > 16) {
                throw new IOException("pixel/pixel.json: more than 16 fixed colors");
            }
            for (int i = 0; i < fx.size(); ++i) {
                if (!fx.get(i).isJsonObject()) continue;
                Iterator f = fx.get(i).getAsJsonObject();
                Fixed x = new Fixed();
                x.name = WeaponDef.str((JsonObject)f, "name", "fixed " + (i + 1));
                x.color = PixelModel.color(WeaponDef.str((JsonObject)f, "color", "#808080"));
                x.glow = f.has("glow") && f.get("glow").isJsonPrimitive() && f.get("glow").getAsBoolean();
                x.alpha = (float)Math.max(0.05, Math.min(1.0, WeaponDef.num((JsonObject)f, "alpha", 1.0)));
                if (f.has("shades")) {
                    JsonElement se = f.get("shades");
                    if (!se.isJsonArray() || se.getAsJsonArray().size() != 5) {
                        throw new IOException("pixel/pixel.json: the shades of \"" + x.name + "\" must be five colors (darkest first)");
                    }
                    x.shades = new int[5];
                    for (int s = 0; s < 5; ++s) {
                        x.shades[s] = PixelModel.color(se.getAsJsonArray().get(s).getAsString());
                    }
                }
                m.fixed[i] = x;
                if (!f.has("slots")) continue;
                PixelModel.mapRamp(map, f.get("slots"), MATERIAL_NAMES.length + i, x.name);
            }
        }
        if (!o.has("layers") || !o.get("layers").isJsonArray()) {
            throw new IOException("pixel/pixel.json has no \"layers\"");
        }
        long pixels = 0L;
        for (Object le : o.getAsJsonArray("layers")) {
            if (!le.isJsonObject()) continue;
            JsonObject lo = le.getAsJsonObject();
            Layer l = new Layer();
            l.part = WeaponDef.str(lo, "part", null);
            String sprite = WeaponDef.str(lo, "sprite", null);
            if (l.part == null || sprite == null) {
                throw new IOException("pixel/pixel.json: a layer needs a \"part\" and a \"sprite\"");
            }
            String plane = WeaponDef.str(lo, "plane", "front").toLowerCase(Locale.ROOT);
            l.plane = plane.equals("side") ? Plane.SIDE : (plane.equals("top") ? Plane.TOP : Plane.FRONT);
            float[] at = WeaponDef.floats(lo, "at", 3);
            if (at == null) {
                at = new float[3];
            }
            l.x = PixelModel.half(at[0], sprite);
            l.y = PixelModel.half(at[1], sprite);
            l.z = PixelModel.half(at[2], sprite);
            l.depth = (int)Math.max(1.0, Math.min(32.0, WeaponDef.num(lo, "depth", 1.0)));
            int[] dims = new int[2];
            int[] idx = PixelModel.indexed(def, "pixel/" + sprite, dims, true);
            l.w = dims[0];
            l.h = dims[1];
            if ((pixels += (long)l.w * (long)l.h) > 0x100000L) {
                throw new IOException("the pixel sprites are too big together");
            }
            l.slot = new byte[l.w * l.h];
            for (int i = 0; i < idx.length; ++i) {
                int s = map[idx[i] & 0xFF];
                if (s < 0) {
                    throw new IOException("pixel/" + sprite + ": palette slot " + idx[i] + " belongs to no material in pixel.json");
                }
                l.slot[i] = (byte)s;
            }
            String depthMap = WeaponDef.str(lo, "depthMap", null);
            if (depthMap != null) {
                int[] d = PixelModel.indexed(def, "pixel/" + depthMap, dims, false);
                if (dims[0] != l.w || dims[1] != l.h) {
                    throw new IOException("pixel/" + depthMap + " is not the size of " + sprite);
                }
                l.depths = new byte[d.length];
                for (int i = 0; i < d.length; ++i) {
                    l.depths[i] = (byte)Math.max(0, Math.min(32, d[i]));
                }
            }
            m.layers.add(l);
        }
        if (m.layers.isEmpty()) {
            throw new IOException("pixel/pixel.json has no layers");
        }
        if (o.has("stretch") && o.get("stretch").isJsonObject()) {
            HashMap<String, Float> st = new HashMap<String, Float>();
            for (Map.Entry e : o.getAsJsonObject("stretch").entrySet()) {
                if (!((JsonElement)e.getValue()).isJsonPrimitive() || !((JsonElement)e.getValue()).getAsJsonPrimitive().isNumber()) {
                    throw new IOException("pixel/pixel.json: the stretch of \"" + (String)e.getKey() + "\" is not a number");
                }
                float f = ((JsonElement)e.getValue()).getAsFloat();
                if (!(f > 0.001f) || !(f <= 100.0f)) {
                    throw new IOException("pixel/pixel.json: the stretch of \"" + (String)e.getKey() + "\" must be between 0.001 and 100");
                }
                st.put((String)e.getKey(), Float.valueOf(f));
            }
            m.stretch = st;
        }
        if (def.arcs != null && o.has("arcs") && o.get("arcs").isJsonObject()) {
            JsonObject ao = o.getAsJsonObject("arcs");
            float[] from = WeaponDef.floats(ao, "from", 3);
            float[] to = WeaponDef.floats(ao, "to", 3);
            if (from == null || to == null) {
                throw new IOException("pixel/pixel.json: \"arcs\" needs \"from\" and \"to\" (3 numbers each)");
            }
            m.arcs = new float[8];
            for (int i = 0; i < 3; ++i) {
                if (!(Math.abs(from[i]) <= 4096.0f) || !(Math.abs(to[i]) <= 4096.0f)) {
                    throw new IOException("pixel/pixel.json: the arcs' ends must be within 4096 pixels");
                }
                m.arcs[i] = from[i] * m.pixel;
                m.arcs[3 + i] = to[i] * m.pixel;
            }
            float width = (float)WeaponDef.num(ao, "width", def.arcs[6] / m.pixel);
            if (!(width >= 0.01f) || !(width <= 4.0f)) {
                throw new IOException("pixel/pixel.json: the arcs' width must be between 0.01 and 4 pixels");
            }
            m.arcs[6] = width * m.pixel;
            m.arcs[7] = def.arcs[7];
        }
        m.icon = PixelModel.icon(def, WeaponDef.str(o, "icon", null), 32, map);
        m.icon16 = PixelModel.icon(def, WeaponDef.str(o, "icon16", null), 16, map);
        return m;
    }

    private static float half(float v, String sprite) throws IOException {
        float h = v * 2.0f;
        if (Math.abs(h - (float)Math.round(h)) > 0.001f || Math.abs(v) > 4096.0f) {
            throw new IOException("pixel/pixel.json: " + sprite + " is placed off the half-pixel grid (" + v + ")");
        }
        return (float)Math.round(h) / 2.0f;
    }

    private static byte[] icon(WeaponDef def, String name, int size, int[] map) throws IOException {
        if (name == null) {
            return null;
        }
        int[] dims = new int[2];
        int[] idx = PixelModel.indexed(def, "pixel/" + name, dims, true);
        if (dims[0] != size || dims[1] != size) {
            throw new IOException("pixel/" + name + " must be " + size + " x " + size + " pixels");
        }
        byte[] out = new byte[idx.length];
        for (int i = 0; i < idx.length; ++i) {
            int s = map[idx[i] & 0xFF];
            out[i] = (byte)Math.max(0, s);
        }
        return out;
    }

    private static void mapRamp(int[] map, JsonElement e, int material, String what) throws IOException {
        if (e == null || !e.isJsonArray() || e.getAsJsonArray().size() == 0 || e.getAsJsonArray().size() > 5) {
            throw new IOException("pixel/pixel.json: \"" + what + "\" needs 1 to 5 slots (darkest first)");
        }
        JsonArray a = e.getAsJsonArray();
        for (int k = 0; k < a.size(); ++k) {
            int s = a.get(k).getAsInt();
            if (s < 1 || s > 255) {
                throw new IOException("pixel/pixel.json: slot " + s + " of \"" + what + "\" is not 1 to 255");
            }
            if (map[s] >= 0) {
                throw new IOException("pixel/pixel.json: slot " + s + " is in two materials");
            }
            int shade = a.size() == 1 ? 2 : Math.round((float)k * 4.0f / (float)(a.size() - 1));
            map[s] = PixelModel.slot(material, shade);
        }
    }

    private static int indexOf(String[] a, String s) {
        for (int i = 0; i < a.length; ++i) {
            if (!a[i].equals(s)) continue;
            return i;
        }
        return -1;
    }

    static int color(String hex) throws IOException {
        try {
            String h = hex.startsWith("#") ? hex.substring(1) : hex;
            return Integer.parseInt(h, 16) & 0xFFFFFF;
        }
        catch (NumberFormatException e) {
            throw new IOException("pixel/pixel.json: \"" + hex + "\" is not a color like #E8DCC0");
        }
    }

    static int[] indexed(WeaponDef def, String name, int[] dims, boolean palette) throws IOException {
        byte[] b = PixelModel.bytes(def, name, 0x400000);
        if (b == null) {
            throw new IOException(name + " is missing");
        }
        return PixelModel.indexed(b, name, dims, palette);
    }

    static int[] indexed(byte[] b, String name, int[] dims, boolean palette) throws IOException {
        BufferedImage img;
        if (b.length < 33 || (b[0] & 0xFF) != 137 || b[1] != 80 || b[2] != 78 || b[3] != 71 || b[12] != 73 || b[13] != 72) {
            throw new IOException(name + " is not a PNG image");
        }
        int w = (b[16] & 0xFF) << 24 | (b[17] & 0xFF) << 16 | (b[18] & 0xFF) << 8 | b[19] & 0xFF;
        int h = (b[20] & 0xFF) << 24 | (b[21] & 0xFF) << 16 | (b[22] & 0xFF) << 8 | b[23] & 0xFF;
        int type = b[25] & 0xFF;
        if (w <= 0 || h <= 0 || w > 1024 || h > 1024) {
            throw new IOException(name + " is " + w + " x " + h + " pixels (at most " + 1024 + " on a side)");
        }
        if (type != 3 && (palette || type != 0)) {
            throw new IOException(name + " must be a palette PNG (each pixel a palette slot), not " + (type == 0 ? "grey" : (type == 2 ? "RGB" : (type == 6 ? "RGBA" : "type " + type))));
        }
        try {
            img = ImageIO.read(new ByteArrayInputStream(b));
        }
        catch (IOException | RuntimeException e) {
            throw new IOException(name + " could not be read: " + e.getMessage());
        }
        if (img == null || img.getWidth() != w || img.getHeight() != h) {
            throw new IOException(name + " could not be read");
        }
        if (type == 3 && !(img.getColorModel() instanceof IndexColorModel)) {
            throw new IOException(name + " lost its palette while loading");
        }
        WritableRaster r = img.getRaster();
        int[] out = new int[w * h];
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                out[y * w + x] = r.getSample(x, y, 0);
            }
        }
        dims[0] = w;
        dims[1] = h;
        return out;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static byte[] bytes(WeaponDef def, String name, int max) throws IOException {
        InputStream in = def.open(name);
        if (in == null) {
            return null;
        }
        try {
            int n;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() <= max) continue;
                throw new IOException(name + " is too big");
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
        finally {
            in.close();
        }
    }

    static final class Fixed {
        String name;
        int color;
        boolean glow;
        float alpha = 1.0f;
        int[] shades;

        Fixed() {
        }
    }

    static final class Layer {
        String part;
        Plane plane;
        float x;
        float y;
        float z;
        int w;
        int h;
        int depth = 1;
        byte[] slot;
        byte[] depths;

        Layer() {
        }

        int slot(int c, int r) {
            return c < 0 || r < 0 || c >= this.w || r >= this.h ? 0 : this.slot[r * this.w + c] & 0xFF;
        }

        int depth(int c, int r) {
            int d = this.depths == null ? 0 : this.depths[r * this.w + c] & 0xFF;
            return d > 0 ? d : this.depth;
        }
    }

    static enum Plane {
        FRONT,
        SIDE,
        TOP;

    }
}


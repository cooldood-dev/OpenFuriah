/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.PixelMesh;
import com.furiah.visuals.module.weapons.PixelModel;
import com.furiah.visuals.module.weapons.WeaponDef;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class WeaponCheck {
    static final int MAX_TRIANGLES = 10000;

    private WeaponCheck() {
    }

    static Result check(WeaponDef def) {
        PixelModel m;
        Result r = new Result(def.id);
        HashMap<String, List<float[]>> hdTris = new HashMap<String, List<float[]>>();
        Set<String> hdParts = WeaponCheck.hdParts(def, r, def.pivots.keySet(), hdTris);
        try {
            m = PixelModel.read(def);
        }
        catch (IOException | RuntimeException e) {
            r.problems.add("Pixelated: " + e.getMessage());
            return r;
        }
        if (m == null) {
            r.problems.add("Pixelated: missing (no pixel/pixel.json)");
            return r;
        }
        r.hasPixel = true;
        long t0 = System.nanoTime();
        PixelMesh near = PixelMesh.build(m, false);
        PixelMesh far = PixelMesh.build(m, true);
        r.buildMs = (float)(System.nanoTime() - t0) / 1000000.0f;
        r.triangles = near.triangles;
        r.farTriangles = far.triangles;
        if (near.triangles > 10000) {
            r.problems.add("Pixelated: " + near.triangles + " triangles after merging (at most " + 10000 + ")");
        }
        LinkedHashSet<String> pxParts = new LinkedHashSet<String>();
        for (PixelModel.Layer l : m.layers) {
            pxParts.add(l.part);
            if (hdParts.isEmpty() || hdParts.contains(l.part)) continue;
            r.problems.add("Pixelated: part \"" + l.part + "\" is not one of the HD model's " + hdParts);
        }
        for (String moving : def.pivots.keySet()) {
            if (pxParts.contains(moving)) continue;
            r.problems.add("Pixelated: the moving part \"" + moving + "\" has no pixels");
        }
        for (String stretched : m.stretch.keySet()) {
            if (def.pivots.containsKey(stretched) && pxParts.contains(stretched)) continue;
            r.problems.add("Pixelated: \"stretch\" names \"" + stretched + "\", which is not a moving part with pixels");
        }
        float px = m.pixel;
        float len = near.max[1] - near.min[1];
        float hdLen = def.length();
        if (Math.abs(len - hdLen) > hdLen * 0.03f) {
            r.problems.add(String.format(Locale.ROOT, "Pixelated: %.1f pixels long, the HD model %.1f (%.1f%%; at most 3%%)", Float.valueOf(len / px), Float.valueOf(hdLen / px), Float.valueOf((len - hdLen) / hdLen * 100.0f)));
        }
        LinkedHashSet<String> handles = new LinkedHashSet<String>();
        for (Map.Entry<String, WeaponDef.Role> entry : def.parts.entrySet()) {
            if (entry.getValue() != WeaponDef.Role.HANDLE) continue;
            handles.add(entry.getKey());
        }
        WeaponCheck.checkGrip(r, m, "right", def.right, handles, px);
        if (def.left != null && !def.isBow()) {
            WeaponCheck.checkGrip(r, m, "left", def.left, handles, px);
        }
        for (Map.Entry<String, Object> entry : def.pivots.entrySet()) {
            float hdD;
            float[] o = ((WeaponDef.Pivot)entry.getValue()).origin;
            float d = WeaponCheck.nearest(m, entry.getKey(), o[0] / px, o[1] / px, o[2] / px);
            if (!(d > 1.0f) || !(d < Float.MAX_VALUE) || !(Math.abs(d - (hdD = WeaponCheck.hdDistance((List)hdTris.get(entry.getKey()), o) / px)) > 1.0f)) continue;
            r.problems.add(String.format(Locale.ROOT, "Pixelated: the pivot of \"%s\" is %.1f pixels from its pixels (HD %.1f)", entry.getKey(), Float.valueOf(d), Float.valueOf(hdD)));
        }
        if (m.icon == null) {
            r.problems.add("Pixelated: no 32 x 32 icon");
        }
        if (m.icon16 == null) {
            r.problems.add("Pixelated: no 16 x 16 icon");
        }
        return r;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static Set<String> hdParts(WeaponDef def, Result r, Set<String> wanted, Map<String, List<float[]>> tris) {
        LinkedHashSet<String> parts = new LinkedHashSet<String>();
        if (def.isVanilla()) {
            return parts;
        }
        try {
            InputStream in = def.open("model.obj");
            if (in == null) {
                r.problems.add("HD: model.obj is missing");
                return parts;
            }
            try {
                String line;
                BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                ArrayList<float[]> verts = new ArrayList<float[]>();
                List<float[]> into = null;
                while ((line = br.readLine()) != null) {
                    int i;
                    String[] t;
                    if (line.startsWith("g ") || line.startsWith("o ")) {
                        String g = line.substring(2).trim();
                        parts.add(g);
                        into = null;
                        if (!wanted.contains(g) || (into = tris.get(g)) != null) continue;
                        into = new ArrayList<float[]>();
                        tris.put(g, into);
                        continue;
                    }
                    if (line.startsWith("v ")) {
                        t = line.trim().split("\\s+");
                        if (t.length < 4) continue;
                        verts.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
                        continue;
                    }
                    if (into == null || !line.startsWith("f ")) continue;
                    t = line.trim().split("\\s+");
                    int[] idx = new int[t.length - 1];
                    for (i = 1; i < t.length; ++i) {
                        int k = Integer.parseInt(t[i].split("/")[0]);
                        idx[i - 1] = k < 0 ? verts.size() + k : k - 1;
                    }
                    i = 1;
                    while (i + 1 < idx.length) {
                        float[] a = (float[])verts.get(idx[0]);
                        float[] b = (float[])verts.get(idx[i]);
                        float[] c = (float[])verts.get(idx[i + 1]);
                        into.add(new float[]{a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2]});
                        ++i;
                    }
                }
            }
            catch (RuntimeException e) {
                r.problems.add("HD: model.obj can't be read (" + e.getMessage() + ")");
            }
            finally {
                in.close();
            }
            for (String lod : new String[]{"model_lod1.obj", "model_lod2.obj"}) {
                InputStream l = def.open(lod);
                if (l == null) {
                    r.problems.add("HD: " + lod + " is missing");
                    continue;
                }
                l.close();
            }
            for (String kind : new String[]{"albedo", "material", "normal"}) {
                InputStream t;
                String name = def.texture(kind);
                InputStream inputStream = t = name == null ? null : def.open(name);
                if (t == null) {
                    r.problems.add("HD: its " + kind + " map is missing");
                    continue;
                }
                t.close();
            }
        }
        catch (IOException e) {
            r.problems.add("HD: " + e.getMessage());
        }
        for (String part : def.parts.keySet()) {
            if (parts.contains(part)) continue;
            r.problems.add("HD: weapon.json names a part \"" + part + "\" the model doesn't have");
        }
        return parts;
    }

    private static void checkGrip(Result r, PixelModel m, String which, WeaponDef.GripPoint g, Set<String> handles, float px) {
        float[] p = new float[]{g.x / px, g.y / px, g.z / px};
        int a = Math.abs(g.ax) > Math.abs(g.ay) && Math.abs(g.ax) > Math.abs(g.az) ? 0 : (Math.abs(g.az) > Math.abs(g.ay) ? 2 : 1);
        int u = (a + 1) % 3;
        int w = (a + 2) % 3;
        float reach = 2.5f;
        float u0 = Float.MAX_VALUE;
        float u1 = -3.4028235E38f;
        float w0 = Float.MAX_VALUE;
        float w1 = -3.4028235E38f;
        for (PixelModel.Layer l : m.layers) {
            if (!handles.contains(l.part)) continue;
            for (int row = 0; row < l.h; ++row) {
                for (int c = 0; c < l.w; ++c) {
                    float[] b;
                    if (l.slot(c, row) == 0 || p[a] < (b = WeaponCheck.box(l, c, row))[a] || p[a] > b[3 + a] || (b[u] + b[3 + u]) / 2.0f - p[u] > reach || p[u] - (b[u] + b[3 + u]) / 2.0f > reach || (b[w] + b[3 + w]) / 2.0f - p[w] > reach || p[w] - (b[w] + b[3 + w]) / 2.0f > reach) continue;
                    u0 = Math.min(u0, b[u]);
                    u1 = Math.max(u1, b[3 + u]);
                    w0 = Math.min(w0, b[w]);
                    w1 = Math.max(w1, b[3 + w]);
                }
            }
        }
        if (u0 > u1) {
            r.problems.add("Pixelated: no handle pixels at the " + which + " grip");
            return;
        }
        float du = (u0 + u1) / 2.0f - p[u];
        float dw = (w0 + w1) / 2.0f - p[w];
        if (Math.abs(du) > 1.0f || Math.abs(dw) > 1.0f) {
            r.problems.add(String.format(Locale.ROOT, "Pixelated: the %s grip is %.1f, %.1f pixels off the handle's middle", which, Float.valueOf(du), Float.valueOf(dw)));
        }
    }

    private static float hdDistance(List<float[]> tris, float[] p) {
        float best = Float.MAX_VALUE;
        if (tris == null) {
            return best;
        }
        for (float[] t : tris) {
            best = Math.min(best, WeaponCheck.pointTriangle(p, t));
        }
        return best;
    }

    private static float pointTriangle(float[] p, float[] t) {
        float w;
        float v;
        float abx = t[3] - t[0];
        float aby = t[4] - t[1];
        float abz = t[5] - t[2];
        float acx = t[6] - t[0];
        float acy = t[7] - t[1];
        float acz = t[8] - t[2];
        float d1 = abx * (p[0] - t[0]) + aby * (p[1] - t[1]) + abz * (p[2] - t[2]);
        float d2 = acx * (p[0] - t[0]) + acy * (p[1] - t[1]) + acz * (p[2] - t[2]);
        float d3 = abx * (p[0] - t[3]) + aby * (p[1] - t[4]) + abz * (p[2] - t[5]);
        float d4 = acx * (p[0] - t[3]) + acy * (p[1] - t[4]) + acz * (p[2] - t[5]);
        float d5 = abx * (p[0] - t[6]) + aby * (p[1] - t[7]) + abz * (p[2] - t[8]);
        float d6 = acx * (p[0] - t[6]) + acy * (p[1] - t[7]) + acz * (p[2] - t[8]);
        float vc = d1 * d4 - d3 * d2;
        float vb = d5 * d2 - d1 * d6;
        float va = d3 * d6 - d5 * d4;
        if (d1 <= 0.0f && d2 <= 0.0f) {
            v = 0.0f;
            w = 0.0f;
        } else if (d3 >= 0.0f && d4 <= d3) {
            v = 1.0f;
            w = 0.0f;
        } else if (vc <= 0.0f && d1 >= 0.0f && d3 <= 0.0f) {
            v = d1 / (d1 - d3);
            w = 0.0f;
        } else if (d6 >= 0.0f && d5 <= d6) {
            v = 0.0f;
            w = 1.0f;
        } else if (vb <= 0.0f && d2 >= 0.0f && d6 <= 0.0f) {
            v = 0.0f;
            w = d2 / (d2 - d6);
        } else if (va <= 0.0f && d4 - d3 >= 0.0f && d5 - d6 >= 0.0f) {
            w = (d4 - d3) / (d4 - d3 + (d5 - d6));
            v = 1.0f - w;
        } else {
            float den = 1.0f / (va + vb + vc);
            v = vb * den;
            w = vc * den;
        }
        float qx = t[0] + abx * v + acx * w - p[0];
        float qy = t[1] + aby * v + acy * w - p[1];
        float qz = t[2] + abz * v + acz * w - p[2];
        return (float)Math.sqrt(qx * qx + qy * qy + qz * qz);
    }

    private static float nearest(PixelModel m, String part, float x, float y, float z) {
        float best = Float.MAX_VALUE;
        for (PixelModel.Layer l : m.layers) {
            if (!l.part.equals(part)) continue;
            for (int row = 0; row < l.h; ++row) {
                for (int c = 0; c < l.w; ++c) {
                    if (l.slot(c, row) == 0) continue;
                    float[] b = WeaponCheck.box(l, c, row);
                    float dx = Math.max(0.0f, Math.max(b[0] - x, x - b[3]));
                    float dy = Math.max(0.0f, Math.max(b[1] - y, y - b[4]));
                    float dz = Math.max(0.0f, Math.max(b[2] - z, z - b[5]));
                    best = Math.min(best, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
                }
            }
        }
        return best;
    }

    private static float[] box(PixelModel.Layer l, int c, int r) {
        int d = l.depth(c, r);
        switch (l.plane) {
            case FRONT: {
                return new float[]{l.x + (float)c, l.y - (float)r - 1.0f, l.z - (float)d / 2.0f, l.x + (float)c + 1.0f, l.y - (float)r, l.z + (float)d / 2.0f};
            }
            case SIDE: {
                return new float[]{l.x - (float)d / 2.0f, l.y - (float)r - 1.0f, l.z + (float)c, l.x + (float)d / 2.0f, l.y - (float)r, l.z + (float)c + 1.0f};
            }
        }
        return new float[]{l.x + (float)c, l.y - (float)d / 2.0f, l.z + (float)r, l.x + (float)c + 1.0f, l.y + (float)d / 2.0f, l.z + (float)r + 1.0f};
    }

    static final class Result {
        final String id;
        final List<String> problems = new ArrayList<String>();
        int triangles;
        int farTriangles;
        float buildMs;
        boolean hasPixel;

        Result(String id) {
            this.id = id;
        }
    }
}


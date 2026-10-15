/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.image.ImageLoader;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.ObjModel;
import com.furiah.visuals.module.weapons.PixelImport;
import com.furiah.visuals.module.weapons.WeaponLibrary;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.setting.Displayable;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.awt.Desktop;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.image.RenderedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;

final class WeaponImport {
    private static volatile boolean picking;
    static volatile String lastId;
    private static volatile boolean reloading;

    private WeaponImport() {
    }

    static boolean isPicking() {
        return picking;
    }

    static boolean isReloading() {
        return reloading;
    }

    static void reload(WeaponsModule module) {
        WeaponImport.reload(module, false);
    }

    static void reload(final WeaponsModule module, final boolean quiet) {
        if (reloading) {
            return;
        }
        reloading = true;
        Thread t = new Thread(new Runnable(){

            @Override
            public void run() {
                Map<String, String> problems;
                try {
                    problems = PixelImport.refreshAll(module.library.importFolder(), module.autoPixelate.get(), new ArrayList<String>());
                }
                finally {
                    reloading = false;
                }
                Minecraft.func_71410_x().func_152344_a(new Runnable(){

                    @Override
                    public void run() {
                        module.library.reloadImported();
                        if (quiet && problems.isEmpty()) {
                            return;
                        }
                        int n = module.library.imported().size();
                        StringBuilder m = new StringBuilder(quiet ? "" : "Reloaded the weapons folder: " + n + (n == 1 ? " imported weapon." : " imported weapons."));
                        WeaponImport.sayProblems(module, m, problems);
                    }
                });
            }
        }, "Furiah's Visuals weapon reload");
        t.setDaemon(true);
        t.start();
    }

    private static void sayProblems(WeaponsModule module, StringBuilder m, Map<String, String> problems) {
        for (Map.Entry<String, String> e : problems.entrySet()) {
            m.append(m.length() == 0 ? "" : " ").append('\"').append(e.getKey()).append("\": ").append(e.getValue()).append('.');
        }
        module.sayImport(m.toString(), !problems.isEmpty());
    }

    static void pixelateMissing(final WeaponsModule module) {
        if (reloading) {
            return;
        }
        reloading = true;
        Thread t = new Thread(new Runnable(){

            @Override
            public void run() {
                Map<String, String> problems;
                ArrayList<String> made = new ArrayList<String>();
                try {
                    problems = PixelImport.refreshAll(module.library.importFolder(), true, made);
                }
                finally {
                    reloading = false;
                }
                if (made.isEmpty() && problems.isEmpty()) {
                    return;
                }
                Minecraft.func_71410_x().func_152344_a(new Runnable(){

                    @Override
                    public void run() {
                        module.library.reloadImported();
                        if (!problems.isEmpty()) {
                            WeaponImport.sayProblems(module, new StringBuilder(), problems);
                        }
                    }
                });
            }
        }, "Furiah's Visuals weapon pixelate");
        t.setDaemon(true);
        t.start();
    }

    static void pick(final WeaponsModule module) {
        if (picking) {
            return;
        }
        if (Minecraft.field_142025_a || GraphicsEnvironment.isHeadless()) {
            WeaponImport.openFolder(module);
            module.sayImport("The file picker cannot open next to the game here: make a folder for your weapon in the one that just opened (model.obj, its texture and a weapon.json: see the README), then press Reload.", false);
            return;
        }
        picking = true;
        Thread t = new Thread(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                Frame owner = null;
                try {
                    owner = new Frame();
                    owner.setUndecorated(true);
                    owner.setAlwaysOnTop(true);
                    owner.setSize(1, 1);
                    owner.setLocationRelativeTo(null);
                    owner.setVisible(true);
                    FileDialog dialog = new FileDialog(owner, "Import a weapon (OBJ, Blockbench, item model or MagicaVoxel; an item model's textures too)", 0);
                    dialog.setMultipleMode(true);
                    dialog.setFilenameFilter((dir, name) -> WeaponImport.kind(name) != null || name.toLowerCase(Locale.ROOT).endsWith(".png"));
                    if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
                        dialog.setFile("*.obj;*.bbmodel;*.json;*.vox;*.png");
                    }
                    dialog.setVisible(true);
                    File[] files = dialog.getFiles();
                    dialog.dispose();
                    if (files != null && files.length > 0) {
                        WeaponImport.importFiles(module, files);
                    }
                }
                catch (Throwable e) {
                    FuriahsVisuals.LOG.warn("Weapons: the file picker failed, opening the folder instead", e);
                    WeaponImport.openFolder(module);
                    module.sayImport("The file picker could not open: make a folder for your weapon in the one that just opened (see the README), then press Reload.", true);
                }
                finally {
                    if (owner != null) {
                        owner.dispose();
                    }
                    picking = false;
                }
            }
        }, "Furiah's Visuals weapon import");
        t.setDaemon(true);
        t.start();
    }

    static String kind(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        for (String k : new String[]{"obj", "bbmodel", "json", "vox"}) {
            if (!n.endsWith("." + k)) continue;
            return k;
        }
        return null;
    }

    static void importFiles(WeaponsModule module, File[] files) {
        File model = null;
        ArrayList<File> images = new ArrayList<File>();
        for (File f : files) {
            String k = WeaponImport.kind(f.getName());
            if (k == null) {
                if (!f.getName().toLowerCase(Locale.ROOT).endsWith(".png")) continue;
                images.add(f);
                continue;
            }
            if (model != null && (!"json".equals(WeaponImport.kind(model.getName())) || "json".equals(k))) continue;
            model = f;
        }
        if (model == null) {
            module.sayImport("Pick a model: an OBJ (.obj), a Blockbench model (.bbmodel), an item model (.json, with its textures) or a MagicaVoxel model (.vox).", true);
            return;
        }
        if ("obj".equals(WeaponImport.kind(model.getName()))) {
            WeaponImport.importFile(module, model);
        } else {
            WeaponImport.importPixel(module, model, images);
        }
    }

    static void importPixel(final WeaponsModule module, File source, List<File> images) {
        String id;
        PixelImport.Grid grid;
        String file = source.getName();
        String k = WeaponImport.kind(file);
        ArrayList<String> notes = new ArrayList<String>();
        LinkedHashMap<String, byte[]> picked = new LinkedHashMap<String, byte[]>();
        try {
            byte[] bytes = WeaponImport.read(source, 0x1000000L);
            for (File img : images) {
                picked.put(img.getName(), WeaponImport.read(img, 0x400000L));
            }
            grid = "vox".equals(k) ? PixelImport.readVox(bytes, notes) : ("bbmodel".equals(k) ? PixelImport.readBlockbench(bytes, picked, notes) : PixelImport.readItemModel(bytes, picked, notes));
        }
        catch (PixelImport.ImportException e) {
            module.sayImport("\"" + file + "\": " + e.getMessage() + ".", true);
            return;
        }
        catch (IOException e) {
            module.sayImport("\"" + file + "\" can't be read (" + e.getMessage() + ").", true);
            return;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Weapons: {} could not be imported", new Object[]{source, e});
            module.sayImport("\"" + file + "\" can't be read: it may be broken, or from a newer version of its program.", true);
            return;
        }
        String name = WeaponImport.displayName(file);
        File dir = WeaponImport.freeFolder(module.library.importFolder(), WeaponImport.folderName(name));
        int voxels = grid.count();
        try {
            Files.createDirectories(dir.toPath(), new FileAttribute[0]);
            String kept = "pixel." + k;
            Files.copy(source.toPath(), new File(dir, kept).toPath(), StandardCopyOption.REPLACE_EXISTING);
            for (Map.Entry e : picked.entrySet()) {
                Files.write(new File(dir, WeaponImport.folderName(((String)e.getKey()).replaceAll("(?i)\\.png$", "")) + ".png").toPath(), (byte[])e.getValue(), new OpenOption[0]);
            }
            float[] bounds = PixelImport.write(grid, dir, grid.unit, 80, PixelImport.signature(new File(dir, kept)));
            JsonObject o = WeaponImport.newPixelJson(name, file, grid, bounds);
            WeaponImport.write(new File(dir, "weapon.json"), o);
        }
        catch (PixelImport.ImportException e) {
            module.sayImport("\"" + file + "\": " + e.getMessage() + ".", true);
            return;
        }
        catch (IOException | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Weapons: could not import {}", new Object[]{source, e});
            module.sayImport("Could not make \"" + file + "\" into a weapon (" + e.getMessage() + ").", true);
            return;
        }
        lastId = id = WeaponLibrary.importId(dir);
        final String shown = name;
        final String count = String.format(Locale.ROOT, "%,d", voxels);
        final String extra = notes.isEmpty() ? "" : " Note: " + String.join((CharSequence)"; ", notes) + ".";
        Minecraft.func_71410_x().func_152344_a(new Runnable(){

            @Override
            public void run() {
                module.library.reloadImported();
                module.select(id);
                module.sayImport("Imported \"" + shown + "\" (" + count + " voxels, a pixel weapon). Set its grip under Grip Setup, then Save." + extra, false);
            }
        });
    }

    static byte[] read(File f, long max) throws IOException {
        long n = f.length();
        if (n > max) {
            throw new IOException("it is bigger than " + max / 0x100000L + " MB");
        }
        return Files.readAllBytes(f.toPath());
    }

    static JsonObject newPixelJson(String name, String file, PixelImport.Grid grid, float[] bounds) {
        JsonObject o = new JsonObject();
        o.addProperty("name", name);
        o.addProperty("category", "imported");
        o.addProperty("description", "Imported from " + file);
        float[] line = PixelImport.handleLine(grid);
        int axis = Math.abs(line[5]) > 0.9f ? 2 : (Math.abs(line[3]) > 0.9f ? 0 : 1);
        boolean diagonal = Math.abs(line[3 + axis]) < 0.9f;
        int a1 = (axis + 1) % 3;
        int a2 = (axis + 2) % 3;
        int edge = diagonal ? 0 : (bounds[3 + a1] - bounds[a1] >= bounds[3 + a2] - bounds[a2] ? a1 : a2);
        int third = 3 - axis - edge;
        float roll = diagonal ? (float)Math.toDegrees(Math.atan2(line[3], line[4])) : (line[3 + axis] < 0.0f ? 180.0f : 0.0f);
        float[] size = new float[3];
        float[] mid = new float[3];
        for (int k = 0; k < 3; ++k) {
            size[k] = Math.max(1.0E-4f, bounds[3 + k] - bounds[k]);
            mid[k] = (bounds[3 + k] + bounds[k]) / 2.0f;
        }
        float along = (float)Math.round(Math.max(0.0f, Math.min(1.0f, (line[axis] - bounds[axis]) / size[axis])) * 100.0f) / 100.0f;
        float side = (float)Math.round(Math.max(-1.0f, Math.min(1.0f, (line[edge] - mid[edge]) / (size[edge] / 2.0f))) * 100.0f) / 100.0f;
        float depth = (float)Math.round(Math.max(-1.0f, Math.min(1.0f, (line[third] - mid[third]) / (size[third] / 2.0f))) * 100.0f) / 100.0f;
        JsonObject g = new JsonObject();
        g.add("min", (JsonElement)WeaponImport.array(bounds[0], bounds[1], bounds[2]));
        g.add("max", (JsonElement)WeaponImport.array(bounds[3], bounds[4], bounds[5]));
        g.addProperty("axis", (Number)axis);
        g.addProperty("edgeAxis", (Number)edge);
        g.addProperty("along", (Number)Float.valueOf(along));
        g.add("offset", (JsonElement)WeaponImport.array(side, depth));
        g.add("turn", (JsonElement)WeaponImport.array(0.0f, 0.0f, Math.round(roll)));
        g.addProperty("size", (Number)((double)Math.round((double)(bounds[3 + axis] - bounds[axis]) * 1000.0) / 1000.0));
        g.addProperty("hands", (Number)1);
        g.addProperty("set", AnimSet.SWORD.name().toLowerCase(Locale.ROOT));
        g.addProperty("pixel", Boolean.valueOf(true));
        o.add("import", (JsonElement)g);
        JsonObject parts = new JsonObject();
        JsonObject pivots = new JsonObject();
        for (String p : grid.parts) {
            parts.addProperty(p, "blade".equals(p) ? "blade" : ("guard".equals(p) ? "metal" : ("handle".equals(p) ? "handle" : ("accent".equals(p) ? "accent" : ("energy".equals(p) ? "energy" : "fixed")))));
            float[] pv = grid.pivots.get(p);
            if (pv == null) continue;
            JsonObject po = new JsonObject();
            po.add("origin", (JsonElement)WeaponImport.array(pv[0] * grid.unit, pv[1] * grid.unit, pv[2] * grid.unit));
            po.add("axis", (JsonElement)WeaponImport.array(0.0f, 0.0f, 1.0f));
            pivots.add(p, (JsonElement)po);
        }
        o.add("parts", (JsonElement)parts);
        if (!pivots.entrySet().isEmpty()) {
            o.add("pivots", (JsonElement)pivots);
        }
        WeaponImport.applyGrip(o);
        return o;
    }

    static void importFile(final WeaponsModule module, File obj) {
        String id;
        ObjModel model;
        String file = obj.getName();
        if (!file.toLowerCase(Locale.ROOT).endsWith(".obj")) {
            module.sayImport("\"" + file + "\" is not an OBJ model: export your model as Wavefront OBJ (.obj) and import that.", true);
            return;
        }
        try (FileInputStream in = new FileInputStream(obj);){
            model = ObjModel.read(in, 150000);
        }
        catch (IOException e) {
            String m = e.getMessage() != null && e.getMessage().contains("triangles") ? "\"" + file + "\" has more than " + String.format(Locale.ROOT, "%,d", 150000) + " triangles: make it lighter (for example Blender's Decimate) and import it again." : "\"" + file + "\" can't be read (" + e.getMessage() + ").";
            module.sayImport(m, true);
            return;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.warn("Weapons: {} is not a valid OBJ model", new Object[]{obj, e});
            module.sayImport("\"" + file + "\" is not a valid OBJ model (it has lines that can't be read): export it again from your 3D program as Wavefront OBJ.", true);
            return;
        }
        if (model.triangles() == 0) {
            module.sayImport("\"" + file + "\" has no faces: a weapon model needs at least one polygon.", true);
            return;
        }
        File texture = WeaponImport.findTexture(obj);
        ImageLoader.Image image = null;
        if (texture != null) {
            try {
                image = ImageLoader.load(texture, 4096, false);
            }
            catch (ImageLoader.LoadException e) {
                module.sayImport("Its texture \"" + texture.getName() + "\": " + e.getMessage(), true);
                return;
            }
        }
        String name = WeaponImport.displayName(file);
        File dir = WeaponImport.freeFolder(module.library.importFolder(), WeaponImport.folderName(name));
        String textureName = null;
        try {
            Files.createDirectories(dir.toPath(), new FileAttribute[0]);
            Files.copy(obj.toPath(), new File(dir, "model.obj").toPath(), StandardCopyOption.REPLACE_EXISTING);
            if (image != null) {
                if (image.format == ImageLoader.Format.PNG || image.format == ImageLoader.Format.JPEG) {
                    textureName = image.format == ImageLoader.Format.PNG ? "albedo.png" : "albedo.jpg";
                    Files.copy(texture.toPath(), new File(dir, textureName).toPath(), StandardCopyOption.REPLACE_EXISTING);
                } else {
                    textureName = "albedo.png";
                    ImageIO.write((RenderedImage)image.toBufferedImage(), "png", new File(dir, textureName));
                }
            }
            JsonObject o = WeaponImport.newJson(name, file, model, textureName);
            WeaponImport.write(new File(dir, "weapon.json"), o);
        }
        catch (IOException | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Weapons: could not import {}", new Object[]{obj, e});
            module.sayImport("Could not copy \"" + file + "\" into the weapons folder (" + e.getMessage() + ").", true);
            return;
        }
        String pixelNote = "";
        if (module.autoPixelate.get()) {
            try {
                PixelImport.pixelateObj(dir);
            }
            catch (PixelImport.ImportException | IOException | RuntimeException e) {
                pixelNote = " Its Pixelated version couldn't be made (" + e.getMessage() + "): it stays HD.";
            }
        }
        lastId = id = WeaponLibrary.importId(dir);
        final String shown = name;
        final String tris = String.format(Locale.ROOT, "%,d", model.triangles());
        final String note = pixelNote;
        final boolean textured = textureName != null;
        Minecraft.func_71410_x().func_152344_a(new Runnable(){

            @Override
            public void run() {
                module.library.reloadImported();
                module.select(id);
                module.sayImport("Imported \"" + shown + "\" (" + tris + " triangles" + (textured ? "" : ", no texture found: plain grey") + "). Set its grip under Grip Setup, then Save." + note, false);
            }
        });
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static File findTexture(File obj) {
        String[] stringArray;
        File folder = obj.getAbsoluteFile().getParentFile();
        try {
            stringArray = null;
            try (BufferedReader r = new BufferedReader(new InputStreamReader((InputStream)new FileInputStream(obj), StandardCharsets.UTF_8));){
                String line;
                while ((line = r.readLine()) != null) {
                    File mtl;
                    File t;
                    if (!(line = line.trim()).startsWith("mtllib ") || (t = WeaponImport.mapKd(mtl = new File(folder, line.substring(7).trim()))) == null) continue;
                    File file = t;
                    return file;
                }
            }
            catch (Throwable object) {
                stringArray = object;
                throw object;
            }
        }
        catch (IOException | RuntimeException r) {
            // empty catch block
        }
        String base = obj.getName().substring(0, obj.getName().length() - 4);
        stringArray = new String[]{".png", ".jpg", ".jpeg", ".PNG", ".JPG", ".JPEG"};
        int n = stringArray.length;
        int n2 = 0;
        while (n2 < n) {
            String ext = stringArray[n2];
            File f = new File(folder, base + ext);
            if (f.isFile()) {
                return f;
            }
            ++n2;
        }
        return null;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static File mapKd(File mtl) {
        if (!mtl.isFile()) {
            return null;
        }
        try (BufferedReader r = new BufferedReader(new InputStreamReader((InputStream)new FileInputStream(mtl), StandardCharsets.UTF_8));){
            String line;
            do {
                if ((line = r.readLine()) == null) return null;
            } while (!(line = line.trim()).startsWith("map_Kd "));
            String rest = line.substring(7).trim();
            while (rest.startsWith("-")) {
                String[] t = rest.split("\\s+", 3);
                rest = t.length > 2 ? t[2] : "";
            }
            File f = new File(rest);
            if (!f.isAbsolute()) {
                f = new File(mtl.getAbsoluteFile().getParentFile(), rest.replace('\\', File.separatorChar));
            }
            File file = f.isFile() ? f : null;
            return file;
        }
        catch (IOException | RuntimeException exception) {
            // empty catch block
        }
        return null;
    }

    static String displayName(String file) {
        int dot = file.lastIndexOf(46);
        String base = (dot > 0 ? file.substring(0, dot) : file).replace('_', ' ').replace('-', ' ').trim();
        StringBuilder sb = new StringBuilder();
        for (String w : base.split("\\s+")) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return sb.length() == 0 ? "Imported Weapon" : sb.toString();
    }

    static String folderName(String name) {
        String s = name.replaceAll("[^\\p{L}\\p{N} _-]", "").trim();
        return s.isEmpty() ? "weapon" : s;
    }

    static File freeFolder(File parent, String name) {
        File dir = new File(parent, name);
        int i = 2;
        while (dir.exists()) {
            dir = new File(parent, name + " " + i);
            ++i;
        }
        return dir;
    }

    static JsonObject newJson(String name, String file, ObjModel model, String texture) {
        JsonObject o = new JsonObject();
        o.addProperty("name", name);
        o.addProperty("category", "imported");
        o.addProperty("description", "Imported from " + file);
        if (texture != null) {
            JsonObject t = new JsonObject();
            t.addProperty("albedo", texture);
            o.add("textures", (JsonElement)t);
        }
        int axis = 0;
        for (int k = 1; k < 3; ++k) {
            if (!(model.max[k] - model.min[k] > model.max[axis] - model.min[axis])) continue;
            axis = k;
        }
        int a1 = (axis + 1) % 3;
        int a2 = (axis + 2) % 3;
        int edge = model.max[a1] - model.min[a1] >= model.max[a2] - model.min[a2] ? a1 : a2;
        JsonObject g = new JsonObject();
        g.add("min", (JsonElement)WeaponImport.array(model.min[0], model.min[1], model.min[2]));
        g.add("max", (JsonElement)WeaponImport.array(model.max[0], model.max[1], model.max[2]));
        g.addProperty("axis", (Number)axis);
        g.addProperty("edgeAxis", (Number)edge);
        g.addProperty("along", (Number)0.12);
        g.add("offset", (JsonElement)WeaponImport.array(0.0f, 0.0f));
        g.add("turn", (JsonElement)WeaponImport.array(0.0f, 0.0f, 0.0f));
        g.addProperty("size", (Number)1.0);
        g.addProperty("hands", (Number)1);
        g.addProperty("set", AnimSet.SWORD.name().toLowerCase(Locale.ROOT));
        o.add("import", (JsonElement)g);
        WeaponImport.applyGrip(o);
        return o;
    }

    static void applyGrip(JsonObject o) {
        int a1;
        JsonObject g = o.getAsJsonObject("import");
        float[] min = WeaponImport.floats(g, "min", 3);
        float[] max = WeaponImport.floats(g, "max", 3);
        float[] off = WeaponImport.floats(g, "offset", 2);
        float[] turn = WeaponImport.floats(g, "turn", 3);
        int axis = Math.max(0, Math.min(2, g.get("axis").getAsInt()));
        float along = g.get("along").getAsFloat();
        float size = Math.max(0.05f, g.get("size").getAsFloat());
        boolean two = g.get("hands").getAsInt() >= 2;
        AnimSet set = AnimSet.of(g.get("set").getAsString());
        int n = a1 = g.has("edgeAxis") ? g.get("edgeAxis").getAsInt() : (axis + 1) % 3;
        if (a1 == axis || a1 < 0 || a1 > 2) {
            a1 = (axis + 1) % 3;
        }
        int a2 = 3 - axis - a1;
        float length = Math.max(1.0E-4f, max[axis] - min[axis]);
        float[] pos = new float[3];
        pos[axis] = min[axis] + length * along;
        pos[a1] = (min[a1] + max[a1]) / 2.0f + off[0] * (max[a1] - min[a1]) / 2.0f;
        pos[a2] = (min[a2] + max[a2]) / 2.0f + off[1] * (max[a2] - min[a2]) / 2.0f;
        float[] up = new float[3];
        float[] side = new float[3];
        float[] out = new float[3];
        up[axis] = 1.0f;
        side[a1] = 1.0f;
        Mat4.cross(side, up, out);
        Mat4 back = new Mat4().rotate(-turn[0], 1.0f, 0.0f, 0.0f).rotate(-turn[1], 0.0f, 1.0f, 0.0f).rotate(-turn[2], 0.0f, 0.0f, 1.0f);
        float[] u = new float[3];
        float[] e = new float[3];
        back.direction(0.0f, 1.0f, 0.0f, u);
        back.direction(1.0f, 0.0f, 0.0f, e);
        float[] gripAxis = WeaponImport.combine(side, up, out, u);
        float[] gripEdge = WeaponImport.combine(side, up, out, e);
        float scale = size * (two ? 1.5f : 1.0f) / length;
        JsonObject grips = new JsonObject();
        grips.add("right", (JsonElement)WeaponImport.grip(pos, gripAxis, gripEdge));
        if (two) {
            float d = 0.3f / scale;
            grips.add("left", (JsonElement)WeaponImport.grip(new float[]{pos[0] - gripAxis[0] * d, pos[1] - gripAxis[1] * d, pos[2] - gripAxis[2] * d}, gripAxis, gripEdge));
        }
        o.add("grips", (JsonElement)grips);
        o.addProperty("hands", (Number)(two ? 2 : 1));
        o.addProperty("grip", two ? "two_handed" : "hammer");
        o.addProperty("dualWield", Boolean.valueOf(!two));
        o.addProperty("animations", set.clips);
        JsonArray inspects = new JsonArray();
        for (String s : set.inspects) {
            inspects.add((JsonElement)new JsonPrimitive(s));
        }
        o.add("inspects", (JsonElement)inspects);
        o.add("bounds", (JsonElement)WeaponImport.array(min[0], min[1], min[2], max[0], max[1], max[2]));
        JsonObject fp = new JsonObject();
        fp.addProperty("scale", (Number)Float.valueOf(scale));
        o.add("firstPerson", (JsonElement)fp);
        JsonObject tp = new JsonObject();
        tp.addProperty("scale", (Number)Float.valueOf(scale));
        o.add("thirdPerson", (JsonElement)tp);
    }

    private static float[] combine(float[] x, float[] y, float[] z, float[] d) {
        return new float[]{x[0] * d[0] + y[0] * d[1] + z[0] * d[2], x[1] * d[0] + y[1] * d[1] + z[1] * d[2], x[2] * d[0] + y[2] * d[1] + z[2] * d[2]};
    }

    private static JsonObject grip(float[] pos, float[] axis, float[] edge) {
        JsonObject g = new JsonObject();
        g.add("pos", (JsonElement)WeaponImport.array(pos));
        g.add("axis", (JsonElement)WeaponImport.array(axis));
        g.add("edge", (JsonElement)WeaponImport.array(edge));
        return g;
    }

    static float[] floats(JsonObject o, String key, int n) {
        float[] out = new float[n];
        JsonElement e = o.get(key);
        if (e != null && e.isJsonArray()) {
            JsonArray a = e.getAsJsonArray();
            for (int i = 0; i < n && i < a.size(); ++i) {
                out[i] = a.get(i).getAsFloat();
            }
        }
        return out;
    }

    static JsonArray array(float ... v) {
        JsonArray a = new JsonArray();
        for (float f : v) {
            a.add((JsonElement)new JsonPrimitive((Number)((double)Math.round((double)f * 100000.0) / 100000.0)));
        }
        return a;
    }

    static void write(File f, JsonObject o) throws IOException {
        try (OutputStreamWriter w = new OutputStreamWriter(Files.newOutputStream(f.toPath(), new OpenOption[0]), StandardCharsets.UTF_8);){
            new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)o, (Appendable)w);
        }
    }

    static void openFolder(WeaponsModule module) {
        final File dir = module.library.importFolder();
        Thread t = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    if (!dir.isDirectory()) {
                        dir.mkdirs();
                    }
                    String path = dir.getAbsolutePath();
                    String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
                    if (os.contains("win")) {
                        Runtime.getRuntime().exec(new String[]{"explorer.exe", path});
                    } else if (os.contains("mac")) {
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", path});
                    } else if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(dir);
                    } else {
                        Runtime.getRuntime().exec(new String[]{"xdg-open", path});
                    }
                }
                catch (Throwable e) {
                    FuriahsVisuals.LOG.warn("Weapons: could not open {}", new Object[]{dir, e});
                }
            }
        }, "Furiah's Visuals open folder");
        t.setDaemon(true);
        t.start();
    }

    static enum AnimSet implements Displayable
    {
        KNIFE("Knife", "Quick stabs and slashes", "knife", new String[]{"toss_catch", "flip_present", "look_over"}),
        SWORD("Sword", "Slashes and a thrust", "saber", new String[]{"look_over", "twirl", "toss_catch"}),
        HEAVY("Heavy", "Big two-handed chops and sweeps", "greatsword", new String[]{"look_over"}),
        POLEARM("Polearm", "Thrusts and wide sweeps with a long shaft", "polearm", new String[]{"look_over"});

        final String label;
        final String description;
        final String clips;
        final String[] inspects;

        private AnimSet(String label, String description, String clips, String[] inspects) {
            this.label = label;
            this.description = description;
            this.clips = clips;
            this.inspects = inspects;
        }

        @Override
        public String displayName() {
            return this.label;
        }

        @Override
        public String description() {
            return this.description;
        }

        static AnimSet of(String s) {
            for (AnimSet x : AnimSet.values()) {
                if (!x.name().equalsIgnoreCase(s)) continue;
                return x;
            }
            return SWORD;
        }
    }
}


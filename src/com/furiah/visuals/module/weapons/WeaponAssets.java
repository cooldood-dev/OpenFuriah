/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.image.ImageLoader;
import com.furiah.visuals.module.weapons.ObjModel;
import com.furiah.visuals.module.weapons.PixelMesh;
import com.furiah.visuals.module.weapons.PixelModel;
import com.furiah.visuals.module.weapons.PixelPalette;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponMesh;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponSettings;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

final class WeaponAssets {
    static final long UNLOAD_MS = 60000L;
    static final int MAX_TRIANGLES = 150000;
    static final int MAX_TEXTURE = 4096;
    private static final int CARD_TEXTURE = 256;
    private static final long PUMP_NANOS = 2000000L;
    private static final int GL_TEXTURE_MAX_ANISOTROPY = 34046;
    private static final int GL_MAX_TEXTURE_MAX_ANISOTROPY = 34047;
    private static final ThreadPoolExecutor LOADER = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new PriorityBlockingQueue<Runnable>(), new ThreadFactory(){

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "Furiah's Visuals weapon loader");
            t.setDaemon(true);
            t.setPriority(4);
            return t;
        }
    });
    private static final Map<String, WeaponAssets> ALL = new HashMap<String, WeaponAssets>();
    private static final Deque<WeaponAssets> UPLOADS = new ArrayDeque<WeaponAssets>();
    private static Float anisotropy;
    final WeaponDef def;
    final Tier tier;
    private volatile State state = State.EMPTY;
    private volatile String error;
    private volatile Decoded decoded;
    private volatile int generation;
    private final List<Runnable> steps = new ArrayList<Runnable>();
    private int step;
    final WeaponMesh[] lods = new WeaponMesh[3];
    int albedo = -1;
    int material = -1;
    int normal = -1;
    volatile PixelModel pixelModel;
    final PixelMesh[] pixelLods = new PixelMesh[2];
    private final PixelPalette[] palettes = new PixelPalette[WeaponOptions.Finish.values().length];
    private WeaponAssets pixelTwin;
    private Job queued;
    int textureSize;
    private long gpuBytes;
    private long lastUsed = System.currentTimeMillis();
    boolean pinned;
    private int wantedSize;
    private volatile boolean none;
    private volatile String stamp;
    static final String NO_PIXEL = "it has no Pixelated variant";

    private WeaponAssets(WeaponDef def, Tier tier) {
        this.def = def;
        this.tier = tier;
    }

    static void runOnLoader(Runnable job) {
        LOADER.execute(new Job(job, false));
    }

    static WeaponAssets of(WeaponDef def, Tier tier) {
        String key = def.id + "|" + (Object)((Object)tier) + "|" + (def.isImported() ? def.folder.getAbsolutePath() : "");
        WeaponAssets a = ALL.get(key);
        if (a == null) {
            a = new WeaponAssets(def, tier);
            ALL.put(key, a);
        }
        return a;
    }

    State state() {
        return this.state;
    }

    String error() {
        return this.error;
    }

    boolean ready() {
        return this.state == State.READY;
    }

    boolean loading() {
        return this.state != State.READY && this.state != State.FAILED;
    }

    WeaponAssets pixelTwin() {
        if (this.tier == Tier.PIXEL) {
            return this;
        }
        if (this.pixelTwin == null) {
            this.pixelTwin = WeaponAssets.of(this.def, Tier.PIXEL);
        }
        return this.pixelTwin;
    }

    float[] arcs(boolean pixel) {
        if (pixel && this.def.arcs != null) {
            PixelModel m;
            WeaponAssets px = this.pixelTwin();
            PixelModel pixelModel = m = px.ready() ? px.pixelModel : null;
            if (m != null && m.arcs != null) {
                return m.arcs;
            }
        }
        return this.def.arcs;
    }

    PixelMesh pixelMesh(int lod) {
        if (this.state != State.READY) {
            return null;
        }
        int want = lod <= 0 ? 0 : 1;
        PixelMesh m = this.pixelLods[want];
        if (m != null && m.uploaded()) {
            return m;
        }
        m = this.pixelLods[1 - want];
        return m != null && m.uploaded() ? m : null;
    }

    PixelPalette palette(WeaponOptions.Finish finish) {
        int i = finish.ordinal();
        if (this.palettes[i] == null) {
            this.palettes[i] = new PixelPalette();
        }
        return this.palettes[i];
    }

    void bakeColors(PixelMesh pm, PixelPalette pal, WeaponSettings s, long key) {
        int[] colors = new int[pm.bakedQuadCount];
        float wear = s != null && s.wear != null ? s.wear.getFloat() / 100.0f : 0.0f;
        int seed = this.def.id.hashCode() & 0x3FF;
        float span = Math.max(1.0f, pm.alongMax - pm.alongMin);
        for (int q = 0; q < pm.bakedQuadCount; ++q) {
            int o = q * 6;
            int slot = pm.bakedQuads[o];
            int px = pm.bakedQuads[o + 1];
            int py = pm.bakedQuads[o + 2];
            int pz = pm.bakedQuads[o + 3];
            int axis = pm.bakedQuads[o + 4] >> 1;
            boolean edge = (pm.bakedQuads[o + 5] & 1) != 0;
            boolean front = (pm.bakedQuads[o + 5] & 0x20) != 0;
            float along = Math.max(0.0f, Math.min(0.999f, ((float)py + 0.5f - pm.alongMin) / span));
            colors[q] = 0xFF000000 | pal.color(slot, px, py, pz, axis, edge, front, along, wear, seed);
        }
        pm.bake(colors, key);
    }

    void request(int textureSize) {
        this.request(textureSize, this.tier == Tier.FULL);
    }

    void request(int textureSize, boolean urgent) {
        int size;
        this.lastUsed = System.currentTimeMillis();
        int n = size = this.tier == Tier.CARD ? 256 : textureSize;
        if (this.state == State.READY && size != this.wantedSize && this.tier == Tier.FULL) {
            this.release();
        }
        if (this.state == State.EMPTY) {
            if (!this.def.isImported() && !AssetSource.ready()) {
                return;
            }
            this.wantedSize = size;
            this.state = State.LOADING;
            final int gen = this.generation;
            final int want = size;
            this.queued = new Job(new Runnable(){

                @Override
                public void run() {
                    WeaponAssets.this.load(gen, want);
                }
            }, urgent);
            LOADER.execute(this.queued);
        } else if (urgent && this.state == State.LOADING && this.queued != null && !this.queued.urgent && LOADER.getQueue().remove(this.queued)) {
            this.queued = new Job(this.queued.work, true);
            LOADER.execute(this.queued);
        }
    }

    boolean pixelImport() {
        return this.none && this.ready();
    }

    boolean frame(int lod, float[] out) {
        WeaponMesh m = this.mesh(lod);
        if (m != null) {
            System.arraycopy(m.min, 0, out, 0, 3);
            System.arraycopy(m.max, 0, out, 3, 3);
            return true;
        }
        if (this.pixelImport()) {
            System.arraycopy(this.def.bounds, 0, out, 0, 6);
            return true;
        }
        return false;
    }

    WeaponMesh mesh(int lod) {
        int i;
        for (i = Math.max(0, Math.min(2, lod)); i >= 0; --i) {
            if (this.lods[i] == null || !this.lods[i].uploaded()) continue;
            return this.lods[i];
        }
        for (i = lod + 1; i < 3; ++i) {
            if (this.lods[i] == null || !this.lods[i].uploaded()) continue;
            return this.lods[i];
        }
        return null;
    }

    long gpuBytes() {
        return this.gpuBytes;
    }

    static boolean pixelOnly(WeaponDef def) {
        return def.isImported() && def.folder != null && !new File(def.folder, "model.obj").isFile() && new File(def.folder, "pixel" + File.separator + "pixel.json").isFile();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void loadPixel(int gen) {
        block8: {
            try {
                PixelModel m = PixelModel.read(this.def);
                if (m == null) {
                    throw new IOException(NO_PIXEL);
                }
                Decoded d = new Decoded();
                d.pixel = m;
                d.pixelMeshes = new PixelMesh[]{PixelMesh.build(m, false), PixelMesh.build(m, true)};
                if (gen != this.generation) {
                    return;
                }
                this.decoded = d;
                this.state = State.UPLOADING;
                Deque<WeaponAssets> deque = UPLOADS;
                synchronized (deque) {
                    UPLOADS.add(this);
                }
            }
            catch (IOException | OutOfMemoryError | RuntimeException e) {
                if (gen != this.generation) {
                    return;
                }
                this.error = e.getMessage();
                this.state = State.FAILED;
                if (NO_PIXEL.equals(e.getMessage())) break block8;
                FuriahsVisuals.LOG.warn("Weapon {}'s Pixelated variant could not be loaded: {}", new Object[]{this.def.id, e.getMessage(), e instanceof RuntimeException ? e : null});
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void load(int gen, int size) {
        this.stamp = WeaponAssets.stamp(this.def, this.tier);
        if (this.tier == Tier.PIXEL) {
            this.loadPixel(gen);
            return;
        }
        try {
            int[] normalPx;
            Decoded d = new Decoded();
            if (WeaponAssets.pixelOnly(this.def)) {
                d.none = true;
                if (gen != this.generation) {
                    return;
                }
                this.none = true;
                this.decoded = d;
                this.state = State.UPLOADING;
                Deque<WeaponAssets> deque = UPLOADS;
                synchronized (deque) {
                    UPLOADS.add(this);
                }
                return;
            }
            this.none = false;
            if (this.tier == Tier.FULL) {
                String[] names = new String[]{"model.obj", "model_lod1.obj", "model_lod2.obj"};
                for (int i = 0; i < 3; ++i) {
                    ObjModel m = this.readModel(names[i], i == 0);
                    if (m == null) continue;
                    d.meshes[i] = WeaponMesh.build(m);
                }
            } else {
                ObjModel m = this.readModel("model_lod1.obj", false);
                if (m == null) {
                    m = this.readModel("model.obj", true);
                }
                d.meshes[1] = WeaponMesh.build(m);
            }
            if (d.meshes[0] == null && d.meshes[1] == null && d.meshes[2] == null) {
                throw new IOException("the weapon has no model");
            }
            int[] dims = new int[2];
            int[] albedoPx = this.readImage(this.def.texture("albedo"), dims, true);
            int w = dims[0];
            int h = dims[1];
            int[] materialPx = this.readImage(this.def.texture("material"), dims, false);
            if (materialPx != null && (dims[0] != w || dims[1] != h)) {
                materialPx = null;
            }
            if ((normalPx = this.readImage(this.def.texture("normal"), dims, false)) != null && (dims[0] != w || dims[1] != h)) {
                normalPx = null;
            }
            int levelsToSkip = 0;
            while (Math.max(w, h) >> levelsToSkip > size && Math.min(w, h) >> levelsToSkip > 1) {
                ++levelsToSkip;
            }
            ArrayList<int[]> sizes = new ArrayList<int[]>();
            d.albedo = WeaponAssets.mips(albedoPx, w, h, levelsToSkip, false, sizes);
            d.material = materialPx == null ? null : WeaponAssets.mips(materialPx, w, h, levelsToSkip, false, null);
            d.normal = normalPx == null ? null : WeaponAssets.mips(normalPx, w, h, levelsToSkip, true, null);
            d.sizes = new int[sizes.size() * 2];
            for (int i = 0; i < sizes.size(); ++i) {
                d.sizes[i * 2] = ((int[])sizes.get(i))[0];
                d.sizes[i * 2 + 1] = ((int[])sizes.get(i))[1];
            }
            if (gen != this.generation) {
                return;
            }
            this.decoded = d;
            this.state = State.UPLOADING;
            Deque<WeaponAssets> deque = UPLOADS;
            synchronized (deque) {
                UPLOADS.add(this);
            }
        }
        catch (ImageLoader.LoadException | IOException | OutOfMemoryError | RuntimeException e) {
            if (gen != this.generation) {
                return;
            }
            this.error = e.getMessage();
            this.state = State.FAILED;
            FuriahsVisuals.LOG.warn("Weapon {} could not be loaded: {}", new Object[]{this.def.id, e.getMessage(), e instanceof RuntimeException ? e : null});
        }
    }

    private ObjModel readModel(String name, boolean required) throws IOException {
        InputStream in = this.def.open(name);
        if (in == null) {
            if (required) {
                throw new IOException("its model (" + name + ") is missing");
            }
            return null;
        }
        try {
            ObjModel m = ObjModel.read(in, 150000);
            if (this.def.chainPath != null) {
                for (String part : new ArrayList<String>(m.parts.keySet())) {
                    if (this.def.roleOf(part) != WeaponDef.Role.CHAIN) continue;
                    m.bakeChain(part, this.def.chainPath);
                }
            }
            ObjModel objModel = m;
            return objModel;
        }
        catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            throw new IOException("its model (" + name + ") is not a valid OBJ file: " + e.getMessage());
        }
        finally {
            in.close();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private int[] readImage(String name, int[] dims, boolean required) throws IOException, ImageLoader.LoadException {
        ImageLoader.Image img;
        if (this.def.isImported()) {
            File f = new File(this.def.folder, name);
            if (!f.isFile()) {
                if (required) {
                    dims[1] = 4;
                    dims[0] = 4;
                    int[] px = new int[16];
                    Arrays.fill(px, -4934476);
                    return px;
                }
                return null;
            }
            img = ImageLoader.load(f, 4096, false);
        } else {
            byte[] bytes;
            InputStream in = this.def.open(name);
            if (in == null) {
                if (required) {
                    throw new IOException("its texture " + name + " is missing");
                }
                return null;
            }
            try {
                int n;
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[65536];
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
                bytes = out.toByteArray();
            }
            finally {
                in.close();
            }
            img = ImageLoader.decodeBytes(bytes, name, 4096, false);
        }
        dims[0] = img.width;
        dims[1] = img.height;
        return img.argb;
    }

    private static ByteBuffer[] mips(int[] argb, int w, int h, int skip, boolean normalMap, List<int[]> sizes) {
        ArrayList<ByteBuffer> out = new ArrayList<ByteBuffer>();
        int[] cur = argb;
        int cw = w;
        int ch = h;
        int level = 0;
        while (true) {
            if (level >= skip) {
                ByteBuffer b = ByteBuffer.allocateDirect(cw * ch * 4).order(ByteOrder.nativeOrder());
                for (int i = 0; i < cw * ch; ++i) {
                    int c = cur[i];
                    b.put((byte)(c >> 16)).put((byte)(c >> 8)).put((byte)c).put((byte)(c >>> 24));
                }
                b.flip();
                out.add(b);
                if (sizes != null) {
                    sizes.add(new int[]{cw, ch});
                }
            }
            if (cw == 1 && ch == 1) break;
            int nw = Math.max(1, cw / 2);
            int nh = Math.max(1, ch / 2);
            int[] next = new int[nw * nh];
            for (int y = 0; y < nh; ++y) {
                for (int x = 0; x < nw; ++x) {
                    double nz;
                    double ny;
                    double nx;
                    double l;
                    int x0 = Math.min(cw - 1, x * 2);
                    int x1 = Math.min(cw - 1, x * 2 + 1);
                    int y0 = Math.min(ch - 1, y * 2);
                    int y1 = Math.min(ch - 1, y * 2 + 1);
                    int a = cur[y0 * cw + x0];
                    int b = cur[y0 * cw + x1];
                    int c = cur[y1 * cw + x0];
                    int d = cur[y1 * cw + x1];
                    int ca = (a >>> 24) + (b >>> 24) + (c >>> 24) + (d >>> 24) + 2 >> 2;
                    int cr = (a >> 16 & 0xFF) + (b >> 16 & 0xFF) + (c >> 16 & 0xFF) + (d >> 16 & 0xFF) + 2 >> 2;
                    int cg = (a >> 8 & 0xFF) + (b >> 8 & 0xFF) + (c >> 8 & 0xFF) + (d >> 8 & 0xFF) + 2 >> 2;
                    int cb = (a & 0xFF) + (b & 0xFF) + (c & 0xFF) + (d & 0xFF) + 2 >> 2;
                    if (normalMap && (l = Math.sqrt((nx = (double)cr / 127.5 - 1.0) * nx + (ny = (double)cg / 127.5 - 1.0) * ny + (nz = (double)cb / 127.5 - 1.0) * nz)) > 1.0E-6) {
                        cr = (int)Math.round((nx / l * 0.5 + 0.5) * 255.0);
                        cg = (int)Math.round((ny / l * 0.5 + 0.5) * 255.0);
                        cb = (int)Math.round((nz / l * 0.5 + 0.5) * 255.0);
                    }
                    next[y * nw + x] = ca << 24 | cr << 16 | cg << 8 | cb;
                }
            }
            cur = next;
            cw = nw;
            ch = nh;
            ++level;
        }
        return out.toArray(new ByteBuffer[0]);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void pump() {
        long start = System.nanoTime();
        while (System.nanoTime() - start < 2000000L) {
            WeaponAssets a;
            Deque<WeaponAssets> deque = UPLOADS;
            synchronized (deque) {
                a = UPLOADS.peek();
            }
            if (a == null) {
                return;
            }
            if (a.uploadStep()) continue;
            deque = UPLOADS;
            synchronized (deque) {
                UPLOADS.poll();
            }
        }
    }

    private boolean uploadStep() {
        if (this.state != State.UPLOADING || this.decoded == null) {
            return false;
        }
        if (this.steps.isEmpty()) {
            this.planUpload();
        }
        if (this.step < this.steps.size()) {
            try {
                this.steps.get(this.step++).run();
            }
            catch (LinkageError | RuntimeException e) {
                this.error = "the graphics card refused it (" + e.getMessage() + ")";
                this.state = State.FAILED;
                FuriahsVisuals.LOG.warn("Weapon {} could not be uploaded", new Object[]{this.def.id, e});
                this.deleteGpu();
                this.decoded = null;
                this.steps.clear();
                return false;
            }
        }
        if (this.step >= this.steps.size()) {
            this.steps.clear();
            this.step = 0;
            this.decoded = null;
            this.state = State.READY;
            return false;
        }
        return true;
    }

    private void planUpload() {
        final Decoded d = this.decoded;
        this.step = 0;
        if (d.none) {
            this.steps.add(new Runnable(){

                @Override
                public void run() {
                }
            });
            return;
        }
        if (d.pixelMeshes != null) {
            int i = 0;
            while (i < d.pixelMeshes.length) {
                final int k = i++;
                this.steps.add(new Runnable(){

                    @Override
                    public void run() {
                        d.pixelMeshes[k].upload();
                        WeaponAssets.this.pixelLods[k] = d.pixelMeshes[k];
                        WeaponAssets.this.gpuBytes = WeaponAssets.this.gpuBytes + d.pixelMeshes[k].bytes;
                    }
                });
            }
            this.steps.add(new Runnable(){

                @Override
                public void run() {
                    WeaponAssets.this.pixelModel = d.pixel;
                }
            });
            return;
        }
        for (int i = 0; i < 3; ++i) {
            final int k = i;
            if (d.meshes[k] == null) continue;
            this.steps.add(new Runnable(){

                @Override
                public void run() {
                    d.meshes[k].upload();
                    WeaponAssets.this.lods[k] = d.meshes[k];
                    WeaponAssets.this.gpuBytes = WeaponAssets.this.gpuBytes + d.meshes[k].bytes;
                }
            });
        }
        this.textureSize = Math.max(d.sizes[0], d.sizes[1]);
        this.addTexture(d, d.albedo, 0);
        if (d.material != null) {
            this.addTexture(d, d.material, 1);
        }
        if (d.normal != null) {
            this.addTexture(d, d.normal, 2);
        }
    }

    private void addTexture(final Decoded d, final ByteBuffer[] levels, final int which) {
        this.steps.add(new Runnable(){

            @Override
            public void run() {
                int id = TextureUtil.func_110996_a();
                if (which == 0) {
                    WeaponAssets.this.albedo = id;
                } else if (which == 1) {
                    WeaponAssets.this.material = id;
                } else {
                    WeaponAssets.this.normal = id;
                }
                GlStateManager.func_179144_i((int)id);
                GL11.glTexParameteri((int)3553, (int)10241, (int)9987);
                GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
                GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
                GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
                GL11.glTexParameteri((int)3553, (int)33085, (int)(levels.length - 1));
                float aniso = WeaponAssets.maxAnisotropy();
                if (aniso > 1.0f) {
                    GL11.glTexParameterf((int)3553, (int)34046, (float)Math.min(8.0f, aniso));
                }
            }
        });
        int i = 0;
        while (i < levels.length) {
            final int level = i++;
            this.steps.add(new Runnable(){

                @Override
                public void run() {
                    int id = which == 0 ? WeaponAssets.this.albedo : (which == 1 ? WeaponAssets.this.material : WeaponAssets.this.normal);
                    GlStateManager.func_179144_i((int)id);
                    int w = d.sizes[level * 2];
                    int h = d.sizes[level * 2 + 1];
                    GL11.glTexImage2D((int)3553, (int)level, (int)32856, (int)w, (int)h, (int)0, (int)6408, (int)5121, (ByteBuffer)levels[level]);
                    WeaponAssets.this.gpuBytes = WeaponAssets.this.gpuBytes + (long)w * (long)h * 4L;
                }
            });
        }
        this.steps.add(new Runnable(){

            @Override
            public void run() {
                GlStateManager.func_179144_i((int)0);
            }
        });
    }

    private static float maxAnisotropy() {
        if (anisotropy == null) {
            float a = 1.0f;
            try {
                boolean has;
                try {
                    has = GLContext.getCapabilities().GL_EXT_texture_filter_anisotropic;
                }
                catch (LinkageError e) {
                    String ext = GL11.glGetString((int)7939);
                    boolean bl = has = ext != null && ext.contains("GL_EXT_texture_filter_anisotropic");
                }
                if (has) {
                    a = GL11.glGetFloat((int)34047);
                }
            }
            catch (LinkageError | RuntimeException e) {
                a = 1.0f;
            }
            anisotropy = Float.valueOf(a);
        }
        return anisotropy.floatValue();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void release() {
        ++this.generation;
        Deque<WeaponAssets> deque = UPLOADS;
        synchronized (deque) {
            UPLOADS.remove(this);
        }
        this.steps.clear();
        this.step = 0;
        this.deleteGpu();
        this.decoded = null;
        this.error = null;
        this.state = State.EMPTY;
    }

    private void deleteGpu() {
        int i;
        for (i = 0; i < 3; ++i) {
            if (this.lods[i] == null) continue;
            this.lods[i].delete();
            this.lods[i] = null;
        }
        for (i = 0; i < this.pixelLods.length; ++i) {
            if (this.pixelLods[i] == null) continue;
            this.pixelLods[i].delete();
            this.pixelLods[i] = null;
        }
        for (PixelPalette p : this.palettes) {
            if (p == null) continue;
            p.delete();
        }
        this.pixelModel = null;
        if (this.albedo >= 0) {
            TextureUtil.func_147942_a((int)this.albedo);
        }
        if (this.material >= 0) {
            TextureUtil.func_147942_a((int)this.material);
        }
        if (this.normal >= 0) {
            TextureUtil.func_147942_a((int)this.normal);
        }
        this.normal = -1;
        this.material = -1;
        this.albedo = -1;
        this.gpuBytes = 0L;
    }

    static void collect() {
        long now = System.currentTimeMillis();
        for (WeaponAssets a : ALL.values()) {
            if (a.pinned || a.state == State.EMPTY || now - a.lastUsed <= 60000L) continue;
            a.release();
        }
    }

    static String stamp(WeaponDef def, Tier tier) {
        String[] stringArray;
        if (!def.isImported() || def.folder == null) {
            return "";
        }
        if (tier == Tier.PIXEL) {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = "pixel/pixel.json";
        } else {
            String[] stringArray3 = new String[6];
            stringArray3[0] = "model.obj";
            stringArray3[1] = "model_lod1.obj";
            stringArray3[2] = "model_lod2.obj";
            stringArray3[3] = def.texture("albedo");
            stringArray3[4] = def.texture("material");
            stringArray = stringArray3;
            stringArray3[5] = def.texture("normal");
        }
        String[] names = stringArray;
        StringBuilder sb = new StringBuilder();
        for (String n : names) {
            if (n == null) continue;
            File f = new File(def.folder, n);
            sb.append(n).append(' ').append(f.isFile() ? f.length() + " " + f.lastModified() : "-").append(';');
        }
        if (tier != Tier.PIXEL) {
            sb.append(new File(def.folder, "pixel" + File.separator + "pixel.json").isFile() ? "pixel" : "-");
        }
        return sb.toString();
    }

    static void dropChanged(Map<String, WeaponDef> now) {
        HashSet<String> changed = new HashSet<String>();
        for (WeaponAssets a : ALL.values()) {
            if (!a.def.isImported()) continue;
            WeaponDef d = now.get(a.def.id);
            String was = a.stamp;
            if (d != null && a.def.folder.equals(d.folder) && (was == null || was.equals(WeaponAssets.stamp(d, a.tier)))) continue;
            changed.add(a.def.id);
        }
        if (changed.isEmpty()) {
            return;
        }
        Iterator<WeaponAssets> it = ALL.values().iterator();
        while (it.hasNext()) {
            WeaponAssets a;
            a = it.next();
            if (!a.def.isImported() || !changed.contains(a.def.id)) continue;
            a.release();
            it.remove();
        }
    }

    static void releaseAll() {
        for (WeaponAssets a : ALL.values()) {
            a.release();
        }
        ALL.clear();
    }

    static long totalGpuBytes() {
        long n = 0L;
        for (WeaponAssets a : ALL.values()) {
            n += a.gpuBytes;
        }
        return n;
    }

    static int loadedCount() {
        int n = 0;
        for (WeaponAssets a : ALL.values()) {
            if (!a.ready()) continue;
            ++n;
        }
        return n;
    }

    static void unpinAll() {
        for (WeaponAssets a : ALL.values()) {
            a.pinned = false;
        }
    }

    static InputStream openFile(File folder, String name) throws IOException {
        File f = new File(folder, name);
        return f.isFile() ? new FileInputStream(f) : null;
    }

    private static final class Decoded {
        final WeaponMesh[] meshes = new WeaponMesh[3];
        ByteBuffer[] albedo;
        ByteBuffer[] material;
        ByteBuffer[] normal;
        int[] sizes;
        PixelModel pixel;
        PixelMesh[] pixelMeshes;
        boolean none;

        private Decoded() {
        }
    }

    private static final class Job
    implements Runnable,
    Comparable<Job> {
        private static final AtomicLong NEXT = new AtomicLong();
        final Runnable work;
        final boolean urgent;
        private final long order = NEXT.getAndIncrement();

        Job(Runnable work, boolean urgent) {
            this.work = work;
            this.urgent = urgent;
        }

        @Override
        public void run() {
            try {
                this.work.run();
            }
            catch (LinkageError | RuntimeException e) {
                FuriahsVisuals.LOG.warn("A weapon loader job failed", e);
            }
        }

        @Override
        public int compareTo(Job o) {
            if (this.urgent != o.urgent) {
                return this.urgent ? -1 : 1;
            }
            return Long.compare(this.order, o.order);
        }
    }

    static enum State {
        EMPTY,
        LOADING,
        UPLOADING,
        READY,
        FAILED;

    }

    static enum Tier {
        FULL,
        CARD,
        PIXEL;

    }
}


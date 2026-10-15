/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.client.renderer.block.model.BakedQuad
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.client.renderer.texture.TextureMap
 *  net.minecraft.client.resources.model.IBakedModel
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.EnumFacing
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.fx.kit.Glitch;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.hit.styles.CorruptStyle;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.TextSetting;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public final class BadSectorStyle
extends LandingStyleBase {
    private static final float GLITCH = 0.5f;
    private static final float END = 0.9f;
    private static final float RENOISE = 0.05f;
    private static final float JUMP_BURST = 0.25f;
    private static final float JUMP_GONE = 0.36f;
    private static final int MAX_FACES = 260;
    private static final int MAX_TILES = 28;
    private static final int MAX_STREAKS = 22;
    private static final int MAX_GLYPHS = 8;
    private static final int STREAK_SEGS = 6;
    private static final int OUTLINED = 26;
    private static final double TILE_DEPTH = 0.0625;
    private static final double OUTLINE_W = 0.024;
    private static final String[] ERRORS = new String[]{"ERR", "NULL", "404", "BAD", "NaN", "0xDEAD", "I/O"};
    private static final String[] BLOCKS = new String[]{"\u2588\u2593\u2592", "\u2592\u2591\u2593", "\u2593\u2588\u2591"};
    private static final String HEX_DIGITS = "0123456789ABCDEF";
    private static final int HOLE = -16316660;
    public final ColorSetting channelB;
    public final ColorSetting glyphColor;
    public final SliderSetting radius;
    public final SliderSetting intensity;
    public final BooleanSetting tiles;
    public final BooleanSetting streaks;
    public final BooleanSetting glyphs;
    public final ModeSetting<CorruptStyle.GlyphSet> glyphSet;
    public final TextSetting text;
    private final Glitch.Plane plane = new Glitch.Plane();
    private final StringBuilder hexText = new StringBuilder(6);
    private final double[] q = new double[2];
    private final double[] axes = new double[4];
    private final double[] C = new double[8];
    private final float[] edgeU = new float[4];
    private final float[] edgeV = new float[4];

    public BadSectorStyle(LandingImpactModule module) {
        super(module, LandingStyle.BAD_SECTOR, 0.9f, 1.0f, new ColorSetting("badsector.color", "Channel A", "The first channel's color.", ColorSetting.Mode.STATIC, -54314, -30165, 1.0));
        this.signature(this.color, -54314);
        this.channelB = this.setting(new ColorSetting("badsector.channelB", "Channel B", "The second channel's color.", ColorSetting.Mode.STATIC, -16718337, -13893752, 1.0).secondary());
        this.signature(this.channelB, -16718337);
        this.glyphColor = this.setting(new ColorSetting("badsector.glyphs", "Glyphs", "The error glyphs, the outlines' cores and the line.", ColorSetting.Mode.STATIC, -657931, -1, 1.0).secondary());
        this.signature(this.glyphColor, -657931);
        this.radius = this.setting(new SliderSetting("badsector.radius", "Radius", "How far round the feet the ground glitches.", 1.0, 5.0, 2.5, 0.1).unit(" blocks"));
        this.intensity = this.look(this.setting(new SliderSetting("badsector.intensity", "Intensity", "How strong the glitch is: the split, the jumps, how many tiles and streaks.", 0.0, 100.0, 60.0, 5.0).unit("%")));
        this.tiles = this.setting(new BooleanSetting("badsector.tiles", "Tiles", "Square tiles of the ground jump up and sideways.", true));
        this.streaks = this.setting(new BooleanSetting("badsector.streaks", "Streaks", "Pixel-sort streaks smear outward over the ground.", true));
        this.glyphs = this.setting(new BooleanSetting("badsector.glyphsOn", "Glyphs", "Error glyphs flicker on the ground.", true));
        this.glyphSet = (ModeSetting)this.setting(new ModeSetting<CorruptStyle.GlyphSet>("badsector.glyphSet", "Glyph Set", "What the glyphs say.", CorruptStyle.GlyphSet.class, CorruptStyle.GlyphSet.ERRORS).style(ModeSetting.Style.CHIPS).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return BadSectorStyle.this.glyphs.get();
            }
        }));
        this.text = (TextSetting)this.setting(new TextSetting("badsector.text", "Custom Text", "The glyphs' text with Custom text.", "BAD SECTOR", 12).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return BadSectorStyle.this.glyphs.get() && BadSectorStyle.this.glyphSet.get() == CorruptStyle.GlyphSet.CUSTOM;
            }
        }));
    }

    @Override
    public int passes(LandingFx fx) {
        return FxPass.TRANSLUCENT.bit() | FxPass.GLOW.bit();
    }

    @Override
    public void start(LandingFx fx) {
        int face;
        int i;
        State s = new State();
        s.jump = fx.land.jump;
        float in = this.intensity.getFloat() / 100.0f;
        s.r = (double)(this.radius.getFloat() * Math.max(0.6f, Math.min(1.6f, fx.size))) * (s.jump ? 0.45 : 1.0);
        WorldClient world = fx.preview ? null : Minecraft.func_71410_x().field_71441_e;
        BadSectorStyle.scan(fx, s, (World)world);
        int n = s.texture = world == null ? Textures.STONE : BodyProxy.texture(TextureMap.field_110575_b);
        if (s.faces == 0) {
            fx.data = s;
            return;
        }
        double k = Math.sqrt(s.r / 2.5);
        s.tiles = fx.lod ? 0 : Math.min(28, (int)Math.round((double)(5.0f + 14.0f * in) * k * (s.jump ? 0.5 : 1.0)));
        for (i = 0; i < s.tiles; ++i) {
            float size;
            s.tFace[i] = face = (int)(fx.rand(100 + i) * fx.rand(140 + i) * (float)s.faces) % s.faces;
            boolean small = fx.rand(180 + i) < 0.35f;
            s.tSize[i] = size = small ? 0.25f : 0.5f;
            s.tX[i] = (float)((int)(fx.rand(220 + i) * (1.0f / size))) * size;
            s.tZ[i] = (float)((int)(fx.rand(260 + i) * (1.0f / size))) * size;
            s.tTint[i] = BadSectorStyle.picture((World)world, s, face, s.tUv, i * 8);
        }
        s.streaks = Math.min(22, (int)Math.round((double)(6.0f + 12.0f * in) * k * (s.jump ? 0.5 : 1.0)));
        for (i = 0; i < s.streaks; ++i) {
            s.sAngle[i] = (double)fx.rand(300 + i) * (Math.PI * 2);
            s.sFrom[i] = s.r * (0.12 + 0.45 * (double)fx.rand(340 + i));
            s.sLen[i] = s.r * (0.3 + 0.5 * (double)fx.rand(380 + i));
            s.sWidth[i] = 0.07 + 0.12 * (double)fx.rand(420 + i);
            face = BadSectorStyle.nearestFace(s, fx.x() + Math.cos(s.sAngle[i]) * s.sFrom[i], fx.z() + Math.sin(s.sAngle[i]) * s.sFrom[i]);
            s.sColor[i] = world == null ? -7697782 : Terrain.mapColor((World)world, (double)s.bx[face] + 0.5, s.by[face], (double)s.bz[face] + 0.5, -7697782);
        }
        int n2 = fx.lod ? 0 : (s.glyphs = Math.min(8, 2 + Math.round(4.0f * in) + (s.r > 3.5 ? 2 : 0)));
        if (s.jump) {
            s.glyphs = Math.min(s.glyphs, 2);
        }
        for (i = 0; i < s.glyphs; ++i) {
            double a = (double)fx.rand(540 + i) * (Math.PI * 2);
            double d = s.r * (0.3 + 0.55 * (double)fx.rand(580 + i));
            s.gX[i] = fx.x() + Math.cos(a) * d;
            s.gZ[i] = fx.z() + Math.sin(a) * d;
            s.gH[i] = (0.22 + 0.12 * (double)fx.rand(620 + i)) * Math.sqrt(Math.max(0.6f, fx.size));
            s.gPick[i] = (int)(fx.rand(660 + i) * 1000.0f);
        }
        fx.data = s;
    }

    private static void scan(LandingFx fx, State s, World world) {
        int cx = (int)Math.floor(fx.x());
        int cz = (int)Math.floor(fx.z());
        int span = (int)Math.ceil(s.r) + 1;
        s.cx = cx;
        s.cz = cz;
        s.span = span;
        int side = span * 2 + 1;
        s.grid = new float[side * side];
        Arrays.fill(s.grid, Float.NaN);
        double reach = (s.r + 0.7) * (s.r + 0.7);
        for (int ring = 0; ring <= span; ++ring) {
            for (int dx = -ring; dx <= ring; ++dx) {
                for (int dz = -ring; dz <= ring; ++dz) {
                    double h;
                    double ddz;
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    double mx = (double)(cx + dx) + 0.5;
                    double mz = (double)(cz + dz) + 0.5;
                    double ddx = mx - fx.x();
                    if (ddx * ddx + (ddz = mz - fx.z()) * ddz > reach) continue;
                    double d = h = world == null ? fx.y() : Terrain.surfaceAt(world, mx, mz, fx.y(), 2.0, 2.5);
                    if (Double.isNaN(h) || world != null && world.func_180495_p(new BlockPos(cx + dx, (int)Math.floor(h + 0.001), cz + dz)).func_177230_c().func_149688_o().func_76224_d()) continue;
                    s.grid[(dx + span) * side + (dz + span)] = (float)h;
                    if (s.faces >= 260) continue;
                    ++s.faces;
                    s.bx[i] = cx + dx;
                    s.bz[i] = cz + dz;
                    s.by[i] = (float)h;
                }
            }
        }
    }

    private static double groundAt(State s, double x, double z) {
        int dx = (int)Math.floor(x) - s.cx + s.span;
        int dz = (int)Math.floor(z) - s.cz + s.span;
        int side = s.span * 2 + 1;
        if (dx < 0 || dz < 0 || dx >= side || dz >= side) {
            return Double.NaN;
        }
        return s.grid[dx * side + dz];
    }

    private static int nearestFace(State s, double x, double z) {
        int bx = (int)Math.floor(x);
        int bz = (int)Math.floor(z);
        for (int i = 0; i < s.faces; ++i) {
            if (s.bx[i] != bx || s.bz[i] != bz) continue;
            return i;
        }
        return 0;
    }

    private static int picture(World world, State s, int face, float[] uv, int at) {
        if (world != null) {
            try {
                BlockPos pos = new BlockPos(s.bx[face], (int)Math.floor((double)s.by[face] - 0.001), s.bz[face]);
                IBlockState state = world.func_180495_p(pos);
                Minecraft mc = Minecraft.func_71410_x();
                IBakedModel model = mc.func_175602_ab().func_175022_a(state, (IBlockAccess)world, pos);
                BakedQuad top = null;
                if (model != null) {
                    List quads = model.func_177551_a(EnumFacing.UP);
                    if (quads != null && !quads.isEmpty()) {
                        top = (BakedQuad)quads.get(0);
                    } else if (model.func_177550_a() != null) {
                        for (BakedQuad bq : model.func_177550_a()) {
                            if (bq.func_178210_d() != EnumFacing.UP) continue;
                            top = bq;
                            break;
                        }
                    }
                }
                if (top != null && BadSectorStyle.corners(top.func_178209_a(), uv, at)) {
                    return top.func_178212_b() ? 0xFF000000 | state.func_177230_c().func_180662_a((IBlockAccess)world, pos, top.func_178211_c()) : -1;
                }
                if (BadSectorStyle.sprite(mc.func_175602_ab().func_175023_a().func_178122_a(state), uv, at)) {
                    return -1;
                }
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            if (BadSectorStyle.sprite(Minecraft.func_71410_x().func_147117_R().func_110572_b("minecraft:blocks/stone"), uv, at)) {
                return -1;
            }
        }
        uv[at] = 0.0f;
        uv[at + 1] = 0.0f;
        uv[at + 2] = 1.0f;
        uv[at + 3] = 0.0f;
        uv[at + 4] = 0.0f;
        uv[at + 5] = 1.0f;
        uv[at + 6] = 1.0f;
        uv[at + 7] = 1.0f;
        return -7697782;
    }

    private static boolean sprite(TextureAtlasSprite sprite, float[] uv, int at) {
        if (sprite == null) {
            return false;
        }
        uv[at] = sprite.func_94209_e();
        uv[at + 1] = sprite.func_94206_g();
        uv[at + 2] = sprite.func_94212_f();
        uv[at + 3] = sprite.func_94206_g();
        uv[at + 4] = sprite.func_94209_e();
        uv[at + 5] = sprite.func_94210_h();
        uv[at + 6] = sprite.func_94212_f();
        uv[at + 7] = sprite.func_94210_h();
        return true;
    }

    private static boolean corners(int[] data, float[] uv, int at) {
        if (data == null || data.length < 24 || data.length % 4 != 0) {
            return false;
        }
        int stride = data.length / 4;
        int seen = 0;
        for (int v = 0; v < 4; ++v) {
            float x = Float.intBitsToFloat(data[v * stride]);
            float z = Float.intBitsToFloat(data[v * stride + 2]);
            float u = Float.intBitsToFloat(data[v * stride + 4]);
            float w = Float.intBitsToFloat(data[v * stride + 5]);
            if (!(u >= 0.0f) || !(u <= 1.0f) || !(w >= 0.0f) || !(w <= 1.0f) || Math.abs(x - (float)Math.round(x)) > 0.01f || Math.abs(z - (float)Math.round(z)) > 0.01f) {
                return false;
            }
            int c = (z > 0.5f ? 2 : 0) + (x > 0.5f ? 1 : 0);
            if ((seen & 1 << c) != 0) {
                return false;
            }
            seen |= 1 << c;
            uv[at + c * 2] = u;
            uv[at + c * 2 + 1] = w;
        }
        return seen == 15;
    }

    private static float out(LandingFx fx, State s) {
        return s.jump ? 0.0f : Easing.clamp01((fx.styleTime() - 0.5f) / 0.39999998f);
    }

    private static float glitch(LandingFx fx, State s) {
        float t = fx.styleTime();
        if (s.jump) {
            return 1.0f - Easing.smoothstep(0.25f, 0.36f, t);
        }
        return 1.0f - Easing.smoothstep(0.25f, 0.6f, BadSectorStyle.out(fx, s));
    }

    private void axes(Camera cam) {
        double ux = cam.rightX;
        double uz = cam.rightZ;
        double ul = Math.sqrt(ux * ux + uz * uz);
        if (ul < 1.0E-4) {
            ux = 1.0;
            uz = 0.0;
            ul = 1.0;
        }
        this.axes[0] = ux / ul;
        this.axes[1] = uz / ul;
        this.axes[2] = -this.axes[1];
        this.axes[3] = this.axes[0];
        double vx = cam.forwardX;
        double vz = cam.forwardZ;
        if (vx * this.axes[2] + vz * this.axes[3] < 0.0) {
            this.axes[2] = -this.axes[2];
            this.axes[3] = -this.axes[3];
        }
    }

    private void squash(LandingFx fx, double x, double z, double ku, double kv) {
        double dx = x - fx.x();
        double dz = z - fx.z();
        double u = dx * this.axes[0] + dz * this.axes[1];
        double v = dx * this.axes[2] + dz * this.axes[3];
        this.q[0] = fx.x() + this.axes[0] * (u *= ku) + this.axes[2] * (v *= kv);
        this.q[1] = fx.z() + this.axes[1] * u + this.axes[3] * v;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPass(LandingFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null || s.faces == 0) {
            return;
        }
        float t = fx.styleTime();
        float alpha = fx.alpha();
        if (s.jump && t >= 0.36f || alpha <= 0.003f) {
            return;
        }
        Camera cam = Vfx.camera();
        this.axes(cam);
        float o = BadSectorStyle.out(fx, s);
        double kv = Glitch.crtHeight(o);
        double ku = Glitch.crtWidth(o);
        float g = BadSectorStyle.glitch(fx, s);
        boolean calm = Glitch.reduceFlashing();
        int slot = (int)Math.floor(t / 0.05f);
        float in = this.intensity.getFloat() / 100.0f;
        int ca = this.color.getColor(0.5f) | 0xFF000000;
        int cb = this.channelB.getColor(0.5f) | 0xFF000000;
        int cg = this.glyphColor.getColor(0.5f) | 0xFF000000;
        double d = (0.012 + 0.05 * (double)in) * (0.5 + 0.5 * (double)g);
        if (pass == FxPass.GLOW) {
            this.line(fx, f, s, o, ku, calm, ca, cb, cg, alpha);
            return;
        }
        if (g > 0.003f) {
            RenderState.decal(true);
            try {
                RenderState.translucent(false);
                if (this.tiles.get() && !calm && !fx.lod) {
                    this.holes(fx, f, s, slot, in, ku, kv, alpha * g, ca, cb);
                }
                this.outlines(fx, f, s, slot, calm, ku, kv, d, alpha * g, ca, cb, cg);
                if (this.streaks.get()) {
                    this.streaks(fx, f, s, t, slot, ku, kv, d, alpha * g, ca, cb);
                }
                if (this.glyphs.get() && !fx.lod) {
                    this.glyphs(fx, f, s, slot, calm, ku, kv, d, alpha * g, ca, cb, cg);
                }
            }
            finally {
                RenderState.decal(false);
            }
            if (this.tiles.get() && !calm && !fx.lod) {
                this.jumped(fx, f, s, cam, slot, in, ku, kv, d, alpha * g, ca, cb);
            }
        }
        this.lineCore(fx, f, s, o, ku, calm, cg, alpha);
        RenderState.translucent(true);
    }

    private static boolean jumping(State s, int i, int slot, float in) {
        float p = 0.22f + 0.38f * in;
        return Glitch.hash(slot, i * 7 + 1) < p || Glitch.hash(slot - 1, i * 7 + 1) < p * 0.5f;
    }

    private void holes(LandingFx fx, FxFrame f, State s, int slot, float in, double ku, double kv, float a, int ca, int cb) {
        for (int i = 0; i < s.tiles; ++i) {
            if (!BadSectorStyle.jumping(s, i, slot, in)) continue;
            int face = s.tFace[i];
            double x0 = (float)s.bx[face] + s.tX[i];
            double z0 = (float)s.bz[face] + s.tZ[i];
            double sz = s.tSize[i];
            double y = f.ry((double)s.by[face] + 0.004);
            this.corner(fx, f, x0, z0, ku, kv, 0);
            this.corner(fx, f, x0 + sz, z0, ku, kv, 2);
            this.corner(fx, f, x0 + sz, z0 + sz, ku, kv, 4);
            this.corner(fx, f, x0, z0 + sz, ku, kv, 6);
            int c = ColorUtil.mulAlpha(-16316660, 0.92f * a);
            Vfx.quadUV(Textures.WHITE, this.C[0], y, this.C[1], 0.5, 0.5, c, this.C[2], y, this.C[3], 0.5, 0.5, c, this.C[4], y, this.C[5], 0.5, 0.5, c, this.C[6], y, this.C[7], 0.5, 0.5, c);
            int ea = Glitch.alphaOf(ca, 0.7f * a);
            int eb = Glitch.alphaOf(cb, 0.7f * a);
            for (int e = 0; e < 4; ++e) {
                int p = e * 2;
                int n = (e + 1) % 4 * 2;
                Vfx.flatLine(Textures.WHITE, this.C[p] - this.axes[0] * 0.01, this.C[p + 1] - this.axes[1] * 0.01, this.C[n] - this.axes[0] * 0.01, this.C[n + 1] - this.axes[1] * 0.01, y + 0.001, 0.0168, ea, ea);
                Vfx.flatLine(Textures.WHITE, this.C[p] + this.axes[0] * 0.01, this.C[p + 1] + this.axes[1] * 0.01, this.C[n] + this.axes[0] * 0.01, this.C[n + 1] + this.axes[1] * 0.01, y + 0.001, 0.0168, eb, eb);
            }
        }
    }

    private void corner(LandingFx fx, FxFrame f, double x, double z, double ku, double kv, int at) {
        this.squash(fx, x, z, ku, kv);
        this.C[at] = f.rx(this.q[0]);
        this.C[at + 1] = f.rz(this.q[1]);
    }

    private void jumped(LandingFx fx, FxFrame f, State s, Camera cam, int slot, float in, double ku, double kv, double d, float a, int ca, int cb) {
        RenderState.translucent(true);
        for (int i = 0; i < s.tiles; ++i) {
            if (!BadSectorStyle.jumping(s, i, slot, in)) continue;
            int face = s.tFace[i];
            int seed = slot * 31 + i;
            double up = (0.05 + 0.25 * (double)Glitch.hash(seed, 3)) * (0.5 + 0.5 * (double)in);
            double sx = ((double)Glitch.hash(seed, 5) - 0.5) * 0.5 * (0.4 + 0.6 * (double)in);
            double sz2 = ((double)Glitch.hash(seed, 7) - 0.5) * 0.5 * (0.4 + 0.6 * (double)in);
            double x0 = (double)((float)s.bx[face] + s.tX[i]) + sx;
            double z0 = (double)((float)s.bz[face] + s.tZ[i]) + sz2;
            double size = s.tSize[i];
            double top = (double)s.by[face] + up;
            double y = f.ry(top);
            float fade = a * NearCamera.fade(cam, f.rx(x0 + size * 0.5), y, f.rz(z0 + size * 0.5));
            if (fade <= 0.003f) continue;
            this.corner(fx, f, x0, z0, ku, kv, 0);
            this.corner(fx, f, x0 + size, z0, ku, kv, 2);
            this.corner(fx, f, x0 + size, z0 + size, ku, kv, 4);
            this.corner(fx, f, x0, z0 + size, ku, kv, 6);
            float lx0 = s.tX[i];
            float lz0 = s.tZ[i];
            float lx1 = lx0 + s.tSize[i];
            float lz1 = lz0 + s.tSize[i];
            int b = i * 8;
            float u00 = BadSectorStyle.sub(s.tUv, b, 0, lx0, lz0);
            float v00 = BadSectorStyle.sub(s.tUv, b, 1, lx0, lz0);
            float u10 = BadSectorStyle.sub(s.tUv, b, 0, lx1, lz0);
            float v10 = BadSectorStyle.sub(s.tUv, b, 1, lx1, lz0);
            float u11 = BadSectorStyle.sub(s.tUv, b, 0, lx1, lz1);
            float v11 = BadSectorStyle.sub(s.tUv, b, 1, lx1, lz1);
            float u01 = BadSectorStyle.sub(s.tUv, b, 0, lx0, lz1);
            float v01 = BadSectorStyle.sub(s.tUv, b, 1, lx0, lz1);
            int lit = ColorUtil.shade(s.tTint[i], Math.max(0.25f, fx.light)) | 0xFF000000;
            int ka = Glitch.alphaOf(ColorUtil.multiply(lit, ca), 0.55f * fade);
            int kb = Glitch.alphaOf(ColorUtil.multiply(lit, cb), 0.55f * fade);
            for (int ch = -1; ch <= 1; ch += 2) {
                double ox = this.axes[0] * d * 1.6 * (double)ch;
                double oz = this.axes[1] * d * 1.6 * (double)ch;
                int c = ch < 0 ? ka : kb;
                Vfx.quadUV(s.texture, this.C[0] + ox, y - 0.002, this.C[1] + oz, u00, v00, c, this.C[2] + ox, y - 0.002, this.C[3] + oz, u10, v10, c, this.C[4] + ox, y - 0.002, this.C[5] + oz, u11, v11, c, this.C[6] + ox, y - 0.002, this.C[7] + oz, u01, v01, c);
            }
            int c = ColorUtil.mulAlpha(lit, fade);
            Vfx.quadUV(s.texture, this.C[0], y, this.C[1], u00, v00, c, this.C[2], y, this.C[3], u10, v10, c, this.C[4], y, this.C[5], u11, v11, c, this.C[6], y, this.C[7], u01, v01, c);
            int side = ColorUtil.mulAlpha(ColorUtil.shade(lit, 0.62f) | 0xFF000000, fade);
            double yb = y - 0.0625 * Math.min(1.0, kv + 0.2);
            float[] us = this.edgeU;
            float[] vs = this.edgeV;
            us[0] = u00;
            us[1] = u10;
            us[2] = u11;
            us[3] = u01;
            vs[0] = v00;
            vs[1] = v10;
            vs[2] = v11;
            vs[3] = v01;
            for (int e = 0; e < 4; ++e) {
                int p = e * 2;
                int n = (e + 1) % 4 * 2;
                Vfx.quadUV(s.texture, this.C[p], y, this.C[p + 1], us[e], vs[e], side, this.C[n], y, this.C[n + 1], us[(e + 1) % 4], vs[(e + 1) % 4], side, this.C[n], yb, this.C[n + 1], us[(e + 1) % 4], vs[(e + 1) % 4], side, this.C[p], yb, this.C[p + 1], us[e], vs[e], side);
            }
        }
        RenderState.translucent(false);
    }

    private static float sub(float[] uv, int b, int k, float x, float z) {
        float a = uv[b + k] + (uv[b + 2 + k] - uv[b + k]) * x;
        float c = uv[b + 4 + k] + (uv[b + 6 + k] - uv[b + 4 + k]) * x;
        return a + (c - a) * z;
    }

    private void outlines(LandingFx fx, FxFrame f, State s, int slot, boolean calm, double ku, double kv, double d, float a, int ca, int cb, int cg) {
        int n = Math.min(s.faces, fx.lod ? 13 : 26);
        double reach = Math.max(1.3, s.r * 0.75);
        int ea = Glitch.alphaOf(ca, 0.8f * a);
        int eb = Glitch.alphaOf(cb, 0.8f * a);
        int core = Glitch.alphaOf(cg, 0.45f * a);
        for (int i = 0; i < n; ++i) {
            double mx = (double)s.bx[i] + 0.5;
            double mz = (double)s.bz[i] + 0.5;
            if (Math.hypot(mx - fx.x(), mz - fx.z()) > reach || !calm && Glitch.hash(slot, i * 3 + 11) > 0.62f) continue;
            double y = f.ry((double)s.by[i] + 0.012);
            double jx = calm ? 0.0 : ((double)Glitch.hash(slot, i * 3 + 19) - 0.5) * 0.08;
            double jz = calm ? 0.0 : ((double)Glitch.hash(slot, i * 3 + 23) - 0.5) * 0.08;
            this.corner(fx, f, (double)s.bx[i] + jx, (double)s.bz[i] + jz, ku, kv, 0);
            this.corner(fx, f, (double)(s.bx[i] + 1) + jx, (double)s.bz[i] + jz, ku, kv, 2);
            this.corner(fx, f, (double)(s.bx[i] + 1) + jx, (double)(s.bz[i] + 1) + jz, ku, kv, 4);
            this.corner(fx, f, (double)s.bx[i] + jx, (double)(s.bz[i] + 1) + jz, ku, kv, 6);
            double dd = d * (calm ? 1.0 : 0.6 + 0.8 * (double)Glitch.hash(slot, i * 3 + 13));
            for (int e = 0; e < 4; ++e) {
                if (!calm && Glitch.hash(slot * 4 + e, i * 3 + 17) < 0.25f) continue;
                int p = e * 2;
                int m = (e + 1) % 4 * 2;
                Vfx.flatLine(Textures.WHITE, this.C[p] - this.axes[0] * dd, this.C[p + 1] - this.axes[1] * dd, this.C[m] - this.axes[0] * dd, this.C[m + 1] - this.axes[1] * dd, y, 0.024, ea, ea);
                Vfx.flatLine(Textures.WHITE, this.C[p] + this.axes[0] * dd, this.C[p + 1] + this.axes[1] * dd, this.C[m] + this.axes[0] * dd, this.C[m + 1] + this.axes[1] * dd, y, 0.024, eb, eb);
                Vfx.flatLine(Textures.WHITE, this.C[p], this.C[p + 1], this.C[m], this.C[m + 1], y + 5.0E-4, 0.012, core, core);
            }
        }
    }

    private void streaks(LandingFx fx, FxFrame f, State s, float t, int slot, double ku, double kv, double d, float a, int ca, int cb) {
        double grow = Easing.outCubic(Easing.clamp01(t / (s.jump ? 0.15f : 0.3f)));
        float light = Math.max(0.35f, fx.light);
        block0: for (int i = 0; i < s.streaks; ++i) {
            double ang = s.sAngle[i];
            double cx = Math.cos(ang);
            double cz = Math.sin(ang);
            double px = -cz;
            double pz = cx;
            double len = s.sLen[i] * grow;
            double w = s.sWidth[i];
            for (int j = 0; j < 6; ++j) {
                double mz;
                float sorted = (float)j / 5.0f;
                int base = s.sColor[i] | 0xFF000000;
                int lit = ColorUtil.shade(sorted < 0.5f ? ColorUtil.brighten(base, 0.5f * (1.0f - 2.0f * sorted)) : ColorUtil.shade(base, 1.0f - 0.5f * (2.0f * sorted - 1.0f)), light) | 0xFF000000;
                double r0 = s.sFrom[i] + len * (double)j / 6.0;
                double r1 = s.sFrom[i] + len * (double)(j + 1) / 6.0;
                double shift = ((double)Glitch.hash(slot * 13 + i, j) - 0.5) * w * 0.9;
                double mx = fx.x() + cx * (r0 + r1) * 0.5 + px * shift;
                double gy = BadSectorStyle.groundAt(s, mx, mz = fx.z() + cz * (r0 + r1) * 0.5 + pz * shift);
                if (Double.isNaN(gy)) continue block0;
                double y = f.ry(gy + 0.014 + 4.0E-4 * (double)j);
                float k = a * (1.0f - (float)j / 6.0f) * 0.9f;
                double hw = w * 0.5 * (1.0 - 0.25 * (double)j / 6.0);
                this.corner(fx, f, fx.x() + cx * r0 + px * (shift - hw), fx.z() + cz * r0 + pz * (shift - hw), ku, kv, 0);
                this.corner(fx, f, fx.x() + cx * r1 + px * (shift - hw), fx.z() + cz * r1 + pz * (shift - hw), ku, kv, 2);
                this.corner(fx, f, fx.x() + cx * r1 + px * (shift + hw), fx.z() + cz * r1 + pz * (shift + hw), ku, kv, 4);
                this.corner(fx, f, fx.x() + cx * r0 + px * (shift + hw), fx.z() + cz * r0 + pz * (shift + hw), ku, kv, 6);
                int c = ColorUtil.mulAlpha(lit, k);
                Vfx.quadUV(Textures.WHITE, this.C[0], y, this.C[1], 0.5, 0.5, c, this.C[2], y, this.C[3], 0.5, 0.5, c, this.C[4], y, this.C[5], 0.5, 0.5, c, this.C[6], y, this.C[7], 0.5, 0.5, c);
                int ea = Glitch.alphaOf(ca, 0.6f * k);
                int eb = Glitch.alphaOf(cb, 0.6f * k);
                Vfx.flatLine(Textures.WHITE, this.C[0] - this.axes[0] * d, this.C[1] - this.axes[1] * d, this.C[2] - this.axes[0] * d, this.C[3] - this.axes[1] * d, y + 5.0E-4, 0.0144, ea, ea);
                Vfx.flatLine(Textures.WHITE, this.C[6] + this.axes[0] * d, this.C[7] + this.axes[1] * d, this.C[4] + this.axes[0] * d, this.C[5] + this.axes[1] * d, y + 5.0E-4, 0.0144, eb, eb);
            }
        }
    }

    private void glyphs(LandingFx fx, FxFrame f, State s, int slot, boolean calm, double ku, double kv, double d, float a, int ca, int cb, int cg) {
        int tex = Glitch.atlas();
        for (int i = 0; i < s.glyphs; ++i) {
            double jz;
            double gz;
            double jx;
            double gx;
            double gy;
            CharSequence str;
            if (!calm && Glitch.hash(slot, i * 5 + 71) > 0.68f || (str = this.glyphText(s.gPick[i])) == null || str.length() == 0 || Double.isNaN(gy = BadSectorStyle.groundAt(s, gx = s.gX[i] + (jx = calm ? 0.0 : ((double)Glitch.hash(slot, i * 5 + 73) - 0.5) * 0.08), gz = s.gZ[i] + (jz = calm ? 0.0 : ((double)Glitch.hash(slot, i * 5 + 75) - 0.5) * 0.08)))) continue;
            this.squash(fx, gx, gz, ku, kv);
            double gh = s.gH[i];
            double width = Glitch.textWidth(str) * gh;
            this.plane.set(f.rx(this.q[0]), f.ry(gy + 0.016), f.rz(this.q[1]), this.axes[0] * ku, 0.0, this.axes[1] * ku, this.axes[2] * kv, 0.0, this.axes[3] * kv);
            this.plane.splitText(tex, str, -width * 0.5, -gh * 0.3, gh, d * 1.2, Glitch.alphaOf(ca, 0.7f * a), Glitch.alphaOf(cb, 0.7f * a), Glitch.alphaOf(cg, 0.95f * a));
        }
    }

    private CharSequence glyphText(int pick) {
        switch (this.glyphSet.get()) {
            case HEX: {
                this.hexText.setLength(0);
                this.hexText.append('0').append('x').append(HEX_DIGITS.charAt(pick % 16)).append(HEX_DIGITS.charAt(pick / 16 % 16));
                return this.hexText;
            }
            case BLOCKS: {
                return BLOCKS[pick % BLOCKS.length];
            }
            case CUSTOM: {
                return this.text.get();
            }
        }
        return ERRORS[pick % ERRORS.length];
    }

    private void lineCore(LandingFx fx, FxFrame f, State s, float o, double ku, boolean calm, int cg, float alpha) {
        float k = BadSectorStyle.lineStrength(o) * (calm ? 0.45f : 1.0f) * alpha;
        if (k <= 0.003f) {
            return;
        }
        RenderState.decal(true);
        RenderState.translucent(false);
        this.drawLine(fx, f, s, Textures.LINE_CORE, s.r * ku, 0.05, Glitch.alphaOf(cg, k));
        RenderState.decal(false);
    }

    private void line(LandingFx fx, FxFrame f, State s, float o, double ku, boolean calm, int ca, int cb, int cg, float alpha) {
        float dot;
        if (s.jump || calm) {
            return;
        }
        float k = BadSectorStyle.lineStrength(o) * alpha;
        if (k > 0.003f) {
            RenderState.decal(true);
            this.drawLine(fx, f, s, Textures.LINE_GLOW, s.r * ku, 0.34, Glitch.alphaOf(ColorUtil.lerp(ca, cb, 0.5f), 0.55f * k));
            this.drawLine(fx, f, s, Textures.LINE_GLOW, s.r * ku, 0.14, Glitch.alphaOf(cg, 0.8f * k));
            RenderState.decal(false);
        }
        if ((dot = Glitch.crtDot(o) * alpha) > 0.003f) {
            double gy = BadSectorStyle.groundAt(s, fx.x(), fx.z());
            double y = Double.isNaN(gy) ? fx.y() : gy;
            Vfx.sprite(Textures.GLOW, f.rx(fx.x()), f.ry(y + 0.06), f.rz(fx.z()), 0.5 * Math.sqrt(s.r / 2.5), 0.0f, Glitch.alphaOf(cg, 0.9f * dot));
        }
    }

    private static float lineStrength(float o) {
        return Easing.smoothstep(0.2f, 0.5f, o) * (1.0f - Easing.smoothstep(0.8f, 0.92f, o));
    }

    private void drawLine(LandingFx fx, FxFrame f, State s, int tex, double half, double width, int col) {
        if (half <= 0.01) {
            return;
        }
        int parts = Math.max(2, (int)Math.ceil(half * 4.0));
        for (int p = 0; p < parts; ++p) {
            double a0 = -half + 2.0 * half * (double)p / (double)parts;
            double a1 = -half + 2.0 * half * (double)(p + 1) / (double)parts;
            double am = (a0 + a1) * 0.5;
            double gy = BadSectorStyle.groundAt(s, fx.x() + this.axes[0] * am, fx.z() + this.axes[1] * am);
            if (Double.isNaN(gy)) continue;
            Vfx.flatLine(tex, f.rx(fx.x() + this.axes[0] * a0), f.rz(fx.z() + this.axes[1] * a0), f.rx(fx.x() + this.axes[0] * a1), f.rz(fx.z() + this.axes[1] * a1), f.ry(gy + 0.018), width, col, col);
        }
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.styleTime();
        float o = BadSectorStyle.out(fx, s);
        String phase = s.jump ? (t < 0.25f ? "a short burst" : (t < 0.36f ? "fading" : "gone")) : (t < 0.5f ? "glitching" : (o < 0.55f ? "collapsing into a line" : (o < 1.0f ? "switching off" : "gone")));
        return String.format(Locale.ROOT, "%s; radius %.2f, %d tops, %d tiles, %d streaks, %d glyphs (%s), %s, glitch %.2f, line %.2f x %.2f; reduce flashing %s; fall %.1f (x%.2f)%s; %s, light %.2f", phase, s.r, s.faces, this.tiles.get() ? s.tiles : 0, this.streaks.get() ? s.streaks : 0, this.glyphs.get() ? s.glyphs : 0, this.glyphSet.get().displayName(), s.texture == Textures.STONE ? "stone picture" : "block pictures", Float.valueOf(BadSectorStyle.glitch(fx, s)), Float.valueOf(Glitch.crtHeight(o)), Float.valueOf(Glitch.crtWidth(o)), Glitch.reduceFlashing() ? "on" : "off", Float.valueOf(fx.land.fallHeight), Float.valueOf(fx.land.fallScale), s.jump ? ", a jump" : "", fx.lod ? "far" : "near", Float.valueOf(fx.light));
    }

    private static final class State {
        boolean jump;
        double r;
        int faces;
        final int[] bx = new int[260];
        final int[] bz = new int[260];
        final float[] by = new float[260];
        int span;
        int cx;
        int cz;
        float[] grid;
        int texture;
        int tiles;
        int streaks;
        int glyphs;
        final int[] tFace = new int[28];
        final int[] tTint = new int[28];
        final float[] tX = new float[28];
        final float[] tZ = new float[28];
        final float[] tSize = new float[28];
        final float[] tUv = new float[224];
        final double[] sAngle = new double[22];
        final double[] sFrom = new double[22];
        final double[] sLen = new double[22];
        final double[] sWidth = new double[22];
        final int[] sColor = new int[22];
        final double[] gX = new double[8];
        final double[] gZ = new double[8];
        final double[] gH = new double[8];
        final int[] gPick = new int[8];

        private State() {
        }
    }
}


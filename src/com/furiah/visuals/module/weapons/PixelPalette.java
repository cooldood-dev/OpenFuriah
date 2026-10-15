/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.PixelModel;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.setting.ColorSetting;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

final class PixelPalette {
    static final int W = 128;
    static final int H = 48;
    static final int ROW_FLAGS = 1;
    static final int ROW_HUES = 2;
    static final int ROW_PURPLE = 12;
    static final int ROW_STAR = 13;
    static final int ROW_COLD = 14;
    static final int ROW_MOON = 15;
    static final int ROW_ALONG = 16;
    static final int ALONG = 32;
    static final int PLAIN = 0;
    static final int BRUSHED = 1;
    static final int DAMASCUS = 2;
    static final int NEBULA = 3;
    static final int PRISM = 4;
    static final int OBSIDIAN = 5;
    static final int VOID = 6;
    static final int HARD_LIGHT = 7;
    static final int ICE = 8;
    static final int INFERNAL = 9;
    static final int BONE = 10;
    static final int DRAGONSCALE = 11;
    static final int MOONSILVER = 12;
    static final int LIVING_WOOD = 13;
    static final int[] STEEL = new int[]{1975088, 4871270, 9082278, 12831702, 15922416};
    static final int[] STEEL_EDGE = new int[]{4871270, 9082278, 12831702, 0xE6EAEE, 0xFFFFFF};
    static final int[] BRUSHED_RAMP = new int[]{0x232833, 5266026, 9213604, 12371150, 0xE2E6E6};
    static final int[] BRUSHED_EDGE = new int[]{5266026, 9213604, 12371150, 14541542, 0xF4F6F6};
    static final int[] DAMASCUS_RAMP = new int[]{1842982, 4080976, 6910591, 10134447, 13226200};
    static final int[] DAMASCUS_EDGE = new int[]{4080976, 6910591, 10134447, 13226200, 15659508};
    static final int[] BLACKENED_RAMP = new int[]{658190, 1382171, 0x22252B, 3224893, 4541011};
    static final int[] BLACKENED_EDGE = new int[]{4871270, 8160918, 11450308, 14015459, 15791093};
    static final int[] GOLD_RAMP = new int[]{3874566, 8145424, 13143592, 15581779, 16773286};
    static final int[] GOLD_EDGE = new int[]{8145424, 13143592, 15581779, 16770442, 16776160};
    static final int[][] NEBULA_STEPS = new int[][]{{854566, 2168920, 3746698, 5851326, 9208036}, {1313326, 3282538, 5448860, 8013002, 11306220}, {1837106, 4723310, 7479460, 10372814, 13404910}, {2623530, 6557792, 10362510, 13518516, 15764186}};
    static final int[] NEBULA_STAR = new int[]{10259696, 13154559, 15787263, 0xFFF4FC, 0xFFFFFF};
    static final int[] PRISM_HUES = new int[]{15216714, 15764004, 15258682, 3984234, 3065056, 8019184};
    static final int[] OBSIDIAN_RAMP = new int[]{328712, 854802, 1578271, 2498865, 3682375};
    static final int[] OBSIDIAN_EDGE = new int[]{1578271, 3024960, 4865894, 8023200, 12101864};
    static final int[] OBSIDIAN_PURPLE = new int[]{2034234, 3806310, 6038176, 9193174, 12486911};
    static final int[] VOID_RAMP = new int[]{393996, 1050656, 1838646, 2889296, 4333678};
    static final int[] YEW_RAMP = new int[]{3808272, 6961692, 10641964, 13604432, 15781004};
    static final int[] YEW_EDGE = new int[]{6961692, 10641964, 13604432, 15582590, 16772548};
    static final int[] INFERNAL_RAMP = new int[]{3803654, 8001032, 12728846, 15757340, 16756800};
    static final int[] INFERNAL_EDGE = new int[]{12728846, 15757340, 16752688, 16765040, 0xFFF0C0};
    static final int[] BONE_RAMP = new int[]{5917238, 9206366, 12759182, 14866104, 16183518};
    static final int[] BONE_EDGE = new int[]{9206366, 12759182, 14866104, 16183518, 0xFFFDF4};
    static final int[] CRIMSON_RAMP = new int[]{2753544, 5506830, 9047576, 12065828, 14696506};
    static final int[] CRIMSON_EDGE = new int[]{9047576, 12852256, 15740970, 16738898, 16756890};
    static final int[] SAPPHIRE_RAMP = new int[]{397358, 925784, 1718926, 3038400, 5932774};
    static final int[] SAPPHIRE_EDGE = new int[]{5932774, 9352434, 12375802, 14478079, 0xF4FAFF};
    static final int[] DRAGONSCALE_RAMP = new int[]{2885638, 6033424, 9575446, 12858910, 15493684};
    static final int[] MOONSILVER_RAMP = new int[]{2765896, 6057094, 10267328, 13424356, 15922940};
    static final int[] MOONSILVER_EDGE = new int[]{6057094, 10267328, 13424356, 0xE8EEF8, 0xFFFFFF};
    static final float MOON_STARS = 0.94f;
    static final int[] LIVING_RAMP = new int[]{1970696, 3810324, 5913122, 8016948, 10121288};
    static final int[] LIVING_MOSS = new int[]{1980942, 3432474, 5147174, 7254068, 10146906};
    static final float LIVING_MOSS_AT = 0.86f;
    static final float LIVING_CRACKS = 0.965f;
    static final int[] CHAIN = new int[]{1447963, 2764082, 4540751, 6843764, 9541280};
    final int[] texels = new int[6144];
    private int texture = -1;
    private final ByteBuffer upload = BufferUtils.createByteBuffer((int)24576);
    private boolean dirty = true;
    private int builtVersion = Integer.MIN_VALUE;
    private long builtFrame = Long.MIN_VALUE;
    private WeaponOptions.Finish builtFinish;
    boolean animated;
    int pattern;
    int handle;
    boolean edgeGlows;

    PixelPalette() {
    }

    void update(WeaponDef def, PixelModel model, WeaponSettings s, WeaponOptions.Finish finish, long frame) {
        int version;
        int n = version = s != null ? s.version() : 0;
        if (!(version != this.builtVersion || finish != this.builtFinish || this.animated && frame != this.builtFrame)) {
            return;
        }
        this.build(def, model, s, finish, ColorSetting.clock());
        this.builtVersion = version;
        this.builtFinish = finish;
        this.builtFrame = frame;
    }

    void build(WeaponDef def, PixelModel model, WeaponSettings s, WeaponOptions.Finish finish, double time) {
        int handleColor;
        Arrays.fill(this.texels, 0);
        this.animated = false;
        this.pattern = PixelPalette.patternOf(finish);
        this.edgeGlows = finish == WeaponOptions.Finish.VOID || finish == WeaponOptions.Finish.HARD_LIGHT || finish == WeaponOptions.Finish.INFERNAL;
        WeaponOptions.HandleMaterial handleMat = s != null && s.handleMaterial != null ? s.handleMaterial.get() : WeaponOptions.HandleMaterial.of(def.handleMaterial);
        this.handle = handleMat.code;
        int n = handleColor = s != null && s.handleColor != null ? s.handleColor.getColor(0.5f, time) : def.handleColor;
        if (handleMat == WeaponOptions.HandleMaterial.METAL) {
            handleColor = PixelPalette.desaturate(handleColor, 0.75f);
        }
        int[] metal = Ramps.around(def.metalColor);
        int[] handleRamp = Ramps.around(handleColor);
        ColorSetting accent = s != null ? s.accent : null;
        ColorSetting paint = s != null ? s.paint : null;
        this.animated = PixelPalette.moving(accent) || finish == WeaponOptions.Finish.PAINTED && PixelPalette.moving(paint) || s != null && s.handleColor != null && PixelPalette.moving(s.handleColor);
        for (int a = 0; a < 32; ++a) {
            float pos = (float)a / 31.0f;
            int row = 16 + a;
            int acc = accent != null ? accent.getColor(pos, time) : def.accentColor;
            int[] accentRamp = Ramps.around(acc);
            int[][] blade = PixelPalette.bladeRamps(finish, pos, paint, time, accentRamp);
            this.put(row, 0, blade[0]);
            this.put(row, 1, blade[1]);
            this.put(row, 2, metal);
            this.put(row, 3, handleRamp);
            this.put(row, 4, accentRamp);
            this.put(row, 5, Ramps.energy(acc));
            this.put(row, 6, accentRamp);
            this.put(row, 7, CHAIN);
            for (int f = 0; f < 16; ++f) {
                PixelModel.Fixed x = model.fixed[f];
                if (x == null) continue;
                this.put(row, PixelModel.MATERIAL_NAMES.length + f, x.shades != null ? x.shades : Ramps.around(x.color));
            }
        }
        System.arraycopy(this.texels, 4096, this.texels, 0, 128);
        for (int h = 0; h < 6; ++h) {
            int[] r = Ramps.around(PRISM_HUES[h]);
            this.put(2 + h, 0, r);
            this.put(2 + h, 1, PixelPalette.shiftUp(r, PRISM_HUES[(h + 1) % 6]));
        }
        this.put(12, 0, OBSIDIAN_PURPLE);
        this.put(12, 1, OBSIDIAN_PURPLE);
        this.put(13, 0, NEBULA_STAR);
        this.put(13, 1, NEBULA_STAR);
        this.put(14, 0, BLACKENED_RAMP);
        this.put(14, 1, BLACKENED_EDGE);
        int[] moon = Ramps.energy(accent != null ? accent.getColor(0.5f, time) : def.accentColor);
        this.put(15, 0, moon);
        this.put(15, 1, moon);
        for (int slot = 1; slot < PixelModel.SLOTS && slot < 128; ++slot) {
            boolean glow;
            int mat = PixelModel.material(slot);
            int shade = PixelModel.shade(slot);
            PixelModel.Fixed f = mat >= PixelModel.MATERIAL_NAMES.length ? model.fixed[mat - PixelModel.MATERIAL_NAMES.length] : null;
            boolean bl = glow = mat == 5 || f != null && f.glow || mat == 1 && this.edgeGlows || (finish == WeaponOptions.Finish.HARD_LIGHT || finish == WeaponOptions.Finish.INFERNAL) && mat == 0;
            float alpha = f != null ? f.alpha : (finish == WeaponOptions.Finish.ICE && (mat == 0 || mat == 1) ? 0.62f : 1.0f);
            this.texels[128 + slot] = (glow ? 255 : 0) << 24 | Math.round(alpha * 255.0f) << 16 | mat << 8 | shade;
        }
        this.dirty = true;
    }

    private static int[][] bladeRamps(WeaponOptions.Finish finish, float pos, ColorSetting paint, double time, int[] accentRamp) {
        switch (finish) {
            case STEEL_BRUSHED: {
                return new int[][]{BRUSHED_RAMP, BRUSHED_EDGE};
            }
            case DAMASCUS: {
                return new int[][]{DAMASCUS_RAMP, DAMASCUS_EDGE};
            }
            case BLACKENED: {
                return new int[][]{BLACKENED_RAMP, BLACKENED_EDGE};
            }
            case GOLD: {
                return new int[][]{GOLD_RAMP, GOLD_EDGE};
            }
            case NEBULA: {
                int[] step = NEBULA_STEPS[Math.min(3, (int)(pos * 4.0f))];
                return new int[][]{step, PixelPalette.shiftUp(step, 16771322)};
            }
            case PRISM: {
                return new int[][]{Ramps.around(PRISM_HUES[0]), Ramps.around(PRISM_HUES[1])};
            }
            case OBSIDIAN: {
                return new int[][]{OBSIDIAN_RAMP, OBSIDIAN_EDGE};
            }
            case PAINTED: {
                int c = paint != null ? paint.getColor(pos, time) : 16732120;
                int[] r = Ramps.around(c);
                return new int[][]{r, PixelPalette.shiftUp(r, 0xFFFFFF)};
            }
            case VOID: {
                return new int[][]{VOID_RAMP, accentRamp};
            }
            case HARD_LIGHT: {
                return new int[][]{Ramps.energy(accentRamp[2]), Ramps.energy(accentRamp[2])};
            }
            case ICE: {
                return new int[][]{{4090506, 7316680, 11064558, 13954810, 0xF4FCFF}, {7316680, 11064558, 13954810, 0xF4FCFF, 0xFFFFFF}};
            }
            case YEW: {
                return new int[][]{YEW_RAMP, YEW_EDGE};
            }
            case INFERNAL: {
                return new int[][]{INFERNAL_RAMP, INFERNAL_EDGE};
            }
            case BONE: {
                return new int[][]{BONE_RAMP, BONE_EDGE};
            }
            case CRIMSON: {
                return new int[][]{CRIMSON_RAMP, CRIMSON_EDGE};
            }
            case SAPPHIRE: {
                return new int[][]{SAPPHIRE_RAMP, SAPPHIRE_EDGE};
            }
            case DRAGONSCALE: {
                return new int[][]{DRAGONSCALE_RAMP, GOLD_EDGE};
            }
            case MOONSILVER: {
                return new int[][]{MOONSILVER_RAMP, MOONSILVER_EDGE};
            }
            case LIVING_WOOD: {
                return new int[][]{LIVING_RAMP, LIVING_MOSS};
            }
        }
        return new int[][]{STEEL, STEEL_EDGE};
    }

    static int patternOf(WeaponOptions.Finish f) {
        switch (f) {
            case STEEL_BRUSHED: 
            case YEW: {
                return 1;
            }
            case DAMASCUS: {
                return 2;
            }
            case NEBULA: {
                return 3;
            }
            case PRISM: {
                return 4;
            }
            case OBSIDIAN: {
                return 5;
            }
            case VOID: {
                return 6;
            }
            case HARD_LIGHT: {
                return 7;
            }
            case ICE: {
                return 8;
            }
            case INFERNAL: {
                return 9;
            }
            case BONE: {
                return 10;
            }
            case DRAGONSCALE: {
                return 11;
            }
            case MOONSILVER: {
                return 12;
            }
            case LIVING_WOOD: {
                return 13;
            }
        }
        return 0;
    }

    private static boolean moving(ColorSetting c) {
        return c != null && c.getEffectiveMode() != ColorSetting.Mode.STATIC;
    }

    private static int[] shiftUp(int[] r, int top) {
        return new int[]{r[1], r[2], r[3], r[4], top & 0xFFFFFF};
    }

    private void put(int row, int material, int[] ramp) {
        for (int k = 0; k < 5; ++k) {
            int slot = PixelModel.slot(material, k);
            if (slot >= 128) continue;
            this.texels[row * 128 + slot] = 0xFF000000 | ramp[k];
        }
    }

    private static int desaturate(int c, float by) {
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int b = c & 0xFF;
        int l = (r * 3 + g * 6 + b) / 10;
        return (int)((float)r + (float)(l - r) * by) << 16 | (int)((float)g + (float)(l - g) * by) << 8 | (int)((float)b + (float)(l - b) * by);
    }

    int texture() {
        if (this.texture < 0) {
            this.texture = TextureUtil.func_110996_a();
            GlStateManager.func_179144_i((int)this.texture);
            GL11.glTexParameteri((int)3553, (int)10241, (int)9728);
            GL11.glTexParameteri((int)3553, (int)10240, (int)9728);
            GL11.glTexParameteri((int)3553, (int)10242, (int)10496);
            GL11.glTexParameteri((int)3553, (int)10243, (int)10496);
            this.fill();
            GL11.glTexImage2D((int)3553, (int)0, (int)32856, (int)128, (int)48, (int)0, (int)6408, (int)5121, (ByteBuffer)this.upload);
            this.dirty = false;
        } else if (this.dirty) {
            GlStateManager.func_179144_i((int)this.texture);
            this.fill();
            GL11.glTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)128, (int)48, (int)6408, (int)5121, (ByteBuffer)this.upload);
            this.dirty = false;
        }
        return this.texture;
    }

    private void fill() {
        this.upload.clear();
        for (int c : this.texels) {
            this.upload.put((byte)(c >> 16)).put((byte)(c >> 8)).put((byte)c).put((byte)(c >>> 24));
        }
        this.upload.flip();
    }

    void delete() {
        if (this.texture >= 0) {
            TextureUtil.func_147942_a((int)this.texture);
            this.texture = -1;
        }
        this.builtVersion = Integer.MIN_VALUE;
    }

    int color(int slot, int px, int py, int pz, int axis, boolean edge, boolean front, float along, float wear, int seed) {
        int row;
        int k;
        int shade;
        int mat;
        block31: {
            int v;
            int u;
            block30: {
                if (slot <= 0 || slot >= 128) {
                    return 0;
                }
                int flags = this.texels[128 + slot];
                mat = flags >> 8 & 0xFF;
                k = shade = flags & 0xFF;
                row = 16 + Math.max(0, Math.min(31, (int)(along * 32.0f)));
                u = axis == 2 ? px : (axis == 0 ? pz : px);
                int n = v = axis == 1 ? pz : py;
                if (mat != 0 && mat != 1) break block30;
                switch (this.pattern) {
                    case 1: {
                        if (PixelPalette.hash(px * 7 + pz, PixelPalette.floorDiv(py, 4), 11) > 0.72f) {
                            ++k;
                            break;
                        }
                        break block31;
                    }
                    case 2: {
                        int wave = py + Math.round(1.6f * (float)Math.sin((double)px * 0.9 + (double)py * 0.25));
                        if (PixelPalette.floorMod(PixelPalette.floorDiv(wave, 2), 2) == 1) {
                            --k;
                            break;
                        }
                        break block31;
                    }
                    case 3: {
                        if (mat == 0 && front && PixelPalette.hash(px, py * 31 + pz, 23) > 0.965f) {
                            row = 13;
                            k = 4;
                            break;
                        }
                        break block31;
                    }
                    case 4: {
                        row = 2 + PixelPalette.floorMod(PixelPalette.floorDiv(u + v, 3), 6);
                        break;
                    }
                    case 5: {
                        if (k >= 3 || PixelPalette.hash(px, py * 31 + pz, 29) > 0.93f) {
                            row = 12;
                            break;
                        }
                        break block31;
                    }
                    case 9: {
                        if (PixelPalette.floorMod(py + PixelPalette.floorDiv(px, 2) + (int)(PixelPalette.hash(px, 0, 83) * 3.0f), 7) == 0) {
                            ++k;
                            break;
                        }
                        break block31;
                    }
                    case 10: {
                        if (mat == 0 && PixelPalette.hash(px - py, PixelPalette.floorDiv(px + py, 4), 91) > 0.93f) {
                            --k;
                            break;
                        }
                        break block31;
                    }
                    case 11: {
                        if (mat == 0) {
                            k += PixelPalette.scaleShade(px, py);
                            break;
                        }
                        break block31;
                    }
                    case 12: {
                        float h = PixelPalette.hash(px, py * 31 + pz, 37);
                        if (mat == 0 && front && h > 0.94f) {
                            row = 15;
                            k = h > 0.975f ? 4 : 3;
                            break;
                        }
                        break block31;
                    }
                    case 13: {
                        if (mat == 0) {
                            float clump;
                            if (PixelPalette.hash(px + pz - py, PixelPalette.floorDiv(py, 3), 53) > 0.78f) {
                                ++k;
                            }
                            if ((clump = PixelPalette.hash(PixelPalette.floorDiv(px, 2) + pz * 3, PixelPalette.floorDiv(py, 2), 61)) > 0.86f) {
                                return this.texels[row * 128 + PixelModel.slot(1, clump > 0.93f ? 3 : 2)];
                            }
                            if (front && PixelPalette.hash(px, py * 31 + pz, 67) > 0.965f) {
                                row = 15;
                                k = 2;
                                break;
                            }
                        }
                        break block31;
                    }
                }
                break block31;
            }
            if (mat == 3) {
                k += PixelPalette.handleShade(this.handle, u, v);
            }
        }
        if (edge && wear > 0.0f && (mat == 0 || mat == 1 || mat == 2)) {
            float h = PixelPalette.hash(px * 13 + pz, py, 41 + seed);
            if (h < wear * 0.35f) {
                ++k;
            } else if (h > 1.0f - wear * 0.12f) {
                k = 0;
            }
        }
        k = Math.max(0, Math.min(4, k));
        return this.texels[row * 128 + slot - shade + k];
    }

    static int scaleShade(int px, int py) {
        int row = PixelPalette.floorDiv(py, 2);
        int lx = PixelPalette.floorMod(px + (PixelPalette.floorMod(row, 2) == 1 ? 2 : 0), 4);
        if (PixelPalette.floorMod(py, 2) == 0) {
            return lx == 1 || lx == 2 ? 1 : 0;
        }
        return lx == 0 ? -1 : 0;
    }

    static int handleShade(int material, int u, int v) {
        switch (material) {
            case 1: {
                return PixelPalette.floorMod(u + v, 3) == 0 ? -1 : 0;
            }
            case 2: {
                return PixelPalette.hash(u, PixelPalette.floorDiv(v, 3), 5) > 0.68f ? -1 : 0;
            }
            case 3: {
                return PixelPalette.floorMod(v, 2) == 0 ? -1 : 0;
            }
            case 4: {
                return PixelPalette.floorMod(u + v, 4) == 0 || PixelPalette.floorMod(u - v, 4) == 0 ? -1 : 1;
            }
        }
        return PixelPalette.floorMod(u + v, 2) == 0 ? 0 : -1;
    }

    static int floorDiv(int a, int b) {
        return Math.floorDiv(a, b);
    }

    static int floorMod(int a, int b) {
        return Math.floorMod(a, b);
    }

    static float hash(int x, int y, int seed) {
        float px = PixelPalette.fract((float)x * 443.8975f);
        float py = PixelPalette.fract((float)y * 397.2973f);
        float pz = PixelPalette.fract((float)seed * 491.1871f);
        float d = px * (py + 19.19f) + py * (pz + 19.19f) + pz * (px + 19.19f);
        px = PixelPalette.fract(PixelPalette.fract(px + d) * 443.8975f);
        py = PixelPalette.fract(PixelPalette.fract(py + d) * 397.2973f);
        pz = PixelPalette.fract(PixelPalette.fract(pz + d) * 491.1871f);
        d = px * (py + 19.19f) + py * (pz + 19.19f) + pz * (px + 19.19f);
        return PixelPalette.fract(((px += d) + (py += d)) * (pz += d));
    }

    private static float fract(float v) {
        return v - (float)Math.floor(v);
    }

    static final class Ramps {
        private static final double COOL = Math.atan2(-0.312, -0.032);
        private static final double WARM = Math.atan2(0.199, -0.071);
        private static final double[] DL = new double[]{-0.22, -0.11, 0.0, 0.1, 0.2};
        private static final double[] CHROMA = new double[]{0.85, 1.05, 1.0, 0.9, 0.62};
        private static final Map<Integer, int[]> CACHE = new HashMap<Integer, int[]>();

        Ramps() {
        }

        static int[] around(int rgb) {
            int[] c = CACHE.get(rgb &= 0xFFFFFF);
            if (c == null) {
                if (CACHE.size() > 4096) {
                    CACHE.clear();
                }
                c = Ramps.compute(rgb);
                CACHE.put(rgb, c);
            }
            return c;
        }

        static int[] energy(int rgb) {
            int[] r = (int[])Ramps.around(rgb).clone();
            r[4] = Ramps.mix(r[4], 0xFFFFFF, 0.7f);
            r[3] = Ramps.mix(r[3], 0xFFFFFF, 0.35f);
            return r;
        }

        private static int[] compute(int rgb) {
            double[] lab = Ramps.lab(rgb);
            double l = lab[0];
            double c = Math.hypot(lab[1], lab[2]);
            double h = Math.atan2(lab[2], lab[1]);
            double contrast = 0.5 + l;
            int[] out = new int[5];
            for (int k = 0; k < 5; ++k) {
                double ck;
                double hk;
                double target;
                double lk = Math.max(0.05, Math.min(0.97, l + DL[k] * contrast));
                double shift = k < 2 ? (double)(2 - k) / 2.0 : (double)(k - 2) / 2.0;
                double d = target = k < 2 ? COOL : WARM;
                if (c < 0.02) {
                    hk = target;
                    ck = c + 0.012 * shift;
                } else {
                    double d2 = Math.atan2(Math.sin(target - h), Math.cos(target - h));
                    hk = h + Math.max(-0.26 * shift, Math.min(0.26 * shift, d2));
                    ck = c * CHROMA[k];
                }
                out[k] = Ramps.fromLab(lk, ck * Math.cos(hk), ck * Math.sin(hk));
            }
            out[2] = rgb;
            return out;
        }

        static int mix(int a, int b, float t) {
            int r = (int)((float)(a >> 16 & 0xFF) + (float)((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * t);
            int g = (int)((float)(a >> 8 & 0xFF) + (float)((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * t);
            int bl = (int)((float)(a & 0xFF) + (float)((b & 0xFF) - (a & 0xFF)) * t);
            return r << 16 | g << 8 | bl;
        }

        static double[] lab(int rgb) {
            double r = Ramps.lin((double)(rgb >> 16 & 0xFF) / 255.0);
            double g = Ramps.lin((double)(rgb >> 8 & 0xFF) / 255.0);
            double b = Ramps.lin((double)(rgb & 0xFF) / 255.0);
            double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
            double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
            double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
            return new double[]{0.2104542553 * l + 0.793617785 * m - 0.0040720468 * s, 1.9779984951 * l - 2.428592205 * m + 0.4505937099 * s, 0.0259040371 * l + 0.7827717662 * m - 0.808675766 * s};
        }

        static int fromLab(double ll, double a, double bb) {
            double l = ll + 0.3963377774 * a + 0.2158037573 * bb;
            double m = ll - 0.1055613458 * a - 0.0638541728 * bb;
            double s = ll - 0.0894841775 * a - 1.291485548 * bb;
            l = l * l * l;
            m = m * m * m;
            s = s * s * s;
            return Ramps.ch(4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s) << 16 | Ramps.ch(-1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s) << 8 | Ramps.ch(-0.0041960863 * l - 0.7034186147 * m + 1.707614701 * s);
        }

        private static double lin(double c) {
            return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
        }

        private static int ch(double c) {
            return (int)Math.round(((c = Math.max(0.0, Math.min(1.0, c))) <= 0.0031308 ? c * 12.92 : 1.055 * Math.pow(c, 0.4166666666666667) - 0.055) * 255.0);
        }
    }
}


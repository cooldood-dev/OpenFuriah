/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockSnow
 *  net.minecraft.block.material.MapColor
 *  net.minecraft.block.material.Material
 *  net.minecraft.block.properties.IProperty
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.init.Blocks
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.World
 */
package com.furiah.visuals.fx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public final class Terrain {
    private static final List<AxisAlignedBB> BOXES = new ArrayList<AxisAlignedBB>();

    private Terrain() {
    }

    private static double topAt(World w, BlockPos pos, double x, double z) {
        IBlockState state = w.func_180495_p(pos);
        Block block = state.func_177230_c();
        if (block.func_149688_o() == Material.field_151579_a) {
            return Double.NaN;
        }
        if (block == Blocks.field_150431_aC) {
            return (double)pos.func_177956_o() + (double)((Integer)state.func_177229_b((IProperty)BlockSnow.field_176315_a)).intValue() * 0.125;
        }
        BOXES.clear();
        AxisAlignedBB probe = new AxisAlignedBB(x - 0.02, (double)pos.func_177956_o() - 0.01, z - 0.02, x + 0.02, (double)pos.func_177956_o() + 1.6, z + 0.02);
        try {
            block.func_180638_a(w, pos, state, probe, BOXES, null);
        }
        catch (RuntimeException e) {
            return Double.NaN;
        }
        double top = Double.NaN;
        for (int i = 0; i < BOXES.size(); ++i) {
            double maxY = Terrain.BOXES.get((int)i).field_72337_e;
            if (!Double.isNaN(top) && !(maxY > top)) continue;
            top = maxY;
        }
        return top;
    }

    public static double surfaceAt(World w, double x, double z, double refY, double up, double down) {
        if (w == null) {
            return refY;
        }
        int bx = (int)Math.floor(x);
        int bz = (int)Math.floor(z);
        int top = (int)Math.floor(refY + up);
        int bottom = (int)Math.floor(refY - down) - 1;
        for (int y = top; y >= bottom; --y) {
            double h = Terrain.topAt(w, new BlockPos(bx, y, bz), x, z);
            if (Double.isNaN(h)) continue;
            if (h > refY + up + 0.001) {
                return Double.NaN;
            }
            return h >= refY - down - 0.001 ? h : Double.NaN;
        }
        return Double.NaN;
    }

    public static double standingSurface(World w, double minX, double minZ, double maxX, double maxZ, double feetY) {
        if (w == null) {
            return feetY;
        }
        double best = Double.NaN;
        int x0 = (int)Math.floor(minX + 0.001);
        int x1 = (int)Math.floor(maxX - 0.001);
        int z0 = (int)Math.floor(minZ + 0.001);
        int z1 = (int)Math.floor(maxZ - 0.001);
        int yTop = (int)Math.floor(feetY + 0.2);
        int yBottom = (int)Math.floor(feetY - 0.7);
        for (int bx = x0; bx <= x1; ++bx) {
            block1: for (int bz = z0; bz <= z1; ++bz) {
                double sx = Math.max(minX, Math.min(maxX, (double)bx + 0.5));
                double sz = Math.max(minZ, Math.min(maxZ, (double)bz + 0.5));
                for (int y = yTop; y >= yBottom; --y) {
                    BlockPos pos = new BlockPos(bx, y, bz);
                    double h = Terrain.topAtFootprint(w, pos, minX, minZ, maxX, maxZ);
                    if (Double.isNaN(h)) {
                        h = Terrain.topAt(w, pos, sx, sz);
                    }
                    if (Double.isNaN(h) || !(h <= feetY + 0.2) || !(h >= feetY - 0.7)) continue;
                    if (!Double.isNaN(best) && !(h > best)) continue block1;
                    best = h;
                    continue block1;
                }
            }
        }
        return best;
    }

    private static double topAtFootprint(World w, BlockPos pos, double minX, double minZ, double maxX, double maxZ) {
        IBlockState state = w.func_180495_p(pos);
        Block block = state.func_177230_c();
        if (block.func_149688_o() == Material.field_151579_a) {
            return Double.NaN;
        }
        if (block == Blocks.field_150431_aC) {
            return (double)pos.func_177956_o() + (double)((Integer)state.func_177229_b((IProperty)BlockSnow.field_176315_a)).intValue() * 0.125;
        }
        BOXES.clear();
        AxisAlignedBB probe = new AxisAlignedBB(minX, (double)pos.func_177956_o() - 0.01, minZ, maxX, (double)pos.func_177956_o() + 1.6, maxZ);
        try {
            block.func_180638_a(w, pos, state, probe, BOXES, null);
        }
        catch (RuntimeException e) {
            return Double.NaN;
        }
        double top = Double.NaN;
        for (int i = 0; i < BOXES.size(); ++i) {
            double maxY = Terrain.BOXES.get((int)i).field_72337_e;
            if (!Double.isNaN(top) && !(maxY > top)) continue;
            top = maxY;
        }
        return top;
    }

    public static int mapColor(World w, double x, double y, double z, int fallback) {
        if (w == null) {
            return fallback;
        }
        BlockPos feet = new BlockPos(Math.floor(x), Math.floor(y + 0.05), Math.floor(z));
        IBlockState atFeet = w.func_180495_p(feet);
        if (atFeet.func_177230_c() == Blocks.field_150431_aC || atFeet.func_177230_c() == Blocks.field_150404_cg) {
            return Terrain.color(atFeet, fallback);
        }
        BlockPos pos = new BlockPos(Math.floor(x), Math.floor(y - 0.01), Math.floor(z));
        int i = 0;
        while (i < 2) {
            IBlockState state = w.func_180495_p(pos);
            if (state.func_177230_c().func_149688_o() != Material.field_151579_a) {
                return Terrain.color(state, fallback);
            }
            ++i;
            pos = pos.func_177977_b();
        }
        return fallback;
    }

    private static int color(IBlockState state, int fallback) {
        MapColor color = state.func_177230_c().func_180659_g(state);
        return color != null && color.field_76291_p != 0 ? 0xFF000000 | color.field_76291_p : fallback;
    }

    public static final class HeightField {
        private final double baseY;
        private final double minX;
        private final double minZ;
        private final int res;
        private final int size;
        private final float[] tops;

        private HeightField(double baseY, double minX, double minZ, int res, int size, float[] tops) {
            this.baseY = baseY;
            this.minX = minX;
            this.minZ = minZ;
            this.res = res;
            this.size = size;
            this.tops = tops;
        }

        public static HeightField flat(double baseY) {
            return new HeightField(baseY, 0.0, 0.0, 1, 0, null);
        }

        public static HeightField sample(World w, double x, double baseY, double z, double radius, int res) {
            if (w == null) {
                return HeightField.flat(baseY);
            }
            double minX = Math.floor(x - radius);
            double minZ = Math.floor(z - radius);
            int size = (int)Math.ceil(x + radius - minX) * res + 1;
            size = Math.min(size, 96);
            float[] tops = new float[size * size];
            boolean level = true;
            for (int i = 0; i < size; ++i) {
                for (int j = 0; j < size; ++j) {
                    double sx = minX + ((double)i + 0.5) / (double)res;
                    double sz = minZ + ((double)j + 0.5) / (double)res;
                    double h = Terrain.surfaceAt(w, sx, sz, baseY, 1.0, 1.0);
                    if (!Double.isNaN(h) && HeightField.liquidOn(w, sx, h, sz)) {
                        h = Double.NaN;
                    }
                    tops[i * size + j] = (float)(Double.isNaN(h) ? Double.NaN : h - baseY);
                    level &= !Double.isNaN(h) && Math.abs(h - baseY) < 0.001;
                }
            }
            return level ? HeightField.flat(baseY) : new HeightField(baseY, minX, minZ, res, size, tops);
        }

        private static boolean liquidOn(World w, double x, double top, double z) {
            BlockPos pos = new BlockPos((int)Math.floor(x), (int)Math.floor(top + 0.001), (int)Math.floor(z));
            return w.func_180495_p(pos).func_177230_c().func_149688_o().func_76224_d();
        }

        public double baseY() {
            return this.baseY;
        }

        public double at(double x, double z) {
            if (this.tops == null) {
                return this.baseY;
            }
            int i = (int)Math.floor((x - this.minX) * (double)this.res);
            int j = (int)Math.floor((z - this.minZ) * (double)this.res);
            if (i < 0 || j < 0 || i >= this.size || j >= this.size) {
                return this.baseY;
            }
            float h = this.tops[i * this.size + j];
            return Float.isNaN(h) ? Double.NaN : this.baseY + (double)h;
        }

        public boolean isFlat() {
            return this.tops == null;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.BlockPos$MutableBlockPos
 *  net.minecraft.world.World
 */
package com.furiah.visuals.fx.physics;

import com.furiah.visuals.fx.physics.RigidBox;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public final class BlockCollider {
    private static final double RESTING = 0.005;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    public World world;
    private double floorY = Double.NaN;
    private AxisAlignedBB floor;
    private boolean floorBlocks;

    public BlockCollider(World world) {
        this.world = world;
    }

    public void setFloor(double y) {
        this.floorY = y;
        this.floor = Double.isNaN(y) ? null : new AxisAlignedBB(-1.0E7, y - 1000.0, -1.0E7, 1.0E7, y, 1.0E7);
        this.floorBlocks = false;
    }

    public void setBlockFloor(double y) {
        this.setFloor(y);
        this.floorBlocks = true;
    }

    public void collide(RigidBox b) {
        this.collide(b, true);
    }

    public void separate(RigidBox b) {
        this.collide(b, false);
    }

    private void collide(RigidBox b, boolean respond) {
        if (this.world == null && this.floor == null || b.invMass == 0.0 || b.sleeping) {
            return;
        }
        for (int i = 0; i < 8; ++i) {
            if (!this.resolve(b, i, respond)) continue;
            b.touched = true;
        }
    }

    public boolean solid(double x, double y, double z) {
        return this.box(x, y, z) != null;
    }

    private boolean free(double x, double y, double z) {
        return this.box(x, y, z) == null;
    }

    private AxisAlignedBB box(double x, double y, double z) {
        AxisAlignedBB bb;
        if (this.world == null) {
            if (this.floor == null || y >= this.floorY) {
                return null;
            }
            if (this.floorBlocks) {
                double bx = Math.floor(x);
                double bz = Math.floor(z);
                double by = Math.floor(y);
                return new AxisAlignedBB(bx, by, bz, bx + 1.0, Math.min(by + 1.0, this.floorY), bz + 1.0);
            }
            return this.floor;
        }
        if (y < 0.0 || y >= 256.0) {
            return null;
        }
        this.pos.func_181079_c((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z));
        IBlockState state = this.world.func_180495_p((BlockPos)this.pos);
        Block block = state.func_177230_c();
        if (!block.func_149688_o().func_76230_c()) {
            return null;
        }
        try {
            bb = block.func_180640_a(this.world, (BlockPos)this.pos, state);
        }
        catch (RuntimeException e) {
            return null;
        }
        if (bb == null || x < bb.field_72340_a || x > bb.field_72336_d || y < bb.field_72338_b || y > bb.field_72337_e || z < bb.field_72339_c || z > bb.field_72334_f) {
            return null;
        }
        return bb;
    }

    private boolean resolve(RigidBox b, int i, boolean respond) {
        double pressed;
        double depth;
        double x = b.x[i];
        double y = b.y[i];
        double z = b.z[i];
        AxisAlignedBB bb = this.box(x, y, z);
        if (bb == null) {
            return false;
        }
        double px = b.ox[i];
        double py = b.oy[i];
        double pz = b.oz[i];
        double nx = 0.0;
        double ny = 0.0;
        double nz = 0.0;
        double eps = 1.0E-4;
        double out = 0.01;
        if (py >= bb.field_72337_e - 0.001 && this.free(x, bb.field_72337_e + 0.01, z)) {
            ny = 1.0;
            depth = bb.field_72337_e - y;
        } else if (py <= bb.field_72338_b + 0.001 && this.free(x, bb.field_72338_b - 0.01, z)) {
            ny = -1.0;
            depth = y - bb.field_72338_b;
        } else if (px <= bb.field_72340_a + 0.001 && this.free(bb.field_72340_a - 0.01, y, z)) {
            nx = -1.0;
            depth = x - bb.field_72340_a;
        } else if (px >= bb.field_72336_d - 0.001 && this.free(bb.field_72336_d + 0.01, y, z)) {
            nx = 1.0;
            depth = bb.field_72336_d - x;
        } else if (pz <= bb.field_72339_c + 0.001 && this.free(x, y, bb.field_72339_c - 0.01)) {
            nz = -1.0;
            depth = z - bb.field_72339_c;
        } else if (pz >= bb.field_72334_f - 0.001 && this.free(x, y, bb.field_72334_f + 0.01)) {
            nz = 1.0;
            depth = bb.field_72334_f - z;
        } else {
            ny = 1.0;
            depth = bb.field_72337_e - y;
            double best = Double.MAX_VALUE;
            if (bb.field_72337_e - y < best && this.free(x, bb.field_72337_e + 0.01, z)) {
                best = bb.field_72337_e - y;
            }
            if (y - bb.field_72338_b < best && this.free(x, bb.field_72338_b - 0.01, z)) {
                best = y - bb.field_72338_b;
                ny = -1.0;
            }
            if (x - bb.field_72340_a < best && this.free(bb.field_72340_a - 0.01, y, z)) {
                best = x - bb.field_72340_a;
                ny = 0.0;
                nx = -1.0;
            }
            if (bb.field_72336_d - x < best && this.free(bb.field_72336_d + 0.01, y, z)) {
                best = bb.field_72336_d - x;
                ny = 0.0;
                nx = 1.0;
            }
            if (z - bb.field_72339_c < best && this.free(x, y, bb.field_72339_c - 0.01)) {
                best = z - bb.field_72339_c;
                ny = 0.0;
                nx = 0.0;
                nz = -1.0;
            }
            if (bb.field_72334_f - z < best && this.free(x, y, bb.field_72334_f + 0.01)) {
                best = bb.field_72334_f - z;
                ny = 0.0;
                nx = 0.0;
                nz = 1.0;
            }
            if (best != Double.MAX_VALUE) {
                depth = best;
            }
        }
        if (!respond) {
            double sx = nx * (depth + 1.0E-4);
            double sy = ny * (depth + 1.0E-4);
            double sz = nz * (depth + 1.0E-4);
            b.x[i] = x + sx;
            b.y[i] = y + sy;
            b.z[i] = z + sz;
            b.ox[i] = px + sx;
            b.oy[i] = py + sy;
            b.oz[i] = pz + sz;
            return true;
        }
        double vx = x - px;
        double vy = y - py;
        double vz = z - pz;
        double vn = vx * nx + vy * ny + vz * nz;
        double tx = vx - vn * nx;
        double ty = vy - vn * ny;
        double tz = vz - vn * nz;
        double d = pressed = vn < 0.0 ? -vn : 0.0;
        double bounce = vn < 0.0 ? (pressed > 0.005 ? -vn * (double)b.restitution : 0.0) : vn;
        double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
        double keep = tl < 1.0E-12 ? 0.0 : Math.max(0.0, 1.0 - (double)b.friction * (pressed + bounce) / tl);
        vx = tx * keep + nx * bounce;
        vy = ty * keep + ny * bounce;
        vz = tz * keep + nz * bounce;
        b.x[i] = x += nx * (depth + 1.0E-4);
        b.y[i] = y += ny * (depth + 1.0E-4);
        b.z[i] = z += nz * (depth + 1.0E-4);
        b.ox[i] = x - vx;
        b.oy[i] = y - vy;
        b.oz[i] = z - vz;
        return true;
    }
}


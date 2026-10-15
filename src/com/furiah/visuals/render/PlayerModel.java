/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.render;

import com.furiah.visuals.render.PoseSnapshot;

public final class PlayerModel {
    public static final int HEAD = 0;
    public static final int BODY = 1;
    public static final int RIGHT_ARM = 2;
    public static final int LEFT_ARM = 3;
    public static final int RIGHT_LEG = 4;
    public static final int LEFT_LEG = 5;
    public static final int PARTS = 6;
    public static final float SCALE = 0.9375f;
    public static final double PIXEL = 0.05859375;
    private static final Box[] BASE_WIDE = new Box[6];
    private static final Box[] BASE_SLIM = new Box[6];
    private static final Box[] WEAR_WIDE = new Box[6];
    private static final Box[] WEAR_SLIM = new Box[6];
    private static final Box[][] ARMOR = new Box[2][6];
    public static final Box HELMET_OVERLAY = new Box(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, 32, 0, 64, 32, 1.5f, false);
    public static final Box CAPE = new Box(-5.0f, 0.0f, -1.0f, 10.0f, 16.0f, 1.0f, 0, 0, 64, 32, 0.0f, false);
    public static final int[][] FACE_CORNERS;
    private static final float[] ANG_X;
    private static final float[] ANG_Y;
    private static final float[] ANG_Z;
    private static final float[] RP_X;
    private static final float[] RP_Y;
    private static final float[] RP_Z;
    private static final double[] E;
    private static final double[] P;
    private static final double[] R1;
    private static final double[] T;

    private PlayerModel() {
    }

    public static Box base(int part, boolean slim) {
        return (slim ? BASE_SLIM : BASE_WIDE)[part];
    }

    public static Box wear(int part, boolean slim) {
        return (slim ? WEAR_SLIM : WEAR_WIDE)[part];
    }

    public static Box armor(int part, boolean leggings) {
        return ARMOR[leggings ? 1 : 0][part];
    }

    public static float armorOffsetX(int part, boolean slim) {
        if (!slim) {
            return 0.0f;
        }
        return part == 2 ? -0.5f : (part == 3 ? 0.5f : 0.0f);
    }

    public static float armorOffsetY(int part, boolean slim) {
        return slim && (part == 2 || part == 3) ? -0.5f : 0.0f;
    }

    public static boolean armorCovers(int slot, int part) {
        switch (slot) {
            case 0: {
                return part == 4 || part == 5;
            }
            case 1: {
                return part == 1 || part == 4 || part == 5;
            }
            case 2: {
                return part == 1 || part == 2 || part == 3;
            }
        }
        return part == 0;
    }

    public static void corner(Box b, int c, float[] out) {
        float x1 = b.x - b.inflate;
        float x2 = b.x + b.w + b.inflate;
        if (b.mirror) {
            float t = x1;
            x1 = x2;
            x2 = t;
        }
        float y1 = b.y - b.inflate;
        float y2 = b.y + b.h + b.inflate;
        float z1 = b.z - b.inflate;
        float z2 = b.z + b.d + b.inflate;
        out[0] = c == 1 || c == 2 || c == 5 || c == 6 ? x2 : x1;
        out[1] = c == 2 || c == 3 || c == 6 || c == 7 ? y2 : y1;
        out[2] = c >= 4 ? z2 : z1;
    }

    public static void faceUV(Box b, int face, float[] out) {
        float u = b.u;
        float v = b.v;
        float w = b.w;
        float h = b.h;
        float d = b.d;
        switch (face) {
            case 0: {
                PlayerModel.set(out, u + d + w, v + d, u + d + w + d, v + d + h);
                break;
            }
            case 1: {
                PlayerModel.set(out, u, v + d, u + d, v + d + h);
                break;
            }
            case 2: {
                PlayerModel.set(out, u + d, v, u + d + w, v + d);
                break;
            }
            case 3: {
                PlayerModel.set(out, u + d + w, v + d, u + d + w + w, v);
                break;
            }
            case 4: {
                PlayerModel.set(out, u + d, v + d, u + d + w, v + d + h);
                break;
            }
            default: {
                PlayerModel.set(out, u + d + w + d, v + d, u + d + w + d + w, v + d + h);
            }
        }
    }

    private static void set(float[] o, float a, float b, float c, float d) {
        o[0] = a;
        o[1] = b;
        o[2] = c;
        o[3] = d;
    }

    private static void angles(PoseSnapshot p) {
        float headRpY;
        float legRpY;
        float legRpZ;
        float bodyX;
        float pi = (float)Math.PI;
        float headY = p.netHeadYaw / 57.295776f;
        float headX = p.headPitch / 57.295776f;
        float ls = p.limbSwing;
        float la = p.limbSwingAmount;
        float rArmX = (float)Math.cos(ls * 0.6662f + (float)Math.PI) * 2.0f * la * 0.5f;
        float lArmX = (float)Math.cos(ls * 0.6662f) * 2.0f * la * 0.5f;
        float rArmZ = 0.0f;
        float lArmZ = 0.0f;
        float rLegX = (float)Math.cos(ls * 0.6662f) * 1.4f * la;
        float lLegX = (float)Math.cos(ls * 0.6662f + (float)Math.PI) * 1.4f * la;
        if (p.heldItemRight == 1) {
            rArmX = rArmX * 0.5f - 0.31415927f;
        }
        float rArmY = 0.0f;
        if (p.heldItemRight == 3) {
            rArmX = rArmX * 0.5f - 0.9424778f;
            rArmY = -0.5235988f;
        }
        float lArmY = 0.0f;
        float swing = p.swingProgress;
        float bodyY = (float)Math.sin(Math.sqrt(swing) * 3.1415927410125732 * 2.0) * 0.2f;
        float rArmRpX = (float)(-Math.cos(bodyY)) * 5.0f;
        float rArmRpZ = (float)Math.sin(bodyY) * 5.0f;
        float lArmRpX = (float)Math.cos(bodyY) * 5.0f;
        float lArmRpZ = (float)(-Math.sin(bodyY)) * 5.0f;
        rArmY += bodyY;
        lArmY += bodyY;
        lArmX += bodyY;
        float f = 1.0f - swing;
        f *= f;
        f *= f;
        f = 1.0f - f;
        float f1 = (float)Math.sin(f * (float)Math.PI);
        float f2 = (float)Math.sin(swing * (float)Math.PI) * -(headX - 0.7f) * 0.75f;
        rArmX -= f1 * 1.2f + f2;
        rArmY += bodyY * 2.0f;
        rArmZ += (float)Math.sin(swing * (float)Math.PI) * -0.4f;
        if (p.sneaking) {
            bodyX = 0.5f;
            rArmX += 0.4f;
            lArmX += 0.4f;
            legRpZ = 4.0f;
            legRpY = 9.0f;
            headRpY = 1.0f;
        } else {
            bodyX = 0.0f;
            legRpZ = 0.1f;
            legRpY = 12.0f;
            headRpY = 0.0f;
        }
        float age = p.ageInTicks;
        rArmZ += (float)Math.cos(age * 0.09f) * 0.05f + 0.05f;
        lArmZ -= (float)Math.cos(age * 0.09f) * 0.05f + 0.05f;
        rArmX += (float)Math.sin(age * 0.067f) * 0.05f;
        lArmX -= (float)Math.sin(age * 0.067f) * 0.05f;
        if (p.aimedBow) {
            rArmZ = 0.0f;
            lArmZ = 0.0f;
            rArmY = -0.1f + headY;
            lArmY = 0.1f + headY + 0.4f;
            rArmX = -1.5707964f + headX;
            lArmX = -1.5707964f + headX;
            rArmZ += (float)Math.cos(age * 0.09f) * 0.05f + 0.05f;
            lArmZ -= (float)Math.cos(age * 0.09f) * 0.05f + 0.05f;
            rArmX += (float)Math.sin(age * 0.067f) * 0.05f;
            lArmX -= (float)Math.sin(age * 0.067f) * 0.05f;
        }
        float armRpY = p.slim ? 2.5f : 2.0f;
        PlayerModel.set(0, headX, headY, 0.0f, 0.0f, headRpY, 0.0f);
        PlayerModel.set(1, bodyX, bodyY, 0.0f, 0.0f, 0.0f, 0.0f);
        PlayerModel.set(2, rArmX, rArmY, rArmZ, rArmRpX, armRpY, rArmRpZ);
        PlayerModel.set(3, lArmX, lArmY, lArmZ, lArmRpX, armRpY, lArmRpZ);
        PlayerModel.set(4, rLegX, 0.0f, 0.0f, -1.9f, legRpY, legRpZ);
        PlayerModel.set(5, lLegX, 0.0f, 0.0f, 1.9f, legRpY, legRpZ);
    }

    private static void set(int i, float ax, float ay, float az, float rpx, float rpy, float rpz) {
        PlayerModel.ANG_X[i] = ax;
        PlayerModel.ANG_Y[i] = ay;
        PlayerModel.ANG_Z[i] = az;
        PlayerModel.RP_X[i] = rpx;
        PlayerModel.RP_Y[i] = rpy;
        PlayerModel.RP_Z[i] = rpz;
    }

    public static void frames(PoseSnapshot pose, double[] cx, double[] cy, double[] cz, double[] rot) {
        PlayerModel.angles(pose);
        PlayerModel.rotY(Math.toRadians(180.0f - pose.bodyYaw), E);
        PlayerModel.rotZ(Math.toRadians(pose.deathAngle), R1);
        PlayerModel.mul(E, R1, E);
        PlayerModel.set9(R1, -1.0, 0.0, 0.0, 0.0, -1.0, 0.0, 0.0, 0.0, 1.0);
        PlayerModel.mul(E, R1, E);
        double s = pose.scale;
        double baseY = -1.5078125 + (pose.sneaking ? 0.2 : 0.0);
        for (int part = 0; part < 6; ++part) {
            PlayerModel.rotZ(ANG_Z[part], P);
            PlayerModel.rotY(ANG_Y[part], R1);
            PlayerModel.mul(P, R1, P);
            PlayerModel.rotX(ANG_X[part], R1);
            PlayerModel.mul(P, R1, P);
            PlayerModel.mul(E, P, R1);
            System.arraycopy(R1, 0, rot, part * 9, 9);
            double ox = (double)RP_X[part] / 16.0;
            double oy = baseY + (double)RP_Y[part] / 16.0;
            double oz = (double)RP_Z[part] / 16.0;
            double px = pose.x + (E[0] * ox + E[1] * oy + E[2] * oz) * s;
            double py = pose.y + (E[3] * ox + E[4] * oy + E[5] * oz) * s;
            double pz = pose.z + (E[6] * ox + E[7] * oy + E[8] * oz) * s;
            Box b = PlayerModel.base(part, pose.slim);
            double lx = (double)b.cx() / 16.0 * s;
            double ly = (double)b.cy() / 16.0 * s;
            double lz = (double)b.cz() / 16.0 * s;
            cx[part] = px + R1[0] * lx + R1[1] * ly + R1[2] * lz;
            cy[part] = py + R1[3] * lx + R1[4] * ly + R1[5] * lz;
            cz[part] = pz + R1[6] * lx + R1[7] * ly + R1[8] * lz;
        }
    }

    public static void capeFrame(double[] bodyRot, double bcx, double bcy, double bcz, float tiltDegrees, boolean sneaking, double[] outCenter, double[] outRot) {
        PlayerModel.rotX(Math.toRadians(tiltDegrees), P);
        PlayerModel.rotY(Math.PI, R1);
        PlayerModel.mul(P, R1, P);
        PlayerModel.mul9(bodyRot, P, outRot);
        double hx = 0.0;
        double hy = (double)(sneaking ? 2 : 0) - 6.0;
        double hz = 2.125;
        double lx = 0.0;
        double ly = 8.0;
        double lz = -0.5;
        double s = 0.05859375;
        double wx = bodyRot[0] * hx + bodyRot[1] * hy + bodyRot[2] * hz;
        double wy = bodyRot[3] * hx + bodyRot[4] * hy + bodyRot[5] * hz;
        double wz = bodyRot[6] * hx + bodyRot[7] * hy + bodyRot[8] * hz;
        outCenter[0] = bcx + (wx + outRot[0] * lx + outRot[1] * ly + outRot[2] * lz) * s;
        outCenter[1] = bcy + (wy + outRot[3] * lx + outRot[4] * ly + outRot[5] * lz) * s;
        outCenter[2] = bcz + (wz + outRot[6] * lx + outRot[7] * ly + outRot[8] * lz) * s;
    }

    private static void mul(double[] a, double[] b, double[] out) {
        for (int r = 0; r < 3; ++r) {
            for (int c = 0; c < 3; ++c) {
                PlayerModel.T[r * 3 + c] = a[r * 3] * b[c] + a[r * 3 + 1] * b[3 + c] + a[r * 3 + 2] * b[6 + c];
            }
        }
        System.arraycopy(T, 0, out, 0, 9);
    }

    public static void mul9(double[] a, double[] b, double[] out) {
        PlayerModel.mul(a, b, out);
    }

    private static void rotX(double a, double[] out) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        PlayerModel.set9(out, 1.0, 0.0, 0.0, 0.0, c, -s, 0.0, s, c);
    }

    private static void rotY(double a, double[] out) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        PlayerModel.set9(out, c, 0.0, s, 0.0, 1.0, 0.0, -s, 0.0, c);
    }

    private static void rotZ(double a, double[] out) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        PlayerModel.set9(out, c, -s, 0.0, s, c, 0.0, 0.0, 0.0, 1.0);
    }

    private static void set9(double[] m, double a, double b, double c, double d, double e, double f, double g, double h, double i) {
        m[0] = a;
        m[1] = b;
        m[2] = c;
        m[3] = d;
        m[4] = e;
        m[5] = f;
        m[6] = g;
        m[7] = h;
        m[8] = i;
    }

    static {
        PlayerModel.BASE_WIDE[0] = PlayerModel.BASE_SLIM[0] = new Box(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, 0, 0, 64, 64, 0.0f, false);
        PlayerModel.WEAR_WIDE[0] = PlayerModel.WEAR_SLIM[0] = new Box(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, 32, 0, 64, 64, 0.5f, false);
        PlayerModel.BASE_WIDE[1] = PlayerModel.BASE_SLIM[1] = new Box(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, 16, 16, 64, 64, 0.0f, false);
        PlayerModel.WEAR_WIDE[1] = PlayerModel.WEAR_SLIM[1] = new Box(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, 16, 32, 64, 64, 0.25f, false);
        PlayerModel.BASE_WIDE[2] = new Box(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, 40, 16, 64, 64, 0.0f, false);
        PlayerModel.WEAR_WIDE[2] = new Box(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, 40, 32, 64, 64, 0.25f, false);
        PlayerModel.BASE_SLIM[2] = new Box(-2.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f, 40, 16, 64, 64, 0.0f, false);
        PlayerModel.WEAR_SLIM[2] = new Box(-2.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f, 40, 32, 64, 64, 0.25f, false);
        PlayerModel.BASE_WIDE[3] = new Box(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, 32, 48, 64, 64, 0.0f, false);
        PlayerModel.WEAR_WIDE[3] = new Box(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, 48, 48, 64, 64, 0.25f, false);
        PlayerModel.BASE_SLIM[3] = new Box(-1.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f, 32, 48, 64, 64, 0.0f, false);
        PlayerModel.WEAR_SLIM[3] = new Box(-1.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f, 48, 48, 64, 64, 0.25f, false);
        PlayerModel.BASE_WIDE[4] = PlayerModel.BASE_SLIM[4] = new Box(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, 0, 16, 64, 64, 0.0f, false);
        PlayerModel.WEAR_WIDE[4] = PlayerModel.WEAR_SLIM[4] = new Box(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, 0, 32, 64, 64, 0.25f, false);
        PlayerModel.BASE_WIDE[5] = PlayerModel.BASE_SLIM[5] = new Box(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, 16, 48, 64, 64, 0.0f, false);
        PlayerModel.WEAR_WIDE[5] = PlayerModel.WEAR_SLIM[5] = new Box(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, 0, 48, 64, 64, 0.25f, false);
        for (int k = 0; k < 2; ++k) {
            float g = k == 0 ? 1.0f : 0.5f;
            PlayerModel.ARMOR[k][0] = new Box(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, 0, 0, 64, 32, g, false);
            PlayerModel.ARMOR[k][1] = new Box(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, 16, 16, 64, 32, g, false);
            PlayerModel.ARMOR[k][2] = new Box(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, 40, 16, 64, 32, g, false);
            PlayerModel.ARMOR[k][3] = new Box(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, 40, 16, 64, 32, g, true);
            PlayerModel.ARMOR[k][4] = new Box(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, 0, 16, 64, 32, g, false);
            PlayerModel.ARMOR[k][5] = new Box(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, 0, 16, 64, 32, g, true);
        }
        FACE_CORNERS = new int[][]{{5, 1, 2, 6}, {0, 4, 7, 3}, {5, 4, 0, 1}, {2, 3, 7, 6}, {1, 0, 3, 2}, {4, 5, 6, 7}};
        ANG_X = new float[6];
        ANG_Y = new float[6];
        ANG_Z = new float[6];
        RP_X = new float[6];
        RP_Y = new float[6];
        RP_Z = new float[6];
        E = new double[9];
        P = new double[9];
        R1 = new double[9];
        T = new double[9];
    }

    public static final class Box {
        public final float x;
        public final float y;
        public final float z;
        public final float w;
        public final float h;
        public final float d;
        public final int u;
        public final int v;
        public final int texW;
        public final int texH;
        public final float inflate;
        public final boolean mirror;

        Box(float x, float y, float z, float w, float h, float d, int u, int v, int texW, int texH, float inflate, boolean mirror) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.w = w;
            this.h = h;
            this.d = d;
            this.u = u;
            this.v = v;
            this.texW = texW;
            this.texH = texH;
            this.inflate = inflate;
            this.mirror = mirror;
        }

        public float cx() {
            return this.x + this.w / 2.0f;
        }

        public float cy() {
            return this.y + this.h / 2.0f;
        }

        public float cz() {
            return this.z + this.d / 2.0f;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.OpenGlHelper
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.render.PlayerModel;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

final class ArmRenderer {
    private final int[][][] first = new int[2][2][4];
    private static final int VERTS_PER_BOX = 36;
    static final float EXTENSION = 28.0f;
    private int vbo = -1;
    static float FIST_Y = 9.0f;
    static final float FIST_Z = 0.0f;

    ArmRenderer() {
    }

    static float fistX(boolean slim, boolean right) {
        PlayerModel.Box b = PlayerModel.base(right ? 2 : 3, slim);
        return b.cx();
    }

    private void build() {
        ByteBuffer data = ByteBuffer.allocateDirect(16128).order(ByteOrder.nativeOrder());
        int vertex = 0;
        float[] c = new float[3];
        float[] uv = new float[4];
        for (int slim = 0; slim < 2; ++slim) {
            for (int side = 0; side < 2; ++side) {
                int part = side == 0 ? 2 : 3;
                for (int range = 0; range < 4; ++range) {
                    boolean extension;
                    int layer = range % 2;
                    boolean bl = extension = range >= 2;
                    PlayerModel.Box b = layer == 0 ? PlayerModel.base(part, slim == 1) : PlayerModel.wear(part, slim == 1);
                    this.first[slim][side][range] = vertex;
                    float top = b.y - b.inflate;
                    for (int face = 0; face < 6; ++face) {
                        int[] order;
                        float ny;
                        float nx;
                        int[] corners = PlayerModel.FACE_CORNERS[face];
                        PlayerModel.faceUV(b, face, uv);
                        if (extension && face != 2 && face != 3) {
                            uv[3] = uv[1] + 1.0f;
                        }
                        float f = face == 0 ? 1.0f : (nx = face == 1 ? -1.0f : 0.0f);
                        float f2 = face == 2 ? -1.0f : (ny = face == 3 ? 1.0f : 0.0f);
                        float nz = face == 4 ? -1.0f : (face == 5 ? 1.0f : 0.0f);
                        float[][] tex = new float[][]{{uv[2], uv[1]}, {uv[0], uv[1]}, {uv[0], uv[3]}, {uv[2], uv[3]}};
                        for (int k : order = new int[]{0, 1, 2, 0, 2, 3}) {
                            int corner = corners[k];
                            PlayerModel.corner(b, corner, c);
                            if (extension) {
                                boolean handEnd = corner == 2 || corner == 3 || corner == 6 || corner == 7;
                                c[1] = handEnd ? top : top - 28.0f;
                            }
                            data.putFloat(c[0]).putFloat(c[1]).putFloat(c[2]);
                            data.putShort((short)(nx * 32767.0f)).putShort((short)(ny * 32767.0f)).putShort((short)(nz * 32767.0f)).putShort((short)0);
                            data.putFloat(tex[k][0] / (float)b.texW).putFloat(tex[k][1] / (float)b.texH);
                            ++vertex;
                        }
                    }
                }
            }
        }
        data.flip();
        this.vbo = OpenGlHelper.func_176073_e();
        OpenGlHelper.func_176072_g((int)OpenGlHelper.field_176089_P, (int)this.vbo);
        OpenGlHelper.func_176071_a((int)OpenGlHelper.field_176089_P, (ByteBuffer)data, (int)OpenGlHelper.field_148826_e);
        OpenGlHelper.func_176072_g((int)OpenGlHelper.field_176089_P, (int)0);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void draw(boolean slim, boolean right, boolean sleeve) {
        if (this.vbo < 0) {
            this.build();
        }
        OpenGlHelper.func_176072_g((int)OpenGlHelper.field_176089_P, (int)this.vbo);
        GL11.glVertexPointer((int)3, (int)5126, (int)28, (long)0L);
        GL11.glNormalPointer((int)5122, (int)28, (long)12L);
        OpenGlHelper.func_77472_b((int)OpenGlHelper.field_77478_a);
        GL11.glTexCoordPointer((int)2, (int)5126, (int)28, (long)20L);
        GL11.glEnableClientState((int)32884);
        GL11.glEnableClientState((int)32885);
        GL11.glEnableClientState((int)32888);
        try {
            int s = slim ? 1 : 0;
            int side = right ? 0 : 1;
            GL11.glDrawArrays((int)4, (int)this.first[s][side][0], (int)36);
            GL11.glDrawArrays((int)4, (int)this.first[s][side][2], (int)36);
            if (sleeve) {
                GL11.glDrawArrays((int)4, (int)this.first[s][side][1], (int)36);
                GL11.glDrawArrays((int)4, (int)this.first[s][side][3], (int)36);
            }
        }
        finally {
            GL11.glDisableClientState((int)32884);
            GL11.glDisableClientState((int)32885);
            GL11.glDisableClientState((int)32888);
            OpenGlHelper.func_176072_g((int)OpenGlHelper.field_176089_P, (int)0);
        }
    }
}


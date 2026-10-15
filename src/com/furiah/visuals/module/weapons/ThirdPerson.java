/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelPlayer
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.client.renderer.entity.RenderPlayer
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.MathHelper
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.module.weapons.ArmRenderer;
import com.furiah.visuals.module.weapons.BowDraw;
import com.furiah.visuals.module.weapons.EyeMotion;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.Pose;
import com.furiah.visuals.module.weapons.Rig;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponFx;
import com.furiah.visuals.module.weapons.WeaponLight;
import com.furiah.visuals.module.weapons.WeaponRenderer;
import com.furiah.visuals.module.weapons.WeaponRule;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponShader;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.GlSave;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class ThirdPerson {
    private static final float PI = (float)Math.PI;
    private final WeaponsModule module;
    private final WeaponRenderer renderer;
    private final WeaponLight light = new WeaponLight();
    private final GlSave save = new GlSave();
    private final Mat4 fist = new Mat4();
    private final Mat4 weapon = new Mat4();
    private final Mat4 arm = new Mat4();
    private final Mat4 tmp = new Mat4();
    private final float[] v = new float[4];
    private final float[] d = new float[3];
    private final float[] y = new float[3];
    private final float[] x = new float[3];
    private final float[] z = new float[3];
    private boolean inCopy;
    private final Map<String, float[]> eyePoses = new HashMap<String, float[]>();
    private final float[] eyePixel = new float[4];
    private final float[] eyeDir = new float[3];
    private final WeakHashMap<Entity, float[]> chains = new WeakHashMap();
    private static final float BOW_ARM_IN = 0.2f;
    private static final float BOW_OUT = 2.0f;
    private static final float NOCK_FRONT = 4.0f;
    private float posedBowPull = -1.0f;
    private Entity posedBowFor;
    private final Mat4 bowPx = new Mat4();
    private final Mat4 armTurn = new Mat4();
    private final float[] nock = new float[4];
    private final float[] arrowV = new float[3];
    private final float[] lookV = new float[3];
    private final float[] upV = new float[3];
    private final float[] bowTip = new float[3];
    private final float[] bowEdge = new float[3];
    private final float[] aimV = new float[3];
    private static final float[] RIGHT_FIST_2H = new float[]{-1.2f, 6.6f, -7.2f};
    private static final float SLACK = 2.2f;
    private final Mat4 stance = new Mat4();
    private final Mat4 turn = new Mat4();
    private WeaponDef stanceDef;
    private final float[] tipV = new float[3];
    private final float[] edgeV = new float[3];
    private final float[] grip = new float[4];

    ThirdPerson(WeaponsModule module, WeaponRenderer renderer) {
        this.module = module;
        this.renderer = renderer;
    }

    WeaponDef weaponOf(Entity entity) {
        if (!(entity instanceof EntityPlayer)) {
            return null;
        }
        EntityPlayer p = (EntityPlayer)entity;
        Minecraft mc = Minecraft.func_71410_x();
        if (p != mc.field_71439_g && (!this.module.otherPlayers.get() || mc.func_175606_aa() == null || p.func_70068_e(mc.func_175606_aa()) > this.module.otherDistance.get() * this.module.otherDistance.get())) {
            return null;
        }
        ItemStack held = p.func_70694_bm();
        if (held == null) {
            return null;
        }
        WeaponDef def = this.module.weaponFor(held);
        return p.func_71039_bw() && WeaponsModule.ownUseAnimation(held, def) ? null : def;
    }

    private void eyeOf(WeaponRenderer.Look look, WeaponDef def, AbstractClientPlayer player, float pt) {
        float mz;
        float my;
        float bz;
        float by;
        float head = player.field_70758_at + (player.field_70759_as - player.field_70758_at) * pt;
        float body = player.field_70760_ar + (player.field_70761_aq - player.field_70760_ar) * pt;
        float yaw = (float)Math.toRadians(MathHelper.func_76142_g((float)(head - body)));
        float pitch = (float)Math.toRadians(player.field_70127_C + (player.field_70125_A - player.field_70127_C) * pt);
        float bx = -MathHelper.func_76134_b((float)pitch) * MathHelper.func_76126_a((float)yaw);
        float mx = this.weapon.m[0] * bx + this.weapon.m[1] * (by = MathHelper.func_76126_a((float)pitch)) + this.weapon.m[2] * (bz = -MathHelper.func_76134_b((float)pitch) * MathHelper.func_76134_b((float)yaw));
        float l = (float)Math.sqrt(mx * mx + (my = this.weapon.m[4] * bx + this.weapon.m[5] * by + this.weapon.m[6] * bz) * my + (mz = this.weapon.m[8] * bx + this.weapon.m[9] * by + this.weapon.m[10] * bz) * mz);
        this.eyeDir[0] = l < 1.0E-6f ? 0.0f : mx / l;
        this.eyeDir[1] = l < 1.0E-6f ? 0.0f : my / l;
        this.eyeDir[2] = l < 1.0E-6f ? 1.0f : mz / l;
        this.eyePoses.clear();
        EyeMotion.still(def.eye, this.eyeDir, this.module.time(), player.func_145782_y() * 31, this.eyePoses, this.eyePixel);
        look.poses = this.eyePoses;
        look.eye = this.eyePixel;
    }

    private float chainPhase(EntityPlayer p) {
        float now = this.module.time();
        float[] c = this.chains.get(p);
        if (c == null) {
            c = new float[]{(float)p.func_145782_y() * 0.37f % 1.0f, 0.0f, now};
            this.chains.put((Entity)p, c);
        }
        float dt = Math.max(0.0f, Math.min(0.1f, now - c[2]));
        c[2] = now;
        c[1] = p.field_82175_bq ? 1.0f : Math.max(0.0f, c[1] - dt / 0.6f);
        c[0] = (c[0] + (0.12f + 4.48f * c[1]) * dt) % 1000.0f;
        return c[0];
    }

    private boolean dual(Entity entity, WeaponDef def) {
        return def != null && this.module.dualWield.get() && !def.twoHanded;
    }

    void pose(ModelBiped model, Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks) {
        WeaponDef def = this.weaponOf(entity);
        if (def == null) {
            return;
        }
        EntityPlayer p = (EntityPlayer)entity;
        boolean me = p == Minecraft.func_71410_x().field_71439_g;
        float inspect = me && this.module.inspecting3p() ? this.module.inspectWeight3p() : 0.0f;
        float bowPull = def.isBow() ? ThirdPerson.bowPull(p, ageInTicks - (float)Math.floor(ageInTicks)) : -1.0f;
        this.poseArms(model, def, model.field_78120_m == 3, entity.func_70051_ag(), this.dual(entity, def), "slim".equals(((AbstractClientPlayer)entity).func_175154_l()), limbSwing, limbSwingAmount, inspect, bowPull);
        this.posedBowFor = entity;
    }

    static float bowPull(EntityPlayer p, float pt) {
        if (!p.func_71039_bw() || !WeaponRule.isBow(p.func_71011_bu())) {
            return -1.0f;
        }
        return BowDraw.charge(72000.0f - ((float)p.func_71052_bv() - pt + 1.0f));
    }

    void poseArms(ModelBiped model, WeaponDef def, boolean blocking, boolean sprint, boolean dual, boolean slim, float limbSwing, float limbSwingAmount, float inspect, float bowPull) {
        boolean vanilla = def.isVanilla();
        ModelRenderer r = model.field_178723_h;
        ModelRenderer l = model.field_178724_i;
        this.posedBowPull = -1.0f;
        if (def.isBow()) {
            this.bowArms(model, def, slim, bowPull, sprint, limbSwing, limbSwingAmount);
        } else if (!vanilla) {
            if (def.twoHanded) {
                this.stance(model, def, slim, blocking, sprint, model.field_78095_p, limbSwing, limbSwingAmount, inspect);
            } else {
                r.field_78795_f -= 0.12f;
                if (blocking) {
                    r.field_78796_g = -0.55f;
                }
                if (inspect > 0.0f) {
                    r.field_78795_f += (-1.15f - r.field_78795_f) * inspect;
                    r.field_78796_g += (-0.35f - r.field_78796_g) * inspect;
                }
            }
        }
        if (dual) {
            l.field_78795_f = l.field_78795_f * 0.5f - 0.31415927f - 0.12f;
        }
        if (model instanceof ModelPlayer) {
            ModelBase.func_178685_a((ModelRenderer)r, (ModelRenderer)((ModelPlayer)model).field_178732_b);
            ModelBase.func_178685_a((ModelRenderer)l, (ModelRenderer)((ModelPlayer)model).field_178734_a);
        }
    }

    void copyPose(ModelBiped armor, Entity entity) {
        if (this.weaponOf(entity) == null) {
            return;
        }
        Render r = Minecraft.func_71410_x().func_175598_ae().func_78713_a(entity);
        if (!(r instanceof RenderPlayer)) {
            return;
        }
        ModelPlayer main = ((RenderPlayer)r).func_177087_b();
        ModelBase.func_178685_a((ModelRenderer)main.field_178723_h, (ModelRenderer)armor.field_178723_h);
        ModelBase.func_178685_a((ModelRenderer)main.field_178724_i, (ModelRenderer)armor.field_178724_i);
        armor.field_78115_e.field_78796_g = main.field_78115_e.field_78796_g;
    }

    static float bowAim(float pull) {
        return pull <= 0.0f ? 0.0f : ThirdPerson.smooth01(Math.min(1.0f, pull * 4.0f));
    }

    private void bowArms(ModelBiped model, WeaponDef def, boolean slim, float pull, boolean sprint, float limbSwing, float limbSwingAmount) {
        float shown;
        ModelRenderer r = model.field_178723_h;
        ModelRenderer l = model.field_178724_i;
        ModelRenderer head = model.field_78116_c;
        if (model.field_78118_o) {
            float aimX = -1.5707964f + head.field_78795_f;
            r.field_78795_f = MathHelper.func_76134_b((float)(limbSwing * 0.6662f + (float)Math.PI)) * limbSwingAmount * 0.5f - 0.31415927f + (r.field_78795_f - aimX);
            l.field_78795_f = MathHelper.func_76134_b((float)(limbSwing * 0.6662f)) * limbSwingAmount + (l.field_78795_f - aimX);
            r.field_78796_g = 0.0f;
            l.field_78796_g = 0.0f;
        }
        l.field_78795_f = l.field_78795_f * 0.5f - 0.31415927f * (sprint ? 0.3f : 1.0f);
        float k = ThirdPerson.bowAim(pull);
        if (k <= 0.0f) {
            return;
        }
        float lx = -1.5707964f + head.field_78795_f;
        float ly = 0.2f + head.field_78796_g;
        l.field_78795_f += (lx - l.field_78795_f) * k;
        l.field_78796_g += (ly - l.field_78796_g) * k;
        l.field_78808_h += (0.0f - l.field_78808_h) * k;
        WeaponDef.Bow bow = def.bow;
        this.bowMatrix(model, def, this.module.settingsOf(def), slim, k, this.bowPx);
        this.bowPx.transform(bow.nock[0], bow.nock[1], bow.nock[2], this.nock);
        this.bowPx.direction(1.0f, 0.0f, 0.0f, this.arrowV);
        ThirdPerson.lookOf(head, this.lookV);
        float along = Mat4.dot(this.arrowV, this.lookV) * bow.draw;
        float front = this.nock[0] * this.lookV[0] + this.nock[1] * this.lookV[1] + this.nock[2] * this.lookV[2];
        this.posedBowPull = shown = along > 0.5f ? Math.max(0.0f, Math.min(Math.max(0.0f, pull), (front - 4.0f) / along)) : 0.0f;
        float back = bow.draw * shown;
        float nx = this.nock[0] - this.arrowV[0] * back;
        float ny = this.nock[1] - this.arrowV[1] * back;
        float nz = this.nock[2] - this.arrowV[2] * back;
        float ax = r.field_78795_f;
        float ay = r.field_78796_g;
        float az = r.field_78808_h;
        float sx = r.field_78800_c;
        float sy = r.field_78797_d;
        float sz = r.field_78798_e;
        this.reach(r, true, slim, sx, sy, sz, nx, ny, nz);
        r.field_78795_f = ax + (r.field_78795_f - ax) * k;
        r.field_78796_g = ay + MathHelper.func_76142_g((float)((float)Math.toDegrees(r.field_78796_g - ay))) / 180.0f * (float)Math.PI * k;
        r.field_78808_h = az + (r.field_78808_h - az) * k;
        r.field_78800_c = sx + (r.field_78800_c - sx) * k;
        r.field_78797_d = sy + (r.field_78797_d - sy) * k;
        r.field_78798_e = sz + (r.field_78798_e - sz) * k;
    }

    private static void lookOf(ModelRenderer head, float[] out) {
        float cx = MathHelper.func_76134_b((float)head.field_78795_f);
        float sxv = MathHelper.func_76126_a((float)head.field_78795_f);
        float cy = MathHelper.func_76134_b((float)head.field_78796_g);
        float syv = MathHelper.func_76126_a((float)head.field_78796_g);
        out[0] = -syv * cx;
        out[1] = sxv;
        out[2] = -cy * cx;
    }

    private static void upOf(ModelRenderer head, float[] out) {
        float cx = MathHelper.func_76134_b((float)head.field_78795_f);
        float sxv = MathHelper.func_76126_a((float)head.field_78795_f);
        float cy = MathHelper.func_76134_b((float)head.field_78796_g);
        float syv = MathHelper.func_76126_a((float)head.field_78796_g);
        out[0] = -syv * sxv;
        out[1] = -cx;
        out[2] = -cy * sxv;
    }

    private void bowMatrix(ModelBiped model, WeaponDef def, WeaponSettings s, boolean slim, float aim, Mat4 out) {
        ThirdPerson.armMatrix(model.field_178724_i, out);
        if (model.field_78117_n) {
            out.translate(0.0f, 3.25f, 0.0f);
        }
        out.scale(16.0f, 16.0f, 16.0f);
        this.placeBow(model, def, s, slim, aim);
        out.mul(this.weapon);
    }

    static float shoulderY(boolean slim) {
        return slim ? 2.5f : 2.0f;
    }

    static void resetShoulders(ModelBiped model, boolean slim) {
        model.field_178723_h.field_78797_d = ThirdPerson.shoulderY(slim);
        model.field_178724_i.field_78797_d = ThirdPerson.shoulderY(slim);
    }

    private void stance(ModelBiped model, WeaponDef def, boolean slim, boolean blocking, boolean sprint, float swing, float limbSwing, float limbSwingAmount, float inspect) {
        boolean onShoulder;
        WeaponSettings s = this.module.settingsOf(def);
        WeaponDef.Hold hold = def.thirdPerson;
        System.arraycopy(hold.tip, 0, this.tipV, 0, 3);
        System.arraycopy(hold.edge, 0, this.edgeV, 0, 3);
        float fx = RIGHT_FIST_2H[0] + hold.pos[0] * 16.0f;
        float fy = RIGHT_FIST_2H[1] + hold.pos[1] * 16.0f;
        float fz = RIGHT_FIST_2H[2] + hold.pos[2] * 16.0f;
        float twist = (float)Math.toRadians(hold.twist);
        boolean bl = onShoulder = hold.shoulderRest && !blocking;
        if (onShoulder) {
            sprint = false;
            twist = 0.0f;
        }
        if (blocking) {
            ThirdPerson.set(this.tipV, 1.0f, -0.2f, -0.28f);
            ThirdPerson.set(this.edgeV, 0.12f, -0.72f, 0.68f);
            fx = -3.4f;
            fy = 4.8f;
            fz = -7.6f;
            twist *= 0.5f;
        } else if (sprint) {
            ThirdPerson.set(this.tipV, 0.42f, -0.3f, -0.86f);
            ThirdPerson.set(this.edgeV, 0.0f, 0.95f, -0.3f);
            fx = -2.6f;
            fy = 8.8f;
            fz = -5.4f;
            twist *= 0.6f;
        }
        if (model.field_78117_n) {
            fy += 1.2f;
            fz -= 1.2f;
        }
        fy += MathHelper.func_76134_b((float)(limbSwing * 0.6662f * 2.0f)) * 0.35f * limbSwingAmount;
        if (inspect > 0.0f) {
            fx += (-1.6f - fx) * inspect;
            fy += (3.6f - fy) * inspect;
            fz += (-6.8f - fz) * inspect;
            this.tipV[0] = this.tipV[0] + (0.3f - this.tipV[0]) * inspect;
            this.tipV[1] = this.tipV[1] + (-0.92f - this.tipV[1]) * inspect;
            this.tipV[2] = this.tipV[2] + (-0.25f - this.tipV[2]) * inspect;
        }
        float pitch = 0.0f;
        float yaw = 0.0f;
        if (swing > 0.0f) {
            float wind = ThirdPerson.smooth01(swing / 0.25f);
            float strike = ThirdPerson.smooth01((swing - 0.22f) / 0.3f);
            float back = ThirdPerson.smooth01((swing - 0.55f) / 0.45f);
            pitch = -0.75f * wind + 1.5f * strike - 0.75f * back;
            yaw = -0.45f * (strike - back);
            twist += 0.3f * (strike - back);
        }
        float sy = ThirdPerson.shoulderY(slim);
        this.stance.identity();
        if (pitch != 0.0f || yaw != 0.0f) {
            this.stance.translate(0.0f, sy, 0.0f);
            this.stance.rotate((float)Math.toDegrees(yaw), 0.0f, 1.0f, 0.0f);
            this.stance.rotate((float)Math.toDegrees(pitch), 1.0f, 0.0f, 0.0f);
            this.stance.translate(0.0f, -sy, 0.0f);
        }
        this.stance.translate(fx, fy, fz);
        Rig.basis(this.tipV, this.edgeV, this.y, this.x, this.z);
        this.turn.frame(this.x, this.y, this.z, 0.0f, 0.0f, 0.0f);
        this.stance.mul(this.turn);
        Rig.gripToFist(def.right, 16.0f * this.tpScale(def, s), this.stance);
        this.stanceDef = def;
        model.field_78115_e.field_78796_g = twist;
        float c = MathHelper.func_76134_b((float)twist) * 5.0f;
        float sn = MathHelper.func_76126_a((float)twist) * 5.0f;
        this.stance.transform(def.right.x, def.right.y, def.right.z, this.grip);
        this.reach(model.field_178723_h, true, slim, -c, sy, sn, this.grip[0], this.grip[1], this.grip[2]);
        float mx = this.v[0] - this.grip[0];
        float my = this.v[1] - this.grip[1];
        float mz = this.v[2] - this.grip[2];
        if (mx != 0.0f || my != 0.0f || mz != 0.0f) {
            this.tmp.identity().translate(mx, my, mz);
            this.stance.premul(this.tmp);
        }
        if (def.left != null && (!onShoulder || inspect > 0.5f)) {
            this.stance.transform(def.left.x, def.left.y, def.left.z, this.grip);
            this.reach(model.field_178724_i, false, slim, c, sy, -sn, this.grip[0], this.grip[1], this.grip[2]);
        }
    }

    private void reach(ModelRenderer part, boolean right, boolean slim, float sx, float sy, float sz, float tx, float ty, float tz) {
        part.field_78800_c = sx;
        part.field_78797_d = sy;
        part.field_78798_e = sz;
        this.d[0] = tx - sx;
        this.d[1] = ty - sy;
        this.d[2] = tz - sz;
        Mat4.normalize(this.d);
        float ax = -((float)Math.acos(Math.max(-1.0f, Math.min(1.0f, this.d[1]))));
        float sa = MathHelper.func_76126_a((float)ax);
        float ay = Math.abs(sa) < 1.0E-4f ? 0.0f : (float)Math.atan2(this.d[0] / sa, this.d[2] / sa);
        part.field_78795_f = ax;
        part.field_78796_g = ay;
        part.field_78808_h = 0.0f;
        ThirdPerson.armMatrix(part, this.arm);
        this.arm.transform(ArmRenderer.fistX(slim, right), 8.0f, 0.0f, this.v);
        float mx = tx - this.v[0];
        float my = ty - this.v[1];
        float mz = tz - this.v[2];
        float m = (float)Math.sqrt(mx * mx + my * my + mz * mz);
        if (m > 2.2f) {
            float k = 2.2f / m;
            mx *= k;
            my *= k;
            mz *= k;
        }
        part.field_78800_c += mx;
        part.field_78797_d += my;
        part.field_78798_e += mz;
        this.v[0] = this.v[0] + mx;
        this.v[1] = this.v[1] + my;
        this.v[2] = this.v[2] + mz;
    }

    private static void set(float[] a, float x, float y, float z) {
        a[0] = x;
        a[1] = y;
        a[2] = z;
    }

    private static float smooth01(float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        return t * t * (3.0f - 2.0f * t);
    }

    private boolean stanceMatrix(WeaponDef def, boolean sneaking, Mat4 out) {
        if (this.stanceDef != def) {
            return false;
        }
        out.identity();
        if (sneaking) {
            out.translate(0.0f, 0.2f, 0.0f);
        }
        out.scale(0.0625f, 0.0625f, 0.0625f);
        out.mul(this.stance);
        return true;
    }

    static void armMatrix(ModelRenderer part, Mat4 out) {
        out.identity();
        out.translate(part.field_78800_c, part.field_78797_d, part.field_78798_e);
        out.rotate((float)Math.toDegrees(part.field_78808_h), 0.0f, 0.0f, 1.0f);
        out.rotate((float)Math.toDegrees(part.field_78796_g), 0.0f, 1.0f, 0.0f);
        out.rotate((float)Math.toDegrees(part.field_78795_f), 1.0f, 0.0f, 0.0f);
    }

    private void fistMatrix(WeaponDef def, WeaponSettings s, boolean slim, boolean right, boolean blocks, Mat4 arm, Mat4 out) {
        WeaponDef.Hold hold = ThirdPerson.holdOf(def, false);
        float unit = blocks ? 0.0625f : 1.0f;
        out.set(arm);
        out.translate((ArmRenderer.fistX(slim, right) + hold.pos[0] * 16.0f) * unit, (8.0f + hold.pos[1] * 16.0f) * unit, hold.pos[2] * 16.0f * unit);
        Rig.basis(hold.tip, hold.edge, this.y, this.x, this.z);
        this.tmp.frame(this.x, this.y, this.z, 0.0f, 0.0f, 0.0f);
        out.mul(this.tmp);
    }

    private static WeaponDef.Hold holdOf(WeaponDef def, boolean guard) {
        return def.thirdPerson;
    }

    private float tpScale(WeaponDef def, WeaponSettings s) {
        float k = s != null && s.sizeThird != null ? s.sizeThird.getFloat() : 1.0f;
        return ThirdPerson.holdOf((WeaponDef)def, (boolean)false).scale * k;
    }

    boolean drawHeld(ModelBiped model, EntityLivingBase entity, float pt) {
        WeaponDef left;
        WeaponDef def = this.weaponOf((Entity)entity);
        if (def == null) {
            return false;
        }
        if (def.isVanilla()) {
            return false;
        }
        WeaponAssets a = WeaponAssets.of(def, WeaponAssets.Tier.FULL);
        a.request(this.module.textureSize());
        if (!a.ready()) {
            return false;
        }
        boolean timing = WeaponsModule.timingForTest;
        long started = 0L;
        if (timing) {
            started = System.nanoTime();
        }
        this.drawWeapon(model, (AbstractClientPlayer)entity, def, a, pt, !def.isBow());
        if (timing) {
            WeaponsModule.noteThirdPerson(System.nanoTime() - started);
        }
        if (this.dual((Entity)entity, def) && (left = this.module.leftWeaponOf(def)) != null && !left.isVanilla()) {
            WeaponAssets la = WeaponAssets.of(left, WeaponAssets.Tier.FULL);
            la.request(this.module.textureSize());
            if (la.ready()) {
                this.drawWeapon(model, (AbstractClientPlayer)entity, left, la, pt, false);
            }
        }
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawVanillaCopy(ModelBiped model, EntityLivingBase entity) {
        if (this.inCopy) {
            return;
        }
        WeaponDef def = this.weaponOf((Entity)entity);
        if (def == null || !def.isVanilla() || !this.dual((Entity)entity, def)) {
            return;
        }
        ItemStack stack = entity.func_70694_bm();
        if (stack == null) {
            return;
        }
        this.inCopy = true;
        GlStateManager.func_179094_E();
        try {
            model.field_178724_i.func_78794_c(0.0625f);
            GlStateManager.func_179109_b((float)0.0625f, (float)0.4375f, (float)0.0625f);
            if (entity.func_70093_af()) {
                GlStateManager.func_179109_b((float)0.0f, (float)0.203125f, (float)0.0f);
            }
            GlStateManager.func_179152_a((float)-1.0f, (float)1.0f, (float)1.0f);
            GL11.glFrontFace((int)2304);
            Minecraft.func_71410_x().func_175597_ag().func_178099_a(entity, stack, ItemCameraTransforms.TransformType.THIRD_PERSON);
        }
        finally {
            GL11.glFrontFace((int)2305);
            GlStateManager.func_179121_F();
            this.inCopy = false;
        }
    }

    private WeaponShader.Program beamProgram() {
        return WeaponsModule.simpleShading() || !this.renderer.shaders().supported() ? null : this.renderer.shaders().beam();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawWeapon(ModelBiped model, AbstractClientPlayer player, WeaponDef def, WeaponAssets a, float pt, boolean right) {
        int lod;
        float near;
        Minecraft mc = Minecraft.func_71410_x();
        WeaponSettings s = this.module.settingsOf(def);
        boolean slim = "slim".equals(player.func_175154_l());
        boolean me = player == mc.field_71439_g;
        ModelRenderer part = right ? model.field_178723_h : model.field_178724_i;
        Entity viewer = mc.func_175606_aa();
        double dist = viewer == null ? 0.0 : Math.sqrt(player.func_70068_e(viewer));
        int n = dist < (double)(near = this.module.lodDistance.getFloat()) ? 0 : (lod = dist < (double)near * 2.5 ? 1 : 2);
        if (me && mc.field_71474_y.field_74320_O == 0) {
            lod = 1;
        }
        GlStateManager.func_179094_E();
        this.save.saveQuick();
        float bowPull = def.isBow() ? ThirdPerson.bowPull((EntityPlayer)player, pt) : -1.0f;
        try {
            if (def.isBow()) {
                part.func_78794_c(0.0625f);
                if (player.func_70093_af()) {
                    GlStateManager.func_179109_b((float)0.0f, (float)0.203125f, (float)0.0f);
                }
                this.placeBow(model, def, s, slim, ThirdPerson.bowAim(bowPull));
            } else if (!def.twoHanded || !this.stanceMatrix(def, player.func_70093_af(), this.weapon)) {
                part.func_78794_c(0.0625f);
                if (player.func_70093_af()) {
                    GlStateManager.func_179109_b((float)0.0f, (float)0.203125f, (float)0.0f);
                }
                this.placeWeapon(def, s, slim, right, me && right && this.module.inspecting3p() ? this.module.inspectPose3p() : null);
            }
            GlStateManager.func_179110_a((FloatBuffer)this.weapon.buffer());
            WeaponRenderer.Look look = new WeaponRenderer.Look().set(s);
            look.finish = this.module.ruleFinish(player.func_70694_bm(), def);
            look.pixel = this.module.pixelFor(player.func_70694_bm(), def);
            look.enchant = this.module.enchantMode(player.func_70694_bm());
            if (bowPull >= 0.0f) {
                look.bowPull = this.posedBowFor == player ? Math.max(0.0f, this.posedBowPull) : bowPull;
                look.bowBend = bowPull;
                boolean bl = look.bowNocked = bowPull >= 0.06f;
            }
            if (def.heatIdle > 0.0f) {
                look.heat = Math.min(1.0f, def.heatIdle + def.heatSwing * (float)Math.sin(Math.PI * (double)player.func_70678_g(pt)));
            }
            if (def.engine) {
                float f = look.chainPhase = me ? this.module.myChainPhase() : this.chainPhase((EntityPlayer)player);
            }
            if (def.eye != null) {
                this.eyeOf(look, def, player, pt);
            }
            boolean mirrored = this.weapon.mirrored();
            if (WeaponsModule.simpleShading() || !this.renderer.shaders().supported() || this.renderer.shaders().weapon() == null) {
                this.renderer.setTime(this.module.time());
                this.renderer.draw(a, Math.max(1, lod), look, WeaponRenderer.Mode.SIMPLE, mirrored);
            } else {
                float yaw;
                float pitch = viewer == null ? 0.0f : viewer.field_70127_C + (viewer.field_70125_A - viewer.field_70127_C) * pt;
                float f = yaw = viewer == null ? 0.0f : viewer.field_70126_B + (viewer.field_70177_z - viewer.field_70126_B) * pt;
                if (mc.field_71474_y.field_74320_O == 2) {
                    yaw += 180.0f;
                    pitch = -pitch;
                }
                this.light.updateEntity(mc, (Entity)player, pt, pitch, yaw);
                GlStateManager.func_179140_f();
                GlStateManager.func_179126_j();
                GlStateManager.func_179132_a((boolean)true);
                GlStateManager.func_179129_p();
                GlStateManager.func_179147_l();
                GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
                if (this.renderer.beginShaded(this.light, this.save.fog(), this.module.time())) {
                    this.renderer.draw(a, lod, look, WeaponRenderer.Mode.SHADED, mirrored);
                    this.renderer.endShaded();
                }
            }
            if (def.glow != null && this.module.softGlow(look)) {
                GL20.glUseProgram((int)0);
                WeaponFx.drawGlowHere(def, s.accent != null ? s.accent.getColor(0.5f) : def.accentColor, s.glow != null ? s.glow.getFloat() : 1.0f, this.beamProgram());
            }
            if (def.arcs != null) {
                GL20.glUseProgram((int)0);
                WeaponFx.drawArcsHere(a.arcs(look.pixel), s.accent != null ? s.accent.getColor(0.5f) : def.accentColor, s.glow != null ? s.glow.getFloat() : 1.0f, player.func_145782_y() * 7 + (right ? 0 : 3), this.beamProgram(), GameClock.millis());
            }
        }
        finally {
            this.save.restore();
            GlStateManager.func_179121_F();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean drawWorldItem(Entity entity, ItemStack stack, boolean frame, float pt) {
        if (!this.module.dropped.get()) {
            return false;
        }
        WeaponDef def = this.module.weaponFor(stack);
        if (def == null || def.isVanilla()) {
            return false;
        }
        WeaponAssets a = WeaponAssets.of(def, WeaponAssets.Tier.FULL);
        a.request(this.module.textureSize());
        if (!a.ready()) {
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        WeaponSettings s = this.module.settingsOf(def);
        Entity viewer = mc.func_175606_aa();
        double dist = viewer == null ? 0.0 : Math.sqrt(entity.func_70068_e(viewer));
        int lod = dist < (double)this.module.lodDistance.getFloat() ? 1 : 2;
        float[] b = def.bounds;
        float longest = Math.max(b[3] - b[0], Math.max(b[4] - b[1], b[5] - b[2]));
        float k = 0.95f / Math.max(0.001f, longest);
        GlStateManager.func_179094_E();
        this.save.saveQuick();
        try {
            if (frame) {
                GlStateManager.func_179114_b((float)-45.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            }
            GlStateManager.func_179152_a((float)k, (float)k, (float)k);
            GlStateManager.func_179109_b((float)(-(b[0] + b[3]) / 2.0f), (float)(-(b[1] + b[4]) / 2.0f), (float)(-(b[2] + b[5]) / 2.0f));
            WeaponRenderer.Look look = new WeaponRenderer.Look().set(s);
            look.finish = this.module.ruleFinish(stack, def);
            look.pixel = this.module.pixelFor(stack, def);
            look.enchant = this.module.enchantMode(stack);
            if (WeaponsModule.simpleShading() || !this.renderer.shaders().supported() || this.renderer.shaders().weapon() == null) {
                GlStateManager.func_179145_e();
                this.renderer.setTime(this.module.time());
                this.renderer.draw(a, 2, look, WeaponRenderer.Mode.SIMPLE, false);
            } else {
                float pitch = viewer == null ? 0.0f : viewer.field_70127_C + (viewer.field_70125_A - viewer.field_70127_C) * pt;
                float yaw = viewer == null ? 0.0f : viewer.field_70126_B + (viewer.field_70177_z - viewer.field_70126_B) * pt;
                this.light.updateEntity(mc, entity, pt, pitch, yaw);
                GlStateManager.func_179140_f();
                GlStateManager.func_179126_j();
                GlStateManager.func_179132_a((boolean)true);
                GlStateManager.func_179129_p();
                GlStateManager.func_179147_l();
                GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
                if (this.renderer.beginShaded(this.light, this.save.fog(), this.module.time())) {
                    this.renderer.draw(a, lod, look, WeaponRenderer.Mode.SHADED, false);
                    this.renderer.endShaded();
                }
            }
            if (def.glow != null && this.module.softGlow(look)) {
                GL20.glUseProgram((int)0);
                WeaponFx.drawGlowHere(def, s.accent != null ? s.accent.getColor(0.5f) : def.accentColor, s.glow != null ? s.glow.getFloat() : 1.0f, this.beamProgram());
            }
            if (def.arcs != null) {
                GL20.glUseProgram((int)0);
                WeaponFx.drawArcsHere(a.arcs(look.pixel), s.accent != null ? s.accent.getColor(0.5f) : def.accentColor, s.glow != null ? s.glow.getFloat() : 1.0f, entity.func_145782_y() * 13, this.beamProgram(), GameClock.millis());
            }
        }
        finally {
            this.save.restore();
            GlStateManager.func_179121_F();
        }
        return true;
    }

    private void placeBow(ModelBiped model, WeaponDef def, WeaponSettings s, boolean slim, float aim) {
        ThirdPerson.set(this.bowTip, 0.0f, -0.82f, -0.57f);
        ThirdPerson.set(this.bowEdge, 0.0f, 0.57f, -0.82f);
        if (aim > 0.0f) {
            int i;
            ModelRenderer l = model.field_178724_i;
            this.armTurn.identity();
            this.armTurn.rotate((float)Math.toDegrees(l.field_78808_h), 0.0f, 0.0f, 1.0f);
            this.armTurn.rotate((float)Math.toDegrees(l.field_78796_g), 0.0f, 1.0f, 0.0f);
            this.armTurn.rotate((float)Math.toDegrees(l.field_78795_f), 1.0f, 0.0f, 0.0f);
            ThirdPerson.lookOf(model.field_78116_c, this.aimV);
            this.toArm(this.aimV);
            for (i = 0; i < 3; ++i) {
                int n = i;
                this.bowEdge[n] = this.bowEdge[n] + (this.aimV[i] - this.bowEdge[i]) * aim;
            }
            ThirdPerson.upOf(model.field_78116_c, this.aimV);
            this.toArm(this.aimV);
            for (i = 0; i < 3; ++i) {
                int n = i;
                this.bowTip[n] = this.bowTip[n] + (this.aimV[i] - this.bowTip[i]) * aim;
            }
        }
        WeaponDef.Hold hold = ThirdPerson.holdOf(def, false);
        this.fist.identity();
        this.fist.translate((ArmRenderer.fistX(slim, false) - hold.pos[0] * 16.0f) / 16.0f, (8.0f + hold.pos[1] * 16.0f + 2.0f * aim) / 16.0f, hold.pos[2]);
        Rig.basis(this.bowTip, this.bowEdge, this.y, this.x, this.z);
        this.z[0] = -this.z[0];
        this.z[1] = -this.z[1];
        this.z[2] = -this.z[2];
        this.tmp.frame(this.x, this.y, this.z, 0.0f, 0.0f, 0.0f);
        this.fist.mul(this.tmp);
        this.weapon.set(this.fist);
        Rig.gripToFist(def.right, this.tpScale(def, s), this.weapon);
    }

    private void toArm(float[] v3) {
        float[] m = this.armTurn.m;
        float a = m[0] * v3[0] + m[1] * v3[1] + m[2] * v3[2];
        float b = m[4] * v3[0] + m[5] * v3[1] + m[6] * v3[2];
        float c = m[8] * v3[0] + m[9] * v3[1] + m[10] * v3[2];
        v3[0] = a;
        v3[1] = b;
        v3[2] = c;
    }

    private void placeWeapon(WeaponDef def, WeaponSettings s, boolean slim, boolean right, Pose pose) {
        this.arm.identity();
        this.fistMatrix(def, s, slim, true, true, this.arm, this.fist);
        this.weapon.set(this.fist);
        if (pose != null) {
            this.weapon.translate(pose.wPos[0], pose.wPos[1], pose.wPos[2]);
            this.weapon.rotate(pose.wRot);
        }
        Rig.gripToFist(def.right, this.tpScale(def, s), this.weapon);
        if (!right) {
            float cx = ArmRenderer.fistX(slim, true) / 16.0f;
            this.weapon.m[12] = this.weapon.m[12] - cx;
            Mat4 mirror = new Mat4().scale(-1.0f, 1.0f, 1.0f);
            this.weapon.premul(mirror);
            this.weapon.mul(mirror);
            this.weapon.m[12] = this.weapon.m[12] + ArmRenderer.fistX(slim, false) / 16.0f;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawStudio(ModelBiped model, WeaponDef def, WeaponAssets a, boolean slim, boolean sneaking, boolean right, WeaponLight studio, float time, Boolean pixel, float bowPull) {
        WeaponSettings s = this.module.settingsOf(def);
        ModelRenderer part = right && !def.isBow() ? model.field_178723_h : model.field_178724_i;
        GlStateManager.func_179094_E();
        try {
            if (def.isBow()) {
                part.func_78794_c(0.0625f);
                if (sneaking) {
                    GlStateManager.func_179109_b((float)0.0f, (float)0.203125f, (float)0.0f);
                }
                this.placeBow(model, def, s, slim, ThirdPerson.bowAim(bowPull));
            } else if (!def.twoHanded || !this.stanceMatrix(def, sneaking, this.weapon)) {
                part.func_78794_c(0.0625f);
                if (sneaking) {
                    GlStateManager.func_179109_b((float)0.0f, (float)0.203125f, (float)0.0f);
                }
                this.placeWeapon(def, s, slim, right, null);
            }
            GlStateManager.func_179110_a((FloatBuffer)this.weapon.buffer());
            WeaponRenderer.Look look = new WeaponRenderer.Look().set(s);
            look.chainPhase = time * 0.12f;
            look.pixel = this.module.pixelOf(def, pixel);
            if (bowPull >= 0.0f) {
                look.bowPull = Math.max(0.0f, this.posedBowPull >= 0.0f ? this.posedBowPull : bowPull);
                look.bowBend = bowPull;
                look.bowNocked = bowPull >= 0.06f;
            }
            boolean mirrored = this.weapon.mirrored();
            if (WeaponsModule.simpleShading() || !this.renderer.shaders().supported() || this.renderer.shaders().weapon() == null) {
                this.renderer.setTime(time);
                this.renderer.draw(a, 0, look, WeaponRenderer.Mode.SIMPLE, mirrored);
            } else {
                GlStateManager.func_179140_f();
                GlStateManager.func_179126_j();
                GlStateManager.func_179132_a((boolean)true);
                GlStateManager.func_179129_p();
                GlStateManager.func_179147_l();
                GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
                if (this.renderer.beginShaded(studio, false, time)) {
                    this.renderer.draw(a, 0, look, WeaponRenderer.Mode.SHADED, mirrored);
                    this.renderer.endShaded();
                }
                GL20.glUseProgram((int)0);
            }
            if (def.glow != null && this.module.softGlow(look)) {
                WeaponFx.drawGlowHere(def, s.accent != null ? s.accent.getColor(0.5f) : def.accentColor, s.glow != null ? s.glow.getFloat() : 1.0f);
            }
            if (def.arcs != null) {
                GL20.glUseProgram((int)0);
                WeaponFx.drawArcsHere(a.arcs(look.pixel), s.accent != null ? s.accent.getColor(0.5f) : def.accentColor, s.glow != null ? s.glow.getFloat() : 1.0f, 1, (long)((double)time * 1000.0));
            }
        }
        finally {
            GlStateManager.func_179121_F();
        }
    }
}


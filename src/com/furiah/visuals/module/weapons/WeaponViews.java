/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelPlayer
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemSword
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.weapons.BowDraw;
import com.furiah.visuals.module.weapons.Clip;
import com.furiah.visuals.module.weapons.FirstPersonRenderer;
import com.furiah.visuals.module.weapons.Mat4;
import com.furiah.visuals.module.weapons.ThirdPerson;
import com.furiah.visuals.module.weapons.VanillaView;
import com.furiah.visuals.module.weapons.ViewModels;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponRenderer;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponStudio;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.GlSave;
import com.furiah.visuals.render.GlTarget;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

final class WeaponViews {
    private static final int MAX_CELLS = 96;
    private static final long CARD_FRAME = 25000000L;
    private static final float CARD_FOV = 20.0f;
    private static final float MODEL_FOV = 24.0f;
    private static final float BODY_FOV = 30.0f;
    private static final float[] ITEM_BOX = new float[]{-0.12f, -0.62f, -0.12f, 0.12f, 0.62f, 0.12f};
    private static final ItemStack DIAMOND_SWORD = new ItemStack(Items.field_151048_u);
    private final WeaponsModule module;
    private final WeaponStudio studio;
    private final GlSave save = new GlSave();
    private GlTarget view;
    private GlTarget compareView;
    private final Atlas cardAtlas = new Atlas(6);
    private final Atlas tileAtlas = new Atlas(2);
    private boolean failed;
    private final FirstPersonRenderer fp;
    final ViewModels hands;
    final VanillaView vanillaHand;
    private final ViewModels.Body body = new ViewModels.Body();
    private ModelPlayer wideModel;
    private ModelPlayer slimModel;
    private float[] wideRest;
    private float[] slimRest;
    private final Mat4 turn = new Mat4();
    private final Mat4 model = new Mat4();
    private final Mat4 proj = new Mat4();
    private final Mat4 m = new Mat4();
    private final float[] box = new float[6];
    private final float[] frame = new float[6];

    WeaponViews(WeaponsModule module, WeaponRenderer renderer) {
        this.module = module;
        this.studio = new WeaponStudio(renderer);
        this.fp = new FirstPersonRenderer(renderer);
        this.hands = new ViewModels(module, this.fp);
        this.vanillaHand = new VanillaView(module, this.hands);
    }

    int drawCards(List<Card> cards, int w, int h) {
        return this.drawCards(this.cardAtlas, cards, w, h);
    }

    int drawTiles(List<Card> cards, int w, int h) {
        return this.drawCards(this.tileAtlas, cards, w, h);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private int drawCards(Atlas at, List<Card> cards, int w, int h) {
        Card c;
        int i;
        if (this.failed) {
            return -1;
        }
        w = Math.max(32, Math.min(512, w));
        h = Math.max(32, Math.min(512, h));
        int n = Math.min(cards.size(), 96);
        int rows = Math.max(1, (n + at.cols - 1) / at.cols);
        if (at.target != null && (at.cellW != w || at.cellH != h || rows > at.rows)) {
            GlTarget.delete(at.target);
            at.target = null;
        }
        if (at.target == null) {
            at.rows = Math.max(rows, at.rows);
            at.owner = new String[at.cells()];
            at.taken = new boolean[at.cells()];
        }
        int cells = at.cells();
        at.cellW = w;
        at.cellH = h;
        long now = ClientClock.nanos();
        boolean due = now - at.drawn >= 25000000L;
        Arrays.fill(at.taken, false);
        for (i = 0; i < cards.size(); ++i) {
            c = cards.get(i);
            c.cell = -1;
            if (i >= n) continue;
            String key = c.key();
            for (int k = 0; k < cells; ++k) {
                if (at.taken[k] || !key.equals(at.owner[k])) continue;
                c.cell = k;
                at.taken[k] = true;
                break;
            }
            at.fresh[i] = c.cell < 0;
        }
        block8: for (i = 0; i < n; ++i) {
            c = cards.get(i);
            if (c.cell >= 0) continue;
            for (int k = 0; k < cells; ++k) {
                if (at.taken[k]) continue;
                c.cell = k;
                at.taken[k] = true;
                continue block8;
            }
        }
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        this.save.save();
        try {
            WeaponViews.begin();
            if (at.target == null) {
                at.target = GlTarget.create(w * at.cols, h * at.rows, 32856, 6408, true, false);
                if (at.target == null) {
                    this.failed = true;
                    i = -1;
                    return i;
                }
                GlStateManager.func_179082_a((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
                GlStateManager.func_179086_m((int)16384);
            }
            for (i = 0; i < n; ++i) {
                boolean drawn;
                c = cards.get(i);
                if (c.cell < 0 || !due && !at.fresh[i]) continue;
                if (c.def.isVanilla()) {
                    drawn = this.itemTurntable(this.vanillaStack(), c.angle, w * 2, h * 2, 20.0f, 0.9f, WeaponViews.cardGlow(c.def));
                } else {
                    boolean waiting;
                    WeaponAssets px;
                    WeaponAssets a = WeaponAssets.of(c.def, WeaponAssets.Tier.CARD);
                    a.request(256);
                    boolean pixel = this.module.pixelOf(c.def, c.style < 0 ? null : Boolean.valueOf(c.style == 1));
                    WeaponAssets weaponAssets = px = pixel ? a.pixelTwin() : null;
                    if (px != null) {
                        px.request(0);
                    }
                    boolean bl = waiting = px != null && px.loading();
                    if (!a.ready() || waiting) {
                        WeaponAssets.pump();
                        waiting = px != null && px.loading();
                    }
                    boolean bl2 = drawn = a.ready() && !waiting && this.weaponTurntable(a, 1, this.module.settingsOf(c.def), c.angle, w * 2, h * 2, WeaponViews.cardGlow(c.def), pixel);
                }
                if (!drawn) {
                    at.owner[c.cell] = null;
                    c.cell = -1;
                    continue;
                }
                this.studio.finish(at.target, c.cell % at.cols * w, c.cell / at.cols * h, w, h, w * 2, h * 2);
                at.owner[c.cell] = c.key();
            }
            if (due) {
                at.drawn = now;
            }
            i = at.target.texture;
            return i;
        }
        catch (LinkageError | RuntimeException e) {
            this.failed = true;
            FuriahsVisuals.LOG.warn("The weapon cards' previews are off: they could not be drawn", e);
            int n2 = -1;
            return n2;
        }
        finally {
            this.save.restore();
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
        }
    }

    float[] cellUv(int cell, float[] out) {
        return WeaponViews.cellUv(this.cardAtlas, cell, out);
    }

    float[] tileUv(int cell, float[] out) {
        return WeaponViews.cellUv(this.tileAtlas, cell, out);
    }

    private static float[] cellUv(Atlas at, int cell, float[] out) {
        int cellW = at.cellW;
        int cellH = at.cellH;
        float aw = cellW * at.cols;
        float ah = cellH * Math.max(1, at.rows);
        int cx = cell % at.cols * cellW;
        int cy = cell / at.cols * cellH;
        out[0] = (float)cx / aw;
        out[2] = (float)(cx + cellW) / aw;
        out[1] = (float)(cy + cellH) / ah;
        out[3] = (float)cy / ah;
        return out;
    }

    private static int cardGlow(WeaponDef def) {
        return def.isVanilla() ? 982497535 : def.accentColor & 0xFFFFFF | 0x3C000000;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    int drawPreview(Stage stage, WeaponDef def, WeaponSettings s, int w, int h, float dt) {
        stage.loading = false;
        stage.compareTexture = -1;
        stage.compareLoading = false;
        if (this.failed) {
            return -1;
        }
        w = Math.max(32, Math.min(2048, w));
        h = Math.max(32, Math.min(2048, h));
        stage.time += dt;
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        this.save.save();
        try {
            boolean drawn;
            WeaponViews.begin();
            if (this.view != null && (this.view.width != w || this.view.height != h)) {
                GlTarget.delete(this.view);
                this.view = null;
            }
            if (this.view == null) {
                this.view = GlTarget.create(w, h, 32856, 6408, true, false);
                if (this.view == null) {
                    this.failed = true;
                    int n = -1;
                    return n;
                }
            }
            WeaponAssets a = null;
            if (!def.isVanilla()) {
                a = WeaponAssets.of(def, WeaponAssets.Tier.FULL);
                a.request(this.module.textureSize());
                if (!a.ready()) {
                    WeaponAssets.pump();
                }
                if (a.state() == WeaponAssets.State.FAILED) {
                    int n = -1;
                    return n;
                }
                if (!a.ready()) {
                    stage.loading = true;
                    int n = -1;
                    return n;
                }
            }
            int ww = w * 2;
            int wh = h * 2;
            boolean compare = stage.compare && a != null && this.compareTarget(w, h);
            Boolean style = compare ? Boolean.FALSE : null;
            switch (stage.tab) {
                case FIRST_PERSON: {
                    drawn = this.firstPerson(stage, def, s, ww, wh, dt, compare);
                    break;
                }
                case THIRD_PERSON: {
                    drawn = this.thirdPerson(stage, def, a, s, ww, wh, style);
                    break;
                }
                default: {
                    boolean bl = drawn = def.isVanilla() ? this.itemModel(stage, ww, wh) : this.weaponModel(stage, a, s, ww, wh, style);
                }
            }
            if (!drawn) {
                stage.loading = true;
                int n = -1;
                return n;
            }
            this.studio.finish(this.view, 0, 0, w, h, ww, wh);
            if (compare) {
                this.comparePixelated(stage, def, a, s, w, h);
            }
            int n = this.view.texture;
            return n;
        }
        catch (LinkageError | RuntimeException e) {
            this.failed = true;
            FuriahsVisuals.LOG.warn("The weapon preview is off: it could not be drawn", e);
            int n = -1;
            return n;
        }
        finally {
            this.save.restore();
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
        }
    }

    private boolean firstPerson(Stage stage, WeaponDef def, WeaponSettings s, int w, int h, float dt, boolean compare) {
        Minecraft mc = Minecraft.func_71410_x();
        boolean[] slim = new boolean[1];
        WeaponViews.skin(mc, slim);
        this.hands.dualOverride = stage.dual;
        this.hands.previewBlocking = stage.blocking;
        this.hands.compareFx = compare;
        if (def.isVanilla()) {
            if (!this.studio.begin(w, h)) {
                return false;
            }
            WeaponViews.backdrop(-13749699, -15592680, 0.45f, -0.35f, 1.1f, 1.2f, WeaponViews.cardGlow(def));
            this.vanillaFirstPerson(mc, stage, def, s, w, h, dt);
            return true;
        }
        this.body.slim = slim[0];
        EntityPlayerSP p = mc.field_71439_g;
        this.body.sleeveRight = p == null || FirstPersonRenderer.sleeve((AbstractClientPlayer)p, true);
        this.body.sleeveLeft = p == null || FirstPersonRenderer.sleeve((AbstractClientPlayer)p, false);
        this.body.held = null;
        this.body.walked = stage.time * 1.5f;
        if (!this.hands.preview(def, s, this.body, dt)) {
            return false;
        }
        if (compare) {
            this.fp.studioStyle(false);
        }
        return this.firstPersonScene(def, s, w, h);
    }

    private boolean firstPersonScene(WeaponDef def, WeaponSettings s, int w, int h) {
        Minecraft mc = Minecraft.func_71410_x();
        ResourceLocation skin = WeaponViews.skin(mc, new boolean[1]);
        if (!this.studio.begin(w, h)) {
            return false;
        }
        WeaponViews.backdrop(-13749699, -15592680, 0.45f, -0.35f, 1.1f, 1.2f, WeaponViews.cardGlow(def));
        GlStateManager.func_179086_m((int)256);
        this.fp.drawStudio(mc, skin, s.fov.getFloat(), w, h, this.module.clientTime());
        if (this.hands.previewVanillaLeft()) {
            GL20.glUseProgram((int)0);
            GlStateManager.func_179086_m((int)256);
            this.loadPerspective(70.0f, (float)w / (float)h);
            WeaponViews.noLightmap();
            this.hands.drawPreviewVanillaLeft(mc, this.vanillaStack(), s.leftHanded.get());
        }
        return true;
    }

    private boolean compareTarget(int w, int h) {
        if (this.compareView != null && (this.compareView.width != w || this.compareView.height != h)) {
            GlTarget.delete(this.compareView);
            this.compareView = null;
        }
        if (this.compareView == null) {
            this.compareView = GlTarget.create(w, h, 32856, 6408, true, false);
        }
        return this.compareView != null;
    }

    private void comparePixelated(Stage stage, WeaponDef def, WeaponAssets a, WeaponSettings s, int w, int h) {
        boolean drawn;
        WeaponAssets px = a.pixelTwin();
        px.request(0, true);
        if (px.loading()) {
            WeaponAssets.pump();
            if (px.loading()) {
                stage.compareLoading = true;
                return;
            }
        }
        int ww = w * 2;
        int wh = h * 2;
        switch (stage.tab) {
            case FIRST_PERSON: {
                this.fp.studioStyle(true);
                drawn = this.firstPersonScene(def, s, ww, wh);
                break;
            }
            case THIRD_PERSON: {
                drawn = this.thirdPerson(stage, def, a, s, ww, wh, Boolean.TRUE);
                break;
            }
            default: {
                drawn = this.weaponModel(stage, a, s, ww, wh, Boolean.TRUE);
            }
        }
        if (drawn) {
            this.studio.finish(this.compareView, 0, 0, w, h, ww, wh);
            stage.compareTexture = this.compareView.texture;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void vanillaFirstPerson(Minecraft mc, Stage stage, WeaponDef def, WeaponSettings s, int w, int h, float dt) {
        this.vanillaHand.previewStep(def, s, dt);
        float swing = 0.0f;
        if (stage.vanillaSwing >= 0.0f) {
            stage.vanillaSwing += dt;
            swing = stage.vanillaSwing / 0.3f;
            if (swing >= 1.0f) {
                stage.vanillaSwing = -1.0f;
                swing = 0.0f;
            }
        }
        float equip = 0.0f;
        if (stage.vanillaDraw >= 0.0f) {
            stage.vanillaDraw += dt;
            equip = 1.0f - Math.min(1.0f, stage.vanillaDraw / 0.2f);
            if (stage.vanillaDraw >= 0.2f) {
                stage.vanillaDraw = -1.0f;
            }
        }
        ItemStack stack = this.vanillaStack();
        GL20.glUseProgram((int)0);
        GlStateManager.func_179086_m((int)256);
        this.loadPerspective(s.fov.getFloat(), (float)w / (float)h);
        WeaponViews.noLightmap();
        boolean dual = stage.dual && "same".equals(s.leftWeapon.get());
        for (int copy = 0; copy < (dual ? 2 : 1); ++copy) {
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179096_D();
            RenderHelper.func_74519_b();
            this.vanillaHand.transform(s, copy == 1, this.m);
            GlStateManager.func_179110_a((FloatBuffer)this.m.buffer());
            if (this.m.mirrored()) {
                GL11.glFrontFace((int)2304);
            }
            try {
                WeaponViews.vanillaHold(copy == 1 ? 0.0f : swing, equip, stage.blocking);
                GlStateManager.func_179091_B();
                GlStateManager.func_179126_j();
                GlStateManager.func_179141_d();
                mc.func_175599_af().func_181564_a(stack, ItemCameraTransforms.TransformType.FIRST_PERSON);
                continue;
            }
            finally {
                GL11.glFrontFace((int)2305);
                RenderHelper.func_74518_a();
            }
        }
    }

    void previewSwing(Stage stage, WeaponDef def) {
        if (def.isVanilla()) {
            stage.vanillaSwing = 0.0f;
            this.vanillaHand.hand.anim.cancelInspect();
            this.vanillaHand.hand.motion.attacked();
        } else {
            this.hands.previewSwing();
        }
    }

    void previewDraw(Stage stage, WeaponDef def) {
        if (def.isVanilla()) {
            stage.vanillaDraw = 0.0f;
            this.vanillaHand.hand.anim.cancelInspect();
        } else {
            this.hands.previewDraw();
        }
    }

    boolean previewInspect(Stage stage, WeaponDef def, String inspect) {
        stage.blocking = false;
        if (def.isVanilla()) {
            Clip c = this.module.inspects.clipFor(def, inspect);
            if (c == null) {
                return false;
            }
            this.vanillaHand.hand.anim.startInspect(c, this.module.inspectSpeed.getFloat());
            return true;
        }
        return this.hands.previewInspect(inspect);
    }

    private static void vanillaHold(float swing, float equip, boolean blocking) {
        float pi = (float)Math.PI;
        if (!blocking) {
            float root = MathHelper.func_76129_c((float)swing);
            GlStateManager.func_179109_b((float)(-0.4f * MathHelper.func_76126_a((float)(root * pi))), (float)(0.2f * MathHelper.func_76126_a((float)(root * pi * 2.0f))), (float)(-0.2f * MathHelper.func_76126_a((float)(swing * pi))));
        }
        float sw = blocking ? 0.0f : swing;
        GlStateManager.func_179109_b((float)0.56f, (float)-0.52f, (float)-0.72f);
        GlStateManager.func_179109_b((float)0.0f, (float)(equip * -0.6f), (float)0.0f);
        GlStateManager.func_179114_b((float)45.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        float f = MathHelper.func_76126_a((float)(sw * sw * pi));
        float f1 = MathHelper.func_76126_a((float)(MathHelper.func_76129_c((float)sw) * pi));
        GlStateManager.func_179114_b((float)(f * -20.0f), (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.func_179114_b((float)(f1 * -20.0f), (float)0.0f, (float)0.0f, (float)1.0f);
        GlStateManager.func_179114_b((float)(f1 * -80.0f), (float)1.0f, (float)0.0f, (float)0.0f);
        GlStateManager.func_179152_a((float)0.4f, (float)0.4f, (float)0.4f);
        if (blocking) {
            GlStateManager.func_179109_b((float)-0.5f, (float)0.2f, (float)0.0f);
            GlStateManager.func_179114_b((float)30.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            GlStateManager.func_179114_b((float)-80.0f, (float)1.0f, (float)0.0f, (float)0.0f);
            GlStateManager.func_179114_b((float)60.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean thirdPerson(Stage stage, WeaponDef def, WeaponAssets a, WeaponSettings s, int w, int h, Boolean pixel) {
        Minecraft mc = Minecraft.func_71410_x();
        boolean[] slimOut = new boolean[1];
        ResourceLocation skin = WeaponViews.skin(mc, slimOut);
        boolean slim = slimOut[0];
        if (!this.studio.begin(w, h)) {
            return false;
        }
        WeaponViews.backdrop(-13618113, -15526887, 0.0f, -0.25f, 1.3f, 1.1f, WeaponViews.cardGlow(def));
        GL20.glUseProgram((int)0);
        GlStateManager.func_179086_m((int)256);
        this.loadPerspective(30.0f, (float)w / (float)h);
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179109_b((float)0.0f, (float)0.0f, (float)(-stage.distance));
        GlStateManager.func_179114_b((float)stage.orbitPitch, (float)1.0f, (float)0.0f, (float)0.0f);
        GlStateManager.func_179114_b((float)stage.orbitYaw, (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.func_179109_b((float)0.0f, (float)-0.95f, (float)0.0f);
        WeaponViews.floorShadow();
        ModelPlayer body3 = slim ? this.slimModel() : this.wideModel();
        boolean dual = stage.dual && !def.twoHanded;
        WeaponDef leftDef = dual ? this.module.leftWeaponOf(def) : null;
        this.poseMannequin(body3, slim ? this.slimRest : this.wideRest, stage, def, dual, slim);
        GlStateManager.func_179094_E();
        try {
            GlStateManager.func_179114_b((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            GlStateManager.func_179152_a((float)-1.0f, (float)-1.0f, (float)1.0f);
            GlStateManager.func_179152_a((float)0.9375f, (float)0.9375f, (float)0.9375f);
            GlStateManager.func_179109_b((float)0.0f, (float)-1.5078125f, (float)0.0f);
            GlStateManager.func_179098_w();
            GlStateManager.func_179126_j();
            GlStateManager.func_179132_a((boolean)true);
            GlStateManager.func_179084_k();
            GlStateManager.func_179141_d();
            GlStateManager.func_179092_a((int)516, (float)0.1f);
            GlStateManager.func_179129_p();
            GlStateManager.func_179091_B();
            GlStateManager.func_179142_g();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            WeaponViews.noLightmap();
            RenderHelper.func_74519_b();
            mc.func_110434_K().func_110577_a(skin);
            float u = 0.0625f;
            body3.field_78116_c.func_78785_a(u);
            body3.field_78115_e.func_78785_a(u);
            body3.field_178723_h.func_78785_a(u);
            body3.field_178724_i.func_78785_a(u);
            body3.field_178721_j.func_78785_a(u);
            body3.field_178722_k.func_78785_a(u);
            body3.field_178720_f.func_78785_a(u);
            body3.field_178730_v.func_78785_a(u);
            body3.field_178732_b.func_78785_a(u);
            body3.field_178734_a.func_78785_a(u);
            body3.field_178731_d.func_78785_a(u);
            body3.field_178733_c.func_78785_a(u);
            RenderHelper.func_74518_a();
            GlStateManager.func_179119_h();
            this.studio.light.studio(stage.orbitPitch, stage.orbitYaw - 180.0f);
            ThirdPerson tp = this.module.thirdPerson();
            if (def.isVanilla()) {
                WeaponViews.heldItem(mc, body3, this.vanillaStack(), true);
            } else {
                tp.drawStudio((ModelBiped)body3, def, a, slim, false, true, this.studio.light, this.module.clientTime(), pixel, WeaponViews.bowPull(stage, def));
            }
            if (leftDef != null) {
                if (leftDef.isVanilla()) {
                    WeaponViews.heldItem(mc, body3, this.vanillaStack(), false);
                } else {
                    WeaponAssets la = WeaponAssets.of(leftDef, WeaponAssets.Tier.FULL);
                    la.request(this.module.textureSize());
                    if (la.ready()) {
                        tp.drawStudio((ModelBiped)body3, leftDef, la, slim, false, false, this.studio.light, this.module.clientTime(), pixel, -1.0f);
                    }
                }
            }
        }
        finally {
            GlStateManager.func_179121_F();
        }
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void heldItem(Minecraft mc, ModelPlayer body3, ItemStack stack, boolean right) {
        GlStateManager.func_179094_E();
        try {
            (right ? body3.field_178723_h : body3.field_178724_i).func_78794_c(0.0625f);
            if (right) {
                GlStateManager.func_179109_b((float)-0.0625f, (float)0.4375f, (float)0.0625f);
            } else {
                GlStateManager.func_179109_b((float)0.0625f, (float)0.4375f, (float)0.0625f);
                GlStateManager.func_179152_a((float)-1.0f, (float)1.0f, (float)1.0f);
                GL11.glFrontFace((int)2304);
            }
            GL20.glUseProgram((int)0);
            RenderHelper.func_74519_b();
            GlStateManager.func_179091_B();
            GlStateManager.func_179141_d();
            mc.func_175599_af().func_181564_a(stack, ItemCameraTransforms.TransformType.THIRD_PERSON);
        }
        finally {
            GL11.glFrontFace((int)2305);
            RenderHelper.func_74518_a();
            GlStateManager.func_179121_F();
        }
    }

    private void poseMannequin(ModelPlayer b, float[] rest, Stage stage, WeaponDef def, boolean dual, boolean slim) {
        ModelRenderer[] parts = WeaponViews.parts(b);
        for (int i = 0; i < parts.length; ++i) {
            parts[i].field_78808_h = 0.0f;
            parts[i].field_78796_g = 0.0f;
            parts[i].field_78795_f = 0.0f;
            parts[i].field_78800_c = rest[i * 3];
            parts[i].field_78797_d = rest[i * 3 + 1];
            parts[i].field_78798_e = rest[i * 3 + 2];
        }
        float t = stage.time;
        float age = t * 20.0f;
        Stance st = stage.stance;
        float limb = 0.0f;
        float amount = 0.0f;
        if (st == Stance.WALK) {
            limb = t * 12.0f;
            amount = 0.62f;
        } else if (st == Stance.SPRINT) {
            limb = t * 17.0f;
            amount = 0.95f;
        }
        float swing = 0.0f;
        if (st == Stance.ATTACK) {
            float cycle = t % 0.75f;
            swing = cycle < 0.3f ? cycle / 0.3f : 0.0f;
        }
        boolean blocking = st == Stance.BLOCK && !def.isBow();
        float pi = (float)Math.PI;
        b.field_178723_h.field_78795_f = MathHelper.func_76134_b((float)(limb * 0.6662f + pi)) * amount;
        b.field_178724_i.field_78795_f = MathHelper.func_76134_b((float)(limb * 0.6662f)) * amount;
        b.field_178721_j.field_78795_f = MathHelper.func_76134_b((float)(limb * 0.6662f)) * 1.4f * amount;
        b.field_178722_k.field_78795_f = MathHelper.func_76134_b((float)(limb * 0.6662f + pi)) * 1.4f * amount;
        b.field_178723_h.field_78795_f = b.field_178723_h.field_78795_f * 0.5f - pi / 10.0f * (blocking ? 3.0f : 1.0f);
        if (blocking) {
            b.field_178723_h.field_78796_g = -0.5235988f;
        }
        b.field_78120_m = blocking ? 3 : 1;
        b.field_78095_p = swing;
        b.field_78117_n = false;
        if (swing > 0.0f) {
            b.field_78115_e.field_78796_g = MathHelper.func_76126_a((float)(MathHelper.func_76129_c((float)swing) * pi * 2.0f)) * 0.2f;
            b.field_178723_h.field_78798_e = MathHelper.func_76126_a((float)b.field_78115_e.field_78796_g) * 5.0f;
            b.field_178723_h.field_78800_c = -MathHelper.func_76134_b((float)b.field_78115_e.field_78796_g) * 5.0f;
            b.field_178724_i.field_78798_e = -MathHelper.func_76126_a((float)b.field_78115_e.field_78796_g) * 5.0f;
            b.field_178724_i.field_78800_c = MathHelper.func_76134_b((float)b.field_78115_e.field_78796_g) * 5.0f;
            b.field_178723_h.field_78796_g += b.field_78115_e.field_78796_g;
            b.field_178724_i.field_78796_g += b.field_78115_e.field_78796_g;
            b.field_178724_i.field_78795_f += b.field_78115_e.field_78796_g;
            float f = 1.0f - swing;
            f *= f;
            f *= f;
            f = 1.0f - f;
            float f1 = MathHelper.func_76126_a((float)(f * pi));
            float f2 = MathHelper.func_76126_a((float)(swing * pi)) * -(b.field_78116_c.field_78795_f - 0.7f) * 0.75f;
            b.field_178723_h.field_78795_f -= f1 * 1.2f + f2;
            b.field_178723_h.field_78796_g += b.field_78115_e.field_78796_g * 2.0f;
            b.field_178723_h.field_78808_h += MathHelper.func_76126_a((float)(swing * pi)) * -0.4f;
        }
        b.field_178723_h.field_78808_h += MathHelper.func_76134_b((float)(age * 0.09f)) * 0.05f + 0.05f;
        b.field_178724_i.field_78808_h -= MathHelper.func_76134_b((float)(age * 0.09f)) * 0.05f + 0.05f;
        b.field_178723_h.field_78795_f += MathHelper.func_76126_a((float)(age * 0.067f)) * 0.05f;
        b.field_178724_i.field_78795_f -= MathHelper.func_76126_a((float)(age * 0.067f)) * 0.05f;
        this.module.thirdPerson().poseArms((ModelBiped)b, def, blocking, st == Stance.SPRINT, dual, slim, limb, amount, 0.0f, WeaponViews.bowPull(stage, def));
        ModelBase.func_178685_a((ModelRenderer)b.field_178721_j, (ModelRenderer)b.field_178731_d);
        ModelBase.func_178685_a((ModelRenderer)b.field_178722_k, (ModelRenderer)b.field_178733_c);
        ModelBase.func_178685_a((ModelRenderer)b.field_78115_e, (ModelRenderer)b.field_178730_v);
        ModelBase.func_178685_a((ModelRenderer)b.field_78116_c, (ModelRenderer)b.field_178720_f);
    }

    static float bowPull(Stage stage, WeaponDef def) {
        if (!def.isBow() || stage.stance != Stance.BLOCK) {
            return -1.0f;
        }
        float c = stage.time % 2.4f;
        return c < 2.0f ? BowDraw.charge(c * 20.0f) : -1.0f;
    }

    private static ModelRenderer[] parts(ModelPlayer b) {
        return new ModelRenderer[]{b.field_78116_c, b.field_178720_f, b.field_78115_e, b.field_178723_h, b.field_178724_i, b.field_178721_j, b.field_178722_k};
    }

    private ModelPlayer wideModel() {
        if (this.wideModel == null) {
            this.wideModel = new ModelPlayer(0.0f, false);
            this.wideRest = WeaponViews.rest(this.wideModel);
        }
        return this.wideModel;
    }

    private ModelPlayer slimModel() {
        if (this.slimModel == null) {
            this.slimModel = new ModelPlayer(0.0f, true);
            this.slimRest = WeaponViews.rest(this.slimModel);
        }
        return this.slimModel;
    }

    private static float[] rest(ModelPlayer b) {
        ModelRenderer[] parts = WeaponViews.parts(b);
        float[] out = new float[parts.length * 3];
        for (int i = 0; i < parts.length; ++i) {
            out[i * 3] = parts[i].field_78800_c;
            out[i * 3 + 1] = parts[i].field_78797_d;
            out[i * 3 + 2] = parts[i].field_78798_e;
        }
        return out;
    }

    private boolean weaponModel(Stage stage, WeaponAssets a, WeaponSettings s, int w, int h, Boolean pixel) {
        if (!a.frame(0, this.frame) || !this.studio.begin(w, h)) {
            return false;
        }
        WeaponViews.backdrop(-13618113, -15592680, 0.0f, 0.0f, 1.25f, 1.25f, WeaponViews.cardGlow(a.def));
        GlStateManager.func_179086_m((int)256);
        this.orbit(stage, this.frame, (float)w / (float)h);
        this.studio.light.studio(0.0f, 180.0f);
        WeaponRenderer.Look look = new WeaponRenderer.Look().set(s);
        look.chainPhase = this.module.clientTime() * 0.12f;
        look.pixel = this.module.pixelOf(a.def, pixel);
        this.studio.draw(a, look, 0, this.model, 24.0f, w, h, this.module.clientTime());
        return true;
    }

    private boolean itemModel(Stage stage, int w, int h) {
        if (!this.studio.begin(w, h)) {
            return false;
        }
        WeaponViews.backdrop(-13618113, -15592680, 0.0f, 0.0f, 1.25f, 1.25f, WeaponViews.cardGlow(this.module.library.vanilla()));
        GlStateManager.func_179086_m((int)256);
        this.orbit(stage, ITEM_BOX, (float)w / (float)h);
        this.model.rotate(45.0f, 0.0f, 0.0f, 1.0f);
        this.drawItem(this.vanillaStack(), 24.0f, (float)w / (float)h);
        return true;
    }

    private void orbit(Stage stage, float[] b, float aspect) {
        float dist;
        float cx = (b[0] + b[3]) / 2.0f;
        float cy = (b[1] + b[4]) / 2.0f;
        float cz = (b[2] + b[5]) / 2.0f;
        float dx = b[3] - b[0];
        float dy = b[4] - b[1];
        float dz = b[5] - b[2];
        float radius = (float)Math.sqrt(dx * dx + dy * dy + dz * dz) / 2.0f;
        float tanY = (float)Math.tan(Math.toRadians(24.0) / 2.0);
        stage.baseDistance = dist = radius / (tanY * Math.min(1.0f, aspect)) / 1.2f;
        stage.tanY = tanY;
        stage.aspect = aspect;
        this.model.identity();
        this.model.translate(stage.panX, stage.panY, -dist / Math.max(0.5f, stage.zoom));
        this.model.rotate(stage.pitch, 1.0f, 0.0f, 0.0f);
        this.model.rotate(stage.yaw, 0.0f, 1.0f, 0.0f);
        this.model.rotate(-62.0f, 0.0f, 0.0f, 1.0f);
        this.model.translate(-cx, -cy, -cz);
    }

    private boolean weaponTurntable(WeaponAssets a, int lod, WeaponSettings s, float angle, int w, int h, int glow, boolean pixel) {
        if (!a.frame(lod, this.frame) || !this.studio.begin(w, h)) {
            return false;
        }
        WeaponViews.backdrop(-13749699, -15461095, -0.05f, -0.1f, 0.95f, 1.2f, glow);
        GlStateManager.func_179086_m((int)256);
        float cx = (this.frame[0] + this.frame[3]) / 2.0f;
        float cy = (this.frame[1] + this.frame[4]) / 2.0f;
        float cz = (this.frame[2] + this.frame[5]) / 2.0f;
        float rx = (this.frame[3] - this.frame[0]) / 2.0f;
        float rz = (this.frame[5] - this.frame[2]) / 2.0f;
        float r = (float)Math.sqrt(rx * rx + rz * rz);
        this.box[0] = -r;
        this.box[1] = this.frame[1] - cy;
        this.box[2] = -r;
        this.box[3] = r;
        this.box[4] = this.frame[4] - cy;
        this.box[5] = r;
        this.turn.identity().rotate(-62.0f, 0.0f, 0.0f, 1.0f);
        this.studio.fit(this.box, this.turn, 20.0f, (float)w / (float)h, 0.86f, this.model);
        this.model.rotate(angle, 0.0f, 1.0f, 0.0f);
        this.model.translate(-cx, -cy, -cz);
        this.studio.light.studio(0.0f, 180.0f);
        WeaponRenderer.Look look = new WeaponRenderer.Look().set(s);
        look.chainPhase = this.module.clientTime() * 0.12f;
        look.pixel = pixel;
        this.studio.draw(a, look, lod, this.model, 20.0f, w, h, this.module.clientTime());
        return true;
    }

    private boolean itemTurntable(ItemStack stack, float angle, int w, int h, float fov, float fill, int glow) {
        if (!this.studio.begin(w, h)) {
            return false;
        }
        WeaponViews.backdrop(-13749699, -15461095, -0.05f, -0.1f, 0.95f, 1.2f, glow);
        GlStateManager.func_179086_m((int)256);
        this.turn.identity().rotate(-62.0f, 0.0f, 0.0f, 1.0f);
        this.studio.fit(ITEM_BOX, this.turn, fov, (float)w / (float)h, fill, this.model);
        this.model.rotate(angle, 0.0f, 1.0f, 0.0f);
        this.model.rotate(45.0f, 0.0f, 0.0f, 1.0f);
        this.drawItem(stack, fov, (float)w / (float)h);
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawItem(ItemStack stack, float fov, float aspect) {
        Minecraft mc = Minecraft.func_71410_x();
        GL20.glUseProgram((int)0);
        this.loadPerspective(fov, aspect);
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        RenderHelper.func_74520_c();
        GlStateManager.func_179110_a((FloatBuffer)this.model.buffer());
        WeaponViews.noLightmap();
        GlStateManager.func_179091_B();
        GlStateManager.func_179126_j();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179141_d();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        try {
            mc.func_175599_af().func_181564_a(stack, ItemCameraTransforms.TransformType.NONE);
        }
        finally {
            RenderHelper.func_74518_a();
        }
    }

    private static void begin() {
        GL20.glUseProgram((int)0);
        GL11.glDisable((int)3089);
    }

    private void loadPerspective(float fov, float aspect) {
        this.proj.perspective(fov, aspect, 0.05f, 50.0f);
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179110_a((FloatBuffer)this.proj.buffer());
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
    }

    private static void noLightmap() {
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g((int)OpenGlHelper.field_77478_a);
    }

    private static void backdrop(int top, int bottom, float cx, float cy, float rx, float ry, int glow) {
        GL20.glUseProgram((int)0);
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179096_D();
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179096_D();
        GlStateManager.func_179097_i();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179090_x();
        GlStateManager.func_179129_p();
        GlStateManager.func_179118_c();
        GlStateManager.func_179140_f();
        GlStateManager.func_179103_j((int)7425);
        GlStateManager.func_179084_k();
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        WeaponViews.color(wr.func_181662_b(-1.0, -1.0, 0.0), bottom).func_181675_d();
        WeaponViews.color(wr.func_181662_b(1.0, -1.0, 0.0), bottom).func_181675_d();
        WeaponViews.color(wr.func_181662_b(1.0, 1.0, 0.0), top).func_181675_d();
        WeaponViews.color(wr.func_181662_b(-1.0, 1.0, 0.0), top).func_181675_d();
        t.func_78381_a();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)1, (int)0, (int)1);
        wr.func_181668_a(6, DefaultVertexFormats.field_181706_f);
        WeaponViews.color(wr.func_181662_b((double)cx, (double)cy, 0.0), glow).func_181675_d();
        int rim = glow & 0xFFFFFF;
        for (int i = 0; i <= 48; ++i) {
            double a = (double)i / 48.0 * Math.PI * 2.0;
            WeaponViews.color(wr.func_181662_b((double)cx + Math.cos(a) * (double)rx, (double)cy + Math.sin(a) * (double)ry, 0.0), rim).func_181675_d();
        }
        t.func_78381_a();
        GlStateManager.func_179084_k();
        GlStateManager.func_179098_w();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179126_j();
    }

    private static void floorShadow() {
        double a;
        int i;
        GlStateManager.func_179090_x();
        GlStateManager.func_179129_p();
        GlStateManager.func_179140_f();
        GlStateManager.func_179132_a((boolean)false);
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)0, (int)1);
        Tessellator t = Tessellator.func_178181_a();
        WorldRenderer wr = t.func_178180_c();
        wr.func_181668_a(6, DefaultVertexFormats.field_181706_f);
        wr.func_181662_b(0.0, 0.001, 0.0).func_181669_b(0, 0, 0, 120).func_181675_d();
        for (i = 0; i <= 40; ++i) {
            a = (double)(-i) / 40.0 * Math.PI * 2.0;
            wr.func_181662_b(Math.cos(a) * 0.75, 0.001, Math.sin(a) * 0.75).func_181669_b(0, 0, 0, 0).func_181675_d();
        }
        t.func_78381_a();
        wr.func_181668_a(8, DefaultVertexFormats.field_181706_f);
        for (i = 0; i <= 64; ++i) {
            a = (double)i / 64.0 * Math.PI * 2.0;
            double c = Math.cos(a);
            double s = Math.sin(a);
            wr.func_181662_b(c * 1.02, 0.002, s * 1.02).func_181669_b(255, 255, 255, 30).func_181675_d();
            wr.func_181662_b(c * 1.06, 0.002, s * 1.06).func_181669_b(255, 255, 255, 0).func_181675_d();
        }
        t.func_78381_a();
        GlStateManager.func_179084_k();
        GlStateManager.func_179132_a((boolean)true);
        GlStateManager.func_179098_w();
    }

    private static WorldRenderer color(WorldRenderer wr, int argb) {
        return wr.func_181669_b(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24);
    }

    static ResourceLocation skin(Minecraft mc, boolean[] slim) {
        slim[0] = SkinHooks.ownSlim();
        return SkinHooks.ownSkin();
    }

    ItemStack vanillaStack() {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        if (p != null) {
            WeaponDef vanilla = this.module.library.vanilla();
            ItemStack held = p.func_70694_bm();
            if (held != null && this.module.weaponFor(held) == vanilla) {
                return held;
            }
            for (int i = 0; i < 9; ++i) {
                ItemStack s = p.field_71071_by.field_70462_a[i];
                if (s == null || this.module.weaponFor(s) != vanilla) continue;
                return s;
            }
            if (held != null && held.func_77973_b() instanceof ItemSword) {
                return held;
            }
        }
        return DIAMOND_SWORD;
    }

    void release() {
        for (Atlas at : new Atlas[]{this.cardAtlas, this.tileAtlas}) {
            GlTarget.delete(at.target);
            at.target = null;
            Arrays.fill(at.owner, null);
            at.rows = 0;
        }
        GlTarget.delete(this.view);
        this.view = null;
        GlTarget.delete(this.compareView);
        this.compareView = null;
        this.studio.release();
        this.fp.release();
    }

    static final class Stage {
        Tab tab = Tab.FIRST_PERSON;
        Stance stance = Stance.IDLE;
        float time;
        float yaw;
        float pitch;
        float zoom = 1.0f;
        float panX;
        float panY;
        float orbitYaw = 32.0f;
        float orbitPitch = 8.0f;
        float distance = 4.6f;
        boolean dual;
        boolean blocking;
        boolean compare;
        final float[] splits = new float[]{0.66f, 0.5f, 0.5f};
        int compareTexture = -1;
        boolean compareLoading;
        float vanillaSwing = -1.0f;
        float vanillaDraw = -1.0f;
        boolean loading;
        float baseDistance = 1.0f;
        float tanY = 0.2f;
        float aspect = 1.6f;

        Stage() {
        }

        float split() {
            return this.splits[this.tab.ordinal()];
        }

        void split(float at) {
            this.splits[this.tab.ordinal()] = Math.max(0.0f, Math.min(1.0f, at));
        }
    }

    static final class Atlas {
        GlTarget target;
        int cellW;
        int cellH;
        final int cols;
        int rows;
        String[] owner = new String[0];
        boolean[] taken = new boolean[0];
        final boolean[] fresh = new boolean[96];
        long drawn;

        Atlas(int cols) {
            this.cols = cols;
        }

        int cells() {
            return this.cols * this.rows;
        }
    }

    static final class Card {
        WeaponDef def;
        float angle;
        int style = -1;
        int cell = -1;

        Card() {
        }

        String key() {
            return this.style < 0 ? this.def.id : this.def.id + (this.style == 1 ? "|px" : "|hd");
        }
    }

    static enum Stance {
        IDLE("Idle"),
        WALK("Walk"),
        SPRINT("Sprint"),
        ATTACK("Attack"),
        BLOCK("Block");

        final String label;

        private Stance(String label) {
            this.label = label;
        }
    }

    static enum Tab {
        FIRST_PERSON("First Person"),
        THIRD_PERSON("Third Person"),
        MODEL("Model");

        final String label;

        private Tab(String label) {
            this.label = label;
        }
    }
}


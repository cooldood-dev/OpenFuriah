/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 *  org.lwjgl.opengl.GL30
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.render;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.render.OptiFineCompat;
import java.lang.reflect.Field;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

public final class GlSave {
    private static final int UNITS = 4;
    private static final IntBuffer INTS = BufferUtils.createIntBuffer((int)16);
    private static Boolean gl30;
    private int program;
    private int activeUnit;
    private int drawFb;
    private int readFb;
    private int matrixMode;
    private final int[] viewport = new int[4];
    private final int[] textures = new int[4];
    private final boolean[] texture2d = new boolean[2];
    private boolean blend;
    private boolean depth;
    private boolean cull;
    private boolean alpha;
    private boolean lighting;
    private boolean scissor;
    private boolean rescale;
    private boolean fog;
    private boolean depthMask;
    private boolean colorMaterial;
    private int depthFunc;
    private int srcRgb;
    private int dstRgb;
    private int srcAlpha;
    private int dstAlpha;
    private int frontFace;
    private int shadeModel;
    private boolean saved;
    private boolean quick;
    private static boolean programChecked;
    private static boolean programAsk;
    private static final long CHECK_MS = 2000L;
    private static final int FIRST_CHECKS = 30;
    private static int checks;
    private static long nextCheck;
    private static boolean quickOff;
    private GlSave probe;
    private static final FloatBuffer FLOATS;
    private final float[] clearColor = new float[4];

    private static boolean gl30() {
        if (gl30 == null) {
            try {
                gl30 = GLContext.getCapabilities().OpenGL30;
            }
            catch (LinkageError | RuntimeException e) {
                gl30 = false;
            }
        }
        return gl30;
    }

    public static int trackedProgram() {
        try {
            return Record.ready() ? Record.program() : -1;
        }
        catch (IllegalAccessException | RuntimeException e) {
            return -1;
        }
    }

    public static boolean texture2dOn(int unit) {
        try {
            return !Record.ready() || Record.texture2d(unit);
        }
        catch (IllegalAccessException | RuntimeException e) {
            return true;
        }
    }

    public static boolean blendOn() {
        try {
            if (Record.ready()) {
                return Record.on(Record.blendOn, Record.blendState);
            }
        }
        catch (IllegalAccessException | RuntimeException exception) {
            // empty catch block
        }
        return GL11.glIsEnabled((int)3042);
    }

    public static int boundProgram() {
        int tracked = GlSave.trackedProgram();
        if (tracked >= 0) {
            return tracked;
        }
        if (!programChecked || programAsk) {
            int p = GL11.glGetInteger((int)35725);
            if (!programChecked) {
                programChecked = true;
                programAsk = p != 0;
            }
            return p;
        }
        return 0;
    }

    public GlSave save() {
        int i;
        this.program = GL11.glGetInteger((int)35725);
        this.activeUnit = GL11.glGetInteger((int)34016);
        this.drawFb = GL11.glGetInteger((int)36006);
        this.readFb = GlSave.gl30() ? GL11.glGetInteger((int)36010) : this.drawFb;
        this.matrixMode = GL11.glGetInteger((int)2976);
        INTS.clear();
        GL11.glGetInteger((int)2978, (IntBuffer)INTS);
        for (i = 0; i < 4; ++i) {
            this.viewport[i] = INTS.get(i);
        }
        for (i = 0; i < 4; ++i) {
            GlStateManager.func_179138_g((int)(OpenGlHelper.field_77478_a + i));
            this.textures[i] = GL11.glGetInteger((int)32873);
            if (i >= 2) continue;
            this.texture2d[i] = GL11.glIsEnabled((int)3553);
        }
        GlStateManager.func_179138_g((int)this.activeUnit);
        this.blend = GL11.glIsEnabled((int)3042);
        this.depth = GL11.glIsEnabled((int)2929);
        this.cull = GL11.glIsEnabled((int)2884);
        this.alpha = GL11.glIsEnabled((int)3008);
        this.lighting = GL11.glIsEnabled((int)2896);
        this.scissor = GL11.glIsEnabled((int)3089);
        this.rescale = GL11.glIsEnabled((int)32826);
        this.fog = GL11.glIsEnabled((int)2912);
        this.colorMaterial = GL11.glIsEnabled((int)2903);
        this.depthMask = GL11.glGetBoolean((int)2930);
        this.depthFunc = GL11.glGetInteger((int)2932);
        this.srcRgb = GL11.glGetInteger((int)32969);
        this.dstRgb = GL11.glGetInteger((int)32968);
        this.srcAlpha = GL11.glGetInteger((int)32971);
        this.dstAlpha = GL11.glGetInteger((int)32970);
        this.frontFace = GL11.glGetInteger((int)2886);
        this.shadeModel = GL11.glGetInteger((int)2900);
        FLOATS.clear();
        GL11.glGetFloat((int)3106, (FloatBuffer)FLOATS);
        for (i = 0; i < 4; ++i) {
            this.clearColor[i] = FLOATS.get(i);
        }
        this.quick = false;
        this.saved = true;
        return this;
    }

    public GlSave saveQuick() {
        if (quickOff || !Record.ready() || OptiFineCompat.shadersActive()) {
            return this.save();
        }
        long now = System.currentTimeMillis();
        if (checks < 30 || now >= nextCheck) {
            String differs;
            ++checks;
            nextCheck = now + 2000L;
            if (this.probe == null) {
                this.probe = new GlSave();
            }
            boolean read = this.probe.readRecord();
            this.save();
            String string = differs = read ? this.probe.differsFrom(this) : null;
            if (differs != null) {
                if (differs.startsWith("program") || !Record.trackerPresent()) {
                    quickOff = true;
                    FuriahsVisuals.LOG.info("Weapons: GL state saves read the driver from now on (GlStateManager's record differs: {})", new Object[]{differs});
                } else if (!Record.toldDiffers) {
                    Record.toldDiffers = true;
                    FuriahsVisuals.LOG.info("Weapons: GlStateManager's record differs from the driver here ({}); LabyMod tracks the state, kept", new Object[]{differs});
                }
            }
            return this;
        }
        if (!this.readRecord()) {
            return this.save();
        }
        return this;
    }

    private boolean readRecord() {
        try {
            int p = Record.program();
            this.program = p < 0 ? 0 : p;
            this.activeUnit = OpenGlHelper.field_77478_a + Record.activeUnit();
            for (int i = 0; i < 4; ++i) {
                this.textures[i] = Record.texture(i);
                if (i >= 2) continue;
                this.texture2d[i] = Record.texture2d(i);
            }
            this.blend = Record.on(Record.blendOn, Record.blendState);
            this.depth = Record.on(Record.depthOn, Record.depthState);
            this.cull = Record.on(Record.cullOn, Record.cullState);
            this.alpha = Record.on(Record.alphaOn, Record.alphaState);
            this.lighting = Record.on(null, Record.lightingState);
            this.rescale = Record.on(null, Record.rescaleState);
            this.fog = Record.on(Record.fogOn, Record.fogState);
            this.colorMaterial = Record.on(Record.colorMaterialOn, Record.colorMaterialState);
            Object d = Record.depthState.get(null);
            this.depthMask = Record.depthMask.getBoolean(d);
            this.depthFunc = Record.depthFunc.getInt(d);
            Object b = Record.blendState.get(null);
            this.srcRgb = Record.blendSrc.getInt(b);
            this.dstRgb = Record.blendDst.getInt(b);
            this.srcAlpha = Record.blendSrcAlpha.getInt(b);
            this.dstAlpha = Record.blendDstAlpha.getInt(b);
            this.shadeModel = Record.shadeModel.getInt(null);
        }
        catch (ReflectiveOperationException | RuntimeException e) {
            Record.broken(e);
            return false;
        }
        this.quick = true;
        this.saved = true;
        return true;
    }

    private String differsFrom(GlSave full) {
        if (this.program != full.program) {
            return "program " + this.program + " / " + full.program;
        }
        if (this.activeUnit != full.activeUnit) {
            return "active texture unit";
        }
        for (int i = 0; i < 4; ++i) {
            if (this.textures[i] == full.textures[i]) continue;
            return "texture of unit " + i;
        }
        if (this.texture2d[0] != full.texture2d[0] || this.texture2d[1] != full.texture2d[1]) {
            return "texture switch";
        }
        if (this.blend != full.blend || this.srcRgb != full.srcRgb || this.dstRgb != full.dstRgb || this.srcAlpha != full.srcAlpha || this.dstAlpha != full.dstAlpha) {
            return "blending";
        }
        if (this.depth != full.depth || this.depthMask != full.depthMask || this.depthFunc != full.depthFunc) {
            return "depth";
        }
        if (this.cull != full.cull || this.alpha != full.alpha || this.lighting != full.lighting || this.rescale != full.rescale || this.fog != full.fog || this.colorMaterial != full.colorMaterial) {
            return "switches";
        }
        if (this.shadeModel != full.shadeModel) {
            return "shade model";
        }
        return null;
    }

    public boolean fog() {
        return this.fog;
    }

    public void bindTarget() {
        this.bindFramebuffers();
        GlStateManager.func_179083_b((int)this.viewport[0], (int)this.viewport[1], (int)this.viewport[2], (int)this.viewport[3]);
    }

    public int[] viewport() {
        return this.viewport;
    }

    public int drawFramebuffer() {
        return this.drawFb;
    }

    public void restore() {
        if (!this.saved) {
            return;
        }
        this.saved = false;
        if (!this.quick) {
            this.bindFramebuffers();
            GlStateManager.func_179083_b((int)this.viewport[0], (int)this.viewport[1], (int)this.viewport[2], (int)this.viewport[3]);
        }
        GL20.glUseProgram((int)this.program);
        for (int i = 3; i >= 0; --i) {
            GlStateManager.func_179138_g((int)(OpenGlHelper.field_77478_a + i));
            GlStateManager.func_179144_i((int)this.textures[i]);
            if (i >= 2) continue;
            if (this.texture2d[i]) {
                GlStateManager.func_179098_w();
                continue;
            }
            GlStateManager.func_179090_x();
        }
        GlStateManager.func_179138_g((int)this.activeUnit);
        GlSave.set(this.blend, 3042);
        GlSave.set(this.depth, 2929);
        GlSave.set(this.cull, 2884);
        GlSave.set(this.alpha, 3008);
        GlSave.set(this.lighting, 2896);
        GlSave.set(this.rescale, 32826);
        GlSave.set(this.fog, 2912);
        GlSave.set(this.colorMaterial, 2903);
        if (!this.quick) {
            if (this.scissor) {
                GL11.glEnable((int)3089);
            } else {
                GL11.glDisable((int)3089);
            }
        }
        GlStateManager.func_179132_a((boolean)this.depthMask);
        GlStateManager.func_179143_c((int)this.depthFunc);
        GlStateManager.func_179120_a((int)this.srcRgb, (int)this.dstRgb, (int)this.srcAlpha, (int)this.dstAlpha);
        if (!this.quick) {
            GL11.glFrontFace((int)this.frontFace);
        }
        GlStateManager.func_179103_j((int)this.shadeModel);
        GlStateManager.func_179135_a((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        if (!this.quick) {
            GlStateManager.func_179082_a((float)this.clearColor[0], (float)this.clearColor[1], (float)this.clearColor[2], (float)this.clearColor[3]);
            GlStateManager.func_179128_n((int)this.matrixMode);
        }
        GlStateManager.func_179117_G();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private static void set(boolean on, int cap) {
        switch (cap) {
            case 3042: {
                if (on) {
                    GlStateManager.func_179147_l();
                    break;
                }
                GlStateManager.func_179084_k();
                break;
            }
            case 2929: {
                if (on) {
                    GlStateManager.func_179126_j();
                    break;
                }
                GlStateManager.func_179097_i();
                break;
            }
            case 2884: {
                if (on) {
                    GlStateManager.func_179089_o();
                    break;
                }
                GlStateManager.func_179129_p();
                break;
            }
            case 3008: {
                if (on) {
                    GlStateManager.func_179141_d();
                    break;
                }
                GlStateManager.func_179118_c();
                break;
            }
            case 2896: {
                if (on) {
                    GlStateManager.func_179145_e();
                    break;
                }
                GlStateManager.func_179140_f();
                break;
            }
            case 2912: {
                if (on) {
                    GlStateManager.func_179127_m();
                    break;
                }
                GlStateManager.func_179106_n();
                break;
            }
            case 2903: {
                if (on) {
                    GlStateManager.func_179142_g();
                    break;
                }
                GlStateManager.func_179119_h();
                break;
            }
            default: {
                if (on) {
                    GlStateManager.func_179091_B();
                    break;
                }
                GlStateManager.func_179101_C();
            }
        }
    }

    private void bindFramebuffers() {
        if (GlSave.gl30() && this.readFb != this.drawFb) {
            GL30.glBindFramebuffer((int)36008, (int)this.readFb);
            GL30.glBindFramebuffer((int)36009, (int)this.drawFb);
        } else {
            OpenGlHelper.func_153171_g((int)OpenGlHelper.field_153198_e, (int)this.drawFb);
        }
    }

    static {
        FLOATS = BufferUtils.createFloatBuffer((int)16);
    }

    private static final class Record {
        private static boolean looked;
        private static boolean ready;
        private static boolean toldDiffers;
        private static boolean toldBroken;
        static Field alphaState;
        static Field lightingState;
        static Field colorMaterialState;
        static Field blendState;
        static Field depthState;
        static Field fogState;
        static Field cullState;
        static Field rescaleState;
        static Field activeUnit;
        static Field textureState;
        static Field shadeModel;
        static Field alphaOn;
        static Field colorMaterialOn;
        static Field blendOn;
        static Field depthOn;
        static Field fogOn;
        static Field cullOn;
        static Field blendSrc;
        static Field blendDst;
        static Field blendSrcAlpha;
        static Field blendDstAlpha;
        static Field depthMask;
        static Field depthFunc;
        static Field booleanState;
        static Field textureOn;
        static Field textureName;
        private static Field trackerProgram;

        private Record() {
        }

        static boolean ready() {
            if (!looked) {
                looked = true;
                try {
                    Record.lookUp();
                    ready = true;
                }
                catch (ReflectiveOperationException | RuntimeException e) {
                    FuriahsVisuals.LOG.info("Weapons: GlStateManager's record can't be read ({}); GL state saves read the driver", new Object[]{e.toString()});
                }
            }
            return ready;
        }

        private static void lookUp() throws ReflectiveOperationException {
            Class<GlStateManager> gsm = GlStateManager.class;
            alphaState = Record.field(gsm, "alphaState", "field_179160_a");
            lightingState = Record.field(gsm, "lightingState", "field_179158_b");
            colorMaterialState = Record.field(gsm, "colorMaterialState", "field_179156_d");
            blendState = Record.field(gsm, "blendState", "field_179157_e");
            depthState = Record.field(gsm, "depthState", "field_179154_f");
            fogState = Record.field(gsm, "fogState", "field_179155_g");
            cullState = Record.field(gsm, "cullState", "field_179167_h");
            rescaleState = Record.field(gsm, "rescaleNormalState", "field_179172_r");
            activeUnit = Record.field(gsm, "activeTextureUnit", "field_179162_o");
            textureState = Record.field(gsm, "textureState", "field_179174_p");
            shadeModel = Record.field(gsm, "activeShadeModel", "field_179173_q");
            Object lighting = lightingState.get(null);
            booleanState = Record.field(lighting.getClass(), "currentState", "field_179201_b");
            alphaOn = Record.field(alphaState.get(null).getClass(), "alphaTest", "field_179208_a");
            colorMaterialOn = Record.field(colorMaterialState.get(null).getClass(), "colorMaterial", "field_179191_a");
            Class<?> blend = blendState.get(null).getClass();
            blendOn = Record.field(blend, "blend", "field_179213_a");
            blendSrc = Record.field(blend, "srcFactor", "field_179211_b");
            blendDst = Record.field(blend, "dstFactor", "field_179212_c");
            blendSrcAlpha = Record.field(blend, "srcFactorAlpha", "field_179209_d");
            blendDstAlpha = Record.field(blend, "dstFactorAlpha", "field_179210_e");
            Class<?> depth = depthState.get(null).getClass();
            depthOn = Record.field(depth, "depthTest", "field_179052_a");
            depthMask = Record.field(depth, "maskEnabled", "field_179050_b");
            depthFunc = Record.field(depth, "depthFunc", "field_179051_c");
            fogOn = Record.field(fogState.get(null).getClass(), "fog", "field_179049_a");
            cullOn = Record.field(cullState.get(null).getClass(), "cullFace", "field_179054_a");
            Object[] textures = (Object[])textureState.get(null);
            if (textures.length < 4) {
                throw new IllegalStateException("only " + textures.length + " texture units");
            }
            Class<?> texture = textures[0].getClass();
            textureOn = Record.field(texture, "texture2DState", "field_179060_a");
            textureName = Record.field(texture, "textureName", "field_179059_b");
            Record.on(blendOn, blendState);
            Record.on(null, lightingState);
            Record.texture(0);
            Record.texture2d(0);
            activeUnit.getInt(null);
            shadeModel.getInt(null);
            try {
                Class<?> tracker = Class.forName("net.labymod.core.laby3d.opengl.GlStateTracker", false, GlSave.class.getClassLoader());
                Field f = tracker.getDeclaredField("currentProgram");
                f.setAccessible(true);
                f.getInt(null);
                trackerProgram = f;
            }
            catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                trackerProgram = null;
            }
        }

        private static Field field(Class<?> owner, String ... names) {
            return ReflectionHelper.findField(owner, (String[])names);
        }

        static boolean trackerPresent() {
            return trackerProgram != null;
        }

        static int program() throws IllegalAccessException {
            return trackerProgram == null ? -1 : trackerProgram.getInt(null);
        }

        static boolean on(Field outer, Field state) throws IllegalAccessException {
            Object s = state.get(null);
            if (outer != null) {
                s = outer.get(s);
            }
            return booleanState.getBoolean(s);
        }

        static int activeUnit() throws IllegalAccessException {
            return activeUnit.getInt(null);
        }

        static int texture(int unit) throws IllegalAccessException {
            return textureName.getInt(((Object[])textureState.get(null))[unit]);
        }

        static boolean texture2d(int unit) throws IllegalAccessException {
            return booleanState.getBoolean(textureOn.get(((Object[])textureState.get(null))[unit]));
        }

        static void broken(Exception e) {
            ready = false;
            if (!toldBroken) {
                toldBroken = true;
                FuriahsVisuals.LOG.info("Weapons: GlStateManager's record can't be read ({}); GL state saves read the driver", new Object[]{e.toString()});
            }
        }
    }
}


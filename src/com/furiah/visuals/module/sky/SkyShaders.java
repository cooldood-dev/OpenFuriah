/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.module.sky;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.sky.SkyStyle;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

final class SkyShaders {
    private static final String VERTEX = "sky/sky.vsh";
    private static final String PRELUDE = "sky/prelude.glsl";
    static final String COMPOSITE_VERTEX = "sky/composite.vsh";
    static final String COMPOSITE_FRAGMENT = "sky/composite.fsh";
    private final Program[] programs = new Program[SkyStyle.values().length];
    private final boolean[] failed = new boolean[SkyStyle.values().length];
    private String head;
    private String tail;
    private boolean sourcesFailed;
    private int noiseTexture = -1;
    private int compositeProgram = -1;
    private int compositeTex;
    private int compositeAlpha;
    private int filesGeneration = AssetSource.generation();
    private Boolean supported;

    SkyShaders() {
    }

    private void checkFiles() {
        int g = AssetSource.generation();
        if (g == this.filesGeneration) {
            return;
        }
        this.filesGeneration = g;
        for (int i = 0; i < this.programs.length; ++i) {
            if (this.programs[i] != null) {
                GL20.glDeleteProgram((int)this.programs[i].id);
                this.programs[i] = null;
            }
            this.failed[i] = false;
        }
        this.head = null;
        this.tail = null;
        this.sourcesFailed = false;
        if (this.compositeProgram > 0) {
            GL20.glDeleteProgram((int)this.compositeProgram);
        }
        this.compositeProgram = -1;
    }

    Program get(SkyStyle style) {
        this.checkFiles();
        int i = style.ordinal();
        if (this.programs[i] != null || this.failed[i]) {
            return this.programs[i];
        }
        if (!GLContext.getCapabilities().OpenGL20 || !this.loadSources()) {
            this.failed[i] = true;
            return null;
        }
        String body = SkyShaders.read("styles/" + style.shaderName() + ".glsl");
        String vertex = ShaderFiles.text(VERTEX);
        String prelude = ShaderFiles.text(PRELUDE);
        if (body == null || vertex == null || prelude == null) {
            if (AssetSource.ready()) {
                FuriahsVisuals.LOG.warn("Sky style {} has no shader file", new Object[]{style.displayName()});
            }
            this.failed[i] = true;
            return null;
        }
        int id = SkyShaders.link(vertex, prelude + this.head + "\n" + body + "\n" + this.tail, style.displayName());
        if (id == 0) {
            this.failed[i] = true;
            return null;
        }
        this.programs[i] = new Program(id);
        return this.programs[i];
    }

    boolean isAvailable(SkyStyle style) {
        return this.get(style) != null;
    }

    boolean supported() {
        if (this.supported == null) {
            this.supported = GLContext.getCapabilities().OpenGL20;
        }
        return this.supported;
    }

    int composite() {
        this.checkFiles();
        if (this.compositeProgram < 0) {
            String vertex = ShaderFiles.text(COMPOSITE_VERTEX);
            String fragment = ShaderFiles.text(COMPOSITE_FRAGMENT);
            int n = this.compositeProgram = vertex == null || fragment == null ? 0 : SkyShaders.link(vertex, fragment, "composite");
            if (this.compositeProgram != 0) {
                this.compositeTex = GL20.glGetUniformLocation((int)this.compositeProgram, (CharSequence)"uTex");
                this.compositeAlpha = GL20.glGetUniformLocation((int)this.compositeProgram, (CharSequence)"uAlpha");
            }
        }
        return this.compositeProgram;
    }

    int compositeTexLocation() {
        return this.compositeTex;
    }

    int compositeAlphaLocation() {
        return this.compositeAlpha;
    }

    private boolean loadSources() {
        if (this.head != null) {
            return true;
        }
        if (this.sourcesFailed) {
            return false;
        }
        this.head = SkyShaders.read("head.glsl");
        this.tail = SkyShaders.read("tail.glsl");
        if (this.head == null || this.tail == null) {
            if (AssetSource.ready()) {
                FuriahsVisuals.LOG.warn("Sky shaders are missing from the mod's files; the vanilla sky stays");
            }
            this.sourcesFailed = true;
            this.head = null;
            return false;
        }
        return true;
    }

    private static String read(String path) {
        return ShaderFiles.text("sky/" + path);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static int link(String vertex, String fragment, String name) {
        int previous = GL11.glGetInteger((int)35725);
        try {
            int vs = SkyShaders.compile(35633, vertex, name);
            int fs = SkyShaders.compile(35632, fragment, name);
            if (vs == 0 || fs == 0) {
                int n = 0;
                return n;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            GL20.glDeleteShader((int)vs);
            GL20.glDeleteShader((int)fs);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Sky shader '{}' failed to link: {}", new Object[]{name, GL20.glGetProgramInfoLog((int)p, (int)4096)});
                GL20.glDeleteProgram((int)p);
                int n = 0;
                return n;
            }
            int n = p;
            return n;
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Sky shader '{}' failed", new Object[]{name, e});
            int n = 0;
            return n;
        }
        finally {
            GL20.glUseProgram((int)previous);
        }
    }

    private static int compile(int type, String source, String name) {
        int s = GL20.glCreateShader((int)type);
        GL20.glShaderSource((int)s, (CharSequence)source);
        GL20.glCompileShader((int)s);
        if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
            FuriahsVisuals.LOG.warn("Sky shader '{}' failed to compile: {}", new Object[]{name, GL20.glGetShaderInfoLog((int)s, (int)4096)});
            GL20.glDeleteShader((int)s);
            return 0;
        }
        return s;
    }

    int noiseTexture() {
        if (this.noiseTexture >= 0) {
            return this.noiseTexture;
        }
        int n = 256;
        int[] red = new int[65536];
        int[] blue = new int[65536];
        int x = -1640531527;
        for (int i = 0; i < 65536; ++i) {
            x ^= x << 13;
            x ^= x >>> 17;
            x ^= x << 5;
            red[i] = x & 0xFF;
            x ^= x << 13;
            x ^= x >>> 17;
            x ^= x << 5;
            blue[i] = x & 0xFF;
        }
        ByteBuffer data = BufferUtils.createByteBuffer((int)262144);
        for (int y = 0; y < 256; ++y) {
            for (int xx = 0; xx < 256; ++xx) {
                int i = y * 256 + xx;
                int j = (y + 17 & 0xFF) * 256 + (xx + 37 & 0xFF);
                data.put((byte)red[i]).put((byte)red[j]).put((byte)blue[i]).put((byte)blue[j]);
            }
        }
        data.flip();
        this.noiseTexture = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)this.noiseTexture);
        GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)10497);
        GL11.glTexParameteri((int)3553, (int)10243, (int)10497);
        GL11.glTexImage2D((int)3553, (int)0, (int)32856, (int)256, (int)256, (int)0, (int)6408, (int)5121, (ByteBuffer)data);
        return this.noiseTexture;
    }

    static final class Program {
        final int id;
        final int noise;
        final int time;
        final int detail;
        final int scale;
        final int colA;
        final int colB;
        final int parallax;
        final int clouds;
        final int sunOwn;
        final int rain;
        final int flash;
        final int flashDir;
        final int stars;
        final int twinkle;
        final int starCol;
        final int bright;
        final int sat;
        final int alpha;
        final int spin;
        final int custom;
        final int image;
        final int hasImage;
        final int optA;
        final int optB;
        final int beat;
        final int look;
        final int contrast;
        final int[] meteorA = new int[4];
        final int[] meteorB = new int[4];

        Program(int id) {
            this.id = id;
            this.noise = Program.loc(id, "uNoise");
            this.time = Program.loc(id, "uTime");
            this.detail = Program.loc(id, "uDetail");
            this.scale = Program.loc(id, "uScale");
            this.colA = Program.loc(id, "uColA");
            this.colB = Program.loc(id, "uColB");
            this.parallax = Program.loc(id, "uParallax");
            this.clouds = Program.loc(id, "uClouds");
            this.sunOwn = Program.loc(id, "uSunOwn");
            this.rain = Program.loc(id, "uRain");
            this.flash = Program.loc(id, "uFlash");
            this.flashDir = Program.loc(id, "uFlashDir");
            this.stars = Program.loc(id, "uStars");
            this.twinkle = Program.loc(id, "uTwinkle");
            this.starCol = Program.loc(id, "uStarCol");
            for (int i = 0; i < 4; ++i) {
                this.meteorA[i] = Program.loc(id, "uMeteorA[" + i + "]");
                this.meteorB[i] = Program.loc(id, "uMeteorB[" + i + "]");
            }
            this.bright = Program.loc(id, "uBright");
            this.sat = Program.loc(id, "uSat");
            this.alpha = Program.loc(id, "uAlpha");
            this.spin = Program.loc(id, "uSpin");
            this.custom = Program.loc(id, "uCustom");
            this.image = Program.loc(id, "uImage");
            this.hasImage = Program.loc(id, "uHasImage");
            this.optA = Program.loc(id, "uOptA");
            this.optB = Program.loc(id, "uOptB");
            this.beat = Program.loc(id, "uBeat");
            this.look = Program.loc(id, "uLook");
            this.contrast = Program.loc(id, "uContrast");
        }

        private static int loc(int program, String name) {
            return GL20.glGetUniformLocation((int)program, (CharSequence)name);
        }
    }
}

